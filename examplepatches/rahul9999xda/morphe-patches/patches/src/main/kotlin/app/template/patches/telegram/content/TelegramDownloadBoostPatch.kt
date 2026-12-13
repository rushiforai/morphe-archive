package app.template.patches.telegram.content

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode

private val telegram1346FileLoadOperationUpdateParamsAndroidFingerprint = Fingerprint(
    definingClass = "Lj74;", name = "r", returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Lj74;", name = "n", type = "I", opcode = Opcode.IPUT),
        fieldAccess(definingClass = "Lj74;", name = "o", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lj74;", name = "p", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Lj74;", name = "q", type = "I", opcode = Opcode.IPUT),
    ),
)

private val telegram1346FileLoadOperationUpdateParamsWebFingerprint = Fingerprint(
    definingClass = "Ll74;", name = "r", returnType = "V", parameters = emptyList(),
    filters = listOf(
        fieldAccess(definingClass = "Ll74;", name = "n", type = "I", opcode = Opcode.IPUT),
        fieldAccess(definingClass = "Ll74;", name = "o", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Ll74;", name = "p", type = "B", opcode = Opcode.IPUT_BYTE),
        fieldAccess(definingClass = "Ll74;", name = "q", type = "I", opcode = Opcode.IPUT),
    ),
)

@Suppress("unused")
val telegramDownloadBoostPatch = patch(
    name = "Download speed boost",
    description = "Increases download chunk size to 1 MB and max concurrent requests to 12.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency())

    execute {
        val methods = listOfNotNull(
            telegram1346FileLoadOperationUpdateParamsAndroidFingerprint.methodOrNull,
            telegram1346FileLoadOperationUpdateParamsWebFingerprint.methodOrNull,
        ).distinct()
        require(methods.size == 1) {
            "Expected exactly one Telegram 13.4.6 FileLoadOperation.updateParams()V method, found ${methods.size}"
        }

        val method = methods.single()
        val owner = method.definingClass
        require(owner == "Lj74;" || owner == "Ll74;") {
            "Unexpected Telegram 13.4.6 FileLoadOperation owner: $owner"
        }
        val implementation = requireNotNull(method.implementation) {
            "Telegram 13.4.6 FileLoadOperation.updateParams()V has no implementation"
        }
        require(method.accessFlags and 0x8 == 0 && implementation.registerCount >= 2) {
            "Telegram 13.4.6 FileLoadOperation.updateParams()V instance/register layout changed"
        }
        val instructions = implementation.instructions.toList()
        val returns = instructions.indices.filter { instructions[it].opcode == Opcode.RETURN_VOID }
        require(returns.size == 1) {
            "Telegram 13.4.6 FileLoadOperation.updateParams()V has ${returns.size} RETURN_VOID sites"
        }

        // Preserve Telegram's normal decision tree, then override only the verified
        // chunk-size, concurrent-request and CDN fields at its sole method exit.
        method.addInstructions(returns.single(), """
            const/high16 v0, 0x100000
            iput v0, p0, $owner->n:I
            const/16 v0, 0xC
            iput-byte v0, p0, $owner->o:B
            iput-byte v0, p0, $owner->p:B
            const/16 v0, 0x7D0
            iput v0, p0, $owner->q:I
        """)
    }
}
