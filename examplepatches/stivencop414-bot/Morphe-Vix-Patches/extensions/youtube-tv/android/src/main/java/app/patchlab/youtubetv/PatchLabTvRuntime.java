package app.patchlab.youtubetv;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Core native runtime hooks for YouTube for Android TV (Chrobalt / Chromium Content Shell).
 *
 * Key stability guarantees (v3.0):
 *  - Registers window.PatchLabTV AFTER Cobalt enables allowInspection and registers its own bridge
 *    objects, retains the interface inside JavascriptInjectorImpl's Map, implements
 *    CobaltJavaScriptAndroidObject, and uses an unmodifiable ArrayList matching Cobalt's contract.
 *  - Guards native addInterface() and first evaluateJavaScript() with synchronous crash breadcrumbs
 *    so a native crash inside libchrobalt.so can never boot-loop a device; ad-blocking & D-Pad
 *    settings continue working safely even if the bridge trips safe mode.
 *  - Defers all WebContentsObserverProxy JS injections onto the main Looper with debouncing so
 *    observer iteration never re-enters Chromium mid-navigation or blasts splash WebContents.
 *  - Automatically detects low-RAM Android TV devices (<= 1.6 GB or isLowRamDevice()) and applies
 *    verified Chrobalt memory/speed switches.
 */
public final class PatchLabTvRuntime {
    private static final String TAG = "PatchLabTV";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final long MIN_INJECT_INTERVAL_MS = 500L;
    private static final long LIFECYCLE_DEBOUNCE_MS = 120L;

    private static volatile WeakReference<Activity> activeActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> activeWebContentsRef = new WeakReference<>(null);
    private static volatile long lastRegisteredInjectorPtr = 0L;
    private static volatile long lastInjectAtMs = 0L;
    private static volatile boolean pendingLifecycleInject = false;
    private static volatile String pendingLifecycleTrigger = "";
    private static volatile String cachedScriptBody;

    // Retained strong reference so Chromium's weak JS bridge reference never gets GC'd.
    private static final PatchLabTvJsInterface JS_INTERFACE = new PatchLabTvJsInterface();
    private static final List<String> ALLOWED_ORIGINS;

    static {
        ArrayList<String> origins = new ArrayList<>(1);
        origins.add("*");
        ALLOWED_ORIGINS = Collections.unmodifiableList(origins);
    }

    private static volatile Method evalJsMethod;
    private static volatile Method addInterfaceMethod;
    private static volatile Field webContentsPtrField;
    private static volatile Field jsInjectorPtrField;
    private static volatile Field jsInjectorMapField;
    private static volatile Class<?> jsInterfaceAnnotationClass;

    private static final Runnable DEBOUNCED_INJECT_RUNNABLE = new Runnable() {
        @Override
        public void run() {
            String trigger = pendingLifecycleTrigger;
            pendingLifecycleInject = false;
            pendingLifecycleTrigger = "";
            injectRuntimeScript(trigger, false);
        }
    };

    private PatchLabTvRuntime() {
    }

    public static Activity getActiveActivity() {
        return activeActivityRef.get();
    }

