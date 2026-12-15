package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val HOTSTAR_SETTINGS = "Lapp/aapam/extension/hotstar/HotstarSettings;"
private const val LOTTIE_VIEW_TYPE = "Lcom/airbnb/lottie/LottieAnimationView;"

@Suppress("unused")
val disableSplashSoundPatch = patch(
    name = "Disable launch sound",
    description = "Mutes the splash loading sound and skips the fixed logo wait so the app opens as soon as startup finishes.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    extendWith("extensions/extension.mpe")

    execute {
        SplashSoundPlayFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $HOTSTAR_SETTINGS->isDisableLaunchSoundEnabled()Z
                move-result v0
                if-eqz v0, :skip_sound_disable
                return-void
                :skip_sound_disable
                nop
            """,
        )

        SplashLogoSetSpeedFingerprint.matchOrNull()?.method?.let { showLogoMethod ->
            val addListenerIndex = showLogoMethod.instructions.indexOfFirst { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                        it.definingClass == LOTTIE_VIEW_TYPE &&
                            it.parameterTypes == listOf("Landroid/animation/Animator\$AnimatorListener;")
                    } == true
            }
            if (addListenerIndex >= 0) {
                // Keep the logo visible at normal speed while signaling animation-complete
                // immediately so the splash screen disappears as soon as background startup ends.
                showLogoMethod.addInstructions(
                    addListenerIndex + 1,
                    "invoke-static { p0 }, $HOTSTAR_SETTINGS->skipSplashWait(Ljava/lang/Object;)V",
                )
            }
        }
    }
}
