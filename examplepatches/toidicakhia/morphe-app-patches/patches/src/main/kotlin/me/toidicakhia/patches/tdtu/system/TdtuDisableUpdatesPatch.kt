package me.toidicakhia.patches.tdtu.system

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants.TDTU_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.TDTU_PACKAGE_NAME
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch
import me.toidicakhia.patches.tdtu.TDTU_BIT_DISABLE_UPDATES
import me.toidicakhia.patches.tdtu.TDTU_MAIN_ACTIVITY_TYPE
import me.toidicakhia.patches.tdtu.setTdtuAppliedPatchBit
import me.toidicakhia.patches.tdtu.setTdtuConfigBoolean
import me.toidicakhia.patches.tdtu.tdtuPrefsHookPatch

@Suppress("unused")
val tdtuDisableInAppUpdatesPatch = patch(
    name = "Disable in-app update prompts",
    description = "Suppresses UpgradeAlert Play Store update dialogs inside TDTU Student without spoofing the displayed app version.",
    default = true,
) {
    compatibleWith(TDTU_COMPATIBILITY)
    dependsOn(tdtuPrefsHookPatch)

    execute {
        setTdtuConfigBoolean("disableUpdatePrompts", true)
        setTdtuAppliedPatchBit(TDTU_BIT_DISABLE_UPDATES)
    }
}

@Suppress("unused")
val tdtuDisablePlayStoreUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Prevents Google Play Store from overwriting the patched TDTU Student build while preserving the real version code inside the app.",
    default = true,
    compatibilities = listOf(TDTU_COMPATIBILITY),
    packageName = TDTU_PACKAGE_NAME,
    mainActivityType = TDTU_MAIN_ACTIVITY_TYPE,
    helperMethodPrefix = "tdtu",
)
