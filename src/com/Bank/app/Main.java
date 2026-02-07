package com.Bank.app;

import com.Bank.model.Account;
import com.Bank.repository.AccountRepository;
import com.Bank.repository.InMemoryAccountRepository;
import com.Bank.service.AccountService;
import com.Bank.service.TransactionTask;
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

        BlockingQueue<TransactionTask> queue = new LinkedBlockingQueue<>(10);

        Runnable atmProducer = ()->{
            try{
                for(int i=0; i<20;i++){
                    TransactionTask task = TransactionTask.transfer(acc1,acc2,5);

                    queue.put(task); //Blocks if the queue is full
                    System.out.println("ATM produced transfer");
                    Thread.sleep(100);
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable bankConsumer=()->{
            try{
                while(true){
                    TransactionTask task = queue.take(); //BLOCKS if empty
                    switch(task.getType()){
                        case TRANSFER->{
                            accountService.transfer(task.getFromAccount(),task.getToAccount(),task.getToAccount());
                            System.out.println("Proceed transfer");
                        }

                        case BALANCE_CHECK -> {
                            double bal = accountService.getaBalance(task.getFromAccount());
                            System.out.println("Balance is " + bal);
                        }
                    }
                }
            } catch(InterruptedException e){
                Thread.currentThread().interrupt();
            }
        };

        ExecutorService executor = Executors.newFixedThreadPool(4);

        // 2 ATMs (producers)
                executor.submit(atmProducer);
                executor.submit(atmProducer);


        // 2 bank workers (consumers)
                executor.submit(bankConsumer);
                executor.submit(bankConsumer);


        if (!executor.awaitTermination(50, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }

        System.out.println("Simulation finished");







    }
}
