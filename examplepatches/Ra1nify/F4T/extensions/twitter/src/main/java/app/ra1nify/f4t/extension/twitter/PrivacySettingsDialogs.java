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

/** Dialogs for account privacy and accessibility settings. */
final class PrivacySettingsDialogs {

    interface Host {
        boolean isDestroyed();

        boolean isForYouRecsEnabled();

        void onForYouRecsChanged(boolean enabled);
    }

    private interface SettingsCallback {
        void onLoaded(LinearLayout container, BackendTypes.AccountSettings settings);
    }

    private interface Rollback {
        void revert();
    }

    private interface SwitchAction {
        void onToggle(boolean isChecked, Rollback rollback);
    }

    private final Activity activity;
    private HarpyTheme theme;
    private final Host host;

    PrivacySettingsDialogs(Activity activity, HarpyTheme theme, Host host) {
        this.activity = activity;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.host = host;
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
        return host == null || !host.isDestroyed();
    }

    void showAudienceTaggingDialog() {
        openSettingsDialog(
                "f4t_privacy_audience_dialog",
                HarpyI18n.t("privacy.audience_tagging", "audience & tagging"),
                new SettingsCallback() {
                    @Override
                    public void onLoaded(LinearLayout container,
                                         BackendTypes.AccountSettings s) {
                        LinearLayout list = new LinearLayout(activity);
                        list.setOrientation(LinearLayout.VERTICAL);
                        list.addView(buildBoolSettingRow(
                                "protected",
                                HarpyI18n.t("settings.protect_posts", "protect your posts"),
                                HarpyI18n.t("privacy.protect_posts_desc",
                                        "only approved followers can view your posts"),
                                s.isProtected));
                        list.addView(buildBoolSettingRow(
                                "nsfw_user",
                                HarpyI18n.t("privacy.mark_media_sensitive",
                                        "mark media you post as sensitive"),
                                HarpyI18n.t("privacy.mark_media_sensitive_desc",
                                        "flag posts you share as containing sensitive material"),
                                s.nsfwUser));
                        list.addView(buildMediaTaggingRow(s.allowMediaTagging));
                        wrapScroll(container, list, 320);
                    }
                });
    }

