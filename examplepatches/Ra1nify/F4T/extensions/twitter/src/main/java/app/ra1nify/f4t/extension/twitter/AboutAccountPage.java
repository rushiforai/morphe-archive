package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * "About this account" page backed by the dedicated AboutProfile endpoint.
 * Shows account location/country accuracy, username change history, verification
 * details and help links for a single profile.
 */
final class AboutAccountPage implements HarpyPage {

    interface Host {
        void onAboutAccountBack();
    }

    private static final String DEFAULT_LEARN_MORE_URL =
            "https://help.x.com/en/managing-your-account/about-x-accounts";
    private static final String DEFAULT_REPORT_PROBLEM_URL =
            "https://help.x.com/en/forms";

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String screenName;

    private LinearLayout rootView;
    private ScrollView contentScroll;
    private LinearLayout content;
    private LinearLayout loadingBox;
    private ErrorRetryView errorView;
    private BackendTypes.AboutProfile profile;
    private boolean loading;
    private boolean loadError;
    private int generation;
    private volatile boolean destroyed;

    AboutAccountPage(Activity activity, Host host, HarpyTheme theme,
                     int topInsetPx, String screenName) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        String clean = screenName != null ? screenName.trim() : "";
        if (clean.startsWith("@")) clean = clean.substring(1);
        this.screenName = clean;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        buildUi();
        load(false);
        return rootView;
    }

    private void buildUi() {
        if (rootView == null) return;
        rootView.removeAllViews();

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));

        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(52)));

        FrameLayout body = new FrameLayout(activity);

        contentScroll = new ScrollView(activity);
        contentScroll.setVerticalScrollBarEnabled(false);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(8), dp(16), dp(24));
        contentScroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        body.addView(contentScroll, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setPadding(dp(16), dp(8), dp(16), dp(24));
        for (int i = 0; i < 6; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            loadingBox.addView(Shimmer.userPlaceholder(activity, theme), lp);
        }
        loadingBox.setVisibility(View.GONE);
        body.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                load(false);
            }
        });
        errorView.setVisibility(View.GONE);
        body.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

        rootView.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), 0, dp(16), 0);

        ImageView back = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onAboutAccountBack();
            }
        });
        header.addView(back, new LinearLayout.LayoutParams(dp(40), dp(40)));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("profile.about_account", "About this account"));
        title.setTextSize(19 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(8);
        header.addView(title, tp);
        return header;
    }

    private void load(final boolean retry) {
        if (destroyed) return;
        final int gen = ++generation;
        loading = true;
        loadError = false;
        if (retry) profile = null;
        render();
        if (!HarpyBackend.isReady() || screenName.isEmpty()) {
            loading = false;
            loadError = true;
            render();
            return;
        }
        HarpyBackend.get().users().fetchAboutProfile(screenName,
                new BackendTypes.Callback<BackendTypes.AboutProfile>() {
                    @Override
                    public void onSuccess(final BackendTypes.AboutProfile result) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != generation) return;
                                loading = false;
                                if (result == null) {
                                    profile = null;
                                    loadError = true;
                                } else {
                                    profile = result;
                                    loadError = false;
                                }
                                render();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != generation) return;
                                loading = false;
                                loadError = true;
                                profile = null;
                                render();
                            }
                        });
                    }
                });
    }

    private void render() {
        if (contentScroll == null) return;
        boolean hasProfile = profile != null;
        contentScroll.setVisibility(hasProfile ? View.VISIBLE : View.GONE);
        loadingBox.setVisibility(!hasProfile && loading ? View.VISIBLE : View.GONE);
        errorView.setVisibility(!hasProfile && !loading && loadError
                ? View.VISIBLE : View.GONE);
        if (hasProfile) {
            buildContent(profile);
        }
    }

    private void buildContent(BackendTypes.AboutProfile info) {
        content.removeAllViews();

        String notAvailable = HarpyI18n.t("about_account.not_available", "not available");

        LinearLayout accountCard = buildCard();
        addInfoRow(accountCard,
                HarpyI18n.t("about_account.based_in", "account based in"),
                valueOr(info.accountBasedIn, notAvailable), null, false);
        addInfoRow(accountCard,
                HarpyI18n.t("about_account.location_accurate", "location accurate"),
                yesNo(info.locationAccurate), null, false);
        String createdCountry = valueOr(info.createdCountry, notAvailable);
        if (!str(info.createdCountry).isEmpty()) {
            String marker = info.createdCountryAccurate
                    ? HarpyI18n.t("about_account.accurate", "accurate")
                    : HarpyI18n.t("about_account.inaccurate", "not accurate");
            createdCountry = createdCountry + " \u00B7 " + marker;
        }
        addInfoRow(accountCard,
                HarpyI18n.t("about_account.created_country", "created country"),
                createdCountry, null, false);
        addInfoRow(accountCard,
                HarpyI18n.t("about_account.username_changes", "username changes"),
                String.valueOf(Math.max(0, info.usernameChangesCount)), null, false);
        String lastChanged = formatDate(info.usernameLastChangedMsec);
        addInfoRow(accountCard,
                HarpyI18n.t("about_account.username_last_changed", "last username change"),
                lastChanged.isEmpty()
                        ? HarpyI18n.t("about_account.never", "never")
                        : lastChanged, null, false);
        addInfoRow(accountCard,
                HarpyI18n.t("about_account.source", "source"),
                valueOr(info.source, notAvailable), null, false);
        String verifiedSince = formatDate(info.verifiedSinceMsec);
        addInfoRow(accountCard,
                HarpyI18n.t("about_account.verified_since", "verified since"),
                verifiedSince.isEmpty() ? notAvailable : verifiedSince, null, false);
        content.addView(accountCard, topMarginParams(8));

        LinearLayout statusCard = buildCard();
        addInfoRow(statusCard,
                HarpyI18n.t("about_account.protected", "protected account"),
                yesNo(info.protectedAccount), null, false);
        addInfoRow(statusCard,
                HarpyI18n.t("about_account.suspended", "suspended"),
                yesNo(info.suspended), null, false);
        addInfoRow(statusCard,
                HarpyI18n.t("about_account.blue_verified", "blue verified"),
                yesNo(info.blueVerified), null, false);
        if (!str(info.verificationInfo).isEmpty()) {
            addInfoRow(statusCard,
                    HarpyI18n.t("about_account.verification_info", "verification info"),
                    info.verificationInfo, null, false);
        }
        content.addView(statusCard, topMarginParams(12));

        if (!str(info.affiliateUsername).isEmpty() || !str(info.affiliateUrl).isEmpty()) {
            LinearLayout affiliateCard = buildCard();
            if (!str(info.affiliateUsername).isEmpty()) {
                String handle = info.affiliateUsername.trim();
                if (!handle.startsWith("@")) handle = "@" + handle;
                addInfoRow(affiliateCard,
                        HarpyI18n.t("about_account.affiliate_account", "affiliate account"),
                        handle, null, false);
            }
            if (!str(info.affiliateUrl).isEmpty()) {
                final String affiliateLink = info.affiliateUrl.trim();
                addInfoRow(affiliateCard,
                        HarpyI18n.t("about_account.affiliate_link", "affiliate link"),
                        affiliateLink, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                openUrl(affiliateLink);
                            }
                        }, true);
            } else if (!str(info.affiliateUsername).isEmpty()) {
                String affiliateHandle = info.affiliateUsername.trim();
                if (affiliateHandle.startsWith("@")) {
                    affiliateHandle = affiliateHandle.substring(1);
                }
                final String affiliateProfileUrl =
                        "https://x.com/" + affiliateHandle;
                addInfoRow(affiliateCard,
                        HarpyI18n.t("about_account.affiliate_link", "affiliate link"),
                        affiliateProfileUrl, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                openUrl(affiliateProfileUrl);
                            }
                        }, true);
            }
            content.addView(affiliateCard, topMarginParams(12));
        }

        LinearLayout linksCard = buildCard();
        final String learnMore = !str(info.learnMoreUrl).isEmpty()
                ? info.learnMoreUrl.trim() : DEFAULT_LEARN_MORE_URL;
        final String reportProblem = !str(info.reportProblemUrl).isEmpty()
                ? info.reportProblemUrl.trim() : DEFAULT_REPORT_PROBLEM_URL;
        addInfoRow(linksCard,
                HarpyI18n.t("about_account.learn_more", "learn more"),
                learnMore, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openUrl(learnMore);
                    }
                }, true);
        addInfoRow(linksCard,
                HarpyI18n.t("about_account.report_problem", "report problem"),
                reportProblem, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openUrl(reportProblem);
                    }
                }, true);
        content.addView(linksCard, topMarginParams(12));
    }

    private LinearLayout buildCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(6), dp(16), dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        return card;
    }

    private void addInfoRow(LinearLayout card, String label, String value,
                            View.OnClickListener onClick, boolean clickable) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(10), 0, dp(10));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(13 + theme.fontDelta);
        labelView.setTypeface(Fonts.openSans(activity, false));
        labelView.setTextColor(theme.subtext);
        texts.addView(labelView, new LinearLayout.LayoutParams(-1, -2));

        TextView valueView = new TextView(activity);
        valueView.setText(value);
        valueView.setTextSize(15 + theme.fontDelta);
        valueView.setTypeface(Fonts.openSans(activity, false));
        valueView.setTextColor(clickable ? theme.secondary : theme.text);
        valueView.setLineSpacing(0f, 1.15f);
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1, -2);
        vp.topMargin = dp(2);
        texts.addView(valueView, vp);

        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        if (onClick != null) {
            ImageView external = HarpyIcons.create(activity,
                    HarpyIcons.Icon.OPEN_EXTERNAL, dp(18),
                    clickable ? theme.secondary : theme.text);
            LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(dp(18), dp(18));
            ep.leftMargin = dp(12);
            row.addView(external, ep);
            row.setOnClickListener(onClick);
            row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));
        }
        card.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private String yesNo(boolean flag) {
        return flag
                ? HarpyI18n.t("common.yes", "yes")
                : HarpyI18n.t("common.no", "no");
    }

    private String valueOr(String value, String fallback) {
        String clean = value != null ? value.trim() : "";
        return clean.isEmpty() ? fallback : clean;
    }

    private String formatDate(long raw) {
        if (raw <= 0L) return "";
        long millis = raw < 100000000000L ? raw * 1000L : raw;
        try {
            return new SimpleDateFormat("MMM d, yyyy", Locale.US)
                    .format(new Date(millis));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private void openUrl(String url) {
        if (url == null || url.trim().isEmpty()) return;
        NavIntents.openLink(activity, url.trim());
    }

    private String str(String value) {
        return value != null ? value.trim() : "";
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    @Override
    public boolean onBackPressed() {
        host.onAboutAccountBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (rootView == null) return;
        buildUi();
        render();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        generation++;
        if (rootView != null) rootView.removeAllViews();
        content = null;
        contentScroll = null;
        loadingBox = null;
        errorView = null;
        rootView = null;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
