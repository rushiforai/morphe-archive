local function profile()
    return G.PROFILES[G.SETTINGS.profile]
end

local function enabled()
    return not G.FTP_LOCKED and G.FUNCS.morphe_enabled('unlocks')
end

local function save()
    G:save_progress()
    G.FILE_HANDLER.force = true
    play_sound('button')
end

local function hidden(item)
    return enabled() and item and not item.demo and not item.wip
        and (item.unlocked == false or not item.discovered)
end

-- Some entries only have a discovery flag. Do not invent unlock flags for them.
local function reveal(item, pool)
    if not hidden(item) or pool[item.key] ~= item then return false end
    if item.unlocked == false then
        item.unlocked = true
        -- Keep the current deck carousel in its original order until the next profile load.
        for i, locked in ipairs(G.P_LOCKED) do
            if locked == item then
                table.remove(G.P_LOCKED, i)
                break
            end
        end
    end
    item.discovered = true
    item.alerted = true
    set_discover_tallies()
    save()
    return true
end

-- Use the profile's native full-unlock flag without recording wins or challenge completions.
G.FUNCS.morphe_unlock_all = function(target)
    if not enabled() or target ~= profile() then return false end
    for _, pool in ipairs({G.P_CENTERS, G.P_BLINDS, G.P_TAGS, G.P_SEALS}) do
        for _, item in pairs(pool) do
            if not item.demo and not item.wip then
                if item.unlocked == false then item.unlocked = true end
                item.discovered, item.alerted = true, true
            end
        end
    end
    for i = #G.P_LOCKED, 1, -1 do
        if G.P_LOCKED[i].unlocked then table.remove(G.P_LOCKED, i) end
    end
    target.all_unlocked = true
    target.challenges_unlocked = #G.CHALLENGES
    set_profile_progress()
    set_discover_tallies()
    save()
    return true
end

local generate_back = Back.generate_UI
function Back:generate_UI(other, ...)
    local box = generate_back(self, other, ...)
    local center = self.effect.center
    if not other and self == G.GAME.viewed_back and hidden(center) then
        table.insert(box.nodes, UIBox_button{
            label = {'Unlock'}, button = 'morphe_unlock_deck', ref_table = center,
            colour = G.C.GREEN, minw = 2.4, minh = 0.55, scale = 0.35
        })
    end
    return box
end

G.FUNCS.morphe_unlock_deck = function(e)
    local back = G.GAME.viewed_back
    if back.effect.center == e.config.ref_table and reveal(back.effect.center, G.P_CENTERS) then
        back:change_to(back.effect.center)
    end
end

-- The game normally refreshes the name and description only when switching decks.
local function refresh_back(update)
    return function(e)
        local unlocked = G.GAME.viewed_back.effect.center.unlocked
        if e.config.morphe_unlocked ~= nil and e.config.morphe_unlocked ~= unlocked then
            e.config.id = nil
        end
        e.config.morphe_unlocked = unlocked
        update(e)
    end
end
G.FUNCS.RUN_SETUP_check_back = refresh_back(G.FUNCS.RUN_SETUP_check_back)
G.FUNCS.RUN_SETUP_check_back_name = refresh_back(G.FUNCS.RUN_SETUP_check_back_name)

-- A manual stake is specific to one deck. Never insert synthetic wins in deck_usage.
G.FUNCS.morphe_stake_limit = function(max_stake)
    local total = #G.P_CENTER_POOLS.Stake
    local p = profile()
    if enabled() or p.all_unlocked then return total end
    local deck = G.GAME.viewed_back.effect.center
    for i = total, max_stake + 2, -1 do
        if p.deck_stakes and p.deck_stakes[deck.key .. ':' .. i] then return i end
    end
    return math.min(max_stake + 1, total)
end

local function locked_stake()
    if G.forced_stake or not G.GAME.viewed_back then return end
    if G.FTP_LOCKED or G.SETTINGS.current_setup ~= 'New Run' or profile().all_unlocked then return end
    local deck = G.GAME.viewed_back.effect.center
    local stake = G.viewed_stake or 1
    if not deck.unlocked or stake <= get_deck_win_stake(deck.key) + 1 then return end
    local key = deck.key .. ':' .. stake
    if not (profile().deck_stakes or {})[key] then return key end
end

local can_start = G.FUNCS.can_start_run
G.FUNCS.can_start_run = function(e)
    can_start(e)
    if locked_stake() then
        e.config.button = nil
        e.config.colour = G.C.UI.BACKGROUND_INACTIVE
    end
end

-- Keep Play and Unlock in separate touch targets.
G.UIDEF.morphe_stake_button = function()
    return UIBox_button{
        col = true, label = {'Unlock stake'}, button = 'morphe_unlock_stake',
        func = 'morphe_check_stake', colour = G.C.GREEN, minw = 2.5, minh = 0.8, scale = 0.32
    }
end

G.FUNCS.morphe_check_stake = function(e)
    local key = enabled() and locked_stake() or nil
    e.states.visible = key ~= nil
    e.config.button = key and 'morphe_unlock_stake' or nil
    e.config.id = key
end

G.FUNCS.morphe_unlock_stake = function(e)
    local key = enabled() and locked_stake() or nil
    if not key or e.config.id ~= key then return end
    local p = profile()
    p.deck_stakes = p.deck_stakes or {}
    p.deck_stakes[key] = true
    save()
end

local start_setup = G.FUNCS.start_setup_run
G.FUNCS.start_setup_run = function(e)
    if not locked_stake() then return start_setup(e) end
end

-- Keep the game's sequential challenge counter intact for normal progression.
local function available(index)
    local p = profile()
    return p.all_unlocked or index <= (p.challenges_unlocked or 0)
        or (p.challenge_progress.unlocked or {})[G.CHALLENGES[index].id]
