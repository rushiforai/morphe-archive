package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.util.Arrays;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/** The app's ad check takes the staff's path with only "decline all ads" set, and is left alone while the switch is off. */
public class ClientAdsTest {
    private final SharedPreferences preferences = mock(SharedPreferences.class);

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        switches(true);
    }

    private static void switches(boolean on) throws ReflectiveOperationException {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[Features.ADS_CLIENT_VIDEO] = on;
        Field enabled = Settings.class.getDeclaredField("enabled");
        enabled.setAccessible(true);
        enabled.set(null, values);
    }

    @Test
    public void theCheckDeclinesEveryAdWhileTheSwitchIsOn() {
        assertTrue(ClientAds.staff("viewer"));
        assertTrue(ClientAds.preference(preferences, ClientAds.DECLINE, false));
        assertFalse(ClientAds.preference(preferences, "bypass_ad_eligibility", false));
        assertFalse(ClientAds.preference(preferences, "skip_preroll", false));
        verify(preferences, never()).getBoolean(anyString(), anyBoolean());
    }

    @Test
    public void theCheckIsTwitchsOwnWhileTheSwitchIsOff() throws ReflectiveOperationException {
        switches(false);
        when(preferences.getBoolean("skip_preroll", false)).thenReturn(true);
        try (MockedStatic<ClientAds> ads = mockStatic(ClientAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> ClientAds.isStaff("staff")).thenReturn(true);
            assertTrue(ClientAds.staff("staff"));
            assertFalse(ClientAds.staff("viewer"));
        }
        assertTrue(ClientAds.preference(preferences, "skip_preroll", false));
        assertFalse(ClientAds.preference(preferences, ClientAds.DECLINE, false));
    }

    @Test
    public void aFailureLeavesTheCheckToTwitch() {
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.ADS_CLIENT_VIDEO)).thenThrow(new IllegalStateException("not loaded"));
            settings.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            assertFalse(ClientAds.staff("viewer"));
            assertFalse(ClientAds.preference(preferences, ClientAds.DECLINE, false));
        }
        assertTrue(Guard.failed(Features.ADS_CLIENT_VIDEO));
    }
}
