package vn.skillbridge.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.service.AuthService;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {
    private final AuthService auth = new AuthService();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/forgot-password.jsp").forward(req, res);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = req.getParameter("email");
        try {
            auth.requestPasswordReset(email);
            req.getSession().setAttribute("resetEmail", email == null ? "" : email.trim().toLowerCase());
            res.sendRedirect(req.getContextPath() + "/reset-password");
        } catch (AuthService.AuthException ex) {
            req.setAttribute("error", ex.getMessage()); req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/jsp/forgot-password.jsp").forward(req, res);
        } catch (Exception ex) { throw new ServletException(ex); }
    }
}
