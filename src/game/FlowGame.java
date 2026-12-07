package game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import elements.*;
import levels.BaseLevel;
import structures.LinkedStack;
import structures.SyncQueue;
import threads.LogicThread;
import threads.TimerThread;

import java.util.ArrayList;
import java.util.List;

public class FlowGame extends AbstractPuzzleGame implements TimerThread.Listener {

    public final BaseLevel level;
    public final Board board;
    private final FlowListener listener;
    private final Texture[] faces;

    private final SyncQueue<GameEvent> events = new SyncQueue<>();
    private final LinkedStack<int[][]> undo = new LinkedStack<>(60);
    private LogicThread logic;
    private TimerThread timer;

    private int[][] solution;

    private int activePair = -1;
    private int[][] strokeSnapshot;
    private boolean strokeChanged;
    private boolean blocked;
    private int moves, fails, hintsUsed, score;
    private int lastMovedPair = -1;
    private int[] highlight;
    private long highlightUntil;
    private volatile int remaining;

    public FlowGame(BaseLevel level, Texture[] faces, FlowListener listener) {
        this.level = level;
        this.board = new Board(level);
        this.faces = faces;
        this.listener = listener;
    }

    @Override
    public void start() {
        solution = buildSolution();
        logic = new LogicThread(events, this::handle);
        timer = new TimerThread(level.timeLimit(), this);
        remaining = level.timeLimit();
        state = State.PLAYING;
        logic.start();
        timer.start();
    }

    private int[][] buildSolution() {
        int n = level.size();
        int[][][] d = level.designedSolution();
        if (d != null) {
            int[][] s = new int[d.length][];
            for (int k = 0; k < d.length; k++) {
                s[k] = new int[d[k].length];
                for (int i = 0; i < d[k].length; i++) s[k][i] = d[k][i][0] * n + d[k][i][1];
            }
            return s;
        }
        int[][] s = new FlowSolver(level, level.requireFullBoard()).solve();
        if (s == null) s = new FlowSolver(level, false).solve();
        return s;
    }

    @Override
    public synchronized void update(float delta) {
        if (highlight != null && System.currentTimeMillis() >= highlightUntil) highlight = null;
    }

    @Override
    public synchronized boolean checkVictory() {
        return board.allConnected() && (!level.requireFullBoard() || board.isFull());
    }

    @Override
    public void setPaused(boolean paused) {
        if (timer != null) timer.setPaused(paused);
    }

    @Override
    public void stop() {
        if (logic != null) logic.shutdown();
        if (timer != null) timer.shutdown();
    }

    public void post(GameEvent e) { if (!isOver()) events.put(e); }

    private void handle(GameEvent e) {
        if (isOver() && e.type != GameEvent.Type.RESTART) return;
        switch (e.type) {
            case DOWN: onDown(e.cell); break;
            case DRAG: onDrag(e.cell); break;
            case UP: onUp(); break;
            case UNDO: onUndo(); break;
            case RESTART: onRestart(); break;
            case HINT: onHint(); break;
            case TIME_UP: onTimeUpEvent(); break;
            default: break;
        }
    }

    private synchronized void onDown(int cell) {
        if (blocked) return;
        strokeSnapshot = board.snapshot();
        strokeChanged = false;
        activePair = board.begin(cell);
        if (activePair >= 0) strokeChanged = true;
    }

    private void onDrag(int cell) {
        Board.Step step;
        int pair;
        synchronized (this) {
            if (blocked || activePair < 0) return;
            pair = activePair;
            step = board.extend(pair, cell);
            if (step != Board.Step.IGNORED) strokeChanged = true;
            if (step == Board.Step.MISTAKE) {
                fails++;
                activePair = -1;
                blocked = true;
            }
        }
        if (step == Board.Step.MISTAKE) {
            boolean failed = level.allowedFails() >= 0 && fails > level.allowedFails();
            if (failed) state = State.LOST_FAILS;
            timer.setPaused(true);
            listener.onMistake(fails, failed);
        } else if (step == Board.Step.CONNECTED) {
            listener.onPairConnected(pair);
        } else if (step == Board.Step.CUT) {
            listener.onCut();
        }
    }

