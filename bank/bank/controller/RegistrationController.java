package bank.controller;

import bank.dao.CustomerDAO;
import bank.model.BankException;
import bank.model.Customer;

/** Validates registration input and creates the Customer. */
public class RegistrationController {
    public static final int MIN_PASSWORD_LENGTH = 6;
    private final CustomerDAO customerDAO;

    public RegistrationController(CustomerDAO customerDAO) { this.customerDAO = customerDAO; }

    public Customer register(String firstName, String surname, String address, String phone,
                             String password, String confirmPassword) {
        require(firstName, "First name");
        require(surname, "Surname");
        require(address, "Address");
        require(phone, "Phone number");
        if (!phone.trim().matches("\\+?[0-9 ]{7,15}")) throw new BankException("Phone number must contain 7 to 15 digits.");
        if (password == null || password.length() < MIN_PASSWORD_LENGTH)
            throw new BankException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters long.");
        if (!password.equals(confirmPassword)) throw new BankException("Passwords do not match.");

        Customer c = new Customer(customerDAO.nextCustomerId(), firstName.trim(), surname.trim(),
                address.trim(), phone.trim(), password);
        customerDAO.insert(c);
        return c;
    }

    private static void require(String value, String field) {
        if (value == null || value.isBlank()) throw new BankException(field + " is required.");
    }
}
