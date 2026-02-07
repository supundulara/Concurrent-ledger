package com.Bank.util;
/**
 * Central place for application-level constants.
 * Demonstrates:
 * - utility class pattern
 * - access modifiers
 * - immutability
 */
public class AppConfig {
    //Private constructor prevent instantiation
    private AppConfig(){}

    //Public constant-visible everywhere
    public static final int MAX_ACCOUNTS=1000;

    //Package-private constant-visible only inside com.bank.util
    static final int  INTERNAL_VERSION=1;
}
