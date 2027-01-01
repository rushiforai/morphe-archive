// Run with node --test patches/src/test/js/aethric-battlelog.test.cjs
// Battle Log: every fight with the monsters' and the hero's stats, a timestamp and the outcome
// (XP, gold, orns, drops), exportable as CSV / JSON for training a model. And the monster search on
// the Filters tab: type any monster, target it, or watch for one not in the Codex yet.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element, plain } = require('./aethric-quest-harness.cjs');

const foe = (extra) => Object.assign({ uuid: 'f1', name: 'Great Wyvern', type_id: 'wyv', level: 170, hp: 1325, total_hp: 1325,
    current_ward: 662, total_ward: 662, ward_factor: 0.25, is_boss: false, is_berserk: false, is_gleaming: true }, extra);

function fightOnce(g, { won = true, result, opponents, ms = 8000 } = {}) {
    const { window } = g;
    window.inBattle = true;
    window.gigaBattle = { battle: { uuid: 'b' + g.clock.now, battleType: 'world:monster', isBoss: false, isGauntlet: false, isRaid: false,
        opponents: opponents || { f1: foe() } } };
    window.__qm.trackFights(g.clock.now);
    g.clock.now += ms;
    if (won !== null) window.gigaNoteBattleEnd(result || { won, exp: 273408, gold: 5026, orns: 28, items: [{ name: 'Mythril', count: 2 }, { name: 'Bone' }] });
    window.inBattle = false;
    window.__qm.trackFights(g.clock.now);
}

function heroGame(storage) {
    const g = questGame(storage);
    Object.assign(g.window.currentUser, { level: 153, tier: 7, job: 'Templar', subjob: 'Hunter', hp: 2679, current_hp: 2400,
        mana: 341, current_mana: 41, ward: 1872, attack: 615, magic: 58, defense: 712, magic_defense: 326, dexterity: 119,
        foresight: 306, crit_chance: 5, email: 'secret@example.com', relay_token: 'tok' });
    return g;
}

test('a won fight is logged with time, hero and monster stats, outcome and loot', async () => {
    const g = heroGame();
    fightOnce(g);
    const rows = plain(await g.window.__qm.battleLogAll());
    assert.equal(rows.length, 1);
    const r = rows[0];
    assert.equal(r.outcome, 'won');
    assert.equal(r.ms, 8000);
    assert.equal(typeof r.ts, 'number');
    assert.equal(r.hero.level, 153);
    assert.equal(r.hero.attack, 615);
    assert.equal(r.hero.hp, 2400);
    assert.equal(r.hero.total_hp, 2679);
    assert.equal(r.foes[0].name, 'Great Wyvern');
    assert.equal(r.foes[0].level, 170);
    assert.equal(r.foes[0].total_ward, 662);
    assert.equal(r.foes[0].is_gleaming, true);
    assert.deepEqual([r.exp, r.gold, r.orns], [273408, 5026, 28]);
    assert.deepEqual(r.items, ['Mythril x2', 'Bone']);
});

test('fled fights are logged as fled; no email or tokens are ever stored', async () => {
    const storage = {};
    const g = heroGame(storage);
    fightOnce(g, { won: null });
    const rows = plain(await g.window.__qm.battleLogAll());
    assert.equal(rows[0].outcome, 'fled');
    assert.ok(!/secret@example|tok/.test(JSON.stringify(rows) + JSON.stringify(storage)));
});

test('the CSV has one row per fight with flat hero_ and foe1_ columns', async () => {
    const g = heroGame();
    fightOnce(g);
    fightOnce(g, { won: false, result: { won: false } });
    const csv = await g.window.__qm.battleLogCsv();
    const lines = csv.trim().split('\n');
    assert.equal(lines.length, 3);
    const head = lines[0].split(',');
    for (const c of ['time', 'outcome', 'hero_level', 'hero_attack', 'foe_count', 'foe1_name', 'foe1_level', 'foe1_total_hp', 'exp', 'gold', 'items'])
        assert.ok(head.includes(c), c);
    const row = lines[2].split(',');
    assert.equal(row[head.indexOf('outcome')], 'lost');
    assert.equal(row[head.indexOf('foe1_name')], 'Great Wyvern');
});

test('the log keeps the newest fights when it is full', async () => {
    const g = heroGame();
    for (let i = 0; i < 12; i++) fightOnce(g, { result: { won: true, exp: i } });
    const rows = plain(await g.window.__qm.battleLogAll(10));
    assert.equal(rows.length, 10);
    assert.equal(rows[rows.length - 1].exp, 11);
});

