// Run: node --test test/audio.test.js
const test = require('node:test');
const assert = require('node:assert');
const { languageCode, releaseLanguages, guessed, parseRelease, groupReleases, lightReleases, spareSpeed, whyNone, correlate, stretch, matchAudio, mp4Start, joinedAddress, AUDIO_RATE } = require('../audio.plugin.js');

const torrent = (title, extra) => ({ infoHash: 'A'.repeat(40), fileIdx: 0, name: 'Torrentio\n1080p', title, ...extra });

test('all codes of a language become one', () => {
  for (const c of ['fr', 'fra', 'fre', 'fr-CA', 'FRE']) assert.equal(languageCode(c), 'fre');
  assert.equal(languageCode('en-US'), 'eng');
  for (const c of ['', null, undefined, 'und', 'original']) assert.equal(languageCode(c), 'und');
});

test('languages come from flags and words', () => {
  assert.deepEqual(releaseLanguages('A Médium 2021 1080p BluRay DUAL 5.1\n👤 5 💾 3.22 GB\nDual Audio / 🇵🇹 / 🇹🇭').sort(), ['por', 'tha']);
  assert.deepEqual(releaseLanguages('The Medium (2021) 1080p WEB-DL x265 Hindi DDP5.1 ESub - SP3LL\n🇮🇳'), ['hin']);
  assert.deepEqual(releaseLanguages('Film 2021 1080p BluRay YTS'), []);
  assert.deepEqual(releaseLanguages('Film Tamil 1080p\n🇮🇳'), ['tam']);
  assert.deepEqual(releaseLanguages('Film 1080P-Dual-Lat\n🇲🇽'), ['spl']);
});
test('subtitle languages are not audio languages', () => {
  assert.deepEqual(releaseLanguages('The.Medium.2021.THAI.ENSUBBED.1080p.WEBRip\n🇬🇧 / 🇹🇭'), ['tha']);
  assert.deepEqual(releaseLanguages('Film x264 720p Esub AAC Hindi Thai\n🇬🇧 / 🇮🇳 / 🇹🇭').sort(), ['hin', 'tha']);
  assert.deepEqual(releaseLanguages('Film VOSTFR 1080p\n🇫🇷'), []);
  assert.deepEqual(releaseLanguages('Film English 1080p Subs\n🇬🇧'), ['eng']);
});
test('a language in the film title is not an audio language', () => {
  assert.deepEqual(releaseLanguages('The.Italian.Job.2003.1080p.BluRay', 'The Italian Job'), []);
  assert.deepEqual(releaseLanguages('The Italian Job 2003 ITA ENG', 'The Italian Job').sort(), ['eng', 'ita']);
  assert.deepEqual(releaseLanguages('Movie (2020) Hindi', 'What? (Again) [x*'), ['hin']);
});

test('release details are read from the addon text', () => {
  const r = parseRelease(torrent('The.Medium.2021.1080p.MULTi.WEB-DL\n👤 11 💾 8.44 GB ⚙️ 1337x\n🇹🇭'));
  assert.equal(r.seeders, 11);
  assert.equal(r.sizeGB, 8.44);
  assert.equal(r.source, 'WEB');
  assert.equal(r.resolution, '1080p');
  assert.equal(r.key, 'a'.repeat(40) + ':0');
  assert.ok(Math.abs(parseRelease(torrent('x\n💾 512 MB')).sizeGB - 0.5) < 1e-9);
});
test('streams that cannot be joined are left out', () => {
  assert.equal(parseRelease({ externalUrl: 'https://imdb.com' }), null);
  assert.equal(parseRelease({ ytId: 'x' }), null);
  assert.equal(parseRelease({ url: 'magnet:?xt=1' }), null);
  assert.equal(parseRelease({ url: 'https://a/b.mkv', behaviorHints: { proxyHeaders: {} } }), null);
  assert.equal(parseRelease({ url: 'https://a/b.mkv' }).name, 'Release');
});
test('groups: preferred language first, unstated last; healthy releases first', () => {
  const rel = (t, h) => parseRelease(torrent(t, { infoHash: h.repeat(40) }));
  const list = [rel('A 1080p\n👤 50 💾 2 GB', 'a'), rel('B Thai\n👤 5 💾 2 GB', 'b'), rel('C Hindi\n👤 0 💾 1 GB', 'c'), rel('D Hindi Thai\n👤 9 💾 2 GB', 'd'), rel('E French\n👤 1 💾 2 GB', 'e')];
  const groups = groupReleases(list, 'hin', 'WEB');
  assert.deepEqual(groups.map((g) => g.code), ['hin', 'fre', 'tha', 'und']);
  assert.deepEqual(groups[0].releases.map((r) => r.name[0]), ['D', 'C']);
  assert.equal(groupReleases([], 'hin', null).length, 0);
});

