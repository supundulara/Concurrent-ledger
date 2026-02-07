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
    //This is a Deadlock-Free implementation
    public void transfer(long fromAccountId, long toAccountId, double amount){
        Account from = accountRepository.findById(fromAccountId)
                .orElseThrow(()->new IllegalArgumentException("Account with id: " + fromAccountId + " not found"));

        Account to = accountRepository.findById(toAccountId)
                .orElseThrow(()->new IllegalArgumentException("Account with id: " + toAccountId + " not found"));

        //Determine lock order
        Account firstLock = from.getAccountId()<to.getAccountId()?from:to;
        Account secondLock = from.getAccountId()<to.getAccountId()?to:from;



        firstLock.getLock().lock();
        try{
            //Artificial delay to ensure
            Thread.sleep(500);
            secondLock.getLock().lock();
            try{
                from.withdraw(amount);
                to.deposit(amount);
            }finally {
                secondLock.getLock().unlock();
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            firstLock.getLock().unlock();
        }
    }




}
