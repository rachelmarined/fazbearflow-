package desktop;

import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import fazbearflow.FazbearFlowGame;

public class DesktopLauncher {

    public static void main(String[] args) {
        // TODO code application logic here
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Fazbear Flow");
        config.useVsync(true);
        config.setForegroundFPS(60);
        Graphics.DisplayMode mode = Lwjgl3ApplicationConfiguration.getDisplayMode();
        int h = Math.min(960, (int) (mode.height * 0.86f));
        int w = Math.round(h * 9f / 16f);
        config.setWindowedMode(w, h);
        config.setResizable(true);
        config.setWindowIcon("heads/n2/puppet.png");
        new Lwjgl3Application(new FazbearFlowGame(), config);
    }
}
