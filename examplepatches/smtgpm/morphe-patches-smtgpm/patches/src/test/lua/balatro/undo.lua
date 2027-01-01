local enabled, visible, restored, failed
local function noop() end
local function size() return 20 end
started = true
love = {
    draw = noop, mousepressed = function() return 'press' end, mousereleased = function() return 'release' end,
    graphics = {
        getDimensions = function() return 2000, 1000 end,
        getFont = function() return {getHeight = size, getWidth = size} end,
        push = noop, pop = noop, setCanvas = noop, origin = noop, setColor = noop, rectangle = noop,
        print = function(label) visible = label end
    }
}
local pending, handler = {}, {}
local F = {}
G = {
    FUNCS = F, STAGE = 1, STAGES = {RUN = 1}, STATE = 1, STATES = {SELECTING_HAND = 1, NEW_ROUND = 4},
    STATE_COMPLETE = true, CONTROLLER = {}, SETTINGS = {profile = 1},
    GAME = {round = 2, chips = 80, current_round = {hands_played = 1, hands_left = 3, discards_used = 0}},
    hand = {highlighted = {1}, cards = {'A', 'K'}}, deck = {cards = {'Q', 'J'}}, play = {cards = {}},
    ARGS = {save_run = pending}, FILE_HANDLER = handler
}
function copy_table(t)
    if type(t) ~= 'table' then return t end
    local out = {}
    for k, v in pairs(t) do out[k] = copy_table(v) end
    return out
end
function save_run()
    G.FILE_HANDLER.run = true
    if failed then error('save failed') end
    G.ARGS.save_run = copy_table{GAME = G.GAME, STATE = G.STATE, cardAreas = {hand = G.hand, deck = G.deck}}
end
F.morphe_enabled = function(id) return enabled and id == 'undo' end
F.start_run = function(_, args) restored = args.savetext end
F.play_cards_from_highlighted = function() G.STATE = 2; return 'played' end
F.discard_cards_from_highlighted = function(_, hook)
    if not hook then G.GAME.current_round.discards_used = G.GAME.current_round.discards_used + 1 end
end
dofile('src/main/resources/balatro/undo.lua')
local function check(show)
    visible = nil
    love.draw()
    assert((visible == 'Undo') == show)
end
local function undo()
    assert(not love.mousepressed(1860, 500, 1))
    assert(not love.mousereleased(1860, 500, 1))
    assert(G.FILE_HANDLER.run and G.FILE_HANDLER.update_queued and restored ~= G.ARGS.save_run)
    check(false)
end
assert(F.play_cards_from_highlighted() == 'played')
G.STATE = 1
check(false)
enabled = true
assert(F.play_cards_from_highlighted() == 'played')
assert(G.ARGS.save_run == pending and G.FILE_HANDLER == handler and not handler.run)
G.GAME.chips = 150
G.GAME.current_round.hands_played, G.GAME.current_round.hands_left = 2, 2
F.discard_cards_from_highlighted(nil, true)
check(false)
G.STATE = 3
G.hand.cards[1] = table.remove(G.deck.cards, 1)
check(false)
G.STATE, G.CONTROLLER.locked = 1, true
check(false)
G.CONTROLLER.locked = false
check(true)
assert(love.mousepressed(0, 0, 1) == 'press' and love.mousereleased(0, 0, 1) == 'release')
undo()
assert(restored.GAME.chips == 80 and restored.GAME.current_round.hands_left == 3)
assert(restored.cardAreas.hand.cards[1] == 'A' and restored.cardAreas.deck.cards[1] == 'Q')
F.discard_cards_from_highlighted()
F.discard_cards_from_highlighted()
check(true)
undo()
assert(restored.GAME.current_round.discards_used == 1)
F.discard_cards_from_highlighted()
G.STATE = 4
check(false)
G.STATE = 1
check(false)
F.discard_cards_from_highlighted()
G.SETTINGS.profile = 2
check(false)
failed = true
F.discard_cards_from_highlighted()
check(false)
assert(G.GAME.current_round.discards_used == 5)
print('Undo scoring, redraw, discard, input, round and profile isolation passed')
