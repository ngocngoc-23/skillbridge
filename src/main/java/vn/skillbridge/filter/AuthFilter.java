package vn.skillbridge.filter;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

/** Chan trang khi chua dang nhap + kiem tra CSRF token cho moi POST. */
@WebFilter("/*")
public class AuthFilter implements Filter {
    private static final SecureRandom RND = new SecureRandom();

    @Override public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq; HttpServletResponse res = (HttpServletResponse) rs;
        req.setCharacterEncoding("UTF-8");
        String path = req.getServletPath();
        if (path.startsWith("/assets/")) { chain.doFilter(rq, rs); return; }

        HttpSession session = req.getSession(true);
        String csrf = (String) session.getAttribute("csrf");
        if (csrf == null) { byte[] b = new byte[24]; RND.nextBytes(b); csrf = Base64.getUrlEncoder().withoutPadding().encodeToString(b); session.setAttribute("csrf", csrf); }
        req.setAttribute("csrf", csrf);

        if ("POST".equalsIgnoreCase(req.getMethod()) && !csrf.equals(req.getParameter("_csrf"))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "CSRF token không hợp lệ");
            return;
        }
        boolean isPublic = path.equals("/login") || path.equals("/register") || path.equals("/verify") || path.equals("/forgot-password") || path.equals("/reset-password");
        boolean loggedIn = session.getAttribute("candidate") != null;
        if (!isPublic && !loggedIn) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        if (isPublic && loggedIn && !"POST".equalsIgnoreCase(req.getMethod())) { res.sendRedirect(req.getContextPath() + "/home"); return; }
        res.setHeader("Cache-Control", "no-store");
        chain.doFilter(rq, rs);
    }
}
