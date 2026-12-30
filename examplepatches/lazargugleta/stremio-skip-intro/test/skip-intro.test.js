// Run: node --test test/skip-intro.test.js
const test = require('node:test');
const assert = require('node:assert');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

const source = fs.readFileSync(path.join(__dirname, '../skip-intro.plugin.js'), 'utf8');

/** Loads the plugin with just enough of a browser around it. */
function load(fetch, library = [], StremioEnhancedAPI, edits = {}, store = new Map()) {
  const element = () => ({ style: {}, classList: { add() {}, remove() {}, toggle() {} }, append() {}, appendChild() {}, remove() {}, addEventListener() {}, setAttribute() {}, querySelector: () => null, querySelectorAll: () => [] });
  const window = { addEventListener() {}, removeEventListener() {}, dispatchEvent() {} };
  const timers = [];
  vm.runInNewContext(source, {
    window, fetch, StremioEnhancedAPI, AbortController, URL, URLSearchParams, TextDecoder, TextEncoder, performance, btoa, atob,
    OfflineAudioContext: class {},
    document: { addEventListener() {}, removeEventListener() {}, createElement: element, getElementById: () => null, querySelector: () => null, head: element(), body: element(), documentElement: element() },
    location: { hash: '' }, localStorage: { getItem: (key) => key === 'skipintro.library.v1' ? JSON.stringify(library) :
      key.startsWith('skipintro.edits.') ? JSON.stringify(edits) : store.get(key) ?? null,
      setItem: (key, value) => store.set(key, value) },
    console: { log() {}, warn() {}, error() {} }, CustomEvent: class {},
    setTimeout: (run, ms) => timers.push({ run, ms }), clearTimeout() {}, setInterval: () => 0, clearInterval() {}, requestAnimationFrame() {},
  });
  return { plugin: window.SkipIntro, timers, window };
}
const { parseMkvChapters, alignToChapters, mergeSegments } = load().plugin._internals;
const plain = (x) => JSON.parse(JSON.stringify(x)); // objects from the vm have other prototypes

test('Enhanced saves to the same settings store it reads and reports a refused save', async () => {
  const api = { values: {}, getSetting(key) { return this.values[key]; },
    saveSetting(key, val) { this.values[key] = val; return true; } };
  const { saveSetting } = load(null, [], api).plugin._internals;
  await saveSetting('si_intro', 'off');
  const reboot = load(null, [], api).plugin;
  await new Promise(setImmediate);
  assert.equal(reboot.settings.si_intro, 'off');
  api.saveSetting = () => false;
  await assert.rejects(saveSetting('si_intro', 'button'), /not saved/);
  api.setSetting = (key, val) => { api.values[key] = val; };
  delete api.saveSetting;
  await saveSetting('si_intro', 'auto');
  assert.equal(api.values.si_intro, 'auto');
});

async function paired(rows, { tamper = false, server = 'http://192.168.1.20:8796', library, edits } = {}) {
  const crypto = require('node:crypto');
  const code = 'a'.repeat(64);
  const mac = (text) => crypto.createHmac('sha256', code).update(text).digest('hex');
  const seen = [];
  const { plugin, window } = load(async (url, init) => {
    seen.push({ url, init });
    const [, token, nonce] = url.match(/\/v1\/([a-f0-9]{64})\/([a-f0-9]{32})$/);
    const payload = JSON.stringify(token === mac('id:tt123:1:2') ? rows : []);
    const proof = mac('reply:' + token + ':' + (tamper ? 'stale' : nonce) + ':' + payload);
    const body = JSON.stringify({ payload, proof });
    return new Response(body, { headers: { 'content-length': String(body.length) } });
  }, library, { getSetting: (key) => key === 'si_jellyfin_pair' ? server + '#' + code : null }, edits);
  window.crypto = crypto.webcrypto;
  await new Promise(setImmediate);
  Object.assign(plugin.settings, { si_tidb: false, si_aniskip: false, si_chapters: false });
  return { plugin, seen, code };
}

test('paired playback reads fresh markers, preserves separate ads and sends no plaintext IDs or credentials', async () => {
  const rows = [{ duration: 90, segments: [{ type: 'intro', start: 0, end: 20 },
    { type: 'commercial', start: 36, end: 45 }, { type: 'commercial', start: 65, end: 70 }] }];
  const { plugin, seen, code } = await paired(rows);
  const info = { videoId: 'tt123:1:2', streamUrl: 'https://private.test/file?ticket=private' };
  const get = () => plugin._internals.resolveSegments(info, 90.9);
  const first = await get();
  assert.equal(first.segments.length, 3);
  assert.equal(first.segments[0].source, 'Jellyfin');
  rows[0].segments[0].end = 21;
  assert.equal((await get()).segments[0].skipTo, 21);
  assert.equal(seen.length, 2);
  assert.notEqual(seen[0].url, seen[1].url);
  assert.equal(seen[0].init.credentials, 'omit');
  assert.equal(seen[0].init.redirect, 'error');
  assert.equal(seen[0].init.referrerPolicy, 'no-referrer');
  for (const secret of [code, info.videoId, 'private.test']) {
    assert.ok(!JSON.stringify([seen, plugin.settings, plugin.status()]).includes(secret));
  }
});

test('a saved import waits for the bridge and remains available as a fallback', async () => {
  const id = 'tt123:1:2';
  const item = (end) => ({ id, duration: 90, segments: [{ type: 'intro', start: 0, end }] });
  const library = [item(40)];
  for (const tamper of [false, true]) {
    const { plugin } = await paired([item(20)], { library, tamper });
    const early = [];
    const result = await plugin._internals.resolveSegments({ videoId: id }, 90,
      (local) => early.push(...local.segments.map((s) => s.skipTo)));
    const target = tamper ? 40 : 20;
    assert.deepEqual(early, [target]);
    assert.equal(result.segments[0].skipTo, target);
  }
  const { plugin, seen } = await paired([item(20)], { library, edits: { manualOnly: true } });
  assert.equal((await plugin._internals.resolveSegments({ videoId: id }, 90)).segments.length, 0);
  assert.equal(seen.length, 0);
});

