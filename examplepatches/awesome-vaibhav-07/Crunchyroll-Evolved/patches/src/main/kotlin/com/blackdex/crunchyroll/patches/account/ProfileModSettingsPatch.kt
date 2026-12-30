package com.blackdex.crunchyroll.patches.account

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.navigation.floatingNavBarHooksPatch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend
import com.blackdex.crunchyroll.patches.showpage.showPageHooksPatch

private val removeProfileModClasses = removeBeforeExtend(
    "Lcom/ellation/crunchyroll/presentation/main/settings/SettingsBottomBarActivity;",
    "Lhw0/w;",
    "Lyt0/f1;",
    "Lyt0/l1;"
)

/**
 * Hidden dependency patch that installs Account/Profile and Settings MOD hooks.
 */
internal val profileModHooksPatch = patch {
    dependsOn(liquidGlassExtensionPatch, removeProfileModClasses)
    extendWith("extensions/ov_profile_mod.mpe")

    execute { }
}

@Suppress("unused")
val accountModGlassTogglePatch = featurePatch(
    name = "MOD Settings: Liquid Glass Live Toggle",
    description = "Injects the live Liquid Glass Style switch inside Account → MOD Settings to toggle Liquid Glass on/off without re-patching.",
    category = Constants.CATEGORY_ACCOUNT,
    flagMethod = "isAccountModGlassToggle",
    profileModHooksPatch,
)

@Suppress("unused")
val accountModPosterGlowPatch = featurePatch(
    name = "MOD Settings: Poster Border Glow Customizer",
    description = "Adds the Poster Border Glow customization menu inside Account → MOD Settings (70% default glow, live sample poster preview, intensity slider, custom hex border color picker, and preset swatches).",
    category = Constants.CATEGORY_ACCOUNT,
    flagMethod = "isAccountModPosterGlow",
    profileModHooksPatch,
)

@Suppress("unused")
val accountModShowPageBorderGlowPatch = featurePatch(
    name = "MOD Settings: Show Page Border Glow Customizer",
    description = "Adds a separate Show Page Border Glow customization menu inside Account → MOD Settings to customize the glow intensity and hex border color on Show Page buttons, Season Picker, Download All, and bookmark circle.",
    category = Constants.CATEGORY_ACCOUNT,
    flagMethod = "isAccountModShowPageBorderGlow",
    profileModHooksPatch,
    showPageHooksPatch,
)

@Suppress("unused")
val accountModSearchBorderGlowPatch = featurePatch(
    name = "MOD Settings: Search Border Glow Customizer",
    description = "Adds a separate Search Border Glow customization menu inside Account → MOD Settings to customize the glow intensity and hex border color on the Search bar, Clear button, and Recent Search cards.",
    category = Constants.CATEGORY_ACCOUNT,
    flagMethod = "isAccountModSearchBorderGlow",
    profileModHooksPatch,
    floatingNavBarHooksPatch,
)

@Suppress("unused")
val accountModDownloadLocationPatch = featurePatch(
    name = "MOD Settings: Download Location Chooser",
    description = "Enables the Download Location chooser dialog (Internal Storage / SD Card / OTG) inside Account → MOD Settings.",
    category = Constants.CATEGORY_ACCOUNT,
    flagMethod = "isAccountModDownloadLocation",
    profileModHooksPatch,
)

@Suppress("unused")
val accountProfileGlassPatch = featurePatch(
    name = "Account & Settings Glass Redesign",
    description = "Styles Account and Settings screens with atmospheric glass backgrounds, translucent pill rows, and Crunchyroll-orange switches.",
    category = Constants.CATEGORY_ACCOUNT,
    flagMethod = "isAccountProfileGlass",
    profileModHooksPatch,
)
