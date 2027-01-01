package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyBlockKeySharePatch = patch(
    name = "Block Wi-Fi password upload",
    description = "Stops ShareApTask from sending the connected access point and its password to the app's cloud share endpoint.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyShareApUploadFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "blockKeyShare",
                """
                new-instance v0, Lcom/lantern/connect2/bean/ShareApResponse;
                iget v1, p0, Lcom/lantern/connect2/task/ShareApTask;->d:I
                iget v2, p0, Lcom/lantern/connect2/task/ShareApTask;->e:I
                const/4 v3, -0x1
                invoke-direct {v0, v1, v2, v3}, Lcom/lantern/connect2/bean/ShareApResponse;-><init>(III)V
                return-object v0
                """.trimIndent(),
                "wifikey_extra_keyshare_continue",
            ),
        )
    }
}
