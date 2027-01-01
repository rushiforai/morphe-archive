// Run with node --test patches/src/test/js/aethric-towntour.test.cjs
// Tour All Towns and the Item Finder: shop catalog, recipes, traders, the tour state machine.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { game, plain } = require('./aethric-quest-harness.cjs');

const HERB = [{
    makes: { id: 'herb-potion', name: 'Healing Draught', icon: 'img/useables/draught.png', tier: 3 },
    requires: [{ item: { uuid: 'leaf', name: 'Green Leaf', icon: 'img/materials/leaf.png' }, amount: 2 }],
    has_quantity: true
}];

test('herbalist recipes are stored with their ingredients', () => {
    const { window, storage } = game();
    window.__qm.rememberShop('loton', { uuid: 'herb1', name: 'Herbalist' }, 17, HERB, { townName: 'Loton' });
    const shop = JSON.parse(storage.gigaQuestShops).shops.herb1;
    assert.equal(shop.type, 17);
    assert.equal(shop.townName, 'Loton');
    assert.deepEqual(plain(shop.items), []);
    assert.equal(shop.recipes.length, 1);
    assert.deepEqual(plain(shop.recipes[0].makes), { id: 'herb-potion', name: 'Healing Draught', icon: 'img/useables/draught.png', tier: 3 });
    assert.deepEqual(plain(shop.recipes[0].requires), [{ uuid: 'leaf', name: 'Green Leaf', icon: 'img/materials/leaf.png', amount: 2 }]);
});

test('trader offers are never chosen for buying', () => {
    const { window } = game();
    const catalog = { shops: {
        trader1: { town: null, trader: true, x: 5, y: 6, type: 0, items: [{ id: 7, name: 'Rope', price: 5 }] },
        shop1: { town: 'loton', type: 0, items: [{ id: 7, name: 'Rope', price: 50 }] }
    } };
    const offer = window.__qm.findShopOffer(catalog, { name: 'Rope' });
    assert.equal(offer.shopUuid, 'shop1');
    assert.equal(offer.town, 'loton');
});

function finderCatalog() {
    return { shops: {
        a: { town: 'loton', townName: 'Loton', name: 'Shop', type: 0, at: 1000, items: [{ name: 'Small Health Potion', price: 40 }, { name: 'Rope', price: 5 }] },
        b: { town: 'suddun', townName: 'Suddun', name: 'Market', type: 40, at: 2000, items: [{ name: 'small health potion', price: 25 }] },
        t: { town: null, trader: true, x: 3, y: 4, name: 'Trader', type: 0, at: 3000, items: [{ name: 'Small Health Potion', price: 30 }] },
        h: { town: 'loton', townName: 'Loton', name: 'Herbalist', type: 17, at: 1000, items: [],
            recipes: [{ makes: { name: 'Small Health Potion' }, requires: [{ name: 'Green Leaf', amount: 2 }] }] }
    } };
}

test('item finder lists shops cheapest first, then recipes and drops', () => {
    const { window } = game();
    const drops = { entries: { rat: { name: 'Rat', seeds: 'Field', drops: [{ name: 'Small Health Potion' }] } } };
    const rows = plain(window.__qm.findItemSources(finderCatalog(), drops, 'health pot'));
    assert.deepEqual(rows.map(r => r.kind), ['sold', 'trader', 'sold', 'recipe', 'drop']);
    assert.deepEqual(rows.map(r => r.price || null), [25, 30, 40, null, null]);
    assert.equal(rows[0].townName, 'Suddun');
    assert.equal(rows[1].x, 3);
    assert.deepEqual(rows[3].requires, [{ name: 'Green Leaf', amount: 2 }]);
    assert.equal(rows[4].monster, 'Rat');
    assert.equal(rows[4].seeds, 'Field');
});

test('item finder ignores one-letter queries and caps results at 30', () => {
    const { window } = game();
    assert.deepEqual(plain(window.__qm.findItemSources(finderCatalog(), null, 'r')), []);
    const many = { shops: {} };
    for (let i = 0; i < 40; i++) many.shops['s' + i] = { town: 'loton', type: 0, items: [{ name: 'Rope', price: i + 1 }] };
    const rows = window.__qm.findItemSources(many, null, 'rope');
    assert.equal(rows.length, 30);
    assert.equal(rows[0].price, 1);
    assert.deepEqual(plain(window.__qm.findItemSources(null, null, 'rope')), []);
});

const { questGame, fakeTown } = require('./aethric-quest-harness.cjs');

