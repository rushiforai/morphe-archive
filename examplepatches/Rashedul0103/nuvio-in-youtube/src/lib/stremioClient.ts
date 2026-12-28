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
const MAX_CATALOG_CACHE_KEYS = 30;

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

function pruneCatalogCache(targetKey: string): void {
  const now = Date.now();
  const entries: Array<{ key: string; ts: number }> = [];
  for (let i = localStorage.length - 1; i >= 0; i -= 1) {
    const key = localStorage.key(i);
    if (!key || !key.startsWith(CATALOG_CACHE_PREFIX) || key === targetKey) continue;
    try {
      const raw = localStorage.getItem(key);
      const parsed = raw ? (JSON.parse(raw) as { ts?: number }) : null;
      const ts = Number(parsed?.ts);
      if (!Number.isFinite(ts) || now - ts > CATALOG_STALE_MAX_AGE_MS) {
        localStorage.removeItem(key);
      } else {
        entries.push({ key, ts });
      }
    } catch {
      localStorage.removeItem(key);
    }
  }
  if (entries.length >= MAX_CATALOG_CACHE_KEYS) {
    entries.sort((a, b) => a.ts - b.ts);
    const removeCount = entries.length - MAX_CATALOG_CACHE_KEYS + 1;
    for (let i = 0; i < removeCount; i += 1) {
      localStorage.removeItem(entries[i].key);
    }
  }
}

