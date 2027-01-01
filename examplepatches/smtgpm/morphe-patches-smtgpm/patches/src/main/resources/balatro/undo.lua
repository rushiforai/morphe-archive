local checkpoint, rect, swallow
local F = G.FUNCS

local function selecting()
    return started and G.STAGE == G.STAGES.RUN and G.STATE == G.STATES.SELECTING_HAND
        and F.morphe_enabled('undo') and not G.F_NO_SAVING and not G.SETTINGS.paused
        and not G.OVERLAY_MENU and not G.OVERLAY_TUTORIAL and not G.screenwipe and not G.action
end

-- Use the active mod stack's serializer without replacing a pending autosave.
local function capture()
    local pending, culled, handler = G.ARGS.save_run, G.culled_table, G.FILE_HANDLER
    G.ARGS.save_run, G.culled_table, G.FILE_HANDLER = nil, nil, {}
    local ok = pcall(save_run)
    local data = G.ARGS.save_run
    G.ARGS.save_run, G.culled_table, G.FILE_HANDLER = pending, culled, handler
    if ok and data and not data.ACTION then
        return {run = G.GAME, round = G.GAME.round, profile = G.SETTINGS.profile, data = data}
    end
end

local play, discard = F.play_cards_from_highlighted, F.discard_cards_from_highlighted
function F.play_cards_from_highlighted(...)
    if selecting() and G.hand.highlighted[1] and not G.play.cards[1] then
        checkpoint, rect = capture(), nil
    end
    return play(...)
end

function F.discard_cards_from_highlighted(e, hook, ...)
    -- The Hook's forced discard belongs to the play already captured.
    if not hook and selecting() and G.hand.highlighted[1] then
        checkpoint, rect = capture(), nil
    end
    return discard(e, hook, ...)
end

local function ready()
    if not checkpoint then return false end
    if checkpoint.run ~= G.GAME or checkpoint.round ~= G.GAME.round
        or checkpoint.profile ~= G.SETTINGS.profile or G.STAGE ~= G.STAGES.RUN
        or not F.morphe_enabled('undo') or G.STATE == G.STATES.NEW_ROUND
        or G.STATE == G.STATES.ROUND_EVAL or G.STATE == G.STATES.GAME_OVER then
        checkpoint = nil
        return false
    end
    if not selecting() or not G.STATE_COMPLETE or G.CONTROLLER.locked
        or (G.GAME.STOP_USE or 0) > 0 then return false end
    local before, now = checkpoint.data.GAME.current_round, G.GAME.current_round
    return now.hands_played > before.hands_played or now.discards_used > before.discards_used
end

local draw, press, release = love.draw, love.mousepressed, love.mousereleased
function love.draw()
    draw()
    rect = nil
    if not ready() then return end
    local g = love.graphics
    local w, h = g.getDimensions()
    local x, y, bw, bh = w - h * 0.24, h * 0.445, h * 0.2, h * 0.11
    rect = {x = x, y = y, w = bw, h = bh}
    g.push('all')
    g.setCanvas()
    g.origin()
    g.setColor(0, 157 / 255, 1, 1)
    g.rectangle('fill', x, y, bw, bh, bh * 0.18, bh * 0.18)
    local font = g.getFont()
    local scale = math.min(bh * 0.52 / font:getHeight(), bw * 0.8 / font:getWidth('Undo'))
    g.setColor(1, 1, 1, 1)
    g.print('Undo', x + (bw - font:getWidth('Undo') * scale) / 2,
        y + (bh - font:getHeight() * scale) / 2, 0, scale, scale)
    g.pop()
end

function love.mousepressed(x, y, button, ...)
    local r = rect
    if r and button == 1 and x >= r.x and x <= r.x + r.w
        and y >= r.y and y <= r.y + r.h and ready() then
        local data = checkpoint.data
        checkpoint, rect, swallow = nil, nil, true
        G.SAVED_GAME = nil
        G.ARGS.save_run = data
        G.FILE_HANDLER = G.FILE_HANDLER or {}
        G.FILE_HANDLER.run, G.FILE_HANDLER.update_queued = true, true
        return F.start_run(nil, {savetext = copy_table(data)})
    end
    return press(x, y, button, ...)
end

function love.mousereleased(x, y, button, ...)
    if swallow and button == 1 then swallow = nil; return end
    return release(x, y, button, ...)
end
