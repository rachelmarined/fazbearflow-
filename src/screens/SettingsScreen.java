package screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import fazbearflow.FazbearFlowGame;
import audio.AudioManager;
import core.I18n;
import core.Ui;
import data.PasswordUtil;
import data.Session;
import data.UserManager;
import ui.Modal;

import java.text.SimpleDateFormat;
import java.util.Date;

public class SettingsScreen extends BaseScreen {

    private enum Tab { DATA, AVATAR, AUDIO, LANG }

    public static final String[] AVATARS = {
            "n1/freddy", "n1/bonnie", "n1/chica", "n1/foxy", "n1/cupcake",
            "n2/toyfreddy", "n2/toybonnie", "n2/toychica", "n2/mangle", "n2/bb", "n2/puppet",
            "n3/nfreddy", "n3/nbonnie", "n3/nchica", "n3/nfoxy", "n3/plushtrap",
            "n4/ballora", "n4/baby", "n4/lolbit", "n4/bonnet", "n4/ennard", "n4/ffoxy",
            "n5/gfreddy", "n5/roxy", "n5/monty", "n5/chica", "n5/moon", "n5/sun"};

    private static final float CW = 460;

    private Tab tab = Tab.DATA;
    private final Table content = new Table();
    private final TabletFrame frame;
    private final TextButton backBtn;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    private String pickedAvatar;
    private final Texture ring, ringSel;

    public SettingsScreen(FazbearFlowGame game) {
        super(game);
        ring = ui.circle(64, new Color(0, 0, 0, 0.55f), new Color(0.49f, 0.95f, 0.35f, 0.25f));
        ringSel = ui.circle(64, new Color(0.12f, 0.2f, 0.12f, 0.9f), Ui.T_GREEN);
        content.top();
        frame = new TabletFrame(this, content, "settings", this::changeTab);
        backBtn = frame.back;
        pickedAvatar = game.session().profile.avatar;
        build();
    }

    private void changeTab(int dir) {
        Tab[] all = Tab.values();
        tab = all[(tab.ordinal() + dir + all.length) % all.length];
        build();
    }

    @Override protected String background() { return "bg/menu.png"; }

    @Override protected String music() { return game.session().prefs.menuTrack; }

    private Session s() { return game.session(); }

    private void build() {
        backBtn.setText("◀");
        String[] keys = {"tab.data", "tab.avatar", "tab.audio", "tab.lang"};
        frame.setName(tr(keys[tab.ordinal()]), tab.ordinal() + 1, keys.length);
        content.clear();
        frame.scroll.setScrollY(0);
        switch (tab) {
            case DATA: buildData(); break;
            case AVATAR: buildAvatar(); break;
            case AUDIO: buildAudio(); break;
            default: buildLang(); break;
        }
    }

    private Label lbl(String text, float scale, Color c) { return ui.label(text, scale, c); }

    private TextField passField() {
        TextField f = new TextField("", ui.gField);
        f.setPasswordMode(true);
        f.setPasswordCharacter('*');
        return f;
    }

