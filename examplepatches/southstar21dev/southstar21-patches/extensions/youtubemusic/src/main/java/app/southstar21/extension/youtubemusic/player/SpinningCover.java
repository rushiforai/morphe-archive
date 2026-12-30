package app.southstar21.extension.youtubemusic.player;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderNode;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Choreographer;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.ImageView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.southstar21.extension.shared.liquidglass.Jelly;
import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.liquidglass.LiquidGlassNavBarPatch;
import app.southstar21.extension.youtubemusic.settings.Settings;
import app.southstar21.extension.youtubemusic.settings.SettingsMenu;

/**
 * Player tweaks: the mini player's album art as a record, turning while a song plays, inside a ring
 * with the song's progress.
 * <p>
 * Only the picture turns, inside the art's own card, which is cut round: turning sets the picture's
 * rotation and draws nothing again. The docked Liquid Glass mini player cuts the card round and
 * draws the ring itself; in YouTube Music's own mini player both happen here, inside the room it
 * keeps for the art (its spacer, which holds the ring), so the title stays where it is.
 */
final class SpinningCover {
    /** YouTube Music's own size for the mini player's art. */
    private static final float YT_ART_DP = 48f;
    /** The room the ring takes inside YouTube Music's own mini player's art slot, on each side. */
    private static final float RING_ROOM_DP = 4f;
    /** The ring's middle from the slot's edge: half its width, and a hair so its edge stays smooth. */
    private static final float RING_INSET_DP = 1.5f;
    /** 60 steps a second, on faster screens too: the art's edge moves less than a pixel in each. */
    private static final long STEP_NS = 1_000_000_000L / 60 - 2_000_000L;
    private static final long FADE_MS = 400;
    /** A picture that has shown this long is the song's, and fades out under the next one's. */
    private static final long SETTLED_MS = 700;
    /** The last picture stays this long at most while the next one loads. */
    private static final long HOLD_MS = 4000;
    /** YouTube Music hides the picture for a moment between songs; longer, and it's a video. */
    private static final long VIDEO_MS = 400;
    private static final long LOOK_MS = 3000;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final CoverSpin spin = new CoverSpin();
    private static final Rect visible = new Rect();

    /** What this changed, to give back once it's off. */
    private static WeakReference<View> cardRef = new WeakReference<>(null), spacerRef = new WeakReference<>(null);
    private static WeakReference<ImageView> pictureRef = new WeakReference<>(null);
    private static final Map<View, ViewOutlineProvider> outlines = new WeakHashMap<>();
    private static List<WeakReference<View>> pages = new ArrayList<>();

    private static MediaController controller;
    private static long nextLook;
    private static boolean playing;
    /** Android's animations are on and battery saver is off. */
    private static boolean moves;
    /** The art is in the mini player, in sight, with a song's picture (or between two of them). */
    private static boolean turns;
    private static boolean looping;
    private static long lastStep;
    private static long hiddenSince;

    private SpinningCover() {
    }

    private static boolean on() {
        return Settings.miniSpin() && !Settings.hideMiniCover();
    }

    /**
     * Before each frame is drawn.
     *
     * @param card    the album art's card, which grows from the mini player into the player
     * @param picture the song's cover in it
     * @param open    how far the player is open
     * @param own     whether another patch draws in the picture's place
     */
    static void apply(Activity activity, View root, View card, View picture, float open, boolean own, boolean relayout) {
        if (!on() || card == null || !(picture instanceof ImageView) || own) {
            release();
            return;
        }
        ImageView image = (ImageView) picture;
        if (cardRef.get() != card || pictureRef.get() != image) {
            release();
            cardRef = new WeakReference<>(card);
            pictureRef = new WeakReference<>(image);
        }
        long now = SystemClock.uptimeMillis();
        look(activity, now);
        boolean glass = LiquidGlassNavBarPatch.active();
        // The dock cuts the art round as the mini player shows, and gives it its corners back as it goes.
        // In YouTube Music's own mini player it grows out of its slot with the art.
        float grown = card.getWidth() / (YT_ART_DP * AlbumArt.density) - 1f;
        float amount = glass ? Math.min(1f - open, LiquidGlassNavBarPatch.miniPlayerShown())
                : grown < 0.02f ? 1f : Math.max(0f, 1f - grown / 2f);

        boolean song = showsIn(image, card);
        if (song) {
            hiddenSince = 0;
        } else if (hiddenSince == 0) {
            hiddenSince = now;
            // Looked at again then, should nothing else be drawn.
            MAIN.postDelayed(root::invalidate, VIDEO_MS + 20);
        }
        boolean video = song ? wide(image) : now - hiddenSince > VIDEO_MS;
        if (video) amount = 0f;

        turns = !video && amount >= 1f && !SettingsMenu.isShowing() && card.getAlpha() > 0f && card.isShown() && card.getGlobalVisibleRect(visible);
        pose(card, image, amount, glass);
        if (relayout) findPages(root, glass);
        turnPages(glass);
        CoverFade.apply(card, image, turns, song, glass, now);
        if (turns) start();
    }

