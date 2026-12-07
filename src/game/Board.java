package game;

import levels.BaseLevel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Board {

    public enum Step { IGNORED, MOVED, CONNECTED, MISTAKE, CUT }

    public final int n;
    private final int pairs;
    private final int[] endpoint;
    private final int[][] ends;
    private final List<List<Integer>> paths = new ArrayList<>();
    private final int[] owner;
    private int lastCut = -1;

    private final BaseLevel level;

    public Board(BaseLevel level) {
        this.level = level;
        n = level.size();
        pairs = level.pairs().size();
        endpoint = new int[n * n];
        owner = new int[n * n];
        Arrays.fill(endpoint, -1);
        ends = new int[pairs][2];
        for (int k = 0; k < pairs; k++) {
            BaseLevel.Pair p = level.pairs().get(k);
            ends[k][0] = p.r1 * n + p.c1;
            ends[k][1] = p.r2 * n + p.c2;
            endpoint[ends[k][0]] = k;
            endpoint[ends[k][1]] = k;
            paths.add(new ArrayList<>());
        }
        rebuildOwners();
    }

    public int pairCount() { return pairs; }

    public synchronized int endpointAt(int cell) { return endpoint[cell]; }

    public synchronized int ownerAt(int cell) { return owner[cell]; }

    public int[] ends(int k) { return ends[k]; }

    public synchronized List<Integer> path(int k) { return new ArrayList<>(paths.get(k)); }

    public synchronized int lastCutPair() { int c = lastCut; lastCut = -1; return c; }

    public synchronized int[][] snapshot() {
        int[][] s = new int[pairs][];
        for (int k = 0; k < pairs; k++) s[k] = paths.get(k).stream().mapToInt(Integer::intValue).toArray();
        return s;
    }

    public synchronized void restore(int[][] s) {
        for (int k = 0; k < pairs; k++) {
            List<Integer> p = paths.get(k);
            p.clear();
            for (int c : s[k]) p.add(c);
        }
        rebuildOwners();
    }

    public synchronized void clear() {
        for (List<Integer> p : paths) p.clear();
        rebuildOwners();
    }

    private void rebuildOwners() {
        Arrays.fill(owner, -1);
        for (int k = 0; k < pairs; k++) owner[ends[k][0]] = owner[ends[k][1]] = k;
        for (int k = 0; k < pairs; k++) for (int c : paths.get(k)) owner[c] = k;
    }

    public synchronized int begin(int cell) {
        int e = endpoint[cell];
        if (e >= 0) {
            List<Integer> p = paths.get(e);
            if (complete(e) && p.get(p.size() - 1) == cell) {
                java.util.Collections.reverse(p);
            }
            p.clear();
            p.add(cell);
            rebuildOwners();
            return e;
        }
        int o = owner[cell];
        if (o >= 0) {
            List<Integer> p = paths.get(o);
            int idx = p.indexOf(cell);
            if (idx >= 0) {
                while (p.size() > idx + 1) p.remove(p.size() - 1);
                rebuildOwners();
                return o;
            }
        }
        return -1;
    }

    public synchronized Step extend(int k, int cell) {
        List<Integer> p = paths.get(k);
        if (p.isEmpty()) return Step.IGNORED;
        int head = p.get(p.size() - 1);
        if (cell == head) return Step.IGNORED;
        if (!adjacent(head, cell)) return Step.IGNORED;

        int idx = p.indexOf(cell);
        if (idx >= 0) {
            while (p.size() > idx + 1) p.remove(p.size() - 1);
            rebuildOwners();
            return Step.MOVED;
        }
        if (complete(k)) return Step.IGNORED;

        int e = endpoint[cell];
        if (e == k) {
            p.add(cell);
            rebuildOwners();
            return Step.CONNECTED;
        }
        if (e >= 0) return Step.MISTAKE;

        int o = owner[cell];
        if (o >= 0 && o != k) {
            List<Integer> other = paths.get(o);
            int at = other.indexOf(cell);
            while (other.size() > at) other.remove(other.size() - 1);
            p.add(cell);
            rebuildOwners();
            return Step.CUT;
        }
        p.add(cell);
        rebuildOwners();
        return Step.MOVED;
    }

    public synchronized void force(int k, int[] cells) {
        for (int j = 0; j < pairs; j++) {
            if (j == k) continue;
            List<Integer> other = paths.get(j);
            for (int i = 0; i < other.size(); i++) {
                int c = other.get(i);
                boolean clash = false;
                for (int x : cells) if (x == c) { clash = true; break; }
                if (clash) { while (other.size() > i) other.remove(other.size() - 1); break; }
            }
        }
        List<Integer> p = paths.get(k);
        p.clear();
        for (int c : cells) p.add(c);
        rebuildOwners();
    }

    public boolean adjacent(int a, int b) {
        int ra = a / n, ca = a % n, rb = b / n, cb = b % n;
        return Math.abs(ra - rb) + Math.abs(ca - cb) == 1 && !level.blocked(a, b);
    }

    public synchronized boolean complete(int k) {
        List<Integer> p = paths.get(k);
        if (p.size() < 2) return false;
        int a = p.get(0), b = p.get(p.size() - 1);
        return (a == ends[k][0] && b == ends[k][1]) || (a == ends[k][1] && b == ends[k][0]);
    }

    public synchronized boolean isConnected(int k) {
        boolean[] visited = new boolean[n * n];
        return dfs(ends[k][0], ends[k][1], k, visited);
    }

    private boolean dfs(int cell, int target, int k, boolean[] visited) {
        if (cell == target) return true;
        visited[cell] = true;
        int r = cell / n, c = cell % n;
        int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        for (int[] dd : d) {
            int rr = r + dd[0], cc = c + dd[1];
            if (rr < 0 || cc < 0 || rr >= n || cc >= n) continue;
            int nb = rr * n + cc;
            if (visited[nb] || owner[nb] != k) continue;
            if (!linked(k, cell, nb)) continue;
            if (dfs(nb, target, k, visited)) return true;
        }
        return false;
    }

    private boolean linked(int k, int a, int b) {
        List<Integer> p = paths.get(k);
        int i = p.indexOf(a), j = p.indexOf(b);
        return i >= 0 && j >= 0 && Math.abs(i - j) == 1;
    }

    public synchronized boolean allConnected() {
        for (int k = 0; k < pairs; k++) if (!isConnected(k)) return false;
        return true;
    }

    public synchronized int connectedCount() {
        int c = 0;
        for (int k = 0; k < pairs; k++) if (isConnected(k)) c++;
        return c;
    }

    public synchronized int filledCells() {
        int f = 0;
        for (int o : owner) if (o >= 0) f++;
        return f;
    }

    public synchronized int filledPercent() { return Math.round(100f * filledCells() / (n * n)); }

    public synchronized boolean isFull() { return filledCells() == n * n; }

    public synchronized boolean matches(int k, int[] solution) {
        List<Integer> p = paths.get(k);
        if (p.size() != solution.length) return false;
        boolean fwd = true, rev = true;
        for (int i = 0; i < solution.length; i++) {
            if (p.get(i) != solution[i]) fwd = false;
            if (p.get(p.size() - 1 - i) != solution[i]) rev = false;
        }
        return fwd || rev;
    }
}