    private void buildData() {
        Session s = s();
        Table t = content;
        t.defaults().left().width(CW - 40);
        t.add(lbl(tr("user") + "  " + s.profile.username, 0.5f, Ui.T_GREEN)).padTop(6).row();
        t.add(lbl(tr("registeredAt") + "  " + fmt.format(new Date(s.profile.registeredAt)), 0.42f, Ui.T_GREEN)).padTop(4).row();
        String last = s.profile.previousSession == 0 ? tr("firstSession") : fmt.format(new Date(s.profile.previousSession));
        t.add(lbl(tr("lastSession") + "  " + last, 0.42f, Ui.T_GREEN)).padTop(4).row();

        final Label msg = lbl("", 0.42f, Ui.T_GREEN_HI);
        msg.setWrap(true);
        msg.setAlignment(Align.center);

        t.add(lbl(tr("fullName"), 0.42f, Ui.T_GREEN_DIM)).padTop(10).row();
        final TextField name = new TextField(s.profile.fullName, ui.gField);
        Table nameRow = new Table();
        nameRow.add(name).width(CW - 180).height(38).padRight(8);
        nameRow.add(ui.button(tr("saveNick"), ui.gWine, () -> {
            click();
            String n = name.getText().trim();
            if (n.isEmpty()) { error(msg, "err.empty"); return; }
            synchronized (s) { s.profile.fullName = n; }
            s.saveProfile();
            ok(msg, "nameSaved");
        })).width(132).height(40);
        t.add(nameRow).row();

        t.add(lbl(tr("nickname"), 0.42f, Ui.T_GREEN_DIM)).padTop(6).row();
        final TextField nick = new TextField(s.profile.displayName(), ui.gField);
        nick.setMaxLength(16);
        Table nickRow = new Table();
        nickRow.add(nick).width(CW - 180).height(38).padRight(8);
        nickRow.add(ui.button(tr("saveNick"), ui.gWine, () -> {
            click();
            switch (UserManager.changeNickname(s, nick.getText())) {
                case OK: ok(msg, "nickSaved"); break;
                case EMPTY: error(msg, "err.empty"); break;
                case INVALID: error(msg, "err.badNick"); break;
                case TAKEN: error(msg, "err.nickTaken"); break;
                default: error(msg, "err.io"); break;
            }
        })).width(132).height(40);
        t.add(nickRow).row();

        t.add(lbl(tr("changePass"), 0.5f, Ui.T_GREEN_HI)).padTop(16).row();
        t.add(lbl(tr("currentPass"), 0.4f, Ui.T_GREEN_DIM)).padTop(4).row();
        final TextField cur = passField();
        t.add(cur).height(38).row();
        t.add(lbl(tr("newPass"), 0.4f, Ui.T_GREEN_DIM)).padTop(4).row();
        final TextField np = passField();
        t.add(np).height(38).row();
        t.add(lbl(tr("confirm"), 0.4f, Ui.T_GREEN_DIM)).padTop(4).row();
        final TextField cf = passField();
        t.add(cf).height(38).row();

        Table checks = new Table();
        checks.setBackground(ui.rowDark);
        checks.pad(6, 10, 6, 10);
        checks.left();
        final Label[] c = new Label[6];
        String[] reqKeys = {"req.len", "req.upper", "req.lower", "req.digit", "req.symbol", "req.match"};
        int[] order = {0, 1, 2, 3, 5, 4};
        com.badlogic.gdx.graphics.g2d.GlyphLayout gl = new com.badlogic.gdx.graphics.g2d.GlyphLayout();
        float[] colMax = new float[2];
        for (int k = 0; k < order.length; k++) {
            gl.setText(ui.font(1f), I18n.t(reqKeys[order[k]]));
            colMax[k % 2] = Math.max(colMax[k % 2], gl.width);
        }
        final float inner = CW - 40 - 2 * 26, gap = 18;
        float sc = Math.min(0.5f, (inner - gap) / (colMax[0] + colMax[1]) * 0.94f);
        sc = (float) Math.floor(sc * 100) / 100f;
        float leftW = colMax[0] * sc + (inner - gap - (colMax[0] + colMax[1]) * sc) / 2f;
        float[] colW = {leftW + gap, inner - leftW - gap};
        for (int i = 0; i < c.length; i++) c[i] = lbl("", sc, Ui.T_GREEN);
        final Image[] box = new Image[6];
        for (int i = 0; i < box.length; i++) box[i] = new Image(ui.checkOff);
        for (int k = 0; k < order.length; k++) {
            checks.add(box[order[k]]).size(18).padRight(8);
            checks.add(c[order[k]]).width(colW[k % 2]).height(24).left();
            if (k % 2 == 1) checks.row();
        }
        Runnable upd = () -> {
            String p = np.getText();
            boolean[] okv = {PasswordUtil.hasLength(p), PasswordUtil.hasUpper(p), PasswordUtil.hasLower(p),
                    PasswordUtil.hasDigit(p), PasswordUtil.hasSymbol(p), !p.isEmpty() && p.equals(cf.getText())};
            String[] k = {"req.len", "req.upper", "req.lower", "req.digit", "req.symbol", "req.match"};
            for (int i = 0; i < c.length; i++) {
                c[i].setText(I18n.t(k[i]));
                c[i].setColor(okv[i] ? Ui.T_GREEN_HI : new Color(1f, 0.5f, 0.5f, 1f));
                box[i].setDrawable(okv[i] ? ui.checkOn : ui.checkOff);
                box[i].setColor(okv[i] ? Ui.T_GREEN : new Color(1f, 0.5f, 0.5f, 1f));
            }
        };
        TextField.TextFieldListener l = (f, ch) -> upd.run();
        np.setTextFieldListener(l);
        cf.setTextFieldListener(l);
        upd.run();
        t.add(checks).width(CW - 20).padTop(4).row();

        final TextButton show = ui.button(tr("showPass"), ui.gGhost, null);
        show.addListener(new ClickListener() {
            @Override public void clicked(InputEvent e, float x, float y) {
                click();
                boolean hidden = np.isPasswordMode();
                cur.setPasswordMode(!hidden); np.setPasswordMode(!hidden); cf.setPasswordMode(!hidden);
                show.setText(hidden ? tr("hidePass") : tr("showPass"));
            }
        });
        Table row = new Table();
        row.add(show).width(210).height(42).padRight(10);
        row.add(ui.button(tr("changePass"), ui.gGhost, () -> {
            click();
            UserManager.PasswordResult r = UserManager.changePassword(s, cur.getText(), np.getText(), cf.getText());
            switch (r) {
                case OK: cur.setText(""); np.setText(""); cf.setText(""); upd.run(); ok(msg, "passChanged"); break;
                case EMPTY_FIELDS: error(msg, "err.empty"); break;
                case WRONG_CURRENT: error(msg, "err.wrongCurrent"); break;
                case WEAK_PASSWORD: error(msg, "err.weak"); break;
                case PASSWORD_MISMATCH: error(msg, "err.mismatch"); break;
                default: error(msg, "err.io"); break;
            }
        })).width(220).height(42);
        t.add(row).padTop(6).center().row();
        t.add(msg).padTop(6).height(30).row();

        TextButton del = ui.button(tr("deleteAccount"), ui.gGhost, () -> {
            click();
            new Modal(ui, tr("confirmDeleteAcc"), tr("yes"), () ->
                    new Modal(ui, tr("confirmDeleteAcc2"), tr("yes"), this::deleteAccount, tr("no"), null).show(stage),
                    tr("no"), null).show(stage);
        });
        del.getLabel().setColor(Ui.RED);
        t.add(del).width(240).height(38).padTop(4).center().row();
    }