    /** Finds the player and whether anything may move, now and then. */
    private static void look(Activity activity, long now) {
        if (now < nextLook) return;
        nextLook = now + LOOK_MS;
        moves = Jelly.animates(activity) && !Jelly.saving(activity);
        MediaController found = Playback.controller(activity);
        if (controller != null && found != null && controller.getSessionToken().equals(found.getSessionToken())) return;
        if (controller != null) controller.unregisterCallback(CALLBACK);
        controller = found;
        if (found == null) {
            playing = false;
            return;
        }
        found.registerCallback(CALLBACK, MAIN);
        state(found.getPlaybackState());
    }

    /** The song's length, and when it last changed: the player's position is still the last song's for a moment. */
    private static long length, songSince;
    private static final long LATE_MS = 1000;

    private static final MediaController.Callback CALLBACK = new MediaController.Callback() {
        @Override
        public void onPlaybackStateChanged(PlaybackState state) {
            state(state);
            redrawRing();
            if (turns) start();
        }

        @Override
        public void onMetadataChanged(MediaMetadata metadata) {
            long duration = Playback.duration(controller);
            if (duration != length) songSince = SystemClock.uptimeMillis();
            length = duration;
            redrawRing();
        }

        @Override
        public void onSessionDestroyed() {
            playing = false;
            controller = null;
            nextLook = 0;
        }
    };

    private static void state(PlaybackState state) {
        int now = state == null ? PlaybackState.STATE_NONE : state.getState();
        // Loading the next song isn't a pause.
        if (now != PlaybackState.STATE_BUFFERING && now != PlaybackState.STATE_CONNECTING) {
            playing = now == PlaybackState.STATE_PLAYING;
        }
    }

    /** Whether the picture can be seen in its card: YouTube Music hides it, or what's around it, in more than one way. */
    private static boolean showsIn(View picture, View card) {
        for (View view = picture; view != card; ) {
            if (view.getVisibility() != View.VISIBLE || view.getAlpha() < 0.01f) return false;
            if (!(view.getParent() instanceof View)) return false;
            view = (View) view.getParent();
        }
        return true;
    }

    /** Whether the picture leaves room above and below: a video's, which would be cut as a record. */
    private static boolean wide(View view) {
        if (!(view instanceof ImageView)) return false;
        ImageView image = (ImageView) view;
        Drawable picture = image.getDrawable();
        if (picture == null || image.getScaleType() == ImageView.ScaleType.CENTER_CROP) return false;
        int w = picture.getIntrinsicWidth(), h = picture.getIntrinsicHeight();
        return h > 0 && w > h * 1.2f;
    }

    /** The main screen has the focus again, from the menu over it, say: looked at anew. */
    static void onFocus(Activity activity) {
        if (!on()) return;
        nextLook = 0;
        activity.getWindow().getDecorView().invalidate();
    }

    // region Turning

    private static void start() {
        if (playing && !ticking) {
            ticking = true;
            MAIN.postDelayed(RING, 1000);
        }
        if (looping || !moves || !playing && !spin.moving()) return;
        looping = true;
        lastStep = System.nanoTime();
        Choreographer.getInstance().postFrameCallback(FRAME);
    }

