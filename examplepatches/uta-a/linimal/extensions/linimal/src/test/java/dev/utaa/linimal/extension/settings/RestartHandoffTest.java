package dev.utaa.linimal.extension.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public final class RestartHandoffTest {
    @Test
    public void isolatesOnlyLineApplicationInTheDedicatedRestartProcess() {
        String line = "jp.naver.line.android";
        String application = line + ".LineApplication";
        String restart = line + ":linimal_restart";
        assertEquals("android.app.Application", RestartHandoff.applicationClass(application, restart));
        for (String process : new String[] {line, line + ":remote", line + ":transcoding",
                "other:linimal_restart", restart + "2", null}) {
            assertEquals(application, RestartHandoff.applicationClass(application, process));
        }
        assertEquals("other.App", RestartHandoff.applicationClass("other.App", restart));
        assertNull(RestartHandoff.applicationClass(null, restart));
    }

    @Test
    public void removesOnlyTheCurrentAppOwnedTask() {
        assertTrue(RestartHandoff.isSourceTask(4, 4, "line", "line"));
        assertFalse(RestartHandoff.isSourceTask(4, 5, "line", "line"));
        assertFalse(RestartHandoff.isSourceTask(4, 4, "line", "other"));
        assertFalse(RestartHandoff.isSourceTask(4, 4, "line", null));
        assertFalse(RestartHandoff.isSourceTask(-1, -1, "line", "line"));
    }

    @Test
    public void rejectsLateAndUntrustedRepliesWithoutConfusingFailureWithReady() {
        assertEquals(1, RestartHandoff.validatedReply(RestartHandoff.READY, 123, 123, 99, 100));
        assertEquals(2, RestartHandoff.validatedReply(RestartHandoff.FAILED, 123, 123, 99, 100));
        assertEquals(0, RestartHandoff.validatedReply(3, 123, 123, 99, 100));
        for (int reply : new int[] {RestartHandoff.READY, RestartHandoff.FAILED}) {
            assertEquals(0, RestartHandoff.validatedReply(reply, 234, 123, 99, 100));
            assertEquals(0, RestartHandoff.validatedReply(reply, 123, 123, 100, 100));
            assertEquals(0, RestartHandoff.validatedReply(reply, 123, 123, 101, 100));
        }
    }
}
