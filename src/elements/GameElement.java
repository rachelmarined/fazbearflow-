package elements;

import game.RenderContext;

public abstract class GameElement {

    protected final int row, col;

    protected GameElement(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int row() { return row; }

    public int col() { return col; }

    public abstract int layer();

    public abstract void draw(RenderContext ctx);
}
