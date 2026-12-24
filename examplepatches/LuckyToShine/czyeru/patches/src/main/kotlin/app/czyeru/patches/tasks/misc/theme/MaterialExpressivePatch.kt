package app.czyeru.patches.tasks.misc.theme

import app.czyeru.patches.shared.Constants.COMPATIBILITY_TASKS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val MATERIAL_THEME_KT = "Landroidx/compose/material3/MaterialThemeKt;"

private const val MATERIAL_EXPRESSIVE_THEME = "$MATERIAL_THEME_KT->MaterialExpressiveTheme(" +
    "$COLOR_SCHEME" +
    "Landroidx/compose/material3/MotionScheme;" +
    "Landroidx/compose/material3/Shapes;" +
    "Landroidx/compose/material3/Typography;" +
    "Lkotlin/jvm/functions/Function2;" +
    "Landroidx/compose/runtime/Composer;" +
    "I)V"

private const val EXPRESSIVE_MOTION =
    "Landroidx/compose/material3/MotionScheme\$ExpressiveMotionSchemeImpl;"

/** Index of the theme call (`MaterialTheme` or, once this patch ran, `MaterialExpressiveTheme`). */
internal fun MutableMethod.themeCallIndex(): Int = instructions.indexOfFirst {
    it.opcode == Opcode.INVOKE_STATIC_RANGE &&
        ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
            ref.definingClass == MATERIAL_THEME_KT &&
                ref.name in setOf("MaterialTheme", "MaterialExpressiveTheme")
        }
}

/**
 * Swaps `MaterialTheme(scheme, shapes, typography, content, composer, $changed, $default)` for
 * `MaterialExpressiveTheme(scheme, ExpressiveMotionScheme, null, null, content, composer, 0)`.
 * Null shapes and typography inherit, exactly as the defaulted originals did.
 */
private fun MutableMethod.useExpressiveTheme(where: String) {
    val index = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_STATIC_RANGE &&
            ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                ref.definingClass == MATERIAL_THEME_KT && ref.name == "MaterialTheme" &&
                    ref.parameterTypes.size == 7
            }
    }
    if (index < 0) throw PatchException("$where no longer calls MaterialTheme in this Tasks.org build.")
    // r: scheme, r+1: shapes, r+2: typography, r+3: content, r+4: composer, r+5/r+6: flags.
    val r = (instructions[index] as RegisterRangeInstruction).startRegister
    replaceInstruction(index, "invoke-static/range {v$r .. v${r + 6}}, $MATERIAL_EXPRESSIVE_THEME")
    // The composer is still read after the call (endRestartGroup), so put it back.
    addInstructions(index + 1, "move-object/from16 v${r + 4}, v${r + 5}")
    addInstructions(
        index,
        """
            move-object/from16 v${r + 5}, v${r + 4}
            move-object/from16 v${r + 4}, v${r + 3}
            const/16 v${r + 3}, 0x0
            const/16 v${r + 2}, 0x0
            sget-object v${r + 1}, $EXPRESSIVE_MOTION->INSTANCE:$EXPRESSIVE_MOTION
            const/16 v${r + 6}, 0x0
        """,
    )
}

@Suppress("unused")
val materialExpressivePatch = bytecodePatch(
    name = "Material 3 Expressive",
    description = "Turns on Material 3 Expressive: the expressive motion springs, and the " +
        "expressive look of the components that already support it. Fonts and components that " +
        "Tasks.org draws itself don't change.",
    default = false,
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_TASKS)

    execute {
        TasksThemeFingerprint.method.useExpressiveTheme("The app theme")
        TasksSettingsThemeContentFingerprint.method.useExpressiveTheme("The settings theme")
    }
}
