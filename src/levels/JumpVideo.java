package levels;

public class JumpVideo {
    public final String dir;
    public final int frames;
    public final String sound;
    public final float focus;
    public final float height;
    public final boolean loop;
    public final float length;

    public JumpVideo(String dir, int frames, String sound, float focus, float height, boolean loop) {
        this(dir, frames, sound, focus, height, loop, 1.2f);
    }

    public JumpVideo(String dir, int frames, String sound, float focus, float height, boolean loop, float length) {
        this.dir = dir; this.frames = frames; this.sound = sound;
        this.focus = focus; this.height = height; this.loop = loop; this.length = length;
    }

    public String frame(int i) { return dir + String.format("f%02d.png", i); }
}
