package app.zaxor.extension.zalo.messages;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.SettingsReset;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

public class ChatTagsTest {
    @Test
    public void defaultTagsAreLocalizedAndValid() {
        List<ChatTags.Tag> vi = ChatTags.defaultTags(true);
        List<ChatTags.Tag> en = ChatTags.defaultTags(false);
        assertEquals(4, vi.size());
        assertEquals(4, en.size());
        assertEquals("Quan tr\u1ecdng", vi.get(0).name);
        assertEquals("Important", en.get(0).name);
        assertEquals("vip", vi.get(0).id);
        for (ChatTags.Tag t : vi) {
            assertEquals(0xFF000000, t.color & 0xFF000000);
        }
    }

    @Test
    public void sanitizesTagNamesIdsAndColorsSafely() {
        assertEquals("Kh\u00e1ch VIP!", ChatTags.sanitizeTagName("  Kh\u00e1ch \u202EVIP!\u0007\u200B  "));
        String overLong = "123456789012345678901234567890";
        assertEquals(ChatTags.MAX_TAG_NAME_LENGTH, ChatTags.sanitizeTagName(overLong).length());
        assertEquals("vip_01-a", ChatTags.sanitizeTagId(" VIP_01-a!@# "));
        assertEquals(ChatTags.PALETTE[1], ChatTags.normalizeColor(0));
        assertEquals(0xFF123456, ChatTags.normalizeColor(0x00123456));
        assertEquals(0xFFFFFFFF, ChatTags.contrastTextColor(0xFF0068FF));
        assertEquals(0xFF111827, ChatTags.contrastTextColor(0xFFFDE047));
    }

    @Test
    public void generatesUniqueTagIdsWithoutCollision() {
        List<ChatTags.Tag> existing = Arrays.asList(
            new ChatTags.Tag("t_vip", "VIP", ChatTags.PALETTE[0]),
            new ChatTags.Tag("t_vip_2", "VIP 2", ChatTags.PALETTE[1])
        );
        assertEquals("t_vip_3", ChatTags.generateUniqueTagId("VIP", existing));
        assertEquals("t_tag", ChatTags.generateUniqueTagId("!!!", existing));
    }

    @Test
    public void serializesAndParsesTagsWithDeduplicationAndCap() {
        List<ChatTags.Tag> many = new ArrayList<>();
        for (int i = 0; i < ChatTags.MAX_TAGS + 5; i++) {
            many.add(new ChatTags.Tag("tag_" + i, "Tag " + i, ChatTags.PALETTE[i % ChatTags.PALETTE.length]));
        }
        String json = ChatTags.serializeTags(many);
        List<ChatTags.Tag> parsed = ChatTags.parseTags(json);
        assertEquals(ChatTags.MAX_TAGS, parsed.size());
        assertEquals("tag_0", parsed.get(0).id);
        assertEquals("Tag 0", parsed.get(0).name);

        // Malformed or empty JSON degrades safely without throwing.
        assertTrue(ChatTags.parseTags("not-json").isEmpty());
        assertEquals("", ChatTags.sanitizeDefinitionsJson("{bad"));
    }

    @Test
    public void assignmentsRoundTripAndPruneOrphanTagsAndEnforcePerChatCap() {
        Map<String, List<String>> raw = new LinkedHashMap<>();
        raw.put("u1", Arrays.asList("vip", "work", "family", "clients", "extra_5th", "vip"));
        raw.put("group_9", Collections.singletonList("deleted_tag"));
        String json = ChatTags.serializeAssignments(raw);

        Set<String> validIds = new LinkedHashSet<>(Arrays.asList("vip", "work", "family", "clients"));
        Map<String, List<String>> parsed = ChatTags.parseAssignments(json, validIds);
        assertEquals(1, parsed.size());
        assertEquals(Arrays.asList("vip", "work", "family", "clients"), parsed.get("u1"));
        assertFalse(parsed.containsKey("group_9"));
    }

    @Test
    public void formatsRowBadgePrefixWithOverflowLimit() {
        List<ChatTags.Tag> tags = ChatTags.defaultTags(false);
        assertEquals("", ChatTags.formatRowBadgePrefix(Collections.emptyList()));
        assertEquals("[Important] ", ChatTags.formatRowBadgePrefix(tags.subList(0, 1)));
        assertEquals("[Important] [Work] +2 ", ChatTags.formatRowBadgePrefix(tags));
    }

