package threads;

import data.Session;

public class AutoSaveThread extends Thread {

    private final Session session;
    private final long periodMillis;
    private boolean dirty;
    private boolean requested;
    private volatile boolean running = true;

    public AutoSaveThread(Session session, long periodMillis) {
        super("AutoSaveThread");
        setDaemon(true);
        this.session = session;
        this.periodMillis = periodMillis;
    }

    public synchronized void markDirty() { dirty = true; }

    public synchronized void saveNow() { dirty = true; requested = true; notifyAll(); }

    @Override
    public void run() {
        while (running) {
            boolean doSave;
            synchronized (this) {
                try { if (!requested) wait(periodMillis); } catch (InterruptedException e) { break; }
                doSave = dirty;
                dirty = false;
                requested = false;
            }
            if (doSave) session.saveAll();
        }
        session.saveAll();
    }

    public void shutdown() {
        running = false;
        synchronized (this) { notifyAll(); }
        try { join(1500); } catch (InterruptedException ignored) { }
    }
}
