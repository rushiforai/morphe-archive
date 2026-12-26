import type {
  InstalledAddon,
  ResolvedHttpStream,
  StremioCatalogDef,
  StremioManifest,
  StremioMetaDetail,
  StremioMetaPreview,
  StremioStreamItem,
  StremioSubtitleTrack,
} from '../types/stremio';

export const PUBLIC_SUGGESTED_ADDONS = [
  {
    name: 'Cinemeta',
    role: 'Official Stremio catalogs & metadata (movies and series)',
    url: 'https://v3-cinemeta.strem.io/manifest.json',
  },
  {
    name: 'OpenSubtitles v3',
    role: 'Official Stremio multi-language subtitle addon',
    url: 'https://opensubtitles-v3.strem.io/manifest.json',
  },
] as const;

export function normalizeManifestUrl(input: string): string {
  const trimmed = input.trim().replace(/^stremio:\/\//i, 'https://');
  if (!trimmed) throw new Error('Paste a Stremio addon manifest link first.');
  let url: URL;
  try {
    url = new URL(trimmed);
  } catch {
    throw new Error('That does not look like a valid HTTP/HTTPS or stremio:// link.');
  }
  if (url.protocol !== 'http:' && url.protocol !== 'https:') {
    throw new Error('Only HTTP, HTTPS, and stremio:// manifest links are supported.');
  }
  if (!url.pathname.endsWith('/manifest.json')) {
    url.pathname = `${url.pathname.replace(/\/+$/, '')}/manifest.json`;
  }
  return url.toString();
}

export function getAddonBaseUrl(manifestUrl: string): string {
  return manifestUrl.replace(/\/manifest\.json(\?.*)?$/i, '').replace(/\/+$/, '');
}

/**
 * Redacts private keys, tokens, or long base64 config segments in addon manifest URLs
 * so keys never leak on-screen or in screenshots.
 */
export function redactManifestUrl(manifestUrl: string): string {
  try {
    const parsed = new URL(manifestUrl);
    const segments = parsed.pathname.split('/').filter(Boolean);
    const redactedSegments = segments.map((seg) => {
      if (seg === 'manifest.json') return seg;
      if (seg.length > 14 || /[=|:%]/.test(seg) || /^[a-f0-9]{20,}$/i.test(seg)) {
        return `${seg.slice(0, 4)}••••`;
      }
      return seg;
    });
    const hasQuery = parsed.search.length > 0;
    return `${parsed.origin}/${redactedSegments.join('/')}${hasQuery ? '?••••' : ''}`;
  } catch {
    return '••••/manifest.json';
  }
}

export function addonSupportsResource(
  manifest: StremioManifest,
  resourceName: string,
  type?: string,
  id?: string
): boolean {
  const resources = manifest.resources ?? [];
  for (const res of resources) {
    if (typeof res === 'string') {
      if (res === resourceName) {
        if (type && manifest.types && !manifest.types.includes(type)) return false;
        return true;
      }
    } else if (res && res.name === resourceName) {
      const types = res.types ?? manifest.types ?? [];
      if (type && types.length > 0 && !types.includes(type)) continue;
      if (id && res.idPrefixes && res.idPrefixes.length > 0) {
        if (!res.idPrefixes.some((prefix) => id.startsWith(prefix))) continue;
      }
      return true;
    }
  }
  return false;
}

export function catalogSupportsExtra(catalog: StremioCatalogDef, extraName: string): boolean {
  return Boolean(catalog.extra?.some((e) => e.name === extraName));
}

export function getCatalogGenreOptions(catalog: StremioCatalogDef): string[] {
  const extra = catalog.extra?.find((e) => e.name === 'genre');
  return Array.isArray(extra?.options) ? extra.options : [];
}

function buildResourceUrl(manifestOrBaseUrl: string, resourcePath: string): string {
  const qIndex = manifestOrBaseUrl.indexOf('?');
  const query = qIndex >= 0 ? manifestOrBaseUrl.slice(qIndex) : '';
  const withoutQuery = qIndex >= 0 ? manifestOrBaseUrl.slice(0, qIndex) : manifestOrBaseUrl;
  const base = withoutQuery.replace(/\/manifest\.json$/i, '').replace(/\/+$/, '');
  return `${base}/${resourcePath.replace(/^\/+/, '')}${query}`;
}

function encodeExtra(extra: Record<string, string | number | undefined>): string {
  const pairs: string[] = [];
  for (const [k, v] of Object.entries(extra)) {
    if (v !== undefined && String(v).trim() !== '') {
      pairs.push(`${encodeURIComponent(k)}=${encodeURIComponent(String(v))}`);
    }
  }
  return pairs.join('&');
}

async function fetchJsonViaProxy<T>(url: string): Promise<T> {
  const response = await fetch('/api/stremio/proxy', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ url }),
  });
  const payload = await response.json().catch(() => ({ error: 'Invalid server response.' }));
  if (!response.ok) {
    throw new Error(payload?.error || `Request failed (${response.status}).`);
  }
  return payload as T;
}

