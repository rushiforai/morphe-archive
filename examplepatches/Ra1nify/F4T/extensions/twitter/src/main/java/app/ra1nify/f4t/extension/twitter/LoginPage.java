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

/** Sign-in handoff screen that launches host X login. */
final class LoginPage {

    interface Host {
        default void onCancel() {
        }

        default void onOpenStockLogin() {
        }
    }

    private final Activity activity;
    private final Host host;
    private final HarpyTheme theme;
    private final FrameLayout rootView;
    private boolean destroyed;

    LoginPage(Activity activity, Host host, HarpyTheme theme,
              int statusBarHeightPx, int navBarHeightPx,
              boolean addMode, boolean canCancel) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;

        rootView = new FrameLayout(activity);
        rootView.setBackground(buildBackground());

        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        rootView.addView(scrollView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setPadding(dp(24), statusBarHeightPx + dp(24), dp(24), navBarHeightPx + dp(24));
        scrollView.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (canCancel) {
            TextView cancel = new TextView(activity);
            cancel.setText(HarpyI18n.t("common.cancel", "cancel"));
            cancel.setTextSize(15);
            cancel.setTypeface(Fonts.openSans(activity, false));
            cancel.setTextColor(theme.accent);
            cancel.setPadding(dp(8), dp(4), dp(8), dp(4));
            cancel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!destroyed && LoginPage.this.host != null) {
                        LoginPage.this.host.onCancel();
                    }
                }
            });
            LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            cancelParams.gravity = Gravity.END;
            cancelParams.bottomMargin = dp(6);
            content.addView(cancel, cancelParams);
        }

        View topSpacer = new View(activity);
        content.addView(topSpacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        content.addView(buildLogoView(72), centeredParams(0));

        TextView title = new TextView(activity);
        title.setText("Harpy");
        title.setTextSize(30);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        content.addView(title, topParams(dp(18)));

        TextView subtitle = new TextView(activity);
        subtitle.setText(addMode
                ? HarpyI18n.t("login.subtitle_add", "sign in to another X account")
                : HarpyI18n.t("login.subtitle", "sign in with your X account"));
        subtitle.setTextSize(15);
        subtitle.setTypeface(Fonts.openSans(activity, false));
        subtitle.setTextColor(theme.subtext);
        subtitle.setGravity(Gravity.CENTER);
        content.addView(subtitle, topParams(dp(6)));

        String buttonLabel = addMode
                ? HarpyI18n.t("login.add_account_with_x", "add account in X")
                : HarpyI18n.t("login.sign_in_with_x", "sign in with X");
        TextView signInBtn = buildPrimaryButton(buttonLabel, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!destroyed && LoginPage.this.host != null) {
                    LoginPage.this.host.onOpenStockLogin();
                }
            }
        });
        content.addView(signInBtn, topParams(dp(32)));

        TextView hint = new TextView(activity);
        hint.setText(HarpyI18n.t("login.native_handoff_hint",
                "uses X's native sign-in (recent logins, 2FA & passkeys) and returns to Harpy automatically"));
        hint.setTextSize(13);
        hint.setTypeface(Fonts.openSans(activity, false));
        hint.setTextColor(theme.subtext);
        hint.setGravity(Gravity.CENTER);
        hint.setLineSpacing(dp(2), 1f);
        content.addView(hint, topParams(dp(14)));

        View bottomSpacer = new View(activity);
        content.addView(bottomSpacer, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView footer = new TextView(activity);
        footer.setText(HarpyI18n.t("login.footer",
                "your session stays in X on this device"));
        footer.setTextSize(12);
        footer.setTypeface(Fonts.openSans(activity, false));
        footer.setTextColor(theme.subtext);
        footer.setGravity(Gravity.CENTER);
        footer.setAlpha(0.8f);
        content.addView(footer, topParams(dp(24)));
    }

    View getView() {
        return rootView;
    }

    void destroy() {
        destroyed = true;
    }

    private GradientDrawable buildBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        int[] colors = theme.backgroundColors != null && theme.backgroundColors.length > 0
                ? theme.backgroundColors : new int[]{0xFF00030F};
        if (colors.length > 1) {
            bg.setColors(colors.clone());
        } else {
            bg.setColor(colors[0]);
        }
        return bg;
    }

    private View buildLogoView(int sizeDp) {
        Bitmap logo = HarpyLogo.bitmap(activity);
        if (logo != null) {
            ImageView image = new ImageView(activity);
            image.setImageBitmap(logo);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
            return image;
        }
        TextView fallback = new TextView(activity);
        fallback.setText("H");
        fallback.setTextSize(sizeDp * 0.42f);
        fallback.setTypeface(Fonts.comfortaaLight(activity));
        fallback.setTextColor(theme.onPrimary);
        fallback.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(theme.accent);
        fallback.setBackground(bg);
        fallback.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return fallback;
    }

    private TextView buildPrimaryButton(String label, View.OnClickListener onClick) {
        TextView button = new TextView(activity);
        button.setText(label);
        button.setTextSize(16);
        button.setTypeface(Fonts.comfortaa(activity, false));
        button.setTextColor(theme.onPrimary);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(20), dp(13), dp(20), dp(13));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.accent);
        bg.setCornerRadius(dp(24));
        button.setBackground(bg);
        button.setOnClickListener(onClick);
        return button;
    }

    private LinearLayout.LayoutParams centeredParams(int topMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        lp.topMargin = topMargin;
        return lp;
    }

    private LinearLayout.LayoutParams topParams(int topMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMargin;
        return lp;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
