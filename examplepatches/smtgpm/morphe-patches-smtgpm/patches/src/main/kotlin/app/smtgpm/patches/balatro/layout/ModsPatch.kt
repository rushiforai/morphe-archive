/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.balatro.layout

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_PLAY
import app.smtgpm.patches.balatro.shared.Constants.COMPATIBILITY_BALATRO_REPACK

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
val modsPatch = createModsPatch(playStore = false)

@Suppress("unused")
val playModsPatch = createModsPatch(playStore = true)

private fun createModsPatch(playStore: Boolean) = rawResourcePatch(
    name = if (playStore) "In-game mods (Play Store)" else "In-game mods",
    description = "Adds a Mods tab to Settings with gameplay controls and optional content packs.",
    default = !playStore,
) {
    compatibleWith(if (playStore) COMPATIBILITY_BALATRO_PLAY else COMPATIBILITY_BALATRO_REPACK)

    execute {
        fun file(path: String) = get("assets/$path")
        fun resource(name: String) = object {}.javaClass.getResourceAsStream("/balatro/$name")
            ?: throw PatchException("Missing Balatro resource: $name")

        val ui = file("functions/UI_definitions.lua")
        val settings = "local t = create_UIBox_generic_options({back_func = 'options',contents = {create_tabs("
        val tab = """
            if open_mods then tabs[1].chosen = false end
            tabs[#tabs + 1] = {label = 'Mods', chosen = open_mods, tab_definition_function = G.UIDEF.morphe_mods}
        """.trimIndent()
        val definitions = ui.readText()
            .edit("math.min(max_stake+1, 8)", "G.FUNCS.morphe_stake_limit(max_stake)")
            .edit(
                "math.min(max_stake+1, G.viewed_stake)",
                "math.min(G.FUNCS.morphe_stake_limit(max_stake), G.viewed_stake)"
            )
            .edit(
                "{n=G.UIT.C, config={align = \"cm\", minw = 2.5}, nodes={}}",
                "G.UIDEF.morphe_stake_button()"
            )
            .edit(
                "      temp_tag_ui,",
                "      G.UIDEF.morphe_icon(temp_tag_ui, v, 'tags'),"
            )
            .edit(
                "local temp_blind = AnimatedSprite(0,0,1.3,1.3,",
                "local size = not discovered and G.FUNCS.morphe_enabled('unlocks') and 0.8 or 1.3\n    local temp_blind = AnimatedSprite(0,0,size,size,"
            )
            .edit(
                "{n=G.UIT.O, config={object = temp_blind, focus_with_object = true}}",
                "G.UIDEF.morphe_icon({n=G.UIT.O, config={object = temp_blind, focus_with_object = true}}, v, 'blinds')"
            )
            .edit(
                "unlocked = G.PROFILES[G.SETTINGS.profile].challenges_unlocked}",
                "unlocked = G.FUNCS.morphe_challenge_count()}"
            )
            .edit(
                "string = localize('k_buffoon_pack')",
                "string = G.MORPHE_CONTENT.open_pack or localize('k_buffoon_pack')"
            )
            .edit("function create_UIBox_settings()", "function create_UIBox_settings(open_mods)")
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
            .edit("init_localization()", "G.MORPHE_CONTENT.localize(self.localization.descriptions)\n      init_localization()")
            .edit(
                "function Game:init_item_prototypes()",
                "function Game:init_item_prototypes()\n    G.MORPHE_CONTENT.clear(self.P_CENTERS)"
            )
            .edit("get_pack('shop_pack').key", "G.MORPHE_CONTENT.shop_pack(i)")
            .edit(
                newRun,
                """
                $newRun
                    if not saveTable then G.FUNCS.morphe_start(self.GAME) end
                    G.MORPHE_CONTENT.start(self.GAME, saveTable)
                """.trimIndent()
            )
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

        val misc = file("functions/misc_functions.lua")
        val progress = misc.readText().edit(
            "if v.set == 'Joker' then",
            "if v.set == 'Joker' and not G.MORPHE_CONTENT.cards[k] then"
        )

        val card = file("card.lua")
        val cards = card.readText()
            .edit(
                "k ~= 'h_popup' then v:draw()",
                "k ~= 'h_popup' and k ~= 'morphe_unlock' then v:draw()"
            )
            .edit(
                "add_to_drawhash(self)",
                "add_to_drawhash(self)\n        if self.children.morphe_unlock then self.children.morphe_unlock:draw() end"
            )
            .edit(
                "G.ASSET_ATLAS[_center.set], self.config.center.pos",
                "G.ASSET_ATLAS[_center.atlas or _center.set], self.config.center.pos"
            )
            .edit(
                "function Card:calculate_joker(context)",
                """
                function Card:calculate_joker(context)
                    if G.MORPHE_CONTENT.cards[self.config.center_key] and self.ability.set == 'Joker' then
                        if context.joker_main and not self.debuff then
                            return {mult_mod = self.ability.mult, message = localize{type = 'variable',
                                key = 'a_mult', vars = {self.ability.mult}}}
                        end
                        return
                    end
                """.trimIndent()
            )
            .edit(
                "if self.ability.name == 'The Hermit' or self.ability.consumeable.hand_type",
                "if G.MORPHE_CONTENT.cards[self.config.center_key] or self.ability.name == 'The Hermit' " +
                    "or self.ability.consumeable.hand_type"
            )
            .edit(
                "local used_tarot = copier or self",
                """
                local used_tarot = copier or self
                    local custom = G.MORPHE_CONTENT.cards[self.config.center_key]
                    if custom and custom.use then return custom.use(self) end
                """.trimIndent()
            )
            .edit(
                "if self.ability.name:find('Arcana') then \n            G.STATE = G.STATES.TAROT_PACK",
                """
                local custom = G.MORPHE_CONTENT.cards[self.config.center_key]
                        G.MORPHE_CONTENT.open_pack = custom and custom.name
                        if custom then
                            G.STATE = G.STATES.BUFFOON_PACK
                            G.GAME.pack_size = self.ability.extra
                        elseif self.ability.name:find('Arcana') then
                            G.STATE = G.STATES.TAROT_PACK
                """.trimIndent()
            )
            .edit(
                "local card = nil\n                    if self.ability.name:find('Arcana') then",
                """
                local card = nil
                                    if custom then
                                        card = G.MORPHE_CONTENT.choice(self.config.center_key, i)
                                    elseif self.ability.name:find('Arcana') then
                """.trimIndent()
            )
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
            .edit(
                "local desc_override = 'p_arcana_normal'",
                "local desc_override = G.MORPHE_CONTENT.cards[_c.key] and _c.key or 'p_arcana_normal'"
            )
            .edit(wheel, wheel.replace("_c.config.extra", "G.FUNCS.morphe_wheel(_c.config.extra)"))
            .edit(hermit, hermit.replace("_c.config.extra", "G.FUNCS.morphe_enabled('hermit') and '∞' or _c.config.extra"))

        val main = file("main.lua")
        val scripts = listOf(
            "content.lua", "grove_art.lua", "grove.lua", "mods.lua", "gameplay.lua", "fast_forward.lua",
            "hints.lua", "unlocks.lua", "undo.lua"
        ).joinToString("\n") { name ->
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
        misc.writeText(progress)
    }
}
