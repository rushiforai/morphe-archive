package app.morphe.patches.reddit.customclients.sync.syncforreddit.fix.user

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.reddit.customclients.sync.SyncForRedditCompatible
import app.morphe.patches.reddit.customclients.sync.syncforreddit.extension.sharedExtensionPatch
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val useUserEndpointPatch = bytecodePatch(
    name = "Use /user/ endpoint",
    description = "Replaces the deprecated /u profile endpoint with /user.",
    default = true,
) {
    category("1. Essentials")

    // Brings the Sync Up credits with it, as every patch does.
    dependsOn(sharedExtensionPatch)

    compatibleWith(*SyncForRedditCompatible)

    execute {
        userEndpointFingerprints.forEach { fingerprint ->
            fingerprint.matchAll().forEach { match ->
                val stringIndex = match.stringMatches.first().index

                val userPathStringInstruction = match.method.getInstruction<OneRegisterInstruction>(stringIndex)

                val userPathStringRegister = userPathStringInstruction.registerA
                val fixedUserPathString = userPathStringInstruction.getReference<StringReference>()!!
                    .string.replace("u/", "user/")

                match.method.replaceInstruction(
                    stringIndex,
                    "const-string v$userPathStringRegister, \"${fixedUserPathString}\"",
                )
            }
        }

        // Sync's profile request and its Premium check now ask for the same address, and Volley
        // hands one answer to every request waiting on an address — so whichever arrives second
        // is given the other's parsed object and throws ClassCastException on the main thread.
        // Stock Sync never met this, because the profile asked u/ and the check asked user/.
        // raw_json only changes how text is escaped, which a yes-or-no does not have.
        hasGoldRequestFingerprint.let { found ->
            val index = found.stringMatches.first().index
            val register = found.method.getInstruction<OneRegisterInstruction>(index).registerA
            found.method.replaceInstruction(
                index,
                "const-string v$register, \"/about.json?raw_json=1\"",
            )
        }
    }
}
