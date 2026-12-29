package app.hushmessenger.extension;

import android.graphics.Rect;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import java.util.Locale;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class SettingsLocaleTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.all();
    }

    @Test public void englishFallbackUsesWholeSingularAndPluralMessages() {
        RuntimeEnvironment.setQualifiers("ja-rJP-w400dp-h800dp-mdpi");
        SettingsText words = new SettingsText(Locale.JAPAN);
        assertEquals("1 choice saved. Turn off Pause all changes to use it.", words.count("saved", 1));
        assertEquals("0 choices saved. Turn off Pause all changes to use them.", words.count("saved", 0));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertEquals("Search settings", ((EditText) root.findViewWithTag("find_control")).getHint().toString());
            root.findViewWithTag("people").performClick();
            assertEquals("1 control enabled", ((TextView) root.findViewWithTag("enabled_count")).getText().toString());
            root.findViewWithTag("stories").performClick();
            assertEquals("2 controls enabled", ((TextView) root.findViewWithTag("enabled_count")).getText().toString());
        }
    }

    @Test public void mirroredTextPreservesTheVisualOrderOfNumbersAndVersions() {
        SettingsText words = new SettingsText(Locale.forLanguageTag("ar-XB"));
        String[][] examples = {
            {words.count("enabled", 12), words.number(12)},
            {words.get("results_many", 12, 20), words.number(12), words.number(20)},
            {words.display("Version 0.4.12"), "0.4.12"},
            {words.display("Count ١٬٢٣٤"), "١٬٢٣٤"},
            {words.display("Value ١٢٫٣٤"), "١٢٫٣٤"},
        };
        for (String[] example : examples) {
            String visual = new android.icu.text.Bidi(example[0], android.icu.text.Bidi.DIRECTION_RIGHT_TO_LEFT)
                .writeReordered(android.icu.text.Bidi.REMOVE_BIDI_CONTROLS);
            for (int index = 1; index < example.length; index++) assertTrue(visual, visual.contains(example[index]));
        }
    }

    @Test public void englishOnARightToLeftPhoneStaysLeftToRightUntilTheLanguageIsTranslated() {
        Locale arabic = Locale.forLanguageTag("ar-EG");
        assertEquals(View.LAYOUT_DIRECTION_LTR, new SettingsText(arabic).layoutDirection());
        assertEquals(View.LAYOUT_DIRECTION_RTL, new SettingsText(Locale.forLanguageTag("ar-XB")).layoutDirection());
        RuntimeEnvironment.setQualifiers("ar-rEG-ldrtl-w400dp-h800dp-mdpi");
        RuntimeEnvironment.getApplication().getApplicationInfo().flags |= android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 800);
            assertEquals(View.LAYOUT_DIRECTION_LTR, root.findViewWithTag("controls_page").getLayoutDirection());
            // English sentences keep their periods and counts where they belong.
            assertNotEquals(View.TEXT_DIRECTION_RTL, ((TextView) root.findViewWithTag("search_status")).getTextDirection());
        }
        SettingsTranslations.LOCALES.put("ar", java.util.Map.of("support", "Support in Arabic"));
        try {
            assertEquals(View.LAYOUT_DIRECTION_RTL, new SettingsText(arabic).layoutDirection());
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = layout(screen.get(), 400, 800);
                assertEquals(View.LAYOUT_DIRECTION_RTL, root.findViewWithTag("controls_page").getLayoutDirection());
                assertEquals(View.TEXT_DIRECTION_RTL, ((TextView) root.findViewWithTag("search_status")).getTextDirection());
            }
        } finally { SettingsTranslations.LOCALES.remove("ar"); }
    }

    @Test @Config(sdk = 36) public void requestedAppLocaleWinsWhenResourceSelectionFallsBackToEnglish() {
        RuntimeEnvironment.setQualifiers("en-rUS-w400dp-h800dp-mdpi");
        android.app.LocaleManager manager = RuntimeEnvironment.getApplication().getSystemService(android.app.LocaleManager.class);
        try {
            for (String locale : new String[] {"en-XA", "ar-XB"}) {
                manager.setApplicationLocales(android.os.LocaleList.forLanguageTags(locale));
                try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                    View root = layout(screen.get(), 400, 800);
                    String title = ((EditText) root.findViewWithTag("find_control")).getHint().toString();
                    assertNotEquals("Search settings", title);
                    assertTrue(title.startsWith(locale.equals("en-XA") ? "[" : "\u202e"));
                    assertEquals(locale.equals("ar-XB") ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR,
                        root.findViewWithTag("controls_page").getLayoutDirection());
                }
            }
        } finally { manager.setApplicationLocales(android.os.LocaleList.getEmptyLocaleList()); }
    }

    @Test public void legacyAndStableStateSurviveLocaleChangesWithoutChangingPreferenceKeys() {
        Settings.preferences.edit().putBoolean("people", true).commit();
        for (String locale : new String[] {"en-rXA", "ar-rXB", "fr-rFR"}) {
            Bundle state = new Bundle();
            // Saved by an older build: its App tab, and the category chips from before that. Each lands on the main page, never a crash.
            state.putString("page", "App");
            state.putString("category", "Inbox");
            state.putString("query", "People You May");
            RuntimeEnvironment.setQualifiers(locale + "-w400dp-h800dp-mdpi");
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).create(state).start().resume().visible()) {
                View root = screen.get().getWindow().getDecorView();
                assertEquals("People You May", ((EditText) root.findViewWithTag("find_control")).getText().toString());
                assertEquals(1, visibleControls(root));
                assertTrue(((Switch) root.findViewWithTag("people")).isChecked());
                assertTrue(Settings.enabled("people"));
                // A category's page is kept by its id, never by the words its row shows.
                root.findViewWithTag("clear_filters").performClick();
                LinearLayout row = root.findViewWithTag("category_conversations");
                CategoryRows.title(row).setText("Different visible label");
                row.performClick();
                screen.get().onSaveInstanceState(state);
                assertEquals("conversations", state.getString("page"));
            }
        }
        assertEquals(1, Settings.preferences.getAll().size());
    }

    @Test public void pseudoTextIsTransformedAndSearchAcceptsVisibleLabelsAndEnglish() {
        for (String locale : new String[] {"en-rXA", "ar-rXB"}) {
            RuntimeEnvironment.setQualifiers(locale + "-w400dp-h800dp-mdpi");
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = layout(screen.get(), 400, 800);
                String pane = root.findViewWithTag("controls_page").getAccessibilityPaneTitle().toString();
                assertNotEquals("HushMessenger settings", pane);
                if (locale.equals("en-rXA")) {
                    assertTrue(pane.startsWith("["));
                    assertTrue(pane.length() > "HushMessenger settings".length());
                    assertTrue(pane.contains("é"));
                } else {
                    assertTrue(pane.startsWith("\u202e"));
                    assertTrue(pane.endsWith("\u202c"));
                    Switch control = root.findViewWithTag("people");
                    ViewGroup row = (ViewGroup) control.getParent();
                    assertEquals(View.LAYOUT_DIRECTION_RTL, row.getLayoutDirection());
                    assertEquals(12, row.getChildAt(0).getLeft() - control.getRight());
                    // Full-width text aligns to the mirrored start instead of guessing LTR from English letters.
                    assertEquals(View.TEXT_DIRECTION_RTL, ((TextView) root.findViewWithTag("search_status")).getTextDirection());
                    assertEquals(View.TEXT_DIRECTION_RTL, ((TextView) root.findViewWithTag("page_name")).getTextDirection());
                }
                String spoken = root.findViewWithTag("people").getContentDescription().toString();
                String visibleTitle = spoken.substring(0, spoken.indexOf(". "));
                assertNotEquals("Hide People You May Know", visibleTitle);
                EditText search = root.findViewWithTag("find_control");
                search.setText(visibleTitle);
                assertEquals(1, visibleControls(root));
                search.setText("People You May");
                assertEquals(1, visibleControls(root));
                search.setText("no matching control");
                assertEquals(0, visibleControls(root));
                root.findViewWithTag("clear_filters").performClick();
                assertEquals(ExpectedTotals.CONTROLS, visibleControls(root));
                assertNotEquals(ExpectedTotals.shown(ExpectedTotals.CONTROLS), ((TextView) root.findViewWithTag("search_status")).getText().toString());
            }
        }
    }

    @Test public void pseudoTextKeepsShortWindowsAndKeyboardNavigationReachable() {
        // zh-rTW is the shipped Traditional Chinese table, so its real text gets the same short-window check.
        for (String locale : new String[] {"en-rXA", "ar-rXB", "zh-rTW"}) for (int width : new int[] {320, 640})
                for (boolean light : new boolean[] {false, true}) {
            RuntimeEnvironment.setQualifiers(locale + "-w" + width + "dp-h360dp-mdpi");
            RuntimeEnvironment.setFontScale(2f);
            Settings.preferences.edit().putBoolean("light", light).commit();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = layout(screen.get(), width, 360);
                reachable(screen.get(), root.findViewWithTag("bubbles"), width, 360);
                EditText search = root.findViewWithTag("find_control");
                search.setText("People");
                search.requestFocus();
                layout(screen.get(), width, 74);
                reachable(screen.get(), search, width, 74);
                assertTrue(search.hasFocus());
                // The App group's settings are in the same list once the search ends. Back ends it and lets go of the
                // field, as backInside() does, or the field's next layout scrolls the shared list back up to it.
                search.setText("");
                search.clearFocus();
                layout(screen.get(), width, 74);
                reachable(screen.get(), root.findViewWithTag("light"), width, 74);
                layout(screen.get(), width, 360);
                reachable(screen.get(), root.findViewWithTag("copy_setup"), width, 360);
                for (String[] spec : SettingsActivity.CONTROLS) {
                    View control = root.findViewWithTag(spec[0]);
                    assertTrue(control.getLeft() >= 0);
                    assertTrue(control.getRight() <= ((View) control.getParent()).getWidth());
                }
            }
        }
    }

    private static int visibleControls(View root) {
        int count = 0;
        for (String[] spec : SettingsActivity.CONTROLS)
            // A hidden section can contain a visible inner row, as the bubble mode controls do.
            if (root.findViewWithTag(spec[0]).isShown()) count++;
        return count;
    }

    private static View layout(SettingsActivity activity, int width, int height) {
        View root = activity.getWindow().getDecorView();
        for (int pass = 0; pass < 2; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, width, height);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
        return root;
    }

    private static void reachable(SettingsActivity activity, View target, int width, int height) {
        target.requestRectangleOnScreen(new Rect(0, 0, target.getWidth(), target.getHeight()), true);
        layout(activity, width, height);
        Rect rect = new Rect();
        assertTrue("Visible: " + target.getTag(), target.getGlobalVisibleRect(rect));
        assertTrue("Usable height: " + target.getTag(), rect.height() >= 48);
    }
}
