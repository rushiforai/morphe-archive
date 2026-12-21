package app.southstar21.patches.instagram.layout.profilepicture

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.misc.extension.callThrough
import app.southstar21.patches.instagram.misc.extension.extensionStub
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.southstar21.util.extensionMethod
import app.southstar21.util.markExtensionIncluded

@Suppress("unused")
val viewProfilePicturePatch = bytecodePatch(
    name = "View profile picture",
    description = "Adds a button on the profile picture of profile pages that shows the profile picture in full resolution " +
        "and saves it to the gallery.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    dependsOn(sharedExtensionPatch)

    execute {
        // Let the extension read the profile's user and its picture urls. The field's key comes in
        // as the stub's second parameter: the stub has no register of its own to put it in (d8
        // reuses the parameter's register for its "return null"), and one written over the user
        // made Instagram crash as the picture opened.
        val user = userClass()
        val fieldGetter = UserFieldGetterFingerprint.originalMethod
        extensionMethod(EXTENSION_CLASS, "userField", "Ljava/lang/Object;", listOf("Ljava/lang/Object;", "I"))
            .method.addInstructions(
                0,
                """
                    check-cast p0, $user
                    invoke-virtual { p0, p1 }, $fieldGetter
                    move-result-object p0
                    return-object p0
                """,
            )
        extensionStub(EXTENSION_CLASS, "tabControllerUser").method
            .callThrough(TabControllerUserFingerprint.originalMethod)

        UserDetailFragmentOnViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                "$EXTENSION_CLASS->onProfileCreated(Ljava/lang/Object;Landroid/view/View;)V",
        )
        OnUserUpdatedFromNetworkFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                "$EXTENSION_CLASS->onProfileUserLoaded(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        markExtensionIncluded(EXTENSION_CLASS)
    }
}
