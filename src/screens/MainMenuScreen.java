package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import fazbearflow.FazbearFlowGame;
import core.Ui;
import data.Session;

public class MainMenuScreen extends BaseScreen {

    private static final float TAB_X = -27, TAB_Y = 376, TAB_S = 594;
    private static final float SCR_X = 151, SCR_Y = 538, SCR_W = 347, SCR_H = 317;
    private static final float ITEM_TOP = 566, ITEM_STEP = 52, ITEM_H = 46;

    private final TextButton[] items = new TextButton[5];
    private static final String[] KEYS = {"play", "settings", "stats", "logout", "exit"};
    private final Texture ring;
    private final GlyphLayout layout = new GlyphLayout();

    public MainMenuScreen(FazbearFlowGame game) {
        super(game);
        ring = ui.circle(128, new Color(0x2A0C17ff), new Color(0xD86A8Fff));
        Runnable[] actions = {
                () -> { click(); game.nav.push(new PlayMenuScreen(game)); },
                () -> { click(); game.nav.push(new SettingsScreen(game)); },
                () -> { click(); game.nav.push(new StatsScreen(game)); },
                () -> { click(); doLogout(); },
                () -> { game.logout(); Gdx.app.exit(); }};
        for (int i = 0; i < items.length; i++) {
            items[i] = place(ui.button("", ui.tabletText, actions[i]), SCR_X, ITEM_TOP + i * ITEM_STEP, SCR_W, ITEM_H);
        }
        refresh();
    }

    private void refresh() {
        BitmapFont f = ui.tabletText.font;
        float widest = 0;
        for (int i = 0; i < items.length; i++) {
            items[i].setText(tr(KEYS[i]));
            layout.setText(f, tr(KEYS[i]));
            widest = Math.max(widest, layout.width);
        }
        float k = Math.min(1f, (SCR_W - 30) / widest);
        for (TextButton b : items) b.getLabel().setFontScale(k);
    }

    private void doLogout() {
        game.logout();
        game.nav.reset(new TitleScreen(game));
    }

    @Override protected String background() { return "bg/menu.png"; }

    @Override protected String music() {
        Session s = game.session();
        return s == null ? "menu" : s.prefs.menuTrack;
    }

    @Override protected void onShow() { refresh(); }

    @Override protected void onBack() { }

    @Override
    protected void drawBehind(float delta) {
        plate(0, 0, W, 54, new Color(22 / 255f, 11 / 255f, 10 / 255f, 1f));
        text(tr("menu"), 2.0f, 0, 22, W, CENTER, Color.WHITE);

        ui.panelPink.draw(batch, 18, H - 137 - 232, 502, 232);
        Session s = game.session();
        if (s != null) {
            drawTex(ring, 42, 163, 96, 96);
            drawTex(assets.avatar(s.profile.avatar), 48, 169, 84, 84);
            String welcome = tr("welcome").replace(",", "");
            text(welcome, 1.1f, 148, 183, 270, CENTER, Color.WHITE);
            text(s.profile.displayName(), 0.75f, 148, 238, 270, CENTER, Color.WHITE);
            text(s.profile.fullName, 0.4f, 148, 278, 270, CENTER, new Color(1, 1, 1, 0.55f));
            text(tr("generalScore") + ": " + s.profile.generalScore, 0.6f, 148, 334, 270, CENTER, Ui.SKETCH_GOLD);
        }

        drawTex(assets.tex("ui/tablet.png"), TAB_X, TAB_Y, TAB_S, TAB_S);
        float glow = 0.05f + 0.025f * (float) Math.sin(time * 3);
        plate(SCR_X, SCR_Y, SCR_W, SCR_H, new Color(0.3f, 0.9f, 0.2f, glow));
    }

    @Override
    protected void drawFront(float delta) {
        Color line = new Color(0, 0, 0, 0.22f);
        for (float y = SCR_Y; y < SCR_Y + SCR_H; y += 4) plate(SCR_X, y, SCR_W, 1.5f, line);
        float scan = (time * 60) % SCR_H;
        plate(SCR_X, SCR_Y + scan, SCR_W, 10, new Color(0.5f, 1f, 0.4f, 0.05f));
    }
}
