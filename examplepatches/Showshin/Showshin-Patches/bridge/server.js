/**
 * sf-bridge — Stockfish UCI over TLS/TCP bridge for Showshin's Patches.
 * Env: SERVER_PORT|PORT|TCP_PORT, SF_PATH, SF_CORES, SF_SPARES, SF_CACHE_MAX,
 *      SF_MAX_CONNS, SF_MAX_HASH_MB, SF_TLS_CERT, SF_TLS_KEY, SF_INSECURE_TCP.
 */

'use strict';

const { spawn } = require('child_process');
const crypto = require('crypto');
const fs = require('fs');
const net = require('net');
const os = require('os');
const path = require('path');
const tls = require('tls');

const IS_PANEL = Boolean(process.env.SERVER_PORT || process.env.PORT);
const TCP_PORT = Number(process.env.SERVER_PORT || process.env.PORT || process.env.TCP_PORT || 7892);
const USE_TLS = process.env.SF_INSECURE_TCP !== '1';
const TOKEN_FILE = path.join(__dirname, 'token.txt');
const CERT_FILE = process.env.SF_TLS_CERT || path.join(__dirname, 'bridge-cert.pem');
const KEY_FILE = process.env.SF_TLS_KEY || path.join(__dirname, 'bridge-key.pem');

const AUTH_TIMEOUT_MS = 10_000;
const RECYCLE_TIMEOUT_MS = 5_000;
const MAX_PREAUTH_BUFFER = 2_048;
const MAX_AUTHED_BUFFER = 65_536;
const MAX_POSITION_LEN = 8_192;
const MAX_BATCH_POSITIONS = 16;
const MAX_BATCH_NODES = 100_000_000;
const MAX_GO_DEPTH = 40;
const MAX_GO_MOVETIME_MS = 60_000;
const MAX_MULTIPV = 4;
const MAX_CONNS = Math.max(1, Number(process.env.SF_MAX_CONNS || 16));
const CACHE_MAX = Math.max(0, Number(process.env.SF_CACHE_MAX ?? 4096));
const AUTH_WINDOW_MS = 60_000;
const AUTH_MAX_FAILS = 5;
const AUTH_BLOCK_MS = 60_000;

const CORES = (() => {
  const fixed = Number(process.env.SF_CORES || 0);
  if (fixed > 0) return fixed;
  const seen = typeof os.availableParallelism === 'function' ? os.availableParallelism() : os.cpus().length;
  return Math.max(1, IS_PANEL ? Math.min(seen, 8) : seen);
})();

const MAX_THREADS = Math.min(32, CORES);
const MAX_HASH_MB = Math.max(64, Math.min(4_096, Number(process.env.SF_MAX_HASH_MB || 1024)));
const SPARE_COUNT = Math.max(0, Number(process.env.SF_SPARES ?? (CORES >= 8 ? 2 : 1)));
const DEFAULT_THREADS = CORES >= 8 ? Math.ceil(MAX_THREADS / 2) : MAX_THREADS;
const DEFAULT_HASH_MB = 64;
const DEFAULT_MULTIPV = 2;

let SF_PATH = (() => {
  if (process.env.SF_PATH) return process.env.SF_PATH;
  const candidates = process.platform === 'win32'
    ? [path.join(__dirname, 'stockfish.exe'), path.join(__dirname, 'stockfish', 'stockfish.exe')]
    : [
        path.join(__dirname, 'stockfish', 'stockfish-linux-x86-64-universal'),
        path.join(__dirname, 'stockfish'),
        path.join(__dirname, 'stockfish', 'stockfish'),
      ];
  return candidates.find((p) => fs.existsSync(p) && fs.statSync(p).isFile()) || candidates[0];
})();

if (!fs.existsSync(SF_PATH) || !fs.statSync(SF_PATH).isFile()) {
  console.error(`No Stockfish binary found at ${SF_PATH}. Set SF_PATH or place it next to server.js.`);
  process.exit(1);
}

