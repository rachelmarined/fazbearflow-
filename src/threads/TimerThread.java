package threads;

public class TimerThread extends Thread {

    public interface Listener {
        void onTick(int remainingSeconds);
        void onTimeUp();
    }

    private final int limitMillis;
    private final Listener listener;
    private long elapsedMillis;
    private boolean paused;
    private volatile boolean running = true;
    private boolean fired;

    public TimerThread(int limitSeconds, Listener listener) {
        super("TimerThread");
        setDaemon(true);
        this.limitMillis = limitSeconds * 1000;
        this.listener = listener;
    }

    @Override
    public void run() {
        long last = System.currentTimeMillis();
        int lastSecond = -1;
        while (running) {
            synchronized (this) {
                while (paused && running) {
                    try { wait(); } catch (InterruptedException e) { return; }
                    last = System.currentTimeMillis();
                }
            }
            if (!running) break;
            try { Thread.sleep(50); } catch (InterruptedException e) { break; }
            long now = System.currentTimeMillis();
            int remaining;
            boolean timeUp = false;
            synchronized (this) {
                if (paused) continue;
                elapsedMillis += now - last;
                last = now;
                remaining = limitMillis > 0 ? (int) Math.ceil(Math.max(0, limitMillis - elapsedMillis) / 1000.0) : 0;
                if (limitMillis > 0 && elapsedMillis >= limitMillis && !fired) { fired = true; timeUp = true; }
            }
            if (remaining != lastSecond) { lastSecond = remaining; listener.onTick(remaining); }
            if (timeUp) listener.onTimeUp();
        }
    }

    public synchronized void setPaused(boolean p) {
        paused = p;
        notifyAll();
    }

    public synchronized boolean isPaused() { return paused; }

    public synchronized int elapsedSeconds() { return (int) (elapsedMillis / 1000); }

    public synchronized int remainingSeconds() {
        return limitMillis > 0 ? (int) Math.ceil(Math.max(0, limitMillis - elapsedMillis) / 1000.0) : 0;
    }

    public synchronized float remainingExact() {
        return limitMillis > 0 ? Math.max(0, limitMillis - elapsedMillis) / 1000f : 0;
    }

    public void shutdown() {
        running = false;
        synchronized (this) { notifyAll(); }
        interrupt();
    }
}
