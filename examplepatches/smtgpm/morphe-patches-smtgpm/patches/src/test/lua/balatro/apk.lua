-- Read the actual injected expressions from a local test build. Only expose the
-- game stubs and functions needed by these expressions to the loaded Lua.
local h = dofile('src/test/lua/balatro/harness.lua')
local F = G.FUNCS
local function read(name)
    local file = assert(io.open(arg[1] .. '/' .. name .. '.lua'))
    local text = file:read('*a'):gsub('\r\n', '\n')
    file:close()
    return text
end

local payout, instant
local env = {
    G = G, self = G, math = math, current_seed = 'TEST123',
    ease_dollars = function(value) payout = value end,
    level_up_hand = function(_, hand, value)
        assert(hand == 'Pair')
        instant = value
    end
}
local function hook(id, source)
    return assert(load(assert(source, 'Missing ' .. id), id, 't', env))
end
local card = read('card')
local cash = hook('cash', read('game'):match("(if self.STATE == self.STATES.ROUND_EVAL and not self.SETTINGS.paused%s+and G.FUNCS.morphe_enabled%('cash'%)[^\n]+)"))
local hermit = hook('hermit', card:match("(ease_dollars%([^\n]*morphe_enabled%('hermit'%)[^\n]+)"))
local planet = hook('planets', card:match("(level_up_hand%([^\n]*morphe_enabled%('planets'%)[^\n]+)"))
local seed = hook('seed', 'return ' .. assert(read('UI_definitions'):match("(%(G.GAME.seeded or G.FUNCS.morphe_enabled%('seed'%)[^,]+),")))
for _, id in ipairs({'seed', 'cash', 'planets', 'hermit'}) do F.morphe_mod_details{config = {id = id}} end
G.ability = {extra = 20, consumeable = {hand_type = 'Pair'}}
G.STATES.ROUND_EVAL = 8
for mask = 0, 15 do
    local mods = G.SETTINGS.morphe_mods
    for i, id in ipairs({'seed', 'cash', 'planets', 'hermit'}) do
        mods[id].enabled = math.floor(mask / 2 ^ (i - 1)) % 2 == 1
    end
    for _, flag in ipairs({true, false}) do
        G.GAME.seeded = flag
        assert(seed() == ((flag or mods.seed.enabled) and 'TEST123' or nil))
        G.SETTINGS.paused = flag
        for _, state in ipairs({8, 1}) do
            G.STATE, G.SPEEDFACTOR = state, 2
            cash()
            assert(G.SPEEDFACTOR == (mods.cash.enabled and state == 8 and not flag and 8 or 2))
        end
    end
    for _, amount in ipairs({-4, 0, 10, 20, 100}) do
        G.GAME.dollars = amount
        payout = nil
        hermit()
        assert(payout == math.max(0, mods.hermit.enabled and amount or math.min(20, amount)))
    end
    instant = nil
    planet()
    assert(instant == mods.planets.enabled)
end
print('PASS patched seed, cash out, planet and Hermit behavior')
-- Test the compiled card dispatch, including both the loader and Pocket Grove.
local function noop() end
local methods = {can_calculate = function(self) return not self.debuff end}
env.Card, env.localize, env.type, env.ipairs, env.next = methods, localize, type, ipairs, next
env.stop_use = noop
env.SMODS = {
    custom_debuff_handling = {}, Sticker = {obj_buffer = {}}, optional_features = {},
    get_card_areas = function() return {G.jokers} end,
    calculate_retriggers = function() return {} end
}
hook('calculate_joker', card:match('(function Card:calculate_joker.-)\nfunction Card:is_suit'))()
hook('consumables', card:match('(function Card:use_consumeable.-)\nfunction Card:check_use'))()
hook('eval_card', read('common_events'):match('(function eval_card.-\nend)'))()

G.jokers = {cards = {}}
G.GAME.used_jokers, G.GAME.round = {}, 1
G.SETTINGS.morphe_mods.pocket_grove = {enabled = true}
G.MORPHE_CONTENT.start(G.GAME, false)
assert(G.MORPHE_CONTENT.shop_pack(2) == 'p_morphe_grove')
local function make(center, key)
    return setmetatable({
        area = G.jokers, config = {center_key = key, center = center},
        ability = {set = center.set or 'Joker', name = center.name, mult = center.config.mult or 0, x_mult = 1,
            t_mult = 0, t_chips = 0,
            extra = center.config.extra, consumeable = center.consumeable and {}},
        set_sprites = noop, set_cost = noop, juice_up = noop
    }, {__index = methods})
end
local function score(joker, key, expected)
    local context = {cardarea = G.jokers, scoring_hand = {}, joker_main = true}
    local result = env.eval_card(joker, context)
    assert(result.jokers and result.jokers[key] == expected, joker.config.center_key)
    joker.debuff = true
    assert(not env.eval_card(joker, context).jokers)
    joker.debuff = false
end

