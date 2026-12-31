package app.template.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowInsets;

import org.json.JSONArray;

import java.io.File;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@SuppressWarnings("unused")
public final class QuickIptvSearchChecker {

    private static final String TAG = "QuickIptvMorphe";
    private static final int CONNECT_TIMEOUT_MS = 4500;
    private static final int READ_TIMEOUT_MS = 5000;
    private static final int RETRY_CONNECT_TIMEOUT_MS = 7000;
    private static final int RETRY_READ_TIMEOUT_MS = 7000;
    private static final int MAX_REDIRECTS = 6;
    private static final long RETRY_DELAY_MS = 350L;
    private static final String USER_AGENT = "QuickIPTVPlayer/1.0";

    private static final AtomicLong GENERATION = new AtomicLong(0L);
    private static final Object STATE_LOCK = new Object();
    private static volatile String activeModeKey = "";
    private static final Set<String> queuedForGeneration = Collections.synchronizedSet(new HashSet<String>());

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile boolean imeObserverInitialized = false;
    private static volatile boolean imeCurrentlyVisible = false;
    private static WeakReference<Activity> currentActivityRef = new WeakReference<>(null);
    private static WeakReference<View> observedDecorViewRef = new WeakReference<>(null);
    private static ViewTreeObserver.OnGlobalLayoutListener activeLayoutListener = null;
    private static PendingSearch pendingSearch = null;

    private static final class PendingSearch {
        final Object x30Obj;
        final List<String> urls;
        final long gen;

        PendingSearch(Object x30Obj, List<String> urls, long gen) {
            this.x30Obj = x30Obj;
            this.urls = urls;
            this.gen = gen;
        }
    }

    private static final class BatchStats {
        final long startMs = SystemClock.elapsedRealtime();
        final AtomicInteger remaining;
        final AtomicInteger readyCount = new AtomicInteger(0);
        final AtomicInteger failedCount = new AtomicInteger(0);

        BatchStats(int total) {
            this.remaining = new AtomicInteger(total);
        }
    }

    // Single sequential worker prevents tripping IPTV 1-2 connection account
    // limits.
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor(
            new ThreadFactory() {
                @Override
                public Thread newThread(Runnable r) {
                    Thread t = new Thread(r, "QuickIptvHealth-Worker");
                    t.setDaemon(true);
                    return t;
                }
            });

    private static final String PREFS_NAME = "quickiptv_morphe_prefs";
    private static final String KEY_RECENT_SEARCHES = "recent_searches";
    private static final int MAX_RECENT_SEARCHES = 4;
    private static final int RECENT_GROUP_KEY = 0x71a2b300;
    private static final Object RECENT_LOCK = new Object();
    private static List<String> recentSearchesCache = null;
    private static volatile String programmaticSearchQuery = null;
    private static volatile String immediateSearchQuery = null;
    private static volatile boolean activeViaRecentChip = false;
    private static volatile String lastRecentChipQuery = null;
    private static String pendingManualQueryToRecord = null;
    private static WeakReference<Context> appContextRef = new WeakReference<>(null);
    private static WeakReference<Object> viewModelRef = new WeakReference<>(null);
    private static WeakReference<Object> searchTextStateRef = new WeakReference<>(null);
    private static WeakReference<Object> lastD63Ref = new WeakReference<>(null);
    private static volatile List<?> lastFilteredChannels = null;

    private static volatile boolean composeReflectionInit = false;
    private static volatile Method pd0StartGroupMethod = null;
    private static volatile Method pd0EndGroupMethod = null;
    private static volatile Method lt4RenderItemMethod = null;
    private static volatile Class<?> de1InterfaceClass = null;
    private static volatile Object unitInstance = null;
    private static volatile Object cachedHistoryIcon = null;

    private static volatile boolean bgScanLogged = false;
    private static volatile boolean playStoreBypassLogged = false;
    private static volatile boolean clearCacheOnNewPass = false;

    private QuickIptvSearchChecker() {
    }

    public static void logBackgroundScanBlocked() {
        clearCacheOnNewPass = true;
        if (!bgScanLogged) {
            bgScanLogged = true;
            Log.i(TAG, "Blocked full-playlist background scan (x30.f)");
        }
    }

    public static void logPlayStoreBypass() {
        if (!playStoreBypassLogged) {
            playStoreBypassLogged = true;
            Log.i(TAG, "Bypassed PairIP Play Store check (LicenseClient.checkLicense)");
        }
    }

    public static HashMap<Object, Object> clearPersistentStore(Object rj1Obj) {
        clearCacheOnNewPass = true;
        deleteStoreFiles(rj1Obj);
        Log.i(TAG, "Cleared persisted health store on startup (rj1.d)");
        return new HashMap<>();
    }

    public static void onSearchFiltered(Object d63Obj, String rawQuery, List<?> filteredChannels) {
        onSearchOrFavoritesFiltered(d63Obj, rawQuery, false, filteredChannels);
    }