export async function fetchAddonManifest(rawUrl: string): Promise<InstalledAddon> {
  const manifestUrl = normalizeManifestUrl(rawUrl);
  const baseUrl = getAddonBaseUrl(manifestUrl);
  const manifest = await fetchJsonViaProxy<StremioManifest>(manifestUrl);

  if (!manifest || typeof manifest.id !== 'string' || typeof manifest.name !== 'string') {
    throw new Error('This manifest is missing required Stremio fields (id and name).');
  }

  return {
    manifestUrl,
    baseUrl,
    manifest,
    installedAt: Date.now(),
  };
}

const CATALOG_CACHE_PREFIX = 'tubestream_cat_cache_';
const CATALOG_STALE_MAX_AGE_MS = 7 * 24 * 60 * 60 * 1000;

// Hash the full manifest URL so addons that reuse a manifest ID cannot collide.
// The raw URL may contain provider/debrid tokens, so it must not become a localStorage key.
function hashCacheIdentity(value: string): string {
  let first = 0x811c9dc5;
  let second = 0x9e3779b9;
  for (let i = 0; i < value.length; i += 1) {
    const code = value.charCodeAt(i);
    first = Math.imul(first ^ code, 0x01000193) >>> 0;
    second = Math.imul(second ^ (code + i), 0x85ebca6b) >>> 0;
  }
  return `${first.toString(16).padStart(8, '0')}${second.toString(16).padStart(8, '0')}${value.length.toString(16)}`;
}

function readCatalogCache(key: string): StremioMetaPreview[] | null {
  try {
    const storageKey = `${CATALOG_CACHE_PREFIX}${key}`;
    const raw = localStorage.getItem(storageKey);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as { ts?: number; items?: StremioMetaPreview[] };
    if (!Number.isFinite(parsed?.ts) || Date.now() - Number(parsed.ts) > CATALOG_STALE_MAX_AGE_MS) {
      localStorage.removeItem(storageKey);
      return null;
    }
    return Array.isArray(parsed?.items) ? parsed.items : null;
  } catch {
    return null;
  }
}

function writeCatalogCache(key: string, items: StremioMetaPreview[]): void {
  try {
    localStorage.setItem(`${CATALOG_CACHE_PREFIX}${key}`, JSON.stringify({ ts: Date.now(), items: items.slice(0, 40) }));
  } catch {
    // Ignore quota errors
  }
}

export async function fetchCatalogWithCache(
  addon: InstalledAddon,
  catalog: StremioCatalogDef,
  options?: { genre?: string; search?: string; skip?: number }
): Promise<{ items: StremioMetaPreview[]; fromStaleCache: boolean }> {
  const extra = encodeExtra({
    genre: options?.genre,
    search: options?.search,
    skip: options?.skip && options.skip > 0 ? options.skip : undefined,
  });
  const cacheKey = `${hashCacheIdentity(addon.manifestUrl)}:${catalog.type}:${catalog.id}:${extra}`;
  try {
    const items = await fetchCatalog(addon, catalog, options);
    if (!options?.search && !options?.skip) {
      writeCatalogCache(cacheKey, items);
    }
    return { items, fromStaleCache: false };
  } catch (err) {
    const cached = !options?.search ? readCatalogCache(cacheKey) : null;
    if (cached && cached.length > 0) {
      return { items: cached, fromStaleCache: true };
    }
    throw err;
  }
}

export async function testAddonConnection(addon: InstalledAddon): Promise<{ ok: boolean; latencyMs: number; message: string }> {
  const start = Date.now();
  try {
    const manifest = await fetchJsonViaProxy<StremioManifest>(addon.manifestUrl);
    const latencyMs = Date.now() - start;
    if (!manifest || typeof manifest.id !== 'string') {
      return { ok: false, latencyMs, message: 'Invalid manifest' };
    }
    return { ok: true, latencyMs, message: `OK · ${latencyMs} ms` };
  } catch (err) {
    return {
      ok: false,
      latencyMs: Date.now() - start,
      message: err instanceof Error ? err.message : 'Unreachable',
    };
  }
}

