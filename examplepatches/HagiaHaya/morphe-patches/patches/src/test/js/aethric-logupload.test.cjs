// Run with node --test patches/src/test/js/aethric-logupload.test.cjs
// Send To Server: new Battle Log rows go to the player's own receiver on the home network
// (tools/aethric-log-server), so the log no longer has to be copied out by hand.
const { test } = require('node:test');
const assert = require('node:assert/strict');
const { questGame, plain, quick } = require('./aethric-quest-harness.cjs');
const { readFileSync } = require('node:fs');
const { join } = require('node:path');

const URL = 'https://hermes.example.lan/aethric-log/';
const rows = n => Array.from({ length: n }, (_, i) => ({ ts: 20000 + i, type: 'world:monster', outcome: 'won', foes: [{ name: 'Orc' }] }));

function uploadGame(stored = rows(3), reply = () => ({ status: 200, body: { ok: true } })) {
    const storage = { gigaBattleLogLite: JSON.stringify(stored) };
    const g = questGame(storage);
    Object.assign(g.window.currentUser, { uuid: 'a1b2c3d4-e5f6', username: 'MageOne', email: 'me@example.com' });
    g.posts = [];
    g.window.fetch = (url, opts) => {
        const body = JSON.parse(opts.body);
        g.posts.push({ url, opts, body });
        const r = reply(body, g.posts.length);
        if (r instanceof Error) return Promise.reject(r);
        return Promise.resolve({ ok: r.status >= 200 && r.status < 300, status: r.status, json: () => Promise.resolve(r.body) });
    };
    g.storage = storage;
    g.send = async () => { g.window.__qm.sendBattleLog(g.clock.now); for (let i = 0; i < 6; i++) await g.flush(); };
    return g;
}

const sentRows = p => p.body.rows || null;

test('with no server set nothing is sent', async () => {
    const g = uploadGame();
    await g.send();
    assert.equal(g.posts.length, 0);
});

test('new fights are posted once, as plain text (no CORS preflight), with this phone\'s key and the hero', async () => {
    const g = uploadGame();
    g.window.battleLogServer = URL;
    await g.send();
    assert.equal(g.posts.length, 1);
    const p = g.posts[0];
    assert.equal(p.url, 'https://hermes.example.lan/aethric-log/upload');
    assert.equal(p.opts.method, 'POST');
    assert.equal(p.opts.headers['Content-Type'], 'text/plain');
    assert.match(p.body.key, /^[A-Za-z0-9_-]{32}$/);
    assert.deepEqual(plain(p.body.hero), { uuid: 'a1b2c3d4-e5f6', name: 'MageOne' });
    assert.deepEqual(plain(sentRows(p)).map(r => r.ts), [20000, 20001, 20002]);
    assert.doesNotMatch(p.opts.body, /me@example\.com/, 'never the account e-mail');
    // Nothing new: nothing sent, even when asked again later.
    g.clock.now += 10 * 60000;
    await g.send();
    assert.equal(g.posts.length, 1);
    // One more fight: only that one.
    g.storage.gigaBattleLogLite = JSON.stringify(rows(4));
    g.clock.now += 10 * 60000;
    await g.send();
    assert.deepEqual(plain(sentRows(g.posts[1])).map(r => r.ts), [20003]);
    assert.equal(g.posts[1].body.key, p.body.key, 'the same key every time');
});

test('a refused or failed upload is not marked sent and is tried again later, not at once', async () => {
    let mode = 'refuse';
    const g = uploadGame(rows(2), () => (mode === 'refuse' ? { status: 403, body: { ok: false, error: 'not paired' } } : mode === 'down' ? new Error('net') : { status: 200, body: { ok: true } }));
    g.window.battleLogServer = URL;
    await g.send();
    assert.match(g.window.__qm.battleLogSendStatus(), /not paired/);
    g.clock.now += 60000;
    await g.send();
    assert.equal(g.posts.length, 1, 'waits before trying again');
    mode = 'down';
    g.clock.now += 11 * 60000;
    await g.send();
    assert.equal(g.posts.length, 2);
    assert.match(g.window.__qm.battleLogSendStatus(), /not reachable/i);
    mode = 'ok';
    g.clock.now += 11 * 60000;
    await g.send();
    assert.deepEqual(plain(sentRows(g.posts[2])).map(r => r.ts), [20000, 20001], 'the same rows again');
    assert.match(g.window.__qm.battleLogSendStatus(), /^Sent/);
});

test('changing the server address sends at once', async () => {
    const g = uploadGame();
    g.window.battleLogServer = 'https://old.example/aethric-log';
    await g.send();
    g.window.battleLogServer = URL;
    g.window.__qm.battleLogServerChanged();
    await g.send();
    assert.equal(g.posts.length, 2);
});

test('the phone key is made once, kept, and stays out of the saved profile and the battle rows', async () => {
    const g = uploadGame();
    g.window.battleLogServer = URL;
    await g.send();
    const key = g.posts[0].body.key;
    assert.equal(g.storage.gigaLogKey, key);
    g.window.saveProfile();
    assert.doesNotMatch(g.storage.gigaConfig, new RegExp(key));
    assert.doesNotMatch(g.storage.gigaBattleLogLite, new RegExp(key));
    const next = questGame(g.storage);
    assert.equal(next.window.battleLogServer, URL, 'the address is saved with the profile');
});

test('Send To Server is on the Filters tab', () => {
    const g = uploadGame();
    const tab = g.window.__qm.buildFiltersTab();
    const labels = [];
    const walk = n => { if (!n) return; if (typeof n.textContent === 'string') labels.push(n.textContent); (n.children || []).forEach(walk); };
    walk(tab);
    assert.ok(labels.includes('Send To Server'), 'Send To Server row');
});

test('a full batch is followed by the next one without waiting', () => {
    assert.match(quick, /LOG_BATCH = 500/);
    assert.match(quick, /\.length >= LOG_BATCH[\s\S]{0,200}setTimeout/);
});

test('the receiver keeps the phone key only as a hash and appends rows only', () => {
    const server = readFileSync(join(__dirname, '../../../../tools/aethric-log-server/server.py'), 'utf8');
    assert.match(server, /sha256\(key/);
    assert.doesNotMatch(server, /def do_DELETE|def do_PUT/);
});
