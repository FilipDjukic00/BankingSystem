package com.filip.bankingsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
            String type,
            LocalDateTime timestamp) {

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
