package me.toidicakhia.extension.tdtu.m3e.data;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

import org.json.JSONObject;

import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgets;

/**
 * Shared session bridge between FlutterSharedPreferences and the Material 3 Expressive UI.
 * Never logs MSSV, passwords, JWTs, or student PII.
 */
@SuppressWarnings("unused")
public final class TdtuM3eSession {

    public static final String FLUTTER_PREFS_NAME = "FlutterSharedPreferences";
    public static final String PATCH_PREFS_NAME = TdtuPreferences.PREFERENCES_NAME;
    public static final String PREF_M3E_GUEST_MODE = "pref_m3e_guest_mode";

    private static final String[] TOKEN_KEYS = {
            "flutter.token",
            "flutter.id_token",
            "flutter.Token",
            "token",
            "id_token",
            "Token",
    };

    private static final String[] DEVICE_ID_KEYS = {
            "flutter.DeviceID",
            "flutter.deviceid",
            "DeviceID",
            "deviceid",
    };

    private static final String[] USERNAME_KEYS = {
            "flutter.username",
            "flutter.UserName",
            "flutter.mssv",
            "flutter.MSSV",
            "flutter.Mssv",
            "username",
            "UserName",
            "mssv",
    };

    private static final String[] FULL_NAME_KEYS = {
            "flutter.userFullName",
            "flutter.fullName",
            "flutter.FullName",
            "flutter.hoTen",
            "flutter.HoTen",
            "userFullName",
            "fullName",
    };

    private static final String[] EMAIL_KEYS = {
            "flutter.email",
            "flutter.Email",
            "email",
    };

    private static final String[] FLUTTER_LANG_KEYS = {
            "flutter.languageCode",
            "flutter.ActiveLanguage",
            "flutter.language_id",
            "languageCode",
    };

    private static final String[] JWT_SUBJECT_KEYS = {
            "userID",
            "userId",
            "userid",
            "unique_name",
            "sub",
            "UserName",
            "username",
            "mssv",
            "MSSV",
            "nameid",
    };

    public static final class AuthOverlaySnapshot {
        public final String token;
        public final String deviceId;
        public final String username;

        public AuthOverlaySnapshot(String token, String deviceId, String username) {
            this.token = token;
            this.deviceId = deviceId;
            this.username = username;
        }
    }

    private static final Object LOCK = new Object();
    private static volatile int sessionGeneration;
    private static final String PREF_SCHEDULE_BINDING = "m3e_schedule_binding";
    // Guarded by LOCK. Request generation is process-local; the launcher binding is durable.
    private static String scheduleAccount = "guest";
    private static String scheduleAccountKey = "guest";
    private static int scheduleListId = new java.security.SecureRandom().nextInt(Integer.MAX_VALUE);
    private static SharedPreferences schedulePrefs;
    private static String savedScheduleBinding;
    private static String opaqueLoginProof;
    private static String opaqueLoginAccount;
    private static boolean initialized;

    static final class ScheduleScope {
        final String token;
        final String account;
        final int generation;
        final int listId;
        final String listIdentity;

        ScheduleScope(String token, String account, int generation, int listId) {
            this.token = token;
            this.account = account;
            this.generation = generation;
            this.listId = listId;
            this.listIdentity = account + ':' + listId;
        }

        boolean isCurrent() {
            synchronized (LOCK) {
                return isCurrentLocked();
            }
        }

        private boolean isCurrentLocked() {
            return generation == sessionGeneration && listId == scheduleListId
                    && account.equals(scheduleAccount);
        }

        boolean runIfCurrent(Runnable action) {
            synchronized (LOCK) {
                if (!isCurrentLocked()) {
                    return false;
                }
                action.run();
                return true;
            }
        }
    }

    static ScheduleScope captureScheduleScope() {
        synchronized (LOCK) {
            return new ScheduleScope(cachedToken, scheduleAccount, sessionGeneration, scheduleListId);
        }
    }

    public static String getHostAccountScope() {
        synchronized (LOCK) {
            return cachedToken == null ? (guestMode ? "guest" : "out")
                    : "in:" + scheduleAccount + ':' + scheduleListId;
        }
    }

    // Only the session lock orders binding reads/writes. Never acquire API or widget locks here.
    private static void restoreScheduleBindingLocked() {
        if (schedulePrefs != null || appContext == null) {
            return;
        }
        schedulePrefs = safePrefs(appContext, PATCH_PREFS_NAME);
        String saved = readStringSafe(schedulePrefs, PREF_SCHEDULE_BINDING);
        if (saved == null) {
            return;
        }
        String[] fields = saved.split(":", -1);
        if (fields.length != 3) {
            return;
        }
        try {
            int id = Integer.parseInt(fields[0]);
            if (id >= 0) {
                scheduleListId = id;
                scheduleAccountKey = fields[1];
                savedScheduleBinding = saved;
                if (scheduleAccountKey.startsWith("u_") && !fields[2].isEmpty()) {
                    opaqueLoginProof = fields[2];
                    opaqueLoginAccount = scheduleAccountKey;
                }
            }
        } catch (NumberFormatException ignored) {
            // Invalid persisted binding: start with a fresh list ID.
        }
    }

