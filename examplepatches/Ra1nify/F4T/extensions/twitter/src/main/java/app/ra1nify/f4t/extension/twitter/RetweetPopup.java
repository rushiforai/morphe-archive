package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

/**
 * Popup menu under the retweet button (spec vol 25 section 1).
 *
 * Includes real server-side retweet/unretweet via PostActionsRepository alongside quote
 * tweet and retweeters list.
 */
final class RetweetPopup {

    interface Listener {
        void onRetweetToggled(TweetModel model);

        void onQuote(TweetModel model);

        void onViewRetweeters(TweetModel model);
    }

    private static final int ACTION_RETWEET = 0;
    private static final int ACTION_QUOTE = 1;
    private static final int ACTION_RETWEETERS = 2;

    private static java.lang.ref.WeakReference<PopupWindow> activePopup;

    private RetweetPopup() {
    }

    /** Dismisses any currently showing RetweetPopup; returns true if one was open. */
    static boolean dismissActive() {
        java.lang.ref.WeakReference<PopupWindow> ref = activePopup;
        activePopup = null;
        if (ref == null) return false;
        PopupWindow popup = ref.get();
        if (popup != null && popup.isShowing()) {
            try {
                popup.dismiss();
            } catch (Throwable ignored) {
            }
            return true;
        }
        return false;
    }

    static void show(View anchor, HarpyTheme theme, TweetModel model, Listener listener) {
        if (anchor == null || theme == null || model == null) return;
        if (!anchor.isAttachedToWindow()) return;
        Context context = anchor.getContext();
        if (context == null) return;
        if (context instanceof android.app.Activity) {
            android.app.Activity act = (android.app.Activity) context;
            if (act.isFinishing() || act.isDestroyed()) return;
        }

        int screenWidth = HarpyLayout.windowWidthPx(context);
        int popupWidth = dp(context, 200);
        int maxWidth = screenWidth - dp(context, 16);
        if (popupWidth > maxWidth) popupWidth = maxWidth;
        if (popupWidth < 0) popupWidth = 0;

        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, 0, 0, 0);
        GradientDrawable background = new GradientDrawable();
        background.setColor(theme.alternateCard);
        background.setCornerRadius(dp(context, 12));
        panel.setBackground(background);
        panel.setElevation(0f);
        makeRounded(panel, context, 12f);

        final PopupWindow[] popupRef = new PopupWindow[1];

        panel.addView(buildRow(context, theme, HarpyIcons.Icon.REPEAT,
                model.retweeted
                        ? HarpyI18n.t("action.unretweet", "unretweet")
                        : HarpyI18n.t("action.retweet", "retweet"),
                popupRef, model, listener, ACTION_RETWEET));
        panel.addView(buildRow(context, theme, HarpyIcons.Icon.FEATHER,
                HarpyI18n.t("action.quote", "quote tweet"),
                popupRef, model, listener, ACTION_QUOTE));
        if (model.retweetCount > 0) {
            panel.addView(buildRow(context, theme, HarpyIcons.Icon.PERSON_2,
                    HarpyI18n.t("action.view_retweeters", "view retweeters"),
                    popupRef, model, listener, ACTION_RETWEETERS));
        }

        // Measure first, then create the window at an explicit size; anchors near
        // the screen bottom open upward instead of being height-clamped.
        int screenHeight = HarpyLayout.windowHeightPx(context);
        panel.measure(View.MeasureSpec.makeMeasureSpec(popupWidth, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(screenHeight, View.MeasureSpec.AT_MOST));
        int popupHeight = Math.min(panel.getMeasuredHeight(), screenHeight);
        final PopupWindow popup = new PopupWindow(panel, popupWidth, popupHeight, true);
        popupRef[0] = popup;
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        popup.setFocusable(true);
        popup.setElevation(0f);

        int[] location = new int[2];
        anchor.getLocationOnScreen(location);
        int anchorLeft = location[0];
        int desiredX = anchorLeft;
        if (desiredX + popupWidth > screenWidth - dp(context, 8)) {
            desiredX = screenWidth - dp(context, 8) - popupWidth;
        }
        if (desiredX < dp(context, 8)) desiredX = dp(context, 8);
        int xOff = desiredX - anchorLeft;

        dismissActive();
        activePopup = new java.lang.ref.WeakReference<>(popup);
        popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
            @Override
            public void onDismiss() {
                java.lang.ref.WeakReference<PopupWindow> ref = activePopup;
                if (ref != null && ref.get() == popup) {
                    activePopup = null;
                }
            }
        });
        if (location[1] + anchor.getHeight() + popupHeight > screenHeight) {
            popup.showAtLocation(anchor, Gravity.NO_GRAVITY, desiredX,
                    Math.max(0, location[1] - popupHeight));
        } else {
            popup.showAsDropDown(anchor, xOff, 0, Gravity.START);
        }
    }

    private static View buildRow(final Context context, HarpyTheme theme, HarpyIcons.Icon icon,
                                 String label, final PopupWindow[] popupRef,
                                 final TweetModel model, final Listener listener,
                                 final int action) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(HarpyButtons.transparentRipple(context, theme, 0));
        row.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 48)));

        FrameLayout slot = new FrameLayout(context);
        int iconSize = dp(context, 20);
        int iconColor = (action == ACTION_RETWEET && model.retweeted)
                ? theme.retweet : theme.text;
        ImageView iconView = HarpyIcons.create(context, icon, iconSize, iconColor);
        FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(iconSize, iconSize);
        iconParams.gravity = Gravity.CENTER;
        slot.addView(iconView, iconParams);
        row.addView(slot, new LinearLayout.LayoutParams(
                dp(context, 40), ViewGroup.LayoutParams.MATCH_PARENT));

        TextView text = new TextView(context);
        text.setText(label);
        text.setTextSize(16);
        text.setTypeface(Fonts.comfortaaLight(context));
        text.setTextColor(theme.text);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(text, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        HarpyA11y.decorative(iconView);
        HarpyA11y.button(row, label);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (popupRef[0] != null) popupRef[0].dismiss();
                if (action == ACTION_RETWEET) {
                    boolean nextRetweeted = !model.retweeted;
                    model.retweeted = nextRetweeted;
                    if (model.retweetCount >= 0) {
                        model.retweetCount += model.retweeted ? 1 : -1;
                        if (model.retweetCount < 0) model.retweetCount = 0;
                    }
                    boolean dispatched = PostActions.setRetweeted(model, nextRetweeted,
                            new Runnable() {
                                @Override
                                public void run() {
                                    if (listener != null) listener.onRetweetToggled(model);
                                }
                            });
                    if (listener != null) listener.onRetweetToggled(model);
                    HarpyToast.show(context,
                            dispatched
                                    ? (model.retweeted
                                            ? HarpyI18n.t("action.retweeted", "retweeted")
                                            : HarpyI18n.t("action.retweet_removed", "retweet removed"))
                                    : HarpyI18n.t("action.retweet_queued", "retweet queued locally"));
                    return;
                }
                if (listener == null) return;
                if (action == ACTION_QUOTE) {
                    listener.onQuote(model);
                } else {
                    listener.onViewRetweeters(model);
                }
            }
        });
        return row;
    }

    private static void makeRounded(final View view, final Context context, float radiusDp) {
        final int radius = dp(context, radiusDp);
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View target, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, target.getWidth(), target.getHeight(), radius);
            }
        });
        view.setClipToOutline(true);
    }

    private static int dp(Context context, float value) {
        return HarpySpacing.dp(context, value);
    }
}
