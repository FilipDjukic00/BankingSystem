package com.filip.bankingsystem.repository;

import com.filip.bankingsystem.database.DatabaseConnection;
import com.filip.bankingsystem.model.TransactionRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {

    public void save(TransactionRecord transaction)
            throws SQLException {

        try (Connection connection
                = DatabaseConnection.getConnection()) {

            save(connection, transaction);
        }
    }

    public void save(
            Connection connection,
            TransactionRecord transaction
    ) throws SQLException {

        String sql = """
                INSERT INTO Transactions
                (
                    sender_account,
                    receiver_account,
                    amount,
                    type,
                    timestamp
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement
                = connection.prepareStatement(sql)) {

            statement.setString(
                    1,
                    transaction.getSenderAccount()
            );

            statement.setString(
                    2,
                    transaction.getReceiverAccount()
            );

            statement.setBigDecimal(
                    3,
                    transaction.getAmount()
            );

            statement.setString(
                    4,
                    transaction.getType()
            );

            statement.setTimestamp(
                    5,
                    java.sql.Timestamp.valueOf(
                            transaction.getTimestamp()
                    )
            );

            statement.executeUpdate();
        }
    }

    public List<TransactionRecord> findByAccountNumber(
            String accountNumber
    ) throws SQLException {

        List<TransactionRecord> transactions = new ArrayList<>();

        String sql = """
                SELECT *
                FROM Transactions
                WHERE sender_account = ?
                   OR receiver_account = ?
                ORDER BY timestamp DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setString(2, accountNumber);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    TransactionRecord transaction
                            = new TransactionRecord(
                                    resultSet.getString("sender_account"),
                                    resultSet.getString("receiver_account"),
                                    resultSet.getBigDecimal("amount"),
                                    resultSet.getString("type"),
                                    resultSet.getTimestamp("timestamp")
                                            .toLocalDateTime()
                            );

                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }

    public void deleteByAccountNumber(String accountNumber)
            throws SQLException {

        String sql = """
                DELETE FROM Transactions
                WHERE sender_account = ?
                   OR receiver_account = ?
                """;

        try (Connection connection
                = DatabaseConnection.getConnection(); PreparedStatement statement
                = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setString(2, accountNumber);

            statement.executeUpdate();
        }
    }
}
