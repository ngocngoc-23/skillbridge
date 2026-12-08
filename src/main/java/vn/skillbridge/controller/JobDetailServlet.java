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
            req.setAttribute("nav", "home");
            req.getRequestDispatcher("/WEB-INF/jsp/job-detail.jsp").forward(req, res);
        } catch (Exception e) { throw new ServletException(e); }
    }
}
