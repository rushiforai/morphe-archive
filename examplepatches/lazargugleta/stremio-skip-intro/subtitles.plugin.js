/**
 * @name Subtitles
 * @description Adds an "Add subtitles" button to Stremio's player: open a subtitle file from your PC, or search OpenSubtitles. Fixes the timing by listening to the video's audio.
 * @version 0.3.1
 * @author stremio-skip-intro
 * @updateUrl https://raw.githubusercontent.com/lazargugleta/stremio-skip-intro/main/subtitles.plugin.js
 */
/* jshint esversion: 11, browser: true, devel: true */

(function () {
  'use strict';

  const VERSION = '0.3.1';
  const OPENSUBTITLES = 'https://opensubtitles-v3.strem.io/subtitles';
  const KITSU_META = 'https://anime-kitsu.strem.fun/meta/series';
  const FILE_PATTERN = /\.(srt|vtt|ass|ssa)$/i;
  const MAX_FILE_BYTES = 20 * 1024 * 1024;

  // ---------------------------------------------------------------------------
  // Reading subtitle files. Stremio only recognises a dropped file when it
  // starts with "1<newline>" (srt) or "WEBVTT", so everything is rewritten to
  // that shape, as UTF-8.
  // ---------------------------------------------------------------------------

  // Same table as Stremio's, for files that are not UTF-8.
  const LEGACY_ENCODINGS = {
    'windows-1250': ['cze', 'ces', 'pol', 'slo', 'slk', 'hun', 'rum', 'ron', 'hrv', 'slv', 'bos', 'alb', 'sqi'],
    'windows-1251': ['rus', 'ukr', 'bul', 'srp', 'scc', 'mac', 'mkd', 'bel'],
    'windows-1253': ['gre', 'ell'],
    'windows-1254': ['tur'],
    'windows-1255': ['heb'],
    'windows-1256': ['ara', 'per', 'fas', 'urd'],
    'windows-1257': ['est', 'lav', 'lit'],
    'windows-1258': ['vie'],
    'windows-874': ['tha'],
    gb18030: ['chi', 'zho', 'zht', 'zhe'],
    shift_jis: ['jpn'],
    'euc-kr': ['kor'],
  };

  function decodeText(bytes, lang) {
    if (bytes[0] === 0xff && bytes[1] === 0xfe) return new TextDecoder('utf-16le').decode(bytes);
    if (bytes[0] === 0xfe && bytes[1] === 0xff) return new TextDecoder('utf-16be').decode(bytes);
    try {
      return new TextDecoder('utf-8', { fatal: true }).decode(bytes);
    } catch (_) {
      const found = Object.entries(LEGACY_ENCODINGS).find(([, langs]) => langs.includes(lang));
      return new TextDecoder(found ? found[0] : 'windows-1252').decode(bytes);
    }
  }

  const STAMP = '((?:\\d+:)?\\d{1,2}:\\d{1,2}(?:[.,]\\d{1,3})?)';
  const TIMING = new RegExp('^\\s*' + STAMP + '\\s*--?>\\s*' + STAMP);

  function srtTime(stamp) {
    const [clock, ms] = stamp.split(/[.,]/);
    const parts = clock.split(':');
    while (parts.length < 3) parts.unshift('0');
    return parts.map((p) => p.padStart(2, '0')).join(':') + ',' + (ms || '').padEnd(3, '0');
  }

  /** Rebuilds an srt from its timing lines: clean numbering, timestamps and spacing. */
  function cleanSrt(text) {
    const lines = text.split('\n');
    const starts = [];
    lines.forEach((line, i) => { if (TIMING.test(line)) starts.push(i); });
    const cues = [];
    starts.forEach((at, i) => {
      let end = i + 1 < starts.length ? starts[i + 1] : lines.length;
      // Keep a number if it is the only line between two timestamps.
      if (end < lines.length && end > at + 2 && /^\s*\d+\s*$/.test(lines[end - 1])) end--;
      const body = lines.slice(at + 1, end).map((l) => l.trim()).filter(Boolean);
      const m = lines[at].match(TIMING);
      if (body.length) cues.push(srtTime(m[1]) + ' --> ' + srtTime(m[2]) + '\n' + body.join('\n') + '\n');
    });
    return cues.map((c, i) => i + 1 + '\n' + c).join('\n');
  }

  /** Returns a file Stremio accepts. The content decides the format, not the extension. */
  function prepareSubtitle(name, bytes, lang) {
    const text = decodeText(bytes, lang).replace(/^\uFEFF/, '').replace(/\r\n?/g, '\n');
    const base = String(name || 'subtitles').replace(FILE_PATTERN, '');
    if (/^\s*\[(?:Script Info|V4\+? Styles|Events)\]/im.test(text) && /^\s*Dialogue\s*:/im.test(text)) {
      // ASS parsers skip the extra first line; it makes Stremio accept the file.
      return { name: base + (/\.ssa$/i.test(name) ? '.ssa' : '.ass'), type: 'application/x-subrip', text: '1\n' + text };
    }
    if (/^\s*WEBVTT/.test(text) && text.includes('-->')) {
      return { name: base + '.vtt', type: 'text/vtt', text: text.trimStart() };
    }
    const srt = cleanSrt(text);
    if (!srt) throw new Error('This file has no readable subtitles in it.');
    return { name: base + '.srt', type: 'application/x-subrip', text: srt };
  }

  // ---------------------------------------------------------------------------
  // Online search
  // ---------------------------------------------------------------------------

  const SOURCES = [
    ['web', /\bweb(?:[ .-]?(?:dl|rip))?\b/i],
    ['bluray', /\b(?:blu-?ray|b[dr]-?rip|bd-?remux|remux|bd)\b/i],
    ['hdtv', /\b(?:hdtv|pdtv)\b/i],
    ['dvd', /\bdvd(?:rip|scr)?\b/i],
    ['cam', /\b(?:cam|hdcam|telesync|hdts|ts)\b/i],
  ];

  function describeRelease(raw) {
    const name = String(raw || '').replace(/\.(?:srt|vtt|ass|ssa|sub|mkv|mp4|avi|m4v|ts|webm)$/i, '').replace(/_/g, ' ');
    const source = SOURCES.find(([, re]) => re.test(name));
    const group = name.match(/^\[([^\]]+)\]/) || name.match(/-\s?\[?([A-Za-z0-9]+(?:\.[A-Za-z]{2,3})?)\]?$/);
    const resolution = name.match(/\b(2160|1080|720|576|480)[pi]\b/i);
    return {
      source: source ? source[0] : null,
      group: group ? group[1].toLowerCase() : null,
      resolution: resolution ? resolution[1] : null,
    };
  }

  const releaseName = (sub) => String(sub.subtitleFileName || sub.movieReleaseName || 'Subtitle ' + (sub.id || ''));

  /** Best first: [{ sub, name, good, forced, sdh }]. The source (WEB, BluRay...) decides sync, so it weighs most. */
  function rankSubtitles(list, videoName) {
    const video = describeRelease(videoName);
    return list
      .map((sub, i) => {
        const name = releaseName(sub);
        const bare = name.replace(FILE_PATTERN, '');
        const r = describeRelease(name);
        if (!r.source) r.source = describeRelease(sub.movieReleaseName).source;
        const same = (k) => video[k] !== null && video[k] === r[k];
        const forced = /forced$|\bforced\b/i.test(bare);
        const sdh = /[ .([_-](?:sdh|hi|cc)[\])]?$/i.test(bare);
        const good = !forced && (same('source') || (same('group') && !(video.source && r.source)));
        const score = (same('source') ? 5 : 0) + (same('group') ? 3 : 0) + (same('resolution') ? 1 : 0) - (sdh ? 0.5 : 0) - (forced ? 20 : 0);
        return { sub, name, good, forced, sdh, score, i };
      })
      .sort((a, b) => b.score - a.score || a.i - b.i);
  }

  /** [{ code, subs }]: the chosen language first, the rest by name. */
  function groupByLanguage(subs, chosen, nameOf) {
    const groups = new Map();
    for (const s of subs) {
      if (!groups.has(s.lang)) groups.set(s.lang, []);
      groups.get(s.lang).push(s);
    }
    return [...groups].map(([code, list]) => ({ code, subs: list }))
      .sort((a, b) => (b.code === chosen) - (a.code === chosen) || nameOf(a.code).localeCompare(nameOf(b.code)));
  }

  /** OpenSubtitles only knows IMDb ids. Returns "tt...", "tt...:season:episode" or null. */
  async function toImdbId(videoId, fetchJson) {
    if (/^tt\d+/.test(videoId)) return videoId;
    const kitsu = String(videoId).match(/^kitsu:\d+/);
    if (!kitsu) return null;
    const { meta } = await fetchJson(KITSU_META + '/' + kitsu[0] + '.json');
    if (!meta) return null;
    if (videoId === kitsu[0] || meta.type === 'movie') return meta.imdb_id || null;
    const v = (meta.videos || []).find((x) => x.id === videoId);
    const imdb = v && (v.imdb_id || meta.imdb_id);
    return imdb && v.imdbSeason && v.imdbEpisode ? [imdb, v.imdbSeason, v.imdbEpisode].join(':') : null;
  }

  // ---------------------------------------------------------------------------
  // Timing: line the subtitle's on/off pattern up with the speech in the audio
  // ---------------------------------------------------------------------------

  const AUDIO_RATE = 16000;
  const FPS = 50; // one loudness value per 20 ms
  const MAX_SHIFT_S = 60;
  const LINE_LEAD_S = 0.08; // well-timed subtitles appear this long before the speech is measurable
  const RATIOS = [1, 25 / 23.976, 23.976 / 25, 25 / 24, 24 / 25, 24 / 23.976, 23.976 / 24];
  const CUE_TIMES = /((?:\d+:)?\d{1,2}:\d{1,2}[.,]\d{1,3})(\s*-->\s*)((?:\d+:)?\d{1,2}:\d{1,2}[.,]\d{1,3})/;
  const ASS_TIMES = /^(\s*(?:Dialogue|Comment)\s*:\s*[^,]*,\s*)(\d+:\d{1,2}:\d{1,2}[.,]\d+)(\s*,\s*)(\d+:\d{1,2}:\d{1,2}[.,]\d+)/i;

  const toSeconds = (stamp) => stamp.replace(',', '.').split(':').reduce((sum, part) => sum * 60 + Number(part), 0);
  function toStamp(seconds, separator, digits) {
    const unit = 10 ** digits;
    const total = Math.round(Math.max(0, seconds) * unit);
    const s = Math.floor(total / unit);
    const pad = (n, w) => String(n).padStart(w, '0');
    return pad(Math.floor(s / 3600), digits === 2 ? 1 : 2) + ':' + pad(Math.floor(s / 60) % 60, 2) + ':' + pad(s % 60, 2) + separator + pad(total % unit, digits);
  }

  /** Spoken lines as [start, end] in seconds. Sound descriptions, songs and long signs say nothing about speech. */
  function parseCues(sub) {
    const cues = [];
    const add = (a, b, text) => {
      const clean = text.replace(/<[^>]*>|\{[^}]*\}/g, '').trim();
      const start = toSeconds(a);
      const end = toSeconds(b);
      if (clean && end > start && end - start < 12 && !/^[[(♪♫#]/.test(clean)) cues.push([start, end]);
    };
    const lines = sub.text.split('\n');
    lines.forEach((line, i) => {
      const m = line.match(CUE_TIMES);
      const ass = !m && line.match(ASS_TIMES);
      if (m) add(m[1], m[3], lines[i + 1] || '');
      else if (ass && /^\s*Dialogue/i.test(line)) add(ass[2], ass[4], line.slice(ass[0].length).split(',').slice(-1)[0]);
    });
    return cues.sort((x, y) => x[0] - y[0]);
  }

  function filter(x, highPass, freq) {
    const w = (2 * Math.PI * freq) / AUDIO_RATE;
    const c = Math.cos(w);
    const a = Math.sin(w) / Math.SQRT2;
    const b1 = highPass ? -(1 + c) : 1 - c;
    const b0 = Math.abs(b1) / 2;
    const y = new Float32Array(x.length);
    let x1 = 0, x2 = 0, y1 = 0, y2 = 0;
    for (let i = 0; i < x.length; i++) {
      const v = (b0 * x[i] + b1 * x1 + b0 * x2 + 2 * c * y1 - (1 - a) * y2) / (1 + a);
      x2 = x1; x1 = x[i]; y2 = y1; y1 = v;
      y[i] = v;
    }
    return y;
  }

  /** Loudness (dB) of the speech band, FPS values per second, from 16 kHz mono samples. */
  function speechLevels(samples) {
    const band = filter(filter(samples, true, 300), false, 3000);
    const hop = AUDIO_RATE / FPS;
    const levels = new Float32Array(Math.floor(samples.length / hop));
    for (let i = 0; i < levels.length; i++) {
      let sum = 1e-9;
      for (let j = i * hop; j < (i + 1) * hop; j++) sum += band[j] * band[j];
      levels[i] = Math.max(-70, 10 * Math.log10(sum / hop));
    }
    return levels;
  }

  /** Loud or quiet compared with the 30 seconds around it, as -1..1. Returns running totals. */
  function speechTotals(levels) {
    const n = levels.length;
    const sum = new Float64Array(n + 1);
    const squares = new Float64Array(n + 1);
    for (let i = 0; i < n; i++) {
      sum[i + 1] = sum[i] + levels[i];
      squares[i + 1] = squares[i] + levels[i] * levels[i];
    }
    const totals = new Float64Array(n + 1);
    for (let i = 0; i < n; i++) {
      const a = Math.max(0, i - 15 * FPS);
      const b = Math.min(n, i + 15 * FPS);
      const mean = (sum[b] - sum[a]) / (b - a);
      const deviation = Math.sqrt(Math.max(1, (squares[b] - squares[a]) / (b - a) - mean * mean));
      totals[i + 1] = totals[i] + Math.tanh((levels[i] - mean) / deviation);
    }
    return totals;
  }

  /**
   * Where the subtitle belongs: { ratio, offset } with video = subtitle * ratio + offset, or null when unsure.
   * `levels` starts at `from` seconds of the video. The limits come from real films: right matches score
   * 12-35 and stand well above the runner-up; subtitles of another film stay below both.
   */
  function matchTiming(levels, from, cues) {
    const n = levels.length;
    const totals = speechTotals(levels);
    const mean = totals[n] / n;
    let best = null;
    for (const ratio of RATIOS) {
      const near = cues.filter(([a, b]) => b * ratio > from - MAX_SHIFT_S && a * ratio < from + n / FPS + MAX_SHIFT_S);
      const scores = [];
      for (let k = -MAX_SHIFT_S * FPS; k <= MAX_SHIFT_S * FPS; k++) {
        let score = 0, covered = 0, lines = 0;
        for (const [a, b] of near) {
          const i = Math.max(0, Math.round((a * ratio - from) * FPS) + k);
          const j = Math.min(n, Math.round((b * ratio - from) * FPS) + k);
          if (j <= i) continue;
          score += totals[j] - totals[i] - mean * (j - i);
          covered += j - i;
          lines++;
        }
        scores.push(lines >= 12 && covered < n ? score / Math.sqrt(covered * (1 - covered / n) + 1) : 0);
      }
      let top = 0;
      scores.forEach((s, i) => { if (s > scores[top]) top = i; });
      const rival = scores.reduce((max, s, i) => (Math.abs(i - top) > 1.5 * FPS && s > max ? s : max), 0);
      const sure = scores[top] >= 14 && scores[top] >= rival * 1.5;
      // Plain shifts are by far the most common: another speed has to be clearly better.
      if (sure && (!best || scores[top] > best.score * (best.ratio === 1 ? 1.15 : 1))) {
        best = { ratio, offset: top / FPS - MAX_SHIFT_S, score: scores[top] };
      }
    }
    return best && { ratio: best.ratio, offset: alignStarts(totals, from, cues, best) };
  }

  /**
   * Fine adjustment. Many files keep lines on screen after the speech ends, which pulls the overall
   * match early, so this looks only at where speech begins: quiet before a line, loud after it.
   */
  function alignStarts(totals, from, cues, { ratio, offset }) {
    const n = totals.length - 1;
    const span = Math.round(0.3 * FPS);
    let best = { score: -Infinity, offset };
    for (let k = Math.round(-0.6 * FPS); k <= 0.8 * FPS; k++) {
      let score = 0;
      for (const [start] of cues) {
        const i = Math.round((start * ratio + offset - from) * FPS) + k;
        if (i >= span && i + span <= n) score += totals[i + span] - 2 * totals[i] + totals[i - span];
      }
      if (score > best.score) best = { score, offset: offset + k / FPS };
    }
    return best.offset - LINE_LEAD_S;
  }

  /** Combines checks made at different moments ([{ video, sub }], oldest first) into one { ratio, offset }. */
  function fitTiming(checks, ratio) {
    const last = checks[checks.length - 1];
    const error = (r) => Math.max(...checks.map((c) => Math.abs(last.video - c.video - r * (last.sub - c.sub))));
    let best = ratio;
    for (const r of RATIOS) if (error(r) < error(best) - 0.1) best = r;
    if (error(best) > 0.35) best = ratio; // a jump (different cut), not a different speed
    return { ratio: best, offset: last.video - best * last.sub };
  }

  function retime(sub, { ratio, offset }) {
    const move = (stamp) => toSeconds(stamp) * ratio + offset;
    const isSrt = /\.srt$/.test(sub.name);
    const text = sub.text.split('\n').map((line) => {
      if (ASS_TIMES.test(line)) return line.replace(ASS_TIMES, (_, head, a, comma, b) => head + toStamp(move(a), '.', 2) + comma + toStamp(move(b), '.', 2));
      return line.replace(CUE_TIMES, (_, a, arrow, b) => toStamp(move(a), isSrt ? ',' : '.', 3) + arrow + toStamp(move(b), isSrt ? ',' : '.', 3));
    }).join('\n');
    if (!isSrt) return { ...sub, text };
    const kept = text.split(/\n\n(?=\d+\n\d\d:)/).filter((cue) => !/--> 00:00:00,000/.test(cue));
    return { ...sub, text: kept.map((cue, i) => cue.trimEnd().replace(/^\d+/, i + 1) + '\n').join('\n') };
  }

  if (typeof document === 'undefined') { // node tests
    module.exports = { decodeText, prepareSubtitle, rankSubtitles, groupByLanguage, toImdbId, speechLevels, matchTiming, fitTiming, retime, parseCues };
    return;
  }

  if (window.__stremioSubsLoaded) return;
  window.__stremioSubsLoaded = true;

  const warn = (...args) => console.warn('[Subtitles]', ...args);

  async function request(url, as) {
    const ctrl = new AbortController();
    const timer = setTimeout(() => ctrl.abort(), 20000);
    try {
      const res = await fetch(url, { signal: ctrl.signal });
      if (!res.ok) throw new Error('HTTP ' + res.status);
      return await res[as]();
    } finally {
      clearTimeout(timer);
    }
  }
  const fetchJson = (url) => request(url, 'json');

  // ---------------------------------------------------------------------------
  // Stremio
  // ---------------------------------------------------------------------------

  const findPlayer = () => document.querySelector('[class*="player-container"]');

  async function coreState(field) {
    const core = window.core && typeof window.core.getState === 'function' ? window.core : window.services && window.services.core && window.services.core.transport;
    return core ? core.getState(field) : null;
  }

  /** What is playing: { id, type, name } or null. */
  async function currentVideo() {
    const st = await coreState('player');
    const sel = st && st.selected;
    const path = sel && ((sel.streamRequest && sel.streamRequest.path) || sel.subtitlesPath);
    if (!path) return null;
    const stream = sel.stream || {};
    const hints = stream.behaviorHints || {};
    const release = String(stream.description || stream.title || '').split('\n').find((l) => /\b\d{3,4}p\b|web|blu-?ray/i.test(l));
    return { id: path.id, type: path.type, name: hints.filename || release || '', key: location.hash };
  }

  async function preferredLanguage() {
    const ctx = await coreState('ctx').catch(() => null);
    const s = ctx && ctx.profile && ctx.profile.settings;
    return (s && s.subtitlesLanguage) || 'eng';
  }

  let handingOver = false;

  /** Gives Stremio a subtitle file exactly as if it had been dropped on the player; it adds and selects the track. */
  function handToStremio(sub) {
    const data = new DataTransfer();
    data.items.add(new File([sub.text], sub.name, { type: sub.type }));
    handingOver = true;
    try {
      (findPlayer() || document.body).dispatchEvent(new DragEvent('drop', { bubbles: true, cancelable: true, dataTransfer: data }));
    } finally {
      handingOver = false;
    }
  }

  // ---------------------------------------------------------------------------
  // Automatic timing. Stremio's local server hands out the video's audio in
  // pieces of a few seconds; nothing is sent anywhere else.
  // ---------------------------------------------------------------------------

  const CHECK_S = 180; // audio per check, extended up to three times when the result is unclear
  const RECHECK_S = 300;
  const PATIENCE_MS = 10000; // after this the subtitle is shown as it is while matching goes on

  /** Playing position and length in seconds, from the <video> or from Stremio's seek bar (mpv). */
  function playback() {
    const video = findPlayer() && findPlayer().querySelector('video');
    if (video && video.duration > 0) return { time: video.currentTime, duration: video.duration };
    const [time, duration] = [...document.querySelectorAll('[class*="seek-bar"] [class*="label"]')].map((el) => el.textContent.trim())
      .filter((t) => /^\d+(:\d{1,2}){1,2}$/.test(t)).map(toSeconds);
    return duration > 0 ? { time, duration } : null;
  }

  class AudioReader {
    constructor(server, mediaUrl) {
      // Stremio's server runs one audio job at a time and answers one request at a time, so this does too.
      // Keeping all channels means the audio is copied instead of converted, which is much faster.
      this.base = server.replace(/\/$/, '') + '/hlsv2/ssub' + Math.random().toString(36).slice(2) + '/audio0';
      this.query = '?' + new URLSearchParams({ mediaURL: mediaUrl, videoCodecs: 'h264', audioCodecs: 'aac', maxAudioChannels: '8' });
      this.abort = new AbortController();
      this.levels = null;
    }

    async get(path, as) {
      const res = await fetch(this.base + path + this.query, { signal: this.abort.signal });
      if (!res.ok) throw new Error('audio: HTTP ' + res.status);
      return res[as]();
    }

    async prepare() {
      const list = await this.get('.m3u8', 'text');
      let at = 0;
      this.pieces = [...list.matchAll(/#EXTINF:([\d.]+)[^\n]*\n[^\n]*?segment(\d+)\.m4s/g)].map((m) => {
        const piece = { start: at, end: at + Number(m[1]), n: Number(m[2]), done: false };
        at = piece.end;
        return piece;
      });
      if (!this.pieces.length) throw new Error('audio: no pieces');
      this.init = new Uint8Array(await this.get('/init.mp4', 'arrayBuffer'));
      this.levels = new Float32Array(Math.ceil(at * FPS) + FPS).fill(-70);
    }

    /** Loudness from `from` to `to` seconds. Downloads only what has not been read before. */
    async read(from, to) {
      if (!this.levels) await this.prepare();
      const missing = this.pieces.filter((p) => !p.done && p.end > from && p.start < to);
      while (missing.length) {
        // Decode about a minute of neighbouring pieces together: each decode loses a moment at its start.
        const run = [missing.shift()];
        while (missing.length && run.length < 15 && missing[0].n === run[run.length - 1].n + 1) run.push(missing.shift());
        const parts = [];
        for (const p of run) parts.push(new Uint8Array(await this.get('/segment' + p.n + '.m4s', 'arrayBuffer')));
        await this.decode(parts);
        for (const p of run) p.done = true;
      }
      return this.levels.subarray(Math.round(from * FPS), Math.round(to * FPS));
    }

    async decode(parts) {
      const start = mp4Start(this.init, parts[0]);
      const data = await new Blob([this.init, ...parts]).arrayBuffer();
      const audio = await new OfflineAudioContext(1, 1, AUDIO_RATE).decodeAudioData(data);
      // In surround sound, dialogue is on the centre channel.
      const voice = audio.getChannelData(audio.numberOfChannels >= 5 ? 2 : 0);
      const levels = speechLevels(voice);
      const at = Math.round(start * FPS);
      this.levels.set(levels.subarray(0, Math.max(0, this.levels.length - at)), at);
    }

    close() {
      this.abort.abort(); // the server ends its own side after two idle minutes
    }
  }

  /** Start time of an mp4 fragment: its tfdt box divided by the track's timescale. */
  function mp4Start(init, fragment) {
    const box = (bytes, name) => {
      for (let i = 4; i < bytes.length - 4; i++) if (name.every((c, k) => bytes[i + k] === c)) return new DataView(bytes.buffer, bytes.byteOffset + i + 4);
      throw new Error('audio: unexpected format');
    };
    const mdhd = box(init, [109, 100, 104, 100]);
    const tfdt = box(fragment, [116, 102, 100, 116]);
    const scale = mdhd.getUint8(0) === 1 ? mdhd.getUint32(20) : mdhd.getUint32(12);
    return (tfdt.getUint8(0) === 1 ? Number(tfdt.getBigUint64(4)) : tfdt.getUint32(4)) / scale;
  }

  async function openAudio() {
    const st = await coreState('player');
    const ctx = await coreState('ctx');
    const stream = st && st.stream && st.stream.type === 'Ready' && st.stream.content;
    const server = ctx && ctx.profile.settings.streamingServerUrl;
    return stream && server && /^https?:/.test(stream.url || '') ? new AudioReader(server, stream.url) : null;
  }

  const timing = {
    job: null,

    stop() {
      if (this.job && this.job.audio) this.job.audio.close();
      this.job = null;
    },

    /** Shows a subtitle, timed to the audio when possible. `say` reports progress. */
    async use(sub, say) {
      this.stop();
      const key = location.hash;
      if (localStorage.getItem('stremiosubs.autosync') === 'off') {
        handToStremio(sub);
        say('Subtitles are on.');
        return;
      }
      const job = this.job = { sub, say, key, cues: parseCues(sub), checks: [], map: null, shown: false, busy: false, nextAt: null };
      say('Matching the timing to the audio…');
      const timer = setTimeout(() => {
        if (this.job !== job || job.shown || job.key !== location.hash) return;
        job.shown = true;
        handToStremio(sub);
        say('Subtitles are on. Still matching the timing to the audio…');
      }, PATIENCE_MS);
      try {
        job.audio = await openAudio();
        if (this.job !== job) { if (job.audio) job.audio.close(); return; }
        if (job.audio) await this.check(job);
      } catch (e) {
        warn('timing failed', e);
      }
      clearTimeout(timer);
      if (this.job !== job || job.key !== location.hash) return;
      if (!job.map) {
        if (!job.shown) handToStremio(sub);
        job.shown = true;
        say(job.audio ? 'Subtitles are on. The timing couldn’t be confirmed yet; it’s checked again as you watch.' : 'Subtitles are on. The timing can’t be checked for this video.');
      }
    },

    async check(job) {
      if (job.busy) return;
      const now = playback();
      if (!now) return;
      job.busy = true;
      job.nextAt = now.time + CHECK_S; // also when this check fails
      try {
        // Newest audio first: it is already downloaded, and it is what matters for the next lines.
        let from = Math.max(0, Math.min(now.time, now.duration) - CHECK_S);
        let to = Math.min(now.duration, from + CHECK_S);
        let match = null;
        for (let step = 0; step < 3 && !match; step++) {
          if (step) {
            if (from > 0) from = Math.max(0, from - CHECK_S);
            else to = Math.min(now.duration, to + CHECK_S);
          }
          const levels = await job.audio.read(from, to);
          if (this.job !== job || job.key !== location.hash) return;
          match = matchTiming(levels, from, job.cues);
        }
        job.nextAt = now.time + (match || job.map ? RECHECK_S : CHECK_S);
        if (match) await this.apply(job, match, (from + to) / 2);
      } finally {
        job.busy = false;
      }
    },

    async apply(job, match, video) {
      const ratio = job.map ? job.map.ratio : match.ratio;
      // A check at a very different speed means the first one was wrong: start over from this one.
      if (Math.abs(ratio - match.ratio) > 0.01) job.checks = [];
      job.checks.push({ video, sub: (video - match.offset) / match.ratio });
      const map = fitTiming(job.checks, job.checks.length > 1 ? ratio : match.ratio);
      const at = (m) => m.ratio * job.checks[job.checks.length - 1].sub + m.offset;
      const old = job.map || (job.shown ? { ratio: 1, offset: 0 } : null);
      const change = old ? Math.abs(at(map) - at(old)) : Infinity;
      const first = !job.map;
      if (change > 0.15) {
        // A delay set by hand in Stremio is added on top, so take it out again.
        const st = await coreState('player').catch(() => null);
        if (this.job !== job || job.key !== location.hash) return;
        const delay = (st && st.streamState && st.streamState.subtitleDelay) || 0;
        const sub = retime(job.sub, { ratio: map.ratio, offset: map.offset - delay / 1000 });
        handToStremio({ ...sub, name: sub.name.replace(FILE_PATTERN, ' (synced)$&') });
        job.map = map;
        job.shown = true;
      } else if (first) job.map = old;
      if (first) {
        const moved = at(map) - job.checks[job.checks.length - 1].sub;
        job.say(map.ratio !== 1 ? 'Subtitles are on. Their speed and timing were corrected.'
          : Math.abs(moved) <= 0.15 ? 'Subtitles are on. The timing already matches the audio.'
            : 'Subtitles are on, moved ' + Math.abs(moved).toFixed(1) + ' s ' + (moved > 0 ? 'later' : 'earlier') + ' to match the audio.');
      }
    },

    /** Called twice a second: checks again as the video plays, or after a jump to another part. */
    tick() {
      const job = this.job;
      if (!job) return;
      if (job.key !== location.hash) return this.stop();
      const now = job.audio && !job.busy && playback();
      if (now && (job.nextAt === null || now.time > job.nextAt || now.time < job.nextAt - 2 * RECHECK_S)) {
        this.check(job).catch((e) => warn('timing check failed', e));
      }
    },
  };

  let fileRequest = 0; // Local reads can finish even if the panel closes.
  async function addFile(file, say) {
    const key = location.hash;
    if (!FILE_PATTERN.test(file.name)) throw new Error('Choose a .srt, .vtt, .ass or .ssa file.');
    if (file.size > MAX_FILE_BYTES) throw new Error('This file is too big to be a subtitle file.');
    // Both a drop and the file picker supersede any pending download or file read.
    const req = ++fileRequest;
    panel.request++;
    panel.activeUrl = null;
    if (panel.el) {
      panel.say('');
      panel.renderList();
    }
    const bytes = new Uint8Array(await file.arrayBuffer());
    const lang = panel.lang || await preferredLanguage();
    if (req !== fileRequest || key !== location.hash || !findPlayer()) return null;
    const sub = prepareSubtitle(file.name, bytes, lang);
    await timing.use(sub, say);
    return sub;
  }

  // ---------------------------------------------------------------------------
  // Panel
  // ---------------------------------------------------------------------------

  const CSS = `
    #ssub-panel { position: absolute; right: 2rem; bottom: 8.5rem; z-index: 20; width: 600px; max-width: calc(100% - 2rem); max-height: calc(100% - 14rem);
      display: flex; flex-direction: column; gap: 14px; padding: 18px; box-sizing: border-box; border-radius: 12px; color: #fff; cursor: default;
      background: var(--modal-background-color, #0f0d20); box-shadow: 0 8px 32px rgba(0,0,0,.5); font-size: 14px; line-height: 1.4; }
    #ssub-panel * { box-sizing: border-box; font-family: inherit; }
    #ssub-panel > * { flex: none; overflow: visible; }
    #ssub-panel h2 { margin: 0; font-size: 16px; font-weight: 600; }
    #ssub-panel button { font-size: 14px; color: #fff; border: 0; border-radius: 8px; background-color: rgba(255,255,255,.1); cursor: pointer; }
    #ssub-panel button:hover { background-color: rgba(255,255,255,.18); }
    #ssub-panel :focus-visible { outline: 2px solid #fff; outline-offset: -2px; }
    #ssub-panel [hidden] { display: none !important; }
    #ssub-panel .ssub-file { padding: 11px; font-weight: 600; background: var(--primary-accent-color, #7b5bf5); }
    #ssub-panel .ssub-file:hover { background: var(--primary-accent-color, #7b5bf5); filter: brightness(1.12); }
    #ssub-panel .ssub-hint { margin-top: -8px; font-size: 12px; opacity: .65; }
    #ssub-panel .ssub-columns { flex: 0 1 auto; min-height: 0; display: flex; gap: 12px; overflow: hidden; }
    #ssub-panel .ssub-languages, #ssub-panel .ssub-list { overflow-y: auto; display: flex; flex-direction: column; gap: 4px; }
    #ssub-panel .ssub-languages { flex: 0 0 170px; }
    #ssub-panel .ssub-list { flex: 1 1 0; min-width: 0; padding-left: 12px; border-left: 1px solid rgba(255,255,255,.12); }
    #ssub-panel .ssub-columns button { flex: none; text-align: left; padding: 9px 11px; background: transparent; overflow-wrap: anywhere; }
    #ssub-panel .ssub-columns button:hover { background: rgba(255,255,255,.1); }
    #ssub-panel .ssub-columns button[aria-pressed=true] { background: rgba(255,255,255,.16); }
    #ssub-panel .ssub-languages button { display: flex; justify-content: space-between; gap: 8px; overflow-wrap: normal; }
    #ssub-panel .ssub-count { flex: none; opacity: .6; }
    #ssub-panel .ssub-tags { display: block; font-size: 12px; opacity: .7; }
    #ssub-panel .ssub-auto { display: flex; align-items: center; gap: 8px; cursor: pointer; }
    #ssub-panel .ssub-auto input { margin: 0; width: 16px; height: 16px; cursor: pointer; appearance: auto; accent-color: var(--primary-accent-color, #7b5bf5); }
    #ssub-panel .ssub-status:empty { display: none; }
    #ssub-panel .ssub-status.ssub-error { color: #ff9c9c; }
    #ssub-toast { position: absolute; left: 50%; bottom: 10rem; z-index: 21; transform: translateX(-50%); max-width: 80%; padding: 10px 16px; border-radius: 8px;
      color: #fff; background: rgba(15,13,32,.95); font-size: 14px; pointer-events: none; }`;

  const ICON = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
    '<path d="M13 5H5a2 2 0 0 0-2 2v10a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-5"/><path d="M7 15h4M14 15h3M19 3v6M16 6h6"/></svg>';

  const LANGUAGE_NAMES = { pob: 'Portuguese (Brazil)', spl: 'Spanish (Latin America)', spn: 'Spanish (Spain)', zht: 'Chinese (traditional)', zhe: 'Chinese (bilingual)', scc: 'Serbian', mne: 'Montenegrin' };
  function languageName(code) {
    if (LANGUAGE_NAMES[code]) return LANGUAGE_NAMES[code];
    try { return new Intl.DisplayNames(['en'], { type: 'language' }).of(code); } catch (_) { return code; }
  }

  function h(tag, props, ...children) {
    const el = Object.assign(document.createElement(tag), props);
    el.append(...children);
    return el;
  }

  function toast(text) {
    const host = findPlayer();
    if (!host) return;
    const old = document.getElementById('ssub-toast');
    if (old) old.remove();
    const el = h('div', { id: 'ssub-toast', textContent: text });
    el.setAttribute('role', 'status');
    host.appendChild(el);
    setTimeout(() => el.remove(), 4000);
  }

  const panel = {
    el: null,
    key: null, // the video the panel was opened for
    request: 0,
    subs: [],
    video: null,
    lang: localStorage.getItem('stremiosubs.lang'),
    activeUrl: null,

    toggle() {
      if (this.el) this.close();
      else this.open();
    },

    open() {
      const host = findPlayer();
      if (!host) return;
      if (this.key !== location.hash) this.activeUrl = null;
      this.key = location.hash;
      this.subs = [];

      this.input = h('input', { type: 'file', accept: '.srt,.vtt,.ass,.ssa', hidden: true });
      this.input.addEventListener('change', async () => {
        const file = this.input.files[0];
        this.input.value = '';
        if (!file) return;
        try {
          await addFile(file, (text) => this.say(text));
        } catch (e) {
          this.say(e.message, true);
        }
      });
      const fileButton = h('button', { type: 'button', className: 'ssub-file', textContent: 'Open file from PC…' });
      fileButton.addEventListener('click', () => this.input.click());

      this.languages = h('div', { className: 'ssub-languages' });
      this.languages.setAttribute('role', 'group');
      this.languages.setAttribute('aria-label', 'Languages');
      this.list = h('div', { className: 'ssub-list' });
      this.columns = h('div', { className: 'ssub-columns', hidden: true }, this.languages, this.list);
      this.auto = h('input', { type: 'checkbox', checked: localStorage.getItem('stremiosubs.autosync') !== 'off' });
      this.auto.addEventListener('change', () => {
        localStorage.setItem('stremiosubs.autosync', this.auto.checked ? 'on' : 'off');
        if (!this.auto.checked) {
          const job = timing.job;
          timing.stop();
          if (job && job.key === location.hash) {
            if (!job.shown) handToStremio(job.sub);
            job.say('Subtitles are on.');
          }
        }
      });
      this.status = h('div', { className: 'ssub-status' });
      this.status.setAttribute('role', 'status');

      this.el = h('div', { id: 'ssub-panel' },
        h('h2', { textContent: 'Add subtitles' }),
        fileButton,
        h('div', { className: 'ssub-hint', textContent: '.srt, .vtt, .ass or .ssa. You can also drop a file on the player.' }),
        h('h2', { textContent: 'Search online' }),
        this.columns, h('label', { className: 'ssub-auto' }, this.auto, 'Match timing to the audio'), this.status, this.input);
      this.el.setAttribute('role', 'dialog');
      this.el.setAttribute('aria-label', 'Add subtitles');
      // Clicks and scrolling here must not pause, seek or change the volume.
      for (const ev of ['click', 'dblclick', 'mousedown', 'mouseup', 'pointerdown', 'pointerup', 'touchstart', 'touchend', 'wheel', 'contextmenu']) {
        this.el.addEventListener(ev, (e) => e.stopPropagation());
      }
      host.appendChild(this.el);
      this.search();
    },

    close() {
      this.request++;
      if (this.el) this.el.remove();
      this.el = null;
    },

    say(text, isError) {
      if (!this.el) return;
      this.status.textContent = text;
      this.status.classList.toggle('ssub-error', !!isError);
    },

    async search() {
      const req = ++this.request;
      const stale = () => req !== this.request;
      this.say('Searching…');
      try {
        const preferred = await preferredLanguage();
        const video = await currentVideo();
        if (stale()) return;
        if (!this.lang) this.lang = preferred;
        this.first = this.lang; // stays on top while the panel is open, so the list doesn't jump on a click
        this.video = video;
        const id = video && await toImdbId(video.id, fetchJson);
        if (stale()) return;
        if (!id) return this.say('Online search doesn’t know this video. You can still open a file.');
        const type = id.includes(':') ? 'series' : 'movie';
        const { subtitles } = await fetchJson(OPENSUBTITLES + '/' + type + '/' + id + '.json');
        if (stale()) return;
        this.subs = (subtitles || []).filter((s) => s && s.lang && /^https:\/\//.test(s.url));
        if (!this.subs.length) return this.say('No subtitles found online for this video.');
        this.say('');
        this.renderList();
      } catch (e) {
        warn('search failed', e);
        if (!stale()) this.say('Couldn’t reach OpenSubtitles. Check your connection and open this panel again.', true);
      }
    },

    renderLanguages(groups) {
      this.languages.textContent = '';
      for (const { code, subs } of groups) {
        const b = h('button', { type: 'button' }, languageName(code), h('span', { className: 'ssub-count', textContent: subs.length }));
        b.setAttribute('aria-pressed', String(code === this.lang));
        b.addEventListener('click', () => {
          this.lang = code;
          localStorage.setItem('stremiosubs.lang', code);
          this.say('');
          this.renderList();
          this.languages.querySelector('[aria-pressed=true]').focus();
        });
        this.languages.appendChild(b);
      }
    },

    renderList() {
      this.list.textContent = '';
      this.columns.hidden = !this.subs.length;
      if (!this.subs.length) return;
      const groups = groupByLanguage(this.subs, this.first, languageName);
      this.renderLanguages(groups);
      const mine = groups.find((g) => g.code === this.lang);
      if (!mine) {
        this.say('No ' + languageName(this.lang) + ' subtitles found. Try another language.');
        return;
      }
      const ranked = rankSubtitles(mine.subs, this.video && this.video.name);
      ranked.forEach((r, i) => {
        const tags = [i === 0 && r.good && 'Best match', r.sdh && 'Includes sound descriptions', r.forced && 'Foreign parts only'].filter(Boolean);
        const row = h('button', { type: 'button' }, r.name.replace(FILE_PATTERN, ''));
        if (tags.length) row.append(h('span', { className: 'ssub-tags', textContent: tags.join(' · ') }));
        row.setAttribute('aria-pressed', String(r.sub.url === this.activeUrl));
        row.addEventListener('click', () => this.download(r));
        this.list.appendChild(row);
      });
    },

    async download(r) {
      fileRequest++;
      const req = ++this.request;
      const key = this.key;
      const stale = () => req !== this.request || key !== location.hash;
      this.say('Downloading…');
      let buffer;
      try {
        buffer = await request(r.sub.url, 'arrayBuffer');
      } catch (e) {
        warn('download failed', e);
        if (!stale()) this.say('This subtitle couldn’t be downloaded. Try another one.', true);
        return;
      }
      if (stale()) return;
      try {
        const sub = prepareSubtitle(r.name, new Uint8Array(buffer), r.sub.lang);
        this.activeUrl = r.sub.url;
        this.renderList();
        await timing.use(sub, (text) => this.say(text));
      } catch (e) {
        this.say('This subtitle is empty or broken. Try another one.', true);
      }
    },
  };

  // ---------------------------------------------------------------------------
  // Player button and page events
  // ---------------------------------------------------------------------------

  function ensureButton() {
    const bar = document.querySelector('[class*="control-bar-buttons-menu-container"]');
    if (!bar || bar.querySelector('#ssub-button')) return;
    const sibling = bar.querySelector('[class*="control-bar-button-"]');
    const button = h('div', { id: 'ssub-button', title: 'Add subtitles', tabIndex: -1, innerHTML: ICON });
    button.setAttribute('role', 'button');
    button.setAttribute('aria-label', 'Add subtitles');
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
    // Runs before Stremio's own drop handler, which refuses many valid files.
    ['drop', (e) => {
      const file = !handingOver && findPlayer() && e.dataTransfer && e.dataTransfer.files[0];
      if (!file || !FILE_PATTERN.test(file.name)) return;
      e.preventDefault();
      e.stopImmediatePropagation();
      addFile(file, toast).catch((err) => {
        // Stremio never saw this drop: let it clear its own "drop here" state.
        window.dispatchEvent(new DragEvent('dragleave'));
        toast(err.message);
      });
    }],
    // Keys pressed in the panel are not player shortcuts. The browser still handles them.
    ['keydown', (e) => {
      // Subtitles switched off or on with Stremio's own shortcut: that choice stays.
      if (/^c$/i.test(e.key) && !insidePanel(e.target) && !e.ctrlKey) timing.stop();
      if (!panel.el) return;
      if (e.key === 'Escape') {
        e.preventDefault();
        e.stopImmediatePropagation();
        panel.close();
      } else if (insidePanel(e.target)) e.stopImmediatePropagation();
    }],
    ['keyup', (e) => { if (insidePanel(e.target)) e.stopImmediatePropagation(); }],
    ['mousedown', (e) => {
      // The user picks another track in Stremio's own subtitles menu: don't replace it later.
      if (e.target.closest && e.target.closest('[class*="subtitles-menu"] [class*="-option"]')) timing.stop();
      if (panel.el && !insidePanel(e.target) && !(e.target.closest && e.target.closest('#ssub-button'))) panel.close();
    }],
  ];
  for (const [type, fn] of listeners) window.addEventListener(type, fn, true);

  const style = h('style', { id: 'ssub-style', textContent: CSS });
  document.head.appendChild(style);

  const timer = setInterval(() => {
    ensureButton();
    timing.tick();
    if (panel.el && (!panel.el.isConnected || panel.key !== location.hash)) panel.close();
  }, 500);
  ensureButton();

  /** Removes everything, so a newer version can be loaded (or the plugin turned off) without a page reload. */
  function destroy() {
    fileRequest++;
    clearInterval(timer);
    timing.stop();
    for (const [type, fn] of listeners) window.removeEventListener(type, fn, true);
    panel.close();
    for (const id of ['ssub-button', 'ssub-toast', 'ssub-style']) {
      const el = document.getElementById(id);
      if (el) el.remove();
    }
    delete window.__stremioSubsLoaded;
    delete window.StremioSubtitles;
  }

  window.StremioSubtitles = { version: VERSION, destroy, timing, openAudio };
})();
