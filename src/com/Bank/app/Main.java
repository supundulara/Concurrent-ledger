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


        //Number of concurrent threads
        int threadCount = 100;

        //Each thread will try to withdraw 10
        Runnable withdrawTask = () ->{
            try{
                accountService.createAccount(2L,100);
            } catch (Exception e){}
        };

        Thread[] threads = new Thread[threadCount];

        //Create threads
        for (int i =0;i<threadCount;i++){
            threads[i] = new Thread(withdrawTask);
            threads[i].start();
        }


        //Wait all threads to finish
        for (Thread thread: threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }


    }
}
