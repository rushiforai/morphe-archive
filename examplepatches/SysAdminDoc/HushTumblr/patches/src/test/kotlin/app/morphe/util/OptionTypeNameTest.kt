/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 *
 * Ported from https://github.com/SysAdminDoc/HushGram (GPL-3.0), 2026.
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.util

import app.morphe.RepoFiles
import com.google.gson.JsonParser
import java.io.File
import kotlin.reflect.typeOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Option types in the shipped catalog keep their Kotlin names.
 *
 * <p>Patcher 2.7.0 dropped kotlin-reflect, so `KType.toString()` falls back to the Java name
 * (`java.lang.String`) and Manager stops matching the option to its editor. The catalog builds
 * the name from the classifier itself.
 */
class OptionTypeNameTest {
    @Test
    fun plainTypesKeepTheirKotlinNames() {
        assertEquals("kotlin.String", optionTypeName(typeOf<String>()))
        assertEquals("kotlin.Boolean", optionTypeName(typeOf<Boolean>()))
        assertEquals("kotlin.Int?", optionTypeName(typeOf<Int?>()))
    }

    @Test
    fun typeArgumentsKeepTheirKotlinNames() {
        assertEquals("kotlin.collections.List<kotlin.String>", optionTypeName(typeOf<List<String>>()))
    }

    @Test
    fun theShippedCatalogNamesEveryOptionTypeTheKotlinWay() {
        val file = File(RepoFiles.root, "patches-list.json")
        assertTrue("could not find the patch list under ${RepoFiles.root}", file.isFile)
        val types = JsonParser.parseString(file.readText()).asJsonObject["patches"].asJsonArray
            .flatMap { patch -> patch.asJsonObject["options"]?.asJsonArray ?: emptyList() }
            .map { option -> option.asJsonObject["type"].asString }
        assertTrue("the catalog has no options to check", types.isNotEmpty())
        types.forEach { type -> assertTrue("option type $type", type.startsWith("kotlin.")) }
    }
}
