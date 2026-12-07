package screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import fazbearflow.FazbearFlowGame;
import core.I18n;
import core.Ui;
import data.SaveSlot;
import data.Session;
import levels.BaseLevel;
import levels.LevelFactory;

import java.util.List;

public class MapScreen extends BaseScreen {

    public static final String[] ICONS = {"ui/map_n1.png", "ui/map_n2.png", "ui/map_n3.png",
            "ui/map_n4.png", "ui/map_n5.png"};
    private static final float[][] ROOMS = {
            {283, 645, 165, 78}, {55, 531, 168, 78}, {299, 372, 166, 76},
            {59, 340, 166, 77}, {170, 189, 165, 76}};
    private static final float[] YOU = {180, 807, 117, 78};
    private static final Color ROOM_GREEN = new Color(0.42f, 0.56f, 0.24f, 1f);
    private static final Color ROOM_BLACK = new Color(0.07f, 0.07f, 0.07f, 1f);
    private static final Color LOCKED = new Color(0.42f, 0.42f, 0.42f, 1f);

    private static final float[][][] ROUTES = {
            {{346.7f, 846f}, {402f, 846f}},
            {{402f, 846f}, {402f, 786.7f}, {402f, 723.3f}, {402f, 684f}, {335.3f, 684f}, {335.3f, 645.3f}, {335.3f, 592f}, {280f, 592f}},
            {{280f, 592f}, {335.3f, 592f}, {335.3f, 560f}},
            {{335.3f, 560f}, {335.3f, 552f}, {224.7f, 552f}, {113.3f, 552f}, {113.3f, 540f}},
            {{113.3f, 540f}, {113.3f, 506.7f}, {113.3f, 417.3f}, {113.3f, 378.7f}, {121.3f, 378.7f}, {121.3f, 340f}, {121.3f, 300f}}};
    private static final float WALK_SPEED = 85f;
    private static final int WALK_FRAMES = 12;

    private float walkerX, walkerY;
    private boolean walkerLeft;
    private int walkerStage = 1;
    private float walkClock;
    private final java.util.ArrayDeque<float[]> walkQueue = new java.util.ArrayDeque<>();
    private final java.util.ArrayDeque<Integer> stageQueue = new java.util.ArrayDeque<>();
    private float walkTotal, walkDone;
    private final com.badlogic.gdx.graphics.g2d.TextureRegion walkerFrame = new com.badlogic.gdx.graphics.g2d.TextureRegion();
    private boolean introWalk;

    private int selected = -1;
    private TextButton startBtn, closeBtn;
    private float reveal = 1f;
    private int revealFrom, revealTo;

    public MapScreen(FazbearFlowGame game) {
        super(game);
        for (int i = 0; i < ROOMS.length; i++) {
            final int idx = i;
            float[] r = ROOMS[i];
            place(ui.hotspot(() -> select(idx)), r[0], r[1], r[2], r[3]);
        }
        place(ui.button("◀", ui.gWine, () -> { click(); onBack(); }), 10, 30, 54, 44);
    }

    private Session session() { return game.session(); }

    private SaveSlot slot() { return session().slot(); }

    @Override protected String background() { return "bg/map_shifts.png"; }

    @Override protected String music() { return session().prefs.mapTrack; }

    @Override protected void onBack() {
        if (selected >= 0) { closeInfo(); return; }
        game.requestSave();
        game.nav.pop();
    }

    @Override
    protected void onShow() {
        closeInfo();
        SaveSlot s = slot();
        walkQueue.clear();
        stageQueue.clear();
        if (s == null) return;
        if (s.revealedLevel < s.unlockedLevel) {
            revealFrom = s.revealedLevel;
            revealTo = Math.min(s.unlockedLevel, 5);
            reveal = 0f;
            placeWalker(revealFrom);
            for (int lv = revealFrom + 1; lv <= revealTo; lv++) queueRoute(lv);
        } else if (isFreshSlot(s) && !introWalk) {
            introWalk = true;
            placeWalker(0);
            queueRoute(1);
        } else {
            placeWalker(Math.min(s.revealedLevel, 5));
        }
    }

    private static boolean isFreshSlot(SaveSlot s) {
        if (s.unlockedLevel > 1 || s.secondsPlayed > 0) return false;
        for (boolean c : s.completed) if (c) return false;
        return true;
    }

    private void placeWalker(int lv) {
        float[] p = lv == 0 ? ROUTES[0][0] : ROUTES[lv - 1][ROUTES[lv - 1].length - 1];
        walkerX = p[0];
        walkerY = p[1];
        walkerStage = Math.max(1, lv);
        walkTotal = 0;
        walkDone = 0;
    }

