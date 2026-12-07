/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavinhoque33, 2026-12-04.
 */
package app.morphe.extension.youtube.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import android.content.Intent;
import android.content.pm.PackageInfo;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class VideoDelayReceiverTest {
    private final VideoDelayReceiver receiver = new VideoDelayReceiver();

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

        Settings.VIDEO_DELAY.save(0);
    }

    @After
    public void tearDown() {
        Settings.VIDEO_DELAY.save(0);
    }

    @Test
    public void negativeDelayOfAnyExtraTypeIsSaved() {
        send(new Intent(VideoDelayReceiver.ACTION_SET_VIDEO_DELAY).putExtra(VideoDelayReceiver.EXTRA_DELAY_MS, -250));
        assertEquals(-250, Settings.VIDEO_DELAY.get().intValue());

        send(delayIntent("-4975"));
        assertEquals(-4975, Settings.VIDEO_DELAY.get().intValue());

        send(new Intent(VideoDelayReceiver.ACTION_SET_VIDEO_DELAY).putExtra(VideoDelayReceiver.EXTRA_DELAY_MS, -75L));
        assertEquals(-75, Settings.VIDEO_DELAY.get().intValue());
    }

    @Test
    public void textWithSurroundingSpacesAndPlusSignIsAccepted() {
        send(delayIntent("  -250 "));
        assertEquals(-250, Settings.VIDEO_DELAY.get().intValue());

        send(delayIntent("+300"));
        assertEquals(300, Settings.VIDEO_DELAY.get().intValue());
    }

    @Test
    public void valuesOutsideTheRangeAreSavedAtTheNearestEnd() {
        send(delayIntent("-9999"));
        assertEquals(-5000, Settings.VIDEO_DELAY.get().intValue());

        send(delayIntent("9999"));
        assertEquals(5000, Settings.VIDEO_DELAY.get().intValue());
    }

    @Test
    public void valuesTooLargeForAnIntAreSavedAtTheNearestEnd() {
        send(delayIntent("-99999999999"));
        assertEquals(-5000, Settings.VIDEO_DELAY.get().intValue());

        send(delayIntent("99999999999"));
        assertEquals(5000, Settings.VIDEO_DELAY.get().intValue());
    }

    @Test
    public void zeroResetsAnExistingNegativeDelay() {
        Settings.VIDEO_DELAY.save(-1200);

        send(delayIntent("0"));

        assertEquals(0, Settings.VIDEO_DELAY.get().intValue());
    }

    @Test
    public void broadcastsThatAreNotAWholeNumberKeepTheDelay() {
        Settings.VIDEO_DELAY.save(-300);

        for (String invalid : new String[]{"", "-", "abc", "250.5", "--250", "2 50", "\u2212250"}) {
            send(delayIntent(invalid));
            assertEquals("Delay after " + invalid, -300, Settings.VIDEO_DELAY.get().intValue());
        }
    }

    @Test
    public void broadcastsWithoutTheDelayOrWithAnotherActionKeepTheDelay() {
        Settings.VIDEO_DELAY.save(-300);

        send(new Intent(VideoDelayReceiver.ACTION_SET_VIDEO_DELAY));
        assertEquals(-300, Settings.VIDEO_DELAY.get().intValue());

        send(new Intent("app.morphe.extension.youtube.OTHER").putExtra(VideoDelayReceiver.EXTRA_DELAY_MS, "100"));
        assertEquals(-300, Settings.VIDEO_DELAY.get().intValue());
    }

    @Test
    public void parseKeepsTheSignAndStopsAtTheSliderEnds() {
        assertEquals(-5000, VideoDelayReceiver.parseDelayMs("-5000"));
        assertEquals(5000, VideoDelayReceiver.parseDelayMs(5000));
        assertEquals(-5000, VideoDelayReceiver.parseDelayMs(Long.MIN_VALUE));
        assertEquals(5000, VideoDelayReceiver.parseDelayMs(Long.MAX_VALUE));
        assertThrows(NumberFormatException.class, () -> VideoDelayReceiver.parseDelayMs("9223372036854775808"));
    }

    private void send(Intent intent) {
        receiver.onReceive(RuntimeEnvironment.getApplication(), intent);
    }

    private static Intent delayIntent(String delay) {
        return new Intent(VideoDelayReceiver.ACTION_SET_VIDEO_DELAY).putExtra(VideoDelayReceiver.EXTRA_DELAY_MS, delay);
    }
}
