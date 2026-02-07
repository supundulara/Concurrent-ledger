package com.Bank.util;

public class TransferStatsWithLock {

    private long transferCount = 0;

    public synchronized void increment(){
        transferCount++;
    }
    public synchronized  long get(){
        return transferCount;
    }
}
