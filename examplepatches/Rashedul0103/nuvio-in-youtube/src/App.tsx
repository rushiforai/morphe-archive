import { useEffect, useState } from 'react';
import { Download, Moon, Play, Puzzle, ShieldCheck, Sun } from 'lucide-react';
import { CompatibilityView } from './components/CompatibilityView';
import { MobilePreview } from './components/MobilePreview';
import { NuvioPlayerPreviewModal } from './components/NuvioPlayerPreviewModal';
import { PatchCodeExplorer } from './components/PatchCodeExplorer';
import { SetupGuideView } from './components/SetupGuideView';
import { downloadMorpheRepoZip, estimateExtensionSize } from './lib/morpheRepoGenerator';
import { fetchAddonManifest } from './lib/stremioClient';
import {
  loadAddons,
  loadCollections,
  loadLibrary,
  loadPatchConfig,
  loadTheme,
  loadWatchedIds,
  loadWatchProgress,
  saveAddons,
  saveCollections,
  saveLibrary,
  savePatchConfig,
  saveTheme,
  saveWatchedIds,
  saveWatchProgress,
} from './lib/storage';
import type {
  CollectionFolder,
  InstalledAddon,
  LibraryEntry,
  PatchConfig,
  TabPlacementStrategy,
  WatchProgressEntry,
} from './types/stremio';

type SectionId = 'preview' | 'code' | 'compatibility' | 'setup';

const NAV_ITEMS: { id: SectionId; label: string }[] = [
  { id: 'preview', label: 'Preview' },
  { id: 'code', label: 'Patch Code' },
  { id: 'compatibility', label: 'Compatibility' },
  { id: 'setup', label: 'Setup Guide' },
];

const PLACEMENT_OPTIONS: {
  id: TabPlacementStrategy;
  label: string;
  risk: string;
  note: string;
}[] = [
  {
    id: 'logo-slot',
    label: 'Top-left logo slot',
    risk: 'Verified integration',
    note: 'Uses the YouTube Activity lifecycle hook and guarded logo-tap interceptor. Alternative menu fingerprints remain unavailable until verified.',
  },
];