// A hero at (0, 0), tier 10, Auto Quests off; towns mount as soon as they are entered.
function tourGame(opts = {}) {
    const g = questGame();
    const { window, api, calls, towns, responses } = g;
    window.autoQuest = false;
    towns.suddun = { uuid: 'suddun', name: 'Suddun', tier: 2, x: 50, y: 50 };
    towns.hellfire = { uuid: 'hellfire', name: 'Hellfire', tier: 12, x: 10, y: 10 };
    const shopsByTown = opts.shops || {
        suddun: [{ uuid: 's-shop', name: 'Shop', shop_type: 0 }, { uuid: 's-guild', name: 'Guild', type: 29, level: 5 },
            { uuid: 's-herb', name: 'Herbalist', type: 17 }],
        loton: [{ uuid: 'l-market', name: 'Market', type: 40 }]
    };
    g.mountOnEnter = true;
    api.enterTown = (uuid, walkOnly) => {
        calls.push(['enterTown', uuid, !!walkOnly]);
        if (g.mountOnEnter) fakeTown(window, calls, uuid, [], shopsByTown[uuid] || []);
        return true;
    };
    g.inventories = {
        's-shop': [{ id: 1, name: 'Rope', price: 5 }],
        's-herb': [{ makes: { id: 9, name: 'Draught' }, requires: [{ item: { uuid: 'leaf', name: 'Leaf' }, amount: 2 }] }],
        'l-market': [{ id: 2, name: 'Small Health Potion', price: 20, quantity: 9 }]
    };
    responses['GET shopkeeper'] = params => ({ success: true, result: { inventory: g.inventories[params.uuid] || [] } });
    g.tour = async (ticks, step = 1000) => {
        for (let i = 0; i < ticks; i++) { g.clock.now += step; window.tourTick(); await g.flush(); }
    };
    g.shopGets = () => calls.filter(c => c[0] === 'get' && c[1] === 'shopkeeper').map(c => c[2].uuid);
    g.catalog = () => JSON.parse(g.storage.gigaQuestShops || '{}');
    return g;
}

test('tour teleports into each town nearest first, reads its item shops and ends with a summary', async () => {
    const g = tourGame();
    const { window, calls, toast } = g;
    assert.equal(window.__qm.startAllTownsTour(), true);
    assert.equal(window.gigaTourActive, true);
    await g.tour(30);
    assert.deepEqual(calls.filter(c => c[0] === 'enterTown').map(c => c[1]), ['suddun', 'loton']);
    assert.deepEqual(g.shopGets(), ['s-shop', 's-herb', 'l-market']);
    const shops = g.catalog().shops;
    assert.equal(shops['s-shop'].townName, 'Suddun');
    assert.equal(shops['s-herb'].recipes[0].makes.name, 'Draught');
    assert.equal(shops['l-market'].items[0].price, 20);
    assert.equal(shops['s-guild'], undefined);
    assert.equal(window.gigaTourActive, false);
    assert.equal(toast.textContent, 'Town tour done: 2 towns, 3 shops, 1 recipe');
    assert.equal(window.__qm.allTownsTourStatus(), 'Town tour done: 2 towns, 3 shops, 1 recipe');
    assert.equal(calls.filter(c => c[0] === 'post').length, 0);
});

test('tour walks to the gate when Teleport is off', async () => {
    const g = tourGame({ shops: { suddun: [], loton: [] } });
    const { window, calls } = g;
    window.autoQuestTeleport = false;
    window.__qm.startAllTownsTour();
    await g.tour(30);
    const entered = calls.filter(c => c[0] === 'enterTown');
    assert.deepEqual(entered.map(c => [c[1], c[2]]), [['suddun', true], ['loton', true]]);
    assert.ok(calls.findIndex(c => c[0] === 'walk') < calls.findIndex(c => c[0] === 'enterTown'));
    assert.equal(calls.filter(c => c[0] === 'tp').length, 0);
});

test('a town that never mounts is skipped as failed', async () => {
    const g = tourGame();
    const { window, api, calls, toast } = g;
    const enter = api.enterTown;
    api.enterTown = (uuid, walkOnly) => {
        g.mountOnEnter = uuid !== 'suddun';
        return enter(uuid, walkOnly);
    };
    window.__qm.startAllTownsTour();
    await g.tour(40);
    assert.deepEqual(g.shopGets(), ['l-market']);
    assert.equal(toast.textContent, 'Town tour done: 1 town, 1 shop, 0 recipes (1 town failed)');
    assert.equal(window.gigaTourActive, false);
    assert.ok(calls.filter(c => c[0] === 'enterTown').length === 2);
});

