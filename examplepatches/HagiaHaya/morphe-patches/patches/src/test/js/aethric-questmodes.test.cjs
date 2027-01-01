// Run with node --test patches/src/test/js/aethric-questmodes.test.cjs
const { test } = require('node:test');
const assert = require('node:assert/strict');
const h = require('./aethric-quest-harness.cjs');
const { plain, questGame, fakeTown, trackerSync } = h;

function mapBridge(water) {
    const block = h.avalonSource.match(/    const gigaNode = id =>[\s\S]*?window\.gigaSceneApi = \{[\s\S]*?\n            \};/)[0];
    const calls = [];
    const gigaSelf = {
        user: { tier: 3 },
        populations: {
            monsters: { nodes: {} }, bosses: { nodes: {} },
            npcs: { nodes: {
                n1: { entity: { uuid: 'n1', name: 'Hermit', has_new_quests: true, location: [12, 11] } },
                n2: { entity: { uuid: 'n2', name: 'Quiet', location: [1, 1] } },
                n3: { removed: true, entity: { uuid: 'n3', has_new_quests: true, location: [2, 2] } }
            } },
            adventurers: { nodes: {
                a1: { entity: { uuid: 'a1', name: 'Leoryk', tier: 4, location: [30, 20] } },
                a2: { entity: { uuid: 'a2', name: 'Mine', is_author: true, location: [3, 3] } }
            } }
        },
        forceLocation: loc => calls.push(['force', plain(loc)]),
        pathfind: opts => { calls.push(['path', plain(opts.destination)]); return true; },
        populate: cb => { calls.push(['populate']); cb && cb(); },
        enterTown: () => calls.push(['town']),
        player: { path: [] }
    };
    const T = {
        loton: { type: 'town', name: 'Loton', tier: 1, worldmap_tile: { x: 194, y: 260 } },
        far: { type: 'town', name: 'Far', tier: 9, worldmap_tile: { x: 400, y: 400 } },
        reg: { type: 'region', name: 'Reg', bounds: [] }
    };
    const j = { location: { x: 190, y: 258 } };
    const context = { window: {}, gigaSelf, T, W: { metaHints: [] }, xi: () => true, Ks: () => {}, j, vh: 10,
        se: (a, b) => Math.sqrt((a.x - b.x) ** 2 + (a.y - b.y) ** 2),
        pt: loc => water.has(loc.x + ':' + loc.y), si: () => false };
    h.runInNewContext(block, context);
    return { api: context.window.gigaSceneApi, calls, j, gigaSelf, T };
}

test('map bridge moves teleport and walk targets off water and refuses all-water spots', () => {
    const water = new Set(['10:10', '11:10', '9:10', '10:11', '10:9']);
    const { api, calls } = mapBridge(water);
    assert.equal(api.walkable({ x: 10, y: 10 }), false);
    assert.equal(api.walkable({ x: 12, y: 10 }), true);
    assert.equal(api.walkable({ x: -1, y: 4 }), false);
    const snapped = plain(api.nearestWalkable({ x: 10, y: 10 }));
    assert.equal(Math.abs(snapped.x - 10) + Math.abs(snapped.y - 10), 2, JSON.stringify(snapped));
    assert.equal(api.teleportTo({ x: 10, y: 10 }), true);
    assert.equal(api.walkTo({ x: 10, y: 10 }), true);
    assert.deepEqual(calls.map(c => c[0]), ['force', 'path']);
    assert.ok(!water.has(calls[0][1].x + ':' + calls[0][1].y));
    assert.ok(!water.has(calls[1][1].x + ':' + calls[1][1].y));
    // A spot of open sea: nothing within reach, so no teleport at all.
    const sea = new Set();
    for (let x = 0; x < 60; x++) for (let y = 0; y < 60; y++) sea.add(x + ':' + y);
    const open = mapBridge(sea);
    assert.equal(open.api.nearestWalkable({ x: 30, y: 30 }), null);
    assert.equal(open.api.teleportTo({ x: 30, y: 30 }), false);
    assert.equal(open.api.walkTo({ x: 30, y: 30 }), false);
    assert.deepEqual(open.calls, []);
});

