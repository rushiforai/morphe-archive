package dev.jason.gboardpatches.extension.settings;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import java.util.*;
import dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettings;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings;

public final class GboardPatchesSettingsProvider extends ContentProvider {
    private static final String TAG = "GboardPatches", LOG_LABEL = "expression footer tab order";
    public static final String METHOD_GET_SYMBOL_FOOTER_ORDER_SETTINGS = "get_symbol_footer_order_settings";
    public static final String BUNDLE_KEY_SYMBOL_FOOTER_ORDER = "symbol_footer_order", AUTHORITY_SUFFIX = ".gboard_patches";

    @Override public boolean onCreate() { return true; }

    @Override public Bundle call(String method, String arg, Bundle extras) {
        if (METHOD_GET_SYMBOL_FOOTER_ORDER_SETTINGS.equals(method)) {
            try {
                if (getContext() == null) return new Bundle();
                GboardSymbolFooterOrderSettings.ensureDefaults(getContext());
                ArrayList<String> order = new ArrayList<>(GboardSymbolFooterOrderSettings.readSymbolFooterOrder(getContext()));
                Log.i(TAG, "Provider returning " + LOG_LABEL + ": " + order);
                Bundle r = new Bundle(); r.putStringArrayList(BUNDLE_KEY_SYMBOL_FOOTER_ORDER, order); return r;
            } catch (Throwable t) { Log.w(TAG, "Provider failed to read " + LOG_LABEL, t); return new Bundle(); }
        }
        if (GboardTopRowSwipeSettings.METHOD_GET_TOP_ROW_SWIPE_SETTINGS.equals(method)) {
            try {
                if (getContext() == null || !shouldExposeTopRowSwipeSettings(
                        GboardPatchesFeatureAvailability.hasFeature(getContext(), GboardPatchesFeatureAvailability.FEATURE_TOP_ROW_SWIPE),
                        getContext().getPackageName(), getCallingPackage())) return unavailableTopRowSwipeSettings();
                GboardTopRowSwipeSettings.ensureDefaults(getContext());
                var s = GboardTopRowSwipeSettings.readStrictRuntimeSettings(getContext());
                return !s.available ? unavailableTopRowSwipeSettings()
                        : buildAvailableTopRowSwipeSettingsBundle(s.enabled, s.swipeGestureEnabled, s.zhuyinEnabled,
                                s.englishQwertyEnabled, s.globalJavaScript, s.javaScriptRuntimeLimits, s.slots);
            } catch (Throwable t) { Log.w(TAG, "Provider failed to read top row swipe settings", t); return unavailableTopRowSwipeSettings(); }
        }
        try { return super.call(method, arg, extras); }
        catch (Throwable t) { Log.w(TAG, "Provider call failed for method=" + method, t); return null; }
    }

    static Bundle buildAvailableTopRowSwipeSettingsBundle(boolean en, boolean zh, boolean qw, String js,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits lim, List<GboardTopRowSwipeSettings.SlotText> slots) {
        return buildAvailableTopRowSwipeSettingsBundle(en, en, zh, qw, js, lim, slots);
    }
    static Bundle buildAvailableTopRowSwipeSettingsBundle(boolean en, boolean sw, boolean zh, boolean qw, String js,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits lim, List<GboardTopRowSwipeSettings.SlotText> slots) {
        return topRowSwipeSettingsBundleFromValues(buildAvailableTopRowSwipeSettingsBundleValues(en, sw, zh, qw, js, lim, slots));
    }
    static Map<String, Object> buildAvailableTopRowSwipeSettingsBundleValues(boolean en, boolean zh, boolean qw, String js,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits lim, List<GboardTopRowSwipeSettings.SlotText> slots) {
        return buildAvailableTopRowSwipeSettingsBundleValues(en, en, zh, qw, js, lim, slots);
    }
    static Map<String, Object> buildAvailableTopRowSwipeSettingsBundleValues(boolean en, boolean sw, boolean zh, boolean qw, String js,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits lim, List<GboardTopRowSwipeSettings.SlotText> slots) {
        var san = GboardTopRowSwipeSettings.sanitizeJavaScriptRuntimeLimits(lim);
        var norm = GboardTopRowSwipeSettings.sanitizeSlotTexts(slots, san.timeoutMaxMs);
        int n = norm.size(); ArrayList<String> disp = new ArrayList<>(n), comm = new ArrayList<>(n), scr = new ArrayList<>(n);
        boolean[] isJs = new boolean[n], autoUse = new boolean[n]; int[] touts = new int[n];
        for (int i = 0; i < n; i++) {
            var sl = norm.get(i); disp.add(sl.displayText); comm.add(sl.commitText); scr.add(sl.scriptText);
            isJs[i] = sl.isJavaScript; touts[i] = sl.timeoutMs; autoUse[i] = sl.isJavaScript && sl.autoUseAllInput;
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ENABLED, en);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED, sw);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED, zh);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED, qw);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_GLOBAL_JAVA_SCRIPT, js != null ? js : "");
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_JS_RESPONSE_BODY_LIMIT_BYTES, san.responseBodyLimitBytes);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_JS_TIMEOUT_MAX_MS, san.timeoutMaxMs);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_JS_MEMORY_LIMIT_BYTES, san.memoryLimitBytes);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_JS_MAX_STACK_BYTES, san.maxStackBytes);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_DISPLAY_TEXTS, disp);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_COMMIT_TEXTS, comm);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_IS_JAVA_SCRIPT, isJs);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_SCRIPT_TEXTS, scr);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_TIMEOUTS_MS, touts);
        res.put(GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_AUTO_USE_ALL_INPUT, autoUse);
        return res;
    }

    @SuppressWarnings("unchecked")
    private static Bundle topRowSwipeSettingsBundleFromValues(Map<String, Object> values) {
        Bundle r = new Bundle();
        for (var e : values.entrySet()) {
            String k = e.getKey(); Object v = e.getValue();
            if (v instanceof Boolean b) r.putBoolean(k, b); else if (v instanceof Integer i) r.putInt(k, i);
            else if (v instanceof String s) r.putString(k, s); else if (v instanceof ArrayList<?>) r.putStringArrayList(k, (ArrayList<String>) v);
            else if (v instanceof boolean[] ba) r.putBooleanArray(k, ba); else if (v instanceof int[] ia) r.putIntArray(k, ia);
        }
        return r;
    }

    static boolean isTopRowSwipeSettingsCallerAllowed(String modPkg, String callPkg) {
        return modPkg != null && !modPkg.isEmpty() && (callPkg == null || callPkg.isEmpty() || modPkg.equals(callPkg));
    }
    static boolean shouldExposeTopRowSwipeSettings(boolean hasMarker, String modPkg, String callPkg) {
        return hasMarker && isTopRowSwipeSettingsCallerAllowed(modPkg, callPkg);
    }

    private static Bundle unavailableTopRowSwipeSettings() {
        Bundle r = new Bundle();
        for (String k : new String[] {
                GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ENABLED, GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_GESTURE_ENABLED,
                GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ZHUYIN_ENABLED, GboardTopRowSwipeSettings.BUNDLE_KEY_TOP_ROW_SWIPE_ENGLISH_QWERTY_ENABLED }) r.putBoolean(k, false);
        return r;
    }

    @Override public Cursor query(Uri u, String[] p, String s, String[] sa, String so) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] sa) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] sa) { return 0; }
}
