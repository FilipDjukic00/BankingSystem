package com.filip.bankingsystem.service;

import com.filip.bankingsystem.exception.InsufficientFundsException;
import com.filip.bankingsystem.model.BankAccount;
import com.filip.bankingsystem.model.TransactionRecord;
import com.filip.bankingsystem.repository.AccountRepository;
import com.filip.bankingsystem.repository.TransactionRepository;
import com.filip.bankingsystem.database.DatabaseConnection;
import java.math.BigDecimal;
import java.util.List;
import java.sql.SQLException;
import java.sql.Connection;
import java.time.LocalDateTime;

public class TransferService {

    private final TransactionHistoryService historyService = new TransactionHistoryService();

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransferService() {
        this.accountRepository = new AccountRepository();
        this.transactionRepository = new TransactionRepository();
    }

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
                        "TRANSFER",
                        LocalDateTime.now()
                )
        );
    }

    public void transferBetweenAccounts(
            String senderAccountNumber,
            String receiverAccountNumber,
            BigDecimal amount
    ) throws InsufficientFundsException, SQLException {

        BankAccount sender
                = accountRepository.findByAccountNumber(senderAccountNumber);

        BankAccount receiver
                = accountRepository.findByAccountNumber(receiverAccountNumber);

        if (sender == null) {
            throw new IllegalArgumentException(
                    "Sender account does not exist."
            );
        }

        if (receiver == null) {
            throw new IllegalArgumentException(
                    "Receiver account does not exist."
            );
        }

        if (sender.getAccountNumber()
                .equals(receiver.getAccountNumber())) {

            throw new IllegalArgumentException(
                    "Cannot transfer money to the same account."
            );
        }

        sender.withdraw(amount);
        receiver.deposit(amount);

        accountRepository.update(sender);
        accountRepository.update(receiver);
    }

    public void transferFromDatabase(
            String senderAccountNumber,
            String receiverAccountNumber,
            BigDecimal amount
    ) throws Exception {

        Connection connection = null;

        try {

            connection = DatabaseConnection.getConnection();

            connection.setAutoCommit(false);

            BankAccount sender
                    = accountRepository.findByAccountNumber(
                            senderAccountNumber
                    );

            BankAccount receiver
                    = accountRepository.findByAccountNumber(
                            receiverAccountNumber
                    );

            if (sender == null) {
                throw new IllegalArgumentException(
                        "Sender account does not exist."
                );
            }

            if (receiver == null) {
                throw new IllegalArgumentException(
                        "Receiver account does not exist."
                );
            }

            if (senderAccountNumber.equals(receiverAccountNumber)) {
                throw new IllegalArgumentException(
                        "Sender and receiver cannot be the same account."
                );
            }

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Transfer amount must be greater than zero."
                );
            }

            sender.withdraw(amount);
            receiver.deposit(amount);

            accountRepository.update(connection, sender);

            accountRepository.update(connection, receiver);

            TransactionRecord transaction
                    = new TransactionRecord(
                            sender.getAccountNumber(),
                            receiver.getAccountNumber(),
                            amount,
                            "TRANSFER",
                            LocalDateTime.now()
                    );

            transactionRepository.save(connection, transaction);

            connection.commit();

        } catch (Exception e) {

            if (connection != null) {
                connection.rollback();
            }

            throw e;

        } finally {

            if (connection != null) {
                connection.close();
            }
        }
    }

    public List<TransactionRecord> getTransactionHistory(
            String accountNumber
    ) throws SQLException {

        return transactionRepository
                .findByAccountNumber(accountNumber);
    }
}