test('a refill trip mid-read makes the tour travel to the town again once', async () => {
    const g = tourGame();
    const { window, calls } = g;
    window.__qm.startAllTownsTour();
    await g.tour(2); // planned, teleported into Suddun
    assert.equal(window.gigaTownApi.uuid(), 'suddun');
    // A potion refill trip takes the hero away and brings him back to the world map.
    window.gigaRefillActive = true;
    window.gigaTownApi.leave();
    await g.tour(20);
    assert.equal(calls.filter(c => c[0] === 'enterTown').length, 1);
    window.gigaRefillActive = false;
    await g.tour(30);
    assert.deepEqual(calls.filter(c => c[0] === 'enterTown').map(c => c[1]), ['suddun', 'suddun', 'loton']);
    assert.ok(g.shopGets().includes('s-herb'));
    assert.equal(window.gigaTourActive, false);
});

test('stop mid-request sends nothing more and clears gigaTourActive', async () => {
    const g = tourGame();
    const { window, responses } = g;
    responses['GET shopkeeper'] = () => new Promise(() => {});
    window.__qm.startAllTownsTour();
    await g.tour(3);
    const sent = g.shopGets().length;
    assert.equal(sent, 1);
    window.__qm.stopAllTownsTour();
    assert.equal(window.gigaTourActive, false);
    await g.tour(30);
    assert.equal(g.shopGets().length, sent);
    assert.equal(window.__qm.allTownsTourStatus(), 'Not running');
});

test('a late shop answer after its timeout is ignored', async () => {
    const g = tourGame();
    const { window, responses } = g;
    let late = null;
    responses['GET shopkeeper'] = params => (params.uuid === 's-shop'
        ? new Promise(r => { late = () => r({ success: true, result: { inventory: [{ id: 1, name: 'Rope', price: 5 }] } }); })
        : { success: true, result: { inventory: g.inventories[params.uuid] || [] } });
    window.__qm.startAllTownsTour();
    await g.tour(3);
    await g.tour(16); // past the 15 s request timeout: the tour moves on to the Herbalist
    assert.ok(g.shopGets().includes('s-herb'));
    late();
    await g.flush();
    assert.equal(g.catalog().shops['s-shop'], undefined);
});

test('auto quests and the other map automation start nothing while the tour runs', async () => {
    const g = tourGame();
    const { window, calls, responses } = g;
    responses['GET shopkeeper'] = () => new Promise(() => {});
    window.__qm.startAllTownsTour();
    await g.tour(3);
    window.autoQuest = true;
    window.syncQuests();
    const before = calls.length;
    await g.run(5);
    assert.equal(calls.length, before);
    const { quick } = require('./aethric-quest-harness.cjs');
    for (const fn of ['performGather', 'performAutoFish', 'performWalk', 'doStartBattle']) {
        const body = quick.split('function ' + fn + '(')[1].split('\n    }\n')[0];
        assert.match(body, /window\.gigaTourActive/, fn + ' must wait while the tour runs');
    }
});

test('towns above the hero tier are left out, and a hero without a position ends the tour', async () => {
    const g = tourGame();
    const { window, calls, api, toast } = g;
    window.__qm.startAllTownsTour();
    await g.tour(30);
    assert.ok(!calls.some(c => c[0] === 'enterTown' && c[1] === 'hellfire'));

    const h = tourGame();
    h.api.origin = () => null;
    h.window.__qm.startAllTownsTour();
    await h.tour(3);
    assert.equal(h.window.gigaTourActive, false);
    assert.equal(h.toast.textContent, 'Town tour: hero position unknown');
});

test('tour reads a trader within 15 tiles once and stores its position', async () => {
    const g = tourGame({ shops: { suddun: [], loton: [] } });
    const { window, api, toast } = g;
    api.traders = () => [{ id: 'trader-near', name: 'Peddler', x: 3, y: 4 }, { id: 'trader-far', name: 'Far', x: 20, y: 0 }];
    g.inventories['trader-near'] = [{ id: 5, name: 'Lantern', price: 12 }];
    g.inventories['trader-far'] = [{ id: 6, name: 'Map', price: 9 }];
    window.__qm.startAllTownsTour();
    await g.tour(30);
    assert.deepEqual(g.shopGets(), ['trader-near']);
    const trader = g.catalog().shops['trader-near'];
    assert.equal(trader.trader, true);
    assert.equal(trader.town, null);
    assert.deepEqual([trader.x, trader.y], [3, 4]);
    assert.equal(trader.items[0].name, 'Lantern');
    assert.match(toast.textContent, /, 1 trader/);
});

