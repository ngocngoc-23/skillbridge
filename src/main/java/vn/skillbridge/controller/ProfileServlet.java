package vn.skillbridge.controller;

import com.google.gson.Gson;
import java.io.IOException;
import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.skillbridge.dao.JobDAO;
import vn.skillbridge.dao.MatchResultDAO;
import vn.skillbridge.dao.SkillDAO;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.model.Job;
import vn.skillbridge.model.Skill;

/** M02 - Ho so: luu nganh + danh gia ky nang (thang 0-5) va chuyen sang trang goi y theo nganh do. */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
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
        List<Job> open = jobs.listOpen(null);
        req.setAttribute("openJobs", open.size() > 3 ? open.subList(0, 3) : open);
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

            // 2. Nhan ky nang toi thieu theo nganh hoc (req_skill_name_i + req_skill_i)
            Map<String, Integer> levelsByName = new LinkedHashMap<>();
            for (int i = 0; i < 30; i++) {
                String skName = req.getParameter("req_skill_name_" + i);
                String skVal = req.getParameter("req_skill_" + i);
                if (skName == null || skVal == null || skVal.trim().isEmpty()) {
                    continue;
                }
                int lv = parseLevelOrBadRequest(skVal.trim(), res);
                if (lv < 0) return;
                levelsByName.put(skName.trim(), lv);
            }

            // 3. Nhan ky nang tu them tu customSkillsJson (dung Map[].class de khong loi generic)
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

            if (!levelsByName.isEmpty()) {
                skills.saveLevelsByNames(c.getId(), levelsByName);
            }

            // 4. Tinh lai diem khop cho tat ca tin tuyen dung
            matchResults.recalculateForCandidate(c.getId());

            // 5. Anh xa nganh hoc sang industry_id va chuyen thang sang /suggest
            String major = req.getParameter("major");
            if (major != null && !major.trim().isEmpty()) {
                c.setMajor(major.trim());
                req.getSession().setAttribute("selectedMajor", major.trim());
            }

            Integer matchedIndustryId = resolveIndustryIdByMajor(major);
            if (matchedIndustryId != null) {
                req.getSession().setAttribute("preferredIndustryId", matchedIndustryId);
                res.sendRedirect(req.getContextPath() + "/suggest?industry=" + matchedIndustryId);
            } else {
                req.getSession().removeAttribute("preferredIndustryId");
                res.sendRedirect(req.getContextPath() + "/suggest");
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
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