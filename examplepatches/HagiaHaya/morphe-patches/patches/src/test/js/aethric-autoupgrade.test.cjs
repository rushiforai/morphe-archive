// Run with node --test patches/src/test/js/aethric-autoupgrade.test.cjs
// Auto Upgrade: carries out the Upgrade Planner's plan within the player's rules.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, fakeTown, plain } = require('./aethric-quest-harness.cjs');

const MAGE = 29;
const mat = (id, amount) => ({ amount, material: { id, name: id } });
const step = (o = {}) => Object.assign({ from: 1, to: 2, gain: { magic: 10 }, gold: 100000, whetstone: null, minutes: 60, orns: 10, mats: {}, exact: true }, o);
const row = (o = {}) => Object.assign({ slot: 'weapon', item: { uuid: 'i1', name: 'Staff', level: 1, place: 'weapon' }, worn: null, from: 1, to: 2,
    steps: [step()], gold: 100000, gain: 0.01, gainNow: 0.01, gainNext: 0.01, ratio: 1e-7, wear: false, overtakesAt: null, exact: true, blocked: null }, o);
const ctx = (o = {}) => Object.assign({ gold: 30000000, reserve: 10000000, budgetLeft: 5000000, stones: {}, keepStones: 5, now: 1 }, o);

function qm(storage = {}) {
    const g = questGame(storage);
    return { g, q: g.window.__qm };
}

// ---- Task 1: choosing actions ---------------------------------------------------------------
test('whetstones first, keep the last few', () => {
    const { q } = qm();
    const r = row({ steps: [step({ whetstone: 'upgrade_weapon_2' })], gold: 0 });
    assert.equal(plain(q.chooseUpgradeActions([r], ctx({ stones: { upgrade_weapon_2: 6 } }))).stones.length, 1);
    assert.equal(plain(q.chooseUpgradeActions([r], ctx({ stones: { upgrade_weapon_2: 5 } }))).stones.length, 0);
});

test('budget and reserve limit the steps', () => {
    const { q } = qm();
    const rows = [row({ item: { uuid: 'a' }, gain: 0.05, gold: 3000000, steps: [step({ gold: 3000000 })] }),
        row({ item: { uuid: 'b' }, gain: 0.05, gold: 3000000, steps: [step({ gold: 3000000 })] })];
    const a = plain(q.chooseUpgradeActions(rows, ctx({ budgetLeft: 5000000 })));
    assert.deepEqual(a.smith.map(r => r.item.uuid), ['a'], 'the second step would pass the daily budget');
    const b = plain(q.chooseUpgradeActions(rows, ctx({ gold: 14000000, budgetLeft: 50000000 })));
    assert.deepEqual(b.smith.map(r => r.item.uuid), ['a'], 'the second step would go below the reserve');
});

test('low-value rows are ignored', () => {
    const { q } = qm();
    // 0.1% gain for 1M gold = 0.001 per 1M: under 0.002
    const r = row({ gain: 0.001, gold: 1000000, steps: [step({ gold: 1000000 })] });
    assert.equal(plain(q.chooseUpgradeActions([r], ctx())).smith.length, 0);
});

test('material-blocked rows ask for dismantling; other blocks do not', () => {
    const { q } = qm();
    const a = plain(q.chooseUpgradeActions([row({ blocked: { reason: 'material', text: 'needs 3 x' } }), row({ item: { uuid: 'g' }, blocked: { reason: 'gold', text: 'reserve' } })], ctx()));
    assert.deepEqual(a.dismantleFor.map(r => r.item.uuid), ['i1']);
    assert.equal(a.smith.length, 0);
});

test('a spare that already beats the worn item is worn', () => {
    const { q } = qm();
    const worn = { uuid: 'w', place: 'torso' };
    const now = row({ slot: 'torso', item: { uuid: 's', level: 4, place: 'torso' }, worn, wear: true, overtakesAt: 4, from: 4, wearNow: 0.01, wearNext: 0.05 });
    const later = row({ slot: 'head', item: { uuid: 'h', level: 1, place: 'head' }, worn, wear: true, overtakesAt: 3, from: 1, wearNow: -0.01, wearNext: 0.02 });
    assert.deepEqual(plain(q.chooseUpgradeActions([now, later], ctx())).equip.map(r => r.item.uuid), ['s']);
});

// Seen in an offline replay of the mage's bag: two hoods both "beat" the worn one, and both were
// put on the wear list for the one head slot (the second would replace the first at once).
test('only the best spare per slot is worn', () => {
    const { q } = qm();
    const worn = { uuid: 'w', place: 'head' };
    const a = row({ slot: 'head', item: { uuid: 'a', level: 4, place: 'head' }, worn, wear: true, overtakesAt: 4, from: 4, wearNow: 0.03, wearNext: 0.05 });
    const b = row({ slot: 'head', item: { uuid: 'b', level: 2, place: 'head' }, worn, wear: true, overtakesAt: 2, from: 2, wearNow: 0.01, wearNext: 0.02 });
    assert.deepEqual(plain(q.chooseUpgradeActions([a, b], ctx())).equip.map(r => r.item.uuid), ['a']);
});

