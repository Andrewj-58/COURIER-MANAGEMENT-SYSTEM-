package com.courier.dao;

import com.courier.model.User;
import java.sql.SQLException;
import java.util.List;

/** Data-access contract for user accounts. */
public interface UserDAO {
    int create(User user) throws SQLException;
    User findByUsernameOrEmail(String login) throws SQLException;
    boolean existsByUsername(String username) throws SQLException;
    boolean existsByEmail(String email) throws SQLException;
    boolean existsAdmin() throws SQLException;
    List<User> findCustomersWithBookingCounts() throws SQLException;
    int countCustomers() throws SQLException;
}
