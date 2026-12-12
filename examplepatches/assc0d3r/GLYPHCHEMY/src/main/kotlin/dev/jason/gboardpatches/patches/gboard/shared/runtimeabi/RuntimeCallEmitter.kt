package dev.jason.gboardpatches.patches.gboard.shared.runtimeabi

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags

internal object RuntimeCallEmitter {
    fun invoke(call: RuntimeCallId, registers: String): String =
        invoke(RuntimeAbiCatalog.abi(call), registers)

    /**
     * Emits an invoke for [registers] with `p` registers resolved against [method].
     *
     * A symbolic `p0` has no register number on its own, so without the method it is assumed to fit
     * the 4-bit fields of `invoke-*` (v0..v15). In a method with many registers, such as
     * `Lpki;->onStartInputView` where `p0` is `v21`, the assembler then rejects the snippet with
     * "Invalid register: v21". Passing the method lets the emitter choose the range form instead.
     */
    fun invoke(call: RuntimeCallId, registers: String, method: MutableMethod): String =
        invoke(RuntimeAbiCatalog.abi(call), registers, method)

    fun invoke(abi: RuntimeAbi, registers: String): String =
        invoke(abi, RegisterExpression.parse(registers))

    fun invoke(abi: RuntimeAbi, registers: String, method: MutableMethod): String =
        invoke(abi, RegisterExpression.parse(registers, method.pRegisterBase()))

    private fun invoke(abi: RuntimeAbi, expression: RegisterExpression): String {
        val expectedWidths = buildList {
            if (!abi.isStatic) add(1)
            abi.parameters.forEach { type -> add(if (type == "J" || type == "D") 2 else 1) }
        }
        require(expression.words.size == expectedWidths.sum()) {
            "${abi.reference} requires ${expectedWidths.sum()} register words, " +
                "but '${expression.words.joinToString(", ") { it.source }}' supplies " +
                expression.words.size
        }
        expression.requireContiguousWideArguments(expectedWidths, abi)

        val rendered = expression.forInvocation()
        val opcode = when {
            abi.isStatic && rendered.isRange -> "invoke-static/range"
            abi.isStatic -> "invoke-static"
            rendered.isRange -> "invoke-virtual/range"
            else -> "invoke-virtual"
        }
        return "$opcode {${rendered.registers}}, ${abi.reference}"
    }
}

private sealed interface RegisterExpression {
    val words: List<RegisterWord>

    fun forInvocation(): RenderedRegisters

    fun requireContiguousWideArguments(widths: List<Int>, abi: RuntimeAbi) {
        var wordIndex = 0
        widths.forEach { width ->
            if (width == 2 && !words[wordIndex].isImmediatelyBefore(words[wordIndex + 1])) {
                throw IllegalArgumentException(
                    "Wide argument in ${abi.reference} must use contiguous register words"
                )
            }
            wordIndex += width
        }
    }

    data class Direct(override val words: List<RegisterWord>) : RegisterExpression {
        override fun forInvocation(): RenderedRegisters {
            val fits35c = words.size <= MAX_35C_WORDS && words.all { word ->
                word.index == null || word.index <= MAX_35C_REGISTER
            }
            if (fits35c) {
                return RenderedRegisters(words.joinToString(", ") { word -> word.source }, false)
            }
            require(words.isNumericContiguous()) {
                "Register expression '${words.joinToString(", ") { it.source }}' " +
                    "does not fit invoke-35c and cannot be encoded as a contiguous range"
            }
            return RenderedRegisters("${words.first().source} .. ${words.last().source}", true)
        }
    }

    data class Range(override val words: List<RegisterWord>) : RegisterExpression {
        override fun forInvocation(): RenderedRegisters =
            RenderedRegisters("${words.first().source} .. ${words.last().source}", true)
    }

    companion object {
        fun parse(source: String, pRegisterBase: Int? = null): RegisterExpression {
            if (source.isBlank()) return Direct(emptyList())
            if (".." in source) {
                val match = RANGE_PATTERN.matchEntire(source.trim())
                    ?: throw IllegalArgumentException("Malformed register range: '$source'")
                val start = RegisterWord.numeric(match.groupValues[1])
                val end = RegisterWord.numeric(match.groupValues[2])
                require(start.prefix == end.prefix && start.index!! <= end.index!!) {
                    "Register range must be ascending within one register family: '$source'"
                }
                return Range(
                    (start.index..end.index).map { index ->
                        RegisterWord("${start.prefix}$index", start.prefix, index)
                            .resolve(pRegisterBase)
                    }
                )
            }
            return Direct(
                source.split(',').map { token ->
                    RegisterWord.parse(token.trim()).resolve(pRegisterBase)
                }
            )
        }
    }
}

/**
 * The register number of `p0` in this method: the register count minus the words taken by the
 * implicit `this` and the parameters.
 */
private fun MutableMethod.pRegisterBase(): Int {
    val parameterWords = parameters.sumOf { type ->
        when (type.toString()) {
            "J", "D" -> 2
            else -> 1
        }
    }
    val registers = implementation?.registerCount
        ?: error("No instructions in $definingClass->$name")
    val base = registers - parameterWords -
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    check(base >= 0) { "Register base underflow in $definingClass->$name" }
    return base
}

private data class RegisterWord(
    val source: String,
    val prefix: Char?,
    val index: Int?,
) {
    fun isImmediatelyBefore(other: RegisterWord): Boolean =
        prefix != null && prefix == other.prefix && index != null && other.index == index + 1

    /** Turns `pN` into the concrete `v` register it aliases, when the base is known. */
    fun resolve(pRegisterBase: Int?): RegisterWord {
        if (pRegisterBase == null || prefix != 'p' || index == null) return this
        return RegisterWord("v${pRegisterBase + index}", 'v', pRegisterBase + index)
    }

    companion object {
        fun parse(source: String): RegisterWord {
            NUMERIC_REGISTER.matchEntire(source)?.let { match ->
                return RegisterWord(source, match.groupValues[1].single(), match.groupValues[2].toInt())
            }
            require(SYMBOLIC_REGISTER.matches(source)) { "Malformed register word: '$source'" }
            return RegisterWord(source, null, null)
        }

        fun numeric(source: String): RegisterWord = parse(source).also { word ->
            require(word.index != null) { "Register ranges require concrete registers: '$source'" }
        }
    }
}

private data class RenderedRegisters(val registers: String, val isRange: Boolean)

private fun List<RegisterWord>.isNumericContiguous(): Boolean =
    isNotEmpty() && all { word -> word.index != null } &&
        zipWithNext().all { (left, right) -> left.isImmediatelyBefore(right) }

private const val MAX_35C_WORDS = 5
private const val MAX_35C_REGISTER = 15
private val NUMERIC_REGISTER = Regex("([vp])(\\d+)")
private val SYMBOLIC_REGISTER = Regex("(?:%s|[vp][A-Za-z0-9_]+)")
private val RANGE_PATTERN = Regex("([vp]\\d+)\\s*\\.\\.\\s*([vp]\\d+)")
