package app.showshin.extension.chesscom.account;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.webkit.CookieManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import app.showshin.extension.chesscom.Utils;
import app.showshin.extension.chesscom.misc.Network;

/**
 * Local-only, Android Keystore (AES-256-GCM) encrypted account vault in {@code no_backup}.
 * Passwords ({@code pref_password}) are never stored; authentication relies strictly on OAuth
 * session tokens, with a lightweight 24-hour background session check and silent token refresh.
 */
public final class AccountVault {
    static final String SESSION_PREFS = "com.chess.app.session_preferences";
    static final String CREDS_PREFS = "com.chess.app.login_credentials";
    static final long POLL_INTERVAL_MS = 24L * 60L * 60L * 1000L;

    private static final String[] SECRET_CRED_KEYS = {
        "pref_password", "pref_google_token", "pref_facebook_token",
    };

    private static final String VAULT_FILE = "morphe_accounts.enc";
    private static final String THEME_SETTINGS_FILE = "current_theme_settings.preferences_pb";
    private static final String KEY_ALIAS = "morphe_chesscom_accounts_v1";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String CIPHER_MODE = "AES/GCM/NoPadding";
    private static final int GCM_IV_BYTES = 12;
    private static final int GCM_TAG_BITS = 128;

    private static final String USER_CHECK_URL = "https://api.chess.com/v1/users";
    private static final String OAUTH_REFRESH_URL = "https://oauth.chess.com/token";
    private static final String OAUTH_CLIENT_ID = "1bc9f2f2-4961-11ed-8971-f9a8d47c7a48";
    private static final int HTTP_TIMEOUT_MS = 8_000;

    private static final Object LOCK = new Object();
    private static final AtomicBoolean POLLING = new AtomicBoolean(false);

    public static final class Account {
        public final String id;
        public final String username;
        public final String email;
        public final String avatarUrl;
        public final long savedAt;
        public long lastCheckedAt;
        public boolean expired;
        final JSONObject session;
        final JSONObject credentials;

