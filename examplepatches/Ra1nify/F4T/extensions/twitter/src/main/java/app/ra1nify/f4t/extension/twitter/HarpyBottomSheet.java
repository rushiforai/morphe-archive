package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Shared Harpy bottom sheet container aligned with rby RbyBottomSheet:
 * 12dp top corners, centered 50x4dp drag handle, centered primary header,
 * RbyListTile rows (no dividers), and drag-down dismiss gesture.
 */
final class HarpyBottomSheet {

    private final Activity activity;
    private final HarpyTheme theme;
    private final HarpyOverlays.OverlayFrame overlay;
    private final LinearLayout panel;
    private final LinearLayout contentColumn;
    private boolean dismissed;

    HarpyBottomSheet(Activity activity, HarpyTheme theme, String tag) {
        this.activity = activity;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.overlay = new HarpyOverlays.OverlayFrame(activity);
        this.overlay.setTag(tag != null && !tag.isEmpty() ? tag : "f4t_sheet");
        this.overlay.cancelable = true;
        this.overlay.dismissAction = new Runnable() {
            @Override
            public void run() {
                dismiss();
            }
        };

        View scrim = new View(activity);
        scrim.setBackgroundColor(0x8A000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(this.theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        View handle = new View(activity);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(HarpyTheme.withAlpha(this.theme.text, 0x33));
        handleBg.setCornerRadius(dp(12));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(dp(50), dp(4));
        hlp.gravity = Gravity.CENTER_HORIZONTAL;
        hlp.topMargin = dp(8);
        hlp.bottomMargin = dp(8);
        panel.addView(handle, hlp);

        ScrollView scroll = new ScrollView(activity);
        contentColumn = new LinearLayout(activity);
        contentColumn.setOrientation(LinearLayout.VERTICAL);
        int navH = resolveNavBarHeight();
        contentColumn.setPadding(0, 0, 0, navH + dp(12));
        scroll.addView(contentColumn, new ScrollView.LayoutParams(-1, -2));
        panel.addView(scroll, new LinearLayout.LayoutParams(-1, -2));

        attachDragDismiss(handle);

        int panelWidth = HarpyLayout.sheetPanelMaxWidthPx(activity);
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(
                panelWidth > 0 ? panelWidth : ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        overlay.addView(panel, plp);
    }

    HarpyBottomSheet header(CharSequence text) {
        if (text == null || text.length() == 0) return this;
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(16);
        tv.setTypeface(Fonts.comfortaa(activity, false));
        tv.setTextColor(theme.primary);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(dp(16), dp(8), dp(16), dp(12));
        contentColumn.addView(tv, new LinearLayout.LayoutParams(-1, -2));
        return this;
    }

    HarpyBottomSheet addRow(HarpyIcons.Icon iconKind, CharSequence label, CharSequence subtitle,
                            int fgColor, boolean bold, boolean enabled,
                            final View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(52));
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 0));
        row.setClickable(enabled);
        row.setEnabled(enabled);

        int effectiveFg = enabled ? fgColor : HarpyTheme.withAlpha(theme.text, 0x80);
        if (iconKind != null) {
            ImageView iv = HarpyIcons.create(activity, iconKind, dp(20), effectiveFg);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(20), dp(20));
            ilp.rightMargin = dp(24);
            row.addView(iv, ilp);
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleTv = new TextView(activity);
        titleTv.setText(label);
        titleTv.setTextSize(16);
        titleTv.setTypeface(Fonts.comfortaa(activity, bold));
        titleTv.setTextColor(effectiveFg);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(titleTv);

        if (subtitle != null && subtitle.length() > 0) {
            TextView subTv = new TextView(activity);
            subTv.setText(subtitle);
            subTv.setTextSize(14);
            subTv.setTypeface(Fonts.openSans(activity, false));
            subTv.setTextColor(enabled
                    ? HarpyTheme.withAlpha(theme.text, 0xCC)
                    : HarpyTheme.withAlpha(theme.text, 0x66));
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
            slp.topMargin = dp(4);
            texts.addView(subTv, slp);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        if (enabled && onClick != null) {
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                    onClick.onClick(v);
                }
            });
        }
        contentColumn.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return this;
    }

    LinearLayout getContentColumn() {
        return contentColumn;
    }

    void show() {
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
            overlay.animate().alpha(1f).setDuration(220L).start();
            panel.post(new Runnable() {
                @Override
                public void run() {
                    int h = panel.getHeight();
                    if (h > 0) {
                        panel.setTranslationY(h);
                        panel.animate().translationY(0f).setDuration(250L)
                                .setInterpolator(new DecelerateInterpolator()).start();
                    }
                }
            });
        }
    }

    void dismiss() {
        if (dismissed) return;
        dismissed = true;
        final ViewGroup parent = overlay.getParent() instanceof ViewGroup
                ? (ViewGroup) overlay.getParent() : null;
        if (parent == null) return;
        if (theme.performanceMode) {
            parent.removeView(overlay);
            return;
        }
        overlay.animate().alpha(0f).setDuration(180L).start();
        int h = Math.max(dp(120), panel.getHeight());
        panel.animate().translationY(h).setDuration(180L)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        parent.removeView(overlay);
                    }
                }).start();
    }

    private void attachDragDismiss(View handle) {
        final float[] startY = new float[1];
        final VelocityTracker[] tracker = new VelocityTracker[1];
        handle.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                int action = event.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    startY[0] = event.getRawY();
                    tracker[0] = VelocityTracker.obtain();
                    tracker[0].addMovement(event);
                    return true;
                }
                if (action == MotionEvent.ACTION_MOVE) {
                    if (tracker[0] != null) tracker[0].addMovement(event);
                    float dy = Math.max(0f, event.getRawY() - startY[0]);
                    panel.setTranslationY(dy);
                    return true;
                }
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    float dy = Math.max(0f, event.getRawY() - startY[0]);
                    float vy = 0f;
                    if (tracker[0] != null) {
                        tracker[0].addMovement(event);
                        tracker[0].computeCurrentVelocity(1000);
                        vy = tracker[0].getYVelocity();
                        tracker[0].recycle();
                        tracker[0] = null;
                    }
                    int h = Math.max(1, panel.getHeight());
                    if (dy > h * 0.45f || vy > dp(700)) {
                        dismiss();
                    } else {
                        panel.animate().translationY(0f).setDuration(220L)
                                .setInterpolator(new DecelerateInterpolator()).start();
                    }
                    return true;
                }
                return false;
            }
        });
    }

    private int resolveNavBarHeight() {
        int id = activity.getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        return id > 0 ? activity.getResources().getDimensionPixelSize(id) : 0;
    }

    private int dp(float v) {
        return HarpySpacing.dp(activity, v);
    }
}
