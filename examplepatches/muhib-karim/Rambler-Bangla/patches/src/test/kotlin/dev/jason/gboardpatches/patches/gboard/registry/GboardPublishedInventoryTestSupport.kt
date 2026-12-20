package dev.jason.gboardpatches.patches.gboard.registry

import app.morphe.patcher.patch.Patch
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue

internal const val GBOARD_PKG = "com.google.android.inputmethod.latin"
internal const val GBOARD_TARGET_VER = "18.5.4.993608717-release-arm64-v8a"

internal fun generatedPublishedInventory(version: String = "test-version"): JsonObject =
    JsonParser.parseString(GboardPublishedPatchCatalog.publishedInventory(version)).asJsonObject

internal fun generatedPublishedPatches(): List<JsonObject> =
    generatedPublishedInventory().getAsJsonArray("patches").map { element -> element.asJsonObject }

internal fun assertMatchesPublishedRegistrationCount(actualCount: Int) {
    assertEquals(GboardPublishedPatchCatalog.morpheRegistrations.size, actualCount)
}

internal fun assertGboardPublicPatch(
    patch: Patch,
    name: String,
    expectedDeps: List<Patch>,
    description: String? = null,
    default: Boolean = true,
    emptyOptions: Boolean = false,
) {
    assertEquals(name, patch.name)
    description?.let { assertEquals(it, patch.description) }
    assertEquals(default, patch.default)
    if (emptyOptions) assertTrue(patch.options.isEmpty())
    assertEquals(expectedDeps.size, patch.dependencies.size)
    expectedDeps.forEach { dep -> assertTrue(patch.dependencies.any { it === dep }) }
    assertTrue(patch.dependencies.all { act -> expectedDeps.any { it === act } })
    val compat = checkNotNull(patch.compatibility).single()
    assertSame(COMPATIBILITY_GBOARD, compat)
    assertEquals(GBOARD_PKG, compat.packageName)
    assertEquals(listOf(GBOARD_TARGET_VER), compat.targets.map { it.version })
    assertTrue(compat.targets.none { it.isExperimental })
}

internal fun assertPublishedInventoryRow(
    name: String,
    description: String? = null,
    use: Boolean = true,
): JsonObject {
    val patches = generatedPublishedPatches()
    assertMatchesPublishedRegistrationCount(patches.size)
    val row = patches.filter { it.get("name").asString == name }.also { assertEquals(1, it.size) }.single()
    assertEquals(use, row.get("use").asBoolean)
    description?.let { assertEquals(it, row.get("description").asString) }
    val pkgs = row.getAsJsonObject("compatiblePackages")
    assertEquals(setOf(GBOARD_PKG), pkgs.keySet())
    assertEquals(listOf(GBOARD_TARGET_VER), pkgs.getAsJsonArray(GBOARD_PKG).map { it.asString })
    return row
}
