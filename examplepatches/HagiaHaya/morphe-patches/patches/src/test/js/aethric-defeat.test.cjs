// Run with node --test patches/src/test/js/aethric-defeat.test.cjs
// After a defeat the game moves the hero to the town he visited last (with 1 HP). Auto Battle
// then stood there: a Teleport tab jump or map tap in the 10 minutes before held XP Region (the
// move after a defeat is not the player's), and without XP Region nothing took him back.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element, avalonSource } = require('./aethric-quest-harness.cjs');

function defeatGame({ xp = 'off' } = {}) {
    const g = questGame();
    const { window, api } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.healBeforeFights = false;
    window.xpRegion = xp;
    window.teleportToMobs = true;
    g.setMobs([]);
    g.document.getElementById('giga-right-bar').replaceChildren();
    g.battle = (n = 1) => { for (let i = 0; i < n; i++) { g.clock.now += 1000; window.battleTick(); } };
    g.tps = () => g.calls.filter(c => c[0] === 'tp').map(c => [c[1], c[2]]);
    return g;
}

test('after a defeat Auto Battle takes the hero back to where he was fighting', () => {
    const g = defeatGame();
    g.api.teleportTo({ x: 184, y: 249 }); // the game moved him to Origin Town
    g.calls.length = 0;
    g.window.gigaNoteDefeat({ x: 82, y: 272 });
    g.battle(3);
    assert.deepEqual(g.tps(), [], 'the map settles first');
    g.battle(3);
    assert.deepEqual(g.tps(), [[82, 272]]);
    g.battle(3);
    assert.match(g.toast.textContent, /Back to where you fought/);
    g.battle(10);
    assert.equal(g.tps().length, 1, 'only once');
});

test('a teleport the map undid (back in town) is tried again', () => {
    const g = defeatGame();
    g.window.gigaNoteDefeat({ x: 82, y: 272 });
    g.battle(5);
    assert.equal(g.tps().length, 1);
    g.api.teleportTo({ x: 184, y: 249 }); // the map came back with the town position
    g.calls.length = 0;
    g.battle(4);
    assert.deepEqual(g.tps(), [[82, 272]]);
});

test('the way back waits until the hero is healed above the Auto Battle minimum', () => {
    const g = defeatGame();
    g.window.autoBattleMinHpPercent = 30;
    Object.assign(g.window.currentUser, { hp: 2000, current_hp: 1 });
    g.window.gigaNoteDefeat({ x: 82, y: 272 });
    g.battle(3);
    assert.deepEqual(g.tps(), []);
    g.window.currentUser.current_hp = 2000;
    g.battle(3);
    assert.deepEqual(g.tps(), [[82, 272]]);
});

test('a defeat ends the hold of an earlier Teleport tab jump or map tap', () => {
    const g = defeatGame();
    g.window.gigaManualMoveAt = g.clock.now - 60000;
    g.window.gigaNoteDefeat({ x: 82, y: 272 });
    assert.equal(g.window.gigaManualMoveAt, 0);
});

test('with XP Region on, the region takes him back (no extra trip)', () => {
    const g = defeatGame({ xp: 'lagoon' });
    g.api.regions = () => [{ uuid: 'lagoon', name: 'Fen Lagoon', tier: 1 }];
    g.api.regionBounds = () => [{ left: 100, right: 140, top: 0, bottom: 20 }];
    g.api.regionCenter = () => ({ x: 120, y: 10 });
    g.window.gigaNoteDefeat({ x: 82, y: 272 });
    g.battle(2);
    assert.deepEqual(g.tps(), [[120, 10]]);
});

test('the map tells Quick Hacks about a defeat, with where the hero fell', () => {
    const fn = avalonSource.split('onPlayerDefeated() {')[1].split('\n        }')[0];
    assert.match(fn, /gigaDefeatSpot = j\.location \?/);
    assert.match(fn, /window\.gigaNoteDefeat\(gigaDefeatSpot\)/);
});

test('closing an old battle view never ends the fight now on screen (dungeon floors went unplayed)', () => {
    const { readFileSync, readdirSync } = require('node:fs');
    const { join } = require('node:path');
    const dir = join(__dirname, '../../main/resources/aethric/bundles');
    const common = readFileSync(join(dir, readdirSync(dir).find(f => f.startsWith('common-'))), 'utf8');
    const close = common.split('    closeBattle() {')[1].split('\n    }\n};')[0];
    assert.match(close, /if \(this\.gigaClosed && !this\.replay\) return/);
    assert.match(close, /if \(!window\.gigaBattle \|\| window\.gigaBattle === this\) \{\s*window\.inBattle = false/);
    // Behaviour: run the guard on two views.
    const body = close.split('//GIGA: Resolve things when battle is finished (only for the battle on screen)')[0];
    const guard = new Function('window', 'return function () {' + body + '\n if (!window.gigaBattle || window.gigaBattle === this) window.inBattle = false; return "closed" }');
    const win = { inBattle: true };
    const closeFn = guard(win);
    const oldView = {}, newView = {};
    win.gigaBattle = newView;
    assert.equal(closeFn.call(oldView), 'closed');
    assert.equal(win.inBattle, true, 'the new fight keeps going');
    assert.equal(closeFn.call(oldView), undefined, 'a second close of the old view does nothing');
});

test('a session refresh does not end the fight on screen', () => {
    const { readFileSync, readdirSync } = require('node:fs');
    const { join } = require('node:path');
    const dir = join(__dirname, '../../main/resources/aethric/bundles');
    const common = readFileSync(join(dir, readdirSync(dir).find(f => f.startsWith('common-'))), 'utf8');
    const session = common.split('provideSession(t) {')[1].split('window.allowNextTarget = true;')[0];
    assert.match(session, /if \(!window\.gigaBattle\) window\.inBattle = false;/);
});

// Seen live (twice): a dungeon fight on screen with inBattle false, nothing playing it, until the
// freeze guard reloaded the game 12 minutes later.
test('an open, unfinished battle view with inBattle false for 3 s is played again', () => {
    const { questGame } = require('./aethric-quest-harness.cjs');
    const g = questGame();
    const { window } = g;
    window.gigaBattle = { battle: { uuid: 'b', opponents: {} }, finished: false };
    window.inBattle = false;
    window.__qm.trackFights(g.clock.now);
    g.clock.now += 2000;
    window.__qm.trackFights(g.clock.now);
    assert.equal(window.inBattle, false, 'not at once (the view may be closing)');
    g.clock.now += 2000;
    window.__qm.trackFights(g.clock.now);
    assert.equal(window.inBattle, true);
    window.gigaBattle.finished = true;
    window.inBattle = false;
    g.clock.now += 5000;
    window.__qm.trackFights(g.clock.now);
    window.__qm.trackFights(g.clock.now + 5000);
    assert.equal(window.inBattle, false, 'a finished fight stays over');
});
