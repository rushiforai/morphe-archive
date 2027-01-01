// Run with node --test patches/src/test/js/aethric-autofisher.test.cjs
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
const itemGlobals = chunk('itemids').split('//GIGA: END OF GLOBALS')[0];
const globals = read('../../kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt')
    .split('GIGA_GLOBALS_JS = """')[1].split('"""')[0];

function element() {
    return {
        children: [], style: {}, textContent: '',
        classList: { add() {}, remove() {}, toggle() {}, contains() { return false; } },
        appendChild(el) { this.children.push(el); }, replaceChildren() { this.children = []; },
        addEventListener(event, fn) { this[event] = fn; },
        getAttribute(name) { return this[name]; }, setAttribute(name, value) { this[name] = value; }
    };
}

function game(storage = {}) {
    const toast = element();
    let fishing = false;
    const document = {
        readyState: 'loading', head: element(),
        addEventListener() {}, createElement: element,
        createEvent: () => ({ initEvent() {} }), getElementsByClassName: () => [],
        getElementById: id => ({
            'giga-qh-toast': toast,
            'giga-quickhacks-style': true,
            'fishing-elm-node': fishing ? element() : null
        })[id] || null,
        querySelector: sel => sel === '.fishing' && fishing ? element() : null,
        querySelectorAll: () => []
    };
    const window = {};
    const clock = { now: 10000 };
    const context = {
        window, document, console: { log() {}, warn: console.warn }, Date: { now: () => clock.now },
        localStorage: { setItem(k, v) { storage[k] = v; }, getItem: k => storage[k] },
        setTimeout() {}, clearTimeout() {}
    };
    runInNewContext(globals, context);
    runInNewContext(quick.replace('if (document.readyState ===',
        'window.fishTick = autoFisherTick; window.syncFisher = syncAutoFisher; if (document.readyState ==='), context);
    runInNewContext(itemGlobals, context);
    const events = [];
    const player = {
        loading: false,
        inventory: [],
        useItem(item) { events.push(item.id); this.loading = true; }
    };
    window.gigaPlayer = player;
    window.gigaSceneApi = { origin: () => ({ x: 0, y: 0 }) };
    return { window, player, events, toast, clock, context,
        setFishing(value) { fishing = value; } };
}

test('saved profile keeps Auto Fisher across reloads and defaults off', () => {
    const storage = {};
    const { window } = game(storage);
    assert.equal(window.autoFisher, false);
    window.autoFisher = true;
    window.saveProfile();
    const { window: next } = game(storage);
    assert.equal(next.autoFisher, true);
});

test('one click casts a Fishing Line, waits while fishing, and casts the next line after', () => {
    const state = game();
    const { window, player, events, clock, setFishing } = state;
    player.inventory = [
        { id: 'potion', action_key: null, count: 2 },
        { id: 'line', action_key: 'fish_basic', count: 2 }
    ];
    window.autoFisher = true;
    window.fishTick();
    assert.deepEqual(events, ['line']);
    clock.now += 1000;
    window.fishTick();
    assert.deepEqual(events, ['line']);
    player.loading = false;
    setFishing(true);
    clock.now += 5000;
    window.fishTick();
    assert.deepEqual(events, ['line']);
    player.loading = false;
    setFishing(false);
    clock.now += 5000;
    window.fishTick();
    assert.deepEqual(events, ['line', 'line']);
});

test('off toggle and fishing battles do not cast, but Auto Fisher fights the fish battle', () => {
    const state = game();
    const { window, player, events, context } = state;
    player.inventory = [{ id: 'line', action_key: 'fish_basic', count: 1 }];
    window.fishTick();
    assert.deepEqual(events, []);

    const attack = { getClientRects: () => [1], click: () => events.push('attack') };
    context.document.querySelector = sel => {
        if (sel === '.orna-arena-command-menu-attack') return attack;
        if (sel === '.orna-arena-command-menu') return { classList: { contains: () => false } };
        return null;
    };
    window.autoFisher = true;
    window.inBattle = true;
    window.gigaFishingBattle = 'fish';
    window.gigaBattle = {
        replay: false, finished: false, loading: false, draining: false,
        callbackLoading: false, reconnectLoading: false, ourTurn: true,
        battle: { uuid: 'fish', stateId: 'turn-1', itemsEnabled: false }
    };
    window.fishTick();
    assert.deepEqual(events, ['attack']);

    window.inBattle = false;
    window.gigaBattle = null;
    window.activateAutoBattle = true;
    context.document.querySelector = () => null;
    window.fishTick();
    assert.deepEqual(events, ['attack', 'line']);
});

