local harness = dofile('src/test/lua/balatro/harness.lua')
local load_mod, back, F = harness.load, harness.back, G.FUNCS
local function noop() end
local detail = harness.detail

local function listed(id)
    for _, row in ipairs(detail().nodes) do
        for _, button in ipairs(row.nodes or {}) do
            if button.id == id then return true end
        end
    end
    return false
end

local ids = {}
for _, row in ipairs(G.UIDEF.morphe_mods().nodes) do
    for _, button in ipairs(row.nodes) do
        if button.id then
            F.morphe_mod_details{config = button}
            assert(button.label[1]:find(detail().nodes[1].nodes[1].config.text, 1, true))
            assert(not F.morphe_enabled(button.id))
            assert(back.config.button == 'morphe_mod_list')
            F[back.config.button]()
            assert(listed(button.id))
            assert(back.config.button == 'options' and back.config.id == 'overlay_menu_back_button')
            ids[#ids + 1] = button.id
        end
    end
end
assert(#ids > 0)
local filters = detail().nodes[1].nodes
local covered = {}
for i = 2, #filters do
    F.morphe_filter{config = filters[i]}
    local category = filters[i].ref_table[1]
    assert(listed('undo') == (category == 'Quality of life' or category == 'Cheats'))
    for _, row in ipairs(detail().nodes) do
        for _, button in ipairs(row.nodes) do
            if button.id then covered[button.id] = true end
        end
    end
end
for _, id in ipairs(ids) do assert(covered[id], id) end
F.morphe_filter{config = filters[1]}
F.morphe_mod_details{config = {id = 'easy'}}
F.change_tab{UIBox = G.OVERLAY_MENU, config = {ref_table = {tab_definition_function = noop}}}
assert(back.config.button == 'options' and back.config.id == 'overlay_menu_back_button')
local options = G.SETTINGS.morphe_mods
-- Paging and searching never change the selected Joker.
local pool = G.P_CENTER_POOLS.Joker
for i = 2, 6 do
    local center = {key = 'test_' .. i, unlocked = true}
    G.P_CENTERS[center.key], pool[i] = center, center
end
F.morphe_mod_details{config = {id = 'first_shop'}}
local row = detail().nodes[#detail().nodes - 2].nodes
assert(#row == 6 and row[1].config.id == 'j_joker')
F.morphe_mod_details{config = row[6]}
assert(detail().nodes[#detail().nodes - 2].nodes[2].config.id == 'test_6')
F.morphe_search{config = {ref_table = {query = 'TEST_3'}}}
row = detail().nodes[#detail().nodes - 2].nodes
assert(#row == 1 and row[1].config.id == 'test_3' and options.first_shop.joker == 'j_joker')
F.morphe_search{config = {ref_table = {query = '['}}}
assert(detail().nodes[#detail().nodes - 1].nodes[1].nodes[1].config.text == 'No matching Jokers')
F[back.config.button]()
for i = 2, 6 do G.P_CENTERS[pool[i].key], pool[i] = nil, nil end
options.easy.dollars = 100
local function check_combination()
    for _, id in ipairs(ids) do assert((F.morphe_enabled(id) ~= nil) == options[id].enabled) end
    local game = {starting_params = {dollars = 4}}
    F.morphe_start(game)
    assert(game.starting_params.dollars == (options.easy.enabled and 100 or 4))
    assert(game.morphe_first_joker == (options.first_shop.enabled and 'j_joker' or nil))
    assert(F.morphe_wheel(4) == (options.wheel.enabled and 2 or 4))
end

-- Keep exhaustive coverage at the current size. For larger catalogs bound runtime
-- by checking pairs, their complements and the all-off/all-on configurations.
if #ids <= 17 then
    for mask = 0, 2 ^ #ids - 1 do
        for i, id in ipairs(ids) do options[id].enabled = math.floor(mask / 2 ^ (i - 1)) % 2 == 1 end
        check_combination()
    end
else
    for _, base in ipairs({false, true}) do
        for _, id in ipairs(ids) do options[id].enabled = base end
        check_combination()
        for i, id in ipairs(ids) do
            options[id].enabled = not base
            check_combination()
            for j = i + 1, #ids do
                options[ids[j]].enabled = not base
                check_combination()
                options[ids[j]].enabled = base
            end
            options[id].enabled = base
        end
    end
end

local shop = {cards = {}, T = {x = 0, y = 0, w = 5}}
G.shop_jokers, G.shop = shop, {}
F.morphe_start(G.GAME)
assert(F.morphe_shop_card(shop) == 'j_joker')
assert(F.morphe_shop_card(shop) == 'normal')
G.GAME.banned_keys.j_joker = true
F.morphe_start(G.GAME)
assert(F.morphe_shop_card(shop) == 'normal')
local card = {area = shop, params = {}, save = function(self) return {params = self.params, save_fields = {center = 'j_joker'}} end}
shop.cards[1] = card
local price = {config = {ref_table = card}}
F.morphe_toggle_lock(price)
F.morphe_price(price)
assert(price.config.colour == G.C.GREEN)
F.toggle_shop()
assert(F.morphe_shop_card(shop).params.morphe_locked)
assert(F.morphe_shop_card(shop) == 'normal')
F.toggle_shop()
F.morphe_release_locks()
assert(not card.params.morphe_locked and not G.GAME.morphe_held)

local hand = {cards = {}, can_highlight = function() return true end,
    add_to_highlighted = function(_, c) c.highlighted = true end}
G.hand = hand
for i, rank in ipairs({7, 9, 7}) do hand.cards[i] = {area = hand, base = {id = rank}} end
Card.single_tap(hand.cards[1])
Card.single_tap(hand.cards[1])
assert(hand.cards[1].highlighted and hand.cards[3].highlighted and not hand.cards[2].highlighted)
G.GAME.current_round = {hands_left = 1, hands_played = 0}
local label = create_UIBox_buttons().nodes[2].nodes[1].nodes[1]
assert(label.config.ref_table.current == 'Last Hand')
options.last_hand.enabled = false
F.morphe_action_label(label)
assert(label.config.ref_table.current == 'Play')
print('Catalog toggles, starting values, shop holds, Handy and LastHand passed')

local content = G.MORPHE_CONTENT
local pack = content.packs.pocket_grove
local game = {round = 1, used_jokers = {}}
G.GAME = game
content.start(game, false)
assert(harness.pixels() > 0 and game.morphe_content.pocket_grove == 1)
assert(content.compatible(game) and content.compatible({}))
assert(not content.compatible{morphe_content = {pocket_grove = 2}})
assert(not content.compatible{morphe_content = {unknown = 1}})
function get_pack() return {key = 'base'} end
assert(content.shop_pack(1) == 'base' and content.shop_pack(2) == pack.booster)
assert(content.choice(pack.booster, 1) == 'j_morphe_mossling')
assert(content.choice(pack.booster, 2) == 'c_morphe_sun_dew')

-- Changing settings must not strand a saved run or add content to a vanilla checkpoint.
options.pocket_grove.enabled = false
content.start(game, true)
assert(G.P_CENTERS.j_morphe_mossling)
local function mossling()
    return {config = {center_key = 'j_morphe_mossling'}, ability = {mult = 4, eternal = true},
        set_sprites = noop, set_cost = noop, juice_up = noop}
end
local left, right = mossling(), mossling()
G.jokers = {cards = {left, right}}
local dew = content.cards.c_morphe_sun_dew.use
dew()
assert(left.config.center_key == 'j_morphe_bloomhorn' and left.ability.mult == 12)
assert(left.ability.eternal and right.ability.mult == 4)
dew()
local dollars
function ease_dollars(value) dollars = value end
dew()
assert(dollars == 6 and right.ability.mult == 12)
content.start({}, false)
assert(not G.P_CENTERS.j_morphe_bloomhorn)
options.pocket_grove.enabled = true
content.start({}, true)
assert(not G.P_CENTERS.p_morphe_grove)
F.morphe_mod_details{config = {id = pack.id}}
local function previews() return detail().nodes[#detail().nodes - 2].nodes end
for i, card in ipairs(pack.cards) do
    F.morphe_inspect(previews()[i])
    local description = detail().nodes[#detail().nodes]
    assert(description.key == card.key and description.set == (card.choices and 'Other' or card.center.set))
    F[back.config.button](back)
    assert(back.config.button == 'morphe_mod_list' and not G.P_CENTERS[card.key])
end
pack.cards[5], pack.cards[6] = pack.cards[1], pack.cards[2]
F.morphe_mod_details{config = {id = pack.id}}
F.morphe_mod_details{config = previews()[6]}
F.morphe_inspect(previews()[2])
F[back.config.button](back)
assert(#previews() == 2)
F.morphe_mod_details{config = previews()[1]}
assert(#previews() == 6)
pack.cards[5], pack.cards[6] = nil, nil
local toggle = detail().nodes[#detail().nodes]
options.pocket_grove.enabled = false
F.morphe_backup_content = function() error('write failed') end
toggle.callback()
assert(options.pocket_grove.enabled)
print('Pocket Grove registration, checkpoint isolation, evolution and backup failure passed')

-- A bundled Pokermon build adds one catalog entry without loading Steamodded yet.
local files = {['morphe-poke/main.lua'] = true}
love.filesystem = {
    getInfo = function(key) return files[key] end,
    write = function(key) files[key] = true end,
    remove = function(key) files[key] = nil end
}
load_mod('mods')
local catalog = G.UIDEF.morphe_mods()
F.morphe_filter{config = catalog.nodes[1].nodes[5]}
assert(listed('pokermon'))
F.morphe_mod_details{config = {id = 'pokermon'}}
local function switch(value)
    local control = detail().nodes[#detail().nodes - 1]
    control.ref_table[control.ref_value] = value
    control.callback()
end
switch(true)
assert(G.MORPHE_RELOAD and F.morphe_enabled('pokermon'))
switch(false)
assert(not G.MORPHE_RELOAD and not F.morphe_enabled('pokermon'))
love.filesystem.write = noop
switch(true)
assert(not options.pokermon.enabled and not G.MORPHE_RELOAD)
MORPHE_POKE_ACTIVE = true
F.morphe_mod_details{config = {id = 'pokermon'}}
local groups = {}
for _, node in ipairs(detail().nodes) do
    for _, button in ipairs(node.nodes or {}) do
        if button.button == 'morphe_poke_group' then groups[button.ref_table[2]] = true end
    end
end
assert(groups.energy and groups.joker_pool and groups.misc_no_restart)
assert(groups.content and groups.visual and groups.misc_restart)
F[back.config.button]()
assert(listed('pokermon'))
print('Catalog filters, Pokermon switching, failed writes and native settings groups passed')

options.slots.enabled = true
options.slots.joker_slots, options.slots.consumable_slots = 'Unlimited', 25
G.GAME = {starting_params = {}, current_round = {ancient_card = {suit = 'Hearts'}}}
F.morphe_start(G.GAME)
assert(G.GAME.starting_params.consumable_slots == 25)
options.slots.enabled = false
G.jokers = {cards = {}, config = {card_limit = 5}}
G.consumeables = {cards = {}, config = {card_limit = 25}}
for i = 1, 150 do
    CardArea.update(G.jokers, 0)
    assert(G.jokers.config.card_limit > #G.jokers.cards)
    G.jokers.cards[i] = true
end
CardArea.update(G.consumeables, 0)
assert(G.consumeables.config.card_limit == 25)

local now, labels, column = 0, 0
started, Card.draw, love.draw, prep_draw = true, noop, noop, noop
love.timer.getTime = function() return now end
love.graphics = setmetatable({
    getDimensions = function() return 800, 360 end,
    newQuad = function(x) return x end,
    draw = function(_, quad) column = quad end,
    print = function() labels = labels + 1 end
}, {__index = function() return noop end})
G.LANG = {font = {FONT = {getHeight = function() return 12 end, getWidth = function() return 80 end}}}
G.ASSET_ATLAS.ui_1 = {px = 18, py = 18, image = love.graphics}
G.STAGE, G.STATES.BLIND_SELECT, G.STATE = G.STAGES.RUN, 5, 5
G.P_BLINDS = {a = {}, b = {}}
G.GAME.round_resets = {ante = 1, blind_choices = {Boss = 'a'}}
options.boss.enabled, options.suits.enabled = true, true
load_mod('hints')
love.draw()
assert(labels == 2)
now = 5
love.draw()
assert(labels == 2)
G.GAME.round_resets.blind_choices.Boss = 'b'
love.draw()
assert(labels == 4)
local joker = {area = G.jokers, states = {visible = true}, sprite_facing = 'front',
    config = {center = {key = 'j_ancient'}}, ability = {}, VT = {w = 1, h = 2}}
Card.draw(joker)
assert(column == 0)
G.GAME.current_round.ancient_card.suit = 'Spades'
Card.draw(joker)
assert(column == 54)
column, joker.debuff = nil, true
Card.draw(joker)
assert(column == nil)
print('Extra Slots, rotating suit badges and boss changes passed')

-- Unlock All must be confirmed for the same profile that opened the prompt.
Game, Back = {}, {}
load_mod('unlocks')
local saves = 0
G.save_progress = function() saves = saves + 1 end
play_sound, set_profile_progress, set_discover_tallies = noop, noop, noop
local profile = {name = 'Test', challenge_progress = {completed = {}}}
G.PROFILES = {[1] = profile, [2] = {}}
G.SETTINGS.profile = 1
G.CHALLENGES = {{id = 'one'}, {id = 'two'}}
local pack = {key = 'pack', set = 'Booster', unlocked = false}
local demo = {key = 'demo', demo = true, unlocked = false}
G.P_CENTERS, G.P_LOCKED = {pack = pack, demo = demo}, {pack, demo}
G.P_SEALS, G.P_BLINDS, G.P_TAGS = {blue = {}}, {boss = {}}, {tag = {}}
G.P_CENTER_POOLS.Stake = {1, 2, 3}
G.GAME.viewed_back = {effect = {center = {key = 'deck'}}}
options.unlocks.enabled = false
assert(not F.morphe_unlock_all(profile) and saves == 0)
assert(F.morphe_stake_limit(0) == 1)
options.unlocks.enabled = true
assert(F.morphe_stake_limit(0) == 3)
F.morphe_mod_details{config = {id = 'unlocks'}}
F.morphe_confirm_unlocks()
assert(detail().nodes[#detail().nodes].button == 'morphe_apply_unlocks')
F[back.config.button]()
assert(not profile.all_unlocked and not pack.unlocked and saves == 0)
F.morphe_confirm_unlocks()
local confirm = {config = detail().nodes[#detail().nodes]}
G.SETTINGS.profile = 2
F.morphe_apply_unlocks(confirm)
assert(not G.PROFILES[2].all_unlocked and saves == 0)
G.SETTINGS.profile = 1
F.morphe_apply_unlocks(confirm)
assert(detail().nodes[#detail().nodes].nodes[1].config.text == 'All unlocks saved to this profile.')
assert(saves == 1 and profile.all_unlocked and pack.unlocked and pack.discovered)
assert(G.P_SEALS.blue.discovered and G.P_BLINDS.boss.discovered and G.P_TAGS.tag.discovered)
assert(#G.P_LOCKED == 1 and not demo.unlocked and not demo.discovered)
options.unlocks.enabled = false
assert(F.morphe_stake_limit(0) == 3 and F.morphe_challenge_count() == 2)
assert(not next(profile.challenge_progress.completed))
print('Unlock confirmation, cancellation, profile isolation and saved access passed')
