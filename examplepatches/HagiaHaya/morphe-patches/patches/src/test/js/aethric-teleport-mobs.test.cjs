// Run with node --test patches/src/test/js/aethric-teleport-mobs.test.cjs
// Teleport to Monsters: a 1 s state sampler on the test hero showed 27% of the time walking to
// monsters and 23% walking to raids (5 tiles a second; fights take about 1 s). Auto Battle now
// teleports next to a monster or raid out of reach, as Auto Quests and XP Region already do.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element } = require('./aethric-quest-harness.cjs');

function farGame(on) {
    const g = questGame();
    const { window, api } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.xpRegion = 'off';
    window.teleportToMobs = on;
    window.healBeforeFights = false;
    const bar = g.document.getElementById('giga-right-bar');
    bar.replaceChildren();
    bar.appendChild(Object.assign(element(), { id: 'far' }));
    g.setMobs([{ id: 'far', name: 'Drake', type_id: 'drake', x: 60, y: 0, level: 150 }]);
    api.mob = () => ({ x: 60, y: 0 });
    api.fightRange = () => 23;
    api.engage = id => g.calls.push(['engage', id]);
    g.moves = kind => g.calls.filter(c => c[0] === kind).map(c => [c[1], c[2]]);
    g.battle = (n = 1) => { for (let i = 0; i < n; i++) { g.clock.now += 1000; window.battleTick(); } };
    return g;
}

test('a monster out of reach is teleported to (no walk), then fought', () => {
    const g = farGame(true);
    g.battle(1);
    assert.deepEqual(g.moves('tp'), [[60, 0]]);
    assert.deepEqual(g.moves('walk'), []);
    // The engage sends the new position first (populate), so it goes in the same tick.
    assert.deepEqual(g.calls.filter(c => c[0] === 'engage').map(c => c[1]), ['far']);
});

test('Teleport to Monsters off: the hero walks as before', () => {
    const g = farGame(false);
    g.battle(1);
    assert.deepEqual(g.moves('tp'), []);
    assert.deepEqual(g.moves('walk'), [[60, 0]]);
});

test('a world raid out of reach is teleported to as well', async () => {
    const g = questGame();
    const { window, api, bridge } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.autoWorldRaid = true;
    window.teleportToMobs = true;
    window.healBeforeFights = false;
    window.currentUser.tier = 5;
    api.raids = () => [{ uuid: 'r', context: 'worldraid', name: 'Raid', tier: 5, x: 30, y: 0, range: 15, is_berserk: false }];
    api.mobs = () => [];
    bridge.raidInfo = () => Promise.resolve({ can_battle: true });
    bridge.startRaid = (raid, ok) => { g.calls.push(['startRaid', raid.uuid]); ok(true); };
    for (let i = 0; i < 3; i++) { g.clock.now += 1000; window.battleTick(); await g.flush(); }
    assert.deepEqual(g.calls.filter(c => c[0] === 'tp').map(c => [c[1], c[2]]), [[30, 0]]);
    assert.deepEqual(g.calls.filter(c => c[0] === 'startRaid').map(c => c[1]), ['r']);
});

test('Teleport to Monsters is on by default, saved, and on the Automation tab', () => {
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.teleportToMobs, true);
    const labels = [];
    const walk = n => { if (!n) return; if (n.tagName === undefined && typeof n.textContent === 'string' && n.textContent) labels.push(n.textContent); (n.children || []).forEach(walk); };
    walk(g.window.__qm.buildAutomationTab());
    assert.ok(labels.includes('Teleport to Monsters'));
    g.window.teleportToMobs = false; g.window.saveProfile();
    assert.equal(questGame(storage).window.teleportToMobs, false);
});
