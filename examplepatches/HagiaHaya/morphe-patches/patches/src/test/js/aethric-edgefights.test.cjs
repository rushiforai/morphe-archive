// Run with node --test patches/src/test/js/aethric-edgefights.test.cjs
// Edge Fights (for a test hero): Auto Battle picks monsters the Win Chance model gives 50-85%
// before the fight and fights them to the end, so the Battle Log gets the close fights and real
// losses the model learns most from (it had ~4% losses, most of them flees).
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element, plain } = require('./aethric-quest-harness.cjs');

const HERO = { level: 169, tier: 7, attack: 851, magic: 58, hp: 4350, current_hp: 4350, ward: 3025, mana: 300, current_mana: 300 };

function heroGame(storage) {
    const g = questGame(storage);
    Object.assign(g.window.currentUser, HERO);
    return g;
}

function battleView(foe) {
    const me = { uuid: 'me', hp: HERO.hp, total_hp: HERO.hp, current_ward: HERO.ward, total_ward: HERO.ward, mana: HERO.mana, total_mana: HERO.mana };
    return { user: { uuid: 'me' }, actor: me, battle: { uuid: 'b-' + foe.uuid, entityId: foe.uuid, battleType: 'world:monster', party: { me },
        opponents: { [foe.uuid]: foe } } };
}

const orc = (extra) => Object.assign({ uuid: 'o1', name: 'Great Orc', type_id: 'orc', level: 166, hp: 1200, total_hp: 1200,
    current_ward: 600, total_ward: 600, is_boss: false, is_berserk: false, is_arisen: false, is_gleaming: false }, extra);

test('before a fight, a kind met before gets the same Win Chance as the fight then opens with', () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    const view = battleView(orc());
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view); // the kind's size is remembered as the fight opens
    const inFight = window.__qm.winChance(view);
    const before = window.__qm.mapMobChance({ id: 'o2', name: 'Great Orc', type_id: 'orc', level: 166, is_boss: false, is_arisen: false, is_berserk: false });
    assert.ok(inFight > 0 && inFight < 1);
    assert.ok(Math.abs(before - inFight) < 1e-9, before + ' vs ' + inFight);
});

test('right after a defeat (1 HP) a monster is rated as the healed hero will fight it', () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    const view = battleView(orc());
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    const inFight = window.__qm.winChance(view); // the hero at full HP and mana
    Object.assign(window.currentUser, { current_hp: 1 });
    g.api.hero = () => window.currentUser;
    const before = window.__qm.mapMobChance({ id: 'o2', name: 'Great Orc', type_id: 'orc', level: 166, is_boss: false, is_arisen: false, is_berserk: false });
    assert.ok(Math.abs(before - inFight) < 1e-9, before + ' vs ' + inFight);
});

test('low mana is kept in the rating: nothing refills it between fights (seen live: fights opened at 6% mana)', () => {
    const g = heroGame();
    const { window } = g;
    window.inBattle = true;
    const view = battleView(orc());
    view.actor.mana = 18; // 6% of 300
    view.battle.party.me = view.actor;
    window.gigaBattle = view;
    window.gigaNoteBattleStart(view);
    const inFight = window.__qm.winChance(view);
    Object.assign(window.currentUser, { current_hp: 1, current_mana: 18 });
    g.api.hero = () => window.currentUser;
    const before = window.__qm.mapMobChance({ id: 'o2', name: 'Great Orc', type_id: 'orc', level: 166, is_boss: false, is_arisen: false, is_berserk: false });
    assert.ok(Math.abs(before - inFight) < 1e-9, before + ' vs ' + inFight);
});

test('a foe\'s size: a kind met before is scaled by level, a new kind comes from its level and flags', () => {
    const g = heroGame();
    const { window } = g;
    window.gigaNoteBattleStart(battleView(orc({ level: 100, hp: 1000, total_hp: 1000, current_ward: 0, total_ward: 0 })));
    const known = window.__qm.foeSizeEstimate({ type_id: 'orc', level: 200 });
    assert.ok(Math.abs(known - 1000 * Math.pow(2, 0.94)) < 1e-6, String(known));
    // Seen live: Orc Marauder, level 124, 980 HP + 490 ward.
    const fresh = window.__qm.foeSizeEstimate({ type_id: 'marauder', level: 124 });
    assert.ok(fresh > 1470 / 1.3 && fresh < 1470 * 1.3, String(fresh));
    assert.ok(window.__qm.foeSizeEstimate({ type_id: 'x', level: 124, is_boss: true }) > 3 * fresh);
    // Berserk monsters are bigger: a normal one's size is not used for them.
    assert.notEqual(window.__qm.foeSizeEstimate({ type_id: 'orc', level: 100, is_berserk: true }), 1000);
});

// A stand-in model: the chance depends on the level gap only (hero 169): +10 -> 82%, -50 -> 99.9%, +50 -> 8%.
const LEVEL_MODEL = { version: 1, trained_on: 1, intercept: 2.5, features: ['level_gap'], weights: [-5], prior: [4, 5] };

