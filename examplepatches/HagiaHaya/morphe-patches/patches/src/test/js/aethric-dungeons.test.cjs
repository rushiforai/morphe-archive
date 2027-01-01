// Run with node --test patches/src/test/js/aethric-dungeons.test.cjs
// Battle Dungeons: run gauntlet dungeons (a chain of fights the game itself runs once started)
// whenever one is available, and do the story step "Enter a dungeon" for Auto Quests.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, element } = require('./aethric-quest-harness.cjs');

const POIS = [
    { uuid: 'beast_den', name: 'Beast Den', tier: 6, poi_type: 'dungeon', mode: 'gauntlet', x: 258, y: 383 },
    { uuid: 'dragon_roost', name: 'Dragon Roost', tier: 7, poi_type: 'dungeon', mode: 'gauntlet', x: 203, y: 315 },
    { uuid: 'votg', name: 'Valley of the Gods', tier: 10, poi_type: 'dungeon', mode: 'gauntlet', x: 158, y: 126 },
    { uuid: 'goblin_patch', name: 'Goblin Fortress', tier: 2, poi_type: 'dungeon', mode: 'deep_dungeon', x: 345, y: 291 },
    { uuid: 'mushroom', name: 'A Mushroom', tier: 2, poi_type: 'dungeon', mode: null, x: 194, y: 189 },
    { uuid: 'the_depths', name: 'The Depths', tier: 7, poi_type: 'dungeon', mode: null, x: 600, y: 600 },
    { uuid: 'tower1', name: 'Tower', tier: 9, poi_type: 'tower', mode: null, x: 1, y: 1 }
];

function dungeonGame({ available = {}, modes = {}, story = false, cont = {} } = {}) {
    available = Object.assign({ the_depths: false }, available); // only the Tier-choice test uses it
    const g = questGame();
    const { window, api, responses } = g;
    window.SERVER_URI = 'https://srv';
    window.autoQuest = false;
    window.activateAutoBattle = true;
    window.autoContinue = true;
    window.xpRegion = 'off';
    window.autoDungeon = !story;
    window.currentUser.tier = 7;
    api.pois = () => POIS;
    api.nearestWalkable = loc => loc;
    g.dungeonCalls = [];
    g.startTiers = [];
    api.enterPoi = uuid => {
        g.dungeonCalls.push(['open', uuid]);
        // The screen offers a Tier choice only for dungeons without fixed dungeon_info (game rule).
        const fixed = !['mushroom', 'giant_abyss', 'the_depths'].includes(uuid);
        window.gigaDungeon = { scope: uuid, loading: false, gauntletAvailable: available[uuid] !== false && !cont[uuid], continueAvailable: !!cont[uuid], modes_available: [{ uuid: 'default' }],
            mode: { uuid: 'default', tier_enabled: true }, dungeon_info: fixed ? { tier: 6 } : undefined, user: window.currentUser, tierValue: 7,
            tierChanged(v) { this.tierValue = v; },
            startGauntlet() { g.dungeonCalls.push(['start', uuid]); g.startTiers.push([uuid, this.tierValue]); window.gigaDungeon = null; window.gigaGauntletScene = {}; window.gigaSceneApi = null; },
            closeDungeon() { g.dungeonCalls.push(['close', uuid]); window.gigaDungeon = null; } };
        return true;
    };
    responses['GET https://srv/api/dungeon/'] = p => ({ success: true, available: available[p.shop_uuid] !== false && !cont[p.shop_uuid],
        continue_available: !!cont[p.shop_uuid], cost_to_continue: 0,
        dungeon_mode: modes[p.shop_uuid] || (POIS.find(x => x.uuid === p.shop_uuid) || {}).mode || 'gauntlet', tokens_available: 10, delta_from_now: 0 });
    // The map scene comes back when the game unloads the dungeon scene.
    g.endRun = () => { window.gigaGauntletScene = null; window.gigaSceneApi = api; };
    g.tick = async (n, step = 2000) => { for (let i = 0; i < n; i++) { g.clock.now += step; window.dungeonTick(); await g.flush(); } };
    const bar = g.document.getElementById('giga-right-bar');
    bar.replaceChildren();
    bar.appendChild(Object.assign(element(), { id: 'm1' }));
    api.mob = () => ({ x: 1, y: 0 });
    api.engage = id => g.calls.push(['engage', id]);
    api.fightRange = () => 23;
    return g;
}

