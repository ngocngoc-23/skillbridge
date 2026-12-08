package vn.skillbridge.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.service.AuthService;

@WebServlet("/verify")
public class VerifyServlet extends HttpServlet {
    private final AuthService auth = new AuthService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = (String) req.getSession().getAttribute("pendingEmail");
        if (email == null) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        req.setAttribute("email", email);
        req.getRequestDispatcher("/WEB-INF/jsp/verify.jsp").forward(req, res);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession s = req.getSession();
        String email = (String) s.getAttribute("pendingEmail");
        if (email == null) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        try {
            if ("resend".equals(req.getParameter("action"))) {
                auth.resendOtp(email);
                req.setAttribute("info", "Đã gửi lại mã xác thực.");
            } else {
                auth.verifyOtp(email, req.getParameter("code"));
                s.removeAttribute("pendingEmail");
                s.setAttribute("flash", "Kích hoạt thành công. Hãy đăng nhập.");
                res.sendRedirect(req.getContextPath() + "/login");
                return;
            }
        } catch (AuthService.AuthException ex) {
            req.setAttribute("error", ex.getMessage());
        } catch (Exception ex) { throw new ServletException(ex); }
        req.setAttribute("email", email);
        req.getRequestDispatcher("/WEB-INF/jsp/verify.jsp").forward(req, res);
    }
}
