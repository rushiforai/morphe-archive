// extensions/extension/src/test/java/io/github/ryuuseiakira/locket/extension/LocketParsersAndStoresTest.java
// Java / JUnit 5 (Pure JVM 11, zero org.json runtime stubs) / Parser, store, preset & theme unit tests

package io.github.ryuuseiakira.locket.extension;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LocketParsersAndStoresTest {

    // -------------------------------------------------------------------------
    // LocketJsonParser
    // -------------------------------------------------------------------------

    @Test
    void jsonParserDecodesUnicodeEscapesAndRejectsNonAsciiHexDigits() {
        Map<String, Object> obj = LocketJsonParser.parseObject(
                "{\"ascii\":\"\\u0041\\u0061\",\"smile\":\"\\uD83D\\uDE00\",\"n\":42,\"nil\":null,\"arr\":[1,\"x\"]}"
        );
        assertEquals("Aa", LocketJsonParser.optString(obj, "ascii", ""));
        assertEquals("\uD83D\uDE00", LocketJsonParser.optString(obj, "smile", ""));
        assertEquals(42L, LocketJsonParser.optLong(obj, "n", -1L));
        assertTrue(LocketJsonParser.isNull(obj, "nil"));

        List<Object> parsedArr = LocketJsonParser.parseArray("[true,false,\"ok\",{\"k\":9}]");
        assertEquals(4, parsedArr.size());
        assertEquals(Boolean.TRUE, parsedArr.get(0));

        // Arabic-Indic digit (U+0660) and Fullwidth digit (U+FF10) must be rejected as non-ASCII hex.
        assertThrows(IllegalArgumentException.class,
                () -> LocketJsonParser.parseObject("{\"v\":\"\\u\u0660041\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> LocketJsonParser.parseObject("{\"v\":\"\\u\uFF10041\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> LocketJsonParser.parseObject("{\"v\":\"\\u12G4\"}"));
        assertThrows(IllegalArgumentException.class,
                () -> LocketJsonParser.parseObject("{\"v\":\"\\u12\"}"));
    }

    // -------------------------------------------------------------------------
    // LocketBackupManager
    // -------------------------------------------------------------------------

    @Test
    void backupManagerRejectsInvalidInputsAndSanitizesMusicArtUrl() {
        assertThrows(IllegalArgumentException.class, () -> LocketBackupManager.parseBackupJson(null));
        assertThrows(IllegalArgumentException.class, () -> LocketBackupManager.parseBackupJson("   "));

        StringBuilder huge = new StringBuilder(LocketBackupManager.MAX_BACKUP_BYTES + 16);
        for (int i = 0; i < LocketBackupManager.MAX_BACKUP_BYTES + 8; i++) {
            huge.append('a');
        }
        assertThrows(IllegalArgumentException.class, () -> LocketBackupManager.parseBackupJson(huge.toString()));

        assertEquals("https://i.scdn.co/image/abc",
                LocketBackupManager.sanitizeSpoofMusicArtUrl("  https://i.scdn.co/image/abc "));
        assertEquals("https://cdn.example.com:443/art.png",
                LocketBackupManager.sanitizeSpoofMusicArtUrl("https://cdn.example.com:443/art.png"));
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("http://i.scdn.co/image/abc"));
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("file:///etc/passwd"));
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("https://user:pass@example.com/a.png"));
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("https://example.com:8443/a.png"));
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("https://localhost/a.png"));
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("https://127.0.0.1/a.png"));
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("https://192.168.1.10/a.png"));
        assertEquals("", LocketBackupManager.sanitizeSpoofMusicArtUrl("https://[::1]/a.png"));
    }

    // -------------------------------------------------------------------------
    // LocketChatExporter
    // -------------------------------------------------------------------------

    @Test
    void chatExporterBuildsParameterizedGroupWhereAndFormatsTxt() {
        List<String> args = new ArrayList<>();
        Set<String> mixed = new LinkedHashSet<>(Arrays.asList(
                LocketChatExporter.PREFIX_DM + "friend_1",
                LocketChatExporter.PREFIX_GROUP + "grp'; DROP TABLE groups;--",
                "raw_group_2"
        ));
        String where = LocketChatExporter.buildGroupIdWhereClause("group_id", mixed, args);
        assertEquals(" WHERE \"group_id\" IN (?,?)", where);
        assertEquals(Arrays.asList("grp'; DROP TABLE groups;--", "raw_group_2"), args);

        List<String> dmArgs = new ArrayList<>();
        assertNull(LocketChatExporter.buildGroupIdWhereClause(
                "group_id",
                Collections.singleton(LocketChatExporter.PREFIX_DM + "only_dm"),
                dmArgs
        ));
        assertTrue(dmArgs.isEmpty());
        assertEquals("", LocketChatExporter.buildGroupIdWhereClause("group_id", Collections.emptySet(), new ArrayList<>()));

        LocketChatExporter.ExportMessage m1 = new LocketChatExporter.ExportMessage(
                "id1", "u1", "Alex", "[unsent] deleted note", 1_700_000_000_000L, false, "", "❤️x2"
        );
        LocketChatExporter.ExportMessage m2 = new LocketChatExporter.ExportMessage(
                "id2", "u2", "Sam", "hello", 1_700_000_060_000L, false, "https://cdn.example/img.jpg", ""
        );
        LocketChatExporter.ExportThread thread = new LocketChatExporter.ExportThread(
                LocketChatExporter.PREFIX_GROUP + "g1", true, "Weekend", Arrays.asList(m1, m2)
        );
        assertEquals(1, thread.unsentCount());
        assertEquals(1_700_000_060_000L, thread.lastTimestampMs());

        String txt = LocketChatExporter.formatTxt(Collections.singletonList(thread), 1_700_000_100_000L);
        assertTrue(txt.contains("[Group] Weekend (2 messages, 1 [unsent])"));
        assertTrue(txt.contains("[unsent] deleted note [❤️x2]"));
        assertTrue(txt.contains("hello <media: https://cdn.example/img.jpg>"));
    }

    // -------------------------------------------------------------------------
    // LocketUnsentStore
    // -------------------------------------------------------------------------

    @Test
    void unsentStoreModeRetentionAndMemorySnapshotWorkPureJvm() {
        LocketUnsentStore.resetForTesting();
        assertEquals(LocketUnsentStore.MODE_MEMORY, LocketUnsentStore.parseModeCode("memory"));
        assertEquals(LocketUnsentStore.MODE_LIVE_UNSENT, LocketUnsentStore.parseModeCode("live_unsent"));
        assertEquals(LocketUnsentStore.MODE_VAULT, LocketUnsentStore.parseModeCode("vault"));
        assertEquals(LocketUnsentStore.MODE_VAULT, LocketUnsentStore.parseModeCode(null));
        assertEquals(LocketUnsentStore.MODE_VAULT, LocketUnsentStore.parseModeCode("unknown"));

        assertEquals(0L, LocketUnsentStore.hoursToRetentionMs(0));
        assertEquals(0L, LocketUnsentStore.hoursToRetentionMs(-12));
        assertEquals(86_400_000L, LocketUnsentStore.hoursToRetentionMs(24));

        assertEquals("{}", LocketUnsentStore.buildStartupSnapshotJson(
                1_700_000_000_000L, LocketUnsentStore.MODE_MEMORY, 86_400_000L));
    }

    // -------------------------------------------------------------------------
    // LocketEmojiParser
    // -------------------------------------------------------------------------

    @Test
    void emojiParserSplitsGraphemeClustersAndValidatesCounts() {
        assertEquals(Arrays.asList("❤️", "🔥", "😂"), LocketEmojiParser.parse("❤️ 🔥 😂"));
        assertEquals(Arrays.asList("❤️", "🔥", "😂"), LocketEmojiParser.parse("❤️🔥😂"));
        assertEquals("❤️|🔥|😂", LocketEmojiParser.toWireString("❤️|🔥|😂"));
        assertEquals("👍🏽 👨‍👩‍👧", LocketEmojiParser.toDisplayString("👍🏽|👨‍👩‍👧"));

        assertNull(LocketEmojiParser.validateMessage("❤️🔥😂"));
        assertNotNull(LocketEmojiParser.validateMessage("   "));
        assertNotNull(LocketEmojiParser.validateMessage("1 2 3 4 5 6 7 8 9 10"));
    }

    // -------------------------------------------------------------------------
    // LocketCaptionPresets
    // -------------------------------------------------------------------------

    @Test
    void captionPresetsParseColorsSanitizeSpecsAndMergeCustomPresets() {
        assertEquals(0xFF112233, LocketCaptionPresets.parseCssColorInt("#112233", 0));
        assertEquals(0x80112233, LocketCaptionPresets.parseCssColorInt("#11223380", 0));
        assertEquals(-1, LocketCaptionPresets.parseCssColorInt("not-a-color", -1));

        List<LocketCaptionPresets.CustomCard> cards = LocketCaptionPresets.parseCustomCards(
                "🔥|Vibes|#FF0000|#00FF00;☕|Coffee"
        );
        assertEquals(2, cards.size());
        assertEquals("🔥", cards.get(0).emoji);
        assertEquals("#FF0000", cards.get(0).fromHex);
        assertEquals("#00FF00", cards.get(0).toHex);
        assertEquals("Coffee", cards.get(1).text);

        String sanitized = LocketCaptionPresets.sanitizeCustomSpec("🔥|Vibes|#FF0000|#00FF00");
        assertTrue(sanitized.contains("🔥|Vibes|#FF0000|#00FF00"));

        LocketCaptionPresets.setPatchCustomPresets("⭐|Star");
        assertEquals("🚀|User;⭐|Star|#232526|#414345",
                LocketCaptionPresets.resolveEffectiveCustomPresets("🚀|User"));
        LocketCaptionPresets.setPatchCustomPresets("");
    }

    @Test
    void captionPresetsSupportNoEmojiCardsAndPreserveLegacySingleFieldDefault() {
        LocketCaptionPresets.CustomCard blankEmoji = new LocketCaptionPresets.CustomCard(
                "", "Minimal", "#FF512F", "#F09819");
        LocketCaptionPresets.CustomCard nullEmoji = new LocketCaptionPresets.CustomCard(
                null, "NullEmoji", "#FF512F", "#F09819");
        LocketCaptionPresets.CustomCard withEmoji = new LocketCaptionPresets.CustomCard(
                "🔥", "WithEmoji", "#FF512F", "#F09819");

        assertEquals("", blankEmoji.emoji);
        assertFalse(blankEmoji.hasEmoji());
        assertEquals("", nullEmoji.emoji);
        assertFalse(nullEmoji.hasEmoji());
        assertTrue(withEmoji.hasEmoji());

        List<LocketCaptionPresets.CustomCard> parsed = LocketCaptionPresets.parseCustomCards(
                "|Minimal|#FF512F|#F09819;|ThreeStop|#00C6FF|#F107A3|#7B2FF7|#101010E6;🔥|Vibes|#FF0000|#00FF00;LegacyOnly"
        );
        assertEquals(4, parsed.size());

        assertEquals("", parsed.get(0).emoji);
        assertFalse(parsed.get(0).hasEmoji());
        assertEquals("Minimal", parsed.get(0).text);
        assertEquals("#FF512F", parsed.get(0).fromHex);
        assertEquals("#F09819", parsed.get(0).toHex);

        assertEquals("", parsed.get(1).emoji);
        assertFalse(parsed.get(1).hasEmoji());
        assertEquals("ThreeStop", parsed.get(1).text);
        assertEquals("#7B2FF7", parsed.get(1).midHex);
        assertEquals("#101010E6", parsed.get(1).textColorHex);

        assertEquals("🔥", parsed.get(2).emoji);
        assertTrue(parsed.get(2).hasEmoji());

        assertEquals("\u2728", parsed.get(3).emoji);
        assertTrue(parsed.get(3).hasEmoji());
        assertEquals("LegacyOnly", parsed.get(3).text);

        assertEquals("|Minimal|#FF512F|#F09819",
                LocketCaptionPresets.sanitizeCustomSpec("|Minimal|#FF512F|#F09819"));
        assertEquals("|ThreeStop|#00C6FF|#F107A3|#7B2FF7|#101010E6",
                LocketCaptionPresets.sanitizeCustomSpec("|ThreeStop|#00C6FF|#F107A3|#7B2FF7|#101010E6"));
        assertEquals("", LocketCaptionPresets.sanitizeCustomSpec("|   |#FF512F|#F09819"));
    }

    // -------------------------------------------------------------------------
    // LocketBackdropTheme
    // -------------------------------------------------------------------------

    @Test
    void backdropThemeNormalizesAndFormatsPresetsDeterministically() {
        assertEquals(LocketBackdropTheme.PRESET_MIDNIGHT_NAVY,
                LocketBackdropTheme.normalizePreset("  MIDNIGHT_NAVY "));
        assertEquals(LocketBackdropTheme.PRESET_AMOLED_BLACK,
                LocketBackdropTheme.normalizePreset("unknown_preset"));
        assertEquals(0xFF070D19, LocketBackdropTheme.resolveOpaqueColor("midnight_navy"));
        assertEquals("#070d19", LocketBackdropTheme.formatHexRgb(0xFF070D19));
        assertEquals("#000000", LocketBackdropTheme.formatHexRgb(0xFF000000));
    }

    // -------------------------------------------------------------------------
    // LocketDisplayRefresh
    // -------------------------------------------------------------------------

    @Test
    void displayRefreshNormalizesAndSelectsOptimalRefreshMode() {
        assertEquals(LocketDisplayRefresh.MODE_120, LocketDisplayRefresh.normalizeMode("hz120"));
        assertEquals(LocketDisplayRefresh.MODE_90, LocketDisplayRefresh.normalizeMode("HZ90"));
        assertEquals(LocketDisplayRefresh.MODE_SYSTEM, LocketDisplayRefresh.normalizeMode("system"));
        assertEquals(LocketDisplayRefresh.MODE_MAX, LocketDisplayRefresh.normalizeMode(null));

        int[] ids = {1, 2, 3, 4};
        int[] widths = {1080, 1080, 1080, 1440};
        int[] heights = {2400, 2400, 2400, 3200};
        float[] hz = {60.0f, 90.0f, 120.0f, 144.0f};

        assertEquals(0, LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, hz, 1080, 2400, "system"));
        assertEquals(2, LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, hz, 1080, 2400, "90"));
        assertEquals(3, LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, hz, 1080, 2400, "120"));
        assertEquals(3, LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, hz, 1080, 2400, "max"));
        assertEquals(4, LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, hz, 1440, 3200, "max"));
        // When no mode <= 90Hz matches resolution, falls back to lowest Hz matching resolution (mode 3 at 120Hz).
        assertEquals(3, LocketDisplayRefresh.selectBestDisplayModeId(
                new int[]{3, 5}, new int[]{1080, 1080}, new int[]{2400, 2400},
                new float[]{120.0f, 144.0f}, 1080, 2400, "90"));
        assertFalse(LocketDisplayRefresh.selectBestDisplayModeId(ids, widths, heights, hz, 1080, 2400, "max") == 0);
    }

    // -------------------------------------------------------------------------
    // LocketBrandIcons
    // -------------------------------------------------------------------------

    @Test
    void brandIconsResolvesBookmarkAliasesWithFallbackAndPassesThroughStockNames() {
        assertNull(LocketBrandIcons.resolveVectorResourceName(null, true, true));
        assertEquals("ic_search", LocketBrandIcons.resolveVectorResourceName("ic_search", true, true));
        assertEquals("media3_icon_bookmark_unfilled",
                LocketBrandIcons.resolveVectorResourceName("bookmark-outline", true, true));
        assertEquals("media3_icon_bookmark_filled",
                LocketBrandIcons.resolveVectorResourceName("bookmark-filled", true, true));
        assertEquals("ic_heart",
                LocketBrandIcons.resolveVectorResourceName("bookmark-outline", false, true));
        assertEquals("ic_gold_heart",
                LocketBrandIcons.resolveVectorResourceName("bookmark-filled", true, false));
    }
}
