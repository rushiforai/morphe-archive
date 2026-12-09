package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.view.inputmethod.EditorInfo;

import dev.abotmaker.ramblerenhancements.RamblerTextPipeline;
import dev.abotmaker.ramblerenhancements.RamblerWaveformRuntime;
import dev.zioyre.ramblercustomendpoint.audio.PcmSource;
import dev.zioyre.ramblercustomendpoint.bridge.RamblerEnhancementsBridge;
import dev.zioyre.ramblercustomendpoint.session.DictationSession;
import dev.zioyre.ramblercustomendpoint.testing.FakeGboard;
import dev.zioyre.ramblercustomendpoint.testing.FakePcmSource;
import dev.zioyre.ramblercustomendpoint.testing.MockGateway;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;

/** Exercises the smali hook entry points exactly as Gboard would call them. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class RuntimeHookTest {
    private Application app;
    private final AtomicInteger micsOpened = new AtomicInteger();
    private volatile boolean permission = true;
    private final java.util.List<String> clipboard = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final java.util.List<Boolean> screenOn = new java.util.concurrent.CopyOnWriteArrayList<>();

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        CustomEndpointRuntime.resetForTesting();
        RamblerEnhancementsBridge.setClassLoaderForTesting(null);
        RamblerTextPipeline.lastPcn = null;
        CustomEndpointRuntime.setEnvironmentForTesting(new CustomEndpointRuntime.Environment() {
            @Override
            public PcmSource newPcmSource() {
                micsOpened.incrementAndGet();
                return new FakePcmSource(9, 0, true, 10);
            }

            @Override
            public Executor callbackExecutor() {
                return Runnable::run;
            }

            @Override
            public boolean hasRecordAudioPermission(Context context) {
                return permission;
            }
        });
        CustomEndpointRuntime.setRetryDelaysForTesting(new long[] {50, 50, 50});
        CustomEndpointRuntime.setClipboardForTesting(text -> clipboard.add(text));
        CustomEndpointRuntime.setKeepScreenOnObserverForTesting(screenOn::add);
    }

    @After
    public void tearDown() {
        CustomEndpointRuntime.resetForTesting();
        CustomEndpointRuntime.setEnvironmentForTesting(null);
        CustomEndpointSettings.prefs(app).edit().clear().commit();
    }

    /** The controller clears the active session only after onFinal + the terminal state ran. */
    private static void awaitSessionEnded() throws InterruptedException {
        long deadline = System.currentTimeMillis() + 8000;
        while (CustomEndpointRuntime.activeSessionForTesting() != null
                && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertNull("session should have ended", CustomEndpointRuntime.activeSessionForTesting());
    }

    private void enable(String url) {
        CustomEndpointSettings.Snapshot d = CustomEndpointSettings.Snapshot.defaults();
        CustomEndpointSettings.write(app, new CustomEndpointSettings.Snapshot(true, url, "", d.mode,
                d.language, true, true, 0, "", true, false, true, false, true, true));
    }

    private static EditorInfo field(String pkg, int id) {
        EditorInfo info = new EditorInfo();
        info.packageName = pkg;
        info.fieldId = id;
        info.inputType = android.text.InputType.TYPE_CLASS_TEXT;
        return info;
    }

    @Test
    public void disabledByDefaultReturnsFalseSoStockRamblerRunsUntouched() {
        FakeGboard.Agentic ext = new FakeGboard.Agentic(app, new FakeGboard.Pcn("", ""));
        CustomEndpointRuntime.onActivate(ext, field("com.example", 1));
        assertFalse(CustomEndpointRuntime.interceptTrigger(ext));
        assertNull(CustomEndpointRuntime.activeSessionForTesting());
        assertEquals("no microphone opened", 0, micsOpened.get());
    }

    @Test
    public void enabledWithInvalidUrlConsumesTapButNeverFallsBackToGoogle() {
        enable("http//not-a-url");
        FakeGboard.Agentic ext = new FakeGboard.Agentic(app, new FakeGboard.Pcn("", ""));
        assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
        assertNull(CustomEndpointRuntime.activeSessionForTesting());
        assertEquals(0, micsOpened.get());
    }

    @Test
    public void missingMicPermissionConsumesTapWithoutRecording() {
        enable("ws://127.0.0.1:9");
        permission = false;
        assertTrue(CustomEndpointRuntime.interceptTrigger(new FakeGboard.Agentic(app, null)));
        assertEquals(0, micsOpened.get());
    }

    @Test
    public void stockRamblerSessionInProgressIsLeftToGoogle() {
        enable("ws://127.0.0.1:9");
        FakeGboard.Agentic ext = new FakeGboard.Agentic(app, new FakeGboard.Pcn("", ""));
        ext.c.state = FakeGboard.UiState.LISTENING;
        assertFalse(CustomEndpointRuntime.interceptTrigger(ext));
        assertEquals(0, micsOpened.get());
    }

    @Test
    public void hooksNeverThrowOnGarbageInput() {
        CustomEndpointRuntime.onActivate(null, null);
        CustomEndpointRuntime.onActivate(new Object(), null);
        CustomEndpointRuntime.onDeactivate(null);
        assertFalse(CustomEndpointRuntime.interceptTrigger(null));
        assertFalse(CustomEndpointRuntime.interceptTrigger(new Object()));
        assertFalse(CustomEndpointPreferenceLauncher.maybeLaunch(null));
        assertFalse(CustomEndpointPreferenceLauncher.maybeLaunch(new Object()));
    }

    @Test
    public void micTapStartsSecondTapStopsAndFinalIsCommittedThroughGboardWrapperAndRePipeline()
            throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        try (MockGateway gw = new MockGateway(b)) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("Hello", "");
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            CustomEndpointRuntime.onActivate(ext, field("com.example.chat", 7));

            assertTrue("tap 1 handled by custom endpoint", CustomEndpointRuntime.interceptTrigger(ext));
            DictationSession session = CustomEndpointRuntime.activeSessionForTesting();
            assertNotNull(session);
            dev.zioyre.ramblercustomendpoint.session.SessionController controller =
                    CustomEndpointRuntime.activeControllerForTesting();
            assertNotNull(controller);
            long deadline = System.currentTimeMillis() + 5000;
            while (controller.lastPreview().isEmpty() && System.currentTimeMillis() < deadline) {
                Thread.sleep(10);
            }
            // Streaming partials preview inside the pill without touching setComposingText()
            // (avoids WebView / Chrome composing-span duplication).
            assertFalse(controller.lastPreview().isEmpty());
            assertTrue("partials must not write composing text into the editor",
                    pcn.composingHistory.isEmpty());
            assertTrue("tap 2 stops", CustomEndpointRuntime.interceptTrigger(ext));
            awaitSessionEnded();
            assertEquals(DictationSession.State.FINISHED, session.state());
            // RE pipeline (test double) stripped the trailing period; pcn received a single commit.
            assertEquals("Hello I was thinking we should ship it tomorrow", pcn.fullText());
            assertEquals("", pcn.composing);
            assertSame(pcn, RamblerTextPipeline.lastPcn);
            assertEquals("I was thinking we should ship it tomorrow.", RamblerTextPipeline.lastRaw);

            // Privacy defaults reached the wire: no app context, append-only, no surrounding text.
            JSONObject start = new JSONObject(gw.receivedText.get(0));
            JSONObject ctx = start.getJSONObject("context");
            assertTrue(ctx.isNull("app_context"));
            assertTrue(ctx.getBoolean("append_only"));
            assertEquals("", ctx.getJSONObject("surrounding_text").getString("before_cursor"));
            assertNull(CustomEndpointRuntime.activeSessionForTesting());
        }
    }

    @Test
    public void reTextPipelineIsSkippedWhenNotInstalled() throws Exception {
        RamblerEnhancementsBridge.setClassLoaderForTesting(new ClassLoader(getClass().getClassLoader()) {
            @Override
            protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
                if (name.startsWith("dev.abotmaker.")) {
                    throw new ClassNotFoundException(name);
                }
                return super.loadClass(name, resolve);
            }
        });
        assertFalse(RamblerEnhancementsBridge.isInstalled());
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            DictationSession s = CustomEndpointRuntime.activeSessionForTesting();
            Thread.sleep(300);
            CustomEndpointRuntime.interceptTrigger(ext);
            awaitSessionEnded();
            assertEquals(DictationSession.State.FINISHED, s.state());
            assertEquals("I was thinking we should ship it tomorrow.", pcn.fullText());
            assertNull(RamblerTextPipeline.lastPcn);
        } finally {
            RamblerEnhancementsBridge.setClassLoaderForTesting(null);
        }
    }

    private static void await(String what, java.util.function.BooleanSupplier cond)
            throws InterruptedException {
        long deadline = System.currentTimeMillis() + 8000;
        while (!cond.getAsBoolean() && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
        assertTrue("timed out waiting for " + what, cond.getAsBoolean());
    }

    private static void awaitListening() throws InterruptedException {
        await("LISTENING", () -> {
            DictationSession s = CustomEndpointRuntime.activeSessionForTesting();
            return s != null && s.state() == DictationSession.State.LISTENING;
        });
    }

    @Test
    public void tapWhileProcessingIsANoOpAndTheDictationStillCommits() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.processingDelayMs = 600; // stays PROCESSING long enough for the extra tap
        try (MockGateway gw = new MockGateway(b)) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            DictationSession s = CustomEndpointRuntime.activeSessionForTesting();
            awaitListening();
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext)); // stop
            assertEquals(DictationSession.State.PROCESSING, s.state());
            // e.g. the user taps "stop" right after silence auto-stop already stopped.
            assertTrue("tap is consumed", CustomEndpointRuntime.interceptTrigger(ext));
            assertEquals("tap while processing must not cancel",
                    DictationSession.State.PROCESSING, s.state());
            assertSame(s, CustomEndpointRuntime.activeSessionForTesting());
            awaitSessionEnded();
            assertEquals(DictationSession.State.FINISHED, s.state());
            assertFalse(gw.events.contains("cancel"));
            assertEquals("I was thinking we should ship it tomorrow", pcn.fullText());
        }
    }

    @Test
    public void closingTheKeyboardWhileListeningStopsAndTranscribesIntoTheClipboard() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            CustomEndpointRuntime.onActivate(ext, field("com.a", 1));
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            DictationSession s = CustomEndpointRuntime.activeSessionForTesting();
            awaitListening();
            CustomEndpointRuntime.onDeactivate(ext);
            assertEquals("deactivate stops (finish + transcribe), never cancels",
                    DictationSession.State.PROCESSING, s.state());
            awaitSessionEnded();
            assertEquals(DictationSession.State.FINISHED, s.state());
            assertTrue(gw.events.contains("stop"));
            assertFalse(gw.events.contains("cancel"));
            // The field is gone: the text is not written anywhere, it is on the clipboard.
            assertEquals("", pcn.fullText());
            assertEquals(java.util.Arrays.asList("I was thinking we should ship it tomorrow"), clipboard);
        }
    }

    @Test
    public void keyboardReopenedOnTheSameFieldBeforeTheFinalStillCommits() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.processingDelayMs = 300;
        try (MockGateway gw = new MockGateway(b)) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("Hi", "");
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            CustomEndpointRuntime.onActivate(ext, field("com.a", 1));
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitListening();
            CustomEndpointRuntime.onDeactivate(ext);
            CustomEndpointRuntime.onActivate(ext, field("com.a", 1));
            awaitSessionEnded();
            assertEquals("Hi I was thinking we should ship it tomorrow", pcn.fullText());
            assertTrue(clipboard.isEmpty());
        }
    }

    @Test
    public void switchingFieldsWhileListeningStopsAndCopiesTheFinalToTheClipboard() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.processingDelayMs = 300;
        try (MockGateway gw = new MockGateway(b)) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            CustomEndpointRuntime.onActivate(ext, field("com.a", 1));
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            DictationSession s1 = CustomEndpointRuntime.activeSessionForTesting();
            awaitListening();
            CustomEndpointRuntime.onActivate(ext, field("com.b", 2));
            assertEquals(DictationSession.State.PROCESSING, s1.state());
            // While processing, another field change lets it finish.
            CustomEndpointRuntime.onActivate(ext, field("com.c", 3));
            assertEquals(DictationSession.State.PROCESSING, s1.state());
            awaitSessionEnded();
            assertEquals(DictationSession.State.FINISHED, s1.state());
            assertEquals("never written into a different field", "", pcn.fullText());
            assertEquals(1, clipboard.size());
            assertEquals("I was thinking we should ship it tomorrow", clipboard.get(0));
        }
    }

    @Test
    public void realClipboardReceivesTheTextWhenNoEditorIsReachable() throws Exception {
        CustomEndpointRuntime.setClipboardForTesting(null);
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, null); // no editor at all
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitListening();
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitSessionEnded();
            android.content.ClipboardManager cm = (android.content.ClipboardManager)
                    app.getSystemService(Context.CLIPBOARD_SERVICE);
            assertNotNull(cm.getPrimaryClip());
            assertEquals("I was thinking we should ship it tomorrow",
                    cm.getPrimaryClip().getItemAt(0).getText().toString());
        }
    }

    @Test
    public void screenIsKeptOnOnlyWhileTheSessionRuns() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, new FakeGboard.Pcn("", ""));
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            assertEquals(java.util.Arrays.asList(true), screenOn);
            awaitListening();
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitSessionEnded();
            assertEquals("cleared on FINISHED", java.util.Arrays.asList(true, false), screenOn);

            // Cancel path clears it too.
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            DictationSession s = CustomEndpointRuntime.activeSessionForTesting();
            s.cancel();
            awaitSessionEnded();
            assertEquals(java.util.Arrays.asList(true, false, true, false), screenOn);
        }
    }

    @Test
    public void keepScreenOnFlagIsSetAndClearedOnTheImeWindow() {
        android.view.Window w = new android.app.Dialog(app).getWindow();
        assertNotNull(w);
        TestIme ime = new TestIme(w);
        CustomEndpointRuntime.onImeCreated(ime);
        CustomEndpointRuntime.setKeepScreenOn(ime, true);
        int flag = android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON;
        assertTrue((w.getAttributes().flags & flag) != 0);
        CustomEndpointRuntime.setKeepScreenOn(null, false);
        assertEquals(0, w.getAttributes().flags & flag);
        // Never throws without an IME window.
        CustomEndpointRuntime.setKeepScreenOn(app, true);
        CustomEndpointRuntime.setKeepScreenOn(null, false);
    }

    /** InputMethodService stand-in whose {@code getWindow()} returns a dialog with a real Window. */
    public static final class TestIme extends android.inputmethodservice.InputMethodService {
        private final android.app.Dialog dialog;

        TestIme(android.view.Window window) {
            dialog = new android.app.Dialog(RuntimeEnvironment.getApplication()) {
                @Override
                public android.view.Window getWindow() {
                    return window;
                }
            };
        }

        @Override
        public android.app.Dialog getWindow() {
            return dialog;
        }
    }

    @Test
    public void finalCommitReacquiresTheEditorInsteadOfUsingTheOneFromTapTime() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.processingDelayMs = 200;
        try (MockGateway gw = new MockGateway(b)) {
            enable(gw.wsUrl());
            FakeGboard.Pcn atTap = new FakeGboard.Pcn("Old", "");
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, atTap);
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitListening();
            FakeGboard.Pcn rebound = new FakeGboard.Pcn("New.", "");
            ext.pcn = rebound; // Gboard rebinds its InputConnection wrapper mid-dictation.
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitSessionEnded();
            assertEquals("Old", atTap.fullText());
            assertEquals("spacing re-read at commit time",
                    "New. I was thinking we should ship it tomorrow", rebound.fullText());
        }
    }

    @Test
    public void composingWordIsFinishedBeforeTheSnapshotAndBeforeCommit() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("Hello ", "");
            pcn.composing = "wor"; // underlined word the user was typing
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            assertEquals("finished at tap time", "", pcn.composing);
            assertEquals("Hello wor", pcn.before.toString());
            awaitListening();
            pcn.composing = "ld"; // composing again before the final arrives
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitSessionEnded();
            assertEquals("Hello world I was thinking we should ship it tomorrow", pcn.fullText());
        }
    }

    private void enableWith(String url, boolean appendOnly, boolean editSelection) {
        CustomEndpointSettings.Snapshot d = CustomEndpointSettings.Snapshot.defaults();
        CustomEndpointSettings.write(app, new CustomEndpointSettings.Snapshot(true, url, "", d.mode,
                d.language, true, true, 0, "", true, false, appendOnly, false, true, true, false,
                "Custom cleanup prompt.", editSelection));
    }

    @Test
    public void selectedTextIsVoiceEditedAndReplacesTheSelection() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enableWith(gw.wsUrl(), true, true);
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("Hello ", " there");
            pcn.selected = "wrold";
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            CustomEndpointRuntime.onActivate(ext, field("com.example", 1));
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            assertTrue(CustomEndpointRuntime.activeControllerForTesting().isSelectionEdit());
            awaitListening();
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitSessionEnded();
            JSONObject ctx = new JSONObject(gw.receivedText.get(0)).getJSONObject("context");
            JSONObject st = ctx.getJSONObject("surrounding_text");
            assertEquals("wrold", st.getString("selected_text"));
            assertEquals("append-only keeps the cursor context empty", "", st.getString("before_cursor"));
            assertEquals("", st.getString("after_cursor"));
            assertTrue(ctx.getBoolean("append_only"));
            assertEquals("Custom cleanup prompt.", ctx.getString("system_prompt"));
            // commitText replaced the selection (no smart spacing for a replacement).
            assertEquals("", pcn.selected);
            assertEquals("Hello I was thinking we should ship it tomorrow there", pcn.fullText());
        }
    }

    @Test
    public void changedSelectionIsNotClobberedTheEditGoesToTheClipboard() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.processingDelayMs = 200;
        try (MockGateway gw = new MockGateway(b)) {
            enableWith(gw.wsUrl(), true, true);
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("Hello ", " there");
            pcn.selected = "wrold";
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitListening();
            pcn.selected = "there"; // user selected something else meanwhile
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitSessionEnded();
            assertEquals("there", pcn.selected);
            assertEquals("Hello  there", pcn.fullText());
            assertEquals(java.util.Arrays.asList("I was thinking we should ship it tomorrow"), clipboard);
        }
    }

    @Test
    public void editFailedLeavesTheSelectionUntouchedAndShowsTheError() throws Exception {
        MockGateway.Behavior b = new MockGateway.Behavior();
        b.errorAfterFrames = 2;
        b.errorCode = "edit_failed";
        b.errorRetryable = false;
        b.closeAfterError = true;
        b.partialEveryFrames = 1;
        java.util.List<String> errors = new java.util.concurrent.CopyOnWriteArrayList<>();
        CustomEndpointRuntime.setBannerForTesting(new dev.zioyre.ramblercustomendpoint.ui.NativeFeedback.ErrorBanner() {
            @Override
            public boolean showError(String text) {
                errors.add(text);
                return true;
            }

            @Override
            public boolean showNotice(String text) {
                return true;
            }

            @Override
            public void hide() {
            }
        });
        try (MockGateway gw = new MockGateway(b)) {
            enableWith(gw.wsUrl(), true, true);
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("Hello ", " there");
            pcn.selected = "wrold";
            FakeGboard.NativeAgentic ext = new FakeGboard.NativeAgentic(app, pcn);
            assertTrue(ext.C());
            DictationSession s = CustomEndpointRuntime.activeSessionForTesting();
            awaitSessionEnded();
            assertEquals(DictationSession.State.FAILED, s.state());
            assertEquals("no retry for edit_failed", 0, s.retriesUsed());
            assertEquals("wrold", pcn.selected);
            assertEquals("Hello  there", pcn.fullText());
            assertTrue("the spoken instruction is not put on the clipboard", clipboard.isEmpty());
            assertEquals(1, errors.size());
            assertTrue(errors.get(0), errors.get(0).contains("STT backend crashed"));
        }
    }

    @Test
    public void selectionIsNotSentWhenTheSettingIsOffOrTheFieldIsSensitive() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enableWith(gw.wsUrl(), true, false);
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            pcn.selected = "secret";
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            assertFalse(CustomEndpointRuntime.activeControllerForTesting().isSelectionEdit());
            CustomEndpointRuntime.activeSessionForTesting().cancel();
            awaitSessionEnded();

            enableWith(gw.wsUrl(), false, true);
            EditorInfo pw = field("com.bank", 9);
            pw.inputType = android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD;
            CustomEndpointRuntime.onActivate(ext, pw);
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            assertFalse(CustomEndpointRuntime.activeControllerForTesting().isSelectionEdit());
            awaitListening();
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            awaitSessionEnded();
            await("start frames", () -> gw.starts.size() >= 1);
            for (JSONObject start : gw.starts) {
                assertEquals("", start.getJSONObject("context").getJSONObject("surrounding_text")
                        .getString("selected_text"));
            }
        }
    }

    @Test
    public void preferenceLauncherOnlyHandlesItsOwnAction() {
        CustomEndpointPreferenceLauncher.clearForTesting();
        FakePreference ours = new FakePreference(app, new Intent(CustomEndpointPreferenceLauncher.ACTION_OPEN_SETTINGS));
        assertTrue(CustomEndpointPreferenceLauncher.maybeLaunch(ours));
        Intent started = Shadows.shadowOf(app).getNextStartedActivity();
        assertEquals(app.getPackageName(), started.getComponent().getPackageName());
        assertEquals(CustomEndpointSettingsActivity.class.getName(), started.getComponent().getClassName());
        assertTrue((started.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);

        FakePreference re = new FakePreference(app, new Intent("dev.abotmaker.ramblerenhancements.OPEN_SETTINGS"));
        assertFalse("Rambler Enhancements rows fall through to their own hook", CustomEndpointPreferenceLauncher.maybeLaunch(re));
        assertFalse(CustomEndpointPreferenceLauncher.maybeLaunch(new FakePreference(app, null)));
        assertNull(Shadows.shadowOf(app).getNextStartedActivity());
    }

    /** androidx.preference.Preference stand-in with 18.5.4 field names (j = Context, s = Intent). */
    public static class FakePreference {
        public final Context j;
        public Intent s;

        FakePreference(Context context, Intent intent) {
            this.j = context;
            this.s = intent;
        }
    }
}
