package com.blackdex.crunchyroll.patches.account

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.featurePatch
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeProfileModClasses = removeBeforeExtend(
    "Lcom/ellation/crunchyroll/presentation/main/settings/SettingsBottomBarActivity;",
    "Lew0/a0;",
    "Lvt0/d1;",
    "Lvt0/i1;"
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