test('live lookups reject an incorrect runtime, duplicate cuts, stale proofs and invalid ranges', async () => {
  const row = { duration: 90, segments: [{ type: 'intro', start: 0, end: 20 }] };
  for (const [rows, duration, tamper] of [[[row], 92], [[row, row], 90], [[row], 90, true],
    [[{ ...row, segments: [{ type: 'intro', start: -1, end: 10 }] }], 90]]) {
    const { plugin } = await paired(rows, { tamper });
    assert.equal((await plugin._internals.resolveSegments({ videoId: 'tt123:1:2' }, duration)).segments.length, 0);
  }
});

test('the live bridge uses trusted alternate IDs and ignores direct links and disallowed URLs', async () => {
  const rows = [{ duration: 90, segments: [{ type: 'intro', start: 0, end: 20 }] }];
  const { plugin, seen } = await paired(rows);
  await plugin._internals.resolveSegments({ videoId: 'local:abcd' }, 90);
  assert.equal(seen.length, 0);
  const info = { videoId: 'tmdb:99:1:2', imdbId: 'tt123' };
  assert.equal((await plugin._internals.resolveSegments(info, 90)).segments.length, 1);
  assert.equal(seen.length, 2);
  for (const server of ['http://example.test', 'http://169.254.169.254', 'https://user:pw@example.test', 'file:///local']) {
    const test = await paired(rows, { server });
    await test.plugin._internals.resolveSegments(info, 90);
    assert.equal(test.seen.length, 0);
  }
});

test('a direct stream has a stable edit key without revealing its URL', async () => {
  const { plugin, window } = load();
  window.crypto = require('node:crypto').webcrypto;
  const url = 'https://example.test/file.mkv?token=example';
  window.core = { getState: async () => ({ title: url, stream: { type: 'Ready', content: { url } } }) };
  const c = plugin.controller;
  c.video = { duration: 800 };
  c.load = () => {};
  await c.pollInfo();
  const id = c.info.videoId;
  assert.match(id, /^local:[0-9a-f]{64}$/);
  assert.equal(c.info.name, null);
  c.reset();
  await c.pollInfo();
  assert.equal(c.info.videoId, id);
  window.core = { getState: async () => ({ selected: { subtitlesPath: { id: 'tt112233' } } }) };
  await c.pollInfo();
  assert.equal(c.info.videoId, 'tt112233');
});

test('IMDb lookup uses the compact anime map when the full download fails', async () => {
  const calls = [];
  const { plugin } = load(async (url) => {
    calls.push(url.split('/').pop());
    return calls.length === 1 ? new Response('', { status: 503 })
      : Response.json([{ imdb_id: ['tt22248376'], mal_id: 52991, tvdb_id: 424536, season: { tvdb: 1 } }]);
  });
  const { AnimeMap, parseVideoId, resolveAnime } = plugin._internals;
  const idx = await AnimeMap.load();
  const anime = resolveAnime(idx, parseVideoId('tt22248376:1:27'));
  assert.deepEqual(calls, ['anime-list-full.json', 'anime-list-mini.json']);
  assert.equal(anime.mal, 52991);
  assert.equal(anime.ep, 27);
  assert.equal(await AnimeMap.load(), idx);
  assert.equal(calls.length, 2);
});

/** The start of a Matroska file with these chapter times (seconds). */
function mkv(starts, titles = []) {
  const el = (id, body) => {
    const size = Buffer.alloc(4);
    size.writeUInt32BE((0x10000000 | body.length) >>> 0);
    return Buffer.concat([Buffer.from(id, 'hex'), size, body]);
  };
  const atoms = starts.map((s, i) => {
    const ns = Buffer.alloc(8);
    ns.writeBigUInt64BE(BigInt(Math.round(s * 1e9)));
    const title = titles[i] ? el('80', el('85', Buffer.from(titles[i]))) : Buffer.alloc(0);
    return el('b6', Buffer.concat([el('91', ns), title]));
  });
  const chapters = el('1043a770', el('45b9', Buffer.concat(atoms)));
  return new Uint8Array(Buffer.concat([el('1a45dfa3', Buffer.alloc(4)), el('18538067', Buffer.concat([chapters, el('1f43b675', Buffer.alloc(16))]))]));
}

// House of Cards S4E1 and S3E10: TheIntroDB's answers and the chapters of a disc release with a recap up front.
const S4E1 = {
  duration: 2961.98,
  api: { intro: [{ start_ms: 74917, end_ms: 167298, submission_count: 26 }], recap: [{ start_ms: 0, end_ms: 0, submission_count: 1 }], credits: [{ start_ms: 2780815, end_ms: null, submission_count: 22 }] },
  chapters: [0, 46.046, 211.878, 613.071, 1241.574, 1837.461, 2303.676, 2820.609],
};
const S3E10 = {
  duration: 3446.3,
  list: [{ type: 'outro', start: 0, end: 102.436, votes: 1 }, { type: 'outro', start: 3266.241, end: 3446.3, votes: 20 }],
  chapters: [0, 48.757, 148.482, 708.374, 1256.255, 1739.238, 2380.211, 3133.756, 3308.222],
};
const info = { videoId: 'tt1856010:4:1', imdbId: 'tt1856010', season: 4, episode: 1, streamUrl: 'http://127.0.0.1:11470/x/0' };
const server = (apiStatus, fileStatus = 206) => async (url) => (String(url).startsWith(info.streamUrl)
  ? new Response(mkv(S4E1.chapters), { status: fileStatus })
  : new Response(JSON.stringify(S4E1.api), { status: apiStatus() }));

