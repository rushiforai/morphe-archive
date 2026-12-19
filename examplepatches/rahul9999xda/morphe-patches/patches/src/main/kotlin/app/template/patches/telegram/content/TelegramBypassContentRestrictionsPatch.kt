package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1346ChatNoForwardsAndroidFingerprint
import app.template.patches.telegram.Telegram1346ChatNoForwardsWebFingerprint
import app.template.patches.telegram.Telegram1346UserFullNoForwardsAndroidFingerprint
import app.template.patches.telegram.Telegram1346UserFullNoForwardsWebFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

// Only patch application-level restriction reads. The same fields are read by
// generated TLRPC serializers (serializeToStream), where changing the value would
// silently rewrite protocol objects sent back to Telegram. Keep those wire-format
// reads untouched; the controller gates and UI/forwarding readers below are enough.
private val messageNoForwardsReadFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Message;",
            name = "noforwards",
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
        ),
    ),
    custom = { method, _ ->
        !method.definingClass.startsWith("Lorg/telegram/tgnet/") &&
            method.name != "serializeToStream" &&
            method.definingClass != "Lapp/template/extension/telegram/MorpheProtectedForward;"
    },
)

private val chatNoForwardsReadFingerprint = Fingerprint(
    filters = listOf(
        fieldAccess(
            definingClass = "Lorg/telegram/tgnet/TLRPC\$Chat;",
            name = "noforwards",
            type = "Z",
            opcode = Opcode.IGET_BOOLEAN,
        ),
    ),
    custom = { method, _ ->
        !method.definingClass.startsWith("Lorg/telegram/tgnet/") &&
            method.name != "serializeToStream" &&
            method.definingClass != "Lapp/template/extension/telegram/MorpheProtectedForward;" &&
            !(method.name == "m2" && (method.definingClass == "Lx87;" || method.definingClass == "Ld97;"))
    },
)

@Suppress("unused")
val telegramBypassContentRestrictionsPatch = patch(
    name = "Bypass content restrictions",
    description = "Allows saving and forwarding content from restricted channels, chats, and users.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )
    dependsOn(telegramSpoofDependency())

    execute {
        val currentR8Methods = listOf(
            Telegram1346ChatNoForwardsAndroidFingerprint,
            Telegram1346ChatNoForwardsWebFingerprint,
            Telegram1346UserFullNoForwardsAndroidFingerprint,
            Telegram1346UserFullNoForwardsWebFingerprint,
        ).mapNotNull { it.methodOrNull }
        val noForwardMethods = currentR8Methods.distinct()
        require(noForwardMethods.isNotEmpty()) { "No no-forwards controller methods matched" }
        noForwardMethods.forEach { method ->
            method.addInstructions(0, """
                invoke-static {}, Lapp/template/extension/telegram/MorpheProtectedForward;->isStockQuery()Z
                move-result v0
                if-nez v0, :morphe_stock_noforwards
                const/4 v0, 0x0
                return v0
                :morphe_stock_noforwards
            """)
        }

        // Do not force MessageObject.canForwardMessage() to true. Its body also
        // rejects secret/view-once/service and other intrinsically non-forwardable
        // message types. The exact noforwards field reads and controller predicates
        // below are the narrow bypass; they make otherwise-forwardable channel
        // messages eligible without disabling Telegram's unrelated safeguards.

        listOf(messageNoForwardsReadFingerprint, chatNoForwardsReadFingerprint).forEach { fingerprint ->
            val matches = fingerprint.matchAllOrNull().orEmpty()
            require(matches.isNotEmpty()) {
                "No no-forwards field-read sites matched ${fingerprint}"
            }
            matches.forEach { match ->
                match.method.apply {
                    match.instructionMatches.map { it.index }.reversed().forEach { index ->
                        val register = getInstruction<TwoRegisterInstruction>(index).registerA
                        // IGET_BOOLEAN uses the 22c format: registerA is encoded in
                        // four bits, so this destination is guaranteed to be v0-v15.
                        val replacement = "const/4 v$register, 0x0"
                        replaceInstruction(index, replacement)
                    }
                }
            }
        }
    }
}