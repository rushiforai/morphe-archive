// Run with node --test patches/src/test/js/aethric-autoquest.test.cjs
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const { join } = require('node:path');
const { runInNewContext } = require('node:vm');

const read = file => readFileSync(join(__dirname, '../../main/resources/aethric', file), 'utf8');
const { readdirSync } = require('node:fs');
const chunk = p => read('bundles/' + readdirSync(join(__dirname, '../../main/resources/aethric/bundles')).find(f => f.startsWith(p + '-') && f.endsWith('.js')));
const quick = read('giga-quickhacks.js');
const itemSource = chunk('itemids');
const avalonSource = chunk('avalon');
const commonSource = chunk('common');
const itemGlobals = itemSource.split('//GIGA: END OF GLOBALS')[0];
const globals = read('../../kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt')
    .split('GIGA_GLOBALS_JS = """')[1].split('"""')[0];
const plain = value => JSON.parse(JSON.stringify(value));

function element() {
    const el = {
        children: [], style: {}, textContent: '', className: '', id: '',
        classList: {
            add() {}, remove() {},
            toggle() {}, contains() { return false; }
        },
        appendChild(child) { this.children.push(child); return child; },
        replaceChildren() { this.children = []; },
        addEventListener(event, fn) { this[event] = fn; },
        getAttribute(name) { return this[name]; },
        setAttribute(name, value) { this[name] = value; },
        getClientRects() { return [1]; }
    };
    return el;
}

// Run the shipped settings and Quick Hacks script with a fake clock and DOM.
function game(storage = {}) {
    const toast = element();
    const bar = element();
    const timers = [];
    let nextTimer = 1;
    const document = {
        readyState: 'loading',
        head: element(),
        body: element(),
        addEventListener() {},
        createElement: element,
        createEvent: () => ({ initEvent() {} }),
        getElementsByClassName: () => [],
        getElementById: id => ({ 'giga-qh-toast': toast, 'giga-right-bar': bar, 'giga-quickhacks-style': true })[id] || null,
        querySelector: () => null,
        querySelectorAll: () => []
    };
    const window = {};
    const clock = { now: 10000 };
    const context = {
        window, document, console: { log() {}, warn: console.warn },
        Date: { now: () => clock.now },
        localStorage: { setItem(k, v) { storage[k] = v; }, getItem: k => storage[k] },
        setTimeout(fn, ms) { timers.push({ id: nextTimer, fn, ms, cleared: false }); return nextTimer++; },
        clearTimeout(id) { const t = timers.find(x => x.id === id); if (t) t.cleared = true; },
        clearInterval() {}, setInterval() { return 0; }
    };
    const exposed = quick.replace('if (document.readyState ===',
        'window.syncQuests = syncAutoQuests; window.questTick = autoQuestTick; window.automationTab = buildAutomationTab; ' +
        'window.aqFns = { doStartBattle: doStartBattle, performGather: performGather, performAutoFish: performAutoFish, performWalk: performWalk }; ' +
        'window.__aq = { parseStoryObjectives: parseStoryObjectives, trackerQuestList: trackerQuestList, ' +
        'parseTrackedQuests: parseTrackedQuests, questMonitorRegions: questMonitorRegions, ' +
        'parseTrackedObjectives: parseTrackedObjectives, parseAcceptObjectives: parseAcceptObjectives, ' +
        'chooseQuestObjective: chooseQuestObjective, chooseQuestMob: chooseQuestMob, ' +
        'npcQuestsToAccept: npcQuestsToAccept, findConversationButton: findConversationButton, ' +
        'questPatrolPoints: questPatrolPoints }; if (document.readyState ===');
    runInNewContext(globals, context);
    runInNewContext(exposed, context);
    runInNewContext(itemGlobals, context);
    return { window, document, toast, bar, clock, timers, context, storage };
}

test('Auto Quests toggles default off and survive a profile reload', () => {
    const storage = {};
    const { window } = game(storage);
    assert.equal(window.autoQuest, false);
    assert.equal(window.autoQuestAccept, false);
    window.autoQuest = true;
    window.autoQuestAccept = true;
    window.saveProfile();
    const { window: next } = game(storage);
    assert.deepEqual([next.autoQuest, next.autoQuestAccept], [true, true]);
});

test('Auto Quests switches moved from the Automation tab to the Quests tab', () => {
    const { window } = game();
    const tab = window.automationTab();
    const find = label => tab.children.find(row => row.children[0] && row.children[0].children[0] &&
        row.children[0].children[0].textContent === label);
    assert.equal(find('Auto Quests'), undefined);
    assert.equal(find('Accept New Quests'), undefined);
});

test('itemids quest bridge exposes stores, endpoints and response-body helpers', async () => {
    const block = itemSource.match(/window\.gigaQuestBridge = \{[\s\S]*?\n\};/);
    assert.ok(block, 'gigaQuestBridge block');
    const Re = { questgivers: {}, hints: [], metaHints: [] };
    const plain = value => JSON.parse(JSON.stringify(value));
    const Vr = {};
    const V = (url, params) => Promise.resolve({ data: { success: true, url, params,
        result: url === 'story' ? [{ uuid: 'giver1' }] : [], hints: ['h'], hints_meta: ['m'] } });
    const x = (url, params) => Promise.resolve({ data: { success: true, url, params } });
    const context = { window: {}, Re, Vr, il: uuid => uuid, Vi: 'tracker', Ni: 'npc', ji: 'storyList',
        pi: 'story', Qi: 'map', qi: 'towns', ii: 'codex', qt: 'shopkeeper', zi: 'guild', V, x };
    runInNewContext(block[0], context);
    const bridge = context.window.gigaQuestBridge;
    assert.equal(bridge.storyStore, Re);
    assert.equal(bridge.gameContext, Vr);
    assert.deepEqual(plain(bridge.endpoints), { tracker: 'tracker', npc: 'npc', storyList: 'storyList',
        story: 'story', map: 'map', towns: 'towns', codex: 'codex', shopkeeper: 'shopkeeper', guild: 'guild' });
    const got = await bridge.get('u', { a: 1 });
    assert.equal(got.url, 'u');
    assert.equal(got.params.a, 1);
    const posted = await bridge.post('p', { action: 'sync' });
    assert.equal(posted.url, 'p');
    assert.equal(posted.params.action, 'sync');
    const story = await bridge.refreshStory();
    assert.equal(story.success, true);
    assert.equal(Re.questgivers.giver1.uuid, 'giver1');
    assert.deepEqual(plain(Re.hints), ['h']);
    assert.deepEqual(plain(Re.metaHints), ['m']);
});

