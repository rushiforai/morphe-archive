package app.morphe.extension.syncforreddit.ui.glass;

import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The video viewer's scrub bar as glass: the track etched into the pane as a groove with a faint
 * glass fill, so the part not yet played can be seen, the buffered part a brighter band, the part
 * played a bright fill with a soft glow, and the knob a bead of glass. Sync's own bar is given
 * back where the glass look is off.
 */
final class GlassScrub {
    private GlassScrub() {}

    /** What each bar had before, so it can be given back. */
    private static final Map<SeekBar, Object[]> was = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** The track each bar was given, so it is given once. */
    private static final Map<SeekBar, Drawable> given = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The mode and backing each bar was drawn for. */
    private static final Map<SeekBar, String> drawnLight = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Drawn white whatever the mode, on a pane or over the video; the buttons beside it are what
     * follow the mode. On a light pane the unplayed track is dark ink and the knob has a dark rim,
     * so the white reads against it.
     */
    static void dress(SeekBar bar, float density, boolean light, boolean onPane) {
        // The original white in every mode: the buttons show the mode, and the bar need not. Only
        // on a light pane is the track darkened, and the knob given a dark rim, since white on
        // near-white could hardly be seen; what has played stays white.
        int accent = 0;
        light = light && onPane;
        String drawn = light + "/" + onPane + "/" + accent;
        if (given.containsKey(bar) && bar.getProgressDrawable() == given.get(bar)
                && drawn.equals(drawnLight.get(bar))) return;
        drawnLight.put(bar, drawn);
        if (!was.containsKey(bar)) {
            was.put(bar, new Object[] {bar.getProgressDrawable(), bar.getThumb(),
                    bar.getProgressTintList(), bar.getThumbTintList(),
                    bar.getProgressBackgroundTintList(), bar.getSecondaryProgressTintList(),
                    bar.getSplitTrack()});
        }
        bar.setProgressTintList(null);
        bar.setThumbTintList(null);
        bar.setProgressBackgroundTintList(null);
        bar.setSecondaryProgressTintList(null);
        // A bead of glass shows what is behind it, so the track runs under it unbroken.
        bar.setSplitTrack(false);

        LayerDrawable track = new LayerDrawable(new Drawable[] {
                new Groove(density, Groove.TRACK, light, accent),
                new ClipDrawable(new Groove(density, Groove.BUFFERED, light, accent), Gravity.START,
                        ClipDrawable.HORIZONTAL),
                new ClipDrawable(new Groove(density, Groove.PLAYED, false, accent), Gravity.START,
                        ClipDrawable.HORIZONTAL),
        });
        track.setId(0, android.R.id.background);
        track.setId(1, android.R.id.secondaryProgress);
        track.setId(2, android.R.id.progress);
        int progress = bar.getProgress();
        int buffered = bar.getSecondaryProgress();
        bar.setProgressDrawable(track);
        bar.setThumb(new Bead(density, light, accent));
        // The new track is told where it stands, which it learns only as the levels change.
        bar.setProgress(0);
        bar.setProgress(progress);
        bar.setSecondaryProgress(0);
        bar.setSecondaryProgress(buffered);
        given.put(bar, track);
    }

    static void undress(SeekBar bar) {
        Object[] before = was.remove(bar);
        given.remove(bar);
        drawnLight.remove(bar);
        if (before == null) return;
        int progress = bar.getProgress();
        int buffered = bar.getSecondaryProgress();
        bar.setProgressDrawable((Drawable) before[0]);
        bar.setThumb((Drawable) before[1]);
        bar.setProgressTintList((ColorStateList) before[2]);
        bar.setThumbTintList((ColorStateList) before[3]);
        bar.setProgressBackgroundTintList((ColorStateList) before[4]);
        bar.setSecondaryProgressTintList((ColorStateList) before[5]);
        bar.setSplitTrack((Boolean) before[6]);
        bar.setProgress(progress);
        bar.setSecondaryProgress(buffered);
    }

    /** One layer of the track, drawn as a thin rounded band across the middle of its bounds. */
    static final class Groove extends Drawable {
        static final int TRACK = 0;
        static final int BUFFERED = 1;
        static final int PLAYED = 2;

