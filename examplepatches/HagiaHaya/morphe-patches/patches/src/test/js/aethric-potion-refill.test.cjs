// Run with node --test patches/src/test/js/aethric-potion-refill.test.cjs
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const { join } = require('node:path');
const { runInNewContext } = require('node:vm');

const read = file => readFileSync(join(__dirname, '../../main/resources/aethric', file), 'utf8');
const { readdirSync } = require('node:fs');
const chunk = p => read('bundles/' + readdirSync(join(__dirname, '../../main/resources/aethric/bundles')).find(f => f.startsWith(p + '-') && f.endsWith('.js')));
const quick = read('giga-quickhacks.js');
const common = chunk('common');
const avalon = chunk('avalon');
const itemGlobals = chunk('itemids').split('//GIGA: END OF GLOBALS')[0];
const globals = read('../../kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt')
    .split('GIGA_GLOBALS_JS = """')[1].split('"""')[0];

const HOOKS = `window.gigaRefillTest = {
    key: potionIconKey, held: heldPotionCount, goals: activePotionRefillGoals,
    qty: purchaseQuantity, tick: autoRefillTick, sync: syncAutoRefill,
    battle: doStartBattle, walk: performWalk, gather: performGather,
    fish: performAutoFish, heal: performAutoHeal,
    state: function () { return refill; }
}; if (document.readyState ===`;

function element() {
    return {
        children: [], style: {}, textContent: '',
        classList: { add() {}, remove() {}, toggle() {}, contains() { return false; } },
        appendChild(el) { this.children.push(el); }, replaceChildren() { this.children = []; },
        addEventListener(event, fn) { this[event] = fn; },
        getAttribute(name) { return this[name]; }, setAttribute(name, value) { this[name] = value; }
    };
}

function game(storage = {}, options = {}) {
    const toast = element();
    const elements = options.elements || {};
    const document = {
        readyState: 'loading', head: element(),
        addEventListener() {}, createElement: element,
        createEvent: () => ({ initEvent() {} }), getElementsByClassName: () => [],
        getElementById: id => ({
            'giga-qh-toast': toast,
            'giga-quickhacks-style': true,
            ...elements
        })[id] || null,
        querySelector: sel => (options.querySelector ? options.querySelector(sel) : null),
        querySelectorAll: () => []
    };
    const window = {};
    const clock = { now: 10000 };
    const context = {
        window, document, console: { log() {}, warn: console.warn },
        Date: { now: () => clock.now },
        localStorage: { setItem(k, v) { storage[k] = v; }, getItem: k => storage[k] },
        setTimeout() {}, clearTimeout() {}
    };
    runInNewContext(globals, context);
    runInNewContext(quick.replace('if (document.readyState ===', HOOKS), context);
    runInNewContext(itemGlobals, context);
    return { window, toast, clock, context, document, hooks: window.gigaRefillTest };
}