    public static void registerSearchState(Object f63Obj, Object em2Obj) {
        if (f63Obj != null) {
            viewModelRef = new WeakReference<>(f63Obj);
        }
        if (em2Obj != null) {
            searchTextStateRef = new WeakReference<>(em2Obj);
        }
    }

    public static String filterSearchSubtitle(String defaultSubtitle) {
        return activeViaRecentChip ? null : defaultSubtitle;
    }

    public static boolean shouldHighlightSearchButton(boolean defaultSelected) {
        return defaultSelected && !activeViaRecentChip;
    }

    public static Object wrapSearchButtonOnClick(final Object origOnClick) {
        if (origOnClick == null) {
            return null;
        }
        try {
            Class<?> de1Class = de1InterfaceClass;
            if (de1Class == null) {
                de1Class = Class.forName("de1", false, origOnClick.getClass().getClassLoader());
                de1InterfaceClass = de1Class;
            }
            final Method invokeMethod = origOnClick.getClass().getMethod("invoke");
            return Proxy.newProxyInstance(
                    de1Class.getClassLoader(),
                    new Class<?>[] { de1Class },
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            if ("invoke".equals(method.getName())) {
                                if (activeViaRecentChip) {
                                    activeViaRecentChip = false;
                                    clearSearchQueryState();
                                }
                                return invokeMethod.invoke(origOnClick);
                            }
                            return null;
                        }
                    });
        } catch (Throwable t) {
            Log.w(TAG, "wrapSearchButtonOnClick failed: " + t.getMessage());
            return origOnClick;
        }
    }

    private static void clearSearchQueryState() {
        programmaticSearchQuery = null;
        immediateSearchQuery = null;
        activeViaRecentChip = false;
        lastRecentChipQuery = null;
        synchronized (STATE_LOCK) {
            pendingManualQueryToRecord = null;
        }
        Object em2Obj = searchTextStateRef.get();
        if (em2Obj != null) {
            try {
                Method setValue = em2Obj.getClass().getMethod("setValue", Object.class);
                setValue.invoke(em2Obj, "");
            } catch (Throwable t) {
                Log.w(TAG, "Failed clearing search text state (em2): " + t.getMessage());
            }
        }
        Object f63Obj = viewModelRef.get();
        if (f63Obj != null) {
            try {
                Field pField = f63Obj.getClass().getField("p");
                Object w14Obj = pField.get(f63Obj);
                if (w14Obj != null) {
                    Method kMethod = w14Obj.getClass().getMethod("k", Object.class, Object.class);
                    kMethod.invoke(w14Obj, null, "");
                }
            } catch (Throwable t) {
                Log.w(TAG, "Failed clearing search flow (f63.p): " + t.getMessage());
            }
        }
    }

    public static void renderRecentSearches(Object pd0Obj, String currentQuery, Object searchIconObj) {
        renderRecentSearchesInternal(pd0Obj, currentQuery, searchIconObj, null);
    }

    public static void renderRecentSearchesInDialog(Object pd0Obj, String currentQuery, Object onDismissObj) {
        renderRecentSearchesInternal(pd0Obj, currentQuery, null, onDismissObj);
    }

    private static void renderRecentSearchesInternal(
            Object pd0Obj,
            String currentQuery,
            Object searchIconObj,
            final Object onDismissObj) {
        if (pd0Obj == null) {
            return;
        }
        if (!ensureComposeReflection(pd0Obj)) {
            return;
        }
        List<String> recent = getRecentSearches();
        if (recent.isEmpty()) {
            return;
        }
        ClassLoader cl = pd0Obj.getClass().getClassLoader();
        Object itemIcon = getOrCreateHistoryIcon(cl, searchIconObj);
        if (itemIcon == null) {
            return;
        }
        try {
            pd0StartGroupMethod.invoke(pd0Obj, RECENT_GROUP_KEY + (onDismissObj != null ? 100 : 0));
            String trimmedCurrent = currentQuery == null ? "" : currentQuery.trim();
            for (int i = 0; i < recent.size(); i++) {
                final String query = recent.get(i);
                boolean selected = onDismissObj == null
                        && activeViaRecentChip
                        && !trimmedCurrent.isEmpty()
                        && trimmedCurrent.equalsIgnoreCase(query);
                Object onClickProxy = Proxy.newProxyInstance(
                        de1InterfaceClass.getClassLoader(),
                        new Class<?>[] { de1InterfaceClass },
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) {
                                if ("invoke".equals(method.getName())) {
                                    applyRecentSearch(query);
                                    if (onDismissObj != null) {
                                        try {
                                            onDismissObj.getClass().getMethod("invoke").invoke(onDismissObj);
                                        } catch (Throwable ignored) {
                                        }
                                    }
                                    return unitInstance;
                                }
                                return null;
                            }
                        });
                pd0StartGroupMethod.invoke(pd0Obj, RECENT_GROUP_KEY + (onDismissObj != null ? 101 : 1) + i);
                lt4RenderItemMethod.invoke(
                        null,
                        itemIcon,
                        query,
                        null,
                        null,
                        selected,
                        onClickProxy,
                        pd0Obj,
                        0,
                        0x0c);
                pd0EndGroupMethod.invoke(pd0Obj, false);
            }
            pd0EndGroupMethod.invoke(pd0Obj, false);
        } catch (Throwable t) {
            Log.w(TAG, "renderRecentSearches failed: " + t.getMessage());
        }
    }

    private static Object getOrCreateHistoryIcon(ClassLoader cl, Object fallbackIcon) {
        if (cachedHistoryIcon != null) {
            return cachedHistoryIcon;
        }
        try {
            Class<?> qp1Class = Class.forName("qp1", false, cl);
            Class<?> jz3Class = Class.forName("jz3", false, cl);
            Class<?> md1Class = Class.forName("md1", false, cl);
            Class<?> a90Class = Class.forName("a90", false, cl);

            Object builder = qp1Class.getConstructor(String.class, boolean.class)
                    .newInstance("Filled.History", false);
            long blackColor = a90Class.getField("b").getLong(null);
            Object brush = jz3Class.getConstructor(long.class).newInstance(blackColor);

            Object path = md1Class.getConstructor(byte.class).newInstance((byte) 2);
            Method moveTo = md1Class.getMethod("s", float.class, float.class);
            Method lineTo = md1Class.getMethod("q", float.class, float.class);
            Method curveTo = md1Class.getMethod(
                    "k", float.class, float.class, float.class, float.class, float.class, float.class);
            Method close = md1Class.getMethod("j");

            // Outer clock ring (center 12,12; r=9, CW)
            float k = 0.55228475f;
            float rOut = 9.0f;
            float cOut = rOut * k;
            moveTo.invoke(path, 12f, 12f - rOut);
            curveTo.invoke(path, 12f + cOut, 12f - rOut, 12f + rOut, 12f - cOut, 12f + rOut, 12f);
            curveTo.invoke(path, 12f + rOut, 12f + cOut, 12f + cOut, 12f + rOut, 12f, 12f + rOut);
            curveTo.invoke(path, 12f - cOut, 12f + rOut, 12f - rOut, 12f + cOut, 12f - rOut, 12f);
            curveTo.invoke(path, 12f - rOut, 12f - cOut, 12f - cOut, 12f - rOut, 12f, 12f - rOut);
            close.invoke(path);

            // Inner cutout (center 12,12; r=7, CCW)
            float rIn = 7.0f;
            float cIn = rIn * k;
            moveTo.invoke(path, 12f, 12f - rIn);
            curveTo.invoke(path, 12f - cIn, 12f - rIn, 12f - rIn, 12f - cIn, 12f - rIn, 12f);
            curveTo.invoke(path, 12f - rIn, 12f + cIn, 12f - cIn, 12f + rIn, 12f, 12f + rIn);
            curveTo.invoke(path, 12f + cIn, 12f + rIn, 12f + rIn, 12f + cIn, 12f + rIn, 12f);
            curveTo.invoke(path, 12f + rIn, 12f - cIn, 12f + cIn, 12f - rIn, 12f, 12f - rIn);
            close.invoke(path);

            // Clock hands (12:00 -> center -> ~4:00)
            moveTo.invoke(path, 11.1f, 7.0f);
            lineTo.invoke(path, 12.9f, 7.0f);
            lineTo.invoke(path, 12.9f, 11.6f);
            lineTo.invoke(path, 16.4f, 13.7f);
            lineTo.invoke(path, 15.5f, 15.2f);
            lineTo.invoke(path, 11.1f, 12.6f);
            close.invoke(path);

            Object nodes = md1Class.getField("a").get(path);
            Method addPath = qp1Class.getMethod("a", qp1Class, ArrayList.class, int.class, jz3Class);
            addPath.invoke(null, builder, nodes, 0, brush);
            Object built = qp1Class.getMethod("b").invoke(builder);
            if (built != null) {
                cachedHistoryIcon = built;
                return built;
            }
        } catch (Throwable t) {
            Log.w(TAG, "getOrCreateHistoryIcon failed: " + t.getMessage());
        }
        return fallbackIcon;
    }

    private static boolean ensureComposeReflection(Object pd0Obj) {
        if (composeReflectionInit) {
            return lt4RenderItemMethod != null && pd0StartGroupMethod != null
                    && pd0EndGroupMethod != null && de1InterfaceClass != null;
        }
        synchronized (QuickIptvSearchChecker.class) {
            if (composeReflectionInit) {
                return lt4RenderItemMethod != null && pd0StartGroupMethod != null
                        && pd0EndGroupMethod != null && de1InterfaceClass != null;
            }
            composeReflectionInit = true;
            try {
                Class<?> pd0Class = pd0Obj.getClass();
                ClassLoader cl = pd0Class.getClassLoader();
                pd0StartGroupMethod = pd0Class.getMethod("V", int.class);
                pd0EndGroupMethod = pd0Class.getMethod("p", boolean.class);
                Class<?> lt4Class = Class.forName("lt4", false, cl);
                Class<?> rp1Class = Class.forName("rp1", false, cl);
                de1InterfaceClass = Class.forName("de1", false, cl);
                Class<?> ih4Class = Class.forName("ih4", false, cl);
                unitInstance = ih4Class.getField("a").get(null);
                lt4RenderItemMethod = lt4Class.getMethod(
                        "g",
                        rp1Class,
                        String.class,
                        String.class,
                        Integer.class,
                        boolean.class,
                        de1InterfaceClass,
                        pd0Class,
                        int.class,
                        int.class);
                return true;
            } catch (Throwable t) {
                Log.w(TAG, "ensureComposeReflection failed: " + t.getMessage());
                return false;
            }
        }
    }

    private static void applyRecentSearch(final String query) {
        if (query == null || query.trim().isEmpty()) {
            return;
        }
        final String cleanQuery = query.trim();
        promoteRecentSearch(cleanQuery);
        Log.i(TAG, "Recent search clicked: \"" + cleanQuery + "\"");

        programmaticSearchQuery = cleanQuery;
        immediateSearchQuery = cleanQuery;
        lastRecentChipQuery = cleanQuery;
        activeViaRecentChip = true;

        Object em2Obj = searchTextStateRef.get();
        if (em2Obj != null) {
            try {
                Method setValue = em2Obj.getClass().getMethod("setValue", Object.class);
                setValue.invoke(em2Obj, cleanQuery);
            } catch (Throwable t) {
                Log.w(TAG, "Failed updating search text state (em2): " + t.getMessage());
            }
        }

        boolean triggeredFlow = false;
        boolean sameAsCurrent = false;
        Object f63Obj = viewModelRef.get();
        if (f63Obj != null) {
            try {
                Field pField = f63Obj.getClass().getField("p");
                Object w14Obj = pField.get(f63Obj);
                if (w14Obj != null) {
                    Method getValue = w14Obj.getClass().getMethod("getValue");
                    Object curVal = getValue.invoke(w14Obj);
                    if (curVal instanceof String && cleanQuery.equals(((String) curVal).trim())) {
                        sameAsCurrent = true;
                    }
                    Method kMethod = w14Obj.getClass().getMethod("k", Object.class, Object.class);
                    kMethod.invoke(w14Obj, null, cleanQuery);
                    triggeredFlow = true;
                }
            } catch (Throwable t) {
                Log.w(TAG, "Failed updating search flow (f63.p): " + t.getMessage());
            }
        }

        if (!triggeredFlow || sameAsCurrent) {
            Object d63Obj = lastD63Ref.get();
            List<?> channels = lastFilteredChannels;
            if (d63Obj != null) {
                synchronized (STATE_LOCK) {
                    activeModeKey = "";
                }
                onSearchOrFavoritesFiltered(d63Obj, cleanQuery, false, channels);
            }
        }
    }

    private static Context resolveAppContext() {
        Context cached = appContextRef.get();
        if (cached != null) {
            return cached;
        }
        Activity act = currentActivityRef.get();
        if (act != null) {
            Context app = act.getApplicationContext();
            if (app != null) {
                appContextRef = new WeakReference<>(app);
                return app;
            }
        }
        try {
            Class<?> atClass = Class.forName("android.app.ActivityThread");
            Object appObj = atClass.getMethod("currentApplication").invoke(null);
            if (appObj instanceof Context) {
                Context app = ((Context) appObj).getApplicationContext();
                if (app != null) {
                    appContextRef = new WeakReference<>(app);
                    return app;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static List<String> getRecentSearches() {
        synchronized (RECENT_LOCK) {
            if (recentSearchesCache == null) {
                recentSearchesCache = loadRecentSearchesFromPrefs();
            }
            return new ArrayList<>(recentSearchesCache);
        }
    }

    private static void recordRecentSearch(String query) {
        upsertRecentSearch(query);
    }

    private static void promoteRecentSearch(String query) {
        upsertRecentSearch(query);
    }

    private static void upsertRecentSearch(String rawQuery) {
        if (rawQuery == null) {
            return;
        }
        String query = rawQuery.trim();
        if (query.isEmpty()) {
            return;
        }
        synchronized (RECENT_LOCK) {
            if (recentSearchesCache == null) {
                recentSearchesCache = loadRecentSearchesFromPrefs();
            }
            List<String> updated = new ArrayList<>(MAX_RECENT_SEARCHES);
            updated.add(query);
            for (String existing : recentSearchesCache) {
                if (existing != null && !existing.equalsIgnoreCase(query)) {
                    updated.add(existing);
                    if (updated.size() >= MAX_RECENT_SEARCHES) {
                        break;
                    }
                }
            }
            recentSearchesCache = updated;
            saveRecentSearchesToPrefs(updated);
        }
    }

    private static List<String> loadRecentSearchesFromPrefs() {
        List<String> result = new ArrayList<>();
        Context ctx = resolveAppContext();
        if (ctx == null) {
            return result;
        }
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            String raw = prefs.getString(KEY_RECENT_SEARCHES, null);
            if (raw == null || raw.isEmpty()) {
                return result;
            }
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && result.size() < MAX_RECENT_SEARCHES; i++) {
                String item = arr.optString(i, "").trim();
                if (!item.isEmpty()) {
                    boolean dup = false;
                    for (String existing : result) {
                        if (existing.equalsIgnoreCase(item)) {
                            dup = true;
                            break;
                        }
                    }
                    if (!dup) {
                        result.add(item);
                    }
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "loadRecentSearchesFromPrefs failed: " + t.getMessage());
        }
        return result;
    }

    private static void saveRecentSearchesToPrefs(List<String> items) {
        Context ctx = resolveAppContext();
        if (ctx == null) {
            return;
        }
        try {
            JSONArray arr = new JSONArray();
            for (String item : items) {
                arr.put(item);
            }
            SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_RECENT_SEARCHES, arr.toString()).apply();
        } catch (Throwable t) {
            Log.w(TAG, "saveRecentSearchesToPrefs failed: " + t.getMessage());
        }
    }

    public static void onSearchOrFavoritesFiltered(
            Object d63Obj,
            String rawQuery,
            boolean favoritesOnly,
            List<?> filteredChannels) {
        ensureImeObserver();

        String query = rawQuery == null ? "" : rawQuery.trim();
        Object x30Obj = resolveHealthManager(d63Obj);
        if (x30Obj == null) {
            Log.w(TAG, "Could not resolve x30 from d63");
            return;
        }
        if (d63Obj != null) {
            lastD63Ref = new WeakReference<>(d63Obj);
        }
        if (!favoritesOnly && !query.isEmpty()) {
            lastFilteredChannels = filteredChannels;
            String prog = programmaticSearchQuery;
            String chipQuery = lastRecentChipQuery;
            if (prog != null && prog.equalsIgnoreCase(query)) {
                programmaticSearchQuery = null;
                synchronized (STATE_LOCK) {
                    pendingManualQueryToRecord = null;
                }
            } else if (activeViaRecentChip && chipQuery != null && chipQuery.equalsIgnoreCase(query)) {
                // Keep activeViaRecentChip when Ld63 re-emits for the same recent-search chip.
            } else {
                activeViaRecentChip = false;
                lastRecentChipQuery = null;
                synchronized (STATE_LOCK) {
                    pendingManualQueryToRecord = query;
                }
            }
        }

        boolean active = favoritesOnly || !query.isEmpty();
        if (!active) {
            activeViaRecentChip = false;
            lastRecentChipQuery = null;
            synchronized (STATE_LOCK) {
                pendingSearch = null;
                pendingManualQueryToRecord = null;
                if (!activeModeKey.isEmpty()) {
                    long gen = GENERATION.incrementAndGet();
                    activeModeKey = "";
                    queuedForGeneration.clear();
                    Log.i(TAG, "Search/Favorites exited -> gen=" + gen + ", cancelling active checks");
                    if (clearCacheOnNewPass) {
                        clearAllHealthState(x30Obj, true);
                    } else {
                        clearCheckingSet(x30Obj);
                        triggerUiRefresh(x30Obj);
                    }
                }
            }
            return;
        }

        final String modeLabel = favoritesOnly ? "FAVORITES" : "SEARCH";
        String modeKey = (favoritesOnly ? "FAV:" : "SEARCH:") + query;
        final long gen;
        final List<String> urlsToCheck = new ArrayList<>();
        boolean isNewContext = false;

        synchronized (STATE_LOCK) {
            if (!modeKey.equals(activeModeKey)) {
                isNewContext = true;
                pendingSearch = null;
                gen = GENERATION.incrementAndGet();
                activeModeKey = modeKey;
                queuedForGeneration.clear();
                Log.i(TAG, "New " + modeLabel + " view query=\"" + query + "\" gen=" + gen
                        + " matchingRows=" + (filteredChannels == null ? 0 : filteredChannels.size()));
                if (clearCacheOnNewPass) {
                    clearAllHealthState(x30Obj, false);
                } else {
                    clearCheckingSet(x30Obj);
                }
            } else {
                gen = GENERATION.get();
            }

            if (filteredChannels != null && !filteredChannels.isEmpty()) {
                Set<String> uniqueUrls = new LinkedHashSet<>();
                for (Object item : filteredChannels) {
                    String url = extractStreamUrl(item);
                    if (url != null && !url.isEmpty()) {
                        uniqueUrls.add(url);
                    }
                }
                for (String url : uniqueUrls) {
                    if (!queuedForGeneration.contains(url)) {
                        urlsToCheck.add(url);
                    }
                }
            }

            if (urlsToCheck.isEmpty()) {
                if (isNewContext) {
                    triggerUiRefresh(x30Obj);
                }
                return;
            }

            boolean runImmediate = favoritesOnly;
            if (!favoritesOnly) {
                String imm = immediateSearchQuery;
                if (imm != null && imm.equalsIgnoreCase(query)) {
                    immediateSearchQuery = null;
                    runImmediate = true;
                }
            }

            if (runImmediate) {
                queuedForGeneration.addAll(urlsToCheck);
                markChecking(x30Obj, urlsToCheck);
            } else {
                boolean imeVisible = refreshImeVisibilityNow();
                if (imeVisible) {
                    pendingSearch = new PendingSearch(x30Obj, new ArrayList<>(urlsToCheck), gen);
                    if (isNewContext) {
                        triggerUiRefresh(x30Obj);
                    }
                    Log.i(TAG, "Keyboard open -> holding SEARCH checks ("
                            + urlsToCheck.size() + " channels, gen=" + gen + ") until keyboard closes");
                    return;
                }
                queuedForGeneration.addAll(urlsToCheck);
                markChecking(x30Obj, urlsToCheck);
            }
        }

        dispatchChecks(x30Obj, urlsToCheck, gen, modeLabel);
    }

    private static void ensureImeObserver() {
        if (imeObserverInitialized) {
            return;
        }
        synchronized (QuickIptvSearchChecker.class) {
            if (imeObserverInitialized) {
                return;
            }
            imeObserverInitialized = true;
            MAIN_HANDLER.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Class<?> atClass = Class.forName("android.app.ActivityThread");
                        Object appObj = atClass.getMethod("currentApplication").invoke(null);
                        if (appObj instanceof Application) {
                            Application app = (Application) appObj;
                            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                                @Override
                                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                                }

                                @Override
                                public void onActivityStarted(Activity activity) {
                                }

                                @Override
                                public void onActivityResumed(Activity activity) {
                                    attachDecorListener(activity);
                                }

                                @Override
                                public void onActivityPaused(Activity activity) {
                                }

                                @Override
                                public void onActivityStopped(Activity activity) {
                                }

                                @Override
                                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                                }

                                @Override
                                public void onActivityDestroyed(Activity activity) {
                                }
                            });
                        }
                        Activity resumed = findResumedActivity(atClass);
                        if (resumed != null) {
                            attachDecorListener(resumed);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "ensureImeObserver failed: " + t.getMessage());
                    }
                }
            });
        }
    }

    private static Activity findResumedActivity(Class<?> atClass) {
        try {
            Object thread = atClass.getMethod("currentActivityThread").invoke(null);
            if (thread == null) {
                return null;
            }
            Field mActivitiesField = atClass.getDeclaredField("mActivities");
            mActivitiesField.setAccessible(true);
            Object mapObj = mActivitiesField.get(thread);
            if (!(mapObj instanceof Map)) {
                return null;
            }
            for (Object record : ((Map<?, ?>) mapObj).values()) {
                if (record == null) {
                    continue;
                }
                Class<?> recClass = record.getClass();
                Field pausedField = recClass.getDeclaredField("paused");
                pausedField.setAccessible(true);
                if (!pausedField.getBoolean(record)) {
                    Field activityField = recClass.getDeclaredField("activity");
                    activityField.setAccessible(true);
                    Object act = activityField.get(record);
                    if (act instanceof Activity) {
                        return (Activity) act;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void attachDecorListener(Activity activity) {
        if (activity == null) {
            return;
        }
        currentActivityRef = new WeakReference<>(activity);
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        final View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        View prevDecor = observedDecorViewRef.get();
        if (prevDecor == decor && activeLayoutListener != null) {
            return;
        }
        if (prevDecor != null && activeLayoutListener != null) {
            try {
                prevDecor.getViewTreeObserver().removeOnGlobalLayoutListener(activeLayoutListener);
            } catch (Throwable ignored) {
            }
        }
        observedDecorViewRef = new WeakReference<>(decor);
        activeLayoutListener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                onImeLayoutUpdate(isImeVisible(decor));
            }
        };
        decor.getViewTreeObserver().addOnGlobalLayoutListener(activeLayoutListener);
        imeCurrentlyVisible = isImeVisible(decor);
        Log.d(TAG, "Attached IME observer to " + activity.getClass().getSimpleName()
                + " (imeVisible=" + imeCurrentlyVisible + ")");
    }

    private static boolean refreshImeVisibilityNow() {
        View decor = observedDecorViewRef.get();
        if (decor == null) {
            Activity act = currentActivityRef.get();
            if (act != null && act.getWindow() != null) {
                decor = act.getWindow().getDecorView();
            }
        }
        if (decor != null) {
            imeCurrentlyVisible = isImeVisible(decor);
        }
        return imeCurrentlyVisible;
    }

    private static boolean isImeVisible(View decor) {
        if (decor == null) {
            return false;
        }
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                WindowInsets insets = decor.getRootWindowInsets();
                if (insets != null) {
                    return insets.isVisible(WindowInsets.Type.ime());
                }
            }
            Rect r = new Rect();
            decor.getWindowVisibleDisplayFrame(r);
            int rootHeight = decor.getRootView().getHeight();
            if (rootHeight <= 0) {
                return false;
            }
            int keypadHeight = rootHeight - r.bottom;
            return keypadHeight > (rootHeight * 0.15f);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void onImeLayoutUpdate(boolean nowVisible) {
        boolean wasVisible = imeCurrentlyVisible;
        imeCurrentlyVisible = nowVisible;
        if (wasVisible && !nowVisible) {
            PendingSearch toLaunch = null;
            String queryToRecord = null;
            synchronized (STATE_LOCK) {
                if (pendingManualQueryToRecord != null && !pendingManualQueryToRecord.isEmpty()) {
                    queryToRecord = pendingManualQueryToRecord;
                    pendingManualQueryToRecord = null;
                }
                if (pendingSearch != null) {
                    if (GENERATION.get() == pendingSearch.gen && !pendingSearch.urls.isEmpty()) {
                        toLaunch = pendingSearch;
                        queuedForGeneration.addAll(toLaunch.urls);
                        markChecking(toLaunch.x30Obj, toLaunch.urls);
                    }
                    pendingSearch = null;
                }
            }
            if (queryToRecord != null) {
                recordRecentSearch(queryToRecord);
                Log.i(TAG, "Keyboard closed -> saved recent search \"" + queryToRecord + "\"");
            }
            if (toLaunch != null) {
                Log.i(TAG, "Keyboard closed -> triggering SEARCH checks ("
                        + toLaunch.urls.size() + " channels, gen=" + toLaunch.gen + ")");
                dispatchChecks(toLaunch.x30Obj, toLaunch.urls, toLaunch.gen, "SEARCH");
            }
        }
    }

    private static void dispatchChecks(
            final Object x30Obj,
            final List<String> urlsToCheck,
            final long gen,
            final String modeLabel) {
        triggerUiRefresh(x30Obj);
        final BatchStats stats = new BatchStats(urlsToCheck.size());
        Log.i(TAG, "Queued " + urlsToCheck.size() + " sequential " + modeLabel
                + " checks (gen=" + gen + ")");

        for (final String url : urlsToCheck) {
            POOL.execute(new Runnable() {
                @Override
                public void run() {
                    checkSingleStream(x30Obj, url, gen, stats);
                }
            });
        }
    }

    private static void checkSingleStream(Object x30Obj, String url, long gen, BatchStats stats) {
        if (GENERATION.get() != gen) {
            Log.d(TAG, "Skipped queued check (stale gen=" + gen + ", current=" + GENERATION.get() + "): " + url);
            return;
        }

        long startMs = SystemClock.elapsedRealtime();
        ProbeResult result = probeStream(url, gen, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);

        if (!result.ready && result.retryable && GENERATION.get() == gen) {
            Log.i(TAG, "Retrying once after " + RETRY_DELAY_MS + "ms [gen=" + gen + "] ("
                    + result.detail + ") url=" + url);
            sleepQuietly(RETRY_DELAY_MS);
            if (GENERATION.get() == gen) {
                result = probeStream(url, gen, RETRY_CONNECT_TIMEOUT_MS, RETRY_READ_TIMEOUT_MS);
            }
        }

        synchronized (STATE_LOCK) {
            if (GENERATION.get() != gen) {
                Log.d(TAG, "Check ignored (stale gen=" + gen + ", current=" + GENERATION.get() + "): " + url);
                return;
            }
            removeFromChecking(x30Obj, url);
            setStreamResult(x30Obj, url, result.ready);
        }

        long elapsedMs = SystemClock.elapsedRealtime() - startMs;
        if (result.ready) {
            stats.readyCount.incrementAndGet();
        } else {
            stats.failedCount.incrementAndGet();
        }
        Log.i(TAG, "Check finished [gen=" + gen + "] " + elapsedMs + "ms status="
                + (result.ready ? "Stream ready" : "Check failed")
                + " (" + result.detail + ") url=" + url);

        if (stats.remaining.decrementAndGet() == 0 && GENERATION.get() == gen) {
            long totalMs = SystemClock.elapsedRealtime() - stats.startMs;
            Log.i(TAG, "Batch finished [gen=" + gen + "] total=" + totalMs + "ms (ready="
                    + stats.readyCount.get() + ", failed=" + stats.failedCount.get() + ")");
        }
    }

    private static void sleepQuietly(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static final class ProbeResult {
        final boolean ready;
        final boolean retryable;
        final String detail;

        ProbeResult(boolean ready, boolean retryable, String detail) {
            this.ready = ready;
            this.retryable = retryable;
            this.detail = detail;
        }
    }

    private static ProbeResult probeStream(String initialUrl, long gen, int connectMs, int readMs) {
        if (!initialUrl.startsWith("http://") && !initialUrl.startsWith("https://")) {
            return new ProbeResult(false, false, "unsupported scheme");
        }

        String currentUrl = initialUrl;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if (GENERATION.get() != gen) {
                return new ProbeResult(false, false, "cancelled");
            }

            HttpURLConnection conn = null;
            InputStream in = null;
            try {
                URL url = new URL(currentUrl);
                conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(connectMs);
                conn.setReadTimeout(readMs);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("User-Agent", USER_AGENT);
                conn.setRequestProperty("Accept", "*/*");
                conn.setRequestProperty("Connection", "close");

                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM
                        || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER
                        || code == 307
                        || code == 308) {
                    String location = conn.getHeaderField("Location");
                    if (location == null || location.isEmpty()) {
                        return new ProbeResult(false, false, "HTTP " + code + " without Location");
                    }
                    URL nextUrl = new URL(url, location);
                    currentUrl = nextUrl.toString();
                    Log.d(TAG, "Redirect [" + code + "] -> " + currentUrl);
                    continue;
                }

                if (code < 200 || code >= 300) {
                    boolean retryable = (code == 403 || code == 429 || code == 502 || code == 503);
                    return new ProbeResult(false, retryable, "HTTP " + code);
                }

                in = conn.getInputStream();
                if (in == null) {
                    return new ProbeResult(false, true, "HTTP " + code + " null stream");
                }
                byte[] buf = new byte[512];
                int read = in.read(buf);
                if (read > 0) {
                    return new ProbeResult(true, false, "HTTP " + code + " bytes=" + read);
                }
                return new ProbeResult(false, true, "HTTP " + code + " EOF");
            } catch (Throwable t) {
                return new ProbeResult(false, true, t.getClass().getSimpleName() + ": " + t.getMessage());
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (Throwable ignored) {
                    }
                }
                if (conn != null) {
                    try {
                        conn.disconnect();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return new ProbeResult(false, false, "too many redirects");
    }

    private static Object resolveHealthManager(Object d63Obj) {
        if (d63Obj == null) {
            return null;
        }
        try {
            Field vField = d63Obj.getClass().getField("v");
            Object f63Obj = vField.get(d63Obj);
            if (f63Obj == null) {
                return null;
            }
            viewModelRef = new WeakReference<>(f63Obj);
            Field eField = f63Obj.getClass().getField("e");
            return eField.get(f63Obj);
        } catch (Throwable t) {
            Log.e(TAG, "resolveHealthManager failed", t);
            return null;
        }
    }

    private static String extractStreamUrl(Object vu1Obj) {
        if (vu1Obj == null) {
            return null;
        }
        try {
            Field cField = vu1Obj.getClass().getField("c");
            Object val = cField.get(vu1Obj);
            return val instanceof String ? (String) val : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void clearCheckingSet(Object x30Obj) {
        try {
            Field fField = x30Obj.getClass().getField("f");
            Object fObj = fField.get(x30Obj);
            if (fObj instanceof Set) {
                ((Set<?>) fObj).clear();
            }
        } catch (Throwable ignored) {
        }
    }

    private static void clearAllHealthState(Object x30Obj, boolean refreshUi) {
        try {
            Field fField = x30Obj.getClass().getField("f");
            Object fObj = fField.get(x30Obj);
            if (fObj instanceof Set) {
                ((Set<?>) fObj).clear();
            }

            Field eField = x30Obj.getClass().getField("e");
            Object eObj = eField.get(x30Obj);
            if (eObj instanceof ConcurrentHashMap) {
                ((ConcurrentHashMap<?, ?>) eObj).clear();
            }

            Field dField = x30Obj.getClass().getField("d");
            Object rj1Obj = dField.get(x30Obj);
            deleteStoreFiles(rj1Obj);

            Log.i(TAG, "Cleared in-memory and persisted health cache");
            if (refreshUi) {
                triggerUiRefresh(x30Obj);
            }
        } catch (Throwable t) {
            Log.e(TAG, "clearAllHealthState failed", t);
        }
    }

    private static void deleteStoreFiles(Object rj1Obj) {
        if (rj1Obj == null) {
            return;
        }
        try {
            Field aField = rj1Obj.getClass().getField("a");
            Object fileObj = aField.get(rj1Obj);
            if (fileObj instanceof File) {
                File f = (File) fileObj;
                if (f.exists()) {
                    f.delete();
                }
                File tmp = new File(f.getParentFile(), f.getName() + ".tmp");
                if (tmp.exists()) {
                    tmp.delete();
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "deleteStoreFiles failed: " + t.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void markChecking(Object x30Obj, List<String> urls) {
        try {
            Field fField = x30Obj.getClass().getField("f");
            Object fObj = fField.get(x30Obj);
            if (fObj instanceof Set) {
                Set<String> checkingSet = (Set<String>) fObj;
                checkingSet.addAll(urls);
            }
        } catch (Throwable t) {
            Log.e(TAG, "markChecking failed", t);
        }
    }

    private static void removeFromChecking(Object x30Obj, String url) {
        try {
            Field fField = x30Obj.getClass().getField("f");
            Object fObj = fField.get(x30Obj);
            if (fObj instanceof Set) {
                ((Set<?>) fObj).remove(url);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void setStreamResult(Object x30Obj, String url, boolean ok) {
        try {
            Method eMethod = x30Obj.getClass().getMethod("e", String.class, boolean.class);
            eMethod.invoke(x30Obj, url, ok);
        } catch (Throwable t) {
            Log.e(TAG, "setStreamResult failed for " + url, t);
        }
    }

    private static void triggerUiRefresh(Object x30Obj) {
        try {
            Method aMethod = x30Obj.getClass().getMethod("a");
            aMethod.invoke(x30Obj);
            Log.d(TAG, "Triggered UI refresh (x30.a)");
        } catch (Throwable t) {
            Log.e(TAG, "triggerUiRefresh failed", t);
        }
    }
}
