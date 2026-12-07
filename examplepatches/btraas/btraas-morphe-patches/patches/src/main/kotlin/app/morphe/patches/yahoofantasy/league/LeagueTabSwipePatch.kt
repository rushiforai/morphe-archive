package app.morphe.patches.yahoofantasy.league

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.yahoofantasy.misc.settings.settingsPatch
import app.morphe.patches.yahoofantasy.shared.Constants.COMPATIBILITY_YAHOO_FANTASY
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS = "Lapp/morphe/extension/yahoofantasy/patches/LeagueTabSwipePatch;"

private const val SUB_NAV_FRAGMENT =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/viewpager/SubNavViewPagerBaseFragment;"

/** The league screen, with the Team, Standings, Players and League tabs. */
private const val LEAGUE_FRAGMENT =
    "Lcom/yahoo/mobile/client/android/fantasyfootball/ui/FullFantasyViewPagerFragment;"

/** The setup of a screen with tabs, which turns swiping between them on or off. */
internal object SubNavViewCreatedFingerprint : Fingerprint(
    definingClass = SUB_NAV_FRAGMENT,
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val leagueTabSwipePatch = bytecodePatch(
    name = "Disable league tab swiping",
    description = "Adds a switch to stop swiping from moving between the " +
        "Team, Standings, Players and League tabs, so wide tables scroll sideways instead.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_FANTASY)

    dependsOn(settingsPatch)

    execute {
        // The screen asks itself if swiping is on (a method that returns a boolean) right before
        // turning it on or off. Find that method's name from the call.
        val instructions = SubNavViewCreatedFingerprint.method.instructions.toList()
        val setInputIndex = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "setUserInputEnabled"
        }
        check(setInputIndex > 1) { "setUserInputEnabled call not found" }
        val swipeCheck = instructions.subList(0, setInputIndex).last {
            val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
            it.opcode == Opcode.INVOKE_VIRTUAL && reference?.definingClass == SUB_NAV_FRAGMENT &&
                reference.returnType == "Z" && reference.parameterTypes.isEmpty()
        }
        val swipeCheckName = ((swipeCheck as ReferenceInstruction).reference as MethodReference).name

        // The league screen's answer, from a feature flag of the app.
        val leagueSwipeCheck = mutableClassDefBy(LEAGUE_FRAGMENT).methods.single {
            it.name == swipeCheckName && it.returnType == "Z" && it.parameters.isEmpty()
        }
        leagueSwipeCheck.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }
            .reversed()
            .forEach { (index, instruction) ->
                val register = (instruction as OneRegisterInstruction).registerA
                leagueSwipeCheck.addInstructions(
                    index,
                    """
                        invoke-static { v$register }, $EXTENSION_CLASS->isSwipeEnabled(Z)Z
                        move-result v$register
                    """
                )
            }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