function refillWorld(options = {}) {
    const state = game({}, options.docOptions || {});
    const { window, hooks, clock, toast } = state;
    const calls = [];
    window.autoPotionRefill = true;
    window.potionRefillHealth = options.healthTier || 'x';
    window.potionRefillHealthLow = options.healthLow != null ? options.healthLow : 20;
    window.potionRefillHealthKeep = options.healthKeep != null ? options.healthKeep : 60;
    window.potionRefillMana = options.manaTier || 'off';
    window.potionRefillManaLow = options.manaLow != null ? options.manaLow : 10;
    window.potionRefillManaKeep = options.manaKeep != null ? options.manaKeep : 20;
    const player = {
        loading: false,
        inventory: options.inventory || [],
        user: { gold: options.gold != null ? options.gold : 1000 }
    };
    window.gigaPlayer = player;
    const market = {
        shop: null,
        loading: false,
        user: { gold: options.marketGold != null ? options.marketGold : player.user.gold },
        closeShop() { calls.push(['closeShop']); market.shop = null; },
        gigaBuy(item, qty, cb) {
            calls.push(['buy', item.id, qty]);
            if (options.failBuy) { cb(false); return; }
            if (options.failFirstBuys > 0) { options.failFirstBuys--; cb(false); return; }
            market.user.gold -= qty * Number(item.price || 0);
            if (options.updateInventory) options.updateInventory(player.inventory, item, qty);
            cb(true);
        }
    };
    window.gigaMarket = market;
    const marketShop = {
        uuid: 'market-1',
        inventory: options.marketInventory || []
    };
    let townUuid = options.startTown || null;
    let townLoaded = options.townLoaded !== undefined ? options.townLoaded : true;
    const shops = options.shops || [{ uuid: 'market-1', name: 'Market', shop_type: 0, type: 'building' }];
    let leaveCount = 0;
    let goToTownCount = 0;
    const sceneApi = {
        origin: () => ({ x: 0, y: 0 }),
        mob: () => ({ x: 0, y: 0 }),
        hero: () => player.user,
        chests: () => [],
        hasChest: () => false,
        openChest() {},
        engage() {},
        goToTown(uuid, ok, fail) {
            goToTownCount += 1;
            calls.push(['goToTown', uuid]);
            const pick = v => (typeof v === 'function' ? v(uuid) : v);
            if (pick(options.failGoToTown)) { fail && fail(); return; }
            if (pick(options.deferGoToTown)) { sceneApi.pendingOk = ok; return; }
            townUuid = uuid;
            townLoaded = !options.arriveUnloaded;
            window.gigaTownApi = makeTownApi();
            if (ok) ok();
        }
    };
    function makeTownApi() {
        return {
            uuid: () => townUuid,
            loaded: () => townLoaded,
            shops: () => (options.shopsByTown && options.shopsByTown[townUuid]) || shops,
            openShop(shop) {
                calls.push(['openShop', shop.uuid]);
                market.shop = { ...marketShop, uuid: shop.uuid };
            },
            leave() {
                leaveCount += 1;
                calls.push(['leave']);
                townUuid = null;
                window.gigaTownApi = null;
            }
        };
    }
    if (!options.noScene) window.gigaSceneApi = sceneApi;
    if (options.startTown) window.gigaTownApi = makeTownApi();
    function runTicks(count, step) {
        let ticks = 0;
        const limit = count || 40;
        while (ticks < limit) {
            if (count == null && !window.gigaRefillActive) break;
            clock.now += step != null ? step : 1000;
            hooks.tick();
            ticks += 1;
        }
        return ticks;
    }
    return {
        ...state, window, hooks, clock, toast, calls, player, market, sceneApi,
        runTicks,
        setTownLoaded(value) { townLoaded = value; },
        get leaveCount() { return leaveCount; },
        get goToTownCount() { return goToTownCount; }
    };
}

test('saved profile keeps Potion Refill settings and fresh defaults are off', () => {
    const storage = {};
    const { window } = game(storage);
    assert.equal(window.autoPotionRefill, false);
    assert.equal(window.potionRefillHealth, 'off');
    assert.equal(window.potionRefillMana, 'off');
    assert.equal(window.potionRefillHealthLow, 10);
    assert.equal(window.potionRefillHealthKeep, 20);
    assert.equal(window.potionRefillManaLow, 10);
    assert.equal(window.potionRefillManaKeep, 20);
    window.autoPotionRefill = true;
    window.potionRefillHealth = 'x';
    window.potionRefillHealthLow = 30;
    window.potionRefillHealthKeep = 70;
    window.potionRefillMana = 'small';
    window.potionRefillManaLow = 15;
    window.potionRefillManaKeep = 45;
    window.saveProfile();
    const { window: next } = game(storage);
    assert.equal(next.autoPotionRefill, true);
    assert.equal(next.potionRefillHealth, 'x');
    assert.equal(next.potionRefillHealthLow, 30);
    assert.equal(next.potionRefillHealthKeep, 70);
    assert.equal(next.potionRefillMana, 'small');
    assert.equal(next.potionRefillManaLow, 15);
    assert.equal(next.potionRefillManaKeep, 45);
});

test('potion icons map to stable tier and kind keys', () => {
    const { hooks } = game();
    assert.equal(hooks.key('https://cdn/x/img/useables/x_health_potion.png?v=2'), 'x_health');
    assert.equal(hooks.key('img/useables/super_mana_potion.png'), 'super_mana');
    assert.equal(hooks.key('img/useables/small_health_potion.png'), 'small_health');
    assert.equal(hooks.key('img/useables/greater_mana_potion.png'), 'greater_mana');
    assert.equal(hooks.key('img/useables/large_health_potion.png'), 'large_health');
    assert.equal(hooks.key('img/items/gold.png'), null);
    assert.equal(hooks.key(null), null);
});

test('held potion count sums matching stacks only', () => {
    const { hooks } = game();
    const inventory = [
        { icon: 'img/useables/x_health_potion.png', count: 3 },
        { icon: 'img/useables/x_health_potion.png', count: 2 },
        { icon: 'img/useables/x_mana_potion.png', count: 9 },
        { icon: 'img/items/gold.png', count: 500 },
        { icon: 'img/useables/x_health_potion.png', count: 0 }
    ];
    assert.equal(hooks.held(inventory, 'x_health'), 5);
    assert.equal(hooks.held(inventory, 'x_mana'), 9);
    assert.equal(hooks.held(inventory, 'small_mana'), 0);
    assert.equal(hooks.held(null, 'x_health'), 0);
});

