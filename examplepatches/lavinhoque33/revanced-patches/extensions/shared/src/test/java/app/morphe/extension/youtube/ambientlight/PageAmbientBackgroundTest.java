/*
 * Copyright (C) 2027 lavin33.
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2027-01-01.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.ambientlight;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;
import org.robolectric.util.ReflectionHelpers.ClassParameter;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class PageAmbientBackgroundTest {
    private static final String YOU = "FElibrary";
    private static final String CHANNEL = "UCSLrpBAzr-ROVGHQ5EmxnUg";
    private static final String[] OTHER_PAGES = {
            "FEwhat_to_watch", "FEsubscriptions", "FEhistory", "VLLL", "VLPLrEnWoR732-BHrPp_Pm8_VleD68f9s14-",
            "UCshort", "", null,
    };

    @Before
    public void setUp() {
        var application = RuntimeEnvironment.getApplication();
        PackageInfo packageInfo = new PackageInfo();
        packageInfo.packageName = application.getPackageName();
        packageInfo.versionName = "21.45.90";
        packageInfo.applicationInfo = application.getApplicationInfo();
        Shadows.shadowOf(application.getPackageManager()).installPackage(packageInfo);

        Utils.setContext(application);
        Settings.DISABLE_YOU_TAB_AMBIENT.save(false);
        Settings.DISABLE_CHANNEL_PAGE_AMBIENT.save(false);
    }

    @After
    public void tearDown() {
        Settings.DISABLE_YOU_TAB_AMBIENT.resetToDefault();
        Settings.DISABLE_CHANNEL_PAGE_AMBIENT.resetToDefault();
    }

    /** The kind of page the Interface ambient colors glow takes the page for. */
    private static String interfaceGlowPage(String browseId) {
        Object page = ReflectionHelpers.callStaticMethod(PageAmbientColors.class, "pageOf",
                ClassParameter.from(String.class, browseId));
        return page.toString();
    }

    @Test
    public void everyPageKeepsItsBackgroundByDefault() {
        assertFalse(PageAmbientBackground.isPlainPage(YOU));
        assertFalse(PageAmbientBackground.isPlainPage(CHANNEL));
    }

    @Test
    public void youTabOptOutLeavesChannelAndOtherPagesAlone() {
        Settings.DISABLE_YOU_TAB_AMBIENT.save(true);

        assertTrue(PageAmbientBackground.isPlainPage(YOU));
        assertFalse(PageAmbientBackground.isPlainPage(CHANNEL));
        for (String page : OTHER_PAGES) {
            assertFalse(page, PageAmbientBackground.isPlainPage(page));
        }
    }

    @Test
    public void channelOptOutLeavesYouTabAndOtherPagesAlone() {
        Settings.DISABLE_CHANNEL_PAGE_AMBIENT.save(true);

        assertTrue(PageAmbientBackground.isPlainPage(CHANNEL));
        assertFalse(PageAmbientBackground.isPlainPage(YOU));
        for (String page : OTHER_PAGES) {
            assertFalse(page, PageAmbientBackground.isPlainPage(page));
        }
    }

    @Test
    public void pageDrawnAgainUnderAnotherPageIsStillDecidedByItsOwnId() {
        Settings.DISABLE_CHANNEL_PAGE_AMBIENT.save(true);

        // A playlist opened from the channel draws, then the channel below draws again, then the playlist.
        assertFalse(PageAmbientBackground.isPlainPage("VLLL"));
        assertTrue(PageAmbientBackground.isPlainPage(CHANNEL));
        assertFalse(PageAmbientBackground.isPlainPage("VLLL"));
    }

    @Test
    public void channelOptOutAlsoStopsInterfaceGlowOfChannelPagesOnly() {
        assertEquals("CHANNEL", interfaceGlowPage(CHANNEL));

        Settings.DISABLE_CHANNEL_PAGE_AMBIENT.save(true);

        assertEquals("NONE", interfaceGlowPage(CHANNEL));
        assertEquals("FEED", interfaceGlowPage("FEwhat_to_watch"));
        assertEquals("FEED", interfaceGlowPage("FEsubscriptions"));
    }
}