// Panel uploads often strip +x or mount volumes noexec; copy to /tmp as fallback.
if (process.platform !== 'win32') {
  try {
    fs.accessSync(SF_PATH, fs.constants.X_OK);
  } catch {
    try {
      fs.chmodSync(SF_PATH, 0o755);
      fs.accessSync(SF_PATH, fs.constants.X_OK);
    } catch {
      const copy = path.join(os.tmpdir(), 'stockfish-bridge');
      fs.copyFileSync(SF_PATH, copy);
      fs.chmodSync(copy, 0o755);
      SF_PATH = copy;
    }
  }
}

function tightenMode(filePath) {
  if (process.platform !== 'win32') {
    try { fs.chmodSync(filePath, 0o600); } catch { /* best-effort */ }
  }
}

const TOKEN = fs.existsSync(TOKEN_FILE)
  ? (() => {
      tightenMode(TOKEN_FILE);
      return fs.readFileSync(TOKEN_FILE, 'utf8').trim();
    })()
  : (() => {
      const t = crypto.randomBytes(16).toString('hex');
      fs.writeFileSync(TOKEN_FILE, t, { encoding: 'utf8', mode: 0o600 });
      tightenMode(TOKEN_FILE);
      return t;
    })();

function hmacForNonce(nonce) {
  return crypto.createHmac('sha256', TOKEN).update(`sf-bridge:${nonce}`, 'utf8').digest('hex');
}

function validHmac(candidateHex, nonce) {
  if (!/^[0-9a-f]{64}$/i.test(candidateHex)) return false;
  const expected = Buffer.from(hmacForNonce(nonce), 'hex');
  const actual = Buffer.from(candidateHex, 'hex');
  return actual.length === expected.length && crypto.timingSafeEqual(actual, expected);
}

// Minimal DER/ASN.1 encoder to generate a valid self-signed ECDSA P-256 X.509 v3 cert
// without requiring external openssl binaries (works on Windows, Linux, macOS, panels).
function derLen(len) {
  if (len < 0x80) return Buffer.from([len]);
  const bytes = [];
  let n = len;
  while (n > 0) { bytes.unshift(n & 0xff); n >>>= 8; }
  return Buffer.from([0x80 | bytes.length, ...bytes]);
}
function derTag(tag, content) {
  const buf = Buffer.isBuffer(content) ? content : Buffer.concat(content);
  return Buffer.concat([Buffer.from([tag]), derLen(buf.length), buf]);
}
function derInt(buf) {
  let b = Buffer.isBuffer(buf) ? buf : Buffer.from(buf);
  let i = 0;
  while (i < b.length - 1 && b[i] === 0 && (b[i + 1] & 0x80) === 0) i++;
  b = b.slice(i);
  if (b[0] & 0x80) b = Buffer.concat([Buffer.from([0x00]), b]);
  return derTag(0x02, b);
}
function derBitString(buf) {
  return derTag(0x03, Buffer.concat([Buffer.from([0x00]), buf]));
}
function derOid(oidStr) {
  const parts = oidStr.split('.').map(Number);
  const out = [parts[0] * 40 + parts[1]];
  for (let i = 2; i < parts.length; i++) {
    let v = parts[i];
    const enc = [v & 0x7f];
    while ((v >>>= 7) > 0) enc.unshift((v & 0x7f) | 0x80);
    out.push(...enc);
  }
  return derTag(0x06, Buffer.from(out));
}
function derUtcTime(date) {
  const pad = (n) => String(n).padStart(2, '0');
  const y = String(date.getUTCFullYear()).slice(-2);
  const s = `${y}${pad(date.getUTCMonth() + 1)}${pad(date.getUTCDate())}${pad(date.getUTCHours())}${pad(date.getUTCMinutes())}${pad(date.getUTCSeconds())}Z`;
  return derTag(0x17, Buffer.from(s, 'ascii'));
}
function generateSelfSignedCert() {
  const { privateKey, publicKey } = crypto.generateKeyPairSync('ec', { namedCurve: 'prime256v1' });
  const spkiDer = publicKey.export({ type: 'spki', format: 'der' });
  const keyPem = privateKey.export({ type: 'pkcs8', format: 'pem' });

  const serial = crypto.randomBytes(16);
  serial[0] &= 0x7f;
  if (serial[0] === 0) serial[0] = 1;

  const sigAlg = derTag(0x30, [derOid('1.2.840.10045.4.3.2')]); // ecdsa-with-SHA256
  const cn = derTag(0x30, [derOid('2.5.4.3'), derTag(0x0c, Buffer.from('sf-bridge', 'utf8'))]);
  const name = derTag(0x30, [derTag(0x31, [cn])]);
  const now = new Date();
  const notBefore = new Date(now.getTime() - 5 * 60_000);
  const notAfter = new Date(now.getTime() + 10 * 365 * 24 * 60 * 60_000);
  const validity = derTag(0x30, [derUtcTime(notBefore), derUtcTime(notAfter)]);
  const basicConstraints = derTag(0x30, [
    derOid('2.5.29.19'),
    derTag(0x01, Buffer.from([0xff])), // critical = TRUE
    derTag(0x04, derTag(0x30, [])),    // cA = FALSE
  ]);
  const extensions = derTag(0xa3, [derTag(0x30, [basicConstraints])]);

  const tbs = derTag(0x30, [
    derTag(0xa0, [derInt(Buffer.from([2]))]), // version v3 (2)
    derInt(serial),
    sigAlg,
    name,
    validity,
    name,
    spkiDer,
    extensions,
  ]);
  const sig = crypto.sign('sha256', tbs, privateKey);
  const certDer = derTag(0x30, [tbs, sigAlg, derBitString(sig)]);
  const b64 = certDer.toString('base64').match(/.{1,64}/g).join('\n');
  const certPem = `-----BEGIN CERTIFICATE-----\n${b64}\n-----END CERTIFICATE-----\n`;
  return { certPem, keyPem };
}