test('potion refill goals honor tiers and clamp Keep At to Refill Below', () => {
    const { window, hooks } = game();
    assert.deepEqual(JSON.parse(JSON.stringify(hooks.goals())), []);
    window.potionRefillHealth = 'x';
    window.potionRefillHealthLow = 20;
    window.potionRefillHealthKeep = 60;
    assert.deepEqual(JSON.parse(JSON.stringify(hooks.goals())), [
        { key: 'x_health', name: 'X Health Potion', low: 20, keep: 60 }
    ]);
    window.potionRefillMana = 'small';
    window.potionRefillManaLow = 15;
    window.potionRefillManaKeep = 5;
    assert.deepEqual(JSON.parse(JSON.stringify(hooks.goals())), [
        { key: 'x_health', name: 'X Health Potion', low: 20, keep: 60 },
        { key: 'small_mana', name: 'Small Mana Potion', low: 15, keep: 15 }
    ]);
    window.potionRefillHealth = 'off';
    window.potionRefillManaLow = 0;
    assert.deepEqual(JSON.parse(JSON.stringify(hooks.goals())), []);
});

test('purchase quantity clamps to need, stock and gold', () => {
    const { hooks } = game();
    assert.equal(hooks.qty(30, { quantity: 10, price: 5 }, 100), 10);
    assert.equal(hooks.qty(3, { quantity: 10, price: 5 }, 14), 2);
    assert.equal(hooks.qty(5, null, 100), 0);
    assert.equal(hooks.qty(5, { quantity: 0, price: 5 }, 100), 0);
    assert.equal(hooks.qty(5, { quantity: 5, price: 0 }, 100), 0);
    assert.equal(hooks.qty(7, { quantity: 50, price: 10 }, 40), 4);
    assert.equal(hooks.qty(4, { price: 10 }, 40), 4);
});


const X_HEALTH = 'img/useables/x_health_potion.png';
const SMALL_MANA = 'img/useables/small_mana_potion.png';

function healthPotionItem(id = 'i1', quantity = 10, price = 5) {
    return { id, type: 'useable', icon: X_HEALTH, quantity, price, name: 'X Health Potion' };
}

test('world-map refill travels to Origin Town, buys stock and leaves', () => {
    const state = refillWorld({
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)],
        marketGold: 100
    });
    const { window, hooks, toast, calls, runTicks } = state;
    state.clock.now += 1000;
    hooks.tick();
    assert.equal(window.gigaRefillActive, true);
    assert.deepEqual(calls[0], ['goToTown', 'home']);
    runTicks();
    assert.equal(window.gigaRefillActive, false);
    assert.equal(hooks.state(), null);
    assert.deepEqual(calls.map(c => c[0]), ['goToTown', 'openShop', 'buy', 'closeShop', 'leave']);
    assert.deepEqual(calls[2], ['buy', 'i1', 10]);
    assert.match(toast.textContent, /Refilled 10 X Health Potion/);
    assert.match(toast.textContent, /Short on X Health Potion \(45 short\)/);
});

test('already in Origin Town opens the Market without teleporting and stays in town', () => {
    const state = refillWorld({
        startTown: 'home', healthLow: 10, healthKeep: 30,
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 30, 5)],
        marketGold: 200
    });
    const { window, toast, calls, runTicks } = state;
    state.clock.now += 1000;
    state.hooks.tick();
    runTicks();
    assert.equal(window.gigaRefillActive, false);
    assert.equal(state.goToTownCount, 0);
    assert.equal(state.leaveCount, 0);
    assert.deepEqual(calls, [['openShop', 'market-1'], ['buy', 'i1', 25], ['closeShop']]);
    assert.equal(toast.textContent, 'Refilled 25 X Health Potion');
    assert.ok(window.gigaTownApi, 'stays in the town');
});

test('leaving another town comes before travelling to Origin Town', () => {
    const state = refillWorld({
        startTown: 'loton', healthLow: 10, healthKeep: 10,
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)],
        marketGold: 100
    });
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks();
    const kinds = state.calls.map(c => c[0]);
    assert.equal(kinds[0], 'leave');
    assert.ok(kinds.indexOf('goToTown') > 0);
    assert.equal(state.leaveCount, 2);
    assert.match(state.toast.textContent, /Refilled 5 X Health Potion/);
    assert.equal(state.window.gigaRefillActive, false);
});

