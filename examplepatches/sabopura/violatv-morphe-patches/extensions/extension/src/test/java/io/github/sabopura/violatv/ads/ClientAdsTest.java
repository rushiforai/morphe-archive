package io.github.sabopura.violatv.ads;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
        assertTrue(ClientAds.staff("check", "viewer"));
        assertTrue(ClientAds.preference("check", preferences, ClientAds.DECLINE, false));
        assertFalse(ClientAds.preference("check", preferences, "bypass_ad_eligibility", false));
        assertFalse(ClientAds.preference("check", preferences, "skip_preroll", false));
        verify(preferences, never()).getBoolean(anyString(), anyBoolean());
    }

    @Test
    public void theCheckIsTwitchsOwnWhileTheSwitchIsOff() throws ReflectiveOperationException {
        switches(false);
        when(preferences.getBoolean("skip_preroll", false)).thenReturn(true);
        try (MockedStatic<ClientAds> ads = mockStatic(ClientAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> ClientAds.isStaff("staff")).thenReturn(true);
            assertTrue(ClientAds.staff("check", "staff"));
            assertFalse(ClientAds.staff("check", "viewer"));
        }
        assertTrue(ClientAds.preference("check", preferences, "skip_preroll", false));
        assertFalse(ClientAds.preference("check", preferences, ClientAds.DECLINE, false));
    }

    /**
     * Each check answers for the ad request it holds: a request for a channel the viewer supports gets Twitch's own
     * check, though another player's request for another channel came after it (QA 1.1.0, Q4-1).
     */
    @Test
    public void anAdRequestForAChannelYouSupportGetsTwitchsOwnCheck() {
        SupportTest.support("channel_a");
        List<Object> tracked = new ArrayList<>();
        Object supported = SupportTest.noteRequest("channel_a", SupportTest.Mode.LIVE, tracked);
        Object other = SupportTest.noteRequest("channel_b", SupportTest.Mode.LIVE, tracked);
        try (MockedStatic<ClientAds> ads = mockStatic(ClientAds.class, CALLS_REAL_METHODS)) {
            ads.when(() -> ClientAds.requestOf("supported check")).thenReturn(supported);
            ads.when(() -> ClientAds.requestOf("other check")).thenReturn(other);
            assertFalse(ClientAds.staff("supported check", "viewer"));
            assertFalse(ClientAds.preference("supported check", preferences, ClientAds.DECLINE, false));
            verify(preferences).getBoolean(ClientAds.DECLINE, false);
            assertTrue(ClientAds.staff("other check", "viewer"));
            assertTrue(ClientAds.preference("other check", preferences, ClientAds.DECLINE, false));
        }
        assertTrue("a check whose request isn't known declines", ClientAds.staff("check", "viewer"));
        assertNull(ClientAds.requestOf("check"));
        io.github.sabopura.violatv.core.Switches.list(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS);
    }

    @Test
    public void aFailureLeavesTheCheckToTwitch() {
        try (MockedStatic<Settings> settings = mockStatic(Settings.class)) {
            settings.when(() -> Settings.enabled(Features.ADS_CLIENT_VIDEO)).thenThrow(new IllegalStateException("not loaded"));
            settings.when(() -> Settings.enabled(Features.CORE_SELF_REPAIR)).thenReturn(true);
            assertFalse(ClientAds.staff("check", "viewer"));
            assertFalse(ClientAds.preference("check", preferences, ClientAds.DECLINE, false));
        }
        assertTrue(Guard.failed(Features.ADS_CLIENT_VIDEO));
    }
}
