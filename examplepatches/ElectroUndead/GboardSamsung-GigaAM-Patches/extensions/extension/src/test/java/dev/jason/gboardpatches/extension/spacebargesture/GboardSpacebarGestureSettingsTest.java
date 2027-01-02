package dev.jason.gboardpatches.extension.spacebargesture;

import android.content.Context;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.ConscryptMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
@ConscryptMode(ConscryptMode.Mode.OFF)
public final class GboardSpacebarGestureSettingsTest {
    private Context context;

    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication();
        GboardSpacebarGestureSettings.invalidateCache();
        GboardSpacebarGestureSettings.writeSpacebarLanguageSwipeEnabled(
                context, GboardSpacebarGestureSettings.DEFAULT_SPACEBAR_LANGUAGE_SWIPE_ENABLED);
        GboardSpacebarGestureSettings.writeSpacebarLanguageChevronsEnabled(
                context, GboardSpacebarGestureSettings.DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED);
    }

    @After public void tearDown() {
        GboardSpacebarGestureSettings.invalidateCache();
    }

    @Test public void chevronsDefaultIsFalseAndKeysAreDistinct() {
        Assert.assertFalse(GboardSpacebarGestureSettings.DEFAULT_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED);
        Assert.assertFalse(GboardSpacebarGestureSettings.readSpacebarLanguageChevronsEnabled(context));
        Assert.assertNotEquals(
                GboardSpacebarGestureSettings.PREF_KEY_SPACEBAR_LANGUAGE_SWIPE_ENABLED,
                GboardSpacebarGestureSettings.PREF_KEY_SPACEBAR_LANGUAGE_CHEVRONS_ENABLED);
    }

    @Test public void chevronsAndSwipeTogglesAreIndependent() {
        Assert.assertTrue(GboardSpacebarGestureSettings.writeSpacebarLanguageChevronsEnabled(context, true));
        Assert.assertTrue(GboardSpacebarGestureSettings.readSpacebarLanguageChevronsEnabled(context));
        Assert.assertTrue(GboardSpacebarGestureSettings.readSpacebarLanguageSwipeEnabled(context));

        Assert.assertTrue(GboardSpacebarGestureSettings.writeSpacebarLanguageSwipeEnabled(context, false));
        Assert.assertFalse(GboardSpacebarGestureSettings.readSpacebarLanguageSwipeEnabled(context));
        Assert.assertTrue(GboardSpacebarGestureSettings.readSpacebarLanguageChevronsEnabled(context));

        Assert.assertTrue(GboardSpacebarGestureSettings.writeSpacebarLanguageChevronsEnabled(context, false));
        Assert.assertFalse(GboardSpacebarGestureSettings.readSpacebarLanguageChevronsEnabled(context));
        Assert.assertFalse(GboardSpacebarGestureSettings.readSpacebarLanguageSwipeEnabled(context));
    }

    @Test public void longPressModeDefaultsToCursorAndPersistsValidModes() {
        Assert.assertEquals(
                GboardSpacebarGestureSettings.LONG_PRESS_MODE_CURSOR,
                GboardSpacebarGestureSettings.readSpacebarLongPressMode(context));
        Assert.assertTrue(GboardSpacebarGestureSettings.writeSpacebarLongPressMode(
                context, GboardSpacebarGestureSettings.LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR));
        Assert.assertEquals(
                GboardSpacebarGestureSettings.LONG_PRESS_MODE_WEB_SEARCH_OR_CURSOR,
                GboardSpacebarGestureSettings.readSpacebarLongPressMode(context));
        Assert.assertEquals(
                GboardSpacebarGestureSettings.LONG_PRESS_MODE_CURSOR,
                GboardSpacebarGestureSettings.normalizeLongPressMode("invalid_mode"));
    }

    @Test public void hidingSelectedSearchAppResetsSelectionToAutoAndRestoreClearsHiddenSet() {
        Assert.assertTrue(GboardSpacebarGestureSettings.writeSpacebarSearchApp(
                context, "org.mozilla.firefox"));
        Assert.assertEquals("org.mozilla.firefox",
                GboardSpacebarGestureSettings.readSpacebarSearchApp(context));

        Assert.assertTrue(GboardSpacebarGestureSettings.hideSearchApp(
                context, "org.mozilla.firefox"));
        Assert.assertEquals(GboardSpacebarGestureSettings.SEARCH_APP_AUTO,
                GboardSpacebarGestureSettings.readSpacebarSearchApp(context));
        Assert.assertTrue(GboardSpacebarGestureSettings.readHiddenSearchApps(context)
                .contains("org.mozilla.firefox"));

        Assert.assertTrue(GboardSpacebarGestureSettings.restoreAllHiddenSearchApps(context));
        Assert.assertTrue(GboardSpacebarGestureSettings.readHiddenSearchApps(context).isEmpty());
    }
}
