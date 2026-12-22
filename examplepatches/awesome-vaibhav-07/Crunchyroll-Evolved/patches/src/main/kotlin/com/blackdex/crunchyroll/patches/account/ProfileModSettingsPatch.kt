package com.blackdex.crunchyroll.patches.account

import app.morphe.patcher.patch.patch
import com.blackdex.crunchyroll.patches.shared.Constants
import com.blackdex.crunchyroll.patches.shared.liquidGlassExtensionPatch
import com.blackdex.crunchyroll.patches.shared.removeBeforeExtend

private val removeProfileModClasses = removeBeforeExtend(
    "Lcom/ellation/crunchyroll/presentation/main/settings/SettingsBottomBarActivity;",
    "Lew0/a0;",
    "Lvt0/d1;",
    "Lvt0/i1;"
)

@Suppress("unused")
val profileModSettingsPatch = patch(
    name = "Account MOD Settings & Profile Glass",
    description = "Injects MOD Settings category in both Compose ProfileContent and Fragment Settings (Liquid Glass Style live switch, optional creator credits row, Download Location chooser: Internal / SD Card / OTG) and Liquid Glass Account/Settings redesign.",
    default = true
) {
    category(Constants.CATEGORY_UI)
    compatibleWith(Constants.COMPATIBILITY_CRUNCHYROLL)
    dependsOn(liquidGlassExtensionPatch, removeProfileModClasses)
    extendWith("extensions/ov_profile_mod.mpe")

    execute { }
}
