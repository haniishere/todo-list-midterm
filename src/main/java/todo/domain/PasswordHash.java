package todo.domain;

import java.security.*;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public record PasswordHash(String value) {
    private static final int ITERATIONS = 120_000;
    public static PasswordHash create(String password) {
        if (password == null || password.isBlank() ||
            password.codePointCount(0, password.length()) < 8)
            throw new RuleViolation("Password must have at least 8 characters.");
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return new PasswordHash(Base64.getEncoder().encodeToString(salt) + ":" +
                Base64.getEncoder().encodeToString(derive(password, salt)));
    }
    public boolean matches(String password) {
        if (password == null) return false;
        String[] parts = value.split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, derive(password, salt));
    }
    private static byte[] derive(String password, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing unavailable.", e);
        } finally { spec.clearPassword(); }
    }
    @Override public String toString() { return "[redacted]"; }
}
