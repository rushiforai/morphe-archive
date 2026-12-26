/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import java.util.Collections;
import java.util.HashSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResearchLabTest {
    @Test public void appliedDependenciesAreRequiredTogether() {
        HashSet<String> ids = new HashSet<>();
        assertFalse(LabRequirements.supports("lab901_only_marked", ids));
        ids.add("compact-inbox-layout");
        assertTrue(LabRequirements.supports("lab901_mark_rows", ids));
        assertFalse(LabRequirements.supports("lab901_only_marked", ids));
        ids.add("inbox-filter-chips");
        assertTrue(LabRequirements.supports("lab901_only_marked", ids));
        assertFalse(LabRequirements.supports("lab901_unknown", ids));
        assertFalse(LabRequirements.supports("lab901_watch_audio", Collections.singleton("call-recording")));
    }
    @Test public void speakerPreferenceRequiresAnIdentifiedSoloWatch() {
        int watch = android.bluetooth.BluetoothClass.Device.WEARABLE_WRIST_WATCH;
        int sco = android.media.AudioDeviceInfo.TYPE_BLUETOOTH_SCO;
        assertTrue(DeviceTools.watchOnly(sco, watch, false));
        assertTrue(DeviceTools.watchOnly(android.media.AudioDeviceInfo.TYPE_BLE_HEADSET, watch, false));
        assertFalse(DeviceTools.watchOnly(sco, watch, true));
        assertFalse(DeviceTools.watchOnly(sco, 0, false));
        assertFalse(DeviceTools.watchOnly(android.media.AudioDeviceInfo.TYPE_WIRED_HEADSET, watch, false));
    }
    @Test public void chatPhotoPolicyRequiresBothBindingsAndRejectsUnrelatedSources() {
        HashSet<String> ids = new HashSet<>();
        String key = "lab901d_chatphoto";
        assertFalse(LabRequirements.supports(key, ids));
        ids.add("send-photos-in-original-quality");
        assertFalse(LabRequirements.supports(key, ids));
        ids.add("local-message-reminders");
        assertTrue(LabRequirements.supports(key, ids));
        ids.remove("send-photos-in-original-quality");
        assertFalse(LabRequirements.supports(key, ids));
        assertEquals(0, ChatPhotoPolicy.camera("chat", "ms_msg_photo_full"));
        assertEquals(0, ChatPhotoPolicy.camera("chat", null));
        assertEquals(0, ChatPhotoPolicy.paste(null, 50));
        assertEquals(0, ChatPhotoPolicy.paste(new Object(), 49));
        assertEquals(0, ChatPhotoPolicy.mode(-1));
        assertEquals(0, ChatPhotoPolicy.mode(3));
        assertEquals(1, ChatPhotoPolicy.mode(1));
        assertEquals(2, ChatPhotoPolicy.mode(2));
        String first = Studio.key("chatphoto", "one", "a");
        assertNotNull(first);
        assertNotEquals(first, Studio.key("chatphoto", "two", "a"));
        assertNotEquals(first, Studio.key("chatphoto", "one", "b"));
        assertNull(Studio.key("chatphoto", "0", "a"));
    }
    @Test public void thumbnailStripOnlyHidesWhenExplicitlyEnabledAndActive() {
        assertFalse(LabRequirements.supports("lab901e_strip", Collections.emptySet()));
        assertTrue(LabRequirements.supports("lab901e_strip", Collections.singleton("hidden-zalo-features")));
        for (boolean original : new boolean[]{true, false}) {
            assertEquals(original, LocalPolicy.retainHint(original, false, false));
            assertEquals(original, LocalPolicy.retainHint(original, true, true));
            assertFalse(LocalPolicy.retainHint(original, true, false));
            assertEquals(original, app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyBool(
                "ENABLE_CHAT_PHOTO_SLIDER", original));
            assertEquals(original, app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyBool(
                "ENABLE_CHAT_PHOTO_SLIDER_EXTRA", original));
        }
    }
    @Test public void pasteSuggestionsAndViewerUseIndependentExactKeys() {
        assertEquals("strip", LocalPolicy.hintOption("ENABLE_CHAT_PHOTO_SLIDER"));
        assertEquals("paste_hint", LocalPolicy.hintOption("ENABLE_PASTEBOARD_SUGGESTION"));
        assertNull(LocalPolicy.hintOption("ENABLE_PASTEBOARD_SUGGESTION_EXTRA"));
        assertNull(LocalPolicy.hintOption("ENABLE_PARSE_LINK_PREVIEW_CLIENT"));
        assertFalse(LabRequirements.supports("lab901e_paste_hint", Collections.emptySet()));
        assertTrue(LabRequirements.supports("lab901e_paste_hint", Collections.singleton("hidden-zalo-features")));
        assertTrue(app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyBool("ENABLE_PASTEBOARD_SUGGESTION", true));
        assertFalse(app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyBool("ENABLE_PASTEBOARD_SUGGESTION", false));
    }
    @Test public void birthdayDecorationsDoNotControlContactsOrReminders() {
        String prefix = "contacttab@birthdayhub@enable_";
        assertEquals("birthday_banner", LocalPolicy.birthdayOption(prefix + "banner_tab_chat"));
        assertEquals("birthday_badge", LocalPolicy.birthdayOption(prefix + "icon_bd_tab_chat"));
        assertNull(LocalPolicy.birthdayOption(prefix + "reddot_tab_contacts"));
        assertNull(LocalPolicy.birthdayOption(prefix + "banner_tab_chat_extra"));
        assertNull(LocalPolicy.birthdayOption("features@contacttab@enable_birthday_hub"));
        for (String suffix : new String[]{"banner_tab_chat", "icon_bd_tab_chat"}) {
            for (int host : new int[]{-1, 0, 1, 2}) {
                assertEquals(host, app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterInt(prefix + suffix, host));
            }
        }
    }

    @Test public void galleryAndCameraMotionUseSeparateNativePreferences() {
        String gallery = "ENABLE_GALLERY_PICKER_WHEN_OPENING_CAMERA_CHAT";
        String motion = "ENABLE_ANIM_JUMP_CAMERA_ICON";
        assertEquals("camera_gallery", LocalPolicy.cameraOption(gallery));
        assertEquals("camera_motion", LocalPolicy.cameraOption(motion));
        assertNull(LocalPolicy.cameraOption(gallery + "_EXTRA"));
        assertNull(LocalPolicy.cameraOption("ENABLE_CAMERA_IMMERSIVE_STICKY_MODE"));
        for (boolean host : new boolean[]{true, false}) {
            assertTrue(LocalPolicy.cameraResult(LocalPolicy.cameraOption(gallery), host, true));
            assertFalse(LocalPolicy.cameraResult(LocalPolicy.cameraOption(motion), host, true));
            for (String key : new String[]{gallery, motion}) {
                assertEquals(host, LocalPolicy.cameraResult(LocalPolicy.cameraOption(key), host, false));
                assertEquals(host, app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyBool(key, host));
            }
        }
        for (String id : new String[]{"camera_gallery", "camera_motion", "birthday_banner", "birthday_badge"}) {
            assertFalse(LabRequirements.supports("lab901e_" + id, Collections.emptySet()));
            assertTrue(LabRequirements.supports("lab901e_" + id, Collections.singleton("hidden-zalo-features")));
        }
    }

    @Test public void notificationPreviewControlsAreIndependentAndSuppressionOnly() {
        String[] kinds = {"PICTURE", "VIDEO", "STICKER"};
        String[] options = {"hide_picture", "hide_video", "hide_sticker"};
        for (int i = 0; i < kinds.length; i++) {
            String key = "ENABLE_SHOW_PREVIEW_" + kinds[i] + "_NOTI";
            assertEquals(options[i], LocalPolicy.previewOption(key));
            assertNull(LocalPolicy.previewOption(key + "_EXTRA"));
            String pref = "lab901e_" + options[i];
            assertFalse(LabRequirements.supports(pref, Collections.singleton("notification-privacy-shield")));
            assertTrue(LabRequirements.supports(pref, Collections.singleton("hidden-zalo-features")));
            for (int original : new int[]{-1, 0, 1, 2}) {
                assertEquals(original, LocalPolicy.previewResult(original, false));
                assertEquals(original == 1 ? 0 : original, LocalPolicy.previewResult(original, true));
                assertEquals(original, app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyInt(key, original));
            }
        }
        assertNull(LocalPolicy.previewOption("ENABLE_SHOW_PREVIEW_TEXT_NOTI"));
    }

    @Test public void storyMotionIsScopedToTheViewerAndRequiresLab() {
        assertEquals("story_motion", LocalPolicy.hintOption("ENABLE_ANIMATION_STORY_VIEWER"));
        assertNull(LocalPolicy.hintOption("ENABLE_ANIMATION_STORY_VIEWER_EXTRA"));
        assertFalse(LabRequirements.supports("lab901e_story_motion", Collections.emptySet()));
        assertTrue(LabRequirements.supports("lab901e_story_motion", Collections.singleton("hidden-zalo-features")));
        for (boolean original : new boolean[]{true, false}) {
            assertEquals(original, app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyBool(
                "ENABLE_ANIMATION_STORY_VIEWER", original));
        }
    }

    @Test public void editorAndFeedOnlyAcceptTheExactCurrentAccount() {
        String brush = "ENABLE_PHOTO_EDIT_DOODLE_BLUR_123";
        String feed = "ENABLE_PRELOAD_PHOTO_DETAILS_VIEWFULL_123";
        assertEquals("blur_brush", LocalPolicy.photoOption(brush, "123"));
        assertEquals("no_adjacent", LocalPolicy.photoOption(feed, "123"));
        for (String owner : new String[]{null, "", "0", "12", "0123", "%s", "1234", " 123"}) {
            assertNull(LocalPolicy.photoOption(brush, owner));
            assertNull(LocalPolicy.photoOption(feed, owner));
        }
        assertNull(LocalPolicy.photoOption(brush + "_other", "123"));
        assertNull(LocalPolicy.photoOption("ENABLE_PHOTO_EDIT_DOODLE_BLUR_%s", "%s"));
        for (boolean original : new boolean[]{false, true}) {
            assertTrue(LocalPolicy.photoResult("blur_brush", original, true));
            assertFalse(LocalPolicy.photoResult("no_adjacent", original, true));
            assertEquals(original, LocalPolicy.photoResult(null, original, true));
            for (String option : new String[]{"blur_brush", "no_adjacent"}) {
                assertEquals(original, LocalPolicy.photoResult(option, original, false));
                assertFalse(LabRequirements.supports("lab901e_" + option, Collections.emptySet()));
                assertTrue(LabRequirements.supports("lab901e_" + option, Collections.singleton("hidden-zalo-features")));
            }
            assertEquals(original, app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyBool(brush, original));
            assertEquals(original, app.zaxor.extension.zalo.extras.ZaloRemoteConfig.filterLegacyBool(feed, original));
        }
    }
    @Test public void midnightAndMeteredFallback() {
        assertTrue(LocalPolicy.hours(22, 22, 7));
        assertTrue(LocalPolicy.hours(6, 22, 7));
        assertFalse(LocalPolicy.hours(7, 22, 7));
        assertFalse(LocalPolicy.hours(8, 8, 8));
        assertEquals("original", LocalPolicy.qualityFor(true, true, false));
        assertEquals("default", LocalPolicy.qualityFor(true, false, false));
        assertEquals("default", LocalPolicy.qualityFor(true, true, true));
        assertNull(LocalPolicy.qualityFor(false, false, false));
    }
    @Test public void delayedSendExpiresAndDoesNotCaptureCommands() {
        assertFalse(ComposerTools.eligible("/txt hello"));
        assertFalse(ComposerTools.eligible("/hen 5 hello"));
        assertFalse(ComposerTools.due(99, 100));
        assertTrue(ComposerTools.due(100, 100));
        assertFalse(ComposerTools.due(1301, 100));
        assertEquals("hello", ConversationTools.payload("/txt hello"));
        assertNull(ConversationTools.payload("😀".repeat(999)));
        assertNotNull(ConversationTools.payload("😀".repeat(1000)));
    }
    @Test public void localIdsAreScopedAndUnknownFlagsUnchanged() {
        assertNotEquals(ConversationTools.token("a", "bc"), ConversationTools.token("ab", "c"));
        assertNull(ConversationTools.token("0", "a"));
        assertEquals(7, Studio.setting("unknown", 7, true));
        assertEquals(7, Studio.setting("contacttab@max_speed_dial", 7, false));
        assertEquals(50, Studio.setting("contacttab@max_speed_dial", 7, true));
        assertEquals(80, Studio.setting("contacttab@max_speed_dial", 80, true));
    }
    @Test public void localPhotoComparisonBoundsDecodeWork() {
        assertEquals(0, PhotoBatch.sample(0, 1));
        assertEquals(0, PhotoBatch.sample(Integer.MAX_VALUE, 2));
        assertEquals(0, PhotoBatch.sample(12000, 12000));
        assertEquals(1, PhotoBatch.sample(768, 768));
        assertEquals(2, PhotoBatch.sample(769, 1));
        assertEquals(8, PhotoBatch.sample(3024, 4032));
        for (int edge = 1; edge <= 32768; edge++) {
            int step = PhotoBatch.sample(edge, 1);
            assertEquals(step, PhotoBatch.sample(1, edge));
            assertEquals(1, Integer.bitCount(step));
            assertTrue(edge <= step * 768);
            assertTrue(step == 1 || edge > step * 384);
        }
    }
    @Test public void photoExportLimitsAndConversationIsolation() {
        assertFalse(LabRequirements.supports("lab901d_photos", Collections.emptySet()));
        assertTrue(LabRequirements.supports("lab901d_photos", Collections.singleton("offline-chat-exporter")));
        assertNull(PhotoBatch.folder("", "chat"));
        assertNotEquals(PhotoBatch.folder("a", "b"), PhotoBatch.folder("b", "a"));
        assertTrue(PhotoBatch.folder("a", "../../private").matches("Download/Zalo/Chat-[a-zA-Z0-9_-]{16}"));
        assertEquals(".jpg", PhotoBatch.suffix("image/jpeg"));
        assertNull(PhotoBatch.suffix("text/plain"));
        assertNull(PhotoBatch.suffix(null));
        assertFalse(PhotoBatch.validSize(0));
        assertTrue(PhotoBatch.validSize(40L * 1024 * 1024));
        assertFalse(PhotoBatch.validSize(40L * 1024 * 1024 + 1));
    }
}