    /**
     * Called from Shell.initFromNativeTabContents AFTER Cobalt calls setAllowInspection(true),
     * registers its own mJavaScriptAndroidObjectList, and binds media/volume receivers,
     * right BEFORE loading the startup URL.
     */
    public static void onWebContentsReady(Activity activity, Object webContents, Object jsInjector) {
        try {
            if (activity != null) {
                PatchLabTvPrefs.init(activity);
                if (activity.isFinishing() || activity.isDestroyed()) {
                    return;
                }
                activeActivityRef = new WeakReference<>(activity);
            }
            if (webContents != null) {
                Object prev = activeWebContentsRef.get();
                if (prev != webContents) {
                    activeWebContentsRef = new WeakReference<>(webContents);
                    lastInjectAtMs = 0L;
                }
            }
            if (jsInjector != null && Looper.myLooper() == Looper.getMainLooper()) {
                registerJsInterface(jsInjector);
            }
            Log.i(TAG, "onWebContentsReady: host=" + PatchLabTvPrefs.getHostVersion()
                + " bridgeDisabled=" + PatchLabTvPrefs.isBridgeAutoDisabled()
                + " evalDisabled=" + PatchLabTvPrefs.isEvalAutoDisabled()
                + " lowRam=" + PatchLabTvPrefs.isEffectiveLowRam(activity));
            MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    injectRuntimeScript("postReady-1000ms", true);
                }
            }, 1000L);
            MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    injectRuntimeScript("postReady-3500ms", false);
                }
            }, 3500L);
        } catch (Throwable t) {
            Log.e(TAG, "onWebContentsReady error", t);
        }
    }

    /**
     * Called from the tail of WebContentsObserverProxy callbacks (after Cobalt finishes iterating
     * observers). Always defers onto the main Handler with debouncing to avoid JNI re-entrancy.
     */
    public static void onPageLifecycleEvent(final String eventName) {
        try {
            if (activeWebContentsRef.get() == null) return;
            if (!PatchLabTvPrefs.shouldAttemptJsEval()) return;
            pendingLifecycleTrigger = eventName != null ? eventName : "lifecycle";
            if (!pendingLifecycleInject) {
                pendingLifecycleInject = true;
                MAIN.postDelayed(DEBOUNCED_INJECT_RUNNABLE, LIFECYCLE_DEBOUNCE_MS);
            }
        } catch (Throwable t) {
            Log.w(TAG, "onPageLifecycleEvent(" + eventName + ") failed: " + t.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private static void registerJsInterface(Object jsInjector) {
        if (!PatchLabTvPrefs.shouldAttemptNativeBridge()) {
            Log.w(TAG, "Skipping native addInterface (safe-mode tripped after previous native crash)");
            return;
        }
        try {
            long nativePtr = getLongFieldValue(jsInjector, true);
            if (nativePtr == 0L) {
                Log.w(TAG, "JavascriptInjectorImpl native pointer is 0; skipping bridge registration");
                return;
            }
            if (nativePtr == lastRegisteredInjectorPtr) {
                return;
            }

            if (jsInterfaceAnnotationClass == null) {
                jsInterfaceAnnotationClass = Class.forName("dev.cobalt.coat.javabridge.CobaltJavaScriptInterface");
            }
            if (addInterfaceMethod == null) {
                Class<?> genJni = Class.forName("org.jni_zero.GEN_JNI");
                addInterfaceMethod = genJni.getMethod(
                    "cobalt_org_chromium_content_browser_JavascriptInjectorImpl_addInterface",
                    long.class, Object.class, Object.class, Object.class, Object.class, Object.class
                );
            }

            // Retain JS_INTERFACE inside JavascriptInjectorImpl's own Map field, mirroring Cobalt.
            retainObjectInInjectorMap(jsInjector);

            PatchLabTvPrefs.markBridgeAttemptStarted();
            addInterfaceMethod.invoke(
                null,
                nativePtr,
                jsInjector,
                JS_INTERFACE,
                PatchLabTvJsInterface.INTERFACE_NAME,
                jsInterfaceAnnotationClass,
                ALLOWED_ORIGINS
            );
            PatchLabTvPrefs.markBridgeAttemptSucceeded();
            lastRegisteredInjectorPtr = nativePtr;
            Log.i(TAG, "Registered window." + PatchLabTvJsInterface.INTERFACE_NAME + " via JavascriptInjectorImpl");
        } catch (Throwable t) {
            Log.e(TAG, "registerJsInterface failed", t);
        }
    }

    @SuppressWarnings("unchecked")
    private static void retainObjectInInjectorMap(Object jsInjector) {
        try {
            if (jsInjectorMapField == null) {
                Class<?> cur = jsInjector.getClass();
                while (cur != null && cur != Object.class) {
                    for (Field f : cur.getDeclaredFields()) {
                        if (!Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            jsInjectorMapField = f;
                            break;
                        }
                    }
                    if (jsInjectorMapField != null) break;
                    cur = cur.getSuperclass();
                }
            }
            if (jsInjectorMapField != null) {
                Object mapObj = jsInjectorMapField.get(jsInjector);
                if (mapObj instanceof Map) {
                    ((Map<Object, Object>) mapObj).put(PatchLabTvJsInterface.INTERFACE_NAME, JS_INTERFACE);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void injectRuntimeScript(final String trigger) {
        injectRuntimeScript(trigger, false);
    }

    public static void injectRuntimeScript(final String trigger, final boolean forceFull) {
        try {
            Activity act = activeActivityRef.get();
            if (act != null && (act.isFinishing() || act.isDestroyed())) return;
            Object wc = activeWebContentsRef.get();
            if (wc == null) return;
            if (!PatchLabTvPrefs.shouldAttemptJsEval()) {
                return;
            }
            long now = SystemClock.elapsedRealtime();
            if (!forceFull && (now - lastInjectAtMs) < MIN_INJECT_INTERVAL_MS) {
                return;
            }
            long wcPtr = getLongFieldValue(wc, false);
            if (wcPtr == 0L) return;

            String cfgJson = PatchLabTvPrefs.toConfigJson();
            String script;
            if (!forceFull && lastInjectAtMs > 0L) {
                // Fast config-sync probe avoids re-sending the full JS payload on every SPA navigation.
                String body = cachedScriptBody;
                if (body == null) {
                    body = PatchLabTvScript.buildInjectionScript(cfgJson);
                    cachedScriptBody = body;
                }
                script = "if(window.__PATCHLAB_TV_LOADED__){window.__PATCHLAB_TV_CFG__="
                    + cfgJson
                    + ";if(window.__patchlabApplyRuntimeConfig)window.__patchlabApplyRuntimeConfig();}"
                    + "else{" + body + "}";
            } else {
                script = PatchLabTvScript.buildInjectionScript(cfgJson);
                cachedScriptBody = script;
            }

            lastInjectAtMs = now;
            PatchLabTvPrefs.markEvalAttemptStarted();
            evaluateJavaScript(wcPtr, script);
            PatchLabTvPrefs.markEvalAttemptSucceeded();
            Log.d(TAG, "Triggered JS injection (" + trigger + ", force=" + forceFull + ")");
        } catch (Throwable t) {
            Log.w(TAG, "injectRuntimeScript(" + trigger + ") failed: " + t.getMessage());
        }
    }

    public static void pushConfigToJs() {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Object wc = activeWebContentsRef.get();
                    if (wc == null || !PatchLabTvPrefs.shouldAttemptJsEval()) return;
                    long wcPtr = getLongFieldValue(wc, false);
                    if (wcPtr == 0L) return;
                    String script = "if(window.__PATCHLAB_TV_LOADED__){window.__PATCHLAB_TV_CFG__="
                        + PatchLabTvPrefs.toConfigJson()
                        + ";if(window.__patchlabApplyRuntimeConfig)window.__patchlabApplyRuntimeConfig();}";
                    evaluateJavaScript(wcPtr, script);
                } catch (Throwable t) {
                    Log.w(TAG, "pushConfigToJs failed: " + t.getMessage());
                }
            }
        });
    }

    public static void deliverJsCallback(final String fnName, final String videoId, final String jsonPayload) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Object wc = activeWebContentsRef.get();
                    if (wc == null || !PatchLabTvPrefs.shouldAttemptJsEval()) return;
                    long wcPtr = getLongFieldValue(wc, false);
                    if (wcPtr == 0L) return;
                    String escapedVid = escapeJsString(videoId);
                    String escapedJson = escapeJsString(jsonPayload);
                    String script = "if(window." + fnName + "){window." + fnName
                        + "('" + escapedVid + "','" + escapedJson + "');}";
                    evaluateJavaScript(wcPtr, script);
                } catch (Throwable t) {
                    Log.w(TAG, "deliverJsCallback(" + fnName + ") failed: " + t.getMessage());
                }
            }
        });
    }

    private static void evaluateJavaScript(long nativePtr, String script) throws Exception {
        if (nativePtr == 0L || script == null) return;
        if (evalJsMethod == null) {
            Class<?> genJni = Class.forName("org.jni_zero.GEN_JNI");
            evalJsMethod = genJni.getMethod(
                "cobalt_org_chromium_content_browser_webcontents_WebContentsImpl_evaluateJavaScript",
                long.class, Object.class, Object.class
            );
        }
        evalJsMethod.invoke(null, nativePtr, script, null);
    }

    private static long getLongFieldValue(Object target, boolean isInjector) throws Exception {
        Field f = isInjector ? jsInjectorPtrField : webContentsPtrField;
        if (f == null) {
            // Prefer Chromium's field "b" if present, otherwise first non-static long field.
            f = findNativePtrField(target.getClass());
            if (f != null) {
                f.setAccessible(true);
                if (isInjector) jsInjectorPtrField = f;
                else webContentsPtrField = f;
            }
        }
        if (f == null) return 0L;
        return f.getLong(target);
    }

    private static Field findNativePtrField(Class<?> cls) {
        Class<?> cur = cls;
        Field fallback = null;
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                if (f.getType() == long.class && !Modifier.isStatic(f.getModifiers())) {
                    if ("b".equals(f.getName())) return f;
                    if (fallback == null) fallback = f;
                }
            }
            cur = cur.getSuperclass();
        }
        return fallback;
    }

    private static String escapeJsString(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\\': sb.append("\\\\"); break;
                case '\'': sb.append("\\'"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\u2028': sb.append("\\u2028"); break;
                case '\u2029': sb.append("\\u2029"); break;
                default: sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Hooked into CobaltActivity.onKeyDown(int, KeyEvent).
     * Opens PatchLab TV Settings Dialog on MENU / SETTINGS / INFO / PROG_BLUE / F12,
     * OR Long-Press BACK (repeatCount == 6) for minimalist Chromecast / Google TV remotes.
     */
    public static boolean handleKeyDown(Activity activity, int keyCode, KeyEvent event) {
        try {
            if (activity != null) {
                PatchLabTvPrefs.init(activity);
                activeActivityRef = new WeakReference<>(activity);
            }
            if (keyCode == KeyEvent.KEYCODE_MENU
                || keyCode == KeyEvent.KEYCODE_SETTINGS
                || keyCode == KeyEvent.KEYCODE_PROG_BLUE
                || keyCode == KeyEvent.KEYCODE_INFO
                || keyCode == KeyEvent.KEYCODE_F12) {
                if (event == null || event.getRepeatCount() == 0) {
                    PatchLabTvSettingsDialog.show(activity);
                }
                return true;
            }
            if (keyCode == KeyEvent.KEYCODE_BACK && event != null && event.getRepeatCount() == 6) {
                PatchLabTvSettingsDialog.show(activity);
                return true;
            }
        } catch (Throwable t) {
            Log.e(TAG, "handleKeyDown error", t);
        }
        return false;
    }

    /**
     * Hooked into HTMLMediaElementExtension.canPlayType(String mimeType, String keySystem).
     * Filters out AV1, VP9, or HDR capability probes according to the user's selected Codec/HDR mode.
     */
    public static String filterCanPlayType(String mimeType, String keySystem, String originalResult) {
        try {
            if (originalResult == null || originalResult.isEmpty() || mimeType == null) {
                return originalResult;
            }
            String mode = PatchLabTvPrefs.getCodecMode();
            if ("auto".equals(mode)) {
                return originalResult;
            }
            String m = mimeType.toLowerCase(Locale.US);
            if ("vp9".equals(mode)) {
                if (m.contains("av01") || m.contains("codecs=\"av1") || m.contains("video/av01")) {
                    return "";
                }
            } else if ("h264".equals(mode)) {
                if (m.contains("av01") || m.contains("vp09") || m.contains("vp9") || m.contains("vp8")) {
                    return "";
                }
            } else if ("no_hdr".equals(mode)) {
                if (m.contains("smpte2084") || m.contains("arib-std-b67")
                    || m.contains("eotf=bt2100") || m.contains("bt2020")
                    || m.contains("vp09.02") || m.contains("av01.0.09") || m.contains("av01.0.12")
                    || m.contains("hev1.2") || m.contains("hvc1.2")) {
                    return "";
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "filterCanPlayType error: " + t.getMessage());
        }
        return originalResult;
    }

    /**
     * Captures the active Activity early (e.g. at entry of MainActivity.getJavaSwitches())
     * so R8 register reuse of p0 before return never breaks prefs or low-RAM detection.
     */
    public static void rememberActivity(Activity activity) {
        if (activity != null) {
            try {
                PatchLabTvPrefs.init(activity);
                activeActivityRef = new WeakReference<>(activity);
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Backward-compatible 1-arg overload using the remembered Activity context.
     */
    public static Map<String, String> applyJavaSwitches(Map<String, String> switches) {
        return applyJavaSwitches(activeActivityRef.get(), switches);
    }

    /**
     * Hooked into MainActivity.getJavaSwitches() to apply verified Chrobalt 8.08.300 switches.
     * Note: CobaltActivity strips non-digits from values, so every value must be numeric.
     * Deprecated EnableQUIC and nonexistent CobaltBypassResourceLoadScheduler are removed;
     * real QUIC/startup/low-RAM feature flags are passed via cobalt.ENABLE_FEATURES in manifest.
     */
    public static Map<String, String> applyJavaSwitches(Activity activity, Map<String, String> switches) {
        try {
            if (activity != null) {
                PatchLabTvPrefs.init(activity);
                activeActivityRef = new WeakReference<>(activity);
            }
            if (switches != null && PatchLabTvPrefs.isPerfOptimizeEnabled()) {
                boolean lowRam = PatchLabTvPrefs.isEffectiveLowRam(activity);

                // Verified present in libchrobalt.so & MainActivity.getJavaSwitches()
                switches.put("EvictMemoryCacheOnCriticalMemoryPressure", "1");
                switches.put("AllowCriticalMemoryPressureHandlingInForeground", "1");
                switches.put("EnableModerateMemoryPressure", "1");
                switches.put("EnableCobaltMmapFontCache", "1");
                switches.put("EnableScalingClippedImages", "1");
                switches.put("EnableCobaltDynamicMojoPipeSizing", "1");
                switches.put("DeferV8CodeCacheWrite", "1");
                switches.put("Force720pUiOn1GbDevices", "1");

                if (lowRam) {
                    switches.put("LimitImageDecodeCacheSizeMb", "16");
                    switches.put("GpuImageCacheLimitItems", "64");
                    switches.put("DecodedImageWorkingSetBudgetBytes", "16777216");
                    switches.put("ReclaimDelayInSeconds", "5");
                    switches.put("MaxHttpCacheSize", "33554432"); // 32 MB for constrained flash/RAM
                } else {
                    switches.put("LimitImageDecodeCacheSizeMb", "32");
                    switches.put("GpuImageCacheLimitItems", "128");
                    switches.put("ReclaimDelayInSeconds", "15");
                    if (!switches.containsKey("MaxHttpCacheSize")) {
                        switches.put("MaxHttpCacheSize", "67108864"); // 64 MB HTTP cache
                    }
                }
                Log.i(TAG, "Applied PatchLab TV v3 switches (lowRam=" + lowRam + ")");
            }
        } catch (Throwable t) {
            Log.w(TAG, "applyJavaSwitches error: " + t.getMessage());
        }
        return switches;
    }

    public static boolean shouldAllowBackgroundPlayback() {
        return PatchLabTvPrefs.isBackgroundPlaybackEnabled();
    }

    public static boolean shouldSkipSplashScreen() {
        return PatchLabTvPrefs.isSkipSplashEnabled();
    }

    public static boolean shouldBlockTelemetry() {
        return PatchLabTvPrefs.isDisableTelemetryEnabled();
    }

    public static boolean shouldAllowScreenshots() {
        return PatchLabTvPrefs.isAllowScreenshotsEnabled();
    }
}
