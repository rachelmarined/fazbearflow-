package data;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() { }

    public static String newSalt() {
        byte[] b = new byte[16];
        RANDOM.nextBytes(b);
        return Base64.getEncoder().encodeToString(b);
    }

    public static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes(StandardCharsets.UTF_8));
            byte[] h = md.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean matches(String password, String salt, String expectedHash) {
        return MessageDigest.isEqual(hash(password, salt).getBytes(StandardCharsets.UTF_8),
                expectedHash.getBytes(StandardCharsets.UTF_8));
    }

    public static boolean hasLength(String p) { return p.length() >= 8; }
    public static boolean hasUpper(String p) { return p.chars().anyMatch(Character::isUpperCase); }
    public static boolean hasLower(String p) { return p.chars().anyMatch(Character::isLowerCase); }
    public static boolean hasDigit(String p) { return p.chars().anyMatch(Character::isDigit); }
    public static boolean hasSymbol(String p) { return p.chars().anyMatch(c -> !Character.isLetterOrDigit(c) && !Character.isWhitespace(c)); }

    public static boolean isValid(String p) {
        return hasLength(p) && hasUpper(p) && hasLower(p) && hasDigit(p) && hasSymbol(p);
    }
}
