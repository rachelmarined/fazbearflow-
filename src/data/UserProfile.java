package data;

import java.io.Serializable;

public class UserProfile implements Serializable {
    private static final long serialVersionUID = 1L;

    public String username;
    public String fullName;
    public String passwordHash;
    public String salt;
    public long registeredAt;
    public long lastSession;
    public long previousSession;
    public String avatar = "n1/freddy";
    public int generalScore;
    public String nickname;

    public String displayName() {
        return nickname == null || nickname.isEmpty() ? username : nickname;
    }
}
