-- texlua test_progress.lua /path/to/patched.apk
-- Exercise the installed Lua, including both worker scripts, without starting Android.
local apk = assert(zip.open(assert(arg[1], 'Pass a Pokermon APK')))
local function asset(path)
    local file = assert(apk:open('assets/' .. path), path)
    local source = file:read('*a'):gsub('\r\n', '\n')
    file:close()
    return source
end

local function noop() end
local disk = {}
local fs = {
    createDirectory = function() return true end,
    getInfo = function(path) return disk[path] end,
    read = function(path) return disk[path] end,
    write = function(path, bytes) disk[path] = bytes return true end
}
local packer = asset('engine/string_packer.lua')
local function worker(kind, requests)
    local replies = {}
    local input = {pop = function() return table.remove(requests, 1) end}
    local output = {push = function(_, reply) table.insert(replies, reply) end}
    local env = setmetatable({
        jit = {}, require = noop, loadstring = load, NO_COMPRESS = true,
        love = {
            filesystem = fs, system = {}, timer = {sleep = coroutine.yield},
            platform = {setSaveGameCallback = noop, setLoadGameCallback = noop,
                        runSaveGameCallbacks = noop, runLoadGameCallbacks = noop},
            thread = {getChannel = function(name)
                return name == kind .. '_request' and input or output
            end}
        }
    }, {__index = _G})
    assert(load(packer, 'packer', 't', env))()
    local source = asset('morphe-poke/engine/' .. kind .. '_manager.lua')
    local thread = coroutine.create(assert(load(source, kind, 't', env)))
    assert(coroutine.resume(thread))
    assert(coroutine.status(thread) == 'suspended', kind .. ' worker stopped')
    return replies
end

Game, SMODS, boot_print_stage = {}, {}, noop
function EMPTY() return {} end
local function install(path, signature)
    local source = asset(path)
    local start = assert(source:find('function ' .. signature, 1, true))
    local finish = assert(source:find('\nend\n', start, true))
    assert(load(source:sub(start, finish + 3), signature))()
end
install('morphe-poke/game.lua', 'Game:save_progress()')
install('Mods/Steamodded/src/utils.lua', 'SMODS.SAVE_UNLOCKS()')

local function restart(slot)
    local key = slot .. '/meta.jkr'
    local reply = worker('load', {{type = 'load_request', file = key}})[1]
    G = setmetatable({
        SETTINGS = {profile = slot}, PROFILES = {[slot] = {ver = slot}},
        FILES = {[key] = reply._content}, ARGS = {},
        P_CENTERS = {j_poke_test = {set = 'Joker'}, j_locked = {set = 'Joker'},
                     j_unseen = {set = 'Joker', unlocked = true}},
        P_TAGS = {tag_test = {}}, P_BLINDS = {bl_test = {}}, P_SEALS = {seal_test = {}}
    }, {__index = Game})
    SMODS.SAVE_UNLOCKS()
    return G.P_CENTERS.j_poke_test
end

local function flush()
    local replies = worker('save', {{type = 'save_progress', save_progress = G.ARGS.save_progress}})
    assert(#replies == 2 and replies[1]._status == 'OK' and replies[2]._status == 'OK')
end

for slot = 1, 3 do
    local card = restart(slot)
    assert(not card.discovered and not card.unlocked)
    card.unlocked, card.discovered, card.alerted = true, true, slot == 2
    G.P_TAGS.tag_test.discovered = true
    G.P_BLINDS.bl_test.discovered = true
    G.P_SEALS.seal_test.discovered = true
    G:save_progress()
    G.ARGS.save_progress.META.discovered.absent_mod = true
    flush()
end
for pass = 1, 2 do
    for slot = 1, 3 do
        local card = restart(slot)
        assert(card.discovered, 'Joker discovery lost on reload')
        assert(card.unlocked and card.alerted == (slot == 2))
        assert(G.P_CENTERS.j_unseen.unlocked and not G.P_CENTERS.j_unseen.discovered)
        assert(#G.P_LOCKED == 1 and G.P_LOCKED[1] == G.P_CENTERS.j_locked)
        assert(G.P_TAGS.tag_test.discovered and G.P_BLINDS.bl_test.discovered and G.P_SEALS.seal_test.discovered)
        assert(G.ARGS.save_progress.META.discovered.absent_mod)
        assert(not disk[slot .. '/meta.jkr'])
        flush()
    end
end
print('Collection survived two reloads in all three profiles')
