/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import app.morphe.extension.crimera.settings.SettingsRegistry;
import app.morphe.extension.shared.settings.BooleanSetting;

public final class ExternalBrowserHelperTest {
    @Before
    public void clearSettingsBefore() throws ReflectiveOperationException {
        clearOwnedSettings();
    }

    @After
    public void clearSettingsAfter() throws ReflectiveOperationException {
        clearOwnedSettings();
    }

    private static void clearOwnedSettings() throws ReflectiveOperationException {
        Map<String, Object> map = settings();
        map.remove(ExternalBrowserHelper.ALWAYS_EXTERNAL_BROWSER_SETTING);
        map.remove(ExternalBrowserHelper.DISABLE_LINK_SHEET_SETTING);
        map.remove(ExternalBrowserHelper.DISABLE_WEBVIEW_PREFETCH_SETTING);
    }

    @Test
    public void alwaysExternalBrowserDefaultsOffAndReflectsToggle() throws ReflectiveOperationException {
        assertFalse(ExternalBrowserHelper.shouldAlwaysOpenExternally());

        BooleanSetting setting =
                new BooleanSetting(ExternalBrowserHelper.ALWAYS_EXTERNAL_BROWSER_SETTING, false, false);
        settings().put(ExternalBrowserHelper.ALWAYS_EXTERNAL_BROWSER_SETTING, setting);
        setting.save(true);

        assertTrue(ExternalBrowserHelper.shouldAlwaysOpenExternally());
    }

    @Test
    public void disableLinkSheetForcesFlagFalseOnlyWhenEnabled() throws ReflectiveOperationException {
        assertTrue(ExternalBrowserHelper.resolveBooleanFlag("link_post_detail_sheet_enabled", true));
        assertFalse(ExternalBrowserHelper.resolveBooleanFlag("link_post_detail_sheet_enabled", false));

        BooleanSetting setting =
                new BooleanSetting(ExternalBrowserHelper.DISABLE_LINK_SHEET_SETTING, false, false);
        settings().put(ExternalBrowserHelper.DISABLE_LINK_SHEET_SETTING, setting);
        setting.save(true);

        assertFalse(ExternalBrowserHelper.resolveBooleanFlag("link_post_detail_sheet_enabled", true));
        assertFalse(ExternalBrowserHelper.resolveBooleanFlag("link_post_detail_sheet_enabled", false));
    }

    @Test
    public void disableWebViewPrefetchForcesAllFiveHygieneFlagsFalseOnlyWhenEnabled()
            throws ReflectiveOperationException {
        String[] flags = {
                "android_webview_url_prefetch_enabled",
                "android_webview_preload_enabled",
                "android_webview_eager_preload_enabled",
                "unified_cards_destination_url_params_enabled",
                "x_lite_share_link_attribution_enabled",
        };
        for (String flag : flags) {
            assertTrue(ExternalBrowserHelper.resolveBooleanFlag(flag, true));
            assertFalse(ExternalBrowserHelper.resolveBooleanFlag(flag, false));
        }

        BooleanSetting setting =
                new BooleanSetting(ExternalBrowserHelper.DISABLE_WEBVIEW_PREFETCH_SETTING, false, false);
        settings().put(ExternalBrowserHelper.DISABLE_WEBVIEW_PREFETCH_SETTING, setting);
        setting.save(true);

        for (String flag : flags) {
            assertFalse("Expected false for " + flag, ExternalBrowserHelper.resolveBooleanFlag(flag, true));
        }
    }

    @Test
    public void unrelatedAndNullKeysArePreserved() {
        assertTrue(ExternalBrowserHelper.resolveBooleanFlag("some_unrelated_flag", true, true, true));
        assertFalse(ExternalBrowserHelper.resolveBooleanFlag("some_unrelated_flag", false, true, true));
        assertTrue(ExternalBrowserHelper.resolveBooleanFlag(null, true, true, true));
        assertFalse(ExternalBrowserHelper.resolveBooleanFlag(null, false, true, true));
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> settings() throws ReflectiveOperationException {
        Field field = SettingsRegistry.class.getDeclaredField("SETTINGS");
        field.setAccessible(true);
        return (Map<String, Object>) field.get(null);
    }
}
