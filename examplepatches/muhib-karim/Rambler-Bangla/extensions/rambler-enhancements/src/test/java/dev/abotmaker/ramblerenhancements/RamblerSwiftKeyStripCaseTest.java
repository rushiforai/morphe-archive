package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import org.junit.*;

import java.util.List;

public final class RamblerSwiftKeyStripCaseTest {
    @After
    public void tearDown() {
        RamblerSwiftKeyStripCase.resetForTesting(); RamblerSwiftKeyStripRecase.resetForTesting();
        RamblerAtMentionStripRuntime.resetSessionForTesting();
    }

    @Test
    public void stripFollowsSwiftKeyShiftAndCapsLock() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> t = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5);
        assertNotNull(t); assertEquals("Hello", t.get(0));
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        List<String> u = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5);
        assertNotNull(u); assertEquals("HELLO", u.get(0));
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", "", 5));
    }

    @Test
    public void mentionsEmailsDigitIdsBanglaAndEmojiAreNeverRecased() {
        for (String no : new String[]{"@username", "user@example.com", "alex@example.com", "11alex", "বাংলা", "hello😀", "12345"})
            assertFalse(RamblerSwiftKeyStripCase.isRecasable(no));
        assertTrue(RamblerSwiftKeyStripCase.isRecasable("hello") && RamblerSwiftKeyStripCase.isRecasable("iPhone"));
        assertEquals("Hello", RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HELLO", RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_UPPER));
        assertEquals("বাংলা", RamblerSwiftKeyStripCase.applyCase("বাংলা", RamblerSwiftKeyStripCase.CASE_UPPER));
    }

    @Test
    public void midWordStripChangeCoversWholeWordNotJustTypedPrefix() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        List<String> c = RamblerSwiftKeyStripCase.buildCaseCandidates("say he", "llo world", 5);
        assertNotNull(c); assertEquals("Hello", c.get(0));
    }

    @Test
    public void stripCaseModeAcceptsEveryCycleStep() {
        RamblerSwiftKeyStripCase.resetForTesting();
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE, RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER, RamblerSwiftKeyStripCase.currentShiftCaseMode());
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());
    }

    @Test
    public void buildCaseCandidatesReturnsSingleCenteredFallbackChipPerMode() {
        RamblerSwiftKeyStripCase.resetForTesting();
        Object[][] cases = {
                {RamblerSwiftKeyStripCase.CASE_TITLE, "say hello", "Hello"},
                {RamblerSwiftKeyStripCase.CASE_UPPER, "say hello", "HELLO"},
                {RamblerSwiftKeyStripCase.CASE_LOWER, "say HELLO", "hello"}
        };
        for (Object[] row : cases) {
            RamblerSwiftKeyStripCase.setShiftCaseMode(null, (Integer) row[0]);
            List<String> res = RamblerSwiftKeyStripCase.buildCaseCandidates((String) row[1], "", 3);
            assertNotNull(res); assertEquals(1, res.size()); assertEquals(row[2], res.get(0));
        }
        RamblerSwiftKeyStripCase.resetForTesting();
    }

    @Test
    public void committedWordGetsATrailingSpaceLikeGboardsOwnSuggestions() {
        for (String s : new String[]{null, "", "next", "("}) assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace(s));
        for (String s : new String[]{" next", ",", "."}) assertFalse(RamblerAtMentionStripRuntime.needsTrailingSpace(s));
    }

    @Test
    public void applyCaseNoneDowncastsUpperAndMixedWords() {
        assertEquals("hello", RamblerSwiftKeyStripCase.applyCase("Hello", RamblerSwiftKeyStripCase.CASE_NONE));
        assertEquals("bangla", RamblerSwiftKeyStripCase.applyCase("BANGLA", RamblerSwiftKeyStripCase.CASE_NONE));
        assertEquals("Hello", RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HELLO", RamblerSwiftKeyStripCase.applyCase("hello", RamblerSwiftKeyStripCase.CASE_UPPER));
    }

    @Test
    public void modeResetAndSessionBoundaryNotifyRuntimeSyncObserver() {
        final int[] lastMode = {-1}, calls = {0}; final boolean[] lastReset = {false};
        RamblerSwiftKeyStripCase.setSyncObserverForTesting((mode, sessionReset) -> { lastMode[0] = mode; lastReset[0] = sessionReset; calls[0]++; });
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE, lastMode[0]); assertFalse(lastReset[0]);
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER, lastMode[0]);
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_NONE);
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, lastMode[0]); assertFalse(lastReset[0]);
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());

        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_UPPER);
        RamblerSwiftKeyStripCase.resetSessionState();
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, lastMode[0]); assertTrue(lastReset[0]); assertEquals(5, calls[0]);
    }

    @Test
    public void touchingWordNeverHijacksMentionsCommandsHashtagsEmailsOrPlusTokens() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        for (String[] p : new String[][]{{"@hello", ""}, {"ask @hello", ""}, {"/plan", ""}, {"run /compact", ""},
                {"#hello", ""}, {"love #tech", ""}, {"alice@example.com", ""}, {"alice@gm", ""},
                {"user.name", ""}, {"+tag", ""}, {"ali", "ce@example.com"}, {"user", ".name@example.com"}})
            assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates(p[0], p[1], 5));
        List<String> bp = RamblerSwiftKeyStripCase.buildCaseCandidates("say hello", ".", 5);
        assertNotNull(bp); assertEquals("Hello", bp.get(0));
    }

    @Test
    public void combiningMarksAndZwjAreIncludedInTouchingWord() {
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        int[] nfd = RamblerSwiftKeyStripCase.touchingWordLengths("say cafe\u0301", "");
        assertNotNull(nfd); assertEquals(5, nfd[0]); assertEquals(0, nfd[1]);
        List<String> acc = RamblerSwiftKeyStripCase.buildCaseCandidates("say cafe\u0301", "", 5);
        assertNotNull(acc); assertEquals("Cafe\u0301", acc.get(0));

        int[] bn = RamblerSwiftKeyStripCase.touchingWordLengths("\u0986\u09ae\u09be\u09b0 \u09ac\u09be\u0982\u09b2\u09be", "");
        assertNotNull(bn); assertEquals(5, bn[0]);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("\u0986\u09ae\u09be\u09b0 \u09ac\u09be\u0982\u09b2\u09be", "", 5));
        int[] zwj = RamblerSwiftKeyStripCase.touchingWordLengths("\u09b0\u200d\u09cd\u09af\u09be\u09ac", "");
        assertNotNull(zwj); assertEquals(6, zwj[0]);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("\u09b0\u200d\u09cd\u09af\u09be\u09ac", "", 5));
    }

    @Test
    public void nextModeOnShiftTapMatchesSwiftKeyCyclesAcrossLowerTitleAndCapsLock() {
        long off = RamblerSwiftKeyStripCase.KEYBOARD_SHIFT_OFF, single = RamblerSwiftKeyStripCase.KEYBOARD_SHIFT_SINGLE,
                autoCap = RamblerSwiftKeyStripCase.KEYBOARD_AUTO_CAPS, shiftLock = RamblerSwiftKeyStripCase.KEYBOARD_SHIFT_LOCK,
                caps = RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK;
        assertFalse(RamblerSwiftKeyStripCase.isCapsLockState(off) || RamblerSwiftKeyStripCase.isCapsLockState(single) || RamblerSwiftKeyStripCase.isCapsLockState(autoCap));
        assertTrue(RamblerSwiftKeyStripCase.isCapsLockState(caps) && RamblerSwiftKeyStripCase.isCapsLockState(shiftLock));
        assertTrue(RamblerSwiftKeyStripCase.isSingleShiftState(single) && RamblerSwiftKeyStripCase.isSingleShiftState(0x41L) && RamblerSwiftKeyStripCase.isSingleShiftState(autoCap));
        assertFalse(RamblerSwiftKeyStripCase.isSingleShiftState(caps) || RamblerSwiftKeyStripCase.isSingleShiftState(shiftLock));

        int n = RamblerSwiftKeyStripCase.CASE_NONE, t = RamblerSwiftKeyStripCase.CASE_TITLE, u = RamblerSwiftKeyStripCase.CASE_UPPER, l = RamblerSwiftKeyStripCase.CASE_LOWER;
        Object[][] tx = {
                {n, off, false, true, t}, {t, single, false, true, u}, {u, caps, false, true, n},
                {n, off, true, true, t}, {t, single, true, true, u}, {u, caps, true, true, l}, {l, off, true, true, t},
                {n, caps, true, true, l}, {n, caps, true, false, l},
                {n, single, true, false, l}, {n, single, false, false, n},
                {n, autoCap, true, false, l}, {n, autoCap, false, false, n},
                {u, shiftLock, true, true, l}, {n, shiftLock, false, true, n}
        };
        for (Object[] r : tx)
            assertEquals(((Integer) r[4]).intValue(), RamblerSwiftKeyStripCase.nextModeOnShiftTap((Integer) r[0], (Long) r[1], (Boolean) r[2], (Boolean) r[3]));
    }

    @Test
    public void hyphenatedWordsStayNonRecasableSoWordBoundariesNeverCorrupt() {
        assertFalse(RamblerSwiftKeyStripCase.isRecasable("e-mail") || RamblerSwiftKeyStripCase.isRecasable("well-known") || RamblerSwiftKeyStripCase.isRecasable("e-mail@example.com"));
        RamblerSwiftKeyStripCase.setShiftCaseMode(null, RamblerSwiftKeyStripCase.CASE_TITLE);
        assertNull(RamblerSwiftKeyStripCase.buildCaseCandidates("e-mail", "", 5));
    }

    @Test
    public void curlyApostropheAndMultiWordPhrasesFollowSentenceCaseNotTitlePerWord() {
        assertTrue(RamblerSwiftKeyStripCase.isRecasable("how\u2019s") && RamblerSwiftKeyStripCase.isRecasable("how are"));
        assertEquals("How\u2019s", RamblerSwiftKeyStripCase.applyCase("how\u2019s", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HOW\u2019S", RamblerSwiftKeyStripCase.applyCase("how\u2019s", RamblerSwiftKeyStripCase.CASE_UPPER));
        assertEquals("how\u2019s", RamblerSwiftKeyStripCase.applyCase("HOW\u2019S", RamblerSwiftKeyStripCase.CASE_LOWER));
        assertEquals("How are", RamblerSwiftKeyStripCase.applyCase("how are", RamblerSwiftKeyStripCase.CASE_TITLE));
        assertEquals("HOW ARE", RamblerSwiftKeyStripCase.applyCase("how are", RamblerSwiftKeyStripCase.CASE_UPPER));
        assertEquals("are you", RamblerSwiftKeyStripCase.applyCase("ARE YOU", RamblerSwiftKeyStripCase.CASE_LOWER));
        for (String s : new String[]{"\ud83c\udd98", "\ud83e\udec2 \ud83d\udc4b", "50%", "foo.bar"}) assertFalse(RamblerSwiftKeyStripCase.isRecasable(s));
    }
}
