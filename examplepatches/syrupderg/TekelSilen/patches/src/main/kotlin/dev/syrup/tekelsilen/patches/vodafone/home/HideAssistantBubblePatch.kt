package dev.syrup.tekelsilen.patches.vodafone.home

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.disable
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

private const val NOTIFY_COUNT = "Lcom/vodafone/selfservis/core/model/data/api/NotifyCount;"

/** Opens the TOBi assistant from the home screen. Only used to find the class of the home screen. */
internal object OpenAssistantFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", NOTIFY_COUNT, "Lkotlin/jvm/functions/Function0;", "I"),
    strings = listOf("_hide_new_"),
)

@Suppress("unused")
val hideAssistantBubblePatch =
    patch(
        name = "Hide TOBi speech bubble",
        description = "Hides the speech bubble of the TOBi assistant on the home screen, and stops TOBi from opening " +
            "by itself.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_tobi")

            // Handles a new message of TOBi: shows it in the bubble, or opens TOBi right away.
            val showMessage =
                OpenAssistantFingerprint.classDef.methods.singleOrNull {
                    it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(NOTIFY_COUNT)
                } ?: throw PatchException("The method that shows messages of TOBi was not found")
            showMessage.disable("hide_tobi")
        }
    }