        private final int kind;
        private final boolean light;
        /** The played part's color over the video, or nothing for the glass fill. */
        private final int accent;
        private final float thick;
        private final float hair;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF band = new RectF();

        Groove(float density, int kind, boolean light, int accent) {
            this.kind = kind;
            this.light = light;
            this.accent = accent;
            this.thick = 4 * density;
            this.hair = Math.max(1f, density * 0.75f);
        }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            float middle = bounds.exactCenterY();
            float radius = thick / 2f;
            band.set(bounds.left, middle - radius, bounds.right, middle + radius);
            paint.setShader(null);
            switch (kind) {
                case TRACK:
                    // A groove: a faint glass fill, darker along its top edge and lit along its
                    // bottom, as a cut in the glass catches the light.
                    paint.setColor(light ? 0x1F000000 : 0x2EFFFFFF);
                    canvas.drawRoundRect(band, radius, radius, paint);
                    paint.setColor(light ? 0x33000000 : 0x59000000);
                    canvas.drawRect(band.left + radius, band.top, band.right - radius,
                            band.top + hair, paint);
                    paint.setColor(light ? 0x80FFFFFF : 0x4DFFFFFF);
                    canvas.drawRect(band.left + radius, band.bottom - hair, band.right - radius,
                            band.bottom, paint);
                    break;
                case BUFFERED:
                    paint.setColor(light ? 0x33000000 : 0x4DFFFFFF);
                    canvas.drawRoundRect(band, radius, radius, paint);
                    break;
                default:
                    // The played part glows a little beyond itself, then is filled bright.
                    paint.setColor(accent != 0 ? (accent & 0x00FFFFFF) | 0x40000000
                            : light ? 0x1A000000 : 0x33FFFFFF);
                    band.inset(0, -radius);
                    canvas.drawRoundRect(band, radius * 2, radius * 2, paint);
                    band.inset(0, radius);
                    if (accent != 0) {
                        paint.setColor(accent);
                        canvas.drawRoundRect(band, radius, radius, paint);
                        break;
                    }
                    // Opaque again: a shader is drawn at the paint's own alpha.
                    paint.setColor(0xFF000000);
                    paint.setShader(light
                            ? new LinearGradient(0, band.top, 0, band.bottom,
                                    0xFF3A3940, 0xFF1C1B1F, Shader.TileMode.CLAMP)
                            : new LinearGradient(0, band.top, 0, band.bottom,
                                    0xFFFFFFFF, 0xFFE3E8F0, Shader.TileMode.CLAMP));
                    canvas.drawRoundRect(band, radius, radius, paint);
                    break;
            }
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** The knob: a bead of glass with a fine bright edge and a soft shadow, and no reflection. */
    static final class Bead extends Drawable {
        private final int size;
        private final float density;
        private final boolean light;
        private final int accent;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        Bead(float density, boolean light, int accent) {
            this.density = density;
            this.light = light;
            this.accent = accent;
            this.size = Math.round(18 * density);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }

        @Override
        public void draw(@NonNull Canvas canvas) {
            Rect bounds = getBounds();
            float cx = bounds.exactCenterX();
            float cy = bounds.exactCenterY();
            float radius = Math.min(bounds.width(), bounds.height()) / 2f - density;
            paint.setShader(null);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0x40000000);
            canvas.drawCircle(cx, cy + density * 0.75f, radius + density * 0.5f, paint);
            if (accent != 0) {
                // Over the video, the highlight color with a white edge, as the played part is.
                paint.setColor(accent);
                canvas.drawCircle(cx, cy, radius, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1f, density * 1.5f));
                paint.setColor(0xF2FFFFFF);
                canvas.drawCircle(cx, cy, radius - density * 0.75f, paint);
                return;
            }
            // Opaque again: a shader is drawn at the paint's own alpha.
            paint.setColor(0xFF000000);
            paint.setShader(new RadialGradient(cx, cy, radius,
                    new int[] {0xFFFFFFFF, 0xF2F4F7FB, 0xE0DCE2EA},
                    new float[] {0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(cx, cy, radius, paint);
            paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, density * 0.75f));
            // On light glass a white bead needs a dark rim to be seen at all.
            paint.setColor(light ? 0x47000000 : 0xB3FFFFFF);
            canvas.drawCircle(cx, cy, radius - density * 0.4f, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
