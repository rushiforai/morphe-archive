// extensions/youtubetv/src/main/java/app/zaxor/extension/youtubetv/YouTubeTvCore.java
// Java / Android API 26+ / Unified YouTube for Android TV X0R Core, Cobalt JS Bridge, PiP & Runtime
// GPL-3.0 credits: BIRDY141/Birdy-Patches, KyVexo/farotv-patches, ajstrick81/morphe-androidtv-patches, ysamjo/morphe-patches

package app.zaxor.extension.youtubetv;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.app.PictureInPictureParams;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.util.Rational;
import android.widget.Toast;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import app.zaxor.aurora.AuroraI18n;

@SuppressWarnings("unused")
public final class YouTubeTvCore {

    public enum Feature {
        AD_BLOCK_SCRIPTS("ad_block_scripts", "yttv_ad_block", true, false,
                "Skip Video & Banner Ads (Cobalt JS)", "Chặn quảng cáo TV (Cobalt JS)",
                "Injects Cobalt WebContents ad-stripping script removing adPlacements, playerAds, and adSlots cleanly.",
                "Tiêm kịch bản Cobalt lọc sạch adPlacements, playerAds và quảng cáo trên YouTube TV."),
        SPONSORBLOCK_TV("sponsorblock_tv", "yttv_sponsorblock", true, false,
                "SponsorBlock Auto-Skip", "Tự động bỏ qua SponsorBlock",
                "Automatically skips sponsored segments and self-promo intros inside the YouTube TV player.",
                "Tự động lướt qua đoạn tài trợ và giới thiệu quảng cáo trong trình phát TV."),
        HIDE_SHORTS_SHELF("hide_shorts_shelf", "yttv_hide_shorts", true, false,
                "Hide Shorts Shelf", "Ẩn kệ video ngắn Shorts",
                "Removes Shorts carousels and Shorts shelves from TV browse feeds.",
                "Ẩn toàn bộ hàng video ngắn Shorts trên giao diện TV."),
        BACKGROUND_PLAY("background_play", "yttv_bg_play", true, false,
                "Background Audio Playback", "Phát âm thanh nền",
                "Keeps TV audio playing when switching away to another Android TV app.",
                "Giữ âm thanh phát liên tục khi chuyển sang ứng dụng khác trên Android TV."),
        PICTURE_IN_PICTURE("picture_in_picture", "yttv_pip", true, false,
                "Picture-in-Picture Mode", "Chế độ Hình trong Hình (PiP)",
                "Enables Android TV Picture-in-Picture when pressing Home during active video playback.",
                "Bật cửa sổ thu nhỏ Hình trong Hình khi nhấn Home lúc đang xem video."),
        FIX_VOLUME_KEYS("fix_volume_keys", "yttv_fix_volume", true, false,
                "Fix Volume Keys", "Sửa phím tăng/giảm âm lượng",
                "Routes remote volume up/down/mute keys directly to Android instead of Cobalt IME.",
                "Trả quyền xử lý phím âm lượng remote về hệ điều hành Android thay vì Cobalt IME."),
        DISABLE_START_ON_BOOT("disable_start_on_boot", "yttv_no_boot", true, true,
                "Disable Start on Boot", "Chặn tự chạy khi mở TV",
                "Strips BOOT_COMPLETED receivers so YouTube TV stays closed until launched.",
                "Gỡ bộ nhận BOOT_COMPLETED giúp TV khởi động nhanh, tiết kiệm RAM."),
        DIAGNOSTICS_OVERLAY("diagnostics_overlay", "yttv_diagnostics", false, false,
                "Performance Diagnostics HUD", "Bảng đo hiệu năng TV",
                "Optional FPS / JS bridge diagnostic banner inside the Cobalt web player.",
                "Hiển thị thông số FPS và trạng thái cầu nối JS trên trình phát Cobalt."),
        GMSCORE_SUPPORT("gmscore_support", "yttv_gmscore", false, true,
                "GmsCore Support (MicroG)", "Hỗ trợ GmsCore (MicroG)",
                "Opt-in package and authority rewrite for MicroG-RE / GmsCore sign-in.",
                "Tùy chọn chuyển hướng sang MicroG-RE / GmsCore để đăng nhập tài khoản Google."),
        CUSTOM_APP_NAME("custom_app_name", "yttv_app_name", false, true,
                "Custom App Name", "Đổi tên ứng dụng",
                "Build-time manifest option to rename YouTube for Android TV.",
                "Đổi tên hiển thị ứng dụng trên màn hình chính Android TV."),
        CHANGE_PACKAGE_NAME("change_package_name", "yttv_clone_pkg", false, true,
                "Side-by-Side Clone Package", "Cài song song (Đổi Package Name)",
                "Installs YouTube TV X0R alongside official YouTube for Android TV.",
                "Đổi mã gói cài đặt song song với bản YouTube TV gốc."),
        OLED_BURNIN_PIXEL_SHIFT("oled_burnin_pixel_shift", "yttv_oled_burnin_pixel_shift", true, false,
                "OLED Burn-In Pixel Shift", "Dịch điểm ảnh chống lưu ảnh OLED",
                "Subtle periodic 2px orbital shift of static Cobalt HUD overlays to protect OLED TV panels.",
                "Dịch chuyển nhẹ 2px theo chu kỳ các thành phần tĩnh Cobalt giúp bảo vệ tấm nền TV OLED."),
        NIGHT_AUDIO_DYNAMIC_COMPRESS("night_audio_dynamic_compress", "yttv_night_audio_dynamic_compress", true, false,
                "Night Audio Dynamic Compressor", "Nén dải động âm thanh ban đêm",
                "Balances loud peaks and quiet dialogue via Web Audio dynamic compression for late-night viewing.",
                "Cân bằng tiếng nổ lớn và lời thoại nhỏ bằng bộ nén Web Audio cho trải nghiệm xem đêm êm tai."),
        DPAD_FAST_SEEK_MULTIPLIER("dpad_fast_seek_multiplier", "yttv_dpad_fast_seek_multiplier", true, false,
                "D-Pad Fast Seek Multiplier", "Tăng tốc tua nhanh bằng phím D-Pad",
                "Accelerates consecutive D-pad left/right presses (10s -> 20s -> 30s -> 60s) on TV remotes.",
                "Tự tăng bước tua nhanh (10s -> 20s -> 30s -> 60s) khi bấm liên tục phím trái/phải remote."),
        HIGH_CONTRAST_TV_CAPTIONS("high_contrast_tv_captions", "yttv_high_contrast_tv_captions", true, false,
                "High-Contrast TV Captions (WCAG AA)", "Phụ đề TV tương phản cao (WCAG AA)",
                "Applies crisp 10-foot WCAG AA high-contrast subtitle styles for effortless couch readability.",
                "Tăng độ tương phản phụ đề chuẩn WCAG AA cỡ lớn dễ đọc từ xa trên màn hình TV."),
        SLEEP_TIMER_TV_FADEOUT("sleep_timer_tv_fadeout", "yttv_sleep_timer_tv_fadeout", true, false,
                "Sleep Timer TV Fade-Out", "Hẹn giờ ngủ TV giảm âm êm dịu",
                "Smoothly fades playback volume down over 60 seconds before pausing when the sleep timer finishes.",
                "Giảm dần âm lượng trong 60 giây rồi tạm dừng phát khi hết thời gian hẹn giờ ngủ TV."),
        STARTUP_MEMORY_TRIM_GUARD("startup_memory_trim_guard", "yttv_startup_memory_trim_guard", true, false,
                "Startup Memory Trim Guard", "Dọn bộ đệm bảo vệ TV RAM thấp",
                "Safely evicts stale cache files at startup on low-RAM Android TV sticks without touching user data.",
                "Tự động dọn bộ nhớ đệm cũ an toàn khi khởi động trên TV Box / Stick dung lượng RAM thấp.");