        Account(String id, String username, String email, String avatarUrl,
                long savedAt, long lastCheckedAt, boolean expired,
                JSONObject session, JSONObject credentials) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.avatarUrl = avatarUrl;
            this.savedAt = savedAt;
            this.lastCheckedAt = lastCheckedAt;
            this.expired = expired;
            this.session = session;
            this.credentials = credentials;
        }
    }

    public interface PollCallback {
        void onDone(List<String> expiredUsernames, boolean changed);
    }

    private AccountVault() {}

    public static String currentAccountId(Context context) {
        if (context == null) return null;
        SharedPreferences sp = context.getSharedPreferences(SESSION_PREFS, Context.MODE_PRIVATE);
        if (sp.getBoolean("pref_is_guest", false)) return null;
        String username = trim(sp.getString("pref_username", ""));
        if (username.isEmpty()) return null;
        long uid = sp.getLong("pref_id", 0L);
        return accountKey(uid, username);
    }

    public static List<Account> list(Context context) {
        if (context == null) return Collections.emptyList();
        synchronized (LOCK) {
            return new ArrayList<>(readLocked(context));
        }
    }

    /** Snapshots the active account only if it is not yet in the vault (avoids UI-thread fsync). */
    public static void snapshotIfMissing(Context context) {
        if (context == null) return;
        String activeId = currentAccountId(context);
        if (activeId == null) return;
        for (Account a : list(context)) {
            if (activeId.equals(a.id)) return;
        }
        snapshotCurrent(context);
    }

    /** Captures the active Chess.com session into the encrypted vault (never storing passwords). */
    public static Account snapshotCurrent(Context context) {
        if (context == null) return null;
        SharedPreferences sessionSp = context.getSharedPreferences(SESSION_PREFS, Context.MODE_PRIVATE);
        if (sessionSp.getBoolean("pref_is_guest", false)) return null;

        String username = trim(sessionSp.getString("pref_username", ""));
        String access = trim(sessionSp.getString("pref_oauth_access_token", ""));
        String refresh = trim(sessionSp.getString("pref_oauth_refresh_token", ""));
        String sessionId = trim(sessionSp.getString("pref_session_id", ""));
        if (username.isEmpty() || (access.isEmpty() && refresh.isEmpty() && sessionId.isEmpty())) {
            return null;
        }

        long uid = sessionSp.getLong("pref_id", 0L);
        String id = accountKey(uid, username);
        String email = trim(sessionSp.getString("pref_email", ""));
        String avatar = trim(sessionSp.getString("pref_avatar_url", ""));
        long now = System.currentTimeMillis();

        SharedPreferences credsSp = context.getSharedPreferences(CREDS_PREFS, Context.MODE_PRIVATE);
        JSONObject sessionJson = serializePrefs(sessionSp.getAll(), false);
        JSONObject credsJson = sanitizeCredentials(serializePrefs(credsSp.getAll(), true), username, email);

        synchronized (LOCK) {
            List<Account> accounts = readLocked(context);
            long savedAt = now;
            int existingIndex = -1;
            for (int i = 0; i < accounts.size(); i++) {
                if (accounts.get(i).id.equals(id)) {
                    existingIndex = i;
                    savedAt = accounts.get(i).savedAt;
                    break;
                }
            }
            Account updated = new Account(id, username, email, avatar, savedAt, now, false, sessionJson, credsJson);
            if (existingIndex >= 0) accounts.set(existingIndex, updated);
            else accounts.add(updated);
            writeLocked(context, accounts);
            return updated;
        }
    }

    public static boolean remove(Context context, String accountId) {
        if (context == null || accountId == null) return false;
        synchronized (LOCK) {
            List<Account> accounts = readLocked(context);
            boolean removed = false;
            Iterator<Account> it = accounts.iterator();
            while (it.hasNext()) {
                if (accountId.equals(it.next().id)) {
                    it.remove();
                    removed = true;
                }
            }
            if (removed) writeLocked(context, accounts);
            return removed;
        }
    }

    /**
     * Switches the active Chess.com account cleanly: snapshots current tokens, clears Chess.com
     * local caches & cookies (keeping Lichess cookies and patch preferences intact), commits the
     * target session synchronously, and restarts the app process.
     */
    public static boolean switchTo(Context context, String targetId) {
        if (context == null || targetId == null) return false;
        snapshotCurrent(context);
        Account target = null;
        synchronized (LOCK) {
            for (Account a : readLocked(context)) {
                if (targetId.equals(a.id)) {
                    target = a;
                    break;
                }
            }
        }
        if (target == null) return false;

        clearChessLocalState(context);

        SharedPreferences sessionSp = context.getSharedPreferences(SESSION_PREFS, Context.MODE_PRIVATE);
        if (!restorePrefs(sessionSp, target.session, false)) return false;

        SharedPreferences credsSp = context.getSharedPreferences(CREDS_PREFS, Context.MODE_PRIVATE);
        JSONObject safeCreds = sanitizeCredentials(target.credentials, target.username, target.email);
        if (!restorePrefs(credsSp, safeCreds, true)) return false;

        restartApp(context);
        return true;
    }

    /**
     * Checks inactive saved accounts at most once every 24 hours (or immediately when {@code force}
     * is true). Silently refreshes expired access tokens via OAuth refresh_token and marks an account
     * expired only when Chess.com explicitly rejects both tokens.
     */
    public static void pollIfDue(Context context, boolean force, PollCallback callback) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        String activeId = currentAccountId(app);
        long now = System.currentTimeMillis();
        List<Account> snapshot = list(app);
        List<Account> toCheck = new ArrayList<>();
        for (Account a : snapshot) {
            if (a.id.equals(activeId)) continue;
            if (force || isPollDue(a.lastCheckedAt, now)) toCheck.add(a);
        }
        if (toCheck.isEmpty()) {
            if (callback != null) callback.onDone(expiredNames(snapshot, activeId), false);
            return;
        }
        if (!POLLING.compareAndSet(false, true)) {
            if (callback != null) callback.onDone(expiredNames(snapshot, activeId), false);
            return;
        }

        Thread worker = new Thread(() -> {
            boolean changed = false;
            try {
                List<CheckResult> results = new ArrayList<>(toCheck.size());
                for (Account candidate : toCheck) {
                    results.add(verifyAndRefresh(candidate));
                }
                synchronized (LOCK) {
                    List<Account> latest = readLocked(app);
                    for (int idx = 0; idx < toCheck.size(); idx++) {
                        CheckResult res = results.get(idx);
                        if (res.networkError) continue;
                        String targetId = toCheck.get(idx).id;
                        for (int i = 0; i < latest.size(); i++) {
                            Account cur = latest.get(i);
                            if (!cur.id.equals(targetId)) continue;
                            boolean wasExpired = cur.expired;
                            cur.lastCheckedAt = System.currentTimeMillis();
                            cur.expired = res.expired;
                            if (res.newAccessToken != null && !res.newAccessToken.isEmpty()) {
                                putTypedString(cur.session, "pref_oauth_access_token", res.newAccessToken);
                            }
                            if (res.newRefreshToken != null && !res.newRefreshToken.isEmpty()) {
                                putTypedString(cur.session, "pref_oauth_refresh_token", res.newRefreshToken);
                            }
                            if (wasExpired != cur.expired || res.newAccessToken != null || res.checked) {
                                changed = true;
                            }
                            break;
                        }
                    }
                    if (changed) writeLocked(app, latest);
                }
            } catch (Throwable t) {
                Utils.logError("Account session poll failed", t);
            } finally {
                POLLING.set(false);
            }
            if (callback != null) {
                List<Account> after = list(app);
                callback.onDone(expiredNames(after, currentAccountId(app)), changed);
            }
        }, "AccountSessionPoll");
        worker.setDaemon(true);
        worker.start();
    }

    static boolean isPollDue(long lastCheckedAt, long now) {
        return lastCheckedAt <= 0L || (now - lastCheckedAt) >= POLL_INTERVAL_MS;
    }

    private static List<String> expiredNames(List<Account> accounts, String activeId) {
        List<String> out = new ArrayList<>();
        for (Account a : accounts) {
            if (!a.id.equals(activeId) && a.expired) out.add(a.username);
        }
        return out;
    }

    private static final class CheckResult {
        boolean checked;
        boolean expired;
        boolean networkError;
        String newAccessToken;
        String newRefreshToken;
    }

    private static CheckResult verifyAndRefresh(Account account) {
        CheckResult res = new CheckResult();
        String access = getTypedString(account.session, "pref_oauth_access_token");
        String refresh = getTypedString(account.session, "pref_oauth_refresh_token");

        if (!access.isEmpty()) {
            int code = probeAccessToken(access);
            if (code == 200) {
                res.checked = true;
                res.expired = false;
                return res;
            }
            if (code != 401 && code != 403) {
                res.networkError = true;
                return res;
            }
        }

        if (refresh.isEmpty()) {
            res.checked = true;
            res.expired = true;
            return res;
        }
        return refreshOAuth(refresh);
    }

    private static int probeAccessToken(String accessToken) {
        HttpURLConnection conn = null;
        try {
            conn = Network.openConnection(USER_CHECK_URL);
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(HTTP_TIMEOUT_MS);
            conn.setReadTimeout(HTTP_TIMEOUT_MS);
            conn.setRequestProperty("Authorization", "Bearer " + accessToken);
            conn.setRequestProperty("Accept", "application/json");
            return conn.getResponseCode();
        } catch (Throwable ignored) {
            return -1;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static CheckResult refreshOAuth(String refreshToken) {
        CheckResult res = new CheckResult();
        HttpURLConnection conn = null;
        try {
            conn = Network.openConnection(OAUTH_REFRESH_URL);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(HTTP_TIMEOUT_MS);
            conn.setReadTimeout(HTTP_TIMEOUT_MS);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setRequestProperty("Accept", "application/json");

            String body = "grant_type=refresh_token"
                + "&client_id=" + URLEncoder.encode(OAUTH_CLIENT_ID, "UTF-8")
                + "&refresh_token=" + URLEncoder.encode(refreshToken, "UTF-8");
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            conn.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream out = conn.getOutputStream()) {
                out.write(bytes);
            }

            int code = conn.getResponseCode();
            if (code == 200) {
                String jsonStr = readAll(conn.getInputStream());
                JSONObject json = new JSONObject(jsonStr);
                String nextAccess = json.optString("access_token", "");
                String nextRefresh = json.optString("refresh_token", "");
                if (!nextAccess.isEmpty()) {
                    res.checked = true;
                    res.expired = false;
                    res.newAccessToken = nextAccess;
                    if (!nextRefresh.isEmpty()) res.newRefreshToken = nextRefresh;
                    return res;
                }
                res.networkError = true;
                return res;
            }
            if (code == 400 || code == 401 || code == 403) {
                res.checked = true;
                res.expired = true;
                return res;
            }
            res.networkError = true;
            return res;
        } catch (Throwable ignored) {
            res.networkError = true;
            return res;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** Clears only Chess.com local caches & cookies — never touches Lichess cookies or patch data. */
    static void clearChessLocalState(Context context) {
        try {
            CookieManager cm = CookieManager.getInstance();
            String[] hosts = {"https://chess.com", "https://www.chess.com", "https://api.chess.com", "https://oauth.chess.com"};
            for (String host : hosts) {
                String raw = cm.getCookie(host);
                if (raw == null || raw.isEmpty()) continue;
                for (String pair : raw.split(";")) {
                    int eq = pair.indexOf('=');
                    if (eq <= 0) continue;
                    String name = pair.substring(0, eq).trim();
                    if (name.isEmpty()) continue;
                    cm.setCookie(host, name + "=; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/");
                    cm.setCookie(host, name + "=; Expires=Thu, 01 Jan 1970 00:00:00 GMT; Path=/; Domain=.chess.com");
                }
            }
            cm.flush();
        } catch (Throwable t) {
            Utils.logError("Failed to clear Chess.com cookies", t);
        }

        try {
            context.deleteDatabase("chess-database");
        } catch (Throwable t) {
            Utils.logError("Failed to delete chess-database", t);
        }

        try {
            File dsDir = new File(context.getFilesDir(), "datastore");
            if (dsDir.isDirectory()) {
                File[] files = dsDir.listFiles();
                if (files != null) {
                    for (File f : files) {
                        String n = f.getName();
                        if (THEME_SETTINGS_FILE.equals(n)) continue;
                        if (f.isFile() && (n.endsWith(".pb") || n.endsWith(".preferences_pb"))) {
                            //noinspection ResultOfMethodCallIgnored
                            f.delete();
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Utils.logError("Failed to clear Chess.com datastore caches", t);
        }
    }

    private static void restartApp(Context context) {
        try {
            Intent launch = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (launch == null || launch.getComponent() == null) return;
            Intent restart = Intent.makeRestartActivityTask(launch.getComponent());
            restart.setPackage(context.getPackageName());
            restart.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(restart);
            Runtime.getRuntime().exit(0);
        } catch (Throwable t) {
            Utils.logError("Account switch restart failed", t);
        }
    }

    // ==================== TYPED PREFS SERIALIZATION ====================

    static boolean isSecretCredKey(String key) {
        if (key == null) return false;
        for (String secret : SECRET_CRED_KEYS) {
            if (secret.equals(key)) return true;
        }
        return false;
    }

    static JSONObject serializePrefs(Map<String, ?> all, boolean stripSecrets) {
        JSONObject out = new JSONObject();
        if (all == null) return out;
        for (Map.Entry<String, ?> e : all.entrySet()) {
            String key = e.getKey();
            Object val = e.getValue();
            if (key == null || val == null) continue;
            if (stripSecrets && isSecretCredKey(key)) continue;
            try {
                JSONObject entry = new JSONObject();
                if (val instanceof String) {
                    entry.put("t", "s");
                    entry.put("v", val);
                } else if (val instanceof Integer) {
                    entry.put("t", "i");
                    entry.put("v", ((Integer) val).intValue());
                } else if (val instanceof Long) {
                    entry.put("t", "l");
                    entry.put("v", ((Long) val).longValue());
                } else if (val instanceof Boolean) {
                    entry.put("t", "b");
                    entry.put("v", ((Boolean) val).booleanValue());
                } else if (val instanceof Float) {
                    entry.put("t", "f");
                    entry.put("v", ((Float) val).doubleValue());
                } else if (val instanceof Set<?>) {
                    entry.put("t", "ss");
                    JSONArray arr = new JSONArray();
                    for (Object item : (Set<?>) val) {
                        if (item != null) arr.put(String.valueOf(item));
                    }
                    entry.put("v", arr);
                } else {
                    continue;
                }
                out.put(key, entry);
            } catch (Throwable ignored) {
                // Skip non-serializable entry.
            }
        }
        return out;
    }

    /**
     * Ensures {@code login_credentials} never holds {@code pref_password}, while keeping a valid
     * non-NoCredentials marker so {@code AuthenticationManager.isLoggedIn()} and Live PubSub treat
     * the OAuth session as logged in.
     */
    static JSONObject sanitizeCredentials(JSONObject raw, String username, String email) {
        JSONObject out = new JSONObject();
        boolean hasAccountType = false;
        if (raw != null) {
            Iterator<String> keys = raw.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (isSecretCredKey(k)) continue;
                try {
                    out.put(k, raw.get(k));
                    if ("pref_account_type".equals(k)) hasAccountType = true;
                } catch (Throwable ignored) {}
            }
        }
        try {
            if (!hasAccountType) {
                JSONObject type = new JSONObject();
                type.put("t", "i");
                type.put("v", 0);
                out.put("pref_account_type", type);
            }
            JSONObject relogin = new JSONObject();
            relogin.put("t", "b");
            relogin.put("v", false);
            out.put("pref_relogin_required", relogin);

            String identity = (email != null && !email.isEmpty()) ? email : (username != null ? username : "");
            if (!out.has("pref_username_or_email") && !identity.isEmpty()) {
                putTypedString(out, "pref_username_or_email", identity);
            }
        } catch (Throwable ignored) {}
        return out;
    }

    private static boolean restorePrefs(SharedPreferences sp, JSONObject data, boolean stripSecrets) {
        SharedPreferences.Editor ed = sp.edit().clear();
        if (data != null) {
            Iterator<String> keys = data.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                if (stripSecrets && isSecretCredKey(k)) continue;
                JSONObject entry = data.optJSONObject(k);
                if (entry == null) continue;
                String t = entry.optString("t", "");
                switch (t) {
                    case "s":
                        ed.putString(k, entry.optString("v", ""));
                        break;
                    case "i":
                        ed.putInt(k, entry.optInt("v", 0));
                        break;
                    case "l":
                        ed.putLong(k, entry.optLong("v", 0L));
                        break;
                    case "b":
                        ed.putBoolean(k, entry.optBoolean("v", false));
                        break;
                    case "f":
                        ed.putFloat(k, (float) entry.optDouble("v", 0.0));
                        break;
                    case "ss":
                        JSONArray arr = entry.optJSONArray("v");
                        Set<String> set = new HashSet<>();
                        if (arr != null) {
                            for (int i = 0; i < arr.length(); i++) set.add(arr.optString(i, ""));
                        }
                        ed.putStringSet(k, set);
                        break;
                    default:
                        break;
                }
            }
        }
        return ed.commit();
    }

    static String getTypedString(JSONObject map, String key) {
        if (map == null) return "";
        JSONObject entry = map.optJSONObject(key);
        return entry == null ? "" : trim(entry.optString("v", ""));
    }

    static void putTypedString(JSONObject map, String key, String value) {
        if (map == null || key == null) return;
        try {
            JSONObject entry = new JSONObject();
            entry.put("t", "s");
            entry.put("v", value == null ? "" : value);
            map.put(key, entry);
        } catch (Throwable ignored) {}
    }

    static String accountKey(long uid, String username) {
        return uid > 0L ? ("id:" + uid) : ("u:" + username.toLowerCase(Locale.US));
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    // ==================== ANDROID KEYSTORE AES-256-GCM STORAGE ====================

    private static File vaultFile(Context context) {
        File dir = context.getNoBackupFilesDir();
        if (dir == null) dir = context.getFilesDir();
        return new File(dir, VAULT_FILE);
    }

    private static SecretKey getOrCreateKey() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
        ks.load(null);
        if (ks.containsAlias(KEY_ALIAS)) {
            KeyStore.Entry entry = ks.getEntry(KEY_ALIAS, null);
            if (entry instanceof KeyStore.SecretKeyEntry) {
                return ((KeyStore.SecretKeyEntry) entry).getSecretKey();
            }
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(
            KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build();
        kg.init(spec);
        return kg.generateKey();
    }

    private static byte[] encrypt(byte[] plain) throws Exception {
        Cipher cipher = Cipher.getInstance(CIPHER_MODE);
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey());
        byte[] iv = cipher.getIV();
        byte[] ct = cipher.doFinal(plain);
        byte[] out = new byte[1 + iv.length + ct.length];
        out[0] = (byte) iv.length;
        System.arraycopy(iv, 0, out, 1, iv.length);
        System.arraycopy(ct, 0, out, 1 + iv.length, ct.length);
        return out;
    }

    private static byte[] decrypt(byte[] blob) throws Exception {
        if (blob == null || blob.length < 2) throw new IOException("Corrupt vault");
        int ivLen = blob[0] & 0xFF;
        if (ivLen < GCM_IV_BYTES || blob.length <= 1 + ivLen) throw new IOException("Invalid IV");
        Cipher cipher = Cipher.getInstance(CIPHER_MODE);
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), new GCMParameterSpec(GCM_TAG_BITS, blob, 1, ivLen));
        return cipher.doFinal(blob, 1 + ivLen, blob.length - 1 - ivLen);
    }

    private static List<Account> readLocked(Context context) {
        File file = vaultFile(context);
        if (!file.isFile()) return new ArrayList<>();
        try {
            byte[] encrypted = readFileBytes(file);
            byte[] plain = decrypt(encrypted);
            JSONObject root = new JSONObject(new String(plain, StandardCharsets.UTF_8));
            JSONArray arr = root.optJSONArray("accounts");
            List<Account> out = new ArrayList<>();
            if (arr == null) return out;
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String id = o.optString("id", "");
                String username = o.optString("username", "");
                JSONObject session = o.optJSONObject("session");
                if (id.isEmpty() || username.isEmpty() || session == null) continue;
                out.add(new Account(
                    id,
                    username,
                    o.optString("email", ""),
                    o.optString("avatarUrl", ""),
                    o.optLong("savedAt", 0L),
                    o.optLong("lastCheckedAt", 0L),
                    o.optBoolean("expired", false),
                    session,
                    o.optJSONObject("credentials")
                ));
            }
            return out;
        } catch (Throwable t) {
            Utils.logError("Account vault unreadable; resetting", t);
            //noinspection ResultOfMethodCallIgnored
            file.delete();
            return new ArrayList<>();
        }
    }

    private static void writeLocked(Context context, List<Account> accounts) {
        File file = vaultFile(context);
        File tmp = new File(file.getParentFile(), VAULT_FILE + ".tmp");
        try {
            JSONArray arr = new JSONArray();
            for (Account a : accounts) {
                JSONObject o = new JSONObject();
                o.put("id", a.id);
                o.put("username", a.username);
                o.put("email", a.email);
                o.put("avatarUrl", a.avatarUrl);
                o.put("savedAt", a.savedAt);
                o.put("lastCheckedAt", a.lastCheckedAt);
                o.put("expired", a.expired);
                o.put("session", a.session);
                o.put("credentials", sanitizeCredentials(a.credentials, a.username, a.email));
                arr.put(o);
            }
            JSONObject root = new JSONObject();
            root.put("v", 1);
            root.put("accounts", arr);
            byte[] encrypted = encrypt(root.toString().getBytes(StandardCharsets.UTF_8));
            try (FileOutputStream fos = new FileOutputStream(tmp)) {
                fos.write(encrypted);
                fos.getFD().sync();
            }
            if (!tmp.renameTo(file)) {
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    fos.write(encrypted);
                    fos.getFD().sync();
                }
                //noinspection ResultOfMethodCallIgnored
                tmp.delete();
            }
        } catch (Throwable t) {
            Utils.logError("Account vault write failed", t);
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    private static byte[] readFileBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            return readStreamBytes(fis);
        }
    }

    private static String readAll(InputStream in) throws IOException {
        try (InputStream s = in) {
            return new String(readStreamBytes(s), StandardCharsets.UTF_8);
        }
    }

    private static byte[] readStreamBytes(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        return out.toByteArray();
    }
}
