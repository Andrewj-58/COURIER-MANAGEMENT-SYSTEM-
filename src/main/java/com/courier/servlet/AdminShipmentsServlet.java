package com.courier.servlet;

import com.courier.dao.CourierDAO;
import com.courier.dao.CourierDAOImpl;
import com.courier.model.ShipmentStatus;
import com.courier.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

/** /admin/shipments : GET lists/filters every booking, POST records a new delivery status. */
@WebServlet("/admin/shipments")
public class AdminShipmentsServlet extends HttpServlet {
    private final CourierDAO couriers = new CourierDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String status = Validator.trim(req.getParameter("status")).toUpperCase();
        String q = Validator.trim(req.getParameter("q"));
        if (ShipmentStatus.parse(status) == null) status = "";
        if (q.length() > 60) q = q.substring(0, 60);
        try {
            req.setAttribute("shipments", couriers.findAll(status, q));
        } catch (SQLException e) {
            throw new ServletException("Database error loading shipments", e);
        }
        req.setAttribute("statuses", ShipmentStatus.values());
        req.setAttribute("filterStatus", status);
        req.setAttribute("filterQ", q);
        req.getRequestDispatcher("/WEB-INF/views/admin/shipments.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(false);
        ShipmentStatus status = ShipmentStatus.parse(req.getParameter("status"));
        String location = Validator.trim(req.getParameter("location"));
        String note = Validator.trim(req.getParameter("note"));
        String message;

        if (status == null) {
            message = "Choose a valid status.";
        } else if (location.length() < 2 || location.length() > 80) {
            message = "Enter the current location (2-80 characters).";
        } else if (note.length() > 150) {
            message = "Keep the note under 150 characters.";
        } else {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                message = couriers.updateStatus(id, status.name(), location, note)
                        ? "Status updated to " + status.getLabel() + "."
                        : "This shipment is already delivered or cancelled, so it can't be changed.";
            } catch (NumberFormatException e) {
                message = "Shipment not found.";
            } catch (SQLException e) {
                throw new ServletException("Database error while updating status", e);
            }
        }
        session.setAttribute("flash", message);

        // keep the admin's current filter after the update
        String back = req.getContextPath() + "/admin/shipments";
        String fs = Validator.trim(req.getParameter("fs"));
        String fq = Validator.trim(req.getParameter("fq"));
        StringBuilder qs = new StringBuilder();
        if (ShipmentStatus.parse(fs) != null) qs.append("status=").append(fs.toUpperCase());
        if (!fq.isEmpty()) {
            if (qs.length() > 0) qs.append('&');
            qs.append("q=").append(URLEncoder.encode(fq.length() > 60 ? fq.substring(0, 60) : fq, StandardCharsets.UTF_8));
        }
        resp.sendRedirect(qs.length() > 0 ? back + "?" + qs : back);
    }
}
