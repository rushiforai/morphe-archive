package io.github.jordanwoodson.patches.kick.navigation

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.kick.shared.HermesOp
import io.github.jordanwoodson.patches.kick.shared.OTA_UPDATES_OFF
import io.github.jordanwoodson.patches.kick.shared.kickHermes
import io.github.jordanwoodson.patches.kick.shared.kickHermesPatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "fix_back_button"

@Suppress("unused")
val fixBackButtonPatch = rawResourcePatch(
    name = "Fix Back on Home",
    description = "Lets Android's Back button or gesture leave Kick from Home." + OTA_UPDATES_OFF,
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickHermesPatch)
    execute {
        // Kick consumes Back if segments[1] == "(home)" or segments[0] == "(screens)".
        // Send only the Home comparison to the existing false return. The router can still pop a
        // screen before Android backgrounds the task, and other handlers (player, sheets) stay intact.
        val home = kickHermes.stringId("(home)")
        val screens = kickHermes.stringId("(screens)")
        val handler = kickHermes.functionsNamed("onBackPress").singleOrNull { function ->
            val loaded = kickHermes.instructions(function).mapNotNull { it.stringLoaded() }
            loaded == listOf(home, screens)
        } ?: throw PatchException("Kick: expected one Home back handler")
        val code = kickHermes.instructions(handler)
        fun compares(index: Int, segment: Int, name: Int): Boolean {
            val read = code[index]
            val label = code[index + 1]
            val jump = code[index + 2]
            return read.op == HermesOp.GET_BY_INDEX && read.u8(3) == segment &&
                label.stringLoaded() == name && jump.op == HermesOp.J_STRICT_EQUAL &&
                jump.u8(2) == read.u8(1) && jump.u8(3) == label.u8(1) && jump.target() == code[10].offset
        }
        fun returns(index: Int, value: Int) = code[index].op == value && code[index + 1].op == HermesOp.RET &&
            code[index].u8(1) == code[index + 1].u8(1)
        if (code.size != 12 || !compares(2, 1, home) || !compares(5, 0, screens) ||
            code[2].u8(2) != code[5].u8(2) || !returns(8, HermesOp.LOAD_CONST_FALSE) ||
            !returns(10, HermesOp.LOAD_CONST_TRUE)
        ) throw PatchException("Kick: the Home back handler changed")
        val branch = code[4]
        val fallThrough = branch.bytes.copyOf()
        fallThrough[1] = (code[8].offset - branch.offset).toByte()
        kickHermes.replaceInstruction(handler, KEY, branch, fallThrough)
        kickSettings.add(SwitchSetting(KEY, "Fix Back on Home",
            "Press Back on Home to leave Kick. Open screens and menus still go back first.",
            Section.INTERFACE, restart = true))
    }
}
