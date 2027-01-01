// Run with node --test patches/src/test/js/aethric-arena.test.cjs
// Auto Rematch: Rematch on the arena result card, and the Arena of Blades' own Hold to Battle.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, read } = require('./aethric-quest-harness.cjs');
const { readdirSync } = require('node:fs');
const { join } = require('node:path');
const commonSource = read('bundles/' + readdirSync(join(__dirname, '../../main/resources/aethric/bundles')).find(f => f.startsWith('common-')));

function button(cls, text) {
    const classes = cls.split(' ');
    return {
        tagName: 'A', className: cls, textContent: text, disabled: false, clicked: 0, events: [],
        classList: { contains: c => classes.includes(c) },
        getClientRects: () => [1], closest: () => null, querySelector: () => null,
        click() { this.clicked++; },
        dispatchEvent(e) { this.events.push(e.type); return true; }
    };
}

function arenaGame(...buttons) {
    const g = questGame();
    g.window.autoQuest = false;
    g.window.autoArena = true;
    g.context.MouseEvent = function (type) { this.type = type; };
    g.document.querySelector = sel => buttons.find(b => sel.split(',').some(s =>
        s.trim().startsWith('.') && b.classList.contains(s.trim().slice(1)))) || null;
    g.document.querySelectorAll = () => buttons;
    return g;
}

const holdToBattle = (extra = '') => button('button button-hold button-block giga-arena-battle button-lg button-cta' + extra, 'Hold to Battle');
const rematch = (extra = '') => button('button giga-arena-rematch button-lg' + extra, 'Rematch');

test('back at the Arena of Blades, Auto Rematch holds Hold to Battle (press, no release)', () => {
    const hold = holdToBattle();
    const g = arenaGame(hold);
    g.window.__qm.performArena();
    assert.deepEqual(hold.events, ['mousedown'], 'a release before the hold time would cancel it');
    assert.equal(hold.clicked, 0);
});

test('Hold to Battle is left alone without tokens, while matchmaking or during a fight', () => {
    const empty = holdToBattle(' button-disabled');
    arenaGame(empty).window.__qm.performArena();
    assert.deepEqual(empty.events, []);
    const hold = holdToBattle();
    const g = arenaGame(hold);
    g.window.inBattle = true; // the guild screen stays mounted under the battle
    g.window.__qm.performArena();
    assert.deepEqual(hold.events, []);
});

test('the result card Rematch is clicked, and not again while the game is already matching', () => {
    const r = rematch();
    const g = arenaGame(r, holdToBattle());
    g.window.inBattle = true;
    g.window.__qm.performArena();
    assert.equal(r.clicked, 1);
    const busy = rematch(' button-disabled');
    const g2 = arenaGame(busy);
    g2.window.inBattle = true;
    g2.window.__qm.performArena();
    assert.equal(busy.clicked, 0, 'a second click starts a second matchmaking and leaks its poll timer');
});

test('the game marks the solo Hold to Battle and the Rematch button for Auto Rematch', () => {
    assert.match(commonSource, /key: "solo",\s*"extra-class": "giga-arena-battle",\s*time: 200,[\s\S]{0,200}onOnFinish: e\.startMatchmaking/);
    assert.match(commonSource, /onOnClick: e\.arenaRematch,\s*"extra-class": "giga-arena-rematch",/);
});

test('Auto Exit does not flee PvP fights that offer a rematch', () => {
    assert.match(commonSource, /window\.autoExit && !this\.replay && !this\.finished && !this\.battle\.isArenaBattle && !this\.battle\.hasRematch\)/);
});
