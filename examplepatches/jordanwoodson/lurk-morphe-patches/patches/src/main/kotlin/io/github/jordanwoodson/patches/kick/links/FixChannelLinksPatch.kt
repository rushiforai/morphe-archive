package io.github.jordanwoodson.patches.kick.links

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.kick.shared.HermesInstruction
import io.github.jordanwoodson.patches.kick.shared.HermesOp
import io.github.jordanwoodson.patches.kick.shared.OTA_UPDATES_OFF
import io.github.jordanwoodson.patches.kick.shared.kickHermes
import io.github.jordanwoodson.patches.kick.shared.kickHermesPatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "fix_channel_links"

/** What Kick takes for a channel's name in a link: 3 to 25 characters, none of them four times in a row. */
private const val NAME_RULE = "^(?!^_)(?:([a-zA-Z0-9_-])(?!\\1{3})){3,25}(?!_\$)\$"

/** The same characters in any order, a pattern that other code in the bundle uses. */
private const val NAME_CHARACTERS = "^[A-Za-z0-9_-]*\$"

private fun fail(what: String): Nothing = throw PatchException("Kick: channel links $what")

/**
 * Kick looks at a kick.com link's path to see which screen it is for, a channel's page last: any path of one part
 * that isn't on its list of other pages and passes [NAME_RULE]. That rule is stricter than the names Kick has: channels
 * such as name2222 exist. Kick knows no screen for their links and hands them back to Android, which gives them
 * to Kick again, endlessly, or opens the browser when Kick isn't the app for kick.com links, as after patching.
 *
 * A regular expression is compiled into the bundle, so the edit makes the check use one that is there already.
 */
@Suppress("unused")
val fixChannelLinksPatch = rawResourcePatch(
    name = "Fix channel links",
    description = "Opens links to channels whose name has the same character four times in a row." + OTA_UPDATES_OFF,
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickHermesPatch)
    execute {
        // CreateRegExp result:u8, pattern:u32 (a string), flags:u32 (a string), compiled:u32 (its bytecode's index).
        fun HermesInstruction.creates(pattern: Int) = opcode == HermesOp.CREATE_REG_EXP && u32(2) == pattern
        val matcher = kickHermes.functionUsing("channel link check", reads = listOf("nonChannelRoutes"))
        val rule = kickHermes.stringId(NAME_RULE)
        val check = kickHermes.instructions(matcher).singleOrNull { it.creates(rule) }
            ?: fail("no longer test the name with one rule")

        val characters = kickHermes.stringId(NAME_CHARACTERS)
        val bytes = (0..3).joinToString(" ") { "%02x".format((characters ushr (8 * it)) and 255) }
        val donors = kickHermes.functionsWith("%02x ?? %s".format(HermesOp.CREATE_REG_EXP, bytes)).map { (function, at) ->
            kickHermes.instructions(function).singleOrNull { it.offset == at && it.creates(characters) }
                ?: fail("found the wider rule outside an instruction")
        }
        // The same source and flags are compiled once, so every use has the same operands.
        val operands = donors.map { it.bytes.drop(2) }.distinct().singleOrNull() ?: fail("have no single wider rule")
        if (donors.any { it.u32(6) != check.u32(6) }) fail("test the name with other flags than the wider rule")
        kickHermes.replaceInstruction(matcher, KEY, check, check.bytes.copyOf(2) + operands)

        kickSettings.add(SwitchSetting(KEY, "Fix channel links",
            "Opens links to channels whose name has the same character four times in a row, like name2222. Kick " +
                "itself doesn't open them.",
            Section.INTERFACE, restart = true))
    }
}
