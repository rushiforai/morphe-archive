package dev.rea.morphe.patches.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class JsonSpecTest {
    @Test
    fun `parses nested objects and arrays with escaped strings`() {
        val root = parse(
            """
            {
                "nested": {
                    "values": [{"text": "\"\\\/\b\f\n\r\t\u00E9\uD83D\uDE00"}]
                }
            }
            """.trimIndent(),
        )
        val nested = root.requireObject("nested", SPEC_NAME)
        val values = nested.requireArray("values", SPEC_NAME)
        val item = values.single().requireObject("values[0]")

        assertEquals("\"\\/\b\u000C\n\r\t\u00E9\uD83D\uDE00", item.requireString("text", SPEC_NAME))
    }

    @Test
    fun `reads signed integers and longs without coercion or overflow`() {
        val root = parse(
            """{"int":-2147483648,"long":9223372036854775807,"overflow":9223372036854775808,"string":"42"}""",
        )

        assertEquals(-2147483648, root.requireInt("int", SPEC_NAME))
        assertEquals(9223372036854775807L, root.requireLong("long", SPEC_NAME))
        assertThrows(IllegalArgumentException::class.java) { root.requireInt("long", SPEC_NAME) }
        assertThrows(IllegalArgumentException::class.java) { root.requireLong("overflow", SPEC_NAME) }
        assertThrows(IllegalArgumentException::class.java) { root.requireInt("string", SPEC_NAME) }
    }

    @Test
    fun `keeps booleans and explicit null distinct from strings numbers and missing fields`() {
        val root = parse("""{"values":[true,false],"nil":null}""")
        val values = root.requireArray("values", SPEC_NAME).map { it.requirePrimitive("boolean") }

        assertEquals(listOf("true", "false"), values.map { it.asString })
        values.forEach {
            assertFalse(it.isString)
            assertFalse(it.isNumber)
        }
        val nil = root.requireField("nil", SPEC_NAME)
        assertThrows(IllegalArgumentException::class.java) { nil.requirePrimitive("nil") }
        assertThrows(IllegalArgumentException::class.java) { root.requireField("missing", SPEC_NAME) }
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            """{} {}""",
            """{"s":"\q"}""",
            """{"s":"\u12x4"}""",
            """{"n" 1}""",
            """{"n":[1 2]}""",
            """{"s":"unterminated""",
            """{"n":[1""",
            """{"x":null,"\u0078":1}""",
            """{"n":01}""",
        ],
    )
    fun `rejects malformed JSON`(text: String) {
        assertThrows(IllegalArgumentException::class.java) { parse(text) }
    }

    private fun parse(text: String): JsonObject = parseJsonSpecObject(text.byteInputStream(), SPEC_NAME)

    private companion object {
        const val SPEC_NAME = "Test"
    }
}
