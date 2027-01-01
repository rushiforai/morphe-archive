// Run with node --test patches/src/test/js/aethric-quickupgrade.test.cjs
// Quick Upgrade at the Blacksmith: plan (which spares to dismantle), confirmation, execution.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, plain, read } = require('./aethric-quest-harness.cjs');
const { readdirSync } = require('node:fs');
const { join } = require('node:path');
const commonSource = read('bundles/' + readdirSync(join(__dirname, '../../main/resources/aethric/bundles')).find(f => f.startsWith('common-')));

const STEEL = { id: 'steel', name: 'Steel' };
const IRON = { id: 'iron', name: 'Iron' };
const gear = (uuid, name, tier, quality, level, mat, extra) => Object.assign({ uuid, id: 'def-' + uuid, name, base_name: name, type: 'weapon',
    place: 'weapon', tier, quality, level, upgradable: true, locked: false, attack_bonus: 10 * tier,
    upgrade_stats: { attack_bonus: 16 }, upgrade_cost_gold: 1797, upgrade_cost_orns: 10, upgrade_cost_time: 60,
    upgrade_materials: [{ amount: 3, material: mat }] }, extra);

function inventory() {
    return [
        gear('axe', "Fallen Knight's Axe", 3, 'standard', 1, STEEL),
        gear('blade', 'Lizarr Blade', 3, 'standard', 1, STEEL),
        gear('clay', 'Claymore', 2, 'standard', 1, STEEL),
        gear('short', 'Short Sword', 1, 'standard', 1, STEEL),
        gear('short2', 'Short Sword', 1, 'standard', 1, STEEL, { locked: true }),
        gear('famed', 'Famed Cutlass', 3, 'famed', 1, STEEL),
        gear('ironish', 'Rusty Sword', 1, 'standard', 1, IRON),
        { uuid: 's1', id: 'steel', name: 'Steel', type: 'material', count: 1 }
    ];
}
const equipment = { weapon: { uuid: 'axe', name: "Fallen Knight's Axe" } };

test('plan: weakest spare sources of the needed material, never equipped, locked or stronger ones', () => {
    const { window } = questGame();
    const plan = plain(window.__qm.planUpgrade(inventory()[0], inventory(), equipment, {}));
    assert.deepEqual(plan.dismantle.map(i => i.uuid), ['short', 'clay'], 'weakest first; not the same-tier blade, the famed one or the locked one');
    assert.deepEqual(plan.missing, []);
    assert.equal(plan.have, 1);
    assert.equal(plan.need, 3);
});

test('plan: not enough sources reports what is missing, and nothing is needed when stock covers it', () => {
    const { window } = questGame();
    const inv = inventory().filter(i => i.uuid !== 'clay');
    const plan = plain(window.__qm.planUpgrade(inv[0], inv, equipment, {}));
    assert.deepEqual(plan.missing, [{ id: 'steel', name: 'Steel', count: 1 }]);
    const rich = inventory().map(i => (i.type === 'material' ? Object.assign({}, i, { count: 5 }) : i));
    assert.deepEqual(plain(window.__qm.planUpgrade(rich[0], rich, equipment, {})).dismantle, []);
});

test('plan: learned yields count, and an item that broke the rule is never a source again', () => {
    const { window } = questGame();
    const yields = { 'Short Sword': { steel: 2 }, Claymore: { broken: true } };
    const plan = plain(window.__qm.planUpgrade(inventory()[0], inventory(), equipment, yields));
    assert.deepEqual(plan.dismantle.map(i => i.uuid), ['short'], 'one Short Sword gives the 2 still needed');
    assert.deepEqual(plan.missing, []);
});

test('plan: items in a loadout are kept', () => {
    const { window } = questGame();
    window.currentUser.loadouts = { arena: { weapon: { uuid: 'short' } } };
    const plan = plain(window.__qm.planUpgrade(inventory()[0], inventory(), equipment, {}));
    assert.ok(!plan.dismantle.some(i => i.uuid === 'short'));
});

// Blacksmith open, panel driven through its buttons.
function smithGame() {
    const g = questGame();
    const { window, calls, responses } = g;
    window.autoQuest = false;
    window.currentUser.equipment = equipment;
    window.currentUser.gold = 5000;
    let inv = inventory();
    g.setInventory = next => { inv = next; };
    window.SERVER_URI = 'https://srv';
    responses['GET https://srv/api/inventory/'] = () => ({ success: true, result: inv });
    g.dismantleResult = uuid => { const it = inv.find(i => i.uuid === uuid); return it ? { name: it.upgrade_materials[0].material.name } : null; };
    responses['POST https://srv/api/inventory/ dismantle'] = params => {
        const result = g.dismantleResult(params.uuid);
        const it = inv.find(i => i.uuid === params.uuid);
        inv = inv.filter(i => i.uuid !== params.uuid);
        const mat = it && it.upgrade_materials[0].material;
        if (mat && result && result.name === mat.name) {
            const stack = inv.find(i => i.type === 'material' && i.id === mat.id);
            if (stack) stack.count += 1; else inv.push({ uuid: 'm-' + mat.id, id: mat.id, name: mat.name, type: 'material', count: 1 });
        }
        return { success: true, result };
    };
    g.upgrades = [];
    window.gigaSmith = {
        shop: { uuid: 'svarga:svarga_smith', ongoing: [] },
        ongoingUpgrades: [],
        gigaUpgrade(uuid, cb) { g.upgrades.push(uuid); cb(true, { success: true }); }
    };
    g.panel = () => g.document.body.children.find(c => c.id === 'giga-upgrade-panel');
    g.texts = el => { const out = []; const walk = e => { if (!e) return; if (e.textContent) out.push(e.textContent); (e.children || []).forEach(walk); }; walk(el); return out; };
    g.button = (el, text) => { let found = null; const walk = e => { if (!e || found) return; if (e.tagName === 'button' || e.type === 'button') { if (e.textContent === text) found = e; } (e.children || []).forEach(walk); }; walk(el); return found; };
    g.open = async () => { window.gigaOpenQuickUpgrade(); await g.flush(); };
    return g;
}

