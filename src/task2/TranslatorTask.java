package task2;

import java.util.Random;

public class TranslatorTask implements Runnable {
    private final RingBuffer sourceBuffer;
    private final RingBuffer destinationBuffer;
    private final int threadNumber;
    private final Random random = new Random();

    public TranslatorTask(RingBuffer source, RingBuffer dest, int threadNumber) {
        this.sourceBuffer = source;
        this.destinationBuffer = dest;
        this.threadNumber = threadNumber;
    }

    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                String receivedMsg = sourceBuffer.take(threadNumber);
                String translatedMsg = String.format("Потік №%d переклав повідомлення: %s",
                        threadNumber, receivedMsg);
                destinationBuffer.put(translatedMsg, threadNumber);
                Thread.sleep(random.nextInt(50));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}