// Seen offline on the mage's real bag: an ornate Crystal Staff at +4 (about 419 magic) "overtook"
// the worn Tiamat Staff +4 (493 magic) on the blended gain, driven by the tier-8 estimate alone.
test('a spare that is worse for farming now is not worn, even if the blend favours it', () => {
    const { q } = qm();
    const worn = { uuid: 'tiamat', place: 'weapon' };
    const crystal = row({ slot: 'weapon', item: { uuid: 'crystal', level: 4, place: 'weapon' }, worn, wear: true, overtakesAt: 4, from: 4, wearNow: -0.03, wearNext: 0.034 });
    assert.deepEqual(plain(q.chooseUpgradeActions([crystal], ctx())).equip, []);
});

// ---- Task 2: dismantling -----------------------------------------------------------------------
const spare = (uuid, o = {}) => Object.assign({ uuid, name: uuid, base_name: uuid, type: 'weapon', place: 'weapon', tier: 6, quality_id: 'standard', quality: 'standard',
    level: 1, price_gold: 40000, upgrade_materials: [mat('rd', 3)] }, o);
const target = row({ item: spare('t', { tier: 7, quality_id: 'ornate', quality: 'ornate', level: 4 }), gain: 0.03, gold: 3255000,
    steps: [step({ from: 4, to: 5, gold: 3255000, mats: { rd: 12 } })], blocked: { reason: 'material', text: 'needs 12 rd (have 9)' } });
const inv = extra => [target.item, { uuid: 'm', id: 'rd', type: 'material', count: 9 }].concat(extra);

test('dismantle picks weakest matching spares, never plan or ornate items', () => {
    const { q } = qm();
    const items = [spare('t6a'), spare('t5', { tier: 5 }), spare('t6b'), spare('plan1'), spare('orn', { quality_id: 'ornate', quality: 'ornate' }),
        spare('lock', { locked: true }), spare('other', { upgrade_materials: [mat('wood', 3)] }), spare('t6c')];
    const yields = { t5: { rd: 1 }, t6a: { rd: 1 }, t6b: { rd: 1 }, t6c: { rd: 1 } };
    const res = plain(q.pickDismantle(inv(items), target, { plan1: true, t: true }, yields, { dismantledToday: 0 }));
    assert.equal(res.ok, true, res.reason);
    assert.deepEqual(res.items.map(i => i.uuid), ['t5', 't6a', 't6b']);
    assert.equal(res.gives, 3);
    assert.equal(res.saleValue, 3 * 10000);
});

test('sale value counts as cost: expensive sources are refused', () => {
    const { q } = qm();
    const boss = n => spare('boss' + n, { price_gold: 6000000 });
    const yields = { boss1: { rd: 1 }, boss2: { rd: 1 }, boss3: { rd: 1 } };
    const res = plain(q.pickDismantle(inv([boss(1), boss(2), boss(3)]), target, { t: true }, yields, { dismantledToday: 0, budgetLeft: 5000000 }));
    assert.equal(res.ok, false);
    assert.match(res.reason, /the spares are worth 4\.5M gold sold/);
});

test('unknown kinds go one at a time; daily limit', () => {
    const { q } = qm();
    const res = plain(q.pickDismantle(inv([spare('new1', { base_name: 'New' }), spare('new2', { base_name: 'New' }), spare('new3', { base_name: 'New' })]), target, { t: true }, {}, { dismantledToday: 0 }));
    assert.equal(res.ok, false);
    assert.deepEqual(res.items.map(i => i.uuid), ['new1'], 'learn the yield first');
    assert.equal(res.reason, 'learning what New gives');
    const yields = { t6a: { rd: 1 }, t6b: { rd: 1 }, t6c: { rd: 1 } };
    const capped = plain(q.pickDismantle(inv([spare('t6a'), spare('t6b'), spare('t6c')]), target, { t: true }, yields, { dismantledToday: 19 }));
    assert.equal(capped.ok, false);
    assert.equal(capped.reason, 'daily limit');
});

test('plan items are protected from Auto Junk and Quick Upgrade', () => {
    const { g, q } = qm();
    q.notePlanProtected([row({ item: { uuid: 'planA' } }), row({ item: { uuid: 'planB' } })]);
    const keep = plain(q.protectedUuids({}));
    assert.ok(keep.planA && keep.planB);
    const junk = plain(q.chooseJunk([spare('planA'), spare('free')], {}, 7)).map(i => i.uuid);
    assert.ok(junk.indexOf('planA') === -1, 'Auto Junk keeps plan items: ' + junk);
});

test('quality comes from quality_id, not the game language (a Polish ornate item is ornate)', () => {
    const { q } = qm();
    const polish = spare('pl', { quality: 'ornamentowej jakości', quality_id: 'ornate' });
    const junk = plain(q.chooseJunk([polish, spare('std', { quality: 'standardowy', quality_id: 'standard' })], {}, 7)).map(i => i.uuid);
    assert.ok(junk.indexOf('pl') === -1, 'Auto Junk keeps a Polish ornate item: ' + junk);
});