end

G.FUNCS.morphe_challenge_count = function()
    if not enabled() and not profile().challenge_progress.unlocked then return profile().challenges_unlocked end
    local count = 0
    for index in ipairs(G.CHALLENGES) do
        if available(index) then count = count + 1 end
    end
    return count
end

local challenges = G.UIDEF.challenges
G.UIDEF.challenges = function(from_game_over)
    local box = challenges(from_game_over)
    if not G.FTP_LOCKED and not profile().challenges_unlocked
        and (enabled() or next(profile().challenge_progress.unlocked or {})) then
        table.insert(box.nodes, UIBox_button{
            id = from_game_over and 'from_game_over' or nil,
            label = {localize('b_new_challenge')}, button = 'challenge_list', minw = 4, scale = 0.4
        })
    end
    return box
end

-- Every row opens a preview. Only the separate action in the preview can change progress.
local challenge_page = G.UIDEF.challenge_list_page
G.UIDEF.challenge_list_page = function(page)
    local box = challenge_page(page)
    if G.FTP_LOCKED then return box end
    for row, item in ipairs(box.nodes) do
        local index = (page or 0) * G.CHALLENGE_PAGE_SIZE + row
        if G.CHALLENGES[index] and index > (profile().challenges_unlocked or 0)
            and (enabled() or available(index)) then
            local open = available(index)
            local name = localize(G.CHALLENGES[index].id, 'challenge_names')
            local original = item.nodes[2].nodes[1].config
            item.nodes[2] = UIBox_button{
                id = index, col = true, minw = 4, minh = 0.6, scale = 0.4,
                label = {open and name or localize('k_locked') .. ' - ' .. name},
                button = 'change_challenge_description', colour = open and G.C.RED or G.C.GREY,
                focus_args = original.focus_args
            }
        end
    end
    return box
end

local description = G.UIDEF.challenge_description
G.UIDEF.challenge_description = function(index, daily, is_row)
    local box = description(index, daily, is_row)
    if daily or is_row or not enabled() or not G.CHALLENGES[index] or available(index) then return box end
    local action = box.nodes[#box.nodes]
    action.nodes = {UIBox_button{
        id = index, label = {'Unlock'}, button = 'morphe_unlock_challenge',
        colour = G.C.GREEN, minw = 9, minh = 0.9, scale = 0.5
    }}
    return box
end

G.FUNCS.morphe_unlock_challenge = function(e)
    local index = e.config.id
    local panel = G.OVERLAY_MENU and G.OVERLAY_MENU:get_UIE_by_ID('challenge_area')
    if not panel or panel.config.oid ~= index or panel.config.object ~= e.UIBox then return end
    if not enabled() or not G.CHALLENGES[index] or available(index) then return end
    local progress = profile().challenge_progress
    progress.unlocked = progress.unlocked or {}
    progress.unlocked[G.CHALLENGES[index].id] = true
    save()
    G.FUNCS.change_challenge_list_page{cycle_config = {current_option = math.ceil(index / G.CHALLENGE_PAGE_SIZE)}}
end

-- The native seal loader only sets true flags. Clear the last profile's flags before reload.
local init_items = Game.init_item_prototypes
function Game:init_item_prototypes(...)
    for _, seal in pairs(self.P_SEALS or {}) do
        seal.discovered, seal.alerted = false, false
    end
    return init_items(self, ...)
end

-- Seals are displayed on base cards. The seal page has a single area, unlike the card grids.
local function collection_item(card)
    if card.seal and card.area == G.your_collection then return G.P_SEALS[card.seal], G.P_SEALS end
    if card.area and card.area.config.collection then return card.config.center, G.P_CENTERS end
end

local set_area = Card.set_card_area
function Card:set_card_area(area)
    set_area(self, area)
    local item = collection_item(self)
    if not hidden(item) or self.children.morphe_unlock then return end
    self.children.morphe_unlock = UIBox{
        definition = {n = G.UIT.ROOT, config = {align = 'cm', colour = G.C.CLEAR}, nodes = {
            UIBox_button{label = {'Unlock'}, button = 'morphe_unlock_card', ref_table = self,
                minw = 1.25, minh = 0.55, scale = 0.29, colour = G.C.GREEN}
        }},
        config = {align = 'bmi', offset = {x = 0, y = -0.07}, parent = self}
    }
end

G.FUNCS.morphe_unlock_card = function(e)
    local card = e.config.ref_table
    local item, pool = collection_item(card)
    if not card.children.morphe_unlock or not reveal(item, pool) then return end
    card.children.morphe_unlock:remove()
    card.children.morphe_unlock = nil
    if pool == G.P_CENTERS then
        card.children.center:remove()
        card.children.center = nil
        card:set_sprites(item)
        if item.set == 'Edition' then card:set_edition({[item.key:sub(3)] = true}, true, true) end
    end
    card:juice_up()
end

-- Tags and blinds are sprites, so give each its own button below the icon.
G.UIDEF.morphe_icon = function(icon, item, category)
    if not hidden(item) then return icon end
    return {n = G.UIT.C, config = {align = 'cm'}, nodes = {
        {n = G.UIT.R, config = {align = 'cm'}, nodes = {icon}},
        UIBox_button{label = {'Unlock'}, button = 'morphe_unlock_icon', id = category,
            ref_table = item, colour = G.C.GREEN, minw = 1.3, minh = 0.5, scale = 0.3}
    }}
end

G.FUNCS.morphe_unlock_icon = function(e)
    local tags = e.config.id == 'tags'
    if not reveal(e.config.ref_table, tags and G.P_TAGS or G.P_BLINDS) then return end
    if tags then G.FUNCS.your_collection_tags() else G.FUNCS.your_collection_blinds() end
end
