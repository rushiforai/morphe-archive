// The one place where untrusted lore (a model's answer, an imported file, a backup) becomes typed,
// and the one description of a lore entry: each type below is what its Valibot schema outputs. The
// shapes are the ones the userscript stores, so a backup moves between the two unchanged. A field
// whose value has another type than its schema accepts is dropped, so the code past this file
// relies on the types. Fields without a schema are kept as they are.
import * as v from 'valibot';
import { isRecord } from '../../../lib/util.ts';
import {
  anything,
  exactNumber,
  flag,
  list,
  map,
  number,
  object,
  read,
  record,
  refine,
  text,
} from './read.ts';
import type { Schema } from './read.ts';

const texts = list(text);

/** Fields that models add on their own, which are kept. */
interface Open {
  [field: string]: unknown;
}

const summaryLevels = object({ full: text, compact: text, micro: text });
export type SummaryLevels = v.InferOutput<typeof summaryLevels>;

const callTermFields = object({
  currentTerm: text,
  /** What some models write instead of currentTerm. */
  term: text,
  previousTerms: texts,
  tone: text,
  scope: text,
  lastChangedTurn: number,
  confidence: number,
  reason: text,
});
/** How one character addresses another. */
export type CallTerm = v.InferOutput<typeof callTermFields>;

/** A call term, with the other names models give its fields folded in. */
const callTerm: Schema<CallTerm> = refine(record, (value) => {
  const previous = value.previousTerms ?? value.previous ?? value.prev;
  return read(callTermFields, {
    ...value,
    currentTerm: value.currentTerm || value.term || value.current || value.call,
    previousTerms: typeof previous === 'string' ? [previous] : previous,
    lastChangedTurn: value.lastChangedTurn || value.turn,
  });
});

const callChange = object({
  from: text,
  to: text,
  term: text,
  prevTerm: v.nullable(text),
  turn: number,
  /** The turn as a model reports it in a callDelta. */
  turnApprox: number,
  tone: text,
  scope: text,
  confidence: number,
  reason: text,
  ts: number,
});
/** One change in how `from` addresses `to`. */
export type CallChange = v.InferOutput<typeof callChange>;

/** A call state as "from→to" pairs. Models also write a list of directed states, or a single one. */
const callState: Schema<Record<string, string | CallTerm>> = refine(v.unknown(), (value) => {
  const directed = (
    Array.isArray(value)
      ? value
      : isRecord(value) && (value.currentTerm || value.term)
        ? [value]
        : null
  )?.filter(isRecord);
  if (!directed) {
    return read(map(v.union([text, callTerm])), value);
  }
  const out: Record<string, string | CallTerm> = {};
  for (const state of directed) {
    const from = read(text, state.from) || read(text, state.speaker) || read(text, state.source);
    const to = read(text, state.to) || read(text, state.target) || read(text, state.addressee);
    const term = read(callTerm, state);
    if (from && to && term) {
      out[`${from}→${to}`] = term;
    }
  }
  return out;
});

const historyEventFields = object({
  summary: text,
  turn: number,
  imp: number,
  emo: number,
  ts: number,
});
/** Something that happened to an entry's subject. Without a summary it is not an event. */
export type HistoryEvent = v.InferOutput<typeof historyEventFields> & { summary: string };

const historyEvent: Schema<HistoryEvent> = refine(historyEventFields, (event) =>
  event.summary ? { ...event, summary: event.summary } : undefined,
);

/** Where an entry sits in the story's order of events. */
const timeline = object({
  eventTurn: number,
  turnStart: number,
  turnEnd: number,
  relativeOrder: text,
  sceneLabel: text,
  observedRecency: text,
  location: text,
  sceneId: text,
  arcId: text,
});

const eventTime = object({
  turnStart: number,
  turnEnd: number,
  relative: text,
  anchor: text,
  inferredOrder: text,
  confidence: number,
  sceneId: text,
  arcId: text,
});
/** When a timeline event happened. */
export type EventTime = v.InferOutput<typeof eventTime>;

const arcPhaseFields = object({ phase: text, approx_turn: number, ph: text, t: number });
/** A phase of a relationship, in the long form (detail.arc) or the short one (arc). */
export type ArcPhase = v.InferOutput<typeof arcPhaseFields> & Open;
const arcPhase: Schema<ArcPhase> = arcPhaseFields;

const detailFields = object({
  parties: texts,
  status: text,
  current_status: text,
  current_state: text,
  last_interaction: text,
  condition: text,
  nicknames: map(text),
  aliases: texts,
  objects: texts,
  locations: texts,
  arc: list(arcPhase),
  callState,
});
/** The free-form part of an entry. Models add keys of their own, so beyond these it is open. */
export type EntryDetail = v.InferOutput<typeof detailFields> & Open;
const detail: Schema<EntryDetail> = detailFields;

