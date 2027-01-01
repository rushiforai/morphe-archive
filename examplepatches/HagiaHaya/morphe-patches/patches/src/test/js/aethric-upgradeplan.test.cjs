// Run with node --test patches/src/test/js/aethric-upgradeplan.test.cjs
// Upgrade Planner: ranks gear upgrade paths per slot (worn item or a spare) by gain per gold.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, plain } = require('./aethric-quest-harness.cjs');

const MAGE = 29;
const mat = (id, amount) => ({ amount, material: { id, name: id } });
const tiamat = (over = {}) => Object.assign({
    uuid: 't1', name: 'Tiamat Staff', archetype_name: 'Kostur Tiamata', place: 'weapon', type: 'weapon', level: 1, tier: 7, quality_id: 'ornate',
    magic_bonus: 325, upgradable: true, useable_by: [MAGE], upgrade_stats: { magic_bonus: 84 }, upgrade_cost_gold: 813750,
    upgrade_cost_orns: 20, upgrade_cost_time: 60, upgrade_materials: [mat('rd', 3)]
}, over);
const robe = (over = {}) => Object.assign({
    uuid: 'r8', name: 'Legendary Robe', archetype_name: 'Szata Wysokich Fomorian', place: 'torso', type: 'armor', level: 8, tier: 7, quality_id: 'legendary',
    magic_defense_bonus: 405, defense_bonus: 103, upgradable: true, useable_by: [MAGE], upgrade_stats: { magic_defense_bonus: 22, defense_bonus: 5 },
    upgrade_cost_gold: 235000, upgrade_cost_orns: 80, upgrade_cost_time: 2880, upgrade_materials: [mat('silver', 24), mat('bone', 24)]
}, over);

function qm() {
    const g = questGame();
    return { g, q: g.window.__qm };
}

test('path: exact next step, then half the first gain; gold base x level; materials 3 x level; whetstones on weapons', () => {
    const { q } = qm();
    const p = plain(q.upgradePath(tiamat(), 4));
    assert.deepEqual(p.map(s => [s.from, s.to]), [[1, 2], [2, 3], [3, 4]]);
    assert.deepEqual(p.map(s => s.gain.magic), [84, 42, 42]);
    assert.deepEqual(p.map(s => s.gold), [813750, 1627500, 2441250]);
    assert.deepEqual(p.map(s => s.mats.rd), [3, 6, 9]);
    assert.deepEqual(p.map(s => s.whetstone), ['upgrade_weapon_2', 'upgrade_weapon_3', null]);
    assert.deepEqual(p.map(s => s.exact), [true, false, false]);
    assert.equal(p[0].minutes, 60);
    assert.equal(p[1].minutes, null);
    assert.equal(p[1].orns, null);
});

test('path from +2 or more repeats the exact gain; stops at +10; armor gets no whetstone', () => {
    const { q } = qm();
    const p = plain(q.upgradePath(robe(), 12));
    assert.deepEqual(p.map(s => [s.from, s.to]), [[8, 9], [9, 10]]);
    assert.deepEqual(p.map(s => s.gain.magic_defense), [22, 22]);
    assert.deepEqual(p.map(s => s.gain.defense), [5, 5]);
    assert.deepEqual(p.map(s => s.gold), [235000, 264375]);
    assert.deepEqual(p.map(s => s.mats.silver), [24, 27]);
    assert.deepEqual(p.map(s => s.whetstone), [null, null]);
    assert.deepEqual(plain(q.upgradePath(robe({ level: 10 }), 10)), []);
});

test('running upgrade counts as its target, no step', () => {
    const { q } = qm();
    assert.deepEqual(plain(q.upgradePath(robe(), 9, { fromLevel: 9 })), []);
    const p = plain(q.upgradePath(robe(), 10, { fromLevel: 9 }));
    assert.equal(p.length, 1);
    assert.deepEqual([p[0].from, p[0].to, p[0].gold, p[0].exact], [9, 10, 264375, false]);
});

