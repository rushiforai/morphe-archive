package app.template.patches.brave.toolbar

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

// Chromium's BrowserControlsState values (cc/input/browser_controls_state.h).
private const val SHOWN = 1
private const val BOTH = 3

// TabBrowserControlsConstraintsHelper.update(int current, boolean animate) (k5j.e(IZ)V in 1.101.63): it
// builds the offset tags (kept OffsetTag / BrowserControlsOffsetTagModifications) and hands the new state to
// native through the JNI proxy J.N.VIIOOZ. Only this method and xp3.onResumeWithNative call VIIOOZ, and
// only this one creates the offset tag modifications, so the class is found without its R8 name.
internal object ConstraintsUpdateFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "Z"),
    filters = listOf(
        newInstance("Lorg/chromium/cc/input/OffsetTag;"),
        newInstance("Lorg/chromium/cc/input/BrowserControlsOffsetTagModifications;"),
        methodCall(definingClass = "LJ/N;", name = "VIIOOZ"),
    ),
)

@Suppress("unused")
val keepToolbarVisiblePatch = bytecodePatch(
    name = "Keep toolbar visible",
    description = "Stops the toolbars from hiding while you scroll.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        // 1. getConstraints() is the helper class's only ()I method (k5j.a in 1.101.63:
        //    `w == null ? BOTH : w.get().intValue()`). Every reader of a tab's constraint goes through it:
        //    BrowserControlsManager, the gesture handler, the tab observer and update() itself.
        val helper = ConstraintsUpdateFingerprint.classDef
        val getters = helper.methods.filter {
            it.returnType == "I" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        val getter = getters.singleOrNull()
            ?: throw PatchException("${helper.type}: expected one ()I constraints getter, found ${getters.size}")

        val returns = getter.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }.map { it.index }
        if (returns.isEmpty()) throw PatchException("${helper.type}->${getter.name}()I has no return")

        // 2. Before every return map BOTH (hide on scroll) to SHOWN. HIDDEN (HTML5 video fullscreen) and SHOWN
        //    stay as they are. The getter's frame has a single register in 1.101.63 (v0 doubles as this), so
        //    the mapping works on the returned register alone: subtract BOTH, return SHOWN on zero, otherwise
        //    add BOTH back and fall through to the stock return. The control-flow labels of the return move onto
        //    the inserted code, so branches that jumped to the return run the mapping too. Last return first
        //    keeps the earlier indexes valid.
        returns.reversed().forEach { index ->
            val value = getter.getInstruction<OneRegisterInstruction>(index).registerA
            if (value > 15) throw PatchException("${getter.name}()I: return register v$value does not fit const/4")
            getter.addInstructionsAtControlFlowLabelChecked(
                index,
                """
                    add-int/lit8 v$value, v$value, -$BOTH
                    if-nez v$value, :keep
                    const/4 v$value, $SHOWN
                    return v$value
                    :keep
                    add-int/lit8 v$value, v$value, $BOTH
                """,
            )
        }
    }
}
