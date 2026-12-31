package app.sircoderin.patches.openlumen

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.sircoderin.patches.shared.Constants.COMPATIBILITY_OPENLUMEN
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/sircoderin/extension/openlumen/CaptureExclusion;"

/**
 * Without root, OpenLumen tints the screen with a full-screen overlay window, which screenshots capture.
 * This flags that window's surface so the compositor leaves it out of screenshots and recordings.
 */
@Suppress("unused")
val cleanScreenshotsPatch = patch(
    name = "Clean screenshots",
    description = "Keeps OpenLumen's overlay tint out of screenshots and screen recordings. Needs Android 12 or later.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPENLUMEN)

    extendWith("extensions/openlumen.mpe")

    execute {
        InstallOverlayViewFingerprint.method.apply {
            val instructions = implementation!!.instructions.toList()
            // Declared on ViewManager, but the call may name WindowManager instead.
            val addViewIndices = instructions.indices.filter {
                val ref = (instructions[it] as? ReferenceInstruction)?.reference as? MethodReference
                ref != null && ref.name == "addView" &&
                    ref.parameterTypes == listOf("Landroid/view/View;", "Landroid/view/ViewGroup\$LayoutParams;")
            }
            val addViewIndex = requireNotNull(addViewIndices.singleOrNull()) {
                "Expected one addView call, found ${addViewIndices.size}"
            }
            // addView(view, params): register C is the window manager, D is the view.
            val viewRegister = (instructions[addViewIndex] as FiveRegisterInstruction).registerD
            // After the call, not before it: addView is a branch target, so code inserted before it would be skipped.
            addInstruction(addViewIndex + 1, "invoke-static { v$viewRegister }, $EXTENSION_CLASS->exclude(Landroid/view/View;)V")
        }
    }
}
