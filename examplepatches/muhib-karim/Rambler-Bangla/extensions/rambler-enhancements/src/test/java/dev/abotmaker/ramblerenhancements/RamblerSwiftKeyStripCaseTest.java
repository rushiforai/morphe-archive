package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.After;
import org.junit.Test;

public final class RamblerSwiftKeyStripCaseTest {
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
    public void buildCaseCandidatesReturnsSingleCenteredFallbackChipPerMode() {
        RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> title = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 3);
        assertNotNull(title);
        assertEquals(1, title.size());
        assertEquals("Hello", title.get(0));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        List<String> upper = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 3);
        assertNotNull(upper);
        assertEquals(1, upper.size());
        assertEquals("HELLO", upper.get(0));

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_LOWER);
        List<String> lower = RamblerSwiftKeyStripCase.buildCaseCandidates("say HELLO", "", 3);
        assertNotNull(lower);
        assertEquals(1, lower.size());
        assertEquals("hello", lower.get(0));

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
    public void nextModeOnShiftTapMatchesSwiftKeyCyclesAcrossLowerTitleAndCapsLock() {
        long off = RamblerSwiftKeyStripCase.KEYBOARD_SHIFT_OFF;
        long single = RamblerSwiftKeyStripCase.KEYBOARD_SHIFT_SINGLE;
        long autoCap = RamblerSwiftKeyStripCase.KEYBOARD_AUTO_CAPS;
        long shiftLock = RamblerSwiftKeyStripCase.KEYBOARD_SHIFT_LOCK;
        long caps = RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK;

        // Bitmask helpers distinguish single shift / auto-cap from both Caps Lock representations.
        assertFalse(RamblerSwiftKeyStripCase.isCapsLockState(off));
        assertFalse(RamblerSwiftKeyStripCase.isCapsLockState(single));
        assertFalse(RamblerSwiftKeyStripCase.isCapsLockState(autoCap));
        assertTrue(RamblerSwiftKeyStripCase.isCapsLockState(caps));
        assertTrue(RamblerSwiftKeyStripCase.isCapsLockState(shiftLock));
        assertTrue(RamblerSwiftKeyStripCase.isSingleShiftState(single));
        assertTrue(RamblerSwiftKeyStripCase.isSingleShiftState(0x41L));
        assertTrue(RamblerSwiftKeyStripCase.isSingleShiftState(autoCap));
        assertFalse(RamblerSwiftKeyStripCase.isSingleShiftState(caps));
        assertFalse(RamblerSwiftKeyStripCase.isSingleShiftState(shiftLock));

        // Lowercase word ("how"): OFF -> Title -> UPPER -> OFF (original).
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, off, false, true));
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_TITLE, single, false, true));
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_UPPER, caps, false, true));

        // Title-case word ("Helo"): OFF -> Title -> UPPER -> explicit lower -> Title.
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, off, true, true));
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_TITLE, single, true, true));
        assertEquals(RamblerSwiftKeyStripCase.CASE_LOWER,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_UPPER, caps, true, true));
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_LOWER, off, true, true));

        // Already ALL CAPS ("HOW") or Caps Lock next-word prediction: CAPS_LOCK -> lower -> Title -> UPPER.
        assertEquals(RamblerSwiftKeyStripCase.CASE_LOWER,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, caps, true, true));
        assertEquals(RamblerSwiftKeyStripCase.CASE_LOWER,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, caps, true, false));

        // Auto-Caps sentence start (0x1L or 0x20000000000L): 1 tap cancels to lowercase/OFF, never jumps to Caps Lock.
        assertEquals(RamblerSwiftKeyStripCase.CASE_LOWER,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, single, true, false));
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, single, false, false));
        assertEquals(RamblerSwiftKeyStripCase.CASE_LOWER,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, autoCap, true, false));
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, autoCap, false, false));
        // Both Caps Lock masks (0x60000000000L and 0x3L) unlock cleanly in one Shift tap.
        assertEquals(RamblerSwiftKeyStripCase.CASE_LOWER,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_UPPER, shiftLock, true, true));
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.nextModeOnShiftTap(
                        RamblerSwiftKeyStripCase.CASE_NONE, shiftLock, false, true));
    }

    @Test
    public void hyphenatedWordsStayNonRecasableSoWordBoundariesNeverCorrupt() {
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("e-mail"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("well-known"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("e-mail@example.com"));
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("e-mail", "", 5));
    }

    @Test
    public void curlyApostropheAndMultiWordPhrasesFollowSentenceCaseNotTitlePerWord() {
        assertTrue(RamblerSwiftKeyStripCase.isRecasable("how\u2019s"));
        assertTrue(RamblerSwiftKeyStripCase.isRecasable("how are"));
        assertEquals("How\u2019s",
                RamblerSwiftKeyStripCase.applyCase("how\u2019s", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HOW\u2019S",
                RamblerSwiftKeyStripCase.applyCase("how\u2019s", RamblerSwiftKeyStripCase.CASE_UPPER));
        assertEquals("how\u2019s",
                RamblerSwiftKeyStripCase.applyCase("HOW\u2019S", RamblerSwiftKeyStripCase.CASE_LOWER));

        assertEquals("How are",
                RamblerSwiftKeyStripCase.applyCase("how are", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HOW ARE",
                RamblerSwiftKeyStripCase.applyCase("how are", RamblerSwiftKeyStripCase.CASE_UPPER));
        assertEquals("are you",
                RamblerSwiftKeyStripCase.applyCase("ARE YOU", RamblerSwiftKeyStripCase.CASE_LOWER));

        assertFalse(RamblerSwiftKeyStripCase.isRecasable("\ud83c\udd98"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("\ud83e\udec2 \ud83d\udc4b"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("50%"));
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("foo.bar"));
    }
}