test('the map bridge lists traveling traders from the ephemeral layer', () => {
    const { avalonSource, runInNewContext } = require('./aethric-quest-harness.cjs');
    const bridge = avalonSource.match(/    const gigaNode = id =>[\s\S]*?window\.gigaSceneApi = \{[\s\S]*?\n            \};/)[0];
    const gigaSelf = { populations: { ephemeral: { nodes: {
        n1: { entity: { type: 'shop', uuid: 'shop-1', name: 'Peddler', location: [4, 3] } },
        n2: { entity: { type: 'tower', uuid: 'tower-1', location: [1, 1] } },
        n3: { removed: true, entity: { type: 'shop', uuid: 'gone', location: [1, 1] } },
        n4: { entity: { type: 'shop', name: 'No uuid' }, location: { x: 8, y: 9 } }
    } } } };
    const context = { window: { app: { $t: k => k } }, gigaSelf, T: {}, W: { metaHints: [] }, xi: () => true, Ks: () => {},
        j: {}, se: () => 0, pt: () => false, si: () => false, vh: 10 };
    runInNewContext(bridge, context);
    assert.deepEqual(plain(context.window.gigaSceneApi.traders()), [
        { id: 'shop-1', name: 'Peddler', x: 3, y: 4 },
        { id: 'n4', name: 'No uuid', x: 8, y: 9 }
    ]);
});

const rowByLabel = (tab, label) => tab.children.find(row => row.children && row.children[0] && row.children[0].children &&
    row.children[0].children[0] && row.children[0].children[0].textContent === label);

test('quests tab has the tour button and the item finder', async () => {
    const g = tourGame();
    const { window, storage } = g;
    storage.gigaQuestShops = JSON.stringify(finderCatalog());
    const tab = window.__qm.buildQuestsTab();
    const tourRow = rowByLabel(tab, 'Tour All Towns');
    assert.ok(tourRow, 'Tour All Towns row');
    const button = tourRow.children[1];
    assert.equal(button.textContent, 'Start');
    button.click();
    assert.equal(window.gigaTourActive, true);
    assert.equal(button.textContent, 'Stop');
    button.click();
    assert.equal(window.gigaTourActive, false);
    assert.equal(button.textContent, 'Start');

    const finderRow = rowByLabel(tab, 'Item Finder');
    assert.ok(finderRow, 'Item Finder row');
    const input = finderRow.children[1];
    const results = tab.children[tab.children.indexOf(finderRow) + 1];
    g.clock.now = 1000 + 5 * 3600000;
    input.value = 'health';
    input.input();
    const lines = results.children.map(c => c.textContent);
    assert.equal(lines[0], 'small health potion - 25 gold - Market, Suddun (4h ago)');
    assert.equal(lines[1], 'Small Health Potion - 30 gold - trader near 3,4 (4h ago)');
    assert.equal(lines[3], 'Small Health Potion - Herbalist, Loton: needs 2 Green Leaf');
    input.value = 'zzz';
    input.input();
    assert.deepEqual(results.children.map(c => c.textContent), ['No known source for that item.']);
});

test('item source lines for drops and old entries', () => {
    const { window } = game();
    const line = window.__qm.itemSourceLine;
    assert.equal(line({ kind: 'drop', item: 'Tail', monster: 'Rat', seeds: 'Field' }, 0), 'Tail - dropped by Rat (Field)');
    assert.equal(line({ kind: 'drop', item: 'Tail', monster: 'Rat', seeds: '' }, 0), 'Tail - dropped by Rat');
    assert.equal(line({ kind: 'sold', item: 'Rope', price: 5, shop: 'Shop', town: 'loton', at: 0 }, 3 * 86400000), 'Rope - 5 gold - Shop, loton (3d ago)');
    assert.equal(line({ kind: 'sold', item: 'Rope', price: 5, shop: 'Shop', townName: 'Loton', at: 0 }, 60000), 'Rope - 5 gold - Shop, Loton (<1h ago)');
});

// ---- review findings ----------------------------------------------------------------------

