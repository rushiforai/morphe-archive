/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for hushfeed (TikTok), 2026.
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.settings.preference;

import static org.junit.Assert.*;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Looper;
import android.preference.ListPreference;
import android.preference.Preference;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

/**
 * HushGram's 2026-12-28 settings look, carried over: the darker palette and 52 dp rows, grey glyphs
 * on the main page, a bar with the brand or the page's name and a search button, the search folded
 * behind it, text tabs, the one-sentence notice, and quieter rows (no leading icon, a short value at
 * the end of the title's line, the "Turn on ... first." line once per card). Found by tag, key and
 * shown text, the way a reader finds them.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w480dp-h960dp-night-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@SuppressWarnings("deprecation")
public class SettingsLookTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private final Map<Field, Boolean> statuses = new LinkedHashMap<>();

    public static class ThemeActivity extends Activity {
        @Override public void onCreate(Bundle state) {
            setTheme(android.R.style.Theme_Material_NoActionBar);
            super.onCreate(state);
            findViewById(android.R.id.content).setTag(SettingsActionBanner.CONTENT_ROOT_TAG);
        }
    }

    @Before public void installEveryPatch() throws Exception {
        for (Field field : SettingsStatus.class.getDeclaredFields()) {
            if (field.getType() == boolean.class && Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                statuses.put(field, field.getBoolean(null));
                field.setBoolean(null, true);
            }
        }
    }

    @After public void restore() throws Exception {
        for (var entry : statuses.entrySet()) entry.getKey().setBoolean(null, entry.getValue());
        Settings.GHOST_MODE.resetToDefault();
        Settings.NETWORK_PROXY.resetToDefault();
        Settings.RISK_NOTICE_DISMISSED.resetToDefault();
    }

    /** Item 1: page black, #121214 cards with no outline, 52 dp rows, 17 sp titles, 15 sp labels. */
    @Test public void thePaletteAndSizesAreHushGrams() throws Exception {
        assertEquals(0xFF121214, ScreenColors.DARK.card);
        assertEquals(0xFFA1A1A6, ScreenColors.DARK.summary);
        assertEquals(0xFF8E8E93, ScreenColors.DARK.hint);
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment page = attach(activity, "PLAYBACK");
            ListView list = list(page);
            int at = positionOf(list, Settings.AUTO_ADVANCE.key);
            View row = rendered(list, at);
            assertTrue("a row is under 52 dp", row.getMinimumHeight() >= dp(activity, 52));
            assertTrue("a row is over 52 dp and its card's air", row.getMinimumHeight() <= dp(activity, 52 + 12));
            TextView title = row.findViewById(android.R.id.title);
            assertEquals(sp(activity, 17), title.getTextSize(), 0.01f);
            assertEquals(0xFF121214, card(row).getColor().getDefaultColor());

            for (int position = 0; position < list.getAdapter().getCount(); position++) {
                if (!(list.getAdapter().getItem(position) instanceof SectionHeadingPreference)) continue;
                TextView label = rendered(list, position).findViewById(android.R.id.title);
                assertEquals("a label isn't 15 sp", sp(activity, 15), label.getTextSize(), 0.01f);
                assertFalse("a label is in capitals", label.isAllCaps());
                assertEquals(ScreenColors.DARK.summary, label.getCurrentTextColor());
                return;
            }
            fail("Playback has no label to look at");
        }
    }

    /** Item 2: a main page row leads with a 22 dp grey glyph and no tile. */
    @Test public void aMainPageRowLeadsWithAGreyGlyphAndNoTile() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            ImageView glyph = rendered(list, positionOf(list, "section_playback")).findViewById(android.R.id.icon);
            assertEquals(View.VISIBLE, glyph.getVisibility());
            assertEquals(dp(activity, 22), glyph.getLayoutParams().width);
            assertNull("the glyph sits on a coloured tile", glyph.getBackground());
            assertEquals(ScreenColors.DARK.summary, glyph.getImageTintList().getDefaultColor());
        }
    }

    /** Items 3 and 4: the bar holds the brand or the page's name and a search button; Back folds a search. */
    @Test public void theBarNamesThePageAndItsSearchButtonFoldsTheSearch() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            View page = home.getView();
            ViewGroup toolbar = page.findViewWithTag("hushpine_toolbar");
            View brand = page.findViewWithTag("hushpine_bar_brand");
            assertNotNull("the bar carries no brand", brand);
            assertTrue(brand.isShown());
            ImageView logo = page.findViewWithTag("hushpine_bar_logo");
            assertEquals(dp(activity, 26), logo.getHeight());
            TextView name = page.findViewWithTag("hushpine_page_title");
            assertEquals(sp(activity, 20), name.getTextSize(), 0.01f);
            assertEquals(Typeface.create("sans-serif-medium", Typeface.NORMAL), name.getTypeface());
            View search = page.findViewWithTag("hushpine_bar_search");
            assertNotNull("the bar has no search button", search);
            assertSame(search, toolbar.getChildAt(toolbar.getChildCount() - 1));
            assertEquals(dp(activity, 48), search.getWidth());
            assertNull("the version line is still on the page", page.findViewWithTag("hushpine-header-version"));

            ListView list = list(home);
            assertEquals("the search still takes a row on the page", 0,
                    rendered(list, positionOf(list, "action_search_settings")).getHeight());

            Preference playback = home.findPreference("section_playback");
            assertTrue(playback.getOnPreferenceClickListener().onPreferenceClick(playback));
            idle();
            TextView pageName = page.findViewWithTag("hushpine_bar_page_name");
            assertTrue("the page's name isn't in the bar", pageName.isShown());
            assertEquals("Playback", String.valueOf(pageName.getText()));
            assertFalse(brand.isShown());

            assertTrue(search.performClick());
            idle();
            assertTrue("the search didn't open", page.findViewWithTag("hushpine_bar_search_title").isShown());
            assertFalse(search.isShown());
            assertTrue("Back didn't end the search", home.closeInlineSearch());
            idle();
            assertTrue("ending the search didn't go back to the page", positionOf(list, Settings.AUTO_ADVANCE.key) >= 0);
            assertTrue(pageName.isShown());
            assertTrue("Back didn't leave the page", home.closeInlineSearch());
            idle();
            assertEquals(-1, positionOf(list, Settings.AUTO_ADVANCE.key));
            assertTrue(brand.isShown());
            assertFalse("Back on the main page stayed in settings", home.closeInlineSearch());
        }
    }

    /** Item 5: text tabs with an underline, no outline or glyph, and no head row over the page. */
    @Test public void aPagesTabsAreTextWithAnUnderlineAndItsHeadIsAirOnly() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment page = attach(activity, "PLAYBACK");
            ListView list = list(page);
            View strip = rendered(list, positionOf(list, "hushpine_category_chips")).findViewWithTag("hushpine_category_strip");
            assertNull("a tab carries a glyph", findImage(strip));
            View current = strip.findViewWithTag("section_playback");
            View other = strip.findViewWithTag("section_downloads");
            assertTrue(current.isSelected());
            assertTrue("a tab is under 48 dp", current.getHeight() >= dp(activity, 48));
            TextView currentName = findText(current);
            TextView otherName = findText(other);
            assertEquals(sp(activity, 15), currentName.getTextSize(), 0.01f);
            assertEquals(ScreenColors.DARK.title, currentName.getCurrentTextColor());
            assertEquals(ScreenColors.DARK.summary, otherName.getCurrentTextColor());
            assertFalse("the open tab is an outlined chip", outlined(current.getBackground()));
            assertFalse("a tab is an outlined chip", outlined(other.getBackground()));
            assertNotNull("the open tab has no underline", current.getBackground());

            for (int position = 0; position < list.getAdapter().getCount(); position++) {
                Object item = list.getAdapter().getItem(position);
                if (item instanceof SettingsMenuPreference && ((SettingsMenuPreference) item).isHero()) {
                    View head = rendered(list, position);
                    assertTrue("the page's head is more than air: " + head.getHeight(), head.getHeight() <= dp(activity, 12));
                    return;
                }
            }
            fail("the page has no head");
        }
    }

    /** Item 6: one sentence with See them and Got it, and See them lists the red ! switches. */
    @Test public void theNoticeIsOneSentenceAndSeeThemListsTheRedMarkSwitches() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            View card = rendered(list, positionOf(list, RiskNoticePreference.KEY));
            String words = String.valueOf(((TextView) card.findViewById(android.R.id.summary)).getText());
            assertTrue("the notice isn't a sentence: " + words, words.endsWith("."));
            assertFalse("the notice is more than one sentence: " + words,
                    words.substring(0, words.length() - 1).contains(". "));
            assertFalse("the notice claims a ban: " + words, words.toLowerCase(java.util.Locale.ROOT).contains("banned"));
            View see = card.findViewWithTag(RiskNoticePreference.SEE_TAG);
            View gotIt = card.findViewWithTag(RiskNoticePreference.BUTTON_TAG);
            assertNotNull(see);
            assertNotNull(gotIt);
            assertEquals("See them", String.valueOf(((TextView) see).getText()));
            assertEquals("the card has more than See them and Got it", 2, ((ViewGroup) see.getParent()).getChildCount());
            assertTrue("See them doesn't come before Got it", see.getRight() <= gotIt.getLeft());
            assertEquals("Got it doesn't end the card's line",
                    ((View) gotIt.getParent()).getWidth(), gotIt.getRight());

            assertTrue(see.performClick());
            idle();
            java.util.Set<String> found = new java.util.HashSet<>();
            for (int position = 0; position < list.getAdapter().getCount(); position++) {
                Object item = list.getAdapter().getItem(position);
                if (item instanceof Preference && ((Preference) item).getTitle() != null) {
                    found.add(String.valueOf(((Preference) item).getTitle()));
                }
            }
            for (String marked : new String[]{"Ghost mode", "Hide online status", "Stop analytics and tracking",
                    "Hide CAPTCHA popups", "Keep unsent messages"}) {
                assertTrue("See them didn't list " + marked + ": " + found, found.contains(marked));
            }
            assertFalse("See them listed a switch TikTok can't see: " + found, found.contains("Hide root"));
        }
    }

    /** Item 6: a build with none of the red ! switches has no See them to show an empty list. */
    @Test public void aBuildWithNoRedMarkSwitchesHasNoSeeThem() throws Exception {
        for (Field field : statuses.keySet()) field.setBoolean(null, false);
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            View card = rendered(list, positionOf(list, RiskNoticePreference.KEY));
            assertNull(card.findViewWithTag(RiskNoticePreference.SEE_TAG));
            assertNotNull(card.findViewWithTag(RiskNoticePreference.BUTTON_TAG));
        }
    }

    /** Item 7: a page's rows have no leading icon, and a short value ends the title's line. */
    @Test public void pageRowsHaveNoIconAndAShortValueEndsTheTitlesLine() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment page = attach(activity, "DOWNLOADS");
            ListView list = list(page);
            View plain = rendered(list, positionOf(list, "download_video_quality"));
            ImageView icon = plain.findViewById(android.R.id.icon);
            assertTrue("a page row leads with an icon", icon == null || !icon.isShown());
            assertTrue(page.findPreference("download_video_quality") instanceof ListPreference);
            TextView summary = plain.findViewById(android.R.id.summary);
            assertTrue("the value isn't shown", summary.isShown());
            assertTrue("the value is long: " + summary.getText(), summary.getText().length() <= 24);
            RelativeLayout.LayoutParams at = (RelativeLayout.LayoutParams) summary.getLayoutParams();
            assertEquals("the value isn't on the title's line", android.R.id.title,
                    at.getRule(RelativeLayout.ALIGN_BASELINE));
            // A laid-out RelativeLayout reads ALIGN_PARENT_END back as ALIGN_PARENT_RIGHT.
            assertTrue("the value doesn't end the line",
                    at.getRule(RelativeLayout.ALIGN_PARENT_END) == RelativeLayout.TRUE
                            || at.getRule(RelativeLayout.ALIGN_PARENT_RIGHT) == RelativeLayout.TRUE);
        }
    }

    /** Item 7: a card says "Turn on Network proxy first." once, and a greyed row's card isn't dimmed. */
    @Test public void aCardSaysWhatToTurnOnFirstOnceAndKeepsItsEdge() throws Exception {
        Settings.NETWORK_PROXY.save(false);
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment page = attach(activity, "REGION");
            ListView list = list(page);
            // Proxy type heads the card's proxy rows, and every one of them waits on the same switch.
            int first = positionOf(list, Settings.NETWORK_PROXY_TYPE.key);
            int host = positionOf(list, Settings.NETWORK_PROXY_HOST.key);
            int next = positionOf(list, Settings.NETWORK_PROXY_PORT.key);
            assertEquals("the proxy rows aren't one under the other", first + 1, host);
            assertEquals("the proxy rows aren't one under the other", host + 1, next);
            assertFalse(page.findPreference(Settings.NETWORK_PROXY_PORT.key).isEnabled());
            assertTrue("the first row doesn't say what to turn on", summaryOf(rendered(list, first)).contains("first."));
            View middle = rendered(list, host);
            assertFalse("the next row says it again: " + summaryOf(middle), summaryOf(middle).contains("first."));
            View row = rendered(list, next);
            assertFalse("the next row says it again: " + summaryOf(row), summaryOf(row).contains("first."));
            assertEquals("a greyed row's card is dimmed", 0xFF121214, card(row).getColor().getDefaultColor());
            assertEquals(255, row.getBackground().getAlpha());
        }
    }


    /** Item 7: a switch's "?" sits in a column by the switch, and a short value's name keeps the row's start. */
    @Test public void theMarkSitsBySwitchAndAValuesNameKeepsTheStart() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment page = attach(activity, "PLAYBACK");
            ListView list = list(page);
            View row = rendered(list, positionOf(list, Settings.AUTO_ADVANCE.key));
            TextView title = row.findViewById(android.R.id.title);
            assertTrue("the switch has no ?", title.getCompoundDrawablesRelative()[2] instanceof RowMarks.Mark);
            View text = (View) title.getParent();
            assertEquals("the ? isn't at the end of the text column", text.getWidth() - text.getPaddingRight(), title.getRight());
            View widget = row.findViewById(android.R.id.widget_frame);
            int[] mark = new int[2];
            int[] knob = new int[2];
            title.getLocationOnScreen(mark);
            widget.getLocationOnScreen(knob);
            int gap = knob[0] - (mark[0] + title.getWidth());
            assertTrue("the ? isn't by the switch: " + gap + " px", gap >= 0 && gap <= dp(activity, 24));

            PineDramaPreferenceFragment downloads = attach(activity, "DOWNLOADS");
            ListView choices = list(downloads);
            View choice = rendered(choices, positionOf(choices, "download_video_quality"));
            TextView name = choice.findViewById(android.R.id.title);
            assertEquals("a short value's name left the row's start", 0, name.getLeft());
        }
    }

    /** Item 8: Report a problem shows its name alone, with what it does behind its "?". */
    @Test public void reportAProblemShowsItsNameWithItsLineBehindTheMark() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            View row = rendered(list, positionOf(list, PineDramaPreferenceFragment.REPORT_PROBLEM_KEY));
            TextView summary = row.findViewById(android.R.id.summary);
            assertFalse("Report a problem still shows its line", summary != null && summary.isShown());
            TextView title = row.findViewById(android.R.id.title);
            assertEquals("Report a problem", String.valueOf(title.getText()));
            assertTrue("what it does isn't behind a ?", title.getCompoundDrawablesRelative()[2] instanceof RowMarks.Mark);
        }
    }

    /** Export settings and Import settings say what they do behind their ?, like Report a problem. */
    @Test public void exportAndImportKeepWhatTheyDoBehindTheirMark() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            PineDramaPreferenceFragment home = attach(activity, null);
            ListView list = list(home);
            for (String key : new String[]{PineDramaPreferenceFragment.EXPORT_KEY, PineDramaPreferenceFragment.IMPORT_KEY}) {
                View row = rendered(list, positionOf(list, key));
                TextView title = row.findViewById(android.R.id.title);
                assertTrue(title.getText() + " has no ?", title.getCompoundDrawablesRelative()[2] instanceof RowMarks.Mark);
                TextView summary = row.findViewById(android.R.id.summary);
                assertFalse(title.getText() + " shows its line instead", summary != null && summary.isShown());
            }
        }
    }

    /** The status card has no outline of its own, and Diagnostics is a plain text button like Got it. */
    @Test public void theStatusCardHasNoOutlineAndDiagnosticsIsPlainText() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            assertTrue("the check can't see an outline",
                    boxAtRest(SettingsUi.borderedSurface(activity, SettingsUi.RADIUS_SETTINGS_CARD, true)));
            try {
                for (boolean dark : new boolean[]{false, true}) {
                    Utils.setIsDarkModeEnabled(dark);
                    String theme = dark ? "dark" : "light";
                    View holder = new SettingsStatusPreference(activity, "0.7.0", "48.3.4", () -> {}).getView(null, null);
                    Drawable card = holder.findViewWithTag(SettingsStatusPreference.ROW_TAG).getBackground();
                    assertTrue(theme + ": no card behind the status: " + card, card instanceof GradientDrawable);
                    assertFalse(theme + ": the status card has an outline", stroked((GradientDrawable) card));
                    TextView diagnostics = holder.findViewWithTag(SettingsStatusPreference.ACTION_TAG);
                    assertEquals("Diagnostics", String.valueOf(diagnostics.getText()));
                    assertFalse(theme + ": Diagnostics sits in a box or pill", boxAtRest(diagnostics.getBackground()));
                    assertEquals(theme + ": Diagnostics isn't Got it's size",
                            sp(activity, 15), diagnostics.getTextSize(), 0.01f);
                    assertFalse(theme + ": Diagnostics is heavier than Got it",
                            (diagnostics.getTypeface().getStyle() & Typeface.BOLD) != 0);
                }
            } finally {
                org.robolectric.util.ReflectionHelpers.setStaticField(Utils.class, "isDarkModeEnabled", null);
            }
        }
    }

    /** The ? help sheet keeps its corners and colour with no outline, and Close is a plain text button. */
    @Test public void theHelpSheetHasNoOutlineAndItsCloseIsPlainText() throws Exception {
        try (var owner = Robolectric.buildActivity(ThemeActivity.class).setup().visible()) {
            Activity activity = owner.get();
            Utils.setContext(activity);
            android.app.AlertDialog sheet = RowMarks.show(activity, "Hide a VPN connection",
                    "Apps on this phone can't tell a VPN is on.");
            idle();
            Drawable panel = sheet.getWindow().getDecorView().getBackground();
            if (panel instanceof InsetDrawable) panel = ((InsetDrawable) panel).getDrawable();
            assertTrue("the sheet lost its panel: " + panel, panel instanceof GradientDrawable);
            GradientDrawable shape = (GradientDrawable) panel;
            assertFalse("the sheet has an outline", stroked(shape));
            assertEquals("the sheet lost its corners", dp(activity, SettingsUi.RADIUS_SETTINGS_CARD),
                    shape.getCornerRadius(), 0.01f);
            assertEquals("the sheet lost its colour", SettingsUi.liftedSurface(), shape.getColor().getDefaultColor());
            android.widget.Button close = sheet.getButton(android.content.DialogInterface.BUTTON_POSITIVE);
            assertEquals("Close", String.valueOf(close.getText()));
            assertFalse("Close sits in a box or pill", boxAtRest(close.getBackground()));
            sheet.dismiss();
        }
    }

    private static String summaryOf(View row) {
        TextView summary = row.findViewById(android.R.id.summary);
        return summary == null || !summary.isShown() ? "" : String.valueOf(summary.getText());
    }

    private static GradientDrawable card(View row) {
        Drawable background = row.getBackground();
        if (background instanceof RippleDrawable) background = ((RippleDrawable) background).getDrawable(0);
        assertTrue("no card behind the row: " + background, background instanceof InsetDrawable);
        Drawable surface = ((InsetDrawable) background).getDrawable();
        assertTrue(surface instanceof GradientDrawable);
        return (GradientDrawable) surface;
    }

    /** Whether [background] draws a chip's rounded, outlined box anywhere in its layers. */
    private static boolean outlined(Drawable background) {
        if (background instanceof GradientDrawable) return true;
        if (background instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable layers = (android.graphics.drawable.LayerDrawable) background;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                if (layers.getId(i) == android.R.id.mask) continue;
                if (outlined(layers.getDrawable(i))) return true;
            }
        }
        return false;
    }

    /**
     * Whether [background] paints anything at rest outside a ripple's mask: an outline, or a fill
     * that isn't clear. A press ripple, or a focus wash that's clear until focus, doesn't count.
     */
    private static boolean boxAtRest(Drawable background) throws Exception {
        if (background instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.LayerDrawable layers = (android.graphics.drawable.LayerDrawable) background;
            for (int i = 0; i < layers.getNumberOfLayers(); i++) {
                if (layers.getId(i) == android.R.id.mask) continue;
                if (boxAtRest(layers.getDrawable(i))) return true;
            }
            return false;
        }
        if (background instanceof GradientDrawable) {
            GradientDrawable shape = (GradientDrawable) background;
            if (stroked(shape)) return true;
            android.content.res.ColorStateList fill = shape.getColor();
            return fill != null && android.graphics.Color.alpha(fill.getColorForState(new int[0], fill.getDefaultColor())) != 0;
        }
        if (background instanceof android.graphics.drawable.ColorDrawable) {
            return android.graphics.Color.alpha(((android.graphics.drawable.ColorDrawable) background).getColor()) != 0;
        }
        return background != null;
    }

    /** Whether [shape] carries an outline: its state's stroke width, which stays -1 with none. */
    private static boolean stroked(GradientDrawable shape) throws Exception {
        Object state = shape.getConstantState();
        Field width = state.getClass().getDeclaredField("mStrokeWidth");
        width.setAccessible(true);
        return width.getInt(state) > 0;
    }

    private static ImageView findImage(View view) {
        if (view instanceof ImageView && view.getVisibility() == View.VISIBLE) return (ImageView) view;
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                ImageView found = findImage(((ViewGroup) view).getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static TextView findText(View view) {
        if (view instanceof TextView) return (TextView) view;
        if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                TextView found = findText(((ViewGroup) view).getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static PineDramaPreferenceFragment attach(Activity activity, String section) {
        PineDramaPreferenceFragment fragment = new PineDramaPreferenceFragment();
        if (section != null) {
            Bundle arguments = new Bundle();
            arguments.putString("morphe_settings_section", section);
            fragment.setArguments(arguments);
        }
        activity.getFragmentManager().beginTransaction().replace(android.R.id.content, fragment).commit();
        activity.getFragmentManager().executePendingTransactions();
        idle();
        return fragment;
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private static ListView list(PineDramaPreferenceFragment fragment) {
        return fragment.getView().findViewById(android.R.id.list);
    }

    private static int positionOf(ListView list, String key) {
        for (int position = 0; position < list.getAdapter().getCount(); position++) {
            Object item = list.getAdapter().getItem(position);
            if (item instanceof Preference && key.equals(((Preference) item).getKey())) return position;
        }
        return -1;
    }

    private static View rendered(ListView list, int position) {
        assertTrue("the row isn't in the list", position >= 0);
        list.setSelectionFromTop(position, 0);
        idle();
        View row = list.getChildAt(position - list.getFirstVisiblePosition());
        assertNotNull("the row didn't render", row);
        return row;
    }

    private static int dp(Activity activity, int value) {
        return SettingsUi.dp(activity, value);
    }

    private static float sp(Activity activity, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, activity.getResources().getDisplayMetrics());
    }
}
