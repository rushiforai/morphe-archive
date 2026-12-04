import express from 'express';
import { spawn } from 'node:child_process';
import crypto from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import zlib from 'node:zlib';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const BUNDLES_DIR = path.join(__dirname, 'bundles');
const DEFAULT_BUNDLE_FILENAME = 'patches-2.9.9-blitzer-v7.mpp';
const GITHUB_REPO = 'v1rtu0s/morphe-googlemaps-blitzer';
const GITHUB_BRANCH = 'main';
const GITHUB_RAW_BASE = `https://raw.githubusercontent.com/${GITHUB_REPO}/${GITHUB_BRANCH}`;
const STATIC_BUNDLE_JSON_PATH = path.join(__dirname, 'patches-bundle.json');

function resolveListenPort(): number {
  const portEq = process.argv.find((a) => a.startsWith('--port='));
  if (portEq) {
    const cliPort = Number(portEq.slice('--port='.length));
    if (Number.isFinite(cliPort) && cliPort > 0) return cliPort;
  }
  const portArgIdx = process.argv.indexOf('--port');
  if (portArgIdx >= 0 && process.argv[portArgIdx + 1]) {
    const cliPort = Number(process.argv[portArgIdx + 1]);
    if (Number.isFinite(cliPort) && cliPort > 0) return cliPort;
  }
  const envPort = process.env.PORT;
  const nginxPort = process.env.NGINX_PORT;
  if (envPort && envPort !== nginxPort) {
    const parsed = Number(envPort);
    if (Number.isFinite(parsed) && parsed > 0) return parsed;
  }
  const fallback = Number(process.env.DEFAULT_APP_PORT || 3000);
  return Number.isFinite(fallback) && fallback > 0 ? fallback : 3000;
}

function resolveListenHost(): string {
  const hostEq = process.argv.find((a) => a.startsWith('--host='));
  if (hostEq && hostEq.length > '--host='.length) {
    return hostEq.slice('--host='.length);
  }
  const hostArgIdx = process.argv.indexOf('--host');
  if (hostArgIdx >= 0 && process.argv[hostArgIdx + 1]) {
    return process.argv[hostArgIdx + 1];
  }
  return '0.0.0.0';
}

const PORT = resolveListenPort();
const HOST = resolveListenHost();

interface BundleManifest {
  name: string;
  version: string;
  description: string;
  timestampMs: number | null;
}

interface BundleRecord {
  absPath: string;
  filename: string;
  bytes: number;
  sha256: string;
  mtimeMs: number;
  createdAt: string;
  version: string;
  name: string;
  description: string;
}

function readZipEntryText(zipBuf: Buffer, targetName: string): string | null {
  let eocdOffset = -1;
  const minOffset = Math.max(0, zipBuf.length - 65557);
  for (let i = zipBuf.length - 22; i >= minOffset; i--) {
    if (zipBuf.readUInt32LE(i) === 0x06054b50) {
      eocdOffset = i;
      break;
    }
  }
  if (eocdOffset < 0) return null;

  const centralDirSize = zipBuf.readUInt32LE(eocdOffset + 12);
  const centralDirOffset = zipBuf.readUInt32LE(eocdOffset + 16);
  let pos = centralDirOffset;
  const end = Math.min(zipBuf.length, centralDirOffset + centralDirSize);

  while (pos + 46 <= end && zipBuf.readUInt32LE(pos) === 0x02014b50) {
    const method = zipBuf.readUInt16LE(pos + 10);
    const compSize = zipBuf.readUInt32LE(pos + 20);
    const nameLen = zipBuf.readUInt16LE(pos + 28);
    const extraLen = zipBuf.readUInt16LE(pos + 30);
    const commentLen = zipBuf.readUInt16LE(pos + 32);
    const localHeaderOffset = zipBuf.readUInt32LE(pos + 42);
    const entryName = zipBuf.subarray(pos + 46, pos + 46 + nameLen).toString('utf8');

    if (entryName === targetName) {
      if (localHeaderOffset + 30 > zipBuf.length) return null;
      const localNameLen = zipBuf.readUInt16LE(localHeaderOffset + 26);
      const localExtraLen = zipBuf.readUInt16LE(localHeaderOffset + 28);
      const dataStart = localHeaderOffset + 30 + localNameLen + localExtraLen;
      const dataSlice = zipBuf.subarray(dataStart, dataStart + compSize);
      if (method === 0) return dataSlice.toString('utf8');
      if (method === 8) return zlib.inflateRawSync(dataSlice).toString('utf8');
      return null;
    }

    pos += 46 + nameLen + extraLen + commentLen;
  }
  return null;
}

