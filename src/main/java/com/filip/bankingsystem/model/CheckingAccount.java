/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.model;

import com.filip.bankingsystem.exception.InsufficientFundsException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class CheckingAccount extends BankAccount {

    private final BigDecimal overdraftLimit;

    public CheckingAccount(String accountNumber,
            String owner,
            BigDecimal balance,
            BigDecimal overdraftLimit,
            String pin) {

        super(accountNumber, owner, balance, pin);

        if (overdraftLimit == null || overdraftLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        }

        this.overdraftLimit = overdraftLimit.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public void withdraw(BigDecimal amount) throws InsufficientFundsException {
        validateAmount(amount);

        BigDecimal availableFunds = balance.add(overdraftLimit);

        if (availableFunds.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds. Available amount: "
                    + availableFunds + " RSD"
            );
        }

        balance = balance.subtract(amount);

        addTransaction("Withdrawal: -" + amount + " RSD");
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    public BigDecimal getAvailableFunds() {
        return balance.add(overdraftLimit);
    }

    @Override
    public String toString() {
        return String.format(
                "CheckingAccount{accountNumber='%s', owner='%s', balance=%s, overdraftLimit=%s}",
                getAccountNumber(),
                getOwner(),
                balance,
                overdraftLimit
        );
    }
}
