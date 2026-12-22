/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.app.ActivityManager;
import android.app.Application;
import android.content.ComponentCallbacks2;
import android.content.Context;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Locale;
import java.util.function.LongSupplier;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Sharper images. Tumblr's server sends each image in a post in several sizes, and one method
 * picks the size it loads at from the width Tumblr asks for. On a phone Tumblr asks for no more
 * than 640 pixels across, and less again on a slow connection, so a photo across a 1080 pixel
 * screen is stretched and looks soft. The patch hands {@link #pick} the sizes, Tumblr's pick and
 * the width it asked for at each answer of that method. While the switch is on it answers the
 * largest size of the same picture up to twice the width asked for, which takes a 640 request to
 * Tumblr's 1280 copy, and Tumblr loads and caches that one its own way. The image opened full
 * screen already loads the original and keeps doing so.
 *
 * <p>Tumblr's pick stays while the switch is off, HushTumblr is paused, the settings aren't ready
 * or anything throws, and when the pick isn't one of the sizes or no larger size qualifies. A
 * still is never swapped for a GIF, a GIF never for a still, and neither for a size in another
 * shape. None over {@link #MAX_WIDTH} pixels across or {@link #MAX_PIXELS} pixels in all is
 * picked, and no GIF over {@link #MAX_GIF_PIXELS}, so one image can't take too much memory. The
 * width is the one Tumblr lays the image out at, before it shrinks the request for a slow
 * connection, so a slow connection gets the same copy. While the switch is on, each answer counts
 * its outcome under one of the names below on the diagnostic report's line for this patch.
 */
public final class SharperImages {
    /** The widest size this picks. Tumblr's originals go up to 2048 across. */
    static final int MAX_WIDTH = 2048;
    /** The most pixels a size this picks may hold, a 2048 by 3072 image's. */
    static final long MAX_PIXELS = 2048L * 3072L;
    /**
     * The most pixels a GIF this picks may hold, a 1280 by 960 one's. A playing GIF keeps a few
     * frames decoded at its size, so its cap sits far below a still's.
     */
    static final long MAX_GIF_PIXELS = 1280L * 960L;
    /** Tighter width cap enforced on low-RAM devices or during OS memory pressure. */
    static final int LOW_RAM_MAX_WIDTH = 1280;
    /** Tighter still-image pixel cap (~60% smaller decoded bitmap) under memory pressure. */
    static final long LOW_RAM_MAX_PIXELS = 1280L * 1920L;
    /** Tighter GIF pixel cap under memory pressure to avoid multi-frame OOM kills. */
    static final long LOW_RAM_MAX_GIF_PIXELS = 640L * 480L;
    /** How long a trim/low-memory signal keeps tighter caps active before resuming full caps. */
    static final long MEMORY_PRESSURE_WINDOW_MS = 120_000L;

    private static final Object MEMORY_CALLBACK_LOCK = new Object();
    @Nullable
    private static WeakReference<Context> memoryCallbackContext;
    private static volatile long pressureUntilElapsedMs;
    @Nullable
    private static volatile Boolean cachedLowRamDevice;
    @Nullable
    static volatile LongSupplier elapsedRealtimeForTests;

    private static final ComponentCallbacks2 MEMORY_CALLBACKS = new ComponentCallbacks2() {
        @Override
        public void onTrimMemory(int level) {
            SharperImages.onTrimMemory(level);
        }

        @Override
        public void onConfigurationChanged(Configuration newConfig) {
        }

        @Override
        public void onLowMemory() {
            SharperImages.onLowMemory();
        }
    };

    /** The step a failed pick is reported under. */
    static final String STEP = "image size";

    // What the diagnostic report counts for each answer while the switch is on. Fixed text only:
    // never an address.
    static final String UPGRADED = "upgraded";
    static final String GIF_UPGRADED = "GIF upgraded";
    static final String GIF_PAUSED = "GIF paused";
    static final String NO_STILL_POSTER = "no still poster";
    static final String ALREADY_LARGEST = "pick already the largest";
    static final String NOT_LISTED = "pick not among the sizes";
    static final String NO_SIZES = "no sizes";
    static final String UNREADABLE = "pick's size unreadable";
    static final String BLANK = "pick empty";
    static final String OVER_CAP = "larger only past the cap";
    static final String OTHER_SHAPE = "larger only in another shape";
    static final String OTHER_KIND = "larger only still or only animated";

    private SharperImages() {
    }

    /**
     * Registers a {@link ComponentCallbacks2} listener on [context]'s application context so
     * Android trim and low-memory callbacks tighten image upgrade caps under memory pressure.
     */
    public static void registerMemoryCallbacks(@Nullable Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        Context candidate = app != null ? app : context;
        if (!(candidate instanceof Application)) return;
        synchronized (MEMORY_CALLBACK_LOCK) {
            Context previous = memoryCallbackContext == null ? null : memoryCallbackContext.get();
            if (previous == candidate) return;
            if (previous != null) {
                try {
                    previous.unregisterComponentCallbacks(MEMORY_CALLBACKS);
                } catch (Throwable ignored) {
                }
            }
            try {
                candidate.registerComponentCallbacks(MEMORY_CALLBACKS);
                memoryCallbackContext = new WeakReference<>(candidate);
            } catch (Throwable ignored) {
                memoryCallbackContext = null;
            }
        }
    }

    /**
     * Tightens image caps for {@link #MEMORY_PRESSURE_WINDOW_MS} on real memory-pressure trims
     * (running low/critical or background/moderate/complete). {@code TRIM_MEMORY_UI_HIDDEN} alone
     * reflects a routine app switch rather than RAM pressure and leaves full caps intact.
     */
    public static void onTrimMemory(int level) {
        if (level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW
                || level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
                || level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            markMemoryPressure();
        }
    }

    /** Tightens image caps for {@link #MEMORY_PRESSURE_WINDOW_MS} after {@code onLowMemory}. */
    public static void onLowMemory() {
        markMemoryPressure();
    }

    private static void markMemoryPressure() {
        long now = elapsedMs();
        pressureUntilElapsedMs = now + MEMORY_PRESSURE_WINDOW_MS;
    }

    private static long elapsedMs() {
        LongSupplier clock = elapsedRealtimeForTests;
        return clock != null ? clock.getAsLong() : SystemClock.elapsedRealtime();
    }

    /** True when running on a low-RAM device or inside a recent memory-pressure window. */
    static boolean isMemoryConstrained() {
        if (isLowRamDevice()) return true;
        long until = pressureUntilElapsedMs;
        return until > 0L && elapsedMs() < until;
    }

    private static boolean isLowRamDevice() {
        Boolean cached = cachedLowRamDevice;
        if (cached != null) return cached;
        try {
            Context context = Utils.getContext();
            if (context == null) return false;
            ActivityManager manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (manager == null) return false;
            boolean lowRam = manager.isLowRamDevice();
            cachedLowRamDevice = lowRam;
            return lowRam;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Clears memory-pressure state and unregisters any test callback. */
    static void resetMemoryStateForTests() {
        pressureUntilElapsedMs = 0L;
        cachedLowRamDevice = null;
        elapsedRealtimeForTests = null;
        synchronized (MEMORY_CALLBACK_LOCK) {
            Context previous = memoryCallbackContext == null ? null : memoryCallbackContext.get();
            memoryCallbackContext = null;
            if (previous != null) {
                try {
                    previous.unregisterComponentCallbacks(MEMORY_CALLBACKS);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /**
     * Injected ahead of each answer of Tumblr's image size picker, with the image's sizes, the size
     * picked and the width Tumblr asked for. Answers a larger size of the same picture while the
     * switch is on, and Tumblr's pick otherwise. What it answers is always the pick itself or one
     * of [sizes]. Never throws.
     */
    public static Object pick(@Nullable List<?> sizes, @Nullable Object chosen, int width) {
        try {
            if (chosen == null || !Utils.settingsReady() || !PatchFamily.Capability.IMAGE_SIZES.installed()) return chosen;
            registerMemoryCallbacks(Utils.getContext());
            HookStatus.invoked(FamilyNames.SHARPER_IMAGES);
            boolean sharper = Settings.SHARPER_IMAGES.get();
            boolean pauseGifs = Settings.PAUSE_FEED_GIFS.get();
            if (!sharper && !pauseGifs) return chosen;
            if (!sharper && (!(chosen instanceof HushPhotoSize) || !isAnimatedUrl(((HushPhotoSize) chosen).getUrl()))) {
                return chosen;
            }
            Pick pick = choose(sizes, chosen, width, sharper, pauseGifs);
            HookStatus.counted(FamilyNames.SHARPER_IMAGES, pick.outcome);
            return pick.size;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHARPER_IMAGES, STEP, failure);
            return chosen;
        }
    }

    /** The size to load, and the name its outcome is counted under. */
    static final class Pick {
        final Object size;
        final String outcome;

        Pick(Object size, String outcome) {
            this.size = size;
            this.outcome = outcome;
        }
    }

    /**
     * The largest of [sizes] of [chosen]'s kind (a still for a still, a GIF for a GIF) with its
     * shape, an address, and no more than twice [width] across (twice [chosen]'s own width when
     * Tumblr asked for none) within the caps, counted as upgraded, or [chosen] itself when there
     * are no sizes, it isn't one of them by address, its size can't be read or none is larger,
     * counted by why.
     */
    static Pick choose(@Nullable List<?> sizes, Object chosen, int width) {
        return choose(sizes, chosen, width, true, false);
    }

    static Pick choose(@Nullable List<?> sizes, Object chosen, int width, boolean sharper, boolean pauseGifs) {
        // Tumblr answers its own empty size when an image lists none, so this goes first.
        if (sizes == null || sizes.isEmpty()) return new Pick(chosen, NO_SIZES);
        if (!(chosen instanceof HushPhotoSize)) return new Pick(chosen, UNREADABLE);
        HushPhotoSize picked = (HushPhotoSize) chosen;
        String url = picked.getUrl();
        int pickedWidth = picked.getWidth();
        int pickedHeight = picked.getHeight();
        if (url == null || url.isEmpty() || pickedWidth <= 0 || pickedHeight <= 0) return new Pick(chosen, BLANK);
        boolean gif = animated(url);
        boolean constrained = isMemoryConstrained();
        long maxWidth = constrained ? LOW_RAM_MAX_WIDTH : MAX_WIDTH;
        long maxStillPixels = constrained ? LOW_RAM_MAX_PIXELS : MAX_PIXELS;
        if (gif && pauseGifs) {
            return chooseStillPoster(sizes, chosen, url, pickedWidth, pickedHeight, width, sharper, maxWidth, maxStillPixels);
        }
        if (!sharper) return new Pick(chosen, ALREADY_LARGEST);
        long most = gif
                ? (constrained ? LOW_RAM_MAX_GIF_PIXELS : MAX_GIF_PIXELS)
                : maxStillPixels;
        long widest = Math.min(maxWidth, 2L * (width > 0 ? width : pickedWidth));
        long pickedPixels = (long) pickedWidth * pickedHeight;
        boolean listed = false;
        boolean overCap = false;
        boolean otherShape = false;
        boolean otherKind = false;
        Object best = chosen;
        long bestPixels = pickedPixels;
        for (Object candidate : sizes) {
            if (!(candidate instanceof HushPhotoSize)) continue;
            HushPhotoSize size = (HushPhotoSize) candidate;
            String candidateUrl = size.getUrl();
            if (candidateUrl == null || candidateUrl.isEmpty()) continue;
            if (url.equals(candidateUrl)) listed = true;
            int candidateWidth = size.getWidth();
            int candidateHeight = size.getHeight();
            if (candidateWidth <= 0 || candidateHeight <= 0) continue;
            long pixels = (long) candidateWidth * candidateHeight;
            boolean larger = pixels > pickedPixels;
            if (animated(candidateUrl) != gif) {
                otherKind |= larger;
                continue;
            }
            if (candidateWidth > widest || pixels > most) {
                overCap |= larger;
                continue;
            }
            if (!sameShape(candidateWidth, candidateHeight, pickedWidth, pickedHeight)) {
                otherShape |= larger;
                continue;
            }
            if (pixels > bestPixels) {
                best = candidate;
                bestPixels = pixels;
            }
        }
        if (!listed) return new Pick(chosen, NOT_LISTED);
        if (best != chosen) return new Pick(best, gif ? GIF_UPGRADED : UPGRADED);
        return new Pick(chosen, overCap ? OVER_CAP : otherShape ? OTHER_SHAPE : otherKind ? OTHER_KIND : ALREADY_LARGEST);
    }

    /**
     * Picks a still poster candidate from [sizes] for an animated GIF, matching its shape and
     * staying within the still-image memory caps. Prefers the largest still up to the target width
     * (requested width, or 2x when Sharper images is also on), falling back to the smallest still
     * within caps if all posters are wider, or [chosen] itself when no still candidate qualifies.
     */
    private static Pick chooseStillPoster(List<?> sizes, Object chosen, String url, int pickedWidth,
                                          int pickedHeight, int width, boolean sharper,
                                          long maxWidth, long maxStillPixels) {
        long baseWidth = width > 0 ? width : pickedWidth;
        long targetWidth = sharper ? Math.min(maxWidth, 2L * baseWidth) : Math.min(maxWidth, baseWidth);
        boolean listed = false;
        Object bestAtOrUnder = null;
        long bestAtOrUnderPixels = -1L;
        Object smallestOver = null;
        long smallestOverPixels = Long.MAX_VALUE;
        for (Object candidate : sizes) {
            if (!(candidate instanceof HushPhotoSize)) continue;
            HushPhotoSize size = (HushPhotoSize) candidate;
            String candidateUrl = size.getUrl();
            if (candidateUrl == null || candidateUrl.isEmpty()) continue;
            if (url.equals(candidateUrl)) listed = true;
            if (animated(candidateUrl)) continue;
            int candidateWidth = size.getWidth();
            int candidateHeight = size.getHeight();
            if (candidateWidth <= 0 || candidateHeight <= 0) continue;
            long pixels = (long) candidateWidth * candidateHeight;
            if (candidateWidth > maxWidth || pixels > maxStillPixels) continue;
            if (!sameShape(candidateWidth, candidateHeight, pickedWidth, pickedHeight)) continue;
            if (candidateWidth <= targetWidth) {
                if (pixels > bestAtOrUnderPixels) {
                    bestAtOrUnder = candidate;
                    bestAtOrUnderPixels = pixels;
                }
            } else if (pixels < smallestOverPixels) {
                smallestOver = candidate;
                smallestOverPixels = pixels;
            }
        }
        if (!listed) return new Pick(chosen, NOT_LISTED);
        Object poster = bestAtOrUnder != null ? bestAtOrUnder : smallestOver;
        return poster != null ? new Pick(poster, GIF_PAUSED) : new Pick(chosen, NO_STILL_POSTER);
    }

    private static boolean isAnimatedUrl(@Nullable String address) {
        return address != null && !address.isEmpty() && animated(address);
    }

    /** Whether [address] is a GIF's, by its path's ending; its query doesn't count. */
    static boolean animated(String address) {
        String path = Uri.parse(address).getPath();
        if (path == null) return false;
        String lower = path.toLowerCase(Locale.ROOT);
        return lower.endsWith(".gif") || lower.endsWith(".gifv");
    }

    /**
     * Whether a [width] by [height] size has the shape of an [otherWidth] by [otherHeight] one,
     * within 2 percent, which the server's rounding of each size stays inside. A square crop of a
     * tall image doesn't.
     */
    static boolean sameShape(int width, int height, int otherWidth, int otherHeight) {
        long one = (long) width * otherHeight;
        long other = (long) otherWidth * height;
        return Math.abs(one - other) * 50 <= Math.max(one, other);
    }
}