test('candidates: usable by job id, unlocked, upgradable, by slot', () => {
    const { q } = qm();
    const worn = robe();
    const inv = [worn, robe({ uuid: 'o1', level: 1, quality_id: 'ornate' }), robe({ uuid: 'war', useable_by: [] }),
        robe({ uuid: 'lk', locked: true }), robe({ uuid: 'no', upgradable: false }), tiamat(), { uuid: 'acc', place: 'acc', type: 'armor', upgradable: false, useable_by: [MAGE] }];
    const c = plain(q.upgradeCandidates(inv, { torso: worn }, { job_id: MAGE }));
    assert.deepEqual(Object.keys(c).sort(), ['head', 'legs', 'torso', 'ward', 'weapon']);
    assert.equal(c.torso.worn.uuid, 'r8');
    assert.deepEqual(c.torso.spares.map(i => i.uuid), ['o1']);
    assert.deepEqual(c.weapon.spares.map(i => i.uuid), ['t1']);
    assert.equal(c.weapon.worn, null);
});

// ---- Region stats ---------------------------------------------------------------------------
const REGIONS = [
    { uuid: 'mines', tier: 7, bounds: [{ left: 0, right: 100, top: 0, bottom: 100 }] },
    { uuid: 'lakes', tier: 8, bounds: [{ left: 200, right: 300, top: 0, bottom: 100 }] }
];
const fight = (x, outcome, ms, exp, ts = 1) => ({ ts, type: 'world:monster', x, y: 50, outcome, ms, exp, foes: [{ name: 'Orc', level: 160 }] });

test('region stats: win rate, seconds, xp per region tier', () => {
    const { q } = qm();
    const rows = [];
    for (let i = 0; i < 30; i++) rows.push(fight(50, 'won', 2000, 80000));
    for (let i = 0; i < 10; i++) rows.push(fight(50, 'lost', 4000, 0));
    for (let i = 0; i < 5; i++) rows.push(fight(250, 'won', 3000, 120000));
    rows.push(fight(50, 'raid', 9000, 0), fight(500, 'won', 1000, 5));
    const s = plain(q.regionStats(rows, REGIONS, 7));
    assert.deepEqual([s.now.fights, s.now.p, s.now.seconds, s.now.xp, s.now.estimated], [40, 0.75, 2.5, 80000, false]);
    assert.deepEqual([s.next.fights, s.next.p, s.next.seconds, s.next.xp, s.next.estimated], [5, 0.77, 3, 120000, true]);
});

test('no rows: estimated stats', () => {
    const { q } = qm();
    const s = plain(q.regionStats([], REGIONS, 7));
    assert.deepEqual([s.now.p, s.now.seconds, s.now.xp, s.now.estimated], [0.98, 2, 80000, true]);
    assert.deepEqual([s.next.p, s.next.seconds, s.next.xp, s.next.estimated], [0.77, 2, 80000, true]);
});

test('top tier: next is null', () => {
    const { q } = qm();
    assert.equal(plain(q.regionStats([], REGIONS, 8)).next, null);
});

test('battle log recent: newest first, only the last N days', async () => {
    const day = 86400000, now = 100 * day;
    const g = questGame({ gigaBattleLogLite: JSON.stringify([{ ts: now - 9 * day, outcome: 'won' }, { ts: now - 2 * day, outcome: 'lost' }, { ts: now - day, outcome: 'won' }]) });
    g.clock.now = now;
    const rows = plain(await g.window.__qm.battleLogRecent(7));
    assert.deepEqual(rows.map(r => r.ts), [now - day, now - 2 * day]);
});

// ---- Value of a gear change ---------------------------------------------------------------
const MAGE_STATS = { magic: 1090, attack: 297, defense: 414, magic_defense: 1557, hp: 2827, ward: 2768 };

test('gear test anchor: +49 weapon magic on 1,090 magic gives about +2.9% at p 0.98', () => {
    const { q } = qm();
    const g = q.gearGain(MAGE_STATS, Object.assign({}, MAGE_STATS, { magic: 1139 }), { p: 0.98, seconds: 2.1, xp: 83000 });
    assert.ok(g > 0.025 && g < 0.035, g);
});

