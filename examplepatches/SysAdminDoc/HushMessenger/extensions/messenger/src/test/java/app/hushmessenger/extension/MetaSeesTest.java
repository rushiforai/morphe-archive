package app.hushmessenger.extension;

import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import java.util.HashSet;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** #345: the red ! and "Meta can see this." on the switches that change what Messenger tells Meta, and on no others. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class MetaSeesTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    @Test public void everyMarkedKeyIsASwitchSettingsShows() {
        Set<String> switches = new HashSet<>(Settings.SUB_SWITCHES.keySet());
        for (String[] spec : SettingsActivity.CONTROLS) switches.add(spec[0]);
        for (String key : MetaSees.KEYS) assertTrue(key, switches.contains(key));
        // The ones #345 names, each by what it holds back.
        for (String key : new String[] {"hide_read_receipts", Settings.HIDE_DELIVERED, "typing", "appear_offline", "anonymous_stories",
                "mark_read_locally"}) assertTrue(key, MetaSees.marked(key));
        // Changes to what this phone shows stay unmarked.
        for (String key : new String[] {"keep_unsent", "people", "stories", "tab_badges", "custom_font", "message_log", "read_chats_locally"})
            assertFalse(key, MetaSees.marked(key));
    }

    @Test public void aMarkedSwitchHasTheRedBangAndLineOnItsPageAndAnUnmarkedOneHasNeither() {
        for (boolean light : new boolean[] {false, true}) {
            Settings.preferences.edit().clear().putBoolean("light", light).commit();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = screen.get().getWindow().getDecorView();
                SettingsUi ui = new SettingsUi(screen.get(), light);
                int red = light ? ui.error : RiskNotice.DARK_RED;
                root.findViewWithTag("category_privacy").performClick();
                for (String key : new String[] {"hide_read_receipts", "appear_offline", "anonymous_stories", Settings.HIDE_DELIVERED}) {
                    String look = (light ? "light " : "dark ") + key;
                    TextView line = root.findViewWithTag("meta_sees_" + key);
                    Drawable bang = line.getCompoundDrawablesRelative()[0];
                    assertTrue(look + ": the ! leads the line", bang instanceof RiskNotice.Bang);
                    assertEquals(look, red, ((RiskNotice.Bang) bang).color());
                    assertEquals(look + ": as tall as the letters", Math.round(line.getTextSize()), bang.getBounds().height());
                    assertTrue(look, line.isShown());
                    assertEquals("Meta can see this.", line.getText().toString());
                    assertEquals(look, red, line.getCurrentTextColor());
                    assertTrue(look + ": read on the card", contrast(red, ui.card) >= 4.5);
                    String spoken = ((Switch) root.findViewWithTag(key)).getContentDescription().toString();
                    assertTrue(look + ": " + spoken, spoken.contains("Meta can see this."));
                    assertFalse(look + ": no leading icon on the row", rowBackgroundHasLayers(root, key));
                }
                for (String key : new String[] {"keep_unsent", "message_log", "secure_chat"}) {
                    assertNull(key, root.findViewWithTag("meta_sees_" + key));
                }
            }
        }
    }

    @Test public void theMarksShowInTheLongListAndInSearchToo() {
        OpenSections.all();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue("Long list", root.findViewWithTag("meta_sees_typing").isShown());
            assertTrue(root.findViewWithTag("meta_sees_analytics_uploads").isShown());
            EditText search = root.findViewWithTag("find_control");
            search.setText("typing indicator");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue("Search", root.findViewWithTag("meta_sees_typing").isShown());
            // A search for the line itself lists the marked switches and no others, which is what See them does.
            search.setText("Meta can see this.");
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(root.findViewWithTag("meta_sees_appear_offline").isShown());
            assertTrue(root.findViewWithTag("meta_sees_analytics_uploads").isShown());
            assertFalse(root.findViewWithTag("keep_unsent").isShown());
        }
    }

    @Test public void aSwitchThatCantBeUsedKeepsItsBangAtHalfStrength() {
        SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), false);
        TextView usable = MetaSees.line(ui, "Meta can see this.", true), greyed = MetaSees.line(ui, "Meta can see this.", false);
        assertEquals(RiskNotice.DARK_RED, ((RiskNotice.Bang) usable.getCompoundDrawablesRelative()[0]).color());
        assertEquals(SettingsUi.half(RiskNotice.DARK_RED), ((RiskNotice.Bang) greyed.getCompoundDrawablesRelative()[0]).color());
        assertEquals(SettingsUi.half(RiskNotice.DARK_RED), greyed.getCurrentTextColor());
    }

    /** Whether the switch's row draws anything but its press (an icon at its start was a layer of its background). */
    private static boolean rowBackgroundHasLayers(View root, String key) {
        LinearLayout row = (LinearLayout) root.findViewWithTag(key).getParent();
        // The press is a RippleDrawable, itself a LayerDrawable; the icon's background was a plain one around it.
        return row.getBackground().getClass() == LayerDrawable.class;
    }

    private static double contrast(int a, int b) {
        double one = luminance(a), two = luminance(b);
        return (Math.max(one, two) + 0.05) / (Math.min(one, two) + 0.05);
    }

    private static double luminance(int color) {
        double[] parts = new double[3];
        for (int i = 0; i < 3; i++) {
            double channel = ((color >> (16 - 8 * i)) & 0xff) / 255.0;
            parts[i] = channel <= 0.04045 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
        }
        return 0.2126 * parts[0] + 0.7152 * parts[1] + 0.0722 * parts[2];
    }
}
