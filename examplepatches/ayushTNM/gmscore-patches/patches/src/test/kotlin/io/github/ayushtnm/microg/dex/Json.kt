package io.github.ayushtnm.microg.dex

/** A minimal strict JSON reader for the frozen inventory, used only as a test cross-check. */
internal class Json private constructor(
    private val value: Any?,
) {
    fun getString(key: String): String = (value as Map<*, *>)[key] as String

    fun getInt(key: String): Int = ((value as Map<*, *>)[key] as Long).toInt()

    fun getJSONArray(key: String): Json = Json((value as Map<*, *>)[key] as List<*>)

    fun getJSONObject(index: Int): Json = Json((value as List<*>)[index])

    fun length(): Int = (value as List<*>).size

    companion object {
        fun parse(text: String): Json {
            val reader = Reader(text)
            val value = reader.value()
            reader.space()
            check(reader.at == text.length) { "Trailing data" }
            return Json(value)
        }
    }

    private class Reader(
        val text: String,
    ) {
        var at = 0

        fun space() {
            while (at < text.length && text[at] in " \n\r\t") at++
        }

        fun value(): Any? {
            space()
            return when (text[at]) {
                '{' -> {
                    at++
                    val map = LinkedHashMap<String, Any?>()
                    space()
                    if (text[at] == '}') {
                        at++
                    } else {
                        while (true) {
                            space()
                            val key = string()
                            space()
                            check(text[at++] == ':')
                            check(map.put(key, value()) == null) { "Duplicate key $key" }
                            space()
                            if (text[at++] == '}') break
                        }
                    }
                    map
                }
                '[' -> {
                    at++
                    val list = ArrayList<Any?>()
                    space()
                    if (text[at] == ']') {
                        at++
                    } else {
                        while (true) {
                            list += value()
                            space()
                            if (text[at++] == ']') break
                        }
                    }
                    list
                }
                '"' -> string()
                else -> {
                    val start = at
                    while (at < text.length && (text[at] == '-' || text[at].isDigit())) at++
                    text.substring(start, at).toLong()
                }
            }
        }

        fun string(): String {
            check(text[at++] == '"')
            val out = StringBuilder()
            while (true) {
                val char = text[at++]
                when (char) {
                    '"' -> return out.toString()
                    '\\' -> {
                        when (val escaped = text[at++]) {
                            'u' -> {
                                out.append(text.substring(at, at + 4).toInt(16).toChar())
                                at += 4
                            }
                            'n' -> out.append('\n')
                            't' -> out.append('\t')
                            'r' -> out.append('\r')
                            'b' -> out.append('\b')
                            'f' -> out.append('\u000c')
                            else -> out.append(escaped)
                        }
                    }
                    else -> out.append(char)
                }
            }
        }
    }
}
