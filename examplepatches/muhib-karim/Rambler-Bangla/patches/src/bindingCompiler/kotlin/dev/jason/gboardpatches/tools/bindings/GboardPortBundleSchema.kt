package dev.jason.gboardpatches.tools.bindings

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.math.BigDecimal
import java.nio.charset.StandardCharsets
import java.security.MessageDigest

internal fun String.sha256Hex(): String = MessageDigest.getInstance("SHA-256")
    .digest(toByteArray(StandardCharsets.UTF_8))
    .joinToString("") { "%02x".format(it) }

internal fun String.kotlinLiteral(): String = buildString {
    append('"')
    for (ch in this@kotlinLiteral) {
        append(
            when (ch) {
                '\\' -> "\\\\"
                '"' -> "\\\""
                '$' -> "\\$"
                '\n' -> "\\n"
                '\r' -> "\\r"
                '\t' -> "\\t"
                else -> ch
            },
        )
    }
    append('"')
}

internal inline fun parseJsonObj(text: String, onError: (RuntimeException) -> Nothing): JsonObject =
    try { JsonParser.parseString(text).asJsonObject } catch (e: RuntimeException) { onError(e) }

internal object GboardPortBundleSchema {
    private const val RESOURCE = "/gboard/gboard-port-bundle.schema.json"
    private val schema: JsonObject by lazy {
        val stream = checkNotNull(GboardPortBundleSchema::class.java.getResourceAsStream(RESOURCE)) {
            "Missing PortBundle schema resource $RESOURCE"
        }
        stream.bufferedReader(Charsets.UTF_8).use { JsonParser.parseReader(it).asJsonObject }
    }

    fun validate(value: JsonObject) {
        val errors = mutableListOf<String>()
        validateNode(value, schema, "$", errors)
        require(errors.isEmpty()) { errors.joinToString("; ") }
    }

    private fun validateNode(v: JsonElement, node: JsonObject, path: String, errors: MutableList<String>) {
        node.get("\$ref")?.asString?.let { validateNode(v, resolve(it), path, errors); return }
        node.get("type")?.asString?.let { expected ->
            if (!hasType(v, expected)) { errors += "$path must be $expected"; return }
        }
        node.get("const")?.let { if (v != it) errors += "$path must equal $it" }
        node.getAsJsonArray("enum")?.let { choices ->
            if (choices.none { it == v }) errors += "$path is not an allowed value"
        }
        if (v.isJsonObject) {
            val obj = v.asJsonObject
            val props = node.getAsJsonObject("properties") ?: JsonObject()
            node.getAsJsonArray("required")?.forEach { req ->
                val name = req.asString
                if (!obj.has(name)) errors += "$path is missing required property $name"
            }
            if (node.get("additionalProperties")?.let { it.isJsonPrimitive && !it.asBoolean } == true) {
                (obj.keySet() - props.keySet()).sorted().forEach { errors += "$path has unknown property $it" }
            }
            props.entrySet().forEach { (name, propSchema) ->
                obj.get(name)?.let { validateNode(it, propSchema.asJsonObject, "$path.$name", errors) }
            }
        }
        if (v.isJsonArray) {
            val arr = v.asJsonArray
            node.get("minItems")?.asInt?.let { if (arr.size() < it) errors += "$path must contain at least $it item(s)" }
            node.get("maxItems")?.asInt?.let { if (arr.size() > it) errors += "$path must contain at most $it item(s)" }
            if (node.get("uniqueItems")?.asBoolean == true && arr.toSet().size != arr.size()) {
                errors += "$path must contain unique items"
            }
            node.getAsJsonObject("items")?.let { itemSchema ->
                arr.forEachIndexed { idx, item -> validateNode(item, itemSchema, "$path[$idx]", errors) }
            }
        }
        if (v.isJsonPrimitive && v.asJsonPrimitive.isString) {
            val s = v.asString
            node.get("minLength")?.asInt?.let { if (s.length < it) errors += "$path must contain at least $it character(s)" }
            node.get("pattern")?.asString?.let { if (!Regex(it).containsMatchIn(s)) errors += "$path does not match $it" }
        }
        if (v.isJsonPrimitive && v.asJsonPrimitive.isNumber) {
            node.get("minimum")?.asBigDecimal?.let { if (v.asBigDecimal < it) errors += "$path must be at least $it" }
        }
    }

    private fun hasType(v: JsonElement, expected: String): Boolean = when (expected) {
        "object" -> v.isJsonObject
        "array" -> v.isJsonArray
        "string" -> v.isJsonPrimitive && v.asJsonPrimitive.isString
        "integer" -> v.isJsonPrimitive && v.asJsonPrimitive.isNumber && v.asBigDecimal.isInteger()
        "number" -> v.isJsonPrimitive && v.asJsonPrimitive.isNumber
        "boolean" -> v.isJsonPrimitive && v.asJsonPrimitive.isBoolean
        "null" -> v.isJsonNull
        else -> error("Unsupported JSON Schema type $expected")
    }

    private fun resolve(ref: String): JsonObject {
        require(ref.startsWith("#/")) { "Only local schema references are supported: $ref" }
        return ref.removePrefix("#/").split('/').fold(schema) { cur, tok ->
            cur.getAsJsonObject(tok.replace("~1", "/").replace("~0", "~"))
                ?: error("Unresolvable schema reference $ref")
        }
    }

    private fun BigDecimal.isInteger(): Boolean = stripTrailingZeros().scale() <= 0
}