test('map bridge lists towns and quest NPCs, refreshes with a callback and enters towns on foot', () => {
    const { api, calls, j, gigaSelf, T } = mapBridge(new Set());
    assert.deepEqual(plain(api.towns()), [
        { uuid: 'loton', name: 'Loton', tier: 1, x: 194, y: 260 },
        { uuid: 'far', name: 'Far', tier: 9, x: 400, y: 400 }
    ]);
    assert.deepEqual(plain(api.townTile('loton')), { x: 194, y: 260 });
    assert.equal(api.townTile('reg'), null);
    assert.deepEqual(plain(api.npcs()), [
        { id: 'n1', uuid: 'n1', name: 'Hermit', x: 11, y: 12, hasNew: true, hasActive: false, kind: 'npc' },
        { id: 'n2', uuid: 'n2', name: 'Quiet', x: 1, y: 1, hasNew: false, hasActive: false, kind: 'npc' },
        // Travelers (other players' Adventurer's Guild quests) always offer a quest, except your own.
        { id: 'a1', uuid: 'a1', name: 'Leoryk', x: 20, y: 30, hasNew: true, hasActive: false, kind: 'adventurer' }
    ]);
    let done = 0;
    api.refresh(() => done++);
    assert.equal(done, 1);
    calls.length = 0;
    j.location = { x: 150, y: 150 };
    assert.equal(api.enterTown('loton', true), false, 'too far to walk in');
    assert.deepEqual(calls, []);
    j.location = { x: 190, y: 258 };
    assert.equal(api.enterTown('loton', true), true);
    assert.deepEqual(calls, [['town']], 'no teleport when walking in');
    assert.equal(gigaSelf.nearestTown, T.loton);
    calls.length = 0;
    assert.equal(api.enterTown('loton'), true);
    assert.deepEqual(calls, [['force', { x: 194, y: 260 }], ['town']]);
});

test('quest bridge exposes the shopkeeper endpoint', () => {
    assert.match(h.itemSource, /endpoints:\s*\{\s*tracker:\s*Vi,\s*npc:\s*Ni,\s*storyList:\s*ji,\s*story:\s*pi,\s*map:\s*Qi,\s*towns:\s*qi,\s*codex:\s*ii,\s*shopkeeper:\s*qt,\s*guild:\s*zi\s*\}/);
});

const rowFinder = tab => label => tab.children.find(row => row.children[0] && row.children[0].children[0] &&
    row.children[0].children[0].textContent === label);

test('Quests tab holds the Auto Quests switches and they survive a profile reload', () => {
    const storage = {};
    const { window } = h.game(storage);
    assert.deepEqual([window.autoQuestTeleport, window.autoQuestBuy, window.autoQuestTour], [true, true, true]);
    const tab = window.__qm.buildQuestsTab();
    const find = rowFinder(tab);
    const labels = ['Auto Quests', 'Teleport', 'Accept New Quests', 'Buy Quest Items', 'Town Tour When Idle'];
    for (const label of labels) assert.ok(find(label), label);
    const flip = (label, value) => { const input = find(label).children[1].children[0]; input.checked = value; input.change(); };
    flip('Teleport', false);
    flip('Buy Quest Items', false);
    flip('Town Tour When Idle', false);
    flip('Accept New Quests', true);
    const { window: next } = h.game(storage);
    assert.deepEqual([next.autoQuestTeleport, next.autoQuestBuy, next.autoQuestTour, next.autoQuestAccept], [false, false, false, true]);
    const automation = rowFinder(window.__qm.buildAutomationTab());
    assert.equal(automation('Auto Quests'), undefined);
    assert.equal(automation('Accept New Quests'), undefined);
    assert.ok(h.quick.includes("['quests', 'Quests']"));
});

function killHint(regions, thing = 'rat') {
    return { req_key: 'monsters', hint_text: 'Slay', req_meta_hint: { cls_key: 'monsters',
        amount: { thing, num_acquired: 0, num_required: 3, monster_name: thing }, monster_regions: regions } };
}

function walkGame() {
    const s = questGame();
    s.window.autoQuestTeleport = false;
    s.api.walkInstant = false;
    s.setMobs([]);
    return s;
}

test('walk mode: a kill objective walks to its region, never teleports, then hunts there', async () => {
    const s = walkGame();
    s.store.metaHints = [killHint([['reg1', [10, 20]]])];
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 10, 20]]);
    s.moveHero(5, 10);
    await s.run(2);
    assert.equal(s.calls.filter(c => c[0] === 'walk').length >= 2, true, 'walks on after the path ends');
    s.moveHero(10, 19);
    await s.run(1);
    s.setMobs([{ id: 'm1', x: 12, y: 21, type_id: 'rat', needsQuest: true }]);
    await s.run(2);
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 12, 21]]);
    s.moveHero(12, 21);
    await s.run(1);
    assert.deepEqual(s.calls.filter(c => c[0] === 'engage'), [['engage', 'm1']]);
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);
});

test('walk mode: a quest mob seen on the way is fought before reaching the region', async () => {
    const s = walkGame();
    s.store.metaHints = [killHint([['reg1', [100, 100]]])];
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.moveHero(30, 30);
    s.setMobs([{ id: 'm1', x: 33, y: 31, type_id: 'rat', needsQuest: true }]);
    await s.run(1);
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 33, 31]]);
});

test('walk mode: a refused long path is walked in shorter hops', async () => {
    const s = walkGame();
    s.store.metaHints = [killHint([['reg1', [40, 80]]])];
    s.api.walkResult = loc => !(loc.x === 40 && loc.y === 80);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 40, 80], ['walk', 20, 40]]);
});