test('map bridge lists live quest mobs, enters towns and resolves region centers', () => {
    const bridge = avalonSource.match(/    const gigaNode = id =>[\s\S]*?window\.gigaSceneApi = \{[\s\S]*?\n            \};/)[0];
    const plain = value => JSON.parse(JSON.stringify(value));
    const calls = [];
    const gigaSelf = {
        populations: {
            monsters: { nodes: {
                m1: { entity: { battlespec: 'monster', type_id: 'rat', is_quest: true, location: [5, 7], name: 'Rat' }, needsQuestKill: () => true },
                m2: { removed: true, entity: { battlespec: 'monster' } },
                m3: { entity: { location: [1, 1] } }
            } },
            bosses: { nodes: {
                b1: { entity: { battlespec: 'boss', type_id: 'ogre', location: [2, 3], name: 'Ogre' }, needsQuestKill: () => false, location: { x: 9, y: 9 } }
            } }
        },
        forceLocation: loc => calls.push(['force', plain(loc)]),
        pathfind: opts => { calls.push(['path', plain(opts)]); return opts.destination.x !== 99; },
        populate: cb => { calls.push(['populate']); cb && cb(); },
        player: { path: [] },
        enterTown: () => calls.push(['town']),
        nearestTown: null
    };
    const T = {
        loton: { type: 'town', name: 'Loton', worldmap_tile: { x: 194, y: 260 } },
        reg: { type: 'region', uuid: 'reg', name: 'Great Athantia', tier: 4, bounds: [{ left: 10, right: 20, top: 30, bottom: 40 }] },
        desert: { type: 'region', uuid: 'desert', name: 'Suddun Desert', tier: 5, bounds: [{ left: 0, right: 2, top: 0, bottom: 2 }] },
        high: { type: 'region', uuid: 'high', name: 'Olympia', tier: 9, bounds: [{ left: 0, right: 2, top: 0, bottom: 2 }] },
        nobounds: { type: 'region', uuid: 'nobounds', name: 'Dungeons' }
    };
    gigaSelf.user = { tier: 6 };
    const pl = { 'Great Athantia': 'Wielka Athantia', 'Suddun Desert': 'Pustynia Suddun', Olympia: 'Olimp', Loton: 'Loton', Dungeons: 'Lochy' };
    const context = { window: { app: { $t: k => pl[k] || k } }, gigaSelf, T, W: { metaHints: [] }, xi: () => true, Ks: () => {}, j: {}, se: () => 0, pt: () => false, si: () => false, vh: 10 };
    runInNewContext(bridge, context);
    const api = context.window.gigaSceneApi;
    assert.deepEqual(plain(api.mobs()), [
        { id: 'm1', x: 7, y: 5, type_id: 'rat', is_quest: true, needsQuest: true, name: 'Rat', is_arisen: false, is_berserk: false, is_boss: false },
        { id: 'b1', x: 3, y: 2, type_id: 'ogre', is_quest: false, needsQuest: false, name: 'Ogre', is_arisen: false, is_berserk: false, is_boss: false }
    ]);
    assert.equal(api.enterTown('loton'), true);
    assert.deepEqual(calls, [['force', { x: 194, y: 260 }], ['town']]);
    assert.equal(gigaSelf.nearestTown, T.loton);
    assert.equal(api.enterTown('reg'), false);
    assert.equal(api.enterTown('nope'), false);
    assert.deepEqual(plain(api.regionCenter('reg')), { x: 15, y: 35 });
    assert.equal(api.regionCenter('nope'), null);
    // Codex "Found in:" names are localized; T names are English keys translated with $t.
    assert.deepEqual(plain(api.regionsNamed(['Pustynia Suddun', 'Lochy', 'Loton', ' wielka athantia ', 'Olimp', 'Nowhere'])),
        ['desert', 'reg']);
    assert.deepEqual(plain(api.regionsNamed(['Great Athantia'])), ['reg']);
    assert.deepEqual(plain(api.regionsNamed(null)), []);
    // Walking inside a region: the pathfinder's answer, a fresh populate, and region rectangles.
    calls.length = 0;
    assert.equal(api.walkTo({ x: 4, y: 5 }), true);
    assert.equal(api.walkTo({ x: 99, y: 5 }), false);
    api.scan();
    assert.deepEqual(calls, [['path', { destination: { x: 4, y: 5 } }], ['path', { destination: { x: 99, y: 5 } }], ['populate']]);
    assert.equal(api.moving(), false);
    gigaSelf.player.path = [{ x: 4, y: 5 }];
    assert.equal(api.moving(), true);
    T.reg.bounds.push({ left: 50, right: 60, top: 1, bottom: 9 });
    assert.deepEqual(plain(api.regionBounds('reg')), [
        { left: 10, right: 20, top: 30, bottom: 40 }, { left: 50, right: 60, top: 1, bottom: 9 }
    ]);
    assert.deepEqual(plain(api.regionBounds('nobounds')), []);
    assert.deepEqual(plain(api.regionBounds('loton')), []);
});

test('town scene is exposed for Auto Quests and battle results dismiss when Auto Quests is on', () => {
    assert.match(avalonSource, /mounted\(\) \{\s*\n\s*window\.gigaTown = this;/);
    assert.match(avalonSource, /if \(window\.gigaTown === this\) window\.gigaTown = null;/);
    assert.ok(commonSource.includes('window.autoContinue || (window.autoFisher && this.battle && this.battle.uuid === window.gigaFishingBattle) || window.autoQuest'));
});

test('story objectives parse monsters and meet_npc and skip unsupported hints', () => {
    const { window } = game();
    const q = window.__aq;
    const hints = [
        { req_key: 'items', req_meta_hint: { cls_key: 'items', amount: { num_acquired: 0, num_required: 2 } } },
        { req_key: 'monsters', hint_text: 'Slay rats', req_meta_hint: { cls_key: 'monsters', amount: { thing: 'rat', num_acquired: 2, num_required: 5, monster_name: 'Rat' }, monster_regions: [['reg1', [10, 20]], ['reg2'], [123]] } },
        { req_key: 'monsters', req_meta_hint: { cls_key: 'monsters', amount: { thing: 'rat', num_acquired: 5, num_required: 5 }, monster_regions: [['reg1', [10, 20]]] } },
        { req_key: 'meet_npc', hint_text: 'Find Bob', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'bob' } },
        { req_key: 'meet_npc', town_hint: { town_id: 'loton' } }
    ];
    const out = q.parseStoryObjectives(hints);
    assert.deepEqual(plain(out.map(o => [o.kind, o.key, o.typeId || o.town, o.giver || o.remaining])), [
        ['kill', 'story:kill:rat', 'rat', 3], ['talk', 'story:talk:bob', 'loton', 'bob']
    ]);
    assert.deepEqual(plain(out[0].locations), [{ x: 10, y: 20, region: 'reg1' }, { region: 'reg2' }]);
    assert.deepEqual(plain(q.parseStoryObjectives(null)), []);
});

