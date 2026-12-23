package io.github.jordanwoodson.patches.twitch.raids

import app.morphe.patcher.patch.PatchException
import io.github.jordanwoodson.patches.twitch.shared.HermesBundle
import io.github.jordanwoodson.patches.twitch.shared.HermesInstruction
import io.github.jordanwoodson.patches.twitch.shared.HermesOp

internal const val STAY_ON_RAID = "stay_on_raid"

// Instructions HermesOp doesn't name, by its numbers.
private const val NOT = 0x13
private const val GET_BY_VAL = 0x5d

/** The places that ask or say whether the viewer left a raid: see [staysUnlessJoined]. */
private const val PLACES = 10

/**
 * The React Native theatre takes a viewer along with every raid they didn't leave: `raidsLeft`, a stored map, has the
 * raids they left, and whoever isn't in it counts as joined. The edits turn its meaning around: while the switch is
 * on the map has the raids the viewer joined, so without a tap on Join they stay.
 *
 * Every place that uses the map tests one entry (`raidsLeft[raidID]`) or, in the two functions that write it, the
 * argument that says left or not. Each test is reversed: `Not` becomes `Mov` and a jump on true one on false. That
 * covers the prompt in chat with its Join, Leave and automatic join (useRaidParticipation), the sheet a raid's chat
 * line opens (RaidViewerSheet), the end of the announcement (RaidHighlightService) and the jump itself (useRaidCarry).
 *
 * The end of the announcement asks this before it looks at who started the raid, so a streamer who raids from their
 * own channel page stays there too.
 */
internal fun HermesBundle.staysUnlessJoined() {
    val uses = functionsWith("45 ?? ?? ?? ${id16("raidsLeft")}").mapNotNull { (function, at) ->
        val code = instructions(function)
        val read = code.indexOfFirst { it.offset == at }
        if (read < 0) fail("raidsLeft read in ${function.label}")
        // The storage module's accessor only returns the map's definition.
        if (code[read + 1].op == HermesOp.RET) null else function to code.drop(read + 1)
    }
    if (uses.size != PLACES) fail("expected $PLACES uses of raidsLeft, found ${uses.size}")
    for ((function, code) in uses) {
        val lookup = code.indexOfFirst { it.op == GET_BY_VAL }
        val test = if (lookup >= 0) {
            val entry = code[lookup].u8(1)
            // Until something else is written to the entry's register. Every instruction here but a jump names the
            // register it writes first.
            val live = code.drop(lookup + 1).takeWhile { it.op >= HermesOp.JMP || it.u8(1) != entry }
            live.firstOrNull { it.testsTrue(entry) } ?: live.firstOrNull { it.op == NOT && it.u8(2) == entry }
        } else {
            // setLeft(left): the first thing it does with its argument is to test it.
            val argument = code.indexOfFirst { it.op == HermesOp.LOAD_PARAM && it.u8(2) == 1 }
            if (argument < 0) fail("raidsLeft writer ${function.label}")
            code[argument + 1].takeIf { it.testsTrue(code[argument].u8(1)) }
        } ?: fail("test of raidsLeft in ${function.label}")
        val reversed = test.bytes.copyOf()
        reversed[0] = format.opcode(if (test.op == NOT) HermesOp.MOV else test.op + (HermesOp.JMP_FALSE - HermesOp.JMP_TRUE)).toByte()
        replaceInstruction(function, STAY_ON_RAID, test, reversed, defaultEnabled = false)
    }
}

/** Whether this jumps when [register] is true; the long form has a four byte distance before the register. */
private fun HermesInstruction.testsTrue(register: Int) =
    (op == HermesOp.JMP_TRUE || op == HermesOp.JMP_TRUE_LONG) && u8(bytes.size - 1) == register

private fun fail(what: String): Nothing = throw PatchException("Twitch raids: $what")
