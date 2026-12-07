package ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import structures.SyncQueue;

public class MessageQueue {

    private static final float DURATION = 2.4f;

    private final SyncQueue<String> queue = new SyncQueue<>();
    private String current;
    private float time;
    private final GlyphLayout layout = new GlyphLayout();

    public void push(String message) { queue.put(message); }

    public void clear() { queue.clear(); current = null; }

    public void render(SpriteBatch batch, BitmapFont font, Drawable bg, float delta) {
        if (current == null) {
            current = queue.pollNow();
            time = 0;
            if (current == null) return;
        }
        time += delta;
        if (time > DURATION) { current = null; return; }
        float a = Math.min(1f, Math.min(time / 0.2f, (DURATION - time) / 0.3f));
        float slide = (1 - Math.min(1f, time / 0.2f)) * 30;
        layout.setText(font, current, Color.WHITE, 440, Align.center, true);
        float w = 470, h = layout.height + 30;
        float x = (540 - w) / 2, y = 960 - 14 - h + slide;
        batch.setColor(1, 1, 1, a);
        bg.draw(batch, x, y, w, h);
        batch.setColor(Color.WHITE);
        font.setColor(1, 1, 1, a);
        font.draw(batch, current, x + 15, y + h - 15, 440, Align.center, true);
        font.setColor(Color.WHITE);
    }
}