test('tracked quests normalise sync groups with a tracked_quest fallback', () => {
    const { window } = game();
    const q = window.__aq;
    const sync = { result: { quests: [
        { heading: 'Daily', quests: [
            { type: 'achievement', quest: { uuid: 'skip' } },
            { type: 'quest', quest: { uuid: 'q1', type_id: 'daily', name: 'Hunt', tasks: [
                { key: 'monsters', subject_id: 'goblin', progress: [2, 5] },
                { key: 'monsterslayer', progress: [1, 3] },
                { key: 'items', progress: [0, 1] }
            ] } },
            { type: 'quest', quest: { uuid: 'q2', type_id: 'guild', name: 'Done', can_complete: false, tasks: [{ key: 'monsters', subject_id: 'x', progress: [2, 2] }] } }
        ] }
    ] } };
    const tracked = q.parseTrackedQuests(sync, { uuid: 't1', type_id: 'story', name: 'Story', tasks: [{ key: 'monsters', subject_id: 'wolf', progress: [0, 2] }] });
    assert.deepEqual(plain(tracked.map(x => x.uuid)), ['q1', 'q2', 't1']);
    assert.deepEqual(plain(tracked[0].tasks), [
        { key: 'monsters', subjectId: 'goblin', done: 2, total: 5 },
        { key: 'monsterslayer', subjectId: null, done: 1, total: 3 },
        { key: 'items', subjectId: null, done: 0, total: 1 }
    ]);
    assert.equal(tracked[1].canComplete, false);
    assert.equal(tracked[1].allComplete, true);
    assert.equal(tracked[2].allComplete, false);
    assert.deepEqual(plain(tracked[2].tasks[0]), { key: 'monsters', subjectId: 'wolf', done: 0, total: 2 });
    const missing = q.parseTrackedQuests({}, { uuid: 'q1', tasks: null });
    assert.equal(missing.length, 1);
    assert.deepEqual(plain(missing[0].tasks), []);
    assert.equal(missing[0].allComplete, false);
    assert.equal(missing[0].canComplete, false);
});

test('tracked objectives put completions first and map monster tasks to regions', () => {
    const { window } = game();
    const q = window.__aq;
    const mapData = { result: { quest_targets: [{ regions: ['r1', 'r2'] }, { regions: ['r2'] }, {}] } };
    assert.deepEqual(plain(q.questMonitorRegions(mapData)), ['r1', 'r2']);
    assert.deepEqual(plain(q.questMonitorRegions({})), []);
    const quests = [
        { uuid: 'q1', name: 'Hunt', canComplete: true, allComplete: false, typeId: 'daily', tasks: [
            { key: 'monsters', subjectId: 'goblin', done: 2, total: 5 },
            { key: 'monsterslayer', done: 1, total: 3 },
            { key: 'items', done: 0, total: 1 }
        ] },
        { uuid: 'q2', name: 'Done', canComplete: true, allComplete: true, typeId: 'guild', tasks: [] }
    ];
    const out = q.parseTrackedObjectives(quests, mapData);
    assert.deepEqual(plain(out.map(o => [o.kind, o.key, o.typeId, o.remaining])), [
        ['complete', 'complete:q2', 'guild', null],
        ['kill', 'tracked:kill:q1:goblin:0', 'goblin', 3],
        ['kill', 'tracked:kill:q1:*:1', null, 2]
    ]);
    assert.deepEqual(plain(out[1].locations), [{ region: 'r1' }, { region: 'r2' }]);
});

test('accept objectives, objective priority and mob choice follow the design', () => {
    const { window } = game();
    const q = window.__aq;
    const givers = {
        g1: { uuid: 'g1', name: 'New', has_new_quests: true, questgiver_ref_id: 'loton' },
        g2: { uuid: 'g2', name: 'Old', has_new_quests: false, questgiver_ref_id: 'loton' },
        g3: { uuid: 'g3', name: 'Home', has_new_quests: true, questgiver_ref_id: null }
    };
    assert.deepEqual(plain(q.parseAcceptObjectives(givers, () => false).map(o => [o.key, o.town, o.giver])),
        [['accept:g1', 'loton', 'g1']]);
    assert.deepEqual(plain(q.parseAcceptObjectives(givers, k => k === 'accept:g1')), []);

    const storyKill = { kind: 'kill', source: 'story', key: 'story:kill:rat', typeId: 'rat', remaining: 1, locations: [] };
    const trackedKill = { kind: 'kill', source: 'tracked', key: 'tracked:kill:q1:x:0', typeId: 'x', remaining: 1, locations: [] };
    const base = { metaHints: [], trackedQuests: [], mapData: { result: { quest_targets: [] } }, questgivers: givers, autoQuestAccept: false, acceptTried: () => false };
    assert.equal(q.chooseQuestObjective(base), null);
    assert.equal(q.chooseQuestObjective({ ...base, metaHints: [{ req_key: 'monsters', req_meta_hint: { amount: { thing: 'rat', num_acquired: 0, num_required: 1 }, monster_regions: [] } }], trackedQuests: [{ uuid: 'q1', name: 'Q', canComplete: true, allComplete: false, typeId: 'd', tasks: [{ key: 'monsters', subjectId: 'x', done: 0, total: 1 }] }] }).key,
        storyKill.key);
    const acceptPick = q.chooseQuestObjective({ ...base, autoQuestAccept: true });
    assert.equal(acceptPick.key, 'accept:g1');
    assert.equal(q.chooseQuestObjective({ ...base, trackedQuests: [{ uuid: 'q1', name: 'Q', canComplete: true, allComplete: false, typeId: 'd', tasks: [{ key: 'monsters', subjectId: 'x', done: 0, total: 1 }] }] }).key, 'tracked:kill:q1:x:0');
    assert.equal(trackedKill.key, 'tracked:kill:q1:x:0');

    const mobs = [
        { id: 'plain', x: 1, y: 0, type_id: 'rat', needsQuest: false, is_quest: false },
        { id: 'quest', x: 9, y: 0, type_id: 'rat', needsQuest: true, is_quest: true },
        { id: 'other', x: 0, y: 0, type_id: 'bat', needsQuest: true, is_quest: true }
    ];
    assert.equal(q.chooseQuestMob(mobs, 'rat', { x: 0, y: 0 }).id, 'quest');
    assert.equal(q.chooseQuestMob(mobs, null, { x: 0, y: 0 }).id, 'other');
    assert.equal(q.chooseQuestMob(mobs.filter(m => !m.needsQuest), 'rat', { x: 0, y: 0 }).id, 'plain');
    assert.equal(q.chooseQuestMob([], 'rat', { x: 0, y: 0 }), null);

    assert.deepEqual(plain(q.npcQuestsToAccept([
        { uuid: 'q1', can_take: true, tier: 2 },
        { uuid: 'q2', can_take: false, tier: 2 },
        { uuid: 'q3', can_take: true, tier: 20 },
        { uuid: 'q4', can_take: true, tier: 2, completed: true }
    ], 10).map(x => x.uuid)), ['q1']);
    assert.deepEqual(plain(q.npcQuestsToAccept(null, 10)), []);
});

