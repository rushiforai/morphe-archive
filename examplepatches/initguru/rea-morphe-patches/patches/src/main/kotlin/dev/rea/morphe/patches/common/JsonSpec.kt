package dev.rea.morphe.patches.common

import java.io.InputStream
import java.io.InputStreamReader
import java.nio.charset.CharacterCodingException

internal sealed class JsonElement

internal class JsonObject(private val fields: Map<String, JsonElement>) : JsonElement() {
    val keys: Set<String> get() = fields.keys
    operator fun get(name: String): JsonElement? = fields[name]
    fun has(name: String): Boolean = name in fields
}

internal class JsonArray(elements: List<JsonElement>) : JsonElement(), List<JsonElement> by elements

internal class JsonPrimitive(val asString: String, private val kind: Kind) : JsonElement() {
    enum class Kind { STRING, NUMBER, BOOLEAN }

    val isString: Boolean get() = kind == Kind.STRING
    val isNumber: Boolean get() = kind == Kind.NUMBER
}

internal object JsonNull : JsonElement()

internal fun parseJsonSpecObject(stream: InputStream, specName: String): JsonObject {
    val text = try {
        InputStreamReader(stream, Charsets.UTF_8.newDecoder()).buffered().use { it.readText() }
    } catch (error: CharacterCodingException) {
        throw IllegalArgumentException("$specName spec must be valid UTF-8", error)
    }
    val root = JsonSpecParser(text, specName).parse()
    return root as? JsonObject
        ?: throw IllegalArgumentException("$specName spec root must be a JSON object")
}

internal fun JsonObject.requireObject(name: String, specName: String): JsonObject {
    val element = requireField(name, specName)
    return element as? JsonObject
        ?: throw IllegalArgumentException("$specName spec field \"$name\" must be an object")
}

internal fun JsonObject.requireArray(name: String, specName: String): JsonArray {
    val element = requireField(name, specName)
    return element as? JsonArray
        ?: throw IllegalArgumentException("$specName spec field \"$name\" must be an array")
}

internal fun JsonObject.requireString(name: String, specName: String): String {
    val element = requireField(name, specName)
    return element.requireString(name)
}

internal fun JsonObject.requireInt(name: String, specName: String): Int {
    val primitive = requireField(name, specName).requirePrimitive(name)
    require(primitive.isNumber) { "$specName spec field \"$name\" must be an integer" }
    return primitive.asString.toIntOrNull()
        ?: throw IllegalArgumentException("$specName spec field \"$name\" must be an integer")
}

internal fun JsonObject.requireLong(name: String, specName: String): Long {
    val primitive = requireField(name, specName).requirePrimitive(name)
    require(primitive.isNumber) { "$specName spec field \"$name\" must be an integer" }
    return primitive.asString.toLongOrNull()
        ?: throw IllegalArgumentException("$specName spec field \"$name\" must be an integer")
}

internal fun JsonObject.requireStringSet(name: String, specName: String): Set<String> {
    val values = requireStringList(name, specName)
    val uniqueValues = values.toSet()
    require(values.size == uniqueValues.size) { "$specName spec field \"$name\" contains duplicates" }
    return uniqueValues
}

internal fun JsonObject.requireStringList(name: String, specName: String): List<String> =
    requireArray(name, specName).mapIndexed { index, element ->
        element.requireString("$name[$index]")
    }

internal fun JsonObject.requireField(name: String, specName: String): JsonElement =
    get(name) ?: throw IllegalArgumentException("$specName spec is missing field \"$name\"")

internal fun JsonElement.requireObject(label: String): JsonObject {
    return this as? JsonObject ?: throw IllegalArgumentException("$label must be an object")
}

internal fun JsonElement.requireString(label: String): String {
    val primitive = requirePrimitive(label)
    require(primitive.isString) { "$label must be a string" }
    return primitive.asString
}

internal fun JsonElement.requireInt(label: String): Int {
    val primitive = requirePrimitive(label)
    require(primitive.isNumber) { "$label must be an integer" }
    return primitive.asString.toIntOrNull()
        ?: throw IllegalArgumentException("$label must be an integer")
}

internal fun JsonElement.requirePrimitive(label: String): JsonPrimitive {
    return this as? JsonPrimitive ?: throw IllegalArgumentException("$label must be a JSON primitive")
}

// Bound recursion so malformed or excessively nested input cannot exhaust the stack.
private const val MAX_JSON_NESTING_DEPTH = 256

