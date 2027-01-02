package io.yooseemod.extension;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Runtime settings store, Activity lifecycle window-flag hooks, MicroG-RE helper,
 * VI/EN Debug menu translator, and modern in-app Mod Settings UI for Yoosee Morphe Patches.
 */
public final class YooseeModSettings {
    private static final String PREFS_NAME = "morphe_yoosee_mod";
    private static final String ROW_TAG = "morphe_yoosee_mod_row";
    private static final String MOD_VERSION = "1.4.3";
    private static final String GITHUB_AUTHOR = "longhangoc";
    private static final String GITHUB_PROFILE_URL = "https://github.com/longhangoc";
    private static final String GITHUB_REPO_URL = "https://github.com/longhangoc/yoosee-morphe-patches";
    private static final String MICROG_PACKAGE = "app.morphe.android.gms";
    private static final String MICROG_SETTINGS_ACTIVITY = "org.microg.gms.ui.SettingsActivity";
    private static final String MICROG_DOWNLOAD_URL = "https://github.com/MorpheApp/MicroG-RE/releases/latest";

    // Ads & Promotions
    public static final String KEY_BLOCK_ADS = "block_ads";
    public static final String KEY_BLOCK_REWARD_ADS = "block_reward_ads";
    public static final String KEY_HIDE_PROMO_BANNERS = "hide_promo_banners";
    public static final String KEY_HIDE_PROMO_POPUPS = "hide_promo_popups";
    public static final String KEY_HIDE_H5_MALL = "hide_h5_mall";
    public static final String KEY_HIDE_FREE_AD_BTN = "hide_free_ad_btn";

    // UI Cleanup
    public static final String KEY_HIDE_CLOUD_BADGES = "hide_cloud_badges";
    public static final String KEY_CLEAN_MY_PAGE = "clean_my_page";
    public static final String KEY_HIDE_SUPPORT_ICON = "hide_support_icon";

    // Camera & Player
    public static final String KEY_REMOVE_WATERMARK = "remove_watermark";
    public static final String KEY_KEEP_SCREEN_ON = "keep_screen_on";
    public static final String KEY_HW_DECODE = "hw_decode";

    // Privacy & System
    public static final String KEY_FAST_START = "fast_start";
    public static final String KEY_BLOCK_AD_TRACKING = "block_ad_tracking";
    public static final String KEY_BLOCK_SENSORS_TRACKING = "block_sensors_tracking";
    public static final String KEY_BLOCK_BG_TRACKING = "block_bg_tracking";
    public static final String KEY_DISABLE_APP_UPDATE = "disable_app_update";
    public static final String KEY_ALLOW_SCREENSHOTS = "allow_screenshots";
    public static final String KEY_SUPPRESS_ERROR_10901050 = "suppress_error_10901050";

    // GwellAdType.INTEGRAL_INCENTIVE_AD_TYPE.value == 6
    private static final int AD_TYPE_REWARDED = 6;
    // GwPlayerOption.HWDecFlag.GW_PLAYER_VIDEO_HWDEC_PRIORITY == 2
    private static final int HW_DEC_VIDEO_FLAG = 2;

    // Native Yoosee light UI palette
    private static final int COLOR_PRIMARY = Color.parseColor("#1677FF");
    private static final int COLOR_PRIMARY_LIGHT = Color.parseColor("#4096FF");
    private static final int COLOR_SURFACE = Color.parseColor("#F5F6F8");
    private static final int COLOR_CARD = Color.parseColor("#FFFFFF");
    private static final int COLOR_BORDER = Color.parseColor("#ECEEF2");
    private static final int COLOR_DIVIDER = Color.parseColor("#F0F2F5");
    private static final int COLOR_TEXT_PRIMARY = Color.parseColor("#222222");
    private static final int COLOR_TEXT_SECONDARY = Color.parseColor("#8C93A0");
    private static final int COLOR_SECTION_TITLE = Color.parseColor("#8C93A0");
    private static final int COLOR_SWITCH_OFF = Color.parseColor("#D8DCE3");
    private static final int COLOR_CHEVRON = Color.parseColor("#C0C4CC");
    private static final int COLOR_DANGER = Color.parseColor("#E53935");
    private static final int COLOR_SUCCESS_BG = Color.parseColor("#E8F7EE");
    private static final int COLOR_SUCCESS_FG = Color.parseColor("#0F8A4B");
    private static final int COLOR_WARN_BG = Color.parseColor("#FFF4E5");
    private static final int COLOR_WARN_FG = Color.parseColor("#B55D00");

    private static volatile Context appContext;
    private static volatile boolean lifecycleRegistered;
    private static volatile boolean inDebugActivity;

    private static final Map<String, String[]> DEBUG_TRANSLATIONS = new HashMap<>();

