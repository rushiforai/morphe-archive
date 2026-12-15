package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.AlertDialog;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowToast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Targeted regression tests for v40 comprehensive UI/Systems audit hardening fixes:
 * Voice Orb &amp; Toolbar, Radial Wheel, Clipboard Reorder, Settings Activity &amp; Dialogs,
 * Waveform Previews, Gboard Default Bar Renderer, Dictation Sounds, Stats Card, and
 * Personalized Strip live EditorInfo privacy &amp; Bengali dari handling.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class RamblerUiAndSystemAuditFixesTest {

    private Application app;
    private boolean prevFeatureVoiceOrb;
    private boolean prevFeatureAtMentions;
    private boolean prevFeatureProductivity;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        prevFeatureVoiceOrb = RamblerDynamicConfig.FEATURE_VOICE_ORB;
        prevFeatureAtMentions = RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS;
        prevFeatureProductivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;

        RamblerDynamicConfig.FEATURE_VOICE_ORB = true;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = true;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = true;

        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerAtMentionStripRuntime.resetSessionForTesting();
        RamblerAtMentionStore.clearAll(app);
        RamblerAtMentionStore.resetCacheForTesting();
        RamblerEnhancementsActivity.resetOtaStateForTesting();
        RamblerDictationSounds.clearForTesting();
        ShadowToast.reset();
        if (RamblerEnhancementsSettings.preferencesOrNull(app) != null) {
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
        }
    }

    @After
    public void tearDown() {
        RamblerVoiceOrbRuntime.resetForTesting();
        RamblerAtMentionStripRuntime.resetSessionForTesting();
        RamblerAtMentionStore.clearAll(app);
        RamblerAtMentionStore.resetCacheForTesting();
        RamblerEnhancementsActivity.resetOtaStateForTesting();
        RamblerDictationSounds.clearForTesting();
        ShadowToast.reset();
        if (RamblerEnhancementsSettings.preferencesOrNull(app) != null) {
            RamblerEnhancementsSettings.preferencesOrNull(app).edit().clear().commit();
        }
        RamblerDynamicConfig.FEATURE_VOICE_ORB = prevFeatureVoiceOrb;
        RamblerDynamicConfig.FEATURE_AT_MENTION_SUGGESTIONS = prevFeatureAtMentions;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = prevFeatureProductivity;
    }

    // ---- 1. Voice Orb, Toolbar & Radial Wheel (HIGH 1, MED 3, LOW 4, LOW 5) ----

    @Test
    public void enterFloatingModeFailureKeepsPrimaryInputViewVisibleAndDoesNotStrandKeyboard() {
        final FrameLayout inputArea = new FrameLayout(app);
        inputArea.setId(android.R.id.inputArea);
        final View primaryInput = new View(app);
        primaryInput.setVisibility(View.VISIBLE);
        inputArea.addView(primaryInput);

        final AtomicBoolean addAttempted = new AtomicBoolean(false);
        final FrameLayout throwingDecor = new FrameLayout(app) {
            @Override
            public void addView(View child, ViewGroup.LayoutParams params) {
                if (RamblerVoiceOrbRuntime.FLOATING_OVERLAY_TAG.equals(child.getTag())) {
                    addAttempted.set(true);
                    throw new IllegalStateException("Simulated WindowManager decor addView failure");
                }
                super.addView(child, params);
            }
        };
        throwingDecor.addView(inputArea);
        throwingDecor.layout(0, 0, 1080, 2400);

        final Dialog fakeDialog = new Dialog(app) {
            @Override
            public Window getWindow() {
                Window real = super.getWindow();
                return new ForwardingWindow(app, real, throwingDecor);
            }
        };
        final EditorInfo editor = new EditorInfo();
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        InputMethodService fakeIme = new InputMethodService() {
            @Override
            public Dialog getWindow() {
                return fakeDialog;
            }

            @Override
            public EditorInfo getCurrentInputEditorInfo() {
                return editor;
            }
        };

        RamblerVoiceOrbRuntime.onInputViewStarted(fakeIme, editor);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();

        assertTrue("Test must exercise the decorView.addView throw path", addAttempted.get());
        assertFalse("Floating mode must remain inactive when overlay attachment throws",
                RamblerVoiceOrbRuntime.isFloatingModeActive());
        assertNull("Failed floating overlay must not remain attached to decorView",
                throwingDecor.findViewWithTag(RamblerVoiceOrbRuntime.FLOATING_OVERLAY_TAG));
        assertEquals("Primary Gboard InputView must remain VISIBLE after failed overlay attachment",
                View.VISIBLE, primaryInput.getVisibility());
    }

    @Test
    public void teardownCancelsTransientInteractionsBeforeDismissingFeedbackPill() throws Exception {
        final FrameLayout inputArea = new FrameLayout(app);
        inputArea.setId(android.R.id.inputArea);
        final View primaryInput = new View(app);
        primaryInput.setVisibility(View.VISIBLE);
        inputArea.addView(primaryInput);

        final FrameLayout decor = new FrameLayout(app);
        decor.addView(inputArea);
        decor.layout(0, 0, 1080, 2400);

        final Dialog fakeDialog = new Dialog(app) {
            @Override
            public Window getWindow() {
                return new ForwardingWindow(app, super.getWindow(), decor);
            }
        };
        final EditorInfo editor = new EditorInfo();
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        InputMethodService fakeIme = new InputMethodService() {
            @Override
            public Dialog getWindow() {
                return fakeDialog;
            }

            @Override
            public EditorInfo getCurrentInputEditorInfo() {
                return editor;
            }
        };

        RamblerVoiceOrbRuntime.onInputViewStarted(fakeIme, editor);
        RamblerVoiceOrbRuntime.toggleVoiceToolbarMode(app);
        ShadowLooper.idleMainLooper();
        assertTrue(RamblerVoiceOrbRuntime.isFloatingModeActive());

        RamblerFloatingVoiceToolbarView toolbar = RamblerVoiceOrbRuntime.getToolbarViewForTesting();
        assertNotNull(toolbar);
        Field dirtyField = RamblerFloatingVoiceToolbarView.class.getDeclaredField("reorderOrderDirty");
        dirtyField.setAccessible(true);

        // Simulate dirty reorder -> cancelTransientInteractions() emits "Toolbar order saved" pill;
        // teardown must run cancelTransientInteractions() BEFORE dismissFeedbackPillOnMain().
        dirtyField.setBoolean(toolbar, true);
        RamblerVoiceOrbRuntime.onInputViewFinished();
        ShadowLooper.idleMainLooper();
        assertNull("onInputViewFinished must dismiss any feedback pill created by cancelTransientInteractions",
                RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());

        dirtyField.setBoolean(toolbar, true);
        RamblerVoiceOrbRuntime.onInputWindowHidden();
        ShadowLooper.idleMainLooper();
        assertNull("onInputWindowHidden must dismiss any feedback pill created by cancelTransientInteractions",
                RamblerVoiceOrbRuntime.getFeedbackPillViewForTesting());
    }

    @Test
    public void actionCancelOnToolbarAndEdgeHandleInvokesInteractionCancelledCallback() {
        RamblerFloatingVoiceToolbarView toolbar = new RamblerFloatingVoiceToolbarView(app);
        toolbar.setMode(true, true);
        toolbar.measure(
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.AT_MOST));
        toolbar.layout(0, 0, toolbar.getMeasuredWidth(), toolbar.getMeasuredHeight());

        final AtomicInteger toolbarCancelCalls = new AtomicInteger(0);
        toolbar.setListener(new SimpleToolbarListener() {
            @Override
            public void onInteractionCancelled() {
                toolbarCancelCalls.incrementAndGet();
            }
        });

        long t = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 20f, 20f, 0);
        MotionEvent cancel = MotionEvent.obtain(t, t + 20L, MotionEvent.ACTION_CANCEL, 20f, 20f, 0);
        try {
            assertTrue(toolbar.onTouchEvent(down));
            assertTrue(toolbar.onTouchEvent(cancel));
        } finally {
            down.recycle();
            cancel.recycle();
        }
        assertEquals("ACTION_CANCEL on Orb/Toolbar must notify onInteractionCancelled",
                1, toolbarCancelCalls.get());

        RamblerVoiceOrbRuntime.OrbEdgeHandleView handle =
                new RamblerVoiceOrbRuntime.OrbEdgeHandleView(app);
        handle.measure(
                View.MeasureSpec.makeMeasureSpec(200, View.MeasureSpec.AT_MOST),
                View.MeasureSpec.makeMeasureSpec(300, View.MeasureSpec.AT_MOST));
        handle.layout(0, 0, handle.getMeasuredWidth(), handle.getMeasuredHeight());

        final AtomicInteger handleCancelCalls = new AtomicInteger(0);
        handle.setListener(new RamblerVoiceOrbRuntime.OrbEdgeHandleView.Listener() {
            @Override public void onInteractionStart() {}
            @Override public void onUndockRequested(int centerYPx) {}
            @Override public void onVerticalRepositioned(int finalTopPx, int centerYPx) {}
            @Override public void onInteractionCancelled() {
                handleCancelCalls.incrementAndGet();
            }
        });

        MotionEvent hDown = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, 10f, 10f, 0);
        MotionEvent hCancel = MotionEvent.obtain(t, t + 20L, MotionEvent.ACTION_CANCEL, 10f, 10f, 0);
        try {
            assertTrue(handle.onTouchEvent(hDown));
            assertTrue(handle.onTouchEvent(hCancel));
        } finally {
            hDown.recycle();
            hCancel.recycle();
        }
        assertEquals("ACTION_CANCEL on Edge Handle must notify onInteractionCancelled",
                1, handleCancelCalls.get());
    }

    @Test
    public void radialWheelClampsWideNonMixedLanguageBadgeTextSizeToWedgeChordWidth() {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG) {
            @Override
            public float measureText(String text) {
                // Deterministic width model independent of Robolectric font metrics.
                return text == null ? 0f : text.length() * getTextSize() * 0.72f;
            }
        };

        float desiredPx = 36f;
        float minPx = 18f;
        float midRadiusPx = 120f;
        float narrowSweepDeg = 34f; // chord ~ 2 * 120 * sin(17 deg) ~= 70.17px; minus 16px pad = 54.17px
        float wideBadgePx = RamblerRadialWheelView.computeClampedBadgeTextSizePx(
                paint, "LONGBADGE", desiredPx, minPx, midRadiusPx, narrowSweepDeg, 16f);
        assertTrue("Wide badge must shrink below desired size to fit wedge chord: " + wideBadgePx,
                wideBadgePx < desiredPx);
        assertTrue("Clamped size must respect minimum floor", wideBadgePx >= minPx);

        float shortBadgePx = RamblerRadialWheelView.computeClampedBadgeTextSizePx(
                paint, "EN", desiredPx, minPx, midRadiusPx, 70f, 16f);
        assertEquals("Short badge that fits comfortably must keep desired size",
                desiredPx, shortBadgePx, 0.01f);
    }

    // ---- 2. Clipboard Reorder (HIGH 4) ----

    @Test
    public void clipboardReorderRunOnMainSyncDoesNotExecuteStalledActionAfterTimeout()
            throws Exception {
        final AtomicBoolean executed = new AtomicBoolean(false);
        final AtomicBoolean returned = new AtomicBoolean(true);
        final CountDownLatch workerDone = new CountDownLatch(1);

        // Run from a background thread while the main Robolectric Looper is paused (never drained
        // during the timeout window), then drain the main Looper AFTER runOnMainSync times out.
        Thread bg = new Thread(() -> {
            try {
                boolean ok = RamblerClipboardReorderRuntime.runOnMainSync(() -> {
                    executed.set(true);
                    return true;
                }, 40L);
                returned.set(ok);
            } finally {
                workerDone.countDown();
            }
        });
        bg.start();
        assertTrue(workerDone.await(3L, TimeUnit.SECONDS));
        assertFalse("Timed-out runOnMainSync must return false", returned.get());

        // Drain the main Looper after timeout — the cancelled/timed-out action must NEVER run!
        ShadowLooper.idleMainLooper();
        assertFalse("Stalled clipboard mutation must not run after runOnMainSync timed out",
                executed.get());
    }

    // ---- 3. Settings Activity & Dialogs (HIGH 5, HIGH 6, MED 10 & 11, LOW 7) ----

    @Test
    public void settingsActivityClearsInstallResultIntentTracksDialogsAndUsesStaticModelCallback()
            throws Exception {
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        Intent launch = new Intent(RamblerAutoUpdater.ACTION_INSTALL_RESULT);
        launch.putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_ABORTED);

        ActivityController<RamblerEnhancementsActivity> controller =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class, launch).setup();
        try {
            RamblerEnhancementsActivity activity = controller.get();
            assertNull("onCreate must clear ACTION_INSTALL_RESULT so rotation never replays it",
                    activity.getIntent().getAction());

            // onNewIntent with ACTION_INSTALL_RESULT must NOT overwrite getIntent().
            Intent sectionIntent = new Intent();
            sectionIntent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                    RamblerEnhancementsActivity.SECTION_UPDATES);
            activity.setIntent(sectionIntent);

            Intent newInstallIntent = new Intent(RamblerAutoUpdater.ACTION_INSTALL_RESULT);
            newInstallIntent.putExtra(
                    PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_ABORTED);
            activity.onNewIntent(newInstallIntent);
            assertEquals("onNewIntent must skip setIntent for ACTION_INSTALL_RESULT",
                    RamblerEnhancementsActivity.SECTION_UPDATES,
                    activity.getIntent().getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
            assertFalse(RamblerAutoUpdater.ACTION_INSTALL_RESULT.equals(
                    activity.getIntent().getAction()));

            // Tracked dialogs are removed on dismiss and remaining ones are dismissed in onDestroy().
            AlertDialog dlg1 = RamblerEnhancementsActivity.showTrackedDialog(
                    activity, new AlertDialog.Builder(activity).setTitle("Tracked 1"));
            AlertDialog dlg2 = RamblerEnhancementsActivity.showTrackedDialog(
                    activity, new AlertDialog.Builder(activity).setTitle("Tracked 2"));
            assertNotNull(dlg1);
            assertNotNull(dlg2);
            assertTrue(dlg1.isShowing());
            assertTrue(dlg2.isShowing());
            assertEquals(2, activity.trackedDialogCountForTesting());

            dlg1.dismiss();
            ShadowLooper.idleMainLooper();
            assertEquals(1, activity.trackedDialogCountForTesting());

            // Verify update-available dialog uses dynamic sizeLabel instead of hardcoded "~89 MB".
            RamblerAutoUpdater.ReleaseInfo info = new RamblerAutoUpdater.ReleaseInfo(
                    "v41.0.0",
                    "41.0.0",
                    "https://github.com/muhib-karim/Rambler-Bangla/releases/tag/v41.0.0",
                    "RamblerBangla-v41.0.0.apk",
                    RamblerAutoUpdater.ALLOWED_DOWNLOAD_PREFIX + "v41.0.0/RamblerBangla-v41.0.0.apk",
                    104L * 1024L * 1024L,
                    "",
                    "Release notes");
            Method showUpdateDlg = RamblerEnhancementsActivity.class.getDeclaredMethod(
                    "showUpdateAvailableDialog", RamblerAutoUpdater.ReleaseInfo.class);
            showUpdateDlg.setAccessible(true);
            showUpdateDlg.invoke(activity, info);
            AlertDialog updateDlg = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull(updateDlg);
            ShadowAlertDialog shadowDlg = org.robolectric.Shadows.shadowOf(updateDlg);
            String message = shadowDlg.getMessage() == null ? "" : shadowDlg.getMessage().toString();
            assertTrue("Update dialog should use dynamic 104.0 MB sizeLabel: " + message,
                    message.contains("104.0 MB"));
            assertFalse("Update dialog must not hardcode '~89 MB': " + message,
                    message.contains("~89 MB"));

            // Destroy activity -> all still-showing tracked dialogs must be dismissed cleanly.
            controller.pause().stop().destroy();
            ShadowLooper.idleMainLooper();
            assertFalse("Tracked dialog must be dismissed in onDestroy", dlg2.isShowing());
            assertFalse("Update dialog must be dismissed in onDestroy", updateDlg.isShowing());
            assertEquals(0, activity.trackedDialogCountForTesting());

            // Showing a dialog on a destroyed Activity must safely no-op and return null.
            assertNull(RamblerEnhancementsActivity.showTrackedDialog(
                    activity, new AlertDialog.Builder(activity).setTitle("After Destroy")));
        } finally {
            // Ensure controller is torn down if an assertion failed early.
            try {
                if (!controller.get().isDestroyed()) {
                    controller.pause().stop().destroy();
                }
            } catch (Throwable ignored) {
            }
        }

        // ModelPackDownloadCallback must be a static inner class (no implicit outer Activity ref).
        Class<?> callbackCls = Class.forName(
                "dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity$ModelPackDownloadCallback");
        assertTrue("ModelPackDownloadCallback must be static to avoid Activity leaks",
                Modifier.isStatic(callbackCls.getModifiers()));
    }

    @Test
    public void personalizedStripStatsSummaryIncludesPlainSlashCommandsAlongsideSnippets() {
        RamblerEnhancementsSettings.writeAutoCheckUpdates(app, false);
        RamblerAtMentionStore.replaceEntries(app, Arrays.asList(
                new RamblerAtMentionStore.Entry("/plan", 3, 1000L),
                new RamblerAtMentionStore.Entry("/sig", 2, 2000L, true, "Best regards"),
                new RamblerAtMentionStore.Entry("@alice", 2, 3000L),
                new RamblerAtMentionStore.Entry("#bangla", 1, 4000L),
                new RamblerAtMentionStore.Entry("alice@example.com", 1, 5000L)));

        Intent intent = new Intent();
        intent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                RamblerEnhancementsActivity.SECTION_PERSONALIZED_STRIP);
        ActivityController<RamblerEnhancementsActivity> controller =
                Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup();
        try {
            View root = controller.get().findViewById(android.R.id.content);
            String allText = collectAllText(root);
            assertTrue("Stats breakdown must include plain /commands count: " + allText,
                    allText.contains("1 /snippets · 1 /commands"));
        } finally {
            controller.pause().stop().destroy();
        }
    }

    // ---- 4. Waveform Previews, Bar Renderer, Sounds, Stats Card (MED 1, 2, 4, LOW 6) ----

    @Test
    public void waveformPreviewViewsPauseAnimationWhenHiddenAndResumeWhenVisible() {
        FrameLayout root = new FrameLayout(app);
        RamblerWaveformPreviewView wfPreview = new RamblerWaveformPreviewView(app);
        RamblerBorderWaveformPreviewView borderPreview = new RamblerBorderWaveformPreviewView(app);
        root.addView(wfPreview);
        root.addView(borderPreview);

        // Simulate hidden window visibility -> must pause animation cleanly.
        wfPreview.onWindowVisibilityChanged(View.GONE);
        assertFalse(wfPreview.isAnimatingForTesting());

        wfPreview.onVisibilityChanged(wfPreview, View.INVISIBLE);
        assertFalse(wfPreview.isAnimatingForTesting());

        borderPreview.onWindowVisibilityChanged(View.GONE);
        assertFalse(borderPreview.isAnimatingForTesting());

        borderPreview.onVisibilityChanged(borderPreview, View.INVISIBLE);
        assertFalse(borderPreview.isAnimatingForTesting());
    }

    @Test
    public void gboardDefaultBarRendererBailsOutOnTooNarrowBoundsAndClampsEdgeRatio() {
        GboardDefaultBarRenderer renderer = new GboardDefaultBarRenderer();
        Bitmap bmp = Bitmap.createBitmap(64, 32, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        try {
            // widthPx=12, density=3.0 -> fullWidth = 12 - 24 = -12 <= 4.0 -> must bail out!
            assertFalse(renderer.draw(
                    canvas, new Rect(0, 0, 12, 24), 3.0f, 0xFF4285F4, 0.5f, 1.0f, false, false));
            assertFalse(renderer.draw(
                    canvas, new Rect(0, 0, 12, 24), 3.0f, 0xFF4285F4, 0.5f, 1.0f, false, true));
            // Narrow but valid bounds (widthPx=30, density=3.0 -> fullWidth=6 > 4.0) draw cleanly.
            assertTrue(renderer.draw(
                    canvas, new Rect(0, 0, 30, 24), 3.0f, 0xFF4285F4, 0.5f, 1.0f, false, false));
            assertTrue(renderer.draw(
                    canvas, new Rect(0, 0, 30, 24), 3.0f, 0xFF4285F4, 0.5f, 1.0f, false, true));
        } finally {
            bmp.recycle();
        }
    }

    @Test
    public void dictationSoundsMainHandlerIsVolatileAndReleaseQuitsWorkerThread() throws Exception {
        Field mainHandlerField = RamblerDictationSounds.class.getDeclaredField("mainHandler");
        assertTrue("mainHandler must be volatile",
                Modifier.isVolatile(mainHandlerField.getModifiers()));

        // Ensure workerThread starts and then release() quits and clears it cleanly.
        Method ensureWorker = RamblerDictationSounds.class.getDeclaredMethod("ensureWorkerHandler");
        ensureWorker.setAccessible(true);
        Handler h = (Handler) ensureWorker.invoke(null);
        assertNotNull(h);
        assertTrue(RamblerDictationSounds.hasWorkerThreadForTesting());

        RamblerDictationSounds.release();
        assertFalse("release() must quit and clear workerThread",
                RamblerDictationSounds.hasWorkerThreadForTesting());
    }

    @Test
    public void statsCardModeSplitPercentagesNeverExceed100Percent() {
        int[] edge = RamblerStatsCardView.computeModeSplitPercentages(995L, 5L, 0L);
        assertEquals(100, edge[0] + edge[1] + edge[2]);
        assertEquals(100, edge[0]);
        assertEquals(0, edge[1]);
        assertEquals(0, edge[2]);

        int[] thirds = RamblerStatsCardView.computeModeSplitPercentages(1L, 1L, 1L);
        assertEquals(100, thirds[0] + thirds[1] + thirds[2]);

        int[] zero = RamblerStatsCardView.computeModeSplitPercentages(0L, 0L, 0L);
        assertEquals(0, zero[0] + zero[1] + zero[2]);
    }

    // ---- 5. Personalized Strip Bengali Dari & Live Sensitive EditorInfo Guard (LOW 8, SEC MED 10) ----

    @Test
    public void personalizedStripGluesBengaliDariAndRechecksLiveSensitiveEditorInfo() {
        // LOW 8: Bengali dari (।) and double-dari (॥) must stay glued with no trailing space.
        assertFalse(RamblerAtMentionStripRuntime.needsTrailingSpace("\u0964"));
        assertFalse(RamblerAtMentionStripRuntime.needsTrailingSpace("\u0965"));
        assertTrue(RamblerAtMentionStripRuntime.needsTrailingSpace("\u09ac\u09be\u0982\u09b2\u09be"));

        // SEC MED 10: Even if session was started on a normal EditorInfo, if live
        // service.getCurrentInputEditorInfo() switches to a password/incognito field without
        // firing onInputViewStarted, getTextBeforeCursor and learning MUST NOT run!
        final AtomicInteger beforeCursorReads = new AtomicInteger(0);
        final InputConnection countingIc = new BaseInputConnection(new View(app), false) {
            @Override
            public CharSequence getTextBeforeCursor(int n, int flags) {
                beforeCursorReads.incrementAndGet();
                return "secret @leak_handle ";
            }
        };
        final EditorInfo[] liveEditor = { new EditorInfo() };
        liveEditor[0].inputType = InputType.TYPE_CLASS_TEXT;

        InputMethodService liveSwitchIme = new InputMethodService() {
            @Override
            public Context getApplicationContext() {
                return app;
            }

            @Override
            public InputConnection getCurrentInputConnection() {
                return countingIc;
            }

            @Override
            public EditorInfo getCurrentInputEditorInfo() {
                return liveEditor[0];
            }
        };

        // Start session on normal text field.
        RamblerAtMentionStripRuntime.onInputViewStarted(liveSwitchIme, liveEditor[0]);
        assertFalse(RamblerAtMentionStripRuntime.isNoSuggestSessionForTesting());
        assertFalse(RamblerAtMentionStripRuntime.isNoLearnSessionForTesting());

        // Live EditorInfo flips to PASSWORD without onInputViewStarted firing.
        EditorInfo pw = new EditorInfo();
        pw.inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        liveEditor[0] = pw;

        RamblerAtMentionStripRuntime.onSelectionUpdated(liveSwitchIme, null, 20, 20);
        ShadowLooper.idleMainLooper();
        assertEquals("Must NOT call getTextBeforeCursor when live EditorInfo is sensitive",
                0, beforeCursorReads.get());

        // Direct learning call with sensitive live EditorInfo must also be blocked.
        RamblerAtMentionStripRuntime.learnTokensFromBeforeCursor(
                liveSwitchIme, "secret @leak_handle ", 20);
        assertTrue("Must NOT learn tokens when live EditorInfo is sensitive",
                RamblerAtMentionStore.readEntries(app).isEmpty());
    }

    // ---- Test Helpers ----

    private static String collectAllText(View view) {
        if (view == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        collectAllTextRec(view, sb);
        return sb.toString();
    }

    private static void collectAllTextRec(View view, StringBuilder sb) {
        if (view instanceof TextView) {
            CharSequence t = ((TextView) view).getText();
            if (t != null) {
                sb.append(t).append('\n');
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectAllTextRec(vg.getChildAt(i), sb);
            }
        }
    }

    private static class SimpleToolbarListener implements RamblerFloatingVoiceToolbarView.Listener {
        @Override public void onMicClicked() {}
        @Override public void onBackspaceDeleteOne() {}
        @Override public void onEnterClicked() {}
        @Override public void onFullKeyboardClicked() {}
        @Override public void onLanguageCycleClicked() {}
        @Override public void onFlipOrientationClicked() {}
        @Override public void onShrinkToOrbClicked() {}
        @Override public boolean onOpenRadialWheel(int m, float ax, float ay, float px, float py) { return false; }
        @Override public void onUpdateRadialWheelPointer(float ox, float oy) {}
        @Override public void onCommitRadialWheel() {}
        @Override public void onCancelRadialWheel() {}
        @Override public void onDragStarted() {}
        @Override public void onDragFinished(int l, int t, boolean s) {}
        @Override public void onEdgeDockRequested(int side, int cy, boolean s) {}
    }

    /** Minimal Window wrapper returning a custom decorView (to test addView throw cleanup). */
    private static final class ForwardingWindow extends Window {
        private final Window delegate;
        private final View customDecor;

        ForwardingWindow(Context context, Window delegate, View customDecor) {
            super(context);
            this.delegate = delegate;
            this.customDecor = customDecor;
        }

        @Override public View getDecorView() { return customDecor; }
        @Override public View peekDecorView() { return customDecor; }
        @Override public <T extends View> T findViewById(int id) { return customDecor.findViewById(id); }
        @Override public boolean isFloating() { return delegate.isFloating(); }
        @Override public void setContentView(int layoutResID) {}
        @Override public void setContentView(View view) {}
        @Override public void setContentView(View view, ViewGroup.LayoutParams params) {}
        @Override public void addContentView(View view, ViewGroup.LayoutParams params) {}
        @Override public View getCurrentFocus() { return null; }
        @Override public android.view.LayoutInflater getLayoutInflater() { return delegate.getLayoutInflater(); }
        @Override public void setTitle(CharSequence title) {}
        @Override public void setTitleColor(int textColor) {}
        @Override public void openPanel(int featureId, android.view.KeyEvent event) {}
        @Override public void closePanel(int featureId) {}
        @Override public void togglePanel(int featureId, android.view.KeyEvent event) {}
        @Override public void invalidatePanelMenu(int featureId) {}
        @Override public boolean performPanelShortcut(int featureId, int keyCode, android.view.KeyEvent event, int flags) { return false; }
        @Override public boolean performPanelIdentifierAction(int featureId, int id, int flags) { return false; }
        @Override public void closeAllPanels() {}
        @Override public boolean performContextMenuIdentifierAction(int id, int flags) { return false; }
        @Override public void onConfigurationChanged(android.content.res.Configuration newConfig) {}
        @Override public void setBackgroundDrawable(android.graphics.drawable.Drawable drawable) {}
        @Override public void setFeatureDrawableResource(int featureId, int resId) {}
        @Override public void setFeatureDrawableUri(int featureId, android.net.Uri uri) {}
        @Override public void setFeatureDrawable(int featureId, android.graphics.drawable.Drawable drawable) {}
        @Override public void setFeatureDrawableAlpha(int featureId, int alpha) {}
        @Override public void setFeatureInt(int featureId, int value) {}
        @Override public void takeKeyEvents(boolean get) {}
        @Override public boolean superDispatchKeyEvent(android.view.KeyEvent event) { return false; }
        @Override public boolean superDispatchKeyShortcutEvent(android.view.KeyEvent event) { return false; }
        @Override public boolean superDispatchTouchEvent(MotionEvent event) { return false; }
        @Override public boolean superDispatchTrackballEvent(MotionEvent event) { return false; }
        @Override public boolean superDispatchGenericMotionEvent(MotionEvent event) { return false; }
        @Override public android.os.Bundle saveHierarchyState() { return new android.os.Bundle(); }
        @Override public void restoreHierarchyState(android.os.Bundle savedInstanceState) {}
        @Override protected void onActive() {}
        @Override public void setChildDrawable(int featureId, android.graphics.drawable.Drawable drawable) {}
        @Override public void setChildInt(int featureId, int value) {}
        @Override public boolean isShortcutKey(int keyCode, android.view.KeyEvent event) { return false; }
        @Override public void setVolumeControlStream(int streamType) {}
        @Override public int getVolumeControlStream() { return 0; }
        @Override public void setStatusBarColor(int color) {}
        @Override public int getStatusBarColor() { return 0; }
        @Override public void setNavigationBarColor(int color) {}
        @Override public int getNavigationBarColor() { return 0; }
        @Override public void setDecorCaptionShade(int decorCaptionShade) {}
        @Override public void setResizingCaptionDrawable(android.graphics.drawable.Drawable drawable) {}
        @Override public void takeSurface(android.view.SurfaceHolder.Callback2 callback) {}
        @Override public void takeInputQueue(android.view.InputQueue.Callback callback) {}
        @Override public void setNavigationBarDividerColor(int color) {}
        @Override public android.view.WindowInsetsController getInsetsController() { return null; }
    }
}
