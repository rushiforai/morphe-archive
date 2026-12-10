package app.template.patches.telegram.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1344GetSponsoredMessagesAndroidFingerprint
import app.template.patches.telegram.Telegram1344GetSponsoredMessagesWebFingerprint
import app.template.patches.telegram.Telegram1343GetSponsoredMessagesAndroidFingerprint
import app.template.patches.telegram.Telegram1343GetSponsoredMessagesWebFingerprint
import app.template.patches.telegram.Telegram1342GetSponsoredMessagesAndroidFingerprint
import app.template.patches.telegram.Telegram1342GetSponsoredMessagesWebFingerprint
import app.template.patches.telegram.Telegram1341GetSponsoredMessagesAndroidFingerprint
import app.template.patches.telegram.Telegram1341GetSponsoredMessagesWebFingerprint
import app.template.patches.telegram.Telegram1340GetSponsoredMessagesNormalFingerprint
import app.template.patches.telegram.Telegram1340GetSponsoredMessagesWebFingerprint
import app.template.patches.telegram.Telegram1331IsSponsoredDisabledNormalFingerprint
import app.template.patches.telegram.Telegram1331IsSponsoredDisabledWebFingerprint
import app.template.patches.telegram.TelegramR8MessagesControllerIsSponsoredDisabledNormalFingerprint
import app.template.patches.telegram.TelegramR8MessagesControllerIsSponsoredDisabledWebFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency

private val messageObjectIsSponsoredFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessageObject;",
    name = "isSponsored",
    returnType = "Z",
)

private val messagesControllerIsSponsoredDisabledFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "isSponsoredDisabled",
    returnType = "Z",
)

private val messagesControllerGetSponsoredMessagesFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "getSponsoredMessages",
    returnType = "Lorg/telegram/messenger/MessagesController\$SponsoredMessagesInfo;",
    parameters = listOf("J"),
)

private val videoAdsLoadFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/video/VideoAds;",
    name = "load",
    returnType = "V",
)

@Suppress("unused")
val telegramRemoveAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes sponsored messages and video ads.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )
    dependsOn(telegramSpoofDependency())

    execute {
        // Do not patch MessageObject.s4() on current 13.2.2 R8 builds.
        // DEX inspection shows the Web implementation is a Star Gift predicate,
        // not a sponsored-message classifier. Returning false here corrupts
        // unrelated message semantics and does not reliably hide sponsored cards.
        // Keep only independently identified controller/ad-loader hooks below.

        val currentControllerMethod =
            Telegram1331IsSponsoredDisabledNormalFingerprint.methodOrNull
                ?: Telegram1331IsSponsoredDisabledWebFingerprint.methodOrNull
                ?: TelegramR8MessagesControllerIsSponsoredDisabledNormalFingerprint.methodOrNull
                ?: TelegramR8MessagesControllerIsSponsoredDisabledWebFingerprint.methodOrNull
        val getSponsoredMessagesMethod =
            Telegram1344GetSponsoredMessagesAndroidFingerprint.methodOrNull
                ?: Telegram1344GetSponsoredMessagesWebFingerprint.methodOrNull
                ?: Telegram1343GetSponsoredMessagesAndroidFingerprint.methodOrNull
                ?: Telegram1343GetSponsoredMessagesWebFingerprint.methodOrNull
                ?: Telegram1342GetSponsoredMessagesAndroidFingerprint.methodOrNull
                ?: Telegram1342GetSponsoredMessagesWebFingerprint.methodOrNull
                ?: Telegram1341GetSponsoredMessagesAndroidFingerprint.methodOrNull
                ?: Telegram1341GetSponsoredMessagesWebFingerprint.methodOrNull
                ?: Telegram1340GetSponsoredMessagesNormalFingerprint.methodOrNull
                ?: Telegram1340GetSponsoredMessagesWebFingerprint.methodOrNull
                ?: messagesControllerGetSponsoredMessagesFingerprint.methodOrNull
        require(currentControllerMethod != null || getSponsoredMessagesMethod != null) {
            "Missing sponsored-message controller hooks; refusing a partial Remove Ads patch"
        }
        currentControllerMethod?.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        // Current 13.4.1/13.4.2/13.4.3 Android/Web N1(J) returns a sponsored-message cache
        // object. Keep that non-null object and suppress only its sendRequest call;
        // callers dereference this wrapper.
        val current1341SponsoredMethod = listOf(
            Telegram1344GetSponsoredMessagesAndroidFingerprint.methodOrNull,
            Telegram1344GetSponsoredMessagesWebFingerprint.methodOrNull,
            Telegram1343GetSponsoredMessagesAndroidFingerprint.methodOrNull,
            Telegram1343GetSponsoredMessagesWebFingerprint.methodOrNull,
            Telegram1342GetSponsoredMessagesAndroidFingerprint.methodOrNull,
            Telegram1342GetSponsoredMessagesWebFingerprint.methodOrNull,
            Telegram1341GetSponsoredMessagesAndroidFingerprint.methodOrNull,
            Telegram1341GetSponsoredMessagesWebFingerprint.methodOrNull,
        ).firstNotNullOfOrNull { it }
        if (currentControllerMethod == null) {
            if (current1341SponsoredMethod != null) {
                val instructions = current1341SponsoredMethod.implementation!!.instructions
                val requestIndexes = instructions.mapIndexedNotNull { index, instruction ->
                    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    index.takeIf {
                        reference?.definingClass == "Lorg/telegram/tgnet/ConnectionsManager;" &&
                            reference.name == "sendRequest" &&
                            reference.parameterTypes == listOf(
                                "Lorg/telegram/tgnet/TLObject;", "Lorg/telegram/tgnet/RequestDelegate;",
                            ) && reference.returnType == "I"
                    }
                }
                require(requestIndexes.size == 1) {
                    "Expected one current sponsored-message network request, found ${requestIndexes.size}"
                }
                val index = requestIndexes.single()
                val widthBytes = instructions.elementAt(index).opcode.format.size
                require(widthBytes == 6) {
                    "Expected a three-code-unit sponsored-message sendRequest invoke, found $widthBytes bytes"
                }
                require(instructions.elementAt(index + 1).opcode !in setOf(
                    Opcode.MOVE_RESULT, Opcode.MOVE_RESULT_WIDE, Opcode.MOVE_RESULT_OBJECT,
                )) { "Sponsored-message sendRequest result is consumed; refusing unsafe suppression" }
                current1341SponsoredMethod.addInstructions(index, "nop\nnop")
                current1341SponsoredMethod.replaceInstruction(index + 2, "nop")
            } else {
                getSponsoredMessagesMethod?.addInstructions(0, """
                    const/4 v0, 0x0
                    return-object v0
                """)
            }
        }

        val videoAdsLoadMethod = videoAdsLoadFingerprint.methodOrNull
        requireNotNull(videoAdsLoadMethod) {
            "Missing Telegram VideoAds.load()V entry point"
        }.addInstructions(0, "return-void")
    }
}