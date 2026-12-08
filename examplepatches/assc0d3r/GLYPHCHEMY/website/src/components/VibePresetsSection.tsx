import { useMemo } from 'react';
import stickerGlass from '../assets/images/sticker_frosted_glass_1796644544555.jpg';
import stickerIncognito from '../assets/images/sticker_incognito_visor_1796644547159.jpg';
import stickerSwipe from '../assets/images/sticker_swipe_arrow_1796644545049.jpg';
import stickerThock from '../assets/images/sticker_thock_keycap_1796644543974.jpg';
import type { PatchEntry } from '../types/manifest';
import { cleanText } from '../utils/manifest';

interface VibePresetsSectionProps {
  patches: PatchEntry[];
  ready: boolean;
  onSelectVibe: (searchQuery: string) => void;
}

interface VibeDef {
  id: string;
  index: string;
  title: string;
  description: string;
  query: string;
  matcher: RegExp;
  sticker: string;
  stickerAlt: string;
  variant: 'default' | 'lime' | 'dark';
  wide?: boolean;
}

const VIBES: VibeDef[] = [
  {
    id: 'glass-glow',
    index: '01',
    title: 'Frosted Glass & Key Effects',
    description:
      'Translucent blur behind every row, smooth press ripples, glide trails, and tactile key sounds that feel like a custom desk board.',
    query: 'glass',
    matcher: /frosted|glass|translucent|effect|sound|trail|glow/i,
    sticker: stickerGlass,
    stickerAlt: 'Frosted glass prism sticker',
    variant: 'lime',
    wide: true,
  },
  {
    id: 'speed-demon',
    index: '02',
    title: 'Speed & Gestures',
    description:
      'Spacebar cursor scrubbing, swipe-to-delete words, custom long-press flicks, and zero-lag typing shortcuts.',
    query: 'spacebar',
    matcher: /swipe|spacebar|cursor|backspace|gesture|flick|trackpad|multiglide/i,
    sticker: stickerSwipe,
    stickerAlt: 'Chrome swipe arrow sticker',
    variant: 'default',
  },
  {
    id: 'midnight-amoled',
    index: '03',
    title: 'True Midnight AMOLED',
    description:
      'Pitch-black OLED surfaces across body, header, and nav bar with clean rounded key shapes and no grey washout.',
    query: 'amoled',
    matcher: /amoled|dark|theme|shape|rounded|icon pack|immersive/i,
    sticker: stickerThock,
    stickerAlt: 'Acid-lime mechanical keycap sticker',
    variant: 'dark',
  },
  {
    id: 'ghost-mode',
    index: '04',
    title: 'Ghost Mode & Privacy',
    description:
      'Manual incognito toggle, stripped trackers, blocked app hijacking, and offline-first clipboard & dictionary control.',
    query: 'privacy',
    matcher: /incognito|privacy|tracker|hijack|permission|offline|cloud backup|telemetry/i,
    sticker: stickerIncognito,
    stickerAlt: 'Sunglasses mascot spacebar sticker',
    variant: 'default',
    wide: true,
  },
];

export function VibePresetsSection({
  patches,
  ready,
  onSelectVibe,
}: VibePresetsSectionProps) {
  const counts = useMemo(() => {
    return VIBES.map((vibe) => {
      const matched = patches.filter((p) =>
        vibe.matcher.test(`${cleanText(p.name)} ${cleanText(p.description)}`),
      );
      return {
        id: vibe.id,
        count: matched.length,
        samples: matched
          .slice(0, 3)
          .map((p) => cleanText(p.name))
          .join(' · '),
      };
    });
  }, [patches]);

  const handleClick = (query: string) => {
    onSelectVibe(query);
    const libraryEl = document.getElementById('library');
    libraryEl?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  };

  return (
    <section className="vibe-section shell" id="vibes">
      <div className="section-head">
        <div>
          <p className="eyebrow">Start with a preset</p>
          <h2>Pick your typing vibe.</h2>
        </div>
        <p>
          Not sure where to start across {ready ? patches.length : '100+'} patches?
          Tap a setup card to filter matching tweaks in the live library.
        </p>
      </div>

      <div className="vibe-bento">
        {VIBES.map((vibe) => {
          const info = counts.find((c) => c.id === vibe.id);
          const countLabel = ready
            ? `${info?.count ?? 0} matching patches`
            : 'Loading matches';
          const className = [
            'vibe-card',
            vibe.wide ? 'is-wide' : '',
            vibe.variant === 'lime' ? 'is-lime' : '',
            vibe.variant === 'dark' ? 'is-dark' : '',
          ]
            .filter(Boolean)
            .join(' ');

          return (
            <button
              key={vibe.id}
              type="button"
              className={className}
              onClick={() => handleClick(vibe.query)}
              onPointerMove={(e) => {
                const rect = e.currentTarget.getBoundingClientRect();
                e.currentTarget.style.setProperty('--mx', `${e.clientX - rect.left}px`);
                e.currentTarget.style.setProperty('--my', `${e.clientY - rect.top}px`);
              }}
            >
              <div className="vibe-top">
                <div>
                  <div className="vibe-meta tabular-nums">
                    <span>{vibe.index}.</span>
                    <span aria-hidden="true">·</span>
                    <span>{countLabel}</span>
                  </div>
                  <h3>{vibe.title}</h3>
                  <p>{vibe.description}</p>
                </div>
                <span className="vibe-sticker-preview">
                  <img
                    src={vibe.sticker}
                    alt={vibe.stickerAlt}
                    referrerPolicy="no-referrer"
                  />
                </span>
              </div>

              <div className="vibe-foot">
                <span className="vibe-samples">
                  {info?.samples || 'Filter the live manifest'}
                </span>
                <span className="vibe-cta">Explore →</span>
              </div>
            </button>
          );
        })}
      </div>
    </section>
  );
}
