/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-11.
 */

package app.morphe.extension.youtube.patches.player.session;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.os.IBinder;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;

import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.RestoredWatch;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.SaveVerdict;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.StartupDecision;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.StartupInput;
import app.morphe.extension.youtube.patches.player.session.PlaybackSessionPolicy.StartupPlayer;
import app.morphe.extension.youtube.shared.PlayerType;

public class PlaybackSessionPolicyTest {
    private static final long NOW = 1_800_000_000_000L;
    private static final long DAY = 24L * 60 * 60 * 1000;
    private static final String ACCOUNT = "acct";

    private static PlaybackSessionSnapshot snapshot(long savedAt) {
        return new PlaybackSessionSnapshot(ACCOUNT, "dQw4w9WgXcQ", 12_000, "", savedAt);
    }

    private static IBinder binder() {
        return (IBinder) Proxy.newProxyInstance(IBinder.class.getClassLoader(), new Class<?>[]{IBinder.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "equals" -> proxy == args[0];
                    case "hashCode" -> System.identityHashCode(proxy);
                    default -> null;
                });
    }

    // region save

    @Test
    public void regularVideoOfSignedInAccountIsSaved() {
        assertEquals(SaveVerdict.SAVE,
                PlaybackSessionPolicy.saveVerdict(true, true, true, false, false, false, false));
    }

    @Test
    public void whatCannotBeRestoredClearsTheOlderSession() {
        assertEquals(SaveVerdict.CLEAR, PlaybackSessionPolicy.saveVerdict(true, true, true, true, false, false, false));
        assertEquals(SaveVerdict.CLEAR, PlaybackSessionPolicy.saveVerdict(true, true, true, false, true, false, false));
        assertEquals(SaveVerdict.CLEAR, PlaybackSessionPolicy.saveVerdict(true, true, true, false, false, true, false));
        assertEquals(SaveVerdict.CLEAR, PlaybackSessionPolicy.saveVerdict(true, true, true, false, false, false, true));
    }

    @Test
    public void unusableAccountOrNoPlayerTouchesNothing() {
        assertEquals(SaveVerdict.IGNORE,
                PlaybackSessionPolicy.saveVerdict(false, true, true, false, false, false, false));
        // Incognito playing a Short or a Ghost video must not clear the session of the real account either.
        assertEquals(SaveVerdict.IGNORE, PlaybackSessionPolicy.saveVerdict(false, true, true, true, true, true, true));
        assertEquals(SaveVerdict.IGNORE,
                PlaybackSessionPolicy.saveVerdict(true, false, true, false, false, false, false));
        assertEquals(SaveVerdict.IGNORE,
                PlaybackSessionPolicy.saveVerdict(true, true, false, false, false, false, false));
    }

    @Test
    public void saveIsThrottledExceptForFlushNewVideoAndFirstSave() {
        assertTrue(PlaybackSessionPolicy.shouldSave(false, true, 10_000, -1));
        assertFalse(PlaybackSessionPolicy.shouldSave(false, true, 14_999, 10_000));
        assertTrue(PlaybackSessionPolicy.shouldSave(false, true, 15_000, 10_000));
        assertTrue(PlaybackSessionPolicy.shouldSave(true, true, 10_001, 10_000));
        assertTrue(PlaybackSessionPolicy.shouldSave(false, false, 10_001, 10_000));
    }

    @Test
    public void positionNearTheEndRestartsAndUnknownPositionIsNotSaved() {
        assertEquals(-1, PlaybackSessionPolicy.normalizePosition(-1, 100_000));
        assertEquals(60_000, PlaybackSessionPolicy.normalizePosition(60_000, 100_000));
        assertEquals(94_999, PlaybackSessionPolicy.normalizePosition(94_999, 100_000));
        assertEquals(0, PlaybackSessionPolicy.normalizePosition(95_000, 100_000));
        assertEquals(0, PlaybackSessionPolicy.normalizePosition(100_000, 100_000));
        assertEquals(60_000, PlaybackSessionPolicy.normalizePosition(60_000, 0));
    }

    @Test
    public void onlyServerPlaylistsAreSaved() {
        assertEquals("", PlaybackSessionPolicy.playlistToSave(null));
        assertEquals("", PlaybackSessionPolicy.playlistToSave(""));
        assertEquals("", PlaybackSessionPolicy.playlistToSave("QPabc123"));
        assertEquals("PLabc123", PlaybackSessionPolicy.playlistToSave("PLabc123"));
        assertEquals("RDdQw4w9WgXcQ", PlaybackSessionPolicy.playlistToSave("RDdQw4w9WgXcQ"));
    }

    // endregion

    // region restore

