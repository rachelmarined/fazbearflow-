package data;

import java.io.Serializable;

public class SaveSlot implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int LEVELS = 5;

    public int index;
    public long createdAt;
    public long lastPlayed;
    public int unlockedLevel = 1;
    public int revealedLevel = 1;
    public final boolean[] completed = new boolean[LEVELS];
    public final int[] bestScores = new int[LEVELS];
    public final int[] stars = new int[LEVELS];
    public int lives = 3;
    public long secondsPlayed;
    public boolean gameCompleted;

    public SaveSlot() { }

    public SaveSlot(int index) {
        this.index = index;
        this.createdAt = System.currentTimeMillis();
        this.lastPlayed = createdAt;
    }

    public int totalScore() {
        int s = 0;
        for (int v : bestScores) s += v;
        return s;
    }

    public int levelReached() { return Math.min(unlockedLevel, LEVELS); }
}
