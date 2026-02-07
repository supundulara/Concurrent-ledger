package com.Bank.app;

import com.Bank.model.Account;
import com.Bank.repository.AccountRepository;
import com.Bank.repository.InMemoryAccountRepository;
import com.Bank.service.AccountService;
import com.Bank.util.AppConfig;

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

        //Thread A: 1-> 2
        Thread t1 = new Thread(()-> accountService.transfer(acc1,acc2,100));

        //Thread B: 2-> 1
        Thread t2 = new Thread(()-> accountService.transfer(acc2,acc1,100));

        t1.start();
        t2.start();

        try{
            t1.join();
            t2.join();
        }catch(Exception e){}

        System.out.println("Transfer completed");


    }
}
