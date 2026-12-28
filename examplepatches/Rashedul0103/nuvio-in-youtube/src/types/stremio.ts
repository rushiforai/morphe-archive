export type ContentType = 'movie' | 'series';

export interface StremioExtraProp {
  name: string;
  isRequired?: boolean;
  options?: string[];
  optionsLimit?: number;
}

export interface StremioCatalogDef {
  type: string;
  id: string;
  name?: string;
  extra?: StremioExtraProp[];
}

export interface StremioResourceObj {
  name: string;
  types?: string[];
  idPrefixes?: string[];
}

export type StremioResource = string | StremioResourceObj;

export interface StremioManifest {
  id: string;
  version: string;
  name: string;
  description?: string;
  logo?: string;
  background?: string;
  types?: string[];
  resources?: StremioResource[];
  catalogs?: StremioCatalogDef[];
  idPrefixes?: string[];
  behaviorHints?: {
    adult?: boolean;
    configurable?: boolean;
    configurationRequired?: boolean;
  };
}

export interface InstalledAddon {
  /** Exact manifest URL kept in private client storage; never logged by the proxy. */
  manifestUrl: string;
  /** Base URL (without trailing /manifest.json). */
  baseUrl: string;
  manifest: StremioManifest;
  installedAt: number;
  enabled?: boolean;
  lastError?: string;
}

export interface StremioMetaPreview {
  id: string;
  type: string;
  name: string;
  poster?: string;
  background?: string;
  logo?: string;
  description?: string;
  releaseInfo?: string;
  year?: number | string;
  imdbRating?: string | number;
  genres?: string[];
  cast?: string[];
  director?: string[];
  runtime?: string;
  addonName?: string;
}

export interface StremioVideoEpisode {
  id: string;
  title?: string;
  name?: string;
  season?: number;
  episode?: number;
  number?: number;
  released?: string;
  overview?: string;
  description?: string;
  thumbnail?: string;
}

export interface StremioMetaDetail extends StremioMetaPreview {
  videos?: StremioVideoEpisode[];
  country?: string;
  awards?: string;
  writer?: string[];
}

export interface StremioStreamItem {
  name?: string;
  title?: string;
  description?: string;
  url?: string;
  infoHash?: string;
  externalUrl?: string;
  ytId?: string;
  behaviorHints?: {
    bingeGroup?: string;
    videoSize?: number;
    filename?: string;
    notWebReady?: boolean;
    proxyHeaders?: {
      request?: Record<string, string>;
    };
  };
}

export interface ResolvedHttpStream {
  addonId: string;
  addonName: string;
  url: string;
  title: string;
  quality: string;
  sizeLabel: string;
  sizeBytes?: number;
  tags?: string[];
  sourceLabel: string;
  filename?: string;
  notWebReady?: boolean;
  languages?: string[];
  raw: StremioStreamItem;
}

export interface StremioSubtitleTrack {
  id: string;
  url: string;
  lang: string;
  addonName: string;
}

export interface LibraryEntry {
  id: string;
  type: string;
  name: string;
  poster?: string;
  year?: string;
  imdbRating?: string;
  savedAt: number;
}

export interface CollectionFolder {
  id: string;
  name: string;
  items: LibraryEntry[];
  createdAt: number;
  showOnHome?: boolean;
}

export interface WatchProgressEntry {
  /** Series or movie ID */
  metaId: string;
  /** Episode videoId for series, or metaId for movie */
  videoId: string;
  type: string;
  name: string;
  poster?: string;
  episodeLabel?: string;
  season?: number;
  episode?: number;
  positionSec: number;
  durationSec: number;
  updatedAt: number;
  lastStreamUrl?: string;
  lastStreamTitle?: string;
}

export type TabPlacementStrategy = 'logo-slot' | 'top-bar' | 'you-menu';

export type HostYouTubeTheme = 'youtube' | 'amoled' | 'material-you' | 'catppuccin';
export type StreamSortOrder = 'quality' | 'size' | 'addon';
export type LibrarySortOrder = 'recent' | 'title' | 'year';

export type InstantPlayScope = 'continue' | 'movies' | 'all';
export type InstantPlayMinQuality = 'any' | '720p' | '1080p' | '4k';
export type InstantPlayQualityKey = '4k' | '1080p' | '720p' | '480p' | 'auto' | 'unknown';
export type InstantPlayMaxSizeGb = number;
export type FolderViewMode = 'auto' | 'tabs' | 'rows';
export type BufferMode = 0 | 1 | 2;
export type AppThemeMode = 'auto' | 'dark' | 'amoled' | 'light' | 'material';

export interface NuvioLayoutPrefs {
  shelfRows: 1 | 2 | 3 | 4;
  autoRotateHero: boolean;
  hostTheme: HostYouTubeTheme;
  themeMode?: AppThemeMode;
  posterSize: 'compact' | 'normal';
  hideWatched: boolean;
  autoplayNext: boolean;
  rememberProgress: boolean;
  skipIntro?: boolean;
  streamSort: StreamSortOrder;
  librarySort: LibrarySortOrder;
  doubleTapSeekSec: 5 | 10 | 15 | 30;
  aspectMode?: 0 | 1 | 2;
  bufferMode?: BufferMode;
  folderView?: FolderViewMode;
  autoExternalOnError: boolean;
  wifiOnlyDownloads?: boolean;
  showPosterTitles?: boolean;
  showPosterYear?: boolean;
  audioLang?: string;
  subLang?: string;
  subSizeIdx?: 0 | 1 | 2 | 3;
  subColorIdx?: 0 | 1 | 2;
  subBold?: boolean;
  subBackground?: boolean;
  instantPlayEnabled?: boolean;
  instantPlayScope?: InstantPlayScope;
  instantPlayMinQuality?: InstantPlayMinQuality;
  instantPlayQualities?: InstantPlayQualityKey[];
  instantPlayMaxSizeGb?: InstantPlayMaxSizeGb;
  instantPlayAddon?: string;
  instantPlayAddons?: string[];
  instantPlayLanguages?: string[];
  instantPlayRequireLang?: boolean;
  instantPlayWifiOnly?: boolean;
}

export interface PatchConfig {
  patchGroup: string;
  repoOwner: string;
  repoName: string;
  authorName: string;
  placement: TabPlacementStrategy;
  allowCleartextHttp: boolean;
  requestTimeoutSec: number;
  youtubeTargetVersion: string;
  playerMode: 'native-host-reuse' | 'v1-standalone' | 'v2-hook-roadmap';
  reuseHostOverlay: boolean;
  useAndroidOrgJson: boolean;
  skipOfficialVideoIdLookups: boolean;
  syncYouTubeTheme: boolean;
  encryptManifestUrls: boolean;
}