// Weapon test on the bed mage (2026-12-30, tier 8, 1,145 fights in alternating 15-minute blocks):
// the Crystal Staff +4 (421 magic, +44 resistance) killed 5.4% slower than the Tiamat Staff +4
// (497 magic) and lost more HP, not less (1.13, range 0.88-1.43); won 86% against 93%. The model
// rated the Crystal staff 4.6% better (resistance weighted from one tier-7 test).
test('tier-8 weapon test: the weaker staff with a little resistance is worse, both now and next tier', () => {
    const { q } = qm();
    const tiamat = { magic: 1337, attack: 121, defense: 724, magic_defense: 1714, hp: 4365, ward: 4358 };
    const crystal = Object.assign({}, tiamat, { magic: 1337 - 497 + 421, magic_defense: 1714 + 44 });
    assert.ok(q.gearGain(tiamat, crystal, { p: 0.6, seconds: 3.9, xp: 117600 }) < -0.01);
    assert.ok(q.gearGain(tiamat, crystal, { p: 0.77, seconds: 3.9, xp: 117600 }) < -0.01);
});

// The tier-7 shield test still holds: Archrune Shield +3 (+136 resistance, +4% ward) clearly better.
test('tier-7 shield test: more resistance is still a clear gain', () => {
    const { q } = qm();
    const gryphon = { magic: 1139, attack: 297, defense: 414, magic_defense: 1557, hp: 2827, ward: 2768 };
    const archrune = Object.assign({}, gryphon, { magic_defense: 1557 + 136, ward: Math.round(2768 + 0.04 * 2827) });
    assert.ok(q.gearGain(gryphon, archrune, { p: 0.98, seconds: 2.1, xp: 83000 }) > 0.02);
});

test('resistance matters more where fights are lost', () => {
    const { q } = qm();
    const more = Object.assign({}, MAGE_STATS, { magic_defense: 1693 });
    const easy = q.gearGain(MAGE_STATS, more, { p: 0.98, seconds: 2.1, xp: 83000 });
    const hard = q.gearGain(MAGE_STATS, more, { p: 0.5, seconds: 2.1, xp: 83000 });
    assert.ok(easy > 0 && hard > 5 * easy, easy + ' ' + hard);
    assert.equal(q.gearGain(MAGE_STATS, MAGE_STATS, { p: 0.9, seconds: 2, xp: 1 }), 0);
    assert.equal(q.gearGain(MAGE_STATS, more, null), 0);
});

// Seen live on the mage: an ornate Crystal Staff +2 (359 magic, +36 resistance) was ranked over the
// worn Tiamat Staff +4 (493 magic) for tier 8. A slower kill gives the monster more turns, so the
// HP lost per fight grows with the fight's length.
test('a much weaker weapon is not worth wearing for a little resistance, even where fights are hard', () => {
    const { q } = qm();
    const hero = { magic: 1159, attack: 203, defense: 415, magic_defense: 1724, hp: 2857, ward: 2952 };
    const crystal = Object.assign({}, hero, { magic: 1159 - 493 + 359, magic_defense: 1724 + 36 });
    assert.ok(q.gearGain(hero, crystal, { p: 0.5, seconds: 3, xp: 120000 }) < 0);
    assert.ok(q.gearGain(hero, crystal, { p: 0.98, seconds: 2.1, xp: 83000 }) < 0);
    // and more magic now also helps survival where fights are lost
    const more = Object.assign({}, hero, { magic: hero.magic + 42 });
    assert.ok(q.gearGain(hero, more, { p: 0.5, seconds: 3, xp: 120000 }) > q.gearGain(hero, more, { p: 0.98, seconds: 2.1, xp: 83000 }));
});

