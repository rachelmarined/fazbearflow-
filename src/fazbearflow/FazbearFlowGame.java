package fazbearflow;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import audio.AudioManager;
import core.Assets;
import core.I18n;
import core.Ui;
import data.FileManager;
import data.Session;
import screens.TitleScreen;
import screens.ScreenNavigator;
import threads.AutoSaveThread;
import ui.MessageQueue;

public class FazbearFlowGame extends Game {

    public SpriteBatch batch;
    public ShapeRenderer shapes;
    public Assets assets;
    public Ui ui;
    public AudioManager audio;
    public final MessageQueue messages = new MessageQueue();
    public ScreenNavigator nav;

    private Session session;
    private AutoSaveThread autosave;

    @Override
    public void create() {
        FileManager.ensureSystemFolders();
        I18n.setLanguage("es");
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        assets = new Assets();
        ui = new Ui();
        audio = new AudioManager();
        nav = new ScreenNavigator(this);
        nav.push(new TitleScreen(this));
        if (System.getProperty("fazbear.shots") != null) dev = new dev.DevDriver(this, System.getProperty("fazbear.shots"));
    }

    private dev.DevDriver dev;

    @Override
    public void render() {
        super.render();
        if (dev != null) dev.afterRender(com.badlogic.gdx.Gdx.graphics.getDeltaTime());
    }

    public Session session() { return session; }

    public void login(Session s) {
        session = s;
        I18n.setLanguage(s.prefs.language);
        applyAudioPrefs();
        autosave = new AutoSaveThread(s, 20_000);
        autosave.start();
    }

    public void applyAudioPrefs() {
        if (session == null) return;
        audio.setVolumes(session.prefs.musicVolume, session.prefs.sfxVolume, session.prefs.muted, session.prefs.musicEnabled);
    }

    public void requestSave() {
        if (autosave != null) autosave.saveNow();
    }

    public void markDirty() {
        if (autosave != null) autosave.markDirty();
    }

    public void logout() {
        if (autosave != null) { autosave.shutdown(); autosave = null; }
        else if (session != null) session.saveAll();
        session = null;
        messages.clear();
    }

    @Override
    public void dispose() {
        logout();
        if (nav != null) nav.disposeAll();
        if (audio != null) audio.dispose();
        if (ui != null) ui.dispose();
        if (assets != null) assets.dispose();
        if (shapes != null) shapes.dispose();
        if (batch != null) batch.dispose();
    }
}