function loadOrCreateTls() {
  if (!USE_TLS) return null;
  let certPem, keyPem;
  if (fs.existsSync(CERT_FILE) && fs.existsSync(KEY_FILE)) {
    tightenMode(KEY_FILE);
    certPem = fs.readFileSync(CERT_FILE, 'utf8');
    keyPem = fs.readFileSync(KEY_FILE, 'utf8');
  } else {
    ({ certPem, keyPem } = generateSelfSignedCert());
    fs.writeFileSync(CERT_FILE, certPem, { encoding: 'utf8', mode: 0o644 });
    fs.writeFileSync(KEY_FILE, keyPem, { encoding: 'utf8', mode: 0o600 });
    tightenMode(KEY_FILE);
  }
  const x509 = new crypto.X509Certificate(certPem);
  const fingerprint = x509.fingerprint256.replace(/:/g, '').toUpperCase();
  return { cert: certPem, key: keyPem, fingerprint, fingerprintColon: x509.fingerprint256 };
}

const TLS_CONFIG = loadOrCreateTls();

// Per-IP auth rate limiting
const authFailures = new Map(); // ip -> { count, resetAt, blockedUntil }
function isIpBlocked(ip) {
  const rec = authFailures.get(ip);
  if (!rec) return false;
  const now = Date.now();
  if (rec.blockedUntil > now) return true;
  if (rec.resetAt <= now && rec.blockedUntil <= now) authFailures.delete(ip);
  return false;
}
function recordAuthFailure(ip) {
  const now = Date.now();
  let rec = authFailures.get(ip);
  if (!rec || rec.resetAt <= now) {
    rec = { count: 0, resetAt: now + AUTH_WINDOW_MS, blockedUntil: 0 };
    authFailures.set(ip, rec);
  }
  rec.count++;
  if (rec.count >= AUTH_MAX_FAILS) {
    rec.blockedUntil = now + AUTH_BLOCK_MS;
    console.log(`[auth] ${ip} blocked for ${AUTH_BLOCK_MS / 1000}s after ${rec.count} failed attempts`);
  }
  if (authFailures.size > 1024) {
    for (const [k, v] of authFailures) {
      if (v.resetAt <= now && v.blockedUntil <= now) authFailures.delete(k);
    }
  }
}
function clearAuthFailures(ip) {
  authFailures.delete(ip);
}

