package app.hushmessenger.extension;

import android.app.Dialog;
import android.graphics.Color;
import android.os.Looper;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.TextView;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;
import static org.junit.Assert.*;

/**
 * HushGram's gradient titles on the empty search, a sheet and the restart screen, each in its own look's stops, since
 * the other look's stops read at about 1:1 on its page. The bar's names are plain since the 2026-12-28 redesign.
 */
@RunWith(RobolectricTestRunner.class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-xhdpi")
public class SettingsGradientTitlesTest {
    private static final int WIDTH = 411, HEIGHT = 914;

    @Before public void reset() {
        CrashGuard.resetForTests();
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        // The animation clock can stand where an earlier test ran it to; one read outside a frame brings it back to now.
        AnimationUtils.currentAnimationTimeMillis();
    }

    @After public void closeDialog() {
        Dialog dialog = ShadowDialog.getLatestDialog();
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
    }

    @Test public void theEmptySearchWearsItsLooksStopsAndTheBarsNamesArePlain() {
        for (boolean light : new boolean[] {false, true}) {
            look(light);
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = screen.get().getWindow().getDecorView();
                assertArrayEquals(name(light), stops(light), ShimmerTitle.stopsOf(root.findViewWithTag("empty_title")));
                for (String tag : new String[] {SettingsHeader.NAME, "page_name", "search_title"})
                    assertNull(name(light) + " " + tag, ShimmerTitle.stopsOf(root.findViewWithTag(tag)));
            }
        }
    }

    @Test public void aSheetsTitleWearsItsLooksStops() {
        for (boolean light : new boolean[] {false, true}) {
            look(light);
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                screen.get().getWindow().getDecorView().findViewWithTag("auto_reply_edit").performClick();
                Dialog dialog = ShadowDialog.getLatestDialog();
                assertTrue(dialog.isShowing());
                TextView title = dialog.getWindow().getDecorView().findViewWithTag("dialog_title");
                assertArrayEquals(name(light), stops(light), ShimmerTitle.stopsOf(title));
                dialog.dismiss();
            }
        }
    }

    @Test public void theRestartScreensTitlesWearTheirLooksStops() {
        for (boolean light : new boolean[] {false, true}) {
            look(light);
            try (var screen = Robolectric.buildActivity(RestartActivity.class).setup()) {
                View pane = screen.get().findViewById(android.R.id.content).findViewWithTag("restart_page");
                for (String tag : new String[] {"restart_brand", "restart_status"})
                    assertArrayEquals(name(light) + " " + tag, stops(light), ShimmerTitle.stopsOf(pane.findViewWithTag(tag)));
            }
        }
    }

    /** The bar's words change to Search settings, in the title color like every name in the bar. */
    @Test public void searchSettingsInTheBarIsPlainTitleText() {
        for (boolean light : new boolean[] {false, true}) {
            look(light);
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = lay(screen.get().getWindow().getDecorView());
                EditText search = root.findViewWithTag("find_control");
                search.setText("Stickers");
                lay(root);
                TextView title = root.findViewWithTag("search_title");
                assertTrue(title.isShown());
                assertEquals(new SettingsText(screen.get()).get("search_settings"), title.getText().toString());
                assertNull(ShimmerTitle.stopsOf(title));
                assertEquals(new SettingsUi(screen.get(), light).text, title.getCurrentTextColor());
            }
        }
    }

    @Test public void aTitleWithNoGradientHasNoStops() {
        assertNull(ShimmerTitle.stopsOf(new TextView(RuntimeEnvironment.getApplication())));
    }

    @Test public void theStopsHandedOutAreACopy() {
        TextView title = new TextView(RuntimeEnvironment.getApplication());
        ShimmerTitle.wear(title, false);
        ShimmerTitle.stopsOf(title)[0] = Color.BLACK;
        assertArrayEquals(ShimmerTitle.DARK, ShimmerTitle.stopsOf(title));
    }

    private static void look(boolean light) {
        Settings.preferences.edit().clear().putBoolean("light", light).commit();
    }

    private static int[] stops(boolean light) { return light ? ShimmerTitle.LIGHT : ShimmerTitle.DARK; }

    private static String name(boolean light) { return light ? "light" : "dark"; }

    private static View lay(View root) {
        float density = root.getResources().getDisplayMetrics().density;
        int width = Math.round(WIDTH * density), height = Math.round(HEIGHT * density);
        for (int pass = 0; pass < 2; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, width, height);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
        return root;
    }
}
