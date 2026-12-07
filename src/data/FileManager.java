package data;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public final class FileManager {

    public static final File ROOT = System.getProperty("fazbear.data") != null
            ? new File(System.getProperty("fazbear.data")) : new File(System.getProperty("user.dir"), "data");
    public static final File USERS = new File(ROOT, "users");
    public static final int MAX_SLOTS = 3;

    private FileManager() { }

    public static void ensureSystemFolders() {
        if (!USERS.exists() && !USERS.mkdirs()) {
            System.err.println("No se pudo crear " + USERS.getAbsolutePath());
        }
    }

    public static File userDir(String username) { return new File(USERS, username.toLowerCase()); }
    public static File profileFile(String u) { return new File(userDir(u), "profile.dat"); }
    public static File prefsFile(String u) { return new File(userDir(u), "prefs.dat"); }
    public static File statsFile(String u) { return new File(userDir(u), "stats.dat"); }
    public static File slotsDir(String u) { return new File(userDir(u), "slots"); }
    public static File slotFile(String u, int i) { return new File(slotsDir(u), "slot" + i + ".dat"); }

    public static synchronized boolean write(File file, Serializable obj) {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();
        File tmp = new File(file.getPath() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
            out.writeObject(obj);
        } catch (IOException e) {
            System.err.println("Error al escribir " + file + ": " + e.getMessage());
            tmp.delete();
            return false;
        }
        try {
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.err.println("Error al reemplazar " + file + ": " + e.getMessage());
            return false;
        }
    }

    public static synchronized <T> T read(File file, Class<T> type) {
        if (file == null || !file.isFile()) return null;
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            Object o = in.readObject();
            return type.isInstance(o) ? type.cast(o) : null;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.err.println("Archivo danado o ilegible: " + file + " (" + e.getMessage() + ")");
            return null;
        }
    }

    public static boolean deleteRecursive(File f) {
        if (f == null || !f.exists()) return true;
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File c : children) deleteRecursive(c);
            }
        }
        return f.delete();
    }

    public static void collectProfiles(File f, List<UserProfile> out) {
        if (f == null || !f.exists()) return;
        if (f.isFile()) {
            if (f.getName().equals("profile.dat")) {
                UserProfile p = read(f, UserProfile.class);
                if (p != null) out.add(p);
            }
            return;
        }
        File[] children = f.listFiles();
        if (children == null) return;
        for (File c : children) collectProfiles(c, out);
    }

    public static List<UserProfile> allProfiles() {
        List<UserProfile> list = new ArrayList<>();
        collectProfiles(USERS, list);
        return list;
    }

    public static long folderSize(File f) {
        if (f == null || !f.exists()) return 0;
        if (f.isFile()) return f.length();
        long total = 0;
        File[] children = f.listFiles();
        if (children != null) for (File c : children) total += folderSize(c);
        return total;
    }
}
