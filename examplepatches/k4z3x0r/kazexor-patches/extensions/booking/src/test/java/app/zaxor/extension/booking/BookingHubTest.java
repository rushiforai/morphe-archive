// Copyright (C) 2026 KazeXor contributors
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.extension.booking;

import android.app.Activity;
import android.app.Application;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.ViewGroup;
import android.widget.SeekBar;
import app.zaxor.aurora.AuroraControlHub;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public class BookingHubTest {
    private static AuroraControlHub.Feature row(BookingPatchFeature item) {
        return new AuroraControlHub.Feature(item.name(), item.title(), item.detail(), item);
    }

    @Test public void selectedControlsPersistAndPauseWithoutLosingTheEntry() {
        Application app = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = app.getSharedPreferences("booking_x0r", 0);
        prefs.edit().putInt("card_limit", 7).apply();
        BookingHooks.install(app);
        BookingHooks.install(app);
        try (org.robolectric.android.controller.ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            BookingHooks.Host host = new BookingHooks.Host(activity);
            assertFalse(host.isEnabled(row(BookingPatchFeature.FLOAT)));
            assertFalse(host.matches(row(BookingPatchFeature.STAY), "property"));
            assertFalse(host.setEnabled(row(BookingPatchFeature.STAY), true, null));
            BookingHooks.datesApplied();
            BookingHooks.motionApplied();
            BookingHooks.spacingApplied();
            BookingHooks.cardsApplied();
            BookingHooks.attractionApplied();
            BookingHooks.flightApplied();
            BookingHooks.loadingApplied();
            assertEquals(1, host.sections().size());
            assertTrue(host.matches(row(BookingPatchFeature.STAY), "chỗ nghỉ"));
            assertNull(host.details(row(BookingPatchFeature.RECENT), null, null));
            host.setAllEnabled(true);
            assertEquals(254, prefs.getInt("enabled", 0));
            assertTrue(BookingHooks.reduceMotion());
            assertTrue(BookingHooks.spaceStay());
            assertTrue(BookingHooks.spaceRental());
            assertEquals(7, BookingHooks.cardCount(10));
            ViewGroup details = (ViewGroup) host.details(row(BookingPatchFeature.RECENT), null, null);
            SeekBar slider = (SeekBar) details.getChildAt(0);
            assertEquals(1, slider.getMin());
            assertEquals(9, slider.getMax());
            assertEquals(7, slider.getProgress());
            Uri uri = Uri.parse("https://www.booking.com/hotel/vn/a.html?age=5&lang=vi");
            assertEquals("https://www.booking.com/hotel/vn/a.html?lang=vi", BookingHooks.property(uri).toString());
            assertNull(BookingHooks.property(null));
            assertTrue(host.setEnabled(row(BookingPatchFeature.FLOAT), true, null));
            assertNotNull(activity.getWindow().getDecorView().findViewWithTag("booking.x0r.pill"));
            host.setPaused(true, null);
            assertTrue(prefs.getBoolean("paused", false));
            assertTrue(host.isEnabled(row(BookingPatchFeature.FLOAT)));
            assertSame(uri, BookingHooks.property(uri));
            assertFalse(BookingHooks.reduceMotion());
            assertFalse(BookingHooks.spaceStay());
            assertFalse(BookingHooks.spaceRental());
            assertFalse(host.setEnabled(row(BookingPatchFeature.RECENT), false, null));
            host.setPaused(false, null);
            assertEquals(7, BookingHooks.cardCount(10));
            host.setAllEnabled(false);
            assertEquals(1, prefs.getInt("enabled", 0));
            assertTrue(host.setEnabled(row(BookingPatchFeature.FLOAT), false, null));
            assertNull(activity.getWindow().getDecorView().findViewWithTag("booking.x0r.pill"));
        }
    }
}
