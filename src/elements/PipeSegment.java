package elements;

import com.badlogic.gdx.graphics.Color;
import game.RenderContext;

public class PipeSegment extends GameElement {

    private final int row2, col2;
    private final Color color;
    private final boolean glowOnly;

    public PipeSegment(int r1, int c1, int r2, int c2, Color color, boolean glowOnly) {
        super(r1, c1);
        this.row2 = r2;
        this.col2 = c2;
        this.color = color;
        this.glowOnly = glowOnly;
    }

    @Override public int layer() { return glowOnly ? 1 : 2; }

    @Override
    public void draw(RenderContext ctx) {
        ctx.useShapes();
        float x1 = ctx.cx(col), y1 = ctx.cy(row), x2 = ctx.cx(col2), y2 = ctx.cy(row2);
        float c = ctx.cell;
        if (glowOnly) {
            ctx.shapes.setColor(color.r, color.g, color.b, 0.16f);
            ctx.shapes.rectLine(x1, y1, x2, y2, c * 0.52f);
            return;
        }
        float w = c * 0.30f;
        ctx.shapes.setColor(color);
        ctx.shapes.rectLine(x1, y1, x2, y2, w);
        ctx.shapes.circle(x1, y1, w / 2f, 20);
        ctx.shapes.circle(x2, y2, w / 2f, 20);
        ctx.shapes.setColor(Math.min(1, color.r * 0.5f + 0.5f), Math.min(1, color.g * 0.5f + 0.5f), Math.min(1, color.b * 0.5f + 0.5f), 0.85f);
        ctx.shapes.rectLine(x1, y1, x2, y2, w * 0.32f);
        ctx.shapes.circle(x1, y1, w * 0.16f, 12);
        ctx.shapes.circle(x2, y2, w * 0.16f, 12);
    }
}
