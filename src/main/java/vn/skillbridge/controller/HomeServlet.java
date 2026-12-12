package vn.skillbridge.controller;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.model.Job;
import vn.skillbridge.service.JobSearchService;

/** M01 - Trang chu: o tim kiem + danh sach viec noi bat / ket qua loc. */
@WebServlet(urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {
    private final JobSearchService svc = new JobSearchService();

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Integer parseIntOrNull(String value) {
        String s = trimToNull(value);
        if (s == null) return null;
        try {
            return Integer.valueOf(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Chuyen gia tri salary (vd: "0-5", "5-10", "10-15", "15-20", "20-30", "30-" hoac so) sang minSalary (Integer). */
    private Integer parseMinSalary(String salaryParam) {
        String s = trimToNull(salaryParam);
        if (s == null || "negotiable".equalsIgnoreCase(s)) return null;

        if ("0-5".equals(s)) return 0;
        if ("5-10".equals(s)) return 5;
        if ("10-15".equals(s)) return 10;
        if ("15-20".equals(s)) return 15;
        if ("20-30".equals(s)) return 20;
        if ("30-".equals(s)) return 30;

        int dashIdx = s.indexOf('-');
        String head = dashIdx >= 0 ? s.substring(0, dashIdx).trim() : s;
        try {
            int val = Integer.parseInt(head);
            return Math.max(0, val);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Lay can tren cho khoang luong (vd: "5-10" -> 10, "30-" -> null). */
    private Integer parseMaxSalary(String salaryParam) {
        String s = trimToNull(salaryParam);
        if (s == null || "negotiable".equalsIgnoreCase(s)) return null;

        if ("0-5".equals(s)) return 5;
        if ("5-10".equals(s)) return 10;
        if ("10-15".equals(s)) return 15;
        if ("15-20".equals(s)) return 20;
        if ("20-30".equals(s)) return 30;
        if ("30-".equals(s)) return null;

        int dashIdx = s.indexOf('-');
        if (dashIdx < 0) return null;
        String tail = s.substring(dashIdx + 1).trim();
        if (tail.isEmpty()) return null;
        try {
            return Integer.valueOf(tail);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setCharacterEncoding("UTF-8");

            String q = trimToNull(req.getParameter("q"));
            String industryStr = trimToNull(req.getParameter("industry"));
            String locationStr = trimToNull(req.getParameter("location"));
            String salaryStr = trimToNull(req.getParameter("salary"));
            String skill = trimToNull(req.getParameter("skill"));

            Integer industryId = parseIntOrNull(industryStr);
            Integer locationId = parseIntOrNull(locationStr);
            boolean negotiableOnly = "negotiable".equalsIgnoreCase(salaryStr);
            Integer minSalary = negotiableOnly ? null : parseMinSalary(salaryStr);
            Integer maxSalary = negotiableOnly ? null : parseMaxSalary(salaryStr);

            boolean hasFilter = (q != null || industryId != null || locationId != null
                    || minSalary != null || maxSalary != null || negotiableOnly || skill != null);

            List<Job> matched = svc.dao().search(q, industryId, locationId, minSalary, maxSalary, negotiableOnly, skill);

            req.setAttribute("jobs", matched);
            req.setAttribute("q", q);
            req.setAttribute("industry", industryStr);
            req.setAttribute("location", locationStr);
            req.setAttribute("salary", salaryStr);
            req.setAttribute("skill", skill);
            req.setAttribute("hasFilter", hasFilter);
            req.setAttribute("totalMatched", matched.size());
            req.setAttribute("industries", svc.dao().industries());
            req.setAttribute("locations", svc.dao().locations());
            req.setAttribute("nav", "home");
            req.getRequestDispatcher("/WEB-INF/jsp/home.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}