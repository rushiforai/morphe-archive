// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/FixLikesWidgetPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Guard BitmapFactory.decodeFile in 'Your likes' home widget
// Portions derived from Allvoid/arsound LikesWidgetPatch (GPL-3.0).

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.LIKES_WIDGET_FIX_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.methodRefOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

@Suppress("unused")
val fixLikesWidgetPatch = patch(
    name = "Fix 'Your likes' widget covers",
    description = "Prevents null or corrupt cached cover images from breaking SoundCloud's 'Your likes' home screen widget.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.FIX_LIKES_WIDGET)

        val targets = listOf(
            "${SC_ROOT}widget/likedtracks/ui/components/TrackImageKt;",
            "${SC_ROOT}widget/likedtracks/ui/components/UserAvatarKt;",
        )
        for (owner in targets) {
            exactMethodOrNull(owner, name = "a", returnType = "V")?.let { method ->
                val indices = method.instructions.withIndex()
                    .filter { (_, insn) ->
                        (insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                            insn.methodRefOrNull()?.let { ref ->
                                ref.definingClass == "Landroid/graphics/BitmapFactory;" &&
                                    ref.name == "decodeFile" &&
                                    ref.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                            } == true
                    }
                    .map { it.index }
                    .sortedDescending()
                for (idx in indices) {
                    val insn = method.getInstruction(idx)
                    val pathReg = when (insn) {
                        is FiveRegisterInstruction -> insn.registerC
                        is RegisterRangeInstruction -> insn.startRegister
                        else -> continue
                    }
                    method.replaceInstruction(
                        idx,
                        "invoke-static/range { v$pathReg .. v$pathReg }, $LIKES_WIDGET_FIX_CLASS->safeDecodeFile(Ljava/lang/String;)Landroid/graphics/Bitmap;",
                    )
                }
            }
        }
    }
}
