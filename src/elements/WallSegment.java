package elements;

import com.badlogic.gdx.graphics.Color;
import game.RenderContext;

public class WallSegment extends GameElement {

    private static final Color YELLOW = new Color(0xF2C744ff);
    private final int row2, col2;

    public WallSegment(int row, int col, int row2, int col2) {
        super(row, col);
        this.row2 = row2;
        this.col2 = col2;
    }

    @Override public int layer() { return 3; }

    @Override
    public void draw(RenderContext ctx) {
        ctx.useShapes();
        float c = ctx.cell, ch = ctx.cellH;
        int r = Math.max(row, row2), cc = Math.max(col, col2);
        float x, y, w, h, t = 4f;
        if (row != row2) {
            x = ctx.gridX + col * c;
            y = ctx.gridY + (ctx.n - r) * ch - t / 2f;
            w = c; h = t;
        } else {
            x = ctx.gridX + cc * c - t / 2f;
            y = ctx.gridY + (ctx.n - row - 1) * ch;
            w = t; h = ch;
        }
        ctx.shapes.setColor(YELLOW.r, YELLOW.g, YELLOW.b, 0.25f);
        ctx.shapes.rect(x - 3, y - 3, w + 6, h + 6);
        ctx.shapes.setColor(YELLOW);
        ctx.shapes.rect(x - 1, y - 1, w + 2, h + 2);
    }
}
