package app.morphed.extension.twitch.patches;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.Gravity;
import android.view.Surface;
import android.view.SurfaceView;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.amazonaws.ivs.player.Player;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.morphed.extension.twitch.adblock.AdCountdown;
import app.morphed.extension.twitch.adblock.Problem;
import app.morphed.extension.twitch.ui.Windows;

/**
 * A small label in the top left corner of the stream's video while an ad is being blocked, in the
 * vertical and the full screen player. It is only shown while a stream plays with sound (feed
 * previews play muted), over that player's own video view, and never anywhere else.
 * <p>
 * While the stream waits on an ad cut out (a search for an ad-free copy still running), or while an ad no copy could
 * replace plays, the video is covered black instead, with the time to the ad's end and why ({@link AdCountdown}), and
 * the player is muted until the cover goes (a viewer's own mute is kept). The cover lies on top of the whole player
 * and takes every touch on it (as Mor: a cover, nothing under it works, not Twitch's controls nor the ad's link);
 * chat and the rest of the app work on. An ad that plays is counted by the picture (the player plays some seconds
 * behind the live edge) and covered until the picture is past it; a player found paused under it is played, but a
 * pause made from outside the app while covered (a headset button) is kept until it plays again.
 */
final class AdBreakIndicator {
    /** The label goes this long after the last poll that blocked an ad (paused mid-break, it doesn't linger). */
    private static final long STALE_MS = 5_000;
    private static final long FLASH_MS = 3_000;
    /** Twitch's player view; its video surface is the one to label. Not obfuscated. */
    private static final String TWITCH_PLAYER_VIEW = "TwitchPlayerView";
    /** How far behind the live edge the picture is, when the player doesn't say. */
    static final long FALLBACK_LATENCY_MS = 5_000;
    static final long MAX_LATENCY_MS = 30_000;

    private final Problem.Reporter problems;
    private final Handler main = new Handler(Looper.getMainLooper());
    /** Everything off: the label, and the cover with its count and mute (stale, or the picture past a played ad). */
    private final Runnable hideRunnable = this::endAll;
    private final View.OnLayoutChangeListener follow = (view, l, t, r, b, ol, ot, or, ob) -> replace();
    private WeakReference<Activity> resumedActivity = new WeakReference<>(null);
    private WeakReference<View> video = new WeakReference<>(null);
    private boolean callbacksRegistered;
    private TextView label;
    private FrameLayout cover;
    private TextView coverTime;
    private TextView coverWhy;
    /** The cover is over an ad that plays (not one cut out): it goes once the picture is past the ad. */
    private boolean playedCover;
    /** Under a played cover: the player was seen playing; and a pause since, made from outside, is kept. */
    private boolean sawPlaying, outsidePause;
    /**
     * When the picture is past the last ad that played (elapsedRealtime), or 0. Until then nothing takes its cover off or
     * turns the sound back on, the polls of a break after it included; coverOffLater is posted exactly while it's set.
     */
    private long pictureEnd;
    /** The cover is over an ad cut out that the stream waits on (a break of its own, after a played ad's maybe). */
    private boolean waitCover;
    static final long FOLLOW_MS = 700;
    private final Runnable coverOffLater = () -> safely(() -> {
        main.removeCallbacks(this.followPicture); // (declared below)
        pictureEnd = 0;
        DebugLog.log("Ad cover: the picture is past the ad");
        if (playedCover || !waitCover) endAll();
        else staleEndLater(); // (a break after it waits under the cover: its own polls rule it now)
    });
    /** Until the picture is past the ad, the cover follows the video (no polls do it then): off a screen left, back on. */
    private final Runnable followPicture = () -> safely(() -> {
        if (pictureEnd == 0) return;
        if (!showCover()) removeCover();
        main.postDelayed(this.followPicture, FOLLOW_MS);
    });

    /** An ad played that the picture isn't past yet: its cover and mute stay. */
    private boolean pictureOwed() {
        return playedCover || pictureEnd > android.os.SystemClock.elapsedRealtime();
    }
    private final AdCountdown countdown = new AdCountdown();
    private final Runnable tick = this::tickCover;
    /** The player muted for the cover, or null: unmuted when the cover goes (unless the viewer unmuted it). */
    private Player muted;
    private final ToastThrottle toasts = new ToastThrottle();
    /** The fallback toast on screen (or recently shown), cancelled when the label shows. */
    private Toast toast;

