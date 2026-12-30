package app.ra1nify.f4t.extension.twitter.stock;

import android.content.Context;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 * Resolves the host logged-out Retrofit Call.Factory directly from UserComponent (uid 0).
 * The factory already carries Stock X's auth/header interceptors (Basic/OAuth2,
 * guest token, client headers), so Harpy's own login client only adds the OCF
 * task payload and reuses the host transport without a custom API key or MainActivity.
 */
public final class StockLoginAuth {

    private static final String TAG = "F4TStockP0";
    private static final String OAUTH2_TOKEN_URL = "https://api.x.com/oauth2/token";

    private static volatile Context appContext;
    private static volatile Object cachedCallFactory;
    private static volatile Object cachedLoginGraph;
    private static volatile Object cachedAttestationService;
    private static volatile Object cachedAttestationCoordinator;
    private static volatile Object cachedAttestationAccount;

    private StockLoginAuth() {
    }

    public static void setAppContext(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
    }

    /**
     * Seeds the host guest-token store used by the logged-out OkHttp auth interceptor.
     * Returns true when the host AuthorizationInterceptor will add X-Guest-Token itself.
     */
    public static boolean seedHostGuestToken(Object callFactory, String guestToken) {
        if (guestToken == null || guestToken.isEmpty()) return false;
        return setHostGuestToken(callFactory, guestToken);
    }

    /** Clears the host guest-token store so the next request does not send a stale token. */
    public static boolean clearHostGuestToken(Object callFactory) {
        return setHostGuestToken(callFactory, null);
    }