test('walk mode: a hero that stops getting closer gives up on that location', async () => {
    const s = walkGame();
    s.store.metaHints = [killHint([['reg1', [40, 80]], ['reg2', [-30, 5]]])];
    s.window.questTick(); await s.flush();
    await s.run(14);
    assert.equal(s.calls.some(c => c[0] === 'walk' && c[1] === -30), false, 'still trying before the stall time');
    await s.run(6);
    assert.ok(s.calls.some(c => c[0] === 'walk' && c[1] === -30 && c[2] === 5), JSON.stringify(s.calls.filter(c => c[0] === 'walk')));
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);
});

test('walk mode: a talk objective walks to the town gate and enters on foot', async () => {
    const s = walkGame();
    s.store.metaHints = [{ req_key: 'meet_npc', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'bob' } }];
    s.store.questgivers = { bob: { uuid: 'bob' } };
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 194, 260]]);
    assert.equal(s.calls.filter(c => c[0] === 'enterTown').length, 0);
    s.moveHero(193, 259);
    await s.run(1);
    assert.deepEqual(s.calls.filter(c => c[0] === 'enterTown'), [['enterTown', 'loton', true]]);
    fakeTown(s.window, s.calls);
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'open' && c[1] === 'bob'));
});

test('walk mode: a far patrol point is walked to instead of jumped', async () => {
    const s = walkGame();
    s.store.metaHints = [killHint([['reg1', [3, 3]]])];
    s.api.regionBounds = uuid => (uuid === 'reg1' ? [{ left: 0, right: 12, top: 0, bottom: 12 }, { left: 100, right: 112, top: 0, bottom: 12 }] : []);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.moveHero(3, 3);
    await s.run(2);
    s.moveHero(6, 6);
    await s.run(4);
    assert.ok(s.calls.some(c => c[0] === 'walk' && c[1] === 106 && c[2] === 6), JSON.stringify(s.calls.filter(c => c[0] === 'walk')));
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);
});

test('walk mode: after a fight on the way the walk to the region carries on', async () => {
    const s = walkGame();
    s.store.metaHints = [killHint([['reg1', [100, 100]]])];
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.moveHero(40, 40);
    s.window.inBattle = true;
    for (let i = 0; i < 20; i++) { s.clock.now += 1000; s.window.questTick(); }
    s.window.inBattle = false;
    const before = s.calls.filter(c => c[0] === 'walk').length;
    await s.run(3);
    assert.ok(s.calls.filter(c => c[0] === 'walk').length > before, 'walks again after the fight');
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 100, 100]]);
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);
});

test('NPC quest actions accept takeable quests and turn in finished ones', () => {
    const { window } = h.game();
    const act = window.__qm.npcQuestActions;
    const out = act([
        { uuid: 'new', can_take: true, tier: 2 },
        { uuid: 'high', can_take: true, tier: 20 },
        { uuid: 'done', accepted: true, tasks: [{ progress: [3, 3] }, { progress: [1, 1] }] },
        { uuid: 'half', accepted: true, tasks: [{ progress: [1, 3] }] },
        { uuid: 'old', completed: true, can_take: true },
        { uuid: 'taken', accepted: true, can_take: true, tasks: [] }
    ], 10);
    assert.deepEqual(plain(out.map(a => [a.action, a.quest.uuid])), [['accept', 'new'], ['complete', 'done']]);
    assert.deepEqual(plain(act(null, 10)), []);
});

function npcGame() {
    const s = questGame();
    s.window.autoQuestAccept = true;
    s.window.autoQuestTour = false;
    s.responses['GET npc'] = { success: true, result: [{ uuid: 'q1', can_take: true, tier: 1 }] };
    return s;
}

test('a world-map NPC with a quest mark nearby is visited and its quest accepted', async () => {
    const s = npcGame();
    s.setNpcs([{ id: 'n1', uuid: 'n1', name: 'Hermit', x: 5, y: 5, hasNew: true, hasActive: false },
        { id: 'n2', uuid: 'n2', name: 'Plain', x: 1, y: 1, hasNew: false, hasActive: false }]);
    s.window.questTick(); await s.flush();
    s.window.questTick(); await s.flush();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 5, 5]]);
    await s.run(2);
    assert.ok(s.calls.some(c => c[0] === 'refresh'));
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'get' && c[1] === 'npc')), [['get', 'npc', { npc_uuid: 'n1' }]]);
    await s.run(2);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' && c[1] === 'npc')),
        [['post', 'npc', { npc_uuid: 'n1', action: 'accept', quest_uuid: 'q1' }]]);
    await s.run(5);
    assert.equal(s.calls.filter(c => c[0] === 'get' && c[1] === 'npc').length, 1, 'visited once');
});

