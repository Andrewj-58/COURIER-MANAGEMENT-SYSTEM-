package com.courier.servlet;

import com.courier.dao.UserDAO;
import com.courier.dao.UserDAOImpl;
import com.courier.model.User;
import com.courier.util.PasswordUtil;
import com.courier.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;

/** POST /login : verify credentials on the server, then create the session. */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private final UserDAO users = new UserDAOImpl();
    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String login = Validator.trim(req.getParameter("username"));
        String password = req.getParameter("password") == null ? "" : req.getParameter("password");

        if (login.isEmpty() || password.isEmpty() || login.length() > 100 || password.length() > 64) {
            fail(req, resp, "Enter your username (or email) and password.");
            return;
        }

        User user;
        try {
            user = users.findByUsernameOrEmail(login);
        } catch (SQLException e) {
            throw new ServletException("Database error during login", e);
        }

        if (user == null) {
            PasswordUtil.fakeVerify(password);          // same timing as a real check
            fail(req, resp, "Wrong username or password.");
            return;
        }
        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            fail(req, resp, "Wrong username or password.");   // generic message on purpose
            return;
        }

        // Authenticated: reuse/create the session, rotate its ID (session fixation defence)
        HttpSession session = req.getSession();
        req.changeSessionId();
        session.setMaxInactiveInterval(30 * 60);
        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("fullName", user.getFullName());
        session.setAttribute("phone", user.getPhone());
        session.setAttribute("role", user.getRole());

        byte[] token = new byte[24];
        RANDOM.nextBytes(token);
        session.setAttribute("csrf", Base64.getUrlEncoder().withoutPadding().encodeToString(token));

        String target = "ADMIN".equals(user.getRole()) ? "/admin/dashboard" : "/app/dashboard";
        resp.sendRedirect(req.getContextPath() + target);
    }

    private void fail(HttpServletRequest req, HttpServletResponse resp, String message)
            throws ServletException, IOException {
        req.setAttribute("loginError", message);
        resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }
}
