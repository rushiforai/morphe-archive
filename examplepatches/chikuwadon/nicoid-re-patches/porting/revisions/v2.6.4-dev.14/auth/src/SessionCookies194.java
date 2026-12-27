package e.e.a;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Date;
import java.net.URL;
import java.io.IOException;
import org.apache.http.client.CookieStore;
import org.apache.http.cookie.Cookie;
import nicoid.network238.SessionStore258;

/** One process-local credential boundary. No network in read/restore/generation methods. */
public final class SessionCookies194 {
    private static final Object AUTH = new Object();
    private static final byte[] SALT = new byte[16];
    private static SharedPreferences prefs;
    private static boolean initialized, disabled, rejected;
    private static long generation, failedAt = -6000, failedEpoch = -1;
    private static byte[] savedKey, legacyKey;
    private static CookieStore canonical;
    static { new SecureRandom().nextBytes(SALT); }
    private SessionCookies194() {}

    private static byte[] hash(String a, String b) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(SALT);
            byte[] bytes = a.getBytes(StandardCharsets.UTF_8);
            md.update((byte)(bytes.length >>> 24)); md.update((byte)(bytes.length >>> 16));
            md.update((byte)(bytes.length >>> 8)); md.update((byte)bytes.length);
            md.update(bytes);
            Arrays.fill(bytes, (byte)0);
            bytes = b.getBytes(StandardCharsets.UTF_8);
            md.update(bytes);
            Arrays.fill(bytes, (byte)0);
            return md.digest();
        } catch (Exception impossible) { throw new IllegalStateException("Session digest unavailable"); }
    }
    private static String saved() { String s = prefs == null ? "" : prefs.getString("save_cookie", ""); return s == null ? "" : s; }
    private static String setting(String key) { String s = prefs == null ? "" : prefs.getString(key, ""); return s == null ? "" : s; }
    private static boolean valid(CookieStore store) {
        if (store == null) return false;
        Date now = new Date();
        for (Cookie c : store.getCookies()) {
            if (c != null && "user_session".equals(c.getName()) && c.getValue() != null
                    && !c.getValue().trim().isEmpty() && !c.isExpired(now)) return true;
        }
        return false;
    }
    private static void clearOld(CookieStore next) {
        if (canonical != null && canonical != next) canonical.clear();
        if (v0.b != null && v0.b != canonical && v0.b != next) v0.b.clear();
        canonical = next;
        v0.b = next;
        v0.e = 0L;
    }
    // Fingerprint only the persisted session; credentials are read only for a real legacy login.
    private static void observe(SharedPreferences next) {
        if (next == null) return;
        boolean off = next.getBoolean("nologin", true);
        String value = next.getString("save_cookie", "");
        if (value == null) value = "";
        byte[] key = hash(value, "");
        if (!initialized || prefs != next || disabled != off || !Arrays.equals(savedKey,key)) {
            boolean wasInitialized = initialized;
            // A current native store installed by a legitimate login before observation may be kept
            // only if it is the exact persisted session. Never reassign an arbitrary preferred store.
            CookieStore live = v0.b;
            // Account switching to a different cookie must not retain an old store.
            boolean exact = !off && valid(live) && !value.isEmpty() && value.equals(v0.a(live));
            boolean initialLive = !wasInitialized && !off && value.isEmpty() && valid(live);
            clearOld(exact || initialLive ? live : null);
            if (wasInitialized) ModernPlayback.latestWatch = null;
            prefs = next; disabled = off; savedKey = key;
            initialized = true; rejected = false; generation++;
            failedEpoch = -1;
        }
    }
    private static void observe(Context context) {
        observe(PreferenceManager.getDefaultSharedPreferences(context));
    }
    public static synchronized long generation314(Context context) {
        observe(context);
        return generation;
    }
    public static synchronized long currentGeneration314() {
        observe(prefs);
        return generation;
    }
    private static CookieStore canonicalLocked() {
        if (prefs == null || disabled || rejected) return null;
        String value = saved();
        if (canonical != null) {
            if (valid(canonical) && v0.b == canonical) return canonical;
            // Do not resurrect the identical persistent cookie after the in-memory one expires.
            if (!valid(canonical)) {
                rejected = true; generation++;
                ModernPlayback.latestWatch = null;
                clearOld(null);
                return null;
            }
            canonical.clear();
            canonical = null;
        }
        if (value.isEmpty()) {
            // No persisted identity to establish authority. A pre-existing initial live store is
            // handled at observe(); a new unrelated store must not be promoted by a getter.
            return null;
        }
        CookieStore live = v0.b;
        if (!valid(live) || !value.equals(v0.a(live))) {
            live = v0.b(value);
        }
        if (!valid(live)) return null;
        canonical = live;
        v0.b = live;
        return live;
    }
    public static synchronized CookieStore local314(Context context) {
        observe(context);
        if (disabled) return new SessionStore258();
        CookieStore c = canonicalLocked();
        if (c != null && (!saved().isEmpty() || setting("login_mail").isEmpty() || setting("login_pass").isEmpty())) return c;
        if (!saved().isEmpty() || rejected) return null;
        // Legacy login only when both credentials are configured. No false "logged in" state.
        if (setting("login_mail").isEmpty() || setting("login_pass").isEmpty()) return new SessionStore258();
        return null;
    }
    public static synchronized boolean needsLegacy314(Context context) {
        observe(context);
        return !disabled && !rejected && saved().isEmpty()
                && !setting("login_mail").isEmpty() && !setting("login_pass").isEmpty()
                && !(failedEpoch == generation && SystemClock.elapsedRealtime() - failedAt < 5000);
    }
    // Worker-only. Keep the short state lock out of network calls.
    public static CookieStore acquire314(Context context) {
        CookieStore local = local314(context);
        if (local != null) return local;
        synchronized (AUTH) {
            local = local314(context);
            if (local != null || !needsLegacy314(context)) return local;
            long epoch;
            synchronized (SessionCookies194.class) {
                observe(context);
                if (!needsLegacy314(context)) return null;
                epoch = generation;
                legacyKey = hash(setting("login_mail"), setting("login_pass"));
            }
            try {
                CookieStore result = v0.legacyLogin314(context, epoch);
                synchronized (SessionCookies194.class) {
                    observe(context);
                    if (result != null && valid(result) && canonical == result && v0.b == result) return result;
                    if (generation == epoch) {
                        failedEpoch = epoch; failedAt = SystemClock.elapsedRealtime();
                    }
                    // Late legacy results cannot replace new account state.
                    return null;
                }
            } finally {
                synchronized (SessionCookies194.class) {
                    if (legacyKey != null) Arrays.fill(legacyKey, (byte)0);
                    legacyKey = null;
                }
            }
        }
    }
    // Before sending credentials, compare the same short-lived login snapshot again.
    public static synchronized boolean legacyAllowed314(SharedPreferences candidatePrefs, long epoch) {
        if (prefs != candidatePrefs) return false;
        observe(prefs);
        return epoch == generation && !disabled && !rejected
                && saved().isEmpty() && legacyKey != null
                && Arrays.equals(legacyKey, hash(setting("login_mail"), setting("login_pass")));
    }
    // Called only by the old credential login worker at its successful completion.
    public static synchronized CookieStore commitLegacy314(SharedPreferences candidatePrefs, long epoch, CookieStore candidate) {
        observe(candidatePrefs);
        if (!legacyAllowed314(candidatePrefs, epoch) || !valid(candidate)) return null;
        String serialized = v0.a(candidate);
        if (serialized.isEmpty() || !prefs.edit().putString("save_cookie", serialized).commit()) return null;
        clearOld(candidate);
        ModernPlayback.latestWatch = null;
        savedKey = hash(serialized,""); rejected = false; generation++; failedEpoch = -1;
        return candidate;
    }
    public static synchronized void initialize314(Context context) {
        observe(context);
        canonicalLocked();
    }
    public static synchronized String read314() {
        observe(prefs);
        CookieStore c = canonicalLocked();
        return valid(c) ? v0.a(c) : "";
    }
    public static synchronized String cookie(Context context, Object ignoredPreferred) {
        observe(context);
        return read314();
    }
    static synchronized boolean hasSession257(Context context) {
        observe(context);
        return canonicalLocked() != null;
    }
    // Caller must have attached a real authenticated header and a positive server response code.
    // 403 is not an auth expiry indication; no retry or automatic login on failure.
    public static synchronized void status314(long epoch, int status) {
        observe(prefs);
        if (status != 401 || generation != epoch || disabled || rejected || !valid(canonical)) return;
        rejected = true; generation++;
        ModernPlayback.latestWatch = null;
        clearOld(null);
    }
    // Only authenticated Watch metadata is an account validity signal, not media/CDN entitlement.
    public static synchronized void watchStatus314(long epoch, int status, String header, URL url) throws IOException {
        if (header == null || header.isEmpty() || url == null || !"www.nicovideo.jp".equalsIgnoreCase(url.getHost())
                || !"https".equalsIgnoreCase(url.getProtocol()) || (url.getPort() != -1 && url.getPort() != 443)
                || url.getUserInfo() != null || !url.getPath().startsWith("/api/watch/v3/")) return;
        observe(prefs);
        if (generation != epoch) throw new IOException("Session changed");
        if (status == 401 && valid(canonical) && header.equals(v0.a(canonical))) {
            status314(epoch, status);
            throw new IOException("Authentication expired");
        }
    }
    public static synchronized boolean sameNative314(long epoch, boolean signedIn) {
        return !signedIn || same314(epoch);
    }
    public static synchronized boolean same314(long epoch) {
        observe(prefs);
        return generation == epoch;
    }
    public static synchronized void saveIfCurrent314(Context context, String source, long epoch) {
        observe(context);
        if (generation != epoch) throw new IllegalStateException("Session changed");
        saveExplicit314(context, source);
    }
    public static synchronized void saveExplicit314(Context context, String source) {
        observe(context);
        CookieStore c = v0.b(source);
        if (!valid(c) || !source.equals(v0.a(c))) throw new IllegalStateException("Invalid session");
        if (!prefs.edit().putString("save_cookie", source).putBoolean("nologin", false).commit())
            throw new IllegalStateException("Session save failed");
        clearOld(c); ModernPlayback.latestWatch = null; ModernPlayback.domandCookie = null; savedKey = hash(source,""); disabled = false; rejected = false;
        generation++; failedEpoch = -1;
    }
    public static synchronized void logoutExplicit314(Context context) {
        observe(context);
        if (!prefs.edit().remove("save_cookie").remove("login_mail").remove("login_pass")
                .putBoolean("nologin",true).putBoolean("nicoid_clear_web_login",true).commit())
            throw new IllegalStateException("Session logout failed");
        clearOld(null); ModernPlayback.latestWatch = null; ModernPlayback.domandCookie = null; savedKey = hash("",""); disabled = true; rejected = false;
        generation++; failedEpoch = -1;
    }
}