function edgeGame(mobs, stats = {}) {
    const g = heroGame({ gigaMobStats: JSON.stringify(stats) });
    const { window, api } = g;
    window.__qm.setFightModel(LEVEL_MODEL);
    const bar = g.document.getElementById('giga-right-bar');
    bar.replaceChildren();
    for (const m of mobs) bar.appendChild(Object.assign(element(), { id: m.id }));
    api.mob = id => { const m = mobs.find(x => x.id === id); return m && { x: m.x, y: m.y }; };
    g.setMobs(mobs.map(m => Object.assign({ type_id: m.name.toLowerCase(), is_boss: false, is_arisen: false, is_berserk: false, location: [m.y, m.x] }, m)));
    window.activateAutoBattle = true;
    window.autoQuest = false;
    window.autoBattleQuestOnly = false;
    window.preferBestMobs = false;
    window.trustWinChance = false;
    api.engage = id => g.calls.push(['engage', id]);
    api.fightRange = () => 23;
    g.engaged = () => g.calls.filter(c => c[0] === 'engage').map(c => c[1]);
    return g;
}

const EASY = { id: 'e1', name: 'Rat', level: 119, x: 1, y: 0 };      // 99.9%, nearest
const CLOSE = { id: 'c1', name: 'Troll', level: 179, x: 9, y: 0 };   // 82%
const HARD = { id: 'h1', name: 'Titan', level: 219, x: 5, y: 0 };    // 8%
const LOSING = { Troll: { fights: 10, wins: 1, flees: 4, losses: 5, xp: 1, ms: 1, r: 'llffllffwl', rt: 7 } };

test('Edge Fights picks a monster rated 35-85% over a nearer easy one, even a kind Skip Losing would pass over', () => {
    const g = edgeGame([EASY, CLOSE, HARD], LOSING);
    g.window.edgeFights = true;
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['c1']);
});

test('with Edge Fights off, Auto Battle picks as before', () => {
    const g = edgeGame([EASY, CLOSE, HARD], LOSING);
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['e1']);
});

test('the band reaches down to 35%: a 40% monster is an edge fight, a 29% one is not', () => {
    const MID = { id: 'm1', name: 'Ogre', level: 198, x: 6, y: 0 };   // 40%
    const LOW = { id: 'l1', name: 'Giant', level: 203, x: 2, y: 0 };  // 29%, nearer
    const g = edgeGame([EASY, LOW, MID]);
    g.window.edgeFights = true;
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['m1']);
});

test('with no monster rated 35-85% in reach, Edge Fights picks as usual', () => {
    const g = edgeGame([EASY, HARD]);
    g.window.edgeFights = true;
    g.window.battleTick();
    assert.deepEqual(g.engaged(), ['e1']);
});

test('an edge fight is fought to the end: Auto Exit may not flee from it, from others it still may', () => {
    const g = edgeGame([EASY, CLOSE]);
    const { window } = g;
    window.edgeFights = true;
    window.battleTick();
    assert.deepEqual(g.engaged(), ['c1']);
    const edge = battleView(orc({ uuid: 'c1', name: 'Troll', level: 179 }));
    const other = battleView(orc({ uuid: 'e1', name: 'Rat', level: 119 }));
    assert.equal(window.gigaKeepFighting(edge), true);
    assert.match(g.toast.textContent, /to the end/);
    assert.equal(window.gigaKeepFighting(other), false);
    window.edgeFights = false;
    assert.equal(window.gigaKeepFighting(edge), false);
});

test('the Battle Log marks which fights were edge fights', async () => {
    const g = edgeGame([EASY, CLOSE]);
    const { window } = g;
    window.edgeFights = true;
    window.battleTick();
    for (const foe of [orc({ uuid: 'c1', name: 'Troll', level: 179 }), orc({ uuid: 'e1', name: 'Rat', level: 119 })]) {
        window.inBattle = true;
        const view = battleView(foe);
        window.gigaBattle = view;
        window.gigaNoteBattleStart(view);
        window.gigaNoteBattleEnd({ won: false });
        window.inBattle = false;
        g.clock.now += 1000;
        window.__qm.trackFights(g.clock.now);
    }
    const rows = plain(await window.__qm.battleLogAll());
    assert.deepEqual(rows.map(r => [r.foes[0].name, r.edge]), [['Troll', true], ['Rat', false]]);
    const csv = (await window.__qm.battleLogCsv()).trim().split('\n');
    const head = csv[0].split(',');
    assert.equal(csv[1].split(',')[head.indexOf('edge')], 'true');
});

test('Edge Fights is off by default, saved with the profile, and on the Filters tab', () => {
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.edgeFights, false);
    g.window.edgeFights = true;
    g.window.saveProfile();
    assert.equal(questGame(storage).window.edgeFights, true);
    const tab = g.window.__qm.buildFiltersTab();
    const labels = [];
    const walk = n => { if (!n) return; if (typeof n.textContent === 'string' && /^Edge Fights/.test(n.textContent)) labels.push(n.textContent); (n.children || []).forEach(walk); };
    walk(tab);
    assert.ok(labels.length >= 1, 'Edge Fights toggle on the Filters tab');
});