test('Battle Dungeons runs the highest-tier gauntlet at or below the hero tier: travels, opens, starts', async () => {
    const g = dungeonGame();
    await g.tick(9);
    assert.deepEqual(g.calls.filter(c => c[0] === 'tp').map(c => [c[1], c[2]])[0], [203, 315], 'Dragon Roost (T7), not the T10 Valley or deep dungeons');
    assert.deepEqual(g.dungeonCalls, [['open', 'dragon_roost'], ['start', 'dragon_roost']]);
    assert.equal(g.window.gigaDungeonActive, true);
});

test('during a dungeon run Auto Battle starts no world fight; afterwards it does', async () => {
    const g = dungeonGame();
    await g.tick(9);
    g.window.gigaSceneApi = g.api; // even with a map bridge around, the run owns the hero
    g.window.battleTick();
    assert.equal(g.calls.filter(c => c[0] === 'engage').length, 0);
    g.endRun();
    await g.tick(2);
    assert.equal(g.window.gigaDungeonActive, false);
    assert.match(g.toast.textContent, /Dragon Roost/);
    const me = g.api.origin(); // the run left the hero at the dungeon: a mob next to him
    g.api.mob = () => ({ x: me.x + 1, y: me.y });
    g.window.battleTick();
    assert.ok(g.calls.some(c => c[0] === 'engage'));
});

test('an unavailable dungeon (cooldown) is skipped for the next one', async () => {
    const g = dungeonGame({ available: { dragon_roost: false } });
    await g.tick(9);
    assert.deepEqual(g.dungeonCalls.filter(c => c[0] === 'start'), [['start', 'beast_den']]);
});

test('a dungeon the screen says is not available closes again and is not retried at once', async () => {
    const g = dungeonGame();
    g.api.enterPoi = uuid => {
        g.dungeonCalls.push(['open', uuid]);
        g.window.gigaDungeon = { scope: uuid, loading: false, gauntletAvailable: false, modes_available: [{}],
            startGauntlet() { g.dungeonCalls.push(['start', uuid]); }, closeDungeon() { g.dungeonCalls.push(['close', uuid]); g.window.gigaDungeon = null; } };
        return true;
    };
    await g.tick(10);
    assert.equal(g.dungeonCalls.filter(c => c[0] === 'start').length, 0);
    assert.ok(g.dungeonCalls.some(c => c[0] === 'close'));
    assert.equal(g.dungeonCalls.filter(c => c[0] === 'open' && c[1] === 'dragon_roost').length, 1);
});

test('a dungeon screen that never opens is given up after 30 s', async () => {
    const g = dungeonGame({ available: { beast_den: false, mushroom: false } });
    g.api.enterPoi = uuid => { g.dungeonCalls.push(['open', uuid]); return true; };
    await g.tick(25); // 50 s
    assert.equal(g.window.gigaDungeonActive, false);
});

test('nothing starts with the switch off, in a fight, during a refill, or while Auto Quests works', async () => {
    const g = dungeonGame();
    g.window.autoDungeon = false;
    await g.tick(3);
    g.window.autoDungeon = true;
    g.window.inBattle = true;
    await g.tick(3);
    g.window.inBattle = false;
    g.window.gigaRefillActive = true;
    await g.tick(3);
    g.window.gigaRefillActive = false;
    g.window.autoQuest = true; // Auto Quests has not reported idle
    await g.tick(3);
    assert.deepEqual(g.dungeonCalls, []);
});

test('Auto Quests does the story step "Enter a dungeon" with the lowest battle dungeon, Battle Dungeons off', async () => {
    const g = dungeonGame({ story: true, modes: { mushroom: 'deep_dungeon' } }); // the server says what the mushroom is
    g.window.autoQuest = true;
    g.store.metaHints = [{ quest_id: 'q', req_key: 'dungeon', hint_text: 'Enter a dungeon (1)', req_meta_hint: 1, town_hint: { town_id: 'fenhalls' } }];
    g.api.moveHero = null;
    for (let i = 0; i < 8; i++) { g.clock.now += 2000; g.window.questTick(); g.window.dungeonTick(); await g.flush(); }
    const started = g.dungeonCalls.filter(c => c[0] === "start").map(c => c[1]);
    assert.deepEqual(started, ['beast_den'], 'the lowest battle dungeon (T6; the T2 Mushroom is a deep dungeon here)');
});

test('Battle Dungeons is saved and on the Automation tab', () => {
    const storage = {};
    const g = questGame(storage);
    assert.equal(g.window.autoDungeon, false);
    const labels = [];
    const walk = n => { if (!n) return; if (n.tagName === undefined && typeof n.textContent === 'string' && n.textContent) labels.push(n.textContent); (n.children || []).forEach(walk); };
    walk(g.window.__qm.buildAutomationTab());
    assert.ok(labels.includes('Battle Dungeons'));
    g.window.autoDungeon = true; g.window.saveProfile();
    assert.equal(questGame(storage).window.autoDungeon, true);
});

