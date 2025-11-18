package task1;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Bank bank = new Bank();
        List<Account> accounts = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < 100; i++) {
            accounts.add(new Account(1000 + random.nextInt(9000)));
        }

        long totalBefore = bank.getTotalBalance(accounts);
        System.out.println("================================");
        System.out.println("Баланс банку ДО: " + totalBefore);

        int numberOfThreads = 5000;
        ExecutorService service = Executors.newCachedThreadPool();
        CountDownLatch latch = new CountDownLatch(numberOfThreads);

        System.out.println("Запуск " + numberOfThreads + " потоків...");
        for (int i = 0; i < numberOfThreads; i++) {
            service.execute(() -> {
                try {
                    int fromIdx = random.nextInt(accounts.size());
                    int toIdx = random.nextInt(accounts.size());
                    while (fromIdx == toIdx) toIdx = random.nextInt(accounts.size());
                    bank.transfer(accounts.get(fromIdx), accounts.get(toIdx), random.nextInt(500));
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        service.shutdown();

        long totalAfter = bank.getTotalBalance(accounts);
        System.out.println("Баланс банку ПІСЛЯ: " + totalAfter);

        if (totalBefore == totalAfter) {
            System.out.println("Статус: Баланс банку не змінився");
        } else {
            System.err.println("Статус: Баланс банку змінився");
        }
        System.out.println("================================");

        long totalPureTimeNs = bank.getTotalPureTransactionTime();
        int successCount = bank.getSuccessfulTransactionsCount();
        int failedCount = numberOfThreads - successCount;
        double avgTimeNs = (double) totalPureTimeNs / successCount;
        double avgTimeMs = avgTimeNs / 1_000_000.0;
        double totalTimeMs = totalPureTimeNs / 1_000_000.0;

        System.out.println("================================");
        System.out.println("Кількість успішних транзакцій: " + successCount);
        System.out.println("Кількість відмінених транзакцій (недостатньо коштів): " + failedCount);
        System.out.printf("Сумарний час виконання транзакцій: %.3f ms%n", totalTimeMs);
        System.out.printf("Середній час однієї транзакції: %.0f ns (%.5f ms)%n", avgTimeNs, avgTimeMs);
        System.out.println("================================");

        bank.saveLogsToFile("transactions_log.txt");
    }
}