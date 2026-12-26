/**
 * Checks sf-bridge end-to-end the way NetEngine does:
 *   1. Verifies bad tokens are rejected ("auth fail").
 *   2. Verifies pipelined auth + uci + setoption + isready + single position search.
 *   3. Verifies "batch 1" multi-position chunk search streams back all bestmoves in order.
 *
 *   node test-tcp.mjs
 *   TEST_NODES=300000 node test-tcp.mjs
 *   TEST_HOST=192.168.1.10 TCP_PORT=7892 node test-tcp.mjs
 */
import net from 'node:net';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const dir = path.dirname(fileURLToPath(import.meta.url));
const TOKEN = process.env.TEST_TOKEN || fs.readFileSync(path.join(dir, 'token.txt'), 'utf8').trim();
const HOST = process.env.TEST_HOST || '127.0.0.1';
const PORT = Number(process.env.TCP_PORT || 7892);
const NODES = Number(process.env.TEST_NODES || 100_000);

function openSession() {
  const socket = new net.Socket().connect(PORT, HOST);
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
    if (!greeting.startsWith('sf-bridge 1 cores ') || !greeting.endsWith(' batch 1')) {
      throw new Error(`Unexpected greeting: ${greeting}`);
    }
    s.send('auth wrong-token-should-fail');
    const answer = await s.nextLine();
    if (answer !== 'auth fail') throw new Error(`Expected auth fail, got: ${answer}`);
    s.close();
  }

  // 2. Pipelined NetEngine handshake + single search + 3-position batch search
  const started = Date.now();
  const s = openSession();
  const greeting = await s.nextLine();
  console.log(`server: ${greeting}`);

  // Exact pipelined opening NetEngine sends
  s.send(`auth ${TOKEN}\nuci\nsetoption name Threads value ${Number(process.env.TEST_THREADS || 4)}\nsetoption name Hash value 64\nisready`);
  const auth = await s.nextLine();
  if (auth !== 'auth ok') throw new Error(`AUTH FAILED: ${auth}`);
  await s.until('uciok');
  await s.until('readyok');

  s.send('setoption name MultiPV value 2');
  s.send('ucinewgame');
  s.send('position fen r1bq1rk1/pp2ppbp/2np1np1/8/2BNP3/2N1BP2/PPPQ2PP/R3K2R w KQ - 0 10');
  s.send(`go nodes ${NODES}`);
  const bm1 = await s.until('bestmove');
  console.log(`single search: ${bm1}`);

  // 3. Batch 1 test (3 positions in 1 TCP write)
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
