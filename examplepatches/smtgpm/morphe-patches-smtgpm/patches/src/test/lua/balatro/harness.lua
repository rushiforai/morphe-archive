-- Run from patches/ with a Lua interpreter. No game assets are required.
local resources = 'src/main/resources/balatro/'
local function identity(t) return t end
local function noop() end
local function load_mod(name) dofile(resources .. name .. '.lua') end

G = {
    UIDEF = {}, UIT = {}, C = {WHITE = {}, GREEN = {}, BLUE = {}},
    STAGES = {RUN = 1}, FILES = {}, SETTINGS = {profile = 1}, ASSET_ATLAS = {}, FILE_HANDLER = {}, save_settings = noop,
    FUNCS = {set_button_pip = noop, toggle_shop = noop}, GAME = {used_jokers = {}, banned_keys = {}, starting_params = {}},
    P_CENTER_POOLS = {Joker = {{key = 'j_joker', unlocked = true}}},
    P_CENTERS = {j_joker = {set = 'Joker', unlocked = true}},
    CONTROLLER = {}, STATES = {SELECTING_HAND = 1}, STATE = 1
}
love = {graphics = {}, timer = {getTime = function() return 1 end}}
Card = setmetatable({single_tap = noop}, {
    __call = function() return {hard_set_T = noop, load = function(self, data) self.params = data.params end} end
})
create_text_input = identity
G.ASSET_ATLAS.Joker = {px = 71, py = 95}
UIBox_button, create_toggle, create_option_cycle = identity, identity, identity
create_shop_card_ui, save_run = noop, noop
function localize(t)
    if type(t) == 'string' then return t end
    if t.nodes then t.nodes[1] = {key = t.key, set = t.set} end
    return t.key
end
function desc_from_rows(rows) return rows[1] end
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
local pixels = 0
love.image = {newImageData = function(width, height)
    return {setPixel = function(_, x, y)
        assert(x >= 0 and x < width and y >= 0 and y < height)
        pixels = pixels + 1
    end}
end}
love.graphics.newImage = function() return {setFilter = noop, getDimensions = function() return 20, 10 end} end
function Sprite() return {states = {collide = {}}} end
load_mod('content')
load_mod('grove_art')
load_mod('grove')
load_mod('mods')
CardArea = {update = noop}
load_mod('gameplay')

return {
    load = load_mod, back = back,
    detail = function() return detail end,
    pixels = function() return pixels end
}
