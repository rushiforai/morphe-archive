// Brings a lore entry from any source (a model, a file, a backup) into the shape the rest of the
// injector reads. Gives the same result as normalizeLoreEntry in the userscript's core-importer.js;
// test/parity.test.ts checks that.
import { TIMELINE_EVENT_TYPE } from '../defaults.ts';
import type { CallTerm, SummaryLevels } from '../types.ts';
import { cloneJson } from '../util.ts';
import { normalizeTimelineEvent } from './memory.ts';
import type { Entry } from './memory.ts';

function clampText(text: string, max: number): string {
  const clean = text.replace(/\s+/g, ' ').trim();
  if (clean.length <= max) {
    return clean;
  }
  return `${clean.slice(0, Math.max(0, max - 1)).trim()}…`;
}

export type Summary = Required<SummaryLevels>;

function normalizeSummaryValue(
  summary: string | SummaryLevels | undefined,
  name = '',
  state = '',
): Summary {
  const stateLine = state ? `${name}=${state}` : '';
  if (typeof summary === 'object') {
    const full = clampText(summary.full || summary.compact || summary.micro || '', 700);
    const compact = clampText(summary.compact || full, 180);
    const micro = clampText(summary.micro || stateLine || compact || name, 60);
    return { full, compact, micro };
  }
  const full = clampText(summary || '', 700);
  const compact = clampText(full || state || name, 180);
  const micro = clampText(stateLine || compact || name, 60);
  return { full, compact, micro };
}

function mergeText(a: string, b: string, max: number): string {
  if (!a) {
    return b;
  }
  if (!b || a.includes(b)) {
    return a;
  }
  return clampText(`${a} / ${b}`, max);
}

/** Joins two summaries level by level, keeping what the existing one says and adding what is new. */
export function mergeLoreSummary(
  existing: string | SummaryLevels | undefined,
  incoming: string | SummaryLevels | undefined,
  name?: string,
  state?: string,
): Summary {
  const ex = normalizeSummaryValue(existing, name, state);
  const inc = normalizeSummaryValue(incoming, name, state);
  return {
    full: mergeText(ex.full, inc.full, 700),
    compact: mergeText(ex.compact, inc.compact, 180),
    micro: inc.micro || ex.micro,
  };
}

/** The entry's call state by "from→to", built from its callState, call, and callDelta fields. */
function normalizeCallState(
  entry: Entry,
  turn: number,
): Record<string, string | CallTerm> | undefined {
  const out = cloneJson(entry.callState || {});
  for (const [key, term] of Object.entries(entry.call || {})) {
    const known = key in out ? out[key] : {};
    const state: CallTerm = typeof known === 'string' ? { currentTerm: known } : known;
    state.currentTerm = state.currentTerm || term;
    state.lastChangedTurn = state.lastChangedTurn || turn;
    out[key] = state;
  }
  for (const delta of entry.callDelta || []) {
    if (!delta.from || !delta.to || !delta.term) {
      continue;
    }
    out[`${delta.from}→${delta.to}`] = {
      currentTerm: delta.term,
      previousTerms: delta.prevTerm ? [delta.prevTerm] : [],
      tone: delta.tone || '',
      scope: delta.scope || 'scene',
      lastChangedTurn: delta.turnApprox || turn,
      confidence: delta.confidence ?? 0.75,
      reason: delta.reason || 'observed vocative change',
    };
  }
  return Object.keys(out).length ? out : undefined;
}

const joined = (...lists: Array<Array<string> | undefined>) =>
  lists.map((list) => (list || []).join(' '));

