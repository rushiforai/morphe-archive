import { useCallback, useEffect, useRef, useState, type PointerEvent } from 'react';
import heroPhoto from '../assets/images/hero_vice_glass_keycaps_1796649104399.jpg';
import stickerGlass from '../assets/images/sticker_frosted_glass_1796644544555.jpg';
import stickerIncognito from '../assets/images/sticker_incognito_visor_1796644547159.jpg';
import stickerSwipe from '../assets/images/sticker_swipe_arrow_1796644545049.jpg';
import stickerThock from '../assets/images/sticker_thock_keycap_1796644543974.jpg';
import type { PatchEntry, SyncState, ThemeMode } from '../types/manifest';
import {
  playKeySound,
  playStickerPop,
  type KeySoundProfile,
} from '../utils/keySound';
import { GITHUB_URL, MORPHE_ADD_URL, readStorage, writeStorage } from '../utils/manifest';

interface HeroSectionProps {
  patches: PatchEntry[];
  version: string;
  ready: boolean;
  syncState: SyncState;
  syncStatus: string;
  manifestMeta: string;
  theme: ThemeMode;
  onSetTheme: (mode: ThemeMode) => void;
}

interface StickerDef {
  id: string;
  label: string;
  kind: 'image' | 'stamp' | 'barcode';
  src?: string;
  alt: string;
  defaultX: number; // % of stage width
  defaultY: number; // % of stage height
  defaultRot: number;
  defaultVisible: boolean;
}

interface StickerState {
  id: string;
  x: number;
  y: number;
  rot: number;
  z: number;
  visible: boolean;
}

const STICKER_STORAGE_KEY = 'glyphchemy.hero.stickers.v1';

const STICKER_CATALOG: StickerDef[] = [
  {
    id: 'thock',
    label: 'Thwack key',
    kind: 'image',
    src: stickerThock,
    alt: 'Acid-lime mechanical keycap vinyl sticker',
    defaultX: 6,
    defaultY: 7,
    defaultRot: -9,
    defaultVisible: true,
  },
  {
    id: 'glass',
    label: 'Glass prism',
    kind: 'image',
    src: stickerGlass,
    alt: 'Frosted glass prism cube vinyl sticker',
    defaultX: 74,
    defaultY: 6,
    defaultRot: 8,
    defaultVisible: true,
  },
  {
    id: 'swipe',
    label: 'Swipe arrow',
    kind: 'image',
    src: stickerSwipe,
    alt: 'Chrome cursor with lime swipe trail vinyl sticker',
    defaultX: 76,
    defaultY: 45,
    defaultRot: -7,
    defaultVisible: true,
  },
  {
    id: 'incognito',
    label: 'Space mascot',
    kind: 'image',
    src: stickerIncognito,
    alt: 'Sunglasses mascot peeking over a spacebar vinyl sticker',
    defaultX: 5,
    defaultY: 46,
    defaultRot: 6,
    defaultVisible: true,
  },
  {
    id: 'stamp',
    label: 'Mod pack',
    kind: 'stamp',
    alt: 'Acid-lime mod pack stamp sticker',
    defaultX: 38,
    defaultY: 7,
    defaultRot: -3,
    defaultVisible: false,
  },
  {
    id: 'barcode',
    label: 'GPL-3.0 tag',
    kind: 'barcode',
    alt: 'Open-source GPL-3.0 barcode sticker',
    defaultX: 33,
    defaultY: 56,
    defaultRot: 3,
    defaultVisible: false,
  },
];

const MINI_KEYS = [
  { key: 'G', pitch: 0 },
  { key: 'L', pitch: 1 },
  { key: 'Y', pitch: 2 },
  { key: 'P', pitch: 3 },
  { key: 'H', pitch: 4 },
  { key: '↵', pitch: -2, accent: true },
];

const THEME_OPTIONS: { id: ThemeMode; label: string }[] = [
  { id: 'light', label: 'Light' },
  { id: 'dark', label: 'Dark' },
  { id: 'system', label: 'Auto' },
];

const SOUND_OPTIONS: { id: KeySoundProfile; label: string }[] = [
  { id: 'thock', label: 'Thock' },
  { id: 'click', label: 'Click' },
  { id: 'soft', label: 'Soft' },
  { id: 'mute', label: 'Mute' },
];