function parseManifest(raw: string | null): BundleManifest {
  const fields: Record<string, string> = {};
  if (raw) {
    let currentKey = '';
    for (const line of raw.split(/\r?\n/)) {
      if (!line) continue;
      if (line.startsWith(' ') && currentKey) {
        const prev = fields[currentKey] || '';
        const cont = line.slice(1);
        const sep = prev && !prev.endsWith(' ') && cont && !cont.startsWith(' ') ? ' ' : '';
        fields[currentKey] = prev + sep + cont;
      } else {
        const idx = line.indexOf(':');
        if (idx > 0) {
          currentKey = line.slice(0, idx).trim();
          fields[currentKey] = line.slice(idx + 1).trim();
        }
      }
    }
  }
  const tsNum = fields.Timestamp ? Number(fields.Timestamp) : NaN;
  return {
    name: fields.Name || 'Ungoogled Maps patches',
    version: fields.Version || '2.9.9-blitzer.7',
    description:
      fields.Description ||
      'Google Maps patches with live Blitzer.de speed cameras, always-visible navigation map icons, route-locked alerts, and bottom-sheet occlusion.',
    timestampMs: Number.isFinite(tsNum) && tsNum > 0 ? tsNum : null,
  };
}

let cachedRecord: BundleRecord | null = null;
let bundleBuildPromise: Promise<void> | null = null;

function resolveLatestBundlePath(): string {
  if (fs.existsSync(BUNDLES_DIR)) {
    const mppFiles = fs
      .readdirSync(BUNDLES_DIR)
      .filter((f) => f.endsWith('.mpp'))
      .map((f) => {
        const abs = path.join(BUNDLES_DIR, f);
        const stat = fs.statSync(abs);
        return { abs, size: stat.size, mtimeMs: stat.mtimeMs };
      })
      .filter((entry) => entry.size > 200_000)
      .sort((a, b) => b.mtimeMs - a.mtimeMs);

    if (mppFiles.length > 0) {
      return mppFiles[0].abs;
    }
  }
  return path.join(BUNDLES_DIR, DEFAULT_BUNDLE_FILENAME);
}

async function ensureBundlePresent(): Promise<string> {
  const latest = resolveLatestBundlePath();
  if (fs.existsSync(latest) && fs.statSync(latest).size > 200_000) {
    return latest;
  }
  if (!bundleBuildPromise) {
    bundleBuildPromise = new Promise<void>((resolve, reject) => {
      const scriptAbs = path.join(__dirname, 'scripts', 'build-v6-bundle.sh');
      const child = spawn('bash', [scriptAbs], {
        cwd: __dirname,
        stdio: 'ignore',
      });
      child.on('close', (code) => {
        bundleBuildPromise = null;
        const built = resolveLatestBundlePath();
        if (code === 0 && fs.existsSync(built) && fs.statSync(built).size > 200_000) {
          resolve();
        } else {
          reject(new Error(`Bundle build script exited with code ${code ?? 1}`));
        }
      });
      child.on('error', (err) => {
        bundleBuildPromise = null;
        reject(err);
      });
    });
  }
  await bundleBuildPromise;
  return resolveLatestBundlePath();
}

