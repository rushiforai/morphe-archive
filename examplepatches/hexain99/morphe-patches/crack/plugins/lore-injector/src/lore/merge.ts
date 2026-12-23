// Merging what a model extracted from a chat into the chat's lore pack. The rules are the
// userscript's (mergeExtractedData and the patch operations around it): which stored entry an
// incoming one updates, which fields win, what an anchored entry keeps, and when a long event
// history is split off. Everything here is synchronous, so a merge is never seen half done.
import { mergeLoreSummary, normalizeLoreEntry } from '../core/lore.ts';
import { normalizeTemporalGraph, stableTimelineEventId } from '../core/memory.ts';
import type { Entry } from '../core/memory.ts';
import { readExtractItem } from '../core/read-entry.ts';
import type { ExtractItem, PatchItem } from '../core/read-entry.ts';
import { TIMELINE_EVENT_TYPE } from '../defaults.ts';
import { createSnapshot, invalidateEntryEmbeddings, saveEntryVersion } from '../store/history.ts';
import { updatePackCount } from '../store/packs.ts';
import type { Store } from '../store/store.ts';
import type {
  ArcPhase,
  CallChange,
  EmbeddingRow,
  HistoryEvent,
  LoreEntry,
  NewLoreEntry,
  SummaryLevels,
} from '../types.ts';
import { cloneJson, pick } from '../util.ts';
import { isRecord } from '../../../lib/util.ts';
import type { ChatState } from './chat-state.ts';
import { recordEncounter } from './encounters.ts';

const CONTRADICTIONS = 'lore-contradictions';
const MAX_CONTRADICTIONS = 50;
const MAX_HISTORY = 30;
/** How many of the oldest events move to an archive entry when a history passes MAX_HISTORY. */
const SHARD_SIZE = 20;
/** The least similarity at which an incoming entry updates a stored one with another name. */
const SAME_ENTRY_SCORE = 60;

export interface MergeContext {
  store: Store;
  state: ChatState;
  chatKey: string;
  /** The pack the entries go to. */
  packName: string;
  now(): number;
}

// region Reading a model's answer

const ITEM_LIST_KEYS = [
  'entries',
  'items',
  'patches',
  'events',
  'lore',
  'lores',
  'memories',
  'results',
];

/** One item of a model's answer before its fields are read. */
type RawItem = Record<string, unknown>;

/** A model's parsed answer in one of the shapes an extraction comes in. */
export type ExtractAnswer = Array<unknown> | Record<string, unknown>;

function isExtractItem(item: unknown): item is RawItem {
  if (!isRecord(item)) {
    return false;
  }
  return (
    item.op === 'patch' ||
    item.op === 'add' ||
    isRecord(item.entry) ||
    !!(item.name || item.title || item.type || item.summary || item.keywords || item.content)
  );
}

/** The items of a model's answer as it wrote them, whichever of the shapes models use it came in. */
export function rawExtractItems(answer: unknown): Array<unknown> {
  if (Array.isArray(answer)) {
    return answer;
  }
  if (!isRecord(answer)) {
    return [];
  }
  for (const key of ITEM_LIST_KEYS) {
    const list = answer[key];
    if (Array.isArray(list)) {
      return list;
    }
  }
  for (const key of ['data', 'output']) {
    const nested = rawExtractItems(answer[key]);
    if (nested.length) {
      return nested;
    }
  }
  return isExtractItem(answer) ? [answer] : [];
}

/** The items of a model's answer, typed. What cannot be read as an item is left out. */
export function normalizeExtractItems(answer: ExtractAnswer): Array<ExtractItem> {
  return rawExtractItems(answer)
    .map(readExtractItem)
    .filter((item) => item !== undefined);
}

/** Whether a parsed answer is one of the shapes normalizeExtractItems reads, even an empty one. */
export function isRecognizedExtractResponse(value: unknown): value is ExtractAnswer {
  if (Array.isArray(value)) {
    return true;
  }
  if (!isRecord(value)) {
    return false;
  }
  if ([...ITEM_LIST_KEYS, 'timeline_events'].some((key) => Array.isArray(value[key]))) {
    return true;
  }
  if (isExtractItem(value)) {
    return true;
  }
  return ['data', 'output'].some((key) => isRecognizedExtractResponse(value[key]));
}

