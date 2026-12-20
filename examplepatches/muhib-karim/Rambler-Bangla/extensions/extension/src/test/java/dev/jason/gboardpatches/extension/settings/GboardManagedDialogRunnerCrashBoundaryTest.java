package dev.jason.gboardpatches.extension.settings;
import org.junit.*;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
public final class GboardManagedDialogRunnerCrashBoundaryTest {
    @Test public void shownCallbackFailureIsReturnedInsteadOfEscaping() {
        RuntimeException expected = new RuntimeException("shown");
        Throwable actual = GboardManagedDialogRunner.run(onDismiss -> true, () -> {
            throw expected;
        }, () -> { });
        assertSame(expected, actual);
    }
    @Test public void asynchronousDismissCallbackFailureDoesNotEscape() {
        AtomicInteger dismissed = new AtomicInteger(); Runnable[] completion = new Runnable[1];
        Throwable result = GboardManagedDialogRunner.run(onDismiss -> {
            completion[0] = onDismiss; return true;
        }, () -> { }, () -> {
            dismissed.incrementAndGet(); throw new RuntimeException("dismissed");
        });
        assertNull(result); completion[0].run(); assertEquals(1, dismissed.get());
    }
}
