package io.github.arkert.patches.comunio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

// Match the addition of the dedicated announcement_adfree.xml view,
// not the method itself: that method also builds the rest of the screen.
private object AdFreeUpsellInsertionFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "announcement_adfree"),
        methodCall(
            definingClass = "Landroid/view/ViewGroup;",
            name = "addView",
            parameters = listOf("Landroid/view/View;"),
            returnType = "V"
        )
    )
)

@Suppress("unused")
val hideAdFreeUpsellPatch = patch(
    name = "Hide Ad-Free Upsell",
    description = "Hides the in-app purchase announcement for ad-free packages.",
    default = true
) {
    compatibleWith(comunioCompatibility)

    execute {
        // Replace only the addView call belonging to announcement_adfree.
        val addViewIndex = AdFreeUpsellInsertionFingerprint.instructionMatches.last().index
        AdFreeUpsellInsertionFingerprint.method.replaceInstruction(addViewIndex, "nop")
    }
}
