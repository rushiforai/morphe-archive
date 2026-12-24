/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.extras;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import app.zaxor.extension.zalo.call.CallRecordingIndex;
import app.zaxor.extension.zalo.call.RecordingCodecs;
import app.zaxor.extension.zalo.call.VideoCallBeautyFilter;
import app.zaxor.extension.zalo.chat.ChatExporter;
import app.zaxor.extension.zalo.chat.StealthUnreadDigest;
import app.zaxor.extension.zalo.chat.ZaloSlashSnippets;
import app.zaxor.extension.zalo.media.ZaloPrivacyMosaicStudio;
import app.zaxor.extension.zalo.messages.InboxFilter;
import app.zaxor.extension.zalo.messages.NotificationRules;
import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

/**
 * Pure-JVM unit tests for Zalo Ultimate Wave (Goldmine 2):
 * 1. Bulk Chat Media Downloader validator & MIME mapping
 * 2. Muted-Group Keyword Radar (Vietnamese diacritic-insensitive matching + JSON round-trip)
 * 3. Quick Reply Slash Snippets (token detection, matching, dynamic variables, JSON & backup)
 * 4. Call Recording Notes & Log CSV Exporter (UTF-8 BOM, RFC-4180 quoting, formula neutralization)
 */
public class ZaloUltimateWaveTest {

    @Test
    public void bulkMediaValidatorAllowsMediaDocsAndRejectsTraversal() {
        assertEquals("jpg", ChatExporter.resolveSafeBulkMediaExtension("/storage/emulated/0/Zalo/pic.JPG"));
        assertEquals("mp4", ChatExporter.resolveSafeBulkMediaExtension("/data/user/0/com.zing.zalo/files/v.mp4"));
        assertEquals("pdf", ChatExporter.resolveSafeBulkMediaExtension("/sdcard/Zalo/report.pdf"));
        assertEquals("m4a", ChatExporter.resolveSafeBulkMediaExtension("/sdcard/Zalo/voice.m4a"));
        assertNull(ChatExporter.resolveSafeBulkMediaExtension("/sdcard/Zalo/../secret.jpg"));
        assertNull(ChatExporter.resolveSafeBulkMediaExtension("/sdcard/Zalo/malware.exe"));
        assertNull(ChatExporter.resolveSafeBulkMediaExtension(""));
        assertNull(ChatExporter.resolveSafeBulkMediaExtension(null));

        assertEquals("image/jpeg", ChatExporter.mimeForBulkExtension("jpg"));
        assertEquals("video/mp4", ChatExporter.mimeForBulkExtension("mp4"));
        assertEquals("application/pdf", ChatExporter.mimeForBulkExtension("pdf"));
        assertEquals("application/octet-stream", ChatExporter.mimeForBulkExtension("docx"));
    }

    @Test
    public void keywordRadarMatchesVietnameseDiacriticsAndRoundTripsJson() {
        NotificationRules.RuleSet rules = new NotificationRules.RuleSet(
            Collections.singletonList("quảng cáo"),
            Collections.emptyList(),
            Collections.emptyList(),
            Collections.emptyList(),
            Arrays.asList("Lương", "Họp gấp", "STK")
        );
        assertEquals("Lương", NotificationRules.matchRadarKeyword("Nhóm Công Ty", "Tháng này chuyển luong sớm nhé", rules));
        assertEquals("Họp gấp", NotificationRules.matchRadarKeyword("Sếp", "Mọi người vào hop gap lúc 3h", rules));
        assertEquals("STK", NotificationRules.matchRadarKeyword("Kế toán", "Nhắn stk để chị chuyển tiền", rules));
        assertNull(NotificationRules.matchRadarKeyword("Nhóm Bạn Bè", "Tối nay đi ăn phở không?", rules));

        String json = NotificationRules.toJson(rules);
        NotificationRules.RuleSet restored = NotificationRules.fromJson(json);
        assertEquals(3, restored.radarKeywords.size());
        assertEquals("Lương", restored.radarKeywords.get(0));
        assertEquals(4, restored.totalCount());
    }