// region Comparing entries

const normKey = (value: string | undefined) =>
  (value || '').trim().toLowerCase().replace(/\s+/g, '');

function overlap(a: Array<string> | undefined, b: Array<string> | undefined): number {
  const right = new Set((b || []).map(normKey).filter(Boolean));
  return [...new Set((a || []).map(normKey).filter(Boolean))].filter((key) => right.has(key))
    .length;
}

const BOOKKEEPING_FIELDS = new Set([
  'id',
  'ts',
  'lastUpdated',
  'lastMigrationAt',
  'localMigrationVersion',
  'migratedFromVersion',
  'gateScore',
]);

function stableForCompare(value: unknown): unknown {
  if (Array.isArray(value)) {
    return value.map(stableForCompare);
  }
  if (!isRecord(value)) {
    return value;
  }
  const out: Record<string, unknown> = {};
  Object.keys(value)
    .sort()
    .forEach((key) => {
      if (!BOOKKEEPING_FIELDS.has(key) && !key.startsWith('_')) {
        out[key] = stableForCompare(value[key]);
      }
    });
  return out;
}

/** The entry's content as a string, without timestamps and other bookkeeping: equal when a merge changed nothing. */
function entryContentSignature(entry: Entry): string {
  return JSON.stringify(stableForCompare(entry));
}

/** Who an entry is between. A relationship without parties names them: "A↔B" or "A&B". */
function partiesOf(entry: Pick<Entry, 'parties' | 'entities' | 'detail' | 'name'>): Array<string> {
  const parties = entry.parties || entry.entities || entry.detail?.parties || [];
  if (parties.length >= 2 || !entry.name) {
    return parties;
  }
  const separator = entry.name.includes('↔') ? '↔' : entry.name.includes('&') ? '&' : '';
  if (!separator) {
    return parties;
  }
  return entry.name
    .split(separator)
    .map((part) => part.trim())
    .filter(Boolean);
}

const isRelationship = (type: string | undefined) => type === 'rel' || type === 'relationship';
const isPromise = (type: string | undefined) => type === 'prom' || type === 'promise';

function sameKind(a: string, b: string): boolean {
  return a === b || (isRelationship(a) && isRelationship(b)) || (isPromise(a) && isPromise(b));
}

const inPack = (ctx: MergeContext) =>
  ctx.store.db.entries.filter((entry) => entry.packName === ctx.packName);

/** The stored entry that an incoming one is about, found by ID or by how much the two share. */
function findExistingForIncoming(ctx: MergeContext, incoming: Entry): LoreEntry | null {
  if (!incoming.name) {
    return null;
  }
  if (incoming.id != null) {
    const byId = ctx.store.db.entries.get(incoming.id);
    if (byId && byId.packName === ctx.packName) {
      return byId;
    }
  }
  if (incoming.type === TIMELINE_EVENT_TYPE) {
    return null;
  }
  const name = normKey(incoming.name);
  const type = normKey(incoming.type);
  const entities = incoming.entities || incoming.parties || incoming.detail?.parties;
  const parties = partiesOf(incoming).map(normKey).sort().join('|');
  let best: LoreEntry | null = null;
  let bestScore = 0;
  for (const candidate of inPack(ctx)) {
    if (candidate.type === TIMELINE_EVENT_TYPE || !sameKind(type, normKey(candidate.type))) {
      continue;
    }
    const candidateName = normKey(candidate.name);
    let score = 0;
    if (candidateName === name) {
      score += 100;
    }
    const candidateParties = partiesOf(candidate).map(normKey).sort().join('|');
    if (parties && parties === candidateParties) {
      score += 90;
    }
    score += 30 * overlap(incoming.triggers, candidate.triggers);
    score +=
      20 * overlap(entities, candidate.entities || candidate.parties || candidate.detail?.parties);
    if (name && (candidateName.includes(name) || name.includes(candidateName))) {
      score += 25;
    }
    if (score > bestScore) {
      bestScore = score;
      best = candidate;
    }
  }
  return bestScore >= SAME_ENTRY_SCORE ? best : null;
}

