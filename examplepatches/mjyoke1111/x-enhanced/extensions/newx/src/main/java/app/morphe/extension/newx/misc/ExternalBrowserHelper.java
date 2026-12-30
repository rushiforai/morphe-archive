/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.newx.misc;

import androidx.annotation.Nullable;

import app.morphe.extension.crimera.settings.SettingsRegistry;

/**
 * Runtime backing for "NewX: External browser & link hygiene".
 *
 * <p>Controls forcing external browser navigation and dynamic feature-switch overrides for the
 * in-app link sheet, WebView preloading/prefetching, and link attribution parameters.
 */
public final class ExternalBrowserHelper {
    static final String ALWAYS_EXTERNAL_BROWSER_SETTING = "newx.links.always_external_browser";
    static final String DISABLE_LINK_SHEET_SETTING = "newx.links.disable_link_sheet";
    static final String DISABLE_WEBVIEW_PREFETCH_SETTING = "newx.links.disable_webview_prefetch";

    private static final String FLAG_LINK_SHEET = "link_post_detail_sheet_enabled";
    private static final String FLAG_WEBVIEW_URL_PREFETCH = "android_webview_url_prefetch_enabled";
    private static final String FLAG_WEBVIEW_PRELOAD = "android_webview_preload_enabled";
    private static final String FLAG_WEBVIEW_EAGER_PRELOAD = "android_webview_eager_preload_enabled";
    private static final String FLAG_UNIFIED_CARDS_URL_PARAMS =
            "unified_cards_destination_url_params_enabled";
    private static final String FLAG_SHARE_LINK_ATTRIBUTION =
            "x_lite_share_link_attribution_enabled";

    private ExternalBrowserHelper() {
    }

    /**
     * Hook target invoked from NewX's navigation link opening mode getter. When {@code true},
     * forces {@code EXTERNAL_BROWSER} so web links open directly in the user's default browser.
     */
    public static boolean shouldAlwaysOpenExternally() {
        return SettingsRegistry.getBooleanOrDefault(ALWAYS_EXTERNAL_BROWSER_SETTING, false);
    }

    /**
     * Hook target invoked before {@code FeatureSwitchStore.resolveBoolean}. Overrides link hygiene
     * feature switches to {@code false} when their corresponding user toggle is enabled.
     */
    public static boolean resolveBooleanFlag(@Nullable String key, boolean currentValue) {
        if (key == null) return currentValue;
        return switch (key) {
            case FLAG_LINK_SHEET ->
                    SettingsRegistry.getBooleanOrDefault(DISABLE_LINK_SHEET_SETTING, false)
                            ? false
                            : currentValue;
            case FLAG_WEBVIEW_URL_PREFETCH,
                    FLAG_WEBVIEW_PRELOAD,
                    FLAG_WEBVIEW_EAGER_PRELOAD,
                    FLAG_UNIFIED_CARDS_URL_PARAMS,
                    FLAG_SHARE_LINK_ATTRIBUTION ->
                    SettingsRegistry.getBooleanOrDefault(DISABLE_WEBVIEW_PREFETCH_SETTING, false)
                            ? false
                            : currentValue;
            default -> currentValue;
        };
    }

    /** Pure-logic helper for deterministic unit tests. */
    static boolean resolveBooleanFlag(
            @Nullable String key,
            boolean currentValue,
            boolean disableLinkSheet,
            boolean disableWebViewPrefetch
    ) {
        if (key == null) return currentValue;
        return switch (key) {
            case FLAG_LINK_SHEET -> disableLinkSheet ? false : currentValue;
            case FLAG_WEBVIEW_URL_PREFETCH,
                    FLAG_WEBVIEW_PRELOAD,
                    FLAG_WEBVIEW_EAGER_PRELOAD,
                    FLAG_UNIFIED_CARDS_URL_PARAMS,
                    FLAG_SHARE_LINK_ATTRIBUTION ->
                    disableWebViewPrefetch ? false : currentValue;
            default -> currentValue;
        };
    }
}
