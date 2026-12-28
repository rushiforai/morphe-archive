// Run: node --test test/subtitles.test.js
const test = require('node:test');
const assert = require('node:assert');
const { decodeText, prepareSubtitle, rankSubtitles, groupByLanguage, toImdbId } = require('../subtitles.plugin.js');

const utf8 = (s) => new TextEncoder().encode(s);
const CLEAN = '1\n00:00:01,000 --> 00:00:02,500\nHello\n\n2\n00:00:03,000 --> 00:00:04,000\nTwo\nlines\n';
const prep = (text, name = 'a.srt', lang = 'eng') => prepareSubtitle(name, typeof text === 'string' ? utf8(text) : text, lang);

test('a clean srt is unchanged', () => {
  assert.deepEqual(prep(CLEAN), { name: 'a.srt', type: 'application/x-subrip', text: CLEAN });
});
test('BOM, CRLF and leading blank lines are repaired', () => {
  assert.equal(prep('\uFEFF\r\n\r\n' + CLEAN.replace(/\n/g, '\r\n')).text, CLEAN);
});
test('numbering that starts at 0 or is missing is repaired', () => {
  assert.equal(prep(CLEAN.replace(/^1\n/, '0\n').replace('\n2\n', '\n1\n')).text, CLEAN);
  assert.equal(prep(CLEAN.replace(/^1\n/, '').replace('\n2\n', '\n')).text, CLEAN);
});
test('loose timestamps are repaired', () => {
  assert.equal(prep('1\n0:00:01.0 -> 00:00:02.5 X1:0\nHello\n\n2\n00:03 --> 00:04\nTwo\nlines\n').text, CLEAN);
});
test('cues without a blank line between them are split', () => {
  assert.equal(prep(CLEAN.replace('\n\n2', '\n2')).text, CLEAN);
});
test('blank lines inside a cue do not lose its text', () => {
  assert.match(prep(CLEAN.replace('Two\nlines', 'Two\n\nlines')).text, /Two\nlines\n$/);
});
test('a spoken number is kept as text', () => {
  const s = '1\n00:00:01,000 --> 00:00:02,000\n42\n\n2\n00:00:03,000 --> 00:00:04,000\n7\n';
  assert.equal(prep(s).text, s);
});
test('a spoken number in an unnumbered file is kept', () => {
  assert.match(prep('00:00:01,000 --> 00:00:02,000\n42\n\n00:00:03,000 --> 00:00:04,000\nHi\n').text, /02,000\n42\n/);
});
test('a number alone between two timing lines is speech', () => {
  assert.equal(prep('00:01 --> 00:02\n42\n00:03 --> 00:04\n7\n').text,
    '1\n00:00:01,000 --> 00:00:02,000\n42\n\n2\n00:00:03,000 --> 00:00:04,000\n7\n');
});
test('legacy encodings use the chosen language', () => {
  assert.equal(decodeText(Uint8Array.from([0xcf, 0xf0, 0xe8]), 'rus'), 'При');
  assert.equal(decodeText(Uint8Array.from([0xe3, 0xd1]), 'ara'), 'مر');
  assert.equal(decodeText(Uint8Array.from([0xe9]), 'eng'), 'é');
  assert.equal(decodeText(Uint8Array.from([0xff, 0xfe, 0x41, 0]), 'eng'), 'A');
});
test('vtt starts with its signature', () => {
  const r = prep('\uFEFFWEBVTT\n\n00:01.000 --> 00:02.000\nHi\n', 'b.vtt');
  assert.equal(r.type, 'text/vtt');
  assert.ok(r.text.startsWith('WEBVTT'));
});
test('ass keeps its styling and is recognisable', () => {
  const ass = '[Script Info]\nTitle: x\n[Events]\nFormat: Layer, Start, End, Text\nDialogue: 0,0:00:01.00,0:00:02.00,Hi\n';
  const r = prep(ass, 'c.ass');
  assert.equal(r.text, '1\n' + ass);
  assert.equal(r.name, 'c.ass');
  assert.equal(prep(ass, 'wrong.srt').name, 'wrong.ass');
});
test('srt text in a .ass or .vtt file is treated as srt', () => {
  assert.equal(prep(CLEAN, 'd.ass').name, 'd.srt');
  assert.equal(prep(CLEAN, 'd.vtt').text, CLEAN);
});
test('files without subtitles are refused', () => {
  for (const t of ['', '<html>not found</html>', 'WEBVTT\n']) assert.throws(() => prep(t), /no readable subtitles/i);
});

