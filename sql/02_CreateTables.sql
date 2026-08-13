USE BankingSystemDB;
GO

CREATE TABLE Accounts
(
    id INT IDENTITY(1,1) NOT NULL,
    account_number VARCHAR(20) NOT NULL,
    owner_name VARCHAR(100) NOT NULL,
    pin VARCHAR(10) NOT NULL,
    balance DECIMAL(15,2) NOT NULL,
    account_type VARCHAR(30) NOT NULL,
    currency VARCHAR(10) NULL,
    interest_rate DECIMAL(5,4) NULL,
    overdraft_limit DECIMAL(15,2) NULL,

    CONSTRAINT PK_Accounts
        PRIMARY KEY (id),

    CONSTRAINT UQ_Accounts_AccountNumber
        UNIQUE (account_number)
);
GO


CREATE TABLE Transactions
(
    id INT IDENTITY(1,1) NOT NULL,
    sender_account VARCHAR(20) NOT NULL,
    receiver_account VARCHAR(20) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    type VARCHAR(30) NOT NULL,
    timestamp DATETIME2(7) NOT NULL,

    CONSTRAINT PK_Transactions
        PRIMARY KEY (id),

    CONSTRAINT FK_Transactions_Sender
        FOREIGN KEY (sender_account)
        REFERENCES Accounts(account_number),

    CONSTRAINT FK_Transactions_Receiver
        FOREIGN KEY (receiver_account)
        REFERENCES Accounts(account_number)
);
GO