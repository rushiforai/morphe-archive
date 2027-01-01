const { test } = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const { join } = require('node:path');
const { runInNewContext } = require('node:vm');

const read = file => readFileSync(join(__dirname, '../../main/resources/aethric', file), 'utf8');
const { readdirSync } = require('node:fs');
const chunk = p => read('bundles/' + readdirSync(join(__dirname, '../../main/resources/aethric/bundles')).find(f => f.startsWith(p + '-') && f.endsWith('.js')));
const quick = read('giga-quickhacks.js');
const map = chunk('avalon');
const itemGlobals = chunk('itemids').split('//GIGA: END OF GLOBALS')[0];
const globals = read('../../kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt').split('GIGA_GLOBALS_JS = """')[1].split('"""')[0];

function element() {
    return {
        children: [], style: {}, classList: { add() {}, toggle() {} },
        appendChild(el) { this.children.push(el); }, replaceChildren() { this.children = []; },
        addEventListener(event, fn) { this[event] = fn; },
        getAttribute(name) { return this[name]; }, setAttribute(name, value) { this[name] = value; }
    };
}

// Run the actual settings scripts and battle tick, with no WebView, clock or game requests.
function game(storage = {}) {
    const bar = element(), toast = element();
    const document = {
        readyState: 'loading', addEventListener() {}, createElement: element,
        createEvent: () => ({ initEvent() {} }), getElementsByClassName: () => [],
        getElementById: id => ({ 'giga-right-bar': bar, 'giga-qh-toast': toast, 'giga-quickhacks-style': true })[id]
    };
    const window = {};
    const clock = { now: 10000 };
    const context = { window, document, console: { log() {}, warn: console.warn }, Date: { now: () => clock.now },
        localStorage: { setItem(k, v) { storage[k] = v; }, getItem: k => storage[k] },
        setTimeout() {}, clearTimeout() {} };
    runInNewContext(globals, context);
    runInNewContext(quick.replace('if (document.readyState ===', 'window.tick = autoBattleTick; window.heal = autoHealTick; window.filters = buildFiltersTab; if (document.readyState ==='), context);
    runInNewContext(itemGlobals, context);
    const hero = { hp: 100, mana: 100, current_hp: 19, current_mana: 100 };
    const events = [];
    const bag = { user: hero, useableHealItems: [{}], autoHeal() { events.push('heal'); this.loading = true; } };
    window.gigaPlayer = bag;
    window.gigaSceneApi = { hero: () => hero, origin: () => ({ x: 0, y: 0 }), mob: () => ({ x: 1, y: 0 }),
        questNeeds: () => true, engage: id => events.push(id) };
    window.activateAutoBattle = true;
    window.inBattlePotions = true;
    window.autoBattleQuestOnly = true;
    bar.appendChild(Object.assign(element(), { id: 'rat' }));
    return { window, hero, events, bar, context, clock };
}

// Only the request boundary is fake: run the shipped Auto Battle tick with a controlled clock.
function timedMap() {
    const state = game();
    const { window, hero, events, bar, context } = state;
    hero.current_hp = 100;
    context.document.querySelector = () => null; // No usable combat menu while mounting/loading.
    bar.appendChild(Object.assign(element(), { id: 'next' }));
    const requests = [];
    window.gigaSceneApi.engage = (id, accepted, failed) => {
        events.push(id);
        requests.push({ accepted, failed });
    };
    window.gigaSceneApi.walkTo = () => events.push('walk');
    window.teleportToMobs = false; // checks the walk to the next mob
    return { ...state, requests };
}

