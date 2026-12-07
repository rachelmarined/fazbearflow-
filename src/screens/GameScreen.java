package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import fazbearflow.FazbearFlowGame;
import core.I18n;
import core.Ui;
import data.HistoryEntry;
import data.SaveSlot;
import data.Session;
import game.FlowGame;
import game.FlowListener;
import game.GameEvent;
import game.RenderContext;
import levels.BaseLevel;
import levels.JumpVideo;

import java.text.SimpleDateFormat;
import java.util.Date;

public class GameScreen extends BaseScreen {

    private enum View { PLAY, RESULT_WIN, RESULT_TIMEUP, RESULT_FAIL }

    private final BaseLevel level;
    private final Texture[] faces;
    private final RenderContext ctx;
    private final NinePatchDrawable frameOuter, frameInner, timerPlate, bubbleBg;
    private FlowGame flow;
    private int generation;
    private View view = View.PLAY;

    private int lastCell = -1;
    private boolean drawing;

    private boolean paused;
    private Table pauseMenu;
    private final java.util.List<Actor> playHotspots = new java.util.ArrayList<>();

    private float jumpTime = -1;
    private Texture jumpTex;
    private final Texture[] jumpFrames = new Texture[3];
    private Texture[] videoFrames;
    private JumpVideo video;
    private static final float VIDEO_FPS = 30f;
    private boolean jumpFails;

    private float puppetTime;
    private PuppetPopup puppet;
    private String puppetText;

    private int shownLives;
    private float lostAnim = -1;
    private int lostIndex = -1;

    private int finalScore, finalSeconds, finalFails;
    private float resultTime;
    private float fillToastCooldown;
    private int lastTickSecond = -1;
    private final SimpleDateFormat dateFmt = new SimpleDateFormat("dd-MM-yy");
    private final Matrix4 identity = new Matrix4();

    public GameScreen(FazbearFlowGame game, BaseLevel level) {
        super(game);
        this.level = level;
        ctx = new RenderContext(batch, game.shapes, assets);
        faces = new Texture[level.pairs().size()];
        for (int k = 0; k < faces.length; k++) faces[k] = assets.head(level.night(), level.pairs().get(k).name);
        frameOuter = Ui.nine(ui.roundRect(80, 80, 30, new Color(0x2a2236ff), new Color(0x7d6a9cff), 5), 32);
        frameInner = Ui.nine(ui.roundRect(64, 64, 16, new Color(0x09070cff), new Color(0x4a3b5cff), 3), 18);
        timerPlate = Ui.nine(ui.roundRect(40, 24, 11, new Color(0x08060cf2), null, 0), 11);
        bubbleBg = Ui.nine(ui.roundRect(64, 48, 20, new Color(0xe6e4eaf5), new Color(0xffffffff), 2), 22);

        for (String js : level.jumpscares()) for (int i = 0; i < 3; i++) assets.tex(js + "_f" + i + ".png");
        for (JumpVideo v : level.jumpVideos()) for (int i = 0; i < v.frames; i++) assets.tex(v.frame(i));
        playHotspots.add(circleHotspot(level.pauseBtn, () -> { if (view == View.PLAY && jumpTime < 0) { click(); openPause(); } }));
        playHotspots.add(circleHotspot(level.restartBtn, () -> { if (canAct()) { click(); restart(); } }));
        gearHot = circleHotspot(level.gearBtn, () -> {
            if (jumpTime >= 0) return;
            click();
            if (view == View.PLAY) openPause();
            game.nav.push(new SettingsScreen(game));
        });
        playHotspots.add(gearHot);
        float[] pa = level.puppetMode() == BaseLevel.PuppetMode.BUTTON ? ASK_BTN : level.puppetArea;
        playHotspots.add(place(ui.hotspot(this::askPuppet), pa[0], pa[1], pa[2], pa[3]));
        if (level.puppetMode() == BaseLevel.PuppetMode.BOX) {
            float[] b = ASK_BTN;
            playHotspots.add(place(ui.hotspot(this::askPuppet), b[0], b[1], b[2], b[3]));
        }
        puppet = new PuppetPopup(assets.tex("ui/puppet_rise.png"));
        computeGeometry();
        newAttempt();
    }

    private static final float[] ASK_BTN = {238, 880, 58, 58};
    private static final float HUD_X_BUTTON = 300;
    private Actor gearHot; private Texture askRing;

    private Actor circleHotspot(float[] c, Runnable r) {
        return place(ui.hotspot(r), c[0] - 34, c[1] - 34, 68, 68);
    }

    private Texture boardTex;
    private final float[] boardRect = new float[4];

