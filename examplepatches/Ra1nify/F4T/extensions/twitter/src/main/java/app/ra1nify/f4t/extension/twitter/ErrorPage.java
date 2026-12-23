package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Harpy ErrorPage equivalent (lib/components/error/error_page.dart).
 * Shown when a route cannot be parsed or a transient page throws during creation/display,
 * offering a clean path back to the home timeline (and optional Open in X fallback).
 */
final class ErrorPage implements HarpyPage {

    interface Host {
        void onErrorGoHome();

        void onErrorBack();
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String detail;
    private final String fallbackUrl;

    private View rootView;
    private ImageView backView;
    private TextView titleView;
    private TextView messageView;
    private TextView detailView;
    private TextView homeButton;
    private GradientDrawable homeBg;
    private TextView openXButton;

    ErrorPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
              String detail, String fallbackUrl) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.detail = detail != null ? detail.trim() : "";
        this.fallbackUrl = fallbackUrl != null ? fallbackUrl.trim() : "";
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        root.addView(topSpacer);

        FrameLayout header = new FrameLayout(activity);
        header.setPadding(dp(16), 0, dp(16), dp(8));

        backView = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        backView.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(backView, HarpyI18n.t("common.back", "back"));
        backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onErrorBack();
            }
        });
        header.addView(backView, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.START));

        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("error.title", "error"));
        titleView.setTextSize(20 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        tp.leftMargin = dp(48);
        tp.rightMargin = dp(48);
        header.addView(titleView, tp);
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setGravity(Gravity.CENTER);
        body.setPadding(dp(24), dp(24), dp(24), dp(48));

        messageView = new TextView(activity);
        messageView.setText(HarpyI18n.t("error.oops", "oops! something went wrong"));
        messageView.setTextSize(18 + theme.fontDelta);
        messageView.setTypeface(Fonts.comfortaaLight(activity));
        messageView.setTextColor(theme.text);
        messageView.setGravity(Gravity.CENTER);
        body.addView(messageView, new LinearLayout.LayoutParams(-2, -2));

        if (!detail.isEmpty()) {
            detailView = new TextView(activity);
            detailView.setText(detail);
            detailView.setTextSize(13 + theme.fontDelta);
            detailView.setTypeface(Fonts.openSans(activity, false));
            detailView.setTextColor(theme.subtext);
            detailView.setGravity(Gravity.CENTER);
            detailView.setMaxLines(3);
            detailView.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams dpParams = new LinearLayout.LayoutParams(-1, -2);
            dpParams.topMargin = dp(8);
            body.addView(detailView, dpParams);
        }

        homeButton = new TextView(activity);
        homeButton.setText(HarpyI18n.t("error.home", "home"));
        homeButton.setTextSize(15 + theme.fontDelta);
        homeButton.setTypeface(Fonts.comfortaa(activity, false));
        homeButton.setTextColor(theme.onPrimary);
        homeButton.setGravity(Gravity.CENTER);
        homeButton.setPadding(dp(24), dp(10), dp(24), dp(10));
        homeBg = new GradientDrawable();
        homeBg.setColor(theme.accent);
        homeBg.setCornerRadius(dp(18));
        homeButton.setBackground(homeBg);
        HarpyA11y.button(homeButton, HarpyI18n.t("error.home", "home"));
        homeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onErrorGoHome();
            }
        });
        LinearLayout.LayoutParams homeParams = new LinearLayout.LayoutParams(-2, -2);
        homeParams.topMargin = dp(20);
        body.addView(homeButton, homeParams);

        if (!fallbackUrl.isEmpty()) {
            openXButton = new TextView(activity);
            openXButton.setText(HarpyI18n.t("common.open_in_x", "open in X"));
            openXButton.setTextSize(14 + theme.fontDelta);
            openXButton.setTypeface(Fonts.comfortaaLight(activity));
            openXButton.setTextColor(theme.primary);
            openXButton.setGravity(Gravity.CENTER);
            openXButton.setPadding(dp(16), dp(10), dp(16), dp(10));
            HarpyA11y.button(openXButton, HarpyI18n.t("common.open_in_x", "open in X"));
            openXButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    NavIntents.openUrl(activity, fallbackUrl);
                }
            });
            LinearLayout.LayoutParams xParams = new LinearLayout.LayoutParams(-2, -2);
            xParams.topMargin = dp(10);
            body.addView(openXButton, xParams);
        }

        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));
        rootView = root;
        return rootView;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (backView != null) HarpyIcons.setColor(backView, theme.text);
        if (titleView != null) {
            titleView.setTextColor(theme.text);
            titleView.setTextSize(20 + theme.fontDelta);
        }
        if (messageView != null) {
            messageView.setTextColor(theme.text);
            messageView.setTextSize(18 + theme.fontDelta);
        }
        if (detailView != null) {
            detailView.setTextColor(theme.subtext);
            detailView.setTextSize(13 + theme.fontDelta);
        }
        if (homeButton != null) {
            homeButton.setTextColor(theme.onPrimary);
            homeButton.setTextSize(15 + theme.fontDelta);
        }
        if (homeBg != null) {
            homeBg.setColor(theme.accent);
        }
        if (openXButton != null) {
            openXButton.setTextColor(theme.primary);
            openXButton.setTextSize(14 + theme.fontDelta);
        }
    }

    @Override
    public boolean onBackPressed() {
        host.onErrorBack();
        return true;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
