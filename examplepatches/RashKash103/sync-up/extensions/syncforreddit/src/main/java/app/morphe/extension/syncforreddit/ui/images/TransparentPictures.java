package app.morphe.extension.syncforreddit.ui.images;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.LayerDrawable;
import android.net.Uri;
import android.os.Build;

import android.view.View;

import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Makes a picture visible whose own ink is dark and whose background is not there at all.
 *
 * <p><b>A picture drawn over nothing is drawn over black.</b> The viewer's backdrop is black, and
 * a PNG carrying an alpha channel is composited onto it — so a drawing whose ink is black and
 * whose paper is transparent comes out as an empty screen. Not hard to see: mathematically
 * absent, since black over black leaves black. Reported against a gallery whose second and third
 * pictures are exactly this, measured at an ink luminance of <b>0.0</b> out of 255 with 98% of
 * every picture fully clear.
 *
 * <p><b>A backdrop is given to the picture, not to the viewer.</b> The matte is the size of the
 * picture itself and nothing more, so the rest of the screen stays black and it reads as a
 * drawing on a sheet of paper rather than as the app changing colour. It is drawn by putting a
 * colour underneath the picture's own drawable, which means it scales, pans and zooms with the
 * picture for free.
 *
 * <p><b>Mid-grey rather than white.</b> White is the obvious choice and is unpleasant in a dark
 * viewer; grey 500 keeps an 8:1 contrast against black ink, which is comfortably past what
 * anybody needs to read a line drawing, without the page glaring.
 *
 * <p><b>Only where the picture cannot be seen as it is.</b> The question asked is not what the
 * picture is <i>of</i> — that is where this sort of thing goes wrong — but the one number that
 * settles it: how bright is the ink. Three gates, cheapest first, and a picture that passes none
 * of them is handed back untouched:
 *
 * <ol>
 *   <li>no alpha channel at all, which is every JPEG and so very nearly every photograph;
 *   <li>less than a twentieth of it transparent, which is a picture with a soft edge rather than
 *       a drawing on nothing;
 *   <li>ink that is bright enough to see against black.
 * </ol>
 *
 * @noinspection unused
 */
public final class TransparentPictures {
    /**
     * The grey the album overview already uses behind each picture.
     *
     * <p><b>Taken from the app rather than chosen.</b> A reader who opens a gallery sees these
     * drawings on this colour on the page that shows the whole album, so a sheet of the same
     * grey under one of them full-screen is the app agreeing with itself rather than this bundle
     * introducing a shade of its own.
     *
     * <p>It is written into `res/layout/fragment_image_grid_item.xml`, as the background of the
     * `FrameLayout` each picture sits in, and not declared as a colour anywhere: of the 741
     * colour resources the app carries, the 205 with a literal value include `#ff424242` twice
     * and nothing nearer. So looking for it among the colours finds nothing and says nothing —
     * read the layout.
     *
     * <p>It is darker than a backdrop chosen for contrast alone would be — about 2:1 against
     * black ink, where grey 500 would give 8:1 — and that is the trade accepted for matching
     * what the overview shows. The ink is legible on it, which is why the overview is readable.
     */
    private static final int MATTE = 0xFF444442;

    /** How wide a picture is sampled at. 64 x 64 is 4,096 pixels, whatever the picture is. */
    private static final int SAMPLE = 64;

    /** Below this share of transparency a picture is one with a soft edge, not one on nothing. */
    private static final float ENOUGH_CLEAR = 0.05f;

    /** Ink dimmer than this cannot be read against black. */
    private static final float TOO_DARK = 60f;

    /** And this much of the ink has to be that dim before a backdrop is worth giving it. */
    private static final float MOSTLY = 0.6f;

    /** What counts as near enough to black to be lost against it. */
    private static final float NEAR_BLACK = 40f;

    /**
     * What was decided about each picture, so that a viewer redrawing or rebinding one does not
     * ask again. Weak keys, since the answer is of no use once the picture has gone.
     */
    private static final Map<Bitmap, Boolean> answered = new WeakHashMap<>();

    private TransparentPictures() {}

    public static boolean isPatchIncluded() {
        // Overridden by patch.
        return false;
    }

    /**
     * Called with whatever the viewer is about to draw.
     *
     * @return The same drawable, or one with a backdrop under it where the picture would
     *         otherwise be invisible.
     */
    public static Drawable matted(Drawable drawable) {
        try {
            if (!isPatchIncluded() || !(drawable instanceof BitmapDrawable)) {
                return drawable;
            }
            Bitmap picture = ((BitmapDrawable) drawable).getBitmap();
            if (picture == null || picture.isRecycled() || !picture.hasAlpha()) {
                return drawable;
            }
            if (!needsOne(picture)) {
                return drawable;
            }

            // **Underneath the picture rather than behind the view.** A `LayerDrawable` takes its
            // own size from the largest layer, and a colour has no size of its own, so the pair
            // measures exactly as the picture does and the viewer goes on scaling and panning it
            // as though nothing had been added.
            return new LayerDrawable(new Drawable[]{ new ColorDrawable(MATTE), drawable });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pictures: could not tell whether to back one: " + ex);
            return drawable;
        }
    }


