// Run with node --test patches/src/test/js/aethric-worldraid.test.cjs
// Auto World Raid: Auto Battle joins world raids on the map when the game allows it.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, avalonSource, itemSource, runInNewContext, plain } = require('./aethric-quest-harness.cjs');

function raidGame(raids) {
    const g = questGame();
    const { window, api, bridge } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.teleportToMobs = false; // these cases check the walking behavior
    window.autoBattleQuestOnly = false;
    window.autoWorldRaid = true;
    window.currentUser.tier = 5;
    api.raids = () => raids;
    api.mobs = () => [];
    g.infos = {};
    bridge.raidInfo = (uuid, context) => { g.calls.push(['raidInfo', uuid, context]); return Promise.resolve(g.infos[uuid] || { can_battle: true }); };
    bridge.startRaid = (raid, ok) => { g.calls.push(['startRaid', raid.uuid, raid.context]); ok(true); };
    g.battle = async (n, step = 1000) => { for (let i = 0; i < n; i++) { g.clock.now += step; window.battleTick(); await g.flush(); } };
    g.started = () => g.calls.filter(c => c[0] === 'startRaid').map(c => c[1]);
    return g;
}
const raid = (uuid, x, extra) => Object.assign({ uuid, context: 'worldraid', name: 'Raid ' + uuid, tier: 5, level: 120, x, y: 0, range: 18, is_berserk: false }, extra);

test('a raid in reach that the game lets us fight is joined; Auto Battle then plays the turns', async () => {
    const g = raidGame([raid('r1', 10)]);
    await g.battle(3);
    assert.deepEqual(g.calls.filter(c => c[0] === 'raidInfo').map(c => c.slice(1)), [['r1', 'worldraid']]);
    assert.deepEqual(g.started(), ['r1']);
    assert.match(g.toast.textContent, /Raid: fighting Raid r1/);
});

test('raids above the hero tier, berserk ones, refused ones and cooldowns are skipped', async () => {
    const g = raidGame([raid('hi', 5, { tier: 6 }), raid('bz', 6, { is_berserk: true }), raid('cd', 7), raid('ok', 9)]);
    g.infos.cd = { can_battle: false, cooldown: 30 };
    await g.battle(8);
    assert.ok(!g.calls.some(c => c[1] === 'hi' || c[1] === 'bz'), 'never asked');
    assert.deepEqual(g.started(), ['ok']);
    const asked = g.calls.filter(c => c[0] === 'raidInfo' && c[1] === 'cd').length;
    await g.battle(20 * 60, 1000);
    assert.equal(g.calls.filter(c => c[0] === 'raidInfo' && c[1] === 'cd').length, asked, 'cooldown respected');
});

test('a raid out of reach is walked to first; off means raids are left alone', async () => {
    const g = raidGame([raid('far', 30)]);
    g.api.walkInstant = false;
    await g.battle(1);
    assert.deepEqual(g.calls.filter(c => c[0] === 'walk').map(c => [c[1], c[2]])[0], [30, 0]);
    assert.deepEqual(g.started(), []);
    const h = raidGame([raid('r1', 5)]);
    h.window.autoWorldRaid = false;
    await h.battle(5);
    assert.deepEqual(h.calls.filter(c => c[0] === 'raidInfo'), []);
});

test('the bridges list raids on the map and start a solo raid battle like the preflight', () => {
    const bridgeSrc = avalonSource.match(/    const gigaNode = id =>[\s\S]*?window\.gigaSceneApi = \{[\s\S]*?\n            \};/)[0];
    const node = { entity: { uuid: 'R', context: 'worldraid', name: 'Dragon', tier: 5, level: 99, is_berserk: false, location: [7, 3] }, getInteractionRange: () => 18 };
    const ctx = { window: { app: { $t: k => k } }, gigaSelf: { populations: { raids: { nodes: { n1: node, n2: { removed: true, entity: {} } } } } },
        T: {}, W: { metaHints: [] }, xi: () => true, Ks: () => {}, j: {}, se: () => 0, pt: () => false, si: () => false, vh: 10 };
    runInNewContext(bridgeSrc, ctx);
    assert.deepEqual(plain(ctx.window.gigaSceneApi.raids()), [{ uuid: 'R', context: 'worldraid', name: 'Dragon', tier: 5, level: 99, is_berserk: false, x: 3, y: 7, range: 18 }]);
    assert.match(itemSource, /startRaid: \(raid, ok, fail\) => \{[\s\S]{0,300}J\.requestBattle\(\{\s*type: raid\.context,\s*uuid: raid\.uuid/);
    assert.match(itemSource, /raidInfo: \(uuid, context\) => V\(ri, \{/);
});

test('auto world raid is saved and on the Automation tab', () => {
    const storage = {};
    const g = questGame(storage);
    const tab = g.window.__qm.buildAutomationTab();
    assert.ok(tab.children.some(r => r.children && r.children[0] && r.children[0].children && r.children[0].children[0] && r.children[0].children[0].textContent === 'Auto World Raid'));
    g.window.autoWorldRaid = true; g.window.saveProfile();
    assert.equal(questGame(storage).window.autoWorldRaid, true);
});
