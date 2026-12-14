package io.github.jordanwoodson.patches.twitch.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import io.github.jordanwoodson.patches.shared.compose.AppCode
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.shared.freeRegister as sharedFreeRegister
import io.github.jordanwoodson.patches.shared.isFreeRegister as sharedIsFreeRegister
import io.github.jordanwoodson.patches.shared.localCount as sharedLocalCount
import io.github.jordanwoodson.patches.shared.lowParameters as sharedLowParameters
import io.github.jordanwoodson.patches.shared.neverDereferenced as sharedNeverDereferenced
import io.github.jordanwoodson.patches.shared.requireFreeRegister as sharedRequireFreeRegister
import io.github.jordanwoodson.patches.shared.requireKept as sharedRequireKept
import io.github.jordanwoodson.patches.shared.requireNoBranchTo as sharedRequireNoBranchTo

/*
 * Twitch's side of patches/shared/RegisterFlow.kt: the register checks for code inserted into Twitch's
 * methods, under the names the Twitch patches import and with Twitch's name in their errors. See that file
 * for what each one proves.
 */

/** Twitch, for the shared checks' error messages. */
internal val TWITCH_CODE = AppCode(COMPATIBILITY_TWITCH)

/** The shared class under the name it had here. */
internal typealias LowParameters = io.github.jordanwoodson.patches.shared.LowParameters

internal fun MutableMethod.lowParameters(vararg indexes: Int, firstLocal: Int): LowParameters =
    sharedLowParameters(TWITCH_CODE, *indexes, firstLocal = firstLocal)

/** Fails if a branch, switch or try block jumps to [index]: code inserted there would be skipped. */
internal fun MutableMethod.requireNotBranchTarget(index: Int, what: String) = sharedRequireNoBranchTo(TWITCH_CODE, index, what)

internal fun MutableMethod.isFreeRegister(index: Int, register: Int): Boolean = sharedIsFreeRegister(index, register)

internal fun MutableMethod.neverDereferenced(register: Int, dereference: (Instruction) -> Boolean): Boolean =
    sharedNeverDereferenced(register, dereference)

internal fun MutableMethod.requireFreeRegister(index: Int, register: Int, what: String) =
    sharedRequireFreeRegister(TWITCH_CODE, index, register, what)

/** The number of local registers: the first parameter register, or every register without parameters. */
internal fun MutableMethod.localCount(): Int = sharedLocalCount()

/** A local register below v16 that is dead at [index] and not in [exclude]. */
internal fun MutableMethod.freeRegister(index: Int, exclude: Collection<Int>, what: String): Int =
    sharedFreeRegister(TWITCH_CODE, index, exclude, what)

internal fun MutableMethod.requireKept(from: Int, to: Int, register: Int, what: String) =
    sharedRequireKept(TWITCH_CODE, from, to, register, what)
