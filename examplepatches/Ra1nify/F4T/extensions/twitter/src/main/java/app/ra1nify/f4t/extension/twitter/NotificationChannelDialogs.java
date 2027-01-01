package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Dialogs for email, push, SMS, quality filter, and muted filter settings. */
final class NotificationChannelDialogs {

    interface LifecycleCheck {
        boolean isDestroyed();
    }

    private final Activity activity;
    private HarpyTheme theme;
    private final LifecycleCheck lifecycle;

    NotificationChannelDialogs(Activity activity, HarpyTheme theme, LifecycleCheck lifecycle) {
        this.activity = activity;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.lifecycle = lifecycle;
    }

    void setTheme(HarpyTheme newTheme) {
        if (newTheme != null) {
            this.theme = newTheme;
        }
    }

    private boolean isAlive() {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        return lifecycle == null || !lifecycle.isDestroyed();
    }

    void showEmailDialog() {
        if (!isAlive() || !HarpyBackend.isInstalled()) return;
        final LinearLayout container = createLoadingContainer();
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_email_notif_dialog")
                .title(HarpyI18n.t("notifications_settings.email", "Email notifications"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();

        HarpyBackend.get().users().fetchEmailNotificationSettings(
                new BackendTypes.Callback<BackendTypes.EmailNotificationSettings>() {
                    @Override
                    public void onSuccess(final BackendTypes.EmailNotificationSettings settings) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                container.removeAllViews();
                                if (settings == null) {
                                    addMessageText(container,
                                            HarpyI18n.t("notifications_settings.email_load_failed",
                                                    "failed to load email notification settings"));
                                    return;
                                }
                                populateEmailToggles(container, settings);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                container.removeAllViews();
                                String msg = HarpyI18n.t("notifications_settings.email_load_failed",
                                        "failed to load email notification settings");
                                addMessageText(container, msg);
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    void showPushDialog() {
        showChannelDialog(false);
    }

    void showSmsDialog() {
        showChannelDialog(true);
    }

    private void showChannelDialog(final boolean isSms) {
        if (!isAlive() || !HarpyBackend.isInstalled()) return;
        final LinearLayout container = createLoadingContainer();
        String title = isSms
                ? HarpyI18n.t("notifications_settings.sms", "SMS notifications")
                : HarpyI18n.t("notifications_settings.push", "Push notifications");
        new HarpyDialog.Builder(activity, theme)
                .tag(isSms ? "f4t_sms_notif_dialog" : "f4t_push_notif_dialog")
                .title(title)
                .view(container)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();
        loadChannelInto(container, isSms);
    }

    private void loadChannelInto(final LinearLayout container, final boolean isSms) {
        container.removeAllViews();
        addSpinner(container);
        HarpyBackend.get().users().fetchNotificationChannelSettings(
                activity, isSms,
                new BackendTypes.Callback<BackendTypes.NotificationChannelSettings>() {
                    @Override
                    public void onSuccess(final BackendTypes.NotificationChannelSettings settings) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                container.removeAllViews();
                                if (settings == null || !settings.available) {
                                    String msg = isSms
                                            ? HarpyI18n.t("notifications_settings.sms_unavailable",
                                                    "SMS notifications are unavailable for this account or disabled by X.")
                                            : HarpyI18n.t("notifications_settings.push_unavailable",
                                                    "Push settings are unavailable right now. Open X once so push registration finishes, then retry.");
                                    addMessageText(container, msg);
                                    if (!isSms) {
                                        addRetryButton(container, new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                loadChannelInto(container, false);
                                            }
                                        });
                                    }
                                    return;
                                }
                                if (settings.sections.isEmpty()) {
                                    String msg = isSms
                                            ? HarpyI18n.t("notifications_settings.sms_unavailable",
                                                    "SMS notifications are unavailable for this account or disabled by X.")
                                            : HarpyI18n.t("notifications_settings.push_load_failed",
                                                    "failed to load push notification settings");
                                    addMessageText(container, msg);
                                    return;
                                }
                                populateChannelSections(container, settings);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                container.removeAllViews();
                                String msg = isSms
                                        ? HarpyI18n.t("notifications_settings.sms_load_failed",
                                                "failed to load SMS notification settings")
                                        : HarpyI18n.t("notifications_settings.push_load_failed",
                                                "failed to load push notification settings");
                                addMessageText(container, msg);
                                addRetryButton(container, new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        loadChannelInto(container, isSms);
                                    }
                                });
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    void showQualityFilterDialog() {
        if (!isAlive() || !HarpyBackend.isInstalled()) return;
        final LinearLayout container = createLoadingContainer();
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_notif_filters_dialog")
                .title(HarpyI18n.t("notifications_settings.filters", "Notification filters"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();

        HarpyBackend.get().accountSettings().fetchSettings(
                new BackendTypes.Callback<BackendTypes.AccountSettings>() {
                    @Override
                    public void onSuccess(final BackendTypes.AccountSettings settings) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                container.removeAllViews();
                                if (settings == null) {
                                    addMessageText(container,
                                            HarpyI18n.t("notifications_settings.filters_load_failed",
                                                    "failed to load notification filters"));
                                    return;
                                }
                                populateQualityFilterRow(container, settings.universalQualityFiltering);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                container.removeAllViews();
                                String msg = HarpyI18n.t("notifications_settings.filters_load_failed",
                                        "failed to load notification filters");
                                addMessageText(container, msg);
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    void showMutedNotificationsDialog() {
        if (!isAlive() || !HarpyBackend.isInstalled()) return;
        final LinearLayout container = createLoadingContainer();
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_muted_notif_dialog")
                .title(HarpyI18n.t("notifications_settings.muted", "Muted notifications"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();

        HarpyBackend.get().users().fetchMutedNotificationFilters(
                new BackendTypes.Callback<BackendTypes.MutedNotificationFilters>() {
                    @Override
                    public void onSuccess(final BackendTypes.MutedNotificationFilters filters) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                container.removeAllViews();
                                if (filters == null) {
                                    addMessageText(container,
                                            HarpyI18n.t("notifications_settings.muted_load_failed",
                                                    "failed to load muted notification filters"));
                                    return;
                                }
                                populateMutedFilters(container, filters);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                container.removeAllViews();
                                String msg = HarpyI18n.t("notifications_settings.muted_load_failed",
                                        "failed to load muted notification filters");
                                addMessageText(container, msg);
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private void populateEmailToggles(LinearLayout container,
                                      BackendTypes.EmailNotificationSettings s) {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.addView(buildEmailToggleRow("send_twitter_emails",
                HarpyI18n.t("notifications_settings.email_master", "Email notifications"),
                s.sendTwitterEmails));
        list.addView(buildEmailToggleRow("send_new_direct_text_email",
                HarpyI18n.t("notifications_settings.email_dm", "Direct messages"),
                s.sendNewDirectTextEmail));
        list.addView(buildEmailToggleRow("send_network_activity_email",
                HarpyI18n.t("notifications_settings.email_activity", "Activity & mentions"),
                s.sendNetworkActivityEmail));
        list.addView(buildEmailToggleRow("send_shared_tweet_email",
                HarpyI18n.t("notifications_settings.email_shared_post", "Shared posts"),
                s.sendSharedTweetEmail));
        list.addView(buildEmailToggleRow("send_login_notification_email",
                HarpyI18n.t("notifications_settings.email_login", "Login alerts"),
                s.sendLoginNotificationEmail));
        list.addView(buildEmailToggleRow("send_account_updates_email",
                HarpyI18n.t("notifications_settings.email_account", "Account updates"),
                s.sendAccountUpdatesEmail));
        list.addView(buildEmailToggleRow("send_follow_recs_email",
                HarpyI18n.t("notifications_settings.email_follow_recs", "Follow recommendations"),
                s.sendFollowRecsEmail));
        list.addView(buildEmailToggleRow("send_email_newsletter",
                HarpyI18n.t("notifications_settings.email_newsletter", "Newsletters & digests"),
                s.sendEmailNewsletter));
        list.addView(buildEmailToggleRow("send_partner_email",
                HarpyI18n.t("notifications_settings.email_partner", "Partner & marketing"),
                s.sendPartnerEmail));
        wrapScroll(container, list, 340);
    }

    private View buildEmailToggleRow(final String fieldKey, String label, boolean initial) {
        return buildSwitchRow(label, null, initial, new SwitchAction() {
            @Override
            public void onToggle(final boolean isChecked, final Rollback rollback) {
                HarpyBackend.get().users().updateEmailNotificationSetting(fieldKey, isChecked,
                        new BackendTypes.Callback<Boolean>() {
                            @Override
                            public void onSuccess(Boolean ok) {
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!isAlive()) return;
                                        rollback.revert();
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("notifications_settings.email_update_failed",
                                                        "failed to update email notification setting"),
                                                true);
                                    }
                                });
                            }
                        });
            }
        });
    }

    private void populateQualityFilterRow(LinearLayout container, boolean initial) {
        View row = buildSwitchRow(
                HarpyI18n.t("notifications_settings.quality_filter", "Quality filter"),
                HarpyI18n.t("notifications_settings.quality_filter_desc",
                        "Filter lower-quality content from your notifications"),
                initial,
                new SwitchAction() {
                    @Override
                    public void onToggle(final boolean isChecked, final Rollback rollback) {
                        String wire = isChecked ? "enabled" : "disabled";
                        HarpyBackend.get().accountSettings().updateStringSetting(
                                "universal_quality_filtering", wire,
                                new BackendTypes.Callback<BackendTypes.AccountSettings>() {
                                    @Override
                                    public void onSuccess(BackendTypes.AccountSettings updated) {
                                    }

                                    @Override
                                    public void onError(BackendTypes.Error err) {
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (!isAlive()) return;
                                                rollback.revert();
                                                HarpyToast.show(activity, theme,
                                                        HarpyI18n.t("notifications_settings.filters_update_failed",
                                                                "failed to update notification filter"),
                                                        true);
                                            }
                                        });
                                    }
                                });
                    }
                });
        container.addView(row);
    }

    private void populateMutedFilters(LinearLayout container,
                                      BackendTypes.MutedNotificationFilters f) {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);

        TextView hint = new TextView(activity);
        hint.setText(HarpyI18n.t("notifications_settings.muted_section_hint",
                "Mute notifications from people who match any of these:"));
        hint.setTextSize(12.5f);
        hint.setTypeface(Fonts.openSans(activity, false));
        hint.setTextColor(theme.subtext);
        hint.setPadding(dp(8), dp(2), dp(8), dp(8));
        list.addView(hint);

        list.addView(buildMutedToggleRow("filter_not_following",
                HarpyI18n.t("notifications_settings.muted_not_following", "You don't follow"),
                f.filterNotFollowing));
        list.addView(buildMutedToggleRow("filter_not_followed_by",
                HarpyI18n.t("notifications_settings.muted_not_followed_by", "Who don't follow you"),
                f.filterNotFollowedBy));
        list.addView(buildMutedToggleRow("filter_new_users",
                HarpyI18n.t("notifications_settings.muted_new_account", "With a new account"),
                f.filterNewUsers));
        list.addView(buildMutedToggleRow("filter_default_profile_image",
                HarpyI18n.t("notifications_settings.muted_default_avatar", "With a default profile photo"),
                f.filterDefaultProfileImage));
        list.addView(buildMutedToggleRow("filter_no_confirmed_email",
                HarpyI18n.t("notifications_settings.muted_no_email", "Who haven't confirmed their email"),
                f.filterNoConfirmedEmail));
        list.addView(buildMutedToggleRow("filter_no_confirmed_phone",
                HarpyI18n.t("notifications_settings.muted_no_phone", "Who haven't confirmed their phone number"),
                f.filterNoConfirmedPhone));

        wrapScroll(container, list, 340);
    }

    private View buildMutedToggleRow(final String filterKey, String label, boolean initial) {
        return buildSwitchRow(label, null, initial, new SwitchAction() {
            @Override
            public void onToggle(boolean isChecked, final Rollback rollback) {
                HarpyBackend.get().users().updateMutedNotificationFilter(
                        filterKey, isChecked,
                        new BackendTypes.Callback<BackendTypes.MutedNotificationFilters>() {
                            @Override
                            public void onSuccess(BackendTypes.MutedNotificationFilters updated) {
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!isAlive()) return;
                                        rollback.revert();
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("notifications_settings.muted_update_failed",
                                                        "failed to update muted notification filter"),
                                                true);
                                    }
                                });
                            }
                        });
            }
        });
    }

