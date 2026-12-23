package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Project About page, aligned with the upstream About layout (vol 26 section 2.2):
 * free-standing wordmark + feather brand header, one grouped info card
 * (version / GitHub links), licenses subpage, privacy row, original X fallback.
 * Donation rows from upstream are intentionally omitted (no monetization).
 */
final class AboutPage implements HarpyPage {

    interface Host {
        void onAboutBack();

        void onOpenOriginal();

        void onOpenUrl(String url);
    }

    private static final String HARPY_GITHUB_URL = "https://github.com/robertodoering/harpy";
    private static final String HARPY_TWITTER_URL = "https://x.com/harpy_app";
    private static final String F4T_GITHUB_URL = "https://github.com/Ra1nify/F4T";
    private static final String HARPY_PRIVACY_URL =
            "https://github.com/robertodoering/harpy/blob/master/PRIVACY.md";

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;
    private boolean showingLicenses;

    private ScrollView rootView;
    private LinearLayout content;

    AboutPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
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

    private void buildContent() {
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        if (showingLicenses) {
            buildLicensesContent();
        } else {
            buildMainContent();
        }
    }

    private void buildMainContent() {
        content.addView(buildHeader(HarpyI18n.t("settings.about", "about")), topMarginParams(16));
        content.addView(buildBrandHeader(), topMarginParams(24));
        content.addView(buildInfoCard(), topMarginParams(24));

        content.addView(buildInfoRow(
                HarpyIcons.Icon.LIST_BULLET,
                HarpyI18n.t("about.licenses", "licenses"),
                HarpyI18n.t("about.licenses_desc",
                        "Morphe bundle, upstream Harpy & font licenses"),
                theme.text, theme.subtext,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showingLicenses = true;
                        rebuild();
                    }
                }), topMarginParams(16));

        content.addView(buildInfoRow(
                HarpyIcons.Icon.INFO,
                HarpyI18n.t("about.privacy_policy", "privacy policy"),
                HarpyI18n.t("about.privacy_desc",
                        "All data stays inside the X app; this UI uploads nothing"),
                theme.text, theme.subtext,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenUrl(HARPY_PRIVACY_URL);
                    }
                }), topMarginParams(12));
    }

    private View buildBrandHeader() {
        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView wordmark = new TextView(activity);
        wordmark.setText("Harpy");
        wordmark.setTextSize(48);
        wordmark.setTypeface(Fonts.comfortaaLight(activity));
        wordmark.setTextColor(theme.text);
        wordmark.setGravity(Gravity.CENTER);
        column.addView(wordmark);

        Bitmap logo = HarpyLogo.bitmap(activity);
        if (logo != null) {
            ImageView image = new ImageView(activity);
            image.setImageBitmap(logo);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(dp(56), dp(56));
            lp.topMargin = dp(16);
            column.addView(image, lp);
        } else {
            TextView mark = new TextView(activity);
            mark.setText("H");
            mark.setTextSize(24);
            mark.setTypeface(Fonts.comfortaaLight(activity));
            mark.setTextColor(theme.onPrimary);
            mark.setGravity(Gravity.CENTER);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(theme.accent);
            mark.setBackground(circle);
            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(dp(56), dp(56));
            lp.topMargin = dp(16);
            column.addView(mark, lp);
        }
        return column;
    }

    private View buildInfoCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(8), dp(16), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        card.addView(buildGroupedRow(HarpyIcons.Icon.HISTORY,
                HarpyI18n.t("about.version", "version"),
                HarpyI18n.t("about.version_desc",
                        "Harpy for X \u2014 F4T Morphe patch bundle"),
                theme.text, theme.subtext, null));
        card.addView(buildGroupedRow(HarpyIcons.Icon.LINK,
                HarpyI18n.t("about.harpy_github", "harpy on GitHub"),
                "github.com/robertodoering/harpy",
                theme.text, theme.secondary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenUrl(HARPY_GITHUB_URL);
                    }
                }));
        card.addView(buildGroupedRow(HarpyIcons.Icon.SHARE,
                HarpyI18n.t("about.harpy_twitter", "harpy on Twitter"),
                "@harpy_app",
                theme.text, theme.secondary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenUrl(HARPY_TWITTER_URL);
                    }
                }));
        card.addView(buildGroupedRow(HarpyIcons.Icon.LINK,
                HarpyI18n.t("about.f4t_github", "F4T on GitHub"),
                "github.com/Ra1nify/F4T",
                theme.text, theme.secondary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        host.onOpenUrl(F4T_GITHUB_URL);
                    }
                }));
        return card;
    }

    private View buildGroupedRow(HarpyIcons.Icon iconKind, String titleText,
                                 String subtitleText, int titleColor,
                                 int subtitleColor, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));
        if (onClick != null) row.setOnClickListener(onClick);

        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
        icon.setPadding(dp(6), dp(6), dp(6), dp(6));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
        row.addView(icon);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(titleColor);
        texts.addView(title);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(subtitleText);
            sub.setTextSize(13);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(subtitleColor);
            sub.setSingleLine(true);
            sub.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
            subParams.topMargin = dp(2);
            texts.addView(sub, subParams);
        }

        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, -2, 1f);
        textsParams.leftMargin = dp(12);
        row.addView(texts, textsParams);
        return row;
    }

    private void buildLicensesContent() {
        content.addView(buildHeader(HarpyI18n.t("about.licenses", "licenses")),
                topMarginParams(16));
        content.addView(buildLicenseCard("F4T Morphe Patch Bundle",
                "Morphe patch bundle and Harpy-style Android extension for X.\n"
                        + "Source: https://github.com/Ra1nify/F4T"), topMarginParams(16));
        content.addView(buildLicenseCard("Harpy (Upstream UI Design)",
                "Original Flutter Twitter client by Roberto Doering.\n"
                        + "MIT License \u2014 https://github.com/robertodoering/harpy"),
                topMarginParams(12));
        content.addView(buildLicenseCard("Comfortaa",
                "Display typeface designed by Johan Aakerlund.\n"
                        + "Licensed under the SIL Open Font License (OFL) 1.1."),
                topMarginParams(12));
        content.addView(buildLicenseCard("Open Sans",
                "Body typeface designed by Steve Matteson.\n"
                        + "Licensed under the SIL Open Font License (OFL) 1.1."),
                topMarginParams(12));
        content.addView(buildLicenseCard("Noto Sans",
                "Sans-serif typeface by Google.\n"
                        + "Licensed under the SIL Open Font License (OFL) 1.1."),
                topMarginParams(12));
    }

    private View buildHeader(String titleText) {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView back = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.accent);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (showingLicenses) {
                    showingLicenses = false;
                    rebuild();
                } else {
                    host.onAboutBack();
                }
            }
        });
        header.addView(back);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(20);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));
        if (!showingLicenses) {
            ImageView more = HarpyIcons.create(activity,
                    HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(20), theme.text);
            more.setPadding(dp(10), dp(10), dp(10), dp(10));
            more.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
            more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showOverflowMenu();
                }
            });
            header.addView(more);
        } else {
            View headerSpacer = new View(activity);
            header.addView(headerSpacer, new LinearLayout.LayoutParams(dp(40), 1));
        }
        return header;
    }

    private void showOverflowMenu() {
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        ViewGroup decor = (ViewGroup) decorView;
        final String tag = "f4t_about_menu";
        if (decor.findViewWithTag(tag) != null) return;
        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(tag);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (overlay.getParent() instanceof ViewGroup) {
                    ((ViewGroup) overlay.getParent()).removeView(overlay);
                }
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(8), 0, dp(16));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        View handle = new View(activity);
        GradientDrawable hbg = new GradientDrawable();
        hbg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        hbg.setCornerRadius(dp(2));
        handle.setBackground(hbg);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(50), dp(4));
        hp.gravity = Gravity.CENTER_HORIZONTAL;
        hp.topMargin = dp(8);
        hp.bottomMargin = dp(8);
        panel.addView(handle, hp);

        panel.addView(buildMenuRow(overlay, HarpyIcons.Icon.LIST_BULLET,
                HarpyI18n.t("about.licenses", "licenses"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (overlay.getParent() instanceof ViewGroup) {
                            ((ViewGroup) overlay.getParent()).removeView(overlay);
                        }
                        showingLicenses = true;
                        rebuild();
                    }
                }));
        panel.addView(buildMenuRow(overlay, HarpyIcons.Icon.OPEN_EXTERNAL,
                HarpyI18n.t("settings.open_original", "open original X"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (overlay.getParent() instanceof ViewGroup) {
                            ((ViewGroup) overlay.getParent()).removeView(overlay);
                        }
                        host.onOpenOriginal();
                    }
                }));
        overlay.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        decor.addView(overlay);
    }

    private View buildMenuRow(final FrameLayout overlay, HarpyIcons.Icon iconKind,
                              String label, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setMinimumHeight(dp(52));
        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        row.addView(icon);
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.openSans(activity, false));
        labelView.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(12);
        row.addView(labelView, lp);
        row.setOnClickListener(click);
        return row;
    }

    private View buildInfoRow(HarpyIcons.Icon iconKind, String titleText,
                              String subtitleText, int titleColor, int subtitleColor,
                              View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        row.setBackground(bg);
        row.setOnClickListener(onClick);

        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20),
                titleColor == theme.error ? theme.error : theme.text);
        icon.setPadding(dp(6), dp(6), dp(6), dp(6));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(32), dp(32)));
        row.addView(icon);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(titleColor);
        texts.addView(title);

        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(subtitleText);
            sub.setTextSize(13);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(subtitleColor);
            LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
            subParams.topMargin = dp(2);
            texts.addView(sub, subParams);
        }

        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, -2, 1f);
        textsParams.leftMargin = dp(12);
        row.addView(texts, textsParams);
        return row;
    }

    private View buildLicenseCard(String titleText, String bodyText) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        TextView title = new TextView(activity);
        title.setText(titleText);
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        card.addView(title);

        TextView body = new TextView(activity);
        body.setText(bodyText);
        body.setTextSize(13);
        body.setTypeface(Fonts.openSans(activity, false));
        body.setTextColor(theme.subtext);
        body.setLineSpacing(0f, 1.2f);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, -2);
        bodyParams.topMargin = dp(6);
        card.addView(body, bodyParams);
        return card;
    }

    private void rebuild() {
        if (content == null) return;
        content.removeAllViews();
        buildContent();
        if (rootView != null) rootView.scrollTo(0, 0);
    }

    @Override
    public boolean onBackPressed() {
        if (showingLicenses) {
            showingLicenses = false;
            rebuild();
            return true;
        }
        return false;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        rebuild();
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
