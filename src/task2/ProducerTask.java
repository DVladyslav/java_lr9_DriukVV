package task2;

import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class ProducerTask implements Runnable {
    private final RingBuffer buffer;
    private final int threadNumber;
    private final Random random = new Random();
    private static final AtomicInteger msgId = new AtomicInteger(1);

    public ProducerTask(RingBuffer buffer, int threadNumber) {
        this.buffer = buffer;
        this.threadNumber = threadNumber;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String rawData = String.valueOf(random.nextInt(1000));
                String message = String.format("Потік №%d згенерував повідомлення %d: \"%s\"",
                        threadNumber, msgId.getAndIncrement(), rawData);
                buffer.put(message, threadNumber);
                Thread.sleep(random.nextInt(50) + 30);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}