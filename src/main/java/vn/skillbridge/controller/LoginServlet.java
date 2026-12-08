package vn.skillbridge.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.dao.AccountDAO;
import vn.skillbridge.model.Account;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.service.AuthService;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final AuthService auth = new AuthService();
    private final AccountDAO accounts = new AccountDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession s = req.getSession();
        Object flash = s.getAttribute("flash");
        if (flash != null) { req.setAttribute("info", flash); s.removeAttribute("flash"); }
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, res);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = req.getParameter("email");
        try {
            Account a = auth.login(email, req.getParameter("password"));
            Candidate c = accounts.findCandidateByAccount(a.getId());
            if (c == null) throw new AuthService.AuthException("Tài khoản này không phải tài khoản ứng viên.");
            req.getSession().invalidate();                       // chong session fixation
            HttpSession s = req.getSession(true);
            s.setAttribute("account", a); s.setAttribute("candidate", c);
            res.sendRedirect(req.getContextPath() + "/home");
        } catch (AuthService.PendingException ex) {
            req.getSession().setAttribute("pendingEmail", ex.email);
            res.sendRedirect(req.getContextPath() + "/verify");
        } catch (AuthService.AuthException ex) {
            req.setAttribute("error", ex.getMessage()); req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, res);
        } catch (Exception ex) { throw new ServletException(ex); }
    }
}
