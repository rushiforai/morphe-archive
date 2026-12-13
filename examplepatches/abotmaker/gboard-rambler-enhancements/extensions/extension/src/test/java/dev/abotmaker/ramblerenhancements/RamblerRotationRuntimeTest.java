package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Looper;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

import java.time.Duration;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public class RamblerRotationRuntimeTest {
    private final TestHost host = new TestHost();
    private Context context;
    private EditorInfo editor;
    private ClipboardManager clipboard;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        editor = new EditorInfo();
        editor.packageName = "example.editor";
        editor.inputType = InputType.TYPE_CLASS_TEXT;
        editor.fieldId = 123;
        clipboard = context.getSystemService(ClipboardManager.class);
        clipboard.clearPrimaryClip();
    }

    @After
    public void tearDown() {
        RamblerRotationRuntime.onAbort(host);
    }

    @Test
    public void rotationDefaultsOnAndBackupPreservesExplicitOptOut() throws Exception {
        assertTrue(RamblerEnhancementsSettings.readSurviveScreenRotation(context));
        assertFalse(RamblerEnhancementsSettings.readRescueDetachedTranscript(context));
        assertEquals(2500, RamblerRotationRuntime.extendDelay(host, context, editor, 250));
        RamblerRotationRuntime.onAbort(host);

        assertTrue(RamblerEnhancementsSettings.writeSurviveScreenRotation(context, false));
        assertTrue(RamblerEnhancementsSettings.writeRescueDetachedTranscript(context, true));
        String backup = RamblerBackupManager.exportJson(context);
        enable(false);

        assertTrue(RamblerBackupManager.importJson(context, backup).success);
        assertFalse(RamblerEnhancementsSettings.readSurviveScreenRotation(context));
        assertTrue(RamblerEnhancementsSettings.readRescueDetachedTranscript(context));
        assertEquals(250, RamblerRotationRuntime.extendDelay(host, context, editor, 250));
    }

    @Test
    public void rotationRejectsDummyEditorAndDeliversFinalToReattachedField() {
        enable(true);
        assertEquals(2500, RamblerRotationRuntime.extendDelay(host, context, editor, 250));
        assertTrue(RamblerRotationRuntime.ignoreSystemStop(host));
        assertTrue(RamblerRotationRuntime.beforeAttach(host, new EditorInfo()));
        assertTrue(RamblerRotationRuntime.onVoiceText(host, "during rotation", null, ""));
        assertFalse(RamblerRotationRuntime.beforeAttach(host, editor));

        RamblerRotationRuntime.afterAttach(host, editor);

        assertEquals("during rotation", host.delivered);
        assertFalse(RamblerRotationRuntime.ignoreSystemStop(host));
        assertFalse(clipboard.hasPrimaryClip());
        assertEquals(0, host.finishes);
    }

    @Test
    public void detachTimeoutStopsGracefullyAndSavesOnlyFinalText() {
        enable(true);
        RamblerRotationRuntime.extendDelay(host, context, editor, 250);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(2400));
        assertEquals(100, RamblerRotationRuntime.extendDelay(host, context, editor, 250));
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100));
        assertFalse(RamblerRotationRuntime.ignoreSystemStop(host));
        assertTrue(RamblerRotationRuntime.deferFinish(host, true));
        assertEquals(1, host.stops);
        assertEquals(0, host.finishes);

        assertTrue(RamblerRotationRuntime.onVoiceText(host, new Object(), null, ""));
        assertFalse(clipboard.hasPrimaryClip());
        assertTrue(RamblerRotationRuntime.onVoiceText(host, "final transcript", null, ""));
        assertEquals("final transcript", clipboard.getPrimaryClip().getItemAt(0).getText().toString());
        assertTrue(clipboard.getPrimaryClipDescription().getExtras()
                .getBoolean(ClipDescription.EXTRA_IS_SENSITIVE));
        assertEquals(1, host.finishes);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(6));
        assertEquals(1, host.finishes);
    }

    @Test
    public void explicitAbortClearsGraceAndPreventsLateClipboardRescue() {
        enable(true);
        RamblerRotationRuntime.extendDelay(host, context, editor, 250);
        RamblerRotationRuntime.deferFinish(host, true);
        assertTrue(RamblerRotationRuntime.onAbort(host));
        assertFalse(RamblerRotationRuntime.onVoiceText(host, "discarded", null, ""));
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(6));
        assertFalse(clipboard.hasPrimaryClip());
        assertEquals(1, host.finishes);
    }

    @Test
    public void switchingEditorsFinishesBeforeAttachingAndRespectsClipboardPreference() {
        enable(false);
        RamblerRotationRuntime.extendDelay(host, context, editor, 250);
        RamblerRotationRuntime.onVoiceText(host, "for the original editor", null, "");
        editor.packageName = "different.app";

        assertFalse(RamblerRotationRuntime.beforeAttach(host, editor));
        RamblerRotationRuntime.afterAttach(host, editor);
        assertEquals(1, host.finishes);
        assertEquals(null, host.delivered);
        assertFalse(clipboard.hasPrimaryClip());
    }

    @Test
    public void finishesWhenTheRecognizerNeverReturnsAFinalResult() {
        enable(true);
        RamblerRotationRuntime.extendDelay(host, context, editor, 250);
        RamblerRotationRuntime.deferFinish(host, true);
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(5));

        assertEquals(1, host.stops);
        assertEquals(1, host.finishes);
        assertFalse(clipboard.hasPrimaryClip());
    }

    private void enable(boolean rescue) {
        RamblerEnhancementsSettings.writeSurviveScreenRotation(context, true);
        RamblerEnhancementsSettings.writeRescueDetachedTranscript(context, rescue);
    }

    private static final class TestHost implements RamblerRotationRuntime.Host {
        private enum State { LISTENING }

        int stops;
        int finishes;
        Object delivered;

        @Override public Enum<?> ramblerRotationUiState() { return State.LISTENING; }
        @Override public boolean ramblerRotationStop() { stops++; return true; }
        @Override public void ramblerRotationFinish(boolean delayed) { finishes++; }
        @Override public String ramblerRotationText(Object result) {
            return result instanceof String text ? text : null;
        }
        @Override public void ramblerRotationDeliver(Object result, Object mode, String extra) {
            delivered = result;
        }
    }
}
