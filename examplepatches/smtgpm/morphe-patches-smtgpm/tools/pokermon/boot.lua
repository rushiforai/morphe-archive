local fs = love.filesystem
local request, loading = 'morphe-pokermon.enabled', 'morphe-pokermon.loading'
if fs.getInfo(loading) then
    -- A failed launch must never trap the player in a restart loop.
    fs.remove(request)
    fs.remove(loading)
elseif fs.getInfo(request) and fs.write(loading, '1') then
    MORPHE_POKE_ACTIVE = true
    return assert(fs.load('morphe-poke/main.lua'))()
end