test('dismantling posts each item, learns the yield and logs it', async () => {
    const storage = {};
    const g = questGame(storage);
    let count = 9;
    g.responses['GET /api/inventory/'] = () => ({ success: true, result: [{ uuid: 'm', id: 'rd', type: 'material', count }] });
    g.responses['POST /api/inventory/ dismantle'] = () => { count += 1; return { success: true }; };
    const res = plain(await g.window.__qm.dismantleItems([spare('x1', { base_name: 'Kind X' }), spare('x2', { base_name: 'Kind X' })], 'rd'));
    for (let i = 0; i < 6; i++) await g.flush();
    assert.equal(res.gained, 2);
    assert.deepEqual(g.calls.filter(c => c[0] === 'post' && c[2] && c[2].action === 'dismantle').map(c => c[2].uuid), ['x1', 'x2']);
    assert.equal(JSON.parse(storage.gigaDismantleYields)['Kind X'].rd, 1);
    const rows = plain(await g.window.__qm.battleLogAll()).filter(r => r.type === 'dismantle');
    assert.equal(rows.length, 2);
});

// ---- Tasks 3-4: the check and the trip ---------------------------------------------------------
const HERO = { job_id: MAGE, level: 169, tier: 7, gold: 30000000, magic: 1090, attack: 297, defense: 414, magic_defense: 1557, hp: 2827, ward: 2768 };
const gear = (uuid, place, o = {}) => Object.assign({ uuid, name: uuid, base_name: uuid, place, type: place === 'weapon' ? 'weapon' : 'armor', level: 1, tier: 7,
    quality_id: 'legendary', upgradable: true, useable_by: [MAGE], upgrade_cost_time: 60, upgrade_cost_orns: 10, upgrade_materials: [mat('silver', 3)] }, o);

function checkGame(over = {}) {
    const storage = over.storage || {};
    const g = questGame(storage);
    const staff = gear('staff', 'weapon', { magic_bonus: 300, upgrade_stats: { magic_bonus: 80 }, upgrade_cost_gold: 10000 });
    const robe = gear('robe', 'torso', { level: 8, magic_defense_bonus: 405, defense_bonus: 103, upgrade_stats: { magic_defense_bonus: 22 }, upgrade_cost_gold: 235000,
        upgrade_materials: [mat('silver', 24)] });
    const better = gear('better', 'torso', { level: 4, quality_id: 'ornate', magic_defense_bonus: 520, defense_bonus: 130, upgrade_stats: { magic_defense_bonus: 30 }, upgrade_cost_gold: 117000 });
    const hood = gear('hood', 'head', { level: 3, magic_defense_bonus: 300, upgrade_stats: { magic_defense_bonus: 30 }, upgrade_cost_gold: 50000 });
    const equipment = { weapon: staff, torso: robe, head: hood };
    Object.assign(g.window.currentUser, HERO, { equipment }, over.hero || {});
    const inv = [staff, robe, better, hood, { uuid: 'ms', id: 'silver', type: 'material', count: 500 },
        { uuid: 'st2', id: 'stone2', type: 'field', action_key: 'upgrade_weapon_2', count: 10 }].concat(over.extra || []);
    g.responses['GET /api/inventory/'] = { success: true, result: inv };
    Object.assign(g.window, { autoQuest: false, autoUpgrade: true, autoDismantle: true, upgradeDailyBudget: 5000000, upgradeCheckHours: 6, upgradeKeepStones: 5, homeGoldReserve: 10000000 }, over.window || {});
    // The hero's own fights in a tier-7 region (swaps are never decided on the "no data" estimate).
    if (over.fights !== false) {
        const area = { left: 0, right: 100, top: 0, bottom: 100 };
        g.api.regions = () => [{ uuid: 'mines', tier: 7 }];
        g.api.regionBounds = () => [area];
        if (!storage.gigaBattleLogLite) storage.gigaBattleLogLite = JSON.stringify(Array.from({ length: 40 }, (_, i) => ({ ts: g.clock.now - i * 1000, x: 50, y: 50, outcome: i % 10 ? 'won' : 'lost', ms: 2500, exp: 120000 })));
    }
    return { g, storage, q: g.window.__qm, equipment };
}
async function settle(g, n = 10) { for (let i = 0; i < n; i++) await g.flush(); }
const posts = (g, re) => g.calls.filter(c => c[0] === 'post' && re.test(c[1])).map(c => plain(c[2]));

test('check does stones and equips at once and asks for a trip', async () => {
    const { g, q } = checkGame();
    const res = plain(await q.upgradeCheck(g.clock.now));
    await settle(g);
    assert.deepEqual(posts(g, /\/api\/player\/$/), [{ type_id: 'stone2', action: 'item', target_uuid: 'staff' }], 'whetstone on the staff');
    assert.deepEqual(posts(g, /\/api\/equip\/$/), [{ place: 'torso', item_id: 'better', type: 'world' }], 'wears the better robe');
    assert.equal(g.window.currentUser.equipment.torso.uuid, 'better');
    assert.equal(res.trip, true, 'the hood step needs a Blacksmith');
});

