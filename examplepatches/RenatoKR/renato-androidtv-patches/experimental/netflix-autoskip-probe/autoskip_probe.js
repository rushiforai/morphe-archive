'use strict';
/*
 * autoskip_probe.js — READ-ONLY heap recon for Netflix TV AutoSkip (skip intro / recap / next episode)
 * =====================================================================================================
 * Diagnostic only: never writes to Netflix memory. It scans RW heap ranges for appboot JS-source
 * markers of the player's segment/CTA logic, dumps sanitized context windows to logcat (tag ASKIP),
 * and dumps one +-2 MB region around the first 'gibbon.load' hit to OUT_DIR for offline analysis.
 *
 * Modeled on this template's proven probes (GPL-3.0, ajstrick81/morphe-androidtv-patches):
 *   - experimental/netflix-adprobe/adprobe-jsvm-tap.js  (keyword table {k,w,b}, residency checks, pass counts)
 *   - experimental/netflix-native-adstrip/frida/dump_appboot.js (bundle region dump + JS/HBC classify)
 *   - CLCS_PROBE inside patches/.../netflix/native/killads.js (context-window read + JS-source filter)
 *
 * Why: the mobile AutoSkip anchors (Compose testTags) do not exist in the TV DEX (verified by APK
 * sweep, docs/netflix-autoskip-port-analysis.md). TV player logic lives in the downloaded appboot JS,
 * resident as source strings in the Gibbon/V8 heap — the same surface killads.js patches for ads.
 *
 * Run: gadget script mode (recon build: this file's content in place of killads.js, see README.md),
 *      then watch `adb logcat -s ASKIP:*` while playing a title whose intro has a Skip Intro button.
 *      Pull dumps: adb pull /sdcard/Android/data/com.netflix.ninja/files/nfdump/
 */
if (typeof Module.findGlobalExportByName !== 'function') {
  Module.findGlobalExportByName = function(n){ return Module.findExportByName(null, n); };
}
var logw = new NativeFunction(Module.findGlobalExportByName('__android_log_write'),
  'int', ['int', 'pointer', 'pointer']);
var TAG = Memory.allocUtf8String('ASKIP');
function L(m){ try { logw(6, TAG, Memory.allocUtf8String(m)); } catch (e) {} }
function pat(s){ return s.split('').map(function(c){ return ('0' + c.charCodeAt(0).toString(16)).slice(-2); }).join(' '); }
function sanitize(s){ return s.replace(/[^\x20-\x7e\t]/g, '.'); }

var OUT_DIR = '/sdcard/Android/data/com.netflix.ninja/files/nfdump';
var MAX_PASSES = 360;          // ~6 min at 1s cadence (includes seek-to-intro time)
var MAX_RANGE = 128 * 1024 * 1024;
var MAX_DUMPS_PER_KEY = 3;
var HBC_MAGIC = [0x1f, 0x1b, 0xc0, 0x9f];

function ensureDir(d) {
  try { new File(d + '/.keep', 'w').close(); return; } catch (e) {}
  try {
    var mkdir = new NativeFunction(Module.findGlobalExportByName('mkdir'), 'int', ['pointer', 'int']);
    var parts = d.split('/'), cur = '';
    for (var i = 0; i < parts.length; i++) {
      if (!parts[i]) continue;
      cur += '/' + parts[i];
      mkdir(Memory.allocUtf8String(cur), 0x1ff);
    }
  } catch (e2) { L('mkdir fallback failed: ' + e2); }
}
function classify(head) {
  if (head.length >= 4 && head[0] === HBC_MAGIC[0] && head[1] === HBC_MAGIC[1] &&
      head[2] === HBC_MAGIC[2] && head[3] === HBC_MAGIC[3]) return 'HBC';
  var n = Math.min(head.length, 2048), printable = 0;
  for (var i = 0; i < n; i++) { var c = head[i]; if (c === 9 || c === 10 || c === 13 || (c >= 32 && c < 127)) printable++; }
  return n && (printable / n > 0.85) ? 'JS' : 'BIN';
}
var _seq = 0;
function dumpRegion(addr, before, after, tag) {
  try {
    var start = addr.sub(before);
    var bytes = new Uint8Array(start.readByteArray(before + after));
    var kind = classify(bytes);
    var name = OUT_DIR + '/' + (_seq++) + '_' + tag + '_' + kind + '.bin';
    var f = new File(name, 'wb');
    f.write(bytes.buffer ? bytes.buffer : bytes);
    f.close();
    L('ASKIP DUMP ' + name + ' (' + bytes.length + ' bytes, ' + kind + ')');
  } catch (e) { L('ASKIP dump failed: ' + e); }
}

