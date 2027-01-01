// Run with node --test patches/src/test/js/aethric-skip-losing.test.cjs
// Skip Losing Monsters: kinds the hero fled from or lost to in nearly every fight are no longer
// picked (not even as quest mobs), hunted, or taken as guild quests; Filters lists them.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element, plain } = require('./aethric-quest-harness.cjs');

// r: the last results (w won, f fled, l lost, newest last); rt: hero tier when they were fought.
const STATS = {
    Griffin: { fights: 32, wins: 0, flees: 32, losses: 0, xp: 0, ms: 1, r: 'ffffffffff', rt: 10 },
    'Age-Old Mimic': { fights: 814, wins: 27, flees: 785, losses: 2, xp: 0, ms: 1, r: 'ffffwfffff', rt: 10 },
    Drake: { fights: 40, wins: 38, flees: 2, losses: 0, xp: 1000, ms: 1000, r: 'wwwwwwwwfw', rt: 10 },
    Gheist: { fights: 3, wins: 0, flees: 3, losses: 0, xp: 0, ms: 1, r: 'fff', rt: 10 } // too few fights to judge
};

function battleGame(stats = STATS) {
    const g = questGame({ gigaMobStats: JSON.stringify(stats) });
    const { window, api } = g;
    const bar = g.document.getElementById('giga-right-bar');
    bar.replaceChildren();
    const mobs = { g1: ['Griffin', { x: 1, y: 0 }], d1: ['Drake', { x: 9, y: 0 }] };
    for (const id of Object.keys(mobs)) bar.appendChild(Object.assign(element(), { id }));
    api.mob = id => mobs[id] && mobs[id][1];
    g.setMobs(Object.entries(mobs).map(([id, [name, p]]) => ({ id, name, type_id: name.toLowerCase(), location: [p.y, p.x], x: p.x, y: p.y })));
    window.activateAutoBattle = true;
    window.autoQuest = false;
    window.autoBattleQuestOnly = false;
    window.preferBestMobs = false;
    api.engage = id => g.calls.push(['engage', id]);
    api.fightRange = () => 23;
    g.engaged = () => g.calls.filter(c => c[0] === 'engage').map(c => c[1]);
    return g;
}

test('Auto Battle does not pick a monster kind it almost always flees from, even the nearest', () => {
    const g = battleGame();
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['d1']);
});

test('a losing monster is skipped even when a quest needs it', () => {
    const g = battleGame();
    g.api.questNeeds = id => id === 'g1';
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['d1']);
});

test('with Skip Losing Monsters off, the nearest monster is fought as before', () => {
    const g = battleGame();
    g.window.skipLosingMobs = false;
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['g1']);
});

test('fewer than 5 fights is not enough to call a monster losing', () => {
    const g = battleGame({ Griffin: STATS.Gheist });
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['g1']);
});

const gq = (uuid, label) => ({ uuid, name: 'Guild Quest ' + uuid, can_take: true, can_complete: true, tier: 5,
    tasks: [{ key: 'monsters', label, progress: [0, 10] }] });

test('Guild Quests does not take a quest for a monster kind the hero keeps fleeing from', () => {
    const { window } = questGame({ gigaMobStats: JSON.stringify(STATS) });
    const board = [gq('a', 'Defeat Griffin'), gq('b', 'Defeat Drake'), gq('c', 'Defeat Gheist')];
    assert.deepEqual(plain(window.__qm.pickGuildAccepts(board, 5, 3)).map(q => q.uuid), ['b', 'c']);
});

test('the losing list names each kind with its record, and Retry forgets that record', () => {
    const storage = { gigaMobStats: JSON.stringify(STATS) };
    const { window } = questGame(storage);
    assert.deepEqual(plain(window.__qm.losingMobs()).map(m => m.name + ' ' + m.wins + '/' + m.recent), ['Age-Old Mimic 1/10', 'Griffin 0/10']);
    window.__qm.forgetMobStats('Griffin');
    assert.deepEqual(plain(window.__qm.losingMobs()).map(m => m.name), ['Age-Old Mimic']);
    assert.equal(JSON.parse(storage.gigaMobStats).Griffin.r, '');
    assert.equal(JSON.parse(storage.gigaMobStats).Griffin.fights, 32); // the XP record stays
});

test('Skip Losing Monsters is on by default and saved with the profile', () => {
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.skipLosingMobs, true);
    g.window.skipLosingMobs = false;
    g.window.saveProfile();
    assert.equal(questGame(storage).window.skipLosingMobs, false);
});

test('XP Region counts a region full of losing kinds as too hard (so Best for my tier steps down)', () => {
    const { window, api, setMobs } = questGame({ gigaMobStats: JSON.stringify(STATS) });
    api.regionBounds = () => [{ left: 0, right: 50, top: 0, bottom: 50 }];
    setMobs(['a', 'b', 'c'].map((id, i) => ({ id, name: i < 2 ? 'Griffin' : 'Drake', x: 5 + i, y: 5, location: [5, 5 + i] })));
    assert.equal(window.__qm.xpRegionTooHard(api, 'r', 10000), true);
    window.skipLosingMobs = false;
    assert.equal(window.__qm.xpRegionTooHard(api, 'r', 10000), false);
});

test('old totals without recent results do not make a kind losing (the hero was weaker then)', () => {
    const g = battleGame({ Griffin: { fights: 345, wins: 62, flees: 189, losses: 94, xp: 1, ms: 1 } });
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['g1']);
});

test('a kind lost to at a lower hero tier is tried again after a tier-up', () => {
    const g = battleGame({ Griffin: Object.assign({}, STATS.Griffin, { rt: 9 }) });
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['g1']);
});

test('finished fights record the last 10 results and the hero tier', () => {
    const storage = {};
    const { window } = questGame(storage);
    window.recordBattles = false; // no hit log: every flee counts (with hits, a no-contact flee does not)
    for (let i = 0; i < 12; i++) {
        window.inBattle = true;
        window.gigaBattle = { battle: { uuid: 'b' + i, opponents: { x: { name: 'Griffin' } } } };
        window.__qm.trackFights(20000 + i * 10);
        window.inBattle = false;
        window.__qm.trackFights(20005 + i * 10); // no result: fled
    }
    const s = JSON.parse(storage.gigaMobStats).Griffin;
    assert.equal(s.r, 'ffffffffff');
    assert.equal(s.rt, 10);
    assert.deepEqual(plain(window.__qm.losingMobs()).map(m => m.name), ['Griffin']);
});

test('world raid and arena fights never make a kind losing (raids end without a kill by design)', () => {
    const storage = {};
    const { window } = questGame(storage);
    const types = [['Age-Old Mimic', { battleType: 'worldraid' }], ['Swordbearer of Finesse', { battleType: 'arena', isArenaBattle: true }]];
    let n = 0;
    for (const [name, extra] of types) for (let i = 0; i < 6; i++) {
        window.inBattle = true;
        window.gigaBattle = { battle: Object.assign({ uuid: 'b' + n++, opponents: { x: { name } } }, extra) };
        window.__qm.trackFights(20000 + n * 10);
        window.inBattle = false;
        window.__qm.trackFights(20005 + n * 10);
    }
    assert.deepEqual(plain(window.__qm.losingMobs()), []);
    assert.equal(JSON.parse(storage.gigaMobStats)['Age-Old Mimic'].fights, 6); // still counted for stats
});
