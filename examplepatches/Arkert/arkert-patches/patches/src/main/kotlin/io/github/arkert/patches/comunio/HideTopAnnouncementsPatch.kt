package io.github.arkert.patches.comunio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

// This container is populated from server-provided announcement text.
// An opt-in patch is essential: some announcements may not be ads.
private object TopAnnouncementInsertionFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        resourceLiteral(ResourceType.LAYOUT, "announcement"),
        methodCall(
            definingClass = "Landroid/view/ViewGroup;",
            name = "addView",
            parameters = listOf("Landroid/view/View;"),
            returnType = "V"
        )
    )
)

@Suppress("unused")
val hideTopAnnouncementsPatch = patch(
    name = "Hide Top Announcements",
    description = "Hides top announcements, including possible Plus promotions; may also hide important notices.",
    default = false
) {
    compatibleWith(comunioCompatibility)

    execute {
        val addViewIndex = TopAnnouncementInsertionFingerprint.instructionMatches.last().index
        TopAnnouncementInsertionFingerprint.method.replaceInstruction(addViewIndex, "nop")
    }
}
