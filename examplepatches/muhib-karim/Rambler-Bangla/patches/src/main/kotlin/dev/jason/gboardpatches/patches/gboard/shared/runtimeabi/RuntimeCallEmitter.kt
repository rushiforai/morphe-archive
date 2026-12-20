package dev.jason.gboardpatches.patches.gboard.shared.runtimeabi

internal object RuntimeCallEmitter {
    fun invoke(call: RuntimeCallId, registers: String): String = invoke(RuntimeAbiCatalog.abi(call), registers)

    fun invoke(abi: RuntimeAbi, registers: String): String {
        val words = parseRegisterWords(registers)
        val widths = buildList { if (!abi.isStatic) add(1); abi.parameters.forEach { add(if (it == "J" || it == "D") 2 else 1) } }
        require(words.size == widths.sum()) { "${abi.reference} requires ${widths.sum()} register words, but '$registers' supplies ${words.size}" }
        var wordIdx = 0
        widths.forEach { w ->
            require(!(w == 2 && !words[wordIdx].isBefore(words[wordIdx + 1]))) { "Wide argument in ${abi.reference} must use contiguous register words" }
            wordIdx += w
        }
        val (rendered, isRange) = formatInvocation(words, ".." in registers)
        val op = when {
            abi.isStatic && isRange -> "invoke-static/range"
            abi.isStatic -> "invoke-static"
            isRange -> "invoke-virtual/range"
            else -> "invoke-virtual"
        }
        return "$op {$rendered}, ${abi.reference}"
    }
}

private fun formatInvocation(words: List<RegisterWord>, forcedRange: Boolean): Pair<String, Boolean> {
    if (forcedRange) return "${words.first().source} .. ${words.last().source}" to true
    if (words.size <= 5 && words.all { it.index == null || it.index <= 15 }) return words.joinToString(", ") { it.source } to false
    require(words.isNotEmpty() && words.all { it.index != null } && words.zipWithNext().all { (a, b) -> a.isBefore(b) }) {
        "Register expression '${words.joinToString(", ") { it.source }}' does not fit invoke-35c and cannot be encoded as a contiguous range"
    }
    return "${words.first().source} .. ${words.last().source}" to true
}

private fun parseRegisterWords(source: String): List<RegisterWord> {
    if (source.isBlank()) return emptyList()
    if (".." !in source) return source.split(',').map { RegisterWord.parse(it.trim()) }
    val match = RANGE_PATTERN.matchEntire(source.trim()) ?: throw IllegalArgumentException("Malformed register range: '$source'")
    val start = RegisterWord.numeric(match.groupValues[1])
    val end = RegisterWord.numeric(match.groupValues[2])
    require(start.prefix == end.prefix && start.index!! <= end.index!!) { "Register range must be ascending within one register family: '$source'" }
    return (start.index..end.index).map { RegisterWord("${start.prefix}$it", start.prefix, it) }
}

private data class RegisterWord(val source: String, val prefix: Char?, val index: Int?) {
    fun isBefore(other: RegisterWord): Boolean = prefix != null && prefix == other.prefix && index != null && other.index == index + 1

    companion object {
        fun parse(source: String): RegisterWord {
            NUMERIC_REGISTER.matchEntire(source)?.let { return RegisterWord(source, it.groupValues[1].single(), it.groupValues[2].toInt()) }
            require(SYMBOLIC_REGISTER.matches(source)) { "Malformed register word: '$source'" }
            return RegisterWord(source, null, null)
        }
        fun numeric(source: String): RegisterWord = parse(source).also { require(it.index != null) { "Register ranges require concrete registers: '$source'" } }
    }
}

private val NUMERIC_REGISTER = Regex("([vp])(\\d+)")
private val SYMBOLIC_REGISTER = Regex("(?:%s|[vp][A-Za-z0-9_]+)")
private val RANGE_PATTERN = Regex("([vp]\\d+)\\s*\\.\\.\\s*([vp]\\d+)")
