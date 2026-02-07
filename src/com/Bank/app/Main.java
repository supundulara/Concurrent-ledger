package com.Bank.app;

import com.Bank.model.Account;
import com.Bank.util.AppConfig;

//This is the entry point of the banking system
public class Main {

    public static void main(String[] args){
        System.out.println("===Concurrent Banking System===");
        System.out.println("Max accounts allowed: "+ AppConfig.MAX_ACCOUNTS);

        Account acc = new Account(1,1000);
        acc.deposit(500);
        System.out.println("Account deposited with $"+acc.getBalance());
    }
}
