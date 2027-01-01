package dev.cliplink.extension.ui;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.widget.Switch;

/** Rounded track and checked thumb for Clink's platform switches. */
final class ClinkSwitchStyle {
    private static final int[] CHECKED = {android.R.attr.state_checked};
    private static final int[] UNCHECKED = {};
    private static final int TRACK_WIDTH_DP = 52;
    private static final int TRACK_HEIGHT_DP = 32;

    private ClinkSwitchStyle() {}

    static void apply(Switch control, ClinkPalette palette, boolean prominent) {
        float density = control.getResources().getDisplayMetrics().density;
        int checkedTrack = prominent ? palette.primaryTrack : palette.accent;
        int checkedThumb = prominent ? palette.primaryThumb : palette.switchThumb;
        int uncheckedTrack = prominent ? palette.highlight : palette.surface;

        StateListDrawable track = new StateListDrawable();
        track.addState(CHECKED, track(density, checkedTrack, 0));
        track.addState(UNCHECKED, track(density, uncheckedTrack, palette.border));

        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(CHECKED, new Thumb(density, checkedThumb, checkedTrack, true));
        thumb.addState(UNCHECKED, new Thumb(density, palette.border, 0, false));

        control.setSplitTrack(false);
        control.setShowText(false);
        control.setThumbTintList(null);
        control.setTrackTintList(null);
        control.setThumbDrawable(thumb);
        control.setTrackDrawable(track);
        control.setSwitchMinWidth(Math.round(TRACK_WIDTH_DP * density));
    }

    private static GradientDrawable track(float density, int fill, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setSize(Math.round(TRACK_WIDTH_DP * density), Math.round(TRACK_HEIGHT_DP * density));
        drawable.setCornerRadius(TRACK_HEIGHT_DP * density / 2);
        if (stroke != 0) {
            drawable.setStroke(Math.round(2 * density), stroke);
        }
        return drawable;
    }

    private static final class Thumb extends Drawable {
        private final float density;
        private final boolean checked;
        private final Paint disc = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint mark = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path check = new Path();

        Thumb(float density, int fill, int checkColor, boolean checked) {
            this.density = density;
            this.checked = checked;
            disc.setColor(fill);
            mark.setColor(checkColor);
            mark.setStyle(Paint.Style.STROKE);
            mark.setStrokeWidth(2);
            mark.setStrokeCap(Paint.Cap.ROUND);
            mark.setStrokeJoin(Paint.Join.ROUND);
            check.moveTo(-4.5f, 0);
            check.lineTo(-1.25f, 3);
            check.lineTo(4.5f, -3);
        }

        @Override
        public void draw(Canvas canvas) {
            int saved = canvas.save();
            canvas.translate(getBounds().exactCenterX(), getBounds().exactCenterY());
            canvas.scale(density, density);
            canvas.drawCircle(0, 0, checked ? 11f : 8f, disc);
            if (checked) {
                canvas.drawPath(check, mark);
            }
            canvas.restoreToCount(saved);
        }

        @Override
        public int getIntrinsicWidth() {
            return Math.round(TRACK_WIDTH_DP * density / 2);
        }

        @Override
        public int getIntrinsicHeight() {
            return Math.round(TRACK_HEIGHT_DP * density);
        }

        @Override
        public void setAlpha(int alpha) {
            disc.setAlpha(alpha);
            mark.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            disc.setColorFilter(filter);
            mark.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