test('ranking: same source beats same group; forced goes last', () => {
  const s = (n) => ({ subtitleFileName: n + '.srt', lang: 'eng', url: n });
  const names = rankSubtitles([
    s('Companion.2025.720p.AMZN.WEB-DL.DDP5.1.H.264-APEXforced'),
    s('Companion 2025 1080p Blu-ray Remux AVC TrueHD 7.1-HDT'),
    s('Companion.2025.1080p.BluRay.x264.AAC5.1-[YTS.MX]'),
    s('Companion.2025.720p.AMZN.WEB-DL.DDP5.1.H.264-APEX'),
    s('Companion.2025.1080p.AMZN.WEB-DL.DDP5.1.Atmos.H.264'),
  ], 'Companion.2025.1080p.WEBRip.x264.AAC5.1-[YTS.MX].mp4');
  assert.deepEqual(names.map((r) => r.sub.url.match(/1080p.*WEB|720p.*APEX$|YTS|Remux|forced/)[0].slice(-6)),
    ['MZN.WEB', '4-APEX', 'YTS', 'Remux', 'forced'].map((x) => x.slice(-6)));
  assert.deepEqual(names.map((r) => r.good), [true, true, false, false, false]);
});
test('ranking survives missing names', () => {
  assert.equal(rankSubtitles([{ lang: 'eng', url: 'x' }], '').length, 1);
  assert.equal(rankSubtitles([{ lang: 'eng', url: 'x' }], null)[0].good, false);
});

test('ids', async () => {
  const kitsu = async (url) => {
    assert.equal(url, 'https://anime-kitsu.strem.fun/meta/series/kitsu:42765.json');
    return { meta: { imdb_id: 'tt12343534', videos: [{ id: 'kitsu:42765:3', imdb_id: 'tt12343534', imdbSeason: 1, imdbEpisode: 3 }] } };
  };
  assert.equal(await toImdbId('tt1:2:3', null), 'tt1:2:3');
  assert.equal(await toImdbId('kitsu:42765:3', kitsu), 'tt12343534:1:3');
  assert.equal(await toImdbId('kitsu:42765:99', kitsu), null);
  assert.equal(await toImdbId('kitsu:42765', kitsu), 'tt12343534');
  assert.equal(await toImdbId('kitsu:11614:1', async () => ({ meta: { type: 'movie', imdb_id: 'tt5311514' } })), 'tt5311514');
  assert.equal(await toImdbId('yt_id:abc', null), null);
});

// ---- timing ----------------------------------------------------------------
const { speechLevels, matchTiming, fitTiming, retime, parseCues } = require('../subtitles.plugin.js');

/** Cues with irregular gaps, and noise that plays exactly during them (shifted / stretched). */
function scene({ offset = 0, ratio = 1, seconds = 180, from = 0, speech = true } = {}) {
  let seed = 7;
  const rnd = () => (seed = (seed * 16807) % 2147483647) / 2147483647;
  const cues = [];
  for (let t = 2; t < from + seconds + 60;) { const len = 0.8 + rnd() * 3; cues.push([t, t + len]); t += len + 0.2 + rnd() * rnd() * 9; }
  const audio = new Float32Array(seconds * 16000);
  for (let i = 0; i < audio.length; i++) audio[i] = (rnd() - 0.5) * 0.01;
  if (speech) for (const [a, b] of cues) {
    for (let i = Math.max(0, Math.round((a * ratio + offset - from) * 16000)); i < Math.min(audio.length, (b * ratio + offset - from) * 16000); i++) audio[i] += (rnd() - 0.5) * 0.3;
  }
  return { cues, levels: speechLevels(audio) };
}
const near = (a, b, tol = 0.1) => assert.ok(Math.abs(a - b) <= tol, a + ' is not near ' + b);