test('Auto Equip on: Auto Upgrade does not change gear', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    await q.upgradeCheck(g.clock.now);
    await settle(g);
    assert.deepEqual(posts(g, /\/api\/equip\/$/), []);
});

test('no trip when nothing is due; a ready upgrade asks for one', async () => {
    const poor = checkGame({ hero: { gold: 10040000 } });
    const r1 = plain(await poor.q.upgradeCheck(poor.g.clock.now));
    assert.equal(r1.trip, false, 'the reserve leaves nothing for a Blacksmith step');
    const storage = { gigaUpgradesOngoing: JSON.stringify({ x: { to: 9, readyAt: 5, name: 'X' } }) };
    const ready = checkGame({ storage, hero: { gold: 10040000 } });
    const r2 = plain(await ready.q.upgradeCheck(ready.g.clock.now + 10));
    assert.equal(r2.trip, true, 'collect the finished upgrade');
});

test('next check: every N hours, sooner when an upgrade is ready or the level changes', () => {
    const { g, q } = checkGame();
    const st = q.autoUpgradeState();
    st.lastCheck = 1000; st.lastLevel = 169; st.lastTier = 7;
    assert.equal(q.upgradeNextCheckAt(), 1000 + 6 * 3600000);
    g.storage.gigaUpgradesOngoing = JSON.stringify({ x: { to: 9, readyAt: 1000 + 3600000 } });
    assert.equal(q.upgradeNextCheckAt(), 1000 + 3600000);
    g.window.currentUser.level = 170;
    assert.equal(q.upgradeNextCheckAt(), 0);
});

function smithTown(g, started) {
    g.api.enterTown = uuid => {
        g.calls.push(['enter', uuid]);
        fakeTown(g.window, g.calls, uuid, [], [{ uuid: 'smith', name: 'Kuźnia', shop_type: 1, type: 'building' }, { uuid: 'shop', name: 'Sklep', shop_type: 0 }]);
        g.window.gigaTownApi.openShop = s => {
            g.calls.push(['open', s.uuid]);
            g.window.gigaSmith = { shop: { uuid: s.uuid }, ongoingUpgrades: [], finishedUpgrades: [], canUpgrade: () => true,
                gigaUpgrade: (uuid, cb) => { started.push(uuid); cb(true, { success: true }); } };
        };
        return true;
    };
}

async function run(g, q, seconds) {
    for (let i = 0; i < seconds; i++) { g.clock.now += 1000; q.performAutoUpgrade(g.clock.now); await settle(g, 4); }
}

test('trip: home, Blacksmith, steps, leave; Auto Battle waits meanwhile', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    const started = [];
    smithTown(g, started);
    let sawActive = false;
    for (let i = 0; i < 40; i++) {
        g.clock.now += 1000; q.performAutoUpgrade(g.clock.now); await settle(g, 4);
        if (g.window.gigaRefillActive) sawActive = true;
    }
    assert.ok(sawActive, 'the trip holds Auto Battle (gigaRefillActive)');
    assert.deepEqual(g.calls.filter(c => c[0] === 'enter').map(c => c[1]), ['home']);
    assert.deepEqual(g.calls.filter(c => c[0] === 'open').map(c => c[1]), ['smith']);
    assert.equal(started.length, 2, 'one step per slot: ' + started);
    assert.ok(started.includes('hood'));
    assert.equal(started.filter(u => u === 'robe' || u === 'better').length, 1, 'not both robes');
    assert.ok(g.calls.some(c => c[0] === 'leave'), 'left the town');
    assert.equal(g.window.gigaRefillActive, false);
    const spend = JSON.parse(g.storage.gigaUpgradeSpend);
    assert.ok(spend.gold === 50000 + 117000 || spend.gold === 50000 + 235000, 'spent ' + spend.gold);
});

test('one action per slot: only the best path is followed', () => {
    const { q } = qm();
    const a = row({ slot: 'torso', item: { uuid: 'a' }, gain: 0.05 });
    const b = row({ slot: 'torso', item: { uuid: 'b' }, gain: 0.04 });
    const c = row({ slot: 'head', item: { uuid: 'c' }, gain: 0.03 });
    assert.deepEqual(plain(q.chooseUpgradeActions([a, b, c], ctx())).smith.map(r => r.item.uuid), ['a', 'c']);
});

test('a slot whose spare is upgrading starts nothing else; the worn item upgrading does not block', () => {
    const { q } = qm();
    const wornHood = { uuid: 'wornhood' };
    const running = row({ slot: 'head', item: { uuid: 'hood1' }, worn: wornHood, gain: 0.05, blocked: { reason: 'running', text: 'upgrading to +2' } });
    const next = row({ slot: 'head', item: { uuid: 'hood2' }, worn: wornHood, gain: 0.04 });
    const wornRobe = { uuid: 'robe9' };
    const robeRunning = row({ slot: 'torso', item: wornRobe, worn: wornRobe, gain: 0.02, blocked: { reason: 'running', text: 'upgrading to +9' } });
    const ornate = row({ slot: 'torso', item: { uuid: 'ornate' }, worn: wornRobe, gain: 0.06 });
    const acts = plain(q.chooseUpgradeActions([ornate, next, running, robeRunning], ctx()));
    assert.deepEqual(acts.smith.map(r => r.item.uuid), ['ornate']);
});

