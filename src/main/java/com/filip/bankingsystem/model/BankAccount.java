package com.filip.bankingsystem.model;
import com.filip.bankingsystem.exception.InsufficientFundsException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class BankAccount {

    private final String accountNumber;
    private final String owner;
    protected BigDecimal balance;
    private final List<String> transactionHistory = new ArrayList<>();
    private String pin;

    protected BankAccount(String accountNumber, String owner, BigDecimal balance, String pin) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number cannot be empty.");
        }

        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Owner name cannot be empty.");
        }

        this.accountNumber = accountNumber;
        this.owner = owner;
        this.balance = sanitizeAmount(balance);
        this.pin = pin;
    }

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        BigDecimal sanitizedAmount = sanitizeAmount(amount);

        this.balance = this.balance.add(sanitizedAmount);
        addTransaction("Deposit: +" + sanitizedAmount + " RSD");
    }

    public abstract void withdraw(BigDecimal amount) throws InsufficientFundsException;

    protected void addTransaction(String text) {
        if (transactionHistory.size() >= 10) {
            transactionHistory.remove(0);
        }
        transactionHistory.add(text);
    }

    protected void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    // Pomoćna metoda za uniformno zaokruživanje iznosa
    private BigDecimal sanitizeAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    // Getter/Setter kontrole za potklase ako moraju uticati na balance
    protected void setBalance(BigDecimal balance) {
        this.balance = sanitizeAmount(balance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public List<String> getTransactionHistory() {
        return Collections.unmodifiableList(transactionHistory);
    }

    public String getPin() {
        return pin;
    }
}