const evalCache = new Map();
function cacheGet(key) {
  if (CACHE_MAX <= 0 || !key) return null;
  const hit = evalCache.get(key);
  if (hit === undefined) return null;
  evalCache.delete(key);
  evalCache.set(key, hit);
  return hit;
}
function cacheSet(key, payload) {
  if (CACHE_MAX <= 0 || !key || !payload) return;
  if (evalCache.has(key)) evalCache.delete(key);
  else if (evalCache.size >= CACHE_MAX) evalCache.delete(evalCache.keys().next().value);
  evalCache.set(key, payload);
}

const spares = [];
let cachedBanner = null;
let warming = 0;

function createEngine() {
  const proc = spawn(SF_PATH, [], { cwd: path.dirname(SF_PATH) });
  proc.stdout.setEncoding('utf8');
  proc.stderr.resume();
  const w = {
    proc,
    alive: true,
    warm: false,
    dirty: false,
    pendingSync: false,
    opts: { threads: 1, hash: 16, multipv: 1 },
  };
  proc.stdin.on('error', (err) => {
    if (err.code !== 'EPIPE' && err.code !== 'ERR_STREAM_DESTROYED') {
      console.error(`[engine] stdin error: ${err.code || err.message}`);
    }
  });
  const markDead = () => {
    w.alive = false;
    const at = spares.indexOf(w);
    if (at >= 0) spares.splice(at, 1);
  };
  proc.on('error', (err) => {
    console.error(`[engine] start failed: ${err.code || err.message}`);
    markDead();
  });
  proc.on('exit', markDead);
  return w;
}

function terminateEngine(w) {
  if (!w || !w.alive) return;
  w.alive = false;
  try { w.proc.stdin.write('quit\n'); } catch { /* closed */ }
  setTimeout(() => { try { w.proc.kill(); } catch { /* gone */ } }, 2_000).unref();
}

function waitFor(w, marker, timeoutMs) {
  return new Promise((resolve) => {
    let buf = '';
    let done = false;
    const end = (ok) => {
      if (done) return;
      done = true;
      clearTimeout(timer);
      w.proc.stdout.off('data', onData);
      w.proc.off('error', onFail);
      w.proc.off('exit', onFail);
      resolve(ok ? buf : null);
    };
    const onFail = () => end(false);
    const onData = (chunk) => { buf += chunk; if (buf.includes(marker)) end(true); };
    const timer = setTimeout(onFail, timeoutMs);
    w.proc.stdout.on('data', onData);
    w.proc.on('error', onFail);
    w.proc.on('exit', onFail);
  });
}

function prewarm() {
  while (spares.length + warming < SPARE_COUNT) {
    warming++;
    (async () => {
      const w = createEngine();
      try {
        w.proc.stdin.write('uci\n');
        const banner = await waitFor(w, 'uciok', 15_000);
        if (!banner || !w.alive) return terminateEngine(w);
        if (!cachedBanner) {
          const end = banner.indexOf('uciok');
          const nl = banner.indexOf('\n', end);
          cachedBanner = nl >= 0 ? banner.slice(0, nl + 1) : banner.slice(0, end + 5) + '\n';
        }
        w.opts = { threads: DEFAULT_THREADS, hash: DEFAULT_HASH_MB, multipv: DEFAULT_MULTIPV };
        w.proc.stdin.write(
          `setoption name Threads value ${DEFAULT_THREADS}\n` +
          `setoption name Hash value ${DEFAULT_HASH_MB}\n` +
          `setoption name MultiPV value ${DEFAULT_MULTIPV}\nisready\n`
        );
        if (!await waitFor(w, 'readyok', 15_000)) return terminateEngine(w);
        w.proc.stdin.write('position startpos\ngo nodes 2\n');
        if (!await waitFor(w, 'bestmove', 15_000)) return terminateEngine(w);
        w.proc.stdin.write('ucinewgame\nisready\n');
        if (!await waitFor(w, 'readyok', 15_000) || !w.alive || spares.length >= SPARE_COUNT) {
          return terminateEngine(w);
        }
        w.warm = true;
        w.dirty = false;
        w.pendingSync = false;
        spares.push(w);
        console.log(`[spare] warm ready (${spares.length}/${SPARE_COUNT}, ${w.opts.threads}t, ${w.opts.hash}MB)`);
      } catch {
        terminateEngine(w);
      } finally {
        warming--;
      }
    })();
  }
}

