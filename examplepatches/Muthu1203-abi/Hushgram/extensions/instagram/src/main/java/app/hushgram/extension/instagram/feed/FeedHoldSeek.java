/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 */
package app.hushgram.extension.instagram.feed;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import java.lang.ref.WeakReference;
import java.util.Locale;

import app.hushgram.extension.instagram.download.SeekSprites;
import app.hushgram.extension.instagram.settings.FamilyNames;
import app.hushgram.extension.instagram.settings.Settings;
import app.hushgram.extension.instagram.settings.SettingsStatus;
import app.hushgram.extension.shared.Logger;
import app.hushgram.extension.shared.Utils;
import app.hushgram.extension.shared.diagnostics.HookStatus;

/**
 * Hold and slide on feed videos, part of the Seek bar on feed videos patch (Muthu build).
 *
 * <p>Press and hold the video playing in a feed, then slide your finger left to go back or right to
 * go ahead in it, and let go to play on from there. A time label in the middle of the video says
 * where you are and how far you moved.
 *
 * <p>Three hooks that are already in carry it. Every touch on an Instagram screen reaches
 * {@link #touch} first, through the screens' touch dispatch that Swipe left for Messages hooks
 * ({@link HomeLeftSwipe#touch}). A touch going down on the playing feed video, the one the feed's
 * player last told {@link #fed} about through {@link FeedSeekBar#progress}, is watched. A press held
 * past Instagram's hold delay reaches the feed's press entry, which asks {@link FeedTapPause#pressed}
 * first, and that asks {@link #pressed}: a yes for the watched touch ends the press entry there, so
 * the hold neither opens Reels nor plays at 2x. A sideways move of that held finger, past the touch
 * slop and more sideways than up or down, then makes the touch HushGram's: the views under it get a
 * cancel, so neither the feed nor the tabs move, the video pauses and follows the finger, the whole
 * width of the video being {@link #SPAN_MS} or the video's length if that's shorter, and the lift
 * seeks there and plays. A held press let go without sliding does nothing, and its lift is kept from
 * the views, so it isn't taken for a tap.
 *
 * <p>While the finger slides, a card in the middle of the video shows the moment you'd land on: the
 * small picture Instagram keeps for it in the video's picture strip ({@link SeekSheet}), the same one
 * the seek bar's preview shows, over the time and how far you moved. A video with no strip shows the
 * moment in the video itself instead: the paused video follows the finger, seeking at most every
 * {@link #FOLLOW_MS} and once more to wherever the finger is when that time is up. A small tick of the
 * phone's vibration marks every {@link #TICK_MS} you pass, and the start and end of the video.
 *
 * <p>With the switch off, HushGram paused, the settings not read, a build without those hooks, or
 * anything thrown, every touch and press goes on to Instagram as it came. Main thread only.
 */
public final class FeedHoldSeek {
    /** What the video's whole width moves, at most: a minute. A shorter video's width is its length. */
    static final int SPAN_MS = 60_000;

    /** How long the player's last position, plus the time since, still says where the video is. */
    static final long FRESH_MS = 1500;

    /** How often a slide seeks the video while the finger moves, when it has no picture strip. */
    static final long FOLLOW_MS = 150;

    /** A vibration tick for every this much the slide passes. */
    static final int TICK_MS = 10_000;

    /** The longer side of the card's picture, in dp. */
    static final int PICTURE_DP = 140;

    /** How long the label stays after the lift. */
    static final long LABEL_MS = 700;

    static final String HOOK = "feed hold and slide";
    static final String COUNT_TAKEN = "feed holds taken for a slide";
    static final String COUNT_SLID = "feed videos moved by a hold and slide";

    static final int IDLE = 0;
    /** Went down on the playing feed video. */
    static final int WATCHING = 1;
    /** Instagram's press entry came for it and was ended. */
    static final int HELD = 2;
    /** The held finger slid sideways: the touch is HushGram's until it lifts. */
    static final int SLIDING = 3;

    private static int state = IDLE;
    private static float downX;
    private static float downY;
    private static WeakReference<Object> touched = new WeakReference<>(null);
    private static WeakReference<FrameLayout> frame = new WeakReference<>(null);

    private static WeakReference<Object> last = new WeakReference<>(null);
    private static int position;
    private static int duration;
    private static long fedAt;

