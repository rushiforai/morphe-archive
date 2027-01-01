// Run with node --test patches/src/test/js/aethric-smart.test.cjs
// Guild hunts, learning the best monsters, the freeze guard and session stats.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element, plain } = require('./aethric-quest-harness.cjs');

function fight(g, name, won, exp, ms) {
    const { window } = g;
    window.inBattle = true;
    window.gigaBattle = { battle: { uuid: 'b' + Math.random(), opponents: { o: { name } } } };
    window.__qm.trackFights(g.clock.now);
    g.clock.now += ms;
    if (won !== null) window.gigaNoteBattleEnd({ won, exp, gold: 10, orns: 1 });
    window.inBattle = false;
    window.gigaBattle = null;
    window.__qm.trackFights(g.clock.now);
}

test('fights are learned per monster: XP per minute, wins, flees', () => {
    const g = questGame();
    fight(g, 'Drake', true, 6000, 30000);
    fight(g, 'Drake', true, 6000, 30000);
    fight(g, 'Golem', null, 0, 20000); // fled: no result
    const stats = JSON.parse(g.storage.gigaMobStats);
    assert.deepEqual(stats.Drake, { fights: 2, wins: 2, flees: 0, losses: 0, xp: 12000, ms: 60000, r: 'ww', rt: 10 });
    assert.equal(stats.Golem.flees, 1);
    assert.equal(g.window.__qm.mobScore(stats.Drake), 12000);
    const s = g.window.gigaSessionStats;
    assert.deepEqual([s.fights, s.wins, s.flees, s.losses], [3, 2, 1, 0]);
});

function barGame(names, pos) {
    const g = questGame();
    const { window, api } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.preferBestMobs = true;
    const bar = g.document.getElementById('giga-right-bar');
    bar.replaceChildren();
    Object.keys(names).forEach(id => bar.appendChild(Object.assign(element(), { id })));
    api.mobs = () => Object.keys(names).map(id => ({ id, name: names[id], x: pos[id].x, y: pos[id].y }));
    api.mob = id => pos[id];
    api.fightRange = () => 23;
    api.engage = id => g.calls.push(['engage', id]);
    return g;
}

test('prefer best monsters: the most XP per minute in reach wins, losers are avoided', () => {
    const g = barGame({ a: 'Rat', b: 'Drake', c: 'Golem' }, { a: { x: 2, y: 0 }, b: { x: 15, y: 0 }, c: { x: 3, y: 0 } });
    g.storage.gigaMobStats = JSON.stringify({
        Rat: { fights: 5, wins: 5, flees: 0, losses: 0, xp: 1000, ms: 100000 },
        Drake: { fights: 5, wins: 5, flees: 0, losses: 0, xp: 50000, ms: 100000 },
        Golem: { fights: 4, wins: 1, flees: 3, losses: 0, xp: 99999, ms: 40000 } });
    g.clock.now += 6000;
    g.window.battleTick();
    assert.deepEqual(g.calls.filter(c => c[0] === 'engage').map(c => c[1]), ['b']);
    const h = barGame({ a: 'Rat', c: 'Golem' }, { a: { x: 2, y: 0 }, c: { x: 3, y: 0 } });
    h.storage.gigaMobStats = g.storage.gigaMobStats;
    h.window.preferBestMobs = false;
    h.clock.now += 6000;
    h.window.battleTick();
    assert.deepEqual(h.calls.filter(c => c[0] === 'engage').map(c => c[1]), ['a'], 'off: nearest as before');
});

function guildGame() {
    const g = questGame();
    const { window, responses } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.currentUser.tier = 5;
    window.autoGuildQuests = true;
    const task = (id, label, p) => ({ key: 'monsters', subject_id: id, label, progress: p });
    responses['POST tracker sync'] = () => ({ success: true, result: { quests: [{ heading: 'AG', quests: [
        { type: 'quest', quest: { uuid: 'q1', name: 'Q1', type_id: 'guild', tasks: [task('elf', 'Defeat Dark Elf Mage', [13, 28])] } },
        { type: 'quest', quest: { uuid: 'q2', name: 'Q2', type_id: 'guild', tasks: [task('prince', 'Defeat Demon Prince', [0, 10])] } }] }] } });
    responses['GET guild'] = () => ({ success: true, result: [
        { uuid: 'b1', name: 'Boss quest', can_take: true, tasks: [task('orc', 'Defeat Orc Lord', [0, 10])] },
        { uuid: 'b2', name: 'Normal quest', can_take: true, tasks: [task('yokai', 'Defeat Greater Yokai', [0, 10])] }] });
    responses['GET codex'] = p => ({ success: true, result: [{ uuid: p.entry, is_boss: p.entry === 'orc' || p.entry === 'prince', seeds_on: p.entry === 'elf' ? 'Region One' : '' }] });
    g.tick = async (n, step = 1000) => { for (let i = 0; i < n; i++) { g.clock.now += step; window.upkeepTick(); await g.flush(); } };
    return g;
}

