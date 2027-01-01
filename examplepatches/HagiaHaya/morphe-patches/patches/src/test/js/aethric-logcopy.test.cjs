// Run with node --test patches/src/test/js/aethric-logcopy.test.cjs
// Battle Log copy for the phone: the app's WebView cannot download files, and a long paste into
// the chat was cut off. The log is copied in parts (CSV, JSON, or gzip+base64 "compressed"), and
// "New since last copy" copies only fights not sent before.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const zlib = require('node:zlib');
const { questGame, plain } = require('./aethric-quest-harness.cjs');

function rowsOf(n, from = 1) {
    return Array.from({ length: n }, (_, i) => ({ id: from + i, ts: 1798200000000 + (from + i) * 1000, type: 'world:monster', outcome: 'won',
        hero: { level: 160, attack: 626, hp: 2790, total_hp: 2790 }, foes: [{ name: 'Warg ' + (from + i), level: 160, total_hp: 1280 }], exp: 1000 + i, items: ['Bone'] }));
}

function game() {
    const g = questGame();
    // Web platform pieces the WebView has (the test sandbox gets them from Node).
    Object.assign(g.window, { CompressionStream, Blob, Response, btoa, TextEncoder });
    return g;
}

test('CSV parts stay under the size and each starts with the header; no fight is lost or repeated', async () => {
    const g = game();
    const parts = plain(await g.window.__qm.battleExportParts(rowsOf(60), 'csv', 4000));
    assert.ok(parts.length > 1);
    const header = parts[0].split('\n')[0];
    const names = [];
    for (const p of parts) {
        assert.ok(p.length <= 4000, String(p.length));
        const lines = p.trim().split('\n');
        assert.equal(lines[0], header);
        lines.slice(1).forEach(l => names.push(l.split(',')[header.split(',').indexOf('foe1_name')]));
    }
    assert.deepEqual(names, rowsOf(60).map(r => r.foes[0].name));
});

test('JSON parts are each a valid array; together they are the whole log', async () => {
    const g = game();
    const parts = plain(await g.window.__qm.battleExportParts(rowsOf(40), 'json', 3000));
    assert.ok(parts.length > 1);
    const all = parts.flatMap(p => JSON.parse(p));
    assert.deepEqual(all.map(r => r.id), rowsOf(40).map(r => r.id));
});

test('compressed parts are labelled lines that decode (base64 + gunzip) back to the rows', async () => {
    const g = game();
    const parts = plain(await g.window.__qm.battleExportParts(rowsOf(300), 'gz', 2000));
    assert.ok(parts.length >= 1);
    const m = parts.map(p => /^GIGALOG1 (\d+)\/(\d+) (\w+) ([A-Za-z0-9+/=]+)$/.exec(p));
    assert.ok(m.every(Boolean), parts[0].slice(0, 60));
    assert.ok(parts.every(p => p.length <= 2000));
    assert.ok(m.every(x => x[2] === String(parts.length) && x[3] === m[0][3]));
    const b64 = m.sort((a, b) => a[1] - b[1]).map(x => x[4]).join('');
    const rows = JSON.parse(zlib.gunzipSync(Buffer.from(b64, 'base64')).toString('utf8'));
    assert.deepEqual(rows.map(r => r.id), rowsOf(300).map(r => r.id));
    const csvSize = (await g.window.__qm.battleExportParts(rowsOf(300), 'csv', 1e9))[0].length;
    assert.ok(b64.length < csvSize / 3, b64.length + ' vs ' + csvSize);
});

test('"New since last copy" leaves out fights already copied', async () => {
    const g = game();
    const { window } = g;
    window.__qm.markBattlesCopied(rowsOf(10));
    const fresh = plain(window.__qm.battlesToCopy(rowsOf(15), 'new'));
    assert.deepEqual(fresh.map(r => r.id), [11, 12, 13, 14, 15]);
    assert.equal(window.__qm.battlesToCopy(rowsOf(15), 'all').length, 15);
});

test('the Battle Log section has the copy settings and the Prepare Copy button', () => {
    const g = game();
    const labels = [];
    const walk = n => { if (!n) return; if (typeof n.textContent === 'string' && n.textContent) labels.push(n.textContent); (n.children || []).forEach(walk); };
    walk(g.window.__qm.buildFiltersTab());
    for (const l of ['Copy What', 'Copy As', 'Part Size', 'Prepare Copy']) assert.ok(labels.includes(l), l);
});
