package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Guards automatic "learn from my fixes": the opt-in gate, the two-consistent-corrections rule, the
 * dictionary ceiling, the sensitive-field refusal and the per-session budget.
 *
 * <p>These are the rules that keep the learner from doing what a previous import did - flooding the
 * voice dictionary until dictation returned the wrong words. If one of these tests starts failing,
 * the learner is allowed to act on evidence it should not have.</p>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerLearnedFixesTest {
    private static final String HEARD = "\u09ac\u09be\u09b0\u09bf";      // বারি
    private static final String MEANT = "\u09ac\u09be\u09a1\u09bc\u09bf"; // বাড়ি

    private Context context;
    private FakeDictionary dictionary;
    private RecordingToast toast;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        RamblerFlagRuntime.clearForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerLearnedFixesTracker.clearForTesting();
        RamblerLearnedFixes.clearAll(context);
        RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "l";
        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n";
        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m";
        dictionary = new FakeDictionary();
        toast = new RecordingToast();
        RamblerLearnedFixesTracker.setDictionaryForTesting(dictionary);
        RamblerLearnedFixesTracker.setToastNotifierForTesting(toast);
        setAutoLearnEnabled(true);
    }

    @After
    public void tearDown() {
        RamblerLearnedFixesTracker.clearForTesting();
        RamblerLearnedFixes.clearAll(context);
        RamblerFlagRuntime.clearForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "l";
        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n";
        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m";
    }

    // ---- Rule 1: opt-in, default OFF ----

    @Test
    public void automaticLearningIsOffUntilTheUserEnablesIt() {
        setAutoLearnEnabled(false);
        assertFalse("default must be off",
                RamblerEnhancementsSettings.DEFAULT_AUTO_LEARN_FIXES);
        assertFalse(RamblerEnhancementsSettings.readAutoLearnFixesEnabled(context));

        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertTrue("nothing may be learned while disabled", dictionary.words.isEmpty());
        assertEquals("and nothing may be recorded at all",
                0, RamblerLearnedFixes.readRecords(context).size());
    }

    // ---- Rule 3: two consistent corrections ----

    @Test
    public void doesNotLearnAfterOneCorrection() {
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));

        assertTrue("one correction must not reach the dictionary", dictionary.words.isEmpty());
        assertEquals("it stays a candidate, not a learned fix",
                1, RamblerLearnedFixes.tracking(RamblerLearnedFixes.readRecords(context)).size());
        assertTrue(RamblerLearnedFixes.learned(RamblerLearnedFixes.readRecords(context)).isEmpty());
    }

    @Test
    public void learnsAfterTwoIdenticalCorrections() {
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertTrue(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));

        assertEquals("the corrected word reaches the dictionary once", 1, dictionary.words.size());
        assertEquals(MEANT, dictionary.words.get(0));

        List<RamblerLearnedFixes.FixRecord> learned =
                RamblerLearnedFixes.learned(RamblerLearnedFixes.readRecords(context));
        assertEquals(1, learned.size());
        assertEquals(2, learned.get(0).count);
        assertEquals(0, learned.get(0).contradictions);
        assertNotNull(toast.lastMessage);
        assertTrue(toast.lastMessage.contains(MEANT));
    }

    @Test
    public void aContradictingCorrectionNeverPromotes() {
        // Two identical corrections, then the reverse pair: ambiguous evidence must not promote.
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(MEANT, MEANT, HEARD)));

        assertTrue("ambiguous meanings must not be learned", dictionary.words.isEmpty());
    }

    // ---- Rule 2: honour the dictionary ceiling ----

    @Test
    public void refusesToLearnOnceTheCeilingIsReached() {
        dictionary.atCeiling = true;
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));

        assertEquals("the bridge must never be asked while at the ceiling", 0, dictionary.addCalls);
        assertTrue(dictionary.words.isEmpty());
        assertTrue("nothing is recorded either: fail closed, not half-open",
                RamblerLearnedFixes.readRecords(context).isEmpty());
    }

    @Test
    public void theCeilingIsTheBridgeCeiling() {
        assertEquals("learner must never exceed the biasing dictionary ceiling",
                500, RamblerMuseStatsBridge.MAX_WORDS);
        assertTrue("per-session budget must stay far below the ceiling",
                RamblerLearnedFixesTracker.SESSION_MAX_WORDS < RamblerMuseStatsBridge.MAX_WORDS);
        assertEquals("two corrections, never one", 2, RamblerLearnedFixes.MINIMUM_COUNT);
    }

    // ---- Rule 6: never learn in password / PIN / incognito fields ----

    @Test
    public void ignoresSensitiveFields() {
        EditorInfo password = new EditorInfo();
        password.inputType = InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        assertTrue("guard must recognise a password field",
                RamblerTextPipeline.isSensitiveOrIncognitoField(password));

        RamblerLearnedFixesTracker.onDictationCommitted(
                context, null, password, "secret", "secret");
        assertFalse("nothing may be tracked in a password field",
                RamblerLearnedFixesTracker.isTrackingForTesting());
        assertTrue(RamblerLearnedFixes.readRecords(context).isEmpty());
        assertTrue(dictionary.words.isEmpty());

        EditorInfo incognito = new EditorInfo();
        incognito.inputType = InputType.TYPE_CLASS_TEXT;
        incognito.imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING;
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(incognito));
        RamblerLearnedFixesTracker.onDictationCommitted(
                context, null, incognito, "secret", "secret");
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());
    }

    @Test
    public void aSpanLeftOverFromANormalFieldCannotLearnOnceASensitiveFieldIsSeen() {
        // Simulate the switch: a normal span is being followed, then a PIN field opens.
        EditorInfo pin = new EditorInfo();
        pin.inputType = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        assertTrue(RamblerTextPipeline.isSensitiveOrIncognitoField(pin));
        RamblerLearnedFixesTracker.onFieldChanged(context, pin);

        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT));
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT));
        assertTrue("learning must stay suppressed after a sensitive field",
                dictionary.words.isEmpty());
    }

    @Test
    public void aNormalFieldIsNotTreatedAsSensitive() {
        EditorInfo plain = new EditorInfo();
        plain.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
        assertFalse(RamblerTextPipeline.isSensitiveOrIncognitoField(plain));
    }

    // ---- Rule 4: per-session budget, reset by a session boundary ----

    @Test
    public void thePerSessionBudgetCapsWordsAndResetsAfterASession() {
        assertEquals(5, RamblerLearnedFixesTracker.SESSION_MAX_WORDS);

        for (int i = 0; i < RamblerLearnedFixesTracker.SESSION_MAX_WORDS; i++) {
            assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(
                    context, edit("heard" + i, "heard" + i, "meant" + i)));
            assertTrue("promotion " + i + " is inside the session budget",
                    RamblerLearnedFixesTracker.handleSettledEdit(
                            context, edit("heard" + i, "heard" + i, "meant" + i)));
        }
        assertEquals(RamblerLearnedFixesTracker.SESSION_MAX_WORDS, dictionary.addCalls);

        // A sixth word in the same session must be refused, however often it repeats.
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(
                context, edit("heard6", "heard6", "meant6")));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(
                context, edit("heard6", "heard6", "meant6")));
        assertEquals("a burst of corrections must not flood the dictionary",
                RamblerLearnedFixesTracker.SESSION_MAX_WORDS, dictionary.addCalls);
        assertFalse(dictionary.words.contains("meant6"));

        // The keyboard hiding ends the session, so the budget is available again.
        RamblerLearnedFixesTracker.onKeyboardHidden();
        assertEquals(0, RamblerLearnedFixesTracker.sessionPromotedWordsForTesting());

        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(
                context, edit("heard6", "heard6", "meant6")));
        assertTrue("a fresh session may learn again",
                RamblerLearnedFixesTracker.handleSettledEdit(
                        context, edit("heard6", "heard6", "meant6")));
        assertTrue(dictionary.words.contains("meant6"));
    }

    // ---- Rule 7: fail closed ----

    @Test
    public void aFailingDictionaryNeverThrows() {
        RamblerLearnedFixesTracker.setDictionaryForTesting(new FakeDictionary() {
            @Override
            public boolean addWords(Context context, List<String> words) {
                throw new IllegalStateException("backend exploded");
            }
        });
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT));
        assertFalse("a throwing backend must not surface as success",
                RamblerLearnedFixesTracker.handleSettledEdit(context, edit(HEARD, HEARD, MEANT)));
    }

    // ---- Two-correction rule details ----

    @Test
    public void aCaseOnlyChangeWithoutIntentIsNotAFix() {
        // HELLO -> hello is a pure case change with no intentional capitals: not a correction.
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit("HELLO", "HELLO", "hello"));
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit("HELLO", "HELLO", "hello"));
        assertTrue(dictionary.words.isEmpty());
        assertTrue(RamblerLearnedFixes.readRecords(context).isEmpty());
    }

    @Test
    public void aPhraseLongerThanThreeWordsIsNotAFix() {
        String heard = "one two three four";
        String meant = "five six seven eight";
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(heard, heard, meant));
        RamblerLearnedFixesTracker.handleSettledEdit(context, edit(heard, heard, meant));
        assertTrue(dictionary.words.isEmpty());
    }

    @Test
    public void readsBeforeAndAfterFromGboardPdxLayoutInNonEmptyAndMidCursorFields() {
        FakePcn pcn = new FakePcn();
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c ";
        pcn.selected = "";
        pcn.after = " \u09af\u09be\u09ac";

        RamblerLearnedFixesTracker.SurroundingText surrounding =
                RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32);
        assertNotNull(surrounding);
        assertEquals(pcn.before, surrounding.before);
        assertEquals(pcn.after, surrounding.after);

        EditorInfo editor = new EditorInfo();
        editor.packageName = "com.example.notes";
        editor.fieldId = 1;
        editor.inputType = InputType.TYPE_CLASS_TEXT;

        // First dictation in a non-empty, mid-cursor field -> manual fix -> mic tap settles.
        RamblerLearnedFixesTracker.onDictationCommitted(context, pcn, editor, HEARD, HEARD);
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c " + HEARD;
        RamblerLearnedFixesTracker.observeOnceForTesting();
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c " + MEANT;
        RamblerDictationStats.onVoiceStart();
        assertTrue("first correction must stay pending", dictionary.words.isEmpty());
        assertEquals(1, RamblerLearnedFixes.tracking(RamblerLearnedFixes.readRecords(context)).size());

        // Second identical dictation + fix in a non-empty field promotes meant word.
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c " + MEANT + " \u09af\u09be\u09ac\u0964 ";
        pcn.after = "";
        RamblerLearnedFixesTracker.onDictationCommitted(context, pcn, editor, HEARD, HEARD);
        pcn.before = pcn.before + HEARD;
        RamblerLearnedFixesTracker.observeOnceForTesting();
        pcn.before = "\u0986\u09ae\u09bf \u0986\u099c " + MEANT + " \u09af\u09be\u09ac\u0964 " + MEANT;
        RamblerDictationStats.onVoiceStart();

        assertEquals(1, dictionary.words.size());
        assertEquals(MEANT, dictionary.words.get(0));
        assertNotNull(toast.lastMessage);
        assertTrue(toast.lastMessage.contains(MEANT));
    }

    @Test
    public void surroundingLookupFailsClosedWhenConfiguredMethodIsMissingOrToString() {
        FakePcn pcn = new FakePcn();
        pcn.before = "before";
        pcn.after = "after";

        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "missing";
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));

        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "toString";
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));

        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n";
        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "n";
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));

        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m";
        RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "missing";
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
    }

    @Test
    public void keyboardHiddenHookResetsSessionBudget() {
        for (int i = 0; i < RamblerLearnedFixesTracker.SESSION_MAX_WORDS; i++) {
            assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(
                    context, edit("heard" + i, "heard" + i, "meant" + i)));
            assertTrue(RamblerLearnedFixesTracker.handleSettledEdit(
                    context, edit("heard" + i, "heard" + i, "meant" + i)));
        }
        assertEquals(RamblerLearnedFixesTracker.SESSION_MAX_WORDS, dictionary.addCalls);

        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(
                context, edit("heard5", "heard5", "meant5")));
        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(
                context, edit("heard5", "heard5", "meant5")));
        assertEquals(RamblerLearnedFixesTracker.SESSION_MAX_WORDS, dictionary.addCalls);

        RamblerAtMentionStripRuntime.onInputWindowHidden();
        assertEquals(0, RamblerLearnedFixesTracker.sessionPromotedWordsForTesting());

        assertFalse(RamblerLearnedFixesTracker.handleSettledEdit(
                context, edit("heard5", "heard5", "meant5")));
        assertTrue(RamblerLearnedFixesTracker.handleSettledEdit(
                context, edit("heard5", "heard5", "meant5")));
        assertTrue(dictionary.words.contains("meant5"));
    }

    @Test
    public void voiceStartDoesNotReadSurroundingOrLearnAfterSensitiveField() {
        FakePcn pcn = new FakePcn();
        pcn.before = "hello ";
        EditorInfo normal = new EditorInfo();
        normal.packageName = "com.example.notes";
        normal.fieldId = 1;
        normal.inputType = InputType.TYPE_CLASS_TEXT;

        RamblerLearnedFixesTracker.onDictationCommitted(context, pcn, normal, HEARD, HEARD);
        assertTrue(RamblerLearnedFixesTracker.isTrackingForTesting());

        EditorInfo pin = new EditorInfo();
        pin.packageName = "com.example.bank";
        pin.fieldId = 2;
        pin.inputType = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        RamblerLearnedFixesTracker.onFieldChanged(context, pin);

        int callsBeforeVoiceStart = pcn.readCalls;
        RamblerDictationStats.onVoiceStart();

        assertEquals(callsBeforeVoiceStart, pcn.readCalls);
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());
        assertTrue(dictionary.words.isEmpty());
    }

    // ---- helpers ----

    /** Models Gboard 18.5.4's pdx layout: l()=selected, m()=after, n()=before, toString()=full. */
    private static final class FakePdx {
        private final CharSequence before;
        private final CharSequence selected;
        private final CharSequence after;

        FakePdx(CharSequence before, CharSequence selected, CharSequence after) {
            this.before = before;
            this.selected = selected;
            this.after = after;
        }

        public CharSequence l() {
            return selected;
        }

        public CharSequence m() {
            return after;
        }

        public CharSequence n() {
            return before;
        }

        @Override
        public String toString() {
            return String.valueOf(before) + selected + after;
        }
    }

    private static final class FakePcn {
        String before = "";
        String selected = "";
        String after = "";
        int readCalls;

        public FakePdx l(int beforeLen, int afterLen, int flags) {
            readCalls++;
            return new FakePdx(before, selected, after);
        }
    }

    private void setAutoLearnEnabled(boolean enabled) {
        RamblerEnhancementsSettings.preferencesOrNull(context)
                .edit()
                .putBoolean(RamblerEnhancementsSettings.PREF_KEY_AUTO_LEARN_FIXES, enabled)
                .commit();
    }

    private static RamblerLearnedFixes.DictationEdit edit(
            String heard, String inserted, String meant) {
        List<RamblerLearnedFixes.EditPair> pairs = new ArrayList<RamblerLearnedFixes.EditPair>();
        pairs.add(new RamblerLearnedFixes.EditPair(heard, inserted, meant));
        return new RamblerLearnedFixes.DictationEdit(
                RamblerLearnedFixes.Outcome.EDITED,
                pairs,
                1,
                1,
                Collections.<List<String>>emptyList());
    }

    private static class FakeDictionary implements RamblerLearnedFixesTracker.Dictionary {
        final List<String> words = new ArrayList<String>();
        int addCalls;
        boolean atCeiling;

        @Override
        public boolean isAtCeiling(Context context) {
            return atCeiling;
        }

        @Override
        public boolean addWords(Context context, List<String> additions) {
            addCalls++;
            words.addAll(additions);
            return true;
        }
    }

    @Test
    public void nfcDecomposedBengaliWithZwjTokenizesAndMatchesConsistentKeys() {
        List<RamblerLearnedFixes.Word> words =
                RamblerLearnedFixes.tokenizeWords("বা\u09a1\u09bc\u09c0 ও র\u200d্যা cafe\u0301");
        assertEquals(4, words.size());
        assertEquals(
                java.text.Normalizer.normalize("\u09ac\u09be\u09dc\u09c0", java.text.Normalizer.Form.NFC),
                words.get(0).text);
        assertEquals("র\u200d্যা", words.get(2).text);
        assertEquals("caf\u00e9", words.get(3).text);
        assertEquals(
                RamblerLearnedFixes.wordKey("\u09ac\u09be\u09dc\u09c0"),
                RamblerLearnedFixes.wordKey("বা\u09a1\u09bc\u09c0"));
        assertEquals(
                RamblerLearnedFixes.wordKey("caf\u00e9"),
                RamblerLearnedFixes.wordKey("cafe\u0301"));
    }

    private static final class RecordingToast
            implements RamblerLearnedFixesTracker.ToastNotifier {
        String lastMessage;

        @Override
        public void showToast(Context context, String message) {
            lastMessage = message;
        }
    }
}