function questGame() {
    const state = game();
    const { window, clock } = state;
    const calls = [];
    const store = { metaHints: [], questgivers: {}, conversationOpen: false, focusedQuestgiver: null };
    const responses = {};
    const bridge = {
        storyStore: store, gameContext: { tracked_quest: null },
        endpoints: { tracker: 'tracker', npc: 'npc', storyList: 'storyList', story: 'story', map: 'map', towns: 'towns', codex: 'codex' },
        openQuestgiver(uuid) {
            calls.push(['open', uuid]);
            store.conversationOpen = true;
            store.focusedQuestgiver = store.questgivers[uuid] || null;
        },
        get(url, params) {
            calls.push(['get', url, params]);
            const response = responses['GET ' + url];
            if (response && typeof response.then === 'function') return response;
            return Promise.resolve(response || { success: true, result: {} });
        },
        post(url, params) {
            calls.push(['post', url, params]);
            return Promise.resolve(responses['POST ' + url + ' ' + (params && params.action)] || { success: true });
        },
        refreshStory() { calls.push(['story']); return Promise.resolve({ success: true }); }
    };
    let mobs = [];
    let hero = { x: 0, y: 0 };
    const api = {
        origin: () => ({ x: hero.x, y: hero.y }),
        hero: () => window.currentUser,
        mob: id => (id === 'rat' ? { x: 1, y: 0 } : null),
        mobs: () => mobs,
        teleportTo(loc) { calls.push(['tp', loc.x, loc.y]); hero = { x: loc.x, y: loc.y }; },
        // Walking arrives at once unless a test turns it off; the game's pathfind answers true/false.
        walkInstant: true,
        walkTo(loc) {
            calls.push(['walk', loc.x, loc.y]);
            if (api.walkResult && api.walkResult(loc) === false) return false;
            if (api.walkInstant) hero = { x: loc.x, y: loc.y };
            return true;
        },
        scan() { calls.push(['scan']); },
        engage(id, ok, fail) { calls.push(['engage', id]); api.lastEngage = { id, ok, fail }; },
        enterTown(uuid) { calls.push(['enterTown', uuid]); return api.canEnterTown !== false; },
        regionCenter(uuid) { return ({ reg1: { x: 15, y: 35 }, reg2: { x: 50, y: 60 } })[uuid] || null; },
        regionsNamed(names) { return (names || []).map(n => ({ 'Region One': 'reg1', 'Region Two': 'reg2' })[n]).filter(Boolean); },
        openChest(id) { calls.push(['openChest', id]); },
        chests: () => []
    };
    window.gigaQuestBridge = bridge;
    window.gigaSceneApi = api;
    window.currentUser = { tier: 10, hp: 100, current_hp: 100, mana: 100, current_mana: 100 };
    window.autoQuest = true;
    async function flush() { for (let i = 0; i < 6; i++) await Promise.resolve(); }
    return { ...state, calls, store, responses, bridge, api, flush, setMobs(next) { mobs = next; },
        moveHero(x, y) { hero = { x, y }; } };
}

function killHint(regions) {
    return { req_key: 'monsters', hint_text: 'Slay rats', req_meta_hint: { cls_key: 'monsters',
        amount: { thing: 'rat', num_acquired: 0, num_required: 3, monster_name: 'Rat' }, monster_regions: regions } };
}

test('off toggle does nothing; on starts one timer and refreshes quest data before acting', async () => {
    const s = questGame();
    s.window.autoQuest = false;
    s.window.syncQuests();
    assert.equal(s.timers.length, 0);
    s.window.autoQuest = true;
    s.window.syncQuests();
    assert.equal(s.timers.filter(t => !t.cleared && t.ms === 1000).length, 1);
    s.window.questTick();
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'post' || c[0] === 'get' || c[0] === 'story')),
        [['post', 'tracker', { action: 'sync' }], ['get', 'map', null], ['story']]);
    await s.flush();
    const before = s.calls.length;
    s.window.questTick();
    assert.equal(s.calls.length, before);
    assert.equal(s.toast.textContent, 'No automatic quest objectives left');
    s.window.autoQuest = false;
    s.window.syncQuests();
    assert.ok(s.timers.some(t => t.cleared));
});

test('Auto Quests resets in-flight state when turned off and can start again', async () => {
    const s = questGame();
    s.store.metaHints = [{ req_key: 'meet_npc', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'bob' } }];
    s.store.questgivers = { bob: { uuid: 'bob' } };
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'enterTown').length, 1);
    s.window.autoQuest = false;
    s.window.syncQuests();
    s.window.autoQuest = true;
    s.window.syncQuests();
    await s.flush();
    s.clock.now += 1000;
    s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'enterTown').length, 2);
});

test('a talk target is discarded when the mounted town is not the target town', async () => {
    const s = questGame();
    s.store.metaHints = [{ req_key: 'meet_npc', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'bob' } }];
    s.store.questgivers = { bob: { uuid: 'bob' } };
    s.window.questTick(); await s.flush();
    s.window.questTick();
    fakeTown(s.window, s.calls, 'wrong-town');
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'leave'));
    s.clock.now += 1000;
    s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'enterTown' && c[1] === 'loton').length, 2);
});

test('a conversation with no usable button times out and releases the quest loop', async () => {
    const s = questGame();
    s.store.metaHints = [{ req_key: 'meet_npc', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'bob' } }];
    s.store.questgivers = { bob: { uuid: 'bob' } };
    s.window.questTick(); await s.flush();
    s.window.questTick();
    fakeTown(s.window, s.calls);
    s.window.questTick();
    assert.equal(s.store.conversationOpen, true);
    s.document.querySelectorAll = () => [];
    s.clock.now += 11000;
    s.window.questTick();
    s.clock.now += 1000;
    s.window.questTick();
    await s.flush();
    s.window.questTick();
    assert.equal(s.store.conversationOpen, false);
    assert.ok(s.calls.some(c => c[0] === 'leave'));
});

test('a town that never mounts times out and releases the talk objective', async () => {
    const s = questGame();
    s.store.metaHints = [
        { req_key: 'meet_npc', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'missing' } },
        killHint([['reg1', [10, 20]]])
    ];
    s.setMobs([{ id: 'm1', x: 5, y: 6, type_id: 'rat', needsQuest: true }]);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.clock.now += 11000;
    s.window.questTick();
    await s.flush();
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'tp' && c[1] === 10 && c[2] === 20));
});
test('skipping a missing talk target allows the next kill objective to run', async () => {
    const s = questGame();
    s.store.metaHints = [
        { req_key: 'meet_npc', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'missing' } },
        killHint([['reg1', [10, 20]]])
    ];
    s.setMobs([{ id: 'm1', x: 5, y: 6, type_id: 'rat', needsQuest: true }]);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    fakeTown(s.window, s.calls);
    s.window.questTick();
    s.window.questTick();
    await s.flush();
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'tp' && c[1] === 10 && c[2] === 20));
});

