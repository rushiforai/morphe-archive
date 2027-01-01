// Run with node --test patches/src/test/js/aethric-potions-plus.test.cjs
// Use EXP Potions while fighting, and Elixirs for mana (Auto Heal) and as the in-battle fallback.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame } = require('./aethric-quest-harness.cjs');

const exp2 = { id: 'exp2', name: 'EXP Potion', icon: 'img/useables/exp_potion.png', type: 'field', exp_bonus: 2, count: 3 };
const exp4 = { id: 'exp4', name: 'Super EXP Potion', icon: 'img/useables/super_exp_potion.png', type: 'field', exp_bonus: 4, count: 5 };
const largeHp = { id: 'lhp', name: 'Large Health Potion', icon: 'img/useables/large_health_potion.png', power: 250, count: 10 };
const elixir = { id: 'ex1', name: 'Elixir', icon: 'img/useables/small_elixir.png', power: 200, count: 10 };
const largeElixir = { id: 'ex2', name: 'Large Elixir', icon: 'img/useables/large_elixir.png', power: 500, count: 10 };
const greaterElixir = { id: 'ex3', name: 'Greater Elixir', icon: 'img/useables/greater_elixir.png', power: 1000, count: 10 };
const panacea = { id: 'pan', name: 'Panacea', icon: 'img/useables/panacea.png', power: 19998, count: 7 };

function potionGame({ inventory = [exp2, exp4], active = [], hp = 1000, mana = 300, heal = [] } = {}) {
    const g = questGame();
    const { window } = g;
    Object.assign(window.currentUser, { hp: 1000, current_hp: hp, mana: 300, current_mana: mana, active_items: active });
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.autoExpPotion = true;
    window.autoRefresh = true;
    const used = [], healed = [];
    window.gigaPlayer = {
        loading: false, inventory, useableHealItems: heal, user: window.currentUser,
        answer: true,
        useItem(item, cb) { used.push(item.id); if (this.answer) cb && cb(); },
        autoHeal(cb) { healed.push(1); cb && cb(); }
    };
    return Object.assign(g, { used, healed, exp: () => window.__qm.performExpPotion(g.clock.now) });
}

test('Use EXP Potions drinks the strongest EXP potion while Auto Battle runs and no boost is active', () => {
    const g = potionGame({ active: [{ id: 'effect-ExpBonus', exp_bonus: 1.05, expires: 78000 }] });
    g.exp();
    assert.deepEqual(g.used, ['exp4']);
});

test('Use EXP Potions waits while an EXP potion boost is active', () => {
    const g = potionGame({ active: [{ id: 'exp2', exp_bonus: 2, expires: 3000 }] });
    g.exp();
    assert.deepEqual(g.used, []);
});

test('a boost the hero object never refreshed ends after its own expiry', () => {
    const g = potionGame({ active: [{ id: 'exp2', exp_bonus: 2, expires: 60 }] });
    g.exp();
    g.clock.now += 61000;
    g.exp();
    assert.deepEqual(g.used, ['exp4']);
});

test('Use EXP Potions does nothing when no fighting loop is on, when off, or in a fight', () => {
    const g = potionGame();
    g.window.activateAutoBattle = false;
    g.exp();
    g.window.activateAutoBattle = true;
    g.window.autoExpPotion = false;
    g.exp();
    g.window.autoExpPotion = true;
    g.window.inBattle = true;
    g.exp();
    assert.deepEqual(g.used, []);
});

test('Auto Quests counts as a fighting loop for EXP potions', () => {
    const g = potionGame();
    g.window.activateAutoBattle = false;
    g.window.autoQuest = true;
    g.exp();
    assert.deepEqual(g.used, ['exp4']);
});

test('an unanswered EXP potion use is not repeated for a minute', () => {
    const g = potionGame();
    g.window.gigaPlayer.answer = false;
    for (let i = 0; i < 30; i++) { g.exp(); g.clock.now += 1000; }
    assert.equal(g.used.length, 1);
    g.clock.now += 31000;
    g.exp();
    assert.equal(g.used.length, 2);
});

test('Use EXP Potions is saved with the profile', () => {
    const storage = {};
    const g = questGame(storage);
    g.window.autoExpPotion = true;
    g.window.saveProfile();
    assert.equal(questGame(storage).window.autoExpPotion, true);
});

test('Auto Heal drinks an Elixir for low mana when no mana potion is held (largest that does not overflow)', () => {
    const items = [largeHp, elixir, largeElixir, greaterElixir, panacea];
    const g = potionGame({ inventory: items, heal: items, hp: 1000, mana: 32 }); // 268 missing
    g.window.__qm.performAutoHeal();
    assert.deepEqual(g.used, ['ex2']);
    assert.equal(g.healed.length, 0);
});

test('Auto Heal tops up a small mana gap with the smallest Elixir', () => {
    const items = [largeHp, elixir, largeElixir];
    const g = potionGame({ inventory: items, heal: items, hp: 1000, mana: 260 }); // 40 missing
    g.window.__qm.performAutoHeal();
    assert.deepEqual(g.used, ['ex1']);
});

test('Auto Heal never drinks a Panacea for mana', () => {
    const items = [largeHp, panacea];
    const g = potionGame({ inventory: items, heal: items, hp: 1000, mana: 30 });
    g.window.__qm.performAutoHeal();
    assert.deepEqual(g.used, []);
    assert.equal(g.healed.length, 0);
});

function battleView(actor, items) {
    const queued = [];
    return {
        queued,
        battle: { turn: 'me', itemsEnabled: true, uuid: 'b1', stateId: 1 },
        user: { uuid: 'me' }, target: {}, hasUseables: true, actor, availableItems: items,
        queueItem(item) { queued.push(item.id); }
    };
}

test('In-Battle Potions uses an Elixir for mana when no mana potion is in the battle bag', () => {
    const { window } = questGame();
    window.autoBattleMinHpPercent = 30;
    window.autoBattleMinManaPercent = 30;
    const view = battleView({ hp: 1000, total_hp: 1000, has_mana: true, mana: 20, total_mana: 300 }, [largeHp, elixir, largeElixir, greaterElixir]);
    assert.equal(window.__qm.tryBattlePotion(view), true);
    assert.deepEqual(view.queued, ['ex3']); // smallest that covers 280 missing mana (Large gives 250)
});

test('In-Battle Potions still prefers a health potion for HP over an Elixir', () => {
    const { window } = questGame();
    window.autoBattleMinHpPercent = 30;
    window.autoBattleMinManaPercent = 0;
    const view = battleView({ hp: 100, total_hp: 1000, has_mana: true, mana: 300, total_mana: 300 }, [largeHp, greaterElixir]);
    window.__qm.tryBattlePotion(view);
    assert.deepEqual(view.queued, ['lhp']);
});

test('In-Battle Potions falls back to an Elixir for HP when no health potion is left', () => {
    const { window } = questGame();
    window.autoBattleMinHpPercent = 30;
    window.autoBattleMinManaPercent = 0;
    const view = battleView({ hp: 100, total_hp: 1000, has_mana: true, mana: 300, total_mana: 300 }, [elixir, greaterElixir, panacea]);
    window.__qm.tryBattlePotion(view);
    assert.deepEqual(view.queued, ['ex3']); // 500 HP: the largest, nothing covers 900
});