test('Record Battles off: nothing is logged', async () => {
    const g = heroGame();
    g.window.recordBattles = false;
    fightOnce(g);
    assert.equal((await g.window.__qm.battleLogAll()).length, 0);
});

test('monster search asks the Codex by name and lists matches to target', async () => {
    const g = questGame();
    g.responses['GET codex'] = p => ({ success: true, result: p.q === 'Balor' ? [{ uuid: 'bg', name: 'Balor Guardian', tier: 5, is_boss: false }] : [] });
    const found = plain(await g.window.__qm.monsterSearch('Balor'));
    assert.deepEqual(found.map(m => [m.typeId, m.name, m.tier]), [['bg', 'Balor Guardian', 5]]);
    assert.deepEqual(plain(g.calls.filter(c => c[0] === 'get' && c[1] === 'codex').map(c => c[2])), [{ q: 'Balor' }]);
});

test('a watched name (not in the Codex yet) becomes a target as soon as that monster is on the map', () => {
    const g = questGame();
    const { window, api } = g;
    window.autoBattleWatchNames = ['balor robak'];
    g.setMobs([{ id: 'm1', name: 'Drake', type_id: 'drake', x: 1, y: 0 }, { id: 'm2', name: 'Balor Robak', type_id: 'br', x: 9, y: 0 }]);
    window.__qm.watchNameScan(api);
    assert.deepEqual(plain(window.autoBattleTargets), [{ typeId: 'br', name: 'Balor Robak' }]);
    assert.deepEqual(plain(window.autoBattleWatchNames), []);
    assert.match(g.toast.textContent, /Balor Robak/);
});

test('watched names and Record Battles are saved with the profile', () => {
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.recordBattles, true);
    g.window.autoBattleWatchNames = ['Balor Robak'];
    g.window.recordBattles = false;
    g.window.saveProfile();
    const again = questGame(storage).window;
    assert.deepEqual(plain(again.autoBattleWatchNames), ['Balor Robak']);
    assert.equal(again.recordBattles, false);
});

test('the Filters tab has the monster search box', () => {
    const g = questGame();
    const tab = g.window.__qm.buildFiltersTab();
    const found = [];
    const walk = n => { if (!n) return; if (n.type === 'text' && /monster/i.test(n.placeholder || '')) found.push(n); (n.children || []).forEach(walk); };
    walk(tab);
    assert.equal(found.length, 1);
});

// Seen live: 129 of 171 "fled" fights in the Battle Log were 1-turn kills (foe HP 0, hero HP full).
// The result came before the 1 s fight tracker first saw the battle, so it was dropped and the win
// counted as a flee (in the log, the per-monster stats and Skip Losing Monsters).
test('a result that arrives before the tracker saw the fight still counts as a win', async () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    window.gigaBattle = { battle: { uuid: 'quick', battleType: 'world:monster', opponents: { f1: foe({ hp: 0 }) } } };
    window.gigaNoteBattleEnd({ won: true, exp: 5000, gold: 10, orns: 1 }); // before any trackFights tick
    window.__qm.trackFights(g.clock.now);  // the tick lands between the result and the close
    window.inBattle = false;
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    const rows = plain(await window.__qm.battleLogAll());
    assert.deepEqual(rows.map(r => [r.outcome, r.exp]), [['won', 5000]]);
    assert.equal(JSON.parse(g.storage.gigaMobStats)['Great Wyvern'].wins, 1);
});

test('a fight the tracker never saw in battle is still logged from its result', async () => {
    const g = heroGame();
    const { window } = g;
    window.gigaBattle = { battle: { uuid: 'blink', battleType: 'world:monster', opponents: { f1: foe() } } };
    window.inBattle = true;
    window.gigaNoteBattleEnd({ won: true, exp: 700 });
    window.inBattle = false; // closed before the next tick
    window.__qm.trackFights(g.clock.now);
    const rows = plain(await window.__qm.battleLogAll());
    assert.deepEqual(rows.map(r => [r.outcome, r.exp]), [['won', 700]]);
});

test('back-to-back fights in one tick: the first is finished before the next is tracked', async () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    window.gigaBattle = { battle: { uuid: 'a', battleType: 'world:monster', opponents: { f1: foe() } } };
    window.__qm.trackFights(g.clock.now);
    window.gigaNoteBattleEnd({ won: true, exp: 1 });
    window.gigaBattle = { battle: { uuid: 'b', battleType: 'world:monster', opponents: { f1: foe() } } };
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    window.gigaNoteBattleEnd({ won: true, exp: 2 });
    window.inBattle = false;
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    const rows = plain(await window.__qm.battleLogAll());
    assert.deepEqual(rows.map(r => [r.outcome, r.exp]), [['won', 1], ['won', 2]]);
});