    private void populateChannelSections(LinearLayout container,
                                         final BackendTypes.NotificationChannelSettings settings) {
        final Map<String, String> valueState =
                new LinkedHashMap<String, String>(settings.values);
        final String[] checksumRef = {settings.checksum != null ? settings.checksum : ""};

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);

        for (int i = 0; i < settings.sections.size(); i++) {
            BackendTypes.NotificationSettingSection sec = settings.sections.get(i);
            if (sec.header != null && !sec.header.isEmpty()) {
                TextView header = new TextView(activity);
                header.setText(sec.header);
                header.setTextSize(13);
                header.setTypeface(Fonts.comfortaa(activity, true));
                header.setTextColor(theme.accent);
                header.setPadding(dp(8), dp(i == 0 ? 4 : 14), dp(8), dp(4));
                list.addView(header);
            }
            for (int j = 0; j < sec.entries.size(); j++) {
                final BackendTypes.NotificationSettingEntry entry = sec.entries.get(j);
                String currentVal = resolveEntryValue(entry, valueState);
                if (isToggleEntry(entry)) {
                    boolean checked = "on".equalsIgnoreCase(currentVal)
                            || "true".equalsIgnoreCase(currentVal);
                    String desc = !entry.description.isEmpty() ? entry.description : null;
                    list.addView(buildSwitchRow(entry.name, desc, checked, new SwitchAction() {
                        @Override
                        public void onToggle(boolean isChecked, final Rollback rollback) {
                            final String prevVal = valueState.get(entry.id);
                            final String nextVal = isChecked ? "on" : "off";
                            valueState.put(entry.id, nextVal);
                            saveChannelValue(settings.isSms, checksumRef, valueState,
                                    entry.id, nextVal, new Runnable() {
                                        @Override
                                        public void run() {
                                            if (prevVal != null) {
                                                valueState.put(entry.id, prevVal);
                                            } else {
                                                valueState.remove(entry.id);
                                            }
                                            rollback.revert();
                                        }
                                    });
                        }
                    }));
                } else {
                    list.addView(buildSelectionEntryRow(
                            entry, settings.isSms, checksumRef, valueState));
                }
            }
        }
        wrapScroll(container, list, 380);
    }

    private View buildSelectionEntryRow(final BackendTypes.NotificationSettingEntry entry,
                                        final boolean isSms,
                                        final String[] checksumRef,
                                        final Map<String, String> valueState) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(10), dp(8), dp(10));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(entry.name);
        title.setTextSize(14);
        title.setTypeface(Fonts.openSans(activity, false));
        title.setTextColor(theme.text);
        texts.addView(title);

        final TextView valueView = new TextView(activity);
        valueView.setText(labelForValue(entry, resolveEntryValue(entry, valueState)));
        valueView.setTextSize(12);
        valueView.setTypeface(Fonts.openSans(activity, false));
        valueView.setTextColor(theme.subtext);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(-2, -2);
        vLp.topMargin = dp(2);
        texts.addView(valueView, vLp);

        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView chevron = HarpyIcons.create(activity, HarpyIcons.Icon.CHEVRON_DOWN,
                dp(14), theme.subtext);
        chevron.setRotation(-90f);
        HarpyA11y.decorative(chevron);
        LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        cLp.leftMargin = dp(8);
        row.addView(chevron, cLp);

        HarpyA11y.button(row, entry.name);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSelectionPicker(entry, isSms, checksumRef, valueState, valueView);
            }
        });
        return row;
    }

    private void showSelectionPicker(final BackendTypes.NotificationSettingEntry entry,
                                     final boolean isSms,
                                     final String[] checksumRef,
                                     final Map<String, String> valueState,
                                     final TextView valueView) {
        if (!isAlive() || entry.selectionKeys.isEmpty()) return;
        String[] labels = entry.selectionLabels.toArray(new String[0]);
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_notif_choice_dialog")
                .title(entry.name)
                .items(labels, new HarpyDialog.OnItemClickListener() {
                    @Override
                    public void onItemClick(HarpyDialog dialog, int index) {
                        if (index < 0 || index >= entry.selectionKeys.size()) return;
                        final String prevVal = resolveEntryValue(entry, valueState);
                        final String nextVal = entry.selectionKeys.get(index);
                        valueState.put(entry.id, nextVal);
                        valueView.setText(labelForValue(entry, nextVal));
                        saveChannelValue(isSms, checksumRef, valueState, entry.id, nextVal,
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        valueState.put(entry.id, prevVal);
                                        valueView.setText(labelForValue(entry, prevVal));
                                    }
                                });
                    }
                })
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
    }

    private void saveChannelValue(final boolean isSms,
                                  final String[] checksumRef,
                                  Map<String, String> valueState,
                                  String entryId,
                                  String nextVal,
                                  final Runnable onRollback) {
        Map<String, String> delta = new HashMap<String, String>(valueState);
        delta.put(entryId, nextVal);
        HarpyBackend.get().users().saveNotificationChannelSettings(
                activity, isSms, checksumRef[0], delta,
                new BackendTypes.Callback<BackendTypes.NotificationChannelSettings>() {
                    @Override
                    public void onSuccess(BackendTypes.NotificationChannelSettings updated) {
                        if (updated != null && updated.checksum != null
                                && !updated.checksum.isEmpty()) {
                            checksumRef[0] = updated.checksum;
                        }
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (!isAlive()) return;
                                if (onRollback != null) onRollback.run();
                                String msg = isSms
                                        ? HarpyI18n.t("notifications_settings.sms_update_failed",
                                                "failed to update SMS notification setting")
                                        : HarpyI18n.t("notifications_settings.push_update_failed",
                                                "failed to update push notification setting");
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private static boolean isToggleEntry(BackendTypes.NotificationSettingEntry entry) {
        if (entry == null) return true;
        if ("on_off".equalsIgnoreCase(entry.controlType)) return true;
        if (entry.selectionKeys.isEmpty()) return true;
        if (entry.selectionKeys.size() == 2) {
            boolean hasOn = false;
            boolean hasOff = false;
            for (int i = 0; i < 2; i++) {
                String k = entry.selectionKeys.get(i);
                if ("on".equalsIgnoreCase(k)) hasOn = true;
                if ("off".equalsIgnoreCase(k)) hasOff = true;
            }
            return hasOn && hasOff;
        }
        return false;
    }

    private static String resolveEntryValue(BackendTypes.NotificationSettingEntry entry,
                                            Map<String, String> values) {
        if (entry == null) return "";
        String v = values != null ? values.get(entry.id) : null;
        if (v != null && !v.isEmpty()) return v;
        if (!entry.defaultSelections.isEmpty()) {
            return entry.defaultSelections.get(0);
        }
        return isToggleEntry(entry) ? "off" : "";
    }

    private static String labelForValue(BackendTypes.NotificationSettingEntry entry, String val) {
        if (entry == null || val == null) return "";
        List<String> keys = entry.selectionKeys;
        List<String> labels = entry.selectionLabels;
        for (int i = 0; i < keys.size() && i < labels.size(); i++) {
            if (val.equalsIgnoreCase(keys.get(i))) {
                return labels.get(i);
            }
        }
        return val;
    }

    private interface Rollback {
        void revert();
    }

    private interface SwitchAction {
        void onToggle(boolean isChecked, Rollback rollback);
    }

    private View buildSwitchRow(String label, String subtitle, boolean initial,
                                final SwitchAction action) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(10), dp(8), dp(10));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(label);
        title.setTextSize(14);
        title.setTypeface(Fonts.openSans(activity, false));
        title.setTextColor(theme.text);
        texts.addView(title);

        if (subtitle != null && !subtitle.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(subtitle);
            sub.setTextSize(12);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(-1, -2);
            sLp.topMargin = dp(2);
            texts.addView(sub, sLp);
        }

        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        final HarpySwitch sw = new HarpySwitch(activity, theme);
        sw.setChecked(initial);
        sw.setContentDescription(label);
        final boolean[] reverting = {false};
        final Rollback rollback = new Rollback() {
            @Override
            public void revert() {
                reverting[0] = true;
                sw.setChecked(!sw.isChecked());
                reverting[0] = false;
            }
        };
        sw.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                if (reverting[0] || action == null) return;
                action.onToggle(isChecked, rollback);
            }
        });
        LinearLayout.LayoutParams swLp = new LinearLayout.LayoutParams(-2, -2);
        swLp.leftMargin = dp(10);
        row.addView(sw, swLp);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sw.setChecked(!sw.isChecked());
            }
        });
        return row;
    }

    private LinearLayout createLoadingContainer() {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        addSpinner(container);
        return container;
    }

    private void addSpinner(LinearLayout container) {
        FrameLayout spinWrap = new FrameLayout(activity);
        spinWrap.setPadding(0, dp(24), 0, dp(24));
        spinWrap.addView(new HarpySpinner(activity, theme),
                new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
        container.addView(spinWrap, new LinearLayout.LayoutParams(-1, -2));
    }

    private void addMessageText(LinearLayout container, String msg) {
        TextView tv = new TextView(activity);
        tv.setText(msg);
        tv.setTextSize(13.5f);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(theme.subtext);
        tv.setPadding(dp(8), dp(14), dp(8), dp(14));
        container.addView(tv);
    }

    private void addRetryButton(LinearLayout container, View.OnClickListener onRetry) {
        String label = HarpyI18n.t("common.retry", "retry");
        TextView btn = HarpyButtons.outlined(activity, theme, label, theme.primary, onRetry);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(8);
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(8);
        container.addView(btn, lp);
    }

    private void wrapScroll(LinearLayout container, LinearLayout list, int maxHeightDp) {
        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(list, new ScrollView.LayoutParams(-1, -2));
        container.addView(scroll, new LinearLayout.LayoutParams(-1, dp(maxHeightDp)));
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
