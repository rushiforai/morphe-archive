/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_AN1

private fun String.edit(anchor: String, replacement: String): String {
    val delimiter = if ("\r\n" in this) "\r\n" else "\n"
    val needle = anchor.replace("\n", delimiter)
    val index = indexOf(needle)
    if (index < 0 || index != lastIndexOf(needle)) {
        throw PatchException("Expected one Balatro Lua anchor: $anchor")
    }
    return replaceRange(index, index + needle.length, replacement.replace("\n", delimiter))
}

@Suppress("unused")
val modsPatch = rawResourcePatch(
    name = "In-game mods",
    description = "Adds a Mods tab to Settings with independent gameplay, touch and animation controls.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BALATRO_AN1)

    execute {
        fun file(path: String) = get("assets/$path")
        fun resource(name: String) = object {}.javaClass.getResourceAsStream("/balatro/$name")
            ?: throw PatchException("Missing Balatro resource: $name")

        val ui = file("functions/UI_definitions.lua")
        val settings = "local t = create_UIBox_generic_options({back_func = 'options',contents = {create_tabs("
        val tab = "tabs[#tabs + 1] = {label = 'Mods', tab_definition_function = G.UIDEF.morphe_mods}"
        val definitions = ui.readText()
            .edit(settings, "$tab\n  $settings")
            .edit(
                "G.GAME.seeded and current_seed or nil",
                "(G.GAME.seeded or G.FUNCS.morphe_enabled('seed')) and current_seed or nil"
            )
            .edit(
                "card.children.price = UIBox{",
                """
                if card.area == G.shop_jokers then
                    local price = t1.nodes[1].config
                    price.normal, price.ref_table = price.colour, card
                    price.func = 'morphe_price'
                    price.button = 'morphe_toggle_lock'
                end
                card.children.price = UIBox{
                """.trimIndent()
            )

        val game = file("game.lua")
        val newRun = "self.GAME = saveTable and saveTable.GAME or self:init_game_object()"
        val speed = "self.SPEEDFACTOR = self.SPEEDFACTOR + math.max(0, math.abs(G.ACC) - 2)"
        val gameCode = game.readText()
            .edit(newRun, "$newRun\n    if not saveTable then G.FUNCS.morphe_start(self.GAME) end")
            .edit(
                "self.GAME.starting_params.discards = self.GAME.starting_params.discards - 1",
                "self.GAME.starting_params.discards = math.max(0, self.GAME.starting_params.discards - 1)"
            )
            .edit(
                speed,
                """
                $speed
                if self.STATE == self.STATES.ROUND_EVAL and not self.SETTINGS.paused
                    and G.FUNCS.morphe_enabled('cash') then self.SPEEDFACTOR = self.SPEEDFACTOR * 4 end
                """.trimIndent()
            )
            .edit(
                "G.shop_jokers:emplace(create_card_for_shop(G.shop_jokers))",
                "G.shop_jokers:emplace(G.FUNCS.morphe_shop_card(G.shop_jokers))"
            )

        val callbacks = file("functions/button_callbacks.lua")
        val buttons = callbacks.readText().edit(
            "local c = G.shop_jokers:remove_card(G.shop_jokers.cards[i])\n            c:remove()\n            c = nil",
            """
            local card = G.shop_jokers.cards[i]
            if not (G.FUNCS.morphe_enabled('lock') and card.params.morphe_locked) then
                G.shop_jokers:remove_card(card):remove()
            end
            """.trimIndent()
        )

        val card = file("card.lua")
        val cards = card.readText()
            .edit(
                "math.min(G.GAME.dollars, self.ability.extra)",
                "G.FUNCS.morphe_enabled('hermit') and G.GAME.dollars or math.min(G.GAME.dollars, self.ability.extra)"
            )
            .edit(
                "pseudorandom('wheel_of_fortune') < G.GAME.probabilities.normal/self.ability.extra",
                "pseudorandom('wheel_of_fortune') < G.GAME.probabilities.normal/G.FUNCS.morphe_wheel(self.ability.extra)"
            )
            .edit(
                "level_up_hand(used_tarot, self.ability.consumeable.hand_type)",
                "level_up_hand(used_tarot, self.ability.consumeable.hand_type, G.FUNCS.morphe_enabled('planets') ~= nil)"
            )

        val common = file("functions/common_events.lua")
        val wheel = """_c.name == "The Wheel of Fortune" then loc_vars = {G.GAME.probabilities.normal, _c.config.extra}"""
        val hermit = """_c.name == "The Hermit" then loc_vars = {_c.config.extra}"""
        val descriptions = common.readText()
            .edit(wheel, wheel.replace("_c.config.extra", "G.FUNCS.morphe_wheel(_c.config.extra)"))
            .edit(hermit, hermit.replace("_c.config.extra", "G.FUNCS.morphe_enabled('hermit') and '∞' or _c.config.extra"))

        val main = file("main.lua")
        val scripts = listOf("mods.lua", "gameplay.lua", "fast_forward.lua").joinToString("\n") { name ->
            "do\n" + resource(name).bufferedReader().use { it.readText() } + "\nend"
        }
        val entry = main.readText()
        if ("local started = false" !in entry || "function love.draw" !in entry) {
            throw PatchException("Unexpected Balatro main.lua")
        }
        val preview = resource("last-hand.png").use { it.readBytes() }
        main.resolveSibling("morphe-last-hand.png").writeBytes(preview)
        main.writeText("$entry\n$scripts\n")
        ui.writeText(definitions)
        game.writeText(gameCode)
        callbacks.writeText(buttons)
        card.writeText(cards)
        common.writeText(descriptions)
    }
}
