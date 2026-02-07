package com.Bank.app;

import com.Bank.util.AppConfig;

//This is the entry point of the banking system
public class Main {

    public static void main(String[] args){
        System.out.println("===Concurrent Banking System===");
        System.out.println("Max accounts allowed: "+ AppConfig.MAX_ACCOUNTS);
    }
}
