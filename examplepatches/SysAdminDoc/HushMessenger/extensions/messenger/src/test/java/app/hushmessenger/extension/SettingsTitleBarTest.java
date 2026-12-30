package app.hushmessenger.extension;

import android.app.Activity;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import static org.junit.Assert.*;

/**
 * HushGram's 2026-12-28 bar: Back, then the logo and HushMessenger on the main page, a category's name on its page or
 * Search settings during a search, and the search button at the end. No header row, and the version line sits in About.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "w400dp-h900dp-mdpi")
public class SettingsTitleBarTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.only();
    }

    @After public void scaleBack() {
        RuntimeEnvironment.setFontScale(1f);
    }

    @Test public void barShowsTheLogoAndNameOnTheMainPageWithSearchAtItsEnd() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 900);
            LinearLayout bar = root.findViewWithTag("bar");
            LinearLayout names = root.findViewWithTag("bar_names");
            ImageButton search = root.findViewWithTag("search_button");
            // One order in every state: Back, the names, search.
            assertSame(root.findViewWithTag("back"), bar.getChildAt(0));
            assertSame(names, bar.getChildAt(1));
            assertSame(search, bar.getChildAt(2));
            assertSame(root.findViewWithTag("search_title"), names.getChildAt(0));
            assertSame(root.findViewWithTag("page_name"), names.getChildAt(1));
            assertSame(root.findViewWithTag(SettingsHeader.BRAND), names.getChildAt(2));

            LinearLayout brand = root.findViewWithTag(SettingsHeader.BRAND);
            ImageView icon = brand.findViewWithTag(SettingsHeader.ICON);
            TextView name = brand.findViewWithTag(SettingsHeader.NAME);
            assertTrue(brand.isShown());
            assertFalse(root.findViewWithTag("page_name").isShown());
            assertFalse(root.findViewWithTag("search_title").isShown());
            assertEquals(26, icon.getWidth());
            assertEquals(26, icon.getHeight());
            assertEquals(SettingsHeader.LOGO_GAP_DP, left(name) - (left(icon) + icon.getWidth()));
            assertEquals("HushMessenger", name.getText().toString());
            assertEquals(20f, name.getTextSize(), 0.01f);
            assertEquals(1, name.getMaxLines());
            assertEquals(android.text.TextUtils.TruncateAt.END, name.getEllipsize());
            assertEquals("Plain title color, no gradient", new SettingsUi(screen.get(), SettingsTheme.light(screen.get())).text, name.getCurrentTextColor());
            assertNull(name.getPaint().getShader());
            assertFalse(ShimmerTitle.wears(name));
            assertTrue(name.createAccessibilityNodeInfo().isHeading());
            assertEquals(View.IMPORTANT_FOR_ACCESSIBILITY_NO, icon.getImportantForAccessibility());
            for (View part : new View[] {brand, icon, name}) {
                assertFalse("Nothing on the brand can be tapped", part.isClickable());
                assertFalse(part.hasOnClickListeners());
            }

            // The search button ends the bar the way Back starts it: 48 dp, its glyph 16 dp in from the edge.
            assertTrue(search.isShown());
            assertEquals(48, search.getWidth());
            assertEquals(48, search.getHeight());
            assertEquals(new SettingsText(screen.get()).get("search_settings"), search.getContentDescription().toString());
            Rect place = new Rect();
            assertTrue(search.getGlobalVisibleRect(place));
            assertEquals(396, place.right);

            // No header row on the page: the version line sits under About.
            TextView version = root.findViewWithTag(SettingsHeader.VERSION);
            assertFalse(version.isShown());
            View about = root.findViewWithTag("about");
            assertTrue("The version is in About", isInside(version, about));
            assertNull(root.findViewWithTag("page_header"));
            assertNull(root.findViewWithTag("wordmark"));
        }
    }

    @Test public void versionLineIsolatesBothVersionsAndCopesWithoutMessengers() {
        SettingsText text = new SettingsText(RuntimeEnvironment.getApplication());
        String patches = (char) 0x2068 + BuildConfig.VERSION_NAME + (char) 0x2069;
        String messenger = (char) 0x2068 + "548.0.0.42.75" + (char) 0x2069;
        assertEquals(text.get("header_version", patches, messenger), SettingsHeader.versionLine(text, " 548.0.0.42.75 "));
        assertTrue(SettingsHeader.versionLine(text, "548.0.0.42.75").contains(messenger));
        assertEquals(text.get("header_version_alone", patches), SettingsHeader.versionLine(text, null));
        assertEquals(text.get("header_version_alone", patches), SettingsHeader.versionLine(text, "  "));
        assertFalse(SettingsHeader.versionLine(text, null).contains("Messenger"));
    }

    @Test public void aboutShowsTheVersionLineForThisMessenger() throws Exception {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 900);
            root.findViewWithTag("category_about").performClick();
            layout(screen.get(), 400, 900);
            TextView version = root.findViewWithTag(SettingsHeader.VERSION);
            assertTrue(version.isShown());
            String messenger = screen.get().getPackageManager().getPackageInfo(screen.get().getPackageName(), 0).versionName;
            assertEquals(SettingsHeader.versionLine(new SettingsText(screen.get()), messenger), version.getText().toString());
        }
    }

    @Test public void aCategorysPageNamesItselfInTheBar() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 900);
            root.findViewWithTag("category_privacy").performClick();
            layout(screen.get(), 400, 900);
            TextView pageName = root.findViewWithTag("page_name");
            assertTrue(pageName.isShown());
            assertEquals(new SettingsText(screen.get()).get("privacy"), pageName.getText().toString());
            assertFalse(root.findViewWithTag(SettingsHeader.BRAND).isShown());
            assertTrue(root.findViewWithTag("search_button").isShown());
            // A long name shrinks to fit rather than losing letters.
            assertEquals(TextView.AUTO_SIZE_TEXT_TYPE_UNIFORM, pageName.getAutoSizeTextType());
            assertEquals(20f, pageName.getAutoSizeMaxTextSize(), 0.01f);
            assertEquals(Typeface.NORMAL, pageName.getTypeface().getStyle());
            assertTrue(pageName.createAccessibilityNodeInfo().isHeading());
            // No header row of its own: only a little room over the first card.
            assertNull(root.findViewWithTag("page_hero_title"));
            assertEquals(SettingsActivity.HERO_ROOM_DP, root.findViewWithTag("page_hero").getHeight());
            screen.get().onBackPressed();
            layout(screen.get(), 400, 900);
            assertTrue(root.findViewWithTag(SettingsHeader.BRAND).isShown());
            assertFalse(pageName.isShown());
        }
    }

    @Test public void searchButtonOpensTheFieldAndBackFoldsItBeforeLeavingThePage() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 900);
            EditText search = root.findViewWithTag("find_control");
            assertFalse("Folded on the main page", search.isShown());
            root.findViewWithTag("category_privacy").performClick();
            layout(screen.get(), 400, 900);
            assertFalse("Folded on a category's page", search.isShown());

            root.findViewWithTag("search_button").performClick();
            layout(screen.get(), 400, 900);
            assertTrue(search.isShown());
            assertTrue(search.hasFocus());
            assertFalse("The button goes while the field is open", root.findViewWithTag("search_button").isShown());
            assertTrue("Nothing typed: the page keeps its name", root.findViewWithTag("page_name").isShown());

            // Open with nothing typed: Back folds it and stays on the page.
            screen.get().onBackPressed();
            layout(screen.get(), 400, 900);
            assertFalse(search.isShown());
            assertTrue(root.findViewWithTag("page_name").isShown());
            assertFalse(screen.get().isFinishing());

            // Typed in: the bar says so, and one Back ends the search and folds the field.
            root.findViewWithTag("search_button").performClick();
            search.setText("People");
            layout(screen.get(), 400, 900);
            assertTrue(root.findViewWithTag("search_title").isShown());
            assertEquals(new SettingsText(screen.get()).get("search_settings"),
                root.<TextView>findViewWithTag("search_title").getText().toString());
            assertFalse(root.findViewWithTag("page_name").isShown());
            screen.get().onBackPressed();
            layout(screen.get(), 400, 900);
            assertEquals("", search.getText().toString());
            assertFalse(search.isShown());
            assertTrue(root.findViewWithTag("page_name").isShown());

            // The next Back leaves the page for the main page.
            screen.get().onBackPressed();
            layout(screen.get(), 400, 900);
            assertTrue(root.findViewWithTag(SettingsHeader.BRAND).isShown());
            assertFalse(screen.get().isFinishing());
        }
    }

    @Test public void theFieldIsFilledWithRoundedCornersAndAMagnifier() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 900);
            root.findViewWithTag("search_button").performClick();
            layout(screen.get(), 400, 900);
            EditText search = root.findViewWithTag("find_control");
            assertNotNull("A magnifier leads the field", search.getCompoundDrawablesRelative()[0]);
            assertEquals(new SettingsText(screen.get()).get("search_settings"), search.getHint().toString());
            Rect place = new Rect();
            assertTrue(search.getGlobalVisibleRect(place));
            assertEquals("On the cards' 16 dp line", SettingsUi.CARD_SIDE, place.left);
        }
    }

    @Test public void backIsANamedFortyEightDpTargetAtTheStart() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 900);
            ImageButton back = root.findViewWithTag("back");
            assertEquals(48, back.getWidth());
            assertEquals(48, back.getHeight());
            assertEquals(new SettingsText(screen.get()).get("back"), back.getContentDescription().toString());
            assertTrue(back.isClickable());
            assertTrue(back.hasOnClickListeners());
            assertTrue("The arrow turns around for right-to-left languages", back.getDrawable().isAutoMirrored());
            Rect place = new Rect();
            assertTrue(back.getGlobalVisibleRect(place));
            // The touch area reaches into the bar's padding, so the arrow itself sits 16 dp in.
            assertEquals(4, place.left);
            assertTrue("The name follows Back", left(root.findViewWithTag("bar_names")) >= place.right);
        }
    }

    @Test public void backSitsAtTheRightInRightToLeftLanguages() {
        // The pseudo right-to-left locale, which the settings lay out mirrored.
        RuntimeEnvironment.setQualifiers("ar-rXB-ldrtl-w400dp-h900dp-mdpi");
        RuntimeEnvironment.getApplication().getApplicationInfo().flags |= android.content.pm.ApplicationInfo.FLAG_SUPPORTS_RTL;
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 900);
            ImageButton back = root.findViewWithTag("back");
            Rect place = new Rect();
            assertTrue(back.getGlobalVisibleRect(place));
            assertEquals(396, place.right);
            assertEquals(View.LAYOUT_DIRECTION_RTL, back.getLayoutDirection());
            assertTrue(root.findViewWithTag("search_button").getGlobalVisibleRect(place));
            assertEquals(4, place.left);
        }
    }

    @Test @Config(qualifiers = "w320dp-h360dp-mdpi") public void shortWindowScrollsTheBarAwayWithThePage() {
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 320, 360);
            View bar = root.findViewWithTag("bar");
            assertTrue(isInside(bar, root.findViewWithTag("controls_page")));
            assertTrue(root.findViewWithTag(SettingsHeader.BRAND).isShown());
        }
    }

    @Test public void theLogoMakesRoomForTheNamePastATextScaleOfOnePointThree() {
        RuntimeEnvironment.setFontScale(1.5f);
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = layout(screen.get(), 400, 900);
            assertEquals(View.GONE, root.findViewWithTag(SettingsHeader.ICON).getVisibility());
            assertTrue(root.findViewWithTag(SettingsHeader.NAME).isShown());
        }
    }

    /**
     * HushGram's bar glyphs are its title's color (white on the dark look), not the blue of links. Back, search and the
     * Page up, Page down and Restart buttons that end a category page's tabs all are.
     */
    @Test @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    public void theBarsGlyphsAreTheTitlesColor() {
        for (boolean light : new boolean[] {false, true}) {
            Settings.preferences.edit().clear().putBoolean("light", light).commit();
            try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
                View root = layout(screen.get(), 400, 900);
                root.findViewWithTag("category_conversations").performClick();
                layout(screen.get(), 400, 900);
                int title = new SettingsUi(screen.get(), SettingsTheme.light(screen.get())).text;
                for (String tag : new String[] {"back", "search_button", "page_up", "page_down", "restart_icon"})
                    assertEquals((light ? "light " : "dark ") + tag, Integer.toHexString(title),
                        Integer.toHexString(ink(((ImageButton) root.findViewWithTag(tag)).getDrawable())));
            }
        }
    }

    /** The color of a glyph's solid pixels, as it draws now. */
    private static int ink(android.graphics.drawable.Drawable glyph) {
        int width = glyph.getIntrinsicWidth(), height = glyph.getIntrinsicHeight();
        android.graphics.Bitmap pixels = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888);
        try {
            glyph.setBounds(0, 0, width, height);
            glyph.draw(new android.graphics.Canvas(pixels));
            for (int y = 0; y < height; y++) for (int x = 0; x < width; x++)
                if ((pixels.getPixel(x, y) >>> 24) == 0xff) return pixels.getPixel(x, y);
        } finally { pixels.recycle(); }
        throw new AssertionError("The glyph has no solid pixel");
    }

    private static boolean isInside(View view, View ancestor) {
        for (View at = view; at != null; at = at.getParent() instanceof View ? (View) at.getParent() : null)
            if (at == ancestor) return true;
        return false;
    }

    private static int left(View view) {
        int[] spot = new int[2];
        view.getLocationInWindow(spot);
        return spot[0];
    }

    private static View layout(Activity activity, int width, int height) {
        View root = activity.getWindow().getDecorView();
        for (int pass = 0; pass < 2; pass++) {
            root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            root.layout(0, 0, width, height);
            Shadows.shadowOf(Looper.getMainLooper()).idle();
        }
        return root;
    }
}