test('review: losing the town after a read does not read its shops twice', async () => {
    const g = tourGame();
    const { window, toast } = g;
    window.__qm.startAllTownsTour();
    await g.tour(2); // in Suddun, the Shop is read
    assert.deepEqual(g.shopGets(), ['s-shop']);
    window.gigaRefillActive = true;
    window.gigaTownApi.leave();
    await g.tour(5);
    window.gigaRefillActive = false;
    await g.tour(30);
    assert.deepEqual(g.shopGets(), ['s-shop', 's-herb', 'l-market']);
    assert.equal(toast.textContent, 'Town tour done: 2 towns, 3 shops, 1 recipe');
});

test('review: a later shop read without a town name keeps the one the tour noted', () => {
    const { window, storage } = game();
    window.__qm.rememberShop('loton', { uuid: 'm', name: 'Market' }, 40, [{ id: 1, name: 'Rope', price: 3 }], { townName: 'Loton' });
    window.__qm.rememberShop('loton', { uuid: 'm', name: 'Market' }, 40, [{ id: 1, name: 'Rope', price: 4 }]);
    const shop = JSON.parse(storage.gigaQuestShops).shops.m;
    assert.equal(shop.townName, 'Loton');
    assert.equal(shop.items[0].price, 4);
});

test('review: traders older than a day are dropped and at most 50 are kept', () => {
    const { window, storage, clock } = game();
    const shops = { old: { town: null, trader: true, at: clock.now - 25 * 3600000, items: [] },
        town: { town: 'loton', at: clock.now - 90 * 86400000, items: [] } };
    for (let i = 0; i < 60; i++) shops['t' + i] = { town: null, trader: true, at: clock.now - i * 1000, items: [] };
    storage.gigaQuestShops = JSON.stringify({ shops });
    window.__qm.rememberShop(null, { uuid: 'new', name: 'Peddler' }, 0, [], { trader: true, x: 1, y: 1 });
    const kept = JSON.parse(storage.gigaQuestShops).shops;
    assert.equal(kept.old, undefined);
    assert.ok(kept.town, 'town shops are never pruned');
    assert.ok(kept.new);
    assert.equal(Object.values(kept).filter(s => s.trader).length, 50);
    assert.ok(kept.t0 && !kept.t59);
});

test('review: a refill while the town is still mounting retries the town once', async () => {
    const g = tourGame();
    const { window, calls, toast } = g;
    g.mountOnEnter = false;
    window.__qm.startAllTownsTour();
    await g.tour(2); // teleported, waiting for Suddun to mount
    window.gigaRefillActive = true;
    await g.tour(15);
    window.gigaRefillActive = false;
    g.mountOnEnter = true;
    await g.tour(30);
    assert.deepEqual(calls.filter(c => c[0] === 'enterTown').map(c => c[1]), ['suddun', 'suddun', 'loton']);
    assert.equal(toast.textContent, 'Town tour done: 2 towns, 3 shops, 1 recipe');
});

test('review: a town that cannot be left ends the tour after a few tries', async () => {
    const g = tourGame({ shops: { suddun: [], loton: [] } });
    const { window, calls, api, toast } = g;
    const enter = api.enterTown;
    api.enterTown = (uuid, walkOnly) => {
        const ok = enter(uuid, walkOnly);
        window.gigaTownApi.leave = () => calls.push(['leave']);
        return ok;
    };
    window.__qm.startAllTownsTour();
    await g.tour(600);
    assert.equal(window.gigaTourActive, false);
    assert.equal(toast.textContent, 'Town tour: could not leave Suddun');
    assert.ok(calls.filter(c => c[0] === 'leave').length <= 3);
});

test('review: trader reads per tour are capped', async () => {
    const g = tourGame({ shops: { suddun: [], loton: [] } });
    const { window, api } = g;
    let n = 0;
    api.traders = () => [{ id: 'trader-' + (n++), name: 'Peddler', x: 1, y: 1 }];
    window.__qm.startAllTownsTour();
    await g.tour(600);
    assert.equal(window.gigaTourActive, false);
    assert.ok(g.shopGets().length <= 20, g.shopGets().length + ' trader reads');
});

test('review: an unknown hero tier stops the tour with a message', async () => {
    const g = tourGame();
    g.window.currentUser = { gold: 5 };
    g.window.__qm.startAllTownsTour();
    await g.tour(3);
    assert.equal(g.window.gigaTourActive, false);
    assert.equal(g.toast.textContent, 'Town tour: hero tier unknown');
    assert.equal(g.calls.filter(c => c[0] === 'enterTown').length, 0);
});

