/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.video;

import app.mix.extension.reddit.Diagnostics;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Spanned;
import android.text.style.ReplacementSpan;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import app.mix.extension.syncforreddit.media.inline.InlineLinkedImages;
import app.mix.extension.syncforreddit.media.inline.InlineMediaHost;
import app.mix.extension.syncforreddit.media.inline.InlineMediaTrace;
import app.mix.extension.syncforreddit.media.inline.InlinePlaybackBudget;
import app.mix.extension.syncforreddit.media.inline.InlineMediaSpans;
import app.mix.extension.syncforreddit.media.providers.ImgurMedia;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.json.JSONObject;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class RedditInlineVideo {
    private static final Pattern EMBED = Pattern.compile("!\\[video\\]\\(([a-z0-9]{8,32})(\\s+\"[^\"]*\")?\\)");
    private static final String TAG = "MixSyncRedditVideo";
    private static final int MAX_IDLE = 2;
    private static final long BOUNDS_GRACE_MS = 400;
    private static final int POSTER_SIZE = 640;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ThreadPoolExecutor POSTER_WORKER = new ThreadPoolExecutor(1, 1, 0,
            TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(8));
    private static final Set<String> POSTER_LOADING = Collections.synchronizedSet(new HashSet<>());
    private static final Map<String, WeakHashMap<TextView, Boolean>> POSTER_WAITERS = new HashMap<>();
    private static final Map<String, Bitmap> POSTER_FRAMES = Collections.synchronizedMap(
            new LinkedHashMap<String, Bitmap>(16, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Bitmap> entry) {
                    return size() > 12;
                }
            });
    private static final Map<ViewGroup, LinkedHashMap<Object, Playback>> ACTIVE = new WeakHashMap<>();
    private static final Map<Object, String> SOURCES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> FRAMES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, WeakReference<TextView>> VIEWS = Collections.synchronizedMap(new WeakHashMap<>());

    /** View tag holding the listener that keeps a player's picture at its video's proportions. */
    private static final int PICTURE_FIT = 0x7f5c0001;
    private static final Map<String, String> POSTERS = Collections.synchronizedMap(
            new LinkedHashMap<String, String>(16, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, String> entry) {
                    return size() > 64;
                }
            });
    private static final Paint POSTER_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Map<Object, Integer> HEIGHTS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String, Integer> SOURCE_HEIGHTS = Collections.synchronizedMap(
            new LinkedHashMap<String, Integer>(16, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Integer> entry) {
                    return size() > 64;
                }
            });
    private static final Map<Object, Rect> BOUNDS = Collections.synchronizedMap(new WeakHashMap<>());
    private static Playback touching;
    private static final InlineMediaSpans.Video SPAN = new InlineMediaSpans.Video() {
        @Override public int width(Object span, WeakReference<?> view) {
            Object owner = view == null ? null : view.get();
            int width = owner instanceof TextView ? ((TextView) owner).getWidth()
                    - ((TextView) owner).getPaddingLeft() - ((TextView) owner).getPaddingRight() : 0;
            return width > 0 ? width : Resources.getSystem().getDisplayMetrics().widthPixels * 9 / 10;
        }

        @Override public void height(Object span, Paint.FontMetricsInt metrics) {
            Integer height = HEIGHTS.get(span);
            if (height == null) {
                String source = SOURCES.get(span);
                height = source == null ? null : SOURCE_HEIGHTS.get(source);
                if (height != null) HEIGHTS.put(span, height);
            }
            if (height == null) return;
            metrics.ascent = Math.min(metrics.ascent, -height);
            metrics.top = Math.min(metrics.top, -height);
        }

        @Override public int draw(Object span, Drawable image, Canvas canvas, int left, int right, int top) {
            String source = SOURCES.get(span);
            if (source == null) return 0;
            Bitmap poster = POSTER_FRAMES.get(source);
            // A video without Reddit's size metadata (Imgur, linked Reddit videos) takes its still's.
            if (size(source) == null) learnSize(span, source, image != null ? image.getIntrinsicWidth()
                    : poster != null ? poster.getWidth() : 0, image != null ? image.getIntrinsicHeight()
                    : poster != null ? poster.getHeight() : 0);
            int[] box = box(source, right - left);
            int width = box[0];
            int height = box[1];
            int gap = (int) (Resources.getSystem().getDisplayMetrics().density * 8);
            BOUNDS.put(span, new Rect(left, top + gap, left + width, top + gap + height));
            if (!Boolean.TRUE.equals(FRAMES.get(span)) && image == null && poster == null) {
                // No still yet: the same loading box as every other inline media.
                WeakReference<TextView> view = VIEWS.get(span);
                InlineLinkedImages.drawLoading(view == null ? null : view.get(), canvas, left, top + gap, width, height);
            } else if (!Boolean.TRUE.equals(FRAMES.get(span))) {
                canvas.save();
                canvas.translate(left, top + gap);
                POSTER_PAINT.setColor(0xff222222);
                canvas.drawRoundRect(0, 0, width, height, gap, gap, POSTER_PAINT);
                if (image != null) {
                    image.setBounds(0, 0, width, height);
                    image.draw(canvas);
                } else {
                    float scale = Math.min((float) width / poster.getWidth(),
                            (float) height / poster.getHeight());
                    float drawnWidth = poster.getWidth() * scale;
                    float drawnHeight = poster.getHeight() * scale;
                    POSTER_PAINT.setColor(0xffffffff);
                    POSTER_PAINT.setFilterBitmap(true);
                    canvas.drawBitmap(poster, null, new RectF((width - drawnWidth) / 2,
                            (height - drawnHeight) / 2, (width + drawnWidth) / 2,
                            (height + drawnHeight) / 2), POSTER_PAINT);
                }
                canvas.restore();
            }
            return width;
        }

        @Override public Rect bounds(Object span) { return BOUNDS.get(span); }
        @Override public Object preview(Object span) { return POSTERS.get(SOURCES.get(span)); }


        @Override public void attach(Object span, TextView view) {
            String source = SOURCES.get(span);
            if (source == null) return;
            VIEWS.put(span, new WeakReference<>(view));
            InlineMediaTrace.event(view, span, source, "attach", 0);
            if (POSTERS.get(source) == null) {
                WeakHashMap<TextView, Boolean> waiters = POSTER_WAITERS.get(source);
                if (waiters == null) {
                    waiters = new WeakHashMap<>();
                    POSTER_WAITERS.put(source, waiters);
                }
                waiters.put(view, true);
                loadPoster(source);
            }
            view.post(() -> {
                if (!(view.getText() instanceof Spanned)
                        || ((Spanned) view.getText()).getSpanStart(span) < 0) return;
                relayout(view, span, source);
                show(view, span, source, BOUNDS);
            });
        }

        @Override public void tap(TextView view, Object span) {
            InlineMediaTrace.event(view, span, SOURCES.get(span), "viewer_open", 0);
            open(view, SOURCES.get(span));
        }
        @Override public void hold(TextView view, Object span) {
            InlineMediaTrace.event(view, span, SOURCES.get(span), "viewer_peek", 0);
            peek(view, SOURCES.get(span));
        }

        @Override public boolean controls(TextView view, Object span, MotionEvent event) {
            int action = event.getActionMasked();
            if (action != MotionEvent.ACTION_DOWN) {
                if (touching != null) touching.dispatch(event, false);
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) touching = null;
                return true;
            }
            Playback playback = playbackAt(view, event.getRawX(), event.getRawY());
            touching = playback != null && playback.dispatch(event, true) ? playback : null;
            InlineMediaTrace.event(view, span, SOURCES.get(span), "control_down", touching != null ? 1 : 0);
            return touching != null;
        }
    };
    private static final Map<String, int[]> SIZES = new LinkedHashMap<String, int[]>(64, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, int[]> entry) {
            return size() > 64;
        }
    };

    private RedditInlineVideo() {}

    /** The video a link plays in Sync's own player: a Reddit video, or an Imgur video's MP4. */
    public static String playlist(String source) {
        String imgur = ImgurMedia.video(source);
        if (imgur != null) return imgur;
        String link = RedditVideoLinkExtension.fixVideoLink(source);
        return RedditVideoLinkExtension.assetPath(link) == null ? null : link;
    }

    public static void mark(Object span, String source) {
        String link = playlist(source);
        if (link == null) return;
        SOURCES.put(span, link);
        InlineMediaSpans.register(span, SPAN);
        // Imgur keeps a still beside each video.
        String still = ImgurMedia.videoStill(link);
        if (still != null) synchronized (POSTERS) {
            if (!POSTERS.containsKey(link)) POSTERS.put(link, still);
        }
        if (POSTERS.get(link) == null) loadPoster(link);
    }

    private static void loadPoster(String video) {
        if (POSTER_FRAMES.containsKey(video) || !video.contains("HLSPlaylist.m3u8")) return;
        synchronized (POSTER_LOADING) {
            if (POSTER_LOADING.contains(video) || POSTER_LOADING.size() >= 9) return;
            POSTER_LOADING.add(video);
        }
        try {
            POSTER_WORKER.execute(() -> {
                try {
                    Bitmap frame = extractPoster(video.replace("HLSPlaylist.m3u8", "CMAF_220.mp4"));
                    if (frame != null) POSTER_FRAMES.put(video, frame);
                    MAIN.post(() -> {
                        WeakHashMap<TextView, Boolean> waiters = POSTER_WAITERS.remove(video);
                        if (waiters != null)
                            for (TextView view : waiters.keySet()) {
                                InlineMediaTrace.event(view, null, video, "poster_result", frame == null ? 0 : 1);
                                if (frame != null) view.invalidate();
                            }
                    });
                } finally {
                    POSTER_LOADING.remove(video);
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
            POSTER_LOADING.remove(video);
        }
    }

    private static Bitmap extractPoster(String video) {
        MediaMetadataRetriever retriever = null;
        try {
            retriever = new MediaMetadataRetriever();
            retriever.setDataSource(video, new HashMap<>());
            Bitmap frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
            if (frame == null) return null;
            int longest = Math.max(frame.getWidth(), frame.getHeight());
            if (longest <= POSTER_SIZE) return frame;
            float scale = (float) POSTER_SIZE / longest;
            Bitmap scaled = Bitmap.createScaledBitmap(frame,
                    Math.max(1, Math.round(frame.getWidth() * scale)),
                    Math.max(1, Math.round(frame.getHeight() * scale)), true);
            if (scaled != frame) frame.recycle();
            return scaled;
        } catch (RuntimeException ignored) {
            return null;
        } finally {
            if (retriever != null) {
                try { retriever.release(); }
                catch (java.io.IOException | RuntimeException ignored) { }
            }
        }
    }

    public static void open(View view, String video) {
        throw new UnsupportedOperationException("Native Sync link bridge not installed");
    }

    public static void peek(View view, String video) {
        throw new UnsupportedOperationException("Native Sync peek bridge not installed");
    }

    public static String peekPlaylist(String source) {
        return RedditVideoLinkExtension.assetPath(source) == null ? null : source;
    }

    private static Playback playbackAt(TextView view, float rawX, float rawY) {
        ViewGroup feed = InlineMediaHost.find(view);
        Map<Object, Playback> entries = feed == null ? null : ACTIVE.get(feed);
        if (entries == null) return null;
        for (Playback playback : entries.values()) if (playback.contains(rawX, rawY)) return playback;
        return null;
    }

    public static View createNative(Context context) {
        throw new UnsupportedOperationException("Native Sync feed-video bridge not installed");
    }

    public static void playNative(View player, String video) {
        throw new UnsupportedOperationException("Native Sync feed-video bridge not installed");
    }

    public static void pauseNative(View player) {
        throw new UnsupportedOperationException("Native Sync feed-video bridge not installed");
    }

    public static void resumeNative(View player) {
        throw new UnsupportedOperationException("Native Sync feed-video bridge not installed");
    }

    public static void releaseNative(View player) {
        throw new UnsupportedOperationException("Native Sync feed-video bridge not installed");
    }


    public static void show(TextView text, Object span, String video, Map<Object, Rect> bounds) {
        ViewGroup feed = InlineMediaHost.find(text);
        ViewGroup row = InlineMediaHost.row(text);
        if (feed == null || row == null || !row.isAttachedToWindow()) return;
        LinkedHashMap<Object, Playback> entries = ACTIVE.get(feed);
        if (entries == null) {
            entries = new LinkedHashMap<>(4, .75f, true);
            ACTIVE.put(feed, entries);
        }
        Playback current = entries.get(span);
        if (current != null) {
            if (current.video.equals(video) && current.row == row && current.text == text) {
                current.bounds = bounds;
                return;
            }
            current.close();
        }
        for (Playback idle : new ArrayList<>(entries.values())) {
            boolean replaced = idle.row == row && idle.text == text
                    && text.getText() instanceof Spanned
                    && ((Spanned) text.getText()).getSpanStart(idle.span) < 0;
            if (idle.row == row && idle.text == text && idle.video.equals(video)
                    && (!idle.playing || replaced)) {
                InlineMediaTrace.event(text, span, video, "show_transfer", replaced ? 1 : 0);
                idle.rebind(text, span, bounds);
                evict(entries);
                return;
            }
        }
        Playback playback = new Playback(text, span, video, bounds, feed, row);
        if (playback.player == null) {
            InlineMediaTrace.event(text, span, video, "show_denied", 0);
            WeakReference<TextView> waitingText = new WeakReference<>(text);
            WeakReference<Object> waitingSpan = new WeakReference<>(span);
            InlinePlaybackBudget.whenAvailable(() -> {
                TextView view = waitingText.get();
                Object key = waitingSpan.get();
                if (view != null && key != null && view.isAttachedToWindow() && view.isShown()
                        && view.getText() instanceof Spanned
                        && ((Spanned) view.getText()).getSpanStart(key) >= 0)
                    show(view, key, video, bounds);
            });
            return;
        }
        entries.put(span, playback);
        ACTIVE.put(feed, entries);
        InlineMediaTrace.event(text, span, video, "show_created", 0);
        playback.attach();
        evict(entries);
    }

    /**
     * The box a video is shown in at this width: its own proportions, no taller than half the screen
     * (narrowing instead), or 16:9 until they are known.
     */
    private static int[] box(String video, int width) {
        int[] size = size(video);
        if (size == null) return new int[]{width, width * 9 / 16};
        int limit = Resources.getSystem().getDisplayMetrics().heightPixels / 2;
        int height = (int) Math.min((long) width * size[1] / size[0], limit);
        return new int[]{(int) Math.min(width, (long) height * size[0] / size[1]), height};
    }

    /** Lays the span out at its video's box, once its view's width is known. */
    private static void relayout(TextView view, Object span, String source) {
        int gap = (int) (Resources.getSystem().getDisplayMetrics().density * 8);
        int height = box(source, SPAN.width(span, new WeakReference<>(view)))[1] + gap;
        SOURCE_HEIGHTS.put(source, height);
        Integer old = HEIGHTS.put(span, height);
        if (old == null || old != height) view.setText(view.getText());
        else view.invalidate(); // Same height, other width: the box is redrawn at its new width.
    }

    /** Takes a video's proportions from its still when nothing else gave them, and lays it out again. */
    private static void learnSize(Object span, String source, int width, int height) {
        if (width <= 0 || height <= 0) return;
        synchronized (SIZES) { SIZES.put(source, new int[]{width, height}); }

        WeakReference<TextView> ref = VIEWS.get(span);
        TextView view = ref == null ? null : ref.get();
        if (view != null) view.post(() -> {
            if (view.getText() instanceof Spanned && ((Spanned) view.getText()).getSpanStart(span) >= 0)
                relayout(view, span, source);
        });
    }

    public static int[] size(String video) {
        synchronized (SIZES) { return SIZES.get(video); }
    }

    /**
     * Sync's player reports its video's size. An inline video takes the box of those proportions, and
     * its picture is resized with the box: Sync sizes the picture once, from the player's height then.
     */
    public static void videoSize(View player, Object size) {
        int width, height;
        try {
            width = size.getClass().getField("width").getInt(size);
            height = size.getClass().getField("height").getInt(size);
        } catch (ReflectiveOperationException e) {

            return;
        }

        if (width <= 0 || height <= 0) return;
        for (LinkedHashMap<Object, Playback> entries : ACTIVE.values())
            for (Playback playback : entries.values())
                if (playback.player == player) {

                    synchronized (SIZES) { SIZES.put(playback.video, new int[]{width, height}); }
                    fitPicture(player, width, height);
                    TextView text = playback.text;
                    Object span = playback.span;
                    if (text != null) text.post(() -> {
                        if (text.getText() instanceof Spanned
                                && ((Spanned) text.getText()).getSpanStart(span) >= 0)
                            relayout(text, span, playback.video);
                    });
                    return;
                }
    }

    /** Keeps the player's picture at the video's proportions whatever height the player is given. */
    private static void fitPicture(View player, int videoWidth, int videoHeight) {
        View picture = surface(player);
        if (picture == null) return;
        View.OnLayoutChangeListener fit = (view, l, t, r, b, ol, ot, or, ob) -> {
            ViewGroup.LayoutParams params = picture.getLayoutParams();
            int width = (int) ((long) videoWidth * (b - t) / videoHeight);
            if (params != null && params.width != width && b > t) {
                params.width = width;
                picture.post(picture::requestLayout);
            }
        };
        Object previous = player.getTag(PICTURE_FIT);
        if (previous instanceof View.OnLayoutChangeListener)
            player.removeOnLayoutChangeListener((View.OnLayoutChangeListener) previous);
        player.setTag(PICTURE_FIT, fit);
        player.addOnLayoutChangeListener(fit);
    }

    private static View surface(View view) {
        if (view instanceof android.view.SurfaceView) return view;
        if (!(view instanceof ViewGroup)) return null;
        for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
            View found = surface(((ViewGroup) view).getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    public static boolean frameReady(View player) {
        for (LinkedHashMap<Object, Playback> entries : ACTIVE.values())
            for (Playback playback : entries.values())
                if (playback.player == player) {
                    playback.frameReady();
                    return true;
                }
        return false;
    }

    public static void nativeControlClick(View button) {
        ViewParent wrapper = button.getParent();
        ViewParent player = wrapper == null ? null : wrapper.getParent();
        ViewParent host = player == null ? null : player.getParent();
        if (host instanceof ViewGroup && ((ViewGroup) host).getChildCount() > 0
                && ((ViewGroup) host).getChildAt(0) instanceof TextView) {
            InlineMediaTrace.event(((ViewGroup) host).getChildAt(0), null, null,
                    "native_control_click", 0);
        }
    }

    private static void evict(LinkedHashMap<Object, Playback> entries) {
        int idleCount = 0;
        for (Playback playback : entries.values()) if (!playback.playing) idleCount++;
        if (idleCount <= MAX_IDLE) return;
        for (Playback playback : new ArrayList<>(entries.values())) {
            if (!playback.playing) {
                playback.close();
                if (--idleCount <= MAX_IDLE) break;
            }
        }
    }

    private static final class Playback implements ViewTreeObserver.OnPreDrawListener,
            ViewTreeObserver.OnWindowFocusChangeListener, View.OnAttachStateChangeListener {
        TextView text;
        Object span;
        Map<Object, Rect> bounds;
        final String video;
        final ViewGroup feed;
        ViewGroup row;
        final View player;
        ViewTreeObserver observer;
        boolean playing;
        boolean prepared;
        boolean hasFrame;
        boolean surfaceReady;
        boolean awaitingBounds;
        boolean boundsWakeScheduled;
        boolean closed;
        int boundsGeneration;
        String blockedReason;
        private boolean idle() {
            return !playing || !player.getGlobalVisibleRect(new Rect());
        }

        void frameReady() {
            InlineMediaTrace.event(text, span, video, "first_frame", playing ? 1 : 0);
            if (closed || !surfaceReady) return;
            hasFrame = true;
            if (playing && row.isAttachedToWindow()) {
                player.animate().cancel();
                player.setAlpha(1f);
                FRAMES.put(span, true);
                text.invalidate();
            }
        }

        Playback(TextView text, Object span, String video, Map<Object, Rect> bounds,
                 ViewGroup feed, ViewGroup row) {
            this.text = text;
            this.span = span;
            this.video = video;
            this.bounds = bounds;
            this.feed = feed;
            this.row = row;
            if (!InlinePlaybackBudget.claim(this, this::idle, this::close)) {
                player = null;
                return;
            }
            View created = null;
            try {
                created = createNative(text.getContext());
                created.setAlpha(0f);
                player = created;
                observeSurface(created);
            } catch (RuntimeException error) {
                try {
                    if (created != null) releaseNative(created);
                } finally {
                    InlinePlaybackBudget.release(this);
                }
                throw error;
            }
        }

        private void observeSurface(View view) {
            if (view instanceof SurfaceView) {
                ((SurfaceView) view).getHolder().addCallback(new SurfaceHolder.Callback() {
                    @Override public void surfaceCreated(SurfaceHolder holder) {
                        if (closed) return;
                        surfaceReady = true;
                        hasFrame = false;
                        player.setAlpha(0f);
                        if (FRAMES.remove(span) != null) text.invalidate();
                        InlineMediaTrace.event(text, span, video, "surface_created", 0);
                    }
                    @Override public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
                        InlineMediaTrace.event(text, span, video, "surface_changed", 0);
                    }
                    @Override public void surfaceDestroyed(SurfaceHolder holder) {
                        if (closed) return;
                        surfaceReady = false;
                        hasFrame = false;
                        player.setAlpha(0f);
                        if (FRAMES.remove(span) != null) text.invalidate();
                        InlineMediaTrace.event(text, span, video, "surface_destroyed", 0);
                    }
                });
            } else if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) observeSurface(group.getChildAt(i));
            }
        }

        private int[] origin() {
            int[] origin = new int[2];
            row.getLocationOnScreen(origin);
            origin[0] += player.getLeft();
            origin[1] += player.getTop();
            return origin;
        }

        boolean contains(float rawX, float rawY) {
            int[] origin = origin();
            Rect clip = player.getClipBounds();
            return text.isAttachedToWindow() && text.isShown() && clip != null
                    && clip.contains((int) rawX - origin[0], (int) rawY - origin[1]);
        }

        boolean dispatch(MotionEvent event, boolean down) {
            int[] origin = origin();
            MotionEvent local = MotionEvent.obtain(event);
            local.setLocation(event.getRawX() - origin[0], event.getRawY() - origin[1]);
            try {
                if (down) {
                    boolean control = onChildControl((ViewGroup) player, local.getX(), local.getY());
                    Log.d(TAG, "forwarded control hit=" + control);
                    if (!control) return false;
                }
                player.dispatchTouchEvent(local);
                return true;
            } finally {
                local.recycle();
            }
        }

        private static boolean onChildControl(ViewGroup root, float x, float y) {
            for (int i = root.getChildCount() - 1; i >= 0; i--) {
                View child = root.getChildAt(i);
                if (onControl(child, x - child.getLeft(), y - child.getTop())) return true;
            }
            return false;
        }

        private static boolean onControl(View view, float x, float y) {
            if (x < 0 || y < 0 || x >= view.getWidth() || y >= view.getHeight()
                    || view.getVisibility() != View.VISIBLE || view.getAlpha() == 0f) return false;
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = group.getChildCount() - 1; i >= 0; i--) {
                    View child = group.getChildAt(i);
                    if (onControl(child, x - child.getLeft(), y - child.getTop())) return true;
                }
            }
            return view.isClickable() && !(view instanceof SurfaceView);
        }

        void attach() {
            InlineMediaTrace.event(text, span, video, "player_attach", 0);
            row.addOnAttachStateChangeListener(this);
            feed.getViewTreeObserver().addOnWindowFocusChangeListener(this);
            bind(text);
            row.addView(player, new FrameLayout.LayoutParams(0, 0));
            onPreDraw();
        }

        void bind(TextView view) {
            text = view;
            text.addOnAttachStateChangeListener(this);
            observer = text.getViewTreeObserver();
            observer.addOnPreDrawListener(this);
        }

        void rebind(TextView view, Object next, Map<Object, Rect> nextBounds) {
            ViewGroup nextRow = InlineMediaHost.row(view);
            if (nextRow == null || !nextRow.isAttachedToWindow()) {
                close();
                return;
            }
            if (row != nextRow) {
                close();
                return;
            }
            if (text != view) {
                text.removeOnAttachStateChangeListener(this);
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
                bind(view);
            }
            LinkedHashMap<Object, Playback> entries = ACTIVE.get(feed);
            if (entries != null && entries.get(next) != null && entries.get(next) != this) {
                close();
                return;
            }
            if (span != next) {
                if (entries != null && entries.get(span) == this) {
                    entries.remove(span);
                    entries.put(next, this);
                }
                FRAMES.remove(span);
            }
            span = next;
            InlineMediaTrace.event(text, span, video, "player_rebind", playing ? 1 : 0);
            if (hasFrame && playing) FRAMES.put(span, true);
            bounds = nextBounds;
            boundsWakeScheduled = false;
            onPreDraw();
            if (!playing) text.postInvalidateOnAnimation();
        }

        // Regaining focus comes outside a draw pass, and an idle feed would not draw the overlay again.
        @Override public void onWindowFocusChanged(boolean focused) {
            if (focused) {
                onPreDraw();
                feed.invalidate();
            } else {
                freeze();
            }
        }

        @Override public boolean onPreDraw() {
            if (closed) return true;
            if (!feed.hasWindowFocus()) {
                freeze();
                return true;
            }
            if (!row.isAttachedToWindow()) { block("row-detached"); return true; }
            if (!text.isAttachedToWindow()) { block("text-detached"); return true; }
            if (!row.isShown()) { block("row-hidden"); return true; }
            if (!text.isShown()) { block("text-hidden"); return true; }
            if (!(text.getText() instanceof Spanned)
                    || ((Spanned) text.getText()).getSpanStart(span) < 0) {
                if (text.getText() instanceof Spanned) {
                    Spanned content = (Spanned) text.getText();
                    for (ReplacementSpan candidate : content.getSpans(0, content.length(), ReplacementSpan.class)) {
                        if (candidate != span && video.equals(SOURCES.get(candidate))) {
                            rebind(text, candidate, bounds);
                            return true;
                        }
                    }
                }
                block("span-replaced");
                return true;
            }
            Rect shown = new Rect();
            if (!text.getGlobalVisibleRect(shown)) {
                block("offscreen");
                return true;
            }
            Rect drawn = bounds.get(span);
            if (drawn == null) {
                awaitGeometry("bounds");
                return true;
            }
            boundsWakeScheduled = false;
            // getGlobalVisibleRect is in window coordinates.
            int[] textPosition = new int[2];
            int[] rowPosition = new int[2];
            text.getLocationInWindow(textPosition);
            row.getLocationInWindow(rowPosition);
            Rect target = new Rect(drawn);
            target.offset(textPosition[0] + text.getTotalPaddingLeft() - text.getScrollX(),
                    textPosition[1] + text.getTotalPaddingTop() - text.getScrollY());
            if (!shown.intersect(target)) {
                awaitGeometry("clip");
                return true;
            }
            if (awaitingBounds) {
                awaitingBounds = false;
                boundsGeneration++;
                InlineMediaTrace.event(text, span, video, "geometry_recovered", 0);
            }
            shown.offset(-target.left, -target.top);
            player.setClipBounds(shown);
            int left = target.left - rowPosition[0], top = target.top - rowPosition[1];
            boolean moved = player.getLeft() != left || player.getTop() != top
                    || player.getWidth() != target.width() || player.getHeight() != target.height();
            if (moved) {
                FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) player.getLayoutParams();
                params.width = target.width();
                params.height = target.height();
                params.leftMargin = left;
                params.topMargin = top;
                player.setLayoutParams(params);
            }
            blockedReason = null;
            if (!playing) {
                try {
                    boolean resumed = prepared;
                    if (resumed) {
                        if (hasFrame) {
                            FRAMES.put(span, true);
                            player.setAlpha(1f);
                            text.invalidate();
                        }
                        resumeNative(player);
                    } else playNative(player, video);
                    playing = true;
                    prepared = true;
                    InlineMediaTrace.event(text, span, video, resumed ? "play_resume" : "play_start", hasFrame ? 1 : 0);
                    Log.d(TAG, resumed ? "preview resumed" : "preview started");
                } catch (RuntimeException error) {
                    Log.w(TAG, "native feed-video preview failed: " + error.getClass().getSimpleName());
                    close();
                }
            }
            return true;
        }

        private void awaitGeometry(String reason) {
            if (!playing || player.getWidth() == 0) {
                block(reason);
                if ("bounds".equals(reason) && !boundsWakeScheduled) {
                    boundsWakeScheduled = true;
                    text.postInvalidateOnAnimation();
                }
                return;
            }
            if (awaitingBounds) return;
            awaitingBounds = true;
            if (Diagnostics.tracing()) InlineMediaTrace.event(text, span, video, "geometry_wait_" + reason, 0);
            int generation = ++boundsGeneration;
            text.postDelayed(() -> {
                if (generation == boundsGeneration && awaitingBounds) hide(reason);
            }, BOUNDS_GRACE_MS);
        }

        private void block(String reason) {
            if (!playing && !reason.equals(blockedReason)) {
                blockedReason = reason;
                if (Diagnostics.tracing()) InlineMediaTrace.event(text, span, video, "blocked_" + reason, 0);
            }
            hide(reason);
        }

        // A paused player stays in the row while it is attached.
        void hide(String reason) {
            awaitingBounds = false;
            boundsGeneration++;
            player.setClipBounds(new Rect());
            pause(reason);
        }

        // Losing focus (e.g. the viewer opening) keeps the current frame instead of revealing the still.
        private void freeze() {
            if (!playing) return;
            InlineMediaTrace.event(text, span, video, "freeze_focus", hasFrame ? 1 : 0);
            pauseNative(player);
            playing = false;
        }

        void pause(String reason) {
            if (playing) {
                if (Diagnostics.tracing()) InlineMediaTrace.event(text, span, video, "pause_" + reason, hasFrame ? 1 : 0);
                pauseNative(player);
                playing = false;
            }
            player.animate().cancel();
            player.setAlpha(0f);
            if (FRAMES.remove(span) != null) text.invalidate();
        }

        void close() {
            if (closed) return;
            closed = true;
            InlineMediaTrace.event(text, span, video, "player_close", 0);
            awaitingBounds = false;
            boundsGeneration++;
            if (touching == this) touching = null;
            pause("close");
            text.removeOnAttachStateChangeListener(this);
            row.removeOnAttachStateChangeListener(this);
            ViewTreeObserver feedObserver = feed.getViewTreeObserver();
            if (feedObserver.isAlive()) feedObserver.removeOnWindowFocusChangeListener(this);
            if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
            observer = null;
            InlinePlaybackBudget.release(this);
            FRAMES.remove(span);
            releaseNative(player);
            row.removeView(player);
            LinkedHashMap<Object, Playback> entries = ACTIVE.get(feed);
            if (entries != null && entries.get(span) == this) {
                entries.remove(span);
                if (entries.isEmpty()) ACTIVE.remove(feed);
            }
        }

        @Override public void onViewDetachedFromWindow(View view) {
            if (view == row) close();
            else if (view == text) {
                hide("detach");
                if (observer != null && observer.isAlive()) observer.removeOnPreDrawListener(this);
                observer = null;
            }
        }

        @Override public void onViewAttachedToWindow(View view) {
            if (view == text) {
                observer = text.getViewTreeObserver();
                observer.addOnPreDrawListener(this);
                onPreDraw();
            }
        }
    }

    public static void expandPostEmbeds(JSONObject post) {
        if (post == null) return;
        JSONObject metadata = post.optJSONObject("media_metadata");
        if (metadata == null) return;
        String source = post.optString("selftext");
        String postId = post.optString("id");
        for (Iterator<String> keys = metadata.keys(); keys.hasNext(); ) {
            String asset = keys.next();
            JSONObject media = metadata.optJSONObject(asset);
            if (media == null || !"RedditVideo".equals(media.optString("e"))) continue;
            String actual = media.optString("hlsUrl");
            String path = RedditVideoLinkExtension.assetPath(actual);
            if (path == null || !path.endsWith("/asset/" + asset)) continue;
            String poster = media.optString("thumbnailUrl", "");
            if (poster.isEmpty()) {
                JSONObject still = media.optJSONObject("s");
                if (still != null) poster = still.optString("u", "");
            }
            if (poster.isEmpty()) {
                org.json.JSONArray previews = media.optJSONArray("p");
                JSONObject still = previews == null ? null : previews.optJSONObject(0);
                if (still != null) poster = still.optString("u", "");
            }
            if (poster.isEmpty() && metadata.length() == 1 && !source.isEmpty())
                poster = post.optString("thumbnail", "");
            Uri posterUri = Uri.parse(poster.replace("&amp;", "&"));
            String host = posterUri.getHost();
            if ("https".equals(posterUri.getScheme()) && host != null
                    && (host.endsWith(".redd.it") || host.endsWith(".redditmedia.com"))) {
                String normalized = RedditVideoLinkExtension.assetPlaylist(
                        path.split("/")[1], asset);
                POSTERS.put(actual, posterUri.toString());
                if (normalized != null) POSTERS.put(normalized, posterUri.toString());
            }
            int width = media.optInt("x"), height = media.optInt("y");
            if (width > 0 && height > 0) {
                synchronized (SIZES) { SIZES.put(actual, new int[]{width, height}); }
            }
        }
        if (source.indexOf("![video](") < 0) return;
        Matcher matcher = EMBED.matcher(source);
        StringBuffer expanded = new StringBuffer();
        boolean changed = false;
        while (matcher.find()) {
            String asset = matcher.group(1);
            JSONObject media = metadata.optJSONObject(asset);
            String playlist = RedditVideoLinkExtension.assetPlaylist(postId, asset);
            String actual = media == null ? null : media.optString("hlsUrl");
            if (playlist == null || media == null || !"RedditVideo".equals(media.optString("e")) ||
                    !("link/" + postId + "/asset/" + asset).equals(
                            RedditVideoLinkExtension.assetPath(actual))) continue;

            matcher.appendReplacement(expanded, Matcher.quoteReplacement(
                    "![video](" + actual + (matcher.group(2) == null ? "" : matcher.group(2)) + ")"));
            changed = true;
        }
        if (!changed) return;
        matcher.appendTail(expanded);
        try {
            post.put("selftext", expanded.toString());
        } catch (org.json.JSONException ignored) {
        }
    }
}