function buildDefaultStickers(): StickerState[] {
  return STICKER_CATALOG.map((def, idx) => ({
    id: def.id,
    x: def.defaultX,
    y: def.defaultY,
    rot: def.defaultRot,
    z: idx + 2,
    visible: def.defaultVisible,
  }));
}

function loadStickers(): StickerState[] {
  const raw = readStorage(STICKER_STORAGE_KEY);
  if (!raw) return buildDefaultStickers();
  try {
    const parsed = JSON.parse(raw) as StickerState[];
    if (!Array.isArray(parsed)) return buildDefaultStickers();
    const map = new Map(parsed.map((item) => [item.id, item]));
    return STICKER_CATALOG.map((def, idx) => {
      const saved = map.get(def.id);
      if (
        saved &&
        typeof saved.x === 'number' &&
        typeof saved.y === 'number' &&
        typeof saved.rot === 'number'
      ) {
        return {
          id: def.id,
          x: Math.min(82, Math.max(2, saved.x)),
          y: Math.min(62, Math.max(2, saved.y)),
          rot: saved.rot,
          z: typeof saved.z === 'number' ? saved.z : idx + 2,
          visible: typeof saved.visible === 'boolean' ? saved.visible : def.defaultVisible,
        };
      }
      return {
        id: def.id,
        x: def.defaultX,
        y: def.defaultY,
        rot: def.defaultRot,
        z: idx + 2,
        visible: def.defaultVisible,
      };
    });
  } catch {
    return buildDefaultStickers();
  }
}

