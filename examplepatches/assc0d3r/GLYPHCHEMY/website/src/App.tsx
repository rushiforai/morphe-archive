import { useCallback, useEffect, useRef, useState } from 'react';
import viceBackdrop from './assets/images/hero_vice_glass_keycaps_1796649104399.jpg';
import { ComparisonSection } from './components/ComparisonSection';
import { CompatibilitySection } from './components/CompatibilitySection';
import { Footer } from './components/Footer';
import { Header } from './components/Header';
import { HeroSection } from './components/HeroSection';
import { InstallAndFaqSection } from './components/InstallAndFaqSection';
import { LiveDemoSection } from './components/LiveDemoSection';
import { PatchLibrarySection } from './components/PatchLibrarySection';
import { RoadmapSection } from './components/RoadmapSection';
import { StudioSection } from './components/StudioSection';
import { UpdatesSection } from './components/UpdatesSection';
import { VibePresetsSection } from './components/VibePresetsSection';
import type {
  ManifestDiff,
  PatchEntry,
  PatchManifest,
  SyncState,
  ThemeMode,
} from './types/manifest';
import {
  REFRESH_MS,
  THEME_KEY,
  cleanText,
  computeManifestDiff,
  fetchLiveManifest,
  formatClock,
  getBundledManifest,
  loadStoredSnapshot,
  readStorage,
  saveStoredSnapshot,
  writeStorage,
} from './utils/manifest';

function getInitialTheme(): ThemeMode {
  const saved = readStorage(THEME_KEY);
  if (saved === 'dark' || saved === 'light' || saved === 'system') {
    return saved;
  }
  return 'dark';
}

export default function App() {
  const [theme, setTheme] = useState<ThemeMode>(getInitialTheme);
  const [patches, setPatches] = useState<PatchEntry[]>([]);
  const [version, setVersion] = useState('');
  const [ready, setReady] = useState(false);
  const [syncState, setSyncState] = useState<SyncState>('loading');
  const [syncStatus, setSyncStatus] = useState('Connecting to the live manifest…');
  const [manifestMeta, setManifestMeta] = useState('Source · patches-list.json');
  const [refreshedAt, setRefreshedAt] = useState('');
  const [diff, setDiff] = useState<ManifestDiff | null>(null);
  const [librarySearch, setLibrarySearch] = useState<{
    query: string;
    nonce: number;
  } | null>(null);

  const handleInspectPatch = useCallback((patchName: string) => {
    setLibrarySearch((prev) => ({ query: patchName, nonce: (prev?.nonce ?? 0) + 1 }));
  }, []);

  const busyRef = useRef(false);
  const readyRef = useRef(false);
  const fingerprintRef = useRef('');

  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    writeStorage(THEME_KEY, theme);
  }, [theme]);

  const applyManifest = useCallback(
    (manifest: PatchManifest, sourceLabel: string, nextSync: SyncState) => {
      const fp = JSON.stringify(manifest.patches);
      const nextVersion = String(manifest.version || 'current');
      const now = formatClock();
      setVersion(nextVersion);
      setRefreshedAt(now);

      if (fp !== fingerprintRef.current) {
        fingerprintRef.current = fp;
        readyRef.current = true;
        setPatches(manifest.patches);
        setReady(true);
        const enabled = manifest.patches.filter((p) => p.use !== false).length;
        const previous = loadStoredSnapshot();
        setDiff(computeManifestDiff(previous, manifest));
        saveStoredSnapshot(manifest);
        setSyncStatus(
          `${sourceLabel} · ${manifest.patches.length} patches · checked ${now}`,
        );
        setManifestMeta(`v${nextVersion} · ${enabled} on by default`);
      } else {
        setSyncStatus(`${sourceLabel} · no inventory changes · checked ${now}`);
        setManifestMeta(`v${nextVersion}`);
      }
      setSyncState(nextSync);
    },
    [],
  );

  const refresh = useCallback(
    async (initial: boolean) => {
      if (busyRef.current || (document.hidden && !initial)) return;
      busyRef.current = true;
      try {
        const live = await fetchLiveManifest();
        applyManifest(live, 'Live GitHub', 'live');
      } catch (err) {
        const message = cleanText(err instanceof Error ? err.message : err);
        if (!readyRef.current) {
          try {
            const bundled = getBundledManifest();
            applyManifest(bundled, 'Bundled snapshot', 'fallback');
          } catch {
            setSyncState('error');
            setSyncStatus(`Manifest connection failed · ${message}`);
          }
        } else {
          setSyncState('fallback');
          setSyncStatus(
            `Sync unavailable · last valid inventory retained · ${formatClock()}`,
          );
        }
      } finally {
        busyRef.current = false;
      }
    },
    [applyManifest],
  );

  useEffect(() => {
    void refresh(true);
    const interval = window.setInterval(() => {
      void refresh(false);
    }, REFRESH_MS);
    const onVisibility = () => {
      if (!document.hidden) void refresh(false);
    };
    const onFocus = () => {
      void refresh(false);
    };
    document.addEventListener('visibilitychange', onVisibility);
    window.addEventListener('focus', onFocus);
    return () => {
      window.clearInterval(interval);
      document.removeEventListener('visibilitychange', onVisibility);
      window.removeEventListener('focus', onFocus);
    };
  }, [refresh]);

  return (
    <>
      <a className="skip-link" href="#main">
        Skip to content
      </a>

      <div className="vice-atmosphere" aria-hidden="true">
        <img
          src={viceBackdrop}
          alt=""
          className="vice-atmosphere-photo"
          referrerPolicy="no-referrer"
        />
        <div className="vice-atmosphere-wash" />
      </div>

      <Header />

      <main id="main">
        <HeroSection
          patches={patches}
          version={version}
          ready={ready}
          syncState={syncState}
          syncStatus={syncStatus}
          manifestMeta={manifestMeta}
          theme={theme}
          onSetTheme={setTheme}
        />
        <VibePresetsSection
          patches={patches}
          ready={ready}
          onSelectVibe={handleInspectPatch}
        />
        <LiveDemoSection />
        <StudioSection />
        <PatchLibrarySection
          patches={patches}
          version={version}
          ready={ready}
          syncState={syncState}
          onRetry={() => void refresh(true)}
          externalSearch={librarySearch}
        />
        <ComparisonSection
          patches={patches}
          version={version}
          ready={ready}
          refreshedAt={refreshedAt}
        />
        <RoadmapSection patches={patches} onInspectPatch={handleInspectPatch} />
        <CompatibilitySection patches={patches} ready={ready} />
        <UpdatesSection diff={diff} />
        <InstallAndFaqSection />
      </main>

      <Footer version={version} />
    </>
  );
}
