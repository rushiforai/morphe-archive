package app.hushmessenger.extension;

import android.app.Dialog;
import android.os.Looper;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

/** HushGram's "?" on a category page's switches (item 12): what a switch does sits behind it, in a help sheet. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h914dp-mdpi")
public class SettingsHelpTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    private static ViewGroup labels(View root, String key) {
        return (ViewGroup) ((ViewGroup) root.findViewWithTag(key).getParent()).getChildAt(0);
    }

    private static TextView title(View root, String key) {
        return (TextView) ((ViewGroup) labels(root, key).getChildAt(0)).getChildAt(0);
    }

    private static TextView summary(View root, String key) { return (TextView) labels(root, key).getChildAt(1); }

    private static void idle() { shadowOf(Looper.getMainLooper()).idle(); }

    /** Lays the screen out at the configured 411 by 914 dp, so the title has its width. */
    private static void lay(View root) {
        float density = root.getResources().getDisplayMetrics().density;
        int width = Math.round(411 * density), height = Math.round(914 * density);
        for (int pass = 0; pass < 2; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, width, height);
            idle();
        }
    }

    /** A finger on the "?" at the end of [title]. */
    private static void tapMark(TextView title) {
        lay(title.getRootView());
        float x = DescriptionInfo.markX(title), y = title.getHeight() / 2f;
        long now = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0);
        MotionEvent up = MotionEvent.obtain(now, now + 60, MotionEvent.ACTION_UP, x, y, 0);
        assertTrue("The ? takes the touch", title.dispatchTouchEvent(down));
        title.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
        idle();
    }

    private static String part(Dialog sheet, String tag) { return ((TextView) HelpSheet.part(sheet, tag)).getText().toString(); }

    @Test public void aCategorySwitchShowsItsDescriptionBehindAQuestionMark() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_conversations").performClick();
            idle();
            TextView title = title(root, "event_prompts");
            TextView summary = summary(root, "event_prompts");
            assertTrue(DescriptionInfo.marked(title));
            assertEquals(View.GONE, summary.getVisibility());
            Switch control = root.findViewWithTag("event_prompts");
            assertTrue("TalkBack still reads what it does", control.getContentDescription().toString().contains(summary.getText()));
            tapMark(title);
            Dialog sheet = ShadowDialog.getLatestDialog();
            assertTrue(sheet.isShowing());
            assertEquals(title.getText().toString(), part(sheet, HelpSheet.TITLE));
            assertEquals(summary.getText().toString(), part(sheet, HelpSheet.TEXT));
            assertNull("A behavior has no picture", HelpSheet.part(sheet, Sketches.TAG));
            assertFalse("The ? doesn't flip the switch", control.isChecked());
            assertEquals("Got it", part(sheet, HelpSheet.GOT_IT));
            android.graphics.drawable.GradientDrawable fill = (android.graphics.drawable.GradientDrawable)
                ((android.graphics.drawable.RippleDrawable) HelpSheet.part(sheet, HelpSheet.GOT_IT).getBackground()).getDrawable(0);
            assertEquals("Got it has the dialogs' 12 dp corner, not a pill's", 12f, fill.getCornerRadius(), 0f);
            HelpSheet.part(sheet, HelpSheet.GOT_IT).performClick();
            idle();
            assertFalse(sheet.isShowing());
            ((View) control.getParent()).performClick();
            assertTrue("The rest of the row still flips it", control.isChecked());
        }
    }

    @Test public void theViewSwitchPutsDescriptionsUnderTheNamesAndKeepsThatChoice() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            LinearLayout toggle = root.findViewWithTag("descriptions_toggle");
            assertTrue(toggle.isShown());
            assertEquals("Show descriptions under the names", CategoryRows.title(toggle).getText().toString());
            toggle.performClick();
            assertEquals("Put descriptions behind the ?", CategoryRows.title(toggle).getText().toString());
            assertTrue(RuntimeEnvironment.getApplication().getSharedPreferences(SettingsActivity.SECTIONS_STORE, 0)
                .getBoolean(SettingsActivity.DESCRIPTIONS, false));
            root.findViewWithTag("category_conversations").performClick();
            idle();
            assertFalse(DescriptionInfo.marked(title(root, "event_prompts")));
            assertTrue(summary(root, "event_prompts").isShown());
        }
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_conversations").performClick();
            idle();
            assertTrue("Settings open the way they were left", summary(root, "event_prompts").isShown());
            root.findViewWithTag("category_theme").performClick();
            idle();
            assertTrue("A look setting keeps its ? for the picture", DescriptionInfo.marked(title(root, Settings.AVATAR_SHAPE)));
            assertTrue(summary(root, Settings.AVATAR_SHAPE).isShown());
        }
    }

    @Test public void theAppGroupsPagesKeepTheirDescriptionsInSight() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_appearance").performClick();
            idle();
            assertFalse(DescriptionInfo.marked(title(root, SettingsTheme.FOLLOW_PHONE)));
            assertTrue(summary(root, SettingsTheme.FOLLOW_PHONE).isShown());
            // Light theme has a picture, so it gets a ? for it and keeps its words too.
            assertTrue(DescriptionInfo.marked(title(root, SettingsTheme.LIGHT)));
            assertTrue(summary(root, SettingsTheme.LIGHT).isShown());
        }
    }

    @Test public void aSearchShowsTheDescriptionsItMatches() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            EditText search = root.findViewWithTag("find_control");
            search.setText("event");
            idle();
            assertTrue(summary(root, "event_prompts").isShown());
            assertFalse(DescriptionInfo.marked(title(root, "event_prompts")));
            search.setText("");
            idle();
            root.findViewWithTag("category_conversations").performClick();
            idle();
            assertEquals(View.GONE, summary(root, "event_prompts").getVisibility());
            assertTrue(DescriptionInfo.marked(title(root, "event_prompts")));
        }
    }

    @Test public void aLookSettingsSheetShowsItsPicture() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_theme").performClick();
            idle();
            TextView title = title(root, Settings.AVATAR_SHAPE);
            tapMark(title);
            Dialog sheet = ShadowDialog.getLatestDialog();
            View picture = HelpSheet.part(sheet, Sketches.TAG);
            assertNotNull(picture);
            assertEquals(View.VISIBLE, picture.getVisibility());
            assertEquals("Picture: " + title.getText() + " off, then on", picture.getContentDescription().toString());
            assertEquals("Off", ((PicturePair) picture).offLabel.getText().toString());
            assertEquals("On", ((PicturePair) picture).onLabel.getText().toString());
            assertFalse(((Switch) root.findViewWithTag(Settings.AVATAR_SHAPE)).isChecked());
        }
    }

    @Test public void aNewRowKeepsItsDotBesideTheQuestionMark() {
        SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), false);
        TextView title = new TextView(RuntimeEnvironment.getApplication());
        TextView summary = new TextView(RuntimeEnvironment.getApplication());
        NewRowDots.paint(title, android.content.res.ColorStateList.valueOf(ui.accent));
        DescriptionInfo.bind(ui, title, summary, true, false, () -> {});
        assertTrue(NewRowDots.dotted(title));
        assertTrue(DescriptionInfo.marked(title));
        assertEquals(View.GONE, summary.getVisibility());
        DescriptionInfo.bind(ui, title, summary, false, false, () -> {});
        assertTrue(NewRowDots.dotted(title));
        assertFalse(DescriptionInfo.marked(title));
        assertEquals(View.VISIBLE, summary.getVisibility());
    }

    @Test public void theQuestionMarkIsAPlainHintGrayMarkThatReadsOnEveryCard() {
        for (boolean light : new boolean[] {false, true}) {
            SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), light);
            TextView title = new TextView(RuntimeEnvironment.getApplication());
            DescriptionInfo.bind(ui, title, new TextView(RuntimeEnvironment.getApplication()), true, false, () -> {});
            DescriptionInfo.Mark mark = (DescriptionInfo.Mark) title.getCompoundDrawablesRelative()[2];
            assertEquals("No disc, the hint gray", ui.hint, mark.color);
            double ratio = contrast(mark.color, ui.card);
            assertTrue((light ? "light " : "dark ") + ratio, ratio >= 4.5);
        }
    }

    @Test public void aRowWithAQuestionMarkLetsItsNameSpanTheLineSoTheMarkSitsBesideTheSwitch() {
        SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), false);
        android.widget.LinearLayout line = new android.widget.LinearLayout(RuntimeEnvironment.getApplication());
        TextView title = new TextView(RuntimeEnvironment.getApplication());
        line.addView(title, new android.widget.LinearLayout.LayoutParams(-2, -2));
        DescriptionInfo.bind(ui, title, new TextView(RuntimeEnvironment.getApplication()), true, false, () -> {});
        android.widget.LinearLayout.LayoutParams params = (android.widget.LinearLayout.LayoutParams) title.getLayoutParams();
        assertEquals(0, params.width);
        assertEquals(1f, params.weight, 0f);
        // With the description back under the name, the name takes only its words' width again.
        DescriptionInfo.bind(ui, title, new TextView(RuntimeEnvironment.getApplication()), false, false, () -> {});
        params = (android.widget.LinearLayout.LayoutParams) title.getLayoutParams();
        assertEquals(-2, params.width);
        assertEquals(0f, params.weight, 0f);
    }

    private static double contrast(int a, int b) {
        double x = luminance(a), y = luminance(b);
        return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
    }

    private static double luminance(int color) {
        double[] parts = {android.graphics.Color.red(color) / 255.0, android.graphics.Color.green(color) / 255.0,
            android.graphics.Color.blue(color) / 255.0};
        for (int i = 0; i < 3; i++) parts[i] = parts[i] <= 0.03928 ? parts[i] / 12.92 : Math.pow((parts[i] + 0.055) / 1.055, 2.4);
        return 0.2126 * parts[0] + 0.7152 * parts[1] + 0.0722 * parts[2];
    }
}
