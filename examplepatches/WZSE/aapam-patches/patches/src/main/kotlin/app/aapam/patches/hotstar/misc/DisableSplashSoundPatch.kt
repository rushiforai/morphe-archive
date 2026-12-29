package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val AAPAM_SETTINGS = "Lapp/aapam/extension/hotstar/AapamSettings;"
private const val LOTTIE_VIEW_TYPE = "Lcom/airbnb/lottie/LottieAnimationView;"

@Suppress("unused")
val disableSplashSoundPatch = patch(
    name = "Disable launch sound",
    description = "Mutes the splash loading sound and skips the fixed logo wait so the app opens as soon as startup finishes.",
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    category("Android TV")
    extendWith("extensions/extension.mpe")

    execute {
        val soundMethod = SplashSoundPlayFingerprint.method
        val soundImpl = soundMethod.implementation!!
        val skipLabel = soundImpl.newLabelForIndex(0)
        soundImpl.addInstructions(
            0,
            listOf(
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    0,
                    0,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(AAPAM_SETTINGS, "isDisableLaunchSoundEnabled", emptyList(), "Z"),
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT, 0),
                BuilderInstruction21t(Opcode.IF_EQZ, 0, skipLabel),
                BuilderInstruction10x(Opcode.RETURN_VOID),
            ),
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
                showLogoMethod.addInstruction(
                    addListenerIndex + 1,
                    BuilderInstruction35c(
                        Opcode.INVOKE_STATIC,
                        1,
                        showLogoMethod.p0Register,
                        0,
                        0,
                        0,
                        0,
                        ImmutableMethodReference(
                            AAPAM_SETTINGS,
                            "skipSplashWait",
                            listOf("Ljava/lang/Object;"),
                            "V",
                        ),
                    ),
                )
            }
        }
    }
}