export function HeroSection({
  patches,
  version,
  ready,
  syncState,
  syncStatus,
  manifestMeta,
  theme,
  onSetTheme,
}: HeroSectionProps) {
  const [stickers, setStickers] = useState<StickerState[]>(loadStickers);
  const [drawerOpen, setDrawerOpen] = useState(false);
  const [draggingId, setDraggingId] = useState<string | null>(null);
  const [poppingId, setPoppingId] = useState<string | null>(null);
  const [soundProfile, setSoundProfile] = useState<KeySoundProfile>('thock');
  const [activeKey, setActiveKey] = useState<string | null>(null);
  const [typedPreview, setTypedPreview] = useState('tap keys to test sound');
  const [heroImgFailed, setHeroImgFailed] = useState(false);
  const [failedStickers, setFailedStickers] = useState<Record<string, boolean>>({});

  const stageRef = useRef<HTMLDivElement | null>(null);
  const dragRef = useRef<{
    id: string;
    pointerId: number;
    startClientX: number;
    startClientY: number;
    startX: number;
    startY: number;
    moved: boolean;
  } | null>(null);
  const topZRef = useRef(20);

  useEffect(() => {
    writeStorage(STICKER_STORAGE_KEY, JSON.stringify(stickers));
  }, [stickers]);

  const total = patches.length;
  const enabled = patches.filter((p) => p.use !== false).length;
  const options = patches.filter(
    (p) => Array.isArray(p.options) && p.options.length > 0,
  ).length;
  const dependencies = patches.filter(
    (p) => Array.isArray(p.dependencies) && p.dependencies.length > 0,
  ).length;
  const enabledShare = total > 0 ? Math.round((enabled / total) * 100) : 0;

  const dotClass =
    syncState === 'live' ? 'live' : syncState === 'error' ? 'error' : undefined;

  const triggerPop = useCallback(
    (id: string) => {
      setPoppingId(id);
      playStickerPop(soundProfile);
      window.setTimeout(() => {
        setPoppingId((prev) => (prev === id ? null : prev));
      }, 280);
    },
    [soundProfile],
  );

  const handleStickerPointerDown = (
    id: string,
    event: PointerEvent<HTMLButtonElement>,
  ) => {
    const current = stickers.find((s) => s.id === id);
    if (!current) return;
    event.currentTarget.setPointerCapture(event.pointerId);
    topZRef.current += 1;
    const nextZ = topZRef.current;

    dragRef.current = {
      id,
      pointerId: event.pointerId,
      startClientX: event.clientX,
      startClientY: event.clientY,
      startX: current.x,
      startY: current.y,
      moved: false,
    };
    setDraggingId(id);
    setStickers((prev) =>
      prev.map((item) => (item.id === id ? { ...item, z: nextZ } : item)),
    );
  };

  const handleStickerPointerMove = (event: PointerEvent<HTMLButtonElement>) => {
    const drag = dragRef.current;
    const stage = stageRef.current;
    if (!drag || !stage || drag.pointerId !== event.pointerId) return;

    const dx = event.clientX - drag.startClientX;
    const dy = event.clientY - drag.startClientY;
    if (Math.hypot(dx, dy) > 4) {
      drag.moved = true;
    }
    const rect = stage.getBoundingClientRect();
    const nextX = Math.min(82, Math.max(2, drag.startX + (dx / rect.width) * 100));
    const nextY = Math.min(60, Math.max(2, drag.startY + (dy / rect.height) * 100));

    setStickers((prev) =>
      prev.map((item) =>
        item.id === drag.id ? { ...item, x: nextX, y: nextY } : item,
      ),
    );
  };

  const handleStickerPointerUp = (event: PointerEvent<HTMLButtonElement>) => {
    const drag = dragRef.current;
    if (!drag || drag.pointerId !== event.pointerId) return;
    if (event.currentTarget.hasPointerCapture(event.pointerId)) {
      event.currentTarget.releasePointerCapture(event.pointerId);
    }
    const wasClick = !drag.moved;
    const id = drag.id;
    dragRef.current = null;
    setDraggingId(null);
    if (wasClick) {
      triggerPop(id);
    }
  };

  const handleShuffleStickers = () => {
    playStickerPop(soundProfile);
    setStickers((prev) =>
      prev.map((item) => {
        if (!item.visible) return item;
        const x = 4 + Math.round(Math.random() * 72);
        const y = 4 + Math.round(Math.random() * 52);
        const rot = Math.round(Math.random() * 26 - 13);
        return { ...item, x, y, rot };
      }),
    );
  };

  const handleResetStickers = () => {
    playStickerPop(soundProfile);
    setStickers(buildDefaultStickers());
  };

  const handleToggleSticker = (id: string) => {
    playStickerPop(soundProfile);
    topZRef.current += 1;
    const nextZ = topZRef.current;
    setStickers((prev) =>
      prev.map((item) =>
        item.id === id ? { ...item, visible: !item.visible, z: nextZ } : item,
      ),
    );
  };

  const handleMiniKeyPress = (keyLabel: string, pitch: number) => {
    playKeySound(soundProfile, pitch);
    setActiveKey(keyLabel);
    setTypedPreview((prev) => {
      const base = prev === 'tap keys to test sound' ? '' : prev;
      if (keyLabel === '↵') return base ? `${base} · sent` : 'ready';
      const cleaned = base.endsWith(' · sent') ? '' : base;
      return `${cleaned}${keyLabel}`.slice(-18);
    });
    window.setTimeout(() => {
      setActiveKey((prev) => (prev === keyLabel ? null : prev));
    }, 130);
  };

  const visibleCount = stickers.filter((s) => s.visible).length;

  return (
    <section className="hero shell" id="top">
      <div className="hero-split">
        <div className="hero-copy">
          <p className="hero-kicker">
            <strong>Morphe patch source for Gboard</strong>
            <span aria-hidden="true">·</span>
            <span>{version ? `v${version}` : 'Live manifest'}</span>
          </p>

          <h1>
            Your keyboard,
            <br />
            <span className="hero-highlight">modded your way.</span>
          </h1>

          <p className="lede">
            Skip the bloated all-or-nothing mods. Pick the exact frosted glass,
            AMOLED black, key sounds, and swipe tweaks you want — backed straight
            by the live GitHub manifest.
          </p>

          <div className="hero-actions">
            <a
              className="button primary"
              href={MORPHE_ADD_URL}
              target="_blank"
              rel="noreferrer"
            >
              Add source to Morphe ↗
            </a>
            <a className="button secondary" href="#library">
              Browse {ready ? total : 'all'} patches ↓
            </a>
          </div>

          <div className="hero-meta-line">
            <span>Pick individually</span>
            <span aria-hidden="true">·</span>
            <span>Open-source GPL-3.0</span>
            <span aria-hidden="true">·</span>
            <a
              href={GITHUB_URL}
              target="_blank"
              rel="noreferrer"
              className="underline underline-offset-4"
            >
              GitHub repo ↗
            </a>
          </div>

          <div className="hero-utility-bar">
            <div className="utility-group">
              <span className="utility-label">Theme</span>
              <div className="seg-control" role="group" aria-label="Color theme">
                {THEME_OPTIONS.map((opt) => (
                  <button
                    key={opt.id}
                    type="button"
                    className={theme === opt.id ? 'active' : undefined}
                    onClick={() => onSetTheme(opt.id)}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>

            <div className="utility-group">
              <span className="utility-label">Key sound</span>
              <div className="seg-control" role="group" aria-label="Key sound profile">
                {SOUND_OPTIONS.map((opt) => (
                  <button
                    key={opt.id}
                    type="button"
                    className={soundProfile === opt.id ? 'active' : undefined}
                    onClick={() => {
                      setSoundProfile(opt.id);
                      if (opt.id !== 'mute') playKeySound(opt.id, 1);
                    }}
                  >
                    {opt.label}
                  </button>
                ))}
              </div>
            </div>
          </div>
        </div>

        <div className="hero-stage-wrap">
          <div
            ref={stageRef}
            className="hero-stage"
            aria-label="Interactive frosted glass keyboard showcase with draggable vinyl stickers"
            onPointerMove={(e) => {
              const el = stageRef.current;
              if (!el) return;
              const rect = el.getBoundingClientRect();
              el.style.setProperty('--mx', `${e.clientX - rect.left}px`);
              el.style.setProperty('--my', `${e.clientY - rect.top}px`);
            }}
          >
            {heroImgFailed ? (
              <div className="hero-stage-fallback">GLYPHCHEMY · Vice Glass</div>
            ) : (
              <img
                src={heroPhoto}
                alt="Translucent frosted glass custom mechanical keyboard reflecting golden-hour Miami sunset light beside coastal palm shadows"
                className="hero-stage-photo"
                referrerPolicy="no-referrer"
                onError={() => setHeroImgFailed(true)}
              />
            )}
            <div className="hero-stage-scrim" />

            {stickers.map((st) => {
              if (!st.visible) return null;
              const def = STICKER_CATALOG.find((d) => d.id === st.id);
              if (!def) return null;
              const isDragging = draggingId === st.id;
              const isPopping = poppingId === st.id;
              return (
                <button
                  key={st.id}
                  type="button"
                  aria-label={`${def.label} sticker — drag to move or click to pop`}
                  className={`vinyl-sticker${isDragging ? ' is-dragging' : ''}${
                    isPopping ? ' is-popping' : ''
                  }`}
                  style={{
                    left: `${st.x}%`,
                    top: `${st.y}%`,
                    zIndex: st.z,
                    transform: `rotate(${st.rot}deg)`,
                  }}
                  onPointerDown={(e) => handleStickerPointerDown(st.id, e)}
                  onPointerMove={handleStickerPointerMove}
                  onPointerUp={handleStickerPointerUp}
                  onPointerCancel={handleStickerPointerUp}
                >
                  {def.kind === 'image' && def.src && !failedStickers[def.id] ? (
                    <span className="vinyl-sticker-card">
                      <img
                        src={def.src}
                        alt={def.alt}
                        referrerPolicy="no-referrer"
                        draggable={false}
                        onError={() =>
                          setFailedStickers((prev) => ({ ...prev, [def.id]: true }))
                        }
                      />
                    </span>
                  ) : def.kind === 'stamp' ? (
                    <span className="vinyl-sticker-svg vinyl-stamp">
                      <span>{ready ? `${total}+ MODS` : 'MOD PACK'}</span>
                      <small>DROP {version || 'LIVE'}</small>
                    </span>
                  ) : (
                    <span className="vinyl-sticker-svg vinyl-barcode">
                      <svg
                        width="28"
                        height="16"
                        viewBox="0 0 28 16"
                        fill="none"
                        aria-hidden="true"
                      >
                        <rect x="0" y="0" width="2" height="16" fill="#C8FF2E" />
                        <rect x="4" y="0" width="1" height="16" fill="#F4F4F0" />
                        <rect x="7" y="0" width="3" height="16" fill="#F4F4F0" />
                        <rect x="12" y="0" width="1" height="16" fill="#F4F4F0" />
                        <rect x="15" y="0" width="2" height="16" fill="#C8FF2E" />
                        <rect x="19" y="0" width="1" height="16" fill="#F4F4F0" />
                        <rect x="22" y="0" width="3" height="16" fill="#F4F4F0" />
                        <rect x="26" y="0" width="2" height="16" fill="#F4F4F0" />
                      </svg>
                      <span>GPL-3.0</span>
                    </span>
                  )}
                </button>
              );
            })}

            <div className="hero-keydeck-overlay">
              <div className="hero-keydeck-caption">
                <span>Mini sound check</span>
                <span className="hero-keydeck-typed tabular-nums">
                  {typedPreview}
                </span>
              </div>
              <div className="mini-keydeck" role="group" aria-label="Playable mini keycap deck">
                {MINI_KEYS.map((item) => (
                  <button
                    key={item.key}
                    type="button"
                    className={`mini-keycap${item.accent ? ' is-accent' : ''}${
                      activeKey === item.key ? ' is-active' : ''
                    }`}
                    onClick={() => handleMiniKeyPress(item.key, item.pitch)}
                  >
                    {item.key}
                  </button>
                ))}
              </div>
            </div>
          </div>

          <div className="sticker-toolbar">
            <span>
              Drag stickers to decorate · {visibleCount}/{STICKER_CATALOG.length} placed
            </span>
            <div className="sticker-toolbar-actions">
              <button
                type="button"
                className={`sticker-btn${drawerOpen ? ' is-active' : ''}`}
                aria-expanded={drawerOpen}
                onClick={() => setDrawerOpen((prev) => !prev)}
              >
                {drawerOpen ? 'Hide pack' : 'Sticker pack'}
              </button>
              <button
                type="button"
                className="sticker-btn"
                onClick={handleShuffleStickers}
              >
                Shuffle
              </button>
              <button
                type="button"
                className="sticker-btn"
                onClick={handleResetStickers}
              >
                Reset
              </button>
            </div>
          </div>

          {drawerOpen && (
            <div className="sticker-drawer" role="group" aria-label="Toggle vinyl stickers">
              {STICKER_CATALOG.map((def) => {
                const isPlaced = stickers.find((s) => s.id === def.id)?.visible ?? false;
                return (
                  <button
                    key={def.id}
                    type="button"
                    className={`sticker-drawer-item${isPlaced ? ' is-placed' : ''}`}
                    onClick={() => handleToggleSticker(def.id)}
                  >
                    {def.src ? (
                      <img
                        src={def.src}
                        alt=""
                        className="sticker-drawer-thumb"
                        referrerPolicy="no-referrer"
                      />
                    ) : (
                      <span
                        className="sticker-drawer-thumb"
                        style={{
                          display: 'grid',
                          placeItems: 'center',
                          background: def.kind === 'stamp' ? '#c8ff2e' : '#111111',
                          color: def.kind === 'stamp' ? '#111111' : '#c8ff2e',
                          fontSize: '10px',
                          fontWeight: 800,
                        }}
                      >
                        {def.kind === 'stamp' ? 'MOD' : 'GPL'}
                      </span>
                    )}
                    <span>{def.label}</span>
                  </button>
                );
              })}
            </div>
          )}
        </div>
      </div>

      <div className="stats">
        <article>
          <small>Patches in manifest</small>
          <strong id="stat-total" className="tabular-nums">
            {ready ? total : '—'}
          </strong>
          <span>Live repository inventory</span>
        </article>
        <article>
          <small>Enabled by default</small>
          <strong id="stat-enabled" className="tabular-nums">
            {ready ? enabled : '—'}
          </strong>
          <span id="stat-enabled-share" className="tabular-nums">
            {ready ? `${enabledShare}% of current inventory` : 'Waiting for manifest'}
          </span>
        </article>
        <article>
          <small>Configurable</small>
          <strong id="stat-options" className="tabular-nums">
            {ready ? options : '—'}
          </strong>
          <span>Patches with custom options</span>
        </article>
        <article>
          <small>With prerequisites</small>
          <strong id="stat-dependencies" className="tabular-nums">
            {ready ? dependencies : '—'}
          </strong>
          <span>Linked companion patches</span>
        </article>
      </div>

      <div className="sync-line">
        <i id="sync-dot" className={dotClass} />
        <span id="sync-status" role="status" aria-live="polite">
          {syncStatus}
        </span>
        <b id="manifest-version" className="tabular-nums">
          {manifestMeta}
        </b>
      </div>
    </section>
  );
}
