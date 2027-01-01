// Run with node --test patches/src/test/js/aethric-autoequip.test.cjs
// Auto Equip Best Gear: the game's own Optimize after new gear, at most every 30 s.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, read, avalonSource, itemSource, plain } = require('./aethric-quest-harness.cjs');
const { readdirSync } = require('node:fs');
const { join } = require('node:path');
const commonSource = read('bundles/' + readdirSync(join(__dirname, '../../main/resources/aethric/bundles')).find(f => f.startsWith('common-')));

function equipGame(storage) {
    const g = questGame(storage);
    const { window, bridge } = g;
    window.autoQuest = false;
    g.optimized = [];
    bridge.optimizeEquipment = () => { g.optimized.push(g.clock.now); return Promise.resolve({ success: true }); };
    g.equip = async (ticks, step = 1000) => {
        for (let i = 0; i < ticks; i++) { g.clock.now += step; window.equipTick(); await g.flush(); }
    };
    g.turnOn = () => { window.autoEquip = true; window.syncEquip(); };
    return g;
}

const sword = { name: 'Bandit\'s Axe', type: 'weapon', is_stackable: false };
const potion = { name: 'Small Health Potion', type: 'useable', is_stackable: true };

test('switching Auto Equip on optimizes once, new gear optimizes again but at most every 30 s', async () => {
    const g = equipGame();
    g.turnOn();
    await g.equip(2);
    assert.equal(g.optimized.length, 1);
    g.window.gigaNoteLoot([sword]);
    await g.equip(10);
    assert.equal(g.optimized.length, 1, 'not again within 30 s');
    g.window.gigaNoteLoot([sword]);
    await g.equip(25);
    assert.equal(g.optimized.length, 2, 'once more after the gap, however many drops');
    assert.ok(g.optimized[1] - g.optimized[0] >= 30000);
    await g.equip(60);
    assert.equal(g.optimized.length, 2, 'nothing new, nothing sent');
});

test('potions and materials do not trigger, and nothing happens while Auto Equip is off', async () => {
    const g = equipGame();
    g.window.gigaNoteLoot([sword]);
    await g.equip(5);
    assert.equal(g.optimized.length, 0, 'off');
    g.turnOn();
    await g.equip(40);
    assert.equal(g.optimized.length, 1);
    g.window.gigaNoteLoot([potion, { name: 'Leaf', type: 'material', is_stackable: true }]);
    g.window.gigaNoteLoot(null);
    await g.equip(40);
    assert.equal(g.optimized.length, 1);
    g.window.gigaNoteLoot([{ name: 'Leather Belt', type: 'armor' }]);
    await g.equip(2);
    assert.equal(g.optimized.length, 2, 'armor without a stackable flag counts');
});

test('a fight in progress delays the optimize until it is over', async () => {
    const g = equipGame();
    g.window.inBattle = true;
    g.turnOn();
    await g.equip(10);
    assert.equal(g.optimized.length, 0);
    g.window.inBattle = false;
    await g.equip(2);
    assert.equal(g.optimized.length, 1);
});

test('a failed or hung optimize does not storm the server', async () => {
    const g = equipGame();
    let calls = 0;
    g.bridge.optimizeEquipment = () => { calls++; return new Promise(() => {}); };
    g.turnOn();
    await g.equip(5);
    g.window.gigaNoteLoot([sword]);
    await g.equip(120);
    assert.ok(calls <= 3, calls + ' requests in 2 minutes');
    g.bridge.optimizeEquipment = () => { calls++; return Promise.reject(new Error('down')); };
    await g.equip(5);
    assert.ok(calls <= 4);
});

test('Auto Equip is saved with the settings and sits on the Automation tab', () => {
    const storage = {};
    const g = equipGame(storage);
    const tab = g.window.__qm.buildAutomationTab();
    const row = tab.children.find(r => r.children && r.children[0] && r.children[0].children &&
        r.children[0].children[0] && r.children[0].children[0].textContent === 'Auto Equip Best Gear');
    assert.ok(row, 'toggle row');
    const input = row.children[1].children[0];
    input.checked = true;
    input.change();
    assert.equal(g.window.autoEquip, true);
    const next = equipGame(storage);
    assert.equal(next.window.autoEquip, true);
});

test('the game reports won-fight loot, chest loot and the optimize request through the bridge', () => {
    assert.match(commonSource, /t\.won && typeof window\.gigaNoteLoot === "function"\) window\.gigaNoteLoot\(t\.items\)/);
    assert.match(itemSource, /typeof window\.gigaNoteLoot === "function" && window\.gigaNoteLoot\(\[s\]\)/);
    assert.match(itemSource, /optimizeEquipment: \(\) => x\(Oi, \{\s*place: "optimize",\s*type: "world"\s*\}\)/);
    assert.match(itemSource, /b\.emit\(Ge\)/);
});
