package com.Bank.model;

import java.time.Instant;

public class Transaction {
    private final long transactionId;
    private final long fromAccountId;
    private final long toAccountId;
    private final double amount;
    private final TransactionType type;
    private final Instant timestamp;

    public Transaction(long transactionId, long fromAccountId, long toAccountId, double amount, TransactionType type, Instant timestamp) {
        this.transactionId = transactionId;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.amount = amount;
        this.type = type;
        this.timestamp = timestamp;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public long getFromAccountId() {
        return fromAccountId;
    }

    public long getToAccountId() {
        return toAccountId;
    }

    public double getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