test('trips wait for other work; Potion Refill waits for an upgrade trip', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    smithTown(g, []);
    g.window.inBattle = true;
    await run(g, q, 10);
    assert.equal(g.calls.filter(c => c[0] === 'enter').length, 0, 'no trip during a fight');
    g.window.inBattle = false;
    g.window.gigaTourActive = true;
    await run(g, q, 10);
    assert.equal(g.calls.filter(c => c[0] === 'enter').length, 0, 'no trip during a town tour');
    g.window.gigaTourActive = false;
    g.window.autoPotionRefill = true;
    g.window.gigaRefillActive = true; // an upgrade trip in progress
    g.window.potionRefillHealth = 'all';
    q.performPotionRefill();
    assert.equal(g.calls.filter(c => c[0] === 'enter' || c[0] === 'leave').length, 0, 'refill did not start');
});

// Seen live (2026-12-30 20:33): the check found Blacksmith steps due, but a fight had started
// while it ran, so the trip was dropped until the next check 2.5 hours later.
test('a trip found due while a fight runs starts when the fight ends', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    const started = [];
    smithTown(g, started);
    q.performAutoUpgrade(g.clock.now);
    g.window.inBattle = true; // the fight starts while the check runs
    await settle(g);
    assert.equal(q.autoUpgradeState().tripDue, true, 'the trip is remembered');
    for (let i = 0; i < 5; i++) { g.clock.now += 1000; q.performAutoUpgrade(g.clock.now); await settle(g, 4); }
    assert.equal(g.calls.filter(c => c[0] === 'enter').length, 0, 'no trip during the fight');
    g.window.inBattle = false;
    for (let i = 0; i < 40; i++) { g.clock.now += 1000; q.performAutoUpgrade(g.clock.now); await settle(g, 4); }
    assert.deepEqual(g.calls.filter(c => c[0] === 'enter').map(c => c[1]), ['home'], 'the trip starts after the fight');
    assert.ok(started.length >= 1);
});

test('two failed trips stop Auto Upgrade', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    g.api.enterTown = () => { g.calls.push(['enter', 'home']); return false; };
    await run(g, q, 20);
    assert.equal(q.autoUpgradeState().failedTrips, 1);
    q.autoUpgradeState().lastCheck = 0;
    await run(g, q, 20);
    assert.equal(q.autoUpgradeState().halted, true);
    assert.match(g.toast.textContent, /stopped after two failed trips/);
    const enters = g.calls.filter(c => c[0] === 'enter').length;
    q.autoUpgradeState().lastCheck = 0;
    await run(g, q, 20);
    assert.equal(g.calls.filter(c => c[0] === 'enter').length, enters, 'no more trips');
});

// ---- Task 5: settings and UI -------------------------------------------------------------------
test('Auto Upgrade settings: defaults, saved with the profile', () => {
    const storage = {};
    const g = questGame(storage);
    assert.deepEqual([g.window.autoUpgrade, g.window.upgradeDailyBudget, g.window.upgradeCheckHours, g.window.upgradeKeepStones, g.window.autoDismantle],
        [false, 5000000, 6, 0, true]);
    Object.assign(g.window, { autoUpgrade: true, upgradeDailyBudget: 10000000, upgradeCheckHours: 3, upgradeKeepStones: 10, autoDismantle: false });
    g.window.saveProfile();
    const w = questGame(storage).window;
    assert.deepEqual([w.autoUpgrade, w.upgradeDailyBudget, w.upgradeCheckHours, w.upgradeKeepStones, w.autoDismantle], [true, 10000000, 3, 10, false]);
});

test('Upgrades section has the Auto Upgrade settings and a status line', () => {
    const { g } = checkGame();
    const tab = g.window.__qm.buildAutomationTab();
    const all = [];
    const walk = n => { if (!n) return; if (typeof n.textContent === 'string' && n.textContent) all.push(n.textContent); (n.children || []).forEach(walk); };
    walk(tab);
    for (const label of ['Auto Upgrade', 'Daily Budget', 'Check Every', 'Keep Whetstones', 'Auto Dismantle']) assert.ok(all.includes(label), label);
    assert.ok(all.some(t => /^Auto Upgrade: (off|next check|checking|on a Blacksmith trip|stopped)/.test(t)), 'status line');
});

test('a check before the game can answer is retried soon, not counted (seen live after a reload)', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    g.responses['GET /api/inventory/'] = { success: false };
    q.performAutoUpgrade(g.clock.now);
    await settle(g);
    const st = q.autoUpgradeState();
    assert.equal(st.lastCheck, 0);
    assert.notEqual(st.last, 'nothing worth it');
    assert.equal(st.retryAt, g.clock.now + 30000);
});

