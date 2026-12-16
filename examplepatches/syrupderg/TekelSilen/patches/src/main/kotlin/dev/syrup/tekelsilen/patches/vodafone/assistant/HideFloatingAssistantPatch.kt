package dev.syrup.tekelsilen.patches.vodafone.assistant

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.addInstructionsBeforeReturn
import dev.syrup.tekelsilen.patches.vodafone.shared.disable
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.ifOn
import dev.syrup.tekelsilen.patches.vodafone.shared.keepGone
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

/** Full screen overlay that holds nothing but the draggable TOBi icon. */
private const val FLOATING_ASSISTANT =
    "Lcom/vodafone/selfservis/core/tobi/ui/mva12/TobiContainerCustomView;"

/** Adds the floating TOBi icon to the given activity. */
internal object AddFloatingAssistantFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "I", "Ljava/lang/String;"),
    strings = listOf("tobiPageName", "tobi_sp_"),
)

@Suppress("unused")
val hideFloatingAssistantPatch =
    patch(
        name = "Hide floating TOBi icon",
        description = "Hides the floating TOBi icon on bill, tariff, usage, settings and shop pages.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_tobi")

            AddFloatingAssistantFingerprint.method.disable("hide_tobi")

            // The shop adds the icon on its own and needs it to exist, so there it is only hidden.
            keepGone(FLOATING_ASSISTANT, "hide_tobi")
            methodOf(FLOATING_ASSISTANT, "<init>").addInstructionsBeforeReturn(
                ifOn(
                    "hide_tobi",
                    """
                        const/16 p1, 0x8
                        invoke-virtual { p0, p1 }, $FLOATING_ASSISTANT->setVisibility(I)V
                    """,
                ),
            )
        }
    }
