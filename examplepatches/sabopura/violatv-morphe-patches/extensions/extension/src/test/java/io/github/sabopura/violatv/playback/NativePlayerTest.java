package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * The route decision with the switch on, off, and after a failure. On the JVM the bridge is empty,
 * so "the decision for a channel that is not live" reads as null here.
 */
public class NativePlayerTest {
    private static final Object REACT_NATIVE = "Route";

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(Features.DEFAULT_ON.clone());
    }

    private static void switches(boolean[] values) throws ReflectiveOperationException {
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    @Test
    public void onEveryChannelGetsTheAndroidPlayersDecision() {
        assertNull(NativePlayer.route(REACT_NATIVE));
    }

    @Test
    public void offTwitchsDecisionStands() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PLAYBACK_NATIVE_PLAYER] = false;
        switches(values);
        assertSame(REACT_NATIVE, NativePlayer.route(REACT_NATIVE));
    }

    @Test
    public void aFailureKeepsTwitchsDecisionAndStopsTheFeature() throws ReflectiveOperationException {
        // A switch table that ends before this feature makes reading its switch throw; self-repair,
        // read while the failure is handled, is still in the table.
        assertTrue(Features.CORE_SELF_REPAIR < Features.PLAYBACK_NATIVE_PLAYER);
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PLAYBACK_NATIVE_PLAYER));
        assertSame(REACT_NATIVE, NativePlayer.route(REACT_NATIVE));
        switches(Features.DEFAULT_ON.clone());
        assertTrue(Guard.failed(Features.PLAYBACK_NATIVE_PLAYER));
        assertSame(REACT_NATIVE, NativePlayer.route(REACT_NATIVE));
    }
}