test('chapters are read from a Matroska file', () => {
  assert.deepEqual(plain(parseMkvChapters(mkv([0, 46.046, 211.878]))), [0, 46.046, 211.878]);
});
test('other and broken files have no chapters', () => {
  assert.equal(parseMkvChapters(new Uint8Array(0)).length, 0);
  assert.equal(parseMkvChapters(new Uint8Array([0, 0, 0, 32, 102, 116, 121, 112])).length, 0);
  const file = mkv([0, 46, 211]);
  for (let n = 0; n < file.length; n++) parseMkvChapters(file.slice(0, n)); // cut anywhere: no exception
});

test('named chapters work offline and keep multiple sponsor breaks across the episode', async () => {
  const bytes = mkv([0, 25, 90, 200, 226, 750, 795, 910, 980],
    ['Previously on…', 'OP', 'Story', '[SponsorBlock] Sponsor', 'Story', 'Commercial', 'Story', 'ED', '次回予告']);
  const { plugin } = load(async (url) => {
    assert.equal(url, info.streamUrl);
    return new Response(bytes, { status: 206 });
  });
  plugin.settings.si_aniskip = plugin.settings.si_tidb = false;
  const { segments } = await plugin._internals.resolveSegments(info, 1000);
  assert.deepEqual(plain(segments.map((s) => [s.type, s.start, s.end])), [
    ['recap', 0, 25], ['intro', 25, 90], ['commercial', 200, 226], ['commercial', 750, 795],
    ['outro', 910, 980], ['preview', 980, 1000],
  ]);
  plugin.settings.si_chapters = false;
  assert.equal((await plugin._internals.resolveSegments(info, 1000)).segments.length, 0);
});
test('local chapters work while a lookup is pending and stale results stay out of the next video', async () => {
  let finish;
  const network = new Promise((resolve) => { finish = resolve; });
  const bytes = mkv([0, 45], ['OP', 'Story']);
  const { plugin } = load((url) => url === info.streamUrl ? new Response(bytes, { status: 206 }) : network);
  plugin.settings.si_aniskip = false;
  const c = plugin.controller;
  const pending = c.load(info, 1000);
  await new Promise(setImmediate);
  assert.equal(c.loading, true);
  assert.equal(c.activeSegment(1).source, 'Chapter');
  c.reset();
  finish(new Response(JSON.stringify(S4E1.api)));
  await pending;
  assert.equal(c.segments.length, 0);
  assert.equal(c.lastResult, null);
});

test('chapter detection uses explicit ends, avoids partial words and rejects overlong intros', () => {
  const atoms = [{ start: 0, title: 'Opening the door' }, { start: 10, title: 'Intro' },
    { start: 401, title: 'Ad', end: 426 }, { start: 640, title: 'Red' }];
  const result = load().plugin._internals.chapterSegments(atoms, atoms.map((a) => a.start), 700);
  assert.deepEqual(plain(result), [{ type: 'commercial', start: 401, end: 426, source: 'Chapter' }]);
});

test('localized MKV labels work as whole chapter titles in all supported scripts', () => {
  const { chapterSegments } = load().plugin._internals;
  const titles = fs.readFileSync(path.join(__dirname, 'chapter-names.tsv'), 'utf8');
  for (const row of titles.trim().split(/\r?\n/)) {
    const [locale, opening, recap, credits, preview] = row.split('\t');
    const atoms = [];
    const starts = parseMkvChapters(mkv([0, 16, 40, 130, 160, 185], [recap, opening, 'Story', credits, preview, 'End']), atoms);
    const found = chapterSegments(atoms, starts, 200);
    assert.deepEqual(plain(found.map((s) => s.type)), ['recap', 'intro', 'outro', 'preview'], locale);
  }
  const standalone = (title) => chapterSegments([{ title, start: 0, end: 20 }], [], 90);
  assert.equal(standalone('  GE\u0301NE\u0301RIQUE   de   de\u0301but...  ')[0].type, 'intro');
  assert.equal(standalone('Vorspann der Geschichte').length, 0);
  assert.equal(standalone('Next time we travel').length, 0);
  assert.equal(chapterSegments([{ title: 'Opening', start: 0 }], [0], 90).length, 0);
});

test('times move to the chapters when the file opens with a recap', async () => {
  const { segments } = await load(server(() => 200)).plugin._internals.resolveSegments(info, S4E1.duration);
  const [intro, outro] = segments;
  assert.equal(segments.length, 2);
  assert.ok(Math.abs(intro.start - 119.5) < 0.1 && Math.abs(intro.end - 211.878) < 0.01);
  assert.ok(Math.abs(outro.start - 2820.609) < 0.01 && outro.isTail);
});
test('a server without range support is not used', async () => {
  const { segments } = await load(server(() => 200, 200)).plugin._internals.resolveSegments(info, S4E1.duration);
  assert.equal(segments[0].start, 74.917);
});
test('times stay when the chapters do not confirm a move', () => {
  const list = [{ type: 'intro', start: 60, end: 150, votes: 9 }, { type: 'outro', start: 2500, end: 2600, votes: 9 }];
  for (const chapters of [[0, 60, 150, 900, 2500], [0, 50, 700, 1400, 2100], [0, 90, 180, 1300, 2502], [0, 300, 600, 900], [0], []]) {
    assert.deepEqual(plain(alignToChapters(list, chapters, 2600)), list);
  }
});
test('an intro filed as credits is used as the intro', () => {
  const segs = mergeSegments([alignToChapters(S3E10.list, S3E10.chapters, S3E10.duration)], S3E10.duration);
  assert.deepEqual(plain(segs.map((s) => [s.type, Math.round(s.start), Math.round(s.end)])), [['intro', 49, 148], ['outro', 3308, 3446]]);
});

