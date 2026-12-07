package game;

import levels.BaseLevel;

import java.util.ArrayList;
import java.util.List;

public class FlowSolver {

    private final int n, pairs;
    private final int[] grid;
    private final int[] head, target;
    private final boolean[] done;
    private final List<List<Integer>> paths = new ArrayList<>();
    private final boolean requireFull;
    private long budget = 3_000_000;

    private final BaseLevel level;

    public FlowSolver(BaseLevel level, boolean requireFull) {
        this.level = level;
        n = level.size();
        pairs = level.pairs().size();
        this.requireFull = requireFull;
        grid = new int[n * n];
        java.util.Arrays.fill(grid, -1);
        head = new int[pairs];
        target = new int[pairs];
        done = new boolean[pairs];
        for (int k = 0; k < pairs; k++) {
            BaseLevel.Pair p = level.pairs().get(k);
            head[k] = p.r1 * n + p.c1;
            target[k] = p.r2 * n + p.c2;
            grid[head[k]] = k;
            grid[target[k]] = k;
            List<Integer> l = new ArrayList<>();
            l.add(head[k]);
            paths.add(l);
        }
    }

    public int[][] solve() {
        if (!solve(0)) return null;
        int[][] out = new int[pairs][];
        for (int k = 0; k < pairs; k++) out[k] = paths.get(k).stream().mapToInt(Integer::intValue).toArray();
        return out;
    }

    private boolean solve(int depth) {
        if (--budget < 0) return false;
        int best = -1;
        List<Integer> bestMoves = null;
        for (int k = 0; k < pairs; k++) {
            if (done[k]) continue;
            List<Integer> mv = moves(k);
            if (best < 0 || mv.size() < bestMoves.size()) { best = k; bestMoves = mv; }
        }
        if (best < 0) {
            if (!requireFull) return true;
            for (int v : grid) if (v < 0) return false;
            return true;
        }
        if (bestMoves.isEmpty()) return false;
        int k = best;
        for (int cell : bestMoves) {
            int prevHead = head[k];
            if (cell == target[k]) {
                done[k] = true;
                paths.get(k).add(cell);
                if (prune() && solve(depth + 1)) return true;
                done[k] = false;
                paths.get(k).remove(paths.get(k).size() - 1);
            } else {
                grid[cell] = k;
                head[k] = cell;
                paths.get(k).add(cell);
                if (prune() && solve(depth + 1)) return true;
                grid[cell] = -1;
                head[k] = prevHead;
                paths.get(k).remove(paths.get(k).size() - 1);
            }
        }
        return false;
    }

    private List<Integer> moves(int k) {
        List<Integer> mv = new ArrayList<>(4);
        for (int nb : neighbors(head[k])) if (grid[nb] < 0 || nb == target[k]) mv.add(nb);
        return mv;
    }

    private int[] neighbors(int cell) {
        int r = cell / n, c = cell % n;
        int[] tmp = new int[4];
        int cnt = 0;
        if (r > 0 && !level.blocked(cell, cell - n)) tmp[cnt++] = cell - n;
        if (r < n - 1 && !level.blocked(cell, cell + n)) tmp[cnt++] = cell + n;
        if (c > 0 && !level.blocked(cell, cell - 1)) tmp[cnt++] = cell - 1;
        if (c < n - 1 && !level.blocked(cell, cell + 1)) tmp[cnt++] = cell + 1;
        return java.util.Arrays.copyOf(tmp, cnt);
    }

    private boolean prune() {
        boolean[] active = new boolean[n * n];
        for (int k = 0; k < pairs; k++) if (!done[k]) { active[head[k]] = true; active[target[k]] = true; }
        if (requireFull) {
            for (int cell = 0; cell < n * n; cell++) {
                if (grid[cell] >= 0) continue;
                int free = 0;
                for (int nb : neighbors(cell)) if (grid[nb] < 0 || active[nb]) free++;
                if (free < 2) return false;
            }
        }
        int[] comp = new int[n * n];
        java.util.Arrays.fill(comp, -1);
        int ids = 0;
        for (int cell = 0; cell < n * n; cell++) {
            if (grid[cell] >= 0 || comp[cell] >= 0) continue;
            flood(cell, ids++, comp);
        }
        boolean[] used = new boolean[ids];
        for (int k = 0; k < pairs; k++) {
            if (done[k]) continue;
            if (neighborsContain(head[k], target[k])) continue;
            boolean ok = false;
            for (int a : neighbors(head[k])) {
                if (comp[a] < 0) continue;
                for (int b : neighbors(target[k])) {
                    if (comp[b] == comp[a]) { ok = true; used[comp[a]] = true; }
                }
            }
            if (!ok) return false;
        }
        if (requireFull) for (boolean u : used) if (!u) return false;
        return true;
    }

    private void flood(int cell, int id, int[] comp) {
        comp[cell] = id;
        for (int nb : neighbors(cell)) if (grid[nb] < 0 && comp[nb] < 0) flood(nb, id, comp);
    }

    private boolean neighborsContain(int a, int b) {
        for (int x : neighbors(a)) if (x == b) return true;
        return false;
    }
}
