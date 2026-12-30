package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.stock.StockAccountStore;
import app.ra1nify.f4t.extension.twitter.stock.StockUserGraph;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Owns the signed-in account surface: host account-manager and user-component
 * captures, active-user resolution, profile/avatar caches, and account switching.
 * The patch-facing entrypoints live in HarpyEntry and delegate here.
 */
final class HarpyAccount {

    private static final String TAG = "F4THarpy";

    /** Receives updates when the signed-in user's profile info becomes available or richer. */
    public interface CurrentUserListener {
        void onCurrentUser(UserModel user);
    }

    private static final int PROFILE_CACHE_LIMIT = 200;
    private static final Object ACCOUNT_SYNC_LOCK = new Object();
    private static final AtomicBoolean SWITCH_IN_PROGRESS = new AtomicBoolean(false);
    private static final java.util.concurrent.ExecutorService ACCOUNT_SWITCH_EXECUTOR =
            java.util.concurrent.Executors.newSingleThreadExecutor(
                    new java.util.concurrent.ThreadFactory() {
                        @Override
                        public Thread newThread(Runnable r) {
                            Thread t = new Thread(r, "f4t-account-switch");
                            t.setDaemon(true);
                            return t;
                        }
                    });
    private static volatile android.content.Context appContext;
    private static volatile UserModel currentUser;
    private static volatile long activeUserId;
    private static volatile Object accountManager;
    private static volatile Object userComponentProvider;
    private static final List<CurrentUserListener> CURRENT_USER_LISTENERS = new ArrayList<>();
    private static final List<Runnable> BACKEND_READY_LISTENERS = new ArrayList<>();
    private static final java.util.Map<String, UserModel> PROFILES_BY_HANDLE =
            new java.util.LinkedHashMap<String, UserModel>(16, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(
                        java.util.Map.Entry<String, UserModel> eldest) {
                    return size() > PROFILE_CACHE_LIMIT;
                }
            };

    private HarpyAccount() {
    }

    public static void addCurrentUserListener(CurrentUserListener listener) {
        if (listener == null) return;
        synchronized (CURRENT_USER_LISTENERS) {
            if (!CURRENT_USER_LISTENERS.contains(listener)) {
                CURRENT_USER_LISTENERS.add(listener);
            }
        }
        UserModel current = currentUser;
        if (current != null) listener.onCurrentUser(current);
    }

    static void removeCurrentUserListener(CurrentUserListener listener) {
        synchronized (CURRENT_USER_LISTENERS) {
            CURRENT_USER_LISTENERS.remove(listener);
        }
    }

    static void addBackendReadyListener(Runnable listener) {
        if (listener == null) return;
        synchronized (BACKEND_READY_LISTENERS) {
            if (!BACKEND_READY_LISTENERS.contains(listener)) {
                BACKEND_READY_LISTENERS.add(listener);
            }
        }
    }

    static void removeBackendReadyListener(Runnable listener) {
        if (listener == null) return;
        synchronized (BACKEND_READY_LISTENERS) {
            BACKEND_READY_LISTENERS.remove(listener);
        }
    }

    static UserModel getCurrentUser() {
        return currentUser;
    }

    static UserModel getProfileForHandle(String handle) {
        if (handle == null || handle.isEmpty()) return null;
        String key = handle.toLowerCase(java.util.Locale.ROOT);
        synchronized (PROFILES_BY_HANDLE) {
            return PROFILES_BY_HANDLE.get(key);
        }
    }

    static void cacheProfile(UserModel user) {
        if (user == null || user.screenName == null || user.screenName.isEmpty()) return;
        String key = user.screenName.toLowerCase(java.util.Locale.ROOT);
        synchronized (PROFILES_BY_HANDLE) {
            PROFILES_BY_HANDLE.put(key, user);
        }
        UserModel notifyUser = null;
        synchronized (ACCOUNT_SYNC_LOCK) {
            UserModel current = currentUser;
            if (current != null && user.screenName.equalsIgnoreCase(current.screenName)) {
                if (user.name.isEmpty()) user.name = current.name;
                if (user.avatarUrl.isEmpty()) user.avatarUrl = current.avatarUrl;
                currentUser = user;
                notifyUser = user;
            }
        }
        if (notifyUser != null) {
            notifyCurrentUser(notifyUser);
        }
    }

