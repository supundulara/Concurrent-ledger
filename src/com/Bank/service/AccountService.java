package com.Bank.service;

import com.Bank.model.Account;
import com.Bank.repository.AccountRepository;

import java.util.concurrent.atomic.AtomicInteger;

//contains business login , coordinates between repo and domain object
public class AccountService {
    private final AccountRepository accountRepository;

    //Thread safe counter
    private final AtomicInteger createCount = new AtomicInteger(0);


    //Dependancy injection via constructor
    public AccountService (AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    //Create a new account
    public void createAccount(long accountId, double initialbalance){

        Account account = new Account(accountId,initialbalance);

        accountRepository.save(account);
        int count = createCount.incrementAndGet();
        System.out.println("CreateAccount executed "+count+" times.");
    }

    //Fetches account balance
    public double getaBalance(long accountId){
        Account account = accountRepository.findById(accountId)
                .orElseThrow(()->new IllegalArgumentException("Account with id: " + accountId + " not found"));

    return  account.getBalance();
    }

    //withdraw money from an account
    //This method looks safe but its not when multiple threads call it concurrently
    public void withdraw(long accountId, double amount){
        Account account = accountRepository.findById(accountId)
                .orElseThrow(()-> new IllegalArgumentException("Account with id: " + accountId + " not found"));
        account.withdraw(amount);
    }


}