test('the map refresh does not throw when the player bar is gone (scene switching into a dungeon)', () => {
    const { avalonSource } = require('./aethric-quest-harness.cjs');
    // Seen live: "Cannot read properties of undefined (reading 'appendChild')" after a dungeon run,
    // which also skipped refreshMobBar and the populate callback.
    assert.ok(!/getElementsByClassName\('playerbar-top-left'\)\[0\]\.appendChild/.test(avalonSource));
    assert.match(avalonSource, /gigaLeftBar && \['chests', 'npcs', 'raids', 'memories'\]\.forEach/);
});

test('a dungeon scene left empty (no fight for 15 s) is unloaded and the run ends', async () => {
    const g = dungeonGame();
    await g.tick(9);
    let unloads = 0;
    g.window.gigaGauntletScene = { unload() { unloads++; g.endRun(); } };
    g.window.inBattle = false;
    await g.tick(7); // 14 s without a fight: unloaded on the 15 s mark
    assert.equal(unloads, 1);
    await g.tick(1);
    assert.match(g.toast.textContent, /^Dragon Roost (is too hard|: dungeon run over)/);
    assert.equal(g.window.gigaDungeonActive, false);
});

test('the game unload never switches back into the dungeon scene (black screen after a double unload)', () => {
    const { readFileSync, readdirSync } = require('node:fs');
    const { join } = require('node:path');
    const dir = join(__dirname, '../../main/resources/aethric/bundles');
    const common = readFileSync(join(dir, readdirSync(dir).find(f => f.startsWith('common-'))), 'utf8');
    const unload = common.match(/let rg = class extends ne \{[\s\S]*?\n\};/)[0];
    assert.match(unload, /We\.lastScene != "gauntlet" \? We\.lastScene : "world"/);
    assert.match(unload, /if \(!Jt\.session \|\| !Jt\.session\.dungeon\)/);
});

test('a dungeon whose run ended in its first fight is too hard for now: the next run takes a lower one', async () => {
    const g = dungeonGame();
    await g.tick(9);
    g.window.inBattle = true;
    g.window.gigaBattle = { battle: { uuid: 'b1' } };
    await g.tick(1);
    g.window.inBattle = false;
    g.window.gigaBattle = null;
    g.endRun();
    await g.tick(1);
    assert.match(g.toast.textContent, /too hard/);
    await g.tick(10);
    assert.deepEqual(g.dungeonCalls.filter(c => c[0] === 'start').map(c => c[1]), ['dragon_roost', 'beast_den']);
});

test('no dungeon trip right after the player moved the hero (Teleport tab, map tap)', async () => {
    const g = dungeonGame();
    g.window.gigaManualMoveAt = g.clock.now;
    await g.tick(9);
    assert.deepEqual(g.dungeonCalls, []);
});

const syncWith = quests => ({ success: true, result: { quests: [{ heading: 'Side Quests', quests: quests.map(q => ({ type: 'quest', quest: q })) }] } });
const dungeonJob = (done = 0) => ({ uuid: 'job1', type_id: 'shop', name: 'Job #1', can_complete: true,
    tasks: [{ key: 'gauntlet', label: 'Complete dungeons', progress: [done, 5] }] });

test('an open "Complete dungeons" quest task runs the lowest dungeon at tier 1 (Battle Dungeons on)', async () => {
    const g = dungeonGame();
    g.responses['POST tracker sync'] = syncWith([dungeonJob(0)]);
    await g.tick(8);
    assert.deepEqual(g.startTiers, [['mushroom', 1]], 'the T2 Mushroom, its fights at tier 1');
});

test('Auto Quests takes "Complete dungeons" tasks as an objective and runs the easy dungeon', async () => {
    const g = dungeonGame({ story: true });
    g.window.autoQuest = true;
    g.responses['POST tracker sync'] = syncWith([dungeonJob(2)]);
    for (let i = 0; i < 10; i++) { g.clock.now += 2000; g.window.questTick(); g.window.dungeonTick(); await g.flush(); }
    assert.deepEqual(g.startTiers, [['mushroom', 1]]);
});

test('with no dungeon task left, runs go back to the highest dungeon at the hero tier', async () => {
    const g = dungeonGame();
    g.responses['POST tracker sync'] = syncWith([dungeonJob(5)]);
    await g.tick(8);
    assert.deepEqual(g.startTiers, [['dragon_roost', 7]]);
});