    /** Returns a stable per-account storage scope key ("u_<uid>", or "u_0" if signed out). */
    static String activeScopeKey(android.content.Context context) {
        long uid = activeUserId;
        if (uid <= 0L) uid = readActiveUserId(context);
        return uid > 0L ? "u_" + uid : "u_0";
    }

    private static void clearAccountScopedCaches(Context ctx, long purgeQueueForUid) {
        synchronized (PROFILES_BY_HANDLE) {
            PROFILES_BY_HANDLE.clear();
        }
        try {
            TweetModel.clearVariantsCache();
        } catch (Throwable ignored) {
        }
        try {
            if (HarpyBackend.isInstalled() && HarpyBackend.get().dm() != null) {
                HarpyBackend.get().dm().clearConversations();
            }
        } catch (Throwable ignored) {
        }
        try {
            StockUserGraph.clearCache();
        } catch (Throwable ignored) {
        }
        if (ctx != null && purgeQueueForUid > 0L) {
            try {
                DurableActionsQueue.clearForUser(ctx, purgeQueueForUid);
            } catch (Throwable ignored) {
            }
        }
    }

    /** Called from AppAccountManager constructor with the live host account manager. */
    public static void captureAccountManager(Object manager) {
        if (manager == null) return;
        accountManager = manager;
        Log.i(TAG, "accountManager captured " + manager.getClass().getName());
    }

