package app.aapam.extension.hotstar;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Base64;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Automatic multi-account session manager for JioHotstar TV.
 * Extracts a stable unique account ID and display label from the JWT payload of
 * {@code X-Hs-Usertoken}, auto-snapshots the logged-in session without manual "Save" prompts,
 * and applies swaps at the very start of {@code Application.onCreate()}.
 */
public final class HotstarAccounts {

    private static final String KEY_SLOTS = "account_slots_v2";
    private static final String KEY_ACTIVE_ID = "active_account_id_v2";
    private static final String KEY_PENDING_ACTION = "pending_account_action";
    // Legacy keys from the manual Account 1/2 prototype — cleared automatically on upgrade.
    private static final String LEGACY_KEY_SLOTS = "account_slots";
    private static final String LEGACY_KEY_ACTIVE = "active_account_slot";
    private static final String LEGACY_KEY_NEXT_NUM = "account_next_number";

    private static final String ACCOUNTS_DIR_NAME = "aapam_accounts";
    private static final String SHARED_PREFS_DIR_NAME = "shared_prefs";
    private static final String DATABASES_DIR_NAME = "databases";
    private static final String AAPAM_PREFS_FILE = HotstarSettings.PREFS_NAME + ".xml";

    private static final String ACTION_CLEAR = "clear";
    private static final String ACTION_SWITCH_PREFIX = "switch:";
    private static final String TOKEN_HEADER = "X-Hs-Usertoken";
    // Early snapshots right after login can miss state the app writes a moment later, so the first
    // few saves in a process use a short settle delay; after that a refresh is rare (hours).
    private static final long SETTLE_SAVE_DELAY_MS = 60_000L;
    private static final long LONG_SAVE_INTERVAL_MS = 6L * 60L * 60L * 1000L;
    private static final int SETTLE_SAVE_COUNT = 2;

    private static volatile boolean featureEnabled = false;
    private static volatile String lastObservedToken;
    private static volatile String lastSavedAccountId;
    private static volatile long lastSavedTimestampMs;
    private static volatile int savesThisProcess;

    /**
     * Overridden to {@code return true} at patch time by the "Multi account support" patch.
     */
    public static boolean isFeatureEnabled() {
        return featureEnabled;
    }

    private static long currentSaveCooldownMs() {
        return savesThisProcess < SETTLE_SAVE_COUNT ? SETTLE_SAVE_DELAY_MS : LONG_SAVE_INTERVAL_MS;
    }

    private HotstarAccounts() {
    }

    public static final class AccountSlot {
        public final String id;
        public final String label;

