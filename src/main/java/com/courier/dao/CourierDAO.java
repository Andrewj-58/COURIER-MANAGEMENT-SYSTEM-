package com.courier.dao;

import com.courier.model.Courier;
import com.courier.model.TrackingEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/** Data-access contract for courier bookings and their tracking history. */
public interface CourierDAO {
    /** Saves the booking, generates its tracking number and writes the first tracking event. */
    String create(Courier courier) throws SQLException;
    Courier findByTrackingNo(String trackingNo) throws SQLException;
    Courier findById(int id) throws SQLException;
    List<Courier> findByCustomer(int customerId) throws SQLException;
    List<Courier> findAll(String status, String search) throws SQLException;
    List<TrackingEvent> getEvents(int courierId) throws SQLException;
    /** @return false if the shipment is already delivered/cancelled (no change made). */
    boolean updateStatus(int courierId, String status, String location, String note) throws SQLException;
    /** Cancels only when the shipment belongs to the customer and is still BOOKED. */
    boolean cancel(int courierId, int customerId) throws SQLException;
    /** Counts per status; pass null to count every customer's shipments. */
    Map<String, Integer> countByStatus(Integer customerId) throws SQLException;
    BigDecimal totalRevenue() throws SQLException;
}
