import { useEffect, useMemo, useRef, useState } from 'react';
import {
  Activity,
  AlertCircle,
  ArrowDown,
  ArrowLeft,
  ArrowUp,
  Bookmark,
  Check,
  CheckCheck,
  ChevronDown,
  ChevronRight,
  ChevronUp,
  Copy,
  Download,
  Film,
  Folder,
  FolderPlus,
  Home,
  Library,
  Loader2,
  Pencil,
  Play,
  Plus,
  Puzzle,
  RefreshCw,
  Search,
  Settings,
  Trash2,
  Tv,
  User,
  WifiOff,
  X,
} from 'lucide-react';
import {
  addonSupportsResource,
  catalogSupportsExtra,
  extractYear,
  fetchAddonManifest,
  fetchCatalog,
  fetchCatalogWithCache,
  fetchMetaFromAddons,
  fetchStreamsFromAddons,
  fetchSubtitlesFromAddons,
  formatTimeSec,
  getAddonBaseUrl,
  getCatalogGenreOptions,
  normalizeManifestUrl,
  PUBLIC_SUGGESTED_ADDONS,
  testAddonConnection,
} from '../lib/stremioClient';
import {
  DEFAULT_NUVIO_LAYOUT,
  getInstantPlayQualityLabel,
  INSTANT_PLAY_QUALITY_OPTIONS,
  instantPlayQualityBucket,
  instantPlayQualityPriority,
  loadNuvioLayout,
  loadRecentSearches,
  sanitizeNuvioLayout,
  saveNuvioLayout,
  saveRecentSearches,
} from '../lib/storage';
import type {
  CollectionFolder,
  InstalledAddon,
  InstantPlayQualityKey,
  LibraryEntry,
  NuvioLayoutPrefs,
  PatchConfig,
  ResolvedHttpStream,
  StremioCatalogDef,
  StremioMetaDetail,
  StremioMetaPreview,
  StremioSubtitleTrack,
  StremioVideoEpisode,
  WatchProgressEntry,
} from '../types/stremio';
import { NuvioPlayerPreviewModal } from './NuvioPlayerPreviewModal';
import { YouTubePlayerOverlay } from './YouTubePlayerOverlay';

interface MobilePreviewProps {
  addons: InstalledAddon[];
  onAddonsChange: (next: InstalledAddon[]) => void;
  library: LibraryEntry[];
  onLibraryChange: (next: LibraryEntry[]) => void;
  collections: CollectionFolder[];
  onCollectionsChange: (next: CollectionFolder[]) => void;
  progressList: WatchProgressEntry[];
  onProgressChange: (next: WatchProgressEntry[]) => void;
  watchedIds: Record<string, boolean>;
  onWatchedChange: (next: Record<string, boolean>) => void;
  patchConfig: PatchConfig;
  theme: 'dark' | 'light';
}

type HostView = 'youtube-home' | 'youtube-you' | 'stremio';
type StremioTab = 'home' | 'search' | 'library' | 'settings';

const PREVIEW_SHOWCASE_ITEMS: (StremioMetaPreview & { progressPct?: number; epLabel?: string })[] = [
  {
    id: 'preview-meridian',
    type: 'series',
    name: 'Meridian Nine',
    poster: '/src/assets/images/nuvio_poster_meridian_1797927343761.jpg',
    background: '/src/assets/images/nuvio_poster_meridian_1797927343761.jpg',
    releaseInfo: '2026',
    imdbRating: '8.7',
    genres: ['Sci-Fi', 'Drama'],
    description: 'Aboard an aging orbital station, a five-person crew intercepts an unscheduled descent signal above the Pacific.',
    progressPct: 62,
    epLabel: 'S1E4 · 19 min left',
  },
  {
    id: 'preview-horizon',
    type: 'movie',
    name: 'Tidal Margin',
    poster: '/src/assets/images/nuvio_poster_horizon_1797927344160.jpg',
    background: '/src/assets/images/nuvio_poster_horizon_1797927344160.jpg',
    releaseInfo: '2025',
    imdbRating: '8.3',
    genres: ['Sci-Fi', 'Mystery'],
    description: 'When coastal tides stop retreating on a remote northern island, a marine surveyor uncovers a submerged beacon.',
    progressPct: 38,
    epLabel: '48 min left',
  },
  {
    id: 'preview-nocturne',
    type: 'movie',
    name: 'Nocturne Alley',
    poster: '/src/assets/images/nuvio_poster_nocturne_1797927342494.jpg',
    background: '/src/assets/images/nuvio_poster_nocturne_1797927342494.jpg',
    releaseInfo: '2025',
    imdbRating: '8.1',
    genres: ['Thriller', 'Noir'],
    description: 'An insomniac archivist follows a century-old ledger through rain-soaked streets before dawn.',
    progressPct: 81,
    epLabel: '14 min left',
  },
  {
    id: 'preview-atelier',
    type: 'movie',
    name: 'Ochre Caravan',
    poster: '/src/assets/images/nuvio_poster_atelier_1797927342941.jpg',
    background: '/src/assets/images/nuvio_poster_atelier_1797927342941.jpg',
    releaseInfo: '2024',
    imdbRating: '7.9',
    genres: ['Adventure', 'History'],
    description: 'Three supply trucks cross an uncharted plateau carrying the final film reels of a vanished expedition.',
  },
  {
    id: 'preview-solstice',
    type: 'series',
    name: 'Fjord Solstice',
    poster: '/src/assets/images/nuvio_poster_solstice_1797927343747.jpg',
    background: '/src/assets/images/nuvio_poster_solstice_1797927343747.jpg',
    releaseInfo: '2026',
    imdbRating: '8.5',
    genres: ['Drama', 'Mystery'],
    description: 'During the quietest week of winter, a coastal hydrologist returns to her family cabin above the fjord.',
  },
];

interface CatalogRowState {
  key: string;
  title: string;
  type: string;
  addonName: string;
  items: StremioMetaPreview[];
  loading: boolean;
  error?: string;
}

function formatCatalogHeading(rawName: string | undefined, type: string | undefined): string {
  const name = (rawName || '').trim();
  const t = (type || '').trim().toLowerCase();
  if (!name) {
    if (t === 'movie') return 'Movies';
    if (t === 'series') return 'Series';
    return t ? t.charAt(0).toUpperCase() + t.slice(1) : 'Catalog';
  }
  const lower = name.toLowerCase();
  if (t === 'movie') {
    if (!lower.includes('movie') && !lower.includes('film')) return `${name} Movies`;
    return name;
  }
  if (t === 'series') {
    if (!lower.includes('series') && !lower.includes('show') && !lower.includes('tv')) return `${name} Series`;
    return name;
  }
  if (t && !lower.includes(t)) {
    return `${name} ${t.charAt(0).toUpperCase() + t.slice(1)}`;
  }
  return name;
}

function PosterImage({
  src,
  alt,
  className,
}: {
  src?: string;
  alt: string;
  className?: string;
}) {
  const [failed, setFailed] = useState(false);

  if (!src || failed) {
    return (
      <div
        className={`flex flex-col items-center justify-center p-2 text-center bg-[var(--yt-surface)] text-[var(--yt-muted)] ${
          className ?? ''
        }`}
      >
        <Film className="h-5 w-5 mb-1.5 opacity-60" />
        <span className="text-[10px] font-medium leading-tight line-clamp-3">{alt}</span>
      </div>
    );
  }

  return (
    <img
      src={src}
      alt={alt}
      referrerPolicy="no-referrer"
      onError={() => setFailed(true)}
      className={`object-cover bg-[var(--yt-surface)] ${className ?? ''}`}
    />
  );
}

type SettingsPage = 'appearance' | 'home' | 'addons' | 'playback' | 'languages' | 'data';

const SETTINGS_LANG_CODES = ['en', 'bn', 'hi', 'ar', 'tr', 'ur', 'ja', 'ko', 'es', 'fr'] as const;
const SETTINGS_LANG_LABELS: Record<string, string> = {
  '': 'Default',
  off: 'Off',
  en: 'English',
  bn: 'Bengali',
  hi: 'Hindi',
  ar: 'Arabic',
  tr: 'Turkish',
  ur: 'Urdu',
  ja: 'Japanese',
  ko: 'Korean',
  es: 'Spanish',
  fr: 'French',
};

function getLanguageLabel(code?: string): string {
  const normalized = code ?? '';
  return SETTINGS_LANG_LABELS[normalized] ?? normalized;
}

const INSTANT_PLAY_LANG_OPTIONS: ReadonlyArray<{ code: string; label: string }> = [
  { code: 'en', label: 'English' },
  { code: 'bn', label: 'Bengali' },
  { code: 'hi', label: 'Hindi' },
  { code: 'multi', label: 'Multi / Dual Audio' },
  { code: 'ta', label: 'Tamil' },
  { code: 'te', label: 'Telugu' },
  { code: 'ml', label: 'Malayalam' },
  { code: 'kn', label: 'Kannada' },
  { code: 'pa', label: 'Punjabi' },
  { code: 'ur', label: 'Urdu' },
  { code: 'ar', label: 'Arabic' },
  { code: 'tr', label: 'Turkish' },
  { code: 'ja', label: 'Japanese' },
  { code: 'ko', label: 'Korean' },
  { code: 'es', label: 'Spanish' },
  { code: 'fr', label: 'French' },
  { code: 'de', label: 'German' },
  { code: 'it', label: 'Italian' },
  { code: 'pt', label: 'Portuguese' },
  { code: 'ru', label: 'Russian' },
  { code: 'zh', label: 'Chinese' },
  { code: 'id', label: 'Indonesian' },
  { code: 'th', label: 'Thai' },
  { code: 'vi', label: 'Vietnamese' },
  { code: 'fa', label: 'Persian' },
];

function getInstantPlayLangLabel(code: string): string {
  const lower = code.trim().toLowerCase();
  return INSTANT_PLAY_LANG_OPTIONS.find((o) => o.code === lower)?.label ?? lower.toUpperCase();
}

function getThemeDisplayName(mode?: NuvioLayoutPrefs['themeMode']): string {
  if (mode === 'dark') return 'Dark';
  if (mode === 'amoled') return 'AMOLED';
  if (mode === 'light') return 'Light';
  if (mode === 'material') return 'Material';
  return 'Auto';
}

function getStreamSortDisplayName(sort?: NuvioLayoutPrefs['streamSort']): string {
  if (sort === 'size') return 'Smallest';
  if (sort === 'addon') return 'Addon';
  return 'Quality';
}

function SettingsSectionHeader({
  title,
  right,
}: {
  title: string;
  right?: React.ReactNode;
}) {
  return (
    <div className="flex items-center justify-between gap-2 pt-3.5 pb-1.5 px-1 first:pt-1">
      <h3 className="text-[12.5px] font-bold tracking-[-0.015em] text-[var(--yt-text)]">{title}</h3>
      {right}
    </div>
  );
}

function SettingsCard({
  children,
  className = '',
}: {
  children: React.ReactNode;
  className?: string;
}) {
  return (
    <div
      className={`m3-card rounded-[14px] border border-[var(--yt-border)] bg-[var(--yt-surface)] ${className}`}
    >
      {children}
    </div>
  );
}

function SettingsToggleSwitch({
  checked,
  onChange,
  label,
}: {
  checked: boolean;
  onChange: (next: boolean) => void;
  label: string;
}) {
  return (
    <button
      type="button"
      role="switch"
      aria-checked={checked}
      aria-label={label}
      onClick={() => onChange(!checked)}
      className={`m3-switch relative h-[24px] w-[42px] shrink-0 rounded-full transition-[background-color,transform] duration-150 active:scale-95 ${
        checked ? 'bg-[var(--yt-accent)]' : 'bg-neutral-500/35'
      }`}
    >
      <span
        className={`m3-switch-thumb absolute top-[3px] left-[3px] h-[18px] w-[18px] rounded-full bg-white transition-transform duration-150 ${
          checked ? 'm3-switch-thumb-on translate-x-[18px]' : 'translate-x-0'
        }`}
      />
    </button>
  );
}

function SettingsToggleRow({
  title,
  subtitle,
  checked,
  onChange,
}: {
  title: string;
  subtitle: string;
  checked: boolean;
  onChange: (next: boolean) => void;
}) {
  return (
    <div
      onClick={() => onChange(!checked)}
      className="flex items-center justify-between gap-3 py-2.5 px-1 cursor-pointer active:opacity-80 transition-opacity duration-150"
    >
      <div className="min-w-0">
        <p className="text-[12.5px] font-semibold tracking-[-0.01em] text-[var(--yt-text)] leading-tight">
          {title}
        </p>
        <p className="text-[10.5px] text-[var(--yt-muted)] leading-snug mt-0.5">{subtitle}</p>
      </div>
      <div onClick={(e) => e.stopPropagation()}>
        <SettingsToggleSwitch checked={checked} onChange={onChange} label={title} />
      </div>
    </div>
  );
}

function SettingsSegmentedRow<T extends string | number>({
  options,
  value,
  onChange,
  wrap = false,
}: {
  options: ReadonlyArray<{ id: T; label: string }>;
  value: T;
  onChange: (next: T) => void;
  wrap?: boolean;
}) {
  return (
    <div className={wrap ? 'flex flex-wrap gap-1.5' : 'flex gap-1.5'}>
      {options.map((opt) => {
        const active = value === opt.id;
        return (
          <button
            key={String(opt.id)}
            type="button"
            onClick={() => onChange(opt.id)}
            className={`m3-seg ${
              wrap ? 'min-w-[68px] flex-1 basis-[calc(33%-4px)]' : 'flex-1'
            } h-8 rounded-[8px] text-[11px] font-semibold px-2 whitespace-nowrap transition-[background-color,color,transform] duration-150 active:scale-[0.97] ${
              active
                ? 'bg-[var(--yt-accent)] text-white'
                : 'm3-seg-inactive bg-[var(--yt-bg)] text-[var(--yt-text)] border border-[var(--yt-border)] hover:bg-[var(--yt-surface-2)]'
            }`}
          >
            {opt.label}
          </button>
        );
      })}
    </div>
  );
}

function SettingsNavRow({
  glyph,
  title,
  subtitle,
  value,
  isDark,
  onClick,
}: {
  glyph: string;
  title: string;
  subtitle: string;
  value?: string;
  isDark: boolean;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="w-full min-h-[54px] px-1 py-2.5 flex items-center gap-3 text-left transition-[transform,opacity] duration-150 active:scale-[0.99] active:opacity-80"
    >
      <div
        className={`m3-nav-badge h-[34px] w-[34px] rounded-[10px] shrink-0 flex items-center justify-center font-bold text-[var(--yt-accent)] ${
          glyph.length > 1 ? 'text-[10px]' : 'text-[14px]'
        }`}
        style={{
          backgroundColor: isDark
            ? 'color-mix(in srgb, var(--yt-accent) 14%, transparent)'
            : 'color-mix(in srgb, var(--yt-accent) 9%, transparent)',
        }}
      >
        {glyph}
      </div>
      <div className="min-w-0 flex-1">
        <p className="text-[13px] font-bold tracking-[-0.01em] text-[var(--yt-text)] leading-tight truncate">
          {title}
        </p>
        <p className="text-[11px] text-[var(--yt-muted)] leading-snug truncate mt-0.5">{subtitle}</p>
      </div>
      {value && (
        <span className="text-[11px] text-[var(--yt-muted)] shrink-0 max-w-[105px] truncate tabular-nums">
          {value}
        </span>
      )}
      <span className="text-[18px] leading-none text-[var(--yt-muted)]/80 shrink-0">›</span>
    </button>
  );
}

function SettingsActionRow({
  title,
  subtitle,
  danger,
  onClick,
}: {
  title: string;
  subtitle: string;
  danger?: boolean;
  onClick: () => void;
}) {
  return (
    <button
      type="button"
      onClick={onClick}
      className="w-full py-2.5 px-1 flex items-center justify-between gap-2 text-left active:opacity-75 transition-opacity"
    >
      <div className="min-w-0">
        <p
          className={`text-[12.5px] font-semibold leading-tight ${
            danger ? 'text-[#FF4E45]' : 'text-[var(--yt-text)]'
          }`}
        >
          {title}
        </p>
        <p className="text-[10.5px] text-[var(--yt-muted)] leading-snug mt-0.5">{subtitle}</p>
      </div>
      <span className="text-[16px] leading-none text-[var(--yt-muted)] shrink-0">›</span>
    </button>
  );
}