local moss = make(G.P_CENTERS.j_morphe_mossling, 'j_morphe_mossling')
G.jokers.cards[1] = moss
score(moss, 'mult_mod', 4)
local dew = make(G.P_CENTERS.c_morphe_sun_dew, 'c_morphe_sun_dew')
assert(dew:can_use_consumeable(true, true))
dew:use_consumeable(nil, dew)
assert(moss.config.center_key == 'j_morphe_bloomhorn')
score(moss, 'mult_mod', 12)
print('PASS Pocket Grove Joker scoring and Sun Dew evolution')
if arg[2] ~= 'pokermon' then return end

local pokemon = read('pokejokers_01')
local function basic(name)
    local definition = assert(pokemon:match('local ' .. name .. '%s*=%s*({.-\n})'))
    local center = hook(name, 'return ' .. definition)()
    return make(center, 'j_poke_' .. name)
end
score(basic('caterpie'), 'mult_mod', 3)
score(basic('weedle'), 'chip_mod', 20)
local allowed = false
local item = make({consumeable = true, config = {}, can_use = function() return allowed end}, 'test')
assert(not item:can_use_consumeable(true, true))
allowed = true
assert(item:can_use_consumeable(true, true))
print('PASS Pokermon Joker scoring and consumable eligibility')

-- Run the upstream settings builders with the same config table used by the adapter.
local config = assert(load(read('config'), 'config', 't', {}))()
local mod = {path = 'test', config = config}
local overlay, saved, spriteWrites = nil, {}, 0
local function identity(t) return t end
SMODS = {current_mod = mod, Mods = {Pokermon = mod}, get_atlas = function() return true end,
    save_mod_config = function(m)
        assert(m == mod)
        for key, value in pairs(m.config) do saved[key] = value end
        return true
    end}
F.overlay_menu = function(e) overlay = e.definition end
create_UIBox_settings = identity
love.filesystem = {getInfo = function() return true end}
MORPHE_POKE_ACTIVE = true
h.load('mods')
local ui = read('pokeui')
local menu = {
    G = G, SMODS = SMODS, pokermon_config = config, localize = identity,
    create_toggle = function(t) t.config = {}; return t end,
    create_UIBox_generic_options = identity, UIBox_button = identity, create_option_cycle = identity,
    ipairs = ipairs, string = string, STR_PACK = identity,
    NFS = {write = function(_, value) assert(value == config); spriteWrites = spriteWrites + 1 end}
}
local builders = assert(ui:match('^(.-)SMODS.current_mod.config_tab'))
local sprites = assert(ui:match('(G.FUNCS.pokermon_upd_sprite_setting = function.-)poke_input_manager:add_listener'))
assert(load(builders .. '\n' .. sprites, 'Pokermon settings', 't', menu))()
F.morphe_mod_details{config = {id = 'pokermon'}}
local groups, count = {}, 0
for _, row in ipairs(h.detail().nodes) do
    for _, button in ipairs(row.nodes or {}) do
        if button.button == 'morphe_poke_group' then groups[#groups + 1] = button end
    end
end
assert(#groups == 6)
local function open(button)
    F.morphe_poke_group{config = button}
    assert(overlay.back_func == 'morphe_poke_back')
    return overlay.contents[1].nodes
end
for i, button in ipairs(groups) do
    local controls = open(button)
    local total = 0
    for _, control in ipairs(controls) do
        local key = control.ref_value
        if key then
            assert(control.ref_table == config)
            local initial = not not config[key]
            for _, value in ipairs({not initial, initial}) do
                open(button)
                control.ref_table[key] = value
                F.morphe_poke_back()
                assert(saved[key] == value, key)
                assert(G.MORPHE_RELOAD == (i > 3 and value ~= initial), key)
            end
            total, count = total + 1, count + 1
        elseif control.opt_callback then
            local initial = config.pokemon_spritesheet_id
            for index in ipairs(control.options) do
                open(button)
                config.pokemon_spritesheet_overrides = {test = 'old'}
                F[control.opt_callback]{to_key = index}
                F.morphe_poke_back()
                assert(saved.pokemon_spritesheet_id == index and not next(saved.pokemon_spritesheet_overrides))
                assert(G.MORPHE_RELOAD == (index ~= initial))
            end
        end
    end
    assert(total > 0, button.label[1])
end
local center = {name = 'test', atlas = 'poke_AtlasJokersBasicNatdex'}
menu.PokemonSprites = {test = {base = {pos = {x = 0, y = 0}}, alts = {AtlasJokersSeriesA = {}}}}
for _, prefix in ipairs({'AtlasJokersSeriesA', 'AtlasJokersBasic'}) do
    F.pokemon_toggle_sprite{config = {center = center}, set_sprites = identity}
    assert(config.pokemon_spritesheet_overrides.test == prefix)
end
assert(spriteWrites == 4)
print('PASS six Pokermon groups, ' .. count .. ' toggles, sprite sheets and individual overrides')