// region Merging fields

type CallStates = NonNullable<Entry['callState']>;

function mergeArrayUnique(
  a: Array<string> | undefined,
  b: Array<string> | undefined,
): Array<string> {
  return Array.from(new Set([...(a || []), ...(b || [])].filter(Boolean)));
}

function mergeCallState(existing: CallStates | undefined, incoming: CallStates): CallStates {
  const base = cloneJson(existing || {});
  for (const [key, value] of Object.entries(incoming)) {
    const known = key in base ? base[key] : undefined;
    base[key] =
      typeof known === 'object' && typeof value === 'object' ? { ...known, ...value } : value;
  }
  return base;
}

function mergeInject(
  existing: SummaryLevels | undefined,
  incoming: SummaryLevels,
  name: string,
  state: string | undefined,
): SummaryLevels {
  // An entry without injected text merges as one whose levels are all empty, not as one without a summary.
  const merged = mergeLoreSummary(existing || {}, incoming, name, state);
  return {
    full: merged.full,
    compact: merged.compact,
    micro: incoming.micro || existing?.micro || '',
  };
}

const recentEvents = (events: Array<HistoryEvent>, count: number, length?: number) =>
  events.slice(-count).map((event) => `t${event.turn}:${event.summary.slice(0, length)}`);

/** Puts the two newest events after the entry's injected text, replacing the ones put there before. */
function refreshRecentEvents(entry: Entry): void {
  if (!entry.inject) {
    return;
  }
  const base = (entry.inject.full || '').split(' | 최근:')[0];
  const recent = recentEvents(entry.eventHistory || [], 2, 40).join('|');
  entry.inject.full = recent ? `${base} | 최근:${recent}` : base;
}

/** The entry's call history with the complete changes added, cut to the newest MAX_HISTORY. */
function withCallHistory(
  entry: Entry,
  changes: Array<CallChange>,
  turnOf: (change: CallChange) => number | undefined,
  ctx: MergeContext,
): Array<CallChange> {
  const history = entry.callHistory || [];
  for (const change of changes) {
    if (!change.from || !change.to || !change.term) {
      continue;
    }
    history.push({
      turn: turnOf(change) || ctx.state.turn(ctx.chatKey),
      from: change.from,
      to: change.to,
      term: change.term,
      prevTerm: change.prevTerm || null,
      ts: ctx.now(),
    });
  }
  return history.slice(-MAX_HISTORY);
}

/** The entry's events, with those whose summary it does not have yet added, sorted by turn. */
function withEvents(
  entry: Entry,
  events: Array<HistoryEvent>,
  ctx: MergeContext,
): Array<HistoryEvent> {
  const history = entry.eventHistory || [];
  for (const event of events) {
    const summary = event.summary.trim();
    if (!summary || history.some((known) => known.summary === summary)) {
      continue;
    }
    history.push({
      turn: event.turn || ctx.state.turn(ctx.chatKey),
      summary,
      imp: event.imp || 5,
      emo: event.emo || 5,
      ts: ctx.now(),
    });
  }
  return history.sort((a, b) => (a.turn || 0) - (b.turn || 0));
}

function mergeArc(
  known: Array<ArcPhase> = [],
  incoming: Array<ArcPhase>,
  same: (a: ArcPhase, b: ArcPhase) => boolean,
): Array<ArcPhase> {
  for (const phase of incoming) {
    const match = known.find((item) => same(item, phase));
    if (match) {
      Object.assign(match, phase);
    } else {
      known.push(phase);
    }
  }
  return known;
}

