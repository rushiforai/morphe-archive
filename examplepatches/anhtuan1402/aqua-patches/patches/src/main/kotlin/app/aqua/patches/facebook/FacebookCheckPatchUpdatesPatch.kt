package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.aqua.patches.shared.PATCHES_VERSION
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

@Suppress("unused")
val facebookCheckPatchUpdatesPatch = patch(
    name = "Check for patch updates",
    description = "Notifies you inside Facebook when a newer Aqua Patches release is published on GitHub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("checkPatchUpdatesRegistered")

        val checkerClass = mutableClassDefBy(FB_UPDATE_CHECKER)
        checkerClass.methods.single { it.name == "currentVersion" }.replaceInstructions(
            0,
            """
                const-string v0, "$PATCHES_VERSION"
                return-object v0
            """.trimIndent(),
        )
    }
}
