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
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.util.Locale;

/**
 * Runtime settings store, Activity lifecycle window-flag hooks, MicroG-RE helper,
 * and modern in-app Mod Settings UI for Yoosee Morphe Patches.
 */
public final class YooseeModSettings {
    private static final String PREFS_NAME = "morphe_yoosee_mod";
    private static final String ROW_TAG = "morphe_yoosee_mod_row";
    private static final String MOD_VERSION = "1.3.0";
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

    // Privacy & System
    public static final String KEY_FAST_START = "fast_start";
    public static final String KEY_BLOCK_AD_TRACKING = "block_ad_tracking";
    public static final String KEY_BLOCK_SENSORS_TRACKING = "block_sensors_tracking";
    public static final String KEY_BLOCK_BG_TRACKING = "block_bg_tracking";
    public static final String KEY_DISABLE_APP_UPDATE = "disable_app_update";
    public static final String KEY_ALLOW_SCREENSHOTS = "allow_screenshots";

    // GwellAdType.INTEGRAL_INCENTIVE_AD_TYPE.value == 6
    private static final int AD_TYPE_REWARDED = 6;

    // Color palette matching Yoosee's modern blue UI
    private static final int COLOR_PRIMARY = Color.parseColor("#1677FF");
    private static final int COLOR_PRIMARY_LIGHT = Color.parseColor("#4096FF");
    private static final int COLOR_SURFACE = Color.parseColor("#F4F6FA");
    private static final int COLOR_CARD = Color.parseColor("#FFFFFF");
    private static final int COLOR_BORDER = Color.parseColor("#E6ECF5");
    private static final int COLOR_DIVIDER = Color.parseColor("#EEF2F7");
    private static final int COLOR_TEXT_PRIMARY = Color.parseColor("#1A2233");
    private static final int COLOR_TEXT_SECONDARY = Color.parseColor("#6B778C");
    private static final int COLOR_SECTION_TITLE = Color.parseColor("#52607A");
    private static final int COLOR_SUCCESS_BG = Color.parseColor("#E6F7EE");
    private static final int COLOR_SUCCESS_FG = Color.parseColor("#0F8A4B");
    private static final int COLOR_WARN_BG = Color.parseColor("#FFF4E5");
    private static final int COLOR_WARN_FG = Color.parseColor("#B55D00");

    private static volatile Context appContext;
    private static volatile boolean lifecycleRegistered;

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
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                    applyWindowFlags(activity);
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

    public static boolean shouldSkipAdSdkInit() {
        return isBlockAds() && isFastStart();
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
                v.setVisibility(View.GONE);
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

        if (llMallView != null && isHideH5Mall()) {
            llMallView.setVisibility(View.GONE);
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
        root.setBackground(roundedRect(COLOR_SURFACE, COLOR_BORDER, dp(context, 1), dp(context, 22)));
        root.setClipToOutline(true);

        // 1. Gradient Header
        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setBackground(topRoundedGradient(COLOR_PRIMARY, COLOR_PRIMARY_LIGHT, dp(context, 22)));
        header.setPadding(dp(context, 20), dp(context, 18), dp(context, 20), dp(context, 16));

        LinearLayout headerTop = new LinearLayout(context);
        headerTop.setOrientation(LinearLayout.HORIZONTAL);
        headerTop.setGravity(Gravity.CENTER_VERTICAL);

        TextView headerTitle = new TextView(context);
        headerTitle.setText("Yoosee Mod");
        headerTitle.setTextColor(Color.WHITE);
        headerTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
        headerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        headerTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));

