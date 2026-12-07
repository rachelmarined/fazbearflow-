package data;

import java.io.File;

public final class UserManager {

    public enum LoginResult { OK, EMPTY_FIELDS, USER_NOT_FOUND, WRONG_PASSWORD, CORRUPT }
    public enum PasswordResult { OK, EMPTY_FIELDS, WRONG_CURRENT, WEAK_PASSWORD, PASSWORD_MISMATCH, IO_ERROR }
    public enum NickResult { OK, EMPTY, INVALID, TAKEN, IO_ERROR }
    public enum RegisterResult { OK, EMPTY_FIELDS, INVALID_USERNAME, USER_EXISTS, WEAK_PASSWORD, PASSWORD_MISMATCH, IO_ERROR }

    private UserManager() { }

    public static boolean exists(String username) {
        return FileManager.profileFile(username).isFile();
    }

    public static boolean validUsername(String u) {
        return u != null && u.length() >= 3 && u.length() <= 16 && u.matches("[A-Za-z0-9_\\-.]+");
    }

    public static RegisterResult register(String username, String fullName, String pass, String confirm) {
        if (username.isEmpty() || fullName.trim().isEmpty() || pass.isEmpty() || confirm.isEmpty())
            return RegisterResult.EMPTY_FIELDS;
        if (!validUsername(username)) return RegisterResult.INVALID_USERNAME;
        if (exists(username)) return RegisterResult.USER_EXISTS;
        if (!PasswordUtil.isValid(pass)) return RegisterResult.WEAK_PASSWORD;
        if (!pass.equals(confirm)) return RegisterResult.PASSWORD_MISMATCH;

        UserProfile p = new UserProfile();
        p.username = username;
        p.fullName = fullName.trim();
        p.salt = PasswordUtil.newSalt();
        p.passwordHash = PasswordUtil.hash(pass, p.salt);
        p.registeredAt = System.currentTimeMillis();
        p.lastSession = 0;
        p.avatar = "n1/freddy";

        File dir = FileManager.userDir(username);
        if (!dir.mkdirs() && !dir.isDirectory()) return RegisterResult.IO_ERROR;
        FileManager.slotsDir(username).mkdirs();
        boolean ok = FileManager.write(FileManager.profileFile(username), p)
                && FileManager.write(FileManager.prefsFile(username), new UserPreferences())
                && FileManager.write(FileManager.statsFile(username), new UserStats());
        return ok ? RegisterResult.OK : RegisterResult.IO_ERROR;
    }

    public static LoginResult checkLogin(String username, String pass) {
        if (username.isEmpty() || pass.isEmpty()) return LoginResult.EMPTY_FIELDS;
        if (!exists(username)) return LoginResult.USER_NOT_FOUND;
        UserProfile p = FileManager.read(FileManager.profileFile(username), UserProfile.class);
        if (p == null) return LoginResult.CORRUPT;
        return PasswordUtil.matches(pass, p.salt, p.passwordHash) ? LoginResult.OK : LoginResult.WRONG_PASSWORD;
    }

    public static PasswordResult changePassword(Session s, String current, String pass, String confirm) {
        if (current.isEmpty() || pass.isEmpty() || confirm.isEmpty()) return PasswordResult.EMPTY_FIELDS;
        UserProfile p = s.profile;
        if (!PasswordUtil.matches(current, p.salt, p.passwordHash)) return PasswordResult.WRONG_CURRENT;
        if (!PasswordUtil.isValid(pass)) return PasswordResult.WEAK_PASSWORD;
        if (!pass.equals(confirm)) return PasswordResult.PASSWORD_MISMATCH;
        synchronized (s) {
            p.salt = PasswordUtil.newSalt();
            p.passwordHash = PasswordUtil.hash(pass, p.salt);
        }
        return FileManager.write(FileManager.profileFile(p.username), p) ? PasswordResult.OK : PasswordResult.IO_ERROR;
    }

    public static NickResult changeNickname(Session s, String nick) {
        String n = nick == null ? "" : nick.trim();
        if (n.isEmpty()) return NickResult.EMPTY;
        if (!validUsername(n)) return NickResult.INVALID;
        for (UserProfile other : FileManager.allProfiles()) {
            if (other.username.equalsIgnoreCase(s.profile.username)) continue;
            if (other.username.equalsIgnoreCase(n) || other.displayName().equalsIgnoreCase(n)) return NickResult.TAKEN;
        }
        synchronized (s) { s.profile.nickname = n; }
        return FileManager.write(FileManager.profileFile(s.profile.username), s.profile) ? NickResult.OK : NickResult.IO_ERROR;
    }

    public static boolean deleteAccount(String username) {
        return FileManager.deleteRecursive(FileManager.userDir(username));
    }

    public static Session openSession(String username) {
        UserProfile p = FileManager.read(FileManager.profileFile(username), UserProfile.class);
        if (p == null) return null;
        UserPreferences prefs = FileManager.read(FileManager.prefsFile(username), UserPreferences.class);
        if (prefs == null) { prefs = new UserPreferences(); FileManager.write(FileManager.prefsFile(username), prefs); }
        UserStats stats = FileManager.read(FileManager.statsFile(username), UserStats.class);
        if (stats == null) { stats = new UserStats(); FileManager.write(FileManager.statsFile(username), stats); }
        FileManager.slotsDir(username).mkdirs();
        p.previousSession = p.lastSession;
        p.lastSession = System.currentTimeMillis();
        FileManager.write(FileManager.profileFile(username), p);
        return new Session(p, prefs, stats);
    }
}
