package bank.dao;

import bank.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** CRUD operations for the customers table. */
public class CustomerDAO {

    // ---- Create ----
    public void insert(Customer c) {
        String sql = "INSERT INTO customers (customer_id, first_name, surname, address, phone_number, password_hash) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getCustomerId());
            ps.setString(2, c.getFirstName());
            ps.setString(3, c.getSurname());
            ps.setString(4, c.getAddress());
            ps.setString(5, c.getPhoneNumber());
            ps.setString(6, c.getPasswordHash());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save customer " + c.getCustomerId(), e);
        }
    }

    // ---- Read ----
    /** The customer ID is the login username. */
    public Optional<Customer> findByUsername(String username) { return findById(username); }

    public Optional<Customer> findById(String id) {
        try (PreparedStatement ps = Database.getConnection().prepareStatement("SELECT * FROM customers WHERE customer_id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read customer " + id, e);
        }
    }

    public List<Customer> findAll() {
        List<Customer> list = new ArrayList<>();
        try (Statement st = Database.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM customers ORDER BY customer_id")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            throw new DataAccessException("Could not list customers", e);
        }
        return list;
    }

    public int count() {
        try (Statement st = Database.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM customers")) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("Could not count customers", e);
        }
    }

    /** Next free ID, e.g. C1001, C1002 ... */
    public String nextCustomerId() {
        try (Statement st = Database.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT MAX(CAST(SUBSTRING(customer_id, 2) AS INT)) FROM customers")) {
            rs.next();
            int max = rs.getInt(1);
            return "C" + (rs.wasNull() ? 1001 : max + 1);
        } catch (SQLException e) {
            throw new DataAccessException("Could not generate customer ID", e);
        }
    }

    // ---- Update ----
    public void update(Customer c) {
        String sql = "UPDATE customers SET first_name=?, surname=?, address=?, phone_number=?, password_hash=? WHERE customer_id=?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getFirstName());
            ps.setString(2, c.getSurname());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getPhoneNumber());
            ps.setString(5, c.getPasswordHash());
            ps.setString(6, c.getCustomerId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update customer " + c.getCustomerId(), e);
        }
    }

    // ---- Delete (accounts and transactions go with the customer: ON DELETE CASCADE) ----
    public void delete(String id) {
        try (PreparedStatement ps = Database.getConnection().prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete customer " + id, e);
        }
    }

    private Customer map(ResultSet rs) throws SQLException {
        return Customer.restore(rs.getString("customer_id"), rs.getString("first_name"), rs.getString("surname"),
                rs.getString("address"), rs.getString("phone_number"), rs.getString("password_hash"));
    }
}
