package task2;

public class RingBuffer {
    private final String[] buffer;
    private final int capacity;
    private int head = 0;
    private int tail = 0;
    private int count = 0;

    public RingBuffer(int capacity) {
        this.capacity = capacity;
        this.buffer = new String[capacity];
    }

    public synchronized void put(String item, int threadId) throws InterruptedException {
        while (count == capacity) {
            System.out.println("Буфер повний. Потік №" + threadId + " чекає.");
            this.wait();
        }
        buffer[tail] = item;
        tail = (tail + 1) % capacity;
        count++;
        this.notifyAll();
    }

    public synchronized String take(int threadId) throws InterruptedException {
        while (count == 0) {
            System.out.println("Буфер порожній. Потік №" + threadId + " чекає.");
            this.wait();
        }
        String item = buffer[head];
        buffer[head] = null;
        head = (head + 1) % capacity;
        count--;
        this.notifyAll();
        return item;
    }
}