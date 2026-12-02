package bank.controller;

import bank.database.CustomerDAO;
import bank.model.BankException;
import bank.model.Customer;
import java.util.function.Consumer;

public class LoginController {
    private final CustomerDAO customerDAO;

    public LoginController(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    public void login(String customerId, String password, Consumer<Customer> onSuccess, Consumer<String> onError) {
        try {
            onSuccess.accept(authenticate(customerId, password));
        } catch (BankException e) {
            onError.accept(e.getMessage());
        }
    }

    public Customer authenticate(String customerId, String password) {
        if (customerId == null || customerId.isBlank() || password == null || password.isEmpty())
            throw new BankException("Please enter your customer ID and password.");

        Customer c = customerDAO.findByUsername(customerId.trim().toUpperCase()).orElse(null);
        if (c == null || !c.verifyPassword(password)) throw new BankException("Invalid customer ID or password.");
        return c;
    }
}