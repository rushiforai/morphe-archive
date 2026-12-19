package io.github.mohamedbm.googlephone

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DROIDGUARD_SERVICE = "com.google.android.gms.droidguard.internal.IDroidGuardService"
private const val BROKER_SERVICE = "com.google.android.gms.common.internal.IGmsServiceBroker"
private const val VERIFICATION_DENIED = "PackageVerificationRslt: not allowed:"
private const val DROIDGUARD_REJECTION_LOG = "Rejected DroidGuard connection; reporting DEVELOPER_ERROR"

private val DROIDGUARD_COMPATIBILITY = Compatibility(
    name = GOOGLE_PHONE_NAME,
    packageName = GOOGLE_PHONE_PACKAGE,
    apkFileType = GOOGLE_PHONE_COMPATIBILITY.apkFileType,
    appIconColor = GOOGLE_PHONE_ICON_COLOR,
    targets = GOOGLE_PHONE_COMPATIBILITY.targets,
)

/**
 * Catches Play services DroidGuard broker rejections for renamed/cloned installs and reports
 * DEVELOPER_ERROR through the existing failure callback instead of crashing.
 *
 * This does not fabricate a successful attestation token and does not touch InCallService
 * or telephony routing. If the target is not found, the patch fails with a clear message.
 */
@Suppress("unused")
val handleRejectedDroidGuardConnectionPatch = patch(
    name = "Handle rejected DroidGuard connection (clone crash fix)",
    description = "Reports a rejected DroidGuard broker connection as DEVELOPER_ERROR instead of crashing a renamed clone.",
    default = false,
) {
    compatibleWith(
        DROIDGUARD_COMPATIBILITY,
        Compatibility(
            name = "Google Phone (Morphe clone)",
            packageName = "com.google.android.dialer.morphe",
            appIconColor = GOOGLE_PHONE_ICON_COLOR,
        ),
    )

    execute {
        if (packageMetadata.packageName !in setOf(GOOGLE_PHONE_PACKAGE, "com.google.android.dialer.morphe")) {
            throw PatchException("HandleRejectedDroidGuardConnectionPatch: unexpected application ${packageMetadata.packageName}")
        }

        val target = Fingerprint(
            returnType = "V",
            filters = listOf(string(BROKER_SERVICE)),
            custom = { method, _ ->
                method.implementation != null &&
                    method.exactStrings().contains("IGmsServiceBroker.getService failed")
            },
        ).matchAllOrNull().orEmpty().singleOrNull()
            ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: broker method not found or ambiguous")

        val client = Fingerprint(
            returnType = "Ljava/lang/String;",
            parameters = emptyList(),
            filters = listOf(string(DROIDGUARD_SERVICE)),
            custom = { method, _ -> method.implementation != null },
        ).matchAllOrNull().orEmpty().singleOrNull()
            ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: DroidGuard client not found or ambiguous")

        val superType = client.originalClassDef.superclass
            ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: missing DroidGuard client superclass")
        if (superType.isBlank() ||
            client.originalClassDef.methods.none {
                it.exactStrings().contains("com.google.android.gms.droidguard.service.START")
            }
        ) {
            throw PatchException("HandleRejectedDroidGuardConnectionPatch: unexpected DroidGuard client shape")
        }

        insertDroidGuardFailureHandling(target.method, client.originalClassDef.type)
    }
}

private fun securityHandlerIndex(method: Method): Int {
    val body = method.implementation ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: no broker implementation")
    if (AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "V" ||
        method.parameterTypes.size != 2 || method.parameterTypes[1].toString() != "Ljava/util/Set;"
    ) {
        throw PatchException("HandleRejectedDroidGuardConnectionPatch: unexpected broker signature ${method.signature()}")
    }

    val handlers = body.tryBlocks.flatMap { it.exceptionHandlers }
        .filter { it.exceptionType == "Ljava/lang/SecurityException;" }
        .map { it.handlerCodeAddress }
        .distinct()
    val address = handlers.singleOrNull()
        ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: missing or ambiguous SecurityException handler")

    val instructions = body.instructions.toList()
    var current = 0
    val index = instructions.indices.singleOrNull { i -> (current == address).also { current += instructions[i].codeUnits } }
        ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: invalid handler address")

    val move = instructions[index] as? OneRegisterInstruction
    val rethrow = instructions.getOrNull(index + 1) as? OneRegisterInstruction
    if (move?.opcode != Opcode.MOVE_EXCEPTION || rethrow?.opcode != Opcode.THROW ||
        move.registerA != rethrow.registerA || move.registerA > 15 ||
        body.tryBlocks.any { address >= it.startCodeAddress && address < it.startCodeAddress + it.codeUnitCount }
    ) {
        throw PatchException("HandleRejectedDroidGuardConnectionPatch: expected isolated move-exception/rethrow handler")
    }
    return index
}

private fun insertDroidGuardFailureHandling(method: MutableMethod, clientType: String) {
    val handler = securityHandlerIndex(method)
    val body = method.implementation ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: no broker implementation")
    val exceptionRegister = (body.instructions.toList()[handler] as OneRegisterInstruction).registerA

    val references = body.instructions.filterIsInstance<ReferenceInstruction>().map { it.reference }
    val failure = references.filterIsInstance<MethodReference>().distinctBy { it.toString() }.singleOrNull {
        it.definingClass == method.definingClass && it.returnType == "V" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("I", "Landroid/os/IBinder;", "Landroid/os/Bundle;", "I")
    } ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: missing or ambiguous post-init failure callback")

    val epoch = references.filterIsInstance<FieldReference>().distinctBy { it.toString() }.singleOrNull {
        it.definingClass == method.definingClass && it.type == "Ljava/util/concurrent/atomic/AtomicInteger;"
    } ?: throw PatchException("HandleRejectedDroidGuardConnectionPatch: missing or ambiguous connection generation")


    val originalThrow = body.instructions.toList()[handler + 1]
    method.addInstructionsWithLabels(
        handler + 1,
        """
            move-object/from16 t0, p0
            instance-of t1, t0, $clientType
            if-eqz t1, :original_rethrow
            invoke-virtual {v$exceptionRegister}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;
            move-result-object t2
            if-eqz t2, :original_rethrow
            const-string t3, "$VERIFICATION_DENIED"
            invoke-virtual {t2, t3}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
            move-result t1
            if-eqz t1, :original_rethrow
            const-string t2, "GooglePhone.CloneRepair"
            const-string t3, "$DROIDGUARD_REJECTION_LOG"
            invoke-static {t2, t3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
            iget-object t4, t0, $epoch
            invoke-virtual {t4}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I
            move-result t4
            const/16 t1, 0xa
            const/4 t2, 0x0
            invoke-virtual {t0, t1, t2, t2, t4}, $failure
            return-void
        """.trimIndent(),
        ExternalLabel("original_rethrow", originalThrow),
    )
}
