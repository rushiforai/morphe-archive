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
    if not G.P_CENTERS[key] then return 'Unavailable' end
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
    {id = 'undo', name = 'Undo', description = {
        'After the redraw, tap Undo to restore your previous',
        'hand and score. Works once per play or discard.',
        'Collection unlocks and career stats stay recorded.'
    }},
    {id = 'suits', name = 'Joker Suit Badges', description = {
        'Shows the current suit on single-suit Jokers.'
    }},
    {id = 'boss', name = 'Boss Blind Reminder', description = {
        'Shows each new boss and its power at blind selection.'
    }},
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
        'Tap a Joker to inspect it before choosing.'
    }, options = {
        {key = 'joker', default = 'j_joker', label = 'Joker'}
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
    {id = 'unlocks', name = 'Unlocks', description = {
        'Show Unlock buttons on decks, stakes, challenge',
        'previews and hidden Collection items, including packs.',
        'Turning this off keeps your saved unlocks.'
    }},
    {id = 'slots', name = 'Extra Slots', description = {
        'Set starting slots for new runs. Default keeps Easy Mode',
        'or deck defaults. Unlimited grows as you collect cards.'
    }, options = {
        {key = 'joker_slots', label = 'Jokers', default = 'Default',
            choices = {'Default', 5, 6, 7, 8, 9, 10, 15, 20, 25, 50, 100, 'Unlimited'}},
        {key = 'consumable_slots', label = 'Consumables', default = 'Default',
            choices = {'Default', 2, 3, 4, 5, 6, 7, 8, 9, 10, 15, 20, 25, 50, 100, 'Unlimited'}}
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

local packs = {}
for _, pack in pairs(G.MORPHE_CONTENT.packs) do packs[#packs + 1] = pack end
table.sort(packs, function(a, b) return a.id < b.id end)
for _, pack in ipairs(packs) do mods[#mods + 1] = pack end

local pokermon = love.filesystem and love.filesystem.getInfo('morphe-poke/main.lua')
local mode_file = 'morphe-pokermon.enabled'
if pokermon then
    mods[#mods + 1] = {
        id = 'pokermon', name = 'Pokermon', description = {
            'Adds evolving Jokers, consumables, decks and packs.',
            'Separate profiles. Close the menu to switch modes.'
        }
    }
end

local function settings(mod)
    G.SETTINGS.morphe_mods = G.SETTINGS.morphe_mods or {}
    local values = G.SETTINGS.morphe_mods[mod.id]
    if not values then
        values = {enabled = false}
        G.SETTINGS.morphe_mods[mod.id] = values
    end
    if mod.id == 'pokermon' then values.enabled = love.filesystem.getInfo(mode_file) ~= nil end
    for _, option in ipairs(mod.options or {}) do
        if values[option.key] == nil then values[option.key] = option.default end
    end
    return values
end

local function enabled(id)
    if id == 'pokermon' then return love.filesystem.getInfo(mode_file) end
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

local page_size = 5

local function card_art(card, atlas, width)
    local sprite = Sprite(0, 0, width, width * atlas.py / atlas.px, atlas, card.center.pos)
    sprite.states.collide.can = false
    return {n = G.UIT.R, config = {align = 'cm'}, nodes = {{n = G.UIT.O, config = {object = sprite}}}}
end

local function joker_picker(view)
    local matches = {}
    local query = view.query:lower()
    for _, key in ipairs(jokers()) do
        if query == '' or joker_name(key):lower():find(query, 1, true) then
            matches[#matches + 1] = key
        end
    end
    local function target(first)
        return {first = first, query = view.query}
    end
    local search = {n = G.UIT.R, config = {align = 'cm', padding = 0.1}, nodes = {
        UIBox_button{label = {'Search'}, col = true, minw = 2, minh = 0.65,
            button = 'morphe_search', ref_table = view},
        create_text_input{w = 5, max_length = 20, prompt_text = 'Joker name', ref_table = view,
            ref_value = 'query', extended_corpus = true, keyboard_offset = -1.6}
    }}
    local nodes = {}
    if #matches == 0 then
        return {{n = G.UIT.R, config = {align = 'cm', minh = 2.8},
            nodes = {line('No matching Jokers', 0.4)}}, search}
    end
    local first = view.first
    local row = {}
    local function arrow(label, index)
        row[#row + 1] = UIBox_button{label = {label}, col = true, minw = 0.7, minh = 1,
            button = 'morphe_mod_details', id = 'first_shop', ref_table = target(index)}
    end
    if first > 1 then arrow('<', first - page_size) end
    for i = first, math.min(first + page_size - 1, #matches) do
        local key = matches[i]
        local center = G.P_CENTERS[key]
        local atlas = G.ASSET_ATLAS[center.atlas or 'Joker'] or G.ASSET_ATLAS.Joker
        row[#row + 1] = {n = G.UIT.C, config = {align = 'cm', button = 'morphe_joker_info',
            hover = true, id = key, ref_table = {id = 'first_shop', ref_table = target(first)}}, nodes = {
                card_art({center = center}, atlas, 1.65)
            }}
    end
    if first + page_size <= #matches then arrow('>', first + page_size) end
    nodes[#nodes + 1] = {n = G.UIT.R, config = {align = 'cm', padding = 0.1}, nodes = row}
    nodes[#nodes + 1] = line('Page ' .. math.ceil(first / page_size)
        .. ' / ' .. math.ceil(#matches / page_size), 0.32)
    -- Draw the keyboard after the card sprites so they cannot cover its keys.
    nodes[#nodes + 1] = search
    return nodes
end

local function card_details(card)
    local center = card.center
    local pack = G.MORPHE_CONTENT.packs[center.atlas]
    local rows = {}
    localize{type = 'descriptions', key = card.key, nodes = rows, vars = {},
        set = center.set == 'Booster' and 'Other' or center.set}
    local rarity = ({'k_common', 'k_uncommon', 'k_rare', 'k_legendary'})[center.rarity]
    local kind = rarity and localize(rarity) .. ' ' .. center.set or center.set
    return page{
        line(card.name, 0.55),
        card_art(card, G.MORPHE_CONTENT.atlas(pack), 2.2),
        line(kind .. '   $' .. center.cost, 0.36),
        desc_from_rows(rows)
    }
end

local function pack_preview(pack, first)
    local atlas = G.MORPHE_CONTENT.atlas(pack)
    local nodes = {}
    local function arrow(label, target)
        nodes[#nodes + 1] = UIBox_button{label = {label}, col = true, minw = 0.7, minh = 1,
            button = 'morphe_mod_details', id = pack.id, ref_table = {first = target}}
    end
    local last = math.min(first + page_size - 1, #pack.cards)
    if first > 1 then arrow('<', first - page_size) end
    for i = first, last do
        local card = pack.cards[i]
        nodes[#nodes + 1] = {n = G.UIT.C, config = {align = 'cm', button = 'morphe_inspect',
            hover = true, id = card.key, ref_table = {first = first}}, nodes = {
            card_art(card, atlas, 1.6), line(card.name, 0.3)
        }}
    end
    if last < #pack.cards then arrow('>', last + 1) end
    return {n = G.UIT.R, config = {align = 'cm', padding = 0.2}, nodes = nodes}
end

-- Both entry points use the same Settings tab. Keep the title shortcut's Back destination.
local function open_catalog(shortcut)
    G.SETTINGS.paused = true
    G.FUNCS.overlay_menu{definition = create_UIBox_settings(true)}
    local menu = G.OVERLAY_MENU
    menu.morphe_shortcut = shortcut
    if shortcut then
        menu:get_UIE_by_ID('overlay_menu_back_button').config.button = 'exit_overlay_menu'
    end
end

G.FUNCS.morphe_open_mods = function()
    open_catalog(true)
end

-- Steamodded supplies its own title button when Pokermon is loaded.
if not MORPHE_POKE_ACTIVE and create_UIBox_main_menu_buttons then
    local main_menu = create_UIBox_main_menu_buttons
    function create_UIBox_main_menu_buttons(...)
        local menu = main_menu(...)
        local row = menu.nodes[1].nodes[2]
        row.nodes[#row.nodes + 1] = UIBox_button{id = 'mods_button', button = 'morphe_open_mods',
            label = {'Mods'}, colour = G.C.BOOSTER, minw = 1.85, minh = 1.55, col = true, scale = 0.54}
        return menu
    end
end

local groups = {
    {'Joker Pool', 'joker_pool'}, {'Energy', 'energy'}, {'Interface', 'misc_no_restart'},
    {'Content', 'content'}, {'Visuals', 'visual'}, {'Discovery', 'misc_restart'}
}

local function poke_controls(nodes)
    if not MORPHE_POKE_ACTIVE then
        nodes[#nodes + 1] = line('Enable and reload to open all Pokermon settings.', 0.35)
        return
    end
    for i, group in ipairs(groups) do
        if i == 1 or i == 4 then
            nodes[#nodes + 1] = line(localize(i == 1 and 'poke_settings_header_norequired'
                or 'poke_settings_header_required'), 0.35)
            nodes[#nodes + 1] = {n = G.UIT.R, config = {align = 'cm', padding = 0.08}, nodes = {}}
        end
        local row = nodes[#nodes].nodes
        row[#row + 1] = UIBox_button{label = {group[1]}, col = true, minw = 3.6, minh = 0.75,
            scale = 0.38, button = 'morphe_poke_group', ref_table = group}
    end
    nodes[#nodes + 1] = UIBox_button{label = {'Steamodded & credits'}, button = 'mods_button',
        minw = 5, minh = 0.6, scale = 0.32, colour = G.C.GREY}
end

-- Pokermon builds its own overlays, including tooltips, callbacks and individual sprite choices.
local poke_origin
local initial = {}
local function restart_settings()
    local config = SMODS.Mods.Pokermon.config
    local changed = false
    for _, key in ipairs({'pokemon_legacy', 'pokemon_aprilfools', 'pokemon_splash', 'pokemon_title',
        'pokemon_altart', 'poke_enable_animations', 'pokemon_spritesheet_id', 'pokemon_discovery'}) do
        if initial[key] == nil then initial[key] = config[key] end
        if initial[key] ~= config[key] then changed = true end
    end
    return changed
end

G.FUNCS.morphe_poke_group = function(e)
    local menu = G.OVERLAY_MENU
    restart_settings()
    menu.morphe_poke = true
    poke_origin = {shortcut = menu.morphe_shortcut, filter = menu.morphe_filter}
    G.FUNCS['pokermon_' .. e.config.ref_table[2]](e)
    G.OVERLAY_MENU.morphe_poke = true
end

G.FUNCS.morphe_poke_back = function()
    if not SMODS.save_mod_config(SMODS.Mods.Pokermon) then
        poke_origin.error = true
    else
        G.MORPHE_RELOAD = not enabled('pokermon') or restart_settings()
    end
    open_catalog(poke_origin.shortcut)
    G.OVERLAY_MENU.morphe_filter = poke_origin.filter
    G.FUNCS.morphe_mod_details{config = {id = 'pokermon', ref_table = poke_origin}}
    poke_origin = nil
end

local function poke_status()
    if G.MORPHE_RELOAD then
        return G.STAGE == G.STAGES.RUN and 'Pending until next launch' or 'Reload pending'
    end
    return MORPHE_POKE_ACTIVE and 'Active' or 'Inactive'
end

local function details(view)
    local mod = view.mod
    local values = settings(mod)
    local nodes = {line(mod.name, 0.55)}
    for _, text in ipairs(mod.description) do nodes[#nodes + 1] = line(text, 0.36) end
    nodes[#nodes + 1] = mod.booster and pack_preview(mod, view.first) or preview(mod.preview)
    if mod.id == 'pokermon' then
        local state = {message = view.error and 'Could not save Pokermon settings.' or poke_status()}
        local row = line(state.message, 0.35)
        row.nodes[1].config.ref_table, row.nodes[1].config.ref_value = state, 'message'
        nodes[#nodes + 1] = row
        nodes[#nodes + 1] = create_toggle{
            label = 'Enable', ref_table = values, ref_value = 'enabled', scale = 0.8, w = 5,
            callback = function()
                local fs = love.filesystem
                if values.enabled then fs.write(mode_file, '1') else fs.remove(mode_file) end
                local actual = fs.getInfo(mode_file) ~= nil
                if actual ~= values.enabled then
                    state.message = 'Could not save this setting.'
                    values.enabled = actual
                    return
                end
                G.MORPHE_RELOAD = actual ~= (MORPHE_POKE_ACTIVE == true) or (actual and restart_settings())
                state.message = poke_status()
            end
        }
        poke_controls(nodes)
        return page(nodes)
    end
    local status
    if mod.booster then
        local active = G.GAME and G.GAME.morphe_content
        local run = G.FILES[G.SETTINGS.profile .. '/save.jkr']
        status = {message = 'Changes apply to new runs. Saved runs keep their packs.'}
        if G.STAGE == G.STAGES.RUN then
            status.message = active and active[mod.id] and 'Active in this run.' or 'Inactive in this run.'
        elseif run and not G.MORPHE_CONTENT.compatible(run.GAME) then
            status.message = 'This save needs a different content pack version.'
        end
        local row = line(status.message, 0.32)
        row.nodes[1].config.ref_table, row.nodes[1].config.ref_value = status, 'message'
        nodes[#nodes + 1] = row
    end
    nodes[#nodes + 1] = create_toggle{
        label = mod.booster and 'New runs' or 'Enable', ref_table = values, ref_value = 'enabled', scale = 0.8, w = 5,
        callback = function()
            if mod.booster then
                if not pcall(G.MORPHE_CONTENT.backup) then
                    values.enabled = not values.enabled
                    status.message = 'Backup failed. No settings changed.'
                    return
                end
                status.message = 'Backup saved. Changes apply to new runs.'
            end
            if mod.id == 'lock' and not values.enabled then G.FUNCS.morphe_release_locks() end
            save()
        end
    }
    if mod.id == 'unlocks' and not G.FTP_LOCKED then
        nodes[#nodes + 1] = UIBox_button{label = {'Unlock All'}, button = 'morphe_confirm_unlocks',
            func = 'morphe_check_unlocks', minw = 4, minh = 0.75}
        if view.unlocked then nodes[#nodes + 1] = line('All unlocks saved to this profile.', 0.38) end
    end
    for _, option in ipairs(mod.options or {}) do
        if option.key == 'joker' then
            nodes[#nodes + 1] = line('Selected for new runs: ' .. joker_name(values.joker), 0.35)
            for _, row in ipairs(joker_picker(view)) do nodes[#nodes + 1] = row end
        else
            nodes[#nodes + 1] = option_control(option, values)
        end
    end
    return page(nodes)
end

-- A tab change also closes the details page when the player goes straight to another tab.
local change_tab = G.FUNCS.change_tab
G.FUNCS.change_tab = function(e)
    local menu = e and e.UIBox
    local back = menu and menu.morphe_back
    if back then
        back.config.id = 'overlay_menu_back_button'
        back.config.button = menu.morphe_shortcut and 'exit_overlay_menu' or 'options'
        menu.morphe_back, menu.morphe_target = nil, nil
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

local function set_back(button, target)
    local menu = G.OVERLAY_MENU
    local back = menu:get_UIE_by_ID('overlay_menu_back_button')
    -- The normal Back ID pops a controller layer. Details stay within the same overlay.
    back.config.id, back.config.button = 'morphe_back', button
    menu.morphe_back, menu.morphe_target = back, target
end

G.FUNCS.morphe_check_unlocks = function(e)
    local active = enabled('unlocks') and not G.FTP_LOCKED
    e.config.button = active and 'morphe_confirm_unlocks' or nil
    e.config.colour = active and G.C.RED or G.C.GREY
end

G.FUNCS.morphe_confirm_unlocks = function()
    if not enabled('unlocks') or G.FTP_LOCKED then return end
    local target = G.PROFILES[G.SETTINGS.profile]
    show(function()
        return page{
            line('Unlock everything?', 0.55),
            line('Profile: ' .. (target.name or tostring(G.SETTINGS.profile)), 0.4),
            line('This permanently disables achievements on this profile.', 0.35),
            line('Turning the mod off cannot undo this change.', 0.35),
            UIBox_button{label = {'Cancel'}, button = 'morphe_mod_details', minw = 5, minh = 0.8},
            -- Separate the destructive action from the previous screen's tap position.
            {n = G.UIT.R, config = {minh = 1.4}, nodes = {}},
            UIBox_button{label = {'Confirm Unlock All'}, button = 'morphe_apply_unlocks',
                ref_table = target, colour = G.C.RED, minw = 5, minh = 0.75}
        }
    end)
    set_back('morphe_mod_details', {id = 'unlocks'})
end

G.FUNCS.morphe_apply_unlocks = function(e)
    if G.FUNCS.morphe_unlock_all(e.config.ref_table) then
        G.OVERLAY_MENU.morphe_target.ref_table = {unlocked = true}
        G.FUNCS.morphe_mod_details(e)
    end
end

G.FUNCS.morphe_search = function(e)
    G.FUNCS.morphe_mod_details{config = {id = 'first_shop', ref_table = {query = e.config.ref_table.query}}}
end

G.FUNCS.morphe_joker_info = function(e)
    local key = e.config.id
    local center = G.P_CENTERS[key]
    local target = e.config.ref_table
    show(function()
        local card = Card(0, 0, G.CARD_W, G.CARD_H, G.P_CARDS.empty, center,
            {bypass_discovery_center = true, bypass_discovery_ui = true})
        local ability = card:generate_UIBox_ability_table()
        card:remove()
        return page{
            line(joker_name(key), 0.5),
            card_art({center = center}, G.ASSET_ATLAS[center.atlas or 'Joker'] or G.ASSET_ATLAS.Joker, 1.7),
            desc_from_rows(ability.main),
            UIBox_button{label = {'Choose'}, button = 'morphe_choose_joker', id = key, minw = 4, minh = 0.7}
        }
    end)
    set_back('morphe_mod_details', target)
end

G.FUNCS.morphe_choose_joker = function(e)
    G.SETTINGS.morphe_mods.first_shop.joker = e.config.id
    save()
    G.FUNCS.morphe_mod_details(e)
end

G.FUNCS.morphe_inspect = function(e)
    local card = G.MORPHE_CONTENT.cards[e.config.id]
    local target = {id = card.center.atlas, ref_table = e.config.ref_table}
    show(card_details, card)
    set_back('morphe_mod_details', target)
end

G.FUNCS.morphe_mod_details = function(e)
    local config = G.OVERLAY_MENU.morphe_target or e.config
    for _, mod in ipairs(mods) do
        if mod.id == config.id then
            local state = config.ref_table or {}
            show(details, {mod = mod, first = state.first or 1, query = state.query or '',
                unlocked = state.unlocked, error = state.error})
            set_back('morphe_mod_list')
            return
        end
    end
end

local categories = {
    {'All'}, {'Quality of life', undo = true, last_hand = true, scoring = true, cash = true, planets = true,
        seed = true, clock = true, handy = true, suits = true, boss = true},
    {'Gameplay', lock = true, first_shop = true},
    {'Cheats', undo = true, hermit = true, wheel = true, easy = true, slots = true, unlocks = true},
    {'Cards & packs', pocket_grove = true, pokermon = true}
}

G.FUNCS.morphe_filter = function(e)
    G.OVERLAY_MENU.morphe_filter = e.config.ref_table
    G.FUNCS.morphe_mod_list()
end

G.UIDEF.morphe_mods = function()
    local filter = G.OVERLAY_MENU and G.OVERLAY_MENU.morphe_filter or categories[1]
    local filters = {}
    for _, category in ipairs(categories) do
        filters[#filters + 1] = UIBox_button{
            label = {category[1]}, col = true, scale = 0.31, minw = 2.45, minh = 0.6,
            button = 'morphe_filter', ref_table = category,
            colour = category == filter and G.C.ORANGE or G.C.GREY
        }
    end
    local nodes = {{n = G.UIT.R, config = {align = 'cm', padding = 0.04}, nodes = filters}}
    local count = 0
    for _, mod in ipairs(mods) do
        if filter == categories[1] or filter[mod.id] then
            if count % 2 == 0 then
                nodes[#nodes + 1] = {n = G.UIT.R, config = {align = 'cm', padding = 0.05}, nodes = {}}
            end
            count = count + 1
            local row = nodes[#nodes].nodes
            row[#row + 1] = UIBox_button{
                label = {mod.name}, id = mod.id, col = true, scale = 0.42,
                button = 'morphe_mod_details', minw = 6, minh = 0.53,
                colour = enabled(mod.id) and G.C.GREEN or G.C.BLUE
            }
        end
    end
    nodes[#nodes + 1] = line('Green = enabled     Blue = disabled', 0.32)
    return page(nodes)
end
