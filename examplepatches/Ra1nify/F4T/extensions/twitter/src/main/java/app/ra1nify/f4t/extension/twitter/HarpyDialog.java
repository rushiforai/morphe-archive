package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Self-drawn Harpy modal dialog replacing stock MD2 AlertDialog.
 * Follows rby RbyDialog tokens: 12dp corners, solidCard1 surface, zero dividers, Comfortaa title.
 */
final class HarpyDialog {

    interface OnItemClickListener {
        void onItemClick(HarpyDialog dialog, int index);
    }

    static final class Builder {
        private final Activity activity;
        private final HarpyTheme theme;
        private CharSequence title;
        private CharSequence message;
        private View customView;
        private String[] items;
        private OnItemClickListener itemListener;
        private CharSequence negativeText;
        private View.OnClickListener negativeListener;
        private CharSequence positiveText;
        private View.OnClickListener positiveListener;
        private boolean positiveDestructive;
        private boolean autoDismissPositive = true;
        private boolean cancelable = true;
        private String tag = "f4t_dialog";

        Builder(Activity activity, HarpyTheme theme) {
            this.activity = activity;
            this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        }

        Builder title(CharSequence title) {
            this.title = title;
            return this;
        }

        Builder message(CharSequence message) {
            this.message = message;
            return this;
        }

        Builder view(View customView) {
            this.customView = customView;
            return this;
        }

        Builder items(String[] items, OnItemClickListener listener) {
            this.items = items;
            this.itemListener = listener;
            return this;
        }

        Builder negativeButton(CharSequence text, View.OnClickListener listener) {
            this.negativeText = text;
            this.negativeListener = listener;
            return this;
        }

        Builder positiveButton(CharSequence text, boolean destructive, View.OnClickListener listener) {
            this.positiveText = text;
            this.positiveDestructive = destructive;
            this.positiveListener = listener;
            return this;
        }

        Builder autoDismissPositive(boolean autoDismiss) {
            this.autoDismissPositive = autoDismiss;
            return this;
        }

        Builder cancelable(boolean cancelable) {
            this.cancelable = cancelable;
            return this;
        }

        Builder tag(String tag) {
            if (tag != null && !tag.isEmpty()) this.tag = tag;
            return this;
        }

        HarpyDialog show() {
            HarpyDialog dialog = new HarpyDialog(this);
            dialog.attach();
            return dialog;
        }
    }

    private final Activity activity;
    private final HarpyTheme theme;
    private final HarpyOverlays.OverlayFrame overlay;
    private final LinearLayout card;
    private TextView positiveButtonView;
    private boolean dismissed;

