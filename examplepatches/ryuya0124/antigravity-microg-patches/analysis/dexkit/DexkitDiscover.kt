import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.luckypray.dexkit.DexKitBridge
import org.luckypray.dexkit.query.FindMethod
import org.luckypray.dexkit.query.enums.StringMatchType
import org.luckypray.dexkit.query.matchers.MethodMatcher
import org.luckypray.dexkit.result.MethodData
import java.io.File

// バージョン間で差分を比較できるよう、参照先の重複を除いて順序を揃える。
private fun List<String>.descriptors() = JsonArray(distinct().sorted().map(::JsonPrimitive))

private fun MethodData.candidate() = buildJsonObject {
    put("descriptor", descriptor)
    put("fields", usingFields.map { "${it.usingType}:${it.field.descriptor}" }.descriptors())
    put("invokes", invokes.map { it.descriptor }.descriptors())
    put("callers", callers.map { it.descriptor }.descriptors())
}

private fun discover(bridge: DexKitBridge, rules: File) = buildJsonObject {
    rules.readLines().forEachIndexed { index, line ->
        if (line.isBlank() || line.startsWith('#')) return@forEachIndexed
        // 完全一致の比較に必要な空白もあるため、列の前後を切り詰めない。
        val columns = line.split('\t')
        val location = "${rules.name}:${index + 1}"
        require(columns.size == 4 && columns.none { it.isBlank() }) { "$location タブ区切りの4列が必要です" }
        val (id, returnType, parameterCount, strings) = columns
        val literals = strings.split('|')
        require(literals.none { it.isEmpty() }) { "$location 空の検索文字列があります" }
        val matcher = MethodMatcher.create().usingStrings(literals, StringMatchType.Equals)
        if (returnType != "*") matcher.returnType(returnType)
        if (parameterCount != "*") {
            val count = parameterCount.toIntOrNull()
            require(count != null && count >= 0) { "$location 引数数が不正です" }
            matcher.paramCount(count)
        }
        val methods = bridge.findMethod(FindMethod.create().matcher(matcher))
        val status = when (methods.size) {
            0 -> "missing"
            1 -> "unique_candidate"
            else -> "ambiguous"
        }
        val result = buildJsonObject {
            put("status", status)
            put("count", methods.size)
            put("candidates", JsonArray(methods.sortedBy { it.descriptor }.map { it.candidate() }))
        }
        require(put(id, result) == null) { "$location ID が重複しています ($id)" }
    }
}

fun main(args: Array<String>) {
    require(args.size == 4) { "引数には APK、ルール TSV、出力 JSON、ネイティブライブラリを指定してください" }
    val (apk, rules, output, nativeLibrary) = args.map { File(it).canonicalFile }
    System.load(nativeLibrary.path)
    val report = DexKitBridge.create(apk.path).use { bridge ->
        buildJsonObject {
            put("discoveryOnly", true)
            put("rules", discover(bridge, rules))
        }
    }
    output.writeText("$report\n")
}
