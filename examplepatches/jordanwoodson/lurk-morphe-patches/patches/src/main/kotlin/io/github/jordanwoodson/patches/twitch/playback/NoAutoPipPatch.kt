package io.github.jordanwoodson.patches.twitch.playback

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions

/** Twitch's own switch, "Automatically Pop-out Player". */
private const val AUTO_POP_OUT = "auto_popout_m"
/** The setting's getter, its listener, the native player, and the setting's value for other players and screens. */
private const val READS = 4

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

/** The calls that read a switch by its name and default. */
private fun Method.switchReads(): List<Int> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    if (code.none { it.string() == AUTO_POP_OUT }) return emptyList()
    return code.indices.filter { index ->
        val call = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
        call != null && call.name == "getBoolean" && call.returnType == "Z" &&
            call.parameterTypes.joinToString("") == "Ljava/lang/String;Z"
    }
}

@Suppress("unused")
val noAutoPipPatch = bytecodePatch(
    name = "No automatic picture-in-picture",
    description = "Keeps Twitch from opening the floating video when you leave the app while watching.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)
    execute {
        // Twitch reads its switch where it needs it, in the native player and for React Native's. The answer changes
        // after each read, so what is saved stays, and the pop-out button in the player still works.
        val readers = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.switchReads().isNotEmpty() }) readers += classDef.type
        }
        var reads = 0
        for (type in readers) {
            for (method in mutableClassDefBy(type).methods) {
                for (index in method.switchReads().reversed()) {
                    val result = method.implementation!!.instructions.toList()[index + 1]
                    if (result.opcode != Opcode.MOVE_RESULT) throw PatchException("Twitch: the pop-out switch is read another way")
                    val register = (result as OneRegisterInstruction).registerA
                    method.addInstructions(index + 2, invokeStatic("$PLAYBACK->autoPip(Z)Z", register) + "\nmove-result v$register")
                    reads++
                }
            }
        }
        if (reads != READS) throw PatchException("Twitch: the pop-out switch is read in $reads places instead of $READS")
        Locators.record("twitch.no_auto_pip.readers", readers.sorted().joinToString(" "))
        twitchSettings.add(SwitchSetting("no_auto_pip", "No automatic picture-in-picture",
            "Don't open the floating video when you leave Twitch while watching. With Background audio on, the sound goes on.",
            Section.PLAYBACK, default = false))
    }
}
