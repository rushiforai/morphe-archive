/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

public class CallRecordingIndexTest {

    private static final TimeZone ICT = TimeZone.getTimeZone("GMT+7");

    @Test
    public void classifiesAll24HoursIntoExactTimeSlots() {
        for (int h = 0; h < 5; h++) {
            assertEquals("hour " + h, CallRecordingIndex.SLOT_NIGHT, CallRecordingIndex.classifyTimeSlot(h));
        }
        for (int h = 5; h < 12; h++) {
            assertEquals("hour " + h, CallRecordingIndex.SLOT_MORNING, CallRecordingIndex.classifyTimeSlot(h));
        }
        for (int h = 12; h < 14; h++) {
            assertEquals("hour " + h, CallRecordingIndex.SLOT_NOON, CallRecordingIndex.classifyTimeSlot(h));
        }
        for (int h = 14; h < 18; h++) {
            assertEquals("hour " + h, CallRecordingIndex.SLOT_AFTERNOON, CallRecordingIndex.classifyTimeSlot(h));
        }
        for (int h = 18; h < 22; h++) {
            assertEquals("hour " + h, CallRecordingIndex.SLOT_EVENING, CallRecordingIndex.classifyTimeSlot(h));
        }
        for (int h = 22; h < 24; h++) {
            assertEquals("hour " + h, CallRecordingIndex.SLOT_NIGHT, CallRecordingIndex.classifyTimeSlot(h));
        }
        assertEquals("Sáng (05–12h)", CallRecordingIndex.timeSlotLabel(CallRecordingIndex.SLOT_MORNING, true, true));
        assertEquals("Đêm", CallRecordingIndex.timeSlotLabel(CallRecordingIndex.SLOT_NIGHT, true, false));
        assertEquals("Evening", CallRecordingIndex.timeSlotLabel(CallRecordingIndex.SLOT_EVENING, false, false));
    }

    @Test
    public void parsesCanonicalOneToOneAndGroupRecordingFilenames() {
        CallRecordingIndex.ParsedFilename incoming =
            CallRecordingIndex.parseFilename("Nguyen_Van_An_in_20261211_083015.m4a", ICT);
        assertNotNull(incoming);
        assertEquals("Nguyen_Van_An", incoming.peerSlug);
        assertEquals("Nguyen Van An", incoming.peerDisplay);
        assertEquals("nguyen van an", incoming.peerNormalized);
        assertFalse(incoming.group);
        assertEquals(CallRecordingIndex.DIRECTION_INCOMING, incoming.direction);
        assertFalse(incoming.video);
        assertEquals(CallRecordingIndex.SLOT_MORNING, CallRecordingIndex.timeSlotOf(incoming.timestampMs, ICT));

        CallRecordingIndex.ParsedFilename outgoingVideo =
            CallRecordingIndex.parseFilename("Phòng_Kinh_Doanh_group_out_20261211_222305_2.mp4", ICT);
        assertNotNull(outgoingVideo);
        assertEquals("phong kinh doanh", outgoingVideo.peerNormalized);
        assertTrue(outgoingVideo.group);
        assertEquals(CallRecordingIndex.DIRECTION_OUTGOING, outgoingVideo.direction);
        assertTrue(outgoingVideo.video);
        assertEquals(CallRecordingIndex.SLOT_NIGHT, CallRecordingIndex.timeSlotOf(outgoingVideo.timestampMs, ICT));

        assertNull(CallRecordingIndex.parseFilename("random_voice_note.m4a", ICT));
    }

    @Test
    public void matchesConversationByAuthoritativeConvIdAndStrictLegacyName() {
        // Authoritative convId wins even when contact was later renamed
        assertTrue(CallRecordingIndex.matchesConversation(
            "123456", "Tên Mới", "123456", "Tên Cũ", "Ten_Cu_in_20261211_101500.m4a"));
        // Different authoritative convId must NEVER collide even with identical names
        assertFalse(CallRecordingIndex.matchesConversation(
            "123456", "Nguyễn Văn An", "999999", "Nguyễn Văn An", "Nguyen_Van_An_out_20261211_101500.m4a"));

        // Legacy disk recording (empty itemConvId) matches by diacritic-insensitive normalized name
        assertTrue(CallRecordingIndex.matchesConversation(
            "123456", "Nguyễn Văn Đạt", "", "", "Nguyen_Van_Dat_out_20261211_151904.m4a"));
        assertTrue(CallRecordingIndex.matchesConversation(
            "123456", "Nguyễn Văn Đạt", "", "", "Nguyễn_Văn_Đạt_in_20261211_191200.ogg"));

        // Strict equality prevents substring false positives ("An" must NOT match "Anh Kiệt")
        assertFalse(CallRecordingIndex.matchesConversation(
            "123456", "An", "", "", "Anh_Kiet_in_20261211_151904.m4a"));
        // Generic unnamed fallback "call" must never attach to random contacts
        assertFalse(CallRecordingIndex.matchesConversation(
            "123456", "Call", "", "", "call_in_20261211_151904.m4a"));
    }

