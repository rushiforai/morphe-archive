/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.lookup

import app.morphe.PatchContexts
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * A model's Moshi adapter keeps its name, but R8 renames Moshi's reader and writer on every build,
 * so the adapter's erased `toJson` and `fromJson` are found by their shape. Anything but exactly
 * one of each refuses.
 */
class MoshiLookupsTest {
    @Test
    fun `the one erased toJson and fromJson are found whatever the reader and writer are called`() {
        val context = PatchContexts.of(listOf(adapter(
            method("toJson", listOf(WRITER, OBJECT), "V"),
            method("fromJson", listOf(READER), OBJECT),
            // The typed overload Kotlin writes beside the erased one isn't the one callers reach.
            method("fromJson", listOf(READER), MODEL),
            method("toString", emptyList(), "Ljava/lang/String;"),
        )))

        assertEquals(listOf(WRITER, OBJECT), context.moshiWriter("test", ADAPTER).parameterTypes.map { it.toString() })
        val reader = context.moshiReader("test", ADAPTER)
        assertEquals(listOf(READER), reader.parameterTypes.map { it.toString() })
        assertEquals(OBJECT, reader.returnType)
    }

    @Test
    fun `none, two, a Java stand-in or no adapter at all refuse`() {
        val cases = linkedMapOf(
            "none" to listOf(adapter(method("toString", emptyList(), "Ljava/lang/String;"))),
            "two" to listOf(adapter(
                method("toJson", listOf(WRITER, OBJECT), "V"),
                method("toJson", listOf("Lcom/example/OtherWriter;", OBJECT), "V"),
                method("fromJson", listOf(READER), OBJECT),
                method("fromJson", listOf("Lcom/example/OtherReader;"), OBJECT),
            )),
            "a Java stand-in" to listOf(adapter(
                method("toJson", listOf("Ljava/io/Writer;", OBJECT), "V"),
                method("fromJson", listOf("Ljava/io/Reader;"), OBJECT),
            )),
            "no adapter" to listOf(ImmutableClassDef(MODEL, AccessFlags.PUBLIC.value, OBJECT, null, null, null, null, null)),
        )
        for ((case, classes) in cases) {
            val context = PatchContexts.of(classes)
            assertThrows(case, PatchException::class.java) { context.moshiWriter("test", ADAPTER) }
            assertThrows(case, PatchException::class.java) { context.moshiReader("test", ADAPTER) }
        }
    }

    private fun adapter(vararg methods: Method) =
        ImmutableClassDef(ADAPTER, AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, "Lcom/example/JsonAdapter;", null, null, null,
            null, methods.toList())

    private fun method(name: String, parameters: List<String>, result: String) = ImmutableMethod(
        ADAPTER, name, parameters.map { ImmutableMethodParameter(it, null, null) }, result, AccessFlags.PUBLIC.value, null, null, null,
    )

    private companion object {
        const val OBJECT = "Ljava/lang/Object;"
        const val MODEL = "Lcom/example/Post;"
        const val ADAPTER = "Lcom/example/PostJsonAdapter;"
        const val READER = "Lcom/example/Reader;"
        const val WRITER = "Lcom/example/Writer;"
    }
}
