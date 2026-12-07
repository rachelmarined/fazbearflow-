package data;

import java.io.Serializable;

public class UserPreferences implements Serializable {
    private static final long serialVersionUID = 1L;

    public float musicVolume = 0.6f;
    public float sfxVolume = 0.8f;
    public boolean muted = false;
    public boolean musicEnabled = true;
    public String menuTrack = "menu";
    public String mapTrack = "map";
    public String language = "es";
}