    AdBreakIndicator(Problem.Reporter problems) {
        this.problems = problems;
    }

    /** Starts following which screen is in front, so the first ad already finds it. */
    void prepare() {
        main.post(() -> safely(this::registerCallbacks));
    }

    void show(String quality) {
        // (no copy: the picture waits on what it has for an ad-free one, said so it isn't taken for a hang)
        if (quality == null) {
            waiting(Long.MIN_VALUE);
            return;
        }
        main.post(() -> safely(() -> {
            waitCover = false;
            if (pictureOwed()) {
                // (a copy follows the ad already given: covered until the picture is past that ad; no label meanwhile,
                // the cover is over the video)
                coverOffAfterPicture();
                return;
            }
            hideCover(); // (a copy plays now: the picture moves again)
            showNow("Blocking ads (" + quality + ")", STALE_MS, true);
        }));
    }

    /** The stream waits on an ad cut out (no ad-free copy): covered, counted to the ad's end (adLeftMs, or MIN_VALUE). */
    void waiting(long adLeftMs) {
        waiting(adLeftMs, false);
    }

    /** searching: another search for a copy still runs; a cover already up goes on, none is put up yet. */
    void waiting(long adLeftMs, boolean searching) {
        main.post(() -> safely(() -> {
            if (playedCover) {
                // (a new break within the last one's picture delay: its cover and mute carry over, kept at least
                // until the picture is past that ad)
                playedCover = false;
                sawPlaying = false;
                outsidePause = false;
            }
            waitCover = true;
            if (searching && cover == null && !pictureOwed()) { // (a copy may come with that search: the label, not the cover)
                showNow("Waiting for ad-free feed", STALE_MS, true);
                return;
            }
            countdown.told(adLeftMs, android.os.SystemClock.elapsedRealtime());
            if (!showCover()) {
                if (pictureOwed()) removeCover(); // (the sound stays off for the ad the picture still shows)
                else hideCover();
                showNow("Waiting for ad-free feed", STALE_MS, true); // (no video to cover: the label or a message)
            }
        }));
    }

    /** An ad plays (no ad-free copy): covered, counted by the picture to the ad's end (adLeftMs past the live edge). */
    void adPlaying(long adLeftMs) {
        main.post(() -> safely(() -> {
            main.removeCallbacks(coverOffLater); // (the next ad of the break: the cover stays)
            main.removeCallbacks(followPicture);
            pictureEnd = 0;
            waitCover = false;
            Player watched = watched();
            long behind = latencyMs(watched);
            countdown.told(adLeftMs == Long.MIN_VALUE ? Long.MIN_VALUE : adLeftMs + behind,
                    android.os.SystemClock.elapsedRealtime());
            if (!playedCover) DebugLog.log("Ad cover: the ad plays (the picture " + behind + " ms behind the live edge)");
            playedCover = true;
            if (!showCover()) {
                // (no video to cover, audio only say: the sound still goes off, and the label or a message says so)
                removeCover();
                muteForCover(watched);
                if (!showNow("No ad-free feed, the ad plays muted", STALE_MS, true)) staleEndLater();
                return;
            }
            keepPlaying(watched);
        }));
    }

    /** How far the picture is behind the live edge. */
    static long latencyMs(Player player) {
        try {
            long latency = player == null ? -1 : player.getLiveLatency();
            if (latency > 0) return Math.min(latency, MAX_LATENCY_MS);
        } catch (Throwable ignored) {
            // (a released player: the usual latency)
        }
        return FALLBACK_LATENCY_MS;
    }

    /** What a played cover does with the player in this state. */
    enum UnderCover { SEEN_PLAYING, PLAY, KEEP_PAUSED, NOTHING }

    /**
     * Playing: seen so (a pause from now on is from outside). Paused (idle or ready) before it was seen playing: played,
     * so the ad goes on; paused after: kept, the viewer's own. Anything else (ended): left alone.
     */
    static UnderCover underCover(Player.State state, boolean sawPlaying, boolean outsidePause) {
        if (state == Player.State.PLAYING || state == Player.State.BUFFERING) return UnderCover.SEEN_PLAYING;
        if (state != Player.State.IDLE && state != Player.State.READY) return UnderCover.NOTHING;
        return sawPlaying || outsidePause ? UnderCover.KEEP_PAUSED : UnderCover.PLAY;
    }

