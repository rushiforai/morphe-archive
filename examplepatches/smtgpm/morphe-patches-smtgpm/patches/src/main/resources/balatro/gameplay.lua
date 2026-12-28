local enabled = G.FUNCS.morphe_enabled

-- Only called when constructing a fresh run, before the game applies deck and stake rules.
G.FUNCS.morphe_start = function(game)
    local easy = enabled('easy')
    if easy then
        for _, key in ipairs({'dollars', 'hands', 'discards', 'joker_slots', 'consumable_slots'}) do
            game.starting_params[key] = easy[key]
        end
    end
    local slots = enabled('slots')
    if slots then
        for _, key in ipairs({'joker_slots', 'consumable_slots'}) do
            if slots[key] == 'Unlimited' then
                game.morphe_unlimited = game.morphe_unlimited or {}
                game.morphe_unlimited[key] = true
            elseif type(slots[key]) == 'number' then
                game.starting_params[key] = slots[key]
            end
        end
    end
    local first = enabled('first_shop')
    game.morphe_first_joker = first and first.joker
end

-- Keep a finite reserve for effects that fill every empty slot and for save serialization.
local update_area = CardArea.update
function CardArea:update(dt)
    local unlimited = G.GAME and G.GAME.morphe_unlimited
    if unlimited and ((self == G.jokers and unlimited.joker_slots)
        or (self == G.consumeables and unlimited.consumable_slots)) then
        if self.config.card_limit < #self.cards + 5 then
            self.config.card_limit = #self.cards + 10
        end
    end
    return update_area(self, dt)
end

G.FUNCS.morphe_wheel = function(normal)
    local wheel = enabled('wheel')
    return wheel and wheel.odds or normal
end

-- Store a card snapshot, never a live Card or CardArea, in the run save.
local function hold_cards()
    local held = {}
    for _, card in ipairs(G.shop_jokers.cards) do
        if card.params.morphe_locked then held[#held + 1] = card:save() end
    end
    G.GAME.morphe_held = #held > 0 and held or nil
end

local toggle_shop = G.FUNCS.toggle_shop
G.FUNCS.toggle_shop = function(e)
    if G.shop and G.shop_jokers and enabled('lock') then hold_cards() end
    return toggle_shop(e)
end

G.FUNCS.morphe_release_locks = function()
    if not G.GAME then return end
    G.GAME.morphe_held = nil
    if G.shop_jokers then
        for _, card in ipairs(G.shop_jokers.cards) do card.params.morphe_locked = nil end
    end
end

G.FUNCS.morphe_price = function(e)
    local card = e.config.ref_table
    local active = enabled('lock') and card.area == G.shop_jokers
    e.config.button = active and 'morphe_toggle_lock' or nil
    e.config.colour = active and (card.params.morphe_locked and G.C.GREEN or G.C.BLUE) or e.config.normal
end

G.FUNCS.morphe_toggle_lock = function(e)
    local card = e.config.ref_table
    if not enabled('lock') or card.area ~= G.shop_jokers or G.CONTROLLER.locked then return end
    card.params.morphe_locked = not card.params.morphe_locked or nil
    save_run()
end

-- Called for newly opened shops only. Restored shops and rerolls use the native path.
G.FUNCS.morphe_shop_card = function(area)
    local held = G.GAME.morphe_held
    if held and #held > 0 and enabled('lock') then
        local snapshot = table.remove(held, 1)
        if #held == 0 then G.GAME.morphe_held = nil end
        local card = Card(0, 0, G.CARD_W, G.CARD_H, G.P_CENTERS.j_joker, G.P_CENTERS.c_base)
        card:load(snapshot)
        -- CardArea:load normally synchronizes the visual dimensions after Card:load.
        card:hard_set_T(area.T.x + area.T.w / 2, area.T.y)
        G.GAME.used_jokers[snapshot.save_fields.center] = true
        create_shop_card_ui(card)
        return card
    end

    local key = G.GAME.morphe_first_joker
    G.GAME.morphe_first_joker = nil
    local center = key and G.P_CENTERS[key]
    local tutorial = G.SETTINGS.tutorial_progress
    if enabled('first_shop') and center and center.set == 'Joker' and center.unlocked
        and not G.GAME.banned_keys[key] and not (tutorial and tutorial.forced_shop) then
        local card = create_card('Joker', area, nil, nil, nil, nil, key, 'sho')
        create_shop_card_ui(card, 'Joker', area)
        return card
    end
    return create_card_for_shop(area)
end

-- Double taps delegate to the native transaction and selection checks.
local single_tap = Card.single_tap
local previous, tapped_at
function Card:single_tap()
    local handy = enabled('handy')
    local now = love.timer.getTime()
    local double = previous == self and now - tapped_at <= 0.38
    previous, tapped_at = nil, nil
    if handy and self.area and not G.SETTINGS.paused and not G.CONTROLLER.locked
        and (G.GAME.STOP_USE or 0) <= 0 then
        if not double then
            previous, tapped_at = self, now
        elseif self.area == G.hand and G.STATE == G.STATES.SELECTING_HAND then
            for _, card in ipairs(G.hand.cards) do
                if card.base.id == self.base.id and not card.highlighted and G.hand:can_highlight(card) then
                    G.hand:add_to_highlighted(card)
                end
            end
            return
        elseif self.area == G.jokers and handy.sell and self:can_sell_card() then
            return G.FUNCS.sell_card{config = {ref_table = self}}
        elseif self.area == G.shop_jokers or self.area == G.shop_booster or self.area == G.shop_vouchers
            or self.area == G.consumeables or self.area == G.pack_cards then
            return self:swipe_up()
        end
    end
    return single_tap(self)
end