const rankComponents = object({
  activeEntity: number,
  relationshipGraph: number,
  unresolved: number,
  temporal: number,
  maintenance: number,
  timelineRecall: number,
});
/** How much each signal added to an entry's rank in one search. */
export type RankComponents = v.InferOutput<typeof rankComponents>;

const temporalDecision = object({
  recall: flag,
  mode: text,
  wantedDepth: text,
  maxChars: number,
  eventIds: texts,
});
/** A model's verdict on which timeline events to recall in this turn, and how. */
export type TemporalDecision = v.InferOutput<typeof temporalDecision>;

/** An entry, from any object. */
export const entryDraft = object({
  /** Only ever the number the store gave: "12" from a model names no entry. */
  id: exactNumber,
  name: text,
  type: text,
  packName: text,
  project: text,
  enabled: flag,
  /** An anchored entry is the user's wording: extraction never rewrites it. */
  anchor: flag,
  triggers: texts,
  summary: v.union([text, summaryLevels]),
  inject: summaryLevels,
  embed_text: text,
  state: text,
  cond: text,
  detail,
  aliases: texts,

  // Scores, 1 to 10, and their sum.
  imp: number,
  emo: number,
  sur: number,
  gs: number,
  gateScore: number,

  // Who and what the entry is about.
  entities: texts,
  parties: texts,
  subjects: texts,
  objects: texts,
  locations: texts,
  promises: texts,
  relations: list(anything),

  // How characters address each other.
  /** "from→to" to a term. */
  call: map(text),
  callState,
  callDelta: list(callChange),
  callHistory: list(callChange),

  eventHistory: list(historyEvent),
  arc: list(arcPhase),

  // Place in the story.
  timeline,
  eventTurn: number,
  createdTurn: number,
  updatedTurn: number,
  sceneId: text,
  /** The story arc. An entry split off a long history has the number of the entry it came from. */
  arcId: v.union([exactNumber, text]),
  /** The entry whose old events this one holds, when a long history was split. */
  rootId: v.nullable(v.union([exactNumber, text])),
  isCurrentArc: flag,
  realTimestamp: number,
  relativeTimeHint: text,

  // Timeline events.
  title: text,
  eventId: text,
  when: eventTime,
  participants: texts,
  location: text,
  actions: texts,
  /** What each participant felt. Models write one feeling or a list. */
  emotions: map(v.union([texts, text])),
  hooks: texts,
  recallTriggers: texts,
  linkedLore: texts,
  compressionState: text,
  timelineSchemaVersion: number,

  // Other names models give the fields above. The code that normalizes an entry folds them in.
  place: text,
  action: texts,
  openHooks: texts,
  unresolvedHooks: texts,
  relatedLore: texts,
  /** Null from a model counts as the lowest score, as in the userscript. */
  importance: v.nullable(number),
  emotional: v.nullable(number),
  surprise: number,
  /** How sure the model is, 0 to 1. Stands in for a scene's surprise score. */
  confidence: number,

  // Key quotes.
  speaker: text,
  quote: text,
  context: text,
  meaning: text,

  // Bookkeeping.
  source: text,
  src: text,
  ts: number,
  lastUpdated: number,
  lastMentionedTurn: v.nullable(number),

  // Set on an entry while one injection is built, and skipped when entries are compared.
  _nway: rankComponents,
  _temporalJudge: temporalDecision,
});

/** An entry that is not stored yet: what a model or a file gave. */
export type EntryDraft = v.InferOutput<typeof entryDraft>;

/** A stored entry: the store gave it an ID, and it has a name, a type, and a pack. */
export type LoreEntry = EntryDraft &
  Required<Pick<EntryDraft, 'id' | 'name' | 'type' | 'packName'>>;

/** An entry ready to store. Without an ID it gets the next free one. */
export type NewLoreEntry = Omit<LoreEntry, 'id'> & { id?: number };

/** An instruction of a model's extraction answer to change the stored entry `id`. */
export interface PatchItem {
  op: 'patch';
  id: number;
  /** Fields to replace. */
  set: EntryDraft;
  /** Lists to add to. */
  append: EntryDraft;
}

/** An entry of a model's extraction answer, to add or to merge into the stored entry it is about. */
export interface AddItem {
  op: 'add';
  entry: EntryDraft;
}

export type ExtractItem = PatchItem | AddItem;

export function readExtractItem(value: unknown): ExtractItem | undefined {
  if (!isRecord(value)) {
    return undefined;
  }
  if (value.op === 'patch') {
    const id = read(exactNumber, value.id);
    return id === undefined
      ? undefined
      : {
          op: 'patch',
          id,
          set: read(entryDraft, value.set) ?? {},
          append: read(entryDraft, value.append) ?? {},
        };
  }
  const entry = read(entryDraft, value.op === 'add' && value.entry ? value.entry : value);
  return entry && { op: 'add', entry };
}
