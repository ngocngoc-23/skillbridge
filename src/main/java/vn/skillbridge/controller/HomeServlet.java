package vn.skillbridge.controller;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.model.Job;
import vn.skillbridge.service.JobSearchService;

/** M01 - Trang chu: o tim kiem + danh sach viec noi bat. */
@WebServlet(urlPatterns = {"/home", ""})
public class HomeServlet extends HttpServlet {
    private final JobSearchService svc = new JobSearchService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            List<Job> all = svc.dao().search(null, null, null, null, null);
            int limit = Math.min(all.size(), 10);
            req.setAttribute("jobs", all.subList(0, limit));
            req.setAttribute("industries", svc.dao().industries());
            req.setAttribute("locations", svc.dao().locations());
            req.setAttribute("nav", "home");
            req.getRequestDispatcher("/WEB-INF/jsp/home.jsp").forward(req, res);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}