test('two-handed weapon loses the off-hand; ward bonus is a percentage of max HP', () => {
    const { q } = qm();
    const worn = { uuid: 'w', magic_bonus: 444, attack_bonus: 75 };
    const shield = { uuid: 's', ward_bonus: 39, magic_defense_bonus: 0 };
    const big = { uuid: 'b', magic_bonus: 600, is_double_handed: true };
    const s = plain(q.heroStatsWith(MAGE_STATS, worn, big, 'weapon', { weapon: worn, ward: shield }));
    assert.equal(s.magic, 1090 - 444 + 600);
    assert.equal(s.attack, 297 - 75);
    assert.equal(s.ward, Math.round(2768 - 0.39 * 2827));
    const one = plain(q.heroStatsWith(MAGE_STATS, shield, { uuid: 'a', ward_bonus: 43, magic_defense_bonus: 136 }, 'ward', { weapon: worn, ward: shield }));
    assert.equal(one.magic_defense, 1557 + 136);
    assert.equal(one.ward, Math.round(2768 + 0.04 * 2827));
});

test('blend: 0.4 at 169 for tier 8 at 175, 0.9 at 174, 0 at 164, 0.5 when unknown', () => {
    const { q } = qm();
    const near = (a, b) => Math.abs(a - b) < 1e-9;
    assert.ok(near(q.blendWeight(169, 7), 0.4));
    assert.ok(near(q.blendWeight(174, 7), 0.9));
    assert.equal(q.blendWeight(164, 7), 0);
    assert.equal(q.blendWeight(175, 7), 1);
    assert.equal(q.blendWeight(180, 8), 0.5);
});

// ---- The plan --------------------------------------------------------------------------------
const HERO = Object.assign({ job_id: MAGE, level: 169, tier: 7, gold: 30000000 }, MAGE_STATS);
const STATS = { now: { p: 0.98, seconds: 2.1, xp: 83000 }, next: { p: 0.5, seconds: 3, xp: 120000 } };
const stack = (id, count, extra = {}) => Object.assign({ uuid: 'm-' + id, id, type: 'material', count }, extra);
const ornateRobe = () => robe({ uuid: 'o1', name: 'Ornate Robe', level: 1, quality_id: 'ornate', magic_defense_bonus: 307, defense_bonus: 80,
    upgrade_stats: { magic_defense_bonus: 63, defense_bonus: 15 }, upgrade_cost_gold: 29375, upgrade_cost_orns: 10, upgrade_cost_time: 60,
    upgrade_materials: [mat('silver', 3), mat('bone', 3)] });

test('ornate spare beats worn +9 → +10', () => {
    const { q } = qm();
    const worn = robe();
    const inv = [worn, ornateRobe(), stack('silver', 500), stack('bone', 500)];
    const rows = plain(q.planUpgrades(inv, { torso: worn }, HERO, STATS, { r8: { to: 9, readyAt: 0 } }, { reserve: 10000000 }));
    const body = rows.filter(r => r.slot === 'torso');
    const ornate = body.find(r => r.item.uuid === 'o1');
    const mine = body.find(r => r.item.uuid === 'r8');
    assert.ok(ornate && !ornate.blocked, JSON.stringify(ornate && ornate.blocked));
    assert.ok(body.indexOf(ornate) < body.indexOf(mine), 'ornate ranks first');
    assert.equal(ornate.wear, true);
    assert.equal(ornate.overtakesAt, 4);
    assert.ok(ornate.to >= 5, 'to ' + ornate.to);
    assert.ok(ornate.gainNow > 0 && ornate.gainNext > ornate.gainNow, ornate.gainNow + ' ' + ornate.gainNext);
    assert.equal(mine.blocked.reason, 'running');
    assert.match(mine.blocked.text, /\+9/);
});

test('blocked rows say why', () => {
    const { q } = qm();
    const t = tiamat({ level: 4, magic_bonus: 493, upgrade_stats: { magic_bonus: 42 }, upgrade_cost_gold: 3255000, upgrade_materials: [mat('rd', 12)] });
    t.upgrade_materials[0].material.name = 'Red Draconite';
    const rows = plain(q.planUpgrades([t, stack('rd', 3)], { weapon: t }, HERO, STATS, {}, { reserve: 10000000 }));
    const r = rows.find(x => x.item.uuid === 't1');
    assert.equal(r.blocked.reason, 'material');
    assert.match(r.blocked.text, /12 Red Draconite/);
    assert.match(r.blocked.text, /have 3/);
});