    @Test
    public void backupAndResetIncludePortableTagAndGlassKeysAndExcludePerAccountAssignments() {
        String[] portable = {
            ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS,
            ZaxorPrefs.INBOX_FILTER_GLASS,
            ZaxorPrefs.CHAT_TAGS_ENABLED,
            ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE,
            ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON,
        };
        for (String key : portable) {
            assertTrue("Expected portable backup key: " + key, SettingsBackup.isBackupableKey(key));
        }
        String perAccountKey = ZaxorPrefs.CHAT_TAGS_ASSIGNMENTS_PREFIX + "460900200";
        assertFalse(SettingsBackup.isBackupableKey(perAccountKey));

        Map<String, Object> input = new LinkedHashMap<>();
        input.put(ZaxorPrefs.INBOX_FILTER_SHOW_COUNTS, Boolean.TRUE);
        input.put(ZaxorPrefs.INBOX_FILTER_GLASS, Boolean.TRUE);
        input.put(ZaxorPrefs.CHAT_TAGS_ENABLED, Boolean.TRUE);
        input.put(ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE, Boolean.FALSE);
        input.put(ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON,
            "[{\"id\":\"VIP!\",\"name\":\"Kh\\u00e1ch\\u202E VIP\",\"color\":16711680}]");
        input.put(perAccountKey, "{\"u1\":[\"vip\"]}");

        String exported = SettingsBackup.exportToJson(input, "1.87.0");
        assertFalse(exported.contains(perAccountKey));

        SettingsBackup.ParseResult parsed = SettingsBackup.parseBackupJson(exported);
        assertTrue(parsed.isOk());
        assertEquals(5, parsed.entries.size());
        assertEquals(Boolean.FALSE, parsed.entries.get(ZaxorPrefs.CHAT_TAGS_SHOW_ROW_BADGE));
        List<ChatTags.Tag> restoredTags = ChatTags.parseTags(
            (String) parsed.entries.get(ZaxorPrefs.CHAT_TAGS_DEFINITIONS_JSON));
        assertEquals(1, restoredTags.size());
        assertEquals("vip", restoredTags.get(0).id);
        assertEquals("Kh\u00e1ch VIP", restoredTags.get(0).name);
        assertEquals(0xFFFF0000, restoredTags.get(0).color);

        List<String> resetKeys = SettingsReset.keysToReset(input);
        assertEquals(5, resetKeys.size());
        assertFalse(resetKeys.contains(perAccountKey));
    }

    @Test
    public void quickTabCreationDragReorderBatchDeleteAndCardBlendWorkPurely() {
        List<ChatTags.Tag> list = new ArrayList<>();
        assertEquals("T\u00f9y ch\u1ecdn", ChatTags.nextQuickTabName(list, true));
        assertEquals("Custom", ChatTags.nextQuickTabName(list, false));

        int c1 = ChatTags.nextUnusedColor(list);
        list.add(new ChatTags.Tag("t1", "T\u00f9y ch\u1ecdn", c1));
        assertEquals("T\u00f9y ch\u1ecdn 2", ChatTags.nextQuickTabName(list, true));

        int c2 = ChatTags.nextUnusedColor(list);
        assertTrue("Second quick tab should pick a distinct color", c2 != c1);
        list.add(new ChatTags.Tag("t2", "CTY", c2));
        list.add(new ChatTags.Tag("t3", "VIP", ChatTags.nextUnusedColor(list)));

        // Reorder forward and backward cleanly
        List<ChatTags.Tag> moved = ChatTags.reorderTags(list, 0, 2);
        assertEquals("t2", moved.get(0).id);
        assertEquals("t3", moved.get(1).id);
        assertEquals("t1", moved.get(2).id);

        List<ChatTags.Tag> movedBack = ChatTags.reorderTags(moved, 2, 0);
        assertEquals("t1", movedBack.get(0).id);
        assertEquals(3, ChatTags.reorderTags(movedBack, -1, 5).size());

        // Batch delete preserves survivor order
        Set<String> deleteSet = new LinkedHashSet<>(Arrays.asList("t1", "t3"));
        List<ChatTags.Tag> remaining = ChatTags.removeTagsByIds(list, deleteSet);
        assertEquals(1, remaining.size());
        assertEquals("t2", remaining.get(0).id);

        // Card blend stays opaque and shifts surface toward accent
        int blended = ChatTags.blendRowCardColor(0xFF202020, 0xFF0060FF);
        assertEquals(0xFF000000, blended & 0xFF000000);
        assertTrue((blended & 0xFF) > 0x40);

        for (int i = 0; i < ChatTags.PALETTE.length; i++) {
            assertFalse(ChatTags.colorName(i, true).isEmpty());
            assertFalse(ChatTags.colorName(i, false).isEmpty());
        }
    }
}
