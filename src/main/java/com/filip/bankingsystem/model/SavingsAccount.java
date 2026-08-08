/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.model;
import com.filip.bankingsystem.exception.InsufficientFundsException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class SavingsAccount extends BankAccount implements Reportable {

    private final BigDecimal interestRate;

    public SavingsAccount(String accountNumber,
            String owner,
            BigDecimal balance,
            BigDecimal interestRate,
            String pin) {

        super(accountNumber, owner, balance, pin);

        if (interestRate == null || interestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }

        this.interestRate = interestRate.setScale(4, RoundingMode.HALF_UP);
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validateAmount(amount);

        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Savings accounts cannot have a negative balance."
            );
        }

        balance = balance.subtract(amount);

        addTransaction("Withdrawal: -" + amount + " RSD");
    }

    /**
     * Adds interest to the current balance. Example: 0.05 = 5%
     */
    public void applyInterest() {
        BigDecimal interest = balance.multiply(interestRate).setScale(2, RoundingMode.HALF_UP);

        balance = balance.add(interest);

        addTransaction("Interest applied: +" + interest + " RSD");
    }

    @Override
    public String generateReport() {
        StringBuilder report = new StringBuilder();

        report.append("----- SAVINGS ACCOUNT REPORT -----\n");
        report.append("Owner: ").append(getOwner()).append("\n");
        report.append("Account number: ").append(getAccountNumber()).append("\n");
        report.append("Balance: ").append(balance).append(" RSD\n");
        report.append("Interest rate: ")
                .append(interestRate.multiply(new BigDecimal("100")))
                .append("%\n");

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

        report.append("----------------------------------");

        return report.toString();
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    @Override
    public String toString() {
        return String.format(
                "SavingsAccount{accountNumber='%s', owner='%s', balance=%s, interestRate=%s}",
                getAccountNumber(),
                getOwner(),
                balance,
                interestRate
        );
    }
}
