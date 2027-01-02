/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/7249
 * Copyright (C) 2026 lavin33
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.patches.feed;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.DrawableWrapper;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.view.ViewGroup;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Pattern;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.GlassThumbnailBadgesPatch;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard.Image;
import app.morphe.extension.youtube.patches.utils.NativeFeedCard.ShortsBinding;

/** Provenance of successful RenderNext and Litho deliveries, independent of the current view owner. */
public final class ShortsImageProof {
    public interface Target {
        @Nullable String rvxSource();
        boolean rvxProcessorOnly();
    }

    public interface LithoTarget {
        @Nullable String rvxLithoSource();
    }

    public interface Pixels {
        Bitmap rvxBitmap();
    }

    private static final Pattern THUMBNAIL = Pattern.compile(
            "^(?i:(?:https?:)?//(?:[a-z0-9-]+\\.)*(?:ytimg\\.com|youtube\\.com))"
                    + "/vi(?:_\\w+)?/([A-Za-z0-9_-]{11})/");
    private static final Map<Bitmap, ShortsImageProof> bitmaps = new WeakHashMap<>();
    private static final Map<Drawable, Delivery> deliveries = new WeakHashMap<>();
    private static final ShortsImageProof INVALID = new ShortsImageProof(null, 0, null);

    // Drawable subclasses may implement value equality. An equal wrapper is not the delivered object.
    private static final class Delivery extends WeakReference<Drawable> {
        final ShortsImageProof claim;

        Delivery(Drawable image, ShortsImageProof claim) {
            super(image);
            this.claim = claim;
        }
    }

    private final WeakReference<Bitmap> bitmap;
    private final int generation;
    @Nullable private final ShortsImageProof destination;
    @Nullable final String videoId;
    private volatile boolean conflict;

    private ShortsImageProof(@Nullable Bitmap bitmap, int generation, @Nullable String videoId) {
        this.bitmap = new WeakReference<>(bitmap);
        this.generation = generation;
        this.videoId = videoId;
        destination = null;
    }

    // Give each completed transition its own revocable lease without revoking the delivered image.
    private ShortsImageProof(ShortsImageProof destination) {
        this.destination = destination;
        bitmap = destination.bitmap;
        generation = destination.generation;
        videoId = destination.videoId;
    }

    @Nullable
    private static Bitmap pixels(Drawable image) {
        if (image instanceof Pixels processed) return processed.rvxBitmap();
        return image instanceof BitmapDrawable plain ? plain.getBitmap() : null;
    }

    /** Called on Glide success after processing, before either transition or direct delivery. No view access. */
    public static void onDelivered(Object receiver, Drawable image) {
        if (!ShortsDurationPatch.ENABLED || !(receiver instanceof Target target)) return;
        String url = target.rvxSource();
        // Only the explicit zero-source processor contract denotes styling, not a small or opaque bitmap.
        if (url != null || target.rvxProcessorOnly()) record(image, url);
    }

    /** Only the successful Litho target has both the selected source and the final processed drawable. */
    public static void onLithoDelivered(Object receiver, Drawable image) {
        if (!ShortsDurationPatch.ENABLED || !(receiver instanceof LithoTarget target)
                || !(image instanceof Pixels || image instanceof BitmapDrawable)) return;
        String url = target.rvxLithoSource();
        if (url != null) record(image, url);
    }

    private static void record(Drawable image, @Nullable String url) {
        if (url != null && url.indexOf("/vi") < 0) return;
        Bitmap bitmap = pixels(image);
        if (bitmap == null || bitmap.isRecycled()) return;
        String id;
        if (url == null) {
            id = null;
        } else {
            var match = THUMBNAIL.matcher(url);
            if (!match.find()) return;
            id = match.group(1);
        }
        int generation = bitmap.getGenerationId();
        synchronized (bitmaps) {
            ShortsImageProof claim = bitmaps.get(bitmap);
            if (claim == null || claim.generation != generation) {
                claim = new ShortsImageProof(bitmap, generation, id);
                bitmaps.put(bitmap, claim);
            } else if (!java.util.Objects.equals(id, claim.videoId)) {
                // Two owners for unchanged pixels invalidate both, including any outstanding dwell or fetch.
                claim.conflict = true;
            }
            Delivery prior = deliveries.get(image);
            if (prior == null || prior.claim != claim || prior.get() != image) {
                if (prior != null && prior.get() != image) deliveries.remove(image);
                deliveries.put(image, new Delivery(image, claim));
            }
        }
    }

    boolean current() {
        if (conflict) return false;
        if (destination != null) return destination.current();
        Bitmap content = bitmap.get();
        return content != null && !content.isRecycled() && generation == content.getGenerationId();
    }

    boolean styling() {
        return videoId == null && current();
    }