    /**
     * Under a played cover the count goes by the picture: a player found paused is played (muted). A pause after it
     * was seen playing is the viewer's from outside the app (touches don't reach the player): kept, until it plays.
     */
    private void keepPlaying(Player player) {
        if (player == null) return;
        try {
            switch (underCover(player.getState(), sawPlaying, outsidePause)) {
                case SEEN_PLAYING:
                    sawPlaying = true;
                    outsidePause = false;
                    break;
                case KEEP_PAUSED:
                    if (!outsidePause) DebugLog.log("Ad cover: paused from outside the app, left paused");
                    outsidePause = true;
                    break;
                case PLAY:
                    player.play();
                    sawPlaying = true;
                    DebugLog.log("Ad cover: the player was paused under it, played (its sound off)");
                    break;
                default:
                    break;
            }
        } catch (Throwable t) {
            DebugLog.log("Ad cover: the player couldn't be played (" + t + ")");
        }
    }

    /** The cover off once the picture has caught up with the live edge (it plays that far behind). */
    private void coverOffAfterPicture() {
        // (until it's off, the cover follows the video as on every ad poll: off a screen left, back on a video back)
        if (!showCover()) removeCover();
        if (pictureEnd != 0) return;
        long behind = latencyMs(watched());
        pictureEnd = android.os.SystemClock.elapsedRealtime() + behind;
        main.postDelayed(coverOffLater, behind);
        main.postDelayed(followPicture, FOLLOW_MS);
        // (no stale end before it: the ad polls are over, and it would bare the ad's last seconds; still one after it)
        main.removeCallbacks(hideRunnable);
        main.postDelayed(hideRunnable, behind + STALE_MS);
        DebugLog.log("Ad cover: off in " + behind + " ms, when the picture is past the ad");
    }

    /**
     * Shows {@code text} briefly, for blocks that are over at once (a refused ad). {@code onShown}
     * runs (main thread) only if the user got to see it, as a label or a toast.
     */
    void flash(String text, Runnable onShown) {
        main.post(() -> safely(() -> {
            // An ongoing break keeps its own text (its label, or the cover): it already tells the user.
            // (an ad that plays keeps its own end too, its cover off the screen for now or not)
            if (cover != null || pictureOwed() || (label != null && !text.contentEquals(label.getText()))) {
                onShown.run();
                return;
            }
            if (showNow(text, FLASH_MS, false)) onShown.run();
        }));
    }

    /** The stream plays again inside the break: the cover off (the break's state goes on). */
    void holdOver() {
        main.post(() -> safely(() -> {
            waitCover = false;
            if (pictureOwed()) {
                coverOffAfterPicture(); // (the live edge is past the ad; the picture follows some seconds behind)
                return;
            }
            if (cover != null) DebugLog.log("Ad cover: the stream plays again");
            hideCover();
        }));
    }

    /** The player the cover muted, or null: still the one watched (its mute is the cover's, not the viewer's). */
    static Player coverMuted() {
        return coverMuted;
    }

    private static volatile Player coverMuted;

    /** The break is over. */
    void hide() {
        main.post(() -> safely(() -> {
            toasts.breakOver();
            waitCover = false;
            if (pictureOwed()) {
                hideLabel();
                coverOffAfterPicture();
                return;
            }
            hideNow();
        }));
    }

    private void show(String text, long visibleMs) {
        main.post(() -> safely(() -> showNow(text, visibleMs, true)));
    }

    /** Main thread work must never crash Twitch: failures become an error message (E7). */
    private void safely(Runnable work) {
        try {
            work.run();
        } catch (Throwable t) {
            DebugLog.log("Label failed: " + t);
            try {
                endAll(); // (nothing left half-way: no cover, no sound kept off)
            } catch (Throwable ignored) {
                // Nothing more to clean up.
            }
            problems.report(Problem.LABEL_FAILED, t.toString());
        }
    }

    /** The player watched; while the cover has it muted, that one (muted, it isn't found as watched). */
    private Player watched() {
        Player player = muted;
        return player != null ? player : PlayerRefresher.watchedPlayer();
    }

