package elements;

import com.badlogic.gdx.graphics.Color;
import core.Ui;
import game.RenderContext;

public class HintMarker extends GameElement {

    private final boolean top, bottom, left, right;
    private final float alpha;

    public HintMarker(int row, int col, boolean top, boolean bottom, boolean left, boolean right, float alpha) {
        super(row, col);
        this.top = top; this.bottom = bottom; this.left = left; this.right = right;
        this.alpha = alpha;
    }

    @Override public int layer() { return 3; }

    @Override
    public void draw(RenderContext ctx) {
        ctx.useShapes();
        Color g = Ui.CYAN;
        ctx.shapes.setColor(g.r, g.g, g.b, alpha);
        float c = ctx.cell, ch = ctx.cellH, x = ctx.gridX + col * c, y = ctx.gridY + (ctx.n - row - 1) * ch, t = 3f;
        if (top) ctx.shapes.rect(x, y + ch - t, c, t);
        if (bottom) ctx.shapes.rect(x, y, c, t);
        if (left) ctx.shapes.rect(x, y, t, ch);
        if (right) ctx.shapes.rect(x + c - t, y, t, ch);
    }
}
