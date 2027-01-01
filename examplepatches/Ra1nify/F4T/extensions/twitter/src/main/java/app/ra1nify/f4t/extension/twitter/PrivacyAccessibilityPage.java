package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Privacy Center and accessibility settings page. */
final class PrivacyAccessibilityPage implements HarpyPage {

    static final int MODE_PRIVACY = 0;
    static final int MODE_ACCESSIBILITY = 1;

    private static final String PREFS_NAME = "f4t_harpy";
    private static final String KEY_HIGH_CONTRAST = "highContrastMode";
    private static final String KEY_ALWAYS_ALT = "alwaysShowAltText";
    private static final String KEY_UNDERLINE_LINKS = "underlineLinks";
    private static final String KEY_FOR_YOU_RECS = "allowForYouRecommendations";

    private static final String URL_DOWNLOAD_DATA = "https://x.com/settings/download_your_data";

    interface Host {
        void onPrivacyAccessibilityBack();

        void onOpenKeySecurity();

        void openWebSettings(String url);
    }

    private final Activity activity;
    private final Host host;
    private final PrivacySettingsDialogs settingsDialogs;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final int mode;

    private boolean destroyed;
    private LinearLayout rootView;
    private HarpyPageHeader.Parts headerParts;
    private LinearLayout content;

    // Accessibility preference state.
    private boolean highContrastMode;
    private boolean alwaysShowAltText = true;
    private boolean underlineLinks;
    private boolean allowForYouRecs = true;
    private boolean revertingForYouRecs;

