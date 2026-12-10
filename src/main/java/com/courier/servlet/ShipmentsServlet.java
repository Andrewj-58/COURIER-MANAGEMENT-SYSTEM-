package com.courier.servlet;

import com.courier.dao.CourierDAO;
import com.courier.dao.CourierDAOImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** /app/shipments : GET lists the customer's bookings, POST cancels a booking that is still BOOKED. */
@WebServlet("/app/shipments")
public class ShipmentsServlet extends HttpServlet {
    private final CourierDAO couriers = new CourierDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int userId = (Integer) req.getSession(false).getAttribute("userId");
        try {
            req.setAttribute("shipments", couriers.findByCustomer(userId));
        } catch (SQLException e) {
            throw new ServletException("Database error loading shipments", e);
        }
        req.getRequestDispatcher("/WEB-INF/views/shipments.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        int userId = (Integer) session.getAttribute("userId");
        String message;
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            message = couriers.cancel(id, userId)
                    ? "Shipment cancelled."
                    : "That shipment can no longer be cancelled. Only bookings that have not been picked up can be.";
        } catch (NumberFormatException e) {
            message = "That shipment could not be found.";
        } catch (SQLException e) {
            throw new ServletException("Database error while cancelling", e);
        }
        session.setAttribute("flash", message);
        resp.sendRedirect(req.getContextPath() + "/app/shipments");
    }
}
