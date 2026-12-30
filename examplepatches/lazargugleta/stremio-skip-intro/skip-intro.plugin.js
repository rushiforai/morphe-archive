/**
 * @name Skip Intro
 * @description Skip intros, recaps, credits, previews and sponsor breaks. Scan playback locally or use chapters, Jellyfin, AniSkip and TheIntroDB.
 * @version 0.7.2
 * @author stremio-skip-intro
 * @updateUrl https://raw.githubusercontent.com/lazargugleta/stremio-skip-intro/main/skip-intro.plugin.js
 */
/* jshint esversion: 11, browser: true, devel: true */
/* global StremioEnhancedAPI */

(function () {
  'use strict';

  if (window.__skipIntroLoaded) return;
  window.__skipIntroLoaded = true;

  // ---------------------------------------------------------------------------
  // Constants
  // ---------------------------------------------------------------------------

  const VERSION = '0.7.2';
  const UNDO_SECONDS = 5;
  const ANISKIP_API = 'https://api.aniskip.com/v2';
  const TIDB_API = 'https://api.theintrodb.org/v4';
  const ANIME_LIST_URL = 'https://raw.githubusercontent.com/Fribb/anime-lists/master/anime-list-full.json';
  const ANIME_LIST_TTL_MS = 7 * 24 * 3600 * 1000;
  const CACHE_NAME = 'skip-intro-v1';
  const ANISKIP_LENGTH_TOLERANCE_S = 30; // accept AniSkip times recorded on releases up to 30s longer/shorter
  const MIN_SEGMENT_S = 3;
  const TICK_MS = 250;
  const INFO_POLL_MS = 1500;
  const RETRY_MS = 12000; // TheIntroDB's rate limit clears after about 10s
  const MAX_RETRIES = 2;
  const CHAPTER_BYTES = 512 * 1024; // Matroska chapters sit before the first video data

  // Debug channel: the launcher's proxy (normal Stremio) can collect log lines in a file.
  const DEBUG = !!window.__SKIPINTRO_DEBUG;
  function dbg(...args) {
    if (!DEBUG) return;
    try {
      const line = args.map((a) => (typeof a === 'string' ? a : a instanceof Error ? a.stack || a.message : JSON.stringify(a))).join(' ').slice(0, 4000);
      const mac = window.webkit && window.webkit.messageHandlers && window.webkit.messageHandlers.skipintro;
      if (mac) mac.postMessage(line); // macOS injector writes these to skipintro.log
      else fetch('/skip-intro/log', { method: 'POST', body: line, keepalive: true }).catch(() => {});
    } catch (_) { /* ignore */ }
  }
  const log = (...args) => { console.log('[SkipIntro]', ...args); dbg(...args); };
  const warn = (...args) => { console.warn('[SkipIntro]', ...args); dbg('WARN', ...args); };

  // ---------------------------------------------------------------------------
  // Settings (Stremio Enhanced settings API, localStorage fallback)
  // ---------------------------------------------------------------------------

  const MODE_OPTIONS = [
    { value: 'button', label: 'Show skip button' },
    { value: 'auto', label: 'Skip automatically (with countdown)' },
    { value: 'off', label: 'Off' },
  ];

  const seconds = (key, label, values) => ({
    key, label, type: 'select', defaultValue: '0',
    options: values.map((n) => ({ value: String(n), label: n === 0 ? 'Off' : n + ' s' })),
  });
  const SETTINGS_SCHEMA = [
    { key: 'si_intro', type: 'select', label: 'Intros / openings', description: 'Shows a "Skip Intro" button while the intro or anime opening plays.', defaultValue: 'button', options: MODE_OPTIONS },
    { key: 'si_recap', type: 'select', label: 'Recaps', description: 'Shows a "Skip Recap" button during "previously on" segments.', defaultValue: 'button', options: MODE_OPTIONS },
    {
      key: 'si_outro', type: 'select', label: 'Credits / endings', description: 'What to show during the end credits or anime ending.', defaultValue: 'next',
      options: [
        { value: 'next', label: 'Show "Watch Credits" and "Next Episode" buttons' },
        { value: 'auto', label: 'Play next episode automatically (with countdown)' },
        { value: 'button', label: 'Show "Skip Credits" button' },
        { value: 'off', label: 'Off' },
      ],
    },
    { key: 'si_preview', type: 'select', label: 'Next-episode previews', description: 'Shows a "Skip Preview" button for post-credit previews.', defaultValue: 'button', options: MODE_OPTIONS },
    { key: 'si_commercial', type: 'select', label: 'Commercials and sponsors', defaultValue: 'button', options: MODE_OPTIONS },
    { key: 'si_scan', type: 'toggle', label: 'Scan playback on this device', description: 'Use the local Stremio service to compare opening and ending audio and look for credits. Uses extra data.', defaultValue: true },
    { key: 'si_quiet', type: 'toggle', label: 'Land on a quiet pause', description: 'During local scans, move a skip back up to two seconds to avoid cutting the next line.', defaultValue: true },
    { key: 'si_chapters', type: 'toggle', label: 'Read chapters from the video', defaultValue: true },
    { key: 'si_captions', type: 'toggle', label: 'Find recaps and previews in subtitle files', defaultValue: false },
    { key: 'si_anime_tail', type: 'toggle', label: 'Treat short anime tails as previews', defaultValue: false },
    {
      key: 'si_countdown', type: 'select', label: 'Auto-skip countdown', description: 'How long the button fills before an automatic skip.', defaultValue: '5',
      options: [{ value: '0', label: 'Instant' }, { value: '3', label: '3 seconds' }, { value: '5', label: '5 seconds' }, { value: '10', label: '10 seconds' }],
    },
    { key: 'si_shortcut', type: 'toggle', label: 'Enter key skips', description: 'Press Enter to press the visible skip button.', defaultValue: true },
    seconds('si_hide', 'Hide manual buttons after', [0, 5, 10, 15, 30]),
    seconds('si_lead', 'Show manual buttons early', [0, 1, 2, 3, 5]),
    seconds('si_intro_start', 'Intro start offset', [0, -5, -2, -1, 1, 2, 5]),
    seconds('si_intro_end', 'Intro end offset', [0, -5, -2, -1, 1, 2, 5]),
    seconds('si_outro_start', 'Credits start offset', [0, -5, -2, -1, 1, 2, 5]),
    seconds('si_outro_end', 'Credits end offset', [0, -5, -2, -1, 1, 2, 5]),
    { key: 'si_first', type: 'select', label: 'First episode intro', defaultValue: 'normal', options: [
      { value: 'normal', label: 'Same as other episodes' }, { value: 'button', label: 'Ask before skipping' }, { value: 'off', label: 'Never skip' },
    ] },
    { key: 'si_specials', type: 'toggle', label: 'Include season zero specials', defaultValue: true },
    { key: 'si_join', type: 'toggle', label: 'Skip the preview with credits', defaultValue: true },
    { key: 'si_aniskip', type: 'toggle', label: 'Use AniSkip (anime)', description: 'Crowd-sourced anime opening/ending timestamps.', defaultValue: true },
    { key: 'si_tidb', type: 'toggle', label: 'Use TheIntroDB (TV, movies, anime)', description: 'Community intro, recap, credits and preview timestamps.', defaultValue: true },
    { key: 'si_tidb_key', type: 'input', label: 'TheIntroDB API key (optional)', description: 'Only needed for higher rate limits.', defaultValue: '' },
  ];

  const DEFAULTS = Object.fromEntries(SETTINGS_SCHEMA.map((s) => [s.key, s.defaultValue]));
  const settings = { ...DEFAULTS };
  const PAIR_KEY = 'si_jellyfin_pair';
  let pairing = ''; // Keep the pairing code out of the settings schema and debug output.

  const seApi = () => (typeof StremioEnhancedAPI !== 'undefined' ? StremioEnhancedAPI : null);
  const asBool = (v) => v === true || v === 'true';

  function setSetting(key, value) {
    if (!(key in DEFAULTS)) return;
    settings[key] = value === undefined || value === null ? DEFAULTS[key] : value;
  }

  async function saveSetting(key, value) {
    const api = seApi();
    if (typeof api?.getSetting !== 'function') {
      localStorage.setItem('skipintro.' + key, JSON.stringify(value));
      return;
    }
    const save = api.saveSetting || api.setSetting;
    if (!save || await save.call(api, key, value) === false) throw new Error('Setting was not saved.');
  }

  async function initSettings() {
    const api = seApi();
    if (api && typeof api.registerSettings === 'function' && !window.__skipIntroSettingsRegistered) {
      window.__skipIntroSettingsRegistered = true;
      try {
        await api.registerSettings(SETTINGS_SCHEMA);
      } catch (e) {
        if (!/regist/i.test(String(e && e.message))) warn('registerSettings failed', e);
      }
    }
    for (const key of [PAIR_KEY, ...Object.keys(DEFAULTS)]) {
      try {
        let v;
        if (api && typeof api.getSetting === 'function') v = await api.getSetting(key);
        else {
          const raw = localStorage.getItem('skipintro.' + key);
          v = raw === null ? undefined : JSON.parse(raw);
        }
        if (key === PAIR_KEY) pairing = typeof v === 'string' ? v : '';
        else if (v !== undefined && v !== null) setSetting(key, v);
      } catch (_) { /* keep default */ }
    }
    if (api) {
      if (typeof api.onSettingChange === 'function') {
        for (const key of Object.keys(DEFAULTS)) {
          try { api.onSettingChange(key, (v) => { setSetting(key, v); onSettingsChanged(); }); } catch (_) { /* ignore */ }
        }
      }
      if (typeof api.onSettingsSaved === 'function') {
        try {
          api.onSettingsSaved((all) => {
            if (all && typeof all === 'object') for (const k of Object.keys(DEFAULTS)) if (k in all) setSetting(k, all[k]);
            onSettingsChanged();
          });
        } catch (_) { /* ignore */ }
      }
    }
  }

  function onSettingsChanged() {
    // Sources may have changed: force a reload of the segments for the current video.
    controller.stopScan();
    controller.key = null;
    ui.hide();
  }

  // ---------------------------------------------------------------------------
  // Page bridge: read Stremio core state from the page's JS world.
  // Functions below are serialised with toString(), so they must not use any
  // variable from the enclosing scope.
  // ---------------------------------------------------------------------------

  // Stremio Web v5.1+ exposes the core as `window.core`; older builds as `window.services.core.transport`.
  async function pageReadPlayer(w) {
    const t = w.core && typeof w.core.getState === 'function' ? w.core : w.services && w.services.core && w.services.core.transport;
    if (!t || typeof t.getState !== 'function') return null;
    const st = await t.getState('player');
    if (!st) return null;
    const meta = st.metaItem && st.metaItem.type === 'Ready' ? st.metaItem.content : null;
    const path = st.selected?.streamRequest?.path || st.selected?.subtitlesPath;
    const streamUrl = st.stream?.type === 'Ready' ? st.stream.content?.url : null;
    let videoId = path?.id;
    // A direct link has no catalog ID. Keep the link and any signed query out of edits and exports.
    if (!videoId && streamUrl && w.crypto?.subtle) {
      const digest = await w.crypto.subtle.digest('SHA-256', new TextEncoder().encode(streamUrl));
      videoId = 'local:' + Array.from(new Uint8Array(digest), (b) => b.toString(16).padStart(2, '0')).join('');
    }
    let absEpisode = null;
    if (meta && Array.isArray(meta.videos) && videoId) {
      const eps = meta.videos
        .filter((v) => v && typeof v.season === 'number' && v.season > 0 && typeof v.episode === 'number')
        .sort((a, b) => a.season - b.season || a.episode - b.episode);
      const i = eps.findIndex((v) => v.id === videoId);
      if (i >= 0) absEpisode = i + 1;
    }
    const si = st.seriesInfo || null;
    const nv = st.nextVideo;
    const ls = st.libraryItem && st.libraryItem.state;
    const knownDuration = ls && ls.video_id === videoId && ls.duration > 0 ? ls.duration / 1000 : null;
    return {
      videoId: videoId,
      type: (path && path.type) || (meta && meta.type) || null,
      metaId: meta ? meta.id : null,
      name: (meta && meta.name) || (path && st.title) || null,
      imdbId: (meta && (meta.imdb_id || (/^tt\d+$/.test(meta.id) ? meta.id : null))) || null,
      tmdbId: (meta && (meta.moviedb_id || meta.tmdb_id)) || null,
      season: si && typeof si.season === 'number' ? si.season : null,
      episode: si && typeof si.episode === 'number' ? si.episode : null,
      absEpisode: absEpisode,
      duration: knownDuration,
      streamUrl: streamUrl || null,
      hasNext: !!(nv && nv.deepLinks && nv.deepLinks.player),
    };
  }

  async function pagePlayNext(w) {
    const t = w.core && typeof w.core.getState === 'function' ? w.core : w.services && w.services.core && w.services.core.transport;
    if (!t || typeof t.getState !== 'function') return false;
    const st = await t.getState('player');
    const link = st && st.nextVideo && st.nextVideo.deepLinks && st.nextVideo.deepLinks.player;
    if (!link) return false;
    try { t.dispatch({ action: 'Player', args: { action: 'NextVideo' } }, 'player'); } catch (e) { /* not fatal */ }
    let hash = String(link);
    if (/^stremio:\/\/\//.test(hash)) hash = '#/' + hash.replace(/^stremio:\/\/\//, '');
    else if (hash.charAt(0) !== '#') hash = '#' + (hash.charAt(0) === '/' ? '' : '/') + hash;
    w.location.replace(hash);
    return true;
  }

  function evalInPage(fn) {
    return new Promise((resolve) => {
      const evName = 'skipintro-' + Math.random().toString(36).slice(2);
      const script = document.createElement('script');
      let timer = null;
      const done = (e) => {
        clearTimeout(timer);
        script.remove();
        try { resolve(e && typeof e.detail === 'string' ? JSON.parse(e.detail) : null); } catch (_) { resolve(null); }
      };
      timer = setTimeout(() => { window.removeEventListener(evName, done); script.remove(); resolve(null); }, 4000);
      window.addEventListener(evName, done, { once: true });
      script.textContent =
        '(async()=>{let out=null;try{out=await (' + fn.toString() + ')(window);}catch(e){console.error("[SkipIntro]",e);}' +
        'window.dispatchEvent(new CustomEvent(' + JSON.stringify(evName) + ',{detail:JSON.stringify(out===undefined?null:out)}));})();';
      (document.head || document.documentElement).appendChild(script);
    });
  }

  // Call directly when we share the page's world (Electron), otherwise inject.
  async function inPage(fn) {
    try {
      const sameWorld = (window.core && typeof window.core.getState === 'function') || (window.services && window.services.core && window.services.core.transport);
      if (sameWorld) return await fn(window);
    } catch (e) {
      warn('page call failed', e);
      return null;
    }
    return evalInPage(fn);
  }

  // ---------------------------------------------------------------------------
  // Players. Two kinds, same interface:
  //   - HTML <video> (Stremio Web in a browser, Stremio Enhanced)
  //   - mpv in the normal Stremio desktop app (stremio-shell-ng), reached through
  //     the same chrome.webview channel Stremio Web uses to drive mpv.
  // Interface: time, duration, paused (seconds / bool), key (changes per file),
  //            seek(t), and events 'time' + 'seek' via bind/unbind.
  // ---------------------------------------------------------------------------

  function createHtmlPlayer(video) {
    return {
      kind: 'html',
      el: video,
      get time() { return video.currentTime; },
      get duration() { return video.duration; },
      get paused() { return video.paused; },
      get key() { return video.currentSrc || video.src || ''; },
      seek(t) { video.currentTime = t; },
      bind(onTime, onSeek) {
        video.addEventListener('timeupdate', onTime);
        video.addEventListener('seeking', onSeek);
      },
      unbind(onTime, onSeek) {
        video.removeEventListener('timeupdate', onTime);
        video.removeEventListener('seeking', onSeek);
      },
    };
  }

  const MpvBridge = {
    props: { 'time-pos': null, duration: null, pause: null, path: null },
    listening: false,
    hooked: false,
    template: null, // a real outgoing 'mpv-set-prop' message, reused as the wire format for seeking
    handlers: { time: new Set(), seek: new Set() },
    debugSeen: new Set(),

    available() {
      return !!(window.chrome && window.chrome.webview && typeof window.chrome.webview.addEventListener === 'function');
    },

    /**
     * Stremio Web sends shell commands as
     *   chrome.webview.postMessage(JSON.stringify({ id: 0, type: 6, args: [command, params] }))
     * and receives mpv events as 'message' events on chrome.webview.
     */
    install() {
      if (!this.available()) return;
      const wv = window.chrome.webview;
      if (!this.listening) {
        this.listening = true;
        this.onMessageEvent = (ev) => this.onIncoming(ev && ev.data);
        wv.addEventListener('message', this.onMessageEvent);
      }
      if (!this.hooked) {
        let orig = wv.postMessage;
        // Recover the native function if an earlier build left postMessage broken
        // (the shell keeps its own reference in window.qt.webChannelTransport.send).
        if (typeof orig !== 'function' || orig.__skipIntroWrapper) {
          const qtSend = window.qt && window.qt.webChannelTransport && window.qt.webChannelTransport.send;
          orig = typeof orig === 'function' && orig.__skipIntroOrig ? orig.__skipIntroOrig : typeof qtSend === 'function' ? qtSend : null;
        }
        if (!orig) return;
        this.hooked = true;
        const self = this;
        this.origPost = orig;
        this.rawSend = (msg) => orig.call(wv, msg);
        const wrapper = function (msg) {
          try { self.onOutgoing(msg); } catch (_) { /* never break Stremio */ }
          return orig.apply(wv, arguments);
        };
        wrapper.__skipIntroWrapper = true;
        wrapper.__skipIntroOrig = orig;
        try { wv.postMessage = wrapper; } catch (_) { /* read-only: we can still send with the default format */ }
      }
    },

    uninstall() {
      const wv = this.available() ? window.chrome.webview : null;
      if (wv && this.onMessageEvent) wv.removeEventListener('message', this.onMessageEvent);
      // Put the original function back (never delete: postMessage is an own property of chrome.webview).
      if (wv && this.origPost && wv.postMessage && wv.postMessage.__skipIntroWrapper) {
        try { wv.postMessage = this.origPost; } catch (_) { /* ignore */ }
      }
      this.listening = false;
      this.hooked = false;
      this.handlers.time.clear();
      this.handlers.seek.clear();
    },

    parse(raw) {
      if (typeof raw !== 'string') return raw && typeof raw === 'object' ? raw : null;
      try { return JSON.parse(raw); } catch (_) { return null; }
    },

    onOutgoing(raw) {
      const m = this.parse(raw);
      if (!m || !Array.isArray(m.args)) return;
      if (DEBUG && !this.debugSeen.has('out:' + m.args[0])) {
        this.debugSeen.add('out:' + m.args[0]);
        dbg('mpv out sample', raw);
      }
      if (m.args[0] === 'mpv-set-prop') this.template = m;
    },

    onIncoming(raw) {
      const m = this.parse(raw);
      const args = m && m.args;
      if (!Array.isArray(args)) return;
      if (DEBUG && !this.debugSeen.has('in:' + args[0])) {
        this.debugSeen.add('in:' + args[0]);
        dbg('mpv in sample', typeof raw === 'string' ? raw.slice(0, 600) : raw);
      }
      if (args[0] !== 'mpv-prop-change' || !args[1] || !(args[1].name in this.props)) return;
      const name = args[1].name;
      const data = args[1].data;
      const prev = this.props[name];
      this.props[name] = data;
      if (name === 'path' && data !== prev) {
        this.props['time-pos'] = null;
        this.props.duration = null;
      }
      if (name === 'time-pos' && typeof data === 'number') {
        // A jump of more than a few seconds is a seek (by the user or by us).
        if (typeof prev === 'number' && Math.abs(data - prev) > 3) this.emit('seek');
        this.emit('time');
      }
    },

    emit(type) {
      for (const fn of this.handlers[type]) {
        try { fn(); } catch (e) { warn('handler failed', e); }
      }
    },

    setProp(name, value) {
      // Same shape as Stremio Web's own messages (copied from a real one when we have seen it).
      const base = this.template ? JSON.parse(JSON.stringify(this.template)) : { id: 0, type: 6 };
      base.args = ['mpv-set-prop', [name, value]];
      const msg = JSON.stringify(base);
      if (this.rawSend) this.rawSend(msg);
      else window.chrome.webview.postMessage(msg);
      dbg('mpv set', name, value);
    },

    hasMedia() {
      return !!this.props.path && typeof this.props.duration === 'number' && this.props.duration > 0;
    },
  };

  /** Total time shown at the end of Stremio's seek bar ("00:24:30"), in seconds; NaN if not shown. */
  function readSeekBarDuration() {
    const labels = document.querySelectorAll('[class*="seek-bar"] [class*="label"]');
    const last = labels.length ? labels[labels.length - 1].textContent.trim() : '';
    if (!/^\d+(:\d{1,2}){1,2}$/.test(last)) return NaN;
    const secs = last.split(':').reduce((acc, p) => acc * 60 + Number(p), 0);
    return secs > 0 ? secs : NaN;
  }

  const mpvPlayer = {
    kind: 'mpv',
    // Used when the plugin was injected after mpv reported the duration (Stremio's own record).
    fallbackDuration: null,
    get time() { return typeof MpvBridge.props['time-pos'] === 'number' ? MpvBridge.props['time-pos'] : 0; },
    get duration() {
      if (typeof MpvBridge.props.duration === 'number' && MpvBridge.props.duration > 0) return MpvBridge.props.duration;
      if (this.fallbackDuration > 0) return this.fallbackDuration;
      return readSeekBarDuration();
    },
    get paused() { return MpvBridge.props.pause === true; },
    get key() { return String(MpvBridge.props.path || ''); },
    seek(t) {
      MpvBridge.setProp('time-pos', t);
      MpvBridge.props['time-pos'] = t; // optimistic, mpv confirms shortly
    },
    bind(onTime, onSeek) {
      MpvBridge.handlers.time.add(onTime);
      MpvBridge.handlers.seek.add(onSeek);
    },
    unbind(onTime, onSeek) {
      MpvBridge.handlers.time.delete(onTime);
      MpvBridge.handlers.seek.delete(onSeek);
    },
  };

  // ---------------------------------------------------------------------------
  // HTTP helpers
  // ---------------------------------------------------------------------------

  async function fetchJson(url, init, timeoutMs) {
    const ctrl = typeof AbortController !== 'undefined' ? new AbortController() : null;
    const timer = ctrl ? setTimeout(() => ctrl.abort(), timeoutMs || 10000) : null;
    try {
      const res = await fetch(url, Object.assign({}, init, ctrl ? { signal: ctrl.signal } : {}));
      let json = null;
      if (res.status !== 204) json = await res.json().catch(() => null);
      return { status: res.status, json };
    } catch (e) {
      return { status: 0, json: null, error: e };
    } finally {
      if (timer) clearTimeout(timer);
    }
  }

  // Text cached in the Cache API with a TTL; a stale copy is used if refreshing fails.
  async function getCachedText(url, ttlMs) {
    let cache = null;
    try { cache = await caches.open(CACHE_NAME); } catch (_) { /* Cache API unavailable */ }
    let stale = null;
    if (cache) {
      try {
        const hit = await cache.match(url);
        if (hit) {
          const ts = Number(hit.headers.get('x-si-time')) || 0;
          const text = await hit.text();
          if (Date.now() - ts < ttlMs) return text;
          stale = text;
        }
      } catch (_) { /* ignore */ }
    }
    const ctrl = new AbortController();
    const timer = setTimeout(() => ctrl.abort(), 15000);
    try {
      const res = await fetch(url, { signal: ctrl.signal });
      if (!res.ok) throw new Error('HTTP ' + res.status);
      const text = await res.text();
      if (cache) {
        try {
          await cache.put(url, new Response(text, { headers: { 'content-type': 'application/json', 'x-si-time': String(Date.now()) } }));
        } catch (_) { /* quota etc. */ }
      }
      return text;
    } catch (e) {
      if (stale) return stale;
      throw e;
    } finally {
      clearTimeout(timer);
    }
  }

  // ---------------------------------------------------------------------------
  // Video id parsing
  // ---------------------------------------------------------------------------

  const toInt = (v) => {
    const n = parseInt(v, 10);
    return Number.isFinite(n) ? n : null;
  };

  /**
   * Stremio video ids look like:
   *   tt2560140:3:13      (Cinemeta series: imdb:season:episode)
   *   tt0816692           (movie)
   *   kitsu:7442:5        (Anime Kitsu addon: kitsu:id:episode)
   *   mal:16498:5 / anilist:16498:5
   *   tmdb:1429:1:5       (TMDB addon)
   */
  function parseVideoId(videoId, info) {
    const p = String(videoId || '').split(':');
    const out = { imdb: null, tmdb: null, kitsu: null, mal: null, anilist: null, season: null, episode: null };
    if (/^tt\d+$/.test(p[0])) {
      out.imdb = p[0];
      out.season = toInt(p[1]);
      out.episode = toInt(p[2]);
    } else if (['kitsu', 'mal', 'anilist'].includes(p[0])) {
      out[p[0]] = toInt(p[1]);
      if (p.length >= 4) { out.season = toInt(p[2]); out.episode = toInt(p[3]); } else { out.episode = toInt(p[2]); }
    } else if (p[0] === 'tmdb') {
      out.tmdb = toInt(p[1]);
      out.season = toInt(p[2]);
      out.episode = toInt(p[3]);
    }
    if (info) {
      if (!out.imdb && !out.kitsu && !out.mal && !out.anilist && info.imdbId) out.imdb = info.imdbId;
      if (!out.tmdb && info.tmdbId && !out.imdb) out.tmdb = toInt(info.tmdbId);
      if (out.episode === null && typeof info.episode === 'number') {
        out.season = info.season;
        out.episode = info.episode;
      }
    }
    out.isSeries = out.episode !== null;
    out.absEpisode = (info && info.absEpisode) || null;
    return out;
  }

  // ---------------------------------------------------------------------------
  // Anime id mapping (Fribb/anime-lists): IMDb/TVDB season+episode, Kitsu,
  // AniList -> MyAnimeList id + episode number used by AniSkip.
  // ---------------------------------------------------------------------------

  function buildAnimeIndex(list) {
    const idx = { byImdb: new Map(), byTvdb: new Map(), byKitsu: new Map(), byMal: new Map(), byAnilist: new Map(), size: 0 };
    const push = (map, key, rec) => {
      if (key === null || key === undefined) return;
      const arr = map.get(key);
      if (arr) arr.push(rec); else map.set(key, [rec]);
    };
    for (const e of list) {
      if (!e || (!e.mal_id && !e.tvdb_id)) continue;
      const rec = {
        mal: e.mal_id || null,
        tvdb: e.tvdb_id || null,
        season: e.season && typeof e.season.tvdb === 'number' ? e.season.tvdb : null,
        offset: e.episode_offset && typeof e.episode_offset.tvdb === 'number' ? e.episode_offset.tvdb : 0,
        movie: e.type === 'MOVIE',
      };
      const imdbs = Array.isArray(e.imdb_id) ? e.imdb_id : e.imdb_id ? [e.imdb_id] : [];
      for (const tt of imdbs) push(idx.byImdb, tt, rec);
      push(idx.byTvdb, rec.tvdb, rec);
      if (e.kitsu_id && !idx.byKitsu.has(e.kitsu_id)) idx.byKitsu.set(e.kitsu_id, rec);
      if (e.mal_id && !idx.byMal.has(e.mal_id)) idx.byMal.set(e.mal_id, rec);
      if (e.anilist_id && !idx.byAnilist.has(e.anilist_id)) idx.byAnilist.set(e.anilist_id, rec);
      idx.size++;
    }
    return idx;
  }

  /**
   * Returns { mal, ep, tvdb, tvdbSeason, tvdbEpisode } or null when the title is not a known anime.
   * `tvdb*` fields are filled when we can translate an anime-native id to TVDB numbering (for TheIntroDB).
   */
  function resolveAnime(idx, q) {
    if (!idx) return null;

    // Anime-native ids: one entry per season/cour, episode numbering already local.
    const native = (q.kitsu && idx.byKitsu.get(q.kitsu)) || (q.mal && idx.byMal.get(q.mal)) || (q.anilist && idx.byAnilist.get(q.anilist));
    if (native || q.mal) {
      const rec = native || { mal: q.mal, tvdb: null, season: null, offset: 0, movie: false };
      const ep = q.episode || 1;
      const out = { mal: rec.mal || q.mal || null, ep, tvdb: null, tvdbSeason: null, tvdbEpisode: null };
      if (rec.tvdb && rec.season !== null && rec.season > 0) {
        out.tvdb = rec.tvdb;
        out.tvdbSeason = rec.season;
        out.tvdbEpisode = ep + rec.offset;
      }
      return out.mal ? out : null;
    }

    if (!q.imdb) return null;
    const direct = idx.byImdb.get(q.imdb) || [];

    if (!q.isSeries) {
      const m = direct.find((r) => r.movie && r.mal) || (direct.length === 1 && direct[0].mal ? direct[0] : null);
      return m ? { mal: m.mal, ep: 1, tvdb: null, tvdbSeason: null, tvdbEpisode: null } : null;
    }

    // Series: gather every entry that belongs to the same TVDB show.
    const pool = new Set(direct.filter((r) => !r.movie));
    for (const r of direct) {
      if (r.movie || !r.tvdb) continue;
      for (const s of idx.byTvdb.get(r.tvdb) || []) if (!s.movie) pool.add(s);
    }
    const entries = [...pool].filter((r) => r.mal);
    if (!entries.length) return null;

    const S = q.season;
    const E = q.episode;
    if (S !== null && S > 0) {
      let best = null;
      for (const r of entries) {
        if (r.season === S && r.offset < E && (!best || r.offset > best.offset)) best = r;
      }
      if (best) return { mal: best.mal, ep: E - best.offset, tvdb: null, tvdbSeason: null, tvdbEpisode: null };
    }

    // Long-running shows with absolute numbering (One Piece, Detective Conan...).
    const absolute = entries.filter((r) => r.season === null);
    if (absolute.length === 1) {
      const ep = q.absEpisode || (S === 1 ? E : null);
      if (ep) return { mal: absolute[0].mal, ep, tvdb: null, tvdbSeason: null, tvdbEpisode: null };
    }
    return null;
  }

  const AnimeMap = {
    promise: null,
    index: null,
    load() {
      if (!this.promise) {
        const read = async (url) => buildAnimeIndex(JSON.parse(await getCachedText(url, ANIME_LIST_TTL_MS)));
        this.promise = read(ANIME_LIST_URL)
          .catch(() => read(ANIME_LIST_URL.replace('full.json', 'mini.json')))
          .then((index) => {
            this.index = index;
            log('anime map ready:', this.index.size, 'entries');
            return this.index;
          })
          .catch((e) => {
            warn('anime map unavailable', e);
            this.promise = null;
            return null;
          });
      }
      return this.promise;
    },
  };

  // ---------------------------------------------------------------------------
  // Timestamp sources -> segments { type: intro|recap|outro|preview, start, end, source }
  // ---------------------------------------------------------------------------

  const ANISKIP_TYPES = { op: 'intro', 'mixed-op': 'intro', ed: 'outro', 'mixed-ed': 'outro', recap: 'recap' };
  const ANISKIP_RANK = { op: 0, ed: 0, recap: 0, 'mixed-op': 1, 'mixed-ed': 1 };

  async function fetchAniSkip(mal, ep, duration) {
    const types = Object.keys(ANISKIP_TYPES).map((t) => 'types=' + encodeURIComponent(t)).join('&');
    const base = ANISKIP_API + '/skip-times/' + mal + '/' + ep + '?' + types + '&episodeLength=';

    let res = await fetchJson(base + duration.toFixed(3));
    let results = res.json && res.json.found ? res.json.results : null;
    if (!results) {
      // Nothing for this exact length: take any release within tolerance.
      res = await fetchJson(base + '0');
      results = (res.json && res.json.found ? res.json.results : []).filter(
        (r) => !r.episodeLength || Math.abs(r.episodeLength - duration) <= ANISKIP_LENGTH_TOLERANCE_S,
      );
    }
    if (!results || !results.length) return [];

    // Best result per segment type: prefer pure op/ed over mixed, then closest episode length.
    const best = {};
    for (const r of results) {
      const type = ANISKIP_TYPES[r.skipType];
      if (!type || !r.interval) continue;
      const score = ANISKIP_RANK[r.skipType] * 1000 + (r.episodeLength ? Math.abs(r.episodeLength - duration) : 500);
      if (!best[type] || score < best[type].score) best[type] = { score, r };
    }
    return Object.entries(best).map(([type, { r }]) => ({
      type,
      start: r.interval.startTime,
      end: r.interval.endTime,
      source: 'AniSkip',
    }));
  }

  async function fetchTheIntroDB(params, duration) {
    const qs = new URLSearchParams();
    for (const [k, v] of Object.entries(params)) if (v !== null && v !== undefined) qs.set(k, String(v));
    qs.set('duration_ms', String(Math.round(duration * 1000)));
    qs.set('details', 'true'); // adds submission_count
    const headers = { Accept: 'application/json' };
    const key = String(settings.si_tidb_key || '').trim();
    if (key) headers.Authorization = 'Bearer ' + key;
    const res = await fetchJson(TIDB_API + '/media?' + qs.toString(), { headers });
    if (res.status === 429) warn('TheIntroDB rate limit reached', res.json && res.json.code);
    if (res.status === 0 || res.status === 429 || res.status >= 500) return Object.assign([], { failed: true }); // worth a retry
    if (res.status !== 200 || !res.json) return [];
    const map = { intro: 'intro', recap: 'recap', credits: 'outro', preview: 'preview' };
    const out = [];
    for (const [field, type] of Object.entries(map)) {
      for (const s of res.json[field] || []) {
        if (!s) continue;
        const start = s.start_ms === null || s.start_ms === undefined ? 0 : s.start_ms / 1000;
        const end = s.end_ms === null || s.end_ms === undefined ? duration : s.end_ms / 1000;
        if (start === 0 && end === 0) continue;
        out.push({ type, start, end, source: 'TheIntroDB', votes: s.submission_count || 1 });
      }
    }
    return out;
  }

  /** Chapter start times (seconds) from the first bytes of a Matroska file; [] for anything else. */
  function parseMkvChapters(bytes, chapters = []) {
    const view = new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength);
    const starts = [];
    const walk = (pos, end, chapter, depth = 0) => {
      if (depth > 12) return;
      while (pos < end) {
        const idLen = Math.clz32(bytes[pos]) - 23;
        if (idLen > 4 || pos + idLen >= end) return;
        let id = 0;
        for (let i = 0; i < idLen; i++) id = id * 256 + bytes[pos + i];
        pos += idLen;
        const sizeLen = Math.clz32(bytes[pos]) - 23;
        if (sizeLen > 8 || pos + sizeLen > end) return;
        let size = bytes[pos] & (0xff >> sizeLen);
        for (let i = 1; i < sizeLen; i++) size = size * 256 + bytes[pos + i];
        pos += sizeLen;
        if (id === 0x1f43b675) return; // Cluster: video data starts here
        if (id === 0xb6) { // ChapterAtom
          const atom = {};
          walk(pos, Math.min(end, pos + size), atom, depth + 1);
          if (atom.start !== undefined) {
            starts.push(atom.start);
            chapters.push(atom);
          }
        } else if (id === 0x18538067 || id === 0x1043a770 || id === 0x45b9 || id === 0x80) {
          walk(pos, Math.min(end, pos + size), chapter, depth + 1);
        } else if (chapter && (id === 0x91 || id === 0x92) && size > 0 && size <= 8 && pos + size <= end) {
          let ns = 0;
          for (let i = 0; i < size; i++) ns = ns * 256 + view.getUint8(pos + i);
          chapter[id === 0x91 ? 'start' : 'end'] = ns / 1e9;
        } else if (chapter && id === 0x85 && size <= 512 && pos + size <= end && !chapter.title) {
          chapter.title = new TextDecoder().decode(bytes.subarray(pos, pos + size));
        }
        pos += size;
      }
    };
    if (bytes.length > 4 && view.getUint32(0) === 0x1a45dfa3) walk(0, bytes.length);
    return [...new Set(starts)].sort((x, y) => x - y);
  }

  // Keep these whole-title patterns consistent with the file scanner and phone player.
  const CHAPTER_NAMES = {
    intro: new RegExp('^(?:intro|op[0-9]*|opening(?: credits| theme| titles| sequence)?|title sequence|main titles|' +
      'vorspann|générique(?: de début)?|cabecera|créditos iniciales|sigla(?: iniziale)?|titoli di testa|abertura|créditos de abertura|' +
      'uvodna [šs]pica|уводна шпица|czołówka|заставка|начальные титры|' +
      'オープニング(?:テーマ)?|片[头頭]曲?|오프닝)$', 'i'),
    outro: new RegExp('^(?:outro|ed[0-9]*|ending(?: credits| theme)?|(?:end |closing )?credits|(?:end|closing) titles|' +
      'abspann|générique de fin|créditos finales|sigla finale|titoli di coda|créditos finais|encerramento|' +
      'odjavna [šs]pica|одјавна шпица|napisy końcowe|финальные титры|конечные титры|' +
      'エンディング(?:テーマ)?|片尾曲?|엔딩)$', 'i'),
    recap: new RegExp('^(?:recap|previously|(?:previously on|last time on|bisher bei|précédemment dans|anteriormente en|anteriormente em)(?: .+)?|' +
      'was bisher geschah|précédemment|en el episodio anterior|en capítulos anteriores|nelle puntate precedenti|no episódio anterior|' +
      'u prethodnoj epizodi|у претходној епизоди|prethodno|претходно|w poprzednim odcinku|в предыдущих сериях|' +
      '前回のあらすじ|前情提要|지난 이야기)$', 'i'),
    preview: new RegExp('^(?:preview|next (?:episode|time)(?: preview)?|next time on .+|' +
      'vorschau|in der nächsten folge|dans le prochain épisode|au prochain épisode|en el próximo episodio|nel prossimo episodio|no próximo episódio|' +
      'u sl(?:e|je)de[ćc]oj epizodi|у следећој епизоди|w następnym odcinku|в следующей серии|' +
      '次回予告|下集[预預]告|다음 이야기)$', 'i'),
    commercial: /^(?:ad(?:vertisement)?s?|commercials?|ad break|sponsor(?:ed segment)?|self[- ]promo(?:tion)?)(?: \d+)?$/i,
  };

  function chapterSegments(chapters, starts, duration) {
    const segments = [];
    for (const chapter of chapters) {
      if (!chapter.title) continue;
      const name = chapter.title.normalize('NFKC').replace(/^\s*\[SponsorBlock\]\s*/i, '')
        .replace(/[\0\s.…!:]+$/u, '').trim().replace(/\s+/g, ' ');
      const type = Object.keys(CHAPTER_NAMES).find((key) => CHAPTER_NAMES[key].test(name));
      if (!type) continue;
      const start = chapter.start;
      const end = chapter.end ?? starts.find((t) => t > start) ?? (['outro', 'preview'].includes(type) ? duration : null);
      if (end === null || end - start < MIN_SEGMENT_S) continue;
      // A missing next chapter must never turn an opening or ad into a skip to the end.
      if (end > duration + 1 || end - start > (type === 'outro' ? 900 : 180)) continue;
      segments.push({ type, start, end, source: 'Chapter' });
    }
    return segments;
  }

  async function fetchChapters(url, chapters) {
    if (!/^https?:/.test(url || '')) return [];
    const ctrl = new AbortController();
    const timer = setTimeout(() => ctrl.abort(), 10000);
    try {
      const res = await fetch(url, { headers: { Range: 'bytes=0-' + (CHAPTER_BYTES - 1) }, signal: ctrl.signal });
      if (res.status !== 206) return []; // no range support: don't download the whole file
      return parseMkvChapters(await readBytes(res, CHAPTER_BYTES), chapters);
    } catch (_) {
      return []; // e.g. a host without CORS: keep the times as they are
    } finally {
      clearTimeout(timer);
      ctrl.abort();
    }
  }

  /**
   * TheIntroDB times often describe the streaming release. Disc releases can open with a
   * "previously on" recap that the streaming release lacks, so everything after it is late.
   * The file's chapters reveal that: the first one is the recap, and the credits chapter comes
   * later than the listed credits by about the same amount. Nothing moves unless both agree.
   */
  function alignToChapters(list, chapters, duration) {
    const near = (t, tol) => chapters.find((c) => Math.abs(c - t) <= tol);
    const votes = (type, from = list) => from.filter((s) => s.type === type && isPlausible(s, duration)).sort((x, y) => y.votes - x.votes)[0];
    let out = list;

    const recap = chapters[1];
    const credits = votes('outro');
    if (recap >= 20 && recap <= 75 && credits && near(credits.start, 5) === undefined) {
      // A boundary's new position, or undefined when no chapter confirms the move.
      const moved = (t) => near(t + recap - 5, 6);
      const outroStart = moved(credits.start);
      if (outroStart !== undefined) {
        const outroShift = outroStart - credits.start;
        out = list.map((s) => {
          if (!isPlausible(s, duration)) return s;
          let shift = 0;
          if (s.type === 'outro' || s.type === 'preview') shift = outroShift;
          else if (s.type === 'intro' && near(s.end, 5) === undefined) shift = (moved(s.end) || s.end) - s.end;
          if (!shift) return s;
          return Object.assign({}, s, { start: s.start + shift, end: s.end >= duration - 3 ? s.end : s.end + shift, shift });
        });
      }
    }

    // An intro at the very start is sometimes filed as "credits". Use it when a chapter has the same length.
    // It also replaces a listed intro that no chapter confirms and that has no more votes: those times are for another release.
    const misfiled = list.find((s) => s.type === 'outro' && s.start < 1 && s.end >= 30 && s.end <= 150);
    const intro = votes('intro', out);
    if (misfiled && (!intro || (intro.votes <= misfiled.votes && near(intro.end, 5) === undefined))) {
      const i = [0, 1].find((n) => Math.abs(chapters[n + 1] - chapters[n] - misfiled.end) <= 6);
      if (i !== undefined) {
        out = out.filter((s) => s.type !== 'intro')
          .concat({ type: 'intro', start: chapters[i], end: chapters[i + 1], source: misfiled.source, votes: misfiled.votes });
      }
    }
    return out;
  }

  /** Credits and previews belong in the second half of the file, intros and recaps in the first. */
  function isPlausible(s, duration) {
    if (s.source === 'Manual' || s.source === 'Imported') return true;
    if (s.type === 'commercial') return true;
    return s.type === 'outro' || s.type === 'preview' ? s.start >= duration / 2 : s.start < duration / 2;
  }

  /**
   * Per type, use the first source that has it: its entry with the most votes, plus any other
   * entry that doesn't overlap and has at least two votes (credits around a post-credits scene).
   */
  function mergeSegments(lists, duration) {
    const segs = [];
    const done = new Set();
    for (const list of lists) {
      const found = list
        .map((s) => Object.assign({}, s, { start: Math.max(0, Math.min(s.start, duration)), end: Math.max(0, Math.min(s.end, duration)), votes: s.votes || 1 }))
        .filter((s) => !done.has(s.type) && s.end - s.start >= MIN_SEGMENT_S && isPlausible(s, duration))
        .sort((a, b) => b.votes - a.votes);
      for (const s of found) {
        const same = segs.filter((o) => o.type === s.type);
        if (!same.length || ((['Chapter', 'Manual', 'Imported', 'Jellyfin'].includes(s.source) || s.votes >= 2) && same.every((o) => s.end <= o.start || s.start >= o.end))) segs.push(s);
        done.add(s.type);
      }
    }
    segs.sort((a, b) => a.start - b.start);
    for (const s of segs) {
      s.skipTo = s.end;
      // Credits followed directly by a preview: skipping credits also skips the preview.
      if (s.type === 'outro' && !s.inferred && asBool(settings.si_join) && settings.si_preview !== 'off') {
        for (const p of segs) if (p.type === 'preview' && p.start >= s.start && p.start - s.end <= 2) s.skipTo = Math.max(s.skipTo, p.end);
      }
      s.isTail = s.skipTo >= duration - 3;
    }
    return segs;
  }

  // Fill gaps in the usual timing sources using only the local Stremio service.
  const SCAN_STORE = 'skipintro.scans.v1';
  const AUDIO_MATCH = 'Repeated audio';
  const SAMPLE_RATE = 8000;

  async function pageReadServer(w) {
    const core = w.core?.getState ? w.core : w.services?.core?.transport;
    const ctx = await core?.getState('ctx');
    return ctx?.profile?.settings?.streamingServerUrl;
  }

  function localServer(value) {
    try {
      const u = new URL(value);
      if (!['http:', 'https:'].includes(u.protocol) || !['127.0.0.1', 'localhost', '[::1]'].includes(u.hostname)
          || u.username || u.password || u.pathname !== '/' || u.search || u.hash) return null;
      return u.origin;
    } catch (_) { return null; }
  }

  // Enforce the cap even on a chunked response or an incorrect Content-Length.
  async function readBytes(response, limit) {
    const reader = response.body?.getReader();
    if (!reader || Number(response.headers.get('content-length')) > limit) {
      await reader?.cancel();
      throw new Error('Unsupported response size');
    }
    const parts = [];
    let size = 0;
    for (;;) {
      const { value, done } = await reader.read();
      if (done) break;
      size += value.length;
      if (size > limit) {
        await reader.cancel();
        throw new Error('Scan byte limit');
      }
      parts.push(value);
    }
    const bytes = new Uint8Array(size);
    let pos = 0;
    for (const part of parts) { bytes.set(part, pos); pos += part.length; }
    return bytes;
  }

  // Three coarse values per tenth of a second. Retain no samples, titles or URLs.
  function audioPrint(samples) {
    const stride = SAMPLE_RATE / 10;
    const out = new Uint8Array(Math.floor(samples.length / stride) * 3);
    for (let i = 0, j = 0; j < out.length; i += stride, j += 3) {
      let energy = 0, fast = 0, slow = 0;
      for (let n = i + 4; n < i + stride; n++) {
        const s = samples[n];
        energy += s * s;
        fast += (s - samples[n - 1]) ** 2;
        slow += (s - samples[n - 4]) ** 2;
      }
      if (!(energy >= stride * 1e-6)) continue;
      out[j] = Math.min(255, Math.round(64 * Math.sqrt(fast / energy)));
      out[j + 1] = Math.min(255, Math.round(64 * Math.sqrt(slow / energy)));
      out[j + 2] = Math.max(1, Math.round(64 + 10 * Math.log10(energy / stride)));
    }
    return out;
  }

  // Compare different episodes at every offset. Reject silence, static tones, isolated
  // stings and runs without enough changes to distinguish them from background noise.
  async function repeatedAudio(a, b, signal) {
    const na = a.length / 3, nb = b.length / 3, min = 160;
    let best = null, lastYield = performance.now();
    for (let d = min - nb; d <= na - min; d++) {
      // Long openings can take several frames to compare. Keep playback controls responsive.
      if (d % 64 === 0 && performance.now() - lastYield > 6 && window.setTimeout) {
        await new Promise((resume) => window.setTimeout(resume, 0));
        if (signal?.aborted) return null;
        lastYield = performance.now();
      }
      const stop = Math.min(na, nb + d);
      let first = -1, last = -1, hits = 0, changes = 0, score = 0;
      for (let i = Math.max(0, d); i < stop; i++) {
        const x = i * 3, y = (i - d) * 3;
        const diff = Math.abs(a[x] - b[y]) + Math.abs(a[x + 1] - b[y + 1]);
        if (a[x + 2] && b[y + 2] && diff <= 15 && Math.abs(a[x + 2] - b[y + 2]) <= 10) {
          if (first < 0) first = i;
          if (last === i - 1 && i > first &&
              Math.abs(a[x] - a[x - 3]) + Math.abs(a[x + 1] - a[x - 2]) >= 18) changes++;
          last = i;
          hits++;
          score += 20 - diff;
          const length = i - first + 1;
          if (length >= min && hits >= length * .8 && changes >= length * .07 && score > (best?.score || 0)) {
            best = { start: first / 10, end: (last + 1) / 10, score };
          }
        } else {
          score -= 24;
          if (score <= 0 || i - last > 6) {
            first = -1;
            hits = changes = score = 0;
          }
        }
      }
    }
    return best;
  }

  async function scanGroup(q, info) {
    const key = ['imdb', 'tmdb', 'kitsu', 'mal', 'anilist'].find((name) => q[name]);
    const series = key ? key + ':' + q[key] : info.metaId;
    if (!series || !Number.isSafeInteger(q.episode) || q.episode < 0 || !window.crypto?.subtle) return null;
    const bytes = new TextEncoder().encode(series + ':' + (q.season ?? 'absolute'));
    const hash = await window.crypto.subtle.digest('SHA-256', bytes);
    return Array.from(new Uint8Array(hash, 0, 16), (b) => b.toString(16).padStart(2, '0')).join('');
  }

  function scanHistory() {
    try {
      const rows = JSON.parse(localStorage.getItem(SCAN_STORE) || '[]');
      const cutoff = Date.now() - 30 * 86400000;
      const keep = rows.slice(-16).filter((r) => r?.at > cutoff && r.at <= Date.now() && /^[0-9a-f]{32}$/.test(r.group)
        && Number.isSafeInteger(r.episode) && ['intro', 'outro'].every((k) =>
          !r[k] || (typeof r[k] === 'string' && r[k].length <= 7200 && /^[A-Za-z0-9+/]+$/.test(r[k]) && r[k].length % 4 === 0)));
      if (keep.length !== rows.length) localStorage.setItem(SCAN_STORE, JSON.stringify(keep));
      return keep;
    } catch (_) { return []; }
  }

  async function rememberAudio(group, episode, type, print, signal) {
    const rows = scanHistory();
    const same = (r) => r.group === group && r.episode === episode;
    const current = { ...rows.find(same), group, episode, at: Date.now(), [type]: btoa(String.fromCharCode(...print)) };
    const others = rows.filter((r) => !same(r));
    localStorage.setItem(SCAN_STORE, JSON.stringify([...others.slice(-15), current]));
    let best = null;
    for (const other of others.filter((r) => r.group === group && r[type]).slice(-2)) {
      const prior = Uint8Array.from(atob(other[type]), (c) => c.charCodeAt(0));
      const match = await repeatedAudio(print, prior, signal);
      if (signal?.aborted) return null;
      if (!match) continue;
      // If two episodes agree, limit the skip to their shared range.
      if (best && Math.abs(match.start - best.start) <= 1 && Math.abs(match.end - best.end) <= 1) {
        return { start: Math.max(match.start, best.start), end: Math.min(match.end, best.end), confirmed: true };
      }
      if (!best || match.score > best.score) best = match;
    }
    return best && { ...best, confirmed: false };
  }

  // Stremio's local HLS v2 service and fragment timing follow audio.plugin.js.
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

  // Find a sustained pause near a skip destination. Leave a little silence before the
  // next sound. A missing audio fragment (NaN) is never evidence of a pause.
  function quietEnd(samples, from, end) {
    const frame = SAMPLE_RATE / 50; // 20 ms
    let run = 0, nearest = end;
    const first = Math.max(0, Math.floor((end - from - 2.5) * 50));
    const stop = Math.min(Math.floor(samples.length / frame), Math.ceil((end - from + .6) * 50));
    for (let i = first; i < stop; i++) {
      let power = 0;
      for (let j = i * frame; j < (i + 1) * frame; j++) power += samples[j] ** 2;
      if (!Number.isFinite(power)) return end;
      if (power <= frame * 1e-5) { // -50 dBFS
        run++;
      } else {
        // At least 340 ms of quiet. Move back at most two seconds, never past more dialogue.
        const pause = from + i / 50;
        if (run >= 17 && pause - run / 50 <= end && pause >= end - 1.88) nearest = Math.min(end, pause - .12);
        run = 0;
      }
    }
    return run >= 17 && from + (stop - run) / 50 <= end ? end : nearest;
  }

  async function scanAudio(server, url, duration, windows, quiet, read, signal, accept) {
    const newSession = () => server + '/hlsv2/ssi' + Math.random().toString(36).slice(2);
    let session = newSession();
    const destroy = () => fetch(session + '/destroy', { credentials: 'omit', redirect: 'error', referrerPolicy: 'no-referrer' }).catch(() => {});
    const query = '?' + new URLSearchParams({ mediaURL: url, videoCodecs: 'h264', audioCodecs: 'aac', maxAudioChannels: '8' });
    const get = (path, limit) => read(session + '/audio0' + path + query, limit);
    try {
      // Stremio caches a failed probe per session. Retry only the first playlist request.
      const playlist = () => get('.m3u8', 1024 * 1024);
      const bytes = await playlist().catch(async error => {
        if (error.status !== 500 || signal.aborted) throw error;
        await new Promise(resolve => window.setTimeout(resolve, 400));
        if (signal.aborted) throw error;
        destroy();
        session = newSession();
        return playlist();
      });
      const list = new TextDecoder().decode(bytes);
      if (!list.includes('#EXT-X-ENDLIST')) throw new Error('Not a finite stream');
      const pieces = [];
      let time = 0;
      for (const m of list.matchAll(/#EXTINF:([\d.]+)[^\n]*\n[^\n]*?segment(\d+)\.m4s/g)) {
        const length = Number(m[1]);
        if (!(length > 0 && length <= 30) || pieces.length > 5000) throw new Error('Unsupported audio layout');
        pieces.push({ start: time, end: time + length, n: m[2] });
        time += length;
      }
      if (!pieces.length || Math.abs(time - duration) > 3) throw new Error('Different runtime');
      const init = await get('/init.mp4', 128 * 1024);
      const decoder = new OfflineAudioContext(1, 1, SAMPLE_RATE);
      for (const range of windows) {
        const { from, to } = range;
        const size = Math.round((to - from) * SAMPLE_RATE);
        const samples = range.type ? new Float32Array(size).fill(NaN) : null;
        const levels = quiet ? new Float32Array(size).fill(NaN) : null;
        const wanted = pieces.filter((p) => p.end > from && p.start < to);
        if (wanted.length > 42) throw new Error('Too many pieces');
        for (let i = 0; i < wanted.length; i += 6) {
          const parts = [];
          for (const p of wanted.slice(i, i + 6)) parts.push(await get('/segment' + p.n + '.m4s', 2 * 1024 * 1024));
          const start = mp4Start(init, parts[0]);
          const audio = await decoder.decodeAudioData(await new Blob([init, ...parts]).arrayBuffer());
          if (signal.aborted) return;
          const at = Math.round((start - from) * SAMPLE_RATE);
          for (let c = 0; c < (quiet ? audio.numberOfChannels : Math.min(audio.numberOfChannels, 2)); c++) {
            const channel = audio.getChannelData(c);
            const end = Math.min(channel.length, size - at);
            for (let j = Math.max(0, -at); j < end; j++) {
              if (samples && c < 2) samples[at + j] = c ? samples[at + j] + channel[j] : channel[j];
              // Check every channel. Opposite phases can cancel in a mix and dialogue may be in the center.
              if (levels) levels[at + j] = c ? Math.max(levels[at + j], Math.abs(channel[j])) : Math.abs(channel[j]);
            }
          }
        }
        await accept(range, samples, levels);
      }
    } finally {
      destroy();
    }
  }

  // Same conservative dark-background test as tools/scan_times.py.
  function creditFrame(pixels) {
    let dark = 0, lines = 0, first = -1, last = -1;
    for (let y = 0; y < 72; y++) {
      let low = 255, high = 0, edges = 0;
      for (let x = 0; x < 128; x++) {
        const i = y * 128 + x, v = pixels[i];
        if (v <= 28) dark++;
        if (x && Math.abs(v - pixels[i - 1]) >= 38) edges++;
        low = Math.min(low, v);
        high = Math.max(high, v);
      }
      if (high - low >= 55 && edges >= 8) {
        if (first < 0) first = y;
        last = y;
        lines++;
      }
    }
    return dark >= pixels.length * .85 && lines >= 5 && last - first >= 12;
  }

  async function scanCredits(server, url, duration, read) {
    const canvas = document.createElement('canvas');
    canvas.width = 128;
    canvas.height = 72;
    const ctx = canvas.getContext('2d', { willReadFrequently: true });
    const query = new URLSearchParams({ from: encodeURIComponent(url) });
    const step = Math.min(12, Math.max(8, Math.floor(duration / 25)));
    let end = 0, start = 0, count = 0;
    for (let i = 0; i < 14; i++) {
      const at = Math.floor(duration - 4 - i * step);
      if (at < duration / 2 || (!count && i >= 5)) break;
      query.set('at', at);
      const data = await read(server + '/thumb.jpg?' + query, 768 * 1024);
      const image = await createImageBitmap(new Blob([data], { type: 'image/jpeg' }));
      try { ctx.drawImage(image, 0, 0, 128, 72); } finally { image.close(); }
      const rgba = ctx.getImageData(0, 0, 128, 72).data;
      const gray = new Uint8Array(128 * 72);
      for (let j = 0; j < gray.length; j++) gray[j] = (rgba[j * 4] + 2 * rgba[j * 4 + 1] + rgba[j * 4 + 2]) / 4;
      if (creditFrame(gray)) {
        if (!count) end = at;
        start = at;
        count++;
      } else if (count >= 3) break;
      else count = 0;
    }
    // Keep both edges inside the confirmed run. Never auto-skip a visual guess.
    return count >= 3 ? { type: 'outro', start, end, source: 'Credit frames' } : null;
  }

  async function scanPlayback(info, duration, result, signal, frames, found, adjust) {
    const { ids } = result;
    const edits = readEdits(info, duration);
    if (!asBool(settings.si_scan) || edits.manualOnly || duration < 60 || !Number.isFinite(duration)
        || (ids.season === 0 && !asBool(settings.si_specials)) || !/^https?:\/\//i.test(info.streamUrl || '')) return '';
    const stream = new URL(info.streamUrl);
    if (stream.username || stream.password || stream.href.length > 8192) return '';
    const missing = (type) => settings['si_' + type] !== 'off' && !Object.hasOwn(edits, type)
      && !result.automatic?.some((s) => s.type === type);
    const types = ['intro', 'outro'].filter(missing);
    const quiet = asBool(settings.si_quiet);
    // Do not move manual, imported or paired timestamps. Never override a user offset.
    const cues = quiet && !frames ? (result.automatic || []).filter((s) =>
      ['Chapter', 'AniSkip', 'TheIntroDB', 'Subtitles'].includes(s.source) && s.end < duration - 3
      && settings['si_' + s.type] !== 'off' && !Object.hasOwn(edits, s.type)
      && !Number(settings['si_' + s.type + '_start']) && !Number(settings['si_' + s.type + '_end'])
      && s.skipTo === s.end).slice(0, 3) : [];
    if (frames ? !types.includes('outro') : !cues.length && (!types.length || !ids.isSeries)) return '';
    const server = localServer(await inPage(pageReadServer));
    if (!server || signal.aborted) return 'Scanning needs a local Stremio service.';
    let remaining = 12 * 1024 * 1024;
    const read = async (path, limit) => {
      if (signal.aborted || remaining <= 0) throw new Error('Scan stopped');
      const res = await fetch(path, { signal, redirect: 'error', credentials: 'omit', cache: 'no-store', referrerPolicy: 'no-referrer' });
      if (!res.ok) {
        await res.body?.cancel();
        throw Object.assign(new Error('Local service unavailable'), { status: res.status });
      }
      const bytes = await readBytes(res, Math.min(remaining, limit));
      remaining -= bytes.length;
      return bytes;
    };
    if (frames) {
      if (typeof createImageBitmap !== 'function') return '';
      const credits = await scanCredits(server, info.streamUrl, duration, read);
      if (credits && !signal.aborted) found(credits);
      return credits ? 'Found credits in the video.' : 'No clear credits found.';
    }
    const group = types.length ? await scanGroup(ids, info) : null;
    const windows = group ? types.map((type) => type === 'intro'
      ? { type, from: 0, to: Math.min(duration / 2, 180), cues: [] }
      : { type, from: Math.max(duration / 2, duration - 120), to: duration, cues: [] }) : [];
    // Reuse decoded samples when possible. Otherwise read only the pieces around the marker.
    for (const cue of cues) {
      const from = cue.end - 2.5, to = cue.end + .6;
      const range = windows.find((r) => r.from <= from && r.to >= to);
      if (range) range.cues.push(cue);
      else windows.push({ from, to, cues: [cue] });
    }
    if (!windows.length || typeof OfflineAudioContext === 'undefined' || signal.aborted) return '';
    let learned = false, matched = false, adjusted = false;
    await scanAudio(server, info.streamUrl, duration, windows, quiet, read, signal, async ({ type, from, cues }, samples, levels) => {
      if (signal.aborted) return;
      const refine = (s) => {
        const target = quietEnd(levels, from, s.end);
        if (target >= s.start + MIN_SEGMENT_S && target < s.end - .01) {
          adjust(s, target);
          adjusted = true;
        }
      };
      for (const cue of cues) refine(cue);
      if (!type) return;
      const print = audioPrint(samples);
      const match = await rememberAudio(group, ids.episode, type, print, signal);
      learned = true;
      // If the opening continues beyond our window, we don't know its end.
      if (!match || signal.aborted || (type === 'intro' && match.end >= print.length / 30 - .3)) return;
      matched = true;
      const cue = { type, start: from + match.start, end: from + match.end - .2, source: AUDIO_MATCH };
      if (quiet) refine(cue);
      found(cue);
    });
    if (adjusted) return 'Found a quiet pause near a skip time.';
    if (matched) return 'Local scan found a match.';
    return learned ? 'Saved a local fingerprint. Play another episode to compare.' : 'Kept the original skip times.';
  }

  async function resolveSegments(info, duration, onLocal) {
    const q = parseVideoId(info.videoId, info);
    if (q.season === 0 && !asBool(settings.si_specials)) return { segments: [], ids: q };
    const useAni = asBool(settings.si_aniskip);
    const useTidb = asBool(settings.si_tidb);
    const isAnimeNative = !!(q.kitsu || q.mal || q.anilist);

    const imported = libraryTimes(info, duration);
    const paired = pairing && !readEdits(info, duration).manualOnly;
    let live = paired ? null : { rows: [], status: pairing ? 'Manual edits only.' : '' };
    const combine = (chapters, online, anime) => {
      // An old import must not trigger a skip while the current timings are in flight.
      const library = live ? [live.rows, imported] : [];
      const detected = mergeSegments([chapterSegments(atoms, chapters, duration), ...library, ...online], duration);
      const automatic = withHints(detected, info.captionHints, duration, anime);
      const segments = applyEdits(automatic, readEdits(info, duration), duration);
      return { segments, automatic, detected, ids: q, anime, chapters, jellyfin: live?.status };
    };

    // TheIntroDB with ids we already have (in parallel with the anime map download).
    let tidbParams = null;
    if (q.imdb) tidbParams = q.isSeries ? { imdb_id: q.imdb, season: q.season, episode: q.episode } : { imdb_id: q.imdb };
    else if (q.tmdb) tidbParams = q.isSeries ? { tmdb_id: q.tmdb, season: q.season, episode: q.episode } : { tmdb_id: q.tmdb };
    const tidbPromise = useTidb && tidbParams ? fetchTheIntroDB(tidbParams, duration) : Promise.resolve([]);

    const needMap = (useAni && !String(info.videoId).startsWith('local:')) || (useTidb && isAnimeNative);
    const atoms = [];
    let starts = [];
    const livePromise = paired ? liveTimings(pairing, info, duration).then((result) => {
      live = result;
      if (live.rows.length || imported.length) onLocal?.(combine(starts, [], null));
    }) : null;
    // An opening can start before the anime list or timestamp service responds.
    const chaptersPromise = (asBool(settings.si_chapters) ? fetchChapters(info.streamUrl, atoms) : Promise.resolve([]))
      .then((chapters) => {
        starts = chapters;
        if (onLocal && (paired || needMap || (useTidb && tidbParams))) onLocal(combine(chapters, [], null));
        return chapters;
      });

    let anime = null;
    if (needMap) {
      const idx = await AnimeMap.load();
      anime = resolveAnime(idx, q);
    }

    const aniPromise = useAni && anime && anime.mal && anime.ep ? fetchAniSkip(anime.mal, anime.ep, duration) : Promise.resolve([]);
    let tidbAnimePromise = Promise.resolve([]);
    if (useTidb && !tidbParams && anime && anime.tvdb) {
      tidbAnimePromise = fetchTheIntroDB({ tvdb_id: anime.tvdb, season: anime.tvdbSeason, episode: anime.tvdbEpisode }, duration);
    }

    const [ani, tidb, tidbAnime, chapters] = await Promise.all([aniPromise, tidbPromise, tidbAnimePromise, chaptersPromise, livePromise]);
    const online = [ani, alignToChapters(tidb, chapters, duration), alignToChapters(tidbAnime, chapters, duration)];
    return { ...combine(chapters, online, anime), failed: !!(tidb.failed || tidbAnime.failed) };
  }

  // Keep only marker positions. The subtitle text never leaves this function.
  function captionHints(text, duration) {
    const hints = {};
    const lines = text.replace(/\r/g, '').split('\n');
    for (let i = 0; i < lines.length; i++) {
      const cue = lines[i].match(/^\s*((?:\d+:)?\d{1,2}:\d{2}[.,]\d{1,3})\s*-->/);
      const ass = !cue && lines[i].match(/^Dialogue:\s*[^,]*,(\d+:\d{2}:\d{2}\.\d+),(?:[^,]*,){7}(.*)$/i);
      if (!cue && !ass) continue;
      const t = (cue || ass)[1].replace(',', '.').split(':').reduce((n, p) => n * 60 + Number(p), 0);
      const line = (cue ? lines[i + 1] || '' : ass[2]).replace(/<[^>]*>|\{[^}]*\}/g, '').trim().replace(/^[-[(♪\s]+/, '');
      if (t <= 90 && /^(?:previously on\b|last time on\b|bisher bei\b|précédemment dans\b|anteriormente en\b|前回のあらすじ)/i.test(line)) hints.recap ??= t;
      if (t < duration / 2 && /^(?:opening (?:credits|theme)|intro music|theme song|オープニング)(?:\W|$)/i.test(line)) hints.opening ??= t;
      if (duration - t <= 120 && /^(?:next (?:time on|episode preview)\b|in der nächsten folge\b|dans le prochain épisode\b|en el próximo episodio\b|次回予告)/i.test(line)) hints.preview ??= t;
    }
    return hints;
  }

  function withHints(detected, hints, duration, anime) {
    const extra = [];
    const credits = detected.filter((s) => s.type === 'outro').at(-1);
    if (asBool(settings.si_captions) && hints) {
      const end = detected.find((s) => s.type === 'intro')?.start ?? hints.opening;
      if (end - hints.recap >= 15 && end - hints.recap <= 120) {
        extra.push({ type: 'recap', start: hints.recap, end, source: 'Subtitles' });
      }
      if (duration - hints.preview >= 5 && (!credits || hints.preview >= credits.end)) {
        extra.push({ type: 'preview', start: hints.preview, end: duration, source: 'Subtitles' });
      }
    }
    const tail = credits && duration - credits.end;
    if (anime && !credits?.inferred && asBool(settings.si_anime_tail) && tail >= 10 && tail <= 60 && !extra.some((s) => s.type === 'preview')) {
      extra.push({ type: 'preview', start: credits.end, end: duration, source: 'Estimated preview' });
    }
    return extra.length ? mergeSegments([detected, extra], duration) : detected;
  }

  async function onSubtitle(e) {
    const { info, video } = controller;
    const file = e.dataTransfer?.files?.[0];
    if (!asBool(settings.si_captions) || !info || !video || !file || file.size > 20 * 1024 * 1024 ||
        !/\.(?:srt|vtt|ass|ssa)$/i.test(file.name)) return;
    const request = info.captionRequest = (info.captionRequest || 0) + 1;
    try {
      const hints = captionHints(await file.text(), video.duration);
      if (info !== controller.info || video !== controller.video || request !== info.captionRequest) return;
      info.captionHints = hints;
      const result = controller.lastResult;
      if (!result?.detected) return;
      result.automatic = withHints(result.detected, hints, video.duration, result.anime);
      controller.segments = applyEdits(result.automatic, readEdits(info, video.duration), video.duration);
      refreshEditor();
      ui.hide();
    } catch (_) { /* An unreadable subtitle must not interrupt playback. */ }
  }

  const LIBRARY_KEY = 'skipintro.library.v1';
  const LIBRARY_LIMIT = 3000000;

  function parseLibrary(data, videoId, duration) {
    // A Jellyfin MediaSegments response refers to just the current item and uses 100 ns ticks.
    if (Array.isArray(data?.Items)) {
      const types = { Intro: 'intro', Outro: 'outro', Recap: 'recap', Preview: 'preview', Commercial: 'commercial' };
      const segments = data.Items.map((s) => ({
        type: types[s.Type], start: s.StartTicks / 1e7, end: s.EndTicks / 1e7,
      }));
      data = [{ id: videoId, duration, segments }];
    }
    if (!Array.isArray(data) || !data.length) throw new Error('Choose a non-empty timing file.');
    return data.map(({ id, duration, segments }) => {
      if (typeof id !== 'string' || !/^[\w:.-]{1,160}$/.test(id) || !Number.isFinite(duration) || duration <= 0 ||
          !Array.isArray(segments) || !segments.length || segments.length > 500) throw new Error('Invalid video or runtime.');
      const sorted = segments.map(({ type, start, end }) => ({ type, start, end })).sort((a, b) => a.start - b.start);
      for (const type of new Set(sorted.map((s) => s.type))) {
        if (!validRows(type, sorted.filter((s) => s.type === type), duration)) throw new Error('Invalid or overlapping times.');
      }
      return { id, duration, segments: sorted };
    });
  }

  function providerIds(info) {
    // Never translate direct links or anime add-ons with different episode numbering.
    const parts = /^(tt\d+|tmdb:\d+)(:\d+:\d+)?$/.exec(info.videoId);
    if (!parts) return [];
    const ids = [info.videoId];
    const alternate = parts[1].startsWith('tt') ? 'tmdb:' + info.tmdbId : info.imdbId;
    if (/^(tt\d+|tmdb:\d+)$/.test(alternate)) ids.push(alternate + (parts[2] || ''));
    return ids;
  }

  async function bridgeLookup(link, id) {
    const url = new URL(link);
    const privateHost = /^(?:localhost|127\.\d+\.\d+\.\d+|(?:10\.\d+|172\.(?:1[6-9]|2\d|3[01])|192\.168)\.\d+\.\d+)$/.test(url.hostname);
    if (link.length > 512 || url.username || url.password || url.search || url.pathname !== '/' ||
        !(url.protocol === 'https:' || (url.protocol === 'http:' && privateHost)) ||
        !/^#[a-f0-9]{64}$/.test(url.hash)) throw new Error('Invalid pairing details.');

    // Send an opaque identifier. Never send the key, stream URL or catalog ID.
    const { subtle } = window.crypto;
    const bytes = (text) => new TextEncoder().encode(text);
    const hex = (data) => Array.from(new Uint8Array(data), (b) => b.toString(16).padStart(2, '0')).join('');
    const key = await subtle.importKey('raw', bytes(url.hash.slice(1)), { name: 'HMAC', hash: 'SHA-256' }, false, ['sign', 'verify']);
    const token = hex(await subtle.sign('HMAC', key, bytes('id:' + id)));
    const nonce = hex(window.crypto.getRandomValues(new Uint8Array(16)));
    const ctrl = new AbortController();
    const timer = setTimeout(() => ctrl.abort(), 1800);
    try {
      const res = await fetch(url.origin + '/v1/' + token + '/' + nonce, {
        signal: ctrl.signal, credentials: 'omit', cache: 'no-store', redirect: 'error', referrerPolicy: 'no-referrer',
      });
      const size = Number(res.headers.get('content-length'));
      if (!res.ok || !Number.isSafeInteger(size) || size < 1 || size > 65536) throw new Error('Bridge unavailable.');
      const { proof, payload } = await res.json();
      if (!/^[0-9a-f]{64}$/.test(proof) || typeof payload !== 'string') throw new Error('Invalid response.');
      const signature = Uint8Array.from(proof.match(/../g), (pair) => parseInt(pair, 16));
      if (!await subtle.verify('HMAC', key, signature, bytes('reply:' + token + ':' + nonce + ':' + payload))) {
        throw new Error('Could not verify timings.');
      }
      return JSON.parse(payload);
    } finally {
      clearTimeout(timer);
    }
  }

  async function liveTimings(link, info, duration) {
    try {
      for (const id of providerIds(info)) {
        const entries = await bridgeLookup(link, id);
        const matches = entries.filter((e) => Number.isFinite(e.duration) && Math.abs(e.duration - duration) <= 1);
        if (matches.length > 1) break;
        if (!matches.length) continue;
        const rows = parseLibrary([{ ...matches[0], id }])[0].segments.map((s) => ({ ...s, source: 'Jellyfin' }));
        return { rows, status: 'Matched this video.' };
      }
      return { rows: [], status: 'No unique match for this cut.' };
    } catch (_) {
      return { rows: [], status: 'Timings unavailable. Other sources still work.' };
    }
  }

  function libraryTimes(info, duration) {
    try {
      const entries = JSON.parse(localStorage.getItem(LIBRARY_KEY) || '[]');
      const matches = (id) => entries.filter((e) => e.id === id && Math.abs(e.duration - duration) <= 1);
      let candidates = matches(info.videoId);
      if (!candidates.length) {
        const alternate = providerIds(info)[1];
        if (alternate) candidates = matches(alternate);
      }
      if (candidates.length !== 1) return []; // Avoid guessing between different cuts.
      return parseLibrary(candidates)[0].segments.map((s) => ({ ...s, source: 'Imported' }));
    } catch (_) { return []; }
  }

  // A local edit replaces only its category for this episode and runtime. An empty list mutes that category.
  const editKey = (info, duration) => 'skipintro.edits.' + info.videoId + '/' + Math.round(duration);
  function readEdits(info, duration) {
    try {
      const saved = JSON.parse(localStorage.getItem(editKey(info, duration)));
      if (saved && Object.entries(saved).every(([type, rows]) =>
        type === 'manualOnly' ? typeof rows === 'boolean' : validRows(type, rows, duration))) return saved;
    } catch (_) { /* Storage may be disabled. */ }
    return {};
  }

  function validRows(type, rows, duration) {
    return Object.hasOwn(LABELS, type) && Array.isArray(rows) && rows.length <= 100 &&
      rows.every((r, i) => r && Number.isFinite(r.start) && Number.isFinite(r.end) && r.start >= 0 &&
        r.end <= duration && r.end - r.start >= MIN_SEGMENT_S && (!i || rows[i - 1].end <= r.start));
  }

  function editedSegments(automatic, { manualOnly, ...edits }, duration) {
    const manual = Object.entries(edits).flatMap(([type, rows]) => rows.map(({ start, end }) => ({ type, start, end, source: 'Manual' })));
    const keep = manualOnly ? [] : automatic.filter((s) => !Object.hasOwn(edits, s.type));
    return mergeSegments([manual, keep], duration);
  }

  function applyEdits(automatic, edits, duration) {
    return adjustTimes(editedSegments(automatic, edits, duration), duration);
  }

  function adjustTimes(segments, duration) {
    return segments.map((s, i) => {
      if (s.inferred || s.source === 'Manual' || (s.type !== 'intro' && s.type !== 'outro')) return s;
      const offset = (edge) => Math.max(-5, Math.min(5, Number(settings['si_' + s.type + '_' + edge]) || 0));
      const start = Math.max(0, s.start + offset('start'));
      const next = segments[i + 1];
      const limit = next && next.start >= s.end ? next.start : duration;
      const end = Math.min(limit, s.end + offset('end'));
      if (end - start < MIN_SEGMENT_S) return s;
      const skipTo = s.skipTo > s.end ? s.skipTo : end;
      return { ...s, start, end, skipTo, isTail: skipTo >= duration - 3 };
    });
  }

  // ---------------------------------------------------------------------------
  // Netflix-style UI
  // ---------------------------------------------------------------------------

  const STYLE = `
#si-settings{border:0;background:transparent;color:inherit;cursor:pointer;padding:.5em;display:flex;align-items:center;font-size:1.4em}
#si-options{margin:auto;color:#fafafa;background:#17151f;max-height:78vh;width:min(36rem,92vw);padding:0;border:1px solid #554f68;border-radius:1rem;overflow:auto;font:16px/1.4 system-ui;box-shadow:0 12px 48px #0008}
#si-options::backdrop{background:#09071180}
#si-options header,#si-options label{display:flex;align-items:center;justify-content:space-between;gap:1rem;padding:.7rem 1.2rem;border-bottom:1px solid #ffffff1c}
#si-options header{position:sticky;top:0;background:#231e31;z-index:1;font-size:1.2em}
#si-options button,#si-options select,#si-options input{background:#312c42;color:inherit;border:1px solid #655e77;border-radius:.45rem;padding:.45em .6em;max-width:52%;font:inherit;accent-color:#a38bff}
#si-options button,#si-options select{cursor:pointer}
#si-options header button{background:#7253cc}
#si-options input[type=checkbox]{width:1.2em;height:1.2em}
#si-options :focus-visible,#si-settings:focus-visible{outline:2px solid #d0c0ff;outline-offset:3px}
#si-options [role=status]:not(:empty){padding:.75rem 1.2rem;color:#ffd98e}
#si-options details{padding:.9rem 1.2rem;background:#201d29}
#si-options summary{cursor:pointer;font-weight:600}
#si-options .si-row{display:flex;gap:.45rem;align-items:center;flex-wrap:wrap;margin:.65rem 0}
#si-options .si-row input{width:6.25rem}
#si-options .si-row input[type=password]{width:auto;flex:1;min-width:9rem;max-width:100%}
#si-options .si-row small{color:#c1bad4}
#skipintro-root{position:absolute;right:4.5%;bottom:4.5rem;z-index:2147483000;display:flex;gap:.8em;align-items:center;
  pointer-events:none;opacity:0;visibility:hidden;transform:translateY(8px) scale(.98);transform-origin:bottom right;
  transition:opacity .18s ease,transform .28s cubic-bezier(.2,.8,.2,1),bottom .24s ease,visibility 0s .18s;
  font-family:system-ui,"Segoe UI",Roboto,Ubuntu,Arial,sans-serif;font-size:clamp(14px,1.15vw,22px)}
#skipintro-root.si-fixed{position:fixed}
#skipintro-root.si-visible{opacity:1;transform:none;pointer-events:auto;visibility:visible;transition-delay:0s}
#skipintro-root.si-raised{bottom:9rem}
#skipintro-root .si-btn{position:relative;overflow:hidden;display:inline-flex;align-items:center;justify-content:center;
  min-height:44px;gap:.48em;margin:0;padding:.82em 1.28em;border:1px solid transparent;border-radius:.85em;
  font:inherit;font-weight:600;line-height:1.1;cursor:pointer;white-space:nowrap;box-sizing:border-box;
  -webkit-font-smoothing:antialiased;box-shadow:0 4px 16px rgba(0,0,0,.25);
  transition:background-color .18s ease,border-color .18s ease,transform .2s cubic-bezier(.2,.8,.2,1)}
#skipintro-root .si-ghost{color:#fff;background:rgba(19,18,30,.86);border-color:rgba(255,255,255,.46)}
#skipintro-root .si-primary{color:#171423;background:#faf9ff}
#skipintro-root .si-ghost:hover{background:#322e46;border-color:rgba(255,255,255,.8)}
#skipintro-root .si-primary:hover{background:#ebe5ff}
#skipintro-root .si-btn:focus-visible{outline:3px solid #c8b5ff;outline-offset:3px;box-shadow:0 0 0 4px #171423}
#skipintro-root .si-btn:active{transform:scale(.97);transition-duration:.09s}
#skipintro-root .si-fill{position:absolute;left:.9em;right:.9em;bottom:.25em;height:3px;pointer-events:none;
  border-radius:4px;background:#c5aeff;transform:scaleX(0);transform-origin:left}
#skipintro-root .si-primary .si-fill{background:#7242cd}
#skipintro-root .si-label,#skipintro-root .si-icon{position:relative;z-index:1}
#skipintro-root .si-icon{width:1.16em;height:1.16em;flex:none}
#skipintro-toast{position:absolute;left:50%;top:12%;z-index:2147483000;transform:translate(-50%,-6px);opacity:0;visibility:hidden;pointer-events:none;
  padding:.65em 1.1em;min-height:44px;border:1px solid rgba(255,255,255,.25);border-radius:.85em;background:rgba(19,18,30,.92);color:#fff;font:600 clamp(13px,1vw,18px) system-ui,"Segoe UI",Roboto,Arial,sans-serif;
  transition:opacity .25s ease,transform .25s ease}
#skipintro-toast.si-fixed{position:fixed}
#skipintro-toast.si-visible{opacity:1;visibility:visible;transform:translate(-50%,0);pointer-events:auto;cursor:pointer}
#skipintro-toast:hover{background:#39334e}
#skipintro-toast:focus-visible{outline:3px solid #fff;outline-offset:3px}
#skipintro-toast span{margin-inline-start:.75em;color:#d8caff;text-decoration:underline;text-underline-offset:.2em}
@media (prefers-reduced-motion:reduce){
  #skipintro-root,#skipintro-root .si-btn,#skipintro-root .si-btn:active,#skipintro-toast{transition:none;transform:none}
  #skipintro-toast,#skipintro-toast.si-visible{transform:translateX(-50%)}
}
`;

  function refreshEditor() {
    document.getElementById('si-options')?.dispatchEvent(new CustomEvent('si-times'));
  }

  function segmentEditor(status) {
    const { info, video } = controller;
    if (!info || !video || !Number.isFinite(video.duration)) return;
    const duration = video.duration;
    const key = editKey(info, duration);
    let edits = readEdits(info, duration);
    const box = document.createElement('details');
    box.innerHTML = '<summary>Edit skip times</summary><p>Seconds from the start. Changes stay on this device for this cut.</p>' +
      '<label>Only use my edits for this video<input type="checkbox"></label>' +
      '<div class="si-row"><select aria-label="Segment type"></select><button type="button">Restore automatic</button></div><div class="si-rows"></div>' +
      '<div class="si-row"><button type="button" class="si-rescan">Rescan</button><small></small></div>';
    status.after(box);
    const select = box.querySelector('select');
    const manualOnly = box.querySelector('input[type=checkbox]');
    manualOnly.checked = !!edits.manualOnly;
    for (const type of Object.keys(LABELS)) select.add(new Option(LABELS[type].replace('Skip ', ''), type));
    const rows = box.querySelector('.si-rows');
    let dirty = false;
    rows.oninput = () => { dirty = true; };
    const report = box.querySelector('.si-rescan + small');
    const current = () => controller.info && controller.video === video && editKey(controller.info, video.duration) === key;
    const files = document.createElement('div');
    files.className = 'si-row';
    files.innerHTML = '<button type="button">Import timings</button><input type="file" accept=".json" hidden>' +
      '<button type="button">Export video</button><button type="button">Clear imports</button>';
    box.append(files);
    const [choose, input, download, clear] = files.children;
    choose.onclick = () => input.click();
    input.onchange = async () => {
      const file = input.files[0];
      input.value = '';
      if (!file) return;
      try {
        if (file.size > LIBRARY_LIMIT) throw new Error('Import a file of 3 MB or less.');
        const items = parseLibrary(JSON.parse(await file.text()), info.videoId, duration);
        if (!current()) throw new Error('Reopen settings for the new video.');
        const previous = JSON.parse(localStorage.getItem(LIBRARY_KEY) || '[]');
        const keys = new Set(items.map((e) => e.id + '/' + Math.round(e.duration)));
        const keep = previous.filter((e) => !keys.has(e.id + '/' + Math.round(e.duration)));
        const json = JSON.stringify(keep.concat(items));
        if (json.length > LIBRARY_LIMIT) throw new Error('Clear old imports before adding this library.');
        localStorage.setItem(LIBRARY_KEY, json);
        status.textContent = 'Imported ' + items.length + ' video(s). Local edits still take priority.';
        await controller.load(info, duration);
      } catch (e) { status.textContent = 'Could not import. ' + e.message; }
    };
    download.onclick = () => {
      if (!current() || !controller.segments.length) { status.textContent = 'No times to export.'; return; }
      // Export the marker boundaries before playback preferences move them.
      const segments = editedSegments(controller.lastResult?.automatic || [], edits, duration);
      let json;
      try { json = JSON.stringify(parseLibrary([{ id: info.videoId, duration, segments }]), null, 2); }
      catch (_) { status.textContent = 'This video ID or its timings cannot be exported.'; return; }
      const link = document.createElement('a');
      link.download = 'skip-times.json';
      link.href = URL.createObjectURL(new Blob([json], { type: 'application/json' }));
      link.click();
      setTimeout(() => URL.revokeObjectURL(link.href), 1000);
    };
    clear.onclick = async () => {
      if (!current() || !window.confirm('Clear all imported timings on this device? Manual edits will stay.')) return;
      try { localStorage.removeItem(LIBRARY_KEY); }
      catch (_) { status.textContent = 'Could not clear imports. Storage is unavailable.'; return; }
      status.textContent = 'Imported times cleared.';
      await controller.load(info, duration);
    };
    const save = (next) => {
      if (!current()) { status.textContent = 'The video changed. Reopen skip settings.'; return; }
      try {
        if (Object.keys(next).length) localStorage.setItem(key, JSON.stringify(next));
        else localStorage.removeItem(key);
      } catch (_) { status.textContent = 'Storage is full or unavailable. No changes were saved.'; return; }
      edits = next;
      controller.segments = applyEdits(controller.lastResult?.automatic || [], edits, duration);
      controller.dismissed.clear();
      status.textContent = 'Saved.';
      render();
    };
    const render = () => {
      dirty = false;
      const type = select.value;
      const list = edits[type] ?? (edits.manualOnly ? [] : controller.lastResult?.automatic?.filter((s) => s.type === type) ?? []);
      rows.replaceChildren();
      report.textContent = edits.manualOnly ? 'Manual only' : controller.loading ? 'Searching…' : Object.hasOwn(edits, type) ? (list.length ? 'Manual' : 'Hidden') : 'Automatic';
      for (let i = 0; i <= list.length; i++) {
        const row = document.createElement('div');
        row.className = 'si-row';
        const fields = ['start', 'end'].map((edge) => {
          const input = document.createElement('input');
          input.type = 'number';
          input.step = 'any';
          input.min = '0';
          input.max = String(duration);
          input.placeholder = edge;
          input.setAttribute('aria-label', edge + ' seconds');
          if (list[i]) input.value = String(list[i][edge]);
          const now = document.createElement('button');
          now.type = 'button';
          now.textContent = 'Now';
          now.setAttribute('aria-label', 'Use playback time for ' + edge);
          now.onclick = () => { dirty = true; input.value = String(Math.round(video.time * 1000) / 1000); };
          row.append(input, now);
          return input;
        });
        const commit = document.createElement('button');
        commit.type = 'button';
        commit.textContent = list[i] ? 'Save' : 'Add';
        commit.onclick = () => {
          const next = list.map(({ start, end }) => ({ start, end }));
          next[i] = { start: fields[0].valueAsNumber, end: fields[1].valueAsNumber };
          next.sort((a, b) => a.start - b.start);
          if (!validRows(type, next, duration)) {
            status.textContent = 'Enter a range of at least 3 seconds inside the video. Ranges of the same type cannot overlap.';
            return;
          }
          save({ ...edits, [type]: next });
        };
        row.append(commit);
        if (list[i]) {
          const remove = document.createElement('button');
          remove.type = 'button';
          remove.textContent = 'Remove';
          remove.onclick = () => save({ ...edits, [type]: list.filter((_, j) => i !== j).map(({ start, end }) => ({ start, end })) });
          const source = document.createElement('small');
          source.textContent = list[i].source || 'Manual';
          row.append(remove, source);
        }
        rows.append(row);
      }
    };
    select.onchange = render;
    manualOnly.onchange = () => {
      const next = { ...edits };
      if (manualOnly.checked) next.manualOnly = true;
      else delete next.manualOnly;
      save(next);
      manualOnly.checked = !!edits.manualOnly;
      if (manualOnly.checked) controller.stopScan();
      else if (current() && (pairing || asBool(settings.si_scan))) controller.load(info, duration);
    };
    box.ontoggle = () => { if (box.open) render(); };
    box.querySelector('button').onclick = () => {
      const next = { ...edits };
      delete next[select.value];
      save(next);
    };
    box.querySelector('.si-rescan').onclick = async () => {
      if (!current() || controller.loading) return;
      report.textContent = 'Searching…';
      await controller.load(info, duration);
    };
    return () => {
      if (!current()) { box.remove(); return false; }
      if (box.open && !dirty) render();
      else if (!controller.loading && dirty) report.textContent = 'Unsaved changes';
      return true;
    };
  }

  function jellyfinSettings(form) {
    const box = document.createElement('details');
    box.innerHTML = '<summary>Automatic Jellyfin timings</summary>' +
      '<p>Use a private timing bridge. Never enter a Jellyfin password or API key.</p>' +
      '<div class="si-row"><input type="password" autocomplete="off" aria-label="Bridge pairing details" placeholder="Paste pairing details" maxlength="512">' +
      '<button type="button">Connect</button></div><small aria-live="polite"></small>';
    form.append(box);
    const input = box.querySelector('input');
    const button = box.querySelector('button');
    const status = box.querySelector('small');
    const render = () => {
      input.hidden = !!pairing;
      button.textContent = pairing ? 'Disconnect' : 'Connect';
      status.textContent = pairing ? 'Connected. ' + (controller.lastResult?.jellyfin || 'Waiting for timings.') : 'Not connected.';
    };
    form.closest('dialog').addEventListener('si-times', () => { if (!button.disabled) render(); });
    render();
    button.onclick = async () => {
      const link = pairing ? '' : input.value.trim();
      if (!pairing && !link) { input.focus(); return; }
      button.disabled = true;
      status.textContent = link ? 'Checking connection…' : 'Disconnecting…';
      try {
        if (link) await bridgeLookup(link, 'check');
        if (!box.isConnected) return;
        await saveSetting(PAIR_KEY, link);
        pairing = link;
        input.value = '';
        controller.lastResult = null;
        controller.segments = [];
        button.disabled = false;
        render();
        const { info, video } = controller;
        if (info && Number.isFinite(video?.duration)) controller.load(info, video.duration);
      } catch (_) {
        status.textContent = link ? 'Could not connect. Check your pairing details and network access.' : 'Could not disconnect.';
      } finally {
        button.disabled = false;
      }
    };
  }

  function openSettings() {
    if (document.getElementById('si-options')) return;
    ui.ensure(controller.findContainer());
    const dialog = document.createElement('dialog');
    dialog.id = 'si-options';
    dialog.setAttribute('aria-labelledby', 'si-title');
    dialog.innerHTML = '<form method="dialog"><header><strong id="si-title">Skip settings</strong><button type="submit">Done</button></header><div role="status"></div></form>';
    const form = dialog.querySelector('form');
    form.noValidate = true;
    const status = form.querySelector('[role=status]');
    let updateEditor = segmentEditor(status);
    dialog.addEventListener('si-times', () => {
      if (!updateEditor?.()) updateEditor = segmentEditor(status);
    });
    jellyfinSettings(form);
    const scan = document.createElement('details');
    scan.innerHTML = '<summary>Local scans</summary><p>Stremio can read extra data from the playing stream. It keeps short audio fingerprints for up to 16 episodes on this device for 30 days. Auto skips repeated audio when there is time to undo. Credits found from images always wait for a click.</p>' +
      '<p aria-live="polite"></p><button type="button">Clear scan history</button>';
    const scanStatus = scan.querySelector('p[aria-live]');
    const showScan = () => { scanStatus.textContent = controller.scanStatus || (asBool(settings.si_scan) ? 'No scan needed yet.' : 'Scanning is off.'); };
    showScan();
    dialog.addEventListener('si-times', showScan);
    scan.querySelector('button').onclick = () => {
      controller.stopScan();
      try {
        localStorage.removeItem(SCAN_STORE);
        scanStatus.textContent = 'History cleared.';
      } catch (_) { scanStatus.textContent = 'Storage is unavailable.'; }
    };
    form.append(scan);
    for (const s of SETTINGS_SCHEMA) {
      if (s.type === 'input') continue; // Do not put API keys in the player.
      const label = document.createElement('label');
      label.textContent = s.label;
      const input = document.createElement(s.type === 'toggle' ? 'input' : 'select');
      input.name = s.key;
      if (s.type === 'toggle') {
        input.type = 'checkbox';
        input.checked = asBool(settings[s.key]);
      } else {
        for (const { label, value } of s.options) input.add(new Option(label, value));
        input.value = settings[s.key];
      }
      input.onchange = async () => {
        const value = input.type === 'checkbox' ? input.checked : input.value;
        setSetting(s.key, value);
        onSettingsChanged();
        try {
          await saveSetting(s.key, value);
        } catch (_) { status.textContent = 'This setting only applies until you reload.'; }
      };
      label.append(input);
      form.append(label);
    }
    for (const name of ['click', 'keydown', 'keyup', 'wheel', 'pointerdown', 'mousedown', 'dblclick']) {
      dialog.addEventListener(name, (e) => e.stopPropagation());
    }
    dialog.onclose = () => dialog.remove();
    (controller.findContainer() || document.body).append(dialog);
    ui.hide();
    dialog.showModal();
  }

  function settingsButton() {
    const bar = document.querySelector('[class*="control-bar-buttons-menu-container"]');
    if (!bar || bar.querySelector('#si-settings')) return;
    ui.ensure(controller.findContainer());
    const button = document.createElement('button');
    button.type = 'button';
    button.id = 'si-settings';
    button.title = 'Skip settings';
    button.setAttribute('aria-label', button.title);
    button.setAttribute('aria-haspopup', 'dialog');
    button.innerHTML = ICONS.skip;
    button.onclick = (e) => { e.stopPropagation(); openSettings(); };
    bar.prepend(button);
  }

  const ICONS = {
    play: '<svg class="si-icon" viewBox="0 0 24 24" aria-hidden="true"><path fill="currentColor" d="M6 4l15 8-15 8z"/></svg>',
    skip: '<svg class="si-icon" viewBox="0 0 24 24" aria-hidden="true"><path fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round" d="m5 5 7 7-7 7m8-14 7 7-7 7"/></svg>',
  };

  const ui = {
    root: null,
    toastEl: null,
    renderedId: null,
    countdownTimer: null,
    primary: null,

    ensure(container) {
      if (!document.getElementById('skipintro-style')) {
        const st = document.createElement('style');
        st.id = 'skipintro-style';
        st.textContent = STYLE;
        (document.head || document.documentElement).appendChild(st);
      }
      const host = container || document.body;
      if (!this.root) {
        this.root = document.createElement('div');
        this.root.id = 'skipintro-root';
        this.root.setAttribute('role', 'group');
        this.root.setAttribute('aria-label', 'Skip');
      }
      if (!this.toastEl) {
        this.toastEl = document.createElement('button');
        this.toastEl.id = 'skipintro-toast';
        this.toastEl.type = 'button';
        this.toastEl.disabled = true;
        // Keep clicks from reaching the player (which would toggle pause).
        for (const el of [this.root, this.toastEl]) {
          for (const ev of ['click', 'mousedown', 'mouseup', 'dblclick', 'pointerdown']) el.addEventListener(ev, (e) => e.stopPropagation());
        }
      }
      for (const el of [this.root, this.toastEl]) {
        if (el.parentNode !== host) host.appendChild(el);
        el.classList.toggle('si-fixed', !container);
      }
    },

    /** spec: { id, buttons: [{ label, kind: 'ghost'|'primary', icon, countdown, onClick }] } */
    show(spec, container) {
      this.ensure(container);
      if (this.renderedId !== spec.id) {
        this.clearCountdown();
        this.root.textContent = '';
        this.primary = null;
        for (const b of spec.buttons) {
          const btn = document.createElement('button');
          btn.type = 'button';
          btn.className = 'si-btn ' + (b.kind === 'primary' ? 'si-primary' : 'si-ghost');
          btn.innerHTML = '<span class="si-fill"></span>' + (b.icon ? ICONS[b.icon] : '') + '<span class="si-label"></span>';
          btn.querySelector('.si-label').textContent = b.label;
          btn.addEventListener('click', (e) => {
            e.preventDefault();
            this.clearCountdown();
            b.onClick();
          });
          this.root.appendChild(btn);
          if (b.isDefault || !this.primary) this.primary = btn;
          if (b.countdown !== undefined && b.countdown !== null) this.startCountdown(btn, b.countdown, b.onClick);
        }
        this.renderedId = spec.id;
      }
      this.root.classList.add('si-visible');
    },

    startCountdown(btn, seconds, action) {
      const fill = btn.querySelector('.si-fill');
      fill.style.transition = 'none';
      fill.style.transform = 'scaleX(0)';
      void fill.offsetWidth; // restart transition
      const reduced = window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;
      fill.style.transition = 'transform ' + seconds + 's ' + (reduced ? 'steps(' + seconds + ', end)' : 'linear');
      fill.style.transform = 'scaleX(1)';
      this.countdownTimer = setTimeout(() => {
        this.countdownTimer = null;
        action();
      }, seconds * 1000);
    },

    hasCountdown() {
      return this.countdownTimer !== null;
    },

    clearCountdown() {
      if (this.countdownTimer) clearTimeout(this.countdownTimer);
      this.countdownTimer = null;
      if (this.root) {
        for (const f of this.root.querySelectorAll('.si-fill')) {
          f.style.transition = 'none';
          f.style.transform = 'scaleX(0)';
        }
      }
    },

    setRaised(raised) {
      if (this.root) this.root.classList.toggle('si-raised', !!raised);
    },

    isVisible() {
      return !!(this.root && this.root.classList.contains('si-visible') && this.root.isConnected);
    },

    hide() {
      this.clearCountdown();
      this.renderedId = null;
      this.primary = null;
      if (this.root) this.root.classList.remove('si-visible');
    },

    offerUndo(text, container, restore) {
      this.ensure(container);
      this.toastEl.textContent = text || 'Undo skip';
      if (text) {
        const action = document.createElement('span');
        action.textContent = 'Undo skip';
        this.toastEl.appendChild(action);
      }
      this.toastEl.disabled = false;
      this.toastEl.onclick = restore;
      this.toastEl.classList.add('si-visible');
    },

    hideUndo() {
      if (!this.toastEl) return;
      this.toastEl.classList.remove('si-visible');
      this.toastEl.disabled = true;
      this.toastEl.onclick = null;
    },
  };

  // ---------------------------------------------------------------------------
  // Controller: follows the player, loads segments, drives the UI.
  // ---------------------------------------------------------------------------

  const LABELS = { intro: 'Skip Intro', recap: 'Skip Recap', outro: 'Skip Credits', preview: 'Skip Preview', commercial: 'Skip Ad' };
  const SKIPPED = { intro: 'Intro skipped', recap: 'Recap skipped', outro: 'Credits skipped', preview: 'Preview skipped', commercial: 'Ad skipped' };
  const MODE_KEY = { intro: 'si_intro', recap: 'si_recap', outro: 'si_outro', preview: 'si_preview', commercial: 'si_commercial' };

  const cueKey = (s) => [s.source, s.type, s.start, s.end].join('/');

  const controller = {
    video: null, // current player (see createHtmlPlayer / mpvPlayer)
    key: null,
    info: null,
    reqId: 0,
    loading: false,
    segments: [],
    lastResult: null,
    scan: null,
    scanStatus: '',
    scanned: [],
    quietEnds: new Map(),
    checkedCredits: false,
    lastInfoPoll: 0,
    infoPolling: false,
    handled: new Set(), // segments already skipped/auto-skipped (no auto-skip again)
    dismissed: new Set(), // "Watch Credits" pressed
    autoCancelled: new Set(), // countdown interrupted (pause / seek)
    visibleSince: 0,
    visibleId: null,
    undo: null,

    findContainer() {
      return document.querySelector('[class*="player-container"]');
    },

    findPlayer() {
      const c = this.findContainer();
      const el = (c && c.querySelector('video')) || document.querySelector('video');
      if (el) return this.video && this.video.el === el ? this.video : createHtmlPlayer(el);
      MpvBridge.install();
      if (MpvBridge.available() && (MpvBridge.props.path || typeof MpvBridge.props['time-pos'] === 'number')) return mpvPlayer;
      return null;
    },

    onPlayerRoute() {
      return /^#\/player\//.test(location.hash) || !!this.findContainer();
    },

    reset() {
      this.clearUndo();
      this.stopScan();
      this.reqId++;
      this.key = null;
      this.info = null;
      this.segments = [];
      this.lastResult = null;
      this.loading = false;
      this.handled.clear();
      this.dismissed.clear();
      this.autoCancelled.clear();
      this.visibleId = null;
      ui.hide();
    },

    attach(player) {
      this.clearUndo();
      if (this.video) this.video.unbind(this.onTime, this.onSeek);
      this.video = player;
      if (player) player.bind(this.onTime, this.onSeek);
    },

    onTime: () => controller.update(),
    onSeek: () => {
      controller.visibleId = null;
      if (controller.undo && Math.abs(controller.video.time - controller.undo.target) > .5) controller.clearUndo();
      // Seeking during a countdown cancels the auto action for that segment.
      if (ui.hasCountdown() && ui.renderedId) {
        controller.autoCancelled.add(ui.renderedId.split('#')[0]);
        ui.hide();
      }
      controller.update();
    },

    tick() {
      const onRoute = this.onPlayerRoute();
      if (onRoute) settingsButton();
      const video = onRoute ? this.findPlayer() : null;
      if (!video) {
        if (this.key || this.video) {
          this.reset();
          this.attach(null);
        }
        if (!onRoute) MpvBridge.install();
        return;
      }
      if (video !== this.video) this.attach(video);
      const now = Date.now();
      if (now - this.lastInfoPoll > INFO_POLL_MS && !this.infoPolling) {
        this.lastInfoPoll = now;
        this.pollInfo();
      }
      // Defer thumbnail seeks until the last part of playback.
      if (this.key && this.lastResult && !this.loading && !this.scan && !this.checkedCredits &&
          video.time >= Math.max(video.duration / 2, video.duration - 600)) this.scanLocal(true);
      this.update();
    },

    async pollInfo() {
      this.infoPolling = true;
      try {
        const info = await inPage(pageReadPlayer);
        if (!info || !info.videoId) return;
        const video = this.video;
        const key = info.videoId + '|' + (video ? video.key : '');
        if (this.info) this.info.hasNext = info.hasNext;
        if (video && video.kind === 'mpv') mpvPlayer.fallbackDuration = info.duration;
        if (key === this.key && (!info.streamUrl || this.info?.streamUrl === info.streamUrl)) return;
        const duration = video ? video.duration : NaN;
        if (!Number.isFinite(duration) || duration <= 0) return; // wait for metadata
        this.reset();
        this.key = key;
        this.info = info;
        this.load(info, duration);
      } finally {
        this.infoPolling = false;
      }
    },

    stopScan() {
      this.scan?.abort();
      this.scan = null;
      this.scanned = [];
      this.quietEnds.clear();
      this.checkedCredits = false;
      this.scanStatus = '';
    },

    includeScans(info, duration) {
      const result = this.lastResult;
      if (!this.scanned.length || !result?.detected) return;
      result.detected = mergeSegments([result.detected, this.scanned], duration);
      result.automatic = withHints(result.detected, info.captionHints, duration, result.anime);
      this.segments = result.segments = applyEdits(result.automatic, readEdits(info, duration), duration);
    },

    async scanLocal(frames) {
      const { info, video, lastResult } = this;
      if (!info || !video || !lastResult) return;
      if (frames) this.checkedCredits = true;
      const duration = video.duration;
      const job = this.scan = new AbortController();
      const timer = setTimeout(() => job.abort(), frames ? 25000 : 60000);
      const previous = this.scanStatus;
      this.scanStatus = frames ? 'Looking for credits…' : 'Checking the audio…';
      refreshEditor();
      let status = '';
      try {
        status = await scanPlayback(info, duration, lastResult, job.signal, frames, (s) => {
          if (job.signal.aborted || this.scan !== job || this.info !== info || this.video !== video
              || Math.abs(video.duration - duration) > 2 || readEdits(info, duration).manualOnly) return;
          this.scanned.push({ ...s, inferred: true });
          this.includeScans(info, duration);
          refreshEditor();
        }, (s, target) => {
          if (this.scan === job && !job.signal.aborted) this.quietEnds.set(cueKey(s), target);
        });
      } catch (_) {
        status = 'Local scan unavailable for this stream.';
      } finally {
        clearTimeout(timer);
        if (this.scan === job) {
          this.scan = null;
          this.scanStatus = job.signal.aborted ? 'Scan timed out.' : status || previous;
          refreshEditor();
        }
      }
    },

    async load(info, duration, attempt = 0) {
      if (!attempt) this.stopScan();
      const req = ++this.reqId;
      this.loading = true;
      refreshEditor();
      try {
        const result = await resolveSegments(info, duration, (local) => {
          if (req !== this.reqId || (this.lastResult && !this.lastResult.partial) || !local.segments.length) return;
          this.segments = local.segments;
          this.lastResult = { ...local, partial: true };
          refreshEditor();
        });
        if (req !== this.reqId) return;
        this.segments = result.segments;
        this.lastResult = result;
        this.includeScans(info, duration);
        if (!attempt) this.scanLocal(false);
        if (result.failed && attempt < MAX_RETRIES) {
          setTimeout(() => { if (req === this.reqId) this.load(info, duration, attempt + 1); }, RETRY_MS);
        }
        log('segments for', info.name || info.videoId, info.videoId, result.anime ? '(MAL ' + result.anime.mal + ' ep ' + result.anime.ep + ')' : '', result.segments);
      } catch (e) {
        warn('failed to load segments', e);
      } finally {
        if (req === this.reqId) {
          this.loading = false;
          refreshEditor();
        }
      }
    },

    mode(s) {
      if (s.type === 'intro' && this.lastResult?.ids?.episode === 1 && settings.si_first !== 'normal') return settings.si_first;
      return settings[MODE_KEY[s.type]] || 'off';
    },

    destination(s) {
      return s.skipTo === s.end ? this.quietEnds.get(cueKey(s)) ?? s.skipTo : s.skipTo;
    },

    activeSegment(t) {
      return this.segments.find((s) => {
        const mode = this.mode(s);
        const lead = mode === 'auto' ? 0 : Math.min(5, Number(settings.si_lead) || 0);
        return mode !== 'off' && t >= s.start - lead - 0.05 && t < Math.min(s.end, this.destination(s) ?? s.end) - 0.75;
      }) || null;
    },

    update() {
      const v = this.video;
      if (this.undo && (!this.canUndo() || document.getElementById('si-options'))) this.clearUndo();
      // A preview starting at the end of an audio match must not displace Undo.
      if (!v || this.undo?.audio || !this.segments.length || !Number.isFinite(v.duration) || document.getElementById('si-options')) {
        ui.hide();
        return;
      }
      const container = this.findContainer();
      const seg = this.activeSegment(v.time);
      if (!seg) {
        this.visibleId = null;
        ui.hide();
        return;
      }
      const id = seg.type + '@' + seg.start.toFixed(1);
      const spec = this.buildSpec(seg, id);
      if (this.visibleId !== id) {
        this.visibleId = id;
        this.visibleSince = performance.now();
      }
      if (!spec || (!spec.auto && !spec.instant && Number(settings.si_hide) > 0 &&
          performance.now() - this.visibleSince >= Number(settings.si_hide) * 1000)) {
        ui.hide();
        return;
      }
      // Pausing during a countdown cancels the automatic action (button stays).
      if (v.paused && (spec.auto || ui.hasCountdown() && ui.renderedId?.split('#')[0] === id)) {
        this.autoCancelled.add(id);
        ui.hide();
        return this.update();
      }
      if (spec.instant) {
        spec.instant();
        return;
      }
      // Rebuild the button and countdown if a later source changes the destination.
      spec.id += '#' + seg.skipTo;
      ui.show(spec, container);
      ui.setRaised(container ? !/overlayHidden/.test(container.className) : false);
    },

    buildSpec(seg, id) {
      if (this.dismissed.has(id)) return null;
      const mode = this.mode(seg);
      if (mode === 'off') return null;

      const countdown = Math.max(0, Number(settings.si_countdown) || 0);
      // Keep visual estimates and audio matches too close to the end manual.
      const audioAuto = seg.source === AUDIO_MATCH && this.video && !this.video.paused
        && this.destination(seg) <= this.video.duration - UNDO_SECONDS;
      const canAuto = (!seg.inferred || audioAuto) && !this.handled.has(id) && !this.autoCancelled.has(id);
      const hasNext = !!(this.info && this.info.hasNext);

      // End of the episode: Netflix-style "Watch Credits" / "Skip Credits" + "Next Episode".
      const outroMode = String(settings.si_outro || 'off');
      const nextMode = !seg.inferred && hasNext && (outroMode === 'next' || outroMode === 'auto');
      if (nextMode && (seg.type === 'outro' || (seg.type === 'preview' && seg.isTail && asBool(settings.si_join)))) {
        const auto = outroMode === 'auto' && canAuto;
        const next = () => this.playNext(id);
        if (seg.isTail) {
          // Credits run to the end: the next episode is the natural continuation.
          if (auto && countdown === 0) return { id, instant: next };
          return {
            id: id + (auto ? '#auto' : ''),
            auto,
            buttons: [
              { label: 'Watch Credits', kind: 'ghost', onClick: () => this.dismiss(id) },
              { label: 'Next Episode', kind: 'primary', icon: 'play', isDefault: true, countdown: auto ? countdown : null, onClick: next },
            ],
          };
        }
        // Something follows the credits (post-credits scene, anime preview): auto mode only
        // skips the credits so that scene is not lost; "Next Episode" stays one click away.
        const skipCredits = () => this.skip(seg, id, auto);
        if (auto && countdown === 0) return { id, instant: skipCredits };
        return {
          id: id + (auto ? '#auto' : ''),
          auto,
          buttons: [
            { label: 'Skip Credits', kind: 'ghost', countdown: auto ? countdown : null, onClick: skipCredits },
            { label: 'Next Episode', kind: 'primary', icon: 'play', isDefault: true, onClick: next },
          ],
        };
      }

      const auto = mode === 'auto' && canAuto;
      const skip = () => this.skip(seg, id, auto);
      if (auto && countdown === 0) return { id, instant: () => this.skip(seg, id, true) };
      return {
        id: id + (auto ? '#auto' : ''),
        auto,
        buttons: [{ label: LABELS[seg.type], kind: 'ghost', countdown: auto ? countdown : null, onClick: skip }],
      };
    },

    canUndo() {
      const u = this.undo, v = this.video;
      if (!u || v !== u.video || this.key !== u.key || v.key !== u.file || v.duration !== u.duration) return false;
      const elapsed = (performance.now() - u.at) / 1000;
      return elapsed < UNDO_SECONDS && v.time >= u.target - .5 && v.time <= u.target + .5 + elapsed * 3;
    },

    clearUndo() {
      this.undo = null;
      ui.hideUndo();
    },

    undoSkip() {
      const from = this.canUndo() ? this.undo.from : null;
      this.clearUndo();
      if (from !== null) this.video.seek(from);
    },

    skip(seg, id, wasAuto) {
      const v = this.video;
      if (!v) return;
      this.handled.add(id);
      ui.hide();
      this.clearUndo();
      const from = v.time;
      const target = Math.min(this.destination(seg), v.duration - 0.25);
      if (!Number.isFinite(from) || from < 0 || !Number.isFinite(target) || target <= from) return;
      v.seek(target);
      if (target <= v.duration - .5) {
        this.undo = { video: v, key: this.key, file: v.key, duration: v.duration, target, from,
          audio: seg.source === AUDIO_MATCH, at: performance.now() };
        ui.offerUndo(wasAuto && SKIPPED[seg.type], this.findContainer(), () => this.undoSkip());
      }
      log('skipped', seg.type, 'to', target.toFixed(1), '(' + seg.source + ')');
    },

    dismiss(id) {
      this.dismissed.add(id);
      // Also dismiss the preview that follows the credits.
      for (const s of this.segments) if (s.type === 'preview' && s.isTail) this.dismissed.add(s.type + '@' + s.start.toFixed(1));
      ui.hide();
    },

    async playNext(id) {
      this.clearUndo();
      this.handled.add(id);
      ui.hide();
      const ok = await inPage(pagePlayNext);
      if (!ok && this.video) {
        // Fallback: jump to the end and let Stremio handle "ended".
        this.video.seek(Math.max(0, this.video.duration - 0.25));
      }
    },
  };

  // Enter = press the visible button.
  const onKeyDown = (e) => {
    if (document.getElementById('si-options')) return;
    if (e.key !== 'Enter' || e.defaultPrevented || e.isComposing || !asBool(settings.si_shortcut) || !ui.isVisible() || !ui.primary) return;
    const t = e.target;
    if (t?.isContentEditable || t?.closest?.('button, a[href], input, textarea, select, summary, [role="button"]')) return;
    e.preventDefault();
    e.stopPropagation();
    ui.primary.click();
  };
  document.addEventListener('keydown', onKeyDown, true);
  document.addEventListener('drop', onSubtitle, true);

  const timers = [];

  /** Removes everything this plugin added, so a newer version can be injected without a page reload. */
  function destroy() {
    for (const id of timers) clearInterval(id);
    timers.length = 0;
    document.removeEventListener('keydown', onKeyDown, true);
    document.removeEventListener('drop', onSubtitle, true);
    controller.reset();
    controller.attach(null);
    MpvBridge.uninstall();
    for (const id of ['skipintro-root', 'skipintro-toast', 'skipintro-style', 'si-options', 'si-settings']) {
      const el = document.getElementById(id);
      if (el) el.remove();
    }
    delete window.__skipIntroLoaded;
    delete window.SkipIntro;
    log('destroyed');
  }

  // ---------------------------------------------------------------------------
  // Boot
  // ---------------------------------------------------------------------------

  window.SkipIntro = {
    version: VERSION,
    build: window.__SKIPINTRO_BUILD || null,
    settings,
    controller,
    openSettings,
    destroy,
    status: () => ({
      videoId: controller.info && controller.info.videoId,
      name: controller.info && controller.info.name,
      loading: controller.loading,
      scan: controller.scanStatus,
      player: controller.video && controller.video.kind,
      time: controller.video ? Math.round(controller.video.time) : null,
      mpv: MpvBridge.available() ? { hooked: MpvBridge.hooked, template: !!MpvBridge.template, props: MpvBridge.props } : null,
      anime: controller.lastResult && controller.lastResult.anime,
      segments: controller.segments,
    }),
    // Exposed for debugging and tests.
    _internals: { quietEnd, localServer, readBytes, audioPrint, repeatedAudio, scanGroup, scanHistory, rememberAudio, creditFrame, scanPlayback, MpvBridge, saveSetting, parseVideoId, buildAnimeIndex, resolveAnime, mergeSegments, adjustTimes, editedSegments, applyEdits, validRows, parseLibrary, libraryTimes, captionHints, withHints, parseMkvChapters, chapterSegments, alignToChapters, resolveSegments, fetchAniSkip, fetchTheIntroDB, AnimeMap },
  };

  initSettings()
    .catch((e) => warn('settings init failed', e))
    .finally(() => {
      if (!window.__skipIntroLoaded) return; // destroyed before settings finished loading
      scanHistory(); // Discard expired entries even if the next playback already has timings.
      timers.push(setInterval(() => {
        try { controller.tick(); } catch (e) { warn('tick failed', e); }
      }, TICK_MS));
      if (DEBUG) {
        timers.push(setInterval(() => {
          if (controller.onPlayerRoute() && window.SkipIntro) dbg('status', window.SkipIntro.status());
        }, 10000));
      }
      // Warm the anime map in the background so the first episode is quick.
      if (asBool(settings.si_aniskip)) setTimeout(() => AnimeMap.load(), 3000);
      log('v' + VERSION + ' loaded');
    });
})();
