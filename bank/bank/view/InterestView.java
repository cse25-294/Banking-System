package bank.view;

import bank.controller.InterestController.InterestResult;
import bank.model.BankException;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Boundary class for InterestView.fxml (Bank Assistant actor): pay monthly interest. */
public class InterestView {
    @FXML private PasswordField pinField;
    @FXML private Label message;
    @FXML private TableView<InterestResult> resultTable;
    @FXML private TableColumn<InterestResult, String> colNumber;
    @FXML private TableColumn<InterestResult, String> colType;
    @FXML private TableColumn<InterestResult, String> colInterest;
    @FXML private TableColumn<InterestResult, String> colStatus;
    @FXML private TableColumn<InterestResult, String> colAttempts;

    private Navigator nav;

    @FXML
    private void initialize() {
        Ui.bind(colNumber, InterestResult::accountNumber);
        Ui.bind(colType, InterestResult::accountType);
        Ui.bind(colInterest, r -> Ui.money(r.interest()));
        Ui.bind(colStatus, InterestResult::status);
        Ui.bind(colAttempts, r -> String.valueOf(r.attempts()));
    }

    void init(Navigator nav) { this.nav = nav; }

    @FXML
    private void onRun() {
        try {
            var report = nav.interest().payMonthlyInterest(pinField.getText());
            resultTable.setItems(FXCollections.observableArrayList(report));
            Ui.showSuccess(message, "Processed " + report.size() + " interest-bearing account(s).");
        } catch (BankException ex) {
            Ui.showError(message, ex.getMessage());
        }
        pinField.clear();
    }

    @FXML private void onBack() { nav.showLogin(); }
}
