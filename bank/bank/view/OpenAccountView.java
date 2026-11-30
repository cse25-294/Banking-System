package bank.view;

import bank.model.AccountType;
import bank.model.BankException;
import bank.model.Customer;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Boundary class for OpenAccountView.fxml: open a Savings, Investment or Cheque account. */
public class OpenAccountView {
    @FXML private ComboBox<AccountType> typeBox;
    @FXML private TextField initialField;
    @FXML private TextField employerField;
    @FXML private TextField employerAddressField;
    @FXML private Label hint;
    @FXML private Label message;

    private Navigator nav;
    private Customer customer;

    @FXML
    private void initialize() {
        typeBox.getItems().addAll(AccountType.values());
        // a value listener fires on EVERY change of the selection (mouse, keyboard or code)
        typeBox.valueProperty().addListener((obs, oldType, newType) -> onTypeChanged());
        typeBox.getSelectionModel().selectFirst();
    }

    void init(Navigator nav, Customer customer) {
        this.nav = nav;
        this.customer = customer;
    }

    /** Pure presentation: enable only the fields that apply to the chosen type. */
    private void onTypeChanged() {
        AccountType type = typeBox.getValue();
        boolean cheque = type == AccountType.CHEQUE;
        employerField.setDisable(!cheque);
        employerAddressField.setDisable(!cheque);
        switch (type) {
            case SAVINGS -> hint.setText("Earns 0.05% interest per month. Withdrawals are not allowed.");
            case INVESTMENT -> hint.setText("Earns 5% interest per month. Requires an opening deposit of at least BWP 500.00.");
            case CHEQUE -> hint.setText("For salaries. Deposits and withdrawals allowed. Employer details are required.");
        }
    }

    @FXML
    private void onCreate() {
        try {
            var account = nav.accounts().openAccount(customer, typeBox.getValue(), initialField.getText(),
                    employerField.getText(), employerAddressField.getText());
            Ui.info("Account opened", account.getAccountType() + " " + account.getAccountNumber() + " is now active.");
            nav.showDashboard(customer);
        } catch (BankException | IllegalArgumentException ex) {
            Ui.showError(message, ex.getMessage());
        }
    }

    @FXML private void onCancel() { nav.showDashboard(customer); }
}