    private void computeGeometry() {
        float[] f = level.frame;
        float[] g = level.boardGrid;
        if (g != null && Gdx.files.internal(level.boardImage()).exists()) {
            boardTex = assets.tex(level.boardImage());
            float iw = boardTex.getWidth(), ih = boardTex.getHeight();
            float gw = g[2] - g[0], gh = g[3] - g[1];
            float sx, sy, w, h, left, top;
            float[] bp = level.boardPlace;
            if (bp != null) {
                left = bp[0]; top = bp[1]; w = bp[2]; h = bp[3];
                sx = w / iw; sy = h / ih;
            } else {
                float side = Math.min(f[2] * gw / iw, f[3] * gh / ih);
                sx = side / gw; sy = side / gh;
                w = iw * sx; h = ih * sy;
                left = f[0] + (f[2] - w) / 2f; top = f[1] + (f[3] - h) / 2f;
            }
            ctx.n = level.size();
            ctx.cell = gw * sx / level.size();
            ctx.cellH = gh * sy / level.size();
            ctx.gridX = left + g[0] * sx;
            ctx.gridY = H - (top + g[3] * sy);
            ctx.drawGrid = false;
            boardRect[0] = left; boardRect[1] = H - top - h; boardRect[2] = w; boardRect[3] = h;
            return;
        }
        float inset = 20;
        float size = Math.min(f[2] - 2 * inset, f[3] - 2 * inset);
        ctx.n = level.size();
        ctx.cell = size / level.size();
        ctx.cellH = ctx.cell;
        ctx.gridX = f[0] + (f[2] - size) / 2f;
        float top = f[1] + (f[3] - size) / 2f;
        ctx.gridY = H - top - size;
    }

    private void newAttempt() {
        if (flow != null) flow.stop();
        generation++;
        flow = new FlowGame(level, faces, new Listener(generation));
        flow.start();
        view = View.PLAY;
        shownLives = flow.livesLeft();
        lostAnim = -1;
        jumpTime = -1;
        drawing = false;
        lastCell = -1;
        puppetTime = 0;
        puppet.reset();
        for (Actor a : playHotspots) a.setVisible(true);
        clearResultButtons();
        Session s = game.session();
        if (s != null && s.slot() != null) s.slot().lives = Math.max(0, flow.livesLeft());
    }

    private void restart() {
        recordAttempt("RESTART", false, 0);
        newAttempt();
    }

    private void undo() {
        if (canAct()) flow.post(GameEvent.of(GameEvent.Type.UNDO));
    }

    private boolean canAct() {
        return view == View.PLAY && !paused && jumpTime < 0 && !flow.isOver();
    }

    @Override protected String background() { return level.background(); }

    @Override protected String music() { return level.music(); }

    @Override protected void onShow() {
        if (paused && view == View.PLAY) { closePause(); openPause(); }
    }

    @Override protected void onBack() {
        if (view != View.PLAY) { toMap(); return; }
        if (paused) closePause(); else openPause();
    }

    @Override public void pause() { if (view == View.PLAY && !paused && jumpTime < 0) openPause(); }

