package com.courier.util;

import org.mindrot.jbcrypt.BCrypt;

/** BCrypt wrapper: passwords are only ever stored as salted hashes. */
public final class PasswordUtil {
    private static final String DUMMY_HASH = BCrypt.hashpw("not-a-real-password", BCrypt.gensalt(10));

    private PasswordUtil() { }

    public static String hash(String plain) { return BCrypt.hashpw(plain, BCrypt.gensalt(10)); }

    public static boolean verify(String plain, String hash) {
        try { return hash != null && BCrypt.checkpw(plain, hash); }
        catch (IllegalArgumentException e) { return false; }
    }

    /** Burns the same CPU time as a real check so unknown usernames cannot be detected by timing. */
    public static void fakeVerify(String plain) { BCrypt.checkpw(plain, DUMMY_HASH); }
}
