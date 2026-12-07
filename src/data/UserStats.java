package data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class UserStats implements Serializable {
    private static final long serialVersionUID = 1L;

    public int gamesPlayed;
    public int levelsPlayed;
    public int levelsCompleted;
    public long totalSeconds;
    public long completedSeconds;
    public int levelsWon;
    public final List<HistoryEntry> history = new ArrayList<>();

    public double averageLevelSeconds() {
        int n = levelsWon > 0 ? levelsWon : levelsCompleted;
        return n == 0 ? 0 : (double) completedSeconds / n;
    }
}
