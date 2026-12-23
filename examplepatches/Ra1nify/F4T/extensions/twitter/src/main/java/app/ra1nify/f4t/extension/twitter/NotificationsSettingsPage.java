package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Notifications settings page combining system permission status, Harpy-native
 * in-app alert preferences, and honest handoffs to X-managed notification pages.
 */
final class NotificationsSettingsPage implements HarpyPage {

    interface Host {
        void onNotificationsSettingsBack();

        void openWebSettings(String url);
    }

    private static final String PREFS = "f4t_harpy";
    private static final String KEY_IN_APP_BANNER = "inAppNotifBanner";
    private static final String KEY_DM_RETURN_BANNER = "dmReturnBanner";
    private static final String KEY_QUIET_HOURS = "quietHoursEnabled";
    private static final String PERM_POST_NOTIFICATIONS =
            "android.permission.POST_NOTIFICATIONS";
    private static final int REQ_POST_NOTIFICATIONS = 4301;

    private static final String URL_PUSH = "https://x.com/settings/push_notifications";
    private static final String URL_EMAIL = "https://x.com/settings/email_notifications";
    private static final String URL_SMS = "https://x.com/settings/sms_notifications";
    private static final String URL_FILTERS =
            "https://x.com/settings/notifications/filters";
    private static final String URL_MUTED =
            "https://x.com/settings/notifications/advanced_filters";

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;

    private ScrollView rootView;
    private LinearLayout content;
    private LinearLayout permissionContainer;
    private boolean lastPermissionEnabled;
    private boolean requestedRuntimePerm;

    NotificationsSettingsPage(Activity activity, Host host, HarpyTheme theme,
                              int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = topInsetPx;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        rootView = scroll;
        buildContent();
        return rootView;
    }

    @Override
    public void onShow() {
        if (permissionContainer == null) return;
        boolean enabled = areSystemNotificationsEnabled();
        if (enabled != lastPermissionEnabled) {
            renderPermissionBanner();
        }
    }

    @Override
    public boolean onBackPressed() {
        if (host != null) {
            host.onNotificationsSettingsBack();
        }
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (content == null) return;
        int y = rootView != null ? rootView.getScrollY() : 0;
        content.removeAllViews();
        buildContent();
        if (rootView != null) rootView.scrollTo(0, y);
    }

