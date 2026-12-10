package app.template.patches.telegram.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.telegram.signature.telegramSpoofDependency
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1331FileLoadOperationUpdateParamsFingerprint
import app.template.patches.telegram.Telegram1342FileLoadOperationUpdateParamsFingerprint
import app.template.patches.telegram.Telegram1344FileLoadOperationUpdateParamsAndroidFingerprint
import app.template.patches.telegram.Telegram1344FileLoadOperationUpdateParamsWebFingerprint
import app.template.patches.telegram.Telegram1343FileLoadOperationUpdateParamsAndroidFingerprint
import app.template.patches.telegram.Telegram1343FileLoadOperationUpdateParamsWebFingerprint
import app.template.patches.telegram.Telegram1341FileLoadOperationUpdateParamsAndroidFingerprint
import app.template.patches.telegram.Telegram1341FileLoadOperationUpdateParamsWebFingerprint
import app.template.patches.telegram.Telegram1340FileLoadOperationUpdateParamsNormalFingerprint
import app.template.patches.telegram.Telegram1340FileLoadOperationUpdateParamsWebFingerprint
import app.template.patches.telegram.FileLoadOperationUpdateParamsFingerprint
import app.template.patches.telegram.TelegramR8FileLoadOperationUpdateParamsNormalFingerprint
import app.template.patches.telegram.TelegramR8FileLoadOperationUpdateParamsWebFingerprint
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val telegramDownloadBoostPatch = bytecodePatch(
    name = "Download speed boost",
    description = "Increases download chunk size to 1 MB and max concurrent requests to 12.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency())

    execute {
        val current1344AndroidMethod = Telegram1344FileLoadOperationUpdateParamsAndroidFingerprint.methodOrNull
        val current1344WebMethod = Telegram1344FileLoadOperationUpdateParamsWebFingerprint.methodOrNull
        val current1343AndroidMethod = Telegram1343FileLoadOperationUpdateParamsAndroidFingerprint.methodOrNull
        val current1343WebMethod = Telegram1343FileLoadOperationUpdateParamsWebFingerprint.methodOrNull
        val current1342Method = Telegram1342FileLoadOperationUpdateParamsFingerprint.methodOrNull
        val current1341AndroidMethod =
            Telegram1341FileLoadOperationUpdateParamsAndroidFingerprint.methodOrNull
        val current1341WebMethod =
            Telegram1341FileLoadOperationUpdateParamsWebFingerprint.methodOrNull
        val current1340AndroidMethod =
            Telegram1340FileLoadOperationUpdateParamsNormalFingerprint.methodOrNull
        val current1340WebMethod =
            Telegram1340FileLoadOperationUpdateParamsWebFingerprint.methodOrNull
        val currentR8Method = current1344AndroidMethod ?: current1344WebMethod ?: current1343AndroidMethod ?: current1343WebMethod ?: current1342Method ?: current1341AndroidMethod ?: current1341WebMethod ?: current1340AndroidMethod ?: current1340WebMethod
            ?: Telegram1331FileLoadOperationUpdateParamsFingerprint.methodOrNull
            ?: TelegramR8FileLoadOperationUpdateParamsNormalFingerprint.methodOrNull
            ?: TelegramR8FileLoadOperationUpdateParamsWebFingerprint.methodOrNull
        if (currentR8Method != null) {
            val targetMethod = currentR8Method
            // Preserve each APK's stock decision tree, then override only its final
            // chunk/concurrency/CDN fields. Current Telegram/Web builds use n/o/p/q.
            val implementation = requireNotNull(targetMethod.implementation) {
                "R8 FileLoadOperation.updateParams has no implementation"
            }
            val returnIndex = implementation.instructions.indexOfLast {
                it.opcode == Opcode.RETURN_VOID
            }
            require(returnIndex >= 0) { "R8 FileLoadOperation.updateParams has no RETURN_VOID" }
            if (targetMethod.definingClass in setOf("Lv64;", "Lw64;", "Lf64;", "Li54;", "Lj54;", "Lg05;", "Lm25;")) {
                require(targetMethod.accessFlags and 0x8 == 0) {
                    "Current FileLoadOperation.updateParams must be an instance method"
                }
                require(implementation.registerCount >= 2) {
                    "Current FileLoadOperation.updateParams has no local register for v0"
                }
                require(implementation.instructions.count { it.opcode == Opcode.RETURN_VOID } == 1) {
                    "Current FileLoadOperation.updateParams return layout changed; refusing to patch only one exit"
                }
            }
            val owner = targetMethod.definingClass.toString()
            val overrides = when {
                current1344AndroidMethod != null || current1344WebMethod != null || current1343AndroidMethod != null || current1343WebMethod != null || current1342Method != null || current1341AndroidMethod != null || current1341WebMethod != null ||
                    current1340AndroidMethod != null || current1340WebMethod != null -> """
                    const/high16 v0, 0x100000
                    iput v0, p0, $owner->n:I
                    const/16 v0, 0xC
                    iput-byte v0, p0, $owner->o:B
                    iput-byte v0, p0, $owner->p:B
                    const/16 v0, 0x7D0
                    iput v0, p0, $owner->q:I
                """
                else -> """
                    const/high16 v0, 0x100000
                    iput v0, p0, $owner->n:I
                    const/16 v0, 0xC
                    iput v0, p0, $owner->o:I
                    iput v0, p0, $owner->p:I
                    const/16 v0, 0x7D0
                    iput v0, p0, $owner->q:I
                """
            }
            targetMethod.addInstructions(returnIndex, overrides)
        } else {
            // Named Telegram legacy owner. Kept separate from the R8 path.
            val method = requireNotNull(FileLoadOperationUpdateParamsFingerprint.methodOrNull) {
                "Missing FileLoadOperation.updateParams()V"
            }
            method.addInstructions(0, """
                const/high16 v0, 0x100000
                iput v0, p0, Lorg/telegram/messenger/FileLoadOperation;->downloadChunkSizeBig:I
                const/16 v0, 0xC
                iput v0, p0, Lorg/telegram/messenger/FileLoadOperation;->maxDownloadRequests:I
                iput v0, p0, Lorg/telegram/messenger/FileLoadOperation;->maxDownloadRequestsBig:I
                const/16 v0, 0x7D0
                iput v0, p0, Lorg/telegram/messenger/FileLoadOperation;->maxCdnParts:I
                return-void
            """)
        }
    }
}
