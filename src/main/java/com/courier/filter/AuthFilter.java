package com.courier.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Guards every protected URL (/app/* and /admin/*):
 *  1. no session / no userId  -> redirect to login
 *  2. /admin/* needs role ADMIN -> otherwise 403
 *  3. POST requests must carry the session's CSRF token
 *  4. responses are never cached, so Back after logout shows nothing sensitive
 */
@WebFilter(urlPatterns = {"/app/*", "/admin/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        res.setHeader("Pragma", "no-cache");
        res.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp?required=1");
            return;
        }

        if (req.getServletPath().startsWith("/admin") && !"ADMIN".equals(session.getAttribute("role"))) {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrators only.");
            return;
        }

        if ("POST".equalsIgnoreCase(req.getMethod())) {
            String expected = (String) session.getAttribute("csrf");
            String actual = req.getParameter("csrf");
            if (expected == null || actual == null || !MessageDigest.isEqual(
                    expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8))) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Your form expired. Go back, reload and try again.");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
