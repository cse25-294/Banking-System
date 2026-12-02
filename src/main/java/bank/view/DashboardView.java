package bank.view;

import bank.model.Account;
import bank.model.BankException;
import bank.model.Customer;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class DashboardView {
    @FXML private Label welcomeLabel;
    @FXML private Label statusLabel;
    @FXML private ListView<Account> accountList;
    @FXML private TextField amountField;

    private Navigator nav;
    private Customer customer;

    public void init(Navigator nav, Customer customer) {
        this.nav = nav;
        this.customer = customer;
        if (welcomeLabel != null) welcomeLabel.setText("Welcome, " + customer.getCustomerId());
        refreshAccounts();
    }

    private void refreshAccounts() {
        if (accountList != null) {
            accountList.setItems(FXCollections.observableArrayList());
        }
    }

    @FXML
    private void onDeposit() {
        Account selected = accountList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an account first.");
            return;
        }
        try {
            double amt = Double.parseDouble(amountField.getText().trim());
            double bal = nav.accounts().deposit(selected.getAccountNumber(), amt);
            statusLabel.setText(String.format("Deposited BWP %,.2f. New balance: BWP %,.2f", amt, bal));
            refreshAccounts();
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter a valid numeric amount.");
        } catch (BankException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onWithdraw() {
        Account selected = accountList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select an account first.");
            return;
        }
        try {
            double amt = Double.parseDouble(amountField.getText().trim());
            double bal = nav.accounts().withdraw(selected.getAccountNumber(), amt);
            statusLabel.setText(String.format("Withdrew BWP %,.2f. New balance: BWP %,.2f", amt, bal));
            refreshAccounts();
        } catch (NumberFormatException e) {
            statusLabel.setText("Enter a valid numeric amount.");
        } catch (BankException e) {
            statusLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void onPayInterest() {
        var results = nav.interest().payInterest(nav.accountDAO(), java.time.YearMonth.now());
        statusLabel.setText("Monthly interest run complete (" + results.size() + " accounts processed).");
        refreshAccounts();
    }

    @FXML
    private void onLogout() {
        nav.showLogin();
    }
}
