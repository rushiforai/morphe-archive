// Run with node --test patches/src/test/js/aethric-autojunk.test.cjs
// Auto Junk: mark weak spare gear as junk, sell junk whenever a shop is open.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, plain } = require('./aethric-quest-harness.cjs');

const STEEL = { id: 'steel', name: 'Steel' };
const HIDE = { id: 'hide', name: 'Hide' };
const g8 = (uuid, tier, quality, mat, extra) => Object.assign({ uuid, name: 'Item ' + uuid, base_name: 'Item ' + uuid,
    type: 'weapon', tier, quality, level: 1, locked: false, upgrade_materials: [{ amount: 3, material: mat }] }, extra);

function inv() {
    return [
        g8('worn', 5, 'standard', STEEL),                    // equipped
        g8('old1', 2, 'standard', HIDE), g8('old2', 3, 'superior', HIDE), g8('old3', 1, 'famed', HIDE),
        g8('orn', 2, 'ornate', HIDE),                        // ornate+ kept
        g8('lock', 1, 'standard', HIDE, { locked: true }),   // locked kept
        g8('near', 4, 'superior', HIDE),                     // one tier below, good quality: kept
        g8('nearbad', 4, 'poor', HIDE),                      // one tier below, poor: junk
        ...[1, 2, 3, 4, 5, 6, 7, 8].map(i => g8('src' + i, 2, 'standard', STEEL)), // upgrade sources for the axe
        { uuid: 'pot', name: 'Potion', type: 'useable', tier: 1, quality: 'standard' }
    ];
}
const equipment = { weapon: { uuid: 'worn' } };

test('junk picks weak spare gear, keeps equipped, locked, ornate+, decent near-tier and some upgrade sources', () => {
    const { window } = questGame();
    const junk = plain(window.__qm.chooseJunk(inv(), equipment, 5)).map(i => i.uuid).sort();
    assert.deepEqual(junk, ['nearbad', 'old1', 'old2', 'old3', 'src7', 'src8'].sort());
});

function junkGame() {
    const g = questGame();
    const { window, responses } = g;
    window.autoQuest = false;
    window.SERVER_URI = 'https://srv';
    window.currentUser.tier = 5;
    window.currentUser.equipment = equipment;
    let items = inv();
    responses['GET https://srv/api/inventory/'] = () => ({ success: true, result: items });
    g.junked = [];
    responses['POST https://srv/api/item/ junk'] = params => { const list = JSON.parse(params.data); g.junked.push(...list.map(x => x.uuid)); items = items.filter(i => !list.some(x => x.uuid === i.uuid)); return { success: true }; };
    g.sold = [];
    responses['POST shopkeeper sell-junk'] = params => { g.sold.push(params.uuid); return { success: true, message: 'Sold 6 items for 1,234 gold' }; };
    g.tick = async (n, step = 1000) => { for (let i = 0; i < n; i++) { g.clock.now += step; window.junkTick(); await g.flush(); } };
    g.on = () => { window.autoJunk = true; window.syncJunk(); };
    return g;
}

test('auto junk marks the picks in one request when switched on, then every few minutes', async () => {
    const g = junkGame();
    await g.tick(3);
    assert.deepEqual(g.junked, [], 'off: nothing');
    g.on();
    await g.tick(3);
    assert.equal(g.junked.length, 6);
    assert.equal(g.calls.filter(c => c[0] === 'post' && /\/api\/item\/$/.test(c[1])).length, 1, 'one bulk request');
    await g.tick(60);
    assert.equal(g.calls.filter(c => c[0] === 'post' && /\/api\/item\/$/.test(c[1])).length, 1, 'nothing new to junk: no request');
});

test('an open shop sells all junk once per visit', async () => {
    const g = junkGame();
    g.on();
    await g.tick(3);
    g.window.gigaMarket = { shop: { uuid: 'loton:loton_store' }, loading: false };
    await g.tick(5);
    assert.deepEqual(g.sold, ['loton:loton_store']);
    await g.tick(20);
    assert.equal(g.sold.length, 1, 'once per visit');
    g.window.gigaMarket = null;
    await g.tick(2);
    g.window.gigaMarket = { shop: { uuid: 'loton:loton_store' }, loading: false };
    await g.tick(5);
    assert.equal(g.sold.length, 1, 'nothing marked since: not sold again');
    assert.match(g.toast.textContent, /Sold 6 items/);
});

test('auto junk is saved and sits on the Automation tab', () => {
    const storage = {};
    const g = questGame(storage);
    const tab = g.window.__qm.buildAutomationTab();
    const row = tab.children.find(r => r.children && r.children[0] && r.children[0].children &&
        r.children[0].children[0] && r.children[0].children[0].textContent === 'Auto Junk');
    assert.ok(row);
    const input = row.children[1].children[0];
    input.checked = true;
    input.change();
    assert.equal(questGame(storage).window.autoJunk, true);
});
