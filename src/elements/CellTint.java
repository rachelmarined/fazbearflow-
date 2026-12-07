package elements;

import com.badlogic.gdx.graphics.Color;
import game.RenderContext;

public class CellTint extends GameElement {

    private final Color color;

    public CellTint(int row, int col, Color color) {
        super(row, col);
        this.color = color;
    }

    @Override public int layer() { return 0; }

    @Override
    public void draw(RenderContext ctx) {
        ctx.useShapes();
        float c = ctx.cell;
        ctx.shapes.setColor(color.r, color.g, color.b, 0.13f);
        float ch = ctx.cellH;
        ctx.shapes.rect(ctx.gridX + col * c + 1, ctx.gridY + (ctx.n - row - 1) * ch + 1, c - 2, ch - 2);
    }
}
