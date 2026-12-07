package game;

public interface FlowListener {
    void onPairConnected(int pair);
    void onMistake(int fails, boolean shiftFailed);
    void onVictory(int score);
    void onTimeUp();
    void onHint(int pair, boolean highlightOnly, int[] cells);
    void onHintUnavailable(boolean noneThisNight);
    void onNeedFill();
    void onUndo(boolean ok);
    void onCut();
}
