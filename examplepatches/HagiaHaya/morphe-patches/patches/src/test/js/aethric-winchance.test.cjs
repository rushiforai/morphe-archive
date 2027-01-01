// Run with node --test patches/src/test/js/aethric-winchance.test.cjs
// Win Chance: a logistic model trained on the Battle Log (tools/aethric-fight-model/train.py)
// shows the chance to win on the battle screen, updated every turn.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, plain, quick } = require('./aethric-quest-harness.cjs');

const MODEL = { version: 1, trained_on: 10, intercept: 1.7729,
    features: ['level_gap', 'hits_to_kill', 'foe_vs_hero_hp', 'hero_hp_frac', 'hero_ward_frac', 'hero_mana_frac', 'kind_win_rate', 'kind_known',
        'is_boss', 'is_berserk', 'is_arisen', 'is_gleaming', 'dungeon'],
    weights: [-1.7333, -2.3274, 0.2678, 0.7816, 0.3201, 1.8531, 0.7783, 0.6564, 0.0243, -0.0826, -1.5599, 0.0, -0.2111], prior: [4, 5] };

function view(heroHp, foeHp, extra = {}) {
    return {
        user: { uuid: 'me' },
        actor: { uuid: 'me', hp: heroHp, total_hp: 2700, current_ward: 900, total_ward: 1800, mana: 175, total_mana: 350 },
        target: Object.assign({ uuid: 'f', name: 'Great Wyvern', level: 170, hp: foeHp, total_hp: 1300, current_ward: 0, total_ward: 650 }, extra),
        battle: { uuid: 'b1', turn: 'me', battleType: 'world:monster', opponents: {} }
    };
}

function withFoe(v) { v.battle.opponents = { f: v.target }; return v; }

// The same numbers as train.py's features() and a logistic regression.
function expected(v, kindWins, kindN) {
    const h = v.actor, f = v.target;
    const x = [(f.level - 159) / 50, Math.log1p((f.hp + f.current_ward) / 626), Math.log((f.total_hp + f.total_ward) / (h.total_hp + h.total_ward)),
        h.hp / h.total_hp, h.current_ward / h.total_ward, h.mana / h.total_mana, (kindWins + 4) / (kindN + 5), Math.log1p(kindN), 0, 0, 0, 0, 0];
    const z = MODEL.weights.reduce((s, w, i) => s + w * x[i], MODEL.intercept);
    return 1 / (1 + Math.exp(-z));
}

function game(storage) {
    const g = questGame(storage);
    Object.assign(g.window.currentUser, { level: 159, attack: 626, magic: 58 });
    g.window.__qm.setFightModel(MODEL);
    return g;
}

test('the win chance is the trained logistic model over the live battle numbers', () => {
    const storage = { gigaMobStats: JSON.stringify({ 'Great Wyvern': { fights: 8, wins: 6, flees: 2, losses: 0, xp: 0, ms: 0 } }) };
    const g = game(storage);
    const v = withFoe(view(2000, 1300));
    assert.ok(Math.abs(g.window.__qm.winChance(v) - expected(v, 6, 8)) < 1e-9);
});

test('the chance rises as the foe loses HP and falls as the hero does', () => {
    const g = game();
    const start = g.window.__qm.winChance(withFoe(view(2700, 1300)));
    const later = g.window.__qm.winChance(withFoe(view(2700, 200)));
    const hurt = g.window.__qm.winChance(withFoe(view(300, 1300)));
    assert.ok(later > start && hurt < start, [start, later, hurt].join(' '));
});

test('no chance for fights with several foes, raids or arena (the model was not trained on them)', () => {
    const g = game();
    const v = withFoe(view(2000, 1300));
    v.battle.opponents.g = Object.assign({}, v.target, { uuid: 'g' });
    assert.equal(g.window.__qm.winChance(v), null);
    const raid = withFoe(view(2000, 1300));
    raid.battle.battleType = 'worldraid';
    assert.equal(g.window.__qm.winChance(raid), null);
});