test('an intro filed as credits replaces a listed intro from another release', () => {
  // House of Cards S4E12.
  const duration = 2768.566;
  const chapters = [0, 98.307, 435.268, 1174.965, 1656.238, 2356.938, 2627.5];
  const intro = (votes, starts = chapters) => mergeSegments([alignToChapters([
    { type: 'intro', start: 62.3, end: 159.5, votes }, { type: 'outro', start: 0, end: 102.019, votes: 1 },
    { type: 'outro', start: 2633.543, end: duration, votes: 11 },
  ], starts, duration)], duration).filter((s) => s.type === 'intro').map((s) => [s.start, s.end]);
  assert.deepEqual(plain(intro(1)), [[0, 98.307]]);
  assert.deepEqual(plain(intro(2)), [[62.3, 159.5]]); // more votes
  assert.deepEqual(plain(intro(1, [0, 98.307, 160, 2627.5])), [[62.3, 159.5]]); // confirmed by a chapter
  assert.deepEqual(plain(intro(1, [])), [[62.3, 159.5]]);
});

test('credits in the first half are ignored', () => {
  const segs = mergeSegments([S3E10.list], S3E10.duration);
  assert.deepEqual(plain(segs.map((s) => s.start)), [3266.241]);
});
test('the entry with the most votes wins, and separate credits are kept', () => {
  const segs = mergeSegments([[
    { type: 'intro', start: 10, end: 40, votes: 1 }, { type: 'intro', start: 100, end: 160, votes: 8 },
    { type: 'outro', start: 1200, end: 1250, votes: 5 }, { type: 'outro', start: 1300, end: 1400, votes: 2 },
  ]], 1400);
  assert.deepEqual(plain(segs.map((s) => s.start)), [100, 1200, 1300]);
});
test('AniSkip wins over TheIntroDB, and credits still skip the preview', () => {
  const segs = mergeSegments([
    [{ type: 'intro', start: 10, end: 100, source: 'AniSkip' }],
    [{ type: 'intro', start: 200, end: 290, votes: 50 }, { type: 'outro', start: 1300, end: 1390, votes: 3 }, { type: 'preview', start: 1391, end: 1420, votes: 3 }],
  ], 1420);
  assert.equal(segs.filter((s) => s.type === 'intro').length, 1);
  assert.equal(segs[0].source, 'AniSkip');
  assert.equal(segs[1].skipTo, 1420);
});

test('a rate limited lookup is tried again', async () => {
  let calls = 0;
  const { plugin, timers } = load(server(() => (calls++ ? 200 : 429)));
  await plugin.controller.load(info, S4E1.duration);
  assert.equal(plugin.controller.segments.length, 0);
  const retry = timers.filter((t) => t.ms === 12000);
  assert.equal(retry.length, 1);
  retry[0].run();
  for (let i = 0; i < 100 && !plugin.controller.segments.length; i++) await new Promise((r) => setTimeout(r, 10));
  assert.equal(plugin.controller.segments.length, 2);
});
test('retries stop after two', async () => {
  const { plugin, timers } = load(server(() => 429));
  await plugin.controller.load(info, S4E1.duration, 2);
  assert.equal(timers.filter((t) => t.ms === 12000).length, 0);
});

test('timing offsets stay in bounds and do not eat the next scene', () => {
  const { plugin } = load();
  Object.assign(plugin.settings, { si_intro_start: '-5', si_intro_end: '5', si_outro_end: '5' });
  const segments = plugin._internals.mergeSegments([[
    { type: 'intro', start: 1, end: 50 }, { type: 'commercial', start: 52, end: 72 },
    { type: 'outro', start: 400, end: 499 },
  ]], 500);
  const adjusted = plugin._internals.adjustTimes(segments, 500);
  assert.deepEqual(plain(adjusted.map((s) => [s.start, s.skipTo])), [[0, 52], [52, 72], [400, 500]]);
  assert.equal(segments[0].end, 50);
});

test('lead time never skips early and the first episode can ask instead', () => {
  const { plugin } = load();
  const c = plugin.controller;
  c.lastResult = { ids: { episode: 2 } };
  c.segments = [{ type: 'intro', start: 60, end: 90 }];
  Object.assign(plugin.settings, { si_intro: 'auto', si_first: 'button', si_lead: '5' });
  assert.equal(c.activeSegment(57), null);
  c.lastResult.ids.episode = 1;
  assert.equal(c.activeSegment(57).type, 'intro');
  assert.equal(c.buildSpec(c.segments[0], 'intro').auto, false);
  plugin.settings.si_first = 'off';
  assert.equal(c.activeSegment(61), null);
});

test('specials can be excluded before any request and previews can be kept', async () => {
  let calls = 0;
  const { plugin } = load(() => { calls++; });
  Object.assign(plugin.settings, { si_specials: false, si_join: false });
  await plugin._internals.resolveSegments({ videoId: 'tt1234:0:2' }, 500);
  assert.equal(calls, 0);
  const segs = plugin._internals.mergeSegments([[
    { type: 'outro', start: 420, end: 470 }, { type: 'preview', start: 470, end: 500 },
  ]], 500);
  assert.equal(segs[0].skipTo, 470);
});

test('automatic credits respect disabled and separately controlled previews', () => {
  const { plugin } = load();
  const c = plugin.controller;
  c.info = { hasNext: true };
  Object.assign(plugin.settings, { si_outro: 'auto', si_countdown: '0', si_preview: 'off' });
  const list = [{ type: 'outro', start: 420, end: 470 }, { type: 'preview', start: 470, end: 500 }];
  c.segments = plugin._internals.mergeSegments([list], 500);
  assert.equal(c.segments[0].skipTo, 470);
  assert.equal(c.activeSegment(471), null);
  Object.assign(plugin.settings, { si_preview: 'button', si_join: false });
  const spec = c.buildSpec(c.activeSegment(471), 'preview');
  assert.equal(spec.auto, false);
  assert.equal(spec.buttons[0].label, 'Skip Preview');
});

