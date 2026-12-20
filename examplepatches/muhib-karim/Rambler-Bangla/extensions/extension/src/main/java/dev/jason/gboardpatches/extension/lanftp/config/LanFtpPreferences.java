package dev.jason.gboardpatches.extension.lanftp.config;

import android.content.*;
import java.util.*;
import java.util.function.Consumer;
import dev.jason.gboardpatches.extension.lanftp.android.LanFtpServerConfigSnapshot;
import dev.jason.gboardpatches.extension.lanftp.runtime.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

public final class LanFtpPreferences {
    public static final String PREF_FILE = "lan_ftp_settings", PREF_KEY_ENABLED = "pref_lan_ftp_enabled",
            PREF_KEY_CONTROL_PORT = "pref_lan_ftp_control_port", PREF_KEY_PASSIVE_PORT_START = "pref_lan_ftp_passive_port_start",
            PREF_KEY_PASSIVE_PORT_END = "pref_lan_ftp_passive_port_end", PREF_KEY_ROOT_TREE_URI = "pref_lan_ftp_root_tree_uri",
            PREF_KEY_READ_ONLY = "pref_lan_ftp_read_only", PREF_KEY_PASSWORD = "pref_lan_ftp_password",
            PREF_KEY_PASSWORD_REVISION = "pref_lan_ftp_password_revision", PREF_KEY_ALLOW_ANONYMOUS = "pref_lan_ftp_allow_anonymous";
    private static final String REMOVED_CRED_GEN = "pref_lan_ftp_credential_generation",
            REMOVED_META_KEY = "pref_lan_ftp_metadata_auth_key", PREF_KEY_DEDICATED_READY = "pref_lan_ftp_dedicated_storage_ready";

