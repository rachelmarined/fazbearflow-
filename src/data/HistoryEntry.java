package data;

import java.io.Serializable;

public class HistoryEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    public long date;
    public int slot;
    public int night;
    public boolean won;
    public String result;
    public int score;
    public int seconds;
    public int fails;
    public int moves;

    public HistoryEntry() { }

    public HistoryEntry(int slot, int night, boolean won, String result, int score, int seconds, int fails, int moves) {
        this.date = System.currentTimeMillis();
        this.slot = slot;
        this.night = night;
        this.won = won;
        this.result = result;
        this.score = score;
        this.seconds = seconds;
        this.fails = fails;
        this.moves = moves;
    }
}
