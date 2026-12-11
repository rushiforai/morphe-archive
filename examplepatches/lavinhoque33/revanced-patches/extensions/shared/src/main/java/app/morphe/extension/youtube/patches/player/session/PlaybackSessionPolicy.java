/*
 * Copyright (C) 2026 lavinhoque33
 *
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 *
 * Ported from Morphe's "Continue watching on startup":
 * Copyright 2026 Morphe. https://github.com/MorpheApp/morphe-patches/pull/5436
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches.player.session;

import android.os.IBinder;

import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.youtube.shared.PlayerType;

/**
 * Every decision of the watch session that does not need Android: what is saved, what is restored and when,
 * which of the stock resume and the saved session wins. Kept apart so each rule can be tested.
 */
final class PlaybackSessionPolicy {
    /** The saved session is not restored after this long. */
    static final long EXPIRY_MS = 7L * 24 * 60 * 60 * 1000;
    /** A saved time this far ahead of the clock means the clock was changed, which makes the session unreliable. */
    static final long CLOCK_SKEW_MS = 60L * 60 * 1000;
    static final long SAVE_INTERVAL_MS = 5_000;
    /** A video this close to its end restarts instead of resuming at the very end. */
    static final long END_MARGIN_MS = 5_000;
    /** The prefix of the playlists YouTube makes for its own queue, which only exist while it is open. */
    private static final String STOCK_QUEUE_PREFIX = "QP";
    private static final int NAVIGATION_WATCH_ENDPOINT = 48_687_757;
    private static final int WATCH_VIDEO_ID = 1;
    private static final int WATCH_PLAYLIST_ID = 2;

    private PlaybackSessionPolicy() {
    }

    // region save

    enum SaveVerdict {
        /** The playing video is the session. */
        SAVE,
        /** Nothing is written or removed. */
        IGNORE,
        /** What is playing cannot be restored, so the older session must not come back instead of it. */
        CLEAR
    }

    /**
     * @param accountUsable Whether the account is known, signed in and not incognito.
     * @param playerShown   Whether a regular watch player is shown, in any size.
     * @param positionKnown Whether the playback time is known.
     */
    static SaveVerdict saveVerdict(boolean accountUsable, boolean playerShown, boolean positionKnown,
                                   boolean isShort, boolean isLive, boolean isDownloadedFile, boolean isGhost) {
        if (!accountUsable || !playerShown || !positionKnown) return SaveVerdict.IGNORE;
        if (isShort || isLive || isDownloadedFile || isGhost) return SaveVerdict.CLEAR;

        return SaveVerdict.SAVE;
    }

    /**
     * @param sameVideoAsLastSave Whether the playing video is the one that was looked at when it was last saved.
     * @param lastSave            When it was last saved, or negative if it was not.
     */
    static boolean shouldSave(boolean flush, boolean sameVideoAsLastSave, long now, long lastSave) {
        if (flush || !sameVideoAsLastSave || lastSave < 0) return true;

        return now - lastSave >= SAVE_INTERVAL_MS;
    }

    /**
     * @return The position to save, or negative if it cannot be saved.
     */
    static long normalizePosition(long positionMs, long lengthMs) {
        if (positionMs < 0) return -1;

        return lengthMs > 0 && positionMs >= lengthMs - END_MARGIN_MS ? 0 : positionMs;
    }

    /**
     * @return The playlist to save for the session, which is empty for a playlist that cannot be opened again.
     */
    static String playlistToSave(@Nullable String playlistId) {
        if (playlistId == null || playlistId.isEmpty() || playlistId.startsWith(STOCK_QUEUE_PREFIX)) return "";

        return playlistId;
    }

    // endregion

    // region restore

    static boolean isExpired(long savedAtMs, long now) {
        return now - savedAtMs > EXPIRY_MS || savedAtMs - now > CLOCK_SKEW_MS;
    }

    /**
     * Whether the app was started to be used, and not to open a link, a notification or a share. A start that
     * has a saved instance state is the activity of a process that was alive, which already shows what it showed.
     */
    static boolean isPlainLaunch(boolean firstActivity, boolean hasSavedState, @Nullable String action,
                                 boolean hasData) {
        return (firstActivity || !hasSavedState) && "android.intent.action.MAIN".equals(action) && !hasData;
    }

