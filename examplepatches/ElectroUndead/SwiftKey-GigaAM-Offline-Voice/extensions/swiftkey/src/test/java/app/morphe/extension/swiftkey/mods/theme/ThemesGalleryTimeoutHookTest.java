package app.morphe.extension.swiftkey.mods.theme;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;

public class ThemesGalleryTimeoutHookTest {

    public static final class FakeCall {
        final AtomicInteger cancelCount = new AtomicInteger();

        @SuppressWarnings("unused")
        public void cancel() {
            cancelCount.incrementAndGet();
        }
    }

    @Test
    public void armAndDisarmNullAreSafeNoOps() {
        ThemesGalleryTimeoutHook.arm(null);
        ThemesGalleryTimeoutHook.disarm(null);
    }

    @Test
    public void armFollowedImmediatelyByDisarmDoesNotCancelCall() {
        FakeCall call = new FakeCall();
        ThemesGalleryTimeoutHook.arm(call);
        ThemesGalleryTimeoutHook.disarm(call);
        assertEquals(0, call.cancelCount.get());
    }

    @Test
    public void disarmUnarmedCallIsSafeNoOp() {
        FakeCall call = new FakeCall();
        ThemesGalleryTimeoutHook.disarm(call);
        assertEquals(0, call.cancelCount.get());
    }
}
