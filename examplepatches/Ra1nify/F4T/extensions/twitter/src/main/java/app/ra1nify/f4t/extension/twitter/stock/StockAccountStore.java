package app.ra1nify.f4t.extension.twitter.stock;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Host AppAccountManager bridge for the Harpy-owned OCF session: saves the opened
 * X account through the host's synchronous persistence entry point and removes
 * the active account/state on logout.
 */
public final class StockAccountStore {

    private static final String TAG = "F4TLogin";
    private static final long ACTIVATION_MAX_MS = 1800L;
    private static final long ACTIVATION_CANDIDATE_MAX_MS = 900L;
    private static final long ACTIVATION_POLL_MS = 50L;
    private static volatile Context lastAppContext;

    public interface SaveCallback {
        void onSaved(long userId, String name, String screenName);

        void onError(String message);
    }

    public interface LogoutCallback {
        void onCleaned();

        void onError(String message);
    }

    private StockAccountStore() {
    }

    public static void saveLoggedInAccount(final Context context, final Object mgr,
                                           final long userId, final String name,
                                           final String screenName, final String oauthToken,
                                           final String oauthTokenSecret,
                                           final String knownDeviceToken,
                                           final SaveCallback callback) {
        rememberContext(context);
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (userId <= 0L) throw new IllegalStateException("invalid user id");
                    if (oauthToken == null || oauthToken.isEmpty()
                            || oauthTokenSecret == null || oauthTokenSecret.isEmpty()) {
                        throw new IllegalStateException("missing OAuth tokens");
                    }
                    if (mgr == null) {
                        throw new IllegalStateException("host account manager not ready");
                    }
                    ClassLoader cl = mgr.getClass().getClassLoader();
                    Class<?> jhCls = Class.forName("com.x.models.jh", false, cl);
                    Object jh = jhCls.getConstructor(long.class).newInstance(userId);
                    Class<?> zgCls = Class.forName("com.x.models.zg", false, cl);
                    Class<?> settingsCls = Class.forName("com.x.models.c", false, cl);
                    Constructor<?> zgCtor = zgCls.getConstructor(
                            jhCls, String.class, String.class, String.class, String.class,
                            String.class, settingsCls, Boolean.class, Boolean.class);
                    Object zg = zgCtor.newInstance(jh, name, screenName,
                            oauthToken, oauthTokenSecret, knownDeviceToken, null, null, null);
                    Method addMethod = findAccountAddMethod(mgr, zgCls);
                    if (addMethod == null) {
                        throw new IllegalStateException("account add method not found");
                    }
                    addMethod.setAccessible(true);
                    Object result = addMethod.invoke(mgr, zg);
                    String failure = extractAccountFailure(result);
                    if (failure != null) {
                        Log.w(TAG, "saveLoggedInAccount failed msg=" + failure);
                        postError(main, callback, failure);
                        return;
                    }
                    activateHostAccountInternal(context, mgr, jh, userId);
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) callback.onSaved(userId, name, screenName);
                        }
                    });
                } catch (Throwable t) {
                    final String msg = friendlyLoginError(t);
                    Log.w(TAG, "saveLoggedInAccount failed", t);
                    postError(main, callback, msg);
                }
            }
        }, "f4t-login-save").start();
    }

    public static void logoutHostAccount(final Context context, final Object mgr,
                                         final long uid, final LogoutCallback callback) {
        rememberContext(context);
        final Handler main = new Handler(Looper.getMainLooper());
        if (mgr == null) {
            postLogoutError(main, callback, "host account manager not ready");
            return;
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    ClassLoader cl = mgr.getClass().getClassLoader();
                    Class<?> jhCls = Class.forName("com.x.models.jh", false, cl);
                    Object jh = jhCls.getConstructor(long.class).newInstance(uid);
                    Object storage = findAccountsStorage(mgr);
                    if (storage == null) {
                        throw new IllegalStateException("host account storage not found");
                    }
                    Object storedPair = findStoredAccountPair(storage, jhCls, jh);
                    Account systemAccount = extractSystemAccount(storedPair);
                    if (systemAccount == null) {
                        systemAccount = findSystemAccount(context, uid);
                    }
                    if (systemAccount != null) {
                        Method remove = findAccountRemoveMethod(storage);
                        if (remove == null) {
                            throw new IllegalStateException("account remove method not found");
                        }
                        remove.setAccessible(true);
                        remove.invoke(storage, systemAccount);
                        try {
                            AccountManager.get(context).removeAccountExplicitly(systemAccount);
                        } catch (Throwable ignored) {
                        }
                    }
                    removeStoredAccountFromCache(storage, jh, uid);
                    long nextUid = findNextRemainingUserId(storage, uid);
                    setStoredCurrentUserId(context, storage, jhCls, nextUid);
                    if (!clearHostActiveState(mgr)) {
                        throw new IllegalStateException("account state clear method not found");
                    }
                    main.post(new Runnable() {
                        @Override
                        public void run() {
                            if (callback != null) callback.onCleaned();
                        }
                    });
                } catch (Throwable t) {
                    final String msg = friendlyLoginError(t);
                    Log.w(TAG, "logoutHostAccount failed", t);
                    postLogoutError(main, callback, msg);
                }
            }
        }, "f4t-logout").start();
    }

    private static void postError(final Handler main, final SaveCallback callback,
                                  final String message) {
        main.post(new Runnable() {
            @Override
            public void run() {
                if (callback != null) callback.onError(message);
            }
        });
    }

    private static void postLogoutError(final Handler main, final LogoutCallback callback,
                                        final String message) {
        main.post(new Runnable() {
            @Override
            public void run() {
                if (callback != null) callback.onError(message);
            }
        });
    }

    private static void rememberContext(Context context) {
        if (context == null) return;
        try {
            Context app = context.getApplicationContext();
            lastAppContext = app != null ? app : context;
        } catch (Throwable ignored) {
            lastAppContext = context;
        }
    }

    /**
     * Switches the host active account to userId and confirms current_user_id changed.
     * Safe to call from background threads; polls at most ~1.8s total.
     */
    public static boolean activateHostAccount(Context context, Object mgr, long userId) {
        if (mgr == null || userId <= 0L) return false;
        try {
            ClassLoader cl = mgr.getClass().getClassLoader();
            Class<?> jhCls = Class.forName("com.x.models.jh", false, cl);
            Object jh = jhCls.getConstructor(long.class).newInstance(userId);
            return activateHostAccountInternal(context, mgr, jh, userId);
        } catch (Throwable t) {
            Log.w(TAG, "activateHostAccount failed uid=" + userId
                    + " err=" + friendlyLoginError(t));
            return false;
        }
    }

    public static boolean activateHostAccount(Object mgr, long userId) {
        return activateHostAccount(lastAppContext, mgr, userId);
    }

    private static boolean activateHostAccountInternal(Context context, Object mgr, Object jh,
                                                       long userId) {
        if (mgr == null || jh == null || userId <= 0L) return false;
        Context ctx = context != null ? context : lastAppContext;
        if (ctx != null && readCurrentUserIdPref(ctx) == userId) {
            Log.i(TAG, "host account already active uid=" + userId);
            return true;
        }
        List<Method> candidates = collectActivationCandidates(mgr, jh);
        if (candidates.isEmpty()) {
            Log.w(TAG, "activateHostAccount no candidate method uid=" + userId);
            return false;
        }
        long deadline = System.currentTimeMillis() + ACTIVATION_MAX_MS;
        for (int i = 0; i < candidates.size(); i++) {
            if (deadline - System.currentTimeMillis() <= 0L) break;
            Method m = candidates.get(i);
            try {
                m.setAccessible(true);
                m.invoke(mgr, jh);
            } catch (Throwable t) {
                Log.w(TAG, "activation candidate failed uid=" + userId
                        + " method=" + methodLabel(m) + " err=" + friendlyLoginError(t));
                continue;
            }
            if (ctx == null) {
                Log.w(TAG, "activation unverified without context uid=" + userId);
                return false;
            }
            long remaining = deadline - System.currentTimeMillis();
            if (remaining <= 0L) break;
            int left = candidates.size() - i;
            long budget = remaining / left;
            if (budget > ACTIVATION_CANDIDATE_MAX_MS) {
                budget = ACTIVATION_CANDIDATE_MAX_MS;
            }
            if (budget < 1L) budget = 1L;
            if (waitForCurrentUserId(ctx, userId, budget)) {
                Log.i(TAG, "activated host account uid=" + userId
                        + " method=" + methodLabel(m));
                return true;
            }
            Log.w(TAG, "activation candidate not confirmed uid=" + userId
                    + " method=" + methodLabel(m));
        }
        Log.w(TAG, "host account activation not confirmed uid=" + userId
                + " active=" + readCurrentUserIdPref(ctx));
        return false;
    }

    /**
     * Picks void one-arg user-id model methods. Interface-declared switch methods win;
     * non-interface handlers are treated as cleanup-like and only used when no
     * interface candidate exists.
     */
    private static List<Method> collectActivationCandidates(Object mgr, Object jh) {
        List<Method> interfaceMethods = new ArrayList<>();
        List<Method> otherMethods = new ArrayList<>();
        for (Method m : mgr.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            if (m.isSynthetic() || m.isBridge()) continue;
            if (m.getReturnType() != void.class) continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length != 1) continue;
            if (!params[0].getName().startsWith("com.x.models.")) continue;
            if (!params[0].isInstance(jh)) continue;
            if (isInterfaceMethod(m)) {
                interfaceMethods.add(m);
            } else {
                otherMethods.add(m);
            }
        }
        return interfaceMethods.isEmpty() ? otherMethods : interfaceMethods;
    }

    private static boolean isInterfaceMethod(Method method) {
        Class<?>[] params = method.getParameterTypes();
        return classImplementsMethod(method.getDeclaringClass(), method.getName(), params,
                new HashSet<Class<?>>());
    }

    private static boolean classImplementsMethod(Class<?> cls, String name, Class<?>[] params,
                                                  Set<Class<?>> visited) {
        if (cls == null || !visited.add(cls)) return false;
        Class<?>[] interfaces = cls.getInterfaces();
        if (interfaces != null) {
            for (Class<?> iface : interfaces) {
                if (interfaceDeclares(iface, name, params, visited)) return true;
            }
        }
        Class<?> superCls = cls.getSuperclass();
        return superCls != null && superCls != Object.class
                && classImplementsMethod(superCls, name, params, visited);
    }

    private static boolean interfaceDeclares(Class<?> iface, String name, Class<?>[] params,
                                              Set<Class<?>> visited) {
        if (iface == null || !visited.add(iface)) return false;
        for (Method im : iface.getDeclaredMethods()) {
            if (im.getName().equals(name)
                    && Arrays.equals(im.getParameterTypes(), params)) {
                return true;
            }
        }
        Class<?>[] parents = iface.getInterfaces();
        if (parents != null) {
            for (Class<?> parent : parents) {
                if (interfaceDeclares(parent, name, params, visited)) return true;
            }
        }
        return false;
    }

    private static boolean waitForCurrentUserId(Context context, long userId, long timeoutMs) {
        if (context == null || userId <= 0L) return false;
        long deadline = System.currentTimeMillis() + Math.max(0L, timeoutMs);
        while (true) {
            if (readCurrentUserIdPref(context) == userId) return true;
            long remaining = deadline - System.currentTimeMillis();
            if (remaining <= 0L) return false;
            try {
                Thread.sleep(Math.min(ACTIVATION_POLL_MS, remaining));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }
        }
    }

    private static long readCurrentUserIdPref(Context context) {
        if (context == null) return 0L;
        Context ctx = context;
        try {
            Context app = context.getApplicationContext();
            if (app != null) ctx = app;
        } catch (Throwable ignored) {
        }
        try {
            String pkg = ctx.getPackageName();
            if (pkg != null && !pkg.isEmpty()) {
                android.content.SharedPreferences prefs = ctx.getSharedPreferences(
                        pkg + "_preferences", Context.MODE_PRIVATE);
                if (prefs.contains("current_user_id")) {
                    return prefs.getLong("current_user_id", 0L);
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            return ctx.getSharedPreferences("com.twitter.android_preferences",
                    Context.MODE_PRIVATE).getLong("current_user_id", 0L);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static String methodLabel(Method m) {
        if (m == null) return "?";
        return m.getDeclaringClass().getSimpleName() + "." + m.getName();
    }

    private static Method findAccountAddMethod(Object mgr, Class<?> zgCls) {
        for (Method m : mgr.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length != 1) continue;
            if (!params[0].isAssignableFrom(zgCls)
                    && !params[0].getName().startsWith("java.lang.Object")) {
                continue;
            }
            Class<?> ret = m.getReturnType();
            if (ret == void.class || ret.isPrimitive() || CharSequence.class.isAssignableFrom(ret)) {
                continue;
            }
            return m;
        }
        return null;
    }

    private static Object findStoredAccountPair(Object storage, Class<?> jhCls, Object jh)
            throws Exception {
        for (Method m : storage.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length != 1) continue;
            if (!params[0].isAssignableFrom(jhCls)) continue;
            Class<?> ret = m.getReturnType();
            if (ret == void.class || ret.isPrimitive()) continue;
            try {
                m.setAccessible(true);
                Object pair = m.invoke(storage, jh);
                if (pair != null) return pair;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Account findSystemAccount(Context ctx, long uid) {
        if (ctx == null) return null;
        try {
            AccountManager am = AccountManager.get(ctx);
            Account[] accounts = am.getAccounts();
            if (accounts == null) return null;
            String want = String.valueOf(uid);
            for (Account acc : accounts) {
                if (acc == null) continue;
                String type = acc.type != null ? acc.type : "";
                if (!type.contains("twitter") && !type.contains("x.android")) continue;
                if (want.equals(am.getUserData(acc, "account_user_id"))) return acc;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Account extractSystemAccount(Object pair) {
        if (pair == null) return null;
        for (Field f : pair.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object value = f.get(pair);
                if (value instanceof Account) return (Account) value;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Method findAccountRemoveMethod(Object storage) {
        for (Method m : storage.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length != 1) continue;
            if (!params[0].isAssignableFrom(Account.class)) continue;
            if (m.getReturnType() != void.class) continue;
            return m;
        }
        return null;
    }

    private static void removeStoredAccountFromCache(Object storage, Object jh, long uid) {
        for (Field f : storage.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (!Map.class.isAssignableFrom(f.getType())) continue;
            try {
                f.setAccessible(true);
                Object value = f.get(storage);
                if (!(value instanceof Map<?, ?>)) continue;
                Map<?, ?> map = (Map<?, ?>) value;
                Iterator<? extends Map.Entry<?, ?>> it = map.entrySet().iterator();
                while (it.hasNext()) {
                    Map.Entry<?, ?> entry = it.next();
                    Object key = entry.getKey();
                    if (key == jh || extractLongKey(key) == uid) {
                        try {
                            it.remove();
                        } catch (Throwable ignored) {
                            try {
                                map.remove(key);
                            } catch (Throwable ignored2) {
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static long findNextRemainingUserId(Object storage, long removedUid) {
        if (storage == null) return -1L;
        for (Field f : storage.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (!Map.class.isAssignableFrom(f.getType())) continue;
            try {
                f.setAccessible(true);
                Object value = f.get(storage);
                if (!(value instanceof Map<?, ?>)) continue;
                for (Object key : ((Map<?, ?>) value).keySet()) {
                    long candidate = extractLongKey(key);
                    if (candidate > 0L && candidate != removedUid) {
                        return candidate;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return -1L;
    }

    /** Updates o0's persisted current_user_id (via o0.i(jh) or SharedPreferences fallback). */
    private static void setStoredCurrentUserId(Context context, Object storage,
                                               Class<?> jhCls, long nextUid) {
        boolean updated = false;
        if (storage != null && jhCls != null) {
            try {
                Object nextJh = jhCls.getConstructor(long.class).newInstance(nextUid);
                for (Method m : storage.getClass().getDeclaredMethods()) {
                    if (Modifier.isStatic(m.getModifiers())) continue;
                    if (m.getReturnType() != void.class) continue;
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length != 1 || !params[0].isAssignableFrom(jhCls)) continue;
                    m.setAccessible(true);
                    m.invoke(storage, nextJh);
                    updated = true;
                    break;
                }
            } catch (Throwable t) {
                Log.w(TAG, "setStoredCurrentUserId via storage failed", t);
            }
        }
        if (!updated && context != null) {
            Context ctx = context;
            try {
                Context app = context.getApplicationContext();
                if (app != null) ctx = app;
            } catch (Throwable ignored) {
            }
            String prefName = null;
            try {
                String pkg = ctx.getPackageName();
                if (pkg != null && !pkg.isEmpty()) prefName = pkg + "_preferences";
            } catch (Throwable ignored) {
            }
            if (prefName == null) prefName = "com.twitter.android_preferences";
            try {
                android.content.SharedPreferences.Editor editor =
                        ctx.getSharedPreferences(prefName, Context.MODE_PRIVATE).edit();
                if (nextUid > 0L) {
                    editor.putLong("current_user_id", nextUid);
                } else {
                    editor.remove("current_user_id");
                }
                editor.commit();
            } catch (Throwable t) {
                Log.w(TAG, "setStoredCurrentUserId pref fallback failed", t);
            }
        }
    }

    private static long extractLongKey(Object key) {
        if (key == null) return -1L;
        try {
            for (Field f : key.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType() == long.class) {
                    f.setAccessible(true);
                    return f.getLong(key);
                }
            }
        } catch (Throwable ignored) {
        }
        return -1L;
    }

    private static boolean clearHostActiveState(Object mgr) {
        for (Method m : mgr.getClass().getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())) continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length != 1) continue;
            if (m.getReturnType() != void.class) continue;
            if (!isAccountPairClass(params[0])) continue;
            try {
                m.setAccessible(true);
                m.invoke(mgr, new Object[]{null});
                return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private static boolean isAccountPairClass(Class<?> cls) {
        if (cls == null || !cls.getName().startsWith("com.x.")) return false;
        boolean hasAccount = false;
        boolean hasModel = false;
        for (Field f : cls.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType() == Account.class) hasAccount = true;
            if (f.getType().getName().startsWith("com.x.models.")) hasModel = true;
        }
        return hasAccount && hasModel;
    }

    private static Object findAccountsStorage(Object mgr) {
        for (Field f : mgr.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                Object val = f.get(mgr);
                if (val == null) continue;
                boolean hasMap = false;
                for (Field sf : val.getClass().getDeclaredFields()) {
                    if (ConcurrentHashMap.class.isAssignableFrom(sf.getType())) {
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
            if (Modifier.isStatic(m.getModifiers())) continue;
            if (m.getParameterTypes().length == 0
                    && java.util.List.class.isAssignableFrom(m.getReturnType())) {
                return m;
            }
        }
        return null;
    }

    private static String extractAccountFailure(Object value) {
        if (value == null) return "account operation returned no result";
        if (value instanceof Throwable) return friendlyLoginError((Throwable) value);
        String cls = value.getClass().getName();
        if (cls.equals("com.x.result.c")) return null;
        if (cls.equals("com.x.result.b")) {
            String msg = null;
            String label = null;
            Throwable err = null;
            try {
                for (Field f : value.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    Object inner = f.get(value);
                    if (inner instanceof Throwable) err = (Throwable) inner;
                    if (inner instanceof String) {
                        String s = (String) inner;
                        if (!s.trim().isEmpty()) {
                            if ("b".equals(f.getName())) label = s;
                            else if (msg == null) msg = s;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            if (err != null) return friendlyLoginError(err);
            if (msg != null) return msg;
            if (label != null) return label;
            return "account operation failed";
        }
        try {
            for (Field f : value.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object inner = f.get(value);
                if (inner instanceof Throwable) return friendlyLoginError((Throwable) inner);
            }
        } catch (Throwable ignored) {
        }
        return "account operation did not succeed";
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
}
