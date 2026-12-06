package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Test;

public final class RamblerSwiftKeyStripCaseTest {
    static final class FakeCandidate {
        CharSequence text;
        Object payload;

        FakeCandidate(String text, Object payload) {
            this.text = text;
            this.payload = payload;
        }
    }

    static final class UnrelatedHolder {
        CharSequence other;
    }

    @After
    public void tearDown() {
        RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripRecase.resetForTesting();
        RamblerAtMentionStripRuntime.resetSessionForTesting();
    }

    @Test
    public void stripFollowsSwiftKeyShiftAndCapsLock() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> title = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5);
        assertNotNull(title);
        assertEquals("Hello", title.get(0));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        List<String> upper = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5);
        assertNotNull(upper);
        assertEquals("HELLO", upper.get(0));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5));
    }

    @Test
    public void mentionsEmailsDigitIdsBanglaAndEmojiAreNeverRecased() {
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("@username"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("user@example.com"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("alex@example.com"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("11alex"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("বাংলা"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("hello😀"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("12345"));

        assertTrue(RamblerSwiftKeyStripCase.isRecasable("hello"));
        assertTrue(RamblerSwiftKeyStripCase.isRecasable("iPhone"));
        assertEquals("Hello", RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HELLO", RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_UPPER));
        assertEquals("বাংলা", RamblerSwiftKeyStripCase.applyCase("বাংলা", RamblerSwiftKeyStripCase.CASE_UPPER));
    }

    @Test
    public void midWordStripChangeCoversWholeWordNotJustTypedPrefix() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> candidates = RamblerSwiftKeyStripCase.buildCaseCandidates("say he", "llo world", 5);
        assertNotNull(candidates);
        assertEquals("Hello", candidates.get(0));
    }

    @Test
    public void stripCaseModeAcceptsEveryCycleStep() {
        RamblerSwiftKeyStripCase.resetForTesting();
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertEquals("the third step must return to lowercase, not stick", 
                RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
    }

    @Test
    public void offersEveryCasingAtOnceSoTheStripIsNotLeftWithOneWord() {
        RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> title = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 3);
        assertNotNull(title);
        assertEquals(3, title.size());
        assertEquals("Hello", title.get(0));
        assertTrue(title.contains("HELLO"));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        List<String> upper = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 3);
        assertNotNull(upper);
        assertEquals(3, upper.size());
        assertEquals("HELLO", upper.get(0));

        RamblerSwiftKeyStripCase.resetForTesting();
    }

    @Test
    public void committedWordGetsATrailingSpaceLikeGboardsOwnSuggestions() {
        assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace(null));
        assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace(""));
        assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace("next"));
        assertFalse("already separated", RamblerAtMentionStripRuntime.needsTrailingSpace(" next"));
        assertFalse("punctuation stays glued", RamblerAtMentionStripRuntime.needsTrailingSpace(","));
        assertFalse(RamblerAtMentionStripRuntime.needsTrailingSpace("."));
        assertTrue("an opening bracket is a word boundary, so a space is right",
                RamblerAtMentionStripRuntime.needsTrailingSpace("("));
    }

    @Test
    public void applyCaseNoneDowncastsUpperAndMixedWords() {
        assertEquals("hello",
                RamblerSwiftKeyStripCase.applyCase("Hello", RamblerSwiftKeyStripCase.CASE_NONE));
        assertEquals("bangla",
                RamblerSwiftKeyStripCase.applyCase("BANGLA", RamblerSwiftKeyStripCase.CASE_NONE));
        assertEquals("Hello",
                RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HELLO",
                RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_UPPER));
    }

    @Test
    public void modeResetAndSessionBoundaryNotifyRuntimeSyncObserver() {
        final int[] lastMode = {-1};
        final boolean[] lastSessionReset = {false};
        final int[] callCount = {0};
        RamblerSwiftKeyStripCase.setSyncObserverForTesting(
                new RamblerSwiftKeyStripCase.SyncObserver() {
                    @Override
                    public void onModeSynced(int mode, boolean sessionReset) {
                        lastMode[0] = mode;
                        lastSessionReset[0] = sessionReset;
                        callCount[0]++;
                    }
                });

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE, lastMode[0]);
        assertFalse(lastSessionReset[0]);

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER, lastMode[0]);

        // Tapping a re-cased suggestion resets strip mode to CASE_NONE and must sync runtime.
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, lastMode[0]);
        assertFalse(lastSessionReset[0]);
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());

        // Keyboard hide / view change resets session state cleanly.
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        RamblerSwiftKeyStripCase.resetSessionState();
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, lastMode[0]);
        assertTrue(lastSessionReset[0]);
        assertEquals(5, callCount[0]);
    }

    @Test
    public void touchingWordNeverHijacksMentionsCommandsHashtagsEmailsOrPlusTokens() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);

        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("@hello", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("ask @hello", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("/plan", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("run /compact", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("#hello", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("love #tech", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("alice@example.com", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("alice@gm", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("user.name", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("+tag", "", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("ali", "ce@example.com", 5));
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("user", ".name@example.com", 5));

        // Normal sentence-final period right after the cursor still recases the word cleanly.
        List<String> beforePeriod = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", ".", 5);
        assertNotNull(beforePeriod);
        assertEquals("Hello", beforePeriod.get(0));
    }

    @Test
    public void combiningMarksAndZwjAreIncludedInTouchingWord() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);

        // NFD accented Latin word ("cafe" + combining acute accent U+0301) stays intact.
        int[] nfdLen = RamblerSwiftKeyStripCase.touchingWordLengths("say cafe\u0301", "");
        assertNotNull(nfdLen);
        assertEquals(5, nfdLen[0]);
        assertEquals(0, nfdLen[1]);
        List<String> accented = RamblerSwiftKeyStripCase.buildCaseCandidates("say cafe\u0301", "", 5);
        assertNotNull(accented);
        assertEquals("Cafe\u0301", accented.get(0));

        // Bengali word with combining spacing marks and ZWJ is extracted whole (and rejected as non-cased).
        int[] bnLen = RamblerSwiftKeyStripCase.touchingWordLengths(
                "\u0986\u09ae\u09be\u09b0 \u09ac\u09be\u0982\u09b2\u09be", "");
        assertNotNull(bnLen);
        assertEquals(5, bnLen[0]);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates(
                "\u0986\u09ae\u09be\u09b0 \u09ac\u09be\u0982\u09b2\u09be", "", 5));

        int[] zwjLen = RamblerSwiftKeyStripCase.touchingWordLengths(
                "\u09b0\u200d\u09cd\u09af\u09be\u09ac", "");
        assertNotNull(zwjLen);
        assertEquals(6, zwjLen[0]);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates(
                "\u09b0\u200d\u09cd\u09af\u09be\u09ac", "", 5));
    }

    @Test
    public void thirdShiftTapDirectlyRestoresRecasedCandidatesWithoutLeavingMutations()
            throws Exception {
        Field textField = FakeCandidate.class.getDeclaredField("text");
        textField.setAccessible(true);
        Field payloadField = FakeCandidate.class.getDeclaredField("payload");
        payloadField.setAccessible(true);
        RamblerAtMentionStripRuntime.setTestRestoreFieldsForTesting(textField, payloadField);

        Object origPayload = new Object();
        FakeCandidate hello = new FakeCandidate("hello", origPayload);
        List<Object> candidates = new ArrayList<Object>(Arrays.asList(hello));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        assertEquals(1, RamblerSwiftKeyStripRecase.recaseInPlace(
                candidates, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_TITLE, 5, 0));
        assertEquals("Hello", hello.text.toString());

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        assertEquals(1, RamblerSwiftKeyStripRecase.recaseInPlace(
                candidates, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_UPPER, 5, 0));
        assertEquals("HELLO", hello.text.toString());
        assertTrue(RamblerSwiftKeyStripRecase.hasMutations());

        // 3rd Shift tap (CASE_UPPER -> CASE_NONE) must directly restore original text & payload.
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertEquals("hello", hello.text.toString());
        assertSame(origPayload, hello.payload);
        assertFalse(RamblerSwiftKeyStripRecase.hasMutations());
    }

    @Test
    public void recaseInPlaceRecordsOriginalsOnlyAfterRealMutationAndRevertsHelloFromUpper()
            throws Exception {
        Field textField = FakeCandidate.class.getDeclaredField("text");
        textField.setAccessible(true);
        Field payloadField = FakeCandidate.class.getDeclaredField("payload");
        payloadField.setAccessible(true);

        // 1. No-op recase ("Hello" under CASE_TITLE) must NOT record mutations.
        Object origPayload = new Object();
        FakeCandidate proper = new FakeCandidate("Hello", origPayload);
        List<Object> list = new ArrayList<Object>(Arrays.asList(proper));
        assertEquals(0, RamblerSwiftKeyStripRecase.recaseInPlace(
                list, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_TITLE, 5, 0));
        assertFalse(RamblerSwiftKeyStripRecase.hasMutations());
        assertSame(origPayload, proper.payload);

        // 2. Failed write (wrong declaring class field) must NOT record mutations.
        Field unrelatedField = UnrelatedHolder.class.getDeclaredField("other");
        unrelatedField.setAccessible(true);
        FakeCandidate lower = new FakeCandidate("hello", origPayload);
        assertEquals(0, RamblerSwiftKeyStripRecase.recaseInPlace(
                new ArrayList<Object>(Arrays.asList(lower)),
                FakeCandidate.class, unrelatedField, payloadField,
                RamblerSwiftKeyStripCase.CASE_UPPER, 5, 0));
        assertFalse(RamblerSwiftKeyStripRecase.hasMutations());

        // 3. "Hello" -> CASE_UPPER ("HELLO") -> CASE_TITLE reverts back to "Hello" + original payload!
        assertEquals(1, RamblerSwiftKeyStripRecase.recaseInPlace(
                list, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_UPPER, 5, 0));
        assertEquals("HELLO", proper.text.toString());
        assertTrue(RamblerSwiftKeyStripRecase.hasMutations());

        assertEquals(1, RamblerSwiftKeyStripRecase.recaseInPlace(
                list, FakeCandidate.class, textField, payloadField,
                RamblerSwiftKeyStripCase.CASE_TITLE, 5, 0));
        assertEquals("Hello", proper.text.toString());
        assertSame(origPayload, proper.payload);
        assertFalse(RamblerSwiftKeyStripRecase.hasMutations());
    }
}
