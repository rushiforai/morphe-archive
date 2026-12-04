package app.smartlife.patches.smartlife.layout.navigation

import app.morphe.patcher.Fingerprint

/**
 * The app shell's navigation-bar builder (`np2.a(FragmentActivity)` in 7.12.6; R8 renames it).
 *
 * It walks its `List<TabConfig>` field (the tabs from `tab_config.json`, or the whole-house /
 * EAA / spatial tab sets), asks each ITabGetter for its fragment and tab view, and renumbers
 * `TabConfig.index` to the tab's position. Every way the home activity builds its tabs goes
 * through it, so filtering that list here removes a tab everywhere.
 *
 * Matched by its two log/exception strings and its single parameter (the activity, whose
 * androidx class name is obfuscated too).
 */
internal object TabListBuilderFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("invalid tab config", "no tab for single config"),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

/**
 * HomeThemeService.applyTheme(View, String, PropertyHolder, PropertyTransformer): the home theme
 * engine registers a named view here, and its DrawObserver then re-applies the property on
 * every pre-draw. "home_tab_bar" sets the TabWidget height (TabHeightTransformer) and background
 * (SkinTabTransformer), "home_tab_divider" the divider, and "home_tab_content" the tab content's
 * bottom margin (TabContentTransformer). Every theme registration goes through this method
 * (attachToTheme and the two-argument applyTheme both call it).
 */
internal object HomeThemeApplyFingerprint : Fingerprint(
    definingClass = "Lcom/thingclips/smart/home/theme/HomeThemeService;",
    name = "applyTheme",
    returnType = "V",
    parameters = listOf(
        "Landroid/view/View;",
        "Ljava/lang/String;",
        "Lcom/thingclips/smart/home/theme/api/PropertyHolder;",
        "Lcom/thingclips/smart/home/theme/api/PropertyTransformer;",
    ),
)
