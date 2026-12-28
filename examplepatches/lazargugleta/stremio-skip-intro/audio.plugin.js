/**
 * @name Audio
 * @description Adds an "Add audio" button to Stremio's player: play the film with the audio of another release (another language), matched to the picture automatically.
 * @version 0.2.1
 * @author stremio-skip-intro
 * @updateUrl https://raw.githubusercontent.com/lazargugleta/stremio-skip-intro/main/audio.plugin.js
 */
/* jshint esversion: 11, browser: true, devel: true */

(function () {
  'use strict';

  const VERSION = '0.2.1';

  // ---------------------------------------------------------------------------
  // Languages. Codes are the three-letter ones Stremio uses in its settings.
  // ---------------------------------------------------------------------------

  const UNKNOWN = 'und';
  // [code, two-letter codes and variants, flags used by stream addons, words in release names]
  const LANGUAGES = [
    ['eng', 'en', '🇬🇧 🇺🇸', /\b(?:english|eng)\b/i],
    ['hin', 'hi', '🇮🇳', /\bhindi\b/i],
    ['tam', 'ta', '', /\btamil\b/i],
    ['tel', 'te', '', /\btelugu\b/i],
    ['mal', 'ml', '', /\bmalayalam\b/i],
    ['urd', 'ur', '🇵🇰', /\burdu\b/i],
    ['spa', 'es', '🇪🇸', /\b(?:spanish|castellano|espa[nñ]ol)\b/i],
    ['spl', '', '🇲🇽', /\b(?:latino|dual-lat)\b/i],
    ['por', 'pt pob', '🇵🇹 🇧🇷', /\b(?:portugu[eê]se?|dublado)\b/i],
    ['fre', 'fr fra', '🇫🇷', /\b(?:french|truefrench|vff|vfq|vf2)\b/i],
    ['ger', 'de deu', '🇩🇪', /\b(?:german|deutsch)\b/i],
    ['ita', 'it', '🇮🇹', /\b(?:italian|ita)\b/i],
    ['rus', 'ru', '🇷🇺', /\b(?:russian|rus)\b/i],
    ['ukr', 'uk', '🇺🇦', /\b(?:ukrainian|ukr)\b/i],
    ['pol', 'pl', '🇵🇱', /\b(?:polish|lektor|dubbing pl)\b/i],
    ['jpn', 'ja', '🇯🇵', /\b(?:japanese|jpn|jap)\b/i],
    ['kor', 'ko', '🇰🇷', /\b(?:korean|kor)\b/i],
    ['chi', 'zh zho cmn yue', '🇨🇳 🇹🇼 🇭🇰', /\b(?:chinese|mandarin|cantonese)\b/i],
    ['tha', 'th', '🇹🇭', /\bthai\b/i],
    ['vie', 'vi', '🇻🇳', /\bvietnamese\b/i],
    ['ind', 'id', '🇮🇩', /\bindonesian\b/i],
    ['may', 'ms msa', '🇲🇾', /\bmalay\b/i],
    ['ara', 'ar', '🇸🇦 🇦🇪 🇪🇬', /\barabic\b/i],
    ['per', 'fa fas', '🇮🇷', /\b(?:persian|farsi)\b/i],
    ['heb', 'he', '🇮🇱', /\bhebrew\b/i],
    ['tur', 'tr', '🇹🇷', /\bturkish\b/i],
    ['gre', 'el ell', '🇬🇷', /\bgreek\b/i],
    ['dut', 'nl nld', '🇳🇱', /\bdutch\b/i],
    ['swe', 'sv', '🇸🇪', /\bswedish\b/i],
    ['nor', 'no nob', '🇳🇴', /\bnorwegian\b/i],
    ['dan', 'da', '🇩🇰', /\bdanish\b/i],
    ['fin', 'fi', '🇫🇮', /\bfinnish\b/i],
    ['cze', 'cs ces', '🇨🇿', /\bczech\b/i],
    ['slo', 'sk slk', '🇸🇰', /\bslovak\b/i],
    ['slv', 'sl', '🇸🇮', /\bslovenian\b/i],
    ['hun', 'hu', '🇭🇺', /\bhungarian\b/i],
    ['rum', 'ro ron', '🇷🇴', /\bromanian\b/i],
    ['bul', 'bg', '🇧🇬', /\bbulgarian\b/i],
    ['srp', 'sr scc', '🇷🇸', /\bserbian\b/i],
    ['hrv', 'hr', '🇭🇷', /\bcroatian\b/i],
    ['lit', 'lt', '🇱🇹', /\blithuanian\b/i],
    ['lav', 'lv', '🇱🇻', /\blatvian\b/i],
    ['est', 'et', '🇪🇪', /\bestonian\b/i],
  ];
  const CODES = new Map();
  for (const [code, variants] of LANGUAGES) for (const c of [code, ...variants.split(' ')]) if (c) CODES.set(c, code);

  /** One code per language: "fr", "fra" and "fre" are all "fre". */
  function languageCode(raw) {
    const c = String(raw || '').toLowerCase().split(/[-_]/)[0];
    return CODES.get(c) || (/^[a-z]{3}$/.test(c) ? c : UNKNOWN);
  }
  /** Files never say "Latin American Spanish"; they say Spanish. */
  const sameLanguage = (a, b) => (a === 'spl' ? 'spa' : a) === (b === 'spl' ? 'spa' : b);

  const LANGUAGE_NAMES = { spl: 'Spanish (Latin America)', [UNKNOWN]: 'Language not stated' };
  function languageName(code) {
    if (LANGUAGE_NAMES[code]) return LANGUAGE_NAMES[code];
    try { return new Intl.DisplayNames(['en'], { type: 'language' }).of(code); } catch (_) { return code; }
  }

  // ---------------------------------------------------------------------------
  // Releases offered by the user's stream addons
  // ---------------------------------------------------------------------------

  const SOURCES = [
    ['WEB', /\b(?:web(?:[ .-]?(?:dl|rip|hd))?|amzn|nf)\b/i],
    ['BluRay', /\b(?:blu-?ray|b[dr]-?rip|remux|bd)\b/i],
    ['HDTV', /\b(?:hdtv|pdtv)\b/i],
    ['DVD', /\bdvd(?:rip|scr)?\b/i],
    ['Cinema recording', /\b(?:cam|hdcam|telesync|hdts)\b/i],
  ];
  const sourceOf = (text) => (SOURCES.find(([, re]) => re.test(text)) || [null])[0];

  /** Audio languages a release claims to have. Addons add flags for subtitles too, so those are taken out. */
  function releaseLanguages(text, filmName) {
    // "The Italian Job" is not in Italian.
    const words = filmName ? text.split(new RegExp(filmName.split(/[^\p{L}\p{N}]+/u).filter(Boolean).join('[^\\p{L}\\p{N}]+'), 'iu')).join(' ') : text;
    const spoken = words.replace(/\b(?:english|eng|en|hindi|french|spanish)[ .-]*sub(?:s|bed|titles?)?\b/gi, ' ');
    const found = LANGUAGES.filter(([, , flags, re]) => re.test(spoken) || (flags && flags.split(' ').some((f) => text.includes(f)))).map(([code]) => code);
    const drop = new Set();
    if (/sub/i.test(words) && !LANGUAGES[0][3].test(spoken)) drop.add('eng');
    if (/vostfr/i.test(words) && !/\b(?:multi|french|truefrench|vff|vfq|vf2)\b/i.test(spoken)) drop.add('fre');
    // One flag stands for all Indian languages.
    if (found.some((c) => ['tam', 'tel', 'mal'].includes(c)) && !/\bhindi\b/i.test(spoken)) drop.add('hin');
    if (found.includes('spl') && !text.includes('🇪🇸') && !/castellano/i.test(spoken)) drop.add('spa');
    return found.filter((c) => !drop.has(c));
  }

  /** What the panel needs to know about one stream, or null when it can't be used. */
  /** An English flag next to another one often stands for subtitles only, so without the word it is a guess. */
  const guessed = (release, code) => code === 'eng' && release.languages.length > 1 && !LANGUAGES[0][3].test(release.text);

  function parseRelease(stream, filmName) {
    const hints = stream.behaviorHints || {};
    const direct = /^https?:/.test(stream.url || '');
    if ((!stream.infoHash && !direct) || hints.proxyHeaders) return null;
    const text = String(stream.title || stream.description || '');
    const all = [stream.name, text, hints.filename].filter(Boolean).join('\n');
    const size = text.match(/([\d.]+)\s*([GM])i?B\b/i);
    const seeders = text.match(/(?:👤|👥|🌱|seed(?:er)?s?\s*:?)\s*(\d+)/iu);
    const resolution = all.match(/\b(2160|1440|1080|720|576|480)p\b/i) || (/\b4k\b/i.test(all) ? [0, '2160'] : null);
    return {
      stream,
      key: stream.infoHash ? stream.infoHash.toLowerCase() + ':' + (stream.fileIdx == null ? '' : stream.fileIdx) : stream.url,
      name: (text.split('\n')[0] || hints.filename || stream.name || 'Release').trim(),
      text,
      languages: releaseLanguages(text + '\n' + (hints.filename || ''), filmName),
      sizeGB: size ? Number(size[1]) / (/m/i.test(size[2]) ? 1024 : 1) : hints.videoSize ? hints.videoSize / 1024 ** 3 : null,
      seeders: seeders ? Number(seeders[1]) : null,
      direct,
      resolution: resolution ? resolution[1] + 'p' : null,
      source: sourceOf(all),
      several: /\b(?:multi|dual)\b/i.test(all),
    };
  }

  /** Both versions download at once, so many seeders and a small file matter more than picture quality. */
  function releaseScore(r, filmSource) {
    const health = r.direct ? 7 : r.seeders === null ? 2 : r.seeders === 0 ? -6 : Math.min(7, Math.log2(1 + r.seeders));
    return health - Math.min(5, (r.sizeGB || 3) * 0.3) + (filmSource && r.source === filmSource ? 1.5 : 0) - (r.source === 'Cinema recording' ? 6 : 0);
  }

  /** [{ code, releases }]: the preferred language first, unstated ones last, the rest by name. */
  function groupReleases(releases, preferred, filmSource) {
    const groups = new Map();
    for (const r of releases) {
      for (const code of r.languages.length ? r.languages : [UNKNOWN]) {
        if (!groups.has(code)) groups.set(code, []);
        groups.get(code).push(r);
      }
    }
    const place = (code) => (code === preferred ? 0 : code === UNKNOWN ? 2 : 1);
    return [...groups]
      .map(([code, list]) => ({ code, releases: list.slice().sort((a, b) => releaseScore(b, filmSource) - releaseScore(a, filmSource)) }))
      .sort((a, b) => place(a.code) - place(b.code) || languageName(a.code).localeCompare(languageName(b.code)));
  }

  const MB = 1024 * 1024;

  /** Bytes per second left for a second download. Low measurements prove nothing: Stremio slows down once it's ahead. */
  function spareSpeed(best, filmNeeds) {
    return Math.round(Math.max(0.15 * MB, (Math.max(MB, best || 0) - filmNeeds) * 0.8));
  }

  /** Releases a connection with `limit` bytes per second to spare can play along, each torrent once. */
  function lightReleases(releases, seconds, limit) {
    const seen = new Set();
    return releases.filter((r) => {
      const id = r.stream.infoHash ? r.stream.infoHash.toLowerCase() : r.key;
      if (seen.has(id) || (r.sizeGB && (r.sizeGB * 1024 * MB) / seconds > limit)) return false;
      return !!seen.add(id);
    });
  }

  /** Why every release of a language failed, for the panel. */
  function whyNone(language, reasons) {
    const texts = [
      ['offline', 'didn’t respond'],
      ['slow', 'was too slow', 'were too slow'],
      ['large', 'was too large for your internet', 'were too large for your internet'],
      ['language', 'had no ' + language + ' audio after all'],
      ['mismatch', 'didn’t fit this film'],
      ['other', 'couldn’t be played'],
    ];
    const parts = texts.map(([reason, one, many]) => {
      const n = reasons.filter((x) => x === reason).length;
      return n && n + ' ' + (n > 1 && many ? many : one);
    }).filter(Boolean);
    return 'No ' + language + ' release worked right now' + (parts.length ? ': ' + parts.join(', ') : '') + '. Your film keeps its own audio. Try again later, or pick another language.';
  }

  // ---------------------------------------------------------------------------
  // Matching. Different languages share the same music and effects recording, so
  // the two waveforms correlate sharply at the right shift and nowhere else.
  // ---------------------------------------------------------------------------

  const AUDIO_RATE = 8000;
  const RATIOS = [1, 1.001, 1 / 1.001]; // 24 against 23.976 frames per second
  const MIN_STRENGTH = 11.5; // on a real film: right 12 to 33, wrong 6 to 9
  const MIN_LEAD = 1.4; // over the best shift elsewhere

  function fft(re, im, inverse) {
    const n = re.length;
    for (let i = 1, j = 0; i < n; i++) {
      let bit = n >> 1;
      for (; j & bit; bit >>= 1) j ^= bit;
      j ^= bit;
      if (i < j) {
        let t = re[i]; re[i] = re[j]; re[j] = t;
        t = im[i]; im[i] = im[j]; im[j] = t;
      }
    }
    for (let len = 2; len <= n; len <<= 1) {
      const half = len >> 1;
      const step = ((inverse ? 2 : -2) * Math.PI) / len;
      const cos = new Float64Array(half);
      const sin = new Float64Array(half);
      for (let k = 0; k < half; k++) { cos[k] = Math.cos(step * k); sin[k] = Math.sin(step * k); }
      for (let i = 0; i < n; i += len) {
        for (let k = 0; k < half; k++) {
          const p = i + k;
          const q = p + half;
          const x = re[q] * cos[k] - im[q] * sin[k];
          const y = re[q] * sin[k] + im[q] * cos[k];
          re[q] = re[p] - x; im[q] = im[p] - y;
          re[p] += x; im[p] += y;
        }
      }
    }
  }

  /** Where `clip` sits in `film`, in seconds, and how far that stands out: { at, strength, rival }. */
  function correlate(film, clip) {
    // In silence, rounding errors would be all there is to compare.
    const silent = (x) => x.reduce((sum, v) => sum + v * v, 0) < x.length * 1e-10;
    if (silent(film) || silent(clip)) return { at: 0, strength: 0, rival: 0 };
    const n = 1 << Math.ceil(Math.log2(film.length + clip.length));
    // Both go through one transform, as the real and imaginary part, and are separated afterwards.
    const ar = new Float64Array(n), ai = new Float64Array(n);
    ar.set(film);
    ai.set(clip);
    // A sharp cut at the ends would count as sound that both have in common.
    const fade = AUDIO_RATE / 2;
    for (const [data, length] of [[ar, film.length], [ai, clip.length]]) {
      for (let i = 0; i < Math.min(fade, length / 2); i++) {
        data[i] *= i / fade;
        data[length - 1 - i] *= i / fade;
      }
    }
    fft(ar, ai);
    for (let i = 0; i <= n / 2; i++) {
      const j = (n - i) % n;
      const freq = (i * AUDIO_RATE) / n;
      const fr = ar[i] + ar[j], fi = ai[i] - ai[j]; // film
      const cr = ai[i] + ai[j], ci = ar[j] - ar[i]; // clip
      const re = fr * cr + fi * ci;
      const im = fi * cr - fr * ci;
      const size = Math.hypot(re, im);
      // Every frequency counts equally: otherwise loud speech would drown out what the versions share.
      const w = freq > 100 && freq < 3600 && size > 0 ? 1 / size : 0;
      ar[i] = ar[j] = re * w;
      ai[i] = im * w;
      ai[j] = -im * w;
    }
    fft(ar, ai, true);
    let power = 0;
    let top = 0;
    for (let i = 0; i < n; i++) {
      power += ar[i] * ar[i];
      if (ar[i] > ar[top]) top = i;
    }
    let rival = 0;
    for (let i = 0; i < n; i++) {
      const gap = Math.abs(i - top);
      if (Math.min(gap, n - gap) > AUDIO_RATE / 2 && ar[i] > rival) rival = ar[i];
    }
    const unit = Math.sqrt(power / n) || 1;
    return { at: (top > film.length ? top - n : top) / AUDIO_RATE, strength: ar[top] / unit, rival: rival / unit };
  }

  function stretch(samples, ratio) {
    if (ratio === 1) return samples;
    const out = new Float32Array(Math.floor((samples.length - 1) * ratio));
    for (let i = 0; i < out.length; i++) {
      const at = i / ratio;
      const k = Math.floor(at);
      out[i] = samples[k] + (samples[k + 1] - samples[k]) * (at - k);
    }
    return out;
  }

  /**
   * How the release runs against the film: { ratio, offset } with film = release * ratio + offset, or null when unsure.
   * `filmFrom` and `clipFrom` are where the samples start, in seconds.
   */
  function matchAudio(film, filmFrom, clip, clipFrom) {
    let best = null;
    for (const ratio of RATIOS) {
      if (best && best.strength > 2 * MIN_STRENGTH) break; // clear already
      const m = correlate(film, stretch(clip, ratio));
      if (m.strength >= MIN_STRENGTH && m.strength >= m.rival * MIN_LEAD && (!best || m.strength > best.strength * 1.1)) {
        best = { ratio, offset: filmFrom + m.at - clipFrom * ratio, strength: m.strength };
      }
    }
    return best;
  }

  // ---------------------------------------------------------------------------
  // Playing both. Stremio refuses mpv's audio-add, but opens any address, and an
  // edl:// address plays one file with the tracks of another on the same clock.
  // ---------------------------------------------------------------------------

  const PIECE_S = 80; // at 0.1 % speed difference, pieces this long stay within 0.04 s

  const quoted = (url) => '%' + new TextEncoder().encode(url).length + '%' + url;

  function joinedAddress(filmUrl, filmLength, url, length, { ratio, offset }, label) {
    const parts = [];
    let at = 0;
    if (offset > 0.01) {
      // Nothing to play yet, but the address can't hold silence: the release's own start fills the gap.
      at = Math.min(offset, length);
      parts.push([0, at]);
    }
    while (at < filmLength - 0.05) {
      const start = (at - offset) / ratio;
      const span = Math.min(filmLength - at, length - start, ratio === 1 ? Infinity : PIECE_S);
      if (span < 0.05) break;
      parts.push([start, span]);
      at += span;
    }
    const meta = label ? '!track_meta,lang=' + label.lang + ',title=' + quoted(label.title) + ';' : '';
    return 'edl://!new_stream;!no_clip;!no_chapters;' + quoted(filmUrl) + ';!new_stream;!no_chapters;' + meta +
      parts.map(([s, l]) => quoted(url) + ',start=' + s.toFixed(3) + ',length=' + l.toFixed(3)).join(';');
  }

  if (typeof document === 'undefined') { // node tests
    module.exports = { languageCode, releaseLanguages, guessed, parseRelease, groupReleases, lightReleases, spareSpeed, whyNone, correlate, stretch, matchAudio, mp4Start, joinedAddress, AUDIO_RATE };
    return;
  }

  if (window.__stremioAudioLoaded) return;
  window.__stremioAudioLoaded = true;

  const warn = (...args) => console.warn('[Audio]', ...args);
  const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));
  /** An error whose message is meant for the user. `reason` is one of those in whyNone. */
  const problem = (text, reason = 'other') => Object.assign(new Error(text), { shown: true, reason });

  async function request(url, { signal, timeout = 20000, as = 'json', body } = {}) {
    const ctrl = new AbortController();
    const timer = setTimeout(() => ctrl.abort(), timeout);
    const stop = () => ctrl.abort();
    if (signal) {
      if (signal.aborted) ctrl.abort();
      signal.addEventListener('abort', stop);
    }
    try {
      const post = body && { method: 'POST', headers: { 'content-type': 'application/json' }, body: JSON.stringify(body) };
      const res = await fetch(url, { ...post, signal: ctrl.signal });
      if (!res.ok) throw new Error('HTTP ' + res.status);
      return await res[as]();
    } finally {
      clearTimeout(timer);
      if (signal) signal.removeEventListener('abort', stop);
    }
  }

  // ---------------------------------------------------------------------------
  // Stremio
  // ---------------------------------------------------------------------------

  const findPlayer = () => document.querySelector('[class*="player-container"]');

  async function coreState(field) {
    const core = window.core && typeof window.core.getState === 'function' ? window.core : window.services && window.services.core && window.services.core.transport;
    return core ? core.getState(field) : null;
  }

  /** What is playing: { id, type, title, filename, url, infoHash, fileIdx } or null. */
  async function currentVideo() {
    const st = await coreState('player');
    const sel = st && st.selected;
    const path = sel && ((sel.streamRequest && sel.streamRequest.path) || sel.subtitlesPath);
    const ready = st && st.stream && st.stream.type === 'Ready' && st.stream.content;
    if (!path || !ready) return null;
    const stream = sel.stream || {};
    const meta = st.metaItem && st.metaItem.type === 'Ready' && st.metaItem.content;
    return {
      id: path.id,
      type: path.type,
      title: (meta && meta.name) || '',
      filename: (stream.behaviorHints && stream.behaviorHints.filename) || stream.description || stream.title || '',
      url: ready.url,
      infoHash: String(stream.infoHash || '').toLowerCase(),
      fileIdx: stream.fileIdx,
    };
  }

  async function settings() {
    const ctx = await coreState('ctx');
    return ctx.profile.settings;
  }

  /** Addresses of the installed addons that offer streams for this video. */
  async function streamAddresses(video) {
    const ctx = await coreState('ctx');
    const out = [];
    for (const { manifest, transportUrl } of ctx.profile.addons) {
      const resource = (manifest.resources || []).find((r) => (r.name || r) === 'stream');
      if (!resource || !/\/manifest\.json$/.test(transportUrl)) continue;
      const types = resource.types || manifest.types || [];
      const prefixes = resource.idPrefixes || manifest.idPrefixes;
      if (!types.includes(video.type) || (prefixes && !prefixes.some((p) => video.id.startsWith(p)))) continue;
      out.push(transportUrl.replace(/manifest\.json$/, 'stream/' + video.type + '/' + encodeURIComponent(video.id) + '.json'));
    }
    return out;
  }

  // ---------------------------------------------------------------------------
  // mpv, through the same channel Stremio's page uses
  // ---------------------------------------------------------------------------

  const mpv = {
    props: {},
    failed: false,

    available: () => !!(window.chrome && window.chrome.webview && window.chrome.webview.addEventListener),

    listen(ev) {
      let message = ev.data;
      if (typeof message === 'string') try { message = JSON.parse(message); } catch (_) { return; }
      const [name, data] = (message && Array.isArray(message.args) && message.args) || [];
      if (name === 'mpv-prop-change' && data) {
        const before = mpv.props[data.name];
        mpv.props[data.name] = data.data;
        if (data.name === 'aid' && data.data !== before) player.trackChanged(data.data);
      } else if (name === 'mpv-event-ended' && data && data.error) mpv.failed = true;
    },

    send(...args) {
      window.chrome.webview.postMessage(JSON.stringify({ id: 0, type: 6, args }));
    },
    set(name, value) { this.send('mpv-set-prop', [name, value]); },
    load(url, at) {
      this.failed = false;
      this.props['track-list'] = null;
      this.send('mpv-command', ['loadfile', url, 'replace', '-1', 'start=+' + Math.max(0, at).toFixed(2)]);
    },

    tracks(type) { return (this.props['track-list'] || []).filter((t) => t.type === type); },

    /** Stremio only reports changes, so ask again for what was reported before this plugin was loaded. */
    async know(...names) {
      for (const name of names) if (this.props[name] === undefined) this.send('mpv-observe-prop', name);
      for (let i = 0; i < 20 && names.some((name) => this.props[name] === undefined); i++) await sleep(50);
    },
  };

  /** Playing position and length in seconds. */
  function playback() {
    const [time, duration] = [...document.querySelectorAll('[class*="seek-bar"] [class*="label"]')].map((el) => el.textContent.trim())
      .filter((t) => /^\d+(:\d{1,2}){1,2}$/.test(t)).map((t) => t.split(':').reduce((sum, part) => sum * 60 + Number(part), 0));
    const exact = mpv.props['time-pos'];
    const at = typeof exact === 'number' ? exact : time;
    return duration > 0 && at >= 0 ? { time: at, duration } : null;
  }

  // ---------------------------------------------------------------------------
  // Stremio's local server: opens releases, lists their tracks, hands out audio
  // ---------------------------------------------------------------------------

  const probe = (server, url, signal, timeout = 60000) => request(server + '/hlsv2/probe?' + new URLSearchParams({ mediaURL: url }), { signal, timeout });

  class AudioReader {
    // Same idea as in the Subtitles plugin: pieces of a few seconds, all channels, one request at a time.
    constructor(server, mediaUrl, track, signal) {
      this.session = server + '/hlsv2/saud' + Math.random().toString(36).slice(2);
      this.base = this.session + '/audio' + track;
      this.query = '?' + new URLSearchParams({ mediaURL: mediaUrl, videoCodecs: 'h264', audioCodecs: 'aac', maxAudioChannels: '8' });
      this.signal = signal;
      this.done = new Map(); // piece number -> { start, samples }
      this.got = 0; // answers so far
    }

    async get(path, as) {
      const data = await request(this.base + path + this.query, { signal: this.signal, timeout: 90000, as });
      this.got++;
      return data;
    }

    async prepare() {
      const list = await this.get('.m3u8', 'text');
      let at = 0;
      this.pieces = [...list.matchAll(/#EXTINF:([\d.]+)[^\n]*\n[^\n]*?segment(\d+)\.m4s/g)].map((m) => {
        const piece = { start: at, end: at + Number(m[1]), n: Number(m[2]) };
        at = piece.end;
        return piece;
      });
      if (!this.pieces.length) throw new Error('no audio pieces');
      this.init = new Uint8Array(await this.get('/init.mp4', 'arrayBuffer'));
    }

    /** Mono samples from `from` to `to` seconds. */
    async read(from, to) {
      if (!this.pieces) await this.prepare();
      const wanted = this.pieces.filter((p) => p.end > from && p.start < to);
      const missing = wanted.filter((p) => !this.done.has(p.n));
      while (missing.length) {
        const run = [missing.shift()];
        while (missing.length && run.length < 15 && missing[0].n === run[run.length - 1].n + 1) run.push(missing.shift());
        const parts = [];
        for (const p of run) parts.push(new Uint8Array(await this.get('/segment' + p.n + '.m4s', 'arrayBuffer')));
        const data = await new Blob([this.init, ...parts]).arrayBuffer();
        const audio = await new OfflineAudioContext(1, 1, AUDIO_RATE).decodeAudioData(data);
        const block = { start: mp4Start(this.init, parts[0]), samples: mono(audio) };
        for (const p of run) this.done.set(p.n, block);
      }
      const out = new Float32Array(Math.max(0, Math.round((to - from) * AUDIO_RATE)));
      for (const block of new Set(wanted.map((p) => this.done.get(p.n)))) {
        const at = Math.round((block.start - from) * AUDIO_RATE);
        const first = Math.max(0, -at);
        const count = Math.min(block.samples.length - first, out.length - Math.max(0, at));
        if (count > 0) out.set(block.samples.subarray(first, first + count), Math.max(0, at));
      }
      return out;
    }

    close() {
      if (this.pieces) fetch(this.session + '/destroy').catch(() => {});
    }
  }

  function mono(audio) {
    const out = new Float32Array(audio.length);
    for (let c = 0; c < audio.numberOfChannels; c++) {
      if (c === 3 && audio.numberOfChannels >= 6) continue; // the bass channel
      const data = audio.getChannelData(c);
      for (let i = 0; i < out.length; i++) out[i] += data[i];
    }
    return out;
  }

  /**
   * When the decoded sound of an mp4 fragment starts, in seconds: its tfdt box, plus the start-up samples
   * the decoder drops from every block it is given (media time in the elst box, 1024 or 2048 as a rule).
   */
  function mp4Start(init, fragment) {
    const box = (bytes, name) => {
      const at = bytes.findIndex((_, i) => i >= 4 && [...name].every((c, k) => bytes[i + k] === c.charCodeAt(0)));
      return at < 0 ? null : new DataView(bytes.buffer, bytes.byteOffset + at + 4);
    };
    const mdhd = box(init, 'mdhd');
    const tfdt = box(fragment, 'tfdt');
    const elst = box(init, 'elst');
    if (!mdhd || !tfdt) throw new Error('unexpected audio format');
    const scale = mdhd.getUint8(0) === 1 ? mdhd.getUint32(20) : mdhd.getUint32(12);
    const time = tfdt.getUint8(0) === 1 ? Number(tfdt.getBigUint64(4)) : tfdt.getUint32(4);
    const skip = !elst || !elst.getUint32(4) ? 0 : elst.getUint8(0) === 1 ? Number(elst.getBigInt64(16)) : elst.getInt32(12);
    return (time + Math.max(0, skip)) / scale;
  }

  let worker = null;

  /** matchAudio in the background: it takes seconds, and Stremio's controls have to stay quick. */
  function compare(...args) {
    if (!worker) {
      const code = [fft, correlate, stretch, matchAudio].join('\n') + '\nconst ' +
        Object.entries({ AUDIO_RATE, MIN_STRENGTH, MIN_LEAD }).map(([k, v]) => k + ' = ' + v).join(', ') + ', RATIOS = ' + JSON.stringify(RATIOS) +
        ';\nonmessage = (e) => postMessage(matchAudio(...e.data));';
      const url = URL.createObjectURL(new Blob([code], { type: 'text/javascript' }));
      worker = new Worker(url);
      URL.revokeObjectURL(url);
    }
    return new Promise((resolve, reject) => {
      const mine = worker;
      const failed = (e) => {
        if (worker === mine) worker = null;
        mine.terminate();
        reject(new Error('comparing failed: ' + (e && e.message)));
      };
      mine.onerror = failed;
      mine.onmessage = (e) => resolve(e.data);
      mine.postMessage(args);
    });
  }

  function stopComparing() {
    if (worker) worker.terminate();
    worker = null;
  }

  // ---------------------------------------------------------------------------
  // The added audio, from picking a release to playing it
  // ---------------------------------------------------------------------------

  const CLIP_S = 30; // audio compared per step, up to three steps
  const SEARCH_S = 90; // largest shift looked for around the expected place
  const RECHECK_S = 300;

  const SPEED_KEY = 'stremioaudio.speed'; // highest download speed seen, bytes per second

  const player = {
    search: null, // the picked language and its releases, until the film's own audio is back
    job: null, // the release being tried, or playing
    busy: false, // the film is being reloaded

    active() { return !!(this.job && this.job.playing); },
    searching() { return !!this.search && !this.active(); },

    /** Forgets the added audio. Stremio itself has moved on, or `restore` puts the film back. */
    stop() {
      const { job, search } = this;
      this.job = this.search = null;
      if (job) this.drop(job);
      if (!search) return;
      search.abort.abort();
      search.opening.abort();
      if (search.film) search.film.close();
      for (const hash of search.opened) this.forget(search, hash);
    },

    drop(job) {
      job.abort.abort();
      stopComparing();
      for (const reader of (job.readers || new Map()).values()) reader.close();
      if (job.delay) mpv.set('audio-delay', 0);
    },

    /** Don't keep downloading a release nobody listens to, unless it is what plays now. */
    forget(search, hash) {
      search.opened.delete(hash);
      currentVideo().catch(() => null).then((video) => {
        const wanted = (video && video.infoHash === hash) || (this.search && this.search.opened.has(hash));
        if (!wanted) return fetch(search.server + '/' + hash + '/remove');
      }).catch(() => {});
    },

    /** Bytes per second a second download may use beside the film. */
    async spare() {
      let filmNeeds = 0;
      try {
        const video = await currentVideo();
        const now = playback();
        if (video && video.infoHash && now) {
          const stats = await request(video.url.split('?')[0] + '/stats.json', { timeout: 5000 });
          this.sawSpeed(stats.downloadSpeed);
          if (stats.streamLen > 0 && !(stats.streamProgress >= 0.99)) filmNeeds = stats.streamLen / now.duration;
        }
      } catch (e) {
        warn('film speed unknown', e);
      }
      return spareSpeed(Number(localStorage.getItem(SPEED_KEY)), filmNeeds);
    },

    sawSpeed(speed) {
      if (speed > (Number(localStorage.getItem(SPEED_KEY)) || 0)) localStorage.setItem(SPEED_KEY, String(Math.round(speed)));
    },

    /**
     * Plays the film with the first of `releases` ({ stream } or { path }) that works. `code` is the wanted language.
     * Every failure leaves or brings back the film as it was.
     */
    async use(releases, code, say, limit = Infinity, previous = null) {
      if (this.busy) return;
      if (this.active()) await this.restore();
      else this.stop();
      const search = this.search = {
        key: location.hash, code, say, releases, limit, abort: new AbortController(), opening: new AbortController(),
        opened: new Set(), tried: new Set(), reasons: [], last: null, film: null, fallback: null,
      };
      const gone = () => this.search !== search || search.key !== location.hash;
      say('Checking which releases are available… Your film keeps its own audio until one works.');
      try {
        const video = await currentVideo();
        const now = playback();
        if (gone()) return;
        if (!video || !now || !mpv.available()) throw problem('The film has to be playing first.');
        search.filmUrl = video.url;
        search.length = now.duration;
        search.server = (await settings()).streamingServerUrl.replace(/\/$/, '');
        if (gone()) return;

        const next = this.openSome(search);
        for (let opened; (opened = await next());) {
          if (gone()) return;
          search.tried.add(opened.release);
          try {
            return await this.attempt(search, opened, true);
          } catch (e) {
            if (gone()) return;
            this.failed(search, opened, e);
          }
        }
        if (gone()) return;
        if (previous) {
          say('No other release worked. Going back to the previous one…');
          const back = await this.open(search, previous.release).then((opened) => this.attempt(search, opened, false, previous.map)).then(() => true, (e) => { warn('the previous release is gone', e); return false; });
          if (gone()) return;
          if (back) {
            if (previous.delay) this.nudge(previous.delay);
            return say('No other ' + languageName(code) + ' release worked, so the previous one is back on.');
          }
        }
        if (search.fallback) return await this.attempt(search, await this.open(search, search.fallback), false);
        throw releases.length === 1 && search.last ? search.last : problem(whyNone(languageName(code), search.reasons));
      } catch (e) {
        if (gone()) return;
        warn('adding audio failed', e);
        this.stop();
        say(e.shown ? e.message : 'This audio couldn’t be added. Your film is unchanged. Try another release.', true);
      }
    },

    failed(search, { release, hash }, e) {
      warn('release skipped', release.name, e);
      search.last = e;
      if (e.reason !== 'timing') this.note(search, release, e);
      if (this.job) this.drop(this.job);
      this.job = null;
      if (hash) this.forget(search, hash);
    },

    /** Only releases that claim to have the language are worth explaining. */
    note(search, release, e) {
      if (!release.languages || release.languages.includes(search.code)) search.reasons.push(e.reason || 'other');
    },

    /** Most listed releases turn out to be dead, so five are opened at a time and handed out as they answer. */
    openSome(search) {
      const waiting = search.releases.slice();
      const ready = [];
      let running = 0;
      let wake = () => {};
      const start = () => {
        while (running + ready.length < 5 && waiting.length && !search.opening.signal.aborted) {
          const release = waiting.shift();
          running++;
          this.open(search, release).then((opened) => ready.push(opened), (e) => {
            if (search.opening.signal.aborted) return;
            search.tried.add(release);
            this.failedToOpen(search, release, e);
          }).then(() => {
            running--;
            start();
            wake();
          });
        }
      };
      return async () => {
        start();
        while (!ready.length && running) await new Promise((resolve) => { wake = resolve; });
        return ready.shift() || null;
      };
    },

    failedToOpen(search, release, e) {
      warn('release not available', release.name, e);
      search.last = e;
      this.note(search, release, e);
      if (release.stream && release.stream.infoHash) this.forget(search, release.stream.infoHash.toLowerCase());
    },

    /** Opens a release on Stremio's server and reads which audio it has: { release, url, size, hash, length, tracks, track }. */
    async open(search, release) {
      const { stream, path } = release;
      const checked = async (opened) => {
        const info = await probe(search.server, opened.url, search.opening.signal, 30000)
          .catch((e) => { warn('probe failed', e); throw problem('This release isn’t responding.', opened.hash ? 'offline' : 'other'); });
        const audio = ((info && info.streams) || []).filter((s) => s.track === 'audio');
        const length = info && info.format && info.format.duration;
        if (!audio.length || !(length > 0)) throw problem('There’s no usable audio in this file.');
        const tracks = audio.map((s) => languageCode(s.language));
        return { release, ...opened, length, tracks, track: this.chooseTrack(tracks, search.code) };
      };
      if (path) return checked({ url: path });
      if (!stream.infoHash) return checked({ url: stream.url });
      const hash = stream.infoHash.toLowerCase();
      const sources = stream.sources && stream.sources.length ? stream.sources : ['dht:' + hash];
      search.opened.add(hash);
      const info = await request(search.server + '/' + hash + '/create', {
        signal: search.opening.signal, timeout: 20000,
        body: { torrent: { infoHash: hash }, peerSearch: { sources: [...new Set(sources.concat('dht:' + hash))], min: 40, max: 150 }, guessFileIdx: {} },
      }).catch((e) => { warn('open failed', e); throw problem('Nobody is sharing this release right now.', 'offline'); });
      const idx = stream.fileIdx != null ? stream.fileIdx : info && info.guessedFileIdx;
      if (idx == null || idx < 0) throw problem('There’s no film in this release.');
      const size = info && info.files && info.files[idx] && info.files[idx].length;
      if (size && size / search.length > search.limit * 1.1) throw problem('This release is too large for your internet.', 'large');
      return checked({ hash, size, url: search.server + '/' + hash + '/' + idx });
    },

    /** Checks one opened release and plays it. With `check`, a release whose timing can't be confirmed only counts when nothing better turns up. */
    async attempt(search, { release, url, size, hash, length, tracks, track }, check, map = null) {
      const { say, code } = search;
      const job = this.job = {
        search, key: search.key, code, say, release, url, size, tracks, track, otherLength: length, infoHash: hash, abort: new AbortController(), playing: false, delay: 0, map,
        server: search.server, filmUrl: search.filmUrl, length: search.length, original: search.original,
      };
      const gone = () => this.job !== job || job.key !== location.hash;
      const speed = job.otherLength / job.length;
      if ((speed > 0.955 && speed < 0.965) || (speed > 1.035 && speed < 1.048)) throw problem('This audio runs at a different speed than your film (a TV version), so it can’t stay in sync.', 'mismatch');

      if (check) {
        say('Matching the audio to the film…');
        const started = Date.now();
        const slow = problem('This release downloads too slowly to play along, so the film would keep stopping.', 'slow');
        const matching = this.match(job, (playback() || { time: 0 }).time);
        matching.catch(() => {}); // when the watch below ends first
        job.map = await Promise.race([matching, this.watchSpeed(job, matching).then(() => { throw slow; })]);
        if (gone()) return;
        if (!job.map && Math.abs(speed - 1) > 0.1) throw problem('This audio doesn’t seem to belong to this film: its length is different and nothing in it matches.', 'mismatch');
        if (!(await this.fastEnough(job, (Date.now() - started) / 1000))) throw slow;
        if (gone()) return;
        if (!job.map) {
          search.fallback = search.fallback || release;
          throw problem('The timing couldn’t be confirmed.', 'timing');
        }
      }
      await this.play(job, playback() || { time: 0 });
      if (gone()) return;
      search.opening.abort();
      for (const other of [...search.opened]) if (other !== hash) this.forget(search, other);
      const moved = job.map && job.map.offset;
      const name = languageName(job.tracks[job.track] === UNKNOWN ? job.code : job.tracks[job.track]);
      say(!job.map ? 'The added audio is on, but its timing couldn’t be confirmed yet. It’s checked again as you watch, or you can move it below.'
        : (job.tracks[job.track] === UNKNOWN && job.code === UNKNOWN ? 'The added' : name) + ' audio is on' +
          (Math.abs(moved) < 0.05 ? '. It already matched the film.' : ', moved ' + Math.abs(moved).toFixed(1) + ' s ' + (moved > 0 ? 'later' : 'earlier') + ' to match the film.'));
    },

    /** Releases of the playing language that weren't tried yet. */
    /** What is playing now, to come back to when no other release works. */
    current() { return this.job && this.job.playing ? { release: this.job.release, map: this.job.map, delay: this.job.delay } : null; },

    untried() { return this.search ? this.search.releases.filter((r) => !this.search.tried.has(r)) : []; },

    chooseTrack(tracks, code) {
      const at = tracks.findIndex((c) => sameLanguage(c, code));
      if (at >= 0) return at;
      const unnamed = tracks.indexOf(UNKNOWN);
      if (code === UNKNOWN) return 0;
      if (unnamed >= 0) return unnamed;
      throw problem('This release has no ' + languageName(code) + ' audio after all. It has ' + [...new Set(tracks)].map(languageName).join(', ') + '.', 'language');
    },

    /** Compares the audio around `time` (film seconds). Returns { ratio, offset } or null. */
    async match(job, time) {
      const signal = job.abort.signal;
      const { search } = job;
      if (!search.film) search.film = new AudioReader(job.server, job.filmUrl, 0, search.abort.signal);
      if (!job.readers) job.readers = new Map();
      // All tracks of one file share their timing, and one may be in the film's own language, which matches
      // at once. So before downloading more, try the others. The one that worked goes first next time.
      const order = [...new Set([job.matched, job.track, ...job.tracks.keys()])].filter((t) => t !== undefined).slice(0, 3);
      const expected = job.map ? (time - job.map.offset) / job.map.ratio : time;
      const room = Math.max(0, Math.min(job.otherLength, job.length) - 3 * CLIP_S - 5);
      const from = Math.max(0, Math.min(expected, room));
      const center = job.map ? from * job.map.ratio + job.map.offset : from;
      const steps = Math.abs(job.otherLength / job.length - 1) > 0.1 ? 1 : 3; // probably not this film at all
      for (let step = 1; step <= steps; step++) {
        const to = Math.min(job.otherLength, from + step * CLIP_S);
        try {
          for (const track of order) {
            if (!job.readers.has(track)) job.readers.set(track, new AudioReader(job.server, job.url, track, signal));
            job.waiting = true;
            const clip = await job.readers.get(track).read(from, to).finally(() => { job.waiting = false; });
            const filmFrom = Math.max(0, center - SEARCH_S);
            const film = await search.film.read(filmFrom, Math.min(job.length, center + (to - from) + SEARCH_S));
            const found = await compare(film, filmFrom, clip, from);
            if (found) {
              job.matched = track;
              return found;
            }
          }
        } catch (e) {
          if (signal.aborted) throw e;
          warn('comparing failed', e);
          return null;
        }
      }
      return null;
    },

    /** Shows the download speed while matching. Ends when too little has arrived for 20 seconds, or no audio for 40:
     *  a file without an index is downloaded from its beginning, however fast. */
    async watchSpeed(job, matching) {
      let over = false;
      matching.catch(() => {}).then(() => { over = true; });
      const need = job.infoHash && job.size ? job.size / job.otherLength : 0;
      let fine = Date.now();
      let arrived = Date.now();
      let got = 0;
      while (!over && need && !job.abort.signal.aborted) {
        await sleep(2000);
        const stats = await request(job.url + '/stats.json', { signal: job.abort.signal }).catch(() => null);
        if (over || !stats) continue;
        const speed = stats.downloadSpeed || 0;
        if (!job.waiting || stats.streamProgress >= 0.99 || speed >= need / 2) fine = Date.now();
        job.speed = Math.max(job.speed || 0, speed);
        this.sawSpeed(speed);
        if (job.waiting) job.say('Matching the audio to the film… Downloading at ' + Math.round(speed / 1024) + ' KB/s, playing needs ' + Math.round(need / 1024) + ' KB/s.');
        const now = [...job.readers.values()].reduce((sum, reader) => sum + reader.got, 0);
        if (now !== got || !job.waiting) arrived = Date.now();
        got = now;
        if (Date.now() - fine > 20000 || Date.now() - arrived > 40000) return;
      }
      await new Promise(() => {});
    },

    /** Whether the release arrives faster than it plays. */
    async fastEnough(job, seconds) {
      if (!job.infoHash || !job.size) return true;
      const need = job.size / job.otherLength;
      for (let i = 0; i < 3; i++) {
        const stats = await request(job.url + '/stats.json', { signal: job.abort.signal }).catch(() => null);
        if (!stats || stats.streamProgress >= 0.99 || stats.downloadSpeed >= need) return true;
        job.speed = Math.max(job.speed || 0, stats.downloadSpeed || 0);
        await sleep(1000);
      }
      // Speed drops when the server has enough for now; in that case reading was quick.
      return seconds < CLIP_S / 2 || job.speed >= need;
    },

    /** Reloads the film at the same spot, together with the added audio. */
    async play(job, now) {
      this.busy = true;
      try {
        await mpv.know('track-list', 'sid', 'aid', 'path');
        const before = { aid: mpv.props.aid, sid: mpv.props.sid, subs: mpv.tracks('sub') };
        // Already joined: an update replaced this plugin while added audio was on.
        if (!job.original) job.original = job.search.original = /^edl:/.test(mpv.props.path) ? 1 : before.aid;
        const label = job.tracks.length === 1 && job.tracks[0] === UNKNOWN ? { lang: job.code, title: job.release.name || 'Added audio' } : null;
        mpv.load(joinedAddress(job.filmUrl, job.length, job.url, job.otherLength, job.map || { ratio: 1, offset: 0 }, label), now.time);
        const ready = () => mpv.tracks('audio').length > job.tracks.length;
        for (let i = 0; i < 450 && !ready(); i++) {
          if (this.job !== job || job.key !== location.hash) return;
          if (mpv.failed) break;
          await sleep(100);
        }
        if (!ready()) {
          mpv.load(job.filmUrl, now.time);
          if (job.original > 0) mpv.set('aid', String(job.original));
          throw problem('This release couldn’t be played along with your film, so the film was put back as it was.');
        }
        // The film's own tracks come first.
        const audio = mpv.tracks('audio');
        job.aid = audio[audio.length - job.tracks.length + job.track].id;
        mpv.set('aid', String(job.aid));
        this.restoreSubtitles(before);
        job.playing = true;
        job.nextAt = now.time + (job.map ? RECHECK_S : 60);
        job.playingSince = Date.now();
      } finally {
        this.busy = false;
      }
    },

    /** A reload drops subtitle files that were added to mpv, and the chosen subtitle track. */
    restoreSubtitles({ sid, subs }) {
      const chosen = subs.find((t) => t.id === sid);
      for (const t of subs) if (t.external && t['external-filename']) mpv.send('mpv-command', ['sub-add', t['external-filename'], 'auto', t.title || '', t.lang || '']);
      if (chosen && !chosen.external) mpv.set('sid', String(sid));
      else mpv.set('sid', 'no');
      if (chosen && chosen.external) {
        setTimeout(() => {
          const again = mpv.tracks('sub').find((t) => t['external-filename'] === chosen['external-filename']);
          if (again) mpv.set('sid', String(again.id));
        }, 1500);
      }
    },

    /** Back to the film's own audio only. */
    async restore() {
      const job = this.job;
      if (!job || !job.playing || this.busy) return;
      const now = playback();
      const before = { sid: mpv.props.sid, subs: mpv.tracks('sub') };
      this.stop();
      if (!now || job.key !== location.hash) return;
      this.busy = true;
      try {
        mpv.load(job.filmUrl, now.time);
        for (let i = 0; i < 200 && !mpv.tracks('audio').length && !mpv.failed; i++) await sleep(100);
        if (job.original > 0) mpv.set('aid', String(job.original));
        this.restoreSubtitles(before);
      } finally {
        this.busy = false;
      }
    },

    /** Moves the added audio by hand; automatic corrections stop, so they don't undo it. */
    nudge(seconds) {
      const job = this.job;
      if (!job || !job.playing) return;
      job.manual = true;
      job.delay = Math.round((job.delay + seconds) * 10) / 10;
      mpv.set('audio-delay', job.delay);
      job.say(job.delay ? 'Audio moved ' + Math.abs(job.delay).toFixed(1) + ' s ' + (job.delay < 0 ? 'earlier.' : 'later.') : 'Audio is back at its matched timing.');
    },

    /** The user picked another track in Stremio's audio menu: a shift made for the added one is wrong for it. */
    trackChanged(aid) {
      const job = this.job;
      if (!job || !job.playing || this.busy || !job.delay) return;
      mpv.set('audio-delay', aid === job.aid ? job.delay : 0);
    },

    /** Called twice a second: checks the timing again while the film plays, or after a jump. */
    tick() {
      const { job, search } = this;
      if (search && (search.key !== location.hash || !findPlayer())) return this.stop();
      if (!job || !job.playing || job.checking || job.manual || this.busy || mpv.props.aid !== job.aid) return;
      const now = playback();
      if (!now || !(now.time > job.nextAt || now.time < job.nextAt - 2 * RECHECK_S)) return;
      job.checking = true;
      job.nextAt = now.time + (job.map ? RECHECK_S : 60);
      this.recheck(job, Math.max(0, now.time - CLIP_S)).catch((e) => warn('timing check failed', e)).then(() => { job.checking = false; });
    },

    async recheck(job, time) {
      const found = await this.match(job, time);
      const now = playback();
      if (!found || !now || this.job !== job || job.key !== location.hash || job.manual || mpv.props.aid !== job.aid) return;
      const at = (m) => (time - m.offset) / m.ratio;
      if (job.map && Math.abs(at(found) - at(job.map)) < 0.08) return;
      job.map = found;
      await this.play(job, now);
      if (this.job === job) toast('The added audio was moved to match the film.');
    },
  };

  // ---------------------------------------------------------------------------
  // Audio files from the PC. A page never learns where a chosen file is, so the
  // watcher (launcher/Start-StremioSkipIntro.ps1) looks it up and calls resolve().
  // ---------------------------------------------------------------------------

  const FILE_TYPES = '.mka,.mkv,.mp4,.m4a,.aac,.ac3,.eac3,.dts,.flac,.mp3,.ogg,.opus,.wav';
  const picked = {
    file: null,
    done: null,
    locate(file) {
      return new Promise((resolve, reject) => {
        const timer = setTimeout(() => this.finish(null), 15000);
        this.file = file;
        this.done = (path) => {
          clearTimeout(timer);
          this.file = this.done = null;
          if (path) resolve(path);
          else reject(problem('The file couldn’t be opened. Run the installer again to update the helper, then retry.'));
        };
      });
    },
    finish(path) { if (this.done) this.done(path); },
  };

  // ---------------------------------------------------------------------------
  // Panel
  // ---------------------------------------------------------------------------

  const CSS = `
    #saud-panel { position: absolute; right: 2rem; bottom: 8.5rem; z-index: 20; width: 460px; max-width: calc(100% - 2rem); max-height: calc(100% - 14rem);
      display: flex; flex-direction: column; gap: 14px; padding: 18px; box-sizing: border-box; border-radius: 12px; color: #fff; cursor: default;
      background: var(--modal-background-color, #0f0d20); box-shadow: 0 8px 32px rgba(0,0,0,.5); font-size: 14px; line-height: 1.4; }
    #saud-panel * { box-sizing: border-box; font-family: inherit; }
    #saud-panel > * { flex: none; overflow: visible; }
    #saud-panel [hidden] { display: none !important; }
    #saud-panel h2 { margin: 0; font-size: 16px; font-weight: 600; }
    #saud-panel button { font-size: 14px; color: #fff; border: 0; border-radius: 8px; background-color: rgba(255,255,255,.1); cursor: pointer; }
    #saud-panel button:hover { background-color: rgba(255,255,255,.18); }
    #saud-panel :focus-visible { outline: 2px solid #fff; outline-offset: -2px; }
    #saud-panel .saud-file { padding: 11px; font-weight: 600; background: var(--primary-accent-color, #7b5bf5); }
    #saud-panel .saud-file:hover { background: var(--primary-accent-color, #7b5bf5); filter: brightness(1.12); }
    #saud-panel .saud-hint { margin-top: -8px; font-size: 12px; opacity: .65; }
    #saud-panel .saud-languages { flex: 0 1 auto; min-height: 0; overflow-y: auto; display: grid; grid-template-columns: 1fr 1fr; gap: 6px; }
    #saud-panel .saud-languages button { display: flex; justify-content: space-between; align-items: center; gap: 8px; text-align: left; padding: 10px 12px; }
    #saud-panel .saud-languages button[aria-pressed=true] { background: rgba(255,255,255,.26); font-weight: 600; }
    #saud-panel .saud-count { flex: none; font-size: 12px; font-weight: 400; opacity: .65; }
    #saud-panel .saud-on { display: flex; flex-wrap: wrap; gap: 8px; }
    #saud-panel .saud-on button { padding: 7px 12px; }
    #saud-panel .saud-status:empty { display: none; }
    #saud-panel .saud-status.saud-error { color: #ff9c9c; }
    #saud-toast { position: absolute; left: 50%; bottom: 10rem; z-index: 21; transform: translateX(-50%); max-width: 80%; padding: 10px 16px; border-radius: 8px;
      color: #fff; background: rgba(15,13,32,.95); font-size: 14px; pointer-events: none; }`;

  const ICON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
    '<path d="M11 5 6.5 9H3v6h3.5L11 19z"/><path d="M14.5 9.5a4 4 0 0 1 0 5M19 3v6M16 6h6M18.5 13a8 8 0 0 1-1.8 5"/></svg>';

  function h(tag, props, ...children) {
    const el = Object.assign(document.createElement(tag), props);
    el.append(...children);
    return el;
  }

  function toast(text) {
    const host = findPlayer();
    if (!host) return;
    const old = document.getElementById('saud-toast');
    if (old) old.remove();
    const el = h('div', { id: 'saud-toast', textContent: text });
    el.setAttribute('role', 'status');
    host.appendChild(el);
    setTimeout(() => el.remove(), 4000);
  }

  const panel = {
    el: null,
    key: null, // the video the panel was opened for
    request: 0,
    releases: [],
    groups: [],
    limit: Infinity, // bytes per second the connection has to spare
    active: null, // the picked language
    message: ['', false],

    toggle() {
      if (this.el) this.close();
      else this.open();
    },

    open() {
      const host = findPlayer();
      if (!host) return;
      const same = this.key === location.hash;
      if (!same) {
        this.active = null;
        this.releases = [];
        this.groups = [];
        this.multi = [];
        this.message = ['', false];
      }
      this.key = location.hash;

      this.input = h('input', { type: 'file', accept: FILE_TYPES, hidden: true });
      this.input.addEventListener('change', () => {
        const file = this.input.files[0];
        this.input.value = '';
        if (file) this.addFile(file);
      });
      const fileButton = h('button', { type: 'button', className: 'saud-file', textContent: 'Open file from PC…' });
      fileButton.addEventListener('click', () => this.input.click());

      const action = (label, fn) => {
        const b = h('button', { type: 'button', textContent: label });
        b.addEventListener('click', fn);
        return b;
      };
      this.on = h('div', { className: 'saud-on', hidden: true },
        action('0.1 s earlier', () => player.nudge(-0.1)),
        action('0.1 s later', () => player.nudge(0.1)),
        action('Back to original audio', async () => {
          this.active = null;
          this.render();
          await player.restore();
          this.say('Your film’s own audio is back.');
        }),
        this.another = action('Try another release', () => this.run(player.untried(), this.active, player.current())));
      this.cancel = h('div', { className: 'saud-on', hidden: true }, action('Cancel', () => {
        if (player.busy) return;
        player.stop();
        this.active = null;
        this.render();
        this.say('Cancelled. Your film is unchanged.');
      }));
      this.languages = h('div', { className: 'saud-languages' });
      this.languages.setAttribute('role', 'group');
      this.languages.setAttribute('aria-label', 'Languages');
      this.languages.hidden = true;
      this.hidden = h('div', { className: 'saud-hint', hidden: true });
      this.status = h('div', { className: 'saud-status' });
      this.status.setAttribute('role', 'status');

      this.el = h('div', { id: 'saud-panel' },
        h('h2', { textContent: 'Add audio' }),
        h('div', { className: 'saud-hint', textContent: 'Pick a language. A second copy of the film downloads as you watch, only for its audio.' }),
        this.languages, this.hidden, this.status, this.cancel, this.on, fileButton, this.input);
      this.el.setAttribute('role', 'dialog');
      this.el.setAttribute('aria-label', 'Add audio');
      // Clicks and scrolling here must not pause, seek or change the volume.
      for (const ev of ['click', 'dblclick', 'mousedown', 'mouseup', 'pointerdown', 'pointerup', 'touchstart', 'touchend', 'wheel', 'contextmenu']) {
        this.el.addEventListener(ev, (e) => e.stopPropagation());
      }
      host.appendChild(this.el);
      // A search cut short by closing the panel starts again, unless a release from it is in use.
      if (this.releases.length && (this.searched || player.search)) {
        this.render();
        this.say(...this.message);
      } else this.search();
    },

    close() {
      this.request++;
      if (this.el) this.el.remove();
      this.el = null;
    },

    say(text, isError) {
      this.message = [text, !!isError];
      if (!this.el) {
        if (text && !/…/.test(text)) toast(text);
        return;
      }
      this.status.textContent = text;
      this.status.classList.toggle('saud-error', !!isError);
      this.on.hidden = !player.active();
      this.another.hidden = !player.untried().length;
      this.cancel.hidden = !player.searching();
    },

    async search() {
      const req = ++this.request;
      const stale = () => req !== this.request;
      this.searched = false;
      this.releases = [];
      this.say('Looking for other releases…');
      try {
        const video = await currentVideo();
        const preferred = languageCode((await settings()).audioLanguage);
        const addresses = video ? await streamAddresses(video) : [];
        if (stale()) return;
        if (!addresses.length) return this.say('None of your stream addons know this video. You can still open a file.');
        const own = video.infoHash && video.infoHash + ':' + (video.fileIdx == null ? '' : video.fileIdx);
        this.source = sourceOf(video.filename);
        this.limit = await player.spare();
        if (stale()) return;
        const seconds = (playback() || { duration: 7200 }).duration;
        const seen = new Set([own, video.url]);
        let failed = 0;
        await Promise.all(addresses.map(async (url) => {
          let streams = [];
          try {
            streams = (await request(url)).streams || [];
          } catch (e) {
            failed++;
            warn('addon failed', new URL(url).host, e);
          }
          if (stale()) return;
          for (const s of streams) {
            const r = parseRelease(s, video.title);
            if (!r || seen.has(r.key)) continue;
            seen.add(r.key);
            this.releases.push(r);
          }
          // Show what there is; slower addons are added when they answer.
          this.groups = groupReleases(this.releases, preferred, this.source).filter((g) => g.code !== UNKNOWN)
            .map((g) => ({ ...g, light: lightReleases(g.releases, seconds, this.limit) }));
          this.multi = lightReleases((groupReleases(this.releases.filter((r) => r.several).map((r) => ({ ...r, languages: [] })), null, this.source)[0] || { releases: [] }).releases, seconds, this.limit).slice(0, 4);
          this.render();
        }));
        if (stale()) return;
        this.searched = true;
        if (!this.releases.length) this.say(failed ? 'Your stream addons couldn’t be reached. Check your connection and open this panel again.' : 'No other releases found for this video.', !!failed);
        else this.say(this.groups.some((g) => g.light.length) ? '' : 'None of the other releases found say they have audio in another language and are small enough for your internet.');
      } catch (e) {
        warn('search failed', e);
        if (!stale()) this.say('Something went wrong while searching. Open this panel again to retry.', true);
      }
    },

    render() {
      if (!this.el) return;
      const usable = this.groups.filter((g) => g.light.length);
      const large = this.groups.filter((g) => !g.light.length);
      const focused = this.languages.contains(document.activeElement) && document.activeElement.dataset.code;
      this.languages.hidden = !usable.length;
      this.languages.textContent = '';
      for (const g of usable) {
        const count = g.light.every((r) => guessed(r, g.code)) ? 'not sure' : g.light.length === 1 ? '1 release' : g.light.length + ' releases';
        const b = h('button', { type: 'button' }, languageName(g.code), h('span', { className: 'saud-count', textContent: count }));
        b.dataset.code = g.code;
        if (count === 'not sure') b.title = 'These releases may only have English subtitles.';
        b.setAttribute('aria-pressed', String(g.code === this.active));
        // "Multi" releases rarely say which languages they have, so they are tried last.
        b.addEventListener('click', () => this.run(lightReleases([...g.light, ...this.multi], 1, Infinity), g.code));
        this.languages.appendChild(b);
        if (g.code === focused) b.focus();
      }
      this.hidden.hidden = !large.length;
      this.hidden.textContent = 'Only in files too large for your internet: ' + large.map((g) => languageName(g.code)).join(', ') + '.';
    },

    /** One click: the first release that works is used. */
    async run(releases, code, previous = null) {
      if (player.busy || !releases.length) return;
      this.active = code;
      this.render();
      const key = this.key;
      const token = this.token = {};
      await player.use(releases, code, (text, isError) => {
        if (key !== location.hash || this.token !== token) return;
        if (isError) this.active = null;
        this.say(text, isError);
        if (isError) this.render();
      }, this.limit, previous);
    },

    async addFile(file) {
      this.active = null;
      this.render();
      this.say('Opening the file…');
      try {
        const path = await picked.locate(file);
        if (this.key === location.hash) await this.run([{ key: path, name: file.name, path }], UNKNOWN);
      } catch (e) {
        this.say(e.message, true);
      }
    },
  };

  // ---------------------------------------------------------------------------
  // Player button and page events
  // ---------------------------------------------------------------------------

  function ensureButton() {
    const bar = document.querySelector('[class*="control-bar-buttons-menu-container"]');
    if (!bar || bar.querySelector('#saud-button') || !mpv.available()) return;
    const sibling = bar.querySelector('[class*="control-bar-button-"]');
    const button = h('div', { id: 'saud-button', title: 'Add audio', tabIndex: -1, innerHTML: ICON });
    button.setAttribute('role', 'button');
    button.setAttribute('aria-label', 'Add audio');
    if (sibling) {
      button.className = sibling.className.split(/\s+/).filter((c) => c !== 'disabled' && !/^inline-button/.test(c)).join(' ');
      const icon = sibling.querySelector('svg');
      if (icon) button.firstChild.setAttribute('class', icon.getAttribute('class') || '');
    }
    button.addEventListener('click', () => panel.toggle());
    bar.prepend(button);
  }

  const insidePanel = (target) => !!(panel.el && target instanceof Node && panel.el.contains(target));

  const listeners = [
    // Keys pressed in the panel are not player shortcuts. The browser still handles them.
    ['keydown', (e) => {
      if (!panel.el) return;
      if (e.key === 'Escape') {
        e.preventDefault();
        e.stopImmediatePropagation();
        panel.close();
      } else if (insidePanel(e.target)) e.stopImmediatePropagation();
    }],
    ['keyup', (e) => { if (insidePanel(e.target)) e.stopImmediatePropagation(); }],
    ['mousedown', (e) => {
      if (panel.el && !insidePanel(e.target) && !(e.target.closest && e.target.closest('#saud-button'))) panel.close();
    }],
  ];
  for (const [type, fn] of listeners) window.addEventListener(type, fn, true);
  if (mpv.available()) window.chrome.webview.addEventListener('message', mpv.listen);

  document.head.appendChild(h('style', { id: 'saud-style', textContent: CSS }));

  const timer = setInterval(() => {
    ensureButton();
    player.tick();
    if (panel.el && (!panel.el.isConnected || panel.key !== location.hash)) panel.close();
  }, 500);
  ensureButton();

  /** Removes everything, so a newer version can be loaded (or the plugin turned off) without a page reload. */
  function destroy() {
    clearInterval(timer);
    // Audio that is playing keeps playing: only the panel and the timing checks go away.
    if (player.active()) player.job = player.search = null;
    else player.stop();
    stopComparing();
    for (const [type, fn] of listeners) window.removeEventListener(type, fn, true);
    if (mpv.available()) window.chrome.webview.removeEventListener('message', mpv.listen);
    panel.close();
    for (const id of ['saud-button', 'saud-toast', 'saud-style']) {
      const el = document.getElementById(id);
      if (el) el.remove();
    }
    delete window.__stremioAudioLoaded;
    delete window.StremioAudio;
  }

  window.StremioAudio = { version: VERSION, destroy, player, panel, picked, mpv };
})();
