import { useMemo, type ReactNode } from 'react';
import type { ComparisonGroupId, PatchEntry } from '../types/manifest';
import { buildComparisonMatches, cleanText } from '../utils/manifest';

interface ComparisonSectionProps {
  patches: PatchEntry[];
  version: string;
  ready: boolean;
  refreshedAt: string;
}

interface ComparisonRowConfig {
  id: ComparisonGroupId;
  title: string;
  subtitle: string;
  baselineTag: string;
  baselineText: string;
  countSuffix: string;
  icon: ReactNode;
}

const ROWS: ComparisonRowConfig[] = [
  {
    id: 'appearance',
    title: 'Themes & appearance',
    subtitle: 'Native theme creation, imported themes, key shapes and icon treatments',
    baselineTag: 'NATIVE',
    baselineText:
      'Gboard’s built-in theme picker and supported visual settings. Available choices vary by Gboard release and device.',
    countSuffix: 'matching patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <path d="M12 3a9 9 0 1 0 0 18h1.3a2 2 0 0 0 1.3-3.5 1.7 1.7 0 0 1 1.1-3H18a3 3 0 0 0 3-3c0-4.7-4-8.5-9-8.5Z" />
        <path d="M7.5 10h.01M10 7.5h.01M14.5 8h.01" />
      </svg>
    ),
  },
  {
    id: 'effects',
    title: 'Glass & visual effects',
    subtitle: 'Translucency, blur, glass panels and touch feedback',
    baselineTag: 'BUILD-DEPENDENT',
    baselineText:
      'Visual effects depend on the installed Gboard build, theme and Android rendering support.',
    countSuffix: 'matching patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <path d="M12 2 14 8l6 2-6 2-2 6-2-6-6-2 6-2 2-6Z" />
        <path d="m19 15 1.2 2.8L23 19l-2.8 1.2L19 23l-1.2-2.8L15 19l2.8-1.2L19 15Z" />
      </svg>
    ),
  },
  {
    id: 'typing',
    title: 'Typing & gestures',
    subtitle: 'Swipe behaviour, key feedback, cursor handling and custom actions',
    baselineTag: 'NATIVE',
    baselineText:
      'Standard typing, glide and editing behaviours exposed by the installed Gboard version.',
    countSuffix: 'matching patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <path d="M4 7h16M4 12h16M4 17h10" />
        <path d="m16 15 3 2-3 2" />
      </svg>
    ),
  },
  {
    id: 'voice',
    title: 'Voice & language input',
    subtitle: 'Voice engines, dictionaries, speech editing and language helpers',
    baselineTag: 'VARIES',
    baselineText:
      'Standard voice typing and language support vary by language, account, region and device.',
    countSuffix: 'matching patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <rect x="9" y="3" width="6" height="12" rx="3" />
        <path d="M5 11a7 7 0 0 0 14 0M12 18v3m-4 0h8" />
      </svg>
    ),
  },
  {
    id: 'writing',
    title: 'Writing & suggestions',
    subtitle: 'Grammar, inline suggestions, writing tools and text correction',
    baselineTag: 'VERSION-DEPENDENT',
    baselineText:
      'Native correction and suggestion features, with availability varying across Gboard versions and services.',
    countSuffix: 'matching patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <path d="m4 16 9-9 4 4-9 9H4v-4Z" />
        <path d="m12 8 4 4M14 4l2-2 6 6-2 2" />
      </svg>
    ),
  },
  {
    id: 'productivity',
    title: 'Clipboard & productivity',
    subtitle: 'Toolbar actions, clipboard utilities, quick insert and automation',
    baselineTag: 'NATIVE',
    baselineText:
      'Built-in clipboard and toolbar features. Capacity and behaviour depend on the installed release.',
    countSuffix: 'matching patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <rect x="5" y="4" width="14" height="16" rx="2" />
        <path d="M8 8h8M8 12h8M8 16h4" />
        <path d="M8 2h8" />
      </svg>
    ),
  },
  {
    id: 'layouts',
    title: 'Layouts & accessibility',
    subtitle: 'Split keyboard, alternate layouts and language-specific controls',
    baselineTag: 'SUPPORTED LAYOUTS',
    baselineText:
      'Layouts and accessibility options shipped with the installed Gboard build and selected languages.',
    countSuffix: 'matching patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <rect x="3" y="5" width="18" height="14" rx="2" />
        <path d="M7 9h2m3 0h2m3 0h.01M7 13h2m3 0h2m3 0h.01M9 16h6" />
      </svg>
    ),
  },
  {
    id: 'controls',
    title: 'Privacy & app controls',
    subtitle: 'Permissions, background services and per-app profiles',
    baselineTag: 'ANDROID SETTINGS',
    baselineText:
      'Standard app permissions and Google service integrations, managed through Android and Gboard settings.',
    countSuffix: 'matching patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <path d="M12 3 20 6v5c0 5-3.4 8.4-8 10-4.6-1.6-8-5-8-10V6l8-3Z" />
        <path d="m9 12 2 2 4-4" />
      </svg>
    ),
  },
  {
    id: 'specialist',
    title: 'Specialist & experimental',
    subtitle:
      'Newer or narrowly scoped patches that do not fit the feature groups above',
    baselineTag: 'FEATURE-SPECIFIC',
    baselineText:
      'Availability depends on the underlying Gboard component and supported language or device configuration.',
    countSuffix: 'remaining patches',
    icon: (
      <svg viewBox="0 0 24 24" className="comparison-svg">
        <path d="m12 3 2.2 5.8L20 11l-5.8 2.2L12 19l-2.2-5.8L4 11l5.8-2.2L12 3Z" />
        <path d="m19 16 .9 2.1L22 19l-2.1.9L19 22l-.9-2.1L16 19l2.1-.9L19 16Z" />
      </svg>
    ),
  },
];

