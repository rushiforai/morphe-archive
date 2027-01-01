package app.morphe.patches.vk.im

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.vk.shared.Constants.COMPATIBILITY_VK
import app.morphe.patches.vk.shared.references

private const val IM_PRIVACY_FILTER = "Lapp/morphe/extension/vk/im/ImPrivacyFilter;"

internal object DialogMarkAsReadApiCmdFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.sourceFile == "DialogMarkAsReadCnvIdApiCmd.kt" &&
            !classDef.type.contains("$") &&
            method.references("messages.markAsRead")
    }
)

internal object SetUserActivityCmdFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.sourceFile == "SetUserActivityCmd.kt" &&
            !classDef.type.contains("$") &&
            method.references("messages.setActivity")
    }
)

internal object StoriesSeenInteractorFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        classDef.sourceFile == "StoriesSeenInteractorImpl.kt" &&
            !classDef.type.contains("$") &&
            method.references("stories.markSeen")
    }
)

@Suppress("unused")
val imPrivacyPatch = bytecodePatch(
    name = "Privacy (no read / typing / stories)",
    description = "Adds live toggles in VK Zen settings to block outgoing read receipts (messages.markAsRead), typing/recording indicators (messages.setActivity), and story seen markers (stories.markSeen).",
    default = true
) {
    compatibleWith(COMPATIBILITY_VK)
    extendWith("extensions/vk.mpe")

    execute {
        val noReadHooked = DialogMarkAsReadApiCmdFingerprint.methodOrNull?.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $IM_PRIVACY_FILTER->isNoReadEnabled()Z
                    move-result v0
                    if-eqz v0, :cond_allow_read
                    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                    return-object v0
                """,
                ExternalLabel("cond_allow_read", getInstruction(0))
            )
        } != null

        val noTypingHooked = SetUserActivityCmdFingerprint.methodOrNull?.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $IM_PRIVACY_FILTER->isNoTypingEnabled()Z
                    move-result v0
                    if-eqz v0, :cond_allow_typing
                    return-void
                """,
                ExternalLabel("cond_allow_typing", getInstruction(0))
            )
        } != null

        val noStorySeenHooked = StoriesSeenInteractorFingerprint.methodOrNull?.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $IM_PRIVACY_FILTER->isNoStorySeenEnabled()Z
                    move-result v0
                    if-eqz v0, :cond_allow_story_seen
                    return-void
                """,
                ExternalLabel("cond_allow_story_seen", getInstruction(0))
            )
        } != null

        println("ImPrivacyPatch: noRead=$noReadHooked, noTyping=$noTypingHooked, noStorySeen=$noStorySeenHooked")
    }
}