    private static int from;
    private static int to;
    private static long soughtAt = -1;
    private static int sought = -1;
    private static boolean followWaits;
    private static int ticked;
    private static boolean paused;
    @Nullable private static SeekSheet sheet;
    @Nullable private static String shownTile;
    private static WeakReference<LinearLayout> label = new WeakReference<>(null);
    private static WeakReference<TextView> time = new WeakReference<>(null);
    private static WeakReference<ImageView> picture = new WeakReference<>(null);
    private static boolean logged;

    private FeedHoldSeek() {
    }

    /** Whether a hold and slide moves feed videos: the switch on, the hooks in, HushGram not paused, the settings read. */
    static boolean wanted() {
        Boolean hooks = hooksForTests;
        return Utils.settingsReady() && Settings.FEED_HOLD_SLIDE_SEEK.get()
                && (hooks != null ? hooks : SettingsStatus.feedTapPause() && SettingsStatus.homeLeftSwipe());
    }

    /** Whether a test says the build has the two hooks this rides, instead of asking {@link SettingsStatus}. */
    @VisibleForTesting
    @Nullable
    static volatile Boolean hooksForTests;

    /** The feed player's progress, on the main thread: where its video is and how long it is, in milliseconds. */
    static void fed(@Nullable Object player, int at, int length) {
        if (player == null) return;
        if (last.get() != player) last = new WeakReference<>(player);
        position = at;
        duration = length;
        fedAt = SystemClock.uptimeMillis();
    }