    static {
        // [0] = Vietnamese, [1] = English
        // Top-level & common UI (ComposeDebugActivity / DebugToolsFeatureImpl)
        putDebug("开发者", "Cài đặt nhà phát triển (Debug)", "Developer Settings (Debug)");
        putDebug("保存", "Lưu", "Save");
        putDebug("保存并退出", "Lưu & Thoát", "Save & Exit");
        putDebug("放弃修改", "Hủy thay đổi", "Discard changes");
        putDebug("取消", "Hủy", "Cancel");
        putDebug("确定", "Đồng ý", "OK");
        putDebug("确认", "Xác nhận", "Confirm");
        putDebug("确认删除", "Xác nhận xóa", "Confirm Delete");
        putDebug("完成", "Xong", "Done");
        putDebug("编辑", "Sửa", "Edit");
        putDebug("删除", "Xóa", "Delete");
        putDebug("全选", "Chọn tất cả", "Select All");
        putDebug("取消全选", "Bỏ chọn tất cả", "Deselect All");
        putDebug("分享", "Chia sẻ", "Share");
        putDebug("提示", "Thông báo", "Notice");
        putDebug("知道了", "Đã hiểu", "Got it");
        putDebug("请选择", "Vui lòng chọn", "Please select");
        putDebug("选择目录", "Chọn thư mục", "Select Directory");
        putDebug("目录", "Thư mục", "Directory");
        putDebug("空目录", "Thư mục trống", "Empty directory");
        putDebug("文件管理", "Quản lý tệp tin", "File Manager");
        putDebug("环境变量", "Biến môi trường", "Environment Variables");
        putDebug("新增环境变量", "Thêm biến môi trường", "Add Env Variable");
        putDebug("新增配置", "Thêm cấu hình", "Add Config");
        putDebug("新建配置", "Tạo cấu hình mới", "New Config");
        putDebug("未保存的修改", "Thay đổi chưa lưu", "Unsaved Changes");
        putDebug("当前页面有未保存的修改，是否保存后退出？", "Trang hiện tại có thay đổi chưa lưu. Lưu trước khi thoát?", "Current page has unsaved changes. Save before exiting?");
        putDebug("退出并关闭快捷入口", "Thoát & đóng lối tắt Debug", "Exit & Close Debug Shortcut");
        putDebug("所有配置项已保存", "Đã lưu tất cả cấu hình", "All settings saved");
        putDebug("正在加载配置...", "Đang tải cấu hình...", "Loading settings...");
        putDebug("正在初始化 ViewModel...", "Đang khởi tạo...", "Initializing...");
        putDebug("没有找到配置项", "Không tìm thấy mục cấu hình", "No config items found");
        putDebug("未知配置", "Cấu hình không xác định", "Unknown config");
        putDebug("请输入配置名称", "Nhập tên cấu hình", "Enter config name");
        putDebug("请输入配置键", "Nhập khóa cấu hình (Key)", "Enter config key");
        putDebug("请输入配置值", "Nhập giá trị cấu hình", "Enter config value");
        putDebug("请输入值", "Nhập giá trị", "Enter value");
        putDebug("Key 不能为空", "Key không được để trống", "Key cannot be empty");
        putDebug("Key 已存在，请勿重复添加", "Key đã tồn tại, không thể thêm trùng", "Key already exists");
        putDebug("名称不能为空", "Tên không được để trống", "Name cannot be empty");
        putDebug("总开关已关闭，无法完成跳转", "Công tắc tổng đang tắt, không thể chuyển trang", "Master switch is off, cannot navigate");
        putDebug("选中的项中没有可分享的文件", "Không có tệp nào có thể chia sẻ trong mục đã chọn", "No shareable files in selected items");

        // Debug sections & items (lu/a.smali)
        putDebug("播放器配置", "Cấu hình trình phát (Player)", "Player Settings");
        putDebug("音视频硬件编/解码优先级", "Ưu tiên mã hóa/giải mã phần cứng (HW)", "Hardware Audio/Video Codec Priority");
        putDebug("视频硬解码优先", "Ưu tiên giải mã video phần cứng", "Prefer Video HW Decode");
        putDebug("视频硬编码优先", "Ưu tiên mã hóa video phần cứng", "Prefer Video HW Encode");
        putDebug("音频硬解码优先", "Ưu tiên giải mã âm thanh phần cứng", "Prefer Audio HW Decode");
        putDebug("音频硬编码优先", "Ưu tiên mã hóa âm thanh phần cứng", "Prefer Audio HW Encode");
        putDebug("监控时延", "Độ trễ xem trực tiếp (ms)", "Live Monitor Latency (ms)");
        putDebug("格式：200-500-10000 单位：毫秒", "Định dạng: 200-500-10000 (đơn vị: ms)", "Format: 200-500-10000 (unit: ms)");
        putDebug("调试音视频数据", "Ghi dữ liệu âm thanh/video debug", "Dump Audio/Video Debug Data");
        putDebug("跳转到音视频保存路径", "Mở thư mục lưu âm thanh/video", "Open Saved Audio/Video Folder");
        putDebug("日志配置", "Cấu hình nhật ký (Log)", "Log Settings");
        putDebug("日志级别", "Mức độ ghi log", "Log Level");
        putDebug("运行日志", "Nhật ký chạy (Runtime Log)", "Runtime Log");
        putDebug("崩溃日志", "Nhật ký lỗi (Crash Log)", "Crash Log");
        putDebug("广告日志", "Nhật ký quảng cáo (Ad Log)", "Ad Log");
        putDebug("当个日志文件最大大小(MB)", "Dung lượng tối đa mỗi file log (MB)", "Max Single Log File Size (MB)");
        putDebug("请输入单个日志文件最大大小0-20（MB）", "Nhập dung lượng tối đa 0-20 (MB)", "Enter max single log file size 0-20 (MB)");
        putDebug("最大保留日志文件个数", "Số lượng file log giữ lại tối đa", "Max Retained Log Files");
        putDebug("请输入最大保留日志个数（0-100）", "Nhập số file log giữ tối đa (0-100)", "Enter max retained log files (0-100)");
        putDebug("网络环境", "Môi trường mạng (Server)", "Network Environment");
        putDebug("P2P服务器", "Máy chủ P2P", "P2P Server");
        putDebug("替换P2P服务器,格式:|https://192.168.1.2|https://192.168.1.3", "Thay máy chủ P2P, định dạng: |https://ip1|https://ip2", "Override P2P server, format: |https://ip1|https://ip2");
        putDebug("saas服务器", "Máy chủ SaaS", "SaaS Server");
        putDebug("替换saas服务器，格式:https://xxx", "Thay máy chủ SaaS, định dạng: https://xxx", "Override SaaS server, format: https://xxx");
        putDebug("增值业务服务器", "Máy chủ dịch vụ giá trị gia tăng (VAS)", "VAS Server");
        putDebug("替换增值业务服务器,格式:https://xxx", "Thay máy chủ VAS, định dạng: https://xxx", "Override VAS server, format: https://xxx");
        putDebug("配置数据接入开关", "Công tắc nạp dữ liệu cấu hình", "Config Data Ingestion Switch");

        // Restart / Relogin dialogs & Legacy DebugActivity
        putDebug("重启App提醒", "Nhắc khởi động lại ứng dụng", "Restart App Notice");
        putDebug("重新登录提醒", "Nhắc đăng nhập lại", "Re-login Notice");
        putDebug("配置已经改动，需要重新启动App", "Cấu hình đã thay đổi, cần khởi động lại ứng dụng", "Settings changed, app restart required");
        putDebug("配置已经改动，需要退出重新登录", "Cấu hình đã thay đổi, cần đăng xuất và đăng nhập lại", "Settings changed, please sign out and sign in again");
        putDebug("重启", "Khởi động lại", "Restart");
        putDebug("Debug设置", "Cài đặt Debug", "Debug Settings");
        putDebug("摇一摇显示/隐藏日志------->", "Lắc máy để hiện/ẩn log", "Shake to show/hide logs");
        putDebug("请选择日志等级", "Chọn mức độ log", "Select log level");
        putDebug("神策日志开关------->", "Bật/tắt log SensorsData", "SensorsData log switch");
        putDebug("启用QPlayer", "Bật trình phát QPlayer", "Enable QPlayer");
        putDebug("启用硬解(V监控、卡回放\n32位机型默认不开启)", "Bật giải mã phần cứng (Live/Thẻ nhớ\nMáy 32-bit mặc định tắt)", "Enable Hardware Decode (Live/SD Playback\nOff by default on 32-bit devices)");
        putDebug("跳转至h5页面", "Mở trang H5", "Open H5 Page");
        putDebug("请输入链接", "Nhập đường dẫn URL", "Enter URL");
        putDebug("请输入云台摇头间隔时间", "Nhập khoảng nghỉ xoay PTZ", "Enter PTZ pan interval");
        putDebug("选择开发者页面的版本", "Chọn phiên bản trang Debug", "Select Developer Page Version");
        putDebug("进入新版", "Vào bản mới", "New Version");
        putDebug("进入旧版", "Vào bản cũ", "Legacy Version");
        putDebug("Debug模式才看得到", "Chỉ hiển thị trong chế độ Debug", "Visible in Debug mode only");
    }

    private static void putDebug(String zh, String vi, String en) {
        DEBUG_TRANSLATIONS.put(zh, new String[]{vi, en});
    }

    private YooseeModSettings() {
    }

    public static void init(Context context) {
        if (context == null) {
            return;
        }
        Context applicationContext = context.getApplicationContext();
        Context resolved = applicationContext != null ? applicationContext : context;
        appContext = resolved;

        if (!lifecycleRegistered && resolved instanceof Application) {
            lifecycleRegistered = true;
            ((Application) resolved).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                    applyWindowFlags(activity);
                    updateDebugState(activity, true);
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    applyWindowFlags(activity);
                    updateDebugState(activity, true);
                    if (isDebugActivity(activity)) {
                        translateDebugActivityViews(activity);
                    }
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    if (isDebugActivity(activity)) {
                        inDebugActivity = false;
                    }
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
    }

    private static boolean isDebugActivity(Activity activity) {
        if (activity == null) {
            return false;
        }
        String name = activity.getClass().getName();
        return name.contains("DebugActivity") || name.contains("DeveloperActivity");
    }

    private static void updateDebugState(Activity activity, boolean active) {
        if (isDebugActivity(activity)) {
            inDebugActivity = active;
        }
    }

    private static void translateDebugActivityViews(final Activity activity) {
        if (activity == null || activity.getWindow() == null) {
            return;
        }
        final View decor = activity.getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(new Runnable() {
            @Override
            public void run() {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    translateTextViewsInTree(decor, 0);
                }
            }
        });
    }

