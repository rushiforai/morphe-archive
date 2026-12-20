package dev.jason.gboardpatches.extension.webclipboard;
import org.junit.*;
import java.util.List;
import static org.junit.Assert.*;
public final class WebClipboardPairingBlockHistoryTest {
    private static final long NOW_MS = 1_700_000_000_000L;
    private static final long HOUR_MS = 60L * 60L * 1_000L;
    @Test public void recordsANewSourceWithOneBlock() {
        String serialized = WebClipboardPairingBlockHistory.recordBlock("", "192.168.1.20", NOW_MS);
        List<WebClipboardPairingBlockHistory.Entry> entries = WebClipboardPairingBlockHistory.parse(serialized, NOW_MS); assertEquals(1, entries.size());
        assertEquals("192.168.1.20", entries.get(0).source); assertEquals(1, entries.get(0).blockCount);
        assertEquals(NOW_MS, entries.get(0).firstBlockedAtMs); assertEquals(NOW_MS, entries.get(0).lastBlockedAtMs);
    }
    @Test public void repeatedBlocksOfOneSourceAreCountedOnOneEntry() {
        String serialized = WebClipboardPairingBlockHistory.recordBlock(null, "10.0.0.7", NOW_MS);
        serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0.0.7", NOW_MS + 120_000L);
        serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0.0.7", NOW_MS + 240_000L);
        List<WebClipboardPairingBlockHistory.Entry> entries = WebClipboardPairingBlockHistory.parse(serialized, NOW_MS + 240_000L);
        assertEquals(1, entries.size()); assertEquals(3, entries.get(0).blockCount); assertEquals(NOW_MS, entries.get(0).firstBlockedAtMs);
        assertEquals(NOW_MS + 240_000L, entries.get(0).lastBlockedAtMs);
    }
    @Test public void entriesAreListedMostRecentFirst() {
        String serialized = WebClipboardPairingBlockHistory.recordBlock("", "10.0.0.1", NOW_MS);
        serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "2001:db8:1:2::/64", NOW_MS + 2_000L);
        serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0.0.3", NOW_MS + 1_000L);
        List<WebClipboardPairingBlockHistory.Entry> entries = WebClipboardPairingBlockHistory.parse(serialized, NOW_MS + 2_000L);
        assertEquals("2001:db8:1:2::/64", entries.get(0).source); assertEquals("10.0.0.3", entries.get(1).source);
        assertEquals("10.0.0.1", entries.get(2).source);
    }
    @Test public void entriesAreKeptForLessThanTwentyFourHours() {
        String serialized = WebClipboardPairingBlockHistory.recordBlock("", "10.0.0.1", NOW_MS);
        assertEquals(1, WebClipboardPairingBlockHistory.parse(serialized, NOW_MS + 24L * HOUR_MS - 1L).size());
        assertTrue(WebClipboardPairingBlockHistory.parse(serialized, NOW_MS + 24L * HOUR_MS).isEmpty());
    }
    @Test public void recordingABlockDropsExpiredEntries() {
        String serialized = WebClipboardPairingBlockHistory.recordBlock("", "10.0.0.1", NOW_MS);
        serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0.0.2", NOW_MS + 25L * HOUR_MS);
        assertFalse(serialized.contains("10.0.0.1")); assertTrue(serialized.contains("10.0.0.2"));
    }
    @Test public void anExpiredSourceStartsAgainFromOneBlock() {
        String serialized = WebClipboardPairingBlockHistory.recordBlock("", "10.0.0.1", NOW_MS);
        serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0.0.1", NOW_MS + 25L * HOUR_MS);
        List<WebClipboardPairingBlockHistory.Entry> entries = WebClipboardPairingBlockHistory.parse(serialized, NOW_MS + 25L * HOUR_MS);
        assertEquals(1, entries.size()); assertEquals(1, entries.get(0).blockCount); assertEquals(NOW_MS + 25L * HOUR_MS, entries.get(0).firstBlockedAtMs);
    }
    @Test public void entriesDatedInTheFutureAreDropped() {
        String serialized = WebClipboardPairingBlockHistory.recordBlock("", "10.0.0.1", NOW_MS + 2L * HOUR_MS);
        assertTrue(WebClipboardPairingBlockHistory.parse(serialized, NOW_MS).isEmpty());
    }
    @Test public void recordIsCappedAndKeepsTheMostRecentSources() {
        String serialized = ""; int total = WebClipboardPairingBlockHistory.MAX_ENTRIES + 10;
        for (int index = 0; index < total; index++) {
            serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0." + (index / 256) + "." + (index % 256), NOW_MS + index);
        }
        List<WebClipboardPairingBlockHistory.Entry> entries = WebClipboardPairingBlockHistory.parse(serialized, NOW_MS + total);
        assertEquals(WebClipboardPairingBlockHistory.MAX_ENTRIES, entries.size()); assertEquals("10.0.0." + (total - 1), entries.get(0).source);
        assertFalse(serialized.contains("10.0.0.0\t"));
    }
    @Test public void malformedLinesAreIgnored() {
        String good = "10.0.0.1\t2\t" + (NOW_MS - 1_000L) + "\t" + NOW_MS;
        String serialized = String.join("\n", "", "garbage", "10.0.0.2\t1\t" + NOW_MS, "10.0.0.3\tx\t" + NOW_MS + "\t" + NOW_MS, "10.0.0.4\t0\t" + NOW_MS + "\t" + NOW_MS, "10.0.0.5\t-3\t" + NOW_MS + "\t" + NOW_MS, "10.0.0.6\t1\t" + NOW_MS + "\t" + (NOW_MS - 5L), "10.0.0.7\t1\t0\t" + NOW_MS, "10.0.0.8\t1\t" + NOW_MS + "\t" + NOW_MS + "\textra", "<script>\t1\t" + NOW_MS + "\t" + NOW_MS, "a".repeat(65) + "\t1\t" + NOW_MS + "\t" + NOW_MS, "10.0.0.9\t99999999999\t" + NOW_MS + "\t" + NOW_MS, good);
        List<WebClipboardPairingBlockHistory.Entry> entries = WebClipboardPairingBlockHistory.parse(serialized, NOW_MS); assertEquals(1, entries.size());
        assertEquals("10.0.0.1", entries.get(0).source); assertEquals(2, entries.get(0).blockCount);
    }
    @Test public void duplicateSourceLinesKeepOnlyTheFirst() {
        String serialized = "10.0.0.1\t2\t" + NOW_MS + "\t" + NOW_MS + "\n10.0.0.1\t9\t" + NOW_MS + "\t" + NOW_MS;
        List<WebClipboardPairingBlockHistory.Entry> entries = WebClipboardPairingBlockHistory.parse(serialized, NOW_MS); assertEquals(1, entries.size());
        assertEquals(2, entries.get(0).blockCount);
    }
    @Test public void oversizedOrMissingRecordParsesAsEmpty() {
        assertTrue(WebClipboardPairingBlockHistory.parse(null, NOW_MS).isEmpty()); assertTrue(WebClipboardPairingBlockHistory.parse("", NOW_MS).isEmpty());
        assertTrue(WebClipboardPairingBlockHistory.parse("x".repeat(1_000_000), NOW_MS).isEmpty());
    }
    @Test public void unusableSourceOrTimeIsNotRecorded() {
        String existing = WebClipboardPairingBlockHistory.recordBlock("", "10.0.0.1", NOW_MS);
        assertEquals(existing, WebClipboardPairingBlockHistory.recordBlock(existing, null, NOW_MS));
        assertEquals(existing, WebClipboardPairingBlockHistory.recordBlock(existing, "", NOW_MS));
        assertEquals(existing, WebClipboardPairingBlockHistory.recordBlock(existing, "bad\tsource", NOW_MS));
        assertEquals(existing, WebClipboardPairingBlockHistory.recordBlock(existing, "bad\nsource", NOW_MS));
        assertEquals("", WebClipboardPairingBlockHistory.recordBlock("", "10.0.0.1", 0L));
    }
    @Test public void blockWithoutAUsableTimeLeavesTheRecordUntouched() {
        String existing = WebClipboardPairingBlockHistory.recordBlock("", "10.0.0.1", NOW_MS);
        // Without a time there is nothing to judge the kept entries against.
        assertEquals(existing, WebClipboardPairingBlockHistory.recordBlock(existing, "10.0.0.2", 0L));
        assertEquals(existing, WebClipboardPairingBlockHistory.recordBlock(existing, "10.0.0.2", -1L));
        assertEquals("", WebClipboardPairingBlockHistory.recordBlock(null, "10.0.0.2", -1L));
    }
    @Test public void blockCountStopsAtItsCeiling() {
        String serialized = "10.0.0.1\t1000000\t" + NOW_MS + "\t" + NOW_MS;
        serialized = WebClipboardPairingBlockHistory.recordBlock(serialized, "10.0.0.1", NOW_MS);
        assertEquals(1_000_000, WebClipboardPairingBlockHistory.parse(serialized, NOW_MS).get(0).blockCount);
    }
}