// Two "languages": the same music, each with its own louder speech.
let seed = 1;
const random = () => ((seed = (seed * 48271) % 2147483647) / 2147483647) * 2 - 1;
const noise = (seconds, level) => Float32Array.from({ length: seconds * AUDIO_RATE }, () => random() * level);
const mix = (a, b) => a.map((v, i) => v + b[i]);
const music = noise(60, 0.2);
const film = mix(music, noise(60, 0.8));
const other = mix(music, noise(60, 0.8));
const cut = (x, a, b) => x.subarray(a * AUDIO_RATE, b * AUDIO_RATE);

test('finds the shift from the music both languages share', () => {
  // The release starts 6.5 s later than the film: its second 23.5 is the film's second 30.
  const m = matchAudio(film, 100, cut(other, 30, 45), 123.5);
  assert.equal(m.ratio, 1);
  assert.ok(Math.abs(m.offset - 6.5) < 0.002, 'offset ' + m.offset);
});
test('a clip near the end of a long film part is not reported as wrapped around', () => {
  assert.ok(Math.abs(correlate(film, cut(other, 45, 57)).at - 45) < 0.002);
});
test('recognises a 24 / 23.976 speed difference', () => {
  const m = matchAudio(film, 0, stretch(cut(other, 20, 40), 1 / 1.001), 20 / 1.001);
  assert.equal(m.ratio, 1.001);
  assert.ok(Math.abs(m.offset) < 0.02, 'offset ' + m.offset);
});
test('audio of something else, or silence, is not matched', () => {
  assert.equal(matchAudio(film, 0, noise(15, 0.8), 0), null);
  assert.equal(matchAudio(film, 0, new Float32Array(15 * AUDIO_RATE), 0), null);
  assert.equal(matchAudio(new Float32Array(60 * AUDIO_RATE), 0, cut(other, 0, 15), 0), null);
});

const pieces = (address) => address.split(';!new_stream;')[1].split(';').filter((p) => p.startsWith('%')).map((p) => p.match(/start=([\d.]+),length=([\d.]+)/).slice(1).map(Number));
test('joined address: a release that starts earlier or later', () => {
  const early = joinedAddress('http://f', 100, 'http://r', 110, { ratio: 1, offset: -5 });
  assert.equal(early, 'edl://!new_stream;!no_clip;!no_chapters;%8%http://f;!new_stream;!no_chapters;%8%http://r,start=5.000,length=100.000');
  assert.deepEqual(pieces(joinedAddress('f', 100, 'r', 95, { ratio: 1, offset: 5 })), [[0, 5], [0, 95]]);
});
test('joined address: never asks for more than the release has', () => {
  assert.deepEqual(pieces(joinedAddress('f', 100, 'r', 60, { ratio: 1, offset: 0 })), [[0, 60]]);
});
test('joined address: a speed difference is spread over pieces', () => {
  const p = pieces(joinedAddress('f', 200, 'r', 300, { ratio: 1.001, offset: -2 }));
  assert.equal(p.length, 3);
  assert.ok(Math.abs(p[1][0] - 82 / 1.001) < 0.001);
  assert.equal(p.reduce((s, x) => s + x[1], 0), 200);
});
test('joined address: lengths are counted in bytes, and semicolons are safe', () => {
  assert.ok(joinedAddress('C:\\é;.mkv', 10, 'r', 10, { ratio: 1, offset: 0 }, { lang: 'hin', title: 'a;b' }).includes('%10%C:\\é;.mkv;!new_stream;!no_chapters;!track_meta,lang=hin,title=%3%a;b;%1%r'));
});