test('a step the Blacksmith refuses is recorded with the game\'s reason', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    smithTown(g, []);
    const open = g.window.gigaTownApi;
    g.api.enterTown = (orig => uuid => {
        const ok = orig(uuid);
        g.window.gigaTownApi.openShop = (o => s => { o(s); g.window.gigaSmith.gigaUpgrade = (uuid2, cb) => cb(false, { message: 'Too many upgrades' }); })(g.window.gigaTownApi.openShop);
        return ok;
    })(g.api.enterTown);
    for (let i = 0; i < 40; i++) { g.clock.now += 1000; q.performAutoUpgrade(g.clock.now); await settle(g, 4); }
    assert.match(q.autoUpgradeState().last, /refused at the Blacksmith: .*Too many upgrades/);
    const rows = plain(await q.battleLogAll()).filter(r => r.type === 'upgrade-refused');
    assert.equal(rows.length, 1);
});

// Seen live: the running spares had dropped out of the plan's per-slot shortlist, so a second
// trip started other hoods and robes. The busy slots come from the running upgrades themselves.
test('busy slots come from the running upgrades, even when their rows are not in the plan', async () => {
    const storage = { gigaUpgradesOngoing: JSON.stringify({ spareHood: { to: 2, readyAt: 1e15, place: 'head', name: 'Spare hood' } }) };
    const { g, q } = checkGame({ storage, window: { autoEquip: true } });
    const data = await q.loadUpgradePlan();
    const st = q.autoUpgradeState();
    assert.equal(data.rows.some(r => r.item.uuid === 'spareHood'), false, 'not in the plan rows');
    const res = plain(await q.upgradeCheck(g.clock.now));
    assert.equal(res.trip, true);
    const started = [];
    smithTown(g, started);
    st.trip = null;
    q.startUpgradeTrip(g.clock.now);
    for (let i = 0; i < 40; i++) { g.clock.now += 1000; q.performAutoUpgrade(g.clock.now); await settle(g, 4); }
    assert.ok(!started.includes('hood'), 'head slot is busy: ' + started);
});

// Seen live: three upgrades finishing 08:13, 08:18 and 08:19 made three Blacksmith trips.
test('upgrades finishing within 10 minutes of each other are collected on one trip', () => {
    const { g, q } = checkGame();
    const st = q.autoUpgradeState();
    st.lastCheck = 1000; st.lastLevel = 169; st.lastTier = 7;
    const t0 = 1000 + 3600000;
    g.storage.gigaUpgradesOngoing = JSON.stringify({ a: { to: 2, readyAt: t0 }, b: { to: 2, readyAt: t0 + 5 * 60000 }, c: { to: 2, readyAt: t0 + 6 * 60000 },
        d: { to: 9, readyAt: t0 + 60 * 60000 } });
    assert.equal(q.upgradeNextCheckAt(), t0 + 6 * 60000, 'waits for the cluster');
    g.storage.gigaUpgradesOngoing = JSON.stringify({ a: { to: 2, readyAt: t0 }, d: { to: 9, readyAt: t0 + 60 * 60000 } });
    assert.equal(q.upgradeNextCheckAt(), t0, 'a lone upgrade is collected when ready');
});

// ---- Equip decisions in town (2026-12-30) --------------------------------------------------------
// Seen live: Blacksmith trips decided swaps in town, where the map (and its regions) is gone, so the
// planner used the "easy fights" estimate and swapped the Archrune Shield for a Dragon Scroll, and
// a hood three times in two minutes.
test('in town the plan uses the regions and fights last seen on the map', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    const regs = [{ uuid: 'mines', tier: 7, b: { left: 0, right: 100, top: 0, bottom: 100 } }];
    g.api.regions = () => regs.map(r => ({ uuid: r.uuid, tier: r.tier }));
    g.api.regionBounds = () => [regs[0].b];
    g.storage.gigaBattleLogLite = JSON.stringify(Array.from({ length: 40 }, (_, i) => ({ ts: g.clock.now - i * 1000, x: 50, y: 50, outcome: i % 4 ? 'won' : 'lost', ms: 3000, exp: 150000 })));
    const onMap = await q.loadUpgradePlan();
    assert.equal(onMap.stats.now.estimated, false);
    g.window.gigaSceneApi = null; // in town
    q.autoUpgradeState().lastCheck = 0;
    g.clock.now += 61000;
    const inTown = await q.loadUpgradePlan();
    assert.equal(inTown.stats.now.estimated, false, 'not the easy-fights estimate');
    assert.equal(inTown.stats.now.p, 0.75);
});

