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

    @Test
    public void switchingFieldsOrClosingTheKeyboardCancelsTheMic() throws Exception {
        try (MockGateway gw = new MockGateway(new MockGateway.Behavior())) {
            enable(gw.wsUrl());
            FakeGboard.Pcn pcn = new FakeGboard.Pcn("", "");
            FakeGboard.Agentic ext = new FakeGboard.Agentic(app, pcn);
            CustomEndpointRuntime.onActivate(ext, field("com.a", 1));
            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            DictationSession s1 = CustomEndpointRuntime.activeSessionForTesting();
            CustomEndpointRuntime.onActivate(ext, field("com.b", 2));
            assertEquals(DictationSession.State.CANCELLED, s1.state());

            assertTrue(CustomEndpointRuntime.interceptTrigger(ext));
            DictationSession s2 = CustomEndpointRuntime.activeSessionForTesting();
            assertNotNull(s2);
            CustomEndpointRuntime.onDeactivate(ext);
            assertEquals(DictationSession.State.CANCELLED, s2.state());
            assertEquals("", pcn.fullText());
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
