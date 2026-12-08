// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/HideUploadAndBellIconsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-toggleable Hide Top Bar Upload & Notification Bell Icons
// Adapted from hoo-dles/morphe-patches (GPL-3.0). Decoupled from Hide Cast & Hide Message patches.

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.RUNTIME_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

@Suppress("unused")
val hideUploadAndBellIconsPatch = patch(
    name = "Hide Upload & Notification Bell icons",
    description = "Hides the top toolbar Upload and Notification Bell icons on the SoundCloud Home header (live toggle in Settings).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        val targets = listOf(
            "${SC_ROOT}creators/uploadv2/pub/titlebar/TitleBarUploadController;",
            "${SC_ROOT}activity/feed/titlebar/TitleBarActivityFeedController;",
        )
        var patchedSites = 0
        for (desc in targets) {
            val cls = classDefByOrNull(desc) ?: continue
            val mut = mutableClassDefBy(cls.type)
            for (method in mut.methods) {
                val insns = method.implementation?.instructions?.toList() ?: continue
                val indices = insns.indices.filter { idx ->
                    val insn = insns[idx]
                    (insn.opcode == Opcode.INVOKE_INTERFACE || insn.opcode == Opcode.INVOKE_INTERFACE_RANGE) &&
                        insn.methodRefOrNull()?.let {
                            it.definingClass == "Landroid/view/MenuItem;" &&
                                it.name == "setVisible" &&
                                it.parameterTypes.map(CharSequence::toString) == listOf("Z") &&
                                it.returnType == "Landroid/view/MenuItem;"
                        } == true
                }
                if (indices.isEmpty()) continue
                for (idx in indices.asReversed()) {
                    val visCall = method.getInstruction(idx)
                    when (visCall) {
                        is FiveRegisterInstruction -> method.replaceInstruction(
                            idx,
                            "invoke-static { v${visCall.registerC}, v${visCall.registerD} }, " +
                                "$RUNTIME_CLASS->setUploadOrBellMenuVisible(Landroid/view/MenuItem;Z)Landroid/view/MenuItem;",
                        )
                        is RegisterRangeInstruction -> {
                            val start = visCall.startRegister
                            method.replaceInstruction(
                                idx,
                                "invoke-static/range { v$start .. v${start + 1} }, " +
                                    "$RUNTIME_CLASS->setUploadOrBellMenuVisible(Landroid/view/MenuItem;Z)Landroid/view/MenuItem;",
                            )
                        }
                        else -> throw PatchException("Unsupported MenuItem.setVisible invoke format in $desc->${method.name}")
                    }
                    patchedSites++
                }
            }
        }
        if (patchedSites == 0) {
            throw PatchException("SoundCloud Hide Upload & Bell Icons: neither Upload nor ActivityFeed titlebar controller matched.")
        }
        markSoundCloudFeatureApplied(SoundCloudFeatureId.HIDE_UPLOAD_AND_BELL_ICONS)
    }
}
