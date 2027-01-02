package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.InputType;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import com.akshaykadam.pixelboard.extension.rambler.GboardRamblerScriptFix;
import java.util.ArrayList;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** End-to-end Robolectric tests for {@link RamblerRidmikImeRuntime} and coexistence guards. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerRidmikImeRuntimeTest {
    public enum FakeAction { PRESS, LONG_PRESS, UP, SLIDE_UP, SLIDE_DOWN }
    public enum FakeReasonKind { UNKNOWN, IME, DELETE, OTHER_SELECTION_CHANGE, OTHER_TEXT_CHANGE, RELOAD, IGNORE, EXTENSION }

    public static final class FakeSelectionReason {
        public final FakeReasonKind i;
        FakeSelectionReason(FakeReasonKind kind) { this.i = kind; }
    }

    public static final class FakeKeyData {
        public final int c;
        public final Object e;
        FakeKeyData(int code, Object data) { this.c = code; this.e = data; }
    }

    public static final class FakeEvent {
        public final FakeAction a;
        public final FakeKeyData[] b;
        FakeEvent(FakeAction a, int code, Object data) {
            this.a = a;
            this.b = new FakeKeyData[]{new FakeKeyData(code, data)};
        }
    }

    public static final class FakeCandidate {
        public final CharSequence a;
        public final String c;
        public final boolean f;
        public final int k, l, w;
        public final Object m;
        FakeCandidate(FakeCandidateBuilder b) {
            this.a = b.a; this.c = b.c; this.f = b.f; this.k = b.k; this.l = b.l; this.m = b.m; this.w = b.w;
        }
    }

    public static final class FakeCandidateBuilder {
        public CharSequence a;
        public String c;
        public boolean f;
        public int k, l, w;
        public Object m;
        public FakeCandidateBuilder() {}
        public FakeCandidate a() { return new FakeCandidate(this); }
    }

    public static final class FakeKbdType {
        public final String m;
        FakeKbdType(String name) { this.m = name; }
    }

    public static final class FakeGroupDef {
        public final String c;
        FakeGroupDef(String variant) { this.c = variant; }
    }

    public static final class FakeImeDef {
        public final FakeGroupDef h;
        FakeImeDef(String variant) { this.h = new FakeGroupDef(variant); }
    }

    public static final class FakeDelegate {
        String composing = "";
        final StringBuilder text = new StringBuilder();
        String afterCursor = "";
        boolean lastCandidatesFlag;
        int finishCalls;
        final List<FakeCandidate> appended = new ArrayList<>();

        public void t(CharSequence cs, int newCursor) { composing = cs.toString(); }
        public void e(CharSequence cs, int newCursor) { text.append(cs); composing = ""; }
        public void j() { text.append(composing); composing = ""; finishCalls++; }
        public void w(boolean hasCandidates) { lastCandidatesFlag = hasCandidates; }
        public void a(List<FakeCandidate> list, FakeCandidate best, boolean hasMore) {
            appended.clear();
            appended.addAll(list);
        }
        // Match real Gboard 18.5.4 (Lpbd;): gh(I) = getTextBeforeCursor (Lpcn;->L), gg(I) = getTextAfterCursor (Lpcn;->K).
        public CharSequence gh(int count) {
            int len = text.length();
            return text.substring(Math.max(0, len - count), len);
        }
        public CharSequence gg(int count) {
            return afterCursor.substring(0, Math.min(count, afterCursor.length()));
        }
        public void r(int before, int after, CharSequence replacement, boolean b1, boolean b2) {
            int start = Math.max(0, text.length() - before);
            text.replace(start, text.length(), replacement.toString());
        }
        String visible() { return text.toString() + composing; }
    }

    public static final class FakeGboardPrefs {
        boolean autoSpaceAfterPunct;
        public SharedPreferences D() { return null; }
        public boolean k(String key, boolean def) {
            if (RamblerRidmikSettings.GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION.equals(key)) {
                return autoSpaceAfterPunct;
            }
            return def;
        }
    }

    public static class FakeLatinIme {
        final Context C;
        final FakeDelegate D = new FakeDelegate();
        FakeImeDef F;
        EditorInfo H;
        FakeLatinIme(Context ctx, String variant) { this.C = ctx; this.F = new FakeImeDef(variant); }
    }

    public static final class FakeLatinImeWithPrefs extends FakeLatinIme {
        final FakeGboardPrefs G = new FakeGboardPrefs();
        FakeLatinImeWithPrefs(Context ctx, String variant) { super(ctx, variant); }
    }

    private Context ctx;
    private boolean savedFeature;
    private String savedCandCls, savedBuilderCls;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        savedFeature = RamblerDynamicConfig.FEATURE_BANGLA_RIDMIK_LAYOUTS;
        savedCandCls = RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS;
        savedBuilderCls = RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS;
        RamblerDynamicConfig.FEATURE_BANGLA_RIDMIK_LAYOUTS = true;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = FakeCandidate.class.getName();
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = FakeCandidateBuilder.class.getName();
        RamblerRidmikImeRuntime.resetForTesting();
        RamblerRidmikSettings.clearLearnedPicks(ctx);
        ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                .edit().remove(RamblerRidmikSettings.GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION).commit();
    }

    @After
    public void tearDown() {
        ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                .edit().remove(RamblerRidmikSettings.GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION).commit();
        RamblerRidmikImeRuntime.resetForTesting();
        RamblerDynamicConfig.FEATURE_BANGLA_RIDMIK_LAYOUTS = savedFeature;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_CLASS = savedCandCls;
        RamblerDynamicConfig.AT_MENTION_CANDIDATE_BUILDER_CLASS = savedBuilderCls;
    }

    private static EditorInfo textField(int inputType) {
        EditorInfo ei = new EditorInfo();
        ei.inputType = inputType;
        return ei;
    }

    private static void typeText(FakeLatinIme ime, String s) {
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ch)));
        }
    }

    @Test
    public void avroLiveComposingBackspaceSpaceEnterAndDariWorkEndToEnd() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.isActivelyComposing());
        assertEquals("আমি", ime.D.composing);
        assertTrue(ime.D.lastCandidatesFlag);
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertFalse(ime.D.appended.isEmpty());

        // Pop 1 Roman char ('i') -> "am" -> "আম"
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_DEL, null)));
        assertEquals("আম", ime.D.composing);
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "i")));
        assertEquals("আমি", ime.D.composing);

        // Space commits top candidate + space
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
        assertFalse(RamblerRidmikImeRuntime.isActivelyComposing());
        assertEquals("আমি ", ime.D.visible());

        // Period -> Dari, double period -> literal dot
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি ।", ime.D.visible());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি .", ime.D.visible());

        // Double comma -> hasanta + ZWNJ (্‌)
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ",")));
        ime.D.text.append(",");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ",")));
        assertEquals("আমি .\u09CD\u200C", ime.D.visible());

        // Enter commits composing text and returns false so Gboard sends/inserts newline
        typeText(ime, "ami");
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_ENTER, "\n")));
        assertEquals("আমি .\u09CD\u200Cআমি", ime.D.visible());
    }

    @Test
    public void candidateTapLearnsExceptInIncognitoAndLivePreviewOffShowsRawRoman() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        FakeCandidate cand = ime.D.appended.get(0);
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, cand, true));
        assertEquals("আমি", RamblerRidmikSettings.getLearnedPick(ctx, "ami"));

        // Incognito skips learning
        RamblerRidmikSettings.clearLearnedPicks(ctx);
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), true, new FakeKbdType("prime"));
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertNull(RamblerRidmikSettings.getLearnedPick(ctx, "ami"));

        // Live preview OFF keeps Roman in composing box
        RamblerRidmikSettings.openPrefs(ctx).edit()
                .putBoolean(RamblerRidmikSettings.PREF_KEY_AVRO_LIVE_PREVIEW, false).commit();
        RamblerRidmikSettings.invalidateCache();
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        typeText(ime, "ami");
        assertEquals("ami", ime.D.composing);
    }

    @Test
    public void failsClosedOnSensitiveFieldsAndNonPrimeKeyboardAndDecimalDot() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        int[] sensitive = {
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI,
            InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS,
            InputType.TYPE_CLASS_NUMBER,
            InputType.TYPE_CLASS_PHONE,
            InputType.TYPE_CLASS_DATETIME,
        };
        for (int it : sensitive) {
            RamblerRidmikImeRuntime.onActivate(ime, textField(it), false, new FakeKbdType("prime"));
            assertFalse("Should fail closed for inputType=" + it,
                    RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "a")));
        }

        // Non-prime (e.g., symbol keyboard)
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("symbol"));
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "a")));

        // Decimal dot after digit stays ASCII '.'
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        ime.D.text.append("3");
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
    }

    @Test
    public void fixedLayoutComposingAndCurrencyFlushAndPureBanglaClassification() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_probhat");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ক")));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ঁ")));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "া")));
        assertEquals("কাঁ", ime.D.composing);
        // Taka symbol flushes composing cleanly instead of entering buffer
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u09F3")));
        assertFalse(RamblerRidmikImeRuntime.isActivelyComposing());
        assertEquals("কাঁ", ime.D.text.toString());

        // Coexistence guard: RamblerAtMentionStripRuntime yields when actively composing
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ক")));
        assertTrue(RamblerRidmikImeRuntime.isActivelyComposing());
        assertTrue(RamblerAtMentionStripRuntime.onTextCandidatesUpdated(new Object(), true));
        assertFalse(RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(ime.D, List.of(), null, false));

        // Pure Bangla classification (1) even if Gboard reports bn-Latn-BD for Avro
        assertEquals(1, GboardRamblerScriptFix.classifyActiveKeyboard("bn-Latn-BD", "bengali_avro"));
        assertEquals(1, GboardRamblerScriptFix.classifyActiveKeyboard("bn-BD", "bengali_avro"));
        assertEquals(1, GboardRamblerScriptFix.classifyActiveKeyboard("bn-BD", "bengali_probhat"));
        assertEquals(1, GboardRamblerScriptFix.classifyActiveKeyboard("bn-BD", "bengali_jatiya_2018"));
        assertEquals(1, GboardRamblerScriptFix.classifyActiveKeyboard("bn-BD", "bengali_jatiya"));
        assertEquals(2, GboardRamblerScriptFix.classifyActiveKeyboard("bn-XU", "qwerty"));
    }

    @Test
    public void selectionChangedFromImeKeepsComposingWhileExternalClearsIt() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "a")));
        for (FakeReasonKind k : new FakeReasonKind[]{FakeReasonKind.IME, FakeReasonKind.DELETE, FakeReasonKind.IGNORE, FakeReasonKind.EXTENSION}) {
            RamblerRidmikImeRuntime.onSelectionChanged(ime, new FakeSelectionReason(k), 0, 0, 1, 1);
            assertTrue("Reason " + k + " must preserve composing state", RamblerRidmikImeRuntime.isActivelyComposing());
        }
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "m")));
        RamblerRidmikImeRuntime.onSelectionChanged(ime, new FakeSelectionReason(FakeReasonKind.IME), 1, 1, 2, 2);
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "i")));
        assertEquals("আমি", ime.D.composing);
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertFalse(ime.D.appended.isEmpty());

        RamblerRidmikImeRuntime.onSelectionChanged(ime, new FakeSelectionReason(FakeReasonKind.OTHER_SELECTION_CHANGE), 3, 3, 0, 0);
        assertFalse("External cursor move must clear composing", RamblerRidmikImeRuntime.isActivelyComposing());
        assertFalse(ime.D.lastCandidatesFlag);
    }

    @Test
    public void dariKeyDoubleTapDecimalAndAutoDariOffWorkProperly() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        // bn-BD bottom-right key emits । (\u0964)
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
        assertEquals("আমি\u0964", ime.D.visible());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
        assertEquals("আমি.", ime.D.visible());

        // Digit followed by । emits literal dot
        ime.D.text.append("3");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
        assertEquals("আমি.3.", ime.D.visible());

        // Auto-dari OFF emits ASCII dot even when key sends ।
        RamblerRidmikSettings.openPrefs(ctx).edit()
                .putBoolean(RamblerRidmikSettings.PREF_KEY_AVRO_AUTO_DARI, false).commit();
        RamblerRidmikSettings.invalidateCache();
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
        assertEquals("আমি.3.আমি.", ime.D.visible());
    }

    @Test
    public void nextWordSuggestionsShowAfterSpaceAndPreviewSelectDoesNotCommit() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        FakeCandidate previewCand = ime.D.appended.get(0);
        // commit=false must NOT commit text
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, previewCand, false));
        assertTrue(RamblerRidmikImeRuntime.isActivelyComposing());
        assertEquals("", ime.D.text.toString());

        // Space commits and triggers next-word predictions (hasActiveStripCandidates=true, isActivelyComposing=false)
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
        assertFalse(RamblerRidmikImeRuntime.isActivelyComposing());
        assertTrue(RamblerRidmikImeRuntime.hasActiveStripCandidates());
        assertTrue(ime.D.lastCandidatesFlag);
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertFalse(ime.D.appended.isEmpty());
        // Coexistence guard yields while next-word chips are active
        assertTrue(RamblerAtMentionStripRuntime.onTextCandidatesUpdated(new Object(), true));
        assertFalse(RamblerAtMentionStripRuntime.onNativeAppendTextCandidates(ime.D, List.of(), null, false));

        // Tapping a next-word chip commits it without overwriting learned picks for ""
        FakeCandidate nextChip = ime.D.appended.get(0);
        String nextWord = nextChip.a.toString();
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, nextChip, true));
        assertEquals("আমি " + nextWord + " ", ime.D.text.toString());
        assertNull(RamblerRidmikSettings.getLearnedPick(ctx, ""));
    }

    @Test
    public void chipTapTrimsPunctuationAvoidsDoubleSpaceAndSurvivesUnknownEcho() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertEquals("আমি ", ime.D.text.toString());

        // Immediate UNKNOWN selection echo from async InputConnection must not wipe next-word strip
        RamblerRidmikImeRuntime.onSelectionChanged(ime, new FakeSelectionReason(FakeReasonKind.UNKNOWN), 0, 0, 4, 4);
        assertTrue(RamblerRidmikImeRuntime.hasActiveStripCandidates());

        // Period right after chip tap trims the auto-space into "আমি।"
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964", ime.D.text.toString());

        // Comma and question mark also trim auto-space
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ",")));
        assertEquals("আমি\u0964আমি,", ime.D.text.toString());

        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "?")));
        assertEquals("আমি\u0964আমি,আমি?", ime.D.text.toString());

        // When afterCursor already starts with a space, chip tap must not insert a double space
        ime.D.afterCursor = " বাড়ি";
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertEquals("আমি\u0964আমি,আমি?আমি", ime.D.text.toString());
    }

    @Test
    public void fixedLayoutsCommitChipWithSmartSpacingPunctuationTrimAndNextWords() {
        for (String variant : new String[]{"bengali_probhat", "bengali_jatiya_2018", "bengali_jatiya"}) {
            RamblerRidmikImeRuntime.resetForTesting();
            FakeLatinIme ime = new FakeLatinIme(ctx, variant);
            RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "আ")));
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ম")));
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ি")));
            assertEquals(variant, "আমি", ime.D.composing);
            assertTrue(variant, RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
            assertFalse(variant, ime.D.appended.isEmpty());
            assertTrue(variant, RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
            assertEquals(variant, "আমি ", ime.D.text.toString());
            assertTrue(variant, RamblerRidmikImeRuntime.hasActiveStripCandidates());
            assertTrue(variant, RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
            assertFalse(variant + " should show next-word chips after tap", ime.D.appended.isEmpty());
            // Punctuation right after fixed-layout chip tap trims the auto-space cleanly
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
            assertEquals(variant, "আমি\u0964", ime.D.text.toString());
        }
    }

    @Test
    public void avroFollowsGboardAutoSpaceAfterPunctuationWithSmartEdgeCases() {
        FakeLatinImeWithPrefs ime = new FakeLatinImeWithPrefs(ctx, "bengali_avro");
        ime.G.autoSpaceAfterPunct = true;
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));

        // Period / Dari auto-space while composing
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964 ", ime.D.visible());
        typeText(ime, "bhalo");
        assertEquals("আমি\u0964 ভালো", ime.D.visible());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
        assertEquals("আমি\u0964 ভালো\u0964 ", ime.D.visible());

        // Single muscle-memory Space after punct auto-space is absorbed; second Space passes through
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
        assertEquals("আমি\u0964 ভালো\u0964 ", ime.D.visible());
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));

        // Double-tap '.' right after "আমি। " collapses to literal '.' (no space), 3rd '.' passes through
        ime.D.text.setLength(0);
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964 ", ime.D.visible());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি.", ime.D.visible());
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        ime.D.text.append(".");
        assertEquals("আমি..", ime.D.visible());

        // Comma auto-space + double-tap ',,' -> explicit hasanta + ZWNJ (্‌)
        ime.D.text.setLength(0);
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ",")));
        assertEquals("আমি, ", ime.D.visible());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ",")));
        assertEquals("আমি\u09CD\u200C", ime.D.visible());

        // ?, repeated ?, !, ;, and long-press ?
        ime.D.text.setLength(0);
        typeText(ime, "kemon");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "?")));
        assertEquals("কেমন? ", ime.D.visible());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "?")));
        assertEquals("কেমন?? ", ime.D.visible());
        typeText(ime, "khub");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "!")));
        assertEquals("কেমন?? খুব! ", ime.D.visible());
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ";")));
        assertEquals("কেমন?? খুব! আমি; ", ime.D.visible());
        ime.D.text.setLength(0);
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.LONG_PRESS, 0, "?")));
        assertEquals("আমি? ", ime.D.visible());

        // Chip tap ("আমি ") followed by ., ,, ? trims chip space and adds punct + auto-space
        ime.D.text.setLength(0);
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertEquals("আমি ", ime.D.text.toString());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964 ", ime.D.text.toString());

        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ",")));
        assertEquals("আমি\u0964 আমি, ", ime.D.text.toString());

        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "?")));
        assertEquals("আমি\u0964 আমি, আমি? ", ime.D.text.toString());

        // Numeric decimal '.' and thousands ',' do NOT append space
        ime.D.text.setLength(0);
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "3")));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("৩.", ime.D.visible());
        ime.D.text.setLength(0);
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "1")));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ",")));
        assertEquals("১,", ime.D.visible());

        // Mid-sentence edit where afterCursor already begins with whitespace does NOT double-space
        ime.D.text.setLength(0);
        ime.D.afterCursor = " ভালো";
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964", ime.D.visible());
        ime.D.afterCursor = "";

        // avroAutoDari = false emits ". " and double-tap collapses to ".."
        RamblerRidmikSettings.openPrefs(ctx).edit()
                .putBoolean(RamblerRidmikSettings.PREF_KEY_AVRO_AUTO_DARI, false).commit();
        RamblerRidmikSettings.invalidateCache();
        ime.D.text.setLength(0);
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি. ", ime.D.visible());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি..", ime.D.visible());
        RamblerRidmikSettings.openPrefs(ctx).edit()
                .putBoolean(RamblerRidmikSettings.PREF_KEY_AVRO_AUTO_DARI, true).commit();
        RamblerRidmikSettings.invalidateCache();

        // External selection change clears justInsertedDari and justCommittedPunctAutoSpace
        ime.D.text.setLength(0);
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964 ", ime.D.visible());
        RamblerRidmikImeRuntime.onSelectionChanged(ime, new FakeSelectionReason(FakeReasonKind.OTHER_SELECTION_CHANGE), 0, 0, 2, 2);
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964 \u0964 ", ime.D.visible());

        // Toggling Gboard setting OFF takes effect immediately without restart
        ime.G.autoSpaceAfterPunct = false;
        ime.D.text.setLength(0);
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964", ime.D.visible());
    }

    @Test
    public void gboardAutoSpaceFallbackReadsDefaultSharedPreferences() {
        assertFalse(RamblerRidmikSettings.readGboardAutoSpaceAfterPunctuation(ctx));
        ctx.getSharedPreferences(ctx.getPackageName() + "_preferences", Context.MODE_PRIVATE)
                .edit().putBoolean(RamblerRidmikSettings.GBOARD_PREF_KEY_AUTOSPACE_AFTER_PUNCTUATION, true).commit();
        assertTrue(RamblerRidmikSettings.readGboardAutoSpaceAfterPunctuation(ctx));

        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        typeText(ime, "ami");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আমি\u0964 ", ime.D.visible());
    }

    @Test
    public void fixedLayoutsFollowGboardAutoSpaceAfterPunctuation() {
        for (String variant : new String[]{"bengali_probhat", "bengali_jatiya_2018", "bengali_jatiya"}) {
            RamblerRidmikImeRuntime.resetForTesting();
            FakeLatinImeWithPrefs ime = new FakeLatinImeWithPrefs(ctx, variant);
            ime.G.autoSpaceAfterPunct = true;
            RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));

            // Composing "আমি" + '।' -> "আমি। "
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "আ")));
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ম")));
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ি")));
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
            assertEquals(variant, "আমি\u0964 ", ime.D.visible());

            // Muscle-memory Space right after "আমি। " is absorbed
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
            assertEquals(variant, "আমি\u0964 ", ime.D.visible());

            // Chip tap ("আমি ") + '।' -> "আমি। "
            ime.D.text.setLength(0);
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "আ")));
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ম")));
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "ি")));
            assertTrue(variant, RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
            assertTrue(variant, RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
            assertEquals(variant, "আমি ", ime.D.text.toString());
            assertTrue(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
            assertEquals(variant, "আমি\u0964 ", ime.D.text.toString());

            // Numeric "৩" + '.' -> "৩." (no auto-space)
            ime.D.text.setLength(0);
            ime.D.text.append("৩");
            assertFalse(variant, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
            ime.D.text.append(".");
            assertEquals(variant, "৩.", ime.D.text.toString());
        }
    }

    @Test
    public void avroNextWordChipTapAndManualSpaceFollowedByPeriodWithRealCursorDirections() {
        FakeLatinImeWithPrefs ime = new FakeLatinImeWithPrefs(ctx, "bengali_avro");
        ime.G.autoSpaceAfterPunct = true;
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));

        // "কেমন " -> next-word chip tap commits WITH trailing space even with real gh/gg directions
        typeText(ime, "kemon");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
        assertEquals("কেমন ", ime.D.text.toString());
        assertTrue(RamblerRidmikImeRuntime.hasActiveStripCandidates());
        assertTrue(RamblerRidmikImeRuntime.requestCandidates(ime, 6, false));
        assertFalse(ime.D.appended.isEmpty());
        String nextWord = ime.D.appended.get(0).a.toString();
        assertTrue(RamblerRidmikImeRuntime.selectTextCandidate(ime, ime.D.appended.get(0), true));
        assertEquals("কেমন " + nextWord + " ", ime.D.text.toString());

        // Period right after chip tap trims the auto-space before '।' AND adds auto-space after '।'
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("কেমন " + nextWord + "\u0964 ", ime.D.text.toString());

        // UP event must NOT clear justCommittedPunctAutoSpace; single Space is absorbed
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.UP, 0, ".")));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
        assertEquals("কেমন " + nextWord + "\u0964 ", ime.D.text.toString());

        // Manual Space then '.' -> "আপনি । " when ON, "আপনি ।" when OFF
        ime.D.text.setLength(0);
        typeText(ime, "apni");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
        assertEquals("আপনি ", ime.D.text.toString());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আপনি \u0964 ", ime.D.text.toString());

        ime.G.autoSpaceAfterPunct = false;
        ime.D.text.setLength(0);
        typeText(ime, "apni");
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, ".")));
        assertEquals("আপনি \u0964", ime.D.text.toString());
    }

    @Test
    public void afterStockHandleEventAddsDariAutoSpaceForNonRidmikLayoutsAndSymbols() {
        Object[][] cases = {
            {"qwerty", "prime"},
            {"bengali_bangladesh", "prime"},
            {"bengali_akkhor", "prime"},
            {"bengali_avro", "symbol"},
        };
        for (Object[] tc : cases) {
            String variant = (String) tc[0];
            String kbdType = (String) tc[1];
            RamblerRidmikImeRuntime.resetForTesting();
            FakeLatinImeWithPrefs ime = new FakeLatinImeWithPrefs(ctx, variant);
            ime.G.autoSpaceAfterPunct = true;
            RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType(kbdType));
            String label = variant + "/" + kbdType;

            // stockHandled=true (Delight5 already committed "আমি।") -> appends " "
            FakeEvent dariPress = new FakeEvent(FakeAction.PRESS, 0, "\u0964");
            assertFalse(label, RamblerRidmikImeRuntime.handleEvent(ime, dariPress));
            ime.D.text.append("আমি\u0964");
            assertTrue(label, RamblerRidmikImeRuntime.afterStockHandleEvent(ime, dariPress, true));
            assertEquals(label, "আমি\u0964 ", ime.D.text.toString());

            // UP event does not clear flag; single Space is absorbed
            FakeEvent dariUp = new FakeEvent(FakeAction.UP, 0, "\u0964");
            assertFalse(label, RamblerRidmikImeRuntime.handleEvent(ime, dariUp));
            assertTrue(label, RamblerRidmikImeRuntime.afterStockHandleEvent(ime, dariUp, true));
            assertTrue(label, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
            assertEquals(label, "আমি\u0964 ", ime.D.text.toString());

            // Second '।' right after "আমি। " collapses to "।।"
            ime.D.text.setLength(0);
            ime.D.text.append("আমি\u0964");
            assertTrue(label, RamblerRidmikImeRuntime.afterStockHandleEvent(ime, dariPress, true));
            assertEquals(label, "আমি\u0964 ", ime.D.text.toString());
            assertTrue(label, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, 0, "\u0964")));
            assertEquals(label, "আমি\u0964\u0964", ime.D.text.toString());

            // No double space when Delight5 already appended trailing space
            ime.D.text.setLength(0);
            ime.D.text.append("আমি\u0964 ");
            assertTrue(label, RamblerRidmikImeRuntime.afterStockHandleEvent(ime, dariPress, true));
            assertEquals(label, "আমি\u0964 ", ime.D.text.toString());

            // Skip auto-space when afterCursor already begins with whitespace
            ime.D.text.setLength(0);
            ime.D.afterCursor = " ভালো";
            ime.D.text.append("আমি\u0964");
            assertTrue(label, RamblerRidmikImeRuntime.afterStockHandleEvent(ime, dariPress, true));
            assertEquals(label, "আমি\u0964", ime.D.text.toString());
            ime.D.afterCursor = "";

            // Respects Gboard toggle OFF immediately
            ime.G.autoSpaceAfterPunct = false;
            ime.D.text.setLength(0);
            ime.D.text.append("আমি\u0964");
            assertTrue(label, RamblerRidmikImeRuntime.afterStockHandleEvent(ime, dariPress, true));
            assertEquals(label, "আমি\u0964", ime.D.text.toString());
            ime.G.autoSpaceAfterPunct = true;

            // stockHandled=false (raw COMMIT key) -> finishes composing, commits "। ", returns true, absorbs Space
            ime.D.text.setLength(0);
            ime.D.composing = "আমি";
            ime.D.finishCalls = 0;
            assertTrue(label, RamblerRidmikImeRuntime.afterStockHandleEvent(ime, dariPress, false));
            assertEquals(label, 1, ime.D.finishCalls);
            assertEquals(label, "আমি\u0964 ", ime.D.text.toString());
            assertTrue(label, RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.PRESS, KeyEvent.KEYCODE_SPACE, " ")));
            assertEquals(label, "আমি\u0964 ", ime.D.text.toString());

            // Sensitive fields stay completely untouched
            RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD), false, new FakeKbdType(kbdType));
            ime.D.text.setLength(0);
            assertFalse(label, RamblerRidmikImeRuntime.afterStockHandleEvent(ime, dariPress, false));
            assertEquals(label, "", ime.D.text.toString());
        }
    }

    @Test
    public void avroUpFlickUppercaseComposesWithoutDroppingAscii() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.SLIDE_UP, 0, "T")));
        typeText(ime, "aka");
        assertTrue(RamblerRidmikImeRuntime.isActivelyComposing());
        assertEquals("টাকা", ime.D.composing);
    }

    @Test
    public void avroLongPressAndSlideBackspaceClearComposingCleanly() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        typeText(ime, "bangla");
        assertTrue(RamblerRidmikImeRuntime.isActivelyComposing());
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.LONG_PRESS, KeyEvent.KEYCODE_DEL, null)));
        assertFalse(RamblerRidmikImeRuntime.isActivelyComposing());
        assertEquals("", ime.D.visible());

        typeText(ime, "desh");
        assertEquals("দেশ", ime.D.composing);
        assertTrue(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.SLIDE_DOWN, KeyEvent.KEYCODE_DEL, null)));
        assertFalse(RamblerRidmikImeRuntime.isActivelyComposing());
        assertEquals("", ime.D.visible());
    }

    @Test
    public void avroNonComposableSlideCommitsActiveWordBeforePassThrough() {
        FakeLatinIme ime = new FakeLatinIme(ctx, "bengali_avro");
        RamblerRidmikImeRuntime.onActivate(ime, textField(InputType.TYPE_CLASS_TEXT), false, new FakeKbdType("prime"));
        typeText(ime, "ami");
        assertFalse(RamblerRidmikImeRuntime.handleEvent(ime, new FakeEvent(FakeAction.SLIDE_UP, 0, "@")));
        assertFalse(RamblerRidmikImeRuntime.isActivelyComposing());
        assertEquals("আমি", ime.D.text.toString());
    }
}
