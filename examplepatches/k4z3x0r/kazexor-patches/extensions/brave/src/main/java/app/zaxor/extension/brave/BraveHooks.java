// extensions/brave/src/main/java/app/zaxor/extension/brave/BraveHooks.java
// Java / Android API 26+ / Runtime DEX bridge hooks for Brave X0R
// Portions adapted from heval99/Heval-Morphe-Patches & kveld9/kveld-morphe-patches (GPL-3.0).

package app.zaxor.extension.brave;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.os.Build;
import android.view.Display;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class BraveHooks {

    private static final Map<String, AtomicInteger> HIT_COUNTS = new ConcurrentHashMap<>();
    private static final ThreadLocal<Boolean> AMOLED_NIGHT = new ThreadLocal<>();
    private static final ThreadLocal<WeakReference<Object>> PREFS_FRAGMENT_REF = new ThreadLocal<>();

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "utm_reader", "utm_name", "utm_cid", "utm_source_platform", "utm_creative_format",
            "fbclid", "gclid", "gbraid", "wbraid", "dclid", "msclkid", "twclid", "ttclid",
            "yclid", "yclid_id", "mc_eid", "mc_cid", "igshid", "igsh", "si", "s", "t",
            "ref", "ref_src", "ref_url", "spm", "scm", "mkt_tok", "vero_id", "_hsenc", "_hsmi",
            "oly_anon_id", "oly_enc_id", "rb_clickid", "wickedid", "zanpid", "irclickid"
    ));

    private static final Set<String> AUTH_PRESERVE_KEYS = new HashSet<>(Arrays.asList(
            "code", "state", "nonce", "code_challenge", "redirect_uri", "client_id", "token", "otp"
    ));

    private static final String[] BLOAT_PREFERENCE_KEYS = {
            "brave_news_v2",
            "brave_wallet",
            "brave_vpn",
            "brave_vpn_callout",
            "brave_leo",
    };

    private static volatile ModelMethods sModelMethods;
    private static volatile TabMethods sTabMethods;

    private static final class ModelMethods {
        final Class<?> modelClass;
        final Method isSessionRestoreInProgress;
        final Method isClosingAllTabs;
        final Method indexMethod;
        final Method getTabAtMethod;
        final Method setIndexMethod;
        final Method getGroupIndicesMethod;

        ModelMethods(Class<?> c, Method sr, Method ca, Method idx, Method getAt, Method setIdx, Method grp) {
            this.modelClass = c;
            this.isSessionRestoreInProgress = sr;
            this.isClosingAllTabs = ca;
            this.indexMethod = idx;
            this.getTabAtMethod = getAt;
            this.setIndexMethod = setIdx;
            this.getGroupIndicesMethod = grp;
        }
    }

    private static final class TabMethods {
        final Class<?> tabClass;
        final Method getIdMethod;
        final Method getGroupIdMethod;

        TabMethods(Class<?> c, Method id, Method grp) {
            this.tabClass = c;
            this.getIdMethod = id;
            this.getGroupIdMethod = grp;
        }
    }

    private BraveHooks() {
    }

    public static void recordHit(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            HIT_COUNTS.computeIfAbsent(featureId, k -> new AtomicInteger(0)).incrementAndGet();
        }
    }

    public static int getHitCount(String featureId) {
        AtomicInteger c = HIT_COUNTS.get(featureId);
        return c != null ? c.get() : 0;
    }

    public static boolean isBlockTelemetryActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.BLOCK_TELEMETRY);
        if (on) recordHit(BravePatchFeature.BLOCK_TELEMETRY.featureId);
        return on;
    }

    public static boolean isBlockMotionSensorsActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.BLOCK_MOTION_SENSORS);
        if (on) recordHit(BravePatchFeature.BLOCK_MOTION_SENSORS.featureId);
        return on;
    }

    public static boolean isStopContentCaptureActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.STOP_CONTENT_CAPTURE);
        if (on) recordHit(BravePatchFeature.STOP_CONTENT_CAPTURE.featureId);
        return on;
    }

    public static boolean isStopPromoNotificationsActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.STOP_PROMO_NOTIFICATIONS);
        if (on) recordHit(BravePatchFeature.STOP_PROMO_NOTIFICATIONS.featureId);
        return on;
    }

    public static boolean isDisableAdsActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.DISABLE_ADS);
        if (on) recordHit(BravePatchFeature.DISABLE_ADS.featureId);
        return on;
    }

    public static boolean isTurnOffBraveNewsActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.TURN_OFF_BRAVE_NEWS);
        if (on) recordHit(BravePatchFeature.TURN_OFF_BRAVE_NEWS.featureId);
        return on;
    }

    public static boolean isStripMenuBloatActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.STRIP_MENU_BLOAT);
        if (on) recordHit(BravePatchFeature.STRIP_MENU_BLOAT.featureId);
        return on;
    }

    public static boolean isBlockPopupsActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.BLOCK_POPUPS_RATINGS);
        if (on) recordHit(BravePatchFeature.BLOCK_POPUPS_RATINGS.featureId);
        return on;
    }

    public static boolean shouldDropPromoDialog(String tag) {
        if (tag == null || !isBlockPopupsActive()) return false;
        return "OpenYtInBraveDialogFragment".equals(tag) || "BraveAdFreeCalloutDialogFragment".equals(tag);
    }

    public static boolean isSkipFirstRunActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.SKIP_FIRST_RUN);
        if (on) recordHit(BravePatchFeature.SKIP_FIRST_RUN.featureId);
        return on;
    }

    public static boolean isStartupPerfActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.STARTUP_PERF_OPT);
        if (on) recordHit(BravePatchFeature.STARTUP_PERF_OPT.featureId);
        return on;
    }

    public static boolean isStopBackgroundWakeupsActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.STOP_BACKGROUND_WAKEUPS);
        if (on) recordHit(BravePatchFeature.STOP_BACKGROUND_WAKEUPS.featureId);
        return on;
    }

    public static boolean isKeepTabsLoadedActive() {
        boolean on = BraveSettings.isFeatureActive(BravePatchFeature.KEEP_TABS_LOADED);
        if (on) recordHit(BravePatchFeature.KEEP_TABS_LOADED.featureId);
        return on;
    }

    // ── Clean New Tab Page PrefService filter (kveld9 GPL-3.0) ────────────────────────
    public static boolean filterNtpPref(String pref, boolean originalValue) {
        if (pref == null || !BraveSettings.isFeatureActive(BravePatchFeature.CLEAN_NEW_TAB)) {
            return originalValue;
        }
        switch (pref) {
            case "brave.new_tab_page.show_branded_background_image":
            case "brave.new_tab_page.show_sponsored_images":
            case "brave.brave_ads.sponsored.enabled":
            case "brave.new_tab_page.show_stats":
            case "brave.new_tab_page.show_sponsored_sites":
            case "brave.today.enabled":
            case "brave.today.opted_in":
            case "brave.new_tab_page.show_brave_news":
                recordHit(BravePatchFeature.CLEAN_NEW_TAB.featureId);
                return false;
            default:
                return originalValue;
        }
    }

    // ── AMOLED Theme Color Remapper (heval99 GPL-3.0) ─────────────────────────────────
    public static void amoledEnter(Context context) {
        boolean night = false;
        try {
            if (context != null && BraveSettings.isFeatureActive(BravePatchFeature.AMOLED_BLACK_THEME)) {
                int uiMode = context.getResources().getConfiguration().uiMode;
                night = (uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            }
        } catch (Throwable ignored) {
        }
        AMOLED_NIGHT.set(night);
    }

    public static int amoledRemap(int color) {
        try {
            if (!Boolean.TRUE.equals(AMOLED_NIGHT.get())) return color;
            int out = amoledRemapDark(color);
            if (out != color) recordHit(BravePatchFeature.AMOLED_BLACK_THEME.featureId);
            return out;
        } catch (Throwable ignored) {
            return color;
        }
    }

    public static int amoledRemapDark(int color) {
        int alpha = color >>> 24;
        if (alpha != 0xFF) return color;
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        int spread = max - min;
        if (max <= 0x2A && spread <= 16) return 0xFF000000;
        if (max <= 0x3B && spread <= 18) return 0xFF0C0C0E;
        return color;
    }

    // ── Force Max Refresh Rate (heval99 GPL-3.0) ──────────────────────────────────────
    @SuppressWarnings("deprecation")
    public static boolean applyMaxRefreshRate(Window window, List<?> supportedModes) {
        if (!BraveSettings.isFeatureActive(BravePatchFeature.FORCE_MAX_REFRESH_RATE)) return false;
        if (window == null || supportedModes == null || supportedModes.isEmpty()) return false;
        try {
            WindowManager.LayoutParams params = window.getAttributes();
            Display display = null;
            if (Build.VERSION.SDK_INT >= 30) {
                try {
                    display = window.getContext().getDisplay();
                } catch (Throwable ignored) {
                }
            }
            if (display == null) display = window.getWindowManager().getDefaultDisplay();

            int width = 0;
            int height = 0;
            Display.Mode active = display != null ? display.getMode() : null;
            if (active != null) {
                width = active.getPhysicalWidth();
                height = active.getPhysicalHeight();
            }

            int best = 0;
            float bestRate = 0f;
            for (Object item : supportedModes) {
                if (!(item instanceof Display.Mode)) continue;
                Display.Mode mode = (Display.Mode) item;
                if (width > 0 && height > 0) {
                    int w = mode.getPhysicalWidth();
                    int h = mode.getPhysicalHeight();
                    if (!((w == width && h == height) || (w == height && h == width))) continue;
                }
                if (mode.getRefreshRate() > bestRate) {
                    bestRate = mode.getRefreshRate();
                    best = mode.getModeId();
                }
            }
            if (best == 0) return false;
            if (params.preferredDisplayModeId != best) {
                params.preferredDisplayModeId = best;
                window.setAttributes(params);
            }
            recordHit(BravePatchFeature.FORCE_MAX_REFRESH_RATE.featureId);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ── D8-Safe ThreadLocal Prefs Bloat Stripper (zero p0-clobber at return-void) ─────
    public static void rememberPrefsFragment(Object fragment) {
        if (fragment != null) {
            PREFS_FRAGMENT_REF.set(new WeakReference<>(fragment));
        }
    }

    public static void stripRememberedBloatPrefs(String removerMethodName) {
        WeakReference<Object> ref = PREFS_FRAGMENT_REF.get();
        PREFS_FRAGMENT_REF.remove();
        if (ref == null || removerMethodName == null || !isStripMenuBloatActive()) return;
        Object fragment = ref.get();
        if (fragment == null) return;
        try {
            Method m = fragment.getClass().getDeclaredMethod(removerMethodName, String.class);
            m.setAccessible(true);
            for (String key : BLOAT_PREFERENCE_KEYS) {
                try {
                    m.invoke(fragment, key);
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable e) {
            BraveLogger.warn("stripRememberedBloatPrefs fallback", e);
        }
    }

    // ── URL Tracking Parameter Sanitizer (heval99 GPL-3.0 + OAuth preservation) ───────
    public static ClipData sanitizeClip(ClipData clip) {
        if (!BraveSettings.isFeatureActive(BravePatchFeature.STRIP_TRACKING_PARAMS)) return clip;
        try {
            if (clip == null || clip.getItemCount() != 1) return clip;
            ClipData.Item item = clip.getItemAt(0);
            if (item.getUri() != null || item.getIntent() != null) return clip;
            CharSequence text = item.getText();
            if (text == null) return clip;
            String original = text.toString();
            String clean = stripTrackingParams(original);
            if (clean.equals(original)) return clip;
            recordHit(BravePatchFeature.STRIP_TRACKING_PARAMS.featureId);
            ClipDescription desc = clip.getDescription();
            return new ClipData(desc, new ClipData.Item(clean, item.getHtmlText()));
        } catch (Throwable ignored) {
            return clip;
        }
    }

    public static String sanitizeText(String text) {
        if (text == null || !BraveSettings.isFeatureActive(BravePatchFeature.STRIP_TRACKING_PARAMS)) return text;
        String clean = stripTrackingParams(text);
        if (!clean.equals(text)) recordHit(BravePatchFeature.STRIP_TRACKING_PARAMS.featureId);
        return clean;
    }

    public static void sanitizeIntent(Intent intent) {
        if (intent == null || !BraveSettings.isFeatureActive(BravePatchFeature.STRIP_TRACKING_PARAMS)) return;
        try {
            CharSequence text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (text == null) return;
            String original = text.toString();
            String clean = stripTrackingParams(original);
            if (!clean.equals(original)) {
                intent.putExtra(Intent.EXTRA_TEXT, clean);
                recordHit(BravePatchFeature.STRIP_TRACKING_PARAMS.featureId);
            }
        } catch (Throwable ignored) {
        }
    }

    public static String stripTrackingParams(String input) {
        if (input == null || !input.contains("?") || (!input.startsWith("http://") && !input.startsWith("https://"))) {
            return input;
        }
        String lower = input.toLowerCase(Locale.ROOT);
        if (lower.contains("/oauth") || lower.contains("/login") || lower.contains("/signin") || lower.contains("/auth")) {
            return input;
        }
        int hashIdx = input.indexOf('#');
        String fragment = hashIdx >= 0 ? input.substring(hashIdx) : "";
        String withoutFrag = hashIdx >= 0 ? input.substring(0, hashIdx) : input;
        int qIdx = withoutFrag.indexOf('?');
        if (qIdx < 0) return input;
        String base = withoutFrag.substring(0, qIdx);
        String query = withoutFrag.substring(qIdx + 1);
        if (query.isEmpty()) return base + fragment;

        String[] parts = query.split("&");
        for (String part : parts) {
            int eq = part.indexOf('=');
            String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
            if (AUTH_PRESERVE_KEYS.contains(key)) return input;
        }
        StringBuilder kept = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            String key = (eq >= 0 ? part.substring(0, eq) : part).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(key)) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        return kept.length() > 0 ? base + "?" + kept + fragment : base + fragment;
    }

    // ── Close Tab In Group Order (kveld9 GPL-3.0) ─────────────────────────────────────
    public static void preselectPreviousTabInGroup(Object model, List<?> tabsToClose) {
        if (model == null || tabsToClose == null || tabsToClose.size() != 1) return;
        if (!BraveSettings.isFeatureActive(BravePatchFeature.CLOSE_TAB_GROUP_ORDER)) return;
        try {
            ModelMethods mm = getModelMethods(model.getClass());
            if (mm == null) return;
            if (mm.isSessionRestoreInProgress != null && Boolean.TRUE.equals(mm.isSessionRestoreInProgress.invoke(model))) return;
            if (mm.isClosingAllTabs != null && Boolean.TRUE.equals(mm.isClosingAllTabs.invoke(model))) return;

            Object closingTab = tabsToClose.get(0);
            if (closingTab == null) return;
            TabMethods tm = getTabMethods(closingTab.getClass());
            if (tm == null) return;

            int activeIndex = (Integer) mm.indexMethod.invoke(model);
            if (activeIndex < 0) return;
            Object activeTab = mm.getTabAtMethod.invoke(model, activeIndex);
            if (activeTab == null) return;
            int activeId = (Integer) tm.getIdMethod.invoke(activeTab);
            int closingId = (Integer) tm.getIdMethod.invoke(closingTab);
            if (activeId != closingId) return;

            Object groupId = tm.getGroupIdMethod.invoke(closingTab);
            if (groupId == null) return;
            int[] indices = (int[]) mm.getGroupIndicesMethod.invoke(model, groupId);
            if (indices == null || indices.length < 2) return;

            int pos = -1;
            for (int i = 0; i < indices.length; i++) {
                if (indices[i] == activeIndex) {
                    pos = i;
                    break;
                }
            }
            if (pos <= 0) return;
            int prevIndex = indices[pos - 1];
            mm.setIndexMethod.invoke(model, prevIndex);
            recordHit(BravePatchFeature.CLOSE_TAB_GROUP_ORDER.featureId);
        } catch (Throwable ignored) {
        }
    }

    private static ModelMethods getModelMethods(Class<?> modelClass) {
        ModelMethods cached = sModelMethods;
        if (cached != null && cached.modelClass == modelClass) return cached;
        Method isSessionRestore = null, isClosingAll = null, index = null, getTabAt = null, setIndex = null, getGroupIndices = null;
        for (Method m : modelClass.getMethods()) {
            String name = m.getName();
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 0) {
                if ("isSessionRestoreInProgress".equals(name)) isSessionRestore = m;
                else if ("isClosingAllTabs".equals(name)) isClosingAll = m;
                else if ("index".equals(name) && m.getReturnType() == int.class) index = m;
            } else if (params.length == 1) {
                if (params[0] == int.class) {
                    if ("getTabAt".equals(name)) getTabAt = m;
                    else if ("setIndex".equals(name)) setIndex = m;
                } else if ("getTabGroupTabIndices".equals(name) && m.getReturnType() == int[].class) {
                    getGroupIndices = m;
                }
            }
        }
        if (index == null || getTabAt == null || setIndex == null || getGroupIndices == null) return null;
        ModelMethods resolved = new ModelMethods(modelClass, isSessionRestore, isClosingAll, index, getTabAt, setIndex, getGroupIndices);
        sModelMethods = resolved;
        return resolved;
    }

    private static TabMethods getTabMethods(Class<?> tabClass) {
        TabMethods cached = sTabMethods;
        if (cached != null && cached.tabClass == tabClass) return cached;
        Method getId = null, getGroupId = null;
        for (Method m : tabClass.getMethods()) {
            if (m.getParameterTypes().length == 0) {
                if ("getId".equals(m.getName()) && m.getReturnType() == int.class) getId = m;
                else if ("getTabGroupId".equals(m.getName())) getGroupId = m;
            }
        }
        if (getId == null || getGroupId == null) return null;
        TabMethods resolved = new TabMethods(tabClass, getId, getGroupId);
        sTabMethods = resolved;
        return resolved;
    }

    public static String formatHitStats() {
        if (HIT_COUNTS.isEmpty()) {
            return BraveI18n.t("No runtime hook triggers recorded yet.", "Chưa ghi nhận lượt kích hoạt hook nào.");
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HIT_COUNTS.entrySet()) {
            sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        }
        return sb.toString().trim();
    }

    static void resetStatsForTests() {
        HIT_COUNTS.clear();
    }
}
