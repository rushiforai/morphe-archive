// Shared harness for the Auto Quests tests: runs the shipped settings and Quick Hacks script
// with a fake clock, DOM, quest bridge and map bridge. Not a test file itself.
const { readFileSync } = require('node:fs');
const { join } = require('node:path');
const { runInNewContext } = require('node:vm');

const read = file => readFileSync(join(__dirname, '../../main/resources/aethric', file), 'utf8');
const { readdirSync } = require('node:fs');
const chunk = p => read('bundles/' + readdirSync(join(__dirname, '../../main/resources/aethric/bundles')).find(f => f.startsWith(p + '-') && f.endsWith('.js')));
const quick = read('giga-quickhacks.js');
const itemSource = chunk('itemids');
const avalonSource = chunk('avalon');
const itemGlobals = itemSource.split('//GIGA: END OF GLOBALS')[0];
const globals = read('../../kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt')
    .split('GIGA_GLOBALS_JS = """')[1].split('"""')[0];
const plain = value => JSON.parse(JSON.stringify(value));

// Names inside the Quick Hacks closure the tests call directly.
const EXPOSED = ['buildQuestsTab', 'buildAutomationTab', 'npcQuestActions', 'itemTaskName', 'parseItemObjectives',
    'dropSources', 'shopBuyRequest', 'findShopOffer', 'chooseQuestObjective', 'makeQuestTravel', 'questTravelStep',
    'rememberShop', 'findItemSources', 'startAllTownsTour', 'stopAllTownsTour', 'allTownsTourStatus', 'itemSourceLine', 'catalogSummary', 'planUpgrade', 'upgradeCostText', 'findClickableByText', 'chooseJunk', 'pickAstralNode', 'pickNextJob', 'pickBuildable', 'pickGuildAccepts', 'trackFights', 'mobScore', 'freezeGuardCheck', 'buildFiltersTab', 'performArena',
    'performAutoHeal', 'performContinue', 'sessionXp', 'performExpPotion', 'tryBattlePotion', 'losingMobs', 'forgetMobStats', 'xpRegionTooHard', 'homeWallet', 'performStoryDismantle', 'noteBattleTurn', 'battleLogAll', 'battleLogCsv', 'monsterSearch', 'watchNameScan', 'winChance', 'updateWinChance', 'setFightModel', 'battleExportParts', 'markBattlesCopied', 'battlesToCopy', 'mapMobChance', 'foeSizeEstimate', 'sendBattleLog', 'battleLogSendStatus', 'battleLogServerChanged',
    'upgradePath', 'upgradeCandidates', 'battleLogRecent', 'regionStats', 'heroStatsWith', 'gearGain', 'blendWeight', 'planUpgrades', 'noteSmithState', 'doUpgradeStep', 'loadUpgradePlan', 'planDetailText',
    'chooseUpgradeActions', 'notePlanProtected', 'pickDismantle', 'dismantleItems', 'protectedUuids', 'chooseJunk', 'upgradeCheck', 'upgradeNextCheckAt',
    'startUpgradeTrip', 'advanceUpgradeTrip', 'autoUpgradeState', 'performPotionRefill', 'syncAutoUpgrade', 'performAutoUpgrade', 'upgradeContextFor'];

function element() {
    return {
        children: [], style: {}, textContent: '', className: '', id: '',
        classList: { add() {}, remove() {}, toggle() {}, contains() { return false; } },
        appendChild(child) { this.children.push(child); return child; },
        replaceChildren() { this.children = []; },
        addEventListener(event, fn) { this[event] = fn; },
        getAttribute(name) { return this[name]; },
        setAttribute(name, value) { this[name] = value; },
        getClientRects() { return [1]; }
    };
}

function game(storage = {}) {
    const toast = element();
    const bar = element();
    const timers = [];
    let nextTimer = 1;
    const document = {
        readyState: 'loading', head: element(), body: element(), addEventListener() {},
        createElement: element, createEvent: () => ({ initEvent() {} }),
        getElementsByClassName: () => [],
        getElementById: id => ({ 'giga-qh-toast': toast, 'giga-right-bar': bar, 'giga-quickhacks-style': true })[id] ||
            document.body.children.find(c => c && c.id === id) || null,
        querySelector: () => null, querySelectorAll: () => []
    };
    const window = {};
    const clock = { now: 10000 };
    const context = {
        window, document, console: { log() {}, warn: console.warn },
        Date: { now: () => clock.now },
        localStorage: { setItem(k, v) { storage[k] = v; }, getItem: k => (k in storage ? storage[k] : null) },
        setTimeout(fn, ms) { timers.push({ id: nextTimer, fn, ms, cleared: false }); return nextTimer++; },
        clearTimeout(id) { const t = timers.find(x => x.id === id); if (t) t.cleared = true; },
        clearInterval() {}, setInterval() { return 0; }
    };
    const expose = EXPOSED.map(n => n + ': typeof ' + n + " === 'function' ? " + n + ' : null').join(', ');
    const exposed = quick.replace('if (document.readyState ===',
        'window.syncQuests = syncAutoQuests; window.questTick = autoQuestTick; window.__qm = { ' + expose + ' }; ' +
        "window.tourTick = typeof allTownsTourTick === 'function' ? allTownsTourTick : null; window.fishTick = autoFisherTick; window.battleTick = autoBattleTick; window.dungeonTick = typeof dungeonTick === 'function' ? dungeonTick : function () {}; window.equipTick = typeof autoEquipTick === 'function' ? autoEquipTick : null; window.syncEquip = typeof syncAutoEquip === 'function' ? syncAutoEquip : null; window.junkTick = typeof autoJunkTick === 'function' ? autoJunkTick : null; window.upkeepTick = typeof upkeepTick === 'function' ? upkeepTick : null; window.syncUpkeep = typeof syncUpkeep === 'function' ? syncUpkeep : null; window.syncJunk = typeof syncAutoJunk === 'function' ? syncAutoJunk : null; window.filtersTab = buildFiltersTab; " +
        'if (document.readyState ===');
    runInNewContext(globals, context);
    runInNewContext(exposed, context);
    runInNewContext(itemGlobals, context);
    return { window, document, toast, bar, clock, timers, context, storage };
}