test('reserve blocks a step; a whetstone step needs no gold', () => {
    const { q } = qm();
    const worn = tiamat({ uuid: 'w0', level: 8, magic_bonus: 300, upgrade_stats: {}, upgradable: true });
    const spare = tiamat();
    const poor = Object.assign({}, HERO, { gold: 10500000 });
    const noStone = plain(q.planUpgrades([worn, spare, stack('rd', 50)], { weapon: worn }, poor, STATS, {}, { reserve: 10000000 }));
    assert.equal(noStone.find(x => x.item.uuid === 't1').blocked.reason, 'gold');
    const stone = stack('ose', 4, { action_key: 'upgrade_weapon_2', type: 'field' });
    const withStone = plain(q.planUpgrades([worn, spare, stack('rd', 50), stone], { weapon: worn }, poor, STATS, {}, { reserve: 10000000 }));
    const r = withStone.find(x => x.item.uuid === 't1');
    assert.equal(r.blocked, null);
    assert.equal(r.steps[0].whetstone, 'upgrade_weapon_2');
});

test('higher-tier items wait', () => {
    const { q } = qm();
    const worn = robe();
    const t8 = ornateRobe();
    t8.uuid = 'h8'; t8.tier = 8;
    const rows = plain(q.planUpgrades([worn, t8, stack('silver', 500), stack('bone', 500)], { torso: worn }, HERO, STATS, {}, { reserve: 0 }));
    const r = rows.find(x => x.item.uuid === 'h8');
    assert.equal(r.blocked.reason, 'tier');
    assert.equal(r.blocked.text, 'after tier 8');
});

test('max level has no step', () => {
    const { q } = qm();
    const worn = robe({ level: 10, upgrade_stats: {} });
    const rows = plain(q.planUpgrades([worn], { torso: worn }, HERO, STATS, {}, { reserve: 0 }));
    const r = rows.find(x => x.item.uuid === 'r8');
    assert.equal(r.blocked.reason, 'max');
    assert.deepEqual(r.steps, []);
});

test('the worn item keeps its row when three better spares fill the slot', () => {
    const { q } = qm();
    const worn = tiamat({ uuid: 'worn', level: 4, magic_bonus: 493, upgrade_stats: { magic_bonus: 42 }, upgrade_cost_gold: 3255000, upgrade_materials: [mat('rd', 12)] });
    const spares = [1, 2, 3].map(i => tiamat({ uuid: 's' + i, magic_bonus: 480 + i, upgrade_stats: { magic_bonus: 120 }, upgrade_cost_gold: 1000, upgrade_materials: [mat('wood', 3)] }));
    const rows = plain(q.planUpgrades([worn].concat(spares, [stack('rd', 3), stack('wood', 99)]), { weapon: worn }, HERO, STATS, {}, { reserve: 0 }));
    const weapon = rows.filter(r => r.slot === 'weapon');
    assert.equal(weapon.length, 3);
    const mine = weapon.find(r => r.item.uuid === 'worn');
    assert.ok(mine, 'worn row kept');
    assert.equal(mine.blocked.reason, 'material');
});

test('without next-tier regions only the region now counts', () => {
    const { q } = qm();
    const worn = robe();
    const rows = plain(q.planUpgrades([worn, ornateRobe(), stack('silver', 500), stack('bone', 500)], { torso: worn }, HERO,
        { now: STATS.now, next: null }, { r8: { to: 9 } }, { reserve: 0 }));
    const r = rows.find(x => x.item.uuid === 'o1');
    assert.equal(r.gainNext, 0);
    assert.ok(Math.abs(r.gain - r.gainNow) < 1e-12);
});

// ---- Running upgrades, upgrade log, next step ------------------------------------------------
async function settle(g) { for (let i = 0; i < 6; i++) await g.flush(); }
const upgradeRows = async g => plain(await g.window.__qm.battleLogAll()).filter(r => r.type === 'upgrade');

