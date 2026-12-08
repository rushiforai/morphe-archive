package app.onlynazril.patches.tiktok.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.util.getFreeRegisterProvider
import app.morphe.util.implementationOrPatchException
import app.morphe.util.p0Register
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method

/**
 * Every `return` of the given opcode, highest index first.
 *
 * A caller inserts before each one, and the order is what makes several insertions safe: adding an
 * instruction shifts every index above it, so walking from the top keeps the indices still to be
 * used valid.
 */
internal fun MutableMethod.returnIndexesDescending(patch: String, opcode: Opcode): List<Int> =
    implementationOrPatchException(patch).instructions
        .withIndex()
        .filter { it.value.opcode == opcode }
        .map { it.index }
        .sortedDescending()

/**
 * [count] registers that hold nothing at [index], lowest first, with [exclude] treated as busy.
 *
 * The free-register search is the only thing that knows which locals are live here, so nothing is
 * chosen by number. A frame with too few free registers fails the build with the method named,
 * rather than borrowing one the host still needs.
 */
internal fun MutableMethod.freeRegistersAt(
    patch: String,
    index: Int,
    count: Int,
    vararg exclude: Int,
): List<Int> = try {
    val provider = getFreeRegisterProvider(index, count, *exclude)
    List(count) { provider.getFreeRegister() }
} catch (e: RuntimeException) {
    throw PatchException("$patch: $definingClass->$name has no $count free register(s): ${e.message}")
}

/**
 * Every register the search can prove free at [index], up to [limit].
 *
 * For a caller that has to choose among them rather than take the first ones, such as a `long`
 * whose destination must be an even-aligned pair. Whatever the search cannot prove is left out.
 */
internal fun MutableMethod.freeRegistersUpTo(
    patch: String,
    index: Int,
    limit: Int,
    vararg exclude: Int,
): List<Int> = try {
    val provider = getFreeRegisterProvider(index, limit, *exclude)
    buildList {
        while (provider.hasFreeRegisters()) add(provider.getFreeRegister())
    }
} catch (e: RuntimeException) {
    throw PatchException("$patch: $definingClass->$name has no free register: ${e.message}")
}

/**
 * One free register at [index] that a four-bit invoke can name, or a failed build.
 *
 * `move-result` and a plain `invoke` reach v15 and no further, so a register the search returns
 * above that is not usable here even though it is free.
 */
internal fun MutableMethod.freeFourBitRegisterAt(
    patch: String,
    index: Int,
    vararg exclude: Int,
): Int {
    val register = freeRegistersAt(patch, index, 1, *exclude).single()
    if (register > 15) {
        throw PatchException(
            "$patch: $definingClass->$name has no free register below v16 at index $index.",
        )
    }
    return register
}

/**
 * The register the first declared parameter sits in.
 *
 * `p0Register` is the receiver on an instance method, so the first parameter is one above it;
 * counting `parameterTypes` instead ignores both the receiver and the extra register a `long` or
 * `double` takes, and lands in the wrong place on either kind of method.
 */
internal val Method.firstParameterRegister: Int
    get() = p0Register + if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

/**
 * The register the parameter at [index] sits in, counting a `long` or `double` as two.
 *
 * The parameter list is walked rather than the register numbered by hand, so a wide parameter
 * earlier in the signature shifts this one and nothing has to be rewritten.
 */
internal fun Method.parameterRegister(index: Int): Int {
    require(index in parameterTypes.indices) {
        "$definingClass->$name has no parameter $index"
    }
    var offset = 0
    for (before in parameterTypes.take(index)) {
        offset += if (before == "J" || before == "D") 2 else 1
    }
    return firstParameterRegister + offset
}

/**
 * The smali label of the parameter at [index], `pN` counted in register slots.
 *
 * This is what a fingerprint's match can be written against, so a hook names `p2` because it is the
 * second declared parameter rather than because it happened to sit there on the build it was
 * written on.
 */
internal fun Method.parameterLabel(index: Int): String = "p${parameterRegister(index) - p0Register}"