    enum StartupPlayer {
        AVAILABLE, TRANSITIONING, OPEN
    }

    /**
     * The player type is shared by the whole process, so after the task was removed an old player may keep its last
     * type while the new activity has no player yet. A watch player of another window than the one the app
     * started in is therefore not the player of the new start.
     *
     * @param watchWindow   The window of the watch player view, or null if that is not shown or not known.
     * @param startupWindow The window of the activity that is starting.
     */
    static StartupPlayer startupPlayer(PlayerType type, boolean shortsOpen, @Nullable IBinder watchWindow,
                                       @Nullable IBinder startupWindow) {
        if (shortsOpen) return StartupPlayer.OPEN;
        if (type.isNoneOrHidden() || type == PlayerType.INLINE_MINIMAL || watchWindow == null) {
            return StartupPlayer.AVAILABLE;
        }
        if (!watchWindow.equals(startupWindow)
                || type == PlayerType.WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED
                || type == PlayerType.WATCH_WHILE_SLIDING_FULLSCREEN_DISMISSED) {
            return StartupPlayer.TRANSITIONING;
        }

        return StartupPlayer.OPEN;
    }

    enum StartupDecision {
        /** Not ready yet, ask again shortly. */
        WAIT,
        RESTORE,
        CANCEL_NOTHING_SAVED,
        CANCEL_EXPIRED,
        CANCEL_TIMEOUT,
        CANCEL_GHOST,
        CANCEL_NO_MINIPLAYER,
        CANCEL_OTHER_ACCOUNT,
        CANCEL_PLAYER_OPEN,
        CANCEL_TASK_GONE
    }

    /**
     * Everything the decision depends on.
     *
     * @param snapshot          The saved session, or null.
     * @param wallClockNow      The time of the clock, in epoch milliseconds, which the snapshot was written with.
     * @param now               The elapsed realtime, which the deadline is in.
     * @param account           The digest of the signed-in account, or null if it is not known yet or unusable.
     * @param routerReady       Whether the command router of the activity exists.
     * @param windowFocused     Whether the window of the activity has the focus.
     * @param online            Whether the internet can be reached.
     * @param miniplayerEnabled Whether a miniplayer can show the session, which is not the case when the
     *                          miniplayer is disabled.
     */
    record StartupInput(@Nullable PlaybackSessionSnapshot snapshot, long wallClockNow, long now, long deadline,
                        @Nullable String account, boolean ghostActive, boolean online, boolean miniplayerEnabled,
                        boolean routerReady, boolean windowFocused, boolean activityGone,
                        StartupPlayer player) {
    }

    /**
     * Decides what the start does with the saved session. Whatever cannot change within the start ends it at once,
     * and what can, such as the account becoming known or the network being validated, is waited for until the
     * deadline.
     */
    static StartupDecision startupDecision(StartupInput in) {
        if (in.activityGone) return StartupDecision.CANCEL_TASK_GONE;
        if (in.snapshot == null) return StartupDecision.CANCEL_NOTHING_SAVED;
        if (isExpired(in.snapshot.savedAtMs(), in.wallClockNow)) return StartupDecision.CANCEL_EXPIRED;
        if (in.ghostActive) return StartupDecision.CANCEL_GHOST;
        if (!in.miniplayerEnabled) return StartupDecision.CANCEL_NO_MINIPLAYER;
        if (in.now >= in.deadline) return StartupDecision.CANCEL_TIMEOUT;
        if (in.account == null || !in.routerReady || !in.windowFocused || !in.online
                || in.player == StartupPlayer.TRANSITIONING) {
            return StartupDecision.WAIT;
        }
        if (!in.account.equals(in.snapshot.account())) return StartupDecision.CANCEL_OTHER_ACCOUNT;
        if (in.player == StartupPlayer.OPEN) return StartupDecision.CANCEL_PLAYER_OPEN;

        return StartupDecision.RESTORE;
    }

