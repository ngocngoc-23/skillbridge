package vn.skillbridge.controller;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import vn.skillbridge.dao.AccountDAO;
import vn.skillbridge.model.Account;
import vn.skillbridge.model.Candidate;
import vn.skillbridge.service.AuthService;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final int REMEMBER_EMAIL_SECONDS = 30 * 24 * 60 * 60;
    private final AuthService auth = new AuthService();
    private final AccountDAO accounts = new AccountDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession s = req.getSession();
        Object flash = s.getAttribute("flash");
        if (flash != null) { req.setAttribute("info", flash); s.removeAttribute("flash"); }
        String savedEmail = readRememberedEmail(req);
        if (savedEmail != null) req.setAttribute("rememberEmail", savedEmail);
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, res);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String email = req.getParameter("email");
        updateRememberEmailCookie(req, res, email);
        try {
            Account a = auth.login(email, req.getParameter("password"));
            Candidate c = accounts.findCandidateByAccount(a.getId());
            if (c == null) throw new AuthService.AuthException("Tài khoản này không phải tài khoản ứng viên.");
            req.getSession().invalidate();
            HttpSession s = req.getSession(true);
            s.setAttribute("account", a);
            s.setAttribute("candidate", c);
            res.sendRedirect(req.getContextPath() + "/home");
        } catch (AuthService.PendingException ex) {
            req.getSession().setAttribute("pendingEmail", ex.email);
            res.sendRedirect(req.getContextPath() + "/verify");
        } catch (AuthService.AuthException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("email", email);
            if ("on".equals(req.getParameter("rememberMe")) && email != null) req.setAttribute("rememberEmail", email);
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, res);
        } catch (Exception ex) {
            throw new ServletException(ex);
        }
    }

    private String readRememberedEmail(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if ("rememberEmail".equals(cookie.getName())) {
                try { return URLDecoder.decode(cookie.getValue(), StandardCharsets.UTF_8.name()); }
                catch (Exception ignored) { return null; }
            }
        }
        return null;
    }

    private void updateRememberEmailCookie(HttpServletRequest req, HttpServletResponse res, String email) throws IOException {
        Cookie cookie;
        if ("on".equals(req.getParameter("rememberMe")) && email != null && !email.trim().isEmpty()) {
            cookie = new Cookie("rememberEmail", URLEncoder.encode(email.trim(), StandardCharsets.UTF_8.name()));
            cookie.setMaxAge(REMEMBER_EMAIL_SECONDS);
        } else {
            cookie = new Cookie("rememberEmail", "");
            cookie.setMaxAge(0);
        }
        String path = req.getContextPath().isEmpty() ? "/" : req.getContextPath();
        cookie.setPath(path);
        cookie.setHttpOnly(true);
        cookie.setSecure(req.isSecure());
        res.addCookie(cookie);
    }
}
