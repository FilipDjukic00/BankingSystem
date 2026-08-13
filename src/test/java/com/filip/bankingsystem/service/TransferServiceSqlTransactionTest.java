package com.filip.bankingsystem.service;

import com.filip.bankingsystem.model.CheckingAccount;
import com.filip.bankingsystem.repository.AccountRepository;
import com.filip.bankingsystem.repository.TransactionRepository;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TransferServiceSqlTransactionTest {

    @Test
    void shouldTransferMoneyAndPersistChanges() throws Exception {

        AccountRepository repository
                = new AccountRepository();

        TransactionRepository transactionRepository
                = new TransactionRepository();

        TransferService transferService
                = new TransferService();

        String testId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        String senderNumber = "TEST-S-" + testId;
        String receiverNumber = "TEST-R-" + testId;

        CheckingAccount sender = new CheckingAccount(
                senderNumber,
                "Sender User",
                new BigDecimal("1000.00"),
                new BigDecimal("0.00"),
                "1111"
        );

        CheckingAccount receiver = new CheckingAccount(
                receiverNumber,
                "Receiver User",
                new BigDecimal("200.00"),
                new BigDecimal("0.00"),
                "2222"
        );

        try {

            repository.save(sender);
            repository.save(receiver);

            transferService.transferFromDatabase(
                    senderNumber,
                    receiverNumber,
                    new BigDecimal("300.00")
            );

            var updatedSender
                    = repository.findByAccountNumber(senderNumber);

            var updatedReceiver
                    = repository.findByAccountNumber(receiverNumber);

            assertNotNull(updatedSender);
            assertNotNull(updatedReceiver);

            assertEquals(
                    new BigDecimal("700.00"),
                    updatedSender.getBalance()
            );

            assertEquals(
                    new BigDecimal("500.00"),
                    updatedReceiver.getBalance()
            );

        } finally {

            transactionRepository.deleteByAccountNumber(senderNumber);
            transactionRepository.deleteByAccountNumber(receiverNumber);

            repository.deleteByAccountNumber(senderNumber);
            repository.deleteByAccountNumber(receiverNumber);
        }
    }
}