private class JsonSpecParser(private val text: String, private val specName: String) {
    private var offset = 0

    fun parse(): JsonElement {
        val root = parseValue(0)
        skipWhitespace()
        if (offset != text.length) fail("unexpected content after the root value")
        return root
    }

    private fun parseValue(depth: Int): JsonElement {
        skipWhitespace()
        val next = peek() ?: fail("expected a JSON value")
        if ((next == '{' || next == '[') && depth >= MAX_JSON_NESTING_DEPTH) {
            fail("nesting exceeds $MAX_JSON_NESTING_DEPTH levels")
        }
        return when (next) {
            '{' -> parseObject(depth + 1)
            '[' -> parseArray(depth + 1)
            '"' -> JsonPrimitive(parseString(), JsonPrimitive.Kind.STRING)
            '-', in '0'..'9' -> parseNumber()
            't' -> parseLiteral("true", JsonPrimitive("true", JsonPrimitive.Kind.BOOLEAN))
            'f' -> parseLiteral("false", JsonPrimitive("false", JsonPrimitive.Kind.BOOLEAN))
            'n' -> parseLiteral("null", JsonNull)
            else -> fail("expected a JSON value")
        }
    }

    private fun parseObject(depth: Int): JsonObject {
        expect('{')
        val fields = mutableMapOf<String, JsonElement>()
        skipWhitespace()
        if (!consume('}')) {
            do {
                skipWhitespace()
                val name = parseString()
                if (name in fields) fail("duplicate object key \"$name\"")
                skipWhitespace()
                expect(':')
                fields[name] = parseValue(depth)
                skipWhitespace()
            } while (consume(','))
            expect('}')
        }
        return JsonObject(fields)
    }

    private fun parseArray(depth: Int): JsonArray {
        expect('[')
        val elements = mutableListOf<JsonElement>()
        skipWhitespace()
        if (!consume(']')) {
            do {
                elements.add(parseValue(depth))
                skipWhitespace()
            } while (consume(','))
            expect(']')
        }
        return JsonArray(elements)
    }

    private fun parseString(): String {
        expect('"')
        val result = StringBuilder()
        while (offset < text.length) {
            when (val char = text[offset++]) {
                '"' -> return result.toString()
                '\\' -> result.append(parseEscape())
                in '\u0000'..'\u001F' -> fail("unescaped control character in string")
                else -> result.append(char)
            }
        }
        fail("unterminated string")
    }

    private fun parseEscape(): Char {
        val escape = peek() ?: fail("unterminated escape")
        offset++
        return when (escape) {
            '"', '\\', '/' -> escape
            'b' -> '\b'
            'f' -> '\u000C'
            'n' -> '\n'
            'r' -> '\r'
            't' -> '\t'
            'u' -> {
                var codeUnit = 0
                repeat(4) {
                    val digit = when (val hex = peek() ?: fail("incomplete Unicode escape")) {
                        in '0'..'9' -> hex - '0'
                        in 'a'..'f' -> hex - 'a' + 10
                        in 'A'..'F' -> hex - 'A' + 10
                        else -> fail("invalid Unicode escape")
                    }
                    offset++
                    codeUnit = codeUnit * 16 + digit
                }
                codeUnit.toChar()
            }
            else -> fail("invalid string escape")
        }
    }

    private fun parseNumber(): JsonPrimitive {
        val start = offset
        consume('-')
        if (!consume('0')) {
            val first = peek()
            if (first == null || first !in '1'..'9') fail("expected an integer")
            do {
                offset++
            } while (offset < text.length && text[offset] in '0'..'9')
        }
        return JsonPrimitive(text.substring(start, offset), JsonPrimitive.Kind.NUMBER)
    }

    private fun parseLiteral(literal: String, value: JsonElement): JsonElement {
        if (!text.startsWith(literal, offset)) fail("expected '$literal'")
        offset += literal.length
        return value
    }

    private fun skipWhitespace() {
        while (true) {
            when (peek()) {
                ' ', '\t', '\n', '\r' -> offset++
                else -> return
            }
        }
    }

    private fun expect(char: Char) {
        if (!consume(char)) fail("expected '$char'")
    }

    private fun consume(char: Char): Boolean {
        if (peek() != char) return false
        offset++
        return true
    }

    private fun peek(): Char? = text.getOrNull(offset)

    private fun fail(message: String): Nothing =
        throw IllegalArgumentException("$specName spec at character ${offset + 1}: $message")
}
