package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.app.Application;
import android.content.Context;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import java.util.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerStandardVoiceRuntimeTest {
    private Application app;
    private FakeImeService ime;

    public enum FakeStopReason { SELECTION_CHANGE, KEYBOARD_CHANGE, ABORT_COMPOSING }

    public static final class FakeLangTag {
        public final String tag;
        private FakeLangTag(String t) { this.tag = t; }
        public static FakeLangTag f(String raw) { return new FakeLangTag(raw.replace('_', '-')); }
        @Override public String toString() { return tag; }
    }

    public static final class FakeSessionParams {
        public final FakeLangTag b;
        public final Collection<FakeLangTag> c;
        public final boolean n;
        public FakeSessionParams(FakeLangTag primary, Collection<FakeLangTag> secondary, boolean jetson) {
            this.b = primary;
            this.c = secondary;
            this.n = jetson;
        }
    }

    public static final class FakeSessionParamsBuilder {
        public FakeLangTag a;
        public Collection<FakeLangTag> b;
        public boolean n;
        public FakeSessionParamsBuilder(FakeSessionParams src) {
            this.a = src.b;
            this.b = src.c;
            this.n = src.n;
        }
        public FakeSessionParams a() { return new FakeSessionParams(a, b, n); }
    }

    public static final class FakeLaary {
        public String c;
        public boolean d;
        public boolean e;
        public FakeLaary(String text, boolean isFinal, boolean isPartial) {
            this.c = text;
            this.d = isFinal;
            this.e = isPartial;
        }
    }

    public static final class FakeLaaru {
        public List<FakeLaary> b;
        public FakeLaaru(FakeLaary... items) { this.b = new ArrayList<>(Arrays.asList(items)); }
    }

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        resetAllRuntimes(app);
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_STANDARD);
        RamblerEnhancementsSettings.writeStandardVoiceDeliveryMode(app, RamblerEnhancementsSettings.STANDARD_DELIVERY_LIVE);
        ime = Robolectric.setupService(FakeImeService.class);
        ime.initBuffer("");
        ime.editorInfo = textEditor("com.example.chat");
        RamblerStandardVoiceRuntime.onInputViewStarted(ime);
        RamblerDynamicConfig.FEATURE_BANGLA_PHONETIC = true;
        RamblerDynamicConfig.FEATURE_RAMBLER_EXTRAS = true;
        RamblerDynamicConfig.SESSION_PARAMS_PRIMARY_LANG_FIELD = "b";
        RamblerDynamicConfig.SESSION_PARAMS_SECONDARY_LANGS_FIELD = "c";
        RamblerDynamicConfig.SESSION_PARAMS_JETSON_FIELD = "n";
        RamblerDynamicConfig.SESSION_PARAMS_BUILDER_CLASS = FakeSessionParamsBuilder.class.getName();
        RamblerDynamicConfig.SESSION_PARAMS_BUILDER_PRIMARY_FIELD = "a";
        RamblerDynamicConfig.SESSION_PARAMS_BUILDER_SECONDARY_FIELD = "b";
        RamblerDynamicConfig.SESSION_PARAMS_BUILDER_BUILD_METHOD = "a";
        RamblerDynamicConfig.LANGUAGE_TAG_CLASS = FakeLangTag.class.getName();
        RamblerDynamicConfig.LANGUAGE_TAG_FACTORY_METHOD = "f";
        RamblerDynamicConfig.LATIN_IME_RESULT_LIST_FIELD = "b";
        RamblerDynamicConfig.LATIN_IME_TOKEN_TEXT_FIELD = "c";
        RamblerDynamicConfig.LATIN_IME_TOKEN_FINAL_FIELD = "d";
        RamblerDynamicConfig.LATIN_IME_TOKEN_PARTIAL_FIELD = "e";
    }

    @After public void tearDown() {
        RamblerStandardVoiceRuntime.resetForTesting();
        resetAllRuntimes(app);
    }

    @Test public void bufferedModeSuppressesLiveCommitsAndInsertsPolishedTextOnStop() {
        RamblerEnhancementsSettings.writeStandardVoiceDeliveryMode(app, RamblerEnhancementsSettings.STANDARD_DELIVERY_ON_STOP);
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "bengali_india_transliteration");
        RamblerStandardVoiceRuntime.onStandardVoiceStart(app);

        FakeLaaru first = new FakeLaaru(new FakeLaary("amar", true, false));
        FakeLaaru firstWhitespace = new FakeLaaru(new FakeLaary("amar ", true, false));
        FakeLaaru second = new FakeLaaru(new FakeLaary("office e meeting", true, false));
        FakeLaaru interim = new FakeLaaru(new FakeLaary("ache", false, true));

        assertTrue(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, first, null, "rd"));
        assertTrue(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, firstWhitespace, null, "rd")); // trimmed duplicate final deduped
        assertTrue(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, second, null, "rd"));
        assertTrue(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, interim, null, "rd"));
        assertEquals("", ime.ic.getText());

        RamblerStandardVoiceRuntime.onStandardVoiceStop();
        idle();
        String committed = ime.ic.getText();
        assertFalse("Expected buffered commit on stop", committed.isEmpty());
        assertTrue("Expected final chunk preserved, got: " + committed, committed.contains("office"));
        assertTrue("Expected trailing interim included, got: " + committed, committed.contains("ache") || committed.contains("আছে"));
        assertEquals("", RamblerStandardVoiceRuntime.peekBufferedTextForTesting());
    }

    @Test public void bufferedModeSkipsSensitiveFieldAndClearsOnInputViewFinished() {
        RamblerEnhancementsSettings.writeStandardVoiceDeliveryMode(app, RamblerEnhancementsSettings.STANDARD_DELIVERY_ON_STOP);
        ime.editorInfo = editor("com.example.bank", android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        FakeLaaru pw = new FakeLaaru(new FakeLaary("secret", true, false));
        assertFalse(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, pw, null, "rd"));

        ime.editorInfo = textEditor("com.example.chat");
        RamblerStandardVoiceRuntime.onStandardVoiceStart(app);
        assertTrue(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, pw, null, "rd"));
        assertFalse(RamblerStandardVoiceRuntime.peekBufferedTextForTesting().isEmpty());
        RamblerStandardVoiceRuntime.onInputViewFinished();
        assertEquals("", RamblerStandardVoiceRuntime.peekBufferedTextForTesting());
        assertEquals("", ime.ic.getText());
    }

    @Test public void liveModeCleansFinalizedBanglaTokensInPlaceAndSkipsInterimOrEnglishOrRamblerPlus() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "bengali_bangladesh");
        FakeLaary finTok = new FakeLaary(" ami offline mode ", true, false);
        FakeLaary interTok = new FakeLaary(" ami offline ", false, true);
        FakeLaaru res = new FakeLaaru(finTok, interTok);

        assertFalse(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, res, null, "rd"));
        assertTrue("Expected leading space preserved: '" + finTok.c + "'", finTok.c.startsWith(" "));
        assertTrue("Expected trailing space preserved: '" + finTok.c + "'", finTok.c.endsWith(" "));
        assertTrue("Expected Bangla conversion on bn-BD, got: " + finTok.c, finTok.c.matches(".*[\\u0980-\\u09FF]+.*"));
        assertEquals(" ami offline ", interTok.c);

        // English keyboard stays untouched.
        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        FakeLaary enTok = new FakeLaary("ami offline", true, false);
        assertFalse(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, new FakeLaaru(enTok), null, "rd"));
        assertEquals("ami offline", enTok.c);

        // Rambler+ mode stays untouched by default (per-language routing is strictly opt-in).
        assertFalse(RamblerEnhancementsSettings.readBanglaKeyboardStandardVoice(app));
        assertEquals("", RamblerEnhancementsSettings.readVoiceModeOverrideBangla(app));
        assertEquals("", RamblerEnhancementsSettings.readVoiceModeOverrideMixed(app));
        assertEquals("", RamblerEnhancementsSettings.readVoiceModeOverrideEnglish(app));
        RamblerEnhancementsSettings.writeVoiceTypingMode(app, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS);
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-BD", "bengali_bangladesh");
        assertTrue(RamblerEnhancementsSettings.isRamblerPlusVoiceMode(app));
        FakeLaary rpTok = new FakeLaary("ami offline", true, false);
        assertFalse(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, new FakeLaaru(rpTok), null, "rd"));
        assertEquals("ami offline", rpTok.c);
        // Opt-in per-language routing: Bangla=Standard, Mixed=Offline, English=Default(Rambler+).
        RamblerEnhancementsSettings.writeVoiceModeOverrideBangla(app, RamblerEnhancementsSettings.VOICE_MODE_STANDARD);
        RamblerEnhancementsSettings.writeVoiceModeOverrideMixed(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        assertTrue(RamblerEnhancementsSettings.isStandardVoiceMode(app));
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "bengali_india_transliteration");
        assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app));
        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        assertTrue(RamblerEnhancementsSettings.isRamblerPlusVoiceMode(app));
        // Unknown keyboard ignores per-language overrides and uses global saved mode.
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        assertTrue(RamblerEnhancementsSettings.isRamblerPlusVoiceMode(app));
        // Cleanup overrides so subsequent tests see clean defaults.
        RamblerEnhancementsSettings.writeVoiceModeOverrideBangla(app, "");
        RamblerEnhancementsSettings.writeVoiceModeOverrideMixed(app, "");
    }

    @Test public void gboardSubtypeAndInputViewSwitchRouteActiveKeyboardVoiceMode() {
        RamblerEnhancementsSettings.writeVoiceModeOverrideBangla(app, RamblerEnhancementsSettings.VOICE_MODE_STANDARD);
        RamblerEnhancementsSettings.writeVoiceModeOverrideMixed(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE);
        RamblerEnhancementsSettings.writeVoiceModeOverrideEnglish(app, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS);
        try {
            // Fallback path when Gboard's internal manager cannot provide the active entry.
            RamblerVoiceOrbLanguageBridge.setBackendForTesting(new RamblerVoiceOrbLanguageBridge.Backend() {
                @Override public List<RamblerVoiceOrbLanguageBridge.LanguageOption> getEnabledLanguages(Context c) { return Collections.emptyList(); }
                @Override public RamblerVoiceOrbLanguageBridge.LanguageOption getActiveLanguage(Context c) { return null; }
                @Override public boolean switchTo(Context c, RamblerVoiceOrbLanguageBridge.LanguageOption o) { return false; }
                @Override public boolean openNativeVoiceToolbar(Context c) { return false; }
                @Override public boolean exitNativeVoiceToolbar(Context c) { return false; }
            });
            RamblerVoiceOrbLanguageBridge.onGboardKeyboardSwitch(app, "bn_XU");
            assertEquals("bn-XU", GboardRamblerScriptFix.getActiveLocaleTag());
            assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app));

            RamblerVoiceOrbLanguageBridge.onGboardKeyboardSwitch(app, "bn-BD");
            assertEquals("bn-BD", GboardRamblerScriptFix.getActiveLocaleTag());
            assertTrue(RamblerEnhancementsSettings.isStandardVoiceMode(app));

            // Gboard manager entry path supplies the full layout descriptor.
            FakeLanguageBackend backend = new FakeLanguageBackend(sampleLanguages(3));
            backend.active = backend.options.stream().filter(o -> "bn-BD".equals(o.languageTag)).findFirst().map(o -> o.withActive(true)).orElse(null);
            RamblerVoiceOrbLanguageBridge.setBackendForTesting(backend);
            RamblerVoiceOrbLanguageBridge.onGboardSubtypeTagForTesting(app, "bn-BD");
            assertEquals("ime_bengali_bangladesh", GboardRamblerScriptFix.getActiveLayoutDescriptor());
            assertTrue(RamblerEnhancementsSettings.isStandardVoiceMode(app));

            backend.active = backend.options.stream().filter(o -> "bn-XU".equals(o.languageTag)).findFirst().map(o -> o.withActive(true)).orElse(null);
            RamblerVoiceOrbLanguageBridge.onGboardInputViewStarted(app);
            assertEquals("bn-XU", GboardRamblerScriptFix.getActiveLocaleTag());
            assertTrue(RamblerEnhancementsSettings.isOfflineVoiceMode(app));

            backend.active = backend.options.stream().filter(o -> "en-US".equals(o.languageTag)).findFirst().map(o -> o.withActive(true)).orElse(null);
            RamblerVoiceOrbLanguageBridge.onGboardInputViewStarted(app);
            assertTrue(RamblerEnhancementsSettings.isRamblerPlusVoiceMode(app));
            assertEquals("en-US", GboardRamblerScriptFix.getActiveLocaleTag());
        } finally {
            RamblerEnhancementsSettings.writeVoiceModeOverrideBangla(app, "");
            RamblerEnhancementsSettings.writeVoiceModeOverrideMixed(app, "");
            RamblerEnhancementsSettings.writeVoiceModeOverrideEnglish(app, "");
            RamblerVoiceOrbLanguageBridge.setBackendForTesting(null);
            GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        }
    }

    @Test public void rewriteSessionParamsRemapsBnXuToBnBdPlusEnUsAndSkipsRamblerPlus() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "bengali_india_transliteration");
        FakeSessionParams bnXu = new FakeSessionParams(FakeLangTag.f("bn-XU"), Collections.emptyList(), false);
        FakeSessionParams out = (FakeSessionParams) RamblerStandardVoiceRuntime.rewriteSessionParamsIfNeeded(bnXu, ime.editorInfo);
        assertNotNull(out);
        assertEquals("bn-BD", out.b.toString());
        assertTrue(out.c.stream().anyMatch(t -> "en-US".equals(t.toString())));
        assertFalse(out.c.stream().anyMatch(t -> t.toString().toLowerCase(Locale.US).contains("bn-xu")));

        // Jetson (Rambler+) must not be modified.
        FakeSessionParams jetson = new FakeSessionParams(FakeLangTag.f("bn-XU"), Collections.emptyList(), true);
        assertSame(jetson, RamblerStandardVoiceRuntime.rewriteSessionParamsIfNeeded(jetson, ime.editorInfo));

        // Non bn-XU standard session must stay untouched and must not leak sessionActive.
        RamblerStandardVoiceRuntime.resetForTesting();
        RamblerStandardVoiceRuntime.onInputViewStarted(ime);
        GboardRamblerScriptFix.setActiveGboardKeyboard(null, null);
        FakeSessionParams enUnknown = new FakeSessionParams(FakeLangTag.f("en-US"), Collections.emptyList(), false);
        assertSame(enUnknown, RamblerStandardVoiceRuntime.rewriteSessionParamsIfNeeded(enUnknown, ime.editorInfo));
        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        FakeSessionParams en = new FakeSessionParams(FakeLangTag.f("en-US"), Collections.emptyList(), false);
        assertSame(en, RamblerStandardVoiceRuntime.rewriteSessionParamsIfNeeded(en, ime.editorInfo));
        assertFalse(RamblerStandardVoiceRuntime.isSessionActiveForTesting());
        assertFalse(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.ABORT_COMPOSING));
    }

    @Test public void bufferedModeSkipsSuccessSideEffectsWhenCommitIsRejected() {
        RamblerEnhancementsSettings.writeStandardVoiceDeliveryMode(app, RamblerEnhancementsSettings.STANDARD_DELIVERY_ON_STOP);
        GboardRamblerScriptFix.setActiveGboardKeyboard("en-US", "qwerty");
        ime.ic.rejectNextCommit = true;
        int beforeHist = RamblerTextPipeline.readHistory(app).size();
        RamblerStandardVoiceRuntime.onStandardVoiceStart(app);
        assertTrue(RamblerStandardVoiceRuntime.beforeStandardLatinVoiceResult(ime, new FakeLaaru(new FakeLaary("hello", true, false)), null, "rd"));
        RamblerStandardVoiceRuntime.onStandardVoiceStop();
        idle();
        assertEquals("", ime.ic.getText());
        assertEquals(beforeHist, RamblerTextPipeline.readHistory(app).size());
    }

    @Test public void rewriteSessionParamsBnXuGuardsStartupWindowWithoutLeakingSessionActive() {
        GboardRamblerScriptFix.setActiveGboardKeyboard("bn-XU", "bengali_india_transliteration");
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(5_000L));
        FakeSessionParams bnXu = new FakeSessionParams(FakeLangTag.f("bn-XU"), Collections.emptyList(), false);
        assertNotNull(RamblerStandardVoiceRuntime.rewriteSessionParamsIfNeeded(bnXu, ime.editorInfo));
        assertFalse(RamblerStandardVoiceRuntime.isSessionActiveForTesting());
        assertTrue(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.ABORT_COMPOSING));
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(RamblerStandardVoiceRuntime.PENDING_START_GRACE_MS + 100L));
        assertFalse(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.ABORT_COMPOSING));
    }

    @Test public void shouldIgnoreStopEventGuardsAbortComposingAndSelectionChangeWithin2s() {
        org.robolectric.shadows.ShadowSystemClock.advanceBy(java.time.Duration.ofMillis(5_000L));
        long now = android.os.SystemClock.uptimeMillis();
        RamblerStandardVoiceRuntime.setSessionTimesForTesting(true, now, now, 0L);
        assertTrue(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.ABORT_COMPOSING));
        assertTrue(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.SELECTION_CHANGE));
        assertFalse(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.KEYBOARD_CHANGE));

        // Past 2s grace window: SELECTION_CHANGE is allowed, ABORT_COMPOSING still ignored.
        RamblerStandardVoiceRuntime.setSessionTimesForTesting(true, now - 2_500L, now - 2_500L, 0L);
        assertFalse(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.SELECTION_CHANGE));
        assertTrue(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.ABORT_COMPOSING));

        // Inactive session: nothing suppressed.
        RamblerStandardVoiceRuntime.setSessionTimesForTesting(false, now, now, now);
        assertFalse(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.ABORT_COMPOSING));
        assertFalse(RamblerStandardVoiceRuntime.shouldIgnoreStopEvent(FakeStopReason.SELECTION_CHANGE));
    }

    @Test public void flagRuntimeAddsBnToLangIdAndRaisesUnifiedImeTimeout() {
        String langList = "af,ar,en,hi,";
        assertEquals("af,ar,en,hi,bn,", RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.S3_LANGID_LANGUAGES_LIST_FLAG, langList));
        assertEquals("af,ar,bn,en,", RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.S3_LANGID_LANGUAGES_LIST_FLAG, "af,ar,bn,en,"));
        assertEquals(12_000L, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.UNIFIED_IME_TIMEOUT_FLAG, 5_000L));
        assertEquals(15_000L, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.UNIFIED_IME_TIMEOUT_FLAG, 15_000L));
    }

    @Test public void settingsAndBackupRoundTripStandardVoiceDeliveryMode() throws Exception {
        assertEquals(RamblerEnhancementsSettings.STANDARD_DELIVERY_LIVE, RamblerEnhancementsSettings.readStandardVoiceDeliveryMode(app));
        assertFalse(RamblerEnhancementsSettings.isStandardVoiceBufferedMode(app));
        assertTrue(RamblerEnhancementsSettings.writeStandardVoiceDeliveryMode(app, RamblerEnhancementsSettings.STANDARD_DELIVERY_ON_STOP));
        assertTrue(RamblerEnhancementsSettings.isStandardVoiceBufferedMode(app));

        assertTrue(RamblerEnhancementsSettings.writeVoiceModeOverrideBangla(app, RamblerEnhancementsSettings.VOICE_MODE_STANDARD));
        assertTrue(RamblerEnhancementsSettings.writeVoiceModeOverrideMixed(app, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE));
        assertTrue(RamblerEnhancementsSettings.writeVoiceModeOverrideEnglish(app, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS));
        String json = RamblerBackupManager.exportJson(app);
        assertEquals("on_stop", new org.json.JSONObject(json).getJSONObject("behavior").getString("standardVoiceDeliveryMode"));
        org.json.JSONObject hexObj = new org.json.JSONObject(json).getJSONObject("hexOffline");
        assertEquals("standard", hexObj.getString("voiceModeOverrideBangla"));
        assertEquals("offline", hexObj.getString("voiceModeOverrideMixed"));
        assertEquals("rambler_plus", hexObj.getString("voiceModeOverrideEnglish"));
        assertFalse(hexObj.getBoolean("banglaKeyboardStandardVoice"));
        assertTrue(RamblerEnhancementsSettings.writeStandardVoiceDeliveryMode(app, RamblerEnhancementsSettings.STANDARD_DELIVERY_LIVE));
        assertTrue(RamblerEnhancementsSettings.writeVoiceModeOverrideBangla(app, ""));
        assertTrue(RamblerEnhancementsSettings.writeVoiceModeOverrideMixed(app, ""));
        assertTrue(RamblerEnhancementsSettings.writeVoiceModeOverrideEnglish(app, ""));
        assertTrue(RamblerBackupManager.importJson(app, json).success);
        assertTrue(RamblerEnhancementsSettings.isStandardVoiceBufferedMode(app));
        assertEquals("standard", RamblerEnhancementsSettings.readVoiceModeOverrideBangla(app));
        assertEquals("offline", RamblerEnhancementsSettings.readVoiceModeOverrideMixed(app));
        assertEquals("rambler_plus", RamblerEnhancementsSettings.readVoiceModeOverrideEnglish(app));
    }
}