    @Test
    public void sessionExpiresAfterSevenDaysAndWhenTheClockWasSetBack() {
        assertFalse(PlaybackSessionPolicy.isExpired(NOW - 7 * DAY, NOW));
        assertTrue(PlaybackSessionPolicy.isExpired(NOW - 7 * DAY - 1, NOW));
        assertFalse(PlaybackSessionPolicy.isExpired(NOW + 60 * 60 * 1000, NOW));
        assertTrue(PlaybackSessionPolicy.isExpired(NOW + 60 * 60 * 1000 + 1, NOW));
    }

    @Test
    public void onlyAPlainLaunchOfAFreshProcessOrTaskRestores() {
        String main = "android.intent.action.MAIN";
        assertTrue(PlaybackSessionPolicy.isPlainLaunch(true, false, main, false));
        assertTrue(PlaybackSessionPolicy.isPlainLaunch(false, false, main, false));
        // A recreated activity of a live process.
        assertFalse(PlaybackSessionPolicy.isPlainLaunch(false, true, main, false));
        // Links, shares and notifications win.
        assertFalse(PlaybackSessionPolicy.isPlainLaunch(true, false, "android.intent.action.VIEW", true));
        assertFalse(PlaybackSessionPolicy.isPlainLaunch(true, false, main, true));
        assertFalse(PlaybackSessionPolicy.isPlainLaunch(true, false, null, false));
        assertFalse(PlaybackSessionPolicy.isPlainLaunch(true, false, "android.intent.action.SEND", false));
    }

    @Test
    public void startupPlayerIgnoresPlayersOfOtherWindows() {
        IBinder window = binder();
        IBinder other = binder();

        assertEquals(StartupPlayer.AVAILABLE,
                PlaybackSessionPolicy.startupPlayer(PlayerType.NONE, false, null, window));
        assertEquals(StartupPlayer.AVAILABLE,
                PlaybackSessionPolicy.startupPlayer(PlayerType.HIDDEN, false, window, window));
        assertEquals(StartupPlayer.AVAILABLE,
                PlaybackSessionPolicy.startupPlayer(PlayerType.INLINE_MINIMAL, false, window, window));
        assertEquals(StartupPlayer.AVAILABLE,
                PlaybackSessionPolicy.startupPlayer(PlayerType.WATCH_WHILE_MAXIMIZED, false, null, window));
        assertEquals(StartupPlayer.OPEN,
                PlaybackSessionPolicy.startupPlayer(PlayerType.WATCH_WHILE_MAXIMIZED, false, window, window));
        assertEquals(StartupPlayer.OPEN,
                PlaybackSessionPolicy.startupPlayer(PlayerType.WATCH_WHILE_MINIMIZED, false, window, window));
        assertEquals(StartupPlayer.TRANSITIONING,
                PlaybackSessionPolicy.startupPlayer(PlayerType.WATCH_WHILE_MAXIMIZED, false, other, window));
        assertEquals(StartupPlayer.TRANSITIONING, PlaybackSessionPolicy.startupPlayer(
                PlayerType.WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED, false, window, window));
        assertEquals(StartupPlayer.OPEN, PlaybackSessionPolicy.startupPlayer(PlayerType.NONE, true, null, window));
    }

    private static StartupInput ready() {
        return new StartupInput(snapshot(NOW - DAY), NOW, 1_000, 11_000, ACCOUNT, false, true, true, true, true,
                false, StartupPlayer.AVAILABLE);
    }

    private static StartupInput with(StartupInput in, java.util.function.UnaryOperator<Builder> change) {
        return change.apply(new Builder(in)).build();
    }

    /** Copy of {@link StartupInput} with replaceable fields. */
    private static final class Builder {
        PlaybackSessionSnapshot snapshot;
        long wallClockNow, now, deadline;
        String account;
        boolean ghost, online, miniplayer, router, focused, gone;
        StartupPlayer player;

        Builder(StartupInput in) {
            snapshot = in.snapshot();
            wallClockNow = in.wallClockNow();
            now = in.now();
            deadline = in.deadline();
            account = in.account();
            ghost = in.ghostActive();
            online = in.online();
            miniplayer = in.miniplayerEnabled();
            router = in.routerReady();
            focused = in.windowFocused();
            gone = in.activityGone();
            player = in.player();
        }

        StartupInput build() {
            return new StartupInput(snapshot, wallClockNow, now, deadline, account, ghost, online, miniplayer, router,
                    focused, gone, player);
        }
    }

    @Test
    public void readyStartupRestores() {
        assertEquals(StartupDecision.RESTORE, PlaybackSessionPolicy.startupDecision(ready()));
    }