/** The entry that takes over the oldest events of a history that grew too long. */
function shardOf(
  entry: LoreEntry,
  oldEvents: Array<HistoryEvent>,
  ctx: MergeContext,
): NewLoreEntry {
  const firstTurn = oldEvents[0].turn || 0;
  const lastTurn = oldEvents[oldEvents.length - 1].turn || 0;
  const now = ctx.now();
  return {
    name: `${entry.name} [과거 t${firstTurn}~t${lastTurn}]`,
    type: entry.type,
    packName: entry.packName,
    project: entry.project || '',
    enabled: true,
    triggers: [...(entry.triggers || [])],
    embed_text: entry.embed_text,
    rootId: entry.rootId || entry.id,
    isCurrentArc: false,
    eventHistory: oldEvents,
    inject: {
      full: `${entry.name}[과거사] ${recentEvents(oldEvents, 2, 40).join('|')}`,
      compact: `${entry.name}[과거 ${oldEvents.length}건]`,
      micro: `${entry.name}=과거`,
    },
    state: '과거사',
    summary: {
      full: `${entry.name} 과거 이벤트 ${oldEvents.length}건: ${recentEvents(oldEvents, 3).join(' / ')}`,
      compact: `${entry.name} 과거 이벤트 ${oldEvents.length}건`,
      micro: `${entry.name}=과거`,
    },
    timeline: {
      eventTurn: lastTurn,
      relativeOrder: 'past',
      sceneLabel: 'archived shard',
      observedRecency: 'old',
    },
    entities: entry.entities || entry.parties || entry.detail?.parties || [],
    source: 'shard_split',
    src: 'sh',
    ts: now,
    lastUpdated: now,
    imp: entry.imp,
    emo: entry.emo,
    sur: entry.sur,
    gs: entry.gs,
  };
}

/** A relationship or promise whose status a model reported differently from what was stored. */
export interface Contradiction {
  name: string;
  type: string | undefined;
  oldStatus: string;
  newStatus: string;
  turn: number;
  time: number;
}

/** Every chat's contradictions, newest first. The userscript keeps one log for all chats. */
export const contradictions = (store: Store): Array<Contradiction> =>
  store.values.get<Array<Contradiction>>(CONTRADICTIONS, []);

export function clearContradictions(store: Store): void {
  store.values.delete(CONTRADICTIONS);
}

function logContradiction(
  ctx: MergeContext,
  incoming: LoreEntry | (Entry & { name: string }),
  oldStatus: string,
  newStatus: string,
): void {
  const log = contradictions(ctx.store);
  const item: Contradiction = {
    name: incoming.name,
    type: incoming.type,
    oldStatus,
    newStatus,
    turn: ctx.state.turn(ctx.chatKey),
    time: ctx.now(),
  };
  ctx.store.values.set(CONTRADICTIONS, [item, ...log].slice(0, MAX_CONTRADICTIONS));
}

/** Stores a changed entry. Its version before the change is kept, and its vectors are dropped as out of date. */
function commit(ctx: MergeContext, before: LoreEntry, after: LoreEntry, reason: string): void {
  const { db } = ctx.store;
  saveEntryVersion(db, before, reason, ctx.now());
  invalidateEntryEmbeddings(db, before.id);
  db.entries.put(after);
}

const graphContext = (ctx: MergeContext) => ({
  currentTurn: ctx.state.turn(ctx.chatKey),
  sceneId: ctx.chatKey,
  now: ctx.now(),
});

// region Patch operations

/** The lists of a scene memory that a merge or a patch only ever adds to. */
const SCENE_LISTS = ['participants', 'hooks', 'recallTriggers', 'linkedLore', 'actions'] as const;

/** Applies {"op":"patch"} to the entry it names. Resolves to 1 when the entry changed. */
function applyExtractPatchOp(ctx: MergeContext, op: PatchItem): number {
  const stored = ctx.store.db.entries.get(op.id);
  if (!stored || stored.packName !== ctx.packName) {
    return 0;
  }
  let entry = cloneJson(stored);
  const before = entryContentSignature(entry);
  // An anchored entry is the user's wording: a patch may only add to its lists.
  const set: Entry = entry.anchor ? {} : op.set;
  const { append } = op;

  if (set.state !== undefined) {
    entry.state = set.state;
  }
  if (set.cond !== undefined) {
    entry.cond = set.cond;
  }
  if (set.summary) {
    entry.summary = mergeLoreSummary(
      entry.summary,
      set.summary,
      entry.name,
      set.state || entry.state,
    );
  }
  if (set.inject) {
    entry.inject = mergeInject(entry.inject, set.inject, entry.name, set.state || entry.state);
  }
  if (set.callState) {
    entry.callState = mergeCallState(entry.callState, set.callState);
  }
  if (set.timeline) {
    entry.timeline = { ...entry.timeline, ...set.timeline };
  }
  if (set.entities) {
    entry.entities = mergeArrayUnique(entry.entities, set.entities);
  }
  if (set.detail) {
    entry.detail = { ...entry.detail, ...set.detail };
  }
  if (append.triggers?.length) {
    entry.triggers = mergeArrayUnique(entry.triggers, append.triggers);
  }
  if (append.eventHistory?.length) {
    entry.eventHistory = withEvents(entry, append.eventHistory, ctx).slice(-MAX_HISTORY);
  }
  if (append.callHistory?.length) {
    entry.callHistory = withCallHistory(entry, append.callHistory, (change) => change.turn, ctx);
  }
  entry.lastUpdated = ctx.now();
  entry = normalizeTemporalGraph(entry, graphContext(ctx));
  if (entryContentSignature(entry) === before) {
    return 0;
  }
  commit(ctx, stored, entry, 'extract_patch');
  return 1;
}

