/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.shared.ui;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import me.toidicakhia.extension.shared.settings.BoolSetting;

/**
 * Shared full-screen layout for the per-app "Extra" settings screens. Subclasses
 * supply the title, palette and rows; the base handles the top bar, system bar
 * insets, Material-style switches, value rows and the reset section.
 */
public abstract class ExtraSettingsActivity extends Activity {

    private static final int COLOR_RESET_TEXT = 0xFFB3261E;
    private static final int COLOR_BUTTON_STROKE = 0xFFC5C6D0;
    private static final int COLOR_RIPPLE = 0x1F1A1B20;

    private final List<ToggleRow> toggleRows = new ArrayList<>();

    private static final class ToggleRow {
        final BoolSetting setting;
        final MaterialSwitch toggle;

        ToggleRow(BoolSetting setting, MaterialSwitch toggle) {
            this.setting = setting;
            this.toggle = toggle;
        }
    }

    /** Called from a value row click to let the screen update the right-hand value. */
    public interface OnValueClickListener {
        void onClick(TextView valueView);
    }

    protected abstract String screenTitle();

    protected abstract void buildContent(LinearLayout content);

    protected int backgroundColor() {
        return 0xFFF7F8FA;
    }

    protected int cardColor() {
        return 0xFFFFFFFF;
    }

    protected int cardStrokeColor() {
        return 0xFFE3E5EC;
    }

    protected int textPrimaryColor() {
        return 0xFF1A1B20;
    }

    protected int textSecondaryColor() {
        return 0xFF5A5D68;
    }

    protected int accentColor() {
        return 0xFF367CED;
    }

