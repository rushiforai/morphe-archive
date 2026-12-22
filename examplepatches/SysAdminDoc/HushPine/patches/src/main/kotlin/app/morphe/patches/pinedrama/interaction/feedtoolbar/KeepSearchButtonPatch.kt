/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.patches.pinedrama.interaction.feedtoolbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch

/**
 * The one place PineDrama reads its server's pine_drama_global_search_entrance_enabled, new
 * between 48.0.4 and 48.2.3. Home's top-right icons and Discover's search bar both ask it, so a 0
 * takes search off both (#16). The class names are PineDrama's own; the method's changes per build.
 */
internal object SearchEntranceSwitchFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/hometab/base/DramaSearchAppDiffProtocol;",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET,
            definingClass =
                "Lcom/ss/android/ugc/aweme/hometab/base/ab/PineDramaGlobalSearchEntranceModel;",
            name = "isEnable",
            type = "I",
        ),
    ),
)

@Suppress("unused")
val keepSearchButtonPatch = bytecodePatch(
    name = "Keep the search button",
    description = "Puts the search button back on the feed and Discover when PineDrama has taken " +
        "it away from your account. PineDrama may still turn down the searches themselves. " +
        "Starts off. Turn it on in HushPine settings > Feed screen.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch, sharedExtensionPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, " +
                "Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableKeepSearchButton()V",
        )
        SearchEntranceSwitchFingerprint.method.overrideToolbarButtonEnabled("keepSearchButton")
    }
}
