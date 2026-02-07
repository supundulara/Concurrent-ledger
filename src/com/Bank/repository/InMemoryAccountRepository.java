package com.Bank.repository;

import com.Bank.model.Account;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryAccountRepository implements  AccountRepository{
    //Internal storage (not-thread safe) - for demonstration - will change later
    private final Map<Long, Account> accountStore = new HashMap<>();

    @Override
    public void save(Account account) {
        System.out.println(
                "Saving account " + account.getAccountId() +
                        " by thread " + Thread.currentThread().getName()
        );
        accountStore.put(account.getAccountId(), account);
    }

    @Override
    public Optional<Account> findById(long accountId){
        return Optional.ofNullable(accountStore.get(accountId));
    }

    @Override
    public boolean existsById(long accountId){
        return accountStore.containsKey(accountId);
    }
}