test('a failed NPC quest request releases the town job', async () => {
    const s = questGame();
    s.window.autoQuestAccept = true;
    s.responses['GET npc'] = Promise.reject(new Error('offline'));
    s.window.questTick(); await s.flush();
    fakeTown(s.window, s.calls, 'loton', [{ uuid: 'npc1', has_new_quests: true }]);
    s.window.questTick();
    await s.flush();
    s.window.questTick();
    s.window.questTick();
    await s.flush();
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'leave'));
});

test('an unavailable origin does not teleport to zero when no quest region resolves', async () => {
    const s = questGame();
    s.store.metaHints = [killHint([])];
    s.api.origin = () => null;
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);
});
test('story kill objective teleports to region, scans mobs, walks to the target and engages once', async () => {
    const s = questGame();
    s.store.metaHints = [killHint([['reg1', [10, 20]]])];
    s.setMobs([
        { id: 'm1', x: 5, y: 6, type_id: 'rat', needsQuest: true, is_quest: true },
        { id: 'm2', x: 1, y: 1, type_id: 'bat', needsQuest: true, is_quest: true }
    ]);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 10, 20]]);
    s.clock.now += 1500;
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 10, 20]]);
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 5, 6]]);
    s.clock.now += 500;
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'engage'), [['engage', 'm1']]);
    s.clock.now += 1000;
    s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'engage').length, 1);

    const actions = [];
    const attack = { getClientRects: () => [1], click: () => actions.push('attack') };
    s.document.querySelector = sel => {
        if (sel === '.orna-arena-command-menu-attack') return attack;
        if (sel === '.orna-arena-command-menu') return { classList: { contains: () => false } };
        return null;
    };
    s.window.gigaBattle = { replay: false, finished: false, loading: false, draining: false,
        callbackLoading: false, reconnectLoading: false, ourTurn: true,
        battle: { uuid: 'b', stateId: 't1', itemsEnabled: false } };
    s.api.lastEngage.ok();
    s.window.inBattle = true;
    s.window.questTick();
    assert.deepEqual(actions, ['attack']);
    assert.equal(s.calls.filter(c => c[0] === 'engage').length, 1);
    s.window.inBattle = false;
    s.window.gigaBattle = null;
    s.clock.now += 1000;
    const before = s.calls.length;
    s.window.questTick();
    assert.equal(s.calls.length, before);
    s.window.questTick();
    assert.ok(s.calls.slice(before).some(c => c[0] === 'post' && c[2] && c[2].action === 'sync'));
});

test('empty locations advance through every location, then the objective rests and retries', async () => {
    const s = questGame();
    s.store.metaHints = [killHint([['reg1', [10, 20]], ['reg2', [30, 40]]])];
    s.setMobs([]);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 10, 20]]);
    s.clock.now += 1500; s.window.questTick(); // waitScan -> waitEmpty
    s.clock.now += 4000; s.window.questTick(); // advance index -> teleport phase
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 10, 20], ['tp', 30, 40]]);
    s.clock.now += 1500; s.window.questTick();
    s.clock.now += 4000; s.window.questTick();
    s.window.questTick(); // pass finished (a timed quest refresh may take a tick)
    for (let i = 0; i < 5; i++) { s.window.questTick(); await s.flush(); }
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 2);
    assert.match(s.toast.textContent, /retry/i);
    s.clock.now += 61000;
    for (let i = 0; i < 3; i++) { s.window.questTick(); await s.flush(); }
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp').slice(2), [['tp', 10, 20]]);
});

function trackerSync(quests) {
    return { success: true, result: { quests: [{ heading: 'Guild', quests: quests.map(q => ({ type: 'quest', quest: q })) }] } };
}

test('tracked kill tasks look up the monster in the codex and hunt in its regions', async () => {
    const s = questGame();
    s.responses['POST tracker sync'] = trackerSync([
        { uuid: 'q1', type_id: 'guild', name: 'Hunt', can_complete: true, tasks: [{ key: 'monsters', subject_id: 'bear', progress: [0, 1] }] }
    ]);
    s.responses['GET codex'] = { success: true, result: [{ uuid: 'bear', seeds_on: 'Region Two, Dungeons, Region One' }] };
    s.setMobs([]);
    s.window.questTick(); await s.flush();
    s.window.questTick(); await s.flush();
    assert.deepEqual(plain(s.calls.filter(c => c[0] === 'get' && c[1] === 'codex')), [['get', 'codex', { entry: 'bear' }]]);
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 50, 60]]);
    s.clock.now += 1500; s.window.questTick();
    s.clock.now += 4000; s.window.questTick();
    s.setMobs([{ id: 'b1', x: 18, y: 36, type_id: 'bear', needsQuest: true }]);
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp').slice(1), [['tp', 15, 35]]);
    s.clock.now += 1500; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 18, 36]]);
    s.clock.now += 500; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'engage'), [['engage', 'b1']]);
    // The lookup is cached: a later search does not ask the codex again.
    assert.equal(s.calls.filter(c => c[0] === 'get' && c[1] === 'codex').length, 1);
});

test('a kill objective with no reachable target gives way to the next objective', async () => {
    const s = questGame();
    s.responses['POST tracker sync'] = trackerSync([
        { uuid: 'q1', type_id: 'guild', name: 'Rare', can_complete: true, tasks: [{ key: 'monsters', subject_id: 'bear', progress: [0, 1] }] },
        { uuid: 'q2', type_id: 'guild', name: 'Common', can_complete: true, tasks: [{ key: 'monsters', subject_id: 'rat', progress: [0, 3] }] }
    ]);
    s.responses['GET codex'] = Promise.reject(new Error('offline'));
    s.setMobs([{ id: 'r1', x: 3, y: 4, type_id: 'rat', needsQuest: true }]);
    for (let i = 0; i < 24; i++) { s.clock.now += 1000; s.window.questTick(); await s.flush(); }
    assert.deepEqual(s.calls.filter(c => c[0] === 'engage')[0], ['engage', 'r1']);
});

test('refused engagements retry and skip a mob after three failures', async () => {
    const s = questGame();
    s.store.metaHints = [killHint([['reg1', [10, 20]]])];
    s.setMobs([{ id: 'm1', x: 5, y: 6, type_id: 'rat', needsQuest: true }]);
    s.window.questTick(); await s.flush();
    for (let attempt = 0; attempt < 3; attempt++) {
        s.window.questTick(); // tp to region (or mob)
        s.clock.now += 1500; s.window.questTick(); // scan -> tp mob / next phase
        if (s.calls.filter(c => c[0] === 'engage').length === attempt) {
            s.clock.now += 500; s.window.questTick(); // engage
        }
        assert.equal(s.calls.filter(c => c[0] === 'engage').length, attempt + 1);
        s.api.lastEngage.fail();
    }
    s.clock.now += 1500; s.window.questTick();
    s.clock.now += 1500; s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'engage').length, 3);
    assert.ok(s.calls.some(c => c[0] === 'tp' && c[1] === 10 && c[2] === 20));
});

