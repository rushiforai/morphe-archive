/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.extension.syncforreddit.media.inline;

import android.graphics.Matrix;
import android.graphics.Rect;

import app.mix.extension.syncforreddit.media.cache.MediaCache;
import app.mix.extension.syncforreddit.media.cache.ThreadMedia;
import app.mix.extension.syncforreddit.ui.RetroLoader;
import android.graphics.Outline;
import android.graphics.SurfaceTexture;
import android.view.Surface;
import android.media.MediaDataSource;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Spanned;
import android.util.Log;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class InlineVideoPlayer {
    private static final String TAG = "MixSyncInlineVideo";
    static final int CORNER_RADIUS_DP = 8;
    private static final Map<Object, Playback> PLAYBACKS = new WeakHashMap<>();
    private static final Map<ViewGroup, FeedCache> FEEDS = new WeakHashMap<>();
    private static final int WARM_AHEAD = 2;
    private static final int MAX_WARM = 3;
    // Paused players kept per feed: each holds a hardware decoder, and devices have only a few.
    private static final int MAX_IDLE = 4;

    // MediaPlayer's detail code when the codec could not be allocated.
    private static final int NO_MEMORY = -12;

    private InlineVideoPlayer() {
    }

    static boolean frameReady(Object span) {
        Playback playback = PLAYBACKS.get(span);
        return playback != null && playback.frameReady;
    }

    static boolean hasPlayback(Object span) {
        return PLAYBACKS.containsKey(span);
    }

    /**
     * Trace: why a span that left its drawing to the player may show nothing. 0 player view
     * showing, otherwise bits: 1 detached, 2 not visible, 4 transparent, 8 clipped away,
     * 16 not over the span.
     */
    static int textureGap(Object span) {
        Playback playback = PLAYBACKS.get(span);
        if (playback == null) return 32;
        android.view.TextureView texture = playback.texture;
        int gap = 0;
        if (!texture.isAttachedToWindow()) gap |= 1;
        if (texture.getVisibility() != View.VISIBLE) gap |= 2;
        if (texture.getAlpha() <= 0f) gap |= 4;
        Rect clip = texture.getClipBounds();
        if (clip != null && clip.isEmpty()) gap |= 8;
        if (texture.getWidth() <= 0 || texture.getHeight() <= 0) gap |= 16;
        return gap;
    }

    static boolean readyFor(TextView text, String url) {
        ViewGroup feed = InlineMediaHost.find(text);
        FeedCache cache = FEEDS.get(feed);
        if (cache == null) return false;
        CachedPlayer saved = cache.idle.get(url);
        return saved != null && saved.frameReady && saved.row == InlineMediaHost.row(text);
    }

    static void showLoop(TextView text, Object span, String url, Map<Object, Rect> bounds) {
        show(text, span, url, bounds);
    }

    private static void show(TextView text, Object span, String url, Map<Object, Rect> bounds) {
        if (url == null) return;
        ViewGroup feed = InlineMediaHost.find(text);
        ViewGroup row = InlineMediaHost.row(text);
        if (feed == null || row == null || !row.isAttachedToWindow()) {
            // Trace: flags 1 no feed, 2 no row, 4 row detached.
            InlineMediaTrace.event(text, span, url, "show_skip", (feed == null ? 1 : 0)
                    | (row == null ? 2 : 0) | (row != null && !row.isAttachedToWindow() ? 4 : 0));
            return;
        }
        Playback old = PLAYBACKS.get(span);
        if (old != null) {
            if (old.text == text && old.parent == row && old.url.equals(url)) {
                InlineMediaTrace.event(text, span, url, "show_skip", 8);
                return;
            }
            old.close();
        }
        for (Playback playback : new ArrayList<>(PLAYBACKS.values())) {
            if (playback.text != text || playback.parent != row) continue;
            if (!(text.getText() instanceof Spanned)
                    || ((Spanned) text.getText()).getSpanStart(playback.span) >= 0) continue;
            if (playback.url.equals(url)) {
                playback.rebind(span, bounds);
                return;
            }
            playback.closeFor(1);
        }
        FeedCache cache = FEEDS.get(feed);
        if (cache == null) {
            cache = new FeedCache(feed);
            FEEDS.put(feed, cache);
        }
        String thread = ThreadMedia.displayedThread(text);
        if (!java.util.Objects.equals(cache.thread, thread)) {
            for (Playback player : new ArrayList<>(PLAYBACKS.values()))
                if (player.cache == cache) player.closeFor(2);
            cache.releaseIdle();
            cache.thread = thread;
        }
        if (!cache.idle.containsKey(url)) {
            Playback detached = null;
            for (Playback candidate : PLAYBACKS.values()) {
                if (candidate.cache == cache && !candidate.visible && candidate.prepared
                        && url.equals(candidate.url)) {
                    detached = candidate;
                    break;
                }
            }
            if (detached != null) detached.close();
        }
        CachedPlayer saved = cache.idle.remove(url);
        if (saved != null && (saved.row != row || !saved.texture.isAvailable())) {
            saved.release();
            saved = null;
        }
        Warm warm = cache.warm.remove(url);
        if (warm != null && saved != null) {
            warm.release();
            warm = null;
        }

        Playback playback = new Playback(text, span, url, bounds, row, cache, saved, warm);
        PLAYBACKS.put(span, playback);
        InlineMediaTrace.event(text, span, url, "gif_show", saved != null ? 1 : warm != null ? 2 : 0);
        playback.attach();
    }

    private static final class FeedCache implements View.OnAttachStateChangeListener {
        final ViewGroup feed;
        String thread;
        final LinkedHashMap<String, CachedPlayer> idle = new LinkedHashMap<>(4, .75f, true);
        /** Players prepared for the GIFs below the one last shown, paused until they scroll in. */
        final LinkedHashMap<String, Warm> warm = new LinkedHashMap<>();

        FeedCache(ViewGroup feed) {
            this.feed = feed;
            feed.addOnAttachStateChangeListener(this);
        }

        void retain(String url, CachedPlayer saved) {
            CachedPlayer prior = idle.put(url, saved);
            if (prior != null) prior.release();
            // The least recently shown players go first. Their files reload from the media cache.
            while (idle.size() > MAX_IDLE) {
                Map.Entry<String, CachedPlayer> eldest = idle.entrySet().iterator().next();
                idle.remove(eldest.getKey());
                eldest.getValue().release();
            }

        }

        void warmAfter(String url) {
            if (!ThreadMedia.warmingAllowed()) return;
            for (String next : ThreadMedia.after(thread, url, WARM_AHEAD)) {
                if (idle.containsKey(next) || warm.containsKey(next) || playing(next)) continue;
                MediaDataSource source = MediaCache.source(next);
                if (source == null) continue;
                try {
                    warm.put(next, new Warm(this, next, source));
                    while (warm.size() > MAX_WARM) {
                        Map.Entry<String, Warm> eldest = warm.entrySet().iterator().next();
                        warm.remove(eldest.getKey());
                        eldest.getValue().release();
                    }
                } catch (IOException | RuntimeException error) {
                    Log.w(TAG, "inline warm-up failed: " + error.getClass().getSimpleName());
                }
            }
        }

        private boolean playing(String url) {
            for (Playback playback : PLAYBACKS.values())
                if (playback.cache == this && url.equals(playback.url)) return true;
            return false;
        }

        private void releaseIdle() {
            for (CachedPlayer saved : new ArrayList<>(idle.values())) saved.release();
            idle.clear();
            for (Warm prepared : new ArrayList<>(warm.values())) prepared.release();
            warm.clear();
        }

        @Override public void onViewAttachedToWindow(View view) { }

        @Override public void onViewDetachedFromWindow(View view) {
            for (Playback playback : new ArrayList<>(PLAYBACKS.values())) {
                if (playback.cache == this) playback.closeFor(3);
            }
            releaseIdle();
            ThreadMedia.leave(thread);
            feed.removeOnAttachStateChangeListener(this);
            FEEDS.remove(feed);
        }
    }

    private static final class Warm {
        final MediaPlayer player = new MediaPlayer();
        final MediaDataSource source;
        final FeedCache cache;
        final String url;
        boolean prepared;
        boolean released;

        Warm(FeedCache cache, String url, MediaDataSource source) throws IOException {
            this.cache = cache;
            this.url = url;
            this.source = source;
            if (!InlinePlaybackBudget.claim(this, () -> true, this::release)) {
                release();
                throw new IOException("no video decoder slot");
            }
            try {
                player.setDataSource(source);
                player.setLooping(true);
                player.setVolume(0f, 0f);
                player.setOnPreparedListener(ready -> prepared = true);
                player.setOnErrorListener((failed, what, extra) -> {
                    release();
                    return true;
                });
                player.prepareAsync();
            } catch (RuntimeException error) {
                release();
                throw error;
            }
        }

        void release() {
            if (released) return;
            released = true;
            if (cache.warm.get(url) == this) cache.warm.remove(url);
            InlinePlaybackBudget.release(this);
            player.release();
            try { source.close(); } catch (IOException ignored) { }
        }
    }

    private static final class CachedPlayer implements View.OnAttachStateChangeListener {
        final FeedCache cache;
        final String url;
        final MediaPlayer player;
        final MediaDataSource source;
        final TextureView texture;
        final boolean frameReady;
        final ViewGroup row;
        boolean released;

        CachedPlayer(FeedCache cache, String url, MediaPlayer player, MediaDataSource source,
                     TextureView texture, boolean frameReady, ViewGroup row) {
            this.cache = cache;
            this.url = url;
            this.player = player;
            this.source = source;
            this.texture = texture;
            this.frameReady = frameReady;
            this.row = row;
            row.addOnAttachStateChangeListener(this);
        }

        void take(ViewGroup target) {
            row.removeOnAttachStateChangeListener(this);
            if (row != target) row.removeView(texture);
        }

        void release() {
            if (released) return;
            released = true;
            if (cache.idle.get(url) == this) cache.idle.remove(url);
            take(null);
            InlinePlaybackBudget.release(this);
            if (player != null) player.release();
            if (source != null) try { source.close(); } catch (IOException ignored) { }
        }

        @Override public void onViewAttachedToWindow(View view) { }
        @Override public void onViewDetachedFromWindow(View view) { release(); }
    }

    private static final class Playback implements View.OnAttachStateChangeListener,
            ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnWindowFocusChangeListener,
            TextureView.SurfaceTextureListener {
        final TextView text;
        Object span;
        final String url;
        Map<Object, Rect> bounds;
        final ViewGroup parent;
        final FeedCache cache;
        final TextureView texture;
        final RetroLoader loader;
        final int[] textPosition = new int[2];
        final int[] parentPosition = new int[2];
        MediaPlayer player;
        MediaDataSource mediaSource;
        int videoWidth;
        int videoHeight;
        long coverKey;
        boolean visible;
        boolean prepared;
        boolean failed;
        boolean streaming;
        boolean freedDecoders;
        boolean playbackStarted;
        boolean frameReady;
        SurfaceTexture boundSurface;
        ViewTreeObserver observer;
        boolean awaitingBounds;
        boolean awaitingReplacement;
        boolean inherited;

        private boolean idle() {
            return !visible || !texture.getGlobalVisibleRect(new Rect());
        }

        Playback(TextView text, Object span, String url, Map<Object, Rect> bounds,
                 ViewGroup parent, FeedCache cache, CachedPlayer saved, Warm warm) {
            this.text = text;
            this.span = span;
            this.url = url;
            this.bounds = bounds;
            this.parent = parent;
            this.cache = cache;
            if (saved != null) {
                saved.take(parent);
                InlinePlaybackBudget.transfer(saved, this, this::idle, () -> closeFor(4));
            }
            texture = saved != null ? saved.texture : new TextureView(text.getContext());
            if (saved == null) {
                texture.setOpaque(false);
                float radius = text.getResources().getDisplayMetrics().density * CORNER_RADIUS_DP;
                texture.setOutlineProvider(new ViewOutlineProvider() {
                    @Override public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                    }
                });
                texture.setClipToOutline(true);
                texture.setVisibility(View.INVISIBLE);
                if (warm != null) {
                    Log.d(TAG, "taking prepared-ahead player");
                    player = warm.player;
                    mediaSource = warm.source;
                    prepared = warm.prepared;
                    InlinePlaybackBudget.transfer(warm, this, this::idle, () -> closeFor(4));
                    listen(player);
                }
            } else {
                Log.d(TAG, "reusing paused surface");
                inherited = saved.frameReady;
                player = saved.player;
                mediaSource = saved.source;
                prepared = true;
                frameReady = false;
                boundSurface = texture.getSurfaceTexture();
                if (player != null) listen(player);
            }
            texture.setSurfaceTextureListener(this);
            loader = new RetroLoader(text.getContext());
            loader.setColor(text.getCurrentTextColor());
            loader.setVisibility(View.INVISIBLE);
        }

        void attach() {
            InlineMediaTrace.event(text, span, url, "gif_attach", 0);
            parent.addOnAttachStateChangeListener(this);
            observer = text.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
            observer.addOnWindowFocusChangeListener(this);
            if (texture.getParent() == null)
                parent.addView(texture, new FrameLayout.LayoutParams(0, 0));
            parent.addView(loader, new FrameLayout.LayoutParams(0, 0));
            if (player != null && prepared && !inherited) measured(player.getVideoWidth(), player.getVideoHeight());
            onPreDraw();
        }

        void rebind(Object next, Map<Object, Rect> nextBounds) {
            if (PLAYBACKS.get(next) != null && PLAYBACKS.get(next) != this) {
                closeFor(5);
                return;
            }
            if (PLAYBACKS.get(span) == this) PLAYBACKS.remove(span);
            span = next;
            bounds = nextBounds;
            PLAYBACKS.put(span, this);
            awaitingReplacement = false;
            inherited = visible;
            if (prepared && player != null)
                InlineLinkedImages.videoSize(text, span, player.getVideoWidth(), player.getVideoHeight(), false);
            text.postInvalidateOnAnimation();
        }

        @Override public boolean onPreDraw() {
            if (!(text.getText() instanceof Spanned)
                    || ((Spanned) text.getText()).getSpanStart(span) < 0) {
                if (parent.isAttachedToWindow() && text.isAttachedToWindow()) {
                    if (!awaitingReplacement) {
                        awaitingReplacement = true;
                        new Handler(Looper.getMainLooper()).postDelayed(() -> {
                            awaitingReplacement = false;
                            if (PLAYBACKS.get(span) == this && (!(text.getText() instanceof Spanned)
                                    || ((Spanned) text.getText()).getSpanStart(span) < 0))
                                closeFor(6);
                        }, 120);
                    }
                    return true;
                }
                InlineMediaTrace.event(text, span, url, "gif_span_gone", 0);
                closeFor(7);
                return true;
            }
            if (!parent.hasWindowFocus()) {
                freeze();
                return true;
            }
            if (!parent.isAttachedToWindow() || !parent.isShown()) {
                if (visible) InlineMediaTrace.event(text, span, url, "gif_pause_parent", 0);
                pause();
                return true;
            }
            if (!text.isAttachedToWindow() || !text.isShown()) {
                if (visible) InlineMediaTrace.event(text, span, url, "gif_pause_text", 0);
                pause();
                return true;
            }
            Rect drawn = bounds.get(span);
            if (drawn == null && !awaitingBounds) {
                awaitingBounds = true;
                text.postOnAnimation(() -> {
                    awaitingBounds = false;
                    text.invalidate();
                });
            }
            if (drawn == null && inherited) return true;
            Rect shown = new Rect();
            if (drawn == null || !text.getGlobalVisibleRect(shown)) {
                if (visible) InlineMediaTrace.event(text, span, url, "gif_pause_bounds", 0);
                pause();
                failed = false;
                return true;
            }
            text.getLocationInWindow(textPosition);
            parent.getLocationInWindow(parentPosition);
            Rect target = new Rect(drawn);
            target.offset(textPosition[0] + text.getTotalPaddingLeft() - text.getScrollX(),
                    textPosition[1] + text.getTotalPaddingTop() - text.getScrollY());
            if (!shown.intersect(target)) {
                if (visible) InlineMediaTrace.event(text, span, url, "gif_pause_clip", 0);
                pause();
                failed = false;
                return true;
            }
            shown.offset(-target.left, -target.top);
            texture.setClipBounds(shown);
            int left = target.left - parentPosition[0];
            int top = target.top - parentPosition[1];
            if (texture.getLeft() != left || texture.getTop() != top
                    || texture.getWidth() != target.width() || texture.getHeight() != target.height()) {
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) texture.getLayoutParams();
                params.width = target.width();
                params.height = target.height();
                params.leftMargin = left;
                params.topMargin = top;
                texture.setLayoutParams(params);
                texture.invalidateOutline();
            }
            place(target.width(), target.height());
            int loaderSize = Math.min(target.width(), Math.min(target.height(),
                    (int) (28 * text.getResources().getDisplayMetrics().density)));
            int loaderLeft = left + (target.width() - loaderSize) / 2;
            int loaderTop = top + (target.height() - loaderSize) / 2;
            if (loader.getLeft() != loaderLeft || loader.getTop() != loaderTop
                    || loader.getWidth() != loaderSize || loader.getHeight() != loaderSize) {
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) loader.getLayoutParams();
                params.width = loaderSize;
                params.height = loaderSize;
                params.leftMargin = loaderLeft;
                params.topMargin = loaderTop;
                loader.setLayoutParams(params);
            }
            inherited = false;
            if (!visible && !failed) {
                InlineMediaTrace.event(text, span, url, "gif_visible", prepared ? 1 : 0);
                visible = true;
                texture.setVisibility(View.VISIBLE);
                texture.setAlpha(frameReady ? 1f : 0f);
                if (!frameReady && !prepared) {
                    loader.setVisibility(View.VISIBLE);
                    loader.setRunning(true);
                }
                start();
                cache.warmAfter(url);
            }
            return true;
        }

        private void start() {
            if (!texture.isAvailable() || failed) return;
            if (player != null) {
                if (prepared) {
                    try {
                        attachSurface(player);
                        player.start();
                        playbackStarted = true;
                        Log.d(TAG, "reused prepared inline player");
                    } catch (RuntimeException error) {
                        Log.w(TAG, "inline playback resume failed: " + error.getClass().getSimpleName());
                        failed = true;
                        releasePlayer();
                        pause();
                    }
                } else {
                    // A player prepared ahead may still be preparing, and starts once ready.
                    attachSurface(player);
                }
                return;
            }
            open(false);
        }

        /** Plays the cached download, or streams the file when caching it is not possible. */
        private void open(boolean direct) {
            try {
                if (!InlinePlaybackBudget.claim(this, this::idle, () -> closeFor(4))) {
                    InlineMediaTrace.event(text, span, url, "gif_budget_wait", 0);
                    failed = true;
                    pause();
                    WeakReference<Playback> waiting = new WeakReference<>(this);
                    InlinePlaybackBudget.whenAvailable(() -> {
                        Playback playback = waiting.get();
                        if (playback != null && PLAYBACKS.get(playback.span) == playback
                                && playback.text.isAttachedToWindow() && playback.text.isShown()) {
                            playback.failed = false;
                            InlineMediaTrace.event(playback.text, playback.span, playback.url, "gif_budget_retry", 0);
                            playback.text.postInvalidateOnAnimation();
                        }
                    });
                    return;
                }
                MediaPlayer media = new MediaPlayer();
                player = media;
                InlineMediaTrace.event(text, span, url, "gif_create_player", direct ? 1 : 0);
                MediaDataSource source = direct ? null : MediaCache.source(url);
                mediaSource = source;
                streaming = source == null;
                if (source != null) media.setDataSource(source);
                else media.setDataSource(text.getContext(), Uri.parse(url));
                attachSurface(media);
                media.setLooping(true);
                media.setVolume(0f, 0f);
                listen(media);
                media.prepareAsync();
            } catch (IOException | RuntimeException error) {
                Log.w(TAG, "inline playback setup failed: " + error.getClass().getSimpleName());
                failed = true;
                releasePlayer();
                pause();
            }
        }

        /** Places the video in the box the way the still under it is drawn. */
        private void place(int width, int height) {
            if (videoWidth <= 0 || videoHeight <= 0 || width <= 0 || height <= 0) return;
            long key = (long) width << 48 | (long) height << 32 | (long) videoWidth << 16 | videoHeight;
            if (key == coverKey) return;
            coverKey = key;
            Rect filled = InlineLinkedImages.place(videoWidth, videoHeight, width, height);
            Matrix matrix = new Matrix();
            matrix.setScale((float) filled.width() / width, (float) filled.height() / height, width / 2f, height / 2f);
            texture.setTransform(matrix);
        }

        private void measured(int width, int height) {
            if (width <= 0 || height <= 0) return;
            videoWidth = width;
            videoHeight = height;
            InlineLinkedImages.videoMeasured(text, span, width, height);
        }

        private void listen(MediaPlayer media) {
            media.setOnVideoSizeChangedListener((ready, width, height) -> {
                if (player == ready) measured(width, height);
            });
            media.setOnPreparedListener(ready -> {
                if (player != ready) return;
                prepared = true;
                measured(ready.getVideoWidth(), ready.getVideoHeight());
                if (visible) {
                    ready.start();
                    playbackStarted = true;
                    InlineMediaTrace.event(text, span, url, "gif_play_start", 0);
                    Log.d(TAG, "inline playback started");
                }
            });
            media.setOnErrorListener((source, what, extra) -> {
                Log.w(TAG, "inline playback failed category=" + what + " detail=" + extra);
                // Out of video decoders: free the paused and prepared-ahead players, then try again.
                boolean noDecoder = extra == NO_MEMORY && !freedDecoders;
                boolean retry = noDecoder || !streaming;
                if (!retry) failed = true;
                texture.post(() -> {
                    if (player != source) return;
                    releasePlayer();
                    if (noDecoder) {
                        freedDecoders = true;
                        cache.releaseIdle();
                        open(streaming);
                    } else if (retry) {
                        // A download that could not be cached may still stream.
                        open(true);
                    } else {
                        pause();
                    }
                });
                return true;
            });
        }

        private void attachSurface(MediaPlayer media) {
            SurfaceTexture current = texture.getSurfaceTexture();
            if (current == boundSurface) return;
            Surface surface = new Surface(current);
            try {
                media.setSurface(surface);
                boundSurface = current;
            } finally {
                surface.release();
            }
        }

        private void releasePlayer() {
            InlinePlaybackBudget.release(this);
            if (player != null) {
                player.release();
                player = null;
            }
            if (mediaSource != null) {
                try { mediaSource.close(); } catch (IOException ignored) { }
                mediaSource = null;
            }
            prepared = false;
            boundSurface = null;
        }

        // Losing focus (e.g. the viewer opening) keeps the current frame instead of revealing the still.
        private void freeze() {
            if (!visible) return;
            InlineMediaTrace.event(text, span, url, "gif_freeze_focus", frameReady ? 1 : 0);
            if (player != null && prepared && playbackStarted) player.pause();
            visible = false;
            playbackStarted = false;
            loader.setRunning(false);
            loader.setVisibility(View.INVISIBLE);
        }

        private void pause() {
            if (visible && player != null && prepared && playbackStarted) player.pause();
            visible = false;
            playbackStarted = false;
            texture.setAlpha(0f);
            if (frameReady) {
                frameReady = false;
                text.invalidate();
            }
            texture.setClipBounds(new Rect());
            loader.setRunning(false);
            loader.setVisibility(View.INVISIBLE);
        }

        void close() {
            close(true);
        }

        // Trace: which path discards a player (1 row reuse, 2 thread, 3 feed detached,
        // 4 budget, 5 rebind clash, 6 replacement timeout, 7 span gone).
        void closeFor(int reason) {
            InlineMediaTrace.event(text, span, url, "gif_close_reason", reason);
            close(false);
        }

        void close(boolean keep) {
            InlineMediaTrace.event(text, span, url, "gif_close", keep ? 1 : 0);
            keep = keep && parent.isAttachedToWindow() && player != null && prepared
                    && !failed && texture.isAvailable();

            boolean hadFrame = frameReady;
            pause();
            if (keep) {
                MediaPlayer saved = player;
                player = null;
                if (saved != null) {
                    saved.setOnVideoSizeChangedListener(null);
                    saved.setOnPreparedListener(null);
                    saved.setOnErrorListener(null);
                }
                texture.setSurfaceTextureListener(null);
                CachedPlayer retained = new CachedPlayer(cache, url, saved, mediaSource,
                        texture, hadFrame, parent);
                mediaSource = null;
                InlinePlaybackBudget.transfer(this, retained, () -> true, retained::release);
                cache.retain(url, retained);
            } else {
                releasePlayer();
                texture.setSurfaceTextureListener(null);
                parent.removeView(texture);
            }
            parent.removeOnAttachStateChangeListener(this);
            if (observer != null && observer.isAlive()) {
                observer.removeOnPreDrawListener(this);
                observer.removeOnWindowFocusChangeListener(this);
            }
            observer = null;
            parent.removeView(loader);
            if (PLAYBACKS.get(span) == this) PLAYBACKS.remove(span);
        }

        private void park() {
            WeakReference<Object> replaySpan = new WeakReference<>(span);
            String replayUrl = url;
            Map<Object, Rect> replayBounds = bounds;
            close();
            text.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View attached) {
                    attached.removeOnAttachStateChangeListener(this);
                    Object current = replaySpan.get();
                    if (current != null && attached instanceof TextView
                            && ((TextView) attached).getText() instanceof Spanned
                            && ((Spanned) ((TextView) attached).getText()).getSpanStart(current) >= 0)
                        InlineVideoPlayer.showLoop((TextView) attached, current, replayUrl, replayBounds);
                }

                @Override public void onViewDetachedFromWindow(View detached) { }
            });
        }

        @Override public void onViewDetachedFromWindow(View view) {
            park();
        }
        @Override public void onViewAttachedToWindow(View view) {
            observer = text.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
            observer.addOnWindowFocusChangeListener(this);
            onPreDraw();
        }
        @Override public void onWindowFocusChanged(boolean focused) {
            if (focused) onPreDraw();
            else freeze();
        }
        @Override public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) { if (visible) start(); }
        @Override public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) { }
        @Override public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
            InlineMediaTrace.event(text, span, url, "gif_surface_destroyed", 0);
            pause();
            frameReady = false;
            boundSurface = null;
            if (player != null) {
                try {
                    player.setSurface(null);
                } catch (RuntimeException error) {
                    releasePlayer();
                }
            }
            text.postInvalidateOnAnimation();
            return true;
        }
        @Override public void onSurfaceTextureUpdated(SurfaceTexture surface) {
            if (!visible || !playbackStarted || frameReady) return;
            frameReady = true;
            InlineMediaTrace.event(text, span, url, "gif_first_frame", 0);
            texture.setAlpha(1f);
            loader.setRunning(false);
            loader.setVisibility(View.INVISIBLE);
            text.invalidate();
        }
    }
}