test('Auto Fisher leaves battles that did not come from fishing to the player', () => {
    const state = game();
    const { window, player, events, context } = state;
    player.inventory = [{ id: 'line', action_key: 'fish_basic', count: 1 }];
    const attack = { getClientRects: () => [1], click: () => events.push('attack') };
    context.document.querySelector = sel => {
        if (sel === '.orna-arena-command-menu-attack') return attack;
        if (sel === '.orna-arena-command-menu') return { classList: { contains: () => false } };
        return null;
    };
    window.autoFisher = true;
    window.inBattlePotions = true;
    window.inBattle = true;
    const view = {
        replay: false, finished: false, loading: false, draining: false,
        callbackLoading: false, reconnectLoading: false, ourTurn: true,
        battle: { uuid: 'mob-fight', stateId: 'turn-1', itemsEnabled: false }
    };
    window.gigaBattle = view;
    // A fight the player started on the map: no fishing battle was ever recorded.
    window.fishTick();
    // A fight started after an earlier fishing battle.
    window.gigaFishingBattle = 'old-fish';
    window.fishTick();
    assert.deepEqual(events, []);

    window.gigaFishingBattle = 'mob-fight';
    window.fishTick();
    assert.deepEqual(events, ['attack']);
});

test('the fishing scene records the battle a catch starts', () => {
    const cls = common.match(/let ib = class extends ne \{[\s\S]*?\n\};/)[0];
    let battleCallback = null;
    let resolvePost = null;
    const context = {
        ne: class {}, ue: { play() {} }, Et: {}, Re: {}, c6: '/api/fishing/', ut: { stack: [] }, lt: 'lt',
        bt: {}, window: {},
        vE: { HmacSHA512: () => ({ toString: () => 'h' }) },
        K: () => new Promise(r => { resolvePost = r; }),
        vt: { requestBattle(params, cb) { battleCallback = cb; } },
        xs: () => {}
    };
    const Fish = runInNewContext(cls + '\nib', context);
    const fish = new Fish();
    fish.session = { uuid: 's' };
    fish.interaction = [];
    fish.solution = [];
    fish.signals = { send() {} };
    fish.reset = () => {};
    fish.popInteraction();
    resolvePost({ data: { success: true, result: { type: 'battle', uuid: 'fish-entity' } } });
    return Promise.resolve().then(() => {
        assert.equal(typeof battleCallback, 'function');
        battleCallback(true, { uuid: 'battle-7' });
        assert.equal(context.window.gigaFishingBattle, 'battle-7');
    });
});

test('no fishing lines notifies once and does not touch other items', () => {
    const state = game();
    const { window, player, events, toast } = state;
    player.inventory = [{ id: 'potion', action_key: null, count: 2 }];
    window.autoFisher = true;
    window.fishTick();
    window.fishTick();
    assert.deepEqual(events, []);
    assert.equal(toast.textContent, 'No fishing lines left');
});

test('Auto Fisher catches a polled interaction even with the Fishing Hack off', () => {
    const cls = common.match(/let ib = class extends ne \{[\s\S]*?\n\};/)[0];
    const calls = [];
    const context = {
        ne: class {}, ue: { play() {} }, Et: {},
        window: { removeFishing: false, autoFisher: true }
    };
    const Fish = runInNewContext(cls + '\nib', context);
    const fish = new Fish();
    fish.popInteraction = () => calls.push('pop');
    fish.elm = { ports: { fishingInPort: { send(msg) { calls.push(msg.type); } } } };
    fish.startInteraction({ interaction_key: 'k', interaction: [[1, 2]] });
    assert.deepEqual(calls, ['pop']);

    calls.length = 0;
    context.window.autoFisher = false;
    fish.startInteraction({ interaction_key: 'k2', interaction: [[1, 2]] });
    assert.deepEqual(calls, ['SpawnFish']);
});