    /**
     * Ensures the logged-out host transport has a valid OAuth2 Bearer grant in com.x.http.g
     * and SharedPreferences ("OAUTH_GRANT"). Fetches one via POST /oauth2/token when missing.
     */
    public static boolean ensureOAuth2BearerGrant(Object callFactory) {
        if (callFactory == null) callFactory = resolveCallFactory();
        if (callFactory == null) return false;
        try {
            Object store = findGuestTokenStore(callFactory);
            if (store != null) {
                try {
                    Method getGrant = store.getClass().getDeclaredMethod("b");
                    getGrant.setAccessible(true);
                    Object existing = getGrant.invoke(store);
                    if (existing instanceof String && !((String) existing).trim().isEmpty()) {
                        return true;
                    }
                } catch (Throwable ignored) {
                }
            }
            String prefGrant = readOAuthGrantPref();
            if (prefGrant != null && !prefGrant.isEmpty()) {
                updateHostOAuthGrantStore(store, prefGrant, false);
                return true;
            }
            StockHttpJsonEngine.HttpJsonResult res = StockHttpJsonEngine.executeLoginFormPost(
                    callFactory, OAUTH2_TOKEN_URL, "grant_type=client_credentials");
            if (res == null || !res.ok || res.json == null) {
                Log.w(TAG, "oauth2 bearer fetch failed code="
                        + (res != null ? res.code : 0)
                        + " err=" + (res != null ? res.error : "null"));
                return false;
            }
            String token = res.json.optString("access_token", "").trim();
            if (token.isEmpty()) {
                Log.w(TAG, "oauth2 bearer response missing access_token");
                return false;
            }
            persistOAuthGrantPref(token);
            updateHostOAuthGrantStore(store, token, true);
            Log.i(TAG, "oauth2 bearer grant bootstrapped store=" + (store != null));
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "ensureOAuth2BearerGrant failed", t);
            return false;
        }
    }

    /**
     * Best-effort trigger for logged-out hardware attestation (com.x.attestation.t0.b())
     * discovered via com.x.attestation.d inside the callFactory interceptor chain.
     */
    public static void primeHardwareAttestation(Object callFactory) {
        if (callFactory == null) callFactory = resolveCallFactory();
        if (callFactory == null) return;
        try {
            Object interceptor = findInterceptorByClassName(callFactory, "com.x.attestation.d");
            if (interceptor == null) return;
            Object t0 = null;
            for (Field f : interceptor.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(interceptor);
                if (val == null) continue;
                if (!"dev.zacsweers.metro.internal.e".equals(val.getClass().getName())) {
                    continue;
                }
                Object resolved = resolveMetroProvider(val);
                if (resolved != null
                        && "com.x.attestation.t0".equals(resolved.getClass().getName())) {
                    t0 = resolved;
                    break;
                }
            }
            if (t0 == null) return;
            // Respect t0.c.g() (disabled), t0.w (unattestable chain), and t0.s >= 5 (max retries).
            if (isAttestationDisabled(t0)) return;
            if (readBooleanField(t0, "w")) return;
            if (readIntField(t0, "s") >= 5) return;
            Method start = t0.getClass().getDeclaredMethod("b");
            start.setAccessible(true);
            start.invoke(t0);
            Log.i(TAG, "hardware attestation primed via t0.b()");
        } catch (Throwable t) {
            Log.w(TAG, "primeHardwareAttestation failed", t);
        }
    }

    private static boolean isAttestationDisabled(Object t0) {
        try {
            Field cf = t0.getClass().getDeclaredField("c");
            cf.setAccessible(true);
            Object flag = cf.get(t0);
            if (flag == null) return false;
            Method g = flag.getClass().getMethod("g");
            Object res = g.invoke(flag);
            return Boolean.TRUE.equals(res);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean readBooleanField(Object obj, String name) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getBoolean(obj);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int readIntField(Object obj, String name) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(obj);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    private static Object findInterceptorByClassName(Object callFactory, String targetClassName) {
        if (callFactory == null || targetClassName == null) return null;
        try {
            for (Field f : callFactory.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (!Iterable.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Object val = f.get(callFactory);
                if (!(val instanceof Iterable<?>)) continue;
                int seen = 0;
                for (Object item : (Iterable<?>) val) {
                    if (item == null || ++seen > 100) continue;
                    if (targetClassName.equals(item.getClass().getName())) {
                        return item;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Context getHostContext() {
        return appContext;
    }

    private static String readOAuthGrantPref() {
        android.content.Context ctx = getHostContext();
        if (ctx == null) return null;
        String pkg = ctx.getPackageName();
        String[] names = (pkg != null && !pkg.isEmpty())
                ? new String[]{pkg + "_preferences", "com.twitter.android_preferences"}
                : new String[]{"com.twitter.android_preferences"};
        for (String name : names) {
            try {
                String grant = ctx.getSharedPreferences(name, android.content.Context.MODE_PRIVATE)
                        .getString("OAUTH_GRANT", null);
                if (grant != null && !grant.trim().isEmpty()) {
                    return grant.trim();
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static void persistOAuthGrantPref(String token) {
        android.content.Context ctx = getHostContext();
        if (ctx == null || token == null || token.isEmpty()) return;
        String pkg = ctx.getPackageName();
        String prefName = (pkg != null && !pkg.isEmpty())
                ? pkg + "_preferences"
                : "com.twitter.android_preferences";
        try {
            ctx.getSharedPreferences(prefName, android.content.Context.MODE_PRIVATE)
                    .edit().putString("OAUTH_GRANT", token).apply();
        } catch (Throwable ignored) {
        }
    }

    private static void updateHostOAuthGrantStore(Object store, String token,
                                                  boolean persistToHostPrefs) {
        if (store == null || token == null || token.isEmpty()) return;
        if (persistToHostPrefs) {
            try {
                Field qField = store.getClass().getDeclaredField("b");
                qField.setAccessible(true);
                Object q = qField.get(store);
                if (q != null) {
                    Object editor = q.getClass().getMethod("e").invoke(q);
                    if (editor != null) {
                        editor.getClass().getMethod("putString", String.class, String.class)
                                .invoke(editor, "OAUTH_GRANT", token);
                        editor.getClass().getMethod("commit").invoke(editor);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        try {
            Field flowField = store.getClass().getDeclaredField("f");
            flowField.setAccessible(true);
            Object flow = flowField.get(store);
            if (flow != null) {
                Method setValue = flow.getClass().getMethod("setValue", Object.class);
                setValue.invoke(flow, token);
            }
        } catch (Throwable ignored) {
        }
    }

    private static boolean setHostGuestToken(Object callFactory, String guestToken) {
        if (callFactory == null) return false;
        try {
            Object store = findGuestTokenStore(callFactory);
            if (store == null) {
                Log.w(TAG, "login guest token store not found on host client");
                return false;
            }
            for (Method m : store.getClass().getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length != 1 || params[0] != String.class) continue;
                if (m.getReturnType() != void.class) continue;
                m.setAccessible(true);
                m.invoke(store, guestToken);
                Log.i(TAG, guestToken == null
                        ? "login guest token cleared from host transport"
                        : "login guest token seeded into host transport");
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "setHostGuestToken failed", t);
        }
        return false;
    }

    /**
     * Returns the host device-attestation token used by the stock login flow.
     * Reuses a cached token when present; otherwise triggers the host's
     * AppAttestation coordinator for the logged-out account (same path as the
     * stock app_attestation subtask) and waits up to 20 seconds for it.
     */
    public static String acquireHostAttestationToken(Object callFactory) {
        if (callFactory == null) callFactory = resolveCallFactory();
        if (callFactory == null) return null;
        ensureAttestationHandle();
        Object service = cachedAttestationService;
        Object account = cachedAttestationAccount;
        if (service == null || account == null) {
            Log.w(TAG, "host attestation store unavailable");
            return null;
        }
        String cached = invokeAttestationTokenLookup(service, account);
        if (cached != null && !cached.trim().isEmpty()) {
            Log.i(TAG, "host attestation token cached");
            return cached.trim();
        }
        requestHostAttestationToken(service, account);
        for (int i = 0; i < 40; i++) {
            try {
                Thread.sleep(500L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
            String token = invokeAttestationTokenLookup(service, account);
            if (token != null && !token.trim().isEmpty()) {
                Log.i(TAG, "host attestation token generated");
                return token.trim();
            }
        }
        Log.w(TAG, "host attestation token unavailable after waiting");
        return null;
    }

    private static void ensureAttestationHandle() {
        if (cachedAttestationService != null && cachedAttestationAccount != null) return;
        Object graph = cachedLoginGraph;
        if (graph == null) {
            resolveCallFactory();
            graph = cachedLoginGraph;
        }
        if (graph == null) return;
        final Object loginGraph = graph;
        final Object[] resolved = new Object[3];
        runOnMainAndWait(new Runnable() {
            @Override
            public void run() {
                try {
                    resolveAttestationHandle(loginGraph, resolved);
                } catch (Throwable t) {
                    Log.w(TAG, "resolveAttestationHandle failed", t);
                }
            }
        }, 5000L);
        if (resolved[0] != null) cachedAttestationService = resolved[0];
        if (resolved[1] != null) cachedAttestationCoordinator = resolved[1];
        if (resolved[2] != null) cachedAttestationAccount = resolved[2];
    }

    private static void resolveAttestationHandle(Object graph, Object[] out) {
        Object service = null;
        Object coordinator = null;
        Object account = null;
        try {
            Object dInterceptor = findInterceptorByClassName(
                    cachedCallFactory, "com.x.attestation.d");
            if (dInterceptor != null) {
                for (Class<?> c = dInterceptor.getClass(); c != null && c != Object.class;
                     c = c.getSuperclass()) {
                    for (Field f : c.getDeclaredFields()) {
                        if (Modifier.isStatic(f.getModifiers())) continue;
                        f.setAccessible(true);
                        Object val = f.get(dInterceptor);
                        if (val == null) continue;
                        String cn = val.getClass().getName();
                        if (service == null && (cn.equals("com.x.attestation.b")
                                || implementsInterface(val.getClass(), "com.x.attestation.a"))) {
                            service = val;
                        } else if (account == null && cn.equals("com.x.models.jh")) {
                            account = val;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "attestation interceptor inspect failed", t);
        }

        if (graph != null && (service == null || coordinator == null)) {
            try {
                for (Class<?> c = graph.getClass(); c != null && c != Object.class;
                     c = c.getSuperclass()) {
                    for (Field f : c.getDeclaredFields()) {
                        if (Modifier.isStatic(f.getModifiers())) continue;
                        f.setAccessible(true);
                        Object provider = f.get(graph);
                        if (provider == null) continue;
                        if (!"dev.zacsweers.metro.internal.e".equals(
                                provider.getClass().getName())) {
                            continue;
                        }
                        if (!wrapsAttestationFactory(provider)) continue;
                        Object value = null;
                        try {
                            value = resolveMetroProvider(provider);
                        } catch (Throwable t) {
                            Log.w(TAG, "attestation provider invoke failed", t);
                        }
                        if (value == null) continue;
                        String cn = value.getClass().getName();
                        if (service == null && (cn.equals("com.x.attestation.b")
                                || implementsInterface(value.getClass(), "com.x.attestation.a"))) {
                            service = value;
                        } else if (coordinator == null && cn.equals("com.x.attestation.h0")) {
                            coordinator = value;
                        }
                    }
                }
            } catch (Throwable t) {
                Log.w(TAG, "attestation graph resolve failed", t);
            }
        }

        if (account == null && coordinator != null) {
            account = findFieldValueByTypeName(coordinator, "com.x.models.jh");
        }
        if (account == null && graph != null) {
            account = findFieldValueByTypeName(graph, "com.x.models.jh");
        }
        out[0] = service;
        out[1] = coordinator;
        out[2] = account;
        if (service != null) {
            Log.i(TAG, "host attestation service resolved; coordinator="
                    + (coordinator != null) + " account=" + (account != null));
        }
    }

    private static boolean wrapsAttestationFactory(Object metroProvider) {
        if (metroProvider == null) return false;
        try {
            for (Field f : metroProvider.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object inner = f.get(metroProvider);
                if (inner == null) continue;
                if (inner.getClass().getName().startsWith("com.x.attestation.")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static Object resolveMetroProvider(Object provider) {
        if (provider == null) return null;
        try {
            Method m = provider.getClass().getMethod("getA");
            m.setAccessible(true);
            return m.invoke(provider);
        } catch (Throwable ignored) {
        }
        try {
            Method m = provider.getClass().getMethod("invoke");
            m.setAccessible(true);
            return m.invoke(provider);
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void requestHostAttestationToken(final Object service, final Object account) {
        runOnMainAndWait(new Runnable() {
            @Override
            public void run() {
                try {
                    clearAttestationCache(service, account);
                } catch (Throwable t) {
                    Log.w(TAG, "attestation cache clear failed", t);
                }
                Object coordinator = cachedAttestationCoordinator;
                if (coordinator == null) {
                    Log.w(TAG, "host attestation coordinator unavailable");
                    return;
                }
                try {
                    // Stock coordinator: b() resets state, a() starts generation.
                    invokeNoArgVoid(coordinator, "b");
                    invokeNoArgVoid(coordinator, "a");
                    Log.i(TAG, "host attestation generation requested");
                } catch (Throwable t) {
                    Log.w(TAG, "attestation start failed", t);
                }
            }
        }, 3000L);
    }

    private static void clearAttestationCache(Object service, Object account) throws Exception {
        for (Class<?> c = service.getClass(); c != null && c != Object.class;
             c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length != 1) continue;
                if (!params[0].isAssignableFrom(account.getClass())) continue;
                if (m.getReturnType() != void.class) continue;
                m.setAccessible(true);
                m.invoke(service, account);
                return;
            }
        }
    }

    private static void invokeNoArgVoid(Object target, String name) throws Exception {
        for (Class<?> c = target.getClass(); c != null && c != Object.class;
             c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                if (Modifier.isStatic(m.getModifiers())) continue;
                m.setAccessible(true);
                m.invoke(target);
                return;
            } catch (NoSuchMethodException ignored) {
            }
        }
        Log.w(TAG, "attestation coordinator method missing: " + name);
    }

    private static void runOnMainAndWait(final Runnable task, long timeoutMs) {
        if (task == null) return;
        android.os.Looper mainLooper = android.os.Looper.getMainLooper();
        if (mainLooper == null || android.os.Looper.myLooper() == mainLooper) {
            task.run();
            return;
        }
        final java.util.concurrent.CountDownLatch latch =
                new java.util.concurrent.CountDownLatch(1);
        boolean posted = new android.os.Handler(mainLooper).post(new Runnable() {
            @Override
            public void run() {
                try {
                    task.run();
                } finally {
                    latch.countDown();
                }
            }
        });
        if (!posted) return;
        try {
            latch.await(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static Object findFieldValueByTypeName(Object obj, String typeName) {
        try {
            for (Class<?> c = obj.getClass(); c != null && c != Object.class;
                 c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    if (!f.getType().getName().equals(typeName)) continue;
                    f.setAccessible(true);
                    Object value = f.get(obj);
                    if (value != null) return value;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String invokeAttestationTokenLookup(Object service, Object accountId) {
        if (service == null || accountId == null) return null;
        for (Class<?> c = service.getClass(); c != null && c != Object.class;
             c = c.getSuperclass()) {
            for (Method m : c.getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length != 1) continue;
                if (!params[0].isAssignableFrom(accountId.getClass())) continue;
                Class<?> ret = m.getReturnType();
                if (ret == void.class || ret.isPrimitive() || ret == String.class) continue;
                if (!ret.getName().startsWith("com.x.")) continue;
                String fieldName = firstStringFieldName(ret);
                if (fieldName == null) continue;
                try {
                    m.setAccessible(true);
                    Object result = m.invoke(service, accountId);
                    if (result == null) continue;
                    Field tf = ret.getDeclaredField(fieldName);
                    tf.setAccessible(true);
                    Object token = tf.get(result);
                    if (token instanceof String) return (String) token;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static String firstStringFieldName(Class<?> cls) {
        try {
            for (Field f : cls.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType() == String.class) return f.getName();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object findGuestTokenStore(Object callFactory) {
        Object direct = findGuestStoreIn(callFactory, 0);
        if (direct != null) return direct;
        try {
            for (Field f : callFactory.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                Class<?> ft = f.getType();
                if (!Iterable.class.isAssignableFrom(ft) && !ft.isArray()) continue;
                f.setAccessible(true);
                Object val = f.get(callFactory);
                if (!(val instanceof Iterable<?>)) continue;
                int seen = 0;
                for (Object item : (Iterable<?>) val) {
                    if (item == null || ++seen > 100) continue;
                    Object found = findGuestStoreIn(item, 1);
                    if (found != null) return found;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object findGuestStoreIn(Object obj, int depth) {
        if (obj == null || depth > 4) return null;
        Class<?> cls = obj.getClass();
        if ("com.x.http.g".equals(cls.getName())) return obj;
        if (cls.isPrimitive() || obj instanceof String || cls.isArray()) return null;
        String name = cls.getName();
        if (name.startsWith("java.") || name.startsWith("javax.")
                || name.startsWith("android.") || name.startsWith("kotlin.")
                || name.startsWith("okio.")) {
            return null;
        }
        try {
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                String cn = c.getName();
                if (cn.startsWith("java.") || cn.startsWith("kotlin.")) break;
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    if (f.getType().isPrimitive()) continue;
                    f.setAccessible(true);
                    Object val = f.get(obj);
                    if (val == null) continue;
                    if ("com.x.http.g".equals(val.getClass().getName())) return val;
                    if (val instanceof Iterable<?>) {
                        int seen = 0;
                        for (Object item : (Iterable<?>) val) {
                            if (item == null || ++seen > 100) continue;
                            Object found = findGuestStoreIn(item, depth + 1);
                            if (found != null) return found;
                        }
                    } else {
                        String vn = val.getClass().getName();
                        if (vn.startsWith("com.x.") || vn.startsWith("okhttp3.")) {
                            Object found = findGuestStoreIn(val, depth + 1);
                            if (found != null) return found;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Returns the host Retrofit Call.Factory for logged-out login requests. */
    public static synchronized Object resolveCallFactory() {
        Object cached = cachedCallFactory;
        if (cached != null) return cached;
        try {
            Object userComponent = StockUserGraph.resolveUserComponent(0L);
            if (userComponent == null) {
                Log.w(TAG, "login transport: uid 0 user component unavailable");
                return null;
            }
            Object factory = extractCallFactoryFromUserComponent(userComponent);
            if (factory == null) {
                factory = StockUserGraph.resolveCallFactoryFromComponent(userComponent);
            }
            if (factory == null) {
                Log.w(TAG, "login transport: uid 0 call factory not found");
                return null;
            }
            cachedLoginGraph = userComponent;
            cachedCallFactory = factory;
            Log.i(TAG, "login transport resolved " + factory.getClass().getName());
            return factory;
        } catch (Throwable t) {
            Log.w(TAG, "resolveCallFactory failed", t);
            return null;
        }
    }

    private static Object extractCallFactoryFromUserComponent(Object userComponent) {
        for (Field f : userComponent.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            String typeName = f.getType().getName();
            if (!typeName.startsWith("com.x.http.")) continue;
            try {
                f.setAccessible(true);
                Object provider = f.get(userComponent);
                if (provider == null) continue;
                Byte flag = readByteField(provider);
                if (flag == null || flag.byteValue() < 0 || flag.byteValue() > 11) continue;
                Object callFactory = resolveFromHttpProvider(provider);
                if (callFactory != null) return callFactory;
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Object resolveFromHttpProvider(Object provider) {
        if (provider == null) return null;
        try {
            for (Field f : provider.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object inner = f.get(provider);
                if (inner == null) continue;
                if ("dev.zacsweers.metro.internal.e".equals(inner.getClass().getName())) {
                    Object resolved = resolveMetroProvider(inner);
                    if (resolved != null && resolved.getClass().getName().startsWith("retrofit2.")) {
                        Object cf = findCallFactory(resolved, 0);
                        if (cf != null) return cf;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        Object service = invokeProvider(provider);
        return extractFromServiceProxy(service);
    }

    private static Byte readByteField(Object obj) {
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType() == byte.class) {
                try {
                    f.setAccessible(true);
                    return Byte.valueOf(f.getByte(obj));
                } catch (Throwable ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static Object invokeProvider(Object provider) {
        try {
            Method m = provider.getClass().getMethod("invoke");
            m.setAccessible(true);
            return m.invoke(provider);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object extractFromServiceProxy(Object service) {
        if (service == null) return null;
        try {
            if (!Proxy.isProxyClass(service.getClass())) return null;
            InvocationHandler handler = Proxy.getInvocationHandler(service);
            if (handler == null) return null;
            Object retrofit = null;
            for (Class<?> c = handler.getClass(); c != null && c != Object.class;
                 c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    if (f.getType().isPrimitive() || f.getType().isArray()) continue;
                    f.setAccessible(true);
                    Object value = f.get(handler);
                    if (value == null) continue;
                    String vn = value.getClass().getName();
                    if (vn.startsWith("retrofit2.")) {
                        retrofit = value;
                        break;
                    }
                    Object cf = findCallFactory(value, 1);
                    if (cf != null) return cf;
                }
                if (retrofit != null) break;
            }
            if (retrofit == null) return null;
            return findCallFactory(retrofit, 0);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object findCallFactory(Object obj, int depth) {
        if (obj == null || depth > 3) return null;
        try {
            Class<?> cf = Class.forName("okhttp3.Call$Factory", false,
                    obj.getClass().getClassLoader());
            if (cf.isInstance(obj)) return obj;
            if (obj instanceof Iterable<?>) {
                int seen = 0;
                for (Object item : (Iterable<?>) obj) {
                    if (item == null || ++seen > 64) continue;
                    Object found = findCallFactory(item, depth + 1);
                    if (found != null) return found;
                }
                return null;
            }
            for (Class<?> c = obj.getClass(); c != null && c != Object.class;
                 c = c.getSuperclass()) {
                String cn = c.getName();
                if (cn.startsWith("java.") || cn.startsWith("javax.") || cn.startsWith("android.")) {
                    break;
                }
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    Class<?> ft = f.getType();
                    if (ft.isPrimitive()) continue;
                    boolean directType;
                    try {
                        directType = cf.isAssignableFrom(ft);
                    } catch (Throwable t) {
                        directType = false;
                    }
                    if (!directType) {
                        String fn = ft.getName();
                        if (!fn.startsWith("okhttp3.") && !fn.startsWith("retrofit2.")
                                && !fn.startsWith("java.util.List")
                                && !fn.startsWith("java.util.Collection")) {
                            continue;
                        }
                    }
                    f.setAccessible(true);
                    Object value = f.get(obj);
                    if (value == null) continue;
                    if (cf.isInstance(value)) return value;
                    Object nested = findCallFactory(value, depth + 1);
                    if (nested != null) return nested;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static boolean implementsInterface(Class<?> cls, String interfaceName) {
        for (Class<?> c = cls; c != null; c = c.getSuperclass()) {
            for (Class<?> i : c.getInterfaces()) {
                if (i.getName().equals(interfaceName)) return true;
                if (implementsInterface(i, interfaceName)) return true;
            }
        }
        return false;
    }
}
