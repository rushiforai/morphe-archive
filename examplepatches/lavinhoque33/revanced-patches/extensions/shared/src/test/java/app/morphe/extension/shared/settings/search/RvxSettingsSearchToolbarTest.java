/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavinhoque33, 2026-12-04.
 */

package app.morphe.extension.shared.settings.search;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Color;
import android.view.View;
import android.widget.Button;
import android.widget.Toolbar;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 34})
public class RvxSettingsSearchToolbarTest {
    @Test
    public void idlePillOpensSearchOnlyWhenActivatedAndRestoresShortcutsAfterClosing() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            var toolbar = new Toolbar(controller.get());
            var searches = new AtomicInteger();
            var model = new RvxSettingsSearchToolbar(toolbar, "My RVX settings", "Search My RVX settings",
                    Color.WHITE, null, searches::incrementAndGet);
            var about = toolbar.getMenu().add("About");
            var language = toolbar.getMenu().add("Language");
            var pill = (Button) toolbar.getChildAt(0);
            controller.get().setContentView(toolbar);

            assertEquals("My RVX settings", pill.getText().toString());
            assertFalse(pill.onCheckIsTextEditor());
            assertEquals(0, searches.get());
            pill.performClick();
            assertEquals(1, searches.get());

            model.setSearching(true);
            assertEquals(View.GONE, pill.getVisibility());
            assertFalse(about.isVisible());
            assertFalse(language.isVisible());

            model.setSearching(false);
            assertEquals(View.VISIBLE, pill.getVisibility());
            assertTrue(about.isVisible());
            assertTrue(language.isVisible());
            assertEquals(1, searches.get());
        }
    }
}