    private void queueRoute(int lv) {
        float[][] r = ROUTES[lv - 1];
        float px = walkerX, py = walkerY;
        if (!walkQueue.isEmpty()) { float[] last = walkQueue.peekLast(); px = last[0]; py = last[1]; }
        for (int i = 1; i < r.length; i++) {
            walkTotal += (float) Math.hypot(r[i][0] - px, r[i][1] - py);
            px = r[i][0]; py = r[i][1];
            walkQueue.add(r[i]);
            stageQueue.add(i == r.length - 1 ? lv : -1);
        }
    }

    private boolean updateWalker(float delta) {
        if (walkQueue.isEmpty()) return false;
        float step = WALK_SPEED * delta;
        walkClock += delta;
        while (step > 0 && !walkQueue.isEmpty()) {
            float[] t = walkQueue.peek();
            float dx = t[0] - walkerX, dy = t[1] - walkerY;
            float d = (float) Math.hypot(dx, dy);
            if (Math.abs(dx) > 0.5f) walkerLeft = dx < 0;
            if (d <= step) {
                walkerX = t[0]; walkerY = t[1];
                step -= d; walkDone += d;
                walkQueue.poll();
                int st = stageQueue.poll();
                if (st > 0) walkerStage = st;
            } else {
                walkerX += dx / d * step; walkerY += dy / d * step;
                walkDone += step; step = 0;
            }
        }
        return true;
    }

    private void drawWalker() {
        Texture sheet = assets.tex("ui/walker/walk" + Math.max(1, Math.min(5, walkerStage)) + ".png");
        int fw = sheet.getWidth() / WALK_FRAMES, fh = sheet.getHeight();
        boolean moving = !walkQueue.isEmpty();
        int frame = moving ? (int) (walkClock * 10) % WALK_FRAMES : 6;
        walkerFrame.setTexture(sheet);
        walkerFrame.setRegion(frame * fw, 0, fw, fh);
        walkerFrame.flip(walkerLeft, false);
        float h = 116, w = h * fw / fh;
        batch.draw(walkerFrame, walkerX - w / 2f, H - walkerY - 4, w, h);
    }

    private void select(int idx) {
        if (selected >= 0 || reveal < 1f) return;
        SaveSlot s = slot();
        if (idx + 1 > s.unlockedLevel) {
            game.audio.play("fail");
            game.messages.push(tr("locked"));
            return;
        }
        click();
        selected = idx;
        startBtn = place(ui.button(tr("start"), ui.gWineOn, this::startNight), 70, 790, 250, 60);
        closeBtn = place(ui.button(tr("close"), ui.gWine, () -> { click(); closeInfo(); }), 334, 794, 140, 52);
    }

    private void closeInfo() {
        selected = -1;
        if (startBtn != null) { startBtn.remove(); startBtn = null; }
        if (closeBtn != null) { closeBtn.remove(); closeBtn = null; }
    }

    private void startNight() {
        click();
        int night = selected + 1;
        closeInfo();
        game.nav.push(new GameScreen(game, LevelFactory.create(night)));
    }

    @Override
    protected void renderContent(float delta) {
        SaveSlot s = slot();
        if (s == null) return;
        boolean walking = updateWalker(delta);
        if (reveal < 1f) {
            reveal = walking && walkTotal > 0 ? Math.min(0.999f, walkDone / walkTotal) : 1f;
            if (reveal >= 1f) {
                s.revealedLevel = revealTo;
                game.audio.play("unlock");
                game.messages.push(I18n.f("unlocked", revealTo));
                game.requestSave();
            }
        }
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        bigTitle(tr("shifts"), 1.1f, 40, 400);
        text(tr("slot") + " " + s.index + "  ·  " + tr("pts") + " " + s.totalScore(), 0.45f, 0, 96, W, CENTER, Ui.CYAN);
        Session ss = session();
        drawTex(assets.avatar(ss.profile.avatar), 474, 26, 52, 52);
        text(ss.profile.displayName(), 0.38f, 330, 84, 196, com.badlogic.gdx.utils.Align.right, Color.WHITE);
        for (int i = 0; i < ROOMS.length; i++) drawRoom(i, s);
        drawYou(ss);
        drawWalker();
        if (selected >= 0) drawInfo(selected, s);
        batch.end();
    }