    private static void translateTextViewsInTree(View view, int depth) {
        if (view == null || depth > 20) {
            return;
        }
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            CharSequence text = tv.getText();
            if (text != null && text.length() > 0) {
                String orig = text.toString();
                String translated = translateDebugTextInternal(orig);
                if (!orig.equals(translated)) {
                    tv.setText(translated);
                }
            }
            CharSequence hint = tv.getHint();
            if (hint != null && hint.length() > 0) {
                String origHint = hint.toString();
                String translatedHint = translateDebugTextInternal(origHint);
                if (!origHint.equals(translatedHint)) {
                    tv.setHint(translatedHint);
                }
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = vg.getChildCount();
            for (int i = 0; i < count; i++) {
                translateTextViewsInTree(vg.getChildAt(i), depth + 1);
            }
        }
    }

    /**
     * Hooked into Compose Material Text (TextKt.Text--4IGK_g).
     * Fast-paths immediately outside Debug activities for zero overhead.
     */
    public static String translateDebugText(String text) {
        if (!inDebugActivity || text == null || text.isEmpty()) {
            return text;
        }
        return translateDebugTextInternal(text);
    }

    private static String translateDebugTextInternal(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        boolean vi = isVietnamese(appContext);
        String[] exact = DEBUG_TRANSLATIONS.get(text);
        if (exact != null) {
            return vi ? exact[0] : exact[1];
        }

        // Handle dynamic template strings used in Compose Debug UI
        if (text.startsWith("共 ") && text.endsWith(" 项")) {
            int end = text.length() - 2;
            if (end > 2) {
                String count = text.substring(2, end);
                return vi ? ("Tổng " + count + " mục") : ("Total " + count + " items");
            }
        }
        if (text.startsWith("确定要删除选中的 ") && text.endsWith(" 项吗？")) {
            int end = text.length() - 4;
            if (end > 9) {
                String count = text.substring(9, end);
                return vi ? ("Xóa " + count + " mục đã chọn?") : ("Delete " + count + " selected items?");
            }
        }
        if (text.startsWith("确定要删除「") && text.endsWith("」吗？")) {
            int end = text.length() - 3;
            if (end > 6) {
                String item = text.substring(6, end);
                return vi ? ("Xóa \"" + item + "\"?") : ("Delete \"" + item + "\"?");
            }
        }
        if (text.startsWith("确定要删除“")) {
            boolean recursive = text.contains("（将递归删除目录内容）");
            int endIdx = text.indexOf("”吗？");
            if (endIdx > 6) {
                String item = text.substring(6, endIdx);
                if (recursive) {
                    return vi
                            ? ("Xóa \"" + item + "\"? (Sẽ xóa toàn bộ thư mục con)")
                            : ("Delete \"" + item + "\"? (Will recursively delete folder contents)");
                }
                return vi ? ("Xóa \"" + item + "\"?") : ("Delete \"" + item + "\"?");
            }
        }
        if (text.startsWith("预设 ") && text.endsWith(" 已应用（等待用户点击保存）")) {
            int end = text.length() - 14;
            if (end > 3) {
                String preset = text.substring(3, end);
                return vi
                        ? ("Đã áp dụng cấu hình mẫu " + preset + " (bấm Lưu để xác nhận)")
                        : ("Preset " + preset + " applied (tap Save to confirm)");
            }
        }
        if (text.startsWith("已删除: ")) {
            return (vi ? "Đã xóa: " : "Deleted: ") + text.substring(5);
        }
        if (text.startsWith("删除失败: ")) {
            return (vi ? "Xóa thất bại: " : "Delete failed: ") + text.substring(6);
        }
        if (text.startsWith("目录不存在: ")) {
            return (vi ? "Thư mục không tồn tại: " : "Directory not found: ") + text.substring(7);
        }
        if (text.startsWith("已删除 ") && text.contains(" 项，失败 ")) {
            String rest = text.substring(4).replace(" 项，失败 ", " / ").replace(" 项", "");
            return (vi ? "Đã xóa / Lỗi: " : "Deleted / Failed: ") + rest;
        }
        if (text.startsWith("「") && text.endsWith("」是预置配置项，不允许删除")) {
            int end = text.length() - 13;
            if (end > 1) {
                String item = text.substring(1, end);
                return vi
                        ? ("\"" + item + "\" là cấu hình mặc định, không thể xóa")
                        : ("\"" + item + "\" is a built-in config and cannot be deleted");
            }
        }
        return text;
    }

