package app.tweakbox.extension.reddit;

import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InstalledPatchesTest {
    private static final Map<String, List<String>> FLAG_KEYS = new HashMap<>();

    static {
        FLAG_KEYS.put("chatSearch", Arrays.asList(ExtraFeatures.SEARCH, ExtraFeatures.SLIDE_CHATS));
        FLAG_KEYS.put("chatUnread", Arrays.asList(ExtraFeatures.CHAT_UNREAD));
        FLAG_KEYS.put("chatPrivacy", Arrays.asList(ExtraFeatures.CHAT_BLOCK_TYPING));
        FLAG_KEYS.put("recovery", Arrays.asList(
                ExtraFeatures.RECOVER_PROFILES,
                ExtraFeatures.RECOVER_THREADS,
                ExtraFeatures.ARCHIVE,
                ExtraFeatures.DISCOVER,
                ExtraFeatures.COMMUNITIES
        ));
        FLAG_KEYS.put("profileFilters", Arrays.asList(ExtraFeatures.FEED_FILTERS, ExtraFeatures.COMMENT_FILTERS,
                ExtraFeatures.SEARCH_FILTERS));
        FLAG_KEYS.put("personalLists", Arrays.asList(ExtraFeatures.AUTO_REFRESH_HISTORY));
        FLAG_KEYS.put("profileTabs", Arrays.asList(ExtraFeatures.KEEP_SEARCH_TAB, ExtraFeatures.EMPTY_SEARCH));
        FLAG_KEYS.put("detailedComments", Arrays.asList(ExtraFeatures.DETAILED_COMMENTS));
    }

    @After
    public void tearDown() {
        InstalledPatches.clearForTest();
    }

    @Test
    public void defaultsToTrueOnJvm() {
        assertFalse(InstalledPatches.patchActive());
        assertTrue(InstalledPatches.chatSearch());
        assertTrue(InstalledPatches.chatUnread());
        assertTrue(InstalledPatches.chatPrivacy());
        assertTrue(InstalledPatches.recovery());
        assertTrue(InstalledPatches.profileFilters());
        assertTrue(InstalledPatches.personalLists());
        assertTrue(InstalledPatches.profileTabs());
        assertTrue(InstalledPatches.detailedComments());
    }

    @Test
    public void disablingOneFlagGatesOnlyItsMatchingKeysAndFlag() throws Exception {
        Map<String, Boolean> known = knownMap();
        for (Map.Entry<String, List<String>> entry : FLAG_KEYS.entrySet()) {
            String flag = entry.getKey();
            List<String> keys = entry.getValue();
            try {
                for (List<String> group : FLAG_KEYS.values()) {
                    for (String key : group) {
                        known.put(key, Boolean.TRUE);
                    }
                }
                InstalledPatches.setForTest(flag, Boolean.FALSE);

                assertFalse("flag should be disabled: " + flag, readFlag(flag));
                for (String key : keys) {
                    assertFalse("key should be gated by " + flag + ": " + key, ExtraFeatures.read(key));
                }
                for (Map.Entry<String, List<String>> other : FLAG_KEYS.entrySet()) {
                    if (other.getKey().equals(flag)) continue;
                    assertTrue("unrelated flag should remain enabled: " + other.getKey(), readFlag(other.getKey()));
                    for (String otherKey : other.getValue()) {
                        assertTrue("unrelated key should remain enabled: " + otherKey, ExtraFeatures.read(otherKey));
                    }
                }
                assertTrue("standalone key should stay unaffected", ExtraFeatures.read(ExtraFeatures.HIDE_UPDATE_PROMPT));
            } finally {
                InstalledPatches.clearForTest();
                for (List<String> group : FLAG_KEYS.values()) {
                    for (String key : group) {
                        known.remove(key);
                    }
                }
            }
        }
    }

    @Test
    public void startsOnKeysRespondWithoutCacheOverrides() {
        assertTrue(ExtraFeatures.read(ExtraFeatures.SEARCH));
        assertTrue(ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES));
        assertTrue(ExtraFeatures.read(ExtraFeatures.RECOVER_THREADS));
        assertTrue(ExtraFeatures.read(ExtraFeatures.FEED_FILTERS));
        assertTrue(ExtraFeatures.read(ExtraFeatures.AUTO_REFRESH_HISTORY));

        InstalledPatches.setForTest("chatSearch", Boolean.FALSE);
        assertFalse(ExtraFeatures.read(ExtraFeatures.SEARCH));
        assertTrue(ExtraFeatures.read(ExtraFeatures.RECOVER_PROFILES));
        assertTrue(ExtraFeatures.read(ExtraFeatures.FEED_FILTERS));

        InstalledPatches.setForTest("chatSearch", null);
        assertTrue(ExtraFeatures.read(ExtraFeatures.SEARCH));
    }

    private static boolean readFlag(String flag) {
        switch (flag) {
            case "chatSearch": return InstalledPatches.chatSearch();
            case "chatUnread": return InstalledPatches.chatUnread();
            case "chatPrivacy": return InstalledPatches.chatPrivacy();
            case "recovery": return InstalledPatches.recovery();
            case "profileFilters": return InstalledPatches.profileFilters();
            case "personalLists": return InstalledPatches.personalLists();
            case "profileTabs": return InstalledPatches.profileTabs();
            case "detailedComments": return InstalledPatches.detailedComments();
            default: throw new IllegalArgumentException(flag);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Boolean> knownMap() throws Exception {
        Field field = ExtraFeatures.class.getDeclaredField("KNOWN");
        field.setAccessible(true);
        return (Map<String, Boolean>) field.get(null);
    }
}