    void showContentYouSeeDialog() {
        openSettingsDialog(
                "f4t_privacy_content_dialog",
                HarpyI18n.t("privacy.content_you_see", "content you see"),
                new SettingsCallback() {
                    @Override
                    public void onLoaded(LinearLayout container,
                                         BackendTypes.AccountSettings s) {
                        LinearLayout list = new LinearLayout(activity);
                        list.setOrientation(LinearLayout.VERTICAL);
                        list.addView(buildBoolSettingRow(
                                "display_sensitive_media",
                                HarpyI18n.t("settings.sensitive_media",
                                        "display sensitive media"),
                                HarpyI18n.t("privacy.display_sensitive_desc",
                                        "show media that may contain sensitive content"),
                                s.displaySensitiveMedia));
                        boolean forYouInitial = host != null && host.isForYouRecsEnabled();
                        list.addView(buildSwitchRow(
                                HarpyI18n.t("privacy.for_you_recs",
                                        "For You recommendations"),
                                HarpyI18n.t("privacy.for_you_recs_desc",
                                        "allow personalized recommendations in the For You timeline"),
                                forYouInitial,
                                new SwitchAction() {
                                    @Override
                                    public void onToggle(final boolean isChecked,
                                                         final Rollback rollback) {
                                        HarpyBackend.get().users().setForYouRecommendationsEnabled(
                                                isChecked,
                                                new BackendTypes.Callback<Boolean>() {
                                                    @Override
                                                    public void onSuccess(Boolean ok) {
                                                        activity.runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                if (!isAlive()) return;
                                                                if (host != null) {
                                                                    host.onForYouRecsChanged(isChecked);
                                                                }
                                                                HarpyToast.show(activity, theme,
                                                                        HarpyI18n.t("privacy.for_you_recs_saved",
                                                                                "For You preference updated"),
                                                                        false);
                                                            }
                                                        });
                                                    }

                                                    @Override
                                                    public void onError(BackendTypes.Error err) {
                                                        activity.runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                if (!isAlive()) return;
                                                                rollback.revert();
                                                                HarpyToast.show(activity, theme,
                                                                        HarpyI18n.t("privacy.for_you_recs_failed",
                                                                                "failed to update For You recommendation preference"),
                                                                        true);
                                                            }
                                                        });
                                                    }
                                                });
                                    }
                                }));
                        wrapScroll(container, list, 300);
                    }
                });
    }

    void showContactsDialog() {
        openSettingsDialog(
                "f4t_privacy_contacts_dialog",
                HarpyI18n.t("privacy.contacts", "discoverability & contacts"),
                new SettingsCallback() {
                    @Override
                    public void onLoaded(LinearLayout container,
                                         BackendTypes.AccountSettings s) {
                        LinearLayout list = new LinearLayout(activity);
                        list.setOrientation(LinearLayout.VERTICAL);
                        list.addView(buildBoolSettingRow(
                                "discoverable_by_email",
                                HarpyI18n.t("settings.discover_email",
                                        "discoverable by email"),
                                HarpyI18n.t("privacy.discover_email_desc",
                                        "let people who have your email address find you on X"),
                                s.discoverableByEmail));
                        list.addView(buildBoolSettingRow(
                                "discoverable_by_mobile_phone",
                                HarpyI18n.t("settings.discover_phone",
                                        "discoverable by phone"),
                                HarpyI18n.t("privacy.discover_phone_desc",
                                        "let people who have your phone number find you on X"),
                                s.discoverableByPhone));
                        wrapScroll(container, list, 280);
                    }
                });
    }

    void showAdsDataDialog() {
        openSettingsDialog(
                "f4t_privacy_ads_dialog",
                HarpyI18n.t("privacy.ads_data", "data sharing & ads"),
                new SettingsCallback() {
                    @Override
                    public void onLoaded(LinearLayout container,
                                         BackendTypes.AccountSettings s) {
                        LinearLayout list = new LinearLayout(activity);
                        list.setOrientation(LinearLayout.VERTICAL);
                        list.addView(buildBoolSettingRow(
                                "allow_ads_personalization",
                                HarpyI18n.t("settings.ads_personalization",
                                        "personalized ads"),
                                HarpyI18n.t("privacy.ads_personalization_desc",
                                        "allow personalized ads based on your activity"),
                                s.allowAdsPersonalization));
                        list.addView(buildBoolSettingRow(
                                "allow_sharing_data_for_third_party_personalization",
                                HarpyI18n.t("privacy.third_party_data_sharing",
                                        "share data with business partners"),
                                HarpyI18n.t("privacy.third_party_data_sharing_desc",
                                        "allow sharing non-public data with X business partners"),
                                s.allowSharingDataForThirdParty));
                        list.addView(buildBoolSettingRow(
                                "allow_logged_out_device_personalization",
                                HarpyI18n.t("privacy.logged_out_personalization",
                                        "personalize based on inferred identity"),
                                HarpyI18n.t("privacy.logged_out_personalization_desc",
                                        "personalize experience across logged-out devices"),
                                s.allowLoggedOutDevicePersonalization));
                        list.addView(buildBoolSettingRow(
                                "allow_location_history_personalization",
                                HarpyI18n.t("settings.account_location_history",
                                        "location history personalization"),
                                HarpyI18n.t("privacy.location_history_desc",
                                        "personalize based on places you have been"),
                                s.allowLocationHistory));
                        wrapScroll(container, list, 360);
                    }
                });
    }

    void showAccountAccessibilityDialog() {
        openSettingsDialog(
                "f4t_a11y_account_dialog",
                HarpyI18n.t("a11y.x_settings", "X accessibility settings"),
                new SettingsCallback() {
                    @Override
                    public void onLoaded(LinearLayout container,
                                         BackendTypes.AccountSettings s) {
                        LinearLayout list = new LinearLayout(activity);
                        list.setOrientation(LinearLayout.VERTICAL);
                        list.addView(buildBoolSettingRow(
                                "alt_text_compose_enabled",
                                HarpyI18n.t("a11y.alt_text_reminder",
                                        "receive image description reminder"),
                                HarpyI18n.t("a11y.alt_text_reminder_desc",
                                        "sync X account ALT text compose reminder preference"),
                                s.altTextComposeEnabled));
                        wrapScroll(container, list, 220);
                    }
                });
    }

    private void openSettingsDialog(String tag, String title, final SettingsCallback cb) {
        if (!isAlive() || !HarpyBackend.isInstalled()) {
            if (isAlive()) {
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("privacy.backend_unavailable",
                                "account settings unavailable right now"),
                        false);
            }
            return;
        }
        final LinearLayout container = createLoadingContainer();
        new HarpyDialog.Builder(activity, theme)
                .tag(tag)
                .title(title)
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
                                            HarpyI18n.t("privacy.load_failed",
                                                    "failed to load account privacy settings"));
                                    return;
                                }
                                cb.onLoaded(container, settings);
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
                                String msg = HarpyI18n.t("privacy.load_failed",
                                        "failed to load account privacy settings");
                                addMessageText(container, msg);
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private View buildBoolSettingRow(final String apiKey, String label, String subtitle,
                                     boolean initial) {
        return buildSwitchRow(label, subtitle, initial, new SwitchAction() {
            @Override
            public void onToggle(boolean isChecked, final Rollback rollback) {
                HarpyBackend.get().accountSettings().updateBooleanSetting(
                        apiKey, isChecked,
                        new BackendTypes.Callback<BackendTypes.AccountSettings>() {
                            @Override
                            public void onSuccess(BackendTypes.AccountSettings updated) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!isAlive()) return;
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("settings.saved", "saved"), false);
                                    }
                                });
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (!isAlive()) return;
                                        rollback.revert();
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("privacy.update_failed",
                                                        "failed to update setting"),
                                                true);
                                    }
                                });
                            }
                        });
            }
        });
    }

    private View buildMediaTaggingRow(String initialRaw) {
        final String[] values = {"all", "following", "none"};
        final String[] labels = {
                HarpyI18n.t("settings.media_tag_all", "anyone"),
                HarpyI18n.t("settings.media_tag_following", "people you follow"),
                HarpyI18n.t("settings.media_tag_none", "no one")
        };
        final String[] currentValue = {normalizeTagValue(initialRaw)};
        final String titleText = HarpyI18n.t("settings.account_media_tagging",
                "who can tag you");

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(12), dp(8), dp(12));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(14);
        title.setTypeface(Fonts.openSans(activity, false));
        title.setTextColor(theme.text);
        texts.addView(title);

        final TextView valueView = new TextView(activity);
        valueView.setText(labelForTagValue(currentValue[0], values, labels));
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

        HarpyA11y.button(row, titleText);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isAlive()) return;
                new HarpyDialog.Builder(activity, theme)
                        .tag("f4t_privacy_media_tag_picker")
                        .title(titleText)
                        .items(labels, new HarpyDialog.OnItemClickListener() {
                            @Override
                            public void onItemClick(HarpyDialog dialog, int index) {
                                if (index < 0 || index >= values.length) return;
                                final String prev = currentValue[0];
                                final String next = values[index];
                                if (prev.equalsIgnoreCase(next)) return;
                                currentValue[0] = next;
                                valueView.setText(labels[index]);
                                HarpyBackend.get().accountSettings().updateStringSetting(
                                        "allow_media_tagging", next,
                                        new BackendTypes.Callback<BackendTypes.AccountSettings>() {
                                            @Override
                                            public void onSuccess(BackendTypes.AccountSettings s) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (!isAlive()) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("settings.saved", "saved"),
                                                                false);
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (!isAlive()) return;
                                                        currentValue[0] = prev;
                                                        valueView.setText(labelForTagValue(
                                                                prev, values, labels));
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("privacy.update_failed",
                                                                        "failed to update setting"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                        .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                        .show();
            }
        });
        return row;
    }

    private static String normalizeTagValue(String raw) {
        String clean = raw != null ? raw.trim() : "";
        if ("following".equalsIgnoreCase(clean)) return "following";
        if ("none".equalsIgnoreCase(clean)) return "none";
        return "all";
    }

    private static String labelForTagValue(String val, String[] values, String[] labels) {
        for (int i = 0; i < values.length; i++) {
            if (values[i].equalsIgnoreCase(val)) return labels[i];
        }
        return val;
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
        FrameLayout spinWrap = new FrameLayout(activity);
        spinWrap.setPadding(0, dp(24), 0, dp(24));
        spinWrap.addView(new HarpySpinner(activity, theme),
                new FrameLayout.LayoutParams(dp(28), dp(28), Gravity.CENTER));
        container.addView(spinWrap, new LinearLayout.LayoutParams(-1, -2));
        return container;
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
