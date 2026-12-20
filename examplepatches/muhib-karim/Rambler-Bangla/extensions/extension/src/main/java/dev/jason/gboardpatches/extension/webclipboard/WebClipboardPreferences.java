package dev.jason.gboardpatches.extension.webclipboard;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.SecureRandom;
import java.util.List;

public final class WebClipboardPreferences {
    public static final String PREF_FILE = "gboard_web_clipboard", PREF_KEY_ENABLED = "pref_web_clipboard_enabled",
            PREF_KEY_PORT = "pref_web_clipboard_port", PREF_KEY_RUNTIME_ACTIVE = "pref_web_clipboard_runtime_active",
            PREF_KEY_PAIRING_REQUIRED = "pref_web_clipboard_pairing_required", PREF_KEY_PAIRING_CODE = "pref_web_clipboard_pairing_code",
            PREF_KEY_LOOPBACK_INGRESS_TOKEN = "pref_web_clipboard_loopback_ingress_token",
            PREF_KEY_PAIRING_BLOCK_HISTORY = "pref_web_clipboard_pairing_block_history";
    public static final boolean DEFAULT_ENABLED = false, DEFAULT_RUNTIME_ACTIVE = false, DEFAULT_PAIRING_REQUIRED = true;
    public static final int DEFAULT_PORT = 8080;
    public static final String DEFAULT_PAIRING_CODE = "0000", DEFAULT_LOOPBACK_INGRESS_TOKEN = "";

    private static final int TOKEN_BYTES = 32;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Object HISTORY_LOCK = new Object();

    private WebClipboardPreferences() {}

    public static SharedPreferences preferences(Context context) {
        Context app = context != null && context.getApplicationContext() != null ? context.getApplicationContext() : context;
        SharedPreferences prefs = app.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
        ensureDefaults(prefs);
        return prefs;
    }