test('completable tracked quest posts complete once per cooldown', async () => {
    const s = questGame();
    s.responses['POST tracker sync'] = { success: true, result: { quests: [{ heading: 'Daily', quests: [
        { type: 'quest', quest: { uuid: 'q1', type_id: 'daily', name: 'Done', can_complete: true,
            tasks: [{ key: 'monsters', subject_id: 'rat', progress: [2, 2] }] } }
    ] }] } };
    s.window.questTick(); await s.flush();
    s.window.questTick();
    const completes = () => s.calls.filter(c => c[0] === 'post' && c[2] && c[2].action === 'complete');
    assert.deepEqual(plain(completes()), [['post', 'tracker', { action: 'complete', uuid: 'q1', type_id: 'daily' }]]);
    s.clock.now += 1000;
    await s.flush();
    s.window.questTick();
    assert.equal(completes().length, 1);
});

test('Auto Quests owns the map while other automations are on', () => {
    const s = questGame();
    s.bar.appendChild(Object.assign(element(), { id: 'rat' }));
    s.window.autoBattleMinHpPercent = 20;
    s.window.autoBattleMinManaPercent = 0;
    s.window.aqFns.doStartBattle();
    assert.equal(s.calls.filter(c => c[0] === 'engage').length, 0);
    s.window.autoQuest = false;
    s.window.aqFns.doStartBattle();
    assert.equal(s.calls.filter(c => c[0] === 'engage').length, 1);

    s.window.autoGather = true;
    s.window.autoFisher = true;
    s.window.autoWalk = 1;
    s.window.autoQuest = true;
    s.api.chests = () => [{ id: 'c1', x: 0, y: 0 }];
    s.api.openChest = id => s.calls.push(['openChest', id]);
    s.window.gigaPlayer = { loading: false, inventory: [{ id: 'line', action_key: 'fish_basic', count: 1 }], useItem() { s.calls.push(['useItem']); } };
    s.window.gigaScene = { mapClicked() {}, setDestination() { s.calls.push(['walk']); } };
    s.window.currentUser.location = { longitude: 184, latitude: 249 };
    s.bar.replaceChildren();
    s.clock.now += 30000;
    s.window.aqFns.performGather();
    s.window.aqFns.performAutoFish();
    s.window.aqFns.performWalk();
    assert.deepEqual(s.calls.filter(c => c[0] === 'openChest' || c[0] === 'useItem' || c[0] === 'walk'), []);
    s.window.autoQuest = false;
    s.clock.now += 30000;
    s.window.aqFns.performGather();
    s.window.aqFns.performAutoFish();
    s.window.aqFns.performWalk();
    assert.deepEqual(s.calls.filter(c => c[0] === 'openChest' || c[0] === 'useItem' || c[0] === 'walk').map(c => c[0]),
        ['openChest', 'useItem', 'walk']);
});

function fakeTown(window, calls, uuid = 'loton', npcs = []) {
    const town = {
        town: { uuid },
        townState: { npcs },
        leave() { calls.push(['leave']); window.gigaTown = null; }
    };
    window.gigaTown = town;
    return town;
}

test('findConversationButton prefers Continue, skips disabled and falls back to last enabled', () => {
    const { window, document } = game();
    const q = window.__aq;
    let buttons = [];
    document.querySelectorAll = sel => (sel === '.conversation-window-button' ? buttons : []);
    const make = (text, cls, rects) => ({ textContent: text, className: cls || '', getClientRects: () => new Array(rects == null ? 1 : rects).fill(1) });
    buttons = [make('Continue', 'conversation-window-button conversation-window-button-disabled'), make('Continue'), make('Leave')];
    assert.equal(q.findConversationButton().textContent, 'Continue');
    assert.equal(q.findConversationButton().className, '');
    buttons = [make('Leave'), make('Accept')];
    assert.equal(q.findConversationButton().textContent, 'Accept');
    buttons = [make('Continue', '', 0), make('Accept', 'conversation-window-button-disabled')];
    assert.equal(q.findConversationButton(), null);
    buttons = [];
    assert.equal(q.findConversationButton(), null);
});

test('meet_npc talk objective enters town, opens the quest giver, clicks the conversation and leaves', async () => {
    const s = questGame();
    s.store.metaHints = [{ req_key: 'meet_npc', hint_text: 'Find Bob', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'bob' } }];
    s.store.questgivers = { bob: { uuid: 'bob', name: 'Bob' } };
    let clicks = [];
    const button = { textContent: 'Continue', className: 'conversation-window-button', getClientRects: () => [1], click() { clicks.push('click'); } };
    s.document.querySelectorAll = sel => (sel === '.conversation-window-button' ? [button] : []);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'enterTown' && c[1] === 'loton'));
    fakeTown(s.window, s.calls);
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'open' && c[1] === 'bob'));
    assert.equal(s.store.conversationOpen, true);
    s.window.questTick();
    assert.deepEqual(clicks, ['click']);
    s.clock.now += 300;
    s.window.questTick();
    assert.deepEqual(clicks, ['click']);
    s.clock.now += 400;
    s.window.questTick();
    assert.deepEqual(clicks, ['click', 'click']);
    s.store.conversationOpen = false;
    s.store.questgivers = {};
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'leave'));
    assert.equal(s.window.gigaTown, null);
});

test('a missing quest giver is skipped instead of reopening forever', async () => {
    const s = questGame();
    s.store.metaHints = [{ req_key: 'meet_npc', hint_text: 'Find Bob', town_hint: { town_id: 'loton' }, questgiver_hint: { questgiver_uuid: 'bob' } }];
    s.window.questTick(); await s.flush();
    s.window.questTick();
    fakeTown(s.window, s.calls);
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'leave'));
    assert.equal(s.calls.some(c => c[0] === 'open'), false);
    s.clock.now += 1000;
    const enters = s.calls.filter(c => c[0] === 'enterTown').length;
    s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'enterTown').length, enters);
});

