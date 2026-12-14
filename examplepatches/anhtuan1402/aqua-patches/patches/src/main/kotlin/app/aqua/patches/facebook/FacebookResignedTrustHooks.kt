package app.aqua.patches.facebook

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val PACKAGE_INFO = "Landroid/content/pm/PackageInfo;"

private const val ORIGINAL_SIGNERS_CALL =
    "$FB_SIGNATURE->originalSigners(Landroid/content/pm/PackageInfo;)Ljava/util/List;"

/**
 * Facebook's internal package-signers reader used by security/intent-scope checks.
 *
 * It is the unique parameterless method that queries both SigningInfo signer lists and falls back
 * to PackageInfo.signatures.
 */
internal object FbPackageSignersFingerprint : Fingerprint(
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/content/pm/SigningInfo;",
            name = "getApkContentsSigners",
        ),
        methodCall(
            definingClass = "Landroid/content/pm/SigningInfo;",
            name = "getSigningCertificateHistory",
        ),
        fieldAccess(
            definingClass = PACKAGE_INFO,
            name = "signatures",
        ),
    ),
)

/**
 * Hooks Facebook's own package-signers reader idempotently so re-signed builds still trust
 * themselves (fixing silent drop of taps on profiles/Pages/groups from Search results and
 * intent-scoped Settings sub-screens).
 */
internal fun applyFacebookResignedTrustHook() {
    val method = FbPackageSignersFingerprint.methodOrNull ?: return
    val impl = method.implementation ?: return
    if (impl.instructions.any {
            (it as? ReferenceInstruction)?.reference?.toString() == ORIGINAL_SIGNERS_CALL
        }
    ) {
        return
    }

    val owner = mutableClassDefBy(method.definingClass)
    val packageInfoFields = owner.fields.filter { it.type == PACKAGE_INFO }
    if (packageInfoFields.size != 1) {
        throw PatchException(
            "Expected 1 PackageInfo field on ${method.definingClass}, found ${packageInfoFields.size}",
        )
    }
    val packageInfoField = packageInfoFields.single().name

    val signersType = method.returnType
    val signersCtor = mutableClassDefBy(signersType).methods.singleOrNull {
        it.name == "<init>" &&
            it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", "Z", "Z")
    } ?: throw PatchException("$signersType has no (List, boolean, boolean) constructor")

    val paramRegisters = if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
    val localRegisters = impl.registerCount - paramRegisters
    if (localRegisters < 3) {
        throw PatchException(
            "${method.definingClass}->${method.name} has only $localRegisters local registers, need at least 3",
        )
    }

    method.addInstructions(
        0,
        """
            move-object/from16 v0, p0
            iget-object v0, v0, ${method.definingClass}->$packageInfoField:$PACKAGE_INFO
            invoke-static { v0 }, $ORIGINAL_SIGNERS_CALL
            move-result-object v1
            if-eqz v1, :aqua_original_signers
            new-instance v0, $signersType
            const/4 v2, 0x0
            invoke-direct { v0, v1, v2, v2 }, ${signersCtor.definingClass}-><init>(Ljava/util/List;ZZ)V
            return-object v0
        """.trimIndent(),
        ExternalLabel("aqua_original_signers", method.getInstruction(0)),
    )
}