/** Applies {"op":"patch"} to the scene memory it names. Resolves to 1 when it changed. */
export function applyTemporalPatchOp(ctx: MergeContext, op: PatchItem): number {
  const stored = ctx.store.db.entries.get(op.id);
  if (!stored || stored.packName !== ctx.packName || stored.type !== TIMELINE_EVENT_TYPE) {
    return 0;
  }
  let entry = cloneJson(stored);
  const before = entryContentSignature(entry);
  const { set, append } = op;

  if (set.title !== undefined) {
    entry.title = set.title;
  }
  if (set.name !== undefined) {
    entry.name = set.name;
  }
  if (set.when) {
    entry.when = { ...entry.when, ...set.when };
  }
  if (set.location !== undefined) {
    entry.location = set.location;
  }
  if (set.summary) {
    entry.summary = mergeLoreSummary(entry.summary, set.summary, entry.name, undefined);
  }
  for (const key of SCENE_LISTS) {
    if (append[key]?.length) {
      entry[key] = mergeArrayUnique(entry[key], append[key]);
    }
  }
  if (append.recallTriggers?.length) {
    entry.triggers = mergeArrayUnique(entry.triggers, append.recallTriggers);
  }
  entry.lastUpdated = ctx.now();
  entry = normalizeTemporalGraph(entry, graphContext(ctx));
  if (entryContentSignature(entry) === before) {
    return 0;
  }
  commit(ctx, stored, entry, 'temporal_patch');
  return 1;
}

// region Whole entries

function findStoredTimelineEvent(ctx: MergeContext, incoming: Entry): LoreEntry | undefined {
  const events = inPack(ctx).filter((entry) => entry.type === TIMELINE_EVENT_TYPE);
  // Normalizing gave the incoming event its ID; a stored event from an older version may have none.
  const eventId = incoming.eventId;
  const byId = eventId
    ? events.find((entry) => stableTimelineEventId(entry) === eventId)
    : undefined;
  if (byId) {
    return byId;
  }
  const anchor = incoming.when?.anchor;
  return events.find(
    (entry) => entry.name === incoming.name && (!anchor || entry.when?.anchor === anchor),
  );
}

/** The fields an anchored entry keeps whatever the model says about it. */
const ANCHORED_FIELDS = [
  'summary',
  'state',
  'detail',
  'call',
  'callState',
  'callHistory',
  'inject',
  'timeline',
  'entities',
  'cond',
  'imp',
  'sur',
  'emo',
  'gs',
  'arc',
] as const;