export function MobilePreview({
  addons,
  onAddonsChange,
  library,
  onLibraryChange,
  collections,
  onCollectionsChange,
  progressList,
  onProgressChange,
  watchedIds,
  onWatchedChange,
  patchConfig,
}: MobilePreviewProps) {
  const [hostView, setHostView] = useState<HostView>('stremio');
  const [stremioTab, setStremioTab] = useState<StremioTab>('home');
  const searchInputRef = useRef<HTMLInputElement | null>(null);

  // Nuvio Collections state
  const [activeCollectionId, setActiveCollectionId] = useState<string | null>(null);
  const [creatingCollection, setCreatingCollection] = useState(false);
  const [newCollectionName, setNewCollectionName] = useState('');
  const [renamingCollection, setRenamingCollection] = useState(false);
  const [renameValue, setRenameValue] = useState('');
  const [showCollectionSheet, setShowCollectionSheet] = useState(false);
  const [sheetCollectionName, setSheetCollectionName] = useState('');

  // NuvioMobile-Enhanced home layout & settings preferences
  const [layoutPrefs, setLayoutPrefs] = useState<NuvioLayoutPrefs>(() => loadNuvioLayout());
  const [heroIndex, setHeroIndex] = useState(0);
  const [settingsNotice, setSettingsNotice] = useState<string | null>(null);
  const [catalogRefreshNonce, setCatalogRefreshNonce] = useState(0);
  const [isStaleCache, setIsStaleCache] = useState(false);
  const bodyScrollRef = useRef<HTMLDivElement | null>(null);
  const ptrStartYRef = useRef<number | null>(null);
  const [ptrPullPx, setPtrPullPx] = useState(0);
  const [ptrRefreshing, setPtrRefreshing] = useState(false);

  // Filtering, enhanced Discover & catalogs
  const [typeFilter, setTypeFilter] = useState<string>('all');
  const [genreFilter, setGenreFilter] = useState<string>('All');
  const [discoverSource, setDiscoverSource] = useState<string>('all');
  const [discoverSort, setDiscoverSort] = useState<'featured' | 'rating' | 'year'>('featured');
  const [catalogRows, setCatalogRows] = useState<CatalogRowState[]>([]);

  // Search
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState<StremioMetaPreview[]>([]);
  const [searchLoading, setSearchLoading] = useState(false);
  const [searchErrors, setSearchErrors] = useState<string[]>([]);
  const [searchSubmitted, setSearchSubmitted] = useState(false);
  const [recentSearches, setRecentSearches] = useState<string[]>(() => loadRecentSearches());
  const searchDebounceRef = useRef<number | null>(null);
  const searchRequestIdRef = useRef(0);
  const detailsRequestIdRef = useRef(0);
  const streamsRequestIdRef = useRef(0);
  const subtitlesRequestIdRef = useRef(0);

  // Addons install state
  const [manifestInput, setManifestInput] = useState('');
  const [installingAddon, setInstallingAddon] = useState(false);
  const [addonInstallError, setAddonInstallError] = useState<string | null>(null);
  const [copiedAddonUrl, setCopiedAddonUrl] = useState<string | null>(null);
  const [addonTestStatus, setAddonTestStatus] = useState<Record<string, { state: 'testing' | 'ok' | 'err'; message: string }>>({});
  const [confirmAction, setConfirmAction] = useState<null | 'clear-cw' | 'clear-watched' | 'reset-settings' | 'delete-row'>(null);
  const [pendingDeleteRow, setPendingDeleteRow] = useState<{ key: string; title: string; isCollection?: boolean; collectionId?: string } | null>(null);

  // Android-matched Settings navigation & subpage states
  const [settingsPage, setSettingsPage] = useState<SettingsPage | null>(null);
  const [languagePicker, setLanguagePicker] = useState<null | 'audio' | 'sub'>(null);
  const [homeRowOrder, setHomeRowOrder] = useState<string[]>([]);
  const [hiddenHomeRows, setHiddenHomeRows] = useState<Record<string, boolean>>({});
  const [removedHomeRows, setRemovedHomeRows] = useState<Record<string, boolean>>({});
  const [editingRowKey, setEditingRowKey] = useState<string | null>(null);
  const [rowPosDraft, setRowPosDraft] = useState('');
  const [cacheClearedAt, setCacheClearedAt] = useState(0);
  const [showCustomMaxSize, setShowCustomMaxSize] = useState(false);
  const [customMaxSizeDraft, setCustomMaxSizeDraft] = useState('');
  const [customMaxSizeError, setCustomMaxSizeError] = useState<string | null>(null);
  const [addingInstantPlayAddon, setAddingInstantPlayAddon] = useState(false);
  const [addingInstantPlayLang, setAddingInstantPlayLang] = useState(false);
  const importBackupInputRef = useRef<HTMLInputElement | null>(null);
  const importCollectionsInputRef = useRef<HTMLInputElement | null>(null);

  // Details & Streams
  const [selectedPreview, setSelectedPreview] = useState<StremioMetaPreview | null>(null);
  const [metaDetail, setMetaDetail] = useState<StremioMetaDetail | null>(null);
  const [metaLoading, setMetaLoading] = useState(false);
  const [metaErrors, setMetaErrors] = useState<string[]>([]);
  const [selectedSeason, setSelectedSeason] = useState<number>(1);

  const [streamSheetTarget, setStreamSheetTarget] = useState<{
    videoId: string;
    label: string;
    season?: number;
    episode?: number;
  } | null>(null);
  const [streams, setStreams] = useState<ResolvedHttpStream[]>([]);
  const [streamFilter, setStreamFilter] = useState<string>('all');
  const [skippedTorrents, setSkippedTorrents] = useState(0);
  const [skippedExternal, setSkippedExternal] = useState(0);
  const [streamErrors, setStreamErrors] = useState<{ addonName: string; message: string }[]>([]);
  const [streamsLoading, setStreamsLoading] = useState(false);
  const [streamActionTarget, setStreamActionTarget] = useState<ResolvedHttpStream | null>(null);
  const [streamActionNotice, setStreamActionNotice] = useState<string | null>(null);
  const [previewDownloads, setPreviewDownloads] = useState<
    Array<{ id: string; title: string; quality: string; addonName: string; status: 'queued' | 'downloading' | 'completed'; pct: number; wifiOnly: boolean }>
  >([]);
  const streamLongPressRef = useRef<number | null>(null);
  const streamLongPressedRef = useRef(false);

  // Player overlay
  const [activePlayback, setActivePlayback] = useState<{
    stream: ResolvedHttpStream;
    videoId: string;
    title: string;
    subtitleLabel?: string;
    season?: number;
    episode?: number;
    initialPos: number;
  } | null>(null);
  const [addonSubtitles, setAddonSubtitles] = useState<StremioSubtitleTrack[]>([]);
  const [subtitlesLoading, setSubtitlesLoading] = useState(false);
  const [showPlayerDemo, setShowPlayerDemo] = useState(false);
  const instantPlayReqRef = useRef(0);
  const [instantPlayState, setInstantPlayState] = useState<{
    item: StremioMetaPreview;
    status: string;
  } | null>(null);

  useEffect(() => {
    saveNuvioLayout(layoutPrefs);
  }, [layoutPrefs]);

  useEffect(() => {
    saveRecentSearches(recentSearches);
  }, [recentSearches]);

  // Derive available catalogs & genre options from enabled installed addons
  const enabledAddons = useMemo(() => addons.filter((a) => a.enabled !== false), [addons]);

  const allCatalogs = useMemo(() => {
    const out: { addon: InstalledAddon; catalog: StremioCatalogDef }[] = [];
    for (const addon of enabledAddons) {
      for (const cat of addon.manifest.catalogs ?? []) {
        if (typeof cat.type === 'string' && cat.type.trim().length > 0) {
          const isSearchOnly = cat.extra?.some((e) => e.name === 'search' && e.isRequired);
          if (!isSearchOnly) out.push({ addon, catalog: cat });
        }
      }
    }
    return out;
  }, [enabledAddons]);

  const availableCatalogTypes = useMemo(() => {
    const types = new Set<string>();
    for (const { catalog } of allCatalogs) {
      if (catalog.type && catalog.type !== 'movie' && catalog.type !== 'series') {
        types.add(catalog.type);
      }
    }
    return [
      { id: 'all', label: 'All' },
      { id: 'movie', label: 'Movies' },
      { id: 'series', label: 'Series' },
      ...Array.from(types).map((t) => ({
        id: t,
        label: t.charAt(0).toUpperCase() + t.slice(1),
      })),
    ];
  }, [allCatalogs]);

  const availableGenres = useMemo(() => {
    const set = new Set<string>();
    for (const { catalog } of allCatalogs) {
      if (typeFilter !== 'all' && catalog.type !== typeFilter) continue;
      for (const opt of getCatalogGenreOptions(catalog)) {
        set.add(opt);
      }
    }
    return ['All', ...Array.from(set).slice(0, 14)];
  }, [allCatalogs, typeFilter]);

  useEffect(() => {
    if (!availableGenres.includes(genreFilter)) {
      setGenreFilter('All');
    }
  }, [availableGenres, genreFilter]);

  // Fetch Home catalog rows with stale-cache fallback (filtering lives inside Search → Discover)
  useEffect(() => {
    let cancelled = false;
    setIsStaleCache(false);

    if (allCatalogs.length === 0) {
      setCatalogRows([]);
      return;
    }

    const capped = allCatalogs.slice(0, 6);
    setCatalogRows(
      capped.map(({ addon, catalog }) => ({
        key: `${addon.manifest.id}:${catalog.type}:${catalog.id}`,
        title: formatCatalogHeading(catalog.name, catalog.type),
        type: catalog.type,
        addonName: addon.manifest.name,
        items: [],
        loading: true,
      }))
    );

    capped.forEach(({ addon, catalog }) => {
      const key = `${addon.manifest.id}:${catalog.type}:${catalog.id}`;
      fetchCatalogWithCache(addon, catalog)
        .then(({ items, fromStaleCache }) => {
          if (cancelled) return;
          if (fromStaleCache) setIsStaleCache(true);
          setCatalogRows((prev) =>
            prev.map((row) =>
              row.key === key ? { ...row, items: items.slice(0, 18), loading: false, error: undefined } : row
            )
          );
        })
        .catch((err) => {
          if (cancelled) return;
          setCatalogRows((prev) =>
            prev.map((row) =>
              row.key === key
                ? {
                    ...row,
                    loading: false,
                    error: err instanceof Error ? err.message : 'Addon catalog unavailable.',
                  }
                : row
            )
          );
        });
    });

    return () => {
      cancelled = true;
    };
  }, [allCatalogs, catalogRefreshNonce]);

  const retryCatalogRow = (rowKey: string) => {
    const match = allCatalogs.find(
      ({ addon, catalog }) => `${addon.manifest.id}:${catalog.type}:${catalog.id}` === rowKey
    );
    if (!match) return;
    setCatalogRows((prev) =>
      prev.map((r) => (r.key === rowKey ? { ...r, loading: true, error: undefined } : r))
    );
    fetchCatalogWithCache(match.addon, match.catalog)
      .then(({ items, fromStaleCache }) => {
        if (fromStaleCache) setIsStaleCache(true);
        setCatalogRows((prev) =>
          prev.map((r) =>
            r.key === rowKey ? { ...r, items: items.slice(0, 18), loading: false, error: undefined } : r
          )
        );
      })
      .catch((err) => {
        setCatalogRows((prev) =>
          prev.map((r) =>
            r.key === rowKey
              ? { ...r, loading: false, error: err instanceof Error ? err.message : 'Catalog unavailable.' }
              : r
          )
        );
      });
  };

  // NuvioMobile-Enhanced behavior: auto-hide empty/still-loading shelves and respect hideWatched
  const visibleCatalogRows = useMemo(
    () =>
      catalogRows
        .filter((r) => !r.loading && (r.items.length > 0 || Boolean(r.error)))
        .map((r) => ({
          ...r,
          items: layoutPrefs.hideWatched ? r.items.filter((it) => !watchedIds[it.id]) : r.items,
        }))
        .filter((r) => r.items.length > 0 || Boolean(r.error)),
    [catalogRows, layoutPrefs.hideWatched, watchedIds]
  );
  const posterCardWidth = layoutPrefs.posterSize === 'compact' ? 'w-[86px]' : 'w-[98px]';
  const anyCatalogLoading = catalogRows.some((r) => r.loading);
  const ptrEnabled =
    hostView === 'stremio' && (Boolean(selectedPreview) || (stremioTab === 'home' && addons.length > 0));

  useEffect(() => {
    if (ptrRefreshing && !anyCatalogLoading && !selectedPreview) {
      const id = window.setTimeout(() => setPtrRefreshing(false), 260);
      return () => window.clearTimeout(id);
    }
  }, [ptrRefreshing, anyCatalogLoading, selectedPreview]);

  const triggerPullRefresh = () => {
    if (!ptrEnabled || ptrRefreshing) return;
    setPtrRefreshing(true);
    setPtrPullPx(0);
    if (selectedPreview) {
      openDetails(selectedPreview, false).finally(() => {
        window.setTimeout(() => setPtrRefreshing(false), 300);
      });
    } else {
      setCatalogRefreshNonce((n) => n + 1);
      window.setTimeout(() => setPtrRefreshing(false), 1800);
    }
  };

  const handlePtrTouchStart = (e: React.TouchEvent<HTMLDivElement>) => {
    if (!ptrEnabled || ptrRefreshing) return;
    const scroller = bodyScrollRef.current;
    if (scroller && scroller.scrollTop <= 0) {
      ptrStartYRef.current = e.touches[0].clientY;
    } else {
      ptrStartYRef.current = null;
    }
  };

  const handlePtrTouchMove = (e: React.TouchEvent<HTMLDivElement>) => {
    if (!ptrEnabled || ptrRefreshing || ptrStartYRef.current === null) return;
    const dy = e.touches[0].clientY - ptrStartYRef.current;
    const scroller = bodyScrollRef.current;
    if (dy <= 0 || (scroller && scroller.scrollTop > 0)) {
      setPtrPullPx(0);
      return;
    }
    setPtrPullPx(Math.min(82, dy * 0.45));
  };

  const handlePtrTouchEnd = () => {
    if (ptrStartYRef.current === null) return;
    ptrStartYRef.current = null;
    if (ptrPullPx >= 52) {
      triggerPullRefresh();
    } else {
      setPtrPullPx(0);
    }
  };

  // Build featured hero slides from loaded addon catalog items (or showcase layout preview when no addons installed)
  const heroItems = useMemo(() => {
    if (addons.length === 0) {
      return PREVIEW_SHOWCASE_ITEMS.slice(0, 3);
    }
    const seen = new Set<string>();
    const list: StremioMetaPreview[] = [];
    for (const row of visibleCatalogRows) {
      for (const item of row.items) {
        const key = `${item.type}:${item.id}`;
        if (!seen.has(key) && (item.background || item.poster)) {
          seen.add(key);
          list.push(item);
        }
        if (list.length >= 6) return list;
      }
    }
    return list;
  }, [addons.length, visibleCatalogRows]);

  useEffect(() => {
    if (heroIndex >= heroItems.length) {
      setHeroIndex(0);
    }
  }, [heroItems.length, heroIndex]);

  // Auto-rotate hero carousel when enabled in Settings
  useEffect(() => {
    if (
      hostView !== 'stremio' ||
      stremioTab !== 'home' ||
      selectedPreview ||
      heroItems.length <= 1 ||
      !layoutPrefs.autoRotateHero
    ) {
      return;
    }
    const timer = window.setInterval(() => {
      setHeroIndex((idx) => (idx + 1) % heroItems.length);
    }, 6500);
    return () => window.clearInterval(timer);
  }, [hostView, stremioTab, selectedPreview, heroItems.length, layoutPrefs.autoRotateHero]);

  const activeHero = heroItems[heroIndex] ?? null;

  const installAddon = async (urlToInstall: string) => {
    setAddonInstallError(null);
    setInstallingAddon(true);
    try {
      const installed = await fetchAddonManifest(urlToInstall);
      const exists = addons.some((a) => a.manifestUrl === installed.manifestUrl);
      const next = exists
        ? addons.map((a) => (a.manifestUrl === installed.manifestUrl ? { ...installed, enabled: true } : a))
        : [...addons, { ...installed, enabled: true }];
      onAddonsChange(next);
      setManifestInput('');
    } catch (err) {
      setAddonInstallError(err instanceof Error ? err.message : 'Failed to install addon.');
    } finally {
      setInstallingAddon(false);
    }
  };

  const removeAddon = (manifestUrl: string) => {
    onAddonsChange(addons.filter((a) => a.manifestUrl !== manifestUrl));
  };

  const toggleAddonEnabled = (manifestUrl: string) => {
    onAddonsChange(
      addons.map((a) => (a.manifestUrl === manifestUrl ? { ...a, enabled: a.enabled === false } : a))
    );
  };

  const moveAddon = (index: number, delta: -1 | 1) => {
    const target = index + delta;
    if (target < 0 || target >= addons.length) return;
    const copy = [...addons];
    const [moved] = copy.splice(index, 1);
    copy.splice(target, 0, moved);
    onAddonsChange(copy);
  };

  const handleTestAddon = async (addon: InstalledAddon) => {
    setAddonTestStatus((prev) => ({
      ...prev,
      [addon.manifestUrl]: { state: 'testing', message: 'Testing...' },
    }));
    const res = await testAddonConnection(addon);
    setAddonTestStatus((prev) => ({
      ...prev,
      [addon.manifestUrl]: { state: res.ok ? 'ok' : 'err', message: res.message },
    }));
  };

  // Enhanced Discover items (filters live here instead of duplicating on Home)
  const discoverItems = useMemo(() => {
    const base: StremioMetaPreview[] =
      addons.length === 0
        ? PREVIEW_SHOWCASE_ITEMS.filter((it) => typeFilter === 'all' || it.type === typeFilter)
        : visibleCatalogRows
            .filter((row) => typeFilter === 'all' || row.type === typeFilter)
            .filter((row) => discoverSource === 'all' || row.key === discoverSource)
            .flatMap((row) => row.items)
            .filter(
              (item, idx, arr) =>
                arr.findIndex((x) => x.id === item.id && x.type === item.type) === idx
            );

    const filtered =
      genreFilter !== 'All'
        ? base.filter((it) => !it.genres || it.genres.includes(genreFilter))
        : base;

    const copy = [...filtered];
    if (discoverSort === 'rating') {
      copy.sort((a, b) => Number(b.imdbRating || 0) - Number(a.imdbRating || 0));
    } else if (discoverSort === 'year') {
      copy.sort((a, b) => {
        const ay = Number(extractYear(a.releaseInfo, a.year).slice(0, 4)) || 0;
        const by = Number(extractYear(b.releaseInfo, b.year).slice(0, 4)) || 0;
        return by - ay;
      });
    }
    return copy.slice(0, 36);
  }, [addons.length, typeFilter, genreFilter, visibleCatalogRows, discoverSource, discoverSort]);

  const openSearchTab = () => {
    setHostView('stremio');
    setStremioTab('search');
    setSettingsPage(null);
    setConfirmAction(null);
    setPendingDeleteRow(null);
    setLanguagePicker(null);
    setSelectedPreview(null);
    setStreamSheetTarget(null);
    window.setTimeout(() => searchInputRef.current?.focus(), 60);
  };

  const executeSearch = async (rawQuery: string, saveRecent = true) => {
    const q = rawQuery.trim();
    if (!q) return;
    const requestId = ++searchRequestIdRef.current;
    if (saveRecent) {
      setRecentSearches((prev) => [q, ...prev.filter((x) => x.toLowerCase() !== q.toLowerCase())].slice(0, 8));
    }
    setSearchLoading(true);
    setSearchSubmitted(true);
    setSearchErrors([]);
    setSearchResults([]);

    const searchable: { addon: InstalledAddon; catalog: StremioCatalogDef }[] = [];
    for (const addon of enabledAddons) {
      for (const cat of addon.manifest.catalogs ?? []) {
        if (
          (cat.type === 'movie' || cat.type === 'series') &&
          catalogSupportsExtra(cat, 'search')
        ) {
          searchable.push({ addon, catalog: cat });
        }
      }
    }

    if (searchable.length === 0) {
      setSearchLoading(false);
      setSearchErrors(['No enabled addon supports search. Add Cinemeta or enable a catalog addon.']);
      return;
    }

    const seen = new Set<string>();
    const combined: StremioMetaPreview[] = [];
    const errs: string[] = [];

    await Promise.all(
      searchable.slice(0, 6).map(async ({ addon, catalog }) => {
        try {
          const items = await fetchCatalog(addon, catalog, { search: q });
          for (const item of items) {
            const key = `${item.type}:${item.id}`;
            if (!seen.has(key)) {
              seen.add(key);
              combined.push(item);
            }
          }
        } catch (err) {
          errs.push(`${addon.manifest.name}: ${err instanceof Error ? err.message : 'Search failed'}`);
        }
      })
    );

    if (requestId !== searchRequestIdRef.current) return;
    setSearchResults(combined);
    setSearchErrors(errs);
    setSearchLoading(false);
  };

  const runSearch = async (e?: React.FormEvent) => {
    e?.preventDefault();
    if (searchDebounceRef.current) window.clearTimeout(searchDebounceRef.current);
    await executeSearch(searchQuery, true);
  };

  // Search-as-you-type debounce (450ms) once user types at least 2 characters
  useEffect(() => {
    if (searchDebounceRef.current) window.clearTimeout(searchDebounceRef.current);
    if (stremioTab !== 'search') {
      searchRequestIdRef.current += 1;
      setSearchLoading(false);
      return;
    }
    const trimmed = searchQuery.trim();
    if (trimmed.length < 2) {
      searchRequestIdRef.current += 1;
      setSearchLoading(false);
      return;
    }
    searchDebounceRef.current = window.setTimeout(() => {
      executeSearch(trimmed, false);
    }, 450);
    return () => {
      if (searchDebounceRef.current) window.clearTimeout(searchDebounceRef.current);
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [searchQuery, stremioTab]);

  const qualityRankValue = (q: string) => {
    const s = q.toLowerCase();
    if (s.includes('2160') || s.includes('4k')) return 5;
    if (s.includes('1080')) return 4;
    if (s.includes('720')) return 3;
    if (s.includes('576') || s.includes('480')) return 2;
    if (s.includes('360')) return 1;
    return 0;
  };

  const formatMaxSizeGb = (gb: number) => {
    if (!Number.isFinite(gb) || gb <= 0) return 'Any';
    return Number.isInteger(gb) ? String(gb) : String(Math.round(gb * 100) / 100);
  };

  const getPreferredAddonsList = (): string[] => {
    if (Array.isArray(layoutPrefs.instantPlayAddons)) return layoutPrefs.instantPlayAddons;
    const legacy = (layoutPrefs.instantPlayAddon ?? '').trim();
    return legacy ? [legacy] : [];
  };

  const getApplicableQualitiesList = (): InstantPlayQualityKey[] => {
    if (Array.isArray(layoutPrefs.instantPlayQualities)) return layoutPrefs.instantPlayQualities;
    if (layoutPrefs.instantPlayMinQuality === '4k') return ['4k'];
    if (layoutPrefs.instantPlayMinQuality === '1080p') return ['4k', '1080p'];
    if (layoutPrefs.instantPlayMinQuality === '720p') return ['4k', '1080p', '720p'];
    return [];
  };

  const getPreferredLanguagesList = (): string[] => {
    return Array.isArray(layoutPrefs.instantPlayLanguages) ? layoutPrefs.instantPlayLanguages : [];
  };

  const instantPlayAddonPriority = (addonName: string, prefList: string[]) => {
    if (prefList.length === 0) return 0;
    const target = addonName.trim().toLowerCase();
    const idx = prefList.findIndex((p) => p.trim().toLowerCase() === target);
    return idx >= 0 ? idx : Number.MAX_SAFE_INTEGER;
  };

  const instantPlayLanguagePriority = (streamLangs: string[] | undefined, prefLangs: string[]) => {
    if (prefLangs.length === 0) return 0;
    if (!streamLangs || streamLangs.length === 0) return Number.MAX_SAFE_INTEGER;
    let best = Number.MAX_SAFE_INTEGER;
    for (const code of streamLangs) {
      const idx = prefLangs.indexOf(code.trim().toLowerCase());
      if (idx >= 0 && idx < best) best = idx;
    }
    return best;
  };

  const shouldInstantPlay = (type: string, fromContinueWatching: boolean) => {
    if (!layoutPrefs.instantPlayEnabled) return false;
    const scope = layoutPrefs.instantPlayScope ?? 'continue';
    if (scope === 'all') return true;
    if (scope === 'movies') return fromContinueWatching || type !== 'series';
    return fromContinueWatching;
  };

  const matchesInstantPlay = (stream: ResolvedHttpStream) => {
    const allowedQuals = getApplicableQualitiesList();
    if (allowedQuals.length > 0 && !allowedQuals.includes(instantPlayQualityBucket(stream.quality))) {
      return false;
    }
    const maxGb = layoutPrefs.instantPlayMaxSizeGb ?? 0;
    const sizeBytes = stream.sizeBytes ?? stream.raw.behaviorHints?.videoSize ?? 0;
    if (maxGb > 0) {
      if (sizeBytes <= 0 || sizeBytes > maxGb * 1024 * 1024 * 1024) return false;
    }
    const prefLangs = getPreferredLanguagesList();
    if (layoutPrefs.instantPlayRequireLang && prefLangs.length > 0) {
      if (instantPlayLanguagePriority(stream.languages, prefLangs) === Number.MAX_SAFE_INTEGER) {
        return false;
      }
    }
    return true;
  };

  const describeInstantPlayRules = () => {
    const parts: string[] = [];
    const allowedQuals = getApplicableQualitiesList();
    if (allowedQuals.length > 0) {
      parts.push(allowedQuals.map((q) => getInstantPlayQualityLabel(q)).join(' → '));
    }
    const prefLangs = getPreferredLanguagesList();
    if (prefLangs.length > 0) {
      parts.push(
        prefLangs.map((l) => l.toUpperCase()).join(' → ') +
          (layoutPrefs.instantPlayRequireLang ? ' (req)' : '')
      );
    }
    const maxGb = layoutPrefs.instantPlayMaxSizeGb ?? 0;
    if (maxGb > 0) parts.push(`≤ ${formatMaxSizeGb(maxGb)} GB`);
    const prefAddons = getPreferredAddonsList();
    if (prefAddons.length > 0) parts.push(prefAddons.join(' → '));
    if (layoutPrefs.instantPlayWifiOnly) parts.push('Wi-Fi');
    return parts.length > 0 ? parts.join(' · ') : 'Best available stream';
  };

  const sortStreamList = (list: ResolvedHttpStream[]) => {
    const copy = [...list];
    if (layoutPrefs.streamSort === 'addon') return copy;
    if (layoutPrefs.streamSort === 'size') {
      return copy.sort(
        (a, b) =>
          (a.sizeBytes ?? a.raw.behaviorHints?.videoSize ?? Number.MAX_SAFE_INTEGER) -
          (b.sizeBytes ?? b.raw.behaviorHints?.videoSize ?? Number.MAX_SAFE_INTEGER)
      );
    }
    return copy.sort((a, b) => qualityRankValue(b.quality) - qualityRankValue(a.quality));
  };

  const sortInstantPlayStreams = (list: ResolvedHttpStream[]) => {
    const prefAddons = getPreferredAddonsList();
    const prefLangs = getPreferredLanguagesList();
    const allowedQuals = getApplicableQualitiesList();
    const copy = [...list];
    copy.sort((a, b) => {
      const pa = instantPlayAddonPriority(a.addonName, prefAddons);
      const pb = instantPlayAddonPriority(b.addonName, prefAddons);
      if (pa !== pb) return pa - pb;
      const la = instantPlayLanguagePriority(a.languages, prefLangs);
      const lb = instantPlayLanguagePriority(b.languages, prefLangs);
      if (la !== lb) return la - lb;
      const qa = instantPlayQualityPriority(a.quality, allowedQuals);
      const qb = instantPlayQualityPriority(b.quality, allowedQuals);
      if (qa !== qb) return qa - qb;
      if (layoutPrefs.streamSort === 'size') {
        return (
          (a.sizeBytes ?? a.raw.behaviorHints?.videoSize ?? Number.MAX_SAFE_INTEGER) -
          (b.sizeBytes ?? b.raw.behaviorHints?.videoSize ?? Number.MAX_SAFE_INTEGER)
        );
      }
      if (layoutPrefs.streamSort === 'addon') {
        return a.addonName.toLowerCase().localeCompare(b.addonName.toLowerCase());
      }
      return qualityRankValue(b.quality) - qualityRankValue(a.quality);
    });
    return copy;
  };

  const isPreviewOnUnmetered = () => {
    const nav = navigator as Navigator & {
      connection?: { type?: string; saveData?: boolean };
    };
    const conn = nav.connection;
    if (!conn) return true;
    if (conn.saveData) return false;
    if (conn.type === 'cellular') return false;
    return true;
  };

  const cancelInstantPlay = () => {
    instantPlayReqRef.current += 1;
    setInstantPlayState(null);
  };

  const runInstantPlay = async (
    item: StremioMetaPreview,
    resumeVideoId?: string,
    resumeLabel?: string
  ) => {
    const reqId = ++instantPlayReqRef.current;
    setInstantPlayState({ item, status: `Finding stream · ${describeInstantPlayRules()}` });

    try {
      let videoId = resumeVideoId || '';
      let subtitleLabel = resumeLabel;
      let season: number | undefined;
      let episode: number | undefined;
      let loadedMeta: StremioMetaDetail | null = null;

      if (item.type === 'series' && !videoId) {
        setInstantPlayState({ item, status: 'Picking next episode…' });
        const { meta } = await fetchMetaFromAddons(addons, item.type, item.id);
        if (reqId !== instantPlayReqRef.current) return;
        loadedMeta = meta;
        const eps = [...(meta?.videos ?? [])]
          .filter((v) => Boolean(v.id))
          .sort((a, b) => {
            const sa = a.season ?? 1;
            const sb = b.season ?? 1;
            if (sa !== sb) return sa - sb;
            return (a.episode ?? a.number ?? 0) - (b.episode ?? b.number ?? 0);
          });
        if (eps.length === 0) {
          setInstantPlayState(null);
          showNotice('No episodes found — opening Details');
          openDetails(item, false, { skipInstantPlay: true });
          return;
        }
        const today = new Date().toISOString().slice(0, 10);
        const isAired = (e: (typeof eps)[number]) =>
          !(typeof e.released === 'string' && e.released.length >= 10 && e.released.slice(0, 10) > today);
        const nextEp =
          eps.find((e) => (e.season ?? 1) > 0 && isAired(e) && !watchedIds[e.id]) ??
          eps.find((e) => (e.season ?? 1) > 0 && isAired(e)) ??
          eps.find((e) => isAired(e) && !watchedIds[e.id]) ??
          eps.find((e) => (e.season ?? 1) > 0 && !watchedIds[e.id]) ??
          eps.find((e) => !watchedIds[e.id]) ??
          eps[0];
        videoId = nextEp.id;
        season = nextEp.season ?? 1;
        episode = nextEp.episode ?? nextEp.number ?? 1;
        subtitleLabel = `S${season}E${episode} · ${nextEp.title || nextEp.name || `Episode ${episode}`}`;
      } else if (item.type === 'series' && videoId) {
        const parts = videoId.split(':');
        if (parts.length >= 3) {
          const parsedS = Number(parts[parts.length - 2]);
          const parsedE = Number(parts[parts.length - 1]);
          if (Number.isFinite(parsedS)) season = parsedS;
          if (Number.isFinite(parsedE)) episode = parsedE;
        }
      } else if (!videoId) {
        videoId = item.id;
      }

      setInstantPlayState({
        item,
        status: `${subtitleLabel ? `${subtitleLabel} · ` : ''}Searching addons…`,
      });

      const result = await fetchStreamsFromAddons(addons, item.type, videoId);
      if (reqId !== instantPlayReqRef.current) return;

      const matching = sortInstantPlayStreams(result.streams.filter(matchesInstantPlay));
      if (matching.length === 0) {
        setInstantPlayState(null);
        showNotice(
          result.streams.length > 0
            ? 'No stream matched your Instant Play rules — opening Details'
            : result.addonErrors.length > 0
            ? 'Stream lookup failed — opening Details'
            : 'No direct streams found — opening Details'
        );
        openDetails(item, true, { skipInstantPlay: true });
        return;
      }

      const winner = matching[0];
      setInstantPlayState(null);
      setSelectedPreview(item);
      if (loadedMeta) setMetaDetail(loadedMeta);
      setStreams(result.streams);
      const saved = progressList.find((p) => p.videoId === videoId);
      setActivePlayback({
        stream: winner,
        videoId,
        title: item.name,
        subtitleLabel: subtitleLabel && subtitleLabel !== item.name ? subtitleLabel : undefined,
        season,
        episode,
        initialPos: saved?.positionSec ?? 0,
      });
      const subReqId = ++subtitlesRequestIdRef.current;
      setSubtitlesLoading(true);
      setAddonSubtitles([]);
      const subs = await fetchSubtitlesFromAddons(addons, item.type, videoId);
      if (subReqId !== subtitlesRequestIdRef.current) return;
      setAddonSubtitles(subs.tracks);
      setSubtitlesLoading(false);
    } catch {
      if (reqId !== instantPlayReqRef.current) return;
      setInstantPlayState(null);
      showNotice('Instant Play couldn’t start — opening Details');
      openDetails(item, false, { skipInstantPlay: true });
    }
  };

  const openDetails = async (
    item: StremioMetaPreview,
    autoStreams = false,
    opts?: {
      fromContinueWatching?: boolean;
      resumeVideoId?: string;
      resumeLabel?: string;
      skipInstantPlay?: boolean;
    }
  ) => {
    if (!opts?.skipInstantPlay && shouldInstantPlay(item.type, Boolean(opts?.fromContinueWatching))) {
      if (layoutPrefs.instantPlayWifiOnly && !isPreviewOnUnmetered()) {
        showNotice('Mobile data detected — opening Details (Wi-Fi only)');
      } else {
        await runInstantPlay(item, opts?.resumeVideoId, opts?.resumeLabel);
        return;
      }
    }

    const requestId = ++detailsRequestIdRef.current;
    streamsRequestIdRef.current += 1;
    subtitlesRequestIdRef.current += 1;
    setSelectedPreview(item);
    setMetaDetail(null);
    setMetaErrors([]);
    setStreamSheetTarget(null);
    setMetaLoading(true);

    const { meta, errors } = await fetchMetaFromAddons(addons, item.type, item.id);
    if (requestId !== detailsRequestIdRef.current) return;
    setMetaLoading(false);
    setMetaErrors(errors);
    if (meta) {
      setMetaDetail(meta);
      const seasons = Array.from(
        new Set((meta.videos ?? []).map((v) => v.season ?? 1).filter((s) => s >= 0))
      ).sort((a, b) => a - b);
      setSelectedSeason(seasons.includes(1) ? 1 : seasons[0] ?? 1);
      if (autoStreams && meta.type === 'movie') {
        openStreamPickerFor(item, meta.id, meta.name);
      }
    } else if (autoStreams && item.type === 'movie') {
      openStreamPickerFor(item, item.id, item.name);
    }
  };

  const openStreamPickerFor = async (
    targetItem: StremioMetaPreview,
    videoId: string,
    label: string,
    season?: number,
    episode?: number
  ) => {
    const requestId = ++streamsRequestIdRef.current;
    subtitlesRequestIdRef.current += 1;
    setStreamSheetTarget({ videoId, label, season, episode });
    setStreams([]);
    setStreamFilter('all');
    setSkippedTorrents(0);
    setSkippedExternal(0);
    setStreamErrors([]);
    setStreamsLoading(true);

    const result = await fetchStreamsFromAddons(addons, targetItem.type, videoId);
    if (requestId !== streamsRequestIdRef.current) return;
    setStreams(result.streams);
    setSkippedTorrents(result.skippedTorrentsCount);
    setSkippedExternal(result.skippedExternalCount);
    setStreamErrors(result.addonErrors);
    setStreamsLoading(false);
  };

  const openStreamPicker = (
    videoId: string,
    label: string,
    season?: number,
    episode?: number
  ) => {
    if (!selectedPreview) return;
    openStreamPickerFor(selectedPreview, videoId, label, season, episode);
  };

  const startPlayback = async (stream: ResolvedHttpStream) => {
    if (!selectedPreview || !streamSheetTarget) return;
    const saved = progressList.find((p) => p.videoId === streamSheetTarget.videoId);
    setActivePlayback({
      stream,
      videoId: streamSheetTarget.videoId,
      title: selectedPreview.name,
      subtitleLabel: streamSheetTarget.label !== selectedPreview.name ? streamSheetTarget.label : undefined,
      season: streamSheetTarget.season,
      episode: streamSheetTarget.episode,
      initialPos: saved?.positionSec ?? 0,
    });
    const requestId = ++subtitlesRequestIdRef.current;
    setSubtitlesLoading(true);
    setAddonSubtitles([]);
    const subs = await fetchSubtitlesFromAddons(addons, selectedPreview.type, streamSheetTarget.videoId);
    if (requestId !== subtitlesRequestIdRef.current) return;
    setAddonSubtitles(subs.tracks);
    setSubtitlesLoading(false);
  };

  const handleSaveProgress = (pos: number, dur: number) => {
    if (!activePlayback || !selectedPreview || !layoutPrefs.rememberProgress) return;
    const entry: WatchProgressEntry = {
      metaId: selectedPreview.id,
      videoId: activePlayback.videoId,
      type: selectedPreview.type,
      name: selectedPreview.name,
      poster: selectedPreview.poster,
      episodeLabel: activePlayback.subtitleLabel,
      season: activePlayback.season,
      episode: activePlayback.episode,
      positionSec: pos,
      durationSec: dur,
      updatedAt: Date.now(),
      lastStreamUrl: activePlayback.stream.url,
      lastStreamTitle: activePlayback.stream.title,
    };
    const filtered = progressList.filter((p) => p.videoId !== entry.videoId);
    onProgressChange(pos > 2 ? [entry, ...filtered].slice(0, 20) : filtered);
  };

  const toggleWatched = (videoId: string) => {
    onWatchedChange({
      ...watchedIds,
      [videoId]: !watchedIds[videoId],
    });
  };

  const showNotice = (msg: string) => {
    setSettingsNotice(msg);
    window.setTimeout(() => setSettingsNotice((curr) => (curr === msg ? null : curr)), 2400);
  };

  const exportBackupJson = () => {
    const payload = {
      exportedAt: new Date().toISOString(),
      layoutPrefs,
      addons,
      library,
      collections,
      progressList,
      watchedIds,
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'tubestream-backup.json';
    a.click();
    window.setTimeout(() => URL.revokeObjectURL(url), 1000);
    showNotice('Backup downloaded');
  };

  const handleImportBackupFile = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const parsed = JSON.parse(String(reader.result || '{}'));
        if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
          showNotice('Invalid backup JSON file');
          return;
        }
        const safeNormalize = (rawUrl: unknown): string | null => {
          if (typeof rawUrl !== 'string' || !rawUrl.trim()) return null;
          try {
            return normalizeManifestUrl(rawUrl);
          } catch {
            return null;
          }
        };

        const rawPrefs =
          parsed.layoutPrefs && typeof parsed.layoutPrefs === 'object' && !Array.isArray(parsed.layoutPrefs)
            ? parsed.layoutPrefs
            : parsed.settings && typeof parsed.settings === 'object' && !Array.isArray(parsed.settings)
            ? parsed.settings
            : null;
        if (rawPrefs) {
          const mapped: Record<string, unknown> = { ...rawPrefs };
          if (mapped.posterSize === undefined && typeof mapped.compactPosters === 'boolean') {
            mapped.posterSize = mapped.compactPosters ? 'compact' : 'normal';
          }
          if (mapped.subSizeIdx === undefined && typeof mapped.subSize === 'number') {
            mapped.subSizeIdx = mapped.subSize;
          }
          if (mapped.subColorIdx === undefined && typeof mapped.subColor === 'number') {
            mapped.subColorIdx = mapped.subColor;
          }
          if (mapped.bufferMode === undefined && typeof mapped.buffer === 'number') {
            mapped.bufferMode = mapped.buffer;
          }
          if (mapped.aspectMode === undefined && typeof mapped.aspect === 'number') {
            mapped.aspectMode = mapped.aspect;
          }
          setLayoutPrefs((prev) => sanitizeNuvioLayout(mapped as Partial<NuvioLayoutPrefs>, prev));
        }

        if (Array.isArray(parsed.addons)) {
          const disabledSet = new Set<string>();
          if (Array.isArray(parsed.disabledAddons)) {
            for (const d of parsed.disabledAddons) {
              const norm = safeNormalize(d);
              if (norm) disabledSet.add(norm);
            }
          }
          const seen = new Set<string>();
          const nextAddons: InstalledAddon[] = [];
          for (const entry of parsed.addons) {
            if (typeof entry === 'string') {
              const normUrl = safeNormalize(entry);
              if (!normUrl || seen.has(normUrl)) continue;
              seen.add(normUrl);
              let host = 'Imported Addon';
              try {
                host = new URL(normUrl).hostname || host;
              } catch {
                // ignore
              }
              nextAddons.push({
                manifestUrl: normUrl,
                baseUrl: getAddonBaseUrl(normUrl),
                manifest: { id: normUrl, version: '0.0.0', name: host },
                installedAt: Date.now(),
                enabled: !disabledSet.has(normUrl),
              });
            } else if (entry && typeof entry === 'object') {
              const ao = entry as Partial<InstalledAddon>;
              const normUrl = safeNormalize(ao.manifestUrl);
              if (!normUrl || seen.has(normUrl)) continue;
              if (
                !ao.manifest ||
                typeof ao.manifest.id !== 'string' ||
                !ao.manifest.id.trim() ||
                typeof ao.manifest.name !== 'string' ||
                !ao.manifest.name.trim()
              ) {
                continue;
              }
              seen.add(normUrl);
              nextAddons.push({
                ...ao,
                manifestUrl: normUrl,
                baseUrl: getAddonBaseUrl(normUrl),
                manifest: ao.manifest,
                installedAt: typeof ao.installedAt === 'number' && Number.isFinite(ao.installedAt)
                  ? ao.installedAt
                  : Date.now(),
                enabled: ao.enabled !== false && !disabledSet.has(normUrl),
              });
            }
          }
          if (nextAddons.length > 0 || parsed.addons.length === 0) {
            onAddonsChange(nextAddons);
          }
        }

        if (Array.isArray(parsed.library)) {
          const validLib: LibraryEntry[] = [];
          for (const item of parsed.library) {
            if (!item || typeof item !== 'object') continue;
            const id = typeof item.id === 'string' ? item.id.trim() : '';
            if (!id) continue;
            validLib.push({
              id,
              type: typeof item.type === 'string' && item.type.trim() ? item.type.trim() : 'movie',
              name: typeof item.name === 'string' ? item.name : id,
              poster: typeof item.poster === 'string' ? item.poster : undefined,
              year: typeof item.year === 'string' ? item.year : undefined,
              imdbRating: typeof item.imdbRating === 'string' ? item.imdbRating : undefined,
              savedAt: typeof item.savedAt === 'number' && Number.isFinite(item.savedAt) ? item.savedAt : Date.now(),
            });
          }
          onLibraryChange(validLib);
        } else if (parsed.saved && typeof parsed.saved === 'object' && !Array.isArray(parsed.saved)) {
          const validLib: LibraryEntry[] = [];
          for (const rawItem of Object.values(parsed.saved)) {
            if (!rawItem || typeof rawItem !== 'object') continue;
            const item = rawItem as Record<string, unknown>;
            const id = typeof item.id === 'string' ? item.id.trim() : '';
            if (!id) continue;
            validLib.push({
              id,
              type: typeof item.type === 'string' && item.type.trim() ? item.type.trim() : 'movie',
              name: typeof item.name === 'string' ? item.name : id,
              poster: typeof item.poster === 'string' ? item.poster : undefined,
              year: typeof item.year === 'string' ? item.year : undefined,
              imdbRating:
                typeof item.rating === 'string'
                  ? item.rating
                  : typeof item.imdbRating === 'string'
                  ? item.imdbRating
                  : undefined,
              savedAt: typeof item.savedAt === 'number' && Number.isFinite(item.savedAt) ? item.savedAt : Date.now(),
            });
          }
          onLibraryChange(validLib);
        }

        if (Array.isArray(parsed.collections)) {
          const validCols: CollectionFolder[] = [];
          for (const col of parsed.collections) {
            if (!col || typeof col !== 'object') continue;
            const name = typeof col.name === 'string' ? col.name.trim() : '';
            if (!name) continue;
            const id = typeof col.id === 'string' && col.id.trim() ? col.id.trim() : `col_${Date.now()}_${validCols.length}`;
            validCols.push({
              id,
              name,
              items: Array.isArray(col.items) ? col.items.filter((i: unknown) => i && typeof i === 'object') : [],
              createdAt: typeof col.createdAt === 'number' && Number.isFinite(col.createdAt) ? col.createdAt : Date.now(),
              showOnHome: typeof col.showOnHome === 'boolean' ? col.showOnHome : true,
            });
          }
          onCollectionsChange(validCols);
        }

        if (Array.isArray(parsed.progressList)) {
          const validProgress: WatchProgressEntry[] = [];
          for (const p of parsed.progressList) {
            if (!p || typeof p !== 'object') continue;
            const videoId = typeof p.videoId === 'string' && p.videoId.trim() ? p.videoId.trim() : '';
            const metaId = typeof p.metaId === 'string' && p.metaId.trim() ? p.metaId.trim() : videoId;
            if (!videoId && !metaId) continue;
            validProgress.push({
              metaId,
              videoId: videoId || metaId,
              type: typeof p.type === 'string' && p.type.trim() ? p.type.trim() : 'movie',
              name: typeof p.name === 'string' ? p.name : metaId,
              poster: typeof p.poster === 'string' ? p.poster : undefined,
              episodeLabel: typeof p.episodeLabel === 'string' ? p.episodeLabel : undefined,
              season: typeof p.season === 'number' && Number.isFinite(p.season) ? p.season : undefined,
              episode: typeof p.episode === 'number' && Number.isFinite(p.episode) ? p.episode : undefined,
              positionSec: Number.isFinite(Number(p.positionSec)) ? Math.max(0, Number(p.positionSec)) : 0,
              durationSec: Number.isFinite(Number(p.durationSec)) ? Math.max(0, Number(p.durationSec)) : 0,
              updatedAt: typeof p.updatedAt === 'number' && Number.isFinite(p.updatedAt) ? p.updatedAt : Date.now(),
            });
          }
          onProgressChange(validProgress);
        } else if (parsed.progress && typeof parsed.progress === 'object' && !Array.isArray(parsed.progress)) {
          const validProgress: WatchProgressEntry[] = [];
          for (const [key, rawItem] of Object.entries(parsed.progress)) {
            if (!rawItem || typeof rawItem !== 'object') continue;
            const p = rawItem as Record<string, unknown>;
            const videoId = typeof p.videoId === 'string' && p.videoId.trim() ? p.videoId.trim() : key;
            const metaId = typeof p.metaId === 'string' && p.metaId.trim() ? p.metaId.trim() : videoId;
            if (!videoId) continue;
            const posMs = Number(p.positionMs);
            const durMs = Number(p.durationMs);
            validProgress.push({
              metaId,
              videoId,
              type: typeof p.type === 'string' && p.type.trim() ? p.type.trim() : 'movie',
              name: typeof p.name === 'string' ? p.name : metaId,
              poster: typeof p.poster === 'string' ? p.poster : undefined,
              episodeLabel: typeof p.episodeLabel === 'string' ? p.episodeLabel : undefined,
              positionSec: Number.isFinite(posMs) ? Math.max(0, Math.round(posMs / 1000)) : 0,
              durationSec: Number.isFinite(durMs) ? Math.max(0, Math.round(durMs / 1000)) : 0,
              updatedAt: typeof p.updatedAt === 'number' && Number.isFinite(p.updatedAt) ? p.updatedAt : Date.now(),
            });
          }
          onProgressChange(validProgress);
        }

        if (parsed.watchedIds && typeof parsed.watchedIds === 'object' && !Array.isArray(parsed.watchedIds)) {
          const nextWatched: Record<string, boolean> = {};
          for (const [k, v] of Object.entries(parsed.watchedIds)) {
            if (k && v === true) nextWatched[k] = true;
          }
          onWatchedChange(nextWatched);
        } else if (Array.isArray(parsed.watched)) {
          const nextWatched: Record<string, boolean> = {};
          for (const id of parsed.watched) {
            if (typeof id === 'string' && id.trim()) nextWatched[id.trim()] = true;
          }
          onWatchedChange(nextWatched);
        }

        showNotice('Backup restored');
      } catch {
        showNotice('Invalid backup JSON file');
      }
    };
    reader.readAsText(file);
  };

  const handleImportCollectionsFile = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    const reader = new FileReader();
    reader.onload = () => {
      try {
        const parsed = JSON.parse(String(reader.result || '[]'));
        const list = Array.isArray(parsed)
          ? parsed
          : Array.isArray(parsed.collections)
          ? parsed.collections
          : [];
        if (list.length === 0) {
          showNotice('No collections found in file');
          return;
        }
        const imported: CollectionFolder[] = list
          .filter((c: { name?: string }) => c && typeof c.name === 'string')
          .map((c: Partial<CollectionFolder>, idx: number) => ({
            id: c.id || `imp_${Date.now()}_${idx}`,
            name: c.name!.trim(),
            items: Array.isArray(c.items) ? c.items : [],
            createdAt: typeof c.createdAt === 'number' ? c.createdAt : Date.now(),
            showOnHome: c.showOnHome ?? true,
          }));
        if (imported.length === 0) {
          showNotice('No valid collections found');
          return;
        }
        onCollectionsChange([...imported, ...collections]);
        showNotice(`Imported ${imported.length} collection${imported.length === 1 ? '' : 's'}`);
      } catch {
        showNotice('Could not read collections file');
      }
    };
    reader.readAsText(file);
  };

  const removeProgressEntry = (videoId: string) => {
    onProgressChange(progressList.filter((p) => p.videoId !== videoId));
  };

  const markSeasonWatched = (episodes: StremioVideoEpisode[]) => {
    if (episodes.length === 0) return;
    const allWatched = episodes.every((ep) => watchedIds[ep.id]);
    const next = { ...watchedIds };
    for (const ep of episodes) {
      next[ep.id] = !allWatched;
    }
    onWatchedChange(next);
  };

  const streamFilterOptions = useMemo(() => {
    const qualities = ['4K', '1080p', '720p'].filter((q) => streams.some((s) => s.quality === q));
    const addonNames = Array.from(new Set(streams.map((s) => s.addonName)));
    return [
      { id: 'all', label: 'All' },
      ...qualities.map((q) => ({ id: `q:${q}`, label: q })),
      ...(addonNames.length > 1 ? addonNames.map((n) => ({ id: `a:${n}`, label: n })) : []),
    ];
  }, [streams]);

  const sortedStreams = useMemo(() => {
    const filtered = streams.filter((s) => {
      if (streamFilter === 'all') return true;
      if (streamFilter.startsWith('q:')) return s.quality === streamFilter.slice(2);
      if (streamFilter.startsWith('a:')) return s.addonName === streamFilter.slice(2);
      return true;
    });
    const copy = [...filtered];
    if (layoutPrefs.streamSort === 'addon') return copy;
    if (layoutPrefs.streamSort === 'size') {
      return copy.sort(
        (a, b) =>
          (a.sizeBytes ?? a.raw.behaviorHints?.videoSize ?? Number.MAX_SAFE_INTEGER) -
          (b.sizeBytes ?? b.raw.behaviorHints?.videoSize ?? Number.MAX_SAFE_INTEGER)
      );
    }
    const rank = (q: string) => {
      const s = q.toLowerCase();
      if (s.includes('2160') || s.includes('4k')) return 4;
      if (s.includes('1080')) return 3;
      if (s.includes('720')) return 2;
      if (s.includes('480')) return 1;
      return 0;
    };
    return copy.sort((a, b) => rank(b.quality) - rank(a.quality));
  }, [streams, layoutPrefs.streamSort, streamFilter]);

  const sortedLibrary = useMemo(() => {
    const copy = [...library];
    if (layoutPrefs.librarySort === 'title') {
      copy.sort((a, b) => a.name.localeCompare(b.name));
    } else if (layoutPrefs.librarySort === 'year') {
      copy.sort((a, b) => (Number(b.year?.slice(0, 4)) || 0) - (Number(a.year?.slice(0, 4)) || 0));
    } else {
      copy.sort((a, b) => b.savedAt - a.savedAt);
    }
    return copy;
  }, [library, layoutPrefs.librarySort]);

  const toggleSaved = (meta: StremioMetaPreview) => {
    const exists = library.some((e) => e.id === meta.id && e.type === meta.type);
    if (exists) {
      onLibraryChange(library.filter((e) => !(e.id === meta.id && e.type === meta.type)));
    } else {
      onLibraryChange([
        {
          id: meta.id,
          type: meta.type,
          name: meta.name,
          poster: meta.poster,
          year: extractYear(meta.releaseInfo, meta.year),
          imdbRating: meta.imdbRating ? String(meta.imdbRating) : undefined,
          savedAt: Date.now(),
        },
        ...library,
      ]);
    }
  };

  const activeCollection = useMemo(
    () => (activeCollectionId ? collections.find((c) => c.id === activeCollectionId) ?? null : null),
    [activeCollectionId, collections]
  );

  const toLibraryEntry = (meta: StremioMetaPreview): LibraryEntry => ({
    id: meta.id,
    type: meta.type,
    name: meta.name,
    poster: meta.poster,
    year: extractYear(meta.releaseInfo, meta.year),
    imdbRating: meta.imdbRating ? String(meta.imdbRating) : undefined,
    savedAt: Date.now(),
  });

  const createCollection = (rawName: string, initialItem?: StremioMetaPreview): CollectionFolder | null => {
    const name = rawName.trim();
    if (!name) return null;
    const folder: CollectionFolder = {
      id: `col-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
      name,
      items: initialItem ? [toLibraryEntry(initialItem)] : [],
      createdAt: Date.now(),
    };
    onCollectionsChange([folder, ...collections]);
    if (initialItem && !library.some((e) => e.id === initialItem.id && e.type === initialItem.type)) {
      onLibraryChange([toLibraryEntry(initialItem), ...library]);
    }
    return folder;
  };

  const deleteCollection = (colId: string) => {
    onCollectionsChange(collections.filter((c) => c.id !== colId));
    if (activeCollectionId === colId) {
      setActiveCollectionId(null);
      setRenamingCollection(false);
    }
  };

  const renameCollection = (colId: string, rawName: string) => {
    const name = rawName.trim();
    if (!name) return;
    onCollectionsChange(collections.map((c) => (c.id === colId ? { ...c, name } : c)));
    setRenamingCollection(false);
  };

  const toggleCollectionHome = (colId: string) => {
    onCollectionsChange(
      collections.map((c) => (c.id === colId ? { ...c, showOnHome: !c.showOnHome } : c))
    );
  };

  const toggleItemInCollection = (colId: string, item: StremioMetaPreview | LibraryEntry) => {
    const existsInLib = library.some((e) => e.id === item.id && e.type === item.type);
    const entry: LibraryEntry =
      'savedAt' in item ? item : toLibraryEntry(item);
    let added = false;
    onCollectionsChange(
      collections.map((c) => {
        if (c.id !== colId) return c;
        const has = c.items.some((i) => i.id === entry.id && i.type === entry.type);
        if (has) {
          return {
            ...c,
            items: c.items.filter((i) => !(i.id === entry.id && i.type === entry.type)),
          };
        }
        added = true;
        return { ...c, items: [entry, ...c.items] };
      })
    );
    if (added && !existsInLib) {
      onLibraryChange([entry, ...library]);
    }
  };

  useEffect(() => {
    if (!selectedPreview) {
      detailsRequestIdRef.current += 1;
      streamsRequestIdRef.current += 1;
      subtitlesRequestIdRef.current += 1;
      setMetaLoading(false);
      setStreamsLoading(false);
      setSubtitlesLoading(false);
    }
  }, [selectedPreview]);

  const activeMeta = metaDetail ?? selectedPreview;
  const seasonList = useMemo(() => {
    const eps = metaDetail?.videos ?? [];
    return Array.from(new Set(eps.map((v) => v.season ?? 1).filter((s) => s >= 0))).sort(
      (a, b) => a - b
    );
  }, [metaDetail]);

  const seasonEpisodes = useMemo<StremioVideoEpisode[]>(() => {
    return (metaDetail?.videos ?? [])
      .filter((v) => (v.season ?? 1) === selectedSeason)
      .sort((a, b) => (a.episode ?? a.number ?? 0) - (b.episode ?? b.number ?? 0));
  }, [metaDetail, selectedSeason]);

  const findNextEpisode = (): StremioVideoEpisode | null => {
    if (!activePlayback || !metaDetail?.videos?.length) return null;
    const sorted = [...metaDetail.videos].sort((a, b) => {
      const sa = a.season ?? 1;
      const sb = b.season ?? 1;
      if (sa !== sb) return sa - sb;
      return (a.episode ?? a.number ?? 0) - (b.episode ?? b.number ?? 0);
    });
    const idx = sorted.findIndex((v) => v.id === activePlayback.videoId);
    return idx >= 0 && idx < sorted.length - 1 ? sorted[idx + 1] : null;
  };

  const nextEpisode = findNextEpisode();
  const hasStreamAddon = enabledAddons.some((a) => addonSupportsResource(a.manifest, 'stream'));
  const isSaved = activeMeta ? library.some((l) => l.id === activeMeta.id && l.type === activeMeta.type) : false;
  const isHeroSaved = activeHero ? library.some((l) => l.id === activeHero.id && l.type === activeHero.type) : false;

  const isNuvioFullHero =
    hostView === 'stremio' &&
    stremioTab === 'home' &&
    !selectedPreview &&
    (Boolean(activeHero) || addons.length === 0);

  const effectiveTheme =
    layoutPrefs.themeMode === 'dark'
      ? 'dark'
      : layoutPrefs.themeMode === 'light'
      ? 'light'
      : layoutPrefs.themeMode === 'amoled'
      ? 'amoled'
      : layoutPrefs.themeMode === 'material'
      ? 'material'
      : layoutPrefs.hostTheme || 'youtube';

  const isMaterial = effectiveTheme === 'material';
  const isDarkPreview =
    effectiveTheme === 'material'
      ? typeof document !== 'undefined' && document.documentElement.classList.contains('dark')
      : effectiveTheme !== 'light' &&
        !(
          effectiveTheme === 'youtube' &&
          typeof document !== 'undefined' &&
          !document.documentElement.classList.contains('dark')
        );

  const settingsHeaderTitle = (page: SettingsPage | null): string => {
    switch (page) {
      case 'appearance':
        return 'Appearance';
      case 'home':
        return 'Home & Layout';
      case 'addons':
        return 'Addons & Sources';
      case 'playback':
        return 'Playback & Player';
      case 'languages':
        return 'Audio & Subtitles';
      case 'data':
        return 'Data & Storage';
      default:
        return 'Settings';
    }
  };

  const editableHomeRows = useMemo(() => {
    const base: Array<{
      key: string;
      title: string;
      subtitle: string;
      isContinue?: boolean;
      isCollection?: boolean;
      collectionId?: string;
    }> = [
      {
        key: '__continue__',
        title: 'Continue Watching',
        subtitle: `Built-in · ${progressList.length} in progress`,
        isContinue: true,
      },
    ];
    for (const col of collections) {
      if (col.showOnHome !== false && !removedHomeRows[`col:${col.id}`]) {
        base.push({
          key: `col:${col.id}`,
          title: col.name,
          subtitle: `Collection · ${col.items.length} title${col.items.length === 1 ? '' : 's'}`,
          isCollection: true,
          collectionId: col.id,
        });
      }
    }
    for (const addon of enabledAddons) {
      for (const cat of addon.manifest.catalogs ?? []) {
        const key = `${addon.manifest.id}:${cat.type}:${cat.id}`;
        if (!removedHomeRows[key]) {
          base.push({
            key,
            title: cat.name || cat.id,
            subtitle: `${addon.manifest.name} · ${cat.type === 'series' ? 'Series' : 'Movies'}`,
          });
        }
      }
    }
    if (homeRowOrder.length === 0) return base;
    const rank = new Map(homeRowOrder.map((k, idx) => [k, idx]));
    return [...base].sort((a, b) => {
      const ra = rank.has(a.key) ? rank.get(a.key)! : 9999;
      const rb = rank.has(b.key) ? rank.get(b.key)! : 9999;
      return ra - rb;
    });
  }, [progressList.length, collections, enabledAddons, removedHomeRows, homeRowOrder]);

  const moveHomeRow = (fromIdx: number, toIdx: number) => {
    const keys = editableHomeRows.map((r) => r.key);
    if (fromIdx < 0 || fromIdx >= keys.length) return;
    const clampedTo = Math.max(0, Math.min(keys.length - 1, toIdx));
    if (fromIdx === clampedTo) return;
    const [moved] = keys.splice(fromIdx, 1);
    keys.splice(clampedTo, 0, moved);
    setHomeRowOrder(keys);
  };

  const cacheStats = useMemo(() => {
    void cacheClearedAt;
    let totalBytes = 0;
    try {
      for (let i = 0; i < localStorage.length; i++) {
        const k = localStorage.key(i) || '';
        const v = localStorage.getItem(k) || '';
        if (k.includes('tubestream') || k.includes('nuvio') || k.includes('catalog')) {
          totalBytes += (k.length + v.length) * 2;
        }
      }
    } catch {
      // Ignore storage access errors in private mode.
    }
    const mb = totalBytes / (1024 * 1024);
    const catalogCount = catalogRows.length;
    const posterCount = catalogRows.reduce((acc, r) => acc + r.items.length, 0);
    return {
      summary: mb < 0.05 ? `${Math.max(1, Math.round(totalBytes / 1024))} KB` : `${mb.toFixed(1)} MB`,
      posters: `${posterCount} cached posters in session`,
      catalogs: `${catalogCount} catalog${catalogCount === 1 ? '' : 's'} · ${Math.max(1, Math.round(totalBytes / 1024))} KB stored`,
    };
  }, [catalogRows, cacheClearedAt]);

  const openSettingsPage = (page: SettingsPage | null) => {
    setSettingsPage(page);
    setConfirmAction(null);
    setPendingDeleteRow(null);
    setEditingRowKey(null);
    setLanguagePicker(null);
    if (bodyScrollRef.current) bodyScrollRef.current.scrollTop = 0;
  };

  return (
    <div
      data-yt-theme={effectiveTheme}
      className="relative mx-auto w-full max-w-[390px] rounded-[36px] border-[8px] border-neutral-900 dark:border-[#242424] bg-[var(--yt-bg)] text-[var(--yt-text)] shadow-2xl overflow-hidden flex flex-col h-[780px] transition-colors"
    >
      {/* Android 12 Status Bar */}
      <div
        className={`h-7 px-5 flex items-center justify-between text-[11px] font-medium shrink-0 tabular-nums z-30 ${
          isNuvioFullHero
            ? 'absolute top-0 inset-x-0 bg-gradient-to-b from-black/70 to-transparent text-white'
            : 'bg-[var(--yt-bg)] text-[var(--yt-muted)]'
        }`}
      >
        <span>9:41</span>
        <div
          className="h-3 w-3 rounded-full bg-neutral-900 dark:bg-neutral-700"
          aria-hidden="true"
        />
        <span>5G · 88%</span>
      </div>

      {/* Main Viewport */}
      <div className="relative flex-1 flex flex-col min-h-0 bg-[var(--yt-bg)]">
        {/* TOP HEADER — YouTube Header when on YouTube, Floating Nuvio Bar when on Hero Home */}
        {hostView !== 'stremio' ? (
          <div className="h-12 px-3 flex items-center justify-between gap-2 border-b border-[var(--yt-border)] bg-[var(--yt-bg)] shrink-0">
            <div className="flex items-center gap-2 min-w-0">
              {patchConfig.placement === 'logo-slot' && hostView !== 'youtube-you' ? (
                <button
                  onClick={() => {
                    setHostView('stremio');
                    setStremioTab('home');
                    setSelectedPreview(null);
                  }}
                  aria-label="Open TubeStream"
                  className="flex items-center gap-2 min-w-0 cursor-pointer"
                >
                  <div className="h-5 w-7 rounded-[5px] bg-[var(--yt-accent)] flex items-center justify-center shrink-0">
                    <Play className="h-3 w-3 fill-white text-white ml-0.5" />
                  </div>
                  <span className="font-display text-[15px] font-bold tracking-tight truncate">
                    YouTube
                  </span>
                </button>
              ) : (
                <>
                  <div className="h-5 w-7 rounded-[5px] bg-[var(--yt-accent)] flex items-center justify-center shrink-0">
                    <Play className="h-3 w-3 fill-white text-white ml-0.5" />
                  </div>
                  <span className="font-display text-[15px] font-bold tracking-tight truncate">
                    {hostView === 'youtube-you' ? 'You' : 'YouTube'}
                  </span>
                </>
              )}
            </div>

            <div className="flex items-center gap-1 shrink-0">
              <button
                onClick={openSearchTab}
                aria-label="Search"
                className="h-9 w-9 rounded-full flex items-center justify-center hover:bg-[var(--yt-surface)] transition-[background-color,transform] duration-150 active:scale-95"
              >
                <Search className="h-4.5 w-4.5" />
              </button>
            </div>
          </div>
        ) : (
          <div
            className={`h-12 px-2.5 flex items-center justify-between gap-2 shrink-0 z-30 ${
              isNuvioFullHero
                ? 'absolute top-7 inset-x-0 bg-gradient-to-b from-black/62 via-black/28 to-transparent text-white'
                : 'border-b border-[var(--yt-border)] bg-[var(--yt-bg)]'
            }`}
          >
            <div className="flex items-center gap-1.5 min-w-0">
              <button
                onClick={() => {
                  if (selectedPreview) {
                    setSelectedPreview(null);
                    setStreamSheetTarget(null);
                  } else if (stremioTab === 'library' && activeCollection) {
                    setActiveCollectionId(null);
                  } else if (stremioTab === 'search' && searchSubmitted) {
                    setSearchSubmitted(false);
                    setSearchResults([]);
                    setSearchErrors([]);
                  } else if (stremioTab === 'settings' && settingsPage) {
                    openSettingsPage(null);
                  } else {
                    setHostView('youtube-home');
                  }
                }}
                aria-label={
                  selectedPreview ||
                  (stremioTab === 'library' && activeCollection) ||
                  (stremioTab === 'search' && searchSubmitted) ||
                  (stremioTab === 'settings' && settingsPage)
                    ? 'Back'
                    : 'Back to YouTube'
                }
                className={`h-9 w-9 rounded-full flex items-center justify-center transition-[background-color,transform] duration-150 active:scale-95 shrink-0 ${
                  isNuvioFullHero
                    ? 'hover:bg-white/15'
                    : 'hover:bg-neutral-100 dark:hover:bg-white/10'
                }`}
              >
                <ArrowLeft className="h-5 w-5" />
              </button>
              <span className="font-display text-[15px] font-bold tracking-[-0.02em] truncate">
                {selectedPreview
                  ? selectedPreview.name
                  : stremioTab === 'home'
                  ? 'TubeStream'
                  : stremioTab === 'search'
                  ? 'Search'
                  : stremioTab === 'library'
                  ? activeCollection
                    ? activeCollection.name
                    : 'Library'
                  : settingsHeaderTitle(settingsPage)}
              </span>
            </div>
          </div>
        )}

        {/* Pull-to-refresh floating indicator */}
        {ptrEnabled && (ptrPullPx > 4 || ptrRefreshing) && (
          <div
            aria-hidden="true"
            className="pointer-events-none absolute top-14 left-1/2 -translate-x-1/2 z-40 h-9 w-9 rounded-full bg-[var(--yt-surface)] border border-[var(--yt-border)] shadow-lg flex items-center justify-center transition-transform duration-150"
            style={{
              transform: `translate(-50%, ${ptrRefreshing ? 8 : Math.min(44, ptrPullPx - 30)}px)`,
              opacity: ptrRefreshing ? 1 : Math.min(1, ptrPullPx / 32),
            }}
          >
            <RefreshCw
              className={`h-4 w-4 ${
                ptrRefreshing
                  ? 'animate-spin text-[var(--yt-accent)]'
                  : ptrPullPx >= 52
                  ? 'text-[var(--yt-accent)]'
                  : 'text-[var(--yt-muted)]'
              }`}
              style={!ptrRefreshing ? { transform: `rotate(${ptrPullPx * 4}deg)` } : undefined}
            />
          </div>
        )}

        {/* CONTENT BODY */}
        <div
          ref={bodyScrollRef}
          onTouchStart={handlePtrTouchStart}
          onTouchMove={handlePtrTouchMove}
          onTouchEnd={handlePtrTouchEnd}
          onTouchCancel={handlePtrTouchEnd}
          className="flex-1 overflow-y-auto thin-scrollbar min-h-0"
        >
          {/* YOUTUBE HOME (Shows where the Nuvio button lives before tapping it) */}
          {hostView === 'youtube-home' && (
            <div className="p-4 space-y-4">
              <div className="rounded-xl bg-[var(--yt-surface)] p-4 space-y-2.5">
                <p className="text-sm font-semibold">
                  Tap the top-left YouTube logo
                </p>
                <p className="text-xs text-[var(--yt-muted)] leading-relaxed">
                  Zero visual changes — keeps YouTube, Premium, or any custom Morphe logo untouched. Tapping it opens TubeStream directly.
                </p>
                <button
                  onClick={() => {
                    setHostView('stremio');
                    setStremioTab('home');
                  }}
                  className="h-9 px-3.5 rounded-lg bg-[var(--yt-accent)] hover:opacity-90 text-white text-xs font-medium inline-flex items-center gap-1.5 transition-[background-color,opacity]"
                >
                  Open TubeStream Home
                  <ChevronRight className="h-3.5 w-3.5" />
                </button>
              </div>
              <div className="space-y-3 opacity-60">
                {[1, 2, 3].map((i) => (
                  <div key={i} className="space-y-2">
                    <div className="aspect-video rounded-xl bg-[var(--yt-surface)]" />
                    <div className="flex gap-2.5">
                      <div className="h-8 w-8 rounded-full bg-[var(--yt-surface)] shrink-0" />
                      <div className="space-y-1.5 flex-1">
                        <div className="h-3 w-4/5 rounded bg-[var(--yt-surface)]" />
                        <div className="h-2.5 w-1/2 rounded bg-[var(--yt-surface)]" />
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* YOUTUBE "YOU" TAB (Alternative Entry Point) */}
          {hostView === 'youtube-you' && (
            <div className="p-4 space-y-3">
              <p className="text-xs font-medium text-[var(--yt-muted)]">
                Library & Patched Entries
              </p>
              <button
                onClick={() => {
                  setHostView('stremio');
                  setStremioTab('home');
                  setSelectedPreview(null);
                }}
                className="w-full p-3.5 rounded-xl bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] flex items-center justify-between transition-colors text-left"
              >
                <div className="flex items-center gap-3">
                  <div className="h-9 w-9 rounded-lg bg-[var(--yt-accent)] text-white flex items-center justify-center">
                    <Puzzle className="h-4.5 w-4.5" />
                  </div>
                  <div>
                    <p className="text-sm font-semibold">TubeStream</p>
                    <p className="text-[11px] text-[var(--yt-muted)] tabular-nums">
                      {addons.length} addon{addons.length === 1 ? '' : 's'} · {library.length} saved
                    </p>
                  </div>
                </div>
                <ChevronRight className="h-4 w-4 text-neutral-400" />
              </button>
              <p className="text-[11px] text-[var(--yt-muted)] leading-relaxed pt-1">
                In the “You Menu” placement strategy, the patch never modifies YouTube’s bottom navigation bar or top toolbar.
              </p>
            </div>
          )}

          {/* NUVIOMOBILE-ENHANCED HOME / STREMIO SECTION */}
          {hostView === 'stremio' && !selectedPreview && (
            <div className="pb-4">
              {/* HOME TAB — Cinema Contrast streaming homepage */}
              {stremioTab === 'home' && (
                <div className="space-y-5">
                  {/* COMPACT HERO */}
                  {activeHero && (
                    <div className="relative h-[312px] w-full overflow-hidden bg-[var(--yt-bg)]">
                      <PosterImage
                        src={activeHero.background || activeHero.poster}
                        alt={activeHero.name}
                        className="w-full h-full object-center"
                      />

                      {/* Measured multi-stop linear scrim (zero blur cost) */}
                      <div
                        className="absolute inset-0 pointer-events-none"
                        style={{
                          background:
                            'linear-gradient(to top, var(--yt-bg) 0%, rgba(10,10,12,0.86) 24%, rgba(10,10,12,0.44) 52%, rgba(10,10,12,0.16) 78%, rgba(10,10,12,0.36) 100%)',
                        }}
                      />

                      <div className="absolute bottom-0 inset-x-0 px-4 pb-3.5 space-y-1.5 z-20 text-white">
                        {activeHero.logo ? (
                          <img
                            src={activeHero.logo}
                            alt={activeHero.name}
                            referrerPolicy="no-referrer"
                            className="max-h-10 max-w-[186px] object-contain object-left"
                          />
                        ) : (
                          <h2 className="font-display text-[23px] font-bold leading-[1.12] tracking-[-0.025em] truncate">
                            {activeHero.name}
                          </h2>
                        )}

                        <p className="text-[11.5px] font-medium text-white/78 tabular-nums truncate">
                          {[
                            activeHero.type === 'series' ? 'Series' : 'Movie',
                            extractYear(activeHero.releaseInfo, activeHero.year),
                            activeHero.imdbRating ? `IMDb ${activeHero.imdbRating}` : '',
                          ]
                            .filter(Boolean)
                            .join(' · ')}
                        </p>

                        <div className="flex items-center justify-between gap-2 pt-1.5">
                          <div className="flex items-center gap-2">
                            {addons.length === 0 ? (
                              <button
                                onClick={() => installAddon(PUBLIC_SUGGESTED_ADDONS[0].url)}
                                disabled={installingAddon}
                                className="m3-pill h-9 px-4 rounded-[8px] bg-white text-[#0F0F12] hover:bg-white/92 text-[12px] font-semibold inline-flex items-center gap-1.5 transition-[opacity,transform] duration-150 active:scale-[0.96] disabled:opacity-70 whitespace-nowrap"
                              >
                                {installingAddon ? (
                                  <Loader2 className="h-3.5 w-3.5 animate-spin" />
                                ) : (
                                  <Play className="h-3 w-3 fill-current" />
                                )}
                                Load Cinemeta
                              </button>
                            ) : (
                              <button
                                onClick={() => openDetails(activeHero, true)}
                                className="m3-pill h-9 px-4.5 rounded-[8px] bg-white text-[#0F0F12] hover:bg-white/92 text-[12px] font-semibold inline-flex items-center gap-1.5 transition-[opacity,transform] duration-150 active:scale-[0.96] whitespace-nowrap"
                              >
                                <Play className="h-3 w-3 fill-current" />
                                Watch
                              </button>
                            )}

                            <button
                              onClick={() =>
                                addons.length === 0 ? setStremioTab('settings') : toggleSaved(activeHero)
                              }
                              aria-label={
                                addons.length === 0
                                  ? 'Add addon manifest'
                                  : isHeroSaved
                                  ? 'Remove from library'
                                  : 'Save to library'
                              }
                              className={`m3-pill h-9 w-9 rounded-[8px] flex items-center justify-center transition-[background-color,transform] duration-150 active:scale-[0.95] shrink-0 ${
                                addons.length > 0 && isHeroSaved
                                  ? 'bg-[var(--yt-accent)] text-white'
                                  : 'bg-white/16 hover:bg-white/24 text-white border border-white/15'
                              }`}
                            >
                              {addons.length === 0 ? (
                                <Plus className="h-4 w-4" />
                              ) : (
                                <Bookmark className={`h-3.5 w-3.5 ${isHeroSaved ? 'fill-current' : ''}`} />
                              )}
                            </button>
                          </div>

                          {heroItems.length > 1 && (
                            <div className="flex items-center gap-1.5">
                              {heroItems.map((slide, idx) => (
                                <button
                                  key={`${slide.type}:${slide.id}`}
                                  onClick={() => setHeroIndex(idx)}
                                  aria-label={`Slide ${idx + 1}`}
                                  className={`h-1 rounded-full transition-[width,background-color] duration-150 ${
                                    idx === heroIndex ? 'w-4 bg-white' : 'w-1.5 bg-white/35'
                                  }`}
                                />
                              ))}
                            </div>
                          )}
                        </div>

                        {addonInstallError && addons.length === 0 && (
                          <p className="text-[11px] text-[#FF6B63] pt-0.5">{addonInstallError}</p>
                        )}
                      </div>
                    </div>
                  )}

                  {/* Offline / Stale cache notice banner */}
                  {isStaleCache && addons.length > 0 && (
                    <div className="mx-3.5 px-3 py-2 rounded-lg bg-amber-500/10 border border-amber-500/25 text-amber-300 text-[11px] flex items-center justify-between gap-2">
                      <span className="flex items-center gap-1.5 min-w-0">
                        <WifiOff className="h-3.5 w-3.5 shrink-0" />
                        <span className="truncate">Offline — showing cached catalogs</span>
                      </span>
                      <button
                        onClick={() => setCatalogRefreshNonce((n) => n + 1)}
                        className="font-semibold underline underline-offset-2 shrink-0"
                      >
                        Retry
                      </button>
                    </div>
                  )}

                  {/* Minimal Preview Rows (when no addons are connected yet) */}
                  {addons.length === 0 && (
                    <div className="space-y-5">
                      <div className="space-y-2">
                        <h3 className="px-3.5 text-[13.5px] font-bold tracking-[-0.015em]">
                          Trending today
                        </h3>
                        <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                          {PREVIEW_SHOWCASE_ITEMS.map((item) => (
                            <button
                              key={`tr-${item.id}`}
                              onClick={() => installAddon(PUBLIC_SUGGESTED_ADDONS[0].url)}
                              className={`${posterCardWidth} shrink-0 text-left space-y-1.5 group snap-start active:scale-[0.97] transition-transform duration-150`}
                            >
                              <div className="m3-poster aspect-[2/3] rounded-[10px] overflow-hidden bg-[var(--yt-surface)]">
                                <PosterImage
                                  src={item.poster}
                                  alt={item.name}
                                  className="w-full h-full group-hover:scale-[1.03] transition-transform duration-150"
                                />
                              </div>
                              {(layoutPrefs.showPosterTitles ?? true) && (
                                <p className="text-[11px] font-medium truncate">{item.name}</p>
                              )}
                            </button>
                          ))}
                        </div>
                      </div>

                      <div className="space-y-2">
                        <h3 className="px-3.5 text-[13.5px] font-bold tracking-[-0.015em]">
                          Popular series
                        </h3>
                        <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                          {[
                            PREVIEW_SHOWCASE_ITEMS[4],
                            PREVIEW_SHOWCASE_ITEMS[0],
                            PREVIEW_SHOWCASE_ITEMS[2],
                            PREVIEW_SHOWCASE_ITEMS[3],
                          ].map((item) => (
                            <button
                              key={`ser-${item.id}`}
                              onClick={() => installAddon(PUBLIC_SUGGESTED_ADDONS[0].url)}
                              className={`${posterCardWidth} shrink-0 text-left space-y-1.5 group snap-start active:scale-[0.97] transition-transform duration-150`}
                            >
                              <div className="m3-poster aspect-[2/3] rounded-[10px] overflow-hidden bg-[var(--yt-surface)]">
                                <PosterImage
                                  src={item.poster}
                                  alt={item.name}
                                  className="w-full h-full group-hover:scale-[1.03] transition-transform duration-150"
                                />
                              </div>
                              {(layoutPrefs.showPosterTitles ?? true) && (
                                <p className="text-[11px] font-medium truncate">{item.name}</p>
                              )}
                            </button>
                          ))}
                        </div>
                      </div>

                      <div className="px-3.5 pt-1">
                        <button
                          onClick={() => setStremioTab('settings')}
                          className="text-[11px] text-[var(--yt-muted)] hover:text-[var(--yt-text)] transition-colors"
                        >
                          Preview · Configure addons in Settings
                        </button>
                      </div>
                    </div>
                  )}

                  {/* Quiet loading state */}
                  {addons.length > 0 && visibleCatalogRows.length === 0 && anyCatalogLoading && (
                    <div className="px-4 py-10 flex items-center justify-center gap-2 text-xs text-[var(--yt-muted)]">
                      <Loader2 className="h-3.5 w-3.5 animate-spin text-[var(--yt-accent)]" />
                      <span>Loading catalogs...</span>
                    </div>
                  )}

                  {/* Uniform minimal live catalog shelves */}
                  {visibleCatalogRows.map((row) => {
                    const useGrid = layoutPrefs.shelfRows >= 2;
                    const visibleItems = useGrid
                      ? row.items.slice(0, layoutPrefs.shelfRows * 3)
                      : row.items;
                    return (
                      <div key={row.key} className="space-y-2">
                        <h3 className="px-3.5 text-[13.5px] font-bold tracking-[-0.015em] truncate">
                          {row.title}
                        </h3>

                        {row.error ? (
                          <div className="mx-3.5 p-2.5 rounded-[10px] bg-[var(--yt-surface)] text-[11px] text-[#FF4E45] flex items-center justify-between gap-2">
                            <span className="flex items-start gap-2 min-w-0">
                              <AlertCircle className="h-3.5 w-3.5 shrink-0 mt-0.5" />
                              <span className="truncate">{row.error}</span>
                            </span>
                            <button
                              onClick={() => retryCatalogRow(row.key)}
                              className="px-2.5 py-1 rounded-[8px] bg-[var(--yt-surface-2)] text-[var(--yt-text)] font-medium shrink-0 hover:bg-white/15 active:scale-95 transition-transform duration-150"
                            >
                              Retry
                            </button>
                          </div>
                        ) : useGrid ? (
                          <div className="grid grid-cols-3 gap-2.5 px-3.5">
                            {visibleItems.map((item) => (
                              <button
                                key={`${item.type}:${item.id}`}
                                onClick={() => openDetails(item)}
                                className="text-left space-y-1.5 group active:scale-[0.97] transition-transform duration-150"
                              >
                                <div className="m3-poster aspect-[2/3] rounded-[10px] overflow-hidden bg-[var(--yt-surface)]">
                                  <PosterImage
                                    src={item.poster}
                                    alt={item.name}
                                    className="w-full h-full group-hover:scale-[1.03] transition-transform duration-150"
                                  />
                                </div>
                                {(layoutPrefs.showPosterTitles ?? true) && (
                                  <p className="text-[11px] font-medium truncate">{item.name}</p>
                                )}
                              </button>
                            ))}
                          </div>
                        ) : (
                          <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                            {visibleItems.map((item) => (
                              <button
                                key={`${item.type}:${item.id}`}
                                onClick={() => openDetails(item)}
                                className={`${posterCardWidth} shrink-0 text-left space-y-1.5 group snap-start active:scale-[0.97] transition-transform duration-150`}
                              >
                                <div className="m3-poster aspect-[2/3] rounded-[10px] overflow-hidden bg-[var(--yt-surface)]">
                                  <PosterImage
                                    src={item.poster}
                                    alt={item.name}
                                    className="w-full h-full group-hover:scale-[1.03] transition-transform duration-150"
                                  />
                                </div>
                                {(layoutPrefs.showPosterTitles ?? true) && (
                                  <p className="text-[11px] font-medium truncate">{item.name}</p>
                                )}
                              </button>
                            ))}
                          </div>
                        )}
                      </div>
                    );
                  })}

                  {/* Pinned Nuvio Collections on Home */}
                  {collections
                    .filter((c) => c.showOnHome && c.items.length > 0)
                    .map((col) => (
                      <div key={`home-col-${col.id}`} className="space-y-2">
                        <h3 className="px-3.5 text-[13.5px] font-bold tracking-[-0.015em] truncate">
                          {col.name}
                        </h3>
                        <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                          {col.items.map((item) => (
                            <button
                              key={`hc-${col.id}-${item.type}:${item.id}`}
                              onClick={() =>
                                openDetails({
                                  id: item.id,
                                  type: item.type,
                                  name: item.name,
                                  poster: item.poster,
                                  year: item.year,
                                  imdbRating: item.imdbRating,
                                })
                              }
                              className="w-[98px] shrink-0 text-left space-y-1.5 group snap-start active:scale-[0.97] transition-transform duration-150"
                            >
                              <div className="m3-poster aspect-[2/3] rounded-[10px] overflow-hidden bg-[var(--yt-surface)]">
                                <PosterImage
                                  src={item.poster}
                                  alt={item.name}
                                  className="w-full h-full group-hover:scale-[1.03] transition-transform duration-150"
                                />
                              </div>
                              {(layoutPrefs.showPosterTitles ?? true) && (
                                <p className="text-[11px] font-medium truncate">{item.name}</p>
                              )}
                            </button>
                          ))}
                        </div>
                      </div>
                    ))}
                </div>
              )}

              {/* SEARCH & ENHANCED DISCOVER TAB */}
              {stremioTab === 'search' && (
                <div className="p-3.5 space-y-3.5">
                  <form onSubmit={runSearch} className="flex gap-2">
                    <div className="relative flex-1">
                      <Search className="h-3.5 w-3.5 absolute left-2.5 top-1/2 -translate-y-1/2 text-[var(--yt-muted)]" />
                      <input
                        ref={searchInputRef}
                        type="text"
                        value={searchQuery}
                        onChange={(e) => {
                          setSearchQuery(e.target.value);
                          if (!e.target.value.trim()) {
                            searchRequestIdRef.current += 1;
                            setSearchLoading(false);
                            setSearchSubmitted(false);
                            setSearchResults([]);
                            setSearchErrors([]);
                          }
                        }}
                        placeholder="Search or discover below..."
                        className="w-full h-9 pl-8 pr-7 rounded-lg bg-[var(--yt-surface)] text-xs outline-none focus:ring-1 focus:ring-[var(--yt-accent)]"
                      />
                      {searchQuery && (
                        <button
                          type="button"
                          onClick={() => {
                            setSearchQuery('');
                            setSearchSubmitted(false);
                            setSearchResults([]);
                            setSearchErrors([]);
                            searchInputRef.current?.focus();
                          }}
                          aria-label="Clear search"
                          className="absolute right-2 top-1/2 -translate-y-1/2 text-[var(--yt-muted)] hover:text-[var(--yt-text)]"
                        >
                          <X className="h-3.5 w-3.5" />
                        </button>
                      )}
                    </div>
                    <button
                      type="submit"
                      disabled={searchLoading}
                      className="h-9 px-3 rounded-lg bg-[var(--yt-accent)] hover:opacity-90 text-white text-xs font-medium shrink-0 disabled:opacity-60"
                    >
                      {searchLoading ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : 'Go'}
                    </button>
                  </form>

                  {/* Recent searches chips */}
                  {!searchSubmitted && recentSearches.length > 0 && (
                    <div className="space-y-1.5">
                      <div className="flex items-center justify-between text-[10.5px] text-[var(--yt-muted)]">
                        <span>Recent</span>
                        <button
                          onClick={() => setRecentSearches([])}
                          className="hover:text-[var(--yt-text)]"
                        >
                          Clear
                        </button>
                      </div>
                      <div className="flex flex-wrap gap-1.5">
                        {recentSearches.map((q) => (
                          <button
                            key={q}
                            onClick={() => {
                              setSearchQuery(q);
                              executeSearch(q, true);
                            }}
                            className="px-2.5 h-6.5 rounded-md bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[10.5px] font-medium truncate max-w-[140px]"
                          >
                            {q}
                          </button>
                        ))}
                      </div>
                    </div>
                  )}

                  {/* Search results mode */}
                  {searchSubmitted ? (
                    <div className="space-y-3">
                      <div className="flex items-center justify-between text-[11px]">
                        <span className="text-[var(--yt-muted)] tabular-nums">
                          {searchLoading
                            ? 'Searching...'
                            : `${searchResults.length} result${
                                searchResults.length === 1 ? '' : 's'
                              }`}
                        </span>
                        <button
                          onClick={() => {
                            setSearchSubmitted(false);
                            setSearchResults([]);
                            setSearchErrors([]);
                            setSearchQuery('');
                          }}
                          className="font-medium text-[var(--yt-accent)] hover:underline"
                        >
                          Back to Discover
                        </button>
                      </div>

                      {searchErrors.map((msg, i) => (
                        <p key={i} className="text-[11px] text-[#FF4E45] flex items-start gap-1.5">
                          <AlertCircle className="h-3.5 w-3.5 shrink-0 mt-0.5" />
                          <span>{msg}</span>
                        </p>
                      ))}

                      {!searchLoading && searchResults.length === 0 && (
                        <div className="text-center py-6 space-y-2.5">
                          <p className="text-xs text-[var(--yt-muted)]">
                            {searchErrors.length > 0
                              ? 'Search timed out or addons were unreachable.'
                              : 'No matching titles returned across your addons.'}
                          </p>
                          {searchErrors.length > 0 && (
                            <button
                              type="button"
                              onClick={() => executeSearch(searchQuery, true)}
                              className="h-8 px-3 rounded-lg bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-xs font-medium"
                            >
                              Retry search
                            </button>
                          )}
                        </div>
                      )}

                      <div className="grid grid-cols-3 gap-2.5">
                        {searchResults.map((item) => (
                          <button
                            key={`${item.type}:${item.id}`}
                            onClick={() => openDetails(item)}
                            className="text-left space-y-1"
                          >
                            <div className="aspect-[2/3] rounded-lg overflow-hidden bg-[var(--yt-surface)]">
                              <PosterImage
                                src={item.poster}
                                alt={item.name}
                                className="w-full h-full"
                              />
                            </div>
                            {(layoutPrefs.showPosterTitles ?? true) && (
                              <p className="text-[11px] font-medium truncate">{item.name}</p>
                            )}
                            {(layoutPrefs.showPosterYear ?? true) && (
                              <p className="text-[10px] text-[var(--yt-muted)] truncate tabular-nums">
                                {item.type === 'series' ? 'Series' : 'Movie'}
                                {extractYear(item.releaseInfo, item.year)
                                  ? ` · ${extractYear(item.releaseInfo, item.year)}`
                                  : ''}
                              </p>
                            )}
                          </button>
                        ))}
                      </div>
                    </div>
                  ) : (
                    /* Enhanced Discover options right under the search box */
                    <div className="space-y-3">
                      <div className="flex items-center justify-between gap-2">
                        <span className="text-[12px] font-semibold tracking-tight">Discover</span>
                        <span className="text-[10.5px] text-[var(--yt-muted)] truncate tabular-nums">
                          {discoverItems.length} titles
                        </span>
                      </div>

                      {/* Type filter */}
                      <div className="flex items-center gap-1 p-0.5 rounded-lg bg-[var(--yt-surface)] overflow-x-auto no-scrollbar">
                        {availableCatalogTypes.map((opt) => (
                          <button
                            key={opt.id}
                            onClick={() => setTypeFilter(opt.id)}
                            className={`flex-1 min-w-[54px] px-2 h-7 rounded-md text-[11px] font-medium whitespace-nowrap transition-colors ${
                              typeFilter === opt.id
                                ? 'bg-[var(--yt-bg)] text-[var(--yt-text)] shadow-sm'
                                : 'text-[var(--yt-muted)]'
                            }`}
                          >
                            {opt.label}
                          </button>
                        ))}
                      </div>

                      {/* Source & Sort row */}
                      <div className="grid grid-cols-2 gap-1.5">
                        <select
                          aria-label="Filter by catalog source"
                          value={discoverSource}
                          onChange={(e) => setDiscoverSource(e.target.value)}
                          className="h-7.5 px-2 rounded-md bg-[var(--yt-surface)] text-[var(--yt-text)] text-[11px] outline-none border border-[var(--yt-border)]"
                        >
                          <option value="all">All catalogs</option>
                          {visibleCatalogRows.map((row) => (
                            <option key={row.key} value={row.key}>
                              {row.title}
                            </option>
                          ))}
                        </select>
                        <select
                          aria-label="Sort discover results"
                          value={discoverSort}
                          onChange={(e) =>
                            setDiscoverSort(e.target.value as 'featured' | 'rating' | 'year')
                          }
                          className="h-7.5 px-2 rounded-md bg-[var(--yt-surface)] text-[var(--yt-text)] text-[11px] outline-none border border-[var(--yt-border)]"
                        >
                          <option value="featured">Sort: Featured</option>
                          <option value="rating">Sort: Top rated</option>
                          <option value="year">Sort: Newest</option>
                        </select>
                      </div>

                      {/* Genre chips */}
                      {(availableGenres.length > 1 || addons.length === 0) && (
                        <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-0.5">
                          {(addons.length === 0
                            ? ['All', 'Sci-Fi', 'Drama', 'Thriller', 'Mystery', 'Adventure']
                            : availableGenres
                          ).map((genre) => (
                            <button
                              key={genre}
                              onClick={() => setGenreFilter(genre)}
                              className={`px-2.5 h-6.5 rounded-md text-[10.5px] font-medium whitespace-nowrap shrink-0 transition-colors ${
                                genreFilter === genre
                                  ? 'bg-[var(--yt-accent)] text-white'
                                  : 'bg-[var(--yt-surface)] text-[var(--yt-text)]'
                              }`}
                            >
                              {genre}
                            </button>
                          ))}
                        </div>
                      )}

                      {/* Discover grid */}
                      <div className="grid grid-cols-3 gap-2.5">
                        {discoverItems.map((item) => (
                          <button
                            key={`disc-${item.type}:${item.id}`}
                            onClick={() =>
                              addons.length === 0
                                ? installAddon(PUBLIC_SUGGESTED_ADDONS[0].url)
                                : openDetails(item)
                            }
                            className="text-left space-y-1 group"
                          >
                            <div className="aspect-[2/3] rounded-lg overflow-hidden bg-[var(--yt-surface)]">
                              <PosterImage
                                src={item.poster}
                                alt={item.name}
                                className="w-full h-full group-hover:scale-[1.03] transition-transform duration-200"
                              />
                            </div>
                            {(layoutPrefs.showPosterTitles ?? true) && (
                              <p className="text-[11px] font-medium truncate">{item.name}</p>
                            )}
                            {(layoutPrefs.showPosterYear ?? true) && (
                              <p className="text-[10px] text-[var(--yt-muted)] truncate tabular-nums">
                                {[
                                  extractYear(item.releaseInfo, item.year),
                                  item.imdbRating ? String(item.imdbRating) : '',
                                ]
                                  .filter(Boolean)
                                  .join(' · ')}
                              </p>
                            )}
                          </button>
                        ))}
                      </div>

                      {addons.length === 0 && (
                        <button
                          onClick={() => installAddon(PUBLIC_SUGGESTED_ADDONS[0].url)}
                          disabled={installingAddon}
                          className="w-full h-9 rounded-lg bg-[var(--yt-accent)] hover:opacity-90 text-white text-xs font-semibold inline-flex items-center justify-center gap-1.5 disabled:opacity-60"
                        >
                          {installingAddon ? (
                            <Loader2 className="h-3.5 w-3.5 animate-spin" />
                          ) : (
                            <Plus className="h-3.5 w-3.5" />
                          )}
                          Load live Cinemeta catalog
                        </button>
                      )}
                    </div>
                  )}
                </div>
              )}

              {/* LIBRARY TAB */}
              {stremioTab === 'library' && (
                activeCollection ? (
                  <div className="p-3.5 space-y-4">
                    <div className="flex items-center justify-between gap-2">
                      <p className="text-[11px] text-[var(--yt-muted)] tabular-nums">
                        {activeCollection.items.length} title
                        {activeCollection.items.length === 1 ? '' : 's'}
                      </p>
                      <div className="flex items-center gap-3">
                        <button
                          onClick={() => {
                            setRenamingCollection((v) => !v);
                            setRenameValue(activeCollection.name);
                          }}
                          className="text-[11px] font-medium text-[var(--yt-muted)] hover:text-[var(--yt-text)] inline-flex items-center gap-1"
                        >
                          <Pencil className="h-3 w-3" />
                          Rename
                        </button>
                        <button
                          onClick={() => deleteCollection(activeCollection.id)}
                          className="text-[11px] font-medium text-[#FF4E45] hover:underline inline-flex items-center gap-1"
                        >
                          <Trash2 className="h-3 w-3" />
                          Delete
                        </button>
                      </div>
                    </div>

                    {renamingCollection && (
                      <form
                        onSubmit={(e) => {
                          e.preventDefault();
                          renameCollection(activeCollection.id, renameValue);
                        }}
                        className="flex gap-1.5"
                      >
                        <input
                          type="text"
                          autoFocus
                          value={renameValue}
                          onChange={(e) => setRenameValue(e.target.value)}
                          maxLength={40}
                          className="flex-1 h-8 px-2.5 rounded-lg bg-[var(--yt-surface)] text-[11.5px] outline-none focus:ring-1 focus:ring-[var(--yt-accent)]"
                        />
                        <button
                          type="submit"
                          disabled={!renameValue.trim()}
                          className="h-8 px-3 rounded-lg bg-[var(--yt-accent)] text-white text-[11px] font-medium disabled:opacity-50"
                        >
                          Save
                        </button>
                      </form>
                    )}

                    <label className="flex items-center justify-between gap-2 text-[11.5px] py-1.5 px-2.5 rounded-lg bg-[var(--yt-surface)] cursor-pointer">
                      <span>Show as row on Home</span>
                      <input
                        type="checkbox"
                        checked={Boolean(activeCollection.showOnHome)}
                        onChange={() => toggleCollectionHome(activeCollection.id)}
                        className="accent-[var(--yt-accent)] h-3.5 w-3.5"
                      />
                    </label>

                    {activeCollection.items.length === 0 ? (
                      <div className="py-8 text-center space-y-1">
                        <Folder className="h-5 w-5 mx-auto text-neutral-400" />
                        <p className="text-xs font-medium">Collection is empty</p>
                        <p className="text-[11px] text-[var(--yt-muted)]">
                          Open any title and tap the folder icon to add it here.
                        </p>
                      </div>
                    ) : (
                      <div className="grid grid-cols-3 gap-2.5">
                        {activeCollection.items.map((item) => (
                          <div key={`${item.type}:${item.id}`} className="relative space-y-1 group">
                            <button
                              onClick={() =>
                                openDetails({
                                  id: item.id,
                                  type: item.type,
                                  name: item.name,
                                  poster: item.poster,
                                  year: item.year,
                                  imdbRating: item.imdbRating,
                                })
                              }
                              className="w-full text-left space-y-1"
                            >
                              <div className="aspect-[2/3] rounded-lg overflow-hidden bg-[var(--yt-surface)]">
                                <PosterImage
                                  src={item.poster}
                                  alt={item.name}
                                  className="w-full h-full group-hover:scale-[1.03] transition-transform duration-200"
                                />
                              </div>
                              {(layoutPrefs.showPosterTitles ?? true) && (
                                <p className="text-[11px] font-medium truncate">{item.name}</p>
                              )}
                            </button>
                            <button
                              onClick={() => toggleItemInCollection(activeCollection.id, item)}
                              aria-label={`Remove ${item.name} from ${activeCollection.name}`}
                              className="absolute top-1 right-1 h-5 w-5 rounded-full bg-black/65 text-white flex items-center justify-center opacity-90 hover:bg-[var(--yt-accent)] transition-colors"
                            >
                              <X className="h-3 w-3" />
                            </button>
                          </div>
                        ))}
                      </div>
                    )}

                    {/* Quick add from saved library */}
                    {library.some(
                      (li) => !activeCollection.items.some((ci) => ci.id === li.id && ci.type === li.type)
                    ) && (
                      <div className="pt-3 border-t border-[var(--yt-border)] space-y-2">
                        <h4 className="text-[12px] font-semibold">Add from library</h4>
                        <div className="flex gap-2 overflow-x-auto no-scrollbar">
                          {library
                            .filter(
                              (li) =>
                                !activeCollection.items.some((ci) => ci.id === li.id && ci.type === li.type)
                            )
                            .map((li) => (
                              <button
                                key={`add-${li.type}:${li.id}`}
                                onClick={() => toggleItemInCollection(activeCollection.id, li)}
                                className="w-[74px] shrink-0 text-left space-y-1 group"
                              >
                                <div className="relative aspect-[2/3] rounded-md overflow-hidden bg-[var(--yt-surface)]">
                                  <PosterImage src={li.poster} alt={li.name} className="w-full h-full" />
                                  <div className="absolute inset-0 bg-black/30 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                                    <Plus className="h-4 w-4 text-white" />
                                  </div>
                                </div>
                                {(layoutPrefs.showPosterTitles ?? true) && (
                                  <p className="text-[10px] truncate">{li.name}</p>
                                )}
                              </button>
                            ))}
                        </div>
                      </div>
                    )}
                  </div>
                ) : (
                  <div className="py-3.5 space-y-5">
                    {/* Top Row: Continue watching (live progress, or layout preview before addons connect) */}
                    {(progressList.length > 0 || addons.length === 0) && (
                      <div className="space-y-2">
                        <h3 className="px-3.5 text-[13.5px] font-bold tracking-[-0.015em]">
                          Continue watching
                        </h3>
                        <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                          {progressList.length > 0
                            ? progressList.map((entry) => {
                                const pct =
                                  entry.durationSec > 0
                                    ? Math.min(100, Math.round((entry.positionSec / entry.durationSec) * 100))
                                    : 10;
                                return (
                                  <div
                                    key={entry.videoId}
                                    className="relative w-[154px] shrink-0 space-y-1.5 group snap-start"
                                  >
                                    <button
                                      onClick={() =>
                                        openDetails(
                                          {
                                            id: entry.metaId,
                                            type: entry.type,
                                            name: entry.name,
                                            poster: entry.poster,
                                          },
                                          false,
                                          {
                                            fromContinueWatching: true,
                                            resumeVideoId: entry.videoId,
                                            resumeLabel: entry.episodeLabel,
                                          }
                                        )
                                      }
                                      className="w-full text-left space-y-1.5 active:scale-[0.97] transition-transform duration-150"
                                    >
                                      <div className="m3-poster relative aspect-video rounded-[10px] overflow-hidden bg-[var(--yt-surface)]">
                                        <PosterImage
                                          src={entry.poster}
                                          alt={entry.name}
                                          className="w-full h-full object-center group-hover:scale-[1.03] transition-transform duration-150"
                                        />
                                        <div className="absolute bottom-0 inset-x-0 h-[2.5px] bg-white/22">
                                          <div className="h-full bg-[var(--yt-accent)]" style={{ width: `${pct}%` }} />
                                        </div>
                                      </div>
                                      <p className="text-[11px] font-medium truncate">{entry.name}</p>
                                    </button>
                                    <button
                                      onClick={() => removeProgressEntry(entry.videoId)}
                                      aria-label={`Remove ${entry.name} from Continue Watching`}
                                      className="absolute top-1 right-1 h-5.5 w-5.5 rounded-full bg-black/72 text-white flex items-center justify-center hover:bg-[var(--yt-accent)] transition-[background-color,transform] duration-150 active:scale-90"
                                    >
                                      <X className="h-3 w-3" />
                                    </button>
                                  </div>
                                );
                              })
                            : PREVIEW_SHOWCASE_ITEMS.slice(0, 3).map((item) => (
                                <button
                                  key={`cw-${item.id}`}
                                  onClick={() => installAddon(PUBLIC_SUGGESTED_ADDONS[0].url)}
                                  className="w-[154px] shrink-0 text-left space-y-1.5 group snap-start active:scale-[0.97] transition-transform duration-150"
                                >
                                  <div className="m3-poster relative aspect-video rounded-[10px] overflow-hidden bg-[var(--yt-surface)]">
                                    <PosterImage
                                      src={item.background || item.poster}
                                      alt={item.name}
                                      className="w-full h-full object-center group-hover:scale-[1.03] transition-transform duration-150"
                                    />
                                    <div className="absolute bottom-0 inset-x-0 h-[2.5px] bg-white/22">
                                      <div
                                        className="h-full bg-[var(--yt-accent)]"
                                        style={{ width: `${item.progressPct ?? 45}%` }}
                                      />
                                    </div>
                                  </div>
                                  <p className="text-[11px] font-medium truncate">{item.name}</p>
                                </button>
                              ))}
                        </div>
                      </div>
                    )}

                    {/* Downloads tracker inside Library tab */}
                    <div className="px-3.5 space-y-2">
                      <div className="flex items-center justify-between gap-2">
                        <h3 className="text-[13px] font-semibold tracking-tight">Downloads</h3>
                        <button
                          type="button"
                          onClick={() =>
                            setLayoutPrefs((p) => ({
                              ...p,
                              wifiOnlyDownloads: !(p.wifiOnlyDownloads ?? true),
                            }))
                          }
                          className={`h-6 px-2.5 rounded-md text-[10.5px] font-medium border transition-colors ${
                            (layoutPrefs.wifiOnlyDownloads ?? true)
                              ? 'border-[var(--yt-accent)]/40 text-[var(--yt-accent)] bg-[var(--yt-accent)]/10'
                              : 'border-[var(--yt-border)] text-[var(--yt-muted)]'
                          }`}
                        >
                          Wi-Fi only: {(layoutPrefs.wifiOnlyDownloads ?? true) ? 'ON' : 'OFF'}
                        </button>
                      </div>
                      {previewDownloads.length === 0 ? (
                        <div className="rounded-xl bg-[var(--yt-surface)] px-3 py-2.5 text-[11px] text-[var(--yt-muted)]">
                          No downloads yet. Long-press (or right-click) any source on a Details page to save it offline.
                        </div>
                      ) : (
                        <div className="space-y-2">
                          {previewDownloads.map((dl) => (
                            <div
                              key={dl.id}
                              className="rounded-xl bg-[var(--yt-surface)] p-2.5 space-y-1.5"
                            >
                              <div className="flex items-center justify-between gap-2">
                                <p className="text-[11.5px] font-medium truncate">{dl.title}</p>
                                <span
                                  className={`text-[10px] font-semibold shrink-0 tabular-nums ${
                                    dl.status === 'completed'
                                      ? 'text-emerald-500'
                                      : 'text-[var(--yt-accent)]'
                                  }`}
                                >
                                  {dl.status === 'completed'
                                    ? 'Completed'
                                    : dl.status === 'queued'
                                    ? dl.wifiOnly
                                      ? 'Queued (Wi-Fi)'
                                      : 'Queued'
                                    : `Downloading ${dl.pct}%`}
                                </span>
                              </div>
                              <p className="text-[10.5px] text-[var(--yt-muted)] truncate">
                                {dl.quality} · {dl.addonName}
                              </p>
                              {dl.status !== 'completed' && (
                                <div className="h-1.5 rounded-full bg-[var(--yt-border)] overflow-hidden">
                                  <div
                                    className="h-full bg-[var(--yt-accent)] transition-[width] duration-150"
                                    style={{ width: `${Math.max(4, dl.pct)}%` }}
                                  />
                                </div>
                              )}
                              <div className="flex justify-end">
                                <button
                                  type="button"
                                  onClick={() =>
                                    setPreviewDownloads((prev) => prev.filter((item) => item.id !== dl.id))
                                  }
                                  className="text-[10.5px] text-[var(--yt-muted)] hover:text-[var(--yt-text)]"
                                >
                                  {dl.status === 'completed' ? 'Remove' : 'Cancel'}
                                </button>
                              </div>
                            </div>
                          ))}
                        </div>
                      )}
                    </div>

                    {/* Collections Row */}
                    <div className="space-y-2">
                      <div className="px-3.5 flex items-center justify-between gap-2">
                        <h3 className="text-[13px] font-semibold tracking-tight">Collections</h3>
                        <button
                          onClick={() => {
                            setCreatingCollection((v) => !v);
                            setNewCollectionName('');
                          }}
                          className="text-[11px] font-medium text-[var(--yt-accent)] hover:underline inline-flex items-center gap-0.5"
                        >
                          <Plus className="h-3 w-3" />
                          New
                        </button>
                      </div>

                      {creatingCollection && (
                        <form
                          onSubmit={(e) => {
                            e.preventDefault();
                            if (createCollection(newCollectionName)) {
                              setNewCollectionName('');
                              setCreatingCollection(false);
                            }
                          }}
                          className="px-3.5 flex gap-1.5"
                        >
                          <input
                            type="text"
                            autoFocus
                            value={newCollectionName}
                            onChange={(e) => setNewCollectionName(e.target.value)}
                            placeholder="Collection name"
                            maxLength={40}
                            className="flex-1 h-8 px-2.5 rounded-lg bg-[var(--yt-surface)] text-[11.5px] outline-none focus:ring-1 focus:ring-[var(--yt-accent)]"
                          />
                          <button
                            type="submit"
                            disabled={!newCollectionName.trim()}
                            className="h-8 px-3 rounded-lg bg-[var(--yt-accent)] text-white text-[11px] font-medium disabled:opacity-50"
                          >
                            Add
                          </button>
                        </form>
                      )}

                      {collections.length > 0 ? (
                        <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                          {collections.map((col) => {
                            const cover = col.items[0]?.poster;
                            return (
                              <button
                                key={col.id}
                                onClick={() => setActiveCollectionId(col.id)}
                                className="w-[132px] shrink-0 text-left space-y-1 group snap-start"
                              >
                                <div className="relative h-[74px] rounded-lg overflow-hidden bg-[var(--yt-surface)] border border-[var(--yt-border)] flex items-center justify-center">
                                  {cover ? (
                                    <>
                                      <PosterImage
                                        src={cover}
                                        alt={col.name}
                                        className="w-full h-full object-center group-hover:scale-[1.03] transition-transform duration-200"
                                      />
                                      <div className="absolute inset-0 bg-gradient-to-t from-black/55 to-transparent" />
                                    </>
                                  ) : (
                                    <Folder className="h-5 w-5 text-neutral-400" />
                                  )}
                                  <span
                                    className={`absolute bottom-1.5 right-2 text-[10px] font-medium tabular-nums ${
                                      cover ? 'text-white/90' : 'text-[var(--yt-muted)]'
                                    }`}
                                  >
                                    {col.items.length}
                                  </span>
                                </div>
                                <p className="text-[11px] font-medium truncate">{col.name}</p>
                              </button>
                            );
                          })}
                        </div>
                      ) : addons.length === 0 ? (
                        <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                          {[
                            { id: 'pv-watch', name: 'Watchlist', count: 2, cover: PREVIEW_SHOWCASE_ITEMS[0].poster },
                            { id: 'pv-scifi', name: 'Sci-Fi', count: 2, cover: PREVIEW_SHOWCASE_ITEMS[1].poster },
                            { id: 'pv-night', name: 'Late night', count: 1, cover: PREVIEW_SHOWCASE_ITEMS[2].poster },
                          ].map((pv) => (
                            <button
                              key={pv.id}
                              onClick={() => {
                                setCreatingCollection(true);
                                setNewCollectionName(pv.name);
                              }}
                              className="w-[132px] shrink-0 text-left space-y-1 group snap-start"
                            >
                              <div className="relative h-[74px] rounded-lg overflow-hidden bg-neutral-900 border border-[var(--yt-border)]">
                                <PosterImage
                                  src={pv.cover}
                                  alt={pv.name}
                                  className="w-full h-full object-center group-hover:scale-[1.03] transition-transform duration-200 opacity-85"
                                />
                                <div className="absolute inset-0 bg-gradient-to-t from-black/55 to-transparent" />
                                <span className="absolute bottom-1.5 right-2 text-[10px] font-medium text-white/90 tabular-nums">
                                  {pv.count}
                                </span>
                              </div>
                              <p className="text-[11px] font-medium truncate">{pv.name}</p>
                            </button>
                          ))}
                        </div>
                      ) : (
                        <p className="px-3.5 text-[11px] text-[var(--yt-muted)]">
                          No collections yet. Tap + New to group saved titles.
                        </p>
                      )}
                    </div>

                    <div className="px-3.5 space-y-3">
                      <div className="flex items-center justify-between gap-2">
                        <h3 className="text-[13px] font-semibold tracking-tight">Saved library</h3>
                        {library.length > 1 && (
                          <div className="flex items-center gap-0.5 p-0.5 rounded-md bg-[var(--yt-surface)] text-[10px] font-medium">
                            {(
                              [
                                { id: 'recent', label: 'Recent' },
                                { id: 'title', label: 'A–Z' },
                                { id: 'year', label: 'Year' },
                              ] as const
                            ).map((opt) => (
                              <button
                                key={opt.id}
                                onClick={() => setLayoutPrefs((p) => ({ ...p, librarySort: opt.id }))}
                                className={`px-1.5 py-0.5 rounded transition-colors ${
                                  (layoutPrefs.librarySort || 'recent') === opt.id
                                    ? 'bg-[var(--yt-bg)] text-[var(--yt-text)] shadow-sm'
                                    : 'text-[var(--yt-muted)]'
                                }`}
                              >
                                {opt.label}
                              </button>
                            ))}
                          </div>
                        )}
                      </div>

                      {library.length === 0 ? (
                        <div className="py-8 text-center space-y-1.5">
                          <Bookmark className="h-5 w-5 mx-auto text-neutral-400" />
                          <p className="text-xs font-medium">Your library is empty</p>
                          <p className="text-[11px] text-[var(--yt-muted)]">
                            Tap the bookmark icon on any title to keep it here.
                          </p>
                        </div>
                      ) : (
                        <div className="grid grid-cols-3 gap-2.5">
                          {sortedLibrary.map((item) => (
                            <button
                              key={`${item.type}:${item.id}`}
                              onClick={() =>
                                openDetails({
                                  id: item.id,
                                  type: item.type,
                                  name: item.name,
                                  poster: item.poster,
                                  year: item.year,
                                  imdbRating: item.imdbRating,
                                })
                              }
                              className="text-left space-y-1 group"
                            >
                              <div className="aspect-[2/3] rounded-lg overflow-hidden bg-[var(--yt-surface)]">
                                <PosterImage
                                  src={item.poster}
                                  alt={item.name}
                                  className="w-full h-full group-hover:scale-[1.03] transition-transform duration-200"
                                />
                              </div>
                              {(layoutPrefs.showPosterTitles ?? true) && (
                                <p className="text-[11px] font-medium truncate">{item.name}</p>
                              )}
                              {(layoutPrefs.showPosterYear ?? true) && (
                                <p className="text-[10px] text-[var(--yt-muted)] truncate tabular-nums">
                                  {item.type === 'series' ? 'Series' : 'Movie'}
                                  {item.year ? ` · ${item.year}` : ''}
                                </p>
                              )}
                            </button>
                          ))}
                        </div>
                      )}

                      <div className="pt-2 border-t border-[var(--yt-border)] flex items-center justify-between text-[11px] text-[var(--yt-muted)]">
                        <span>Watched episodes & movies</span>
                        <span className="tabular-nums font-medium text-[var(--yt-text)]">
                          {Object.values(watchedIds).filter(Boolean).length}
                        </span>
                      </div>
                    </div>
                  </div>
                )
              )}

              {/* SETTINGS TAB — Android-matched Overview + 6 sub-pages */}
              {stremioTab === 'settings' && (
                <div className="p-3.5 pb-6 space-y-2.5">
                  <input
                    ref={importBackupInputRef}
                    type="file"
                    accept="application/json"
                    className="hidden"
                    onChange={handleImportBackupFile}
                  />
                  <input
                    ref={importCollectionsInputRef}
                    type="file"
                    accept="application/json"
                    className="hidden"
                    onChange={handleImportCollectionsFile}
                  />

                  {settingsNotice && (
                    <div className="px-3 py-2 rounded-[10px] border border-[var(--yt-accent)]/35 bg-[var(--yt-accent)]/10 text-[11px] font-semibold text-[var(--yt-accent)]">
                      {settingsNotice}
                    </div>
                  )}

                  {/* ROOT OVERVIEW */}
                  {settingsPage === null && (() => {
                    const catalogRowsOnly = editableHomeRows.filter((r) => !r.isContinue);
                    const visibleCatalogCount = catalogRowsOnly.filter(
                      (r) => !hiddenHomeRows[r.key]
                    ).length;
                    const totalCatalogCount = catalogRowsOnly.length;

                    return (
                      <>
                        {/* Top gradient overview metrics card */}
                        <div
                          className="m3-overview rounded-[14px] border border-[var(--yt-border)] px-2.5 py-3.5 flex items-center"
                          style={{
                            background: isDarkPreview
                              ? 'linear-gradient(90deg, #211216 0%, var(--yt-surface) 100%)'
                              : 'linear-gradient(90deg, #FFF2F4 0%, var(--yt-surface) 100%)',
                          }}
                        >
                          <div className="flex-1 flex flex-col items-center justify-center">
                            <span className="text-[16px] font-bold leading-none tabular-nums">
                              {enabledAddons.length}
                            </span>
                            <span className="text-[11px] text-[var(--yt-muted)] mt-1 leading-none">
                              Addons
                            </span>
                          </div>
                          <div className="w-px h-7 bg-[var(--yt-border)]" />
                          <div className="flex-1 flex flex-col items-center justify-center">
                            <span className="text-[16px] font-bold leading-none tabular-nums">
                              {library.length}
                            </span>
                            <span className="text-[11px] text-[var(--yt-muted)] mt-1 leading-none">
                              Saved
                            </span>
                          </div>
                          <div className="w-px h-7 bg-[var(--yt-border)]" />
                          <div className="flex-1 flex flex-col items-center justify-center">
                            <span className="text-[16px] font-bold leading-none tabular-nums">
                              {cacheStats.summary}
                            </span>
                            <span className="text-[11px] text-[var(--yt-muted)] mt-1 leading-none">
                              Cache
                            </span>
                          </div>
                        </div>

                        {/* Group 1: General */}
                        <SettingsSectionHeader title="General" />
                        <SettingsCard className="px-3 py-1">
                          <SettingsNavRow
                            glyph="◐"
                            title="Appearance"
                            subtitle="Theme and poster density"
                            value={`${getThemeDisplayName(layoutPrefs.themeMode)} · ${
                              layoutPrefs.posterSize === 'compact' ? 'Compact' : 'Standard'
                            }`}
                            isDark={isDarkPreview}
                            onClick={() => openSettingsPage('appearance')}
                          />
                          <div className="h-px ml-[47px] bg-[var(--yt-border)]" />
                          <SettingsNavRow
                            glyph="⌂"
                            title="Home & Layout"
                            subtitle="Shelf rows, hero and catalog visibility"
                            value={`${layoutPrefs.shelfRows} ${
                              layoutPrefs.shelfRows === 1 ? 'row' : 'rows'
                            }${
                              totalCatalogCount > 0
                                ? ` · ${visibleCatalogCount}/${totalCatalogCount}`
                                : ''
                            }`}
                            isDark={isDarkPreview}
                            onClick={() => openSettingsPage('home')}
                          />
                          <div className="h-px ml-[47px] bg-[var(--yt-border)]" />
                          <SettingsNavRow
                            glyph="⊞"
                            title="Addons & Sources"
                            subtitle="Install, reorder and test manifest links"
                            value={`${enabledAddons.length} active`}
                            isDark={isDarkPreview}
                            onClick={() => openSettingsPage('addons')}
                          />
                        </SettingsCard>

                        {/* Group 2: Playback */}
                        <SettingsSectionHeader title="Playback" />
                        <SettingsCard className="px-3 py-1">
                          <SettingsNavRow
                            glyph="▶"
                            title="Playback & Player"
                            subtitle="Instant play, stream sorting, seek step and buffering"
                            value={`${layoutPrefs.instantPlayEnabled ? 'Instant · ' : ''}${getStreamSortDisplayName(
                              layoutPrefs.streamSort
                            )} · ${layoutPrefs.doubleTapSeekSec || 10}s`}
                            isDark={isDarkPreview}
                            onClick={() => openSettingsPage('playback')}
                          />
                          <div className="h-px ml-[47px] bg-[var(--yt-border)]" />
                          <SettingsNavRow
                            glyph="CC"
                            title="Audio & Subtitles"
                            subtitle="Languages, text size, color and preview"
                            value={getLanguageLabel(layoutPrefs.subLang)}
                            isDark={isDarkPreview}
                            onClick={() => openSettingsPage('languages')}
                          />
                        </SettingsCard>

                        {/* Group 3: Storage & Info */}
                        <SettingsSectionHeader title="Storage & Info" />
                        <SettingsCard className="px-3 py-1">
                          <SettingsNavRow
                            glyph="⛁"
                            title="Data & Storage"
                            subtitle="Backup, restore, cache cleanup and reset"
                            value={cacheStats.summary}
                            isDark={isDarkPreview}
                            onClick={() => openSettingsPage('data')}
                          />
                        </SettingsCard>

                        <p className="text-center text-[11px] text-[var(--yt-muted)] pt-3 pb-1">
                          TubeStream for YouTube · Target YT 21.35.448
                        </p>
                      </>
                    );
                  })()}

                  {/* SUB-PAGE 1: APPEARANCE */}
                  {settingsPage === 'appearance' && (
                    <>
                      <SettingsSectionHeader title="Theme & Display" />
                      <SettingsCard className="p-3 space-y-2.5">
                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Theme</p>
                          <SettingsSegmentedRow
                            wrap
                            options={[
                              { id: 'auto', label: 'Auto' },
                              { id: 'dark', label: 'Dark' },
                              { id: 'amoled', label: 'AMOLED' },
                              { id: 'light', label: 'Light' },
                              { id: 'material', label: 'Material' },
                            ] as const}
                            value={layoutPrefs.themeMode ?? 'auto'}
                            onChange={(val) =>
                              setLayoutPrefs((p) => ({
                                ...p,
                                themeMode: val,
                                ...(val === 'amoled'
                                  ? { hostTheme: 'amoled' }
                                  : val === 'auto'
                                  ? {}
                                  : { hostTheme: 'youtube' }),
                              }))
                            }
                          />
                          <p className="text-[11px] text-[var(--yt-muted)] leading-snug pt-0.5">
                            {layoutPrefs.themeMode === 'material'
                              ? 'Material 3 cool tonal surfaces with Apple blue accent (follows Dark/Light mode).'
                              : `Auto follows YouTube's active theme (currently detected: ${
                                  isDarkPreview ? 'Dark' : 'Light'
                                }).`}
                          </p>
                        </div>

                        <div className="h-px bg-[var(--yt-border)]" />

                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Poster size</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 'normal', label: 'Standard' },
                              { id: 'compact', label: 'Compact' },
                            ] as const}
                            value={layoutPrefs.posterSize || 'normal'}
                            onChange={(val) => setLayoutPrefs((p) => ({ ...p, posterSize: val }))}
                          />
                          <p className="text-[11px] text-[var(--yt-muted)] leading-snug pt-0.5">
                            Compact fits more posters per shelf on smaller screens.
                          </p>
                        </div>

                        <div className="h-px bg-[var(--yt-border)]" />

                        <div>
                          <SettingsToggleRow
                            title="Show poster titles"
                            subtitle="Display title text under each poster"
                            checked={layoutPrefs.showPosterTitles ?? true}
                            onChange={(v) =>
                              setLayoutPrefs((p) => ({ ...p, showPosterTitles: v }))
                            }
                          />
                          <div className="h-px bg-[var(--yt-border)]" />
                          <SettingsToggleRow
                            title="Show poster year"
                            subtitle="Display release year under each poster"
                            checked={layoutPrefs.showPosterYear ?? true}
                            onChange={(v) =>
                              setLayoutPrefs((p) => ({ ...p, showPosterYear: v }))
                            }
                          />
                        </div>
                      </SettingsCard>
                    </>
                  )}

                  {/* SUB-PAGE 2: HOME & LAYOUT */}
                  {settingsPage === 'home' && (
                    <>
                      <SettingsSectionHeader title="Layout" />
                      <SettingsCard className="p-3 space-y-2.5">
                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Shelf rows per catalog</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 1, label: '1' },
                              { id: 2, label: '2' },
                              { id: 3, label: '3' },
                              { id: 4, label: '4' },
                            ] as const}
                            value={layoutPrefs.shelfRows}
                            onChange={(val) => setLayoutPrefs((p) => ({ ...p, shelfRows: val }))}
                          />
                        </div>

                        <div>
                          <SettingsToggleRow
                            title="Hide watched titles"
                            subtitle="Skip completed items on Home"
                            checked={Boolean(layoutPrefs.hideWatched)}
                            onChange={(v) => setLayoutPrefs((p) => ({ ...p, hideWatched: v }))}
                          />
                          <div className="h-px bg-[var(--yt-border)]" />
                          <SettingsToggleRow
                            title="Auto-rotate hero"
                            subtitle="Cycle featured titles automatically on Home"
                            checked={layoutPrefs.autoRotateHero ?? true}
                            onChange={(v) => setLayoutPrefs((p) => ({ ...p, autoRotateHero: v }))}
                          />
                        </div>

                        <div className="h-px bg-[var(--yt-border)]" />

                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Inside collections</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 'auto', label: 'Auto' },
                              { id: 'tabs', label: 'Tabs' },
                              { id: 'rows', label: 'Rows' },
                            ] as const}
                            value={layoutPrefs.folderView ?? 'auto'}
                            onChange={(val) => setLayoutPrefs((p) => ({ ...p, folderView: val }))}
                          />
                          <p className="text-[11px] text-[var(--yt-muted)] leading-snug pt-0.5">
                            Auto uses the view saved in each collection.
                          </p>
                        </div>

                        <div className="h-px bg-[var(--yt-border)]" />

                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Default library sort</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 'recent', label: 'Recent' },
                              { id: 'title', label: 'A–Z' },
                              { id: 'year', label: 'Year' },
                            ] as const}
                            value={layoutPrefs.librarySort || 'recent'}
                            onChange={(val) => setLayoutPrefs((p) => ({ ...p, librarySort: val }))}
                          />
                        </div>
                      </SettingsCard>

                      <SettingsSectionHeader
                        title={`Rows on Home (${editableHomeRows.length})`}
                        right={
                          editableHomeRows.length > 0 ? (
                            <div className="flex items-center gap-2 text-[11px] font-semibold">
                              <button
                                type="button"
                                onClick={() => setHiddenHomeRows({})}
                                className="text-[var(--yt-accent)] hover:opacity-80"
                              >
                                Show all
                              </button>
                              <button
                                type="button"
                                onClick={() => {
                                  const next: Record<string, boolean> = {};
                                  for (const r of editableHomeRows) next[r.key] = true;
                                  setHiddenHomeRows(next);
                                }}
                                className="text-[var(--yt-muted)] hover:opacity-80"
                              >
                                Hide all
                              </button>
                            </div>
                          ) : undefined
                        }
                      />
                      <p className="text-[11px] text-[var(--yt-muted)] -mt-1.5 px-0.5">
                        Use arrows to move a row, or tap its number to type a new position.
                      </p>

                      <SettingsCard className="px-1.5 py-1">
                        {editableHomeRows.length === 0 ? (
                          <p className="p-2.5 text-[12px] text-[var(--yt-muted)]">
                            No rows yet. Add an addon in Addons &amp; Sources first.
                          </p>
                        ) : (
                          editableHomeRows.map((row, idx) => {
                            const visible = !hiddenHomeRows[row.key];
                            const isEditing = editingRowKey === row.key;
                            return (
                              <div key={row.key}>
                                {idx > 0 && <div className="h-px bg-[var(--yt-border)] mx-2" />}
                                <div className="min-h-[52px] px-1 py-1.5 flex items-center gap-1.5">
                                  <div className="flex flex-col shrink-0">
                                    <button
                                      type="button"
                                      onClick={() => moveHomeRow(idx, idx - 1)}
                                      disabled={idx === 0}
                                      aria-label={`Move ${row.title} up`}
                                      className="h-4.5 w-5 flex items-center justify-center text-[var(--yt-muted)] disabled:opacity-25 hover:text-[var(--yt-text)]"
                                    >
                                      <ChevronUp className="h-3.5 w-3.5" />
                                    </button>
                                    <button
                                      type="button"
                                      onClick={() => moveHomeRow(idx, idx + 1)}
                                      disabled={idx === editableHomeRows.length - 1}
                                      aria-label={`Move ${row.title} down`}
                                      className="h-4.5 w-5 flex items-center justify-center text-[var(--yt-muted)] disabled:opacity-25 hover:text-[var(--yt-text)]"
                                    >
                                      <ChevronDown className="h-3.5 w-3.5" />
                                    </button>
                                  </div>

                                  {isEditing ? (
                                    <form
                                      onSubmit={(e) => {
                                        e.preventDefault();
                                        const parsed = Number.parseInt(rowPosDraft, 10);
                                        if (!Number.isNaN(parsed)) {
                                          moveHomeRow(idx, parsed - 1);
                                        }
                                        setEditingRowKey(null);
                                      }}
                                    >
                                      <input
                                        autoFocus
                                        type="number"
                                        min={1}
                                        max={editableHomeRows.length}
                                        value={rowPosDraft}
                                        onChange={(e) => setRowPosDraft(e.target.value)}
                                        onBlur={() => setEditingRowKey(null)}
                                        className="h-7 w-8 rounded-md border border-[var(--yt-accent)] bg-[var(--yt-bg)] text-center text-[11.5px] font-bold tabular-nums outline-none"
                                      />
                                    </form>
                                  ) : (
                                    <button
                                      type="button"
                                      onClick={() => {
                                        setEditingRowKey(row.key);
                                        setRowPosDraft(String(idx + 1));
                                      }}
                                      title="Tap to type new position"
                                      className="h-7 w-7 rounded-md border border-[var(--yt-border)] bg-[var(--yt-bg)] text-[11.5px] font-bold tabular-nums shrink-0"
                                    >
                                      {idx + 1}
                                    </button>
                                  )}

                                  <div className="min-w-0 flex-1 pl-1">
                                    <p className="text-[12px] font-semibold truncate leading-tight">
                                      {row.title}
                                    </p>
                                    <p className="text-[10px] text-[var(--yt-muted)] truncate mt-0.5">
                                      {row.subtitle}
                                    </p>
                                  </div>

                                  <SettingsToggleSwitch
                                    checked={visible}
                                    onChange={(next) =>
                                      setHiddenHomeRows((prev) => ({
                                        ...prev,
                                        [row.key]: !next,
                                      }))
                                    }
                                    label={`Show ${row.title}`}
                                  />

                                  {!row.isContinue && (
                                    <button
                                      type="button"
                                      onClick={() => {
                                        setPendingDeleteRow({
                                          key: row.key,
                                          title: row.title,
                                          isCollection: row.isCollection,
                                          collectionId: row.collectionId,
                                        });
                                        setConfirmAction('delete-row');
                                      }}
                                      aria-label={`Delete ${row.title}`}
                                      className="h-7 w-6 rounded flex items-center justify-center text-[var(--yt-muted)] hover:text-[#FF4E45] shrink-0"
                                    >
                                      <X className="h-3.5 w-3.5" />
                                    </button>
                                  )}
                                </div>
                              </div>
                            );
                          })
                        )}
                      </SettingsCard>

                      <div className="flex gap-2 pt-1.5">
                        <button
                          type="button"
                          onClick={() => importCollectionsInputRef.current?.click()}
                          className="flex-1 h-9 rounded-[10px] bg-[var(--yt-accent)] hover:opacity-90 text-white text-[12px] font-semibold transition-[background-color,opacity]"
                        >
                          + Import collections
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setCatalogRefreshNonce((n) => n + 1);
                            showNotice('Refreshing home shelves…');
                          }}
                          className="flex-1 h-9 rounded-[10px] border border-[var(--yt-border)] bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[12px] font-semibold transition-colors"
                        >
                          ↻ Refresh
                        </button>
                      </div>

                      {(() => {
                        const removedCount = Object.values(removedHomeRows).filter(Boolean).length;
                        const hasCustomOrder = homeRowOrder.length > 0;
                        if (removedCount === 0 && !hasCustomOrder) return null;
                        return (
                          <div className="flex gap-2 pt-1.5">
                            {hasCustomOrder && (
                              <button
                                type="button"
                                onClick={() => {
                                  setHomeRowOrder([]);
                                  showNotice('Home row order reset');
                                }}
                                className="flex-1 h-9 rounded-[10px] border border-[var(--yt-border)] bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[12px] font-semibold transition-colors"
                              >
                                Reset row order
                              </button>
                            )}
                            {removedCount > 0 && (
                              <button
                                type="button"
                                onClick={() => {
                                  setRemovedHomeRows({});
                                  showNotice('Deleted Home rows restored');
                                }}
                                className="flex-1 h-9 rounded-[10px] border border-[var(--yt-border)] bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[12px] font-semibold transition-colors"
                              >
                                Restore deleted ({removedCount})
                              </button>
                            )}
                          </div>
                        );
                      })()}
                    </>
                  )}

                  {/* SUB-PAGE 3: ADDONS & SOURCES */}
                  {settingsPage === 'addons' && (
                    <>
                      <SettingsSectionHeader title="Addons & Sources" />
                      <SettingsCard className="p-3 space-y-2.5">
                        <form
                          onSubmit={(e) => {
                            e.preventDefault();
                            installAddon(manifestInput);
                          }}
                          className="space-y-2"
                        >
                          <input
                            type="url"
                            value={manifestInput}
                            onChange={(e) => setManifestInput(e.target.value)}
                            placeholder="https://.../manifest.json"
                            disabled={installingAddon}
                            className="w-full h-9 px-3 rounded-[10px] border border-[var(--yt-border)] bg-[var(--yt-bg)] text-[12.5px] outline-none focus:border-[var(--yt-accent)] font-mono disabled:opacity-60"
                          />
                          <button
                            type="submit"
                            disabled={installingAddon}
                            className="w-full h-10 rounded-[10px] bg-[var(--yt-accent)] hover:opacity-90 text-white text-[12.5px] font-semibold flex items-center justify-center gap-2 disabled:opacity-70 transition-[background-color,opacity]"
                          >
                            {installingAddon ? (
                              <>
                                <Loader2 className="h-3.5 w-3.5 animate-spin" />
                                Checking manifest...
                              </>
                            ) : (
                              'Install addon'
                            )}
                          </button>
                        </form>

                        {addonInstallError && (
                          <div className="p-2.5 rounded-[10px] border border-[#F87171]/45 bg-[#F87171]/15 text-[#FCA5A5] text-[11px] flex items-start gap-2">
                            <span className="flex-1">{addonInstallError}</span>
                            <button
                              type="button"
                              onClick={() => setAddonInstallError(null)}
                              aria-label="Dismiss error"
                              className="text-[14px] leading-none shrink-0"
                            >
                              ×
                            </button>
                          </div>
                        )}

                        <p className="text-[11px] text-[var(--yt-muted)] leading-snug">
                          Manifest links stay stored privately on your device inside encrypted app storage.
                        </p>
                      </SettingsCard>

                      <SettingsSectionHeader title={`Installed (${addons.length})`} />
                      {addons.length === 0 ? (
                        <SettingsCard className="p-3">
                          <p className="text-[12px] text-[var(--yt-muted)]">No addons installed yet.</p>
                        </SettingsCard>
                      ) : (
                        <div className="space-y-2">
                          {addons.map((addon, idx) => {
                            const isEnabled = addon.enabled !== false;
                            const isCopied = copiedAddonUrl === addon.manifestUrl;
                            const testInfo = addonTestStatus[addon.manifestUrl];
                            const resNames = (addon.manifest.resources ?? [])
                              .map((r) => (typeof r === 'string' ? r : r.name))
                              .slice(0, 4)
                              .join(' · ');
                            return (
                              <SettingsCard
                                key={addon.manifestUrl}
                                className={`p-3 space-y-2 ${isEnabled ? '' : 'opacity-65'}`}
                              >
                                <div className="flex items-start justify-between gap-2.5">
                                  <div className="min-w-0">
                                    <p className="text-[12.5px] font-bold truncate">
                                      {addon.manifest.name}{' '}
                                      {!isEnabled && (
                                        <span className="font-normal text-[var(--yt-muted)]">
                                          (paused)
                                        </span>
                                      )}
                                    </p>
                                    <p className="text-[10.5px] text-[var(--yt-muted)] truncate mt-0.5">
                                      v{addon.manifest.version} · {resNames || 'catalog'}
                                    </p>
                                  </div>
                                  <SettingsToggleSwitch
                                    checked={isEnabled}
                                    onChange={() => toggleAddonEnabled(addon.manifestUrl)}
                                    label={`Enable ${addon.manifest.name}`}
                                  />
                                </div>

                                <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar pt-0.5">
                                  <button
                                    type="button"
                                    onClick={() => moveAddon(idx, -1)}
                                    disabled={idx === 0}
                                    aria-label="Move addon up"
                                    className="h-7 px-2 rounded-md border border-[var(--yt-border)] bg-[var(--yt-bg)] text-[11px] font-semibold disabled:opacity-30 shrink-0"
                                  >
                                    ↑
                                  </button>
                                  <button
                                    type="button"
                                    onClick={() => moveAddon(idx, 1)}
                                    disabled={idx === addons.length - 1}
                                    aria-label="Move addon down"
                                    className="h-7 px-2 rounded-md border border-[var(--yt-border)] bg-[var(--yt-bg)] text-[11px] font-semibold disabled:opacity-30 shrink-0"
                                  >
                                    ↓
                                  </button>
                                  <button
                                    type="button"
                                    onClick={() => handleTestAddon(addon)}
                                    disabled={testInfo?.state === 'testing'}
                                    className="h-7 px-2.5 rounded-md border border-[var(--yt-border)] bg-[var(--yt-bg)] text-[11px] font-semibold inline-flex items-center gap-1 shrink-0"
                                  >
                                    <Activity className="h-3 w-3" />
                                    Test
                                  </button>
                                  <button
                                    type="button"
                                    onClick={() => {
                                      navigator.clipboard?.writeText(addon.manifestUrl).catch(() => {});
                                      setCopiedAddonUrl(addon.manifestUrl);
                                      window.setTimeout(() => {
                                        setCopiedAddonUrl((cur) =>
                                          cur === addon.manifestUrl ? null : cur
                                        );
                                      }, 1600);
                                    }}
                                    className="h-7 px-2.5 rounded-md border border-[var(--yt-border)] bg-[var(--yt-bg)] text-[11px] font-semibold inline-flex items-center gap-1 shrink-0"
                                  >
                                    {isCopied ? (
                                      <>
                                        <Check className="h-3 w-3 text-emerald-400" />
                                        <span className="text-emerald-400">Copied</span>
                                      </>
                                    ) : (
                                      <>
                                        <Copy className="h-3 w-3" />
                                        Copy
                                      </>
                                    )}
                                  </button>
                                  <button
                                    type="button"
                                    onClick={() => removeAddon(addon.manifestUrl)}
                                    className="h-7 px-2.5 rounded-md border border-[#FF4E45]/35 bg-[#FF4E45]/10 text-[#FF4E45] text-[11px] font-semibold inline-flex items-center gap-1 shrink-0"
                                  >
                                    <Trash2 className="h-3 w-3" />
                                    Remove
                                  </button>
                                </div>

                                {testInfo && (
                                  <p
                                    className={`text-[10.5px] font-medium ${
                                      testInfo.state === 'ok'
                                        ? 'text-emerald-400'
                                        : testInfo.state === 'err'
                                        ? 'text-[#FF4E45]'
                                        : 'text-[var(--yt-muted)]'
                                    }`}
                                  >
                                    {testInfo.message}
                                  </p>
                                )}
                              </SettingsCard>
                            );
                          })}
                        </div>
                      )}
                    </>
                  )}

                  {/* SUB-PAGE 4: PLAYBACK & PLAYER */}
                  {settingsPage === 'playback' && (
                    <>
                      <SettingsSectionHeader
                        title="Streams & Controls"
                        right={
                          <button
                            type="button"
                            onClick={() => setShowPlayerDemo(true)}
                            className="h-7 px-2.5 rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[10.5px] font-semibold inline-flex items-center gap-1 whitespace-nowrap"
                          >
                            <Play className="h-2.5 w-2.5 fill-current" />
                            Preview ExoPlayer
                          </button>
                        }
                      />
                      <SettingsCard className="p-3 space-y-2.5">
                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Stream sorting</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 'quality', label: 'Quality' },
                              { id: 'size', label: 'Smallest' },
                              { id: 'addon', label: 'Addon' },
                            ] as const}
                            value={layoutPrefs.streamSort || 'quality'}
                            onChange={(val) => setLayoutPrefs((p) => ({ ...p, streamSort: val }))}
                          />
                        </div>

                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Double-tap seek step</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 5, label: '5s' },
                              { id: 10, label: '10s' },
                              { id: 15, label: '15s' },
                              { id: 30, label: '30s' },
                            ] as const}
                            value={layoutPrefs.doubleTapSeekSec || 10}
                            onChange={(val) =>
                              setLayoutPrefs((p) => ({ ...p, doubleTapSeekSec: val }))
                            }
                          />
                        </div>

                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Buffer preset</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 0, label: 'Less data' },
                              { id: 1, label: 'Balanced' },
                              { id: 2, label: 'Fewer pauses' },
                            ] as const}
                            value={layoutPrefs.bufferMode ?? 1}
                            onChange={(val) => setLayoutPrefs((p) => ({ ...p, bufferMode: val }))}
                          />
                          <p className="text-[11px] text-[var(--yt-muted)] leading-snug pt-0.5">
                            Less data saves mobile data. Fewer pauses buffers further ahead for smoother playback. Applies to the next video.
                          </p>
                        </div>

                        <div className="h-px bg-[var(--yt-border)]" />

                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">Default aspect ratio</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 0, label: 'Fit' },
                              { id: 1, label: 'Fill' },
                              { id: 2, label: 'Stretch' },
                            ] as const}
                            value={layoutPrefs.aspectMode ?? 0}
                            onChange={(val) => setLayoutPrefs((p) => ({ ...p, aspectMode: val }))}
                          />
                          <p className="text-[11px] text-[var(--yt-muted)] leading-snug pt-0.5">
                            Applies when opening a video. Can also be changed inside the player.
                          </p>
                        </div>
                      </SettingsCard>

                      <SettingsSectionHeader title="Behavior" />
                      <SettingsCard className="px-3 py-1">
                        <SettingsToggleRow
                          title="Auto-play next episode"
                          subtitle="Show countdown banner before episode ends"
                          checked={layoutPrefs.autoplayNext ?? true}
                          onChange={(v) => setLayoutPrefs((p) => ({ ...p, autoplayNext: v }))}
                        />
                        <div className="h-px bg-[var(--yt-border)]" />
                        <SettingsToggleRow
                          title="Remember watch progress"
                          subtitle="Sync Continue Watching resume times"
                          checked={layoutPrefs.rememberProgress ?? true}
                          onChange={(v) => setLayoutPrefs((p) => ({ ...p, rememberProgress: v }))}
                        />
                        <div className="h-px bg-[var(--yt-border)]" />
                        <SettingsToggleRow
                          title="Skip intro & outro button"
                          subtitle="Asks IntroDB or AniSkip for times, sending the title's ID"
                          checked={layoutPrefs.skipIntro ?? true}
                          onChange={(v) => setLayoutPrefs((p) => ({ ...p, skipIntro: v }))}
                        />
                        <div className="h-px bg-[var(--yt-border)]" />
                        <SettingsToggleRow
                          title="Auto-open external player on error"
                          subtitle="Launch VLC / MX / mpv if ExoPlayer fails"
                          checked={Boolean(layoutPrefs.autoExternalOnError)}
                          onChange={(v) =>
                            setLayoutPrefs((p) => ({ ...p, autoExternalOnError: v }))
                          }
                        />
                        <div className="h-px bg-[var(--yt-border)]" />
                        <SettingsToggleRow
                          title="Wi-Fi only downloads"
                          subtitle="Wait for Wi-Fi before downloading direct streams"
                          checked={layoutPrefs.wifiOnlyDownloads ?? true}
                          onChange={(v) => setLayoutPrefs((p) => ({ ...p, wifiOnlyDownloads: v }))}
                        />
                      </SettingsCard>

                      <SettingsSectionHeader title="Instant Play (Skip Details)" />
                      <SettingsCard className="p-3 space-y-2.5">
                        <SettingsToggleRow
                          title="Tap to play instantly"
                          subtitle="Skip details & source list and launch the first matching stream"
                          checked={Boolean(layoutPrefs.instantPlayEnabled)}
                          onChange={(v) =>
                            setLayoutPrefs((p) => ({ ...p, instantPlayEnabled: v }))
                          }
                        />

                        <div className="h-px bg-[var(--yt-border)]" />

                        <div className="space-y-1.5">
                          <p className="text-[13px] font-bold">When to apply</p>
                          <SettingsSegmentedRow
                            options={[
                              { id: 'continue', label: 'Continue' },
                              { id: 'movies', label: 'Movies + CW' },
                              { id: 'all', label: 'Everything' },
                            ] as const}
                            value={layoutPrefs.instantPlayScope ?? 'continue'}
                            onChange={(val) =>
                              setLayoutPrefs((p) => ({ ...p, instantPlayScope: val }))
                            }
                          />
                        </div>

                        {(() => {
                          const selectedQuals = getApplicableQualitiesList();
                          const curMaxGb = layoutPrefs.instantPlayMaxSizeGb ?? 0;
                          const isPresetSize =
                            curMaxGb === 0 || curMaxGb === 2 || curMaxGb === 5 || curMaxGb === 15;
                          const activeSizeKey = isPresetSize ? String(curMaxGb) : 'custom';
                          const prefAddons = getPreferredAddonsList();
                          const prefLower = new Set(prefAddons.map((a) => a.trim().toLowerCase()));
                          const availableStreamAddons = enabledAddons
                            .filter(
                              (a) =>
                                addonSupportsResource(a.manifest, 'stream', 'movie') ||
                                addonSupportsResource(a.manifest, 'stream', 'series')
                            )
                            .map((a) => a.manifest.name.trim())
                            .filter((name, idx, arr) => name && !prefLower.has(name.toLowerCase()) && arr.indexOf(name) === idx);

                          const applyCustomSize = () => {
                            const parsed = Number.parseFloat(customMaxSizeDraft.trim().replace(',', '.'));
                            if (!Number.isFinite(parsed) || parsed <= 0) {
                              setCustomMaxSizeError('Enter a value greater than 0 GB (e.g. 1.5).');
                              return;
                            }
                            const rounded = Math.round(Math.min(200, parsed) * 100) / 100;
                            setCustomMaxSizeError(null);
                            setLayoutPrefs((p) => ({ ...p, instantPlayMaxSizeGb: rounded }));
                            if (rounded === 2 || rounded === 5 || rounded === 15) {
                              setShowCustomMaxSize(false);
                            }
                          };

                          return (
                            <>
                              <div className="space-y-1.5">
                                <p className="text-[13px] font-bold">Applicable qualities</p>
                                <div className="grid grid-cols-3 gap-1.5">
                                  {INSTANT_PLAY_QUALITY_OPTIONS.map((opt) => {
                                    const active = selectedQuals.includes(opt.id);
                                    return (
                                      <button
                                        key={opt.id}
                                        type="button"
                                        aria-pressed={active}
                                        onClick={() => {
                                          const next = active
                                            ? selectedQuals.filter((k) => k !== opt.id)
                                            : [...selectedQuals, opt.id];
                                          setLayoutPrefs((p) => ({ ...p, instantPlayQualities: next }));
                                        }}
                                        className={`h-8 rounded-[8px] text-[10.5px] font-semibold transition-colors px-1 whitespace-nowrap ${
                                          active
                                            ? 'bg-[var(--yt-accent)] text-white'
                                            : 'bg-[var(--yt-bg)] text-[var(--yt-text)] border border-[var(--yt-border)] hover:bg-[var(--yt-surface-2)]'
                                        }`}
                                      >
                                        {opt.label}
                                      </button>
                                    );
                                  })}
                                </div>
                                <p className="text-[10.5px] text-[var(--yt-muted)]">
                                  {selectedQuals.length === 0
                                    ? 'Tap one or more qualities. All off = any quality.'
                                    : selectedQuals.length === 1
                                    ? 'Tap 2+ qualities to prioritize order (1st wins).'
                                    : 'Quality priority (1st wins):'}
                                </p>
                                {selectedQuals.length >= 2 && (
                                  <div className="space-y-1">
                                    {selectedQuals.map((qKey, idx) => (
                                      <div
                                        key={`${qKey}:${idx}`}
                                        className="flex items-center gap-2 rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-bg)] px-2 py-1.5"
                                      >
                                        <span className="h-5 w-5 rounded-[6px] bg-[var(--yt-accent)] text-white text-[10.5px] font-bold flex items-center justify-center shrink-0 tabular-nums">
                                          {idx + 1}
                                        </span>
                                        <span className="flex-1 min-w-0 truncate text-[11.5px] font-semibold">
                                          {getInstantPlayQualityLabel(qKey)}
                                        </span>
                                        <button
                                          type="button"
                                          disabled={idx === 0}
                                          aria-label={`Move ${qKey} up`}
                                          onClick={() => {
                                            if (idx === 0) return;
                                            const next = [...selectedQuals];
                                            [next[idx - 1], next[idx]] = [next[idx], next[idx - 1]];
                                            setLayoutPrefs((p) => ({ ...p, instantPlayQualities: next }));
                                          }}
                                          className="h-6 w-6 rounded flex items-center justify-center text-[var(--yt-muted)] hover:text-[var(--yt-text)] disabled:opacity-25"
                                        >
                                          <ChevronUp className="h-3.5 w-3.5" />
                                        </button>
                                        <button
                                          type="button"
                                          disabled={idx === selectedQuals.length - 1}
                                          aria-label={`Move ${qKey} down`}
                                          onClick={() => {
                                            if (idx === selectedQuals.length - 1) return;
                                            const next = [...selectedQuals];
                                            [next[idx], next[idx + 1]] = [next[idx + 1], next[idx]];
                                            setLayoutPrefs((p) => ({ ...p, instantPlayQualities: next }));
                                          }}
                                          className="h-6 w-6 rounded flex items-center justify-center text-[var(--yt-muted)] hover:text-[var(--yt-text)] disabled:opacity-25"
                                        >
                                          <ChevronDown className="h-3.5 w-3.5" />
                                        </button>
                                        <button
                                          type="button"
                                          aria-label={`Remove ${qKey}`}
                                          onClick={() => {
                                            const next = selectedQuals.filter((_, i) => i !== idx);
                                            setLayoutPrefs((p) => ({ ...p, instantPlayQualities: next }));
                                          }}
                                          className="h-6 w-6 rounded flex items-center justify-center text-[#FF4E45] hover:bg-[#FF4E45]/10"
                                        >
                                          <X className="h-3.5 w-3.5" />
                                        </button>
                                      </div>
                                    ))}
                                  </div>
                                )}
                              </div>

                              <div className="space-y-1.5">
                                <p className="text-[13px] font-bold">Max file size</p>
                                <div className="flex gap-1">
                                  {(
                                    [
                                      { id: '0', label: 'Any', val: 0 },
                                      { id: '2', label: '≤ 2 GB', val: 2 },
                                      { id: '5', label: '≤ 5 GB', val: 5 },
                                      { id: '15', label: '≤ 15 GB', val: 15 },
                                      { id: 'custom', label: 'Custom', val: -1 },
                                    ] as const
                                  ).map((opt) => {
                                    const active =
                                      opt.id === 'custom'
                                        ? activeSizeKey === 'custom' || showCustomMaxSize
                                        : !showCustomMaxSize && activeSizeKey === opt.id;
                                    return (
                                      <button
                                        key={opt.id}
                                        type="button"
                                        onClick={() => {
                                          if (opt.id === 'custom') {
                                            setShowCustomMaxSize(true);
                                            setCustomMaxSizeError(null);
                                            setCustomMaxSizeDraft(curMaxGb > 0 ? formatMaxSizeGb(curMaxGb) : '');
                                          } else {
                                            setShowCustomMaxSize(false);
                                            setCustomMaxSizeError(null);
                                            setLayoutPrefs((p) => ({ ...p, instantPlayMaxSizeGb: opt.val }));
                                          }
                                        }}
                                        className={`flex-1 h-8 rounded-[8px] text-[10px] font-semibold transition-colors px-0.5 whitespace-nowrap ${
                                          active
                                            ? 'bg-[var(--yt-accent)] text-white'
                                            : 'bg-[var(--yt-bg)] text-[var(--yt-text)] border border-[var(--yt-border)] hover:bg-[var(--yt-surface-2)]'
                                        }`}
                                      >
                                        {opt.label}
                                      </button>
                                    );
                                  })}
                                </div>

                                <p className="text-[10.5px] text-[var(--yt-muted)] leading-snug">
                                  When a size cap is set, streams with unknown size are skipped.
                                </p>

                                {(showCustomMaxSize || !isPresetSize) && (
                                  <div className="space-y-1 pt-0.5">
                                    <div className="flex items-center gap-1.5">
                                      <input
                                        type="number"
                                        inputMode="decimal"
                                        step="0.1"
                                        min="0.1"
                                        max="200"
                                        value={showCustomMaxSize ? customMaxSizeDraft : formatMaxSizeGb(curMaxGb)}
                                        onFocus={() => {
                                          if (!showCustomMaxSize) {
                                            setShowCustomMaxSize(true);
                                            setCustomMaxSizeDraft(curMaxGb > 0 ? formatMaxSizeGb(curMaxGb) : '');
                                          }
                                        }}
                                        onChange={(e) => {
                                          setCustomMaxSizeDraft(e.target.value);
                                          setCustomMaxSizeError(null);
                                        }}
                                        onKeyDown={(e) => {
                                          if (e.key === 'Enter') {
                                            e.preventDefault();
                                            applyCustomSize();
                                          }
                                        }}
                                        placeholder="e.g. 1.5"
                                        className="flex-1 h-8 rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-bg)] px-2.5 text-[11.5px] tabular-nums outline-none focus:border-[var(--yt-accent)]"
                                      />
                                      <span className="text-[11px] font-semibold text-[var(--yt-muted)]">GB</span>
                                      <button
                                        type="button"
                                        onClick={applyCustomSize}
                                        className="h-8 px-2.5 rounded-[8px] bg-[var(--yt-accent)] text-white text-[11px] font-semibold"
                                      >
                                        Set
                                      </button>
                                    </div>
                                    {customMaxSizeError ? (
                                      <p className="text-[10.5px] text-[#FF4E45]">{customMaxSizeError}</p>
                                    ) : (
                                      !isPresetSize && (
                                        <p className="text-[10.5px] font-semibold text-[var(--yt-accent)]">
                                          Custom limit: ≤ {formatMaxSizeGb(curMaxGb)} GB
                                        </p>
                                      )
                                    )}
                                  </div>
                                )}
                              </div>

                              <div className="h-px bg-[var(--yt-border)]" />

                              {(() => {
                                const prefLangs = getPreferredLanguagesList();
                                const availableLangs = INSTANT_PLAY_LANG_OPTIONS.filter(
                                  (opt) => !prefLangs.includes(opt.code)
                                );
                                return (
                                  <div className="space-y-2">
                                    <div className="flex items-center justify-between gap-2">
                                      <div className="min-w-0">
                                        <p className="text-[13px] font-bold leading-tight">Instant Play stream language</p>
                                        <p className="text-[10.5px] text-[var(--yt-muted)] leading-snug mt-0.5">
                                          Prioritized in order; falls back to others
                                        </p>
                                      </div>
                                      <button
                                        type="button"
                                        disabled={availableLangs.length === 0}
                                        onClick={() => setAddingInstantPlayLang((v) => !v)}
                                        className="h-7.5 px-2.5 rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-bg)] hover:bg-[var(--yt-surface-2)] text-[10.5px] font-semibold whitespace-nowrap disabled:opacity-40"
                                      >
                                        {addingInstantPlayLang ? 'Close' : '+ Add lang'}
                                      </button>
                                    </div>

                                    {addingInstantPlayLang && availableLangs.length > 0 && (
                                      <div className="max-h-44 overflow-y-auto rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-bg)] divide-y divide-[var(--yt-border)]">
                                        {availableLangs.map((opt) => (
                                          <button
                                            key={opt.code}
                                            type="button"
                                            onClick={() => {
                                              const next = [...prefLangs, opt.code];
                                              setLayoutPrefs((p) => ({
                                                ...p,
                                                instantPlayLanguages: next,
                                              }));
                                              if (availableLangs.length === 1) {
                                                setAddingInstantPlayLang(false);
                                              }
                                            }}
                                            className="w-full px-2.5 py-2 text-left text-[11.5px] font-medium hover:bg-[var(--yt-surface-2)] flex items-center justify-between"
                                          >
                                            <span className="truncate">{opt.label}</span>
                                            <span className="text-[var(--yt-accent)] text-[12px] font-bold">+</span>
                                          </button>
                                        ))}
                                      </div>
                                    )}

                                    {prefLangs.length === 0 ? (
                                      <p className="text-[10.5px] text-[var(--yt-muted)]">
                                        Any language (no language priority).
                                      </p>
                                    ) : (
                                      <div className="space-y-1.5">
                                        {prefLangs.map((code, idx) => (
                                          <div
                                            key={`${code}:${idx}`}
                                            className="flex items-center gap-2 rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-bg)] px-2 py-1.5"
                                          >
                                            <span className="h-5 w-5 rounded-[6px] bg-[var(--yt-accent)] text-white text-[10.5px] font-bold flex items-center justify-center shrink-0 tabular-nums">
                                              {idx + 1}
                                            </span>
                                            <span className="flex-1 min-w-0 truncate text-[11.5px] font-semibold">
                                              {getInstantPlayLangLabel(code)}
                                            </span>
                                            <button
                                              type="button"
                                              disabled={idx === 0}
                                              aria-label={`Move ${code} up`}
                                              onClick={() => {
                                                if (idx === 0) return;
                                                const next = [...prefLangs];
                                                [next[idx - 1], next[idx]] = [next[idx], next[idx - 1]];
                                                setLayoutPrefs((p) => ({ ...p, instantPlayLanguages: next }));
                                              }}
                                              className="h-6 w-6 rounded flex items-center justify-center text-[var(--yt-muted)] hover:text-[var(--yt-text)] disabled:opacity-25"
                                            >
                                              <ChevronUp className="h-3.5 w-3.5" />
                                            </button>
                                            <button
                                              type="button"
                                              disabled={idx === prefLangs.length - 1}
                                              aria-label={`Move ${code} down`}
                                              onClick={() => {
                                                if (idx === prefLangs.length - 1) return;
                                                const next = [...prefLangs];
                                                [next[idx], next[idx + 1]] = [next[idx + 1], next[idx]];
                                                setLayoutPrefs((p) => ({ ...p, instantPlayLanguages: next }));
                                              }}
                                              className="h-6 w-6 rounded flex items-center justify-center text-[var(--yt-muted)] hover:text-[var(--yt-text)] disabled:opacity-25"
                                            >
                                              <ChevronDown className="h-3.5 w-3.5" />
                                            </button>
                                            <button
                                              type="button"
                                              aria-label={`Remove ${code}`}
                                              onClick={() => {
                                                const next = prefLangs.filter((_, i) => i !== idx);
                                                setLayoutPrefs((p) => ({ ...p, instantPlayLanguages: next }));
                                              }}
                                              className="h-6 w-6 rounded flex items-center justify-center text-[#FF4E45] hover:bg-[#FF4E45]/10"
                                            >
                                              <X className="h-3.5 w-3.5" />
                                            </button>
                                          </div>
                                        ))}
                                      </div>
                                    )}
                                    <div className={prefLangs.length === 0 ? 'opacity-60' : ''}>
                                      <SettingsToggleRow
                                        title="Require preferred language"
                                        subtitle={
                                          prefLangs.length === 0
                                            ? 'Add at least 1 language above for this rule to take effect'
                                            : 'Open Details if no stream matches a listed language'
                                        }
                                        checked={Boolean(layoutPrefs.instantPlayRequireLang)}
                                        onChange={(v) =>
                                          setLayoutPrefs((p) => ({ ...p, instantPlayRequireLang: v }))
                                        }
                                      />
                                    </div>
                                  </div>
                                );
                              })()}

                              <div className="h-px bg-[var(--yt-border)]" />

                              <div className="space-y-2">
                                <div className="flex items-center justify-between gap-2">
                                  <div className="min-w-0">
                                    <p className="text-[13px] font-bold leading-tight">Preferred addons</p>
                                    <p className="text-[10.5px] text-[var(--yt-muted)] leading-snug mt-0.5">
                                      Prioritized in order; falls back to others
                                    </p>
                                  </div>
                                  <button
                                    type="button"
                                    disabled={availableStreamAddons.length === 0}
                                    onClick={() => setAddingInstantPlayAddon((v) => !v)}
                                    className="h-7.5 px-2.5 rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-bg)] hover:bg-[var(--yt-surface-2)] text-[10.5px] font-semibold whitespace-nowrap disabled:opacity-40"
                                  >
                                    {addingInstantPlayAddon ? 'Close' : '+ Add addon'}
                                  </button>
                                </div>

                                {addingInstantPlayAddon && availableStreamAddons.length > 0 && (
                                  <div className="rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-bg)] divide-y divide-[var(--yt-border)] overflow-hidden">
                                    {availableStreamAddons.map((name) => (
                                      <button
                                        key={name}
                                        type="button"
                                        onClick={() => {
                                          const next = [...prefAddons, name];
                                          setLayoutPrefs((p) => ({
                                            ...p,
                                            instantPlayAddons: next,
                                            instantPlayAddon: next[0] ?? '',
                                          }));
                                          if (availableStreamAddons.length === 1) {
                                            setAddingInstantPlayAddon(false);
                                          }
                                        }}
                                        className="w-full px-2.5 py-2 text-left text-[11.5px] font-medium hover:bg-[var(--yt-surface-2)] flex items-center justify-between"
                                      >
                                        <span className="truncate">{name}</span>
                                        <span className="text-[var(--yt-accent)] text-[12px] font-bold">+</span>
                                      </button>
                                    ))}
                                  </div>
                                )}

                                {prefAddons.length === 0 ? (
                                  <p className="text-[10.5px] text-[var(--yt-muted)]">
                                    Any enabled addon (uses Stream sorting).
                                  </p>
                                ) : (
                                  <div className="space-y-1.5">
                                    {prefAddons.map((name, idx) => (
                                      <div
                                        key={`${name}:${idx}`}
                                        className="flex items-center gap-2 rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-bg)] px-2 py-1.5"
                                      >
                                        <span className="h-5 w-5 rounded-[6px] bg-[var(--yt-accent)] text-white text-[10.5px] font-bold flex items-center justify-center shrink-0 tabular-nums">
                                          {idx + 1}
                                        </span>
                                        <span className="flex-1 min-w-0 truncate text-[11.5px] font-semibold">
                                          {name}
                                        </span>
                                        <button
                                          type="button"
                                          disabled={idx === 0}
                                          aria-label={`Move ${name} up`}
                                          onClick={() => {
                                            if (idx === 0) return;
                                            const next = [...prefAddons];
                                            [next[idx - 1], next[idx]] = [next[idx], next[idx - 1]];
                                            setLayoutPrefs((p) => ({
                                              ...p,
                                              instantPlayAddons: next,
                                              instantPlayAddon: next[0] ?? '',
                                            }));
                                          }}
                                          className="h-6 w-6 rounded flex items-center justify-center text-[var(--yt-muted)] hover:text-[var(--yt-text)] disabled:opacity-25"
                                        >
                                          <ChevronUp className="h-3.5 w-3.5" />
                                        </button>
                                        <button
                                          type="button"
                                          disabled={idx === prefAddons.length - 1}
                                          aria-label={`Move ${name} down`}
                                          onClick={() => {
                                            if (idx === prefAddons.length - 1) return;
                                            const next = [...prefAddons];
                                            [next[idx], next[idx + 1]] = [next[idx + 1], next[idx]];
                                            setLayoutPrefs((p) => ({
                                              ...p,
                                              instantPlayAddons: next,
                                              instantPlayAddon: next[0] ?? '',
                                            }));
                                          }}
                                          className="h-6 w-6 rounded flex items-center justify-center text-[var(--yt-muted)] hover:text-[var(--yt-text)] disabled:opacity-25"
                                        >
                                          <ChevronDown className="h-3.5 w-3.5" />
                                        </button>
                                        <button
                                          type="button"
                                          aria-label={`Remove ${name}`}
                                          onClick={() => {
                                            const next = prefAddons.filter((_, i) => i !== idx);
                                            setLayoutPrefs((p) => ({
                                              ...p,
                                              instantPlayAddons: next,
                                              instantPlayAddon: next[0] ?? '',
                                            }));
                                          }}
                                          className="h-6 w-6 rounded flex items-center justify-center text-[#FF4E45] hover:bg-[#FF4E45]/10"
                                        >
                                          <X className="h-3.5 w-3.5" />
                                        </button>
                                      </div>
                                    ))}
                                  </div>
                                )}
                              </div>

                              <div className="h-px bg-[var(--yt-border)]" />

                              <SettingsToggleRow
                                title="Wi-Fi only"
                                subtitle="On mobile data, open Details so you can pick a stream size"
                                checked={Boolean(layoutPrefs.instantPlayWifiOnly)}
                                onChange={(v) =>
                                  setLayoutPrefs((p) => ({ ...p, instantPlayWifiOnly: v }))
                                }
                              />

                              <p className="text-[10.5px] text-[var(--yt-muted)] leading-snug">
                                Priority order: Preferred addons → Stream language → Quality priority → Stream sorting. If no stream meets your rules, or if Wi-Fi only blocks it, the details page opens automatically.
                              </p>
                            </>
                          );
                        })()}
                      </SettingsCard>
                    </>
                  )}

                  {/* SUB-PAGE 5: AUDIO & SUBTITLES */}
                  {settingsPage === 'languages' && (() => {
                    const sizeIdx = Math.max(0, Math.min(3, layoutPrefs.subSizeIdx ?? 1));
                    const colorIdx = Math.max(0, Math.min(2, layoutPrefs.subColorIdx ?? 0));
                    const boldSub = layoutPrefs.subBold ?? false;
                    const bgSub = layoutPrefs.subBackground ?? true;
                    const fontSizePx = [12, 15, 19, 22][sizeIdx];
                    const fontColor = ['#FFFFFF', '#FFE066', '#66E5FF'][colorIdx];

                    return (
                      <>
                        <SettingsSectionHeader title="Default track languages" />
                        <SettingsCard className="px-3 py-1">
                          <SettingsNavRow
                            glyph="♪"
                            title="Audio language"
                            subtitle="Default audio track"
                            value={getLanguageLabel(layoutPrefs.audioLang)}
                            isDark={isDarkPreview}
                            onClick={() => setLanguagePicker('audio')}
                          />
                          <div className="h-px bg-[var(--yt-border)]" />
                          <SettingsNavRow
                            glyph="CC"
                            title="Subtitle language"
                            subtitle="Default subtitle track"
                            value={getLanguageLabel(layoutPrefs.subLang)}
                            isDark={isDarkPreview}
                            onClick={() => setLanguagePicker('sub')}
                          />
                        </SettingsCard>

                        <SettingsSectionHeader title="Subtitle style & preview" />
                        <SettingsCard className="p-3 space-y-2.5">
                          <div className="rounded-[10px] border border-[var(--yt-border)] bg-[#111318] px-3 py-4 flex items-center justify-center min-h-[68px]">
                            <span
                              className="text-center leading-tight px-2.5 py-1 rounded-[6px]"
                              style={{
                                fontSize: `${fontSizePx}px`,
                                color: fontColor,
                                fontWeight: boldSub ? 700 : 400,
                                backgroundColor: bgSub ? 'rgba(0,0,0,0.75)' : 'transparent',
                              }}
                            >
                              Sample subtitle line
                            </span>
                          </div>

                          <div className="space-y-1.5">
                            <p className="text-[13px] font-bold">Size</p>
                            <SettingsSegmentedRow
                              options={[
                                { id: 0, label: 'Small' },
                                { id: 1, label: 'Normal' },
                                { id: 2, label: 'Large' },
                                { id: 3, label: 'XL' },
                              ] as const}
                              value={sizeIdx as 0 | 1 | 2 | 3}
                              onChange={(val) =>
                                setLayoutPrefs((p) => ({ ...p, subSizeIdx: val }))
                              }
                            />
                          </div>

                          <div className="space-y-1.5">
                            <p className="text-[13px] font-bold">Color</p>
                            <SettingsSegmentedRow
                              options={[
                                { id: 0, label: 'White' },
                                { id: 1, label: 'Yellow' },
                                { id: 2, label: 'Cyan' },
                              ] as const}
                              value={colorIdx as 0 | 1 | 2}
                              onChange={(val) =>
                                setLayoutPrefs((p) => ({ ...p, subColorIdx: val }))
                              }
                            />
                          </div>

                          <div>
                            <SettingsToggleRow
                              title="Bold text"
                              subtitle="Heavier subtitle font"
                              checked={boldSub}
                              onChange={(v) => setLayoutPrefs((p) => ({ ...p, subBold: v }))}
                            />
                            <div className="h-px bg-[var(--yt-border)]" />
                            <SettingsToggleRow
                              title="Background box"
                              subtitle="Dark translucent backdrop behind text"
                              checked={bgSub}
                              onChange={(v) =>
                                setLayoutPrefs((p) => ({ ...p, subBackground: v }))
                              }
                            />
                          </div>
                        </SettingsCard>
                      </>
                    );
                  })()}

                  {/* SUB-PAGE 6: DATA & STORAGE */}
                  {settingsPage === 'data' && (
                    <>
                      <SettingsSectionHeader title="Cache usage" />
                      <SettingsCard className="p-3 space-y-2">
                        <div className="flex items-center justify-between text-[12px]">
                          <span className="font-semibold">Posters cache</span>
                          <span className="text-[var(--yt-muted)] text-[11px] tabular-nums">
                            {cacheStats.posters}
                          </span>
                        </div>
                        <div className="h-px bg-[var(--yt-border)]" />
                        <div className="flex items-center justify-between text-[12px]">
                          <span className="font-semibold">Catalog &amp; metadata cache</span>
                          <span className="text-[var(--yt-muted)] text-[11px] tabular-nums">
                            {cacheStats.catalogs}
                          </span>
                        </div>
                        <button
                          type="button"
                          onClick={() => {
                            try {
                              const keysToRemove: string[] = [];
                              for (let i = 0; i < localStorage.length; i++) {
                                const k = localStorage.key(i) || '';
                                if (k.includes('catalog_cache')) keysToRemove.push(k);
                              }
                              for (const k of keysToRemove) localStorage.removeItem(k);
                            } catch {
                              // Ignore storage restrictions.
                            }
                            setCacheClearedAt(Date.now());
                            setCatalogRefreshNonce((n) => n + 1);
                            showNotice('Image & catalog cache cleared');
                          }}
                          className="w-full h-9.5 rounded-[10px] border border-[var(--yt-border)] bg-[var(--yt-bg)] hover:bg-[var(--yt-surface-2)] text-[12px] font-semibold transition-colors mt-1"
                        >
                          Clear image &amp; catalog cache
                        </button>
                      </SettingsCard>

                      <SettingsSectionHeader title="Backup & Restore" />
                      <SettingsCard className="p-3 space-y-2.5">
                        <div className="flex gap-2">
                          <button
                            type="button"
                            onClick={exportBackupJson}
                            className="flex-1 h-10 rounded-[10px] bg-[var(--yt-accent)] hover:opacity-90 text-white text-[12px] font-semibold transition-[background-color,opacity]"
                          >
                            Export backup
                          </button>
                          <button
                            type="button"
                            onClick={() => importBackupInputRef.current?.click()}
                            className="flex-1 h-10 rounded-[10px] border border-[var(--yt-border)] bg-[var(--yt-bg)] hover:bg-[var(--yt-surface-2)] text-[12px] font-semibold transition-colors"
                          >
                            Import backup
                          </button>
                        </div>
                        <p className="text-[11px] text-[var(--yt-muted)] leading-snug">
                          Saves addons, library, Home row layout, progress &amp; settings (including theme) via Android&apos;s built-in file picker.
                        </p>
                      </SettingsCard>

                      <SettingsSectionHeader title="Cleanup" />
                      <SettingsCard className="px-3 py-1">
                        <SettingsActionRow
                          title="Clear continue watching"
                          subtitle="Removes saved resume timestamps"
                          onClick={() => setConfirmAction('clear-cw')}
                        />
                        <div className="h-px bg-[var(--yt-border)]" />
                        <SettingsActionRow
                          title="Clear watched history"
                          subtitle={`Watched items: ${
                            Object.values(watchedIds).filter(Boolean).length
                          }`}
                          onClick={() => setConfirmAction('clear-watched')}
                        />
                        <div className="h-px bg-[var(--yt-border)]" />
                        <SettingsActionRow
                          title="Reset settings to defaults"
                          subtitle="Keeps addons & saved library intact"
                          danger
                          onClick={() => setConfirmAction('reset-settings')}
                        />
                      </SettingsCard>
                    </>
                  )}

                  {/* Inline Confirmation dialog */}
                  {confirmAction && (
                    <div
                      className="p-3 rounded-[12px] border border-[#FF4E45]/45 bg-[#FF4E45]/10 space-y-2 mt-2"
                    >
                      <p className="text-[11.5px] font-semibold leading-snug">
                        {confirmAction === 'clear-cw'
                          ? 'Clear all continue watching entries?'
                          : confirmAction === 'clear-watched'
                          ? 'Clear your entire watched history?'
                          : confirmAction === 'delete-row'
                          ? `Delete “${pendingDeleteRow?.title ?? 'row'}”?`
                          : 'Reset all layout & playback settings to defaults?'}
                      </p>
                      <div className="flex items-center gap-2">
                        <button
                          type="button"
                          onClick={() => {
                            if (confirmAction === 'clear-cw') {
                              onProgressChange([]);
                              showNotice('Continue watching cleared');
                            } else if (confirmAction === 'clear-watched') {
                              onWatchedChange({});
                              showNotice('Watched history cleared');
                            } else if (confirmAction === 'delete-row' && pendingDeleteRow) {
                              if (pendingDeleteRow.isCollection && pendingDeleteRow.collectionId) {
                                onCollectionsChange(
                                  collections.map((c) =>
                                    c.id === pendingDeleteRow.collectionId
                                      ? { ...c, showOnHome: false }
                                      : c
                                  )
                                );
                              } else {
                                setRemovedHomeRows((prev) => ({
                                  ...prev,
                                  [pendingDeleteRow.key]: true,
                                }));
                              }
                              showNotice(`Removed ${pendingDeleteRow.title}`);
                            } else {
                              setLayoutPrefs(DEFAULT_NUVIO_LAYOUT);
                              setHomeRowOrder([]);
                              setHiddenHomeRows({});
                              setRemovedHomeRows({});
                              showNotice('Settings reset to defaults');
                            }
                            setConfirmAction(null);
                            setPendingDeleteRow(null);
                          }}
                          className="h-7.5 px-3 rounded-[8px] bg-[var(--yt-accent)] text-white text-[11px] font-semibold"
                        >
                          {confirmAction === 'delete-row' ? 'Delete' : 'Confirm'}
                        </button>
                        <button
                          type="button"
                          onClick={() => {
                            setConfirmAction(null);
                            setPendingDeleteRow(null);
                          }}
                          className="h-7.5 px-3 rounded-[8px] border border-[var(--yt-border)] bg-[var(--yt-surface)] text-[11px] font-semibold"
                        >
                          Cancel
                        </button>
                      </div>
                    </div>
                  )}
                </div>
              )}
            </div>
          )}

          {/* DETAILS VIEW */}
          {hostView === 'stremio' && selectedPreview && activeMeta && (
            <div className="p-3.5 space-y-4">
              <div className="flex gap-3.5">
                <div className="w-[102px] aspect-[2/3] rounded-[12px] overflow-hidden bg-[var(--yt-surface)] shrink-0">
                  <PosterImage src={activeMeta.poster} alt={activeMeta.name} className="w-full h-full" />
                </div>
                <div className="min-w-0 flex-1 space-y-1.5 pt-0.5">
                  <h2 className="font-display text-[16px] font-bold leading-snug tracking-[-0.02em]">
                    {activeMeta.name}
                  </h2>
                  <p className="text-[11.5px] text-[var(--yt-muted)] tabular-nums">
                    {[
                      activeMeta.type === 'series' ? 'Series' : 'Movie',
                      extractYear(activeMeta.releaseInfo, activeMeta.year),
                      activeMeta.imdbRating ? `IMDb ${activeMeta.imdbRating}` : '',
                    ]
                      .filter(Boolean)
                      .join(' · ')}
                  </p>
                  {activeMeta.genres && activeMeta.genres.length > 0 && (
                    <p className="text-[11px] text-[var(--yt-muted)]">
                      {activeMeta.genres.slice(0, 3).join(' · ')}
                    </p>
                  )}
                  <div className="flex items-center gap-2 pt-1.5">
                    <button
                      onClick={() => toggleSaved(activeMeta)}
                      className={`m3-pill h-9 px-3 rounded-[8px] text-[11.5px] font-medium flex items-center gap-1.5 transition-[background-color,color,transform] duration-150 active:scale-[0.96] ${
                        isSaved
                          ? 'bg-neutral-900 text-white dark:bg-white dark:text-[#0F0F12]'
                          : 'bg-[var(--yt-surface)] text-[var(--yt-text)] hover:bg-[var(--yt-surface-2)]'
                      }`}
                    >
                      <Bookmark className={`h-3.5 w-3.5 ${isSaved ? 'fill-current' : ''}`} />
                      {isSaved ? 'Saved' : 'Save'}
                    </button>
                    <button
                      onClick={() => {
                        setSheetCollectionName('');
                        setShowCollectionSheet(true);
                      }}
                      aria-label="Add to collection"
                      className="m3-pill h-9 w-9 rounded-[8px] bg-[var(--yt-surface)] text-[var(--yt-text)] flex items-center justify-center hover:bg-[var(--yt-surface-2)] transition-[background-color,transform] duration-150 active:scale-[0.95] shrink-0"
                    >
                      <FolderPlus className="h-3.5 w-3.5" />
                    </button>
                    {activeMeta.type === 'movie' && (
                      <button
                        onClick={() => toggleWatched(activeMeta.id)}
                        className="m3-pill h-9 px-3 rounded-[8px] bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[11.5px] font-medium flex items-center gap-1.5 transition-[background-color,transform] duration-150 active:scale-[0.96]"
                      >
                        <Check
                          className={`h-3.5 w-3.5 ${
                            watchedIds[activeMeta.id] ? 'text-[var(--yt-accent)]' : 'opacity-45'
                          }`}
                        />
                        {watchedIds[activeMeta.id] ? 'Watched' : 'Mark'}
                      </button>
                    )}
                  </div>
                </div>
              </div>

              {metaLoading && (
                <div className="flex items-center gap-2 text-xs text-[var(--yt-muted)]">
                  <Loader2 className="h-3.5 w-3.5 animate-spin text-[var(--yt-accent)]" />
                  <span>Loading full details...</span>
                </div>
              )}

              {metaErrors.length > 0 && (
                <p className="text-[11px] text-[#FF4E45]">{metaErrors[0]}</p>
              )}

              {activeMeta.description && (
                <p className="text-[12.5px] text-[var(--yt-text)]/92 leading-relaxed">
                  {activeMeta.description}
                </p>
              )}

              {activeMeta.cast && activeMeta.cast.length > 0 && (
                <p className="text-[11px] text-[var(--yt-muted)] leading-relaxed">
                  <span className="font-semibold text-[var(--yt-text)]">Cast · </span>
                  {activeMeta.cast.slice(0, 5).join(', ')}
                </p>
              )}

              {activeMeta.type === 'movie' && (
                <button
                  onClick={() => openStreamPicker(activeMeta.id, activeMeta.name)}
                  className="m3-pill w-full h-11 rounded-[10px] bg-[var(--yt-accent)] hover:opacity-90 text-white text-[13px] font-semibold flex items-center justify-center gap-2 transition-[background-color,opacity,transform] duration-150 active:scale-[0.98]"
                >
                  <Play className="h-4 w-4 fill-white" />
                  Find HTTP streams
                </button>
              )}

              {activeMeta.type === 'series' && seasonList.length > 0 && (
                <div className="space-y-2.5 pt-1">
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex gap-1.5 overflow-x-auto no-scrollbar">
                      {seasonList.map((s) => (
                        <button
                          key={s}
                          onClick={() => setSelectedSeason(s)}
                          className={`m3-pill h-8 px-3 rounded-[8px] text-[11px] font-semibold whitespace-nowrap shrink-0 transition-[background-color,color,transform] duration-150 active:scale-[0.96] ${
                            selectedSeason === s
                              ? 'bg-neutral-900 text-white dark:bg-white dark:text-[#0F0F12]'
                              : 'bg-[var(--yt-surface)] text-[var(--yt-muted)] hover:bg-[var(--yt-surface-2)]'
                          }`}
                        >
                          {s === 0 ? 'Specials' : `Season ${s}`}
                        </button>
                      ))}
                    </div>
                    {seasonEpisodes.length > 0 && (
                      <button
                        onClick={() => markSeasonWatched(seasonEpisodes)}
                        className="h-8 px-2.5 rounded-[8px] bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[10.5px] font-medium inline-flex items-center gap-1 shrink-0 whitespace-nowrap transition-[background-color,transform] duration-150 active:scale-[0.96]"
                        title="Toggle all episodes in this season watched"
                      >
                        <CheckCheck className="h-3.5 w-3.5 text-[var(--yt-accent)]" />
                        {seasonEpisodes.every((ep) => watchedIds[ep.id]) ? 'Unmark all' : 'Mark season'}
                      </button>
                    )}
                  </div>
                  <div className="divide-y divide-[var(--yt-border)]">
                    {seasonEpisodes.map((ep) => {
                      const epNum = ep.episode ?? ep.number ?? 0;
                      const epTitle = ep.title || ep.name || `Episode ${epNum}`;
                      const isWatched = Boolean(watchedIds[ep.id]);
                      const prog = progressList.find((p) => p.videoId === ep.id);
                      return (
                        <div key={ep.id} className="min-h-[48px] py-2 flex items-center justify-between gap-2">
                          <button
                            onClick={() =>
                              openStreamPicker(
                                ep.id,
                                `S${selectedSeason}E${epNum} · ${epTitle}`,
                                selectedSeason,
                                epNum
                              )
                            }
                            className="flex-1 min-w-0 py-1 text-left space-y-0.5 active:opacity-75 transition-opacity duration-150"
                          >
                            <p className="text-[12.5px] font-medium truncate">
                              <span className="text-[var(--yt-muted)] tabular-nums mr-1.5">
                                {epNum}.
                              </span>
                              {epTitle}
                            </p>
                            {prog && (
                              <p className="text-[10.5px] text-[var(--yt-accent)] tabular-nums">
                                Resume at {formatTimeSec(prog.positionSec)}
                              </p>
                            )}
                          </button>
                          <button
                            onClick={() => toggleWatched(ep.id)}
                            aria-label="Toggle episode watched"
                            className={`h-8 w-8 rounded-[8px] flex items-center justify-center shrink-0 transition-[background-color,color,transform] duration-150 active:scale-90 ${
                              isWatched
                                ? 'bg-[var(--yt-accent)]/14 text-[var(--yt-accent)]'
                                : 'bg-[var(--yt-surface)] text-[var(--yt-muted)] hover:bg-[var(--yt-surface-2)]'
                            }`}
                          >
                            <Check className="h-3.5 w-3.5" />
                          </button>
                        </div>
                      );
                    })}
                  </div>
                </div>
              )}
            </div>
          )}
        </div>

        {/* Add to Collection Bottom Sheet */}
        {showCollectionSheet && activeMeta && (
          <div className="absolute inset-0 z-40 flex flex-col justify-end bg-black/55">
            <div className="rounded-t-2xl bg-[var(--yt-surface)] text-[var(--yt-text)] border-t border-[var(--yt-border)] p-4 space-y-3 animate-sheet-up">
              <div className="flex items-center justify-between">
                <p className="text-sm font-semibold">Add to collection</p>
                <button
                  onClick={() => setShowCollectionSheet(false)}
                  aria-label="Close collection picker"
                  className="h-8 w-8 rounded-full flex items-center justify-center hover:bg-neutral-100 dark:hover:bg-white/10"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>

              {collections.length > 0 && (
                <div className="space-y-1 max-h-44 overflow-y-auto thin-scrollbar">
                  {collections.map((col) => {
                    const included = col.items.some(
                      (i) => i.id === activeMeta.id && i.type === activeMeta.type
                    );
                    return (
                      <button
                        key={col.id}
                        onClick={() => toggleItemInCollection(col.id, activeMeta)}
                        className="w-full h-10 px-2.5 rounded-lg hover:bg-neutral-100 dark:hover:bg-white/5 flex items-center justify-between gap-2 text-left transition-colors"
                      >
                        <span className="flex items-center gap-2 min-w-0">
                          <Folder className="h-4 w-4 text-neutral-400 shrink-0" />
                          <span className="text-xs font-medium truncate">{col.name}</span>
                        </span>
                        <span className="flex items-center gap-2 shrink-0">
                          <span className="text-[10px] text-neutral-500 tabular-nums">
                            {col.items.length}
                          </span>
                          <span
                            className={`h-4 w-4 rounded flex items-center justify-center border ${
                              included
                                ? 'bg-[var(--yt-accent)] border-[var(--yt-accent)] text-white'
                                : 'border-neutral-300 dark:border-white/20'
                            }`}
                          >
                            {included && <Check className="h-3 w-3" />}
                          </span>
                        </span>
                      </button>
                    );
                  })}
                </div>
              )}

              <form
                onSubmit={(e) => {
                  e.preventDefault();
                  if (createCollection(sheetCollectionName, activeMeta)) {
                    setSheetCollectionName('');
                  }
                }}
                className="flex gap-1.5 pt-1 border-t border-[var(--yt-border)]"
              >
                <input
                  type="text"
                  value={sheetCollectionName}
                  onChange={(e) => setSheetCollectionName(e.target.value)}
                  placeholder="New collection name"
                  maxLength={40}
                  className="flex-1 h-9 px-3 rounded-lg bg-[var(--yt-surface-2)] text-xs outline-none focus:ring-1 focus:ring-[var(--yt-accent)]"
                />
                <button
                  type="submit"
                  disabled={!sheetCollectionName.trim()}
                  className="h-9 px-3 rounded-lg bg-[var(--yt-accent)] text-white text-xs font-medium disabled:opacity-50"
                >
                  Create
                </button>
              </form>
            </div>
          </div>
        )}

        {/* Stream Picker Bottom Sheet */}
        {streamSheetTarget && (
          <div className="absolute inset-0 z-40 flex flex-col justify-end bg-black/58">
            <div className="m3-sheet max-h-[72%] rounded-t-[16px] bg-[var(--yt-surface)] text-[var(--yt-text)] border-t border-[var(--yt-border)] flex flex-col animate-sheet-up">
              <div className="px-4 py-3 border-b border-[var(--yt-border)] flex items-center justify-between gap-2">
                <div className="min-w-0">
                  <p className="text-[13px] font-bold tracking-[-0.01em] truncate">Select HTTP stream</p>
                  <p className="text-[11px] text-[var(--yt-muted)] truncate">
                    {streamSheetTarget.label}
                  </p>
                </div>
                <button
                  onClick={() => setStreamSheetTarget(null)}
                  aria-label="Close streams"
                  className="h-8 w-8 rounded-full flex items-center justify-center hover:bg-[var(--yt-surface-2)] active:scale-95 transition-[background-color,transform] duration-150"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>
              <div className="px-3.5 py-2 overflow-y-auto thin-scrollbar">
                {streamsLoading && (
                  <div className="py-6 flex items-center justify-center gap-2 text-xs text-[var(--yt-muted)]">
                    <Loader2 className="h-4 w-4 animate-spin text-[var(--yt-accent)]" />
                    <span>Querying addons for direct HTTP streams...</span>
                  </div>
                )}

                {!streamsLoading && !hasStreamAddon && (
                  <div className="my-2 p-3 rounded-[10px] bg-[var(--yt-surface-2)] text-xs space-y-1.5">
                    <p className="font-semibold">No stream addon installed yet</p>
                    <p className="text-[11px] text-[var(--yt-muted)] leading-relaxed">
                      Cinemeta provides catalogs and metadata only. Install your own Stremio HTTP or debrid addon manifest URL in the Addons tab to list playable direct links.
                    </p>
                  </div>
                )}

                {!streamsLoading && streamErrors.map((err, i) => (
                  <p key={i} className="py-1 text-[11px] text-[#FF4E45] flex items-start gap-1.5">
                    <AlertCircle className="h-3.5 w-3.5 shrink-0 mt-0.5" />
                    <span>
                      {err.addonName}: {err.message}
                    </span>
                  </p>
                ))}

                {!streamsLoading && hasStreamAddon && streams.length === 0 && (
                  <div className="py-5 text-center space-y-1">
                    <p className="text-xs font-medium">No direct HTTP streams available</p>
                    {(skippedTorrents > 0 || skippedExternal > 0) && (
                      <p className="text-[11px] text-[var(--yt-muted)] tabular-nums">
                        Filtered out{' '}
                        {[
                          skippedTorrents > 0 ? `${skippedTorrents} P2P` : '',
                          skippedExternal > 0 ? `${skippedExternal} external` : '',
                        ]
                          .filter(Boolean)
                          .join(' · ')}
                        .
                      </p>
                    )}
                  </div>
                )}

                {!streamsLoading && (skippedTorrents > 0 || skippedExternal > 0) && streams.length > 0 && (
                  <p className="py-1.5 text-[10.5px] text-[var(--yt-muted)] tabular-nums">
                    Showing direct HTTP/debrid only ·{' '}
                    {[
                      skippedTorrents > 0 ? `${skippedTorrents} P2P` : '',
                      skippedExternal > 0 ? `${skippedExternal} external` : '',
                    ]
                      .filter(Boolean)
                      .join(' · ')}{' '}
                    skipped
                  </p>
                )}

                {!streamsLoading && streamFilterOptions.length > 1 && (
                  <div className="flex gap-1.5 overflow-x-auto no-scrollbar py-2">
                    {streamFilterOptions.map((opt) => (
                      <button
                        key={opt.id}
                        onClick={() => setStreamFilter(opt.id)}
                        className={`m3-pill px-2.5 h-7 rounded-[8px] text-[10.5px] font-semibold whitespace-nowrap shrink-0 transition-[background-color,color,transform] duration-150 active:scale-[0.96] ${
                          streamFilter === opt.id
                            ? 'bg-[var(--yt-accent)] text-white'
                            : 'bg-[var(--yt-surface-2)] text-[var(--yt-text)]'
                        }`}
                      >
                        {opt.label}
                      </button>
                    ))}
                  </div>
                )}

                {streamActionNotice && (
                  <p className="py-1 text-[11px] text-emerald-400">{streamActionNotice}</p>
                )}

                <div className="divide-y divide-[var(--yt-border)]">
                  {sortedStreams.map((st, idx) => {
                    const metaLine = [
                      st.sizeLabel || '',
                      ...(st.tags || []),
                    ]
                      .filter(Boolean)
                      .join(' · ');
                    return (
                      <button
                        key={`${st.addonId}:${idx}`}
                        onClick={() => {
                          if (streamLongPressedRef.current) {
                            streamLongPressedRef.current = false;
                            return;
                          }
                          startPlayback(st);
                        }}
                        onContextMenu={(e) => {
                          e.preventDefault();
                          setStreamActionTarget(st);
                        }}
                        onPointerDown={() => {
                          streamLongPressedRef.current = false;
                          if (streamLongPressRef.current) window.clearTimeout(streamLongPressRef.current);
                          streamLongPressRef.current = window.setTimeout(() => {
                            streamLongPressedRef.current = true;
                            setStreamActionTarget(st);
                          }, 500);
                        }}
                        onPointerUp={() => {
                          if (streamLongPressRef.current) window.clearTimeout(streamLongPressRef.current);
                        }}
                        onPointerCancel={() => {
                          if (streamLongPressRef.current) window.clearTimeout(streamLongPressRef.current);
                        }}
                        onPointerLeave={() => {
                          if (streamLongPressRef.current) window.clearTimeout(streamLongPressRef.current);
                        }}
                        className="w-full py-3 px-1.5 -mx-1.5 rounded-[8px] hover:bg-[var(--yt-surface-2)]/70 active:bg-[var(--yt-surface-2)] text-left space-y-1 transition-[background-color,transform] duration-150 active:scale-[0.99] select-none"
                      >
                        <div className="flex items-baseline justify-between gap-2">
                          <span className="text-[12.5px] font-bold text-[var(--yt-text)] truncate">
                            <span className="text-[var(--yt-accent)] mr-1.5 tabular-nums">{st.quality}</span>
                            {st.addonName}
                          </span>
                          {metaLine && (
                            <span className="text-[10.5px] text-[var(--yt-muted)] tabular-nums whitespace-nowrap shrink-0">
                              {metaLine}
                            </span>
                          )}
                        </div>
                        <p className="text-[11.5px] text-[var(--yt-muted)] line-clamp-2 leading-snug">
                          {st.title}
                        </p>
                      </button>
                    );
                  })}
                </div>
              </div>
            </div>
            {streamActionTarget && (
              <div
                className="absolute inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
                onClick={() => setStreamActionTarget(null)}
              >
                <div
                  className="w-full max-w-[270px] rounded-xl bg-[var(--yt-surface)] border border-[var(--yt-border)] p-3 space-y-2"
                  onClick={(e) => e.stopPropagation()}
                >
                  <p className="text-xs font-semibold truncate">
                    {streamActionTarget.quality} · {streamActionTarget.addonName}
                  </p>
                  <button
                    type="button"
                    onClick={() => {
                      const target = streamActionTarget;
                      const cleanUrl = target.url.split('?')[0].split('#')[0].toLowerCase();
                      setStreamActionTarget(null);
                      if (cleanUrl.endsWith('.m3u8') || cleanUrl.endsWith('.mpd')) {
                        setStreamActionNotice('HLS/DASH playlists (.m3u8/.mpd) cannot be saved as a single file with DownloadManager.');
                      } else {
                        const wifiOnly = layoutPrefs.wifiOnlyDownloads ?? true;
                        const dlId = `dl-${Date.now()}`;
                        setPreviewDownloads((prev) => [
                          {
                            id: dlId,
                            title: streamSheetTarget.label || 'Video',
                            quality: target.quality,
                            addonName: target.addonName,
                            status: wifiOnly ? 'queued' : 'downloading',
                            pct: 12,
                            wifiOnly,
                          },
                          ...prev.slice(0, 14),
                        ]);
                        const a = document.createElement('a');
                        a.href = target.url;
                        a.target = '_blank';
                        a.rel = 'noopener noreferrer';
                        a.download = `${streamSheetTarget.label || 'video'}.mp4`;
                        document.body.appendChild(a);
                        a.click();
                        a.remove();
                        setStreamActionNotice(
                          wifiOnly
                            ? 'Queued (Wi-Fi only) · Track in Library → Downloads.'
                            : 'Downloading · Track in Library → Downloads.'
                        );
                      }
                      window.setTimeout(() => setStreamActionNotice(null), 3500);
                    }}
                    className="w-full h-9 px-3 rounded-lg bg-[var(--yt-accent)] text-white text-xs font-medium inline-flex items-center justify-center gap-1.5"
                  >
                    <Download className="h-3.5 w-3.5" />
                    {(layoutPrefs.wifiOnlyDownloads ?? true)
                      ? 'Download (Wi-Fi only)'
                      : 'Download (Wi-Fi + mobile)'}
                  </button>
                  <button
                    type="button"
                    onClick={() => {
                      navigator.clipboard?.writeText(streamActionTarget.url).catch(() => {});
                      setStreamActionTarget(null);
                      setStreamActionNotice('Copied stream link');
                      window.setTimeout(() => setStreamActionNotice(null), 2200);
                    }}
                    className="w-full h-9 px-3 rounded-lg bg-[var(--yt-surface-2)] text-xs font-medium inline-flex items-center justify-center gap-1.5"
                  >
                    <Copy className="h-3.5 w-3.5" />
                    Copy stream link
                  </button>
                  <button
                    type="button"
                    onClick={() => setStreamActionTarget(null)}
                    className="w-full h-8 rounded-lg text-[11px] text-[var(--yt-muted)] hover:bg-[var(--yt-surface-2)]"
                  >
                    Cancel
                  </button>
                </div>
              </div>
            )}
          </div>
        )}

        {/* Instant Play Resolving Overlay */}
        {instantPlayState && (
          <div className="absolute inset-0 z-50 bg-black/78 flex items-center justify-center p-5">
            <div className="m3-card w-full max-w-[290px] rounded-[16px] bg-[var(--yt-surface)] border border-[var(--yt-border)] p-4 flex flex-col items-center text-center gap-2.5">
              <Loader2 className="h-7 w-7 animate-spin text-[var(--yt-accent)]" />
              <p className="text-[13px] font-bold tracking-[-0.01em] truncate w-full">
                Instant Play · {instantPlayState.item.name}
              </p>
              <p className="text-[11px] text-[var(--yt-muted)]">{instantPlayState.status}</p>
              <div className="flex items-center gap-2 pt-1 w-full">
                <button
                  onClick={() => {
                    const target = instantPlayState.item;
                    cancelInstantPlay();
                    openDetails(target, false, { skipInstantPlay: true });
                  }}
                  className="m3-pill flex-1 h-9 rounded-[8px] bg-[var(--yt-surface-2)] text-[11px] font-semibold hover:bg-white/15 active:scale-[0.97] transition-[background-color,transform] duration-150"
                >
                  Open details
                </button>
                <button
                  onClick={cancelInstantPlay}
                  className="m3-pill flex-1 h-9 rounded-[8px] border border-[var(--yt-border)] text-[11px] font-medium text-[var(--yt-muted)] hover:bg-[var(--yt-surface-2)] active:scale-[0.97] transition-[background-color,transform] duration-150"
                >
                  Cancel
                </button>
              </div>
            </div>
          </div>
        )}

        {/* Active YouTube-Styled Video Player Overlay */}
        {activePlayback && (
          <YouTubePlayerOverlay
            stream={activePlayback.stream}
            title={activePlayback.title}
            subtitleLabel={activePlayback.subtitleLabel}
            videoId={activePlayback.videoId}
            initialPositionSec={activePlayback.initialPos}
            addonSubtitles={addonSubtitles}
            subtitlesLoading={subtitlesLoading}
            hasNextEpisode={Boolean(nextEpisode)}
            nextEpisodeTitle={nextEpisode?.title || nextEpisode?.name}
            reuseHostOverlay={patchConfig.reuseHostOverlay}
            hostPlayerReuse={patchConfig.playerMode === 'native-host-reuse'}
            doubleTapSeekSec={layoutPrefs.doubleTapSeekSec || 10}
            defaultAspectMode={
              layoutPrefs.aspectMode === 1
                ? 'fill'
                : layoutPrefs.aspectMode === 2
                ? 'stretch'
                : 'fit'
            }
            onAspectModeChange={(mode) =>
              setLayoutPrefs((p) => ({
                ...p,
                aspectMode: mode === 'fill' ? 1 : mode === 'stretch' ? 2 : 0,
              }))
            }
            autoplayNext={layoutPrefs.autoplayNext ?? true}
            autoExternalOnError={Boolean(layoutPrefs.autoExternalOnError)}
            availableStreams={sortedStreams}
            episodes={(metaDetail?.videos ?? []).slice(0, 30).map((ep) => {
              const epNum = ep.episode ?? ep.number ?? 0;
              const sNum = ep.season ?? selectedSeason;
              return {
                id: ep.id,
                label: `S${sNum}E${epNum} · ${ep.title || ep.name || `Episode ${epNum}`}`,
              };
            })}
            onSelectStream={(nextStream) => {
              setActivePlayback((curr) => (curr ? { ...curr, stream: nextStream } : curr));
            }}
            onSelectEpisode={(ep) => {
              const found = (metaDetail?.videos ?? []).find((v) => v.id === ep.id);
              if (!found) return;
              const epNum = found.episode ?? found.number ?? 0;
              const sNum = found.season ?? selectedSeason;
              setActivePlayback(null);
              openStreamPicker(found.id, ep.label, sNum, epNum);
            }}
            onProgress={handleSaveProgress}
            onEnded={() => toggleWatched(activePlayback.videoId)}
            onNextEpisode={() => {
              if (!nextEpisode) return;
              const epNum = nextEpisode.episode ?? nextEpisode.number ?? 0;
              const sNum = nextEpisode.season ?? selectedSeason;
              setActivePlayback(null);
              openStreamPicker(
                nextEpisode.id,
                `S${sNum}E${epNum} · ${nextEpisode.title || nextEpisode.name || `Episode ${epNum}`}`,
                sNum,
                epNum
              );
            }}
            onClose={() => setActivePlayback(null)}
          />
        )}

        {/* BOTTOM NAVIGATION BAR (YouTube bar when on YouTube, Nuvio bar inside Nuvio) */}
        {hostView !== 'stremio' ? (
          <div className="h-14 border-t border-[var(--yt-border)] bg-[var(--yt-bg)] px-2 flex items-center justify-around shrink-0">
            <button
              onClick={() => {
                setHostView('youtube-home');
                setSelectedPreview(null);
              }}
              className={`flex flex-col items-center justify-center gap-0.5 min-w-[54px] text-[10px] font-medium ${
                hostView === 'youtube-home'
                  ? 'text-[var(--yt-text)]'
                  : 'text-[var(--yt-muted)]'
              }`}
            >
              <Home className="h-4.5 w-4.5" />
              <span>Home</span>
            </button>

            <button
              onClick={() => {
                setHostView('youtube-home');
                setSelectedPreview(null);
              }}
              className="flex flex-col items-center justify-center gap-0.5 min-w-[54px] text-[10px] font-medium text-[var(--yt-muted)]"
            >
              <Tv className="h-4.5 w-4.5" />
              <span>Subs</span>
            </button>

            <button
              onClick={() => {
                setHostView('youtube-you');
                setSelectedPreview(null);
              }}
              className={`flex flex-col items-center justify-center gap-0.5 min-w-[54px] text-[10px] font-medium ${
                hostView === 'youtube-you'
                  ? 'text-[var(--yt-text)]'
                  : 'text-[var(--yt-muted)]'
              }`}
            >
              <User className="h-4.5 w-4.5" />
              <span>You</span>
            </button>
          </div>
        ) : (
          <nav
            aria-label="TubeStream navigation"
            className={`${
              isMaterial
                ? 'h-16 bg-[var(--yt-surface)] px-2'
                : 'h-12 border-t border-[var(--yt-border)] bg-[var(--yt-bg)] px-1'
            } flex items-center justify-around shrink-0`}
          >
            {(
              [
                { id: 'home', label: 'Home', icon: Home },
                { id: 'search', label: 'Search', icon: Search },
                { id: 'library', label: 'Library', icon: Bookmark },
                { id: 'settings', label: 'Settings', icon: Settings },
              ] as const
            ).map((tab) => {
              const Icon = tab.icon;
              const active = stremioTab === tab.id && !selectedPreview;
              return (
                <button
                  key={tab.id}
                  onClick={() => {
                    if (tab.id === 'search') {
                      openSearchTab();
                      return;
                    }
                    setStremioTab(tab.id);
                    setSettingsPage(null);
                    setConfirmAction(null);
                    setPendingDeleteRow(null);
                    setLanguagePicker(null);
                    setActiveCollectionId(null);
                    setSelectedPreview(null);
                    setStreamSheetTarget(null);
                  }}
                  className={`relative flex flex-col items-center justify-center ${
                    isMaterial ? 'gap-1 min-w-[64px]' : 'gap-0.5 min-w-[54px]'
                  } h-full text-[9.5px] transition-[color,transform] duration-150 active:scale-95 ${
                    active
                      ? isMaterial
                        ? 'text-[var(--yt-text)] font-semibold'
                        : 'text-[var(--yt-accent)] font-semibold'
                      : 'text-[var(--yt-muted)] font-medium hover:text-[var(--yt-text)]'
                  }`}
                >
                  {!isMaterial && (
                    <span
                      aria-hidden="true"
                      className={`absolute top-0 h-[2px] rounded-full bg-[var(--yt-accent)] transition-[width,opacity] duration-150 ${
                        active ? 'w-5 opacity-100' : 'w-0 opacity-0'
                      }`}
                    />
                  )}
                  <span
                    className={
                      isMaterial
                        ? `h-7 w-14 rounded-full flex items-center justify-center transition-[background-color,color] duration-150 ${
                            active
                              ? 'bg-[var(--yt-accent-container)] text-[var(--yt-on-accent-container)]'
                              : 'text-[var(--yt-muted)]'
                          }`
                        : 'flex items-center justify-center'
                    }
                  >
                    <Icon className="h-[17px] w-[17px]" strokeWidth={active ? 2.4 : 1.75} />
                  </span>
                  <span className="leading-none whitespace-nowrap">{tab.label}</span>
                </button>
              );
            })}
          </nav>
        )}
      </div>

      {/* Android 12 Gesture Pill */}
      <div className="h-4 bg-[var(--yt-bg)] flex items-center justify-center shrink-0">
        <div className="h-1 w-24 rounded-full bg-neutral-400/50" />
      </div>

      {/* Language Picker overlay scoped inside the phone preview */}
      {languagePicker && (
        <div
          className="absolute inset-0 z-50 bg-black/55 flex items-center justify-center p-4"
          onClick={() => setLanguagePicker(null)}
        >
          <div
            className="w-full max-w-[290px] max-h-[420px] rounded-[16px] border border-[var(--yt-border)] bg-[var(--yt-surface)] text-[var(--yt-text)] overflow-hidden flex flex-col shadow-2xl"
            onClick={(e) => e.stopPropagation()}
          >
            <div className="px-4 py-3 border-b border-[var(--yt-border)] flex items-center justify-between">
              <h4 className="text-[14px] font-bold">
                {languagePicker === 'sub' ? 'Subtitle language' : 'Audio language'}
              </h4>
              <button
                type="button"
                onClick={() => setLanguagePicker(null)}
                aria-label="Close language picker"
                className="text-[var(--yt-muted)] text-[18px] leading-none"
              >
                ×
              </button>
            </div>
            <div className="overflow-y-auto py-1 thin-scrollbar">
              {(languagePicker === 'sub'
                ? ['', 'off', ...SETTINGS_LANG_CODES]
                : ['', ...SETTINGS_LANG_CODES]
              ).map((code) => {
                const current =
                  languagePicker === 'sub'
                    ? layoutPrefs.subLang ?? ''
                    : layoutPrefs.audioLang ?? '';
                const selected = current === code;
                return (
                  <button
                    key={code || 'default'}
                    type="button"
                    onClick={() => {
                      if (languagePicker === 'sub') {
                        setLayoutPrefs((p) => ({ ...p, subLang: code }));
                      } else {
                        setLayoutPrefs((p) => ({ ...p, audioLang: code }));
                      }
                      setLanguagePicker(null);
                    }}
                    className={`w-full px-4 py-2.5 text-left text-[13px] flex items-center justify-between hover:bg-[var(--yt-surface-2)] ${
                      selected ? 'text-[var(--yt-accent)] font-semibold' : ''
                    }`}
                  >
                    <span>{getLanguageLabel(code)}</span>
                    {selected && <Check className="h-4 w-4 text-[var(--yt-accent)]" />}
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}

      <NuvioPlayerPreviewModal
        open={showPlayerDemo}
        onClose={() => setShowPlayerDemo(false)}
        doubleTapSeekSec={layoutPrefs.doubleTapSeekSec || 10}
      />
    </div>
  );
}
