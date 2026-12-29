package bank;

import java.util.List;
import java.util.Scanner;

/** Console user interface for the Banking Information System. */
public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final BankService bank = new BankService("bank_data.ser");

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n===============================================");
            System.out.println("        BANKING INFORMATION SYSTEM");
            System.out.println("===============================================");
            System.out.println("1. Register new account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            switch (readString("Choose an option: ")) {
                case "1": register(); break;
                case "2": login(); break;
                case "3": System.out.println("Thank you for banking with us. Goodbye!"); return;
                default: System.out.println("Invalid option. Please enter 1, 2 or 3.");
            }
        }
    }

    private static void register() {
        System.out.println("\n--- USER REGISTRATION ---");
        try {
            String name = readString("Full name: ");
            String address = readString("Address: ");
            String contact = readString("Contact number (10 digits): ");
            String password = readString("Create password (min 4 chars): ");
            double deposit = readDouble("Initial deposit amount: ");
            Account acc = bank.register(name, address, contact, password, deposit);
            System.out.println("\nRegistration successful!");
            System.out.println("Your account number is: " + acc.getAccountNumber());
            System.out.printf("Opening balance: %.2f%n", acc.getBalance());
        } catch (IllegalArgumentException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private static void login() {
        System.out.println("\n--- LOGIN ---");
        try {
            long accNo = readLong("Account number: ");
            String pw = readString("Password: ");
            Account acc = bank.login(accNo, pw);
            System.out.println("Login successful. Welcome, " + acc.getName() + "!");
            accountMenu(acc);
        } catch (IllegalArgumentException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    private static void accountMenu(Account acc) {
        while (true) {
            System.out.println("\n----------- ACCOUNT MENU -----------");
            System.out.println("1. View account details / Check balance");
            System.out.println("2. Update account information");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Fund transfer");
            System.out.println("6. Account statement");
            System.out.println("7. Change password");
            System.out.println("8. Logout");
            String choice = readString("Choose an option: ");
            try {
                switch (choice) {
                    case "1": showDetails(acc); break;
                    case "2": update(acc); break;
                    case "3": deposit(acc); break;
                    case "4": withdraw(acc); break;
                    case "5": transfer(acc); break;
                    case "6": statement(acc); break;
                    case "7": changePassword(acc); break;
                    case "8": System.out.println("Logged out successfully."); return;
                    default: System.out.println("Invalid option. Please enter a number from 1 to 8.");
                }
            } catch (InsufficientFundsException | IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void showDetails(Account acc) {
        System.out.println("\n--- ACCOUNT DETAILS ---");
        System.out.println("Account number : " + acc.getAccountNumber());
        System.out.println("Name           : " + acc.getName());
        System.out.println("Address        : " + acc.getAddress());
        System.out.println("Contact        : " + acc.getContact());
        System.out.printf("Balance        : %.2f%n", acc.getBalance());
    }

    private static void update(Account acc) {
        System.out.println("\n--- UPDATE ACCOUNT INFORMATION (press Enter to keep current value) ---");
        String name = readString("Name [" + acc.getName() + "]: ");
        String address = readString("Address [" + acc.getAddress() + "]: ");
        String contact = readString("Contact [" + acc.getContact() + "]: ");
        bank.updateDetails(acc, name, address, contact);
        System.out.println("Account information updated successfully.");
    }

    private static void deposit(Account acc) {
        double amt = readDouble("Amount to deposit: ");
        bank.deposit(acc, amt);
        System.out.printf("Deposit successful. Amount: %.2f | New balance: %.2f%n", amt, acc.getBalance());
    }

    private static void withdraw(Account acc) throws InsufficientFundsException {
        double amt = readDouble("Amount to withdraw: ");
        bank.withdraw(acc, amt);
        System.out.printf("Withdrawal successful. Amount: %.2f | New balance: %.2f%n", amt, acc.getBalance());
    }

    private static void transfer(Account acc) throws InsufficientFundsException {
        long to = readLong("Recipient account number: ");
        double amt = readDouble("Amount to transfer: ");
        Account recipient = bank.transfer(acc, to, amt);
        System.out.println("Transfer successful.");
        System.out.printf("Transferred: %.2f to A/C %d (%s)%n", amt, recipient.getAccountNumber(), recipient.getName());
        System.out.printf("Your updated balance: %.2f%n", acc.getBalance());
        System.out.printf("Recipient's updated balance: %.2f%n", recipient.getBalance());
    }

    private static void statement(Account acc) {
        System.out.println("\n--- ACCOUNT STATEMENT : A/C " + acc.getAccountNumber() + " (" + acc.getName() + ") ---");
        System.out.printf("%-20s %-13s %12s %14s  %s%n", "Date", "Type", "Amount", "Balance", "Details");
        System.out.println("-".repeat(88));
        List<Transaction> list = acc.getHistory();
        for (Transaction t : list) System.out.println(t);
        System.out.println("-".repeat(88));
        System.out.printf("Closing balance: %.2f%n", acc.getBalance());
    }

    private static void changePassword(Account acc) {
        String oldPw = readString("Current password: ");
        String newPw = readString("New password (min 4 chars): ");
        bank.changePassword(acc, oldPw, newPw);
        System.out.println("Password changed successfully.");
    }

    // ---------- Input helpers with validation ----------
    private static String readString(String prompt) {
        System.out.print(prompt);
        return sc.hasNextLine() ? sc.nextLine().trim() : exitOnEof();
    }

    private static double readDouble(String prompt) {
        while (true) {
            String s = readString(prompt);
            try { return Double.parseDouble(s); }
            catch (NumberFormatException e) { System.out.println("Invalid number. Please try again."); }
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            String s = readString(prompt);
            try { return Long.parseLong(s); }
            catch (NumberFormatException e) { System.out.println("Invalid number. Please try again."); }
        }
    }

    private static String exitOnEof() { System.exit(0); return ""; }
}
