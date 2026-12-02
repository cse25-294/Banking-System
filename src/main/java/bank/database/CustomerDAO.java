package bank.database;

import bank.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class CustomerDAO {
    public Optional<Customer> findByUsername(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT customer_id, password_hash FROM customers WHERE UPPER(customer_id) = UPPER(?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Customer(rs.getString("customer_id"), rs.getString("password_hash")));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to query customer " + customerId, e);
        }
    }
}
