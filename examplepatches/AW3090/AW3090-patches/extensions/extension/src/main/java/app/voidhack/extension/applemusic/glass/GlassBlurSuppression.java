package app.voidhack.extension.applemusic.glass;

import android.view.View;

final class GlassBlurSuppression implements View.OnAttachStateChangeListener {
    private final View blur;
    private boolean active;
    private boolean hidden;

    GlassBlurSuppression(View blur) {
        this.blur = blur;
    }

    void setActive(boolean suppress) {
        if (blur == null) return;
        if (active != suppress) {
            active = suppress;
            if (active) {
                blur.addOnAttachStateChangeListener(this);
                if (blur.isAttachedToWindow()) onViewAttachedToWindow(blur);
            } else {
                blur.removeOnAttachStateChangeListener(this);
                if (blur.isAttachedToWindow() && blur.isHardwareAccelerated()
                        && blur instanceof LiquidGlass.NativeBlur controller) controller.glassAutoUpdate(true);
                if (hidden && blur.getVisibility() == View.INVISIBLE) blur.setVisibility(View.VISIBLE);
                hidden = false;
            }
        }
        if (active && blur.getVisibility() == View.VISIBLE) {
            hidden = true;
            blur.setVisibility(View.INVISIBLE);
        }
    }

    @Override public void onViewAttachedToWindow(View view) {
        if (view instanceof LiquidGlass.NativeBlur controller) controller.glassAutoUpdate(false);
    }

    @Override public void onViewDetachedFromWindow(View view) {}
}