test('triggers below Refill Below and tops up other goals below Keep At', () => {
    const state = refillWorld({
        healthLow: 20, healthKeep: 60, manaTier: 'small', manaLow: 10, manaKeep: 20,
        inventory: [
            { icon: X_HEALTH, count: 20 },
            { icon: SMALL_MANA, count: 15 }
        ],
        marketInventory: [
            healthPotionItem('h1', 5, 5),
            { id: 'm1', type: 'useable', icon: SMALL_MANA, quantity: 10, price: 2, name: 'Small Mana Potion' }
        ],
        marketGold: 1000
    });
    state.clock.now += 1000;
    state.hooks.tick();
    assert.equal(state.window.gigaRefillActive, false, 'at the low-water mark nothing starts');
    assert.deepEqual(state.calls, []);

    state.player.inventory[0].count = 19;
    state.clock.now += 1000;
    state.hooks.tick();
    assert.equal(state.window.gigaRefillActive, true);
    state.runTicks();
    const buys = state.calls.filter(c => c[0] === 'buy');
    assert.deepEqual(buys, [['buy', 'h1', 5], ['buy', 'm1', 5]]);
    assert.match(state.toast.textContent, /Refilled 5 X Health Potion, 5 Small Mana Potion/);
});

test('shortfall clamps to stock and gold, reports once and backs off', () => {
    const state = refillWorld({
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)],
        marketGold: 15
    });
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks();
    assert.deepEqual(state.calls.filter(c => c[0] === 'buy'), [['buy', 'i1', 3]]);
    assert.match(state.toast.textContent, /Refilled 3 X Health Potion/);
    assert.match(state.toast.textContent, /Short on X Health Potion \(52 short\)/);
    assert.equal(state.window.gigaRefillActive, false);

    // A second tick at the same time must not start another trip.
    state.clock.now += 1000;
    state.hooks.tick();
    assert.equal(state.window.gigaRefillActive, false);
    assert.equal(state.goToTownCount, 1);

    state.clock.now += 300000;
    state.hooks.tick();
    assert.equal(state.window.gigaRefillActive, true);
    assert.equal(state.goToTownCount, 2);
});

test('does not start in battle or while fishing', () => {
    const state = refillWorld({
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)]
    });
    state.window.inBattle = true;
    state.clock.now += 1000;
    state.hooks.tick();
    assert.equal(state.window.gigaRefillActive, false);
    state.window.inBattle = false;
    state.context.document.querySelector = sel => (sel === '.fishing' ? element() : null);
    state.clock.now += 1000;
    state.hooks.tick();
    assert.equal(state.window.gigaRefillActive, false);
    assert.deepEqual(state.calls, []);
});

test('reports a missing Market in Origin Town and clears the active flag', () => {
    const state = refillWorld({
        startTown: 'home',
        shops: [
            { uuid: 'home:house', name: 'Home', type: 'building' },
            { uuid: 'b-1', name: 'Bestiary', shop_type: 2, type: 'building' },
            { uuid: 'b-2', name: 'Residence', shop_type: 20, type: 'building' },
            { uuid: 'home:house', name: 'Your Home', type: 23 }
        ],
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)]
    });
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks();
    assert.equal(state.window.gigaRefillActive, false);
    assert.equal(state.hooks.state(), null);
    assert.match(state.toast.textContent, /No Market in Origin Town/);
    assert.equal(state.leaveCount, 0);
});

test('finds the Shop building that sells potions in a live Origin Town layout', () => {
    // Shape read from a live game: the potion seller is the player's Shop building (shop_type 0),
    // static town shops carry a numeric type and no shop_type, Your Home is type 23.
    const state = refillWorld({
        startTown: 'home',
        shops: [
            { uuid: 'home:house', name: 'Home', type: 'building' },
            { uuid: 'home:building_J5BMN_', name: 'Sklep GremlinPL', shop_type: 0, type: 'building' },
            { uuid: 'home:building_pfwi9E', name: 'Bestiariusz', shop_type: 2, type: 'building' },
            { uuid: 'home:building_xrgEvX', name: 'Placówka Handlowa', shop_type: 24, type: 'building' },
            { uuid: 'home:building_HEOHe6', name: 'Rezydencja', shop_type: 20, type: 'building' },
            { uuid: 'home:house', name: 'Twój Dom', type: 23 }
        ],
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 100, 5)]
    });
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks();
    assert.deepEqual(state.calls.filter(c => c[0] === 'openShop'), [['openShop', 'home:building_J5BMN_']]);
    assert.deepEqual(state.calls.filter(c => c[0] === 'buy'), [['buy', 'i1', 55]]);
    assert.equal(state.window.gigaRefillActive, false);
    assert.doesNotMatch(state.toast.textContent, /No Market/);
});