    @Test
    public void filtersByDirectionTimeSlotAndDiacriticInsensitiveQuery() {
        Calendar cal = Calendar.getInstance(ICT);
        cal.set(2026, Calendar.DECEMBER, 11, 22, 23, 0);
        long nightTs = cal.getTimeInMillis();

        assertTrue(CallRecordingIndex.matchesFilters(
            CallRecordingIndex.DIRECTION_INCOMING, nightTs,
            "Lan_Anh_in_20261211_222300.m4a", "Lan Anh",
            CallRecordingIndex.DIRECTION_INCOMING, CallRecordingIndex.SLOT_NIGHT, "lan anh", ICT));

        assertFalse(CallRecordingIndex.matchesFilters(
            CallRecordingIndex.DIRECTION_INCOMING, nightTs,
            "Lan_Anh_in_20261211_222300.m4a", "Lan Anh",
            CallRecordingIndex.DIRECTION_OUTGOING, CallRecordingIndex.SLOT_NIGHT, "", ICT));

        assertFalse(CallRecordingIndex.matchesFilters(
            CallRecordingIndex.DIRECTION_INCOMING, nightTs,
            "Lan_Anh_in_20261211_222300.m4a", "Lan Anh",
            CallRecordingIndex.DIRECTION_ALL, CallRecordingIndex.SLOT_MORNING, "", ICT));
    }

    @Test
    public void serializesAndParsesIndexEntriesCleanly() {
        CallRecordingIndex.Entry e1 = new CallRecordingIndex.Entry(
            "777001", "Trần Minh", "Tran_Minh_in_20261211_091500.m4a",
            "content://media/external/audio/media/42", "",
            false, false, false, 1796955300000L, 95_000L, 512_000L);
        CallRecordingIndex.Entry e2 = new CallRecordingIndex.Entry(
            "777001", "Trần Minh", "Tran_Minh_out_20261211_204500.mp4",
            "content://media/external/video/media/88", "",
            true, false, true, 1796996700000L, 210_000L, 8_400_000L);

        String json = CallRecordingIndex.serializeList(Arrays.asList(e1, e2));
        List<CallRecordingIndex.Entry> parsed = CallRecordingIndex.parseList(json);
        assertEquals(2, parsed.size());
        assertEquals("777001", parsed.get(0).convId);
        assertEquals("Trần Minh", parsed.get(0).peerName);
        assertFalse(parsed.get(0).outgoing);
        assertEquals(CallRecordingIndex.DIRECTION_INCOMING, parsed.get(0).direction());
        assertEquals(95_000L, parsed.get(0).durationMs);
        assertTrue(parsed.get(1).outgoing);
        assertTrue(parsed.get(1).video);
        assertEquals(CallRecordingIndex.DIRECTION_OUTGOING, parsed.get(1).direction());

        // Malformed JSON degrades safely to empty list
        assertTrue(CallRecordingIndex.parseList("{corrupt").isEmpty());
    }

