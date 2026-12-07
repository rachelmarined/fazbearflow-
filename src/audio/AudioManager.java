package audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import structures.SyncQueue;

import java.util.HashMap;
import java.util.Map;

public class AudioManager implements Runnable {

    public static final String[] MENU_TRACKS = {"menu", "map", "pizzeria", "showtime", "carousel", "lullaby", "bite", "alone", "sleep", "solong", "fnafsong"};
    public static final String[] SFX = {"click", "connect", "fail", "victory", "jumpscare", "hint",
            "timeup", "unlock", "undo", "tick", "lose", "musicbox", "jumpscare2", "static", "foxyvideo", "freddyvideo", "bonnievideo", "toychicavideo", "gfreddyvideo", "moonvideo", "nchicavideo", "nbonnievideo"};

    private static final class Cmd {
        final boolean music; final String name;
        Cmd(boolean music, String name) { this.music = music; this.name = name; }
    }

    private final SyncQueue<Cmd> queue = new SyncQueue<>();
    private final Map<String, Sound> sounds = new HashMap<>();
    private final Map<String, Music> musics = new HashMap<>();
    private final Thread thread;
    private volatile boolean running = true;

    private float musicVolume = 0.6f, sfxVolume = 0.8f;
    private boolean muted, musicEnabled = true;
    private float duck = 1f;

    private String currentTrack, pendingTrack;
    private float fade = 0f;
    private int fadeDir = 0;

    public AudioManager() {
        for (String s : SFX) sounds.put(s, Gdx.audio.newSound(Gdx.files.internal("sounds/" + s + ".wav")));
        thread = new Thread(this, "AudioThread");
        thread.setDaemon(true);
        thread.start();
    }

    public void play(String sfx) { queue.put(new Cmd(false, sfx)); }

    public void music(String track) { queue.put(new Cmd(true, track)); }

    public void stop(String sfx) {
        Gdx.app.postRunnable(() -> {
            Sound s = sounds.get(sfx);
            if (s != null) s.stop();
        });
    }

    public synchronized void setDuck(float d) {
        if (Math.abs(d - duck) < 0.001f) return;
        duck = d;
        applyMusicVolume();
    }

    public synchronized void setVolumes(float music, float sfx, boolean muted, boolean musicEnabled) {
        this.musicVolume = music; this.sfxVolume = sfx; this.muted = muted; this.musicEnabled = musicEnabled;
        applyMusicVolume();
    }

    public synchronized float getMusicVolume() { return musicVolume; }
    public synchronized float getSfxVolume() { return sfxVolume; }
    public synchronized boolean isMuted() { return muted; }

    private synchronized float effectiveMusic() { return (muted || !musicEnabled) ? 0f : musicVolume * duck; }
    private synchronized float effectiveSfx() { return muted ? 0f : sfxVolume; }

    @Override
    public void run() {
        long last = System.nanoTime();
        while (running) {
            try {
                Cmd c = queue.poll(25);
                if (c != null) handle(c);
                long now = System.nanoTime();
                float dt = (now - last) / 1e9f;
                last = now;
                stepFade(dt);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private void handle(Cmd c) {
        if (!c.music) {
            final String name = c.name;
            final float v = effectiveSfx();
            if (v <= 0) return;
            Gdx.app.postRunnable(() -> {
                Sound s = sounds.get(name);
                if (s != null) s.play(v);
            });
            return;
        }
        if (c.name.equals(currentTrack) && pendingTrack == null) {
            fadeDir = 1;
            return;
        }
        pendingTrack = c.name;
        fadeDir = currentTrack == null ? 0 : -1;
        if (currentTrack == null) switchTrack();
    }

    private void stepFade(float dt) {
        if (fadeDir == 0) return;
        fade += fadeDir * dt / 0.7f;
        if (fade <= 0f) {
            fade = 0f;
            switchTrack();
        } else if (fade >= 1f) {
            fade = 1f;
            fadeDir = 0;
        }
        applyMusicVolume();
    }

    private void switchTrack() {
        final String old = currentTrack;
        final String next = pendingTrack;
        pendingTrack = null;
        currentTrack = next;
        fade = 0f;
        fadeDir = next != null ? 1 : 0;
        Gdx.app.postRunnable(() -> {
            if (old != null && musics.containsKey(old)) musics.get(old).stop();
            if (next != null) {
                Music m = musics.get(next);
                if (m == null) {
                    m = Gdx.audio.newMusic(musicFile(next));
                    m.setLooping(true);
                    musics.put(next, m);
                }
                m.setVolume(0f);
                m.play();
            }
        });
    }

    private void applyMusicVolume() {
        final String track = currentTrack;
        final float v = effectiveMusic() * fade;
        if (track == null) return;
        Gdx.app.postRunnable(() -> {
            Music m = musics.get(track);
            if (m != null) m.setVolume(v);
        });
    }

    private static com.badlogic.gdx.files.FileHandle musicFile(String name) {
        for (String ext : new String[]{".mp3", ".ogg", ".wav"}) {
            com.badlogic.gdx.files.FileHandle fh = Gdx.files.internal("music/" + name + ext);
            if (fh.exists()) return fh;
        }
        return Gdx.files.internal("music/menu.wav");
    }

    public void preview(String track) { music(track); }

    public void dispose() {
        running = false;
        queue.close();
        thread.interrupt();
        try { thread.join(500); } catch (InterruptedException ignored) { }
        for (Sound s : sounds.values()) s.dispose();
        for (Music m : musics.values()) { m.stop(); m.dispose(); }
    }
}