    private void deleteAccount() {
        String user = s().username();
        game.logout();
        UserManager.deleteAccount(user);
        game.messages.push(tr("accountDeleted"));
        game.nav.reset(new TitleScreen(game));
    }

    private void ok(Label msg, String key) {
        game.audio.play("connect");
        msg.setColor(Ui.T_GREEN_HI);
        msg.setText(tr(key));
    }

    private void error(Label msg, String key) {
        game.audio.play("fail");
        msg.setColor(Ui.RED);
        msg.setText(tr(key));
    }

    private void buildAvatar() {
        Table t = content;
        t.add(lbl(tr("pickAvatar"), 0.55f, Ui.T_GREEN_HI)).padTop(4).row();
        Stack prev = new Stack();
        prev.add(new Image(new TextureRegionDrawable(ui.circle(128, new Color(0, 0, 0, 0.6f), Ui.T_GREEN))));
        Image big = new Image(assets.avatar(pickedAvatar));
        Container<Image> bc = new Container<>(big).size(104, 104);
        prev.add(bc);
        Table top = new Table();
        top.add(prev).size(128, 128).padRight(16);
        Table info = new Table();
        info.add(lbl(tr("preview"), 0.45f, Ui.T_GREEN_DIM)).left().row();
        info.add(lbl(pickedAvatar.substring(pickedAvatar.indexOf('/') + 1).toUpperCase(), 0.6f, Ui.T_GREEN)).left().row();
        top.add(info).left();
        t.add(top).padTop(8).row();

        Table grid = new Table();
        int cols = 6;
        for (int i = 0; i < AVATARS.length; i++) {
            final String key = AVATARS[i];
            Stack cell = new Stack();
            cell.add(new Image(key.equals(pickedAvatar) ? ringSel : ring));
            Container<Image> ic = new Container<>(new Image(assets.avatar(key))).size(52, 52);
            cell.add(ic);
            cell.addListener(new ClickListener() {
                @Override public void clicked(InputEvent e, float x, float y) { click(); pickedAvatar = key; build(); }
            });
            grid.add(cell).size(64, 64).pad(4);
            if (i % cols == cols - 1) grid.row();
        }
        t.add(grid).padTop(10).row();
        boolean changed = !pickedAvatar.equals(s().profile.avatar);
        TextButton conf = ui.button(tr("confirmAvatar"), changed ? ui.gWineOn : ui.gWine, () -> {
            click();
            Session s = s();
            synchronized (s) { s.profile.avatar = pickedAvatar; }
            s.saveProfile();
            game.messages.push(tr("avatarSaved"));
            build();
        });
        t.add(conf).width(300).height(52).padTop(14).row();
    }