export async function fetchCatalog(
  addon: InstalledAddon,
  catalog: StremioCatalogDef,
  options?: { genre?: string; search?: string; skip?: number }
): Promise<StremioMetaPreview[]> {
  const extra = encodeExtra({
    genre: options?.genre,
    search: options?.search,
    skip: options?.skip && options.skip > 0 ? options.skip : undefined,
  });
  const path = extra
    ? `catalog/${encodeURIComponent(catalog.type)}/${encodeURIComponent(catalog.id)}/${extra}.json`
    : `catalog/${encodeURIComponent(catalog.type)}/${encodeURIComponent(catalog.id)}.json`;
  const url = buildResourceUrl(addon.manifestUrl, path);
  const data = await fetchJsonViaProxy<{ metas?: StremioMetaPreview[] }>(url);
  if (!Array.isArray(data?.metas)) return [];
  return data.metas.map((item) => ({ ...item, addonName: addon.manifest.name }));
}

export async function fetchMetaFromAddons(
  addons: InstalledAddon[],
  type: string,
  id: string
): Promise<{ meta: StremioMetaDetail | null; errors: string[] }> {
  const candidates = addons.filter(
    (a) => a.enabled !== false && addonSupportsResource(a.manifest, 'meta', type, id)
  );
  const errors: string[] = [];

  for (const addon of candidates) {
    try {
      const path = `meta/${encodeURIComponent(type)}/${encodeURIComponent(id)}.json`;
      const data = await fetchJsonViaProxy<{ meta?: StremioMetaDetail }>(
        buildResourceUrl(addon.manifestUrl, path)
      );
      if (data?.meta) {
        return { meta: { ...data.meta, addonName: addon.manifest.name }, errors };
      }
    } catch (err) {
      errors.push(`${addon.manifest.name}: ${err instanceof Error ? err.message : 'Failed'}`);
    }
  }
  return { meta: null, errors };
}

function parseQuality(text: string): string {
  if (/2160p|4k|uhd/i.test(text)) return '4K';
  if (/1080p|fhd/i.test(text)) return '1080p';
  if (/720p|\bhd\b/i.test(text)) return '720p';
  if (/480p|\bsd\b/i.test(text)) return '480p';
  return 'Auto';
}

export function parseMediaTags(text: string): string[] {
  const tags: string[] = [];
  if (/\bdv\b|dolby[\s._-]*vision|\bdovi\b/i.test(text)) tags.push('DV');
  if (/\bhdr10\+|\bhdr10|\bhdr\b/i.test(text)) tags.push('HDR');
  if (/atmos/i.test(text)) tags.push('Atmos');
  else if (/\be-?ac-?3\b|\bddp\b|\bdd\+/i.test(text)) tags.push('EAC3');
  else if (/\bdts(?:-?hd|-?x)?\b/i.test(text)) tags.push('DTS');
  else if (/\bac-?3\b/i.test(text)) tags.push('AC3');
  if (/\bhevc\b|\b[xh]\.?265\b/i.test(text)) tags.push('HEVC');
  else if (/\bav1\b/i.test(text)) tags.push('AV1');
  if (/\b10[\s._-]*bit\b/i.test(text)) tags.push('10-bit');
  return tags.slice(0, 4);
}

function formatBytes(bytes?: number): string {
  if (!bytes || !Number.isFinite(bytes) || bytes <= 0) return '';
  const gb = bytes / (1024 ** 3);
  if (gb >= 1) return `${gb.toFixed(gb >= 10 ? 1 : 2)} GB`;
  const mb = bytes / (1024 ** 2);
  return `${Math.round(mb)} MB`;
}

function parseSizeBytes(text: string, videoSize?: number): number | undefined {
  if (videoSize && Number.isFinite(videoSize) && videoSize > 0) return videoSize;
  const match = text.match(/(\d+(?:\.\d+)?)\s*(GB|MB|GiB|MiB)/i);
  if (!match) return undefined;
  const value = Number.parseFloat(match[1]);
  if (!Number.isFinite(value) || value <= 0) return undefined;
  const unit = match[2].toUpperCase();
  if (unit === 'GB' || unit === 'GIB') return value * 1024 ** 3;
  return value * 1024 ** 2;
}

function parseSizeLabel(text: string, videoSize?: number): string {
  if (videoSize && videoSize > 0) return formatBytes(videoSize);
  const match = text.match(/(\d+(?:\.\d+)?)\s*(GB|MB|GiB|MiB)/i);
  if (match) return `${match[1]} ${match[2].replace('iB', 'B').toUpperCase()}`;
  return '';
}

export interface StreamFetchResult {
  streams: ResolvedHttpStream[];
  skippedNonHttpCount: number;
  skippedTorrentsCount: number;
  skippedExternalCount: number;
  addonErrors: { addonName: string; message: string }[];
}

