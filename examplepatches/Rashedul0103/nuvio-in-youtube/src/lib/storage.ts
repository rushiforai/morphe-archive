import type {
  CollectionFolder,
  InstalledAddon,
  LibraryEntry,
  NuvioLayoutPrefs,
  PatchConfig,
  WatchProgressEntry,
} from '../types/stremio';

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

export function loadNuvioLayout(): NuvioLayoutPrefs {
  const saved = readJson<Partial<NuvioLayoutPrefs>>(KEYS.layout, {});
  const seek = saved.doubleTapSeekSec;
  const doubleTapSeekSec: 5 | 10 | 15 | 30 =
    seek === 5 || seek === 10 || seek === 15 || seek === 30 ? seek : DEFAULT_NUVIO_LAYOUT.doubleTapSeekSec;
  const librarySort =
    saved.librarySort === 'recent' || saved.librarySort === 'title' || saved.librarySort === 'year'
      ? saved.librarySort
      : DEFAULT_NUVIO_LAYOUT.librarySort;
  return {
    shelfRows:
      saved.shelfRows === 1 || saved.shelfRows === 2 || saved.shelfRows === 3 || saved.shelfRows === 4
        ? saved.shelfRows
        : DEFAULT_NUVIO_LAYOUT.shelfRows,
    autoRotateHero:
      typeof saved.autoRotateHero === 'boolean' ? saved.autoRotateHero : DEFAULT_NUVIO_LAYOUT.autoRotateHero,
    hostTheme: saved.hostTheme ?? DEFAULT_NUVIO_LAYOUT.hostTheme,
    posterSize: saved.posterSize === 'compact' ? 'compact' : 'normal',
    hideWatched: typeof saved.hideWatched === 'boolean' ? saved.hideWatched : DEFAULT_NUVIO_LAYOUT.hideWatched,
    autoplayNext: typeof saved.autoplayNext === 'boolean' ? saved.autoplayNext : DEFAULT_NUVIO_LAYOUT.autoplayNext,
    rememberProgress:
      typeof saved.rememberProgress === 'boolean' ? saved.rememberProgress : DEFAULT_NUVIO_LAYOUT.rememberProgress,
    streamSort:
      saved.streamSort === 'quality' || saved.streamSort === 'size' || saved.streamSort === 'addon'
        ? saved.streamSort
        : DEFAULT_NUVIO_LAYOUT.streamSort,
    librarySort,
    doubleTapSeekSec,
    autoExternalOnError:
      typeof saved.autoExternalOnError === 'boolean'
        ? saved.autoExternalOnError
        : DEFAULT_NUVIO_LAYOUT.autoExternalOnError,
    wifiOnlyDownloads:
      typeof saved.wifiOnlyDownloads === 'boolean'
        ? saved.wifiOnlyDownloads
        : DEFAULT_NUVIO_LAYOUT.wifiOnlyDownloads,
    showPosterTitles:
      typeof saved.showPosterTitles === 'boolean'
        ? saved.showPosterTitles
        : DEFAULT_NUVIO_LAYOUT.showPosterTitles,
    showPosterYear:
      typeof saved.showPosterYear === 'boolean'
        ? saved.showPosterYear
        : DEFAULT_NUVIO_LAYOUT.showPosterYear,
    themeMode:
      saved.themeMode === 'dark' ||
      saved.themeMode === 'amoled' ||
      saved.themeMode === 'light' ||
      saved.themeMode === 'material'
        ? saved.themeMode
        : 'auto',
    folderView:
      saved.folderView === 'tabs' || saved.folderView === 'rows' ? saved.folderView : 'auto',
    bufferMode:
      saved.bufferMode === 0 || saved.bufferMode === 2 ? saved.bufferMode : 1,
    skipIntro:
      typeof saved.skipIntro === 'boolean' ? saved.skipIntro : DEFAULT_NUVIO_LAYOUT.skipIntro,
    audioLang: typeof saved.audioLang === 'string' ? saved.audioLang : '',
    subLang: typeof saved.subLang === 'string' ? saved.subLang : '',
    subSizeIdx:
      saved.subSizeIdx === 0 || saved.subSizeIdx === 2 || saved.subSizeIdx === 3
        ? saved.subSizeIdx
        : 1,
    subColorIdx: saved.subColorIdx === 1 || saved.subColorIdx === 2 ? saved.subColorIdx : 0,
    subBold: typeof saved.subBold === 'boolean' ? saved.subBold : false,
    subBackground: typeof saved.subBackground === 'boolean' ? saved.subBackground : true,
    instantPlayEnabled:
      typeof saved.instantPlayEnabled === 'boolean'
        ? saved.instantPlayEnabled
        : DEFAULT_NUVIO_LAYOUT.instantPlayEnabled,
    instantPlayScope:
      saved.instantPlayScope === 'movies' || saved.instantPlayScope === 'all'
        ? saved.instantPlayScope
        : 'continue',
    instantPlayMinQuality:
      saved.instantPlayMinQuality === '720p' ||
      saved.instantPlayMinQuality === '1080p' ||
      saved.instantPlayMinQuality === '4k'
        ? saved.instantPlayMinQuality
        : 'any',
    instantPlayQualities: (() => {
      const valid = new Set(['4k', '1080p', '720p', '480p', 'unknown']);
      if (Array.isArray(saved.instantPlayQualities)) {
        const order = ['4k', '1080p', '720p', '480p', 'unknown'] as const;
        const set = new Set(
          saved.instantPlayQualities
            .map((q) => String(q).trim().toLowerCase())
            .filter((q) => valid.has(q))
        );
        return order.filter((q) => set.has(q));
      }
      if (saved.instantPlayMinQuality === '4k') return ['4k'];
      if (saved.instantPlayMinQuality === '1080p') return ['4k', '1080p'];
      if (saved.instantPlayMinQuality === '720p') return ['4k', '1080p', '720p'];
      return [];
    })(),
    instantPlayMaxSizeGb: (() => {
      const raw = Number(saved.instantPlayMaxSizeGb);
      if (!Number.isFinite(raw) || raw <= 0) return 0;
      return Math.round(Math.min(200, raw) * 100) / 100;
    })(),
    instantPlayAddon:
      Array.isArray(saved.instantPlayAddons) && saved.instantPlayAddons.length > 0
        ? String(saved.instantPlayAddons[0]).trim()
        : typeof saved.instantPlayAddon === 'string'
        ? saved.instantPlayAddon
        : '',
    instantPlayAddons: (() => {
      const seen = new Set<string>();
      const out: string[] = [];
      const source = Array.isArray(saved.instantPlayAddons)
        ? saved.instantPlayAddons
        : typeof saved.instantPlayAddon === 'string' && saved.instantPlayAddon.trim()
        ? [saved.instantPlayAddon]
        : [];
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
    instantPlayWifiOnly:
      typeof saved.instantPlayWifiOnly === 'boolean'
        ? saved.instantPlayWifiOnly
        : DEFAULT_NUVIO_LAYOUT.instantPlayWifiOnly,
  };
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