function getBundleRecord(): BundleRecord | null {
  const absPath = resolveLatestBundlePath();
  if (!fs.existsSync(absPath)) return null;
  const stat = fs.statSync(absPath);
  if (stat.size <= 200_000) return null;

  if (
    cachedRecord &&
    cachedRecord.absPath === absPath &&
    cachedRecord.bytes === stat.size &&
    cachedRecord.mtimeMs === stat.mtimeMs
  ) {
    return cachedRecord;
  }

  const buf = fs.readFileSync(absPath);
  const sha256 = crypto.createHash('sha256').update(buf).digest('hex');
  const manifest = parseManifest(readZipEntryText(buf, 'META-INF/MANIFEST.MF'));
  const tsDate = new Date(manifest.timestampMs ?? stat.mtimeMs);
  const createdAt = tsDate.toISOString().slice(0, 19);

  cachedRecord = {
    absPath,
    filename: path.basename(absPath),
    bytes: stat.size,
    sha256,
    mtimeMs: stat.mtimeMs,
    createdAt,
    version: manifest.version,
    name: manifest.name,
    description: manifest.description,
  };
  return cachedRecord;
}

function buildMorpheBundleJson(record: BundleRecord) {
  if (fs.existsSync(STATIC_BUNDLE_JSON_PATH)) {
    try {
      const parsed = JSON.parse(fs.readFileSync(STATIC_BUNDLE_JSON_PATH, 'utf8'));
      if (parsed && typeof parsed.download_url === 'string' && typeof parsed.version === 'string') {
        return parsed;
      }
    } catch {
      // fall through to generated payload
    }
  }
  const dateOnly = record.createdAt.slice(0, 10);
  return {
    created_at: record.createdAt,
    description: `## [${record.version}] (${dateOnly})\n\n${record.description}`,
    download_url: `${GITHUB_RAW_BASE}/bundles/${encodeURIComponent(record.filename)}`,
    signature_download_url: '',
    version: record.version,
  };
}

