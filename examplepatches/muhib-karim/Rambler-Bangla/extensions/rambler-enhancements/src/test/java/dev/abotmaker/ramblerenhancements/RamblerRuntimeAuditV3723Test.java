package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.app.*;
import android.content.Context;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerRuntimeAuditV3723Test {
    private static final String HEARD = "\u09ac\u09be\u09b0\u09bf";
    private Application app;

    @Before public void setUp() { app = RuntimeEnvironment.getApplication(); resetAllRuntimes(app); }
    @After public void tearDown() { resetAllRuntimes(app); }

    @Test
    public void clipboardStationaryLongPressWorksInNonFocusableImeWindow() {
        Activity act = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout root = new FrameLayout(act);
        ImeClipboardItemView item = new ImeClipboardItemView(act), rv = new ImeClipboardItemView(act);
        root.addView(rv); root.addView(item); act.setContentView(root);
        assertFalse(item.hasWindowFocus());
        assertTrue(RamblerClipboardReorderRuntime.isViewActiveForLongClick(item));

        item.attached = false; assertFalse(RamblerClipboardReorderRuntime.isViewActiveForLongClick(item));
        item.attached = true; item.shown = false; assertFalse(RamblerClipboardReorderRuntime.isViewActiveForLongClick(item));
        item.shown = true; item.windowVisibility = View.GONE; assertFalse(RamblerClipboardReorderRuntime.isViewActiveForLongClick(item));
        item.windowVisibility = View.VISIBLE; assertTrue(RamblerClipboardReorderRuntime.isViewActiveForLongClick(item));

        Object adp = new Object(); FakeClipHolder h = new FakeClipHolder(item);
        RamblerClipboardReorderRuntime.onSelectedChanged(adp, h, RamblerClipboardReorderRuntime.ACTION_STATE_DRAG);
        RamblerClipboardReorderRuntime.onSelectedChanged(adp, h, RamblerClipboardReorderRuntime.ACTION_STATE_IDLE);
        RamblerClipboardReorderRuntime.onClearView(adp, rv, h); idle();
        assertEquals(1, item.longClickCount);

        RamblerClipboardReorderRuntime.onSelectedChanged(adp, h, RamblerClipboardReorderRuntime.ACTION_STATE_DRAG);
        RamblerClipboardReorderRuntime.onDragDraw(adp, h, 0f, 120f);
        RamblerClipboardReorderRuntime.onSelectedChanged(adp, h, RamblerClipboardReorderRuntime.ACTION_STATE_IDLE);
        RamblerClipboardReorderRuntime.onClearView(adp, rv, h); idle();
        assertEquals(1, item.longClickCount);
    }

    @Test
    public void autoLearnStopsOnDirectFieldSwitchAndReverifiesLivePcnEditorInfoAndIncognito() {
        RamblerEnhancementsSettings.preferencesOrNull(app).edit().putBoolean(RamblerEnhancementsSettings.PREF_KEY_AUTO_LEARN_FIXES, true).commit();
        RamblerLearnedFixesTracker.setDictionaryForTesting(new RecordingDict());
        EditorInfo normal = textEditor("com.example.chat"); normal.fieldId = 10;
        EditorInfo pwd = editor("com.example.bank", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0); pwd.fieldId = 20;

        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = false;
        FakePcn pcn = new FakePcn(normal); pcn.before = "hello ";
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        assertTrue(RamblerLearnedFixesTracker.isTrackingForTesting());
        RamblerAtMentionStripRuntime.onInputViewStarted(app, pwd);
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());

        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        assertTrue(RamblerLearnedFixesTracker.isTrackingForTesting());
        RamblerAtMentionStripRuntime.onInputViewFinished(app);
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());

        pcn.editorInfo = normal; pcn.readCalls = 0;
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        assertTrue(RamblerLearnedFixesTracker.isTrackingForTesting()); assertEquals(1, pcn.readCalls);

        pcn.editorInfo = pwd; pcn.before = "SuperSecretPassword123";
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        assertEquals(1, pcn.readCalls); assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());

        pcn.editorInfo = normal;
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        int readsNorm = pcn.readCalls; pcn.editorInfo = null;
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        assertEquals(readsNorm, pcn.readCalls); assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());

        pcn.editorInfo = normal;
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        int readsInc = pcn.readCalls; RamblerLearnedFixesTracker.setManualIncognitoOverrideForTesting(Boolean.TRUE);
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        assertEquals(readsInc, pcn.readCalls); assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());
    }

    @Test
    public void builtInMacrosSkipPassiveAutoLearningAndLegacyEntriesNeverShadowLiveMacros() {
        assertEquals(Collections.singletonList("/plan"), RamblerAtMentionStore.extractCompletedTokens("/date /time /now /bdate /DATE /plan "));
        assertEquals(Collections.singletonList("/deploy"), RamblerAtMentionStore.extractAutoLearnableTokens("/date /time /now /bdate /deploy"));
        for (String m : new String[]{"/date", "/time", "/now", "/bdate"}) assertNull(RamblerAtMentionStore.extractPendingToken(m));
        assertFalse(RamblerAtMentionStore.isValidPendingTokenForCommit("/date", false));

        assertEquals(0, RamblerAtMentionStore.recordTokensFromText(app, "/date /time /now /bdate "));
        assertEquals(0, RamblerAtMentionStore.recordPendingToken(app, "/date"));
        RamblerAtMentionStore.recordToken(app, "/time");
        assertEquals(0, RamblerAtMentionStore.countLearned(app));

        assertEquals(1, RamblerAtMentionStore.recordManualTokensFromText(app, "/now"));
        assertTrue(RamblerAtMentionStore.putSlashSnippet(app, "/date", "Custom {{date}}", true));
        assertEquals(2, RamblerAtMentionStore.countLearned(app));

        RamblerStripMacroResolver.Clock clk = RamblerStripMacroResolver.fixedClock(1796487540000L, TimeZone.getTimeZone("UTC"));
        List<RamblerAtMentionStore.Entry> leg = Arrays.asList(new RamblerAtMentionStore.Entry("/date", 50, 9999L, true, null),
                new RamblerAtMentionStore.Entry("/time", 40, 9998L, false, null), new RamblerAtMentionStore.Entry("/deploy", 3, 5000L, false, null));
        RamblerAtMentionStripRuntime.ResolvedCandidates dRes = RamblerAtMentionStripRuntime.resolveCandidatesPure(
                leg, Collections.emptyList(), "/da", "", 5, false, false, true, true, true, false, clk);
        assertEquals(1, dRes.specs.size());
        assertTrue(dRes.specs.get(0).tag.isDynamicMacro && !dRes.specs.get(0).deletable);
        assertEquals("2026-12-05", dRes.specs.get(0).tag.commitText);

        RamblerAtMentionStripRuntime.ResolvedCandidates cRes = RamblerAtMentionStripRuntime.resolveCandidatesPure(
                Collections.singletonList(new RamblerAtMentionStore.Entry("/date", 1, 1000L, true, "Report {{date}}")),
                Collections.emptyList(), "/da", "", 5, false, false, true, true, true, false, clk);
        assertEquals(1, cRes.specs.size());
        assertFalse(cRes.specs.get(0).tag.isDynamicMacro);
        assertEquals("Report 2026-12-05", cRes.specs.get(0).tag.commitText);
    }

    @Test
    public void swiftKeyStatsGatingRequiresNormalFieldAndBothMasterAndStatsToggles() {
        assertTrue(RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(false, false, false, true, true));
        assertFalse(RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(false, false, false, true, false));
        assertFalse(RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(false, false, false, false, true));
        assertFalse(RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(true, false, false, true, true));
        assertFalse(RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(false, true, false, true, true));
        assertFalse(RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(false, false, true, true, true));
        assertTrue(RamblerAtMentionStripRuntime.isAutoSpaceEnabled(app));
    }

    @Test
    public void stripManagerDialogReturnsAlertDialogCollapsesListOnAddAndClearsSearchOnSave() {
        RamblerAtMentionStore.recordManualTokensFromText(app, "@existing");
        Activity act = Robolectric.buildActivity(Activity.class).setup().get();
        AtomicBoolean chg = new AtomicBoolean(false);
        AlertDialog dlg = RamblerStripManagerDialog.show(act, () -> chg.set(true));
        assertNotNull(dlg); assertTrue(dlg.isShowing());

        View custom = dlg.findViewById(android.R.id.custom), root = custom != null ? custom : dlg.getWindow().getDecorView();
        List<ScrollView> sv = findViews(root, ScrollView.class); assertTrue(sv.size() >= 2);
        ScrollView listScroll = sv.get(sv.size() - 1);
        List<EditText> eds = findViews(root, EditText.class); assertTrue(eds.size() >= 3);

        eds.get(0).setText("zzz_no_match");
        assertEquals(View.VISIBLE, listScroll.getVisibility());
        findTextExact(root, "+ /snippet").performClick();
        assertEquals(View.GONE, listScroll.getVisibility()); assertEquals(View.VISIBLE, eds.get(2).getVisibility());

        eds.get(1).setText("/sig"); eds.get(2).setText("Best regards");
        findTextExact(root, "Save").performClick();
        assertTrue(chg.get());
        assertEquals("", eds.get(0).getText().toString());
        assertEquals(View.VISIBLE, listScroll.getVisibility());
        assertNotNull(findTextContaining(listScroll, "/sig"));
        dlg.dismiss();
    }

    @Test
    public void fixAndLearnDialogDisallowsParentInterceptOnChipScrollAndGuardsAsyncCallback() throws Exception {
        Activity act = Robolectric.buildActivity(Activity.class).setup().get();
        RamblerFixAndLearnDialog.showForText(act, "w1 w2 w3 w4 w5 w6 w7 w8 w9 w10 w11 w12 w13 w14 w15 w16 w17 w18 w19 w20",
                "com.example.app", "Example", null, true, null);
        AlertDialog dlg = ShadowAlertDialog.getLatestAlertDialog(); assertNotNull(dlg);
        View custom = dlg.findViewById(android.R.id.custom), root = custom != null ? custom : dlg.getWindow().getDecorView();
        List<ScrollView> scrolls = findViews(root, ScrollView.class); assertTrue(scrolls.size() >= 2);
        ScrollView chipScroll = scrolls.get(scrolls.size() - 1);
        ((ViewGroup) chipScroll.getParent()).removeView(chipScroll);
        TrackingFrameLayout parent = new TrackingFrameLayout(act); parent.addView(chipScroll);

        MotionEvent down = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_DOWN, 10f, 10f, 0), up = MotionEvent.obtain(0L, 10L, MotionEvent.ACTION_UP, 10f, 10f, 0);
        try {
            chipScroll.dispatchTouchEvent(down); assertEquals(Boolean.TRUE, parent.lastDisallow);
            chipScroll.dispatchTouchEvent(up); assertEquals(Boolean.FALSE, parent.lastDisallow);
        } finally { down.recycle(); up.recycle(); }
        dlg.dismiss();

        FakeMuseBackend backend = new FakeMuseBackend();
        RamblerMuseStatsBridge.setBackendForTesting(backend);
        CountDownLatch livePosted = new CountDownLatch(1);
        AtomicBoolean liveCb = new AtomicBoolean(false);
        RamblerFixAndLearnDialog.addWordToDictionaryAsync(act, new TrackingPostHandler(livePosted), "Morphe", liveCb::set);
        assertTrue(livePosted.await(3, TimeUnit.SECONDS));
        assertSame(act.getApplicationContext(), backend.capturedCtx.get());
        assertNotSame(act, backend.capturedCtx.get());
        idle(); assertTrue(liveCb.get());

        Activity dying = Robolectric.buildActivity(Activity.class).setup().get();
        CountDownLatch dyPosted = new CountDownLatch(1);
        AtomicBoolean dyCb = new AtomicBoolean(false);
        RamblerFixAndLearnDialog.addWordToDictionaryAsync(dying, new TrackingPostHandler(dyPosted), "Rambler", ok -> dyCb.set(true));
        assertTrue(dyPosted.await(3, TimeUnit.SECONDS));
        dying.finish(); idle();
        assertFalse(dyCb.get());
    }

    @Test
    public void playgroundClearButtonCancelsPendingDebounceAndBumpsGeneration() {
        Activity act = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout c = new LinearLayout(act); c.setOrientation(LinearLayout.VERTICAL);
        RamblerPlaygroundSection.State st = new RamblerPlaygroundSection.State();
        RamblerPlaygroundSection.build(act, c, st, new Handler(Looper.getMainLooper()));
        List<EditText> eds = findViews(c, EditText.class); assertEquals(1, eds.size());
        eds.get(0).setText("ami bangla test");
        assertNotNull(st.pendingDebounce); int g = st.generation.get();
        findTextExact(c, "Clear").performClick();
        assertNull(st.pendingDebounce); assertTrue(st.generation.get() > g);
        assertEquals("", st.inputText); assertEquals("", eds.get(0).getText().toString());
        idle(200L);
        assertNotNull(findTextContaining(c, "Type above or tap a sample chip to inspect the pipeline."));
    }

    @Test
    public void waveformPreviewAndDialogsHandleGboardDefaultGradientStyle() {
        RamblerWaveformSettings.SettingsSnapshot grad = RamblerWaveformSettings.defaultSnapshot().withListeningStyle(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT);
        RamblerWaveformSettings.SettingsSnapshot solid = RamblerWaveformSettings.defaultSnapshot().withListeningStyle(RamblerWaveformSettings.LISTENING_STOCK);
        RamblerWaveformSettings.SettingsSnapshot hex = RamblerWaveformSettings.defaultSnapshot().withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE);
        assertTrue(RamblerWaveformPreviewView.usesGboardDefaultBar(grad) && RamblerWaveformPreviewView.usesGboardDefaultBar(solid));
        assertFalse(RamblerWaveformPreviewView.usesGboardDefaultBar(hex));

        RamblerWaveformPreviewView pv = new RamblerWaveformPreviewView(app);
        pv.setPreviewState(grad, HexDotScopeSimulation.Stage.RECORDING); layoutView(pv, 300, 60);
        drawBitmap(pv).recycle();

        RamblerWaveformSettings.SettingsSnapshot procSnap = RamblerWaveformDialogs.snapshotForAnimationChoice(grad, RamblerWaveformSettings.PROCESSING_PULSE, true);
        assertEquals(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, procSnap.getListeningStyle());
        assertEquals(RamblerWaveformSettings.PROCESSING_PULSE, procSnap.getProcessingStyle());
        RamblerWaveformSettings.SettingsSnapshot colSnap = RamblerWaveformDialogs.snapshotWithColor(grad, "#FF614F", false);
        assertEquals(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE, colSnap.getListeningStyle());
        assertEquals("#FF614F", colSnap.getListeningColorValue());
    }

    private int tokCount(String tok) {
        for (RamblerAtMentionStore.Entry e : RamblerAtMentionStore.readEntries(app)) if (tok.equalsIgnoreCase(e.token)) return e.count;
        return 0;
    }

    @Test
    public void chipTapIncrementsStoreCountOnceEvenAfterImmediateSelectionRefresh() {
        RamblerAtMentionStore.recordToken(app, "@alice");
        RamblerAtMentionStore.recordToken(app, "@example.com", RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN);
        assertEquals(1, tokCount("@alice")); assertEquals(1, tokCount("@example.com"));

        RamblerAtMentionStripRuntime.recordAcceptedChipUsage(app, RamblerAtMentionStripRuntime.NativeMentionTag.entry("@alice", false, false, false), "hi @al", 3, 6, false);
        assertEquals(2, tokCount("@alice"));
        RamblerAtMentionStripRuntime.learnTokensFromBeforeCursor(app, "hi @alice ", 10);
        assertEquals(2, tokCount("@alice"));

        RamblerAtMentionStripRuntime.recordAcceptedChipUsage(app, RamblerAtMentionStripRuntime.NativeMentionTag.entry("@example.com", true, true, false), "mail bob@e", 2, 10, false);
        assertEquals(2, tokCount("@example.com")); assertEquals(1, tokCount("bob@example.com"));
        RamblerAtMentionStripRuntime.learnTokensFromBeforeCursor(app, "mail bob@example.com", 20);
        assertNull(RamblerAtMentionStripRuntime.pendingTokenForTesting());
        RamblerAtMentionStripRuntime.learnTokensFromBeforeCursor(app, "mail bob@example.com ", 21);
        assertEquals(2, tokCount("@example.com")); assertEquals(1, tokCount("bob@example.com"));
    }

    @Test
    public void dictationStatsBengaliWeekdayLabelsPreserveVowelSignsAndAreDistinct() {
        long anchor = 1781524800000L;
        String[] bn = RamblerDictationStats.last7DayLabels(anchor, Locale.forLanguageTag("bn-BD"));
        Set<String> set = new HashSet<>(Arrays.asList(bn));
        assertTrue(bn.length == 7 && set.size() == 7);
        for (String w : new String[]{"\u09B0\u09AC\u09BF", "\u09B8\u09CB\u09AE", "\u09AE\u0999\u09CD\u0997\u09B2", "\u09AC\u09C1\u09A7", "\u09AC\u09C3\u09B9\u0983", "\u09B6\u09C1\u0995\u09CD\u09B0", "\u09B6\u09A8\u09BF"}) {
            assertTrue(set.contains(w));
        }
        assertEquals("\u09B8\u09CB", RamblerDictationStats.firstGraphemeCluster("\u09B8\u09CB\u09AE", Locale.forLanguageTag("bn-BD")));
        String[] en = RamblerDictationStats.last7DayLabels(anchor, Locale.US);
        assertEquals(7, en.length);
        for (String l : en) assertTrue(l.length() == 1 && Character.isUpperCase(l.charAt(0)));
    }

    private static final class ImeClipboardItemView extends View {
        boolean attached = true, shown = true; int windowVisibility = View.VISIBLE, longClickCount;
        ImeClipboardItemView(Context c) { super(c); }
        @Override public boolean isAttachedToWindow() { return attached; }
        @Override public boolean hasWindowFocus() { return false; }
        @Override public int getWindowVisibility() { return windowVisibility; }
        @Override public boolean isShown() { return shown; }
        @Override public boolean performLongClick() { longClickCount++; return true; }
    }
    @SuppressWarnings("unused") private static final class FakeClipHolder { final View a; FakeClipHolder(View v) { a = v; } public int b() { return 0; } }
    private static final class RecordingDict implements RamblerLearnedFixesTracker.Dictionary {
        final List<String> words = new ArrayList<>();
        @Override public boolean isAtCeiling(Context c) { return false; }
        @Override public boolean addWords(Context c, List<String> a) { words.addAll(a); return true; }
    }
    private static final class TrackingFrameLayout extends FrameLayout {
        Boolean lastDisallow; TrackingFrameLayout(Context c) { super(c); }
        @Override public void requestDisallowInterceptTouchEvent(boolean d) { lastDisallow = d; super.requestDisallowInterceptTouchEvent(d); }
    }
    private static final class TrackingPostHandler extends Handler {
        private final CountDownLatch l; TrackingPostHandler(CountDownLatch l) { super(Looper.getMainLooper()); this.l = l; }
        @Override public boolean sendMessageAtTime(Message m, long u) { boolean s = super.sendMessageAtTime(m, u); l.countDown(); return s; }
    }
}
