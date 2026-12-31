package app.template.patches.zalo

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

/**
 * Hidden dependency of Chat reaction picker and Modern UI: hides the quick-react button of a message, gives back
 * the space Zalo keeps for it, and lets a double tap on a text message react. `ModernFooter` decides at runtime
 * which of the two patches is applied and on.
 */
internal val doubleTapReactPatch = patch {
    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        val row = mutableClassDefBy("Lcom/zing/zalo/ui/chat/chatrow/ChatRow;").methods.toList()
        // Shared by two patches, so attributed to shared code rather than one of them.
        (hookChipSpacing(row) + hookQuickReact() + hookBubbleTap()).forEach { registerTouched(PatchId.CORE, it) }
    }
}
