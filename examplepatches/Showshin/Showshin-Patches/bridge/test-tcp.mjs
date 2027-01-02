/**
 * Checks sf-bridge end-to-end the way NetEngine does (TLS + HMAC-SHA256 auth + hardening):
 *   1. Verifies bad tokens are rejected ("auth fail").
 *   2. Verifies pipelined HMAC auth + uci + setoption + isready + single position search.
 *   3. Verifies "batch 1" multi-position chunk search streams back all bestmoves in order.
 *   4. Verifies disallowed UCI/setoption commands are blocked.
 *
 *   node test-tcp.mjs
 *   TEST_NODES=300000 node test-tcp.mjs
 *   TEST_HOST=192.168.1.10 TCP_PORT=7892 node test-tcp.mjs
 */
import crypto from 'node:crypto';
import fs from 'node:fs';
import net from 'node:net';
import path from 'node:path';
import tls from 'node:tls';
import { fileURLToPath } from 'node:url';

const dir = path.dirname(fileURLToPath(import.meta.url));
const TOKEN = process.env.TEST_TOKEN || fs.readFileSync(path.join(dir, 'token.txt'), 'utf8').trim();
const HOST = process.env.TEST_HOST || '127.0.0.1';
const PORT = Number(process.env.TCP_PORT || 7892);
const NODES = Number(process.env.TEST_NODES || 100_000);
const USE_TLS = process.env.SF_INSECURE_TCP !== '1';
const PIN_FP = (process.env.TEST_FINGERPRINT || '').replace(/[:\s]/g, '').toUpperCase();

function hmacAuth(token, greeting) {
  const m = /\bnonce\s+([0-9a-f]{32})\b/i.exec(greeting);
  if (!m) throw new Error(`Missing nonce in greeting: ${greeting}`);
  const mac = crypto.createHmac('sha256', token).update(`sf-bridge:${m[1]}`, 'utf8').digest('hex');
  return `auth hmac ${mac}`;
}

function openSession() {
  const socket = USE_TLS
    ? tls.connect({
        host: HOST,
        port: PORT,
        rejectUnauthorized: false,
        checkServerIdentity: () => undefined,
      })
    : new net.Socket().connect(PORT, HOST);

  if (USE_TLS && PIN_FP) {
    socket.once('secureConnect', () => {
      const peer = socket.getPeerCertificate(true);
      const fp = (peer && peer.fingerprint256 ? peer.fingerprint256 : '').replace(/:/g, '').toUpperCase();
      if (fp !== PIN_FP) socket.destroy(new Error(`Fingerprint mismatch: ${fp}`));
    });
  }

  socket.setEncoding('utf8');
  socket.setNoDelay(true);
  let buffer = '';
  const queue = [];
  let waiter = null;

  socket.on('data', (chunk) => {
    buffer += chunk;
    let idx;
    while ((idx = buffer.indexOf('\n')) >= 0) {
      const line = buffer.slice(0, idx).trim();
      buffer = buffer.slice(idx + 1);
      if (!line) continue;
      if (waiter) { const w = waiter; waiter = null; w(line); } else queue.push(line);
    }
  });

  const nextLine = () => new Promise((resolve, reject) => {
    if (queue.length) return resolve(queue.shift());
    const onErr = (e) => { waiter = null; reject(e); };
    const onClose = () => { waiter = null; reject(new Error('socket closed')); };
    socket.once('error', onErr);
    socket.once('close', onClose);
    waiter = (line) => {
      socket.off('error', onErr);
      socket.off('close', onClose);
      resolve(line);
    };
  });

  const until = async (prefix) => {
    for (;;) {
      const line = await nextLine();
      if (line.startsWith(prefix)) return line;
    }
  };

  return {
    socket,
    send: (line) => socket.write(line + '\n'),
    nextLine,
    until,
    close: () => socket.end(),
  };
}

const timer = setTimeout(() => {
  console.error('timed out after 60 s');
  process.exit(1);
}, 60_000);

try {
  // 1. Wrong token must be rejected
  {
    const s = openSession();
    const greeting = await s.nextLine();
    if (!greeting.startsWith('sf-bridge 2 cores ') || !greeting.includes(' batch 1') || !greeting.includes(' nonce ')) {
      throw new Error(`Unexpected greeting: ${greeting}`);
    }
    s.send(hmacAuth('wrong-token-should-fail', greeting));
    const answer = await s.nextLine();
    if (answer !== 'auth fail') throw new Error(`Expected auth fail, got: ${answer}`);
    s.close();
  }

  // 2. Pipelined NetEngine handshake + single search + 3-position batch search
  const started = Date.now();
  const s = openSession();
  const greeting = await s.nextLine();
  console.log(`server: ${greeting}`);

  s.send(`${hmacAuth(TOKEN, greeting)}\nuci\nsetoption name Threads value ${Number(process.env.TEST_THREADS || 4)}\nsetoption name Hash value 64\nisready`);
  const auth = await s.nextLine();
  if (auth !== 'auth ok') throw new Error(`AUTH FAILED: ${auth}`);
  await s.until('uciok');
  await s.until('readyok');

  // Verify disallowed setoption & raw UCI commands are rejected
  s.send('setoption name EvalFile value /etc/passwd');
  const blockedOpt = await s.nextLine();
  if (!blockedOpt.includes('option not allowed')) throw new Error(`Expected blocked option, got: ${blockedOpt}`);
  s.send('eval');
  const blockedCmd = await s.nextLine();
  if (!blockedCmd.includes('command not allowed')) throw new Error(`Expected blocked command, got: ${blockedCmd}`);

  s.send('setoption name MultiPV value 2');
  s.send('ucinewgame');
  s.send('position fen r1bq1rk1/pp2ppbp/2np1np1/8/2BNP3/2N1BP2/PPPQ2PP/R3K2R w KQ - 0 10');
  s.send(`go nodes ${NODES}`);
  const bm1 = await s.until('bestmove');
  console.log(`single search: ${bm1}`);

  // 3. Batch 1 test (3 positions in 1 write)
  s.send('ucinewgame');
  const batchCmd = [
    `batch ${NODES}`,
    'position startpos moves e2e4',
    'position startpos moves e2e4 c7c5',
    'position startpos moves e2e4 c7c5 g1f3',
  ].join('\t');
  s.send(batchCmd);
  const b1 = await s.until('bestmove');
  const b2 = await s.until('bestmove');
  const b3 = await s.until('bestmove');
  console.log(`batch 1 (3 positions): ${b1.split(' ')[1]}, ${b2.split(' ')[1]}, ${b3.split(' ')[1]}`);

  // 4. searchmoves must be accepted and restrict the root move
  s.send('ucinewgame');
  s.send('position startpos');
  s.send('go nodes 20000 searchmoves a2a3 h2h3');
  const sm = await s.until('bestmove');
  if (!/^bestmove (a2a3|h2h3)\b/.test(sm)) throw new Error(`searchmoves ignored or rejected: ${sm}`);
  console.log(`searchmoves: ${sm}`);

  s.send('quit');
  s.close();
  console.log(`ALL_BRIDGE_TESTS_PASSED in ${((Date.now() - started) / 1000).toFixed(2)} s`);
  clearTimeout(timer);
  process.exit(0);
} catch (err) {
  console.error('TEST FAILED:', err);
  clearTimeout(timer);
  process.exit(1);
}
