package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Regression suite for the v37.2.3 end-to-end runtime audit fixes:
 * <ol>
 *   <li>P0 Clipboard Drag-to-Reorder long-click in non-focusable Android IME windows</li>
 *   <li>P0 Auto-Learn direct field switch + live PCN EditorInfo &amp; Manual Incognito guards</li>
 *   <li>P1 Built-in slash macros never auto-learned or shadowed by legacy stored entries</li>
 *   <li>P1 SwiftKey typing stats &amp; auto-space master-switch gating</li>
 *   <li>P1 Strip Manager dialog AlertDialog return, scroll/collapse layout, and search clear</li>
 *   <li>P1 Fix &amp; Learn nested chipScroll touch interception &amp; Activity-leak/lifecycle guard</li>
 *   <li>P1 Live Playground Clear button debounce cancellation &amp; generation bump</li>
 *   <li>P2 Waveform preview/dialogs {@code isGboardDefault()}, chip tap +1 dedup, Bengali weekdays</li>
 * </ol>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerRuntimeAuditV3723Test {
    private static final String HEARD = "\u09ac\u09be\u09b0\u09bf";

    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        resetAllState();
    }

    @After
    public void tearDown() {
        resetAllState();
    }

    private void resetAllState() {
        RamblerLearnedFixesTracker.clearForTesting();
        RamblerLearnedFixes.clearAll(app);
        RamblerAtMentionStore.clearAll(app);
        RamblerAtMentionStore.resetCacheForTesting();
        RamblerAtMentionStripRuntime.resetSessionForTesting();
        RamblerSwiftKeyStripCase.resetForTesting();
        RamblerSwiftKeyStripRecase.resetForTesting();
        RamblerStripMacroResolver.resetClockForTesting();
        RamblerTextPipeline.clearForTesting();
        RamblerFlagRuntime.clearForTesting();
        RamblerDictationStats.clearForTesting();
        RamblerMuseStatsBridge.setBackendForTesting(null);
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = false;
        RamblerDynamicConfig.PCN_GET_EDITOR_INFO_METHOD = "k";
        RamblerDynamicConfig.PCN_GET_SURROUNDING_METHOD = "l";
        RamblerDynamicConfig.PDX_BEFORE_CURSOR_METHOD = "n";
        RamblerDynamicConfig.PDX_AFTER_CURSOR_METHOD = "m";
    }

    // ---- Fix 1 (P0): Clipboard drag-to-reorder long-press on non-focusable IME windows ----

    @Test
    public void clipboardStationaryLongPressWorksInNonFocusableImeWindow() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout imeRoot = new FrameLayout(activity);
        ImeClipboardItemView itemView = new ImeClipboardItemView(activity);
        ImeClipboardItemView recyclerView = new ImeClipboardItemView(activity);
        imeRoot.addView(recyclerView);
        imeRoot.addView(itemView);
        activity.setContentView(imeRoot);
        assertFalse("IME window views never hold window focus", itemView.hasWindowFocus());
        assertTrue(RamblerClipboardReorderRuntime.isViewActiveForLongClick(itemView));

        // Detached, hidden, or invisible window must still fail closed.
        itemView.attached = false;
        assertFalse(RamblerClipboardReorderRuntime.isViewActiveForLongClick(itemView));
        itemView.attached = true;
        itemView.shown = false;
        assertFalse(RamblerClipboardReorderRuntime.isViewActiveForLongClick(itemView));
        itemView.shown = true;
        itemView.windowVisibility = View.GONE;
        assertFalse(RamblerClipboardReorderRuntime.isViewActiveForLongClick(itemView));
        itemView.windowVisibility = View.VISIBLE;
        assertTrue(RamblerClipboardReorderRuntime.isViewActiveForLongClick(itemView));

        // Stationary tap-and-hold (DRAG -> IDLE -> CLEAR without dragging) must trigger
        // performLongClick() even though hasWindowFocus() is false on IME windows.
        Object adapter = new Object();
        FakeClipHolder holder = new FakeClipHolder(itemView);

        RamblerClipboardReorderRuntime.onSelectedChanged(
                adapter, holder, RamblerClipboardReorderRuntime.ACTION_STATE_DRAG);
        RamblerClipboardReorderRuntime.onSelectedChanged(
                adapter, holder, RamblerClipboardReorderRuntime.ACTION_STATE_IDLE);
        RamblerClipboardReorderRuntime.onClearView(adapter, recyclerView, holder);
        ShadowLooper.idleMainLooper();

        assertEquals(
                "Stationary long-press must open Pin/Delete/Paste popup in IME window",
                1,
                itemView.longClickCount);

        // Dragging past touch slop must suppress the stationary long-click popup.
        RamblerClipboardReorderRuntime.onSelectedChanged(
                adapter, holder, RamblerClipboardReorderRuntime.ACTION_STATE_DRAG);
        RamblerClipboardReorderRuntime.onDragDraw(adapter, holder, 0f, 120f);
        RamblerClipboardReorderRuntime.onSelectedChanged(
                adapter, holder, RamblerClipboardReorderRuntime.ACTION_STATE_IDLE);
        RamblerClipboardReorderRuntime.onClearView(adapter, recyclerView, holder);
        ShadowLooper.idleMainLooper();

        assertEquals(
                "Visual drag must not fire stationary long-click popup",
                1,
                itemView.longClickCount);
    }

    // ---- Fix 2 (P0): Auto-Learn direct field switch & live PCN / incognito re-verification ----

    @Test
    public void autoLearnStopsOnDirectFieldSwitchAndReverifiesLivePcnEditorInfoAndIncognito() {
        RamblerEnhancementsSettings.preferencesOrNull(app)
                .edit()
                .putBoolean(RamblerEnhancementsSettings.PREF_KEY_AUTO_LEARN_FIXES, true)
                .commit();
        RamblerLearnedFixesTracker.setDictionaryForTesting(new RecordingDictionary());

        EditorInfo normal = new EditorInfo();
        normal.packageName = "com.example.chat";
        normal.fieldId = 10;
        normal.inputType = InputType.TYPE_CLASS_TEXT;

        EditorInfo password = new EditorInfo();
        password.packageName = "com.example.bank";
        password.fieldId = 20;
        password.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;

        // 1. Direct field switch via onInputViewStarted must stop tracking even when Strip 2.0 is OFF.
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = false;
        FakePcnWithEditorInfo pcn = new FakePcnWithEditorInfo(normal);
        pcn.before = "hello ";
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        assertTrue(RamblerLearnedFixesTracker.isTrackingForTesting());

        RamblerAtMentionStripRuntime.onInputViewStarted(app, password);
        assertFalse(
                "Switching directly into a password field must stop tracking immediately",
                RamblerLearnedFixesTracker.isTrackingForTesting());

        // 2. onInputViewFinished must finish tracking even when Strip 2.0 is OFF.
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        assertTrue(RamblerLearnedFixesTracker.isTrackingForTesting());
        RamblerAtMentionStripRuntime.onInputViewFinished(app);
        assertFalse(
                "onInputViewFinished must stop active tracking",
                RamblerLearnedFixesTracker.isTrackingForTesting());

        // 3. Live PCN EditorInfo switching directly to password/incognito/null must fail closed
        //    BEFORE invoking surrounding-text getter.
        pcn.editorInfo = normal;
        pcn.readCalls = 0;
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        assertTrue(RamblerLearnedFixesTracker.isTrackingForTesting());
        assertEquals(1, pcn.readCalls);

        pcn.editorInfo = password;
        pcn.before = "SuperSecretPassword123";
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        assertEquals(
                "Surrounding text must NEVER be read when live PCN EditorInfo is a password field",
                1,
                pcn.readCalls);
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());

        // 4. Live PCN EditorInfo returning null fails closed without reading surrounding text.
        pcn.editorInfo = normal;
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        int readsAfterNormalCommit = pcn.readCalls;
        pcn.editorInfo = null;
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        assertEquals(readsAfterNormalCommit, pcn.readCalls);
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());

        // 5. Manual Incognito toggling ON mid-tracking fails closed before reading surrounding text.
        pcn.editorInfo = normal;
        RamblerLearnedFixesTracker.onDictationCommitted(app, pcn, normal, HEARD, HEARD);
        int readsBeforeIncognito = pcn.readCalls;
        RamblerLearnedFixesTracker.setManualIncognitoOverrideForTesting(Boolean.TRUE);
        assertNull(RamblerLearnedFixesTracker.readSurroundingFromContextObject(pcn, 32));
        assertEquals(readsBeforeIncognito, pcn.readCalls);
        assertFalse(RamblerLearnedFixesTracker.isTrackingForTesting());
    }

    // ---- Fix 3 (P1): Built-in slash macros never auto-learned or shadowed ----

    @Test
    public void builtInMacrosSkipPassiveAutoLearningAndLegacyEntriesNeverShadowLiveMacros() {
        List<String> completed = RamblerAtMentionStore.extractCompletedTokens(
                "/date /time /now /bdate /DATE /plan ");
        assertEquals(Collections.singletonList("/plan"), completed);

        List<String> autoLearnable = RamblerAtMentionStore.extractAutoLearnableTokens(
                "/date /time /now /bdate /deploy");
        assertEquals(Collections.singletonList("/deploy"), autoLearnable);

        assertNull(RamblerAtMentionStore.extractPendingToken("/date"));
        assertNull(RamblerAtMentionStore.extractPendingToken("/time"));
        assertNull(RamblerAtMentionStore.extractPendingToken("/now"));
        assertNull(RamblerAtMentionStore.extractPendingToken("/bdate"));
        assertFalse(RamblerAtMentionStore.isValidPendingTokenForCommit("/date", false));

        // Passive recording ignores built-in macros cleanly.
        assertEquals(0, RamblerAtMentionStore.recordTokensFromText(app, "/date /time /now /bdate "));
        assertEquals(0, RamblerAtMentionStore.recordPendingToken(app, "/date"));
        RamblerAtMentionStore.recordToken(app, "/time");
        assertEquals(0, RamblerAtMentionStore.countLearned(app));

        // Explicit manual addition and custom /snippets remain allowed.
        assertEquals(1, RamblerAtMentionStore.recordManualTokensFromText(app, "/now"));
        assertTrue(RamblerAtMentionStore.putSlashSnippet(app, "/date", "Custom {{date}}", true));
        assertEquals(2, RamblerAtMentionStore.countLearned(app));

        // Legacy already-learned non-snippet /date entry must NEVER shadow live /date macro.
        long utcAnchor = 1796487540000L; // 2026-12-05 16:19:00 UTC
        RamblerStripMacroResolver.Clock clock =
                RamblerStripMacroResolver.fixedClock(utcAnchor, TimeZone.getTimeZone("UTC"));
        List<RamblerAtMentionStore.Entry> legacyEntries = Arrays.asList(
                new RamblerAtMentionStore.Entry("/date", 50, 9999L, true, null),
                new RamblerAtMentionStore.Entry("/time", 40, 9998L, false, null),
                new RamblerAtMentionStore.Entry("/deploy", 3, 5000L, false, null));

        RamblerAtMentionStripRuntime.ResolvedCandidates dateResolved =
                RamblerAtMentionStripRuntime.resolveCandidatesPure(
                        legacyEntries,
                        Collections.<RamblerSwiftKeyShortcutsStore.Shortcut>emptyList(),
                        "/da",
                        "",
                        5,
                        false,
                        false,
                        true,
                        true,
                        true,
                        false,
                        clock);
        assertNotNull(dateResolved);
        assertEquals(1, dateResolved.specs.size());
        RamblerAtMentionStripRuntime.CandidateSpec liveDate = dateResolved.specs.get(0);
        assertTrue("Live /date macro must not be shadowed by legacy non-snippet entry",
                liveDate.tag.isDynamicMacro);
        assertFalse(liveDate.deletable);
        assertEquals("2026-12-05", liveDate.tag.commitText);

        // User-defined custom /snippet with non-empty expansion STILL takes precedence over macro.
        List<RamblerAtMentionStore.Entry> customSnippetEntries = Collections.singletonList(
                new RamblerAtMentionStore.Entry("/date", 1, 1000L, true, "Report {{date}}"));
        RamblerAtMentionStripRuntime.ResolvedCandidates customResolved =
                RamblerAtMentionStripRuntime.resolveCandidatesPure(
                        customSnippetEntries,
                        Collections.<RamblerSwiftKeyShortcutsStore.Shortcut>emptyList(),
                        "/da",
                        "",
                        5,
                        false,
                        false,
                        true,
                        true,
                        true,
                        false,
                        clock);
        assertNotNull(customResolved);
        assertEquals(1, customResolved.specs.size());
        assertFalse(customResolved.specs.get(0).tag.isDynamicMacro);
        assertEquals("Report 2026-12-05", customResolved.specs.get(0).tag.commitText);
    }

    // ---- Fix 4 & 8b (P1/P2): SwiftKey typing stats & auto-space master-switch gating ----

    @Test
    public void swiftKeyStatsGatingRequiresNormalFieldAndBothMasterAndStatsToggles() {
        assertTrue(RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(
                false, false, false, true, true));
        assertFalse("Stats OFF must not record",
                RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(
                        false, false, false, true, false));
        assertFalse("Master SwiftKey OFF must not record",
                RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(
                        false, false, false, false, true));
        assertFalse("noLearn session must not record",
                RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(
                        true, false, false, true, true));
        assertFalse("Phone field session must not record",
                RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(
                        false, true, false, true, true));
        assertFalse("Manual Incognito must not record",
                RamblerAtMentionStripRuntime.shouldRecordSwiftKeySuggestionStats(
                        false, false, true, true, true));

        // When SwiftKey extension is absent/OFF, auto-space defaults to stock Gboard (true).
        assertTrue(RamblerAtMentionStripRuntime.isAutoSpaceEnabled(app));
    }

    // ---- Fix 5 (P1): Strip Manager dialog return, collapse/scroll, and search clear ----

    @Test
    public void stripManagerDialogReturnsAlertDialogCollapsesListOnAddAndClearsSearchOnSave() {
        RamblerAtMentionStore.recordManualTokensFromText(app, "@existing");
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        final AtomicBoolean changed = new AtomicBoolean(false);

        AlertDialog dialog = RamblerStripManagerDialog.show(activity, () -> changed.set(true));
        assertNotNull("show() must return the created AlertDialog", dialog);
        assertTrue(dialog.isShowing());

        View custom = dialog.findViewById(android.R.id.custom);
        View contentRoot = custom != null ? custom : dialog.getWindow().getDecorView();
        List<ScrollView> scrollViews = findViewsOfType(contentRoot, ScrollView.class);
        assertTrue("Dialog must wrap root in outer ScrollView plus inner listScroll",
                scrollViews.size() >= 2);
        ScrollView listScroll = scrollViews.get(scrollViews.size() - 1);

        List<EditText> edits = findViewsOfType(contentRoot, EditText.class);
        assertTrue("Expected searchInput, primaryInput, expansionInput", edits.size() >= 3);
        EditText searchInput = edits.get(0);
        EditText primaryInput = edits.get(1);
        EditText expansionInput = edits.get(2);

        TextView addSnippetBtn = findTextViewByExactText(contentRoot, "+ /snippet");
        TextView saveBtn = findTextViewByExactText(contentRoot, "Save");
        assertNotNull(addSnippetBtn);
        assertNotNull(saveBtn);

        // Filter search to non-matching query, then open + /snippet add panel.
        searchInput.setText("zzz_no_match");
        assertEquals(View.VISIBLE, listScroll.getVisibility());

        addSnippetBtn.performClick();
        assertEquals(
                "listScroll must collapse while addPanel is open so Save is never clipped",
                View.GONE,
                listScroll.getVisibility());
        assertEquals(View.VISIBLE, expansionInput.getVisibility());

        // Save new /snippet -> searchInput must clear so new item is immediately visible.
        primaryInput.setText("/sig");
        expansionInput.setText("Best regards");
        saveBtn.performClick();

        assertTrue(changed.get());
        assertEquals("", searchInput.getText().toString());
        assertEquals(View.VISIBLE, listScroll.getVisibility());
        assertNotNull(
                "Newly saved /sig snippet must be immediately visible in list",
                findTextViewContaining(listScroll, "/sig"));

        dialog.dismiss();
    }

    // ---- Fix 6 (P1): Fix & Learn nested chipScroll & Activity-leak / lifecycle guard ----

    @Test
    public void fixAndLearnDialogDisallowsParentInterceptOnChipScrollAndGuardsAsyncCallback()
            throws Exception {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        String longDictation =
                "w1 w2 w3 w4 w5 w6 w7 w8 w9 w10 w11 w12 w13 w14 w15 w16 w17 w18 w19 w20";
        RamblerFixAndLearnDialog.showForText(
                activity, longDictation, "com.example.app", "Example", null, true, null);

        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertNotNull(dialog);
        View custom = dialog.findViewById(android.R.id.custom);
        View contentRoot = custom != null ? custom : dialog.getWindow().getDecorView();
        List<ScrollView> scrolls = findViewsOfType(contentRoot, ScrollView.class);
        assertTrue("Expected outer ScrollView + nested chipScroll", scrolls.size() >= 2);
        ScrollView chipScroll = scrolls.get(scrolls.size() - 1);

        // Reparent chipScroll into a tracking parent to assert ACTION_DOWN/UP disallow calls.
        ViewGroup origParent = (ViewGroup) chipScroll.getParent();
        origParent.removeView(chipScroll);
        TrackingFrameLayout parent = new TrackingFrameLayout(activity);
        parent.addView(chipScroll);

        MotionEvent down = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_DOWN, 10f, 10f, 0);
        MotionEvent up = MotionEvent.obtain(0L, 10L, MotionEvent.ACTION_UP, 10f, 10f, 0);
        try {
            chipScroll.dispatchTouchEvent(down);
            assertEquals(Boolean.TRUE, parent.lastDisallow);
            chipScroll.dispatchTouchEvent(up);
            assertEquals(Boolean.FALSE, parent.lastDisallow);
        } finally {
            down.recycle();
            up.recycle();
        }
        dialog.dismiss();

        // Background dictionary add must receive applicationContext (not Activity) and must skip
        // callback if the Activity finishes before the main-thread post runs.
        final AtomicReference<Context> capturedCtx = new AtomicReference<Context>();
        RamblerMuseStatsBridge.setBackendForTesting(new StubMuseBackend(capturedCtx));

        // Case A: live Activity receives callback and worker sees Application context.
        final CountDownLatch livePosted = new CountDownLatch(1);
        Handler liveHandler = new TrackingPostHandler(livePosted);
        final AtomicBoolean liveCbCalled = new AtomicBoolean(false);
        RamblerFixAndLearnDialog.addWordToDictionaryAsync(
                activity, liveHandler, "Morphe", ok -> liveCbCalled.set(ok));
        assertTrue(livePosted.await(3, TimeUnit.SECONDS));
        assertSame(
                "Background worker must use applicationContext, never Activity",
                activity.getApplicationContext(),
                capturedCtx.get());
        assertNotSame(activity, capturedCtx.get());
        ShadowLooper.idleMainLooper();
        assertTrue(liveCbCalled.get());

        // Case B: finishing Activity skips callback completely.
        Activity dyingActivity = Robolectric.buildActivity(Activity.class).setup().get();
        final CountDownLatch dyingPosted = new CountDownLatch(1);
        Handler dyingHandler = new TrackingPostHandler(dyingPosted);
        final AtomicBoolean dyingCbCalled = new AtomicBoolean(false);
        RamblerFixAndLearnDialog.addWordToDictionaryAsync(
                dyingActivity, dyingHandler, "Rambler", ok -> dyingCbCalled.set(true));
        assertTrue(dyingPosted.await(3, TimeUnit.SECONDS));
        dyingActivity.finish();
        ShadowLooper.idleMainLooper();
        assertFalse(
                "Callback/Toast must not run after Activity is finishing",
                dyingCbCalled.get());
    }

    // ---- Fix 7 (P1): Live Playground Clear button cancels pending debounce & bumps generation ----

    @Test
    public void playgroundClearButtonCancelsPendingDebounceAndBumpsGeneration() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        RamblerPlaygroundSection.State state = new RamblerPlaygroundSection.State();
        Handler mainHandler = new Handler(Looper.getMainLooper());

        RamblerPlaygroundSection.build(activity, container, state, mainHandler);

        List<EditText> edits = findViewsOfType(container, EditText.class);
        assertEquals(1, edits.size());
        EditText inputEdit = edits.get(0);
        TextView clearBtn = findTextViewByExactText(container, "Clear");
        assertNotNull(clearBtn);

        inputEdit.setText("ami bangla test");
        assertNotNull("Typing must schedule a pending debounce runnable", state.pendingDebounce);
        int genBeforeClear = state.generation.get();

        clearBtn.performClick();

        assertNull("Clear must cancel pendingDebounce", state.pendingDebounce);
        assertTrue(
                "Clear must increment generation so in-flight async traces are discarded",
                state.generation.get() > genBeforeClear);
        assertEquals("", state.inputText);
        assertEquals("", inputEdit.getText().toString());

        ShadowLooper.idleMainLooper(200, TimeUnit.MILLISECONDS);
        assertNotNull(findTextViewContaining(
                container, "Type above or tap a sample chip to inspect the pipeline."));
    }

    // ---- Fix 8a (P2): Waveform preview & dialogs use isGboardDefault() for Gradient style ----

    @Test
    public void waveformPreviewAndDialogsHandleGboardDefaultGradientStyle() {
        RamblerWaveformSettings.SettingsSnapshot gradient =
                RamblerWaveformSettings.defaultSnapshot()
                        .withListeningStyle(RamblerWaveformSettings.LISTENING_STOCK_GRADIENT);
        RamblerWaveformSettings.SettingsSnapshot solid =
                RamblerWaveformSettings.defaultSnapshot()
                        .withListeningStyle(RamblerWaveformSettings.LISTENING_STOCK);
        RamblerWaveformSettings.SettingsSnapshot hex =
                RamblerWaveformSettings.defaultSnapshot()
                        .withListeningStyle(RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE);

        assertTrue(RamblerWaveformPreviewView.usesGboardDefaultBar(gradient));
        assertTrue(RamblerWaveformPreviewView.usesGboardDefaultBar(solid));
        assertFalse(RamblerWaveformPreviewView.usesGboardDefaultBar(hex));

        // Drawing Gboard Default (Gradient) in RamblerWaveformPreviewView renders via
        // GboardDefaultBarRenderer cleanly without throwing.
        RamblerWaveformPreviewView preview = new RamblerWaveformPreviewView(app);
        preview.setPreviewState(gradient, HexDotScopeSimulation.Stage.RECORDING);
        preview.measure(
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(60, View.MeasureSpec.EXACTLY));
        preview.layout(0, 0, 300, 60);
        Bitmap bitmap = Bitmap.createBitmap(300, 60, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        preview.draw(canvas);
        bitmap.recycle();

        // Processing picker and color picker snapshots convert stock_gradient -> Hex Dot Scope.
        RamblerWaveformSettings.SettingsSnapshot procSnap =
                RamblerWaveformDialogs.snapshotForAnimationChoice(
                        gradient, RamblerWaveformSettings.PROCESSING_PULSE, true);
        assertEquals(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                procSnap.getListeningStyle());
        assertEquals(
                RamblerWaveformSettings.PROCESSING_PULSE,
                procSnap.getProcessingStyle());

        RamblerWaveformSettings.SettingsSnapshot colorSnap =
                RamblerWaveformDialogs.snapshotWithColor(gradient, "#FF614F", false);
        assertEquals(
                RamblerWaveformSettings.LISTENING_HEX_DOT_SCOPE,
                colorSnap.getListeningStyle());
        assertEquals("#FF614F", colorSnap.getListeningColorValue());
    }

    // ---- Fix 8c (P2): Strip chip tap increments usage by +1 (never +2) ----

    @Test
    public void chipTapIncrementsStoreCountOnceEvenAfterImmediateSelectionRefresh() {
        RamblerAtMentionStore.recordToken(app, "@alice");
        RamblerAtMentionStore.recordToken(app, "@example.com", RamblerAtMentionStore.EntryKind.EMAIL_DOMAIN);
        assertEquals(1, countForToken("@alice"));
        assertEquals(1, countForToken("@example.com"));

        // 1. Spaced commit ("hi @al" -> tap @alice -> "hi @alice "): count must go 1 -> 2, NOT 3.
        RamblerAtMentionStripRuntime.NativeMentionTag mentionTag =
                RamblerAtMentionStripRuntime.NativeMentionTag.entry("@alice", false, false, false);
        RamblerAtMentionStripRuntime.recordAcceptedChipUsage(
                app, mentionTag, "hi @al", 3, 6, false);
        assertEquals(2, countForToken("@alice"));

        RamblerAtMentionStripRuntime.learnTokensFromBeforeCursor(app, "hi @alice ", 10);
        assertEquals(
                "Immediate refresh after chip commit must not double-count @alice",
                2,
                countForToken("@alice"));

        // 2. Non-spaced email-domain commit ("mail bob@e" -> tap @example.com -> "mail bob@example.com")
        //    must not double-count via pendingToken or on subsequent trailing space.
        RamblerAtMentionStripRuntime.NativeMentionTag domainTag =
                RamblerAtMentionStripRuntime.NativeMentionTag.entry("@example.com", true, true, false);
        RamblerAtMentionStripRuntime.recordAcceptedChipUsage(
                app, domainTag, "mail bob@e", 2, 10, false);
        assertEquals(2, countForToken("@example.com"));
        assertEquals(1, countForToken("bob@example.com"));

        RamblerAtMentionStripRuntime.learnTokensFromBeforeCursor(app, "mail bob@example.com", 20);
        assertNull(
                "Already-recorded email chip must not become pendingToken for double-count flush",
                RamblerAtMentionStripRuntime.pendingTokenForTesting());

        RamblerAtMentionStripRuntime.learnTokensFromBeforeCursor(app, "mail bob@example.com ", 21);
        assertEquals(2, countForToken("@example.com"));
        assertEquals(1, countForToken("bob@example.com"));
    }

    // ---- Fix 8d (P2): Bengali weekday labels never split combining vowel marks ----

    @Test
    public void dictationStatsBengaliWeekdayLabelsPreserveVowelSignsAndAreDistinct() {
        // 2026-06-15 12:00:00 UTC (Monday) -> 7 consecutive days cover all 7 weekdays.
        long anchorMs = 1781524800000L;
        String[] bnLabels = RamblerDictationStats.last7DayLabels(
                anchorMs, Locale.forLanguageTag("bn-BD"));
        assertEquals(7, bnLabels.length);

        Set<String> bnSet = new HashSet<String>(Arrays.asList(bnLabels));
        assertEquals("All 7 Bengali weekday labels must be distinct", 7, bnSet.size());
        assertTrue(bnSet.contains("\u09B0\u09AC\u09BF")); // রবি
        assertTrue(bnSet.contains("\u09B8\u09CB\u09AE")); // সোম
        assertTrue(bnSet.contains("\u09AE\u0999\u09CD\u0997\u09B2")); // মঙ্গল
        assertTrue(bnSet.contains("\u09AC\u09C1\u09A7")); // বুধ
        assertTrue(bnSet.contains("\u09AC\u09C3\u09B9\u0983")); // বৃহঃ
        assertTrue(bnSet.contains("\u09B6\u09C1\u0995\u09CD\u09B0")); // শুক্র
        assertTrue(bnSet.contains("\u09B6\u09A8\u09BF")); // শনি

        // Generic grapheme cluster helper keeps combining vowel mark attached.
        assertEquals(
                "\u09B8\u09CB",
                RamblerDictationStats.firstGraphemeCluster(
                        "\u09B8\u09CB\u09AE", Locale.forLanguageTag("bn-BD")));

        // English locale keeps compact 1-letter uppercase labels.
        String[] enLabels = RamblerDictationStats.last7DayLabels(anchorMs, Locale.US);
        assertEquals(7, enLabels.length);
        for (String lbl : enLabels) {
            assertEquals(1, lbl.length());
            assertTrue(Character.isUpperCase(lbl.charAt(0)));
        }
    }

    // ---- Test helpers ----

    private int countForToken(String token) {
        for (RamblerAtMentionStore.Entry entry : RamblerAtMentionStore.readEntries(app)) {
            if (token.equalsIgnoreCase(entry.token)) {
                return entry.count;
            }
        }
        return 0;
    }

    private static <T extends View> List<T> findViewsOfType(View root, Class<T> type) {
        List<T> out = new ArrayList<T>();
        collectViewsOfType(root, type, out);
        return out;
    }

    private static <T extends View> void collectViewsOfType(View view, Class<T> type, List<T> out) {
        if (view == null) {
            return;
        }
        if (type.isInstance(view)) {
            out.add(type.cast(view));
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                collectViewsOfType(group.getChildAt(i), type, out);
            }
        }
    }

    private static TextView findTextViewByExactText(View root, String text) {
        for (TextView tv : findViewsOfType(root, TextView.class)) {
            CharSequence cs = tv.getText();
            if (cs != null && text.equals(cs.toString())) {
                return tv;
            }
        }
        return null;
    }

    private static TextView findTextViewContaining(View root, String substring) {
        for (TextView tv : findViewsOfType(root, TextView.class)) {
            CharSequence cs = tv.getText();
            if (cs != null && cs.toString().contains(substring)) {
                return tv;
            }
        }
        return null;
    }

    private static final class ImeClipboardItemView extends View {
        boolean attached = true;
        boolean shown = true;
        int windowVisibility = View.VISIBLE;
        int longClickCount = 0;

        ImeClipboardItemView(Context context) {
            super(context);
        }

        @Override
        public boolean isAttachedToWindow() {
            return attached;
        }

        @Override
        public boolean hasWindowFocus() {
            return false;
        }

        @Override
        public int getWindowVisibility() {
            return windowVisibility;
        }

        @Override
        public boolean isShown() {
            return shown;
        }

        @Override
        public boolean performLongClick() {
            longClickCount++;
            return true;
        }
    }

    private static final class FakeClipHolder {
        @SuppressWarnings("unused")
        final View a;

        FakeClipHolder(View itemView) {
            this.a = itemView;
        }

        @SuppressWarnings("unused")
        public int b() {
            return 0;
        }
    }

    private static final class FakePdx {
        private final CharSequence before;
        private final CharSequence after;

        FakePdx(CharSequence before, CharSequence after) {
            this.before = before;
            this.after = after;
        }

        @SuppressWarnings("unused")
        public CharSequence m() {
            return after;
        }

        @SuppressWarnings("unused")
        public CharSequence n() {
            return before;
        }
    }

    private static final class FakePcnWithEditorInfo {
        EditorInfo editorInfo;
        String before = "";
        String after = "";
        int readCalls;

        FakePcnWithEditorInfo(EditorInfo editorInfo) {
            this.editorInfo = editorInfo;
        }

        @SuppressWarnings("unused")
        public EditorInfo k() {
            return editorInfo;
        }

        @SuppressWarnings("unused")
        public FakePdx l(int beforeLen, int afterLen, int flags) {
            readCalls++;
            return new FakePdx(before, after);
        }
    }

    private static final class RecordingDictionary implements RamblerLearnedFixesTracker.Dictionary {
        final List<String> words = new ArrayList<String>();

        @Override
        public boolean isAtCeiling(Context context) {
            return false;
        }

        @Override
        public boolean addWords(Context context, List<String> additions) {
            words.addAll(additions);
            return true;
        }
    }

    private static final class TrackingFrameLayout extends FrameLayout {
        Boolean lastDisallow;

        TrackingFrameLayout(Context context) {
            super(context);
        }

        @Override
        public void requestDisallowInterceptTouchEvent(boolean disallowIntercept) {
            lastDisallow = Boolean.valueOf(disallowIntercept);
            super.requestDisallowInterceptTouchEvent(disallowIntercept);
        }
    }

    private static final class TrackingPostHandler extends Handler {
        private final CountDownLatch postedLatch;

        TrackingPostHandler(CountDownLatch postedLatch) {
            super(Looper.getMainLooper());
            this.postedLatch = postedLatch;
        }

        @Override
        public boolean sendMessageAtTime(Message msg, long uptimeMillis) {
            boolean sent = super.sendMessageAtTime(msg, uptimeMillis);
            postedLatch.countDown();
            return sent;
        }
    }

    private static final class StubMuseBackend implements RamblerMuseStatsBridge.Backend {
        private final AtomicReference<Context> capturedCtx;

        StubMuseBackend(AtomicReference<Context> capturedCtx) {
            this.capturedCtx = capturedCtx;
        }

        @Override
        public List<String> readWords(Context context) {
            return Collections.<String>emptyList();
        }

        @Override
        public boolean addWords(Context context, Collection<String> words) {
            capturedCtx.set(context);
            return true;
        }

        @Override
        public boolean removeWord(Context context, String word) {
            return true;
        }

        @Override
        public boolean clearAllWords(Context context) {
            return true;
        }

        @Override
        public String readCustomInstruction(Context context) {
            return "";
        }

        @Override
        public boolean writeCustomInstruction(Context context, String value) {
            return true;
        }
    }
}
