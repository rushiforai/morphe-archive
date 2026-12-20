/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_AN1
import app.smtgpm.patches.balatro.shared.Constants.PACKAGE_NAME

/** Replaces exactly one occurrence of [old] in a Lua file of the game. */
internal fun ResourcePatchContext.editLua(path: String, old: String, new: String) {
    if (packageMetadata.packageName != PACKAGE_NAME) throw PatchException("Not Balatro")
    val file = get(path)
    if (!file.isFile) throw PatchException("$path not found")
    val lua = file.readText()
    if (lua.split(old).size != 2) throw PatchException("Code to change not found in $path")
    file.writeText(lua.replace(old, new))
}

private val MENU_ENTRANCE_TIMINGS = listOf(
    // Ace card materializes in 0.72 s.
    "replace_card:start_materialize({G.C.WHITE,G.C.WHITE}, nil, 1.2)" to
        "replace_card:start_materialize({G.C.WHITE,G.C.WHITE}, nil, change_context == 'game' and 1.2 or 0.05) -- Morphe: skip intro",
    // Logo starts dissolving in after 0.5 s, over 0.9 s.
    "delay = change_context == 'splash' and 1.8 or change_context == 'game' and 2 or 0.5," to
        "delay = change_context == 'splash' and 1.8 or change_context == 'game' and 2 or 0, -- Morphe: skip intro",
    "ease_value(G.SPLASH_LOGO, 'dissolve', -1, nil, nil, nil, change_context == 'splash' and 2.3 or 0.9)" to
        "ease_value(G.SPLASH_LOGO, 'dissolve', -1, nil, nil, nil, change_context == 'splash' and 2.3 or (change_context == 'game' and 0.9 or 0.05)) -- Morphe: skip intro",
    // Buttons appear after 1.5 s.
    "delay = change_context == 'splash' and 4.05 or change_context == 'game' and 3 or 1.5," to
        "delay = change_context == 'splash' and 4.05 or change_context == 'game' and 3 or 0, -- Morphe: skip intro",
)

/**
 * Two animations play before the main menu can be used:
 *
 * - `Game:splash_screen` (assets/game.lua): the logo animation. The game already skips it when the
 *   setting `skip_splash` is "Yes", but has no option to set it, so the check is made always true.
 * - `Game:main_menu`: the menu's entrance, when it is opened without a context (at launch, and from
 *   a few menu buttons). The ace card and the BALATRO logo materialize, and the buttons only
 *   appear after 1.5 s. The card and logo now appear at once and the buttons right away.
 *
 * The menu entrance after a finished run (context "game") keeps its timing.
 */
@Suppress("unused")
val skipIntroPatch = rawResourcePatch(
    name = "Skip intro animation",
    description = "Opens the main menu directly at launch, without the animated logo and the menu's " +
        "entrance animation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALATRO_AN1)

    execute {
        editLua(
            "assets/game.lua",
            "if G.SETTINGS.skip_splash == 'Yes' then",
            "if true then -- Morphe: skip intro",
        )
        // Menu entrance without a context: only the last fallback of each timing changes.
        MENU_ENTRANCE_TIMINGS.forEach { (old, new) -> editLua("assets/game.lua", old, new) }
    }
}

/**
 * Appends resources/balatro/fast_forward.lua to assets/main.lua: while a played hand is scored,
 * a fast-forward button is drawn at the right edge. Tapping it runs the game's update loop many
 * times per frame (event timer pushed forward, sound muted) until scoring is over, so the hand's
 * final score, money and joker effects are applied exactly as without the patch.
 */
@Suppress("unused")
val scoringFastForwardPatch = rawResourcePatch(
    name = "Fast-forward scoring",
    description = "Shows a fast-forward button while a played hand is scored. " +
        "Tapping it jumps to the end of the scoring animation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALATRO_AN1)

    execute {
        if (packageMetadata.packageName != PACKAGE_NAME) throw PatchException("Not Balatro")
        val code = object {}.javaClass.getResourceAsStream("/balatro/fast_forward.lua")
            ?.bufferedReader()?.readText() ?: throw PatchException("fast_forward.lua missing from the patches")
        val main = get("assets/main.lua")
        val lua = main.readText()
        if ("function love.mousepressed" !in lua || "function love.draw" !in lua) {
            throw PatchException("Unexpected main.lua")
        }
        main.writeText(lua.trimEnd() + "\n" + code)
    }
}