    @Test
    public void startupWaitsForWhatCanStillArrive() {
        assertEquals(StartupDecision.WAIT, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.account = null;
            return b;
        })));
        assertEquals(StartupDecision.WAIT, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.router = false;
            return b;
        })));
        assertEquals(StartupDecision.WAIT, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.focused = false;
            return b;
        })));
        assertEquals(StartupDecision.WAIT, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.online = false;
            return b;
        })));
        assertEquals(StartupDecision.WAIT, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.player = StartupPlayer.TRANSITIONING;
            return b;
        })));
    }

    @Test
    public void offlineStartGivesUpQuietlyAtTheDeadline() {
        assertEquals(StartupDecision.CANCEL_TIMEOUT, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.online = false;
            b.now = b.deadline;
            return b;
        })));
    }

    @Test
    public void startupCancelsForWhatWillNotChange() {
        assertEquals(StartupDecision.CANCEL_TASK_GONE, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.gone = true;
            return b;
        })));
        assertEquals(StartupDecision.CANCEL_NOTHING_SAVED, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.snapshot = null;
            return b;
        })));
        assertEquals(StartupDecision.CANCEL_EXPIRED, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.snapshot = snapshot(NOW - 8 * DAY);
            return b;
        })));
        assertEquals(StartupDecision.CANCEL_GHOST, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.ghost = true;
            return b;
        })));
        assertEquals(StartupDecision.CANCEL_NO_MINIPLAYER, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.miniplayer = false;
            return b;
        })));
        assertEquals(StartupDecision.CANCEL_OTHER_ACCOUNT, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.account = "someone else";
            return b;
        })));
        assertEquals(StartupDecision.CANCEL_PLAYER_OPEN, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.player = StartupPlayer.OPEN;
            return b;
        })));
    }

    @Test
    public void ghostAndMissingMiniplayerWinOverWaiting() {
        // A Ghost session never restores, even while the account is still unknown.
        assertEquals(StartupDecision.CANCEL_GHOST, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.ghost = true;
            b.account = null;
            return b;
        })));
        assertEquals(StartupDecision.CANCEL_NO_MINIPLAYER, PlaybackSessionPolicy.startupDecision(with(ready(), b -> {
            b.miniplayer = false;
            b.online = false;
            return b;
        })));
    }

    @Test
    public void nativeResumeGivesWayOnlyToAPendingRestoreOfTheSameAccount() {
        PlaybackSessionSnapshot saved = snapshot(NOW - DAY);

        assertTrue(PlaybackSessionPolicy.suppressNativeResume(true, true, saved, ACCOUNT, true, false, NOW));
        assertFalse(PlaybackSessionPolicy.suppressNativeResume(false, true, saved, ACCOUNT, true, false, NOW));
        assertFalse(PlaybackSessionPolicy.suppressNativeResume(true, false, saved, ACCOUNT, true, false, NOW));
        assertFalse(PlaybackSessionPolicy.suppressNativeResume(true, true, null, ACCOUNT, true, false, NOW));
        assertFalse(PlaybackSessionPolicy.suppressNativeResume(true, true, saved, null, true, false, NOW));
        assertFalse(PlaybackSessionPolicy.suppressNativeResume(true, true, saved, "other", true, false, NOW));
        assertFalse(PlaybackSessionPolicy.suppressNativeResume(true, true, saved, ACCOUNT, false, false, NOW));
        assertFalse(PlaybackSessionPolicy.suppressNativeResume(true, true, saved, ACCOUNT, true, true, NOW));
        assertFalse(PlaybackSessionPolicy.suppressNativeResume(
                true, true, snapshot(NOW - 8 * DAY), ACCOUNT, true, false, NOW));
    }

    // endregion

    // region command

    /** Reads one length delimited field of the message. */
    private static byte[] field(byte[] message, int number) {
        int[] position = {0};
        while (position[0] < message.length) {
            long tag = varint(message, position);
            assertEquals("wire type", 2, tag & 7);
            int length = (int) varint(message, position);
            byte[] value = java.util.Arrays.copyOfRange(message, position[0], position[0] + length);
            position[0] += length;
            if ((tag >>> 3) == number) return value;
        }
        return null;
    }

    private static long varint(byte[] message, int[] position) {
        long result = 0;
        for (int shift = 0; ; shift += 7) {
            int b = message[position[0]++];
            result |= (long) (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return result;
        }
    }

    @Test
    public void watchCommandHasTheVideoAndPlaylistInTheWatchEndpoint() {
        byte[] endpoint = field(PlaybackSessionPolicy.watchCommand("dQw4w9WgXcQ", "PLabc123"), 48_687_757);

        assertArrayEquals("dQw4w9WgXcQ".getBytes(StandardCharsets.UTF_8), field(endpoint, 1));
        assertArrayEquals("PLabc123".getBytes(StandardCharsets.UTF_8), field(endpoint, 2));
    }

    @Test
    public void watchCommandWithoutPlaylistHasNoPlaylistField() {
        byte[] endpoint = field(PlaybackSessionPolicy.watchCommand("dQw4w9WgXcQ", ""), 48_687_757);

        assertArrayEquals("dQw4w9WgXcQ".getBytes(StandardCharsets.UTF_8), field(endpoint, 1));
        assertEquals(null, field(endpoint, 2));
        assertEquals(null, field(PlaybackSessionPolicy.watchCommand("dQw4w9WgXcQ", null), 48_687_757 + 1));
    }

    @Test
    public void watchCommandEncodesTheEndpointFieldNumberAsAVarint() {
        byte[] command = PlaybackSessionPolicy.watchCommand("dQw4w9WgXcQ", "");
        // (48687757 << 3 | 2) is five bytes long.
        ByteArrayOutputStream tag = new ByteArrayOutputStream();
        long value = ((long) 48_687_757 << 3) | 2;
        while ((value & ~0x7FL) != 0) {
            tag.write((int) ((value & 0x7F) | 0x80));
            value >>>= 7;
        }
        tag.write((int) value);

        assertArrayEquals(tag.toByteArray(), java.util.Arrays.copyOf(command, tag.size()));
    }

    // endregion

    // region restored player

    @Test
    public void expandingTheRestoredMiniplayerOpensAShortPlayWindow() {
        RestoredWatch watch = new RestoredWatch("dQw4w9WgXcQ");

        assertEquals(0, watch.onPlayerTypeChanged(PlayerType.WATCH_WHILE_MAXIMIZED, 1_000));
        assertEquals(0, watch.onPlayerTypeChanged(PlayerType.WATCH_WHILE_MINIMIZED, 2_000));
        long deadline = watch.onPlayerTypeChanged(PlayerType.WATCH_WHILE_MAXIMIZED, 3_000);

        assertEquals(3_000 + RestoredWatch.EXPANDED_PLAY_TIMEOUT_MS, deadline);
        assertTrue(watch.canPlayOnExpand(PlayerType.WATCH_WHILE_MAXIMIZED, deadline, 3_001));
        assertFalse(watch.canPlayOnExpand(PlayerType.WATCH_WHILE_MAXIMIZED, deadline, deadline));
        assertFalse(watch.canPlayOnExpand(PlayerType.WATCH_WHILE_MINIMIZED, deadline, 3_001));
        assertFalse(watch.canPlayOnExpand(PlayerType.WATCH_WHILE_MAXIMIZED, deadline + 1, 3_001));

        watch.onPlayRequested();
        assertFalse(watch.canPlayOnExpand(PlayerType.WATCH_WHILE_MAXIMIZED, deadline, 3_002));
    }

    @Test
    public void aRestoredVideoThatPlayedIsNotPlayedAgainOnExpand() {
        RestoredWatch watch = new RestoredWatch("dQw4w9WgXcQ");
        watch.onPlayerTypeChanged(PlayerType.WATCH_WHILE_MINIMIZED, 1_000);
        watch.startedPlaying = true;

        assertEquals(0, watch.onPlayerTypeChanged(PlayerType.WATCH_WHILE_MAXIMIZED, 2_000));
    }

    @Test
    public void restoreLabelShowsOnlyInTheMiniplayerUntilPlayed() {
        RestoredWatch watch = new RestoredWatch("dQw4w9WgXcQ");

        assertTrue(watch.awaitingPlayback(PlayerType.WATCH_WHILE_MINIMIZED));
        assertFalse(watch.awaitingPlayback(PlayerType.WATCH_WHILE_MAXIMIZED));
        watch.startedPlaying = true;
        assertFalse(watch.awaitingPlayback(PlayerType.WATCH_WHILE_MINIMIZED));
    }

    @Test
    public void closingTheMiniplayerInTheForegroundIsADismissal() {
        assertTrue(PlaybackSessionPolicy.isMiniplayerDismissal(
                PlayerType.WATCH_WHILE_MINIMIZED, PlayerType.WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED, true));
        assertTrue(PlaybackSessionPolicy.isMiniplayerDismissal(
                PlayerType.WATCH_WHILE_SLIDING_MINIMIZED_DISMISSED, PlayerType.NONE, true));
        assertTrue(PlaybackSessionPolicy.isMiniplayerDismissal(
                PlayerType.WATCH_WHILE_MINIMIZED, PlayerType.HIDDEN, true));
        // The app being torn down, or the player being expanded, is not.
        assertFalse(PlaybackSessionPolicy.isMiniplayerDismissal(
                PlayerType.WATCH_WHILE_MINIMIZED, PlayerType.NONE, false));
        assertFalse(PlaybackSessionPolicy.isMiniplayerDismissal(
                PlayerType.WATCH_WHILE_MINIMIZED, PlayerType.WATCH_WHILE_MAXIMIZED, true));
        assertFalse(PlaybackSessionPolicy.isMiniplayerDismissal(
                PlayerType.WATCH_WHILE_MAXIMIZED, PlayerType.NONE, true));
    }

    // endregion
}
