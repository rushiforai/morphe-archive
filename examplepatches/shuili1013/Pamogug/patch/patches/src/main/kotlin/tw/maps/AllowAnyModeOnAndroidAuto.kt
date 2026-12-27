package tw.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Lets Android Auto navigate in whatever travel mode the route has: driving routes stay
 * driving, two-wheeler routes stay two-wheeler, and neither is refused.
 *
 * Maps 26.49 refuses a projected route whose mode differs from bujr.d() in two places:
 *  - tuo.h(ckpk) -> tuo.f() adds PROJECTED_ONLY_DRIVING/TWO_WHEELER_SUPPORTED
 *    ("To navigate on Android Auto, switch to ... directions and start again");
 *  - vdt.h (SessionAwareNavigationModeTracker.Listener.onNewSession) ends car navigation.
 * Both are disabled here; route requests themselves are left unchanged.
 */
@Suppress("unused")
val allowAnyModeOnAndroidAuto = bytecodePatch(
    name = "Allow any travel mode on Android Auto",
    description = "26.49.01.1032234246 only. Android Auto no longer refuses navigation for its travel mode: driving " +
        "routes navigate as driving and two-wheeler routes as two-wheeler, without \"switch to ... directions\".",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    execute {
        fun methodRef(insn: Any?) = (insn as? ReferenceInstruction)?.reference as? MethodReference

        // 2. tuo.h(mode): never report a mode mismatch.
        val guard = mutableClassDefBy("Ltuo;").methods.singleOrNull {
            it.name == "h" && it.returnType == "Z" && it.parameterTypes.map(CharSequence::toString) == listOf("Lckpk;")
        } ?: throw PatchException("tuo.h(ckpk) not found; Maps changed")
        if (guard.implementation?.instructions?.none { methodRef(it)?.let { r -> r.definingClass == "Lbujr;" && r.name == "d" } == true } != false) {
            throw PatchException("tuo.h no longer compares against bujr.d(); Maps changed")
        }
        guard.addInstructions(0, "const/4 v0, 0x0\nreturn v0")

        // 3. vdt.h: treat the new session's mode as the supported one.
        val tracker = mutableClassDefBy("Lvdt;").methods.singleOrNull { method ->
            method.name == "h" && method.implementation?.instructions?.any {
                (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                    ((it as ReferenceInstruction).reference as StringReference).string ==
                    "SessionAwareNavigationModeTracker.Listener.onNewSession"
            } == true
        } ?: throw PatchException("SessionAwareNavigationModeTracker.onNewSession not found; Maps changed")
        val trackerInsns = tracker.implementation!!.instructions.toList()
        val call = trackerInsns.indexOfFirst { methodRef(it)?.let { r -> r.definingClass == "Lbujr;" && r.name == "d" } == true }
        val result = trackerInsns.getOrNull(call + 1)
        val compare = trackerInsns.getOrNull(call + 2)
        if (call < 0 || result?.opcode != Opcode.MOVE_RESULT_OBJECT || compare?.opcode != Opcode.IF_EQ) {
            throw PatchException("onNewSession no longer compares the session mode with bujr.d(); Maps changed")
        }
        val supported = (result as OneRegisterInstruction).registerA
        compare as TwoRegisterInstruction
        val sessionMode = if (compare.registerB == supported) compare.registerA else compare.registerB
        if (sessionMode > 15 || supported > 15) throw PatchException("onNewSession registers out of range")
        tracker.addInstruction(call + 2, "move-object v$supported, v$sessionMode")
    }
}
