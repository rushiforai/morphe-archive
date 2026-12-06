/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.inline;

import app.mix.extension.reddit.Diagnostics;
import app.mix.extension.syncforreddit.media.MediaLinks;
import app.mix.extension.syncforreddit.media.providers.TenorMedia;

import android.content.res.Resources;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;

import android.text.Spanned;
import android.util.Log;
import android.widget.TextView;

import app.mix.extension.syncforreddit.media.cache.MediaCache;
import app.mix.extension.syncforreddit.ui.Shimmer;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;

public final class InlineLinkedImages {
    private static final String TAG = "MixSyncInline";
    private static final int MAX_COMMENT_IMAGE_SIZE_DP = 240;
    private static final int MIN_SIDE_DP = 96;
    private static final int IMAGE_GAP_DP = 8;
    private static final int DEFERRED_WIDTH = Integer.MIN_VALUE;
    /** Reserved width of a box whose image size is unknown: whatever the text is wide. */
    private static final int FULL_WIDTH = Integer.MAX_VALUE;

    private static final String COMMENT_VIEW = "com.laurencedawson.reddit_sync.ui.views.comments.CommentsHtmlTextView";

    /** Reused clip for drawing a still. Draws run on the main thread only. */
    private static final Path CORNERS = new Path();
    private static final Map<Object, Integer> SPANS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Integer> HEIGHTS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final Map<Object, Rect> BOUNDS =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, int[]> VIDEO_SIZES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, WeakReference<TextView>> VIEWS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final Map<Object, String> TARGETS =
            Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Each image or GIF's last laid-out size by its address. Sync rebuilds a comment's spans when
     * its row comes back into view, and the new span takes the old size at once instead of drawing
     * Sync's link preview until its image reloads.
     */
    private static final int REMEMBERED_SIZES = 512;
    private static final Map<Object, String> KEYS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<String, int[]> SIZES = Collections.synchronizedMap(
            new java.util.LinkedHashMap<String, int[]>(64, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, int[]> eldest) {
                    return size() > REMEMBERED_SIZES;
                }
            });
    /**
     * A GIF's own video proportions by address. Its still can be a different rendition with other
     * proportions, and sizing a rebuilt span from the still made the box jump when the GIF started.
     */
    private static final Map<String, int[]> VIDEO_ASPECTS = Collections.synchronizedMap(
            new java.util.LinkedHashMap<String, int[]>(64, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, int[]> eldest) {
                    return size() > REMEMBERED_SIZES;
                }
            });
    /** Addresses whose image failed to load this session, which are left as links. */
    private static final Map<String, Boolean> FAILED = Collections.synchronizedMap(
            new java.util.LinkedHashMap<String, Boolean>(16, .75f, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > REMEMBERED_SIZES;
                }
            });
    /** Drawn width of a span restored from {@link #SIZES}, until its image arrives. */
    private static final Map<Object, Integer> RESERVED = Collections.synchronizedMap(new WeakHashMap<>());
    /** Proportions known before an image loads, so its still is decoded at the box it is shown in. */
    private static final Map<Object, int[]> SHAPES = Collections.synchronizedMap(new WeakHashMap<>());
    /** An animated GIF link, which Sync animates itself and is left to its own request. */
    private static final java.util.regex.Pattern STILL_GIF =
            java.util.regex.Pattern.compile("\\.gif(?:$|[?#])", java.util.regex.Pattern.CASE_INSENSITIVE);

    private InlineLinkedImages() {
    }

    public static String imageUrl(String url, String label, boolean previewsEnabled) {
        if (!previewsEnabled || url == null || label == null || FAILED.containsKey(url)) return null;
        if (TenorMedia.isTenorLanding(url)) return url;
        return MediaLinks.isImage(url) && Uri.parse(url).getQueryParameter("height") == null ? url : null;
    }

    /** A link's own text when it says something other than the address. */
    private static String caption(String url, String label) {
        if (label == null || label.trim().isEmpty()) return null;
        Uri uri = Uri.parse(url);
        Uri shown = Uri.parse(label.trim().replace("&amp;", "&"));
        boolean same = Objects.equals(uri.getScheme(), shown.getScheme())
                && Objects.equals(uri.getHost(), shown.getHost())
                && Objects.equals(uri.getEncodedPath(), shown.getEncodedPath())
                && Objects.equals(uri.getEncodedQuery(), shown.getEncodedQuery())
                && Objects.equals(uri.getEncodedFragment(), shown.getEncodedFragment());
        return same ? null : label.trim();
    }

    /** Images whose links were met in a block of text, waiting for that block to end. */
    private static final Map<Object, List<Pending>> PENDING = new WeakHashMap<>();
    private static final Set<String> BLOCKS = new HashSet<>(Arrays.asList(
            "p", "li", "div", "blockquote", "pre", "td", "th", "h1", "h2", "h3", "h4", "h5", "h6"));
    private static final String OBJECT = "\ufffc";

    private static final class Pending {
        final Object[] spans;
        final boolean replaceable;
        final int end;

        Pending(Object[] spans, boolean replaceable, int end) {
            this.spans = spans;
            this.replaceable = replaceable;
            this.end = end;
        }
    }

    /**
     * An image link stays in its sentence as a link and its image follows the block it is in, so the text
     * and its formatting are left whole.
     */
    public static void deferImage(Object builder, Object[] spans, String linkText, String url) {
        int end = textLength(builder);
        int start = end - linkText.length();
        // A bare address on a line of its own is replaced by its image, as before.
        boolean replaceable = caption(url, linkText) == null
                && (start == 0 || charAt(builder, start - 1) == '\n');
        synchronized (PENDING) {
            List<Pending> pending = PENDING.get(builder);
            if (pending == null) PENDING.put(builder, pending = new ArrayList<>());
            pending.add(new Pending(spans, replaceable, end));
        }
    }

    /** Embedded media with no link text of its own (Giphy, Reddit video), placed like a linked image. */
    public static void deferMedia(Object builder, Object[] spans) {
        synchronized (PENDING) {
            List<Pending> pending = PENDING.get(builder);
            if (pending == null) PENDING.put(builder, pending = new ArrayList<>());
            pending.add(new Pending(spans, false, textLength(builder)));
        }
    }

    /** A block starting or ending: the images of the text before it are placed. */
    public static void blockBoundary(Object builder, String tag) {
        if (tag != null && BLOCKS.contains(tag.toLowerCase(Locale.ROOT))) placeImages(builder);
    }

    public static void placeImages(Object builder) {
        List<Pending> pending;
        synchronized (PENDING) {
            pending = PENDING.remove(builder);
        }
        if (pending == null) return;
        Pending last = pending.get(pending.size() - 1);
        if (last.replaceable && last.end == textLength(builder)) removeLastLink(builder);
        for (Pending image : pending) {
            int length = textLength(builder);
            if (length > 0 && charAt(builder, length - 1) != '\n') appendText(builder, "\n");
            appendStyled(builder, OBJECT, image.spans);
        }
    }

    // Bridges to Sync's spanned-text builder, filled in by the patch.

    private static int textLength(Object builder) {
        throw new IllegalStateException("Sync text builder bridge not installed");
    }

    private static char charAt(Object builder, int index) {
        throw new IllegalStateException("Sync text builder bridge not installed");
    }

    private static void appendText(Object builder, CharSequence text) {
        throw new IllegalStateException("Sync text builder bridge not installed");
    }

    private static void appendStyled(Object builder, String text, Object[] spans) {
        throw new IllegalStateException("Sync text builder bridge not installed");
    }

    /** Removes the newest link and its text, which end the text. */
    private static void removeLastLink(Object builder) {
        throw new IllegalStateException("Sync text builder bridge not installed");
    }

    public static void markSpan(Object span, String url, int width) {
        SPANS.put(span, width);
        boolean comment = requestedInComment(width);
        if (!restore(span, url, comment) && !predict(span, url, width)) placeholder(span, comment);
    }

    /**
     * A full-width 16:9 box for an image whose size isn't known yet, in posts and comments alike, so
     * Sync's link preview never shows.
     */
    private static void placeholder(Object span, boolean comment) {
        int width = availableWidth(null, false);
        int height = Math.max(1, Math.min(width * 9 / 16, heightLimit(comment)));
        HEIGHTS.put(span, height + gap());
        RESERVED.put(span, FULL_WIDTH);
    }

    /**
     * An image that won't load gives its space back to Sync, which shows the link instead, and stays a
     * link when its text is rebuilt rather than loading and failing again.
     */
    static void loadFailed(Object span) {
        String url = KEYS.get(span);
        if (url != null) FAILED.put(url, Boolean.TRUE);
        if (RESERVED.remove(span) == null) return;
        HEIGHTS.remove(span);
        WeakReference<TextView> viewRef = VIEWS.get(span);
        TextView view = viewRef == null ? null : viewRef.get();
        if (view != null) view.post(() -> view.setText(view.getText()));
    }

    public static void markTenor(Object span, String source) {
        if (!TenorMedia.isTenorLanding(source)) return;
        // Sync asks for the preview after the span is bound to its view, so whether it sits in a
        // post or a comment is known by now. Sizing it as a comment made post GIFs grow on play.
        Integer requested = SPANS.get(span);
        WeakReference<TextView> view = VIEWS.get(span);
        boolean comment = view != null && view.get() != null ? isCommentView(view)
                : requested == null || requestedInComment(requested);
        SPANS.put(span, DEFERRED_WIDTH);
        TARGETS.put(span, source);
        if (restore(span, source, comment)) return;
        int[] dimensions = tenorDimensions(source);
        if (dimensions != null) {
            int width = view != null && view.get() != null ? availableWidth(view, comment)
                    : comment ? commentLimit() : Resources.getSystem().getDisplayMetrics().widthPixels;
            int[] size = box(width, dimensions[0], dimensions[1], comment);
            VIDEO_SIZES.put(span, size);
            HEIGHTS.put(span, size[1] + gap());
        }
    }

    /** Trace: a span bound (flags 1 = off screen, i.e. laid out ahead). */
    public static void bound(Object span, TextView view) {
        if (!Diagnostics.tracing()) return;
        InlineMediaTrace.event(view, span, KEYS.get(span), "span_bound", view.getGlobalVisibleRect(new Rect()) ? 0 : 1);
    }

    public static void markVideo(Object span, String target, boolean animate, String poster) {
        SPANS.put(span, 0);
        TARGETS.put(span, animate ? target : null);
        if (!restore(span, target, true) && !predict(span, poster, 0)) placeholder(span, true);
    }

    /**
     * Sizes a span from its prefetched file before the first layout, as a comment image, so the
     * row doesn't grow when the image loads. A file not downloaded yet leaves it to the load.
     */
    private static boolean predict(Object span, String url, int requested) {
        File file = MediaCache.cached(url);
        if (file == null) return false;
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(file.getPath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false;
        boolean comment = requestedInComment(requested);
        int width = comment ? requested > 0 ? Math.min(requested, commentLimit()) : commentLimit()
                : requested > 0 ? requested : availableWidth(null, false);
        int[] box = box(width, bounds.outWidth, bounds.outHeight, comment);
        HEIGHTS.put(span, box[1] + gap());
        RESERVED.put(span, box[0]);
        SHAPES.put(span, new int[]{bounds.outWidth, bounds.outHeight});
        return true;
    }

    /** Remembered sizes are kept apart for posts and comments, which show media at different widths. */
    private static String sizeKey(String url, boolean comment) {
        return comment ? url : "post|" + url;
    }

    /** Gives a new span its address's remembered size, returning whether there was one. */
    private static boolean restore(Object span, String url, boolean comment) {
        if (url == null) return false;
        KEYS.put(span, url);
        int[] size = SIZES.get(sizeKey(url, comment));
        if (size == null) return false;
        SPANS.put(span, size[0]);
        HEIGHTS.put(span, size[1]);
        RESERVED.put(span, size[2]);
        SHAPES.put(span, new int[]{size[3], size[4]});
        // Not the video size: a span with one skips onLoaded, which is what starts its playback.
        return true;
    }

    /** Remembers a span's laid-out size and its media's proportions under its address. */
    private static void remember(Object span, int drawnWidth, int[] media) {
        String url = KEYS.get(span);
        Integer spanWidth = SPANS.get(span);
        Integer height = HEIGHTS.get(span);
        if (url == null || spanWidth == null || spanWidth == DEFERRED_WIDTH || height == null) return;
        String key = sizeKey(url, inComment(span, spanWidth));
        int[] size = {spanWidth, height, drawnWidth, media[0], media[1]};
        // draw() runs every frame, so only a changed size is stored.
        if (!java.util.Arrays.equals(size, SIZES.get(key))) SIZES.put(key, size);
    }

    public static boolean isInline(Object span) {
        return SPANS.containsKey(span);
    }

    public static Object previewUrl(Object span, Object nativeUrl, String source) {
        if (!TARGETS.containsKey(span) && TenorMedia.isTenorPage(source)) {
            if (TenorMedia.isTenorLanding(source)) markTenor(span, source);
            else {
                TARGETS.put(span, source);
                SPANS.put(span, DEFERRED_WIDTH);
            }
        }
        if (VIEWS.containsKey(span) && !InlineVideoPlayer.hasPlayback(span))
            TenorMedia.replayInline(source);
        if (TARGETS.containsKey(span)) return source;
        // Sync asks Imgur for a reduced copy (640 px at most), which a tall image is stretched from. The
        // original, when it was downloaded ahead, costs nothing and stays sharp.
        return source != null && !STILL_GIF.matcher(source).find() && MediaCache.cached(source) != null
                ? source : nativeUrl;
    }

    public static void viewAttached(Object span, TextView view) {
        VIEWS.put(span, new WeakReference<>(view));
        bound(span, view);
        String source = TARGETS.get(span);
        if (source != null) {
            int[] dimensions = tenorDimensions(source);
            if (dimensions != null) {
                Integer previousHeight = HEIGHTS.get(span);
                videoSize(view, span, dimensions[0], dimensions[1], false);
                if (previousHeight != null && !previousHeight.equals(HEIGHTS.get(span))) {
                    // Trace: a Tenor span resized once its view is known (flags = height change in px).
                    InlineMediaTrace.event(view, span, source, "attach_resize", HEIGHTS.get(span) - previousHeight);
                    view.post(() -> {
                        if (view.getText() instanceof Spanned
                                && ((Spanned) view.getText()).getSpanStart(span) >= 0)
                            view.setText(view.getText());
                    });
                }
            }
        }
        if (!InlineVideoPlayer.hasPlayback(span)) TenorMedia.replayInline(source);
    }

    public static boolean ignoreVideoFailure(Object span) {
        String source = TARGETS.get(span);
        return source != null && TenorMedia.isTenorLanding(source);
    }

    public static void videoReady(String source, String video, int width, int height) {
        ArrayList<Map.Entry<Object, WeakReference<TextView>>> pending = new ArrayList<>();
        synchronized (VIEWS) {
            for (Map.Entry<Object, WeakReference<TextView>> entry : VIEWS.entrySet()) {
                String target = TARGETS.get(entry.getKey());
                if (source.equals(target)) pending.add(new java.util.AbstractMap.SimpleEntry<>(
                        entry.getKey(), entry.getValue()));
            }
        }
        for (Map.Entry<Object, WeakReference<TextView>> entry : pending) {
            Object span = entry.getKey();
            TextView view = entry.getValue().get();
            if (view == null) continue;
            view.post(() -> {
                if (!(view.getText() instanceof Spanned)
                        || ((Spanned) view.getText()).getSpanStart(span) < 0) return;
                if (!VIDEO_SIZES.containsKey(span)) {
                    SPANS.put(span, 0);
                    int[] known = tenorDimensions(source);
                    videoSize(view, span, known != null ? known[0] : width, known != null ? known[1] : height);
                }
                InlineVideoPlayer.showLoop(view, span, video, BOUNDS);
            });
        }
    }

    public static String holdUrl(Object span, String source) {
        if (!TARGETS.containsKey(span)) return source;
        return TenorMedia.holdUrl(source);
    }

    static Rect bounds(Object span) {
        return BOUNDS.get(span);
    }

    static void tap(TextView view, Object span) {
        if (TARGETS.containsKey(span)) Log.d(TAG, "preview=tap");
        TenorMedia.clickImage(view, span);
    }

    static void hold(TextView view, Object span) {
        if (TARGETS.containsKey(span)) Log.d(TAG, "preview=hold");
        TenorMedia.holdImage(view, span);
    }

    // Trace: a GIF span drawn with no player, logged on change (flags: 1 still loaded, 2 attached,
    // 4 has a player).
    private static final Map<Object, Integer> NO_PLAYER = Collections.synchronizedMap(new WeakHashMap<>());
    private static void traceNoPlayer(Object span, TextView view, int still) {
        if (!Diagnostics.tracing()) return;
        int flags = still | (view.isAttachedToWindow() ? 2 : 0) | (InlineVideoPlayer.hasPlayback(span) ? 4 : 0);
        Integer previous = NO_PLAYER.put(span, flags);
        if (previous == null || previous != flags) InlineMediaTrace.event(view, span, KEYS.get(span), "draw_player", flags);
    }

    // Trace: an animated still's state each time it is drawn, logged when it changes.
    // flags: 1 running, 2 has callback, 4 callback is this text, 8 visible, 16 on screen.
    private static final Map<Drawable, Integer> ANIMATED = Collections.synchronizedMap(new WeakHashMap<>());
    private static void traceAnimated(Object span, Drawable image, TextView view) {
        if (!Diagnostics.tracing()) return;
        Drawable.Callback callback = image.getCallback();
        int flags = (((android.graphics.drawable.Animatable) image).isRunning() ? 1 : 0)
                | (callback != null ? 2 : 0) | (callback != null && callback == view ? 4 : 0)
                | (image.isVisible() ? 8 : 0)
                | (view != null && view.getGlobalVisibleRect(new Rect()) ? 16 : 0);
        Integer previous = ANIMATED.put(image, flags);
        if (previous != null && previous == flags) return;
        if (view != null) InlineMediaTrace.event(view, span, KEYS.get(span), "anim_drawn", flags);
        else InlineMediaTrace.unbound(span, KEYS.get(span), "anim_drawn", flags);
    }

    // Trace: what a span draws, logged when it changes. 1 empty reserved space, 2 still,
    // 3 left to the playing GIF, 4 left to Sync, 5 sized but no still yet (empty).
    private static final Map<Object, Integer> DRAWN = Collections.synchronizedMap(new WeakHashMap<>());
    private static void traceDraw(Object span, int state) {
        if (!Diagnostics.tracing()) return;
        WeakReference<TextView> traced = VIEWS.get(span);
        TextView view = traced == null ? null : traced.get();
        if (view == null) {
            // Drawn before Sync gave the span its view: flags state*100 + GIF 10 + 9 (unknown screen).
            int code = state * 100 + (TARGETS.get(span) != null ? 10 : 0) + 9;
            if (state == 3) InlineMediaTrace.unbound(span, KEYS.get(span), "black_gap", InlineVideoPlayer.textureGap(span));
            Integer previous = DRAWN.put(span, code);
            if (previous == null || previous != code) InlineMediaTrace.unbound(span, KEYS.get(span), "draw_state", code);
            return;
        }
        boolean onScreen = view.getGlobalVisibleRect(new Rect());
        // +64 when Android reports the text off screen (it may still be drawn, e.g. while detaching).
        int gap = state == 3 ? InlineVideoPlayer.textureGap(span) : 0;
        if (gap != 0 && !onScreen) gap += 64;
        int code = state * 100 + (TARGETS.get(span) != null ? 10 : 0) + (onScreen ? 1 : 0);
        // On screen, left to the player, and the player view isn't showing: the black box.
        if (gap != 0) InlineMediaTrace.event(view, span, KEYS.get(span), "black_gap", gap);
        Integer previous = DRAWN.put(span, code);
        if (previous != null && previous == code) return;
        InlineMediaTrace.event(view, span, KEYS.get(span), "draw_state", code);
    }

    public static int requestWidth(Object span, WeakReference<?> viewRef) {
        Object requestedIn = viewRef == null ? null : viewRef.get();
        if (requestedIn instanceof TextView && Diagnostics.tracing()) InlineMediaTrace.event((TextView) requestedIn, span, KEYS.get(span),
                "still_request", ((TextView) requestedIn).getGlobalVisibleRect(new Rect()) ? 1 : 0);
        int[] box = requestBox(span, viewRef);
        return box == null ? 0 : box[0];
    }

    /** The height to decode a still at: its box when the proportions are known, else a square. */
    public static int requestHeight(Object span, WeakReference<?> viewRef) {
        int[] box = requestBox(span, viewRef);
        return box == null ? 0 : box[1];
    }

    /**
     * Whether the still is decoded cropped to its known box, as {@link #place} shows tall media. Wider
     * media is shown whole, so it is decoded to fit inside.
     */
    public static boolean decodesToBox(Object span) {
        int[] shape = SHAPES.get(span);
        return shape != null && shape[1] > shape[0];
    }

    private static int[] requestBox(Object span, WeakReference<?> viewRef) {
        int width = widthOf(span, viewRef);
        if (width == DEFERRED_WIDTH) return null;
        boolean comment = inComment(span, width);
        int available = availableWidth(viewRef, comment);
        if (comment && width > 0) available = Math.min(width, available);
        int[] shape = SHAPES.get(span);
        return shape == null ? new int[]{available, available} : box(available, shape[0], shape[1], comment);
    }

    public static void chooseHeight(Object span, Paint.FontMetricsInt metrics) {
        Integer height = HEIGHTS.get(span);
        if (height == null || height <= 0) return;
        metrics.ascent = Math.min(metrics.ascent, -height);
        metrics.top = Math.min(metrics.top, -height);
    }

    public static int draw(Object span, Drawable image, Canvas canvas,
                           int left, int right, int top) {
        Integer spanWidth = SPANS.get(span);
        if (spanWidth == null) {
            traceDraw(span, 4);
            return 0;
        }
        int width = right - left;
        // Comments cap their media, while a post body shows it at full width, keeping its aspect ratio.
        boolean comment = inComment(span, spanWidth);
        if (comment) width = Math.min(width, commentLimit());
        int[] videoSize = VIDEO_SIZES.get(span);
        Integer reserved = image == null && videoSize == null ? RESERVED.get(span) : null;
        if (reserved != null) {
            // Keeps the remembered space until the image loads, so Sync's link preview never shows.
            Integer height = HEIGHTS.get(span);
            if (height == null) return 0;
            int drawn = reserved == FULL_WIDTH ? right - left : Math.max(1, Math.min(width, reserved));
            BOUNDS.put(span, new Rect(left, top + gap(), left + drawn, top + height));
            traceDraw(span, 1);
            drawPlaceholder(span, canvas, left, top + gap(), drawn, height - gap());
            return drawn;
        }
        boolean noPoster = image == null && ignoreVideoFailure(span);
        int[] aspect = noPoster || videoSize != null ? null : aspect(span, image);
        int[] box = videoSize != null ? new int[]{Math.min(width, videoSize[0]), videoSize[1]}
                : noPoster ? new int[]{width, width * 9 / 16}
                : aspect == null || width <= 0 ? null : box(width, aspect[0], aspect[1], comment);
        if (box == null) {
            traceDraw(span, 4);
            return 0;
        }
        int imageWidth = box[0];
        int height = box[1];
        BOUNDS.put(span, new Rect(left, top + gap(), left + imageWidth, top + gap() + height));
        if (image != null) {
            RESERVED.remove(span);
            remember(span, imageWidth, aspect != null ? aspect : box);
        }

        if (noPoster) {
            traceDraw(span, 5);
            return imageWidth;
        }
        String video = videoUrl(span);
        WeakReference<TextView> viewRef = VIEWS.get(span);
        TextView view = viewRef == null ? null : viewRef.get();
        if (video != null && view != null && view.isAttachedToWindow()
                && InlineVideoPlayer.readyFor(view, video)) {
            InlineVideoPlayer.showLoop(view, span, video, BOUNDS);
        } else if (video != null && view != null) {
            traceNoPlayer(span, view, image == null ? 0 : 1);
        }
        // A remembered video size can arrive before its poster, so the space is held until then.
        if (image == null) {
            traceDraw(span, 5);
            drawPlaceholder(span, canvas, left, top + gap(), imageWidth, height);
            return imageWidth;
        }
        traceDraw(span, 2);
        if (image instanceof android.graphics.drawable.Animatable) traceAnimated(span, image, view);
        canvas.save();
        canvas.translate(left, top + gap());
        Rect placed = place(image.getIntrinsicWidth(), image.getIntrinsicHeight(), imageWidth, height);
        // Rounded here in screen pixels, so the still and the player over it share one shape.
        float radius = Resources.getSystem().getDisplayMetrics().density * InlineVideoPlayer.CORNER_RADIUS_DP;
        CORNERS.rewind();
        CORNERS.addRoundRect(Math.max(0, placed.left), Math.max(0, placed.top), Math.min(imageWidth, placed.right),
                Math.min(height, placed.bottom), radius, radius, Path.Direction.CW);
        canvas.clipPath(CORNERS);
        image.setBounds(placed);
        image.draw(canvas);
        canvas.restore();
        return imageWidth;
    }

    /** A faint box in the text's colour with a slow highlight passing across it. */
    private static void drawPlaceholder(Object span, Canvas canvas, int left, int top, int width, int height) {
        WeakReference<TextView> viewRef = VIEWS.get(span);
        drawLoading(viewRef == null ? null : viewRef.get(), canvas, left, top, width, height);
    }

    /** The loading box every inline media shows until it has a picture. */
    public static void drawLoading(TextView view, Canvas canvas, int left, int top, int width, int height) {
        if (width <= 0 || height <= 0) return;
        int color = view != null ? view.getCurrentTextColor() : Color.GRAY;
        float radius = Resources.getSystem().getDisplayMetrics().density * InlineVideoPlayer.CORNER_RADIUS_DP;
        Shimmer.draw(canvas, color, left, top, width, height, radius, false);
        if (view != null) view.postInvalidateOnAnimation();
    }

    public static void onLoaded(Object span, Drawable image, WeakReference<?> viewRef) {
        Object loadedIn = viewRef == null ? null : viewRef.get();
        if (loadedIn instanceof TextView && Diagnostics.tracing()) InlineMediaTrace.event((TextView) loadedIn, span, KEYS.get(span),
                "still_loaded", ((TextView) loadedIn).getGlobalVisibleRect(new Rect()) ? 1 : 0);
        if (loadedIn instanceof TextView) AnimatedImages.track((TextView) loadedIn, image);
        // Trace: why a loaded still did or didn't hand its GIF to the player (flags = reason).
        TextView traced = loadedIn instanceof TextView ? (TextView) loadedIn : null;
        if (VIDEO_SIZES.containsKey(span)) {
            if (traced != null && videoUrl(span) != null) InlineMediaTrace.event(traced, span, KEYS.get(span), "load_skip", 1);
            return;
        }
        int width = widthOf(span, viewRef);
        if (width == DEFERRED_WIDTH || viewRef == null) {
            if (traced != null && videoUrl(span) != null) InlineMediaTrace.event(traced, span, KEYS.get(span), "load_skip", 2);
            return;
        }
        boolean comment = isCommentView(viewRef);
        int maxWidth = availableWidth(viewRef, comment);
        if (comment && width > 0) maxWidth = Math.min(width, maxWidth);
        int[] aspect = aspect(span, image);
        int height = aspect == null || maxWidth <= 0 ? 0 : box(maxWidth, aspect[0], aspect[1], comment)[1];

        if (height <= 0) {
            if (traced != null && videoUrl(span) != null) InlineMediaTrace.event(traced, span, KEYS.get(span), "load_skip", 3);
            return;
        }
        SPANS.put(span, comment ? Math.max(width, 0) : -1);
        Integer previous = HEIGHTS.put(span, height + gap());
        // A remembered size that still fits only needs a redraw, not a new layout.
        boolean sameSize = previous != null && previous == height + gap();
        Object view = viewRef.get();
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            String playback = videoUrl(span);
            text.post(() -> {
                if (sameSize) text.invalidate();
                else text.setText(text.getText());
                if (playback != null) InlineMediaTrace.event(text, span, KEYS.get(span), "load_show", sameSize ? 1 : 0);
                if (playback != null) InlineVideoPlayer.showLoop(text, span, playback, BOUNDS);
            });
        }
    }

    private static String videoUrl(Object span) {
        String source = TARGETS.get(span);
        String video = source == null ? null : TenorMedia.inlineVideo(source);
        return video == null && source != null && !TenorMedia.isTenorPage(source) ? source : video;
    }

    /** The size the player decoded, remembered so a rebuilt span is laid out at it from the start. */
    static void videoMeasured(TextView text, Object span, int videoWidth, int videoHeight) {
        String key = KEYS.get(span);
        if (key != null && videoWidth > 0 && videoHeight > 0)
            VIDEO_ASPECTS.put(key, new int[]{videoWidth, videoHeight});
        videoSize(text, span, videoWidth, videoHeight, true);
    }

    /** Tenor's page gives its still's size. A GIF that has played once uses its own. */
    private static int[] tenorDimensions(String source) {
        // Other GIFs must not get a video size here: a span with one skips onLoaded, which starts playback.
        if (!TenorMedia.isTenorLanding(source)) return null;
        int[] video = VIDEO_ASPECTS.get(source);
        return video != null ? video : TenorMedia.inlineDimensions(source);
    }

    static void videoSize(TextView text, Object span, int videoWidth, int videoHeight) {
        videoSize(text, span, videoWidth, videoHeight, true);
    }

    static void videoSize(TextView text, Object span, int videoWidth, int videoHeight,
                          boolean relayout) {
        if (videoWidth <= 0 || videoHeight <= 0) return;
        WeakReference<TextView> viewRef = new WeakReference<>(text);
        boolean comment = isCommentView(viewRef);
        int width = availableWidth(viewRef, comment);
        Integer requested = SPANS.get(span);
        if (comment && requested != null && requested > 0) width = Math.min(width, requested);
        int[] size = box(width, videoWidth, videoHeight, comment);
        int height = size[1];
        VIDEO_SIZES.put(span, size);
        Integer old = HEIGHTS.get(span);
        if (old == null || height + gap() != old) {
            HEIGHTS.put(span, height + gap());
            // Trace: a video span resized after layout (flags = height change in px, 0 = first size).
            if (relayout) InlineMediaTrace.event(text, span, KEYS.get(span), "video_resize",
                    old == null ? 0 : height + gap() - old);
            if (relayout) text.setText(text.getText());
        } else if (relayout) {
            text.invalidate();
        }
    }

    /**
     * The box media of these proportions is shown in: the width available, no taller than the height
     * limit, and never thinner than {@value #MIN_SIDE_DP} dp either way, so a very tall or very wide
     * image is cropped to its middle rather than shown as a sliver.
     */
    private static int[] box(int available, int mediaWidth, int mediaHeight, boolean comment) {
        int limit = heightLimit(comment);
        int height = (int) Math.min((long) available * mediaHeight / mediaWidth, limit);
        int width = (int) Math.min(available, (long) height * mediaWidth / mediaHeight);
        int min = (int) (Resources.getSystem().getDisplayMetrics().density * MIN_SIDE_DP);
        return new int[]{Math.max(width, Math.min(min, available)), Math.max(height, Math.min(min, limit))};
    }

    /**
     * Where media of these proportions is drawn in its box, centred. Media wider than the box, which a
     * wide image held to the minimum height is, is shown whole. Taller media fills the box and its
     * middle is shown, so a very tall image isn't a sliver.
     */
    static Rect place(int mediaWidth, int mediaHeight, int width, int height) {
        if (mediaWidth <= 0 || mediaHeight <= 0) return new Rect(0, 0, width, height);
        boolean wider = (long) mediaWidth * height > (long) width * mediaHeight;
        float scale = wider ? (float) width / mediaWidth : Math.max((float) width / mediaWidth, (float) height / mediaHeight);
        int drawnWidth = Math.round(mediaWidth * scale);
        int drawnHeight = Math.round(mediaHeight * scale);
        int left = (width - drawnWidth) / 2;
        int top = (height - drawnHeight) / 2;
        return new Rect(left, top, left + drawnWidth, top + drawnHeight);
    }

    private static int widthOf(Object span, WeakReference<?> viewRef) {
        Integer width = SPANS.get(span);
        if (width == null) return DEFERRED_WIDTH;
        if (width != DEFERRED_WIDTH) return width;
        if (viewRef == null || viewRef.get() == null) return DEFERRED_WIDTH;
        int resolved = isCommentView(viewRef) ? 0 : -1;
        SPANS.put(span, resolved);
        return resolved;
    }

    private static int gap() {
        return (int) (Resources.getSystem().getDisplayMetrics().density * IMAGE_GAP_DP);
    }

    /** Whether a span sits in a comment. Before its view is known, Sync's requested width tells. */
    private static boolean inComment(Object span, int spanWidth) {
        WeakReference<TextView> view = VIEWS.get(span);
        return view != null && view.get() != null ? isCommentView(view) : requestedInComment(spanWidth);
    }

    /**
     * Whether Sync's requested width is a comment's. A comment asks for its image width, which is within
     * the comment limit. A post body asks for -1 or for its full text width.
     */
    private static boolean requestedInComment(int width) {
        return width != -1 && width <= commentLimit();
    }

    private static boolean isCommentView(WeakReference<?> viewRef) {
        Object view = viewRef == null ? null : viewRef.get();
        for (Class<?> type = view == null ? null : view.getClass(); type != null; type = type.getSuperclass()) {
            if (COMMENT_VIEW.equals(type.getName())) return true;
        }
        return false;
    }

    private static int commentLimit() {
        return (int) (Resources.getSystem().getDisplayMetrics().density * MAX_COMMENT_IMAGE_SIZE_DP);
    }

    private static int availableWidth(WeakReference<?> viewRef, boolean comment) {
        Object view = viewRef == null ? null : viewRef.get();
        int width = 0;
        if (view instanceof TextView) {
            TextView text = (TextView) view;
            width = text.getWidth() - text.getPaddingLeft() - text.getPaddingRight();
        }
        if (width <= 0) width = Resources.getSystem().getDisplayMetrics().widthPixels * 9 / 10;
        return comment ? Math.min(width, commentLimit()) : width;
    }

    /**
     * The proportions a span is drawn at: its GIF's video when known, then the image's own when known
     * before it loaded, as a decoded still can be a pixel off them, otherwise its still.
     */
    private static int[] aspect(Object span, Drawable image) {
        String key = KEYS.get(span);
        int[] video = key == null ? null : VIDEO_ASPECTS.get(key);
        if (video != null) return video;
        int[] shape = SHAPES.get(span);
        if (shape != null && image != null) return shape;
        if (image == null || image.getIntrinsicWidth() <= 0 || image.getIntrinsicHeight() <= 0) return null;
        return new int[]{image.getIntrinsicWidth(), image.getIntrinsicHeight()};
    }

    /** Half the screen tall at most. Comments also stay within their image size. */
    private static int heightLimit(boolean comment) {
        int half = Resources.getSystem().getDisplayMetrics().heightPixels / 2;
        return comment ? Math.min(commentLimit(), half) : half;
    }
}
