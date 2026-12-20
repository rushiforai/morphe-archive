package app.bin0culars.patches.reddit.layout.collapsedheaders

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.NAV_TOP_BAR
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.NAVIGATION
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/CollapsedHeadersPatch;"

private fun moveResultRegister(method: MutableMethod, index: Int): Int {
    val instruction = method.getInstruction(index)
    val register = (instruction as? OneRegisterInstruction)?.registerA
    if (instruction.opcode != Opcode.MOVE_RESULT || register == null || register > 15) {
        throw PatchException("Expected MOVE_RESULT to v0-v15 at index $index in ${method.name}, found ${instruction.opcode}")
    }
    return register
}

@Suppress("unused")
val collapsedHeadersPatch =
    patch(
        name = "Collapsed page headers",
        description = "Opens communities, custom feeds and profiles with the banner header folded into the top bar. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "collapsed_page_headers",
                    section = NAVIGATION,
                    title = "Open pages with the header collapsed",
                    summary = "Communities, custom feeds and profiles open with the banner folded into the top bar. Scroll up to see it.",
                    aiHint = "Start subreddits and profiles scrolled past the giant top banner image",
                    default = false,
                    group = NAV_TOP_BAR,
                ),
            )

            TopBarStateConstructorFingerprint.method.addInstructions(
                0,
                """
                    invoke-static {p1}, $EXTENSION_CLASS->initialHeaderExpanded(Z)Z
                    move-result p1
                """.trimIndent(),
            )

            val subredditMethod = SubredditHeaderCollapseFingerprint.method
            val matches = SubredditHeaderCollapseFingerprint.instructionMatches
            val subReg = moveResultRegister(subredditMethod, matches[1].index + 1)
            val modMoveIndex = matches[3].index + 1
            val modReg = moveResultRegister(subredditMethod, modMoveIndex)

            subredditMethod.addInstructions(
                modMoveIndex + 1,
                """
                    invoke-static {v$subReg, v$modReg}, $EXTENSION_CLASS->collapseSubredditHeader(ZZ)Z
                    move-result v$subReg
                    const/4 v$modReg, 0x0
                """.trimIndent(),
            )
        }
    }
