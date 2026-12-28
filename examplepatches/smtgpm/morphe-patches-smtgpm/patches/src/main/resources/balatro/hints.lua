local enabled = G.FUNCS.morphe_enabled
local fixed = {
    j_rough_gem = 'Diamonds', j_bloodstone = 'Hearts', j_onyx_agate = 'Clubs',
    j_arrowhead = 'Spades', j_seeing_double = 'Clubs'
}
local rotating = {j_ancient = 'ancient_card', j_castle = 'castle_card', j_idol = 'idol_card'}
local columns = {Hearts = 0, Diamonds = 1, Clubs = 2, Spades = 3}
local image, quads

local function badge(card)
    if card.area ~= G.jokers or not G.jokers or not enabled('suits') or card.debuff
        or not card.states.visible or card.sprite_facing ~= 'front' then return end
    local key = card.config.center.key
    local current = G.GAME.current_round[rotating[key]]
    local extra = card.ability.extra
    local suit = current and current.suit or fixed[key] or type(extra) == 'table' and extra.suit
    local col = columns[suit]
    if not col then return end

    local g = love.graphics
    local atlas = G.ASSET_ATLAS[G.SETTINGS.colourblind_option and 'ui_2' or 'ui_1']
    if image ~= atlas.image then image, quads = atlas.image, {} end
    local w, h = atlas.px, atlas.py
    quads[col] = quads[col] or g.newQuad(col * w, h, w, h, image:getDimensions())
    local r = card.VT.w * 0.15
    local x, y = card.VT.w - r * 1.1, card.VT.h - r * 1.1
    g.push('all')
    prep_draw(card, 1)
    g.setShader()
    g.setColor(0.13, 0.16, 0.18, 1)
    g.circle('fill', x, y, r, 24)
    g.setColor(1, 1, 1, 1)
    g.circle('fill', x, y, r * 0.86, 24)
    g.draw(image, quads[col], x, y, 0, r * 1.5 / w, r * 1.5 / h, w / 2, h / 2)
    g.pop()
    g.pop()
end

local notice
local function reminder()
    if G.STAGE ~= G.STAGES.RUN or not enabled('boss') then notice = nil; return end
    if G.STATE ~= G.STATES.BLIND_SELECT or G.SETTINGS.paused then return end
    local round = G.GAME.round_resets
    local key = round.blind_choices.Boss
    local blind = G.P_BLINDS[key]
    if not blind then return end
    local now = love.timer.getTime()
    if not notice or notice.game ~= G.GAME or notice.key ~= key or notice.ante ~= round.ante then
        local vars = blind.vars
        if blind.name == 'The Ox' then
            vars = {localize(G.GAME.current_round.most_played_poker_hand, 'poker_hands')}
        end
        local lines = localize{type = 'raw_descriptions', key = key, set = 'Blind', vars = vars}
        notice = {game = G.GAME, key = key, ante = round.ante, until_time = now + 4,
            title = localize{type = 'name_text', key = key, set = 'Blind'},
            text = type(lines) == 'table' and table.concat(lines, ' ') or ''}
    end
    local alpha = math.min(1, (notice.until_time - now) * 3)
    if alpha <= 0 then return end
    local g = love.graphics
    local w, h = g.getDimensions()
    local font = G.LANG.font.FONT
    local size = h * 0.045
    local x = w * 0.59
    local function label(text, y)
        local scale = math.min(size / font:getHeight(), w * 0.49 / math.max(1, font:getWidth(text)))
        g.print(text, font, x, y, 0, scale, scale, font:getWidth(text) / 2)
    end
    g.push('all')
    g.setCanvas()
    g.origin()
    g.setColor(0.09, 0.13, 0.15, 0.95 * alpha)
    g.rectangle('fill', x - w * 0.26, size * 0.3, w * 0.52, size * 2.8, size * 0.35)
    g.setColor(1, 0.78, 0.3, alpha)
    label(notice.title, size * 0.55)
    g.setColor(1, 1, 1, alpha)
    label(notice.text, size * 1.7)
    g.pop()
end

-- Steamodded replaces Card.draw during startup.
local draw, draw_card = love.draw
function love.draw()
    if started and not draw_card then
        draw_card = Card.draw
        function Card:draw(layer)
            draw_card(self, layer)
            if not layer or layer == 'card' or layer == 'both' then badge(self) end
        end
    end
    draw()
    if started then reminder() end
end