    PrivacyAccessibilityPage(Activity activity, Host host, HarpyTheme theme,
                             int topInsetPx, int mode) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
        this.mode = (mode == MODE_ACCESSIBILITY) ? MODE_ACCESSIBILITY : MODE_PRIVACY;
        loadLocalPrefs();
        this.settingsDialogs = new PrivacySettingsDialogs(
                activity, this.theme, new PrivacySettingsDialogs.Host() {
                    @Override
                    public boolean isDestroyed() {
                        return destroyed;
                    }

                    @Override
                    public boolean isForYouRecsEnabled() {
                        return allowForYouRecs;
                    }

                    @Override
                    public void onForYouRecsChanged(boolean enabled) {
                        allowForYouRecs = enabled;
                        prefs().edit().putBoolean(KEY_FOR_YOU_RECS, enabled).apply();
                        renderContent();
                    }
                });
    }

    private void loadLocalPrefs() {
        try {
            SharedPreferences prefs = activity.getSharedPreferences(
                    PREFS_NAME, Context.MODE_PRIVATE);
            highContrastMode = prefs.getBoolean(KEY_HIGH_CONTRAST, false);
            alwaysShowAltText = prefs.getBoolean(KEY_ALWAYS_ALT, true);
            underlineLinks = prefs.getBoolean(KEY_UNDERLINE_LINKS, false);
            allowForYouRecs = prefs.getBoolean(KEY_FOR_YOU_RECS, true);
        } catch (Throwable ignored) {
            highContrastMode = false;
            alwaysShowAltText = true;
            underlineLinks = false;
            allowForYouRecs = true;
        }
    }

    private SharedPreferences prefs() {
        return activity.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        paintRootBackground();

        View statusSpacer = new View(activity);
        rootView.addView(statusSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(56)));

        ScrollView scroll = new ScrollView(activity);
        scroll.setVerticalScrollBarEnabled(false);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(8), dp(16), dp(36));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        rootView.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        renderContent();
        return rootView;
    }

    @Override
    public boolean onBackPressed() {
        if (host != null) {
            host.onPrivacyAccessibilityBack();
            return true;
        }
        return false;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null || destroyed) return;
        theme = newTheme;
        settingsDialogs.setTheme(newTheme);
        if (rootView == null) return;
        paintRootBackground();
        if (headerParts != null) headerParts.applyTheme(theme);
        renderContent();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
    }

    private void paintRootBackground() {
        if (rootView == null) return;
        if (theme.backgroundColors != null && theme.backgroundColors.length > 1) {
            GradientDrawable bg = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, theme.backgroundColors);
            rootView.setBackground(bg);
        } else {
            rootView.setBackgroundColor(theme.background);
        }
    }

    private View buildHeader() {
        String titleText = (mode == MODE_ACCESSIBILITY)
                ? HarpyI18n.t("settings.accessibility", "accessibility")
                : HarpyI18n.t("drawer.privacy_safety", "privacy & safety");
        headerParts = HarpyPageHeader.build(activity, theme, titleText, true,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.onPrivacyAccessibilityBack();
                    }
                });
        return headerParts.root;
    }

    private void renderContent() {
        if (content == null || destroyed) return;
        content.removeAllViews();
        if (mode == MODE_ACCESSIBILITY) {
            renderAccessibility();
        } else {
            renderPrivacy();
        }
    }

    // ---- MODE_PRIVACY ----

    private void renderPrivacy() {
        addSectionLabel(HarpyI18n.t("privacy.section_moderation",
                "security & moderation"), 4);
        LinearLayout modCard = buildCardContainer();
        modCard.addView(buildNavRow(
                HarpyIcons.Icon.KEY,
                HarpyI18n.t("privacy.key_security", "XChat key security"),
                HarpyI18n.t("privacy.key_security_desc",
                        "encryption keys, backup PIN & safety numbers"),
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.onOpenKeySecurity();
                    }
                }));
        addDivider(modCard);
        modCard.addView(buildToggleRow(
                HarpyIcons.Icon.TRENDING_UP,
                HarpyI18n.t("privacy.for_you_recs", "For You recommendations"),
                HarpyI18n.t("privacy.for_you_recs_desc",
                        "allow personalized recommendations in the For You timeline"),
                allowForYouRecs,
                new ToggleCallback() {
                    @Override
                    public void onChanged(final HarpySwitch sw, final boolean checked) {
                        if (revertingForYouRecs) return;
                        allowForYouRecs = checked;
                        prefs().edit().putBoolean(KEY_FOR_YOU_RECS, checked).apply();
                        if (!HarpyBackend.isInstalled()) return;
                        HarpyBackend.get().users().setForYouRecommendationsEnabled(checked,
                                new BackendTypes.Callback<Boolean>() {
                                    @Override
                                    public void onSuccess(Boolean ok) {
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (destroyed) return;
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
                                                if (destroyed) return;
                                                revertingForYouRecs = true;
                                                allowForYouRecs = !checked;
                                                prefs().edit().putBoolean(KEY_FOR_YOU_RECS, !checked).apply();
                                                sw.setChecked(!checked);
                                                revertingForYouRecs = false;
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
        content.addView(modCard, topMarginParams(8));

        addSectionLabel(HarpyI18n.t("privacy.section_account", "account privacy"), 20);
        LinearLayout accountCard = buildCardContainer();
        accountCard.addView(buildNavRow(
                HarpyIcons.Icon.LOCK,
                HarpyI18n.t("privacy.audience_tagging", "audience & tagging"),
                HarpyI18n.t("privacy.audience_tagging_desc",
                        "protect posts, photo tagging & videos"),
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        settingsDialogs.showAudienceTaggingDialog();
                    }
                }));
        addDivider(accountCard);
        accountCard.addView(buildNavRow(
                HarpyIcons.Icon.EYE,
                HarpyI18n.t("privacy.content_you_see", "content you see"),
                HarpyI18n.t("privacy.content_you_see_desc",
                        "sensitive media display & For You recommendations"),
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        settingsDialogs.showContentYouSeeDialog();
                    }
                }));
        addDivider(accountCard);
        accountCard.addView(buildNavRow(
                HarpyIcons.Icon.PERSON_2,
                HarpyI18n.t("privacy.contacts", "discoverability & contacts"),
                HarpyI18n.t("privacy.contacts_desc",
                        "let others find you by email or phone"),
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        settingsDialogs.showContactsDialog();
                    }
                }));
        addDivider(accountCard);
        accountCard.addView(buildNavRow(
                HarpyIcons.Icon.SHIELD,
                HarpyI18n.t("privacy.ads_data", "data sharing & ads"),
                HarpyI18n.t("privacy.ads_data_desc",
                        "ad personalization, third-party sharing & location history"),
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        settingsDialogs.showAdsDataDialog();
                    }
                }));
        content.addView(accountCard, topMarginParams(8));

        addSectionLabel(HarpyI18n.t("privacy.section_center", "X privacy center"), 20);
        TextView note = new TextView(activity);
        note.setText(HarpyI18n.t("settings.account_note",
                "managed directly by X for account safety."));
        note.setTextSize(12);
        note.setTypeface(Fonts.openSans(activity, false));
        note.setTextColor(theme.subtext);
        content.addView(note, topMarginParams(4));

        LinearLayout webCard = buildCardContainer();
        webCard.addView(buildWebRow(
                HarpyIcons.Icon.DOWNLOAD,
                HarpyI18n.t("privacy.download_archive", "download your data archive"),
                HarpyI18n.t("privacy.download_archive_desc",
                        "request a copy of your X account archive"),
                URL_DOWNLOAD_DATA));
        content.addView(webCard, topMarginParams(8));
    }

    // ---- MODE_ACCESSIBILITY ----

    private void renderAccessibility() {
        addSectionLabel(HarpyI18n.t("a11y.section_visual", "visual & motion"), 4);
        LinearLayout visualCard = buildCardContainer();
        visualCard.addView(buildToggleRow(
                HarpyIcons.Icon.EYE,
                HarpyI18n.t("a11y.high_contrast", "high contrast mode"),
                HarpyI18n.t("a11y.high_contrast_desc",
                        "sharper borders and stronger text separation"),
                highContrastMode,
                new ToggleCallback() {
                    @Override
                    public void onChanged(HarpySwitch sw, boolean checked) {
                        highContrastMode = checked;
                        prefs().edit().putBoolean(KEY_HIGH_CONTRAST, checked).apply();
                    }
                }));
        addDivider(visualCard);
        visualCard.addView(buildToggleRow(
                HarpyIcons.Icon.INFO,
                HarpyI18n.t("a11y.always_show_alt", "always show ALT text badges"),
                HarpyI18n.t("a11y.always_show_alt_desc",
                        "keep image description indicators visible on cards"),
                alwaysShowAltText,
                new ToggleCallback() {
                    @Override
                    public void onChanged(HarpySwitch sw, boolean checked) {
                        alwaysShowAltText = checked;
                        prefs().edit().putBoolean(KEY_ALWAYS_ALT, checked).apply();
                    }
                }));
        addDivider(visualCard);
        visualCard.addView(buildToggleRow(
                HarpyIcons.Icon.LINK,
                HarpyI18n.t("a11y.underline_links", "underline links"),
                HarpyI18n.t("a11y.underline_links_desc",
                        "draw underlines beneath URLs, mentions & hashtags"),
                underlineLinks,
                new ToggleCallback() {
                    @Override
                    public void onChanged(HarpySwitch sw, boolean checked) {
                        underlineLinks = checked;
                        prefs().edit().putBoolean(KEY_UNDERLINE_LINKS, checked).apply();
                    }
                }));
        content.addView(visualCard, topMarginParams(8));

        addSectionLabel(HarpyI18n.t("a11y.section_x_settings", "X accessibility"), 20);
        LinearLayout xCard = buildCardContainer();
        xCard.addView(buildNavRow(
                HarpyIcons.Icon.SETTINGS,
                HarpyI18n.t("a11y.x_settings", "X accessibility settings"),
                HarpyI18n.t("a11y.x_settings_desc",
                        "image description reminders synced with your X account"),
                false,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        settingsDialogs.showAccountAccessibilityDialog();
                    }
                }));
        content.addView(xCard, topMarginParams(8));
    }

    // ---- Shared UI builders ----

    private interface ToggleCallback {
        void onChanged(HarpySwitch sw, boolean checked);
    }

    private View buildToggleRow(HarpyIcons.Icon iconKind, String titleText, String descText,
                                boolean initialValue, final ToggleCallback callback) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(13), dp(14), dp(13));
        row.setMinimumHeight(dp(56));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));

        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
        HarpyA11y.decorative(icon);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(24), dp(24));
        ilp.rightMargin = dp(12);
        row.addView(icon, ilp);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(15);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        textCol.addView(title);

        if (descText != null && !descText.isEmpty()) {
            TextView desc = new TextView(activity);
            desc.setText(descText);
            desc.setTextSize(12);
            desc.setTypeface(Fonts.openSans(activity, false));
            desc.setTextColor(theme.subtext);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-2, -2);
            dlp.topMargin = dp(2);
            textCol.addView(desc, dlp);
        }

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.rightMargin = dp(10);
        row.addView(textCol, tlp);

        final HarpySwitch sw = new HarpySwitch(activity, theme);
        sw.setChecked(initialValue);
        sw.setContentDescription(titleText);
        sw.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(HarpySwitch view, boolean isChecked) {
                if (callback != null) callback.onChanged(view, isChecked);
            }
        });
        row.addView(sw, new LinearLayout.LayoutParams(-2, -2));

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sw.isEnabled()) sw.toggle();
            }
        });
        return row;
    }

    private View buildWebRow(HarpyIcons.Icon iconKind, String titleText, String descText,
                             final String url) {
        return buildNavRow(iconKind, titleText, descText, true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null && url != null) host.openWebSettings(url);
            }
        });
    }

    private View buildNavRow(HarpyIcons.Icon iconKind, String titleText, String descText,
                             boolean external, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(13), dp(14), dp(13));
        row.setMinimumHeight(dp(56));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(onClick);
        HarpyA11y.button(row, titleText);

        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
        HarpyA11y.decorative(icon);
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(24), dp(24));
        ilp.rightMargin = dp(12);
        row.addView(icon, ilp);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(15);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        textCol.addView(title);

        if (descText != null && !descText.isEmpty()) {
            TextView desc = new TextView(activity);
            desc.setText(descText);
            desc.setTextSize(12);
            desc.setTypeface(Fonts.openSans(activity, false));
            desc.setTextColor(theme.subtext);
            LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-2, -2);
            dlp.topMargin = dp(2);
            textCol.addView(desc, dlp);
        }

        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.rightMargin = dp(8);
        row.addView(textCol, tlp);

        HarpyIcons.Icon trailingKind = external
                ? HarpyIcons.Icon.OPEN_EXTERNAL
                : HarpyIcons.Icon.BACK_CHEVRON;
        ImageView trailing = HarpyIcons.create(activity, trailingKind, dp(18), theme.subtext);
        if (!external) trailing.setScaleX(-1f);
        HarpyA11y.decorative(trailing);
        row.addView(trailing, new LinearLayout.LayoutParams(dp(20), dp(20)));
        return row;
    }

    private LinearLayout buildCardContainer() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        if (highContrastMode) {
            bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x99));
        }
        card.setBackground(bg);
        return card;
    }

    private void addSectionLabel(String text, int topMarginDp) {
        TextView label = new TextView(activity);
        label.setText(text);
        label.setTextSize(13);
        label.setTypeface(Fonts.comfortaa(activity, true));
        label.setTextColor(theme.accent);
        label.setPadding(dp(4), 0, dp(4), 0);
        content.addView(label, topMarginParams(topMarginDp));
    }

    private void addDivider(LinearLayout parent) {
        View divider = new View(activity);
        divider.setBackgroundColor(HarpyTheme.withAlpha(theme.divider, 0x55));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(1)));
        lp.leftMargin = dp(52);
        lp.rightMargin = dp(14);
        parent.addView(divider, lp);
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(dpValue);
        return lp;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
