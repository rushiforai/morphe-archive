package app.template.patches.pixelstudio.phenotype

import app.morphe.patcher.patch.PatchException

internal fun parseFlagOverrides(forceTrue: String?, forceFalse: String?): LinkedHashMap<String, Boolean> {
    fun ids(value: String?) = value.orEmpty()
        .split(',')
        .map(String::trim)
        .filter(String::isNotEmpty)

    val trueIds = ids(forceTrue)
    val falseIds = ids(forceFalse)
    val allIds = trueIds + falseIds
    val invalid = allIds.filterNot { it.matches(Regex("\\d+")) }
    if (invalid.isNotEmpty()) {
        throw PatchException("Phenotype overrides: non-numeric flag IDs: ${invalid.joinToString()}")
    }
    val conflicts = trueIds.toSet().intersect(falseIds.toSet())
    if (conflicts.isNotEmpty()) {
        throw PatchException("Phenotype overrides: flags in both true and false lists: ${conflicts.joinToString()}")
    }

    return linkedMapOf<String, Boolean>().apply {
        trueIds.forEach { put(it, true) }
        falseIds.forEach { put(it, false) }
    }
}

internal fun phenotypeOverrideGate(overrides: Map<String, Boolean>): String = buildString {
    overrides.entries.forEachIndexed { index, (flagId, enabled) ->
        appendLine("const-string v0, \"$flagId\"")
        appendLine("invoke-virtual {p2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z")
        appendLine("move-result v0")
        appendLine("if-eqz v0, :morphe_original_$index")
        appendLine("const/4 v0, ${if (enabled) "0x1" else "0x0"}")
        appendLine("invoke-static {v0}, Lnwu;->P(Z)Loqk;")
        appendLine("move-result-object v0")
        appendLine("return-object v0")
        appendLine(":morphe_original_$index")
        appendLine("nop")
    }
}
