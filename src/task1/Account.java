package task1;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class Account {
    private static final AtomicInteger idGenerator = new AtomicInteger(0);
    private final int id;
    private int balance;
    private final ReentrantLock lock = new ReentrantLock();

    public Account(int initialBalance) {
        this.id = idGenerator.incrementAndGet();
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public int getBalance() {
        return balance;
    }

    public void withdraw(int amount) {
        this.balance -= amount;
    }

    public void deposit(int amount) {
        this.balance += amount;
    }

    public ReentrantLock getLock() {
        return lock;
    }

    @Override
    public String toString() {
        return "Acc" + id;
    }
}