test('edits replace one type and survive rescans without applying automatic offsets', () => {
  const { plugin } = load();
  plugin.settings.si_intro_end = '5';
  const { applyEdits } = plugin._internals;
  const automatic = [{ type: 'intro', start: 3, end: 40 }, { type: 'outro', start: 150, end: 200 }];
  const edits = { intro: [{ start: 5, end: 42 }, { start: 110, end: 130 }] };
  assert.deepEqual(plain(applyEdits(automatic, edits, 200).map((s) => s.skipTo)), [42, 130, 200]);
  assert.deepEqual(plain(applyEdits(automatic, { intro: [] }, 200).map((s) => s.skipTo)), [200]);
  assert.equal(applyEdits(automatic, {}, 200)[0].skipTo, 45);
  assert.deepEqual(plain(applyEdits(automatic, { ...edits, manualOnly: true }, 200).map((s) => s.skipTo)), [42, 130]);
  assert.equal(applyEdits(automatic, { manualOnly: true }, 200).length, 0);
});
test('edited ranges must be finite, ordered and within the video', () => {
  const { validRows } = load().plugin._internals;
  for (const [start, end] of [[-1, 4], [1, 3], [1, 200], [NaN, 7], [4, Infinity], ['1', 8]]) {
    assert.equal(validRows('intro', [{ start, end }], 100), false);
  }
  assert.equal(validRows('intro', [{ start: 0, end: 10 }, { start: 9, end: 12 }], 100), false);
  assert.equal(validRows('__proto__', [], 100), false);
});

test('Jellyfin ticks convert to seconds without retaining private metadata', () => {
  const { parseLibrary } = load().plugin._internals;
  const data = { Items: [{ Type: 'Commercial', StartTicks: 1234000000, EndTicks: 1560000000, ItemId: 'private' }] };
  assert.deepEqual(plain(parseLibrary(data, 'tt1:1:2', 180)), [
    { id: 'tt1:1:2', duration: 180, segments: [{ type: 'commercial', start: 123.4, end: 156 }] },
  ]);
  assert.throws(() => parseLibrary([{ id: 'https://example.test/video', duration: 100, segments: [] }]));
  assert.throws(() => parseLibrary({ Items: [{ Type: 'Intro', StartTicks: 5, EndTicks: 1 }] }, 'tt1', 300));
});
test('round trips apply a playback offset once and leave source metadata behind', () => {
  const { plugin } = load();
  plugin.settings.si_intro_end = '5';
  const { editedSegments, parseLibrary, applyEdits } = plugin._internals;
  const detected = [{ type: 'intro', start: 0, end: 30, source: 'Chapter' }];
  const file = parseLibrary([{ id: 'tt1', duration: 150, segments: editedSegments(detected, {}, 150) }]);
  assert.deepEqual(plain(file[0].segments), [{ type: 'intro', start: 0, end: 30 }]);
  assert.equal(applyEdits(file[0].segments, {}, 150)[0].skipTo, 35);
});
test('library matches use a known alternate ID without mixing episodes, runtimes or anime numbering', () => {
  const item = (id, end) => ({ id, duration: 200, segments: [{ type: 'intro', start: 0, end }] });
  const library = [item('tt123:1:2', 20), item('tmdb:321', 30)];
  const { libraryTimes } = load(null, library).plugin._internals;
  const episode = { videoId: 'tmdb:123:1:2', imdbId: 'tt123' };
  assert.equal(libraryTimes(episode, 200)[0].end, 20);
  assert.equal(libraryTimes({ videoId: 'tt321', tmdbId: 321 }, 200)[0].end, 30);
  assert.equal(libraryTimes({ ...episode, videoId: 'tmdb:123:1:3' }, 200).length, 0);
  assert.equal(libraryTimes({ ...episode, videoId: 'kitsu:123:1:2' }, 200).length, 0);
  assert.equal(libraryTimes(episode, 202).length, 0);
  library.push(item('tmdb:123:1:2', 40));
  assert.equal(libraryTimes(episode, 200)[0].end, 40);
  library.push(item('tmdb:123:1:2', 42));
  assert.equal(libraryTimes(episode, 200).length, 0);
});
test('imports preserve separate ads and manual suppression still has priority', () => {
  const { mergeSegments, applyEdits } = load().plugin._internals;
  const imported = [10, 170].map((start) => ({ type: 'commercial', start, end: start + 15, source: 'Imported' }));
  const automatic = mergeSegments([imported], 200);
  assert.equal(automatic.length, 2);
  assert.equal(applyEdits(automatic, { commercial: [] }, 200).length, 0);
});

test('caption hints need explicit cues and a confirmed recap end', () => {
  const { plugin } = load();
  const { captionHints, withHints } = plugin._internals;
  const hints = captionHints('00:00:02,000 --> 00:00:05,000\n<i>Previously on Example</i>\n\n09:30.000 --> 09:31.000\nNext time on Example', 600);
  assert.deepEqual(plain(hints), { recap: 2, preview: 570 });
  assert.equal(withHints([], hints, 600).length, 0);
  plugin.settings.si_captions = true;
  assert.deepEqual(plain(withHints([], hints, 600).map((s) => s.type)), ['preview']);
  const intro = { type: 'intro', start: 61, end: 151 };
  const segs = withHints([intro], hints, 600);
  assert.deepEqual(plain(segs.map((s) => [s.type, s.start, s.end])), [['recap', 2, 61], ['intro', 61, 151], ['preview', 570, 600]]);
  assert.deepEqual(plain(captionHints('00:09:30,000 --> 00:09:35,000\nSee you next time on Friday.', 600)), {});
  assert.equal(captionHints('Dialogue: 0,0:00:03.00,0:00:05.00,Default,,0,0,0,,Previously on Example', 600).recap, 3);
});
test('estimated anime previews are opt-in and never replace a known preview', () => {
  const { plugin } = load();
  const { withHints } = plugin._internals;
  const credits = [{ type: 'outro', start: 480, end: 570 }];
  assert.equal(withHints(credits, null, 600, {}).length, 1);
  plugin.settings.si_anime_tail = true;
  assert.equal(withHints(credits, null, 600, null).length, 1);
  assert.equal(withHints(credits, null, 650, {}).length, 1);
  assert.equal(withHints(credits, null, 600, {})[1].start, 570);
  assert.equal(withHints([...credits, { type: 'preview', start: 580, end: 600 }], null, 600, {})[1].start, 580);
});

