package bank;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** A single entry in an account's transaction history. */
public class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final LocalDateTime dateTime;
    private final String type;       // DEPOSIT, WITHDRAWAL, TRANSFER OUT, TRANSFER IN, OPENING
    private final double amount;
    private final double balanceAfter;
    private final String note;

    public Transaction(String type, double amount, double balanceAfter, String note) {
        this.dateTime = LocalDateTime.now();
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.note = note;
    }

    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }

    @Override
    public String toString() {
        return String.format("%-20s %-13s %12.2f %14.2f  %s",
                dateTime.format(FMT), type, amount, balanceAfter, note);
    }
}
