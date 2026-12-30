package app.ra1nify.f4t.extension.twitter.stock;

import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Deterministic per-user resolver over Stock X's UserComponentProvider (z3 Metro DI graph).
 * Extracts the user-scoped signed OkHttp Call.Factory and live GraphQL feature-switch map
 * strictly bound to the requested userId without relying on Stock UI presenters.
 */
public final class StockUserGraph {

    public static final class UserTransport {
        public final long userId;
        public final Object callFactory; // okhttp3.Call.Factory (signed OkHttpClient)
        public final Map<?, ?> featureMap; // operationName -> Function0<Map<String, Boolean>>
        public final int apolloHttpInterceptorCount;
        public final List<String> okHttpInterceptorNames;

        public UserTransport(long userId,
                             Object callFactory,
                             Map<?, ?> featureMap,
                             int apolloHttpInterceptorCount,
                             List<String> okHttpInterceptorNames) {
            this.userId = userId;
            this.callFactory = callFactory;
            this.featureMap = featureMap;
            this.apolloHttpInterceptorCount = apolloHttpInterceptorCount;
            this.okHttpInterceptorNames = okHttpInterceptorNames != null
                    ? okHttpInterceptorNames
                    : Collections.<String>emptyList();
        }

        /** Evaluates the live feature flags for the given GraphQL operationName. */
        public Map<String, Boolean> evaluateFeatures(String operationName) {
            if (featureMap == null || operationName == null) return Collections.emptyMap();
            Object fn = featureMap.get(operationName);
            if (fn == null) return Collections.emptyMap();
            try {
                Method invoke = fn.getClass().getMethod("invoke");
                invoke.setAccessible(true);
                Object res = invoke.invoke(fn);
                if (res instanceof Map<?, ?>) {
                    @SuppressWarnings("unchecked")
                    Map<String, Boolean> typed = (Map<String, Boolean>) res;
                    return typed;
                }
            } catch (Throwable t) {
                Log.w(TAG, "evaluateFeatures failed for " + operationName, t);
            }
            return Collections.emptyMap();
        }
    }

    private static final class CachedEntry<T> {
        final WeakReference<Object> componentRef;
        final T value;

        CachedEntry(Object component, T value) {
            this.componentRef = new WeakReference<>(component);
            this.value = value;
        }

        boolean matches(Object currentComponent) {
            return currentComponent != null && componentRef.get() == currentComponent;
        }
    }

    private static final String TAG = "F4TStockP0";
    private static volatile Object userComponentProvider;
    private static volatile Class<?> graphqlRepoClass;
    private static final Map<Long, CachedEntry<UserTransport>> TRANSPORT_CACHE = new ConcurrentHashMap<>();
    private static final Map<Long, CachedEntry<Object>> XCHAT_GRAPH_CACHE = new ConcurrentHashMap<>();

    private StockUserGraph() {
    }

    public static void setUserComponentProvider(Object provider) {
        if (provider == null) return;
        if (userComponentProvider != provider) {
            // A new provider instance means cached per-user transports/graphs may
            // belong to a replaced component tree; drop them instead of pinning.
            clearCache();
        }
        userComponentProvider = provider;
        Log.i(TAG, "StockUserGraph provider wired: " + provider.getClass().getName());
    }

    public static void setGraphqlRepoClassName(String className) {
        if (className == null) return;
        String trimmed = className.trim();
        if (trimmed.isEmpty()) return;
        try {
            graphqlRepoClass = Class.forName(trimmed, false, StockUserGraph.class.getClassLoader());
            Log.i(TAG, "GraphQL repo class registered " + trimmed);
        } catch (Throwable t) {
            Log.w(TAG, "Failed to resolve GraphQL repo class " + trimmed, t);
        }
    }

