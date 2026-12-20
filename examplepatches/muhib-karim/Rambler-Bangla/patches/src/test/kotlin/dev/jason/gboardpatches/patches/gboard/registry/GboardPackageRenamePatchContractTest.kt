package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_DEFAULT_PATCHED_PACKAGE_NAME
import dev.jason.gboardpatches.patches.shared.Constants.GBOARD_PACKAGE_NAME
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardPackageRenamePatchContractTest {
    @Test
    fun `public patch keeps exact install time metadata dependency and compatibility`() {
        val patch = gboardPackageRenamePatch
        assertEquals("Package Rename", patch.name)
        assertEquals(PACKAGE_RENAME_DESCRIPTION, patch.description)
        assertTrue(patch.default)
        assertEquals(setOf(APP_DISPLAY_NAME_OPTION_KEY, PACKAGE_NAME_OPTION_KEY), patch.options.keys)

        val pkgOpt = patch.options[PACKAGE_NAME_OPTION_KEY]
        assertEquals(PACKAGE_NAME_OPTION_TITLE, pkgOpt.title)
        assertEquals(PACKAGE_NAME_OPTION_DESCRIPTION, pkgOpt.description)
        assertEquals(RAMBLER_BANGLA_PACKAGE_NAME, pkgOpt.default)
        assertEquals(RAMBLER_BANGLA_PACKAGE_NAME, pkgOpt.value)
        assertTrue(pkgOpt.required)
        assertEquals("kotlin.String", pkgOpt.type.toString())
        assertEquals(EXPECTED_PKG_PRESETS.toMap(linkedMapOf()), pkgOpt.values)

        val appOpt = patch.options[APP_DISPLAY_NAME_OPTION_KEY]
        assertEquals("", appOpt.description)
        assertEquals(APP_DISPLAY_NAME_DEFAULT, appOpt.default)
        assertEquals(APP_DISPLAY_NAME_DEFAULT, appOpt.value)
        assertTrue(appOpt.required)
        assertEquals("kotlin.String", appOpt.type.toString())
        assertEquals(APP_DISPLAY_NAME_PRESETS, appOpt.values)
        assertEquals(1, patch.dependencies.size)
        assertEquals(
            "將套件名稱改成可共存安裝的自訂值，選官方套件名稱時不改；改名時僅支援單一 APK 產物，不可搭配原套件名稱的 split APK。",
            patch.dependencies.single().description,
        )
        assertEquals(GBOARD_PKG, GBOARD_PACKAGE_NAME)
        assertEquals("dev.jason.com.google.android.inputmethod.latin", GBOARD_DEFAULT_PATCHED_PACKAGE_NAME)
        val compat = checkNotNull(patch.compatibility).single()
        assertSame(COMPATIBILITY_GBOARD, compat)
        assertEquals(GBOARD_PACKAGE_NAME, compat.packageName)
        assertEquals(listOf(GBOARD_TARGET_VER), compat.targets.map { it.version })
        assertTrue(compat.targets.none { it.isExperimental })
    }

    @Test
    fun `active inventory matches registrations with package rename exactly once`() {
        val row = assertPublishedInventoryRow("Package Rename", PACKAGE_RENAME_DESCRIPTION)
        assertTrue(row.getAsJsonArray("dependencies").isEmpty)
        val options = row.getAsJsonArray("options")
        assertEquals(2, options.size())
        val option = options.single { it.asJsonObject.get("key").asString == APP_DISPLAY_NAME_OPTION_KEY }.asJsonObject
        val pkgOpt = options.single { it.asJsonObject.get("key").asString == PACKAGE_NAME_OPTION_KEY }.asJsonObject
        assertEquals(PACKAGE_NAME_OPTION_TITLE, pkgOpt.get("title").asString)
        assertEquals(PACKAGE_NAME_OPTION_DESCRIPTION, pkgOpt.get("description").asString)
        assertEquals(RAMBLER_BANGLA_PACKAGE_NAME, pkgOpt.get("default").asString)
        assertEquals(EXPECTED_PKG_PRESETS, pkgOpt.getAsJsonObject("values").entrySet().map { it.key to it.value.asString })
        assertTrue(pkgOpt.get("required").asBoolean)
        assertEquals("kotlin.String", pkgOpt.get("type").asString)
        assertEquals(APP_DISPLAY_NAME_OPTION_KEY, option.get("key").asString)
        assertEquals("App 名稱 / App name", option.get("title").asString)
        assertEquals("", option.get("description").asString)
        assertEquals(APP_DISPLAY_NAME_DEFAULT, option.get("default").asString)
        assertTrue(option.get("required").asBoolean)
        assertEquals("kotlin.String", option.get("type").asString)
        assertEquals(
            APP_DISPLAY_NAME_PRESETS.entries.map { it.key to it.value },
            option.getAsJsonObject("values").entrySet().map { it.key to it.value.asString },
        )
    }

    @Test
    fun `package rename adds no runtime binding family or flag factory`() {
        val profile = repoJson("patches/src/main/resources/gboard/gboard-version-bindings.json")
        assertEquals("18.5.4", profile.get("target_version").asString)
        val bindings = profile.getAsJsonObject("bindings")
        assertFalse(bindings.has("flag_factory"))
        assertTrue(bindings.keySet().none { it.contains("package_rename") })
        assertFalse(GboardPublishedPatchCatalog.publishedInventory("test-version").contains("family_ids"))
    }

    private companion object {
        const val PACKAGE_RENAME_DESCRIPTION =
            "將套件名稱改成可自訂的值(預設 com.aidev2024.ramblerbangla)，並可自訂 App 名稱，以便共存安裝\n" +
                "Rename the package to a configurable name (default com.aidev2024.ramblerbangla) and " +
                "allow a custom app name so it can be installed alongside the official Gboard."
        const val PACKAGE_NAME_OPTION_KEY = "package_name"
        const val PACKAGE_NAME_OPTION_TITLE = "套件名稱 / Package name"
        const val PACKAGE_NAME_OPTION_DESCRIPTION =
            "必須是有效的 Android 套件名稱。選官方套件名稱 com.google.android.inputmethod.latin " +
                "時只改 App 名稱、不改套件名稱，無法與官方 Gboard 共存安裝；其他工具改過的套件名稱不受支援。\n" +
                "Must be a valid Android package name. Choosing the official package com.google.android.inputmethod.latin changes only the app name and keeps the " +
                "package, so it cannot be installed alongside the official Gboard. Packages renamed by other tools are not supported."
        const val APP_DISPLAY_NAME_OPTION_KEY = "app_display_name"
        const val RAMBLER_BANGLA_PACKAGE_NAME = "com.aidev2024.ramblerbangla"
        const val APP_DISPLAY_NAME_DEFAULT = "Rambler Bangla"
        val EXPECTED_PKG_PRESETS = listOf(
            RAMBLER_BANGLA_PACKAGE_NAME to RAMBLER_BANGLA_PACKAGE_NAME,
            GBOARD_DEFAULT_PATCHED_PACKAGE_NAME to GBOARD_DEFAULT_PATCHED_PACKAGE_NAME,
            GBOARD_PACKAGE_NAME to GBOARD_PACKAGE_NAME,
        )
        val APP_DISPLAY_NAME_PRESETS = linkedMapOf(
            "Rambler Bangla" to "Rambler Bangla", "Gboard" to "Gboard", "Gboard Dev" to "Gboard Dev",
            "Gboard Patches" to "Gboard Patches", "Gboard Mod" to "Gboard Mod", "GboardWu" to "GboardWu",
        )
    }
}
