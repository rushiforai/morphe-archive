package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Account and security settings section. */
final class SettingsAccountSection {

    interface RadioListener {
        void onSelected(int index);
    }

    interface Host {
        HarpyTheme getTheme();

        View buildHeader(String titleText, boolean showBack);

        View anchored(String anchor, View view);

        LinearLayout.LayoutParams topMarginParams(int dpValue);

        int dp(float value);

        void showRadioDialog(String title, String[] options, int selected, RadioListener listener);
    }

    private static final String[] ACCOUNT_LANG_CODES = {
            "en", "zh-cn", "zh-tw", "ja", "ko", "es", "fr", "de", "it", "pt",
            "ru", "ar", "hi", "id", "ms", "th", "vi", "tr", "pl", "nl",
            "uk", "sv", "da", "fi", "no", "cs", "el", "he", "hu", "ro",
            "fil", "bn", "fa", "ur"
    };

    private static final String[] ACCOUNT_LANG_LABELS = {
            "English (en)", "简体中文 (zh-cn)", "繁體中文 (zh-tw)", "日本語 (ja)",
            "한국어 (ko)", "Español (es)", "Français (fr)", "Deutsch (de)",
            "Italiano (it)", "Português (pt)", "Русский (ru)", "العربية (ar)",
            "हिन्दी (hi)", "Bahasa Indonesia (id)", "Bahasa Melayu (ms)", "ไทย (th)",
            "Tiếng Việt (vi)", "Türkçe (tr)", "Polski (pl)", "Nederlands (nl)",
            "Українська (uk)", "Svenska (sv)", "Dansk (da)", "Suomi (fi)",
            "Norsk (no)", "Čeština (cs)", "Ελληνικά (el)", "עברית (he)",
            "Magyar (hu)", "Română (ro)", "Filipino (fil)", "বাংলা (bn)",
            "فارسی (fa)", "اردو (ur)"
    };

    private final Activity activity;
    private final Host host;

    SettingsAccountSection(Activity activity, Host host) {
        this.activity = activity;
        this.host = host;
    }

