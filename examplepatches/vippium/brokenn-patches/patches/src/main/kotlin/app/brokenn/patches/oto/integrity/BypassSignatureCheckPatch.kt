package app.brokenn.patches.oto.integrity

import app.brokenn.patches.oto.shared.Constants.COMPATIBILITY_OTO
import app.brokenn.patches.shared.instrs
import app.brokenn.patches.shared.referenceText
import app.brokenn.patches.shared.stringConstants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

private const val HALT_MESSAGE = "System.exit returned normally, while it was supposed to halt JVM."
private const val CERTIFICATE_BYTES = "Landroid/content/pm/Signature;->toByteArray()[B"

@Suppress("unused")
val bypassSignatureCheckPatch = bytecodePatch(
    name = "Bypass signature check",
    description = "Stops the app from closing itself when the APK is signed with a different certificate."
) {
    compatibleWith(COMPATIBILITY_OTO)

    execute {

        signatureCheck().addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """
        )
    }
}

internal fun BytecodePatchContext.signatureCheck(): MutableMethod {
    val candidates = mutableListOf<MutableMethod>()
    classDefForEach { classDef ->
        mutableClassDefBy(classDef).methods.forEach { method ->
            if (HALT_MESSAGE in method.stringConstants() &&
                method.instrs().any { it.referenceText() == CERTIFICATE_BYTES }
            ) {
                candidates += method
            }
        }
    }
    return candidates.singleOrNull()
        ?: throw PatchException("Expected one signature check, found ${candidates.size}")
}