    private void buildContent() {
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        content.addView(buildHeader(), topMarginParams(12));

        // 1. System permission banner
        permissionContainer = new LinearLayout(activity);
        permissionContainer.setOrientation(LinearLayout.VERTICAL);
        content.addView(permissionContainer, topMarginParams(12));
        renderPermissionBanner();

        // 2. In-app alerts (Harpy native)
        content.addView(buildSectionLabel(
                HarpyI18n.t("notifications_settings.in_app_section", "in-app alerts")),
                topMarginParams(20));
        content.addView(buildSectionHint(
                HarpyI18n.t("notifications_settings.in_app_hint",
                        "Stored locally on this device by Harpy.")),
                topMarginParams(4));

        content.addView(buildPrefSwitchRow(
                HarpyIcons.Icon.INFO,
                HarpyI18n.t("notifications_settings.in_app_banner",
                        "In-app notification banner"),
                HarpyI18n.t("notifications_settings.in_app_banner_desc",
                        "Show a top banner for new mentions and notifications while using the app"),
                KEY_IN_APP_BANNER,
                true),
                topMarginParams(10));

        content.addView(buildPrefSwitchRow(
                HarpyIcons.Icon.BUBBLE_LEFT,
                HarpyI18n.t("notifications_settings.dm_return_banner",
                        "Unread DM return banner"),
                HarpyI18n.t("notifications_settings.dm_return_banner_desc",
                        "Remind you about unread direct messages when returning to the app"),
                KEY_DM_RETURN_BANNER,
                true),
                topMarginParams(10));

        content.addView(buildPrefSwitchRow(
                HarpyIcons.Icon.MOON,
                HarpyI18n.t("notifications_settings.quiet_hours",
                        "Quiet hours (23:00–07:00)"),
                HarpyI18n.t("notifications_settings.quiet_hours_desc",
                        "Mute in-app banners overnight between 23:00 and 07:00"),
                KEY_QUIET_HOURS,
                false),
                topMarginParams(10));

        content.addView(buildPreviewBannerButton(), topMarginParams(12));

        // 3. Notification channels & filters (X-managed handoffs)
        content.addView(buildSectionLabel(
                HarpyI18n.t("notifications_settings.x_section",
                        "channels & filters")),
                topMarginParams(24));
        content.addView(buildSectionHint(
                HarpyI18n.t("notifications_settings.x_hint",
                        "Server-side notification channels and filters are configured directly in X.")),
                topMarginParams(4));

        content.addView(buildWebHandoffRow(
                HarpyIcons.Icon.SEND,
                HarpyI18n.t("notifications_settings.push", "Push notifications"),
                HarpyI18n.t("notifications_settings.push_desc",
                        "Manage push alerts for likes, reposts, replies and more in X"),
                URL_PUSH),
                topMarginParams(10));

        content.addView(buildWebHandoffRow(
                HarpyIcons.Icon.EDIT,
                HarpyI18n.t("notifications_settings.email", "Email notifications"),
                HarpyI18n.t("notifications_settings.email_desc",
                        "Control email digests and activity alerts in X"),
                URL_EMAIL),
                topMarginParams(10));

        content.addView(buildWebHandoffRow(
                HarpyIcons.Icon.PHONE,
                HarpyI18n.t("notifications_settings.sms", "SMS notifications"),
                HarpyI18n.t("notifications_settings.sms_desc",
                        "Configure text message notifications in X"),
                URL_SMS),
                topMarginParams(10));

        content.addView(buildWebHandoffRow(
                HarpyIcons.Icon.FILTER,
                HarpyI18n.t("notifications_settings.filters", "Notification filters"),
                HarpyI18n.t("notifications_settings.filters_desc",
                        "Adjust quality filter and account-based filtering in X"),
                URL_FILTERS),
                topMarginParams(10));

        content.addView(buildWebHandoffRow(
                HarpyIcons.Icon.EYE_SLASH,
                HarpyI18n.t("notifications_settings.muted", "Muted notifications"),
                HarpyI18n.t("notifications_settings.muted_desc",
                        "Mute notifications from accounts you do not follow or without verified info"),
                URL_MUTED),
                topMarginParams(10));
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);
        header.setMinimumHeight(dp(56));

