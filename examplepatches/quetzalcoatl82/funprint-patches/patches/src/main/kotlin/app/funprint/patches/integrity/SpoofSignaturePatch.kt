package app.funprint.patches.integrity

import app.funprint.patches.shared.FUNPRINT_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SIG_SPOOF = "Lapp/funprint/extension/SigSpoof;"

@Suppress("unused")
val spoofSignaturePatch = patch(
    name = "Firma originale",
    description = "Dopo la rifirma di Morphe, l'app e libweexcore vedono ancora il certificato Play. Senza questo pezzo lo splash non finisce.",
    default = true,
) {
    compatibleWith(FUNPRINT_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val attach = AttachBaseContextFingerprint.method
        val superCall = attach.instructions.indexOfFirst { instruction ->
            instruction.opcode == Opcode.INVOKE_SUPER &&
                (instruction as? ReferenceInstruction)?.reference.let { reference ->
                    reference is MethodReference && reference.name == "attachBaseContext"
                }
        }
        if (superCall < 0) {
            throw PatchException("attachBaseContext non chiama più il metodo della superclasse.")
        }
        attach.addInstructions(
            superCall + 1,
            "invoke-static {p0}, $SIG_SPOOF->install(Landroid/content/Context;)V",
        )

        SignatureSha1Fingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $SIG_SPOOF->sha1()Ljava/lang/String;
                move-result-object p0
                return-object p0
            """,
        )
    }
}
