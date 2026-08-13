package com.filip.bankingsystem.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ForeignCurrencySavingsAccountTest {

    @Test
    void applyInterestShouldAddNetInterestAfterTax() {

        ForeignCurrencySavingsAccount account
                = new ForeignCurrencySavingsAccount(
                        "333-333-333",
                        "Filip Djukic",
                        new BigDecimal("1000.00"),
                        "EUR",
                        new BigDecimal("0.05"),
                        "9999"
                );

        account.applyInterest();

        assertEquals(
                new BigDecimal("1042.50"),
                account.getBalance()
        );
    }

    @Test
    void applyInterestShouldNotChangeBalanceWhenRateIsZero() {

        ForeignCurrencySavingsAccount account
                = new ForeignCurrencySavingsAccount(
                        "333-333-333",
                        "Filip Djukic",
                        new BigDecimal("1000.00"),
                        "EUR",
                        BigDecimal.ZERO,
                        "9999"
                );

        account.applyInterest();

        assertEquals(
                new BigDecimal("1000.00"),
                account.getBalance()
        );
    }
}
