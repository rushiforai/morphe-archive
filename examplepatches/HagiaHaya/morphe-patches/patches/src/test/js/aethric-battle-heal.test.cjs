// Run with node --test patches/src/test/js/aethric-battle-heal.test.cjs
// In-Battle Potions: no potion that cannot save the hero, and no potion when the next hit kills.
// Seen by the player: hero 200 HP, foe 700 HP, our skill hits 600-1100, the foe hits 1300. We move
// first, so attacking wins most of the time; a potion to 1000 HP only means dying a turn later.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame } = require('./aethric-quest-harness.cjs');

const largeHp = { id: 'lhp', name: 'Large Health Potion', icon: 'img/useables/large_health_potion.png', power: 800, count: 10 };

function fight(window) {
    window.autoBattleMinHpPercent = 30;
    window.autoBattleMinManaPercent = 0;
    const queued = [];
    let state = 0;
    const view = {
        queued,
        battle: { turn: 'me', itemsEnabled: true, uuid: 'b1', stateId: 0, opponents: {} },
        user: { uuid: 'me' }, hasUseables: true, availableItems: [largeHp],
        actor: null, target: null,
        queueItem(item) { queued.push(item.id); }
    };
    // One of our turns: the state the game shows when it is our move again.
    view.turn = (hp, foeHp, opts = {}) => {
        state++;
        view.battle.stateId = state;
        view.actor = { uuid: 'me', hp, total_hp: 2600, current_ward: opts.ward || 0, has_mana: true, mana: 300, total_mana: 300 };
        view.target = { uuid: 'foe', name: 'Great Wyvern', type_id: 'wyvern', hp: foeHp, total_hp: 1300, current_ward: opts.foeWard || 0 };
        view.battle.opponents = { foe: view.target };
        window.__qm.noteBattleTurn(view);
        return window.__qm.tryBattlePotion(view);
    };
    return view;
}

test('low HP and the potion cannot outlast the next hit: attack instead of drinking', () => {
    const { window } = questGame();
    const v = fight(window);
    v.turn(2600, 1300);              // start
    v.turn(1300, 400 + 300);         // we hit 600 (1300 -> 700), it hit 1300
    assert.equal(v.turn(200, 700), false, 'no potion: 200 + 800 < 1300'); // hypothetical: low now
    assert.deepEqual(v.queued, []);
});

test('low HP, the potion would survive, but our hit surely kills first: attack', () => {
    const { window } = questGame();
    const v = fight(window);
    v.turn(2600, 1300);
    v.turn(2000, 600);               // we dealt 700, it hit 600
    assert.equal(v.turn(500, 600), false, 'our 700 >= its 600 HP: kill first');
    assert.deepEqual(v.queued, []);
});

test('low HP, the potion survives the hit and we cannot kill this turn: drink', () => {
    const { window } = questGame();
    const v = fight(window);
    window.autoBattleMinHpPercent = 50; // low below 1300 HP
    v.turn(2000, 1300);
    v.turn(1400, 1100);              // we dealt 200, it hit 600
    assert.equal(v.turn(800, 900), true, '800 + 800 outlasts a 600 hit; 200 does not kill 900');
    assert.deepEqual(v.queued, ['lhp']);
});

test('nothing learned yet in this fight or before: the potion is drunk as before', () => {
    const { window } = questGame();
    const v = fight(window);
    assert.equal(v.turn(300, 1300), true);
    assert.deepEqual(v.queued, ['lhp']);
});

test('ward counts on both sides (it absorbs hits before HP)', () => {
    const { window } = questGame();
    const v = fight(window);
    v.turn(2600, 1300, { foeWard: 0 });
    v.turn(1300, 700);               // it hits 1300, we deal 600
    // 200 HP + 600 ward + 800 potion = 1600 > 1300: drinking saves us
    assert.equal(v.turn(200, 700, { ward: 600 }), true);
});

test('what a monster kind hits for is remembered for the next fight against it', () => {
    const storage = {};
    const g = questGame(storage);
    const v = fight(g.window);
    v.turn(2600, 1300);
    v.turn(1300, 700);               // Great Wyvern hits 1300
    const next = questGame(storage);
    const w = fight(next.window);
    w.view = w;
    assert.equal(w.turn(200, 1300), false, 'a new fight: 200 + 800 < its known 1300 hit');
});

test('a dungeon run keeps one battle id for all its fights: each new foe starts a fresh memory', () => {
    // Seen in the Battle Log: dungeon fights with 17, 38, 70 "turns", the counts of the whole run, and
    // the potion rule then judged a weak foe by the hardest hit of an earlier one.
    const { window } = questGame();
    const v = fight(window);
    v.turn(2600, 1300);
    v.turn(1300, 700);                 // Great Wyvern hits 1300
    v.battle.stateId = 99;
    v.target = { uuid: 'foe2', name: 'Rat', type_id: 'rat', hp: 50, total_hp: 50, current_ward: 0 };
    v.battle.opponents = { foe2: v.target };
    v.actor = { uuid: 'me', hp: 300, total_hp: 2600, current_ward: 0, has_mana: true, mana: 300, total_mana: 300 };
    window.__qm.noteBattleTurn(v);
    v.battle.stateId = 100;
    v.target = Object.assign({}, v.target, { hp: 40 });
    v.battle.opponents = { foe2: v.target };
    window.__qm.noteBattleTurn(v);
    // The rat hit nothing yet: the Wyvern's 1300 must not count, so the potion is drunk.
    assert.equal(window.__qm.tryBattlePotion(v), true);
});
