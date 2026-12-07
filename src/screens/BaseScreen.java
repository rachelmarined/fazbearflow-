package screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import fazbearflow.FazbearFlowGame;
import core.Assets;
import core.I18n;
import core.Ui;

public abstract class BaseScreen extends ScreenAdapter {

    public static final float W = 540, H = 960;

    protected final FazbearFlowGame game;
    protected final FitViewport viewport;
    protected final Stage stage;
    protected final Ui ui;
    protected final Assets assets;
    protected final SpriteBatch batch;
    protected float time;

    protected BaseScreen(FazbearFlowGame game) {
        this.game = game;
        this.ui = game.ui;
        this.assets = game.assets;
        this.batch = game.batch;
        this.viewport = new FitViewport(W, H);
        this.stage = new Stage(viewport, batch);
    }

    protected abstract String background();

    protected String music() { return null; }

    protected void onShow() { }

    protected void drawBehind(float delta) { }

    protected void drawFront(float delta) { }

    protected void onBack() { game.nav.pop(); }

    protected InputProcessor extraInput() { return null; }

    @Override
    public void show() {
        InputMultiplexer mux = new InputMultiplexer();
        mux.addProcessor(new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ESCAPE) { onBack(); return true; }
                return false;
            }
        });
        mux.addProcessor(stage);
        InputProcessor extra = extraInput();
        if (extra != null) mux.addProcessor(extra);
        Gdx.input.setInputProcessor(mux);
        String m = music();
        if (m != null) game.audio.music(m);
        onShow();
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
    }

    @Override
    public void render(float delta) {
        time += delta;
        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.setColor(Color.WHITE);
        String bg = background();
        if (bg != null) batch.draw(assets.tex(bg), 0, 0, W, H);
        drawBehind(delta);
        batch.end();
        renderContent(delta);
        stage.act(delta);
        stage.draw();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        drawFront(delta);
        game.messages.render(batch, ui.font(0.55f), ui.panelDark, delta);
        batch.end();
    }

    protected void renderContent(float delta) { }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        stage.dispose();
    }

    protected <T extends Actor> T place(T actor, float x, float topY, float w, float h) {
        actor.setBounds(x, H - topY - h, w, h);
        stage.addActor(actor);
        return actor;
    }

    protected void text(String s, float scale, float x, float topY, float width, int align, Color color) {
        BitmapFont f = ui.font(scale);
        f.setColor(color);
        f.draw(batch, s, x, H - topY, width, align, true);
        f.setColor(Color.WHITE);
    }

    protected void textShadow(String s, float scale, float x, float topY, float width, int align, Color color) {
        text(s, scale, x + 2, topY + 2, width, align, new Color(0, 0, 0, 0.8f));
        text(s, scale, x, topY, width, align, color);
    }

    protected void plate(float x, float topY, float w, float h, Color fill) {
        batch.setColor(fill);
        batch.draw(assets.white, x, H - topY - h, w, h);
        batch.setColor(Color.WHITE);
    }

    protected void bigTitle(String s, float maxScale, float topY, float maxW) {
        BitmapFont f = ui.font(1f);
        com.badlogic.gdx.graphics.g2d.GlyphLayout gl = new com.badlogic.gdx.graphics.g2d.GlyphLayout(f, s);
        float sc = Math.min(maxScale, maxW / gl.width);
        float cap = f.getCapHeight();
        float y = topY + (maxScale - sc) * cap / 2f;
        text(s, sc, 2, y + 3, W, CENTER, new Color(0, 0, 0, 0.75f));
        text(s, sc, 0, y, W, CENTER, Color.WHITE);
    }

    protected static final float PILL_TEXT_SCALE = 0.78f;
    private final com.badlogic.gdx.graphics.g2d.GlyphLayout layoutTmp = new com.badlogic.gdx.graphics.g2d.GlyphLayout();

    protected void neonTitle(String s, float maxScale, float topY, float maxW) {
        layoutTmp.setText(ui.font(1f), s);
        float sc = Math.min(maxScale, maxW / layoutTmp.width);
        float y = topY + (maxScale - sc) * ui.font(1f).getCapHeight() / 2f;
        text(s, sc, -3, y, W, CENTER, new Color(1f, 0.31f, 0.85f, 0.85f));
        text(s, sc, 3, y + 1, W, CENTER, new Color(0.44f, 0.91f, 1f, 0.85f));
        text(s, sc, 0, y, W, CENTER, Color.WHITE);
    }

    protected void pillText(String s, float[] r, float maxScale, Color c) {
        layoutTmp.setText(ui.font(1f), s);
        float sc = Math.min(maxScale, (r[2] - 40) / layoutTmp.width);
        float capH = ui.font(1f).getCapHeight() * sc;
        text(s, sc, r[0], r[1] + (r[3] - capH) / 2f, r[2], CENTER, c);
    }

    protected void drawTex(Texture t, float x, float topY, float w, float h) {
        batch.draw(t, x, H - topY - h, w, h);
    }

    protected void click() { game.audio.play("click"); }

    protected static String tr(String key) { return I18n.t(key); }

    protected static final int CENTER = Align.center;
    protected static final int LEFT = Align.left;
}
