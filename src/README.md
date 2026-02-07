# Concurrent Banking System (Java)

This project is a **pure Java concurrent banking system** built to deeply understand and demonstrate **multithreading, concurrency control, and correctness under load**.

It is intentionally **not a web application**.  
The focus is on **core Java concurrency primitives**, correct synchronization, and production-style design patterns.

---

## Project Goals

- Learn and apply Java concurrency correctly
- Understand race conditions, deadlocks, and blocking
- Design thread-safe business logic
- Coordinate work using executors and queues
- Validate correctness using runtime invariants
- Stress-test the system under contention

---

## High-Level Architecture

The system is composed of the following layers:

ATM (Producer Threads)->
BlockingQueue<TransactionTask> ->
Bank Workers (Consumer Threads)->
AccountService->
Account (Domain Object with Locks)


In parallel, background jobs (interest calculation, audits, invariant checks) run using a scheduled executor.

---

## Core Concepts Demonstrated

### 1. Thread-Safe Domain Model

- Each `Account` owns its own lock
- Balance mutations are protected
- Reads are visibility-safe
- Business rules are enforced at the domain level

Guarantees:
- No negative balances
- No partial updates
- No lost or duplicated money

---

### 2. Deadlock-Free Transfers

Money transfers involve two accounts, which is a classic deadlock scenario.

This project prevents deadlocks by:
- Enforcing **global lock ordering** based on account ID
- Acquiring locks in a consistent order for all threads

This guarantees:
- Deadlock freedom
- Correct atomic transfers
- High concurrency without starvation

---

### 3. ExecutorService for Concurrency

Raw threads are not used.

Instead:
- `ExecutorService` manages worker threads
- Thread reuse prevents resource exhaustion
- Task submission is decoupled from execution

This mirrors how real Java backend systems handle concurrency.

---

### 4. Producer–Consumer with BlockingQueue

ATM machines and bank workers are decoupled using a bounded `BlockingQueue`.

- ATMs produce transaction requests
- Workers consume and execute them
- Queue capacity enforces **backpressure**

This ensures:
- System stability under load
- No unbounded memory usage
- Natural flow control

---

### 5. Backpressure and Blocking Behavior

When the queue is full:
- Producers block on `put()`
- The system slows down safely
- No data is dropped
- No busy waiting occurs

This is intentional and correct behavior for overloaded systems.

---

### 6. Atomic vs Lock-Based Synchronization

The project clearly separates concerns:

- **Locks** are used for business invariants and multi-step logic (transfers)
- **Atomic variables** are used for metrics and counters

Example:
- `AtomicLong` tracks completed transfers
- No locking overhead for statistics
- High scalability under contention

---

### 7. Scheduled Background Jobs

Background tasks are handled using `ScheduledExecutorService`:

- Periodic interest calculation
- Periodic audit logging
- Continuous invariant checking

This demonstrates:
- Safe background processing
- Fixed-rate vs fixed-delay scheduling
- Clean lifecycle management

---

### 8. Runtime Invariants (Correctness Proof)

Instead of relying only on tests, the system continuously checks invariants **while running under load**.

Key invariants:
- Total money is always conserved
- No account balance becomes negative
- Transfer counts match actual operations

If any invariant fails:
- The system fails fast
- Errors are immediately visible

This is how real financial systems detect silent concurrency bugs.

---

### 9. Stress Testing Under Load

The system is intentionally stressed using:
- Multiple producers and consumers
- Small queue sizes
- High transfer counts
- Continuous invariant checks

This validates:
- Correctness under contention
- Absence of deadlocks
- Stability under backpressure
- Clean shutdown behavior

---

## What This Project Proves

- Concurrency correctness is about **design**, not just syntax
- Locks and atomics serve different purposes
- Blocking is not a bug; uncontrolled blocking is
- Invariants are the strongest form of validation
- Stress testing is essential for concurrent systems

---

## What This Project Is NOT

- Not a web application
- Not Spring-based
- Not database-backed
- Not framework-driven

Everything is built using **core Java** to fully understand what happens under the hood.

---

## How to Run

- Java 17+ recommended
- Run `Main.java`
- Observe logs for:
    - Transfer processing
    - Backpressure behavior
    - Audit output
    - Invariant validation
- Modify queue size, worker count, or delays to explore different behaviors

---

## Skills Demonstrated

- Java multithreading
- Locking and synchronization
- Deadlock prevention
- ExecutorService and scheduling
- Producer–Consumer pattern
- Atomic operations
- Stress testing
- Runtime invariant validation
- Clean shutdown and lifecycle management

---

## Final Note

This project was built as a **learning-first system**, with correctness and understanding prioritized over frameworks or UI.

Every concurrency decision is intentional, observable, and verifiable.