// {k,w,b,g}: needle, context-window bytes (0 = count-only), bytes-before, group
var KEYS = [
  // A1: code identifiers (language-independent — robust on pt-BR devices)
  {k:'skipIntro',     w:420, b:160, g:'cta'},
  {k:'skipRecap',     w:420, b:160, g:'cta'},
  {k:'nextEpisode',   w:420, b:160, g:'cta'},
  {k:'watchCredits',  w:300, b:120, g:'cta'},
  {k:'skipCredits',   w:300, b:120, g:'cta'},
  // A2: English UI labels (only if the bundle carries them unlocalized)
  {k:'Skip Intro',    w:300, b:120, g:'label'},
  {k:'Skip Recap',    w:300, b:120, g:'label'},
  {k:'Next Episode',  w:300, b:120, g:'label'},
  // B: segment/post-play logic forms (guesses — FIELD the context dumps back and refine the table)
  {k:'SegmentType',   w:420, b:160, g:'seg'},
  {k:'isIntro',       w:360, b:120, g:'seg'},
  {k:'introEnd',      w:300, b:120, g:'seg'},
  {k:'recapEnd',      w:300, b:120, g:'seg'},
  {k:'autoAdvance',   w:360, b:120, g:'seg'},
  {k:'postPlay',      w:360, b:120, g:'seg'},
  {k:'PostPlay',      w:360, b:120, g:'seg'},
  {k:'endOfEpisode',  w:300, b:120, g:'seg'},
  {k:'playNextEpisode', w:300, b:120, g:'seg'},
  {k:'skipToSegment', w:300, b:120, g:'seg'},
  // C: bundle presence (count-only) + region dump trigger
  {k:'gibbon.load',   w:0,   b:0,   g:'bundle'},
  {k:'appboot',       w:0,   b:0,   g:'bundle'}
];

var seen = {}, captured = {}, bundleDumped = false, passN = 0;
function probePass() {
  passN++;
  var rs = [];
  try { rs = Process.enumerateRanges('rw-'); } catch (e) {}
  var tot = {};
  for (var pi = 0; pi < KEYS.length; pi++) {
    var K = KEYS[pi]; if (!K.k) continue;
    var p = pat(K.k);
    for (var i = 0; i < rs.length; i++) {
      var r = rs[i]; if (r.size > MAX_RANGE) continue;
      try {
        var h = Memory.scanSync(r.base, r.size, p);
        if (h.length) tot[K.k] = (tot[K.k] || 0) + h.length;
        for (var j = 0; j < h.length; j++) {
          var addr = h[j].address;
          var akey = K.k + '@' + addr;
          if (seen[akey]) continue;
          seen[akey] = 1;
          if (K.k === 'gibbon.load' && !bundleDumped) {
            bundleDumped = true;
            dumpRegion(addr, 0x200000, 0x200000, 'bundle');
          }
          if (!K.w) continue;
          if ((captured[K.k] || 0) >= MAX_DUMPS_PER_KEY) continue;
          var ctx = null;
          try { ctx = addr.sub(K.b).readCString(K.w + K.k.length); } catch (e) {}
          if (!ctx) continue;
          var clean = sanitize(ctx);
          if (clean.indexOf(K.k) === -1) continue;   // JS-source filter (CLCS_PROBE idiom)
          captured[K.k] = (captured[K.k] || 0) + 1;
          L('ASKIP HIT [' + K.k + '] @' + addr + ' :: ' + clean);
        }
      } catch (e) {}
    }
  }
  var names = Object.keys(tot);
  L('ASKIP pass' + passN + ' counts=' + (names.length ? JSON.stringify(tot) : '{}') +
    ' captured=' + JSON.stringify(captured) + ' bundleDumped=' + bundleDumped);
  var pending = 0;
  for (var q = 0; q < KEYS.length; q++) if (KEYS[q].w > 0 && !captured[KEYS[q].k]) pending++;
  if (passN >= MAX_PASSES) { L('ASKIP done: pass budget exhausted — pull dumps + logcat to refine KEYS'); return; }
  if (pending === 0 && bundleDumped) { L('ASKIP done: every marker captured JS-source context'); return; }
  setTimeout(probePass, 1000);
}

ensureDir(OUT_DIR);
L('armed: read-only autoskip recon; out=' + OUT_DIR + ' (play an episode with a Skip Intro button now)');
setTimeout(probePass, 5000);
