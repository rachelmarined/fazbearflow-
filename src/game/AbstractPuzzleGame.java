package game;

public abstract class AbstractPuzzleGame {

    public enum State { READY, PLAYING, WON, LOST_TIME, LOST_FAILS }

    protected volatile State state = State.READY;

    public abstract void start();

    public abstract void update(float delta);

    public abstract void draw(RenderContext ctx);

    public abstract boolean checkVictory();

    public abstract void setPaused(boolean paused);

    public abstract void stop();

    public State state() { return state; }

    public boolean isOver() { return state == State.WON || state == State.LOST_TIME || state == State.LOST_FAILS; }
}