    // Caller holds LOCK. Compare with the durable account even on a cold sign-out or switch.
    private static boolean updateScheduleAccountLocked() {
        restoreScheduleBindingLocked();
        String account = accountScopeLocked();
        // The launcher and preferences never receive a bearer token. Keep only a digest of the
        // opaque cache scope in the durable record, plus proof for an explicit opaque login.
        String key = account.startsWith("t_") ? "t_" + sha256HexSafe(account) : account;
        boolean replace = !scheduleAccountKey.equals(key);
        boolean changed = replace || !scheduleAccount.equals(account);
        if (replace) {
            scheduleListId = (scheduleListId + 1) & Integer.MAX_VALUE;
            scheduleAccountKey = key;
        }
        if (changed) {
            scheduleAccount = account;
            ++sessionGeneration;
        }
        if (schedulePrefs != null) {
            String binding = scheduleListId + ":" + key + ':' + (opaqueLoginProof == null ? "" : opaqueLoginProof);
            if (!binding.equals(savedScheduleBinding)
                    && schedulePrefs.edit().putString(PREF_SCHEDULE_BINDING, binding).commit()) {
                savedScheduleBinding = binding;
            }
        }
        return changed;
    }

    private static void redrawScheduleWidgets() {
        TdtuWidgets.requestCacheRedraw(appContext);
    }
    // Guarded by LOCK. Keep only a fingerprint of the rejected token for concurrent 401s.
    private static int lastUnauthorizedGen;
    private static String lastUnauthorizedTokenFingerprint;

    private static volatile Context appContext;
    private static volatile String cachedToken;
    private static volatile String activeTokenKey;
    private static volatile String cachedDeviceId;
    private static volatile boolean hasStoredDeviceId;
    private static volatile String cachedUsername;
    private static volatile String cachedFullName;
    private static volatile String cachedEmail;
    private static volatile boolean guestMode;
    private static volatile boolean explicitLoggedOut;
    private static volatile String cachedLanguage = TdtuM3eStrings.LANG_VI;

    private TdtuM3eSession() {
    }

    public static void init(Context context) {
        init(context, false);
    }

    static void initIfNeeded(Context context) {
        init(context, true);
    }

    private static void init(Context context, boolean onlyIfNeeded) {
        if (context != null) {
            try {
                Context app = context.getApplicationContext();
                appContext = app != null ? app : context;
            } catch (Throwable ignored) {
                appContext = context;
            }
        }
        Context ctx = appContext;
        if (ctx == null) {
            return;
        }
        final boolean accountChanged;
        synchronized (LOCK) {
            if (onlyIfNeeded && initialized) {
                return;
            }
            initialized = true;
            SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
            SharedPreferences patchPrefs = safePrefs(ctx, PATCH_PREFS_NAME);

            if (!explicitLoggedOut) {
                String[] tokenEntry = firstNonBlankEntry(flutterPrefs, TOKEN_KEYS);
                if (tokenEntry != null) {
                    cachedToken = normalizeBearerToken(tokenEntry[1]);
                    activeTokenKey = cachedToken != null ? tokenEntry[0] : null;
                } else {
                    cachedToken = null;
                    activeTokenKey = null;
                }
                cachedUsername = firstNonBlank(flutterPrefs, USERNAME_KEYS);
                cachedFullName = firstNonBlank(flutterPrefs, FULL_NAME_KEYS);
                cachedEmail = firstNonBlank(flutterPrefs, EMAIL_KEYS);
            }

            String deviceId = firstNonBlank(flutterPrefs, DEVICE_ID_KEYS);
            if (!isBlank(deviceId)) {
                hasStoredDeviceId = true;
            } else {
                hasStoredDeviceId = false;
                deviceId = computeFallbackDeviceId(ctx);
            }
            cachedDeviceId = deviceId;

            if (patchPrefs != null) {
                guestMode = readBoolSafe(patchPrefs, PREF_M3E_GUEST_MODE, false);
            }

            String lang = resolveLanguageLocked(patchPrefs, flutterPrefs);
            cachedLanguage = lang;
            TdtuM3eStrings.setLanguage(lang);

            if (cachedToken != null) {
                guestMode = false;
            }
            accountChanged = updateScheduleAccountLocked();
        }
        if (accountChanged) {
            redrawScheduleWidgets();
        }
    }

    public static boolean isLoggedIn() {
        String token = getToken();
        return token != null && !token.isEmpty();
    }

    /**
     * Fast volatile-only login check with zero disk I/O (safe for hot paths like SharedPreferences.getAll).
     */
    public static boolean isLoggedInFast() {
        String token = cachedToken;
        return token != null && !token.isEmpty();
    }

    /**
     * Lock-guarded in-memory snapshot for SharedPreferences overlay reads.
     * Performs ZERO disk I/O and never computes ANDROID_ID fallback.
     */
    public static AuthOverlaySnapshot getAuthOverlaySnapshot() {
        synchronized (LOCK) {
            String token = normalizeBearerToken(cachedToken);
            if (token == null) {
                return null;
            }
            String deviceId = (hasStoredDeviceId && !isBlank(cachedDeviceId)) ? cachedDeviceId.trim() : null;
            String username = isBlank(cachedUsername) ? null : cachedUsername.trim();
            return new AuthOverlaySnapshot(token, deviceId, username);
        }
    }

