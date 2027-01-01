package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Account security dialogs: account info, password, 2FA, passkeys, and connected accounts. */
final class AccountSecurityDialogs {

    private static final String URL_ACCOUNT_INFO = "https://x.com/settings/account/information";
    private static final String URL_TWO_FACTOR = "https://x.com/settings/login_verification";
    private static final String URL_PASSKEYS = "https://x.com/settings/passkeys";
    private static final String URL_CONNECTED_ACCOUNTS =
            "https://x.com/settings/connected_accounts";

    private final Activity activity;
    private final HarpyTheme theme;

    AccountSecurityDialogs(Activity activity, HarpyTheme theme) {
        this.activity = activity;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
    }

    private boolean isAlive() {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private int dp(int value) {
        return HarpyLayout.dp(activity, value);
    }

    // ---- 1. Account Information (+ Remove Phone) ----

    void showAccountInfoDialog() {
        if (!isAlive()) return;
        final LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        final HarpyDialog[] dialogRef = new HarpyDialog[1];
        dialogRef[0] = new HarpyDialog.Builder(activity, theme)
                .tag("f4t_account_info_dialog")
                .title(HarpyI18n.t("settings.account_info", "account information"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .positiveButton(HarpyI18n.t("settings.sec_manage_in_x", "manage in X"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                NavIntents.openHostRoute(activity, URL_ACCOUNT_INFO);
                            }
                        })
                .show();

        loadAccountInfo(container, dialogRef[0]);
    }

    private void loadAccountInfo(final LinearLayout container, final HarpyDialog dialog) {
        if (!isAlive()) return;
        container.removeAllViews();
        container.addView(buildStatusText(
                HarpyI18n.t("settings.account_loading", "loading live account settings...")));

        final BackendServices.AccountSettingsService svc = HarpyBackend.get().accountSettings();
        final BackendTypes.AccountSettings[] settingsHolder = new BackendTypes.AccountSettings[1];
        final BackendTypes.AccountEmailPhoneInfo[] infoHolder =
                new BackendTypes.AccountEmailPhoneInfo[1];
        final String[] errorHolder = new String[1];
        final int[] remaining = {2};

        final Runnable onBothDone = new Runnable() {
            @Override
            public void run() {
                if (!isAlive()) return;
                container.removeAllViews();
                if (settingsHolder[0] == null && infoHolder[0] == null) {
                    addRetryView(container,
                            HarpyI18n.t("settings.account_load_failed",
                                    "could not load live settings: ")
                                    + (errorHolder[0] != null ? errorHolder[0] : ""),
                            new Runnable() {
                                @Override
                                public void run() {
                                    loadAccountInfo(container, dialog);
                                }
                            });
                    return;
                }
                LinearLayout list = new LinearLayout(activity);
                list.setOrientation(LinearLayout.VERTICAL);

                BackendTypes.AccountSettings s = settingsHolder[0];
                BackendTypes.AccountEmailPhoneInfo info = infoHolder[0];
                UserModel me = HarpyAccount.getCurrentUser();

                String screenName = (s != null && !isEmpty(s.screenName))
                        ? s.screenName : (me != null ? me.screenName : "");
                list.addView(buildKeyValueBlock(
                        HarpyI18n.t("settings.account_username", "username"),
                        isEmpty(screenName)
                                ? HarpyI18n.t("settings.sec_not_set", "not set")
                                : "@" + screenName,
                        null));

                String notSet = HarpyI18n.t("settings.sec_not_set", "not set");
                String verified = HarpyI18n.t("settings.sec_verified", "verified");
                String unverified = HarpyI18n.t("settings.sec_unverified", "unverified");

                if (info != null) {
                    list.addView(buildKeyValueBlock(
                            HarpyI18n.t("settings.sec_email", "email"),
                            isEmpty(info.email) ? notSet : info.email,
                            isEmpty(info.email) ? null : (info.emailVerified ? verified : unverified)));

                    list.addView(buildKeyValueBlock(
                            HarpyI18n.t("settings.sec_phone", "phone"),
                            isEmpty(info.phoneNumber) ? notSet : info.phoneNumber,
                            isEmpty(info.phoneNumber) ? null
                                    : (info.phoneVerified ? verified : unverified)));
                } else {
                    String errMsg = errorHolder[0] != null ? errorHolder[0] : "";
                    list.addView(buildKeyValueBlock(
                            HarpyI18n.t("settings.sec_email", "email"),
                            notSet, isEmpty(errMsg) ? null : errMsg));
                }

                String country = (s != null && !isEmpty(s.countryCode))
                        ? s.countryCode.toUpperCase(Locale.US) : notSet;
                list.addView(buildKeyValueBlock(
                        HarpyI18n.t("settings.sec_country", "country"), country, null));

                if (info != null && !isEmpty(info.phoneNumber)) {
                    TextView removeBtn = buildInlineButton(
                            HarpyI18n.t("settings.sec_remove_phone", "remove phone number"),
                            theme.error);
                    LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
                    bp.topMargin = dp(8);
                    list.addView(removeBtn, bp);
                    removeBtn.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            confirmRemovePhone(svc, container, dialog);
                        }
                    });
                }

                wrapScroll(container, list, 340);
            }
        };

