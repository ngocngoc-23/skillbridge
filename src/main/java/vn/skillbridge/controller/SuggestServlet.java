package vn.skillbridge.controller;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.model.Job;
import vn.skillbridge.service.JobSearchService;
import vn.skillbridge.util.ValidationUtil;

/** M04 - Goi y viec lam: vong tron = diem cao nhat trong danh sach, danh sach sap giam dan. */
@WebServlet("/suggest")
public class SuggestServlet extends HttpServlet {
    private final JobSearchService svc = new JobSearchService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Candidate c = (Candidate) req.getSession().getAttribute("candidate");
            Integer ind = ValidationUtil.toInt(req.getParameter("industry"));
            List<Job> jobs = svc.suggest(c.getId(), ind);
            int top = 0;
            for (Job j : jobs) if (j.getMatch().isComputed()) { top = j.getMatch().getPercent(); break; }
            req.setAttribute("jobs", jobs); req.setAttribute("top", top); req.setAttribute("industry", ind);
            req.setAttribute("industries", svc.dao().industries());
            req.setAttribute("nav", "suggest");
            req.getRequestDispatcher("/WEB-INF/jsp/suggest.jsp").forward(req, res);
        } catch (Exception e) { throw new ServletException(e); }
    }
}