    @Override
    protected InputProcessor extraInput() {
        return new InputAdapter() {
            final Vector2 v = new Vector2();

            @Override public boolean keyDown(int key) {
                boolean ctrl = Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.CONTROL_LEFT)
                        || Gdx.input.isKeyPressed(com.badlogic.gdx.Input.Keys.CONTROL_RIGHT);
                if ((ctrl && key == com.badlogic.gdx.Input.Keys.Z) || key == com.badlogic.gdx.Input.Keys.BACKSPACE) {
                    undo();
                    return true;
                }
                if (key == com.badlogic.gdx.Input.Keys.P && view == View.PLAY && jumpTime < 0) {
                    if (paused) closePause(); else openPause();
                    return true;
                }
                return false;
            }

            @Override public boolean touchDown(int sx, int sy, int pointer, int button) {
                if (!canAct()) return false;
                int cell = cellAt(sx, sy);
                if (cell < 0) return false;
                drawing = true;
                lastCell = cell;
                flow.post(GameEvent.at(GameEvent.Type.DOWN, cell));
                return true;
            }

            @Override public boolean touchDragged(int sx, int sy, int pointer) {
                if (!drawing || !canAct()) return false;
                int cell = cellAt(sx, sy);
                if (cell < 0 || cell == lastCell) return true;
                int n = level.size();
                int r = lastCell / n, c = lastCell % n, tr = cell / n, tc = cell % n;
                while (r != tr || c != tc) {
                    if (Math.abs(tr - r) >= Math.abs(tc - c)) r += Integer.signum(tr - r);
                    else c += Integer.signum(tc - c);
                    flow.post(GameEvent.at(GameEvent.Type.DRAG, r * n + c));
                }
                lastCell = cell;
                return true;
            }

            @Override public boolean touchUp(int sx, int sy, int pointer, int button) {
                if (!drawing) return false;
                drawing = false;
                lastCell = -1;
                flow.post(GameEvent.of(GameEvent.Type.UP));
                return true;
            }

            private int cellAt(int sx, int sy) {
                v.set(sx, sy);
                viewport.unproject(v);
                float gx = (v.x - ctx.gridX) / ctx.cell;
                float gy = (v.y - ctx.gridY) / ctx.cellH;
                int n = level.size();
                if (gx < 0 || gy < 0 || gx >= n || gy >= n) return -1;
                int col = (int) gx, row = n - 1 - (int) gy;
                return row * n + col;
            }
        };
    }

    private void askPuppet() {
        if (!canAct()) return;
        click();
        flow.post(GameEvent.of(GameEvent.Type.HINT));
    }

    private void puppetSay(String text, float seconds) {
        puppetText = text;
        puppetTime = seconds;
        if (level.puppetMode() == BaseLevel.PuppetMode.BUTTON) {
            boolean wasOut = puppet.visible();
            puppet.show(Math.max(seconds, MUSIC_BOX_SECONDS));
            if (!wasOut) game.audio.play("musicbox");
        }
    }

    private static final float MUSIC_BOX_SECONDS = 7.2f;
    private boolean puppetWasOut;

    private void updatePuppetAudio() {
        boolean out = puppet.visible();
        if (puppetWasOut && !out) game.audio.stop("musicbox");
        if (out != puppetWasOut) game.audio.setDuck(out ? 0.2f : 1f);
        puppetWasOut = out;
    }

    private final class Listener implements FlowListener {
        final int gen;
        Listener(int gen) { this.gen = gen; }

        private void ui(Runnable r) {
            Gdx.app.postRunnable(() -> { if (gen == generation) r.run(); });
        }

        @Override public void onPairConnected(int pair) { ui(() -> game.audio.play("connect")); }

        @Override public void onMistake(int fails, boolean shiftFailed) {
            ui(() -> startJumpscare(shiftFailed));
        }

        @Override public void onVictory(int score) { ui(() -> win(score)); }

        @Override public void onTimeUp() { ui(GameScreen.this::timeUp); }

        @Override public void onHint(int pair, boolean highlightOnly, int[] cells) {
            ui(() -> {
                game.audio.play("hint");
                puppetSay(tr(highlightOnly ? "puppetLook" : "puppetGive"), 4.5f);
            });
        }

        @Override public void onHintUnavailable(boolean noneThisNight) {
            ui(() -> {
                game.audio.play("fail");
                puppetSay(tr(noneThisNight ? "puppetNone" : "puppetDone"), 3.5f);
            });
        }

        @Override public void onNeedFill() {
            ui(() -> {
                if (fillToastCooldown <= 0) { game.messages.push(tr("fillAll")); fillToastCooldown = 4f; }
            });
        }

        @Override public void onUndo(boolean ok) {
            ui(() -> {
                if (ok) game.audio.play("undo");
                else game.messages.push(tr("undoEmpty"));
            });
        }

        @Override public void onCut() { ui(() -> game.audio.play("undo")); }
    }

    private void startJumpscare(boolean shiftFailed) {
        String[] js = level.jumpscares();
        JumpVideo[] vids = level.jumpVideos();
        if (vids.length > 0) {
            video = vids[MathUtils.random(vids.length - 1)];
            videoFrames = new Texture[video.frames];
            for (int i = 0; i < video.frames; i++) videoFrames[i] = assets.tex(video.frame(i));
        } else {
            video = null; videoFrames = null;
            String pick = js[MathUtils.random(js.length - 1)];
            for (int i = 0; i < jumpFrames.length; i++) jumpFrames[i] = assets.tex(pick + "_f" + i + ".png");
            jumpTex = jumpFrames[0];
        }
        jumpTime = 0;
        jumpFails = shiftFailed;
        drawing = false;
        game.audio.stop("musicbox");
        if (video != null) game.audio.play(video.sound);
        else game.audio.play(MathUtils.randomBoolean() ? "jumpscare" : "jumpscare2");
        int lives = flow.livesLeft();
        if (lives >= 0 && shownLives > lives) {
            lostIndex = lives;
            lostAnim = 0;
            shownLives = lives;
        }
    }

    private void endJumpscare() {
        jumpTime = -1;
        if (jumpFails) {
            game.audio.play("lose");
            showResult(View.RESULT_FAIL);
            recordAttempt("SHIFT_FAILED", false, 0);
        } else {
            flow.resumeAfterJumpscare();
        }
    }

    private void win(int score) {
        game.audio.play("victory");
        finalScore = score;
        finalSeconds = flow.elapsed();
        finalFails = flow.fails();
        Session s = game.session();
        SaveSlot slot = s.slot();
        int i = level.night() - 1;
        boolean record = score > slot.bestScores[i];
        if (record) {
            if (slot.completed[i]) game.messages.push(I18n.f("record", score));
            slot.bestScores[i] = score;
        }
        slot.stars[i] = Math.max(slot.stars[i], flow.stars());
        if (!slot.completed[i]) s.stats.levelsCompleted++;
        slot.completed[i] = true;
        s.stats.completedSeconds += finalSeconds;
        s.stats.levelsWon++;
        if (level.night() < SaveSlot.LEVELS) {
            slot.unlockedLevel = Math.max(slot.unlockedLevel, level.night() + 1);
        } else if (!slot.gameCompleted) {
            slot.gameCompleted = true;
            game.messages.push(tr("gameWon"));
        }
        recordAttempt("WIN", true, score);
        s.recomputeGeneralScore();
        game.requestSave();
        showResult(View.RESULT_WIN);
    }

    private void timeUp() {
        if (view != View.PLAY) return;
        jumpTime = -1;
        game.audio.play("timeup");
        game.audio.play("jumpscare");
        finalSeconds = flow.elapsed();
        showResult(View.RESULT_TIMEUP);
        recordAttempt("TIME_UP", false, 0);
    }

    private void recordAttempt(String result, boolean won, int score) {
        Session s = game.session();
        if (s == null || flow == null) return;
        int secs = flow.elapsed();
        SaveSlot slot = s.slot();
        if (slot != null) {
            slot.secondsPlayed += secs;
            slot.lives = Math.max(0, flow.livesLeft());
        }
        s.stats.levelsPlayed++;
        s.stats.totalSeconds += secs;
        s.stats.history.add(new HistoryEntry(slot == null ? 0 : slot.index, level.night(), won, result, score,
                secs, flow.fails(), flow.moves()));
        game.markDirty();
    }

    private TextButton mapBtn;
    private Actor retryHot;

    private void showResult(View v) {
        view = v;
        puppet.reset();
        resultTime = 0;
        flow.stop();
        drawing = false;
        for (Actor a : playHotspots) a.setVisible(false);
        gearHot.setVisible(true);
        clearResultButtons();
        float[] r = level.retryBtn;
        retryHot = place(ui.hotspot(() -> { click(); newAttempt(); }), r[0] - 50, r[1] - 50, 100, 100);
        mapBtn = place(ui.button(tr("toMap") + " ▶", ui.purple, () -> { click(); toMap(); }), 372, 852, 156, 56);
    }

    private void clearResultButtons() {
        if (mapBtn != null) { mapBtn.remove(); mapBtn = null; }
        if (retryHot != null) { retryHot.remove(); retryHot = null; }
    }

    private void toMap() {
        game.requestSave();
        game.nav.pop();
    }

    private void openPause() {
        if (paused) return;
        paused = true;
        flow.setPaused(true);
        drawing = false;
        Session s = game.session();
        pauseMenu = new Table();
        pauseMenu.setFillParent(true);
        Image dim = new Image(ui.dim);
        dim.setFillParent(true);
        pauseMenu.addActor(dim);
        Table p = new Table();
        p.setBackground(frameOuter);
        p.pad(26);
        p.add(ui.label(tr("paused"), 1.0f)).colspan(2).padBottom(18).row();
        p.add(ui.button(tr("resume"), ui.purpleOn, () -> { click(); closePause(); })).colspan(2).width(380).height(56).pad(5).row();
        p.add(ui.button(tr("undo"), ui.purple, () -> { click(); closePause(); undo(); })).colspan(2).width(380).height(56).pad(5).row();
        p.add(ui.button(tr("restart"), ui.purple, () -> { click(); closePause(); restart(); })).colspan(2).width(380).height(56).pad(5).row();
        p.add(ui.label(tr("music"), 0.5f)).left().padTop(14);
        Slider music = new Slider(0, 1, 0.05f, false, ui.slider);
        music.setValue(s.prefs.musicVolume);
        p.add(music).width(220).padTop(14).row();
        p.add(ui.label(tr("sfx"), 0.5f)).left().padTop(10);
        Slider sfx = new Slider(0, 1, 0.05f, false, ui.slider);
        sfx.setValue(s.prefs.sfxVolume);
        p.add(sfx).width(220).padTop(10).row();
        TextButton mute = ui.button(muteText(s), ui.purple, null);
        mute.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                s.prefs.muted = !s.prefs.muted;
                mute.setText(muteText(s));
                game.applyAudioPrefs();
                game.markDirty();
            }
        });
        p.add(mute).colspan(2).width(220).height(46).padTop(12).row();
        ChangeListener vol = new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                s.prefs.musicVolume = music.getValue();
                s.prefs.sfxVolume = sfx.getValue();
                game.applyAudioPrefs();
                game.markDirty();
            }
        };
        music.addListener(vol);
        sfx.addListener(vol);
        p.add(ui.button(tr("saveExit"), ui.purple, () -> {
            click();
            recordAttempt("QUIT", false, 0);
            flow.stop();
            toMap();
        })).colspan(2).width(380).height(52).padTop(18).row();
        pauseMenu.add(p).width(450);
        stage.addActor(pauseMenu);
    }

    private String muteText(Session s) { return (s.prefs.muted ? "✓ " : "✗ ") + tr("mute"); }

    private void closePause() {
        if (!paused) return;
        paused = false;
        if (pauseMenu != null) { pauseMenu.remove(); pauseMenu = null; }
        if (jumpTime < 0) flow.setPaused(false);
    }

    @Override
    public void render(float delta) {
        time += delta;
        ctx.time = time;
        if (fillToastCooldown > 0) fillToastCooldown -= delta;
        if (puppetTime > 0) puppetTime -= delta;
        puppet.update(delta);
        updatePuppetAudio();
        if (lostAnim >= 0) { lostAnim += delta; if (lostAnim > 0.9f) lostAnim = -1; }
        if (jumpTime >= 0) { jumpTime += delta; if (jumpTime > jumpLen()) endJumpscare(); }
        if (view != View.PLAY) resultTime += delta;
        flow.update(delta);
        lowTimeTick();

        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        game.shapes.setProjectionMatrix(viewport.getCamera().combined);

        batch.begin();
        batch.setColor(Color.WHITE);
        if (view == View.PLAY) {
            batch.draw(assets.tex(level.background()), 0, 0, W, H);
            float[] f = level.frame;
            if (boardTex != null) {
                batch.draw(boardTex, boardRect[0], boardRect[1], boardRect[2], boardRect[3]);
            } else {
                frameOuter.draw(batch, f[0], H - f[1] - f[3], f[2], f[3]);
                frameInner.draw(batch, ctx.gridX - 10, ctx.gridY - 10, ctx.cell * ctx.n + 20, ctx.cell * ctx.n + 20);
            }
            batch.end();
            flow.draw(ctx);
            batch.begin();
            drawTimer();
            drawHud();
            drawPuppet();
        } else {
            drawResult();
        }
        batch.end();

        stage.act(delta);
        stage.draw();

        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        if (jumpTime >= 0) drawJumpscare();
        game.messages.render(batch, ui.font(0.55f), ui.panelDark, delta);
        batch.end();
    }

    private void lowTimeTick() {
        if (view != View.PLAY || level.timeLimit() <= 0 || paused) return;
        int rem = flow.remaining();
        if (rem <= 10 && rem > 0 && rem != lastTickSecond) {
            lastTickSecond = rem;
            game.audio.play("tick");
        }
    }

    private void drawTimer() {
        if (level.timerPos == null) return;
        float cx = level.timerPos[0], cy = level.timerPos[1];
        timerPlate.draw(batch, cx - 78, H - cy - 13, 156, 26);
        int rem = flow.remaining();
        Color c = Color.WHITE;
        if (rem <= 10) c = new Color(1f, 0.3f + 0.3f * (float) Math.abs(Math.sin(time * 6)), 0.3f, 1f);
        text(BaseLevel.clock(rem) + " MIN", 0.5f, cx - 78, cy - 9, 156, CENTER, c);
    }

    private void drawHud() {
        Session s = game.session();
        boolean btn = level.puppetMode() == BaseLevel.PuppetMode.BUTTON;
        float x = btn ? HUD_X_BUTTON : 300, y = 806, w = 532 - x, h = 146;
        ui.panelDark.draw(batch, x, H - y - h, w, h);
        drawTex(assets.avatar(s.profile.avatar), x + 10, y + 10, 42, 42);
        text(s.profile.displayName(), 0.45f, x + 58, y + 12, w - 66, LEFT, Color.WHITE);
        text(tr("level") + " " + level.night() + "  " + tr("pts") + " " + flow.liveScore(), 0.4f, x + 58, y + 34, w - 64, LEFT, Ui.GOLD);
        text(tr("moves") + " " + flow.moves() + "   " + flow.board.filledPercent() + "% " + tr("filled"),
                0.4f, x + 12, y + 60, w - 20, LEFT, Ui.CYAN);
        String failsTxt = tr("fails") + " " + flow.fails();
        if (level.allowedFails() >= 0) failsTxt += "/" + level.allowedFails();
        text(failsTxt, 0.4f, x + 12, y + 82, w - 20, LEFT, Color.WHITE);
        Texture pz = assets.tex("ui/pizza.png");
        float px = x + 12, py = y + 104, ps = 32;
        int allowed = level.allowedFails();
        if (allowed < 0) {
            drawTex(pz, px, py, ps, ps);
            text("x ∞", 0.55f, px + ps + 6, py + 6, 80, LEFT, Color.WHITE);
        } else if (allowed == 0) {
            batch.setColor(1, 1, 1, 0.25f);
            drawTex(pz, px, py, ps, ps);
            batch.setColor(Color.WHITE);
            text("x 0", 0.55f, px + ps + 6, py + 6, 80, LEFT, Ui.RED);
        } else {
            for (int i = 0; i < allowed; i++) {
                float ix = px + i * (ps + 6);
                if (i < shownLives) {
                    drawTex(pz, ix, py, ps, ps);
                } else if (i == lostIndex && lostAnim >= 0) {
                    float t = lostAnim / 0.9f;
                    float sc = 1f + 0.6f * t;
                    batch.setColor(1, 1, 1, 1 - t);
                    drawTex(pz, ix + ps / 2 - ps * sc / 2, py + ps / 2 - ps * sc / 2, ps * sc, ps * sc);
                    batch.setColor(Color.WHITE);
                } else {
                    batch.setColor(1, 1, 1, 0.12f);
                    drawTex(pz, ix, py, ps, ps);
                    batch.setColor(Color.WHITE);
                }
            }
        }
    }

    private void drawPuppet() {
        float[] b = level.bubble;
        if (askRing == null) askRing = ui.circle(128, new Color(0x2A0C17ff), new Color(0xC9A8FFff));
        float pulse = canAct() ? 1f + 0.04f * (float) Math.sin(time * 4) : 1f;
        float d = ASK_BTN[2] * pulse;
        float ax = ASK_BTN[0] + (ASK_BTN[2] - d) / 2, ay = ASK_BTN[1] + (ASK_BTN[3] - d) / 2;
        drawTex(askRing, ax, ay, d, d);
        float qs = 1.3f * pulse;
        float capH = ui.font(1f).getCapHeight() * qs;
        text("?", qs, ax, ay + (d - capH) / 2f, d, CENTER, new Color(0xF2E6FFff));
        if (level.puppetMode() == BaseLevel.PuppetMode.BOX) {
            if (puppetTime <= 0) return;
            String msg = puppetText;
            bubbleBg.draw(batch, b[0], H - b[1] - b[3], b[2], b[3]);
            text(msg, 0.38f, b[0] + 14, b[1] + b[3] / 2f - 14, b[2] - 28, CENTER, new Color(0x1a1420ff));
            return;
        }
        Texture patch = buttonPatch();
        if (patch != null) {
            float[] pp = level.buttonPatch;
            batch.draw(patch, pp[0], H - pp[1] - patch.getHeight(), patch.getWidth(), patch.getHeight());
        }
        if (!puppet.visible()) return;
        float[] ps = level.puppetSprite;
        batch.end();
        puppet.draw(batch, viewport.getCamera(), ps[0], H - ps[1], ps[2], time);
        batch.begin();
        float a = puppet.bubbleAlpha();
        if (a <= 0) return;
        float pop = 0.85f + 0.15f * a;
        float bw = b[2] * pop, bh = b[3] * pop;
        float bx = b[0] + (b[2] - bw) / 2, by = H - b[1] - b[3] + (b[3] - bh) / 2;
        batch.setColor(1, 1, 1, a);
        bubbleBg.draw(batch, bx, by, bw, bh);
        batch.setColor(Color.WHITE);
        text(puppetText, 0.38f, b[0] + 14, b[1] + b[3] / 2f - 14, b[2] - 28, CENTER, new Color(0.1f, 0.08f, 0.13f, a));
    }

    private Texture buttonPatch() {
        if (level.buttonPatch == null) return null;
        String path = "bg/night" + level.night() + "_nobtn.png";
        return Gdx.files.internal(path).exists() ? assets.tex(path) : null;
    }

    private static final float JUMP_LEN = 1.2f;
    private static final float CUT = 0.18f;
    private Texture noiseTex;
    private com.badlogic.gdx.graphics.Pixmap noisePix;
    private float noiseClock;

    private void refreshNoise() {
        if (noisePix == null) {
            noisePix = new com.badlogic.gdx.graphics.Pixmap(135, 240, com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
            noiseTex = new Texture(noisePix);
            noiseTex.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        }
        for (int y = 0; y < noisePix.getHeight(); y++) {
            float band = (y % 3 == 0) ? 0.55f : 1f;
            for (int x = 0; x < noisePix.getWidth(); x++) {
                float g = MathUtils.random() * band;
                noisePix.drawPixel(x, y, Color.rgba8888(g, g, g, 1f));
            }
        }
        noiseTex.draw(noisePix, 0, 0);
    }

    private void drawStatic(float alpha) {
        if (alpha <= 0) return;
        noiseClock -= Gdx.graphics.getDeltaTime();
        if (noiseTex == null || noiseClock <= 0) { refreshNoise(); noiseClock = 0.04f; }
        batch.setColor(1, 1, 1, alpha);
        batch.draw(noiseTex, 0, 0, W, H);
        batch.setColor(Color.WHITE);
    }

    private void drawJumpTex(float cx, float cy, float w, float h, float rot, float r, float g, float b, float a) {
        batch.setColor(r, g, b, a);
        batch.draw(jumpTex, cx - w / 2, cy - h / 2, w / 2, h / 2, w, h, 1, 1, rot,
                0, 0, jumpTex.getWidth(), jumpTex.getHeight(), false, false);
    }

    private int jumpFrame(float t) {
        if (t < 0.13f) return 0;
        if (t < 0.19f) return 1;
        if (t < 0.55f) return 2;
        int k = (int) ((t - 0.55f) / 0.07f);
        return k % 2 == 0 ? 1 : 2;
    }

    private float jumpLen() { return video != null ? video.length : JUMP_LEN; }

    private void drawVideoJumpscare() {
        float t = jumpTime;
        batch.setColor(0, 0, 0, 1);
        batch.draw(assets.white, 0, 0, W, H);
        float videoLen = videoFrames.length / VIDEO_FPS;
        if (t > jumpLen() - CUT) {
            drawStatic(0.85f * (1 - (t - (jumpLen() - CUT)) / CUT));
            batch.setColor(Color.WHITE);
            return;
        }
        int f = video.loop ? (int) (t * VIDEO_FPS) % videoFrames.length
                : Math.min(videoFrames.length - 1, (int) (t * VIDEO_FPS));
        Texture tex = videoFrames[f];
        float held = video.loop ? Math.max(0, t - 0.15f) : Math.max(0, t - videoLen);
        float scale = H * video.height / tex.getHeight() * (1f + (held > 0 ? 0.06f + 0.04f * Math.abs(MathUtils.sin(held * 30f)) : 0));
        float w = tex.getWidth() * scale, h = tex.getHeight() * scale;
        float shake = held > 0 ? (video.loop ? 10 : 18) : (f > videoFrames.length / 2 ? 5 : 0);
        float x = W / 2 - video.focus * w + MathUtils.random(-shake, shake);
        float y = (H - h) / 2 - 20 + MathUtils.random(-shake, shake);
        if (held > 0) {
            float split = 6 + MathUtils.random(0f, 8f);
            batch.setColor(1f, 0.1f, 0.1f, 0.5f);
            batch.draw(tex, x - split, y, w, h);
            batch.setColor(0.1f, 0.9f, 1f, 0.3f);
            batch.draw(tex, x + split, y, w, h);
        }
        batch.setColor(Color.WHITE);
        batch.draw(tex, x, y, w, h);
        if (held > 0 && held < 0.35f) {
            batch.setColor(1f, 0.05f, 0.05f, 0.45f * (1 - held / 0.35f));
            batch.draw(assets.white, 0, 0, W, H);
        }
        drawStatic(0.08f + (MathUtils.random() < 0.12f ? 0.2f : 0f));
        batch.setColor(Color.WHITE);
    }

    private void drawJumpscare() {
        if (video != null) { drawVideoJumpscare(); return; }
        float t = jumpTime;
        batch.setColor(0, 0, 0, Math.min(0.92f, 0.5f + t * 8));
        batch.draw(assets.white, 0, 0, W, H);
        if (t < 0.07f) { drawStatic(0.9f); return; }

        jumpTex = jumpFrames[jumpFrame(t)];
        float iw = jumpTex.getWidth(), ih = jumpTex.getHeight();
        float fit = Math.min(W / iw, H * 0.78f / ih);
        float lunge = MathUtils.clamp((t - 0.07f) / 0.16f, 0, 1);
        float ease = 1 - (1 - lunge) * (1 - lunge) * (1 - lunge);
        float chomp = jumpFrame(t) == 2 ? 0.05f : 0;
        float scale = fit * (0.35f + ease * 1.15f + chomp + Math.max(0, t - 0.25f) * 0.12f);
        float shake = lunge >= 1 ? 26 * (1 - Math.min(1, (t - 0.23f) / 1.3f)) + 6 : 10 * lunge;
        float cx = W / 2 + MathUtils.random(-shake, shake);
        float cy = H / 2 - 20 + MathUtils.random(-shake, shake);
        float rot = lunge >= 1 ? MathUtils.random(-5f, 5f) : 0;
        float w = iw * scale, h = ih * scale;
        float out = t > JUMP_LEN - CUT ? 0 : 1;

        if (out > 0) {
            if (lunge < 1) {
                for (int k = 3; k >= 1; k--) {
                    float sc = 1 - k * 0.12f;
                    drawJumpTex(cx, cy, w * sc, h * sc, 0, 1, 1, 1, 0.18f);
                }
            }
            float split = lunge >= 1 ? 6 + MathUtils.random(0f, 8f) : 0;
            if (split > 0) {
                drawJumpTex(cx - split, cy, w, h, rot, 1f, 0.1f, 0.1f, 0.55f);
                drawJumpTex(cx + split, cy, w, h, rot, 0.1f, 0.9f, 1f, 0.35f);
            }
            boolean flicker = lunge >= 1 && MathUtils.random() < 0.12f;
            if (flicker) drawJumpTex(cx, cy, w * 1.08f, h * 1.08f, rot, 1f, 0.25f, 0.25f, 1f);
            else drawJumpTex(cx, cy, w, h, rot, 1, 1, 1, 1);
            batch.setColor(Color.WHITE);
            float flash = Math.max(0, 0.5f - (t - 0.2f)) * 1.3f;
            if (flash > 0 && t > 0.2f) {
                batch.setColor(1f, 0.05f, 0.05f, Math.min(0.55f, flash));
                batch.draw(assets.white, 0, 0, W, H);
            }
            drawStatic(0.12f + (MathUtils.random() < 0.15f ? 0.25f : 0f));
        } else {
            drawStatic(0.85f * (1 - (t - (JUMP_LEN - CUT)) / CUT));
        }
        batch.setColor(Color.WHITE);
    }

    private void drawResult() {
        String tex = view == View.RESULT_WIN ? level.winScreen()
                : view == View.RESULT_TIMEUP ? level.timeUpScreen() : level.failScreen();
        float pop = Math.min(1f, resultTime / 0.25f);
        batch.setColor(1, 1, 1, pop);
        batch.draw(assets.tex(tex), 0, 0, W, H);
        batch.setColor(Color.WHITE);
        if (view == View.RESULT_WIN) {
            drawCheck();
            String sum = I18n.f("summary", BaseLevel.clock(finalSeconds), finalFails, finalScore);
            textShadow(sum, 0.42f, 0, 792, W, CENTER, Ui.GOLD);
        } else if (I18n.isEnglish()) {
        }
    }

    private void drawCheck() {
        Session s = game.session();
        BitmapFont hand = assets.hand;
        Color ink = new Color(0.10f, 0.13f, 0.2f, 1f);
        writeRotated(hand, s.profile.displayName(), level.checkUser, 1.0f, ink, 190);
        writeRotated(hand, I18n.f("chkScore", finalScore), level.checkScore, 0.8f, ink, 200);
        writeRotated(hand, dateFmt.format(new Date()), level.checkDate, 0.62f, ink, 90);
    }

    private void writeRotated(BitmapFont f, String s, float[] at, float scale, Color c, float width) {
        Matrix4 m = new Matrix4().translate(at[0], H - at[1], 0).rotate(0, 0, 1, -level.checkAngle);
        batch.setTransformMatrix(m);
        float old = f.getData().scaleX;
        f.getData().setScale(old * scale);
        f.setColor(c);
        f.draw(batch, s, -width / 2, f.getCapHeight() / 2, width, Align.center, false);
        f.setColor(Color.WHITE);
        f.getData().setScale(old);
        batch.setTransformMatrix(identity);
    }

    public void debugSolve(int upTo) { flow.debugSolve(upTo); }
    public void debugMistake() { startJumpscare(false); }
    public void debugTimeUp() { timeUp(); }
    public void debugFail() { showResult(View.RESULT_FAIL); }
    public void debugPause(boolean open) { if (open) openPause(); else closePause(); }
    public void debugHint() { askPuppet(); }
    public void debugUp() { flow.post(GameEvent.of(GameEvent.Type.UP)); }

    @Override
    public void dispose() {
        if (flow != null) flow.stop();
        game.audio.stop("musicbox");
        game.audio.setDuck(1f);
        if (noiseTex != null) noiseTex.dispose();
        if (noisePix != null) noisePix.dispose();
        super.dispose();
    }
}
