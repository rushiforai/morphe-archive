package dev.jason.gboardpatches.extension.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class GboardWhatsNewSheetTest {
    private Context context;
    private SharedPreferences preferences;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        preferences = context.getSharedPreferences("whats_new_test", Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
        GboardPatchesSettings.setStorage(ignored -> preferences);
    }

    @After
    public void tearDown() {
        GboardPatchesSettings.setStorage(null);
    }

    @Test
    public void onlyShowsForANewerOrUnseenManifestVersion() {
        assertTrue(GboardWhatsNewSheet.shouldShowForVersion(null));
        assertTrue(GboardWhatsNewSheet.shouldShowForVersion("1.0.63"));
        assertFalse(GboardWhatsNewSheet.shouldShowForVersion("1.0.64"));
        assertFalse(GboardWhatsNewSheet.shouldShowForVersion("1.0.65"));
    }

    @Test
    public void releaseHistoryContainsOnlyCurrentAndVerifiedPriorEntries() {
        assertEquals(1, GboardWhatsNewSheet.resolveReleasesToDisplay(null).size());
        assertEquals(1, GboardWhatsNewSheet.resolveReleasesToDisplay("1.0.63").size());
        assertEquals(2, GboardWhatsNewSheet.resolveReleasesToDisplay("1.0.62").size());
        assertEquals(
                "1.0.64",
                GboardWhatsNewSheet.resolveReleasesToDisplay("1.0.62").get(0).version);
        assertEquals(
                "1.0.63",
                GboardWhatsNewSheet.resolveReleasesToDisplay("1.0.62").get(1).version);
    }

    @Test
    public void lastSeenVersionPersistsInSettingsPreferences() {
        assertNull(GboardPatchesSettings.getLastSeenWhatsNewVersion(context));
        assertTrue(GboardPatchesSettings.setLastSeenWhatsNewVersion(context, "1.0.64"));
        assertEquals("1.0.64", GboardPatchesSettings.getLastSeenWhatsNewVersion(context));
    }
}