const sized = (letter, title) => parseRelease(torrent(title, { infoHash: letter.repeat(40) }));
const MB = 1024 * 1024;
test('light releases: only what the connection can carry, in the order given', () => {
  const small = sized('a', 'Film Hindi\n👤 5 💾 700 MB');
  const big = sized('b', 'Film Hindi\n👤 50 💾 9 GB');
  const unsized = sized('c', 'Film Hindi\n👤 5');
  assert.deepEqual(lightReleases([big, small, unsized], 7200, 0.5 * MB), [small, unsized]);
  assert.deepEqual(lightReleases([big], 7200, 0.5 * MB), []);
  assert.deepEqual(lightReleases([big], 7200, 2 * MB), [big]);
});
test('light releases: one torrent is tried once', () => {
  const one = sized('a', 'Film Hindi\n👤 5 💾 700 MB');
  const again = parseRelease(torrent('Film Hindi\n👤 5 💾 710 MB', { infoHash: 'a'.repeat(40), fileIdx: 3 }));
  assert.deepEqual(lightReleases([one, again], 7200, MB), [one]);
});
test('spare speed: what is left beside the film, never nothing', () => {
  assert.equal(spareSpeed(2 * MB, 0.5 * MB), Math.round(1.2 * MB));
  assert.equal(spareSpeed(0, 0), Math.round(0.8 * MB)); // nothing measured yet
  assert.equal(spareSpeed(0.2 * MB, 0), Math.round(0.8 * MB)); // Stremio slows down by itself, so a low number proves nothing
  assert.equal(spareSpeed(MB, 3 * MB), Math.round(0.15 * MB));
});
test('the summary says why no release worked', () => {
  assert.equal(whyNone('Hindi', ['offline', 'offline', 'slow']), 'No Hindi release worked right now: 2 didn’t respond, 1 was too slow. Your film keeps its own audio. Try again later, or pick another language.');
  assert.equal(whyNone('Hindi', ['language']), 'No Hindi release worked right now: 1 had no Hindi audio after all. Your film keeps its own audio. Try again later, or pick another language.');
});

test('the start of a piece includes the samples the decoder drops', () => {
  const box = (name, ...words) => {
    const bytes = new Uint8Array(8 + words.length * 4);
    const view = new DataView(bytes.buffer);
    view.setUint32(0, bytes.length);
    [...name].forEach((c, i) => view.setUint8(4 + i, c.charCodeAt(0)));
    words.forEach((w, i) => view.setInt32(8 + i * 4, w));
    return bytes;
  };
  const join = (...parts) => Uint8Array.from(parts.flatMap((p) => [...p]));
  const mdhd = box('mdhd', 0, 0, 0, 48000);
  const tfdt = box('tfdt', 0, 480000);
  assert.equal(mp4Start(mdhd, tfdt), 10);
  assert.equal(mp4Start(join(box('elst', 0, 1, 0, 1024), mdhd), tfdt), 10 + 1024 / 48000);
  assert.equal(mp4Start(join(box('elst', 1 << 24, 1, 0, 0, 0, 2048), mdhd), tfdt), 10 + 2048 / 48000);
  assert.equal(mp4Start(join(box('elst', 0, 1, 0, -1), mdhd), tfdt), 10); // an empty edit
  assert.throws(() => mp4Start(new Uint8Array(20), tfdt));
});

test('two samples that only share a sharp cut do not match', () => {
  let seed = 1;
  const hiss = () => { seed = (seed * 16807) % 2147483647; return (seed / 2147483647 - 0.5) * 1e-4; };
  const hum = (seconds, freq, size) => Float32Array.from({ length: seconds * AUDIO_RATE },
    (_, i) => Math.sin((2 * Math.PI * freq * i) / AUDIO_RATE + 1) * size + hiss());
  assert.equal(matchAudio(hum(60, 50, 0.3), 0, hum(30, 440, 0.125), 60), null);
});

test('English known only from a flag beside another one is a guess', () => {
  const is = (title) => guessed(parseRelease(torrent(title)), 'eng');
  assert.equal(is('The Medium (2021) HDRip-AVC от ExKinoRay | D\n🇬🇧 / 🇷🇺'), true);
  assert.equal(is('Film 1080p English Russian\n🇬🇧 / 🇷🇺'), false);
  assert.equal(is('Film 1080p\n🇬🇧'), false);
  assert.equal(guessed(parseRelease(torrent('Film\n🇬🇧 / 🇷🇺')), 'rus'), false);
});
