import { useMemo } from 'react';
import type { PatchEntry } from '../types/manifest';
import { MANIFEST_BLOB_URL, buildCompatibilityEntries } from '../utils/manifest';

interface CompatibilitySectionProps {
  patches: PatchEntry[];
  ready: boolean;
}

export function CompatibilitySection({
  patches,
  ready,
}: CompatibilitySectionProps) {
  const entries = useMemo(() => buildCompatibilityEntries(patches), [patches]);
  const packages = useMemo(
    () => [...new Set(entries.map((e) => e.pkg))],
    [entries],
  );
  const max = Math.max(1, patches.length);

  return (
    <section className="section shell" id="compatibility">
      <div className="section-head">
        <div>
          <p className="eyebrow">
            <span className="heading-emoji">📱</span> 04 / BUILD SIGNATURES
          </p>
          <h2>
            Compatibility is
            <br />
            <span className="gradient">part of the recipe.</span>
          </h2>
        </div>
        <p>
          Build coverage is calculated from each patch’s{' '}
          <code>compatiblePackages</code> field. No historical support claims or
          guessed counts.
        </p>
      </div>

      <div className="compat-layout">
        <div className="compat-card">
          <div className="compat-card-head">
            <div>
              <small>LIVE MANIFEST COVERAGE</small>
              <h3>Package signatures</h3>
            </div>
            <b>MANIFEST-DERIVED</b>
          </div>

          <div id="compatibility-list">
            {!ready ? (
              <div className="skeleton-line" />
            ) : entries.length === 0 ? (
              <p className="empty">
                No package/build signatures are listed in this manifest.
              </p>
            ) : (
              packages.map((pkg) => (
                <div key={pkg}>
                  <h4 className="package-name">{pkg}</h4>
                  {entries
                    .filter((e) => e.pkg === pkg)
                    .map((e) => (
                      <div key={`${e.pkg}|${e.version}`} className="compat-row">
                        <code>{e.version}</code>
                        <div className="meter">
                          <i
                            style={{
                              width: `${Math.max(2, (e.count / max) * 100)}%`,
                            }}
                          />
                        </div>
                        <b className="compat-count tabular-nums">
                          {e.count} / {patches.length}
                        </b>
                      </div>
                    ))}
                </div>
              ))
            )}
          </div>

          <p className="compat-note">
            A listed signature means the manifest references that build for the
            patch. It is not a guarantee that every patch is bug-free. Verify the
            exact Gboard build in Morphe before applying.
          </p>
        </div>

        <aside className="compat-aside">
          <span>⌘</span>
          <h3>Match the exact build.</h3>
          <p>
            Similar version labels can point to different signatures. Select the
            build installed on your device, then review each patch’s own
            compatibility entry.
          </p>
          <a href={MANIFEST_BLOB_URL} target="_blank" rel="noreferrer">
            Inspect raw compatibility data ↗
          </a>
        </aside>
      </div>
    </section>
  );
}