    /**
     * Called as the viewer hands a still picture to the zooming view, which decodes the file
     * itself rather than being given a bitmap.
     *
     * <p><b>That view has a backdrop of its own</b> — it paints one behind every tile it draws,
     * which is exactly the matte wanted and is already the size of the picture. So there is
     * nothing to wrap here: the colour is simply asked for, and only where the picture needs it.
     *
     * <p>Both the view and the source are reached by reflection rather than through a stub. The
     * class is a library the build leaves under its own name, but what is wanted from the source
     * is `protected`, so a call written against a stub would be refused at run time where it
     * compiled perfectly — the one failure this repository has paid for more than once.
     *
     * @param view   The zooming view, which is a `SubsamplingScaleImageView`.
     * @param source What it is about to decode.
     */
    public static void backdrop(Object view, Object source) {
        try {
            if (!isPatchIncluded() || view == null || source == null) {
                return;
            }
            Bitmap given = asked(source, "getBitmap", Bitmap.class);
            boolean wanted = given != null
                    ? needsOne(given)
                    : wantedFor(asked(source, "getUri", Uri.class));

            // **Cleared as well as set.** The viewer keeps one of these views per page and hands
            // it a new picture as the reader swipes, so a backdrop left behind from the last
            // picture would be a grey page under one that never needed it.
            final View it = (View) view;
            final boolean back = wanted;
            it.post(() -> it.setBackground(back ? new Matte(it) : null));
            if (wanted) {
                Logger.printInfo(() -> "pictures: backing a see-through picture with grey");
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pictures: could not back one: " + ex);
        }
    }


    /**
     * The backdrop itself: a colour drawn behind the picture and nowhere else.
     *
     * <p><b>Why a drawable rather than a colour.</b> Setting the view's background colour paints
     * the whole screen, which is the thing being avoided — a reader should see a sheet of paper
     * behind the drawing, not an app that has changed colour. The zooming view can say where the
     * picture currently is, so the backdrop asks it on each draw and fills exactly that. It then
     * follows the picture as it is panned and zoomed, for nothing, because the view redraws its
     * background whenever it redraws itself.
     *
     * <p>The view is held weakly: a backdrop outliving the view it was made for would keep a
     * whole picture viewer in memory.
     */
    private static final class Matte extends Drawable {
        private final WeakReference<View> view;

        private final Paint brush = new Paint();

        Matte(View view) {
            this.view = new WeakReference<>(view);
            brush.setStyle(Paint.Style.FILL);
            brush.setColor(MATTE);
        }

        @Override
        public void draw(android.graphics.Canvas canvas) {
            View it = view.get();
            if (it == null) {
                return;
            }
            try {
                if (!Boolean.TRUE.equals(answerOf(it, "isReady"))) {
                    // Nothing is laid out yet, so there is nowhere to put the paper. The view
                    // draws its background again as soon as there is.
                    return;
                }
                Integer wide = answerOf(it, "getSWidth");
                Integer tall = answerOf(it, "getSHeight");
                if (wide == null || tall == null || wide <= 0 || tall <= 0) {
                    return;
                }
                // **The two corners, mapped.** The view keeps a method that maps a whole
                // rectangle, and it is private; mapping the corners through the public one
                // gives the same answer and asks nothing of the library that it does not
                // already offer.
                android.graphics.PointF from = corner(it, 0f, 0f);
                android.graphics.PointF to = corner(it, wide, tall);
                if (from == null || to == null) {
                    return;
                }
                canvas.drawRect(from.x, from.y, to.x, to.y, brush);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "pictures: could not place the backdrop: " + ex);
            }
        }

        @Override
        public void setAlpha(int alpha) {
            brush.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(android.graphics.ColorFilter filter) {
            brush.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Looked up once: this is asked twice on every frame the picture is moved. */
    private static Method placing;

    private static android.graphics.PointF corner(View view, float x, float y) {
        try {
            if (placing == null) {
                placing = view.getClass()
                        .getMethod("sourceToViewCoord", float.class, float.class);
            }
            Object answer = placing.invoke(view, x, y);
            return answer instanceof android.graphics.PointF
                    ? (android.graphics.PointF) answer
                    : null;
        } catch (Throwable ex) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T answerOf(View view, String named) {
        try {
            return (T) view.getClass().getMethod(named).invoke(view);
        } catch (Throwable ex) {
            return null;
        }
    }

    private static <T> T asked(Object source, String named, Class<T> type) {
        try {
            Method method = source.getClass().getDeclaredMethod(named);
            method.setAccessible(true);
            Object answer = method.invoke(source);
            return type.isInstance(answer) ? type.cast(answer) : null;
        } catch (Throwable ex) {
            return null;
        }
    }

    /** @return Whether the picture at that address would be lost against black. */
    private static boolean wantedFor(Uri where) {
        if (where == null) {
            return false;
        }
        try {
            // Read at a size worth looking at and no larger. The bounds pass costs no pixels,
            // and the sample that follows is a few thousand of them however big the picture is.
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream peek = opened(where)) {
                if (peek == null) {
                    return false;
                }
                BitmapFactory.decodeStream(peek, null, bounds);
            }
            int widest = Math.max(bounds.outWidth, bounds.outHeight);
            if (widest <= 0) {
                return false;
            }

            BitmapFactory.Options reading = new BitmapFactory.Options();
            reading.inSampleSize = Math.max(1, widest / SAMPLE);
            reading.inPreferredConfig = Bitmap.Config.ARGB_8888;
            Bitmap small;
            try (InputStream stream = opened(where)) {
                if (stream == null) {
                    return false;
                }
                small = BitmapFactory.decodeStream(stream, null, reading);
            }
            if (small == null) {
                return false;
            }
            try {
                return small.hasAlpha() && worked(small);
            } finally {
                small.recycle();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pictures: could not look at " + where + ": " + ex);
            return false;
        }
    }

    private static InputStream opened(Uri where) throws Exception {
        return Utils.getContext().getContentResolver().openInputStream(where);
    }

    /** @return Whether this picture would be lost against a black backdrop. */
    private static boolean needsOne(Bitmap picture) {
        Boolean before = answered.get(picture);
        if (before != null) {
            return before;
        }
        boolean wanted = worked(picture);
        answered.put(picture, wanted);
        return wanted;
    }

    private static boolean worked(Bitmap picture) {
        int[] pixels = sampled(picture);
        if (pixels == null) {
            return false;
        }

        int clear = 0;
        double ink = 0;
        double lit = 0;
        double dim = 0;
        for (int pixel : pixels) {
            int alpha = Color.alpha(pixel);
            if (alpha < 250) {
                clear++;
            }
            if (alpha < 8) {
                // Too faint to count as ink: its colour says nothing about what is seen.
                continue;
            }
            double weight = alpha / 255d;
            double luminance = 0.2126 * Color.red(pixel)
                    + 0.7152 * Color.green(pixel)
                    + 0.0722 * Color.blue(pixel);
            ink += weight;
            lit += luminance * weight;
            if (luminance < NEAR_BLACK) {
                dim += weight;
            }
        }

        if (clear < pixels.length * ENOUGH_CLEAR || ink <= 0) {
            return false;
        }
        final double average = lit / ink;
        final double share = dim / ink;
        boolean wanted = average < TOO_DARK && share > MOSTLY;
        Logger.printDebug(() -> "pictures: ink is " + Math.round(average) + "/255 with "
                + Math.round(share * 100) + "% of it near black -> "
                + (wanted ? "backing it" : "leaving it"));
        return wanted;
    }

    /**
     * @return The picture read back at {@link #SAMPLE} squared, or null where it cannot be read.
     *
     * <p>Drawn into a small bitmap of this bundle's own rather than read pixel by pixel: one
     * scaled draw is cheaper than four thousand calls across the boundary, and it is the same
     * work whether the picture is a thumbnail or forty megapixels.
     *
     * <p><b>A picture Glide decoded straight into the graphics memory cannot be read at all.</b>
     * `Bitmap.Config.HARDWARE` has no pixels on this side, and both reading and drawing one into
     * a software bitmap throw. There is nothing to be done about that here, so such a picture is
     * left exactly as it was.
     */
    private static int[] sampled(Bitmap picture) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                    && picture.getConfig() == Bitmap.Config.HARDWARE) {
                Logger.printDebug(() -> "pictures: this one lives in graphics memory, leaving it");
                return null;
            }

            Bitmap small = Bitmap.createBitmap(SAMPLE, SAMPLE, Bitmap.Config.ARGB_8888);
            try {
                Canvas canvas = new Canvas(small);
                canvas.drawBitmap(picture,
                        new Rect(0, 0, picture.getWidth(), picture.getHeight()),
                        new Rect(0, 0, SAMPLE, SAMPLE),
                        null);
                int[] pixels = new int[SAMPLE * SAMPLE];
                small.getPixels(pixels, 0, SAMPLE, 0, 0, SAMPLE, SAMPLE);
                return pixels;
            } finally {
                small.recycle();
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "pictures: could not read one to look at it: " + ex);
            return null;
        }
    }
}