        public AccountSlot(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    private static final class Identity {
        final String id;
        final String label;

        Identity(String id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    /**
     * Runs at index 0 of {@code Application.onCreate()} before DataStore or DI initializes.
     */
    public static void applyPendingAction(Context context) {
        if (!isFeatureEnabled() || context == null) {
            return;
        }
        HotstarSettings.init(context);
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return;
        }
        cleanupLegacySlotsIfNeeded(context, prefs);

        String action = prefs.getString(KEY_PENDING_ACTION, null);
        HotstarSettings.logDebug("[Accounts] start activeId=" + prefs.getString(KEY_ACTIVE_ID, null)
            + " pending=" + action);
        if (action == null || action.isEmpty()) {
            return;
        }
        // Clear pending action synchronously first so a failed swap cannot loop on restart.
        prefs.edit().remove(KEY_PENDING_ACTION).commit();

        try {
            if (ACTION_CLEAR.equals(action)) {
                clearActiveSessionDirs(context);
                prefs.edit().remove(KEY_ACTIVE_ID).commit();
                lastObservedToken = null;
                lastSavedAccountId = null;
                HotstarSettings.logDebug("[Accounts] Cleared active session for fresh login");
            } else if (action.startsWith(ACTION_SWITCH_PREFIX)) {
                String slotId = action.substring(ACTION_SWITCH_PREFIX.length());
                File slotDir = getSlotDir(context, slotId);
                if (slotDir != null && slotDir.isDirectory()) {
                    clearActiveSessionDirs(context);
                    restoreSlotIntoActive(context, slotDir);
                    prefs.edit().putString(KEY_ACTIVE_ID, slotId).commit();
                    lastObservedToken = null;
                    lastSavedAccountId = slotId;
                    lastSavedTimestampMs = System.currentTimeMillis();
                    HotstarSettings.logDebug("[Accounts] Restored session id=" + slotId);
                } else {
                    HotstarSettings.logDebug("[Accounts] Missing slot dir for id=" + slotId);
                }
            }
        } catch (Throwable t) {
            HotstarSettings.logDebug("[Accounts] applyPendingAction failed: " + t.getMessage());
        }
    }

    private static volatile boolean loggedMissingToken;

    /**
     * Debug-only: describes the user token on a request/response without exposing its value
     * (none / guest / user id tail, issued-at and expiry).
     */
    public static String describeToken(Object reqOrResp) {
        try {
            if (reqOrResp == null) {
                return "n/a";
            }
            String token = readHeaderIgnoreCase(reqOrResp, TOKEN_HEADER);
            if (token == null || token.isEmpty()) {
                return "none";
            }
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                return "opaque";
            }
            byte[] decoded = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            JSONObject payload = new JSONObject(new String(decoded, StandardCharsets.UTF_8));
            boolean guest = isGuestPayload(payload);
            String subRaw = payload.optString("sub", null);
            if (!guest && subRaw != null && subRaw.trim().startsWith("{")) {
                guest = isGuestPayload(new JSONObject(subRaw));
            }
            long now = System.currentTimeMillis() / 1000L;
            long iat = payload.optLong("iat", -1);
            long exp = payload.optLong("exp", -1);
            return (guest ? "guest" : "user") + "(iatAgoMin=" + (iat > 0 ? (now - iat) / 60 : -1)
                + ",expInH=" + (exp > 0 ? (exp - now) / 3600 : -1) + ")";
        } catch (Throwable t) {
            return "err";
        }
    }

    /**
     * Called from {@link HeaderSpoofHelper} when OkHttp sends a request or receives a response.
     * Extracts the logged-in user's unique ID from {@code X-Hs-Usertoken} and auto-saves the session.
     */
    public static void captureIdentityFromHttp(Object request, Object response) {
        if (!isFeatureEnabled()) {
            return;
        }
        try {
            String token = null;
            if (response != null) {
                token = readHeaderIgnoreCase(response, TOKEN_HEADER);
            }
            if ((token == null || token.isEmpty()) && request != null) {
                token = readHeaderIgnoreCase(request, TOKEN_HEADER);
            }
            if (token == null || token.isEmpty()) {
                if (response != null && !loggedMissingToken) {
                    loggedMissingToken = true;
                    HotstarSettings.logDebug("[Accounts] No X-Hs-Usertoken on response/finalReq; reqHeaders="
                        + readHeaderNames(request) + " respHeaders=" + readHeaderNames(response));
                }
                return;
            }
            if (token.equals(lastObservedToken)) {
                // Same token: still refresh the snapshot periodically so state the app persists
                // after login (DataStore, databases) is captured, not just the early login state.
                maybePeriodicRefresh();
                return;
            }
            Identity id = parseIdentityFromJwt(token);
            if (id == null) {
                return;
            }
            lastObservedToken = token;
            Context context = HotstarSettings.getAppContext();
            if (context == null) {
                return;
            }
            registerOrUpdateActiveAccount(context, id, false);
        } catch (Throwable ignored) {
        }
    }

    /**
     * Ensures the currently active logged-in account is freshly snapshotted before opening UI.
     */
    public static void autoSaveCurrentIfIdentified(Context context) {
        if (!isFeatureEnabled() || context == null) {
            return;
        }
        String activeId = getActiveAccountId(context);
        if (activeId == null || activeId.isEmpty()) {
            return;
        }
        try {
            refreshSlotSnapshot(context, activeId);
        } catch (Throwable t) {
            HotstarSettings.logDebug("[Accounts] autoSave failed: " + t.getMessage());
        }
    }

    public static List<AccountSlot> listSlots(Context context) {
        List<AccountSlot> result = new ArrayList<>();
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return result;
        }
        String raw = prefs.getString(KEY_SLOTS, "");
        if (raw == null || raw.isEmpty()) {
            return result;
        }
        String[] entries = raw.split("\\|");
        for (String entry : entries) {
            int sep = entry.indexOf('=');
            if (sep > 0 && sep < entry.length() - 1) {
                String id = entry.substring(0, sep);
                String label = entry.substring(sep + 1);
                File slotDir = getSlotDir(context, id);
                if (slotDir != null && slotDir.isDirectory()) {
                    result.add(new AccountSlot(id, label));
                }
            }
        }
        return result;
    }

