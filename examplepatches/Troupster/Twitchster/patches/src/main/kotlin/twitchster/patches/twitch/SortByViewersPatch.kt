package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import twitchster.patches.twitch.Constants.HOME_LAYOUT
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

private const val SORT_PREFERENCE = "shared_pref_sort_method"

private fun Instruction.isString(text: String) =
    opcode == Opcode.CONST_STRING && ((this as ReferenceInstruction).reference as StringReference).string == text

private fun Method.readsSortPreference() = implementation?.instructions?.any { it.isString(SORT_PREFERENCE) } == true

/**
 * The Following tab's view model reads its sort order at start from the preference
 * "shared_pref_sort_method", a name of one of Twitch's sort methods, "Recommended" when
 * nothing is saved. The string it read goes through the extension, which answers
 * "ViewerCount" while the setting is on.
 */
@Suppress("unused")
val sortByViewersPatch = patch(
    name = "Sort Following by viewers",
    description = "The Following tab lists live channels with the most viewers first every time Twitch starts, " +
        "instead of Twitch's recommended order.",
) {
    compatibleWith(TWITCH_CHECKED)

    dependsOn(applicationHookPatch, classicHomePatch)

    execute {
        val owners = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.readsSortPreference() }) owners += classDef.type
        }
        var hooked = 0
        owners.forEach { type ->
            mutableClassDefBy(type).methods.filter { it.readsSortPreference() }.forEach { method ->
                val code = method.implementation!!.instructions.toList()
                code.indices.filter { code[it].isString(SORT_PREFERENCE) }.reversed().forEach { name ->
                    // Only the read has its result moved to a register; a write returns nothing or is not used.
                    val call = (name + 1 until minOf(name + 6, code.size)).firstOrNull { code[it].opcode.name.startsWith("invoke", ignoreCase = true) }
                        ?: return@forEach
                    val result = code.getOrNull(call + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } ?: return@forEach
                    val register = (result as OneRegisterInstruction).registerA
                    method.addInstructions(
                        call + 2,
                        """
                            invoke-static/range {v$register .. v$register}, $HOME_LAYOUT->sortMethod(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$register
                        """,
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("The Following tab's saved sort order is no longer read")
        enableFeature("enableSortViewers")
    }
}
