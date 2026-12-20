package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.SharedPreferences;
import android.os.Looper;
import android.text.InputType;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;

import java.util.*;

import dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerSwiftKeyStripRecaseTest {

    private String savedCandidateClass, savedBuilderClass;
    private boolean savedFeatureFlag;

    @Before
    public void setUp() {
        savedCandidateClass = RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS;
        savedBuilderClass = RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS;
        savedFeatureFlag = RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = FakeCandidate.class.getName();
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = FakeBuilder.class.getName();
        RamblerAtMentionStripRuntime.resetStripCaseForTesting();
    }

    @After
    public void tearDown() {
        RamblerAtMentionStripRuntime.resetStripCaseForTesting();
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = savedCandidateClass;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = savedBuilderClass;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = savedFeatureFlag;
    }

    private static FakeBundle newRecaseBundle() {
        FakeBundle b = new FakeBundle();
        b.mirrorRealGboardClear = true;
        b.k.s.enforceGboardClearGate = true;
        return b;
    }

    private static FakeImeService startIme(FakeBundle b, RecInputConn ic, String before) {
        if (before != null) ic.setText(before);
        FakeImeService ime = new FakeImeService(RuntimeEnvironment.getApplication(), b, ic);
        ime.editorInfo = RamblerTestFixtures.editor(null, InputType.TYPE_CLASS_TEXT, 0);
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);
        return ime;
    }

    private static void wireSupply(FakeBundle b, Object delegate) {
        b.onEffectiveTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
    }

    private static List<FakeCandidate> threeCands(String a, String b, String c) {
        return Arrays.asList(new FakeCandidate(a, null, "n0", 1, "m0"), new FakeCandidate(b, null, "n1", 7, "m1"), new FakeCandidate(c, null, "n2", 1, "m2"));
    }

    private static String slot(FakeBundle b, int idx) { return ((FakeCandidate) b.k.s.lastShown.get(idx)).a.toString(); }

    private static FakeEvent selectEvt(Object cand) {
        return new FakeEvent(new FakeKeyData(RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, cand));
    }

    private static void idleMain() { Shadows.shadowOf(Looper.getMainLooper()).idle(); }

    @Test
    public void cloneAndRecasePreservesOrderBestCandidateAndNonTextSlotsWithoutMutatingOriginals() {
        FakeCandidate left = new FakeCandidate("Helo", null, "orig-left", 1, "m0");
        FakeCandidate best = new FakeCandidate("Help", null, "orig-best", 7, "m1");
        FakeCandidate emoji = new FakeCandidate("\ud83c\udd98", null, "orig-emoji", 5, "m2");
        FakeCandidate chip = new FakeCandidate("WordChip", null, "orig-chip", 9, "m3");
        List<FakeCandidate> originals = Arrays.asList(left, best, emoji, chip);

        RamblerSwiftKeyStripRecase.CloneAdapter adapter = new RamblerSwiftKeyStripRecase.CloneAdapter() {
            @Override public CharSequence getText(Object c) { return ((FakeCandidate) c).a; }
            @Override public CharSequence getLabel(Object c) { return ((FakeCandidate) c).b; }
            @Override public int getRenderStyle(Object c) { return ((FakeCandidate) c).w; }
            @Override public Object cloneWithRecasedText(Object o, String t, String l, int mode, int leftLen, int rightLen) {
                FakeCandidate orig = (FakeCandidate) o;
                return new FakeCandidate(t, l, RamblerAtMentionStripRuntime.NativeMentionTag.stripCase(t, leftLen, rightLen, mode), orig.w, orig.decoderMeta);
            }
        };
        assertTrue(RamblerSwiftKeyStripRecase.hasRecasableUppercase(originals, adapter));
        RamblerSwiftKeyStripRecase.RecasedResult upper = RamblerSwiftKeyStripRecase.cloneAndRecase(originals, best, adapter, RamblerSwiftKeyStripCase.CASE_UPPER, 4, 0);
        assertNotNull(upper); assertEquals(2, upper.recasedCount);
        assertEquals("HELO", ((FakeCandidate) upper.candidates.get(0)).a.toString());
        assertEquals("HELP", ((FakeCandidate) upper.candidates.get(1)).a.toString());
        assertSame(upper.candidates.get(1), upper.bestCandidate);
        assertEquals(7, ((FakeCandidate) upper.bestCandidate).w);
        assertEquals("m1", ((FakeCandidate) upper.bestCandidate).decoderMeta);
        assertSame(emoji, upper.candidates.get(2)); assertSame(chip, upper.candidates.get(3));
        assertEquals("Helo", left.a.toString()); assertEquals("Help", best.a.toString()); assertEquals("orig-best", best.m);

        RamblerSwiftKeyStripRecase.RecasedResult lower = RamblerSwiftKeyStripRecase.cloneAndRecase(originals, best, adapter, RamblerSwiftKeyStripCase.CASE_LOWER, 4, 0);
        assertNotNull(lower);
        assertEquals("helo", ((FakeCandidate) lower.candidates.get(0)).a.toString());
        assertEquals("help", ((FakeCandidate) lower.candidates.get(1)).a.toString());
        assertSame(emoji, lower.candidates.get(2));
    }

    @Test
    public void shiftCyclesAllThreeLiveSlotsAndRestoresOriginalsWithExactKeyboardShiftSync() {
        FakeBundle b = newRecaseBundle(); FakeDelegate d = new FakeDelegate(b); wireSupply(b, d);
        FakeImeService ime = startIme(b, new RecInputConn(RuntimeEnvironment.getApplication()), "how");
        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        List<FakeCandidate> originals = threeCands("how's", "how", "how are");
        FakeCandidate left = originals.get(0), center = originals.get(1), right = originals.get(2);

        b.k.s.pendingClear = true;
        assertFalse(RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(d, originals, center, true));
        b.k.s.c(originals, center, true);
        assertFalse(RamblerSwiftKeyStripRecase.hasMutations()); assertFalse(b.k.s.pendingClear);

        FakeController ctrl = b.k.s;
        int k0 = b.kCalls, a0 = ctrl.appendCalls;
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE, RamblerSwiftKeyStripCase.advanceOnShiftTap(ime)); idleMain();
        assertEquals(k0 + 1, b.kCalls); assertEquals(a0 + 1, ctrl.appendCalls); assertEquals(3, ctrl.lastShown.size());
        assertEquals("How's", slot(b, 0)); assertEquals("How", slot(b, 1)); assertEquals("How are", slot(b, 2));
        assertSame(ctrl.lastShown.get(1), ctrl.lastBest); assertEquals(7, ((FakeCandidate) ctrl.lastBest).w);
        assertTrue(ctrl.lastHasMore); assertEquals(0x41L, b.k.d.state);

        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER, RamblerSwiftKeyStripCase.advanceOnShiftTap(ime)); idleMain();
        assertEquals(k0 + 2, b.kCalls); assertEquals(a0 + 2, ctrl.appendCalls);
        assertEquals("HOW'S", slot(b, 0)); assertEquals("HOW", slot(b, 1)); assertEquals("HOW ARE", slot(b, 2));
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK, b.k.d.state);

        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.advanceOnShiftTap(ime)); idleMain();
        assertEquals(k0 + 3, b.kCalls); assertEquals(a0 + 3, ctrl.appendCalls);
        assertSame(left, ctrl.lastShown.get(0)); assertSame(center, ctrl.lastShown.get(1)); assertSame(right, ctrl.lastShown.get(2));
        assertSame(center, ctrl.lastBest); assertEquals(0L, b.k.d.state); assertFalse(RamblerSwiftKeyStripRecase.hasMutations());
    }

    @Test
    public void capsLockCommitKeepsCapsLockAndDoesNotClearIncomingNextWordPredictions() {
        FakeBundle b = newRecaseBundle(); FakeDelegate d = new FakeDelegate(b); wireSupply(b, d);
        RecInputConn ic = new RecInputConn(RuntimeEnvironment.getApplication());
        FakeImeService ime = startIme(b, ic, "how");
        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        List<FakeCandidate> orig = threeCands("how's", "how", "how are");
        RamblerTestFixtures.deliverStockCandidates(b, d, orig, orig.get(1), false);
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime); idleMain();
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime); idleMain();
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK, b.k.d.state);

        FakeCandidate howCaps = (FakeCandidate) b.k.s.lastBest;
        int kBeforeSelect = b.kCalls; b.k.d.evLog.clear();
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, selectEvt(howCaps))); idleMain();
        assertEquals(1, ic.finishComposingCount); assertEquals(3, ic.lastDeletedLeft); assertEquals(0, ic.lastDeletedRight);
        assertEquals("HOW ", ic.getText()); assertEquals(kBeforeSelect, b.kCalls);
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK, b.k.d.state); assertTrue(b.k.d.evLog.isEmpty());
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());

        List<FakeCandidate> nwp = threeCands("ARE", "ARE YOU", "TO");
        RamblerTestFixtures.deliverStockCandidates(b, d, nwp, nwp.get(1), false);
        assertEquals(RamblerSwiftKeyStripCase.CASE_LOWER, RamblerSwiftKeyStripCase.advanceOnShiftTap(ime)); idleMain();
        assertEquals("are", slot(b, 0)); assertEquals("are you", slot(b, 1)); assertEquals("to", slot(b, 2));
        assertEquals(0L, b.k.d.state);

        ic.deleteCalls = 0;
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, selectEvt(b.k.s.lastShown.get(0)))); idleMain();
        assertEquals(0, ic.deleteCalls); assertEquals("HOW are ", ic.getText()); assertEquals(0L, b.k.d.state);
    }

    @Test
    public void fallbackChipReturnsTrueOnlyDuringPendingStripRenderWithoutBlockingDecoder() {
        FakeBundle b = newRecaseBundle(); FakeDelegate d = new FakeDelegate(b); AlternateDelegate alt = new AlternateDelegate(b);
        wireSupply(b, alt);
        FakeImeService ime = startIme(b, new RecInputConn(RuntimeEnvironment.getApplication()), "hello");
        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        RamblerAtMentionStripRuntime.onTextCandidatesUpdated(b, false);
        RamblerSwiftKeyStripCase.setShiftCaseMode(ime, RamblerSwiftKeyStripCase.CASE_UPPER, false, false);
        assertFalse(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(d, 5));

        RamblerSwiftKeyStripCase.resetForTesting(); RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE, RamblerSwiftKeyStripCase.advanceOnShiftTap(ime)); idleMain();
        assertEquals(1, b.k.s.lastShown.size()); assertEquals("Hello", slot(b, 0)); assertNull(b.k.s.lastBest);
    }

    @Test
    public void capsLockFallbackMaskAutoCapClearAndSingleTapUnlockNeverPingPong() {
        FakeBundle b = newRecaseBundle(); FakeDelegate d = new FakeDelegate(b); wireSupply(b, d);
        FakeImeService ime = startIme(b, new RecInputConn(RuntimeEnvironment.getApplication()), "how");
        b.k.d.state = RamblerSwiftKeyStripCase.KEYBOARD_AUTO_CAPS;
        RamblerAtMentionStripRuntime.syncKeyboardShiftState(ime, RamblerSwiftKeyStripCase.CASE_NONE);
        assertEquals(0L, b.k.d.state);

        b.k.d.supportsCapsLock = false; RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        List<FakeCandidate> orig = threeCands("how's", "how", "how are");
        RamblerTestFixtures.deliverStockCandidates(b, d, orig, orig.get(1), false);
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER, RamblerSwiftKeyStripCase.onCapsLockGesture(ime, true)); idleMain();
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_SHIFT_LOCK, b.k.d.state);

        b.k.d.supportsCapsLock = true;
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.onCapsLockGesture(ime, false)); idleMain();
        assertEquals(0L, b.k.d.state); assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());
    }

    @Test
    public void spacebarCommitsRecasedCenterQuickPredictShortcutAndBackspaceUndoesCleanly() {
        FakeBundle b = newRecaseBundle(); FakeDelegate d = new FakeDelegate(b); wireSupply(b, d);
        RecInputConn ic = new RecInputConn(RuntimeEnvironment.getApplication());
        FakeImeService ime = startIme(b, ic, "how");
        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        List<FakeCandidate> orig = threeCands("how's", "how", "how are");
        RamblerTestFixtures.deliverStockCandidates(b, d, orig, orig.get(1), false);

        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime); idleMain();
        assertEquals(1, RamblerSwiftKeyStripCase.tryCommitCenterOnSpacebar(ime, false)); idleMain();
        assertEquals("How ", ic.getText()); assertEquals(0L, b.k.d.state);
        assertTrue(RamblerSwiftKeyStripCase.tryUndoLastSuggestionOnBackspace(ime)); assertEquals("how", ic.getText());

        RamblerTestFixtures.deliverStockCandidates(b, d, orig, orig.get(1), false);
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime); idleMain(); RamblerSwiftKeyStripCase.advanceOnShiftTap(ime); idleMain();
        assertEquals(2, RamblerSwiftKeyStripCase.tryCommitCenterOnSpacebar(ime, false)); idleMain();
        assertEquals("HOW ", ic.getText()); assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK, b.k.d.state);

        RamblerSwiftKeyStripCase.unlockShift(ime); idleMain(); assertEquals(0L, b.k.d.state);
        FakeCandidate nwpBest = new FakeCandidate("are you", null, "nw1", 7, "nm1");
        RamblerTestFixtures.deliverStockCandidates(b, d, Arrays.asList(new FakeCandidate("are", null, "nw0", 1, "nm0"), nwpBest), nwpBest, false);
        assertEquals(1, RamblerSwiftKeyStripCase.tryCommitCenterOnSpacebar(ime, true));
        assertEquals("HOW are you ", ic.getText());
        assertTrue(RamblerSwiftKeyStripCase.tryUndoLastSuggestionOnBackspace(ime)); assertEquals("HOW ", ic.getText());
    }

    @Test
    public void cursorJumpInvalidatesStaleCaseModeAndStockSuggestionStillCountsPassThrough() {
        FakeBundle b = newRecaseBundle(); FakeDelegate d = new FakeDelegate(b);
        RecInputConn ic = new RecInputConn(RuntimeEnvironment.getApplication());
        FakeImeService ime = startIme(b, ic, "hello");
        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        FakeCandidate center = new FakeCandidate("hello", null, "native-stock", 7, "m1");
        assertFalse(RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(d, Arrays.asList(center), center, false));
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime); idleMain();
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE, RamblerSwiftKeyStripCase.currentShiftCaseMode());

        ic.setText("world");
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 5, 5); idleMain();
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());
        assertFalse(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, selectEvt(center)));
    }

    @Test
    public void shiftTapArmsGboardClearFlagBeforeReplacingFullThreeSlotStrip() {
        FakeBundle b = newRecaseBundle(); FakeDelegate d = new FakeDelegate(b); wireSupply(b, d);
        FakeImeService ime = startIme(b, new RecInputConn(RuntimeEnvironment.getApplication()), "how");
        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        List<FakeCandidate> orig = threeCands("how's", "how", "how are");
        RamblerTestFixtures.deliverStockCandidates(b, d, orig, orig.get(1), true);
        FakeController ctrl = b.k.s;
        assertFalse(ctrl.pendingClear); assertEquals(3, ctrl.lastShown.size());

        FakeCandidate dropped = new FakeCandidate("IGNORED", null, "d", 7, "dm");
        ctrl.c(Arrays.asList(dropped, dropped, dropped), dropped, true);
        assertEquals("how", slot(b, 1));

        int k0 = b.kCalls, a0 = ctrl.appendCalls;
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime); idleMain();
        assertEquals(k0 + 1, b.kCalls); assertEquals(a0 + 1, ctrl.appendCalls); assertFalse(ctrl.pendingClear);
        assertEquals("How's", slot(b, 0)); assertEquals("How", slot(b, 1)); assertEquals("How are", slot(b, 2));
    }

    @Test
    public void spacebarShortcutExpansionSkipsWhenCursorIsInsideLongerWord() {
        RecInputConn ic = new RecInputConn(RuntimeEnvironment.getApplication());
        FakeImeService ime = startIme(newRecaseBundle(), ic, null);
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(ime);
        prefs.edit().putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, true)
                .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED, true).commit();
        RamblerSwiftKeyShortcutsStore.clearAll(ime); RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        try {
            assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(ime, "brb", "be right back"));
            ic.setText("brb"); ic.afterBuf.setLength(0); ic.afterBuf.append("other");
            assertFalse(RamblerSwiftKeyStripCase.tryExpandShortcutOnSpacebar(ime));
            assertEquals("brb", ic.getText()); assertEquals("other", ic.afterBuf.toString());

            ic.afterBuf.setLength(0); ic.afterBuf.append(" later");
            assertTrue(RamblerSwiftKeyStripCase.tryExpandShortcutOnSpacebar(ime));
            assertEquals("be right back", ic.getText()); assertEquals(" later", ic.afterBuf.toString());
        } finally {
            RamblerSwiftKeyShortcutsStore.clearAll(ime); RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
            prefs.edit().clear().commit();
        }
    }
}