    public static String getActiveAccountId(Context context) {
        SharedPreferences prefs = getPrefs(context);
        return prefs != null ? prefs.getString(KEY_ACTIVE_ID, null) : null;
    }

    public static String getActiveAccountLabel(Context context) {
        String activeId = getActiveAccountId(context);
        if (activeId == null) {
            return null;
        }
        for (AccountSlot slot : listSlots(context)) {
            if (activeId.equals(slot.id)) {
                return slot.label;
            }
        }
        return null;
    }

    public static boolean deleteSlot(Context context, String slotId) {
        if (context == null || slotId == null) {
            return false;
        }
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return false;
        }
        File slotDir = getSlotDir(context, slotId);
        if (slotDir != null) {
            deleteRecursive(slotDir);
        }
        List<AccountSlot> updated = new ArrayList<>();
        for (AccountSlot slot : listSlots(context)) {
            if (!slotId.equals(slot.id)) {
                updated.add(slot);
            }
        }
        saveSlotsList(prefs, updated);
        if (slotId.equals(prefs.getString(KEY_ACTIVE_ID, null))) {
            prefs.edit().remove(KEY_ACTIVE_ID).commit();
        }
        HotstarSettings.logDebug("[Accounts] Deleted slot=" + slotId);
        return true;
    }