// Generated noise with a new texture every 200 ms. No recordings or timing service needed.
function noise(seconds, seed) {
  const samples = new Float32Array(8000 * seconds);
  const next = () => (seed = Math.imul(1664525, seed) + 1013904223 >>> 0) / 2 ** 32;
  let step, sample;
  for (let i = 0; i < samples.length; i++) {
    if (!(i % 1600)) step = 1 + Math.floor(next() * 17);
    if (!(i % step)) sample = next() - .5;
    samples[i] = sample;
  }
  return samples;
}

test('local service never sends playback URLs to a remote or redirected service', async () => {
  const { localServer, readBytes } = load().plugin._internals;
  assert.equal(localServer('http://127.0.0.1:11470/'), 'http://127.0.0.1:11470');
  assert.equal(localServer('https://[::1]:12470/'), 'https://[::1]:12470');
  for (const url of ['http://localhost.example', 'https://example.test', 'http://127.0.0.1@external.test',
    'http://user@localhost/', 'http://localhost/proxy', 'file:///movie', null]) assert.equal(localServer(url), null);
  assert.equal((await readBytes(new Response('abcd'), 4)).length, 4);
  await assert.rejects(readBytes(new Response('abcde'), 4), /byte limit/);
  await assert.rejects(readBytes(new Response('abc', { headers: { 'Content-Length': '5120' } }), 4), /size/);
});

test('scan learns shifted openings across different episodes and ignores replays, other seasons and movies', async () => {
  const { plugin, window } = load();
  window.crypto = require('node:crypto').webcrypto;
  const { scanGroup, audioPrint, rememberAudio } = plugin._internals;
  const group = (season, episode) => scanGroup({ imdb: 'tt123456', season, episode }, info);
  const a = await group(1, 1);
  assert.equal(a, await group(1, 2));
  assert.ok(!a.includes('tt123456'));
  assert.notEqual(a, await group(2, 1));
  assert.equal(await group(null, null), null);
  const theme = noise(24, 47), first = noise(40, 5), second = noise(41, 99);
  first.set(theme, 4 * 8000);
  second.set(theme.map((v) => v * .7), 12 * 8000);
  const one = audioPrint(first), two = audioPrint(second);
  assert.equal(await rememberAudio(a, 1, 'intro', one), null);
  assert.equal(await rememberAudio(a, 1, 'intro', one), null);
  assert.equal(await rememberAudio(await group(2, 2), 2, 'intro', two), null);
  const match = await rememberAudio(a, 2, 'intro', two);
  assert.ok(Math.abs(match.start - 12) <= .3 && Math.abs(match.end - 36) <= .3, JSON.stringify(match));
  assert.equal(match.confirmed, false);
  assert.equal((await rememberAudio(a, 2, 'intro', two)).confirmed, false); // A replay is not more evidence.

  const third = noise(42, 8); // One of the two matches ends 0.6 s late.
  third.set(theme, 9 * 8000);
  const sure = await rememberAudio(a, 3, 'intro', audioPrint(third));
  assert.equal(sure.confirmed, true);
  assert.ok(Math.abs(sure.start - 9) <= .3 && Math.abs(sure.end - 33) <= .3, JSON.stringify(sure));

  // Episode 5 shares the whole opening with episode 4, but only part of it with episode 3.
  const long = noise(34, 61), four = noise(42, 10), five = noise(42, 9);
  long.set(theme);
  four.set(long, 2 * 8000);
  five.set(long, 5 * 8000);
  await rememberAudio(a, 4, 'intro', audioPrint(four));
  const unsure = await rememberAudio(a, 5, 'intro', audioPrint(five));
  assert.equal(unsure.confirmed, false);
});

test('silence, steady noise, unrelated episodes and brief repeats are not openings', async () => {
  const { repeatedAudio, audioPrint } = load().plugin._internals;
  const silence = new Float32Array(8000 * 25), a = noise(26, 123), b = noise(26, 555);
  const match = (x, y) => repeatedAudio(audioPrint(x), audioPrint(y));
  assert.equal(await match(silence, silence), null);
  const steady = silence.map((_, i) => i % 2 ? .2 : -.2);
  assert.equal(await match(steady, steady), null);
  assert.equal(await match(a, b), null);
  b.set(a.subarray(0, 8000 * 5), 8000 * 4);
  assert.equal(await match(a, b), null);
});

test('quiet seeks use the nearest sustained pause, leave room for speech and never advance the marker', () => {
  const { quietEnd } = load().plugin._internals;
  const level = new Float32Array(8000 * 4).fill(.15);
  const destination = () => quietEnd(level, 10, 13);
  assert.equal(destination(), 13);
  level.fill(0, 0, 8000); // too far back
  level.fill(0, 2 * 8000, 2.3 * 8000); // too short
  assert.equal(destination(), 13);
  level.fill(.001, 1 * 8000, 1.6 * 8000);
  assert.ok(Math.abs(destination() - 11.48) < .001);
  level.fill(0, 2 * 8000, 2.6 * 8000);
  assert.ok(Math.abs(destination() - 12.48) < .001);
  level[2.7 * 8000] = NaN; // missing fragment
  assert.equal(destination(), 13);
  level.fill(0, 2.5 * 8000); // already quiet at the marker
  assert.equal(destination(), 13);
  level.fill(0);
  assert.equal(destination(), 13);
});

test('undo restores the exact position once and prevents a second automatic skip', () => {
  const { plugin } = load();
  const c = plugin.controller, seeks = [];
  plugin.settings.si_intro = 'auto';
  plugin.settings.si_countdown = '0';
  const cue = { type: 'intro', start: 4, end: 30, skipTo: 30, source: 'Chapter' };
  c.video = { time: 15.625, duration: 180, key: 'one', seek(t) { this.time = t; seeks.push(t); } };
  c.segments = [cue];
  c.update();
  c.onSeek(); // The browser confirms our own skip.
  assert.equal(c.canUndo(), true);
  c.video.time += .4;
  c.undoSkip();
  c.undoSkip();
  assert.deepEqual(seeks, [30, 15.625]);
  assert.equal(c.buildSpec(cue, 'intro@4.0').auto, false);
});

