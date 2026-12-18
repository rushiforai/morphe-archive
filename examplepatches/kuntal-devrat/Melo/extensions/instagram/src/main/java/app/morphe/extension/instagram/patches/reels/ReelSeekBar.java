/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported & streamlined for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.reels;

import android.widget.SeekBar;

import androidx.annotation.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;

/**
 * Keeps Instagram's seek bar permanently visible on ordinary Reels (including short reels and
 * optionally photo-with-music reels), displays a {@code m:ss / m:ss} timestamp label above it,
 * clears stale resume seek positions, and prevents the scrubber strip from swallowing button taps.
 */
@SuppressWarnings("unused")
public final class ReelSeekBar {
    static final long SHORTEST_SECONDS = 1L;
    static final String PHOTO_WITH_MUSIC = "PHOTO_WITH_MUSIC";
    static final String CAROUSEL_WITH_MUSIC = "CAROUSEL_WITH_MUSIC";

    private static final int PHOTOS_KEPT = 64;
    private static final Map<String, Boolean> PHOTOS = new LinkedHashMap<String, Boolean>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > PHOTOS_KEPT;
        }
    };
    private static final ThreadLocal<Boolean> ROW_IS_PHOTO = new ThreadLocal<>();

    private ReelSeekBar() {
    }

    public static long minSeconds(long seconds) {
        return minSeconds(seconds, ReelSeekBar::switchedOn);
    }

    static long minSeconds(long seconds, BooleanSupplier on) {
        try {
            if (!on.getAsBoolean()) return seconds;
            return Math.min(seconds, SHORTEST_SECONDS);
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar minSeconds failure", failure);
            return seconds;
        }
    }

    public static boolean lazy(int enabled) {
        return lazy(enabled, () -> switchedOn() || rowIsPhoto());
    }

    static boolean lazy(int enabled, BooleanSupplier on) {
        try {
            if (on.getAsBoolean()) return false;
            return enabled != 0;
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar lazy failure", failure);
            return enabled != 0;
        }
    }

    public static boolean forgetSeekTarget() {
        return forgetSeekTargetWhen(Pref::reelSeekBar);
    }

    static boolean forgetSeekTargetWhen(BooleanSupplier on) {
        try {
            return on.getAsBoolean();
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar forgetSeekTarget failure", failure);
            return false;
        }
    }

    public static void progress(SeekBar bar, int progress) {
        ReelTimeLabel.update(bar, progress, ReelSeekBar::switchedOn);
    }

    public static void bind(Object container, int ad) {
        ReelTimeLabel.bind(container, ad != 0, ReelSeekBar::switchedOn);
    }

    public static void bindReel(Object container, @Nullable Object item) {
        try {
            ReelTimeLabel.bindReel(container, item == null ? null : ReelItemReader.id(item));
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar bindReel failure", failure);
        }
    }

    static boolean switchedOn() {
        return Pref.reelSeekBar();
    }

    static boolean thumbOn() {
        return Pref.reelSeekBar() && Pref.reelSeekBarThumb();
    }

    public static boolean photoBarOn() {
        return Pref.reelSeekBar() && Pref.reelSeekBarPhotos();
    }

    public static boolean photoReel(int show, Object kind, String id) {
        try {
            return note(kind, id) || show != 0;
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar photoReel failure", failure);
            return show != 0;
        }
    }

    public static boolean photoTouchOnly(int hidden, Object kind, String id) {
        try {
            return !note(kind, id) && hidden != 0;
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar photoTouchOnly failure", failure);
            return hidden != 0;
        }
    }

    public static boolean photoStrip(Object kind, String id) {
        try {
            return note(kind, id);
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar photoStrip failure", failure);
            return false;
        }
    }

    public static void photoRow(Object kind, String id) {
        try {
            ROW_IS_PHOTO.set(note(kind, id));
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar photoRow failure", failure);
        }
    }

    public static void photoProgress(String id, int position, int length) {
        try {
            if (length > 0 && id != null && isPhoto(ReelTimeLabel.REEL_TAG_PREFIX + id)) {
                ReelTimeLabel.sizeBars(ReelTimeLabel.REEL_TAG_PREFIX + id, length);
            }
        } catch (Throwable failure) {
            Logger.printException(() -> "ReelSeekBar photoProgress failure", failure);
        }
    }

    static boolean photoShown(String tag) {
        return tag != null && photoBarOn() && isPhoto(tag);
    }

    private static boolean note(Object kind, String id) {
        if (!(kind instanceof Enum)) return false;
        String name = ((Enum<?>) kind).name();
        if (!PHOTO_WITH_MUSIC.equals(name) && !CAROUSEL_WITH_MUSIC.equals(name)) return false;
        if (id != null) {
            synchronized (PHOTOS) {
                PHOTOS.put(ReelTimeLabel.REEL_TAG_PREFIX + id, Boolean.TRUE);
            }
        }
        return true;
    }

    private static boolean isPhoto(String tag) {
        synchronized (PHOTOS) {
            return PHOTOS.containsKey(tag);
        }
    }

    private static boolean rowIsPhoto() {
        return photoBarOn() && Boolean.TRUE.equals(ROW_IS_PHOTO.get());
    }
}