    private static final Choreographer.FrameCallback FRAME = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long nanos) {
            try {
                ImageView image = pictureRef.get();
                View card = cardRef.get();
                // Out of sight, nothing is drawn that would say so (see apply): it looks for itself.
                if (!turns || !moves || image == null || card == null || !card.isShown() || SettingsMenu.isShowing()
                        || card.getWindowVisibility() != View.VISIBLE || !playing && !spin.moving()) {
                    looping = false;
                    // Out of sight it rests at once; in sight again, it's playing or it isn't.
                    if (!turns || !moves) spin.halt();
                    return;
                }
                Choreographer.getInstance().postFrameCallback(this);
                if (nanos - lastStep < STEP_NS) return;
                spin.step(playing, (nanos - lastStep) / 1e9f);
                lastStep = nanos;
                image.setRotation(spin.angle());
            } catch (Throwable t) {
                looping = false;
                Log.e(YouTubeMusicHooks.TAG, "Spinning album art", t);
            }
        }
    };

    /** The picture's turn and size, and in YouTube Music's own mini player the card cut round and its ring. */
    private static void pose(View card, ImageView image, float amount, boolean glass) {
        // Where nothing may move, it stands upright.
        float rotation = moves ? CoverSpin.rotation(spin.angle(), amount) : 0f;
        if (image.getRotation() != rotation) image.setRotation(rotation);
        // Turned, the picture doesn't reach into the corners the card has as it opens: larger, it does.
        float fill = CoverSpin.fill(rotation, amount, card.getWidth(), card.getHeight());
        if (glass) {
            resize(image, fill);
            unround(card);
            clearRing();
            return;
        }
        float slot = card.getWidth() * card.getScaleX();
        float room = slot <= 0f ? 0f : RING_ROOM_DP * AlbumArt.density / slot * amount;
        // As wide as the round cut, and a hair more: its own edge never shows.
        resize(image, amount <= 0f ? 1f : Math.min(1f, 1f - 2f * room + 1f / Math.max(1f, slot)) * fill);
        ViewOutlineProvider provider = card.getOutlineProvider();
        if (amount <= 0f) {
            unround(card);
        } else {
            if (provider != ROUND) {
                outlines.put(card, provider);
                card.setOutlineProvider(ROUND);
                card.setClipToOutline(true);
            }
            if (round != amount || roundRoom != room) {
                round = amount;
                roundRoom = room;
                card.invalidateOutline();
            }
        }
        View spacer = spacerRef.get();
        if (spacer == null || !spacer.isAttachedToWindow()) {
            spacer = AlbumArt.find(card.getRootView(), PlayerTweaksPatch.spacerId);
            spacerRef = new WeakReference<>(spacer);
        }
        if (spacer == null) return;
        if (spacer.getForeground() != ring) spacer.setForeground(ring);
        // Gone before the art has grown over it.
        ring.setShown(Math.max(0f, 1f - (1f - amount) * 40f));
    }

    private static void resize(View view, float scale) {
        if (view.getScaleX() == scale && view.getScaleY() == scale) return;
        view.setScaleX(scale);
        view.setScaleY(scale);
    }

    /** How round the card is cut, and the room it leaves around it, as a share of its size. */
    private static float round, roundRoom;
    private static final Outline own = new Outline();
    private static final ViewOutlineProvider ROUND = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline out) {
            int w = view.getWidth(), h = view.getHeight();
            own.setEmpty();
            BACKGROUND.getOutline(view, own);
            float corner = Math.max(0f, own.getRadius());
            int left = Math.round(w * roundRoom), top = Math.round(h * roundRoom);
            float radius = Math.min(w - 2 * left, h - 2 * top) / 2f;
            out.setRoundRect(left, top, w - left, h - top, corner + (radius - corner) * round);
        }
    };

    /** Gives {@code view} the outline it had back, unless something else set one since. */
    private static void unround(View view) {
        ViewOutlineProvider had = outlines.remove(view);
        if (had != null && (view.getOutlineProvider() == ROUND || view.getOutlineProvider() == CIRCLE)) {
            view.setOutlineProvider(had);
        }
    }

    // endregion

    // region The songs either side

    private static final ViewOutlineProvider CIRCLE = new ViewOutlineProvider() {
        @Override
        public void getOutline(View view, Outline out) {
            out.setOval(0, 0, view.getWidth(), view.getHeight());
        }
    };
    private static final Map<View, Boolean> clipped = new WeakHashMap<>();

    /** The covers of the songs either side, which slide in while swiping: records too, at the same angle, but for a video's. */
    private static void findPages(View root, boolean glass) {
        List<WeakReference<View>> found = new ArrayList<>();
        View pager = glass ? null : AlbumArt.find(root, PlayerTweaksPatch.miniPagerId);
        if (pager instanceof ViewGroup && PlayerTweaksPatch.swipeArtId != 0) collect((ViewGroup) pager, found);
        if (glass) releasePages();
        pages = found;
    }

    private static void collect(ViewGroup group, List<WeakReference<View>> found) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getId() == PlayerTweaksPatch.swipeArtId) found.add(new WeakReference<>(child));
            else if (child instanceof ViewGroup) collect((ViewGroup) child, found);
        }
    }

    private static void turnPages(boolean glass) {
        if (glass) return;
        for (WeakReference<View> page : pages) {
            View view = page.get();
            if (view == null || view.getWidth() == 0 || !view.isShown()) continue;
            if (wide(view)) {
                releasePage(view);
                continue;
            }
            if (view.getOutlineProvider() != CIRCLE) {
                outlines.put(view, view.getOutlineProvider());
                clipped.put(view, view.getClipToOutline());
                view.setOutlineProvider(CIRCLE);
                view.setClipToOutline(true);
            }
            resize(view, 1f - 2f * RING_ROOM_DP * AlbumArt.density / view.getWidth());
            float rotation = moves ? spin.angle() : 0f;
            if (view.getRotation() != rotation) view.setRotation(rotation);
        }
    }

    private static void releasePages() {
        for (WeakReference<View> page : pages) {
            View view = page.get();
            if (view != null) releasePage(view);
        }
        pages = new ArrayList<>();
    }

    private static void releasePage(View view) {
        if (!clipped.containsKey(view)) return;
        unround(view);
        view.setClipToOutline(clipped.remove(view));
        resize(view, 1f);
        view.setRotation(0f);
    }

    // endregion

    // region The ring

    private static boolean ticking;
    /** Moves the ring on once a second, while a song plays in sight. */
    private static final Runnable RING = new Runnable() {
        @Override
        public void run() {
            View card = cardRef.get();
            if (!turns || !playing || card == null || !card.isShown() || card.getWindowVisibility() != View.VISIBLE) {
                ticking = false;
                return;
            }
            redrawRing();
            MAIN.postDelayed(this, 1000);
        }
    };

    private static void redrawRing() {
        View spacer = spacerRef.get();
        if (spacer != null && spacer.getForeground() == ring) ring.invalidateSelf();
    }

    private static void clearRing() {
        View spacer = spacerRef.get();
        if (spacer != null && spacer.getForeground() == ring) spacer.setForeground(null);
        spacerRef = new WeakReference<>(null);
    }

    private static final Ring ring = new Ring();

    /** The song's progress around the art, as the docked Liquid Glass mini player draws it. */
    private static final class Ring extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF place = new RectF();
        private float shown = 1f;

        void setShown(float shown) {
            if (this.shown == shown) return;
            this.shown = shown;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            long position = Playback.position(controller), duration = Playback.duration(controller);
            if (shown <= 0f || position < 0 || duration <= 0) return;
            if (position > LATE_MS * 2 && SystemClock.uptimeMillis() - songSince < LATE_MS) position = 0;
            Rect b = getBounds();
            float r = Math.min(b.width(), b.height()) / 2f - RING_INSET_DP * AlbumArt.density;
            place.set(b.exactCenterX() - r, b.exactCenterY() - r, b.exactCenterX() + r, b.exactCenterY() + r);
            LiquidGlassNavBarPatch.drawCoverRing(canvas, paint, place, AlbumArt.density,
                    Math.min(1f, position / (float) duration), shown);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    // endregion

    /** Everything as YouTube Music has it. */
    private static void release() {
        View card = cardRef.get();
        ImageView image = pictureRef.get();
        if (card == null && image == null) return;
        turns = false;
        spin.halt();
        MAIN.removeCallbacks(RING);
        ticking = false;
        if (controller != null) controller.unregisterCallback(CALLBACK);
        controller = null;
        nextLook = 0;
        if (card != null) unround(card);
        if (image != null) {
            image.setRotation(0f);
            resize(image, 1f);
        }
        CoverFade.release();
        clearRing();
        releasePages();
        cardRef = new WeakReference<>(null);
        pictureRef = new WeakReference<>(null);
    }

    /** A new song's cover comes in under the last one's, which is drawn over it, turned as it is, and fades out. */
    private static final class CoverFade extends Drawable {
        private static final CoverFade fade = new CoverFade();
        /** The picture on now as recorded once it settled, and the one fading out. */
        private static RenderNode settled, leaving;
        private static Drawable shown;
        private static long shownSince, fadeStart, heldSince;
        private static WeakReference<View> over = new WeakReference<>(null);
        /** The one on now stands in for itself while YouTube Music hides it. */
        private static boolean standingIn;

        static void apply(View card, ImageView image, boolean inSight, boolean song, boolean glass, long now) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return;
            if (!inSight) {
                release();
                return;
            }
            if (!song) {
                // Hidden for a frame or two between songs, which showed the page through the disc. In
                // YouTube Music's own mini player that's a swipe, with both songs' covers sliding past.
                if (glass && leaving == null && settled != null) {
                    leaving = settled;
                    leaving.setAlpha(1f);
                    standingIn = true;
                    show(card);
                } else if (!glass) {
                    release();
                }
                return;
            }
            if (standingIn) {
                standingIn = false;
                leaving = null;
                hide();
            }
            Drawable picture = image.getDrawable();
            boolean blank = picture == null || picture.getIntrinsicWidth() <= 0;
            if (picture != shown) {
                shown = picture;
                shownSince = now;
                if (settled != null) {
                    leaving = settled;
                    settled = null;
                    heldSince = now;
                    show(card);
                }
                // The new one stays under the last one until it's there.
                fadeStart = blank ? 0 : now;
                MAIN.removeCallbacks(SETTLE);
                MAIN.postDelayed(SETTLE, SETTLED_MS);
            }
            if (leaving == null) return;
            if (fadeStart == 0 && now - heldSince > HOLD_MS) fadeStart = now;
            float t = fadeStart == 0 ? 0f : (now - fadeStart) / (float) FADE_MS;
            if (t >= 1f) {
                leaving = null;
                hide();
            } else {
                leaving.setAlpha(1f - t);
                fade.setBounds(0, 0, card.getWidth(), card.getHeight());
                fade.invalidateSelf();
            }
        }

        private static void show(View card) {
            if (over.get() == card) return;
            hide();
            fade.setBounds(0, 0, card.getWidth(), card.getHeight());
            card.getOverlay().add(fade);
            over = new WeakReference<>(card);
        }

        private static void hide() {
            View card = over.get();
            if (card != null) card.getOverlay().remove(fade);
            over = new WeakReference<>(null);
        }

        /** Keeps the picture that has settled, for the next song's to fade in over. */
        private static final Runnable SETTLE = () -> {
            ImageView image = pictureRef.get();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || !turns || image == null || image.getWidth() == 0
                    || image.getDrawable() != shown || shown == null || shown.getIntrinsicWidth() <= 0
                    || SystemClock.uptimeMillis() - shownSince < SETTLED_MS - 50) return;
            try {
                RenderNode node = new RenderNode("SpinningCover");
                node.setPosition(0, 0, image.getWidth(), image.getHeight());
                Canvas canvas = node.beginRecording();
                try {
                    canvas.translate(image.getPaddingLeft(), image.getPaddingTop());
                    Matrix matrix = image.getImageMatrix();
                    if (matrix != null) canvas.concat(matrix);
                    shown.draw(canvas);
                } finally {
                    node.endRecording();
                }
                settled = node;
            } catch (Throwable t) {
                Log.w(YouTubeMusicHooks.TAG, "Spinning album art's fade", t);
            }
        };

        static void release() {
            if (shown == null && settled == null && leaving == null) return;
            MAIN.removeCallbacks(SETTLE);
            shown = null;
            settled = leaving = null;
            standingIn = false;
            hide();
        }

        @Override
        public void draw(Canvas canvas) {
            ImageView image = pictureRef.get();
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q || leaving == null || image == null
                    || !canvas.isHardwareAccelerated()) return;
            Rect b = getBounds();
            canvas.save();
            canvas.rotate(image.getRotation(), b.exactCenterX(), b.exactCenterY());
            canvas.scale(image.getScaleX(), image.getScaleY(), b.exactCenterX(), b.exactCenterY());
            canvas.scale(b.width() / (float) leaving.getWidth(), b.height() / (float) leaving.getHeight());
            canvas.drawRenderNode(leaving);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