for (const nextIsFar of [false, true]) {
    test(`a short fight releases the request lockout before ${nextIsFar ? 'walking to' : 'engaging'} the next mob`, () => {
        const { window, events, clock, requests } = timedMap();
        window.tick();
        requests[0].accepted();
        clock.now = 10600;
        window.inBattle = true;
        window.tick();
        // Completion/Continue returns to the map well before the original request's 5s timeout.
        clock.now = 11800;
        window.inBattle = false;
        if (nextIsFar) window.gigaSceneApi.mob = () => ({ x: 4, y: 0 });
        window.tick();
        assert.deepEqual(events, ['rat', nextIsFar ? 'walk' : 'next']);
        // Do not send another request while the next one is pending, or repeat the path.
        clock.now = 12000;
        window.tick();
        assert.equal(events.length, 2);
    });
}

test('pending battle requests stay throttled, including the gap between acceptance and mounting', () => {
    const { window, events, clock, requests } = timedMap();
    window.tick();
    clock.now = 10600;
    window.tick();
    requests[0].accepted();
    clock.now = 11200;
    window.tick();
    assert.deepEqual(events, ['rat']);
    // If the game never enters combat, the request watchdog must still allow recovery.
    clock.now = 15000;
    window.tick();
    assert.deepEqual(events, ['rat', 'next']);
});

test('failed engagement retains its retry backoff and eventually skips the refused mob', () => {
    const { window, events, clock, requests } = timedMap();
    window.tick();
    requests[0].failed();
    clock.now = 11499;
    window.tick();
    assert.deepEqual(events, ['rat']);
    clock.now = 11500;
    window.tick();
    requests[1].failed();
    clock.now = 13000;
    window.tick();
    requests[2].failed();
    clock.now = 14500;
    window.tick();
    assert.deepEqual(events, ['rat', 'rat', 'rat', 'next']);
});

// Use the shipped combat getters and item handler, intercepting the outgoing turn.
const common = chunk('common');
const methods = ['get actor', 'get participants', 'get target', 'get ourTurn', 'get hasUseables',
    'get availableItems', 'startTurn', 'queueItem'].map(name => {
    const start = common.indexOf('\n    ' + name + '(', common.indexOf('get utgardRuneCounts()'));
    assert.ok(start > 0, name);
    return common.slice(start, common.indexOf('\n    }', start) + 6);
}).join(',');

function potion(kind, power, size = 'small') {
    return { id: kind + power, type: 'useable', count: 2, is_battle: true, power,
        icon: `img/useables/${size}_${kind}_potion.png`, name: 'Mikstura' };
}

function combat() {
    const { window, context, events } = game();
    const hero = { uuid: 'me', hp: 40, total_hp: 290, mana: 0, total_mana: 150, has_mana: true };
    const button = { getClientRects: () => [1], click: () => events.push('attack') };
    context.document.querySelectorAll = () => [];
    context.document.querySelector = s => s.endsWith('-attack') ? button : { classList: { contains: () => false } };
    context.vt = { send: (uuid, type, data) => events.push(data.item_id) };
    const view = runInNewContext('({' + methods + '})', context);
    Object.assign(view, { user: { uuid: 'me' }, target_id: 'foe',
        battle: { uuid: 'fight', stateId: 'turn1', turn: 'me', controllers: { me: 'me' }, itemsEnabled: true,
            party: { me: hero }, opponents: { foe: { uuid: 'foe' } } },
        inventory: [potion('health', 500, 'greater'), potion('mana', 100), potion('health', 250, 'large'), potion('health', 100)],
        queueFlee: () => events.push('flee') });
    Object.assign(window, { gigaBattle: view, inBattle: true, autoBattleMinManaPercent: 25, battleAttack: true });
    return { window, view, hero, events };
}

test('one item per turn: HP exact fit, largest available mana, then attack using refreshed stats', () => {
    const { window, view, hero, events } = combat();
    window.tick();
    assert.deepEqual(events, ['health250']);
    assert.equal(view.loading, true);
    window.tick();
    view.loading = false;
    window.tick();
    assert.deepEqual(events, ['health250']);
    view.battle.stateId = 'turn2';
    view.battle.party.me = { ...hero, hp: 290 };
    window.tick();
    view.loading = false;
    view.battle.stateId = 'turn3';
    view.battle.party.me.mana = 100;
    window.tick();
    assert.deepEqual(events, ['health250', 'mana100', 'attack']);
});