test('Accept New Quests talks to story givers with new quests once per skip window', async () => {
    const s = questGame();
    s.window.autoQuestAccept = true;
    s.store.questgivers = { g1: { uuid: 'g1', name: 'Giver', has_new_quests: true, questgiver_ref_id: 'loton' } };
    const button = { textContent: 'Continue', className: 'conversation-window-button', getClientRects: () => [1], click() {} };
    s.document.querySelectorAll = sel => (sel === '.conversation-window-button' ? [button] : []);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'enterTown' && c[1] === 'loton'));
    fakeTown(s.window, s.calls);
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'open' && c[1] === 'g1'));
    s.store.conversationOpen = false;
    s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'leave'));
    s.clock.now += 1000;
    s.window.questTick(); await s.flush();
    s.clock.now += 1000;
    s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'open' && c[1] === 'g1').length, 1);
    assert.equal(s.calls.filter(c => c[0] === 'enterTown' && c[1] === 'loton').length, 1);
});

test('Accept New Quests accepts eligible NPC quests one per request', async () => {
    const s = questGame();
    s.window.autoQuestAccept = true;
    s.window.currentUser.tier = 10;
    s.responses['GET npc'] = { success: true, result: [
        { uuid: 'q1', can_take: true, tier: 2 },
        { uuid: 'q2', can_take: false, tier: 2 },
        { uuid: 'q3', can_take: true, tier: 20 }
    ] };
    s.window.questTick(); await s.flush();
    fakeTown(s.window, s.calls, 'loton', [{ uuid: 'npc1', has_new_quests: true }]);
    s.window.questTick();
    await s.flush();
    s.clock.now += 600;
    s.window.questTick();
    const accepts = () => s.calls.filter(c => c[0] === 'post' && c[1] === 'npc');
    assert.deepEqual(plain(accepts()), [['post', 'npc', { npc_uuid: 'npc1', action: 'accept', quest_uuid: 'q1' }]]);
    s.clock.now += 600;
    s.window.questTick();
    s.window.questTick();
    assert.equal(accepts().length, 1);
    assert.ok(s.calls.some(c => c[0] === 'leave'));
    assert.equal(s.calls.filter(c => c[0] === 'get' && c[1] === 'npc').length, 1);

    const off = questGame();
    off.window.autoQuestAccept = false;
    off.window.questTick(); await off.flush();
    fakeTown(off.window, off.calls, 'loton', [{ uuid: 'npc1', has_new_quests: true }]);
    off.window.questTick();
    await off.flush();
    assert.equal(off.calls.filter(c => c[0] === 'get' && c[1] === 'npc').length, 0);
});

test('Auto Quests pauses while a potion refill trip is active', async () => {
    const s = questGame();
    s.store.metaHints = [killHint([['reg1', [10, 20]]])];
    s.window.questTick(); await s.flush();
    s.window.gigaRefillActive = true;
    s.window.questTick();
    s.clock.now += 2000;
    s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);
    s.window.gigaRefillActive = false;
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 10, 20]]);
});

test('a search fights any mob another quest still needs when its own target is absent', async () => {
    const s = questGame();
    s.responses['POST tracker sync'] = trackerSync([
        { uuid: 'q1', type_id: 'guild', name: 'Rare', can_complete: true, tasks: [{ key: 'monsters', subject_id: 'bear', progress: [0, 1] }] },
        { uuid: 'q2', type_id: 'guild', name: 'Lizards', can_complete: true, tasks: [{ key: 'monsters', subject_id: 'lizard', progress: [0, 10] }] }
    ]);
    s.responses['GET codex'] = { success: true, result: [{ seeds_on: 'Region One' }] };
    s.setMobs([
        { id: 'plain', x: 14, y: 35, type_id: 'crow', needsQuest: false },
        { id: 'liz', x: 20, y: 30, type_id: 'lizard', needsQuest: false },
        { id: 'snake', x: 40, y: 30, type_id: 'snake', needsQuest: true }
    ]);
    s.window.questTick(); await s.flush();
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 15, 35]]);
    s.clock.now += 1500; s.window.questTick();
    s.clock.now += 500; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'engage'), [['engage', 'liz']]);
});

test('an exhausted objective rotates to the next objective and its regions', async () => {
    const s = questGame();
    s.responses['POST tracker sync'] = trackerSync([
        { uuid: 'q1', type_id: 'guild', name: 'Rare', can_complete: true, tasks: [{ key: 'monsters', subject_id: 'bear', progress: [0, 1] }] },
        { uuid: 'q2', type_id: 'guild', name: 'Wolves', can_complete: true, tasks: [{ key: 'monsters', subject_id: 'wolf', progress: [0, 3] }] }
    ]);
    const codex = { bear: 'Region One', wolf: 'Region Two' };
    s.bridge.get = (url, params) => {
        s.calls.push(['get', url, params]);
        return Promise.resolve(url === 'codex' ? { success: true, result: [{ seeds_on: codex[params.entry] }] } : { success: true, result: {} });
    };
    s.setMobs([]);
    for (let i = 0; i < 20; i++) { s.clock.now += 1000; s.window.questTick(); await s.flush(); }
    const tps = s.calls.filter(c => c[0] === 'tp').map(c => c[1] + ',' + c[2]);
    assert.equal(tps[0], '15,35');
    assert.ok(tps.includes('50,60'), tps.join(' '));
});

test('Auto Quests says once that it waits for HP or mana above the minimum', async () => {
    const s = questGame();
    s.store.metaHints = [killHint([['reg1', [10, 20]]])];
    s.window.autoBattleMinHpPercent = 20;
    s.window.currentUser.current_hp = 5;
    s.window.gigaSceneApi.hero = () => s.window.currentUser;
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.match(s.toast.textContent, /waiting/i);
    s.toast.textContent = '';
    s.window.questTick();
    assert.equal(s.toast.textContent, '');
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 0);
});

test('patrol points sweep every region rectangle lane by lane from the nearest corner', () => {
    const { window } = game();
    const q = window.__aq;
    const rect = { left: 10, right: 40, top: 30, bottom: 50 };
    assert.deepEqual(plain(q.questPatrolPoints([rect], { x: 12, y: 31 })),
        [{ x: 15, y: 35 }, { x: 25, y: 35 }, { x: 35, y: 35 }, { x: 35, y: 45 }, { x: 25, y: 45 }, { x: 15, y: 45 }]);
    assert.deepEqual(plain(q.questPatrolPoints([rect], { x: 39, y: 49 })),
        [{ x: 35, y: 45 }, { x: 25, y: 45 }, { x: 15, y: 45 }, { x: 15, y: 35 }, { x: 25, y: 35 }, { x: 35, y: 35 }]);
    // Several rectangles: the nearest first, then the one nearest to where the last sweep ended.
    const far = { left: 100, right: 110, top: 30, bottom: 40 };
    assert.deepEqual(plain(q.questPatrolPoints([far, rect], { x: 12, y: 31 })).slice(-1), [{ x: 105, y: 35 }]);
    assert.deepEqual(plain(q.questPatrolPoints([far, rect], { x: 12, y: 31 }))[0], { x: 15, y: 35 });
    assert.deepEqual(plain(q.questPatrolPoints([], { x: 0, y: 0 })), []);
    assert.deepEqual(plain(q.questPatrolPoints(null, null)), []);
});

