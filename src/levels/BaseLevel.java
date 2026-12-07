package levels;

import com.badlogic.gdx.graphics.Color;
import core.I18n;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseLevel {

    public static final class Pair {
        public final String name;
        public final int r1, c1, r2, c2;
        public final Color color;
        Pair(String name, int r1, int c1, int r2, int c2, int rgb) {
            this.name = name; this.r1 = r1; this.c1 = c1; this.r2 = r2; this.c2 = c2;
            this.color = new Color((rgb << 8) | 0xff);
        }
    }

    public enum PuppetMode { BUTTON, BOX }
    public enum HintStyle { GIVE, HIGHLIGHT }

    protected final List<Pair> pairs = new ArrayList<>();
    protected int[][][] designedSolution;
    protected int[][] walls = new int[0][];

    public float[] frame;
    public float[] boardGrid;
    public float[] boardPlace;
    public String boardImage() { return "boards/n" + night() + ".png"; }
    public float[] timerPos;
    public float[] pauseBtn, restartBtn, gearBtn;
    public float[] puppetArea;
    public float[] bubble;
    public float[] puppetSprite;
    public float[] retryBtn = {275, 880};
    public float[] buttonPatch;
    public float checkAngle;
    public float[] checkUser, checkScore, checkDate;

    public int[][] walls() { return walls; }

    public boolean blocked(int a, int b) {
        int n = size();
        int ra = a / n, ca = a % n, rb = b / n, cb = b % n;
        for (int[] w : walls) {
            if ((w[0] == ra && w[1] == ca && w[2] == rb && w[3] == cb)
                    || (w[0] == rb && w[1] == cb && w[2] == ra && w[3] == ca)) return true;
        }
        return false;
    }

    public abstract int night();
    public abstract int size();
    public abstract int timeLimit();
    public abstract int hints();
    public abstract int allowedFails();
    public abstract boolean requireFullBoard();
    public abstract PuppetMode puppetMode();
    public abstract HintStyle hintStyle();
    public abstract String[] jumpscares();

    public JumpVideo[] jumpVideos() { return new JumpVideo[0]; }

    public String music() { return "night" + night(); }
    public String background() { return "bg/night" + night() + ".png"; }
    public String winScreen() { return "results/n" + night() + "_win.png"; }
    public String timeUpScreen() { return "results/n" + night() + "_timeup.png"; }
    public String failScreen() { return "results/n" + night() + "_fail.png"; }
    public String mascot() { return "mascots/n" + night() + ".png"; }

    public List<Pair> pairs() { return pairs; }

    public int[][][] designedSolution() { return designedSolution; }

    protected void pair(String name, int r1, int c1, int r2, int c2, int rgb) {
        pairs.add(new Pair(name, r1, c1, r2, c2, rgb));
    }

    public List<String> rules() {
        List<String> r = new ArrayList<>();
        if (timeLimit() <= 0) r.add(I18n.t("rule.noTime"));
        else r.add(I18n.f("rule.time", formatMinutes(timeLimit())));
        if (hints() < 0) r.add(I18n.t("rule.hintsInf"));
        else if (hints() == 1) r.add(I18n.t("rule.hint1"));
        else r.add(I18n.f("rule.hints", hints()));
        if (allowedFails() < 0) r.add(I18n.t("rule.failsInf"));
        else if (allowedFails() == 0) r.add(I18n.t("rule.fails0"));
        else r.add(I18n.f("rule.fails", allowedFails()));
        return r;
    }

    public static String formatMinutes(int seconds) {
        int m = seconds / 60, s = seconds % 60;
        return s == 0 ? String.valueOf(m) : m + "." + (s < 10 ? "0" + s : s);
    }

    public static String clock(int seconds) {
        if (seconds < 0) seconds = 0;
        return (seconds / 60) + ":" + String.format("%02d", seconds % 60);
    }

    public int[][] links() { return new int[0][]; }

    public boolean chainMaze() { return links().length > 0; }
}