    void build(LinearLayout content) {
        HarpyTheme theme = host.getTheme();
        content.addView(host.buildHeader(
                HarpyI18n.t("settings.account", "account & security"), true),
                host.topMarginParams(16));

        UserModel me = HarpyAccount.getCurrentUser();
        if (me != null && ((me.screenName != null && !me.screenName.isEmpty())
                || (me.name != null && !me.name.isEmpty()))) {
            content.addView(buildAccountSummaryCard(me), host.topMarginParams(12));
        }

        if (HarpyBackend.isInstalled()) {
            content.addView(host.anchored("account_live", buildLiveAccountSettingsCard()),
                    host.topMarginParams(12));
        }

        // Native Harpy dialogs for static / non-OCF account & security operations.
        content.addView(buildNativeSecurityRow(
                HarpyI18n.t("settings.account_info", "account information"),
                HarpyI18n.t("settings.account_info_desc", "username, phone, email & country"),
                "https://x.com/settings/account/information",
                new Runnable() {
                    @Override
                    public void run() {
                        new AccountSecurityDialogs(activity, host.getTheme())
                                .showAccountInfoDialog();
                    }
                }), host.topMarginParams(12));
        content.addView(buildNativeSecurityRow(
                HarpyI18n.t("settings.change_password", "change password"),
                HarpyI18n.t("settings.change_password_desc", "update your X password"),
                "https://x.com/settings/password",
                new Runnable() {
                    @Override
                    public void run() {
                        new AccountSecurityDialogs(activity, host.getTheme())
                                .showChangePasswordDialog();
                    }
                }), host.topMarginParams(12));
        content.addView(buildNativeSecurityRow(
                HarpyI18n.t("settings.two_factor", "two-factor authentication"),
                HarpyI18n.t("settings.two_factor_desc",
                        "authenticator app, SMS & backup code"),
                "https://x.com/settings/login_verification",
                new Runnable() {
                    @Override
                    public void run() {
                        new AccountSecurityDialogs(activity, host.getTheme())
                                .showTwoFactorDialog();
                    }
                }), host.topMarginParams(12));
        content.addView(buildNativeSecurityRow(
                HarpyI18n.t("settings.passkeys", "passkeys"),
                HarpyI18n.t("settings.passkeys_desc", "view registered device passkeys"),
                "https://x.com/settings/passkeys",
                new Runnable() {
                    @Override
                    public void run() {
                        new AccountSecurityDialogs(activity, host.getTheme())
                                .showPasskeysDialog();
                    }
                }), host.topMarginParams(12));
        content.addView(buildNativeSecurityRow(
                HarpyI18n.t("settings.connected_accounts", "connected accounts"),
                HarpyI18n.t("settings.connected_accounts_desc",
                        "Google and Apple sign-in connections"),
                "https://x.com/settings/connected_accounts",
                new Runnable() {
                    @Override
                    public void run() {
                        new AccountSecurityDialogs(activity, host.getTheme())
                                .showConnectedAccountsDialog();
                    }
                }), host.topMarginParams(12));

        // X-hosted sensitive operations.
        TextView note = new TextView(activity);
        note.setText(HarpyI18n.t("settings.account_note",
                "managed directly by X for account safety."));
        note.setTextSize(12);
        note.setTypeface(Fonts.openSans(activity, false));
        note.setTextColor(theme.subtext);
        content.addView(note, host.topMarginParams(14));

        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.security_keys", "security keys"),
                HarpyI18n.t("settings.security_keys_desc",
                        "physical keys and two-factor hardware"),
                theme.text,
                "https://x.com/settings/account/login_verification/security_keys"),
                host.topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.identity_verification", "identity verification"),
                HarpyI18n.t("settings.identity_verification_desc",
                        "verify your identity with X"),
                theme.text,
                "https://x.com/settings/account/id_verification"), host.topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.sessions", "connected sessions & apps"),
                HarpyI18n.t("settings.sessions_desc", "active logins and OAuth permissions"),
                theme.text,
                "https://x.com/settings/apps_and_sessions"), host.topMarginParams(12));
        content.addView(buildExternalSettingRow(
                HarpyI18n.t("settings.deactivate", "deactivate account"),
                HarpyI18n.t("settings.deactivate_desc", "review deactivation steps in X"),
                theme.error,
                "https://x.com/settings/deactivate"), host.topMarginParams(16));
    }

    private View buildLiveAccountSettingsCard() {
        HarpyTheme theme = host.getTheme();
        final LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(host.dp(16), host.dp(14), host.dp(16), host.dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(host.dp(12));
        card.setBackground(bg);

        final TextView status = new TextView(activity);
        status.setTextSize(13);
        status.setTypeface(Fonts.openSans(activity, false));
        status.setTextColor(theme.subtext);
        card.addView(status);

        final BackendServices.AccountSettingsService svc = HarpyBackend.get().accountSettings();
        loadLiveAccountSettings(card, status, svc);
        return card;
    }

    private void loadLiveAccountSettings(
            final LinearLayout card,
            final TextView status,
            final BackendServices.AccountSettingsService svc) {
        card.setOnClickListener(null);
        card.setClickable(false);
        status.setText(HarpyI18n.t("settings.account_loading",
                "loading live account settings..."));
        svc.fetchSettings(new BackendTypes.Callback<BackendTypes.AccountSettings>() {
            @Override
            public void onSuccess(BackendTypes.AccountSettings s) {
                card.removeAllViews();
                card.setPadding(host.dp(16), host.dp(14), host.dp(16), host.dp(14));
                if (s == null) {
                    status.setText(HarpyI18n.t("settings.account_load_failed",
                            "could not load live settings: "));
                    card.addView(status);
                    return;
                }
                addLiveUsernameRow(card, svc, s.screenName);
                addLivePasswordResetProtectRow(card, svc, s.protectPasswordReset);
                addLiveAccountToggle(card, svc, "protected",
                        HarpyI18n.t("settings.protect_posts", "protect your posts"),
                        s.isProtected);
                addLiveAccountToggle(card, svc, "display_sensitive_media",
                        HarpyI18n.t("settings.sensitive_media", "display sensitive media"),
                        s.displaySensitiveMedia);
                addLiveAccountToggle(card, svc, "discoverable_by_email",
                        HarpyI18n.t("settings.discover_email", "discoverable by email"),
                        s.discoverableByEmail);
                addLiveAccountToggle(card, svc, "discoverable_by_mobile_phone",
                        HarpyI18n.t("settings.discover_phone", "discoverable by phone"),
                        s.discoverableByPhone);
                addLiveAccountToggle(card, svc, "allow_ads_personalization",
                        HarpyI18n.t("settings.ads_personalization", "personalized ads"),
                        s.allowAdsPersonalization);
                addLiveAccountToggle(card, svc,
                        "allow_location_history_personalization",
                        HarpyI18n.t("settings.account_location_history",
                                "location history personalization"),
                        s.allowLocationHistory);
                addLiveAccountChoiceRow(card, svc, "lang",
                        HarpyI18n.t("settings.account_language", "account language"),
                        s.language,
                        ACCOUNT_LANG_CODES,
                        ACCOUNT_LANG_LABELS);
                addLiveAccountChoiceRow(card, svc, "allow_dms_from",
                        HarpyI18n.t("settings.account_dms_from",
                                "direct messages from"),
                        s.allowDmsFrom,
                        new String[]{"all", "following", "none"},
                        new String[]{
                                HarpyI18n.t("settings.dm_from_all", "anyone"),
                                HarpyI18n.t("settings.dm_from_following",
                                        "people you follow"),
                                HarpyI18n.t("settings.dm_from_none", "no one")
                        });
                addLiveAccountChoiceRow(card, svc, "dm_receipt_setting",
                        HarpyI18n.t("settings.account_dm_receipt", "read receipts"),
                        s.dmReceiptSetting,
                        new String[]{"all_enabled", "followings_enabled",
                                "no_one_enabled"},
                        new String[]{
                                HarpyI18n.t("settings.dm_receipt_all", "anyone"),
                                HarpyI18n.t("settings.dm_receipt_following",
                                        "people you follow"),
                                HarpyI18n.t("settings.dm_receipt_none", "no one")
                        });
                addLiveAccountChoiceRow(card, svc, "allow_media_tagging",
                        HarpyI18n.t("settings.account_media_tagging",
                                "who can tag you"),
                        s.allowMediaTagging,
                        new String[]{"all", "following", "none"},
                        new String[]{
                                HarpyI18n.t("settings.media_tag_all", "anyone"),
                                HarpyI18n.t("settings.media_tag_following",
                                        "people you follow"),
                                HarpyI18n.t("settings.media_tag_none", "no one")
                        });
            }

            @Override
            public void onError(BackendTypes.Error err) {
                status.setText(HarpyI18n.t("settings.account_load_failed",
                        "could not load live settings: ")
                        + (err != null ? err.message : "")
                        + " · " + HarpyI18n.t("settings.tap_retry", "tap to retry"));
                card.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        loadLiveAccountSettings(card, status, svc);
                    }
                });
                card.setClickable(true);
            }
        });
    }

    private void addLiveUsernameRow(
            LinearLayout parent,
            final BackendServices.AccountSettingsService svc,
            String initialScreenName) {
        final HarpyTheme theme = host.getTheme();
        final String[] currentName = {initialScreenName != null ? initialScreenName.trim() : ""};
        final String label = HarpyI18n.t("settings.account_username", "username");

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, host.dp(8), 0, host.dp(8));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 8));

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(15);
        labelView.setTypeface(Fonts.openSans(activity, false));
        labelView.setTextColor(theme.text);
        row.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));

        final TextView valueView = new TextView(activity);
        valueView.setText(currentName[0].isEmpty() ? "" : "@" + currentName[0]);
        valueView.setTextSize(13);
        valueView.setTypeface(Fonts.openSans(activity, false));
        valueView.setTextColor(theme.subtext);
        valueView.setSingleLine(true);
        valueView.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(valueView, new LinearLayout.LayoutParams(-2, -2));

        ImageView chevron = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                host.dp(14), theme.subtext);
        chevron.setRotation(180f);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(host.dp(14), host.dp(14));
        cp.leftMargin = host.dp(4);
        row.addView(chevron, cp);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                LinearLayout wrap = new LinearLayout(activity);
                wrap.setOrientation(LinearLayout.VERTICAL);

                final EditText input = new EditText(activity);
                input.setSingleLine(true);
                input.setText(currentName[0]);
                input.setSelection(currentName[0].length());
                input.setHint(HarpyI18n.t("settings.account_username_hint",
                        "letters, numbers, and underscores (1–15 chars)"));
                input.setHintTextColor(theme.subtext);
                input.setTextColor(theme.text);
                input.setTextSize(15);
                input.setTypeface(Fonts.openSans(activity, false));
                input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
                wrap.addView(input, new LinearLayout.LayoutParams(-1, -2));

                final HarpyDialog[] dialogRef = new HarpyDialog[1];
                dialogRef[0] = new HarpyDialog.Builder(activity, theme)
                        .tag("f4t_edit_username_dialog")
                        .title(label)
                        .view(wrap)
                        .autoDismissPositive(false)
                        .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                        .positiveButton(HarpyI18n.t("common.save", "save"), false,
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        String raw = input.getText() != null
                                                ? input.getText().toString().trim() : "";
                                        if (raw.startsWith("@")) raw = raw.substring(1).trim();
                                        if (!isValidUsername(raw)) {
                                            HarpyToast.show(activity, host.getTheme(),
                                                    HarpyI18n.t("settings.account_username_invalid",
                                                            "username must be 1–15 letters, numbers, or underscores"),
                                                    true);
                                            return;
                                        }
                                        if (raw.equals(currentName[0])) {
                                            if (dialogRef[0] != null) dialogRef[0].dismiss();
                                            return;
                                        }
                                        final String nextName = raw;
                                        final TextView posBtn = dialogRef[0] != null
                                                ? dialogRef[0].getPositiveButton() : null;
                                        if (posBtn != null) posBtn.setEnabled(false);
                                        Map<String, String> params = new HashMap<String, String>();
                                        params.put("old_screen_name", currentName[0]);
                                        params.put("screen_name", nextName);
                                        svc.updateSettings(params,
                                                new BackendTypes.Callback<BackendTypes.AccountSettings>() {
                                                    @Override
                                                    public void onSuccess(BackendTypes.AccountSettings s) {
                                                        activity.runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                String resolved = (s != null && s.screenName != null
                                                                        && !s.screenName.trim().isEmpty())
                                                                        ? s.screenName.trim() : nextName;
                                                                currentName[0] = resolved;
                                                                valueView.setText("@" + resolved);
                                                                UserModel me = HarpyAccount.getCurrentUser();
                                                                if (me != null) me.screenName = resolved;
                                                                if (dialogRef[0] != null) dialogRef[0].dismiss();
                                                                HarpyToast.show(activity, host.getTheme(),
                                                                        HarpyI18n.t("settings.saved", "saved"),
                                                                        false);
                                                            }
                                                        });
                                                    }

                                                    @Override
                                                    public void onError(final BackendTypes.Error err) {
                                                        activity.runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                if (posBtn != null) posBtn.setEnabled(true);
                                                                HarpyToast.show(activity, host.getTheme(),
                                                                        HarpyI18n.t("settings.account_update_failed",
                                                                                "update failed")
                                                                                + (err != null && !err.message.isEmpty()
                                                                                ? ": " + err.message : ""),
                                                                        true);
                                                            }
                                                        });
                                                    }
                                                });
                                    }
                                })
                        .show();
            }
        });
        HarpyA11y.button(row, label);
        parent.addView(row);
    }

    private static boolean isValidUsername(String value) {
        if (value == null || value.isEmpty() || value.length() > 15) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '_';
            if (!ok) return false;
        }
        return true;
    }

    private void addLivePasswordResetProtectRow(
            LinearLayout parent,
            final BackendServices.AccountSettingsService svc,
            boolean initialValue) {
        final HarpyTheme theme = host.getTheme();
        final String label = HarpyI18n.t("settings.protect_password_reset",
                "password reset protect");

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, host.dp(6), 0, host.dp(6));

        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(15);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(theme.text);
        row.addView(tv, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        final HarpySwitch sw = new HarpySwitch(activity, theme);
        sw.setChecked(initialValue);
        final boolean[] reverting = {false};
        sw.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, final boolean isChecked) {
                if (reverting[0]) return;
                if (activity.isFinishing() || activity.isDestroyed()) return;
                LinearLayout wrap = new LinearLayout(activity);
                wrap.setOrientation(LinearLayout.VERTICAL);

                final EditText pwdInput = new EditText(activity);
                pwdInput.setSingleLine(true);
                pwdInput.setHint(HarpyI18n.t("settings.current_password_hint",
                        "current password"));
                pwdInput.setHintTextColor(theme.subtext);
                pwdInput.setTextColor(theme.text);
                pwdInput.setTextSize(15);
                pwdInput.setTypeface(Fonts.openSans(activity, false));
                pwdInput.setInputType(
                        InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                wrap.addView(pwdInput, new LinearLayout.LayoutParams(-1, -2));

                final HarpyDialog[] dialogRef = new HarpyDialog[1];
                dialogRef[0] = new HarpyDialog.Builder(activity, theme)
                        .tag("f4t_pwd_reset_protect_dialog")
                        .title(label)
                        .message(HarpyI18n.t("settings.protect_password_reset_prompt",
                                "enter your current X password to update password reset protection"))
                        .view(wrap)
                        .cancelable(false)
                        .autoDismissPositive(false)
                        .negativeButton(HarpyI18n.t("common.cancel", "cancel"),
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        reverting[0] = true;
                                        sw.setChecked(!isChecked);
                                        reverting[0] = false;
                                    }
                                })
                        .positiveButton(HarpyI18n.t("common.confirm", "confirm"), false,
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        String pwd = pwdInput.getText() != null
                                                ? pwdInput.getText().toString() : "";
                                        if (pwd.isEmpty()) {
                                            HarpyToast.show(activity, host.getTheme(),
                                                    HarpyI18n.t("settings.current_password_required",
                                                            "current password is required"),
                                                    true);
                                            return;
                                        }
                                        final TextView posBtn = dialogRef[0] != null
                                                ? dialogRef[0].getPositiveButton() : null;
                                        if (posBtn != null) posBtn.setEnabled(false);
                                        Map<String, String> params = new HashMap<String, String>();
                                        params.put("protect_password_reset",
                                                isChecked ? "true" : "false");
                                        params.put("current_password", pwd);
                                        svc.updateSettings(params,
                                                new BackendTypes.Callback<BackendTypes.AccountSettings>() {
                                                    @Override
                                                    public void onSuccess(BackendTypes.AccountSettings s) {
                                                        activity.runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                if (dialogRef[0] != null) dialogRef[0].dismiss();
                                                                HarpyToast.show(activity, host.getTheme(),
                                                                        HarpyI18n.t("settings.saved", "saved"),
                                                                        false);
                                                            }
                                                        });
                                                    }

                                                    @Override
                                                    public void onError(final BackendTypes.Error err) {
                                                        activity.runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                if (dialogRef[0] != null) dialogRef[0].dismiss();
                                                                reverting[0] = true;
                                                                sw.setChecked(!isChecked);
                                                                reverting[0] = false;
                                                                HarpyToast.show(activity, host.getTheme(),
                                                                        HarpyI18n.t("settings.account_update_failed",
                                                                                "update failed")
                                                                                + (err != null && !err.message.isEmpty()
                                                                                ? ": " + err.message : ""),
                                                                        true);
                                                            }
                                                        });
                                                    }
                                                });
                                    }
                                })
                        .show();
            }
        });
        row.addView(sw);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sw.isEnabled()) sw.toggle();
            }
        });
        HarpyA11y.button(row, label);
        parent.addView(row);
    }

    private void addLiveAccountToggle(
            LinearLayout parent,
            final BackendServices.AccountSettingsService svc,
            final String apiKey,
            String label,
            boolean initialValue) {
        final HarpyTheme theme = host.getTheme();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, host.dp(6), 0, host.dp(6));

        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(15);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(tv, lp);

        final HarpySwitch sw = new HarpySwitch(activity, theme);
        sw.setChecked(initialValue);
        sw.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, final boolean isChecked) {
                if (!sw.isEnabled()) return;
                sw.setEnabled(false);
                svc.updateBooleanSetting(apiKey, isChecked,
                        new BackendTypes.Callback<BackendTypes.AccountSettings>() {
                            @Override
                            public void onSuccess(BackendTypes.AccountSettings s) {
                                sw.setEnabled(true);
                                HarpyToast.show(activity, host.getTheme(),
                                        HarpyI18n.t("settings.saved", "saved"), false);
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                sw.setEnabled(true);
                                sw.setChecked(!isChecked);
                                HarpyToast.show(activity, host.getTheme(),
                                        HarpyI18n.t("settings.account_update_failed",
                                                "update failed: ")
                                                + (err != null ? err.message : ""), false);
                            }
                        });
            }
        });
        row.addView(sw);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sw.isEnabled()) sw.toggle();
            }
        });
        HarpyA11y.button(row, label);
        parent.addView(row);
    }

    private void addLiveAccountChoiceRow(
            LinearLayout parent,
            final BackendServices.AccountSettingsService svc,
            final String apiKey,
            final String label,
            String currentValue,
            final String[] values,
            final String[] valueLabels) {
        final HarpyTheme theme = host.getTheme();
        final String clean = currentValue != null ? currentValue.trim() : "";
        if (clean.isEmpty() || "null".equalsIgnoreCase(clean)) return;
        final String[] allValues;
        final String[] allLabels;
        int selected = -1;
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(clean)) {
                selected = i;
                break;
            }
        }
        if (selected < 0) {
            allValues = new String[values.length + 1];
            allLabels = new String[valueLabels.length + 1];
            allValues[0] = clean;
            allLabels[0] = clean;
            System.arraycopy(values, 0, allValues, 1, values.length);
            System.arraycopy(valueLabels, 0, allLabels, 1, valueLabels.length);
            selected = 0;
        } else {
            allValues = values;
            allLabels = valueLabels;
        }
        final int[] currentSelected = {selected};

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, host.dp(8), 0, host.dp(8));
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(15);
        labelView.setTypeface(Fonts.openSans(activity, false));
        labelView.setTextColor(theme.text);
        row.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));

        final TextView valueView = new TextView(activity);
        valueView.setText(allLabels[currentSelected[0]]);
        valueView.setTextSize(13);
        valueView.setTypeface(Fonts.openSans(activity, false));
        valueView.setTextColor(theme.subtext);
        valueView.setSingleLine(true);
        valueView.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(valueView, new LinearLayout.LayoutParams(-2, -2));

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.showRadioDialog(label, allLabels, currentSelected[0], new RadioListener() {
                    @Override
                    public void onSelected(final int index) {
                        if (index < 0 || index >= allValues.length) return;
                        final int previous = currentSelected[0];
                        final String next = allValues[index];
                        currentSelected[0] = index;
                        valueView.setText(allLabels[index]);
                        svc.updateStringSetting(apiKey, next,
                                new BackendTypes.Callback<BackendTypes.AccountSettings>() {
                                    @Override
                                    public void onSuccess(BackendTypes.AccountSettings s) {
                                        if ("lang".equals(apiKey) && s != null
                                                && s.language != null && !s.language.trim().isEmpty()) {
                                            String actual = s.language.trim();
                                            if (!actual.equalsIgnoreCase(next)) {
                                                int synced = -1;
                                                for (int i = 0; i < allValues.length; i++) {
                                                    if (allValues[i].equalsIgnoreCase(actual)) {
                                                        synced = i;
                                                        break;
                                                    }
                                                }
                                                if (synced >= 0) {
                                                    currentSelected[0] = synced;
                                                    valueView.setText(allLabels[synced]);
                                                } else {
                                                    valueView.setText(actual);
                                                }
                                            }
                                        }
                                        HarpyToast.show(activity, host.getTheme(),
                                                HarpyI18n.t("settings.saved", "saved"), false);
                                    }

                                    @Override
                                    public void onError(BackendTypes.Error err) {
                                        currentSelected[0] = previous;
                                        valueView.setText(allLabels[previous]);
                                        HarpyToast.show(activity, host.getTheme(),
                                                HarpyI18n.t("settings.account_update_failed",
                                                        "update failed")
                                                        + (err != null ? ": " + err.message : ""),
                                                false);
                                    }
                                });
                    }
                });
            }
        });
        HarpyA11y.button(row, label + ": " + allLabels[currentSelected[0]]);
        parent.addView(row);
    }

    private View buildAccountSummaryCard(UserModel me) {
        HarpyTheme theme = host.getTheme();
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(host.dp(16), host.dp(14), host.dp(16), host.dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(host.dp(12));
        card.setBackground(bg);

        FrameLayout avatarWrap = new FrameLayout(activity);
        String display = me.name != null && !me.name.isEmpty() ? me.name : me.screenName;
        String initial = display != null && !display.isEmpty()
                ? display.substring(0, 1).toUpperCase(Locale.US) : "@";
        TextView letter = new TextView(activity);
        letter.setText(initial);
        letter.setTextSize(18);
        letter.setTypeface(Fonts.comfortaa(activity, false));
        letter.setTextColor(theme.onPrimary);
        letter.setGravity(Gravity.CENTER);
        GradientDrawable lbg = new GradientDrawable();
        lbg.setShape(GradientDrawable.OVAL);
        lbg.setColor(theme.accent);
        letter.setBackground(lbg);
        avatarWrap.addView(letter, new FrameLayout.LayoutParams(-1, -1));
        if (me.avatarUrl != null && !me.avatarUrl.isEmpty()) {
            ImageView img = new ImageView(activity);
            img.setScaleType(ImageView.ScaleType.CENTER_CROP);
            if (Build.VERSION.SDK_INT >= 21) {
                img.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setOval(0, 0, view.getWidth(), view.getHeight());
                    }
                });
                img.setClipToOutline(true);
            }
            letter.setVisibility(View.GONE);
            avatarWrap.addView(img, new FrameLayout.LayoutParams(-1, -1));
            ImageLoader.load(me.avatarUrl, img);
        }
        card.addView(avatarWrap, new LinearLayout.LayoutParams(host.dp(44), host.dp(44)));

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(activity);
        name.setText(display != null ? display : "");
        name.setTextSize(16 + theme.fontDelta);
        name.setTypeface(Fonts.comfortaa(activity, false));
        name.setTextColor(theme.text);
        name.setSingleLine(true);
        info.addView(name);
        if (me.screenName != null && !me.screenName.isEmpty()) {
            TextView handle = new TextView(activity);
            handle.setText("@" + me.screenName);
            handle.setTextSize(13 + theme.fontDelta);
            handle.setTypeface(Fonts.openSans(activity, false));
            handle.setTextColor(theme.subtext);
            handle.setSingleLine(true);
            info.addView(handle);
        }
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(0, -2, 1f);
        infoLp.leftMargin = host.dp(12);
        card.addView(info, infoLp);
        return card;
    }

    private View buildNativeSecurityRow(String titleText, String subtitleText,
                                        final String fallbackUrl, final Runnable action) {
        HarpyTheme theme = host.getTheme();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(host.dp(16), host.dp(14), host.dp(16), host.dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(host.dp(12));
        row.setBackground(bg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (HarpyBackend.isInstalled()) {
                    action.run();
                } else {
                    NavIntents.openHostRoute(activity, fallbackUrl);
                }
            }
        });
        HarpyA11y.button(row, titleText);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        texts.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(subtitleText);
        sub.setTextSize(13);
        sub.setTypeface(Fonts.openSans(activity, false));
        sub.setTextColor(theme.subtext);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = host.dp(2);
        texts.addView(sub, sp);

        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView chevron = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                host.dp(16), theme.subtext);
        chevron.setRotation(180f);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(host.dp(16), host.dp(16));
        cp.leftMargin = host.dp(8);
        row.addView(chevron, cp);
        return row;
    }

    private View buildExternalSettingRow(String titleText, String subtitleText,
                                         int titleColor, final String targetUrl) {
        HarpyTheme theme = host.getTheme();
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(host.dp(16), host.dp(14), host.dp(16), host.dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(host.dp(12));
        row.setBackground(bg);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavIntents.openHostRoute(activity, targetUrl);
            }
        });
        HarpyA11y.button(row, titleText);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(titleColor);
        texts.addView(title);

        TextView sub = new TextView(activity);
        sub.setText(subtitleText);
        sub.setTextSize(13);
        sub.setTypeface(Fonts.openSans(activity, false));
        sub.setTextColor(theme.subtext);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = host.dp(2);
        texts.addView(sub, sp);

        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView ext = HarpyIcons.create(activity, HarpyIcons.Icon.OPEN_EXTERNAL,
                host.dp(18), titleColor == theme.error ? theme.error : theme.subtext);
        ext.setPadding(host.dp(6), host.dp(6), host.dp(6), host.dp(6));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(host.dp(30), host.dp(30));
        ep.leftMargin = host.dp(8);
        row.addView(ext, ep);
        return row;
    }
}
