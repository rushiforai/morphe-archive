package app.ra1nify.f4t.extension.twitter;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/** Error view with message, diagnostic details, copy button, and retry action. */
final class ErrorRetryView extends LinearLayout {

    private HarpyTheme theme;
    private final TextView messageView;
    private final TextView detailView;
    private final GradientDrawable detailBg;
    private final TextView copyButton;
    private final GradientDrawable copyBg;
    private final TextView retryButton;
    private final GradientDrawable retryBg;
    private Runnable retryAction;
    private String detailText = "";

    ErrorRetryView(Context context, HarpyTheme theme, String message, Runnable onRetry) {
        this(context, theme, message, "", onRetry);
    }

    ErrorRetryView(Context context, HarpyTheme theme, String message, String detail,
                   Runnable onRetry) {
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

        detailView = new TextView(context);
        detailView.setTextSize(11);
        detailView.setTypeface(Typeface.MONOSPACE);
        detailView.setTextColor(theme.subtext);
        detailView.setGravity(Gravity.START);
        detailView.setMaxLines(8);
        detailView.setEllipsize(TextUtils.TruncateAt.END);
        detailView.setTextIsSelectable(true);
        detailView.setPadding(dp(12), dp(8), dp(12), dp(8));
        detailBg = new GradientDrawable();
        detailBg.setColor(theme.card);
        detailBg.setCornerRadius(dp(10));
        detailView.setBackground(detailBg);
        LayoutParams detailParams = new LayoutParams(-1, -2);
        detailParams.topMargin = dp(10);
        addView(detailView, detailParams);

        LinearLayout actions = new LinearLayout(context);
        actions.setOrientation(HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        LayoutParams actionsParams = new LayoutParams(-2, -2);
        actionsParams.topMargin = dp(16);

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
        actions.addView(retryButton, new LayoutParams(-2, -2));

        copyButton = new TextView(context);
        copyButton.setText(HarpyI18n.t("action.copy_error", "copy error"));
        copyButton.setTextSize(13);
        copyButton.setTypeface(Fonts.comfortaa(context, false));
        copyButton.setTextColor(theme.primary);
        copyButton.setGravity(Gravity.CENTER);
        copyButton.setPadding(dp(16), dp(10), dp(16), dp(10));
        copyBg = new GradientDrawable();
        copyBg.setColor(theme.card);
        copyBg.setCornerRadius(dp(18));
        copyButton.setBackground(copyBg);
        copyButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                copyErrorText(getContext(), ErrorRetryView.this.theme, detailText);
            }
        });
        HarpyA11y.button(copyButton, HarpyI18n.t("action.copy_error", "copy error"));
        LayoutParams copyParams = new LayoutParams(-2, -2);
        copyParams.leftMargin = dp(10);
        actions.addView(copyButton, copyParams);

        addView(actions, actionsParams);
        setDetail(detail);
    }

    static String formatError(String pageTag, BackendTypes.Error err) {
        String tag = pageTag != null && !pageTag.trim().isEmpty() ? pageTag.trim() : "Harpy";
        if (err == null) {
            return "[" + tag + "] unknown error";
        }
        StringBuilder header = new StringBuilder();
        header.append('[').append(tag).append(']');
        if (err.kind != null) {
            header.append(' ').append(err.kind.name());
        }
        if (err.httpCode > 0) {
            header.append(" · HTTP ").append(err.httpCode);
        }
        if (err.apiCode > 0) {
            header.append(" · API ").append(err.apiCode);
        }
        String msg = err.message != null ? err.message.trim() : "";
        if (!msg.isEmpty()) {
            header.append('\n').append(msg);
        }
        return header.toString();
    }

    static String formatThrowable(String pageTag, Throwable t) {
        String tag = pageTag != null && !pageTag.trim().isEmpty() ? pageTag.trim() : "Harpy";
        if (t == null) {
            return "[" + tag + "] unknown error";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(tag).append("] ").append(t.getClass().getSimpleName());
        String msg = t.getMessage();
        if (msg != null && !msg.trim().isEmpty()) {
            sb.append(": ").append(msg.trim());
        }
        StackTraceElement[] trace = t.getStackTrace();
        if (trace != null && trace.length > 0) {
            int added = 0;
            for (int i = 0; i < trace.length && added < 3; i++) {
                StackTraceElement el = trace[i];
                if (el != null && el.getClassName() != null
                        && el.getClassName().startsWith("app.ra1nify.")) {
                    sb.append("\nat ").append(el.toString());
                    added++;
                }
            }
            if (added == 0) {
                for (int i = 0; i < trace.length && i < 3; i++) {
                    if (trace[i] != null) {
                        sb.append("\nat ").append(trace[i].toString());
                    }
                }
            }
        }
        return sb.toString();
    }

    static void copyErrorText(Context context, HarpyTheme theme, String text) {
        if (context == null || text == null || text.trim().isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(
                    Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("harpy_error", text));
                HarpyToast.show(context, theme,
                        HarpyI18n.t("error.copied", "error details copied"), false);
            }
        } catch (Throwable ignored) {
        }
    }

    void setRetryAction(Runnable onRetry) {
        this.retryAction = onRetry;
    }

    void setMessage(String message) {
        messageView.setText(message != null && !message.isEmpty()
                ? message
                : HarpyI18n.t("common.load_failed", "something went wrong"));
    }

    void setDetail(String detail) {
        this.detailText = detail != null ? detail.trim() : "";
        boolean hasDetail = !this.detailText.isEmpty();
        detailView.setText(this.detailText);
        detailView.setVisibility(hasDetail ? VISIBLE : GONE);
        copyButton.setVisibility(hasDetail ? VISIBLE : GONE);
    }

    void setError(String headline, String detail) {
        setMessage(headline);
        setDetail(detail);
    }

    void setError(String pageTag, BackendTypes.Error err) {
        setMessage(HarpyI18n.t("common.load_failed", "something went wrong"));
        setDetail(formatError(pageTag, err));
    }

    void applyTheme(HarpyTheme newTheme) {
        if (newTheme == null) return;
        this.theme = newTheme;
        messageView.setTextColor(theme.subtext);
        messageView.setTextSize(16 + theme.fontDelta);
        detailView.setTextColor(theme.subtext);
        detailBg.setColor(theme.card);
        copyButton.setTextColor(theme.primary);
        copyBg.setColor(theme.card);
        retryButton.setTextColor(theme.onPrimary);
        retryBg.setColor(theme.accent);
    }

    private int dp(float value) {
        return HarpySpacing.dp(getContext(), value);
    }
}
