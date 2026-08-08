/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.service;
import com.filip.bankingsystem.model.CheckingAccount;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 *
 * @author UserUser
 */
public class TransferServiceTest {
    @Test
    void transferShouldMoveMoneyBetweenAccounts() throws Exception {

        CheckingAccount sender = new CheckingAccount(
                "111-111-111",
                "Filip Djukic",
                new BigDecimal("1000.00"),
                BigDecimal.ZERO,
                "1234"
        );

        CheckingAccount receiver = new CheckingAccount(
                "222-222-222",
                "Marko Markovic",
                new BigDecimal("500.00"),
                BigDecimal.ZERO,
                "5678"
        );

        TransferService transferService = new TransferService();

        transferService.transfer(
                sender,
                receiver,
                new BigDecimal("200.00")
        );

        assertEquals(
                new BigDecimal("800.00"),
                sender.getBalance()
        );

        assertEquals(
                new BigDecimal("700.00"),
                receiver.getBalance()
        );
    }
    @Test
    void transferShouldThrowExceptionWhenSenderHasInsufficientFunds() {

        CheckingAccount sender = new CheckingAccount(
                "111-111-111",
                "Filip Djukic",
                new BigDecimal("100.00"),
                BigDecimal.ZERO,
                "1234"
        );

        CheckingAccount receiver = new CheckingAccount(
                "222-222-222",
                "Marko Markovic",
                new BigDecimal("500.00"),
                BigDecimal.ZERO,
                "5678"
        );

        TransferService transferService = new TransferService();

        assertThrows(
                Exception.class,
                () -> transferService.transfer(
                        sender,
                        receiver,
                        new BigDecimal("1000.00")
                )
        );
    }
}