export default function App() {
  const [activeSection, setActiveSection] = useState<SectionId>('preview');
  const [theme, setTheme] = useState<'dark' | 'light'>(() => loadTheme());
  const [patchConfig, setPatchConfig] = useState<PatchConfig>(() => loadPatchConfig());
  const [addons, setAddons] = useState<InstalledAddon[]>(() => loadAddons());
  const [library, setLibrary] = useState<LibraryEntry[]>(() => loadLibrary());
  const [collections, setCollections] = useState<CollectionFolder[]>(() => loadCollections());
  const [progressList, setProgressList] = useState<WatchProgressEntry[]>(() => loadWatchProgress());
  const [watchedIds, setWatchedIds] = useState<Record<string, boolean>>(() => loadWatchedIds());
  const [downloading, setDownloading] = useState(false);
  const [showPlayerPreview, setShowPlayerPreview] = useState(false);
  const sizeEstimate = estimateExtensionSize(patchConfig);

  // Sync Tailwind v4 class-based dark mode on <html>
  useEffect(() => {
    const root = document.documentElement;
    if (theme === 'dark') {
      root.classList.add('dark');
    } else {
      root.classList.remove('dark');
    }
    saveTheme(theme);
  }, [theme]);

  useEffect(() => savePatchConfig(patchConfig), [patchConfig]);
  useEffect(() => saveAddons(addons), [addons]);
  useEffect(() => saveLibrary(library), [library]);
  useEffect(() => saveCollections(collections), [collections]);
  useEffect(() => saveWatchProgress(progressList), [progressList]);
  useEffect(() => saveWatchedIds(watchedIds), [watchedIds]);

  // Pre-install Cinemeta once on first visit so new users have catalogs ready out of the box.
  // Removing it afterwards will never re-add it on reload.
  useEffect(() => {
    const SEED_KEY = 'tubestream_defaults_seeded_v1';
    try {
      if (localStorage.getItem(SEED_KEY)) return;
      localStorage.setItem(SEED_KEY, '1');
    } catch {
      return;
    }
    if (loadAddons().length > 0) return;
    let cancelled = false;
    const cinemetaUrl = 'https://v3-cinemeta.strem.io/manifest.json';
    fetchAddonManifest(cinemetaUrl)
      .then((addon) => {
        if (cancelled) return;
        setAddons((prev) => {
          if (prev.length > 0) return prev;
          return [{ ...addon, enabled: true }];
        });
      })
      .catch(() => {
        // Ignore offline/network errors silently; user can still install manually.
      });
    return () => {
      cancelled = true;
    };
  }, []);

  const handleDownloadZip = async () => {
    setDownloading(true);
    try {
      await downloadMorpheRepoZip(patchConfig);
    } finally {
      setDownloading(false);
    }
  };

  return (
    <div className="min-h-screen bg-white text-neutral-900 dark:bg-[#0F0F0F] dark:text-[#F1F1F1] transition-colors">
      {/* Top Bar Contract: 1-line brand — 4 concise text links — 1 primary CTA */}
      <header className="sticky top-0 z-40 bg-white/95 dark:bg-[#0F0F0F]/95 backdrop-blur-md border-b border-neutral-200 dark:border-white/10">
        <div className="max-w-[1360px] mx-auto px-5 md:px-8 h-16 flex items-center justify-between gap-8">
          <a
            href="#preview"
            onClick={(e) => {
              e.preventDefault();
              setActiveSection('preview');
            }}
            className="font-display text-lg font-bold tracking-tight whitespace-nowrap shrink-0"
          >
            TubeStream
          </a>

          <nav className="hidden md:flex items-center gap-7 text-sm font-medium">
            {NAV_ITEMS.map((item) => {
              const active = activeSection === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setActiveSection(item.id)}
                  className={`py-1 whitespace-nowrap shrink-0 transition-colors border-b-2 ${
                    active
                      ? 'border-[#FF0033] text-neutral-900 dark:text-white'
                      : 'border-transparent text-neutral-600 dark:text-neutral-400 hover:text-neutral-900 dark:hover:text-white'
                  }`}
                >
                  {item.label}
                </button>
              );
            })}
          </nav>

          <button
            onClick={handleDownloadZip}
            disabled={downloading}
            className="h-9 px-4 rounded-lg bg-[#FF0033] hover:bg-[#E0002D] text-white text-xs font-semibold inline-flex items-center gap-2 whitespace-nowrap shrink-0 transition-colors disabled:opacity-60"
          >
            <Download className="h-3.5 w-3.5" />
            {downloading ? 'Preparing...' : 'Download Repo'}
          </button>
        </div>
      </header>

      {/* Mobile Section Tabs (below header, only on narrow viewports) */}
      <div className="md:hidden border-b border-neutral-200 dark:border-white/10 bg-white dark:bg-[#0F0F0F] overflow-x-auto no-scrollbar">
        <div className="flex items-center px-4 gap-5">
          {NAV_ITEMS.map((item) => {
            const active = activeSection === item.id;
            return (
              <button
                key={item.id}
                onClick={() => setActiveSection(item.id)}
                className={`py-3 text-xs font-medium whitespace-nowrap shrink-0 border-b-2 ${
                  active
                    ? 'border-[#FF0033] text-neutral-900 dark:text-white'
                    : 'border-transparent text-neutral-500 dark:text-neutral-400'
                }`}
              >
                {item.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Main Content */}
      <main className="max-w-[1360px] mx-auto px-5 md:px-8 py-8 md:py-10">
        {activeSection === 'preview' && (
          <div className="grid grid-cols-1 lg:grid-cols-[1fr_420px] gap-10 lg:gap-12 items-start">
            {/* Left Editorial & Patch Control Column */}
            <div className="space-y-8">
              <div className="space-y-4 max-w-2xl">
                <p className="text-xs font-medium text-neutral-500 dark:text-neutral-400">
                  Morphe Patch Source · YouTube Android · Non-rooted Vivo Android 12
                </p>
                <h1 className="font-display text-[clamp(2rem,3.6vw,3.1rem)] font-bold leading-[1.12] tracking-tight text-balance">
                  Stremio inside YouTube without touching official patches
                </h1>
                <p className="text-[15px] text-neutral-600 dark:text-neutral-400 leading-relaxed max-w-[62ch]">
                  Default placement turns YouTube’s existing top-left logo into a clickable Nuvio launcher with zero visual changes — whether Morphe displays YouTube, Premium, or a custom logo — while leaving Search and bottom-bar patches untouched. Tapping it opens a dedicated home screen modeled on <a href="https://github.com/luqmanfadlli/NuvioMobile-Enhanced" target="_blank" rel="noreferrer" className="underline underline-offset-2 text-neutral-900 dark:text-white hover:text-[#FF0033]">NuvioMobile-Enhanced</a> — hero carousel, pinned collections, Continue Watching, and configurable 1–4 row addon shelves.
                </p>
              </div>

              {/* Workspace Toolbar (Theme + Quick Summary) */}
              <div className="flex flex-wrap items-center gap-3 pb-6 border-b border-neutral-200 dark:border-white/10">
                <button
                  onClick={() => setShowPlayerPreview(true)}
                  className="h-9 px-3.5 rounded-lg bg-neutral-900 dark:bg-white text-white dark:text-neutral-900 hover:opacity-90 text-xs font-semibold inline-flex items-center gap-1.5 transition-opacity whitespace-nowrap shrink-0"
                >
                  <Play className="h-3.5 w-3.5 fill-current" />
                  Preview ExoPlayer
                </button>
                <button
                  onClick={() => setTheme((t) => (t === 'dark' ? 'light' : 'dark'))}
                  className="h-9 px-3.5 rounded-lg border border-neutral-200 dark:border-white/15 hover:bg-neutral-100 dark:hover:bg-white/5 text-xs font-medium inline-flex items-center gap-2 transition-colors whitespace-nowrap shrink-0"
                >
                  {theme === 'dark' ? <Sun className="h-3.5 w-3.5" /> : <Moon className="h-3.5 w-3.5" />}
                  {theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'}
                </button>
                <button
                  onClick={() => setActiveSection('code')}
                  className="h-9 px-3.5 rounded-lg border border-neutral-200 dark:border-white/15 hover:bg-neutral-100 dark:hover:bg-white/5 text-xs font-medium transition-colors whitespace-nowrap shrink-0"
                >
                  Inspect patch source
                </button>
                <button
                  onClick={() => setActiveSection('setup')}
                  className="h-9 px-3.5 rounded-lg border border-neutral-200 dark:border-white/15 hover:bg-neutral-100 dark:hover:bg-white/5 text-xs font-medium transition-colors whitespace-nowrap shrink-0"
                >
                  Morphe Manager steps
                </button>
              </div>

              {/* Placement Strategy Switcher */}
              <section className="space-y-3">
                <div className="space-y-0.5">
                  <h2 className="font-display text-base font-semibold">
                    Where Stremio sits inside YouTube
                  </h2>
                  <p className="text-xs text-neutral-500 dark:text-neutral-400">
                    Changing this updates both the live preview and the generated Morphe bytecode hook.
                  </p>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                  {PLACEMENT_OPTIONS.map((opt) => {
                    const active = patchConfig.placement === opt.id;
                    return (
                      <button
                        key={opt.id}
                        onClick={() => setPatchConfig((prev) => ({ ...prev, placement: opt.id }))}
                        className={`p-4 rounded-xl border text-left space-y-1.5 transition-colors ${
                          active
                            ? 'border-[#FF0033] bg-[#FF0033]/[0.05]'
                            : 'border-neutral-200 dark:border-white/10 hover:bg-neutral-50 dark:hover:bg-white/[0.03]'
                        }`}
                      >
                        <p className="text-xs font-semibold">{opt.label}</p>
                        <p className={`text-[11px] font-medium ${active ? 'text-[#FF0033]' : 'text-neutral-500 dark:text-neutral-400'}`}>
                          {opt.risk}
                        </p>
                        <p className="text-[11px] text-neutral-600 dark:text-neutral-400 leading-snug pt-0.5">
                          {opt.note}
                        </p>
                      </button>
                    );
                  })}
                </div>
              </section>

              {/* Lightweight Host-Reuse Architecture */}
              <section className="space-y-3 pt-1">
                <div className="flex flex-wrap items-baseline justify-between gap-2">
                  <div className="space-y-0.5">
                    <h2 className="font-display text-base font-semibold">
                      Reuse host visuals to stay lightweight
                    </h2>
                    <p className="text-xs text-neutral-500 dark:text-neutral-400">
                      Reuses YouTube-provided icon assets and theme colors where available, plus Android’s built-in <span className="font-mono">org.json</span>. Standalone mode still uses Media3 ExoPlayer; it does not reuse YouTube’s video player.
                    </p>
                  </div>
                  <span className="text-xs font-mono font-semibold text-emerald-600 dark:text-emerald-400 tabular-nums">
                    {sizeEstimate.formattedTotal} delta
                  </span>
                </div>

                <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                  <button
                    onClick={() =>
                      setPatchConfig((prev) => ({
                        ...prev,
                        playerMode: 'v1-standalone',
                      }))
                    }
                    className={`p-4 rounded-xl border text-left space-y-1 transition-colors ${
                      patchConfig.playerMode === 'v1-standalone'
                        ? 'border-[#FF0033] bg-[#FF0033]/[0.05]'
                        : 'border-neutral-200 dark:border-white/10 hover:bg-neutral-50 dark:hover:bg-white/[0.03]'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2">
                      <p className="text-xs font-semibold">Media3 ExoPlayer (Recommended)</p>
                      <span className="text-[11px] font-mono text-emerald-600 dark:text-emerald-400 tabular-nums">~5.0 MB</span>
                    </div>
                    <p className="text-[11px] text-neutral-600 dark:text-neutral-400 leading-snug">
                      Full MKV, HLS, custom HTTP headers, multi-audio, playback speed, and .srt/.vtt subtitle support — plus external player fallback.
                    </p>
                  </button>

                  <button
                    onClick={() =>
                      setPatchConfig((prev) => ({
                        ...prev,
                        playerMode: 'native-host-reuse',
                        reuseHostOverlay: true,
                        useAndroidOrgJson: true,
                      }))
                    }
                    className={`p-4 rounded-xl border text-left space-y-1 transition-colors ${
                      patchConfig.playerMode === 'native-host-reuse'
                        ? 'border-[#FF0033] bg-[#FF0033]/[0.05]'
                        : 'border-neutral-200 dark:border-white/10 hover:bg-neutral-50 dark:hover:bg-white/[0.03]'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2">
                      <p className="text-xs font-semibold">Ultra-light fallback</p>
                      <span className="text-[11px] font-mono text-neutral-500 dark:text-neutral-400 tabular-nums">~36 KB</span>
                    </div>
                    <p className="text-[11px] text-neutral-600 dark:text-neutral-400 leading-snug">
                      Uses Android’s built-in VideoView without Media3. External player handoff is available; codec and track support depends on Android’s platform player.
                    </p>
                  </button>
                </div>
              </section>

              {/* Key Architectural Commitments */}
              <section className="grid grid-cols-1 sm:grid-cols-2 gap-5 pt-2">
                <div className="space-y-1.5">
                  <div className="flex items-center gap-2 text-sm font-semibold">
                    <Puzzle className="h-4 w-4 text-[#FF0033]" />
                    <span>Direct HTTP & debrid only</span>
                  </div>
                  <p className="text-xs text-neutral-600 dark:text-neutral-400 leading-relaxed">
                    Follows the Stremio addon protocol and filters torrent/infoHash entries. SponsorBlock and Return YouTube Dislike bypass integration is not currently wired into this patch.
                  </p>
                </div>

                <div className="space-y-1.5">
                  <div className="flex items-center gap-2 text-sm font-semibold">
                    <ShieldCheck className="h-4 w-4 text-emerald-600 dark:text-emerald-400" />
                    <span>Private keys stay private</span>
                  </div>
                  <p className="text-xs text-neutral-600 dark:text-neutral-400 leading-relaxed">
                    Android patch encrypts manifest URLs using Keystore AES-256-GCM inside private app storage. Every hook runs inside a Throwable guard so a dead addon or broken link never crashes YouTube.
                  </p>
                </div>
              </section>

              {/* Compact Current Preview State Strip */}
              <div className="pt-4 border-t border-neutral-200 dark:border-white/10 flex flex-wrap items-center gap-x-6 gap-y-2 text-xs text-neutral-600 dark:text-neutral-400 tabular-nums">
                <span>
                  Addons installed:{' '}
                  <strong className="text-neutral-900 dark:text-white">{addons.length}</strong>
                </span>
                <span>
                  Saved library:{' '}
                  <strong className="text-neutral-900 dark:text-white">{library.length}</strong>
                </span>
                <span>
                  In progress:{' '}
                  <strong className="text-neutral-900 dark:text-white">{progressList.length}</strong>
                </span>
                <span>
                  Target YouTube:{' '}
                  <strong className="font-mono text-neutral-900 dark:text-white">
                    {patchConfig.youtubeTargetVersion}
                  </strong>
                </span>
                <span>
                  Patch delta:{' '}
                  <strong className="font-mono text-emerald-600 dark:text-emerald-400">
                    {sizeEstimate.formattedTotal}
                  </strong>
                </span>
              </div>
            </div>

            {/* Right Interactive Mobile Preview Column */}
            <div className="lg:sticky lg:top-24">
              <MobilePreview
                addons={addons}
                onAddonsChange={setAddons}
                library={library}
                onLibraryChange={setLibrary}
                collections={collections}
                onCollectionsChange={setCollections}
                progressList={progressList}
                onProgressChange={setProgressList}
                watchedIds={watchedIds}
                onWatchedChange={setWatchedIds}
                patchConfig={patchConfig}
                theme={theme}
              />
            </div>
          </div>
        )}

        {activeSection === 'code' && (
          <PatchCodeExplorer
            config={patchConfig}
            onConfigChange={setPatchConfig}
            onDownloadZip={handleDownloadZip}
            downloading={downloading}
          />
        )}

        {activeSection === 'compatibility' && (
          <CompatibilityView
            config={patchConfig}
            onSelectPlacement={(placement) => setPatchConfig((prev) => ({ ...prev, placement }))}
          />
        )}

        {activeSection === 'setup' && (
          <SetupGuideView
            config={patchConfig}
            onDownloadZip={handleDownloadZip}
            downloading={downloading}
          />
        )}
      </main>
      <NuvioPlayerPreviewModal
        open={showPlayerPreview}
        onClose={() => setShowPlayerPreview(false)}
      />
    </div>
  );
}