test('a static town shop with numeric type 0 and a type 40 market also count as markets', () => {
    for (const shop of [{ uuid: 'loton:store', name: 'General Store', type: 0 },
        { uuid: 'm40', name: 'Market', shop_type: 40, type: 'building' }]) {
        const state = refillWorld({
            startTown: 'home',
            shops: [{ uuid: 'home:house', name: 'Your Home', type: 23 }, shop],
            inventory: [{ icon: X_HEALTH, count: 5 }],
            marketInventory: [healthPotionItem('i1', 100, 5)]
        });
        state.clock.now += 1000;
        state.hooks.tick();
        state.runTicks();
        assert.deepEqual(state.calls.filter(c => c[0] === 'openShop'), [['openShop', shop.uuid]]);
    }
});

test('off toggle does no work', () => {
    const state = refillWorld({
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)]
    });
    state.window.autoPotionRefill = false;
    state.clock.now += 1000;
    state.hooks.tick();
    assert.equal(state.window.gigaRefillActive, false);
    assert.deepEqual(state.calls, []);
});

test('a stuck town entry times out and clears the active flag', () => {
    const state = refillWorld({
        deferGoToTown: true,
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)]
    });
    state.clock.now += 1000;
    state.hooks.tick();
    assert.equal(state.window.gigaRefillActive, true);
    state.runTicks(25, 1000);
    assert.equal(state.window.gigaRefillActive, false);
    assert.match(state.toast.textContent, /timed out/);
});

test('map automation and healing pause while a refill trip is active', () => {
    const bar = element();
    const mob = { id: 'm1', getAttribute(name) { return name === 'id' ? 'm1' : null; } };
    bar.children.push(mob);
    const state = refillWorld({
        healthLow: 20, healthKeep: 20,
        inventory: [
            { icon: X_HEALTH, count: 0 },
            { id: 'line', action_key: 'fish_basic', count: 2 }
        ],
        docOptions: { elements: { 'giga-right-bar': bar } }
    });
    const { window, hooks, player, sceneApi, calls } = state;
    const actions = [];
    let healCalls = 0;
    let engageCalls = 0;
    let openChestCalls = 0;
    player.useItem = item => actions.push('fish:' + item.id);
    player.useableHealItems = [{ id: 'hp' }];
    player.autoHeal = () => { healCalls += 1; };
    sceneApi.hero = () => ({ current_hp: 50, hp: 100, current_mana: 100, mana: 100, gold: 100 });
    sceneApi.chests = () => [{ id: 'c1', x: 1, y: 1 }];
    sceneApi.openChest = id => { openChestCalls += 1; };
    sceneApi.engage = () => { engageCalls += 1; };
    window.startPosition = [0, 0];
    window.autoWalk = 1;
    window.walkDelay = 100;
    window.lastWalk = 0;
    window.walkFrequency = 0;
    window.autoGather = true;
    window.autoRefresh = true;
    window.autoFisher = true;
    window.autoBattle = true;
    window.activateAutoBattle = true;
    window.autoBattleMinHpPercent = 20;
    window.healBeforeFights = false; // the hero stands at 50% HP here: no waiting for Auto Heal
    window.autoBattleMinManaPercent = 0;
    window.autoBattleQuestOnly = false;
    window.partyBattleType = 0;
    window.shouldPartyBattle = false;
    const destinations = [];
    window.gigaScene = { mapClicked() {}, setDestination(d) { destinations.push(d); } };

    window.gigaRefillActive = true;
    hooks.walk();
    hooks.gather();
    hooks.fish();
    hooks.heal();
    hooks.battle();
    assert.deepEqual(destinations, []);
    assert.equal(openChestCalls, 0);
    assert.deepEqual(actions, []);
    assert.equal(healCalls, 0);
    assert.equal(engageCalls, 0);

    window.gigaRefillActive = false;
    hooks.walk();
    assert.equal(destinations.length, 1);
    hooks.gather();
    assert.equal(openChestCalls, 1);
    hooks.heal();
    assert.equal(healCalls, 1);
    hooks.fish();
    assert.deepEqual(actions, ['fish:line']);
    window.autoFisher = false;
    window.autoGather = false;
    hooks.battle();
    assert.equal(engageCalls, 1);
    assert.equal(calls.filter(c => c[0] === 'buy').length, 0);
});


