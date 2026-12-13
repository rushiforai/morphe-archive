package app.zaxor.extension.zalo.buglog;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.Test;

public class PatchTest {
    /** The patch sources, relative to this module (Gradle runs unit tests from the module directory). */
    private static final File PATCH_SOURCES = new File("../../patches/src/main/kotlin/app/zaxor/patches/zalo");
    private static final Pattern PATCH_NAME = Pattern.compile(
        "(?<![\\w.])patch\\(\\s*name\\s*=\\s*\"([^\"]+)\"");
    private static final Pattern REGISTER_APPLIED = Pattern.compile(
        "registerApplied\\(\\s*PatchId\\.([A-Z0-9_]+)");
    private static final Pattern PATCH_ID_CONST = Pattern.compile(
        "const\\s+val\\s+([A-Z0-9_]+)\\s*=\\s*\"([a-z0-9-]+)\"");

    static String kebab(String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }

    @Test
    public void idsAreUniqueKebabCase() {
        Set<String> ids = new HashSet<>();
        for (Patch patch : Patch.values()) {
            assertTrue(patch.id, patch.id.matches("[a-z0-9]+(-[a-z0-9]+)*"));
            assertTrue("duplicate " + patch.id, ids.add(patch.id));
            assertEquals(patch.id.toUpperCase(Locale.ROOT).replace('-', '_'), patch.name());
        }
    }

    @Test
    public void everyNamedPatchHasAConstantAndViceVersa() throws IOException {
        File[] sources = PATCH_SOURCES.listFiles((dir, name) -> name.endsWith(".kt"));
        assertNotNull("patch sources not found at " + PATCH_SOURCES.getAbsolutePath(), sources);
        Set<String> namedPatches = new TreeSet<>();
        Set<String> registeredConsts = new TreeSet<>();
        Set<String> registryIds = new TreeSet<>();
        for (File source : sources) {
            String content = new String(Files.readAllBytes(source.toPath()), StandardCharsets.UTF_8);
            Matcher nameMatcher = PATCH_NAME.matcher(content);
            while (nameMatcher.find()) namedPatches.add(nameMatcher.group(1));
            Matcher regMatcher = REGISTER_APPLIED.matcher(content);
            while (regMatcher.find()) registeredConsts.add(regMatcher.group(1));
            if ("BugLogRegistry.kt".equals(source.getName())) {
                Matcher idMatcher = PATCH_ID_CONST.matcher(content);
                while (idMatcher.find()) {
                    if (!"CORE".equals(idMatcher.group(1))) {
                        registryIds.add(idMatcher.group(2));
                    }
                }
            }
        }
        assertTrue("no patch names found", namedPatches.size() > 10);
        Set<String> fromEnumIds = new TreeSet<>();
        Set<String> fromEnumConsts = new TreeSet<>();
        for (Patch patch : Patch.values()) {
            if (patch != Patch.CORE) {
                fromEnumIds.add(patch.id);
                fromEnumConsts.add(patch.name());
            }
        }
        assertEquals("Expected 61 modular Zalo Studio & Feature patches (56 default ON, 5 opt-in OFF)", 61, namedPatches.size());
        assertEquals("BugLogRegistry PatchId ids must match Patch enum 1-to-1", fromEnumIds, registryIds);
        // S3 Chat File Keeper (MediaVaultPatch.kt) was permanently retired in favor of local offline AES-256-GCM (.kxv) Vault.
        Set<String> expectedRegistered = new TreeSet<>(fromEnumConsts);
        expectedRegistered.remove("CHAT_FILE_KEEPER");
        assertEquals("Every active Patch enum constant must be registered via registerApplied(PatchId.*)", expectedRegistered, registeredConsts);
    }

    @Test
    public void everyPatchHasABreadcrumb() throws ReflectiveOperationException {
        for (Patch patch : Patch.values()) {
            if (patch == Patch.CORE) continue;
            String[] parts = patch.id.split("-");
            StringBuilder name = new StringBuilder(parts[0]);
            for (int index = 1; index < parts.length; index++) {
                name.append(Character.toUpperCase(parts[index].charAt(0))).append(parts[index].substring(1));
            }
            Method method = Hits.class.getMethod(name.toString());
            assertTrue(Modifier.isStatic(method.getModifiers()));
            assertEquals(void.class, method.getReturnType());
        }
    }

