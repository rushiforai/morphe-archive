-- Content is bundled at patch time. A checkpoint stores only pack IDs and versions.
local content = {packs = {}, cards = {}}
G.MORPHE_CONTENT = content

function content.register(pack)
    assert(not content.packs[pack.id], 'Duplicate pack: ' .. pack.id)
    content.packs[pack.id] = pack
    for i, card in ipairs(pack.cards) do
        assert(not content.cards[card.key], 'Duplicate card: ' .. card.key)
        local center = card.center
        center.key, center.name = card.key, card.name
        center.discovered, center.unlocked, center.alerted = true, true, true
        center.omit, center.order = true, 1000 + i
        center.atlas, center.pos = pack.id, {x = i - 1, y = 0}
        content.cards[card.key] = card
    end
end

function content.localize(descriptions)
    for key, card in pairs(content.cards) do
        local set = card.center.set == 'Booster' and 'Other' or card.center.set
        descriptions[set][key] = {name = card.name, text = card.text}
    end
end

-- Keep custom cards out of vanilla collection totals and random pools.
function content.clear(centers)
    if centers then
        for key in pairs(content.cards) do centers[key] = nil end
    end
    content.open_pack = nil
end

function content.compatible(game)
    if type(game) ~= 'table' then return false end
    local versions = game.morphe_content
    if versions == nil then return true end
    if type(versions) ~= 'table' then return false end
    for id, version in pairs(versions) do
        if not content.packs[id] or content.packs[id].version ~= version then return false end
    end
    return true
end

function content.atlas(pack)
    local id = pack.id
    if not G.ASSET_ATLAS[id] then G.ASSET_ATLAS[id] = pack.atlas() end
    return G.ASSET_ATLAS[id]
end

function content.start(game, saved)
    content.clear(G.P_CENTERS)
    for id, pack in pairs(content.packs) do
        if not saved and G.FUNCS.morphe_enabled(id) then
            game.morphe_content = game.morphe_content or {}
            game.morphe_content[id] = pack.version
        end
        if game.morphe_content and game.morphe_content[id] == pack.version then
            content.atlas(pack)
            for _, card in ipairs(pack.cards) do G.P_CENTERS[card.key] = card.center end
        end
    end
end

function content.shop_pack(slot)
    if slot == 2 and G.GAME.morphe_content then
        local offers = {}
        for id in pairs(G.GAME.morphe_content) do
            offers[#offers + 1] = content.packs[id].booster
        end
        if #offers > 0 then
            table.sort(offers)
            return offers[math.max(0, G.GAME.round - 1) % #offers + 1]
        end
    end
    return get_pack('shop_pack').key
end

function content.choice(booster, index)
    local key = content.cards[booster].choices[index]
    return create_card(content.cards[key].center.set, G.pack_cards, nil, nil, true, false, key, 'grove')
end

-- The Saves patch can capture a portable profile. Standalone installs keep a local checkpoint.
function content.backup()
    local slot = G.SETTINGS.profile
    if G.FUNCS.morphe_backup_content then return G.FUNCS.morphe_backup_content(slot) end
    local prefix = slot .. '/'
    local data = compress_table_to_string({
        profile = G.PROFILES[slot], meta = G.FILES[prefix .. 'meta.jkr'], run = G.FILES[prefix .. 'save.jkr']
    })
    local path = 'morphe-content-' .. slot .. '.jkr'
    assert(love.filesystem.write(path, data))
    assert(love.filesystem.read(path) == data)
end

local can_continue = G.FUNCS.can_continue
G.FUNCS.can_continue = function(e)
    local run = G.FILES[G.SETTINGS.profile .. '/save.jkr']
    if run and not content.compatible(run.GAME) then
        e.config.colour = G.C.UI.BACKGROUND_INACTIVE
        e.config.button, e.config.func = nil, nil
        return false
    end
    return can_continue(e)
end
