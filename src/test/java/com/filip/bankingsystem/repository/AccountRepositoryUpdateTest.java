package com.filip.bankingsystem.repository;

import com.filip.bankingsystem.model.CheckingAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class AccountRepositoryUpdateTest {

    @Test
    void shouldUpdateAccountBalance() throws Exception {

        AccountRepository repository = new AccountRepository();

        String accountNumber
                = "UPDATE-" + System.currentTimeMillis();

        CheckingAccount account = new CheckingAccount(
                accountNumber,
                "Update User",
                new BigDecimal("500.00"),
                new BigDecimal("200.00"),
                "1234"
        );

        repository.save(account);

        account.deposit(new BigDecimal("300.00"));

        repository.update(account);

        var updated
                = repository.findByAccountNumber(accountNumber);

        assertEquals(
                new BigDecimal("800.00"),
                updated.getBalance()
        );
    }
}