    /**
     * Resolves an OkHttp Call.Factory directly from a host UserComponent (including uid 0).
     * Used as a fallback by StockLoginAuth without needing any UI Activity.
     */
    static Object resolveCallFactoryFromComponent(Object userComponent) {
        if (userComponent == null) return null;
        try {
            Object apolloWrapper = resolveApolloWrapperFromComponent(userComponent);
            if (apolloWrapper == null) return null;
            UserTransport transport = extractTransportFromApolloWrapper(0L, apolloWrapper);
            return transport != null ? transport.callFactory : null;
        } catch (Throwable t) {
            Log.w(TAG, "resolveCallFactoryFromComponent failed", t);
            return null;
        }
    }

    public static boolean isReady() {
        return userComponentProvider != null;
    }

    public static void clearCache() {
        TRANSPORT_CACHE.clear();
        XCHAT_GRAPH_CACHE.clear();
    }

    /**
     * Deterministically resolves the per-user XChat (dmv2) ObjectGraph (e.g. com.x.dms.di.p)
     * directly from UserComponentProvider.d(new UserId(userId)) without passive constructor hooks.
     */
    public static Object resolveXChatGraph(long userId) {
        if (userId <= 0L) return null;
        Object provider = userComponentProvider;
        if (provider == null) return null;
        Object z3 = findOrCreateUserComponent(provider, userId);
        if (z3 == null) return null;

        CachedEntry<Object> cached = XCHAT_GRAPH_CACHE.get(userId);
        if (cached != null) {
            if (cached.matches(z3) && cached.value != null) return cached.value;
            XCHAT_GRAPH_CACHE.remove(userId);
        }

        Object best = null;
        int bestFields = 0;
        try {
            // Pass 1: already-initialized Metro providers or direct fields on z3.
            for (Field f : z3.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(z3);
                if (val == null) continue;
                Object candidate = isXChatGraphObject(val) ? val : readInitializedProvider(val);
                if (isXChatGraphObject(candidate)) {
                    int fc = candidate.getClass().getDeclaredFields().length;
                    if (fc > bestFields) {
                        best = candidate;
                        bestFields = fc;
                    }
                }
            }
            // Pass 2: lazily invoke only com.x.dm.di.* / com.x.dms.di.* Metro providers on z3.
            if (best == null) {
                for (Field f : z3.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    Object val = f.get(z3);
                    if (val == null || !wrapsDmDiFactory(val)) continue;
                    Object instantiated = invokeLazyOrFunction0(val);
                    if (isXChatGraphObject(instantiated)) {
                        int fc = instantiated.getClass().getDeclaredFields().length;
                        if (fc > bestFields) {
                            best = instantiated;
                            bestFields = fc;
                        }
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "resolveXChatGraph failed uid=" + userId, t);
        }

        if (best != null) {
            XCHAT_GRAPH_CACHE.put(userId, new CachedEntry<Object>(z3, best));
            Log.i(TAG, "Resolved XChatGraph uid=" + userId
                    + " cls=" + best.getClass().getName()
                    + " fields=" + bestFields);
        }
        return best;
    }

    /**
     * Resolves an already-initialized singleton of {@code className} from the active user's
     * component graph without triggering unrelated lazy factories.
     */
    public static Object resolveUserObjectByClass(long userId, String className) {
        if (userId <= 0L || className == null || className.isEmpty()) return null;
        Object provider = userComponentProvider;
        if (provider == null) return null;
        Object z3 = findOrCreateUserComponent(provider, userId);
        if (z3 == null) return null;
        try {
            ClassLoader cl = z3.getClass().getClassLoader();
            Class<?> target = Class.forName(className, false, cl);
            for (Method m : z3.getClass().getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                if (m.getParameterTypes().length != 0) continue;
                Class<?> ret = m.getReturnType();
                if (ret == void.class || ret == Object.class || ret.isPrimitive()) continue;
                boolean match = target.isAssignableFrom(ret);
                if (!match && ret.isInterface()) {
                    for (Class<?> itf : target.getInterfaces()) {
                        if (ret.isAssignableFrom(itf)) {
                            match = true;
                            break;
                        }
                    }
                }
                if (match) {
                    try {
                        m.setAccessible(true);
                        Object v = m.invoke(z3);
                        if (target.isInstance(v)) return v;
                    } catch (Throwable ignored) {
                    }
                }
            }
            for (Field f : z3.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                try {
                    f.setAccessible(true);
                    Object raw = f.get(z3);
                    if (raw == null) continue;
                    if (target.isInstance(raw)) return raw;
                    Object initialized = readInitializedProvider(raw);
                    if (target.isInstance(initialized)) return initialized;
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "resolveUserObjectByClass failed cls=" + className, t);
        }
        return null;
    }

    private static boolean isXChatGraphObject(Object obj) {
        if (obj == null) return false;
        String name = obj.getClass().getName();
        return name.startsWith("com.x.dms.di.")
                && obj.getClass().getDeclaredFields().length >= 25;
    }

    private static boolean wrapsDmDiFactory(Object metroProvider) {
        String clsName = metroProvider.getClass().getName();
        if (!clsName.contains("metro")) return false;
        try {
            for (Field f : metroProvider.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object inner = f.get(metroProvider);
                if (inner == null) continue;
                String innerName = inner.getClass().getName();
                if (innerName.startsWith("com.x.dm.di.") || innerName.startsWith("com.x.dms.di.")) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Deterministically resolves the signed HTTP transport bound to the exact userId.
     * Never falls back to another user's transport.
     */
    public static UserTransport resolveTransport(long userId) {
        if (userId <= 0L) return null;
        Object provider = userComponentProvider;
        if (provider == null) {
            Log.w(TAG, "resolveTransport: userComponentProvider is null");
            return null;
        }
        Object z3 = findOrCreateUserComponent(provider, userId);
        if (z3 == null) {
            Log.w(TAG, "resolveTransport: failed to resolve z3 for uid=" + userId);
            return null;
        }

        CachedEntry<UserTransport> cached = TRANSPORT_CACHE.get(userId);
        if (cached != null) {
            if (cached.matches(z3) && cached.value != null) return cached.value;
            TRANSPORT_CACHE.remove(userId);
        }

        UserTransport transport = null;
        Object graphqlRepo = resolveGraphqlRepoFromComponent(z3);
        if (graphqlRepo != null) {
            transport = extractTransportFromGraphqlRepo(userId, graphqlRepo);
        }
        if (transport == null) {
            // Pass 2: cold/freshly switched UserComponent may not have warmed up GraphqlRepo yet.
            // Locate the scoped Metro provider whose factory holds z3's eager com.apollo.j field
            // and invoke it to obtain the Apollo network transport wrapper directly.
            Object apolloWrapper = resolveApolloWrapperFromComponent(z3);
            if (apolloWrapper != null) {
                transport = extractTransportFromApolloWrapper(userId, apolloWrapper);
            }
        }
        if (transport == null) {
            Log.w(TAG, "resolveTransport: failed to resolve transport in z3 for uid=" + userId);
            return null;
        }
        TRANSPORT_CACHE.put(userId, new CachedEntry<UserTransport>(z3, transport));
        Log.i(TAG, "Resolved UserTransport uid=" + userId
                + " okHttp=" + transport.callFactory.getClass().getName()
                + " interceptors=" + transport.okHttpInterceptorNames.size()
                + " apolloHttpInterceptors=" + transport.apolloHttpInterceptorCount
                + " featureOps=" + (transport.featureMap != null ? transport.featureMap.size() : 0));
        return transport;
    }

    /**
     * Resolves (or creates) the host user component for a given user id. uid 0 is the
     * logged-out component used by the native login network stack.
     */
    public static Object resolveUserComponent(long uid) {
        Object provider = userComponentProvider;
        if (provider == null) return null;
        return findOrCreateUserComponent(provider, uid);
    }

    private static Object findOrCreateUserComponent(Object provider, long uid) {
        try {
            // 1. Check existing ConcurrentHashMap<UserId, UserComponent>.
            for (Field f : provider.getClass().getDeclaredFields()) {
                if (!ConcurrentHashMap.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Object mapObj = f.get(provider);
                if (!(mapObj instanceof Map<?, ?>)) continue;
                Map<?, ?> map = (Map<?, ?>) mapObj;
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    if (extractSingleLong(entry.getKey()) != uid) continue;
                    if (isUserComponentValue(entry.getValue())) return entry.getValue();
                }
            }
            // 2. Deterministically invoke provider.getOrCreate(new UserId(uid)).
            for (Method m : provider.getClass().getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                Class<?>[] params = m.getParameterTypes();
                if (params.length != 1) continue;
                if (!params[0].getName().startsWith("com.x.models.")) continue;
                if (countLongFields(params[0]) != 1) continue;
                if (m.getReturnType() == void.class) continue;
                Constructor<?> ctor = params[0].getDeclaredConstructor(long.class);
                ctor.setAccessible(true);
                Object userIdObj = ctor.newInstance(uid);
                m.setAccessible(true);
                Object comp = m.invoke(provider, userIdObj);
                if (comp != null) return comp;
            }
        } catch (Throwable t) {
            Log.w(TAG, "findOrCreateUserComponent failed uid=" + uid, t);
        }
        return null;
    }

    private static boolean isUserComponentValue(Object value) {
        if (value == null) return false;
        Class<?> cls = value.getClass();
        if (cls.getName().startsWith("kotlinx.") || cls.getName().startsWith("kotlin.")) return false;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Class<?> itf : c.getInterfaces()) {
                if ("com.x.android.di.k".equals(itf.getName())) return true;
            }
        }
        return cls.getName().startsWith("com.x.android.")
                && cls.getDeclaredFields().length > 20;
    }

    private static Object resolveGraphqlRepoFromComponent(Object z3) {
        Class<?> targetCls = graphqlRepoClass;
        try {
            // Pass 1: direct fields or initialized/uninitialized Metro providers on z3.
            for (Field f : z3.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(z3);
                if (val == null) continue;
                if (isGraphqlRepo(val, targetCls)) return val;
                Object provided = readInitializedProvider(val);
                if (provided != null && isGraphqlRepo(provided, targetCls)) return provided;
            }
            // Pass 2: zero-arg getters returning GraphqlRepo or its interface.
            for (Method m : z3.getClass().getDeclaredMethods()) {
                if (Modifier.isStatic(m.getModifiers())) continue;
                if (m.getParameterTypes().length != 0) continue;
                Class<?> ret = m.getReturnType();
                if (ret == void.class || ret == Object.class || ret.getName().startsWith("java.")) continue;
                if (targetCls != null && ret.isAssignableFrom(targetCls)) {
                    m.setAccessible(true);
                    Object res = m.invoke(z3);
                    if (res != null && isGraphqlRepo(res, targetCls)) return res;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "resolveGraphqlRepoFromComponent failed", t);
        }
        return null;
    }

    private static boolean isGraphqlRepo(Object obj, Class<?> targetCls) {
        if (obj == null) return false;
        if (targetCls != null && targetCls.isInstance(obj)) return true;
        String name = obj.getClass().getName();
        return name.startsWith("com.x.repositories.graphql.");
    }

    private static Object resolveApolloWrapperFromComponent(Object z3) {
        try {
            // Collect eager com.apollo.* fields directly owned by the UserComponent (e.g. d4.E).
            List<Object> eagerApolloFields = new ArrayList<>();
            for (Field f : z3.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(z3);
                if (val == null) continue;
                String name = val.getClass().getName();
                if (name.startsWith("com.apollo.")) {
                    eagerApolloFields.add(val);
                }
            }
            if (eagerApolloFields.isEmpty()) return null;

            for (Field f : z3.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(z3);
                if (val == null) continue;
                String clsName = val.getClass().getName();
                if (!clsName.contains("metro.internal.e")) continue;
                if (!wrapsAnyInstance(val, eagerApolloFields)) continue;
                Object instantiated = invokeLazyOrFunction0(val);
                if (instantiated != null
                        && findFieldByPackagePrefix(instantiated, "com.apollographql.apollo.network.") != null) {
                    return instantiated;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "resolveApolloWrapperFromComponent failed", t);
        }
        return null;
    }

    private static boolean wrapsAnyInstance(Object metroProvider, List<Object> targets) {
        try {
            for (Field f : metroProvider.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object factory = f.get(metroProvider);
                if (factory == null || factory.getClass() == Object.class) continue;
                String fn = factory.getClass().getName();
                if (fn.startsWith("java.")) continue;
                for (Field ff : factory.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(ff.getModifiers())) continue;
                    ff.setAccessible(true);
                    Object dep = ff.get(factory);
                    if (dep == null) continue;
                    for (int i = 0; i < targets.size(); i++) {
                        if (dep == targets.get(i)) return true;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static UserTransport extractTransportFromGraphqlRepo(long userId, Object graphqlRepo) {
        try {
            // Step 1: GraphqlRepo -> com.apollo.g (wrapper holding HttpNetworkTransport).
            Object apolloWrapper = findFieldByPackagePrefix(graphqlRepo, "com.apollo.");
            if (apolloWrapper == null) {
                Log.w(TAG, "No com.apollo.* field on " + graphqlRepo.getClass().getName());
                return null;
            }
            return extractTransportFromApolloWrapper(userId, apolloWrapper);
        } catch (Throwable t) {
            Log.w(TAG, "extractTransportFromGraphqlRepo failed", t);
            return null;
        }
    }

    private static UserTransport extractTransportFromApolloWrapper(long userId, Object apolloWrapper) {
        try {
            // Step 2: com.apollo.g -> HttpNetworkTransport (com.apollographql.apollo.network.*).
            Object httpTransport = findFieldByPackagePrefix(apolloWrapper, "com.apollographql.apollo.network.");
            if (httpTransport == null) {
                Log.w(TAG, "No Apollo network transport field on " + apolloWrapper.getClass().getName());
                return null;
            }
            // Step 3: From HttpNetworkTransport extract HttpEngine, RequestComposer, and HttpInterceptors.
            Object httpEngine = null;
            Object requestComposer = null;
            int apolloHttpInterceptorCount = 0;

            for (Field f : httpTransport.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(httpTransport);
                if (val == null) continue;
                Class<?> fType = f.getType();
                if (fType.getName().startsWith("com.apollographql.apollo.network.http.")) {
                    httpEngine = val;
                } else if (fType.getName().startsWith("com.apollographql.apollo.api.http.")) {
                    requestComposer = val;
                } else if (val instanceof List<?> && ArrayList.class.isInstance(val)) {
                    apolloHttpInterceptorCount = ((List<?>) val).size();
                }
            }

            if (httpEngine == null) {
                Log.w(TAG, "No HttpEngine on " + httpTransport.getClass().getName());
                return null;
            }
            Object callFactory = extractCallFactory(httpEngine);
            if (callFactory == null) {
                Log.w(TAG, "No okhttp3.Call.Factory on " + httpEngine.getClass().getName());
                return null;
            }
            Map<?, ?> featureMap = requestComposer != null ? extractFeatureMap(requestComposer) : null;
            List<String> okInterceptors = inspectOkHttpInterceptors(callFactory);
            return new UserTransport(userId, callFactory, featureMap, apolloHttpInterceptorCount, okInterceptors);
        } catch (Throwable t) {
            Log.w(TAG, "extractTransportFromApolloWrapper failed", t);
            return null;
        }
    }

    private static Object extractCallFactory(Object httpEngine) {
        try {
            Class<?> callFactoryCls = Class.forName("okhttp3.Call$Factory", false,
                    httpEngine.getClass().getClassLoader());
            for (Field f : httpEngine.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(httpEngine);
                if (val == null) continue;
                if (callFactoryCls.isInstance(val)) return val;
                Object lazyVal = invokeLazyOrFunction0(val);
                if (lazyVal != null && callFactoryCls.isInstance(lazyVal)) return lazyVal;
            }
        } catch (Throwable t) {
            Log.w(TAG, "extractCallFactory failed", t);
        }
        return null;
    }

    private static Map<?, ?> extractFeatureMap(Object requestComposer) {
        try {
            for (Field f : requestComposer.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(requestComposer);
                if (val == null) continue;
                if (val instanceof Map<?, ?>) {
                    Map<?, ?> m = (Map<?, ?>) val;
                    if (!m.isEmpty()) return m;
                }
                Object lazyVal = invokeLazyOrFunction0(val);
                if (lazyVal instanceof Map<?, ?>) {
                    return (Map<?, ?>) lazyVal;
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "extractFeatureMap failed", t);
        }
        return null;
    }

    private static List<String> inspectOkHttpInterceptors(Object callFactory) {
        List<String> names = new ArrayList<>();
        try {
            Method m = callFactory.getClass().getMethod("interceptors");
            Object listObj = m.invoke(callFactory);
            if (listObj instanceof List<?>) {
                for (Object item : (List<?>) listObj) {
                    if (item != null) names.add("app:" + item.getClass().getName());
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            Method m = callFactory.getClass().getMethod("networkInterceptors");
            Object listObj = m.invoke(callFactory);
            if (listObj instanceof List<?>) {
                for (Object item : (List<?>) listObj) {
                    if (item != null) names.add("net:" + item.getClass().getName());
                }
            }
        } catch (Throwable ignored) {
        }
        return names;
    }

    private static Object findFieldByPackagePrefix(Object target, String prefix) {
        try {
            for (Field f : target.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object val = f.get(target);
                if (val == null) continue;
                if (f.getType().getName().startsWith(prefix) || val.getClass().getName().startsWith(prefix)) {
                    return val;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object invokeLazyOrFunction0(Object obj) {
        if (obj == null) return null;
        String[] methods = new String[]{"getA", "getValue", "invoke"};
        for (String name : methods) {
            try {
                Method m = obj.getClass().getMethod(name);
                if (m.getParameterTypes().length == 0) {
                    m.setAccessible(true);
                    return m.invoke(obj);
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Object readInitializedProvider(Object provider) {
        String clsName = provider.getClass().getName();
        if (!clsName.contains("metro") && !clsName.contains("Lazy") && !clsName.startsWith("kotlin.")) {
            return null;
        }
        try {
            // Respect Metro's isInitialized() when present (e.g. dev.zacsweers.metro.internal.e).
            try {
                Method isInit = provider.getClass().getMethod("isInitialized");
                if (isInit.getReturnType() == boolean.class) {
                    isInit.setAccessible(true);
                    if (!Boolean.TRUE.equals(isInit.invoke(provider))) {
                        return null;
                    }
                }
            } catch (NoSuchMethodException ignored) {
            }
            // Read cached instance field without forcing unrelated heavy providers to initialize.
            for (Field f : provider.getClass().getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType() != Object.class) continue;
                f.setAccessible(true);
                Object val = f.get(provider);
                if (val == null) continue;
                // Metro's uninitialized sentinel (dev.zacsweers.metro.internal.c.a) is a plain Object.
                if (val.getClass() == Object.class) continue;
                String vn = val.getClass().getName();
                if (vn.contains("UNINITIALIZED") || vn.endsWith("$a")) continue;
                return val;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static long extractSingleLong(Object obj) {
        if (obj == null) return 0L;
        for (Field f : obj.getClass().getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            if (f.getType() == long.class) {
                try {
                    f.setAccessible(true);
                    return f.getLong(obj);
                } catch (Throwable ignored) {
                }
            }
        }
        return 0L;
    }

    private static int countLongFields(Class<?> cls) {
        int count = 0;
        for (Field f : cls.getDeclaredFields()) {
            if (!Modifier.isStatic(f.getModifiers()) && f.getType() == long.class) count++;
        }
        return count;
    }
}
