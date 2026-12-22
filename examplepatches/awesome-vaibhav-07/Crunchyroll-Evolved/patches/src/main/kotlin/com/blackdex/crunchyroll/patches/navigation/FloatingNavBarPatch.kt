package com.blackdex.crunchyroll.patches.navigation

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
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

@Suppress("unused")
val floatingNavBarPatch = patch(
    name = "Floating Liquid Glass NavBar & Search",
    description = "Floating translucent bottom navigation bar (View + Compose MobileBottomNavigation), top search/icon pills (MainTopAppBar), and Search toolbar with GPU RenderEffect/AGSL refraction (API 29+) and StackBlur fallback.",
    default = true
) {
    category(Constants.CATEGORY_NAV)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, removeFloatingNavBarClasses)
    extendWith("extensions/ov_floating_navbar.mpe")

    execute { }
}
