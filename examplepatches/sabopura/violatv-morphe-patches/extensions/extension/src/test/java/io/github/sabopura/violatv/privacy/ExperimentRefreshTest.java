package io.github.sabopura.violatv.privacy;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** Skipped while on, left to Twitch while off or failed. */
public class ExperimentRefreshTest {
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
    public void onSkips() {
        assertTrue(ExperimentRefresh.stop());
    }

    @Test
    public void offLeavesItToTwitch() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_EXPERIMENT_REFRESH] = false;
        switches(values);
        assertFalse(ExperimentRefresh.stop());
    }

    @Test
    public void aFailureLeavesItToTwitchFromThenOn() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_EXPERIMENT_REFRESH));
        assertFalse(ExperimentRefresh.stop());
        assertTrue(Guard.failed(Features.PRIVACY_EXPERIMENT_REFRESH));
        switches(Features.DEFAULT_ON.clone());
        assertFalse(ExperimentRefresh.stop());
    }
}
