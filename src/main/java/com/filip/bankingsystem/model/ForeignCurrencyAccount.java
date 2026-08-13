package com.filip.bankingsystem.model;

import com.filip.bankingsystem.exception.InsufficientFundsException;
import java.math.BigDecimal;
import java.util.Currency;

public class ForeignCurrencyAccount extends BankAccount implements Reportable {

    private final Currency currency;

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