        public final String featureId;
        public final String prefKey;
        public final boolean defaultEnabled;
        public final boolean buildTimeOnly;
        public final String titleEn, titleVi, descEn, descVi;

        Feature(String id, String key, boolean def, boolean bt, String te, String tv, String de, String dv) {
            this.featureId = id; this.prefKey = key; this.defaultEnabled = def; this.buildTimeOnly = bt;
            this.titleEn = te; this.titleVi = tv; this.descEn = de; this.descVi = dv;
        }
        public String title() { return t(titleEn, titleVi); }
        public String desc() { return t(descEn, descVi); }
    }

    private static final String TAG = "ZaxorYouTubeTV";
    private static final String PREFS = "zaxor_youtubetv_patches";
    private static final String KEY_LANG = "yttv_language";
    private static final String KEY_PAUSE = "yttv_master_pause";

    private static final Set<String> APPLIED = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Map<String, AtomicInteger> HITS = new ConcurrentHashMap<>();
    private static final AtomicBoolean INIT = new AtomicBoolean(false);
    private static volatile SharedPreferences prefs;
    private static volatile Object webContents;
    private static volatile Field nativePtrField;
    private static volatile Method evalJsMethod;
    private static volatile boolean videoPlaying = false;
    private static volatile WeakReference<Activity> cobaltActivity = new WeakReference<>(null);

