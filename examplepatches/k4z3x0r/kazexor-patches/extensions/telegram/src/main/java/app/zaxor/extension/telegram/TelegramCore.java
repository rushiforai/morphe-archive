// extensions/telegram/src/main/java/app/zaxor/extension/telegram/TelegramCore.java
// Java / Android API 26+ / Unified Telegram X0R Feature Enum, Settings, MTProto Request Filter, ClearURLs & Runtime
// GPL-3.0 credits: SysAdminDoc/HushTelegram (a70d789), rahul9999xda/morphe-patches (4ea0dfe), MorpheApp

package app.zaxor.extension.telegram;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class TelegramCore {

    public enum Feature {
        HIDE_ADS("hide_ads", "tg_hide_ads", true, false,
                "Hide Ads", "Chặn quảng cáo",
                "Blocks sponsored channel messages, video player ads, and sponsored search peers without fetching or reporting ad views.",
                "Chặn tin nhắn tài trợ trong kênh, quảng cáo trình phát video và tài khoản tài trợ khi tìm kiếm."),
        HIDE_SPONSORED_PROXY("hide_sponsored_proxy", "tg_hide_sponsored_proxy", true, false,
                "Hide Sponsored Proxy Promotions", "Ẩn kênh quảng cáo Proxy",
                "Drops sponsored proxy promo banners returned by proxy promotion fetches.",
                "Chặn banner kênh tài trợ đi kèm khi sử dụng kết nối proxy."),
        DISABLE_ANALYTICS("disable_analytics", "tg_disable_analytics", true, false,
                "Disable Analytics & Telemetry", "Tắt phân tích & Telemetry",
                "Stops channel scroll read-metrics batches, Premium promo tap telemetry, dual-camera device telemetry, and Firebase Analytics.",
                "Chặn báo cáo thời gian đọc kênh, telemetry bấm màn hình Premium, báo cáo camera và Firebase Analytics."),
        HIDE_COMMERCE_UPSELLS("hide_commerce_upsells", "tg_hide_commerce_upsells", true, false,
                "Hide Premium, Gifts & Stars Upsells", "Ẩn quảng bá Premium, Quà & Stars",
                "Suppresses promotional Premium/Stars upsell fetches and sales prompts without unlocking any paid tier.",
                "Ẩn các lời mời nâng cấp Premium, Stars và quà tặng gây rối mắt (không bẻ khóa gói trả phí)."),
        HIDE_RECOMMENDATIONS("hide_recommendations", "tg_hide_recommendations", true, false,
                "Hide Similar Channels & Bot Recommendations", "Ẩn gợi ý kênh & bot tương tự",
                "Drops similar channel and similar bot recommendation fetches to keep feeds focused.",
                "Chặn tải danh sách kênh tương tự và bot gợi ý giúp giao diện gọn gàng hơn."),
        HIDE_STORIES("hide_stories", "tg_hide_stories", false, false,
                "Hide Stories Requests", "Ẩn tải Tin (Stories)",
                "Opt-in toggle that stops background Stories feed fetches when you prefer a classic chat list.",
                "Tùy chọn tắt tải bảng Tin (Stories) nền để giữ danh sách trò chuyện cổ điển."),
        DISABLE_UPDATE_PROMPTS("disable_update_prompts", "tg_disable_update_prompts", true, false,
                "Disable Auto-Update Prompts", "Tắt nhắc cập nhật ứng dụng",
                "Drops in-app update availability checks so patched builds stay interruption-free.",
                "Chặn yêu cầu kiểm tra bản cập nhật trong ứng dụng giúp bản vá không bị làm phiền."),
        STRIP_LINK_TRACKING("strip_link_tracking", "tg_strip_link_tracking", true, false,
                "Strip Link Tracking (ClearURLs)", "Làm sạch tham số theo dõi liên kết",
                "Removes UTM, fbclid, gclid, igsh, si, and referral tracking query parameters from links.",
                "Tự động gỡ các tham số theo dõi như utm_*, fbclid, gclid, igsh, si khỏi đường dẫn."),
        EXACT_NUMBERS("exact_numbers", "tg_exact_numbers", true, false,
                "Exact Numbers", "Hiển thị số liệu chính xác",
                "Shows exact unrounded subscriber and view counts instead of abbreviated K/M counters.",
                "Hiển thị chính xác số lượng thành viên và lượt xem thay vì làm tròn K/M."),
        PRIVACY_SCREEN_CURTAIN("privacy_screen_curtain", "tg_privacy_curtain", false, false,
                "Recents Privacy Curtain (FLAG_SECURE)", "Màn che bảo mật khi chuyển ứng dụng",
                "Opt-in FLAG_SECURE screen curtain hiding Telegram chat previews in Android Recents and screen shares.",
                "Tùy chọn bật lớp che bảo mật giúp ẩn nội dung trò chuyện trong đa nhiệm và chia sẻ màn hình."),
        AMOLED_NIGHT_COMFORT("amoled_night_comfort", "tg_amoled_night_comfort", true, false,
                "AMOLED Bars & OLED Night Dimmer", "Thanh AMOLED & Lọc dịu mắt ban đêm",
                "Applies true black system bars and an adjustable warm amber eye-protection overlay (0–65%).",
                "Áp dụng thanh hệ thống đen tuyệt đối và lớp lọc tông ấm bảo vệ mắt ban đêm (0–65%)."),
        KEEP_SCREEN_AWAKE("keep_screen_awake", "tg_keep_screen_awake", false, false,
                "Keep Screen Awake", "Giữ màn hình luôn sáng",
                "Opt-in toggle preventing the display from dimming while reading long channels or chats.",
                "Tùy chọn giữ màn hình luôn sáng khi đọc kênh hoặc trò chuyện dài."),
        DOUBLE_BACK_EXIT("double_back_exit", "tg_double_back_exit", false, false,
                "Double-Back to Exit", "Nhấn Quay lại 2 lần để thoát",
                "Opt-in accidental exit confirmation when pressing back from the home chat list.",
                "Tùy chọn yêu cầu nhấn nút Quay lại hai lần để tránh thoát nhầm ứng dụng."),
        CUSTOM_APP_NAME("custom_app_name", "tg_custom_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to customize the launcher display name (e.g. Telegram X0R).",
                "Tùy chọn đổi tên hiển thị ứng dụng trên màn hình chính khi vá APK."),
        CHANGE_PACKAGE_NAME("change_package_name", "tg_change_package_name", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs Telegram X0R alongside official Telegram or Telegram Web by rewriting package and authorities.",
                "Đổi mã gói và authority để cài Telegram X0R song song với bản Telegram gốc.");

        public final String featureId;
        public final String prefKey;
        public final boolean defaultEnabled;
        public final boolean buildTimeOnly;
        public final String titleEn, titleVi, descEn, descVi;

        Feature(String id, String key, boolean def, boolean bt, String te, String tv, String de, String dv) {
            this.featureId = id;
            this.prefKey = key;
            this.defaultEnabled = def;
            this.buildTimeOnly = bt;
            this.titleEn = te;
            this.titleVi = tv;
            this.descEn = de;
            this.descVi = dv;
        }

        public String title() { return t(titleEn, titleVi); }
        public String desc() { return t(descEn, descVi); }
    }

    private static final String PREFS = "zaxor_telegram_patches";
    private static final String KEY_LANG = "tg_language";
    private static final String KEY_PAUSE = "tg_master_pause";
    private static final String KEY_DIMMER = "tg_dimmer_level";
    private static final String PILL_TAG = "zaxor_tg_pill";
    private static final String DIMMER_TAG = "zaxor_tg_dimmer";

    private static final Set<String> AD_REQUESTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "org.telegram.tgnet.TLRPC$TL_messages_getSponsoredMessages",
            "org.telegram.tgnet.TLRPC$TL_channels_getSponsoredMessages",
            "org.telegram.tgnet.TLRPC$TL_contacts_getSponsoredPeers",
            "org.telegram.tgnet.TLRPC$TL_messages_viewSponsoredMessage",
            "org.telegram.tgnet.TLRPC$TL_messages_clickSponsoredMessage",
            "org.telegram.tgnet.TLRPC$TL_messages_reportSponsoredMessage",
            "org.telegram.tgnet.TLRPC$TL_channels_viewSponsoredMessage",
            "org.telegram.tgnet.TLRPC$TL_channels_clickSponsoredMessage"
    )));

    private static final Set<String> PROXY_PROMO_REQUESTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "org.telegram.tgnet.TLRPC$TL_help_getPromoData",
            "org.telegram.tgnet.TLRPC$TL_help_hidePromoData"
    )));

    private static final Set<String> TELEMETRY_APP_LOG_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "premium.promo_screen_show",
            "premium.promo_screen_tap",
            "premium.promo_screen_accept",
            "premium.promo_screen_fail",
            "android_dual_camera"
    )));

    private static final Set<String> COMMERCE_PROMO_REQUESTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "org.telegram.tgnet.TLRPC$TL_help_getPremiumPromo",
            "org.telegram.tgnet.tl.TL_stars$TL_payments_getStarsStatus"
    )));

    private static final Set<String> RECOMMENDATION_REQUESTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "org.telegram.tgnet.TLRPC$TL_channels_getChannelRecommendations",
            "org.telegram.tgnet.tl.TL_bots$getBotRecommendations"
    )));

    private static final Set<String> STORIES_REQUESTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "org.telegram.tgnet.tl.TL_stories$TL_stories_getAllStories"
    )));

    private static final Set<String> UPDATE_REQUESTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "org.telegram.tgnet.TLRPC$TL_help_getAppUpdate"
    )));

    private static final Set<String> TRACKING_PARAMS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id", "utm_name",
            "fbclid", "gclid", "dclid", "msclkid", "yclid", "twclid", "ttclid", "igshid", "igsh",
            "si", "ref_src", "ref_url", "feature", "pp", "share_id", "share_link_id",
            "spm", "scm", "_hsenc", "_hsmi", "mc_cid", "mc_eid", "mkt_tok"
    )));

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);
    private static volatile long lastBackPressMs = 0L;

    private TelegramCore() {}

    public static void markApplied(String id) {
        if (id != null && !id.isEmpty()) APPLIED.add(id);
    }

    public static void applyPatchDefault(String kv) {
        if (kv == null) return;
        int i = kv.indexOf('=');
        if (i > 0) DEFAULTS.put(kv.substring(0, i).trim(), kv.substring(i + 1).trim());
    }

    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            Context target = app != null ? app : ctx;
            if (prefs == null) {
                synchronized (TelegramCore.class) {
                    if (prefs == null) prefs = target.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                }
            }
        } catch (Throwable ignored) {}
    }

    static void initForTests(SharedPreferences p) { prefs = p; }
    static void clearForTests() { APPLIED.clear(); DEFAULTS.clear(); HITS.clear(); prefs = null; lastBackPressMs = 0L; }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INIT.compareAndSet(false, true)) return;
        init(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { init(a); handleDeepLink(a, a.getIntent()); }
            @Override public void onActivityStarted(Activity a) { topAct = new WeakReference<>(a); applyWindow(a); }
            @Override public void onActivityResumed(Activity a) { topAct = new WeakReference<>(a); applyWindow(a); }
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) { if (topAct.get() == a) topAct = new WeakReference<>(null); }
        });
    }

    public static void onActivityNewIntent(Activity a, Intent i) { handleDeepLink(a, i); }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof TelegramSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-telegram".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, TelegramSettingsActivity.class);
            if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable ignored) {}
    }

    public static String getLanguage() {
        SharedPreferences p = prefs;
        String def = DEFAULTS.getOrDefault(KEY_LANG, "auto");
        return p == null ? def : p.getString(KEY_LANG, def);
    }

    public static void setLanguage(String lang) {
        String c = AuroraI18n.normalizeMode(lang);
        AuroraI18n.syncActiveLanguageMode(c);
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LANG, c).commit();
    }

    public static boolean isVi() { String l = getLanguage(); AuroraI18n.syncActiveLanguageMode(l); return AuroraI18n.isVietnamese(l); }
    public static String t(String en, String vi) { String l = getLanguage(); AuroraI18n.syncActiveLanguageMode(l); return AuroraI18n.selectEnViOrTr(l, en, vi); }

    public static boolean isMasterPaused() { SharedPreferences p = prefs; return p != null && p.getBoolean(KEY_PAUSE, false); }
    public static void setMasterPaused(boolean v) { SharedPreferences p = prefs; if (p != null) p.edit().putBoolean(KEY_PAUSE, v).commit(); }

    public static boolean isToggledOn(Feature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        return p == null ? f.defaultEnabled : (p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled);
    }

    public static boolean isActive(Feature f) {
        return f != null && isApplied(f) && !isMasterPaused() && isToggledOn(f);
    }

    public static void setEnabled(Feature f, boolean on) {
        SharedPreferences p = prefs;
        if (f != null && p != null) p.edit().putBoolean(f.prefKey, on).commit();
    }

    public static int getActiveCount() {
        int c = 0;
        for (Feature f : Feature.values()) {
            if (!isApplied(f)) continue;
            if (f.buildTimeOnly || isActive(f)) c++;
        }
        return c;
    }

    public static int getDimmerLevel() { SharedPreferences p = prefs; return p == null ? 0 : Math.max(0, Math.min(65, p.getInt(KEY_DIMMER, 0))); }
    public static void setDimmerLevel(int lvl) { SharedPreferences p = prefs; if (p != null) p.edit().putInt(KEY_DIMMER, Math.max(0, Math.min(65, lvl))).apply(); }

    // ---- Runtime DEX Bridge Hooks ----

    public static boolean isHideAdsActive() {
        boolean on = isActive(Feature.HIDE_ADS);
        if (on) hit(Feature.HIDE_ADS.featureId);
        return on;
    }

    public static boolean isDisableAnalyticsActive() {
        boolean on = isActive(Feature.DISABLE_ANALYTICS);
        if (on) hit(Feature.DISABLE_ANALYTICS.featureId);
        return on;
    }

    public static boolean isExactNumbersActive() {
        boolean on = isActive(Feature.EXACT_NUMBERS);
        if (on) hit(Feature.EXACT_NUMBERS.featureId);
        return on;
    }

    public static String formatExactNumber(int number) {
        hit(Feature.EXACT_NUMBERS.featureId);
        return String.format(Locale.US, "%,d", number);
    }

    public static String formatExactNumber(int number, int[] rounded) {
        if (rounded != null && rounded.length > 0) {
            rounded[0] = number;
        }
        return formatExactNumber(number);
    }

    /**
     * Universal ConnectionsManager.sendRequestInternal(TLObject, RequestDelegate, ...) gate.
     * Drops only explicitly verified policy-clean ad, promo, telemetry, update, and opt-in declutter TL requests.
     */
    public static boolean shouldDropRequest(Object request, Object callback) {
        if (request == null || isMasterPaused()) return false;
        try {
            String cls = request.getClass().getName();
            return shouldDropRequestClassName(cls, request);
        } catch (Throwable ignored) {
            return false;
        }
    }

    static boolean shouldDropRequestClassName(String cls, Object request) {
        if (cls == null || cls.isEmpty()) return false;
        if (AD_REQUESTS.contains(cls) && isActive(Feature.HIDE_ADS)) {
            hit(Feature.HIDE_ADS.featureId);
            return true;
        }
        if (PROXY_PROMO_REQUESTS.contains(cls) && isActive(Feature.HIDE_SPONSORED_PROXY)) {
            hit(Feature.HIDE_SPONSORED_PROXY.featureId);
            return true;
        }
        if ("org.telegram.tgnet.TLRPC$TL_messages_reportReadMetrics".equals(cls) && isActive(Feature.DISABLE_ANALYTICS)) {
            hit(Feature.DISABLE_ANALYTICS.featureId);
            return true;
        }
        if ("org.telegram.tgnet.TLRPC$TL_help_saveAppLog".equals(cls) && isActive(Feature.DISABLE_ANALYTICS)) {
            if (isTelemetryAppLogBatch(request)) {
                hit(Feature.DISABLE_ANALYTICS.featureId);
                return true;
            }
            return false;
        }
        if (COMMERCE_PROMO_REQUESTS.contains(cls) && isActive(Feature.HIDE_COMMERCE_UPSELLS)) {
            hit(Feature.HIDE_COMMERCE_UPSELLS.featureId);
            return true;
        }
        if (RECOMMENDATION_REQUESTS.contains(cls) && isActive(Feature.HIDE_RECOMMENDATIONS)) {
            hit(Feature.HIDE_RECOMMENDATIONS.featureId);
            return true;
        }
        if (STORIES_REQUESTS.contains(cls) && isActive(Feature.HIDE_STORIES)) {
            hit(Feature.HIDE_STORIES.featureId);
            return true;
        }
        if (UPDATE_REQUESTS.contains(cls) && isActive(Feature.DISABLE_UPDATE_PROMPTS)) {
            hit(Feature.DISABLE_UPDATE_PROMPTS.featureId);
            return true;
        }
        return false;
    }

    private static boolean isTelemetryAppLogBatch(Object request) {
        if (request == null) return false;
        try {
            Field eventsField = request.getClass().getField("events");
            Object val = eventsField.get(request);
            if (!(val instanceof List)) return false;
            List<?> events = (List<?>) val;
            if (events.isEmpty()) return false;
            for (Object ev : events) {
                if (ev == null) return false;
                Field typeField = ev.getClass().getField("type");
                Object typeObj = typeField.get(ev);
                if (!(typeObj instanceof String) || !TELEMETRY_APP_LOG_TYPES.contains(typeObj)) {
                    return false;
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String cleanUrl(String url) {
        if (url == null || url.length() > 4096 || !isActive(Feature.STRIP_LINK_TRACKING)) return url;
        String lower = url.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return url;
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int hIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hIdx < 0 ? url.substring(qIdx + 1) : url.substring(qIdx + 1, hIdx);
        String frag = hIdx < 0 ? "" : url.substring(hIdx);
        if (query.isEmpty()) return url;
        StringBuilder kept = new StringBuilder();
        boolean removed = false;
        for (String part : query.split("&", -1)) {
            if (part.isEmpty()) continue;
            int eq = part.indexOf('=');
            String key = (eq < 0 ? part : part.substring(0, eq)).toLowerCase(Locale.ROOT);
            if (key.startsWith("utm_") || TRACKING_PARAMS.contains(key)) {
                removed = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        if (!removed) return url;
        hit(Feature.STRIP_LINK_TRACKING.featureId);
        return base + (kept.length() > 0 ? "?" + kept : "") + frag;
    }

    public static boolean shouldInterceptBackPress(Activity a) {
        if (a == null || !isActive(Feature.DOUBLE_BACK_EXIT)) return false;
        // Telegram LaunchActivity hosts a single-Activity fragment stack; only intercept at root.
        try {
            java.lang.reflect.Field f = a.getClass().getDeclaredField("actionBarLayout");
            f.setAccessible(true);
            Object layout = f.get(a);
            if (layout != null) {
                java.lang.reflect.Method gm = layout.getClass().getMethod("getFragmentStack");
                Object stack = gm.invoke(layout);
                if (stack instanceof java.util.List && ((java.util.List<?>) stack).size() > 1) {
                    return false;
                }
            }
        } catch (Throwable ignored) {}
        long now = System.currentTimeMillis();
        if (now - lastBackPressMs < 2000L) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        hit(Feature.DOUBLE_BACK_EXIT.featureId);
        try {
            Toast.makeText(a, t("Press back again to exit Telegram X0R", "Nhấn quay lại lần nữa để thoát Telegram X0R"), Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
        return true;
    }

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-telegram-v1");
            root.put(KEY_LANG, getLanguage());
            root.put(KEY_DIMMER, getDimmerLevel());
            JSONObject f = new JSONObject();
            for (Feature feat : Feature.values()) if (!feat.buildTimeOnly) f.put(feat.prefKey, isToggledOn(feat));
            root.put("features", f);
            return root.toString(2);
        } catch (Throwable e) { return "{}"; }
    }

    public static boolean importJson(String raw) {
        if (raw == null || raw.length() > 65536) return false;
        try {
            JSONObject root = new JSONObject(raw);
            if (!"zaxor-telegram-v1".equals(root.optString("schema"))) return false;
            SharedPreferences p = prefs;
            if (p != null) {
                SharedPreferences.Editor ed = p.edit();
                JSONObject f = root.optJSONObject("features");
                if (f != null) {
                    Set<String> allowed = new HashSet<>();
                    for (Feature feat : Feature.values()) if (!feat.buildTimeOnly) allowed.add(feat.prefKey);
                    Iterator<String> it = f.keys();
                    while (it.hasNext()) {
                        String k = it.next();
                        if (allowed.contains(k) && f.opt(k) instanceof Boolean) ed.putBoolean(k, (Boolean) f.opt(k));
                    }
                }
                ed.commit();
            }
            return true;
        } catch (Throwable e) { return false; }
    }

    private static void hit(String id) { HITS.computeIfAbsent(id, k -> new AtomicInteger(0)).incrementAndGet(); }
    public static int getHitCount(String id) { AtomicInteger a = HITS.get(id); return a == null ? 0 : a.get(); }

    public static String formatHits() {
        if (HITS.isEmpty()) return t("No runtime hooks fired yet.", "Chưa ghi nhận lượt hook nào.");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HITS.entrySet()) {
            sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        }
        return sb.toString().trim();
    }

    private static final Set<Window> OWNED_WAKE_WINDOWS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
    private static final Set<Window> OWNED_SECURE_WINDOWS =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    public static void applyWindow(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        Window w = a.getWindow();
        if (w == null) return;
        if (isActive(Feature.KEEP_SCREEN_AWAKE)) {
            if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                OWNED_WAKE_WINDOWS.add(w);
            }
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else if (OWNED_WAKE_WINDOWS.remove(w)) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        if (isActive(Feature.PRIVACY_SCREEN_CURTAIN)) {
            if ((w.getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                OWNED_SECURE_WINDOWS.add(w);
            }
            w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        } else if (OWNED_SECURE_WINDOWS.remove(w)) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        if (isActive(Feature.AMOLED_NIGHT_COMFORT) && !(a instanceof TelegramSettingsActivity)) {
            try {
                if (Build.VERSION.SDK_INT < 35) {
                    w.setNavigationBarColor(Color.BLACK);
                }
            } catch (Throwable ignored) {}
        }
        ViewGroup decor = (ViewGroup) w.getDecorView();
        if (decor == null) return;
        int lvl = isActive(Feature.AMOLED_NIGHT_COMFORT) ? getDimmerLevel() : 0;
        View ex = decor.findViewWithTag(DIMMER_TAG);
        if (lvl <= 0) {
            if (ex != null) decor.removeView(ex);
        } else {
            int scrim = Color.argb(Math.round((lvl / 100f) * 255f), 28, 16, 4);
            if (ex == null) {
                View ov = new View(a);
                ov.setTag(DIMMER_TAG);
                ov.setClickable(false);
                ov.setFocusable(false);
                ov.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                ov.setBackgroundColor(scrim);
                decor.addView(ov, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                ex.setBackgroundColor(scrim);
                ex.bringToFront();
            }
        }
        if (!(a instanceof TelegramSettingsActivity) && a.getClass().getName().endsWith("LaunchActivity")) {
            if (decor.findViewWithTag(PILL_TAG) == null) {
                TextView pill = new TextView(a);
                pill.setTag(PILL_TAG);
                pill.setText("X0R");
                pill.setTextColor(Color.WHITE);
                pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
                pill.setGravity(Gravity.CENTER);
                int padH = dp(a, 10), padV = dp(a, 5);
                pill.setPadding(padH, padV, padH, padV);
                GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{Color.parseColor("#E62AABEE"), Color.parseColor("#E6229ED9")});
                bg.setCornerRadius(dp(a, 16));
                pill.setBackground(bg);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = dp(a, 44);
                lp.rightMargin = dp(a, 58);
                pill.setOnClickListener(v -> openSettingsHub(a));
                decor.addView(pill, lp);
            }
        }
    }

    private static int dp(Context ctx, int d) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, d, ctx.getResources().getDisplayMetrics()));
    }
}