test('dungeon fights sharing one battle id are logged one row per foe', async () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    window.gigaBattle = { battle: { uuid: 'run', battleType: 'gauntlet', opponents: { a: foe({ uuid: 'a', name: 'Rat' }) } } };
    window.__qm.trackFights(g.clock.now);
    window.gigaNoteBattleEnd({ won: true, exp: 1 });
    window.gigaBattle = { battle: { uuid: 'run', battleType: 'gauntlet', opponents: { b: foe({ uuid: 'b', name: 'Bat' }) } } };
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    window.gigaNoteBattleEnd({ won: true, exp: 2 });
    window.inBattle = false;
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    const rows = plain(await window.__qm.battleLogAll());
    assert.deepEqual(rows.map(r => [r.foes[0].name, r.exp]), [['Rat', 1], ['Bat', 2]]);
});

// Seen in a player's log: lost fights whose hero "started" at 0 HP. A quick fight first seen at its
// result was snapshotted after the fight. The battle view now reports its start.
test('the hero is recorded as the battle view opened, not when the result came', async () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    const view = { user: { uuid: 'me' }, actor: { uuid: 'me', hp: 1800, total_hp: 1831 },
        battle: { uuid: 'q', battleType: 'world:monster', party: {}, opponents: { f1: foe() } } };
    view.battle.party.me = view.actor;
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    view.actor.hp = 0; // one-shot
    window.gigaNoteBattleEnd({ won: false });
    window.__qm.trackFights(g.clock.now);
    window.inBattle = false;
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    const rows = plain(await window.__qm.battleLogAll());
    assert.deepEqual(rows.map(r => [r.outcome, r.hero.hp]), [['lost', 1800]]);
});

// Gear and hits, for gear optimisation (XP per minute) and a damage model: the Battle Log had the
// hero's stat totals only, not what was worn or what each hit did.
const axe = (extra) => Object.assign({ uuid: 'u-axe', id: 'axe', name: 'Ornate Snowy Great Orcish Axe', base_name: 'Great Orcish Axe',
    quality: 'ornate', level: 3, element: 'water', power: 40, attack_bonus: 120, magic_bonus: 0, crit_bonus: 5,
    description: 'A heavy axe', icon: 'img/axe.png', place: 'weapon', type: 'weapon' }, extra);

test('each fight row records the gear worn then, from the live hero', async () => {
    const g = heroGame();
    g.window.currentUser.equipment = { weapon: axe({ name: 'Old Axe' }) }; // the session copy can be stale
    const live = Object.assign({}, g.window.currentUser, { equipment: { weapon: axe(), ward: null,
        head: { uuid: 'u-hood', id: 'hood', name: 'Hood', quality: 'standard', level: 1, element: null, defense_bonus: 30, hp_bonus: 12 } } });
    g.api.hero = () => live;
    fightOnce(g);
    const [r] = plain(await g.window.__qm.battleLogAll());
    assert.deepEqual(r.gear, {
        weapon: { id: 'axe', name: 'Ornate Snowy Great Orcish Axe', quality: 'ornate', level: 3, element: 'water', power: 40, attack: 120, crit: 5 },
        ward: null,
        head: { id: 'hood', name: 'Hood', quality: 'standard', level: 1, element: null, defense: 30, hp: 12 }
    });
});

function hitView(battle) {
    const me = { uuid: 'me', hp: 2000, total_hp: 2000 };
    return { user: { uuid: 'me' }, actor: me, battle: Object.assign({ uuid: 'h1', battleType: 'world:monster', party: { me },
        opponents: { f1: foe() } }, battle) };
}

const hit = (actor, target, extra) => Object.assign({ actor: { uuid: actor }, target: { uuid: target }, damage: [0], ward_damage: 0,
    is_crit: false, is_miss: false, is_weak: false, is_strong: false, is_immune: false, hp_healed: 0 }, extra);

function endFight(g) {
    g.window.gigaNoteBattleEnd({ won: true, exp: 10 });
    g.window.__qm.trackFights(g.clock.now);
    g.window.inBattle = false;
    g.clock.now += 1000;
    g.window.__qm.trackFights(g.clock.now);
}

