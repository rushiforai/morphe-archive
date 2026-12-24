package app.x70ny0.patches.pressreader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.expect
import app.x70ny0.patches.shared.indexOfLast
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION = "extensions/pressreader.mpe"
private const val LAYOUT = "Lapp/x70ny0/extension/pressreader/Layout;"
private const val MAIN_INSETS = "Ljq/f;"
private const val INSET_VIEW = "Ltw/h;"

// PressReader 7.3 adds system bar insets in MainActivity and again in the fragment helpers,
// which gives the article view a top and bottom gap and shrinks the bottom navigation buttons.
// The extension keeps one inset pass: it sizes the bottom navigation to 56dp plus the system
// inset, lets the Home app bar sit behind the status bar, and skips the duplicate fragment
// padding when the view is already inside MainActivity's containers.

@Suppress("unused")
val fixInsetsPatch = patch(
    name = "Fix Android 15 layout insets",
    description = "Fixes the Home top gap, clipped bottom navigation tabs and extra article view " +
        "padding on Android 15 and newer.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JN, COMPATIBILITY_OJOGO)

    extendWith(EXTENSION)

    execute {
        val insetsMethod = method(
            MAIN_INSETS, "a", "Lx3/p1;",
            "Lx3/p1;", "Landroid/view/View;",
        )
        val returnIndex = insetsMethod.indexOfLast("return in jq.f.a") { it.opcode == Opcode.RETURN_OBJECT }
        // The injected code uses v0 as scratch, so confirm the method does not return v0.
        insetsMethod.expect(returnIndex, "jq.f.a return is not in v0") {
            (it as OneRegisterInstruction).registerA != 0
        }
        insetsMethod.addInstructions(
            returnIndex,
            """
                iget-object v0, p0, Ljq/f;->b:Ljava/lang/Object;
                invoke-static { v0, p1 }, $LAYOUT->applyInsets(Ljava/lang/Object;Ljava/lang/Object;)V
            """.trimIndent(),
        )

        val insetPadding = method(INSET_VIEW, "a", "V", "Landroid/view/View;")
        insetPadding.addInstructions(
            0,
            """
                invoke-static { p0 }, $LAYOUT->applyInsetPadding(Landroid/view/View;)V
                return-void
            """.trimIndent(),
        )
    }
}
