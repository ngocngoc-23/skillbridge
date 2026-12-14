package vn.skillbridge.controller;

import com.google.gson.Gson;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Date;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;
import vn.skillbridge.dao.AccountDAO;
import vn.skillbridge.dao.JobDAO;
import vn.skillbridge.dao.MatchResultDAO;
import vn.skillbridge.dao.SkillDAO;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.model.Job;
import vn.skillbridge.model.Skill;

/** M02 - Ho so: luu nganh + danh gia ky nang (thang 0-5) va tra ve link chuyen sang trang goi y. */
@WebServlet("/profile")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 25 * 1024 * 1024
)
public class ProfileServlet extends HttpServlet {
    private final AccountDAO accounts = new AccountDAO();
    private final SkillDAO skills = new SkillDAO();
    private final JobDAO jobs = new JobDAO();
    private final MatchResultDAO matchResults = new MatchResultDAO();
    private static final Gson GSON = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            show(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void show(HttpServletRequest req, HttpServletResponse res) throws Exception {
        Candidate c = (Candidate) req.getSession().getAttribute("candidate");
        if (c == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.setAttribute("tab", "skills".equals(req.getParameter("tab")) ? "skills" : "basic");
        req.setAttribute("skillList", skills.listWithLevels(c.getId()));
        int[] stats = accounts.getProfileStats(c.getId());
        req.setAttribute("appCount", stats[0]);
        req.setAttribute("interviewCount", stats[1]);
        req.setAttribute("evalCount", stats[2]);
        req.setAttribute("expCount", stats[3]);
        req.setAttribute("certCount", stats[4]);
        req.setAttribute("experiences", accounts.listExperiences(c.getId()));
        req.setAttribute("certificates", accounts.listCertificates(c.getId()));
        req.setAttribute("savedJobs", jobs.listSavedByCandidate(c.getId()));
        req.setAttribute("nav", "profile");
        req.getRequestDispatcher("/WEB-INF/jsp/profile.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        try {
            Candidate c = (Candidate) req.getSession().getAttribute("candidate");
            if (c == null) {
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            String action = req.getParameter("action");
            if ("addExperience".equals(action)) {
                handleAddExperience(req, res, c);
                return;
            }
            if ("deleteExperience".equals(action)) {
                int expId = Integer.parseInt(req.getParameter("expId"));
                accounts.deleteExperience(c.getId(), expId);
                res.sendRedirect(req.getContextPath() + "/profile?tab=experience");
                return;
            }
            if ("addCertificate".equals(action)) {
                handleAddCertificate(req, res, c);
                return;
            }
            if ("deleteCertificate".equals(action)) {
                int certId = Integer.parseInt(req.getParameter("certId"));
                accounts.deleteCertificate(c.getId(), certId);
                res.sendRedirect(req.getContextPath() + "/profile?tab=basic#certificatesPanel");
                return;
            }

            // 1. Nhan cac ky nang co san theo skill_id (neu co)
            Map<Integer, Integer> levelsById = new LinkedHashMap<>();
            for (Skill s : skills.listWithLevels(c.getId())) {
                String v = req.getParameter("level_" + s.getId());
                if (v == null) {
                    continue;
                }
                v = v.trim();
                if (v.isEmpty()) {
                    levelsById.put(s.getId(), null);
                    continue;
                }
                int lv = parseLevelOrBadRequest(v, res);
                if (lv < 0) return;
                levelsById.put(s.getId(), lv);
            }
            if (!levelsById.isEmpty()) {
                skills.saveLevels(c.getId(), levelsById);
            }

            // 2. Nhan ky nang trong "Ky nang cua toi" (req_skill_name_i + req_skill_i)
            Map<String, Integer> levelsByName = new LinkedHashMap<>();
            for (int i = 0; i < 60; i++) {
                String skName = req.getParameter("req_skill_name_" + i);
                String skVal = req.getParameter("req_skill_" + i);
                if (skName == null || skVal == null || skVal.trim().isEmpty()) {
                    continue;
                }
                int lv = parseLevelOrBadRequest(skVal.trim(), res);
                if (lv < 0) return;
                levelsByName.put(skName.trim(), lv);
            }

            // 3. Nhan ky nang bo sung tu customSkillsJson (dung Map[].class de tranh loi generic)
            String customJson = req.getParameter("customSkillsJson");
            if (customJson != null && !customJson.trim().isEmpty()) {
                Map<?, ?>[] customArr = GSON.fromJson(customJson, Map[].class);
                if (customArr != null) {
                    for (Map<?, ?> item : customArr) {
                        Object nmObj = item.get("name");
                        Object lvObj = item.get("level");
                        String nm = nmObj == null ? "" : String.valueOf(nmObj).trim();
                        String lvStr = lvObj == null ? "" : String.valueOf(lvObj).trim();
                        if (nm.isEmpty() || lvStr.isEmpty()) {
                            continue;
                        }
                        int lv = parseLevelOrBadRequest(lvStr, res);
                        if (lv < 0) return;
                        levelsByName.put(nm, lv);
                    }
                }
            }

            if (levelsById.isEmpty()) {
                skills.replaceLevelsByNames(c.getId(), levelsByName);
            } else if (!levelsByName.isEmpty()) {
                skills.saveLevelsByNames(c.getId(), levelsByName);
            }

            // 4. Tinh lai diem khop cho tat ca tin tuyen dung
            matchResults.recalculateForCandidate(c.getId());

            // 5. Luu nganh hoc vao DB & anh xa industry_id vao session
            String major = req.getParameter("major");
            if (major != null && !major.trim().isEmpty()) {
                String trimmedMajor = major.trim();
                c.setMajor(trimmedMajor);
                accounts.updateMajor(c.getId(), trimmedMajor);
                req.getSession().setAttribute("selectedMajor", trimmedMajor);
            } else {
                c.setMajor(null);
                accounts.updateMajor(c.getId(), null);
                req.getSession().removeAttribute("selectedMajor");
            }

            Integer matchedIndustryId = resolveIndustryIdByMajor(major);
            if (matchedIndustryId != null) {
                req.getSession().setAttribute("preferredIndustryId", matchedIndustryId);
            } else {
                req.getSession().removeAttribute("preferredIndustryId");
            }

            String suggestUrl = req.getContextPath() + "/suggest"
                    + (matchedIndustryId != null ? "?industry=" + matchedIndustryId : "");

            if ("XMLHttpRequest".equals(req.getHeader("X-Requested-With"))) {
                res.setContentType("application/json; charset=UTF-8");
                try (PrintWriter out = res.getWriter()) {
                    out.print("{\"ok\":true,\"message\":\"Đã lưu kỹ năng và ngành học!\",\"suggestUrl\":\""
                            + escapeJson(suggestUrl) + "\"}");
                }
                return;
            }

            req.setAttribute("info", "Đã lưu kỹ năng và ngành học!");
            req.setAttribute("suggestUrl", suggestUrl);
            req.setAttribute("showSuggestLink", true);
            req.setAttribute("tab", "skills");
            show(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void handleAddExperience(HttpServletRequest req, HttpServletResponse res, Candidate c) throws Exception {
        String dateStr = trimToNull(req.getParameter("milestoneDate"));
        String duration = trimToNull(req.getParameter("duration"));
        String roleTitle = trimToNull(req.getParameter("roleTitle"));
        String description = trimToNull(req.getParameter("description"));
        String projectLink = trimToNull(req.getParameter("projectLink"));
        if (dateStr == null || duration == null || description == null) {
            res.sendRedirect(req.getContextPath() + "/profile?tab=experience");
            return;
        }

        List<Map<String, Object>> savedFiles = new ArrayList<>();
        if (req.getContentType() != null && req.getContentType().toLowerCase().startsWith("multipart/")) {
            for (Part part : req.getParts()) {
                if ("projectFiles".equals(part.getName()) && part.getSize() > 0 && part.getSubmittedFileName() != null) {
                    String originalName = Paths.get(part.getSubmittedFileName()).getFileName().toString().trim();
                    if (!originalName.isEmpty()) {
                        String url = storeUpload(part, "exp", c.getId(), originalName);
                        Map<String, Object> meta = new LinkedHashMap<>();
                        meta.put("name", originalName);
                        meta.put("url", url);
                        meta.put("size", part.getSize());
                        savedFiles.add(meta);
                    }
                }
            }
        }
        String filesJson = savedFiles.isEmpty() ? null : GSON.toJson(savedFiles);
        accounts.insertExperience(c.getId(), Date.valueOf(dateStr), duration, roleTitle, description, projectLink, filesJson);
        res.sendRedirect(req.getContextPath() + "/profile?tab=experience");
    }

    private void handleAddCertificate(HttpServletRequest req, HttpServletResponse res, Candidate c) throws Exception {
        String name = trimToNull(req.getParameter("certName"));
        String issuer = trimToNull(req.getParameter("certIssuer"));
        String dateStr = trimToNull(req.getParameter("certIssueDate"));
        if (name == null || issuer == null) {
            res.sendRedirect(req.getContextPath() + "/profile?tab=basic#certificatesPanel");
            return;
        }
        Date issueDate = (dateStr != null) ? Date.valueOf(dateStr) : null;
        String fileName = null;
        String fileUrl = null;
        if (req.getContentType() != null && req.getContentType().toLowerCase().startsWith("multipart/")) {
            Part part = req.getPart("certFile");
            if (part != null && part.getSize() > 0) {
                fileName = Paths.get(part.getSubmittedFileName()).getFileName().toString();
                fileUrl = storeUpload(part, "cert", c.getId(), fileName);
            }
        }
        accounts.insertCertificate(c.getId(), name, issuer, issueDate, fileName, fileUrl);
        res.sendRedirect(req.getContextPath() + "/profile?tab=basic#certificatesPanel");
    }

    private String storeUpload(Part part, String folder, int candidateId, String originalName) throws IOException {
        String ext = "";
        int dot = originalName.lastIndexOf('.');
        if (dot >= 0) {
            ext = originalName.substring(dot).replaceAll("[^a-zA-Z0-9.]", "");
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + ext;
        String relDir = "/uploads/" + folder + "/" + candidateId;
        String absDir = getServletContext().getRealPath(relDir);
        if (absDir == null) {
            absDir = System.getProperty("java.io.tmpdir") + File.separator + "skillbridge_uploads" + File.separator + folder + File.separator + candidateId;
        }
        Path dirPath = Paths.get(absDir);
        Files.createDirectories(dirPath);
        Path target = dirPath.resolve(storedName);
        try (InputStream in = part.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return relDir + "/" + storedName;
    }

    private static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private int parseLevelOrBadRequest(String raw, HttpServletResponse res) throws IOException {
        int lv;
        try {
            lv = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            res.sendError(400, "Mức kỹ năng không hợp lệ");
            return -1;
        }
        if (lv < 0 || lv > 5) {
            res.sendError(400, "Mức kỹ năng phải từ 0 đến 5");
            return -1;
        }
        return lv;
    }

    private Integer resolveIndustryIdByMajor(String major) throws Exception {
        if (major == null || major.trim().isEmpty()) return null;
        String normMajor = norm(major);
        Map<Integer, String> industries = jobs.industries();
        if (industries == null) return null;

        for (Map.Entry<Integer, String> entry : industries.entrySet()) {
            if (norm(entry.getValue()).equals(normMajor)) {
                return entry.getKey();
            }
        }
        for (Map.Entry<Integer, String> entry : industries.entrySet()) {
            String indNorm = norm(entry.getValue());
            if (indNorm.contains(normMajor) || normMajor.contains(indNorm)) {
                return entry.getKey();
            }
        }
        if (normMajor.contains("cong nghe thong tin") || normMajor.contains("ky thuat phan mem") || normMajor.contains("du lieu")) {
            for (Map.Entry<Integer, String> entry : industries.entrySet()) {
                String indNorm = norm(entry.getValue());
                if (indNorm.contains("cntt") || indNorm.contains("cong nghe") || indNorm.contains("phan mem") || indNorm.contains("it")) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }

    private static String norm(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.trim().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd');
    }
}