function patrolGame() {
    const s = questGame();
    s.store.metaHints = [killHint([['reg1', [12, 31]], ['reg2', [50, 60]]])];
    s.api.regionBounds = uuid => (uuid === 'reg1' ? [{ left: 10, right: 40, top: 30, bottom: 50 }] : []);
    s.api.walkInstant = false;
    s.setMobs([]);
    return s;
}

test('an empty quest region is walked lane by lane and rescanned until a target shows up', async () => {
    const s = patrolGame();
    s.window.questTick(); await s.flush();
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 12, 31]]);
    s.clock.now += 1500; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 15, 35]]);
    s.moveHero(15, 35);
    s.clock.now += 1000; s.window.questTick();
    s.moveHero(25, 35);
    s.clock.now += 1000; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(1), [['walk', 25, 35], ['walk', 35, 35]]);
    s.clock.now += 2000; s.window.questTick();
    assert.ok(s.calls.some(c => c[0] === 'scan'), 'a walk rescans the surroundings');
    s.setMobs([{ id: 'r1', x: 30, y: 46, type_id: 'rat', needsQuest: true }]);
    s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 30, 46]]);
    assert.equal(s.calls.filter(c => c[0] === 'engage').length, 0);
    s.moveHero(30, 46);
    s.clock.now += 1000; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'engage'), [['engage', 'r1']]);
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 1, 'no teleport inside the region');
});

test('a patrol skips unreachable and blocked points, jumps far gaps and then moves on', async () => {
    const s = patrolGame();
    s.api.regionBounds = uuid => (uuid === 'reg1'
        ? [{ left: 0, right: 12, top: 0, bottom: 12 }, { left: 20, right: 32, top: 0, bottom: 12 }, { left: 100, right: 112, top: 0, bottom: 12 }]
        : []);
    s.api.walkResult = loc => loc.x !== 6; // the first point is water
    s.api.moving = () => false;
    s.store.metaHints = [killHint([['reg1', [3, 3]], ['reg2', [50, 60]]])];
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.clock.now += 1500; s.window.questTick(); // the pathfinder refuses: straight on to the next point
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 6, 6], ['walk', 26, 6]]);
    s.clock.now += 1000; s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'walk').length, 2, 'still walking');
    s.clock.now += 2000; s.window.questTick(); // the hero stopped short of the point
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 3, 3], ['tp', 106, 6]], 'a far point is a jump');
    s.clock.now += 1500; s.window.questTick(); // settle, nothing there
    s.clock.now += 1000; s.window.questTick(); // swept: next location
    s.clock.now += 1000; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp').slice(-1), [['tp', 50, 60]]);
});

test('a patrol point the hero never reaches times out', async () => {
    const s = patrolGame();
    s.api.moving = () => true;
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.clock.now += 1500; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 15, 35]]);
    for (let i = 0; i < 29; i++) { s.clock.now += 1000; s.window.questTick(); await s.flush(); }
    assert.equal(s.calls.filter(c => c[0] === 'walk').length, 1);
    s.clock.now += 1500; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(1), [['walk', 25, 35]]);
});

test('a mob that walks away is followed and one that cannot be reached is skipped', async () => {
    const s = patrolGame();
    s.setMobs([{ id: 'r1', x: 20, y: 40, type_id: 'rat', needsQuest: true }]);
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.clock.now += 1500; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk'), [['walk', 20, 40]]);
    s.setMobs([{ id: 'r1', x: 24, y: 40, type_id: 'rat', needsQuest: true }]);
    s.clock.now += 1000; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(1), [['walk', 24, 40]]);
    s.clock.now += 31000; s.window.questTick(); // never got there
    s.clock.now += 1000; s.window.questTick();
    assert.equal(s.calls.filter(c => c[0] === 'engage').length, 0);
    assert.ok(s.calls.filter(c => c[0] === 'walk').slice(2).every(c => !(c[1] === 24 && c[2] === 40)),
        'the unreachable mob is left alone');
});

test('after a fight the patrol carries on where it was instead of teleporting back', async () => {
    const s = patrolGame();
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.clock.now += 1500; s.window.questTick();
    s.moveHero(15, 35);
    s.clock.now += 1000; s.window.questTick();
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 25, 35]]);
    s.window.inBattle = true; // an aggressive mob caught the hero on the way
    s.window.questTick();
    s.window.inBattle = false;
    s.moveHero(20, 35);
    for (let i = 0; i < 4; i++) { s.clock.now += 1000; s.window.questTick(); await s.flush(); }
    assert.equal(s.calls.filter(c => c[0] === 'tp').length, 1);
    assert.deepEqual(s.calls.filter(c => c[0] === 'walk').slice(-1), [['walk', 25, 35]]);
});

test('a hero sent far away mid-patrol jumps back to the patrol point', async () => {
    const s = patrolGame();
    s.window.questTick(); await s.flush();
    s.window.questTick();
    s.clock.now += 1500; s.window.questTick();
    s.window.inBattle = true;
    s.window.questTick();
    s.window.inBattle = false;
    s.moveHero(184, 249); // defeated: back in Origin Town
    for (let i = 0; i < 4; i++) { s.clock.now += 1000; s.window.questTick(); await s.flush(); }
    assert.deepEqual(s.calls.filter(c => c[0] === 'tp'), [['tp', 12, 31], ['tp', 15, 35]]);
});

test('engage goes on when the position refresh is refused (the server answers success:false about 1 in 9 times)', async () => {
    // Seen live: 22 of 133 engages never got an answer, each costing Auto Battle's 5 s watchdog.
    const bridge = avalonSource.match(/    const gigaNode = id =>[\s\S]*?window\.gigaSceneApi = \{[\s\S]*?\n            \};/)[0];
    const timers = [];
    const ks = [];
    const gigaSelf = {
        populations: { monsters: { nodes: { m1: { entity: { battlespec: 'monster', uuid: 'u1', location: [1, 1] } } } }, bosses: { nodes: {} } },
        populate: () => {} // refused: never calls back
    };
    const context = { window: {}, gigaSelf, T: {}, W: { metaHints: [] }, j: {}, x: {}, St: {}, setTimeout: (fn, ms) => timers.push([fn, ms]),
        Ks: (spec, ok) => { ks.push(spec.uuid); ok(); }, se: () => 0, pt: () => false, si: () => false, vh: 10 };
    runInNewContext(bridge, context);
    let answered = 0;
    context.window.gigaSceneApi.engage('m1', () => answered++, () => answered++);
    assert.deepEqual(ks, []);
    timers.filter(t => t[1] >= 1000).forEach(t => t[0]());  // the refresh did not answer in time
    assert.deepEqual(ks, ['u1'], 'the battle request went out anyway');
    assert.equal(answered, 1);
    timers.forEach(t => t[0]());
    assert.equal(ks.length, 1, 'only once');
});
