package bank;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

/** Business logic and file persistence for the Banking Information System. */
public class BankService {
    private static final long FIRST_ACCOUNT_NUMBER = 1001000001L;

    private final File dataFile;
    private Map<Long, Account> accounts = new HashMap<>();
    private long nextAccountNumber = FIRST_ACCOUNT_NUMBER;

    public BankService(String dataFilePath) {
        this.dataFile = new File(dataFilePath);
        load();
    }

    public Account register(String name, String address, String contact,
                            String password, double initialDeposit) {
        if (name.isBlank()) throw new IllegalArgumentException("Name cannot be empty.");
        if (address.isBlank()) throw new IllegalArgumentException("Address cannot be empty.");
        if (!contact.matches("\\d{10}"))
            throw new IllegalArgumentException("Contact number must be exactly 10 digits.");
        if (password.length() < 4)
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        if (initialDeposit < 0)
            throw new IllegalArgumentException("Initial deposit cannot be negative.");

        Account acc = new Account(nextAccountNumber++, name.trim(), address.trim(),
                contact, password, initialDeposit);
        accounts.put(acc.getAccountNumber(), acc);
        save();
        return acc;
    }

    public Account login(long accountNumber, String password) {
        Account acc = accounts.get(accountNumber);
        if (acc == null || !acc.checkPassword(password))
            throw new IllegalArgumentException("Invalid account number or password.");
        return acc;
    }

    public void deposit(Account acc, double amount) {
        acc.deposit(amount, "Cash deposit");
        save();
    }

    public void withdraw(Account acc, double amount) throws InsufficientFundsException {
        acc.withdraw(amount, "Cash withdrawal");
        save();
    }

    public Account transfer(Account from, long toAccountNumber, double amount)
            throws InsufficientFundsException {
        if (amount <= 0) throw new IllegalArgumentException("Transfer amount must be greater than zero.");
        if (from.getAccountNumber() == toAccountNumber)
            throw new IllegalArgumentException("Cannot transfer to your own account.");
        Account to = accounts.get(toAccountNumber);
        if (to == null) throw new IllegalArgumentException("Recipient account " + toAccountNumber + " not found.");

        from.debitForTransfer(amount, "To A/C " + to.getAccountNumber());
        to.creditFromTransfer(amount, "From A/C " + from.getAccountNumber());
        save();
        return to;
    }

    public void updateDetails(Account acc, String name, String address, String contact) {
        if (!name.isBlank()) acc.setName(name.trim());
        if (!address.isBlank()) acc.setAddress(address.trim());
        if (!contact.isBlank()) {
            if (!contact.matches("\\d{10}"))
                throw new IllegalArgumentException("Contact number must be exactly 10 digits.");
            acc.setContact(contact);
        }
        save();
    }

    public void changePassword(Account acc, String oldPw, String newPw) {
        if (!acc.checkPassword(oldPw)) throw new IllegalArgumentException("Current password is incorrect.");
        if (newPw.length() < 4) throw new IllegalArgumentException("Password must be at least 4 characters.");
        acc.setPassword(newPw);
        save();
    }

    // ---------- Persistence (file based, survives restarts) ----------
    private void save() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(dataFile))) {
            out.writeObject(accounts);
            out.writeLong(nextAccountNumber);
        } catch (IOException e) {
            System.out.println("Warning: could not save data - " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void load() {
        if (!dataFile.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(dataFile))) {
            accounts = (Map<Long, Account>) in.readObject();
            nextAccountNumber = in.readLong();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Warning: could not read saved data, starting fresh - " + e.getMessage());
        }
    }
}