test('every hit of a fight is logged: who, damage, ward damage, crit, miss, element and action', async () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    const view = hitView();
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    window.gigaNoteHit({ action_name: 'Attack' }, hit('me', 'f1', { damage: [600, 26], ward_damage: 100, is_crit: true, is_weak: true }), view);
    window.gigaNoteHit({ action_name: 'Frost III' }, hit('f1', 'me', { damage: [238] }), view);
    window.gigaNoteHit({ action_name: 'Attack' }, hit('me', 'f1', { is_miss: true, is_strong: true }), view);
    window.gigaNoteHit({ action_name: 'Heal' }, hit('me', 'me', { hp_healed: 300 }), view);
    endFight(g);
    const [r] = plain(await window.__qm.battleLogAll());
    assert.deepEqual(r.hits, [
        { by: 'me', dmg: 626, ward: 100, crit: true, weak: true, act: 'Attack' },
        { by: 'foe', dmg: 238, act: 'Frost III' },
        { by: 'me', dmg: 0, miss: true, strong: true, act: 'Attack' },
        { by: 'me', dmg: 0, heal: 300, act: 'Heal' }
    ]);
});

test('an ally\'s hit counts; replays and foes hitting someone else are not logged', async () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    const view = hitView();
    view.battle.party.pet = { uuid: 'pet' };
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    window.gigaNoteHit({ action_name: 'Bite' }, hit('pet', 'f1', { damage: [50] }), view);
    window.gigaNoteHit({ action_name: 'Claw' }, hit('f1', 'pet', { damage: [70] }), view);
    window.gigaNoteHit({ action_name: 'Attack' }, hit('me', 'f1', { damage: [999] }), Object.assign({}, view, { replay: true }));
    endFight(g);
    const [r] = plain(await window.__qm.battleLogAll());
    assert.deepEqual(r.hits, [{ by: 'ally', dmg: 50, act: 'Bite' }]);
});

test('a dungeon run\'s hits go to the foe they hit, even before the tracker sees the next foe', async () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    const view = hitView({ uuid: 'run', battleType: 'gauntlet', opponents: { a: foe({ uuid: 'a', name: 'Rat' }) } });
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    window.gigaNoteHit({ action_name: 'Attack' }, hit('me', 'a', { damage: [100] }), view);
    window.gigaNoteBattleEnd({ won: true, exp: 1 });
    view.battle.opponents = { b: foe({ uuid: 'b', name: 'Bat' }) }; // the next foe joins
    window.gigaNoteHit({ action_name: 'Attack' }, hit('me', 'b', { damage: [200] }), view);
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    window.gigaNoteHit({ action_name: 'Bite' }, hit('b', 'me', { damage: [30] }), view);
    endFight(g);
    const rows = plain(await window.__qm.battleLogAll());
    assert.deepEqual(rows.map(r => [r.foes[0].name, r.hits.map(h => h.by + ':' + h.dmg)]), [['Rat', ['me:100']], ['Bat', ['me:200', 'foe:30']]]);
});

test('a long fight keeps its first 80 hits', async () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    const view = hitView();
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    for (let i = 0; i < 100; i++) window.gigaNoteHit({ action_name: 'Attack' }, hit('me', 'f1', { damage: [i] }), view);
    endFight(g);
    const [r] = plain(await window.__qm.battleLogAll());
    assert.equal(r.hits.length, 80);
    assert.equal(r.hits[79].dmg, 79);
});

test('a bad hit object never throws into the battle view', () => {
    const g = heroGame();
    const view = hitView();
    g.window.gigaNoteBattleStart(view);
    assert.doesNotThrow(() => g.window.gigaNoteHit(null, null, view));
    assert.doesNotThrow(() => g.window.gigaNoteHit({}, { actor: null, target: {} }, view));
    assert.doesNotThrow(() => g.window.gigaNoteHit({}, hit('me', 'f1', { damage: null }), view));
});

test('the CSV has a column per gear slot and the hits in short form', async () => {
    const g = heroGame();
    const { window } = g;
    window.currentUser.equipment = { weapon: axe(), ward: null };
    window.inBattle = true;
    const view = hitView();
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    window.gigaNoteHit({ action_name: 'Attack' }, hit('me', 'f1', { damage: [626], ward_damage: 100, is_crit: true, is_weak: true }), view);
    window.gigaNoteHit({ action_name: 'Frost III' }, hit('f1', 'me', { damage: [238] }), view);
    window.gigaNoteHit({ action_name: 'Attack' }, hit('me', 'f1', { is_miss: true }), view);
    endFight(g);
    const lines = (await window.__qm.battleLogCsv()).trim().split('\n');
    const head = lines[0].split(',');
    for (const c of ['gear_weapon', 'gear_ward', 'gear_head', 'gear_torso', 'gear_legs', 'gear_acc', 'gear_acc2', 'hits'])
        assert.ok(head.includes(c), c);
    const row = lines[1].split(',');
    assert.equal(row[head.indexOf('gear_weapon')], 'Ornate Snowy Great Orcish Axe +3 [water]');
    assert.equal(row[head.indexOf('gear_ward')], '');
    assert.equal(row[head.indexOf('hits')], 'me:626cw/100 foe:238 me:0m');
});

