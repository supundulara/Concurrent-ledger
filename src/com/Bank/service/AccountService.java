package com.Bank.service;

import com.Bank.model.Account;
import com.Bank.repository.AccountRepository;

//contains business login , coordinates between repo and domain object
public class AccountService {
    private final AccountRepository accountRepository;

    //Dependancy injection via constructor
    public AccountService (AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    //Create a new account
    public void createAccount(long accountId, double initialbalance){
        if (accountRepository.existsById(accountId)){
            throw new IllegalStateException("Account with id: " + accountId + " already exists");

        }
        Account account = new Account(accountId, initialbalance);
        accountRepository.save(account);
    }

    //Fetches account balance
    public double getaBalance(long accountId){
        Account account = accountRepository.findById(accountId)
                .orElseThrow(()->new IllegalArgumentException("Account with id: " + accountId + " not found"));

    return  account.getBalance();
    }


}
