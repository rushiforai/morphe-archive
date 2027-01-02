/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-04.
 */

package app.morphe.extension.youtube.dpi;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.testing.YouTubeTestApp;

/** Application resources that Android gave the system density again, after the custom DPI was applied. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34, qualifiers = "420dpi")
public class DensityPatchTest {
    private Application application;

    @Before
    public void setUp() {
        YouTubeTestApp.install();
        application = RuntimeEnvironment.getApplication();
    }

    @After
    public void tearDown() {
        // The patch keeps the DPI of its initialization for the whole process.
        Settings.CUSTOM_DPI.resetToDefault();
        DensityPatch.init(application);
    }

    @Test
    public void activityCreationRestoresTheApplicationDpi() {
        start(336);
        giveSystemDensity();

        Robolectric.buildActivity(Activity.class).create();

        assertApplicationDensity(336, 2.1f);
    }

    @Test
    public void everyResumeRestoresTheApplicationDpi() {
        start(336);
        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();

        giveSystemDensity();
        controller.pause().resume();
        assertApplicationDensity(336, 2.1f);

        giveSystemDensity();
        controller.pause().resume();
        assertApplicationDensity(336, 2.1f);
    }

    @Test
    public void everyConfigurationChangeRestoresTheActivityDpiBeforeItIsResumed() {
        start(336);
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();

        for (int change = 0; change < 2; change++) {
            giveSystemDensity(activity.getResources());
            giveSystemDensity(activity.getBaseContext().getResources());

            DensityPatch.onActivityConfigurationChanged(activity);

            assertDensity(activity.getResources(), 336, 2.1f);
            assertDensity(activity.getBaseContext().getResources(), 336, 2.1f);
            assertApplicationDensity(336, 2.1f);
        }
    }

    @Test
    public void systemDpiIsKeptWithoutACustomDpi() {
        start(0);

        ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup();
        controller.pause().resume();
        DensityPatch.onActivityConfigurationChanged(controller.get());

        assertDensity(controller.get().getResources(), 420, 2.625f);
        assertApplicationDensity(420, 2.625f);
    }

    private void start(int dpi) {
        Settings.CUSTOM_DPI.save(dpi);
        DensityPatch.init(application);
    }

    private void assertApplicationDensity(int dpi, float density) {
        assertDensity(application.getResources(), dpi, density);
    }

    /** Text has to stay in proportion to the density, by the font scale. */
    private static void assertDensity(Resources resources, int dpi, float density) {
        assertEquals(dpi, resources.getDisplayMetrics().densityDpi);
        assertEquals(density, resources.getDisplayMetrics().density, 0.001f);
        assertEquals(density * resources.getConfiguration().fontScale,
                resources.getDisplayMetrics().scaledDensity, 0.001f);
        assertEquals(dpi, resources.getConfiguration().densityDpi);
    }

    private void giveSystemDensity() {
        giveSystemDensity(application.getResources());
    }

    /** As Android does when it rebuilds resources, here with a larger font. */
    private static void giveSystemDensity(Resources resources) {
        Configuration configuration = new Configuration(resources.getConfiguration());
        configuration.densityDpi = 420;
        configuration.fontScale = 1.3f;
        resources.updateConfiguration(configuration, null);

        assertDensity(resources, 420, 2.625f);
    }
}
