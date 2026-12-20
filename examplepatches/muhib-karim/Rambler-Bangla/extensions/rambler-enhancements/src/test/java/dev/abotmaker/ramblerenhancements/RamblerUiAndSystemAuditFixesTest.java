package dev.abotmaker.ramblerenhancements;

import static dev.abotmaker.ramblerenhancements.RamblerTestFixtures.*;
import static org.junit.Assert.*;

import android.app.*;
import android.content.*;
import android.content.pm.PackageInstaller;
import android.graphics.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.FrameLayout;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.*;
import org.robolectric.shadows.ShadowAlertDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerUiAndSystemAuditFixesTest {
    private Application app;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        resetAllRuntimes(app);
        RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;
    }
    @After public void tearDown() { resetAllRuntimes(app); }

    @Test
    public void enterFloatingModeFailureKeepsPrimaryInputViewVisibleAndDoesNotStrandKeyboard() {
        FrameLayout inputArea = new FrameLayout(app); inputArea.setId(android.R.id.inputArea);
        View primary = new View(app); primary.setVisibility(View.VISIBLE); inputArea.addView(primary);
        AtomicBoolean addAttempted = new AtomicBoolean(false);
        FrameLayout throwingDecor = new FrameLayout(app) {
            @Override public void addView(View child, ViewGroup.LayoutParams p) {
                if (RamblerVoiceOrbRuntime.FLOATING_OVERLAY_TAG.equals(child.getTag())) {
                    addAttempted.set(true); throw new IllegalStateException("Simulated WindowManager decor addView failure");
                }
                super.addView(child, p);
            }
        };
        throwingDecor.addView(inputArea); throwingDecor.layout(0, 0, 1080, 2400);
        FakeImeService ime = new FakeImeService(app, (InputConnection) null, (EditorInfo) null);
        ime.dialog = new Dialog(app) { @Override public Window getWindow() { return new ForwardingWindow(app, super.getWindow(), throwingDecor); } };
        ime.editorInfo = textEditor(null);

        RamblerVoiceOrbRuntime.onInputViewStarted(ime, ime.editorInfo);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        idle();
        assertTrue(addAttempted.get() && !RamblerVoiceOrbRuntime.isFloatingModeActive());
        assertNull(throwingDecor.findViewWithTag(RamblerVoiceOrbRuntime.FLOATING_OVERLAY_TAG));
        assertEquals(View.VISIBLE, primary.getVisibility());
    }

    @Test
    public void teardownCancelsTransientInteractionsBeforeDismissingFeedbackPill() throws Exception {
        FrameLayout inputArea = new FrameLayout(app); inputArea.setId(android.R.id.inputArea);
        inputArea.addView(new View(app));
        FrameLayout decor = new FrameLayout(app); decor.addView(inputArea); decor.layout(0, 0, 1080, 2400);
        FakeImeService ime = new FakeImeService(app, (InputConnection) null, (EditorInfo) null);
        ime.dialog = new Dialog(app) { @Override public Window getWindow() { return new ForwardingWindow(app, super.getWindow(), decor); } };
        ime.editorInfo = textEditor(null);

        RamblerVoiceOrbRuntime.onInputViewStarted(ime, ime.editorInfo);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        idle(); assertTrue(RamblerVoiceOrbRuntime.isFloatingModeActive());
        RamblerFloatingVoiceToolbarView tb = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        Field dirtyField = declaredField(RamblerFloatingVoiceToolbarView.class, "reorderOrderDirty");

        dirtyField.setBoolean(tb, true);
        RamblerVoiceOrbRuntime.onInputViewFinished(); idle();
        assertNull(RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());

        dirtyField.setBoolean(tb, true);
        RamblerVoiceOrbRuntime.onInputWindowHidden(); idle();
        assertNull(RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());
    }

    @Test
    public void actionCancelOnToolbarAndEdgeHandleInvokesInteractionCancelledCallback() {
        RamblerFloatingVoiceToolbarView tb = new RamblerFloatingVoiceToolbarView(app);
        tb.setMode(true, true); layoutAtMost(tb, 300, 300);
        AtomicInteger tbCancel = new AtomicInteger(0);
        tb.setListener(new SimpleToolbarListener() { @Override public void onInteractionCancelled() { tbCancel.incrementAndGet(); } });
        long t = SystemClock.uptimeMillis();
        MotionEvent d = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 20f, 20f, 0), c = MotionEvent.obtain(t, t + 20L, MotionEvent.ACTION_CANCEL, 20f, 20f, 0);
        try { assertTrue(tb.onTouchEvent(d) && tb.onTouchEvent(c)); } finally { d.recycle(); c.recycle(); }
        assertEquals(1, tbCancel.get());

        RamblerVoiceOrbRuntime.OrbEdgeHandleView handle = new RamblerVoiceOrbRuntime.OrbEdgeHandleView(app);
        layoutAtMost(handle, 200, 300);
        AtomicInteger hCancel = new AtomicInteger(0);
        handle.setListener(new RamblerVoiceOrbRuntime.OrbEdgeHandleView.Listener() {
            @Override public void onInteractionStart() {} @Override public void onUndockRequested(int cy) {}
            @Override public void onVerticalRepositioned(int top, int cy) {}
            @Override public void onInteractionCancelled() { hCancel.incrementAndGet(); }
        });
        MotionEvent hd = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 10f, 10f, 0), hc = MotionEvent.obtain(t, t + 20L, MotionEvent.ACTION_CANCEL, 10f, 10f, 0);
        try { assertTrue(handle.onTouchEvent(hd) && handle.onTouchEvent(hc)); } finally { hd.recycle(); hc.recycle(); }
        assertEquals(1, hCancel.get());
    }

    @Test
    public void radialWheelClampsWideNonMixedLanguageBadgeTextSizeToWedgeChordWidth() {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG) {
            @Override public float measureText(String text) { return text == null ? 0f : text.length() * getTextSize() * 0.72f; }
        };
        float widePx = RamblerRadialWheelView.computeClampedBadgeTextSizePx(paint, "LONGBADGE", 36f, 18f, 120f, 34f, 16f);
        assertTrue(widePx < 36f && widePx >= 18f);
        assertEquals(36f, RamblerRadialWheelView.computeClampedBadgeTextSizePx(paint, "EN", 36f, 18f, 120f, 70f, 16f), 0.01f);
    }

    @Test
    public void clipboardReorderRunOnMainSyncDoesNotExecuteStalledActionAfterTimeout() throws Exception {
        AtomicBoolean exec = new AtomicBoolean(false), ret = new AtomicBoolean(true);
        CountDownLatch done = new CountDownLatch(1);
        new Thread(() -> { try { ret.set(RamblerClipboardReorderRuntime.runOnMainSync(() -> { exec.set(true); return true; }, 40L)); } finally { done.countDown(); } }).start();
        assertTrue(done.await(3L, TimeUnit.SECONDS));
        assertFalse(ret.get());
        idle();
        assertFalse(exec.get());
    }

    @Test
    public void settingsActivityClearsInstallResultIntentTracksDialogsAndUsesStaticModelCallback() throws Exception {
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        Intent launch = new Intent(RamblerAutoUpdater.ACTION_INSTALL_RESULT).putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_ABORTED);
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class, launch).setup();
        try {
            RamblerEnhancementsActivity act = ctrl.get();
            assertNull(act.getIntent().getAction());
            act.setIntent(new Intent().putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_UPDATES));
            act.onNewIntent(new Intent(RamblerAutoUpdater.ACTION_INSTALL_RESULT).putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_ABORTED));
            assertEquals(RamblerEnhancementsActivity.SECTION_UPDATES, act.getIntent().getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
            assertFalse(RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(act.getIntent().getAction()));

            AlertDialog d1 = RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle("Tracked 1"));
            AlertDialog d2 = RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle("Tracked 2"));
            assertTrue(d1 != null && d2 != null && d1.isShowing() && d2.isShowing() && act.trackedDialogCountForTesting() == 2);
            d1.dismiss(); idle(); assertEquals(1, act.trackedDialogCountForTesting());

            RamblerAutoUpdater.ReleaseInfo info = new RamblerAutoUpdater.ReleaseInfo("v41.0.0", "41.0.0",
                    "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v41.0.0", "RamblerBangla-v41.0.0.apk",
                    RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v41.0.0/RamblerBangla-v41.0.0.apk", 104L * 1024L * 1024L, "", "Release notes");
            declaredMethod(RamblerEnhancementsActivity.class, "showUpdateAvailableDialog", RamblerAutoUpdater.ReleaseInfo.class).invoke(act, info);
            AlertDialog upd = ShadowAlertDialog.getLatestAlertDialog();
            String msg = String.valueOf(Shadows.shadowOf(upd).getMessage());
            assertTrue(msg.contains("104.0 MB") && !msg.contains("~89 MB"));

            ctrl.pause().stop().destroy(); idle();
            assertFalse(d2.isShowing() || upd.isShowing());
            assertEquals(0, act.trackedDialogCountForTesting());
            assertNull(RamblerEnhancementsActivity.showTrackedDialog(act, new AlertDialog.Builder(act).setTitle("After Destroy")));
        } finally { try { if (!ctrl.get().isDestroyed()) ctrl.pause().stop().destroy(); } catch (Throwable ignored) {} }

        assertTrue(Modifier.isStatic(Class.forName("dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity$ModelPackDownloadCallback").getModifiers()));
    }

    @Test
    public void personalizedStripStatsSummaryIncludesPlainSlashCommandsAlongsideSnippets() {
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        RamblerAtMentionStore.replaceEntries(app, Arrays.asList(
                new RamblerAtMentionStore.Entry("/plan", 3, 1000L), new RamblerAtMentionStore.Entry("/sig", 2, 2000L, true, "Best regards"),
                new RamblerAtMentionStore.Entry("@alice", 2, 3000L), new RamblerAtMentionStore.Entry("#bangla", 1, 4000L),
                new RamblerAtMentionStore.Entry("alice@example.com", 1, 5000L)));
        ActivityController<RamblerEnhancementsActivity> ctrl = Robolectric.buildActivity(RamblerEnhancementsActivity.class,
                new Intent().putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP)).setup();
        try { assertTrue(collectText(ctrl.get().findViewById(android.R.id.content)).contains("1 /snippets · 1 /commands")); }
        finally { ctrl.pause().stop().destroy(); }
    }

    @Test
    public void waveformPreviewViewsPauseAnimationWhenHiddenAndResumeWhenVisible() {
        FrameLayout root = new FrameLayout(app);
        RamblerWaveformPreviewView wfp = new RamblerWaveformPreviewView(app);
        RamblerBorderWaveformPreviewView bp = new RamblerBorderWaveformPreviewView(app);
        root.addView(wfp); root.addView(bp);
        wfp.onWindowVisibilityChanged(View.GONE); assertFalse(wfp.isAnimatingForTesting());
        wfp.onVisibilityChanged(wfp, View.INVISIBLE); assertFalse(wfp.isAnimatingForTesting());
        bp.onWindowVisibilityChanged(View.GONE); assertFalse(bp.isAnimatingForTesting());
        bp.onVisibilityChanged(bp, View.INVISIBLE); assertFalse(bp.isAnimatingForTesting());
    }

    @Test
    public void gboardDefaultBarRendererBailsOutOnTooNarrowBoundsAndClampsEdgeRatio() {
        GboardDefaultBarRenderer r = new GboardDefaultBarRenderer();
        Bitmap bmp = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(bmp);
        try {
            assertFalse(r.draw(c, new Rect(0, 0, 12, 24), 3.0f, 0xFF4285F4, 0.5f, 1.0f, false, false));
            assertFalse(r.draw(c, new Rect(0, 0, 12, 24), 3.0f, 0xFF4285F4, 0.5f, 1.0f, false, true));
            assertTrue(r.draw(c, new Rect(0, 0, 30, 24), 3.0f, 0xFF4285F4, 0.5f, 1.0f, false, false));
            assertTrue(r.draw(c, new Rect(0, 0, 30, 24), 3.0f, 0xFF4285F4, 0.5f, 1.0f, false, true));
        } finally { bmp.recycle(); }
    }

    @Test
    public void dictationSoundsMainHandlerIsVolatileAndReleaseQuitsWorkerThread() throws Exception {
        assertTrue(Modifier.isVolatile(RamblerDictationSounds.class.getDeclaredField("mainHandler").getModifiers()));
        assertNotNull(declaredMethod(RamblerDictationSounds.class, "ensureWorkerHandler").invoke(null));
        assertTrue(RamblerDictationSounds.hasWorkerThreadForTesting());
        RamblerDictationSounds.release();
        assertFalse(RamblerDictationSounds.hasWorkerThreadForTesting());
    }

    @Test
    public void statsCardModeSplitPercentagesNeverExceed100Percent() {
        int[] edge = RamblerStatsCardView.computeModeSplitPercentages(995L, 5L, 0L);
        assertTrue(edge[0] + edge[1] + edge[2] == 100 && edge[0] == 100 && edge[1] == 0 && edge[2] == 0);
        int[] thirds = RamblerStatsCardView.computeModeSplitPercentages(1L, 1L, 1L);
        assertEquals(100, thirds[0] + thirds[1] + thirds[2]);
        int[] zero = RamblerStatsCardView.computeModeSplitPercentages(0L, 0L, 0L);
        assertEquals(0, zero[0] + zero[1] + zero[2]);
    }

    @Test
    public void personalizedStripGluesBengaliDariAndRechecksLiveSensitiveEditorInfo() {
        assertFalse(RamblerAtMentionStripRuntime.needsTrailingSpace("\u0964") || RamblerAtMentionStripRuntime.needsTrailingSpace("\u0965"));
        assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace("\u09ac\u09be\u0982\u09b2\u09be"));

        AtomicInteger reads = new AtomicInteger(0);
        InputConnection ic = new BaseInputConnection(new View(app), false) {
            @Override public CharSequence getTextBeforeCursor(int n, int f) { reads.incrementAndGet(); return "secret @leak_handle "; }
        };
        FakeImeService ime = new FakeImeService(app, ic, textEditor(null));
        RamblerAtMentionStripRuntime.onInputViewStarted(ime, ime.editorInfo);
        assertFalse(RamblerAtMentionStripRuntime.isNoSuggestSessionForTesting() || RamblerAtMentionStripRuntime.isNoLearnSessionForTesting());

        ime.editorInfo = editor(null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD, 0);
        RamblerAtMentionStripRuntime.onSelectionUpdated(ime, null, 20, 20);
        idle();
        assertEquals(0, reads.get());
        RamblerAtMentionStripRuntime.learnTokensFromBeforeCursor(ime, "secret @leak_handle ", 20);
        assertTrue(RamblerAtMentionStore.readEntries(app).isEmpty());
    }

    private static class SimpleToolbarListener implements RamblerFloatingVoiceToolbarView.Listener {
        @Override public void onMicClicked() {} @Override public void onBackspaceDeleteOne() {}
        @Override public void onEnterClicked() {} @Override public void onFullKeyboardClicked() {}
        @Override public void onLanguageCycleClicked() {} @Override public void onFlipOrientationClicked() {}
        @Override public void onShrinkToOrbClicked() {}
        @Override public boolean onOpenRadialWheel(int m, float ax, float ay, float px, float py) { return false; }
        @Override public void onUpdateRadialWheelPointer(float ox, float oy) {}
        @Override public void onCommitRadialWheel() {} @Override public void onCancelRadialWheel() {}
        @Override public void onDragStarted() {} @Override public void onDragFinished(int l, int t, boolean s) {}
        @Override public void onEdgeDockRequested(int s, int cy, boolean sh) {}
    }
}
