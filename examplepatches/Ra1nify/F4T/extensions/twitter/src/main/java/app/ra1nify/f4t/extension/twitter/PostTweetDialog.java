package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Harpy PostTweetDialog (vol 16 section 7):
 * Non-dismissible modal dialog showing media upload / posting stage progress,
 * error state with reason, and success state ("tweet sent successfully!").
 * Ready for direct-post host bridge integration when available.
 */
final class PostTweetDialog {

    interface Listener {
        void onPostDialogDismissed(boolean succeeded);
    }

    private static final String OVERLAY_TAG = "f4t_post_tweet_dialog";

    private final Activity activity;
    private final HarpyTheme theme;
    private final Listener listener;
    private final FrameLayout overlay;
    private final LinearLayout bodyBox;
    private final TextView okButton;

    private boolean inProgress = true;
    private boolean succeeded;
    private boolean dismissed;

    private PostTweetDialog(Activity activity, HarpyTheme theme, Listener listener) {
        this.activity = activity;
        this.theme = theme;
        this.listener = listener;

        overlay = new FrameLayout(activity);
        overlay.setTag(OVERLAY_TAG);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        overlay.setClickable(true);

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        // Barrier is non-dismissible while tweeting is in progress.
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!inProgress) dismiss();
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        card.setPadding(dp(20), dp(20), dp(20), dp(16));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(theme.solidCard1);
        cardBg.setCornerRadius(dp(12));
        card.setBackground(cardBg);

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("compose.title", "compose"));
        title.setTextSize(20);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        card.addView(title, new LinearLayout.LayoutParams(-1, -2));

        bodyBox = new LinearLayout(activity);
        bodyBox.setOrientation(LinearLayout.VERTICAL);
        bodyBox.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, -2);
        bodyParams.topMargin = dp(16);
        card.addView(bodyBox, bodyParams);

        okButton = new TextView(activity);
        okButton.setText(HarpyI18n.t("common.ok", "ok"));
        okButton.setTextSize(16);
        okButton.setTypeface(Fonts.comfortaa(activity, false));
        okButton.setTextColor(theme.accent);
        okButton.setGravity(Gravity.CENTER);
        okButton.setPadding(dp(20), dp(10), dp(20), dp(10));
        okButton.setEnabled(false);
        okButton.setAlpha(0.4f);
        okButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!inProgress) dismiss();
            }
        });
        LinearLayout.LayoutParams okParams = new LinearLayout.LayoutParams(-2, -2);
        okParams.gravity = Gravity.CENTER_HORIZONTAL;
        okParams.topMargin = dp(20);
        card.addView(okButton, okParams);

        int width = HarpyLayout.windowWidthPx(activity);
        int cardWidth = Math.min(dp(420), Math.max(dp(260), width - dp(48)));
        overlay.addView(card, new FrameLayout.LayoutParams(
                cardWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
    }

    static PostTweetDialog show(Activity activity, HarpyTheme theme, String initialStage,
                                boolean showMomentHint, Listener listener) {
        if (activity == null || theme == null || activity.isFinishing()
                || activity.isDestroyed() || activity.getWindow() == null) {
            return null;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return null;
        ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(OVERLAY_TAG) != null) return null;
        PostTweetDialog dialog = new PostTweetDialog(activity, theme, listener);
        dialog.setProgress(initialStage != null ? initialStage : HarpyI18n.t("compose.posting_stage", "posting tweet..."),
                showMomentHint);
        decor.addView(dialog.overlay);
        return dialog;
    }

    boolean isLocked() {
        return !dismissed && inProgress;
    }

    void setProgress(String stageText, boolean showMomentHint) {
        if (dismissed || activity.isFinishing() || activity.isDestroyed()) return;
        inProgress = true;
        succeeded = false;
        bodyBox.removeAllViews();

        TextView stage = new TextView(activity);
        stage.setText(stageText);
        stage.setTextSize(15);
        stage.setTypeface(Fonts.openSans(activity, false));
        stage.setTextColor(theme.text);
        stage.setGravity(Gravity.CENTER);
        bodyBox.addView(stage);

        if (showMomentHint) {
            TextView hint = new TextView(activity);
            hint.setText(HarpyI18n.t("compose.may_take_moment",
                    "this may take a moment"));
            hint.setTextSize(13);
            hint.setTypeface(Fonts.openSans(activity, false));
            hint.setTextColor(theme.subtext);
            hint.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-2, -2);
            hp.topMargin = dp(6);
            bodyBox.addView(hint, hp);
        }

        HarpySpinner spinner = new HarpySpinner(activity, theme);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(36), dp(36));
        sp.topMargin = dp(24);
        bodyBox.addView(spinner, sp);

        okButton.setEnabled(false);
        okButton.setAlpha(0.4f);
    }

    void setSuccess() {
        if (dismissed || activity.isFinishing() || activity.isDestroyed()) return;
        inProgress = false;
        succeeded = true;
        bodyBox.removeAllViews();

        TextView msg = new TextView(activity);
        msg.setText(HarpyI18n.t("compose.tweet_sent_success",
                "tweet sent successfully!"));
        msg.setTextSize(16);
        msg.setTypeface(Fonts.openSans(activity, false));
        msg.setTextColor(theme.text);
        msg.setGravity(Gravity.CENTER);
        bodyBox.addView(msg);

        okButton.setEnabled(true);
        okButton.setAlpha(1f);
    }

    void setError(String reason) {
        if (dismissed || activity.isFinishing() || activity.isDestroyed()) return;
        inProgress = false;
        succeeded = false;
        bodyBox.removeAllViews();

        LinearLayout errRow = new LinearLayout(activity);
        errRow.setOrientation(LinearLayout.HORIZONTAL);
        errRow.setGravity(Gravity.CENTER);

        TextView warn = new TextView(activity);
        warn.setText("\u26A0");
        warn.setTextSize(20);
        warn.setTextColor(theme.error);
        errRow.addView(warn);

        TextView errTitle = new TextView(activity);
        errTitle.setText(HarpyI18n.t("compose.error_tweeting",
                "error while tweeting"));
        errTitle.setTextSize(16);
        errTitle.setTypeface(Fonts.comfortaa(activity, false));
        errTitle.setTextColor(theme.text);
        LinearLayout.LayoutParams etp = new LinearLayout.LayoutParams(-2, -2);
        etp.leftMargin = dp(10);
        errRow.addView(errTitle, etp);
        bodyBox.addView(errRow);

        if (reason != null && !reason.trim().isEmpty()) {
            TextView detail = new TextView(activity);
            detail.setText(reason.trim());
            detail.setTextSize(13);
            detail.setTypeface(Fonts.openSans(activity, false));
            detail.setTextColor(theme.subtext);
            detail.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams dpParams = new LinearLayout.LayoutParams(-1, -2);
            dpParams.topMargin = dp(12);
            bodyBox.addView(detail, dpParams);
        }

        okButton.setEnabled(true);
        okButton.setAlpha(1f);
    }

    void dismiss() {
        if (dismissed) return;
        dismissed = true;
        if (overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
        if (listener != null) {
            listener.onPostDialogDismissed(succeeded);
        }
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