test('the battle view reports each hit to Quick Hacks', () => {
    const { readFileSync, readdirSync } = require('node:fs');
    const { join } = require('node:path');
    const dir = join(__dirname, '../../main/resources/aethric/bundles');
    const common = readFileSync(join(dir, readdirSync(dir).find(f => f.startsWith('common-'))), 'utf8');
    assert.match(common, /this\.damageList\.push\(S\.damage\.reduce\(\(O, I\) => O \+ I, 0\)\)\n\s*\/\/GIGA:[^\n]*\n\s*if \(!this\.replay && typeof window\.gigaNoteHit === "function"\) window\.gigaNoteHit\(p, S, this\)/);
});

test('the Filters tab counts the log without loading every fight', async () => {
    const g = heroGame();
    const rows = [{ id: 1, ts: g.clock.now - 3 * 3600000 }, { id: 2, ts: g.clock.now - 3600000 }, { id: 3, ts: g.clock.now }];
    let getAll = 0;
    const later = fn => Promise.resolve().then(fn);
    const request = (result) => { const r = { result }; later(() => r.onsuccess && r.onsuccess()); return r; };
    const store = {
        count: () => request(rows.length),
        openCursor: () => request(rows.length ? { value: rows[0], continue() {}, delete() {} } : null),
        getAll: () => { getAll++; return request(rows.slice()); }
    };
    g.context.indexedDB = {
        open() {
            const req = { result: { transaction() { const tx = { objectStore: () => store }; later(() => later(() => later(() => tx.oncomplete && tx.oncomplete()))); return tx; } } };
            later(() => req.onsuccess());
            return req;
        }
    };
    const tab = g.window.__qm.buildFiltersTab();
    for (let i = 0; i < 20; i++) await Promise.resolve();
    const hints = [];
    const walk = n => { if (!n) return; if (/fights logged/.test(n.textContent || '')) hints.push(n.textContent); (n.children || []).forEach(walk); };
    walk(tab);
    assert.deepEqual(hints, ['3 fights logged, the first 3 h ago']);
    assert.equal(getAll, 0);
});

test('the battle view reports its start to Quick Hacks', () => {
    const { readFileSync, readdirSync } = require('node:fs');
    const { join } = require('node:path');
    const dir = join(__dirname, '../../main/resources/aethric/bundles');
    const common = readFileSync(join(dir, readdirSync(dir).find(f => f.startsWith('common-'))), 'utf8');
    assert.match(common, /window\.gigaBattle = this\n[\s\S]{0,400}?typeof window\.gigaNoteBattleStart === "function" && window\.gigaNoteBattleStart\(this\)/);
});

// Seen live (2026-12-31): 654 fights fled at once at 0 mana (nobody hit anybody) were counted as
// results against 68 kinds, so Skip Losing Monsters hid them all and XP Region stepped down tiers.
test('a flee in which nobody hit anybody is not a result for Skip Losing Monsters', () => {
    const storage = {};
    const g = heroGame(storage);
    g.window.recordBattles = true;
    for (let i = 0; i < 6; i++) fightOnce(g, { won: null, ms: 900 });
    const s = JSON.parse(storage.gigaMobStats || '{}')['Great Wyvern'] || {};
    assert.equal(s.r || '', '', 'no recent results from no-contact flees: ' + JSON.stringify(s));
    assert.ok(s.fights >= 6, 'still counted as fights in the totals');
});

test('a flee after a real exchange still counts against the kind', () => {
    const storage = {};
    const g = heroGame(storage);
    const { window } = g;
    window.recordBattles = true;
    window.inBattle = true;
    const view = hitView();
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    window.gigaNoteHit({ action_name: 'Bite' }, hit('f1', 'me', { damage: [900] }), view);
    window.inBattle = false;
    g.clock.now += 3000;
    window.__qm.trackFights(g.clock.now);
    const s = JSON.parse(storage.gigaMobStats)['Great Wyvern'];
    assert.equal(s.r, 'f');
});