    @Test
    public void slashSnippetsDetectMatchExpandAndPersist() {
        // Fast-path detector ignores normal text and URLs
        assertNull(ZaloSlashSnippets.detectSlashQuery("hello world", 11));
        assertNull(ZaloSlashSnippets.detectSlashQuery("https://example.com/stk", 23));

        ZaloSlashSnippets.ActiveToken tok1 = ZaloSlashSnippets.detectSlashQuery("/st", 3);
        assertNotNull(tok1);
        assertEquals(0, tok1.start);
        assertEquals(3, tok1.end);
        assertEquals("st", tok1.query);

        ZaloSlashSnippets.ActiveToken tok2 = ZaloSlashSnippets.detectSlashQuery("Gửi bạn /baogia", 15);
        assertNotNull(tok2);
        assertEquals(8, tok2.start);
        assertEquals(15, tok2.end);
        assertEquals("baogia", tok2.query);

        List<ZaloSlashSnippets.Snippet> defs = ZaloSlashSnippets.defaults(true);
        List<ZaloSlashSnippets.Snippet> hits = ZaloSlashSnippets.matchSnippets(defs, "st", 6);
        assertEquals(1, hits.size());
        assertEquals("stk", hits.get(0).trigger);

        // 2026-12-13 09:30:00 UTC+7 = 2026-12-13 02:30:00 UTC (Sunday)
        long epochMs = 1797129000000L;
        TimeZone vnTz = TimeZone.getTimeZone("GMT+7");
        String expanded = ZaloSlashSnippets.expandVariables(
            "Báo giá {ngay} lúc {gio} ({thu}) năm {nam}", epochMs, vnTz, true);
        assertEquals("Báo giá 13/12/2026 lúc 09:30 (Chủ nhật) năm 2026", expanded);

        // JSON round-trip & SettingsBackup portability
        String json = ZaloSlashSnippets.toJson(defs);
        List<ZaloSlashSnippets.Snippet> parsed = ZaloSlashSnippets.fromJson(json);
        assertEquals(defs.size(), parsed.size());
        assertEquals("stk", parsed.get(0).trigger);
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.SLASH_SNIPPETS_ENABLED));
        assertTrue(SettingsBackup.isBackupableKey(ZaxorPrefs.SLASH_SNIPPETS_JSON));
    }

    @Test
    public void callRecordingCsvExportIncludesBomAndNeutralizesFormulas() {
        TimeZone vnTz = TimeZone.getTimeZone("GMT+7");
        long epochMs = 1797129000000L;
        List<CallRecordingIndex.ExportRow> rows = Arrays.asList(
            new CallRecordingIndex.ExportRow(
                epochMs, "Nguyễn Văn A", CallRecordingIndex.DIRECTION_INCOMING, 95_000L,
                CallRecordingIndex.TAG_CLIENT, "Chốt đơn, giao chiều nay", "Nguyen_in_20261213_093000.m4a"),
            new CallRecordingIndex.ExportRow(
                epochMs, "=HYPERLINK(\"bad\")", CallRecordingIndex.DIRECTION_OUTGOING, 12_000L,
                CallRecordingIndex.TAG_WORK, "+SUM(1,2)", "Work_out_20261213_093000.m4a")
        );
        String csv = CallRecordingIndex.exportCallLogCsv(rows, true, vnTz);
        assertTrue("Must start with UTF-8 BOM for Excel VN", csv.startsWith("\uFEFF"));
        assertTrue(csv.contains("Ngày,Giờ,Liên hệ,Chiều cuộc gọi"));
        assertTrue(csv.contains("Nguyễn Văn A,Cuộc gọi đến,95,Khách hàng,\"Chốt đơn, giao chiều nay\""));
        // Formula injection neutralized with leading apostrophe
        assertTrue(csv.contains("\"'=HYPERLINK(\"\"bad\"\")\""));
        assertTrue(csv.contains("\"'+SUM(1,2)\""));
        assertFalse(csv.contains(",=HYPERLINK"));
    }

    @Test
    public void videoCallBeautyTikTokStudioPresetAndShaderAreValid() {
        VideoCallBeautyFilter.Config cfg = VideoCallBeautyFilter.Config.forPreset(
            true, true, VideoCallBeautyFilter.PRESET_TIKTOK_STUDIO);
        assertEquals(VideoCallBeautyFilter.PRESET_TIKTOK_STUDIO, cfg.matchingPreset());
        assertEquals("TikTok Studio", VideoCallBeautyFilter.presetName(VideoCallBeautyFilter.PRESET_TIKTOK_STUDIO, true));
        assertTrue(cfg.smoothPct >= 90);
        String rewritten = VideoCallBeautyFilter.rewriteFragmentShader(
            "#extension GL_OES_EGL_image_external : require\n"
            + "precision mediump float;\n"
            + "varying vec2 interp_tc;\n"
            + "uniform samplerExternalOES oes_tex;\n"
            + "void main() { gl_FragColor = texture2D(oes_tex, interp_tc); }\n");
        assertTrue(rewritten.contains("shadowLift"));
        assertTrue(rewritten.contains("centerW"));
    }

    @Test
    public void inboxFilterBidirectionalSwipeBlocksDockUntilTrueBoundary() {
        List<InboxFilter.TabSlot> tabs = InboxFilter.buildTabOrder(
            false, Collections.emptyList(), InboxFilter.allToggleableModes());
        assertTrue(tabs.size() >= 6);
        // On ALL (index 0): swiping left (+1 -> next tab) must NOT hand off to dock; swiping right (-1) hits boundary -> hand off.
        assertFalse(InboxFilter.shouldAllowDockHandoff(tabs, InboxFilter.Mode.ALL, null, 1));
        assertTrue(InboxFilter.shouldAllowDockHandoff(tabs, InboxFilter.Mode.ALL, null, -1));
        // On middle tab (GROUPS): BOTH left (+1) AND right (-1) swipes must stay inside classifier tabs!
        assertFalse(InboxFilter.shouldAllowDockHandoff(tabs, InboxFilter.Mode.GROUPS, null, 1));
        assertFalse(InboxFilter.shouldAllowDockHandoff(tabs, InboxFilter.Mode.GROUPS, null, -1));
        // On last tab (OA): swiping right (-1 -> previous tab) stays inside classifier; swiping left (+1) hands off to dock.
        assertFalse(InboxFilter.shouldAllowDockHandoff(tabs, InboxFilter.Mode.OA, null, -1));
        assertTrue(InboxFilter.shouldAllowDockHandoff(tabs, InboxFilter.Mode.OA, null, 1));
    }

    @Test
    public void stealthUnreadDigestAndAntiScamWatermarkPresetsWork() {
        List<StealthUnreadDigest.UnreadEntry> deduped = StealthUnreadDigest.sanitizeSnapshot(Arrays.asList(
            new StealthUnreadDigest.UnreadEntry("100", "Sếp", false, false),
            new StealthUnreadDigest.UnreadEntry("100", "Sếp (dup)", false, false),
            new StealthUnreadDigest.UnreadEntry("group_9", "Team Dev", true, false),
            new StealthUnreadDigest.UnreadEntry("", "Ignored", false, false)
        ));
        assertEquals(2, deduped.size());
        String summary = StealthUnreadDigest.formatDigestText(deduped, true);
        assertTrue(summary.contains("2 hội thoại"));
        assertTrue(summary.contains("1. Sếp"));
        assertTrue(summary.contains("2. [Nhóm] Team Dev"));

        String[] presetsVi = ZaloPrivacyMosaicStudio.purposePresets(true);
        assertEquals(4, presetsVi.length);
        Instant instant = Instant.parse("2026-12-13T02:30:00Z");
        // The watermark uses the device's local date, regardless of the preset language.
        String localDate = instant.atZone(ZoneId.systemDefault()).toLocalDate()
            .format(DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.US));
        String stamp = ZaloPrivacyMosaicStudio.formatCccdStamp(presetsVi[1], true, instant.toEpochMilli());
        assertTrue(presetsVi[1].contains("NGÂN HÀNG"));
        assertEquals(presetsVi[1] + " • " + localDate, stamp);
    }

    @Test
    public void callVideoRecordingSupports1080p2k4k60fpsAndAutoMax() {
        assertEquals(7, RecordingCodecs.MAX_VIDEO_LEVEL);
        assertEquals(7, RecordingCodecs.LEVEL_AUTO_MAX);
        assertEquals(8_000_000, RecordingCodecs.videoBitRate(3, RecordingCodecs.AVC));
        assertEquals(12_000_000, RecordingCodecs.videoBitRate(4, RecordingCodecs.AVC));
        assertEquals(18_000_000, RecordingCodecs.videoBitRate(5, RecordingCodecs.AVC));
        assertEquals(28_000_000, RecordingCodecs.videoBitRate(6, RecordingCodecs.AVC));
        assertEquals(18_000_000, RecordingCodecs.videoBitRate(6, RecordingCodecs.HEVC));

        long gb = 1024L * 1024L * 1024L;
        assertEquals(6, RecordingCodecs.pickAutoMaxLevel(12L * gb, 6)); // Flagship -> 4K60
        assertEquals(5, RecordingCodecs.pickAutoMaxLevel(8L * gb, 6));  // 8GB -> 2K60
        assertEquals(4, RecordingCodecs.pickAutoMaxLevel(6L * gb, 6));  // 6GB -> 1080p60
        assertEquals(3, RecordingCodecs.pickAutoMaxLevel(4L * gb, 6));  // 4GB -> 1080p30
        assertEquals(1, RecordingCodecs.pickAutoMaxLevel(2L * gb, 6));  // 2GB weak phone -> 720p20
        assertEquals(2, RecordingCodecs.pickAutoMaxLevel(12L * gb, 2)); // Capped by encoder

        int[][] chain = RecordingCodecs.fallbackChainForLevel(6);
        assertEquals(2160, chain[0][0]);
        assertEquals(60, chain[0][2]);
        assertEquals(2160, chain[1][0]);
        assertEquals(30, chain[1][2]); // Steps down 4K60 -> 4K30 before 2K60
        assertEquals(480, chain[chain.length - 1][0]);
    }
}