    private void drawRoom(int i, SaveSlot s) {
        float[] r = ROOMS[i];
        float x = r[0], y = r[1], w = r[2], h = r[3];
        boolean revealing = reveal < 1f && i + 1 > revealFrom && i + 1 <= revealTo;
        boolean unlocked = i + 1 <= s.revealedLevel || (i + 1 <= s.unlockedLevel && reveal >= 1f);
        if (revealing) unlocked = ((int) (reveal * 10)) % 2 == 1;
        boolean done = s.completed[i];
        Color border = unlocked ? Color.WHITE : LOCKED;
        Color fill;
        if (!unlocked) fill = ROOM_BLACK;
        else if (done) fill = ROOM_BLACK;
        else {
            float k = 0.85f + 0.15f * (float) Math.sin(time * 4);
            fill = new Color(ROOM_GREEN.r * k, ROOM_GREEN.g * k, ROOM_GREEN.b * k, 1f);
        }
        plate(x, y, w, h, border);
        plate(x + 5, y + 5, w - 10, h - 10, fill);
        if (selected == i) plate(x + 5, y + 5, w - 10, h - 10, new Color(1, 1, 1, 0.15f));

        String name = tr("level") + " " + (i + 1);
        Color tc = unlocked ? Color.WHITE : LOCKED;
        if (done) {
            text(name, 0.6f, x, y + 14, w, CENTER, tc);
            text(stars(s.stars[i]) + " " + s.bestScores[i], 0.4f, x, y + 46, w, CENTER, Ui.SKETCH_GOLD);
        } else if (unlocked) {
            text(name, 0.6f, x, y + 26, w, CENTER, tc);
        } else {
            text(name, 0.6f, x + 18, y + 26, w - 18, CENTER, tc);
            drawLock(x + 26, y + h / 2f + 2);
        }
    }

    private void drawYou(Session ss) {
        float x = YOU[0], y = YOU[1], w = YOU[2], h = YOU[3];
        plate(x, y, w, h, Color.WHITE);
        plate(x + 5, y + 5, w - 10, h - 10, ROOM_BLACK);
        text(tr("you"), 0.6f, x, y + 26, w, CENTER, Color.WHITE);
    }

    private void drawLock(float cx, float cy) {
        Color c = LOCKED;
        plate(cx - 10, cy - 3, 20, 16, c);
        plate(cx - 7, cy - 14, 3, 12, c);
        plate(cx + 4, cy - 14, 3, 12, c);
        plate(cx - 7, cy - 15, 14, 3, c);
        plate(cx - 1.5f, cy + 2, 3, 6, ROOM_BLACK);
    }

    private static String stars(int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 3; i++) b.append(i < n ? '*' : '·');
        return b.toString();
    }

    private void drawInfo(int i, SaveSlot s) {
        batch.setColor(Color.WHITE);
        ui.dim.draw(batch, 0, 0, W, H);
        BaseLevel lvl = LevelFactory.create(i + 1);
        Texture m = assets.tex(lvl.mascot());
        float mh = 380, mw = mh * m.getWidth() / m.getHeight();
        if (mw > 300) { mw = 300; mh = mw * m.getHeight() / m.getWidth(); }
        float bx = 70, by = 150, bw = 400, bh = 230;
        ui.panelConsole.draw(batch, bx, H - by - bh, bw, bh);
        textShadow(tr("level") + " " + (i + 1), 0.8f, bx, by + 22, bw, CENTER, Ui.T_GREEN_HI);
        if (lvl.chainMaze()) {
            float pulse = 0.85f + 0.15f * (float) Math.sin(time * 4);
            ui.panelPink.draw(batch, bx + 40, H - 40 - 96, bw - 80, 96);
            textShadow("CHAIN MAZE", 1.1f, bx + 40, 58, bw - 80, CENTER, new Color(1f, 0.85f * pulse + 0.15f, 0.3f, 1f));
            text(tr("chainInfo"), 0.4f, bx + 50, 108, bw - 100, CENTER, Color.WHITE);
        }
        List<String> rules = lvl.rules();
        for (int k = 0; k < rules.size(); k++) {
            text("- " + rules.get(k), 0.45f, bx + 20, by + 76 + k * 30, bw - 40, CENTER, Ui.T_GREEN);
        }
        if (s.completed[i]) text(tr("best") + ": " + s.bestScores[i] + " " + tr("pts") + "  " + stars(s.stars[i]),
                0.45f, bx, by + 186, bw, CENTER, Ui.SKETCH_GOLD);
        drawTex(m, (W - mw) / 2, 400, mw, mh);
    }
}
