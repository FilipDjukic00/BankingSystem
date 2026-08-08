/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.filip.bankingsystem.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.filip.bankingsystem.exception.InsufficientFundsException;
/**
 *
 * @author UserUser
 */
public class TransactionRecord {
    private String senderAccount;
    private String receiverAccount;
    private BigDecimal amount;
    private String type;
    private LocalDateTime timestamp;

    public TransactionRecord() {
        // Required for Gson deserialization
    }

    public TransactionRecord(String senderAccount,
                             String receiverAccount,
                             BigDecimal amount,
                             String type) {

        this.senderAccount = senderAccount;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.type = type;
        this.timestamp = LocalDateTime.now();
    }

    public String getSenderAccount() {
        return senderAccount;
    }

    public String getReceiverAccount() {
        return receiverAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
            return "TransactionRecord{"
                    + "type='" + type + "'"
                    + ", senderAccount='" + senderAccount + "'"
                    + ", receiverAccount='" + receiverAccount + "'"
                    + ", amount=" + amount
                    + ", timestamp=" + timestamp
                    + "}";
    } 
}