    private void onUp() {
        synchronized (this) {
            if (strokeChanged && strokeSnapshot != null) {
                undo.push(strokeSnapshot);
                if (activePair != lastMovedPair || activePair < 0) moves++;
                lastMovedPair = activePair;
            }
            activePair = -1;
            strokeSnapshot = null;
            strokeChanged = false;
        }
        evaluate();
    }

    private void evaluate() {
        if (isOver()) return;
        if (checkVictory()) {
            win();
        } else if (board.allConnected() && level.requireFullBoard()) {
            listener.onNeedFill();
        }
    }

    private void win() {
        synchronized (this) {
            if (isOver()) return;
            state = State.WON;
            score = computeScore();
        }
        timer.setPaused(true);
        listener.onVictory(score);
    }

    private void onUndo() {
        boolean ok;
        synchronized (this) {
            int[][] s = undo.pop();
            ok = s != null;
            if (ok) { board.restore(s); moves++; }
        }
        listener.onUndo(ok);
    }

    private synchronized void onRestart() {
        board.clear();
        undo.clear();
        activePair = -1;
        highlight = null;
    }

    private void onHint() {
        int limit = level.hints();
        int pick = -1;
        synchronized (this) {
            if (blocked) return;
            if (limit == 0) { listener.onHintUnavailable(true); return; }
            if (limit > 0 && hintsUsed >= limit) { listener.onHintUnavailable(false); return; }
            if (solution == null) { listener.onHintUnavailable(false); return; }
            for (int k = 0; k < solution.length && pick < 0; k++) if (!board.isConnected(k)) pick = k;
            for (int k = 0; k < solution.length && pick < 0; k++) if (!board.matches(k, solution[k])) pick = k;
            if (pick < 0) return;
            hintsUsed++;
            if (level.hintStyle() == BaseLevel.HintStyle.GIVE) {
                undo.push(board.snapshot());
                board.force(pick, solution[pick]);
            } else {
                highlight = solution[pick];
                highlightUntil = System.currentTimeMillis() + 5000;
            }
        }
        listener.onHint(pick, level.hintStyle() == BaseLevel.HintStyle.HIGHLIGHT, solution[pick]);
        if (level.hintStyle() == BaseLevel.HintStyle.GIVE) {
            listener.onPairConnected(pick);
            evaluate();
        }
    }

    private void onTimeUpEvent() {
        if (isOver()) return;
        state = State.LOST_TIME;
        listener.onTimeUp();
    }

    public void resumeAfterJumpscare() {
        synchronized (this) { blocked = false; }
        if (!isOver()) timer.setPaused(false);
    }

    public void debugSolve(int upTo) {
        synchronized (this) {
            for (int k = 0; k < Math.min(upTo, solution.length); k++) board.force(k, solution[k]);
        }
        if (upTo >= solution.length) evaluate();
    }

    @Override
    public void onTick(int remainingSeconds) { remaining = remainingSeconds; }

    @Override
    public void onTimeUp() { events.put(GameEvent.of(GameEvent.Type.TIME_UP)); }

    private int computeScore() {
        int elapsed = timer.elapsedSeconds();
        int timeBonus = level.timeLimit() > 0 ? timer.remainingSeconds() * 5 : Math.max(0, 240 - elapsed) * 2;
        int fill = board.isFull() ? 150 : 0;
        int extraMoves = Math.max(0, moves - level.pairs().size());
        int s = 300 + 200 * level.night() + timeBonus + fill - fails * 75 - hintsUsed * 100 - extraMoves * 8;
        return Math.max(50, s);
    }

    public synchronized int liveScore() {
        if (state == State.WON) return score;
        if (timer == null) return 0;
        return computeScore();
    }