    private void buildAudio() {
        Session s = s();
        Table t = content;
        t.add(lbl(tr("music"), 0.5f, Ui.T_GREEN_DIM)).colspan(4).left().padTop(4).row();
        final Label mv = lbl("", 0.45f, Ui.T_GREEN);
        Slider music = new Slider(0, 1, 0.05f, false, ui.sliderConsole);
        music.setValue(s.prefs.musicVolume);
        mv.setText(Math.round(s.prefs.musicVolume * 100) + "%");
        music.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                synchronized (s) { s.prefs.musicVolume = music.getValue(); }
                mv.setText(Math.round(music.getValue() * 100) + "%");
                game.applyAudioPrefs();
                game.markDirty();
            }
        });
        t.add(music).colspan(3).width(340).height(30).left();
        t.add(mv).width(60).row();

        t.add(lbl(tr("sfx"), 0.5f, Ui.T_GREEN_DIM)).colspan(4).left().padTop(10).row();
        final Label sv = lbl(Math.round(s.prefs.sfxVolume * 100) + "%", 0.45f, Ui.T_GREEN);
        Slider sfx = new Slider(0, 1, 0.05f, false, ui.sliderConsole);
        sfx.setValue(s.prefs.sfxVolume);
        sfx.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent e, Actor a) {
                synchronized (s) { s.prefs.sfxVolume = sfx.getValue(); }
                sv.setText(Math.round(sfx.getValue() * 100) + "%");
                game.applyAudioPrefs();
                game.markDirty();
            }
        });
        t.add(sfx).colspan(3).width(340).height(30).left();
        t.add(sv).width(60).row();

        Table toggles = new Table();
        toggles.add(ui.button((s.prefs.muted ? "✓ " : "✗ ") + tr("mute"), s.prefs.muted ? ui.gWineOn : ui.gWine, () -> {
            synchronized (s) { s.prefs.muted = !s.prefs.muted; }
            game.applyAudioPrefs();
            s.savePrefs();
            click();
            build();
        })).width(200).height(48).pad(6);
        toggles.add(ui.button(s.prefs.musicEnabled ? tr("musicOn") : tr("musicOff"),
                s.prefs.musicEnabled ? ui.gWine : ui.gWineOn, () -> {
            synchronized (s) { s.prefs.musicEnabled = !s.prefs.musicEnabled; }
            game.applyAudioPrefs();
            s.savePrefs();
            click();
            build();
        })).width(230).height(48).pad(6);
        t.add(toggles).colspan(4).padTop(18).row();

        t.add(lbl(tr("tracks"), 0.45f, Ui.T_GREEN_HI)).colspan(4).left().padTop(18).padBottom(6).row();
        for (String track : AudioManager.MENU_TRACKS) {
            final String trk = track;
            int night = unlockNight(track);
            if (night > 0 && !nightWon(s, night)) {
                t.add(lbl(I18n.t("track." + track), 0.45f, Ui.T_GREEN_DIM)).width(190).left();
                t.add(lbl(I18n.f("trackLocked", night), 0.4f, Ui.T_GREEN_DIM)).colspan(3).width(248).left().padLeft(6).height(46).row();
                continue;
            }
            t.add(lbl(I18n.t("track." + track), 0.45f, Ui.T_GREEN)).width(190).left();
            t.add(ui.button(tr("menuShort"), track.equals(s.prefs.menuTrack) ? ui.gWineOn : ui.gWine, () -> {
                click();
                synchronized (s) { s.prefs.menuTrack = trk; }
                s.savePrefs();
                game.audio.music(trk);
                build();
            })).width(90).height(40).pad(3);
            t.add(ui.button(tr("mapShort"), track.equals(s.prefs.mapTrack) ? ui.gWineOn : ui.gWine, () -> {
                click();
                synchronized (s) { s.prefs.mapTrack = trk; }
                s.savePrefs();
                build();
            })).width(90).height(40).pad(3);
            t.add(ui.button("▶", ui.gWine, () -> game.audio.preview(trk))).width(56).height(40).pad(3).row();
        }
    }

    private void buildLang() {
        Session s = s();
        Table t = content;
        t.add(lbl(tr("pickLang"), 0.6f, Ui.T_GREEN_HI)).padTop(20).padBottom(24).row();
        String[][] langs = {{"es", "ESPAÑOL"}, {"en", "ENGLISH"}};
        for (String[] lg : langs) {
            final String code = lg[0];
            boolean sel = code.equals(I18n.language());
            t.add(ui.button((sel ? "✓ " : "") + lg[1], sel ? ui.gWineOn : ui.gWineBig, () -> {
                click();
                synchronized (s) { s.prefs.language = code; }
                I18n.setLanguage(code);
                s.savePrefs();
                game.messages.push(tr("langSaved"));
                build();
            })).width(320).height(64).pad(8).row();
        }
    }

    public void debugTab(int i) { tab = Tab.values()[i]; build(); }

    @Override
    protected void drawBehind(float delta) { frame.drawBehind(); }

    @Override
    protected void drawFront(float delta) { frame.drawFront(); }

    private static final String[] NIGHT_TRACKS = {"bite", "alone", "sleep", "solong", "fnafsong"};

    private static int unlockNight(String track) {
        for (int i = 0; i < NIGHT_TRACKS.length; i++) if (NIGHT_TRACKS[i].equals(track)) return i + 1;
        return 0;
    }

    private static boolean nightWon(Session s, int night) {
        synchronized (s) {
            for (data.HistoryEntry h : s.stats.history) if (h.won && h.night == night) return true;
        }
        for (data.SaveSlot sl : s.loadSlots()) if (sl != null && sl.completed[night - 1]) return true;
        data.SaveSlot cur = s.slot();
        return cur != null && cur.completed[night - 1];
    }
}