    private YouTubeTvCore() {}

    public static void markApplied(String id) { if (id != null && !id.isEmpty()) APPLIED.add(id); }
    public static boolean isApplied(Feature f) { return f != null && APPLIED.contains(f.featureId); }
    public static int getAppliedCount() { return APPLIED.size(); }

    public static void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        Context t = app != null ? app : ctx;
        if (prefs == null) {
            synchronized (YouTubeTvCore.class) {
                if (prefs == null) prefs = t.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            }
        }
    }
    static void initForTests(SharedPreferences p) { prefs = p; }
    static void clearForTests() {
        APPLIED.clear(); HITS.clear(); prefs = null; videoPlaying = false;
        webContents = null; cobaltActivity = new WeakReference<>(null);
    }

    public static void onApplicationCreate(Application app) {
        if (app == null || !INIT.compareAndSet(false, true)) return;
        init(app);
        YouTubeTvWaveVHelpers.onApplicationCreate(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(Activity a, Bundle b) { init(a); handleDeepLink(a, a.getIntent()); }
            @Override public void onActivityStarted(Activity a) {}
            @Override public void onActivityResumed(Activity a) {
                if (a != null && !(a instanceof YouTubeTvSettingsActivity)) {
                    cobaltActivity = new WeakReference<>(a);
                    YouTubeTvWaveVHelpers.onActivityResumed(a);
                }
            }
            @Override public void onActivityPaused(Activity a) {}
            @Override public void onActivityStopped(Activity a) {}
            @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
            @Override public void onActivityDestroyed(Activity a) {
                if (cobaltActivity.get() == a) cobaltActivity = new WeakReference<>(null);
            }
        });
    }

    public static void onActivityNewIntent(Activity a, Intent i) { handleDeepLink(a, i); }

    private static void handleDeepLink(Activity a, Intent i) {
        if (a == null || i == null || a instanceof YouTubeTvSettingsActivity) return;
        Uri d = i.getData();
        if (d != null && "zaxor-youtubetv".equalsIgnoreCase(d.getScheme()) && "settings".equalsIgnoreCase(d.getHost())) {
            i.setData(null);
            new Handler(Looper.getMainLooper()).post(() -> openSettingsHub(a));
        }
    }

    public static void openSettingsHub(Context ctx) {
        if (ctx == null) return;
        try {
            Intent i = new Intent(ctx, YouTubeTvSettingsActivity.class);
            if (!(ctx instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
        } catch (Throwable ignored) {}
    }

    public static String getLanguage() {
        SharedPreferences p = prefs;
        return p == null ? "auto" : p.getString(KEY_LANG, "auto");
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
    public static void setMasterPaused(boolean v) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_PAUSE, v).commit();
        if (v) YouTubeTvWaveVHelpers.stopSleepTimerTicker();
        syncCobaltDomState();
    }

    public static boolean isToggledOn(Feature f) {
        if (f == null) return false;
        SharedPreferences p = prefs;
        return p == null ? f.defaultEnabled : (p.contains(f.prefKey) ? p.getBoolean(f.prefKey, f.defaultEnabled) : f.defaultEnabled);
    }
    public static boolean isActive(Feature f) { return f != null && isApplied(f) && !isMasterPaused() && isToggledOn(f); }
    public static void setEnabled(Feature f, boolean on) {
        SharedPreferences p = prefs;
        if (f != null && p != null) p.edit().putBoolean(f.prefKey, on).commit();
        if (f == Feature.SLEEP_TIMER_TV_FADEOUT && !on) {
            YouTubeTvWaveVHelpers.stopSleepTimerTicker();
        }
        syncCobaltDomState();
    }

    public static int getActiveCount() {
        int c = 0;
        for (Feature f : Feature.values()) {
            if (!isApplied(f)) continue;
            if (f.buildTimeOnly || isActive(f)) c++;
        }
        return c;
    }

    // ---- Cobalt JS Injection & TV Runtime Hooks ----

    public static void setWebContents(Object contents) {
        webContents = contents;
        nativePtrField = null;
    }

    public static void setActivity(Activity a) {
        if (a != null) {
            init(a);
            cobaltActivity = new WeakReference<>(a);
        }
    }

    public static Activity getActiveActivity() {
        Activity a = cobaltActivity.get();
        return (a != null && !a.isFinishing() && !a.isDestroyed()) ? a : null;
    }

    public static boolean syncCobaltDomState() {
        if (webContents == null) return false;
        return evaluateJs(buildInjectedScript());
    }

    public static void dispatchFastSeekToCobalt(int seconds, int direction) {
        if (webContents == null || seconds <= 0) return;
        int dir = direction < 0 ? -1 : 1;
        String js = "(function(){try{window.__zaxorTvV=window.__zaxorTvV||{};"
                + "window.__zaxorTvV.fastSeek=true;window.__zaxorTvV.fastSeekSeconds=" + seconds + ";"
                + "window.__zaxorNativeSeekTs=Date.now();"
                + "var v=document.querySelector('video');"
                + "if(v&&isFinite(v.currentTime)&&" + seconds + ">10){"
                + "var extra=(" + seconds + "-10)*" + dir + ";"
                + "var dur=(v.duration&&isFinite(v.duration))?v.duration:1e9;"
                + "v.currentTime=Math.max(0,Math.min(dur,v.currentTime+extra));}"
                + "}catch(e){}})();";
        evaluateJs(js);
    }

    public static void applySleepFadeToCobalt(float fadeMultiplier, long remainingSec, boolean expired) {
        if (webContents == null) return;
        String fadeStr = String.format(Locale.US, "%.3f", Math.max(0.0f, Math.min(1.0f, fadeMultiplier)));
        String js = "(function(){try{window.__zaxorTvV=window.__zaxorTvV||{};"
                + "window.__zaxorTvV.sleepActive=" + (!expired) + ";"
                + "window.__zaxorTvV.sleepFade=" + fadeStr + ";"
                + "window.__zaxorTvV.sleepRemainingSec=" + Math.max(0L, remainingSec) + ";"
                + "var v=document.querySelector('video');"
                + "if(v){if(typeof v.__zaxorSleepOrigVol!=='number')v.__zaxorSleepOrigVol=v.volume;"
                + (expired
                ? "v.volume=0;v.pause();"
                : "if(" + fadeStr + "<1){v.volume=Math.max(0,Math.min(1,v.__zaxorSleepOrigVol*" + fadeStr + "));}")
                + "}"
                + "var sh=document.getElementById('zaxor-sleep-hud');"
                + (expired
                ? "if(sh)sh.remove();"
                : "if(" + remainingSec + ">0&&" + remainingSec + "<=60){"
                + "if(!sh&&document.body){sh=document.createElement('div');sh.id='zaxor-sleep-hud';"
                + "sh.style.cssText='position:fixed;top:24px;right:28px;padding:8px 14px;border-radius:12px;background:rgba(0,0,0,0.82);color:#FFF;font:700 16px sans-serif;z-index:2147483645;pointer-events:none;';document.body.appendChild(sh);}"
                + "if(sh)sh.textContent='Sleep " + remainingSec + "s';}else if(sh){sh.remove();}")
                + "}catch(e){}})();";
        evaluateJs(js);
    }

    public static void showSleepTimerDialog(final Activity host, final Runnable onChanged) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        final int[] presets = new int[]{0, 15, 30, 45, 60, 90, 120};
        String[] labels = new String[]{
                t("Off (Cancel Timer)", "Tắt (Hủy hẹn giờ)"),
                t("15 minutes", "15 phút"),
                t("30 minutes", "30 phút"),
                t("45 minutes", "45 phút"),
                t("60 minutes", "60 phút"),
                t("90 minutes", "90 phút"),
                t("120 minutes", "120 phút")
        };
        long remSec = YouTubeTvWaveVHelpers.getSleepRemainingSeconds(System.currentTimeMillis());
        String title = remSec > 0L
                ? t("TV Sleep Timer (" + ((remSec + 59) / 60) + "m left)", "Hẹn giờ ngủ TV (còn " + ((remSec + 59) / 60) + " phút)")
                : t("TV Sleep Timer", "Hẹn giờ ngủ TV");
        new AlertDialog.Builder(host)
                .setTitle(title)
                .setItems(labels, (d, which) -> {
                    int mins = presets[which];
                    if (mins <= 0) {
                        YouTubeTvWaveVHelpers.cancelSleepTimer();
                        Toast.makeText(host, t("Sleep timer cancelled", "Đã hủy hẹn giờ ngủ TV"), Toast.LENGTH_SHORT).show();
                    } else {
                        YouTubeTvWaveVHelpers.armSleepTimerMinutes(mins, System.currentTimeMillis());
                        Toast.makeText(host, t("TV sleep timer set for " + mins + " min", "Đã hẹn giờ ngủ TV sau " + mins + " phút"), Toast.LENGTH_SHORT).show();
                    }
                    if (onChanged != null) onChanged.run();
                })
                .setNegativeButton(t("Close", "Đóng"), null)
                .show();
    }

    public static void onPageEvent(String event) {
        if (isMasterPaused()) {
            evaluateJs("(function(){" + YouTubeTvWaveVHelpers.buildWaveVJsSnippet() + "})();");
            return;
        }
        if (evaluateJs(buildInjectedScript())) {
            hit("cobalt_js_inject");
            Log.d(TAG, "Injected X0R TV script on " + event);
        }
    }

    public static void onTitle(String title) {
        if (title == null || !title.startsWith("zaxor:")) return;
        String cmd = title.substring(6).trim();
        if ("@hub".equals(cmd)) {
            Activity a = cobaltActivity.get();
            if (a != null) openSettingsHub(a);
        } else if (cmd.startsWith("@playing ")) {
            videoPlaying = "1".equals(cmd.substring(9).trim());
        } else if (cmd.startsWith("@sleep ")) {
            try {
                int mins = Integer.parseInt(cmd.substring(7).trim());
                YouTubeTvWaveVHelpers.armSleepTimerMinutes(mins, System.currentTimeMillis());
            } catch (Throwable ignored) {}
        }
    }

    public static boolean shouldInterceptVolumeKey(int keyCode) {
        if (!isActive(Feature.FIX_VOLUME_KEYS)) return false;
        if (keyCode == 0x18 || keyCode == 0x19 || keyCode == 0xa4) {
            hit(Feature.FIX_VOLUME_KEYS.featureId);
            return true;
        }
        return false;
    }

    public static boolean isBackgroundPlayActive() {
        boolean on = isActive(Feature.BACKGROUND_PLAY);
        if (on) hit(Feature.BACKGROUND_PLAY.featureId);
        return on;
    }

    public static void onUserLeaveHint(Activity activity) {
        if (activity == null || !videoPlaying || !isActive(Feature.PICTURE_IN_PICTURE)) return;
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            PackageManager pm = activity.getPackageManager();
            if (pm != null && pm.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
                PictureInPictureParams params = new PictureInPictureParams.Builder()
                        .setAspectRatio(new Rational(16, 9))
                        .build();
                activity.enterPictureInPictureMode(params);
                hit(Feature.PICTURE_IN_PICTURE.featureId);
            }
        } catch (Throwable ignored) {}
    }

    public static String buildInjectedScript() {
        boolean adBlock = isActive(Feature.AD_BLOCK_SCRIPTS);
        boolean sponsorBlock = isActive(Feature.SPONSORBLOCK_TV);
        boolean hideShorts = isActive(Feature.HIDE_SHORTS_SHELF);
        boolean diag = isActive(Feature.DIAGNOSTICS_OVERLAY);
        return "(function(){"
                + "window.__zaxorTv={ad:" + adBlock + ",sb:" + sponsorBlock + ",shorts:" + hideShorts + ",diag:" + diag + "};"
                + YouTubeTvWaveVHelpers.buildWaveVJsSnippet()
                + "if(window.__zaxorTvInstalled)return;window.__zaxorTvInstalled=true;"
                + "var op=JSON.parse;JSON.parse=function(t,r){var o=op.call(this,t,r);"
                + "try{if(o&&typeof o==='object'&&window.__zaxorTv.ad){"
                + "if(o.adPlacements)o.adPlacements=[];if(o.playerAds)o.playerAds=[];if(o.adSlots)o.adSlots=[];}"
                + "if(o&&typeof o==='object'&&window.__zaxorTv.shorts&&o.contents&&Array.isArray(o.contents)){"
                + "o.contents=o.contents.filter(function(c){return !(c&&c.reelShelfRenderer);});}"
                + "}catch(e){}return o;};"
                + "setInterval(function(){try{var v=document.querySelector('video');"
                + "if(v){var p=!v.paused&&!v.ended;if(window.__zaxorPlay!==p){window.__zaxorPlay=p;document.title='zaxor:@playing '+(p?'1':'0');}}"
                + "if(window.__zaxorTv.ad){var b=document.querySelector('.ytp-ad-skip-button,.ytp-skip-ad-button');if(b)b.click();}"
                + "}catch(e){}},1200);"
                + "})();";
    }

    private static boolean evaluateJs(String js) {
        try {
            Object contents = webContents;
            if (contents == null) return false;
            if (nativePtrField == null) nativePtrField = findNativePointerField(contents);
            if (nativePtrField == null) return false;
            long ptr = nativePtrField.getLong(contents);
            if (ptr == 0L) return false;
            if (evalJsMethod == null) evalJsMethod = findEvaluateJavaScript();
            if (evalJsMethod == null) return false;
            evalJsMethod.invoke(null, ptr, js, null);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static Field findNativePointerField(Object contents) {
        for (Class<?> c = contents.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() != long.class) continue;
                try {
                    f.setAccessible(true);
                    if (f.getLong(contents) != 0L) return f;
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    private static Method findEvaluateJavaScript() {
        String[] jniNames = new String[]{"org.jni_zero.GEN_JNI", "org.chromium.base.natives.GEN_JNI"};
        for (String name : jniNames) {
            try {
                Class<?> cls = Class.forName(name);
                for (Method m : cls.getDeclaredMethods()) {
                    if (!m.getName().endsWith("WebContentsImpl_evaluateJavaScript")) continue;
                    Class<?>[] p = m.getParameterTypes();
                    if (p.length == 3 && p[0] == long.class) {
                        m.setAccessible(true);
                        return m;
                    }
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    public static String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("schema", "zaxor-youtubetv-v1");
            root.put(KEY_LANG, getLanguage());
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
            if (!"zaxor-youtubetv-v1".equals(root.optString("schema"))) return false;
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

    static void hit(String id) { HITS.computeIfAbsent(id, k -> new AtomicInteger(0)).incrementAndGet(); }
    public static String formatHits() {
        if (HITS.isEmpty()) return t("No TV hooks fired yet.", "Chưa ghi nhận lượt hook TV nào.");
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, AtomicInteger> e : HITS.entrySet()) sb.append("• ").append(e.getKey()).append(": ").append(e.getValue().get()).append('\n');
        return sb.toString().trim();
    }
}
