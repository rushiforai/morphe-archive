package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.app.Application;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** The features that work from the app's start start once, only when their patch put them in. */
public class AppStartTest {
    private static final String WITH = "{\"twitch\":\"32.2.0\",\"applied\":{\"interface.amoled\":[\"StartsWithApp TwitchApplication.onCreate\"]},\"skipped\":{}}";
    private static final String WITHOUT = "{\"twitch\":\"32.2.0\",\"applied\":{},\"skipped\":{}}";

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    @Test
    public void aFeatureThePatchPutInStartsAndOneItLeftOutDoesNot() {
        Application app = mock(Application.class);
        AppStart.run(app, Patched.parse(WITHOUT));
        verify(app, never()).registerActivityLifecycleCallbacks(any());
        AppStart.run(app, Patched.parse(WITH));
        verify(app).registerActivityLifecycleCallbacks(any());
        assertFalse(Guard.failed(Features.INTERFACE_AMOLED));
    }

    @Test
    public void aStartThatFailsTurnsOnlyItsFeatureOff() {
        Application app = mock(Application.class);
        doThrow(new IllegalStateException("no")).when(app).registerActivityLifecycleCallbacks(any());
        Switches.set(Features.CORE_SELF_REPAIR, true);
        AppStart.run(app, Patched.parse(WITH));
        assertTrue(Guard.failed(Features.INTERFACE_AMOLED));
    }
}