test('smallest potion covering missing HP wins regardless of inventory order or language', () => {
    const { window, view, hero, events } = combat();
    hero.total_hp = 260;
    view.inventory.reverse();
    window.tick();
    assert.deepEqual(events, ['health250']);
});

test('mana before fleeing; skip depleted, junk, field-only and unrelated items', () => {
    const { window, view, events } = combat();
    window.battleAttack = false;
    window.runOutOfMana = true;
    view.inventory = [{ ...potion('health', 250), count: 0 }, { ...potion('health', 300), junk: true },
        { ...potion('health', 100), is_battle: false }, potion('exp', 500), potion('mana', 100), potion('mana', 50)];
    window.tick();
    assert.deepEqual(events, ['mana100']);
});

test('normal action when disabled, out of stock, at threshold, or items prohibited', () => {
    for (const setup of [s => s.window.inBattlePotions = false, s => s.view.inventory = [],
        s => s.view.inventory = null, s => s.view.battle.itemsEnabled = false,
        s => { s.hero.hp = 58; s.window.autoBattleMinManaPercent = 0; }]) {
        const state = combat();
        setup(state);
        state.window.tick();
        assert.deepEqual(state.events, ['attack']);
    }
});

test('no potions on a summon, on an enemy turn, after combat, during loading or on replay', () => {
    for (const setup of [v => v.replay = true, v => v.finished = true, v => v.loading = true,
        v => v.draining = true, v => v.battle.turn = 'foe', v => { v.battle.controllers.pet = 'me';
            v.battle.party.pet = { ...v.actor, uuid: 'pet' }; v.battle.turn = 'pet'; }]) {
        const { window, view, events } = combat();
        setup(view);
        window.tick();
        assert.ok(events.every(action => action === 'attack'));
    }
});

test('no map refill from battle switch; separate Auto Heal works while Auto Battle is on', () => {
    const { window, events } = game();
    window.tick();
    assert.deepEqual(events, []);
    window.autoRefresh = true;
    window.heal();
    assert.deepEqual(events, ['heal']);
});

test('a saved profile survives the game module loading after Quick Hacks', () => {
    const storage = {};
    const { window } = game(storage);
    Object.assign(window, { autoBattleMinHpPercent: 35, autoBattleMinManaPercent: 25, autoBattleMaxDistance: 7 });
    window.saveProfile();
    const { window: next } = game(storage);
    next.inBattlePotions = false;
    next.autoBattleQuestOnly = false;
    next.loadProfile();
    assert.deepEqual([next.autoBattleMinHpPercent, next.autoBattleMinManaPercent, next.autoBattleMaxDistance,
        next.inBattlePotions, next.autoBattleQuestOnly], [35, 25, 7, true, true]);
});

test('cycling Only bosses to Show bosses admits a quest rat without moving', () => {
    const { window, hero, events, context, bar } = game();
    hero.current_hp = 100;
    const entity = { battlespec: 'monster', name: 'Rat', is_quest: true };
    const scene = { populations: { monsters: { nodes: { rat: { entity } } }, bosses: { nodes: {} } } };
    const method = map.match(/        refreshMobBar\(\) \{[\s\S]*?\n        \}/);
    if (method) Object.assign(scene, runInNewContext('({' + method[0] + '})', context));
    window.gigaScene = scene;
    window.onlyBosses = 1;
    bar.replaceChildren();
    const button = window.filters().children[1].children[1];
    button.click(); button.click(); button.click();
    assert.equal(window.onlyBosses, 0);
    window.tick();
    assert.deepEqual(events, ['rat']);
    button.click();
    assert.equal(bar.children.length, 0);
});
