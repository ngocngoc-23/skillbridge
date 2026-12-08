package vn.skillbridge.controller;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.model.Job;
import vn.skillbridge.service.JobSearchService;
import vn.skillbridge.util.ValidationUtil;

/** UC05 - Tim kiem/loc tin. Tham so: q, industry, location, salary (trieu VND toi thieu), skill. */
@WebServlet("/search")
public class SearchServlet extends HttpServlet {
    private final JobSearchService svc = new JobSearchService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            String q = ValidationUtil.trim(req.getParameter("q"));
            Integer ind = ValidationUtil.toInt(req.getParameter("industry")), loc = ValidationUtil.toInt(req.getParameter("location"));
            Integer sal = ValidationUtil.toInt(req.getParameter("salary"));
            String skill = ValidationUtil.trim(req.getParameter("skill"));
            List<Job> jobs = svc.dao().search(q, ind, loc, sal, skill);
            req.setAttribute("jobs", jobs);
            req.setAttribute("q", q); req.setAttribute("industry", ind); req.setAttribute("location", loc);
            req.setAttribute("salary", sal); req.setAttribute("skill", skill);
            req.setAttribute("industries", svc.dao().industries());
            req.setAttribute("locations", svc.dao().locations());
            req.setAttribute("nav", "home");
            req.getRequestDispatcher("/WEB-INF/jsp/search.jsp").forward(req, res);
        } catch (Exception e) { throw new ServletException(e); }
    }
}
