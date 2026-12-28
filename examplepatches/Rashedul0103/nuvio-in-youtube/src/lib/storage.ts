import type {
  CollectionFolder,
  InstalledAddon,
  InstantPlayQualityKey,
  LibraryEntry,
  NuvioLayoutPrefs,
  PatchConfig,
  WatchProgressEntry,
} from '../types/stremio';

export const INSTANT_PLAY_QUALITY_OPTIONS: ReadonlyArray<{
  id: InstantPlayQualityKey;
  label: string;
}> = [
  { id: '4k', label: '4K' },
  { id: '1080p', label: '1080p' },
  { id: '720p', label: '720p' },
  { id: '480p', label: '480p/SD' },
  { id: 'auto', label: 'Auto' },
  { id: 'unknown', label: 'Unknown' },
];

export function getInstantPlayQualityLabel(q: InstantPlayQualityKey): string {
  if (q === '4k') return '4K';
  if (q === '480p') return '480p/SD';
  if (q === 'auto') return 'Auto';
  if (q === 'unknown') return 'Unknown';
  return q;
}

export function instantPlayQualityBucket(quality?: string): InstantPlayQualityKey {
  const q = (quality || '').trim().toLowerCase();
  if (q.includes('4k') || q.includes('2160') || q.includes('uhd')) return '4k';
  if (q.includes('1080') || q.includes('fhd')) return '1080p';
  if (q.includes('720')) return '720p';
  if (q.includes('480') || q.includes('sd') || q.includes('360') || q.includes('576')) return '480p';
  if (q.includes('auto') || q.includes('adaptive')) return 'auto';
  return 'unknown';
}

export function instantPlayQualityPriority(
  quality: string | undefined,
  allowedQuals: InstantPlayQualityKey[]
): number {
  if (allowedQuals.length === 0) return 0;
  const bucket = instantPlayQualityBucket(quality);
  const idx = allowedQuals.indexOf(bucket);
  return idx >= 0 ? idx : Number.MAX_SAFE_INTEGER;
}

const KEYS = {
  addons: 'tubestream_stremio_addons_v1',
  library: 'tubestream_stremio_library_v1',
  collections: 'tubestream_stremio_collections_v1',
  progress: 'tubestream_stremio_progress_v1',
  watched: 'tubestream_stremio_watched_v1',
  config: 'tubestream_patch_config_v1',
  layout: 'tubestream_nuvio_layout_v1',
  recentSearches: 'tubestream_recent_searches_v1',
  theme: 'tubestream_theme_v1',
} as const;

export const DEFAULT_NUVIO_LAYOUT: NuvioLayoutPrefs = {
  shelfRows: 1,
  autoRotateHero: true,
  hostTheme: 'youtube',
  posterSize: 'normal',
  hideWatched: false,
  autoplayNext: true,
  rememberProgress: true,
  streamSort: 'quality',
  librarySort: 'recent',
  doubleTapSeekSec: 10,
  aspectMode: 0,
  autoExternalOnError: false,
  wifiOnlyDownloads: true,
  showPosterTitles: true,
  showPosterYear: true,
  themeMode: 'auto',
  folderView: 'auto',
  bufferMode: 1,
  skipIntro: true,
  audioLang: '',
  subLang: '',
  subSizeIdx: 1,
  subColorIdx: 0,
  subBold: false,
  subBackground: true,
  instantPlayEnabled: false,
  instantPlayScope: 'continue',
  instantPlayMinQuality: 'any',
  instantPlayQualities: [],
  instantPlayMaxSizeGb: 0,
  instantPlayAddon: '',
  instantPlayAddons: [],
  instantPlayLanguages: [],
  instantPlayRequireLang: false,
  instantPlayWifiOnly: false,
};