    private HarpyDialog(final Builder b) {
        this.activity = b.activity;
        this.theme = b.theme;
        this.overlay = new HarpyOverlays.OverlayFrame(activity);
        this.overlay.setTag(b.tag);
        this.overlay.cancelable = b.cancelable;
        this.overlay.dismissAction = new Runnable() {
            @Override
            public void run() {
                dismiss();
            }
        };

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x8A000000);
        if (b.cancelable) {
            scrim.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });
        } else {
            scrim.setClickable(true);
        }
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        int screenW = HarpyLayout.windowWidthPx(activity);
        int maxW = Math.min(screenW - dp(48), dp(520));

        card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClickable(true);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(theme.solidCard1);
        cardBg.setCornerRadius(dp(12));
        cardBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x28));
        card.setBackground(cardBg);

        if (b.title != null && b.title.length() > 0) {
            TextView tv = new TextView(activity);
            tv.setText(b.title);
            tv.setTextSize(19);
            tv.setTypeface(Fonts.comfortaa(activity, false));
            tv.setTextColor(theme.text);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(dp(24), dp(22), dp(24), dp(4));
            card.addView(tv, new LinearLayout.LayoutParams(-1, -2));
        }

        ScrollView scroller = new ScrollView(activity);
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        int topPad = (b.title != null && b.title.length() > 0) ? dp(10) : dp(20);
        body.setPadding(dp(20), topPad, dp(20), dp(16));
        scroller.addView(body, new ScrollView.LayoutParams(-1, -2));

        if (b.message != null && b.message.length() > 0) {
            TextView msg = new TextView(activity);
            msg.setText(b.message);
            msg.setTextSize(14);
            msg.setTypeface(Fonts.openSans(activity, false));
            msg.setTextColor(HarpyTheme.withAlpha(theme.text, 0xD8));
            msg.setLineSpacing(dp(2), 1.08f);
            msg.setTextIsSelectable(true);
            body.addView(msg, new LinearLayout.LayoutParams(-1, -2));
        }

        if (b.customView != null) {
            LinearLayout.LayoutParams cvp = new LinearLayout.LayoutParams(-1, -2);
            if (b.message != null && b.message.length() > 0) cvp.topMargin = dp(12);
            body.addView(b.customView, cvp);
        }

        if (b.items != null && b.items.length > 0) {
            for (int i = 0; i < b.items.length; i++) {
                final int idx = i;
                TextView row = new TextView(activity);
                row.setText(b.items[i]);
                row.setTextSize(15);
                row.setTypeface(Fonts.comfortaa(activity, false));
                row.setTextColor(theme.text);
                row.setSingleLine(true);
                row.setEllipsize(TextUtils.TruncateAt.END);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(14), dp(12), dp(14), dp(12));
                row.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
                row.setClickable(true);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dismiss();
                        if (b.itemListener != null) {
                            b.itemListener.onItemClick(HarpyDialog.this, idx);
                        }
                    }
                });
                body.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
        }

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(-1, 0, 1f);
        card.addView(scroller, scrollLp);

        boolean hasNeg = b.negativeText != null && b.negativeText.length() > 0;
        boolean hasPos = b.positiveText != null && b.positiveText.length() > 0;
        if (hasNeg || hasPos) {
            LinearLayout actions = new LinearLayout(activity);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
            actions.setPadding(dp(16), 0, dp(16), dp(14));

            if (hasNeg) {
                TextView neg = HarpyButtons.text(activity, theme, b.negativeText,
                        theme.subtext, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dismiss();
                                if (b.negativeListener != null) b.negativeListener.onClick(v);
                            }
                        });
                actions.addView(neg);
            }
            if (hasPos) {
                int color = b.positiveDestructive ? theme.error : theme.primary;
                TextView pos = HarpyButtons.text(activity, theme, b.positiveText,
                        color, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (b.autoDismissPositive) dismiss();
                                if (b.positiveListener != null) b.positiveListener.onClick(v);
                            }
                        });
                pos.setTypeface(Fonts.comfortaa(activity, true));
                LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(-2, -2);
                if (hasNeg) plp.leftMargin = dp(8);
                actions.addView(pos, plp);
                positiveButtonView = pos;
            }
            card.addView(actions, new LinearLayout.LayoutParams(-1, -2));
        }

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                maxW, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        int maxH = Math.min(dp(800),
                Math.round(activity.getResources().getDisplayMetrics().heightPixels * 0.82f));
        card.setMinimumWidth(Math.min(maxW, dp(260)));
        cardLp.topMargin = dp(24);
        cardLp.bottomMargin = dp(24);
        scroller.setVerticalScrollBarEnabled(true);
        card.measure(
                View.MeasureSpec.makeMeasureSpec(maxW, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST));
        if (card.getMeasuredHeight() >= maxH) {
            cardLp.height = maxH;
        }
        overlay.addView(card, cardLp);
    }

    private void attach() {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()
                || activity.getWindow() == null) {
            return;
        }
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        HarpyOverlays.dismissByTag(activity, String.valueOf(overlay.getTag()));
        ((ViewGroup) decor).addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        if (!theme.performanceMode) {
            overlay.setAlpha(0f);
            card.setScaleX(0.94f);
            card.setScaleY(0.94f);
            overlay.animate().alpha(1f).setDuration(200L)
                    .setInterpolator(new DecelerateInterpolator()).start();
            card.animate().scaleX(1f).scaleY(1f).setDuration(220L)
                    .setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    TextView getPositiveButton() {
        return positiveButtonView;
    }

    boolean isShowing() {
        return !dismissed && overlay.getParent() != null;
    }

    void dismiss() {
        if (dismissed) return;
        dismissed = true;
        ViewGroup parent = overlay.getParent() instanceof ViewGroup
                ? (ViewGroup) overlay.getParent() : null;
        if (parent == null) return;
        if (theme.performanceMode) {
            parent.removeView(overlay);
            return;
        }
        final ViewGroup target = parent;
        overlay.animate().alpha(0f).setDuration(150L)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        target.removeView(overlay);
                    }
                }).start();
    }

    private int dp(float v) {
        return HarpySpacing.dp(activity, v);
    }
}