test('guild quests whose monster is a boss are not taken', async () => {
    const g = guildGame();
    g.window.syncUpkeep();
    await g.tick(10);
    const accepts = g.calls.filter(c => c[0] === 'post' && c[2] && c[2].action === 'accept').map(c => c[2].quest_uuid);
    assert.ok(accepts.includes('b2'));
    assert.ok(!accepts.includes('b1'), 'boss quest skipped');
});

test('a 10-minute guild hunt each hour sends Auto Battle after open quest monsters (bosses left out)', async () => {
    const g = guildGame();
    g.window.syncUpkeep();
    await g.tick(10);
    assert.match(g.toast.textContent, /Guild hunt: Dark Elf Mage \(10 min\)/);
    for (let i = 0; i < 4; i++) { g.clock.now += 1000; g.window.battleTick(); await g.flush(); }
    assert.deepEqual(g.calls.filter(c => c[0] === 'tp').map(c => [c[1], c[2]])[0], [15, 35], 'went to the elf region');
    g.clock.now += 11 * 60000;
    const before = g.calls.length;
    for (let i = 0; i < 3; i++) { g.clock.now += 1000; g.window.battleTick(); await g.flush(); }
    assert.ok(!g.calls.slice(before).some(c => c[0] === 'tp' && c[1] === 15), 'hunt over');
});

function stuckGame() {
    const g = questGame();
    const { window } = g;
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.autoRecover = true;
    window.currentUser.experience = 100;
    g.reloads = 0;
    window.location = { reload: () => { g.reloads++; } };
    g.check = n => { for (let i = 0; i < n; i++) { g.clock.now += 30000; window.__qm.freezeGuardCheck(g.clock.now); } };
    return g;
}

test('freeze guard: no movement or XP for 10 min closes cards, then reloads once', () => {
    const g = stuckGame();
    const btn = { tagName: 'A', className: 'button', textContent: 'Continue', clicked: 0, disabled: false, getClientRects: () => [1], closest: () => null, querySelector: () => null, click() { this.clicked++; } };
    g.document.querySelectorAll = () => [btn];
    g.check(19);
    assert.equal(btn.clicked, 0);
    g.check(2);
    assert.equal(btn.clicked, 1, 'cards closed at 10 min');
    assert.equal(g.reloads, 0);
    g.check(5);
    assert.equal(g.reloads, 1, 'reloaded at 12 min');
    g.check(30);
    assert.equal(g.reloads, 1, 'at most once per 20 min... ');
});

test('freeze guard stays quiet while XP comes in, and when off', () => {
    const g = stuckGame();
    for (let i = 0; i < 40; i++) { g.window.currentUser.experience += 10; g.check(1); }
    assert.equal(g.reloads, 0);
    const h = stuckGame();
    h.window.autoRecover = false;
    h.check(60);
    assert.equal(h.reloads, 0);
});

test('session panel shows per-hour rates, fight counts and best monsters', () => {
    const g = questGame();
    const els = {};
    g.document.getElementById = id => els[id] || (els[id] = Object.assign(element(), { id, textContent: '' }));
    fight(g, 'Drake', true, 6000, 30000);
    g.window.totalExperience = 60000; g.window.totalGold = 6000; g.window.totalOrns = 600;
    g.window.sessionStarted = g.clock.now - 30 * 60000;
    g.window.__qm.buildFiltersTab();
    assert.equal(els['giga-stat-xph'].textContent, '120,000');
    assert.equal(els['giga-stat-goldh'].textContent, '12,000');
    assert.equal(els['giga-stat-fights'].textContent, '1 (1 won, 0 fled, 0 lost)');
    assert.match(els['giga-stat-best'].textContent, /Drake: 12,000 XP\/min of fighting, 100% won/);
});

test('new settings are saved', () => {
    const storage = {};
    const g = questGame(storage);
    g.window.preferBestMobs = true; g.window.autoRecover = true; g.window.saveProfile();
    const w = questGame(storage).window;
    assert.deepEqual([w.preferBestMobs, w.autoRecover], [true, true]);
});

test('session XP follows the hero total and never turns into NaN', () => {
    const g = questGame();
    const els = {};
    g.document.getElementById = id => els[id] || (els[id] = Object.assign(element(), { id, textContent: '' }));
    g.window.currentUser.experience = 1000;
    g.window.totalExperience = 0;
    g.window.__qm.buildFiltersTab();
    g.window.currentUser.experience = 5000;
    fight(g, 'Rat', true, undefined, 1000); // a result without exp
    g.window.__qm.buildFiltersTab();
    assert.equal(els['giga-stat-exp'].textContent, '4,000');
});
