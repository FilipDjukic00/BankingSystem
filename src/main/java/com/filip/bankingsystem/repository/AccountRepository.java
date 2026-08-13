package com.filip.bankingsystem.repository;

import com.filip.bankingsystem.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.filip.bankingsystem.model.BankAccount;
import com.filip.bankingsystem.model.CheckingAccount;
import com.filip.bankingsystem.model.SavingsAccount;
import com.filip.bankingsystem.model.ForeignCurrencyAccount;
import com.filip.bankingsystem.model.ForeignCurrencySavingsAccount;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AccountRepository {

    public List<BankAccount> findAll() {

        List<BankAccount> accounts = new ArrayList<>();

        String sql = "SELECT * FROM Accounts";

        try (Connection connection
                = DatabaseConnection.getConnection(); PreparedStatement statement
                = connection.prepareStatement(sql); ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                accounts.add(mapResultSetToAccount(resultSet));
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error while loading accounts: "
                    + e.getMessage()
            );
        }

        return accounts;
    }

    public BankAccount findByAccountNumber(String accountNumber) {

        String sql = """
                SELECT *
                FROM Accounts
                WHERE account_number = ?
                """;

        try (Connection connection
                = DatabaseConnection.getConnection(); PreparedStatement statement
                = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSetToAccount(resultSet);
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "Error while searching for account: "
                    + e.getMessage()
            );
        }

        return null;
    }

    private BankAccount mapResultSetToAccount(ResultSet rs) throws SQLException {

        String accountType = rs.getString("account_type");
        String accountNumber = rs.getString("account_number");
        String owner = rs.getString("owner_name");
        String pin = rs.getString("pin");
        BigDecimal balance = rs.getBigDecimal("balance");
        String currency = rs.getString("currency");
        BigDecimal interestRate = rs.getBigDecimal("interest_rate");
        BigDecimal overdraftLimit = rs.getBigDecimal("overdraft_limit");

        return switch (accountType) {

            case "CHECKING" ->
                new CheckingAccount(
                accountNumber,
                owner,
                balance,
                overdraftLimit,
                pin
                );

            case "SAVINGS" ->
                new SavingsAccount(
                accountNumber,
                owner,
                balance,
                interestRate,
                pin
                );

            case "FOREIGN_CURRENCY" ->
                new ForeignCurrencyAccount(
                accountNumber,
                owner,
                balance,
                currency,
                pin
                );

            case "FOREIGN_CURRENCY_SAVINGS" ->
                new ForeignCurrencySavingsAccount(
                accountNumber,
                owner,
                balance,
                currency,
                interestRate,
                pin
                );

            default ->
                throw new IllegalArgumentException(
                        "Unknown account type: " + accountType
                );
        };
    }

    public void save(BankAccount account) throws SQLException {

        String sql = """
                INSERT INTO Accounts
                (
                    account_number,
                    owner_name,
                    pin,
                    balance,
                    account_type,
                    currency,
                    interest_rate,
                    overdraft_limit
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getOwner());
            statement.setString(3, account.getPin());
            statement.setBigDecimal(4, account.getBalance());

            if (account instanceof CheckingAccount checkingAccount) {

                statement.setString(5, "CHECKING");
                statement.setString(6, "EUR");
                statement.setBigDecimal(7, null);
                statement.setBigDecimal(
                        8,
                        checkingAccount.getOverdraftLimit()
                );

            } else if (account instanceof SavingsAccount savingsAccount) {

                statement.setString(5, "SAVINGS");
                statement.setString(6, "EUR");
                statement.setBigDecimal(
                        7,
                        savingsAccount.getInterestRate()
                );
                statement.setBigDecimal(8, null);

            } else if (account instanceof ForeignCurrencyAccount foreignCurrencyAccount) {

                statement.setString(5, "FOREIGN_CURRENCY");
                statement.setString(
                        6,
                        foreignCurrencyAccount.getCurrency().getCurrencyCode()
                );
                statement.setBigDecimal(7, null);
                statement.setBigDecimal(8, null);

            } else if (account instanceof ForeignCurrencySavingsAccount foreignCurrencySavingsAccount) {

                statement.setString(5, "FOREIGN_CURRENCY_SAVINGS");
                statement.setString(
                        6,
                        foreignCurrencySavingsAccount.getCurrency().getCurrencyCode()
                );
                statement.setBigDecimal(
                        7,
                        foreignCurrencySavingsAccount.getInterestRate()
                );
                statement.setBigDecimal(8, null);

            } else {
                throw new IllegalArgumentException(
                        "Unsupported account type: "
                        + account.getClass().getSimpleName()
                );
            }

            statement.executeUpdate();
        }
    }

    public void update(BankAccount account) throws SQLException {

        try (Connection connection
                = DatabaseConnection.getConnection()) {

            update(connection, account);
        }
    }

    public void update(
            Connection connection,
            BankAccount account
    ) throws SQLException {

        String sql = """
                UPDATE Accounts
                SET
                    owner_name = ?,
                    pin = ?,
                    balance = ?,
                    currency = ?,
                    interest_rate = ?,
                    overdraft_limit = ?
                WHERE account_number = ?
                """;

        try (PreparedStatement statement
                = connection.prepareStatement(sql)) {

            statement.setString(
                    1,
                    account.getOwner()
            );

            statement.setString(
                    2,
                    account.getPin()
            );

            statement.setBigDecimal(
                    3,
                    account.getBalance()
            );

            if (account instanceof CheckingAccount checkingAccount) {

                statement.setString(4, "EUR");
                statement.setBigDecimal(5, null);
                statement.setBigDecimal(
                        6,
                        checkingAccount.getOverdraftLimit()
                );

            } else if (account instanceof SavingsAccount savingsAccount) {

                statement.setString(4, "EUR");
                statement.setBigDecimal(
                        5,
                        savingsAccount.getInterestRate()
                );
                statement.setBigDecimal(6, null);

            } else if (account instanceof ForeignCurrencyAccount foreignCurrencyAccount) {

                statement.setString(
                        4,
                        foreignCurrencyAccount
                                .getCurrency()
                                .getCurrencyCode()
                );

                statement.setBigDecimal(5, null);
                statement.setBigDecimal(6, null);

            } else if (account instanceof ForeignCurrencySavingsAccount foreignCurrencySavingsAccount) {

                statement.setString(
                        4,
                        foreignCurrencySavingsAccount
                                .getCurrency()
                                .getCurrencyCode()
                );

                statement.setBigDecimal(
                        5,
                        foreignCurrencySavingsAccount
                                .getInterestRate()
                );

                statement.setBigDecimal(6, null);

            } else {
                throw new IllegalArgumentException(
                        "Unsupported account type: "
                        + account.getClass().getSimpleName()
                );
            }

            statement.setString(
                    7,
                    account.getAccountNumber()
            );

            statement.executeUpdate();
        }
    }

    public void deleteByAccountNumber(String accountNumber)
            throws SQLException {

        String sql = """
                DELETE FROM Accounts
                WHERE account_number = ?
                """;

        try (Connection connection
                = DatabaseConnection.getConnection(); PreparedStatement statement
                = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            statement.executeUpdate();
        }
    }
}