test('blacksmith visit remembers running upgrades and logs finished ones', async () => {
    const storage = {};
    const g = questGame(storage);
    g.clock.now = 5000000;
    const staff = { uuid: 't1', name: 'Tiamat Staff (Level 3)', place: 'weapon', level: 3, magic_bonus: 451, upgrade_cost_gold: 2441250, upgrade_cost_orns: 60, upgrade_cost_time: 180 };
    g.window.__qm.noteSmithState({ ongoingUpgrades: [{ item: staff, level: 4, time_left: 179 }], finishedUpgrades: [] }, g.clock.now);
    const known = JSON.parse(storage.gigaUpgradesOngoing);
    assert.equal(known.t1.to, 4);
    assert.equal(known.t1.readyAt, 5000000 + 179 * 60000);
    const done = Object.assign({}, staff, { name: 'Tiamat Staff (Level 4)', level: 4, magic_bonus: 493 });
    g.window.__qm.noteSmithState({ ongoingUpgrades: [], finishedUpgrades: [{ item: done, level: 4 }] }, g.clock.now + 3 * 3600000);
    await settle(g);
    const rows = await upgradeRows(g);
    assert.equal(rows.length, 1);
    assert.deepEqual([rows[0].from, rows[0].to, rows[0].gain.magic, rows[0].gold, rows[0].via, rows[0].place], [3, 4, 42, 2441250, 'blacksmith', 'weapon']);
    assert.ok(!JSON.parse(storage.gigaUpgradesOngoing).t1);
    // Seen again (the card stays until dismissed): logged once only.
    g.window.__qm.noteSmithState({ ongoingUpgrades: [], finishedUpgrades: [{ item: done, level: 4 }] }, g.clock.now + 3 * 3600000);
    await settle(g);
    assert.equal((await upgradeRows(g)).length, 1);
});

test('whetstone step posts the stone and logs it', async () => {
    const g = questGame({});
    g.responses['GET /api/inventory/'] = { success: true, result: [{ uuid: 'sx', id: 'stone-id', action_key: 'upgrade_weapon_2', count: 4 }] };
    const row = { slot: 'weapon', item: tiamat(), blocked: null, steps: [{ from: 1, to: 2, gain: { magic: 84 }, gold: 813750, whetstone: 'upgrade_weapon_2', minutes: 60, orns: 20 }] };
    const res = plain(await g.window.__qm.doUpgradeStep(row));
    await settle(g);
    assert.equal(res.ok, true, res.message);
    const post = g.calls.find(c => c[0] === 'post' && /\/api\/player\/$/.test(c[1]));
    assert.deepEqual(plain(post[2]), { type_id: 'stone-id', action: 'item', target_uuid: 't1' });
    const rows = await upgradeRows(g);
    assert.deepEqual([rows[0].from, rows[0].to, rows[0].via, rows[0].gold], [1, 2, 'whetstone', 0]);
});

test('blacksmith step needs the Blacksmith open, then starts and is remembered', async () => {
    const storage = {};
    const g = questGame(storage);
    const t = tiamat({ level: 3, magic_bonus: 451 });
    const row = { slot: 'weapon', item: t, blocked: null, steps: [{ from: 3, to: 4, gain: { magic: 42 }, gold: 2441250, whetstone: null, minutes: 180, orns: 60 }] };
    const closed = plain(await g.window.__qm.doUpgradeStep(row));
    assert.equal(closed.ok, false);
    assert.match(closed.message, /Blacksmith/);
    const started = [];
    g.window.gigaSmith = { canUpgrade: () => true, gigaUpgrade: (uuid, cb) => { started.push(uuid); cb(true, { success: true }); } };
    const res = plain(await g.window.__qm.doUpgradeStep(row));
    assert.equal(res.ok, true, res.message);
    assert.deepEqual(started, ['t1']);
    assert.equal(JSON.parse(storage.gigaUpgradesOngoing).t1.to, 4);
});