test('review: Auto Fisher still plays an open fishing fight while the tour runs', async () => {
    const g = tourGame();
    const { window, document, toast } = g;
    const clicks = [];
    document.querySelector = sel => {
        if (sel === '.orna-arena-command-menu-attack') return { getClientRects: () => [1], click: () => clicks.push('attack') };
        if (sel === '.orna-arena-command-menu') return { classList: { contains: () => false } };
        return null;
    };
    window.__qm.startAllTownsTour();
    window.autoFisher = true;
    window.inBattle = true;
    window.gigaFishingBattle = 'fish';
    window.gigaBattle = { replay: false, finished: false, loading: false, draining: false, callbackLoading: false,
        reconnectLoading: false, ourTurn: true, battle: { uuid: 'fish', stateId: 's1', itemsEnabled: false } };
    window.fishTick();
    assert.deepEqual(clicks, ['attack']);
});

test('review: item finder keeps room for recipes and drops', () => {
    const { window } = game();
    const catalog = { shops: { h: { town: 'loton', type: 17, items: [], recipes: [{ makes: { name: 'Rope' }, requires: [] }] } } };
    for (let i = 0; i < 40; i++) catalog.shops['s' + i] = { town: 'loton', type: 0, items: [{ name: 'Rope', price: i + 1 }] };
    const drops = { entries: { rat: { name: 'Rat', drops: [{ name: 'Rope' }] } } };
    const kinds = window.__qm.findItemSources(catalog, drops, 'rope').map(r => r.kind);
    assert.equal(kinds.length, 30);
    assert.ok(kinds.includes('recipe') && kinds.includes('drop'));
});

test('review: Auto Quests does not tour the towns the tour just visited', async () => {
    const g = tourGame();
    const { window, calls } = g;
    window.__qm.startAllTownsTour();
    await g.tour(30);
    assert.equal(window.gigaTourActive, false);
    const entered = calls.filter(c => c[0] === 'enterTown').length;
    window.autoQuest = true;
    window.syncQuests();
    await g.run(10);
    assert.equal(calls.filter(c => c[0] === 'enterTown').length, entered);
});

test('review: each town gets a progress toast and an empty search says so plainly', async () => {
    const g = tourGame();
    const { window, toast, storage } = g;
    window.__qm.startAllTownsTour();
    assert.equal(toast.textContent, 'Tour 1/2: Suddun');
    storage.gigaQuestShops = JSON.stringify(finderCatalog());
    const tab = window.__qm.buildQuestsTab();
    const finderRow = rowByLabel(tab, 'Item Finder');
    const results = tab.children[tab.children.indexOf(finderRow) + 1];
    finderRow.children[1].value = 'zzz';
    finderRow.children[1].input();
    assert.deepEqual(results.children.map(c => c.textContent), ['No known source for that item.']);
});

test('item finder with an empty box shows what is stored and some items', () => {
    const g = tourGame();
    const { window, storage } = g;
    storage.gigaQuestShops = JSON.stringify(finderCatalog());
    storage.gigaQuestDrops = JSON.stringify({ entries: { rat: { name: 'Rat', seeds: 'Field', drops: [{ name: 'Tail' }, { name: 'Small Health Potion' }] } } });
    const tab = window.__qm.buildQuestsTab();
    const finderRow = rowByLabel(tab, 'Item Finder');
    const results = tab.children[tab.children.indexOf(finderRow) + 1];
    const lines = () => results.children.map(c => c.textContent);
    // Shown as soon as the tab opens, before typing.
    assert.equal(lines()[0], 'Stored: 2 items in 3 shops (2 towns), 1 recipe, 1 trader, 2 monster drops');
    assert.ok(lines().length > 1 && lines().length <= 21, lines().length + ' lines');
    assert.ok(lines().some(l => l.startsWith('Rope - 5 gold')));
    const input = finderRow.children[1];
    input.value = 'r';
    input.input();
    assert.equal(lines()[0], 'Stored: 2 items in 3 shops (2 towns), 1 recipe, 1 trader, 2 monster drops');
    input.value = 'rope';
    input.input();
    assert.deepEqual(lines(), ['Rope - 5 gold - Shop, Loton (<1h ago)']);
});

test('item finder on an empty database says how to fill it', () => {
    const { window } = tourGame();
    const tab = window.__qm.buildQuestsTab();
    const finderRow = rowByLabel(tab, 'Item Finder');
    const results = tab.children[tab.children.indexOf(finderRow) + 1];
    assert.deepEqual(results.children.map(c => c.textContent),
        ['Stored: nothing yet. Run Tour All Towns to fill the database.']);
});
