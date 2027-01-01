// Run with node --test patches/src/test/js/aethric-autocontinue.test.cjs
// Auto Continue must click the Continue button itself, not the card's button wrapper.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame } = require('./aethric-quest-harness.cjs');

function el(tag, cls, text, kids = []) {
    const e = { tagName: tag.toUpperCase(), className: cls, children: kids, clicked: 0,
        getClientRects: () => [1], closest: () => null, click() { this.clicked++; } };
    Object.defineProperty(e, 'textContent', { get: () => (text || '') + kids.map(k => k.textContent).join('') });
    e.querySelector = sel => {
        const want = sel.split(',').map(s => s.trim());
        const walk = list => { for (const k of list) { if (matches(k, want)) return k; const d = walk(k.children); if (d) return d; } return null; };
        return walk(kids);
    };
    return e;
}
function matches(e, sels) {
    return sels.some(s => (s === 'a' && e.tagName === 'A') || (s === 'button' && e.tagName === 'BUTTON') ||
        (s === '.button' && /(^| )button( |$)/.test(e.className)) || (s === '[class*="button"]' && /button/.test(e.className)));
}

test('Continue on a game card clicks the button, not its .orna-card-buttons wrapper', () => {
    const { window, document } = questGame();
    // "Waygate Found" card: <div class="orna-card-buttons"><a class="button button-cta">Continue</a></div>
    const button = el('a', 'button button-block button-cta button-lg', 'Continue');
    const wrapper = el('div', 'orna-card-buttons', '', [button]);
    const all = [wrapper, button]; // document order: wrapper first
    document.querySelectorAll = sel => all.filter(e => matches(e, sel.split(',').map(s => s.trim())));
    const found = window.__qm.findClickableByText('Continue');
    assert.equal(found, button);
});

test('Battle Action (Attack or Slot 1) survives a reload', () => {
    const storage = {};
    const g = questGame(storage);
    g.window.battleAttack = false;
    g.window.saveProfile();
    assert.equal(questGame(storage).window.battleAttack, false);
});
