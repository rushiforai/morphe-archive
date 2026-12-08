import { useEffect, useMemo, useState } from 'react';
import {
  INITIAL_ROADMAP_IDEAS,
  ROADMAP_EFFORT_LABELS,
  ROADMAP_STAGES,
  ROADMAP_SUBSYSTEMS,
  type RoadmapEffort,
  type RoadmapIdea,
  type RoadmapStage,
  type RoadmapSubsystem,
} from '../data/roadmapIdeas';
import type { PatchEntry } from '../types/manifest';
import { readStorage, writeStorage } from '../utils/manifest';

const VOTES_KEY = 'glyphchemy.roadmap.votes.v1';
const STAGE_OVERRIDES_KEY = 'glyphchemy.roadmap.stages.v1';
const CUSTOM_IDEAS_KEY = 'glyphchemy.roadmap.custom.v1';

type ViewMode = 'grid' | 'board';
type RoadmapSort = 'votes' | 'quick-wins' | 'name' | 'custom';

interface RoadmapSectionProps {
  patches: PatchEntry[];
  onInspectPatch: (patchName: string) => void;
}

function loadJsonStorage<T>(key: string, fallback: T): T {
  const raw = readStorage(key);
  if (!raw) return fallback;
  try {
    return JSON.parse(raw) as T;
  } catch {
    return fallback;
  }
}

function subsystemLabel(id: RoadmapSubsystem): string {
  return ROADMAP_SUBSYSTEMS.find((s) => s.id === id)?.shortLabel ?? id;
}

function stageLabel(id: RoadmapStage): string {
  return ROADMAP_STAGES.find((s) => s.id === id)?.label ?? id;
}

interface IdeaCardProps {
  idea: RoadmapIdea;
  votes: number;
  voted: boolean;
  manifestNames: Set<string>;
  compact?: boolean;
  onToggleVote: (id: string) => void;
  onChangeStage: (id: string, next: RoadmapStage) => void;
  onInspectPatch: (patchName: string) => void;
  onDeleteCustom?: (id: string) => void;
}

function IdeaCard({
  idea,
  votes,
  voted,
  manifestNames,
  compact = false,
  onToggleVote,
  onChangeStage,
  onInspectPatch,
  onDeleteCustom,
}: IdeaCardProps) {
  const [open, setOpen] = useState(false);

  return (
    <article className={`roadmap-card${compact ? ' is-compact' : ''}`}>
      <div className="roadmap-card-head">
        <div className="roadmap-meta-line">
          <span className="roadmap-subsystem">{subsystemLabel(idea.subsystem)}</span>
          <span aria-hidden="true">·</span>
          <span className={`roadmap-effort effort-${idea.effort}`}>
            {ROADMAP_EFFORT_LABELS[idea.effort]}
          </span>
          {idea.quickWin && (
            <>
              <span aria-hidden="true">·</span>
              <span className="roadmap-quickwin">Quick win</span>
            </>
          )}
          {idea.userSubmitted && (
            <>
              <span aria-hidden="true">·</span>
              <span className="roadmap-custom-tag">Custom</span>
            </>
          )}
        </div>
        <button
          type="button"
          className={`roadmap-vote${voted ? ' is-voted' : ''}`}
          onClick={() => onToggleVote(idea.id)}
          aria-pressed={voted}
          aria-label={`${voted ? 'Remove upvote from' : 'Upvote'} ${idea.title} (${votes} votes)`}
        >
          <span aria-hidden="true">▲</span>
          <span className="tabular-nums">{votes}</span>
        </button>
      </div>

      <h3>{idea.title}</h3>
      <p className="roadmap-summary">{idea.summary}</p>

      {idea.buildsOn.length > 0 && (
        <div className="roadmap-refs" aria-label="Builds on existing patches">
          <span className="roadmap-ref-label">Builds on:</span>
          {idea.buildsOn.map((name) => {
            const exists = manifestNames.has(name.toLowerCase());
            return (
              <button
                key={name}
                type="button"
                className={`roadmap-ref-link${exists ? ' in-manifest' : ''}`}
                onClick={() => onInspectPatch(name)}
                title={
                  exists
                    ? `Inspect "${name}" in Patch Library`
                    : `Search "${name}" in Patch Library`
                }
              >
                {name} ↗
              </button>
            );
          })}
        </div>
      )}

      <div className="roadmap-card-foot">
        <label className="roadmap-stage-picker">
          <span className="sr-only">Move {idea.title} to stage</span>
          <select
            value={idea.stage}
            onChange={(e) => onChangeStage(idea.id, e.target.value as RoadmapStage)}
          >
            {ROADMAP_STAGES.map((st) => (
              <option key={st.id} value={st.id}>
                {st.label}
              </option>
            ))}
          </select>
        </label>

        <div className="roadmap-card-actions">
          {idea.hookNotes && (
            <button
              type="button"
              className="roadmap-note-toggle"
              aria-expanded={open}
              onClick={() => setOpen((prev) => !prev)}
            >
              {open ? 'Hide hook notes' : 'Hook notes'}
            </button>
          )}
          {idea.userSubmitted && onDeleteCustom && (
            <button
              type="button"
              className="roadmap-delete-btn"
              onClick={() => onDeleteCustom(idea.id)}
              aria-label={`Delete custom idea ${idea.title}`}
            >
              Delete
            </button>
          )}
        </div>
      </div>

      {open && idea.hookNotes && (
        <div className="roadmap-hook-notes">
          <strong>Implementation angle</strong>
          <p>{idea.hookNotes}</p>
        </div>
      )}
    </article>
  );
}

