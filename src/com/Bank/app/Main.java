package com.Bank.app;

import com.Bank.model.Account;
import com.Bank.repository.AccountRepository;
import com.Bank.repository.InMemoryAccountRepository;
import com.Bank.service.AccountService;
import com.Bank.service.TransactionTask;
import com.Bank.util.AppConfig;
import com.Bank.util.TransferStatsWithAtomic;
import com.Bank.util.TransferStatsWithLock;

import java.util.concurrent.*;
/**
 * Entry point for the Concurrent Banking System.
 *
 * Demonstrates:
 * - Producer–Consumer (BlockingQueue)
 * - ExecutorService (workers)
 * - ScheduledExecutorService (interest + audit)
 * - Atomic counters
 */
public class Main {

    public static void main(String[] args) throws Exception {

        System.out.println("=== Concurrent Banking System ===");

        /* -------------------------------
           Setup core components
         -------------------------------- */

        AccountRepository repository = new InMemoryAccountRepository();
        AccountService accountService = new AccountService(repository);

        long acc1 = 1L;
        long acc2 = 2L;

        accountService.createAccount(acc1, 1000);
        accountService.createAccount(acc2, 1000);

        double initialTotal =
                accountService.getaBalance(acc1)
                        + accountService.getaBalance(acc2);



        // Metrics
        TransferStatsWithAtomic transferStats = new TransferStatsWithAtomic();

        /* -------------------------------
           Producer–Consumer queue
         -------------------------------- */

        BlockingQueue<TransactionTask> queue =
                new LinkedBlockingQueue<>(1); // small size to show backpressure

        /* -------------------------------
           Producer (ATM)
         -------------------------------- */

        Runnable atmProducer = () -> {
            try {
                for (int i = 0; i < 1000; i++) {
                    //System.out.println("ATM trying to produce transfer");
                    queue.put(TransactionTask.transfer(acc1, acc2, 10));
                    //System.out.println("ATM produced transfer");
                    Thread.sleep(100); // simulate user delay
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        /* -------------------------------
           Consumer (Bank worker)
         -------------------------------- */

        Runnable bankConsumer = () -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    TransactionTask task = queue.take();

                    switch (task.getType()) {
                        case TRANSFER -> {
                            accountService.transfer(
                                    task.getFromAccount(),
                                    task.getToAccount(),
                                    task.getAmount()
                            );
                            transferStats.increment();
                            //System.out.println("Proceed transfer");
                        }
                        case BALANCE_CHECK -> {
                            double bal = accountService.getaBalance(
                                    task.getFromAccount()
                            );
                            //System.out.println("Balance = " + bal);
                        }
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };

        Runnable invariantChecker = () -> {
            try {
                double b1 = accountService.getaBalance(acc1);
                double b2 = accountService.getaBalance(acc2);

                if (b1 < 0 || b2 < 0) {
                    throw new IllegalStateException(
                            "Invariant violated: negative balance");
                }

                if (Math.abs((b1 + b2) - initialTotal) > 0.0001) {
                    throw new IllegalStateException(
                            "Invariant violated: total money mismatch");
                }

                System.out.println("[Invariant OK] Total = " + (b1 + b2));

            } catch (Exception e) {
                System.err.println("[INVARIANT FAILURE] " + e.getMessage());
                e.printStackTrace();
                System.exit(1); // fail fast
            }
        };

        /* -------------------------------
           Executor for producers + consumers
         -------------------------------- */

        ExecutorService executor = Executors.newFixedThreadPool(4);

        // 2 ATM producers
        executor.submit(atmProducer);
        executor.submit(atmProducer);

        // 2 bank workers
        executor.submit(bankConsumer);
        executor.submit(bankConsumer);

        /* -------------------------------
           Scheduled background jobs
         -------------------------------- */

        ScheduledExecutorService scheduler =
                Executors.newScheduledThreadPool(2);

        // Interest calculation (fixed rate)
        Runnable interestJob = () -> {
            try {
                double b1 = accountService.getaBalance(acc1);
                double b2 = accountService.getaBalance(acc2);
                System.out.println("[InterestJob] Acc1 interest: " + (b1 * 0.01));
                System.out.println("[InterestJob] Acc2 interest: " + (b2 * 0.01));
            } catch (Exception e) {
                System.err.println("[InterestJob] Error: " + e.getMessage());
            }
        };

        // Audit job (fixed delay)
        Runnable auditJob = () ->
                System.out.println("[AuditJob] Total transfers: "
                        + transferStats.get());

        scheduler.scheduleAtFixedRate(
                interestJob, 2, 5, TimeUnit.SECONDS);

        scheduler.scheduleWithFixedDelay(
                auditJob, 3, 5, TimeUnit.SECONDS);

        scheduler.scheduleAtFixedRate(
                invariantChecker,
                1,      // initial delay
                1,      // check every second
                TimeUnit.SECONDS
        );

        /* -------------------------------
           Let system run
         -------------------------------- */

        Thread.sleep(20_000);

        System.out.println("Simulation finished");

        /* -------------------------------
           Graceful shutdown
         -------------------------------- */

        executor.shutdownNow();
        scheduler.shutdown();

        executor.awaitTermination(5, TimeUnit.SECONDS);
        scheduler.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("Final balance acc1 = "
                + accountService.getaBalance(acc1));
        System.out.println("Final balance acc2 = "
                + accountService.getaBalance(acc2));

        System.out.println("=== System shutdown complete ===");
    }
}