    /**
     * Returns true only if a non-blank DeviceID was explicitly stored by Flutter or saved during login.
     * False when only the local ANDROID_ID fallback hash is active.
     */
    public static boolean hasStoredDeviceId() {
        synchronized (LOCK) {
            return hasStoredDeviceId && !isBlank(cachedDeviceId);
        }
    }

    /**
     * Updates in-memory auth/identity caches immediately when an external SharedPreferences write occurs,
     * before the underlying commit finishes. Clears cached token and identity immediately when a token
     * key is set to null/blank to prevent stale pre-commit re-reads.
     */
    public static void onExternalAuthKeyChanged(String key, String value) {
        if (key == null) {
            return;
        }
        if (containsKey(TOKEN_KEYS, key)) {
            String normalized = normalizeBearerToken(value);
            boolean shouldClearCaches = false;
            final boolean scopeChanged;
            synchronized (LOCK) {
                if (normalized == null) {
                    boolean isActiveKey = activeTokenKey != null && key.equals(activeTokenKey);
                    if (!isActiveKey) {
                        if (activeTokenKey != null && cachedToken != null) {
                            return;
                        }
                        String[] fallback = findOtherNonBlankTokenLocked(key);
                        if (fallback != null) {
                            activeTokenKey = fallback[0];
                            cachedToken = fallback[1];
                            updateScheduleAccountLocked();
                            return;
                        }
                    }
                    explicitLoggedOut = true;
                    lastUnauthorizedTokenFingerprint = null;
                    cachedToken = null;
                    activeTokenKey = null;
                    cachedUsername = null;
                    cachedFullName = null;
                    cachedEmail = null;
                    guestMode = false;
                    shouldClearCaches = true;
                } else {
                    explicitLoggedOut = false;
                    updateStoredTokensLocked(key, normalized);
                    String prev = cachedToken;
                    if (prev != null && prev.equals(normalized)) {
                        if (activeTokenKey == null) {
                            activeTokenKey = key;
                        }
                        return;
                    }
                    String prevSub = extractJwtSubject(prev);
                    String nextSub = extractJwtSubject(normalized);
                    if (prev != null) {
                        boolean sameStudent = nextSub != null
                                && ((prevSub != null && prevSub.equalsIgnoreCase(nextSub))
                                || (!isBlank(cachedUsername) && cachedUsername.equalsIgnoreCase(nextSub)));
                        if (sameStudent) {
                            cachedToken = normalized;
                            activeTokenKey = key;
                            guestMode = false;
                        } else {
                            cachedUsername = !isBlank(nextSub) ? nextSub : null;
                            cachedFullName = null;
                            cachedEmail = null;
                            cachedToken = normalized;
                            activeTokenKey = key;
                            guestMode = false;
                            shouldClearCaches = true;
                        }
                    } else {
                        if (!isBlank(nextSub)
                                && (isBlank(cachedUsername) || !cachedUsername.equalsIgnoreCase(nextSub))) {
                            cachedUsername = nextSub;
                            cachedFullName = null;
                            cachedEmail = null;
                        }
                        cachedToken = normalized;
                        activeTokenKey = key;
                        guestMode = false;
                    }
                }
                scopeChanged = updateScheduleAccountLocked();
                if (shouldClearCaches) {
                    if (!scopeChanged) {
                        advanceSessionGeneration();
                    }
                    TdtuM3eApiClient.getInstance().clearMemoryCache();
                }
            }
            if (shouldClearCaches) {
                TdtuM3eApiClient.getInstance().clearDiskAndImageCaches();
            }
            if (scopeChanged || shouldClearCaches) {
                redrawScheduleWidgets();
            }
            return;
        }
        if (containsKey(DEVICE_ID_KEYS, key)) {
            synchronized (LOCK) {
                if (isBlank(value)) {
                    hasStoredDeviceId = false;
                    cachedDeviceId = null;
                } else {
                    cachedDeviceId = value.trim();
                    hasStoredDeviceId = true;
                }
            }
            return;
        }
        if (containsKey(USERNAME_KEYS, key)) {
            final boolean accountChanged;
            synchronized (LOCK) {
                if (isBlank(value)) {
                    cachedUsername = null;
                } else {
                    String trimmed = value.trim();
                    if (!isBlank(cachedUsername) && !cachedUsername.equalsIgnoreCase(trimmed)) {
                        cachedFullName = null;
                        cachedEmail = null;
                    }
                    cachedUsername = trimmed;
                }
                accountChanged = updateScheduleAccountLocked();
                if (accountChanged) {
                    TdtuM3eApiClient.getInstance().clearMemoryCache();
                }
            }
            if (accountChanged) {
                TdtuM3eApiClient.getInstance().clearDiskAndImageCaches();
                redrawScheduleWidgets();
            }
            return;
        }
        if (containsKey(FULL_NAME_KEYS, key)) {
            synchronized (LOCK) {
                cachedFullName = isBlank(value) ? null : value.trim();
            }
            return;
        }
        if (containsKey(EMAIL_KEYS, key)) {
            synchronized (LOCK) {
                cachedEmail = isBlank(value) ? null : value.trim();
            }
        }
    }

