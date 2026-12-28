local function evolve()
    for _, joker in ipairs(G.jokers.cards) do
        if joker.config.center_key == 'j_morphe_mossling' then
            -- Preserve editions, stickers, rental status and the original card identity.
            local next_form = G.P_CENTERS.j_morphe_bloomhorn
            joker.config.center, joker.config.center_key = next_form, next_form.key
            joker.ability.name, joker.ability.mult = next_form.name, next_form.config.mult
            joker.ability.order = next_form.order
            joker:set_sprites(next_form)
            joker:set_cost()
            joker:juice_up()
            G.GAME.used_jokers[next_form.key] = true
            return
        end
    end
    ease_dollars(6)
end

local function plant(mult)
    return {set = 'Joker', rarity = 1, cost = 4, blueprint_compat = true,
        eternal_compat = true, perishable_compat = true, config = {mult = mult}}
end

G.MORPHE_CONTENT.register{
    id = 'pocket_grove', version = 1, name = 'Pocket Grove', booster = 'p_morphe_grove',
    description = {
        'A $4 Grove Pack takes the second booster slot in each shop.',
        'Choose Mossling (+4 Mult) or use Sun Dew to evolve one',
        'into Bloomhorn (+12 Mult). No Mossling? Gain $6 instead.'
    },
    atlas = G.MORPHE_CONTENT.grove_atlas,
    cards = {
        {key = 'j_morphe_mossling', name = 'Mossling', center = plant(4),
            text = {'{C:mult}+4{} Mult', 'Use {C:attention}Sun Dew{} to evolve', 'into {C:attention}Bloomhorn{}'}},
        {key = 'j_morphe_bloomhorn', name = 'Bloomhorn', center = plant(12),
            text = {'{C:mult}+12{} Mult'}},
        {key = 'c_morphe_sun_dew', name = 'Sun Dew', use = evolve,
            center = {set = 'Tarot', consumeable = true, cost = 3, config = {}},
            text = {'Evolve the leftmost {C:attention}Mossling{}', 'into {C:attention}Bloomhorn{} ({C:mult}+12{} Mult)',
                'or gain {C:money}$6{} if none'}},
        {key = 'p_morphe_grove', name = 'Grove Pack',
            choices = {'j_morphe_mossling', 'c_morphe_sun_dew'},
            center = {set = 'Booster', kind = 'Buffoon', cost = 4, config = {extra = 2, choose = 1}},
            text = {'Choose {C:attention}Mossling{} or', 'use {C:attention}Sun Dew{} immediately'}}
    }
}