test('walk mode walks to a nearby quest NPC; far NPCs are left alone; Accept off still visits map NPCs', async () => {
    const s = npcGame();
    s.window.autoQuestTeleport = false;
    s.api.walkInstant = false;
    s.setNpcs([{ id: 'n1', uuid: 'n1', x: 6, y: 8, hasNew: true }]);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 6, 8]]);
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);

    const far = npcGame();
    far.setNpcs([{ id: 'n9', uuid: 'n9', x: 60, y: 60, hasNew: true }]);
    await far.run(4);
    assert.equal(far.calls.filter(c => c[0] === 'tp' || c[0] === 'walk').length, 0);

    const off = npcGame();
    off.window.autoQuestAccept = false;
    off.setNpcs([{ id: 'n1', uuid: 'n1', x: 5, y: 5, hasNew: true }]);
    await off.run(4);
    assert.deepEqual(off.calls.filter(c => c[0] === 'tp'), [['tp', 5, 5]], 'map NPCs are visited even with Accept New Quests off');
});

test('NPCs met on the way to a town are taken, then the walk to the town goes on', async () => {
    const s = npcGame();
    s.window.autoQuestAccept = false;
    s.window.autoQuestTeleport = false;
    s.api.walkInstant = false;
    s.store.metaHints = [{ req_key: 'meet_npc', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'bob' } }];
    s.store.questgivers = { bob: { uuid: 'bob' } };
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 194, 260]]);
    s.moveHero(60, 80);
    await s.run(5);
    assert.ok(s.calls.some(c => c[0] === 'scan'), 'the surroundings are asked for while walking to the town');
    s.setNpcs([{ id: 'w1', uuid: 'w1', name: 'Wanderer', x: 62, y: 85, hasNew: true }]);
    await s.run(1);
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 62, 85]]);
    s.moveHero(62, 85);
    await s.run(3);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' && c[1] === 'npc')),
        [['post', 'npc', { npc_uuid: 'w1', action: 'accept', quest_uuid: 'q1' }]]);
    s.setNpcs([]);
    await s.run(3);
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 194, 260]]);
});

test('a map NPC job still waiting does not keep the hero in a town', async () => {
    const s = npcGame();
    s.window.autoQuestAccept = false;
    s.responses['GET npc'] = () => new Promise(() => {});
    s.setNpcs([{ id: 'n1', uuid: 'n1', x: 3, y: 0, hasNew: true }]);
    await s.run(4);
    s.setNpcs([]);
    fakeTown(s.window, s.calls, 'loton', [], []);
    await s.run(3);
    assert.ok(s.calls.some(c => c[0] === 'leave'));
});

test('a town NPC with a finished quest gets it turned in', async () => {
    const s = npcGame();
    s.responses['GET npc'] = { success: true, result: [{ uuid: 'q7', accepted: true, tasks: [{ progress: [5, 5] }] }] };
    s.window.questTick(); await s.flush();
    fakeTown(s.window, s.calls, 'loton', [{ uuid: 'npc1', has_active_quests: true }]);
    await s.run(3);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' && c[1] === 'npc')),
        [['post', 'npc', { npc_uuid: 'npc1', action: 'complete', quest_uuid: 'q7' }]]);
});

const crystalQuest = (done = 0, total = 2) => ({ uuid: 'q1', type_id: 'story', name: 'Fallen Hero', can_complete: true,
    tasks: [{ key: 'items', subject_id: 'crystal-id', label: 'Zdobądź przedmiot: Zielony Kryształ', progress: [done, total] }] });

function codexPages(pages) {
    return params => {
        const list = (pages[params.category] || [])[params.page - 1];
        return { success: true, result: list || [], has_next: !!(pages[params.category] || [])[params.page] };
    };
}

test('item task names and item objectives come from tracked tasks and story hints', () => {
    const { window } = h.game();
    const q = window.__qm;
    assert.equal(q.itemTaskName('Zdobądź przedmiot: Zielony Kryształ'), 'Zielony Kryształ');
    assert.equal(q.itemTaskName('Silver'), 'Silver');
    const tracked = [{ uuid: 'q1', name: 'Q', allComplete: false, tasks: [
        { key: 'items', subjectId: 'crystal-id', label: 'Zdobądź przedmiot: Zielony Kryształ', done: 0, total: 2 },
        { key: 'items', subjectId: 'silver', label: 'Zdobądź przedmiot: Srebro', done: 1, total: 1 }] }];
    const hints = [{ req_key: 'items', hint_text: 'Bring Ore', town_hint: { town_id: 'loton' },
        req_meta_hint: { cls_key: 'items', item_sprite: 'img/materials/ore.png', amount: { thing: 'ore', num_acquired: 1, num_required: 4 } } }];
    assert.deepEqual(plain(q.parseItemObjectives(hints, tracked).map(o => [o.kind, o.key, o.itemId, o.name, o.remaining])), [
        ['item', 'story:item:ore', 'ore', 'Bring Ore', 3],
        ['item', 'tracked:item:q1:crystal-id:0', 'crystal-id', 'Zielony Kryształ', 2]
    ]);
});

