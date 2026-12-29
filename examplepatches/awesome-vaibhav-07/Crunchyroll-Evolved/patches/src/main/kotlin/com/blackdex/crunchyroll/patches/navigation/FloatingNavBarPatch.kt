package com.blackdex.crunchyroll.patches.navigation

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeFloatingNavBarClasses = removeBeforeExtend(
    "Lat0/e;",
    "Lcom/ellation/crunchyroll/presentation/main/BottomNavigationBarLayout;",
    "Lcom/ellation/crunchyroll/presentation/main/BottomNavigationTabItemLayout;",
    "Lcom/ellation/widgets/searchtoolbar/SearchToolbarLayout;",
    "Lit0/d0;",
    "Lit0/d0\$a;",
    "Lau0/q;"
)

/**
 * Hidden dependency patch that installs bottom navigation bar and SearchToolbar hooks.
 */
internal val floatingNavBarHooksPatch = patch {
    dependsOn(liquidGlassExtensionPatch, removeFloatingNavBarClasses)
    extendWith("extensions/ov_floating_navbar.mpe")

    execute { }
}

@Suppress("unused")
val navFloatingBottomBarPatch = featurePatch(
    name = "Floating Liquid Glass Bottom NavBar",
    description = "Floating translucent bottom navigation bar (View + Compose MobileBottomNavigation) with GPU RenderEffect/AGSL refraction (API 29+) and StackBlur fallback.",
    category = Constants.CATEGORY_NAV,
    flagMethod = "isNavFloatingBottomBar",
    floatingNavBarHooksPatch,
)

@Suppress("unused")
val navThreeButtonFixPatch = featurePatch(
    name = "3-Button Navigation Bar Fix",
    description = "Applies proper bottom navigation insets to android.R.id.content on Compose MobileMainActivity and View screens when 3-button or 2-button navigation is active.",
    category = Constants.CATEGORY_NAV,
    flagMethod = "isNavThreeButtonFix",
    floatingNavBarHooksPatch,
)

@Suppress("unused")
val navSearchToolbarGlassPatch = featurePatch(
    name = "Search Toolbar & Recent Searches Glass",
    description = "Applies translucent Liquid Glass pill styling to the Search toolbar and Recent Search items.",
    category = Constants.CATEGORY_NAV,
    flagMethod = "isNavSearchToolbarGlass",
    floatingNavBarHooksPatch,
)

@Suppress("unused")
val navAccountAvatarStylePatch = featurePatch(
    name = "Account Avatar Nav Tab Styling",
    description = "Preserves full-color profile photo tinting with a glowing circular selection ring on the Account bottom navigation tab.",
    category = Constants.CATEGORY_NAV,
    flagMethod = "isNavAccountAvatarStyle",
    floatingNavBarHooksPatch,
)
