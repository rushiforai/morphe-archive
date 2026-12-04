package app.morphed.extension.twitch.patches;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** A crash goes into the debug log, then on to Android as before. */
public class DebugLogCrashTest {
    @Test
    public void theCrashLineHasTheThreadTheErrorAndItsCause() {
        Throwable error = new IllegalStateException("codec gone", new java.io.IOException("pipe closed"));
        String line = DebugLog.crashLine(new Thread("SongDecoder"), error);
        assertTrue(line, line.startsWith("The app crashed on thread SongDecoder: java.lang.IllegalStateException: codec gone"));
        assertTrue("the stack", line.contains("at app.morphed.extension.twitch.patches.DebugLogCrashTest"));
        assertTrue("the cause", line.contains("Caused by: java.io.IOException: pipe closed"));
    }

    @Test
    public void theCrashIsHandedOnToTheHandlerBefore() {
        Thread[] seenThread = new Thread[1];
        Throwable[] seenError = new Throwable[1];
        Thread.UncaughtExceptionHandler handler = DebugLog.crashHandler((thread, error) -> {
            seenThread[0] = thread;
            seenError[0] = error;
        });
        Thread thread = new Thread("main");
        Throwable error = new RuntimeException("boom");
        handler.uncaughtException(thread, error); // (no log open: only handed on)
        assertSame(thread, seenThread[0]);
        assertSame(error, seenError[0]);
    }

    @Test
    public void withNoHandlerBeforeNothingBreaks() {
        DebugLog.crashHandler(null).uncaughtException(new Thread("main"), new RuntimeException("boom"));
    }
}
