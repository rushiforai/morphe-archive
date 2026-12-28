package app.ray.patches.loseweight.selfhostedsync

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.ray.patches.shared.Constants.COMPATIBILITY_LOSEWEIGHT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

/**
 * The app syncs its custom plans and progress through Firebase Storage. This patch points the
 * storage endpoint at a self-hosted server that speaks the same REST API, so the phone syncs
 * with that server instead of Google's cloud. The server is not bundled: you host your own and
 * enter its base URL here. See the fit-sync repository for the Docker setup and guide.
 */
@Suppress("unused")
val selfHostedSyncPatch = bytecodePatch(
    name = "Self-hosted sync",
    description = "Syncs the cloud backup through a self-hosted server instead of Google " +
        "Firebase Storage. You need to host a private sync server.",
    default = true,
) {
    val storageUrl by stringOption(
        key = "storageUrl",
        title = "Storage server URL",
        description = "Base URL of the self-hosted Firebase Storage server, ending in /v0. " +
            "See https://git.toonwk.uk/ray1997/fit-sync for the Docker setup and guide.",
        required = true,
    )

    compatibleWith(COMPATIBILITY_LOSEWEIGHT)

    execute {
        val url = storageUrl?.trim()?.trimEnd('/')
        if (url.isNullOrBlank() || (!url.startsWith("http://") && !url.startsWith("https://"))) {
            throw PatchException("The storage server URL must start with http:// or https://")
        }

        val method = StorageBaseUrlFingerprint.method
        val stringMatches = StorageBaseUrlFingerprint.stringMatches
        if (stringMatches.size != 1) {
            throw PatchException("Expected one storage base URL constant, found ${stringMatches.size}")
        }
        val stringMatch = stringMatches.single()
        if (stringMatch.string != FIREBASE_STORAGE_BASE_URL) {
            throw PatchException("Matched string is not the storage base URL: ${stringMatch.string}")
        }

        val instructions = method.implementation?.instructions
            ?: throw PatchException("The storage base URL method has no body")
        val instruction = instructions[stringMatch.index]
        if (instruction.opcode != Opcode.CONST_STRING &&
            instruction.opcode != Opcode.CONST_STRING_JUMBO
        ) {
            throw PatchException("Unexpected instruction for the storage base URL: ${instruction.opcode}")
        }
        val reference = (instruction as ReferenceInstruction).reference as StringReference
        if (reference.string != FIREBASE_STORAGE_BASE_URL) {
            throw PatchException("Storage base URL is not the expected constant: ${reference.string}")
        }
        val registerA = when (instruction) {
            is Instruction21c -> instruction.registerA
            is Instruction22c -> instruction.registerA
            else -> throw PatchException("Unexpected format for the storage base URL constant")
        }

        method.replaceInstruction(
            stringMatch.index,
            BuilderInstruction21c(Opcode.CONST_STRING, registerA, ImmutableStringReference(url)),
        )
    }
}