function mergeDetail(entry: LoreEntry, incoming: Entry): void {
  const detail = incoming.detail;
  const state = incoming.state || entry.state;
  if (incoming.type === 'relationship' || incoming.type === 'promise') {
    if (incoming.summary) {
      entry.summary = mergeLoreSummary(entry.summary, incoming.summary, entry.name, state);
    }
    if (!detail) {
      return;
    }
    const known = entry.detail || {};
    entry.detail = known;
    if (detail.current_status !== undefined) {
      known.current_status = detail.current_status;
    }
    if (detail.status !== undefined) {
      known.status = detail.status;
    }
    if (detail.parties) {
      known.parties = detail.parties;
    }
    if (detail.condition !== undefined) {
      known.condition = detail.condition;
    }
    if (detail.nicknames) {
      known.nicknames = { ...known.nicknames, ...detail.nicknames };
    }
    if (detail.arc) {
      known.arc = mergeArc(
        known.arc,
        detail.arc,
        (a, b) => a.phase === b.phase && a.approx_turn === b.approx_turn,
      );
    }
    return;
  }
  // The short forms "rel" and "prom" keep their summary: their state and arc carry the change.
  if (incoming.type === 'rel' || incoming.type === 'prom') {
    return;
  }
  if (incoming.summary) {
    entry.summary = mergeLoreSummary(entry.summary, incoming.summary, entry.name, state);
  }
  if (!detail) {
    return;
  }
  const known = entry.detail || {};
  entry.detail = known;
  if (detail.current_state !== undefined) {
    known.current_state = detail.current_state;
  }
  if (detail.last_interaction !== undefined) {
    known.last_interaction = detail.last_interaction;
  }
  // The rest of a detail is whatever the model made up, so these values are read as they come.
  for (const [key, value] of Object.entries(detail)) {
    if (key === 'current_state' || key === 'last_interaction') {
      continue;
    }
    const have = known[key];
    if (!have) {
      known[key] = value;
    } else if (Array.isArray(value)) {
      known[key] = [
        ...new Set<unknown>([
          ...(Array.isArray(have) ? (have as Array<unknown>) : [have]),
          ...(value as Array<unknown>),
        ]),
      ];
    } else if (typeof have === 'string' && typeof value === 'string' && !have.includes(value)) {
      known[key] = `${have} ${value}`;
    }
  }
}

/** Merges an incoming entry into the stored one it is about. Resolves to whether the stored entry changed. */
function mergeIntoExisting(ctx: MergeContext, stored: LoreEntry, incoming: Entry): boolean {
  const { db } = ctx.store;
  const turn = ctx.state.turn(ctx.chatKey);
  const now = ctx.now();
  const anchored = !!stored.anchor;
  // A scene memory's lists and time only grow, whatever the rest of the merge does to them.
  const isScene = incoming.type === TIMELINE_EVENT_TYPE && !anchored;
  const sceneLists = isScene
    ? SCENE_LISTS.map((key) => [key, mergeArrayUnique(stored[key], incoming[key])] as const)
    : [];
  const sceneWhen = isScene ? { ...stored.when, ...incoming.when } : {};

  let entry = normalizeLoreEntry(cloneJson(stored), { turn, now });
  const before = entryContentSignature(entry);
  const anchoredValues = anchored ? cloneJson(pick(entry, ANCHORED_FIELDS)) : null;

  if (!anchored && (isRelationship(incoming.type) || isPromise(incoming.type))) {
    const oldStatus = entry.state || entry.detail?.current_status || entry.detail?.status;
    const newStatus = incoming.state || incoming.detail?.current_status || incoming.detail?.status;
    if (oldStatus && newStatus && oldStatus !== newStatus) {
      logContradiction(
        ctx,
        { ...incoming, name: incoming.name || entry.name },
        oldStatus,
        newStatus,
      );
    }
  }

  entry.triggers = [...new Set([...(entry.triggers || []), ...(incoming.triggers || [])])];
  if (incoming.embed_text) {
    entry.embed_text = incoming.embed_text;
  }
  if (incoming.inject) {
    entry.inject = mergeInject(
      entry.inject,
      incoming.inject,
      entry.name,
      incoming.state || entry.state,
    );
  }
  if (incoming.state !== undefined) {
    entry.state = incoming.state;
  }
  if (incoming.call) {
    entry.call = { ...entry.call, ...incoming.call };
  }
  if (incoming.callState) {
    entry.callState = mergeCallState(entry.callState, incoming.callState);
  }
  if (incoming.timeline) {
    entry.timeline = { ...entry.timeline, ...incoming.timeline };
  }
  if (incoming.entities) {
    entry.entities = mergeArrayUnique(entry.entities, incoming.entities);
  }
  if (incoming.callDelta?.length) {
    entry.callHistory = withCallHistory(
      entry,
      incoming.callDelta,
      (change) => change.turnApprox,
      ctx,
    );
  }

  if (incoming.eventHistory?.length) {
    const events = withEvents(entry, incoming.eventHistory, ctx);
    entry.eventHistory = events;
    if (events.length > MAX_HISTORY) {
      db.entries.put(shardOf(entry, events.slice(0, SHARD_SIZE), ctx));
      entry.eventHistory = events.slice(SHARD_SIZE);
      entry.rootId = null;
      entry.isCurrentArc = true;
    }
    refreshRecentEvents(entry);
  }

  if (incoming.cond !== undefined) {
    entry.cond = incoming.cond;
  }
  if (incoming.imp) {
    entry.imp = incoming.imp;
  }
  if (incoming.sur) {
    entry.sur = incoming.sur;
  }
  if (incoming.emo) {
    entry.emo = incoming.emo;
  }
  entry.gs = (entry.imp || 5) + (entry.sur || 5) + (entry.emo || 5);
  entry.ts = now;
  if (incoming.type === 'rel' && incoming.arc) {
    entry.arc = mergeArc(entry.arc, incoming.arc, (a, b) => a.ph === b.ph && a.t === b.t);
  }
  mergeDetail(entry, incoming);
  if (incoming.gateScore) {
    entry.gateScore = incoming.gateScore;
  }
  entry.lastUpdated = now;

  if (isRelationship(incoming.type)) {
    let parties = incoming.detail?.parties || incoming.parties;
    if (!parties || parties.length < 2) {
      parties = partiesOf({ name: incoming.name });
    }
    if (parties.length >= 2) {
      recordEncounter(db, parties[0], parties[1], ctx.chatKey, turn, now);
    }
  }

  if (anchoredValues) {
    for (const key of ANCHORED_FIELDS) {
      delete entry[key];
    }
    Object.assign(entry, anchoredValues);
  }
  for (const [key, list] of sceneLists) {
    if (list.length) {
      entry[key] = list;
    }
  }
  if (Object.keys(sceneWhen).length) {
    entry.when = sceneWhen;
  }
  entry = normalizeTemporalGraph(entry, graphContext(ctx));
  if (entryContentSignature(entry) === before) {
    return false;
  }
  commit(ctx, stored, entry, 'extract_merge');
  return true;
}

