package screens;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import core.Ui;

import java.util.function.IntConsumer;

class TabletFrame {

    static final float X = 19, Y = 241, W = 502, H = 459;
    private static final float TAB_X = -239, TAB_Y = 7, TAB_S = 860;
    private static final float ZOOM = 0.35f, LOAD = 0.45f, FADE = 0.12f;

    private final BaseScreen screen;
    private final String titleKey;
    private final Label name;
    final TextButton back;
    final ScrollPane scroll;

    TabletFrame(BaseScreen screen, Table content, String titleKey, IntConsumer onArrow) {
        this.screen = screen;
        this.titleKey = titleKey;
        Ui ui = screen.ui;
        back = screen.place(ui.button("◀", ui.gWine, () -> { screen.click(); screen.game.nav.pop(); }), X + 8, Y + 8, 50, 38);
        screen.place(ui.button("<", ui.tabletText, () -> { screen.click(); onArrow.accept(-1); }), X + 40, Y + 56, 54, 40);
        screen.place(ui.button(">", ui.tabletText, () -> { screen.click(); onArrow.accept(1); }), X + W - 94, Y + 56, 54, 40);
        name = screen.place(ui.label("", 0.6f, Ui.T_GREEN_HI), X + 100, Y + 56, W - 200, 40);
        name.setAlignment(Align.center);
        ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle();
        TextureRegionDrawable knob = new TextureRegionDrawable(screen.assets.white);
        knob.setMinWidth(6);
        style.vScrollKnob = knob.tint(Ui.T_GREEN_DIM);
        scroll = screen.place(new ScrollPane(content, style), X + 8, Y + 106, W - 16, H - 114);
        scroll.setFlickScroll(false);
        scroll.setFadeScrollBars(false);
        scroll.setScrollingDisabled(true, false);
        screen.stage.setScrollFocus(scroll);
    }

    void setName(String tabTitle, int index, int count) {
        name.setText(tabTitle + "   " + index + "/" + count);
    }

    void drawBehind() {
        float time = screen.time;
        float k = Math.min(1f, time / ZOOM);
        k = 1f - (1f - k) * (1f - k) * (1f - k);
        float s = 594 + (TAB_S - 594) * k;
        screen.drawTex(screen.assets.tex("ui/tablet.png"), -27 + (TAB_X + 27) * k, 376 + (TAB_Y - 376) * k, s, s);
        screen.stage.getRoot().getColor().a = Math.max(0f, Math.min(1f, (time - ZOOM - LOAD) / FADE));
        if (k < 1f) return;
        screen.plate(X, Y, W, H, new Color(0.02f, 0.06f, 0.02f, 0.92f));
        float glow = 0.05f + 0.025f * (float) Math.sin(time * 3);
        screen.plate(X, Y, W, H, new Color(0.3f, 0.9f, 0.2f, glow));
        if (time < ZOOM + LOAD) {
            float p = (time - ZOOM) / LOAD;
            String dots = "...".substring(0, 1 + (int) (time * 6) % 3);
            screen.text(BaseScreen.tr("loading") + dots, 0.7f, X, Y + H / 2f - 40, W, Align.center, Ui.T_GREEN);
            float bw = W - 160;
            screen.plate(X + 80, Y + H / 2f + 10, bw, 14, new Color(0.49f, 0.95f, 0.35f, 0.2f));
            screen.plate(X + 80, Y + H / 2f + 10, bw * p, 14, Ui.T_GREEN);
            return;
        }
        String title = BaseScreen.tr(titleKey);
        float sc = Math.min(0.9f, (W - 140) / new GlyphLayout(screen.ui.font(1f), title).width);
        screen.text(title, sc, X, Y + 16, W, Align.center, Ui.T_GREEN);
        screen.plate(X + 12, Y + 101, W - 24, 2, new Color(0.49f, 0.95f, 0.35f, 0.4f));
    }

    void drawFront() {
        if (screen.time < ZOOM) return;
        Color line = new Color(0, 0, 0, 0.12f);
        for (float y = Y; y < Y + H; y += 4) screen.plate(X, y, W, 1.5f, line);
        float scan = (screen.time * 60) % H;
        screen.plate(X, Y + scan, W, 10, new Color(0.5f, 1f, 0.4f, 0.04f));
    }
}
