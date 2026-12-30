// Based on zimza1abim/kanye-morphe-patches (GPL-3.0), https://github.com/zimza1abim/kanye-morphe-patches:
// patches/src/main/kotlin/app/template/patches/brave/toolbar/AutoHideToolbarWithAccessibilityPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: screen readers still keep the toolbar in place.

package app.template.patches.brave.toolbar.a11y

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_BRAVE_EXPERIMENTAL
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Format
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.ReferenceType
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val ACCESSIBILITY_STATE = "Lorg/chromium/ui/accessibility/AccessibilityState;"
private const val ACCESSIBILITY_MANAGER = "Landroid/view/accessibility/AccessibilityManager;"

// TabStateBrowserControlsVisibilityDelegate's hiding-reason calculation (pyj.t()I in 1.101.67): the only method
// that records this histogram. One of its reasons is "an accessibility service is on", read through
// AccessibilityState.
internal object LockedByTabStateFingerprint : Fingerprint(
    filters = listOf(string("Android.BrowserControls.LockedByTabState")),
)

private fun Method.body() = implementation?.instructions?.toList().orEmpty()

private fun Method.accessibilityStateCalls() = body().withIndex().filter { (_, insn) ->
    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
    insn.opcode == Opcode.INVOKE_STATIC && ref?.definingClass == ACCESSIBILITY_STATE &&
        ref.returnType == "Z" && ref.parameterTypes.isEmpty()
}

private fun Method.calls(owner: String, name: String) = body().any {
    val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
    ref?.definingClass == owner && ref.name == name
}

@Suppress("unused")
val autoHideToolbarWithAccessibilityPatch = bytecodePatch(
    name = "Auto-hide toolbar with accessibility services",
    description = "Lets the toolbars hide while you scroll when an accessibility app other than a screen reader is on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BRAVE_EXPERIMENTAL)

    execute {
        // Stock pins the toolbars when touch exploration is on (TalkBack and other screen readers) OR when any
        // enabled service can perform gestures (automation apps, key mappers, Voice Access, ...). R8 folds the
        // two checks into one AccessibilityState helper (e()Z in 1.101.67). The call is pointed at the
        // touch-exploration check alone, so screen-reader users keep the pinned toolbars.
        val state = classDefBy(ACCESSIBILITY_STATE)
        val predicates = state.methods.filter {
            AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.isEmpty() &&
                it.implementation != null
        }
        val touch = predicates.filter { it.calls(ACCESSIBILITY_MANAGER, "isTouchExplorationEnabled") }.singleOrNull()
            ?: throw PatchException("$ACCESSIBILITY_STATE: expected one touch-exploration ()Z check")
        val byName = predicates.associateBy { it.name }

        val method = LockedByTabStateFingerprint.method
        val calls = method.accessibilityStateCalls()
        if (calls.size !in 1..2) {
            throw PatchException("${method.definingClass}->${method.name}: expected one or two accessibility checks, found ${calls.size}")
        }

        var changed = 0
        calls.forEach { (index, insn) ->
            val name = ((insn as ReferenceInstruction).reference as MethodReference).name
            val target = byName[name] ?: throw PatchException("${method.name}: accessibility check $name()Z not found")
            if (name == touch.name) return@forEach

            // The folded helper is exactly `touch() || other()`: two AccessibilityState calls, no other call,
            // both results tested with if-nez.
            val body = target.implementation!!.instructions.toList()
            val innerNames = target.accessibilityStateCalls().map {
                ((it.value as ReferenceInstruction).reference as MethodReference).name
            }
            // (Opcode.name is the smali name, "if-nez"; the instruction format tells branches and calls apart.)
            val branches = body.filter { it.opcode.format == Format.Format21t || it.opcode.format == Format.Format22t }
            val folded = innerNames.size == 2 && innerNames.count { it == touch.name } == 1 &&
                body.count { it.opcode.referenceType == ReferenceType.METHOD } == 2 &&
                branches.size == 2 && branches.all { it.opcode == Opcode.IF_NEZ }
            when {
                // touch() || gestures(): call touch() instead (same shape, the stock move-result follows).
                folded -> method.replaceInstruction(index, "invoke-static {}, $ACCESSIBILITY_STATE->${touch.name}()Z")
                // Unfolded build: the gesture-capable-service check alone reads false.
                target.calls(ACCESSIBILITY_MANAGER, "getEnabledAccessibilityServiceList") -> {
                    val result = method.implementation!!.instructions.getOrNull(index + 1)
                    if (result?.opcode != Opcode.MOVE_RESULT) throw PatchException("${method.name}: accessibility check result is not moved")
                    val register = (result as OneRegisterInstruction).registerA
                    method.replaceInstruction(index + 1, if (register < 16) "const/4 v$register, 0x0" else "const/16 v$register, 0x0")
                }
                else -> throw PatchException("${method.name}: unknown accessibility check ${target.name}()Z")
            }
            changed++
        }
        if (changed == 0) throw PatchException("${method.name}: no accessibility check to narrow")
    }
}