test('an XP run of a dungeon with a Tier choice uses the hero tier, not a tier 1 left from a quest run', async () => {
    const g = dungeonGame({ available: { dragon_roost: false, beast_den: false, the_depths: true } });
    const open = g.api.enterPoi;
    g.api.enterPoi = uuid => { const r = open(uuid); if (g.window.gigaDungeon) g.window.gigaDungeon.tierValue = 1; return r; }; // saved setting from an easy run
    await g.tick(8);
    assert.deepEqual(g.startTiers, [['the_depths', 7]]);
});

test('a dungeon run left between floors ("Continue Floor 3") is continued, keeping its tier', async () => {
    // Seen live: every dungeon showed "Continue Floor 3" (available false, continue_available true).
    const g = dungeonGame({ available: { beast_den: false }, cont: { dragon_roost: true } });
    await g.tick(9);
    assert.deepEqual(g.startTiers, [['dragon_roost', 7]]);
});

test('for quest tasks a run that can be continued is not preferred over a tier 1 run', async () => {
    const g = dungeonGame({ cont: { dragon_roost: true } });
    g.responses['POST tracker sync'] = syncWith([dungeonJob(0)]);
    await g.tick(9);
    assert.deepEqual(g.startTiers, [['mushroom', 1]]);
});

test('a run another click started (Auto Continue pressing "Continue Floor 3") is followed as our run', async () => {
    // Seen live: the toast said "did not open" while the dungeon fights were going on.
    const g = dungeonGame({ cont: { dragon_roost: true }, available: { beast_den: false } });
    g.api.enterPoi = uuid => { g.dungeonCalls.push(['open', uuid]); g.window.gigaGauntletScene = {}; g.window.gigaSceneApi = null; return true; };
    await g.tick(9);
    g.window.inBattle = true; g.window.gigaBattle = { battle: { uuid: 'f1' } }; await g.tick(1);
    g.window.inBattle = false; g.window.gigaBattle = null; await g.tick(1);
    g.window.inBattle = true; g.window.gigaBattle = { battle: { uuid: 'f2' } }; await g.tick(1);
    g.window.inBattle = false; g.window.gigaBattle = null;
    g.endRun();
    await g.tick(2);
    assert.match(g.toast.textContent, /Dragon Roost: dungeon run over after 2 fights/);
});

test('a run lost in its first fight between two ticks counts as a run, not as "did not start"', async () => {
    const g = dungeonGame();
    g.api.enterPoi = uuid => {
        g.dungeonCalls.push(['open', uuid]);
        g.window.gigaDungeon = { scope: uuid, loading: false, gauntletAvailable: true, modes_available: [{}], mode: {}, user: g.window.currentUser,
            startGauntlet() { g.dungeonCalls.push(['start', uuid]); g.window.gigaDungeon = null; g.window.gigaBattle = { battle: { uuid: 'x' } }; }, closeDungeon() {} };
        return true;
    };
    await g.tick(9);
    g.window.gigaBattle = null; // the scene came and went between ticks
    await g.tick(3);
    assert.match(g.toast.textContent, /too hard/);
});

test('a run that won its fights and stopped at a floor break is not "too hard"; it is continued', async () => {
    // Seen live: tier 1 runs won 2 fights (1 s each, between two ticks) and were rested as too hard.
    const g = dungeonGame();
    g.responses['POST tracker sync'] = syncWith([dungeonJob(0)]);
    await g.tick(9);
    assert.deepEqual(g.startTiers, [['mushroom', 1]]);
    g.window.gigaNoteBattleEnd({ won: true });
    g.window.gigaNoteBattleEnd({ won: true });
    g.endRun(); // floor 1 done: the scene goes back to the map
    await g.tick(2);
    assert.doesNotMatch(g.toast.textContent, /too hard/);
    assert.match(g.toast.textContent, /2 fights won/);
    await g.tick(10);
    assert.equal(g.startTiers.filter(s => s[0] === 'mushroom').length, 2, 'the same dungeon again (next floor)');
});

test('a run whose first fight was lost is too hard', async () => {
    const g = dungeonGame();
    await g.tick(9);
    g.window.gigaNoteBattleEnd({ won: false });
    g.endRun();
    await g.tick(2);
    assert.match(g.toast.textContent, /too hard/);
});

test('with every tier-1 dungeon cooling down, a quest run does not take a fixed dungeon near the hero tier', async () => {
    // Seen live: Beast Den (fixed T6, hero T7) taken as "easiest" and lost at once, again and again.
    const g = dungeonGame({ available: { mushroom: false } });
    g.responses['POST tracker sync'] = syncWith([dungeonJob(0)]);
    await g.tick(9);
    assert.deepEqual(g.startTiers, []);
});
