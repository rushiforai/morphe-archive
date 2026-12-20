package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.text.Normalizer;
import java.util.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerLearnedFixesTest {
    private static final String HEARD = "\u09ac\u09be\u09b0\u09bf", MEANT = "\u09ac\u09be\u09a1\u09bc\u09bf";
    private Context context;
    private FakeDictionary dictionary;
    private RecordingToast toast;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.clearForTesting(); RamblerDictationStats.clearForTesting();
        RamblerLearnedFixesTracker.clearForTesting(); RamblerLearnedFixes.clearAll(context);
        RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "l"; RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n"; RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m";
        dictionary = new FakeDictionary(); toast = new RecordingToast();
        RamblerLearnedFixesTracker.setDictionaryForTesting(dictionary);
        RamblerLearnedFixesTracker.setToastNotifierForTesting(toast);
        setAutoLearnEnabled(true);
    }

    @After
    public void tearDown() {
        RamblerLearnedFixesTracker.clearForTesting(); RamblerLearnedFixes.clearAll(context);
        RamblerFlagRuntime.clearForTesting(); RamblerDictationStats.clearForTesting();
        RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "l"; RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n"; RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m";
    }

    private void setAutoLearnEnabled(boolean en) {
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().putBoolean(RamblerEnhancementsSettings.PREF_KEY_AUTO_LEARN_FIXES, en).commit();
    }

    private static RamblerLearnedFixes.DictationEdit edit(String h, String ins, String m) {
        return new RamblerLearnedFixes.DictationEdit(RamblerLearnedFixes.Outcome.EDITED,
                Collections.singletonList(new RamblerLearnedFixes.EditPair(h, ins, m)), 1, 1, Collections.<List<String>>emptyList());
    }

    private static EditorInfo ed(String pkg, int id, int type, int opts) {
        EditorInfo i = RamblerTestFixtures.editor(pkg, type, opts); i.fieldId = id; return i;
    }

    @Test
    public void automaticLearningIsOffUntilTheUserEnablesIt() {
        setAutoLearnEnabled(false);
        assertFalse(RamblerEnhancementsSettings.DEFAULT_AUTO_LEARN_FIXES);
        assertFalse(RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertTrue(dictionary.words.isEmpty() && RamblerLearnedFixes.readRecords(context).isEmpty());
    }

    @Test
    public void doesNotLearnAfterOneCorrection() {
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertTrue(dictionary.words.isEmpty() && RamblerLearnedFixes.learned(RamblerLearnedFixes.readRecords(context)).isEmpty());
        assertEquals(1, RamblerLearnedFixes.tracking(RamblerLearnedFixes.readRecords(context)).size());
    }

    @Test
    public void learnsAfterTwoIdenticalCorrections() {
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertTrue(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertEquals(Collections.singletonList(MEANT), dictionary.words);
        List<RamblerLearnedFixes.FixRecord> learned = RamblerLearnedFixes.learned(RamblerLearnedFixes.readRecords(context));
        assertEquals(1, learned.size()); assertEquals(2, learned.get(0).count); assertEquals(0, learned.get(0).contradictions);
        assertNotNull(toast.lastMessage); assertTrue(toast.lastMessage.contains(MEANT));
    }

    @Test
    public void aContradictingCorrectionNeverPromotes() {
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(MEANT, MEANT, HEARD)));
        assertTrue(dictionary.words.isEmpty());
    }

    @Test
    public void refusesToLearnOnceTheCeilingIsReached() {
        dictionary.atCeiling = true;
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertEquals(0, dictionary.addCalls);
        assertTrue(dictionary.words.isEmpty() && RamblerLearnedFixes.readRecords(context).isEmpty());
    }

    @Test
    public void theCeilingIsTheBridgeCeiling() {
        assertEquals(500, RamblerMuseStatsBridge.MAX_WORDS);
        assertTrue(RamblerLearnedFixesTracker.SESSION_MAX_WORDS < RamblerMuseStatsBridge.MAX_WORDS);
        assertEquals(2, RamblerLearnedFixes.MINIMUM_COUNT);
    }

    @Test
    public void ignoresSensitiveFields() {
        EditorInfo pwd = ed(null, 0, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(pwd));
        RamblerLearnedFixesTracker.onDictationCommitted(context, null, pwd, "secret", "secret");
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());
        assertTrue(RamblerLearnedFixes.readRecords(context).isEmpty() && dictionary.words.isEmpty());

        EditorInfo inc = ed(null, 0, InputType.TYPE_CLASS_TEXT, EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING);
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(inc));
        RamblerLearnedFixesTracker.onDictationCommitted(context, null, inc, "secret", "secret");
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());
    }

    @Test
    public void aSpanLeftOverFromANormalFieldCannotLearnOnceASensitiveFieldIsSeen() {
        EditorInfo pin = ed(null, 0, InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 0);
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(pin));
        RamblerLearnedFixesTracker.onFieldChanged(context, pin);
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT));
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT));
        assertTrue(dictionary.words.isEmpty());
    }

    @Test
    public void aNormalFieldIsNotTreatedAsSensitive() {
        assertFalse(RamblerTextPipeline.isSensitiveOrIncognitoField(ed(null, 0, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 0)));
    }

    @Test
    public void thePerSessionBudgetCapsWordsAndResetsAfterASession() {
        assertEquals(5, RamblerLearnedFixesTracker.SESSION_MAX_WORDS);
        for (int i = 0; i < RamblerLearnedFixesTracker.SESSION_MAX_WORDS; i++) {
            assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard" + i, "heard" + i, "meant" + i)));
            assertTrue(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard" + i, "heard" + i, "meant" + i)));
        }
        assertEquals(RamblerLearnedFixesTracker.SESSION_MAX_WORDS, dictionary.addCalls);
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard6", "heard6", "meant6")));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard6", "heard6", "meant6")));
        assertEquals(RamblerLearnedFixesTracker.SESSION_MAX_WORDS, dictionary.addCalls); assertFalse(dictionary.words.contains("meant6"));

        RamblerLearnedFixesTracker.onKeyboardHidden();
        assertEquals(0, RamblerLearnedFixesTracker.sessionPromotedWordsForTesting());
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard6", "heard6", "meant6")));
        assertTrue(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard6", "heard6", "meant6")));
        assertTrue(dictionary.words.contains("meant6"));
    }

    @Test
    public void aFailingDictionaryNeverThrows() {
        RamblerLearnedFixesTracker.setDictionaryForTesting(new FakeDictionary() {
            @Override public boolean addWords(Context c, List<String> w) { throw new IllegalStateException("backend exploded"); }
        });
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
    }

    @Test
    public void aCaseOnlyChangeWithoutIntentIsNotAFix() {
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit("HELLO", "HELLO", "hello"));
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit("HELLO", "HELLO", "hello"));
        assertTrue(dictionary.words.isEmpty() && RamblerLearnedFixes.readRecords(context).isEmpty());
    }

    @Test
    public void aPhraseLongerThanThreeWordsIsNotAFix() {
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit("one two three four", "one two three four", "five six seven eight"));
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit("one two three four", "one two three four", "five six seven eight"));
        assertTrue(dictionary.words.isEmpty());
    }

    @Test
    public void readsBeforeAndAfterFromGboardPdxLayoutInNonEmptyAndMidCursorFields() {
        RamblerTestFixtures.FakePcn pcn = new RamblerTestFixtures.FakePcn();
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c "; pcn.selected = ""; pcn.after = " \u09af\u09be\u09ac";
        RamblerLearnedFixesTracker.SurroundingText sur = RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32);
        assertNotNull(sur); assertEquals(pcn.before, sur.before); assertEquals(pcn.after, sur.after);

        EditorInfo editor = ed("com.example.notes", 1, InputType.TYPE_CLASS_TEXT, 0);
        RamblerLearnedFixesTracker.onDictationCommitted(context, pcn, editor, HEARD, HEARD);
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c " + HEARD; RamblerLearnedFixesTracker.observeOnceForTesting();
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c " + MEANT; RamblerDictationStats.onVoiceStart();
        assertTrue(dictionary.words.isEmpty()); assertEquals(1, RamblerLearnedFixes.tracking(RamblerLearnedFixes.readRecords(context)).size());

        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c " + MEANT + " \u09af\u09be\u09ac\u0964 "; pcn.after = "";
        RamblerLearnedFixesTracker.onDictationCommitted(context, pcn, editor, HEARD, HEARD);
        pcn.before = pcn.before + HEARD; RamblerLearnedFixesTracker.observeOnceForTesting();
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c " + MEANT + " \u09af\u09be\u09ac\u0964 " + MEANT; RamblerDictationStats.onVoiceStart();
        assertEquals(Collections.singletonList(MEANT), dictionary.words);
        assertNotNull(toast.lastMessage); assertTrue(toast.lastMessage.contains(MEANT));
    }

    @Test
    public void surroundingLookupFailsClosedWhenConfiguredMethodIsMissingOrToString() {
        RamblerTestFixtures.FakePcn pcn = new RamblerTestFixtures.FakePcn(); pcn.before = "before"; pcn.after = "after";
        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "missing"; assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "toString"; assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n"; RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "n";
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m"; RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "missing";
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
    }

    @Test
    public void keyboardHiddenHookResetsSessionBudget() {
        for (int i = 0; i < RamblerLearnedFixesTracker.SESSION_MAX_WORDS; i++) {
            assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard" + i, "heard" + i, "meant" + i)));
            assertTrue(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard" + i, "heard" + i, "meant" + i)));
        }
        assertEquals(RamblerLearnedFixesTracker.SESSION_MAX_WORDS, dictionary.addCalls);
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard5", "heard5", "meant5")));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard5", "heard5", "meant5")));
        assertEquals(RamblerLearnedFixesTracker.SESSION_MAX_WORDS, dictionary.addCalls);

        RamblerAtMentionStripRuntime.onInputWindowHidden();
        assertEquals(0, RamblerLearnedFixesTracker.sessionPromotedWordsForTesting());
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard5", "heard5", "meant5")));
        assertTrue(RamblerLearnedFixesTracker.handleSettledEdit(context, edit("heard5", "heard5", "meant5")));
        assertTrue(dictionary.words.contains("meant5"));
    }

    @Test
    public void voiceStartDoesNotReadSurroundingOrLearnAfterSensitiveField() {
        RamblerTestFixtures.FakePcn pcn = new RamblerTestFixtures.FakePcn(); pcn.before = "hello ";
        RamblerLearnedFixesTracker.onDictationCommitted(context, pcn, ed("com.example.notes", 1, InputType.TYPE_CLASS_TEXT, 0), HEARD, HEARD);
        assertTrue(RamblerLearnedFixesTracker.isTrackingForTesting());
        RamblerLearnedFixesTracker.onFieldChanged(context, ed("com.example.bank", 2, InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 0));
        int before = pcn.readCalls;
        RamblerDictationStats.onVoiceStart();
        assertEquals(before, pcn.readCalls); assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting()); assertTrue(dictionary.words.isEmpty());
    }

    @Test
    public void nfcDecomposedBengaliWithZwjTokenizesAndMatchesConsistentKeys() {
        List<RamblerLearnedFixes.Word> words = RamblerLearnedFixes.tokenizeWords("বা\u09a1\u09bc\u09c0 ও র\u200d্যা cafe\u0301");
        assertEquals(4, words.size());
        assertEquals(Normalizer.normalize("\u09ac\u09be\u09dc\u09c0", Normalizer.Form.NFC), words.get(0).text);
        assertEquals("র\u200d্যা", words.get(2).text); assertEquals("caf\u00e9", words.get(3).text);
        assertEquals(RamblerLearnedFixes.wordKey("\u09ac\u09be\u09dc\u09c0"), RamblerLearnedFixes.wordKey("বা\u09a1\u09bc\u09c0"));
        assertEquals(RamblerLearnedFixes.wordKey("caf\u00e9"), RamblerLearnedFixes.wordKey("cafe\u0301"));
    }

    private static class FakeDictionary implements RamblerLearnedFixesTracker.Dictionary {
        final List<String> words = new ArrayList<>(); int addCalls; boolean atCeiling;
        @Override public boolean isAtCeiling(Context c) { return atCeiling; }
        @Override public boolean addWords(Context c, List<String> additions) { addCalls++; words.addAll(additions); return true; }
    }
    private static final class RecordingToast implements RamblerLearnedFixesTracker.ToastNotifier {
        String lastMessage; @Override public void showToast(Context c, String m) { lastMessage = m; }
    }
}
