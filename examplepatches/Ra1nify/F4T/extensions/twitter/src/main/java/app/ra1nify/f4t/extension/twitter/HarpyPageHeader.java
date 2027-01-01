package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Standard header bar for secondary pages. */
final class HarpyPageHeader {

    static final class Parts {
        private final Activity activity;
        final FrameLayout root;
        final ImageView backView;
        final TextView titleView;
        final LinearLayout endActions;

        Parts(Activity activity, FrameLayout root, ImageView backView,
              TextView titleView, LinearLayout endActions) {
            this.activity = activity;
            this.root = root;
            this.backView = backView;
            this.titleView = titleView;
            this.endActions = endActions;
        }

        /** Sets symmetric title padding. */
        void setEndActionWidthDp(int widthDp) {
            if (titleView == null) return;
            int pad = HarpySpacing.dp(activity, Math.max(48, widthDp));
            titleView.setPadding(pad, 0, pad, 0);
        }

        void applyTheme(HarpyTheme theme) {
            if (theme == null) return;
            if (titleView != null) {
                titleView.setTextColor(theme.text);
            }
            if (backView != null) {
                HarpyIcons.setColor(backView, theme.text);
                backView.setBackground(HarpyButtons.transparentRipple(activity, theme, 22));
            }
        }

        /** Applies a single custom foreground color to both back button and title. */
        void applyColors(int fgColor) {
            if (titleView != null) {
                titleView.setTextColor(fgColor);
            }
            if (backView != null) {
                HarpyIcons.setColor(backView, fgColor);
            }
        }
    }

    private HarpyPageHeader() {
    }

    static Parts build(Activity activity, HarpyTheme theme, String titleText,
                       boolean showBack, View.OnClickListener onBack) {
        return build(activity, theme, titleText, HarpyIcons.Icon.BACK_CHEVRON, showBack, onBack);
    }

    static Parts build(Activity activity, HarpyTheme theme, String titleText,
                       HarpyIcons.Icon backIcon, boolean showBack, View.OnClickListener onBack) {
        HarpyTheme resolved = theme != null ? theme : HarpyTheme.predefined(0);
        HarpyIcons.Icon icon = backIcon != null ? backIcon : HarpyIcons.Icon.BACK_CHEVRON;

        FrameLayout root = new FrameLayout(activity);
        root.setMinimumHeight(HarpySpacing.dp(activity, 56));

        ImageView back = null;
        if (showBack) {
            back = HarpyIcons.create(activity, icon, HarpySpacing.dp(activity, 20), resolved.text);
            back.setScaleType(ImageView.ScaleType.CENTER);
            back.setBackground(HarpyButtons.transparentRipple(activity, resolved, 22));
            HarpyA11y.button(back, icon == HarpyIcons.Icon.CLOSE
                    ? HarpyI18n.t("common.close", "close")
                    : HarpyI18n.t("common.back", "back"));
            if (onBack != null) {
                back.setOnClickListener(onBack);
            }
            int size = HarpySpacing.dp(activity, 44);
            root.addView(back, new FrameLayout.LayoutParams(
                    size, size, Gravity.START | Gravity.CENTER_VERTICAL));
        }

        TextView title = new TextView(activity);
        title.setText(titleText != null ? titleText : "");
        title.setTextSize(20f);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(resolved.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        int sidePad = HarpySpacing.dp(activity, 48);
        title.setPadding(sidePad, 0, sidePad, 0);
        root.addView(title, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));

        LinearLayout endActions = new LinearLayout(activity);
        endActions.setOrientation(LinearLayout.HORIZONTAL);
        endActions.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(endActions, new FrameLayout.LayoutParams(
                -2, -2, Gravity.END | Gravity.CENTER_VERTICAL));

        return new Parts(activity, root, back, title, endActions);
    }
}
