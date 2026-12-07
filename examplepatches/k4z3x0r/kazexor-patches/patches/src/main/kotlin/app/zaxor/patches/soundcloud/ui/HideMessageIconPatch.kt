// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HideMessageIconPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-toggleable Hide Inbox & Profile Direct Message icon
// Portions derived from longthree1/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.GuardExit
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.indexOfFirstOrThrow
import app.zaxor.patches.soundcloud.shared.indexOfLastOrThrow
import app.zaxor.patches.soundcloud.shared.insertGuard
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideMessageIconPatch = patch(
    name = "Hide Message / Inbox icon",
    description = "Hides the top toolbar Inbox icon and direct-message buttons on artist profiles (live toggle in Settings).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_MESSAGE_ICON)

        exactMethod(
            "${SC_ROOT}messages/inbox/titlebar/TitleBarInboxController;",
            name = "a",
            returnType = "V",
            parameters = listOf(
                "Landroidx/lifecycle/LifecycleOwner;",
                "Landroid/view/Menu;",
                "${SC_ROOT}messages/inbox/titlebar/TitleBarInboxViewModel;",
            ),
        ).apply {
            val idx = indexOfFirstOrThrow(what = "MenuItem.setVisible") { insn ->
                insn.methodRefOrNull()?.let {
                    it.definingClass == "Landroid/view/MenuItem;" && it.name == "setVisible"
                } == true
            }
            val visCall = getInstruction(idx)
            val visBoolReg = (visCall as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction)?.registerD
                ?: (visCall as? com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction)?.let { it.startRegister + 1 }
                ?: throw PatchException("Cannot determine MenuItem.setVisible(Z) boolean register in TitleBarInboxController.a")
            addInstructions(
                idx,
                """
                    invoke-static/range { v$visBoolReg .. v$visBoolReg }, $RUNTIME_CLASS->filterInboxMenuVisible(Z)Z
                    move-result v$visBoolReg
                """.trimIndent(),
            )
        }

        exactMethodOrNull(
            "${SC_ROOT}messages/inbox/titlebar/TitleBarInboxView;",
            name = "<init>",
            returnType = "V",
            parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
        )?.apply {
            val end = indexOfLastOrThrow(what = "return-void") { it.opcode == Opcode.RETURN_VOID }
            addInstructionsWithLabels(
                end,
                """
                    const-string p1, "${SoundCloudFeatureId.HIDE_MESSAGE_ICON}"
                    invoke-static { p1 }, $RUNTIME_CLASS->isFeatureActive(Ljava/lang/String;)Z
                    move-result p1
                    if-eqz p1, :zaxor_keep_inbox_view
                    const/16 p1, 0x8
                    invoke-virtual { p0, p1 }, Landroid/view/View;->setVisibility(I)V
                """.trimIndent(),
                ExternalLabel("zaxor_keep_inbox_view", getInstruction(end)),
            )
        }

        exactMethodOrNull(
            "${SC_ROOT}profile/data/ApiCanSendMessageResponse;",
            name = "isSendAllowed",
            returnType = "Z",
            parameters = emptyList(),
        )?.insertGuard(
            call = "invoke-static { v0 }, $RUNTIME_CLASS->isFeatureActive(Ljava/lang/String;)Z",
            exit = GuardExit.ReturnFalse,
            prelude = "const-string v0, \"${SoundCloudFeatureId.HIDE_MESSAGE_ICON}\"",
        )

        exactMethodOrNull(
            "${SC_ROOT}profile/feature/data/ProfileItem;",
            name = "<init>",
            returnType = "V",
            parameters = listOf(
                "${SC_ROOT}foundation/domain/users/UserItem;",
                "${SC_ROOT}foundation/domain/users/UserItem;",
                "Ljava/lang/String;",
                "${SC_ROOT}foundation/domain/UserUrn;",
                "Ljava/util/List;",
                "${SC_ROOT}profile/feature/data/ProfileStoriesIndicator;",
                "${SC_ROOT}foundation/attribution/SearchQuerySourceInfo;",
                "Z",
                "${SC_ROOT}foundation/domain/releasenotifications/ReleaseNotificationsLevel;",
                "Ljava/util/List;",
                "I",
                "Z",
                "${SC_ROOT}tipping/api/TippingResult;",
                "${SC_ROOT}creatorcommerce/merchant/api/MerchantResult;",
            ),
        )?.apply {
            if (localRegisterCount() >= 1) {
                addInstructionsWithLabels(
                    0,
                    """
                        const-string v0, "${SoundCloudFeatureId.HIDE_MESSAGE_ICON}"
                        invoke-static { v0 }, $RUNTIME_CLASS->isFeatureActive(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :zaxor_keep_profile_msg
                        const/16 p8, 0x0
                    """.trimIndent(),
                    ExternalLabel("zaxor_keep_profile_msg", getInstruction(0)),
                )
            }
        }
    }
}
