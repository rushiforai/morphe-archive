package app.southstar21.extension.instagram.liquidglass;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.settings.ColorMath;
import app.southstar21.extension.shared.settings.ExpressiveShapes;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Motion;

/** A category in a garage: its icon on a disc, which fills in when it's the open one, and its name. */
@SuppressLint("ViewConstructor")
final class GarageTab extends LinearLayout {
    private static final int DISC_DP = 48;
    private final Garage garage;
    private final Disc disc;
    private final TextView name;
    private float chosen;
    private ValueAnimator anim;

    GarageTab(Garage garage, String label, String icon) {
        super(garage.activity);
        this.garage = garage;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setMinimumWidth(garage.dp(56));
        disc = new Disc(icon);
        addView(disc, new LayoutParams(garage.dp(DISC_DP), garage.dp(DISC_DP)));
        name = Fluid.text(garage.activity, label, 12, garage.pal.sub, Fluid.MEDIUM);
        name.setSingleLine(true);
        name.setGravity(Gravity.CENTER);
        LayoutParams lp = new LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = garage.dp(6);
        addView(name, lp);
        setContentDescription(label);
        Fluid.press(this, 0.94f, 0.94f);
    }

    void choose(boolean on, boolean animate) {
        setSelected(on);
        name.setTextColor(on ? garage.pal.accentInk : garage.pal.sub);
        name.setTypeface(on ? Fluid.BOLD : Fluid.MEDIUM);
        if (anim != null) anim.cancel();
        float to = on ? 1f : 0f;
        if (!animate) {
            chosen = to;
            disc.invalidate();
            return;
        }
        anim = ValueAnimator.ofFloat(chosen, to);
        anim.setDuration(on ? 340 : 200);
        anim.setInterpolator(on ? Motion.SPRING : Motion.EASE);
        anim.addUpdateListener(a -> {
            chosen = (float) a.getAnimatedValue();
            disc.invalidate();
        });
        anim.start();
    }

    private final class Disc extends View {
        private final Drawable rest, on;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path shape = new Path();

        Disc(String icon) {
            super(garage.activity);
            Fluid.Palette p = garage.pal;
            rest = PatchIcons.line(icon, p.text, garage.density, 22, 2f);
            on = PatchIcons.line(icon, p.onAccent(), garage.density, 22, 2f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float c = getWidth() / 2f, d = garage.density, k = Math.max(0f, Math.min(1f, chosen));
            paint.setColor(ColorMath.mix(garage.pal.card, garage.accent, k));
            float r = c - 2 * d + 2 * d * Math.max(0f, chosen) * 0.9f;
            if (garage.kind.expressive) {
                // From a circle to a cookie, turning a little.
                ExpressiveShapes.path(shape, ExpressiveShapes.CIRCLE, ExpressiveShapes.COOKIE_9, k, c, c, Math.min(c, r), 40f * chosen);
                canvas.drawPath(shape, paint);
            } else {
                canvas.drawCircle(c, c, Math.min(c, r), paint);
            }
            int half = Math.round(11 * d), mid = Math.round(c);
            Drawable icon = k > 0.5f ? on : rest;
            if (icon == null) return;
            icon.setBounds(mid - half, mid - half, mid + half, mid + half);
            icon.draw(canvas);
        }
    }
}
