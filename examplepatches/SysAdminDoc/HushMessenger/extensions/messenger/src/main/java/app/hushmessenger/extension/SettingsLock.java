/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.function.LongSupplier;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * A lock for HushMessenger's own settings (#356), apart from Messenger's App lock, which locks the whole app. With it on,
 * every way into settings (the Menu tab row, the logo's long press, the launcher shortcut and drawer entry, a reopen
 * after a restart) asks for the PIN or password first, or the phone's fingerprint or face where it has one.
 *
 * <p>The PIN or password is kept as a salted PBKDF2 hash, after HushGram's PinLock, in a store of its own that no backup
 * file, Copy setup or problem report reads. Each wrong try waits longer than the one before, and the count and the wait
 * outlast a restart. Nothing can read the PIN back: clearing Messenger's data in Android's app settings removes the lock,
 * along with every other setting and the sign-in.
 *
 * <p>Once it opens, settings stay open for this run of Messenger until they close or stay out of sight longer than
 * {@link #AWAY_MS}, so a file picker or a trip to Android's settings doesn't ask again.
 */
final class SettingsLock {
    /** The lock's own store, which ChoicesBackup, SetupSummary and ProblemReport never open. */
    static final String STORE = "hushmessenger_lock";
    static final String HASH = "hash", MISSES = "misses", WAIT_UNTIL = "wait_until", BIOMETRICS = "biometrics";
    static final int MIN_LENGTH = 4, MAX_LENGTH = 64;
    static final int ITERATIONS = 120_000;
    static final String PREFIX = "pbkdf2-sha256";
    /** The first wrong try's wait, doubling with each one after, up to the longest. */
    static final long FIRST_WAIT_MS = 1_000, LONGEST_WAIT_MS = 5 * 60_000L;
    /** How long settings can be out of sight before they ask again. */
    static final long AWAY_MS = 2 * 60_000L;

    /** The clock a wrong try's wait runs on: the time of day, so it holds across a restart. Tests move it. */
    static volatile LongSupplier clock = System::currentTimeMillis;
    /** The clock settings' time out of sight runs on, which setting the time of day doesn't move. Tests move it. */
    static volatile LongSupplier elapsed = SystemClock::elapsedRealtime;

    private static final SecureRandom RANDOM = new SecureRandom();
    /** Whether the lock opened in this run, and when settings went out of sight, or -1 while they show. */
    private static boolean open;
    private static long awaySince = -1;

    private SettingsLock() { }

    static SharedPreferences store(Context context) {
        return context.getApplicationContext().getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    /** Whether a PIN or password is set. */
    static boolean on(Context context) {
        return parse(store(context).getString(HASH, null)) != null;
    }

    /** Whether opening settings has to ask first. */
    static boolean asks(Context context) {
        return on(context) && !open;
    }

    /** Whether [secret] can be a PIN or password: 4 to 64 characters, not all spaces. */
    static boolean valid(CharSequence secret) {
        return secret != null && secret.length() >= MIN_LENGTH && secret.length() <= MAX_LENGTH && secret.toString().trim().length() > 0;
    }

    /** Sets [secret] as the PIN or password, forgetting earlier misses. False when it isn't valid or didn't save. */
    static boolean set(Context context, CharSequence secret) {
        String stored = hashed(secret);
        if (stored == null) return false;
        boolean saved = store(context).edit().putString(HASH, stored).putInt(MISSES, 0).putLong(WAIT_UNTIL, 0).commit();
        // Whoever just set it is already in.
        if (saved) open = true;
        return saved;
    }

    /** The stored hash as it is, for Undo after Turn off. Null while the lock is off. */
    static String saved(Context context) {
        String stored = store(context).getString(HASH, null);
        return parse(stored) != null ? stored : null;
    }

    /** Puts back a hash [saved] returned, so Undo after Turn off locks with the same PIN or password. */
    static boolean restore(Context context, String stored) {
        if (parse(stored) == null) return false;
        return store(context).edit().putString(HASH, stored).commit();
    }

    /** Takes the lock off, misses and all. */
    static boolean off(Context context) {
        return store(context).edit().remove(HASH).remove(MISSES).remove(WAIT_UNTIL).commit();
    }

    /** Whether the phone's fingerprint or face may open the lock too. On unless turned off. */
    static boolean biometricsAllowed(Context context) {
        return store(context).getBoolean(BIOMETRICS, true);
    }

    static void allowBiometrics(Context context, boolean allowed) {
        store(context).edit().putBoolean(BIOMETRICS, allowed).apply();
    }

    enum Result { RIGHT, WRONG, WAIT }

    /** Checks [secret], counting a miss and starting its wait when it's wrong. RIGHT opens settings for this run. */
    static synchronized Result attempt(Context context, CharSequence secret) {
        if (waitLeft(context) > 0) return Result.WAIT;
        SharedPreferences prefs = store(context);
        if (matches(prefs.getString(HASH, null), secret)) {
            prefs.edit().putInt(MISSES, 0).putLong(WAIT_UNTIL, 0).apply();
            opened();
            return Result.RIGHT;
        }
        int misses = Math.max(0, prefs.getInt(MISSES, 0)) + 1;
        // Committed, so a restart right after can't skip the wait.
        prefs.edit().putInt(MISSES, misses).putLong(WAIT_UNTIL, clock.getAsLong() + waitAfter(misses)).commit();
        return Result.WRONG;
    }

    /** How long another try waits after [misses] wrong ones in a row: a second, then twice as long each time. */
    static long waitAfter(int misses) {
        if (misses <= 0) return 0;
        return Math.min(LONGEST_WAIT_MS, FIRST_WAIT_MS << Math.min(misses - 1, 20));
    }

    /** How long until another try, in ms; 0 when one can go now. A clock set back can't stretch it past one wait. */
    static synchronized long waitLeft(Context context) {
        SharedPreferences prefs = store(context);
        long until = prefs.getLong(WAIT_UNTIL, 0);
        if (until <= 0) return 0;
        long left = Math.min(until - clock.getAsLong(), waitAfter(prefs.getInt(MISSES, 0)));
        return Math.max(0, left);
    }

    /** The fingerprint, face or right PIN said yes: settings stay open for this run. */
    static void opened() {
        open = true;
        awaySince = -1;
    }

    /** Settings went out of sight. */
    static void away() {
        if (open) awaySince = elapsed.getAsLong();
    }

    /** Settings came back into sight: away too long, and the lock asks again. */
    static void back() {
        if (awaySince >= 0 && elapsed.getAsLong() - awaySince > AWAY_MS) open = false;
        awaySince = -1;
    }

    /** Settings closed for good: the next open asks. */
    static void closed() {
        open = false;
        awaySince = -1;
    }

    /** For tests: back to a fresh run, locked when a PIN is set. */
    static void forgetRun() {
        closed();
    }

    /** [secret] as the store keeps it, or null when it isn't valid or hashing failed. */
    static String hashed(CharSequence secret) {
        if (!valid(secret)) return null;
        try {
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            return PREFIX + "$" + ITERATIONS + "$" + hex(salt) + "$" + hex(hash(secret, salt, ITERATIONS));
        } catch (Exception error) {
            android.util.Log.w("HushMessenger", "Couldn't hash the settings lock: " + error.getClass().getSimpleName());
            return null;
        }
    }

    /** Whether [secret] is the one [stored] was made from. */
    static boolean matches(String stored, CharSequence secret) {
        String[] parts = parse(stored);
        if (parts == null || !valid(secret)) return false;
        try {
            return MessageDigest.isEqual(unhex(parts[3]), hash(secret, unhex(parts[2]), Integer.parseInt(parts[1])));
        } catch (Exception error) {
            android.util.Log.w("HushMessenger", "Couldn't check the settings lock: " + error.getClass().getSimpleName());
            return false;
        }
    }

    private static byte[] hash(CharSequence secret, byte[] salt, int iterations) throws Exception {
        char[] letters = new char[secret.length()];
        for (int i = 0; i < letters.length; i++) letters[i] = secret.charAt(i);
        PBEKeySpec spec = new PBEKeySpec(letters, salt, iterations, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
            Arrays.fill(letters, '\0');
        }
    }

    /** The stored value's four parts, or null when nothing is stored or it isn't one of ours. */
    private static String[] parse(String stored) {
        if (stored == null || stored.isEmpty()) return null;
        String[] parts = stored.split("\\$");
        if (parts.length != 4 || !PREFIX.equals(parts[0]) || parts[2].isEmpty() || parts[3].isEmpty()) return null;
        try {
            if (Integer.parseInt(parts[1]) < 1) return null;
        } catch (NumberFormatException bad) {
            return null;
        }
        return parts;
    }

    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) out.append(Character.forDigit((b >> 4) & 0xf, 16)).append(Character.forDigit(b & 0xf, 16));
        return out.toString();
    }

    private static byte[] unhex(String text) {
        if (text.length() % 2 != 0) throw new IllegalArgumentException("odd length");
        byte[] out = new byte[text.length() / 2];
        for (int i = 0; i < out.length; i++) {
            int high = Character.digit(text.charAt(2 * i), 16), low = Character.digit(text.charAt(2 * i + 1), 16);
            if (high < 0 || low < 0) throw new IllegalArgumentException("not hex");
            out[i] = (byte) ((high << 4) | low);
        }
        return out;
    }
}
