-- Run from patches/ with a Lua interpreter. No game assets are required.
local resources = 'src/main/resources/balatro/'
local function identity(t) return t end
local function noop() end
local function load_mod(name) dofile(resources .. name .. '.lua') end

G = {
    UIDEF = {}, UIT = {}, C = {WHITE = {}, GREEN = {}, BLUE = {}},
    SETTINGS = {}, ASSET_ATLAS = {}, FILE_HANDLER = {}, save_settings = noop,
    FUNCS = {set_button_pip = noop, toggle_shop = noop}, GAME = {used_jokers = {}, banned_keys = {}, starting_params = {}},
    P_CENTER_POOLS = {Joker = {{key = 'j_joker', unlocked = true}}},
    P_CENTERS = {j_joker = {set = 'Joker', unlocked = true}},
    CONTROLLER = {}, STATES = {SELECTING_HAND = 1}, STATE = 1
}
love = {graphics = {}, timer = {getTime = function() return 1 end}}
Card = setmetatable({single_tap = noop}, {
    __call = function() return {hard_set_T = noop, load = function(self, data) self.params = data.params end} end
})
UIBox_button, create_toggle, create_option_cycle = identity, identity, identity
create_shop_card_ui, save_run = noop, noop
function localize(t) return t.key end
function create_card(_, _, _, _, _, _, key) return key end
function create_card_for_shop() return 'normal' end
function create_UIBox_buttons()
    local function button(id, text)
        return {config = {id = id}, nodes = {{nodes = {{config = {text = text}}}}}}
    end
    return {nodes = {button('discard_button', 'Discard'), button('play_button', 'Play')}}
end

local F = G.FUNCS
local detail
function F.change_tab(e)
    local tab = e.config.ref_table
    detail = tab.tab_definition_function(tab.tab_definition_function_args)
end

local back = {config = {id = 'overlay_menu_back_button', button = 'options'}}
G.OVERLAY_MENU = {get_UIE_by_ID = function(_, id)
    assert(id == back.config.id)
    return back
end}
load_mod('mods')
load_mod('gameplay')

local ids = {}
for _, row in ipairs(G.UIDEF.morphe_mods().nodes) do
    for _, button in ipairs(row.nodes) do
        if button.id then
            F.morphe_mod_details{config = button}
            assert(detail.nodes[1].nodes[1].config.text == button.label[1])
            assert(not F.morphe_enabled(button.id))
            assert(back.config.button == 'morphe_mod_list')
            F[back.config.button]()
            assert(detail.nodes[1].nodes[1].id == 'last_hand')
            assert(back.config.button == 'options' and back.config.id == 'overlay_menu_back_button')
            ids[#ids + 1] = button.id
        end
    end
end
assert(#ids == 12)
F.morphe_mod_details{config = {id = 'easy'}}
F.change_tab{UIBox = G.OVERLAY_MENU, config = {ref_table = {tab_definition_function = noop}}}
assert(back.config.button == 'options' and back.config.id == 'overlay_menu_back_button')
local options = G.SETTINGS.morphe_mods
options.easy.dollars = 100
for mask = 0, 2 ^ #ids - 1 do
    for i, id in ipairs(ids) do options[id].enabled = math.floor(mask / 2 ^ (i - 1)) % 2 == 1 end
    for _, id in ipairs(ids) do assert((F.morphe_enabled(id) ~= nil) == options[id].enabled) end
    local game = {starting_params = {dollars = 4}}
    F.morphe_start(game)
    assert(game.starting_params.dollars == (options.easy.enabled and 100 or 4))
    assert(game.morphe_first_joker == (options.first_shop.enabled and 'j_joker' or nil))
    assert(F.morphe_wheel(4) == (options.wheel.enabled and 2 or 4))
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
