package com.filip.bankingsystem.service;

import com.filip.bankingsystem.exception.InsufficientFundsException;
import com.filip.bankingsystem.model.BankAccount;
import com.filip.bankingsystem.model.ForeignCurrencySavingsAccount;
import com.filip.bankingsystem.model.SavingsAccount;
import com.filip.bankingsystem.repository.AccountRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class BankingService {

    private final AccountRepository accountRepository;

    public BankingService() {
        this.accountRepository = new AccountRepository();
    }

    public List<BankAccount> getAllAccounts() {
        return accountRepository.findAll();
    }

    public BankAccount findAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public void deposit(BankAccount account, BigDecimal amount)
            throws SQLException {

        account.deposit(amount);
        accountRepository.update(account);
    }

    public void withdraw(BankAccount account, BigDecimal amount)
            throws SQLException, InsufficientFundsException {

        account.withdraw(amount);
        accountRepository.update(account);
    }

    public void applyInterest(BankAccount account)
            throws SQLException {

        if (account instanceof ForeignCurrencySavingsAccount foreignSavings) {

            foreignSavings.applyInterest();

        } else if (account instanceof SavingsAccount savings) {

            savings.applyInterest();

        } else {
            throw new IllegalArgumentException(
                    "This account type does not support interest calculation."
            );
        }

        accountRepository.update(account);
    }

    public void createAccount(BankAccount account)
            throws SQLException {

        accountRepository.save(account);
    }

}
