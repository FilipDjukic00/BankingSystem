/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.model;
import com.filip.bankingsystem.exception.InsufficientFundsException;
import java.math.BigDecimal;
import java.util.Currency;

/**
 * Represents a foreign currency bank account.
 */
public class ForeignCurrencyAccount extends BankAccount implements Reportable {

    private final Currency currency;

    /**
     * Creates a new foreign currency account.
     *
     * @param accountNumber unique account number
     * @param owner account owner
     * @param balance initial balance
     * @param currencyCode ISO currency code (USD, EUR, CHF...)
     */
    public ForeignCurrencyAccount(String accountNumber,
            String owner,
            BigDecimal balance,
            String currencyCode,
            String pin) {

        super(accountNumber, owner, balance, pin);

        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException("Currency code cannot be empty.");
        }

        this.currency = Currency.getInstance(currencyCode.toUpperCase());
    }

    /**
     * Withdraws money from the foreign currency account.
     *
     * @param amount amount to withdraw
     * @throws InsufficientFundsException if there are not enough funds
     */
    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validateAmount(amount);

        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient foreign currency funds ("
                    + currency.getCurrencyCode()
                    + ") on the account."
            );
        }

        balance = balance.subtract(amount);

        addTransaction(
                "Withdrawal: -" + amount + " " + currency.getCurrencyCode()
        );
    }

    /**
     * Generates a formatted report for the foreign currency account.
     *
     * @return account report as text
     */
    @Override
    public String generateReport() {
        StringBuilder report = new StringBuilder();

        report.append("----- FOREIGN CURRENCY ACCOUNT REPORT -----\n");
        report.append("Owner: ").append(getOwner()).append("\n");
        report.append("Account number: ").append(getAccountNumber()).append("\n");
        report.append("Balance: ")
                .append(balance)
                .append(" ")
                .append(currency.getCurrencyCode())
                .append("\n");

        report.append("Primary currency: ")
                .append(currency.getCurrencyCode())
                .append("\n");

        report.append("\nTransaction history:\n");

        if (getTransactionHistory().isEmpty()) {
            report.append(" - No recorded foreign currency transactions\n");
        } else {
            int counter = 1;
            for (String transaction : getTransactionHistory()) {
                report.append(counter++)
                        .append(". ")
                        .append(transaction)
                        .append("\n");
            }
        }

        report.append("-------------------------------------------");

        return report.toString();
    }

    /**
     * Returns the account currency.
     *
     * @return account currency
     */
    public Currency getCurrency() {
        return currency;
    }

    @Override
    public String toString() {
        return String.format(
                "ForeignCurrencyAccount{accountNumber='%s', owner='%s', balance=%s, currency=%s}",
                getAccountNumber(),
                getOwner(),
                balance,
                currency.getCurrencyCode()
        );
    }
}