test('a swap needs at least 1% on both views, once per slot per 6 hours, one per check', () => {
    const { q } = qm();
    const worn = { uuid: 'w', place: 'head' };
    const small = row({ slot: 'head', item: { uuid: 's', level: 2, place: 'head' }, worn, wear: true, overtakesAt: 2, from: 2, wearNow: 0.004, wearNext: 0.03 });
    assert.deepEqual(plain(q.chooseUpgradeActions([small], ctx())).equip, [], 'under 1% now');
    const big = row({ slot: 'head', item: { uuid: 'b', level: 2, place: 'head' }, worn, wear: true, overtakesAt: 2, from: 2, wearNow: 0.03, wearNext: 0.03 });
    const legs = row({ slot: 'legs', item: { uuid: 'l', level: 2, place: 'legs' }, worn: { uuid: 'wl' }, wear: true, overtakesAt: 2, from: 2, wearNow: 0.02, wearNext: 0.02 });
    assert.deepEqual(plain(q.chooseUpgradeActions([big, legs], ctx())).equip.map(r => r.item.uuid), ['b'], 'one swap per check');
    assert.deepEqual(plain(q.chooseUpgradeActions([big], ctx({ swappedAt: { head: 1 - 3600000 }, now: 1 }))).equip, [], 'head swapped an hour ago');
    assert.deepEqual(plain(q.chooseUpgradeActions([big], ctx({ swappedAt: { head: 1 - 7 * 3600000 }, now: 1 }))).equip.map(r => r.item.uuid), ['b']);
});

test('a swap is remembered, logged with what it replaced and why, and the player is refreshed', async () => {
    const { g, q, storage } = checkGame();
    let refreshed = 0;
    g.bridge.refreshPlayer = () => { refreshed++; };
    await q.upgradeCheck(g.clock.now);
    await settle(g);
    assert.equal(refreshed, 1);
    assert.ok(JSON.parse(storage.gigaUpgradeSwaps).torso > 0);
    const rows = plain(await q.battleLogAll()).filter(r => r.type === 'equip');
    assert.equal(rows.length, 1);
    assert.equal(rows[0].replaces, 'robe');
    assert.ok(rows[0].gain_now > 0.01 && rows[0].gain_next > 0.01);
});