function addNew(ctx: MergeContext, incoming: Entry & { name: string }): void {
  const turn = ctx.state.turn(ctx.chatKey);
  const now = ctx.now();
  const entry: NewLoreEntry = {
    ...incoming,
    type: incoming.type || '',
    packName: ctx.packName,
    project: ctx.store.settings.config.activeProject || '',
    enabled: true,
    src:
      incoming.src ||
      (incoming.source === 'user_stated' ? 'us' : incoming.source === 'imported' ? 'im' : 'ax'),
    source: incoming.source || 'auto_extracted',
    ts: now,
    lastUpdated: now,
  };
  // An ID here is the model's invention, or another pack's entry: storing under it would overwrite that entry.
  delete entry.id;
  if (isRelationship(entry.type) && entry.callDelta?.length) {
    const history = entry.callHistory || [];
    for (const change of entry.callDelta) {
      if (change.from && change.to && change.term) {
        history.push({
          turn: change.turnApprox || turn,
          from: change.from,
          to: change.to,
          term: change.term,
          prevTerm: change.prevTerm || null,
          ts: now,
        });
      }
    }
    entry.callHistory = history;
  }
  if (entry.eventHistory?.length) {
    entry.eventHistory = entry.eventHistory
      .map((event) => ({
        turn: event.turn || turn,
        summary: event.summary.trim(),
        imp: event.imp || 5,
        emo: event.emo || 5,
        ts: now,
      }))
      .sort((a, b) => a.turn - b.turn)
      .slice(-MAX_HISTORY);
    refreshRecentEvents(entry);
  }
  ctx.store.db.entries.put(normalizeTemporalGraph(entry, graphContext(ctx)));
}

/**
 * Merges a model's answer into the pack: patch operations change the entries they name, and whole
 * entries update the stored entry they are about or are added. Resolves to how many entries were
 * added or changed. Throws on an item it cannot merge; the caller rolls the pack back.
 */
