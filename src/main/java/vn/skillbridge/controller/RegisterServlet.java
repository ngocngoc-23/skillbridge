package vn.skillbridge.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.service.AuthService;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final AuthService auth = new AuthService();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, res);
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String name = req.getParameter("fullName"), email = req.getParameter("email");
        try {
            String e = auth.register(name, email, req.getParameter("password"), req.getParameter("confirm"), req.getParameter("terms") != null);
            req.getSession().setAttribute("pendingEmail", e);
            res.sendRedirect(req.getContextPath() + "/verify");
        } catch (AuthService.AuthException ex) {
            req.setAttribute("error", ex.getMessage()); req.setAttribute("fullName", name); req.setAttribute("email", email);
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, res);
        } catch (Exception ex) {
            throw new ServletException(ex);
        }
    }
}
