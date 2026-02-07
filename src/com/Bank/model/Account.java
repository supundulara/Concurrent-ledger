package com.Bank.model;


import java.util.concurrent.locks.ReentrantLock;

/**
 * Represents a bank account.
 * IMPORTANT DESIGN NOTES:
 * - accountId is immutable (final)
 * - balance is mutable BUT protected by a lock
 * - each Account has its OWN lock (fine-grained locking)
 * This design is intentional for concurrency.
 */
public class Account {
    //Unique identifier for the account (never changes)
    private final long accountId;

    //Account balance (mutable,shared state)
    private double balance;

    //Each account has its own lock
    private final ReentrantLock lock = new ReentrantLock();

    public Account(long accountId, double initialBalance){
        this.accountId = accountId;
        this.balance = initialBalance;
    }

    public long getAccountId(){
        return accountId;
    }
    /**
     * Returns the current balance.
     *
     * We lock even for reads to guarantee visibility
     * and avoid seeing stale values.
     */
    public double getBalance(){
        lock.lock();
        try{
            return balance;
        } finally{
            lock.unlock();
        }
    }

    //Deposit money to the account
    public void deposit(double amount){
        if(amount<= 0){
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }

        lock.lock();
        try{
            balance += amount;
        } finally {
            lock.unlock();
        }
    }

    //Withdraw money from the account
    public void withdraw(double amount){
        if(amount <=0){
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
        lock.lock();
        try{
            if(balance < amount){
                throw new IllegalStateException("Insufficient balance");
            }

            balance -= amount;
        } finally {
            lock.unlock();
        }

    }

    /**
     * Exposes the lock so higher-level services
     * (like transfer service) can coordinate locking.
     */
    public ReentrantLock getLock(){
        return lock;
    }








}
