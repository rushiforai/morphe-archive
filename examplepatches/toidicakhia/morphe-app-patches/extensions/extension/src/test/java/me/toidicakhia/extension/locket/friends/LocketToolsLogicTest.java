/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Unit tests for Friend info lookup formatting, Celeb finder logic, and tools dialog contracts.

package me.toidicakhia.extension.locket.friends;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicReference;

class LocketToolsLogicTest {

    @Test
    void unescapeHtmlEntitiesHandlesNamedDecimalAndHexEntities() {
        assertEquals(
                "O'Brien & Co <\"Star\">",
                LocketUsernameLookup.unescapeHtmlEntities(
                        "O&#39;Brien &amp; Co &lt;&quot;Star&quot;&gt;")
        );
        assertEquals(
                "A & B's — test",
                LocketCelebFinder.unescapeHtmlEntities(
                        "A &amp; B&#x27;s &#8212; test")
        );
        assertEquals("plain", LocketUsernameLookup.unescapeHtmlEntities("plain"));
        assertEquals("", LocketUsernameLookup.unescapeHtmlEntities(null));
    }

    @Test
    void friendProfileFormatsCleanFieldsWithoutRawApiJargon() throws Exception {
        JSONObject user = new JSONObject();
        user.put("first_name", "Ren&#233;e");
        user.put("last_name", "O&#39;Connor &amp; Co");
        user.put("username", "renee_o");
        user.put("badge", "locket_gold");
        user.put("temp", false);
        user.put("friendship_status", "PENDING_OUTGOING");
        user.put("profile_picture_url",
                "https://firebasestorage.googleapis.com/v0/b/locket/o/u1.jpg?alt=media&amp;token=abc");

        LocketUsernameLookup.FriendProfile profile =
                LocketUsernameLookup.FriendProfile.fromUserJson("uid_12345678901234567890", user);

        assertTrue(profile.ok);
        assertEquals("Renée O'Connor & Co", profile.displayName);
        assertEquals("renee_o", profile.username);
        assertEquals("Yes", profile.goldStatus);
        assertEquals("Request sent", profile.friendshipStatus);
        assertEquals(
                "https://firebasestorage.googleapis.com/v0/b/locket/o/u1.jpg?alt=media&token=abc",
                profile.profilePictureUrl
        );

        String summary = profile.formatSummary();
        assertFalse(summary.contains("badge: locket_gold"), "Raw badge token should not leak");
        assertFalse(summary.contains("PENDING_OUTGOING"), "Raw enum token should not leak");
        assertTrue(summary.contains("Locket Gold: Yes"));
        assertTrue(summary.contains("Friendship: Request sent"));
        assertTrue(summary.contains("Temporary account: No"));
    }

    @Test
    void lookupHelpersFormatErrorsAndStatusCleanly() {
        assertEquals(20_000L, LocketUsernameLookup.FRIEND_INFO_DEADLINE_MS);
        assertEquals("Yes", LocketUsernameLookup.formatGoldStatus("locket_gold"));
        assertEquals("No", LocketUsernameLookup.formatGoldStatus(""));
        assertEquals("No", LocketUsernameLookup.formatGoldStatus(null));
        assertEquals("Founder", LocketUsernameLookup.formatGoldStatus("founder"));

        assertEquals("Friends", LocketUsernameLookup.formatFriendshipStatus("FRIENDS"));
        assertEquals("Not friends", LocketUsernameLookup.formatFriendshipStatus("NONE"));
        assertEquals("Incoming request",
                LocketUsernameLookup.formatFriendshipStatus("PENDING_INCOMING"));
        assertEquals("Blocked", LocketUsernameLookup.formatFriendshipStatus("BLOCKED"));

        String timeoutMsg = LocketUsernameLookup.formatLookupError(
                new SocketTimeoutException("connect timed out /10.0.0.1:443"));
        assertTrue(timeoutMsg.contains("timed out"));
        assertFalse(timeoutMsg.contains("10.0.0.1"));

        String ioMsg = LocketUsernameLookup.formatLookupError(
                new IOException("SSLHandshakeException: raw stack detail"));
        assertFalse(ioMsg.contains("SSLHandshakeException"));
        assertTrue(ioMsg.contains("connection"));
    }

    @Test
    void lookupUserBlockingValidatesEmptyAndMalformedInputsImmediately() {
        LocketUsernameLookup.FriendProfile empty = LocketUsernameLookup.lookupUserBlocking("   ");
        assertFalse(empty.ok);
        assertEquals("Enter a username or user ID first.", empty.error);

        LocketUsernameLookup.FriendProfile invalid =
                LocketUsernameLookup.lookupUserBlocking("bad handle!!!");
        assertFalse(invalid.ok);
        assertEquals("Enter a valid @username or user ID.", invalid.error);
    }

    @Test
    void celebFinderFormatsHttpErrorsAndRejectsInvalidHandles() {
        assertEquals("No public page for @taylor.",
                LocketCelebFinder.formatHttpError("taylor", 404));
        assertTrue(LocketCelebFinder.formatHttpError("taylor", 429).contains("Too many requests"));
        assertFalse(LocketCelebFinder.formatHttpError("taylor", 502).contains("HTTP 502"));

        AtomicReference<LocketCelebFinder.Result> captured = new AtomicReference<>();
        LocketCelebFinder.search("invalid handle!", captured::set);
        assertNotNull(captured.get());
        assertEquals("Enter a valid Locket username.", captured.get().error);
    }

    @Test
    void toolsDialogsAndSnapTileMeetContractAndAccessibilityRequirements() throws Exception {
        Path toolsPath = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/extra/LocketToolsDialogs.java");
        String toolsSrc = new String(Files.readAllBytes(toolsPath), StandardCharsets.UTF_8)
                .replace("\r\n", "\n");

        assertFalse(
                toolsSrc.contains("logText.setContentDescription("),
                "P0-5: logText must not override contentDescription so TalkBack can read log lines");
        assertTrue(
                toolsSrc.contains("logText.getText()"),
                "P0-4: Copy logs must copy displayed logText including native logcat");
        assertTrue(
                toolsSrc.contains("LocketUiKit.showConfirmDialog("),
                "P1-T6: Clear logs must require destructive confirmation");
        assertTrue(
                toolsSrc.contains("logcatThread.setDaemon(true)"),
                "LocketLogcat thread must be a daemon thread");
        assertTrue(
                toolsSrc.contains("new AtomicInteger(0)"),
                "P1-T2: Async tools dialogs must guard stale results with monotonic request sequence");
        assertTrue(
                toolsSrc.contains("LocketAvatarDialog.showForUrl("),
                "P1-T1/P1-T4: Friend info must wire View avatar CTA to LocketAvatarDialog");
        assertTrue(
                toolsSrc.contains("LocketUiKit.shouldShowClipboardToast()"),
                "P3: Clipboard confirmation toasts must be gated for Android 13+");
        assertFalse(
                toolsSrc.contains("new AlertDialog.Builder("),
                "Tools dialogs must use LocketUiKit dark chrome, not unthemed AlertDialog");

        Path tilePath = Paths.get(
                "src/main/java/me/toidicakhia/extension/locket/tile/LocketSnapTile.java");
        String tileSrc = new String(Files.readAllBytes(tilePath), StandardCharsets.UTF_8);
        assertTrue(
                tileSrc.contains("Tile.STATE_INACTIVE"),
                "LocketSnapTile should use Tile.STATE_INACTIVE for instant-launch action");
        assertFalse(
                tileSrc.contains("Tile.STATE_ACTIVE"),
                "LocketSnapTile should not remain permanently toggled STATE_ACTIVE");
    }
}
