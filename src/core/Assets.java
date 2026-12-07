package core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

public class Assets implements Disposable {

    private final Map<String, Texture> textures = new HashMap<>();
    public final BitmapFont font;
    public final BitmapFont hand;
    public final TextureRegion white;

    public Assets() {
        font = new BitmapFont(Gdx.files.internal("fonts/pixel.fnt"));
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.setUseIntegerPositions(false);
        font.getData().markupEnabled = false;
        hand = loadHandFont();
        white = new TextureRegion(tex("ui/white.png"), 1, 1, 2, 2);
    }

    private BitmapFont loadHandFont() {
        String[] candidates = {
                "C:/Windows/Fonts/comic.ttf", "C:/Windows/Fonts/Inkfree.ttf", "C:/Windows/Fonts/segoepr.ttf",
                "/System/Library/Fonts/Supplemental/Chalkboard.ttc", "/usr/share/fonts/truetype/comic-neue/ComicNeue-Regular.ttf"
        };
        for (String c : candidates) {
            FileHandle fh = Gdx.files.absolute(c);
            if (fh.exists() && !c.endsWith(".ttc")) {
                try {
                    FreeTypeFontGenerator gen = new FreeTypeFontGenerator(fh);
                    FreeTypeFontGenerator.FreeTypeFontParameter p = new FreeTypeFontGenerator.FreeTypeFontParameter();
                    p.size = 22;
                    p.color = Color.WHITE;
                    p.minFilter = Texture.TextureFilter.Linear;
                    p.magFilter = Texture.TextureFilter.Linear;
                    p.characters = FreeTypeFontGenerator.DEFAULT_CHARS + "áéíóúÁÉÍÓÚñÑüÜ¿¡";
                    BitmapFont f = gen.generateFont(p);
                    gen.dispose();
                    return f;
                } catch (Throwable t) {
                    System.err.println("No se pudo cargar fuente " + c + ": " + t.getMessage());
                }
            }
        }
        BitmapFont f = new BitmapFont(Gdx.files.internal("fonts/pixel.fnt"));
        f.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        f.getData().setScale(0.6f);
        return f;
    }

    public Texture tex(String path) {
        Texture t = textures.get(path);
        if (t == null) {
            t = new Texture(Gdx.files.internal(path), true);
            t.setFilter(Texture.TextureFilter.MipMapLinearLinear, Texture.TextureFilter.Linear);
            textures.put(path, t);
        }
        return t;
    }

    public Texture head(int night, String name) { return tex("heads/n" + night + "/" + name + ".png"); }

    public Texture avatar(String key) {
        if (key == null || !Gdx.files.internal("heads/" + key + ".png").exists()) key = "n1/freddy";
        return tex("heads/" + key + ".png");
    }

    @Override
    public void dispose() {
        for (Texture t : textures.values()) t.dispose();
        textures.clear();
        font.dispose();
        hand.dispose();
    }
}
