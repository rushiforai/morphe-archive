-- Keep only recently used sheets resident. Some 1x sheets alone exceed 50 MiB.
local recent, total = {}, 0
local limit = 128 * 1024 * 1024
local function mobile_atlas(source)
    local path = source.full_path
    local entry = {}
    return setmetatable(entry, {__index = function(t, key)
        if key ~= 'image' and key ~= 'columns' and key ~= 'rows' then return source[key] end
        local image = love.graphics.newImage(path, {mipmaps = false, dpiscale = 1})
        image:setFilter('nearest', 'nearest')
        local width, height = image:getDimensions()
        local bytes = width * height * 4
        while #recent > 0 and total + bytes > limit do
            local old = table.remove(recent, 1)
            old.atlas.image = nil
            total = total - old.bytes
        end
        t.image = image
        t.columns, t.rows = width / source.px, height / source.py
        recent[#recent + 1] = {atlas = t, bytes = bytes}
        total = total + bytes
        return t[key]
    end})
end