    /**
     * Flutter renews one token key only, while {@link #init} takes the first stored one, so an old
     * value left in another key would replace the renewed token.
     */
    private static void updateStoredTokensLocked(String writtenKey, String token) {
        SharedPreferences flutterPrefs = safePrefs(appContext, FLUTTER_PREFS_NAME);
        if (flutterPrefs == null) {
            return;
        }
        SharedPreferences.Editor editor = flutterPrefs.edit();
        for (String key : TOKEN_KEYS) {
            if (!key.equals(writtenKey) && flutterPrefs.contains(key)) {
                editor.putString(key, token);
            }
        }
        editor.apply();
    }

    public static String getToken() {
        String token = cachedToken;
        if (token != null && !token.isEmpty()) {
            return token;
        }
        synchronized (LOCK) {
            if (explicitLoggedOut) {
                return null;
            }
            token = cachedToken;
            if (token != null && !token.isEmpty()) {
                return token;
            }
            Context ctx = appContext;
            if (ctx == null) {
                return null;
            }
            SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
            String[] entry = firstNonBlankEntry(flutterPrefs, TOKEN_KEYS);
            if (entry != null) {
                String loaded = normalizeBearerToken(entry[1]);
                if (loaded != null) {
                    cachedToken = loaded;
                    activeTokenKey = entry[0];
                    updateScheduleAccountLocked();
                    return loaded;
                }
            }
            return null;
        }
    }

    public static String getDeviceId() {
        String id = cachedDeviceId;
        if (!isBlank(id)) {
            return id;
        }
        synchronized (LOCK) {
            id = cachedDeviceId;
            if (!isBlank(id)) {
                return id;
            }
            Context ctx = appContext;
            if (ctx != null) {
                SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
                String loaded = firstNonBlank(flutterPrefs, DEVICE_ID_KEYS);
                if (!isBlank(loaded)) {
                    hasStoredDeviceId = true;
                } else {
                    hasStoredDeviceId = false;
                    loaded = computeFallbackDeviceId(ctx);
                }
                cachedDeviceId = loaded;
                return loaded;
            }
            return "tdtu-android-m3e";
        }
    }

    public static String getUsername() {
        String username = cachedUsername;
        if (!isBlank(username)) {
            return username;
        }
        synchronized (LOCK) {
            if (explicitLoggedOut) {
                return "";
            }
            username = cachedUsername;
            if (!isBlank(username)) {
                return username;
            }
            Context ctx = appContext;
            if (ctx == null) {
                return "";
            }
            SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
            String loaded = firstNonBlank(flutterPrefs, USERNAME_KEYS);
            if (!isBlank(loaded)) {
                cachedUsername = loaded;
                updateScheduleAccountLocked();
                return loaded;
            }
            return "";
        }
    }

    public static String getFullName() {
        String name = cachedFullName;
        if (!isBlank(name)) {
            return name;
        }
        synchronized (LOCK) {
            if (explicitLoggedOut) {
                return "";
            }
            name = cachedFullName;
            if (!isBlank(name)) {
                return name;
            }
            Context ctx = appContext;
            if (ctx == null) {
                return "";
            }
            SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
            String loaded = firstNonBlank(flutterPrefs, FULL_NAME_KEYS);
            if (!isBlank(loaded)) {
                cachedFullName = loaded;
                return loaded;
            }
            return "";
        }
    }

    public static String getEmail() {
        String email = cachedEmail;
        if (!isBlank(email)) {
            return email;
        }
        synchronized (LOCK) {
            if (explicitLoggedOut) {
                return "";
            }
            email = cachedEmail;
            if (!isBlank(email)) {
                return email;
            }
            Context ctx = appContext;
            if (ctx == null) {
                return "";
            }
            SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
            String loaded = firstNonBlank(flutterPrefs, EMAIL_KEYS);
            if (!isBlank(loaded)) {
                cachedEmail = loaded;
                return loaded;
            }
            return "";
        }
    }

    public static boolean isGuestMode() {
        return !isLoggedIn() && guestMode;
    }

    public static void clearGuestModeInMemoryOnly() {
        synchronized (LOCK) {
            guestMode = false;
        }
    }

