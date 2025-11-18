package task1;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;

public class Bank {
    private final AtomicLong totalPureTransactionTime = new AtomicLong(0);
    private final AtomicInteger successfulTransactions = new AtomicInteger(0);
    private final Queue<String> transactionLogs = new ConcurrentLinkedQueue<>();

    public void transfer(Account from, Account to, int amount) {
        if (from.getId() == to.getId()) return;

        ReentrantLock lock1 = from.getId() < to.getId() ? from.getLock() : to.getLock();
        ReentrantLock lock2 = from.getId() < to.getId() ? to.getLock() : from.getLock();

        boolean success = false;
        int fromBalOld = 0, toBalOld = 0;
        int fromBalNew = 0, toBalNew = 0;

        long start = System.nanoTime();

        lock1.lock();
        try {
            lock2.lock();
            try {
                if (from.getBalance() >= amount) {
                    fromBalOld = from.getBalance();
                    toBalOld = to.getBalance();
                    from.withdraw(amount);
                    to.deposit(amount);
                    success = true;
                    fromBalNew = from.getBalance();
                    toBalNew = to.getBalance();
                }
            } finally {
                lock2.unlock();
            }
        } finally {
            lock1.unlock();
        }

        long end = System.nanoTime();

        if (success) {
            totalPureTransactionTime.addAndGet(end - start);
            successfulTransactions.incrementAndGet();
            String log = String.format("TID-%d: %s (%d) -> %s (%d). Сума: %d. Стало: %s=%d, %s=%d",
                    Thread.currentThread().threadId(),
                    from, fromBalOld, to, toBalOld,
                    amount,
                    from, fromBalNew, to, toBalNew
            );
            transactionLogs.add(log);
        }
    }

    public long getTotalBalance(List<Account> accounts) {
        long total = 0;
        for (Account account : accounts) total += account.getBalance();
        return total;
    }

    public long getTotalPureTransactionTime() { return totalPureTransactionTime.get(); }
    public int getSuccessfulTransactionsCount() { return successfulTransactions.get(); }

    public void saveLogsToFile(String filename) {
        System.out.println("Запис у " + filename + "...");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (String log : transactionLogs) {
                writer.write(log);
                writer.newLine();
            }
            System.out.println("Запис завершено.");
        } catch (IOException e) {
            System.err.println("Помилка: " + e.getMessage());
        }
    }
}