package com.Bank.app;

import com.Bank.model.Account;
import com.Bank.repository.AccountRepository;
import com.Bank.repository.InMemoryAccountRepository;
import com.Bank.service.AccountService;
import com.Bank.util.AppConfig;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

//This is the entry point of the banking system
public class Main {

    public static void main(String[] args){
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

        for(int i=0;i<10;i++){
            executor.submit(()->{
                accountService.transfer(acc1,acc2,10);
                double b1 = accountService.getaBalance(acc1);
                double b2 = accountService.getaBalance(acc2);
                System.out.println(b1+","+b2);
            });

        }

        executor.shutdown();






    }
}
