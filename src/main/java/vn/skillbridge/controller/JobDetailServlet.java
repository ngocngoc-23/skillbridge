package vn.skillbridge.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.dao.JobDAO;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.model.Job;
import vn.skillbridge.service.MatchingService;
import vn.skillbridge.util.ValidationUtil;

/** M05 - Chi tiet tin + do phu hop. Tinh khi xem roi ghi/cap nhat MATCH_RESULT. */
@WebServlet("/job")
public class JobDetailServlet extends HttpServlet {
    private final JobDAO jobs = new JobDAO();
    private final MatchingService matching = new MatchingService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        Integer id = ValidationUtil.toInt(req.getParameter("id"));
        try {
            Job job = id == null ? null : jobs.findOpenById(id);
            if (job == null) { res.sendError(404); return; }
            Candidate c = (Candidate) req.getSession().getAttribute("candidate");
            job.setMatch(matching.compute(c.getId(), job));
            req.setAttribute("job", job);
            req.setAttribute("isSaved", jobs.isJobSaved(c.getId(), job.getId()));
            req.setAttribute("nav", "home");
            req.getRequestDispatcher("/WEB-INF/jsp/job-detail.jsp").forward(req, res);
        } catch (Exception e) { throw new ServletException(e); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setContentType("application/json;charset=UTF-8");
        Candidate c = (Candidate) req.getSession().getAttribute("candidate");
        if (c == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            res.getWriter().write("{\"ok\":false,\"error\":\"UNAUTHORIZED\"}");
            return;
        }
        Integer jobId = ValidationUtil.toInt(req.getParameter("jobId"));
        if (jobId == null) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write("{\"ok\":false,\"error\":\"INVALID_JOB_ID\"}");
            return;
        }
        String action = req.getParameter("action");
        try {
            boolean saved;
            if ("unsave".equals(action)) {
                jobs.unsaveJob(c.getId(), jobId);
                saved = false;
            } else {
                jobs.saveJob(c.getId(), jobId);
                saved = true;
            }
            res.getWriter().write("{\"ok\":true,\"saved\":" + saved + "}");
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.getWriter().write("{\"ok\":false,\"error\":\"SERVER_ERROR\"}");
        }
    }
}
