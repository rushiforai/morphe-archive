package app.morphe.extension.newx.updates;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29, manifest = Config.NONE)
public final class AppUpdateConfigTest {
    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        AppUpdateConfig.prefs(context).edit().clear().commit();
    }

    @Test
    public void unpatchedDefaultsAreDisabledAndEmpty() {
        assertFalse(AppUpdateConfig.isPatchEnabled());
        assertEquals("", AppUpdateConfig.getBakedFeedUrl());
        assertFalse(AppUpdateConfig.isDirectFeedConfigured(context));
    }

    @Test
    public void customFeedUrlValidatesHttpsAndOverridesDefault() {
        assertTrue(AppUpdateConfig.setCustomFeedUrl(context, "https://updates.example.com/update.json"));
        assertEquals("https://updates.example.com/update.json", AppUpdateConfig.effectiveFeedUrl(context));
        assertTrue(AppUpdateConfig.isDirectFeedConfigured(context));

        // Non-HTTPS or malformed URLs are rejected without overwriting the saved valid URL.
        assertFalse(AppUpdateConfig.setCustomFeedUrl(context, "http://updates.example.com/update.json"));
        assertFalse(AppUpdateConfig.setCustomFeedUrl(context, "not a url"));
        assertNull(AppUpdateConfig.normalizeOptionalHttpsUrl("ftp://updates.example.com/update.json"));
        assertEquals("https://updates.example.com/update.json", AppUpdateConfig.getCustomFeedUrl(context));

        // Blank clears the override.
        assertTrue(AppUpdateConfig.setCustomFeedUrl(context, "   "));
        assertEquals("", AppUpdateConfig.getCustomFeedUrl(context));
        assertFalse(AppUpdateConfig.isDirectFeedConfigured(context));
    }

    @Test
    public void legacyPikoFeedIsNotInherited() {
        // A patched X install keeps app data, so a feed URL saved by a Piko-derived build in the
        // old piko_newx_updates file must not make X Enhanced offer Piko's release.
        context.getSharedPreferences("piko_newx_updates", Context.MODE_PRIVATE)
                .edit()
                .putString("custom_feed_url", "https://piko.example.com/update.json")
                .putLong("last_check_ms", 42L)
                .commit();

        assertEquals("", AppUpdateConfig.getCustomFeedUrl(context));
        assertEquals("", AppUpdateConfig.effectiveFeedUrl(context));
        assertFalse(AppUpdateConfig.isDirectFeedConfigured(context));
        assertEquals(0L, AppUpdateConfig.getLastCheckMs(context));
        assertEquals(
                "https://api.github.com/repos/mjyoke1111/x-enhanced/releases/latest",
                AppUpdateConfig.GITHUB_LATEST_RELEASE_URL
        );
    }

    @Test
    public void autoCheckPreferenceAndNotificationKeyPersistCleanly() {
        assertTrue(AppUpdateConfig.isAutoCheckEnabled(context));
        AppUpdateConfig.setAutoCheckEnabled(context, false);
        assertFalse(AppUpdateConfig.isAutoCheckEnabled(context));

        // Unpatched build never auto-checks even with auto-check toggled on.
        AppUpdateConfig.setAutoCheckEnabled(context, true);
        assertFalse(AppUpdateConfig.shouldRunAutoCheck(context, System.currentTimeMillis()));

        AppUpdateConfig.setLastCheckMs(context, 123456L);
        assertEquals(123456L, AppUpdateConfig.getLastCheckMs(context));

        assertEquals("", AppUpdateConfig.getLastNotifiedKey(context));
        AppUpdateConfig.setLastNotifiedKey(context, "3.8.0|12.51.0-prod.01");
        assertEquals("3.8.0|12.51.0-prod.01", AppUpdateConfig.getLastNotifiedKey(context));
    }
}
