-- Original 71 x 95 pixel card faces, in registration order.
local mossling = {
    '.........gggg....',
    '...GGG..gllg.....',
    '....GlG.gg.......',
    '......GGg........',
    '..gg...g.....gg..',
    '..glggggggggglg..',
    '..glGGGGGGGGGlg..',
    '..gGGlllllllGGg..',
    '.gGllwlllllwllGg.',
    '.gGlwwwlllwwwlGg.',
    '.gGlwkwwwwwkwlGg.',
    '.gGwkkwwwwwkkwGg.',
    '..gwpwwwkwwwpwg..',
    '...gwwwwwwwwwg...',
    '..ggGgwwywwgGgg..',
    '.gGlgwwwwwwwglGg.',
    '..gggGGgggGGggg..',
    '....ggg...ggg....'
}
local bloomhorn = {
    '..y..y..p..y..y..',
    '..yy.y.ppp.y.yy..',
    '...yyyppyppyyy...',
    '.GG..y.ppp.y..GG.',
    '..lGGgyypyygGGl..',
    '...GglggggglgG...',
    '...gGlGGGGGlGg...',
    '..gGlwlllllwlGg..',
    '..gGwwwwlwwwwGg..',
    '..gGwkkwwwkkwGg..',
    '..gGwkywwwykwGg..',
    '..gGwppwwwppwGg..',
    '.GGgGwwykywwGgGG.',
    'gllggGwwwwwGggllg',
    '.gGGggGyyyGggGGg.',
    '...gllGgygGllg...',
    '...gGglggglgGg...',
    '....gggg.gggg....'
}
local dew = {
    '.......y.........',
    '......yyy........',
    '.......y...w.....',
    '........w........',
    '.......waw.......',
    '.......waw.......',
    '......waabw......',
    '.....waaabbw.....',
    '....wwaaabbbw....',
    '...wwwaaabbbbw...',
    '...wwaaaaabbbw...',
    '...waaaaabbbbw...',
    '...waaaabbbbbw...',
    '....waabbbbbw....',
    '.....wwbbbww.....',
    '.......www.......'
}

function G.MORPHE_CONTENT.grove_atlas()
    local colors = {
        k = 0x112237, g = 0x175349, G = 0x28a169, l = 0xb4e85d, w = 0xfff6d2,
        y = 0xffc448, p = 0xff7668, a = 0x78edee, b = 0x2184bc,
        forest = 0x103e42, plum = 0x542744, lake = 0x173b69, teal = 0x087c79
    }
    local data = love.image.newImageData(284, 95)
    local offset
    local function rect(x, y, width, height, ink)
        local c = colors[ink]
        local r, g, b = math.floor(c / 65536), math.floor(c / 256) % 256, c % 256
        for row = y, y + height - 1 do
            for col = x, x + width - 1 do
                data:setPixel(offset + col, row, r / 255, g / 255, b / 255, 1)
            end
        end
    end
    local function stamp(rows, x, y, size)
        for i, row in ipairs(rows) do
            for j, ink in row:gmatch('()([%a])') do
                rect(x + (j - 1) * size, y + (i - 1) * size, size, size, ink)
            end
        end
    end
    for i, background in ipairs({'forest', 'plum', 'lake', 'teal'}) do
        offset = (i - 1) * 71
        local trim = i == 2 and 'y' or 'w'
        rect(4, 0, 63, 95, trim)
        rect(0, 4, 71, 87, trim)
        rect(3, 5, 65, 85, background)
        rect(6, 3, 59, 89, background)
        for _, x in ipairs({10, 59}) do
            for _, y in ipairs({16, 75}) do
                rect(x, y - 2, 1, 5, 'y')
                rect(x - 2, y, 5, 1, 'y')
            end
        end
        if i == 4 then
            for x = 4, 66, 4 do
                rect(x, 2, 2, 8, 'g')
                rect(x, 85, 2, 8, 'g')
            end
            rect(6, 35, 59, 25, 'forest')
            stamp(mossling, 10, 18, 3)
            stamp(dew, 27, 51, 2)
        else
            rect(16, 78, 39, 3, 'k')
            stamp(({mossling, bloomhorn, dew})[i], 10, 20, 3)
            for x = 28, 42, 7 do rect(x, 86, 2, 2, trim) end
        end
    end
    local image = love.graphics.newImage(data)
    image:setFilter('nearest', 'nearest')
    return {name = 'pocket_grove', image = image, px = 71, py = 95}
end
