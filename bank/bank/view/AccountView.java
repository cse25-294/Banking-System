package bank.view;

import bank.model.Account;
import bank.model.BankException;
import bank.model.Customer;
import bank.model.Transaction;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Boundary class for AccountView.fxml: one account - deposit, withdraw and transaction history. */
public class AccountView {
    @FXML private Label headingLabel;
    @FXML private Label infoLabel;
    @FXML private Label balanceLabel;
    @FXML private Label noteLabel;
    @FXML private Label message;
    @FXML private TextField amountField;
    @FXML private Button depositButton;
    @FXML private Button withdrawButton;
    @FXML private TableView<Transaction> historyTable;
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, String> colAmount;
    @FXML private TableColumn<Transaction, String> colBalance;
    @FXML private TableColumn<Transaction, String> colNote;

    private Navigator nav;
    private Customer customer;
    private String number;

    @FXML
    private void initialize() {
        Ui.bind(colDate, t -> t.getTimestamp().format(Ui.DATE_TIME));
        Ui.bind(colType, Transaction::getType);
        Ui.bind(colAmount, t -> Ui.money(t.getAmount()));
        Ui.bind(colBalance, t -> Ui.money(t.getNewBalance()));
        Ui.bind(colNote, t -> t.getNote() == null ? "" : t.getNote());
    }

    void init(Navigator nav, Customer customer, Account account) {
        this.nav = nav;
        this.customer = customer;
        this.number = account.getAccountNumber();
        headingLabel.setText(account.getAccountType() + "  " + number);
        infoLabel.setText(account.getBranch() + " branch  |  opened " + account.getDateOpened());
        boolean canWithdraw = nav.accounts().canWithdraw(account);     // the controller knows the rule
        withdrawButton.setDisable(!canWithdraw);
        noteLabel.setText(canWithdraw ? "" : "Savings accounts do not allow withdrawals.");
        refresh();
    }

    private void refresh() {
        historyTable.setItems(FXCollections.observableArrayList(nav.accounts().getTransactions(number)));
        balanceLabel.setText(Ui.money(nav.accounts().getAccount(number).getBalance()));
    }

    @FXML
    private void onDeposit() {
        try {
            double newBalance = nav.accounts().deposit(number, amountField.getText());
            Ui.showSuccess(message, "Deposit successful. New balance: " + Ui.money(newBalance));
            amountField.clear();
            refresh();
        } catch (BankException | IllegalArgumentException ex) {
            Ui.showError(message, ex.getMessage());
        }
    }

    @FXML
    private void onWithdraw() {
        try {
            double newBalance = nav.accounts().withdraw(number, amountField.getText());
            Ui.showSuccess(message, "Withdrawal successful. New balance: " + Ui.money(newBalance));
            amountField.clear();
            refresh();
        } catch (BankException | IllegalArgumentException ex) {
            Ui.showError(message, ex.getMessage());
        }
    }

    @FXML private void onBack() { nav.showDashboard(customer); }
}
