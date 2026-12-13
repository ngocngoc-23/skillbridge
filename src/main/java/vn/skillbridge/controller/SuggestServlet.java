package vn.skillbridge.controller;

import java.io.IOException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.skillbridge.dao.SkillDAO;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.model.Job;
import vn.skillbridge.model.MatchResult;
import vn.skillbridge.service.JobSearchService;
import vn.skillbridge.service.MatchingService;
import vn.skillbridge.util.ValidationUtil;

/** M04 - Goi y viec lam: chi hien cong viec thuoc nganh da chon + thanh loc va sap xep % giam dan. */
@WebServlet("/suggest")
public class SuggestServlet extends HttpServlet {
    private final JobSearchService svc = new JobSearchService();
    private final SkillDAO skillDAO = new SkillDAO();
    private final MatchingService matchingService = new MatchingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Candidate c = (Candidate) req.getSession().getAttribute("candidate");
            if (c == null) {
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            String industryParam = req.getParameter("industry");
            Integer ind;
            if (industryParam != null) {
                ind = ValidationUtil.toInt(industryParam);
            } else {
                ind = (Integer) req.getSession().getAttribute("preferredIndustryId");
            }

            String selectedMajor = (String) req.getSession().getAttribute("selectedMajor");
            if ((selectedMajor == null || selectedMajor.trim().isEmpty()) && c.getMajor() != null) {
                selectedMajor = c.getMajor();
            }

            String q = req.getParameter("q");
            String location = req.getParameter("location");
            String workType = req.getParameter("workType");
            Integer minScore = ValidationUtil.toInt(req.getParameter("minScore"));

            Map<Integer, Integer> levels = skillDAO.levelMap(c.getId());
            boolean hasEvaluatedSkills = hasEvaluatedSkills(levels);

            List<Job> rawJobs = svc.suggest(c.getId(), ind);
            Map<String, String> locationMap = new LinkedHashMap<>();
            List<Job> filtered = new ArrayList<>();
            int top = 0;

            // Chi loc chat theo nganh khi nguoi dung khong chu dong chon "Tat ca nganh nghe" (industry="")
            boolean enforceMajorFilter = (industryParam == null || !industryParam.isEmpty())
                    && selectedMajor != null && !selectedMajor.trim().isEmpty();

            for (Job j : rawJobs) {
                if (j.getLocationName() != null && !j.getLocationName().trim().isEmpty()) {
                    locationMap.put(j.getLocationName().trim(), j.getLocationName().trim());
                }

                if (hasEvaluatedSkills) {
                    MatchResult mr = matchingService.compute(c.getId(), j, levels);
                    j.setMatch(mr);
                } else {
                    MatchResult mr = j.getMatch() != null ? j.getMatch() : new MatchResult();
                    mr.setComputed(false);
                    mr.setTotal(0.0);
                    j.setMatch(mr);
                }

                int pct = (j.getMatch() != null && j.getMatch().isComputed())
                        ? Math.max(0, Math.min(100, (int) Math.round(j.getMatch().getTotal())))
                        : 0;

                // Loai bo cac cong viec khong thuoc nganh da chon (hoac 0% khong lien quan ky nang nganh)
                if (enforceMajorFilter) {
                    if (!matchesSelectedMajor(j, selectedMajor, pct, hasEvaluatedSkills)) {
                        continue;
                    }
                }

                if (q != null && !q.trim().isEmpty()) {
                    String nq = norm(q);
                    String hay = norm(j.getTitle() + " " + j.getCompanyName() + " " + String.join(" ", j.getSkillNames()));
                    if (!hay.contains(nq)) {
                        continue;
                    }
                }

                if (location != null && !location.trim().isEmpty()) {
                    if (j.getLocationName() == null || !j.getLocationName().trim().equalsIgnoreCase(location.trim())) {
                        continue;
                    }
                }

                if (workType != null && !workType.trim().isEmpty()) {
                    if (!matchesWorkType(j.getWorkType(), workType.trim())) {
                        continue;
                    }
                }

                if (minScore != null && pct < minScore) {
                    continue;
                }

                if (pct > top) {
                    top = pct;
                }
                filtered.add(j);
            }

            if (hasEvaluatedSkills) {
                filtered.sort(Comparator.comparingDouble((Job j) ->
                        (j.getMatch() != null && j.getMatch().isComputed()) ? j.getMatch().getTotal() : 0.0)
                        .reversed());
            }

            req.setAttribute("hasSkills", hasEvaluatedSkills);
            req.setAttribute("jobs", filtered);
            req.setAttribute("top", top);
            req.setAttribute("industry", ind);
            req.setAttribute("selectedMajor", selectedMajor);
            req.setAttribute("industries", svc.dao().industries());
            req.setAttribute("locations", locationMap);
            req.setAttribute("nav", "suggest");
            req.getRequestDispatcher("/WEB-INF/jsp/suggest.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    /** Kiem tra tin tuyen dung co thuoc chuyen nganh ung vien da chon hay khong. */
    private boolean matchesSelectedMajor(Job j, String selectedMajor, int pct, boolean hasEvaluatedSkills) {
        String m = norm(selectedMajor);
        String jobText = norm(j.getTitle() + " " + j.getIndustryName() + " " + String.join(" ", j.getSkillNames()));

        // Neu da danh gia ky nang ma do phu hop = 0% thi loai bo tin khong lien quan
        if (hasEvaluatedSkills && pct <= 0) {
            return false;
        }

        if (m.contains("ui") || m.contains("ux") || m.contains("thiet ke")) {
            return jobText.contains("ui") || jobText.contains("ux") || jobText.contains("design")
                    || jobText.contains("thiet ke") || jobText.contains("figma");
        }
        if (m.contains("quan tri kinh doanh")) {
            return jobText.contains("kinh doanh") || jobText.contains("business") || jobText.contains("van hanh")
                    || jobText.contains("quan ly") || jobText.contains("sales");
        }
        if (m.contains("marketing")) {
            return jobText.contains("marketing") || jobText.contains("seo") || jobText.contains("content")
                    || jobText.contains("truyen thong") || jobText.contains("ads");
        }
        if (m.contains("du lieu") || m.contains("data")) {
            return jobText.contains("data") || jobText.contains("du lieu") || jobText.contains("analyst")
                    || jobText.contains("bi") || jobText.contains("sql");
        }
        if (m.contains("ke toan") || m.contains("kiem toan")) {
            return jobText.contains("ke toan") || jobText.contains("kiem toan") || jobText.contains("tai chinh");
        }
        if (m.contains("cong nghe thong tin") || m.contains("ky thuat phan mem")) {
            return jobText.contains("developer") || jobText.contains("lap trinh") || jobText.contains("software")
                    || jobText.contains("backend") || jobText.contains("frontend") || jobText.contains("fullstack")
                    || jobText.contains("tester") || jobText.contains("qa") || jobText.contains("java")
                    || jobText.contains("it");
        }

        // Cac nganh khac: giu lai neu trung tu khoa nganh hoac co diem khop > 0%
        return jobText.contains(m) || (hasEvaluatedSkills && pct > 0);
    }

    private boolean hasEvaluatedSkills(Map<Integer, Integer> levels) {
        if (levels == null || levels.isEmpty()) {
            return false;
        }
        for (Integer lv : levels.values()) {
            if (lv != null && lv > 0) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesWorkType(String actual, String filterCode) {
        if (actual == null) {
            return false;
        }
        String a = norm(actual);
        switch (filterCode) {
            case "INTERNSHIP":
                return a.contains("thuc tap") || a.contains("intern");
            case "FULL_TIME":
                return a.contains("toan thoi gian") || a.contains("full");
            case "PART_TIME":
                return a.contains("ban thoi gian") || a.contains("part");
            case "REMOTE":
                return a.contains("tu xa") || a.contains("remote");
            default:
                return actual.equalsIgnoreCase(filterCode);
        }
    }

    private static String norm(String s) {
        if (s == null) {
            return "";
        }
        return Normalizer.normalize(s.trim().toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .replace('đ', 'd');
    }
}