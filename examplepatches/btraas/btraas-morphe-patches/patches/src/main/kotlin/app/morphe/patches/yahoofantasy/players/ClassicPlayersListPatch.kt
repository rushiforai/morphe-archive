package app.morphe.patches.yahoofantasy.players

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.yahoofantasy.misc.settings.settingsPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private val Instruction.methodReference
    get() = (this as? ReferenceInstruction)?.reference as? MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/yahoofantasy/patches/ClassicPlayersListPatch;"

private const val PLAYERS_TAB_FRAGMENT =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/playerstab/PlayersTabFragment;"
private const val LEGACY_PLAYER_FRAGMENT =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/ui/fragments/LegacyPlayerFragment;"

/**
 * Makes the league's Players tab: the redesigned screen when a feature flag is on for the sport,
 * else the classic one. Found by making both.
 */
internal object PlayersTabFactoryFingerprint : Fingerprint(
    returnType = "Landroidx/fragment/app/Fragment;",
    parameters = listOf(),
    custom = { method, _ ->
        val types = method.implementation?.instructions
            ?.filter { it.opcode == Opcode.NEW_INSTANCE }
            ?.map { ((it as ReferenceInstruction).reference as TypeReference).type }
            .orEmpty()
        PLAYERS_TAB_FRAGMENT in types && LEGACY_PLAYER_FRAGMENT in types
    },
)

@Suppress("unused")
val classicPlayersListPatch = bytecodePatch(
    name = "Classic players list",
    description = "Adds a switch to bring back the league's Players tab " +
        "from before May 2026, with Top Available Players and its full list and filters.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(settingsPatch)

    execute {
        // The Players tab factory checks the feature flag with (flag, flags, sport) returns boolean.
        // Find that check and the getter of the flag it is given.
        val factory = PlayersTabFactoryFingerprint.method.instructions.toList()
        val checkIndex = factory.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC && it.methodReference?.returnType == "Z"
        }
        check(checkIndex >= 0) { "Players tab redesign check not found" }
        val flagCheck = factory[checkIndex].methodReference!!
        val flagGetter = factory.subList(0, checkIndex).first {
            it.opcode == Opcode.INVOKE_STATIC &&
                it.methodReference?.returnType == flagCheck.parameterTypes.first().toString()
        }.methodReference!!

        // Every check of that flag: the league tab list, the tab factory and others.
        var hooked = 0
        val classes = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (classDef.methods.any { method ->
                    method.implementation?.instructions?.any { it.methodReference == flagGetter } == true
                }
            ) classes += classDef
        }
        classes.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.instructions.toList()
                instructions.indices.filter { instructions[it].methodReference == flagGetter }
                    .reversed()
                    .forEach { getterIndex ->
                        val index = (getterIndex until instructions.size).first {
                            instructions[it].methodReference == flagCheck
                        }
                        val moveResult = instructions[index + 1]
                        check(moveResult.opcode == Opcode.MOVE_RESULT) { "Unexpected redesign check" }
                        val register = (moveResult as OneRegisterInstruction).registerA
                        method.addInstructions(
                            index + 2,
                            """
                                invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->useRedesign(Z)Z
                                move-result v$register
                            """
                        )
                        hooked++
                    }
            }
        }
        check(hooked >= 2) { "Expected the Players tab redesign checks, found $hooked" }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
