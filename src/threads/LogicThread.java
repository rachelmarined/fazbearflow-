package threads;

import game.GameEvent;
import structures.SyncQueue;

import java.util.function.Consumer;

public class LogicThread extends Thread {

    private final SyncQueue<GameEvent> queue;
    private final Consumer<GameEvent> handler;
    private volatile boolean running = true;

    public LogicThread(SyncQueue<GameEvent> queue, Consumer<GameEvent> handler) {
        super("LogicThread");
        setDaemon(true);
        this.queue = queue;
        this.handler = handler;
    }

    @Override
    public void run() {
        while (running) {
            try {
                GameEvent e = queue.take();
                if (e == null || e.type == GameEvent.Type.STOP) break;
                handler.accept(e);
            } catch (InterruptedException ex) {
                break;
            } catch (RuntimeException ex) {
                ex.printStackTrace();
            }
        }
    }

    public void shutdown() {
        running = false;
        queue.put(GameEvent.of(GameEvent.Type.STOP));
        queue.close();
        interrupt();
    }
}
