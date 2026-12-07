package elements;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import game.RenderContext;

public class AnimatronicNode extends GameElement {

    private final Texture face;
    private final Color color;
    private final boolean connected;
    private final boolean active;

    public AnimatronicNode(int row, int col, Texture face, Color color, boolean connected, boolean active) {
        super(row, col);
        this.face = face;
        this.color = color;
        this.connected = connected;
        this.active = active;
    }

    @Override public int layer() { return 4; }

    @Override
    public void draw(RenderContext ctx) {
        float cx = ctx.cx(col), cy = ctx.cy(row), c = Math.min(ctx.cell, ctx.cellH);
        if (connected || active) {
            ctx.useShapes();
            float pulse = active ? 0.06f * (float) Math.sin(ctx.time * 8) : 0;
            ctx.shapes.setColor(color.r, color.g, color.b, connected ? 0.35f : 0.25f);
            ctx.shapes.circle(cx, cy, c * (0.47f + pulse), 28);
        }
        ctx.useBatch();
        float s = c * (connected ? 1.02f : 0.96f);
        ctx.batch.setColor(Color.WHITE);
        ctx.batch.draw(face, cx - s / 2, cy - s / 2, s, s);
    }
}