test('the game bridge can ask the game to refresh the player', () => {
    const { itemSource } = require('./aethric-quest-harness.cjs');
    assert.match(itemSource, /refreshPlayer: \(\) => \{\s*b\.emit\(Ge\);/);
});

// ---- Shared materials (2026-12-30) ----------------------------------------------------------
// Seen live: a robe and a hood step in one trip both needed Bone (18 held); each passed on its own
// and the second was refused by the game. And spares used up the Bone the worn items' next steps need.
test('steps in one trip share the material stock', () => {
    const { q } = qm();
    const robe = row({ slot: 'torso', item: { uuid: 'r' }, gain: 0.05, steps: [step({ gold: 1000, mats: { bone: 12 } })] });
    const hood = row({ slot: 'head', item: { uuid: 'h' }, gain: 0.04, steps: [step({ gold: 1000, mats: { bone: 12 } })] });
    assert.deepEqual(plain(q.chooseUpgradeActions([robe, hood], ctx({ materials: { bone: 18 } }))).smith.map(r => r.item.uuid), ['r']);
    assert.deepEqual(plain(q.chooseUpgradeActions([robe, hood], ctx({ materials: { bone: 30 } }))).smith.map(r => r.item.uuid), ['r', 'h']);
});

test('a spare never uses the material the worn items next steps need', () => {
    const { q } = qm();
    const wornRobe = { uuid: 'wr' };
    const spare = row({ slot: 'head', item: { uuid: 'spare' }, worn: { uuid: 'wh' }, gain: 0.05, steps: [step({ gold: 1000, mats: { bone: 6 } })] });
    const worn = row({ slot: 'torso', item: wornRobe, worn: wornRobe, gain: 0.001, steps: [step({ gold: 1000, mats: { bone: 15 } })] });
    // 18 Bone: the worn robe's next step needs 15, so the spare may not take 6
    assert.deepEqual(plain(q.chooseUpgradeActions([spare, worn], ctx({ materials: { bone: 18 }, wornNeeds: { bone: 15 } }))).smith.map(r => r.item.uuid), ['wr'], 'not the spare; the worn robe may');
    assert.deepEqual(plain(q.chooseUpgradeActions([spare], ctx({ materials: { bone: 25 }, wornNeeds: { bone: 15 } }))).smith.map(r => r.item.uuid), ['spare']);
    // the worn item's own step may use its reserve
    const wornGood = row({ slot: 'torso', item: wornRobe, worn: wornRobe, gain: 0.05, steps: [step({ gold: 1000, mats: { bone: 15 } })] });
    assert.deepEqual(plain(q.chooseUpgradeActions([wornGood], ctx({ materials: { bone: 18 }, wornNeeds: { bone: 15 } }))).smith.map(r => r.item.uuid), ['wr']);
});

test('the check passes the held materials and the worn items needs to the choice', async () => {
    const { g, q } = checkGame({ window: { autoEquip: true } });
    const data = await q.loadUpgradePlan();
    const c = plain(q.upgradeContextFor(data, g.clock.now));
    assert.equal(c.materials.silver, 500);
    assert.ok(c.wornNeeds.silver >= 24, 'the worn robe +8 needs 24 Silver next: ' + JSON.stringify(c.wornNeeds));
});

// The player asked for a 100M daily budget (2026-12-31); the cycle stopped at 25M, so a 100M
// budget showed as "1M" and the next tap set 2M.
test('Daily Budget offers 50M and 100M and shows a 100M budget as 100M', () => {
    const { g } = checkGame();
    g.window.upgradeDailyBudget = 100000000;
    const tab = g.window.__qm.buildAutomationTab();
    const rows = [];
    const walk = n => { if (!n) return; if (n.className === 'giga-qh-row' || (n.children || []).some(c => c && c.className === 'giga-qh-cycle')) rows.push(n); (n.children || []).forEach(walk); };
    walk(tab);
    const texts = n => { const out = []; const w = x => { if (!x) return; if (typeof x.textContent === 'string' && x.textContent) out.push(x.textContent); (x.children || []).forEach(w); }; w(n); return out; };
    const row = rows.find(r => texts(r).includes('Daily Budget'));
    assert.ok(row, 'Daily Budget row');
    const btn = (function find(n) { if (!n) return null; if (n.className === 'giga-qh-cycle') return n; for (const c of n.children || []) { const f = find(c); if (f) return f; } return null; })(row);
    assert.equal(btn.textContent, '100M');
});

// ---- Paths Per Slot (the player's choice, 2026-12-31: spend more of the budget) ---------------
test('Paths Per Slot 2: the two best paths of a slot start together; 1 keeps one', () => {
    const { q } = qm();
    const t = (u, gain) => row({ slot: 'torso', item: { uuid: u }, gain });
    const rows = [t('a', 0.05), t('b', 0.04), t('c', 0.03), row({ slot: 'head', item: { uuid: 'd' }, gain: 0.02 })];
    assert.deepEqual(plain(q.chooseUpgradeActions(rows, ctx({ perSlot: 2 }))).smith.map(r => r.item.uuid), ['a', 'b', 'd']);
    assert.deepEqual(plain(q.chooseUpgradeActions(rows, ctx({ perSlot: 1 }))).smith.map(r => r.item.uuid), ['a', 'd']);
    assert.deepEqual(plain(q.chooseUpgradeActions(rows, ctx())).smith.map(r => r.item.uuid), ['a', 'd'], 'default is 1');
});

test('running spares count against Paths Per Slot', () => {
    const { q } = qm();
    const t = (u, gain) => row({ slot: 'torso', item: { uuid: u }, gain });
    const rows = [t('a', 0.05), t('b', 0.04)];
    assert.deepEqual(plain(q.chooseUpgradeActions(rows, ctx({ perSlot: 2, busySlots: { torso: 1 } }))).smith.map(r => r.item.uuid), ['a']);
    assert.deepEqual(plain(q.chooseUpgradeActions(rows, ctx({ perSlot: 2, busySlots: { torso: 2 } }))).smith.map(r => r.item.uuid), []);
});

test('the check counts running spares per slot', async () => {
    const storage = { gigaUpgradesOngoing: JSON.stringify({ s1: { to: 2, readyAt: 1e15, place: 'torso' }, s2: { to: 3, readyAt: 1e15, place: 'torso' }, robe: { to: 9, readyAt: 1e15, place: 'torso' } }) };
    const { g, q } = checkGame({ storage, window: { upgradePerSlot: 3 } });
    const data = await q.loadUpgradePlan();
    const c = plain(q.upgradeContextFor(data, g.clock.now));
    assert.equal(c.busySlots.torso, 2, 'two spares running (the worn robe does not count)');
    assert.equal(c.perSlot, 3);
});

test('Paths Per Slot: default 1, saved with the profile, on the Upgrades section', () => {
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.upgradePerSlot, 1);
    g.window.upgradePerSlot = 3;
    g.window.saveProfile();
    assert.equal(questGame(storage).window.upgradePerSlot, 3);
    const all = [];
    const walk = n => { if (!n) return; if (typeof n.textContent === 'string' && n.textContent) all.push(n.textContent); (n.children || []).forEach(walk); };
    walk(g.window.__qm.buildAutomationTab());
    assert.ok(all.includes('Paths Per Slot'));
});

test('a spare is upgraded only if it overtakes the worn item while still below its planned level', () => {
    const { q } = qm();
    const worn = { uuid: 'w' };
    const never = row({ slot: 'torso', item: { uuid: 'n' }, worn, gain: 0.05, beatsWornAt: null, wornTo: 7, spareWorthIt: false });
    const late = row({ slot: 'torso', item: { uuid: 'h' }, worn, gain: 0.05, beatsWornAt: 9, wornTo: 7, spareWorthIt: false });
    const better = row({ slot: 'torso', item: { uuid: 'l' }, worn, gain: 0.04, beatsWornAt: 5, wornTo: 7, spareWorthIt: true });
    const stone = row({ slot: 'weapon', item: { uuid: 's' }, worn: { uuid: 'ww' }, gain: 0.05, beatsWornAt: null, spareWorthIt: false, steps: [step({ whetstone: 'upgrade_weapon_2' })] });
    const acts = plain(q.chooseUpgradeActions([never, late, better, stone], ctx({ perSlot: 3, stones: { upgrade_weapon_2: 9 } })));
    assert.deepEqual(acts.smith.map(r => r.item.uuid), ['l']);
    assert.deepEqual(acts.stones, [], 'no whetstone on a spare that never overtakes');
});
