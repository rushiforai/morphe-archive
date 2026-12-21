package app.southstar21.extension.instagram.community;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HealthMessagesTest {
    private static Map<String, Object> fields(Object... kv) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) m.put((String) kv[i], kv[i + 1]);
        return m;
    }

    private static final List<Map<String, Object>> ITEMS = Arrays.asList(
            fields("id", "a1", "patch", "Liquid Glass", "part", "Reels glass", "level", "known_issue",
                    "message", "Known issue on this build,\n a fix is coming.", "min_build", 386314341, "max_build", 0),
            fields("patch", "Look", "part", "", "level", "fixed", "message", "Fixed.", "max_build", 386314340L),
            fields("patch", "Look", "level", "info", "message", "All builds.", "min_build", null),
            fields("patch", "Look", "level", "on fire", "message", "Unknown level"),
            fields("patch", " ", "level", "info", "message", "No patch"),
            fields("patch", "Look", "level", "info", "message", "  "),
            fields("patch", "Look", "level", "info", "message", "Bad builds", "min_build", "386314341", "max_build", -5));

    @Test
    public void readsTheServersFieldsAndSkipsWhatDoesNotRead() {
        List<HealthMessages.Message> all = HealthMessages.parse(ITEMS);
        assertEquals(4, all.size());
        HealthMessages.Message reels = all.get(0);
        assertEquals("Liquid Glass", reels.patch);
        assertEquals("Reels glass", reels.part);
        assertEquals(HealthMessages.Level.KNOWN_ISSUE, reels.level);
        assertEquals("Known issue on this build, a fix is coming.", reels.text);
        assertEquals(386314341L, reels.minBuild);
        assertEquals(0L, reels.maxBuild);
        assertEquals("", all.get(2).part);
        assertEquals(0L, all.get(2).minBuild);
        // A build that isn't a number, or is below 0, is no limit.
        assertEquals(0L, all.get(3).minBuild);
        assertEquals(0L, all.get(3).maxBuild);
        assertNull(HealthMessages.from(null));
        assertTrue(HealthMessages.parse(null).isEmpty());
    }

    @Test
    public void picksTheMessagesForThisBuildAndPatch() {
        List<HealthMessages.Message> all = HealthMessages.parse(ITEMS);
        List<HealthMessages.Message> now = HealthMessages.pick(all, 386314341L, null);
        assertEquals(Arrays.asList("Reels glass", "", ""), parts(now));
        assertEquals("All builds.", now.get(1).text);
        List<HealthMessages.Message> older = HealthMessages.pick(all, 386314340L, null);
        assertEquals(Arrays.asList("Fixed.", "All builds.", "Bad builds"), texts(older));
        assertEquals(Arrays.asList("Reels glass"), parts(HealthMessages.pick(all, 386314341L, "Liquid Glass")));
        assertTrue(HealthMessages.pick(all, 386314341L, "Mascot").isEmpty());
        // Build unknown: only the ones for every build.
        assertEquals(Arrays.asList("All builds.", "Bad builds"), texts(HealthMessages.pick(all, 0, null)));
    }

    @Test
    public void aBuildRangeIncludesBothEnds() {
        HealthMessages.Message m = HealthMessages.from(fields("patch", "Look", "level", "fixing", "message", "x",
                "min_build", 10, "max_build", 20));
        assertFalse(m.forBuild(9));
        assertTrue(m.forBuild(10));
        assertTrue(m.forBuild(20));
        assertFalse(m.forBuild(21));
    }

    @Test
    public void wordsForTheRowsAndThePage() {
        List<HealthMessages.Message> all = HealthMessages.parse(ITEMS);
        assertEquals("Known issue: Reels glass", all.get(0).headline());
        assertEquals("Liquid Glass, Reels glass", all.get(0).about());
        assertEquals("Fixed", all.get(1).headline());
        assertEquals("Look", all.get(1).about());
        assertEquals("Being fixed", HealthMessages.Level.FIXING.title);
    }

    @Test
    public void asksAgainOnlyWhenTheAnswerIsOld() {
        long now = 10_000_000L;
        assertTrue("never asked", HealthMessages.stale(0, now, HealthMessages.MAX_AGE_MS));
        assertFalse(HealthMessages.stale(now - 60_000L, now, HealthMessages.PAGE_MAX_AGE_MS));
        assertTrue(HealthMessages.stale(now - HealthMessages.PAGE_MAX_AGE_MS, now, HealthMessages.PAGE_MAX_AGE_MS));
        assertFalse(HealthMessages.stale(now - HealthMessages.PAGE_MAX_AGE_MS, now, HealthMessages.MAX_AGE_MS));
        assertTrue("the clock went back", HealthMessages.stale(now + 1, now, HealthMessages.MAX_AGE_MS));
    }

    @Test
    public void nothingShowsWithoutCommunity() {
        HealthMessages.resetForTest(HealthMessages.parse(ITEMS), 1L);
        try {
            // This build of the tests has no Community patch, so nothing is shown and nothing is asked.
            assertTrue(HealthMessages.all().isEmpty());
            assertTrue(HealthMessages.of("Liquid Glass").isEmpty());
        } finally {
            HealthMessages.resetForTest(new ArrayList<>(), 0L);
        }
    }

    private static List<String> parts(List<HealthMessages.Message> list) {
        List<String> out = new ArrayList<>();
        for (HealthMessages.Message m : list) out.add(m.part);
        return out;
    }

    private static List<String> texts(List<HealthMessages.Message> list) {
        List<String> out = new ArrayList<>();
        for (HealthMessages.Message m : list) out.add(m.text);
        return out;
    }
}
