package com.Bank.model;
/**
 * Represents a bank customer.
 * This class is designed to be IMMUTABLE.
 * Immutable objects are inherently thread-safe.
 */
public class Customer {
    private final long customerId;
    private final String name;

    public Customer(Long customerId, String name) {
        this.customerId = customerId;
        this.name=name;
    }
    public long getCustomerId() {
        return customerId;
    }
    public String getName() {
        return name;
    }

    /**
     * Immutable objects require proper equals & hashCode
     * for correct behavior in collections.
     */
    @Override
    public boolean equals(Object o){
        if(this == o) return true;

        if(!(o instanceof Customer)) return false;
        Customer customer = (Customer) o;
        return customerId == customer.customerId;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(customerId);
    }
}