async function recycleEngine(w, wasBusy) {
  if (!w || !w.alive || SPARE_COUNT <= 0 || spares.length + warming >= SPARE_COUNT) {
    terminateEngine(w);
    return prewarm();
  }
  if (!wasBusy && !w.dirty && !w.pendingSync && w.warm) return spares.push(w);
  warming++;
  try {
    w.proc.stdin.write((wasBusy ? 'stop\n' : '') + (w.dirty ? 'ucinewgame\n' : '') + 'isready\n');
    if (await waitFor(w, 'readyok', RECYCLE_TIMEOUT_MS) && w.alive && spares.length < SPARE_COUNT) {
      w.warm = true;
      w.dirty = false;
      w.pendingSync = false;
      spares.push(w);
      return;
    }
  } catch { /* pipe closed */ } finally {
    warming--;
  }
  terminateEngine(w);
  prewarm();
}

function validPositionLine(line) {
  if (typeof line !== 'string' || line.length === 0 || line.length > MAX_POSITION_LEN) return false;
  if (line.includes('\n') || line.includes('\r') || line.includes('\t')) return false;
  return line === 'position startpos' || line.startsWith('position startpos ') || line.startsWith('position fen ');
}

function parseBatch(line) {
  const parts = line.split('\t');
  const header = parts.length >= 2 && /^batch\s+(\d+)$/.exec(parts[0].trim());
  const nodes = header ? Number(header[1]) : 0;
  const positions = parts.slice(1);
  if (!Number.isSafeInteger(nodes) || nodes <= 0 || nodes > MAX_BATCH_NODES) return null;
  if (positions.length === 0 || positions.length > MAX_BATCH_POSITIONS) return null;
  if (positions.some((p) => !validPositionLine(p))) return null;
  return { nodes, positions };
}

function parseSafeGo(line) {
  const trimmed = line.trim();
  let m = /^go\s+nodes\s+(\d+)$/.exec(trimmed);
  if (m) {
    const nodes = Number(m[1]);
    if (Number.isSafeInteger(nodes) && nodes > 0 && nodes <= MAX_BATCH_NODES) {
      return { kind: 'nodes', nodes, cmd: `go nodes ${nodes}` };
    }
    return null;
  }
  m = /^go\s+nodes\s+(\d+)\s+searchmoves((?:\s+[a-h][1-8][a-h][1-8][qrbn]?){1,256})$/.exec(trimmed);
  if (m) {
    const nodes = Number(m[1]);
    if (Number.isSafeInteger(nodes) && nodes > 0 && nodes <= MAX_BATCH_NODES) {
      // kind 'other': filtered search must not enter the shared evalCache
      return { kind: 'other', cmd: `go nodes ${nodes} searchmoves ${m[2].trim().split(/\s+/).join(' ')}` };
    }
    return null;
  }
  m = /^go\s+depth\s+(\d+)$/.exec(trimmed);
  if (m) {
    const depth = Number(m[1]);
    if (Number.isSafeInteger(depth) && depth > 0 && depth <= MAX_GO_DEPTH) {
      return { kind: 'other', cmd: `go depth ${depth}` };
    }
    return null;
  }
  m = /^go\s+movetime\s+(\d+)$/.exec(trimmed);
  if (m) {
    const ms = Number(m[1]);
    if (Number.isSafeInteger(ms) && ms > 0 && ms <= MAX_GO_MOVETIME_MS) {
      return { kind: 'other', cmd: `go movetime ${ms}` };
    }
    return null;
  }
  return null;
}

