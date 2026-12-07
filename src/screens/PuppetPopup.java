package screens;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;

public class PuppetPopup {

    private static final float RISE = 0.75f, HIDE = 0.5f;

    private final Texture tex;
    private float t = -1;
    private float duration;

    public PuppetPopup(Texture tex) { this.tex = tex; }

    public void show(float seconds) {
        if (t >= 0 && t < duration - HIDE) {
            duration = t + seconds;
            return;
        }
        t = 0;
        duration = seconds + RISE;
    }

    public boolean visible() { return t >= 0; }

    public void reset() { t = -1; }

    public float progress() {
        if (t < 0) return 0;
        if (t < RISE) return easeOutBack(t / RISE);
        float left = duration - t;
        if (left < HIDE) return Math.max(0, easeInBack(left / HIDE));
        return 1;
    }

    public float bubbleAlpha() {
        if (t < RISE * 0.8f) return 0;
        float left = duration - t;
        return MathUtils.clamp(Math.min((t - RISE * 0.8f) / 0.25f, (left - HIDE * 0.6f) / 0.25f), 0, 1);
    }

    public void update(float delta) {
        if (t < 0) return;
        t += delta;
        if (t >= duration) t = -1;
    }

    public void draw(SpriteBatch batch, Camera cam, float cx, float boxTop, float width, float time) {
        if (t < 0) return;
        float k = progress();
        float h = width * tex.getHeight() / tex.getWidth();
        float sway = MathUtils.sin(time * 1.9f) * 4f * k;
        float bob = MathUtils.sin(time * 2.6f) * 3f * k;
        float squash = 1f + 0.04f * MathUtils.sin(time * 2.6f + 1f);
        float rise = (1 - k) * h * 1.02f;
        float x = cx - width / 2f, y = boxTop - h * 0.06f - rise + bob;

        Rectangle clip = new Rectangle(0, boxTop, 540, 960 - boxTop);
        Rectangle scissor = new Rectangle();
        batch.setProjectionMatrix(cam.combined);
        ScissorStack.calculateScissors(cam, batch.getTransformMatrix(), clip, scissor);
        if (!ScissorStack.pushScissors(scissor)) return;
        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(tex, x, y, width / 2f, 0, width, h, 1f / squash, squash, sway,
                0, 0, tex.getWidth(), tex.getHeight(), false, false);
        batch.end();
        ScissorStack.popScissors();
    }

    private static float easeOutBack(float x) {
        float c1 = 1.4f, c3 = c1 + 1;
        return 1 + c3 * (float) Math.pow(x - 1, 3) + c1 * (float) Math.pow(x - 1, 2);
    }

    private static float easeInBack(float x) {
        float c1 = 1.4f, c3 = c1 + 1;
        return c3 * x * x * x - c1 * x * x;
    }
}
