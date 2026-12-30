package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

internal fun voiceFeatureFlagFingerprint(flag: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string(flag),
        opcode(Opcode.CONST_4, MatchAfterImmediately()),
    ),
)

private val TELEMETRY_FLAGS = listOf(
    "brella",
    "brella_clearcut_log",
    "enable_training_cache_metrics_processors",
)

@Suppress("unused")
val gboardDisableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry & federated learning",
    description = "Forces Gboard usage-statistics and federated-learning flags off at startup.",
    default = true,
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    category(VoiceConstants.CATEGORY_GBOARD_ASR)
    dependsOn(voiceSignatureBypassPatch)

    val logger = Logger.getLogger("GboardDisableTelemetryPatch")

    execute {
        TELEMETRY_FLAGS.forEach { flag ->
            val fp = voiceFeatureFlagFingerprint(flag)
            runCatching {
                fp.method.apply {
                    val index = fp.instructionMatches.last().index
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    replaceInstruction(index, "const/4 v$register, 0x0")
                }
            }.onSuccess {
                logger.info("[Found] \"$flag\" forced off.")
            }.onFailure {
                logger.info("[Skipped] \"$flag\" not found.")
            }
        }
    }
}
