package com.Bank.app;

import com.Bank.model.Account;
import com.Bank.repository.AccountRepository;
import com.Bank.repository.InMemoryAccountRepository;
import com.Bank.service.AccountService;
import com.Bank.service.TransactionTask;
import com.Bank.util.AppConfig;
import com.Bank.util.TransferStatsWithAtomic;
import com.Bank.util.TransferStatsWithLock;

import java.util.concurrent.*;

//This is the entry point of the banking system
public class Main {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("===Concurrent Banking System===");

        // Create repository (in-memory DB)
        AccountRepository repository = new InMemoryAccountRepository();

        // Create service layer
        AccountService accountService = new AccountService(repository);

        long acc1 = 1L;
        long acc2 = 2L;

        accountService.createAccount(acc1,1000);
        accountService.createAccount(acc2,1000);

        ExecutorService executor = Executors.newFixedThreadPool(4);

        //TransferStatsWithAtomic stats = new TransferStatsWithAtomic();
        TransferStatsWithLock stats = new TransferStatsWithLock();

        long start = System.currentTimeMillis();
        for(int i=0; i< 1000000;i++){
            executor.submit(stats::increment);
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        long end = System.currentTimeMillis();

        System.out.println("Count = "+ stats.get());
        System.out.println("Total time: " + (end-start));

        System.out.println("Simulation finished");







    }
}
