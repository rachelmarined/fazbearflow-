package game;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import core.Assets;

public class RenderContext {
    public static final float W = 540, H = 960;

    public final SpriteBatch batch;
    public final ShapeRenderer shapes;
    public final Assets assets;

    public float gridX, gridY, cell;
    public float cellH;
    public boolean drawGrid = true;
    public int n;
    public float time;

    public RenderContext(SpriteBatch batch, ShapeRenderer shapes, Assets assets) {
        this.batch = batch;
        this.shapes = shapes;
        this.assets = assets;
    }

    public void useBatch() {
        if (shapes.isDrawing()) shapes.end();
        if (!batch.isDrawing()) batch.begin();
    }

    public void useShapes() {
        if (batch.isDrawing()) batch.end();
        if (!shapes.isDrawing()) {
            com.badlogic.gdx.Gdx.gl.glEnable(com.badlogic.gdx.graphics.GL20.GL_BLEND);
            shapes.begin(ShapeRenderer.ShapeType.Filled);
        }
    }

    public void flush() {
        if (shapes.isDrawing()) shapes.end();
        if (batch.isDrawing()) batch.end();
    }

    public float cx(int c) { return gridX + (c + 0.5f) * cell; }

    public float cy(int r) { return gridY + (n - r - 0.5f) * cellH; }

    public static float y(float topY, float h) { return H - topY - h; }
}