test('bundles carry the Potion Refill bridge anchors', () => {
    assert.match(common, /window\.gigaMarket = this;/);
    assert.match(common, /window\.gigaMarket === this/);
    assert.match(common, /gigaBuy\(e, t, cb\)/);
    assert.match(avalon, /goToTown: \(uuid, ok, fail\)/);
    assert.match(avalon, /window\.gigaTownApi = \{/);
    assert.match(avalon, /window\.gigaTownApi = null;/);
});

function marketHarness(options = {}) {
    const name = options.cls || 'F$';
    const cls = common.match(new RegExp('let ' + name.replace('$', '\\$') + ' = class extends ne \\{[\\s\\S]*?\\n\\};'))[0];
    const posts = [];
    const events = { play: [], sends: [], refresh: 0, errors: [], messages: [] };
    const context = {
        ne: class {},
        window: {},
        Ou: '',
        pht: '',
        ght: '',
        Ke: '/api/shopkeeper/',
        K: options.K || ((url, body) => {
            posts.push([url, body]);
            return Promise.resolve({ data: { success: true } });
        }),
        ue: { play(name) { events.play.push(name); } },
        Ie: 'refresh-player',
        lt: 'inventory-updated',
        Qe: () => { events.refresh += 1; },
        Ns: '/api/shops/',
        yt: { shop: null }
    };
    const Market = runInNewContext(cls + '\n' + name, context);
    const market = new Market();
    market.shop = { uuid: 'market-1' };
    market.user = { gold: options.gold != null ? options.gold : 100 };
    market.$i18n = { t: text => text };
    market.showError = text => events.errors.push(text);
    market.showMessage = text => events.messages.push(text);
    market.signals = { send: signal => events.sends.push(signal) };
    market.yt = context.yt;
    return { market, context, posts, events };
}

test('Market gigaBuy posts the game buy request and reports success', async () => {
    const { market, context, posts, events } = marketHarness();
    const item = { id: 'i1', name: 'X Health Potion', price: 5, quantity: 10 };
    let result = null;
    await new Promise(resolve => market.gigaBuy(item, 2, ok => { result = ok; resolve(); }));
    assert.equal(result, true);
    assert.deepEqual(JSON.parse(JSON.stringify(posts)), [['/api/shopkeeper/', {
        item_id: 'i1', action: 'buy', quantity: 2, uuid: 'market-1'
    }]]);
    assert.equal(market.loading, false);
    assert.deepEqual(events.play, ['buy']);
    assert.deepEqual(events.sends, ['refresh-player', 'inventory-updated']);
    assert.equal(events.refresh, 1);
    assert.match(events.messages[0], /^Purchased: /);

    market.mounted();
    assert.equal(context.window.gigaMarket, market);
    market.unmounted();
    assert.equal(context.window.gigaMarket, null);
});

test('Market gigaBuy rejects loading, insufficient gold, stock and server failures', async () => {
    const item = { id: 'i1', name: 'X Health Potion', price: 10, quantity: 5 };

    const loading = marketHarness();
    loading.market.loading = true;
    let ok = null;
    loading.market.gigaBuy(item, 1, value => { ok = value; });
    assert.equal(ok, false);
    assert.deepEqual(loading.posts, []);

    const poor = marketHarness({ gold: 15 });
    poor.market.gigaBuy(item, 2, value => { ok = value; });
    assert.equal(ok, false);
    assert.deepEqual(poor.events.errors, ['Insufficient gold']);
    assert.deepEqual(poor.posts, []);

    const stock = marketHarness({ gold: 1000 });
    stock.market.gigaBuy(item, 6, value => { ok = value; });
    assert.equal(ok, false);
    assert.deepEqual(stock.events.errors, ['Quantity requested exceeds stock available']);
    assert.deepEqual(stock.posts, []);

    const failed = marketHarness({ K: (url, body) => { failed.posts && failed.posts.push([url, body]); return Promise.resolve({ data: { success: false } }); } });
    await new Promise(resolve => failed.market.gigaBuy(item, 1, value => { ok = value; resolve(); }));
    assert.equal(ok, false);
    assert.equal(failed.market.loading, false);

    const threw = marketHarness({ K: () => Promise.reject(new Error('offline')) });
    await new Promise(resolve => threw.market.gigaBuy(item, 1, value => { ok = value; resolve(); }));
    assert.equal(ok, false);
    assert.equal(threw.market.loading, false);
});

test('the Shop (type 0) component exposes the same Market bridge and gigaBuy', async () => {
    const { market, context, posts } = marketHarness({ cls: 'P$', gold: 1000 });
    const item = { id: 'i1', name: 'Small Health Potion', price: 100, quantity: null };
    let result = null;
    await new Promise(resolve => market.gigaBuy(item, 3, ok => { result = ok; resolve(); }));
    assert.equal(result, true);
    assert.deepEqual(JSON.parse(JSON.stringify(posts)), [['/api/shopkeeper/', {
        item_id: 'i1', action: 'buy', quantity: 3, uuid: 'market-1'
    }]]);
    market.mounted();
    assert.equal(context.window.gigaMarket, market);
    market.unmounted();
    assert.equal(context.window.gigaMarket, null);
    const poor = marketHarness({ cls: 'P$', gold: 50 });
    poor.market.gigaBuy(item, 1, ok => { result = ok; });
    assert.equal(result, false);
});

// ---- Fallback: the nearest known town shop that sells the potion (Tour All Towns catalog) ----

function withCatalog(state, shops) {
    state.context.localStorage.setItem('gigaQuestShops', JSON.stringify({ shops }));
    state.sceneApi.townTile = uuid => ({ suddun: { x: 10, y: 0 }, loton: { x: 50, y: 0 }, home: { x: 0, y: 0 } })[uuid] || null;
}
const knownShops = () => ({
    'loton:store': { town: 'loton', townName: 'Loton', name: 'General Store', type: 0, at: 1,
        items: [{ id: 'p-l', icon: X_HEALTH, name: 'X Health Potion', price: 5 }] },
    'suddun:market': { town: 'suddun', townName: 'Suddun', name: 'Market', type: 40, at: 1,
        items: [{ id: 'p-s', icon: X_HEALTH, name: 'X Health Potion', price: 6, quantity: 9 }] },
    'near:bazaar': { town: 'near', townName: 'Near', name: 'Bazaar', type: 10, at: 1, items: [{ icon: X_HEALTH, price: 1 }] },
    trader: { town: null, trader: true, type: 0, at: 1, items: [{ icon: X_HEALTH, price: 1 }] }
});

test('no Market in Origin Town: refill buys at the nearest known town shop selling the potion', () => {
    const state = refillWorld({
        startTown: 'home',
        shopsByTown: {
            home: [{ uuid: 'home:house', name: 'Your Home', type: 23 }],
            suddun: [{ uuid: 'suddun:market', name: 'Market', shop_type: 40, type: 'building' }]
        },
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('p-s', 9, 6)]
    });
    withCatalog(state, knownShops());
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks();
    const { calls, toast, window } = state;
    assert.equal(window.gigaRefillActive, false);
    assert.deepEqual(calls.map(c => c[0] + (c[1] ? ':' + c[1] : '')).filter(c => !c.startsWith('buy')),
        ['leave', 'goToTown:suddun', 'openShop:suddun:market', 'closeShop', 'leave']);
    assert.ok(calls.some(c => c[0] === 'buy' && c[1] === 'p-s'));
    assert.match(toast.textContent, /Refilled 9 X Health Potion/);
});