    @Test
    public void ownerLookup() {
        assertEquals(Patch.HIDE_READ_RECEIPTS, Patch.ownerOf("app.zaxor.extension.zalo.chat.MarkAsRead", "x"));
        assertEquals(Patch.HIDE_TEXT_TYPING, Patch.ownerOf("app.zaxor.extension.zalo.chat.ChatOptions", "isTypingHidden"));
        assertEquals(Patch.CORE, Patch.ownerOf("app.zaxor.extension.zalo.chat.ChatOptions", "unknown"));
        assertEquals(Patch.CALL_RECORDING, Patch.ownerOf("app.zaxor.extension.zalo.call.RecordingSaver$Job", "run"));
        assertEquals(Patch.BUG_LOG, Patch.ownerOf("app.zaxor.extension.zalo.buglog.ZaxorLog", "i"));
        assertEquals(Patch.CORE, Patch.ownerOf("app.zaxor.extension.zalo.settings.ZaxorSettingsPage", "show"));
        assertEquals(null, Patch.ownerOf("com.zing.zalo.MainApplication", "onCreate"));
        assertEquals(Patch.SAVE_MEDIA, Patch.byId("save-media"));

        // Verify every public static helper in ZaxorExtras maps to its owning Patch (never Patch.CORE).
        String extrasClass = app.zaxor.extension.zalo.extras.ZaxorExtras.class.getName();
        for (Method m : app.zaxor.extension.zalo.extras.ZaxorExtras.class.getDeclaredMethods()) {
            if (Modifier.isPublic(m.getModifiers()) && Modifier.isStatic(m.getModifiers())) {
                Patch owner = Patch.ownerOf(extrasClass, m.getName());
                assertNotNull("missing owner for ZaxorExtras#" + m.getName(), owner);
                assertTrue("ZaxorExtras#" + m.getName() + " fell back to CORE", owner != Patch.CORE);
            }
        }
        assertEquals(Patch.BLOCK_RATING_PROMPTS, Patch.ownerOf(extrasClass, "filterRatingPromptFlag"));
        assertEquals(Patch.EXPAND_MULTI_SELECT_LIMIT, Patch.ownerOf(extrasClass, "expandLimit"));
        assertEquals(Patch.CLEAN_GLOBAL_SEARCH, Patch.ownerOf(extrasClass, "filterSearchTrendingJson"));
        assertEquals(Patch.BOOST_CALL_VOLUME, Patch.ownerOf(extrasClass, "boostCallVolumeFlag"));
        assertEquals(Patch.CUSTOM_CHAT_TEXT_COLOR, Patch.ownerOf("app.zaxor.extension.zalo.appearance.ChatTextColor", "drawLayout"));
        assertEquals(Patch.CUSTOM_CHAT_TEXT_COLOR, Patch.ownerOf("app.zaxor.extension.zalo.appearance.ChatTextColor", "drawBubble"));
        assertEquals(Patch.HIGH_QUALITY_VOICE_MESSAGES, Patch.ownerOf(extrasClass, "overrideVoiceBitRate"));
        assertEquals(Patch.DISABLE_BUILT_IN_DOH, Patch.ownerOf(extrasClass, "isBuiltInDohDisabled"));
        assertEquals(Patch.UNLOCK_CHAT_LABELS, Patch.ownerOf(extrasClass, "unlockChatLabelFilterMode"));
        assertEquals(Patch.ENABLE_GROUP_NICKNAMES, Patch.ownerOf(extrasClass, "isGroupNicknamesEnabled"));
        assertEquals(Patch.RESTORE_PROFILE_MUSIC, Patch.ownerOf(extrasClass, "restoreProfileMusicEnable"));
        assertEquals(Patch.CUSTOM_APP_FONT_SCALE, Patch.ownerOf(extrasClass, "customAppFontScaleOrZero"));
        assertEquals(Patch.BLOCK_BACKGROUND_TRACKERS, Patch.ownerOf(extrasClass, "filterBackgroundTrackerFlag"));
        assertEquals(Patch.DISABLE_AUTO_SHARE_PROFILE_UPDATES, Patch.ownerOf(extrasClass, "filterAutoShareProfileFlag"));
        assertEquals(Patch.DISABLE_TIMELINE_PRECACHE_AND_RELOAD, Patch.ownerOf(extrasClass, "filterTimelinePrecacheFlag"));
        assertEquals(Patch.ENHANCE_VIDEO_CALLS, Patch.ownerOf(extrasClass, "enableVideoCallFeature"));
        assertEquals(Patch.ENHANCE_VIDEO_CALLS, Patch.ownerOf("app.zaxor.extension.zalo.call.VideoCallBeautyFilter", "rewriteFragmentShader"));
        assertEquals(Patch.UNLOCK_MY_CLOUD_HIDE_AND_PINNING, Patch.ownerOf(extrasClass, "unlockMyCloudHideAndPinFlag"));
        assertEquals(Patch.ENABLE_E2EE_EVERYWHERE, Patch.ownerOf(extrasClass, "overrideE2eeGate"));
        assertEquals(Patch.SHARE_HIDDEN_STICKER_PACKS, Patch.ownerOf(extrasClass, "filterHiddenStickerPackFlag"));
        assertEquals(Patch.ONE_TAP_GHOST_MODE, Patch.ownerOf("app.zaxor.extension.zalo.chat.GhostMode", "setEnabled"));
        assertEquals(Patch.FORCE_HIGH_REFRESH_RATE, Patch.ownerOf("app.zaxor.extension.zalo.ui.HighRefreshRate", "install"));
        assertEquals(Patch.NOTIFICATION_PRIVACY_SHIELD, Patch.ownerOf("app.zaxor.extension.zalo.messages.NotificationPrivacyShield", "apply"));
        assertEquals(Patch.CUSTOM_CHAT_WALLPAPER, Patch.ownerOf("app.zaxor.extension.zalo.appearance.ChatWallpaper", "apply"));
        assertEquals(Patch.BLOCK_ZALO_TRACKING_ENDPOINTS, Patch.ownerOf(extrasClass, "filterZaloApiUrl"));
        assertEquals(Patch.HOLD_STORIES_AT_END, Patch.ownerOf(extrasClass, "isHoldStoriesAtEndEnabled"));
        assertEquals(Patch.RESTORE_DEV_TOOLS_MENU, Patch.ownerOf(extrasClass, "applyDevToolsMenu"));
        assertEquals(Patch.HIDE_DISCOVERY_RED_DOTS, Patch.ownerOf(extrasClass, "hideDiscoveryBadgeDot"));
        assertEquals(Patch.QUICK_RENAME_IN_CHAT_HEADER, Patch.ownerOf("app.zaxor.extension.zalo.chat.ChatQuickRename", "attach"));
        assertEquals(Patch.MINIMAL_TOP_BAR, Patch.ownerOf(extrasClass, "applyMinimalTopBar"));
        assertEquals(Patch.BIOMETRIC_APP_LOCK, Patch.ownerOf("app.zaxor.extension.zalo.passcode.BiometricLock", "install"));
        assertEquals(Patch.NOTIFICATION_RULES, Patch.ownerOf("app.zaxor.extension.zalo.messages.NotificationRules", "shouldBlock"));
        assertEquals(Patch.CLEAN_CHAT_LIST, Patch.ownerOf("app.zaxor.extension.zalo.messages.CleanChatList", "sanitizeDisplayName"));
        assertEquals(Patch.INSTANT_DELETE_EFFECT, Patch.ownerOf("app.zaxor.extension.zalo.chat.InstantDeleteEffect", "captureDeletedMessages"));
        assertEquals(Patch.CHAT_SCREEN_GLASS, Patch.ownerOf("app.zaxor.extension.zalo.navigation.ChatScreenGlass", "attachChat"));
        assertEquals(Patch.CHAT_SCREEN_GLASS, Patch.ownerOf("app.zaxor.extension.zalo.navigation.UnreadGlow", "pulseFactor"));
        assertEquals(Patch.REACTION_CONTROLS, Patch.ownerOf("app.zaxor.extension.zalo.chat.ReactionControls", "onReactionPickerCreated"));
        assertEquals(Patch.RESTORE_GOOGLE_DRIVE_BACKUP, Patch.ownerOf(extrasClass, "isRestoreGoogleDriveBackupEnabled"));
        assertEquals(Patch.CUSTOM_DISAPPEARING_TTL, Patch.ownerOf(extrasClass, "customDisappearingTtlSeconds"));
        assertEquals(Patch.DISABLE_TELEMETRY_AD_ID, Patch.ownerOf(extrasClass, "zeroAdvertisingIdInfo"));
        assertEquals(Patch.FAST_NOTIFICATIONS, Patch.ownerOf("app.zaxor.extension.zalo.messages.FastNotifications", "onFcmMessageReceived"));
        assertEquals(Patch.FAST_NOTIFICATIONS, Patch.ownerOf("app.zaxor.extension.zalo.messages.FastPushKeepAliveService", "onStartCommand"));
        assertEquals(Patch.STRIP_PHOTO_EXIF, Patch.ownerOf("app.zaxor.extension.zalo.media.ExifStripper", "sanitizePhotoPath"));
        assertEquals(Patch.INLINE_MESSAGE_TRANSLATOR, Patch.ownerOf("app.zaxor.extension.zalo.chat.MessageTranslator", "parseGtxResponse"));
        assertEquals(Patch.VOICE_NOTE_TOOLS, Patch.ownerOf("app.zaxor.extension.zalo.media.VoiceNoteTools", "onVoicePlayerStart"));
        assertEquals(Patch.MESSAGE_BOOKMARKS, Patch.ownerOf("app.zaxor.extension.zalo.chat.MessageBookmarks", "toggle"));
        assertEquals(Patch.CONTACT_NOTES, Patch.ownerOf("app.zaxor.extension.zalo.chat.ContactNotes", "setNote"));
        assertEquals(Patch.SAVE_STICKER_GIF, Patch.ownerOf("app.zaxor.extension.zalo.media.StickerSaver", "saveAsync"));
        assertEquals(Patch.SMART_AUTO_REPLY, Patch.ownerOf("app.zaxor.extension.zalo.messages.SmartAutoReply", "onNotificationPosted"));
        assertEquals(Patch.OFFLINE_CHAT_EXPORTER, Patch.ownerOf("app.zaxor.extension.zalo.chat.ChatExporter", "renderHtml"));
        assertEquals(Patch.CONFIRM_SEND_GUARD, Patch.ownerOf("app.zaxor.extension.zalo.chat.ConfirmSendGuard", "interceptSend"));
        assertEquals(Patch.PER_CONTACT_SOUNDS, Patch.ownerOf("app.zaxor.extension.zalo.sound.PerContactSounds", "resolveActiveContactFile"));
        assertEquals(Patch.LOCAL_MESSAGE_REMINDERS, Patch.ownerOf("app.zaxor.extension.zalo.chat.MessageReminders", "install"));
        assertEquals(Patch.LOCAL_MESSAGE_REMINDERS, Patch.ownerOf("app.zaxor.extension.zalo.chat.ReminderReceiver", "onReceive"));
        assertEquals(Patch.MEDIA_INFO, Patch.ownerOf("app.zaxor.extension.zalo.media.MediaInfoInspector", "registerMessageMenu"));
        assertEquals(Patch.CHAT_FOCUS_READER, Patch.ownerOf("app.zaxor.extension.zalo.ui.ChatFocusReader", "attachChat"));
        assertEquals(Patch.GOOGLE_MAPS_VIA_MICROG, Patch.ownerOf("app.zaxor.extension.zalo.backup.MapsMicroG", "getMapsContext"));
        assertEquals(Patch.GOOGLE_MAPS_VIA_MICROG, Patch.ownerOf("app.zaxor.extension.zalo.backup.MapsLocationSource", "install"));

        // Verify every WaveVZaloSuite feature public static method maps to its owning Wave V Patch (never Patch.CORE).
        String waveVClass = app.zaxor.extension.zalo.chat.WaveVZaloSuite.class.getName();
        for (Method m : app.zaxor.extension.zalo.chat.WaveVZaloSuite.class.getDeclaredMethods()) {
            if (Modifier.isPublic(m.getModifiers()) && Modifier.isStatic(m.getModifiers())
                    && !"install".equals(m.getName())) {
                Patch owner = Patch.ownerOf(waveVClass, m.getName());
                assertNotNull("missing owner for WaveVZaloSuite#" + m.getName(), owner);
                assertTrue("WaveVZaloSuite#" + m.getName() + " fell back to CORE", owner != Patch.CORE);
            }
        }
        assertEquals(Patch.AUTO_SAVE_CHAT_DRAFTS, Patch.ownerOf(waveVClass, "resolveDraftConversationKey"));
        assertEquals(Patch.CLEAN_TEXT_QUICK_COPY, Patch.ownerOf(waveVClass, "isSensitiveClipboardText"));
        assertEquals(Patch.PHISHING_AND_PUNYCODE_LINK_GUARD, Patch.ownerOf("app.zaxor.extension.zalo.chat.PhishingLinkGuard", "analyzeUrl"));
        assertEquals(Patch.CHAT_ENTITY_EXTRACTOR, Patch.ownerOf("app.zaxor.extension.zalo.chat.ChatEntityExtractor", "extractEntities"));
        assertEquals(Patch.ON_DEVICE_IMAGE_OCR, Patch.ownerOf("app.zaxor.extension.zalo.media.ImageOcrTool", "parseVietQrPayload"));
        assertEquals(Patch.OLED_NIGHT_DIMMER, Patch.ownerOf("app.zaxor.extension.zalo.ui.OledNightDimmer", "computeOverlayColor"));
        assertEquals(Patch.HIDDEN_ZALO_FEATURES, Patch.ownerOf("app.zaxor.extension.zalo.extras.ZaloRemoteConfig", "filterInt"));
    }

