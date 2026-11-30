package app.template.extension.zalo.call;

import android.graphics.ColorFilter;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;

/** Updates the native call watermark only while an audio recording is active. */
public final class CallRecordingUi {
    private CallRecordingUi() {}

    public static void attach(View view) {
        if (!(view instanceof ImageView)) return;
        ImageView logo = (ImageView) view;
        View parent = logo.getParent() instanceof View ? (View) logo.getParent() : logo;
        GradientDrawable glow = new GradientDrawable();
        glow.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glow.setColors(new int[] {0x70FF3548, 0x00FF3548});
        Runnable tick = new Runnable() {
            private boolean active;
            private ColorFilter original;

            private void restore() {
                if (!active) return;
                parent.getOverlay().remove(glow);
                logo.setColorFilter(original);
                active = false;
            }

            @Override public void run() {
                if (!logo.isAttachedToWindow()) {
                    restore();
                    return;
                }
                if (logo.isShown() && logo.getWidth() > 0 && CallRecorder.isRecording()) {
                    if (!active) {
                        original = logo.getColorFilter();
                        parent.getOverlay().add(glow);
                        active = true;
                    }
                    float phase = CallRecorder.elapsedMs() % 1150 / 1150f;
                    float pulse = (1 - (float) Math.cos(phase * 2 * Math.PI)) / 2;
                    int tint = android.graphics.Color.rgb(255 - Math.round(pulse * 55), 35 - Math.round(pulse * 13), 62 - Math.round(pulse * 15));
                    logo.setColorFilter(tint);
                    int spread = Math.round((12 + 22 * phase) * logo.getResources().getDisplayMetrics().density);
                                        int left = parent == logo ? 0 : logo.getLeft();
                    int top = parent == logo ? 0 : logo.getTop();
                    glow.setBounds(left - spread, top - spread,
                        left + logo.getWidth() + spread, top + logo.getHeight() + spread);
                    glow.setGradientRadius(Math.max(1, (logo.getWidth() + 2 * spread) / 2f));
                    glow.setAlpha(45 + Math.round(145 * (1 - phase)));
                } else {
                    restore();
                }
                logo.postDelayed(this, active ? 70 : 220);
            }
        };
        logo.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View v) { v.post(tick); }
            @Override public void onViewDetachedFromWindow(View v) {
                v.removeCallbacks(tick);
                tick.run();
            }
        });
        if (logo.isAttachedToWindow()) logo.post(tick);
    }
}