    /** Injection point at the stock Glide transition constructor, not at generic drawable setters. */
    public static TransitionDrawable transition(Drawable[] layers, Object adapter) {
        if (adapter instanceof Target && ShortsDurationPatch.ENABLED && of(layers[1]) != null) {
            return new Crossfade(layers);
        }
        return new TransitionDrawable(layers);
    }

    // RenderNext keeps this wrapper mounted. Time since delivery says nothing about time on screen:
    // TransitionDrawable starts its clock on the first draw, invalidates itself on every unfinished
    // frame, and draws only the destination on the completed frame when cross-fading is enabled.
    private static final class Crossfade extends TransitionDrawable {
        private final Drawable incoming;
        @Nullable private final ShortsImageProof delivered;
        @Nullable private volatile ShortsImageProof shown;
        @Nullable private WeakReference<ViewGroup> root;
        @Nullable private WeakReference<Image> image;
        @Nullable private WeakReference<ShortsBinding> owner;
        private boolean forward;
        private boolean invalidated;

        Crossfade(Drawable[] layers) {
            super(layers);
            incoming = layers[1];
            delivered = incoming instanceof Crossfade ? null : of(incoming);
        }

        private void revoke() {
            ShortsImageProof frame = shown;
            if (frame != null) {
                frame.conflict = true;
                shown = null;
            }
            forward = false;
            invalidated = true;
        }

        @Override public void startTransition(int durationMillis) {
            revoke();
            forward = true;
            super.startTransition(durationMillis);
        }

        @Override public void resetTransition() {
            revoke();
            super.resetTransition();
        }

        @Override public void reverseTransition(int duration) {
            revoke();
            super.reverseTransition(duration);
        }

        @Override public void setCrossFadeEnabled(boolean enabled) {
            if (!enabled) revoke();
            super.setCrossFadeEnabled(enabled);
        }

        @Override public void invalidateSelf() {
            invalidated = true;
            super.invalidateSelf();
        }

        @Override public void draw(Canvas canvas) {
            invalidated = false;
            super.draw(canvas);
            ShortsImageProof frame = shown;
            if (invalidated || !forward || !isCrossFadeEnabled() || !Utils.isCurrentlyOnMainThread()
                    || GlassThumbnailBadgesPatch.isDrawingCopy() || getNumberOfLayers() != 2
                    || getDrawable(1) != incoming || (frame != null && frame.current())) return;
            ShortsImageProof proof = of(incoming);
            if (proof == null || !proof.current() || (delivered != null && delivered != proof)) return;
            shown = new ShortsImageProof(proof);
            ViewGroup host = root == null ? null : root.get();
            Image unit = image == null ? null : image.get();
            ShortsBinding binding = owner == null ? null : owner.get();
            if (host != null && host.isAttachedToWindow() && unit != null && unit.rvxDrawable() == this
                    && binding != null && binding.current()) ShortsDurationPatch.requestPaintLayout(host, binding);
        }

        ShortsImageProof visibleProof(int depth) {
            ShortsImageProof frame = shown;
            if (frame == null || !frame.current() || getNumberOfLayers() != 2 || getDrawable(1) != incoming
                    || frame.destination != of(incoming, depth + 1)) return INVALID;
            return frame;
        }
    }

    static void observeTransition(ViewGroup root, ShortsBinding binding, Image image) {
        if (!(image.rvxDrawable() instanceof Crossfade fade)) return;
        if (fade.owner != null && fade.owner.get() == binding && fade.image.get() == image
                && fade.root.get() == root) return;
        fade.root = new WeakReference<>(root);
        fade.image = new WeakReference<>(image);
        fade.owner = new WeakReference<>(binding);
    }

    /** Null means unobserved. Known but stale, mutated or rewrapped pixels must not fall back to heuristics. */
    @Nullable
    static ShortsImageProof of(@Nullable Drawable image) {
        return of(image, 0);
    }

    @Nullable
    private static ShortsImageProof of(@Nullable Drawable image, int depth) {
        if (depth >= 8) return INVALID;
        if (image instanceof Crossfade fade) return fade.visibleProof(depth);
        // Arbitrary wrappers have no visible-frame contract. Do not turn a destination child into
        // evidence simply because it is the last layer, or revive a known rejection via fallback.
        if (image instanceof DrawableWrapper wrapper) {
            return of(wrapper.getDrawable(), depth + 1) == null ? null : INVALID;
        }
        if (image instanceof LayerDrawable layers) {
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                if (of(layers.getDrawable(i), depth + 1) != null) return INVALID;
            }
            return null;
        }
        if (!(image instanceof Pixels || image instanceof BitmapDrawable)) return null;
        Bitmap content = pixels(image);
        ShortsImageProof claim;
        synchronized (bitmaps) {
            Delivery entry = deliveries.get(image);
            if (entry == null) return bitmaps.containsKey(content) ? INVALID : null;
            if (entry.get() != image) return INVALID;
            claim = entry.claim;
        }
        return claim.bitmap.get() == content && claim.current() ? claim : INVALID;
    }
}