    @Test
    public void tagsNotesPlaybackSpeedAndGroupConvIdWorkCleanly() {
        // Playback speed cycle & clamping
        assertEquals(125, CallRecordingIndex.nextPlaybackSpeedPct(100));
        assertEquals(150, CallRecordingIndex.nextPlaybackSpeedPct(125));
        assertEquals(200, CallRecordingIndex.nextPlaybackSpeedPct(150));
        assertEquals(100, CallRecordingIndex.nextPlaybackSpeedPct(200));
        assertEquals(100, CallRecordingIndex.sanitizePlaybackSpeedPct(999));
        assertEquals("1.25x", CallRecordingIndex.formatSpeedPct(125));
        assertEquals("2x", CallRecordingIndex.formatSpeedPct(200));

        // Tag allowlist & localization
        assertEquals(CallRecordingIndex.TAG_IMPORTANT, CallRecordingIndex.normalizeTag(" Important "));
        assertEquals("", CallRecordingIndex.normalizeTag("injected_bad_tag"));
        assertTrue(CallRecordingIndex.tagLabel(CallRecordingIndex.TAG_WORK, true).contains("Công việc"));
        assertEquals("Client", CallRecordingIndex.tagLabel(CallRecordingIndex.TAG_CLIENT, false));

        // Entry with tag & note round-trips through JSON and matches tag/note filters
        CallRecordingIndex.Entry tagged = new CallRecordingIndex.Entry(
            "group_42001", "Nhóm Kinh Doanh", "Nhom_Kinh_Doanh_group_in_20261211_150000.m4a",
            "", "", false, true, false, 1796976000000L, 180_000L, 900_000L,
            CallRecordingIndex.TAG_CLIENT, "Chốt hợp đồng quý 4 với khách VIP");
        List<CallRecordingIndex.Entry> roundTripped = CallRecordingIndex.parseList(
            CallRecordingIndex.serializeList(Arrays.asList(tagged)));
        assertEquals(1, roundTripped.size());
        assertEquals(CallRecordingIndex.TAG_CLIENT, roundTripped.get(0).tag);
        assertEquals("Chốt hợp đồng quý 4 với khách VIP", roundTripped.get(0).note);

        // Filter by tag & diacritic-insensitive note search
        assertTrue(CallRecordingIndex.matchesFilters(
            CallRecordingIndex.DIRECTION_INCOMING, tagged.timestampMs, tagged.fileName, tagged.peerName,
            tagged.tag, tagged.note, CallRecordingIndex.DIRECTION_ALL, CallRecordingIndex.SLOT_ALL,
            CallRecordingIndex.TAG_CLIENT, "hop dong quy 4", ICT));
        assertFalse(CallRecordingIndex.matchesFilters(
            CallRecordingIndex.DIRECTION_INCOMING, tagged.timestampMs, tagged.fileName, tagged.peerName,
            tagged.tag, tagged.note, CallRecordingIndex.DIRECTION_ALL, CallRecordingIndex.SLOT_ALL,
            CallRecordingIndex.TAG_FAMILY, "", ICT));

        // Authoritative GroupCallRecorder group convId formatter
        assertEquals("group_42001", GroupCallRecorder.formatGroupConvId(42001));
        assertEquals("group_999888", GroupCallRecorder.formatGroupConvId("999888"));
        assertEquals("group_777", GroupCallRecorder.formatGroupConvId("group_777"));
        assertEquals("", GroupCallRecorder.formatGroupConvId(0));
        assertEquals("", GroupCallRecorder.formatGroupConvId(null));
    }

    @Test
    public void recordingLibraryItemDerivesDirectionAndTimestampFromFilename() {
        RecordingLibrary.Item item = new RecordingLibrary.Item(
            null, null, "Le_Hoang_out_20261211_131530.m4a", 1000L, 45_000L, 240_000L, false);
        assertEquals(CallRecordingIndex.DIRECTION_OUTGOING, item.direction);
        assertEquals("Le Hoang", item.peerName);
        assertFalse(item.group);
        assertTrue("Parsed call timestamp should supersede fallback dateAddedMs", item.effectiveTimestampMs() > 1000L);
    }

    @Test
    public void formatsNaturalChatTimelineDurationsAndDeterministicWaveform() {
        assertEquals("0 phút 08 giây", RecordingLibrary.formatNaturalDuration(8_000L, true));
        assertEquals("1 phút 05 giây", RecordingLibrary.formatNaturalDuration(65_000L, true));
        assertEquals("1 giờ 01 phút 05 giây", RecordingLibrary.formatNaturalDuration(3_665_000L, true));
        assertEquals("0m 08s", RecordingLibrary.formatNaturalDuration(8_000L, false));
        assertEquals("1m 05s", RecordingLibrary.formatNaturalDuration(65_000L, false));
        assertEquals("1h 01m 05s", RecordingLibrary.formatNaturalDuration(3_665_000L, false));

        float[] waveA1 = CallWaveformView.computeEnvelope("rec_a_001.m4a", CallWaveformView.DEFAULT_BAR_COUNT);
        float[] waveA2 = CallWaveformView.computeEnvelope("rec_a_001.m4a", CallWaveformView.DEFAULT_BAR_COUNT);
        float[] waveB = CallWaveformView.computeEnvelope("rec_b_002.m4a", CallWaveformView.DEFAULT_BAR_COUNT);
        assertEquals(28, waveA1.length);
        assertEquals(28, waveB.length);
        boolean anyDiff = false;
        for (int i = 0; i < 28; i++) {
            assertEquals("Same seed must produce identical waveform bars", waveA1[i], waveA2[i], 0.0001f);
            assertTrue("Amplitude must stay within [0.15, 1.0]", waveA1[i] >= 0.15f && waveA1[i] <= 1.0f);
            if (Math.abs(waveA1[i] - waveB[i]) > 0.01f) anyDiff = true;
        }
        assertTrue("Distinct recordings should produce distinct waveform profiles", anyDiff);
    }
}
