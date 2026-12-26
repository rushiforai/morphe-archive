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
