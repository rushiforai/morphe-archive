-- Exercise controls through the same callbacks as the menu, including future options.
local h = dofile('src/test/lua/balatro/harness.lua')
local F = G.FUNCS
local function copy(t)
    if type(t) ~= 'table' then return t end
    local result = {}
    for k, v in pairs(t) do result[k] = copy(v) end
    return result
end

local saved, writes, backups = nil, 0, 0
function G:save_settings()
    writes = writes + 1
    saved = copy(self.SETTINGS.morphe_mods)
end
F.morphe_backup_content = function() backups = backups + 1 end

local function controls(id)
    F.morphe_mod_details{config = {id = id}}
    local result = {}
    local function visit(node)
        local key = node.opt_callback and node.key or (node.callback and node.ref_value)
        if key then
            assert(not result[key], id .. ': duplicate ' .. key)
            result[key] = node
        end
        for _, child in ipairs(node.nodes or {}) do visit(child) end
    end
    visit(h.detail())
    assert(result.enabled, id .. ': missing toggle')
    return result
end

local function change(id, key, value, index)
    local control = controls(id)[key]
    local before = writes
    G.FILE_HANDLER.force = false
    if index then
        F[control.opt_callback]{cycle_config = control, to_key = index}
    else
        control.ref_table[key] = value
        control.callback()
    end
    local label = id .. '.' .. key .. '=' .. tostring(value)
    assert(writes == before + 1 and G.FILE_HANDLER.force and saved[id][key] == value, label)
    -- Replace the live table with a detached saved snapshot. Reopening must bind to it.
    G.SETTINGS.morphe_mods = copy(saved)
    local restored = controls(id)[key]
    if index then
        assert(restored.current_option == index and restored.values[key] == value, label)
    else
        assert(restored.ref_table[key] == value, label)
    end
    if key == 'enabled' then assert((F.morphe_enabled(id) ~= nil) == value, label) end
end

