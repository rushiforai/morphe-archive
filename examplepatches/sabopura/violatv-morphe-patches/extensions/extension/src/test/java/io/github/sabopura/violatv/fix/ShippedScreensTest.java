package io.github.sabopura.violatv.fix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Switches;

/** On, React Native loads the code in the app without asking the updater; off or failed, the updater is asked once. */
public class ShippedScreensTest {
    private static final String DOWNLOADED = "/data/user/0/tv.twitch.android.app/files/bundle-store/9481540/index.android.bundle";

    @Before
    @After
    public void reset() {
        Switches.reset();
    }

    /** What the host is handed, with the updater answering with a download, and how often the updater was asked. */
    private static String launched(int asked) {
        Object updater = new Object();
        try (MockedStatic<ShippedScreens> screens = mockStatic(ShippedScreens.class, CALLS_REAL_METHODS)) {
            screens.when(() -> ShippedScreens.launch(any())).thenReturn(DOWNLOADED);
            String answer = ShippedScreens.bundle(updater);
            screens.verify(() -> ShippedScreens.launch(updater), asked == 0 ? never() : times(asked));
            return answer;
        }
    }

    @Test
    public void onTheCodeInTheAppIsLoadedWithoutAskingTheUpdater() {
        assertEquals(ShippedScreens.IN_THE_APP, launched(0));
    }

    @Test
    public void onTheDownloadIsSkipped() {
        assertTrue(ShippedScreens.skipUpdate(new Object()));
    }

    @Test
    public void offTheUpdaterPicksOnce() {
        Switches.set(Features.FIX_SHIPPED_SCREENS, false);
        assertEquals(DOWNLOADED, launched(1));
        assertFalse(ShippedScreens.skipUpdate(new Object()));
    }

    @Test
    public void aFailureLeavesEverythingToTwitch() throws ReflectiveOperationException {
        Field enabled = io.github.sabopura.violatv.core.Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, Arrays.copyOf(Features.DEFAULT_ON, Features.FIX_SHIPPED_SCREENS));
        assertEquals(DOWNLOADED, launched(1));
        assertTrue(Guard.failed(Features.FIX_SHIPPED_SCREENS));
        assertFalse(ShippedScreens.skipUpdate(new Object()));
        // The bridge itself is empty on the JVM.
        assertNull(ShippedScreens.bundle(new Object()));
    }
}
