package io.github.jordanwoodson.patches.kick.systembars

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.ChoiceSetting
import io.github.jordanwoodson.patches.shared.settings.Section

@Suppress("unused")
val systemNavigationBarPatch = bytecodePatch(
    name = "System navigation bar",
    description = "Makes the strip behind Android's navigation buttons transparent or black translucent.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSettingsPatch)

    execute {
        // Kick is edge to edge: React Native makes each window's bars transparent and leaves "contrast enforced"
        // on, so with three-button navigation Android draws its own translucent sheet behind the buttons, white
        // when the app started in the light system theme. The extension restyles the window right after React
        // Native has set it up, for the main window and for each modal's.
        ActivityEdgeToEdgeFingerprint.afterEdgeToEdge("edge-to-edge setup of the activity")
        ModalWindowFingerprint.afterEdgeToEdge("edge-to-edge setup of a modal")

        kickSettings.add(
            ChoiceSetting(
                "system_navigation_bar",
                "System navigation bar",
                "What Android draws behind its Back, Home and Recents buttons. Gesture navigation is already " +
                    "transparent. Needs Android 10 or newer.",
                Section.INTERFACE,
                "0",
                listOf("Kick's own" to "0", "Transparent" to "1", "Black translucent" to "2"),
                restart = true,
            ),
        )
    }
}

/**
 * Adds the extension's call right after the method's one call of React Native's enableEdgeToEdge(Window), with the
 * window that call was given. The call keeps its place, so a path that skips it skips the extension too.
 */
context(context: BytecodePatchContext)
private fun Fingerprint.afterEdgeToEdge(what: String) {
    kickMatch(what).method.apply {
        val code = implementation!!.instructions.toList()
        val call = code.indices.singleOrNull {
            code[it].opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                (code[it] as ReferenceInstruction).reference.toString() == ENABLE_EDGE_TO_EDGE
        } ?: throw PatchException("Kick: the $what no longer calls enableEdgeToEdge once")
        val window = when (val instruction = code[call]) {
            is FiveRegisterInstruction -> instruction.registerC
            is RegisterRangeInstruction -> instruction.startRegister
            else -> throw PatchException("Kick: the $what passes its window in an unknown form")
        }
        addInstructions(call + 1, invokeStatic("$KICK_SYSTEM_BARS->navigationBar($WINDOW)V", window))
    }
}
