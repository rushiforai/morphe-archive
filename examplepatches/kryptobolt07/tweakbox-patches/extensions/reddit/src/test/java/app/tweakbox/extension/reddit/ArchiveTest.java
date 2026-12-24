package app.tweakbox.extension.reddit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class ArchiveTest {
    private static final long NOW = 1_800_000_000_000L;

    @Test public void goesOnWhileRequestsRemain() {
        assertEquals(0, Archive.cooldown(NOW, 200, "12", "30"));
        assertEquals(0, Archive.cooldown(NOW, 500, null, null));
    }

    @Test public void waitsAMinuteOnA429WithoutTime() {
        assertEquals(NOW + 60_000L, Archive.cooldown(NOW, 429, null, null));
        assertEquals(NOW + 60_000L, Archive.cooldown(NOW, 429, null, "garbage"));
    }

    @Test public void readsSecondsEpochSecondsAndEpochMillis() {
        assertEquals(NOW + 30_000L, Archive.cooldown(NOW, 200, "0", "30"));
        assertEquals(NOW + 90_000L, Archive.cooldown(NOW, 429, null, String.valueOf((NOW + 90_000L) / 1000)));
        assertEquals(NOW + 45_000L, Archive.cooldown(NOW, 429, null, String.valueOf(NOW + 45_000L)));
    }

    @Test public void neverWaitsLongerThanTenMinutes() {
        assertEquals(NOW + 600_000L, Archive.cooldown(NOW, 429, null, "86400"));
    }

    @Test public void acceptsOnlyPlainIds() {
        assertEquals("abc123", Archive.bare("t1_ABC123", "t1_"));
        assertEquals("abc123", Archive.bare(" abc123 ", "t1_"));
        assertNull(Archive.bare("t1_", "t1_"));
        assertNull(Archive.bare("abc/../x", "t1_"));
        assertNull(Archive.bare("a,b", "t1_"));
        assertNull(Archive.bare(null, "t1_"));
    }

    @Test public void splitsIntoBoundedBatches() {
        List<Integer> items = new ArrayList<>();
        for (int i = 0; i < 250; i++) items.add(i);
        List<List<Integer>> batches = Archive.batches(items, Archive.MAX_IDS);
        assertEquals(3, batches.size());
        assertEquals(100, batches.get(0).size());
        assertEquals(50, batches.get(2).size());
        assertTrue(Archive.batches(new ArrayList<Integer>(), 100).isEmpty());
    }

    @Test public void onlyCoreFeaturesStartOn() {
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.ARCHIVE));
        assertTrue(ExtraFeatures.startsOn(ExtraFeatures.SEARCH));
        assertTrue(ExtraFeatures.startsOn(ExtraFeatures.RECOVER_THREADS));
        assertTrue(ExtraFeatures.startsOn(ExtraFeatures.RECOVER_PROFILES));
        assertTrue(ExtraFeatures.startsOn(ChatSpeed.JOIN));
        assertFalse(ExtraFeatures.startsOn(ChatSpeed.PAGE));
        assertFalse(ExtraFeatures.startsOn(ChatSpeed.PINS));
        assertFalse(ExtraFeatures.startsOn(ExtraFeatures.OPEN_BLOCKED));
        assertFalse(ExtraFeatures.startsOn("unknown_switch"));
    }

    @Test public void settingsSearchNeedsEveryWord() {
        assertTrue(SettingsFinder.matches(new String[]{"deleted", "comm"}, SettingsFinder.normalize("Deleted comments in threads")));
        assertFalse(SettingsFinder.matches(new String[]{"deleted", "chat"}, SettingsFinder.normalize("Deleted comments in threads")));
    }

    @Test public void anArchiveThatIsDownIsLeftAloneForAMoment() {
        Archive.answered(true, 1_000);
        Archive.answered(false, 1_000);
        assertFalse(Archive.down(1_000));
        Archive.answered(false, 2_000);
        assertTrue(Archive.down(2_000));
        assertFalse(Archive.down(40_000));
        Archive.answered(true, 40_000);
        assertFalse(Archive.down(2_000));
    }
}