/** Returns a copy of the entry with its summary, inject text, search text, call state, timeline, and entities filled in. */
export function normalizeLoreEntry<T extends Entry>(
  entry: T,
  opts: { turn?: number; currentTurn?: number; now?: number } = {},
): T {
  let e: T = { ...entry };
  const turn = opts.turn || e.timeline?.eventTurn || e.eventTurn || 0;
  const type = (e.type || '').toLowerCase();
  if (type === TIMELINE_EVENT_TYPE) {
    e = normalizeTimelineEvent(e, { turn, currentTurn: opts.currentTurn || turn, now: opts.now });
  }
  const summary = normalizeSummaryValue(e.summary, e.name, e.state);
  e.summary = summary;
  e.inject = {
    ...e.inject,
    full: e.inject?.full || summary.full,
    compact: e.inject?.compact || summary.compact,
    micro: e.inject?.micro || summary.micro,
  };
  if (!e.embed_text) {
    const quote =
      type === 'key_quote'
        ? [e.speaker, e.quote, e.context, e.meaning, ...joined(e.recallTriggers, e.linkedLore)]
        : [];
    const temporal =
      type === TIMELINE_EVENT_TYPE
        ? [
            e.title,
            e.location,
            ...joined(e.actions, e.hooks, e.recallTriggers),
            e.when?.anchor,
            ...joined(e.linkedLore),
          ]
        : [];
    e.embed_text = clampText(
      [e.name, ...temporal, ...quote, ...joined(e.entities, e.triggers), summary.compact, e.state]
        .filter(Boolean)
        .join(' '),
      360,
    );
  }
  const callState = normalizeCallState(e, turn);
  if (callState) {
    e.callState = callState;
  }
  e.timeline = {
    ...e.timeline,
    eventTurn: e.timeline?.eventTurn || turn,
    relativeOrder: e.timeline?.relativeOrder || 'current',
    sceneLabel: e.timeline?.sceneLabel || '',
    observedRecency: e.timeline?.observedRecency || 'recent',
  };
  if (!e.entities) {
    const names = [
      ...(e.parties || []),
      ...(e.detail?.parties || []),
      e.speaker,
      ...(e.name || '').split(/[↔&]/).map((part) => part.trim()),
    ];
    e.entities = Array.from(new Set(names.filter((name): name is string => !!name)));
  }
  return e;
}

const union = (...lists: Array<Array<string> | undefined>) =>
  Array.from(new Set(lists.flatMap((list) => list || []).filter(Boolean)));

/**
 * Joins the entries a conversion's pieces gave that are one entity: the same name and kind, with
 * "relationship" and "rel", "promise" and "prom" counted as one. Lists are joined, summaries
 * merged level by level, the later piece's state wins, and each score is the higher one.
 * Entries without a name are dropped. As mergeImportedEntries in the userscript's importer.
 */
export function mergeImportedEntries(entries: Array<Entry>): Array<Entry> {
  const merged = new Map<string, Entry>();
  for (const raw of entries) {
    if (!raw.name) {
      continue;
    }
    const type = (raw.type || 'concept').toLowerCase();
    const key = `${type === 'relationship' ? 'rel' : type === 'promise' ? 'prom' : type}|${raw.name.trim().toLowerCase()}`;
    const existing = merged.get(key);
    if (!existing) {
      merged.set(key, cloneJson(raw));
      continue;
    }
    const state = raw.state || existing.state;
    existing.triggers = union(existing.triggers, raw.triggers);
    existing.entities = union(existing.entities, raw.entities);
    const signature = (event: { summary: string }) => event.summary.trim().toLowerCase();
    existing.eventHistory = [...(existing.eventHistory || []), ...(raw.eventHistory || [])].filter(
      (event, index, all) =>
        !!signature(event) &&
        all.findIndex((other) => signature(other) === signature(event)) === index,
    );
    existing.summary = mergeLoreSummary(existing.summary, raw.summary, existing.name, state);
    existing.inject = mergeLoreSummary(
      existing.inject,
      raw.inject || raw.summary,
      existing.name,
      state,
    );
    existing.embed_text = mergeText(existing.embed_text || '', raw.embed_text || '', 500);
    existing.state = state;
    existing.detail = { ...existing.detail, ...raw.detail };
    existing.callState = { ...existing.callState, ...raw.callState };
    existing.timeline = { ...existing.timeline, ...raw.timeline };
    for (const score of ['imp', 'sur', 'emo'] as const) {
      existing[score] = Math.max(existing[score] || 0, raw[score] || 0);
    }
  }
  return Array.from(merged.values());
}