    /**
     * Asked by {@link FeedTapPause#pressed}, first thing in the feed's press entry, when a press is held
     * past Instagram's hold delay. True when it's the watched touch on the playing video: the press
     * entry returns, and the finger can slide. Never throws.
     */
    static boolean pressed() {
        try {
            if (state != WATCHING || !wanted()) return false;
            state = HELD;
            HookStatus.counted(FamilyNames.FEED_SEEK_BAR, COUNT_TAKEN);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FEED_SEEK_BAR, HOOK, failure);
            return false;
        }
    }

    /**
     * Every touch on an Instagram screen, before any view sees it. True for an event HushGram took,
     * which the screen then answers as handled. Never throws.
     */
    public static boolean touch(@Nullable Activity activity, @Nullable MotionEvent event) {
        if (activity == null || event == null) return false;
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                reset();
                watch(event);
                return false;
            }
            if (state == IDLE || state == WATCHING) {
                if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) reset();
                return false;
            }
            if (state == HELD) {
                if (action == MotionEvent.ACTION_MOVE) return startsSliding(activity, event);
                if (action == MotionEvent.ACTION_UP) {
                    // The press was ours: its lift isn't a tap.
                    cancelViews(activity, event);
                    reset();
                    return true;
                }
                if (action == MotionEvent.ACTION_CANCEL) reset();
                return false;
            }
            // SLIDING
            if (action == MotionEvent.ACTION_MOVE) {
                slide(event, false);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                slide(event, true);
                reset();
            }
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FEED_SEEK_BAR, HOOK, failure);
            if (paused) {
                Object player = touched.get();
                if (player != null) FeedSeekBar.player().play(player);
            }
            reset();
            return false;
        }
    }

    /** A touch going down: watched when it's on the video the feed is playing now. */
    private static void watch(MotionEvent event) {
        if (!wanted()) return;
        Object player = last.get();
        long since = SystemClock.uptimeMillis() - fedAt;
        if (player == null || duration <= 0 || since < 0 || since > FRESH_MS) return;
        View cover = FeedSeekBar.player().view(player);
        // The cover hides while the video plays, so it's the frame holding both that counts.
        FrameLayout video = cover != null && cover.getParent() instanceof FrameLayout ? (FrameLayout) cover.getParent() : null;
        if (video == null || !video.isShown() || !inside(video, event.getRawX(), event.getRawY())) return;
        HookStatus.invoked(FamilyNames.FEED_SEEK_BAR);
        state = WATCHING;
        downX = event.getRawX();
        downY = event.getRawY();
        touched = new WeakReference<>(player);
        frame = new WeakReference<>(video);
    }

    /** A move of the held finger: past the slop and more sideways than up or down, the slide starts. */
    private static boolean startsSliding(Activity activity, MotionEvent event) {
        float dx = Math.abs(event.getRawX() - downX);
        float dy = Math.abs(event.getRawY() - downY);
        int slop = ViewConfiguration.get(activity).getScaledTouchSlop();
        if (dx < slop || dx < dy) return false;
        Object player = touched.get();
        FrameLayout video = frame.get();
        if (player == null || video == null || !video.isShown()) {
            reset();
            return false;
        }
        cancelViews(activity, event);
        long since = SystemClock.uptimeMillis() - fedAt;
        from = clampTo(position + (since >= 0 && since < FRESH_MS ? (int) since : 0), duration);
        to = from;
        sought = from;
        ticked = from / TICK_MS;
        FeedSeekBar.Player feed = FeedSeekBar.player();
        paused = feed.pause(player);
        try {
            sheet = feed.sheet(player);
        } catch (Throwable failure) {
            sheet = null;
        }
        state = SLIDING;
        downX = event.getRawX();
        showLabel(video);
        showPicture(video);
        if (!logged) {
            logged = true;
            Logger.printDebug(() -> "Hold and slide on feed videos: a held finger slides the video");
        }
        return true;
    }

    /**
     * Moves the card with the finger: the picture and time of where it would land, a tick for each
     * {@link #TICK_MS} passed, and the paused video itself when there's no picture strip. At [end] the
     * video seeks there and plays.
     */
    private static void slide(MotionEvent event, boolean end) {
        Object player = touched.get();
        FrameLayout video = frame.get();
        if (player == null || video == null) return;
        int was = to;
        to = target(from, event.getRawX() - downX, video.getWidth(), duration);
        TextView shown = time.get();
        if (shown != null) shown.setText(text(to, to - from, duration));
        tick(video, was, to);
        showPicture(video);
        FeedSeekBar.Player feed = FeedSeekBar.player();
        if (!end) {
            if (sheet == null) follow();
            return;
        }
        if (to != sought && feed.seekTo(player, to)) {
            position = to;
            fedAt = SystemClock.uptimeMillis();
        }
        if (paused) feed.play(player);
        paused = false;
        if (to != from) HookStatus.counted(FamilyNames.FEED_SEEK_BAR, COUNT_SLID);
        LinearLayout card = label.get();
        if (card != null) Utils.runOnMainThreadDelayed(() -> removeLabel(card), LABEL_MS);
    }

    /** A tick when [now] crossed a {@link #TICK_MS} mark from [was], or reached either end of the video. */
    private static void tick(View video, int was, int now) {
        int mark = now / TICK_MS;
        boolean edge = now != was && (now == 0 || now == Math.max(0, duration - 1));
        if (mark == ticked && !edge) return;
        ticked = mark;
        video.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
    }

    /**
     * Seeks the paused video to where the finger is, so a video with no picture strip shows that
     * moment: at once when the last seek was {@link #FOLLOW_MS} ago, otherwise once that time is up.
     */
    private static void follow() {
        long wait = soughtAt < 0 ? 0 : soughtAt + FOLLOW_MS - SystemClock.uptimeMillis();
        if (wait <= 0) {
            followNow();
        } else if (!followWaits) {
            followWaits = true;
            Utils.runOnMainThreadDelayed(() -> {
                followWaits = false;
                followNow();
            }, wait);
        }
    }

    private static void followNow() {
        Object player = touched.get();
        if (state != SLIDING || player == null || to == sought) return;
        try {
            soughtAt = SystemClock.uptimeMillis();
            if (FeedSeekBar.player().seekTo(player, to)) {
                sought = to;
                position = to;
                fedAt = soughtAt;
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FEED_SEEK_BAR, HOOK, failure);
        }
    }

    /** Where a slide of [dx] pixels across a video [width] wide lands, from [start], inside a video [length] long. */
    static int target(int start, float dx, int width, int length) {
        if (width <= 0 || length <= 0) return start;
        int span = Math.min(SPAN_MS, length);
        long moved = Math.round((double) dx / width * span);
        return clampTo((int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, start + moved)), length);
    }

    private static int clampTo(int at, int length) {
        return Math.max(0, Math.min(Math.max(0, length - 1), at));
    }

    /** The label's text: where the video is, how long it is, and how far the slide moved it. */
    static String text(int at, int moved, int length) {
        String sign = moved < 0 ? "-" : "+";
        return clock(at) + " / " + clock(length) + "\n" + sign + Math.abs(moved) / 1000 + "s";
    }

    static String clock(int ms) {
        int seconds = Math.max(0, ms) / 1000;
        int hours = seconds / 3600;
        if (hours > 0) return String.format(Locale.US, "%d:%02d:%02d", hours, seconds / 60 % 60, seconds % 60);
        return String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60);
    }

    private static void showLabel(FrameLayout video) {
        LinearLayout old = label.get();
        if (old != null) removeLabel(old);
        float density = video.getResources().getDisplayMetrics().density;
        int pad = Math.round(6 * density);
        LinearLayout card = new LinearLayout(video.getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(pad, pad, pad, pad);
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(0xCC1C1C1E);
        fill.setCornerRadius(14 * density);
        card.setBackground(fill);
        card.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        GradientDrawable rounded = new GradientDrawable();
        rounded.setCornerRadius(10 * density);
        rounded.setColor(Color.BLACK);
        ImageView image = new ImageView(video.getContext());
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(rounded);
        image.setClipToOutline(true);
        image.setVisibility(View.GONE);
        card.addView(image, new LinearLayout.LayoutParams(0, 0));

        TextView shown = new TextView(video.getContext());
        shown.setTextColor(Color.WHITE);
        shown.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        shown.setTypeface(Typeface.DEFAULT_BOLD);
        shown.setGravity(Gravity.CENTER);
        shown.setPadding(pad * 2, pad, pad * 2, pad / 2);
        shown.setText(text(from, 0, duration));
        card.addView(shown, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        video.addView(card, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        label = new WeakReference<>(card);
        time = new WeakReference<>(shown);
        picture = new WeakReference<>(image);
        shownTile = null;
    }

    /** Shows the picture strip's tile for where the slide would land, loading its sprite the first time. */
    private static void showPicture(FrameLayout video) {
        SeekSheet from = sheet;
        ImageView image = picture.get();
        if (from == null || image == null) return;
        SeekSheet.Tile tile = from.tileAt(to);
        Bitmap sprite = SeekSprites.cached(tile.url);
        if (sprite == null) {
            SeekSprites.load(video.getContext().getApplicationContext(), tile.url, () -> {
                if (state == SLIDING && frame.get() == video) showPicture(video);
            });
            return;
        }
        if (tile.key().equals(shownTile)) return;
        if (tile.x + tile.width > sprite.getWidth() || tile.y + tile.height > sprite.getHeight()) return;
        shownTile = tile.key();
        int[] size = SeekPreview.pictureSize(tile.width, tile.height,
                Math.round(PICTURE_DP * video.getResources().getDisplayMetrics().density));
        ViewGroup.LayoutParams params = image.getLayoutParams();
        if (params.width != size[0] || params.height != size[1]) {
            params.width = size[0];
            params.height = size[1];
            image.setLayoutParams(params);
        }
        image.setImageBitmap(Bitmap.createBitmap(sprite, tile.x, tile.y, tile.width, tile.height));
        image.setVisibility(View.VISIBLE);
    }

    private static void removeLabel(View shown) {
        ViewGroup parent = (ViewGroup) shown.getParent();
        if (parent != null) parent.removeView(shown);
    }

    /** Sends a cancel to the screen's views, so whatever they started with this touch lets it go. */
    private static void cancelViews(Activity activity, MotionEvent event) {
        MotionEvent cancel = MotionEvent.obtain(event);
        cancel.setAction(MotionEvent.ACTION_CANCEL);
        try {
            activity.getWindow().superDispatchTouchEvent(cancel);
        } finally {
            cancel.recycle();
        }
    }

    /** Whether the screen point [x], [y] is on [view]. */
    private static boolean inside(View view, float x, float y) {
        int[] at = new int[2];
        view.getLocationOnScreen(at);
        return x >= at[0] && x < at[0] + view.getWidth() && y >= at[1] && y < at[1] + view.getHeight();
    }

    private static void reset() {
        state = IDLE;
        touched = new WeakReference<>(null);
        frame = new WeakReference<>(null);
        paused = false;
        sheet = null;
        soughtAt = -1;
        sought = -1;
    }

    @VisibleForTesting
    static int stateForTests() {
        return state;
    }

    @VisibleForTesting
    static void resetForTests() {
        reset();
        hooksForTests = null;
        last = new WeakReference<>(null);
        position = 0;
        duration = 0;
        fedAt = 0;
        followWaits = false;
        logged = false;
        LinearLayout shown = label.get();
        if (shown != null) removeLabel(shown);
        label = new WeakReference<>(null);
        time = new WeakReference<>(null);
        picture = new WeakReference<>(null);
    }
}
