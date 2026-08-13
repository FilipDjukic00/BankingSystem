package com.filip.bankingsystem.service;

import com.filip.bankingsystem.model.CheckingAccount;
import com.filip.bankingsystem.repository.AccountRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class BankingServiceDepositTest {

    @Test
    void shouldDepositAndPersistBalance() throws Exception {

        BankingService bankingService
                = new BankingService();

        AccountRepository repository
                = new AccountRepository();

        String accountNumber
                = "DEP-" + System.currentTimeMillis();

        CheckingAccount account = new CheckingAccount(
                accountNumber,
                "Deposit User",
                new BigDecimal("100.00"),
                new BigDecimal("100.00"),
                "1234"
        );

        repository.save(account);

        bankingService.deposit(
                account,
                new BigDecimal("50.00")
        );

        var loaded
                = repository.findByAccountNumber(accountNumber);

        assertEquals(
                new BigDecimal("150.00"),
                loaded.getBalance()
        );
    }
}