test('undo expires and cannot cross a scrub, episode change or player reset', () => {
  const { plugin } = load();
  const c = plugin.controller, seeks = [];
  const cue = { type: 'intro', start: 0, end: 20, skipTo: 20, source: 'Audio' };
  function skip() {
    c.video = { key: 'one', time: 3.75, duration: 180, seek(t) { this.time = t; seeks.push(t); } };
    c.skip(cue, 'intro@0.0', false);
    assert.equal(c.canUndo(), true);
  }
  skip();
  c.undo.at -= 5000;
  c.undoSkip();
  skip();
  c.video.key = 'two';
  c.undoSkip();
  skip();
  c.video.time = 90;
  c.onSeek();
  c.video.time = 20;
  c.undoSkip();
  skip();
  c.reset();
  c.undoSkip();
  c.skip({ ...cue, end: 180, skipTo: 180 }, 'outro@150.0', false);
  assert.equal(c.canUndo(), false);
  assert.deepEqual(seeks, [20, 20, 20, 20, 179.75]);
});

test('a pause affects only the matching seek, leaves saved times intact and never rewinds', () => {
  const { plugin } = load();
  const c = plugin.controller, seeks = [];
  c.video = { time: 10, duration: 200, seek: (to) => seeks.push(to) };
  const cue = { type: 'intro', start: 5, end: 30, skipTo: 30, source: 'Chapter' };
  c.segments = [cue];
  c.quietEnds.set('Chapter/intro/5/30', 29);
  assert.equal(c.activeSegment(29.1), null);
  for (const source of ['Manual', 'Imported', 'Jellyfin']) assert.equal(c.destination({ ...cue, source }), 30);
  assert.equal(c.destination({ ...cue, skipTo: 55 }), 55);
  c.skip(cue, 'one', false);
  assert.equal(cue.end, 30);
  assert.equal(cue.skipTo, 30);
  c.video.time = 29.1;
  c.skip(cue, 'two', false);
  assert.deepEqual(seeks, [29]);
  c.stopScan();
  assert.equal(c.destination(cue), 30);
});

test('the pause check skips explicit timings, disabled scans, offsets and combined destinations', async () => {
  for (const [source, settings, skipTo] of [
    ['Manual'], ['Imported'], ['Jellyfin'], ['Chapter', { si_quiet: false }], ['Chapter', { si_scan: false }],
    ['AniSkip', { si_intro_start: '1' }], ['TheIntroDB', { si_intro_end: '-1' }], ['Chapter', {}, 60],
  ]) {
    const { plugin, window } = load();
    let calls = 0;
    window.core = { getState() { calls++; } };
    Object.assign(plugin.settings, settings);
    const automatic = [{ type: 'intro', source, start: 4, end: 30, skipTo: skipTo || 30 }];
    await plugin._internals.scanPlayback(info, 200, { ids: {}, automatic }, new AbortController().signal, false);
    assert.equal(calls, 0, source);
  }
});

test('a local playlist 500 gets one fresh session, never a second scan or a retry after cancellation', async () => {
  for (const [status, cancel, attempts] of [[500, false, 2], [500, true, 1], [404, false, 1], [429, false, 1]]) {
    const controller = new AbortController(), requests = [], closed = [];
    const { plugin, window } = load(async url => {
      const { origin, pathname } = new URL(url);
      assert.equal(origin, 'http://127.0.0.1:11470');
      const [session, path] = pathname.split('/').slice(-2);
      if (path === 'destroy') closed.push(session);
      else {
        assert.equal(path, 'audio0.m3u8');
        requests.push(session);
      }
      return new Response('', { status });
    });
    window.core = { getState: async () => ({ profile: { settings: { streamingServerUrl: 'http://127.0.0.1:11470' } } }) };
    window.setTimeout = (resume, ms) => {
      assert.equal(ms, 400);
      if (cancel) controller.abort();
      resume();
    };
    const cue = { type: 'intro', source: 'Chapter', start: 4, end: 30, skipTo: 30 };
    const run = plugin._internals.scanPlayback(info, 200, { ids: {}, automatic: [cue] }, controller.signal, false);
    await assert.rejects(run, /Local service unavailable/);
    assert.equal(requests.length, attempts);
    assert.equal(new Set(requests).size, attempts);
    assert.deepEqual(closed, requests);
  }
});

test('fingerprint storage has a size limit, expires and ignores malformed records', async () => {
  const store = new Map();
  const { scanHistory, rememberAudio } = load(null, [], null, {}, store).plugin._internals;
  const group = 'b'.repeat(32);
  const key = 'skipintro.scans.v1';
  for (let i = 1; i <= 20; i++) await rememberAudio(group, i, 'intro', new Uint8Array([1, 2, 3]));
  assert.equal(scanHistory().length, 16);
  assert.equal(scanHistory()[0].episode, 5);
  store.set(key, JSON.stringify([{ group, episode: 1, at: 1 }, { group, episode: 2, at: Date.now(), intro: 'bad!' }, null]));
  assert.equal(scanHistory().length, 0);
  assert.equal(store.get(key), '[]');
  store.set(key, 'not JSON');
  assert.equal(scanHistory().length, 0);
});

test('visual credits need several separated lines of high contrast text', () => {
  const { creditFrame } = load().plugin._internals;
  const pixels = new Uint8Array(128 * 72);
  assert.equal(creditFrame(pixels), false);
  for (let y = 12; y <= 54; y += 6) for (let x = 45; x < 85; x += 2) pixels[y * 128 + x] = 230;
  assert.equal(creditFrame(pixels), true);
  assert.equal(creditFrame(pixels.map((v) => v || 70)), false);
});

