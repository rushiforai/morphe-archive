package app.template.patches.telegram.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1346GetSponsoredMessagesAndroidFingerprint
import app.template.patches.telegram.Telegram1346GetSponsoredMessagesWebFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val telegram1346MessagesControllerIsSponsoredDisabledAndroidFingerprint = Fingerprint(
    definingClass = "Lx87;", name = "J2", returnType = "Z", parameters = emptyList(),
)
private val telegram1346MessagesControllerIsSponsoredDisabledWebFingerprint = Fingerprint(
    definingClass = "Ld97;", name = "J2", returnType = "Z", parameters = emptyList(),
)
private val videoAdsLoadFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/video/VideoAds;",
    name = "load",
    returnType = "V",
)

@Suppress("unused")
val telegramRemoveAdsPatch = patch(
    name = "Remove ads",
    description = "Removes sponsored messages and video ads in Telegram 13.4.6.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency())

    execute {
        val sponsoredDisabled = requireNotNull(
            telegram1346MessagesControllerIsSponsoredDisabledAndroidFingerprint.methodOrNull
                ?: telegram1346MessagesControllerIsSponsoredDisabledWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 MessagesController.isSponsoredDisabled()Z" }
        sponsoredDisabled.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        val getSponsoredMessages = requireNotNull(
            Telegram1346GetSponsoredMessagesAndroidFingerprint.methodOrNull
                ?: Telegram1346GetSponsoredMessagesWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 MessagesController.getSponsoredMessages(J) method" }
        val instructions = requireNotNull(getSponsoredMessages.implementation) {
            "Telegram 13.4.6 getSponsoredMessages method has no implementation"
        }.instructions.toList()
        val requestIndexes = instructions.indices.filter { index ->
            val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Lorg/telegram/tgnet/ConnectionsManager;" &&
                reference.name == "sendRequest" &&
                reference.parameterTypes == listOf(
                    "Lorg/telegram/tgnet/TLObject;", "Lorg/telegram/tgnet/RequestDelegate;",
                ) && reference.returnType == "I"
        }
        require(requestIndexes.size == 1) {
            "Expected exactly one Telegram 13.4.6 sponsored-message request, found ${requestIndexes.size}"
        }
        val requestIndex = requestIndexes.single()
        require(instructions[requestIndex].opcode.format.size == 6) {
            "Telegram 13.4.6 sponsored-message request invoke is not three code units"
        }
        require(instructions.getOrNull(requestIndex + 1)?.opcode !in setOf(
            Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT,
        )) {
            "Telegram 13.4.6 sponsored-message request result is consumed; refusing unsafe suppression"
        }
        // Preserve the caller's cache-wrapper return path; suppress only the network request.
        getSponsoredMessages.addInstructions(requestIndex, "nop\nnop")
        getSponsoredMessages.replaceInstruction(requestIndex + 2, "nop")

        requireNotNull(videoAdsLoadFingerprint.methodOrNull) {
            "Missing Telegram VideoAds.load()V entry point"
        }.addInstructions(0, "return-void")
    }
}
