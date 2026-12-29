package bank;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** A customer's bank account: personal details, password, balance and history. */
public class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    private final long accountNumber;
    private String name;
    private String address;
    private String contact;
    private String password;
    private double balance;
    private final List<Transaction> history = new ArrayList<>();

    public Account(long accountNumber, String name, String address, String contact,
                   String password, double initialDeposit) {
        this.accountNumber = accountNumber;
        this.name = name;
        this.address = address;
        this.contact = contact;
        this.password = password;
        this.balance = initialDeposit;
        history.add(new Transaction("OPENING", initialDeposit, balance, "Account opened"));
    }

    public long getAccountNumber() { return accountNumber; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getContact() { return contact; }
    public double getBalance() { return balance; }
    public List<Transaction> getHistory() { return history; }

    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setContact(String contact) { this.contact = contact; }
    public void setPassword(String password) { this.password = password; }

    public boolean checkPassword(String attempt) { return password.equals(attempt); }

    public void deposit(double amount, String note) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        balance += amount;
        history.add(new Transaction("DEPOSIT", amount, balance, note));
    }

    public void withdraw(double amount, String note) throws InsufficientFundsException {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        if (amount > balance)
            throw new InsufficientFundsException(
                    String.format("Insufficient funds. Available balance: %.2f", balance));
        balance -= amount;
        history.add(new Transaction("WITHDRAWAL", amount, balance, note));
    }

    /** Used by the bank for transfers so that history shows TRANSFER rather than DEPOSIT/WITHDRAWAL. */
    void debitForTransfer(double amount, String note) throws InsufficientFundsException {
        if (amount > balance)
            throw new InsufficientFundsException(
                    String.format("Insufficient funds. Available balance: %.2f", balance));
        balance -= amount;
        history.add(new Transaction("TRANSFER OUT", amount, balance, note));
    }

    void creditFromTransfer(double amount, String note) {
        balance += amount;
        history.add(new Transaction("TRANSFER IN", amount, balance, note));
    }
}
