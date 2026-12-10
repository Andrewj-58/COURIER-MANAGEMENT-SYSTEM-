package com.courier.dao;

import com.courier.model.Courier;
import com.courier.model.ShipmentStatus;
import com.courier.model.TrackingEvent;
import com.courier.util.DBConnection;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.*;
import java.util.*;

public class CourierDAOImpl implements CourierDAO {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String SELECT =
            "SELECT c.*, u.full_name AS customer_name FROM couriers c JOIN users u ON u.id = c.customer_id ";

    // ---------------------------------------------------------------- create
    @Override
    public String create(Courier k) throws SQLException {
        String sql = "INSERT INTO couriers(tracking_no,customer_id,sender_name,sender_phone,sender_address,sender_city,"
                + "sender_pincode,receiver_name,receiver_phone,receiver_address,receiver_city,receiver_pincode,"
                + "package_type,weight_kg,service_type,description,cost) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                for (int attempt = 0; attempt < 5; attempt++) {
                    String trackingNo = newTrackingNo();
                    try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        int i = 1;
                        ps.setString(i++, trackingNo);
                        ps.setInt(i++, k.getCustomerId());
                        ps.setString(i++, k.getSenderName());
                        ps.setString(i++, k.getSenderPhone());
                        ps.setString(i++, k.getSenderAddress());
                        ps.setString(i++, k.getSenderCity());
                        ps.setString(i++, k.getSenderPincode());
                        ps.setString(i++, k.getReceiverName());
                        ps.setString(i++, k.getReceiverPhone());
                        ps.setString(i++, k.getReceiverAddress());
                        ps.setString(i++, k.getReceiverCity());
                        ps.setString(i++, k.getReceiverPincode());
                        ps.setString(i++, k.getPackageType());
                        ps.setBigDecimal(i++, k.getWeightKg());
                        ps.setString(i++, k.getServiceType());
                        ps.setString(i++, k.getDescription().isEmpty() ? null : k.getDescription());
                        ps.setBigDecimal(i, k.getCost());
                        ps.executeUpdate();
                        int id;
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            id = keys.getInt(1);
                        }
                        addEvent(c, id, "BOOKED", k.getSenderCity(), "Booking confirmed. Waiting for pickup.");
                        c.commit();
                        return trackingNo;
                    } catch (SQLIntegrityConstraintViolationException dup) {
                        c.rollback(); // tracking number collision: try another one
                    }
                }
                throw new SQLException("Could not generate a unique tracking number");
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private String newTrackingNo() {
        StringBuilder sb = new StringBuilder("CMS");
        for (int i = 0; i < 10; i++) sb.append(RANDOM.nextInt(10));
        return sb.toString();
    }

    private void addEvent(Connection c, int courierId, String status, String location, String note) throws SQLException {
        String sql = "INSERT INTO tracking_events(courier_id,status,location,note) VALUES(?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courierId);
            ps.setString(2, status);
            ps.setString(3, location);
            ps.setString(4, note == null || note.isEmpty() ? null : note);
            ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------------- reads
    @Override public Courier findByTrackingNo(String trackingNo) throws SQLException {
        return one(SELECT + "WHERE c.tracking_no = ?", trackingNo);
    }

    @Override public Courier findById(int id) throws SQLException {
        return one(SELECT + "WHERE c.id = ?", id);
    }

    private Courier one(String sql, Object param) throws SQLException {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? map(rs) : null; }
        }
    }

    @Override public List<Courier> findByCustomer(int customerId) throws SQLException {
        return many(SELECT + "WHERE c.customer_id = ? ORDER BY c.created_at DESC, c.id DESC", List.of(customerId));
    }

    @Override public List<Courier> findAll(String status, String search) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (status != null && !status.isEmpty()) {
            sql.append("AND c.status = ? ");
            params.add(status);
        }
        if (search != null && !search.isEmpty()) {
            sql.append("AND (c.tracking_no LIKE ? OR c.sender_name LIKE ? OR c.receiver_name LIKE ? OR u.full_name LIKE ?) ");
            String like = "%" + search + "%";
            for (int i = 0; i < 4; i++) params.add(like);
        }
        sql.append("ORDER BY c.created_at DESC, c.id DESC LIMIT 200");
        return many(sql.toString(), params);
    }

    private List<Courier> many(String sql, List<Object> params) throws SQLException {
        List<Courier> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override public List<TrackingEvent> getEvents(int courierId) throws SQLException {
        String sql = "SELECT * FROM tracking_events WHERE courier_id = ? ORDER BY created_at DESC, id DESC";
        List<TrackingEvent> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, courierId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TrackingEvent e = new TrackingEvent();
                    e.setId(rs.getInt("id"));
                    e.setCourierId(rs.getInt("courier_id"));
                    e.setStatus(rs.getString("status"));
                    e.setLocation(rs.getString("location"));
                    e.setNote(rs.getString("note"));
                    e.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(e);
                }
            }
        }
        return list;
    }

    // ---------------------------------------------------------------- writes
    @Override
    public boolean updateStatus(int courierId, String status, String location, String note) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                String current;
                try (PreparedStatement ps = c.prepareStatement("SELECT status FROM couriers WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, courierId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { c.rollback(); return false; }
                        current = rs.getString(1);
                    }
                }
                ShipmentStatus cur = ShipmentStatus.parse(current);
                if (cur == null || cur.isTerminal()) { c.rollback(); return false; }
                try (PreparedStatement ps = c.prepareStatement("UPDATE couriers SET status = ? WHERE id = ?")) {
                    ps.setString(1, status);
                    ps.setInt(2, courierId);
                    ps.executeUpdate();
                }
                addEvent(c, courierId, status, location, note);
                c.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean cancel(int courierId, int customerId) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                int rows;
                String city = "";
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE couriers SET status = 'CANCELLED' WHERE id = ? AND customer_id = ? AND status = 'BOOKED'")) {
                    ps.setInt(1, courierId);
                    ps.setInt(2, customerId);
                    rows = ps.executeUpdate();
                }
                if (rows == 1) {
                    try (PreparedStatement ps = c.prepareStatement("SELECT sender_city FROM couriers WHERE id = ?")) {
                        ps.setInt(1, courierId);
                        try (ResultSet rs = ps.executeQuery()) { if (rs.next()) city = rs.getString(1); }
                    }
                    addEvent(c, courierId, "CANCELLED", city, "Cancelled by the customer before pickup.");
                }
                c.commit();
                return rows == 1;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ----------------------------------------------------------------- stats
    @Override
    public Map<String, Integer> countByStatus(Integer customerId) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (ShipmentStatus s : ShipmentStatus.values()) map.put(s.name(), 0);
        String sql = "SELECT status, COUNT(*) FROM couriers " + (customerId != null ? "WHERE customer_id = ? " : "")
                   + "GROUP BY status";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (customerId != null) ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
            }
        }
        int total = 0;
        for (int n : map.values()) total += n;
        map.put("TOTAL", total);
        return map;
    }

    @Override
    public BigDecimal totalRevenue() throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(cost),0) FROM couriers WHERE status <> 'CANCELLED'");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    // --------------------------------------------------------------- mapping
    private Courier map(ResultSet rs) throws SQLException {
        Courier k = new Courier();
        k.setId(rs.getInt("id"));
        k.setTrackingNo(rs.getString("tracking_no"));
        k.setCustomerId(rs.getInt("customer_id"));
        k.setCustomerName(rs.getString("customer_name"));
        k.setSenderName(rs.getString("sender_name"));
        k.setSenderPhone(rs.getString("sender_phone"));
        k.setSenderAddress(rs.getString("sender_address"));
        k.setSenderCity(rs.getString("sender_city"));
        k.setSenderPincode(rs.getString("sender_pincode"));
        k.setReceiverName(rs.getString("receiver_name"));
        k.setReceiverPhone(rs.getString("receiver_phone"));
        k.setReceiverAddress(rs.getString("receiver_address"));
        k.setReceiverCity(rs.getString("receiver_city"));
        k.setReceiverPincode(rs.getString("receiver_pincode"));
        k.setPackageType(rs.getString("package_type"));
        k.setWeightKg(rs.getBigDecimal("weight_kg"));
        k.setServiceType(rs.getString("service_type"));
        k.setDescription(rs.getString("description"));
        k.setCost(rs.getBigDecimal("cost"));
        k.setStatus(rs.getString("status"));
        k.setCreatedAt(rs.getTimestamp("created_at"));
        k.setUpdatedAt(rs.getTimestamp("updated_at"));
        return k;
    }
}
