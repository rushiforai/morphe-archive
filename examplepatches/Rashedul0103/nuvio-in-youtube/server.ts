import express from 'express';
import dns from 'node:dns/promises';
import http from 'node:http';
import https from 'node:https';
import type { RequestOptions } from 'node:http';
import { Readable } from 'node:stream';
import net from 'node:net';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const PORT = Number(process.env.PORT || 3000);
const isProduction = process.env.NODE_ENV === 'production';

const FETCH_TIMEOUT_MS = 10_000;
const MAX_JSON_BYTES = 5 * 1024 * 1024;
const MAX_SUBTITLE_BYTES = 2 * 1024 * 1024;

function ipv4ToNumber(ip: string): number {
  return ip.split('.').reduce((value, part) => ((value << 8) | Number(part)) >>> 0, 0);
}
function inIpv4Cidr(ipNumber: number, network: number, prefix: number): boolean {
  const mask = prefix === 0 ? 0 : (0xffffffff << (32 - prefix)) >>> 0;
  return (ipNumber & mask) === (network & mask);
}
function isPrivateIp(ip: string): boolean {
  if (net.isIPv4(ip)) {
    const value = ipv4ToNumber(ip);
    const blocked: Array<[number, number]> = [
      [0x00000000, 8], [0x0a000000, 8], [0x64400000, 10],
      [0x7f000000, 8], [0xa9fe0000, 16], [0xac100000, 12],
      [0xc0000000, 24], [0xc0000200, 24], [0xc0586300, 24],
      [0xc0a80000, 16], [0xc6120000, 15], [0xc6336400, 24],
      [0xcb007100, 24], [0xe0000000, 4], [0xf0000000, 4],
    ];
    return blocked.some(([network, prefix]) => inIpv4Cidr(value, network, prefix));
  }
  if (net.isIPv6(ip)) {
    const normalized = ip.toLowerCase().split('%')[0];
    if (normalized === '::' || normalized === '::1') return true;
    if (normalized.startsWith('::ffff:')) {
      const mapped = normalized.slice(7);
      if (net.isIPv4(mapped)) return isPrivateIp(mapped);
      const parts = mapped.split(':');
      if (parts.length === 2) {
        const value = Number.parseInt(parts[0], 16) * 0x10000 + Number.parseInt(parts[1], 16);
        return isPrivateIp([24, 16, 8, 0].map(shift => (value >>> shift) & 255).join('.'));
      }
      return true;
    }
    const first = Number.parseInt(normalized.split(':')[0] || '0', 16);
    const inGlobalUnicast = first >= 0x2000 && first <= 0x3fff;
    return !inGlobalUnicast || (first & 0xfe00) === 0xfc00 ||
      (first & 0xffc0) === 0xfe80 || first === 0xff00 || normalized.startsWith('2001:db8:');
  }
  return true;
}
type PublicAddress = { address: string; family: 4 | 6 };
async function resolvePublicAddress(hostname: string): Promise<PublicAddress> {
  const host = hostname.replace(/^\\[|\\]$/g, '').toLowerCase();
  const family = net.isIP(host);
  if (family) {
    if (isPrivateIp(host)) throw new Error('Private or reserved IP addresses are blocked by the proxy.');
    return { address: host, family: family as 4 | 6 };
  }
  const records = await dns.lookup(host, { all: true, verbatim: true });
  if (records.length === 0 || records.some(record => isPrivateIp(record.address))) {
    throw new Error('Host resolves to a private or reserved network address.');
  }
  // Prefer IPv4 when available for broader outbound-network compatibility.
  const selected = records.find(record => record.family === 4) ?? records[0];
  return { address: selected.address, family: selected.family as 4 | 6 };
}
async function resolvePublicAddressWithSignal(hostname: string, signal: AbortSignal): Promise<PublicAddress> {
  return new Promise((resolve, reject) => {
    const abort = () => {
      signal.removeEventListener('abort', abort);
      reject(new DOMException('The operation was aborted.', 'AbortError'));
    };
    if (signal.aborted) {
      abort();
      return;
    }
    signal.addEventListener('abort', abort, { once: true });
    resolvePublicAddress(hostname).then(
      value => {
        signal.removeEventListener('abort', abort);
        resolve(value);
      },
      error => {
        signal.removeEventListener('abort', abort);
        reject(error);
      }
    );
  });
}

