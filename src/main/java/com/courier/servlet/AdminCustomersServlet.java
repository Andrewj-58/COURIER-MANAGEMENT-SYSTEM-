package com.courier.servlet;

import com.courier.dao.UserDAO;
import com.courier.dao.UserDAOImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** GET /admin/customers : every registered customer with their booking count. */
@WebServlet("/admin/customers")
public class AdminCustomersServlet extends HttpServlet {
    private final UserDAO users = new UserDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("customers", users.findCustomersWithBookingCounts());
        } catch (SQLException e) {
            throw new ServletException("Database error loading customers", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/customers.jsp").forward(req, resp);
    }
}
