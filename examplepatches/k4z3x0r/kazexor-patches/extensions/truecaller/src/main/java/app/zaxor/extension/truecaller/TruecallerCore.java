// extensions/truecaller/src/main/java/app/zaxor/extension/truecaller/TruecallerCore.java
// Java / Android API 26+ / Unified Truecaller X0R Feature Enum, FeatureToggle Resolver, Ad/Privacy/UI Hooks & Runtime
// GPL-3.0 credits: heval99/Heval-Morphe-Patches (5b5c0b3), MorpheApp

package app.zaxor.extension.truecaller;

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
import android.widget.FrameLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class TruecallerCore {

    public enum Feature {
        DISABLE_ADS("disable_ads", "tc_disable_ads", true, false,
                "Disable Ads", "Chặn quảng cáo",
                "Hides banner, native, interstitial, Ads V2, and app-open ads via 6 zero-R8 bytecode layers.",
                "Chặn quảng cáo banner, xen kẽ, Ads V2 và quảng cáo mở app qua 6 lớp bytecode sạch."),
        DISABLE_TELEMETRY("disable_telemetry", "tc_disable_telemetry", true, false,
                "Disable Telemetry & Analytics", "Tắt Telemetry & Phân tích",
                "Stops AppStartTracker, CleverTap, AppsFlyer, Firebase Analytics/Crashlytics/Sessions, and heartbeat uploads.",
                "Ngắt AppStartTracker, CleverTap, AppsFlyer, Firebase Analytics/Crashlytics và báo cáo ngầm."),
        DISABLE_CONTACT_UPLOAD("disable_contact_upload", "tc_disable_contact_upload", true, true,
                "Disable Contact Upload", "Chặn tải danh bạ lên máy chủ",
                "Build-time SQL filter blocking automatic phonebook contact discovery uploads.",
                "Bộ lọc SQL khi vá chặn tự động quét và tải danh bạ điện thoại lên máy chủ."),
        DISABLE_NAGS("disable_nags", "tc_disable_nags", true, false,
                "Disable Nags & Surveys", "Tắt biểu ngữ làm phiền & khảo sát",
                "Turns off default-dialer banners, battery optimization nags, rating prompts, and feedback surveys.",
                "Tắt các biểu ngữ nhắc đặt trình gọi mặc định, bỏ tối ưu pin, khảo sát và nhắc đánh giá."),
        DISABLE_AUTO_LAUNCH("disable_auto_launch", "tc_disable_auto_launch", true, false,
                "Disable Passive Auto-Launch", "Tắt tự khởi chạy ngầm",
                "Disables passive background auto-launch feature toggles to save battery.",
                "Tắt cờ tự động khởi chạy nền thụ động giúp tiết kiệm pin."),
        PRIVACY_DEFAULTS("privacy_defaults", "tc_privacy_defaults", true, false,
                "Privacy Defaults & Hide Who Viewed Me", "Mặc định riêng tư & Tắt Ai đã xem tôi",
                "Disables availability broadcasting, Who Viewed Me, Ad Campaign Analytics, and business call opt-ins.",
                "Tắt hiển thị trạng thái rảnh/bận, Ai đã xem tôi và phân tích chiến dịch quảng cáo."),
        HIDE_EXTRA_TABS("hide_extra_tabs", "tc_hide_extra_tabs", false, false,
                "Hide Assistant, Scam Feed & Family Clutter", "Ẩn tab Trợ lý, Tin lừa đảo & Gia đình",
                "Opt-in feature toggle decluttering Assistant, Scam Feed, and Family Protect promos.",
                "Tùy chọn ẩn các mục Trợ lý cuộc gọi, Bảng tin lừa đảo và nút Gia đình."),
        HIDE_PROMOTIONS("hide_promotions", "tc_hide_promotions", true, false,
                "Hide Promotions & Subscription Offers", "Ẩn khuyến mãi & lời mời mua gói",
                "Hides referral banners, promo cards, and Premium upgrade offers without unlocking paid tiers.",
                "Ẩn các thẻ khuyến mãi, mời bạn bè và quảng bá nâng cấp Premium (không bẻ khóa gói trả phí)."),
        HIDE_AFTER_CALL("hide_after_call", "tc_hide_after_call", false, false,
                "Hide After-Call Screen for Contacts", "Ẩn màn hình sau cuộc gọi cho danh bạ",
                "Opt-in toggle disabling full-screen after-call overlays for saved phonebook contacts.",
                "Tùy chọn tắt màn hình thông báo sau cuộc gọi đối với số đã lưu trong danh bạ."),
        CLASSIC_CALL_LOG("classic_call_log", "tc_classic_call_log", false, false,
                "Restore Classic Call Log", "Khôi phục nhật ký cuộc gọi cổ điển",
                "Opt-in toggle disabling the call-log revamp layout.",
                "Tùy chọn quay về giao diện nhật ký cuộc gọi cổ điển gọn gàng."),
        AMOLED_NIGHT_COMFORT("amoled_night_comfort", "tc_amoled_night_comfort", true, false,
                "AMOLED Bars & OLED Night Dimmer", "Thanh AMOLED & Lọc dịu mắt ban đêm",
                "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%).",
                "Áp dụng thanh hệ thống đen tuyệt đối và lớp lọc tông ấm bảo vệ mắt ban đêm (0–65%)."),
        CUSTOM_APP_NAME("custom_app_name", "tc_custom_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to rename the launcher label (e.g. Truecaller X0R).",
                "Đổi tên hiển thị ứng dụng trên màn hình chính khi vá APK."),
        CHANGE_PACKAGE_NAME("change_package_name", "tc_change_package_name", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs Truecaller X0R alongside official Truecaller cleanly.",
                "Đổi mã gói và authority để cài Truecaller X0R song song với bản gốc.");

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

    private static final String PREFS = "zaxor_truecaller_patches";
    private static final String KEY_LANG = "tc_language";
    private static final String KEY_PAUSE = "tc_master_pause";
    private static final String KEY_DIMMER = "tc_dimmer_level";
    private static final String PILL_TAG = "zaxor_tc_pill";
    private static final String DIMMER_TAG = "zaxor_tc_dimmer";

    private static final Set<String> ADS_FALSE_TOGGLES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "featureConfigManagementSystem", "featureEnableOfflineAds", "featureAdsOnOfferHub", "featureInterstitialAd"
    )));
    private static final Set<String> ADS_TRUE_TOGGLES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "featureAdsOptimisationOnListView", "featureAdsRestrictCampaignProcessing"
    )));
    private static final Set<String> TELEMETRY_FALSE_TOGGLES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "featureAppsInstalledHeartbeat", "featureUploadTelecomOperatorNames",
            "featureAppProcessHeartbeatReporter", "featureCleverTapNotificationsTracking"
    )));
    private static final Set<String> NAG_FALSE_TOGGLES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "featureDefaultDialerInterstitial", "featureDefaultDialerPermanentSpace",
            "featureNotificationsPermissionBanner", "featureDOOABanner", "featureDisableBatteryOptimizationBanner",
            "featurePeriodicallyCheckPermissions", "featureRatingsAndReviewsSurveys",
            "featureBlockSurveyFlow", "featureFeedbackSurvey", "featureInvalidProfileNotification"
    )));
    private static final Set<String> PROMO_FALSE_TOGGLES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "featurePersonalSafetyPromo", "featureAcsWhoViewedMeBanner", "featureReferralNavDrawer",
            "featureRedeemPromo", "featureGoldPremiumGift", "featureVerifiedBusinessAwareness",
            "featureBizPriorityCallAwareness"
    )));

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, String> DEFAULTS = new ConcurrentHashMap<>();
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile WeakReference<Activity> topAct = new WeakReference<>(null);

    private TruecallerCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        try {
            Context app = ctx.getApplicationContext();
            Context t = app != null ? app : ctx;
            if (prefs == null) {
                synchronized (TruecallerCore.class) {
                    if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                }
            }
        } catch (Throwable ignored) {}
    }

    static void clearForTests() { APPLIED.clear(); DEFAULTS.clear(); HITS.clear(); prefs = null; }

    public static void onHostActivityCreate(Activity activity) {
        if (activity == null) return;
        init(activity);
        Application app = activity.getApplication();
        if (app != null && INIT.compareAndSet(false, true)) {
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
        topAct = new WeakReference<>(activity);
        handleDeepLink(activity, activity.getIntent());
    }

    public static void onActivityNewIntent(Activity a, Intent i) { handleDeepLink(a, i); }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof TruecallerSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-truecaller".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, TruecallerSettingsActivity.class);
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

    public static boolean isActive(Feature f) { return f != null && isApplied(f) && !isMasterPaused() && isToggledOn(f); }
    public static void setEnabled(Feature f, boolean on) { SharedPreferences p = prefs; if (f != null && p != null) p.edit().putBoolean(f.prefKey, on).commit(); }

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

    // ---- Runtime FeatureToggle & Ad/Telemetry Bridge Hooks ----

    /** Returns -1 = stock, 0 = force false, 1 = force true. */
    public static int resolveFeatureToggle(String key) {
        if (key == null || isMasterPaused()) return -1;
        if (isActive(Feature.DISABLE_ADS)) {
            if (ADS_FALSE_TOGGLES.contains(key)) { hit(Feature.DISABLE_ADS.featureId); return 0; }
            if (ADS_TRUE_TOGGLES.contains(key)) { hit(Feature.DISABLE_ADS.featureId); return 1; }
        }
        if (TELEMETRY_FALSE_TOGGLES.contains(key) && isActive(Feature.DISABLE_TELEMETRY)) {
            hit(Feature.DISABLE_TELEMETRY.featureId);
            return 0;
        }
        if (("featureCallAssistantNumberSync".equals(key) || "featureContactEditorNameSuggestion".equals(key))
                && isActive(Feature.DISABLE_CONTACT_UPLOAD)) {
            hit(Feature.DISABLE_CONTACT_UPLOAD.featureId);
            return 0;
        }
        if (NAG_FALSE_TOGGLES.contains(key) && isActive(Feature.DISABLE_NAGS)) {
            hit(Feature.DISABLE_NAGS.featureId);
            return 0;
        }
        if ("featureAutoAppLaunchPassive".equals(key) && isActive(Feature.DISABLE_AUTO_LAUNCH)) {
            hit(Feature.DISABLE_AUTO_LAUNCH.featureId);
            return 0;
        }
        if ("featureWhoViewedMe".equals(key) && isActive(Feature.PRIVACY_DEFAULTS)) {
            hit(Feature.PRIVACY_DEFAULTS.featureId);
            return 0;
        }
        if (("featureCallAssistant".equals(key) || "featureScamFeed".equals(key) || "featureFamilyProtect".equals(key))
                && isActive(Feature.HIDE_EXTRA_TABS)) {
            hit(Feature.HIDE_EXTRA_TABS.featureId);
            return 0;
        }
        if (isActive(Feature.HIDE_PROMOTIONS)) {
            if (PROMO_FALSE_TOGGLES.contains(key)) { hit(Feature.HIDE_PROMOTIONS.featureId); return 0; }
            if ("DisableWVMNotifications_65487".equals(key)) { hit(Feature.HIDE_PROMOTIONS.featureId); return 1; }
        }
        if (("featureShowACSAllIncoming".equals(key) || "featureShowACSAllOutgoing".equals(key))
                && isActive(Feature.HIDE_AFTER_CALL)) {
            hit(Feature.HIDE_AFTER_CALL.featureId);
            return 0;
        }
        if ("featureCallLogRevamp".equals(key) && isActive(Feature.CLASSIC_CALL_LOG)) {
            hit(Feature.CLASSIC_CALL_LOG.featureId);
            return 0;
        }
        return -1;
    }

    public static boolean isDisableAdsActive() {
        boolean on = isActive(Feature.DISABLE_ADS);
        if (on) hit(Feature.DISABLE_ADS.featureId);
        return on;
    }

    public static boolean isDisableTelemetryActive() {
        boolean on = isActive(Feature.DISABLE_TELEMETRY);
        if (on) hit(Feature.DISABLE_TELEMETRY.featureId);
        return on;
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

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-truecaller-v1");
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
            if (!"zaxor-truecaller-v1".equals(root.optString("schema"))) return false;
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

    public static void applyWindow(Activity a) {
        if (a == null || a.isFinishing() || a.isDestroyed()) return;
        Window w = a.getWindow();
        if (w == null) return;
        if (isActive(Feature.AMOLED_NIGHT_COMFORT) && !(a instanceof TruecallerSettingsActivity)) {
            try { if (Build.VERSION.SDK_INT < 35) w.setNavigationBarColor(Color.BLACK); } catch (Throwable ignored) {}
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
        if (!(a instanceof TruecallerSettingsActivity) && a.getClass().getName().endsWith("TruecallerInit")) {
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
                        new int[]{Color.parseColor("#E60087FF"), Color.parseColor("#E6005CC8")});
                bg.setCornerRadius(dp(a, 16));
                pill.setBackground(bg);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.TOP | Gravity.END;
                lp.topMargin = dp(a, 44);
                lp.rightMargin = dp(a, 56);
                pill.setOnClickListener(v -> openSettingsHub(a));
                decor.addView(pill, lp);
            }
        }
    }

    private static int dp(Context ctx, int d) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, d, ctx.getResources().getDisplayMetrics()));
    }
}
