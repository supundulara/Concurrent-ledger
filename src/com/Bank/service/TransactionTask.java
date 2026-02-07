package com.Bank.service;

//Represents a unit of work to be processed by the bank
//This is a commad object
public class TransactionTask {

    public enum Type {
        TRANSFER,
        BALANCE_CHECK
    }

    private final Type type;
    private final long fromAccount;
    private final long toAccount;
    private final double amount;

    private TransactionTask(Type type, long from, long to, double amount) {
        this.type = type;
        this.fromAccount = from;
        this.toAccount = to;
        this.amount = amount;
    }

    public static TransactionTask transfer(long from, long to, double amount) {
        return new TransactionTask(Type.TRANSFER, from, to, amount);
    }

    public static TransactionTask balanceCheck(long accountId) {
        return new TransactionTask(Type.BALANCE_CHECK, accountId, -1, 0);
    }

    public Type getType() {
        return type;
    }

    public long getFromAccount() {
        return fromAccount;
    }

    public long getToAccount() {
        return toAccount;
    }

    public double getAmount() {
        return amount;
    }
}