    // QPlayer is backed by Yoosee's DebugKeyValueKit (ci.a).
    // Hardware Decode is backed by our SharedPreferences and applied in DebugApiImpl.getEncodeDecodeOption().
    private static Object getDebugKvInstance() {
        try {
            Class<?> cls = Class.forName("ci.a");
            Field f = cls.getField("a");
            return f.get(null);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean isDefaultHwDecodeEnabled() {
        String[] abis32 = Build.SUPPORTED_32_BIT_ABIS;
        String[] abis64 = Build.SUPPORTED_64_BIT_ABIS;
        boolean has32 = abis32 != null && abis32.length > 0;
        boolean has64 = abis64 != null && abis64.length > 0;
        return !has32 || has64;
    }

    private static void syncLegacyHwDecode(boolean enabled) {
        try {
            Object inst = getDebugKvInstance();
            if (inst != null) {
                Method m = inst.getClass().getMethod("a", boolean.class);
                m.invoke(inst, enabled);
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean isHwDecodeEnabled() {
        return getBool(KEY_HW_DECODE, isDefaultHwDecodeEnabled());
    }

    public static void setHwDecodeEnabled(boolean enabled) {
        SharedPreferences prefs = getPrefs(null);
        if (prefs != null) {
            prefs.edit().putBoolean(KEY_HW_DECODE, enabled).apply();
        }
        syncLegacyHwDecode(enabled);
    }

    /**
     * Hooked into DebugApiImpl.getEncodeDecodeOption()I (read by LivePlayer & SDPlaybackPlayer).
     * Leaves Yoosee's default or ComposeDebugActivity KMP override untouched until the user
     * explicitly toggles HW Decode in Mod Settings.
     */
    public static int applyHwDecodeOption(int originalOption) {
        SharedPreferences prefs = getPrefs(null);
        if (prefs == null || !prefs.contains(KEY_HW_DECODE)) {
            return originalOption;
        }
        boolean enabled = prefs.getBoolean(KEY_HW_DECODE, isDefaultHwDecodeEnabled());
        if (enabled) {
            return originalOption < 0 ? HW_DEC_VIDEO_FLAG : (originalOption | HW_DEC_VIDEO_FLAG);
        }
        return originalOption < 0 ? 0 : (originalOption & ~HW_DEC_VIDEO_FLAG);
    }

    public static boolean isQPlayerEnabled() {
        try {
            Object inst = getDebugKvInstance();
            if (inst != null) {
                Method m = inst.getClass().getMethod("d");
                Object res = m.invoke(inst);
                if (res instanceof Boolean) {
                    return (Boolean) res;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static void setQPlayerEnabled(boolean enabled) {
        try {
            Object inst = getDebugKvInstance();
            if (inst != null) {
                Method m = inst.getClass().getMethod("b", boolean.class);
                m.invoke(inst, enabled);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyWindowFlags(Activity activity) {
        if (activity == null) {
            return;
        }
        Window window = activity.getWindow();
        if (window == null) {
            return;
        }
        if (isAllowScreenshots()) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        }
        if (isKeepScreenOn()) {
            String className = activity.getClass().getName();
            if (className.contains("Monitor") || className.contains("Playback") || className.contains("Player")) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        }
    }

    /**
     * Called by GooglePlayServicesUtilLight.isGooglePlayServicesAvailable hook.
     * Returns ConnectionResult.SUCCESS (0) when Morphe MicroG-RE is installed,
     * or ConnectionResult.SERVICE_MISSING (1) otherwise.
     */
    public static int checkMicroGAvailable(Context context) {
        init(context);
        return isMicroGInstalled(context) ? 0 : 1;
    }

    /**
     * Called at the start of Yoosee's Google Sign-In flow.
     * Returns true if Morphe MicroG-RE is installed; otherwise shows a dialog prompting
     * the user to download MicroG-RE and returns false to cancel the sign-in attempt.
     */
    public static boolean ensureMicroGOrPrompt(Context context) {
        init(context);
        if (isMicroGInstalled(context)) {
            return true;
        }
        showMicroGRequiredDialog(context);
        return false;
    }

    private static boolean isVietnamese(Context context) {
        Locale locale = null;
        try {
            if (context != null && context.getResources() != null && context.getResources().getConfiguration() != null) {
                android.os.LocaleList locales = context.getResources().getConfiguration().getLocales();
                if (locales != null && !locales.isEmpty()) {
                    locale = locales.get(0);
                }
            }
        } catch (Throwable ignored) {
        }
        if (locale == null) {
            locale = Locale.getDefault();
        }
        return locale != null && "vi".equalsIgnoreCase(locale.getLanguage());
    }

    private static String tr(Context context, String vi, String en) {
        return isVietnamese(context) ? vi : en;
    }

    public static void showMicroGRequiredDialog(final Context context) {
        if (context == null) {
            return;
        }
        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
        }

        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(roundedRect(COLOR_CARD, COLOR_BORDER, dp(context, 1), dp(context, 20)));
        root.setPadding(dp(context, 20), dp(context, 20), dp(context, 20), dp(context, 16));

        TextView badge = new TextView(context);
        badge.setText("MicroG-RE");
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextColor(COLOR_WARN_FG);
        badge.setBackground(roundedRect(COLOR_WARN_BG, Color.TRANSPARENT, 0, dp(context, 12)));
        badge.setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 4));
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeLp.bottomMargin = dp(context, 10);
        badge.setLayoutParams(badgeLp);

        TextView title = new TextView(context);
        title.setText(tr(context,
                "Cần cài Morphe MicroG-RE",
                "Morphe MicroG-RE required"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(COLOR_TEXT_PRIMARY);

        TextView message = new TextView(context);
        message.setText(tr(context,
                "Để đăng nhập Google trên Yoosee Mod, bạn cần cài đặt Morphe MicroG-RE (app.morphe.android.gms) và thêm tài khoản Google vào đó trước.\n\nHoặc bạn có thể đăng nhập trực tiếp bằng Email / Số điện thoại và Mật khẩu.",
                "To sign in with Google on Yoosee Mod, please install Morphe MicroG-RE (app.morphe.android.gms) and add your Google account first.\n\nAlternatively, you can sign in directly with Email / Phone and Password."));
        message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        message.setTextColor(COLOR_TEXT_SECONDARY);
        message.setLineSpacing(dp(context, 3), 1.0f);
        message.setPadding(0, dp(context, 8), 0, dp(context, 18));

        LinearLayout btnRow = new LinearLayout(context);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView closeBtn = new TextView(context);
        closeBtn.setText(tr(context, "Đóng", "Close"));
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        closeBtn.setTextColor(COLOR_TEXT_SECONDARY);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setBackground(roundedRect(COLOR_SURFACE, COLOR_BORDER, dp(context, 1), dp(context, 12)));
        closeBtn.setPadding(dp(context, 14), dp(context, 11), dp(context, 14), dp(context, 11));
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        closeLp.rightMargin = dp(context, 8);
        closeBtn.setLayoutParams(closeLp);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        TextView downloadBtn = new TextView(context);
        downloadBtn.setText(tr(context, "Tải MicroG-RE", "Download MicroG-RE"));
        downloadBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        downloadBtn.setTypeface(Typeface.DEFAULT_BOLD);
        downloadBtn.setTextColor(Color.WHITE);
        downloadBtn.setGravity(Gravity.CENTER);
        downloadBtn.setBackground(gradientRect(COLOR_PRIMARY, COLOR_PRIMARY_LIGHT, dp(context, 12)));
        downloadBtn.setPadding(dp(context, 14), dp(context, 11), dp(context, 14), dp(context, 11));
        downloadBtn.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f));
        downloadBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                openMicroGDownload(context);
            }
        });

        btnRow.addView(closeBtn);
        btnRow.addView(downloadBtn);

        root.addView(badge);
        root.addView(title);
        root.addView(message);
        root.addView(btnRow);

        dialog.setContentView(root);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            int width = Math.min((int) (dm.widthPixels * 0.88f), dp(context, 380));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    private static void openMicroGDownload(Context context) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(MICROG_DOWNLOAD_URL));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(context, tr(context, "Mở link tải: ", "Open download link: ") + MICROG_DOWNLOAD_URL, Toast.LENGTH_LONG).show();
        }
    }

    public static boolean isMicroGInstalled(Context context) {
        Context ctx = context != null ? context : appContext;
        if (ctx == null) {
            return false;
        }
        try {
            ctx.getPackageManager().getPackageInfo(MICROG_PACKAGE, 0);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static SharedPreferences getPrefs(Context context) {
        Context ctx = context != null ? context : appContext;
        if (ctx == null) {
            return null;
        }
        return ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static boolean getBool(String key, boolean defaultValue) {
        SharedPreferences prefs = getPrefs(null);
        if (prefs == null) {
            return defaultValue;
        }
        return prefs.getBoolean(key, defaultValue);
    }

    public static boolean isBlockAds() {
        return getBool(KEY_BLOCK_ADS, true);
    }

    public static boolean isBlockRewardAds() {
        return getBool(KEY_BLOCK_REWARD_ADS, false);
    }

    public static boolean isHidePromoBanners() {
        return getBool(KEY_HIDE_PROMO_BANNERS, true);
    }

    public static boolean isHidePromoPopups() {
        return getBool(KEY_HIDE_PROMO_POPUPS, true);
    }

    public static boolean isHideH5Mall() {
        return getBool(KEY_HIDE_H5_MALL, true);
    }

    public static boolean isHideFreeAdButton() {
        return getBool(KEY_HIDE_FREE_AD_BTN, true);
    }

    public static boolean isHideCloudBadges() {
        return getBool(KEY_HIDE_CLOUD_BADGES, true);
    }

    public static boolean isCleanMyPage() {
        return getBool(KEY_CLEAN_MY_PAGE, true);
    }

    public static boolean isHideSupportIcon() {
        return getBool(KEY_HIDE_SUPPORT_ICON, false);
    }

    public static boolean isRemoveWatermark() {
        return getBool(KEY_REMOVE_WATERMARK, true);
    }

    public static boolean isKeepScreenOn() {
        return getBool(KEY_KEEP_SCREEN_ON, true);
    }

    public static boolean isFastStart() {
        return getBool(KEY_FAST_START, true);
    }

    public static boolean isBlockAdTracking() {
        return getBool(KEY_BLOCK_AD_TRACKING, true);
    }

    public static boolean isBlockSensorsTracking() {
        return getBool(KEY_BLOCK_SENSORS_TRACKING, true);
    }

    public static boolean isBlockBgTracking() {
        return getBool(KEY_BLOCK_BG_TRACKING, true);
    }

    public static boolean isDisableAppUpdate() {
        return getBool(KEY_DISABLE_APP_UPDATE, true);
    }

    public static boolean isAllowScreenshots() {
        return getBool(KEY_ALLOW_SCREENSHOTS, true);
    }

    public static boolean isSuppressError10901050() {
        return getBool(KEY_SUPPRESS_ERROR_10901050, true);
    }

    public static boolean shouldSuppressToast(CharSequence message) {
        if (!isSuppressError10901050() || message == null) {
            return false;
        }
        return message.toString().contains("10901050");
    }

    public static boolean shouldSkipAdSdkInit() {
        // GwAdSdk.init() is also what initializes rewarded ads, so it can only be skipped
        // when every ad type is blocked.
        return isBlockAds() && isBlockRewardAds() && isFastStart();
    }

    public static boolean shouldBlockAdType(int adTypeValue) {
        if (adTypeValue == AD_TYPE_REWARDED) {
            return isBlockRewardAds();
        }
        return isBlockAds();
    }

    public static void applyFreeAdButtonVisibility(View button) {
        if (button == null) {
            return;
        }
        init(button.getContext());
        if (isHideFreeAdButton()) {
            button.setVisibility(View.GONE);
        }
    }

    /**
     * Hides promotional / clutter sections inside SettingFrag's FragmentSettingBinding.
     */
    public static void applySettingFragCleanup(Object viewDataBinding) {
        if (viewDataBinding == null) {
            return;
        }
        if (isCleanMyPage()) {
            collapseBindingField(viewDataBinding, "rvEquityOrders");
            collapseBindingField(viewDataBinding, "llSvip");
            collapseBindingField(viewDataBinding, "rlCoins");
            collapseBindingField(viewDataBinding, "llCoins");
        }
        if (isHideSupportIcon()) {
            collapseBindingField(viewDataBinding, "ivAiRebot");
        }
    }

    private static void collapseBindingField(Object binding, String fieldName) {
        try {
            Field f = binding.getClass().getField(fieldName);
            Object val = f.get(binding);
            if (val instanceof View) {
                View v = (View) val;
                keepGone(v);
                ViewGroup.LayoutParams lp = v.getLayoutParams();
                if (lp != null) {
                    lp.width = 0;
                    lp.height = 0;
                    v.setLayoutParams(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Hides a view and keeps it hidden when the app later makes it visible again.
     */
    private static void keepGone(final View view) {
        view.setVisibility(View.GONE);
        final ViewTreeObserver.OnPreDrawListener enforcer = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (view.getVisibility() == View.GONE) {
                    return true;
                }
                view.setVisibility(View.GONE);
                return false;
            }
        };
        // Registered only while attached, so a destroyed fragment view is not retained.
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.getViewTreeObserver().addOnPreDrawListener(enforcer);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(enforcer);
            }
        });
        if (view.isAttachedToWindow()) {
            view.getViewTreeObserver().addOnPreDrawListener(enforcer);
        }
    }

    /**
     * Injects a styled "Cài đặt Yoosee Mod" card into SettingFrag and attaches
     * a fallback long-press shortcut to the settings gear icon (sys_set).
     */
    public static void injectSettingsEntry(
            final Context context,
            final View centerAboutView,
            final View llMallView,
            final View sysSetView
    ) {
        if (context == null) {
            return;
        }
        init(context);

        // SettingFrag.initData() runs after this and shows ll_mall again.
        if (llMallView != null && isHideH5Mall()) {
            keepGone(llMallView);
        }

        if (sysSetView != null) {
            sysSetView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    showSettingsDialog(context);
                    return true;
                }
            });
        }

        View anchor = centerAboutView != null ? centerAboutView : llMallView;
        if (anchor == null) {
            return;
        }

        LinearLayout targetContainer = findVerticalLinearLayoutAncestor(anchor);
        if (targetContainer == null) {
            return;
        }

        if (targetContainer.findViewWithTag(ROW_TAG) != null) {
            return;
        }

        LinearLayout card = buildSettingsEntryCard(context);
        card.setTag(ROW_TAG);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettingsDialog(context);
            }
        });

        int insertIndex = findDirectChildIndex(targetContainer, anchor);
        if (insertIndex >= 0) {
            targetContainer.addView(card, insertIndex);
        } else {
            targetContainer.addView(card);
        }
    }