        TextView versionChip = new TextView(context);
        versionChip.setText("Morphe • v" + MOD_VERSION);
        versionChip.setTextColor(Color.WHITE);
        versionChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        versionChip.setTypeface(Typeface.DEFAULT_BOLD);
        versionChip.setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 4));
        versionChip.setBackground(roundedRect(Color.parseColor("#33FFFFFF"), Color.TRANSPARENT, 0, dp(context, 20)));

        headerTop.addView(headerTitle);
        headerTop.addView(versionChip);

        TextView headerSub = new TextView(context);
        headerSub.setText(tr(context,
                "Lưu tự động khi gạt • Khởi động lại app để áp dụng đầy đủ",
                "Changes save automatically • Restart app to apply all"));
        headerSub.setTextColor(Color.parseColor("#DCEBFF"));
        headerSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        headerSub.setPadding(0, dp(context, 4), 0, dp(context, 10));

        boolean microgOk = isMicroGInstalled(context);
        TextView microgPill = new TextView(context);
        microgPill.setText(microgOk
                ? tr(context, "● MicroG-RE: Đã sẵn sàng  (Mở cài đặt ▸)", "● MicroG-RE: Ready  (Open settings ▸)")
                : tr(context, "● Chưa cài MicroG-RE  (Nhấn để tải ▸)", "● MicroG-RE not installed  (Tap to download ▸)"));
        microgPill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        microgPill.setTypeface(Typeface.DEFAULT_BOLD);
        microgPill.setTextColor(microgOk ? COLOR_SUCCESS_FG : COLOR_WARN_FG);
        microgPill.setBackground(roundedRect(microgOk ? COLOR_SUCCESS_BG : COLOR_WARN_BG, Color.TRANSPARENT, 0, dp(context, 12)));
        microgPill.setPadding(dp(context, 12), dp(context, 6), dp(context, 12), dp(context, 6));
        microgPill.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        microgPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openMicroGSettings(context);
            }
        });

        header.addView(headerTop);
        header.addView(headerSub);
        header.addView(microgPill);
        root.addView(header);

        // 2. Scrollable Content
        ScrollView scrollView = new ScrollView(context);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));

        // Section 1: Ads & Promotions
        content.addView(buildSectionLabel(context, tr(context, "QUẢNG CÁO & KHUYẾN MÃI", "ADS & PROMOTIONS")));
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
                tr(context, "Tắt mặc định để vẫn nhận điểm thưởng nếu cần", "Off by default so optional rewards keep working"), false);
        content.addView(adsCard);

        // Section 2: UI Cleanup
        content.addView(buildSectionLabel(context, tr(context, "DỌN GIAO DIỆN", "UI CLEANUP")));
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
        content.addView(buildSectionLabel(context, tr(context, "CAMERA & TRÌNH PHÁT", "CAMERA & PLAYER")));
        LinearLayout camCard = buildGroupCard(context);
        addSwitchRow(context, camCard, prefs, KEY_REMOVE_WATERMARK, true,
                tr(context, "Bỏ watermark logo Yoosee", "Remove Yoosee watermark"),
                tr(context, "Ảnh chụp & video lưu từ camera không bị đóng dấu logo", "Keep camera snapshots and recordings watermark-free"), true);
        addSwitchRow(context, camCard, prefs, KEY_KEEP_SCREEN_ON, true,
                tr(context, "Giữ màn hình luôn sáng khi xem camera", "Keep screen awake while viewing"),
                tr(context, "Ngăn tự tắt màn hình trong lúc theo dõi trực tiếp / xem lại", "Prevent screen timeout during live view and playback"), false);
        content.addView(camCard);

        // Section 4: Privacy & System
        content.addView(buildSectionLabel(context, tr(context, "QUYỀN RIÊNG TƯ & HỆ THỐNG", "PRIVACY & SYSTEM")));
        LinearLayout sysCard = buildGroupCard(context);
        addSwitchRow(context, sysCard, prefs, KEY_FAST_START, true,
                tr(context, "Khởi động nhanh", "Fast start"),
                tr(context, "Bỏ qua nạp SDK quảng cáo lúc mở app, giảm RAM/pin", "Skip ad SDK init on launch to save RAM and battery"), true);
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
                tr(context, "Tắt Firebase Analytics và báo cáo lỗi ngầm Bugly", "Disable Firebase Analytics and Bugly crash reports"), false);
        content.addView(sysCard);

        // Section 5: Tools
        content.addView(buildSectionLabel(context, tr(context, "CÔNG CỤ NHANH", "QUICK TOOLS")));
        LinearLayout toolsRow = new LinearLayout(context);
        toolsRow.setOrientation(LinearLayout.HORIZONTAL);
        toolsRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams toolsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        toolsParams.bottomMargin = dp(context, 4);
        toolsRow.setLayoutParams(toolsParams);

        toolsRow.addView(buildToolButton(context, "MicroG", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openMicroGSettings(context);
            }
        }));
        toolsRow.addView(buildToolButton(context, "Debug", new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                openDebugActivity(context);
            }
        }));
        toolsRow.addView(buildToolButton(context, tr(context, "Mặc định", "Reset"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                prefs.edit().clear().apply();
                dialog.dismiss();
                Toast.makeText(context, tr(context, "Đã đặt lại cài đặt mặc định", "Settings reset to defaults"), Toast.LENGTH_SHORT).show();
                showSettingsDialog(context);
            }
        }));
        content.addView(toolsRow);

        scrollView.addView(content);
        root.addView(scrollView);

        // 3. Footer Action Bar
        View footerDivider = new View(context);
        footerDivider.setBackgroundColor(COLOR_DIVIDER);
        footerDivider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 1)));
        root.addView(footerDivider);

        LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        footer.setBackgroundColor(COLOR_CARD);
        footer.setPadding(dp(context, 14), dp(context, 12), dp(context, 14), dp(context, 12));

        TextView closeBtn = new TextView(context);
        closeBtn.setText(tr(context, "Đóng", "Close"));
        closeBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        closeBtn.setTextColor(COLOR_TEXT_SECONDARY);
        closeBtn.setTypeface(Typeface.DEFAULT_BOLD);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setBackground(roundedRect(COLOR_SURFACE, COLOR_BORDER, dp(context, 1), dp(context, 12)));
        closeBtn.setPadding(dp(context, 16), dp(context, 11), dp(context, 16), dp(context, 11));
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        closeParams.rightMargin = dp(context, 8);
        closeBtn.setLayoutParams(closeParams);
        closeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        TextView restartBtn = new TextView(context);
        restartBtn.setText(tr(context, "Khởi động lại app", "Restart app"));
        restartBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        restartBtn.setTextColor(Color.WHITE);
        restartBtn.setTypeface(Typeface.DEFAULT_BOLD);
        restartBtn.setGravity(Gravity.CENTER);
        restartBtn.setBackground(gradientRect(COLOR_PRIMARY, COLOR_PRIMARY_LIGHT, dp(context, 12)));
        restartBtn.setPadding(dp(context, 16), dp(context, 11), dp(context, 16), dp(context, 11));
        restartBtn.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f));
        restartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                restartApp(context);
            }
        });

        footer.addView(closeBtn);
        footer.addView(restartBtn);
        root.addView(footer);

        dialog.setContentView(root);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            int width = Math.min((int) (dm.widthPixels * 0.92f), dp(context, 420));
            int maxHeight = (int) (dm.heightPixels * 0.85f);
            window.setLayout(width, maxHeight);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.gravity = Gravity.CENTER;
            window.setAttributes(lp);
        }

        dialog.show();
    }

    private static TextView buildSectionLabel(Context context, String text) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTextColor(COLOR_SECTION_TITLE);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setLetterSpacing(0.06f);
        tv.setPadding(dp(context, 6), dp(context, 8), dp(context, 6), dp(context, 6));
        return tv;
    }

    private static LinearLayout buildGroupCard(Context context) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedRect(COLOR_CARD, COLOR_BORDER, dp(context, 1), dp(context, 14)));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.bottomMargin = dp(context, 6);
        card.setLayoutParams(params);
        return card;
    }

    private static void addSwitchRow(
            Context context,
            LinearLayout card,
            final SharedPreferences prefs,
            final String key,
            boolean defaultValue,
            String title,
            String subtitle,
            boolean addDivider
    ) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(context, 14), dp(context, 11), dp(context, 12), dp(context, 11));

        LinearLayout textCol = new LinearLayout(context);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        textParams.rightMargin = dp(context, 10);
        textCol.setLayoutParams(textParams);

        TextView titleView = new TextView(context);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        titleView.setTextColor(COLOR_TEXT_PRIMARY);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);

        TextView subView = new TextView(context);
        subView.setText(subtitle);
        subView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        subView.setTextColor(COLOR_TEXT_SECONDARY);
        subView.setPadding(0, dp(context, 2), 0, 0);

        textCol.addView(titleView);
        textCol.addView(subView);

        final Switch sw = new Switch(context);
        sw.setChecked(prefs.getBoolean(key, defaultValue));
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                prefs.edit().putBoolean(key, isChecked).apply();
            }
        });

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sw.setChecked(!sw.isChecked());
            }
        });

        row.addView(textCol);
        row.addView(sw);
        card.addView(row);

        if (addDivider) {
            View divider = new View(context);
            divider.setBackgroundColor(COLOR_DIVIDER);
            LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 1));
            divParams.leftMargin = dp(context, 14);
            divParams.rightMargin = dp(context, 14);
            divider.setLayoutParams(divParams);
            card.addView(divider);
        }
    }

    private static TextView buildToolButton(Context context, String label, View.OnClickListener listener) {
        TextView btn = new TextView(context);
        btn.setText(label);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        btn.setTextColor(COLOR_PRIMARY);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(roundedRect(COLOR_CARD, COLOR_BORDER, dp(context, 1), dp(context, 12)));
        btn.setPadding(dp(context, 8), dp(context, 10), dp(context, 8), dp(context, 10));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        params.setMargins(dp(context, 3), 0, dp(context, 3), 0);
        btn.setLayoutParams(params);
        btn.setOnClickListener(listener);
        return btn;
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

    private static GradientDrawable topRoundedGradient(int startColor, int endColor, int radiusPx) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{startColor, endColor}
        );
        d.setCornerRadii(new float[]{radiusPx, radiusPx, radiusPx, radiusPx, 0, 0, 0, 0});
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
