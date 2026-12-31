package io.github.slyakotdev.patches.cbcgem.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV
import io.github.slyakotdev.patches.cbcgem.shared.appCodePatch
import io.github.slyakotdev.patches.cbcgem.shared.calls
import io.github.slyakotdev.patches.cbcgem.shared.indexOf
import io.github.slyakotdev.patches.cbcgem.shared.insertBefore
import io.github.slyakotdev.patches.cbcgem.shared.isStatic
import io.github.slyakotdev.patches.cbcgem.shared.methodFrom
import io.github.slyakotdev.patches.cbcgem.shared.strings

private const val DIDOMI = "Lio/didomi/sdk/Didomi;"
private const val SOURCE = "AndroidDidomiDependency.kt"

/** Answers "no" if the notice would be shown now. An answer that was already given is kept. */
private const val DECLINE = """
    sget-object t0, $DIDOMI->Companion:Lio/didomi/sdk/Didomi${'$'}Companion;
    invoke-virtual {t0}, Lio/didomi/sdk/Didomi${'$'}Companion;->getInstance()$DIDOMI
    move-result-object t0
    invoke-virtual {t0}, $DIDOMI->isReady()Z
    move-result t1
    if-eqz t1, :app
    invoke-virtual {t0}, $DIDOMI->shouldUserStatusBeCollected()Z
    move-result t1
    if-eqz t1, :app
    invoke-virtual {t0}, $DIDOMI->setUserDisagreeToAll()Z
"""

@Suppress("unused")
val hidePrivacyNoticePatch = patch(
    name = "Hide the privacy notice",
    description = "Answers CBC Gem's privacy notice with \"no\" to every optional use of your data instead of " +
        "showing it. A choice you already made is kept, and you can still change it in the app's privacy " +
        "settings. The phone app normally asks to send notifications right after the notice, so turn them " +
        "on in Android's settings if you want them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)
    dependsOn(appCodePatch)

    execute {
        // The consent SDK calls back once it has loaded CBC's settings.
        methodFrom(SOURCE, "the consent start-up") {
            isStatic && "Didomi SDK is ready" in strings
        }.apply { insertBefore(indexOf("the end of the start-up") { opcode == Opcode.RETURN_VOID }, DECLINE) }

        // The app's only request to show the notice. It can come again later, such as after signing out.
        methodFrom(SOURCE, "the privacy notice") {
            isStatic && calls.any { it.definingClass == DIDOMI && it.name == "setupUI" }
        }.addInstructionsWithLabels(0, "$DECLINE\n:app\nreturn-void")
    }
}