    private static LinearLayout findVerticalLinearLayoutAncestor(View view) {
        ViewParent parent = view.getParent();
        while (parent instanceof ViewGroup) {
            if (parent instanceof LinearLayout) {
                LinearLayout ll = (LinearLayout) parent;
                if (ll.getOrientation() == LinearLayout.VERTICAL) {
                    return ll;
                }
            }
            parent = parent.getParent();
        }
        return null;
    }

    private static int findDirectChildIndex(ViewGroup container, View descendant) {
        View current = descendant;
        while (current != null && current.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) current.getParent();
            if (parent == container) {
                return container.indexOfChild(current);
            }
            current = parent;
        }
        return -1;
    }

    private static LinearLayout buildSettingsEntryCard(Context context) {
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackgroundColor(Color.TRANSPARENT);
        row.setMinimumHeight(dp(context, 54));
        row.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        // Minimalist outline circle icon matching Yoosee's native (?) and (!) icons
        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setShape(GradientDrawable.OVAL);
        iconBg.setColor(Color.TRANSPARENT);
        iconBg.setStroke(Math.max(2, dp(context, 1)), Color.parseColor("#222222"));

        TextView icon = new TextView(context);
        icon.setText("M");
        icon.setTextColor(Color.parseColor("#222222"));
        icon.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        icon.setTypeface(Typeface.DEFAULT_BOLD);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(iconBg);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(context, 22), dp(context, 22));
        iconParams.rightMargin = dp(context, 14);
        icon.setLayoutParams(iconParams);

        // Native regular title text
        TextView title = new TextView(context);
        title.setText(tr(context, "Cài đặt Yoosee Mod", "Yoosee Mod Settings"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTextColor(Color.parseColor("#222222"));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        // Subtle mod version tag on the right
        TextView versionLabel = new TextView(context);
        versionLabel.setText("v" + MOD_VERSION);
        versionLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        versionLabel.setTextColor(Color.parseColor("#99A1B0"));
        versionLabel.setPadding(dp(context, 8), 0, dp(context, 6), 0);

        // Native gray chevron
        TextView chevron = new TextView(context);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        chevron.setTextColor(Color.parseColor("#C0C4CC"));

        row.addView(icon);
        row.addView(title);
        row.addView(versionLabel);
        row.addView(chevron);

        // Subtle hairline divider matching sibling rows
        View divider = new View(context);
        divider.setBackgroundColor(Color.parseColor("#F0F2F5"));
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1) / 2));
        divParams.leftMargin = dp(context, 16);
        divParams.rightMargin = dp(context, 16);
        divider.setLayoutParams(divParams);

        wrapper.addView(row);
        wrapper.addView(divider);
        return wrapper;
    }

    private interface OnToggleListener {
        void onToggle(boolean isChecked);
    }

    public static void showSettingsDialog(final Context context) {
        if (context == null) {
            return;
        }
        init(context);

        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
        }

        final SharedPreferences prefs = getPrefs(context);
        if (prefs == null) {
            return;
        }

        final Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCancelable(true);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_SURFACE);
        root.setFitsSystemWindows(true);

        // 1. Native Yoosee White Top AppBar (Back ‹ | Centered Title | Restart action)
        FrameLayout topBar = new FrameLayout(context);
        topBar.setBackgroundColor(COLOR_CARD);
        topBar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 52)));

        TextView backBtn = new TextView(context);
        backBtn.setText("‹");
        backBtn.setTextColor(COLOR_TEXT_PRIMARY);
        backBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        backBtn.setGravity(Gravity.CENTER);
        backBtn.setPadding(0, 0, 0, dp(context, 3));
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(
                dp(context, 48), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START | Gravity.CENTER_VERTICAL);
        backBtn.setLayoutParams(backLp);
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        TextView barTitle = new TextView(context);
        barTitle.setText(tr(context, "Cài đặt Yoosee Mod", "Yoosee Mod Settings"));
        barTitle.setTextColor(COLOR_TEXT_PRIMARY);
        barTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17);
        barTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        barTitle.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        barTitle.setLayoutParams(titleLp);

        TextView restartAction = new TextView(context);
        restartAction.setText(tr(context, "Khởi động lại", "Restart"));
        restartAction.setTextColor(COLOR_PRIMARY);
        restartAction.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        restartAction.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        restartAction.setGravity(Gravity.CENTER);
        restartAction.setPadding(dp(context, 12), 0, dp(context, 16), 0);
        FrameLayout.LayoutParams restartLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END | Gravity.CENTER_VERTICAL);
        restartAction.setLayoutParams(restartLp);
        restartAction.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                restartApp(context);
            }
        });

        topBar.addView(backBtn);
        topBar.addView(barTitle);
        topBar.addView(restartAction);
        root.addView(topBar);

        View barDivider = new View(context);
        barDivider.setBackgroundColor(COLOR_BORDER);
        barDivider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1) / 2)));
        root.addView(barDivider);

        // 2. Scrollable Native Settings List
        ScrollView scrollView = new ScrollView(context);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(context, 12), dp(context, 12), dp(context, 12), dp(context, 28));

        // MicroG-RE Native Status Card
        boolean microgOk = isMicroGInstalled(context);
        LinearLayout microgCard = buildGroupCard(context);
        addStatusActionRow(
                context,
                microgCard,
                "Morphe MicroG-RE",
                tr(context, "Đăng nhập Google không cần Google Play Services", "Google Sign-In without Google Play Services"),
                microgOk ? tr(context, "Đã sẵn sàng", "Ready") : tr(context, "Chưa cài", "Missing"),
                microgOk ? COLOR_SUCCESS_FG : COLOR_WARN_FG,
                microgOk ? COLOR_SUCCESS_BG : COLOR_WARN_BG,
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openMicroGSettings(context);
                    }
                }
        );
        content.addView(microgCard);

        // Section 1: Ads & Promotions
        content.addView(buildSectionLabel(context, tr(context, "Quảng cáo & Khuyến mãi", "Ads & Promotions")));
        LinearLayout adsCard = buildGroupCard(context);
        addSwitchRow(context, adsCard, prefs, KEY_BLOCK_ADS, true,
                tr(context, "Chặn quảng cáo (Splash & Banner)", "Block ads (Splash & Banner)"),
                tr(context, "Tắt quảng cáo mở app và banner bên thứ 3", "Disable startup ads and third-party banners"), true);
        addSwitchRow(context, adsCard, prefs, KEY_HIDE_PROMO_BANNERS, true,
                tr(context, "Ẩn banner khuyến mãi & icon nổi", "Hide promo banners & floating icons"),
                tr(context, "Ẩn banner mua gói và icon góc phải màn hình", "Hide subscription banners and corner promo icons"), true);
        addSwitchRow(context, adsCard, prefs, KEY_HIDE_PROMO_POPUPS, true,
                tr(context, "Chặn popup quảng bá toàn màn hình", "Block fullscreen promo popups"),
                tr(context, "Tắt popup AI, Cộng đồng, Nhận quà thưởng", "Disable AI upsell, community, and gift popups"), true);
        addSwitchRow(context, adsCard, prefs, KEY_HIDE_H5_MALL, true,
                tr(context, "Ẩn tab H5 / Mall", "Hide H5 / Mall tab"),
                tr(context, "Ẩn mục cửa hàng khuyến mãi trong Của tôi", "Hide promotional store section in Me tab"), true);
        addSwitchRow(context, adsCard, prefs, KEY_HIDE_FREE_AD_BTN, true,
                tr(context, "Ẩn nút \"Bỏ quảng cáo\"", "Hide \"Remove Ads\" button"),
                tr(context, "Ẩn nút mua gói bỏ quảng cáo (FreeAdButton)", "Hide FreeAdButton shortcut"), true);
        addSwitchRow(context, adsCard, prefs, KEY_BLOCK_REWARD_ADS, false,
                tr(context, "Chặn video thưởng (Rewarded Ad)", "Block rewarded video ads"),
                tr(context, "Bật để chặn hẳn và không nạp SDK quảng cáo (cần khởi động lại)", "Turn on to block them and skip the ad SDK (restart required)"), false);
        content.addView(adsCard);

        // Section 2: UI Cleanup
        content.addView(buildSectionLabel(context, tr(context, "Dọn giao diện", "UI Cleanup")));
        LinearLayout uiCard = buildGroupCard(context);
        addSwitchRow(context, uiCard, prefs, KEY_HIDE_CLOUD_BADGES, true,
                tr(context, "Ẩn nhãn \"Đã hết hạn\" / \"Chưa kích hoạt\"", "Hide \"Expired\" / \"Inactive\" badges"),
                tr(context, "Bỏ nhãn đỏ dịch vụ đám mây / 4G trên từng thẻ camera", "Remove red Cloud & 4G badges on camera cards"), true);
        addSwitchRow(context, uiCard, prefs, KEY_CLEAN_MY_PAGE, true,
                tr(context, "Dọn gọn tab Của tôi", "Declutter Me tab"),
                tr(context, "Ẩn thẻ Dịch vụ quyền lợi, Đơn hàng, SVIP và Xu", "Hide Equity Services, Orders, SVIP, and Coins"), true);
        addSwitchRow(context, uiCard, prefs, KEY_HIDE_SUPPORT_ICON, false,
                tr(context, "Ẩn nút tai nghe hỗ trợ / CSKH", "Hide support headset icon"),
                tr(context, "Ẩn icon trợ lý CSKH ở góc trên tab Của tôi", "Hide top-right support/AI assistant icon in Me tab"), false);
        content.addView(uiCard);

        // Section 3: Camera & Player
        content.addView(buildSectionLabel(context, tr(context, "Camera & Trình phát", "Camera & Player")));
        LinearLayout camCard = buildGroupCard(context);
        addSwitchRow(context, camCard, prefs, KEY_REMOVE_WATERMARK, true,
                tr(context, "Bỏ watermark logo Yoosee", "Remove Yoosee watermark"),
                tr(context, "Ảnh chụp & video lưu từ camera không bị đóng dấu logo", "Keep camera snapshots and recordings watermark-free"), true);
        addSwitchRow(context, camCard, prefs, KEY_KEEP_SCREEN_ON, true,
                tr(context, "Giữ màn hình luôn sáng khi xem camera", "Keep screen awake while viewing"),
                tr(context, "Ngăn tự tắt màn hình trong lúc theo dõi trực tiếp / xem lại", "Prevent screen timeout during live view and playback"), true);
        addCustomSwitchRow(context, camCard, isHwDecodeEnabled(),
                tr(context, "Giải mã phần cứng (Hardware Decode)", "Hardware video decoding"),
                tr(context, "Giảm nóng máy và mượt hơn khi xem live / xem lại thẻ nhớ", "Smoother live view & SD playback with lower CPU/heat"),
                true,
                new OnToggleListener() {
                    @Override
                    public void onToggle(boolean isChecked) {
                        setHwDecodeEnabled(isChecked);
                    }
                });
        addCustomSwitchRow(context, camCard, isQPlayerEnabled(),
                tr(context, "Dùng trình phát QPlayer", "Use QPlayer engine"),
                tr(context, "Tùy chọn bộ giải mã thay thế (cần khởi động lại app)", "Alternative playback engine (app restart recommended)"),
                false,
                new OnToggleListener() {
                    @Override
                    public void onToggle(boolean isChecked) {
                        setQPlayerEnabled(isChecked);
                    }
                });
        content.addView(camCard);

        // Section 4: Privacy & System
        content.addView(buildSectionLabel(context, tr(context, "Quyền riêng tư & Hệ thống", "Privacy & System")));
        LinearLayout sysCard = buildGroupCard(context);
        addSwitchRow(context, sysCard, prefs, KEY_FAST_START, true,
                tr(context, "Khởi động nhanh", "Fast start"),
                tr(context, "Bỏ độ trễ 500ms Logo; bỏ nạp SDK quảng cáo nếu chặn cả video thưởng", "Skip 500ms splash hold; skip ad SDK init if rewarded ads are blocked too"), true);
        addSwitchRow(context, sysCard, prefs, KEY_DISABLE_APP_UPDATE, true,
                tr(context, "Tắt kiểm tra & nhắc cập nhật app", "Disable in-app updates"),
                tr(context, "Tránh cập nhật đè làm mất bản patch Yoosee Mod", "Prevent updates from overwriting the patched app"), true);
        addSwitchRow(context, sysCard, prefs, KEY_ALLOW_SCREENSHOTS, true,
                tr(context, "Cho phép chụp màn hình mọi nơi", "Allow screenshots everywhere"),
                tr(context, "Gỡ cờ FLAG_SECURE chặn chụp / quay màn hình", "Clear FLAG_SECURE across app screens"), true);
        addSwitchRow(context, sysCard, prefs, KEY_BLOCK_AD_TRACKING, true,
                tr(context, "Chặn thống kê quảng cáo", "Block ad telemetry"),
                tr(context, "Ngừng upload lịch sử hiển thị quảng cáo lên server", "Stop uploading ad impression logs"), true);
        addSwitchRow(context, sysCard, prefs, KEY_BLOCK_SENSORS_TRACKING, true,
                tr(context, "Chặn tracking SensorsData", "Block SensorsData tracking"),
                tr(context, "Chặn thu thập hành vi bấm nút & màn hình", "Disable screen and click analytics collection"), true);
        addSwitchRow(context, sysCard, prefs, KEY_BLOCK_BG_TRACKING, true,
                tr(context, "Chặn tracking nền (Firebase & Bugly)", "Block background tracking (Firebase & Bugly)"),
                tr(context, "Tắt Firebase Analytics và báo cáo lỗi ngầm Bugly", "Disable Firebase Analytics and Bugly crash reports"), true);
        addSwitchRow(context, sysCard, prefs, KEY_SUPPRESS_ERROR_10901050, true,
                tr(context, "Ẩn lỗi 10901050 & tắt quét clipboard", "Hide error 10901050 & clipboard scan"),
                tr(context, "Chặn thông báo 'Thao tác thất bại(10901050)' và tắt tự đọc bộ nhớ tạm khi mở app", "Suppress 'Operation failed(10901050)' toast and stop auto-reading clipboard on launch"), false);
        content.addView(sysCard);

        // Section 5: Utilities
        content.addView(buildSectionLabel(context, tr(context, "Tiện ích", "Utilities")));
        LinearLayout toolsCard = buildGroupCard(context);
        addActionRow(
                context,
                toolsCard,
                tr(context, "Menu Debug (Yoosee)", "Yoosee Debug Menu"),
                tr(context, "Cài đặt nhà phát triển nội bộ đã Việt hóa", "Localized internal developer settings"),
                null,
                COLOR_TEXT_PRIMARY,
                true,
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dialog.dismiss();
                        openDebugActivity(context);
                    }
                }
        );
        addActionRow(
                context,
                toolsCard,
                tr(context, "Đặt lại cài đặt mặc định", "Reset to defaults"),
                tr(context, "Khôi phục toàn bộ tùy chọn Mod về trạng thái ban đầu", "Restore all Mod toggles to their default values"),
                null,
                COLOR_DANGER,
                false,
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        prefs.edit().clear().apply();
                        setQPlayerEnabled(false);
                        syncLegacyHwDecode(isDefaultHwDecodeEnabled());
                        dialog.dismiss();
                        Toast.makeText(context, tr(context, "Đã đặt lại cài đặt mặc định", "Settings reset to defaults"), Toast.LENGTH_SHORT).show();
                        showSettingsDialog(context);
                    }
                }
        );
        content.addView(toolsCard);

        // Section 6: About & GitHub Credit
        content.addView(buildSectionLabel(context, tr(context, "Giới thiệu", "About")));
        LinearLayout aboutCard = buildGroupCard(context);
        addActionRow(
                context,
                aboutCard,
                tr(context, "Phiên bản Mod", "Mod Version"),
                null,
                "v" + MOD_VERSION,
                COLOR_TEXT_PRIMARY,
                false,
                true,
                null
        );
        addActionRow(
                context,
                aboutCard,
                tr(context, "Tác giả", "Developer"),
                null,
                "@" + GITHUB_AUTHOR,
                COLOR_TEXT_PRIMARY,
                true,
                true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openUrl(context, GITHUB_PROFILE_URL);
                    }
                }
        );
        addActionRow(
                context,
                aboutCard,
                tr(context, "Mã nguồn GitHub", "GitHub Repository"),
                null,
                "yoosee-morphe-patches",
                COLOR_TEXT_PRIMARY,
                true,
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openUrl(context, GITHUB_REPO_URL);
                    }
                }
        );
        content.addView(aboutCard);

        TextView footerNote = new TextView(context);
        footerNote.setText(tr(context,
                "Thay đổi được lưu tự động • Khởi động lại app để áp dụng đầy đủ\nYoosee Morphe Patches v" + MOD_VERSION + " • GitHub: @" + GITHUB_AUTHOR,
                "Changes save automatically • Restart app to apply all\nYoosee Morphe Patches v" + MOD_VERSION + " • GitHub: @" + GITHUB_AUTHOR));
        footerNote.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        footerNote.setTextColor(COLOR_TEXT_SECONDARY);
        footerNote.setGravity(Gravity.CENTER);
        footerNote.setLineSpacing(dp(context, 3), 1.0f);
        footerNote.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 6));
        content.addView(footerNote);

        scrollView.addView(content);
        root.addView(scrollView);

        dialog.setContentView(root);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(COLOR_SURFACE));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(COLOR_CARD);
            View decor = window.getDecorView();
            if (decor != null) {
                int flags = decor.getSystemUiVisibility();
                decor.setSystemUiVisibility(flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            }
        }

        dialog.show();
    }

    private static TextView buildSectionLabel(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        tv.setTextColor(COLOR_SECTION_TITLE);
        tv.setPadding(dp(context, 8), dp(context, 12), dp(context, 8), dp(context, 6));
        return tv;
    }

    private static LinearLayout buildGroupCard(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(COLOR_CARD, Color.TRANSPARENT, 0, dp(context, 12)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = dp(context, 4);
        card.setLayoutParams(params);
        return card;
    }

    private static void addDivider(Context context, LinearLayout card) {
        View divider = new View(context);
        divider.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1) / 2));
        divParams.leftMargin = dp(context, 16);
        divParams.rightMargin = dp(context, 16);
        divider.setLayoutParams(divParams);
        card.addView(divider);
    }

    private static void addStatusActionRow(
            Context context,
            LinearLayout card,
            String title,
            String subtitle,
            String badgeText,
            int badgeFg,
            int badgeBg,
            boolean withDivider,
            View.OnClickListener listener
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 56));
        row.setPadding(dp(context, 16), dp(context, 13), dp(context, 14), dp(context, 13));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        textParams.rightMargin = dp(context, 10);
        textCol.setLayoutParams(textParams);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTextColor(COLOR_TEXT_PRIMARY);
        textCol.addView(titleView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(context);
            subView.setText(subtitle);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            subView.setTextColor(COLOR_TEXT_SECONDARY);
            subView.setPadding(0, dp(context, 2), 0, 0);
            textCol.addView(subView);
        }

        TextView badge = new TextView(context);
        badge.setText(badgeText);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        badge.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        badge.setTextColor(badgeFg);
        badge.setBackground(roundedRect(badgeBg, Color.TRANSPARENT, 0, dp(context, 10)));
        badge.setPadding(dp(context, 9), dp(context, 3), dp(context, 9), dp(context, 3));

        TextView chevron = new TextView(context);
        chevron.setText("›");
        chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        chevron.setTextColor(COLOR_CHEVRON);
        chevron.setPadding(dp(context, 8), 0, 0, dp(context, 1));

        row.addView(textCol);
        row.addView(badge);
        row.addView(chevron);
        if (listener != null) {
            row.setOnClickListener(listener);
        }
        card.addView(row);
        if (withDivider) {
            addDivider(context, card);
        }
    }

    private static void addActionRow(
            Context context,
            LinearLayout card,
            String title,
            String subtitle,
            String rightValue,
            int titleColor,
            boolean showChevron,
            boolean withDivider,
            View.OnClickListener listener
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 52));
        row.setPadding(dp(context, 16), dp(context, 13), dp(context, 14), dp(context, 13));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        textParams.rightMargin = dp(context, 10);
        textCol.setLayoutParams(textParams);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTextColor(titleColor);
        textCol.addView(titleView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(context);
            subView.setText(subtitle);
            subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            subView.setTextColor(COLOR_TEXT_SECONDARY);
            subView.setPadding(0, dp(context, 2), 0, 0);
            textCol.addView(subView);
        }

        row.addView(textCol);

        if (rightValue != null && !rightValue.isEmpty()) {
            TextView valView = new TextView(context);
            valView.setText(rightValue);
            valView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            valView.setTextColor(COLOR_TEXT_SECONDARY);
            valView.setPadding(dp(context, 4), 0, showChevron ? dp(context, 6) : 0, 0);
            row.addView(valView);
        }

        if (showChevron) {
            TextView chevron = new TextView(context);
            chevron.setText("›");
            chevron.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            chevron.setTextColor(COLOR_CHEVRON);
            chevron.setPadding(0, 0, 0, dp(context, 1));
            row.addView(chevron);
        }

        if (listener != null) {
            row.setOnClickListener(listener);
        }
        card.addView(row);
        if (withDivider) {
            addDivider(context, card);
        }
    }

    private static void addSwitchRow(
            Context context,
            LinearLayout card,
            final SharedPreferences prefs,
            final String key,
            boolean defaultValue,
            String title,
            String subtitle,
            boolean withDivider
    ) {
        addCustomSwitchRow(
                context,
                card,
                prefs.getBoolean(key, defaultValue),
                title,
                subtitle,
                withDivider,
                new OnToggleListener() {
                    @Override
                    public void onToggle(boolean isChecked) {
                        prefs.edit().putBoolean(key, isChecked).apply();
                    }
                }
        );
    }

    private static void addCustomSwitchRow(
            final Context context,
            LinearLayout card,
            boolean initialValue,
            String title,
            String subtitle,
            boolean withDivider,
            final OnToggleListener listener
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 56));
        row.setPadding(dp(context, 16), dp(context, 12), dp(context, 14), dp(context, 12));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        textParams.rightMargin = dp(context, 12);
        textCol.setLayoutParams(textParams);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        titleView.setTextColor(COLOR_TEXT_PRIMARY);

        TextView subView = new TextView(context);
        subView.setText(subtitle);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        subView.setTextColor(COLOR_TEXT_SECONDARY);
        subView.setPadding(0, dp(context, 2), 0, 0);

        textCol.addView(titleView);
        textCol.addView(subView);

        // Native Yoosee-blue pill toggle switch
        final int trackW = dp(context, 46);
        final int trackH = dp(context, 26);
        final int thumbSize = dp(context, 22);
        final int inset = dp(context, 2);
        final float travel = trackW - thumbSize - inset * 2;

        final FrameLayout toggleTrack = new FrameLayout(context);
        toggleTrack.setLayoutParams(new LinearLayout.LayoutParams(trackW, trackH));
        toggleTrack.setBackground(roundedRect(initialValue ? COLOR_PRIMARY : COLOR_SWITCH_OFF, Color.TRANSPARENT, 0, trackH / 2));

        final View thumb = new View(context);
        FrameLayout.LayoutParams thumbLp = new FrameLayout.LayoutParams(thumbSize, thumbSize, Gravity.START | Gravity.CENTER_VERTICAL);
        thumbLp.leftMargin = inset;
        thumb.setLayoutParams(thumbLp);
        thumb.setBackground(roundedRect(Color.WHITE, Color.TRANSPARENT, 0, thumbSize / 2));
        thumb.setElevation(dp(context, 1));
        thumb.setTranslationX(initialValue ? travel : 0f);
        toggleTrack.addView(thumb);

        final boolean[] state = new boolean[]{initialValue};
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean next = !state[0];
                state[0] = next;
                toggleTrack.setBackground(roundedRect(next ? COLOR_PRIMARY : COLOR_SWITCH_OFF, Color.TRANSPARENT, 0, trackH / 2));
                thumb.animate().translationX(next ? travel : 0f).setDuration(140).start();
                if (listener != null) {
                    listener.onToggle(next);
                }
            }
        });

        row.addView(textCol);
        row.addView(toggleTrack);
        card.addView(row);

        if (withDivider) {
            addDivider(context, card);
        }
    }

    private static void openUrl(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(context, url, Toast.LENGTH_LONG).show();
        }
    }

    private static void openMicroGSettings(Context context) {
        if (!isMicroGInstalled(context)) {
            showMicroGRequiredDialog(context);
            return;
        }
        try {
            Intent intent = new Intent();
            intent.setComponent(new ComponentName(MICROG_PACKAGE, MICROG_SETTINGS_ACTIVITY));
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            showMicroGRequiredDialog(context);
        }
    }

    private static void openDebugActivity(Context context) {
        try {
            Class<?> debugCls = Class.forName("com.jwkj.impl_debug.ComposeDebugActivity");
            Intent intent = new Intent(context, debugCls);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(context, tr(context, "Không mở được menu Debug: ", "Failed to open Debug menu: ") + t.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private static void restartApp(Context context) {
        try {
            PackageManager pm = context.getPackageManager();
            Intent launchIntent = pm.getLaunchIntentForPackage(context.getPackageName());
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                context.startActivity(launchIntent);
            }
            if (context instanceof Activity) {
                ((Activity) context).finishAffinity();
            }
            android.os.Process.killProcess(android.os.Process.myPid());
        } catch (Throwable t) {
            Toast.makeText(context, tr(context, "Hãy đóng và mở lại app thủ công.", "Please close and reopen the app manually."), Toast.LENGTH_SHORT).show();
        }
    }

    private static GradientDrawable roundedRect(int fillColor, int strokeColor, int strokeWidth, int radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setColor(fillColor);
        d.setCornerRadius(radiusPx);
        if (strokeWidth > 0) {
            d.setStroke(strokeWidth, strokeColor);
        }
        return d;
    }

    private static GradientDrawable gradientRect(int startColor, int endColor, int radiusPx) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{startColor, endColor}
        );
        d.setCornerRadius(radiusPx);
        return d;
    }

    private static int dp(Context context, int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                context.getResources().getDisplayMetrics()
        ));
    }
}
