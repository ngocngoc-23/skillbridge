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
import vn.skillbridge.model.Skill;
import vn.skillbridge.service.JobSearchService;
import vn.skillbridge.util.ValidationUtil;

/** M04 - Goi y viec lam: uu tien nganh cua ung vien (mo rong tat ca neu it viec), tinh % phu hop va sap xep giam dan. */
@WebServlet("/suggest")
public class SuggestServlet extends HttpServlet {
    private static final int MIN_PREFERRED_INDUSTRY_JOBS = 2;

    private final JobSearchService svc = new JobSearchService();
    private final SkillDAO skillDAO = new SkillDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Candidate c = (Candidate) req.getSession().getAttribute("candidate");
            if (c == null) {
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            String industryParam = req.getParameter("industry");
            boolean explicitAllIndustries = (industryParam != null && industryParam.trim().isEmpty());
            Integer explicitInd = (!isBlank(industryParam)) ? ValidationUtil.toInt(industryParam) : null;

            String selectedMajor = (String) req.getSession().getAttribute("selectedMajor");
            if (isBlank(selectedMajor) && c.getMajor() != null) {
                selectedMajor = c.getMajor();
            }

            Map<Integer, String> industries = svc.dao().industries();
            Integer preferredInd = (Integer) req.getSession().getAttribute("preferredIndustryId");
            if (preferredInd == null && !isBlank(selectedMajor)) {
                preferredInd = resolveIndustryIdByMajor(selectedMajor, industries);
            }

            String q = req.getParameter("q");
            String location = req.getParameter("location");
            String workType = req.getParameter("workType");
            Integer minScore = ValidationUtil.toInt(req.getParameter("minScore"));
            String sortParam = req.getParameter("sort");
            boolean sortAsc = "asc".equalsIgnoreCase(sortParam);
            boolean hasSearchFilters = !isBlank(q) || !isBlank(location) || !isBlank(workType) || minScore != null;

            List<Skill> candidateSkills = skillDAO.listCandidateSkills(c.getId());
            boolean hasEvaluatedSkills = hasEvaluatedSkills(candidateSkills);

            List<Job> allOpenJobs = svc.suggest(c.getId(), null, candidateSkills);
            Map<Integer, String> locations = svc.dao().locations();

            Integer ind;
            List<Job> filtered;
            int allPositiveCount = 0;
            boolean expandedFromIndustry = false;

            if (!hasEvaluatedSkills) {
                ind = (explicitInd != null) ? explicitInd : (explicitAllIndustries ? null : preferredInd);
                filtered = new ArrayList<>();
            } else {
                List<Job> allPositiveMatches = filterJobs(allOpenJobs, null, q, location, workType, minScore, true);
                allPositiveCount = allPositiveMatches.size();

                if (explicitInd != null) {
                    ind = explicitInd;
                    filtered = filterJobs(allOpenJobs, explicitInd, q, location, workType, minScore, true);
                    if (filtered.isEmpty() && allPositiveCount == 0 && !hasSearchFilters) {
                        filtered = filterJobs(allOpenJobs, explicitInd, null, null, null, null, false);
                    }
                } else if (explicitAllIndustries) {
                    ind = null;
                    filtered = allPositiveMatches;
                } else if (preferredInd != null) {
                    List<Job> preferredMatches = filterJobs(allOpenJobs, preferredInd, q, location, workType, minScore, true);
                    if (preferredMatches.size() >= MIN_PREFERRED_INDUSTRY_JOBS) {
                        ind = preferredInd;
                        filtered = preferredMatches;
                    } else if (!allPositiveMatches.isEmpty()) {
                        ind = null;
                        filtered = allPositiveMatches;
                        expandedFromIndustry = true;
                    } else if (!hasSearchFilters) {
                        ind = preferredInd;
                        filtered = filterJobs(allOpenJobs, preferredInd, null, null, null, null, false);
                    } else {
                        ind = preferredInd;
                        filtered = preferredMatches;
                    }
                } else {
                    ind = null;
                    filtered = allPositiveMatches;
                }
            }

            final Integer tiePreferredInd = preferredInd;
            Comparator<Job> byScore = Comparator
                    .comparingInt((Job j) -> jobPercent(j))
                    .thenComparingDouble((Job j) ->
                            (j.getMatch() != null && j.getMatch().isComputed()) ? j.getMatch().getTotal() : 0.0);
            if (!sortAsc) {
                byScore = byScore.reversed();
            }
            filtered.sort(byScore
                    .thenComparingInt((Job j) -> (tiePreferredInd != null && j.getIndustryId() == tiePreferredInd) ? 0 : 1)
                    .thenComparingLong(Job::getDaysLeft)
                    .thenComparingInt(Job::getId));

            int top = 0;
            int avgMatch = 0;
            if (!filtered.isEmpty()) {
                double sumPct = 0.0;
                for (Job j : filtered) {
                    int pct = jobPercent(j);
                    if (pct > top) {
                        top = pct;
                    }
                    sumPct += pct;
                }
                avgMatch = (int) Math.round(sumPct / filtered.size());
            }

            req.setAttribute("hasSkills", hasEvaluatedSkills);
            req.setAttribute("jobs", filtered);
            req.setAttribute("matchedCount", filtered.size());
            req.setAttribute("allPositiveCount", allPositiveCount);
            req.setAttribute("expandedFromIndustry", expandedFromIndustry);
            req.setAttribute("avgMatch", avgMatch);
            req.setAttribute("top", top);
            req.setAttribute("industry", ind);
            req.setAttribute("preferredIndustry", preferredInd);
            req.setAttribute("selectedMajor", selectedMajor);
            req.setAttribute("industries", industries);
            req.setAttribute("locations", locations);
            req.setAttribute("sort", sortAsc ? "asc" : "desc");
            req.setAttribute("nav", "suggest");
            req.getRequestDispatcher("/WEB-INF/jsp/suggest.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private List<Job> filterJobs(List<Job> jobs, Integer industryId, String q, String location,
                                 String workType, Integer minScore, boolean requirePositiveScore) {
        List<Job> out = new ArrayList<>();
        String nq = isBlank(q) ? null : norm(q);
        for (Job j : jobs) {
            if (industryId != null && j.getIndustryId() != industryId) {
                continue;
            }
            if (j.getMatch() == null || !j.getMatch().isComputed()) {
                continue;
            }
            int pct = j.getMatch().getPercent();
            if (requirePositiveScore && pct <= 0) {
                continue;
            }
            if (nq != null) {
                String hay = norm(j.getTitle() + " " + j.getCompanyName() + " "
                        + j.getIndustryName() + " " + String.join(" ", j.getSkillNames()));
                if (!hay.contains(nq)) {
                    continue;
                }
            }
            if (!isBlank(location)) {
                if (j.getLocationName() == null || !j.getLocationName().trim().equalsIgnoreCase(location.trim())) {
                    continue;
                }
            }
            if (!isBlank(workType)) {
                if (!matchesWorkType(j.getWorkType(), workType.trim())) {
                    continue;
                }
            }
            if (minScore != null && pct < minScore) {
                continue;
            }
            out.add(j);
        }
        return out;
    }

    private static int jobPercent(Job j) {
        return (j.getMatch() != null && j.getMatch().isComputed()) ? j.getMatch().getPercent() : 0;
    }

    private Integer resolveIndustryIdByMajor(String major, Map<Integer, String> industries) {
        if (isBlank(major) || industries == null || industries.isEmpty()) {
            return null;
        }
        String normMajor = norm(major);
        String compactMajor = normMajor.replaceAll("\\s*([/&\\-])\\s*", "$1");

        for (Map.Entry<Integer, String> entry : industries.entrySet()) {
            String indNorm = norm(entry.getValue());
            String indCompact = indNorm.replaceAll("\\s*([/&\\-])\\s*", "$1");
            if (indCompact.equals(compactMajor) || indNorm.equals(normMajor)) {
                return entry.getKey();
            }
        }
        for (Map.Entry<Integer, String> entry : industries.entrySet()) {
            String indNorm = norm(entry.getValue());
            if (indNorm.contains(normMajor) || normMajor.contains(indNorm)) {
                return entry.getKey();
            }
        }

        String keyword = null;
        if (normMajor.contains("cong nghe thong tin") || normMajor.contains("ky thuat phan mem")
                || normMajor.contains("du lieu") || normMajor.contains("data")) {
            keyword = "cong nghe";
        } else if (normMajor.contains("ui") || normMajor.contains("ux")) {
            keyword = "ui/ux";
        } else if (normMajor.contains("ke toan") || normMajor.contains("kiem toan") || normMajor.contains("tai chinh")) {
            keyword = "ke toan";
        } else if (normMajor.contains("quan tri kinh doanh") || normMajor.contains("kinh te")) {
            keyword = "kinh doanh";
        } else if (normMajor.contains("cham soc khach hang") || normMajor.contains("ban hang")) {
            keyword = "ban hang";
        } else if (normMajor.contains("dieu duong") || normMajor.contains("y te") || normMajor.contains("suc khoe")) {
            keyword = "y te";
        } else if (normMajor.contains("xay dung") || normMajor.contains("kien truc")) {
            keyword = "xay dung";
        } else if (normMajor.contains("logistics") || normMajor.contains("xuat nhap khau")) {
            keyword = "logistics";
        }

        if (keyword != null) {
            for (Map.Entry<Integer, String> entry : industries.entrySet()) {
                if (norm(entry.getValue()).contains(keyword)) {
                    return entry.getKey();
                }
            }
        }
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private boolean hasEvaluatedSkills(List<Skill> candidateSkills) {
        if (candidateSkills == null || candidateSkills.isEmpty()) {
            return false;
        }
        for (Skill sk : candidateSkills) {
            if (sk.getLevel() != null && sk.getLevel() > 0) {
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