export async function fetchStreamsFromAddons(
  addons: InstalledAddon[],
  type: string,
  videoId: string
): Promise<StreamFetchResult> {
  const candidates = addons.filter(
    (a) => a.enabled !== false && addonSupportsResource(a.manifest, 'stream', type, videoId)
  );
  const streams: ResolvedHttpStream[] = [];
  const addonErrors: { addonName: string; message: string }[] = [];
  let skippedNonHttpCount = 0;
  let skippedTorrentsCount = 0;
  let skippedExternalCount = 0;

  await Promise.all(
    candidates.map(async (addon) => {
      try {
        const path = `stream/${encodeURIComponent(type)}/${encodeURIComponent(videoId)}.json`;
        const data = await fetchJsonViaProxy<{ streams?: StremioStreamItem[] }>(
          buildResourceUrl(addon.manifestUrl, path)
        );
        const list = Array.isArray(data?.streams) ? data.streams : [];
        for (const item of list) {
          // Strict HTTP/HTTPS direct link only (includes debrid direct HTTP links).
          // Torrents (infoHash) and magnet/external/non-HTTP entries are intentionally excluded.
          const url = typeof item.url === 'string' ? item.url.trim() : '';
          const hasInfoHash = Boolean(item.infoHash && String(item.infoHash).trim());
          const isDirectHttp = /^https?:\/\//i.test(url) && !hasInfoHash;
          if (!isDirectHttp) {
            skippedNonHttpCount += 1;
            if (hasInfoHash) skippedTorrentsCount += 1;
            else skippedExternalCount += 1;
            continue;
          }
          const combinedText = `${item.name ?? ''} ${item.title ?? ''} ${item.description ?? ''} ${
            item.behaviorHints?.filename ?? ''
          }`;
          const titleLine =
            (item.title || item.description || item.behaviorHints?.filename || 'Direct HTTP Stream')
              .replace(/\n+/g, ' · ')
              .trim();
          streams.push({
            addonId: addon.manifest.id,
            addonName: addon.manifest.name,
            url,
            title: titleLine,
            quality: parseQuality(combinedText),
            sizeLabel: parseSizeLabel(combinedText, item.behaviorHints?.videoSize),
            sizeBytes: parseSizeBytes(combinedText, item.behaviorHints?.videoSize),
            tags: parseMediaTags(combinedText),
            sourceLabel: (item.name || addon.manifest.name).replace(/\n+/g, ' ').trim(),
            filename: item.behaviorHints?.filename,
            notWebReady: item.behaviorHints?.notWebReady,
            raw: item,
          });
        }
      } catch (err) {
        addonErrors.push({
          addonName: addon.manifest.name,
          message: err instanceof Error ? err.message : 'Unable to fetch streams.',
        });
      }
    })
  );

  // Order highest quality first while preserving addon grouping
  const rank: Record<string, number> = { '4K': 4, '1080p': 3, '720p': 2, '480p': 1, Auto: 0 };
  streams.sort((a, b) => (rank[b.quality] ?? 0) - (rank[a.quality] ?? 0));

  return { streams, skippedNonHttpCount, skippedTorrentsCount, skippedExternalCount, addonErrors };
}

export async function fetchSubtitlesFromAddons(
  addons: InstalledAddon[],
  type: string,
  videoId: string
): Promise<{ tracks: StremioSubtitleTrack[]; errors: string[] }> {
  const candidates = addons.filter(
    (a) => a.enabled !== false && addonSupportsResource(a.manifest, 'subtitles', type, videoId)
  );
  const tracks: StremioSubtitleTrack[] = [];
  const errors: string[] = [];

  await Promise.all(
    candidates.map(async (addon) => {
      try {
        const path = `subtitles/${encodeURIComponent(type)}/${encodeURIComponent(videoId)}.json`;
        const data = await fetchJsonViaProxy<{
          subtitles?: Array<{ id?: string; url?: string; lang?: string }>;
        }>(buildResourceUrl(addon.manifestUrl, path));
        const list = Array.isArray(data?.subtitles) ? data.subtitles : [];
        for (const sub of list) {
          if (sub.url && /^https?:\/\//i.test(sub.url)) {
            tracks.push({
              id: `${addon.manifest.id}:${sub.id ?? sub.url}`,
              url: sub.url,
              lang: (sub.lang || 'unknown').toUpperCase(),
              addonName: addon.manifest.name,
            });
          }
        }
      } catch (err) {
        errors.push(`${addon.manifest.name}: ${err instanceof Error ? err.message : 'Failed'}`);
      }
    })
  );

  return { tracks, errors };
}

export function formatTimeSec(sec: number): string {
  if (!Number.isFinite(sec) || sec < 0) return '0:00';
  const total = Math.floor(sec);
  const h = Math.floor(total / 3600);
  const m = Math.floor((total % 3600) / 60);
  const s = total % 60;
  if (h > 0) return `${h}:${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  return `${m}:${String(s).padStart(2, '0')}`;
}

export function extractYear(releaseInfo?: string, year?: number | string): string {
  if (year) return String(year);
  if (!releaseInfo) return '';
  const match = releaseInfo.match(/\d{4}/);
  return match ? match[0] : releaseInfo;
}
