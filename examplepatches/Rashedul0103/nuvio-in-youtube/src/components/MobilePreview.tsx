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
  getCatalogGenreOptions,
  PUBLIC_SUGGESTED_ADDONS,
  testAddonConnection,
} from '../lib/stremioClient';
import {
  DEFAULT_NUVIO_LAYOUT,
  loadNuvioLayout,
  loadRecentSearches,
  saveNuvioLayout,
  saveRecentSearches,
} from '../lib/storage';
import type {
  CollectionFolder,
  InstalledAddon,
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
  const [confirmAction, setConfirmAction] = useState<null | 'clear-cw' | 'clear-watched' | 'reset-settings'>(null);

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

  const openDetails = async (item: StremioMetaPreview, autoStreams = false) => {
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

  return (
    <div
      data-yt-theme={layoutPrefs.hostTheme || 'youtube'}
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
                className="h-9 w-9 rounded-full flex items-center justify-center hover:bg-[var(--yt-surface)] transition-colors"
              >
                <Search className="h-4.5 w-4.5" />
              </button>
            </div>
          </div>
        ) : (
          <div
            className={`h-12 px-3 flex items-center justify-between gap-2 shrink-0 z-30 ${
              isNuvioFullHero
                ? 'absolute top-7 inset-x-0 bg-gradient-to-b from-black/55 to-transparent text-white'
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
                  } else {
                    setHostView('youtube-home');
                  }
                }}
                aria-label={
                  selectedPreview || (stremioTab === 'library' && activeCollection) || (stremioTab === 'search' && searchSubmitted)
                    ? 'Back'
                    : 'Back to YouTube'
                }
                className={`h-9 w-9 rounded-full flex items-center justify-center transition-colors shrink-0 ${
                  isNuvioFullHero
                    ? 'hover:bg-white/15'
                    : 'hover:bg-neutral-100 dark:hover:bg-white/10'
                }`}
              >
                <ArrowLeft className="h-5 w-5" />
              </button>
              <span className="font-display text-[15px] font-bold tracking-tight truncate">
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
                  : 'Settings'}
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
                  className="h-9 px-3.5 rounded-lg bg-[var(--yt-accent)] hover:bg-[#E0002D] text-white text-xs font-medium inline-flex items-center gap-1.5 transition-colors"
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
              {/* HOME TAB — compact, minimal streaming homepage */}
              {stremioTab === 'home' && (
                <div className="space-y-4">
                  {/* COMPACT HERO */}
                  {activeHero && (
                    <div className="relative h-[304px] w-full overflow-hidden bg-[var(--yt-bg)]">
                      <PosterImage
                        src={activeHero.background || activeHero.poster}
                        alt={activeHero.name}
                        className="w-full h-full object-center transition-transform duration-700"
                      />

                      <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/30 to-black/35" />
                      <div className="absolute bottom-0 inset-x-0 h-5 bg-gradient-to-t from-[var(--yt-bg)] to-transparent pointer-events-none" />

                      <div className="absolute bottom-0 inset-x-0 px-4 pb-3.5 space-y-1.5 z-20 text-white">
                        {activeHero.logo ? (
                          <img
                            src={activeHero.logo}
                            alt={activeHero.name}
                            referrerPolicy="no-referrer"
                            className="max-h-9 max-w-[180px] object-contain object-left"
                          />
                        ) : (
                          <h2 className="font-display text-[22px] font-bold leading-tight tracking-tight truncate">
                            {activeHero.name}
                          </h2>
                        )}

                        <p className="text-[11px] text-white/75 tabular-nums truncate">
                          {[
                            activeHero.type === 'series' ? 'Series' : 'Movie',
                            extractYear(activeHero.releaseInfo, activeHero.year),
                            activeHero.imdbRating ? String(activeHero.imdbRating) : '',
                          ]
                            .filter(Boolean)
                            .join(' · ')}
                        </p>

                        <div className="flex items-center justify-between gap-2 pt-1">
                          <div className="flex items-center gap-2">
                            {addons.length === 0 ? (
                              <button
                                onClick={() => installAddon(PUBLIC_SUGGESTED_ADDONS[0].url)}
                                disabled={installingAddon}
                                className="h-8 px-3.5 rounded-lg bg-white text-[#0F0F0F] hover:bg-white/90 text-[12px] font-semibold inline-flex items-center gap-1.5 transition-opacity disabled:opacity-70 whitespace-nowrap"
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
                                className="h-8 px-4 rounded-lg bg-white text-[#0F0F0F] hover:bg-white/90 text-[12px] font-semibold inline-flex items-center gap-1.5 transition-opacity whitespace-nowrap"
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
                              className={`h-8 w-8 rounded-lg flex items-center justify-center transition-colors shrink-0 ${
                                addons.length > 0 && isHeroSaved
                                  ? 'bg-[var(--yt-accent)] text-white'
                                  : 'bg-white/15 hover:bg-white/25 text-white'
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
                            <div className="flex items-center gap-1">
                              {heroItems.map((slide, idx) => (
                                <button
                                  key={`${slide.type}:${slide.id}`}
                                  onClick={() => setHeroIndex(idx)}
                                  aria-label={`Slide ${idx + 1}`}
                                  className={`h-1 rounded-full transition-all ${
                                    idx === heroIndex ? 'w-3.5 bg-white' : 'w-1 bg-white/35'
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
                    <div className="space-y-4">
                      <div className="space-y-2">
                        <h3 className="px-3.5 text-[13px] font-semibold tracking-tight">
                          Trending today
                        </h3>
                        <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                          {PREVIEW_SHOWCASE_ITEMS.map((item) => (
                            <button
                              key={`tr-${item.id}`}
                              onClick={() => installAddon(PUBLIC_SUGGESTED_ADDONS[0].url)}
                              className={`${posterCardWidth} shrink-0 text-left space-y-1 group snap-start`}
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
                          ))}
                        </div>
                      </div>

                      <div className="space-y-2">
                        <h3 className="px-3.5 text-[13px] font-semibold tracking-tight">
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
                              className={`${posterCardWidth} shrink-0 text-left space-y-1 group snap-start`}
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
                        <h3 className="px-3.5 text-[13px] font-semibold tracking-tight truncate">
                          {row.title}
                        </h3>

                        {row.error ? (
                          <div className="mx-3.5 p-2.5 rounded-lg bg-[var(--yt-surface)] text-[11px] text-[#FF4E45] flex items-center justify-between gap-2">
                            <span className="flex items-start gap-2 min-w-0">
                              <AlertCircle className="h-3.5 w-3.5 shrink-0 mt-0.5" />
                              <span className="truncate">{row.error}</span>
                            </span>
                            <button
                              onClick={() => retryCatalogRow(row.key)}
                              className="px-2 py-1 rounded bg-[var(--yt-surface-2)] text-[var(--yt-text)] font-medium shrink-0 hover:bg-white/15"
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
                              </button>
                            ))}
                          </div>
                        ) : (
                          <div className="flex gap-2.5 overflow-x-auto no-scrollbar px-3.5 snap-x snap-mandatory">
                            {visibleItems.map((item) => (
                              <button
                                key={`${item.type}:${item.id}`}
                                onClick={() => openDetails(item)}
                                className={`${posterCardWidth} shrink-0 text-left space-y-1 group snap-start`}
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
                        <h3 className="px-3.5 text-[13px] font-semibold tracking-tight truncate">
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
                              className="w-[98px] shrink-0 text-left space-y-1 group snap-start"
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
                      className="h-9 px-3 rounded-lg bg-[var(--yt-accent)] hover:bg-[#E0002D] text-white text-xs font-medium shrink-0 disabled:opacity-60"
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
                          className="w-full h-9 rounded-lg bg-[var(--yt-accent)] hover:bg-[#E0002D] text-white text-xs font-semibold inline-flex items-center justify-center gap-1.5 disabled:opacity-60"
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
                        <h3 className="px-3.5 text-[13px] font-semibold tracking-tight">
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
                                    className="relative w-[152px] shrink-0 space-y-1 group snap-start"
                                  >
                                    <button
                                      onClick={() =>
                                        openDetails({
                                          id: entry.metaId,
                                          type: entry.type,
                                          name: entry.name,
                                          poster: entry.poster,
                                        })
                                      }
                                      className="w-full text-left space-y-1"
                                    >
                                      <div className="relative aspect-video rounded-lg overflow-hidden bg-neutral-900">
                                        <PosterImage
                                          src={entry.poster}
                                          alt={entry.name}
                                          className="w-full h-full object-center group-hover:scale-[1.03] transition-transform duration-200"
                                        />
                                        <div className="absolute bottom-0 inset-x-0 h-[2px] bg-white/25">
                                          <div className="h-full bg-[var(--yt-accent)]" style={{ width: `${pct}%` }} />
                                        </div>
                                      </div>
                                      <p className="text-[11px] font-medium truncate">{entry.name}</p>
                                    </button>
                                    <button
                                      onClick={() => removeProgressEntry(entry.videoId)}
                                      aria-label={`Remove ${entry.name} from Continue Watching`}
                                      className="absolute top-1 right-1 h-5 w-5 rounded-full bg-black/70 text-white flex items-center justify-center hover:bg-[var(--yt-accent)] transition-colors"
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
                                  className="w-[152px] shrink-0 text-left space-y-1 group snap-start"
                                >
                                  <div className="relative aspect-video rounded-lg overflow-hidden bg-neutral-900">
                                    <PosterImage
                                      src={item.background || item.poster}
                                      alt={item.name}
                                      className="w-full h-full object-center group-hover:scale-[1.03] transition-transform duration-200"
                                    />
                                    <div className="absolute bottom-0 inset-x-0 h-[2px] bg-white/25">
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
                                    className="h-full bg-[var(--yt-accent)] transition-all"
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

              {/* SETTINGS TAB (Appearance, Home layout, Playback & Subtitles, Addons, Data) */}
              {stremioTab === 'settings' && (
                <div className="p-3.5 space-y-4">
                  {/* Appearance */}
                  <div className="space-y-2.5">
                    <h3 className="text-[12.5px] font-semibold tracking-tight">Appearance</h3>
                    <div className="space-y-1.5">
                      <p className="text-[11px] text-[var(--yt-muted)]">
                        YouTube theme (Morphe sync)
                      </p>
                      <div className="grid grid-cols-4 gap-1.5">
                        {(
                          [
                            { id: 'youtube', label: 'YouTube' },
                            { id: 'amoled', label: 'AMOLED' },
                            { id: 'material-you', label: 'Material' },
                            { id: 'catppuccin', label: 'Mocha' },
                          ] as const
                        ).map((preset) => (
                          <button
                            key={preset.id}
                            onClick={() => setLayoutPrefs((p) => ({ ...p, hostTheme: preset.id }))}
                            className={`h-8 rounded-lg text-[11px] font-medium transition-colors ${
                              (layoutPrefs.hostTheme || 'youtube') === preset.id
                                ? 'bg-[var(--yt-accent)] text-white'
                                : 'bg-[var(--yt-surface)] text-[var(--yt-text)]'
                            }`}
                          >
                            {preset.label}
                          </button>
                        ))}
                      </div>
                    </div>

                    <div className="flex items-center justify-between gap-2">
                      <span className="text-xs">Poster size</span>
                      <div className="flex gap-1 p-0.5 rounded-lg bg-[var(--yt-surface)]">
                        {(
                          [
                            { id: 'compact', label: 'Compact' },
                            { id: 'normal', label: 'Normal' },
                          ] as const
                        ).map((opt) => (
                          <button
                            key={opt.id}
                            onClick={() => setLayoutPrefs((p) => ({ ...p, posterSize: opt.id }))}
                            className={`h-6.5 px-2.5 rounded-md text-[11px] font-medium transition-colors ${
                              (layoutPrefs.posterSize || 'normal') === opt.id
                                ? 'bg-[var(--yt-accent)] text-white'
                                : 'text-[var(--yt-muted)]'
                            }`}
                          >
                            {opt.label}
                          </button>
                        ))}
                      </div>
                    </div>

                    <div className="space-y-2 pt-0.5 text-xs">
                      <label className="flex items-center justify-between gap-2 cursor-pointer">
                        <span>Show poster titles</span>
                        <input
                          type="checkbox"
                          checked={layoutPrefs.showPosterTitles ?? true}
                          onChange={(e) =>
                            setLayoutPrefs((p) => ({ ...p, showPosterTitles: e.target.checked }))
                          }
                          className="accent-[var(--yt-accent)] h-4 w-4"
                        />
                      </label>
                      <label className="flex items-center justify-between gap-2 cursor-pointer">
                        <span>Show poster year</span>
                        <input
                          type="checkbox"
                          checked={layoutPrefs.showPosterYear ?? true}
                          onChange={(e) =>
                            setLayoutPrefs((p) => ({ ...p, showPosterYear: e.target.checked }))
                          }
                          className="accent-[var(--yt-accent)] h-4 w-4"
                        />
                      </label>
                    </div>
                  </div>

                  {/* Home & Layout */}
                  <div className="space-y-2.5 pt-3 border-t border-[var(--yt-border)]">
                    <h3 className="text-[12.5px] font-semibold tracking-tight">Home & Layout</h3>
                    <div className="space-y-1.5">
                      <p className="text-[11px] text-[var(--yt-muted)]">Shelf rows per catalog</p>
                      <div className="grid grid-cols-4 gap-1.5">
                        {([1, 2, 3, 4] as const).map((n) => (
                          <button
                            key={n}
                            onClick={() => setLayoutPrefs((p) => ({ ...p, shelfRows: n }))}
                            className={`h-8 rounded-lg text-[11px] font-medium tabular-nums transition-colors ${
                              layoutPrefs.shelfRows === n
                                ? 'bg-[var(--yt-accent)] text-white'
                                : 'bg-[var(--yt-surface)] text-[var(--yt-text)]'
                            }`}
                          >
                            {n} row{n === 1 ? '' : 's'}
                          </button>
                        ))}
                      </div>
                    </div>
                    <div className="space-y-2 pt-0.5 text-xs">
                      <label className="flex items-center justify-between gap-2 cursor-pointer">
                        <span>Auto-rotate hero</span>
                        <input
                          type="checkbox"
                          checked={layoutPrefs.autoRotateHero ?? true}
                          onChange={(e) =>
                            setLayoutPrefs((p) => ({ ...p, autoRotateHero: e.target.checked }))
                          }
                          className="accent-[var(--yt-accent)] h-4 w-4"
                        />
                      </label>
                      <label className="flex items-center justify-between gap-2 cursor-pointer">
                        <span>Hide watched titles</span>
                        <input
                          type="checkbox"
                          checked={Boolean(layoutPrefs.hideWatched)}
                          onChange={(e) =>
                            setLayoutPrefs((p) => ({ ...p, hideWatched: e.target.checked }))
                          }
                          className="accent-[var(--yt-accent)] h-4 w-4"
                        />
                      </label>
                    </div>
                  </div>

                  {/* Playback */}
                  <div className="space-y-2.5 pt-3 border-t border-[var(--yt-border)]">
                    <div className="flex items-center justify-between gap-2">
                      <h3 className="text-[12.5px] font-semibold tracking-tight">Playback</h3>
                      <button
                        onClick={() => setShowPlayerDemo(true)}
                        className="h-7 px-2.5 rounded-lg bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] border border-[var(--yt-border)] text-[10.5px] font-medium inline-flex items-center gap-1 whitespace-nowrap transition-colors"
                      >
                        <Play className="h-3 w-3 fill-current" />
                        Preview ExoPlayer
                      </button>
                    </div>
                    <div className="space-y-1.5">
                      <p className="text-[11px] text-[var(--yt-muted)]">Stream sorting</p>
                      <div className="grid grid-cols-3 gap-1.5">
                        {(
                          [
                            { id: 'quality', label: 'Quality' },
                            { id: 'size', label: 'Smallest' },
                            { id: 'addon', label: 'Addon order' },
                          ] as const
                        ).map((opt) => (
                          <button
                            key={opt.id}
                            onClick={() => setLayoutPrefs((p) => ({ ...p, streamSort: opt.id }))}
                            className={`h-7.5 rounded-lg text-[10.5px] font-medium transition-colors ${
                              (layoutPrefs.streamSort || 'quality') === opt.id
                                ? 'bg-[var(--yt-accent)] text-white'
                                : 'bg-[var(--yt-surface)] text-[var(--yt-text)]'
                            }`}
                          >
                            {opt.label}
                          </button>
                        ))}
                      </div>
                    </div>

                    <div className="space-y-1.5">
                      <p className="text-[11px] text-[var(--yt-muted)]">Double-tap seek</p>
                      <div className="grid grid-cols-4 gap-1.5">
                        {([5, 10, 15, 30] as const).map((sec) => (
                          <button
                            key={sec}
                            onClick={() => setLayoutPrefs((p) => ({ ...p, doubleTapSeekSec: sec }))}
                            className={`h-7 rounded-lg text-[10.5px] font-medium tabular-nums transition-colors ${
                              (layoutPrefs.doubleTapSeekSec || 10) === sec
                                ? 'bg-[var(--yt-accent)] text-white'
                                : 'bg-[var(--yt-surface)] text-[var(--yt-text)]'
                            }`}
                          >
                            {sec}s
                          </button>
                        ))}
                      </div>
                    </div>

                    <div className="space-y-2 text-xs">
                      <label className="flex items-center justify-between gap-2 cursor-pointer">
                        <span>Auto-play next episode</span>
                        <input
                          type="checkbox"
                          checked={layoutPrefs.autoplayNext ?? true}
                          onChange={(e) =>
                            setLayoutPrefs((p) => ({ ...p, autoplayNext: e.target.checked }))
                          }
                          className="accent-[var(--yt-accent)] h-4 w-4"
                        />
                      </label>
                      <label className="flex items-center justify-between gap-2 cursor-pointer">
                        <span>Remember watch progress</span>
                        <input
                          type="checkbox"
                          checked={layoutPrefs.rememberProgress ?? true}
                          onChange={(e) =>
                            setLayoutPrefs((p) => ({ ...p, rememberProgress: e.target.checked }))
                          }
                          className="accent-[var(--yt-accent)] h-4 w-4"
                        />
                      </label>
                      <label className="flex items-center justify-between gap-2 cursor-pointer">
                        <span>Auto-open external player on error</span>
                        <input
                          type="checkbox"
                          checked={Boolean(layoutPrefs.autoExternalOnError)}
                          onChange={(e) =>
                            setLayoutPrefs((p) => ({ ...p, autoExternalOnError: e.target.checked }))
                          }
                          className="accent-[var(--yt-accent)] h-4 w-4"
                        />
                      </label>
                      <label className="flex items-center justify-between gap-2 cursor-pointer">
                        <span>Wi-Fi only downloads</span>
                        <input
                          type="checkbox"
                          checked={layoutPrefs.wifiOnlyDownloads ?? true}
                          onChange={(e) =>
                            setLayoutPrefs((p) => ({ ...p, wifiOnlyDownloads: e.target.checked }))
                          }
                          className="accent-[var(--yt-accent)] h-4 w-4"
                        />
                      </label>
                    </div>
                    <p className="text-[10.5px] text-[var(--yt-muted)]">
                      Subtitles (size & sync), playback speed, screen lock, and swipe controls live inside the player overlay.
                    </p>
                  </div>

                  {/* Addons */}
                  <div className="space-y-2.5 pt-3 border-t border-[var(--yt-border)]">
                    <h3 className="text-[12.5px] font-semibold tracking-tight">Addons & Sources</h3>
                    <form
                      onSubmit={(e) => {
                        e.preventDefault();
                        installAddon(manifestInput);
                      }}
                      className="flex gap-2"
                    >
                      <input
                        type="url"
                        value={manifestInput}
                        onChange={(e) => setManifestInput(e.target.value)}
                        placeholder="https://.../manifest.json"
                        className="flex-1 h-9 px-3 rounded-lg bg-[var(--yt-surface)] text-xs outline-none focus:ring-1 focus:ring-[var(--yt-accent)] font-mono"
                      />
                      <button
                        type="submit"
                        disabled={installingAddon || !manifestInput.trim()}
                        className="h-9 px-3 rounded-lg bg-[var(--yt-accent)] hover:bg-[#E0002D] text-white text-xs font-medium shrink-0 disabled:opacity-50"
                      >
                        {installingAddon ? <Loader2 className="h-3.5 w-3.5 animate-spin" /> : 'Add'}
                      </button>
                    </form>
                    <p className="text-[11px] text-[var(--yt-muted)] leading-relaxed">
                      Manifest links stay saved locally on your device. Cinemeta comes pre-installed once and can be removed anytime.
                    </p>
                    {addonInstallError && (
                      <div className="p-2.5 rounded-lg bg-[var(--yt-accent)]/10 text-[#FF4E45] text-[11px] flex items-start gap-2">
                        <AlertCircle className="h-3.5 w-3.5 shrink-0 mt-0.5" />
                        <span className="flex-1">{addonInstallError}</span>
                        <button
                          type="button"
                          onClick={() => setAddonInstallError(null)}
                          aria-label="Dismiss error"
                          className="text-[#FF4E45] hover:opacity-80 shrink-0"
                        >
                          <X className="h-3.5 w-3.5" />
                        </button>
                      </div>
                    )}
                  </div>

                  {/* Installed List with enable/disable, reorder, and connection test */}
                  <div className="space-y-2">
                    <p className="text-[11px] font-medium text-[var(--yt-muted)]">
                      Installed ({addons.length})
                    </p>
                    {addons.length === 0 && (
                      <p className="text-xs text-[var(--yt-muted)] py-2">
                        No addons installed yet.
                      </p>
                    )}
                    {addons.map((addon, idx) => {
                      const isEnabled = addon.enabled !== false;
                      const isCopied = copiedAddonUrl === addon.manifestUrl;
                      const testInfo = addonTestStatus[addon.manifestUrl];
                      const resNames = (addon.manifest.resources ?? [])
                        .map((r) => (typeof r === 'string' ? r : r.name))
                        .slice(0, 4)
                        .join(' · ');
                      return (
                        <div
                          key={addon.manifestUrl}
                          className={`p-3 rounded-lg border border-[var(--yt-border)] space-y-2 ${
                            isEnabled ? '' : 'opacity-60'
                          }`}
                        >
                          <div className="flex items-start justify-between gap-2">
                            <div className="min-w-0">
                              <p className="text-xs font-semibold truncate">
                                {addon.manifest.name}{' '}
                                <span className="font-normal text-[var(--yt-muted)]">
                                  v{addon.manifest.version}
                                </span>
                              </p>
                              <p className="text-[10px] text-[var(--yt-muted)] truncate">
                                {resNames || 'catalog'}
                                {!isEnabled ? ' · Disabled' : ''}
                              </p>
                            </div>
                            <input
                              type="checkbox"
                              checked={isEnabled}
                              aria-label={`Enable ${addon.manifest.name}`}
                              onChange={() => toggleAddonEnabled(addon.manifestUrl)}
                              className="accent-[var(--yt-accent)] h-4 w-4 shrink-0 mt-0.5 cursor-pointer"
                            />
                          </div>
                          <div className="flex items-center justify-between gap-1 pt-0.5">
                            <div className="flex items-center gap-1">
                              <button
                                onClick={() => moveAddon(idx, -1)}
                                disabled={idx === 0}
                                aria-label="Move addon up"
                                className="h-6.5 w-6.5 rounded bg-[var(--yt-surface)] flex items-center justify-center disabled:opacity-30 hover:bg-[var(--yt-surface-2)]"
                              >
                                <ArrowUp className="h-3 w-3" />
                              </button>
                              <button
                                onClick={() => moveAddon(idx, 1)}
                                disabled={idx === addons.length - 1}
                                aria-label="Move addon down"
                                className="h-6.5 w-6.5 rounded bg-[var(--yt-surface)] flex items-center justify-center disabled:opacity-30 hover:bg-[var(--yt-surface-2)]"
                              >
                                <ArrowDown className="h-3 w-3" />
                              </button>
                              <button
                                onClick={() => handleTestAddon(addon)}
                                disabled={testInfo?.state === 'testing'}
                                className="h-6.5 px-2 rounded bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[10px] font-medium inline-flex items-center gap-1"
                              >
                                <Activity className="h-3 w-3" />
                                Test
                              </button>
                            </div>
                            <div className="flex items-center gap-1">
                              <button
                                type="button"
                                onClick={() => {
                                  navigator.clipboard?.writeText(addon.manifestUrl).catch(() => {});
                                  setCopiedAddonUrl(addon.manifestUrl);
                                  window.setTimeout(() => {
                                    setCopiedAddonUrl((cur) => (cur === addon.manifestUrl ? null : cur));
                                  }, 1600);
                                }}
                                aria-label={`Copy manifest URL for ${addon.manifest.name}`}
                                className="h-6.5 px-2 rounded flex items-center justify-center gap-1 hover:bg-neutral-100 dark:hover:bg-white/10 text-neutral-500 text-[10px] font-medium"
                              >
                                {isCopied ? (
                                  <>
                                    <Check className="h-3 w-3 text-emerald-400" />
                                    <span className="text-emerald-400">Copied</span>
                                  </>
                                ) : (
                                  <>
                                    <Copy className="h-3 w-3" />
                                    <span>Copy</span>
                                  </>
                                )}
                              </button>
                              <button
                                onClick={() => removeAddon(addon.manifestUrl)}
                                aria-label={`Remove ${addon.manifest.name}`}
                                className="h-6.5 w-6.5 rounded flex items-center justify-center hover:bg-[var(--yt-accent)]/15 text-[#FF4E45]"
                              >
                                <Trash2 className="h-3.5 w-3.5" />
                              </button>
                            </div>
                          </div>
                          {testInfo && (
                            <p
                              className={`text-[10px] font-medium ${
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
                        </div>
                      );
                    })}
                  </div>

                  {/* Data & Storage with confirmation guard */}
                  <div className="space-y-2 pt-3 border-t border-[var(--yt-border)]">
                    <h3 className="text-[12.5px] font-semibold tracking-tight">Data & Storage</h3>
                    {settingsNotice && (
                      <p className="text-[11px] font-medium text-[var(--yt-accent)]">
                        {settingsNotice}
                      </p>
                    )}
                    <button
                      onClick={exportBackupJson}
                      className="w-full h-8.5 px-3 rounded-lg bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-xs font-medium flex items-center justify-between transition-colors"
                    >
                      <span>Export backup (JSON)</span>
                      <Download className="h-3.5 w-3.5 text-[var(--yt-muted)]" />
                    </button>
                    <button
                      onClick={() => setConfirmAction('clear-cw')}
                      className="w-full h-8.5 px-3 rounded-lg bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-xs font-medium flex items-center justify-between transition-colors"
                    >
                      <span>Clear continue watching</span>
                      <span className="text-[10.5px] text-[var(--yt-muted)] tabular-nums">
                        {progressList.length}
                      </span>
                    </button>
                    <button
                      onClick={() => setConfirmAction('clear-watched')}
                      className="w-full h-8.5 px-3 rounded-lg bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-xs font-medium flex items-center justify-between transition-colors"
                    >
                      <span>Clear watched history</span>
                      <span className="text-[10.5px] text-[var(--yt-muted)] tabular-nums">
                        {Object.values(watchedIds).filter(Boolean).length}
                      </span>
                    </button>
                    <button
                      onClick={() => setConfirmAction('reset-settings')}
                      className="w-full h-8.5 px-3 rounded-lg bg-[var(--yt-surface)] hover:bg-[var(--yt-accent)]/15 text-xs font-medium text-[#FF4E45] text-left transition-colors"
                    >
                      Reset settings to defaults
                    </button>

                    {confirmAction && (
                      <div className="p-3 rounded-lg border border-[#FF4E45]/40 bg-[#FF4E45]/10 space-y-2">
                        <p className="text-[11px] font-medium">
                          {confirmAction === 'clear-cw'
                            ? 'Clear all continue watching entries?'
                            : confirmAction === 'clear-watched'
                            ? 'Clear your entire watched history?'
                            : 'Reset all layout & playback settings to defaults?'}
                        </p>
                        <div className="flex items-center gap-2">
                          <button
                            onClick={() => {
                              if (confirmAction === 'clear-cw') {
                                onProgressChange([]);
                                showNotice('Continue watching cleared');
                              } else if (confirmAction === 'clear-watched') {
                                onWatchedChange({});
                                showNotice('Watched history cleared');
                              } else {
                                setLayoutPrefs(DEFAULT_NUVIO_LAYOUT);
                                showNotice('Settings reset to defaults');
                              }
                              setConfirmAction(null);
                            }}
                            className="h-7 px-3 rounded-md bg-[#FF0033] text-white text-[11px] font-semibold"
                          >
                            Confirm
                          </button>
                          <button
                            onClick={() => setConfirmAction(null)}
                            className="h-7 px-3 rounded-md bg-[var(--yt-surface)] text-[11px] font-medium"
                          >
                            Cancel
                          </button>
                        </div>
                      </div>
                    )}
                  </div>
                </div>
              )}
            </div>
          )}

          {/* DETAILS VIEW */}
          {hostView === 'stremio' && selectedPreview && activeMeta && (
            <div className="p-3.5 space-y-4">
              <div className="flex gap-3">
                <div className="w-[100px] aspect-[2/3] rounded-xl overflow-hidden shrink-0">
                  <PosterImage src={activeMeta.poster} alt={activeMeta.name} className="w-full h-full" />
                </div>
                <div className="min-w-0 flex-1 space-y-1.5">
                  <h2 className="text-[15px] font-bold leading-snug">{activeMeta.name}</h2>
                  <p className="text-[11px] text-[var(--yt-muted)] tabular-nums">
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
                  <div className="flex items-center gap-2 pt-1">
                    <button
                      onClick={() => toggleSaved(activeMeta)}
                      className={`h-8 px-2.5 rounded-lg text-[11px] font-medium flex items-center gap-1 transition-colors ${
                        isSaved
                          ? 'bg-neutral-900 text-white dark:bg-white dark:text-[#0F0F0F]'
                          : 'bg-[var(--yt-surface)] text-[var(--yt-text)]'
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
                      className="h-8 w-8 rounded-lg bg-[var(--yt-surface)] text-[var(--yt-text)] flex items-center justify-center hover:bg-neutral-200 dark:hover:bg-[#2C2C2C] transition-colors shrink-0"
                    >
                      <FolderPlus className="h-3.5 w-3.5" />
                    </button>
                    {activeMeta.type === 'movie' && (
                      <button
                        onClick={() => toggleWatched(activeMeta.id)}
                        className="h-8 px-2.5 rounded-lg bg-[var(--yt-surface)] text-[11px] font-medium flex items-center gap-1"
                      >
                        <Check
                          className={`h-3.5 w-3.5 ${
                            watchedIds[activeMeta.id] ? 'text-[var(--yt-accent)]' : 'opacity-40'
                          }`}
                        />
                        {watchedIds[activeMeta.id] ? 'Watched' : 'Mark'}
                      </button>
                    )}
                  </div>
                </div>
              </div>

              {metaLoading && (
                <div className="flex items-center gap-2 text-xs text-neutral-500">
                  <Loader2 className="h-3.5 w-3.5 animate-spin" />
                  <span>Loading full details...</span>
                </div>
              )}

              {metaErrors.length > 0 && (
                <p className="text-[11px] text-[#FF4E45]">{metaErrors[0]}</p>
              )}

              {activeMeta.description && (
                <p className="text-xs text-[var(--yt-text)] leading-relaxed">
                  {activeMeta.description}
                </p>
              )}

              {activeMeta.cast && activeMeta.cast.length > 0 && (
                <p className="text-[11px] text-[var(--yt-muted)] leading-relaxed">
                  <span className="font-medium text-[var(--yt-text)]">Cast: </span>
                  {activeMeta.cast.slice(0, 5).join(', ')}
                </p>
              )}

              {activeMeta.type === 'movie' && (
                <button
                  onClick={() => openStreamPicker(activeMeta.id, activeMeta.name)}
                  className="w-full h-10 rounded-xl bg-[var(--yt-accent)] hover:bg-[#E0002D] text-white text-xs font-semibold flex items-center justify-center gap-1.5 transition-colors"
                >
                  <Play className="h-3.5 w-3.5 fill-white" />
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
                          className={`h-7 px-3 rounded-lg text-[11px] font-medium whitespace-nowrap shrink-0 ${
                            selectedSeason === s
                              ? 'bg-neutral-900 text-white dark:bg-white dark:text-[#0F0F0F]'
                              : 'bg-[var(--yt-surface)] text-[var(--yt-muted)]'
                          }`}
                        >
                          {s === 0 ? 'Specials' : `Season ${s}`}
                        </button>
                      ))}
                    </div>
                    {seasonEpisodes.length > 0 && (
                      <button
                        onClick={() => markSeasonWatched(seasonEpisodes)}
                        className="h-7 px-2 rounded-lg bg-[var(--yt-surface)] hover:bg-[var(--yt-surface-2)] text-[10px] font-medium inline-flex items-center gap-1 shrink-0 whitespace-nowrap"
                        title="Toggle all episodes in this season watched"
                      >
                        <CheckCheck className="h-3 w-3 text-[var(--yt-accent)]" />
                        {seasonEpisodes.every((ep) => watchedIds[ep.id]) ? 'Unmark all' : 'Mark season'}
                      </button>
                    )}
                  </div>
                  <div className="divide-y divide-neutral-200 dark:divide-white/10">
                    {seasonEpisodes.map((ep) => {
                      const epNum = ep.episode ?? ep.number ?? 0;
                      const epTitle = ep.title || ep.name || `Episode ${epNum}`;
                      const isWatched = Boolean(watchedIds[ep.id]);
                      const prog = progressList.find((p) => p.videoId === ep.id);
                      return (
                        <div key={ep.id} className="py-2.5 flex items-center justify-between gap-2">
                          <button
                            onClick={() =>
                              openStreamPicker(
                                ep.id,
                                `S${selectedSeason}E${epNum} · ${epTitle}`,
                                selectedSeason,
                                epNum
                              )
                            }
                            className="flex-1 min-w-0 text-left space-y-0.5"
                          >
                            <p className="text-xs font-medium truncate">
                              {epNum}. {epTitle}
                            </p>
                            {prog && (
                              <p className="text-[10px] text-[var(--yt-accent)] tabular-nums">
                                Resume at {formatTimeSec(prog.positionSec)}
                              </p>
                            )}
                          </button>
                          <button
                            onClick={() => toggleWatched(ep.id)}
                            aria-label="Toggle episode watched"
                            className={`h-7 w-7 rounded-md flex items-center justify-center shrink-0 transition-colors ${
                              isWatched
                                ? 'bg-[var(--yt-accent)]/15 text-[var(--yt-accent)]'
                                : 'bg-[var(--yt-surface)] text-neutral-400'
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
          <div className="absolute inset-0 z-40 flex flex-col justify-end bg-black/55">
            <div className="max-h-[72%] rounded-t-2xl bg-[var(--yt-surface)] text-[var(--yt-text)] border-t border-[var(--yt-border)] flex flex-col animate-sheet-up">
              <div className="px-4 py-3 border-b border-[var(--yt-border)] flex items-center justify-between gap-2">
                <div className="min-w-0">
                  <p className="text-xs font-semibold truncate">Select HTTP stream</p>
                  <p className="text-[11px] text-[var(--yt-muted)] truncate">
                    {streamSheetTarget.label}
                  </p>
                </div>
                <button
                  onClick={() => setStreamSheetTarget(null)}
                  aria-label="Close streams"
                  className="h-8 w-8 rounded-full flex items-center justify-center hover:bg-neutral-100 dark:hover:bg-white/10"
                >
                  <X className="h-4 w-4" />
                </button>
              </div>
              <div className="p-3 overflow-y-auto thin-scrollbar space-y-2">
                {streamsLoading && (
                  <div className="py-6 flex items-center justify-center gap-2 text-xs text-neutral-500">
                    <Loader2 className="h-4 w-4 animate-spin" />
                    <span>Querying addons for direct HTTP streams...</span>
                  </div>
                )}

                {!streamsLoading && !hasStreamAddon && (
                  <div className="p-3 rounded-lg bg-[var(--yt-surface-2)] text-xs space-y-1.5">
                    <p className="font-medium">No stream addon installed yet</p>
                    <p className="text-[11px] text-[var(--yt-muted)] leading-relaxed">
                      Cinemeta provides catalogs and metadata only. Install your own Stremio HTTP or debrid addon manifest URL in the Addons tab to list playable direct links.
                    </p>
                  </div>
                )}

                {!streamsLoading && streamErrors.map((err, i) => (
                  <p key={i} className="text-[11px] text-[#FF4E45] flex items-start gap-1.5">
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
                  <p className="text-[10px] text-[var(--yt-muted)] tabular-nums px-1">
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
                  <div className="flex gap-1.5 overflow-x-auto no-scrollbar pb-0.5">
                    {streamFilterOptions.map((opt) => (
                      <button
                        key={opt.id}
                        onClick={() => setStreamFilter(opt.id)}
                        className={`px-2.5 h-6.5 rounded-md text-[10.5px] font-medium whitespace-nowrap shrink-0 transition-colors ${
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
                  <p className="text-[11px] text-emerald-400 px-1">{streamActionNotice}</p>
                )}

                {sortedStreams.map((st, idx) => (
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
                    className="w-full p-3 rounded-lg border border-[var(--yt-border)] hover:bg-[var(--yt-surface-2)] text-left space-y-1.5 transition-colors select-none"
                  >
                    <div className="flex items-center justify-between gap-2 text-[11px]">
                      <div className="flex items-center gap-1.5 min-w-0">
                        <span className="font-semibold text-[var(--yt-accent)]">{st.quality}</span>
                        {st.tags &&
                          st.tags.map((tag) => (
                            <span
                              key={tag}
                              className="px-1.5 py-0.5 rounded bg-white/10 text-[9px] font-semibold tracking-wide text-[var(--yt-text)]"
                            >
                              {tag}
                            </span>
                          ))}
                      </div>
                      <span className="text-[var(--yt-muted)] truncate tabular-nums shrink-0">
                        {st.addonName}
                        {st.sizeLabel ? ` · ${st.sizeLabel}` : ''}
                      </span>
                    </div>
                    <p className="text-xs text-[var(--yt-text)] line-clamp-2 leading-snug">
                      {st.title}
                    </p>
                  </button>
                ))}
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
            className="h-12 border-t border-[var(--yt-border)] bg-[var(--yt-bg)] px-1 flex items-center justify-around shrink-0"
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
                    setActiveCollectionId(null);
                    setSelectedPreview(null);
                    setStreamSheetTarget(null);
                  }}
                  className={`flex flex-col items-center justify-center gap-0.5 min-w-[52px] h-full text-[9.5px] font-medium transition-colors ${
                    active
                      ? 'text-[var(--yt-accent)]'
                      : 'text-[var(--yt-muted)] hover:text-[var(--yt-text)]'
                  }`}
                >
                  <Icon className="h-[17px] w-[17px]" strokeWidth={active ? 2.25 : 1.75} />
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

      <NuvioPlayerPreviewModal
        open={showPlayerDemo}
        onClose={() => setShowPlayerDemo(false)}
        doubleTapSeekSec={layoutPrefs.doubleTapSeekSec || 10}
      />
    </div>
  );
}