export function ComparisonSection({
  patches,
  version,
  ready,
  refreshedAt,
}: ComparisonSectionProps) {
  const { byGroup, totalMatched } = useMemo(
    () => buildComparisonMatches(patches),
    [patches],
  );

  const enabled = useMemo(
    () => patches.filter((p) => p.use !== false).length,
    [patches],
  );
  const disabled = patches.length - enabled;

  return (
    <section
      className="section shell comparison-section"
      id="comparison"
      aria-labelledby="comparison-title"
    >
      <div className="section-head">
        <div>
          <p className="eyebrow">
            <span className="heading-emoji">⚖️</span> 03 / FEATURE COMPARISON
          </p>
          <h2 id="comparison-title">
            Stock Gboard vs.
            <br />
            <span className="gradient">GLYPHCHEMY.</span>
          </h2>
        </div>
        <p>
          A capability matrix for the current GLYPHCHEMY patch collection. Patch
          counts and names below are matched against the live repository
          manifest—not copied from another keyboard mod.
        </p>
      </div>

      <div className="comparison-intro-bar">
        <div className="comparison-intro-copy">
          <span className="comparison-live-icon" aria-hidden="true">
            <svg viewBox="0 0 24 24" className="comparison-svg">
              <path d="M4 5h16v14H4zM8 9h8M8 13h5M8 16h3" />
            </svg>
          </span>
          <div>
            <strong>Manifest-backed comparison</strong>
            <span id="comparison-meta">
              {ready
                ? `Manifest ${version || 'current'} · ${patches.length} total entries · ${enabled} enabled by default · ${disabled} off by default`
                : 'Waiting for the live patch inventory…'}
            </span>
          </div>
        </div>
        <div className="comparison-legend">
          <span>
            <i className="legend-dot available" /> In current manifest
          </span>
          <span>
            <i className="legend-dot disabled" /> Off by default
          </span>
        </div>
      </div>

      <p className="comparison-scroll-hint">
        On smaller screens, swipe horizontally across the matrix to compare both
        columns.
      </p>

      <div
        className="comparison-table-wrap"
        role="region"
        aria-label="Stock Gboard and GLYPHCHEMY feature comparison"
        tabIndex={0}
      >
        <table className="comparison-table">
          <caption className="sr-only">
            Comparison of standard Gboard capabilities and the patches available
            in the current GLYPHCHEMY manifest.
          </caption>
          <thead>
            <tr>
              <th scope="col" className="comparison-feature-head">
                CAPABILITY
              </th>
              <th scope="col">
                <span className="comparison-column-title">Stock Gboard</span>
                <small>Native baseline</small>
              </th>
              <th scope="col" className="glyphchemy-head">
                <span className="comparison-column-title">
                  <span aria-hidden="true">✧</span> GLYPHCHEMY
                </span>
                <small>Manifest-backed patch layer</small>
              </th>
            </tr>
          </thead>
          <tbody>
            {ROWS.map((row) => {
              const matches = byGroup[row.id] || [];
              if (ready && matches.length === 0) return null;
              return (
                <tr key={row.id} data-comparison-row={row.id}>
                  <th scope="row">
                    <span className="comparison-feature">
                      <span className="comparison-icon">{row.icon}</span>
                      <span>
                        <strong>{row.title}</strong>
                        <small>{row.subtitle}</small>
                      </span>
                    </span>
                  </th>
                  <td>
                    <span className="baseline-tag">{row.baselineTag}</span>
                    <p>{row.baselineText}</p>
                  </td>
                  <td className="glyphchemy-cell">
                    <div className="comparison-cell-head">
                      <strong className="tabular-nums">
                        {ready ? matches.length : '—'}
                      </strong>
                      <span>{row.countSuffix}</span>
                    </div>
                    <div className="comparison-patches">
                      {!ready ? (
                        <span className="comparison-loading">
                          Loading manifest matches…
                        </span>
                      ) : matches.length === 0 ? (
                        <span className="comparison-empty">
                          No matching patches in the current manifest.
                        </span>
                      ) : (
                        matches.map((p) => {
                          const isOff = p.use === false;
                          return (
                            <span
                              key={p.name}
                              className={`comparison-patch ${isOff ? 'is-off' : 'is-on'}`}
                              title={`${isOff ? 'Off by default. ' : 'Enabled by default. '}${cleanText(p.description)}`}
                              aria-label={`${p.name}${isOff ? ' — off by default' : ' — enabled by default'}`}
                            >
                              {p.name}
                            </span>
                          );
                        })
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}

            <tr data-comparison-row="delivery">
              <th scope="row">
                <span className="comparison-feature">
                  <span className="comparison-icon">
                    <svg viewBox="0 0 24 24" className="comparison-svg">
                      <path d="M12 3v12m-4-4 4 4 4-4" />
                      <path d="M4 17v3h16v-3" />
                    </svg>
                  </span>
                  <span>
                    <strong>Installation &amp; delivery</strong>
                    <small>How the keyboard changes reach your device</small>
                  </span>
                </span>
              </th>
              <td>
                <span className="baseline-tag">STANDALONE APP</span>
                <p>
                  The installed Google keyboard, supplied through the device’s
                  normal system or app-store channel.
                </p>
              </td>
              <td className="glyphchemy-cell">
                <span className="delivery-pill">MORPHE PATCH SOURCE</span>
                <p>
                  GLYPHCHEMY is a patch collection—not a separate keyboard APK by
                  default. Add the source in Morphe, select a compatible Gboard
                  build and apply chosen patches.
                </p>
                <p className="delivery-caveat">
                  <strong>Package-name exception:</strong> “Change package name”
                  is off by default; its patch description says the built-in
                  Gboard must be uninstalled first when that option is used.
                </p>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div className="comparison-footnotes">
        <div>
          <span className="footnote-icon">i</span>
          <p>
            <strong>How to read this table.</strong> “Matching patches” means
            patch entries found in the current manifest. It does not mean those
            changes are active on your device: you still select and apply them in
            Morphe. Entries marked off by default require deliberate selection.
          </p>
        </div>
        <div>
          <span className="footnote-icon">!</span>
          <p>
            <strong>Voice and privacy caveat.</strong> The Rambler voice-typing
            patch description states that speech is sent to Google’s servers for
            transcription and spoken edits. Privacy-related patches do not turn
            that service into offline/on-device processing.
          </p>
        </div>
      </div>

      <div className="comparison-bottom">
        <span id="comparison-updated">
          {ready
            ? `${totalMatched} manifest matches across the feature rows · refreshed ${refreshedAt}`
            : 'Comparison updates with the live manifest.'}
        </span>
        <a href="#library" className="text-link">
          Explore all patches <span aria-hidden="true">↗</span>
        </a>
      </div>
      <p className="comparison-credit">
        Comparison layout inspired by the{' '}
        <a
          href="https://smartworldarafath.github.io/Gboard_Pro/#comparison"
          target="_blank"
          rel="noreferrer"
        >
          Gboard Pro comparison matrix
        </a>
        . Feature claims in this table are specific to GLYPHCHEMY’s own manifest.
      </p>
    </section>
  );
}
