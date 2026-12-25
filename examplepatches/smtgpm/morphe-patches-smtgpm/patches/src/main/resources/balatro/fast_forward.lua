
-- Morphe: fast-forward button for the scoring animation (appended to main.lua).
-- While a played hand is being scored (G.STATE == HAND_PLAYED), a button is drawn over the
-- right edge of the screen. The controller is locked during scoring, so the tap is caught here,
-- before the game sees it. Once tapped, every frame runs the game update many times with the
-- event timer pushed forward and sound muted, until scoring ends (draw to hand or round end).
do
    local ff = { active = false, rect = nil, restore_mute = nil }
    local base_update, base_draw = love.update, love.draw
    local base_mousepressed, base_mousereleased = love.mousepressed, love.mousereleased

    local function scoring()
        return started and G.FUNCS.morphe_enabled('scoring') and G.STATES and G.STATE == G.STATES.HAND_PLAYED
            and G.STAGE == G.STAGES.RUN and not (G.SETTINGS and G.SETTINGS.paused)
    end

    local function stop()
        if ff.active then
            G.F_MUTE = ff.restore_mute
            ff.active = false
        end
    end

    function love.update(dt)
        if ff.active and not scoring() then stop() end
        if not ff.active then return base_update(dt) end

        local budget = love.timer.getTime() + 0.05
        local steps = 0
        repeat
            G.ACC = 16
            G.TIMERS.TOTAL = G.TIMERS.TOTAL + 0.3
            base_update(1 / 30)
            steps = steps + 1
        until not scoring() or steps >= 400 or love.timer.getTime() > budget
        if not scoring() then stop() end
    end

    local minute, clock
    local function draw_clock()
        if not started or G.STAGE ~= G.STAGES.RUN or G.SETTINGS.paused
            or not G.FUNCS.morphe_enabled('clock') then return end
        local current = math.floor(os.time() / 60)
        if current ~= minute then
            minute, clock = current, os.date('%H:%M')
        end
        local w, h = love.graphics.getDimensions()
        love.graphics.push('all')
        love.graphics.setCanvas()
        love.graphics.origin()
        local font = love.graphics.getFont()
        local scale = h * 0.037 / font:getHeight()
        local width = font:getWidth(clock) * scale
        love.graphics.setColor(0, 0, 0, 0.7)
        love.graphics.rectangle('fill', w - width - h * 0.05, h * 0.02, width + h * 0.03, h * 0.05)
        love.graphics.setColor(1, 1, 1, 1)
        love.graphics.print(clock, w - width - h * 0.035, h * 0.026, 0, scale, scale)
        love.graphics.pop()
    end

    function love.draw()
        base_draw()
        draw_clock()
        if not scoring() or ff.active then ff.rect = nil; return end

        local w, h = love.graphics.getDimensions()
        local bw, bh = h * 0.2, h * 0.11
        local x, y = w - bw - h * 0.04, h * 0.5 - bh * 0.5
        ff.rect = { x = x, y = y, w = bw, h = bh }

        love.graphics.push('all')
        love.graphics.setCanvas()
        love.graphics.origin()
        local r = bh * 0.18
        love.graphics.setColor(0, 0, 0, 0.35)
        love.graphics.rectangle('fill', x, y + bh * 0.08, bw, bh, r, r)
        love.graphics.setColor(0, 157 / 255, 1, 1) -- G.C.BLUE
        love.graphics.rectangle('fill', x, y, bw, bh, r, r)
        love.graphics.setColor(1, 1, 1, 1)
        -- two triangles: the fast-forward sign
        local cx, cy, s = x + bw * 0.5, y + bh * 0.5, bh * 0.28
        love.graphics.polygon('fill', cx - 1.6 * s, cy - s, cx, cy, cx - 1.6 * s, cy + s)
        love.graphics.polygon('fill', cx, cy - s, cx + 1.6 * s, cy, cx, cy + s)
        love.graphics.pop()
    end

    function love.mousepressed(x, y, button, touch)
        local r = ff.rect
        if r and button == 1 and scoring() and x >= r.x and x <= r.x + r.w and y >= r.y and y <= r.y + r.h then
            ff.active = true
            ff.restore_mute = G.F_MUTE
            G.F_MUTE = true
            ff.rect = nil
            ff.swallow_release = true
            return
        end
        return base_mousepressed(x, y, button, touch)
    end

    function love.mousereleased(x, y, button, ...)
        if ff.swallow_release and button == 1 then ff.swallow_release = false; return end
        return base_mousereleased(x, y, button, ...)
    end
end
