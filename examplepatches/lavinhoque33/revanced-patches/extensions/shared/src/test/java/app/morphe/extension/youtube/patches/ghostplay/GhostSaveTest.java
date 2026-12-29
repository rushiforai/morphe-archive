/*
 * Copyright (C) 2026 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-04.
 * Wire layouts from MorpheApp/morphe-patches #6270 and #6763, Copyright 2026 Morphe.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.extension.youtube.patches.ghostplay;

import static app.morphe.extension.youtube.patches.utils.ProtoNode.concat;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeMessage;
import static app.morphe.extension.youtube.patches.utils.ProtoNode.encodeString;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.util.Arrays;

import app.morphe.extension.shared.innertube.utils.AuthUtils.AccountSnapshot;

public class GhostSaveTest {
    private static final String VIDEO = "cEPM0VKuppU";
    private static final String OTHER = "YE7VzlLtp-4";
    private static final int SIGN_IN = 49706687;
    private static final int WATCH = 48687757;
    private static final int SAVE = 484598023;
    private static final int TOGGLE = 479644279;
    private final GhostSave state = new GhostSave(new Object());

    private static byte[] wrap(byte[] payload, int... path) throws IOException {
        for (int i = path.length - 1; i >= 0; i--) payload = encodeMessage(path[i], payload);
        return payload;
    }

    private static byte[] sheet(String panel) throws IOException {
        byte[] template = concat(encodeString(2, panel), encodeString(3, "opaque-picker-params"));
        return concat(encodeString(2, "tracking"), wrap(template, 443434441, 1, 2));
    }

    @Test
    public void menuKeepsExactNativeSheetButNeverRunsAnAccountOrWatchAction() throws Exception {
        byte[] picker = sheet("PAadd_to_playlist");
        byte[] command = wrap(picker, SIGN_IN, 2);
        assertArrayEquals(picker, GhostSave.unwrap(command));
        assertNull(GhostSave.unwrap(picker));
        assertNull(GhostSave.unwrap(encodeMessage(SIGN_IN, new byte[0])));
        assertNull(GhostSave.unwrap(wrap(sheet("PAother"), SIGN_IN, 2)));
        assertNull(GhostSave.unwrap(wrap(encodeString(1, "PAadd_to_playlist"), SIGN_IN, 2, WATCH)));
        assertNull(GhostSave.unwrap(concat(command, command)));
        assertNull(GhostSave.unwrap(wrap(concat(picker, encodeMessage(WATCH, encodeString(1, VIDEO))), SIGN_IN, 2)));
        assertNull(GhostSave.unwrap(Arrays.copyOf(command, command.length - 1)));
    }

    @Test
    public void switcherPreferenceIsMetadataOnlyWhenThereIsOneExactPickerTarget() throws Exception {
        byte[] picker = sheet("PAadd_to_playlist");
        byte[] next = encodeMessage(2, picker);
        byte[] switcher = {120, 1}; // useAccountSwitcher = true, field 15 on YouTube 21.35+.
        assertArrayEquals(picker, GhostSave.unwrap(encodeMessage(SIGN_IN, concat(next, switcher))));
        assertArrayEquals(picker, GhostSave.unwrap(encodeMessage(SIGN_IN, concat(new byte[] {120, 0}, next))));
        assertNull(GhostSave.unwrap(encodeMessage(SIGN_IN, switcher)));
        assertNull(GhostSave.unwrap(encodeMessage(SIGN_IN, concat(next, switcher, next))));
        assertNull(GhostSave.unwrap(encodeMessage(SIGN_IN, concat(next, switcher, switcher))));
        assertNull(GhostSave.unwrap(encodeMessage(SIGN_IN, concat(next, new byte[] {120, 2}))));
        assertNull(GhostSave.unwrap(encodeMessage(SIGN_IN, concat(next, encodeMessage(15, picker)))));
        assertNull(GhostSave.unwrap(encodeMessage(SIGN_IN, concat(next, encodeMessage(WATCH, picker)))));
    }

    private static byte[] serialOverflow(byte[]... commands) throws IOException {
        byte[] holder = encodeMessage(170382688, concat(commands));
        byte[] toggle = wrap(holder, TOGGLE, 1, 461054335, 4);
        byte[] item = wrap(toggle, 37098, 2, SAVE, 1);
        return element("video_action_bar.eml", wrap(item, 389155117, 18, 37057, 1, 10));
    }

    // Observed on 21.49.128: outer=2,4,49706687,94476261,144224893 signIn=2 next=2,48687757.
    private static byte[] withCommandMetadata(byte[] endpoint) throws IOException {
        byte[] metadata = encodeString(1, "opaque");
        return concat(encodeString(2, "tracking"), encodeMessage(4, metadata), endpoint,
                encodeMessage(94476261, metadata), encodeMessage(144224893, metadata));
    }

    @Test
    public void metadataBearingWatchIsOnlyRestoredInTheAnonymousSaveSlot() throws Exception {
        byte[] next = concat(encodeString(2, "tracking"), wrap(encodeString(1, VIDEO), WATCH));
        byte[] command = withCommandMetadata(wrap(next, SIGN_IN, 2));
        assertNull(GhostSave.unwrap(command));
        byte[] action = wrap(command, 1, 169495254);
        byte[] sibling = wrap(encodeString(1, "opaque"), 1, 123456789);
        byte[] overflow = serialOverflow(sibling, action);
        assertSame(overflow, state.restore(overflow));
        state.remember(VIDEO, false);
        byte[] picker = wrap(encodeString(1, VIDEO), 1, 169495254, 69487224);
        assertArrayEquals(serialOverflow(sibling, picker), state.restore(overflow));
        byte[] other = element("video_action_bar.e", wrap(toggle(command), 389155117, 17, 1, 10, 484585818, 1));
        assertSame(other, state.restore(other));
        byte[] nested = serialOverflow(wrap(action, 1, 170382688), action);
        assertSame(nested, state.restore(nested));
    }

    @Test
    public void sheetAcceptsObservedMetadataOnlyAtCommandLevelWithoutDroppingParams() throws Exception {
        byte[] picker = withCommandMetadata(wrap(encodeString(2, "PAadd_to_playlist"), 443434441, 1, 2));
        byte[] wrapped = withCommandMetadata(wrap(picker, SIGN_IN, 2));
        assertArrayEquals(picker, GhostSave.unwrap(wrapped));
        assertNull(GhostSave.unwrap(concat(wrapped, encodeMessage(94476261, new byte[0]))));
        assertNull(GhostSave.unwrap(concat(wrapped, encodeMessage(94476262, new byte[0]))));
        assertNull(GhostSave.unwrap(concat(wrapped, encodeMessage(WATCH, encodeString(1, VIDEO)))));
        assertNull(GhostSave.unwrap(wrap(withCommandMetadata(encodeMessage(2, picker)), SIGN_IN)));
        assertNull(GhostSave.unwrap(concat(wrap(picker, SIGN_IN, 2), new byte[] {32, 1})));
    }

    @Test
    public void overflowChangesOnlyTheSerialSaveStepAndPreservesItsPrecedingCommand() throws Exception {
        byte[] first = wrap(encodeString(2, "opaque"), 1, 169495254, 123456789);
        byte[] watch = wrap(encodeString(1, VIDEO), 2, WATCH);
        byte[] signIn = wrap(concat(watch, new byte[] {120, 1}), 1, 169495254, SIGN_IN);
        byte[] picker = wrap(encodeString(1, VIDEO), 1, 169495254, 69487224);
        byte[] original = serialOverflow(first, signIn);
        assertSame(original, state.restore(original));
        state.remember(VIDEO, false);
        assertArrayEquals(serialOverflow(first, picker), state.restore(original));
        byte[] ambiguous = serialOverflow(signIn, signIn);
        assertSame(ambiguous, state.restore(ambiguous));
        byte[] account = serialOverflow(first, wrap(new byte[] {120, 1}, 1, 169495254, SIGN_IN));
        assertSame(account, state.restore(account));
    }

    @Test
    public void unrelatedTemplatesAndBareWatchPageTogglesKeepTheirCommands() throws Exception {
        state.remember(VIDEO, false);
        byte[] unrelated = element("unrelated.e", wrap(save(VIDEO, false), 386137609, 10, 15));
        assertSame(unrelated, state.restore(unrelated));
        byte[] generic = toggle(wrap(encodeString(1, VIDEO), SIGN_IN, 2, WATCH));
        byte[] quick = element("quick_actions.e", wrap(generic, 386137609, 10, 15));
        assertSame(quick, state.restore(quick));
    }

    @Test
    public void credentialsMustBelongToTheSameSelectedNonIncognitoAccount() {
        var account = new AccountSnapshot("credential", "visitor", "", false);
        var original = new GhostSave(account.getEpoch());
        assertTrue(original.signedIn(account));
        assertFalse(original.signedIn(new AccountSnapshot("credential", "visitor", "", false)));
        var signedOut = new AccountSnapshot("", "visitor", "", false);
        assertFalse(new GhostSave(signedOut.getEpoch()).signedIn(signedOut));
        var privateAccount = new AccountSnapshot("credential", "visitor", "", true);
        assertFalse(new GhostSave(privateAccount.getEpoch()).signedIn(privateAccount));
    }

    private static byte[] element(String template, byte[] model) throws IOException {
        return wrap(concat(wrap(encodeString(1, template), 3, 172035250), encodeMessage(5, model)), 1, 168777401);
    }

    private static byte[] save(String id, boolean restored) throws IOException {
        byte[] command = restored ? wrap(encodeString(1, id), 69487224) : wrap(encodeString(1, id), SIGN_IN, 2, WATCH);
        return wrap(toggle(command), SAVE, 1);
    }

    private static byte[] toggle(byte[] command) throws IOException {
        byte[] button = wrap(command, 461054335, 4, 169495254);
        return wrap(concat(encodeMessage(1, button), encodeMessage(2, button)), TOGGLE);
    }

    private static byte[] bar(String id, boolean restored, int... path) throws IOException {
        byte[] button = save(id, restored);
        byte[] otherAction = wrap(toggle(wrap(encodeString(1, id), SIGN_IN, 2, WATCH)), 484585818, 1);
        byte[] overflow = wrap(concat(encodeMessage(2, button), encodeMessage(3, button),
                encodeMessage(2, otherAction)), 37098);
        byte[] actions = concat(wrap(button, 1, 10), wrap(overflow, 1, 10));
        return element("compactify_video_action_bar.eml", wrap(actions, path));
    }

    @Test
    public void restoresBothToggleStatesAndOverflowCopiesButNotLikeOrAnotherVideo() throws Exception {
        state.remember(VIDEO, false);
        for (int[] path : new int[][] {{389155117, 17}, {389155117, 18, 37057}, {413471385, 1, 2185}}) {
            byte[] restored = state.restore(bar(VIDEO, false, path));
            assertArrayEquals(bar(VIDEO, true, path), restored);
            assertSame(restored, state.restore(restored));
            byte[] other = bar(OTHER, false, path);
            assertSame(other, state.restore(other));
        }
    }

    @Test
    public void playlistStartClaimsOneValidWatchPageNotAContinuationOrReel() throws Exception {
        byte[] playlist = encodeString(4, "PL123");
        assertTrue(GhostRequestBody.parse(playlist).isPlaylistStart(false));
        assertTrue(GhostRequestBody.parse(encodeMessage(3, playlist)).isPlaylistStart(true));
        assertFalse(GhostRequestBody.parse(concat(playlist, encodeString(8, "page"))).isPlaylistStart(false));
        byte[] quick = element("quick_actions.e", wrap(save(VIDEO, false), 386137609, 10, 15));
        assertSame(quick, state.restore(quick));
        state.remember(null, false);
        byte[] invalid = bar("bad", false, 389155117, 17);
        assertSame(invalid, state.restore(invalid));
        byte[] reel = reel(false, false);
        assertSame(reel, state.restore(reel));
        assertArrayEquals(element("quick_actions.e", wrap(save(VIDEO, true), 386137609, 10, 15)), state.restore(quick));
        byte[] other = bar(OTHER, false, 389155117, 17);
        assertSame(other, state.restore(other));
    }

    private static byte[] reel(boolean standalone, boolean restored) throws IOException {
        byte[] command = restored ? wrap(encodeString(1, VIDEO), 69487224) : encodeMessage(SIGN_IN, new byte[0]);
        byte[] button = toggle(command);
        if (standalone) {
            byte[] like = wrap(encodeString(3, "EgtjRVBNMFZLdXBwVSA-KAE%3D"), 1, 484585818);
            return element("reel_action_bar.e", wrap(concat(like, wrap(button, 1, 1987, 1)), 413471385, 1, 1092));
        }
        byte[] key = encodeString(5, "reel_content_visibility_trigger_condition:" + VIDEO);
        return element("reel_player_overlay.e", wrap(concat(key, wrap(button, 3, 1092, 1)), 413471385, 1, 2041));
    }

    @Test
    public void anonymousShortUsesOverlayOrOlderLikeKeyNotTheCurrentPlayer() throws Exception {
        state.remember(null, true);
        assertArrayEquals(reel(true, true), state.restore(reel(true, false)));
        assertArrayEquals(reel(false, true), state.restore(reel(false, false)));
    }
}