test('an item quest hunts the monsters whose codex drops list the item, in their regions', async () => {
    const s = questGame();
    s.window.autoQuestBuy = false;
    s.window.autoQuestTour = false;
    s.responses['POST tracker sync'] = trackerSync([crystalQuest()]);
    s.responses['GET codex'] = codexPages({
        monster: [[{ uuid: 'rat', name: 'Rat', drops: [{ name: 'Tail' }], seeds_on: 'Region One' }],
            [{ uuid: 'golem', name: 'Golem', drops: [{ name: 'Zielony Kryształ', sprite: 'img/materials/green.png' }], seeds_on: 'Region Two' }]],
        boss: [[]]
    });
    s.setMobs([{ id: 'r', x: 51, y: 60, type_id: 'rat', needsQuest: false }, { id: 'g', x: 52, y: 61, type_id: 'golem', needsQuest: false }]);
    await s.run(8);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'get' && c[1] === 'codex').map(c => [c[2].category, c[2].page])),
        [['monster', 1], ['monster', 2], ['boss', 1]]);
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp')[0], ['tp', 50, 60]);
    await s.run(3);
    assert.deepEqual(s.calls.filter(c => c[0] === 'engage'), [['engage', 'g']]);
    assert.ok(s.storage.gigaQuestDrops, 'the drop index is kept');
});

test('an item nobody drops rests without asking the codex again and again', async () => {
    const s = questGame();
    s.window.autoQuestBuy = false;
    s.window.autoQuestTour = false;
    s.responses['POST tracker sync'] = trackerSync([crystalQuest()]);
    s.responses['GET codex'] = codexPages({ monster: [[{ uuid: 'rat', drops: [{ name: 'Tail' }] }]], boss: [[]] });
    await s.run(10);
    const asked = s.calls.filter(c => c[0] === 'get' && c[1] === 'codex').length;
    assert.equal(asked, 2);
    await s.run(40);
    assert.equal(s.calls.filter(c => c[0] === 'get' && c[1] === 'codex').length, asked);
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);
});

test('when idle the hero tours the nearest unlocked town, reads its shops and leaves', async () => {
    const s = questGame();
    s.towns.near = { uuid: 'near', name: 'Near', tier: 1, x: 5, y: 5 };
    s.towns.high = { uuid: 'high', name: 'High', tier: 20, x: 1, y: 1 };
    s.responses['GET shopkeeper'] = params => ({ success: true, result: { uuid: params.uuid, inventory: [
        { id: 77, uuid: 'u77', name: 'Zielony Kryształ', icon: 'img/materials/green.png', price: 50, quantity: 9 }] } });
    await s.run(2);
    assert.deepEqual(s.calls.filter(c => c[0] === 'enterTown'), [['enterTown', 'near', false]]);
    fakeTown(s.window, s.calls, 'near', [], [{ uuid: 'near:market', name: 'Market', type: 0 }, { uuid: 'near:temple', name: 'Temple', type: 21 },
        { uuid: 'b1', name: 'Bazaar', shop_type: 10, type: 'building' }]);
    await s.run(4);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'get' && c[1] === 'shopkeeper').map(c => c[2].uuid)), ['near:market', 'b1']);
    assert.ok(s.calls.some(c => c[0] === 'leave'));
    const catalog = JSON.parse(s.storage.gigaQuestShops);
    assert.equal(catalog.shops['near:market'].town, 'near');
    await s.run(3);
    assert.deepEqual(s.calls.filter(c => c[0] === 'enterTown').map(c => c[1]), ['near', 'loton']);
    assert.equal(s.calls.some(c => c[0] === 'enterTown' && c[1] === 'high'), false);
});

function shopCatalog(type, item) {
    return JSON.stringify({ shops: { 'loton:shop': { town: 'loton', name: 'Shop', type, at: 10000, items: [item] } } });
}

test('a quest item a known shop sells is bought there, only the missing count', async () => {
    const item = { id: 77, uuid: 'u77', name: 'Zielony Kryształ', icon: 'img/materials/green.png', price: 50, quantity: 9 };
    const s = questGame({ gigaQuestShops: shopCatalog(40, item) });
    s.responses['POST tracker sync'] = trackerSync([crystalQuest(0, 2)]);
    s.responses['GET shopkeeper'] = { success: true, result: { uuid: 'loton:shop', inventory: [item] } };
    await s.run(2);
    assert.deepEqual(s.calls.filter(c => c[0] === 'enterTown'), [['enterTown', 'loton', false]]);
    fakeTown(s.window, s.calls, 'loton', [], [{ uuid: 'loton:shop', name: 'Shop', type: 40 }]);
    await s.run(4);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' && c[1] === 'shopkeeper').map(c => c[2])),
        [{ item_id: 77, action: 'buy', quantity: 2, uuid: 'loton:shop' }]);
    assert.ok(s.calls.some(c => c[0] === 'leave'));
});