function clampOption(nameLower, value) {
  if (nameLower === 'threads') return Math.max(1, Math.min(MAX_THREADS, value));
  if (nameLower === 'hash') return Math.max(1, Math.min(MAX_HASH_MB, value));
  if (nameLower === 'multipv') return Math.max(1, Math.min(MAX_MULTIPV, value));
  return value;
}

const handleConnection = (socket) => {
  const ip = socket.remoteAddress || 'unknown';
  const remote = `${ip}:${socket.remotePort}`;
  if (isIpBlocked(ip)) {
    socket.destroy();
    return;
  }
  socket.setEncoding('utf8');
  socket.setNoDelay(true);
  const write = (s) => { if (!socket.destroyed && socket.writable) socket.write(s); };
  const nonce = crypto.randomBytes(16).toString('hex');
  write(`sf-bridge 2 cores ${CORES} batch 1 nonce ${nonce}\n`);

  let authed = false;
  let wrapper = null;
  let warmBannerPending = false;
  let closing = false;
  let buffer = '';
  let lastPosition = null;
  let freshGame = false;
  let search = null; // { compact, key, stopped, exact, any }
  let batchNodes = 0;
  let batchQueue = [];
  let listeners = null;

  const authTimer = setTimeout(() => {
    if (!authed) {
      console.log(`[bridge] ${remote} auth timeout`);
      socket.destroy();
    }
  }, AUTH_TIMEOUT_MS);

  const runNodeSearch = (pos, nodes, skipCache) => {
    const key = skipCache ? null : `${pos}\t${nodes}\t${wrapper.opts.multipv}`;
    const cached = cacheGet(key);
    if (cached) {
      write(cached);
      return false;
    }
    search = { compact: true, key, stopped: false, exact: [], any: [] };
    wrapper.dirty = true;
    wrapper.pendingSync = true;
    wrapper.proc.stdin.write(`${pos}\ngo nodes ${nodes}\n`);
    return true;
  };

  const feedNextBatch = () => {
    while (wrapper && wrapper.alive && batchQueue.length > 0) {
      const pos = batchQueue.shift();
      lastPosition = pos;
      if (runNodeSearch(pos, batchNodes, false)) return;
    }
  };

  const detachEngine = (recycle) => {
    const w = wrapper;
    const wasBusy = Boolean(search);
    wrapper = null;
    search = null;
    batchQueue = [];
    if (!w) return;
    if (listeners) {
      w.proc.stdout.off('data', listeners.onOut);
      w.proc.off('error', listeners.onErr);
      w.proc.off('exit', listeners.onExit);
      listeners = null;
    }
    if (recycle && w.alive) recycleEngine(w, wasBusy);
    else { terminateEngine(w); prewarm(); }
  };

  const attachEngine = () => {
    wrapper = spares.pop() || createEngine();
    warmBannerPending = Boolean(wrapper.warm && cachedBanner);
    prewarm();

    let out = '';
    const onOut = (chunk) => {
      out += chunk;
      let idx;
      while ((idx = out.indexOf('\n')) >= 0) {
        const line = out.slice(0, idx + 1);
        out = out.slice(idx + 1);

        if (line.startsWith('readyok')) {
          if (wrapper) wrapper.pendingSync = false;
          write(line);
          continue;
        }
        if (search) {
          if (line.startsWith('bestmove')) {
            let payload = line;
            if (search.compact) {
              let infos = '';
              const limit = Math.max(1, wrapper ? wrapper.opts.multipv : 1);
              for (let pv = 1; pv <= limit; pv++) {
                const info = search.exact[pv] || search.any[pv];
                if (info) infos += info;
              }
              payload = infos + line;
              if (search.key && !search.stopped) cacheSet(search.key, payload);
            }
            if (wrapper) wrapper.pendingSync = false;
            search = null;
            write(payload);
            if (batchQueue.length > 0) feedNextBatch();
            continue;
          }
          if (line.startsWith('info ')) {
            if (line.startsWith('info string') || !line.includes(' score ')) continue;
            if (search.compact) {
              const m = / multipv (\d+)/.exec(line);
              const pv = m ? Number(m[1]) : 1;
              if (pv >= 1 && pv <= (wrapper ? wrapper.opts.multipv : 1)) {
                search.any[pv] = line;
                if (!line.includes(' lowerbound') && !line.includes(' upperbound')) search.exact[pv] = line;
              }
              continue;
            }
          }
        }
        write(line);
      }
    };
    const onDead = (msg) => {
      detachEngine(false);
      write(`info string bridge: ${msg}\n`);
      socket.end();
    };
    const onErr = (err) => { console.error(`[engine] ${remote}: ${err.code || err.message}`); onDead(`cannot start stockfish (${err.code || 'error'})`); };
    const onExit = (code) => onDead(`stockfish exited (code ${code})`);
    listeners = { onOut, onErr, onExit };
    wrapper.proc.stdout.on('data', onOut);
    wrapper.proc.on('error', onErr);
    wrapper.proc.on('exit', onExit);
  };

  const shutdown = (cleanQuit = false) => {
    if (closing) return;
    closing = true;
    clearTimeout(authTimer);
    detachEngine(true);
    console.log(`[bridge] ${remote} disconnected${cleanQuit ? ' (recycled)' : ''}`);
  };

  socket.on('data', (chunk) => {
    const limit = authed ? MAX_AUTHED_BUFFER : MAX_PREAUTH_BUFFER;
    if (buffer.length + chunk.length > limit) {
      console.log(`[bridge] ${remote} buffer limit exceeded (${authed ? 'authed' : 'pre-auth'})`);
      socket.destroy();
      return;
    }
    buffer += chunk;
    let idx;
    while ((idx = buffer.indexOf('\n')) >= 0) {
      const line = buffer.slice(0, idx).replace(/\r$/, '');
      buffer = buffer.slice(idx + 1);

      if (!authed) {
        const m = /^auth\s+hmac\s+([0-9a-f]{64})$/i.exec(line.trim());
        if (m && validHmac(m[1], nonce)) {
          authed = true;
          clearTimeout(authTimer);
          clearAuthFailures(ip);
          write('auth ok\n');
          console.log(`[bridge] ${remote} authenticated`);
          attachEngine();
        } else {
          recordAuthFailure(ip);
          write('auth fail\n');
          socket.end();
          return;
        }
        continue;
      }
      if (!wrapper || !wrapper.alive) continue;

      if (line === 'uci') {
        if (warmBannerPending) {
          warmBannerPending = false;
          write(cachedBanner);
        } else {
          wrapper.proc.stdin.write('uci\n');
        }
        continue;
      }
      if (line === 'isready') {
        if (!search && !wrapper.pendingSync && wrapper.warm) write('readyok\n');
        else wrapper.proc.stdin.write('isready\n');
        continue;
      }
      if (line === 'ucinewgame') {
        freshGame = true;
        if (wrapper.dirty) {
          wrapper.dirty = false;
          wrapper.pendingSync = true;
          wrapper.proc.stdin.write('ucinewgame\n');
        }
        continue;
      }
      if (line.startsWith('setoption ')) {
        const m = /^setoption\s+name\s+(threads|hash|multipv)\s+value\s+(\d+)$/i.exec(line.trim());
        if (!m) {
          write('info string bridge: option not allowed\n');
          continue;
        }
        const k = m[1].toLowerCase();
        const canonical = k === 'threads' ? 'Threads' : (k === 'hash' ? 'Hash' : 'MultiPV');
        const v = clampOption(k, Number(m[2]));
        if (wrapper.opts[k] === v) continue;
        wrapper.opts[k] = v;
        wrapper.pendingSync = true;
        wrapper.proc.stdin.write(`setoption name ${canonical} value ${v}\n`);
        continue;
      }
      if (line.startsWith('position ')) {
        if (!validPositionLine(line)) {
          write('info string bridge: invalid position\n');
          continue;
        }
        lastPosition = line;
        continue;
      }
      if (line.startsWith('batch ')) {
        freshGame = false;
        const parsed = parseBatch(line);
        if (!parsed) { write('info string bridge: invalid batch command\n'); continue; }
        batchNodes = parsed.nodes;
        batchQueue = parsed.positions;
        feedNextBatch();
        continue;
      }
      if (line.startsWith('go ')) {
        const skipCache = freshGame;
        freshGame = false;
        const parsedGo = parseSafeGo(line);
        if (!parsedGo) {
          write('info string bridge: invalid go command\n');
          continue;
        }
        if (parsedGo.kind === 'nodes' && lastPosition) {
          runNodeSearch(lastPosition, parsedGo.nodes, skipCache);
          continue;
        }
        search = { compact: false, key: null, stopped: false, exact: [], any: [] };
        wrapper.dirty = true;
        wrapper.pendingSync = true;
        if (lastPosition) wrapper.proc.stdin.write(`${lastPosition}\n`);
        wrapper.proc.stdin.write(`${parsedGo.cmd}\n`);
        continue;
      }
      if (line === 'stop') {
        batchQueue = [];
        if (search) { search.stopped = true; wrapper.proc.stdin.write('stop\n'); }
        continue;
      }
      if (line === 'quit') {
        shutdown(true);
        socket.end();
        return;
      }
      write('info string bridge: command not allowed\n');
    }
  });

  socket.on('close', () => shutdown(false));
  socket.on('error', () => shutdown(false));
};

