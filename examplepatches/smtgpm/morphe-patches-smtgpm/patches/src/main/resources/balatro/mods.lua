-- Settings store stable IDs and raw values. Labels and the order of the catalog can change.
local function range(first, last)
    local values = {}
    for i = first, last do values[#values + 1] = i end
    return values
end

local function jokers()
    local choices = {}
    for _, joker in ipairs(G.P_CENTER_POOLS.Joker) do
        if joker.unlocked and not joker.demo and not joker.wip then
            choices[#choices + 1] = joker.key
        end
    end
    return choices
end

local function joker_name(key)
    return localize{type = 'name_text', set = 'Joker', key = key}
end

local last_hand = {
    id = 'last_hand',
    name = 'LastHand',
    preview = 'morphe-last-hand.png',
    description = {
        'See when you are playing the first or last hand of a round.',
        'With one hand left, Last Hand takes priority.'
    },
    options = {
        {key = 'first', label = 'First hand', default = true},
        {key = 'last', label = 'Last hand', default = true},
        {key = 'discard', label = 'First discard', default = false}
    }
}
local mods = {
    last_hand,
    {id = 'scoring', name = 'Fast-forward scoring', description = {
        'Tap the blue arrows during scoring to finish the hand faster.',
        'The game still calculates every card and Joker effect.'
    }},
    {id = 'cash', name = 'Faster Cash Out', description = {
        'Speed up the money count at the end of each round.'
    }},
    {id = 'planets', name = 'Faster Planet Cards', description = {
        'Skip the level-up animation when using a Planet card.'
    }},
    {id = 'seed', name = 'Always Show Seed', description = {
        'View and copy your seed from Options during any run.'
    }},
    {id = 'clock', name = 'System Clock', description = {
        'Show local time in the top right during a run.'
    }},
    {id = 'first_shop', name = 'Choose First Shop Joker', description = {
        'Choose an unlocked Joker for the first shop of a new run.',
        'Tutorial shops and banned cards keep their usual rules.'
    }, options = {
        {key = 'joker', default = 'j_joker', choices = jokers, format = joker_name}
    }},
    {id = 'lock', name = 'Lock the Deal', description = {
        'Tap a price in the main shop row to lock or release a card.',
        'Green prices keep their cards through rerolls and new shops.',
        'Turning this off releases all locks.'
    }},
    {id = 'hermit', name = 'Uncap Hermit', description = {
        'The Hermit doubles positive cash without the $20 limit.'
    }},
    {id = 'wheel', name = 'Easier Wheel of Fortune', description = {
        'Set the base chance of adding an edition to a Joker.',
        'Probability bonuses still apply.'
    }, options = {
        {key = 'odds', default = 2, choices = {4, 3, 2, 1},
            format = function(n) return '1 in ' .. n end}
    }},
    {id = 'handy', name = 'Handy', description = {
        'Double-tap to buy, use a consumable or select a pack card.',
        'Double-tap a hand card to select matching ranks.',
        'Optional quick selling applies only to owned Jokers.'
    }, options = {
        {key = 'sell', label = 'Double-tap to sell', default = false}
    }},
    {id = 'easy', name = 'Easy Mode', description = {
        'Base values for new runs, before deck and stake effects.'
    }, options = {
        {key = 'dollars', label = 'Money', default = 4,
            choices = {0, 1, 2, 3, 4, 5, 10, 15, 20, 25, 50, 100, 250, 500, 1000}},
        {key = 'hands', label = 'Hands', default = 4, choices = range(1, 20)},
        {key = 'discards', label = 'Discards', default = 3, choices = range(0, 20)},
        {key = 'joker_slots', label = 'Joker slots', default = 5, choices = range(1, 15)},
        {key = 'consumable_slots', label = 'Consumable slots', default = 2, choices = range(1, 10)}
    }}
}

local function settings(mod)
    G.SETTINGS.morphe_mods = G.SETTINGS.morphe_mods or {}
    local values = G.SETTINGS.morphe_mods[mod.id]
    if not values then
        values = {enabled = false}
        G.SETTINGS.morphe_mods[mod.id] = values
    end
    for _, option in ipairs(mod.options or {}) do
        if values[option.key] == nil then values[option.key] = option.default end
    end
    return values
end

local function enabled(id)
    local all = G.SETTINGS and G.SETTINGS.morphe_mods
    local entry = all and all[id]
    return entry and entry.enabled and entry or nil
end

G.FUNCS.morphe_enabled = enabled

local function action_label(label, round, values)
    if values.enabled and round and round.hands_left and round.hands_left > 0 then
        if label.play then
            if values.last and round.hands_left == 1 then return 'Last Hand' end
            if values.first and round.hands_played == 0 then return 'First Hand' end
        elseif values.discard and round.discards_used == 0 then
            return '1st Discard'
        end
    end
    return label.normal
end

G.FUNCS.morphe_action_label = function(e)
    G.FUNCS.set_button_pip(e)
    local label = e.config.ref_table
    label.current = action_label(label, G.GAME.current_round, label.values)
end

-- Keep the game's localized labels and controller bindings on the original buttons.
local action_buttons = create_UIBox_buttons
function create_UIBox_buttons(...)
    local box = action_buttons(...)
    local values = settings(last_hand)
    for _, button in ipairs(box.nodes) do
        local id = button.config.id
        if id == 'play_button' or id == 'discard_button' then
            local config = button.nodes[1].nodes[1].config
            config.ref_table = {normal = config.text, play = id == 'play_button', values = values}
            config.ref_table.current = action_label(config.ref_table, G.GAME.current_round, values)
            config.ref_value = 'current'
            config.func = 'morphe_action_label'
        end
    end
    return box
end

local function page(nodes)
    return {n = G.UIT.ROOT, config = {align = 'cm', padding = 0.12, colour = G.C.CLEAR}, nodes = nodes}
end

local function line(text, scale)
    return {n = G.UIT.R, config = {align = 'cm'}, nodes = {
        {n = G.UIT.T, config = {text = text, scale = scale, colour = G.C.WHITE}}
    }}
end

local function save()
    G:save_settings()
    G.FILE_HANDLER.force = true
end

local function preview(name)
    if not name then return end
    local atlas = G.ASSET_ATLAS[name]
    if not atlas then
        local ok, image = pcall(love.graphics.newImage, name)
        if not ok then return end
        local width, height = image:getDimensions()
        atlas = {name = name, image = image, px = width, py = height}
        G.ASSET_ATLAS[name] = atlas
    end
    local sprite = Sprite(0, 0, 8, 8 * atlas.py / atlas.px, atlas, {x = 0, y = 0})
    sprite.states.collide.can = false
    return {n = G.UIT.R, config = {align = 'cm'}, nodes = {
        {n = G.UIT.O, config = {object = sprite}}
    }}
end

G.FUNCS.morphe_choice = function(e)
    local cycle = e.cycle_config
    cycle.values[cycle.key] = cycle.choices[e.to_key]
    save()
end

local function option_control(option, values)
    if not option.choices then
        return create_toggle{label = option.label, ref_table = values, ref_value = option.key,
            callback = save, scale = 0.8, w = 5}
    end
    local choices = type(option.choices) == 'function' and option.choices() or option.choices
    local labels, current = {}, 1
    for i, value in ipairs(choices) do
        labels[i] = option.format and option.format(value) or option.label .. '  ' .. value
        if values[option.key] == value then current = i end
    end
    if #choices == 0 then return line('No choices available', 0.35) end
    return {n = G.UIT.R, config = {align = 'cm'}, nodes = {
        create_option_cycle{options = labels, current_option = current, opt_callback = 'morphe_choice',
            values = values, key = option.key, choices = choices, w = 7, h = 0.6,
            no_pips = true, scale = 0.78, text_scale = 0.47}
    }}
end

local function details(mod)
    local values = settings(mod)
    local nodes = {line(mod.name, 0.55)}
    for _, text in ipairs(mod.description) do nodes[#nodes + 1] = line(text, 0.36) end
    nodes[#nodes + 1] = preview(mod.preview)
    nodes[#nodes + 1] = create_toggle{
        label = 'Enable', ref_table = values, ref_value = 'enabled', scale = 0.8, w = 5,
        callback = function()
            if mod.id == 'lock' and not values.enabled then G.FUNCS.morphe_release_locks() end
            save()
        end
    }
    for _, option in ipairs(mod.options or {}) do
        nodes[#nodes + 1] = option_control(option, values)
    end
    return page(nodes)
end

-- A tab change also closes the details page when the player goes straight to another tab.
local change_tab = G.FUNCS.change_tab
G.FUNCS.change_tab = function(e)
    local menu = e and e.UIBox
    local back = menu and menu.morphe_back
    if back then
        back.config.id, back.config.button = 'overlay_menu_back_button', 'options'
        menu.morphe_back = nil
    end
    return change_tab(e)
end

local function show(definition, mod)
    G.FUNCS.change_tab{UIBox = G.OVERLAY_MENU, config = {ref_table = {
        tab_definition_function = definition, tab_definition_function_args = mod
    }}}
end

G.FUNCS.morphe_mod_list = function()
    show(G.UIDEF.morphe_mods)
end

G.FUNCS.morphe_mod_details = function(e)
    for _, mod in ipairs(mods) do
        if mod.id == e.config.id then
            show(details, mod)
            local menu = G.OVERLAY_MENU
            local back = menu:get_UIE_by_ID('overlay_menu_back_button')
            -- The normal Back ID pops a controller layer. Details stay within the same overlay.
            back.config.id, back.config.button = 'morphe_back', 'morphe_mod_list'
            menu.morphe_back = back
            return
        end
    end
end

G.UIDEF.morphe_mods = function()
    local nodes = {}
    for i, mod in ipairs(mods) do
        if i % 2 == 1 then
            nodes[#nodes + 1] = {n = G.UIT.R, config = {align = 'cm', padding = 0.06}, nodes = {}}
        end
        local row = nodes[#nodes].nodes
        row[#row + 1] = UIBox_button{
            label = {mod.name}, id = mod.id, col = true, scale = 0.43,
            button = 'morphe_mod_details', minw = 6, minh = 0.86,
            colour = enabled(mod.id) and G.C.GREEN or G.C.BLUE
        }
    end
    nodes[#nodes + 1] = line('Green = enabled     Blue = disabled', 0.33)
    return page(nodes)
end
