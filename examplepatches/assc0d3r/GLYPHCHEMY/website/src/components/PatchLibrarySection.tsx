import { useEffect, useMemo, useRef, useState } from 'react';
import type {
  CategoryId,
  PatchEntry,
  SortOption,
  StatusFilter,
  SyncState,
} from '../types/manifest';
import {
  CATEGORIES,
  MANIFEST_BLOB_URL,
  categoryName,
  categoryOf,
  cleanText,
} from '../utils/manifest';

interface PatchLibrarySectionProps {
  patches: PatchEntry[];
  version: string;
  ready: boolean;
  syncState: SyncState;
  onRetry: () => void;
  externalSearch?: { query: string; nonce: number } | null;
}

function PatchCard({ patch }: { patch: PatchEntry }) {
  const [open, setOpen] = useState(false);
  const category = categoryName(categoryOf(patch)).toUpperCase();
  const isOff = patch.use === false;
  const description =
    cleanText(patch.description) || 'No description supplied in the manifest.';
  const deps = patch.dependencies || [];
  const options = patch.options || [];
  const pkgEntries = Object.entries(patch.compatiblePackages || {});
  const buildCount = pkgEntries.reduce(
    (sum, [, versions]) => sum + (Array.isArray(versions) ? versions.length : 0),
    0,
  );

  return (
    <article className="patch-card">
      <div className="patch-top">
        <span className="patch-category">{category}</span>
        <span className={`state ${isOff ? 'off' : 'on'}`}>
          {isOff ? 'OFF BY DEFAULT' : 'ON BY DEFAULT'}
        </span>
      </div>
      <h3>{patch.name}</h3>
      <p className="patch-description">{description}</p>
      <div className="chips">
        <span className="chip">
          {buildCount} build target{buildCount === 1 ? '' : 's'}
        </span>
        {deps.length > 0 && (
          <span className="chip">
            {deps.length} dependenc{deps.length === 1 ? 'y' : 'ies'}
          </span>
        )}
        {options.length > 0 && (
          <span className="chip">
            {options.length} option{options.length === 1 ? '' : 's'}
          </span>
        )}
      </div>
      <details
        className="patch-details"
        open={open}
        onToggle={(e) => setOpen((e.currentTarget as HTMLDetailsElement).open)}
      >
        <summary>{open ? 'Hide details' : 'Inspect details'}</summary>
        <div className="detail-body">
          {deps.length > 0 && (
            <>
              <h4>Dependencies</h4>
              <p>{deps.join(' · ')}</p>
            </>
          )}
          {options.length > 0 && (
            <>
              <h4>Configurable options</h4>
              {options.map((opt, idx) => {
                const bits: string[] = [];
                if (opt.description) bits.push(cleanText(opt.description));
                if (opt.type) bits.push(`Type: ${opt.type}`);
                if (opt.default !== undefined) {
                  bits.push(
                    `Default: ${
                      typeof opt.default === 'object'
                        ? JSON.stringify(opt.default)
                        : String(opt.default)
                    }`,
                  );
                }
                if (Array.isArray(opt.values) && opt.values.length > 0) {
                  bits.push(`Values: ${opt.values.map(String).join(', ')}`);
                }
                return (
                  <div key={opt.key || opt.title || idx} className="option">
                    <b>{opt.title || opt.key || 'Option'}</b>
                    <p>{bits.join(' · ') || 'No additional option details.'}</p>
                  </div>
                );
              })}
            </>
          )}
          <h4>Compatible package builds</h4>
          {pkgEntries.length === 0 ? (
            <p>No signature listed.</p>
          ) : (
            pkgEntries.map(([pkg, versions]) => (
              <div key={pkg}>
                <h4>{pkg}</h4>
                <p>
                  {Array.isArray(versions) && versions.length > 0
                    ? versions.join(', ')
                    : 'No build listed'}
                </p>
              </div>
            ))
          )}
        </div>
      </details>
    </article>
  );
}

