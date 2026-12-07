package game;

public final class GameEvent {

    public enum Type { DOWN, DRAG, UP, UNDO, RESTART, HINT, TIME_UP, STOP }

    public final Type type;
    public final int cell;

    private GameEvent(Type type, int cell) { this.type = type; this.cell = cell; }

    public static GameEvent of(Type t) { return new GameEvent(t, -1); }

    public static GameEvent at(Type t, int cell) { return new GameEvent(t, cell); }
}