    public static void setGuestMode(Context context, boolean enabled) {
        synchronized (LOCK) {
            guestMode = enabled;
            Context ctx = resolveContext(context);
            if (ctx != null) {
                SharedPreferences patchPrefs = safePrefs(ctx, PATCH_PREFS_NAME);
                if (patchPrefs != null) {
                    try {
                        patchPrefs.edit().putBoolean(PREF_M3E_GUEST_MODE, enabled).apply();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    public static void saveLoginSession(
            Context context,
            String token,
            String username,
            String fullName,
            String email,
            String deviceId
    ) {
        String normalizedToken = normalizeBearerToken(token);
        String safeUser = trimToEmpty(username);
        String safeName = trimToEmpty(fullName);
        String safeEmail = trimToEmpty(email);
        final boolean accountChanged;
        synchronized (LOCK) {
            explicitLoggedOut = false;
            Context ctx = resolveContext(context);
            String previousUser = trimToEmpty(cachedUsername);
            String previousToken = cachedToken;
            String prevSub = extractJwtSubject(previousToken);
            String nextSub = extractJwtSubject(normalizedToken);
            restoreScheduleBindingLocked();
            if (normalizedToken != null && isBlank(nextSub) && !safeUser.isEmpty()) {
                opaqueLoginProof = sha256HexSafe(opaqueCacheScope(normalizedToken));
                opaqueLoginAccount = usernameCacheScope(safeUser);
            }
            boolean subChanged = !isBlank(nextSub) && (
                    (!isBlank(prevSub) && !prevSub.equalsIgnoreCase(nextSub))
                    || (!previousUser.isEmpty() && !previousUser.equalsIgnoreCase(nextSub))
            );
            accountChanged = subChanged
                    || (!previousUser.isEmpty() && !safeUser.isEmpty() && !previousUser.equalsIgnoreCase(safeUser))
                    || (previousToken != null && normalizedToken != null && !previousToken.equals(normalizedToken));

            boolean callerProvidedDeviceId = !isBlank(deviceId);
            String effectiveDeviceId = callerProvidedDeviceId ? deviceId.trim() : getDeviceId();
            cachedToken = normalizedToken;
            activeTokenKey = normalizedToken != null ? "flutter.token" : null;
            cachedDeviceId = effectiveDeviceId;
            if (callerProvidedDeviceId) {
                hasStoredDeviceId = true;
            }
            if (accountChanged) {
                cachedUsername = !safeUser.isEmpty() ? safeUser : (!isBlank(nextSub) ? nextSub : null);
                cachedFullName = safeName.isEmpty() ? null : safeName;
                cachedEmail = safeEmail.isEmpty() ? null : safeEmail;
            } else {
                if (!safeUser.isEmpty()) {
                    cachedUsername = safeUser;
                } else if (!isBlank(nextSub) && isBlank(cachedUsername)) {
                    cachedUsername = nextSub;
                }
                if (!safeName.isEmpty()) {
                    cachedFullName = safeName;
                }
                if (!safeEmail.isEmpty()) {
                    cachedEmail = safeEmail;
                }
            }
            guestMode = false;

            if (ctx != null) {
                SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
                if (flutterPrefs != null) {
                    try {
                        SharedPreferences.Editor ed = flutterPrefs.edit();
                        if (normalizedToken != null) {
                            ed.putString("flutter.token", normalizedToken);
                            ed.putString("flutter.id_token", normalizedToken);
                            ed.putString("flutter.Token", normalizedToken);
                        }
                        if (callerProvidedDeviceId || hasStoredDeviceId) {
                            ed.putString("flutter.DeviceID", effectiveDeviceId);
                            ed.putString("flutter.deviceid", effectiveDeviceId);
                        }
                        if (accountChanged && safeUser.isEmpty()) {
                            for (String k : USERNAME_KEYS) {
                                ed.remove(k);
                            }
                        } else if (!safeUser.isEmpty()) {
                            ed.putString("flutter.username", safeUser);
                            ed.putString("flutter.UserName", safeUser);
                            ed.putString("flutter.mssv", safeUser);
                            ed.putString("flutter.MSSV", safeUser);
                            ed.putString("flutter.Mssv", safeUser);
                        }
                        if (accountChanged && safeName.isEmpty()) {
                            for (String k : FULL_NAME_KEYS) {
                                ed.remove(k);
                            }
                        } else if (!safeName.isEmpty()) {
                            ed.putString("flutter.userFullName", safeName);
                            ed.putString("flutter.fullName", safeName);
                            ed.putString("flutter.FullName", safeName);
                        }
                        if (accountChanged && safeEmail.isEmpty()) {
                            for (String k : EMAIL_KEYS) {
                                ed.remove(k);
                            }
                        } else if (!safeEmail.isEmpty()) {
                            ed.putString("flutter.email", safeEmail);
                            ed.putString("flutter.Email", safeEmail);
                        }
                        ed.putBoolean("flutter.is_enable_login", true);
                        ed.commit();
                    } catch (Throwable ignored) {
                    }
                }
                SharedPreferences patchPrefs = safePrefs(ctx, PATCH_PREFS_NAME);
                if (patchPrefs != null) {
                    try {
                        patchPrefs.edit().putBoolean(PREF_M3E_GUEST_MODE, false).apply();
                    } catch (Throwable ignored) {
                    }
                }
            }

            if (!updateScheduleAccountLocked()) {
                advanceSessionGeneration();
            }
            if (accountChanged) {
                TdtuM3eApiClient.getInstance().clearMemoryCache();
            }
        }
        if (accountChanged) {
            TdtuM3eApiClient.getInstance().clearDiskAndImageCaches();
        }
        redrawScheduleWidgets();
    }

    public static void updateCachedProfileIdentity(String fullName, String email) {
        synchronized (LOCK) {
            if (!isBlank(fullName)) {
                cachedFullName = fullName.trim();
            }
            if (!isBlank(email)) {
                cachedEmail = email.trim();
            }
            Context ctx = appContext;
            if (ctx != null) {
                SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
                if (flutterPrefs != null) {
                    try {
                        SharedPreferences.Editor ed = flutterPrefs.edit();
                        if (!isBlank(fullName)) {
                            ed.putString("flutter.userFullName", fullName.trim());
                            ed.putString("flutter.fullName", fullName.trim());
                        }
                        if (!isBlank(email)) {
                            ed.putString("flutter.email", email.trim());
                        }
                        ed.apply();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    static int getSessionGeneration() {
        return sessionGeneration;
    }

    static int advanceSessionGeneration() {
        synchronized (LOCK) {
            return ++sessionGeneration;
        }
    }

    static boolean invalidateUnauthorizedSession(Context context, String requestToken, int expectedGen) {
        final int clearGen;
        synchronized (LOCK) {
            if (requestToken == null) {
                return false;
            }
            if (explicitLoggedOut && lastUnauthorizedTokenFingerprint != null
                    && lastUnauthorizedGen == expectedGen) {
                return lastUnauthorizedTokenFingerprint.equals(sha256HexSafe(requestToken));
            }
            if (sessionGeneration != expectedGen || !requestToken.equals(cachedToken)) {
                return false;
            }
            clearGen = clearSessionLocked(context);
            lastUnauthorizedGen = expectedGen;
            lastUnauthorizedTokenFingerprint = sha256HexSafe(requestToken);
        }
        clearSessionDiskCache(clearGen);
        redrawScheduleWidgets();
        TdtuM3eHost.onAuthTokenChanged(null, null);
        return true;
    }

    public static void clearSession(Context context) {
        final int clearGen;
        synchronized (LOCK) {
            clearGen = clearSessionLocked(context);
        }
        clearSessionDiskCache(clearGen);
        redrawScheduleWidgets();
    }

    private static int clearSessionLocked(Context context) {
        Context ctx = resolveContext(context);
        explicitLoggedOut = true;
        lastUnauthorizedTokenFingerprint = null;
        cachedToken = null;
        activeTokenKey = null;
        cachedUsername = null;
        cachedFullName = null;
        cachedEmail = null;
        guestMode = false;
        int clearGen = updateScheduleAccountLocked() ? sessionGeneration : advanceSessionGeneration();
        TdtuM3eApiClient.getInstance().clearMemoryCache();
        // A cache clear or a busy API worker must not delay or cancel durable sign-out.
        SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
        if (flutterPrefs != null) {
            try {
                SharedPreferences.Editor ed = flutterPrefs.edit();
                for (String key : TOKEN_KEYS) {
                    ed.remove(key);
                }
                for (String key : USERNAME_KEYS) {
                    ed.remove(key);
                }
                for (String key : FULL_NAME_KEYS) {
                    ed.remove(key);
                }
                for (String key : EMAIL_KEYS) {
                    ed.remove(key);
                }
                ed.remove("flutter.is_enable_login");
                ed.commit();
            } catch (Throwable ignored) {
            }
        }
        SharedPreferences patchPrefs = safePrefs(ctx, PATCH_PREFS_NAME);
        if (patchPrefs != null) {
            try {
                patchPrefs.edit().putBoolean(PREF_M3E_GUEST_MODE, false).apply();
            } catch (Throwable ignored) {
            }
        }
        return clearGen;
    }

    private static void clearSessionDiskCache(int clearGen) {
        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance();
        api.runBackgroundTask(() -> {
            if (sessionGeneration == clearGen) {
                api.clearDiskCache();
            }
        });
    }

    public static String getLanguage(Context context) {
        synchronized (LOCK) {
            Context ctx = resolveContext(context);
            if (ctx != null) {
                SharedPreferences patchPrefs = safePrefs(ctx, PATCH_PREFS_NAME);
                SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
                String lang = resolveLanguageLocked(patchPrefs, flutterPrefs);
                cachedLanguage = lang;
                TdtuM3eStrings.setLanguage(lang);
                return lang;
            }
            return cachedLanguage != null ? cachedLanguage : TdtuM3eStrings.LANG_VI;
        }
    }

    public static void setLanguageInMemoryOnly(String lang) {
        String normalized = normalizeLanguage(lang);
        synchronized (LOCK) {
            cachedLanguage = normalized;
            TdtuM3eStrings.setLanguage(normalized);
        }
    }

    public static void setLanguage(Context context, String lang) {
        String normalized = normalizeLanguage(lang);
        synchronized (LOCK) {
            cachedLanguage = normalized;
            TdtuM3eStrings.setLanguage(normalized);
            Context ctx = resolveContext(context);
            if (ctx != null) {
                SharedPreferences patchPrefs = safePrefs(ctx, PATCH_PREFS_NAME);
                if (patchPrefs != null) {
                    try {
                        patchPrefs.edit().putString(TdtuPreferences.M3E_LANGUAGE.key(), normalized).apply();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    /**
     * Returns a stable non-PII SHA-256 scope prefix for caching per-account API responses.
     */
    public static String getAccountCacheScope() {
        synchronized (LOCK) {
            return scheduleAccount;
        }
    }

    private static String accountScopeLocked() {
        String subject = extractJwtSubject(cachedToken);
        String opaqueScope = cachedToken != null && isBlank(subject) ? opaqueCacheScope(cachedToken) : null;
        if (opaqueScope != null && opaqueLoginProof != null
                && opaqueLoginProof.equals(sha256HexSafe(opaqueScope))) {
            return opaqueLoginAccount;
        }
        // Flutter's separately stored username may belong to the prior token. Only a JWT
        // subject or the username supplied with a successful native login establishes identity.
        opaqueLoginProof = null;
        opaqueLoginAccount = null;
        return !isBlank(subject) ? usernameCacheScope(subject) : opaqueScope != null ? opaqueScope : "guest";
    }

    private static String opaqueCacheScope(String token) {
        return "t_" + sha256HexSafe(token);
    }

    private static String usernameCacheScope(String username) {
        return "u_" + shortHash16(username.toLowerCase(Locale.US));
    }

    private static String shortHash16(String input) {
        String hex = sha256HexSafe(input);
        return hex.length() > 16 ? hex.substring(0, 16) : hex;
    }

    public static String extractJwtSubject(String token) {
        String normalized = normalizeBearerToken(token);
        if (normalized == null) {
            return null;
        }
        String[] parts = normalized.split("\\.", -1);
        if (parts.length != 3 || parts[0].isEmpty() || parts[1].isEmpty() || parts[2].isEmpty()) {
            return null;
        }
        byte[] payloadBytes = decodeBase64Url(parts[1]);
        if (payloadBytes == null || payloadBytes.length == 0) {
            return null;
        }
        try {
            JSONObject obj = new JSONObject(new String(payloadBytes, StandardCharsets.UTF_8));
            for (String key : JWT_SUBJECT_KEYS) {
                if (!obj.has(key) || obj.isNull(key)) {
                    continue;
                }
                Object raw = obj.opt(key);
                if (raw instanceof String || raw instanceof Number) {
                    String val = String.valueOf(raw).trim();
                    if (!val.isEmpty()) {
                        return val.toLowerCase(Locale.US);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static byte[] decodeBase64Url(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }
        int len = input.length();
        while (len > 0 && input.charAt(len - 1) == '=') {
            len--;
        }
        int rem = len & 3;
        if (len == 0 || rem == 1) {
            return null;
        }
        byte[] out = new byte[(len / 4) * 3 + (rem == 2 ? 1 : (rem == 3 ? 2 : 0))];
        int outIdx = 0;
        int i = 0;
        while (i < len) {
            int c0 = base64UrlValue(input.charAt(i++));
            int c1 = i < len ? base64UrlValue(input.charAt(i++)) : -1;
            int c2 = i < len ? base64UrlValue(input.charAt(i++)) : -2;
            int c3 = i < len ? base64UrlValue(input.charAt(i++)) : -2;
            if (c0 < 0 || c1 < 0 || c2 == -1 || c3 == -1) {
                return null;
            }
            int triple = (c0 << 18) | (c1 << 12) | ((c2 >= 0 ? c2 : 0) << 6) | (c3 >= 0 ? c3 : 0);
            out[outIdx++] = (byte) ((triple >>> 16) & 0xFF);
            if (c2 >= 0) {
                out[outIdx++] = (byte) ((triple >>> 8) & 0xFF);
            }
            if (c3 >= 0) {
                out[outIdx++] = (byte) (triple & 0xFF);
            }
        }
        return out;
    }

    private static int base64UrlValue(char c) {
        if (c >= 'A' && c <= 'Z') {
            return c - 'A';
        }
        if (c >= 'a' && c <= 'z') {
            return c - 'a' + 26;
        }
        if (c >= '0' && c <= '9') {
            return c - '0' + 52;
        }
        if (c == '-') {
            return 62;
        }
        return c == '_' ? 63 : -1;
    }

    public static String normalizeBearerToken(String rawToken) {
        if (rawToken == null) {
            return null;
        }
        String trimmed = rawToken.trim();
        if (trimmed.isEmpty() || "Bearer".equalsIgnoreCase(trimmed)) {
            return null;
        }
        if (trimmed.length() >= 7 && trimmed.regionMatches(true, 0, "Bearer ", 0, 7)) {
            trimmed = trimmed.substring(7).trim();
        }
        if (trimmed.isEmpty() || trimmed.indexOf('\r') >= 0 || trimmed.indexOf('\n') >= 0) {
            return null;
        }
        return trimmed;
    }

    // --- Safe unit-test helpers ---

    public static void initForTest(
            String token,
            String deviceId,
            String username,
            String fullName,
            String email
    ) {
        synchronized (LOCK) {
            appContext = null;
            explicitLoggedOut = false;
            cachedToken = normalizeBearerToken(token);
            activeTokenKey = null;
            cachedDeviceId = !isBlank(deviceId) ? deviceId.trim() : "test-device-id";
            hasStoredDeviceId = !isBlank(deviceId);
            cachedUsername = trimToEmpty(username);
            cachedFullName = trimToEmpty(fullName);
            cachedEmail = trimToEmpty(email);
            guestMode = false;
            updateScheduleAccountLocked();
        }
    }

    public static void resetForTest() {
        synchronized (LOCK) {
            appContext = null;
            initialized = false;
            explicitLoggedOut = false;
            lastUnauthorizedTokenFingerprint = null;
            cachedToken = null;
            activeTokenKey = null;
            cachedDeviceId = null;
            hasStoredDeviceId = false;
            cachedUsername = null;
            cachedFullName = null;
            cachedEmail = null;
            guestMode = false;
            cachedLanguage = TdtuM3eStrings.LANG_VI;
            TdtuM3eStrings.setLanguage(TdtuM3eStrings.LANG_VI);
            schedulePrefs = null;
            savedScheduleBinding = null;
            opaqueLoginProof = null;
            opaqueLoginAccount = null;
            scheduleAccount = scheduleAccountKey = "guest";
            scheduleListId = new java.security.SecureRandom().nextInt(Integer.MAX_VALUE);
            ++sessionGeneration;
        }
    }

    // --- Internal helpers ---

    private static Context resolveContext(Context context) {
        if (context != null) {
            try {
                Context app = context.getApplicationContext();
                appContext = app != null ? app : context;
            } catch (Throwable ignored) {
                appContext = context;
            }
        }
        return appContext;
    }

    private static String resolveLanguageLocked(
            SharedPreferences patchPrefs,
            SharedPreferences flutterPrefs
    ) {
        if (patchPrefs != null) {
            String prefLang = readStringSafe(patchPrefs, TdtuPreferences.M3E_LANGUAGE.key());
            if (!isBlank(prefLang)) {
                return normalizeLanguage(prefLang);
            }
        }
        if (flutterPrefs != null) {
            String flutterLang = firstNonBlank(flutterPrefs, FLUTTER_LANG_KEYS);
            if (!isBlank(flutterLang)) {
                return normalizeLanguage(flutterLang);
            }
        }
        return TdtuM3eStrings.LANG_VI;
    }

    private static String normalizeLanguage(String lang) {
        if (lang == null) {
            return TdtuM3eStrings.LANG_VI;
        }
        String norm = lang.trim().toLowerCase(Locale.US);
        if (norm.startsWith(TdtuM3eStrings.LANG_EN) || "2".equals(norm)) {
            return TdtuM3eStrings.LANG_EN;
        }
        return TdtuM3eStrings.LANG_VI;
    }

    private static SharedPreferences safePrefs(Context ctx, String name) {
        if (ctx == null || name == null) {
            return null;
        }
        try {
            return ctx.getSharedPreferences(name, Context.MODE_PRIVATE);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String firstNonBlank(SharedPreferences prefs, String[] keys) {
        String[] entry = firstNonBlankEntry(prefs, keys);
        return entry != null ? entry[1] : null;
    }

    private static String[] firstNonBlankEntry(SharedPreferences prefs, String[] keys) {
        if (prefs == null || keys == null) {
            return null;
        }
        for (String key : keys) {
            String value = readStringSafe(prefs, key);
            if (!isBlank(value)) {
                return new String[]{key, value.trim()};
            }
        }
        return null;
    }

    private static String[] findOtherNonBlankTokenLocked(String excludedKey) {
        Context ctx = appContext;
        if (ctx == null) {
            return null;
        }
        SharedPreferences flutterPrefs = safePrefs(ctx, FLUTTER_PREFS_NAME);
        if (flutterPrefs == null) {
            return null;
        }
        for (String key : TOKEN_KEYS) {
            if (key.equals(excludedKey)) {
                continue;
            }
            String token = normalizeBearerToken(readStringSafe(flutterPrefs, key));
            if (token != null) {
                return new String[]{key, token};
            }
        }
        return null;
    }

    private static String readStringSafe(SharedPreferences prefs, String key) {
        try {
            return prefs.getString(key, null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean readBoolSafe(SharedPreferences prefs, String key, boolean fallback) {
        try {
            return prefs.getBoolean(key, fallback);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    @SuppressLint("HardwareIds")
    private static String computeFallbackDeviceId(Context context) {
        try {
            if (context != null && context.getContentResolver() != null) {
                String androidId = Settings.Secure.getString(
                        context.getContentResolver(),
                        Settings.Secure.ANDROID_ID
                );
                if (!isBlank(androidId)) {
                    return sha256HexSafe(androidId);
                }
            }
        } catch (Throwable ignored) {
        }
        return "tdtu-android-m3e";
    }

    static String sha256HexSafe(String input) {
        if (input == null) {
            return "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                int hi = (b >>> 4) & 0x0F;
                int lo = b & 0x0F;
                sb.append(Character.forDigit(hi, 16));
                sb.append(Character.forDigit(lo, 16));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return String.format(Locale.US, "%08x", input.hashCode());
        }
    }

    private static boolean containsKey(String[] keys, String target) {
        if (keys == null || target == null) {
            return false;
        }
        for (String k : keys) {
            if (target.equals(k)) {
                return true;
            }
        }
        return false;
    }


    private static String trimToEmpty(String value) {
        return value != null ? value.trim() : "";
    }
}
