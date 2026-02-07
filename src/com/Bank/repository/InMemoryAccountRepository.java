package com.Bank.repository;

import com.Bank.model.Account;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Thread-safe in-memory account repository.
 * Uses ConcurrentHashMap to ensure atomic operations.
 */
public class InMemoryAccountRepository implements  AccountRepository{
    // hashmap is unsafe
    private final ConcurrentMap<Long, Account> accountStore = new ConcurrentHashMap<>();

    @Override
    public void save(Account account) {
        Account existing = accountStore.putIfAbsent(account.getAccountId(), account);

        if(existing != null){
            throw  new IllegalStateException("Account already exists"+account.getAccountId());
        }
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