    private static final Set<String> FTP_PREFERENCE_KEYS = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
            PREF_KEY_ENABLED, PREF_KEY_CONTROL_PORT, PREF_KEY_PASSIVE_PORT_START, PREF_KEY_PASSIVE_PORT_END,
            PREF_KEY_ROOT_TREE_URI, PREF_KEY_READ_ONLY, PREF_KEY_PASSWORD, PREF_KEY_PASSWORD_REVISION, PREF_KEY_ALLOW_ANONYMOUS)));
    private static final Set<String> LEGACY_KEYS = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
            PREF_KEY_ENABLED, PREF_KEY_CONTROL_PORT, PREF_KEY_PASSIVE_PORT_START, PREF_KEY_PASSIVE_PORT_END,
            PREF_KEY_ROOT_TREE_URI, PREF_KEY_READ_ONLY, PREF_KEY_PASSWORD, PREF_KEY_PASSWORD_REVISION, PREF_KEY_ALLOW_ANONYMOUS,
            REMOVED_CRED_GEN, REMOVED_META_KEY)));

    public static final boolean DEFAULT_ENABLED = false, DEFAULT_READ_ONLY = false, DEFAULT_ALLOW_ANONYMOUS = true;
    public static final int DEFAULT_CONTROL_PORT = 2121, DEFAULT_PASSIVE_PORT_START = 50000, DEFAULT_PASSIVE_PORT_END = 50009,
            DEFAULT_MAX_SESSIONS = 4, DEFAULT_CONTROL_SESSION_IDLE_TIMEOUT_SECONDS = 5 * 60;
    public static final String SHARED_STORAGE_ROOT_URI = "file:///sdcard", DEFAULT_ROOT_TREE_URI = SHARED_STORAGE_ROOT_URI,
            DEFAULT_USERNAME = LanFtpCredentialPolicy.USERNAME;
    public static final long DEFAULT_IDLE_TIMEOUT_MS = 15L * 60_000L;

    private LanFtpPreferences() {}

    public static SharedPreferences preferences(Context context) {
        SharedPreferences dedicated = null;
        try {
            Context app = context == null ? null : (context.getApplicationContext() == null ? context : context.getApplicationContext());
            if (app == null) return null;
            SharedPreferences legacy = app.getSharedPreferences(GboardPatchesSettings.PREF_FILE, Context.MODE_PRIVATE);
            dedicated = app.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
            migrateLegacyPreferences(legacy, dedicated);
        } catch (Throwable ignored) {}
        ensureDefaults(dedicated);
        return dedicated;
    }

    static Set<String> ftpPreferenceKeys() { return FTP_PREFERENCE_KEYS; }

    private static void migrateLegacyPreferences(SharedPreferences legacy, SharedPreferences dedicated) {
        if (dedicated == null || legacy == null || legacy == dedicated) return;
        try {
            if (!dedicated.getBoolean(PREF_KEY_DEDICATED_READY, false)) {
                Map<String, ?> lv = legacy.getAll();
                SharedPreferences.Editor ed = dedicated.edit();
                if (lv != null) for (String k : FTP_PREFERENCE_KEYS) {
                    Object v = lv.get(k);
                    if (v instanceof Boolean b) ed.putBoolean(k, b);
                    else if (v instanceof Number n) ed.putInt(k, n.intValue());
                    else if (v instanceof String s) ed.putString(k, s);
                }
                if (!ed.putBoolean(PREF_KEY_DEDICATED_READY, true).commit()) return;
            }
            SharedPreferences.Editor cleanup = legacy.edit();
            for (String k : LEGACY_KEYS) cleanup.remove(k);
            cleanup.commit();
        } catch (Throwable ignored) {}
    }

    public static void ensureDefaults(SharedPreferences prefs) {
        if (prefs == null) return;
        try {
            Map<String, ?> vals = prefs.getAll(); SharedPreferences.Editor ed = prefs.edit();
            boolean changed = removeIfPresent(vals, ed, REMOVED_CRED_GEN) | removeIfPresent(vals, ed, REMOVED_META_KEY)
                    | ensureBoolDefault(vals, ed, PREF_KEY_ENABLED, DEFAULT_ENABLED)
                    | ensureIntDefault(vals, ed, PREF_KEY_CONTROL_PORT, DEFAULT_CONTROL_PORT)
                    | ensureIntDefault(vals, ed, PREF_KEY_PASSIVE_PORT_START, DEFAULT_PASSIVE_PORT_START)
                    | ensureIntDefault(vals, ed, PREF_KEY_PASSIVE_PORT_END, DEFAULT_PASSIVE_PORT_END)
                    | ensureBoolDefault(vals, ed, PREF_KEY_READ_ONLY, DEFAULT_READ_ONLY)
                    | ensureBoolDefault(vals, ed, PREF_KEY_ALLOW_ANONYMOUS, DEFAULT_ALLOW_ANONYMOUS);
            Object root = vals.get(PREF_KEY_ROOT_TREE_URI);
            if (!(root instanceof String s) || s.trim().isEmpty()) { ed.putString(PREF_KEY_ROOT_TREE_URI, DEFAULT_ROOT_TREE_URI); changed = true; }
            if (!LanFtpCredentialPolicy.isValidPassword(vals.get(PREF_KEY_PASSWORD) instanceof String ps ? ps : null)) {
                ed.putString(PREF_KEY_PASSWORD, LanFtpCredentialPolicy.newPassword())
                        .putLong(PREF_KEY_PASSWORD_REVISION, nextRevision(asLong(vals.get(PREF_KEY_PASSWORD_REVISION), 0L)));
                changed = true;
            } else if (!(vals.get(PREF_KEY_PASSWORD_REVISION) instanceof Number)) { ed.putLong(PREF_KEY_PASSWORD_REVISION, 1L); changed = true; }
            if (changed) ed.commit();
        } catch (Throwable ignored) {}
    }

    private static boolean removeIfPresent(Map<String, ?> vals, SharedPreferences.Editor ed, String k) { if (!vals.containsKey(k)) return false; ed.remove(k); return true; }
    private static boolean ensureBoolDefault(Map<String, ?> vals, SharedPreferences.Editor ed, String k, boolean d) { if (vals.get(k) instanceof Boolean) return false; ed.putBoolean(k, d); return true; }
    private static boolean ensureIntDefault(Map<String, ?> vals, SharedPreferences.Editor ed, String k, int d) { if (vals.get(k) instanceof Number) return false; ed.putInt(k, d); return true; }

    public static Snapshot read(SharedPreferences prefs) {
        ensureDefaults(prefs);
        if (prefs == null) return fallbackSnapshot();
        try {
            Map<String, ?> v = prefs.getAll();
            int port = sanitizePort(asInt(v.get(PREF_KEY_CONTROL_PORT), DEFAULT_CONTROL_PORT));
            int pStart = asInt(v.get(PREF_KEY_PASSIVE_PORT_START), DEFAULT_PASSIVE_PORT_START);
            int pEnd = asInt(v.get(PREF_KEY_PASSIVE_PORT_END), DEFAULT_PASSIVE_PORT_END);
            if (!LanFtpPortPolicy.isValidRange(port, pStart, pEnd)) {
                pStart = DEFAULT_PASSIVE_PORT_START; pEnd = DEFAULT_PASSIVE_PORT_END;
                if (!LanFtpPortPolicy.isValidRange(port, pStart, pEnd)) port = DEFAULT_CONTROL_PORT;
            }
            String persistedRoot = v.get(PREF_KEY_ROOT_TREE_URI) instanceof String rs ? rs : null;
            boolean validRoot = isSupportedRoot(persistedRoot);
            String password = LanFtpCredentialPolicy.normalizePassword(v.get(PREF_KEY_PASSWORD) instanceof String ps ? ps : null);
            boolean enabled = validRoot && !password.isEmpty() && LanFtpPortPolicy.isValidPort(port) && asBool(v.get(PREF_KEY_ENABLED), DEFAULT_ENABLED);
            return new Snapshot(enabled, port, sanitizeRootTreeUri(persistedRoot), !validRoot || asBool(v.get(PREF_KEY_READ_ONLY), DEFAULT_READ_ONLY),
                    DEFAULT_USERNAME, password, Math.max(1L, asLong(v.get(PREF_KEY_PASSWORD_REVISION), 1L)),
                    asBool(v.get(PREF_KEY_ALLOW_ANONYMOUS), DEFAULT_ALLOW_ANONYMOUS), pStart, pEnd, DEFAULT_MAX_SESSIONS, DEFAULT_IDLE_TIMEOUT_MS);
        } catch (Throwable ignored) { return fallbackSnapshot(); }
    }

    public static boolean setEnabled(SharedPreferences prefs, boolean enabled) {
        Snapshot s = read(prefs);
        return commit(prefs, e -> e.putBoolean(PREF_KEY_ENABLED, enabled && !s.rootTreeUri.isEmpty() && LanFtpCredentialPolicy.isValidPassword(s.password)));
    }

    public static boolean write(SharedPreferences prefs, LanFtpServerConfigSnapshot req) {
        if (prefs == null || req == null || !isSupportedRoot(req.rootTreeUri())
                || !LanFtpCredentialPolicy.isValidPassword(req.password())
                || !LanFtpPortPolicy.isValidRange(req.controlPort(), req.passivePortStart(), req.passivePortEnd())) return false;
        Snapshot cur = read(prefs);
        if (!cur.password.equals(req.password()) || cur.passwordRevision != req.passwordRevision()) return false;
        return commit(prefs, e -> e.putBoolean(PREF_KEY_ENABLED, req.enabled() && !req.rootTreeUri().isEmpty())
                .putInt(PREF_KEY_CONTROL_PORT, req.controlPort()).putInt(PREF_KEY_PASSIVE_PORT_START, req.passivePortStart())
                .putInt(PREF_KEY_PASSIVE_PORT_END, req.passivePortEnd()).putString(PREF_KEY_ROOT_TREE_URI, sanitizeRootTreeUri(req.rootTreeUri()))
                .putBoolean(PREF_KEY_READ_ONLY, req.readOnly()).putBoolean(PREF_KEY_ALLOW_ANONYMOUS, req.allowAnonymous()));
    }

    public static boolean setControlPort(SharedPreferences p, int port) {
        Snapshot s = read(p);
        return LanFtpPortPolicy.isValidRange(port, s.passivePortStart, s.passivePortEnd) && commit(p, e -> e.putInt(PREF_KEY_CONTROL_PORT, port));
    }

    public static boolean setPassivePortRange(SharedPreferences p, int s, int e) {
        return LanFtpPortPolicy.isValidRange(read(p).controlPort, s, e) && commit(p, ed -> ed.putInt(PREF_KEY_PASSIVE_PORT_START, s).putInt(PREF_KEY_PASSIVE_PORT_END, e));
    }

    public static boolean setRootTreeUri(SharedPreferences p, String u) { return isSupportedRoot(u) && commit(p, e -> e.putString(PREF_KEY_ROOT_TREE_URI, sanitizeRootTreeUri(u))); }
    public static boolean setReadOnly(SharedPreferences p, boolean ro) { return commit(p, e -> e.putBoolean(PREF_KEY_READ_ONLY, ro)); }
    public static boolean setAllowAnonymous(SharedPreferences p, boolean anon) { return commit(p, e -> e.putBoolean(PREF_KEY_ALLOW_ANONYMOUS, anon)); }

    public static boolean setPassword(SharedPreferences p, String pw) {
        String safe = LanFtpCredentialPolicy.normalizePassword(pw);
        if (safe.isEmpty()) return false;
        Snapshot cur = read(p);
        return safe.equals(cur.password) || commit(p, e -> e.putString(PREF_KEY_PASSWORD, safe).putLong(PREF_KEY_PASSWORD_REVISION, nextRevision(cur.passwordRevision)));
    }

    public static String regeneratePassword(SharedPreferences p) {
        Snapshot cur = read(p); String next;
        do { next = LanFtpCredentialPolicy.newPassword(); } while (next.equals(cur.password));
        String chosen = next;
        return commit(p, e -> e.putString(PREF_KEY_PASSWORD, chosen).putLong(PREF_KEY_PASSWORD_REVISION, nextRevision(cur.passwordRevision))) ? chosen : "";
    }

    public static int sanitizePort(int port) { return LanFtpPortPolicy.isValidPort(port) ? port : DEFAULT_CONTROL_PORT; }
    public static String sanitizeRootTreeUri(String v) { String t = v == null ? "" : v.trim(); return SHARED_STORAGE_ROOT_URI.equals(t) || t.startsWith("content://") ? t : DEFAULT_ROOT_TREE_URI; }
    public static boolean isSharedStorageRoot(String v) { return SHARED_STORAGE_ROOT_URI.equals(v == null ? "" : v.trim()); }
    public static boolean isSupportedRoot(String v) { if (v == null) return false; String t = v.trim(); return SHARED_STORAGE_ROOT_URI.equals(t) || t.startsWith("content://"); }

    private static boolean commit(SharedPreferences p, Consumer<SharedPreferences.Editor> edit) {
        if (p == null) return false;
        try { SharedPreferences.Editor e = p.edit(); edit.accept(e); return e.commit(); } catch (Throwable ignored) { return false; }
    }

    private static int asInt(Object v, int fb) { return v instanceof Number n ? n.intValue() : fb; }
    private static boolean asBool(Object v, boolean fb) { return v instanceof Boolean b ? b : fb; }
    private static long asLong(Object v, long fb) { return v instanceof Number n ? n.longValue() : fb; }
    private static long nextRevision(long r) { return r == Long.MAX_VALUE ? 1L : Math.max(1L, r + 1L); }

    private static Snapshot fallbackSnapshot() {
        return new Snapshot(DEFAULT_ENABLED, DEFAULT_CONTROL_PORT, DEFAULT_ROOT_TREE_URI, DEFAULT_READ_ONLY, DEFAULT_USERNAME, "",
                0L, DEFAULT_ALLOW_ANONYMOUS, DEFAULT_PASSIVE_PORT_START, DEFAULT_PASSIVE_PORT_END, DEFAULT_MAX_SESSIONS, DEFAULT_IDLE_TIMEOUT_MS);
    }

    public static final class Snapshot {
        public final boolean enabled, readOnly, allowAnonymous;
        public final int controlPort, passivePortStart, passivePortEnd, maxSessions;
        public final String rootTreeUri, username, password;
        public final long passwordRevision, idleTimeoutMs;

        public Snapshot(boolean e, int cp, String r, boolean ro, String u, String pw, int ps, int pe, int ms, long it) { this(e, cp, r, ro, u, pw, 1L, DEFAULT_ALLOW_ANONYMOUS, ps, pe, ms, it); }
        public Snapshot(boolean e, int cp, String r, boolean ro, String u, String pw, boolean anon, int ps, int pe, int ms, long it) { this(e, cp, r, ro, u, pw, 1L, anon, ps, pe, ms, it); }
        public Snapshot(boolean e, int cp, String r, boolean ro, String u, String pw, long rev, boolean anon, int ps, int pe, int ms, long it) {
            enabled = e; controlPort = cp; rootTreeUri = r == null ? "" : r; readOnly = ro;
            username = u == null ? DEFAULT_USERNAME : u; password = pw == null ? "" : pw; passwordRevision = Math.max(0L, rev);
            allowAnonymous = anon; passivePortStart = ps; passivePortEnd = pe; maxSessions = ms; idleTimeoutMs = it;
        }

        public LanFtpServerConfigSnapshot toConfigSnapshot() {
            return new LanFtpServerConfigSnapshot(enabled, controlPort, rootTreeUri, readOnly, username, password, passwordRevision, allowAnonymous, passivePortStart, passivePortEnd, maxSessions, idleTimeoutMs);
        }
    }
}
