package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.media.AudioManager;
import android.os.SystemClock;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerWave1BFeaturesTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        clear();
        RamblerFlagRuntime.seedApplicationContext(app);
    }

    @After
    public void tearDown() { clear(); RamblerTestFixtures.resetDynamicConfig(); }

    private void clear() {
        RamblerFlagRuntime.clearForTesting(); RamblerDictationSounds.clearForTesting();
        RamblerDictationStats.clearForTesting(); RamblerDictationHaptics.clearForTesting();
        RamblerPreferenceLauncher.clearForTesting(); RamblerCustomInstructionRules.clearForTesting();
    }

    @Test
    public void dictationSoundsRespectPoliciesAndFireDoneCueEvenWhenStatsDisabled() {
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
        RamblerEnhancementsSettings.writeDictationSoundsEnabled(app, true);
        RamblerEnhancementsSettings.writeDictationSoundsStyle(app, RamblerEnhancementsSettings.SOUND_STYLE_THOCK);
        RamblerEnhancementsSettings.writeDictationSoundsVolume(app, RamblerEnhancementsSettings.SOUND_VOLUME_MEDIUM);
        RamblerEnhancementsSettings.writeStatsEnabled(app, false);
        assertTrue(RamblerDictationSounds.shouldSuppressStockVoiceSound());

        List<String> played = new ArrayList<>();
        RamblerDictationSounds.setPlayerOverrideForTesting((style, cue, gain, pcm) -> {
            assertNotNull(pcm); assertTrue(pcm.length > 100); assertEquals(0.68f, gain, 0.01f);
            played.add(style + ":" + cue.name());
        });
        RamblerDictationSounds.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_NORMAL);
        RamblerDictationSounds.setHeadphonesOverrideForTesting(false);
        RamblerDictationStats.onVoiceStart(); RamblerDictationStats.onListeningStop();
        RamblerDictationStats.onDictationCommitted(app, "Hello Rambler Bangla");
        assertEquals(Arrays.asList("thock:START", "thock:DONE"), played);

        played.clear(); RamblerDictationSounds.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_SILENT);
        RamblerDictationSounds.playCue(app, RamblerDictationSounds.Cue.START); assertTrue(played.isEmpty());

        RamblerDictationSounds.setRingerModeOverrideForTesting(AudioManager.RINGER_MODE_NORMAL);
        RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(app, true);
        RamblerDictationSounds.playCue(app, RamblerDictationSounds.Cue.START); assertTrue(played.isEmpty());
        RamblerDictationSounds.setHeadphonesOverrideForTesting(true);
        RamblerDictationSounds.playCue(app, RamblerDictationSounds.Cue.START);
        assertEquals(Collections.singletonList("thock:START"), played);
        RamblerEnhancementsSettings.writeDictationSoundsEnabled(app, false);
        assertFalse(RamblerDictationSounds.shouldSuppressStockVoiceSound());
    }

    @Test
    public void strictBiasingGuardAndDualStreamArbitrationRespectDefaultsAndDictionaryToggle() {
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        assertTrue(RamblerFlagRuntime.isStrictBiasingGuardEnabled()); assertFalse(RamblerFlagRuntime.isDualStreamArbitrationEnabled());
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.EXPERIMENTAL_BIASING_INSTRUCTIONS_FLAG, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.EXPERIMENTAL_INSTRUCTIONS_AS_USER_PREFS_FLAG, Boolean.FALSE));
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.DUAL_STREAM_BIASING_ARBITRATION_FLAG, Boolean.TRUE));
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.WINDOW_PHONETIC_ARBITRATION_FLAG, Boolean.TRUE));

        RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(app, true);
        assertTrue(RamblerFlagRuntime.isDualStreamArbitrationEnabled());
        RamblerEnhancementsSettings.writeUseDictionaryWords(app, false);
        assertFalse(RamblerFlagRuntime.isStrictBiasingGuardEnabled() || RamblerFlagRuntime.isDualStreamArbitrationEnabled());
    }

    @Test
    public void perLocaleInstructionsSanitizePrioritizeAndWireIntoFlag() {
        RamblerDynamicConfig.FEATURE_CUSTOM_INSTRUCTIONS = true;
        assertEquals("bn-bd", RamblerCustomInstructionRules.normalizeLocaleTag("bn_BD "));
        assertEquals("Use concise phrasing.", RamblerCustomInstructionRules.sanitizeLocaleInstruction("Use <eop> concise phrasing."));
        RamblerCustomInstructionRules.LocaleRule en = new RamblerCustomInstructionRules.LocaleRule("en-gb", "Use bn: notes sparingly.", true);
        RamblerCustomInstructionRules.LocaleRule bn = new RamblerCustomInstructionRules.LocaleRule("bn", "Write natural Bangladeshi Bangla.", true);
        RamblerCustomInstructionRules.LocaleRule fr = new RamblerCustomInstructionRules.LocaleRule("fr", "Disabled rule", false);
        String fmt = RamblerCustomInstructionRules.formatExperimentalInstructionsPerLocale(Arrays.asList(en, bn, fr));
        assertTrue(fmt.indexOf("bn: Write natural") < fmt.indexOf("en-gb: Use bn:") && !fmt.contains("Disabled rule"));
        assertTrue(RamblerCustomInstructionRules.upsertLocaleRule(app, bn, null));
        assertEquals("bn: Write natural Bangladeshi Bangla. <eop>", RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.EXPERIMENTAL_INSTRUCTIONS_PER_LOCALE_FLAG, ""));
    }

    @Test
    public void museStatsProtoEncodingAndFeatureFlagHelpersAreIdempotent() {
        String raw = new String(RamblerMuseStatsBridge.encodeWordProto("Rambler"), StandardCharsets.UTF_8);
        assertTrue(raw.contains("Rambler") && raw.contains("USER_ADDED"));
        byte[] base = {0x0A, 0x02, 0x08, 0x00}, uf = RamblerFlagRuntime.withMuseStatsFeature(base);
        assertTrue(uf.length > base.length); assertEquals(uf.length, RamblerFlagRuntime.withMuseStatsFeature(uf).length);
        byte[] up = RamblerFlagRuntime.withMuseStatsWordLimit(new byte[0]);
        assertTrue(up.length > 0); assertEquals(up.length, RamblerFlagRuntime.withMuseStatsWordLimit(up).length);
    }

    @Test
    public void emojiKitchenBrowseFrequentEmojisUndoSpellCheckFontsAndRotationGraceFlagsWork() {
        RamblerDynamicConfig.FEATURE_UNLIMITED_UNDO = true; RamblerDynamicConfig.FEATURE_SPELL_CHECKER_CHIPS = true;
        assertEquals("*", RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.EMOJI_KITCHEN_BROWSE_LANGUAGES_FLAG, ""));
        assertEquals("*", RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.EMOJI_KITCHEN_BROWSE_SEARCH_LANGUAGES_FLAG, "en"));
        for (String f : new String[]{RamblerFlagRuntime.EMOJI_KITCHEN_BROWSE_ENTRY_V2_FLAG, RamblerFlagRuntime.EMOJI_KITCHEN_BROWSE_TRANSITION_FLAG, RamblerFlagRuntime.ENABLE_EMOJI_KITCHEN_BROWSE_FLAG})
            assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, f, Boolean.FALSE));

        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.FREQUENT_EMOJI_RECENT_TAB_FLAG, Boolean.TRUE));
        RamblerEnhancementsSettings.writeFrequentEmojisEnabled(app, true);
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.FREQUENT_EMOJI_RECENT_TAB_FLAG, Boolean.FALSE));

        assertTrue(RamblerFlagRuntime.isUnlimitedUndoEnabled());
        assertEquals(Long.valueOf(1_000_000L), RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.UNDO_MAX_CHUNK_FLAG, Long.valueOf(100L)));
        RamblerEnhancementsSettings.writeProactiveUndoEnabled(app, true);
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.UNDO_PROACTIVE_POST_CORRECTION_FLAG, Boolean.FALSE));
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.UNDO_STOP_PK_HANDLING_FLAG, Boolean.TRUE));
        assertEquals("", RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.UNDO_SUPPRESS_APP_PATTERN_FLAG, "com.example"));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.ENABLE_SPELLCHECKER_CHIPS_UI_V2_FLAG, Boolean.FALSE));

        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.GOOGLE_SANS_FLEX_FLAG, Boolean.FALSE));
        RamblerEnhancementsSettings.writeGoogleSansFlexEnabled(app, true);
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.GOOGLE_SANS_FLEX_FLAG, Boolean.FALSE));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.PLATFORM_GOOGLE_SANS_FLEX_FLAG, Boolean.FALSE));

        RamblerFlagRuntime.setLastDisplayChangeElapsedMsForTesting(SystemClock.elapsedRealtime());
        assertEquals(Long.valueOf(2500L), RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.AGENTIC_DICTATION_DEACTIVATION_DELAY_MS_FLAG, Long.valueOf(250L)));
    }

    @Test
    public void translateChunkerPreservesBanglaAndEnglishWithinEncodedLimit() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 40; i++) sb.append("আজকে আমরা বাংলা এবং English একসাথে লিখছি। ");
        String longText = sb.toString().trim(); assertTrue(GboardTranslateRuntime.needsChunking(longText));
        List<GboardTranslateRuntime.Chunk> chunks = GboardTranslateRuntime.splitIntoChunks(longText, 1400);
        assertTrue(chunks.size() >= 2);
        StringBuilder rejoined = new StringBuilder();
        for (GboardTranslateRuntime.Chunk c : chunks) {
            assertTrue(GboardTranslateRuntime.estimateEncodedBytes(c.text) <= 1400);
            rejoined.append(c.text).append(c.trailingSeparator);
        }
        assertEquals(longText, rejoined.toString());
    }

    @Test
    public void backupRoundTripsAllWave1BSettingsAndLocaleRules() {
        RamblerEnhancementsSettings.writeDictationSoundsEnabled(app, true);
        RamblerEnhancementsSettings.writeDictationSoundsStyle(app, RamblerEnhancementsSettings.SOUND_STYLE_WOOD);
        RamblerEnhancementsSettings.writeDictationSoundsVolume(app, RamblerEnhancementsSettings.SOUND_VOLUME_LOUD);
        RamblerEnhancementsSettings.writeDictationSoundsHeadphonesOnly(app, true);
        RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(app, false);
        RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(app, true);
        RamblerEnhancementsSettings.writeUnlimitedUndoEnabled(app, false);
        RamblerEnhancementsSettings.writeProactiveUndoEnabled(app, true);
        RamblerEnhancementsSettings.writeFrequentEmojisEnabled(app, true);
        RamblerEnhancementsSettings.writeEmojiKitchenBrowseEnabled(app, false);
        RamblerEnhancementsSettings.writeUnlimitedTranslateEnabled(app, false);
        RamblerEnhancementsSettings.writeSpellCheckerChipsEnabled(app, false);
        RamblerEnhancementsSettings.writeGoogleSansFlexEnabled(app, true);
        RamblerCustomInstructionRules.upsertLocaleRule(app, new RamblerCustomInstructionRules.LocaleRule("bn-bd", "Prefer Dhaka idioms.", true), null);

        String json = RamblerBackupManager.exportJson(app);
        assertTrue(json.contains("\"dictationSoundsStyle\"") && json.contains("\"localeRules\"") && json.contains("\"emojiKitchenBrowseEnabled\""));

        RamblerEnhancementsSettings.writeDictationSoundsEnabled(app, false);
        RamblerEnhancementsSettings.writeStrictBiasingGuardEnabled(app, true);
        RamblerEnhancementsSettings.writeDualStreamArbitrationEnabled(app, false);
        RamblerEnhancementsSettings.writeGoogleSansFlexEnabled(app, false);
        RamblerCustomInstructionRules.deleteLocaleRule(app, "bn-bd");

        RamblerBackupManager.ImportResult res = RamblerBackupManager.importJson(app, json);
        assertTrue(res.message, res.success);
        assertTrue(RamblerEnhancementsSettings.readDictationSoundsEnabled(app));
        assertEquals(RamblerEnhancementsSettings.SOUND_STYLE_WOOD, RamblerEnhancementsSettings.readDictationSoundsStyle(app));
        assertEquals(RamblerEnhancementsSettings.SOUND_VOLUME_LOUD, RamblerEnhancementsSettings.readDictationSoundsVolume(app));
        assertTrue(RamblerEnhancementsSettings.readDictationSoundsHeadphonesOnly(app));
        assertFalse(RamblerEnhancementsSettings.readStrictBiasingGuardEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readDualStreamArbitrationEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readUnlimitedUndoEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readProactiveUndoEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readFrequentEmojisEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readEmojiKitchenBrowseEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readUnlimitedTranslateEnabled(app));
        assertFalse(RamblerEnhancementsSettings.readSpellCheckerChipsEnabled(app));
        assertTrue(RamblerEnhancementsSettings.readGoogleSansFlexEnabled(app));
        List<RamblerCustomInstructionRules.LocaleRule> restored = RamblerCustomInstructionRules.readLocaleRules(app);
        assertEquals(1, restored.size()); assertEquals("bn-bd", restored.get(0).localeTag); assertEquals("Prefer Dhaka idioms.", restored.get(0).instruction);
    }
}
