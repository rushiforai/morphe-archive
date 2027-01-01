-- Run with texlua against a trusted local Pokermon build.
local apk = assert(zip.open(assert(arg[1], 'Pass a Pokermon APK')))
local function asset(path)
    local file = assert(apk:open('assets/' .. path), path)
    local source = file:read('*a'):gsub('\r\n', '\n')
    file:close()
    return source
end

local function noop() end
local lucky, popup
local env = {
    G = {C = {}, play = {}}, Card = {}, SMODS = {
        custom_debuff_handling = {}, Calculation_Controls = {mult = true},
        pseudorandom_probability = function() return lucky end
    },
    localize = noop, update_hand_text = noop, mod_mult = function(value) return value end,
    card_eval_status_text = function(_, key, value) if key == 'mult' then popup = value end end,
    ipairs = ipairs
}
local function run(source)
    return assert(load(source, 'mult', 't', env))()
end

local mods = 'Mods/Steamodded/'
local joker = run('return ' .. assert(asset('Mods/Pokermon/pokemon/pokejokers_08.lua')
    :match('local houndoom=(.-)\nlocal mega_houndoom')))
run(assert(asset('morphe-poke/card.lua'):match('function Card:get_chip_mult%([^)]*%).-\nend')))
-- Stop eval_card after the additive Mult contribution, before unrelated effects.
local evaluate = run(assert(asset('morphe-poke/functions/common_events.lua')
    :match('(function eval_card%(.-)local x_mult = card:get_chip_x_mult')) .. 'return ret end end return eval_card')
local score = run('return ' .. assert(asset(mods .. 'src/game_object.lua')
    :match("SMODS.Scoring_Parameter%(({%s*key = 'mult',.-\n    })%)")))
local card = setmetatable({
    ability = {mult = 0}, get_chip_bonus = function() return 0 end,
    can_calculate = function(self) return not self.debuff end
}, {__index = env.Card})
local function discard()
    joker:calculate({ability = joker.config}, {discard = true, other_card = card})
end
local function check(expected)
    popup, score.current = nil, 3
    local result = evaluate(card, {cardarea = env.G.play, main_scoring = true})
    local effect = result.playing_card or {}
    if effect.mult then score:calc_effect(effect, card, 'mult', effect.mult) end
    assert(score.current == 3 + expected, ('Expected %s Mult, got %s'):format(3 + expected, score.current))
    assert(popup == (expected ~= 0 and expected or nil))
end

check(0)
discard()
assert(card.ability.perma_mult == 2)
check(2)
discard()
check(4)
card.ability.mult = 4
check(8)
card.ability.effect, card.ability.mult = 'Lucky Card', 20
lucky = false
check(4)
lucky = true
check(24)
card.debuff = true
check(0)
card.debuff, card.ability.extra_enhancement = false, true
check(20)

run(assert(asset(mods .. 'src/utils.lua'):match('function SMODS.signed%(val%).-\nend')))
local label = assert(asset(mods .. 'localization/en-us.lua'):match('card_extra_mult%s*=%s*{%s*text%s*=%s*{%s*"([^"]+)"'))
assert(label:gsub('{.-}', ''):gsub('#1#', env.SMODS.signed(card.ability.perma_mult)) == '+4 Mult')
print('Houndoom discard, scoring, popup, stacking, Lucky Card and tooltip passed')
