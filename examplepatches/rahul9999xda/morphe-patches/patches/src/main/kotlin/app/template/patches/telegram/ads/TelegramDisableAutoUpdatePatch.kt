package app.template.patches.telegram.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private fun telegram1346AppUpdateRequestIndex(method: Method): Int? {
    val instructions = method.implementation?.instructions?.toList() ?: return null
    val allocations = instructions.indices.filter { index ->
        val type = (instructions[index] as? ReferenceInstruction)?.reference as? TypeReference
        instructions[index].opcode == Opcode.NEW_INSTANCE &&
            type?.type == "Lorg/telegram/tgnet/TLRPC\$TL_help_getAppUpdate;"
    }
    if (allocations.size != 1) return null
    val requestRegister = (instructions[allocations.single()] as? OneRegisterInstruction)?.registerA
        ?: return null
    val calls = instructions.indices.filter { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        val registers = instructions[index] as? FiveRegisterInstruction
        reference?.definingClass == "Lorg/telegram/tgnet/ConnectionsManager;" &&
            reference.name == "sendRequest" &&
            reference.parameterTypes.map { it.toString() } ==
                listOf("Lorg/telegram/tgnet/TLObject;", "Lorg/telegram/tgnet/RequestDelegate;") &&
            reference.returnType == "I" &&
            registers?.registerCount == 3 &&
            registers.registerD == requestRegister &&
            index > allocations.single() &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.RETURN_VOID
    }
    return calls.singleOrNull()
}

private val telegram1346UpdateRequestAndroidFingerprint = Fingerprint(
    definingClass = "Ly84;", name = "u", returnType = "V",
    parameters = listOf("[Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { method, _ -> telegram1346AppUpdateRequestIndex(method) != null },
)

private val telegram1346UpdateRequestWebFingerprint = Fingerprint(
    definingClass = "La94;", name = "u", returnType = "V",
    parameters = listOf("[Ljava/lang/Object;", "Ljava/lang/Object;"),
    custom = { method, _ -> telegram1346AppUpdateRequestIndex(method) != null },
)

// The Play APK no longer contains the normal updater UI. Web retains the
// SharedConfig availability predicate; both variants retain promo-info handling.
private val telegram1346UpdateAvailableWebFingerprint = Fingerprint(
    definingClass = "Lgba;", name = "s", returnType = "Z", parameters = emptyList(),
)

private val telegram1346CheckPromoInfoInternalAndroidFingerprint = Fingerprint(
    definingClass = "Lx87;", name = "L", returnType = "V", parameters = listOf("Z"),
)

private val telegram1346CheckPromoInfoInternalWebFingerprint = Fingerprint(
    definingClass = "Ld97;", name = "L", returnType = "V", parameters = listOf("Z"),
)

@Suppress("unused")
val telegramDisableAutoUpdatePatch = patch(
    name = "Disable auto-update",
    description = "Disables Telegram 13.4.6 update requests, update availability and proxy sponsor-channel insertion.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency())

    execute {
        val requestMethods = listOfNotNull(
            telegram1346UpdateRequestAndroidFingerprint.methodOrNull,
            telegram1346UpdateRequestWebFingerprint.methodOrNull,
        ).distinct()
        require(requestMethods.size <= 1) {
            "Expected at most one Telegram 13.4.6 update request dispatcher, found ${requestMethods.size}"
        }
        requestMethods.singleOrNull()?.let { method ->
            val requestIndex = requireNotNull(telegram1346AppUpdateRequestIndex(method)) {
                "Telegram 13.4.6 TL_help_getAppUpdate sendRequest branch could not be isolated"
            }
            val invoke = requireNotNull(method.implementation).instructions.elementAt(requestIndex)
            require(invoke.opcode == Opcode.INVOKE_VIRTUAL && invoke.opcode.format.size == 6) {
                "Telegram 13.4.6 update request invoke width changed"
            }
            method.addInstructions(requestIndex, "nop\nnop")
            method.replaceInstruction(requestIndex + 2, "nop")
            val verified = requireNotNull(method.implementation).instructions.toList()
            require(verified.drop(requestIndex).take(3).let { block ->
                block.size == 3 && block.all { it.opcode == Opcode.NOP } &&
                    block.sumOf { it.opcode.format.size } == 6
            }) {
                "Telegram 13.4.6 update request suppression changed instruction width"
            }
        }

        telegram1346UpdateAvailableWebFingerprint.methodOrNull?.addInstructions(0, """
            const/4 v0, 0x0
            return v0
        """)

        val promoMethods = listOfNotNull(
            telegram1346CheckPromoInfoInternalAndroidFingerprint.methodOrNull,
            telegram1346CheckPromoInfoInternalWebFingerprint.methodOrNull,
        ).distinct()
        require(promoMethods.size == 1) {
            "Expected exactly one Telegram 13.4.6 checkPromoInfoInternal(Z)V method, found ${promoMethods.size}"
        }
        promoMethods.single().addInstructions(0, "return-void")
    }
}
