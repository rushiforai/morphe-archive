package app.template.patches.sofascore.layout.glass

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The "Glass navigation bar" colour hook in extensions/sofascore. */
internal const val SOFASCORE_GLASS_NAVIGATION_BAR = "Lapp/template/extension/sofascore/GlassNavigationBar;"

private const val GLASS_DESCRIPTION = "Makes the bottom bar slightly see-through in dark mode."

internal val GLASS_NAVIGATION_BAR = HevalFeature(
    id = "sofascore.glass_navigation_bar",
    name = "Glass navigation bar",
    description = GLASS_DESCRIPTION,
    category = SofascoreControlsCategory.DISPLAY,
    icon = "eye",
)

private fun MethodReference.paramTypes() = parameterTypes.map { it.toString() }

/** Modifier.background(Modifier, long color, Shape) shape: (L J L)L. */
private fun MethodReference.isBackgroundShape(): Boolean {
    val params = paramTypes()
    return returnType.startsWith("L") && params.size == 3 && params[0].startsWith("L") && params[1] == "J" &&
        params[2].startsWith("L")
}

/** colorResource(int id, Composer) shape: (I L)J. */
private fun MethodReference.isColorResourceShape(): Boolean {
    val params = paramTypes()
    return returnType == "J" && params.size == 2 && params[0] == "I" && params[1].startsWith("L")
}

private fun Instruction.staticCall(): MethodReference? =
    if (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) {
        (this as? ReferenceInstruction)?.reference as? MethodReference
    } else null

/** The register holding word [word] of an invoke-static's arguments (a long takes two words). */
private fun Instruction.argumentWord(word: Int, where: String): Int = when (this) {
    is RegisterRangeInstruction -> startRegister + word
    is FiveRegisterInstruction -> when (word) {
        0 -> registerC
        1 -> registerD
        2 -> registerE
        3 -> registerF
        4 -> registerG
        else -> throw PatchException("$where: argument word $word out of range")
    }
    else -> throw PatchException("$where: not an invoke instruction")
}

/** The word index of parameter [index] of a static [ref] (no receiver). */
private fun MethodReference.wordOf(index: Int): Int =
    paramTypes().take(index).sumOf { if (it == "J" || it == "D") 2 else 1 }

private fun MutableMethod.backgroundIndices(): List<Int> =
    implementation!!.instructions.withIndex().filter { (_, insn) -> insn.staticCall()?.isBackgroundShape() == true }.map { it.index }

private fun tintSmali(register: Int) =
    "invoke-static/range {v$register .. v${register + 1}}, $SOFASCORE_GLASS_NAVIGATION_BAR->tint(J)J\n" +
        "move-result-wide v$register"

// "Glass navigation bar" (2026-11-29, translucent tint). Sofascore's bottom bar is a Compose
// floating pill plus a round first-tab button (DynamicBottomNavigation); the page already scrolls under
// both. Only a dark grey surface colour (Sofascore dark or AMOLED black) gets 90% opacity, decided at run
// time from the colour itself; light mode, saturated (team) colours and the shadow stay stock. The
// tint call uses a /range invoke so a long pair above v15 still works. The pill composable is found by its
// "tab_bar_favorites" test tag, the button by "specialHighlight";
// inside them the instructions are located by shape, never by obfuscated names:
//   1. pill: the only colorResource-shaped call `(I,L)J` + move-result-wide (surface_P) feeding the
//      background call `(L,J,L)L`; the long is tinted right after the move-result-wide.
//   2. button: the colour reaches the FIRST background call from two paths (surface_P or the world-cup
//      override), so the long is tinted just before that call. A second background call further on paints
//      the 2dp "specialHighlight" indicator and is left alone.
@Suppress("unused")
val glassNavigationBarPatch = sofascoreControls.featurePatch(
    GLASS_NAVIGATION_BAR,
    default = false,
    description = GLASS_DESCRIPTION,
) {
    classDefBy(SOFASCORE_GLASS_NAVIGATION_BAR)

    // Validate both methods completely before the first edit.
    val pill = GlassPillFingerprint.method
    val pillLabel = "Glass navigation bar (pill)"
    val pillInstructions = pill.implementation!!.instructions.toList()
    val colorCalls = pillInstructions.withIndex().filter { (index, insn) ->
        insn.staticCall()?.isColorResourceShape() == true &&
            pillInstructions.getOrNull(index + 1)?.opcode == Opcode.MOVE_RESULT_WIDE
    }
    if (colorCalls.size != 1) {
        throw PatchException("$pillLabel: expected one colorResource call + move-result-wide, found ${colorCalls.size}")
    }
    val moveResultIndex = colorCalls.single().index + 1
    val pillColor = (pillInstructions[moveResultIndex] as OneRegisterInstruction).registerA
    val pillBackground = pillInstructions.getOrNull(moveResultIndex + 1)
    val pillBackgroundRef = pillBackground?.staticCall()
    if (pillBackground == null || pillBackgroundRef == null || !pillBackgroundRef.isBackgroundShape() ||
        pillBackground.argumentWord(pillBackgroundRef.wordOf(1), pillLabel) != pillColor
    ) {
        throw PatchException("$pillLabel: the colour is not consumed by the background call that follows it")
    }
    pill.requireNoBranchTargetAt(moveResultIndex + 1, "$pillLabel colour")

    val button = GlassButtonFingerprint.method
    val buttonLabel = "Glass navigation bar (button)"
    val backgrounds = button.backgroundIndices()
    if (backgrounds.size < 2) {
        throw PatchException("$buttonLabel: expected the button and indicator background calls, found ${backgrounds.size}")
    }
    val buttonBackground = backgrounds.first()
    val buttonInstructions = button.implementation!!.instructions.toList()
    val buttonRef = buttonInstructions[buttonBackground].staticCall()!!
    val buttonColor = buttonInstructions[buttonBackground].argumentWord(buttonRef.wordOf(1), buttonLabel)

    pill.addInstructionsChecked(moveResultIndex + 1, tintSmali(pillColor))
    button.addInstructionsAtControlFlowLabelChecked(buttonBackground, tintSmali(buttonColor))
}
