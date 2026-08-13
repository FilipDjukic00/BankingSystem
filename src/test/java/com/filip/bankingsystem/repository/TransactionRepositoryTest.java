package com.filip.bankingsystem.repository;

import com.filip.bankingsystem.model.CheckingAccount;
import com.filip.bankingsystem.model.TransactionRecord;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TransactionRepositoryTest {

    @Test
    void shouldSaveAndFindTransaction() throws Exception {

        AccountRepository accountRepository
                = new AccountRepository();

        TransactionRepository transactionRepository
                = new TransactionRepository();

        String senderAccountNumber = "901-901-901";
        String receiverAccountNumber = "902-902-902";

        CheckingAccount sender = new CheckingAccount(
                senderAccountNumber,
                "Test Sender",
                new BigDecimal("1000.00"),
                new BigDecimal("0.00"),
                "1111"
        );

        CheckingAccount receiver = new CheckingAccount(
                receiverAccountNumber,
                "Test Receiver",
                new BigDecimal("500.00"),
                new BigDecimal("0.00"),
                "2222"
        );

        try {

            accountRepository.save(sender);
            accountRepository.save(receiver);

            TransactionRecord transaction
                    = new TransactionRecord(
                            senderAccountNumber,
                            receiverAccountNumber,
                            new BigDecimal("150.00"),
                            "TRANSFER",
                            LocalDateTime.now()
                    );

            transactionRepository.save(transaction);

            List<TransactionRecord> transactions
                    = transactionRepository.findByAccountNumber(
                            senderAccountNumber
                    );

            assertFalse(transactions.isEmpty());

            TransactionRecord loaded = transactions.get(0);

            assertEquals(
                    senderAccountNumber,
                    loaded.getSenderAccount()
            );

            assertEquals(
                    receiverAccountNumber,
                    loaded.getReceiverAccount()
            );

            assertEquals(
                    new BigDecimal("150.00"),
                    loaded.getAmount()
            );

            assertEquals(
                    "TRANSFER",
                    loaded.getType()
            );

        } finally {

            transactionRepository.deleteByAccountNumber(
                    senderAccountNumber
            );

            accountRepository.deleteByAccountNumber(
                    senderAccountNumber
            );

            accountRepository.deleteByAccountNumber(
                    receiverAccountNumber
            );
        }
    }
}