export function mergeExtractedData(
  ctx: MergeContext,
  items: Array<ExtractItem>,
  options: { skipSnapshot?: boolean } = {},
): number {
  const { db, settings } = ctx.store;
  const config = settings.config;
  if (!config.autoPacks.includes(ctx.packName)) {
    config.autoPacks = config.autoPacks.concat(ctx.packName);
    settings.save();
  }
  if (!db.packs.get(ctx.packName)) {
    db.packs.put({ name: ctx.packName, entryCount: 0, project: config.activeProject || '' });
  } else if (!options.skipSnapshot) {
    createSnapshot(db, ctx.packName, '자동 병합 전 백업', 'auto', ctx.now());
  }

  let processed = 0;
  for (const item of items) {
    if (item.op === 'patch') {
      processed += applyExtractPatchOp(ctx, item);
      continue;
    }
    const { name } = item.entry;
    if (!name) {
      continue;
    }
    const incoming = {
      ...normalizeLoreEntry(item.entry, { turn: ctx.state.turn(ctx.chatKey), now: ctx.now() }),
      name,
    };
    incoming.gs = (incoming.imp || 5) + (incoming.sur || 5) + (incoming.emo || 5);
    if (config.importanceGating) {
      if (incoming.gs < (config.importanceThreshold || 12)) {
        continue;
      }
      incoming.gateScore = incoming.gs;
    }
    const stored =
      incoming.type === TIMELINE_EVENT_TYPE
        ? findStoredTimelineEvent(ctx, incoming)
        : inPack(ctx).find((entry) => entry.name === name && entry.type !== TIMELINE_EVENT_TYPE) ||
          findExistingForIncoming(ctx, incoming);
    if (!stored) {
      addNew(ctx, incoming);
      processed++;
    } else if (mergeIntoExisting(ctx, stored, incoming)) {
      processed++;
    }
  }

  if (processed > 0) {
    updatePackCount(db, ctx.packName, config.activeProject || '');
    ctx.state.setPackEnabled(ctx.chatKey, ctx.packName, true);
  }
  return processed;
}

// region Rollback

/**
 * Remembers the pack as it is now, with what is stored for its entries. Calling the result puts
 * that back, undoing a merge that failed part way.
 */
export function snapshotPackState(store: Store, packName: string): () => void {
  const { db, settings } = store;
  const entries = cloneJson(db.entries.filter((entry) => entry.packName === packName));
  const ids = new Set(entries.map((entry) => entry.id));
  const pack = db.packs.get(packName);
  const packCopy = pack ? cloneJson(pack) : null;
  // A merge removes vectors but never changes one, so the rows themselves can be kept.
  const embeddings: Array<EmbeddingRow> = db.embeddings.filter((row) => ids.has(row.entryId));
  const versions = cloneJson(db.entryVersions.filter((row) => ids.has(row.entryId)));
  const snapshots = cloneJson(db.snapshots.filter((row) => row.packName === packName));
  const encounters = cloneJson(db.encounters.all().slice());
  const autoPacks = cloneJson(settings.config.autoPacks);
  const contradictions = cloneJson(store.values.get<Array<Contradiction>>(CONTRADICTIONS, []));

  return () => {
    db.entries.filter((entry) => entry.packName === packName).forEach((entry) => ids.add(entry.id));
    db.entries.deleteWhere((entry) => entry.packName === packName);
    entries.forEach((entry) => db.entries.put(entry));
    if (packCopy) {
      db.packs.put(packCopy);
    } else {
      db.packs.delete(packName);
    }
    db.snapshots.deleteWhere((row) => row.packName === packName);
    snapshots.forEach((row) => db.snapshots.put(row));
    db.embeddings.deleteWhere((row) => ids.has(row.entryId));
    embeddings.forEach((row) => db.embeddings.put(row));
    db.entryVersions.deleteWhere((row) => ids.has(row.entryId));
    versions.forEach((row) => db.entryVersions.put(row));
    db.encounters.replaceAll(encounters);
    store.values.set(CONTRADICTIONS, contradictions);
    settings.config.autoPacks = autoPacks;
    settings.save();
  };
}