async function fetchPinned(target: URL, headers: Record<string, string>, signal: AbortSignal): Promise<Response> {
  const pinned = await resolvePublicAddressWithSignal(target.hostname, signal);
  const hostname = target.hostname.replace(/^\\[|\\]$/g, '');
  const transport = target.protocol === 'https:' ? https : http;
  return new Promise<Response>((resolve, reject) => {
    const lookup = ((
      _hostname: string, options: unknown, callback: (...args: unknown[]) => void
    ) => {
      if (typeof options === 'object' && options !== null && 'all' in options && Boolean((options as {all?: boolean}).all)) {
        callback(null, [{ address: pinned.address, family: pinned.family }]);
      } else callback(null, pinned.address, pinned.family);
    }) as NonNullable<RequestOptions['lookup']>;
    const request = transport.request({
      protocol: target.protocol, hostname, port: target.port || undefined,
      path: `${target.pathname}${target.search}`, method: 'GET',
      headers: { ...headers, 'Accept-Encoding': 'identity' }, lookup,
      servername: net.isIP(hostname) ? undefined : hostname,
    }, incoming => {
      const responseHeaders = new Headers();
      for (const [key, value] of Object.entries(incoming.headers)) {
        if (typeof value === 'string') responseHeaders.set(key, value);
        else if (Array.isArray(value)) for (const entry of value) responseHeaders.append(key, entry);
      }
      const status = incoming.statusCode ?? 502;
      const body = status === 204 || status === 205 || status === 304
        ? null : Readable.toWeb(incoming) as ReadableStream<Uint8Array>;
      resolve(new Response(body, { status, statusText: incoming.statusMessage, headers: responseHeaders }));
    });
    const abortRequest = () => request.destroy(new DOMException('The operation was aborted.', 'AbortError'));
    const removeAbortListener = () => signal.removeEventListener('abort', abortRequest);
    request.once('error', error => {
      removeAbortListener();
      reject(error);
    });
    request.once('close', removeAbortListener);
    request.once('response', response => response.once('close', removeAbortListener));
    if (signal.aborted) { abortRequest(); return; }
    signal.addEventListener('abort', abortRequest, { once: true });
    request.end();
  });
}

async function validateExternalUrl(raw: string): Promise<URL> {
  if (!raw || typeof raw !== 'string') {
    throw new Error('Missing URL.');
  }
  const normalized = raw.trim().replace(/^stremio:\/\//i, 'https://');
  let parsed: URL;
  try {
    parsed = new URL(normalized);
  } catch {
    throw new Error('Invalid URL format.');
  }
  if (parsed.protocol !== 'https:' && parsed.protocol !== 'http:') {
    throw new Error('Only HTTP and HTTPS URLs are allowed.');
  }
  const host = parsed.hostname.toLowerCase();
  if (
    host === 'localhost' ||
    host.endsWith('.localhost') ||
    host.endsWith('.local') ||
    host.endsWith('.internal')
  ) {
    throw new Error('Local network addresses are blocked by the web preview proxy.');
  }
  if (parsed.username || parsed.password) {
    throw new Error('URLs containing embedded credentials are not accepted.');
  }
  try {
    await resolvePublicAddress(host);
  } catch (err) {
    if (err instanceof Error && /private|reserved/.test(err.message)) throw err;
    throw new Error(`Could not resolve a public address for host "${host}".`);
  }
  return parsed;
}

const MAX_REDIRECTS = 5;

async function fetchWithValidatedRedirects(
  initialUrl: URL,
  headers: Record<string, string>,
  signal: AbortSignal
): Promise<Response> {
  let currentUrl = initialUrl;
  for (let hop = 0; hop <= MAX_REDIRECTS; hop += 1) {
    const response = await fetchPinned(currentUrl, headers, signal);
    const isRedirect =
      response.status === 301 ||
      response.status === 302 ||
      response.status === 303 ||
      response.status === 307 ||
      response.status === 308;
    if (!isRedirect) {
      return response;
    }
    const location = response.headers.get('location');
    if (!location) {
      return response;
    }
    const nextUrl = new URL(location, currentUrl);
    if (currentUrl.protocol === 'https:' && nextUrl.protocol === 'http:') {
      await response.body?.cancel().catch(() => {});
      throw new Error('Blocked HTTPS-to-HTTP redirect.');
    }
    await response.body?.cancel().catch(() => {});
    currentUrl = await validateExternalUrl(nextUrl.toString());
  }
  throw new Error('Too many redirects while fetching external resource.');
}

function srtToVtt(raw: string): string {
  const cleaned = raw.replace(/^\uFEFF/, '').replace(/\r\n/g, '\n').replace(/\r/g, '\n');
  if (cleaned.trimStart().startsWith('WEBVTT')) {
    return cleaned;
  }
  const converted = cleaned.replace(
    /(\d{2}:\d{2}:\d{2}),(\d{3})\s*-->\s*(\d{2}:\d{2}:\d{2}),(\d{3})/g,
    '$1.$2 --> $3.$4'
  );
  return `WEBVTT\n\n${converted}`;
}

async function readLimitedText(response: Response, limitBytes: number): Promise<string> {
  const reader = response.body?.getReader();
  if (!reader) return '';
  const chunks: Uint8Array[] = [];
  let total = 0;
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    if (value) {
      total += value.byteLength;
      if (total > limitBytes) {
        reader.cancel().catch(() => {});
        throw new Error('Response exceeded maximum allowed size.');
      }
      chunks.push(value);
    }
  }
  const combined = new Uint8Array(total);
  let offset = 0;
  for (const chunk of chunks) {
    combined.set(chunk, offset);
    offset += chunk.byteLength;
  }
  return new TextDecoder('utf-8').decode(combined);
}

