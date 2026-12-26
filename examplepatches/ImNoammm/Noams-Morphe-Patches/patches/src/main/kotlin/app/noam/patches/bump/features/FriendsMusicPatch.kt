package app.noam.patches.bump.features

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.typeReference
import app.noam.patches.bump.shared.typeWithString
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val friendsMusicPatch = bytecodePatch(
    name = "See friends' music",
    description = "Adds a switch in Noam's Patches. When it's on, the songs friends share show without connecting " +
        "Spotify. Nothing is sent.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("friendsMusic")

        // One function says whether a music account is connected, and only screens that draw friends' songs ask it.
        val linked = typeWithString("Linked(linkedProviders=")
        val state = classDefBy(linked).let { it.interfaces.singleOrNull() ?: it.superclass!! }
        val connected = findMethods { _, method, code ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" &&
                method.parameterTypes.map { it.toString() } == listOf(state) &&
                code.any { it.opcode == Opcode.INSTANCE_OF && it.typeReference == linked }
        }.singleOrNull() ?: throw PatchException("No single check for a connected music account")
        mutable(connected).apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static { }, ${Constants.MUSIC}->show()Z
                    move-result v0
                    if-eqz v0, :noam_as_it_was
                    return v0
                """,
                ExternalLabel("noam_as_it_was", getInstruction(0)),
            )
        }
    }
}
