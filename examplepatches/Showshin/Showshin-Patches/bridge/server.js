/**
 * sf-bridge — Stockfish UCI over TCP bridge for Showshin's Patches.
 * Env: SERVER_PORT|PORT|TCP_PORT, SF_PATH, SF_CORES, SF_SPARES, SF_CACHE_MAX.
 */

'use strict';

const { spawn } = require('child_process');
const crypto = require('crypto');
const fs = require('fs');
const net = require('net');
const os = require('os');
const path = require('path');

const IS_PANEL = Boolean(process.env.SERVER_PORT || process.env.PORT);
const TCP_PORT = Number(process.env.SERVER_PORT || process.env.PORT || process.env.TCP_PORT || 7892);
const TOKEN_FILE = path.join(__dirname, 'token.txt');
const AUTH_TIMEOUT_MS = 10_000;
const RECYCLE_TIMEOUT_MS = 5_000;
const MAX_BATCH_POSITIONS = 16;
const MAX_BATCH_NODES = 100_000_000;
const CACHE_MAX = Math.max(0, Number(process.env.SF_CACHE_MAX ?? 4096));

const CORES = (() => {
  const fixed = Number(process.env.SF_CORES || 0);
  if (fixed > 0) return fixed;
  const seen = typeof os.availableParallelism === 'function' ? os.availableParallelism() : os.cpus().length;
  return Math.max(1, IS_PANEL ? Math.min(seen, 8) : seen);
})();

const SPARE_COUNT = Math.max(0, Number(process.env.SF_SPARES ?? (CORES >= 8 ? 2 : 1)));
const DEFAULT_THREADS = CORES >= 8 ? Math.ceil(Math.min(32, CORES) / 2) : Math.min(32, CORES);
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

const TOKEN = fs.existsSync(TOKEN_FILE)
  ? fs.readFileSync(TOKEN_FILE, 'utf8').trim()
  : (() => {
      const t = crypto.randomBytes(16).toString('hex');
      fs.writeFileSync(TOKEN_FILE, t, 'utf8');
      return t;
    })();
const TOKEN_BUF = Buffer.from(TOKEN, 'utf8');

function validToken(candidate) {
  const buf = Buffer.from(candidate, 'utf8');
  return buf.length === TOKEN_BUF.length && crypto.timingSafeEqual(buf, TOKEN_BUF);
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

function parseBatch(line) {
  const parts = line.split('\t');
  const header = parts.length >= 2 && /^batch\s+(\d+)$/.exec(parts[0].trim());
  const nodes = header ? Number(header[1]) : 0;
  const positions = parts.slice(1);
  if (!Number.isSafeInteger(nodes) || nodes <= 0 || nodes > MAX_BATCH_NODES) return null;
  if (positions.length === 0 || positions.length > MAX_BATCH_POSITIONS) return null;
  if (positions.some((p) => !p.startsWith('position ') || p.includes('\n') || p.includes('\r'))) return null;
  return { nodes, positions };
}

const uciServer = net.createServer((socket) => {
  const remote = `${socket.remoteAddress}:${socket.remotePort}`;
  socket.setEncoding('utf8');
  socket.setNoDelay(true);
  const write = (s) => { if (!socket.destroyed && socket.writable) socket.write(s); };
  write(`sf-bridge 1 cores ${CORES} batch 1\n`);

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
      console.log(`[tcp] ${remote} auth timeout`);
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
    console.log(`[tcp] ${remote} disconnected${cleanQuit ? ' (recycled)' : ''}`);
  };

  socket.on('data', (chunk) => {
    buffer += chunk;
    let idx;
    while ((idx = buffer.indexOf('\n')) >= 0) {
      const line = buffer.slice(0, idx).replace(/\r$/, '');
      buffer = buffer.slice(idx + 1);

      if (!authed) {
        const m = /^auth\s+(\S+)$/.exec(line.trim());
        if (m && validToken(m[1])) {
          authed = true;
          clearTimeout(authTimer);
          write('auth ok\n');
          console.log(`[tcp] ${remote} authenticated`);
          attachEngine();
        } else {
          write('auth fail\n');
          socket.end();
        }
        continue;
      }
      if (!wrapper || !wrapper.alive) continue;

      if (warmBannerPending && line === 'uci') {
        warmBannerPending = false;
        write(cachedBanner);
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
        if (m) {
          const k = m[1].toLowerCase(), v = Number(m[2]);
          if (wrapper.opts[k] === v) continue;
          wrapper.opts[k] = v;
        }
        wrapper.pendingSync = true;
        wrapper.proc.stdin.write(line + '\n');
        continue;
      }
      if (line.startsWith('position ')) {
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
        // Explicit ucinewgame before standalone go (e.g. BridgeBenchmark) measures real Stockfish, not cache.
        const skipCache = freshGame;
        freshGame = false;
        const m = /^go\s+nodes\s+(\d+)$/.exec(line.trim());
        const nodes = m ? Number(m[1]) : 0;
        if (Number.isSafeInteger(nodes) && nodes > 0 && lastPosition) {
          runNodeSearch(lastPosition, nodes, skipCache);
          continue;
        }
        search = { compact: false, key: null, stopped: false, exact: [], any: [] };
        wrapper.dirty = true;
        wrapper.pendingSync = true;
        if (lastPosition) wrapper.proc.stdin.write(`${lastPosition}\n`);
        wrapper.proc.stdin.write(`${line}\n`);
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
      wrapper.proc.stdin.write(line + '\n');
    }
  });

  socket.on('close', () => shutdown(false));
  socket.on('error', () => shutdown(false));
});

uciServer.listen(TCP_PORT, () => {
  console.log(`sf-bridge: TCP :${TCP_PORT} | cores=${CORES} spares=${SPARE_COUNT} (${DEFAULT_THREADS}t/${DEFAULT_HASH_MB}MB) cache=${CACHE_MAX}`);
  if (!IS_PANEL) {
    for (const ifaces of Object.values(os.networkInterfaces())) {
      for (const i of ifaces || []) {
        if (i.family === 'IPv4' && !i.internal) console.log(`  LAN: ${i.address}:${TCP_PORT}`);
      }
    }
  }
  console.log(`  engine=${SF_PATH} token=${TOKEN.slice(0, 8)}...${TOKEN.slice(-6)}`);
  prewarm();
});

const gracefulExit = () => {
  uciServer.close();
  while (spares.length > 0) terminateEngine(spares.pop());
  process.exit(0);
};
process.on('SIGINT', gracefulExit);
process.on('SIGTERM', gracefulExit);