test('panel lists equipped items with level, gain, cost and material, and a confirmation comes before any request', async () => {
    const g = smithGame();
    await g.open();
    const text = g.texts(g.panel()).join(' | ');
    assert.match(text, /Fallen Knight's Axe/);
    assert.match(text, /L1 → L2/);
    assert.match(text, /\+16 attack/);
    assert.match(text, /Steel 1\/3/);
    assert.doesNotMatch(text, /Claymore/, 'only equipped items are listed');
    g.button(g.panel(), 'Upgrade').click();
    await g.flush();
    const confirm = g.texts(g.panel()).join(' | ');
    assert.match(confirm, /Dismantle 2: Short Sword \(T1\), Claymore \(T2\) → 2 Steel/);
    assert.match(confirm, /upgrade Fallen Knight's Axe to L2 for 1797 gold, 10 orns \(ready in 1 h; collect at any Blacksmith\)/);
    assert.equal(g.calls.filter(c => c[0] === 'post').length, 0, 'nothing sent before Confirm');
    assert.deepEqual(g.upgrades, []);
});

test('confirm dismantles the planned items one by one, checks the material, then upgrades', async () => {
    const g = smithGame();
    await g.open();
    g.button(g.panel(), 'Upgrade').click();
    await g.flush();
    g.button(g.panel(), 'Confirm').click();
    for (let i = 0; i < 6; i++) await g.flush();
    const dismantled = g.calls.filter(c => c[0] === 'post' && c[2] && c[2].action === 'dismantle').map(c => c[2].uuid);
    assert.deepEqual(dismantled, ['short', 'clay']);
    assert.deepEqual(g.upgrades, ['axe']);
    assert.match(g.toast.textContent, /Upgrading Fallen Knight's Axe to L2/);
});

test('cancel sends nothing; a dismantle that gives something else stops and is remembered', async () => {
    const g = smithGame();
    await g.open();
    g.button(g.panel(), 'Upgrade').click();
    await g.flush();
    g.button(g.panel(), 'Cancel').click();
    await g.flush();
    assert.equal(g.calls.filter(c => c[0] === 'post').length, 0);

    const h = smithGame();
    h.dismantleResult = () => ({ name: 'Bone' });
    await h.open();
    h.button(h.panel(), 'Upgrade').click();
    await h.flush();
    h.button(h.panel(), 'Confirm').click();
    for (let i = 0; i < 6; i++) await h.flush();
    assert.equal(h.calls.filter(c => c[0] === 'post' && c[2] && c[2].action === 'dismantle').length, 1, 'stopped after the surprise');
    assert.deepEqual(h.upgrades, []);
    assert.match(h.toast.textContent, /Short Sword gave Bone, not Steel/);
    const learned = JSON.parse(h.storage.gigaDismantleYields);
    assert.equal(learned['Short Sword'].broken, true);
});

test('missing material shows where it comes from and offers no confirmation', async () => {
    const g = smithGame();
    g.setInventory(inventory().filter(i => i.uuid !== 'clay'));
    g.storage.gigaQuestShops = JSON.stringify({ shops: { s: { town: 'avalon', townName: 'Avalon', name: 'Shop', type: 0, at: 1,
        items: [{ name: 'Steel', price: 300 }] } } });
    await g.open();
    g.button(g.panel(), 'Upgrade').click();
    await g.flush();
    const text = g.texts(g.panel()).join(' | ');
    assert.match(text, /Missing 1 Steel/);
    assert.match(text, /Steel - 300 gold - Shop, Avalon/);
    assert.equal(g.button(g.panel(), 'Confirm'), null);
});

test('the Blacksmith exposes its shop and an upgrade request reporting success', () => {
    assert.match(commonSource, /window\.gigaSmith = this/);
    assert.match(commonSource, /if \(window\.gigaSmith === this\) window\.gigaSmith = null/);
    assert.match(commonSource, /gigaUpgrade\(uuid, cb\) \{[\s\S]{0,400}item_uuid: uuid,\s*uuid: this\.shop\.uuid,\s*action: "upgrade"/);
});

test('upgrade times are minutes, like the game shows them', () => {
    const { window } = questGame();
    const text = window.__qm.upgradeCostText;
    assert.equal(text({ upgrade_cost_gold: 5, upgrade_cost_time: 0 }), '5 gold');
    assert.equal(text({ upgrade_cost_gold: 5, upgrade_cost_time: 45 }), '5 gold (ready in 45 min; collect at any Blacksmith)');
    assert.equal(text({ upgrade_cost_gold: 5, upgrade_cost_time: 60 }), '5 gold (ready in 1 h; collect at any Blacksmith)');
    assert.equal(text({ upgrade_cost_gold: 5, upgrade_cost_time: 1500 }), '5 gold (ready in 1 d 1 h; collect at any Blacksmith)');
});
