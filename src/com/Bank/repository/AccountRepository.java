package com.Bank.repository;

import com.Bank.model.Account;

import java.util.Optional;

public interface AccountRepository {
    /**
     * Saves a new account.
     */
    void save(Account account);

    /**
     * Finds an account by its ID.
     */
    Optional<Account> findById(long accountId);

    /**
     * Checks if an account exists.
     */
    boolean existsById(long accountId);
}