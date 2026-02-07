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

        //Create a test account
        accountService.createAccount(1,1000);

        //Read balance
        double balance = accountService.getaBalance(1);
        System.out.println("Balance of account: " + balance);
    }
}