    /** Called from UserComponentProvider constructor with the live component map holder. */
    public static void captureUserComponentProvider(Object provider) {
        if (provider == null) return;
        userComponentProvider = provider;
        app.ra1nify.f4t.extension.twitter.stock.StockUserGraph.setUserComponentProvider(provider);
        BackendInstaller.ensureInstalled();
        Log.i(TAG, "userComponentProvider captured " + provider.getClass().getName());
        final List<Runnable> snapshot;
        synchronized (BACKEND_READY_LISTENERS) {
            if (BACKEND_READY_LISTENERS.isEmpty()) return;
            snapshot = new ArrayList<>(BACKEND_READY_LISTENERS);
        }
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < snapshot.size(); i++) {
                    Runnable listener = snapshot.get(i);
                    if (listener == null) continue;
                    try {
                        listener.run();
                    } catch (Throwable t) {
                        Log.w(TAG, "backend ready listener failed", t);
                    }
                }
            }
        });
    }

    /** Reads X's authoritative active user id via AppAccountManager, then host prefs. */
    static long readActiveUserId(android.content.Context context) {
        long liveId = extractUserIdFromUserData(readActiveUserDataObj());
        if (liveId > 0L) return liveId;
        android.content.Context ctx = context != null ? context : appContext;
        if (ctx == null) return 0L;
        String pkg = ctx.getPackageName();
        if (pkg != null && !pkg.isEmpty()) {
            try {
                long uid = ctx.getSharedPreferences(pkg + "_preferences",
                        android.content.Context.MODE_PRIVATE).getLong("current_user_id", 0L);
                if (uid > 0L) return uid;
            } catch (Throwable ignored) {
            }
        }
        try {
            long uid = ctx.getSharedPreferences("com.twitter.android_preferences",
                    android.content.Context.MODE_PRIVATE).getLong("current_user_id", 0L);
            if (uid > 0L) return uid;
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    /** Lists all signed-in accounts on the device, preferring host account storage. */
    static List<UserModel> listAccounts(android.content.Context context) {
        android.content.Context ctx = context != null ? context : appContext;
        List<UserModel> result = new ArrayList<>();
        java.util.HashSet<String> seenIds = new java.util.HashSet<>();
        java.util.HashMap<String, android.accounts.Account> sysById = new java.util.HashMap<>();
        android.accounts.AccountManager am = null;
        try {
            if (ctx != null) {
                am = android.accounts.AccountManager.get(ctx);
                android.accounts.Account[] sysAccounts = am.getAccounts();
                if (sysAccounts != null) {
                    for (android.accounts.Account acc : sysAccounts) {
                        if (acc == null) continue;
                        String type = acc.type != null ? acc.type : "";
                        if (!type.contains("twitter") && !type.contains("x.android")) continue;
                        String aid = am.getUserData(acc, "account_user_id");
                        if (aid != null && !aid.isEmpty()) sysById.put(aid, acc);
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        Object mgr = accountManager;
        if (mgr != null) {
            try {
                Object storage = findAccountsStorage(mgr);
                if (storage != null) {
                    List<?> entries = invokeZeroArgList(storage);
                    if (entries != null) {
                        for (Object entry : entries) {
                            Object userData = findUserDataInAppAccount(entry);
                            long uid = extractUserIdFromUserData(userData);
                            if (uid <= 0L) continue;
                            String idStr = String.valueOf(uid);
                            if (!seenIds.add(idStr)) continue;
                            UserModel model = buildAccountModel(
                                    idStr, userData, am, sysById.get(idStr));
                            if (model != null) result.add(model);
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "host listAccounts failed", t);
            }
        }

        if (am != null) {
            try {
                android.accounts.Account[] sysAccounts = am.getAccounts();
                if (sysAccounts != null) {
                    for (android.accounts.Account acc : sysAccounts) {
                        if (acc == null) continue;
                        String type = acc.type != null ? acc.type : "";
                        if (!type.contains("twitter") && !type.contains("x.android")) continue;
                        String aid = am.getUserData(acc, "account_user_id");
                        if (aid == null || aid.isEmpty() || !seenIds.add(aid)) continue;
                        UserModel model = buildAccountModel(aid, null, am, acc);
                        if (model != null) result.add(model);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return result;
    }

    /** Triggers host account switching to targetUserId and syncs Harpy caches on completion. */
    static void switchAccount(final long targetUserId, final Runnable onComplete) {
        final android.os.Handler main =
                new android.os.Handler(android.os.Looper.getMainLooper());
        ACCOUNT_SWITCH_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                SWITCH_IN_PROGRESS.set(true);
                try {
                    Object mgr = accountManager;
                    if (mgr != null && targetUserId > 0L) {
                        invokeSwitchOnManager(mgr, targetUserId);
                    }
                } catch (Throwable t) {
                    Log.w(TAG, "switchAccount failed target=" + targetUserId, t);
                } finally {
                    SWITCH_IN_PROGRESS.set(false);
                }
                try {
                    syncActiveAccount(appContext);
                } catch (Throwable t) {
                    Log.w(TAG, "syncActiveAccount after switch failed target=" + targetUserId, t);
                }
                if (onComplete != null) {
                    main.post(onComplete);
                }
            }
        });
    }

    /** Loads cached current-user data and syncs when the host active account changes. */
    static void loadCurrentAccount(android.content.Context context) {
        syncActiveAccount(context);
    }

    /**
     * Checks whether the host active user id changed; if so, clears per-account caches
     * and notifies CurrentUserListeners.
     *
     * @return true if an active account change occurred compared to the last tracked user id
     */
    static boolean syncActiveAccount(android.content.Context context) {
        if (context != null) appContext = context.getApplicationContext();
        android.content.Context ctx = appContext != null ? appContext : context;
        if (ctx == null) return false;
        BackendInstaller.ensureHostSpecLoaded(ctx);

        boolean switched;
        boolean shouldNotify = false;
        UserModel notifyUser = null;

        synchronized (ACCOUNT_SYNC_LOCK) {
            long prevUid = activeUserId;
            long newUid = readActiveUserId(ctx);
            switched = prevUid > 0L && newUid > 0L && prevUid != newUid;

            android.content.SharedPreferences prefs =
                    ctx.getSharedPreferences("f4t_harpy", android.content.Context.MODE_PRIVATE);

            if (switched) {
                Log.i(TAG, "account switched: " + prevUid + " -> " + newUid);
                prefs.edit().remove("cachedCurrentUserJson").apply();
                TweetCache.clear(ctx);
                clearAccountScopedCaches(ctx, 0L);
                activeUserId = newUid;
            } else if (newUid > 0L) {
                activeUserId = newUid;
            }

            String activeId = newUid > 0L ? String.valueOf(newUid) : "";
            UserModel loaded = UserModel.fromJson(prefs.getString("cachedCurrentUserJson", null));
            if (loaded != null) {
                String cachedId = loaded.id != null ? loaded.id : "";
                if (!activeId.isEmpty() && !activeId.equals(cachedId)) {
                    loaded = null;
                    prefs.edit().remove("cachedCurrentUserJson").apply();
                    TweetCache.clear(ctx);
                }
            }

            Object liveData = readActiveUserDataObj();
            try {
                android.accounts.AccountManager am = android.accounts.AccountManager.get(ctx);
                android.accounts.Account[] accounts = am.getAccounts();
                android.accounts.Account selected = null;
                android.accounts.Account firstTwitter = null;
                if (accounts != null) {
                    for (android.accounts.Account account : accounts) {
                        if (account == null) continue;
                        String type = account.type != null ? account.type : "";
                        if (!type.contains("twitter") && !type.contains("x.android")) continue;
                        if (firstTwitter == null) firstTwitter = account;
                        if (!activeId.isEmpty()) {
                            String accountId = am.getUserData(account, "account_user_id");
                            if (activeId.equals(accountId)) {
                                selected = account;
                                break;
                            }
                        }
                    }
                }
                // Only fall back to the first device account when the host has no active id at all.
                if (selected == null && activeId.isEmpty()) selected = firstTwitter;
                if (loaded == null && (selected != null || liveData != null)) {
                    loaded = new UserModel();
                }
                if (loaded != null) {
                    UserModel resolved = buildAccountModel(activeId, liveData, am, selected);
                    if (resolved != null) {
                        if (!resolved.id.isEmpty()) loaded.id = resolved.id;
                        if (!resolved.screenName.isEmpty()) loaded.screenName = resolved.screenName;
                        if (!resolved.name.isEmpty()) loaded.name = resolved.name;
                    }
                    if (loaded.avatarUrl.isEmpty() && !loaded.screenName.isEmpty()) {
                        UserModel rich = getProfileForHandle(loaded.screenName);
                        if (rich != null) {
                            if (!rich.avatarUrl.isEmpty()) loaded.avatarUrl = rich.avatarUrl;
                            if (!rich.bannerUrl.isEmpty()) loaded.bannerUrl = rich.bannerUrl;
                            if (!rich.bio.isEmpty()) loaded.bio = rich.bio;
                            if (rich.followingCount >= 0) loaded.followingCount = rich.followingCount;
                            if (rich.followersCount >= 0) loaded.followersCount = rich.followersCount;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }

            if (loaded != null && (!loaded.screenName.isEmpty()
                    || !loaded.name.isEmpty() || !loaded.id.isEmpty())) {
                currentUser = loaded;
                String json = loaded.toJson();
                if (json != null) {
                    prefs.edit().putString("cachedCurrentUserJson", json).apply();
                }
                Log.i(TAG, "active account id=" + loaded.id + " handle=" + loaded.screenName);
                notifyUser = loaded;
                shouldNotify = true;
            } else if (switched) {
                currentUser = null;
                notifyUser = null;
                shouldNotify = true;
            }
        }
        if (shouldNotify) {
            notifyCurrentUser(notifyUser);
        }
        return switched;
    }

    private static UserModel buildAccountModel(String userId, Object vgObj,
                                             android.accounts.AccountManager am,
                                             android.accounts.Account sysAcc) {
        String id = userId != null ? userId : "";
        if (id.isEmpty() && vgObj != null) {
            long parsed = extractUserIdFromUserData(vgObj);
            if (parsed > 0L) id = String.valueOf(parsed);
        }
        String username = "";
        String displayName = "";
        if (am != null && sysAcc != null) {
            try {
                String u = am.getUserData(sysAcc, "com.twitter.android.username");
                if (u != null && !u.isEmpty()) username = u;
                String d = am.getUserData(sysAcc, "com.twitter.android.name");
                if (d != null && !d.isEmpty()) displayName = d;
                if (username.isEmpty() && sysAcc.name != null && !sysAcc.name.isEmpty()) {
                    username = sysAcc.name.startsWith("@")
                            ? sysAcc.name.substring(1) : sysAcc.name;
                }
            } catch (Throwable ignored) {
            }
        }
        if (vgObj != null && (username.isEmpty() || displayName.isEmpty())) {
            String[] pair = extractNamesFromUserData(vgObj);
            if (displayName.isEmpty() && pair[0] != null) displayName = pair[0];
            if (username.isEmpty() && pair[1] != null) username = pair[1];
        }
        if (id.isEmpty() && username.isEmpty() && displayName.isEmpty()) return null;
        UserModel model = new UserModel();
        model.id = id;
        model.screenName = username;
        model.name = !displayName.isEmpty() ? displayName : username;
        return model;
    }

    private static Object readActiveUserDataObj() {
        Object mgr = accountManager;
        if (mgr == null) return null;
        boolean sawStateFlow = false;
        for (Field f : mgr.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object holder = f.get(mgr);
                if (holder == null) continue;
                Method getValue;
                try {
                    getValue = holder.getClass().getMethod("getValue");
                } catch (NoSuchMethodException ignored) {
                    continue;
                }
                if (getValue.getParameterTypes().length != 0) continue;
                sawStateFlow = true;
                Object val = getValue.invoke(holder);
                if (val == null) continue;
                if (val.getClass().getName().startsWith("com.x.models.")
                        && hasUserIdentifierField(val.getClass())) {
                    if (extractUserIdFromUserData(val) > 0L) return val;
                    continue;
                }
                Object unwrapped = findUserDataInAppAccount(val);
                if (unwrapped != null && extractUserIdFromUserData(unwrapped) > 0L) {
                    return unwrapped;
                }
            } catch (Throwable ignored) {
            }
        }
        // Only fall back to the side-effecting getter when no StateFlow field exists and not switching.
        if (sawStateFlow || SWITCH_IN_PROGRESS.get()) return null;
        for (Method m : mgr.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            if (m.getParameterTypes().length != 0) continue;
            Class<?> ret = m.getReturnType();
            if (!ret.getName().startsWith("com.x.models.")) continue;
            if (!hasUserIdentifierField(ret)) continue;
            try {
                m.setAccessible(true);
                return m.invoke(mgr);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static boolean hasUserIdentifierField(Class<?> cls) {
        for (Field f : cls.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            if (!f.getType().getName().startsWith("com.x.models.")) continue;
            if (countLongFields(f.getType()) == 1) return true;
        }
        return false;
    }

    private static int countLongFields(Class<?> cls) {
        int count = 0;
        for (Field f : cls.getDeclaredFields()) {
            if (!java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && f.getType() == long.class) {
                count++;
            }
        }
        return count;
    }

    private static long extractUserIdFromUserData(Object vgObj) {
        if (vgObj == null) return 0L;
        for (Field f : vgObj.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            if (!f.getType().getName().startsWith("com.x.models.")) continue;
            if (countLongFields(f.getType()) != 1) continue;
            try {
                f.setAccessible(true);
                Object fh = f.get(vgObj);
                if (fh == null) continue;
                for (Field lf : fh.getClass().getDeclaredFields()) {
                    if (!java.lang.reflect.Modifier.isStatic(lf.getModifiers())
                            && lf.getType() == long.class) {
                        lf.setAccessible(true);
                        long val = lf.getLong(fh);
                        if (val > 0L) return val;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return 0L;
    }

    private static String[] extractNamesFromUserData(Object vgObj) {
        String[] out = new String[]{"", ""};
        if (vgObj == null) return out;
        String desc = null;
        try {
            desc = vgObj.toString();
        } catch (Throwable ignored) {
        }
        if (desc != null && !desc.isEmpty()) {
            String name = extractLabeledField(desc, new String[]{"displayName=", "name="});
            String handle = extractLabeledField(desc,
                    new String[]{"screenName=", "userName=", "username="});
            if (isValidDisplayName(name)) out[0] = name;
            if (isValidHandle(handle)) out[1] = handle;
        }
        if (out[0].isEmpty() || out[1].isEmpty()) {
            int fallbackIdx = 0;
            for (Field f : vgObj.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType() != String.class) continue;
                if (fallbackIdx >= 2) break;
                try {
                    f.setAccessible(true);
                    Object v = f.get(vgObj);
                    String s = v != null ? String.valueOf(v).trim() : "";
                    if (fallbackIdx == 0 && out[0].isEmpty() && isValidDisplayName(s)) {
                        out[0] = s;
                    } else if (fallbackIdx == 1 && out[1].isEmpty() && isValidHandle(s)) {
                        out[1] = s;
                    }
                } catch (Throwable ignored) {
                }
                fallbackIdx++;
            }
        }
        return out;
    }

    private static String extractLabeledField(String desc, String[] labels) {
        for (String label : labels) {
            int pos = -1;
            int from = 0;
            while (from < desc.length()) {
                int hit = desc.indexOf(label, from);
                if (hit < 0) break;
                if (hit == 0 || desc.charAt(hit - 1) == ' '
                        || desc.charAt(hit - 1) == '(' || desc.charAt(hit - 1) == ',') {
                    pos = hit + label.length();
                    break;
                }
                from = hit + 1;
            }
            if (pos < 0 || pos >= desc.length()) continue;
            int end = desc.length();
            int comma = desc.indexOf(", ", pos);
            if (comma >= 0 && comma < end) end = comma;
            int close = desc.indexOf(')', pos);
            if (close >= 0 && close < end) end = close;
            String value = desc.substring(pos, end).trim();
            if (!value.isEmpty() && !"null".equals(value)) return value;
        }
        return "";
    }

    private static boolean isLikelyToken(String value) {
        if (value == null || value.isEmpty() || "null".equals(value)) return true;
        if (value.length() > 40) return true;
        if (value.contains("***") || value.equalsIgnoreCase("[redacted]")
                || value.equalsIgnoreCase("redacted")) {
            return true;
        }
        int dash = value.indexOf('-');
        if (dash > 0 && value.length() >= 18) {
            boolean prefixDigits = true;
            for (int i = 0; i < dash; i++) {
                if (!Character.isDigit(value.charAt(i))) {
                    prefixDigits = false;
                    break;
                }
            }
            if (prefixDigits) return true;
        }
        return false;
    }

    private static boolean isValidDisplayName(String value) {
        return !isLikelyToken(value) && value.length() <= 40;
    }

    private static boolean isValidHandle(String value) {
        if (isLikelyToken(value) || value.length() > 30) return false;
        String clean = value.startsWith("@") ? value.substring(1) : value;
        if (clean.isEmpty()) return false;
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '_';
            if (!ok) return false;
        }
        return true;
    }

    private static Object findAccountsStorage(Object mgr) {
        for (Field f : mgr.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object val = f.get(mgr);
                if (val == null) continue;
                boolean hasMap = false;
                for (Field sf : val.getClass().getDeclaredFields()) {
                    if (java.util.concurrent.ConcurrentHashMap.class
                            .isAssignableFrom(sf.getType())) {
                        hasMap = true;
                        break;
                    }
                }
                if (hasMap && findZeroArgListMethod(val.getClass()) != null) {
                    return val;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Method findZeroArgListMethod(Class<?> cls) {
        for (Method m : cls.getDeclaredMethods()) {
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
            if (m.getParameterTypes().length == 0
                    && List.class.isAssignableFrom(m.getReturnType())) {
                return m;
            }
        }
        return null;
    }

    private static List<?> invokeZeroArgList(Object storage) {
        Method m = findZeroArgListMethod(storage.getClass());
        if (m == null) return null;
        try {
            m.setAccessible(true);
            Object res = m.invoke(storage);
            return res instanceof List ? (List<?>) res : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object findUserDataInAppAccount(Object appAccount) {
        if (appAccount == null) return null;
        for (Field f : appAccount.getClass().getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType().getName().startsWith("com.x.models.")
                    && hasUserIdentifierField(f.getType())) {
                try {
                    f.setAccessible(true);
                    return f.get(appAccount);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static void invokeSwitchOnManager(Object mgr, long targetUserId) throws Exception {
        if (mgr == null || targetUserId <= 0L) {
            throw new IllegalStateException("switch target unavailable");
        }
        boolean confirmed = StockAccountStore.activateHostAccount(
                appContext, mgr, targetUserId);
        if (!confirmed) {
            throw new IllegalStateException("host account switch not confirmed");
        }
        Log.i(TAG, "dispatched host account switch target=" + targetUserId);
    }

    private static void notifyCurrentUser(UserModel user) {
        if (user != null && appContext != null && user.id != null && !user.id.isEmpty()
                && user.avatarUrl != null && !user.avatarUrl.isEmpty()) {
            cacheAccountAvatar(appContext, user.id, user.avatarUrl);
        }
        List<CurrentUserListener> snapshot;
        synchronized (CURRENT_USER_LISTENERS) {
            snapshot = new ArrayList<>(CURRENT_USER_LISTENERS);
        }
        for (CurrentUserListener current : snapshot) {
            try {
                current.onCurrentUser(user);
            } catch (Throwable ignored) {
            }
        }
    }

    /** Returns true if the user enabled "hide promoted posts" (defaults to true). */
    static boolean isHidePromotedEnabled() {
        try {
            android.content.Context ctx = appContext;
            if (ctx != null) {
                return ctx.getSharedPreferences("f4t_harpy",
                                android.content.Context.MODE_PRIVATE)
                        .getBoolean("hidePromoted", true);
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    static void cacheAccountAvatar(android.content.Context context, String uid, String url) {
        if (context == null || uid == null || uid.isEmpty() || url == null || url.isEmpty()) {
            return;
        }
        try {
            context.getSharedPreferences("f4t_harpy", android.content.Context.MODE_PRIVATE)
                    .edit().putString("account_avatar_" + uid, url).apply();
        } catch (Throwable ignored) {
        }
    }

    static String getCachedAccountAvatar(android.content.Context context, String uid) {
        if (context == null || uid == null || uid.isEmpty()) return "";
        try {
            String url = context.getSharedPreferences("f4t_harpy",
                            android.content.Context.MODE_PRIVATE)
                    .getString("account_avatar_" + uid, "");
            return url != null ? url : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    /** Completion callback for the Harpy-owned OCF login session writer. */
    interface LoginSaveCallback {
        void onSaved(long userId, String name, String screenName);

        void onError(String message);
    }

    /** Completion callback for host logout. */
    interface LogoutCallback {
        void onDone(long nextActiveUserId);

        void onError(String message);
    }

    /**
     * Writes the OCF login credentials into the host AppAccountManager through its
     * non-suspending account persistence entry point so all host services observe a real session.
     */
    static void saveLoggedInAccount(final Context context,
                                    final long userId,
                                    final String name,
                                    final String screenName,
                                    final String oauthToken,
                                    final String oauthTokenSecret,
                                    final String knownDeviceToken,
                                    final LoginSaveCallback callback) {
        final Context ctx = context != null ? context.getApplicationContext() : appContext;
        if (ctx != null) appContext = ctx;
        StockAccountStore.saveLoggedInAccount(ctx, accountManager, userId, name, screenName,
                oauthToken, oauthTokenSecret, knownDeviceToken,
                new StockAccountStore.SaveCallback() {
                    @Override
                    public void onSaved(long savedId, String savedName, String savedScreen) {
                        finishSave(ctx, savedId, savedName, savedScreen, callback);
                    }

                    @Override
                    public void onError(String message) {
                        if (callback != null) {
                            callback.onError(message != null && !message.isEmpty()
                                    ? message : "could not save login session");
                        }
                    }
                });
    }

    private static void finishSave(Context ctx, final long userId, String name,
                                   String screenName, final LoginSaveCallback callback) {
        final Handler main = new Handler(Looper.getMainLooper());
        final String finalName = name != null ? name : "";
        final String finalScreenName = screenName != null ? screenName : "";
        main.post(new Runnable() {
            @Override
            public void run() {
                syncActiveAccount(ctx);
                final UserModel saved = new UserModel();
                saved.id = String.valueOf(userId);
                saved.name = finalName;
                saved.screenName = finalScreenName;
                if (saved.name.isEmpty()) saved.name = saved.screenName;
                synchronized (ACCOUNT_SYNC_LOCK) {
                    if (currentUser != null && saved.id.equals(currentUser.id)
                            && currentUser.avatarUrl != null && !currentUser.avatarUrl.isEmpty()) {
                        saved.avatarUrl = currentUser.avatarUrl;
                    }
                    currentUser = saved;
                    activeUserId = userId;
                }
                try {
                    android.content.SharedPreferences prefs = ctx.getSharedPreferences(
                            "f4t_harpy", Context.MODE_PRIVATE);
                    String json = saved.toJson();
                    if (json != null) prefs.edit().putString("cachedCurrentUserJson", json).apply();
                } catch (Throwable ignored) {
                }
                notifyCurrentUser(saved);
                Log.i(TAG, "login saved user id=" + userId + " handle=" + saved.screenName);
                if (callback != null) {
                    callback.onSaved(userId, saved.name, saved.screenName);
                }
            }
        });
    }

    /** Removes the active host account and reports the remaining active account (or 0). */
    static void logoutCurrentAccount(final Context context, final LogoutCallback callback) {
        final Context ctx = context != null ? context.getApplicationContext() : appContext;
        final Handler main = new Handler(Looper.getMainLooper());
        final long uid = readActiveUserId(ctx);
        if (uid <= 0L) {
            if (callback != null) main.post(new Runnable() {
                @Override
                public void run() {
                    callback.onDone(0L);
                }
            });
            return;
        }
        StockAccountStore.logoutHostAccount(ctx, accountManager, uid,
                new StockAccountStore.LogoutCallback() {
                    @Override
                    public void onCleaned() {
                        StockUserGraph.clearCache();
                        Object liveData = readActiveUserDataObj();
                        long next = extractUserIdFromUserData(liveData);
                        if (liveData == null) next = readActiveUserId(ctx);
                        if (next == uid || next < 0L) next = 0L;
                        finishLogout(ctx, uid, next, callback);
                    }

                    @Override
                    public void onError(String message) {
                        final String msg = message != null && !message.isEmpty()
                                ? message : "logout failed";
                        main.post(new Runnable() {
                            @Override
                            public void run() {
                                if (callback != null) callback.onError(msg);
                            }
                        });
                    }
                });
    }

    private static void finishLogout(final Context ctx, final long loggedOutUid,
                                     final long next, final LogoutCallback callback) {
        final Handler main = new Handler(Looper.getMainLooper());
        main.post(new Runnable() {
            @Override
            public void run() {
                if (ctx != null) {
                    try {
                        TweetCache.clear(ctx);
                        ctx.getSharedPreferences("f4t_harpy", Context.MODE_PRIVATE)
                                .edit().remove("cachedCurrentUserJson").apply();
                    } catch (Throwable ignored) {
                    }
                }
                clearAccountScopedCaches(ctx, loggedOutUid);
                if (next > 0L) {
                    synchronized (ACCOUNT_SYNC_LOCK) {
                        currentUser = null;
                        activeUserId = 0L;
                    }
                    loadCurrentAccount(ctx);
                } else {
                    synchronized (ACCOUNT_SYNC_LOCK) {
                        currentUser = null;
                        activeUserId = 0L;
                    }
                    notifyCurrentUser(null);
                }
                Log.i(TAG, "logout complete loggedOut=" + loggedOutUid + " nextActive=" + next);
                if (callback != null) callback.onDone(next);
            }
        });
    }

    private static String friendlyLoginError(Throwable t) {
        Throwable cause = t;
        while (cause != null && cause instanceof java.lang.reflect.InvocationTargetException) {
            Throwable next = cause.getCause();
            if (next == null) break;
            cause = next;
        }
        String msg = cause != null ? cause.getMessage() : null;
        if (msg == null || msg.trim().isEmpty()) {
            msg = cause != null ? cause.getClass().getSimpleName() : "account operation failed";
        }
        return msg;
    }

    static long getActiveUserIdValue() {
        return activeUserId;
    }

    static android.content.Context getAppContext() {
        return appContext;
    }
}
