package com.courier.servlet;

import com.courier.dao.CourierDAO;
import com.courier.dao.CourierDAOImpl;
import com.courier.model.Courier;
import com.courier.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/** GET /track?no=CMS... : public tracking page (shows cities and status only, no personal data). */
@WebServlet("/track")
public class TrackServlet extends HttpServlet {
    private final CourierDAO couriers = new CourierDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String no = Validator.trim(req.getParameter("no")).toUpperCase();
        if (!no.isEmpty()) {
            if (!Validator.TRACKING.matcher(no).matches()) {
                req.setAttribute("trackError", "Tracking numbers look like CMS followed by 10 digits.");
            } else {
                try {
                    Courier c = couriers.findByTrackingNo(no);
                    if (c == null) {
                        req.setAttribute("trackError", "No shipment found for " + no + ". Check the number and try again.");
                    } else {
                        req.setAttribute("shipment", c);
                        req.setAttribute("events", couriers.getEvents(c.getId()));
                    }
                } catch (SQLException e) {
                    throw new ServletException("Database error while tracking", e);
                }
            }
        }
        req.setAttribute("trackNo", no);
        req.getRequestDispatcher("/WEB-INF/views/track.jsp").forward(req, resp);
    }
}
