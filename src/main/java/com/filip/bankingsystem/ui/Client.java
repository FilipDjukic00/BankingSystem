package com.filip.bankingsystem.ui;

import com.filip.bankingsystem.model.*;
import com.filip.bankingsystem.service.*;
import com.filip.bankingsystem.repository.*;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Client {

    private final Scanner scanner = new Scanner(System.in);
    private final DataManager dataManager;
    private final TransferService transferService = new TransferService();
    private BankAccount currentAccount;
    private final TransactionHistoryService historyService = new TransactionHistoryService();
    private final BankingService bankingService = new BankingService();

    public Client(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    public BankAccount getCurrentAccount() {
        return currentAccount;
    }

    public void start() {
        System.out.println("=== BANKING SYSTEM ===");

        initializeAccount();
        runMainMenu();
    }

    private void initializeAccount() {

        while (currentAccount == null) {

            System.out.println("1. Load existing account");
            System.out.println("2. Create new account");
            System.out.print("Choose option: ");

            int option = readInt();

            if (option == 1) {

                List<BankAccount> accounts = bankingService.getAllAccounts();

                if (accounts.isEmpty()) {
                    System.out.println("No saved accounts found.");
                    continue;
                }

                System.out.println("\nAvailable accounts:");

                for (int i = 0; i < accounts.size(); i++) {
                    BankAccount account = accounts.get(i);

                    System.out.println((i + 1) + ". "
                            + account.getAccountNumber()
                            + " (" + account.getOwner() + ")");
                }

                System.out.print("Select account: ");
                int selected = readInt();

                if (selected < 1 || selected > accounts.size()) {
                    System.out.println("Invalid selection.\n");
                    continue;
                }

                BankAccount selectedAccount = accounts.get(selected - 1);

                int attempts = 3;

                while (attempts > 0) {

                    System.out.print("Enter PIN: ");
                    String enteredPin = scanner.nextLine();

                    if (selectedAccount.getPin().equals(enteredPin)) {

                        currentAccount = selectedAccount;

                        System.out.println("Welcome back, "
                                + currentAccount.getOwner() + "!");

                        break;
                    }

                    attempts--;

                    if (attempts > 0) {
                        System.out.println("Incorrect PIN. Remaining attempts: "
                                + attempts);
                    } else {
                        System.out.println("Too many incorrect attempts.");
                        System.out.println("Returning to main menu...\n");
                    }
                }

            } else if (option == 2) {

                try {

                    currentAccount = createAccount();

                    bankingService.createAccount(currentAccount);

                    dataManager.addAccount(currentAccount);

                    System.out.println(
                            "Account created successfully."
                    );

                } catch (Exception e) {

                    System.out.println(
                            "Account creation failed: " + e.getMessage()
                    );
                }
            } else {

                System.out.println("Invalid option.\n");
            }
        }
    }

    private BankAccount createAccount() {

        String accountNumber;

        do {
            System.out.print("Enter account number (format 123-456-789): ");
            accountNumber = scanner.nextLine();

            if (!Bankomat.isValidAccountNumber(accountNumber)) {
                System.out.println("Invalid account number format!");
                continue;
            }

            if (bankingService.findAccount(accountNumber) != null) {
                System.out.println("Account number already exists!");
                accountNumber = "";
            }

        } while (accountNumber.isBlank());

        System.out.print("Enter owner name: ");
        String owner = scanner.nextLine();

        System.out.print("Create a 4-digit PIN: ");
        String pin = scanner.nextLine();

        System.out.print("Enter initial balance: ");
        BigDecimal balance = readBigDecimal();

        System.out.println("\nChoose account type:");
        System.out.println("1. Checking Account");
        System.out.println("2. Savings Account");
        System.out.println("3. Foreign Currency Account");
        System.out.println("4. Foreign Currency Savings Account");
        System.out.print("Option: ");

        int type = readInt();

        return switch (type) {
            case 2 ->
                createSavingsAccount(accountNumber, owner, balance, pin);
            case 3 ->
                createForeignCurrencyAccount(accountNumber, owner, balance, pin);
            case 4 ->
                createForeignCurrencySavingsAccount(accountNumber, owner, balance, pin);
            default ->
                createCheckingAccount(accountNumber, owner, balance, pin);
        };
    }

    private CheckingAccount createCheckingAccount(String accountNumber,
            String owner,
            BigDecimal balance,
            String pin) {

        System.out.print("Enter overdraft limit: ");
        BigDecimal overdraft = readBigDecimal();

        return new CheckingAccount(accountNumber, owner, balance, overdraft, pin);
    }

    private SavingsAccount createSavingsAccount(String accountNumber,
            String owner,
            BigDecimal balance,
            String pin) {

        System.out.print("Enter annual interest rate (example 0.05 for 5%): ");
        BigDecimal rate = readBigDecimal();

        return new SavingsAccount(accountNumber, owner, balance, rate, pin);
    }

    private ForeignCurrencyAccount createForeignCurrencyAccount(String accountNumber,
            String owner,
            BigDecimal balance,
            String pin) {

        System.out.print("Enter currency code (EUR, USD, CHF...): ");
        String currency = scanner.nextLine();

        return new ForeignCurrencyAccount(accountNumber, owner, balance, currency, pin);
    }

    private ForeignCurrencySavingsAccount createForeignCurrencySavingsAccount(String accountNumber,
            String owner,
            BigDecimal balance,
            String pin) {

        System.out.print("Enter currency code (EUR, USD, CHF...): ");
        String currency = scanner.nextLine();

        System.out.print("Enter annual interest rate (example 0.05 for 5%): ");
        BigDecimal rate = readBigDecimal();

        return new ForeignCurrencySavingsAccount(accountNumber, owner, balance, currency, rate, pin);
    }

    private void runMainMenu() {

        boolean running = true;

        while (running) {

            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Apply interest");
            System.out.println("4. Show account report");
            System.out.println("5. Transfer money");
            System.out.println("6. Show last transactions");
            System.out.println("7. Show my transactions");
            System.out.println("8. Save and exit");
            System.out.print("Choose option: ");

            int option = readInt();

            switch (option) {
                case 1 ->
                    depositMoney();
                case 2 ->
                    withdrawMoney();
                case 3 ->
                    applyInterest();
                case 4 ->
                    showReport();
                case 5 ->
                    transferMoney();
                case 6 ->
                    showLastTransactions();
                case 7 ->
                    showMyTransactions();
                case 8 -> {
                    dataManager.updateAccount(currentAccount);
                    System.out.println("Data saved successfully.");
                    running = false;
                }
                default ->
                    System.out.println("Invalid option.");
            }
        }
    }

    private void depositMoney() {

        System.out.print("Enter deposit amount: ");
        BigDecimal amount = readBigDecimal();

        try {

            bankingService.deposit(currentAccount, amount);

            dataManager.updateAccount(currentAccount);

            System.out.println("Deposit successful.");

        } catch (Exception e) {

            System.out.println(
                    "Deposit failed: " + e.getMessage()
            );
        }
    }

    private void withdrawMoney() {

        System.out.print("Enter withdrawal amount: ");
        BigDecimal amount = readBigDecimal();

        try {

            bankingService.withdraw(currentAccount, amount);

            dataManager.updateAccount(currentAccount);

            System.out.println("Withdrawal successful.");

        } catch (Exception e) {

            System.out.println(
                    "Transaction rejected: " + e.getMessage()
            );
        }
    }

    private void transferMoney() {

        System.out.print("Recipient account number: ");
        String targetNumber = scanner.nextLine();

        System.out.print("Amount: ");
        BigDecimal amount = readBigDecimal();

        try {

            transferService.transferFromDatabase(
                    currentAccount.getAccountNumber(),
                    targetNumber,
                    amount
            );

            currentAccount
                    = new AccountRepository().findByAccountNumber(
                            currentAccount.getAccountNumber()
                    );

            dataManager.updateAccount(currentAccount);

            System.out.println("Transfer successful.");

        } catch (Exception e) {

            System.out.println(
                    "Transfer failed: " + e.getMessage()
            );
        }
    }

    private void applyInterest() {

        try {

            bankingService.applyInterest(currentAccount);

            dataManager.updateAccount(currentAccount);

            System.out.println("Interest applied successfully.");

        } catch (Exception e) {

            System.out.println(
                    "Interest calculation failed: " + e.getMessage()
            );
        }
    }

    private void showReport() {

        BankAccount jsonAccount
                = dataManager.findByAccountNumber(
                        currentAccount.getAccountNumber()
                );

        if (jsonAccount == null) {
            System.out.println(
                    "JSON report data not found."
            );
            return;
        }

        System.out.println(
                "\n=== LOCAL JSON REPORT ==="
        );

        if (jsonAccount instanceof Reportable reportable) {
            System.out.println(reportable.generateReport());
        } else {
            System.out.println(jsonAccount);
        }
    }

    private void showLastTransactions() {

        System.out.println("\n=== LAST TRANSACTIONS ===");

        try {

            List<TransactionRecord> transactions
                    = transferService.getTransactionHistory(
                            currentAccount.getAccountNumber()
                    );

            System.out.println(
                    "\n=== TRANSACTION HISTORY ==="
            );

            if (transactions.isEmpty()) {
                System.out.println("No transactions found.");
            } else {
                for (TransactionRecord transaction : transactions) {
                    System.out.println(transaction);
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error while loading SQL transaction history: "
                    + e.getMessage()
            );
        }
    }

    private void showMyTransactions() {

        System.out.println("\n=== MY TRANSACTIONS ===");

        var transactions = historyService.getTransactionsForAccount(currentAccount.getAccountNumber());

        if (transactions.isEmpty()) {
            System.out.println("No transactions found for this account.");
            return;
        }

        for (TransactionRecord transaction : transactions) {

            if (currentAccount.getAccountNumber()
                    .equals(transaction.getSenderAccount())) {

                System.out.println(
                        "SENT     "
                        + transaction.getAmount()
                        + " TO "
                        + transaction.getReceiverAccount()
                        + " | "
                        + transaction.getTimestamp()
                );

            } else {

                System.out.println(
                        "RECEIVED "
                        + transaction.getAmount()
                        + " FROM "
                        + transaction.getSenderAccount()
                        + " | "
                        + transaction.getTimestamp()
                );
            }
        }
    }

    private int readInt() {

        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a valid number: ");
            scanner.next();
        }

        int value = scanner.nextInt();
        scanner.nextLine();
        return value;
    }

    private BigDecimal readBigDecimal() {

        while (!scanner.hasNextBigDecimal()) {
            System.out.print("Please enter a valid amount: ");
            scanner.next();
        }

        BigDecimal value = scanner.nextBigDecimal();
        scanner.nextLine();
        return value;
    }
}