export function RoadmapSection({ patches, onInspectPatch }: RoadmapSectionProps) {
  const [votedIds, setVotedIds] = useState<string[]>(() =>
    loadJsonStorage<string[]>(VOTES_KEY, []),
  );
  const [stageOverrides, setStageOverrides] = useState<
    Partial<Record<string, RoadmapStage>>
  >(() => loadJsonStorage<Partial<Record<string, RoadmapStage>>>(STAGE_OVERRIDES_KEY, {}));
  const [customIdeas, setCustomIdeas] = useState<RoadmapIdea[]>(() =>
    loadJsonStorage<RoadmapIdea[]>(CUSTOM_IDEAS_KEY, []),
  );

  const [viewMode, setViewMode] = useState<ViewMode>('board');
  const [query, setQuery] = useState('');
  const [subsystem, setSubsystem] = useState<'all' | RoadmapSubsystem>('all');
  const [stageFilter, setStageFilter] = useState<'all' | RoadmapStage>('all');
  const [effortFilter, setEffortFilter] = useState<'all' | RoadmapEffort>('all');
  const [quickWinsOnly, setQuickWinsOnly] = useState(false);
  const [sort, setSort] = useState<RoadmapSort>('votes');

  const [composerOpen, setComposerOpen] = useState(false);
  const [draftTitle, setDraftTitle] = useState('');
  const [draftSummary, setDraftSummary] = useState('');
  const [draftSubsystem, setDraftSubsystem] = useState<RoadmapSubsystem>('typing');
  const [draftStage, setDraftStage] = useState<RoadmapStage>('backlog');
  const [draftEffort, setDraftEffort] = useState<RoadmapEffort>('medium');
  const [draftHookNotes, setDraftHookNotes] = useState('');
  const [draftBuildsOn, setDraftBuildsOn] = useState<string[]>([]);
  const [patchPickerValue, setPatchPickerValue] = useState('');
  const [statusMessage, setStatusMessage] = useState('');

  useEffect(() => {
    writeStorage(VOTES_KEY, JSON.stringify(votedIds));
  }, [votedIds]);

  useEffect(() => {
    writeStorage(STAGE_OVERRIDES_KEY, JSON.stringify(stageOverrides));
  }, [stageOverrides]);

  useEffect(() => {
    writeStorage(CUSTOM_IDEAS_KEY, JSON.stringify(customIdeas));
  }, [customIdeas]);

  useEffect(() => {
    if (!statusMessage) return;
    const id = window.setTimeout(() => setStatusMessage(''), 3000);
    return () => window.clearTimeout(id);
  }, [statusMessage]);

  const votedSet = useMemo(() => new Set(votedIds), [votedIds]);

  const manifestNames = useMemo(
    () => new Set(patches.map((p) => p.name.toLowerCase())),
    [patches],
  );

  const sortedManifestNames = useMemo(
    () => patches.map((p) => p.name).sort((a, b) => a.localeCompare(b)),
    [patches],
  );

  const allIdeas = useMemo<RoadmapIdea[]>(() => {
    const merged = [...customIdeas, ...INITIAL_ROADMAP_IDEAS];
    return merged.map((idea) => ({
      ...idea,
      stage: stageOverrides[idea.id] ?? idea.stage,
    }));
  }, [customIdeas, stageOverrides]);

  const voteCount = (idea: RoadmapIdea) =>
    idea.baseVotes + (votedSet.has(idea.id) ? 1 : 0);

  const subsystemCounts = useMemo(() => {
    const counts = new Map<RoadmapSubsystem, number>();
    allIdeas.forEach((i) => counts.set(i.subsystem, (counts.get(i.subsystem) ?? 0) + 1));
    return counts;
  }, [allIdeas]);

  const stageCounts = useMemo(() => {
    const counts = new Map<RoadmapStage, number>();
    allIdeas.forEach((i) => counts.set(i.stage, (counts.get(i.stage) ?? 0) + 1));
    return counts;
  }, [allIdeas]);

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    const list = allIdeas.filter((idea) => {
      if (subsystem !== 'all' && idea.subsystem !== subsystem) return false;
      if (viewMode === 'grid' && stageFilter !== 'all' && idea.stage !== stageFilter) {
        return false;
      }
      if (effortFilter !== 'all' && idea.effort !== effortFilter) return false;
      if (quickWinsOnly && !idea.quickWin) return false;
      if (!q) return true;
      const hay = [
        idea.title,
        idea.summary,
        idea.hookNotes,
        ...idea.buildsOn,
        subsystemLabel(idea.subsystem),
      ]
        .join(' ')
        .toLowerCase();
      return hay.includes(q);
    });

    const getVotes = (i: RoadmapIdea) => i.baseVotes + (votedSet.has(i.id) ? 1 : 0);
    if (sort === 'votes') {
      list.sort((a, b) => getVotes(b) - getVotes(a) || a.title.localeCompare(b.title));
    } else if (sort === 'quick-wins') {
      list.sort(
        (a, b) =>
          Number(Boolean(b.quickWin)) - Number(Boolean(a.quickWin)) ||
          Number(a.effort === 'quick-win' ? 0 : a.effort === 'medium' ? 1 : 2) -
            Number(b.effort === 'quick-win' ? 0 : b.effort === 'medium' ? 1 : 2) ||
          getVotes(b) - getVotes(a),
      );
    } else if (sort === 'custom') {
      list.sort(
        (a, b) =>
          Number(Boolean(b.userSubmitted)) - Number(Boolean(a.userSubmitted)) ||
          (b.createdAt ?? '').localeCompare(a.createdAt ?? '') ||
          getVotes(b) - getVotes(a),
      );
    } else {
      list.sort((a, b) => a.title.localeCompare(b.title));
    }
    return list;
  }, [
    allIdeas,
    effortFilter,
    query,
    quickWinsOnly,
    sort,
    stageFilter,
    subsystem,
    viewMode,
    votedSet,
  ]);

  const handleToggleVote = (id: string) => {
    setVotedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id],
    );
  };

  const handleChangeStage = (id: string, next: RoadmapStage) => {
    setStageOverrides((prev) => ({ ...prev, [id]: next }));
    setStatusMessage(`Moved idea to ${stageLabel(next)}.`);
  };

  const handleAddBuildsOn = (patchName: string) => {
    if (!patchName || draftBuildsOn.includes(patchName)) return;
    setDraftBuildsOn((prev) => [...prev, patchName]);
    setPatchPickerValue('');
  };

  const handleCreateIdea = (e: React.FormEvent) => {
    e.preventDefault();
    const title = draftTitle.trim();
    const summary = draftSummary.trim();
    if (!title || !summary) return;

    const newIdea: RoadmapIdea = {
      id: `custom-${Date.now()}`,
      title,
      summary,
      subsystem: draftSubsystem,
      stage: draftStage,
      effort: draftEffort,
      baseVotes: 0,
      buildsOn: draftBuildsOn,
      hookNotes: draftHookNotes.trim(),
      quickWin: draftEffort === 'quick-win',
      userSubmitted: true,
      createdAt: new Date().toISOString(),
    };

    setCustomIdeas((prev) => [newIdea, ...prev]);
    setVotedIds((prev) => [...prev, newIdea.id]);
    setDraftTitle('');
    setDraftSummary('');
    setDraftHookNotes('');
    setDraftBuildsOn([]);
    setDraftEffort('medium');
    setDraftStage('backlog');
    setComposerOpen(false);
    setStatusMessage(`Added "${title}" to your local roadmap.`);
  };

  const handleDeleteCustom = (id: string) => {
    setCustomIdeas((prev) => prev.filter((i) => i.id !== id));
    setVotedIds((prev) => prev.filter((v) => v !== id));
    setStageOverrides((prev) => {
      const next = { ...prev };
      delete next[id];
      return next;
    });
    setStatusMessage('Removed custom idea.');
  };

  const handleResetFilters = () => {
    setQuery('');
    setSubsystem('all');
    setStageFilter('all');
    setEffortFilter('all');
    setQuickWinsOnly(false);
    setSort('votes');
  };

  const handleCopyMarkdown = async () => {
    const lines: string[] = ['# GLYPHCHEMY Patch Roadmap', ''];
    ROADMAP_STAGES.forEach((st) => {
      const items = filtered.filter((i) => i.stage === st.id);
      if (items.length === 0) return;
      lines.push(`## ${st.label} (${items.length})`);
      items.forEach((i) => {
        const refs = i.buildsOn.length ? ` — builds on: ${i.buildsOn.join(', ')}` : '';
        lines.push(
          `- [ ] **${i.title}** (${subsystemLabel(i.subsystem)}, ${ROADMAP_EFFORT_LABELS[i.effort]}, ▲${voteCount(i)})${refs}  `,
        );
        lines.push(`  ${i.summary}`);
      });
      lines.push('');
    });
    try {
      await navigator.clipboard.writeText(lines.join('\n'));
      setStatusMessage('Copied Markdown roadmap to clipboard.');
    } catch {
      setStatusMessage('Clipboard unavailable in this browser context.');
    }
  };

  const handleExportJson = () => {
    const payload = {
      exportedAt: new Date().toISOString(),
      ideas: filtered.map((i) => ({
        ...i,
        votes: voteCount(i),
        upvotedByMe: votedSet.has(i.id),
      })),
    };
    const blob = new Blob([JSON.stringify(payload, null, 2)], {
      type: 'application/json',
    });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'glyphchemy-roadmap.json';
    a.click();
    URL.revokeObjectURL(url);
    setStatusMessage('Downloaded glyphchemy-roadmap.json.');
  };

  const hasLocalEdits =
    votedIds.length > 0 ||
    Object.keys(stageOverrides).length > 0 ||
    customIdeas.length > 0;

  const handleResetLocalEdits = () => {
    setVotedIds([]);
    setStageOverrides({});
    setCustomIdeas([]);
    setStatusMessage('Reset local votes, stages, and custom ideas.');
  };

  return (
    <section className="section roadmap-section" id="roadmap">
      <div className="shell">
        <div className="section-head">
          <div>
            <p className="eyebrow">
              <span className="heading-emoji">🗺️</span> 04 / PATCH ROADMAP &amp; IDEA BOARD
            </p>
            <h2>
              Shape the next
              <br />
              <span className="gradient">batch of patches.</span>
            </h2>
          </div>
          <p>
            An interactive board of {allIdeas.length} Gboard patch concepts mapped to
            existing GLYPHCHEMY hooks. Upvote favorites, move cards across stages, link
            live manifest patches, or propose your own—saved locally in this browser.
          </p>
        </div>

        <div className="roadmap-summary-strip" aria-label="Roadmap stage summary">
          {ROADMAP_STAGES.map((st) => (
            <button
              key={st.id}
              type="button"
              className={`roadmap-kpi${
                viewMode === 'grid' && stageFilter === st.id ? ' is-active' : ''
              }`}
              onClick={() => {
                setViewMode('grid');
                setStageFilter((prev) => (prev === st.id ? 'all' : st.id));
              }}
            >
              <small>{st.label}</small>
              <strong className="tabular-nums">{stageCounts.get(st.id) ?? 0}</strong>
              <span>{st.description}</span>
            </button>
          ))}
        </div>

        <div className="library roadmap-shell">
          <div className="roadmap-top-bar">
            <div className="roadmap-view-switch" role="group" aria-label="View layout">
              <button
                type="button"
                className={viewMode === 'board' ? 'active' : undefined}
                onClick={() => setViewMode('board')}
              >
                Board view
              </button>
              <button
                type="button"
                className={viewMode === 'grid' ? 'active' : undefined}
                onClick={() => setViewMode('grid')}
              >
                Grid view
              </button>
            </div>

            <div className="roadmap-top-actions">
              <button
                type="button"
                className={`roadmap-btn${quickWinsOnly ? ' is-active' : ''}`}
                aria-pressed={quickWinsOnly}
                onClick={() => setQuickWinsOnly((prev) => !prev)}
              >
                Quick wins only
              </button>
              <button
                type="button"
                className="roadmap-btn"
                onClick={() => void handleCopyMarkdown()}
              >
                Copy Markdown
              </button>
              <button type="button" className="roadmap-btn" onClick={handleExportJson}>
                Export JSON
              </button>
              <button
                type="button"
                className="roadmap-btn is-primary"
                aria-expanded={composerOpen}
                onClick={() => setComposerOpen((prev) => !prev)}
              >
                {composerOpen ? 'Close composer' : 'Propose idea'}
              </button>
            </div>
          </div>

          {composerOpen && (
            <form className="roadmap-composer" onSubmit={handleCreateIdea}>
              <div className="roadmap-composer-head">
                <strong>Propose a new Gboard patch idea</strong>
                <span>Stored in your browser and included in exports.</span>
              </div>
              <div className="roadmap-composer-grid">
                <label className="span-2">
                  <span>Patch title</span>
                  <input
                    type="text"
                    required
                    maxLength={80}
                    value={draftTitle}
                    onChange={(e) => setDraftTitle(e.target.value)}
                    placeholder="e.g. Hold-Spacebar Emoji Search"
                  />
                </label>
                <label>
                  <span>Subsystem</span>
                  <select
                    value={draftSubsystem}
                    onChange={(e) =>
                      setDraftSubsystem(e.target.value as RoadmapSubsystem)
                    }
                  >
                    {ROADMAP_SUBSYSTEMS.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.label}
                      </option>
                    ))}
                  </select>
                </label>
                <label>
                  <span>Stage</span>
                  <select
                    value={draftStage}
                    onChange={(e) => setDraftStage(e.target.value as RoadmapStage)}
                  >
                    {ROADMAP_STAGES.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.label}
                      </option>
                    ))}
                  </select>
                </label>
                <label>
                  <span>Estimated effort</span>
                  <select
                    value={draftEffort}
                    onChange={(e) => setDraftEffort(e.target.value as RoadmapEffort)}
                  >
                    <option value="quick-win">Quick win</option>
                    <option value="medium">Medium</option>
                    <option value="deep-hook">Deep hook</option>
                  </select>
                </label>
                <label>
                  <span>Builds on manifest patch (optional)</span>
                  <select
                    value={patchPickerValue}
                    onChange={(e) => handleAddBuildsOn(e.target.value)}
                  >
                    <option value="">Select existing patch…</option>
                    {sortedManifestNames.map((name) => (
                      <option key={name} value={name}>
                        {name}
                      </option>
                    ))}
                  </select>
                </label>
                {draftBuildsOn.length > 0 && (
                  <div className="roadmap-selected-refs span-2">
                    {draftBuildsOn.map((name) => (
                      <button
                        key={name}
                        type="button"
                        onClick={() =>
                          setDraftBuildsOn((prev) => prev.filter((item) => item !== name))
                        }
                        title={`Remove ${name}`}
                      >
                        {name} ×
                      </button>
                    ))}
                  </div>
                )}
                <label className="span-2">
                  <span>Behavior &amp; user value</span>
                  <textarea
                    required
                    rows={2}
                    maxLength={400}
                    value={draftSummary}
                    onChange={(e) => setDraftSummary(e.target.value)}
                    placeholder="Describe what changes when typing and why it feels intuitive…"
                  />
                </label>
                <label className="span-2">
                  <span>Hook / implementation notes (optional)</span>
                  <input
                    type="text"
                    maxLength={240}
                    value={draftHookNotes}
                    onChange={(e) => setDraftHookNotes(e.target.value)}
                    placeholder="e.g. Reuses InputConnection bridge or suggestion-strip view hook…"
                  />
                </label>
              </div>
              <div className="roadmap-composer-foot">
                <button
                  type="button"
                  className="roadmap-btn"
                  onClick={() => setComposerOpen(false)}
                >
                  Cancel
                </button>
                <button type="submit" className="roadmap-btn is-primary">
                  Save idea
                </button>
              </div>
            </form>
          )}

          <div className="toolbar roadmap-toolbar">
            <label className="search">
              <span>⌕</span>
              <input
                type="search"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder="Search ideas, hooks, or related patches…"
                autoComplete="off"
              />
            </label>
            <label>
              <span className="sr-only">Effort</span>
              <select
                value={effortFilter}
                onChange={(e) =>
                  setEffortFilter(e.target.value as 'all' | RoadmapEffort)
                }
              >
                <option value="all">Any effort</option>
                <option value="quick-win">Quick win</option>
                <option value="medium">Medium</option>
                <option value="deep-hook">Deep hook</option>
              </select>
            </label>
            {viewMode === 'grid' ? (
              <label>
                <span className="sr-only">Stage</span>
                <select
                  value={stageFilter}
                  onChange={(e) =>
                    setStageFilter(e.target.value as 'all' | RoadmapStage)
                  }
                >
                  <option value="all">All stages</option>
                  {ROADMAP_STAGES.map((st) => (
                    <option key={st.id} value={st.id}>
                      {st.label} ({stageCounts.get(st.id) ?? 0})
                    </option>
                  ))}
                </select>
              </label>
            ) : (
              <label>
                <span className="sr-only">Subsystem</span>
                <select
                  value={subsystem}
                  onChange={(e) =>
                    setSubsystem(e.target.value as 'all' | RoadmapSubsystem)
                  }
                >
                  <option value="all">All subsystems ({allIdeas.length})</option>
                  {ROADMAP_SUBSYSTEMS.map((s) => (
                    <option key={s.id} value={s.id}>
                      {s.label} ({subsystemCounts.get(s.id) ?? 0})
                    </option>
                  ))}
                </select>
              </label>
            )}
            <label>
              <span className="sr-only">Sort ideas</span>
              <select
                value={sort}
                onChange={(e) => setSort(e.target.value as RoadmapSort)}
              >
                <option value="votes">Most voted</option>
                <option value="quick-wins">Quick wins first</option>
                <option value="name">Name A–Z</option>
                <option value="custom">Custom first</option>
              </select>
            </label>
          </div>

          <div className="library-meta">
            <div>
              <strong className="tabular-nums">
                Showing {filtered.length} of {allIdeas.length} patch ideas
              </strong>
              <span role="status" aria-live="polite">
                {statusMessage ||
                  `${votedIds.length} upvoted by you · ${customIdeas.length} custom added`}
              </span>
            </div>
            <div className="roadmap-meta-actions">
              <button type="button" onClick={handleResetFilters}>
                Reset filters ↺
              </button>
              {hasLocalEdits && (
                <button
                  type="button"
                  className="roadmap-reset-local"
                  onClick={handleResetLocalEdits}
                >
                  Reset local board
                </button>
              )}
            </div>
          </div>

          <div className="pills" aria-label="Subsystem filters">
            <button
              type="button"
              className={`pill${subsystem === 'all' ? ' active' : ''}`}
              onClick={() => setSubsystem('all')}
            >
              All {allIdeas.length}
            </button>
            {ROADMAP_SUBSYSTEMS.map((s) => (
              <button
                key={s.id}
                type="button"
                className={`pill${subsystem === s.id ? ' active' : ''}`}
                onClick={() => setSubsystem(s.id)}
              >
                {s.label} {subsystemCounts.get(s.id) ?? 0}
              </button>
            ))}
          </div>

          {filtered.length === 0 ? (
            <p className="empty">
              No roadmap ideas match those filters. Try another search or reset filters.
            </p>
          ) : viewMode === 'grid' ? (
            <div className="patch-grid" aria-live="polite">
              {filtered.map((idea) => (
                <IdeaCard
                  key={idea.id}
                  idea={idea}
                  votes={voteCount(idea)}
                  voted={votedSet.has(idea.id)}
                  manifestNames={manifestNames}
                  onToggleVote={handleToggleVote}
                  onChangeStage={handleChangeStage}
                  onInspectPatch={onInspectPatch}
                  onDeleteCustom={handleDeleteCustom}
                />
              ))}
            </div>
          ) : (
            <div className="roadmap-board" aria-live="polite">
              {ROADMAP_STAGES.map((st) => {
                const columnItems = filtered.filter((i) => i.stage === st.id);
                return (
                  <div key={st.id} className="roadmap-column">
                    <div className="roadmap-column-head">
                      <div>
                        <strong>{st.label}</strong>
                        <small>{st.description}</small>
                      </div>
                      <span className="tabular-nums">{columnItems.length}</span>
                    </div>
                    <div className="roadmap-column-list">
                      {columnItems.length === 0 ? (
                        <p className="roadmap-column-empty">No matching ideas here.</p>
                      ) : (
                        columnItems.map((idea) => (
                          <IdeaCard
                            key={idea.id}
                            idea={idea}
                            votes={voteCount(idea)}
                            voted={votedSet.has(idea.id)}
                            manifestNames={manifestNames}
                            compact
                            onToggleVote={handleToggleVote}
                            onChangeStage={handleChangeStage}
                            onInspectPatch={onInspectPatch}
                            onDeleteCustom={handleDeleteCustom}
                          />
                        ))
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          )}

          <p className="privacy-note">
            Votes, stage moves, and custom ideas are saved only in this browser’s local
            storage. Click any referenced patch name under “Builds on” to jump straight
            to it in the live Patch Library.
          </p>
        </div>
      </div>
    </section>
  );
}
