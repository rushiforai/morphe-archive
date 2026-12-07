/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.videoplayer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.pm.PackageInfo;
import android.text.InputType;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.settings.Setting.SliderConfig;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class VideoDelayDialogButtonTest {
    private SliderConfig config;

    @Before
    public void setUp() throws ReflectiveOperationException {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);

        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, app);

        config = Settings.VIDEO_DELAY.sliderConfig;
    }

    @Test
    public void sliderCoversNegativeToPositiveInSingleSteps() {
        assertEquals(-5000, (int) config.min());
        assertEquals(5000, (int) config.max());

        assertEquals(400, VideoDelayDialogButton.delayToProgress(config, 5000));
        assertEquals(0, VideoDelayDialogButton.delayToProgress(config, -5000));
        assertEquals(200, VideoDelayDialogButton.delayToProgress(config, 0));
        assertEquals(190, VideoDelayDialogButton.delayToProgress(config, -250));
        assertEquals(-5000, VideoDelayDialogButton.progressToDelay(config, 0));
        assertEquals(0, VideoDelayDialogButton.progressToDelay(config, 200));
        assertEquals(-250, VideoDelayDialogButton.progressToDelay(config, 190));
        assertEquals(5000, VideoDelayDialogButton.progressToDelay(config, 400));
    }

    @Test
    public void everyPositionOfTheSliderRoundTripsToItself() {
        for (int progress = 0; progress <= 400; progress++) {
            int delay = VideoDelayDialogButton.progressToDelay(config, progress);
            assertEquals(progress, VideoDelayDialogButton.delayToProgress(config, delay));
        }
    }

    @Test
    public void typedValuesAreClampedAtBothEndsOfTheRange() {
        assertEquals(-5000, VideoDelayDialogButton.clampToConfig(config, -5001));
        assertEquals(-5000, VideoDelayDialogButton.clampToConfig(config, Integer.MIN_VALUE));
        assertEquals(5000, VideoDelayDialogButton.clampToConfig(config, 5001));
        assertEquals(5000, VideoDelayDialogButton.clampToConfig(config, Integer.MAX_VALUE));
        assertEquals(-1, VideoDelayDialogButton.clampToConfig(config, -1));
        assertEquals(0, VideoDelayDialogButton.clampToConfig(config, 0));
        assertEquals(-5000, VideoDelayDialogButton.clampToConfig(config, -5000));
    }

    @Test
    public void numberFieldAcceptsAMinusSignButNoDecimals() {
        int type = VideoDelayDialogButton.inputType();

        assertEquals(InputType.TYPE_CLASS_NUMBER, type & InputType.TYPE_MASK_CLASS);
        assertTrue((type & InputType.TYPE_NUMBER_FLAG_SIGNED) != 0);
        assertEquals(0, type & InputType.TYPE_NUMBER_FLAG_DECIMAL);
    }

    @Test
    public void numberFieldFitsTheLowerEndWithItsMinusSign() {
        assertEquals(5, VideoDelayDialogButton.maxInputLength(config));
        assertTrue("-5000".length() <= VideoDelayDialogButton.maxInputLength(config));

        assertEquals(4, VideoDelayDialogButton.maxInputLength(new SliderConfig(0, 5000, 25, "ms")));
        assertEquals(5, VideoDelayDialogButton.maxInputLength(new SliderConfig(-500, 10000, 25, "ms")));
    }
}
