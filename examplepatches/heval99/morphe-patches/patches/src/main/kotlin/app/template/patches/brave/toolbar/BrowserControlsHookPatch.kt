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

internal const val BROWSER_CONTROLS = "Lapp/template/extension/brave/BrowserControls;"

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

/**
 * The one hook "Keep toolbar visible" and "Fullscreen mode" share: every value the tab's constraints getter
 * returns goes through `BrowserControls.mapConstraints(I)I`, which leaves it unchanged unless one of the two
 * patches has switched its mapping on. Inserted once whichever of them are applied.
 */
internal val browserControlsHookPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    extendWith("extensions/brave.mpe")

    execute {
        // getConstraints() is the helper class's only ()I method (k5j.a in 1.101.63:
        // `w == null ? BOTH : w.get().intValue()`). Every reader of a tab's constraint goes through it:
        // BrowserControlsManager, the gesture handler, the tab observer and update() itself.
        val helper = ConstraintsUpdateFingerprint.classDef
        val getters = helper.methods.filter {
            it.returnType == "I" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        val getter = getters.singleOrNull()
            ?: throw PatchException("${helper.type}: expected one ()I constraints getter, found ${getters.size}")

        val returns = getter.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }.map { it.index }
        if (returns.isEmpty()) throw PatchException("${helper.type}->${getter.name}()I has no return")

        // Before every return the returned register is mapped in place (the frame has a single register in
        // 1.101.63, v0 doubling as this, so nothing else may be written). The control-flow labels of the return
        // move onto the call, so branches that jumped to the return run the mapping too. Last return first keeps
        // the earlier indexes valid.
        returns.reversed().forEach { index ->
            val value = getter.getInstruction<OneRegisterInstruction>(index).registerA
            getter.addInstructionsAtControlFlowLabelChecked(
                index,
                """
                    invoke-static/range {v$value .. v$value}, $BROWSER_CONTROLS->mapConstraints(I)I
                    move-result v$value
                """,
            )
        }
    }
}
