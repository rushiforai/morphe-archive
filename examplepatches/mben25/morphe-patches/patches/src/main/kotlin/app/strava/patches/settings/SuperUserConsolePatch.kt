package app.strava.patches.settings

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val SU_ACTIVITY = "com.strava.view.superuser.SuperUserToolsActivity"

private val superUserManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val activities = doc.getElementsByTagName("activity")
            val activity = (0 until activities.length).map { activities.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == SU_ACTIVITY }
                ?: throw PatchException("$SU_ACTIVITY not in manifest")
            activity.setAttribute("android:exported", "true")
        }
    }
}

@Suppress("unused")
val superUserConsolePatch = bytecodePatch(
    name = "Unlock SuperUser debug console",
    description = "Exports Strava's hidden SuperUser tools (feature switches, modular UI tools, " +
        "network settings) so adb can open them. Debug only: any app on the phone could then " +
        "launch it.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)
    dependsOn(superUserManifestPatch)

    execute {
        // onCreate finishes unless the athlete is a Strava employee: NOP the finish() and the
        // branch that skips it.
        val onCreate = mutableClassDefBy("L${SU_ACTIVITY.replace('.', '/')};").methods.first { it.name == "onCreate" }
        val instructions = onCreate.implementation!!.instructions
        val finish = instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                ((it as ReferenceInstruction).reference as MethodReference).let { ref ->
                    ref.definingClass == "Landroid/app/Activity;" && ref.name == "finish"
                }
        }
        if (finish < 0) throw PatchException("SuperUserToolsActivity finish() not found")
        val branch = (finish - 1 downTo maxOf(0, finish - 6)).firstOrNull { instructions[it].opcode == Opcode.IF_NEZ }
        onCreate.replaceInstruction(finish, "nop")
        branch?.let { onCreate.replaceInstruction(it, "nop") }
    }
}