function questGame(storage) {
    const state = game(storage);
    const { window } = state;
    const calls = [];
    const store = { metaHints: [], questgivers: {}, conversationOpen: false, focusedQuestgiver: null };
    const responses = {};
    const bridge = {
        storyStore: store, gameContext: { tracked_quest: null },
        endpoints: { tracker: 'tracker', npc: 'npc', storyList: 'storyList', story: 'story', map: 'map',
            towns: 'towns', codex: 'codex', shopkeeper: 'shopkeeper', guild: 'guild' },
        openQuestgiver(uuid) {
            calls.push(['open', uuid]);
            store.conversationOpen = true;
            store.focusedQuestgiver = store.questgivers[uuid] || null;
        },
        get(url, params) {
            calls.push(['get', url, params]);
            const key = 'GET ' + url;
            let response = responses[key];
            if (typeof response === 'function') response = response(params);
            if (response && typeof response.then === 'function') return response;
            return Promise.resolve(response || { success: true, result: {} });
        },
        post(url, params) {
            calls.push(['post', url, params]);
            let response = responses['POST ' + url + ' ' + (params && params.action)];
            if (typeof response === 'function') response = response(params);
            return Promise.resolve(response || { success: true });
        },
        refreshStory() { calls.push(['story']); return Promise.resolve({ success: true }); }
    };
    let mobs = [];
    let npcs = [];
    let hero = { x: 0, y: 0 };
    const towns = { loton: { uuid: 'loton', name: 'Loton', tier: 1, x: 194, y: 260 } };
    const api = {
        origin: () => ({ x: hero.x, y: hero.y }),
        hero: () => window.currentUser,
        mobs: () => mobs,
        npcs: () => npcs,
        teleportTo(loc) { calls.push(['tp', loc.x, loc.y]); hero = { x: loc.x, y: loc.y }; return true; },
        walkInstant: true,
        moving: () => false,
        walkTo(loc) {
            calls.push(['walk', loc.x, loc.y]);
            if (api.walkResult && api.walkResult(loc) === false) return false;
            if (api.walkInstant) hero = { x: loc.x, y: loc.y };
            return true;
        },
        scan() { calls.push(['scan']); },
        refresh(cb) { calls.push(['refresh']); cb && cb(); },
        engage(id, ok, fail) { calls.push(['engage', id]); api.lastEngage = { id, ok, fail }; },
        enterTown(uuid, walkOnly) { calls.push(['enterTown', uuid, !!walkOnly]); return api.canEnterTown !== false; },
        townTile: uuid => (towns[uuid] ? { x: towns[uuid].x, y: towns[uuid].y } : null),
        towns: () => Object.values(towns),
        regionCenter(uuid) { return ({ reg1: { x: 15, y: 35 }, reg2: { x: 50, y: 60 } })[uuid] || null; },
        regionsNamed(names) { return (names || []).map(n => ({ 'Region One': 'reg1', 'Region Two': 'reg2' })[n]).filter(Boolean); },
        regionBounds: () => [],
        chests: () => []
    };
    window.gigaQuestBridge = bridge;
    window.gigaSceneApi = api;
    window.currentUser = { tier: 10, gold: 1000, hp: 100, current_hp: 100, mana: 100, current_mana: 100 };
    window.autoQuest = true;
    async function flush() { for (let i = 0; i < 8; i++) await Promise.resolve(); }
    async function run(ticks, step = 1000) {
        for (let i = 0; i < ticks; i++) { state.clock.now += step; window.questTick(); await flush(); }
    }
    return { ...state, calls, store, responses, bridge, api, flush, run, towns,
        setMobs(next) { mobs = next; }, setNpcs(next) { npcs = next; },
        moveHero(x, y) { hero = { x, y }; }, hero: () => hero };
}

function fakeTown(window, calls, uuid = 'loton', npcs = [], shops = []) {
    const town = {
        town: { uuid },
        townState: { npcs, adventurers: npcs.adventurers || [] },
        leave() { calls.push(['leave']); window.gigaTown = null; window.gigaTownApi = null; }
    };
    window.gigaTown = town;
    window.gigaTownApi = { uuid: () => uuid, loaded: () => true, shops: () => shops, leave: () => town.leave() };
    return town;
}

function trackerSync(quests) {
    return { success: true, result: { quests: [{ heading: 'Quests', quests: quests.map(q => ({ type: 'quest', quest: q })) }] } };
}

module.exports = { read, quick, itemSource, avalonSource, plain, element, game, questGame, fakeTown, trackerSync, runInNewContext };
