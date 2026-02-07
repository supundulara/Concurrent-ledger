package com.Bank.util;

import java.util.concurrent.atomic.AtomicLong;

public class TransferStatsWithAtomic {

    private final AtomicLong transferCount = new AtomicLong(0);

    public void increment(){
        transferCount.incrementAndGet();
    }
    public long get(){
        return transferCount.get();
    }
}
