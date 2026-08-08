/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.model;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import com.filip.bankingsystem.exception.InsufficientFundsException;
/**
 *
 * @author UserUser
 */
public class ForeignCurrencySavingsAccount extends BankAccount implements Reportable {

    private static final BigDecimal TAX_RATE = new BigDecimal("0.15");

    private final Currency currency;
    private final BigDecimal interestRate;

    public ForeignCurrencySavingsAccount(String accountNumber,
            String owner,
            BigDecimal balance,
            String currencyCode,
            BigDecimal interestRate,
            String pin) {

        super(accountNumber, owner, balance, pin);

        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException("Currency code cannot be empty.");
        }

        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }

        this.currency = Currency.getInstance(currencyCode.toUpperCase());
        this.interestRate = interestRate.setScale(4, RoundingMode.HALF_UP);
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validateAmount(amount);

        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds on foreign currency savings account."
            );
        }

        balance = balance.subtract(amount);

        addTransaction(
                "Withdrawal: -" + amount + " " + currency.getCurrencyCode()
        );
    }

    /**
     * Applies interest and automatically deducts 15% tax.
     */
    public void applyInterest() {

        // Gross interest
        BigDecimal grossInterest = balance.multiply(interestRate).setScale(2, RoundingMode.HALF_UP);

        // Tax amount (15%)
        BigDecimal tax = grossInterest.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);

        // Net interest after tax
        BigDecimal netInterest = grossInterest.subtract(tax);

        // Add net interest to balance
        balance = balance.add(netInterest);

        addTransaction(
                "Interest applied: +" + netInterest + " " + currency.getCurrencyCode()
        );

        addTransaction(
                "Tax deducted (15%): -" + tax + " " + currency.getCurrencyCode()
        );
    }

    @Override
    public String generateReport() {
        StringBuilder report = new StringBuilder();

        report.append("----- FOREIGN CURRENCY SAVINGS ACCOUNT REPORT -----\n");
        report.append("Owner: ").append(getOwner()).append("\n");
        report.append("Account number: ").append(getAccountNumber()).append("\n");
        report.append("Currency: ").append(currency.getCurrencyCode()).append("\n");
        report.append("Balance: ")
                .append(balance)
                .append(" ")
                .append(currency.getCurrencyCode())
                .append("\n");

        report.append("Interest rate: ")
                .append(interestRate.multiply(new BigDecimal("100")))
                .append("%\n");

        report.append("Interest tax: 15%\n");

        report.append("\nTransaction history:\n");

        if (getTransactionHistory().isEmpty()) {
            report.append(" - No recorded transactions\n");
        } else {
            int counter = 1;
            for (String transaction : getTransactionHistory()) {
                report.append(counter++)
                        .append(". ")
                        .append(transaction)
                        .append("\n");
            }
        }

        report.append("--------------------------------------------------");

        return report.toString();
    }

    public Currency getCurrency() {
        return currency;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    @Override
    public String toString() {
        return String.format(
                "ForeignCurrencySavingsAccount{accountNumber='%s', owner='%s', balance=%s, currency=%s, interestRate=%s}",
                getAccountNumber(),
                getOwner(),
                balance,
                currency.getCurrencyCode(),
                interestRate
        );
    }
}
