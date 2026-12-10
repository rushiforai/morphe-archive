package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.aqua.patches.shared.PATCHES_VERSION
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val messengerCheckPatchUpdatesPatch = patch(
    name = "Check for patch updates",
    description = "Notifies you inside Messenger when a newer Aqua patch version is published on GitHub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        attachMessengerSettings("attachPatchUpdates")

        // Bake the build-time Aqua patches bundle version into MessengerPatchUpdateChecker.
        val checkerClass = mutableClassDefBy(MESSENGER_UPDATE_CHECKER)
        checkerClass.methods.single { it.name == "currentVersion" }.replaceInstructions(
            0,
            """
                const-string v0, "$PATCHES_VERSION"
                return-object v0
            """.trimIndent(),
        )

        // Trigger the non-blocking background update check when Messenger's MainActivity starts.
        check(MessengerMainActivityOnCreateFingerprint.matchAll(1..1).size == 1)
        val onCreate = MessengerMainActivityOnCreateFingerprint.method
        val superIdx = onCreate.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
        val insertIdx = if (superIdx >= 0) superIdx + 1 else 0
        onCreate.addInstructions(
            insertIdx,
            "invoke-static {p0}, $MESSENGER_UPDATE_CHECKER->checkOnMainActivityCreate(Landroid/app/Activity;)V",
        )
    }
}
