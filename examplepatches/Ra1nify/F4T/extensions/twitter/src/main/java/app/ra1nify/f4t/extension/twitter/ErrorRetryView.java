package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Reusable Harpy error state view with a centered message and an accent retry pill.
 * Used across GraphQL-backed pages so network/API failures stay distinct from empty results.
 */
final class ErrorRetryView extends LinearLayout {

    private HarpyTheme theme;
    private final TextView messageView;
    private final TextView retryButton;
    private final GradientDrawable retryBg;
    private Runnable retryAction;

    ErrorRetryView(Context context, HarpyTheme theme, String message, Runnable onRetry) {
        super(context);
        this.theme = theme;
        this.retryAction = onRetry;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        int pad = dp(24);
        setPadding(pad, pad, pad, pad);

        messageView = new TextView(context);
        messageView.setText(message != null && !message.isEmpty()
                ? message
                : HarpyI18n.t("common.load_failed", "something went wrong"));
        messageView.setTextSize(16 + theme.fontDelta);
        messageView.setTypeface(Fonts.comfortaaLight(context));
        messageView.setTextColor(theme.subtext);
        messageView.setGravity(Gravity.CENTER);
        addView(messageView, new LayoutParams(-2, -2));

        retryButton = new TextView(context);
        retryButton.setText(HarpyI18n.t("common.retry", "retry"));
        retryButton.setTextSize(14);
        retryButton.setTypeface(Fonts.comfortaa(context, false));
        retryButton.setTextColor(theme.onPrimary);
        retryButton.setGravity(Gravity.CENTER);
        retryButton.setPadding(dp(24), dp(10), dp(24), dp(10));
        retryBg = new GradientDrawable();
        retryBg.setColor(theme.accent);
        retryBg.setCornerRadius(dp(18));
        retryButton.setBackground(retryBg);
        retryButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                if (retryAction != null) retryAction.run();
            }
        });
        LayoutParams btnParams = new LayoutParams(-2, -2);
        btnParams.topMargin = dp(16);
        addView(retryButton, btnParams);
    }

    void setRetryAction(Runnable onRetry) {
        this.retryAction = onRetry;
    }

    void setMessage(String message) {
        messageView.setText(message != null && !message.isEmpty()
                ? message
                : HarpyI18n.t("common.load_failed", "something went wrong"));
    }

    void applyTheme(HarpyTheme newTheme) {
        if (newTheme == null) return;
        this.theme = newTheme;
        messageView.setTextColor(theme.subtext);
        messageView.setTextSize(16 + theme.fontDelta);
        retryButton.setTextColor(theme.onPrimary);
        retryBg.setColor(theme.accent);
    }

    private int dp(float value) {
        return HarpySpacing.dp(getContext(), value);
    }
}
