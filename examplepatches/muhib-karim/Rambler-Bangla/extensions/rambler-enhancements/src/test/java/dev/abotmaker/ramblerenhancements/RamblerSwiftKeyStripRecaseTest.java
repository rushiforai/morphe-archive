package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.inputmethodservice.InputMethodService;
import android.os.Looper;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Covers the immutable clone-and-recase engine and end-to-end Gboard suggestion-strip parity:
 * 3-slot preservation, {@code bestCandidate} bold highlight preservation, sentence-case vs ALL CAPS
 * vs explicit lowercase cycling, next-word re-casing after spaces, Caps Lock persistence on commit,
 * and zero-suggestion fallback without blocking Gboard's decoder.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerSwiftKeyStripRecaseTest {

    public static final class FakeCandidate {
        public CharSequence a;
        public CharSequence b;
        public String c;
        public Object m;
        public int w = 1;
        public final String decoderMeta;

        public FakeCandidate(CharSequence a, CharSequence b, Object m, int w, String decoderMeta) {
            this.a = a;
            this.b = b;
            this.c = a == null ? null : a.toString();
            this.m = m;
            this.w = w;
            this.decoderMeta = decoderMeta;
        }
    }

    public static final class FakeBuilder {
        public CharSequence a;
        public CharSequence b;
        public String c;
        public boolean f;
        public int k;
        public int l;
        public Object m;
        public int w = 1;
        public String decoderMeta = "default";

        public FakeBuilder() {}

        public void b(FakeCandidate orig) {
            this.a = orig.a;
            this.b = orig.b;
            this.c = orig.c;
            this.m = orig.m;
            this.w = orig.w;
            this.decoderMeta = orig.decoderMeta;
        }

        public FakeCandidate a() {
            return new FakeCandidate(a, b, m, w, decoderMeta);
        }
    }

    public static final class FakeKeyboard {
        public long state;
        public boolean supportsCapsLock = true;
        public final List<String> evLog = new ArrayList<>();

        public long en() {
            return state;
        }

        public boolean eA(long mask) {
            if (mask == RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK) {
                return supportsCapsLock;
            }
            return true;
        }

        public void ev(long mask, boolean enable) {
            evLog.add(mask + ":" + enable);
            if (enable) {
                state |= mask;
            } else {
                state &= ~mask;
            }
        }
    }

    public static final class FakeController {
        public final List<Object> lastShown = new ArrayList<>();
        public Object lastBest;
        public boolean lastHasMore;
        public int appendCalls;
        public boolean pendingClear;
        public boolean enforceGboardClearGate = true;

        public void c(List<?> list, FakeCandidate best, boolean hasMore) {
            appendCalls++;
            if (pendingClear || !enforceGboardClearGate) {
                lastShown.clear();
                pendingClear = false;
                if (list != null) {
                    lastShown.addAll(list);
                }
                lastBest = best;
                lastHasMore = hasMore;
                return;
            }
            // Mirrors Gboard 18.5.4 Leyo.b / LatinFixedCountCandidatesHolderView: when
            // textCandidatesUpdated(true) was NOT called (pendingClear == false) and 3 slots
            // are already full, incoming candidates are silently dropped.
            if (list == null || list.isEmpty() || lastShown.size() >= 3) {
                return;
            }
            boolean wasEmpty = lastShown.isEmpty();
            int remaining = 3 - lastShown.size();
            int limit = Math.min(remaining, list.size());
            for (int i = 0; i < limit; i++) {
                lastShown.add(list.get(i));
            }
            if (wasEmpty) {
                lastBest = best;
                lastHasMore = hasMore;
            }
        }
    }

    public static final class FakeWrapper {
        public final FakeController s = new FakeController();
        public final FakeKeyboard d = new FakeKeyboard();

        public boolean p() {
            return true;
        }
    }

    public static final class FakeBundle {
        public final FakeWrapper k = new FakeWrapper();
        public int kCalls;
        public boolean lastKHasCandidates;
        public Runnable onKTrue;

        public void K(boolean hasCandidates) {
            kCalls++;
            lastKHasCandidates = hasCandidates;
            if (hasCandidates) {
                k.s.pendingClear = true;
            }
            RamblerAtMentionStripRuntime.onTextCandidatesUpdated(this, hasCandidates);
            if (hasCandidates && onKTrue != null) {
                onKTrue.run();
            }
        }
    }

    public static final class FakeDelegate {
        public final FakeBundle a;

        public FakeDelegate(FakeBundle a) {
            this.a = a;
        }
    }

    public static final class AlternateDelegate {
        public final FakeBundle a;

        public AlternateDelegate(FakeBundle a) {
            this.a = a;
        }
    }

    private static final class RecordingInputConnection extends BaseInputConnection {
        String before = "";
        String after = "";
        int finishComposingCount;
        int deleteCalls;
        int lastDeletedLeft;
        int lastDeletedRight;
        final StringBuilder committed = new StringBuilder();

        RecordingInputConnection() {
            super(new android.view.View(RuntimeEnvironment.getApplication()), true);
        }

        @Override
        public CharSequence getTextBeforeCursor(int n, int flags) {
            if (before.length() <= n) return before;
            return before.substring(before.length() - n);
        }

        @Override
        public CharSequence getTextAfterCursor(int n, int flags) {
            if (after.length() <= n) return after;
            return after.substring(0, n);
        }

        @Override
        public boolean finishComposingText() {
            finishComposingCount++;
            return true;
        }

        @Override
        public boolean deleteSurroundingText(int beforeLength, int afterLength) {
            deleteCalls++;
            lastDeletedLeft = beforeLength;
            lastDeletedRight = afterLength;
            if (beforeLength > 0 && beforeLength <= before.length()) {
                before = before.substring(0, before.length() - beforeLength);
            }
            if (afterLength > 0 && afterLength <= after.length()) {
                after = after.substring(afterLength);
            }
            return true;
        }

        @Override
        public boolean commitText(CharSequence text, int newCursorPosition) {
            committed.append(text);
            before = before + text;
            return true;
        }
    }

    public static final class FakeIme extends InputMethodService {
        final FakeBundle bundle;
        final RecordingInputConnection ic;
        EditorInfo editorInfo;

        FakeIme(FakeBundle bundle, RecordingInputConnection ic) {
            this.bundle = bundle;
            this.ic = ic;
            attachBaseContext(RuntimeEnvironment.getApplication());
        }

        public FakeBundle ah() {
            return bundle;
        }

        @Override
        public InputConnection getCurrentInputConnection() {
            return ic;
        }

        @Override
        public EditorInfo getCurrentInputEditorInfo() {
            return editorInfo != null ? editorInfo : super.getCurrentInputEditorInfo();
        }
    }

    public static final class FakeKeyData {
        public final int c;
        public final Object e;

        FakeKeyData(int c, Object e) {
            this.c = c;
            this.e = e;
        }
    }

    public static final class FakeEvent {
        public final FakeKeyData[] b;

        FakeEvent(FakeKeyData... data) {
            this.b = data;
        }
    }

    private String savedCandidateClass;
    private String savedBuilderClass;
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

    private FakeIme startImeSession(FakeBundle bundle, RecordingInputConnection ic) {
        FakeIme ime = new FakeIme(bundle, ic);
        EditorInfo info = new EditorInfo();
        info.inputType = android.text.InputType.TYPE_CLASS_TEXT;
        ime.editorInfo = info;
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, info);
        return ime;
    }

    private static void deliverStockCandidates(
            FakeBundle bundle,
            FakeDelegate delegate,
            List<FakeCandidate> originals,
            FakeCandidate best,
            boolean hasMore) {
        bundle.k.s.pendingClear = true;
        if (!RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(
                delegate, originals, best, hasMore)) {
            bundle.k.s.c(originals, best, hasMore);
        }
    }

    @Test
    public void cloneAndRecasePreservesOrderBestCandidateAndNonTextSlotsWithoutMutatingOriginals() {
        FakeCandidate left = new FakeCandidate("Helo", null, "orig-left", 1, "m0");
        FakeCandidate best = new FakeCandidate("Help", null, "orig-best", 7, "m1");
        FakeCandidate emoji = new FakeCandidate("\ud83c\udd98", null, "orig-emoji", 5, "m2");
        FakeCandidate chip = new FakeCandidate("WordChip", null, "orig-chip", 9, "m3");
        List<FakeCandidate> originals = Arrays.asList(left, best, emoji, chip);

        RamblerSwiftKeyStripRecase.CloneAdapter adapter = new RamblerSwiftKeyStripRecase.CloneAdapter() {
            @Override
            public CharSequence getText(Object candidate) {
                return ((FakeCandidate) candidate).a;
            }

            @Override
            public CharSequence getLabel(Object candidate) {
                return ((FakeCandidate) candidate).b;
            }

            @Override
            public int getRenderStyle(Object candidate) {
                return ((FakeCandidate) candidate).w;
            }

            @Override
            public Object cloneWithRecasedText(
                    Object original, String recasedText, String recasedLabel,
                    int mode, int leftLen, int rightLen) {
                FakeCandidate orig = (FakeCandidate) original;
                return new FakeCandidate(recasedText, recasedLabel,
                        RamblerAtMentionStripRuntime.NativeMentionTag.stripCase(
                                recasedText, leftLen, rightLen, mode),
                        orig.w, orig.decoderMeta);
            }
        };

        assertTrue(RamblerSwiftKeyStripRecase.hasRecasableUppercase(originals, adapter));
        RamblerSwiftKeyStripRecase.RecasedResult upper = RamblerSwiftKeyStripRecase.cloneAndRecase(
                originals, best, adapter, RamblerSwiftKeyStripCase.CASE_UPPER, 4, 0);
        assertNotNull(upper);
        assertEquals(2, upper.recasedCount);
        assertEquals("HELO", ((FakeCandidate) upper.candidates.get(0)).a.toString());
        assertEquals("HELP", ((FakeCandidate) upper.candidates.get(1)).a.toString());
        assertSame(upper.candidates.get(1), upper.bestCandidate);
        assertEquals(7, ((FakeCandidate) upper.bestCandidate).w);
        assertEquals("m1", ((FakeCandidate) upper.bestCandidate).decoderMeta);
        assertSame(emoji, upper.candidates.get(2));
        assertSame(chip, upper.candidates.get(3));

        // Originals must stay completely untouched.
        assertEquals("Helo", left.a.toString());
        assertEquals("Help", best.a.toString());
        assertEquals("orig-best", best.m);

        // Explicit CASE_LOWER downcasts both recasable slots while leaving emoji/chip intact.
        RamblerSwiftKeyStripRecase.RecasedResult lower = RamblerSwiftKeyStripRecase.cloneAndRecase(
                originals, best, adapter, RamblerSwiftKeyStripCase.CASE_LOWER, 4, 0);
        assertNotNull(lower);
        assertEquals("helo", ((FakeCandidate) lower.candidates.get(0)).a.toString());
        assertEquals("help", ((FakeCandidate) lower.candidates.get(1)).a.toString());
        assertSame(emoji, lower.candidates.get(2));
    }

    @Test
    public void shiftCyclesAllThreeLiveSlotsAndRestoresOriginalsWithExactKeyboardShiftSync() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onKTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecordingInputConnection ic = new RecordingInputConnection();
        ic.before = "how";
        FakeIme ime = startImeSession(bundle, ic);

        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        FakeCandidate left = new FakeCandidate("how's", null, "native-0", 1, "meta-0");
        FakeCandidate center = new FakeCandidate("how", null, "native-1", 7, "meta-1");
        FakeCandidate right = new FakeCandidate("how are", null, "native-2", 1, "meta-2");
        List<FakeCandidate> originals = Arrays.asList(left, center, right);

        // Stock render stays pass-through when CASE_NONE and fills the 3-slot strip.
        bundle.k.s.pendingClear = true;
        assertFalse(RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(
                delegate, originals, center, true));
        bundle.k.s.c(originals, center, true);
        assertFalse(RamblerSwiftKeyStripRecase.hasMutations());
        assertFalse(bundle.k.s.pendingClear);

        FakeController ctrl = bundle.k.s;
        int kBefore = bundle.kCalls;
        int appendsBefore = ctrl.appendCalls;

        // Tap 1: OFF -> Sentence case [How's | *How* | How are], keyboard syncs to 0x41L (SHIFT).
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE,
                RamblerSwiftKeyStripCase.advanceOnShiftTap(ime));
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertEquals(kBefore + 1, bundle.kCalls);
        assertEquals(appendsBefore + 1, ctrl.appendCalls);
        assertEquals(3, ctrl.lastShown.size());
        assertEquals("How's", ((FakeCandidate) ctrl.lastShown.get(0)).a.toString());
        assertEquals("How", ((FakeCandidate) ctrl.lastShown.get(1)).a.toString());
        assertEquals("How are", ((FakeCandidate) ctrl.lastShown.get(2)).a.toString());
        assertSame(ctrl.lastShown.get(1), ctrl.lastBest);
        assertEquals(7, ((FakeCandidate) ctrl.lastBest).w);
        assertTrue(ctrl.lastHasMore);
        assertEquals(0x41L, bundle.k.d.state);

        // Tap 2: Title -> ALL CAPS [HOW'S | *HOW* | HOW ARE], keyboard syncs to 0x60000000000L (CAPS_LOCK).
        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER,
                RamblerSwiftKeyStripCase.advanceOnShiftTap(ime));
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertEquals(kBefore + 2, bundle.kCalls);
        assertEquals(appendsBefore + 2, ctrl.appendCalls);
        assertEquals("HOW'S", ((FakeCandidate) ctrl.lastShown.get(0)).a.toString());
        assertEquals("HOW", ((FakeCandidate) ctrl.lastShown.get(1)).a.toString());
        assertEquals("HOW ARE", ((FakeCandidate) ctrl.lastShown.get(2)).a.toString());
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK, bundle.k.d.state);

        // Tap 3: ALL CAPS -> OFF restores exact original FakeCandidate objects & Shift OFF.
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.advanceOnShiftTap(ime));
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertEquals(kBefore + 3, bundle.kCalls);
        assertEquals(appendsBefore + 3, ctrl.appendCalls);
        assertSame(left, ctrl.lastShown.get(0));
        assertSame(center, ctrl.lastShown.get(1));
        assertSame(right, ctrl.lastShown.get(2));
        assertSame(center, ctrl.lastBest);
        assertEquals(0L, bundle.k.d.state);
        assertFalse(RamblerSwiftKeyStripRecase.hasMutations());
    }

    @Test
    public void capsLockCommitKeepsCapsLockAndDoesNotClearIncomingNextWordPredictions() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onKTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecordingInputConnection ic = new RecordingInputConnection();
        ic.before = "how";
        FakeIme ime = startImeSession(bundle, ic);

        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        FakeCandidate left = new FakeCandidate("how's", null, "n0", 1, "m0");
        FakeCandidate center = new FakeCandidate("how", null, "n1", 7, "m1");
        FakeCandidate right = new FakeCandidate("how are", null, "n2", 1, "m2");
        deliverStockCandidates(bundle, delegate, Arrays.asList(left, center, right), center, false);

        // Reach ALL CAPS ([HOW'S | *HOW* | HOW ARE]).
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK, bundle.k.d.state);

        FakeCandidate howCaps = (FakeCandidate) bundle.k.s.lastBest;
        int kBeforeSelect = bundle.kCalls;
        bundle.k.d.evLog.clear();

        FakeEvent selectEvent = new FakeEvent(new FakeKeyData(
                RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, howCaps));
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, selectEvent));
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        // Text replaced "how" -> "HOW ", composing finished, Shift NOT cleared, K(false) NOT called!
        assertEquals(1, ic.finishComposingCount);
        assertEquals(3, ic.lastDeletedLeft);
        assertEquals(0, ic.lastDeletedRight);
        assertEquals("HOW ", ic.before);
        assertEquals(kBeforeSelect, bundle.kCalls);
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK, bundle.k.d.state);
        assertTrue(bundle.k.d.evLog.isEmpty());
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE,
                RamblerSwiftKeyStripCase.currentShiftCaseMode());

        // Gboard now loads next-word predictions after space in ALL CAPS: leftLen=0, rightLen=0.
        FakeCandidate nwpLeft = new FakeCandidate("ARE", null, "nw0", 1, "nm0");
        FakeCandidate nwpMid = new FakeCandidate("ARE YOU", null, "nw1", 7, "nm1");
        FakeCandidate nwpRight = new FakeCandidate("TO", null, "nw2", 1, "nm2");
        deliverStockCandidates(bundle, delegate, Arrays.asList(nwpLeft, nwpMid, nwpRight), nwpMid, false);

        // Tapping Shift from Caps Lock drops strip directly to lowercase ([are | *are you* | to]).
        assertEquals(RamblerSwiftKeyStripCase.CASE_LOWER,
                RamblerSwiftKeyStripCase.advanceOnShiftTap(ime));
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertEquals("are", ((FakeCandidate) bundle.k.s.lastShown.get(0)).a.toString());
        assertEquals("are you", ((FakeCandidate) bundle.k.s.lastShown.get(1)).a.toString());
        assertEquals("to", ((FakeCandidate) bundle.k.s.lastShown.get(2)).a.toString());
        assertEquals(0L, bundle.k.d.state);

        // Selecting a lowercase suggestion commits with 0 chars deleted and resets to normal state.
        FakeCandidate pickedNwp = (FakeCandidate) bundle.k.s.lastShown.get(0);
        ic.deleteCalls = 0;
        assertTrue(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(
                ime, new FakeEvent(new FakeKeyData(
                        RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, pickedNwp))));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(0, ic.deleteCalls);
        assertEquals("HOW are ", ic.before);
        assertEquals(0L, bundle.k.d.state);
    }

    @Test
    public void fallbackChipReturnsTrueOnlyDuringPendingStripRenderWithoutBlockingDecoder() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        AlternateDelegate altDelegate = new AlternateDelegate(bundle);
        bundle.onKTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(altDelegate, 5);
        RecordingInputConnection ic = new RecordingInputConnection();
        ic.before = "hello";
        FakeIme ime = startImeSession(bundle, ic);

        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        // Simulate Gboard having 0 suggestions -> external K(false).
        RamblerAtMentionStripRuntime.onTextCandidatesUpdated(bundle, false);

        // Without Shift tap (or while typing normally), delegate must NOT hijack Gboard's request.
        RamblerSwiftKeyStripCase.setShiftCaseMode(ime, RamblerSwiftKeyStripCase.CASE_UPPER, false, false);
        assertFalse(RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5));

        // Tapping Shift with 0 Gboard suggestions renders 1 centered fallback chip cleanly.
        RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE,
                RamblerSwiftKeyStripCase.advanceOnShiftTap(ime));
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertEquals(1, bundle.k.s.lastShown.size());
        assertEquals("Hello", ((FakeCandidate) bundle.k.s.lastShown.get(0)).a.toString());
        assertNull(bundle.k.s.lastBest);
    }

    @Test
    public void capsLockFallbackMaskAutoCapClearAndSingleTapUnlockNeverPingPong() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onKTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecordingInputConnection ic = new RecordingInputConnection();
        ic.before = "how";
        FakeIme ime = startImeSession(bundle, ic);

        // 1. Verify full clear mask clears Gboard's Auto-Cap bit (0x20000000000L) cleanly.
        bundle.k.d.state = RamblerSwiftKeyStripCase.KEYBOARD_AUTO_CAPS;
        RamblerAtMentionStripRuntime.syncKeyboardShiftState(ime, RamblerSwiftKeyStripCase.CASE_NONE);
        assertEquals(0L, bundle.k.d.state);

        // 2. When Keyboard.eA(CAPS_LOCK) is false (non-QWERTY layout), sync falls back to 0x3L.
        bundle.k.d.supportsCapsLock = false;
        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        FakeCandidate left = new FakeCandidate("how's", null, "n0", 1, "m0");
        FakeCandidate center = new FakeCandidate("how", null, "n1", 7, "m1");
        FakeCandidate right = new FakeCandidate("how are", null, "n2", 1, "m2");
        deliverStockCandidates(bundle, delegate, Arrays.asList(left, center, right), center, false);

        assertEquals(RamblerSwiftKeyStripCase.CASE_UPPER, RamblerSwiftKeyStripCase.onCapsLockGesture(ime, true));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_SHIFT_LOCK, bundle.k.d.state);

        // 3. Single toggle/tap on Shift cleanly unlocks back to OFF without ping-ponging.
        bundle.k.d.supportsCapsLock = true;
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.onCapsLockGesture(ime, false));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(0L, bundle.k.d.state);
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());
    }

    @Test
    public void spacebarCommitsRecasedCenterQuickPredictShortcutAndBackspaceUndoesCleanly() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onKTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecordingInputConnection ic = new RecordingInputConnection();
        ic.before = "how";
        FakeIme ime = startImeSession(bundle, ic);

        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        FakeCandidate left = new FakeCandidate("how's", null, "n0", 1, "m0");
        FakeCandidate center = new FakeCandidate("how", null, "n1", 7, "m1");
        FakeCandidate right = new FakeCandidate("how are", null, "n2", 1, "m2");
        deliverStockCandidates(bundle, delegate, Arrays.asList(left, center, right), center, false);

        // Single-tap Shift -> *How*, then Spacebar commits "How " and drops Shift to OFF!
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(1, RamblerSwiftKeyStripCase.tryCommitCenterOnSpacebar(ime, false));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals("How ", ic.before);
        assertEquals(0L, bundle.k.d.state);

        // Backspace undo restores original lowercase "how"!
        assertTrue(RamblerSwiftKeyStripCase.tryUndoLastSuggestionOnBackspace(ime));
        assertEquals("how", ic.before);

        // Double-tap Shift -> *HOW*, then Spacebar commits "HOW " and KEEPS Caps Lock active!
        deliverStockCandidates(bundle, delegate, Arrays.asList(left, center, right), center, false);
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(2, RamblerSwiftKeyStripCase.tryCommitCenterOnSpacebar(ime, false));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals("HOW ", ic.before);
        assertEquals(RamblerSwiftKeyStripCase.KEYBOARD_CAPS_LOCK, bundle.k.d.state);

        // Unlock Caps Lock cleanly, then test Quick Prediction Insert after a space!
        RamblerSwiftKeyStripCase.unlockShift(ime);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(0L, bundle.k.d.state);
        FakeCandidate nwpLeft = new FakeCandidate("are", null, "nw0", 1, "nm0");
        FakeCandidate nwpBest = new FakeCandidate("are you", null, "nw1", 7, "nm1");
        deliverStockCandidates(bundle, delegate, Arrays.asList(nwpLeft, nwpBest), nwpBest, false);
        assertEquals(1, RamblerSwiftKeyStripCase.tryCommitCenterOnSpacebar(ime, true));
        assertEquals("HOW are you ", ic.before);

        // Backspace undoes quick-predict Spacebar insert back to "HOW ".
        assertTrue(RamblerSwiftKeyStripCase.tryUndoLastSuggestionOnBackspace(ime));
        assertEquals("HOW ", ic.before);
    }

    @Test
    public void cursorJumpInvalidatesStaleCaseModeAndStockSuggestionStillCountsPassThrough() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        RecordingInputConnection ic = new RecordingInputConnection();
        ic.before = "hello";
        FakeIme ime = startImeSession(bundle, ic);

        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        FakeCandidate center = new FakeCandidate("hello", null, "native-stock", 7, "m1");
        assertFalse(RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(
                delegate, Arrays.asList(center), center, false));

        // Arm single Shift on "hello".
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(RamblerSwiftKeyStripCase.CASE_TITLE, RamblerSwiftKeyStripCase.currentShiftCaseMode());

        // Move cursor to another word ("world") -> stale CASE_TITLE and snapshot reset cleanly.
        ic.before = "world";
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 5, 5);
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals(RamblerSwiftKeyStripCase.CASE_NONE, RamblerSwiftKeyStripCase.currentShiftCaseMode());

        // Tapping a stock Gboard suggestion (tag == null) must return false (never swallow Gboard).
        FakeEvent stockEvent = new FakeEvent(new FakeKeyData(
                RamblerAtMentionStripRuntime.KEYCODE_SELECT_TEXT_CANDIDATE, center));
        assertFalse(RamblerAtMentionStripRuntime.tryHandleNativeCandidateEvent(ime, stockEvent));
    }

    @Test
    public void shiftTapArmsGboardClearFlagBeforeReplacingFullThreeSlotStrip() {
        FakeBundle bundle = new FakeBundle();
        FakeDelegate delegate = new FakeDelegate(bundle);
        bundle.onKTrue = () -> RamblerAtMentionStripRuntime.trySupplyNativeCandidatesFromDelegate(delegate, 5);
        RecordingInputConnection ic = new RecordingInputConnection();
        ic.before = "how";
        FakeIme ime = startImeSession(bundle, ic);

        RamblerSwiftKeyStripCase.setFeatureEnabled(true);
        FakeCandidate left = new FakeCandidate("how's", null, "n0", 1, "m0");
        FakeCandidate center = new FakeCandidate("how", null, "n1", 7, "m1");
        FakeCandidate right = new FakeCandidate("how are", null, "n2", 1, "m2");
        deliverStockCandidates(bundle, delegate, Arrays.asList(left, center, right), center, true);

        FakeController ctrl = bundle.k.s;
        assertFalse(ctrl.pendingClear);
        assertEquals(3, ctrl.lastShown.size());

        // Calling c(...) without K(true) first is dropped by Gboard's full 3-slot strip.
        FakeCandidate dropped = new FakeCandidate("IGNORED", null, "d", 7, "dm");
        ctrl.c(Arrays.asList(dropped, dropped, dropped), dropped, true);
        assertEquals("how", ((FakeCandidate) ctrl.lastShown.get(1)).a.toString());

        int kBefore = bundle.kCalls;
        int appendsBefore = ctrl.appendCalls;
        RamblerSwiftKeyStripCase.advanceOnShiftTap(ime);
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        assertEquals(kBefore + 1, bundle.kCalls);
        assertEquals(appendsBefore + 1, ctrl.appendCalls);
        assertFalse(ctrl.pendingClear);
        assertEquals("How's", ((FakeCandidate) ctrl.lastShown.get(0)).a.toString());
        assertEquals("How", ((FakeCandidate) ctrl.lastShown.get(1)).a.toString());
        assertEquals("How are", ((FakeCandidate) ctrl.lastShown.get(2)).a.toString());
    }

    @Test
    public void spacebarShortcutExpansionSkipsWhenCursorIsInsideLongerWord() {
        FakeBundle bundle = new FakeBundle();
        RecordingInputConnection ic = new RecordingInputConnection();
        FakeIme ime = startImeSession(bundle, ic);
        android.content.SharedPreferences prefs = RamblerEnhancementsSettings.preferencesOrNull(ime);
        prefs.edit()
                .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SWIFTKEY_ENABLED, true)
                .putBoolean(RamblerSwiftKeyShortcutsStore.PREF_KEY_SHORTCUTS_ENABLED, true)
                .commit();
        RamblerSwiftKeyShortcutsStore.clearAll(ime);
        RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
        try {
            assertTrue(RamblerSwiftKeyShortcutsStore.putShortcut(ime, "brb", "be right back"));

            ic.before = "brb";
            ic.after = "other";
            assertFalse(RamblerSwiftKeyStripCase.tryExpandShortcutOnSpacebar(ime));
            assertEquals("brb", ic.before);
            assertEquals("other", ic.after);

            ic.after = " later";
            assertTrue(RamblerSwiftKeyStripCase.tryExpandShortcutOnSpacebar(ime));
            assertEquals("be right back", ic.before);
            assertEquals(" later", ic.after);
        } finally {
            RamblerSwiftKeyShortcutsStore.clearAll(ime);
            RamblerSwiftKeyShortcutsStore.resetCacheForTesting();
            prefs.edit().clear().commit();
        }
    }
}
