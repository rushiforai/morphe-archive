// Run with node --test patches/src/test/js/aethric-loganalysis.test.cjs
// From the Battle Log analysis (317 fights): raid fights logged as "fled" with no reward, raids
// halving XP per minute, monsters far below the hero paying a fraction of the XP, and Arisen
// monsters never beaten (0 of 9).
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element, plain, avalonSource, quick } = require('./aethric-quest-harness.cjs');

/* ---- 1. Raid logging --------------------------------------------------- */

test('a world raid fight is logged as "raid", not "fled"', async () => {
    const g = questGame();
    const { window } = g;
    window.inBattle = true;
    window.gigaBattle = { battle: { uuid: 'r1', battleType: 'worldraid', isRaid: true, opponents: { m: { name: 'Age-Old Mimic', hp: 3000000, total_hp: 3000000 } } } };
    window.__qm.trackFights(g.clock.now);
    g.clock.now += 1800;
    window.inBattle = false;
    window.__qm.trackFights(g.clock.now);
    const rows = plain(await window.__qm.battleLogAll());
    assert.equal(rows[0].outcome, 'raid');
});

test('reward notifications (World Raid Complete, achievements) are logged with gold, orns, XP and items', async () => {
    const g = questGame();
    g.window.gigaNoteNotifications([
        { title: 'World Raid Complete #4', subtitle: 'Age-Old Mimic', gold: 17918, orns: 2500, exp: 120000, items: [{ name: 'Mythril' }] },
        { title: 'Boss Slayer IV', subtitle: 'Achievement Unlocked', orns: 10000 },
        { title: 'Nothing paid' }
    ]);
    await g.flush();
    const rows = plain(await g.window.__qm.battleLogAll());
    assert.deepEqual(rows.map(r => [r.type, r.title, r.subtitle, r.gold, r.orns, r.exp]), [
        ['reward', 'World Raid Complete #4', 'Age-Old Mimic', 17918, 2500, 120000],
        ['reward', 'Boss Slayer IV', 'Achievement Unlocked', 0, 10000, 0]
    ]);
    assert.deepEqual(rows[0].items, ['Mythril']);
});

test('the notification loader hands its results to Quick Hacks', () => {
    const { readFileSync, readdirSync } = require('node:fs');
    const { join } = require('node:path');
    const dir = join(__dirname, '../../main/resources/aethric/bundles');
    const common = readFileSync(join(dir, readdirSync(dir).find(f => f.startsWith('common-'))), 'utf8');
    assert.match(common, /window\.gigaNoteNotifications\(t\.data\.result\)/);
});

/* ---- 2. Raid limit ----------------------------------------------------- */

function raidGame(raids) {
    const g = questGame();
    const { window, api, bridge } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.teleportToMobs = false; // these cases check the walking behavior
    window.autoWorldRaid = true;
    window.currentUser.tier = 5;
    api.raids = () => raids;
    api.mobs = () => [];
    bridge.raidInfo = () => Promise.resolve({ can_battle: true });
    bridge.startRaid = (raid, ok) => { g.calls.push(['startRaid', raid.uuid]); ok(true); };
    g.battle = async (n, step = 1000) => { for (let i = 0; i < n; i++) { g.clock.now += step; window.battleTick(); await g.flush(); } };
    g.started = () => g.calls.filter(c => c[0] === 'startRaid').map(c => c[1]);
    return g;
}
const raid = (uuid, x) => ({ uuid, context: 'worldraid', name: 'Raid ' + uuid, tier: 5, level: 120, x, y: 0, range: 18, is_berserk: false });

test('Raid Range: raids farther than the chosen range are left alone', async () => {
    const g = raidGame([raid('far', 60)]);
    g.window.raidRange = 40;
    g.api.walkInstant = false;
    await g.battle(3);
    assert.deepEqual(g.calls.filter(c => c[0] === 'walk'), []);
    g.window.raidRange = 80;
    await g.battle(1);
    assert.equal(g.calls.filter(c => c[0] === 'walk').length, 1);
});

