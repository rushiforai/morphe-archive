package app.zaxor.extension.messenger;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MessengerExtensionTest {

    @Before
    public void setUp() {
        MessengerSettings.clearTestState();
        MessengerMessageLog.clearTestState();
        MessengerQuicksnapHelpers.clearTestState();
        MessengerPrivacyAndContactsHelpers.clearTestState();
        MessengerInboxAndChatHelpers.clearTestState();
        MessengerMediaAndMenusHelpers.clearTestState();
        MessengerAppearanceWave3Helpers.clearTestState();
    }

    @Test
    public void i18nFoldHandlesVietnameseDiacriticsAndDStroke() {
        assertEquals("an trang thai da xem", MessengerI18n.fold("Ẩn trạng thái đã xem"));
        assertEquals("chan quang cao & doi ten", MessengerI18n.fold("Chặn quảng cáo & Đổi tên"));
        assertEquals("", MessengerI18n.fold(null));
    }

    @Test
    public void masterPauseDisablesAllActiveFeaturesCleanly() {
        MessengerSettings.markApplied(MessengerPatchFeature.HIDE_READ_RECEIPTS.id);
        MessengerSettings.markApplied(MessengerPatchFeature.HIDE_TYPING_INDICATOR.id);

        assertTrue(MessengerRuntime.shouldHideReadReceipts());
        assertTrue(MessengerRuntime.shouldHideTyping());
        assertFalse(MessengerRuntime.outgoingTyping(true));

        MessengerSettings.setPaused(true);
        assertFalse(MessengerRuntime.shouldHideReadReceipts());
        assertFalse(MessengerRuntime.shouldHideTyping());
        assertTrue(MessengerRuntime.outgoingTyping(true));

        MessengerSettings.setPaused(false);
        assertTrue(MessengerRuntime.shouldHideReadReceipts());
    }

    @Test
    public void allowScreenshotsAndSecureChatConflictGuardIsMutuallyExclusive() {
        MessengerSettings.markApplied(MessengerPatchFeature.ALLOW_SCREENSHOTS.id);
        MessengerSettings.markApplied(MessengerPatchFeature.SECURE_CHAT.id);

        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.ALLOW_SCREENSHOTS));
        assertFalse(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.SECURE_CHAT));
        assertTrue(MessengerRuntime.shouldAllowScreenshots());
        assertEquals(0, MessengerRuntime.filterWindowFlags(0x2000));

        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SECURE_CHAT, true);
        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.SECURE_CHAT));
        assertFalse(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.ALLOW_SCREENSHOTS));
        assertFalse(MessengerRuntime.shouldAllowScreenshots());
        assertEquals(0x2000, MessengerRuntime.filterWindowFlags(0x2000));

        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.ALLOW_SCREENSHOTS, true);
        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.ALLOW_SCREENSHOTS));
        assertFalse(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.SECURE_CHAT));
    }

    @Test
    public void jsonExportAndImportRoundTripsAndRejectsInvalidSchema() {
        MessengerSettings.setLanguage("vi");
        MessengerSettings.setNoteCharLimit(500);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.APPEAR_OFFLINE, true);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.HIDE_STORIES_TRAY, true);

        String exported = MessengerSettings.exportJson();
        assertTrue(exported.contains("zaxor-messenger-settings"));
        assertTrue(exported.contains("\"msg_appear_offline\": true"));

        MessengerSettings.resetAllToDefaults();
        assertFalse(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.APPEAR_OFFLINE));
        assertEquals(250, MessengerSettings.getNoteCharLimit());

        int count = MessengerSettings.importJson(exported);
        assertTrue(count > 10);
        assertEquals("vi", MessengerSettings.getLanguage());
        assertEquals(500, MessengerSettings.getNoteCharLimit());
        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.APPEAR_OFFLINE));
        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.HIDE_STORIES_TRAY));

        assertEquals(-1, MessengerSettings.importJson("{bad json"));
        assertEquals(-1, MessengerSettings.importJson("{\"schema\":\"wrong\",\"version\":1,\"settings\":{}}"));

        // Verify key-first type safety: boolean values on string/int keys must NOT corrupt prefs
        MessengerSettings.setLanguage("en");
        MessengerSettings.setNoteCharLimit(250);
        int badTypeApplied = MessengerSettings.importJson(
                "{\"schema\":\"zaxor-messenger-settings\",\"version\":1,\"settings\":{\"msg_language\":true,\"msg_note_char_limit\":false,\"msg_appear_offline\":true}}");
        assertEquals(1, badTypeApplied);
        assertEquals("en", MessengerSettings.getLanguage());
        assertEquals(250, MessengerSettings.getNoteCharLimit());
        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.APPEAR_OFFLINE));

        // Verify oversized payload (>64KB) is rejected
        StringBuilder huge = new StringBuilder(70_000);
        huge.append("{\"schema\":\"zaxor-messenger-settings\",\"version\":1,\"settings\":{\"pad\":\"");
        for (int i = 0; i < 66_000; i++) huge.append('a');
        huge.append("\"}}");
        assertEquals(-1, MessengerSettings.importJson(huge.toString()));
    }

    @Test
    public void messageLogCapturesIncomingAndFlagsUnsentMessages() {
        MessengerSettings.markApplied(MessengerPatchFeature.MESSAGE_LOG.id);
        MessengerSettings.markApplied(MessengerPatchFeature.KEEP_UNSENT_MESSAGES.id);

        MessengerMessageLog.stageMessageId("mid.1001");
        MessengerMessageLog.recordIncoming("ONE_TO_ONE:42", "Xin chào Đại Ca Tú");
        MessengerMessageLog.recordUnsent("mid.1001");

        assertTrue(MessengerMessageLog.isUnsent("mid.1001"));
        List<MessengerMessageLog.Entry> hits = MessengerMessageLog.snapshotNewestFirst("dai ca");
        assertEquals(1, hits.size());
        assertTrue(hits.get(0).unsent);
        assertEquals("Xin chào Đại Ca Tú", hits.get(0).text);
    }

    @Test
    public void mediaVideoPassthroughRespects25MbCapAndToggle() {
        MessengerSettings.markApplied(MessengerPatchFeature.ORIGINAL_VIDEO_PASSTHROUGH.id);
        assertEquals(-1, MessengerMediaHelpers.videoPassthrough(1, 18_000_000L));
        assertEquals(1, MessengerMediaHelpers.videoPassthrough(1, 30_000_000L));

        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.ORIGINAL_VIDEO_PASSTHROUGH, false);
        assertEquals(1, MessengerMediaHelpers.videoPassthrough(1, 18_000_000L));
    }

    @Test
    public void mqttTopicFilterAndMetaAiPrefixOverrideWorkCorrectly() {
        MessengerSettings.markApplied(MessengerPatchFeature.STOP_MQTT_TELEMETRY.id);
        assertTrue(MessengerRuntime.shouldDropMqttTopic("/mqtt_health_stats"));
        assertTrue(MessengerRuntime.shouldDropMqttTopic("/t_rtc_log"));
        assertTrue(MessengerRuntime.shouldDropMqttTopic("/fbns_exp_logging"));
        assertFalse(MessengerRuntime.shouldDropMqttTopic("/t_ms"));
        assertFalse(MessengerRuntime.mqttHealthKeepalive(true));

        MessengerSettings.markApplied(MessengerPatchFeature.REMOVE_META_AI.id);
        MessengerRuntime.setMetaAiFlagPrefix("3632419");
        assertFalse(MessengerRuntime.overrideMetaAiFlag(363241900123456L, true));
        assertTrue(MessengerRuntime.overrideMetaAiFlag(999999900123456L, true));

        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.REMOVE_META_AI, false);
        assertTrue(MessengerRuntime.overrideMetaAiFlag(363241900123456L, true));
    }

    @Test
    public void deliveryReceiptsAndOpenChatSoundHonorToggleAndMasterPause() {
        MessengerSettings.markApplied(MessengerPatchFeature.HIDE_DELIVERY_RECEIPTS.id);
        MessengerSettings.markApplied(MessengerPatchFeature.OPEN_CHAT_SOUND.id);

        assertFalse(MessengerRuntime.shouldHideDeliveryReceipts());
        assertFalse(MessengerRuntime.shouldPlayOpenChatSound(true));

        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.HIDE_DELIVERY_RECEIPTS, true);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.OPEN_CHAT_SOUND, true);
        assertTrue(MessengerRuntime.shouldHideDeliveryReceipts());
        assertTrue(MessengerRuntime.shouldPlayOpenChatSound(true));
        assertFalse(MessengerRuntime.shouldPlayOpenChatSound(false));

        MessengerSettings.setPaused(true);
        assertFalse(MessengerRuntime.shouldHideDeliveryReceipts());
        assertFalse(MessengerRuntime.shouldPlayOpenChatSound(true));
    }

    // ── Synthetic test fixtures mirroring Meta Quicksnap models ─────────────

    private enum FakeMediaType { IMAGE, VIDEO }

    @SuppressWarnings("unused")
    private static final class FakeMsgrQuicksnapMedia {
        FakeMediaType A02;
        String A06 = "1234567890"; // numeric media ID (must NOT be treated as URL)
        String A08 = "https://scontent.xx.fbcdn.net/s240x240/preview_small.jpg"; // non-100x100 thumbnail
        String A0A = "https://scontent.xx.fbcdn.net/full_photo.jpg";
        String A0B;

        FakeMsgrQuicksnapMedia(FakeMediaType type, String videoUrl) {
            this.A02 = type;
            this.A0B = videoUrl;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeStateFlow {
        Object value;
        FakeStateFlow(Object value) { this.value = value; }
        public Object getValue() { return value; }
    }

    @SuppressWarnings("unused")
    private static final class FakeUiState {
        boolean A0C;
        FakeUiState(boolean isSearchMode) { this.A0C = isSearchMode; }
    }

    @SuppressWarnings("unused")
    private static final class FakeFriendRow {
        final Integer A00 = 0;
        final String A01;
        final String A02;
        final String A03 = null;
        final boolean A04 = false;
        final boolean A05 = false;
        boolean A06;
        final boolean A07 = false;

        FakeFriendRow(String id, String name, boolean selected) {
            this.A01 = id;
            this.A02 = name;
            this.A06 = selected;
        }
    }

    @SuppressWarnings("unused")
    private static final class FakeHeaderRow {
        final String title = "Suggested";
    }

    @SuppressWarnings("unused")
    private static final class FakeToggleFn3 {
        final java.util.List<String> events = new java.util.ArrayList<>();

        public Object invoke(Object row, Object selected, Object fromSearch) {
            FakeFriendRow r = (FakeFriendRow) row;
            r.A06 = Boolean.TRUE.equals(selected);
            events.add(r.A01 + ":" + r.A06 + ":" + fromSearch);
            return null;
        }
    }

    @Test
    public void quicksnapFeatureGatesAndAutoSaveSettingWorkAndRoundTrip() {
        MessengerSettings.markApplied(MessengerPatchFeature.QUICKSNAP_VIEWONCE_REPLAY.id);
        MessengerSettings.markApplied(MessengerPatchFeature.SAVE_QUICKSNAP_VIEWONCE.id);
        MessengerSettings.markApplied(MessengerPatchFeature.QUICKSNAP_SELECT_ALL.id);

        assertTrue(MessengerQuicksnapHelpers.shouldKeepQuicksnapAndViewOnce());
        assertTrue(MessengerQuicksnapHelpers.shouldSaveQuicksnapAndViewOnce());
        assertTrue(MessengerQuicksnapHelpers.shouldShowQuicksnapSelectAll());
        assertFalse(MessengerSettings.isQuicksnapAutoSaveEnabled());

        MessengerSettings.setQuicksnapAutoSaveEnabled(true);
        String json = MessengerSettings.exportJson();
        assertTrue(json.contains("\"msg_quicksnap_autosave\": true"));

        MessengerSettings.resetAllToDefaults();
        assertFalse(MessengerSettings.isQuicksnapAutoSaveEnabled());
        assertTrue(MessengerSettings.importJson(json) > 10);
        assertTrue(MessengerSettings.isQuicksnapAutoSaveEnabled());

        MessengerSettings.setPaused(true);
        assertFalse(MessengerQuicksnapHelpers.shouldKeepQuicksnapAndViewOnce());
        assertFalse(MessengerQuicksnapHelpers.shouldSaveQuicksnapAndViewOnce());
        assertFalse(MessengerQuicksnapHelpers.shouldShowQuicksnapSelectAll());
    }

    @Test
    public void quicksnapMediaResolverPrefersFullPhotoAndVideoStream() {
        FakeMsgrQuicksnapMedia photo = new FakeMsgrQuicksnapMedia(FakeMediaType.IMAGE, null);
        MessengerQuicksnapHelpers.ResolvedMedia resolvedPhoto =
                MessengerQuicksnapHelpers.resolveFromQuicksnapMediaObject(photo);
        assertTrue(resolvedPhoto != null);
        assertFalse(resolvedPhoto.isVideo);
        assertEquals("https://scontent.xx.fbcdn.net/full_photo.jpg", resolvedPhoto.uriOrUrl);
        assertEquals("Quicksnap", resolvedPhoto.subfolder);

        FakeMsgrQuicksnapMedia video = new FakeMsgrQuicksnapMedia(
                FakeMediaType.VIDEO, "https://video.xx.fbcdn.net/clip.mp4");
        MessengerQuicksnapHelpers.ResolvedMedia resolvedVideo =
                MessengerQuicksnapHelpers.resolveFromQuicksnapMediaObject(video);
        assertTrue(resolvedVideo != null);
        assertTrue(resolvedVideo.isVideo);
        assertEquals("https://video.xx.fbcdn.net/clip.mp4", resolvedVideo.uriOrUrl);
    }

    @Test
    public void quicksnapSelectAllSkipsHeadersAndIsIdempotent() {
        MessengerQuicksnapHelpers.registerAudienceRowMeta(FakeFriendRow.class.getName(), "A06");

        FakeFriendRow f1 = new FakeFriendRow("1001", "Alice", true);
        FakeFriendRow f2 = new FakeFriendRow("1002", "Bob", false);
        FakeFriendRow f3 = new FakeFriendRow("1003", "Charlie", false);
        FakeHeaderRow header = new FakeHeaderRow();

        java.util.List<Object> mixed = java.util.Arrays.asList(header, f1, f2, f3);
        FakeToggleFn3 fn3 = new FakeToggleFn3();

        assertFalse(MessengerQuicksnapHelpers.isFriendRowObject(header));
        assertTrue(MessengerQuicksnapHelpers.isFriendRowObject(f2));

        // Select all -> only toggles f2 and f3, never touches header or already-selected f1
        int changed = MessengerQuicksnapHelpers.applyBatchSelection(mixed, fn3, true, false);
        assertEquals(2, changed);
        assertTrue(f1.A06 && f2.A06 && f3.A06);
        assertEquals(2, fn3.events.size());
        assertEquals("1002:true:false", fn3.events.get(0));
        assertEquals("1003:true:false", fn3.events.get(1));

        // Clear all -> unselects all 3 friends cleanly
        int cleared = MessengerQuicksnapHelpers.applyBatchSelection(mixed, fn3, false, false);
        assertEquals(3, cleared);
        assertFalse(f1.A06 || f2.A06 || f3.A06);

        // Verify real isSearchMode from fl2 (empty search results must NOT fall back to mainRows!)
        MessengerQuicksnapHelpers.registerAudienceRowMetaPacked(FakeFriendRow.class.getName() + "|A06|A0C");
        FakeStateFlow mainFlow = new FakeStateFlow(mixed);
        FakeStateFlow emptySearchFlow = new FakeStateFlow(java.util.Collections.emptyList());
        FakeStateFlow uiSearchActive = new FakeStateFlow(new FakeUiState(true));
        FakeStateFlow loadingFalse = new FakeStateFlow(Boolean.FALSE);
        MessengerQuicksnapHelpers.PickerBinding binding = new MessengerQuicksnapHelpers.PickerBinding(
                mainFlow, emptySearchFlow, uiSearchActive, loadingFalse, fn3);
        assertTrue(MessengerQuicksnapHelpers.isSearchListActive(binding));
        assertTrue(MessengerQuicksnapHelpers.collectActiveFriendRows(binding, true).isEmpty());
        assertFalse(MessengerQuicksnapHelpers.readIsLoadingMore(binding));

        // Verify ExecuteEphemeralMediaAction separation of SCREENSHOT vs SEEN/REPLAY
        MessengerSettings.markApplied(MessengerPatchFeature.ALLOW_SCREENSHOTS.id);
        MessengerSettings.markApplied(MessengerPatchFeature.QUICKSNAP_VIEWONCE_REPLAY.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.QUICKSNAP_VIEWONCE_REPLAY, false);
        assertFalse(MessengerQuicksnapHelpers.shouldBlockEphemeralAction("SEEN"));
        assertTrue(MessengerQuicksnapHelpers.shouldBlockEphemeralAction("SCREENSHOT"));
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.QUICKSNAP_VIEWONCE_REPLAY, true);
        assertTrue(MessengerQuicksnapHelpers.shouldBlockEphemeralAction("SEEN"));
        assertTrue(MessengerQuicksnapHelpers.shouldBlockEphemeralAction("REPLAY"));
    }

    @Test
    public void pickerStackUpdatesInPlaceAcrossReRendersAndRestoresUnderlyingPickerOnDetach() {
        FakeStateFlow picker1Main = new FakeStateFlow(java.util.Collections.emptyList());
        FakeStateFlow picker1Search = new FakeStateFlow(java.util.Collections.emptyList());
        FakeStateFlow picker1Ui = new FakeStateFlow(new FakeUiState(false));
        FakeStateFlow picker1Loading = new FakeStateFlow(Boolean.FALSE);
        FakeToggleFn3 fn1 = new FakeToggleFn3();

        FakeStateFlow picker2Main = new FakeStateFlow(java.util.Collections.emptyList());
        FakeStateFlow picker2Search = new FakeStateFlow(java.util.Collections.emptyList());
        FakeStateFlow picker2Ui = new FakeStateFlow(new FakeUiState(false));
        FakeStateFlow picker2Loading = new FakeStateFlow(Boolean.FALSE);
        FakeToggleFn3 fn2 = new FakeToggleFn3();

        // 1. Open AudiencePicker (picker1)
        MessengerQuicksnapHelpers.bindAudiencePicker(picker1Main, picker1Search, picker1Ui, picker1Loading, fn1);
        MessengerQuicksnapHelpers.PickerBinding b1 = MessengerQuicksnapHelpers.currentPicker();
        assertTrue(b1 != null && b1.mainRowsFlow.get() == picker1Main);

        // 2. Open nested ListEditor (picker2) on top
        MessengerQuicksnapHelpers.bindAudiencePicker(picker2Main, picker2Search, picker2Ui, picker2Loading, fn2);
        MessengerQuicksnapHelpers.PickerBinding b2 = MessengerQuicksnapHelpers.currentPicker();
        assertTrue(b2 != null && b2.mainRowsFlow.get() == picker2Main);

        // 3. Reactive Litho re-render of picker2 (must update in place, preserving identity!)
        FakeToggleFn3 fn2Updated = new FakeToggleFn3();
        MessengerQuicksnapHelpers.bindAudiencePicker(picker2Main, picker2Search, picker2Ui, picker2Loading, fn2Updated);
        assertTrue(MessengerQuicksnapHelpers.currentPicker() == b2);
        assertTrue(MessengerQuicksnapHelpers.currentPicker().onToggleFn3.get() == fn2Updated);

        // 4. Background re-render of underlying picker1 must NOT hijack top of stack!
        MessengerQuicksnapHelpers.bindAudiencePicker(picker1Main, picker1Search, picker1Ui, picker1Loading, fn1);
        assertTrue(MessengerQuicksnapHelpers.currentPicker() == b2);

        // 5. Detach ListEditor (picker2) -> restores AudiencePicker (picker1) cleanly
        MessengerQuicksnapHelpers.popPickerIfMatches(b2, picker2Main);
        assertTrue(MessengerQuicksnapHelpers.currentPicker() == b1);
        assertTrue(MessengerQuicksnapHelpers.currentPicker().mainRowsFlow.get() == picker1Main);

        // Verify URI scheme priority (file:// > content:// > https:// > http://)
        assertTrue(MessengerQuicksnapHelpers.uriPriorityScore("file:///cache/a.jpg")
                > MessengerQuicksnapHelpers.uriPriorityScore("content://media/1"));
        assertTrue(MessengerQuicksnapHelpers.uriPriorityScore("content://media/1")
                > MessengerQuicksnapHelpers.uriPriorityScore("https://cdn.fbcdn.net/a.jpg"));
        assertTrue(MessengerQuicksnapHelpers.uriPriorityScore("https://cdn.fbcdn.net/a.jpg")
                > MessengerQuicksnapHelpers.uriPriorityScore("http://cdn.fbcdn.net/a.jpg"));
    }

    @Test
    public void fullVietnameseAndEnglishLocalizationCatalogIsPureAndComplete() {
        String[] bannedRawEnglishInVi = new String[]{
                "Master Pause", "(Delivered)", "(Notes)", "QuickPromotion",
                "IntentScope", "TextureView", "SurfaceView", "FLAG_SECURE",
                "Analytics & Attribution", "MQTT telemetry", "Chat Moments",
                "AdContextData", "Liquid Glass", "People)"
        };
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            assertFalse("Missing Vietnamese title for " + f.id, f.titleVi == null || f.titleVi.trim().isEmpty());
            assertFalse("Missing English title for " + f.id, f.titleEn == null || f.titleEn.trim().isEmpty());
            assertFalse("Missing Vietnamese desc for " + f.id, f.descVi == null || f.descVi.trim().isEmpty());
            assertFalse("Missing English desc for " + f.id, f.descEn == null || f.descEn.trim().isEmpty());
            assertFalse("VI and EN titles identical for " + f.id, f.titleVi.equals(f.titleEn));
            for (String bad : bannedRawEnglishInVi) {
                assertFalse("Banned untranslated English '" + bad + "' in VI for " + f.id,
                        f.titleVi.contains(bad) || f.descVi.contains(bad));
            }
            // Ensure zero Vietnamese accented characters leak into English copy
            assertEquals("Vietnamese char leaked in EN title for " + f.id,
                    f.titleEn.toLowerCase(java.util.Locale.US), MessengerI18n.fold(f.titleEn));
            assertEquals("Vietnamese char leaked in EN desc for " + f.id,
                    f.descEn.toLowerCase(java.util.Locale.US), MessengerI18n.fold(f.descEn));
        }

        // Dynamic bilingual MessageLog formatting & localized Quicksnap save errors
        MessengerMessageLog.Entry mediaEntry = new MessengerMessageLog.Entry("m1", "unknown", "__ZAXOR_MEDIA__", 1700000000000L, false);
        MessengerMessageLog.Entry unsentEntry = new MessengerMessageLog.Entry("m2", "recalled", "__ZAXOR_UNSENT__:m2", 1700000000000L, true);

        MessengerSettings.setLanguage("vi");
        assertTrue(MessengerI18n.isVietnamese());
        String viMedia = MessengerMessageLog.formatEntry(mediaEntry);
        String viUnsent = MessengerMessageLog.formatEntry(unsentEntry);
        assertTrue(viMedia.contains("[Ảnh / Video / Tệp đính kèm]"));
        assertTrue(viMedia.contains("Cuộc trò chuyện: Không rõ"));
        assertTrue(viUnsent.contains("[ĐÃ THU HỒI]"));
        assertTrue(viUnsent.contains("Tin nhắn đã bị thu hồi"));
        assertTrue(MessengerQuicksnapHelpers.localizeSaveError(new java.io.IOException("Empty media payload")).contains("trống"));

        MessengerSettings.setLanguage("en");
        assertFalse(MessengerI18n.isVietnamese());
        String enMedia = MessengerMessageLog.formatEntry(mediaEntry);
        String enUnsent = MessengerMessageLog.formatEntry(unsentEntry);
        assertTrue(enMedia.contains("[Media / Attachment]"));
        assertTrue(enMedia.contains("Thread: Unknown"));
        assertTrue(enUnsent.contains("[UNSENT]"));
        assertTrue(MessengerQuicksnapHelpers.localizeSaveError(new java.io.IOException("Empty media payload")).contains("Empty media"));
    }

    @Test
    public void samsungSefdMp4BoxWalkerNeutralizesSefdInPlace() throws Exception {
        java.io.File tmp = java.io.File.createTempFile("zaxor_sefd_test_", ".mp4");
        try {
            byte[] payload = new byte[]{
                    // Box 1: ftyp (size=16)
                    0, 0, 0, 16, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm', 0, 0, 0, 0,
                    // Box 2: sefd (size=12)
                    0, 0, 0, 12, 's', 'e', 'f', 'd', 1, 2, 3, 4
            };
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tmp)) {
                fos.write(payload);
            }
            assertTrue(MessengerMediaHelpers.hasSamsungSefdBox(tmp));
            assertTrue(MessengerMediaHelpers.patchSamsungSefdInPlace(tmp));
            assertFalse(MessengerMediaHelpers.hasSamsungSefdBox(tmp));
            assertEquals(payload.length, tmp.length());
            byte[] after = new byte[payload.length];
            try (java.io.FileInputStream fis = new java.io.FileInputStream(tmp)) {
                assertEquals(payload.length, fis.read(after));
            }
            assertEquals('f', (char) after[20]);
            assertEquals('r', (char) after[21]);
            assertEquals('e', (char) after[22]);
            assertEquals('e', (char) after[23]);

            // Adversarial 64-bit largesize = Long.MAX_VALUE must NOT overflow signed long
            byte[] overflowPayload = new byte[]{
                    0, 0, 0, 16, 'f', 't', 'y', 'p', 'i', 's', 'o', 'm', 0, 0, 0, 0,
                    0, 0, 0, 12, 's', 'e', 'f', 'd', 1, 2, 3, 4,
                    0, 0, 0, 1, 'f', 'r', 'e', 'e',
                    0x7F, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF
            };
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tmp)) {
                fos.write(overflowPayload);
            }
            assertTrue(MessengerMediaHelpers.patchSamsungSefdInPlace(tmp));
            assertFalse(MessengerMediaHelpers.hasSamsungSefdBox(tmp));
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tmp.delete();
        }
    }

    @Test
    public void wave2PrivacyVoiceAppearanceHelpersBehaveCorrectly() {
        MessengerPrivacySafetyHelpers.clearTestState();

        // Audio format magic-byte sniffer
        assertEquals("ogg", MessengerVoiceAndStoryHelpers.sniffAudioFormat("OggS00000000".getBytes())[0]);
        assertEquals("m4a", MessengerVoiceAndStoryHelpers.sniffAudioFormat("\0\0\0\0ftypM4A ".getBytes())[0]);
        assertEquals("wav", MessengerVoiceAndStoryHelpers.sniffAudioFormat("RIFF0000WAVE".getBytes())[0]);
        assertEquals("mp3", MessengerVoiceAndStoryHelpers.sniffAudioFormat("ID3\3\0\0\0\0\0\0\0\0".getBytes())[0]);

        // Hidden words diacritic-insensitive masking (VI & EN)
        MessengerSettings.markApplied(MessengerPatchFeature.HIDE_KEYWORD_MESSAGES.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.HIDE_KEYWORD_MESSAGES, true);
        MessengerSettings.setHiddenWordsCsv("quang cao, vay von");
        MessengerSettings.setLanguage("vi");
        assertEquals("[đã ẩn]", MessengerPrivacySafetyHelpers.maskHiddenWords("Nhận quảng cáo ưu đãi!"));
        assertEquals("Tin nhắn bình thường", MessengerPrivacySafetyHelpers.maskHiddenWords("Tin nhắn bình thường"));
        MessengerSettings.setLanguage("en");
        assertEquals("[hidden]", MessengerPrivacySafetyHelpers.maskHiddenWords("Free vay von now"));

        // Stop nearby scans Wi-Fi SSID/BSSID masking
        MessengerSettings.markApplied(MessengerPatchFeature.STOP_NEARBY_SCANS.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.STOP_NEARBY_SCANS, true);
        assertEquals("<unknown ssid>", MessengerPrivacySafetyHelpers.filterWifiSsid("\"HomeWiFi\""));
        assertEquals("02:00:00:00:00:00", MessengerPrivacySafetyHelpers.filterWifiBssid("aa:bb:cc:dd:ee:ff"));

        // Local read state & badge deduction
        MessengerSettings.markApplied(MessengerPatchFeature.LOCAL_READ_STATE.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.LOCAL_READ_STATE, true);
        assertTrue(MessengerPrivacySafetyHelpers.interceptMarkThreads("ONE_TO_ONE:42", 1_700_000_000_000L, true));
        assertEquals(2, MessengerPrivacySafetyHelpers.adjustUnreadBadgeCount(3));
        MessengerPrivacySafetyHelpers.clearThreadLocallyRead("ONE_TO_ONE:42");
        assertEquals(3, MessengerPrivacySafetyHelpers.adjustUnreadBadgeCount(3));

        // Unicode Bold & Italic conversion + Emoji Like fallback + Emoji Search mode
        String bold = MessengerAppearanceNavHelpers.toUnicodeStyled("Hi 9!", true);
        assertFalse("Hi 9!".equals(bold));
        assertTrue(bold.endsWith("!"));
        MessengerSettings.markApplied(MessengerPatchFeature.USE_SYSTEM_EMOJI.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.USE_SYSTEM_EMOJI, true);
        assertEquals("\uD83D\uDC4D", MessengerAppearanceNavHelpers.filterEmojiSnippet("\uDB80\uDC00").toString());

        MessengerSettings.markApplied(MessengerPatchFeature.KEEP_EMOJI_SEARCH.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.KEEP_EMOJI_SEARCH, true);
        assertEquals("expression", MessengerAppearanceNavHelpers.filterEmojiSearchMode("expression_search"));

        // C1 regression: isMessageLogActive stays true when MESSAGE_LOG is OFF but AUTO_REPLY or HIDE_KEYWORD_MESSAGES is ON
        MessengerSettings.markApplied(MessengerPatchFeature.MESSAGE_LOG.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.MESSAGE_LOG, false);
        MessengerSettings.markApplied(MessengerPatchFeature.AUTO_REPLY.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.AUTO_REPLY, true);
        assertTrue(MessengerRuntime.isMessageLogActive());
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.AUTO_REPLY, false);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.HIDE_KEYWORD_MESSAGES, false);
        assertFalse(MessengerRuntime.isMessageLogActive());

        // Typed settings JSON backup/restore round-trip
        MessengerSettings.setBubblesMode("bubbles");
        MessengerSettings.setRefreshRateHz(120);
        MessengerSettings.setStoryRingPct(40);
        MessengerSettings.setHomeHeaderText("X0R");
        MessengerSettings.setHomeHeaderCentered(true);
        MessengerSettings.setAutoReplyKeywordsCsv("alo");
        MessengerSettings.setAutoReplyText("Busy");
        MessengerSettings.setAutoReplyCooldownSec(60);
        String exported = MessengerSettings.exportJson();
        MessengerSettings.resetAllToDefaults();
        assertTrue(MessengerSettings.importJson(exported) >= 85);
        assertEquals("bubbles", MessengerSettings.getBubblesMode());
        assertEquals(120, MessengerSettings.getRefreshRateHz());
        assertEquals(40, MessengerSettings.getStoryRingPct());
        assertEquals("X0R", MessengerSettings.getHomeHeaderText());
        assertTrue(MessengerSettings.isHomeHeaderCentered());
        assertEquals("alo", MessengerSettings.getAutoReplyKeywordsCsv());
        assertEquals("Busy", MessengerSettings.getAutoReplyText());
        assertEquals(60, MessengerSettings.getAutoReplyCooldownSec());
    }

    @Test
    public void wave3Suite160FeaturesPureViEnAndHelpersWorkCorrectly() {
        assertEquals(162, MessengerPatchFeature.values().length);
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            assertFalse("Blank titleVi for " + f.id, f.titleVi == null || f.titleVi.trim().isEmpty());
            assertFalse("Blank titleEn for " + f.id, f.titleEn == null || f.titleEn.trim().isEmpty());
            assertFalse("Blank descVi for " + f.id, f.descVi == null || f.descVi.trim().isEmpty());
            assertFalse("Blank descEn for " + f.id, f.descEn == null || f.descEn.trim().isEmpty());
        }

        // Quiet Mode timed break
        MessengerSettings.markApplied(MessengerPatchFeature.QUIET_MODE.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.QUIET_MODE, true);
        MessengerSettings.setQuietModeUntilMs(System.currentTimeMillis() + 60_000L);
        assertTrue(MessengerSystemAndCallsHelpers.isQuietModeSilencingNow());
        MessengerSettings.setQuietModeUntilMs(0L);
        assertFalse(MessengerSystemAndCallsHelpers.isQuietModeSilencingNow());

        // Call recording WAV builder (stereo & mono)
        byte[] wavStereo = MessengerSystemAndCallsHelpers.buildWav(new byte[]{1, 0, 2, 0}, new byte[]{3, 0, 4, 0}, 16000, true);
        assertEquals(44 + 8, wavStereo.length);
        assertEquals('R', wavStereo[0]);
        assertEquals('W', wavStereo[8]);

        // Video link embed URL resolver (YouTube, TikTok, Instagram, Facebook)
        assertTrue(MessengerMediaAndMenusHelpers.resolveVideoEmbedUrl("https://youtu.be/dQw4w9WgXcQ").contains("youtube-nocookie.com/embed/dQw4w9WgXcQ"));
        assertTrue(MessengerMediaAndMenusHelpers.resolveVideoEmbedUrl("https://www.tiktok.com/@u/video/71234567890").contains("tiktok.com/embed/v2/71234567890"));
        assertTrue(MessengerMediaAndMenusHelpers.resolveVideoEmbedUrl("https://www.instagram.com/reel/AbCdEf123/").contains("instagram.com/p/AbCdEf123/embed/"));
        assertTrue(MessengerMediaAndMenusHelpers.resolveVideoEmbedUrl("https://www.facebook.com/user/videos/987654").contains("plugins/video.php"));

        // Material You color remap + See-through tab bar alpha scaling
        MessengerSettings.markApplied(MessengerPatchFeature.MATERIAL_YOU_THEME.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.MATERIAL_YOU_THEME, true);
        MessengerSettings.setMaterialYouStyle("vibrant");
        MessengerAppearanceWave3Helpers.refreshMonetPalette(null);
        int remappedBlue = MessengerAppearanceWave3Helpers.remapMaterialYouDarkColor(0xFF0084FF);
        assertEquals(0xFF8B5CF6, remappedBlue);

        MessengerSettings.markApplied(MessengerPatchFeature.SEE_THROUGH_TAB_BAR.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SEE_THROUGH_TAB_BAR, true);
        MessengerSettings.setTabBarOpacityPct(50);
        int translucent = MessengerAppearanceWave3Helpers.seeThroughTabBarColor(0xFF112233);
        int alpha = (translucent >>> 24) & 0xFF;
        assertTrue("Expected ~50% alpha, got " + alpha, alpha >= 126 && alpha <= 130);

        // Hidden chats, local pins, special contacts, seen borders, and quick presets
        MessengerSettings.markApplied(MessengerPatchFeature.HIDE_CHOSEN_CHATS.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.HIDE_CHOSEN_CHATS, true);
        assertTrue(MessengerInboxAndChatHelpers.hideChat("ONE_TO_ONE:123:456", "Alice"));
        assertTrue(MessengerInboxAndChatHelpers.isChatHidden("ONE_TO_ONE:123:456"));
        assertTrue(MessengerInboxAndChatHelpers.unhideChat("ONE_TO_ONE:123:456"));
        assertFalse(MessengerInboxAndChatHelpers.isChatHidden("ONE_TO_ONE:123:456"));

        MessengerSettings.markApplied(MessengerPatchFeature.PIN_MORE_CHATS.id);
        assertEquals(20, MessengerInboxAndChatHelpers.pinnedChatLimit(3));
        assertTrue(MessengerInboxAndChatHelpers.toggleLocalPin("ONE_TO_ONE:1:2"));
        assertTrue(MessengerInboxAndChatHelpers.isLocallyPinned("ONE_TO_ONE:1:2"));

        MessengerSettings.markApplied(MessengerPatchFeature.SEEN_MESSAGE_BORDERS.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.SEEN_MESSAGE_BORDERS, true);
        MessengerSettings.markApplied(MessengerPatchFeature.HIDE_READ_RECEIPTS.id);
        MessengerPrivacyAndContactsHelpers.onConfirmedReadWatermark("T1", 1000L);
        assertEquals(1, MessengerPrivacyAndContactsHelpers.computeMessageMarkerStyle("T1", true, 2000L, false));
        assertEquals(3, MessengerPrivacyAndContactsHelpers.computeMessageMarkerStyle("T1", true, 2000L, true));
        assertEquals(0, MessengerPrivacyAndContactsHelpers.computeMessageMarkerStyle("T1", true, 500L, false));

        // 1-tap quick preset
        MessengerSettings.markApplied(MessengerPatchFeature.SCREEN_REFRESH_RATE.id);
        MessengerSettings.applyQuickPreset("smooth");
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.SCREEN_REFRESH_RATE));
        assertEquals(120, MessengerSettings.getRefreshRateHz());
    }

    @Test
    public void studioV5UiThemePreferencesRoundTripInBackup() {
        assertFalse(MessengerSettings.isUiLightTheme());
        assertFalse(MessengerSettings.isUiFollowPhoneTheme());

        MessengerSettings.setUiLightTheme(true);
        MessengerSettings.setUiFollowPhoneTheme(true);
        assertTrue(MessengerSettings.isUiLightTheme());
        assertTrue(MessengerSettings.isUiFollowPhoneTheme());

        String exported = MessengerSettings.exportJson();
        assertTrue(exported.contains("\"msg_ui_light_theme\": true"));
        assertTrue(exported.contains("\"msg_ui_follow_phone_theme\": true"));
        assertFalse(exported.contains("msg_app_lock"));

        MessengerSettings.resetAllToDefaults();
        assertFalse(MessengerSettings.isUiLightTheme());
        assertFalse(MessengerSettings.isUiFollowPhoneTheme());

        int count = MessengerSettings.importJson(exported);
        assertTrue(count > 10);
        assertTrue(MessengerSettings.isUiLightTheme());
        assertTrue(MessengerSettings.isUiFollowPhoneTheme());
    }

    @Test
    public void wave4LinkCleanerUnwrapsShimsStripsTrackingAndRejectsUnsafeSchemes() {
        assertEquals(
                "https://example.com/post?id=42#top",
                MessengerLinkCleaner.cleanUrlString("https://example.com/post?id=42&fbclid=IwAR123&utm_source=fb&si=abc#top")
        );
        assertEquals(
                "https://news.ycombinator.com/item?id=999",
                MessengerLinkCleaner.cleanUrlString("https://l.facebook.com/l.php?u=https%3A%2F%2Fnews.ycombinator.com%2Fitem%3Fid%3D999%26fbclid%3Dxyz&h=AT123")
        );
        // Unsafe scheme inside l.php must NOT be unwrapped
        String jsShim = "https://l.facebook.com/l.php?u=javascript%3Aalert(1)";
        assertEquals(jsShim, MessengerLinkCleaner.cleanUrlString(jsShim));
        // Literal '+' inside unwrapped URL preserved (not turned into space)
        assertEquals(
                "https://example.com/a+b?q=1",
                MessengerLinkCleaner.cleanUrlString("https://l.facebook.com/l.php?u=https%3A%2F%2Fexample.com%2Fa+b%3Fq%3D1%26fbclid%3D999")
        );
        // Functional query params (YouTube ?t=90s, WordPress ?s=query, GitHub ?ref=main) must NOT be stripped
        assertEquals(
                "https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=90s",
                MessengerLinkCleaner.cleanUrlString("https://www.youtube.com/watch?v=dQw4w9WgXcQ&t=90s&si=abc123&fbclid=xyz")
        );
        assertEquals(
                "https://github.com/owner/repo/blob/main/file?ref=main",
                MessengerLinkCleaner.cleanUrlString("https://github.com/owner/repo/blob/main/file?ref=main&utm_medium=social")
        );
        // Oversized URL (>4096 chars) short-circuits safely without splitting
        StringBuilder hugeUrl = new StringBuilder("https://example.com/?a=1");
        for (int i = 0; i < 4200; i++) hugeUrl.append('x');
        assertEquals(hugeUrl.toString(), MessengerLinkCleaner.cleanUrlString(hugeUrl.toString()));
    }

    @Test
    public void wave4MessageLogExportQuickProfileUndoAndAppLockDecision() {
        MessengerSettings.markApplied(MessengerPatchFeature.MESSAGE_LOG.id);
        MessengerMessageLog.recordDirect("m1", "T42", "Chào Đại Ca Tú", 1700000000000L);
        MessengerMessageLog.recordUnsent("m1");
        String txt = MessengerMessageLog.exportAsText("");
        assertTrue(txt.contains("Chào Đại Ca Tú"));
        String js = MessengerMessageLog.exportAsJson("");
        assertTrue(js.contains("zaxor-messenger-log-export"));
        assertTrue(js.contains("\"unsent\": true"));

        // Reversible Quick Profile undo
        MessengerSettings.markApplied(MessengerPatchFeature.APPEAR_OFFLINE.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.APPEAR_OFFLINE, false);
        assertFalse(MessengerSettings.hasProfileUndoSnapshot());
        MessengerSettings.applyQuickPreset("ghost");
        assertTrue(MessengerSettings.hasProfileUndoSnapshot());
        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.APPEAR_OFFLINE));
        assertTrue(MessengerSettings.undoQuickPreset());
        assertFalse(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.APPEAR_OFFLINE));
        assertFalse(MessengerSettings.hasProfileUndoSnapshot());

        // App Lock background-timeout pure decision
        assertFalse(MessengerAppLock.shouldRequireUnlock(false, true, 0L, 1000L, 60_000L));
        assertTrue(MessengerAppLock.shouldRequireUnlock(true, true, 0L, 1000L, 60_000L));
        assertFalse(MessengerAppLock.shouldRequireUnlock(true, false, 10_000L, 40_000L, 60_000L));
        assertTrue(MessengerAppLock.shouldRequireUnlock(true, false, 10_000L, 75_000L, 60_000L));
    }

    @Test
    public void waveE4ImportPausedSyncHeldSeenReplayBatchUnsendAndSafGuardsWork() {
        // 1. importJson syncs cachedPaused via setPaused
        MessengerSettings.setPaused(true);
        String pausedJson = MessengerSettings.exportJson();
        MessengerSettings.setPaused(false);
        assertFalse(MessengerSettings.isPaused());
        assertTrue(MessengerSettings.importJson(pausedJson) > 10);
        assertTrue(MessengerSettings.isPaused());
        MessengerSettings.setPaused(false);

        // 2. Held read receipt capture + replay guard
        final boolean[] replayed = new boolean[]{false};
        MessengerPrivacyAndContactsHelpers.recordHeldRead("424242", () -> {
            assertTrue(MessengerPrivacyAndContactsHelpers.isReplayingManualSeen());
            replayed[0] = true;
        });
        assertFalse(MessengerPrivacyAndContactsHelpers.isReplayingManualSeen());
        assertTrue(MessengerPrivacyAndContactsHelpers.triggerManualMarkAsRead("ONE_TO_ONE:424242:999"));
        assertTrue(replayed[0]);
        assertFalse(MessengerPrivacyAndContactsHelpers.isReplayingManualSeen());

        // 3. Batch unsend job deduplication & date token matcher
        MessengerInboxAndChatHelpers.PendingUnsendJob j1 =
                new MessengerInboxAndChatHelpers.PendingUnsendJob(new Object(), new Object(), new Object(), false, false, "mid.1");
        MessengerInboxAndChatHelpers.PendingUnsendJob j1Dup =
                new MessengerInboxAndChatHelpers.PendingUnsendJob(new Object(), new Object(), new Object(), false, false, "mid.1");
        MessengerInboxAndChatHelpers.PendingUnsendJob j2 =
                new MessengerInboxAndChatHelpers.PendingUnsendJob(new Object(), new Object(), new Object(), true, false, "mid.2");
        assertEquals(1, MessengerInboxAndChatHelpers.enqueueBatchUnsendJob(j1));
        assertEquals(1, MessengerInboxAndChatHelpers.enqueueBatchUnsendJob(j1Dup));
        assertEquals(2, MessengerInboxAndChatHelpers.enqueueBatchUnsendJob(j2));
        assertEquals(2, MessengerInboxAndChatHelpers.getPendingBatchUnsendCount());

        List<String> tokens = MessengerInboxAndChatHelpers.buildDateMatchTokens(2026, 12, 7);
        assertTrue(MessengerInboxAndChatHelpers.matchesAnyDateToken("7 thg 12, 10:30", tokens));
        assertTrue(MessengerInboxAndChatHelpers.matchesAnyDateToken("Dec 7, 2026", tokens));
        assertFalse(MessengerInboxAndChatHelpers.matchesAnyDateToken("Yesterday 08:00", tokens));

        // 4. Hidden menu CSV getters/setters
        MessengerMediaAndMenusHelpers.setHiddenChatMenuCsv("mute, archive");
        assertEquals("mute, archive", MessengerMediaAndMenusHelpers.getHiddenChatMenuCsv());
        MessengerMediaAndMenusHelpers.setHiddenProfileMenuCsv("block, report");
        assertEquals("block, report", MessengerMediaAndMenusHelpers.getHiddenProfileMenuCsv());
        MessengerMediaAndMenusHelpers.setHiddenMessageActionsCsv("FORWARD, BUMP");
        assertEquals("FORWARD, BUMP", MessengerMediaAndMenusHelpers.getHiddenMessageActionsCsv());

        // 5. Non-root SAF strict allowlist & date/thread boundary guards (Wave E5)
        assertTrue(MessengerSettingsActivity.isSafeDestFileName("zaxor-custom-font.ttf"));
        assertTrue(MessengerSettingsActivity.isSafeDestFileName("zaxor-tab-chats.png"));
        assertTrue(MessengerSettingsActivity.isSafeDestFileName("zaxor-sound-send"));
        assertFalse(MessengerSettingsActivity.isSafeDestFileName("../evil.ttf"));
        assertFalse(MessengerSettingsActivity.isSafeDestFileName("zaxor/bad.png"));
        assertFalse(MessengerSettingsActivity.isSafeDestFileName("zaxor-arbitrary-overwrite.bin"));
        assertFalse(MessengerSettingsActivity.isSafeDestFileName("other.ttf"));

        List<String> dec1Tokens = MessengerInboxAndChatHelpers.buildDateMatchTokens(2026, 12, 1);
        assertTrue(MessengerInboxAndChatHelpers.matchesAnyDateToken("Dec 1, 2026", dec1Tokens));
        assertFalse("Dec 1 must NOT match Dec 10", MessengerInboxAndChatHelpers.matchesAnyDateToken("Dec 10, 2026", dec1Tokens));
        assertFalse("1/12 must NOT match 11/12", MessengerInboxAndChatHelpers.matchesAnyDateToken("11/12/2026", dec1Tokens));

        assertTrue(MessengerPrivacyAndContactsHelpers.threadIdTokenMatches("ONE_TO_ONE:12345:999", "12345"));
        assertFalse("123 must NOT match 12345", MessengerPrivacyAndContactsHelpers.threadIdTokenMatches("ONE_TO_ONE:12345:999", "123"));
        assertFalse("Distinct ONE_TO_ONE threads sharing myUserId must NOT match",
                MessengerPrivacyAndContactsHelpers.threadIdTokenMatches("ONE_TO_ONE:11111:99999", "ONE_TO_ONE:22222:99999"));
        assertFalse("Distinct GROUP threads must NOT match on prefix",
                MessengerPrivacyAndContactsHelpers.threadIdTokenMatches("GROUP:111", "GROUP:222"));
    }
}
