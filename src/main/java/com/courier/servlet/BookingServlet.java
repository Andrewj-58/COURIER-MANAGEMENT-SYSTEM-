package com.courier.servlet;

import com.courier.dao.CourierDAO;
import com.courier.dao.CourierDAOImpl;
import com.courier.model.Courier;
import com.courier.util.CostCalculator;
import com.courier.util.Validator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/** /app/book : GET shows the booking form, POST validates and saves a new booking. */
@WebServlet("/app/book")
public class BookingServlet extends HttpServlet {
    private final CourierDAO couriers = new CourierDAOImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/views/book.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Map<String, String> v = new LinkedHashMap<>();
        for (String f : Validator.BOOKING_FIELDS) v.put(f, Validator.trim(req.getParameter(f)));
        v.put("packageType", v.get("packageType").toUpperCase());
        v.put("serviceType", v.get("serviceType").toUpperCase());

        Map<String, String> errors = new LinkedHashMap<>();
        Validator.validateBooking(v, errors);

        if (!errors.isEmpty()) {
            req.setAttribute("errors", errors);
            req.getRequestDispatcher("/WEB-INF/views/book.jsp").forward(req, resp);
            return;
        }

        BigDecimal weight = Validator.parseWeight(v.get("weight"));
        Courier c = new Courier();
        c.setCustomerId((Integer) req.getSession(false).getAttribute("userId"));
        c.setSenderName(v.get("senderName"));
        c.setSenderPhone(v.get("senderPhone"));
        c.setSenderAddress(v.get("senderAddress"));
        c.setSenderCity(v.get("senderCity"));
        c.setSenderPincode(v.get("senderPincode"));
        c.setReceiverName(v.get("receiverName"));
        c.setReceiverPhone(v.get("receiverPhone"));
        c.setReceiverAddress(v.get("receiverAddress"));
        c.setReceiverCity(v.get("receiverCity"));
        c.setReceiverPincode(v.get("receiverPincode"));
        c.setPackageType(v.get("packageType"));
        c.setServiceType(v.get("serviceType"));
        c.setWeightKg(weight);
        c.setDescription(v.get("description"));
        c.setCost(CostCalculator.calculate(c.getServiceType(), c.getPackageType(), weight));

        try {
            String trackingNo = couriers.create(c);
            req.getSession(false).setAttribute("flash", "Booked! Your tracking number is " + trackingNo + ".");
        } catch (SQLException e) {
            throw new ServletException("Database error while booking", e);
        }
        resp.sendRedirect(req.getContextPath() + "/app/shipments");
    }
}
