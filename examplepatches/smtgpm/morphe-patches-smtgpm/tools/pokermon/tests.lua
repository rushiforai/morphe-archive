-- Run from tools/pokermon with a Lua interpreter. No game files are required.
local files = {}
local fs = {
    getInfo = function(k) return files[k] end,
    write = function(k, v) files[k] = v return true end,
    remove = function(k) files[k] = nil end,
    createDirectory = function() return true end,
    load = function(k) return function() return k end end
}
love = {filesystem = fs, mod_filesystem = {}}
for k, v in pairs(fs) do love.mod_filesystem[k] = v end
local request, loading = 'morphe-pokermon.enabled', 'morphe-pokermon.loading'
dofile('boot.lua')
assert(not MORPHE_POKE_ACTIVE)
files[request] = '1'
assert(dofile('boot.lua') == 'morphe-poke/main.lua')
assert(files[loading] and MORPHE_POKE_ACTIVE)
MORPHE_POKE_ACTIVE = nil
dofile('boot.lua')
assert(not files[loading] and not files[request] and not MORPHE_POKE_ACTIVE)

dofile('profile.lua')
for slot = 1, 3 do
    for _, name in ipairs{'save.jkr', 'profile.jkr', 'meta.jkr'} do
        local path = slot .. '/' .. name
        fs.write(path, 'original')
        love.mod_filesystem.write(path, 'modded')
        assert(fs.getInfo(path) == 'original')
        assert(fs.getInfo('morphe-poke-profiles/' .. path) == 'modded')
        love.mod_filesystem.remove(path)
        assert(fs.getInfo(path) == 'original' and not love.mod_filesystem.getInfo(path))
    end
end
love.mod_filesystem.write('settings.jkr', 'shared')
assert(fs.getInfo('settings.jkr') == 'shared')

local count = 0
love.graphics = {newImage = function()
    count = count + 1
    return {setFilter = function() end, getDimensions = function() return 4096, 4096 end}
end}
local f = assert(io.open('atlas.lua'))
local factory = assert((loadstring or load)(f:read('*a') .. '\nreturn mobile_atlas'))()
f:close()
local a, b, c = factory{px=1, py=1}, factory{px=2, py=2}, factory{px=4, py=4}
assert(count == 0 and a.px == 1)
assert(a.image and b.columns == 2048 and c.rows == 1024 and count == 3)
assert(not rawget(a, 'image') and a.image and count == 4)
print('Boot recovery, isolated profile files and lazy image cache passed')
