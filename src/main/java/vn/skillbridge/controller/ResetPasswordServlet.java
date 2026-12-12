package vn.skillbridge.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.service.AuthService;

@WebServlet("/reset-password")
public class ResetPasswordServlet extends HttpServlet {
    private final AuthService auth = new AuthService();
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = (String) req.getSession().getAttribute("resetEmail");
        if (email == null) { res.sendRedirect(req.getContextPath() + "/forgot-password"); return; }
        req.setAttribute("email", email);
        req.getRequestDispatcher("/WEB-INF/jsp/reset-password.jsp").forward(req, res);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession();
        String email = (String) session.getAttribute("resetEmail");
        if (email == null) { res.sendRedirect(req.getContextPath() + "/forgot-password"); return; }
        try {
            auth.resetPassword(email, req.getParameter("code"), req.getParameter("password"), req.getParameter("confirm"));
            session.removeAttribute("resetEmail"); session.setAttribute("flash", "Đổi mật khẩu thành công. Vui lòng đăng nhập.");
            res.sendRedirect(req.getContextPath() + "/login");
        } catch (AuthService.AuthException ex) {
            req.setAttribute("error", ex.getMessage()); req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/jsp/reset-password.jsp").forward(req, res);
        } catch (Exception ex) { throw new ServletException(ex); }
    }
}
