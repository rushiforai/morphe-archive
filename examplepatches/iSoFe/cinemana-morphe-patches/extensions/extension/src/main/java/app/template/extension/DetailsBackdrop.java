package app.template.extension;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;

/**
 * Details page, tablet landscape: the cinematic picture sits behind the whole page instead of inside the 60% top bar.
 * It starts at the top, keeps its own proportions (nothing is cut), ends in a soft fade at the bottom and gets a dark
 * side on the right, where the texts and buttons are. It moves up with the content when the page is scrolled.
 * Any failure returns false and the older hero code runs, so the page stays as the app draws it.
 */
final class DetailsBackdrop {

    private static final String LAYER_TAG = "tmdbhero-layer";
    private static final long FADE_MS = 700L;
    /** Share of the picture's height used by the soft ending at the bottom. */
    private static final float BOTTOM_FADE = 0.40f;
    /** Share of the width, counted from the right edge, used by the dark side. */
    private static final float SIDE_SHARE = 0.62f;

    private DetailsBackdrop() {
    }

    /** True when this class handled the page (the older code must not run), false to let the older code run. */
    static boolean apply(View root, TmdbImages.Media media) {
        try {
            View found = byName(root, "video_info_root");
            if (!(found instanceof ViewGroup)) return false;
            ViewGroup coordinator = (ViewGroup) found;
            Context context = root.getContext();
            Layer layer = findLayer(coordinator);
            // Reserve the same hero before media metadata exists, without fetching an invalid ID.
            if (media == null && layer != null) return true;
            String identity = media == null ? "" : media.key + "|" + media.imdb;
            if (layer != null && identity.equals(layer.imdb)) {
                if (layer.retryAt > 0 && System.currentTimeMillis() >= layer.retryAt) {
                    layer.retryAt = 0;
                    fetch(context.getApplicationContext(), media, identity, layer, layer.generation, 0);
                }
                return true;
            }
            if (layer == null) {
                layer = new Layer(context);
                layer.coordinator = coordinator;
                layer.base = coordinator.getPaddingTop();
                coordinator.addView(layer, 0,
                        new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0));
            }
            ArtworkQueue81.cancel(layer.artworkTask);
            layer.release();
            layer.imdb = identity;
            layer.media = media;
            layer.retryAt = 0;
            layer.image.animate().cancel();
            layer.image.setAlpha(1f);
            layer.image.setImageDrawable(null);
            layer.image.setBackgroundColor(Appearance85.color(0xFF14242E,Appearance85.PANEL));
            layer.scroll = byName(coordinator, "root_scroll_view");
            layer.appbar = byName(coordinator, "video_info_appbar");
            size(layer);
            layer.setVisibility(View.VISIBLE);
            layer.setAlpha(1f);
            layer.generation = new Object();
            if (media != null) fetch(context.getApplicationContext(), media, identity, layer, layer.generation, 0);
            return true;
        } catch (Throwable t) {
            try {
                DebugLog.log(root.getContext(), "DetailsBackdrop apply: " + t);
            } catch (Throwable ignored) {
            }
            return false;
        }
    }

    private static Layer findLayer(ViewGroup coordinator) {
        for (int i = 0; i < coordinator.getChildCount(); i++) {
            View child = coordinator.getChildAt(i);
            if (child instanceof Layer && LAYER_TAG.equals(child.getTag())) return (Layer) child;
        }
        return null;
    }

    private static void fetch(final Context app, final TmdbImages.Media media, final String identity, final Layer layer, final Object generation, final int attempt) {
        long started=android.os.SystemClock.elapsedRealtime();
        layer.artworkTask=TmdbImages.hero(new Runnable() {
            @Override public void run() {
                TmdbImages.Artwork result = new TmdbImages.Artwork(null,true);
                try { result = TmdbImages.heroImage(app, media); }
                catch (Throwable t) { TmdbImages.log(app, "backdrop: " + t.getClass().getSimpleName()); }
                final Bitmap bitmap = result.bitmap;
                final boolean retry = result.retry;
                layer.post(new Runnable() {
                    @Override public void run() {
                        if (generation!=layer.generation || !identity.equals(layer.imdb)) return;
                        layer.artworkTask=null;
                        if (bitmap != null) {show(layer, bitmap); CrashLog.note("Stage81 displayed hero "+(android.os.SystemClock.elapsedRealtime()-started)+"ms");}
                        else if(layer.image.getDrawable()==null) {
                            // No perpetual loading state: keep the stable space and use the app's poster drawable if available.
                            View poster = byName(layer.coordinator, "video_info_poster");
                            if (poster instanceof ImageView && ((ImageView) poster).getDrawable() != null) {
                                android.graphics.drawable.Drawable d = ((ImageView) poster).getDrawable();
                                if (d.getConstantState() != null) layer.image.setImageDrawable(d.getConstantState().newDrawable());
                            }
                            layer.image.setBackgroundColor(DetailsHero.pageColor(layer.getContext()));
                            TmdbImages.log(layer.getContext(), "backdrop unavailable: " + media.title);
                        }
                        if(retry && attempt<2) {
                            layer.postDelayed(()->{
                                if(layer.isAttachedToWindow() && layer.generation==generation
                                        && identity.equals(layer.imdb))
                                    fetch(app,media,identity,layer,generation,attempt+1);
                            },attempt==0?2500L:6000L);
                        } else if(retry || bitmap==null) layer.retryAt=System.currentTimeMillis()+30000L;
                    }
                });
            }
        });
        if(layer.artworkTask==null){
            if(attempt<2)layer.postDelayed(()->{if(layer.isAttachedToWindow()&&layer.generation==generation)fetch(app,media,identity,layer,generation,attempt+1);},1200L);
            else layer.retryAt=System.currentTimeMillis()+30000L;
        }
    }

    private static void size(Layer layer) {
        Context context = layer.getContext();
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        int width = layer.coordinator.getWidth() > 0 ? layer.coordinator.getWidth() : metrics.widthPixels;
        int height = Math.min(metrics.heightPixels, Math.round(width * 9f / 16f));
        ViewGroup.LayoutParams own = layer.getLayoutParams();
        own.height = height;
        layer.setLayoutParams(own);
        ViewGroup.LayoutParams fadeParams = layer.fade.getLayoutParams();
        fadeParams.height = Math.round(height * BOTTOM_FADE);
        layer.fade.setLayoutParams(fadeParams);
        ViewGroup.LayoutParams sideParams = layer.scrim.getLayoutParams();
        sideParams.width = Math.round(width * SIDE_SHARE);
        layer.scrim.setLayoutParams(sideParams);
    }

    private static void show(Layer layer, Bitmap bitmap) {
        Context context = layer.getContext();
        size(layer);
        layer.image.setImageBitmap(bitmap);
        layer.image.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        layer.poster = byName(layer.coordinator, "video_info_poster");
        layer.posterFade = byName(layer.coordinator, "video_info_poster_fade_overlay");
        layer.appbar = byName(layer.coordinator, "video_info_appbar");
        layer.scroll = byName(layer.coordinator, "root_scroll_view");
        try {
            if (layer.appbar != null) {
                layer.appbar.setBackgroundColor(Color.TRANSPARENT);
                layer.appbar.setStateListAnimator(null);
                layer.appbar.setElevation(0f);
            }
        } catch (Throwable t) {
            DebugLog.log(context, "DetailsBackdrop appbar: " + t);
        }

        layer.setVisibility(View.VISIBLE);
        layer.image.setAlpha(0f);
        layer.image.animate().alpha(1f).setDuration(Appearance85.duration(FADE_MS)).start();
        if (layer.poster != null) {
            final Layer target = layer;
            layer.poster.animate().alpha(0f).setDuration(Appearance85.duration(FADE_MS)).withEndAction(new Runnable() {
                @Override
                public void run() {
                    target.hideOld = true;
                }
            }).start();
        } else {
            layer.hideOld = true;
        }
        if (layer.posterFade != null) layer.posterFade.setAlpha(0f);
    }

    private static View byName(View root, String name) {
        Context context = root.getContext();
        int id = context.getResources().getIdentifier(name, "id", context.getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    /** The picture with its two soft edges, a child of the page's root, behind the top bar and the content. */
    private static final class Layer extends FrameLayout {
        String imdb;
        long retryAt;
        Object generation;
        java.util.concurrent.Future<?> artworkTask;
        TmdbImages.Media media;
        boolean recoverOnAttach;
        ViewGroup coordinator;
        View appbar;
        View scroll;
        View poster;
        View posterFade;
        int base;
        boolean hideOld;
        // position of the page content when the page is at rest (not scrolled, top bar open)
        int rest;
        boolean restSet;
        boolean diffLogged;
        final ImageView image;
        final View fade;
        final View scrim;
        private int lastShift = Integer.MIN_VALUE;
        private ViewTreeObserver observer;

        private final ViewTreeObserver.OnPreDrawListener follower = new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                if (!VisibleWork96.visible(coordinator)) return true;
                try {
                    follow();
                } catch (Throwable ignored) {
                }
                return true;
            }
        };

        Layer(Context context) {
            super(context);
            setTag(LAYER_TAG);
            setVisibility(View.GONE);
            int page = (Theme87.light(Appearance85.get(Preferences84.Option.THEME))?0xff06151e:DetailsHero.pageColor(context)) & 0x00FFFFFF;

            image = new ImageView(context);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            addView(image, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Dark side on the right (absolute right, the page is right-to-left): strongest at the edge.
            scrim = new View(context);
            scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.RIGHT_LEFT,
                    new int[]{0xD9000000 | page, 0x80000000 | page, page}));
            addView(scrim, new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.RIGHT));

            // Soft ending: the picture melts into the page colour.
            fade = new View(context);
            fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{page, 0x66000000 | page, 0xCC000000 | page, 0xFF000000 | page}));
            addView(fade, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.BOTTOM));
        }

        /** Back to the app's own poster (another title, or a title without a picture). */
        void release() {
            hideOld = false;
            restSet = false;
            diffLogged = false;
            animate().cancel();
            setVisibility(View.GONE);
            if (poster != null) {
                poster.animate().cancel();
                poster.setAlpha(1f);
            }
            if (posterFade != null) posterFade.setAlpha(1f);
            imdb = null;
        }

        /** Moves with the content: the top bar's offset while it collapses, then the scroll position. */
        void follow() {
            if (hideOld) {
                if (poster != null && poster.getAlpha() != 0f) poster.setAlpha(0f);
                if (posterFade != null && posterFade.getAlpha() != 0f) posterFade.setAlpha(0f);
            }
            if (scroll != null && DetailsFrame.isFlat(scroll)) {
                // Stage 25: the page has no top area any more, the picture moves exactly with the scrolling.
                int flatShift = -scroll.getScrollY();
                if (flatShift != lastShift) {
                    lastShift = flatShift;
                    setTranslationY(flatShift);
                }
                return;
            }
            // Old rule: top bar offset and scroll position. The content does not follow it one to one
            // (overlap of 140dp that shrinks while the bar collapses, the app's own scroll interpolator).
            int barShift = 0;
            if (appbar != null) barShift += appbar.getTop() - base;
            if (scroll != null) barShift -= scroll.getScrollY();
            int shift = barShift;
            View content = (scroll instanceof ViewGroup && ((ViewGroup) scroll).getChildCount() > 0)
                    ? ((ViewGroup) scroll).getChildAt(0) : null;
            if (scroll != null && content != null && scroll.getHeight() > 0) {
                // New rule: follow the real position of the content (where the title column sits).
                int y = scroll.getTop() + content.getTop() - scroll.getScrollY();
                // At rest (not scrolled, top area open) the baseline follows the content, so layout changes after the
                // page opened (the top area is resized) never move the picture; once scrolling starts it stays frozen.
                if (scroll.getScrollY() == 0 && (appbar == null || appbar.getTop() == base)) {
                    rest = y;
                    restSet = true;
                }
                if (restSet) shift = y - rest;
            }
            if (shift != lastShift) {
                lastShift = shift;
                setTranslationY(shift);
            }
        }

        @Override
        protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            if(recoverOnAttach&&media!=null){recoverOnAttach=false;fetch(getContext().getApplicationContext(),media,imdb,this,generation,0);}
            try {
                observer = getViewTreeObserver();
                observer.addOnPreDrawListener(follower);
            } catch (Throwable ignored) {
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            recoverOnAttach=media!=null&&(artworkTask!=null||image.getDrawable()==null);
            ArtworkQueue81.cancel(artworkTask);artworkTask=null;generation=new Object();
            try {
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(follower);
            } catch (Throwable ignored) {
            }
            observer = null;
            lastShift = Integer.MIN_VALUE;
        }
    }
}