test('Raids Every: after joining one raid, the next waits the chosen minutes', async () => {
    const g = raidGame([raid('a', 5), raid('b', 6)]);
    g.window.raidEvery = 20;
    await g.battle(3);
    assert.deepEqual(g.started(), ['a']);
    await g.battle(10 * 60);
    assert.deepEqual(g.started(), ['a'], 'b waits');
    await g.battle(11 * 60);
    assert.equal(g.started().length, 2, 'the next raid after 20 minutes');
});

/* ---- 3. Level preference / 4. Arisen ----------------------------------- */

function mobGame(mobs) {
    const g = questGame();
    const { window, api } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.xpRegion = 'off';
    window.preferBestMobs = false;
    window.currentUser.level = 150;
    const bar = g.document.getElementById('giga-right-bar');
    bar.replaceChildren();
    for (const m of mobs) bar.appendChild(Object.assign(element(), { id: m.id }));
    g.setMobs(mobs.map(m => Object.assign({ type_id: 't-' + m.id, name: 'Mob ' + m.id, y: 0 }, m)));
    api.mob = id => { const m = mobs.find(x => x.id === id); return m && { x: m.x, y: 0 }; };
    api.engage = id => g.calls.push(['engage', id]);
    api.fightRange = () => 23;
    g.engaged = () => g.calls.filter(c => c[0] === 'engage').map(c => c[1]);
    return g;
}

test('a monster 60+ levels below the hero is passed over when a level-matched one is in reach', () => {
    const g = mobGame([{ id: 'low', x: 1, level: 80 }, { id: 'ok', x: 9, level: 140 }]);
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['ok']);
});

test('only low monsters around: they are fought (better than nothing)', () => {
    const g = mobGame([{ id: 'low', x: 1, level: 80 }]);
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['low']);
});

test('a monster 40+ levels above the hero is never picked', () => {
    const g = mobGame([{ id: 'high', x: 1, level: 195 }]);
    g.window.battleTick();
    assert.deepEqual(g.engaged(), []);
});

test('Prefer Level-Matched Monsters off: the nearest is fought as before', () => {
    const g = mobGame([{ id: 'low', x: 1, level: 80 }, { id: 'ok', x: 9, level: 140 }]);
    g.window.preferLevelMatched = false;
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['low']);
});

test('Arisen monsters are skipped (Skip Arisen Mobs on by default)', () => {
    const g = mobGame([{ id: 'ar', x: 1, level: 150, is_arisen: true }, { id: 'ok', x: 9, level: 150 }]);
    assert.equal(g.window.skipArisenMobs, true);
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['ok']);
});

test('the map bridge reports each monster\'s level and Arisen/berserk/boss flags', () => {
    const mobs = avalonSource.split('mobs: () => {')[1].split('return out;')[0];
    for (const f of ['level', 'is_arisen', 'is_berserk', 'is_boss']) assert.match(mobs, new RegExp(f + ': '), f);
});

test('the new settings are saved and on their tabs', () => {
    const storage = {};
    const g = questGame(storage);
    const labels = [];
    const walk = n => { if (!n) return; if (n.tagName === undefined && typeof n.textContent === 'string' && n.textContent) labels.push(n.textContent); (n.children || []).forEach(walk); };
    walk(g.window.__qm.buildAutomationTab());
    walk(g.window.__qm.buildFiltersTab());
    for (const l of ['Raid Range', 'Raids Every', 'Prefer Level-Matched Monsters', 'Skip Arisen Mobs']) assert.ok(labels.includes(l), l);
    Object.assign(g.window, { raidRange: 80, raidEvery: 30, preferLevelMatched: false, skipArisenMobs: false });
    g.window.saveProfile();
    const w = questGame(storage).window;
    assert.deepEqual([w.raidRange, w.raidEvery, w.preferLevelMatched, w.skipArisenMobs], [80, 30, false, false]);
});
