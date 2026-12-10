package com.courier.servlet;

import com.courier.dao.CourierDAO;
import com.courier.dao.CourierDAOImpl;
import com.courier.model.Courier;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** GET /app/dashboard : customer home with stats and the latest shipments. */
@WebServlet("/app/dashboard")
public class DashboardServlet extends HttpServlet {
    private final CourierDAO couriers = new CourierDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if ("ADMIN".equals(session.getAttribute("role"))) {
            resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
            return;
        }
        int userId = (Integer) session.getAttribute("userId");
        try {
            List<Courier> all = couriers.findByCustomer(userId);
            req.setAttribute("recent", all.subList(0, Math.min(5, all.size())));
            req.setAttribute("stats", couriers.countByStatus(userId));
        } catch (SQLException e) {
            throw new ServletException("Database error loading dashboard", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);
    }
}