test('the battle screen shows the chance during a fight and hides it afterwards', () => {
    const g = game();
    const { window, document } = g;
    window.showWinChance = true;
    window.inBattle = true;
    window.gigaBattle = withFoe(view(2000, 1300));
    window.__qm.updateWinChance();
    const el = document.getElementById('giga-win-chance');
    assert.ok(el, 'badge created');
    assert.match(el.textContent, /^Win \d+%$/);
    assert.notEqual(el.style.display, 'none');
    window.inBattle = false;
    window.gigaBattle = null;
    window.__qm.updateWinChance();
    assert.equal(el.style.display, 'none');
});

test('Show Win Chance off: no badge', () => {
    const g = game();
    g.window.showWinChance = false;
    g.window.inBattle = true;
    g.window.gigaBattle = withFoe(view(2000, 1300));
    g.window.__qm.updateWinChance();
    const el = g.document.getElementById('giga-win-chance');
    assert.ok(!el || el.style.display === 'none');
});

test('the Battle Log notes the chance at the start of each fight (to check the model later)', async () => {
    const g = game();
    const { window } = g;
    window.recordBattles = true;
    window.inBattle = true;
    window.gigaBattle = withFoe(view(2000, 1300));
    window.__qm.trackFights(g.clock.now);
    window.gigaNoteBattleEnd({ won: true, exp: 1 });
    window.inBattle = false;
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    const rows = plain(await window.__qm.battleLogAll());
    assert.equal(typeof rows[0].win_chance, 'number');
});

test('Show Win Chance is on by default, saved, and on the Filters tab; the model ships in the script', () => {
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.showWinChance, true);
    const labels = [];
    const walk = n => { if (!n) return; if (n.tagName === undefined && typeof n.textContent === 'string' && n.textContent) labels.push(n.textContent); (n.children || []).forEach(walk); };
    walk(g.window.__qm.buildFiltersTab());
    assert.ok(labels.includes('Show Win Chance'));
    g.window.showWinChance = false; g.window.saveProfile();
    assert.equal(questGame(storage).window.showWinChance, false);
    assert.match(quick, /\/\/ FIGHT_MODEL:BEGIN[^\n]*\n\s*var FIGHT_MODEL = \{"version": 1, "trained_on": \d+/);
});

test('the hero is taken from the battle party, not the actor (the foe on its own turn)', async () => {
    // Seen in a player's Battle Log: hero HP 60 / 1205 = the monster's numbers.
    const g = game();
    const v = withFoe(view(2000, 1300));
    const hero = v.actor;
    v.battle.party = { me: hero };
    v.actor = Object.assign({}, v.target); // the foe's turn
    assert.ok(Math.abs(g.window.__qm.winChance(v) - expected(Object.assign({}, v, { actor: hero }), 0, 0)) < 1e-9);
    const { window } = g;
    window.recordBattles = true;
    window.inBattle = true;
    window.gigaBattle = v;
    window.__qm.trackFights(g.clock.now);
    window.gigaNoteBattleEnd({ won: true, exp: 1 });
    window.inBattle = false;
    g.clock.now += 1000;
    window.__qm.trackFights(g.clock.now);
    const rows = plain(await window.__qm.battleLogAll());
    assert.deepEqual([rows[0].hero.hp, rows[0].hero.total_hp], [2000, 2700]);
});

test('a mage\'s chance uses magic as the hitting stat', () => {
    const g = game();
    const v = withFoe(view(2000, 1300));
    const melee = g.window.__qm.winChance(v);
    g.window.currentUser.magic = 1500;
    assert.ok(g.window.__qm.winChance(v) > melee);
});

// Battle Log since the model shipped: of 664 fights it gave 90%+ at the start, Auto Exit fled 15
// (e.g. a Great Wyvern left at 513 of 1100 HP with the hero at 1805 of 2790) and 1 was lost.
test('Trust Win Chance: Auto Exit does not flee while the live chance is at or above the threshold', () => {
    const g = game();
    const { window } = g;
    window.trustWinChance = true;
    window.winChanceKeep = 0.75;
    const good = withFoe(view(1800, 500));
    const bad = withFoe(view(150, 1300));
    assert.ok(g.window.__qm.winChance(good) >= 0.75 && g.window.__qm.winChance(bad) < 0.75);
    assert.equal(window.gigaKeepFighting(good), true);
    assert.equal(window.gigaKeepFighting(bad), false, 'a fight it rates low may still be left');
    assert.match(g.toast.textContent, /Win \d+%: fighting on/);
    window.trustWinChance = false;
    assert.equal(window.gigaKeepFighting(good), false);
});