test('a Bazaar sells one per request, by uuid', () => {
    const { window } = h.game();
    const buy = window.__qm.shopBuyRequest;
    assert.deepEqual(plain(buy(10, { id: 1, uuid: 'u1' }, 2, 'bz')), [{ item_id: 'u1', action: 'buy', uuid: 'bz' }, { item_id: 'u1', action: 'buy', uuid: 'bz' }]);
    assert.deepEqual(plain(buy(0, { id: 1, uuid: 'u1' }, 3, 'sh')), [{ item_id: 1, action: 'buy', quantity: 3, uuid: 'sh' }]);
    assert.deepEqual(plain(buy(6, { id: 1 }, 3, 'al')), []);
    assert.deepEqual(plain(buy(0, { id: 1 }, 0, 'sh')), []);
});

test('an offer the hero cannot afford falls through to hunting the drop', async () => {
    const item = { id: 77, name: 'Zielony Kryształ', price: 5000, quantity: 9 };
    const s = questGame({ gigaQuestShops: shopCatalog(0, item) });
    s.window.currentUser.gold = 10;
    s.responses['POST tracker sync'] = trackerSync([crystalQuest()]);
    s.responses['GET codex'] = codexPages({ monster: [[{ uuid: 'golem', drops: [{ name: 'Zielony Kryształ' }], seeds_on: 'Region Two' }]], boss: [[]] });
    await s.run(6);
    assert.equal(s.calls.filter(c => c[0] === 'enterTown').length, 0);
    assert.ok(s.calls.some(c => c[0] === 'tp' && c[1] === 50 && c[2] === 60));
});

test('switching Auto Quests off while a shop answer is on its way buys nothing', async () => {
    const item = { id: 77, name: 'Zielony Kryształ', price: 50, quantity: 9 };
    const s = questGame({ gigaQuestShops: shopCatalog(0, item) });
    s.responses['POST tracker sync'] = trackerSync([crystalQuest()]);
    let answer;
    s.responses['GET shopkeeper'] = new Promise(resolve => { answer = resolve; });
    await s.run(2);
    fakeTown(s.window, s.calls, 'loton', [], [{ uuid: 'loton:shop', name: 'Shop', type: 0 }]);
    await s.run(2);
    assert.equal(s.calls.filter(c => c[0] === 'get' && c[1] === 'shopkeeper').length, 1);
    s.window.autoQuest = false;
    s.window.syncQuests();
    answer({ success: true, result: { uuid: 'loton:shop', inventory: [item] } });
    await s.flush();
    s.window.autoQuest = true;
    s.window.syncQuests();
    s.window.gigaTown = null;
    await s.flush();
    assert.equal(s.calls.filter(c => c[0] === 'post' && c[1] === 'shopkeeper').length, 0);
});

// ---- Review fixes -------------------------------------------------------------------------

test('review: a buy visit whose shop cannot be read is not repeated', async () => {
    const item = { id: 77, name: 'Zielony Kryształ', price: 50, quantity: 9 };
    for (const shops of [[{ uuid: 'loton:shop', name: 'Shop', type: 0 }], []]) {
        const s = questGame({ gigaQuestShops: shopCatalog(0, item) });
        s.window.autoQuestTour = false;
        s.responses['POST tracker sync'] = trackerSync([crystalQuest()]);
        s.responses['GET shopkeeper'] = () => Promise.reject(new Error('500'));
        s.responses['GET codex'] = codexPages({ monster: [[]], boss: [[]] });
        const enter = s.api.enterTown;
        s.api.enterTown = function (u, w) { const r = enter.call(this, u, w); fakeTown(s.window, s.calls, 'loton', [], shops); return r; };
        await s.run(120);
        assert.equal(s.calls.filter(c => c[0] === 'enterTown').length, 1, 'one visit for ' + shops.length + ' shops');
        if (!shops.length) assert.equal(JSON.parse(s.storage.gigaQuestShops).shops['loton:shop'], undefined, 'a vanished shop is forgotten');
    }
});

test('review: an item hunt does not fight monsters that do not drop the item', async () => {
    const s = questGame();
    s.window.autoQuestBuy = false;
    s.window.autoQuestTour = false;
    s.responses['POST tracker sync'] = trackerSync([crystalQuest()]);
    s.responses['GET codex'] = codexPages({ monster: [[{ uuid: 'golem', drops: [{ name: 'Zielony Kryształ' }], seeds_on: 'Region Two' }]], boss: [[]] });
    s.setMobs([{ id: 'r', x: 51, y: 60, type_id: 'rat', needsQuest: false }]);
    await s.run(12);
    assert.deepEqual(s.calls.filter(c => c[0] === 'engage'), []);
});

test('review: walk mode gives up on a location even with unreachable mobs around', async () => {
    const s = walkGame();
    s.window.autoQuestTour = false;
    s.store.metaHints = [killHint([['reg2', [50, 60]], ['reg1', [-40, 0]]], 'wolf')];
    s.setMobs([{ id: 'a', x: 5, y: 0, type_id: 'wolf' }, { id: 'b', x: 0, y: 5, type_id: 'wolf' }, { id: 'c', x: 5, y: 5, type_id: 'wolf' }]);
    await s.run(240);
    // Every place is given up on in turn and the objective rests (no endless chase).
    assert.match(s.toast.textContent, /retry/i);
});

