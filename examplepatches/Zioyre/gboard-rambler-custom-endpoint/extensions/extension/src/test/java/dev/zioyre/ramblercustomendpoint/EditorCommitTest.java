package dev.zioyre.ramblercustomendpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.inputmethod.InputConnection;

import dev.zioyre.ramblercustomendpoint.session.DictationSession;
import dev.zioyre.ramblercustomendpoint.session.SessionController;
import dev.zioyre.ramblercustomendpoint.text.EditorBridge;
import dev.zioyre.ramblercustomendpoint.ui.DictationFeedback;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/** Commit robustness: wrapper result handling, IC fallback and the clipboard safety net. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, manifest = Config.NONE)
public class EditorCommitTest {
    /** pcn-like wrapper whose commitText ({@code q}) returns a boolean. */
    public static final class BoolPcn {
        public boolean result;
        public final List<String> commits = new ArrayList<>();

        public boolean q(CharSequence text, int cursor) {
            commits.add(text.toString());
            return result;
        }
    }

    /** pcn-like wrapper whose commitText throws (possibly after writing). */
    public static final class ThrowingPcn {
        public int calls;

        public void q(CharSequence text, int cursor) {
            calls++;
            throw new IllegalStateException("Gboard internal failure after write");
        }

        public CharSequence L(int n) {
            return "";
        }

        public CharSequence K(int n) {
            return "";
        }
    }

    /** A standard InputConnection that records commitText calls. */
    private static InputConnection recordingIc(List<String> commits, boolean result) {
        return (InputConnection) Proxy.newProxyInstance(InputConnection.class.getClassLoader(),
                new Class<?>[] {InputConnection.class}, (proxy, method, args) -> {
                    if ("commitText".equals(method.getName())) {
                        commits.add(args[0].toString());
                        return result;
                    }
                    Class<?> rt = method.getReturnType();
                    if (rt == boolean.class) {
                        return false;
                    }
                    if (rt == int.class) {
                        return 0;
                    }
                    return null;
                });
    }

    @After
    public void tearDown() {
        CustomEndpointRuntime.resetForTesting();
    }

    @Test
    public void wrapperReturningFalseFallsBackToTheStandardInputConnection() {
        BoolPcn pcn = new BoolPcn();
        List<String> ic = new ArrayList<>();
        EditorBridge e = EditorBridge.forWrapperAndInputConnection(pcn, recordingIc(ic, true));
        pcn.result = false;
        assertEquals(EditorBridge.CommitResult.COMMITTED, e.commit("hello"));
        assertEquals(1, pcn.commits.size());
        assertEquals("fell back once", 1, ic.size());

        pcn.result = true;
        assertEquals(EditorBridge.CommitResult.COMMITTED, e.commit("again"));
        assertEquals("no fallback when the wrapper succeeded", 1, ic.size());
    }

    @Test
    public void wrapperThatThrowsIsNotRetriedOnTheInputConnection() {
        ThrowingPcn pcn = new ThrowingPcn();
        List<String> ic = new ArrayList<>();
        EditorBridge e = EditorBridge.forWrapperAndInputConnection(pcn, recordingIc(ic, true));
        assertEquals(EditorBridge.CommitResult.UNCERTAIN, e.commit("hello"));
        assertEquals(1, pcn.calls);
        assertTrue("no duplicate through the IC", ic.isEmpty());
    }

    @Test
    public void bothPathsFailingIsAFailure() {
        BoolPcn pcn = new BoolPcn();
        List<String> ic = new ArrayList<>();
        EditorBridge e = EditorBridge.forWrapperAndInputConnection(pcn, recordingIc(ic, false));
        assertEquals(EditorBridge.CommitResult.FAILED, e.commit("x"));
        assertEquals(EditorBridge.CommitResult.FAILED,
                EditorBridge.forInputConnection(recordingIc(ic, false)).commit("y"));
    }

    /** Records what the user sees. */
    static final class RecordingFeedback implements DictationFeedback {
        final List<String> log = new ArrayList<>();

        @Override
        public void connecting() {
            log.add("connecting");
        }

        @Override
        public void listening() {
            log.add("listening");
        }

        @Override
        public void level(int level) {
        }

        @Override
        public void preview(String text) {
        }

        @Override
        public void processing() {
            log.add("processing");
        }

        @Override
        public void finished() {
            log.add("finished");
        }

        @Override
        public void cancelled() {
            log.add("cancelled");
        }

        @Override
        public void notice(String text) {
            log.add("notice:" + text);
        }

        @Override
        public void error(String text) {
            log.add("error:" + text);
        }

        @Override
        public boolean isNative() {
            return true;
        }
    }

    private static CustomEndpointSettings.Snapshot noPipeline() {
        CustomEndpointSettings.Snapshot d = CustomEndpointSettings.Snapshot.defaults();
        return new CustomEndpointSettings.Snapshot(true, "ws://h", "", d.mode, d.language, true, true,
                0, "", false, false, true, false, false, true);
    }

    @Test
    public void failedCommitCopiesToTheClipboardAndShowsAnError() {
        List<String> clip = new ArrayList<>();
        RecordingFeedback fb = new RecordingFeedback();
        SessionController.Target t = new SessionController.Target();
        t.editors = () -> EditorBridge.forWrapper(new ThrowingPcn());
        t.clipboard = text -> clip.add(text);
        SessionController c = new SessionController(noPipeline(), t, fb, null, null);
        c.onFinal(null, "Hello world.", "hello world", "stt_llm");
        c.onStateChanged(null, DictationSession.State.FINISHED);
        assertEquals(java.util.Collections.singletonList("Hello world."), clip);
        assertNull(c.committedText());
        assertEquals("the error stays visible (no 'finished' hides it)",
                java.util.Collections.singletonList("error:" + SessionController.COMMIT_FAILED_ERROR),
                fb.log);
    }

    @Test
    public void noReachableEditorCopiesToTheClipboardWithANotice() {
        List<String> clip = new ArrayList<>();
        RecordingFeedback fb = new RecordingFeedback();
        SessionController.Target t = new SessionController.Target();
        t.editors = () -> null;
        t.clipboard = text -> clip.add(text);
        SessionController c = new SessionController(noPipeline(), t, fb, null, null);
        c.onFinal(null, "Hello.", null, null);
        c.onStateChanged(null, DictationSession.State.FINISHED);
        assertEquals("Hello.", c.clipboardText());
        assertEquals(java.util.Collections.singletonList("notice:" + SessionController.COPIED_NOTICE),
                fb.log);
    }

    @Test
    public void failedSessionCopiesTheBestPartialUnlessItWasAnEditFailure() {
        List<String> clip = new ArrayList<>();
        RecordingFeedback fb = new RecordingFeedback();
        SessionController.Target t = new SessionController.Target();
        t.clipboard = text -> clip.add(text);
        SessionController c = new SessionController(noPipeline(), t, fb, null, null);
        c.onError(null, "timeout", "Gateway did not return a final transcript in time", true);
        assertTrue(clip.isEmpty()); // no session → no partial
        assertEquals("error:Gateway did not return a final transcript in time", fb.log.get(0));
    }
}