async function handleJsonProxy(
  req: express.Request,
  res: express.Response,
  invalidJsonMessage: string,
  userAgent: string
): Promise<void> {
  const rawUrl = req.body?.url;
  let targetUrl: URL;
  try {
    targetUrl = await validateExternalUrl(rawUrl);
  } catch (err) {
    res.status(400).json({
      error: err instanceof Error ? err.message : 'Invalid URL.',
    });
    return;
  }

  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), FETCH_TIMEOUT_MS);

  try {
    const upstream = await fetchWithValidatedRedirects(
      targetUrl,
      {
        Accept: 'application/json',
        'User-Agent': userAgent,
      },
      controller.signal
    );

    if (!upstream.ok) {
      await upstream.body?.cancel().catch(() => {});
      const status =
        upstream.status === 400 ||
        upstream.status === 401 ||
        upstream.status === 403 ||
        upstream.status === 404 ||
        upstream.status === 408 ||
        upstream.status === 410 ||
        upstream.status === 429
          ? upstream.status
          : 502;
      res.status(status).json({
        error: `Remote server returned HTTP ${upstream.status} ${upstream.statusText || ''}`.trim(),
      });
      return;
    }

    const text = await readLimitedText(upstream, MAX_JSON_BYTES);
    let data: unknown;
    try {
      data = JSON.parse(text);
    } catch {
      res.status(502).json({ error: invalidJsonMessage });
      return;
    }

    res.setHeader('Cache-Control', 'no-store');
    res.json(data);
  } catch (err) {
    if (err instanceof Error && err.name === 'AbortError') {
      res.status(504).json({ error: 'Request timed out after 10 seconds.' });
      return;
    }
    res.status(502).json({
      error: err instanceof Error ? err.message : 'Unable to reach remote server.',
    });
  } finally {
    clearTimeout(timer);
  }
}