    /**
     * Whether the Premium "Continue watching" of the app has to give way, because the saved session is about to be
     * restored. Only a session of the signed-in account that is going to be restored counts, so a start that
     * restores nothing leaves the app's own behavior as it is.
     */
    static boolean suppressNativeResume(boolean enabled, boolean startupPending,
                                        @Nullable PlaybackSessionSnapshot snapshot, @Nullable String account,
                                        boolean miniplayerEnabled, boolean ghostActive, long now) {
        return enabled && startupPending && snapshot != null && account != null && account.equals(snapshot.account())
                && miniplayerEnabled && !ghostActive && !isExpired(snapshot.savedAtMs(), now);
    }

    /**
     * The watch command that opens the session. The server finds the video in its playlist by the video id.
     */
    static byte[] watchCommand(String videoId, @Nullable String playlistId) {
        ByteArrayOutputStream endpoint = new ByteArrayOutputStream();
        writeString(endpoint, WATCH_VIDEO_ID, videoId);
        if (playlistId != null && !playlistId.isEmpty()) writeString(endpoint, WATCH_PLAYLIST_ID, playlistId);

        ByteArrayOutputStream command = new ByteArrayOutputStream();
        writeBytes(command, NAVIGATION_WATCH_ENDPOINT, endpoint.toByteArray());

        return command.toByteArray();
    }

    private static void writeString(ByteArrayOutputStream out, int field, String value) {
        writeBytes(out, field, value.getBytes(StandardCharsets.UTF_8));
    }

    private static void writeBytes(ByteArrayOutputStream out, int field, byte[] value) {
        writeVarint(out, ((long) field << 3) | 2);
        writeVarint(out, value.length);
        out.write(value, 0, value.length);
    }

    private static void writeVarint(ByteArrayOutputStream out, long value) {
        while ((value & ~0x7FL) != 0) {
            out.write((int) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
        out.write((int) value);
    }

    // endregion

    // region restored player

    /**
     * What the player of the restored session is doing, which decides when it is played and when the restore
     * controls and label are shown. Only used on the main thread.
     */
    static final class RestoredWatch {
        static final long EXPANDED_PLAY_TIMEOUT_MS = 5_000;

        final String videoId;
        boolean startedPlaying;
        /** Whether the video was the one of the player, which it is not until its player response is loaded. */
        boolean seen;
        private boolean wasMinimized;
        private boolean playRequested;
        private long playDeadline;

        RestoredWatch(String videoId) {
            this.videoId = videoId;
        }

        /**
         * @return The deadline to play the video until, if the player was expanded from the miniplayer, or 0.
         */
        long onPlayerTypeChanged(PlayerType type, long now) {
            if (type == PlayerType.WATCH_WHILE_MINIMIZED) {
                wasMinimized = true;
                playDeadline = 0;
            } else if (wasMinimized && type.isMaximizedOrFullscreen()) {
                wasMinimized = false;
                if (!startedPlaying && !playRequested) {
                    playDeadline = now + EXPANDED_PLAY_TIMEOUT_MS;
                    return playDeadline;
                }
            }

            return 0;
        }

        boolean canPlayOnExpand(PlayerType type, long deadline, long now) {
            return playDeadline == deadline && now < deadline && type.isMaximizedOrFullscreen()
                    && !startedPlaying && !playRequested;
        }

        void onPlayRequested() {
            playRequested = true;
        }

        /**
         * Whether the label and the play control of the restore are shown: until the video plays, in the miniplayer.
         */
        boolean awaitingPlayback(PlayerType type) {
            return !startedPlaying && type == PlayerType.WATCH_WHILE_MINIMIZED;
        }
    }

    // endregion

    // region dismissal

    /**
     * Whether the player type change is the user closing the miniplayer, or a regular player that is replaced by
     * a Short. Both end the session. The change counts only in the foreground, as the player types also change while
     * the app is torn down.
     */
    static boolean isMiniplayerDismissal(PlayerType from, PlayerType to, boolean activityResumedAndFocused) {
        if (!activityResumedAndFocused) return false;
        final boolean wasMinimized = from == PlayerType.WATCH_WHILE_MINIMIZED
                || from == PlayerType.WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED;
        final boolean closed = to == PlayerType.WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED
                || to == PlayerType.NONE || to == PlayerType.HIDDEN;

        return wasMinimized && closed;
    }

    // endregion
}