test('audio Auto skips each match once, preserves a following preview and can undo both seeks', () => {
  const { plugin } = load();
  const c = plugin.controller, seeks = [];
  Object.assign(plugin.settings, { si_intro: 'auto', si_outro: 'auto', si_preview: 'auto', si_join: true, si_countdown: '0' });
  c.info = { ...info, hasNext: true };
  c.video = { time: 18.625, duration: 200, key: 'episode', paused: false, seek(t) { this.time = t; seeks.push(t); } };
  c.lastResult = { detected: [{ type: 'preview', start: 180, end: 200 }], ids: { episode: 2 } };
  c.scanned = [{ type: 'intro', start: 12, end: 45 }, { type: 'outro', start: 150, end: 180 }]
    .map(s => ({ ...s, source: 'Repeated audio', inferred: true }));
  c.includeScans(c.info, 200);
  for (const [from, to] of [[18.625, 45], [157, 180]]) {
    c.video.time = from;
    const cue = c.activeSegment(from), id = cue.type + '@' + cue.start.toFixed(1);
    c.update();
    c.onSeek();
    assert.equal(c.video.time, to);
    assert.equal(c.canUndo(), true);
    c.undoSkip();
    assert.equal(c.video.time, from);
    assert.equal(c.buildSpec(cue, id).auto, false);
  }
  assert.deepEqual(seeks, [45, 18.625, 180, 157]);
});

test('audio matches respect the countdown, pause, first episode, Off and the time left to undo', () => {
  const { plugin } = load();
  const c = plugin.controller;
  Object.assign(plugin.settings, { si_intro: 'auto', si_first: 'button', si_outro: 'auto', si_countdown: '3' });
  c.video = { duration: 200, paused: false };
  c.info = { hasNext: true };
  const cue = { type: 'intro', start: 10, end: 35, skipTo: 35, source: 'Repeated audio', inferred: true };
  const spec = () => c.buildSpec(cue, 'match');
  c.lastResult = { ids: { episode: 1 } };
  assert.equal(spec().auto, false);
  c.lastResult.ids.episode = 2;
  assert.equal(spec().buttons[0].countdown, 3);
  c.video.paused = true;
  assert.equal(spec().auto, false);
  c.video.paused = false;
  plugin.settings.si_intro = 'off';
  assert.equal(spec(), null);
  Object.assign(cue, { type: 'outro', start: 160, end: 195, skipTo: 195 });
  assert.equal(spec().auto, true);
  assert.equal(spec().buttons.length, 1);
  cue.end = cue.skipTo = 195.01;
  assert.equal(spec().auto, false);
  assert.equal(spec().buttons[0].label, 'Skip Credits');
});

test('visual credit estimates never auto-seek, join a preview or override other sources', () => {
  const { plugin } = load();
  const c = plugin.controller;
  Object.assign(plugin.settings, { si_outro: 'auto', si_intro: 'auto', si_countdown: '0', si_join: true, si_outro_end: '5' });
  c.info = { ...info, hasNext: true };
  c.lastResult = { detected: [{ type: 'intro', start: 8, end: 30, source: 'Chapter' }, { type: 'preview', start: 180, end: 200 }], ids: {} };
  c.scanned = [{ type: 'intro', start: 12, end: 25, inferred: true },
    { type: 'outro', start: 150, end: 180, source: 'Credit frames', inferred: true }];
  c.includeScans(c.info, 200);
  assert.equal(c.segments[0].source, 'Chapter');
  const credits = c.segments[1], spec = c.buildSpec(credits, 'outro@150');
  assert.equal(spec.instant, undefined);
  assert.equal(spec.auto, false);
  assert.equal(spec.buttons.length, 1);
  assert.equal(spec.buttons[0].label, 'Skip Credits');
  assert.equal(credits.skipTo, 180);
  assert.equal(plugin._internals.applyEdits(c.segments, { outro: [] }, 200).some(s => s.type === 'outro'), false);
});

test('a first audio match can skip automatically but never replaces a known time', () => {
  for (const [source, auto] of [['Repeated audio', true], ['Credit frames', false]]) {
    const { plugin } = load();
    const c = plugin.controller;
    Object.assign(plugin.settings, { si_intro: 'auto', si_countdown: '3' });
    c.info = info;
    c.video = { duration: 200 };
    c.lastResult = { detected: [], ids: {} };
    c.scanned = [{ type: 'intro', start: 12, end: 40, source, inferred: true }];
    c.includeScans(info, 200);
    assert.equal(c.buildSpec(c.segments[0], 'intro@12').auto, auto);
    c.lastResult = { detected: [{ type: 'intro', start: 8, end: 30, source: 'Chapter' }], ids: {} };
    c.includeScans(info, 200);
    assert.equal(c.segments.length, 1);
    assert.equal(c.segments[0].source, 'Chapter');
  }
});

test('disabled and manual-only playback do not request a scan, and a reset cancels outstanding work', async () => {
  let requests = 0;
  for (const manualOnly of [true, false]) {
    const { plugin, window } = load(() => { requests++; }, [], null, { manualOnly });
    window.core = { getState() { requests++; } };
    plugin.settings.si_scan = manualOnly;
    await plugin._internals.scanPlayback(info, 200, { ids: { isSeries: true } }, new AbortController().signal, false, () => {});
  }
  assert.equal(requests, 0);
  const { plugin, window } = load(() => { requests++; });
  const c = plugin.controller;
  let finish;
  window.core = { getState: () => new Promise((resolve) => { finish = resolve; }) };
  c.info = info;
  c.video = { duration: 200 };
  c.lastResult = { ids: { isSeries: true }, detected: [] };
  const pending = c.scanLocal(false);
  const signal = c.scan.signal;
  c.reset();
  finish({ profile: { settings: { streamingServerUrl: 'http://127.0.0.1:11470' } } });
  await pending;
  assert.equal(signal.aborted, true);
  assert.equal(c.scanStatus, '');
  assert.equal(requests, 0);
  assert.equal(c.segments.length, 0);
});