test('blocked row is refused', async () => {
    const g = questGame({});
    const res = plain(await g.window.__qm.doUpgradeStep({ item: tiamat(), blocked: { reason: 'gold', text: 'below the gold reserve' }, steps: [] }));
    assert.deepEqual([res.ok, res.message], [false, 'below the gold reserve']);
});

// ---- Upgrades section ------------------------------------------------------------------------
function texts(node, out = []) {
    if (!node) return out;
    if (typeof node.textContent === 'string' && node.textContent) out.push(node.textContent);
    (node.children || []).forEach(c => texts(c, out));
    return out;
}

function planGame() {
    const storage = { gigaUpgradesOngoing: JSON.stringify({ r8: { to: 9, readyAt: 1e12, name: 'Legendary Robe', place: 'torso' } }) };
    const g = questGame(storage);
    const worn = robe();
    Object.assign(g.window.currentUser, HERO, { equipment: { torso: worn } });
    g.responses['GET /api/inventory/'] = { success: true, result: [worn, ornateRobe(), stack('silver', 500), stack('bone', 500)] };
    return g;
}

test('Automation tab has an Upgrades section with ranked rows', async () => {
    const g = planGame();
    const tab = g.window.__qm.buildAutomationTab();
    await settle(g);
    const all = texts(tab);
    assert.ok(all.includes('Upgrades'), 'section title');
    const first = all.find(t => /^1\. /.test(t));
    assert.match(first, /^1\. Body: Ornate Robe \+1 → \+\d+, then wear it/);
    assert.ok(all.some(t => /overtakes worn Legendary Robe \+9 at \+\d+/.test(t)), 'overtakes line: ' + all.filter(t => /overtakes/.test(t)).join(' | '));
    assert.ok(all.some(t => /now \+\d+\.\d%/.test(t) && /· projected/.test(t)), 'gain line');
    assert.ok(all.includes('Do next step'), 'button');
    assert.ok(all.some(t => /upgrading to \+9/.test(t)), 'running row');
    assert.ok(all.some(t => /^Running at the Blacksmith: Legendary Robe → \+9/.test(t)), 'running footer');
});

