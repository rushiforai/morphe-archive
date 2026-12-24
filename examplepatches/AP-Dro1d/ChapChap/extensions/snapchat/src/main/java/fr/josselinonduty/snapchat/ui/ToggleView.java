package fr.josselinonduty.snapchat.ui;

import fr.josselinonduty.snapchat.Loc;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;

import fr.josselinonduty.snapchat.Prefs;

/**
 * Snapchat-native toggle: hosts the app's real com.snap.component.button.SnapSwitch
 * (androidx SwitchCompat) so the control matches Snapchat's own switches pixel for pixel.
 * Falls back to a Snapchat-yellow pill switch only if the native class is unavailable.
 */
public final class ToggleView extends FrameLayout {
    public interface OnCheckedChangeListener {
        void onCheckedChanged(ToggleView view, boolean isChecked);
    }

    private CompoundButton snapSwitch;
    private PillFallback fallback;
    private boolean checked;
    private OnCheckedChangeListener listener;

    public ToggleView(Context context) {
        super(context);
        setClipChildren(false);
        setClipToPadding(false);
        setClickable(true);
        setFocusable(true);
        snapSwitch = NativeUi.nativeSwitch(context);
        if (snapSwitch != null) {
            // Only the real SnapSwitch node carries the accessibility tag, so uiautomator sees one toggle.
            snapSwitch.setContentDescription(Loc.t("Toggle"));
            LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.CENTER_VERTICAL;
            addView(snapSwitch, lp);
            snapSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
                checked = isChecked;
                if (listener != null) listener.onCheckedChanged(ToggleView.this, isChecked);
            });
            setOnClickListener(v -> snapSwitch.performClick());
        } else {
            setContentDescription(Loc.t("Toggle"));
            fallback = new PillFallback(context);
            LayoutParams lp = new LayoutParams(Math.round(dp(context, 52f)), Math.round(dp(context, 32f)));
            lp.gravity = Gravity.CENTER_VERTICAL;
            addView(fallback, lp);
            setOnClickListener(v -> {
                if (!isEnabled()) return;
                setChecked(!checked, true);
            });
        }
    }

    private static float dp(Context c, float v) {
        return v * c.getResources().getDisplayMetrics().density;
    }

    @Override
    public void setLayoutParams(ViewGroup.LayoutParams params) {
        if (params != null) {
            int minW = Math.round(dp(getContext(), 52f));
            int minH = Math.round(dp(getContext(), 32f));
            if (params.width > 0 && params.width < minW) params.width = minW;
            if (params.height > 0 && params.height < minH) params.height = minH;
        }
        super.setLayoutParams(params);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        if (snapSwitch != null) snapSwitch.setEnabled(enabled);
        if (fallback != null) fallback.setEnabled(enabled);
    }

    public boolean isChecked() {
        return snapSwitch != null ? snapSwitch.isChecked() : checked;
    }

    public void setChecked(boolean value) {
        setChecked(value, false);
    }

    private void setChecked(boolean value, boolean notify) {
        checked = value;
        if (snapSwitch != null) {
            // Programmatic setChecked on CompoundButton does not invoke the user-click listener.
            snapSwitch.setChecked(value);
        } else if (fallback != null) {
            fallback.setChecked(value);
        }
        if (notify) {
            if (Prefs.getBool(Prefs.ANIM_TOGGLE_BOUNCE, true)
                    && !Prefs.getBool(Prefs.REDUCE_MOTION, false)
                    && !Prefs.getBool(Prefs.PERFORMANCE_MODE, false)) {
                animate().cancel();
                setScaleX(0.92f);
                setScaleY(0.92f);
                animate().scaleX(1f).scaleY(1f).setDuration(140L)
                        .setInterpolator(new android.view.animation.OvershootInterpolator(1.6f)).start();
            }
            if (listener != null) listener.onCheckedChanged(this, value);
        }
    }

    public void setOnCheckedChangeListener(OnCheckedChangeListener l) {
        this.listener = l;
    }

    public void toggle() {
        if (!isEnabled()) return;
        if (snapSwitch != null) {
            snapSwitch.toggle();
        } else {
            setChecked(!checked, true);
        }
    }

    @Override
    public boolean performClick() {
        if (snapSwitch != null) return snapSwitch.performClick();
        boolean r = super.performClick();
        toggle();
        return r;
    }

    /** Snapchat-yellow fallback pill when the native SnapSwitch class cannot be resolved. */
    private static final class PillFallback extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private boolean checked;
        private final float density;

        PillFallback(Context context) {
            super(context);
            density = context.getResources().getDisplayMetrics().density;
            setClickable(false);
        }

        void setChecked(boolean value) {
            checked = value;
            invalidate();
        }

        @Override
        protected void onMeasure(int w, int h) {
            setMeasuredDimension(Math.round(50f * density), Math.round(30f * density));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth(), h = getHeight(), r = h / 2f;
            rect.set(0, 0, w, h);
            paint.setColor(checked ? 0xFFFFFC00 : 0xFF3A3A3C);
            canvas.drawRoundRect(rect, r, r, paint);
            float margin = 3f * density;
            float radius = r - margin;
            float cx = checked ? w - r : r;
            paint.setColor(0xFFFFFFFF);
            canvas.drawCircle(cx, h / 2f, radius, paint);
        }
    }
}