        ImageView back = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        back.setScaleType(ImageView.ScaleType.CENTER);
        HarpyA11y.button(back, HarpyI18n.t("common.back", "Back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) {
                    host.onNotificationsSettingsBack();
                }
            }
        });
        header.addView(back, new FrameLayout.LayoutParams(
                dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("notifications_settings.title", "notifications"));
        title.setTextSize(20);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setPadding(dp(48), 0, dp(48), 0);
        header.addView(title, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        return header;
    }

    private void renderPermissionBanner() {
        if (permissionContainer == null) return;
        permissionContainer.removeAllViews();

        boolean enabled = areSystemNotificationsEnabled();
        lastPermissionEnabled = enabled;

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));

        int accentColor = enabled ? theme.retweet : theme.error;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(accentColor, 0x1A));
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(accentColor, 0x66));
        card.setBackground(bg);

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView icon = HarpyIcons.create(activity,
                enabled ? HarpyIcons.Icon.CHECK : HarpyIcons.Icon.INFO,
                dp(20), accentColor);
        HarpyA11y.decorative(icon);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(24), dp(24));
        topRow.addView(icon, iconLp);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(activity);
        titleView.setText(enabled
                ? HarpyI18n.t("notifications_settings.perm_enabled",
                        "System notifications enabled")
                : HarpyI18n.t("notifications_settings.perm_disabled",
                        "System notifications disabled"));
        titleView.setTextSize(15);
        titleView.setTypeface(Fonts.comfortaa(activity, true));
        titleView.setTextColor(accentColor);
        texts.addView(titleView);

        TextView descView = new TextView(activity);
        descView.setText(enabled
                ? HarpyI18n.t("notifications_settings.perm_enabled_desc",
                        "Android allows notifications from this app.")
                : HarpyI18n.t("notifications_settings.perm_disabled_desc",
                        "Enable notifications in Android system settings to receive push alerts."));
        descView.setTextSize(13);
        descView.setTypeface(Fonts.openSans(activity, false));
        descView.setTextColor(theme.text);
        texts.addView(descView, topMarginParams(2));

        LinearLayout.LayoutParams textsLp = new LinearLayout.LayoutParams(0, -2, 1f);
        textsLp.leftMargin = dp(12);
        topRow.addView(texts, textsLp);

        if (enabled) {
            TextView manageBtn = HarpyButtons.text(activity, theme,
                    HarpyI18n.t("notifications_settings.perm_manage", "Manage"),
                    accentColor,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openSystemNotificationSettings();
                        }
                    });
            HarpyA11y.button(manageBtn,
                    HarpyI18n.t("notifications_settings.perm_manage", "Manage"));
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(-2, -2);
            btnLp.leftMargin = dp(8);
            topRow.addView(manageBtn, btnLp);
        }

        card.addView(topRow);

        if (!enabled) {
            TextView openBtn = HarpyButtons.elevated(activity, theme,
                    HarpyI18n.t("notifications_settings.perm_open_settings",
                            "Open notification settings"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            requestPermissionOrOpenSettings();
                        }
                    });
            HarpyA11y.button(openBtn,
                    HarpyI18n.t("notifications_settings.perm_open_settings",
                            "Open notification settings"));
            LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(-1, -2);
            btnLp.topMargin = dp(12);
            card.addView(openBtn, btnLp);
        }

        permissionContainer.addView(card);
    }

    private boolean areSystemNotificationsEnabled() {
        if (activity == null) return false;
        boolean nmEnabled = true;
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                NotificationManager nm = (NotificationManager)
                        activity.getSystemService(Context.NOTIFICATION_SERVICE);
                nmEnabled = nm != null && nm.areNotificationsEnabled();
            } catch (Throwable ignored) {
                nmEnabled = false;
            }
        }
        if (!nmEnabled) return false;
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                return activity.checkSelfPermission(PERM_POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED;
            } catch (Throwable ignored) {
                return false;
            }
        }
        return true;
    }

    private boolean isPostNotificationsMissing() {
        if (activity == null || Build.VERSION.SDK_INT < 33) return false;
        try {
            return activity.checkSelfPermission(PERM_POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void requestPermissionOrOpenSettings() {
        if (activity == null) return;
        if (Build.VERSION.SDK_INT >= 33 && !requestedRuntimePerm
                && isPostNotificationsMissing()) {
            requestedRuntimePerm = true;
            try {
                activity.requestPermissions(
                        new String[]{PERM_POST_NOTIFICATIONS},
                        REQ_POST_NOTIFICATIONS);
                return;
            } catch (Throwable ignored) {
                // Fall back to system settings if the runtime prompt fails.
            }
        }
        openSystemNotificationSettings();
    }

    private void openSystemNotificationSettings() {
        if (activity == null) return;
        String pkg = activity.getPackageName();
        try {
            Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            if (Build.VERSION.SDK_INT >= 26) {
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, pkg);
            } else {
                intent.putExtra("app_package", pkg);
                if (activity.getApplicationInfo() != null) {
                    intent.putExtra("app_uid", activity.getApplicationInfo().uid);
                }
            }
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(intent);
            return;
        } catch (Throwable ignored) {
        }
        try {
            Intent fallback = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            fallback.setData(Uri.fromParts("package", pkg, null));
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            activity.startActivity(fallback);
        } catch (Throwable ignored) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("notifications_settings.open_sys_failed",
                            "Could not open system notification settings"),
                    false);
        }
    }

    private View buildSectionLabel(String text) {
        TextView label = new TextView(activity);
        label.setText(text);
        label.setTextSize(14);
        label.setTypeface(Fonts.comfortaa(activity, true));
        label.setTextColor(theme.accent);
        label.setPadding(dp(4), 0, dp(4), 0);
        return label;
    }

    private View buildSectionHint(String text) {
        TextView hint = new TextView(activity);
        hint.setText(text);
        hint.setTextSize(12);
        hint.setTypeface(Fonts.openSans(activity, false));
        hint.setTextColor(theme.subtext);
        hint.setPadding(dp(4), 0, dp(4), 0);
        return hint;
    }

    private View buildPrefSwitchRow(HarpyIcons.Icon iconKind, String label,
                                    String subtitle, final String prefKey,
                                    boolean defaultValue) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);

        if (iconKind != null) {
            ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
            icon.setPadding(dp(6), dp(6), dp(6), dp(6));
            HarpyA11y.decorative(icon);
            row.addView(icon, new LinearLayout.LayoutParams(dp(32), dp(32)));
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.comfortaa(activity, false));
        labelView.setTextColor(theme.text);
        texts.addView(labelView);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(subtitle);
            sub.setTextSize(13);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            texts.addView(sub, topMarginParams(2));
        }

        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, -2, 1f);
        if (iconKind != null) textParams.leftMargin = dp(12);
        row.addView(texts, textParams);

        final HarpySwitch toggle = new HarpySwitch(activity, theme);
        toggle.setChecked(readPref(prefKey, defaultValue));
        LinearLayout.LayoutParams switchParams = new LinearLayout.LayoutParams(-2, -2);
        switchParams.leftMargin = dp(12);
        toggle.setLayoutParams(switchParams);
        toggle.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                writePref(prefKey, isChecked);
            }
        });
        row.addView(toggle);

        HarpyA11y.button(row, label);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggle.toggle();
            }
        });
        return row;
    }

    private View buildPreviewBannerButton() {
        String label = HarpyI18n.t("notifications_settings.preview_banner",
                "Preview banner");
        TextView btn = HarpyButtons.outlined(activity, theme, label, theme.primary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (InAppNotifBanner.isInQuietHours(activity)) {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("notifications_settings.preview_quiet_muted",
                                            "Quiet hours active (23:00–07:00) — banner muted"),
                                    false);
                            return;
                        }
                        InAppNotifBanner.show(
                                activity,
                                theme,
                                HarpyIcons.Icon.INFO,
                                HarpyI18n.t("notifications_settings.preview_title",
                                        "Sample notification"),
                                HarpyI18n.t("notifications_settings.preview_subtitle",
                                        "This is how Harpy in-app banners will appear"),
                                null);
                    }
                });
        HarpyA11y.button(btn, label);
        return btn;
    }

    private View buildWebHandoffRow(HarpyIcons.Icon iconKind, String titleText,
                                    String subtitleText, final String targetUrl) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.setBackground(HarpyButtons.cardRipple(activity, theme));
        row.setClickable(true);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) {
                    host.openWebSettings(targetUrl);
                }
            }
        });
        HarpyA11y.button(row, titleText);

        if (iconKind != null) {
            ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
            icon.setPadding(dp(6), dp(6), dp(6), dp(6));
            HarpyA11y.decorative(icon);
            row.addView(icon, new LinearLayout.LayoutParams(dp(32), dp(32)));
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        texts.addView(title);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(subtitleText);
            sub.setTextSize(13);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            texts.addView(sub, topMarginParams(2));
        }

        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(0, -2, 1f);
        if (iconKind != null) textLp.leftMargin = dp(12);
        row.addView(texts, textLp);

        ImageView ext = HarpyIcons.create(activity, HarpyIcons.Icon.OPEN_EXTERNAL,
                dp(18), theme.subtext);
        ext.setPadding(dp(6), dp(6), dp(6), dp(6));
        HarpyA11y.decorative(ext);
        LinearLayout.LayoutParams extLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        extLp.leftMargin = dp(8);
        row.addView(ext, extLp);
        return row;
    }

    private boolean readPref(String key, boolean defaultValue) {
        try {
            SharedPreferences p = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            return p.getBoolean(key, defaultValue);
        } catch (Throwable ignored) {
            return defaultValue;
        }
    }

    private void writePref(String key, boolean value) {
        try {
            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(key, value)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
