package com.filip.bankingsystem.repository;

import com.filip.bankingsystem.model.CheckingAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class AccountRepositorySaveTest {

    @Test
    void shouldSaveAndLoadCheckingAccount() throws Exception {

        AccountRepository repository = new AccountRepository();

        String accountNumber
                = "TEST-" + System.currentTimeMillis();

        CheckingAccount account = new CheckingAccount(
                accountNumber,
                "JUnit Test User",
                new BigDecimal("1000.00"),
                new BigDecimal("500.00"),
                "1234"
        );

        repository.save(account);

        var loaded
                = repository.findByAccountNumber(accountNumber);

        assertNotNull(loaded);
        assertEquals(accountNumber, loaded.getAccountNumber());
        assertEquals(
                new BigDecimal("1000.00"),
                loaded.getBalance()
        );
    }
}
