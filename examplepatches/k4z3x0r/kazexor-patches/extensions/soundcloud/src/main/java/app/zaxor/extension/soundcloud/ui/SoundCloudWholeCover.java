// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/ui/SoundCloudWholeCover.java
// Java / Android API 26+ / Full rounded square cover art with blurred color backdrop in player
// Derived from Allvoid/arsound (GPL-3.0).

package app.zaxor.extension.soundcloud.ui;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Rect;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.extension.soundcloud.SoundCloudLogger;
import app.zaxor.extension.soundcloud.SoundCloudSettings;

@SuppressWarnings("unused")
public final class SoundCloudWholeCover {

    private static final float SIDE_DP = 24f;
    private static final float GAP_DP = 16f;
    private static final float CORNER_DP = 12f;
    private static final float MIN_SIDE_DP = 160f;
    static final int BACKDROP_SIDE = 24;
    static final int BLUR_RADIUS = 3;
    static final float DARKEN_KEEP = 0.52f;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService BG = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "zaxor-sc-cover-blur");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });

    private static int holderId = -1, imageId, overlayId, headerId, timestampId;

    private SoundCloudWholeCover() {
    }

    public static boolean skipSlide(View artwork) {
        try {
            if (!SoundCloudSettings.isActive("whole_cover_player") || !(artwork instanceof FrameLayout)) {
                return false;
            }
            loadIds(artwork.getContext());
            if (holderId == 0) return false;
            Page page = (Page) artwork.getTag(holderId);
            if (page == null) {
                page = Page.create((FrameLayout) artwork);
                if (page == null) return false;
                artwork.setTag(holderId, page);
            }
            page.place();
            return true;
        } catch (Throwable t) {
            SoundCloudLogger.warn("WholeCover.skipSlide failed", t);
            return false;
        }
    }

    private static volatile java.lang.reflect.Field widthListenerField;
    private static volatile boolean widthListenerFieldResolved;

    public static void onArtworkSized(View artwork) {
        if (artwork == null) return;
        try {
            java.lang.reflect.Field field = widthListenerField;
            if (!widthListenerFieldResolved) {
                for (java.lang.reflect.Field f : artwork.getClass().getDeclaredFields()) {
                    if (f.getType().getName().endsWith("$OnWidthChangedListener")) {
                        f.setAccessible(true);
                        field = f;
                        widthListenerField = f;
                        break;
                    }
                }
                widthListenerFieldResolved = true;
            }
            Object listener = field != null ? field.get(artwork) : null;
            if (listener == null) {
                skipSlide(artwork);
            }
        } catch (Throwable t) {
            SoundCloudLogger.warn("WholeCover.onArtworkSized failed", t);
        }
    }

    public static void onArtworkSized(View artwork, Object listener) {
        if (listener == null) {
            skipSlide(artwork);
        }
    }

    private static void loadIds(Context ctx) {
        if (holderId >= 0 || ctx == null) return;
        String pkg = ctx.getPackageName();
        holderId = ctx.getResources().getIdentifier("artwork_holder", "id", pkg);
        imageId = ctx.getResources().getIdentifier("artwork_image_view", "id", pkg);
        overlayId = ctx.getResources().getIdentifier("artwork_overlay_image", "id", pkg);
        headerId = ctx.getResources().getIdentifier("track_page_header", "id", pkg);
        timestampId = ctx.getResources().getIdentifier("timestamp_holder", "id", pkg);
    }

    private static int dp(Context ctx, float value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    public static int[] blurAndDarken(int[] pixels, int side) {
        int[] spare = new int[pixels.length];
        for (int pass = 0; pass < 2; pass++) {
            boxBlur(pixels, spare, side, true);
            boxBlur(spare, pixels, side, false);
        }
        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            int r = Math.round(((p >> 16) & 0xFF) * DARKEN_KEEP);
            int g = Math.round(((p >> 8) & 0xFF) * DARKEN_KEEP);
            int b = Math.round((p & 0xFF) * DARKEN_KEEP);
            pixels[i] = 0xFF000000 | (r << 16) | (g << 8) | b;
        }
        return pixels;
    }

    private static void boxBlur(int[] from, int[] to, int side, boolean across) {
        int span = 2 * BLUR_RADIUS + 1;
        for (int line = 0; line < side; line++) {
            for (int at = 0; at < side; at++) {
                int r = 0, g = 0, b = 0;
                for (int k = -BLUR_RADIUS; k <= BLUR_RADIUS; k++) {
                    int along = Math.min(side - 1, Math.max(0, at + k));
                    int p = from[across ? line * side + along : along * side + line];
                    r += (p >> 16) & 0xFF;
                    g += (p >> 8) & 0xFF;
                    b += p & 0xFF;
                }
                to[across ? line * side + at : at * side + line] =
                        0xFF000000 | ((r / span) << 16) | ((g / span) << 8) | (b / span);
            }
        }
    }

    private static final class Page implements View.OnLayoutChangeListener,
            ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final FrameLayout artwork;
        private final View holder;
        private final ImageView image;
        private final ImageView overlay;
        private final ImageView backdrop;
        private WeakReference<Drawable> source = new WeakReference<>(null);
        private int generation;
        private boolean predrawing;
        private boolean layoutListening;
        private boolean placePosted;
        private final Runnable deferredPlace = new Runnable() {
            @Override
            public void run() {
                placePosted = false;
                try {
                    place();
                } catch (Throwable ignored) {
                }
            }
        };

        static Page create(FrameLayout artwork) {
            View holder = artwork.findViewById(holderId);
            View image = artwork.findViewById(imageId);
            View overlay = artwork.findViewById(overlayId);
            if (!(holder instanceof FrameLayout) || !(image instanceof ImageView)) return null;
            return new Page(artwork, holder, (ImageView) image, overlay instanceof ImageView ? (ImageView) overlay : null);
        }

        private Page(FrameLayout artwork, View holder, ImageView image, ImageView overlay) {
            this.artwork = artwork;
            this.holder = holder;
            this.image = image;
            this.overlay = overlay;
            this.backdrop = new ImageView(artwork.getContext());
            backdrop.setScaleType(ImageView.ScaleType.CENTER_CROP);
            backdrop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            artwork.addView(backdrop, 0, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            float corner = CORNER_DP * artwork.getResources().getDisplayMetrics().density;
            ViewOutlineProvider rounded = new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), corner);
                }
            };
            for (ImageView iv : covers()) {
                iv.setOutlineProvider(rounded);
                iv.setClipToOutline(true);
            }
            holder.setTranslationX(0);
            artwork.addOnAttachStateChangeListener(this);
            if (artwork.isAttachedToWindow()) onViewAttachedToWindow(artwork);
        }

        private ImageView[] covers() {
            return overlay == null ? new ImageView[]{image} : new ImageView[]{image, overlay};
        }

        void place() {
            if (artwork.isInLayout()) {
                schedulePlace();
                return;
            }
            int width = artwork.getWidth();
            if (width == 0 || artwork.getHeight() == 0 || !(artwork.getParent() instanceof ViewGroup)) return;
            ViewGroup page = (ViewGroup) artwork.getParent();
            Context ctx = artwork.getContext();
            int side = dp(ctx, SIDE_DP);
            int gap = dp(ctx, GAP_DP);

            View header = headerId != 0 ? page.findViewById(headerId) : null;
            int top = header != null && header.getVisibility() != View.GONE && header.getHeight() > 0
                    ? topIn(page, header) + header.getHeight() + gap
                    : artwork.getTop() + dp(ctx, 160);
            View timestamp = timestampId != 0 ? page.findViewById(timestampId) : null;
            int bottom = timestamp != null && timestamp.getHeight() > 0
                    ? topIn(page, timestamp)
                    : artwork.getBottom() - dp(ctx, 120);
            bottom -= gap;

            int size = Math.min(width - 2 * side, bottom - top);
            if (size < dp(ctx, MIN_SIDE_DP)) size = width - 2 * side;
            if (size <= 0) return;
            int left = (width - size) / 2;
            int y = Math.max(0, top + Math.max(0, bottom - top - size) / 2 - artwork.getTop());

            holder.setTranslationX(0);
            for (ImageView iv : covers()) {
                ViewGroup.LayoutParams lp = iv.getLayoutParams();
                if (!(lp instanceof FrameLayout.LayoutParams)) continue;
                FrameLayout.LayoutParams flp = (FrameLayout.LayoutParams) lp;
                if (flp.width == size && flp.height == size && flp.leftMargin == left && flp.topMargin == y) continue;
                flp.width = size;
                flp.height = size;
                flp.gravity = Gravity.TOP | Gravity.START;
                flp.leftMargin = left;
                flp.topMargin = y;
                flp.rightMargin = 0;
                flp.bottomMargin = 0;
                iv.setLayoutParams(flp);
            }
        }

        private static int topIn(ViewGroup page, View view) {
            Rect r = new Rect(0, 0, view.getWidth(), view.getHeight());
            try {
                page.offsetDescendantRectToMyCoords(view, r);
            } catch (IllegalArgumentException ignored) {
                return view.getTop();
            }
            return r.top;
        }

        private void schedulePlace() {
            if (placePosted) return;
            placePosted = true;
            artwork.post(deferredPlace);
        }

        @Override
        public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
            schedulePlace();
        }

        @Override
        public void onViewAttachedToWindow(View v) {
            if (!layoutListening && artwork.getParent() instanceof View) {
                ((View) artwork.getParent()).addOnLayoutChangeListener(this);
                layoutListening = true;
            }
            ViewTreeObserver vto = artwork.getViewTreeObserver();
            if (!predrawing && vto.isAlive()) {
                vto.addOnPreDrawListener(this);
                predrawing = true;
            }
        }

        @Override
        public void onViewDetachedFromWindow(View v) {
            if (layoutListening && artwork.getParent() instanceof View) {
                ((View) artwork.getParent()).removeOnLayoutChangeListener(this);
                layoutListening = false;
            }
            if (placePosted) {
                artwork.removeCallbacks(deferredPlace);
                placePosted = false;
            }
            if (predrawing) {
                ViewTreeObserver vto = artwork.getViewTreeObserver();
                if (vto.isAlive()) vto.removeOnPreDrawListener(this);
                predrawing = false;
            }
        }

        @Override
        public boolean onPreDraw() {
            try {
                Drawable cover = currentDrawable();
                if (cover != source.get()) {
                    source = new WeakReference<>(cover);
                    buildBackdrop(cover);
                }
            } catch (Throwable ignored) {
            }
            return true;
        }

        private Drawable currentDrawable() {
            Drawable d = overlay != null && overlay.getDrawable() != null ? overlay.getDrawable() : image.getDrawable();
            while (d instanceof LayerDrawable) {
                LayerDrawable ld = (LayerDrawable) d;
                if (ld.getNumberOfLayers() == 0) return null;
                d = ld.getDrawable(ld.getNumberOfLayers() - 1);
            }
            return d;
        }

        private void buildBackdrop(Drawable cover) {
            final int mine = ++generation;
            if (cover == null) {
                backdrop.setImageDrawable(null);
                return;
            }
            Bitmap bmp = cover instanceof BitmapDrawable ? ((BitmapDrawable) cover).getBitmap() : null;
            if (bmp != null && !bmp.isRecycled()) {
                BG.execute(() -> {
                    Bitmap small = shrinkAndProcess(bmp);
                    MAIN.post(() -> {
                        if (mine == generation && small != null) backdrop.setImageBitmap(small);
                    });
                });
            }
        }

        private static Bitmap shrinkAndProcess(Bitmap bitmap) {
            try {
                Bitmap readable = bitmap;
                if (Build.VERSION.SDK_INT >= 26 && bitmap.getConfig() == Bitmap.Config.HARDWARE) {
                    readable = bitmap.copy(Bitmap.Config.ARGB_8888, false);
                    if (readable == null) return null;
                }
                int mid = Math.max(BACKDROP_SIDE, Math.min(readable.getWidth(), BACKDROP_SIDE * 4));
                Bitmap step = Bitmap.createScaledBitmap(readable, mid, mid, true);
                Bitmap small = Bitmap.createScaledBitmap(step, BACKDROP_SIDE, BACKDROP_SIDE, true);
                if (step != readable && step != small) step.recycle();
                if (readable != bitmap && readable != small) readable.recycle();
                if (small == bitmap || !small.isMutable()) {
                    Bitmap mut = small.copy(Bitmap.Config.ARGB_8888, true);
                    if (small != bitmap) small.recycle();
                    small = mut;
                    if (small == null) return null;
                }
                int[] pixels = new int[BACKDROP_SIDE * BACKDROP_SIDE];
                small.getPixels(pixels, 0, BACKDROP_SIDE, 0, 0, BACKDROP_SIDE, BACKDROP_SIDE);
                small.setPixels(blurAndDarken(pixels, BACKDROP_SIDE), 0, BACKDROP_SIDE, 0, 0, BACKDROP_SIDE, BACKDROP_SIDE);
                return small;
            } catch (Throwable ignored) {
                return null;
            }
        }
    }
}
