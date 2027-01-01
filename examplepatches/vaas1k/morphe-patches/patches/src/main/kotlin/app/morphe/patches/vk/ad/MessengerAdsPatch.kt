package app.morphe.patches.vk.ad

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.vk.shared.Constants.COMPATIBILITY_VK
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object MaxAdBannerConfigEnabledFingerprint : Fingerprint(
    custom = { _, classDef ->
        classDef.sourceFile == "MaxAdBannerConfig.kt" && !classDef.type.contains("\$")
    },
    returnType = "Z",
    parameters = emptyList()
)

internal object DialogsPromoLinkGetCmdFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DialogsPromoLinkGetCmd.kt" &&
            !classDef.type.contains("\$") &&
            method.parameterTypes.size == 1
    },
    returnType = "Ljava/lang/Object;"
)

@Suppress("unused")
val messengerAdsPatch = bytecodePatch(
    name = "Hide messenger ads",
    description = "Hides the MAX ad banner and promo link banners in VK Messenger.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK)

    execute {
        val maxAdMatched = MaxAdBannerConfigEnabledFingerprint.methodOrNull?.apply {
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """
            )
        } != null

        var promoLinkMatched = false
        DialogsPromoLinkGetCmdFingerprint.methodOrNull?.let { method ->
            val instructions = method.implementation?.instructions?.toList().orEmpty()
            for (i in 0 until instructions.size - 1) {
                val ins = instructions[i]
                val next = instructions[i + 1]
                if (ins.opcode == Opcode.SGET_OBJECT && next.opcode == Opcode.RETURN_OBJECT) {
                    val fieldRef = (ins as ReferenceInstruction).reference as? FieldReference ?: continue
                    method.addInstructions(
                        0,
                        """
                            sget-object v0, ${fieldRef.definingClass}->${fieldRef.name}:${fieldRef.type}
                            return-object v0
                        """
                    )
                    promoLinkMatched = true
                    break
                }
            }
        }

        println(
            "MessengerAdsPatch: MaxAdBannerConfig=${if (maxAdMatched) "matched" else "MISS"}, " +
                "DialogsPromoLinkGetCmd=${if (promoLinkMatched) "matched" else "MISS"}"
        )
    }
}