    @Test
    public void settingsPageFeatureMasksAreDistinctSingleBits() throws IllegalAccessException {
        Set<Long> bank1 = new HashSet<>();
        Set<Long> bank2 = new HashSet<>();
        Set<Long> bank3 = new HashSet<>();
        for (java.lang.reflect.Field f : app.zaxor.extension.zalo.settings.ZaxorSettingsPage.class.getDeclaredFields()) {
            int mods = f.getModifiers();
            if (!Modifier.isStatic(mods) || !Modifier.isFinal(mods) || f.getType() != long.class) continue;
            f.setAccessible(true);
            long bit = f.getLong(null);
            if (f.getName().startsWith("FEATURE_")) {
                assertEquals("not single bit: " + f.getName(), 1, Long.bitCount(bit));
                assertTrue("duplicate FEATURE_ bit: " + f.getName(), bank1.add(bit));
            } else if (f.getName().startsWith("FEATURE2_")) {
                assertEquals("not single bit: " + f.getName(), 1, Long.bitCount(bit));
                assertTrue("duplicate FEATURE2_ bit: " + f.getName(), bank2.add(bit));
            } else if (f.getName().startsWith("FEATURE3_")) {
                assertEquals("not single bit: " + f.getName(), 1, Long.bitCount(bit));
                assertTrue("duplicate FEATURE3_ bit: " + f.getName(), bank3.add(bit));
            }
        }
        assertTrue("expected FEATURE_ bits", bank1.size() >= 47);
        assertTrue("expected FEATURE2_ bits", bank2.size() >= 41);
        assertTrue("expected FEATURE3_ bits", bank3.size() >= 4);
    }

    @Test
    public void forbiddenPolicyPatchesStayRemoved() throws IOException {
        Set<String> forbidden = new HashSet<>(java.util.Arrays.asList(
            "bypass-conversation-protection",
            "keep-disappearing-messages",
            "chat-reaction-picker"
        ));
        for (Patch patch : Patch.values()) {
            assertTrue("Forbidden Section 19 patch re-introduced: " + patch.id, !forbidden.contains(patch.id));
        }
        File[] sources = PATCH_SOURCES.listFiles((dir, name) -> name.endsWith(".kt"));
        assertNotNull(sources);
        for (File source : sources) {
            Matcher matcher = PATCH_NAME.matcher(new String(Files.readAllBytes(source.toPath()), StandardCharsets.UTF_8));
            while (matcher.find()) {
                String id = kebab(matcher.group(1));
                assertTrue("Forbidden Section 19 patch source found: " + id, !forbidden.contains(id));
            }
        }
    }
}
