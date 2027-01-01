package dev.cliplink.extension.sync;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public final class SyncCoreTest {
    private static final String ME = TestImages.DEVICE_A;
    private static final String PEER = TestImages.DEVICE_B;

    private long now;
    private int idCounter;
    private final List<String> logLines = new ArrayList<>();
    private SyncCore core;

    @Before
    public void setUp() {
        now = 1_000_000L;
        idCounter = 0;
        logLines.clear();
        core = newCore(true);
    }

    private SyncCore newCore(boolean syncImages) {
        return new SyncCore(ME, syncImages,
                new SyncCore.Clock() {
                    @Override
                    public long nowMs() {
                        return now;
                    }
                },
                new SyncCore.IdGenerator() {
                    @Override
                    public String newId() {
                        idCounter++;
                        return "local-" + idCounter;
                    }
                },
                new SyncCore.Log() {
                    @Override
                    public void debug(String line) {
                        logLines.add(line);
                    }
                });
    }

    private static String h(String text) {
        return Hashes.sha256Hex(text);
    }

    private SyncCore.RemoteDecision remote(String id, String hash) {
        return core.onRemoteClip(id, PEER, hash, SyncCore.Kind.TEXT);
    }

    // ---- basic local decisions ----

    @Test
    public void aNewLocalTextIsSent() {
        SyncCore.LocalDecision d = core.onLocalText("hello");
        assertTrue(d.toString(), d.send);
        assertEquals("local-1", d.clipId);
        assertEquals(1_000_000L, d.ts);
        assertEquals(ME, d.origin);
    }

    @Test
    public void emptyAndTooLargeTextIsNotSent() {
        assertFalse(core.onLocalText("").send);
        assertFalse(core.onLocalText(null).send);
        StringBuilder big = new StringBuilder();
        for (int i = 0; i < TextClip.MAX_TEXT_BYTES + 1; i++) {
            big.append('a');
        }
        SyncCore.LocalDecision d = core.onLocalText(big.toString());
        assertFalse(d.send);
        assertEquals("text too large", d.reason);
    }

    @Test
    public void theSameContentTwiceInARowIsSentOnce() {
        assertTrue(core.onLocalText("same").send);
        SyncCore.LocalDecision second = core.onLocalText("same");
        assertFalse(second.send);
        assertEquals("same as last clip", second.reason);
    }

    @Test
    public void badHashesAreRefused() {
        assertFalse(core.onLocalChange(SyncCore.Kind.TEXT, "xyz", null).send);
        assertFalse(core.onLocalChange(SyncCore.Kind.TEXT, null, null).send);
    }

    // ---- rule 4 exception: copy the same text again after another clip ----

    @Test
    public void copyingTheSameTextAgainAfterAnotherLocalClipIsSent() {
        assertTrue(core.onLocalText("A").send);
        assertTrue(core.onLocalText("B").send);
        assertTrue("A again after B", core.onLocalText("A").send);
    }

    @Test
    public void copyingTheSameTextAgainAfterARemoteClipIsSent() {
        assertTrue(core.onLocalText("A").send);
        assertTrue(remote("r1", h("B")).apply);
        core.markApplied(SyncCore.Kind.TEXT, h("B"), null);
        now += 10_000L; // The echo window has ended.
        assertTrue("A again after the remote B", core.onLocalText("A").send);
    }

    // ---- rule 3: no echo loop after a remote write ----

    @Test
    public void theEchoOfARemoteWriteIsNotSentBack() {
        SyncCore.RemoteDecision r = remote("r1", h("from desktop"));
        assertTrue(r.apply);
        core.markApplied(SyncCore.Kind.TEXT, h("from desktop"), null);

        SyncCore.LocalDecision echo = core.onLocalText("from desktop");
        assertFalse(echo.send);
        assertEquals("echo of own write", echo.reason);
        // The system can fire the event more than once.
        assertFalse(core.onLocalText("from desktop").send);
        now += 500L;
        assertFalse(core.onLocalText("from desktop").send);
    }

    @Test
    public void afterTheEchoWindowTheLastClipRuleStillBlocksTheEcho() {
        remote("r1", h("X"));
        core.markApplied(SyncCore.Kind.TEXT, h("X"), null);
        now += SyncCore.ECHO_WINDOW_MS + 1;
        SyncCore.LocalDecision late = core.onLocalText("X");
        assertFalse(late.send);
        assertEquals("same as last clip", late.reason);
    }

    @Test
    public void aDifferentLocalClipEndsTheMemoryOfTheWrite() {
        remote("r1", h("X"));
        core.markApplied(SyncCore.Kind.TEXT, h("X"), null);
        assertTrue("A different clip is sent", core.onLocalText("C").send);
        // The user copies X again by hand. It is a new copy and must be sent.
        assertTrue(core.onLocalText("X").send);
    }

    @Test
    public void aRemoteClipWithTheSameHashAsTheLastClipIsSkipped() {
        assertTrue(core.onLocalText("A").send);
        SyncCore.RemoteDecision r = remote("r1", h("A"));
        assertFalse(r.apply);
        assertEquals("same as last clip", r.reason);
    }

    // ---- images: pixel hash echo ----

    @Test
    public void theEchoOfAnImageIsCaughtByThePixelHash() {
        String sentHash = Hashes.sha256Hex("encoded image bytes".getBytes());
        String pixels = Hashes.sha256Hex("pixels".getBytes());
        assertTrue(core.onRemoteClip("img1", PEER, sentHash, SyncCore.Kind.IMAGE).apply);
        core.markApplied(SyncCore.Kind.IMAGE, sentHash, pixels);

        // The clipboard returns a re-encoded image: another content hash, the same pixels.
        String reEncoded = Hashes.sha256Hex("re-encoded bytes".getBytes());
        SyncCore.LocalDecision echo = core.onLocalChange(SyncCore.Kind.IMAGE, reEncoded, pixels);
        assertFalse(echo.send);
        assertEquals("echo of own write", echo.reason);
    }

    @Test
    public void theEchoOfAnImageIsCaughtByAnAlias() {
        String sentHash = Hashes.sha256Hex("encoded image bytes".getBytes());
        String alias = Hashes.sha256Hex("alias form".getBytes());
        core.onRemoteClip("img1", PEER, sentHash, SyncCore.Kind.IMAGE);
        core.markApplied(SyncCore.Kind.IMAGE, sentHash, null);
        core.addWrittenAlias(alias);
        assertFalse(core.onLocalChange(SyncCore.Kind.IMAGE, alias, null).send);
    }

    @Test
    public void aNewImageAfterAWriteIsSent() {
        String sentHash = Hashes.sha256Hex("encoded image bytes".getBytes());
        String pixels = Hashes.sha256Hex("pixels".getBytes());
        core.markApplied(SyncCore.Kind.IMAGE, sentHash, pixels);
        String other = Hashes.sha256Hex("other image".getBytes());
        String otherPixels = Hashes.sha256Hex("other pixels".getBytes());
        assertTrue(core.onLocalChange(SyncCore.Kind.IMAGE, other, otherPixels).send);
    }

    @Test
    public void theSameLocalImageWithTheSamePixelsIsSentOnce() {
        String a = Hashes.sha256Hex("image v1".getBytes());
        String b = Hashes.sha256Hex("image v2".getBytes());
        String pixels = Hashes.sha256Hex("pixels".getBytes());
        assertTrue(core.onLocalChange(SyncCore.Kind.IMAGE, a, pixels).send);
        assertFalse(core.onLocalChange(SyncCore.Kind.IMAGE, b, pixels).send);
    }

    @Test
    public void imagesAreSkippedWhenImageSyncIsOff() {
        core = newCore(false);
        String hash = Hashes.sha256Hex("img".getBytes());
        SyncCore.LocalDecision d = core.onLocalChange(SyncCore.Kind.IMAGE, hash, null);
        assertFalse(d.send);
        assertEquals("image sync disabled", d.reason);
        assertFalse(core.onRemoteClip("i1", PEER, hash, SyncCore.Kind.IMAGE).apply);
        assertTrue(core.onRemoteClip("t1", PEER, h("text"), SyncCore.Kind.TEXT).apply);
    }

    // ---- rule 1 and rule 2 ----

    @Test
    public void aClipWithOurOwnOriginIsSkipped() {
        SyncCore.RemoteDecision r = core.onRemoteClip("r1", ME, h("x"), SyncCore.Kind.TEXT);
        assertFalse(r.apply);
        assertEquals("own origin", r.reason);
    }

    @Test
    public void aClipMustNotGoBackToItsOrigin() {
        assertFalse(SyncCore.mayForwardTo(PEER, PEER));
        assertTrue(SyncCore.mayForwardTo(ME, PEER));
        assertFalse(SyncCore.mayForwardTo(null, PEER));
    }

    @Test
    public void aRepeatedIdIsIgnored() {
        assertTrue(remote("r1", h("one")).apply);
        SyncCore.RemoteDecision again = remote("r1", h("two"));
        assertFalse(again.apply);
        assertEquals("duplicate id", again.reason);
    }

    @Test
    public void theRingRemembersTheLast64Ids() {
        for (int i = 0; i < 64; i++) {
            assertTrue("id " + i, remote("id-" + i, h("text " + i)).apply);
        }
        // All 64 are still in the ring.
        assertEquals("duplicate id", remote("id-0", h("other 0")).reason);
        assertEquals("duplicate id", remote("id-63", h("other 63")).reason);
        // A 65th id pushes out the oldest one.
        assertTrue(remote("id-64", h("text 64")).apply);
        SyncCore.RemoteDecision old = remote("id-0", h("fresh content"));
        assertTrue("id-0 left the ring: " + old, old.apply);
        // id-1 was pushed out when id-0 came back. id-2 is still inside.
        assertEquals("duplicate id", remote("id-2", h("other 2")).reason);
    }

    @Test
    public void ourOwnSentIdsAreRememberedToo() {
        SyncCore.LocalDecision sent = core.onLocalText("mine");
        assertTrue(sent.send);
        SyncCore.RemoteDecision r = core.onRemoteClip(sent.clipId, PEER, h("other"), SyncCore.Kind.TEXT);
        assertFalse(r.apply);
        assertEquals("duplicate id", r.reason);
    }

    @Test
    public void badRemoteFieldsAreSkipped() {
        assertEquals("bad id", core.onRemoteClip("", PEER, h("x"), SyncCore.Kind.TEXT).reason);
        assertEquals("bad origin", core.onRemoteClip("i", "short", h("x"), SyncCore.Kind.TEXT).reason);
        assertEquals("bad hash", core.onRemoteClip("i", PEER, "zz", SyncCore.Kind.TEXT).reason);
        assertEquals("bad hash", core.onRemoteClip("i", PEER, h("x").toUpperCase(), SyncCore.Kind.TEXT).reason);
    }

    // ---- order and offline ----

    @Test
    public void twoRapidClipsAreSentInOrderWithRisingTimestamps() {
        SyncCore.LocalDecision first = core.onLocalText("first");
        SyncCore.LocalDecision second = core.onLocalText("second"); // the same millisecond
        assertTrue(first.send);
        assertTrue(second.send);
        assertNotEquals(first.clipId, second.clipId);
        assertTrue(second.ts > first.ts);
        now += 5;
        SyncCore.LocalDecision third = core.onLocalText("third");
        assertTrue(third.ts > second.ts);
    }

    @Test
    public void aClockThatGoesBackNeverGivesADecreasingTimestamp() {
        SyncCore.LocalDecision first = core.onLocalText("first");
        now -= 50_000L;
        SyncCore.LocalDecision second = core.onLocalText("second");
        assertTrue(second.ts > first.ts);
    }

    @Test
    public void aClipCopiedOfflineIsNotSentLater() {
        core.setOnline(false);
        SyncCore.LocalDecision offline = core.onLocalText("while offline");
        assertFalse(offline.send);
        assertEquals("offline", offline.reason);
        core.setOnline(true);
        // The same content again is the last clip, so it is not replayed.
        assertFalse(core.onLocalText("while offline").send);
        assertTrue(core.onLocalText("new copy").send);
    }

    @Test
    public void seedingTheClipboardStopsTheFirstSend() {
        core.seedLocal(h("already there"), null);
        assertFalse(core.onLocalText("already there").send);
        assertTrue(core.onLocalText("something else").send);
    }

    // ---- logs ----

    @Test
    public void logsHoldNoClipboardContent() {
        String secret = "my secret text 12345";
        core.onLocalText(secret);
        core.onRemoteClip("r1", PEER, h(secret + "2"), SyncCore.Kind.TEXT);
        core.markApplied(SyncCore.Kind.TEXT, h(secret + "2"), null);
        core.onLocalText(secret + "2");
        assertFalse(logLines.isEmpty());
        for (String line : logLines) {
            assertFalse(line, line.contains("secret"));
            assertFalse(line, line.contains("12345"));
            assertFalse("A log line must not hold a full hash: " + line, line.contains(h(secret)));
        }
    }

    @Test
    public void constructorChecksTheDeviceId() {
        try {
            new SyncCore("bad", true);
            org.junit.Assert.fail("bad device id");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
        new SyncCore(ME, true); // The default clock, id generator and log work.
    }
}