async function startServer() {
  const app = express();
  app.set('trust proxy', true);

  app.get('/api/health', (_req, res) => {
    res.json({ ok: true });
  });

  // Official Morphe Manager remote source JSON endpoint
  app.get('/patches-bundle.json', async (_req, res) => {
    try {
      await ensureBundlePresent();
      const record = getBundleRecord();
      if (!record) {
        res.status(503).json({ error: 'Patch bundle is not available yet.' });
        return;
      }
      const payload = buildMorpheBundleJson(record);
      res.setHeader('Access-Control-Allow-Origin', '*');
      res.setHeader('Content-Type', 'application/json; charset=utf-8');
      res.setHeader('Cache-Control', 'no-cache');
      res.setHeader('ETag', `"${record.sha256.slice(0, 16)}"`);
      res.json(payload);
    } catch (e: unknown) {
      res.status(500).json({
        error: e instanceof Error ? e.message : 'Failed to serve patches-bundle.json',
      });
    }
  });

  const streamBundle: express.RequestHandler = async (_req, res) => {
    try {
      await ensureBundlePresent();
      const record = getBundleRecord();
      if (!record) {
        res.status(503).json({ error: 'Patch bundle is not available yet.' });
        return;
      }
      res.setHeader('Access-Control-Allow-Origin', '*');
      res.setHeader('Content-Type', 'application/octet-stream');
      res.setHeader('Content-Disposition', `attachment; filename="${record.filename}"`);
      res.setHeader('Content-Length', String(record.bytes));
      res.setHeader('ETag', `"${record.sha256.slice(0, 16)}"`);
      res.setHeader('Cache-Control', 'no-cache');
      fs.createReadStream(record.absPath).pipe(res);
    } catch (e: unknown) {
      res.status(500).json({
        error: e instanceof Error ? e.message : 'Failed to stream .mpp bundle',
      });
    }
  };

  // Direct .mpp download routes (versioned filename, stable latest alias, and legacy API alias)
  app.get('/patches-latest.mpp', streamBundle);
  app.get('/api/morphe-bundle.mpp', streamBundle);
  app.get(/^\/patches-[A-Za-z0-9._-]+\.mpp$/, streamBundle);

  // Lightweight info endpoint for the minimal web page
  app.get('/api/bundle', async (_req, res) => {
    try {
      await ensureBundlePresent();
      const record = getBundleRecord();
      if (!record) {
        res.status(503).json({ error: 'Patch bundle is not available yet.' });
        return;
      }
      const bundleJson = buildMorpheBundleJson(record);
      res.setHeader('Cache-Control', 'no-cache');
      res.json({
        name: record.name,
        version: record.version,
        filename: record.filename,
        bytes: record.bytes,
        sha256: record.sha256,
        createdAt: record.createdAt,
        description: record.description,
        repoUrl: `github.com/${GITHUB_REPO}`,
        deepLinkUrl: `https://morphe.software/add-source?github=${GITHUB_REPO}`,
        sourceUrl: `${GITHUB_RAW_BASE}/patches-bundle.json`,
        downloadUrl: `${GITHUB_RAW_BASE}/bundles/${encodeURIComponent(record.filename)}`,
        latestUrl: `${GITHUB_RAW_BASE}/bundles/${encodeURIComponent(record.filename)}`,
        bundleJson,
      });
    } catch (e: unknown) {
      res.status(500).json({
        error: e instanceof Error ? e.message : 'Failed to read bundle metadata',
      });
    }
  });

  let viteMiddleware: express.RequestHandler | null = null;
  let viteServer: { close: () => Promise<void> } | null = null;
  let resolveViteReady!: () => void;
  const viteReadyPromise = new Promise<void>((resolve) => {
    resolveViteReady = resolve;
  });

  const distDir = path.join(__dirname, 'dist');

  if (process.env.NODE_ENV !== 'production') {
    app.use(async (req, res, next) => {
      if (!viteMiddleware) {
        await viteReadyPromise;
      }
      if (viteMiddleware) {
        viteMiddleware(req, res, next);
      } else {
        next();
      }
    });
    if (fs.existsSync(path.join(distDir, 'index.html'))) {
      app.use(express.static(distDir));
      app.get('*', (_req, res) => {
        res.sendFile(path.join(distDir, 'index.html'));
      });
    }
  } else {
    app.use(express.static(distDir));
    app.get('*', (_req, res) => {
      res.sendFile(path.join(distDir, 'index.html'));
    });
  }

  const server = await new Promise<ReturnType<typeof app.listen>>((resolve, reject) => {
    let attempts = 0;
    const maxAttempts = 12;

    const tryListen = () => {
      attempts++;
      const srv = app.listen(PORT, HOST, () => {
        console.log(`Server listening on http://${HOST}:${PORT}`);
        resolve(srv);
      });
      srv.once('error', (err: NodeJS.ErrnoException) => {
        if (err.code === 'EADDRINUSE' && attempts < maxAttempts) {
          setTimeout(tryListen, 250);
          return;
        }
        reject(err);
      });
    };

    tryListen();
  });

  server.on('error', (err) => {
    console.error('Server runtime error:', err);
  });

  let shuttingDown = false;
  const shutdown = () => {
    if (shuttingDown) return;
    shuttingDown = true;
    const forceExit = setTimeout(() => process.exit(0), 1000);
    forceExit.unref();
    try {
      server.closeAllConnections?.();
    } catch {
      // ignore if unsupported
    }
    const closeVite = viteServer ? viteServer.close().catch(() => {}) : Promise.resolve();
    server.close(() => {
      closeVite.finally(() => process.exit(0));
    });
  };
  process.once('SIGTERM', shutdown);
  process.once('SIGINT', shutdown);

  if (process.env.NODE_ENV !== 'production') {
    try {
      const { createServer: createViteServer } = await import('vite');
      const vite = await createViteServer({
        server: {
          middlewareMode: true,
          ws: false,
          hmr: false,
          watch: null,
        },
        appType: 'spa',
      });
      viteServer = vite;
      viteMiddleware = vite.middlewares;
    } catch (err) {
      console.error('Failed to initialize Vite dev middleware:', err);
    } finally {
      resolveViteReady();
    }
  }
}

startServer().catch((err) => {
  console.error('Fatal server startup error:', err);
  process.exit(1);
});