    public static void ensureDefaults(SharedPreferences prefs) {
        if (prefs == null) return;
        SharedPreferences.Editor ed = null;
        if (!prefs.contains(PREF_KEY_ENABLED)) ed = edit(ed, prefs).putBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED);
        if (!prefs.contains(PREF_KEY_PORT)) ed = edit(ed, prefs).putInt(PREF_KEY_PORT, DEFAULT_PORT);
        if (!prefs.contains(PREF_KEY_RUNTIME_ACTIVE)) ed = edit(ed, prefs).putBoolean(PREF_KEY_RUNTIME_ACTIVE, DEFAULT_RUNTIME_ACTIVE);
        if (!prefs.contains(PREF_KEY_PAIRING_REQUIRED)) ed = edit(ed, prefs).putBoolean(PREF_KEY_PAIRING_REQUIRED, DEFAULT_PAIRING_REQUIRED);
        Object rawCode = prefs.getAll().get(PREF_KEY_PAIRING_CODE);
        if (!(rawCode instanceof String code) || !WebClipboardPairingCodePolicy.isValid(code)) {
            ed = edit(ed, prefs).putString(PREF_KEY_PAIRING_CODE, WebClipboardPairingCodePolicy.generate(RANDOM));
        }
        Object rawToken = prefs.getAll().get(PREF_KEY_LOOPBACK_INGRESS_TOKEN);
        String token = rawToken instanceof String s && ClipboardSyncLoopbackAuth.isUsableToken(s) ? s : nextToken();
        if (!(rawToken instanceof String) || !token.equals(rawToken)) ed = edit(ed, prefs).putString(PREF_KEY_LOOPBACK_INGRESS_TOKEN, token);
        if (ed != null) ed.commit();
    }

    public static boolean isEnabled(SharedPreferences p) { ensureDefaults(p); return readEnabled(p); }

    public static boolean readEnabled(SharedPreferences p) {
        if (p == null) return DEFAULT_ENABLED;
        Boolean explicit = readExplicitEnabledState(p);
        if (explicit != null) return explicit;
        try { return p.getBoolean(PREF_KEY_ENABLED, DEFAULT_ENABLED); } catch (Throwable ignored) { return DEFAULT_ENABLED; }
    }

    public static Boolean readExplicitEnabledState(SharedPreferences p) { return p == null ? null : readBool(p.getAll().get(PREF_KEY_ENABLED)); }
    public static void setEnabled(SharedPreferences p, boolean v) { if (p != null) p.edit().putBoolean(PREF_KEY_ENABLED, v).commit(); }
    public static int getPort(SharedPreferences p) { ensureDefaults(p); return readPort(p); }

    public static int readPort(SharedPreferences p) {
        if (p == null) return DEFAULT_PORT;
        Object raw = p.getAll().get(PREF_KEY_PORT);
        if (raw instanceof Number n) return sanitizePort(n.intValue());
        if (raw instanceof String s) try { return sanitizePort(Integer.parseInt(s)); } catch (NumberFormatException ignored) {}
        return DEFAULT_PORT;
    }

    public static void setPort(SharedPreferences p, int port) { if (p != null) p.edit().putInt(PREF_KEY_PORT, sanitizePort(port)).commit(); }
    public static boolean isRuntimeActive(SharedPreferences p) { ensureDefaults(p); return readRuntimeActive(p); }
    public static boolean readRuntimeActive(SharedPreferences p) { Boolean v = p == null ? null : readBool(p.getAll().get(PREF_KEY_RUNTIME_ACTIVE)); return v != null ? v : DEFAULT_RUNTIME_ACTIVE; }
    public static void setRuntimeActive(SharedPreferences p, boolean v) { if (p != null) p.edit().putBoolean(PREF_KEY_RUNTIME_ACTIVE, v).commit(); }

    public static boolean isPairingRequired(SharedPreferences p) {
        ensureDefaults(p);
        Boolean v = p == null ? null : readBool(p.getAll().get(PREF_KEY_PAIRING_REQUIRED));
        return v != null ? v : DEFAULT_PAIRING_REQUIRED;
    }

    public static void setPairingRequired(SharedPreferences p, boolean req) { if (p != null) p.edit().putBoolean(PREF_KEY_PAIRING_REQUIRED, req).commit(); }

    public static String getPairingCode(SharedPreferences p) {
        Object raw = p == null ? null : p.getAll().get(PREF_KEY_PAIRING_CODE);
        return sanitizePairingCode(raw instanceof String s ? s : null);
    }

    public static void setPairingCode(SharedPreferences p, String code) {
        if (p != null && isValidPairingCode(code)) p.edit().putString(PREF_KEY_PAIRING_CODE, code.trim()).commit();
    }

    public static boolean isValidPairingCode(String code) { return code != null && WebClipboardPairingCodePolicy.isValid(code.trim()); }

    public static String regeneratePairingCode(SharedPreferences p) {
        String next = WebClipboardPairingCodePolicy.generate(RANDOM); setPairingCode(p, next); return next;
    }

    public static String getLoopbackIngressToken(SharedPreferences p) {
        Object raw = p == null ? null : p.getAll().get(PREF_KEY_LOOPBACK_INGRESS_TOKEN);
        return raw instanceof String s && ClipboardSyncLoopbackAuth.isUsableToken(s) ? s : DEFAULT_LOOPBACK_INGRESS_TOKEN;
    }

    public static void setLoopbackIngressToken(SharedPreferences p, String token) {
        if (p != null) p.edit().putString(PREF_KEY_LOOPBACK_INGRESS_TOKEN, ClipboardSyncLoopbackAuth.isUsableToken(token) ? token : nextToken()).commit();
    }

    public static int sanitizePort(int port) { return port >= 1 && port <= 65535 ? port : DEFAULT_PORT; }
    public static String sanitizePairingCode(String code) { return isValidPairingCode(code) ? code.trim() : DEFAULT_PAIRING_CODE; }

    public static void recordPairingBlock(SharedPreferences p, String source, long blockedAtWallMs) {
        if (p == null) return;
        synchronized (HISTORY_LOCK) {
            p.edit().putString(PREF_KEY_PAIRING_BLOCK_HISTORY,
                    WebClipboardPairingBlockHistory.recordBlock(readHistory(p), source, blockedAtWallMs)).commit();
        }
    }

    public static List<WebClipboardPairingBlockHistory.Entry> getPairingBlockHistory(SharedPreferences p, long nowWallMs) {
        return WebClipboardPairingBlockHistory.parse(readHistory(p), nowWallMs);
    }

    private static String readHistory(SharedPreferences p) { Object r = p == null ? null : p.getAll().get(PREF_KEY_PAIRING_BLOCK_HISTORY); return r instanceof String s ? s : ""; }
    private static SharedPreferences.Editor edit(SharedPreferences.Editor ed, SharedPreferences p) { return ed != null ? ed : p.edit(); }
    private static Boolean readBool(Object raw) { return raw instanceof Boolean b ? b : (raw instanceof String s ? Boolean.parseBoolean(s) : null); }
    private static String nextToken() { byte[] b = new byte[TOKEN_BYTES]; RANDOM.nextBytes(b); return ClipboardSyncLoopbackAuth.hex(b); }
}
