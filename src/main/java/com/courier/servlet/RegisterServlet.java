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
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;

/** POST /register : validate, check uniqueness, store BCrypt hash, redirect to login. */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private final UserDAO users = new UserDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Map<String, String> v = new LinkedHashMap<>();
        for (String f : new String[] {"fullName", "email", "username", "phone"}) v.put(f, Validator.trim(req.getParameter(f)));
        v.put("email", v.get("email").toLowerCase());
        v.put("password", req.getParameter("password") == null ? "" : req.getParameter("password"));
        v.put("confirm", req.getParameter("confirm") == null ? "" : req.getParameter("confirm"));

        Map<String, String> errors = new LinkedHashMap<>();
        Validator.validateRegistration(v, errors);

        try {
            if (errors.isEmpty()) {
                if (users.existsByUsername(v.get("username"))) errors.put("username", "That username is already taken.");
                if (users.existsByEmail(v.get("email")))       errors.put("email", "An account with this email already exists.");
            }
            if (errors.isEmpty()) {
                User u = new User();
                u.setFullName(v.get("fullName"));
                u.setEmail(v.get("email"));
                u.setUsername(v.get("username"));
                u.setPhone(v.get("phone"));
                u.setRole("CUSTOMER");
                u.setPasswordHash(PasswordUtil.hash(v.get("password")));
                try {
                    users.create(u);
                } catch (SQLIntegrityConstraintViolationException race) {
                    errors.put("username", "That username or email is already registered.");
                }
            }
        } catch (SQLException e) {
            throw new ServletException("Database error during registration", e);
        }

        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/login.jsp?registered=1");
    }
}