test('an Origin Town that cannot be entered (or never opens) falls back the same way', () => {
    for (const option of ['failGoToTown', 'deferGoToTown']) {
        const state = refillWorld({
            [option]: uuid => uuid === 'home',
            shopsByTown: { suddun: [{ uuid: 'suddun:market', name: 'Market', shop_type: 40, type: 'building' }] },
            inventory: [{ icon: X_HEALTH, count: 5 }],
            marketInventory: [healthPotionItem('p-s', 9, 6)]
        });
        withCatalog(state, knownShops());
        state.clock.now += 1000;
        state.hooks.tick();
        state.runTicks(40, 1000);
        assert.equal(state.window.gigaRefillActive, false, option);
        assert.deepEqual(state.calls.filter(c => c[0] === 'goToTown').map(c => c[1]), ['home', 'suddun'], option);
        assert.ok(state.calls.some(c => c[0] === 'buy' && c[1] === 'p-s'), option);
    }
});

test('the fallback never uses traders or Bazaars, and is tried once per trip', () => {
    const shops = knownShops();
    delete shops['loton:store'];
    delete shops['suddun:market'];
    const state = refillWorld({
        startTown: 'home',
        shops: [{ uuid: 'home:house', name: 'Your Home', type: 23 }],
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)]
    });
    withCatalog(state, shops);
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks();
    assert.equal(state.window.gigaRefillActive, false);
    assert.match(state.toast.textContent, /No Market in Origin Town/);
    assert.equal(state.calls.filter(c => c[0] === 'goToTown').length, 0);

    const again = refillWorld({
        failGoToTown: true,
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('p-s', 9, 6)]
    });
    withCatalog(again, knownShops());
    again.clock.now += 1000;
    again.hooks.tick();
    again.runTicks(40, 1000);
    assert.equal(again.window.gigaRefillActive, false);
    assert.deepEqual(again.calls.filter(c => c[0] === 'goToTown').map(c => c[1]), ['home', 'suddun'], 'one fallback, no loop');
    assert.match(again.toast.textContent, /Could not enter Suddun/);
});