    public static void switchToSlotAndRestart(Context context, String targetSlotId) {
        if (context == null || targetSlotId == null) {
            return;
        }
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return;
        }
        String activeId = prefs.getString(KEY_ACTIVE_ID, null);
        if (activeId != null && activeId.equals(targetSlotId)) {
            return;
        }
        if (activeId != null) {
            refreshSlotSnapshot(context, activeId);
        }
        prefs.edit().putString(KEY_PENDING_ACTION, ACTION_SWITCH_PREFIX + targetSlotId).commit();
        Toast.makeText(context, "Switching account...", Toast.LENGTH_SHORT).show();
        restartApp(context);
    }

    public static void startFreshLoginAndRestart(Context context) {
        if (context == null) {
            return;
        }
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return;
        }
        String activeId = prefs.getString(KEY_ACTIVE_ID, null);
        if (activeId != null) {
            refreshSlotSnapshot(context, activeId);
        }
        prefs.edit().putString(KEY_PENDING_ACTION, ACTION_CLEAR).commit();
        Toast.makeText(context, "Opening login screen...", Toast.LENGTH_SHORT).show();
        restartApp(context);
    }

    private static synchronized void registerOrUpdateActiveAccount(Context context, Identity identity, boolean forceSave) {
        SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return;
        }
        String prevActive = prefs.getString(KEY_ACTIVE_ID, null);
        boolean accountChanged = !identity.id.equals(prevActive);

        List<AccountSlot> slots = listSlots(context);
        boolean found = false;
        boolean labelUpdated = false;
        for (int i = 0; i < slots.size(); i++) {
            AccountSlot existing = slots.get(i);
            if (identity.id.equals(existing.id)) {
                found = true;
                if (identity.label != null && !identity.label.equals(existing.label)
                    && !identity.label.startsWith("ID ")) {
                    slots.set(i, new AccountSlot(identity.id, identity.label));
                    labelUpdated = true;
                }
                break;
            }
        }
        if (!found) {
            slots.add(new AccountSlot(identity.id, identity.label));
        }

        if (accountChanged || !found || labelUpdated) {
            saveSlotsList(prefs, slots);
            prefs.edit().putString(KEY_ACTIVE_ID, identity.id).commit();
        }

        long now = System.currentTimeMillis();
        boolean cooldownExpired = (now - lastSavedTimestampMs) >= currentSaveCooldownMs();
        if (forceSave || accountChanged || !found || !identity.id.equals(lastSavedAccountId) || cooldownExpired) {
            refreshSlotSnapshot(context, identity.id);
            lastSavedAccountId = identity.id;
            lastSavedTimestampMs = now;
            savesThisProcess++;
        }
    }

    private static synchronized void maybePeriodicRefresh() {
        Context context = HotstarSettings.getAppContext();
        if (context == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if ((now - lastSavedTimestampMs) < currentSaveCooldownMs()) {
            return;
        }
        String activeId = getActiveAccountId(context);
        if (activeId == null || activeId.isEmpty()) {
            return;
        }
        refreshSlotSnapshot(context, activeId);
        lastSavedAccountId = activeId;
        lastSavedTimestampMs = now;
        savesThisProcess++;
    }

    /**
     * Snapshots the live session into the slot. Only runs when a valid logged-in token was
     * observed in this process, so a logged-out/fresh-login state can never overwrite a good slot.
     * The copy goes to a temp dir first and is swapped in only when complete.
     */
    private static void refreshSlotSnapshot(Context context, String slotId) {
        if (lastObservedToken == null) {
            HotstarSettings.logDebug("[Accounts] Skip snapshot for " + slotId + " (no live token this process)");
            return;
        }
        File tmpDir = null;
        try {
            File slotDir = getSlotDir(context, slotId);
            if (slotDir == null) {
                return;
            }
            tmpDir = new File(slotDir.getParentFile(), slotId + ".tmp");
            deleteRecursive(tmpDir);
            snapshotActiveIntoSlot(context, tmpDir);
            deleteRecursive(slotDir);
            if (!tmpDir.renameTo(slotDir)) {
                throw new IOException("rename failed for " + slotId);
            }
            tmpDir = null;
        } catch (Throwable t) {
            HotstarSettings.logDebug("[Accounts] refreshSlotSnapshot failed: " + t.getMessage());
        } finally {
            if (tmpDir != null) {
                deleteRecursive(tmpDir);
            }
        }
    }

    private static void cleanupLegacySlotsIfNeeded(Context context, SharedPreferences prefs) {
        if (!prefs.contains(LEGACY_KEY_SLOTS) && !prefs.contains(LEGACY_KEY_ACTIVE) && !prefs.contains(LEGACY_KEY_NEXT_NUM)) {
            return;
        }
        try {
            File accountsDir = new File(context.getFilesDir(), ACCOUNTS_DIR_NAME);
            File[] children = accountsDir.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (child.getName().startsWith("acct_")) {
                        deleteRecursive(child);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        prefs.edit()
            .remove(LEGACY_KEY_SLOTS)
            .remove(LEGACY_KEY_ACTIVE)
            .remove(LEGACY_KEY_NEXT_NUM)
            .commit();
        HotstarSettings.logDebug("[Accounts] Cleaned up legacy manual slots");
    }

    private static Identity parseIdentityFromJwt(String token) {
        String[] parts = token.split("\\.");
        if (parts.length < 2) {
            return null;
        }
        try {
            byte[] decoded = Base64.decode(parts[1], Base64.URL_SAFE | Base64.NO_WRAP | Base64.NO_PADDING);
            JSONObject payload = new JSONObject(new String(decoded, StandardCharsets.UTF_8));
            JSONObject inner = null;
            String subRaw = payload.optString("sub", null);
            if (subRaw != null && subRaw.trim().startsWith("{")) {
                try {
                    inner = new JSONObject(subRaw);
                } catch (Throwable ignored) {
                }
            }

            if (isGuestPayload(payload) || (inner != null && isGuestPayload(inner))) {
                return null;
            }

            String rawId = firstNonEmpty(
                getString(inner, "hId", "hid", "pId", "pid", "userId", "user_id", "uid"),
                getString(payload, "hId", "hid", "pId", "pid", "userId", "user_id", "uid"),
                (inner == null && subRaw != null && !subRaw.isEmpty()) ? subRaw : null
            );
            if (rawId == null || rawId.trim().isEmpty()) {
                HotstarSettings.logDebug("[Accounts] JWT skipped (no id) keys=" + payload.names() + " innerKeys=" + (inner != null ? inner.names() : "none"));
                return null;
            }
            String id = sanitizeId(rawId);
            if (id.isEmpty()) {
                return null;
            }

            String display = firstNonEmpty(
                getString(inner, "phone", "phoneNumber", "phone_number", "maskedPhone", "mobile", "mobileNumber", "mobile_number", "name", "email"),
                getString(payload, "phone", "phoneNumber", "phone_number", "maskedPhone", "mobile", "mobileNumber", "mobile_number", "name", "email")
            );
            String label;
            if (display != null && !display.trim().isEmpty()) {
                label = display.trim().replace('|', ' ').replace('=', ' ');
            } else {
                String tail = id.length() > 6 ? id.substring(id.length() - 6) : id;
                label = "ID " + tail;
            }
            HotstarSettings.logDebug("[Accounts] JWT detected id=" + id + " label=" + label
                + " exp=" + payload.optLong("exp", -1) + " iat=" + payload.optLong("iat", -1)
                + " now=" + (System.currentTimeMillis() / 1000L));
            return new Identity(id, label);
        } catch (Throwable t) {
            HotstarSettings.logDebug("[Accounts] JWT parse failed: " + t.getMessage());
            return null;
        }
    }

    private static boolean isGuestPayload(JSONObject obj) {
        if (obj == null) {
            return false;
        }
        if (obj.optBoolean("isGuest", false) || obj.optBoolean("is_guest", false)) {
            return true;
        }
        String type = firstNonEmpty(
            obj.optString("type", null),
            obj.optString("userType", null),
            obj.optString("user_type", null),
            obj.optString("role", null)
        );
        return type != null && type.toLowerCase(Locale.US).contains("guest");
    }

    private static String getString(JSONObject obj, String... keys) {
        if (obj == null) {
            return null;
        }
        for (String key : keys) {
            if (obj.has(key) && !obj.isNull(key)) {
                String val = obj.optString(key, null);
                if (val != null && !val.trim().isEmpty()) {
                    return val.trim();
                }
            }
        }
        return null;
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return null;
    }

    private static String sanitizeId(String raw) {
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                sb.append(c);
            }
        }
        if (sb.length() > 48) {
            return sb.substring(0, 48);
        }
        return sb.toString();
    }

    private static String readHeaderNames(Object reqOrResp) {
        if (reqOrResp == null) {
            return "null";
        }
        try {
            Object headers = reqOrResp.getClass().getMethod("headers").invoke(reqOrResp);
            if (headers == null) {
                return "null";
            }
            Object names = headers.getClass().getMethod("names").invoke(headers);
            return names != null ? names.toString() : "null";
        } catch (Throwable t) {
            return "err:" + t.getMessage();
        }
    }

    private static String readHeaderIgnoreCase(Object reqOrResp, String name) {
        try {
            Object headers = reqOrResp.getClass().getMethod("headers").invoke(reqOrResp);
            if (headers == null) {
                return null;
            }
            Object value = headers.getClass().getMethod("get", String.class).invoke(headers, name);
            return value != null ? value.toString() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final String USER_PREF_FILE_NAME = "user-pref.preferences_pb";
    private static final String DATASTORE_DIR_NAME = "datastore";

    private static File getActiveUserPrefFile(Context context) {
        return new File(new File(context.getFilesDir(), DATASTORE_DIR_NAME), USER_PREF_FILE_NAME);
    }

    private static File getSlotUserPrefFile(File slotDir) {
        return new File(new File(new File(slotDir, "files"), DATASTORE_DIR_NAME), USER_PREF_FILE_NAME);
    }

    private static void snapshotActiveIntoSlot(Context context, File slotDir) throws IOException {
        File src = getActiveUserPrefFile(context);
        if (!src.isFile() || src.length() == 0) {
            throw new IOException("Active user-pref missing or empty: " + src);
        }
        File dst = getSlotUserPrefFile(slotDir);
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Failed to create slot datastore dir: " + parent);
        }
        copyFile(src, dst);
        HotstarSettings.logDebug("[Accounts] Snapshot copied user-pref (" + dst.length() + " bytes) into " + slotDir.getName());
    }

    private static void restoreSlotIntoActive(Context context, File slotDir) throws IOException {
        File src = getSlotUserPrefFile(slotDir);
        if (!src.isFile() || src.length() == 0) {
            throw new IOException("Saved user-pref missing or empty: " + src);
        }
        File dst = getActiveUserPrefFile(context);
        File parent = dst.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Failed to create active datastore dir: " + parent);
        }
        copyFile(src, dst);
        HotstarSettings.logDebug("[Accounts] Restore copied user-pref (" + dst.length() + " bytes) from " + slotDir.getName());
    }

    private static void clearActiveSessionDirs(Context context) {
        File userPref = getActiveUserPrefFile(context);
        if (userPref.exists()) {
            //noinspection ResultOfMethodCallIgnored
            userPref.delete();
        }
    }

    private static int copyDirFiltered(File src, File dst, File excludedDir) throws IOException {
        if (!dst.exists() && !dst.mkdirs()) {
            throw new IOException("Failed to create dir: " + dst);
        }
        File[] children = src.listFiles();
        if (children == null) {
            return 0;
        }
        int copied = 0;
        for (File child : children) {
            if (AAPAM_PREFS_FILE.equals(child.getName()) || child.equals(excludedDir)) {
                continue;
            }
            File target = new File(dst, child.getName());
            if (child.isDirectory()) {
                copied += copyDirFiltered(child, target, excludedDir);
            } else {
                copyFile(child, target);
                copied++;
            }
        }
        return copied;
    }

    private static void copyFile(File src, File dst) throws IOException {
        InputStream in = null;
        OutputStream out = null;
        try {
            in = new FileInputStream(src);
            out = new FileOutputStream(dst);
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) {
                out.write(buf, 0, len);
            }
            out.flush();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static void deleteRecursive(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    private static void restartApp(final Context context) {
        final Context appCtx = context.getApplicationContext();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    PackageManager pm = appCtx.getPackageManager();
                    Intent launch = pm.getLeanbackLaunchIntentForPackage(appCtx.getPackageName());
                    if (launch == null) {
                        launch = pm.getLaunchIntentForPackage(appCtx.getPackageName());
                    }
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        appCtx.startActivity(launch);
                    }
                } catch (Throwable t) {
                    HotstarSettings.logDebug("[Accounts] restart launch failed: " + t.getMessage());
                }
                Process.killProcess(Process.myPid());
            }
        }, 250L);
    }

    private static SharedPreferences getPrefs(Context context) {
        Context appCtx = context != null ? context.getApplicationContext() : HotstarSettings.getAppContext();
        if (appCtx == null) {
            return null;
        }
        return appCtx.getSharedPreferences(HotstarSettings.PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static File getDataDir(Context context) {
        return context.getFilesDir().getParentFile();
    }

    private static File getSlotDir(Context context, String slotId) {
        File base = new File(context.getFilesDir(), ACCOUNTS_DIR_NAME);
        return new File(base, slotId);
    }

    private static void saveSlotsList(SharedPreferences prefs, List<AccountSlot> slots) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < slots.size(); i++) {
            AccountSlot s = slots.get(i);
            if (i > 0) {
                sb.append('|');
            }
            sb.append(s.id).append('=').append(s.label);
        }
        prefs.edit().putString(KEY_SLOTS, sb.toString()).commit();
    }
}