async function startServer() {
  const app = express();
  app.disable('x-powered-by');
  app.use(express.json({ limit: '256kb' }));

  // Privacy-first Stremio addon JSON proxy:
  // Uses POST body so private manifest URLs (containing debrid/API keys) never appear in query strings or access logs.
  app.post('/api/stremio/proxy', async (req, res) => {
    await handleJsonProxy(
      req,
      res,
      'Addon did not return valid JSON. Make sure the link ends with /manifest.json.',
      'TubeStream-StremioPreview/1.0'
    );
  });

  // Fetches an external subtitle file (.srt or .vtt) and serves clean WebVTT for the HTML5 player.
  app.post('/api/stremio/subtitle', async (req, res) => {
    const rawUrl = req.body?.url;
    let targetUrl: URL;
    try {
      targetUrl = await validateExternalUrl(rawUrl);
    } catch (err) {
      res.status(400).json({
        error: err instanceof Error ? err.message : 'Invalid subtitle URL.',
      });
      return;
    }

    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), FETCH_TIMEOUT_MS);

    try {
      const upstream = await fetchWithValidatedRedirects(
        targetUrl,
        { 'User-Agent': 'TubeStream-StremioPreview/1.0' },
        controller.signal
      );

      if (!upstream.ok) {
        await upstream.body?.cancel().catch(() => {});
        const status =
          upstream.status === 400 ||
          upstream.status === 401 ||
          upstream.status === 403 ||
          upstream.status === 404 ||
          upstream.status === 408 ||
          upstream.status === 410 ||
          upstream.status === 429
            ? upstream.status
            : 502;
        res.status(status).json({ error: `Subtitle server returned HTTP ${upstream.status}.` });
        return;
      }

      const rawText = await readLimitedText(upstream, MAX_SUBTITLE_BYTES);
      const vtt = srtToVtt(rawText);
      res.setHeader('Content-Type', 'text/vtt; charset=utf-8');
      res.setHeader('Cache-Control', 'no-store');
      res.send(vtt);
    } catch (err) {
      if (err instanceof Error && err.name === 'AbortError') {
        res.status(504).json({ error: 'Subtitle download timed out.' });
        return;
      }
      res.status(502).json({
        error: err instanceof Error ? err.message : 'Could not fetch subtitle track.',
      });
    } finally {
      clearTimeout(timer);
    }
  });

  const httpServer = http.createServer(app);

  if (!isProduction) {
    const fs = await import('node:fs/promises');
    const { createServer: createViteServer } = await import('vite');

    // HMR is disabled in this environment; Vite 8's CSS transforms still import style helpers
    // from /@vite/client, so serve a WebSocket-free shim providing the exact 5 exports.
    app.get('/@vite/client', (_req, res) => {
      res.setHeader('Content-Type', 'application/javascript; charset=utf-8');
      res.setHeader('Cache-Control', 'no-store');
      res.send(`
const sheets = new Map();

export function updateStyle(id, content) {
  let style = sheets.get(id);
  if (!style) {
    style = document.createElement('style');
    style.setAttribute('type', 'text/css');
    style.setAttribute('data-vite-dev-id', id);
    document.head.appendChild(style);
    sheets.set(id, style);
  }
  style.textContent = content;
}

export function removeStyle(id) {
  const style = sheets.get(id);
  if (style) {
    style.remove();
    sheets.delete(id);
  }
}

export function createHotContext() {
  return {
    data: {},
    accept() {},
    acceptExports() {},
    dispose() {},
    prune() {},
    invalidate() {},
    decline() {},
    on() {},
    off() {},
    send() {},
  };
}

export function injectQuery(url, queryToInject) {
  if (!url || !queryToInject) return url;
  const sep = url.includes('?') ? '&' : '?';
  return url + sep + queryToInject;
}

export class ErrorOverlay extends HTMLElement {}
`);
    });

    const vite = await createViteServer({
      server: {
        middlewareMode: true,
        hmr: false,
      },
      appType: 'custom',
    });

    app.use(vite.middlewares);

    app.use('*', async (req, res, next) => {
      if (req.originalUrl.startsWith('/api/')) {
        next();
        return;
      }
      try {
        const indexPath = path.resolve(__dirname, 'index.html');
        const template = await fs.readFile(indexPath, 'utf-8');
        let html = await vite.transformIndexHtml(req.originalUrl, template);
        html = html.replace(/<script\s+type="module"\s+src="\/@vite\/client"><\/script>/g, '');
        res.status(200).set({ 'Content-Type': 'text/html' }).end(html);
      } catch (e) {
        vite.ssrFixStacktrace(e as Error);
        next(e);
      }
    });
  } else {
    const distPath = path.resolve(__dirname, 'dist');
    app.use(express.static(distPath));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distPath, 'index.html'));
    });
  }

  httpServer.listen(PORT, '0.0.0.0', () => {
    console.log(`TubeStream server listening on http://localhost:${PORT}`);
  });
}

startServer().catch((err) => {
  console.error('Failed to start server:', err);
  process.exit(1);
});