    /**
     * Covers the watched stream's video black with the count, or moves the cover with it; whether it could (no video
     * on screen, audio only, a small player: not).
     */
    private boolean showCover() {
        registerCallbacks();
        Player watched = watched();
        if (watched == null || PlayerRefresher.playsAudioOnly(watched)) return false;
        View surface = video.get();
        if (cover == null || surface == null || !cover.isAttachedToWindow() || !surface.isShown() || visibleArea(surface) == 0) {
            List<View> previews = new ArrayList<>();
            surface = findWatchedVideo(watched, previews);
            if (surface == null) return false;
        }
        if (inPictureInPicture(surface)) return false;
        hideLabel(); // (the cover says it all)
        dismissToast();
        if (cover == null || video.get() != surface || !cover.isAttachedToWindow()) {
            removeCover(); // (moved to another video view: the count and the mute go on)
            if (!placeCover(surface)) return false;
            sawPlaying = false; // (a new cover: the player is looked at afresh)
            outsidePause = false;
            video = new WeakReference<>(surface);
            surface.addOnLayoutChangeListener(follow);
            cover.announceForAccessibility(countdown.text(android.os.SystemClock.elapsedRealtime()) + ". " + AdCountdown.WHY);
            DebugLog.log("Ad cover shown over " + surface.getClass().getSimpleName() + " " + describe(surface)
                    + " (on top of the player, taking its touches)");
        }
        ViewGroup host = (ViewGroup) cover.getParent();
        placeOver(host, cover, surface);
        // (on top of whatever came onto the window since; bringToFront relayouts it, so only then)
        if (host.getChildAt(host.getChildCount() - 1) != cover) cover.bringToFront();
        String why = playedCover ? AdCountdown.PLAYS_WHY : AdCountdown.WHY;
        if (!why.contentEquals(coverWhy.getText())) coverWhy.setText(why);
        muteForCover(watched);
        tickCover();
        if (pictureEnd == 0) staleEndLater(); // (its end planned already: that one stands)
        return true;
    }

    /** The cover put in place: on the window, over the video and Twitch's controls on it. */
    private boolean placeCover(View surface) {
        Context context = surface.getContext();
        cover = createCover(context);
        ViewGroup host = hostFor(surface);
        if (host == null) {
            cover = null;
            return false;
        }
        host.addView(cover, new FrameLayout.LayoutParams(0, 0, Gravity.TOP | Gravity.START));
        placeOver(host, cover, surface);
        return true;
    }

