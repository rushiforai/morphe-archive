package app.hushmessenger.extension;

import android.content.Intent;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowToast;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class SettingsNavigationTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.all();
    }

    /** #207: a heading counts its switches on out of those shown, follows every change, and counts a search's matches. */
    @Test public void sectionHeadingsCountTheSwitchesOnOutOfThoseShown() {
        int total = 0;
        for (String[] spec : SettingsActivity.CONTROLS) if ("inbox".equals(spec[3]) && Settings.installed.contains(spec[0])) total++;
        assertTrue(total > 1);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            TextView tally = (TextView) ((android.view.ViewGroup) root.findViewWithTag("section_inbox")).getChildAt(1);
            assertEquals("0/" + total, tally.getText().toString());
            assertEquals("0 of " + total + " on", tally.getContentDescription().toString());
            root.findViewWithTag("people").performClick();
            assertEquals("1/" + total, tally.getText().toString());
            assertEquals("1 of " + total + " on", tally.getContentDescription().toString());
            // A change made anywhere else shows too.
            Settings.preferences.edit().putBoolean("stories", true).commit();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertEquals("2/" + total, tally.getText().toString());
            // A search counts out of what it found.
            EditText search = root.findViewWithTag("find_control");
            search.setText("People You May Know");
            String[] counted = tally.getText().toString().split("/");
            assertEquals("1", counted[0]);
            assertTrue(tally.getText().toString(), Integer.parseInt(counted[1]) < total);
            search.setText("");
            assertEquals("2/" + total, tally.getText().toString());
        }
    }

    /** #207 on a phone: `Page up and page down buttons` was nowhere in settings. Every switch under another gets a row. */
    @Test public void everySwitchThatSitsUnderAnotherHasItsRow() {
        assertTrue(Settings.installed.contains(ChatJump.KEY));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            java.util.List<String> missing = new java.util.ArrayList<>();
            for (java.util.Map.Entry<String, String> sub : Settings.SUB_SWITCHES.entrySet()) {
                if (!Settings.installed.contains(sub.getValue())) continue;
                // The log's Menu row switch adds to the Menu row control, so it only shows where that one is installed.
                if (MessageLogButton.MENU_KEY.equals(sub.getKey()) && !Settings.installed.contains("menu_row")) continue;
                if (root.findViewWithTag(sub.getKey()) == null) missing.add(sub.getKey() + " under " + sub.getValue());
            }
            assertEquals("[]", missing.toString());
        }
    }

    /**
     * HushGram's main page: a row for each category, and a tap opens that category's page with its own header. Back
     * goes to the main page, then out. Opening a page is a view choice, so nothing reaches the saved choices.
     */
    @Test public void aCategoryRowOpensItsPageAndBackReturnsToTheMainPage() {
        OpenSections.only();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertFalse(root.findViewWithTag("people").isShown());
            View row = root.findViewWithTag("category_inbox");
            assertTrue(row.isShown());
            android.view.accessibility.AccessibilityNodeInfo info = row.createAccessibilityNodeInfo();
            assertEquals(android.widget.Button.class.getName(), info.getClassName().toString());
            assertEquals("Inbox", CategoryRows.title((android.widget.LinearLayout) row).getText().toString());
            assertEquals(View.GONE, root.findViewWithTag("page_hero").getVisibility());
            row.performClick();
            assertTrue(root.findViewWithTag("people").isShown());
            assertFalse(root.findViewWithTag("typing").isShown());
            assertFalse(root.findViewWithTag("light").isShown());
            assertTrue(root.findViewWithTag("page_hero").isShown());
            assertEquals("Inbox", ((TextView) root.findViewWithTag("page_hero_title")).getText().toString());
            assertTrue(root.findViewWithTag("page_hero_title").createAccessibilityNodeInfo().isHeading());
            // The page shows its header, not the name over its card.
            assertFalse(root.findViewWithTag("section_inbox").isShown());
            assertFalse(root.findViewWithTag("home_groups").isShown());
            assertFalse(root.findViewWithTag("home_bottom").isShown());
            assertEquals(java.util.Map.of(), Settings.preferences.getAll());
            screen.get().onBackPressed();
            assertFalse(screen.get().isFinishing());
            assertFalse(root.findViewWithTag("people").isShown());
            assertTrue(root.findViewWithTag("category_inbox").isShown());
            assertEquals(View.GONE, root.findViewWithTag("page_hero").getVisibility());
            // The App group's pages open the same way.
            root.findViewWithTag("category_appearance").performClick();
            assertTrue(root.findViewWithTag("light").isShown());
            assertFalse(root.findViewWithTag("people").isShown());
            screen.get().onBackPressed();
            screen.get().onBackPressed();
            assertTrue(screen.get().isFinishing());
        }
    }

    /** Back ends a search before it leaves the page the search was typed on. */
    @Test public void backClearsASearchFirst() {
        OpenSections.only();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("category_appearance").performClick();
            EditText search = root.findViewWithTag("find_control");
            search.setText("People You May");
            assertTrue(root.findViewWithTag("people").isShown());
            screen.get().onBackPressed();
            assertEquals("", search.getText().toString());
            assertTrue(root.findViewWithTag("light").isShown());
            screen.get().onBackPressed();
            assertTrue(root.findViewWithTag("category_inbox").isShown());
            assertFalse(screen.get().isFinishing());
        }
    }

    /** Android 13 and newer send Back to a callback, which only holds Back while there's a page or a search to leave. */
    @Test public void thePredictiveBackCallbackHoldsBackOnlyInsideAPageOrASearch() {
        OpenSections.only();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertNull(callback(screen.get()));
            root.findViewWithTag("category_inbox").performClick();
            android.window.OnBackInvokedCallback back = callback(screen.get());
            assertNotNull(back);
            back.onBackInvoked();
            assertTrue(root.findViewWithTag("category_inbox").isShown());
            assertNull(callback(screen.get()));
            ((EditText) root.findViewWithTag("find_control")).setText("stickers");
            assertNotNull(callback(screen.get()));
            callback(screen.get()).onBackInvoked();
            assertEquals("", ((EditText) root.findViewWithTag("find_control")).getText().toString());
            assertNull(callback(screen.get()));
        }
    }

    /** The callback SettingsActivity holds with the window's dispatcher, or null while it lets Back through. */
    private static android.window.OnBackInvokedCallback callback(SettingsActivity activity) {
        try {
            java.lang.reflect.Field field = SettingsActivity.class.getDeclaredField("backCallback");
            field.setAccessible(true);
            return (android.window.OnBackInvokedCallback) field.get(activity);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    /** A search shows every category's matches under their names, wherever it was typed, and clearing it goes back. */
    @Test public void searchShowsMatchesFromEveryCategoryAndClearFiltersRecovers() {
        OpenSections.only();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            TextView count = root.findViewWithTag("search_status");
            EditText search = root.findViewWithTag("find_control");
            search.setText("People You May");
            assertTrue(root.findViewWithTag("people").isShown());
            assertTrue(root.findViewWithTag("section_inbox").isShown());
            assertFalse(root.findViewWithTag("home_groups").isShown());
            assertFalse(root.findViewWithTag("section_conversations").isShown());
            assertEquals(ExpectedTotals.shown(1), count.getText().toString());
            search.setText("no matching control");
            assertEquals(View.VISIBLE, root.findViewWithTag("empty_state").getVisibility());
            root.findViewWithTag("clear_filters").performClick();
            assertEquals(View.GONE, root.findViewWithTag("empty_state").getVisibility());
            assertFalse(root.findViewWithTag("people").isShown());
            assertTrue(root.findViewWithTag("category_inbox").isShown());
            assertFalse(root.findViewWithTag("section_inbox").isShown());
        }
    }

    /** A link or a release walk can ask for a category, so a row inside it is one tap away. */
    @Test public void theOpenExtraOpensItsCategorysPage() {
        OpenSections.only();
        android.content.Intent intent = new android.content.Intent(RuntimeEnvironment.getApplication(), SettingsActivity.class)
            .putExtra(SettingsActivity.OPEN_EXTRA, "inbox");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue(root.findViewWithTag("people").isShown());
            assertFalse(root.findViewWithTag("typing").isShown());
            assertEquals("Inbox", ((TextView) root.findViewWithTag("page_hero_title")).getText().toString());
        }
        // One this build doesn't have opens the main page.
        intent.putExtra(SettingsActivity.OPEN_EXTRA, "no_such_category");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class, intent).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue(root.findViewWithTag("category_inbox").isShown());
            assertEquals(View.GONE, root.findViewWithTag("page_hero").getVisibility());
        }
    }

    /** HushGram's groups, in its order, each category in the group it belongs to and the App group's own rows last. */
    @Test public void theMainPageGroupsItsCategoriesInHushGramsOrder() {
        OpenSections.only();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            android.view.ViewGroup groups = root.findViewWithTag("home_groups");
            java.util.List<String> labels = new java.util.ArrayList<>();
            for (int i = 0; i < groups.getChildCount(); i++) if (groups.getChildAt(i) instanceof TextView label) labels.add(label.getText().toString());
            assertEquals(java.util.List.of("PRIVACY", "CONTENT", "MEDIA AND STORAGE", "LOOK", "APP"), labels);
            assertTrue(root.findViewWithTag("home_group_privacy").createAccessibilityNodeInfo().isHeading());
            java.util.List<String> app = rowTags(root.findViewWithTag("home_card_app"));
            java.util.List<String> expected = new java.util.ArrayList<>(java.util.List.of("category_pause", "category_quick_access"));
            // The Menu tab's page comes only with the Menu row patch.
            if (root.findViewWithTag("menu_tab") != null) expected.add("category_menu_tab");
            expected.addAll(java.util.List.of("category_appearance", "category_about", "category_choices", "category_usage", "app_lock",
                SettingsLockRow.ROW, "log_out", "source_licenses", "open_messenger", "restart_messenger"));
            assertEquals(expected, app);
            assertEquals(java.util.List.of("category_privacy", "category_tracking"), rowTags(root.findViewWithTag("home_card_privacy")));
            assertEquals(java.util.List.of("category_photos_videos", "category_voice_messages"), rowTags(root.findViewWithTag("home_card_group_media")));
            assertEquals(java.util.List.of("category_theme", "category_fonts_screen", "category_tab_bar"), rowTags(root.findViewWithTag("home_card_group_look")));
            // Every Controls category has a row somewhere.
            java.util.Set<String> categories = new java.util.LinkedHashSet<>();
            for (String[] spec : SettingsActivity.CONTROLS) categories.add(spec[3]);
            for (String category : categories) assertNotNull(category, root.findViewWithTag("category_" + category));
            // Pause's page is named for its switch.
            assertEquals("Pause all changes", CategoryRows.title(root.findViewWithTag("category_pause")).getText().toString());
        }
    }

    /** The rows under the groups, in HushGram's order: Report a problem, the three view switches, Copy and Paste, suspended, Support. */
    @Test public void theBottomRowsComeInHushGramsOrder() {
        OpenSections.only();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            android.view.ViewGroup bottom = root.findViewWithTag("home_bottom");
            java.util.List<String> rows = new java.util.ArrayList<>();
            for (int i = 0; i < bottom.getChildCount(); i++) if (bottom.getChildAt(i) instanceof android.widget.LinearLayout)
                rows.addAll(rowTags((android.view.ViewGroup) bottom.getChildAt(i)));
            assertEquals(java.util.List.of("report_problem", "view_toggle", "view_grid", "descriptions_toggle", NewRowMarkRow.ROW, "home_export",
                "home_import", "home_save_file", "home_read_file", RiskNotice.SUSPENDED, "support"), rows);
            // Credits and the independence line close the page.
            assertEquals(new SettingsText(screen.get()).get("independent"),
                ((TextView) bottom.getChildAt(bottom.getChildCount() - 1)).getText().toString());
        }
    }

    /** The tags of [card]'s rows, in order, leaving out what isn't a row (the suspended steps). */
    private static java.util.List<String> rowTags(android.view.ViewGroup card) {
        java.util.List<String> tags = new java.util.ArrayList<>();
        for (int i = 0; i < card.getChildCount(); i++) {
            Object tag = card.getChildAt(i).getTag();
            if (tag instanceof String && !RiskNotice.SUSPENDED_STEPS.equals(tag)) tags.add((String) tag);
        }
        return tags;
    }

    @Test public void photoAndVideoControlsHaveTheirOwnSection() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            android.widget.LinearLayout group = root.findViewWithTag("photos_videos");
            android.widget.LinearLayout heading = (android.widget.LinearLayout) group.getChildAt(0);
            assertEquals("PHOTOS AND VIDEOS", ((TextView) heading.getChildAt(0)).getText().toString());
            for (String key : new String[] {"original_photo", "strip_photo_details", "original_video", "xhe_audio", "media_caption", "recent_media", "share_story", "system_camera", "external_gallery", "gallery_to_chat", "paste_photo", "instant_gallery", "view_once_anywhere", "save_stories"})
                assertTrue(key + " should sit in Photos and videos", inside(root.findViewWithTag(key), group));
            assertFalse(inside(root.findViewWithTag("typing"), group));
            assertEquals(View.VISIBLE, group.getVisibility());
            assertEquals("0/14",((TextView) heading.getChildAt(1)).getText().toString());
            // The voice message switches have a section of their own right after it.
            android.widget.LinearLayout voice = root.findViewWithTag("voice_messages");
            assertEquals("VOICE MESSAGES", ((TextView) ((android.widget.LinearLayout) voice.getChildAt(0)).getChildAt(0)).getText().toString());
            for (String key : new String[] {"save_voice", "save_voice_menu", "voice_autoplay", "voice_keep_playing", "copy_transcript"})
                assertTrue(key + " should sit in Voice messages", inside(root.findViewWithTag(key), voice));
        }
    }

    /** English headings keep English capitals on a phone whose own would dot the I, here Azerbaijani, which has no table. */
    @Test @org.robolectric.annotation.Config(qualifiers = "az-rAZ") public void headingsUseEnglishCapitalsOnATurkishPhone() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertEquals("LINKS AND BUBBLES", heading(screen.get(), "links_bubbles"));
            assertEquals("PRIVACY", heading(screen.get(), "privacy"));
        }
    }

    /** Turkish headings take Turkish capitals: the i in Gizlilik keeps its dot. */
    @Test @org.robolectric.annotation.Config(qualifiers = "tr-rTR") public void turkishHeadingsUseTurkishCapitals() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            assertEquals("BAĞLANTILAR VE BALONLAR", heading(screen.get(), "links_bubbles"));
            assertEquals("G" + DOTTED_I + "ZL" + DOTTED_I + "L" + DOTTED_I + "K", heading(screen.get(), "privacy"));
        }
    }

    /** Turkish capital dotted I, written by number so the source stays plain. */
    private static final char DOTTED_I = (char) 0x0130;

    private static String heading(SettingsActivity activity, String section) {
        android.widget.LinearLayout group = activity.getWindow().getDecorView().findViewWithTag(section);
        android.widget.LinearLayout heading = (android.widget.LinearLayout) group.getChildAt(0);
        return ((TextView) heading.getChildAt(0)).getText().toString();
    }

    private static boolean inside(View view, View group) {
        for (android.view.ViewParent parent = view.getParent(); parent != null; parent = parent.getParent())
            if (parent == group) return true;
        return false;
    }

    @Test public void theAccentIsMessengerBlueInBothThemesAndTheWordmarkStaysOnOneLine() {
        for (boolean light : new boolean[] {false, true}) {
            Settings.preferences.edit().putBoolean("light", light).commit();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = screen.get().getWindow().getDecorView();
                SettingsUi ui = new SettingsUi(screen.get(), light);
                // Messenger's own button blue in both themes.
                assertEquals(0xff0866ff, ui.accentFill);
                assertEquals(ui.accentFill, ui.selected);
                // The banner and its "Make Messenger yours" line are gone: the header is the name.
                assertFalse(SettingsText.ENGLISH.containsKey("tagline"));
                TextView wordmark = root.findViewWithTag("wordmark");
                assertEquals(1, wordmark.getMaxLines());
                assertEquals(TextView.AUTO_SIZE_TEXT_TYPE_UNIFORM, wordmark.getAutoSizeTextType());
            }
        }
    }

    @Test public void clearingTheQueryReturnsFocusToSearch() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            EditText search = root.findViewWithTag("find_control");
            View clear = root.findViewWithTag("clear_query");
            assertEquals(View.GONE, clear.getVisibility());
            search.setText("no matching control");
            assertEquals(View.VISIBLE, clear.getVisibility());
            clear.performClick();
            assertEquals("", search.getText().toString());
            assertEquals(ExpectedTotals.shown(ExpectedTotals.CONTROLS), ((TextView) root.findViewWithTag("search_status")).getText().toString());
            assertTrue(search.hasFocus());
            assertEquals(View.GONE, clear.getVisibility());
        }
    }

    @Test public void theRecreatedPageReplacesTheThemeSwitchToast() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            ((Switch) screen.get().getWindow().getDecorView().findViewWithTag("light")).performClick();
            Toast themeToast = ShadowToast.getLatestToast();
            assertEquals("Light theme is on", ShadowToast.getTextOfLatestToast());
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            ((Switch) screen.get().getWindow().getDecorView().findViewWithTag("people")).performClick();
            assertTrue(Shadows.shadowOf(themeToast).isCancelled());
            assertEquals("Hide People You May Know is on", ShadowToast.getTextOfLatestToast());
        }
    }

    @Test public void pageAndFilterSurviveThemeRecreationWithoutChangingControls() {
        OpenSections.only();
        Bundle state = new Bundle();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            ((Switch) root.findViewWithTag("people")).performClick();
            root.findViewWithTag("category_appearance").performClick();
            ((Switch) root.findViewWithTag("light")).performClick();
            Shadows.shadowOf(Looper.getMainLooper()).idle();
            assertTrue(Settings.preferences.getBoolean("light", false));
            View recreated = screen.get().getWindow().getDecorView();
            assertTrue(recreated.findViewWithTag("light").isShown());
            assertFalse(recreated.findViewWithTag("category_inbox").isShown());
            // Each word on its own: "People You" alone also finds Hide growth prompts ("people", "your").
            ((EditText) recreated.findViewWithTag("find_control")).setText("People You May");
            screen.get().onSaveInstanceState(state);
        }
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).create(state).start().resume().visible()) {
            View root = screen.get().getWindow().getDecorView();
            EditText search = root.findViewWithTag("find_control");
            assertEquals("People You May", search.getText().toString());
            assertEquals(ExpectedTotals.shown(1), ((TextView) root.findViewWithTag("search_status")).getText().toString());
            assertTrue(((Switch) root.findViewWithTag("people")).isChecked());
            assertTrue(Settings.enabled("people"));
            // The search ends on the page it was typed on.
            search.setText("");
            assertTrue(root.findViewWithTag("light").isShown());
            assertEquals("Appearance", ((TextView) root.findViewWithTag("page_hero_title")).getText().toString());
        }
    }

    @Test public void enabledSummaryTracksChoicesAndPauseWithoutDiscardingThem() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            TextView count = root.findViewWithTag("enabled_count");
            assertEquals("0 controls enabled", count.getText().toString());
            ((Switch) root.findViewWithTag("people")).performClick();
            assertEquals("1 control enabled", count.getText().toString());
            ((Switch) root.findViewWithTag("stories")).performClick();
            assertEquals("2 controls enabled", count.getText().toString());
            ((Switch) root.findViewWithTag("paused")).performClick();
            assertEquals("Changes paused", count.getText().toString());
            assertFalse(Settings.hideStories());
            ((Switch) root.findViewWithTag("paused")).performClick();
            assertEquals("2 controls enabled", count.getText().toString());
            assertTrue(Settings.hideStories());
        }
    }

    @Test public void everySwitchHasAnAccessibleNameAndUsableTapTarget() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            float density = screen.get().getResources().getDisplayMetrics().density;
            for (String[] spec : SettingsActivity.CONTROLS) {
                Switch control = root.findViewWithTag(spec[0]);
                assertTrue(control.getContentDescription().toString().startsWith(spec[1]));
                assertTrue(control.getMinimumHeight() >= 48 * density);
                assertTrue(control.getMinimumWidth() >= 48 * density);
                assertTrue(((View) control.getParent()).getPaddingTop() > 0);
            }
            for (String key : SettingsActivity.EXPERIMENTAL) {
                assertTrue(key, root.findViewWithTag(key).getContentDescription().toString().contains("Experimental"));
            }
        }
    }

    @Test public void aButtonWithAShortLabelIsStillA48dpTapTarget() {
        var app = RuntimeEnvironment.getApplication();
        float density = app.getResources().getDisplayMetrics().density;
        SettingsUi ui = new SettingsUi(app, false);
        for (android.widget.Button button : new android.widget.Button[] {ui.button("OK"), ui.primaryButton("OK")}) {
            button.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            assertTrue(button.getMeasuredWidth() + " px", button.getMeasuredWidth() >= 48 * density);
            assertTrue(button.getMeasuredHeight() + " px", button.getMeasuredHeight() >= 48 * density);
        }
    }

    @Test public void largeTextOnANarrowScreenKeepsSwitchesWithinTheirRows() {
        RuntimeEnvironment.setQualifiers("w320dp-h800dp-mdpi");
        RuntimeEnvironment.setFontScale(2f);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.measure(View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 320, 800);
            for (String[] spec : SettingsActivity.CONTROLS) {
                Switch control = root.findViewWithTag(spec[0]);
                View row = (View) control.getParent();
                assertTrue(row.getWidth() > 0);
                assertTrue(control.getLeft() >= 0);
                assertTrue(control.getRight() <= row.getWidth());
                assertTrue(control.getHeight() >= 48);
            }
            assertTrue(root.findViewWithTag("open_messenger").getWidth() > 0);
        }
    }

    /** #207: Page up and Page down end the bar and move the page showing, and Restart is there with nothing waiting. */
    @Test @Config(qualifiers = "w411dp-h891dp-mdpi") public void pageUpPageDownAndRestartEndTheBar() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            SettingsText text = new SettingsText(screen.get());
            View bar = (View) root.findViewWithTag("back").getParent();
            ImageButton up = root.findViewWithTag("page_up");
            ImageButton down = root.findViewWithTag("page_down");
            ImageButton restart = root.findViewWithTag("restart_icon");
            assertEquals("Page up", up.getContentDescription().toString());
            assertEquals(text.get("page_down"), down.getContentDescription().toString());
            assertEquals(text.get("restart"), restart.getContentDescription().toString());
            for (ImageButton icon : new ImageButton[] {up, down, restart}) {
                assertSame("Beside the bar, in its row", bar.getParent(), icon.getParent().getParent());
                assertTrue("after Back and the name", ((View) icon.getParent()).getLeft() >= bar.getRight());
                assertFalse("Up stays up in right-to-left languages", icon.getDrawable().isAutoMirrored());
                assertEquals(icon.getContentDescription(), icon.getTooltipText());
            }
            assertEquals("Nothing waits on a restart", View.GONE, root.findViewWithTag("restart_row").getVisibility());
            assertTrue(restart.isShown());

            ScrollView controls = scrollOf(root, "controls_page");
            int viewport = controls.getHeight() - controls.getPaddingTop() - controls.getPaddingBottom();
            int step = viewport * 9 / 10;
            int end = controls.getChildAt(0).getHeight() - viewport;
            assertTrue("The list is longer than two pages", step > 0 && end > 2 * step);
            down.performClick();
            settle(controls);
            assertEquals("Nine tenths of a page, so the last rows stay to read on from", step, controls.getScrollY());
            down.performClick();
            settle(controls);
            assertEquals(2 * step, controls.getScrollY());
            up.performClick();
            settle(controls);
            assertEquals(step, controls.getScrollY());
            for (int i = 0; i < 3; i++) {
                up.performClick();
                settle(controls);
            }
            assertEquals("Not past the top", 0, controls.getScrollY());
            for (int i = 0; i * step <= end + step; i++) {
                down.performClick();
                settle(controls);
            }
            assertEquals("Not past the bottom", end, controls.getScrollY());

            // A category's page opens at its top, and the buttons move it the same way, as far as it goes.
            root.findViewWithTag("category_privacy").performClick();
            settle(controls);
            assertEquals(0, controls.getScrollY());
            // The chips over a category's page leave the list a little less of the window, and a step is nine tenths of that.
            int pageViewport = controls.getHeight() - controls.getPaddingTop() - controls.getPaddingBottom();
            assertTrue(pageViewport < viewport);
            int pageEnd = Math.max(0, controls.getChildAt(0).getHeight() - pageViewport);
            down.performClick();
            settle(controls);
            assertEquals(Math.min(pageViewport * 9 / 10, pageEnd), controls.getScrollY());

            restart.performClick();
            Intent next = Shadows.shadowOf(screen.get()).getNextStartedActivity();
            assertEquals(RestartActivity.class.getName(), next.getComponent().getClassName());
            assertEquals("Back on the page it was tapped on", "privacy", next.getStringExtra(SettingsReopen.EXTRA));
        }
    }

    /** #207 under large text (or under 360 dp): the bar keeps the whole width, and the icons go under it, at its end. */
    @Test public void largeTextGivesThePageToolsTheirOwnStrip() {
        RuntimeEnvironment.setQualifiers("w320dp-h800dp-mdpi");
        RuntimeEnvironment.setFontScale(2f);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.measure(View.MeasureSpec.makeMeasureSpec(320, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(800, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 320, 800);
            View bar = (View) root.findViewWithTag("back").getParent();
            View tools = root.findViewWithTag("page_tools");
            assertEquals("Back and the name only", 2, ((ViewGroup) bar).getChildCount());
            assertSame(bar.getParent(), tools.getParent());
            int[] barSpot = new int[2], toolsSpot = new int[2];
            bar.getLocationInWindow(barSpot);
            tools.getLocationInWindow(toolsSpot);
            assertTrue("Under the bar", toolsSpot[1] >= barSpot[1] + bar.getHeight());
            assertEquals("At the bar's end", barSpot[0] + bar.getWidth(), toolsSpot[0] + tools.getWidth());
            for (String tag : new String[] {"page_up", "page_down", "restart_icon"}) {
                assertEquals(tag, 48, root.findViewWithTag(tag).getWidth());
                assertEquals(tag, 48, root.findViewWithTag(tag).getHeight());
            }
        }
    }

    /** The ScrollView that holds the page tagged [page]. */
    private static ScrollView scrollOf(View root, String page) {
        ViewGroup holder = root.findViewWithTag(page);
        for (int i = 0; i < holder.getChildCount(); i++) if (holder.getChildAt(i) instanceof ScrollView scroll) return scroll;
        throw new AssertionError("No ScrollView in " + page);
    }

    /** Lets a smooth scroll run to its end. */
    private static void settle(ScrollView scroll) {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofSeconds(1));
        scroll.computeScroll();
    }

    // #228 broke Bulgarian's Open over two lines. Open Messenger is a row of the App group now, and every language's
    // words for it show whole, wrapping under large text rather than being cut.
    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void openMessengerShowsWholeInEveryLanguage() {
        for (String language : new String[] {"en", "bg", "es", "it", "pl", "ru", "th", "tr", "vi", "zh-rTW"}) {
            RuntimeEnvironment.setQualifiers(language + "-w411dp-h891dp-xxhdpi");
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = screen.get().getWindow().getDecorView();
                root.measure(View.MeasureSpec.makeMeasureSpec(411 * 3, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(891 * 3, View.MeasureSpec.EXACTLY));
                root.layout(0, 0, 411 * 3, 891 * 3);
                TextView open = CategoryRows.title(root.findViewWithTag("open_messenger"));
                java.util.Locale locale = java.util.Locale.forLanguageTag(language.replace("-r", "-"));
                assertEquals(language, new SettingsText(locale).get("open_messenger"), open.getText().toString());
                for (int line = 0; line < open.getLineCount(); line++)
                    assertEquals(language + " cuts " + open.getText(), 0, open.getLayout().getEllipsisCount(line));
                assertTrue(language, open.getWidth() > 0 && open.getRight() <= ((View) open.getParent()).getWidth());
            }
        }
    }

    // #157: on a 411 dp phone at a 1.15 font scale, Put gallery picks in the chat left its badge a sliver and
    // Experimental wrapped two letters per line into a tall empty bar beside the title.
    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void experimentalBadgesStayOneWholeLineBesideOrUnderTheirTitles() {
        RuntimeEnvironment.setQualifiers("w411dp-h891dp-xxhdpi");
        RuntimeEnvironment.setFontScale(1.15f);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.measure(View.MeasureSpec.makeMeasureSpec(411 * 3, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(891 * 3, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, 411 * 3, 891 * 3);
            int checked = 0, stacked = 0;
            for (String key : SettingsActivity.EXPERIMENTAL) {
                TextView badge = root.findViewWithTag("badge_" + key);
                if (badge == null || badge.getWidth() == 0) continue;
                SettingsUi.TitleLine line = root.findViewWithTag("title_line_" + key);
                stacked += badgeSitsWhole(key, line, badge) ? 0 : 1;
                checked++;
            }
            assertTrue(checked + " rows", checked >= 10);
            assertTrue(root.<View>findViewWithTag("badge_gallery_to_chat").getWidth() > 0);
            assertTrue("no long title moved its badge under it", stacked > 0);
            assertTrue("every badge moved under its title", stacked < checked);
        }
    }

    @Test @Config(sdk = 36) @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void aBadgeGoesUnderItsTitleOnlyWhenTheTwoDontFitSideBySide() {
        // Under 360 dp the page uses its large-text layout, so a phone-sized screen.
        RuntimeEnvironment.setQualifiers("w411dp-h891dp-xxhdpi");
        SettingsUi ui = new SettingsUi(RuntimeEnvironment.getApplication(), false);
        SettingsUi.TitleLine line = ui.titleLine();
        line.addView(ui.text("Put gallery picks in the chat", 16, ui.text, true), new android.widget.LinearLayout.LayoutParams(-2, -2));
        TextView badge = ui.text("Experimental", 11, ui.warning, false);
        line.badge(badge);
        boolean wasBeside = false;
        for (int width = 120; width <= 480; width += 20) {
            line.measure(View.MeasureSpec.makeMeasureSpec(ui.dp(width), View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            line.layout(0, 0, line.getMeasuredWidth(), line.getMeasuredHeight());
            boolean beside = badgeSitsWhole(width + " dp", line, badge);
            // A narrow 120 dp line stacks them, a wide 480 dp one has room for both, and widening never stacks them again.
            if (width == 120) assertFalse(beside);
            if (width == 480) assertTrue(beside);
            assertFalse(width + " dp stacked again", wasBeside && !beside);
            wasBeside = beside;
        }
        // Narrowing it again puts the badge back under the title at the line's start, not indented by the old gap.
        line.measure(View.MeasureSpec.makeMeasureSpec(ui.dp(120), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        line.layout(0, 0, line.getMeasuredWidth(), line.getMeasuredHeight());
        assertFalse(badgeSitsWhole("120 dp again", line, badge));
        assertEquals(0, badge.getLeft());
        // Large text keeps its own layout: the badge always under the title, at the line's start.
        RuntimeEnvironment.setFontScale(1.5f);
        SettingsUi large = new SettingsUi(RuntimeEnvironment.getApplication(), false);
        SettingsUi.TitleLine stacked = large.titleLine();
        stacked.addView(large.text("Landscape", 16, large.text, true), new android.widget.LinearLayout.LayoutParams(-2, -2));
        TextView stackedBadge = large.text("Experimental", 11, large.warning, false);
        stacked.badge(stackedBadge);
        stacked.measure(View.MeasureSpec.makeMeasureSpec(large.dp(480), View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        stacked.layout(0, 0, stacked.getMeasuredWidth(), stacked.getMeasuredHeight());
        assertFalse(badgeSitsWhole("large text", stacked, stackedBadge));
        assertEquals(0, stackedBadge.getLeft());
    }

    /** Asserts the badge reads as one whole line, beside a one-line title or under the title; true when beside. */
    private static boolean badgeSitsWhole(String what, SettingsUi.TitleLine line, TextView badge) {
        TextView title = (TextView) line.getChildAt(0);
        assertEquals(what, 1, badge.getLayout().getLineCount());
        assertTrue(what + " badge cut to " + badge.getWidth() + " px",
            badge.getWidth() >= badge.getPaddingLeft() + badge.getPaddingRight() + badge.getLayout().getLineWidth(0));
        assertTrue(what + " badge spills past its line", badge.getRight() <= line.getWidth());
        if (line.sideBySide()) {
            assertEquals(what, 1, title.getLayout().getLineCount());
            // Beside it, the badge keeps an 8 dp gap from the title, even on a line that was stacked before.
            int gap = (int) (8 * line.getResources().getDisplayMetrics().density);
            assertTrue(what + " badge " + (badge.getLeft() - title.getRight()) + " px from its title",
                badge.getLeft() - title.getRight() >= gap);
            return true;
        }
        assertTrue(what, badge.getTop() >= title.getBottom());
        return false;
    }
}
