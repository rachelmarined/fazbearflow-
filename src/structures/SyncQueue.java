package structures;

public class SyncQueue<T> {

    private final LinkedQueue<T> queue = new LinkedQueue<>();
    private boolean closed;

    public synchronized void put(T value) {
        if (closed) return;
        queue.enqueue(value);
        notifyAll();
    }

    public synchronized T take() throws InterruptedException {
        while (queue.isEmpty() && !closed) wait();
        return queue.dequeue();
    }

    public synchronized T poll(long millis) throws InterruptedException {
        if (queue.isEmpty() && !closed) wait(millis);
        return queue.dequeue();
    }

    public synchronized T pollNow() { return queue.dequeue(); }

    public synchronized boolean isEmpty() { return queue.isEmpty(); }

    public synchronized int size() { return queue.size(); }

    public synchronized void clear() { queue.clear(); }

    public synchronized void close() { closed = true; notifyAll(); }
}
