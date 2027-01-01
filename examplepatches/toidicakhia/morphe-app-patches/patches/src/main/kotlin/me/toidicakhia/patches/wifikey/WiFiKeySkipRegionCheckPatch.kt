package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeySkipRegionCheckPatch = patch(
    name = "Skip region check",
    description = "Reports a non-CN region immediately instead of probing the region endpoint and showing the China restriction dialog.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyChinaCheckFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "skipRegionCheck",
                """
                if-eqz p2, :wifikey_region_done
                const/4 v0, 0x0
                invoke-interface {p2, v0}, Lcom/lantern/connect2/manager/CheckChinaHelper${'$'}CheckChinaCallback;->d(Z)V
                :wifikey_region_done
                return-void
                """.trimIndent(),
                "wifikey_extra_region_continue",
            ),
        )
    }
}
