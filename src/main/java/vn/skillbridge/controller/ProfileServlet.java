package vn.skillbridge.controller;

import java.io.IOException;
import java.util.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.dao.JobDAO;
import vn.skillbridge.dao.SkillDAO;
import vn.skillbridge.model.Job;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.model.Skill;

/** M02 - Ho so: tab "Thong tin co ban" (chi doc) va tab "Ky nang" (thang 0-5). */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private final SkillDAO skills = new SkillDAO();
    private final JobDAO jobs = new JobDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try { show(req, res); } catch (Exception e) { throw new ServletException(e); }
    }
    private void show(HttpServletRequest req, HttpServletResponse res) throws Exception {
        Candidate c = (Candidate) req.getSession().getAttribute("candidate");
        req.setAttribute("tab", "skills".equals(req.getParameter("tab")) ? "skills" : "basic");
        req.setAttribute("skillList", skills.listWithLevels(c.getId()));
        List<Job> open = jobs.listOpen(null);
        req.setAttribute("openJobs", open.size() > 3 ? open.subList(0, 3) : open);
        req.setAttribute("nav", "profile");
        req.getRequestDispatcher("/WEB-INF/jsp/profile.jsp").forward(req, res);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            Candidate c = (Candidate) req.getSession().getAttribute("candidate");
            Map<Integer, Integer> levels = new LinkedHashMap<>();
            for (Skill s : skills.listWithLevels(c.getId())) {            // chi nhan skill_id co trong danh muc
                String v = req.getParameter("level_" + s.getId());
                if (v == null) continue;
                v = v.trim();
                if (v.isEmpty()) { levels.put(s.getId(), null); continue; }
                int lv;
                try { lv = Integer.parseInt(v); } catch (NumberFormatException e) { res.sendError(400, "Mức kỹ năng không hợp lệ"); return; }
                if (lv < 0 || lv > 5) { res.sendError(400, "Mức kỹ năng phải từ 0 đến 5"); return; }
                levels.put(s.getId(), lv);
            }
            skills.saveLevels(c.getId(), levels);
            req.setAttribute("info", "Đã lưu kỹ năng.");
            show(req, res);
        } catch (Exception e) { throw new ServletException(e); }
    }
}