export const DEFAULT_PATCH_CONFIG: PatchConfig = {
  patchGroup: 'app.tubestream',
  repoOwner: 'your-username',
  repoName: 'tubestream-morphe-patches',
  authorName: 'TubeStream',
  placement: 'logo-slot',
  allowCleartextHttp: false,
  requestTimeoutSec: 12,
  youtubeTargetVersion: '21.35.448',
  playerMode: 'v1-standalone',
  reuseHostOverlay: true,
  useAndroidOrgJson: true,
  skipOfficialVideoIdLookups: true,
  syncYouTubeTheme: true,
  encryptManifestUrls: true,
};

function readJson<T>(key: string, fallback: T): T {
  try {
    const raw = localStorage.getItem(key);
    if (!raw) return fallback;
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function writeJson<T>(key: string, value: T): void {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    // Storage quota or private browsing; fail silently without crashing.
  }
}

export function loadAddons(): InstalledAddon[] {
  return readJson<InstalledAddon[]>(KEYS.addons, []);
}

export function saveAddons(addons: InstalledAddon[]): void {
  writeJson(KEYS.addons, addons);
}

export function loadLibrary(): LibraryEntry[] {
  return readJson<LibraryEntry[]>(KEYS.library, []);
}

export function saveLibrary(entries: LibraryEntry[]): void {
  writeJson(KEYS.library, entries);
}

export function loadCollections(): CollectionFolder[] {
  return readJson<CollectionFolder[]>(KEYS.collections, []);
}

export function saveCollections(collections: CollectionFolder[]): void {
  writeJson(KEYS.collections, collections);
}

export function loadWatchProgress(): WatchProgressEntry[] {
  return readJson<WatchProgressEntry[]>(KEYS.progress, []);
}

export function saveWatchProgress(entries: WatchProgressEntry[]): void {
  writeJson(KEYS.progress, entries);
}

export function loadWatchedIds(): Record<string, boolean> {
  return readJson<Record<string, boolean>>(KEYS.watched, {});
}

export function saveWatchedIds(map: Record<string, boolean>): void {
  writeJson(KEYS.watched, map);
}

export function loadPatchConfig(): PatchConfig {
  const saved = readJson<Partial<PatchConfig> & { placement?: string }>(KEYS.config, {});
  // Only the lifecycle-backed top-left entry point is currently verified.
  const validPlacement = 'logo-slot' as const;
  return { ...DEFAULT_PATCH_CONFIG, ...saved, placement: validPlacement };
}

export function savePatchConfig(config: PatchConfig): void {
  writeJson(KEYS.config, config);
}

export function sanitizeNuvioLayout(
  raw: Partial<NuvioLayoutPrefs> | null | undefined,
  base: NuvioLayoutPrefs = DEFAULT_NUVIO_LAYOUT
): NuvioLayoutPrefs {
  const saved = raw && typeof raw === 'object' ? raw : {};
  const seek = saved.doubleTapSeekSec;
  const doubleTapSeekSec: 5 | 10 | 15 | 30 =
    seek === 5 || seek === 10 || seek === 15 || seek === 30 ? seek : base.doubleTapSeekSec;
  const librarySort =
    saved.librarySort === 'recent' || saved.librarySort === 'title' || saved.librarySort === 'year'
      ? saved.librarySort
      : base.librarySort;
  const validHostTheme =
    saved.hostTheme === 'youtube' ||
    saved.hostTheme === 'amoled' ||
    saved.hostTheme === 'material-you' ||
    saved.hostTheme === 'catppuccin'
      ? saved.hostTheme
      : base.hostTheme;
  return {
    shelfRows:
      saved.shelfRows === 1 || saved.shelfRows === 2 || saved.shelfRows === 3 || saved.shelfRows === 4
        ? saved.shelfRows
        : base.shelfRows,
    autoRotateHero:
      typeof saved.autoRotateHero === 'boolean' ? saved.autoRotateHero : base.autoRotateHero,
    hostTheme: validHostTheme,
    posterSize:
      saved.posterSize === 'compact' || saved.posterSize === 'normal'
        ? saved.posterSize
        : base.posterSize,
    hideWatched: typeof saved.hideWatched === 'boolean' ? saved.hideWatched : base.hideWatched,
    autoplayNext: typeof saved.autoplayNext === 'boolean' ? saved.autoplayNext : base.autoplayNext,
    rememberProgress:
      typeof saved.rememberProgress === 'boolean' ? saved.rememberProgress : base.rememberProgress,
    streamSort:
      saved.streamSort === 'quality' || saved.streamSort === 'size' || saved.streamSort === 'addon'
        ? saved.streamSort
        : base.streamSort,
    librarySort,
    doubleTapSeekSec,
    aspectMode:
      saved.aspectMode === 0 || saved.aspectMode === 1 || saved.aspectMode === 2
        ? saved.aspectMode
        : base.aspectMode,
    autoExternalOnError:
      typeof saved.autoExternalOnError === 'boolean'
        ? saved.autoExternalOnError
        : base.autoExternalOnError,
    wifiOnlyDownloads:
      typeof saved.wifiOnlyDownloads === 'boolean'
        ? saved.wifiOnlyDownloads
        : base.wifiOnlyDownloads,
    showPosterTitles:
      typeof saved.showPosterTitles === 'boolean'
        ? saved.showPosterTitles
        : base.showPosterTitles,
    showPosterYear:
      typeof saved.showPosterYear === 'boolean'
        ? saved.showPosterYear
        : base.showPosterYear,
    themeMode:
      saved.themeMode === 'auto' ||
      saved.themeMode === 'dark' ||
      saved.themeMode === 'amoled' ||
      saved.themeMode === 'light' ||
      saved.themeMode === 'material'
        ? saved.themeMode
        : base.themeMode,
    folderView:
      saved.folderView === 'auto' || saved.folderView === 'tabs' || saved.folderView === 'rows'
        ? saved.folderView
        : base.folderView,
    bufferMode:
      saved.bufferMode === 0 || saved.bufferMode === 1 || saved.bufferMode === 2
        ? saved.bufferMode
        : base.bufferMode,
    skipIntro: typeof saved.skipIntro === 'boolean' ? saved.skipIntro : base.skipIntro,
    audioLang: typeof saved.audioLang === 'string' ? saved.audioLang : base.audioLang,
    subLang: typeof saved.subLang === 'string' ? saved.subLang : base.subLang,
    subSizeIdx:
      saved.subSizeIdx === 0 ||
      saved.subSizeIdx === 1 ||
      saved.subSizeIdx === 2 ||
      saved.subSizeIdx === 3
        ? saved.subSizeIdx
        : base.subSizeIdx,
    subColorIdx:
      saved.subColorIdx === 0 || saved.subColorIdx === 1 || saved.subColorIdx === 2
        ? saved.subColorIdx
        : base.subColorIdx,
    subBold: typeof saved.subBold === 'boolean' ? saved.subBold : base.subBold,
    subBackground:
      typeof saved.subBackground === 'boolean' ? saved.subBackground : base.subBackground,
    instantPlayEnabled:
      typeof saved.instantPlayEnabled === 'boolean'
        ? saved.instantPlayEnabled
        : base.instantPlayEnabled,
    instantPlayScope:
      saved.instantPlayScope === 'continue' ||
      saved.instantPlayScope === 'movies' ||
      saved.instantPlayScope === 'all'
        ? saved.instantPlayScope
        : base.instantPlayScope,
    instantPlayMinQuality:
      saved.instantPlayMinQuality === 'any' ||
      saved.instantPlayMinQuality === '720p' ||
      saved.instantPlayMinQuality === '1080p' ||
      saved.instantPlayMinQuality === '4k'
        ? saved.instantPlayMinQuality
        : base.instantPlayMinQuality,
    instantPlayQualities: (() => {
      const valid = new Set<string>(INSTANT_PLAY_QUALITY_OPTIONS.map((o) => o.id));
      if (Array.isArray(saved.instantPlayQualities)) {
        const out: InstantPlayQualityKey[] = [];
        for (const item of saved.instantPlayQualities) {
          const q = String(item ?? '').trim().toLowerCase();
          if (valid.has(q) && !out.includes(q as InstantPlayQualityKey)) {
            out.push(q as InstantPlayQualityKey);
          }
        }
        return out;
      }
      if (saved.instantPlayMinQuality === '4k') return ['4k'];
      if (saved.instantPlayMinQuality === '1080p') return ['4k', '1080p'];
      if (saved.instantPlayMinQuality === '720p') return ['4k', '1080p', '720p'];
      return [...(base.instantPlayQualities ?? [])];
    })(),
    instantPlayMaxSizeGb: (() => {
      if (saved.instantPlayMaxSizeGb === undefined) return base.instantPlayMaxSizeGb;
      const num = Number(saved.instantPlayMaxSizeGb);
      if (!Number.isFinite(num) || num <= 0) return 0;
      return Math.round(Math.min(200, num) * 100) / 100;
    })(),
    instantPlayAddon:
      Array.isArray(saved.instantPlayAddons) && saved.instantPlayAddons.length > 0
        ? String(saved.instantPlayAddons[0]).trim()
        : typeof saved.instantPlayAddon === 'string'
        ? saved.instantPlayAddon
        : base.instantPlayAddon,
    instantPlayAddons: (() => {
      const seen = new Set<string>();
      const out: string[] = [];
      const source = Array.isArray(saved.instantPlayAddons)
        ? saved.instantPlayAddons
        : typeof saved.instantPlayAddon === 'string' && saved.instantPlayAddon.trim()
        ? [saved.instantPlayAddon]
        : base.instantPlayAddons ?? [];
      for (const item of source) {
        const name = String(item ?? '').trim();
        const lower = name.toLowerCase();
        if (name && !seen.has(lower)) {
          seen.add(lower);
          out.push(name);
        }
      }
      return out;
    })(),
    instantPlayLanguages: (() => {
      const seen = new Set<string>();
      const out: string[] = [];
      const source = Array.isArray(saved.instantPlayLanguages)
        ? saved.instantPlayLanguages
        : base.instantPlayLanguages ?? [];
      for (const item of source) {
        const code = String(item ?? '').trim().toLowerCase();
        if (code && !seen.has(code)) {
          seen.add(code);
          out.push(code);
        }
      }
      return out;
    })(),
    instantPlayRequireLang:
      typeof saved.instantPlayRequireLang === 'boolean'
        ? saved.instantPlayRequireLang
        : base.instantPlayRequireLang,
    instantPlayWifiOnly:
      typeof saved.instantPlayWifiOnly === 'boolean'
        ? saved.instantPlayWifiOnly
        : base.instantPlayWifiOnly,
  };
}

export function loadNuvioLayout(): NuvioLayoutPrefs {
  const saved = readJson<Partial<NuvioLayoutPrefs>>(KEYS.layout, {});
  return sanitizeNuvioLayout(saved, DEFAULT_NUVIO_LAYOUT);
}

export function saveNuvioLayout(prefs: NuvioLayoutPrefs): void {
  writeJson(KEYS.layout, prefs);
}

export function loadRecentSearches(): string[] {
  const list = readJson<unknown>(KEYS.recentSearches, []);
  return Array.isArray(list) ? list.filter((x): x is string => typeof x === 'string' && x.trim().length > 0).slice(0, 10) : [];
}

export function saveRecentSearches(items: string[]): void {
  writeJson(KEYS.recentSearches, items.slice(0, 10));
}

export function loadTheme(): 'dark' | 'light' {
  try {
    const val = localStorage.getItem(KEYS.theme);
    return val === 'light' ? 'light' : 'dark';
  } catch {
    return 'dark';
  }
}

export function saveTheme(theme: 'dark' | 'light'): void {
  try {
    localStorage.setItem(KEYS.theme, theme);
  } catch {
    // Ignore
  }
}