export function PatchLibrarySection({
  patches,
  version,
  ready,
  syncState,
  onRetry,
  externalSearch,
}: PatchLibrarySectionProps) {
  const searchRef = useRef<HTMLInputElement>(null);
  const sectionRef = useRef<HTMLElement>(null);
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState<'all' | CategoryId>('all');
  const [status, setStatus] = useState<StatusFilter>('all');
  const [sort, setSort] = useState<SortOption>('name');

  useEffect(() => {
    if (!externalSearch) return;
    setQuery(externalSearch.query);
    setCategory('all');
    setStatus('all');
    sectionRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [externalSearch]);

  const categoryCounts = useMemo(() => {
    const counts = new Map<CategoryId, number>();
    patches.forEach((p) => {
      const id = categoryOf(p);
      counts.set(id, (counts.get(id) || 0) + 1);
    });
    return counts;
  }, [patches]);

  const activeCategories = useMemo(
    () => CATEGORIES.filter((c) => categoryCounts.has(c.id)),
    [categoryCounts],
  );

  const effectiveCategory: 'all' | CategoryId =
    category !== 'all' && !categoryCounts.has(category) ? 'all' : category;

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      const tag = document.activeElement?.tagName;
      if (e.key === '/' && tag && !['INPUT', 'TEXTAREA', 'SELECT'].includes(tag)) {
        e.preventDefault();
        searchRef.current?.focus();
        sectionRef.current?.scrollIntoView({ behavior: 'smooth' });
      }
      if (e.key === 'Escape' && document.activeElement === searchRef.current) {
        searchRef.current?.blur();
      }
    };
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, []);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    const list = patches.filter((p) => {
      const catMatch =
        effectiveCategory === 'all' || categoryOf(p) === effectiveCategory;
      const enabled = p.use !== false;
      const statusMatch =
        status === 'all' || (status === 'enabled' ? enabled : !enabled);
      const hay = [p.name, p.description, ...(p.dependencies || [])]
        .join(' ')
        .toLowerCase();
      return catMatch && statusMatch && (!q || hay.includes(q));
    });

    if (sort === 'enabled') {
      list.sort(
        (a, b) =>
          Number(b.use !== false) - Number(a.use !== false) ||
          a.name.localeCompare(b.name),
      );
    } else if (sort === 'disabled') {
      list.sort(
        (a, b) =>
          Number(a.use !== false) - Number(b.use !== false) ||
          a.name.localeCompare(b.name),
      );
    } else if (sort === 'options') {
      list.sort(
        (a, b) =>
          (b.options || []).length - (a.options || []).length ||
          a.name.localeCompare(b.name),
      );
    } else {
      list.sort((a, b) => a.name.localeCompare(b.name));
    }
    return list;
  }, [effectiveCategory, patches, query, sort, status]);

  const disabledCount = useMemo(
    () => patches.filter((p) => p.use === false).length,
    [patches],
  );

  const handleReset = () => {
    setQuery('');
    setCategory('all');
    setStatus('all');
    setSort('name');
  };

  return (
    <section className="section library-section" id="library" ref={sectionRef}>
      <div className="shell">
        <div className="section-head">
          <div>
            <p className="eyebrow">
              <span className="heading-emoji">🧩</span> 02 / LIVE PATCH EXPLORER
            </p>
            <h2>
              Choose your
              <br />
              <span className="gradient">ingredients.</span>
            </h2>
          </div>
          <p>
            The catalogue is generated from the repository manifest—not a
            manually maintained list. Search, filter, inspect dependencies,
            options and target builds.
          </p>
        </div>

        <div className="library">
          <div className="toolbar">
            <label className="search">
              <span>⌕</span>
              <input
                ref={searchRef}
                id="patch-search"
                type="search"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search patches, behaviour or keywords…"
                autoComplete="off"
              />
              <kbd>/</kbd>
            </label>
            <label>
              <span className="sr-only">Category</span>
              <select
                id="category-filter"
                value={effectiveCategory}
                onChange={(e) =>
                  setCategory(e.target.value as 'all' | CategoryId)
                }
              >
                <option value="all">
                  All categories{ready ? ` (${patches.length})` : ''}
                </option>
                {activeCategories.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.label} ({categoryCounts.get(c.id)})
                  </option>
                ))}
              </select>
            </label>
            <label>
              <span className="sr-only">Default state</span>
              <select
                id="status-filter"
                value={status}
                onChange={(e) => setStatus(e.target.value as StatusFilter)}
              >
                <option value="all">Any default state</option>
                <option value="enabled">Enabled by default</option>
                <option value="disabled">Disabled by default</option>
              </select>
            </label>
            <label>
              <span className="sr-only">Sort patches</span>
              <select
                id="sort-filter"
                value={sort}
                onChange={(e) => setSort(e.target.value as SortOption)}
              >
                <option value="name">Name A–Z</option>
                <option value="enabled">Enabled first</option>
                <option value="disabled">Disabled first</option>
                <option value="options">Most options</option>
              </select>
            </label>
          </div>

          <div className="library-meta">
            <div>
              <strong id="results-count" className="tabular-nums">
                {ready
                  ? `Showing ${filtered.length} of ${patches.length} patches`
                  : 'Loading patch inventory…'}
              </strong>
              <span id="results-context">
                {ready
                  ? `Manifest ${version} · ${disabledCount} disabled by default`
                  : 'Live manifest is the source of truth.'}
              </span>
            </div>
            <button id="reset-filters" type="button" onClick={handleReset}>
              Reset filters ↺
            </button>
          </div>

          <div
            className="pills"
            id="category-pills"
            aria-label="Quick category filters"
          >
            {ready && (
              <>
                <button
                  type="button"
                  className={`pill${effectiveCategory === 'all' ? ' active' : ''}`}
                  onClick={() => setCategory('all')}
                >
                  All {patches.length}
                </button>
                {activeCategories.map((c) => (
                  <button
                    key={c.id}
                    type="button"
                    className={`pill${effectiveCategory === c.id ? ' active' : ''}`}
                    onClick={() => setCategory(c.id)}
                  >
                    {c.label} {categoryCounts.get(c.id)}
                  </button>
                ))}
              </>
            )}
          </div>

          <div
            className="patch-grid"
            id="patch-grid"
            aria-live="polite"
            aria-busy={!ready}
          >
            {!ready ? (
              <>
                <div className="skeleton" />
                <div className="skeleton" />
                <div className="skeleton" />
              </>
            ) : filtered.length === 0 ? (
              <p className="empty">
                No patches match those filters. Try another search or reset the
                filters.
              </p>
            ) : (
              filtered.map((patch) => <PatchCard key={patch.name} patch={patch} />)
            )}
          </div>

          {syncState === 'fallback' && (
            <div className="catalogue-error" id="catalogue-error">
              <strong>
                Showing bundled repository snapshot ({version}). Live GitHub sync
                is currently unreachable.
              </strong>
              <p>
                Check your connection or open the source manifest directly.{' '}
                <button
                  type="button"
                  onClick={onRetry}
                  style={{
                    background: 'none',
                    border: 0,
                    padding: 0,
                    color: 'var(--cyan)',
                    fontWeight: 700,
                    textDecoration: 'underline',
                  }}
                >
                  Retry live sync
                </button>
              </p>
              <a href={MANIFEST_BLOB_URL} target="_blank" rel="noreferrer">
                Open patches-list.json ↗
              </a>
            </div>
          )}
        </div>
      </div>
    </section>
  );
}