test('review: walk mode arrives at a region whose target point is water', async () => {
    const s = walkGame();
    s.window.autoQuestTour = false;
    s.api.nearestWalkable = loc => (Math.abs(loc.x - 50) <= 4 && Math.abs(loc.y - 60) <= 4 ? { x: 55, y: 60 } : { x: loc.x, y: loc.y });
    s.api.walkTo = loc => {
        s.calls.push(['walk', loc.x, loc.y]);
        const to = s.api.nearestWalkable(loc);
        const here = s.hero();
        if (here.x === to.x && here.y === to.y) return false;
        s.moveHero(to.x, to.y);
        return true;
    };
    s.api.regionBounds = uuid => (uuid === 'reg2' ? [{ left: 40, right: 64, top: 50, bottom: 70 }] : []);
    s.store.metaHints = [killHint([['reg2', [50, 60]]], 'wolf')];
    await s.run(10);
    assert.ok(s.calls.some(c => c[0] === 'scan'), 'looked around on arrival');
    assert.ok(s.calls.filter(c => c[0] === 'walk').some(c => c[1] !== 50 || c[2] !== 60), 'patrols the region');
});

test('review: one failed codex page is retried instead of caching an empty drop list', async () => {
    const s = questGame();
    s.window.autoQuestBuy = false;
    s.window.autoQuestTour = false;
    s.responses['POST tracker sync'] = trackerSync([crystalQuest()]);
    let fails = 1;
    const pages = codexPages({ monster: [[{ uuid: 'golem', drops: [{ name: 'Zielony Kryształ' }], seeds_on: 'Region Two' }]], boss: [[]] });
    s.responses['GET codex'] = p => (fails-- > 0 ? Promise.reject(new Error('net')) : pages(p));
    await s.run(30);
    assert.ok(s.calls.some(c => c[0] === 'tp' && c[1] === 50 && c[2] === 60), 'hunts after the retry');
});

test('review: turning Accept New Quests off drops a waiting NPC job so towns are left', async () => {
    const s = questGame();
    s.window.autoQuestAccept = true;
    s.responses['GET npc'] = () => new Promise(() => {});
    s.setNpcs([{ id: 'n1', uuid: 'n1', name: 'Bob', x: 3, y: 0, hasNew: true }]);
    await s.run(4);
    s.window.autoQuestAccept = false;
    s.setNpcs([]);
    await s.run(3);
    fakeTown(s.window, s.calls, 'loton', [], []);
    await s.run(5);
    assert.ok(s.calls.some(c => c[0] === 'leave'));
});

test('review: an NPC detour on the way does not count as a stalled walk', async () => {
    const s = walkGame();
    s.window.autoQuestAccept = true;
    s.window.autoQuestTour = false;
    s.store.metaHints = [killHint([['reg1', [100, 100]], ['reg2', [-40, 0]]])];
    s.responses['GET npc'] = () => new Promise(() => {});
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.moveHero(20, 20);
    await s.run(2);
    s.setNpcs([{ id: 'n1', uuid: 'n1', x: 10, y: 10, hasNew: true }]); // behind the hero
    await s.run(1);
    s.moveHero(10, 10);
    await s.run(20); // the NPC never answers: its job times out after 15 s
    s.setNpcs([]);
    await s.run(3);
    assert.equal(s.calls.some(c => c[0] === 'walk' && c[1] === -40), false, 'did not give up on the first location');
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 100, 100]]);
});

// ---- Travelers (Adventurer's Guild quests of other players) ----------------------------------

const guildQuest = { uuid: 'gq1', tasks: [{ key: 'monsters', label: 'Pokonaj wrogów: Maruder Lizarr', progress: [0, 10] }], reward_gold: 4000 };

test('a traveler on the map is visited and its guild quest accepted (like tapping Akceptuj)', async () => {
    const s = questGame();
    s.window.autoQuestTour = false;
    s.responses['GET guild'] = { success: true, result: [guildQuest] };
    s.setNpcs([{ id: 'a1', uuid: 'a1', name: 'Leoryk', x: 50, y: 30, hasNew: true, hasActive: false, kind: 'adventurer' }]);
    await s.run(2);
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 50, 30]], 'a traveler 58 tiles away is still visited');
    await s.run(3);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'get' && c[1] === 'guild')), [['get', 'guild', { quest_uuid: 'a1' }]]);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' && c[1] === 'guild')),
        [['post', 'guild', { quest_uuid: 'gq1', action: 'accept' }]]);
    assert.equal(s.calls.filter(c => c[1] === 'npc').length, 0, 'not the NPC request');
});

test('a traveler whose quest is done gets it turned in; one already accepted is left alone', async () => {
    const s = questGame();
    s.window.autoQuestTour = false;
    s.responses['GET guild'] = { success: true, result: [
        { uuid: 'done', accepted: true, tasks: [{ progress: [10, 10] }] },
        { uuid: 'busy', accepted: true, tasks: [{ progress: [3, 10] }] }] };
    s.setNpcs([{ id: 'a1', uuid: 'a1', x: 3, y: 0, hasNew: true, kind: 'adventurer' }]);
    await s.run(6);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' && c[1] === 'guild')),
        [['post', 'guild', { quest_uuid: 'done', action: 'complete' }]]);
});