    public synchronized int stars() {
        if (fails == 0 && hintsUsed == 0) return 3;
        if (fails <= 1) return 2;
        return 1;
    }

    public synchronized int moves() { return moves; }
    public synchronized int fails() { return fails; }
    public synchronized int hintsUsed() { return hintsUsed; }
    public synchronized int score() { return score; }
    public int remaining() { return remaining; }
    public float remainingExact() { return timer == null ? 0 : timer.remainingExact(); }
    public int elapsed() { return timer == null ? 0 : timer.elapsedSeconds(); }

    public synchronized int livesLeft() {
        if (level.allowedFails() < 0) return -1;
        return Math.max(0, level.allowedFails() - fails);
    }

    public synchronized int hintsLeft() {
        if (level.hints() < 0) return -1;
        return Math.max(0, level.hints() - hintsUsed);
    }

    public synchronized int activePair() { return activePair; }

    @Override
    public void draw(RenderContext ctx) {
        int n = level.size();
        float c = ctx.cell;
        ctx.useShapes();
        if (ctx.drawGrid) {
            ctx.shapes.setColor(0.045f, 0.035f, 0.07f, 0.97f);
            ctx.shapes.rect(ctx.gridX, ctx.gridY, c * n, c * n);
            ctx.shapes.setColor(0.55f, 0.27f, 0.68f, 0.85f);
            for (int i = 0; i <= n; i++) {
                ctx.shapes.rect(ctx.gridX + i * c - 1, ctx.gridY, 2, c * n);
                ctx.shapes.rect(ctx.gridX, ctx.gridY + i * c - 1, c * n, 2);
            }
        }

        List<GameElement> elements = buildElements();
        elements.sort((a, b) -> Integer.compare(a.layer(), b.layer()));
        for (GameElement e : elements) e.draw(ctx);
        ctx.flush();
    }

    private List<GameElement> buildElements() {
        List<GameElement> list = new ArrayList<>();
        int n = level.size();
        int active = activePair();
        for (int k = 0; k < board.pairCount(); k++) {
            Color col = level.pairs().get(k).color;
            List<Integer> p = board.path(k);
            for (int cell : p) list.add(new CellTint(cell / n, cell % n, col));
            for (int i = 0; i + 1 < p.size(); i++) {
                int a = p.get(i), b = p.get(i + 1);
                list.add(new PipeSegment(a / n, a % n, b / n, b % n, col, true));
                list.add(new PipeSegment(a / n, a % n, b / n, b % n, col, false));
            }
            boolean connected = board.complete(k);
            for (int end : board.ends(k)) {
                list.add(new AnimatronicNode(end / n, end % n, faces[k], col, connected, k == active));
            }
        }
        for (int[] w : level.walls()) list.add(new WallSegment(w[0], w[1], w[2], w[3]));
        int[] hl;
        long until;
        synchronized (this) { hl = highlight; until = highlightUntil; }
        if (hl != null && System.currentTimeMillis() < until) {
            float alpha = 0.6f + 0.4f * (float) Math.abs(Math.sin(System.currentTimeMillis() / 180.0));
            java.util.Set<Integer> set = new java.util.HashSet<>();
            for (int x : hl) set.add(x);
            for (int x : hl) {
                int r = x / n, cc = x % n;
                list.add(new HintMarker(r, cc,
                        r == 0 || !set.contains(x - n), r == n - 1 || !set.contains(x + n),
                        cc == 0 || !set.contains(x - 1), cc == n - 1 || !set.contains(x + 1), alpha));
            }
        }
        Color chain = new Color(0x2B2235ff);
        for (int[] l : level.links()) {
            list.add(new PipeSegment(l[0], l[1], l[2], l[3], Color.WHITE, true));
            list.add(new PipeSegment(l[0], l[1], l[2], l[3], chain, false));
        }
        return list;
    }
}
