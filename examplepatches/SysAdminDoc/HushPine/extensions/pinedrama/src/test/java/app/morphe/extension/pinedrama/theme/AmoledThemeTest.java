/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.extension.pinedrama.theme;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.app.Dialog;
import android.content.res.Resources;
import android.graphics.drawable.ColorDrawable;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.util.TypedValue;
import android.view.ContextThemeWrapper;
import android.view.View;
import android.webkit.WebView;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.diagnostics.HookStatus;
import app.morphe.extension.shared.settings.PausedProcess;
import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;
import app.morphe.extension.pinedrama.settings.preference.categories.ExtensionPreferenceCategory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * The AMOLED dark mode switch. With AMOLED dark theme patched in, the switch starts off, so every
 * theme PineDrama builds gets PineDrama's own grays back, and the Compose cards, the comment bar
 * and the web pages keep PineDrama's look. On, nothing changes. Here Material's light theme stands
 * in for the restore styles, so a restored theme reads light where the stock one reads dark. Most
 * tests turn the switch on first and off where they need it.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class AmoledThemeTest {
    private static final int BLACK = 0xFF000000;
    private static final int MOCHA = 0xFF181825;
    private static final String ACTIVITY_CENTER =
            "https://inapp.tiktokv.com/tpp/inapp/pns_product_activity_center/ac/home.html";

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before public void setUp() {
        AmoledTheme.resetForTests();
        HookStatus.clear();
        Settings.AMOLED_DARK_MODE.save(true);
        // The switch patch's registration, as a build with the default option has it.
        SettingsStatus.amoledDarkModeEnabled = true;
    }

    @After public void tearDown() {
        AmoledTheme.resetForTests();
        SettingsStatus.amoledDarkModeEnabled = false;
        PausedProcess.set(false);
        Settings.AMOLED_DARK_MODE.resetToDefault();
        Utils.setContext(RuntimeEnvironment.getApplication());
        HookStatus.clear();
    }

    private static Application app() {
        return RuntimeEnvironment.getApplication();
    }

    /** One stock attribute, the background, and Material's light theme as its restore style. */
    private static AmoledTheme.Ids lightRestore() {
        return new AmoledTheme.Ids(
                new int[]{android.R.attr.colorBackground},
                new int[]{android.R.style.Theme_Material_Light},
                android.R.style.Theme_Material_Light);
    }

    private static Resources.Theme theme(int style) {
        Resources.Theme theme = app().getResources().newTheme();
        theme.applyStyle(style, true);
        return theme;
    }

    private static int background(Resources.Theme theme) {
        TypedValue value = new TypedValue();
        assertTrue("the theme has a background", theme.resolveAttribute(android.R.attr.colorBackground, value, true));
        return value.data;
    }

    private static void switchOff() {
        Settings.AMOLED_DARK_MODE.save(false);
    }

    /** AMOLED dark theme is a default pick, so including it leaves PineDrama's grays alone. */
    @Test public void theSwitchStartsOffSoANewlyIncludedPatchKeepsPineDramasGrays() {
        assertFalse(Settings.AMOLED_DARK_MODE.defaultValue);
        assertTrue("the switch asks for a restart", Settings.AMOLED_DARK_MODE.rebootApp);
        Settings.AMOLED_DARK_MODE.resetToDefault();
        AmoledTheme.setForTests(BLACK, lightRestore());
        assertFalse(AmoledTheme.on());
        assertTrue(AmoledTheme.restoring());
    }

    @Test public void offPutsPineDramasGraysBack() {
        switchOff();
        AmoledTheme.setForTests(BLACK, lightRestore());
        assertFalse(AmoledTheme.on());
        assertTrue(AmoledTheme.restoring());
    }

    @Test public void withoutAmoledPatchedInNothingChanges() {
        switchOff();
        assertTrue("no color was baked in", AmoledTheme.on());
        long pineDramas = 0xFF1E1E1E00000000L;
        assertEquals(pineDramas, AmoledTheme.composeCard(pineDramas));
        Resources.Theme stock = theme(android.R.style.Theme_Material);
        int dark = background(stock);
        AmoledTheme.restore(stock);
        assertEquals(dark, background(stock));
    }

    @Test public void withTheSwitchLeftOutASavedOffIsIgnored() {
        // Patched with the option off: no hooks put the grays back, so the parts that ask on()
        // (Compose cards, comment bar, web pages) stay with the black resources.
        switchOff();
        SettingsStatus.amoledDarkModeEnabled = false;
        AmoledTheme.setForTests(MOCHA, lightRestore());
        assertTrue(AmoledTheme.on());
        assertFalse(AmoledTheme.restoring());
        assertEquals(((long) MOCHA & 0xFFFFFFFFL) << 32, AmoledTheme.composeCard(0xFF1E1E1E00000000L));
    }

    @Test public void theAnswerHoldsUntilTheNextStart() {
        switchOff();
        AmoledTheme.setForTests(BLACK, lightRestore());
        assertFalse(AmoledTheme.on());
        Settings.AMOLED_DARK_MODE.save(true);
        assertFalse("a screen never mixes the two looks", AmoledTheme.on());
    }

    @Test public void beforeTheAppHasAContextNothingIsDecided() {
        switchOff();
        AmoledTheme.setForTests(BLACK, lightRestore());
        Utils.setContext(null);
        try {
            assertTrue(AmoledTheme.on());
        } finally {
            Utils.setContext(app());
        }
        assertFalse("decided once there's a context", AmoledTheme.on());
    }

    @Test public void pausingHushPineReadsAsOff() {
        AmoledTheme.setForTests(BLACK, lightRestore());
        PausedProcess.set(true);
        assertFalse(AmoledTheme.on());
    }

    @Test public void composeCardsTakeTheColorOnlyWhileOn() {
        long pineDramas = 0xFF1E1E1E00000000L;
        AmoledTheme.setForTests(MOCHA, lightRestore());
        assertEquals("packed as Compose packs an sRGB color", 0xFF18182500000000L, AmoledTheme.composeCard(pineDramas));
        AmoledTheme.setForTests(BLACK, lightRestore());
        assertEquals(0xFF00000000000000L, AmoledTheme.composeCard(pineDramas));

        switchOff();
        AmoledTheme.setForTests(MOCHA, lightRestore());
        assertEquals(pineDramas, AmoledTheme.composeCard(pineDramas));
    }

    @Test public void aThemeSettingEverySurfaceTakesTheStyleForAll() {
        AmoledTheme.Ids ids = new AmoledTheme.Ids(
                new int[]{android.R.attr.colorBackground, android.R.attr.textColorPrimary}, new int[]{11, 12}, 99);
        assertArrayEquals(new int[]{99}, AmoledTheme.plan(theme(android.R.style.Theme_Material), ids));
    }

    @Test public void aSurfaceTheThemeNeverSetStaysUnset() {
        AmoledTheme.Ids ids = new AmoledTheme.Ids(
                new int[]{android.R.attr.colorBackground, android.R.attr.layout_width}, new int[]{11, 12}, 99);
        assertArrayEquals(new int[]{11}, AmoledTheme.plan(theme(android.R.style.Theme_Material), ids));
    }

    @Test public void withoutTheStyleForAllEachSurfaceGetsItsOwn() {
        AmoledTheme.Ids ids = new AmoledTheme.Ids(
                new int[]{android.R.attr.colorBackground, android.R.attr.textColorPrimary}, new int[]{11, 12}, 0);
        assertArrayEquals(new int[]{11, 12}, AmoledTheme.plan(theme(android.R.style.Theme_Material), ids));
        assertEquals(0, AmoledTheme.plan(theme(android.R.style.Theme_Material), AmoledTheme.Ids.NONE).length);
    }

    @Test
    @SuppressWarnings("deprecation")
    public void lookUpNumbersTheResourcesUntilOneIsMissing() {
        Map<String, Integer> named = new HashMap<>();
        named.put("attr/hushpine_amoled_stock_0", 0x7f010001);
        named.put("attr/hushpine_amoled_stock_1", 0x7f010002);
        named.put("attr/hushpine_amoled_stock_2", 0x7f010003);
        named.put("style/hushpine_amoled_restore_0", 0x7f100001);
        named.put("style/hushpine_amoled_restore_1", 0x7f100002);
        named.put("style/hushpine_amoled_restore_all", 0x7f100009);
        Resources base = app().getResources();
        Resources resources = new Resources(base.getAssets(), base.getDisplayMetrics(), base.getConfiguration()) {
            @Override
            public int getIdentifier(String name, String defType, String defPackage) {
                assertEquals("com.ss.android.ttmd.video", defPackage);
                Integer id = named.get(defType + "/" + name);
                return id == null ? 0 : id;
            }
        };

        AmoledTheme.Ids ids = AmoledTheme.lookUp(resources, "com.ss.android.ttmd.video");

        assertArrayEquals(new int[]{0x7f010001, 0x7f010002}, ids.stockAttributes);
        assertArrayEquals(new int[]{0x7f100001, 0x7f100002}, ids.restoreStyles);
        assertEquals(0x7f100009, ids.restoreAll);
    }

    @Test public void anApkWithoutTheResourcesHasNone() {
        assertSame(AmoledTheme.Ids.NONE, AmoledTheme.lookUp(app().getResources(), app().getPackageName()));
    }

    @Test public void whileOffEveryThemePineDramaBuildsGetsItsGraysBack() {
        int dark = background(theme(android.R.style.Theme_Material));
        int light = background(theme(android.R.style.Theme_Material_Light));
        assertNotEquals(dark, light);
        switchOff();
        AmoledTheme.setForTests(BLACK, lightRestore());

        Resources.Theme styled = app().getResources().newTheme();
        AmoledTheme.applyStyle(styled, android.R.style.Theme_Material, 1);
        assertEquals("applyStyle", light, background(styled));

        ContextThemeWrapper scene = new ContextThemeWrapper(app(), 0);
        AmoledTheme.setTheme(scene, android.R.style.Theme_Material);
        assertEquals("setTheme", light, background(scene.getTheme()));

        AmoledThemeWrapper wrapper = new AmoledThemeWrapper(app(), android.R.style.Theme_Material);
        assertEquals("a wrapper PineDrama makes", light, background(wrapper.getTheme()));

        Dialog dialog = new Dialog(app(), android.R.style.Theme_Material);
        AmoledTheme.dialog(dialog);
        assertEquals("a sheet or dialog", light, background(dialog.getContext().getTheme()));

        Resources.Theme activity = theme(android.R.style.Theme_Material);
        AmoledTheme.restore(activity);
        assertEquals("a screen's theme", light, background(activity));
    }

    @Test public void whileOnTheThemesKeepTheAmoledLook() {
        int dark = background(theme(android.R.style.Theme_Material));
        AmoledTheme.setForTests(BLACK, lightRestore());

        Resources.Theme styled = app().getResources().newTheme();
        AmoledTheme.applyStyle(styled, android.R.style.Theme_Material, 1);
        assertEquals(dark, background(styled));

        ContextThemeWrapper scene = new ContextThemeWrapper(app(), 0);
        AmoledTheme.setTheme(scene, android.R.style.Theme_Material);
        assertEquals(dark, background(scene.getTheme()));

        assertEquals(dark, background(new AmoledThemeWrapper(app(), android.R.style.Theme_Material).getTheme()));

        Dialog dialog = new Dialog(app(), android.R.style.Theme_Material);
        AmoledTheme.dialog(dialog);
        assertEquals(dark, background(dialog.getContext().getTheme()));
        AmoledTheme.dialog(null);
        AmoledTheme.restore((Resources.Theme) null);
        AmoledTheme.restore((android.content.Context) null);
    }

    /** The force flag comes in as an int, and zero keeps what the theme already set. */
    @Test public void applyStyleKeepsPineDramasForceFlag() {
        AmoledTheme.setForTests(BLACK, lightRestore());
        int dark = background(theme(android.R.style.Theme_Material));
        int light = background(theme(android.R.style.Theme_Material_Light));

        Resources.Theme kept = theme(android.R.style.Theme_Material_Light);
        AmoledTheme.applyStyle(kept, android.R.style.Theme_Material, 0);
        assertEquals(light, background(kept));

        Resources.Theme forced = theme(android.R.style.Theme_Material_Light);
        AmoledTheme.applyStyle(forced, android.R.style.Theme_Material, 1);
        assertEquals(dark, background(forced));
    }

    /** A dark page fills the comment bar, so a photo no longer shows through it. Off, it stays see-through. */
    @Test
    @Config(qualifiers = "night")
    public void theCommentBarFollowsTheSwitch() {
        AmoledTheme.setForTests(BLACK, lightRestore());
        View painted = new View(app());
        AmoledInputBar.paint(painted, MOCHA);
        assertEquals(MOCHA, ((ColorDrawable) painted.getBackground()).getColor());

        switchOff();
        AmoledTheme.setForTests(BLACK, lightRestore());
        View stock = new View(app());
        AmoledInputBar.paint(stock, MOCHA);
        assertNull("off, the bar keeps PineDrama's look", stock.getBackground());
        AmoledInputBar.paint(null, MOCHA);
    }

    @Test
    @Config(qualifiers = "notnight")
    public void aLightPageKeepsPineDramasCommentBar() {
        AmoledTheme.setForTests(BLACK, lightRestore());
        View bar = new View(app());
        AmoledInputBar.paint(bar, MOCHA);
        assertNull(bar.getBackground());
    }

    @Test public void webPagesFollowTheSwitch() {
        AmoledTheme.setForTests(BLACK, lightRestore());
        WebView painted = new WebView(app());
        AmoledWebPages.onPage(painted, ACTIVITY_CENTER, BLACK);
        assertNotNull(Shadows.shadowOf(painted).getLastEvaluatedJavascript());

        switchOff();
        AmoledTheme.setForTests(BLACK, lightRestore());
        WebView stock = new WebView(app());
        AmoledWebPages.onPage(stock, ACTIVITY_CENTER, BLACK);
        assertNull("off, the page keeps PineDrama's look", Shadows.shadowOf(stock).getLastEvaluatedJavascript());
    }

    /** Activity center's card token takes the color, under the page's dark scheme only. */
    @Test public void aWebPageTakesTheColorUnderItsDarkSchemeOnly() {
        AmoledTheme.setForTests(BLACK, lightRestore());
        WebView webView = new WebView(app());
        AmoledWebPages.onPage(webView, ACTIVITY_CENTER, BLACK);
        String script = Shadows.shadowOf(webView).getLastEvaluatedJavascript();
        assertNotNull("no script ran on Activity center", script);
        assertTrue(script, script.contains(AmoledWebPages.STYLE_ID));
        assertTrue(script, script.contains("--ui-page-grouped-2:#000000 !important"));
        assertTrue(script, script.contains("--UIPageGrouped2:#000000 !important"));
        assertTrue(script, script.contains("[data-tux-color-scheme=\\\"dark\\\"]"));
        assertTrue(script, script.contains(":not([data-tux-color-scheme=\\\"light\\\"])"));
        assertFalse("a light scheme selector set the tokens", script.contains("[data-tux-color-scheme=\\\"light\\\"]{"));
        assertTrue(HookStatus.report().toString().contains("amoled web pages"));

        assertEquals("#181825", AmoledWebPages.cssColor(MOCHA));
        assertTrue(AmoledWebPages.styleSheet(MOCHA).contains("--bg-primary:#181825 !important"));
        String css = AmoledWebPages.styleSheet(BLACK);
        assertFalse("a sheet's cards keep their gray like the native sheets", css.contains("sheet-grouped-2"));
        assertFalse(css, css.contains("SheetGrouped2"));
    }

    @Test public void pagesOutsidePineDramaAreLeftAlone() {
        AmoledTheme.setForTests(BLACK, lightRestore());
        WebView webView = new WebView(app());
        AmoledWebPages.onPage(webView, ACTIVITY_CENTER);
        AmoledWebPages.onPage(webView, "https://example.com/ac/home.html", BLACK);
        AmoledWebPages.onPage(webView, "http://inapp.tiktokv.com/plain-http", BLACK);
        AmoledWebPages.onPage(webView, null, BLACK);
        AmoledWebPages.onPage(null, ACTIVITY_CENTER, BLACK);
        assertNull("a script ran with no color baked in or on a page PineDrama doesn't own",
                Shadows.shadowOf(webView).getLastEvaluatedJavascript());
    }

    /** The row is on the App page only in a build that patched the switch in. */
    @Test public void theAppPageOffersTheSwitchOnlyWhenItIsPatchedIn() {
        assertTrue("with the switch patched in", appPageTitles().contains("AMOLED dark mode"));
        SettingsStatus.amoledDarkModeEnabled = false;
        assertFalse("without it", appPageTitles().contains("AMOLED dark mode"));
    }

    public static final class TestPreferenceActivity extends PreferenceActivity {}

    private static List<String> appPageTitles() {
        PreferenceActivity activity = Robolectric.buildActivity(TestPreferenceActivity.class).create().get();
        PreferenceScreen screen = activity.getPreferenceManager().createPreferenceScreen(activity);
        new ExtensionPreferenceCategory(activity, screen);
        List<String> titles = new ArrayList<>();
        collect(screen, titles);
        return titles;
    }

    private static void collect(PreferenceGroup group, List<String> titles) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (preference.getTitle() != null) titles.add(preference.getTitle().toString());
            if (preference instanceof PreferenceGroup) collect((PreferenceGroup) preference, titles);
        }
    }
}
