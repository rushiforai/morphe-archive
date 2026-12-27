package tw.maps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * `bujr.d()` is the single "travel mode Android Auto supports" source in Maps 26.49. Every
 * projected-mode decision compares against it:
 *  - tuo.h()/tuo.f(): adds PROJECTED_ONLY_DRIVING_SUPPORTED when the route's mode differs;
 *  - vdt.h(): ends navigation on the car screen when the mode differs
 *    ("To navigate on Android Auto, switch to driving directions and start again");
 *  - the car search: builds the request for destinations searched on the car screen.
 *
 * Stock Maps returns TWO_WHEELER only when the car reports itself as a MOTORCYCLE, which a
 * re-signed Maps never learns (its private car connection is skipped). Returning TWO_WHEELER
 * unconditionally makes Android Auto accept two-wheeler navigation started on the phone and
 * plan two-wheeler routes for destinations searched on the head unit. Driving navigation
 * is then the one refused on Android Auto -- intended for a motorcycle-only head unit.
 *
 * Replaces "Experimental projected CAR two-wheeler routing" (both edit bujr.d()); select one.
 */
@Suppress("unused")
val alwaysTwoWheelerOnAndroidAuto = bytecodePatch(
    name = "Always two-wheeler on Android Auto",
    description = "26.49.01.1032234246 only. Android Auto treats two-wheeler (motorcycle) as its supported mode, so " +
        "destinations searched on the head unit default to two-wheeler routes. Use with " +
        "\"Allow any travel mode on Android Auto\" so driving routes are still accepted.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    execute {
        val method = mutableClassDefBy("Lbujr;").methods.singleOrNull {
            it.name == "d" && it.parameterTypes.isEmpty() && it.returnType == "Lckpk;"
        } ?: throw PatchException("bujr.d()Lckpk; not found; Maps changed")
        val implementation = method.implementation ?: throw PatchException("bujr.d() has no body")

        // Fingerprint: the projected selector chooses between DRIVE (ckpk.a) and TWO_WHEELER (ckpk.f).
        val modes = implementation.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? FieldReference)
                ?.takeIf { ref -> ref.definingClass == "Lckpk;" && ref.type == "Lckpk;" }?.name
        }.toSet()
        if (!modes.containsAll(setOf("a", "f"))) {
            throw PatchException("bujr.d() no longer selects between ckpk.a and ckpk.f; Maps changed")
        }
        if (implementation.registerCount < 1) throw PatchException("bujr.d() has no register to use")
        // Its first instruction would already return TWO_WHEELER if applied twice.
        val first = implementation.instructions.first()
        if (((first as? ReferenceInstruction)?.reference as? FieldReference)?.let { it.definingClass == "Lckpk;" && it.name == "f" } == true) {
            throw PatchException("Already applied")
        }

        method.addInstructions(
            0,
            """
                sget-object v0, Lckpk;->f:Lckpk;
                return-object v0
            """,
        )
    }
}
