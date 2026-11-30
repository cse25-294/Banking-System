package bank.controller;

import bank.dao.AccountDAO;
import bank.dao.Database;
import bank.model.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Bank Assistant use case "Pay Monthly Interest": runs the InterestPayment state machine per account. */
public class InterestController {
    public static final String STAFF_PIN = System.getenv().getOrDefault("BANK_STAFF_PIN", "staff123");

    /** One line of the interest report. status = COMPLETED, FAILED or ALREADY PAID. */
    public record InterestResult(String accountNumber, String accountType, double interest, String status, int attempts) { }

    private final AccountDAO accountDAO;

    public InterestController(AccountDAO accountDAO) { this.accountDAO = accountDAO; }

    public List<InterestResult> payMonthlyInterest(String staffPin) {
        return payMonthlyInterest(staffPin, YearMonth.now());
    }

    public List<InterestResult> payMonthlyInterest(String staffPin, YearMonth month) {
        if (staffPin == null || !STAFF_PIN.equals(staffPin)) throw new BankException("Invalid staff PIN.");
        List<InterestResult> report = new ArrayList<>();

        for (Account listed : accountDAO.findAll()) {
            if (!(listed instanceof InterestBearing ib)) continue;          // cheque accounts earn nothing
            String no = listed.getAccountNumber();

            if (accountDAO.hasInterestFor(no, month)) {                    // never pay twice in one month
                report.add(new InterestResult(no, listed.getAccountType(), 0, "ALREADY PAID", 0));
                continue;
            }
            // Crediting works on a freshly loaded account inside one DB transaction, so a failed attempt
            // leaves neither memory nor database changed and a retry cannot pay twice.
            Runnable credit = () -> Database.transaction(() -> {
                Account fresh = accountDAO.findByNumber(no).orElseThrow();
                ((InterestBearing) fresh).payInterest();
                accountDAO.update(fresh);
                accountDAO.saveTransaction(fresh.getLastTransaction());
            });
            InterestPayment payment = new InterestPayment(ib, credit);
            InterestPayment.State finalState = payment.run();
            report.add(new InterestResult(no, listed.getAccountType(), payment.getInterest(),
                    finalState.name(), payment.getAttempts()));
        }
        return report;
    }
}
