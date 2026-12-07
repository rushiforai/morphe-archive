// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HideCastIconPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-toggleable Hide Cast icon in toolbar & player
// Portions derived from lootdev78/psylos-morphe-patches and longthree1/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.indexOfFirstOrThrow
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideCastIconPatch = patch(
    name = "Hide Cast button",
    description = "Hides SoundCloud's Chromecast button in toolbar menus and standalone media route views (live toggle in Settings).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_CAST_ICON)

        val optional = "Lcom/soundcloud/java/optional/Optional;"
        exactMethod(
            "${SC_ROOT}cast/ui/DefaultCastButtonInstaller;",
            name = "a",
            returnType = optional,
            parameters = listOf("Landroidx/fragment/app/FragmentActivity;", "Landroid/view/Menu;", "I"),
        ).apply {
            val idx = indexOfFirstOrThrow(what = "Cast menu installer Optional.g") { insn ->
                (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                    insn.methodRefOrNull()?.let { it.definingClass == optional && it.name == "g" } == true
            }
            val optCall = getInstruction(idx)
            val itemReg = (optCall as? com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction)?.registerC
                ?: (optCall as? com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction)?.startRegister
                ?: throw PatchException("Cannot determine Cast MenuItem register at Optional.g")
            addInstruction(
                idx,
                "invoke-static/range { v$itemReg .. v$itemReg }, $RUNTIME_CLASS->maybeHideCastMenuItem(Ljava/lang/Object;)V",
            )
        }

        exactMethod(
            "${SC_ROOT}cast/ui/DefaultCastButtonInstaller;",
            name = "b",
            returnType = "V",
            parameters = listOf("${SC_ROOT}cast/ui/ThemeableMediaRouteButton;"),
        ).apply {
            val idx = indexOfFirstOrThrow(what = "MediaRouteButton.setDialogFactory") { insn ->
                insn.methodRefOrNull()?.let {
                    it.definingClass == "Landroidx/mediarouter/app/MediaRouteButton;" && it.name == "setDialogFactory"
                } == true
            }
            addInstructionsWithLabels(
                idx + 1,
                """
                    const-string v0, "${SoundCloudFeatureId.HIDE_CAST_ICON}"
                    invoke-static { v0 }, $RUNTIME_CLASS->isFeatureActive(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_keep_cast_view
                    const/16 v0, 0x8
                    invoke-virtual { p1, v0 }, Landroid/view/View;->setVisibility(I)V
                """.trimIndent(),
                ExternalLabel("zaxor_keep_cast_view", getInstruction(idx + 1)),
            )
        }
    }
}