    /** On the window: over the part of the video that is on screen. */
    private static void placeOver(ViewGroup host, View cover, View video) {
        Rect visible = new Rect();
        video.getGlobalVisibleRect(visible);
        int[] origin = new int[2];
        host.getLocationOnScreen(origin);
        int[] screen = new int[2];
        host.getRootView().getLocationOnScreen(screen);
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) cover.getLayoutParams();
        int left = visible.left - (origin[0] - screen[0]), top = visible.top - (origin[1] - screen[1]);
        if (params.leftMargin != left || params.topMargin != top || params.width != visible.width()
                || params.height != visible.height()) {
            params.width = visible.width();
            params.height = visible.height();
            params.setMargins(left, top, 0, 0);
            cover.setLayoutParams(params);
        }
    }

    private void tickCover() {
        main.removeCallbacks(tick);
        if (cover == null) return;
        long now = android.os.SystemClock.elapsedRealtime();
        String text = countdown.text(now);
        if (!text.contentEquals(coverTime.getText())) coverTime.setText(text);
        long next = countdown.nextTick(now);
        if (next >= 0) main.postDelayed(tick, next);
    }

    private FrameLayout createCover(Context context) {
        FrameLayout frame = new FrameLayout(context);
        frame.setBackgroundColor(Color.BLACK);
        // (a cover: every touch on the player stops here, taps, scrolls and its controls alike)
        frame.setClickable(true);
        frame.setFocusable(false);
        frame.setOnTouchListener((view, event) -> true);
        android.widget.LinearLayout column = new android.widget.LinearLayout(context);
        column.setOrientation(android.widget.LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        int side = dp(context, 24);
        column.setPadding(side, dp(context, 8), side, dp(context, 8));
        coverTime = new TextView(context);
        coverTime.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        coverTime.setTextColor(Color.WHITE);
        coverTime.setGravity(Gravity.CENTER);
        coverTime.setSingleLine(true);
        TextView why = new TextView(context);
        coverWhy = why;
        why.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        why.setTextColor(0xB3FFFFFF);
        why.setGravity(Gravity.CENTER);
        why.setText(playedCover ? AdCountdown.PLAYS_WHY : AdCountdown.WHY);
        why.setPadding(0, dp(context, 6), 0, 0);
        column.addView(coverTime, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(why, new android.widget.LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        frame.addView(column, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        return frame;
    }

    /** The watched player's sound off until the cover ends (a viewer's own mute is left theirs). */
    private void muteForCover(Player watched) {
        if (muted != null || watched == null) return;
        try {
            if (!watched.isMuted()) {
                watched.setMuted(true);
                muted = watched;
                coverMuted = watched;
                DebugLog.log("Ad cover: the stream's sound off until it goes");
            }
        } catch (Throwable t) {
            DebugLog.log("Ad cover: the sound couldn't be turned off (" + t + ")");
        }
    }

    /** The cover off, the count forgotten, and the sound back if the cover turned it off. */
    private void hideCover() {
        countdown.clear();
        main.removeCallbacks(coverOffLater);
        main.removeCallbacks(followPicture);
        pictureEnd = 0;
        waitCover = false;
        playedCover = false;
        sawPlaying = false;
        outsidePause = false;
        removeCover();
        Player player = muted;
        muted = null;
        coverMuted = null;
        if (player != null) {
            try {
                if (player.isMuted()) player.setMuted(false); // (unmuted meanwhile: the viewer's, left so)
                DebugLog.log("Ad cover: the stream's sound back on");
            } catch (Throwable t) {
                DebugLog.log("Ad cover: the sound couldn't be turned on again (" + t + ")"); // (a released player)
            }
        }
    }

    /** The cover's view off the screen. */
    private void removeCover() {
        main.removeCallbacks(tick);
        if (cover != null) {
            DebugLog.log("Ad cover hidden");
            if (cover.getParent() instanceof ViewGroup) ((ViewGroup) cover.getParent()).removeView(cover);
            cover = null;
            coverTime = null;
            coverWhy = null;
            if (label == null) {
                View surface = video.get();
                if (surface != null) surface.removeOnLayoutChangeListener(follow);
                video = new WeakReference<>(null);
            }
        }
    }

    /** Returns whether the user got to see it (label or toast); {@code duringBreak} for break labels. */
    private boolean showNow(String text, long visibleMs, boolean duringBreak) {
        registerCallbacks();
        Player watched = watched();
        if (watched == null) {
            hideNow();
            DebugLog.log("Label not shown (" + text + "): no stream playing");
            return false;
        }
        if (PlayerRefresher.playsAudioOnly(watched)) {
            // No video to put it on (its hidden view would place the label over the header).
            hideNow();
            DebugLog.log("Label not shown (" + text + "): audio only");
            return fallbackToast(text, duringBreak);
        }
        // During a break this runs on every poll: while the label still sits over a visible video,
        // only its text and timeout change, without searching every window for the video again.
        View current = video.get();
        if (current != null && inPictureInPicture(current)) {
            // The stream moved into a small player: no label there (see inPictureInPicture).
            hideNow();
            DebugLog.log("Label not shown (" + text + "): picture in picture");
            return false;
        }
        if (label != null && label.isAttachedToWindow() && current != null && current.isShown()
                && visibleArea(current) > 0 && label.getParent() instanceof ViewGroup
                && label.getRootView() == current.getRootView()) {
            dismissToast();
            if (!text.contentEquals(label.getText())) label.setText(text);
            ViewGroup parent = (ViewGroup) label.getParent();
            // The video can move without a layout of its own (a dragged mini player, a scrolling parent).
            place(parent, label, current);
            if (parent.getChildAt(parent.getChildCount() - 1) != label) label.bringToFront();
            if (pictureEnd == 0) { // (a played ad's end planned already: a label doesn't bring it forward)
                main.removeCallbacks(hideRunnable);
                main.postDelayed(hideRunnable, visibleMs);
            }
            return true;
        }
        List<View> previews = new ArrayList<>();
        View surface = findWatchedVideo(watched, previews);
        if (surface == null && !previews.isEmpty()) {
            // Only feed previews are on screen (the stream plays on in the background or a mini
            // player that is not visible): the user is looking for a stream, so nothing is shown.
            hideNow();
            DebugLog.log("Label not shown (" + text + "): only feed previews on screen");
            return false;
        }
        if (surface != null && inPictureInPicture(surface)) {
            hideNow();
            DebugLog.log("Label not shown (" + text + "): picture in picture");
            return false;
        }
        if (surface == null) {
            hideNow();
            DebugLog.log("Label not shown (" + text + "): the stream's video is not on screen");
            // Something plays with sound but its video cannot be found (audio only, a player in
            // another window): the block is still shown, as a short message.
            return fallbackToast(text, duringBreak);
        }
        ViewGroup host = hostFor(surface);
        if (host == null) {
            hideNow();
            DebugLog.log("Label not shown (" + text + "): no window to show it in");
            return fallbackToast(text, duringBreak);
        }

        if (label == null || label.getParent() != host || video.get() != surface) {
            hideNow();
            label = createLabel(host.getContext());
            host.addView(label, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));
            video = new WeakReference<>(surface);
            // Follows the video into full screen and back, and through rotations.
            surface.addOnLayoutChangeListener(follow);
            DebugLog.log("Label shown: " + text + " in " + host.getClass().getSimpleName()
                    + " over " + surface.getClass().getSimpleName() + " " + describe(surface));
        }
        // The label and a toast are never on screen together: the label takes over.
        dismissToast();
        if (!text.contentEquals(label.getText())) label.setText(text);
        place(host, label, surface);
        // bringToFront relayouts the whole window, so only when something else covers the label.
        if (host.getChildAt(host.getChildCount() - 1) != label) label.bringToFront();
        if (pictureEnd == 0) { // (a played ad's end planned already: a label doesn't bring it forward)
            main.removeCallbacks(hideRunnable);
            main.postDelayed(hideRunnable, visibleMs);
        }
        return true;
    }

    /**
     * Shows the block as a toast when the label cannot be placed over the video. Only while one of
     * Twitch's screens is in front: with the app in the background (audio playing on) or a screen
     * being left, a toast would land over other apps or the main page. One per break (see ToastThrottle).
     */
    private boolean fallbackToast(String text, boolean duringBreak) {
        if (resumedActivity.get() == null) {
            DebugLog.log("No message for \"" + text + "\": Twitch is not in front");
            return false;
        }
        // Already told during this break.
        if (!toasts.allow(duringBreak)) return true;
        Application app = currentApplication();
        if (app == null) {
            problems.report(Problem.LABEL_FAILED, "no screen to show \"" + text + "\" on");
            return false;
        }
        // Only called after hideNow(): no label is on screen while the toast shows.
        dismissToast();
        toast = Toast.makeText(app, text, Toast.LENGTH_SHORT);
        toast.show();
        DebugLog.log("Shown as a message instead: " + text);
        return true;
    }

    private void dismissToast() {
        if (toast == null) return;
        toast.cancel();
        toast = null;
    }

    private void replace() {
        safely(() -> {
            View surface = video.get();
            if (cover != null && surface != null && cover.getParent() instanceof ViewGroup
                    && cover.getParent() != surface.getParent()) {
                placeOver((ViewGroup) cover.getParent(), cover, surface);
            }
            if (label == null || surface == null || !(label.getParent() instanceof ViewGroup)) return;
            if (visibleArea(surface) == 0) {
                hideNow();
                return;
            }
            place((ViewGroup) label.getParent(), label, surface);
        });
    }

    /**
     * Nothing on the video (it left the screen, or a label can't be put on it). An ad that plays keeps its sound off,
     * its count and its end: only the cover's view goes (put back on the next poll, once the video is there again).
     */
    private void hideNow() {
        if (pictureOwed()) {
            removeCover();
            hideLabel();
            if (pictureEnd == 0) staleEndLater(); // (its end planned already: that one stands)
            return;
        }
        endAll();
    }

    /** All off after STALE_MS unless a poll renews it: nothing kept on (a cover, the sound off) once the polls stop. */
    private void staleEndLater() {
        main.removeCallbacks(hideRunnable);
        main.postDelayed(hideRunnable, STALE_MS);
    }

    private void endAll() {
        main.removeCallbacks(hideRunnable);
        hideCover();
        hideLabel();
    }

    private void hideLabel() {
        if (cover == null) {
            View surface = video.get();
            if (surface != null) surface.removeOnLayoutChangeListener(follow);
            video = new WeakReference<>(null);
        }
        if (label != null) {
            DebugLog.log("Label hidden");
            if (label.getParent() instanceof ViewGroup) ((ViewGroup) label.getParent()).removeView(label);
        }
        label = null;
    }

    /**
     * The video view of {@code watched}: a SurfaceView whose surface is the one the player draws on,
     * else the most visible video view inside Twitch's player view, else the most visible one.
     */
    private View findWatchedVideo(Player watched, List<View> previews) {
        Surface surface = PlayerRefresher.surfaceOf(watched);
        List<View> all = new ArrayList<>();
        for (View root : Windows.roots(resumedActivity.get())) collectVideoViews(root, all);
        // Videos in a scrolling list are feed previews (Live, Following, vertical feed), never the
        // stream being watched: Twitch's TextureViews cannot be matched to their player, so without
        // this the most visible preview would get the label of a stream playing elsewhere.
        List<View> candidates = new ArrayList<>();
        for (View view : all) {
            if (inScrollingList(view)) previews.add(view);
            else candidates.add(view);
        }

        for (View candidate : candidates) {
            if (surface != null && candidate instanceof SurfaceView
                    && ((SurfaceView) candidate).getHolder().getSurface() == surface) {
                return candidate;
            }
        }
        View inPlayer = mostVisible(candidates, true);
        return inPlayer != null ? inPlayer : mostVisible(candidates, false);
    }

    private static void collectVideoViews(View view, List<View> into) {
        if (view == null || !view.isShown()) return;
        if (view instanceof SurfaceView || view instanceof TextureView) {
            if (visibleArea(view) > 0) into.add(view);
            return;
        }
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) collectVideoViews(group.getChildAt(i), into);
    }

    private static View mostVisible(List<View> candidates, boolean onlyInPlayer) {
        View best = null;
        long bestArea = 0;
        for (View candidate : candidates) {
            if (onlyInPlayer && !insideTwitchPlayer(candidate)) continue;
            long area = visibleArea(candidate);
            if (area > bestArea) {
                bestArea = area;
                best = candidate;
            }
        }
        return best;
    }

    /**
     * Whether {@code video} plays in a small player: Android's picture in picture window over other
     * apps, or Twitch's own mini player in a corner of the app. The user asked for no label there
     * (and no message instead); it comes back when the stream is opened again during the break.
     */
    private static boolean inPictureInPicture(View video) {
        Activity activity = activityOf(video.getContext());
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && activity.isInPictureInPictureMode()) {
            return true;
        }
        View root = video.getRootView();
        if (root == null) return false;
        Rect visible = new Rect();
        if (!video.getGlobalVisibleRect(visible)) return false;
        return isMiniPlayer(visible.left, visible.width(), root.getWidth());
    }

    /**
     * Twitch's mini player sits in a corner, under half the screen wide, and grows or shrinks there
     * when it comes back from picture in picture. The stream and past broadcast screens show the
     * video across the whole width, or centred in full screen when the video is narrower than the screen.
     */
    static boolean isMiniPlayer(int left, int width, int windowWidth) {
        if (width <= 0 || windowWidth <= 0) return false;
        if (width * 2 < windowWidth) return true;
        boolean fullWidth = width * 100 >= windowWidth * 95;
        int offCentre = Math.abs(2 * left + width - windowWidth);
        return !fullWidth && offCentre * 10 > windowWidth;
    }

    /**
     * Whether {@code video} is an item of a vertically scrolling list. Twitch's feeds are lists of
     * playing previews; the stream and past broadcast screens keep their player outside any list.
     * Decided by the layout, not by player types, which Twitch changes.
     */
    private static boolean inScrollingList(View video) {
        return Ancestors.any(video,
                view -> view.getParent() instanceof View ? (View) view.getParent() : null,
                view -> view instanceof ViewGroup && (view.canScrollVertically(1) || view.canScrollVertically(-1)));
    }

    private static boolean insideTwitchPlayer(View view) {
        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) {
            if (parent.getClass().getSimpleName().equals(TWITCH_PLAYER_VIEW)) return true;
        }
        return false;
    }

    /** The video's window root, if it can hold the label; else the activity's window. */
    private ViewGroup hostFor(View surface) {
        View root = surface.getRootView();
        if (root instanceof FrameLayout) return (ViewGroup) root;
        Activity activity = resumedActivity.get();
        if (activity == null) activity = activityOf(surface.getContext());
        if (activity == null) return null;
        View decor = activity.getWindow().getDecorView();
        return decor instanceof FrameLayout ? (ViewGroup) decor : null;
    }

    private static Activity activityOf(Context context) {
        for (Context c = context; c != null; c = c instanceof ContextWrapper ? ((ContextWrapper) c).getBaseContext() : null) {
            if (c instanceof Activity) return (Activity) c;
            if (!(c instanceof ContextWrapper)) break;
        }
        return null;
    }

    /** How many pixels of {@code view} are on screen, after clipping by its parents and the screen. */
    private static long visibleArea(View view) {
        if (view == null) return 0;
        Rect visible = new Rect();
        if (!view.getGlobalVisibleRect(visible)) return 0;
        return (long) visible.width() * visible.height();
    }

    private static String describe(View view) {
        Rect visible = new Rect();
        view.getGlobalVisibleRect(visible);
        return view.getWidth() + "x" + view.getHeight() + ", visible " + visible.toShortString()
                + (insideTwitchPlayer(view) ? ", in TwitchPlayerView" : "");
    }

    private static TextView createLabel(Context context) {
        TextView view = new TextView(context);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        view.setTextColor(Color.WHITE);
        view.setSingleLine(true);
        int horizontal = dp(context, 8);
        int vertical = dp(context, 3);
        view.setPadding(horizontal, vertical, horizontal, vertical);

        view.setBackground(new app.morphed.extension.twitch.ui.Squircle(0xB3000000, dp(context, 8)));
        // No elevation shadow; the label is added last to the window, so it is drawn on top anyway.
        view.setOutlineProvider(null);
        view.setClickable(false);
        view.setFocusable(false);
        view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        return view;
    }

    /**
     * Top left corner of the part of the video that is on screen: in full screen the video can be
     * cropped (wider than the screen), and its own corner is then off screen.
     */
    private static void place(ViewGroup host, TextView label, View video) {
        Context context = host.getContext();
        int margin = dp(context, 8);
        // Visible rect in the coordinates of the window's root view, which is the label's parent.
        Rect visible = new Rect();
        video.getGlobalVisibleRect(visible);
        int left = Math.max(0, visible.left);
        int top = Math.max(0, visible.top);
        // In fullscreen there is no status bar and the video reaches the screen edge, where the
        // camera cutout can be (on the left in landscape). Keep the label clear of it.
        WindowInsets insets = host.getRootWindowInsets();
        DisplayCutout cutout = insets != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ? insets.getDisplayCutout() : null;
        if (cutout != null) {
            left = Math.max(left, cutout.getSafeInsetLeft());
            top = Math.max(top, cutout.getSafeInsetTop());
        }

        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) label.getLayoutParams();
        if (params.leftMargin != left + margin || params.topMargin != top + margin) {
            params.setMargins(left + margin, top + margin, margin, margin);
            label.setLayoutParams(params);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private void registerCallbacks() {
        if (callbacksRegistered) return;
        Application application = currentApplication();
        if (application == null) return;
        callbacksRegistered = true;
        // The screen with the player is usually already showing when the first ad arrives.
        resumedActivity = new WeakReference<>(findResumedActivity());
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(Activity activity) {
                resumedActivity = new WeakReference<>(activity);
            }

            @Override
            public void onActivityPaused(Activity activity) {
                if (resumedActivity.get() == activity) resumedActivity = new WeakReference<>(null);
                if (label != null && activityOf(label.getContext()) == activity) safely(AdBreakIndicator.this::hideNow);
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    /** The activity in the foreground, read from ActivityThread; null if Android blocks the lookup. */
    private static Activity findResumedActivity() {
        try {
            Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
            Object activityThread = activityThreadClass.getMethod("currentActivityThread").invoke(null);
            Field activitiesField = activityThreadClass.getDeclaredField("mActivities");
            activitiesField.setAccessible(true);
            Map<?, ?> activities = (Map<?, ?>) activitiesField.get(activityThread);
            if (activities == null) return null;
            for (Object record : activities.values()) {
                Field pausedField = record.getClass().getDeclaredField("paused");
                pausedField.setAccessible(true);
                if (pausedField.getBoolean(record)) continue;
                Field activityField = record.getClass().getDeclaredField("activity");
                activityField.setAccessible(true);
                return (Activity) activityField.get(record);
            }
        } catch (Throwable t) {
            // The video's own context is used instead.
            DebugLog.log("Label: screen in front not readable (" + t + ")");
        }
        return null;
    }

    static Application currentApplication() {
        try {
            return (Application) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
        } catch (Throwable t) {
            return null;
        }
    }
}