    protected int valueColor() {
        return accentColor();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(backgroundColor());

        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        root.addView(column, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        column.addView(buildTopBar(), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(64)));

        final ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        column.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(8), dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        buildContent(content);

        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int top;
            int bottom;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                top = bars.top;
                bottom = bars.bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }
            view.setPadding(0, top, 0, 0);
            scroll.setPadding(0, 0, 0, bottom);
            return insets;
        });

        setContentView(root);
        applySystemBars();
    }

    private void applySystemBars() {
        try {
            if (getWindow() == null) {
                return;
            }
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                final View decor = getWindow().getDecorView();
                if (decor != null && decor.isAttachedToWindow()) {
                    WindowInsetsController controller = decor.getWindowInsetsController();
                    if (controller != null) {
                        int appearance = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                        controller.setSystemBarsAppearance(appearance, appearance);
                    }
                } else if (decor != null) {
                    decor.post(this::applySystemBars);
                }
            } else {
                View decor = getWindow().getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility()
                            | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
                    decor.setSystemUiVisibility(flags);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(4), 0, dp(16), 0);

        ImageButton back = new ImageButton(this);
        back.setBackground(null);
        back.setPadding(dp(12), dp(12), dp(12), dp(12));
        back.setImageDrawable(new BackArrowDrawable(dp(24), textPrimaryColor()));
        back.setContentDescription("Back");
        back.setOnClickListener(v -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));

        TextView title = new TextView(this);
        title.setText(screenTitle());
        title.setTextColor(textPrimaryColor());
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setIncludeFontPadding(false);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.leftMargin = dp(4);
        bar.addView(title, titleParams);
        return bar;
    }

    protected void addSection(LinearLayout parent, String heading) {
        TextView headingView = new TextView(this);
        headingView.setText(heading);
        headingView.setTextColor(textSecondaryColor());
        headingView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        headingView.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        headingView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(16);
        params.rightMargin = dp(16);
        params.topMargin = dp(parent.getChildCount() == 0 ? 16 : 24);
        params.bottomMargin = dp(10);
        parent.addView(headingView, params);
    }

    protected void addToggle(LinearLayout parent, String label, String description, BoolSetting setting) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(rounded(cardColor(), 16, cardStrokeColor(), 1));
        card.setMinimumHeight(dp(60));
        card.setPadding(dp(16), dp(8), dp(16), dp(8));

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(textPrimaryColor());
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        labelView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.rightMargin = dp(12);
        card.addView(labelView, labelParams);

        MaterialSwitch toggle = new MaterialSwitch(this, accentColor());
        toggle.setContentDescription(label);
        toggle.setChecked(setting.get(), false);
        toggle.setOnCheckedChangeListener((button, checked) -> setting.set(this, checked));
        card.addView(toggle, new LinearLayout.LayoutParams(dp(52), dp(32)));

        parent.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(buildDescription(description));
        toggleRows.add(new ToggleRow(setting, toggle));
    }

    protected TextView addValueRow(LinearLayout parent, String label, String description,
            String value, OnValueClickListener listener) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(rounded(cardColor(), 16, cardStrokeColor(), 1));
        card.setMinimumHeight(dp(60));
        card.setPadding(dp(16), dp(8), dp(16), dp(8));
        card.setClickable(true);
        card.setFocusable(true);

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(textPrimaryColor());
        labelView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        labelView.setIncludeFontPadding(false);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        labelParams.rightMargin = dp(12);
        card.addView(labelView, labelParams);

        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextColor(valueColor());
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        valueView.setGravity(Gravity.END);
        valueView.setIncludeFontPadding(false);
        card.addView(valueView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        card.setOnClickListener(v -> listener.onClick(valueView));
        valueView.setOnClickListener(v -> listener.onClick(valueView));

        parent.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(buildDescription(description));
        return valueView;
    }

    protected void addResetSection(LinearLayout parent, String description, Runnable resetAction) {
        addSection(parent, "Reset");

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(cardColor(), 16, cardStrokeColor(), 1));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));

        TextView reset = new TextView(this);
        reset.setText("Reset to defaults");
        reset.setTextColor(COLOR_RESET_TEXT);
        reset.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        reset.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        reset.setGravity(Gravity.CENTER);
        reset.setIncludeFontPadding(false);
        reset.setMinHeight(dp(44));
        reset.setClickable(true);
        reset.setFocusable(true);
        GradientDrawable outline = rounded(0x00000000, 22, COLOR_BUTTON_STROKE, 1);
        reset.setBackground(new RippleDrawable(
                ColorStateList.valueOf(COLOR_RIPPLE), outline, null));
        reset.setOnClickListener(v -> {
            resetAction.run();
            for (ToggleRow row : toggleRows) {
                row.toggle.setChecked(row.setting.get(), true);
            }
        });
        card.addView(reset, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        parent.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(buildDescription(description));
    }

    protected TextView buildDescription(String text) {
        TextView description = new TextView(this);
        description.setText(text);
        description.setTextColor(textSecondaryColor());
        description.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        description.setLineSpacing(dp(4), 1f);
        description.setIncludeFontPadding(false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.leftMargin = dp(16);
        params.rightMargin = dp(16);
        params.topMargin = dp(8);
        description.setLayoutParams(params);
        return description;
    }

    protected GradientDrawable rounded(int fill, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(radiusDp));
        if (strokeDp > 0) {
            drawable.setStroke(dp(strokeDp), strokeColor);
        }
        return drawable;
    }

    protected int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                value, getResources().getDisplayMetrics()));
    }

    /** Material 3 style switch matching the settings screens of the host apps. */
    private static final class MaterialSwitch extends View {

        interface OnCheckedChangeListener {
            void onCheckedChanged(MaterialSwitch button, boolean checked);
        }

        private static final int COLOR_TRACK_OFF = 0xFFE2E2E9;
        private static final int COLOR_OUTLINE = 0xFF757780;

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final int onColor;
        private boolean checked;
        private float fraction;
        private OnCheckedChangeListener listener;
        private ValueAnimator animator;

        MaterialSwitch(Activity activity, int onColor) {
            super(activity);
            this.onColor = onColor;
            setClickable(true);
            setFocusable(true);
            paint.setStyle(Paint.Style.FILL);
        }

        void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
            this.listener = listener;
        }

        void setChecked(boolean checked, boolean animate) {
            if (this.checked == checked && (animate || fraction == (checked ? 1f : 0f))) {
                this.checked = checked;
                if (!animate) {
                    fraction = checked ? 1f : 0f;
                    invalidate();
                }
                return;
            }
            this.checked = checked;
            float target = checked ? 1f : 0f;
            if (!animate) {
                if (animator != null) {
                    animator.cancel();
                }
                fraction = target;
                invalidate();
                return;
            }
            if (animator != null) {
                animator.cancel();
            }
            animator = ValueAnimator.ofFloat(fraction, target);
            animator.setDuration(160L);
            animator.addUpdateListener(animation -> {
                fraction = (float) animation.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        @Override
        public boolean performClick() {
            super.performClick();
            toggle();
            return true;
        }

        @Override
        public CharSequence getAccessibilityClassName() {
            return "android.widget.Switch";
        }

        @Override
        public void onInitializeAccessibilityEvent(AccessibilityEvent event) {
            super.onInitializeAccessibilityEvent(event);
            event.setChecked(checked);
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setCheckable(true);
            info.setChecked(checked);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getActionMasked() == MotionEvent.ACTION_UP && isPressed()) {
                playSoundEffect(android.view.SoundEffectConstants.CLICK);
                toggle();
                return true;
            }
            return super.onTouchEvent(event);
        }

        private void toggle() {
            boolean next = !checked;
            checked = next;
            float target = next ? 1f : 0f;
            if (animator != null) {
                animator.cancel();
            }
            animator = ValueAnimator.ofFloat(fraction, target);
            animator.setDuration(160L);
            animator.addUpdateListener(animation -> {
                fraction = (float) animation.getAnimatedValue();
                invalidate();
            });
            animator.start();
            sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_CLICKED);
            if (listener != null) {
                listener.onCheckedChanged(this, next);
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float pad = h * 0.0625f; // 2dp on a 32dp track
            float radius = h / 2f;

            int trackColor = blend(COLOR_TRACK_OFF, onColor, fraction);
            int outlineColor = blend(COLOR_OUTLINE, onColor, fraction);

            rect.set(0f, 0f, w, h);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(trackColor);
            canvas.drawRoundRect(rect, radius, radius, paint);

            rect.set(pad, pad, w - pad, h - pad);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(pad);
            paint.setColor(outlineColor);
            canvas.drawRoundRect(rect, radius - pad, radius - pad, paint);

            float thumbRadius = lerp(h * 0.25f, h * 0.375f, fraction);
            float thumbCx = lerp(h * 0.5f, w - h * 0.5f, fraction);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(blend(COLOR_OUTLINE, Color.WHITE, fraction));
            canvas.drawCircle(thumbCx, h / 2f, thumbRadius, paint);
        }

        private static float lerp(float from, float to, float f) {
            return from + (to - from) * f;
        }

        private static int blend(int from, int to, float f) {
            int a = Math.round(Color.alpha(from) + (Color.alpha(to) - Color.alpha(from)) * f);
            int r = Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * f);
            int g = Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * f);
            int b = Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * f);
            return Color.argb(a, r, g, b);
        }
    }

    /** Material back arrow drawn as a stroked path. */
    private static final class BackArrowDrawable extends Drawable {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int size;

        BackArrowDrawable(int size, int color) {
            this.size = size;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f, size * 0.09f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float s = size;
            path.reset();
            path.moveTo(bounds.left + s * 0.80f, bounds.top + s * 0.50f);
            path.lineTo(bounds.left + s * 0.20f, bounds.top + s * 0.50f);
            path.moveTo(bounds.left + s * 0.50f, bounds.top + s * 0.20f);
            path.lineTo(bounds.left + s * 0.20f, bounds.top + s * 0.50f);
            path.lineTo(bounds.left + s * 0.50f, bounds.top + s * 0.80f);
            canvas.drawPath(path, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
