package core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Ui implements Disposable {

    public static final Color LILAC = new Color(0xB9B4FFff);
    public static final Color CYAN = new Color(0x9FE3FFff);
    public static final Color PINK = new Color(0xFF5FB8ff);
    public static final Color PANEL = new Color(0x5E4C6Edd);
    public static final Color DARK = new Color(0x0B0912ff);
    public static final Color FIELD = new Color(0x2B2233ee);
    public static final Color GOLD = new Color(0xF5C542ff);
    public static final Color RED = new Color(0xFF4A4Aff);
    public static final Color GREEN = new Color(0x6CFF8Cff);

    private final List<Texture> owned = new ArrayList<>();
    private final Map<Float, BitmapFont> fonts = new HashMap<>();

    public final TextButton.TextButtonStyle button, buttonSmall, buttonPink, ghost;
    public final TextField.TextFieldStyle field;
    public final Drawable panel, panelDark, panelPink, fieldBg, dim, white;
    public final TextButton.TextButtonStyle tabletText;
    public static final Color TABLET_GREEN = new Color(80 / 255f, 163 / 255f, 46 / 255f, 1f);
    public static final Color ROSE = new Color(0xFFB8CCff);
    public static final Color ROSE_DIM = new Color(0xE290ABff);
    public static final Color WINE = new Color(0x2A0C17f0);
    public final TextButton.TextButtonStyle wine, wineOn, wineBig;
    public final Drawable rowWine, rowWineHi;
    public final TextField.TextFieldStyle fieldWine;
    public final Slider.SliderStyle sliderWine;
    public static final Color T_GREEN = new Color(0x7CF25Aff);
    public static final Color T_GREEN_DIM = new Color(0x58C23Eff);
    public static final Color T_GREEN_HI = new Color(0xC6FFB0ff);
    public final TextButton.TextButtonStyle gWine, gWineOn, gWineBig, gGhost;

    public final Drawable panelConsole, rowConsole, rowConsoleHi, rowDark;
    public final Slider.SliderStyle sliderConsole;
    public final TextureRegionDrawable checkOn, checkOff;
    public final TextButton.TextButtonStyle sketch, sketchBig;
    public final TextButton.TextButtonStyle purple, purpleOn;
    public final TextField.TextFieldStyle gField;
    public static final Color SKETCH_GOLD = new Color(229 / 255f, 182 / 255f, 105 / 255f, 1f);
    public final Slider.SliderStyle slider;

    public Ui() {
        panel = nine(roundRect(64, 64, 22, PANEL, null, 0), 24);
        panelDark = nine(roundRect(64, 64, 18, new Color(0x0d0a14e6), LILAC, 3), 22);
        panelPink = nine(roundRect(64, 64, 22, new Color(0.365f, 0.155f, 0.23f, 0.64f), null, 0), 24);
        fieldBg = nine(roundRect(48, 40, 14, FIELD, null, 0), 16);
        dim = new TextureRegionDrawable(new TextureRegion(solid(new Color(0, 0, 0, 0.72f)))) ;
        white = new TextureRegionDrawable(new TextureRegion(solid(Color.WHITE)));

        button = pill2(font(0.62f), WINE, new Color(0xC2667Fff), new Color(0x6E2440ff));
        buttonSmall = pill2(font(0.5f), WINE, new Color(0xC2667Fff), new Color(0x6E2440ff));
        buttonPink = pill2(font(0.62f), new Color(0x8E2C52ff), new Color(0xFFC2D4ff), new Color(0xD86A8Fff));
        ghost = new TextButton.TextButtonStyle();
        ghost.font = font(0.5f);
        ghost.fontColor = Color.WHITE;
        ghost.downFontColor = PINK;
        ghost.up = nine(roundRect(48, 32, 14, new Color(0x4A1F3Aee), null, 0), 15);
        ghost.over = nine(roundRect(48, 32, 14, new Color(0x5E2A4Aee), new Color(0xC2667Fff), 1), 15);

        tabletText = new TextButton.TextButtonStyle();
        tabletText.font = font(0.95f);
        tabletText.fontColor = TABLET_GREEN;
        tabletText.overFontColor = new Color(0.62f, 1f, 0.45f, 1f);
        tabletText.downFontColor = Color.WHITE;

        wine = pill2(font(0.5f), WINE, new Color(0xC2667Fff), new Color(0x6E2440ff));
        wineBig = pill2(font(0.62f), WINE, new Color(0xC2667Fff), new Color(0x6E2440ff));
        wineOn = pill2(font(0.5f), new Color(0x8E2C52ff), new Color(0xFFC2D4ff), new Color(0xD86A8Fff));
        Color cFill = new Color(0x111316f0), cTop = new Color(0x9AA1A9ff), cBot = new Color(0x464C54ff);
        gWine = green(pill3(font(0.5f), cFill, cTop, cBot));
        gWineBig = green(pill3(font(0.62f), cFill, cTop, cBot));
        gWineOn = green(pill3(font(0.5f), new Color(0x3A4048ff), new Color(0xE8ECEFff), new Color(0x9AA1A9ff)));
        panelConsole = nine(roundRect(64, 64, 22, new Color(0.055f, 0.06f, 0.07f, 0.84f), new Color(0x5B6169ff), 2), 24);
        rowConsole = nine(roundRect(48, 40, 14, new Color(0x1B1E22e6), null, 0), 16);
        rowConsoleHi = nine(roundRect(48, 40, 14, new Color(0x2E3A2Ef0), T_GREEN, 2), 16);
        rowDark = nine(roundRect(48, 40, 14, new Color(0x0B0912f0), new Color(0x5E4C6Eff), 2), 16);
        sliderConsole = new Slider.SliderStyle();
        sliderConsole.background = nine(roundRect(32, 10, 5, new Color(0x16181Bff), new Color(0x5B6169ff), 1), 6);
        sliderConsole.knob = new TextureRegionDrawable(new TextureRegion(circle(22, T_GREEN, Color.WHITE)));
        sliderConsole.knobBefore = nine(roundRect(32, 10, 5, T_GREEN_DIM, null, 0), 6);
        checkOn = new TextureRegionDrawable(new TextureRegion(checkTex(true)));
        checkOff = new TextureRegionDrawable(new TextureRegion(checkTex(false)));
        sketch = pill3(font(0.5f), new Color(0x08060Cff), new Color(0xB18CFFff), new Color(0x8FE3F5ff));
        sketchBig = pill3(font(0.78f), new Color(0x08060Cff), new Color(0xB18CFFff), new Color(0x8FE3F5ff));
        purple = pill3(font(0.55f), new Color(0x2A2236f2), new Color(0x9D8ABFff), new Color(0x4F4166ff));
        purpleOn = pill3(font(0.55f), new Color(0x5B4688ff), new Color(0xE2D6FFff), new Color(0x9D8ABFff));
        rowWine = nine(roundRect(48, 40, 14, new Color(0x2A0C17c8), null, 0), 16);
        rowWineHi = nine(roundRect(48, 40, 14, new Color(0x8E2C52e0), ROSE, 2), 16);

        gGhost = new TextButton.TextButtonStyle(gWine);
        gGhost.font = font(0.5f);
        gGhost.up = nine(roundRect(48, 32, 14, new Color(0x1B1E22ee), new Color(0x464C54ff), 1), 15);
        gGhost.over = nine(roundRect(48, 32, 14, new Color(0x262A30ee), new Color(0x9AA1A9ff), 1), 15);
        gGhost.down = gGhost.over;

        field = new TextField.TextFieldStyle();
        field.font = font(0.6f);
        field.fontColor = Color.WHITE;
        field.messageFont = font(0.5f);
        field.messageFontColor = new Color(1, 1, 1, 0.35f);
        field.background = fieldBg;
        field.focusedBackground = nine(roundRect(48, 40, 14, FIELD, CYAN, 2), 16);
        TextureRegionDrawable cursor = new TextureRegionDrawable(new TextureRegion(solid(Color.WHITE)));
        cursor.setMinWidth(2);
        field.cursor = cursor;
        field.selection = new TextureRegionDrawable(new TextureRegion(solid(new Color(0.6f, 0.5f, 1f, 0.5f))));

        fieldWine = new TextField.TextFieldStyle(field);
        fieldWine.background = nine(roundRect(48, 40, 14, new Color(0x1E0810e6), new Color(0x6E2440ff), 2), 16);
        fieldWine.focusedBackground = nine(roundRect(48, 40, 14, new Color(0x1E0810f0), ROSE, 2), 16);

        gField = new TextField.TextFieldStyle(fieldWine);
        gField.fontColor = T_GREEN;
        gField.messageFontColor = new Color(0.45f, 0.9f, 0.35f, 0.4f);
        gField.background = nine(roundRect(48, 40, 14, new Color(0x0C0D0Fe6), new Color(0x464C54ff), 2), 16);
        gField.focusedBackground = nine(roundRect(48, 40, 14, new Color(0x0C0D0Ff0), T_GREEN_DIM, 2), 16);

        sliderWine = new Slider.SliderStyle();
        sliderWine.background = nine(roundRect(32, 10, 5, new Color(0x1E0810ff), new Color(0x6E2440ff), 1), 6);
        sliderWine.knob = new TextureRegionDrawable(new TextureRegion(circle(22, new Color(0xFF7FA6ff), Color.WHITE)));
        sliderWine.knobBefore = nine(roundRect(32, 10, 5, new Color(0xD8557Fff), null, 0), 6);

        slider = new Slider.SliderStyle();
        slider.background = nine(roundRect(32, 10, 5, new Color(0x2B2233ff), LILAC, 1), 6);
        TextureRegionDrawable knob = new TextureRegionDrawable(new TextureRegion(circle(22, PINK, Color.WHITE)));
        slider.knob = knob;
        slider.knobBefore = nine(roundRect(32, 10, 5, PINK, null, 0), 6);
    }

    public BitmapFont font(float scale) {
        BitmapFont f = fonts.get(scale);
        if (f == null) {
            f = new BitmapFont(Gdx.files.internal("fonts/pixel.fnt"));
            f.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            f.getData().setScale(scale);
            f.setUseIntegerPositions(false);
            fonts.put(scale, f);
        }
        return f;
    }

    public Label label(String text, float scale, Color color) {
        Label.LabelStyle st = new Label.LabelStyle(font(scale), color);
        Label l = new Label(text, st);
        return l;
    }

    public Label label(String text, float scale) { return label(text, scale, Color.WHITE); }

    public TextButton button(String text, Runnable onClick) { return button(text, button, onClick); }

    public TextButton button(String text, TextButton.TextButtonStyle style, Runnable onClick) {
        TextButton b = new TextButton(text, style);
        b.getLabel().setAlignment(Align.center);
        b.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) {
                if (onClick != null) onClick.run();
            }
        });
        return b;
    }

    public Button hotspot(Runnable onClick) {
        Button.ButtonStyle st = new Button.ButtonStyle();
        Button b = new Button(st);
        b.addListener(new ClickListener() {
            @Override public void clicked(InputEvent event, float x, float y) { if (onClick != null) onClick.run(); }
        });
        return b;
    }

    private TextButton.TextButtonStyle pill(BitmapFont font, Color fill, Color border, Color pressed) {
        TextButton.TextButtonStyle st = new TextButton.TextButtonStyle();
        st.font = font;
        st.fontColor = Color.WHITE;
        st.downFontColor = pressed;
        st.overFontColor = CYAN;
        st.disabledFontColor = Color.GRAY;
        st.up = nine(pillTex(120, 56, fill, border, CYAN), 28);
        st.over = nine(pillTex(120, 56, fill, CYAN, LILAC), 28);
        st.down = nine(pillTex(120, 56, new Color(0x241230ff), pressed, pressed), 28);
        st.disabled = nine(pillTex(120, 56, new Color(0x1a1a1aff), Color.DARK_GRAY, Color.DARK_GRAY), 28);
        return st;
    }

    private static TextButton.TextButtonStyle green(TextButton.TextButtonStyle base) {
        TextButton.TextButtonStyle st = new TextButton.TextButtonStyle(base);
        st.fontColor = T_GREEN;
        st.overFontColor = T_GREEN_HI;
        st.downFontColor = Color.WHITE;
        return st;
    }

    private TextButton.TextButtonStyle pill2(BitmapFont font, Color fill, Color top, Color bottom) {
        TextButton.TextButtonStyle st = new TextButton.TextButtonStyle();
        st.font = font;
        st.fontColor = Color.WHITE;
        st.overFontColor = ROSE;
        st.downFontColor = new Color(0xFF7FA6ff);
        st.disabledFontColor = Color.GRAY;
        st.up = nine(pillTex(120, 56, fill, top, bottom), 28);
        st.over = nine(pillTex(120, 56, new Color(fill).lerp(Color.WHITE, 0.08f), ROSE, top), 28);
        st.down = nine(pillTex(120, 56, new Color(0x1A060Eff), new Color(0xFF7FA6ff), new Color(0xFF7FA6ff)), 28);
        st.disabled = nine(pillTex(120, 56, new Color(0x1a1a1aff), Color.DARK_GRAY, Color.DARK_GRAY), 28);
        return st;
    }

    private TextButton.TextButtonStyle pill3(BitmapFont font, Color fill, Color top, Color bottom) {
        TextButton.TextButtonStyle st = new TextButton.TextButtonStyle();
        st.font = font;
        st.fontColor = Color.WHITE;
        st.overFontColor = CYAN;
        st.downFontColor = LILAC;
        st.disabledFontColor = Color.GRAY;
        st.up = nine(pillTex(120, 56, fill, top, bottom), 28);
        st.over = nine(pillTex(120, 56, new Color(fill).lerp(Color.WHITE, 0.08f), Color.WHITE, top), 28);
        st.down = nine(pillTex(120, 56, new Color(fill).lerp(Color.BLACK, 0.4f), top, top), 28);
        st.disabled = nine(pillTex(120, 56, new Color(0x1a1a1aff), Color.DARK_GRAY, Color.DARK_GRAY), 28);
        return st;
    }

    private Texture pillTex(int w, int h, Color fill, Color borderTop, Color borderBottom) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        int r = h / 2;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float d = distToPill(x + 0.5f, y + 0.5f, w, h, r);
                if (d > 0.5f) continue;
                Color c;
                if (d > -4.5f) {
                    float t = y / (float) (h - 1);
                    c = new Color(borderTop).lerp(borderBottom, t);
                } else c = new Color(fill);
                float a = Math.min(1f, 0.5f - d);
                pm.setColor(c.r, c.g, c.b, c.a * a);
                pm.drawPixel(x, y);
            }
        }
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        owned.add(t);
        return t;
    }

    private static float distToPill(float x, float y, int w, int h, int r) {
        float cx = Math.max(r, Math.min(w - r, x));
        float cy = h / 2f;
        return (float) Math.hypot(x - cx, y - cy) - r;
    }

    public Texture roundRect(int w, int h, int r, Color fill, Color border, int bw) {
        Pixmap pm = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                float px = x + 0.5f, py = y + 0.5f;
                float qx = Math.max(Math.abs(px - w / 2f) - (w / 2f - r), 0);
                float qy = Math.max(Math.abs(py - h / 2f) - (h / 2f - r), 0);
                float d = (float) Math.hypot(qx, qy) - r;
                if (d > 0.5f) continue;
                Color c = (border != null && d > -bw - 0.5f) ? border : fill;
                float a = Math.min(1f, 0.5f - d);
                pm.setColor(c.r, c.g, c.b, c.a * a);
                pm.drawPixel(x, y);
            }
        }
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        owned.add(t);
        return t;
    }

    private Texture checkTex(boolean on) {
        int s = 32;
        Pixmap pm = new Pixmap(s, s, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < s; y++) for (int x = 0; x < s; x++) {
            float qx = Math.max(Math.abs(x + 0.5f - s / 2f) - (s / 2f - 7), 0);
            float qy = Math.max(Math.abs(y + 0.5f - s / 2f) - (s / 2f - 7), 0);
            float d = (float) Math.hypot(qx, qy) - 6;
            if (d > 0.5f) continue;
            boolean border = d > -3.5f;
            if (!on && !border) continue;
            pm.setColor(1, 1, 1, Math.min(1f, 0.5f - d));
            pm.drawPixel(x, y);
        }
        if (on) {
            pm.setColor(0.05f, 0.05f, 0.07f, 1f);
            for (int t = -2; t <= 2; t++) {
                pm.drawLine(8, 16 + t, 13, 21 + t);
                pm.drawLine(13, 21 + t, 24, 9 + t);
            }
        }
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        owned.add(t);
        return t;
    }

    public Texture circle(int size, Color fill, Color border) {
        Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        float r = size / 2f;
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            float d = (float) Math.hypot(x + 0.5f - r, y + 0.5f - r) - (r - 0.5f);
            if (d > 0.5f) continue;
            Color c = (border != null && d > -2.5f) ? border : fill;
            pm.setColor(c.r, c.g, c.b, c.a * Math.min(1f, 0.5f - d));
            pm.drawPixel(x, y);
        }
        Texture t = new Texture(pm);
        t.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        owned.add(t);
        return t;
    }

    public Texture solid(Color c) {
        Pixmap pm = new Pixmap(4, 4, Pixmap.Format.RGBA8888);
        pm.setColor(c);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();
        owned.add(t);
        return t;
    }

    public static NinePatchDrawable nine(Texture t, int border) {
        int b = Math.min(border, Math.min(t.getWidth(), t.getHeight()) / 2 - 1);
        return new NinePatchDrawable(new NinePatch(t, b, b, b, b));
    }

    @Override
    public void dispose() {
        for (Texture t : owned) t.dispose();
        for (BitmapFont f : fonts.values()) f.dispose();
    }
}
