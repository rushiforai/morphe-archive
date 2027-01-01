// Run with node --test patches/src/test/js/aethric-qa-pass.test.cjs
// Bugs found while playing the test hero: a token leak, Auto Heal storms, Auto Continue opening
// notifications, a false empty-bag toast and session XP that only counted after opening Filters.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync, readdirSync } = require('node:fs');
const { join } = require('node:path');
const { questGame } = require('./aethric-quest-harness.cjs');

const RES = join(__dirname, '../../main/resources/aethric');
const KT = join(__dirname, '../../main/kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt');

test('no shipped script sends anything to a third-party host or keeps the session id in a global', () => {
    const files = [join(RES, 'giga-quickhacks.js'), KT].concat(readdirSync(join(RES, 'bundles')).map(f => join(RES, 'bundles', f)));
    for (const f of files) {
        const src = readFileSync(f, 'utf8');
        assert.ok(!/pythonanywhere/i.test(src), f + ' posts to pythonanywhere');
        assert.ok(!/currentSID/.test(src), f + ' copies the session id into window.currentSID');
    }
});

function healGame({ hp = 100, mana = 100, items = [], inventory } = {}) {
    const g = questGame();
    const { window } = g;
    Object.assign(window.currentUser, { hp: 1000, current_hp: hp, mana: 300, current_mana: mana });
    window.autoRefresh = true;
    const calls = [];
    window.gigaPlayer = {
        loading: false,
        useableHealItems: items,
        inventory: inventory || items,
        user: window.currentUser,
        heal: null, // what the next autoheal answer sets: {hp, mana}
        autoHeal(cb) {
            calls.push({ hp: window.currentUser.current_hp, mana: window.currentUser.current_mana });
            const r = this.heal;
            if (r) { window.currentUser.current_hp = r.hp; window.currentUser.current_mana = r.mana; }
            cb && cb();
        }
    };
    const heal = () => window.__qm.performAutoHeal();
    return Object.assign(g, { calls, heal });
}

const largeHp = { name: 'Large Health Potion', icon: 'img/useables/large_health_potion.png', count: 10 };
const largeMana = { name: 'Large Mana Potion', icon: 'img/useables/large_mana_potion.png', count: 10 };
const elixir = { name: 'Elixir', icon: 'img/useables/small_elixir.png', count: 10 };

test('Auto Heal does not ask the server to heal mana when no mana potion is held', () => {
    const g = healGame({ hp: 1000, mana: 30, items: [largeHp, elixir] });
    for (let i = 0; i < 50; i++) { g.heal(); g.clock.now += 1200; }
    assert.equal(g.calls.length, 0);
});

test('Auto Heal still heals low mana when a mana potion is held', () => {
    const g = healGame({ hp: 1000, mana: 30, items: [largeHp, largeMana] });
    g.window.gigaPlayer.heal = { hp: 1000, mana: 300 };
    g.heal();
    assert.equal(g.calls.length, 1);
});

test('an autoheal that changed nothing is not repeated every few seconds', () => {
    const g = healGame({ hp: 500, mana: 300, items: [largeHp] });
    g.window.gigaPlayer.heal = { hp: 500, mana: 300 }; // the server used nothing
    for (let i = 0; i < 50; i++) { g.heal(); g.clock.now += 1200; } // one minute
    assert.equal(g.calls.length, 1);
});

test('after an autoheal that changed nothing, losing more HP heals again', () => {
    const g = healGame({ hp: 500, mana: 300, items: [largeHp] });
    g.window.gigaPlayer.heal = { hp: 500, mana: 300 };
    g.heal();
    g.clock.now += 5000;
    g.window.currentUser.current_hp = 300; // a fight later
    g.window.gigaPlayer.heal = { hp: 1000, mana: 300 };
    g.heal();
    assert.equal(g.calls.length, 2);
});

test('No healing items left is not shown while the bag is still loading (empty inventory)', () => {
    const g = healGame({ hp: 300, items: [], inventory: [] });
    g.heal();
    assert.notEqual(g.toast.textContent, 'No healing items left');
});

test('No healing items left is shown when the loaded bag has no healing item', () => {
    const g = healGame({ hp: 300, items: [], inventory: [{ name: 'Bone', icon: 'img/materials/bone.png', count: 1 }] });
    g.heal();
    assert.equal(g.toast.textContent, 'No healing items left');
});

function domEl(tag, cls, text, parent) {
    const e = { tagName: tag.toUpperCase(), className: cls, children: [], parent, clicked: 0,
        getClientRects: () => [1], click() { this.clicked++; }, querySelector: () => null };
    e.closest = sel => {
        if (sel.indexOf('#giga') === 0) return null;
        for (let p = e; p; p = p.parent) if (sel.split(',').some(s => s.trim() === '.' + p.className.split(' ')[0])) return p;
        return null;
    };
    Object.defineProperty(e, 'textContent', { get: () => text || '' });
    return e;
}

test('Auto Continue dismisses an achievement notification instead of pressing its Open', () => {
    const { window, document } = questGame();
    const note = domEl('div', 'notification', '');
    const open = domEl('a', 'button button-primary', 'Open', note);
    const dismiss = domEl('a', 'button', 'Dismiss', note);
    document.querySelectorAll = () => [open, dismiss];
    window.__qm.performContinue();
    assert.equal(open.clicked, 0);
    assert.equal(dismiss.clicked, 1);
});

test('Auto Continue still presses Open outside notifications', () => {
    const { window, document } = questGame();
    const open = domEl('a', 'button', 'Open');
    document.querySelectorAll = () => [open];
    window.__qm.performContinue();
    assert.equal(open.clicked, 1);
});

test('session XP counts from the start, before the Filters tab was ever opened', () => {
    const { window } = questGame();
    window.currentUser.experience = 1000;
    window.__qm.trackFights(20000); // the 1 s stats interval runs from page load
    window.currentUser.experience = 1500;
    assert.equal(window.__qm.sessionXp(), 500);
});
