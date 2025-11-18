package task2;

import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    private static final int NUM_PRODUCERS = 5;
    private static final int NUM_TRANSLATORS = 2;
    private static final int TOTAL_MESSAGES_TO_READ = 100;
    private static final int BUFFER_CAPACITY = 10;
    private static final AtomicInteger THREAD_ID_COUNTER = new AtomicInteger(1);
    public static void main(String[] args) throws InterruptedException {
        RingBuffer buffer1 = new RingBuffer(BUFFER_CAPACITY);
        RingBuffer buffer2 = new RingBuffer(BUFFER_CAPACITY);
        for (int i = 0; i < NUM_PRODUCERS; i++) {
            int id = THREAD_ID_COUNTER.getAndIncrement();
            Thread producer = new Thread(new ProducerTask(buffer1, id));
            producer.setName("PRODUCER-" + id);
            producer.setDaemon(true);
            producer.start();
        }
        for (int i = 0; i < NUM_TRANSLATORS; i++) {
            int id = THREAD_ID_COUNTER.getAndIncrement();
            Thread translator = new Thread(new TranslatorTask(buffer1, buffer2, id));
            translator.setName("TRANSLATOR-" + id);
            translator.setDaemon(true);
            translator.start();
        }
        int messagesRead = 0;
        while (messagesRead < TOTAL_MESSAGES_TO_READ) {
            String message = buffer2.take(0);
            System.out.printf("[%3d/%d] %s%n", messagesRead + 1, TOTAL_MESSAGES_TO_READ, message);
            messagesRead++;
        }
    }
}