const uciServer = USE_TLS
  ? tls.createServer({
      cert: TLS_CONFIG.cert,
      key: TLS_CONFIG.key,
      minVersion: 'TLSv1.2',
    }, handleConnection)
  : net.createServer(handleConnection);

uciServer.maxConnections = MAX_CONNS;
if (USE_TLS) {
  uciServer.on('tlsClientError', (err, sock) => {
    const remote = sock && sock.remoteAddress ? `${sock.remoteAddress}:${sock.remotePort}` : 'unknown';
    console.log(`[tls] ${remote} handshake failed: ${err.code || err.message}`);
  });
}

uciServer.listen(TCP_PORT, () => {
  const proto = USE_TLS ? 'TLS' : 'TCP (INSECURE)';
  console.log(`sf-bridge: ${proto} :${TCP_PORT} | cores=${CORES} spares=${SPARE_COUNT} (${DEFAULT_THREADS}t/${DEFAULT_HASH_MB}MB) maxConns=${MAX_CONNS} cache=${CACHE_MAX}`);
  if (!IS_PANEL) {
    for (const ifaces of Object.values(os.networkInterfaces())) {
      for (const i of ifaces || []) {
        if (i.family === 'IPv4' && !i.internal) console.log(`  LAN: ${i.address}:${TCP_PORT}`);
      }
    }
  }
  console.log(`  engine=${SF_PATH}`);
  console.log(`  tokenFile=${TOKEN_FILE} (mode 0600)`);
  if (TLS_CONFIG) {
    console.log(`  tlsFingerprint=${TLS_CONFIG.fingerprintColon}`);
  }
  prewarm();
});

const gracefulExit = () => {
  uciServer.close();
  while (spares.length > 0) terminateEngine(spares.pop());
  process.exit(0);
};
process.on('SIGINT', gracefulExit);
process.on('SIGTERM', gracefulExit);
