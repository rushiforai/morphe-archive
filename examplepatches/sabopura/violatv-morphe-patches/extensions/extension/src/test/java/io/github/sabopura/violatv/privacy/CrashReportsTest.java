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

/** Crashlytics' "may collect": no while on, its own answer otherwise. */
public class CrashReportsTest {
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
    public void onCrashlyticsMayNotCollect() {
        assertFalse(CrashReports.collect(true));
        assertFalse(CrashReports.collect(false));
    }

    @Test
    public void offCrashlyticsDecides() throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.PRIVACY_CRASH_REPORTS] = false;
        switches(values);
        assertTrue(CrashReports.collect(true));
        assertFalse(CrashReports.collect(false));
    }

    @Test
    public void aFailureLetsCrashlyticsDecide() throws ReflectiveOperationException {
        switches(Arrays.copyOf(Features.DEFAULT_ON, Features.PRIVACY_CRASH_REPORTS));
        assertTrue(CrashReports.collect(true));
        assertTrue(Guard.failed(Features.PRIVACY_CRASH_REPORTS));
    }
}