        svc.fetchSettings(new BackendTypes.Callback<BackendTypes.AccountSettings>() {
            @Override
            public void onSuccess(BackendTypes.AccountSettings result) {
                settingsHolder[0] = result;
                remaining[0]--;
                if (remaining[0] == 0) onBothDone.run();
            }

            @Override
            public void onError(BackendTypes.Error err) {
                if (errorHolder[0] == null && err != null) errorHolder[0] = err.message;
                remaining[0]--;
                if (remaining[0] == 0) onBothDone.run();
            }
        });

        svc.fetchEmailPhoneInfo(new BackendTypes.Callback<BackendTypes.AccountEmailPhoneInfo>() {
            @Override
            public void onSuccess(BackendTypes.AccountEmailPhoneInfo result) {
                infoHolder[0] = result;
                remaining[0]--;
                if (remaining[0] == 0) onBothDone.run();
            }

            @Override
            public void onError(BackendTypes.Error err) {
                if (errorHolder[0] == null && err != null) errorHolder[0] = err.message;
                remaining[0]--;
                if (remaining[0] == 0) onBothDone.run();
            }
        });
    }

    private void confirmRemovePhone(final BackendServices.AccountSettingsService svc,
                                    final LinearLayout container,
                                    final HarpyDialog parentDialog) {
        if (!isAlive()) return;
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_remove_phone_confirm")
                .title(HarpyI18n.t("settings.sec_remove_phone", "remove phone number"))
                .message(HarpyI18n.t("settings.sec_remove_phone_confirm",
                        "remove the phone number linked to your X account?"))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("settings.sec_remove", "remove"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                svc.deletePhoneNumber(new BackendTypes.Callback<Boolean>() {
                                    @Override
                                    public void onSuccess(Boolean ok) {
                                        if (!isAlive()) return;
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("settings.sec_phone_removed",
                                                        "phone number removed"), false);
                                        loadAccountInfo(container, parentDialog);
                                    }

                                    @Override
                                    public void onError(BackendTypes.Error err) {
                                        if (!isAlive()) return;
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("settings.account_update_failed",
                                                        "update failed")
                                                        + formatErrSuffix(err), true);
                                    }
                                });
                            }
                        })
                .show();
    }

    // ---- 2. Change Password ----

    void showChangePasswordDialog() {
        if (!isAlive()) return;
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);

        final EditText currentInput = buildPasswordField(
                HarpyI18n.t("settings.current_password_hint", "current password"));
        final EditText newInput = buildPasswordField(
                HarpyI18n.t("settings.sec_new_password", "new password"));
        final EditText confirmInput = buildPasswordField(
                HarpyI18n.t("settings.sec_confirm_password", "confirm new password"));

        form.addView(currentInput, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-1, -2);
        lp2.topMargin = dp(10);
        form.addView(newInput, lp2);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(-1, -2);
        lp3.topMargin = dp(10);
        form.addView(confirmInput, lp3);

        final HarpyDialog[] dialogRef = new HarpyDialog[1];
        dialogRef[0] = new HarpyDialog.Builder(activity, theme)
                .tag("f4t_change_password_dialog")
                .title(HarpyI18n.t("settings.change_password", "change password"))
                .view(form)
                .autoDismissPositive(false)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String cur = getText(currentInput);
                                String next = getText(newInput);
                                String confirm = getText(confirmInput);
                                if (cur.isEmpty() || next.isEmpty() || confirm.isEmpty()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("settings.sec_password_required",
                                                    "please fill in all password fields"), true);
                                    return;
                                }
                                if (next.length() < 8) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("settings.sec_password_short",
                                                    "new password must be at least 8 characters"),
                                            true);
                                    return;
                                }
                                if (!next.equals(confirm)) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("settings.sec_password_mismatch",
                                                    "new passwords do not match"), true);
                                    return;
                                }
                                final TextView posBtn = dialogRef[0] != null
                                        ? dialogRef[0].getPositiveButton() : null;
                                if (posBtn != null) posBtn.setEnabled(false);

                                BackendServices.AccountSettingsService svc =
                                        HarpyBackend.get().accountSettings();
                                svc.changePassword(cur, next, confirm,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                if (!isAlive()) return;
                                                if (dialogRef[0] != null) dialogRef[0].dismiss();
                                                HarpyToast.show(activity, theme,
                                                        HarpyI18n.t("settings.sec_password_updated",
                                                                "password updated"), false);
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                if (!isAlive()) return;
                                                if (posBtn != null) posBtn.setEnabled(true);
                                                HarpyToast.show(activity, theme,
                                                        HarpyI18n.t("settings.account_update_failed",
                                                                "update failed")
                                                                + formatErrSuffix(err), true);
                                            }
                                        });
                            }
                        })
                .show();
    }

    // ---- 3. Two-Factor Auth Status + Backup Code ----

    void showTwoFactorDialog() {
        if (!isAlive()) return;
        final LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_two_factor_dialog")
                .title(HarpyI18n.t("settings.two_factor", "two-factor authentication"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .positiveButton(HarpyI18n.t("settings.sec_manage_in_x", "manage in X"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                NavIntents.openHostRoute(activity, URL_TWO_FACTOR);
                            }
                        })
                .show();

        loadTwoFactorStatus(container);
    }

    private void loadTwoFactorStatus(final LinearLayout container) {
        if (!isAlive()) return;
        container.removeAllViews();
        container.addView(buildStatusText(
                HarpyI18n.t("settings.account_loading", "loading live account settings...")));

        final BackendServices.AccountSettingsService svc = HarpyBackend.get().accountSettings();
        svc.fetchTwoFactorStatus(new BackendTypes.Callback<BackendTypes.TwoFactorAuthStatus>() {
            @Override
            public void onSuccess(BackendTypes.TwoFactorAuthStatus status) {
                if (!isAlive()) return;
                container.removeAllViews();
                LinearLayout list = new LinearLayout(activity);
                list.setOrientation(LinearLayout.VERTICAL);

                boolean enabled = status != null && status.enabled;
                list.addView(buildKeyValueBlock(
                        HarpyI18n.t("settings.sec_2fa_status", "status"),
                        enabled ? HarpyI18n.t("settings.sec_enabled", "enabled")
                                : HarpyI18n.t("settings.sec_disabled", "disabled"),
                        null));

                if (status != null && !status.enabledMethods.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < status.enabledMethods.size(); i++) {
                        if (sb.length() > 0) sb.append('\n');
                        sb.append("• ").append(formatTwoFactorMethod(status.enabledMethods.get(i)));
                    }
                    list.addView(buildKeyValueBlock(
                            HarpyI18n.t("settings.sec_2fa_methods", "active methods"),
                            sb.toString(), null));
                }

                if (enabled) {
                    LinearLayout backupBox = new LinearLayout(activity);
                    backupBox.setOrientation(LinearLayout.VERTICAL);
                    LinearLayout.LayoutParams bbp = new LinearLayout.LayoutParams(-1, -2);
                    bbp.topMargin = dp(8);
                    list.addView(backupBox, bbp);
                    loadBackupCodeSection(svc, backupBox);
                }

                TextView note = buildNoteText(HarpyI18n.t("settings.sec_2fa_note",
                        "to enroll or disable two-factor methods, open manage in X."));
                LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
                np.topMargin = dp(10);
                list.addView(note, np);

                wrapScroll(container, list, 360);
            }

            @Override
            public void onError(BackendTypes.Error err) {
                if (!isAlive()) return;
                container.removeAllViews();
                addRetryView(container,
                        HarpyI18n.t("settings.account_load_failed",
                                "could not load live settings: ")
                                + (err != null ? err.message : ""),
                        new Runnable() {
                            @Override
                            public void run() {
                                loadTwoFactorStatus(container);
                            }
                        });
            }
        });
    }

    private void loadBackupCodeSection(final BackendServices.AccountSettingsService svc,
                                       final LinearLayout box) {
        if (!isAlive()) return;
        box.removeAllViews();
        box.addView(buildStatusText(HarpyI18n.t("settings.sec_backup_code_loading",
                "loading backup code...")));
        svc.fetchBackupCode(new BackendTypes.Callback<String>() {
            @Override
            public void onSuccess(String code) {
                if (!isAlive()) return;
                renderBackupCodeBox(svc, box, code != null ? code : "");
            }

            @Override
            public void onError(BackendTypes.Error err) {
                if (!isAlive()) return;
                renderBackupCodeBox(svc, box, "");
            }
        });
    }

    private void renderBackupCodeBox(final BackendServices.AccountSettingsService svc,
                                     final LinearLayout box,
                                     final String code) {
        if (!isAlive()) return;
        box.removeAllViews();

        TextView label = new TextView(activity);
        label.setText(HarpyI18n.t("settings.sec_backup_code", "backup code"));
        label.setTextSize(12);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.subtext);
        box.addView(label);

        TextView codeView = new TextView(activity);
        codeView.setText(isEmpty(code)
                ? HarpyI18n.t("settings.sec_backup_code_empty", "no backup code available")
                : code);
        codeView.setTextSize(isEmpty(code) ? 13 : 18);
        codeView.setTypeface(isEmpty(code) ? Fonts.openSans(activity, false) : Typeface.MONOSPACE);
        codeView.setTextColor(isEmpty(code) ? theme.subtext : theme.text);
        codeView.setTextIsSelectable(!isEmpty(code));
        codeView.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.background);
        bg.setCornerRadius(dp(8));
        codeView.setBackground(bg);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(4);
        box.addView(codeView, cp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, -2);
        ap.topMargin = dp(6);
        if (!isEmpty(code)) {
            TextView copyBtn = buildInlineButton(
                    HarpyI18n.t("action.copy", "copy"), theme.accent);
            copyBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    copyToClipboard(code);
                    HarpyToast.show(activity, theme,
                            HarpyI18n.t("settings.sec_backup_code_copied", "backup code copied"),
                            false);
                }
            });
            LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(-2, -2);
            copyLp.rightMargin = dp(8);
            actions.addView(copyBtn, copyLp);
        }

        TextView regenBtn = buildInlineButton(
                HarpyI18n.t("settings.sec_backup_code_regen", "generate new code"), theme.accent);
        regenBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmRegenerateBackupCode(svc, box);
            }
        });
        actions.addView(regenBtn, new LinearLayout.LayoutParams(-2, -2));
        box.addView(actions, ap);
    }

    private void confirmRegenerateBackupCode(final BackendServices.AccountSettingsService svc,
                                             final LinearLayout box) {
        if (!isAlive()) return;
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_regen_backup_code_confirm")
                .title(HarpyI18n.t("settings.sec_backup_code_regen", "generate new code"))
                .message(HarpyI18n.t("settings.sec_backup_code_regen_confirm",
                        "generate a new backup code? your previous backup code will stop working."))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.confirm", "confirm"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                svc.regenerateBackupCode(new BackendTypes.Callback<String>() {
                                    @Override
                                    public void onSuccess(String newCode) {
                                        if (!isAlive()) return;
                                        renderBackupCodeBox(svc, box,
                                                newCode != null ? newCode : "");
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("settings.sec_backup_code_regenerated",
                                                        "new backup code generated"), false);
                                    }

                                    @Override
                                    public void onError(BackendTypes.Error err) {
                                        if (!isAlive()) return;
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("settings.account_update_failed",
                                                        "update failed")
                                                        + formatErrSuffix(err), true);
                                    }
                                });
                            }
                        })
                .show();
    }

    private String formatTwoFactorMethod(String method) {
        if ("Totp".equalsIgnoreCase(method)) {
            return HarpyI18n.t("settings.sec_2fa_totp", "authenticator app");
        }
        if ("Sms".equalsIgnoreCase(method)) {
            return HarpyI18n.t("settings.sec_2fa_sms", "text message (SMS)");
        }
        if ("U2fSecurityKey".equalsIgnoreCase(method)) {
            return HarpyI18n.t("settings.sec_2fa_key", "security key");
        }
        if ("BackupCode".equalsIgnoreCase(method)
                || "OldPushBackupCode".equalsIgnoreCase(method)) {
            return HarpyI18n.t("settings.sec_backup_code", "backup code");
        }
        if ("Push".equalsIgnoreCase(method)) {
            return HarpyI18n.t("settings.sec_2fa_push", "login confirmation");
        }
        return method != null ? method : "";
    }

    // ---- 4. Passkeys List ----

    void showPasskeysDialog() {
        if (!isAlive()) return;
        final LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_passkeys_dialog")
                .title(HarpyI18n.t("settings.passkeys", "passkeys"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .positiveButton(HarpyI18n.t("settings.sec_manage_in_x", "manage in X"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                NavIntents.openHostRoute(activity, URL_PASSKEYS);
                            }
                        })
                .show();

        loadPasskeys(container);
    }

    private void loadPasskeys(final LinearLayout container) {
        if (!isAlive()) return;
        container.removeAllViews();
        container.addView(buildStatusText(
                HarpyI18n.t("settings.account_loading", "loading live account settings...")));

        BackendServices.AccountSettingsService svc = HarpyBackend.get().accountSettings();
        svc.fetchPasskeys(new BackendTypes.Callback<List<BackendTypes.PasskeyItem>>() {
            @Override
            public void onSuccess(List<BackendTypes.PasskeyItem> items) {
                if (!isAlive()) return;
                container.removeAllViews();
                LinearLayout list = new LinearLayout(activity);
                list.setOrientation(LinearLayout.VERTICAL);

                if (items == null || items.isEmpty()) {
                    list.addView(buildStatusText(
                            HarpyI18n.t("settings.sec_passkeys_empty",
                                    "no passkeys registered")));
                } else {
                    java.text.DateFormat fmt = DateFormat.getMediumDateFormat(activity);
                    for (int i = 0; i < items.size(); i++) {
                        BackendTypes.PasskeyItem item = items.get(i);
                        String title = !isEmpty(item.clientType)
                                ? item.clientType
                                : HarpyI18n.t("settings.sec_passkey_default", "passkey");
                        String sub = item.createdAtMs > 0L
                                ? HarpyI18n.t("settings.sec_added_on", "added ")
                                + fmt.format(new Date(item.createdAtMs))
                                : null;
                        list.addView(buildKeyValueBlock(title, sub != null ? sub : "", null));
                    }
                }

                TextView note = buildNoteText(HarpyI18n.t("settings.sec_passkeys_note",
                        "adding or deleting passkeys requires X web or the official signed app."));
                LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
                np.topMargin = dp(10);
                list.addView(note, np);

                wrapScroll(container, list, 320);
            }

            @Override
            public void onError(BackendTypes.Error err) {
                if (!isAlive()) return;
                container.removeAllViews();
                addRetryView(container,
                        HarpyI18n.t("settings.account_load_failed",
                                "could not load live settings: ")
                                + (err != null ? err.message : ""),
                        new Runnable() {
                            @Override
                            public void run() {
                                loadPasskeys(container);
                            }
                        });
            }
        });
    }

    // ---- 5. Connected Accounts (SSO) ----

    void showConnectedAccountsDialog() {
        if (!isAlive()) return;
        final LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_connected_accounts_dialog")
                .title(HarpyI18n.t("settings.connected_accounts", "connected accounts"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .positiveButton(HarpyI18n.t("settings.sec_manage_in_x", "manage in X"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                NavIntents.openHostRoute(activity, URL_CONNECTED_ACCOUNTS);
                            }
                        })
                .show();

        loadConnectedAccounts(container);
    }

    private void loadConnectedAccounts(final LinearLayout container) {
        if (!isAlive()) return;
        container.removeAllViews();
        container.addView(buildStatusText(
                HarpyI18n.t("settings.account_loading", "loading live account settings...")));

        BackendServices.AccountSettingsService svc = HarpyBackend.get().accountSettings();
        svc.fetchSettings(new BackendTypes.Callback<BackendTypes.AccountSettings>() {
            @Override
            public void onSuccess(BackendTypes.AccountSettings s) {
                if (!isAlive()) return;
                container.removeAllViews();
                LinearLayout list = new LinearLayout(activity);
                list.setOrientation(LinearLayout.VERTICAL);

                if (s == null || s.ssoConnections.isEmpty()) {
                    list.addView(buildStatusText(
                            HarpyI18n.t("settings.sec_sso_empty", "no connected accounts")));
                } else {
                    String connected = HarpyI18n.t("settings.sec_connected", "connected");
                    for (int i = 0; i < s.ssoConnections.size(); i++) {
                        BackendTypes.SsoConnectionItem item = s.ssoConnections.get(i);
                        list.addView(buildKeyValueBlock(
                                formatSsoProvider(item.provider), connected, null));
                    }
                }

                TextView note = buildNoteText(HarpyI18n.t("settings.sec_sso_note",
                        "to disconnect a sign-in provider, open manage in X."));
                LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(-1, -2);
                np.topMargin = dp(10);
                list.addView(note, np);

                wrapScroll(container, list, 320);
            }

            @Override
            public void onError(BackendTypes.Error err) {
                if (!isAlive()) return;
                container.removeAllViews();
                addRetryView(container,
                        HarpyI18n.t("settings.account_load_failed",
                                "could not load live settings: ")
                                + (err != null ? err.message : ""),
                        new Runnable() {
                            @Override
                            public void run() {
                                loadConnectedAccounts(container);
                            }
                        });
            }
        });
    }

    private String formatSsoProvider(String provider) {
        if (provider == null || provider.isEmpty()) return "";
        if ("google".equalsIgnoreCase(provider)) return "Google";
        if ("apple".equalsIgnoreCase(provider)) return "Apple";
        return provider.substring(0, 1).toUpperCase(Locale.US)
                + (provider.length() > 1 ? provider.substring(1) : "");
    }

    // ---- Shared View Helpers ----

    private EditText buildPasswordField(String hint) {
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setHint(hint);
        input.setHintTextColor(theme.subtext);
        input.setTextColor(theme.text);
        input.setTextSize(15);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        return input;
    }

    private View buildKeyValueBlock(String labelText, String valueText, String badgeText) {
        LinearLayout block = new LinearLayout(activity);
        block.setOrientation(LinearLayout.VERTICAL);
        block.setPadding(0, dp(6), 0, dp(6));

        TextView label = new TextView(activity);
        label.setText(labelText);
        label.setTextSize(12);
        label.setTypeface(Fonts.openSans(activity, false));
        label.setTextColor(theme.subtext);
        block.addView(label);

        if (!isEmpty(valueText)) {
            TextView value = new TextView(activity);
            value.setText(valueText);
            value.setTextSize(15);
            value.setTypeface(Fonts.openSans(activity, false));
            value.setTextColor(theme.text);
            value.setTextIsSelectable(true);
            block.addView(value);
        }

        if (!isEmpty(badgeText)) {
            TextView badge = new TextView(activity);
            badge.setText(badgeText);
            badge.setTextSize(12);
            badge.setTypeface(Fonts.openSans(activity, false));
            badge.setTextColor(theme.accent);
            block.addView(badge);
        }
        return block;
    }

    private TextView buildInlineButton(String text, int color) {
        TextView btn = new TextView(activity);
        btn.setText(text);
        btn.setTextSize(13);
        btn.setTypeface(Fonts.comfortaa(activity, false));
        btn.setTextColor(color);
        btn.setPadding(dp(12), dp(7), dp(12), dp(7));
        btn.setBackground(HarpyButtons.transparentRipple(activity, theme, 8));
        HarpyA11y.button(btn, text);
        return btn;
    }

    private TextView buildStatusText(String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(13);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(theme.subtext);
        tv.setPadding(0, dp(6), 0, dp(6));
        return tv;
    }

    private TextView buildNoteText(String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(12);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(theme.subtext);
        return tv;
    }

    private void addRetryView(LinearLayout container, String msg, final Runnable retry) {
        TextView err = buildStatusText(msg + " · "
                + HarpyI18n.t("settings.tap_retry", "tap to retry"));
        err.setGravity(Gravity.START);
        err.setBackground(HarpyButtons.transparentRipple(activity, theme, 8));
        err.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                retry.run();
            }
        });
        container.addView(err, new LinearLayout.LayoutParams(-1, -2));
    }

    private void wrapScroll(LinearLayout container, View content, int maxHeightDp) {
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(content, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        container.addView(scroll, sp);
        scroll.measure(
                View.MeasureSpec.makeMeasureSpec(HarpyLayout.windowWidthPx(activity) - dp(96),
                        View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        int maxPx = dp(maxHeightDp);
        if (scroll.getMeasuredHeight() > maxPx) {
            LinearLayout.LayoutParams capped = new LinearLayout.LayoutParams(-1, maxPx);
            scroll.setLayoutParams(capped);
        }
    }

    private void copyToClipboard(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(
                    Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("backup_code", text));
            }
        } catch (Throwable ignored) {
        }
    }

    private static String getText(EditText input) {
        return input.getText() != null ? input.getText().toString() : "";
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String formatErrSuffix(BackendTypes.Error err) {
        return (err != null && !isEmpty(err.message)) ? ": " + err.message : "";
    }
}
