package data;

public class Session {

    public final UserProfile profile;
    public final UserPreferences prefs;
    public final UserStats stats;
    private SaveSlot slot;

    public Session(UserProfile profile, UserPreferences prefs, UserStats stats) {
        this.profile = profile;
        this.prefs = prefs;
        this.stats = stats;
    }

    public String username() { return profile.username; }

    public synchronized SaveSlot slot() { return slot; }

    public synchronized void setSlot(SaveSlot s) { slot = s; }

    public SaveSlot[] loadSlots() {
        SaveSlot[] arr = new SaveSlot[FileManager.MAX_SLOTS];
        for (int i = 1; i <= FileManager.MAX_SLOTS; i++) {
            arr[i - 1] = FileManager.read(FileManager.slotFile(username(), i), SaveSlot.class);
            if (arr[i - 1] != null) arr[i - 1].index = i;
        }
        return arr;
    }

    public synchronized SaveSlot createSlot(int index) {
        SaveSlot s = new SaveSlot(index);
        FileManager.write(FileManager.slotFile(username(), index), s);
        stats.gamesPlayed++;
        saveStats();
        return s;
    }

    public synchronized boolean deleteSlot(int index) {
        if (slot != null && slot.index == index) slot = null;
        return FileManager.deleteRecursive(FileManager.slotFile(username(), index));
    }

    public synchronized void saveSlot() {
        if (slot != null) {
            slot.lastPlayed = System.currentTimeMillis();
            FileManager.write(FileManager.slotFile(username(), slot.index), slot);
        }
    }

    public synchronized void saveProfile() { FileManager.write(FileManager.profileFile(username()), profile); }

    public synchronized void savePrefs() { FileManager.write(FileManager.prefsFile(username()), prefs); }

    public synchronized void saveStats() { FileManager.write(FileManager.statsFile(username()), stats); }

    public synchronized void saveAll() {
        saveSlot();
        saveProfile();
        savePrefs();
        saveStats();
    }

    public synchronized void recomputeGeneralScore() {
        int best = 0;
        for (SaveSlot s : loadSlots()) if (s != null) best = Math.max(best, s.totalScore());
        if (slot != null) best = Math.max(best, slot.totalScore());
        profile.generalScore = Math.max(profile.generalScore, best);
    }
}
