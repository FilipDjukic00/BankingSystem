/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.service;
import com.filip.bankingsystem.exception.InsufficientFundsException;
import com.filip.bankingsystem.model.BankAccount;
import java.math.BigDecimal;
import com.filip.bankingsystem.model.TransactionRecord;

/**
 *
 * @author UserUser
 */
public class TransferService {

    private final TransactionHistoryService historyService = new TransactionHistoryService();
    public void transfer(BankAccount sender,
                         BankAccount receiver,
                         BigDecimal amount)
            throws InsufficientFundsException {

        if (sender == null || receiver == null) {
            throw new IllegalArgumentException("Accounts cannot be null.");
        }

        if (sender.getAccountNumber().equals(receiver.getAccountNumber())) {
            throw new IllegalArgumentException(
                    "Sender and receiver accounts must be different."
            );
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero.");
        }
        sender.withdraw(amount);
        receiver.deposit(amount);
        
        historyService.addTransaction(
                new TransactionRecord(
                        sender.getAccountNumber(),
                        receiver.getAccountNumber(),
                        amount,
                        "TRANSFER"
                )
        ); 
    }
}