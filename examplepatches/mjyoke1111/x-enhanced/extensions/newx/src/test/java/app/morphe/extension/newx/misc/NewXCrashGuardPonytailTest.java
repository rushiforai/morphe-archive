package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Constructor;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;

public class NewXCrashGuardPonytailTest {

    @Test
    public void uncaughtExceptionPreventsInfiniteSelfDelegation() throws Exception {
        Constructor<NewXCrashHandler> ctor = NewXCrashHandler.class.getDeclaredConstructor(
                android.content.Context.class, Thread.UncaughtExceptionHandler.class);
        ctor.setAccessible(true);
        AtomicInteger calls = new AtomicInteger();
        NewXCrashHandler[] ref = new NewXCrashHandler[1];
        ref[0] = ctor.newInstance(null, (Thread.UncaughtExceptionHandler) (t, e) -> {
            if (calls.incrementAndGet() == 1) {
                ref[0].uncaughtException(t, e);
            }
        });
        ref[0].uncaughtException(Thread.currentThread(), new RuntimeException("reenter"));
        assertEquals(2, calls.get());
    }
}
