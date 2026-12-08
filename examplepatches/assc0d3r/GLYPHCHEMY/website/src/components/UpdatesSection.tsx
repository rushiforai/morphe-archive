import type { ManifestDiff } from '../types/manifest';

interface UpdatesSectionProps {
  diff: ManifestDiff | null;
}

export function UpdatesSection({ diff }: UpdatesSectionProps) {
  const groups: Array<{
    title: string;
    items: string[];
    cls: 'added' | 'removed' | 'modified';
  }> = diff
    ? [
        { title: 'Added', items: diff.added, cls: 'added' },
        { title: 'Removed', items: diff.removed, cls: 'removed' },
        { title: 'Modified', items: diff.modified, cls: 'modified' },
      ]
    : [];

  const hasAnyChange = groups.some((g) => g.items.length > 0);

  return (
    <section className="section updates-section" id="updates">
      <div className="shell">
        <div className="section-head">
          <div>
            <p className="eyebrow">
              <span className="heading-emoji">✨</span> 05 / MANIFEST DIFF
            </p>
            <h2>
              What changed
              <br />
              <span className="gradient">since your last visit?</span>
            </h2>
          </div>
          <p>
            When this browser has an earlier snapshot, the site compares it with
            the latest inventory to identify additions, removals and edits.
          </p>
        </div>

        <div className="updates">
          <div className="updates-head">
            <span>● BROWSER-LOCAL CHANGE TRACKER</span>
            <b id="change-window">
              {diff ? diff.windowLabel : 'Awaiting manifest'}
            </b>
          </div>

          <div className="change-counts">
            <div>
              <strong id="change-added" className="tabular-nums">
                {diff && diff.hasPrevious ? diff.added.length : '—'}
              </strong>
              <span>Added</span>
            </div>
            <div>
              <strong id="change-removed" className="tabular-nums">
                {diff && diff.hasPrevious ? diff.removed.length : '—'}
              </strong>
              <span>Removed</span>
            </div>
            <div>
              <strong id="change-modified" className="tabular-nums">
                {diff && diff.hasPrevious ? diff.modified.length : '—'}
              </strong>
              <span>Modified</span>
            </div>
          </div>

          <div className="change-list" id="change-list">
            {!diff ? (
              <p>Connect to the manifest to compare inventories.</p>
            ) : !diff.hasPrevious ? (
              <p className="empty">
                This browser has no previous snapshot. The current inventory is
                now the baseline.
              </p>
            ) : !hasAnyChange ? (
              <p className="empty">
                No additions, removals or edits detected since the previous saved
                snapshot.
              </p>
            ) : (
              groups.map((group) =>
                group.items.length === 0 ? null : (
                  <div key={group.cls} className={`change-group ${group.cls}`}>
                    <h4>{group.title}</h4>
                    <ul>
                      {group.items.slice(0, 12).map((name) => (
                        <li key={name}>{name}</li>
                      ))}
                    </ul>
                    {group.items.length > 12 && (
                      <small>{group.items.length - 12} more</small>
                    )}
                  </div>
                ),
              )
            )}
          </div>

          <p className="privacy-note">
            History is stored only in this browser’s local storage. It is not
            sent to GLYPHCHEMY or GitHub. A first visit establishes a baseline
            and cannot reconstruct earlier changes.
          </p>
        </div>
      </div>
    </section>
  );
}
