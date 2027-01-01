// Run with node --test patches/src/test/js/aethric-builder.test.cjs
// Origin Town builder: builds what the story asks for (and free buildings) in Origin Town.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, avalonSource, runInNewContext, plain } = require('./aethric-quest-harness.cjs');

const SHOP = { id: 'shop', type: 'building', shop_type: 0, name: 'Shop', price: { gold: 0 } };
const FORGE = { id: 'forge', type: 'building', shop_type: 1, name: 'Forge', price: { gold: 50000, wood: 10 } };

test('pick: the building a story hint wants first, then free ones, never ones it cannot pay', () => {
    const { window } = questGame();
    const pick = window.__qm.pickBuildable;
    const want = [{ req_key: 'build', req_meta_hint: { cls_key: 'build', amount: { thing: 1, num_required: 1, num_acquired: 0 } } }];
    assert.equal(pick([SHOP, FORGE], want, { gold: 100000, wood: 20 }).id, 'forge', 'story building first');
    assert.equal(pick([SHOP, FORGE], [], { gold: 100000 }).id, 'shop', 'free building');
    assert.equal(pick([FORGE], [], { gold: 100000 }), null, 'paid buildings only when the story asks');
    assert.equal(pick([FORGE], want, { gold: 10 }), null, 'cannot afford');
});

function buildGame() {
    const g = questGame();
    const { window, api, responses } = g;
    window.autoQuest = false;
    window.SERVER_URI = 'https://srv';
    window.currentUser.gold = 1000;
    let catalog = [SHOP];
    responses['GET https://srv/api/build/'] = () => ({ success: true, result: catalog });
    g.built = [];
    api.enterTown = uuid => {
        g.calls.push(['enterTown', uuid]);
        window.gigaTownApi = { uuid: () => uuid, loaded: () => true, shops: () => [],
            leave() { g.calls.push(['leave']); window.gigaTownApi = null; },
            build(id, type, cb) { g.built.push(id + ':' + type); catalog = []; cb(true, { success: true }); } };
        return true;
    };
    g.tick = async (n, step = 1000) => { for (let i = 0; i < n; i++) { g.clock.now += step; window.upkeepTick(); await g.flush(); } };
    return g;
}

test('builder goes to Origin Town, builds the free Shop, and leaves', async () => {
    const g = buildGame();
    g.window.autoBuildHome = true;
    g.window.syncUpkeep();
    await g.tick(30);
    assert.deepEqual(g.calls.filter(c => c[0] === 'enterTown').map(c => c[1]), ['home']);
    assert.deepEqual(g.built, ['shop:building']);
    assert.ok(g.calls.some(c => c[0] === 'leave'), 'left the town it entered');
    assert.match(g.toast.textContent, /Built Shop in Origin Town/);
    await g.tick(30 * 60, 1000);
    assert.equal(g.calls.filter(c => c[0] === 'enterTown').length, 1, 'nothing left to build: no more trips');
});

test('builder never starts a trip during a fight or a refill, and gives up when the town never opens', async () => {
    const g = buildGame();
    g.window.inBattle = true;
    g.window.autoBuildHome = true;
    g.window.syncUpkeep();
    await g.tick(20);
    assert.equal(g.calls.filter(c => c[0] === 'enterTown').length, 0);
    g.window.inBattle = false;
    g.api.enterTown = uuid => { g.calls.push(['enterTown', uuid]); return true; }; // never mounts
    await g.tick(60);
    assert.equal(g.calls.filter(c => c[0] === 'enterTown').length, 1);
    assert.match(g.toast.textContent, /Origin Town did not open/);
});

test('the town bridge builds at a free spot: away from collisions, the entrance, shops and the hero', async () => {
    const bridge = avalonSource.match(/            window\.gigaTownApi = \{[\s\S]*?\n            \};/)[0];
    const posts = [];
    const coll = new Set();
    for (let x = 0; x < 40; x++) for (let y = 0; y < 18; y++) coll.add(y * 40 + x); // top band blocked
    const town = { uuid: 'home', map: 'map.png', collision_set: coll, entrance_tile: { x: 20, y: 30 },
        shops: { h: { uuid: 'home:house', doorway: { x: 20, y: 25 } } } };
    const self = { town, townState: { buildings: [] }, playerTilePos: { x: 20, y: 29 }, leave() {}, load() {} };
    const ctx = { window: {}, gigaTownSelf: self, Kt() {}, me: { get: (u, cb) => cb('src', { width: 40 * 16, height: 40 * 16 }) },
        P: 16, ni: (x, y, w) => y * w + x, se: (a, b) => Math.hypot(a.x - b.x, a.y - b.y),
        Z: (url, params) => { posts.push([url, params]); return Promise.resolve({ data: { success: true, result: {} } }); },
        xt: () => Promise.resolve({ data: { success: true, result: [] } }), ms: '/api/build/' };
    runInNewContext('const gigaTownSelf = this.gigaTownSelf;' + bridge.replace(/const gigaTownSelf = this;/, ''), ctx);
    const res = await new Promise(r => ctx.window.gigaTownApi.build('shop', 'building', (ok, data) => r([ok, data])));
    assert.equal(res[0], true);
    const p = posts[0][1];
    const c = { x: p.x + 4, y: p.y + 4 };
    assert.deepEqual([p.town, p.uuid, p.type], ['home', 'shop', 'building']);
    for (let dx = -1; dx <= 1; dx++) for (let dy = -1; dy <= 1; dy++) assert.ok(!coll.has((c.y + dy) * 40 + c.x + dx), 'no collision');
    assert.ok(Math.hypot(c.x - 20, c.y - 30) >= 6, 'away from the entrance');
    assert.ok(Math.hypot(c.x - 20, c.y - 29) >= 4, 'away from the hero');
});
