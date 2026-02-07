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

    //Transfer money from one to another
    //This implementation is intentionally causing a deadlock
    public void transfer(long fromAccountId, long toAccountId, double amount){
        Account from = accountRepository.findById(fromAccountId)
                .orElseThrow(()->new IllegalArgumentException("Account with id: " + fromAccountId + " not found"));

        Account to = accountRepository.findById(toAccountId)
                .orElseThrow(()->new IllegalArgumentException("Account with id: " + toAccountId + " not found"));

        //Dangerous 0 no lock ordering
        from.getLock().lock();
        try{
            //Artificial delay to increase deadlock chance
            Thread.sleep(100);
            to.getLock().lock();
            try {
                from.withdraw(amount);
                to.withdraw(amount);
            }finally {
                to.getLock().unlock();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            from.getLock().unlock();
        }
    }




}
