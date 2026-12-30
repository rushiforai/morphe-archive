package dev.electroundead.gboardvoice.patches

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import java.util.logging.Logger

private val PROMO_BANNER_FLAGS = listOf(
    "access_point_feature_promote_banner",
    "access_points_customization_banner",
    "agentic_dictation_promo_banner",
    "agentic_dictation_enable_promo_banner",
    "apostrophe_behavior_promo_banner",
    "auto_translate_banner",
)

@Suppress("unused")
val gboardRemovePromoBannersPatch = bytecodePatch(
    name = "Remove promotional banners",
    description = "Hides Gboard in-keyboard promotional banners by forcing their promo flags off.",
    default = true,
) {
    compatibleWith(VoiceConstants.STOCK)
    compatibleWith(VoiceConstants.PATCHED)
    category(VoiceConstants.CATEGORY_GBOARD_ASR)
    dependsOn(voiceSignatureBypassPatch)

    val logger = Logger.getLogger("GboardRemovePromoBannersPatch")

    execute {
        PROMO_BANNER_FLAGS.forEach { flag ->
            val fp = voiceFeatureFlagFingerprint(flag)
            runCatching {
                fp.method.apply {
                    val index = fp.instructionMatches.last().index
                    val register = getInstruction<OneRegisterInstruction>(index).registerA
                    replaceInstruction(index, "const/4 v$register, 0x0")
                }
            }.onSuccess {
                logger.info("[Found] Promo banner \"$flag\" disabled.")
            }.onFailure {
                logger.info("[Skipped] Promo banner \"$flag\" not found.")
            }
        }
    }
}
