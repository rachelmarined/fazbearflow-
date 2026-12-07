package dev;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.ScreenUtils;
import fazbearflow.FazbearFlowGame;
import core.I18n;
import data.FileManager;
import data.SaveSlot;
import data.Session;
import data.UserManager;
import data.UserProfile;
import levels.LevelFactory;
import screens.*;

import java.util.ArrayList;
import java.util.List;

public class DevDriver {

    private interface Step { void run(); }

    private final FazbearFlowGame game;
    private final String dir;
    private final List<Object[]> steps = new ArrayList<>();
    private float wait = 1.2f;
    private int index;

    public DevDriver(FazbearFlowGame game, String dir) {
        this.game = game;
        this.dir = dir;
        String only = System.getProperty("fazbear.only", "");
        shot("01_title");
        act(0.5f, () -> game.nav.push(new LoginScreen(game, "tester")));
        shot("02_login");
        act(0.3f, () -> { I18n.setLanguage("en"); game.nav.replace(new LoginScreen(game, "tester")); });
        shot("02b_login_en");
        act(0.1f, () -> I18n.setLanguage("es"));
        act(0.5f, () -> game.nav.replace(new RegisterScreen(game)));
        shot("03_register");
        act(0.3f, () -> { I18n.setLanguage("en"); game.nav.replace(new RegisterScreen(game)); });
        shot("03b_register_en");
        act(0.3f, () -> game.nav.replace(new TitleScreen(game)));
        shot("01b_title_en");
        act(0.1f, () -> I18n.setLanguage("es"));
        act(0.3f, () -> {
            if (!UserManager.exists("tester")) UserManager.register("tester", "Tester Fazbear", "Freddy#2026", "Freddy#2026");
            Session s = UserManager.openSession("tester");
            game.login(s);
            game.nav.reset(new MainMenuScreen(game));
        });
        shot("04_menu");
        act(0.4f, () -> game.nav.push(new PlayMenuScreen(game)));
        shot("05_play");
        act(0.4f, () -> {
            Session s = game.session();
            SaveSlot slot = s.loadSlots()[0];
            if (slot == null) slot = s.createSlot(1);
            slot.unlockedLevel = 3; slot.revealedLevel = 2; slot.completed[0] = true; slot.bestScores[0] = 1180; slot.stars[0] = 3;
            s.setSlot(slot);
            game.nav.push(new MapScreen(game));
        });
        shot("06_map");
        waitShot(1.5f, "06b_map");
        waitShot(3.5f, "06c_map");
        for (int n = 1; n <= 5; n++) {
            if (!only.isEmpty() && !only.contains(String.valueOf(n))) continue;
            final int night = n;
            act(0.3f, () -> game.nav.push(new GameScreen(game, LevelFactory.create(night))));
            shot("n" + n + "_a_start");
            act(0.2f, () -> gs().debugHint());
            waitShot(0.2f, "n" + n + "_b0_rise");
            waitShot(0.25f, "n" + n + "_b1_rise");
            shot("n" + n + "_b_hint");
            act(0.1f, () -> gs().debugSolve(LevelFactory.create(night).pairs().size() - 2));
            shot("n" + n + "_c_partial");
            act(0.1f, () -> gs().debugMistake());
            waitShot(0.12f, "n" + n + "_d0_jump");
            waitShot(0.16f, "n" + n + "_d1_jump");
            waitShot(0.45f, "n" + n + "_d2_jump");
            act(1.2f, () -> gs().debugPause(true));
            shot("n" + n + "_e_pause");
            act(0.1f, () -> { gs().debugPause(false); gs().debugSolve(99); });
            waitShot(0.8f, "n" + n + "_f_win");
            if (n > 1) {
                act(0.1f, () -> game.nav.replace(new GameScreen(game, LevelFactory.create(night))));
                act(0.5f, () -> gs().debugTimeUp());
                waitShot(0.6f, "n" + n + "_g_timeup");
                act(0.1f, () -> gs().debugFail());
                waitShot(0.6f, "n" + n + "_h_fail");
            }
            act(0.1f, () -> game.nav.pop());
        }
        act(0.5f, () -> {});
        shot("99_map_after");
        act(0.2f, () -> game.nav.reset(new MainMenuScreen(game)));
        act(0.4f, () -> game.nav.push(new SettingsScreen(game)));
        shot("s1_data");
        act(0.3f, () -> { I18n.setLanguage("en"); game.nav.replace(new SettingsScreen(game)); });
        shot("s1b_data_en");
        act(0.3f, () -> { I18n.setLanguage("es"); game.nav.replace(new SettingsScreen(game)); });
        for (int i = 1; i < 4; i++) { final int k = i; act(0.2f, () -> ((SettingsScreen) game.getScreen()).debugTab(k)); shot("s" + (k + 1) + "_tab"); }
        act(0.1f, () -> {
            String[] names = {"mike_s", "jeremy_f", "vanessa", "gregory", "fritz"};
            int[] pts = {2400, 900, 5100, 300, 1500};
            String[] av = {"n1/foxy", "n2/toychica", "n5/roxy", "n5/gfreddy", "n3/nchica"};
            for (int i = 0; i < names.length; i++) {
                if (!UserManager.exists(names[i])) UserManager.register(names[i], names[i], "Freddy#2026", "Freddy#2026");
                UserProfile p = FileManager.read(
                        FileManager.profileFile(names[i]), UserProfile.class);
                p.generalScore = pts[i]; p.avatar = av[i];
                FileManager.write(FileManager.profileFile(names[i]), p);
            }
        });
        act(0.2f, () -> game.nav.replace(new StatsScreen(game)));
        shot("t1_mine");
        for (int i = 1; i < 3; i++) { final int k = i; act(0.2f, () -> ((StatsScreen) game.getScreen()).debugTab(k)); shot("t" + (k + 1) + "_tab"); }
        act(0.2f, () -> { I18n.setLanguage("en"); ((StatsScreen) game.getScreen()).debugTab(0); });
        shot("t4_mine_en");
        act(0.2f, () -> I18n.setLanguage("es"));
        act(0.2f, () -> Gdx.app.exit());
    }

    private GameScreen gs() { return (GameScreen) game.getScreen(); }

    private void act(float delay, Step s) { steps.add(new Object[]{delay, s, null}); }

    private void shot(String name) { steps.add(new Object[]{1.0f, null, name}); }

    private void waitShot(float delay, String name) { steps.add(new Object[]{delay, null, name}); }

    public void afterRender(float delta) {
        if (index >= steps.size()) return;
        wait -= delta;
        if (wait > 0) return;
        Object[] st = steps.get(index++);
        try {
            if (st[1] != null) ((Step) st[1]).run();
            if (st[2] != null) capture((String) st[2]);
        } catch (Exception e) {
            e.printStackTrace();
        }
        wait = index < steps.size() ? (Float) steps.get(index)[0] : 0;
    }

    private void capture(String name) {
        int w = Gdx.graphics.getBackBufferWidth(), h = Gdx.graphics.getBackBufferHeight();
        Pixmap pm = Pixmap.createFromFrameBuffer(0, 0, w, h);
        Pixmap flipped = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        for (int y = 0; y < h; y++) flipped.drawPixmap(pm, 0, y, w, 1, 0, h - y - 1, w, 1);
        FileHandle fh = Gdx.files.absolute(dir + "/" + name + ".png");
        PixmapIO.writePNG(fh, flipped);
        pm.dispose();
        flipped.dispose();
        System.out.println("[shot] " + fh.path());
    }
}