local ids, seen = {}, {}
for _, row in ipairs(G.UIDEF.morphe_mods().nodes) do
    for _, button in ipairs(row.nodes) do
        if button.id then
            assert(not seen[button.id], button.id)
            seen[button.id] = true
            ids[#ids + 1] = button.id
        end
    end
end

local choices = {}
for _, id in ipairs(ids) do
    local menu = controls(id)
    assert(not menu.enabled.ref_table.enabled, id)
    change(id, 'enabled', true)
    choices[id] = {}
    for key, control in pairs(menu) do
        if control.choices then
            choices[id][key] = control.choices
            assert(#control.choices > 0 and #control.options == #control.choices)
            for i, value in ipairs(control.choices) do change(id, key, value, i) end
            change(id, key, control.choices[control.current_option], control.current_option)
        elseif key ~= 'enabled' then
            local initial = control.ref_table[key]
            assert(type(initial) == 'boolean')
            change(id, key, not initial)
            change(id, key, initial)
        end
    end
    change(id, 'enabled', false)
    for _, other in ipairs(ids) do assert(not F.morphe_enabled(other), other) end
end
local packs = 0
for id in pairs(G.MORPHE_CONTENT.packs) do
    assert(seen[id], id)
    packs = packs + 1
end
assert(backups == 2 * packs)
print('Saved and restored ' .. writes .. ' settings changes across ' .. #ids .. ' catalog entries')

local options = G.SETTINGS.morphe_mods
local tested = {}
local function test(id, run)
    assert(seen[id] and not tested[id], id)
    tested[id] = true
    local initial = copy(options[id])
    options[id].enabled = true
    run(options[id], choices[id])
    options[id] = initial
    print('PASS ' .. id)
end

test('last_hand', function(o)
    for mask = 0, 7 do
        o.first, o.last, o.discard = mask % 2 == 1, mask % 4 >= 2, mask >= 4
        for left = 0, 3 do
            for played = 0, 1 do
                G.GAME.current_round = {hands_left = left, hands_played = played, discards_used = played}
                local buttons = create_UIBox_buttons().nodes
                local play = left > 0 and (left == 1 and o.last and 'Last Hand'
                    or played == 0 and o.first and 'First Hand') or 'Play'
                local discard = left > 0 and played == 0 and o.discard and '1st Discard' or 'Discard'
                assert(buttons[2].nodes[1].nodes[1].config.ref_table.current == play)
                assert(buttons[1].nodes[1].nodes[1].config.ref_table.current == discard)
            end
        end
    end
end)

test('wheel', function(o, menu)
    for _, odds in ipairs(menu.odds) do
        o.odds = odds
        assert(F.morphe_wheel(9) == odds)
    end
    o.enabled = false
    assert(F.morphe_wheel(9) == 9)
end)

test('easy', function(o, menu)
    for key, values in pairs(menu) do
        for _, value in ipairs(values) do
            o[key] = value
            local game = {starting_params = {}}
            F.morphe_start(game)
            for k in pairs(menu) do assert(game.starting_params[k] == o[k], k) end
        end
    end
end)

test('slots', function(o, menu)
    for _, easy in ipairs({true, false}) do
        options.easy.enabled = easy
        for _, j in ipairs(menu.joker_slots) do
            for _, c in ipairs(menu.consumable_slots) do
                o.joker_slots, o.consumable_slots = j, c
                local game = {starting_params = {joker_slots = 3, consumable_slots = 1}}
                F.morphe_start(game)
                for key in pairs(menu) do
                    local base = key == 'joker_slots' and 3 or 1
                    local expected = type(o[key]) == 'number' and o[key] or easy and options.easy[key] or base
                    assert(game.starting_params[key] == expected)
                    assert(((game.morphe_unlimited or {})[key] == true) == (o[key] == 'Unlimited'))
                end
            end
        end
    end
end)

test('handy', function(o)
    local time, sales, uses = 0, 0, 0
    love.timer.getTime = function() return time end
    F.sell_card = function() sales = sales + 1 end
    local function tap(area, delay, allowed)
        local card = {area = area, swipe_up = function() uses = uses + 1 end,
            can_sell_card = function() return allowed end}
        Card.single_tap(card)
        time = time + delay
        Card.single_tap(card)
    end
    G.jokers = {}
    tap(G.jokers, 0, true)
    o.sell = true
    tap(G.jokers, 0, false)
    tap(G.jokers, 0.4, true)
    assert(sales == 0)
    tap(G.jokers, 0.2, true)
    assert(sales == 1)
    for _, key in ipairs({'shop_jokers', 'shop_booster', 'shop_vouchers', 'consumeables', 'pack_cards'}) do
        G[key] = {}
        tap(G[key], 0.1)
    end
    G.SETTINGS.paused = true
    tap(G.shop_jokers, 0)
    G.SETTINGS.paused, G.CONTROLLER.locked = false, true
    tap(G.shop_jokers, 0)
    G.CONTROLLER.locked, G.GAME.STOP_USE = false, 1
    tap(G.shop_jokers, 0)
    G.GAME.STOP_USE, o.enabled = 0, false
    tap(G.shop_jokers, 0)
    assert(uses == 5)
end)

test('first_shop', function(o)
    G.P_CENTERS.custom = {set = 'Joker', unlocked = true}
    F.morphe_choose_joker{config = {id = 'custom'}}
    assert(saved.first_shop.joker == 'custom')
    local function draw()
        F.morphe_start(G.GAME)
        return F.morphe_shop_card({})
    end
    assert(draw() == 'custom' and F.morphe_shop_card({}) == 'normal')
    G.SETTINGS.tutorial_progress = {forced_shop = true}
    assert(draw() == 'normal')
    G.SETTINGS.tutorial_progress = nil
    G.P_CENTERS.custom.unlocked = false
    assert(draw() == 'normal')
    G.P_CENTERS.custom = nil
    assert(draw() == 'normal')
end)

local function noop() end
local updates, presses, releases, arrows, clock = 0, 0, 0, 0, nil
started = true
G.STAGE, G.STATES.HAND_PLAYED, G.STATE = G.STAGES.RUN, 12, 12
G.TIMERS = {TOTAL = 0}
love.update = function() updates = updates + 1 end
love.draw = noop
love.mousepressed = function() presses = presses + 1 end
love.mousereleased = function() releases = releases + 1 end
love.graphics = setmetatable({
    getDimensions = function() return 800, 360 end,
    getFont = function() return {getHeight = function() return 12 end, getWidth = function() return 60 end} end,
    print = function(value) clock = value end,
    polygon = function() arrows = arrows + 1 end
}, {__index = function() return noop end})
h.load('fast_forward')

test('clock', function(o)
    love.draw()
    assert(clock:match('^%d%d:%d%d$'))
    clock, G.SETTINGS.paused = nil, true
    love.draw()
    assert(not clock)
    G.SETTINGS.paused, G.STAGE = false, 0
    love.draw()
    assert(not clock)
    G.STAGE, o.enabled = G.STAGES.RUN, false
    love.draw()
    assert(not clock)
end)

test('scoring', function(o)
    local function click(x)
        love.mousepressed(x, 180, 1)
        love.mousereleased(x, 180, 1)
    end
    love.draw()
    assert(arrows == 2)
    click(12)
    assert(presses == 1 and releases == 1)
    G.F_MUTE = false
    click(740)
    assert(G.F_MUTE and presses == 1 and releases == 1)
    love.update(0)
    assert(updates == 400 and math.abs(G.TIMERS.TOTAL - 120) < 0.001)
    G.STATE = G.STATES.SELECTING_HAND
    love.update(0)
    assert(not G.F_MUTE and updates == 401)
    G.F_MUTE, G.STATE = true, G.STATES.HAND_PLAYED
    love.draw()
    click(740)
    o.enabled = false
    love.update(0)
    love.draw()
    click(740)
    assert(G.F_MUTE and updates == 402 and presses == 2 and releases == 2 and arrows == 4)
end)

test('unlocks', function(o)
    local saves = 0
    Game, Back = {}, {}
    G.save_progress = function() saves = saves + 1 end
    play_sound, set_discover_tallies = noop, noop
    G.UIDEF.challenge_description = function() return {nodes = {{nodes = {}}}} end
    h.load('unlocks')
    local profile = {challenge_progress = {completed = {}}}
    G.PROFILES = {profile}
    local deck = {key = 'deck', unlocked = false}
    G.P_CENTERS.deck, G.P_LOCKED = deck, {deck}
    G.GAME.viewed_back = {effect = {center = deck}, change_to = noop}
    F.morphe_unlock_deck{config = {ref_table = deck}}
    assert(deck.unlocked and #G.P_LOCKED == 0)
    G.SETTINGS.current_setup, G.viewed_stake = 'New Run', 3
    get_deck_win_stake = function() return 0 end
    local stake = {config = {}, states = {}}
    F.morphe_check_stake(stake)
    assert(stake.states.visible)
    F.morphe_unlock_stake(stake)
    F.morphe_check_stake(stake)
    assert(not stake.states.visible and profile.deck_stakes['deck:3'])
    G.CHALLENGES, G.CHALLENGE_PAGE_SIZE = {{id = 'one'}, {id = 'two'}}, 1
    local action = G.UIDEF.challenge_description(2).nodes[1].nodes[1]
    assert(action.button == 'morphe_unlock_challenge' and not profile.challenge_progress.unlocked)
    local panel = {config = {oid = 2, object = {}}}
    G.OVERLAY_MENU.get_UIE_by_ID = function() return panel end
    F.change_challenge_list_page = function(e) assert(e.cycle_config.current_option == 2) end
    F.morphe_unlock_challenge{config = action, UIBox = {}}
    assert(not profile.challenge_progress.unlocked)
    F.morphe_unlock_challenge{config = action, UIBox = panel.config.object}
    assert(profile.challenge_progress.unlocked.two and not next(profile.challenge_progress.completed))
    F.your_collection_tags, F.your_collection_blinds = noop, noop
    G.P_TAGS, G.P_BLINDS = {tag = {key = 'tag'}}, {blind = {key = 'blind'}}
    for category, item in pairs({tags = G.P_TAGS.tag, blinds = G.P_BLINDS.blind}) do
        F.morphe_unlock_icon{config = G.UIDEF.morphe_icon({}, item, category).nodes[2]}
        assert(item.discovered and item.unlocked == nil)
    end
    G.your_collection = {}
    for _, set in ipairs({'Joker', 'Booster', 'Voucher', 'Tarot', 'Planet', 'Spectral', 'Edition', 'Seal'}) do
        local item = {key = 'c_test', set = set, unlocked = false}
        local card = {area = {config = {collection = true}}, config = {center = item},
            children = {morphe_unlock = {remove = noop}, center = {remove = noop}},
            juice_up = noop, set_sprites = noop, set_edition = noop}
        if set == 'Seal' then
            G.P_SEALS, card.seal, card.area = {c_test = item}, item.key, G.your_collection
        else
            G.P_CENTERS[item.key] = item
        end
        F.morphe_unlock_card{config = {ref_table = card}}
        assert(item.unlocked and item.discovered and not card.children.morphe_unlock, set)
    end
    assert(saves == 13)
end)

-- These scenarios need either the catalog's game state or the actual injected Lua.
local separate = {
    undo = 'undo.lua',
    lock = 'catalog.lua', boss = 'catalog.lua', suits = 'catalog.lua', pocket_grove = 'catalog.lua',
    seed = 'apk.lua', planets = 'apk.lua', cash = 'apk.lua', hermit = 'apk.lua'
}
for _, id in ipairs(ids) do assert(tested[id] or separate[id], 'Add a gameplay test for ' .. id) end
for id in pairs(separate) do assert(seen[id], 'Missing mod: ' .. id) end