test('no model answer (raids, several foes): Auto Exit decides as before', () => {
    const g = game();
    g.window.trustWinChance = true;
    const raid = withFoe(view(1800, 500));
    raid.battle.battleType = 'worldraid';
    assert.equal(g.window.gigaKeepFighting(raid), false);
});

test('the game asks Quick Hacks before Auto Exit leaves a fight', () => {
    const { readFileSync, readdirSync } = require('node:fs');
    const { join } = require('node:path');
    const dir = join(__dirname, '../../main/resources/aethric/bundles');
    const common = readFileSync(join(dir, readdirSync(dir).find(f => f.startsWith('common-'))), 'utf8');
    assert.match(common, /if \(myHpDif > enemyHpDif && !\(typeof window\.gigaKeepFighting === "function" && window\.gigaKeepFighting\(this\)\)\) \{/);
});

test('Trust Win Chance (on) and its threshold (75%) are saved and on the Automation tab', () => {
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.trustWinChance, true);
    assert.equal(g.window.winChanceKeep, 0.75);
    const labels = [];
    const walk = n => { if (!n) return; if (n.tagName === undefined && typeof n.textContent === 'string' && n.textContent) labels.push(n.textContent); (n.children || []).forEach(walk); };
    walk(g.window.__qm.buildAutomationTab());
    assert.ok(labels.includes('Trust Win Chance') && labels.includes('Keep Fighting From'));
    Object.assign(g.window, { trustWinChance: false, winChanceKeep: 0.9 });
    g.window.saveProfile();
    const w = questGame(storage).window;
    assert.deepEqual([w.trustWinChance, w.winChanceKeep], [false, 0.9]);
});

test('kind_hit_frac: the hardest hit this monster kind dealt before, against the hero\'s HP + ward', () => {
    const storage = { gigaFoeHits: JSON.stringify({ wyv: 3000 }) };
    const g = questGame(storage);
    Object.assign(g.window.currentUser, { level: 159, attack: 626, magic: 58 });
    g.window.__qm.setFightModel(Object.assign({}, MODEL, { features: MODEL.features.concat(['kind_hit_frac']), weights: MODEL.weights.concat([-4]) }));
    const v = withFoe(view(2000, 1300, { type_id: 'wyv' }));
    const hard = g.window.__qm.winChance(v);
    v.target.type_id = 'other';
    v.battle.opponents = { f: v.target };
    const unknown = g.window.__qm.winChance(v);
    assert.ok(hard < unknown, hard + ' vs ' + unknown);
    const z = Math.log(hard / (1 - hard)) - Math.log(unknown / (1 - unknown));
    assert.ok(Math.abs(z - (-4 * 3000 / (2700 + 1800))) < 1e-9);
});

// The chance updates every turn, but the model is trained on fight-start snapshots, where some
// numbers barely vary (the hero's ward is full in 17,794 of 17,819 logged fights): a fitted weight
// for them is noise and can come out with the wrong sign. The shipped model must never make the
// chance rise as the hero loses HP, ward or mana, or fall as the foe loses HP.
test('the shipped model: losing HP, ward or mana never raises the chance; hurting the foe never lowers it', () => {
    const m = JSON.parse(quick.match(/var FIGHT_MODEL = (\{.*?\});/)[1]);
    const w = f => m.weights[m.features.indexOf(f)];
    for (const f of ['hero_hp_frac', 'hero_ward_frac', 'hero_mana_frac']) assert.ok(w(f) >= 0, f + ' weight ' + w(f));
    assert.ok(w('hits_to_kill') <= 0, 'hits_to_kill weight ' + w('hits_to_kill'));
    const g = questGame();
    Object.assign(g.window.currentUser, { level: 159, attack: 626, magic: 58 });
    const fresh = g.window.__qm.winChance(withFoe(view(2700, 1300)));
    const v = withFoe(view(2700, 1300));
    v.actor.current_ward = 0;
    assert.ok(g.window.__qm.winChance(v) <= fresh, 'ward lost');
    assert.ok(g.window.__qm.winChance(withFoe(view(900, 1300))) < fresh, 'HP lost');
    assert.ok(g.window.__qm.winChance(withFoe(view(2700, 300))) > fresh, 'foe hurt');
});
