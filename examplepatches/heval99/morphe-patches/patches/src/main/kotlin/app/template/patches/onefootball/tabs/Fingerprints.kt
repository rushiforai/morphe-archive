package app.template.patches.onefootball.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val TAB_TYPE = "Lcom/onefootball/android/bottomnavigation/BottomNavigationTabType;"
internal const val TABS_BUILDER = "Lcom/onefootball/android/bottomnavigation/BottomNavigationTabs\$Builder;"

// Builds the native bottom bar: setupTabs(), then one addTab(type)[.withBadge(..)].onClick(..) block
// per tab (some behind feature flags), then build().
internal object ShowDefaultBottomNavigationFingerprint : Fingerprint(
    definingClass = "Lcom/onefootball/android/bottomnavigation/BottomNavigationConfiguratorImpl;",
    name = "showDefaultBottomNavigation",
    returnType = "V",
    parameters = listOf("Lcom/onefootball/android/bottomnavigation/BottomNavigation;"),
    filters = listOf(
        methodCall(definingClass = TABS_BUILDER, name = "addTab", parameters = listOf(TAB_TYPE), returnType = TABS_BUILDER),
        methodCall(definingClass = TABS_BUILDER, name = "build", returnType = "V"),
    ),
)

// The tab an activity without its own tab highlights: BottomNavigationTabType.valueOf(the saved tab
// name), HOME when that fails.
internal object BottomNavigationActiveTabFingerprint : Fingerprint(
    definingClass = "Lde/motain/iliga/activity/OnefootballActivity;",
    name = "getBottomNavigationActiveTab",
    returnType = TAB_TYPE,
    parameters = emptyList(),
    strings = listOf("Cannot restore bottom navigation position from enum value"),
    filters = listOf(
        methodCall(definingClass = TAB_TYPE, name = "valueOf", parameters = listOf("Ljava/lang/String;"), returnType = TAB_TYPE),
    ),
)

internal const val SPLASH_ACTIVITY = "Lcom/onefootball/android/activity/FastLaunchSplashScreenActivity;"
private const val MAIN_CONTAINER = "Lcom/onefootball/core/navigation/MainContainerNavigation;"
private const val ACTIVITY_UTILS = "Lcom/onefootball/core/navigation/utils/ActivityUtils;"

// The first page after a normal start: the Flutter container when its remote flag is on, else Home.
internal object GoHomeFingerprint : Fingerprint(
    definingClass = SPLASH_ACTIVITY,
    name = "goHome",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = MAIN_CONTAINER, name = "isEnabled"),
        methodCall(definingClass = ACTIVITY_UTILS, name = "startActivity"),
        methodCall(definingClass = ACTIVITY_UTILS, name = "startActivity"),
    ),
)

// The Flutter bottom bar as JSON: the tab to open first (first parameter) and one buildRoute$tab(titles, id, route) +
// JSONArray.put per tab. The second parameter (since 15.156) turns a tab id into its title.
internal object FlutterBottomBarFingerprint : Fingerprint(
    definingClass = MAIN_CONTAINER,
    name = "buildRoute",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "L"),
    strings = listOf("initialTab", "tabs", "/bottom_navigation/?config="),
)