function writeCatalogCache(key: string, items: StremioMetaPreview[]): void {
  try {
    const storageKey = `${CATALOG_CACHE_PREFIX}${key}`;
    pruneCatalogCache(storageKey);
    localStorage.setItem(storageKey, JSON.stringify({ ts: Date.now(), items: items.slice(0, 40) }));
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

export function parseStreamQuality(text: string): string {
  if (/2160p|4k|uhd/i.test(text)) return '4K';
  if (/1080p|fhd/i.test(text)) return '1080p';
  if (/720p/i.test(text)) return '720p';
  if (/576p/i.test(text)) return '576p';
  if (/480p/i.test(text)) return '480p';
  if (/360p/i.test(text)) return '360p';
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

// Match full names case-insensitively, delimited tags case-insensitively, and ambiguous
// short codes (BEN/BAN, MAL, PUN, ARA, POR, CHI, INDO) only when written in ALL-CAPS.
const STREAM_LANG_RULES: ReadonlyArray<[string, RegExp, RegExp?]> = [
  ['en', /(?<![a-z])(?:english|eng)(?![a-z])|[\[\(\{\|\/]\s*en\s*[\]\)\}\|\/]/i],
  [
    'bn',
    /(?<![a-z])(?:bengali|bangla)(?![a-z])|[\[\(\{\|\/]\s*(?:bn|ben|ban)\s*[\]\)\}\|\/]/i,
    /(?<![A-Za-z])(?:BEN|BAN)(?![A-Za-z])/,
  ],
  ['hi', /(?<![a-z])(?:hindi|hin)(?![a-z])|[\[\(\{\|\/]\s*hi\s*[\]\)\}\|\/]/i],
  ['ta', /(?<![a-z])(?:tamil|tam)(?![a-z])|[\[\(\{\|\/]\s*ta\s*[\]\)\}\|\/]/i],
  ['te', /(?<![a-z])(?:telugu|tel)(?![a-z])|[\[\(\{\|\/]\s*te\s*[\]\)\}\|\/]/i],
  [
    'ml',
    /(?<![a-z])malayalam(?![a-z])|[\[\(\{\|\/]\s*(?:ml|mal)\s*[\]\)\}\|\/]/i,
    /(?<![A-Za-z])MAL(?![A-Za-z])/,
  ],
  ['kn', /(?<![a-z])(?:kannada|kan)(?![a-z])|[\[\(\{\|\/]\s*kn\s*[\]\)\}\|\/]/i],
  [
    'pa',
    /(?<![a-z])punjabi(?![a-z])|[\[\(\{\|\/]\s*(?:pa|pun)\s*[\]\)\}\|\/]/i,
    /(?<![A-Za-z])PUN(?![A-Za-z])/,
  ],
  ['ur', /(?<![a-z])(?:urdu|urd)(?![a-z])|[\[\(\{\|\/]\s*ur\s*[\]\)\}\|\/]/i],
  [
    'ar',
    /(?<![a-z])arabic(?![a-z])|[\[\(\{\|\/]\s*(?:ar|ara)\s*[\]\)\}\|\/]/i,
    /(?<![A-Za-z])ARA(?![A-Za-z])/,
  ],
  ['tr', /(?<![a-z])(?:turkish|tur)(?![a-z])|[\[\(\{\|\/]\s*tr\s*[\]\)\}\|\/]/i],
  ['ja', /(?<![a-z])(?:japanese|jpn|jap)(?![a-z])|[\[\(\{\|\/]\s*ja\s*[\]\)\}\|\/]/i],
  ['ko', /(?<![a-z])(?:korean|kor)(?![a-z])|[\[\(\{\|\/]\s*ko\s*[\]\)\}\|\/]/i],
  ['es', /(?<![a-z])(?:spanish|espanol|español|latino|spa|esp)(?![a-z])|[\[\(\{\|\/]\s*es\s*[\]\)\}\|\/]/i],
  ['fr', /(?<![a-z])(?:french|francais|français|fre|fra)(?![a-z])|[\[\(\{\|\/]\s*fr\s*[\]\)\}\|\/]/i],
  ['de', /(?<![a-z])(?:german|deutsch|ger|deu)(?![a-z])|[\[\(\{\|\/]\s*de\s*[\]\)\}\|\/]/i],
  ['it', /(?<![a-z])(?:italian|italiano|ita)(?![a-z])|[\[\(\{\|\/]\s*it\s*[\]\)\}\|\/]/i],
  [
    'pt',
    /(?<![a-z])(?:portuguese|portugues|português|brazilian|pt[\s._-]?br)(?![a-z])|[\[\(\{\|\/]\s*(?:pt|por)\s*[\]\)\}\|\/]/i,
    /(?<![A-Za-z])POR(?![A-Za-z])/,
  ],
  ['ru', /(?<![a-z])(?:russian|rus)(?![a-z])|[\[\(\{\|\/]\s*ru\s*[\]\)\}\|\/]/i],
  [
    'zh',
    /(?<![a-z])(?:chinese|mandarin|cantonese|zho|cmn)(?![a-z])|[\[\(\{\|\/]\s*(?:zh|chi)\s*[\]\)\}\|\/]/i,
    /(?<![A-Za-z])CHI(?![A-Za-z])/,
  ],
  [
    'id',
    /(?<![a-z])(?:indonesian|bahasa\s+indonesia)(?![a-z])|[\[\(\{\|\/]\s*(?:id|indo)\s*[\]\)\}\|\/]/i,
    /(?<![A-Za-z])INDO(?![A-Za-z])/,
  ],
  ['th', /(?<![a-z])(?:thai|tha)(?![a-z])|[\[\(\{\|\/]\s*th\s*[\]\)\}\|\/]/i],
  ['vi', /(?<![a-z])(?:vietnamese|vie)(?![a-z])|[\[\(\{\|\/]\s*vi\s*[\]\)\}\|\/]/i],
  ['fa', /(?<![a-z])(?:persian|farsi|fas)(?![a-z])|[\[\(\{\|\/]\s*fa\s*[\]\)\}\|\/]/i],
  ['multi', /(?<![a-z])(?:dual[\s._-]*audio|multi[\s._-]*audio|multi[\s._-]*lang|multi(?![\s._-]*sub))(?![a-z])/i],
];

export function detectStreamLanguages(text: string): string[] {
  if (!text) return [];
  const found: string[] = [];
  const add = (code: string) => {
    if (!found.includes(code)) found.push(code);
  };
  for (const [code, regex, capsRegex] of STREAM_LANG_RULES) {
    if (regex.test(text) || (capsRegex && capsRegex.test(text))) add(code);
  }
  if (text.includes('🇺🇸') || text.includes('🇬🇧')) add('en');
  if (text.includes('🇧🇩')) add('bn');
  if (text.includes('🇵🇰')) add('ur');
  if (text.includes('🇸🇦')) add('ar');
  if (text.includes('🇹🇷')) add('tr');
  if (text.includes('🇯🇵')) add('ja');
  if (text.includes('🇰🇷')) add('ko');
  if (text.includes('🇪🇸') || text.includes('🇲🇽')) add('es');
  if (text.includes('🇫🇷')) add('fr');
  if (text.includes('🇩🇪')) add('de');
  if (text.includes('🇮🇹')) add('it');
  if (text.includes('🇵🇹') || text.includes('🇧🇷')) add('pt');
  if (text.includes('🇷🇺')) add('ru');
  if (text.includes('🇨🇳') || text.includes('🇹🇼') || text.includes('🇭🇰')) add('zh');
  if (text.includes('🇮🇩')) add('id');
  if (text.includes('🇹🇭')) add('th');
  if (text.includes('🇻🇳')) add('vi');
  if (text.includes('🇮🇷')) add('fa');
  if (
    text.includes('🇮🇳') &&
    !['hi', 'bn', 'ta', 'te', 'ml', 'kn', 'pa', 'ur'].some((c) => found.includes(c))
  ) {
    add('hi');
  }
  return found;
}

const MIN_VIDEO_BYTES = 20 * 1024 * 1024;
const SIZE_PATTERN_SRC =
  '(\\d{1,3}(?:,\\d{3})+(?:\\.\\d+)?|\\d+(?:[.,]\\d+)?)\\s*(GiB|MiB|GB|MB|gb|mb)(?![A-Za-z/])';
const SIZE_MARKED_RE = new RegExp(`💾\\s*${SIZE_PATTERN_SRC}`, 'g');
const SIZE_ANY_RE = new RegExp(SIZE_PATTERN_SRC, 'g');

function firstSizeMatch(pattern: RegExp, text: string): { bytes: number; label: string } | null {
  pattern.lastIndex = 0;
  let match: RegExpExecArray | null;
  while ((match = pattern.exec(text)) !== null) {
    const rawNum = match[1];
    const normalized = /^\d{1,3}(?:,\d{3})+(?:\.\d+)?$/.test(rawNum)
      ? rawNum.replace(/,/g, '')
      : rawNum.replace(',', '.');
    const value = Number.parseFloat(normalized);
    if (!Number.isFinite(value) || value <= 0) continue;
    const isGig = match[2].toUpperCase().startsWith('G');
    const bytes = value * (isGig ? 1024 ** 3 : 1024 ** 2);
    if (bytes >= MIN_VIDEO_BYTES) {
      return { bytes, label: formatBytes(bytes) };
    }
  }
  return null;
}

function formatBytes(bytes?: number): string {
  if (!bytes || !Number.isFinite(bytes) || bytes <= 0) return '';
  const gb = bytes / (1024 ** 3);
  if (gb >= 1) return `${gb.toFixed(gb >= 10 ? 1 : 2)} GB`;
  const mb = bytes / (1024 ** 2);
  return `${Math.round(mb)} MB`;
}

export function parseStreamSizeBytes(text: string, videoSize?: number): number | undefined {
  if (videoSize && Number.isFinite(videoSize) && videoSize >= MIN_VIDEO_BYTES) return videoSize;
  const marked = firstSizeMatch(SIZE_MARKED_RE, text);
  if (marked) return marked.bytes;
  const any = firstSizeMatch(SIZE_ANY_RE, text);
  return any ? any.bytes : undefined;
}

function parseSizeLabel(text: string, videoSize?: number): string {
  const bytes = parseStreamSizeBytes(text, videoSize);
  return bytes ? formatBytes(bytes) : '';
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
          // Strict HTTP/HTTPS direct link only (debrid addons may include infoHash alongside a playable HTTP URL).
          // Link-less torrents (infoHash) and magnet/external/non-HTTP entries are intentionally excluded.
          const url = typeof item.url === 'string' ? item.url.trim() : '';
          const hasInfoHash = Boolean(item.infoHash && String(item.infoHash).trim());
          const isDirectHttp = /^https?:\/\//i.test(url);
          if (!isDirectHttp) {
            skippedNonHttpCount += 1;
            if (hasInfoHash || /^magnet:/i.test(url)) skippedTorrentsCount += 1;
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
            quality: parseStreamQuality(combinedText),
            sizeLabel: parseSizeLabel(combinedText, item.behaviorHints?.videoSize),
            sizeBytes: parseStreamSizeBytes(combinedText, item.behaviorHints?.videoSize),
            tags: parseMediaTags(combinedText),
            sourceLabel: (item.name || addon.manifest.name).replace(/\n+/g, ' ').trim(),
            filename: item.behaviorHints?.filename,
            notWebReady: item.behaviorHints?.notWebReady,
            languages: detectStreamLanguages(combinedText),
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
  const rank: Record<string, number> = {
    '4K': 5,
    '1080p': 4,
    '720p': 3,
    '576p': 2,
    '480p': 2,
    '360p': 1,
    Auto: 0,
  };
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
