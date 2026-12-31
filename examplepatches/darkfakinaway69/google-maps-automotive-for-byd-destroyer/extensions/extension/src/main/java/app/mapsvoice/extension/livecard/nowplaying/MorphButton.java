package app.mapsvoice.extension.livecard.nowplaying;

import static app.mapsvoice.words.Words.t;

import app.mapsvoice.extension.livecard.Spring;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.widget.ImageView;

/**
 * Material 3 Expressive play/pause button: its shape morphs on a spring. Playing (pause icon): a rounded square;
 * paused (play icon): a full pill; pressed: squeezed to tighter corners and a little smaller (fast spring).
 */
final class MorphButton extends ImageView {
    private final GradientDrawable shape = new GradientDrawable();
    private final RippleDrawable ripple;
    private final Icon icon;
    private boolean round = true;
    private boolean sized;
    private final Spring radius = new Spring(Spring.SPATIAL_DEFAULT, 0.5f, r -> shape.setCornerRadius(Math.max(0, r)));
    private final Spring scale = new Spring(Spring.SPATIAL_FAST, 0.001f, s -> {
        setScaleX(s);
        setScaleY(s);
    });

    MorphButton(Context context, Icon icon) {
        super(context);
        this.icon = icon;
        shape.setColor(0xFF9CE3F5);
        ripple = new RippleDrawable(ColorStateList.valueOf(0x33000000), shape, null);
        setBackground(ripple);
        setImageDrawable(icon);
        setScaleType(ScaleType.CENTER_INSIDE);
        setClickable(true);
        setFocusable(true);
        scale.snapTo(1f);
    }

    void setColors(int container, int content) {
        shape.setColor(container);
        icon.setColor(content);
    }

    /** Playing: pause icon on a rounded square. Paused: play icon on a pill. */
    void setPlaying(boolean playing) {
        icon.setKind(playing ? Icon.PAUSE : Icon.PLAY);
        setContentDescription(t(playing ? "Pause" : "Play"));
        if (round == !playing && sized) return;
        round = !playing;
        morph();
    }

    @Override
    public void setPressed(boolean pressed) {
        boolean changed = pressed != isPressed();
        super.setPressed(pressed);
        if (changed) {
            morph();
            scale.animateTo(pressed ? 0.94f : 1f, Spring.SPATIAL_FAST);
        }
    }

    private float target() {
        if (isPressed()) return dp(12);
        return round ? getHeight() / 2f : dp(22);
    }

    private void morph() {
        if (!sized) {
            radius.snapTo(target());
            return;
        }
        radius.animateTo(target(), isPressed() ? Spring.SPATIAL_FAST : Spring.SPATIAL_DEFAULT);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        sized = h > 0;
        radius.snapTo(target());
    }

    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }
}
