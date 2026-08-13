USE BankingSystemDB;
GO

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
VALUES
(
    '111-111-111',
    'filip',
    '1234',
    20200.00,
    'CHECKING',
    'EUR',
    NULL,
    1200.00
),
(
    '222-222-222',
    'Marko Markovic',
    '5678',
    500.00,
    'SAVINGS',
    'EUR',
    0.0500,
    NULL
),
(
    '333-333-333',
    'Nikola Nikolic',
    '1234',
    1000.00,
    'CHECKING',
    'EUR',
    NULL,
    300.00
);
GO