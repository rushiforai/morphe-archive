do
    local close = G.FUNCS.exit_overlay_menu
    G.FUNCS.exit_overlay_menu = function(...)
        close(...)
        if not G.MORPHE_RELOAD or G.STAGE == G.STAGES.RUN then return end
        G.MORPHE_RELOAD = false
        G.FILE_HANDLER.force = true
        G.E_MANAGER:add_event(Event({trigger = 'after', delay = 0.6, func = function()
            love.system.openURL('morphe-save:reload-mods')
            return true
        end}))
    end
end
