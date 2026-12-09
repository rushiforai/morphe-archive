package app.zaxor.extension.messenger;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class MessengerExtensionTest {

    @Before
    public void setUp() {
        MessengerSettings.clearTestState();
        MessengerMessageLog.clearTestState();
        MessengerQuicksnapHelpers.clearTestState();
        MessengerPrivacySafetyHelpers.clearTestState();
        MessengerPrivacyAndContactsHelpers.clearTestState();
        MessengerInboxAndChatHelpers.clearTestState();
        MessengerMediaAndMenusHelpers.clearTestState();
        MessengerAppearanceWave3Helpers.clearTestState();
        MessengerWaveVHelpers.clearTestState();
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
        assertEquals(174, MessengerPatchFeature.values().length);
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
        // 1. Wave G security boundary: backup export/import excludes Master Pause, AppLock, and local contact/chat PII
        MessengerSettings.setPaused(true);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.MESSENGER_APP_LOCK, true);
        MessengerSettings.putString("msg_hidden_chat_keys", "ONE_TO_ONE:99:100");
        MessengerSettings.putString("msg_local_pin_keys", "ONE_TO_ONE:99:101");
        MessengerSettings.putString("msg_special_contact_ids", "99102");
        String exportedSec = MessengerSettings.exportJson();
        assertFalse(exportedSec.contains("msg_master_pause"));
        assertFalse(exportedSec.contains("msg_app_lock"));
        assertFalse(exportedSec.contains("msg_hidden_chat_keys"));
        assertFalse(exportedSec.contains("msg_local_pin_keys"));
        assertFalse(exportedSec.contains("msg_special_contact_ids"));
        MessengerSettings.setPaused(false);
        String craftedPaused = "{\"schema\":\"zaxor-messenger-settings\",\"version\":1,\"settings\":{\"msg_master_pause\":true,\"msg_app_lock\":false,\"msg_hidden_chat_keys\":\"evil\",\"msg_language\":\"en\"}}";
        assertEquals(1, MessengerSettings.importJson(craftedPaused));
        assertFalse(MessengerSettings.isPaused());
        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.MESSENGER_APP_LOCK));
        // resetAllToDefaults preserves App Lock
        MessengerSettings.resetAllToDefaults();
        assertTrue(MessengerSettings.getFeatureEnabled(MessengerPatchFeature.MESSENGER_APP_LOCK));
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.MESSENGER_APP_LOCK, false);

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

        // 6. Wave G regression: Predictive Back Proxy handler must support hashCode/equals/toString inside HashMap without NPE
        Runnable backProxy = (Runnable) java.lang.reflect.Proxy.newProxyInstance(
                Runnable.class.getClassLoader(),
                new Class<?>[]{Runnable.class},
                MessengerAppLock.createBackGuardHandler(new java.lang.ref.WeakReference<>(null)));
        java.util.HashMap<Object, Integer> dispatcherMap = new java.util.HashMap<>();
        dispatcherMap.put(backProxy, 1000000);
        assertEquals(Integer.valueOf(1000000), dispatcherMap.get(backProxy));
        assertTrue(backProxy.equals(backProxy));
        assertFalse(backProxy.equals(new Object()));
        assertTrue(backProxy.toString().contains("MessengerPredictiveBackGuard"));
        assertEquals(Integer.valueOf(1000000), dispatcherMap.remove(backProxy));
    }

    @Test
    public void waveJQuickTemplatesAndChatFocusTimerWorkCleanly() {
        MessengerQuickTemplates.resetForTest();
        assertNull(MessengerQuickTemplates.add("work", "   "));
        MessengerQuickTemplates.Template t1 = MessengerQuickTemplates.add("work\u0007", "On my way\u202E in 5m!");
        assertNotNull(t1);
        assertEquals("work", t1.tag);
        assertEquals("On my way in 5m!", t1.text);
        MessengerQuickTemplates.Template t2 = MessengerQuickTemplates.add("greet", "Xin chào anh em!");
        assertNotNull(t2);
        assertEquals(1, MessengerQuickTemplates.search("xin chào").size());
        assertEquals(1, MessengerQuickTemplates.search("work").size());
        assertEquals(2, MessengerQuickTemplates.search("").size());
        assertTrue(MessengerQuickTemplates.exportPlainText().contains("[greet] Xin chào anh em!"));
        assertTrue(MessengerQuickTemplates.remove(t1.id));
        assertFalse(MessengerQuickTemplates.remove(999_999L));
        for (int i = 0; i < 40; i++) {
            MessengerQuickTemplates.add("tag" + i, "Template #" + i);
        }
        assertEquals(MessengerQuickTemplates.MAX_TEMPLATES, MessengerQuickTemplates.list().size());
        MessengerQuickTemplates.clearAll();
        assertTrue(MessengerQuickTemplates.list().isEmpty());

        MessengerFocusTimer.resetForTest();
        MessengerSettings.setFocusLimitMin(999);
        assertEquals(180, MessengerSettings.getFocusLimitMin());
        MessengerSettings.setFocusLimitMin(2);
        assertEquals(5, MessengerSettings.getFocusLimitMin());
        MessengerSettings.setFocusLimitMin(25);
        assertEquals(25, MessengerSettings.getFocusLimitMin());

        long baseDay = 20_000L * 86_400_000L + 3_600_000L;
        MessengerFocusTimer.simulateForegroundWindowForTest(baseDay, baseDay + 26 * 60_000L);
        assertEquals(26, MessengerFocusTimer.getTodayMinutesAt(baseDay + 26 * 60_000L));
        assertTrue(MessengerFocusTimer.shouldShowBreakReminder(true, 26, 25, baseDay + 26 * 60_000L, 0L));
        assertFalse(MessengerFocusTimer.shouldShowBreakReminder(false, 26, 25, baseDay + 26 * 60_000L, 0L));
        assertFalse("Cooldown must prevent spamming reminder",
                MessengerFocusTimer.shouldShowBreakReminder(true, 28, 25, baseDay + 28 * 60_000L, baseDay + 26 * 60_000L));
        assertTrue("Reminder allowed again after 10 min cooldown",
                MessengerFocusTimer.shouldShowBreakReminder(true, 37, 25, baseDay + 37 * 60_000L, baseDay + 26 * 60_000L));
        MessengerFocusTimer.resetToday();
        assertEquals(0, MessengerFocusTimer.getTodayMinutesAt(baseDay + 38 * 60_000L));
    }

    public static final class FakeBadgeCalculator {
        int invokeCount = 0;
        int lastAdjustedTotal = -1;

        public void updateBadge(String trigger, String source, int group, int total, int open, int e2ee, int extra) {
            invokeCount++;
            lastAdjustedTotal = MessengerPrivacySafetyHelpers.onUnreadBadgeUpdate(
                    this, trigger, source, group, total, open, e2ee, extra);
        }
    }

    public static final class FakeKotlinFn0 {
        int calls = 0;

        public Object invoke() {
            calls++;
            return null;
        }
    }

    @Test
    public void localReadSettingsDefaultsTitlesSearchAndBackupExclusionWork() {
        // 1. All 3 local-read features must default ON to match their Morphe patch default=true
        assertTrue(MessengerPatchFeature.LOCAL_READ_STATE.defaultEnabled);
        assertTrue(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY.defaultEnabled);
        assertTrue(MessengerPatchFeature.MARK_READ_BUTTON.defaultEnabled);
        assertEquals("Mark chats read locally when opened", MessengerPatchFeature.MARK_CHATS_READ_LOCALLY.titleEn);

        // 2. Token-aware search must reliably find local-read settings across English, Vietnamese, and IDs
        assertTrue(MessengerSettingsDialog.matchesFeatureSearch(
                MessengerPatchFeature.MARK_CHATS_READ_LOCALLY, "Mark chat read locally when opened"));
        assertTrue(MessengerSettingsDialog.matchesFeatureSearch(
                MessengerPatchFeature.MARK_CHATS_READ_LOCALLY, "read locally"));
        assertTrue(MessengerSettingsDialog.matchesFeatureSearch(
                MessengerPatchFeature.MARK_CHATS_READ_LOCALLY, "mark_chats_read_locally"));
        assertTrue(MessengerSettingsDialog.matchesFeatureSearch(
                MessengerPatchFeature.MARK_CHATS_READ_LOCALLY, "da doc cuc bo"));
        assertTrue(MessengerSettingsDialog.matchesFeatureSearch(
                MessengerPatchFeature.MARK_READ_BUTTON, "blue checkmark"));
        assertTrue(MessengerSettingsDialog.matchesFeatureSearch(
                MessengerPatchFeature.MARK_READ_BUTTON, "tich xanh"));
        assertFalse(MessengerSettingsDialog.matchesFeatureSearch(
                MessengerPatchFeature.MARK_CHATS_READ_LOCALLY, "video call recorder"));

        // 3. Local read maps must NEVER leak into JSON backups or be overwritten by crafted imports
        MessengerSettings.putString(MessengerSettings.KEY_LOCAL_READ_MAP, "{\"ONE_TO_ONE:1:2\":1700000000000}");
        MessengerSettings.putString(MessengerSettings.KEY_LOCAL_READ_HELD, "{\"ONE_TO_ONE:1:2\":1700000000000}");
        String exported = MessengerSettings.exportJson();
        assertFalse(exported.contains(MessengerSettings.KEY_LOCAL_READ_MAP));
        assertFalse(exported.contains(MessengerSettings.KEY_LOCAL_READ_HELD));
        String crafted = "{\"schema\":\"zaxor-messenger-settings\",\"version\":1,\"settings\":{"
                + "\"msg_local_read_map\":\"evil\",\"msg_local_read_held\":\"evil\",\"msg_language\":\"en\"}}";
        assertEquals(1, MessengerSettings.importJson(crafted));
    }

    @Test
    public void localReadUnifiedEngineDiffUtilClockSkewNewMessageAndBadgePersistence() {
        MessengerSettings.markApplied(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY.id);
        MessengerSettings.markApplied(MessengerPatchFeature.LOCAL_READ_STATE.id);
        MessengerSettings.markApplied(MessengerPatchFeature.MARK_READ_BUTTON.id);
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY));
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.LOCAL_READ_STATE));

        String tkUnread = "ONE_TO_ONE:1001:9000";
        String tkAlreadyRead = "ONE_TO_ONE:2002:9000";
        String tkGroup = "GROUP:555555";
        long now = System.currentTimeMillis();
        // Simulate server clock 2 minutes ahead of device clock
        long skewedNewest = now + 120_000L;

        // Use value-equal summaries whose hashCode()/equals() mirror Meta's real ThreadSummary
        // so tests enforce strict reference-identity (==) settling without calling hashCode().
        final class ValueEqualSummary {
            final String id;
            ValueEqualSummary(String id) { this.id = id; }
            @Override public int hashCode() { throw new AssertionError("Settling cache must never invoke ThreadSummary.hashCode()"); }
            @Override public boolean equals(Object o) { return o instanceof ValueEqualSummary && id.equals(((ValueEqualSummary) o).id); }
        }
        Object oldSummary = new ValueEqualSummary(tkUnread);
        Object newSummary = new ValueEqualSummary(tkUnread);
        Object alreadyReadSummary = new ValueEqualSummary(tkAlreadyRead);

        // Stock evaluates tkUnread as unread (-1) and tkAlreadyRead as read (0)
        assertEquals(-1, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkUnread, oldSummary, skewedNewest, -1));
        assertEquals(0, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkAlreadyRead, alreadyReadSummary, now - 5_000L, 0));

        // Badge calculator starts with 3 unread chats
        FakeBadgeCalculator calc = new FakeBadgeCalculator();
        calc.updateBadge("init", "cql", 0, 3, 2, 1, 0);
        assertEquals(3, calc.lastAdjustedTotal);

        // Opening an ALREADY-READ chat must NOT falsely reduce the unread badge for other chats
        MessengerPrivacySafetyHelpers.onChatViewOpened(tkAlreadyRead);
        assertEquals(3, MessengerPrivacySafetyHelpers.adjustUnreadBadgeCount(3));

        // Opening the UNREAD skewed chat marks it locally read (handling server-ahead clock skew)
        MessengerPrivacySafetyHelpers.onChatViewOpened(tkUnread);
        assertTrue(MessengerPrivacySafetyHelpers.isThreadCurrentlyMarkedReadLocally(tkUnread));
        // DiffUtil settling: oldSummary still answers unread (-1), fresh newSummary answers read (0)!
        assertEquals(-1, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkUnread, oldSummary, skewedNewest, -1));
        assertEquals(0, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkUnread, newSummary, skewedNewest, -1));
        // Badge drops from 3 -> 2 without double-subtracting on recount
        MessengerPrivacySafetyHelpers.runBadgeRecountNow();
        assertEquals(2, calc.lastAdjustedTotal);
        MessengerPrivacySafetyHelpers.runBadgeRecountNow();
        assertEquals(2, calc.lastAdjustedTotal);

        // Group chat manual mark via blue checkmark reduces badge from 2 -> 1
        assertEquals(-1, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkGroup, new Object(), now, -1));
        assertTrue(MessengerPrivacySafetyHelpers.markThreadLocallyReadManual(tkGroup));
        assertEquals(0, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkGroup, new Object(), now, -1));
        MessengerPrivacySafetyHelpers.runBadgeRecountNow();
        assertEquals(1, calc.lastAdjustedTotal);

        // Simulated cold restart: flush IO, drop RAM maps (keep prefs), verify both thread & badge persist!
        MessengerPrivacySafetyHelpers.flushLocalReadIoForTest();
        MessengerPrivacySafetyHelpers.resetLocalReadCaches();
        assertEquals(0, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkUnread, new Object(), skewedNewest, -1));
        assertEquals(0, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkGroup, new Object(), now, -1));
        assertEquals(1, MessengerPrivacySafetyHelpers.adjustUnreadBadgeCount(3));

        // New incoming message on tkUnread flips it back to UNREAD (-1) and restores badge from 1 -> 2
        assertEquals(-1, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkUnread, new Object(), skewedNewest + 1_000L, -1));
        assertFalse(MessengerPrivacySafetyHelpers.isThreadCurrentlyMarkedReadLocally(tkUnread));
        assertEquals(2, MessengerPrivacySafetyHelpers.adjustUnreadBadgeCount(3));

        // Server-side read sync on tkGroup clears local hold and restores exact badge math
        assertEquals(0, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tkGroup, new Object(), now, 0));
        assertEquals(3, MessengerPrivacySafetyHelpers.adjustUnreadBadgeCount(3));
    }

    @Test
    public void localReadCombinationsAndBlueCheckmarkNeverLeakRemoteSeen() {
        String tk = "ONE_TO_ONE:77777:99999";
        long now = System.currentTimeMillis();

        // Combo 1: Only MARK_READ_BUTTON enabled individually
        MessengerSettings.markApplied(MessengerPatchFeature.MARK_READ_BUTTON.id);
        assertTrue(MessengerPrivacySafetyHelpers.isLocalReadActive());
        assertTrue(MessengerPrivacySafetyHelpers.markThreadLocallyReadManual(tk));
        assertEquals(0, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tk, new Object(), now, -1));
        assertEquals(1, MessengerPrivacySafetyHelpers.adjustUnreadBadgeCount(2));

        // Combo 2: HIDE_READ_RECEIPTS ON + MARK_CHATS_READ_LOCALLY OFF + MARK_READ_BUTTON ON
        MessengerPrivacySafetyHelpers.clearTestState();
        MessengerPrivacyAndContactsHelpers.clearTestState();
        MessengerSettings.clearTestState();
        MessengerSettings.markApplied(MessengerPatchFeature.HIDE_READ_RECEIPTS.id);
        MessengerSettings.markApplied(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY.id);
        MessengerSettings.markApplied(MessengerPatchFeature.MARK_READ_BUTTON.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY, false);

        final boolean[] remoteSeenSent = new boolean[]{false};
        // Suppress remote Seen broadcast using real ThreadKey (NOT messageId)
        assertTrue(MessengerPrivacyAndContactsHelpers.onChatSeenBroadcast(new Object(), tk, new Object(), "mid.$abc123"));
        MessengerPrivacyAndContactsHelpers.recordHeldRead(tk, () -> remoteSeenSent[0] = true);
        // Auto local read is OFF -> opening chat did NOT mark locally
        assertFalse(MessengerPrivacySafetyHelpers.isThreadCurrentlyMarkedReadLocally(tk));
        assertEquals(-1, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tk, new Object(), now, -1));
        // Tapping blue checkmark marks read locally and NEVER sends remote Seen!
        assertTrue(MessengerPrivacySafetyHelpers.markThreadLocallyReadManual(tk));
        assertFalse("Single tap on blue checkmark must NEVER send remote Seen!", remoteSeenSent[0]);
        assertTrue(MessengerPrivacySafetyHelpers.isThreadCurrentlyMarkedReadLocally(tk));
        assertEquals(0, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tk, new Object(), now, -1));
        // Explicit long-press confirmation replays held remote Seen and clears local state
        assertTrue(MessengerPrivacyAndContactsHelpers.hasHeldReadForThread(tk));
        assertTrue(MessengerPrivacyAndContactsHelpers.triggerManualMarkAsRead(tk));
        assertTrue(remoteSeenSent[0]);
        assertFalse(MessengerPrivacySafetyHelpers.isThreadCurrentlyMarkedReadLocally(tk));

        // Combo 3: ModularSync MarkReadProcessor guard with SDK thread mapping
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY, true);
        MessengerPrivacyAndContactsHelpers.registerSdkThreadMapping(tk, "sdk_77777");
        FakeKotlinFn0 onSuccess = new FakeKotlinFn0();
        assertTrue(MessengerPrivacyAndContactsHelpers.shouldSuppressModularMarkRead(now, "sdk_77777", onSuccess));
        assertEquals("ModularSync onSuccess callback must run so pipeline does not stall", 1, onSuccess.calls);
        assertTrue(MessengerPrivacySafetyHelpers.isThreadCurrentlyMarkedReadLocally(tk));

        // Combo 4: HIDE_READ_RECEIPTS OFF + all local-read patches OFF -> 100% stock Messenger behavior
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.HIDE_READ_RECEIPTS, false);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.MARK_CHATS_READ_LOCALLY, false);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.MARK_READ_BUTTON, false);
        assertFalse(MessengerPrivacySafetyHelpers.isLocalReadActive());
        assertFalse(MessengerPrivacyAndContactsHelpers.onChatSeenBroadcast(new Object(), tk, new Object(), "mid.$xyz"));
        assertFalse(MessengerPrivacyAndContactsHelpers.shouldSuppressModularMarkRead(now, "sdk_77777", onSuccess));
        assertEquals(-1, MessengerPrivacySafetyHelpers.evaluateLocalReadComparison(tk, new Object(), now, -1));
        assertEquals(4, MessengerPrivacySafetyHelpers.adjustUnreadBadgeCount(4));
    }

    @Test
    public void chatHeadOverlaySanitizerPreventsUntrustedTouchOcclusionAndTouchModalLock() {
        // Android 12+ passthrough Chat Head overlay caps alpha <= 0.8f so surrounding UI stays responsive
        assertEquals(0.8f, MessengerVoiceAndStoryHelpers.computeSafeChatHeadAlpha(35, 1.0f, 0.8f, true, true), 0.001f);
        assertEquals(0.65f, MessengerVoiceAndStoryHelpers.computeSafeChatHeadAlpha(35, 1.0f, 0.65f, true, true), 0.001f);
        assertEquals(1.0f, MessengerVoiceAndStoryHelpers.computeSafeChatHeadAlpha(30, 1.0f, 0.8f, true, true), 0.001f);
        // Active touchable Chat Head restores full 1.0f clarity
        assertEquals(1.0f, MessengerVoiceAndStoryHelpers.computeSafeChatHeadAlpha(35, 0.8f, 0.8f, false, true), 0.001f);
        // Hidden overlay drops alpha to 0.0f
        assertEquals(0.0f, MessengerVoiceAndStoryHelpers.computeSafeChatHeadAlpha(35, 1.0f, 0.8f, false, false), 0.001f);
        // Hidden-then-shown overlay (0.0f -> visible) restores visible opacity cleanly
        assertEquals(0.8f, MessengerVoiceAndStoryHelpers.computeSafeChatHeadAlpha(35, 0.0f, 0.8f, true, true), 0.001f);
        assertEquals(1.0f, MessengerVoiceAndStoryHelpers.computeSafeChatHeadAlpha(30, 0.0f, 0.8f, true, true), 0.001f);
        assertEquals(1.0f, MessengerVoiceAndStoryHelpers.computeSafeChatHeadAlpha(35, 0.0f, 0.8f, false, true), 0.001f);

        // Non-fullscreen focusable floating chat enforces FLAG_NOT_TOUCH_MODAL so outside taps pass through
        int modalFix = MessengerVoiceAndStoryHelpers.computeSafeChatHeadFlags(0, 720, 960, true);
        assertTrue((modalFix & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCH_MODAL) != 0);
        assertEquals(0, modalFix & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCHABLE);

        // Hidden overlay enforces NOT_TOUCHABLE | NOT_FOCUSABLE
        int hidden = MessengerVoiceAndStoryHelpers.computeSafeChatHeadFlags(
                MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCH_MODAL, -1, -1, false);
        assertTrue((hidden & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCHABLE) != 0);
        assertTrue((hidden & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_FOCUSABLE) != 0);

        // Hide -> Show roundtrip on reused LayoutParams MUST restore touchable/focusable state cleanly
        Object headToken = new Object();
        int[] flags = { MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCH_MODAL };
        float[] alpha = { 1.0f };
        MessengerVoiceAndStoryHelpers.applyChatHeadSanitization(headToken, 35, 0.8f, false, 720, 960, flags, alpha);
        assertTrue((flags[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCHABLE) != 0);
        assertTrue((flags[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_FOCUSABLE) != 0);
        assertEquals(0.0f, alpha[0], 0.001f);

        MessengerVoiceAndStoryHelpers.applyChatHeadSanitization(headToken, 35, 0.8f, true, 720, 960, flags, alpha);
        assertEquals(0, flags[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCHABLE);
        assertEquals(0, flags[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_FOCUSABLE);
        assertTrue((flags[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCH_MODAL) != 0);
        assertEquals(1.0f, alpha[0], 0.001f);

        // Plain-View passthrough touch proxy collapses to 0x0 / 0.0f alpha and restores saved dimensions on re-show
        Object proxyToken = new Object();
        int[] proxyFwh = { MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCH_MODAL, 720, 960 };
        float[] proxyAlpha = { 1.0f };
        MessengerVoiceAndStoryHelpers.applyChatHeadSanitization(proxyToken, 35, 0.8f, false, true, proxyFwh, proxyAlpha);
        assertEquals(0, proxyFwh[1]);
        assertEquals(0, proxyFwh[2]);
        assertEquals(0.0f, proxyAlpha[0], 0.001f);

        MessengerVoiceAndStoryHelpers.applyChatHeadSanitization(proxyToken, 35, 0.8f, true, true, proxyFwh, proxyAlpha);
        assertEquals(720, proxyFwh[1]);
        assertEquals(960, proxyFwh[2]);
        assertEquals(1.0f, proxyAlpha[0], 0.001f);
        assertTrue((proxyFwh[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCH_MODAL) != 0);

        MessengerVoiceAndStoryHelpers.clearSavedChatHeadState(proxyToken);

        // Repeated open/close/drag/keyboard cycles preserve FLAG_LAYOUT_NO_LIMITS & FLAG_ALT_FOCUSABLE_IM without drift
        final int FLAG_LAYOUT_NO_LIMITS = 0x00000200;
        final int FLAG_ALT_FOCUSABLE_IM = 0x00020000;
        Object cycleToken = new Object();
        int[] cfwh = { MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCH_MODAL | FLAG_LAYOUT_NO_LIMITS, 680, 920 };
        float[] calpha = { 1.0f };
        for (int i = 0; i < 10; i++) {
            MessengerVoiceAndStoryHelpers.applyChatHeadSanitization(cycleToken, 35, 0.8f, false, false, cfwh, calpha);
            assertEquals(0.0f, calpha[0], 0.001f);
            assertTrue((cfwh[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCHABLE) != 0);
            if ((i % 2) == 0) {
                cfwh[0] |= FLAG_ALT_FOCUSABLE_IM;
            } else {
                cfwh[0] &= ~FLAG_ALT_FOCUSABLE_IM;
            }
            MessengerVoiceAndStoryHelpers.applyChatHeadSanitization(cycleToken, 35, 0.8f, true, false, cfwh, calpha);
            assertEquals(0, cfwh[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCHABLE);
            assertEquals(0, cfwh[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_FOCUSABLE);
            assertTrue((cfwh[0] & MessengerVoiceAndStoryHelpers.CHAT_HEAD_FLAG_NOT_TOUCH_MODAL) != 0);
            assertTrue((cfwh[0] & FLAG_LAYOUT_NO_LIMITS) != 0);
            assertEquals((i % 2) == 0, (cfwh[0] & FLAG_ALT_FOCUSABLE_IM) != 0);
            assertEquals(680, cfwh[1]);
            assertEquals(920, cfwh[2]);
            assertEquals(1.0f, calpha[0], 0.001f);
        }
        MessengerVoiceAndStoryHelpers.clearSavedChatHeadState(cycleToken);
    }

    @Test
    public void waveVHelpersMiniChatBoundsExifScrubberVoiceSpeedMeteredDoubleBackAndThermalWork() {
        // 1. Mini Chat display-bounds rotation clamping
        int[] clampedOffScreen = MessengerWaveVHelpers.clampChatHeadCoordinates(
                2200, 1950, 160, 160, 1080, 2400, 120);
        assertEquals(960, clampedOffScreen[0]);
        assertEquals(1950, clampedOffScreen[1]);
        int[] clampedNeg = MessengerWaveVHelpers.clampChatHeadCoordinates(
                -500, -100, 160, 160, 1080, 2400, 120);
        assertEquals(0, clampedNeg[0]);
        assertEquals(0, clampedNeg[1]);
        // Fullscreen chat sheet stays untouched
        int[] fullSheet = MessengerWaveVHelpers.clampChatHeadCoordinates(
                0, 0, -1, -1, 1080, 2400, 120);
        assertEquals(0, fullSheet[0]);
        assertEquals(0, fullSheet[1]);

        // 2. Lossless JPEG GPS/EXIF scrubber preserves Orientation=6 and pixel scan while dropping GPS & COM
        byte[] fakeJpegWithGpsAndOrient6 = new byte[]{
                (byte) 0xFF, (byte) 0xD8,
                // APP1 Exif (length 42 = 0x002A): Big-Endian TIFF, IFD0 with 2 tags: Orientation=6 + GPS marker
                (byte) 0xFF, (byte) 0xE1, 0x00, 0x2E,
                'E', 'x', 'i', 'f', 0x00, 0x00,
                'M', 'M', 0x00, 0x2A, 0x00, 0x00, 0x00, 0x08,
                0x00, 0x02,
                0x01, 0x12, 0x00, 0x03, 0x00, 0x00, 0x00, 0x01, 0x00, 0x06, 0x00, 0x00,
                (byte) 0x88, 0x25, 0x00, 0x04, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x1A,
                0x00, 0x00, 0x00, 0x00,
                // COM comment segment ("GPS_SECRET")
                (byte) 0xFF, (byte) 0xFE, 0x00, 0x0C,
                'G', 'P', 'S', '_', 'S', 'E', 'C', 'R', 'E', 'T',
                // SOS + dummy entropy + EOI
                (byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x11, 0x22,
                (byte) 0xFF, (byte) 0xD9
        };
        // Disabled -> untouched
        MessengerSettings.markApplied(MessengerPatchFeature.PRE_SEND_EXIF_SCRUBBER.id);
        assertEquals(fakeJpegWithGpsAndOrient6, MessengerWaveVHelpers.scrubJpegBytesIfEnabled(fakeJpegWithGpsAndOrient6));
        // Enabled -> GPS & COM stripped, Orientation=6 preserved, SOS & EOI intact
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.PRE_SEND_EXIF_SCRUBBER, true);
        byte[] scrubbed = MessengerWaveVHelpers.scrubJpegBytesIfEnabled(fakeJpegWithGpsAndOrient6);
        assertTrue(scrubbed.length < fakeJpegWithGpsAndOrient6.length);
        assertFalse(new String(scrubbed).contains("GPS_SECRET"));
        assertEquals((byte) 0xFF, scrubbed[0]);
        assertEquals((byte) 0xD8, scrubbed[1]);
        assertEquals((byte) 0xFF, scrubbed[scrubbed.length - 2]);
        assertEquals((byte) 0xD9, scrubbed[scrubbed.length - 1]);
        // Confirm Orientation=6 survived inside minimal APP1
        boolean foundOrient6 = false;
        for (int i = 0; i < scrubbed.length - 10; i++) {
            if (scrubbed[i] == 0x01 && scrubbed[i + 1] == 0x12 && scrubbed[i + 9] == 0x06) {
                foundOrient6 = true;
                break;
            }
        }
        assertTrue("Lossless EXIF scrubber must preserve EXIF Orientation=6", foundOrient6);

        // 3. Voice playback speed memory ON/OFF (strictly scoped to active voice-note context)
        MessengerSettings.markApplied(MessengerPatchFeature.VOICE_SPEED_MEMORY.id);
        MessengerWaveVHelpers.markVoiceNotePlaybackActive();
        assertEquals(1.5f, MessengerWaveVHelpers.resolvePlaybackSpeed(1.5f), 0.001f);
        assertEquals(1.5f, MessengerWaveVHelpers.resolvePlaybackSpeed(1.0f), 0.001f);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.VOICE_SPEED_MEMORY, false);
        assertEquals(1.0f, MessengerWaveVHelpers.resolvePlaybackSpeed(1.0f), 0.001f);
        MessengerWaveVHelpers.clearVoiceNotePlaybackActive();

        // 4. Metered preload guard
        assertTrue(MessengerWaveVHelpers.shouldThrottleMeteredPrefetch(true, true, false));
        assertFalse(MessengerWaveVHelpers.shouldThrottleMeteredPrefetch(true, true, true));
        assertFalse(MessengerWaveVHelpers.shouldThrottleMeteredPrefetch(true, false, false));
        assertFalse(MessengerWaveVHelpers.shouldThrottleMeteredPrefetch(false, true, false));

        // 5. Double-back exit guard
        assertTrue(MessengerWaveVHelpers.shouldInterceptBackPressAt(true, true, true, 10_000L));
        assertFalse(MessengerWaveVHelpers.shouldInterceptBackPressAt(true, true, true, 11_200L));
        assertTrue(MessengerWaveVHelpers.shouldInterceptBackPressAt(true, true, true, 15_000L));
        assertFalse(MessengerWaveVHelpers.shouldInterceptBackPressAt(false, true, true, 15_500L));
        assertFalse(MessengerWaveVHelpers.shouldInterceptBackPressAt(true, false, true, 15_500L));

        // 6. Compact quote & timestamp classifiers + Thermal tier
        assertTrue(MessengerWaveVHelpers.isReplyQuoteResName("chat_quoted_message_body"));
        assertFalse(MessengerWaveVHelpers.isReplyQuoteResName("composer_edit_text"));
        assertTrue(MessengerWaveVHelpers.isTimestampCandidateText("", "10:42 PM"));
        assertTrue(MessengerWaveVHelpers.isTimestampCandidateText("message_timestamp_view", "Yesterday"));
        assertFalse(MessengerWaveVHelpers.isTimestampCandidateText("", "Hello world message"));
        assertEquals(0, MessengerWaveVHelpers.evaluateThermalThrottleTier(false, true, 4));
        assertEquals(1, MessengerWaveVHelpers.evaluateThermalThrottleTier(true, true, 0));
        assertEquals(2, MessengerWaveVHelpers.evaluateThermalThrottleTier(true, false, 3));
    }

    private static void writeSegment(java.io.ByteArrayOutputStream out, int marker, byte[] payload) throws Exception {
        int segLen = payload.length + 2;
        out.write(0xFF);
        out.write(marker);
        out.write((segLen >>> 8) & 0xFF);
        out.write(segLen & 0xFF);
        out.write(payload);
    }

    private static boolean containsBytes(byte[] haystack, byte[] needle) {
        if (haystack == null || needle == null || needle.length == 0 || haystack.length < needle.length) return false;
        outer:
        for (int i = 0; i <= haystack.length - needle.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) continue outer;
            }
            return true;
        }
        return false;
    }

    @Test
    public void exifScrubberStrictAllowlistHandlesOverflowProgressiveThumbnailTrailerAndOrientation() throws Exception {
        MessengerSettings.markApplied(MessengerPatchFeature.PRE_SEND_EXIF_SCRUBBER.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.PRE_SEND_EXIF_SCRUBBER, true);

        // 1. Adversarial 0x7FFFFFFF TIFF ifdOffset overflow inside APP1 MUST NOT fail open returning GPS bytes!
        java.io.ByteArrayOutputStream overflowJpeg = new java.io.ByteArrayOutputStream();
        overflowJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] malformedExifPayload = new byte[]{
                'E', 'x', 'i', 'f', 0x00, 0x00,
                'M', 'M', 0x00, 0x2A,
                0x7F, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, // ifdOffset = Integer.MAX_VALUE
                'G', 'P', 'S', '_', 'L', 'A', 'T', '_', 'S', 'E', 'C', 'R', 'E', 'T'
        };
        writeSegment(overflowJpeg, 0xE1, malformedExifPayload);
        overflowJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x11, 0x22, 0x33, 0x44, (byte) 0xFF, (byte) 0xD9});
        byte[] scrubbedOverflow = MessengerWaveVHelpers.scrubJpegBytesIfEnabled(overflowJpeg.toByteArray());
        assertNotNull(scrubbedOverflow);
        assertFalse("Malformed EXIF ifdOffset=0x7FFFFFFF must NEVER fail open with GPS payload",
                containsBytes(scrubbedOverflow, "GPS_LAT_SECRET".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
        assertEquals((byte) 0xFF, scrubbedOverflow[0]);
        assertEquals((byte) 0xD8, scrubbedOverflow[1]);
        assertEquals((byte) 0xFF, scrubbedOverflow[scrubbedOverflow.length - 2]);
        assertEquals((byte) 0xD9, scrubbedOverflow[scrubbedOverflow.length - 1]);
        assertTrue(containsBytes(scrubbedOverflow, new byte[]{0x33, 0x44}));

        // 2. Progressive multi-scan JPEG preserves multiple SOS scans + DHT/SOF2 while stripping post-SOS COM
        java.io.ByteArrayOutputStream progJpeg = new java.io.ByteArrayOutputStream();
        progJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        writeSegment(progJpeg, 0xC2, new byte[]{0x08, 0x00, 0x10, 0x00}); // SOF2 progressive
        writeSegment(progJpeg, 0xC4, new byte[]{0x01, 0x02}); // DHT 1
        // Scan 1 with byte stuffing (FF 00) and restart marker (FF D0)
        progJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, 0x04, (byte) 0xAA, (byte) 0xBB,
                0x11, (byte) 0xFF, 0x00, 0x22, (byte) 0xFF, (byte) 0xD0, 0x33});
        writeSegment(progJpeg, 0xC4, new byte[]{0x03, 0x04}); // DHT 2
        writeSegment(progJpeg, 0xFE, "POST_SOS_SECRET".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
        progJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, 0x04, (byte) 0xCC, (byte) 0xDD, 0x44, 0x55});
        progJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD9});
        byte[] scrubbedProg = MessengerWaveVHelpers.scrubJpegBytesLossless(progJpeg.toByteArray());
        assertNotNull(scrubbedProg);
        assertTrue(containsBytes(scrubbedProg, new byte[]{(byte) 0xFF, (byte) 0xC2, 0x00, 0x06, 0x08, 0x00, 0x10, 0x00}));
        assertTrue(containsBytes(scrubbedProg, new byte[]{0x11, (byte) 0xFF, 0x00, 0x22, (byte) 0xFF, (byte) 0xD0, 0x33}));
        assertTrue(containsBytes(scrubbedProg, new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, 0x04, (byte) 0xCC, (byte) 0xDD, 0x44, 0x55}));
        assertFalse(containsBytes(scrubbedProg, "POST_SOS_SECRET".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));

        // 3. JFIF embedded thumbnail stripped (Xthumb=0, Ythumb=0), ICC_PROFILE & Adobe preserved,
        //    XMP / IPTC / unknown APP3 / post-EOI trailer stripped, Little-Endian Orientation=8 preserved
        java.io.ByteArrayOutputStream fullJpeg = new java.io.ByteArrayOutputStream();
        fullJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xD8});
        byte[] jfifWithThumb = new byte[]{
                'J', 'F', 'I', 'F', 0x00, 0x01, 0x01, 0x00, 0x00, 0x01, 0x00, 0x01,
                0x02, 0x02, // Xthumb=2, Ythumb=2
                0x54, 0x48, 0x55, 0x4D, 0x42, 0x5F, 0x42, 0x59, 0x54, 0x45, 0x53, 0x21 // "THUMB_BYTES!"
        };
        writeSegment(fullJpeg, 0xE0, jfifWithThumb);
        byte[] leExifOrient8AndGps = new byte[]{
                'E', 'x', 'i', 'f', 0x00, 0x00,
                'I', 'I', 0x2A, 0x00, 0x08, 0x00, 0x00, 0x00,
                0x02, 0x00,
                0x12, 0x01, 0x03, 0x00, 0x01, 0x00, 0x00, 0x00, 0x08, 0x00, 0x00, 0x00, // Orientation = 8
                0x25, (byte) 0x88, 0x04, 0x00, 0x01, 0x00, 0x00, 0x00, 0x22, 0x00, 0x00, 0x00, // GPS IFD tag
                0x00, 0x00, 0x00, 0x00
        };
        writeSegment(fullJpeg, 0xE1, leExifOrient8AndGps);
        writeSegment(fullJpeg, 0xE1, "http://ns.adobe.com/xap/1.0/\0<xmp>LEAK</xmp>".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
        writeSegment(fullJpeg, 0xE2, "ICC_PROFILE\0\1\1DISPLAYP3".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
        writeSegment(fullJpeg, 0xE3, "UNKNOWN_VENDOR_APP3".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
        writeSegment(fullJpeg, 0xED, "Photoshop 3.0\0IPTC_SECRET".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
        writeSegment(fullJpeg, 0xEE, "Adobe\0\100\0\0\0\0\1".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
        fullJpeg.write(new byte[]{(byte) 0xFF, (byte) 0xDA, 0x00, 0x04, 0x10, 0x20, 0x77, (byte) 0x88, (byte) 0xFF, (byte) 0xD9});
        fullJpeg.write("MOTION_PHOTO_POST_EOI_TRAILER".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));

        byte[] scrubbedFull = MessengerWaveVHelpers.scrubJpegBytesLossless(fullJpeg.toByteArray());
        assertNotNull(scrubbedFull);
        // JFIF kept with len=16 and Xthumb=0, Ythumb=0, thumbnail bytes stripped
        assertTrue(containsBytes(scrubbedFull, new byte[]{
                (byte) 0xFF, (byte) 0xE0, 0x00, 16,
                'J', 'F', 'I', 'F', 0x00, 0x01, 0x01, 0x00, 0x00, 0x01, 0x00, 0x01, 0x00, 0x00
        }));
        assertFalse(containsBytes(scrubbedFull, "THUMB_BYTES!".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
        // ICC_PROFILE & Adobe preserved
        assertTrue(containsBytes(scrubbedFull, "DISPLAYP3".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
        assertTrue(containsBytes(scrubbedFull, "Adobe".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
        // Orientation=8 preserved in minimal sanitized EXIF; GPS tag stripped
        assertTrue(containsBytes(scrubbedFull, new byte[]{0x01, 0x12, 0x00, 0x03, 0x00, 0x00, 0x00, 0x01, 0x00, 0x08}));
        assertFalse(containsBytes(scrubbedFull, new byte[]{(byte) 0x88, 0x25}));
        assertFalse(containsBytes(scrubbedFull, new byte[]{0x25, (byte) 0x88}));
        // XMP, IPTC, unknown APP3, and post-EOI trailer stripped
        assertFalse(containsBytes(scrubbedFull, "LEAK".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
        assertFalse(containsBytes(scrubbedFull, "IPTC_SECRET".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
        assertFalse(containsBytes(scrubbedFull, "UNKNOWN_VENDOR_APP3".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
        assertFalse(containsBytes(scrubbedFull, "MOTION_PHOTO_POST_EOI_TRAILER".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
        assertEquals((byte) 0xFF, scrubbedFull[scrubbedFull.length - 2]);
        assertEquals((byte) 0xD9, scrubbedFull[scrubbedFull.length - 1]);

        // 4. Structurally invalid JPEGs (0x00 marker outside scan, stray non-0xFF) rejected strictly
        assertNull(MessengerWaveVHelpers.scrubJpegBytesLossless(
                new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00, (byte) 0xFF, (byte) 0xDA, 0x00, 0x02, (byte) 0xFF, (byte) 0xD9}));
        assertNull(MessengerWaveVHelpers.scrubJpegBytesLossless(
                new byte[]{(byte) 0xFF, (byte) 0xD8, 0x12, 0x34, (byte) 0xFF, (byte) 0xD9}));

        // 5. Atomic file replacement cleans file without leaving sibling temp files, and rejects symlinks
        java.nio.file.Path tmpDir = java.nio.file.Files.createTempDirectory("zaxor_msg_exif_test");
        try {
            java.io.File jpegFile = new java.io.File(tmpDir.toFile(), "photo.jpg");
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(jpegFile)) {
                fos.write(fullJpeg.toByteArray());
            }
            assertTrue(MessengerWaveVHelpers.scrubJpegFileLossless(jpegFile));
            byte[] onDisk = java.nio.file.Files.readAllBytes(jpegFile.toPath());
            assertFalse(containsBytes(onDisk, "MOTION_PHOTO_POST_EOI_TRAILER".getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)));
            assertEquals("No stale temp files left behind", 1, tmpDir.toFile().listFiles().length);

            try {
                java.io.File targetFile = new java.io.File(tmpDir.toFile(), "target.jpg");
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(targetFile)) {
                    fos.write(fullJpeg.toByteArray());
                }
                java.nio.file.Path linkPath = tmpDir.resolve("link.jpg");
                java.nio.file.Files.createSymbolicLink(linkPath, targetFile.toPath());
                assertFalse("Symlink must be rejected", MessengerWaveVHelpers.scrubJpegFileLossless(linkPath.toFile()));
            } catch (UnsupportedOperationException | java.io.IOException | SecurityException ignoredOnRestrictedOs) {
                // Unprivileged Windows environments without Developer Mode may disallow symlink creation
            }
        } finally {
            java.io.File[] files = tmpDir.toFile().listFiles();
            if (files != null) {
                for (java.io.File f : files) {
                    //noinspection ResultOfMethodCallIgnored
                    f.delete();
                }
            }
            //noinspection ResultOfMethodCallIgnored
            tmpDir.toFile().delete();
        }
    }

    @Test
    public void miniChatGravityAwareClampingAndUpdateLayoutDetachCleanupWork() {
        // TOP | LEFT & 0 default clamp into [0, maxX] and [0, maxY]
        int[] leftTop = MessengerWaveVHelpers.clampChatHeadCoordinates(
                -50, -30, 160, 160, 1080, 2400, 120, android.view.Gravity.TOP | android.view.Gravity.LEFT);
        assertEquals(0, leftTop[0]);
        assertEquals(0, leftTop[1]);

        int[] startDefault = MessengerWaveVHelpers.clampChatHeadCoordinates(
                2200, 2600, 160, 160, 1080, 2400, 120, android.view.Gravity.START);
        assertEquals(960, startDefault[0]);
        assertEquals(2280, startDefault[1]);

        // CENTER clamps symmetrically to [-halfW, +halfW] and [-halfH, +halfH]
        int[] centerValid = MessengerWaveVHelpers.clampChatHeadCoordinates(
                -300, -400, 160, 160, 1080, 2400, 120, android.view.Gravity.CENTER);
        assertEquals(-300, centerValid[0]);
        assertEquals(-400, centerValid[1]);

        int[] centerExtreme = MessengerWaveVHelpers.clampChatHeadCoordinates(
                -900, 1900, 160, 160, 1080, 2400, 120, android.view.Gravity.CENTER);
        assertEquals(-540, centerExtreme[0]);
        assertEquals(1200, centerExtreme[1]);

        // RIGHT / END and BOTTOM negative offsets are preserved without corruption
        int[] rightBottom = MessengerWaveVHelpers.clampChatHeadCoordinates(
                -120, -90, 160, 160, 1080, 2400, 120, android.view.Gravity.RIGHT | android.view.Gravity.BOTTOM);
        assertEquals(-120, rightBottom[0]);
        assertEquals(-90, rightBottom[1]);

        int[] endTop = MessengerWaveVHelpers.clampChatHeadCoordinates(
                -75, 2900, 160, 160, 1080, 2400, 120, android.view.Gravity.END | android.view.Gravity.TOP);
        assertEquals(-75, endTop[0]);
        assertEquals(2280, endTop[1]);

        // safeUpdateChatHeadLayout MUST attach detach cleanup listener and clear saved state on detach
        final java.util.List<android.view.View.OnAttachStateChangeListener> listeners = new java.util.ArrayList<>();
        android.view.View fakeOverlay = new android.view.View(null) {
            @Override
            public void addOnAttachStateChangeListener(OnAttachStateChangeListener listener) {
                listeners.add(listener);
            }

            @Override
            public int getVisibility() {
                return android.view.View.GONE;
            }
        };
        android.view.ViewManager fakeVm = new android.view.ViewManager() {
            @Override public void addView(android.view.View view, android.view.ViewGroup.LayoutParams params) {}
            @Override public void updateViewLayout(android.view.View view, android.view.ViewGroup.LayoutParams params) {}
            @Override public void removeView(android.view.View view) {}
        };
        android.view.WindowManager.LayoutParams lp = new android.view.WindowManager.LayoutParams();
        lp.type = MessengerVoiceAndStoryHelpers.CHAT_HEAD_TYPE_OVERLAY;
        lp.width = 720;
        lp.height = 960;

        MessengerVoiceAndStoryHelpers.safeUpdateChatHeadLayout(fakeVm, fakeOverlay, lp);
        assertEquals("safeUpdateChatHeadLayout must register detach cleanup listener once", 1, listeners.size());
        assertTrue(MessengerVoiceAndStoryHelpers.hasSavedChatHeadStateForTest(fakeOverlay));

        // Second update does not duplicate listener
        MessengerVoiceAndStoryHelpers.safeUpdateChatHeadLayout(fakeVm, fakeOverlay, lp);
        assertEquals(1, listeners.size());

        // Detaching clears saved overlay state cleanly
        listeners.get(0).onViewDetachedFromWindow(fakeOverlay);
        assertFalse(MessengerVoiceAndStoryHelpers.hasSavedChatHeadStateForTest(fakeOverlay));
    }

    @Test
    public void voiceSpeedMemoryStrictlyScopesToVoiceNotesAndNeverAcceleratesVideos() {
        MessengerSettings.markApplied(MessengerPatchFeature.VOICE_SPEED_MEMORY.id);
        MessengerSettings.setFeatureEnabled(MessengerPatchFeature.VOICE_SPEED_MEMORY, true);
        MessengerWaveVHelpers.setRememberedVoiceSpeed(1.75f);

        // Non-voice video / Reels / Stories: voice context NOT armed -> speed NEVER altered!
        assertFalse(MessengerWaveVHelpers.isVoiceNotePlaybackContextActiveAt(10_000L));
        assertEquals(1.0f, MessengerWaveVHelpers.resolvePlaybackSpeedAt(1.0f, 10_000L), 0.001f);
        assertEquals(1.25f, MessengerWaveVHelpers.resolvePlaybackSpeedAt(1.25f, 10_000L), 0.001f);
        assertEquals("Video speed change must not overwrite saved voice speed",
                1.75f, MessengerWaveVHelpers.getRememberedVoiceSpeed(), 0.001f);

        // Active voice-note context armed -> reapplies remembered speed and records new voice speed
        MessengerWaveVHelpers.markVoiceNotePlaybackActiveAt(10_000L);
        assertTrue(MessengerWaveVHelpers.isVoiceNotePlaybackContextActiveAt(15_000L));
        assertEquals(1.75f, MessengerWaveVHelpers.resolvePlaybackSpeedAt(1.0f, 15_000L), 0.001f);
        assertEquals(2.0f, MessengerWaveVHelpers.resolvePlaybackSpeedAt(2.0f, 16_000L), 0.001f);
        assertEquals(2.0f, MessengerWaveVHelpers.getRememberedVoiceSpeed(), 0.001f);

        // Bounded playback window expiry -> subsequent video playback is NOT accelerated
        assertFalse(MessengerWaveVHelpers.isVoiceNotePlaybackContextActiveAt(45_000L));
        assertEquals(1.0f, MessengerWaveVHelpers.resolvePlaybackSpeedAt(1.0f, 45_000L), 0.001f);

        // Explicit disarm (stop/release or video start) immediately restores normal video speed
        MessengerWaveVHelpers.markVoiceNotePlaybackActiveAt(50_000L);
        assertTrue(MessengerWaveVHelpers.isVoiceNotePlaybackContextActiveAt(51_000L));
        MessengerWaveVHelpers.clearVoiceNotePlaybackActive();
        assertFalse(MessengerWaveVHelpers.isVoiceNotePlaybackContextActiveAt(51_000L));
        assertEquals(1.0f, MessengerWaveVHelpers.resolvePlaybackSpeedAt(1.0f, 51_000L), 0.001f);
    }
}
