-- Keep progress in separate trees. The shared settings file carries the catalog choices.
local fs = love.filesystem
fs.createDirectory('morphe-poke-profiles')
for _, key in ipairs{'getInfo', 'read', 'write', 'remove', 'createDirectory', 'getDirectoryItems'} do
    local original = love.mod_filesystem[key]
    love.mod_filesystem[key] = function(name, ...)
        local path = tostring(name)
        if path:match('^%d+/') or path:match('^%d+$') then
            path = 'morphe-poke-profiles/' .. path
        end
        return original(path, ...)
    end
end
