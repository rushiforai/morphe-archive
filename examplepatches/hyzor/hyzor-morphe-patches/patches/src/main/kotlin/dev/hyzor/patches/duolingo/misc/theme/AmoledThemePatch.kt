/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Ported from hxreborn/morphe-patches:
 * https://github.com/hxreborn/morphe-patches
 * patches/src/main/kotlin/app/morphe/patches/duolingo/misc/theme/AmoledThemePatch.kt
 *
 * The port drops the upstream `patchesSettingsPatch` dependency (this bundle has no
 * in-app settings screen for Duolingo) and inlines the XML navigation helpers.
 */
package dev.hyzor.patches.duolingo.misc.theme

import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import dev.hyzor.patches.duolingo.shared.Constants.DUOLINGO
import dev.hyzor.patches.duolingo.shared.integrity.disableLoginIntegrityPatch
import org.w3c.dom.Element

private const val NIGHT_COLORS = "res/values-night/colors.xml"
private const val PAGE_SITE_COUNT = 2
private const val BLACK = 0xff000000L
private const val BLACK_SCRIM = 0xcc000000L

private val BLACK_PAGE_COLOR_VALUES = mapOf(
    "juicySnow" to "#000000",
    "juicySnow50" to "#80000000",
    "juicySnow70" to "#b3000000",
)

private fun setNightPageColorsBlack() {
    document(NIGHT_COLORS).use { document ->
        val resources = document.documentElement
        val nodes = resources.childNodes
        val colors = (0 until nodes.length)
            .map { nodes.item(it) }
            .filterIsInstance<Element>()
            .filter { it.tagName == "color" && it.getAttribute("name") in BLACK_PAGE_COLOR_VALUES }

        val found = colors.map { it.getAttribute("name") }.toSet()
        val missing = BLACK_PAGE_COLOR_VALUES.keys - found
        if (missing.isNotEmpty()) {
            throw PatchException("Dark theme colors not found in $NIGHT_COLORS: $missing")
        }
        colors.forEach { it.textContent = BLACK_PAGE_COLOR_VALUES.getValue(it.getAttribute("name")) }
    }
}

// The matched literal is the first filter's instruction: the dark page colour. It is a
// `const-wide` for the 64-bit palette literals and a `const` for the 32-bit page pair, so the
// replacement opcode follows the matched instruction's width.
private fun Match.replacePageLiteral(color: Long) {
    val (page) = instructionMatches
    val literal = page.getInstruction<com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction>()
    val register = literal.registerA
    val replacement = if (literal.opcode.name.startsWith("const-wide")) {
        "const-wide v$register, ${color}L"
    } else {
        "const v$register, ${color.toInt()}"
    }
    method.replaceInstruction(page.index, replacement)
}

@Suppress("unused")
val amoledThemePatch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
    default = false,
) {
    compatibleWith(DUOLINGO)

    dependsOn(disableLoginIntegrityPatch)

    execute {
        setNightPageColorsBlack()

        DarkPaletteFingerprint.match().replacePageLiteral(BLACK)
        DarkScrimFingerprint.match().replacePageLiteral(BLACK_SCRIM)
        DarkOrLightPageFingerprint.matchAll(PAGE_SITE_COUNT..PAGE_SITE_COUNT)
            .forEach { it.replacePageLiteral(BLACK) }
    }
}
