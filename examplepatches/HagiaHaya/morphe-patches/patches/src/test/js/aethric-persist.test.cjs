// Run with node --test patches/src/test/js/aethric-persist.test.cjs
// Every setting the Quick Hacks menu changes must survive a restart (saveProfile/loadProfile).
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { readFileSync } = require('node:fs');
const { join } = require('node:path');
const { questGame, quick } = require('./aethric-quest-harness.cjs');

const kt = readFileSync(join(__dirname, '../../main/kotlin/app/hagiahaya/patches/aethric/GigaAethricPatch.kt'), 'utf8');
const globalsJs = kt.split('GIGA_GLOBALS_JS = """')[1].split('"""')[0];
const saveBody = globalsJs.split('window.saveProfile')[1].split('window.loadProfile')[0];
const savedKeys = new Set([...saveBody.matchAll(/(\w+): window\.\1\b/g)].map(m => m[1]));

// Globals the menu writes that are runtime state, not settings.
const RUNTIME = new Set(['allowWalk', 'gigaQuickhacksOpen', 'mobsToIgnore', 'sessionStarted',
    'totalExperience', 'totalGold', 'totalOrns', 'autoBattle', 'gigaSessionStats']);

function menuWrittenGlobals() {
    const out = new Set();
    const bodies = [...quick.matchAll(/function (build\w+Tab|buildTownTourRows|setAutoBattle)\([^)]*\)[\s\S]*?\n    }\n/g)].map(m => m[0]);
    for (const body of bodies) for (const m of body.matchAll(/window\.(\w+)\s*=(?!=)/g)) out.add(m[1]);
    const hacks = quick.match(/var HACKS = \[([\s\S]*?)\];/);
    if (hacks) for (const m of hacks[1].matchAll(/key: '(\w+)'/g)) out.add(m[1]);
    return out;
}

test('every setting the menu changes is in the saved profile', () => {
    const missing = [...menuWrittenGlobals()].filter(k => !RUNTIME.has(k) && !savedKeys.has(k));
    assert.deepEqual(missing, []);
});

const CHANGED = {
    activateAutoBattle: true, autoContinue: true, autoRefresh: true, autoGather: true, autoArena: true,
    autoWalk: 2, walkFrequency: 1, walkDelay: 20000, partyBattleType: 2, shouldPartyBattle: true,
    hideMobs: true, currentZoom: 0.8
};

test('auto battle, continue, heal, gather, rematch, walk, party, mob bar and zoom survive a restart', () => {
    const storage = {};
    const g = questGame(storage);
    for (const [k, v] of Object.entries(CHANGED)) g.window[k] = v;
    g.window.saveProfile();
    const next = questGame(storage).window;
    for (const [k, v] of Object.entries(CHANGED)) assert.equal(next[k], v, k);
    assert.equal(next.autoBattle, true, 'autoBattle mirrors activateAutoBattle');
});

test('an old profile without the new keys keeps the defaults', () => {
    const storage = { gigaConfig: JSON.stringify({ autoExit: true }) };
    const w = questGame(storage).window;
    assert.equal(w.autoContinue, false);
    assert.equal(w.activateAutoBattle, false);
    assert.equal(w.currentZoom, 1);
    assert.equal(w.walkDelay, 10000);
});

test('a saved zoom is applied when Quick Hacks starts', () => {
    assert.match(quick, /currentZoom[\s\S]{0,200}document\.body\.style\.zoom/);
    const start = quick.split('function syncAllLoops')[1];
    assert.match(start, /applySavedZoom\(\)/);
});
