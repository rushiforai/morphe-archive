package app.patchlab.youtubetv;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Locale;
import java.util.Map;

/**
 * Core native runtime hooks for YouTube for Android TV (Chrobalt / Chromium Content Shell).
 * Uses cached reflection for GEN_JNI & Chromium fields so compiled DEX stays decoupled from
 * host obfuscation while executing directly on Chrobalt's native WebContents.
 */
public final class PatchLabTvRuntime {
    private static final String TAG = "PatchLabTV";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile WeakReference<Activity> activeActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Object> activeWebContentsRef = new WeakReference<>(null);

    // Retained strong reference so Chromium's weak JS bridge reference never gets GC'd.
    private static final PatchLabTvJsInterface JS_INTERFACE = new PatchLabTvJsInterface();

    private static volatile Method evalJsMethod;
    private static volatile Method addInterfaceMethod;
    private static volatile Field webContentsPtrField;
    private static volatile Field jsInjectorPtrField;
    private static volatile Class<?> jsInterfaceAnnotationClass;

    private PatchLabTvRuntime() {
    }

    public static Activity getActiveActivity() {
        return activeActivityRef.get();
    }

    /**
     * Called from Shell.initFromNativeTabContents right after CobaltActivity initializes
     * JavascriptInjectorImpl on activeWebContents.
     */
    public static void onWebContentsReady(Activity activity, Object webContents, Object jsInjector) {
        try {
            if (activity != null) {
                PatchLabTvPrefs.init(activity);
                activeActivityRef = new WeakReference<>(activity);
            }
            if (webContents != null) {
                activeWebContentsRef = new WeakReference<>(webContents);
            }
            if (jsInjector != null) {
                registerJsInterface(jsInjector);
            }
            Log.i(TAG, "onWebContentsReady: PatchLabTV bridge attached (host=" + PatchLabTvPrefs.getHostVersion() + ", experimental=true)");
            MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    injectRuntimeScript("postReady-1200ms");
                }
            }, 1200L);
            MAIN.postDelayed(new Runnable() {
                @Override
                public void run() {
                    injectRuntimeScript("postReady-4000ms");
                }
            }, 4000L);
        } catch (Throwable t) {
            Log.e(TAG, "onWebContentsReady error", t);
        }
    }

    public static void onPageLifecycleEvent(String eventName) {
        injectRuntimeScript(eventName);
    }

    private static void registerJsInterface(Object jsInjector) {
        try {
            if (jsInjectorPtrField == null) {
                Field f = findLongField(jsInjector.getClass());
                if (f != null) {
                    f.setAccessible(true);
                    jsInjectorPtrField = f;
                }
            }
            if (jsInjectorPtrField == null) {
                Log.w(TAG, "Could not locate JavascriptInjectorImpl native pointer field");
                return;
            }
            long nativePtr = jsInjectorPtrField.getLong(jsInjector);
            if (nativePtr == 0L) return;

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
            addInterfaceMethod.invoke(
                null,
                nativePtr,
                jsInjector,
                JS_INTERFACE,
                "PatchLabTV",
                jsInterfaceAnnotationClass,
                Collections.singletonList("*")
            );
            Log.i(TAG, "Registered window.PatchLabTV via JavascriptInjectorImpl");
        } catch (Throwable t) {
            Log.e(TAG, "registerJsInterface failed", t);
        }
    }

    public static void injectRuntimeScript(final String trigger) {
        try {
            Object wc = activeWebContentsRef.get();
            if (wc == null) return;
            String script = PatchLabTvScript.buildInjectionScript(PatchLabTvPrefs.toConfigJson());
            evaluateJavaScript(wc, script);
            Log.d(TAG, "Triggered JS injection (" + trigger + ")");
        } catch (Throwable t) {
            Log.w(TAG, "injectRuntimeScript(" + trigger + ") failed: " + t.getMessage());
        }
    }

    public static void pushConfigToJs() {
        try {
            Object wc = activeWebContentsRef.get();
            if (wc == null) return;
            String script = "if(window.__PATCHLAB_TV_LOADED__){window.__PATCHLAB_TV_CFG__="
                + PatchLabTvPrefs.toConfigJson()
                + ";if(window.__patchlabApplyRuntimeConfig)window.__patchlabApplyRuntimeConfig();}";
            evaluateJavaScript(wc, script);
        } catch (Throwable t) {
            Log.w(TAG, "pushConfigToJs failed: " + t.getMessage());
        }
    }

    public static void deliverJsCallback(final String fnName, final String videoId, final String jsonPayload) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Object wc = activeWebContentsRef.get();
                    if (wc == null) return;
                    String escapedVid = escapeJsString(videoId);
                    String escapedJson = escapeJsString(jsonPayload);
                    String script = "if(window." + fnName + "){window." + fnName
                        + "('" + escapedVid + "','" + escapedJson + "');}";
                    evaluateJavaScript(wc, script);
                } catch (Throwable t) {
                    Log.w(TAG, "deliverJsCallback(" + fnName + ") failed: " + t.getMessage());
                }
            }
        });
    }

    private static void evaluateJavaScript(Object webContents, String script) throws Exception {
        if (webContents == null || script == null) return;
        if (webContentsPtrField == null) {
            Field f = findLongField(webContents.getClass());
            if (f != null) {
                f.setAccessible(true);
                webContentsPtrField = f;
            }
        }
        if (webContentsPtrField == null) return;
        long nativePtr = webContentsPtrField.getLong(webContents);
        if (nativePtr == 0L) return;

        if (evalJsMethod == null) {
            Class<?> genJni = Class.forName("org.jni_zero.GEN_JNI");
            evalJsMethod = genJni.getMethod(
                "cobalt_org_chromium_content_browser_webcontents_WebContentsImpl_evaluateJavaScript",
                long.class, Object.class, Object.class
            );
        }
        evalJsMethod.invoke(null, nativePtr, script, null);
    }

    private static Field findLongField(Class<?> cls) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                if (f.getType() == long.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    return f;
                }
            }
            cur = cur.getSuperclass();
        }
        return null;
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
     * Hooked into MainActivity.getJavaSwitches() to apply performance and QUIC switches.
     */
    public static Map<String, String> applyJavaSwitches(Map<String, String> switches) {
        try {
            if (switches != null && PatchLabTvPrefs.isPerfOptimizeEnabled()) {
                switches.put("EnableQUIC", "1");
                switches.put("EvictMemoryCacheOnCriticalMemoryPressure", "1");
                switches.put("AllowCriticalMemoryPressureHandlingInForeground", "1");
                switches.put("CobaltBypassResourceLoadScheduler", "1");
                switches.put("EnableCobaltMmapFontCache", "1");
                if (!switches.containsKey("MaxHttpCacheSize")) {
                    switches.put("MaxHttpCacheSize", "67108864"); // 64 MB HTTP cache
                }
                Log.i(TAG, "Applied PatchLab TV Chrobalt performance & QUIC switches");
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
