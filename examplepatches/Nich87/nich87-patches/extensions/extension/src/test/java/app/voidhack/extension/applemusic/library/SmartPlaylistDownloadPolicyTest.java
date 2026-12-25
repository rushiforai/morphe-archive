package app.voidhack.extension.applemusic.library;

import org.junit.Test;

import java.util.List;

import static app.voidhack.extension.applemusic.library.SmartPlaylistDownloadPolicy.State.*;
import static org.junit.Assert.*;

public class SmartPlaylistDownloadPolicyTest {
    private final SmartPlaylistDownloadPolicy policy = new SmartPlaylistDownloadPolicy();

    @Test public void emptyOrUnavailableIsHidden() {
        assertEquals(HIDDEN, policy.state(false));
        policy.add(1, "unavailable", false, true, false, false);
        assertEquals(HIDDEN, policy.state(true));
        assertTrue(policy.pending().isEmpty());
    }

    @Test public void explicitRestrictionsDoNotHideCompletedState() {
        policy.add(1, "blocked", true, false, false, false);
        assertEquals(HIDDEN, policy.state(false));
        policy.add(2, "done", true, true, true, false);
        assertEquals(DOWNLOADED, policy.state(false));
        assertTrue(policy.pending().isEmpty());
    }

    @Test public void partialDownloadsKeepOrderAndIgnoreDuplicatePids() {
        policy.add(1, "done", true, true, true, false);
        policy.add(3, "first", true, true, false, false);
        policy.add(2, "second", true, true, false, false);
        policy.add(3, "duplicate", true, true, false, false);
        assertEquals(DOWNLOAD, policy.state(false));
        assertEquals(List.of("first", "second"), policy.pending());
    }

    @Test public void cancellationFallsBackToNativeState() {
        policy.add(1, "pending", true, true, false, false);
        assertEquals(DOWNLOADING, policy.state(true));
        assertEquals(DOWNLOAD, policy.state(false));
        policy.update(1, false, true);
        assertEquals(DOWNLOADING, policy.state(false));
        policy.update(1, false, false);
        assertEquals(DOWNLOAD, policy.state(false));
        assertEquals(List.of("pending"), policy.pending());
    }

    @Test public void nativeEventsTrackOnlyIncludedSongsAndCompleteOnce() {
        policy.add(1, "active", true, true, false, true);
        policy.add(2, "waiting", true, true, false, false);
        assertEquals(DOWNLOADING, policy.state(false));
        assertEquals(List.of("waiting"), policy.pending());
        policy.update(1, true, false);
        policy.update(1, true, false);
        policy.update(3, false, true);
        assertEquals(DOWNLOAD, policy.state(false));
        policy.update(2, true, true);
        assertEquals(DOWNLOADED, policy.state(true));
        assertTrue(policy.pending().isEmpty());
    }
}