test('timing: finds a shift, early or late', () => {
  for (const offset of [0, 0.94, -2.5, 31]) {
    const s = scene({ offset, from: 600 });
    const m = matchTiming(s.levels, 600, s.cues);
    assert.equal(m.ratio, 1);
    near(m.offset, offset);
  }
});
test('timing: lines that stay on screen after the speech do not pull it early', () => {
  const s = scene({ offset: 1, from: 600 });
  const lingering = s.cues.map(([a, b], i) => [a, Math.min(b + 0.6, i + 1 < s.cues.length ? s.cues[i + 1][0] : Infinity)]);
  near(matchTiming(s.levels, 600, lingering).offset, 1);
});
test('timing: finds frame-rate drift', () => {
  const s = scene({ ratio: 25 / 23.976, offset: 1.2, from: 900, seconds: 360 });
  const m = matchTiming(s.levels, 900, s.cues);
  near(m.ratio * 1080 + m.offset, (25 / 23.976) * 1080 + 1.2);
});
test('timing: no answer for silence, other audio or too few lines', () => {
  const s = scene({ from: 600 });
  assert.equal(matchTiming(scene({ speech: false, from: 600 }).levels, 600, s.cues), null);
  assert.equal(matchTiming(new Float32Array(9000).fill(-90), 600, s.cues), null);
  assert.equal(matchTiming(s.levels, 600, s.cues.slice(0, 3)), null);
  assert.equal(matchTiming(s.levels, 600, s.cues.map(([a], i) => [a + (i * 7919 % 13), a + (i * 7919 % 13) + 1.5])), null);
});
test('timing: fit uses a ratio only when all checks agree with it', () => {
  const at = (video, sub) => ({ video, sub });
  assert.deepEqual(fitTiming([at(301, 300)], 1), { ratio: 1, offset: 1 });
  const drift = fitTiming([at(300.3, 300), at(1501.5, 1500), at(3003, 3000)], 1); // 24 -> 23.976
  near(drift.ratio, 1.001, 0.0001);
  // an inserted scene is a jump, not drift: follow the latest check
  assert.deepEqual(fitTiming([at(301, 300), at(1512, 1500)], 1), { ratio: 1, offset: 12 });
});
test('retime: srt, vtt and ass', () => {
  const t = { ratio: 1, offset: 1.5 };
  assert.match(retime(prep(CLEAN), t).text, /^1\n00:00:02,500 --> 00:00:04,000\nHello\n\n2\n00:00:04,500 -->/);
  assert.match(retime(prep('WEBVTT\n\n00:01.000 --> 00:02.000 line:5\nHi\n', 'a.vtt'), t).text, /00:00:02\.500 --> 00:00:03\.500 line:5\nHi/);
  const ass = '[Script Info]\n[Events]\nFormat: Layer, Start, End, Text\nDialogue: 0,0:00:01.00,0:00:02.00,At 0:00:09.00, ok\n';
  assert.match(retime(prep(ass, 'a.ass'), t).text, /Dialogue: 0,0:00:02\.50,0:00:03\.50,At 0:00:09\.00, ok/);
});
test('retime: lines moved before the start are dropped, the file stays valid', () => {
  const r = retime(prep(CLEAN), { ratio: 1, offset: -2.8 });
  assert.equal(r.text, '1\n00:00:00,200 --> 00:00:01,200\nTwo\nlines\n');
});
test('parseCues skips sounds and songs', () => {
  const s = '1\n00:00:01,000 --> 00:00:02,000\n[door slams]\n\n2\n00:00:03,000 --> 00:00:04,000\n♪ la la ♪\n\n3\n00:00:05,000 --> 00:00:06,000\nHi\n';
  assert.deepEqual(parseCues(prep(s)), [[5, 6]]);
});

test('subtitles are grouped by language, the chosen one first', () => {
  const subs = ['fre', 'eng', 'ara', 'eng'].map((lang, id) => ({ lang, id }));
  const names = { fre: 'French', eng: 'English', ara: 'Arabic' };
  const groups = groupByLanguage(subs, 'fre', (c) => names[c]);
  assert.deepEqual(groups.map((g) => g.code + g.subs.length), ['fre1', 'ara1', 'eng2']);
  assert.deepEqual(groupByLanguage(subs, 'tha', (c) => names[c]).map((g) => g.code), ['ara', 'eng', 'fre']);
});
