package app.noam.patches.bump.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.coreCaller
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.mutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val MODE_LISTENER = "Landroid/media/AudioManager\$OnModeChangedListener;"

@Suppress("unused")
val hideCallsPatch = bytecodePatch(
    name = "Hide my calls",
    description = "Adds a switch in Noam's Patches. When it's on, Bump doesn't send that you're on a call, for phone " +
        "calls and calls in other apps.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("hideCalls")

        // One listener of the phone's audio mode tells the core about calls.
        val reporter = coreCaller("device", "on_call_state_changed")
        val listener = mutableClassDefBy(reporter.type)
        if (MODE_LISTENER !in listener.interfaces || !reporter.key.startsWith("onModeChanged(I)")) {
            throw PatchException("Calls are read differently in ${reporter.type}")
        }
        mutable(reporter).addInstructions(
            0,
            """
                invoke-static { p1 }, ${Constants.CALLS}->mode(I)I
                move-result p1
            """,
        )
        listener.methods.single { it.name == "<init>" }.apply {
            val code = code()
            addInstructions(code.indexOfFirst { it.opcode == Opcode.RETURN_VOID }, "invoke-static { p0 }, ${Constants.CALLS}->made(Ljava/lang/Object;)V")
        }

        // And its owner reads the mode itself when the core asks for the phone's whole state.
        val owner = mutableClassDefBy(listener.fields.map { it.type }.singleOrNull { it.length > 1 && !it.startsWith("Landroid/") }
            ?: throw PatchException("No single owner of the call listener"))
        var reads = 0
        owner.methods.forEach { method ->
            method.code().withIndex().reversed().forEach { (index, instruction) ->
                val ref = instruction.methodReference
                if (ref?.definingClass != "Landroid/media/AudioManager;" || ref.name != "getMode") return@forEach
                val result = method.code()[index + 1]
                if (result.opcode != Opcode.MOVE_RESULT) return@forEach
                val mode = (result as OneRegisterInstruction).registerA
                method.addInstructions(
                    index + 2,
                    """
                        invoke-static/range { v$mode .. v$mode }, ${Constants.CALLS}->mode(I)I
                        move-result v$mode
                    """,
                )
                reads++
            }
        }
        if (reads != 1) throw PatchException("Found $reads reads of the audio mode")
    }
}
