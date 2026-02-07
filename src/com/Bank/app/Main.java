package com.Bank.app;

import com.Bank.model.Account;
import com.Bank.repository.AccountRepository;
import com.Bank.repository.InMemoryAccountRepository;
import com.Bank.service.AccountService;
import com.Bank.util.AppConfig;

import java.util.concurrent.*;

//This is the entry point of the banking system
public class Main {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("===Concurrent Banking System===");

        // Create repository (in-memory DB)
        AccountRepository repository = new InMemoryAccountRepository();

        // Create service layer
        AccountService accountService = new AccountService(repository);

        long acc1 = 1L;
        long acc2 = 2L;

        accountService.createAccount(acc1,1000);
        accountService.createAccount(acc2,1000);

        ExecutorService executor = Executors.newFixedThreadPool(4);

        Callable<Double> task = ()->{
            accountService.transfer(acc1,acc2,10);
            return accountService.getaBalance(acc1);
        };

        Future<Double> future = executor.submit(task);

        try{
            Double balance = future.get(); //block until done
            System.out.println("Balance is " + balance);
        }catch(Exception e){
            e.printStackTrace();
        }

        if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }

        System.out.println("Simulation finished");







    }
}
