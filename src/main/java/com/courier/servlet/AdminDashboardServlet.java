package com.courier.servlet;

import com.courier.dao.CourierDAO;
import com.courier.dao.CourierDAOImpl;
import com.courier.dao.UserDAO;
import com.courier.dao.UserDAOImpl;
import com.courier.model.Courier;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** GET /admin/dashboard : totals, status breakdown and newest bookings. */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private final CourierDAO couriers = new CourierDAOImpl();
    private final UserDAO users = new UserDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            List<Courier> all = couriers.findAll(null, null);
            req.setAttribute("recent", all.subList(0, Math.min(6, all.size())));
            req.setAttribute("stats", couriers.countByStatus(null));
            req.setAttribute("revenue", couriers.totalRevenue());
            req.setAttribute("customerCount", users.countCustomers());
        } catch (SQLException e) {
            throw new ServletException("Database error loading admin dashboard", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }
}