test('travelers in a town are visited with Accept New Quests on', async () => {
    const s = questGame();
    s.window.autoQuestAccept = true;
    s.responses['GET guild'] = { success: true, result: [guildQuest] };
    s.window.questTick(); await s.flush();
    const npcs = [];
    npcs.adventurers = [{ uuid: 'a7', name: 'Leoryk' }];
    fakeTown(s.window, s.calls, 'loton', npcs, []);
    await s.run(4);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' && c[1] === 'guild')),
        [['post', 'guild', { quest_uuid: 'gq1', action: 'accept' }]]);
});

// ---- Adventurer's Guild halls (shop type 29, level = board tier) ------------------------------

test('town bridge lists shop levels (the guild board tier)', () => {
    const block = h.avalonSource.match(/            window\.gigaTownApi = \{[\s\S]*?\n            \};/)[0];
    const gigaTownSelf = { town: { uuid: 'suddun', shops: { g: { uuid: 'suddun:suddun_adventure_guild', name: 'Guild', type: 29, level: 5 } } },
        townState: { buildings: [{ uuid: 'b1', name: 'Shop', shop_type: 0, type: 'building', level: 2 }] } };
    const context = { window: {}, gigaTownSelf, Kt: () => {} };
    h.runInNewContext(block, context);
    assert.deepEqual(plain(context.window.gigaTownApi.shops()), [
        { uuid: 'b1', name: 'Shop', shop_type: 0, type: 'building', level: 2 },
        { uuid: 'suddun:suddun_adventure_guild', name: 'Guild', type: 29, level: 5 }
    ]);
});

const guildBoard = { success: true, result: [
    { uuid: 'dungeon', accepted: false, completed: false, can_take: true, tier: 5, tasks: [{ key: 'gauntlet', progress: [0, 5] }] },
    { uuid: 'mine', accepted: true, completed: false, can_take: true, tier: 5, tasks: [{ key: 'monsters', progress: [0, 1] }] },
    { uuid: 'wyvern', accepted: false, completed: false, can_take: true, tier: 5, tasks: [{ key: 'monsters', progress: [0, 5] }, { key: 'monsters', progress: [0, 5] }] },
    { uuid: 'done', accepted: true, completed: false, can_take: true, tier: 5, tasks: [{ key: 'monsters', progress: [3, 3] }] },
    { uuid: 'fish', accepted: false, completed: false, can_take: true, tier: 5, tasks: [{ key: 'fishing', progress: [0, 10] }] }
] };

test('a town Adventurer\'s Guild board: takes the quests Auto Quests can do and turns in finished ones', async () => {
    const s = questGame();
    s.window.autoQuestAccept = true;
    s.window.autoQuestBuy = false;
    s.responses['GET guild'] = guildBoard;
    s.window.questTick(); await s.flush();
    fakeTown(s.window, s.calls, 'suddun', [], [{ uuid: 'suddun:suddun_adventure_guild', name: 'Gildia', type: 29, level: 5 },
        { uuid: 'suddun:market', name: 'Sklep', type: 0 }]);
    await s.run(6);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'get' && c[1] === 'guild')), [['get', 'guild', { tier: '5' }]]);
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' && c[1] === 'guild')), [
        ['post', 'guild', { tier: '5', action: 'accept', quest_uuid: 'wyvern' }],
        ['post', 'guild', { tier: '5', action: 'complete', quest_uuid: 'done' }]
    ]);
    assert.ok(s.calls.some(c => c[0] === 'leave'));
});

test('guild boards are left alone with Accept New Quests off', async () => {
    const s = questGame();
    s.window.autoQuestAccept = false;
    s.window.autoQuestBuy = false;
    s.responses['GET guild'] = guildBoard;
    s.window.questTick(); await s.flush();
    fakeTown(s.window, s.calls, 'suddun', [], [{ uuid: 'suddun:suddun_adventure_guild', name: 'Gildia', type: 29, level: 5 }]);
    await s.run(4);
    assert.equal(s.calls.filter(c => c[1] === 'guild').length, 0);
});

test('travelers offering a quest Auto Quests cannot do are not taken', async () => {
    const s = questGame();
    s.window.autoQuestTour = false;
    s.responses['GET guild'] = { success: true, result: [{ uuid: 'fishq', tasks: [{ key: 'fishing', progress: [0, 10] }] }] };
    s.setNpcs([{ id: 'a1', uuid: 'a1', x: 3, y: 0, hasNew: true, kind: 'adventurer' }]);
    await s.run(6);
    assert.ok(s.calls.some(c => c[0] === 'get' && c[1] === 'guild'));
    assert.equal(s.calls.filter(c => c[0] === 'post' && c[1] === 'guild').length, 0);
});
