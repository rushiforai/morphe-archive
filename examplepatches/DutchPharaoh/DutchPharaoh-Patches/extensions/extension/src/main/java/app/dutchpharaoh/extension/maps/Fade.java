package app.dutchpharaoh.extension.maps;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.PixelCopy;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

/**
 * Hides how Maps' renderer goes from flat to globe or back: it loads everything anew, and meanwhile draws the
 * old map with the zoom of the new one, so at the wrong size. A picture of the map from just before stays on
 * top until that is over, moves along with the camera, and fades away.
 *
 * One per map. Maps moves the camera on the renderer's own thread, views are for the main thread.
 */
final class Fade {
    private static final int IDLE = 0, COPYING = 1, READY = 2;
    /** In milliseconds. Without a picture on screen after PATIENCE, the map changes without one. */
    static final long PATIENCE = 300, STAY = 420, GO = 280;

    private final Handler main = new Handler(Looper.getMainLooper());
    /** These three: only while holding the lock on this. */
    private int state = IDLE;
    private long since;
    private int round;
    /** {latitude, longitude, bearing, tilt, zoom}. */
    private volatile double[] camera;
    /** Main thread only. */
    private Picture shown;

    /** Any thread. Which mode to use now, when the map is in one and should go to the other. */
    synchronized int next(View map, double[] camera, int current, int wanted) {
        this.camera = camera;
        if (wanted == current) {
            if (state == READY) state = IDLE;
            return current;
        }
        long now = SystemClock.uptimeMillis();
        if (state == IDLE) {
            if (!copy(map, camera, ++round)) return wanted;
            state = COPYING;
            since = now;
            return current;
        }
        if (state == COPYING && now - since <= PATIENCE) return current;
        // A picture that is still to come is too late, which its round tells.
        state = IDLE;
        return wanted;
    }

    private boolean copy(View map, double[] camera, int round) {
        try {
            int width = map.getWidth(), height = map.getHeight();
            if (!(map instanceof SurfaceView) || width <= 0 || height <= 0 || !map.isShown()) return false;
            if (!((SurfaceView) map).getHolder().getSurface().isValid()) return false;
            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            bitmap.setDensity(Bitmap.DENSITY_NONE);
            PixelCopy.request((SurfaceView) map, bitmap,
                    result -> copied(map, camera, result == PixelCopy.SUCCESS ? bitmap : null, round), main);
            return true;
        } catch (Throwable t) {
            Log.w("MapsGlobe", "picture of the map", t);
            return false;
        }
    }

    private synchronized boolean waiting(int round) {
        return state == COPYING && this.round == round;
    }

    private void copied(View map, double[] from, Bitmap bitmap, int round) {
        try {
            if (!waiting(round)) return;
            ViewParent parent = map.getParent();
            if (bitmap == null || !(parent instanceof ViewGroup)) {
                ready(round);
                return;
            }
            remove(shown);
            shown = new Picture(map.getContext(), bitmap, from, map.getResources().getDisplayMetrics().density, round);
            ((ViewGroup) parent).addView(shown, ((ViewGroup) parent).indexOfChild(map) + 1, map.getLayoutParams());
        } catch (Throwable t) {
            Log.w("MapsGlobe", "fade", t);
            ready(round);
        }
    }

    /** The picture is on screen, or there will be none: the next camera change may change the mode. */
    void ready(int round) {
        synchronized (this) {
            if (!waiting(round)) return;
            state = READY;
        }
        // The camera may stand still by now, and then nothing else would.
        main.postDelayed(() -> {
            synchronized (this) {
                if (state != READY || this.round != round) return;
            }
            Globe.refresh();
        }, 50);
    }

    private void remove(Picture picture) {
        if (picture == null) return;
        if (picture == shown) shown = null;
        if (picture.getParent() instanceof ViewGroup) ((ViewGroup) picture.getParent()).removeView(picture);
    }

    /**
     * Where a picture taken with one camera belongs with another: {right, down, clockwise degrees, scale}.
     * The globe is as large as the flat map where they change places, so this fits both.
     */
    static double[] place(double[] from, double[] to, double density) {
        double world = 256 * Math.pow(2, to[4]) * density;
        double east = (from[1] - to[1]) / 360;
        east = (east - Math.rint(east)) * world;
        double north = (mercator(from[0]) - mercator(to[0])) * world;
        double turn = Math.toRadians(to[2]);
        return new double[] {
                east * Math.cos(turn) - north * Math.sin(turn),
                -east * Math.sin(turn) - north * Math.cos(turn),
                from[2] - to[2],
                Math.pow(2, to[4] - from[4])};
    }

    private static double mercator(double latitude) {
        double lat = Math.toRadians(Math.max(-85, Math.min(85, latitude)));
        return Math.log(Math.tan(Math.PI / 4 + lat / 2)) / (2 * Math.PI);
    }

    final class Picture extends View {
        private final Bitmap bitmap;
        private final double[] from;
        private final double density;
        private final int round;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        private long start;
        private int drawn;
        private boolean over;
        private long hurry;

        Picture(Context context, Bitmap bitmap, double[] from, double density, int round) {
            super(context);
            this.bitmap = bitmap;
            this.from = from;
            this.density = density;
            this.round = round;
            // Zooming out makes the picture smaller than the screen. Mirrored, it goes on past its
            // edges, so that these don't show as a rectangle over the new map.
            paint.setShader(new BitmapShader(bitmap, Shader.TileMode.MIRROR, Shader.TileMode.MIRROR));
            setClickable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            long now = SystemClock.uptimeMillis();
            // By the third time, the first has surely reached the screen.
            if (++drawn == 3) {
                start = now;
                ready(round);
            }
            double[] place = place(from, camera, density);
            hurry = Math.max(hurry, hurry(place[3]));
            double left = drawn < 3 ? 1 : strength(now - start + hurry);
            if (left <= 0) {
                if (!over) post(() -> remove(this));
                over = true;
                return;
            }
            paint.setAlpha((int) Math.round(255 * left));
            canvas.save();
            canvas.translate((float) (getWidth() / 2.0 + place[0]), (float) (getHeight() / 2.0 + place[1]));
            canvas.rotate((float) place[2]);
            canvas.scale((float) place[3], (float) place[3]);
            canvas.translate(-bitmap.getWidth() / 2f, -bitmap.getHeight() / 2f);
            // Far enough to cover the view however the picture is turned, moved and scaled.
            float reach = (float) ((getWidth() + getHeight() + Math.abs(place[0]) + Math.abs(place[1])) / place[3]);
            canvas.drawRect(-reach, -reach, reach + bitmap.getWidth(), reach + bitmap.getHeight(), paint);
            canvas.restore();
            postInvalidateOnAnimation();
        }
    }

    /** Zoomed out far, much of what shows is mirrored: go sooner then. In milliseconds, for a scale. */
    static long hurry(double scale) {
        return Math.round(Math.max(0, Math.min(STAY / 2.0, (0.88 - scale) * 1500)));
    }

    /** How much of the picture is left after some time: 1 is all of it. */
    static double strength(long after) {
        double t = Math.max(0, Math.min(1, (after - STAY) / (double) GO));
        return 1 - t * t * (3 - 2 * t);
    }
}