test('the fallback enters its town with the map bridge enterTown when it has one', () => {
    const state = refillWorld({
        startTown: 'home',
        shopsByTown: {
            home: [{ uuid: 'home:house', name: 'Your Home', type: 23 }],
            suddun: [{ uuid: 'suddun:market', name: 'Market', shop_type: 40, type: 'building' }]
        },
        deferGoToTown: uuid => uuid !== 'home', // the refresh callback goToTown waits for never comes
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('p-s', 9, 6)]
    });
    withCatalog(state, knownShops());
    const goTo = state.sceneApi.goToTown;
    state.sceneApi.enterTown = uuid => {
        state.calls.push(['enterTown', uuid]);
        goTo.call(state.sceneApi, 'home'); // mounts a town...
        state.window.gigaTownApi = Object.assign({}, state.window.gigaTownApi, { uuid: () => uuid,
            shops: () => [{ uuid: 'suddun:market', name: 'Market', shop_type: 40, type: 'building' }] });
        return true;
    };
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks(40, 1000);
    assert.ok(state.calls.some(c => c[0] === 'enterTown' && c[1] === 'suddun'));
    assert.ok(state.calls.some(c => c[0] === 'buy' && c[1] === 'p-s'));
    assert.equal(state.window.gigaRefillActive, false);
});

test('Origin Town is entered with the map bridge enterTown when there is one', () => {
    const state = refillWorld({
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 10, 5)]
    });
    const goTo = state.sceneApi.goToTown;
    state.sceneApi.enterTown = uuid => { state.calls.push(['enterTown', uuid]); goTo.call(state.sceneApi, uuid); return true; };
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks();
    assert.equal(state.calls[0][0] + ':' + state.calls[0][1], 'enterTown:home');
    assert.ok(state.calls.some(c => c[0] === 'buy'));
    assert.equal(state.window.gigaRefillActive, false);
});

test('an Origin Town shop that does not sell the potion sends the trip to a known shop that does', () => {
    const state = refillWorld({
        startTown: 'home',
        shopsByTown: {
            home: [{ uuid: 'home:building_1', name: 'Shop', shop_type: 0, type: 'building' }],
            suddun: [{ uuid: 'suddun:market', name: 'Market', shop_type: 40, type: 'building' }]
        },
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('p-s', 9, 6)]
    });
    withCatalog(state, knownShops());
    // The home shop opens with no X potions; the Suddun market has them.
    const open = state.window.gigaTownApi.openShop;
    const makeTownApi = () => state.window.gigaTownApi;
    state.window.gigaTownApi.openShop = shop => {
        state.calls.push(['openShop', shop.uuid]);
        state.market.shop = { uuid: shop.uuid, inventory: shop.uuid === 'home:building_1' ? [] : [healthPotionItem('p-s', 9, 6)] };
    };
    state.clock.now += 1000;
    state.hooks.tick();
    state.runTicks(60, 1000);
    assert.ok(state.calls.some(c => c[0] === 'goToTown' && c[1] === 'suddun') || state.calls.some(c => c[0] === 'enterTown' && c[1] === 'suddun'), JSON.stringify(state.calls));
    assert.ok(state.calls.some(c => c[0] === 'buy' && c[1] === 'p-s'));
    assert.equal(state.window.gigaRefillActive, false);
});

test('a buy the shop refused once (seen live right after Auto Junk sold at the same shop) is tried again', () => {
    const state = refillWorld({
        startTown: 'home', healthLow: 10, healthKeep: 30, failFirstBuys: 1,
        inventory: [{ icon: X_HEALTH, count: 5 }],
        marketInventory: [healthPotionItem('i1', 30, 5)],
        marketGold: 200
    });
    const { window, toast, calls, runTicks } = state;
    state.clock.now += 1000;
    state.hooks.tick();
    runTicks();
    assert.equal(window.gigaRefillActive, false);
    assert.deepEqual(calls.filter(c => c[0] === 'buy'), [['buy', 'i1', 25], ['buy', 'i1', 25]]);
    assert.equal(toast.textContent, 'Refilled 25 X Health Potion');
});
