package app.bin0culars.patches.reddit.layout.glassnav

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_SEARCH_TABS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSlider
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions

private const val TABS_EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/GlassTopTabs;"

internal fun hookTopTabs(
    modifierType: String,
    sites: TopTabsSites,
) {
    addTopTabsSizeSettings()
    fillBridge(
        "newWeight",
        """
            new-instance p0, ${sites.weightType}
            invoke-direct { p0, p1, p2 }, ${sites.weightType}-><init>(FZ)V
            return-object p0
        """,
        extensionClass = TABS_EXTENSION_CLASS,
    )
    fillBridge(
        "thenModifier",
        """
            check-cast p0, $modifierType
            check-cast p1, $modifierType
            invoke-interface { p0, p1 }, ${sites.thenRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = TABS_EXTENSION_CLASS,
    )
    sites.wrapperMethod.addInstructions(
        0,
        """
            invoke-static/range { p${sites.wrapperModReg} .. p${sites.wrapperModReg} }, $SEARCH_EXTENSION_CLASS->tabsModifier(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object p${sites.wrapperModReg}
            check-cast p${sites.wrapperModReg}, $modifierType
        """.trimIndent(),
    )
    val tabBarSmali = buildString {
        sites.indicatorSites?.let { indicator ->
            append("invoke-static/range { p${indicator.pagerReg} .. p${indicator.pagerReg} }, ")
            append("$SEARCH_EXTENSION_CLASS->setHomePager(Ljava/lang/Object;)V\n")
        }
        append("invoke-static/range { p${sites.evenlyReg} .. p${sites.evenlyReg} }, ")
        append("$SEARCH_EXTENSION_CLASS->tabsEvenly(Z)Z\n")
        append("move-result p${sites.evenlyReg}")
    }
    sites.tabBarMethod.addInstructions(0, tabBarSmali)
    sites.headerTabsSites?.let(::hookHeaderTabsHeight)
    sites.indicatorSites?.let { hookTabIndicator(modifierType, it) }
    hookTopTabsLabel(modifierType, sites)
    hookTopTabsRowPadding(sites.tabBarMethod)
    sites.tabBarHeightRef?.let { hookTabBarHeight(sites.tabBarMethod, it) }
}

private fun addTopTabsSizeSettings() {
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "glass_top_tabs",
            section = NAVIGATION,
            parentKey = "glass_navigation_search",
            title = "Glass tabs",
            summary = "Draws the Home tabs on a glass capsule with a pill on the selected tab. Off shows plain tabs with an underline.",
            aiHint = "Wrap the top feed switcher in a translucent floating capsule instead of underlines",
            default = true,
            group = NAV_SEARCH_TABS,
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "glass_top_tabs_height",
            section = NAVIGATION,
            parentKey = "glass_navigation_search",
            title = "Tabs height",
            summary = "Phone only. Makes the Home tabs taller or shorter. Colours follow the bar.",
            aiHint = "How tall the upper feed switcher bar appears on phones",
            slider = BinocularsModsSlider(min = 80, max = 140, step = 5, unit = "%", default = 100),
            group = NAV_SEARCH_TABS,
        ),
    )
    addBinocularsModsSetting(
        BinocularsModsSetting(
            key = "glass_top_tabs_width",
            section = NAVIGATION,
            parentKey = "glass_navigation_search",
            title = "Tabs width",
            summary = "Phone only. Narrows the Home tabs towards the middle.",
            aiHint = "How wide the upper feed switcher capsule stretches across the screen",
            slider = BinocularsModsSlider(min = 60, max = 100, step = 5, unit = "%", default = 100),
            group = NAV_SEARCH_TABS,
        ),
    )
}