test('Quick Upgrade panel shows the plan rank', async () => {
    const g = planGame();
    g.window.gigaSmith = { shop: { uuid: 'smith' }, ongoingUpgrades: [], finishedUpgrades: [], canUpgrade: () => true, gigaUpgrade() {} };
    g.window.gigaOpenQuickUpgrade();
    await settle(g);
    const panel = g.document.body.children.find(c => c && c.id === 'giga-upgrade-panel');
    const all = texts(panel);
    assert.ok(all.some(t => /^Plan #1: Body: Ornate Robe \+1 → \+\d+, then wear it/.test(t)), all.join(' | '));
});

// Seen live (2026-12-30): after collecting legs +1 -> +2, Auto Upgrade started +2 -> +3 on the same
// visit; the "finished" card (level 2) was then matched to the NEW running upgrade, logged as a
// bogus "2 -> 2" row every second, and the running upgrade was forgotten (so the slot looked free
// and the game refused a second start).
test('a finished card is only matched to the upgrade it finished; the next step on the same item stays known', async () => {
    const storage = {};
    const g = questGame(storage);
    g.clock.now = 5000000;
    const legs1 = { uuid: 'L', name: 'Boots', place: 'legs', level: 1, defense_bonus: 100, upgrade_cost_gold: 1000, upgrade_cost_time: 60 };
    g.window.__qm.noteSmithState({ ongoingUpgrades: [{ item: legs1, level: 2, time_left: 1 }], finishedUpgrades: [] }, g.clock.now);
    const legs2 = Object.assign({}, legs1, { level: 2, defense_bonus: 120, upgrade_cost_gold: 2000, upgrade_cost_time: 120 });
    // collected (finished card shows level 2) and the next step started at once
    const smith = { ongoingUpgrades: [{ item: legs2, level: 3, time_left: 120 }], finishedUpgrades: [{ item: legs2, level: 2 }] };
    for (let i = 0; i < 5; i++) { g.window.__qm.noteSmithState(smith, g.clock.now + 120000 + i * 1000); await settle(g); }
    const rows = await upgradeRows(g);
    assert.deepEqual(rows.map(r => [r.from, r.to]), [[1, 2]], 'one row for the finished step only');
    assert.equal(rows[0].gain.defense, 20);
    assert.equal(JSON.parse(storage.gigaUpgradesOngoing).L.to, 3, 'the next step is still known as running');
});

// The player's rule (2026-12-31): a spare is worth upgrading only if, somewhere on its path, it
// overtakes the worn item at the level the plan takes THAT item to (with Paths Per Slot the worn
// item keeps climbing too). Otherwise the gold ends in an item that is never worn.
test('a spare must overtake the worn item at its planned level, not at its level today', () => {
    const { q } = qm();
    const worn = robe({ level: 8, upgrade_stats: { magic_defense_bonus: 22, defense_bonus: 5 } }); // plan: +8 -> up to +10
    const good = ornateRobe();                                                                       // 307 md, +63 then +32/level
    const weak = Object.assign(ornateRobe(), { uuid: 'w1', name: 'Weak Robe', magic_defense_bonus: 300, upgrade_stats: { magic_defense_bonus: 12, defense_bonus: 2 } });
    const rows = plain(q.planUpgrades([worn, good, weak, stack('silver', 999), stack('bone', 999)], { torso: worn }, HERO, STATS, {}, { reserve: 0 }));
    const mine = rows.find(r => r.item.uuid === 'r8');
    const g = rows.find(r => r.item.uuid === 'o1');
    const w = rows.find(r => r.item.uuid === 'w1');
    assert.ok(mine && mine.to > 8, 'the worn robe has its own path');
    assert.equal(g.wornTo, mine.to);
    assert.ok(g.beatsWornAt >= 2 && g.beatsWornAt < mine.to, 'the ornate robe overtakes the worn one below its level: ' + g.beatsWornAt);
    assert.equal(g.spareWorthIt, true);
    assert.ok(!w || (w.beatsWornAt === null && w.spareWorthIt === false), 'the weak robe never does');
});

test('a spare that overtakes the worn item only above its level is not worth it', () => {
    const { q } = qm();
    const worn = robe({ level: 5, magic_defense_bonus: 380, upgrade_stats: { magic_defense_bonus: 22, defense_bonus: 5 }, upgrade_cost_gold: 146875 });
    const slow = Object.assign(ornateRobe(), { uuid: 's1', magic_defense_bonus: 250, upgrade_stats: { magic_defense_bonus: 60, defense_bonus: 15 } });
    const rows = plain(q.planUpgrades([worn, slow, stack('silver', 999), stack('bone', 999)], { torso: worn }, HERO, STATS, {}, { reserve: 0 }));
    const s = rows.find(r => r.item.uuid === 's1');
    assert.ok(s, 'the spare has a row');
    assert.ok(s.beatsWornAt == null || s.beatsWornAt >= s.wornTo, 'it catches up only at or above the worn level: ' + s.beatsWornAt + ' vs +' + s.wornTo);
    assert.equal(s.spareWorthIt, false);
});

test('the plan says where a spare overtakes the worn item, or that it never does', () => {
    const { q } = qm();
    const row = { slot: 'torso', item: { name: 'Ornate Robe' }, worn: { name: 'Legendary Robe' }, from: 1, to: 6, gold: 1, steps: [{ minutes: 60 }],
        gainNow: 0.02, gainNext: 0.03, wear: true, overtakesAt: 4, beatsWornAt: 6, wornTo: 10, exact: false };
    assert.match(q.planDetailText(row, 7, null), /overtakes worn Legendary Robe \+10 at \+6/);
    assert.match(q.planDetailText(Object.assign({}, row, { beatsWornAt: null }), 7, null), /never overtakes worn Legendary Robe \+10/);
    assert.match(q.planDetailText(Object.assign({}, row, { beatsWornAt: 10, wornTo: 8 }), 7, null), /overtakes worn Legendary Robe \+8 only at \+10: not upgraded automatically/);
});
