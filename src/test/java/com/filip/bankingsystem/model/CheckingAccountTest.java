/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.model;
import com.filip.bankingsystem.exception.InsufficientFundsException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
/**
 *
 * @author UserUser
 */
public class CheckingAccountTest {
    @Test
    void depositShouldIncreaseBalance() {

        CheckingAccount account = new CheckingAccount(
                "111-111-111",
                "Filip Djukic",
                new BigDecimal("1000.00"),
                new BigDecimal("500.00"),
                "1234"
        );

        account.deposit(new BigDecimal("250.00"));

        assertEquals(
                new BigDecimal("1250.00"),
                account.getBalance()
        );
    }
    @Test
    void withdrawShouldThrowExceptionWhenFundsAreInsufficient() {

        CheckingAccount account = new CheckingAccount(
                "111-111-111",
                "Filip Djukic",
                new BigDecimal("1000.00"),
                BigDecimal.ZERO,
                "1234"
        );

        assertThrows(
                InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("2000.00"))
        );
    }    
}
