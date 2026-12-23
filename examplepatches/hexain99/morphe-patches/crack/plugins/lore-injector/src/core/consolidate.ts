// What merging several entries into one is built from: which entries resemble each other, and how
// a model's merged entry is combined with the entries it was made from, so nothing the entries
// held is lost when the model leaves it out. Follows the userscript's lore merge (로어 병합).
import { isRecord } from '../../../lib/util.ts';
import { cloneJson } from '../util.ts';
import { read } from './read.ts';
import { entryDraft } from './read-entry.ts';
import type { EntryDraft, LoreEntry } from './read-entry.ts';

type Fields = Record<string, unknown>;

/** The kind of thing an entry is about, with the names models give one kind folded together. */
export function canonicalMergeType(type: string | undefined): string {
  const value = (type || '').toLowerCase();
  if (['character', 'identity', 'persona'].includes(value)) {
    return 'character';
  }
  if (['rel', 'relationship'].includes(value)) {
    return 'relationship';
  }
  if (['prom', 'promise'].includes(value)) {
    return 'promise';
  }
  if (['location', 'place'].includes(value)) {
    return 'location';
  }
  if (['item', 'object'].includes(value)) {
    return 'item';
  }
  if (['event', 'scene', 'timeline_event'].includes(value)) {
    return 'event';
  }
  if (['concept', 'setting', 'world'].includes(value)) {
    return 'setting';
  }
  return value || 'misc';
}

export function cosine(a: Array<number>, b: Array<number>): number {
  let dot = 0;
  let normA = 0;
  let normB = 0;
  const length = Math.min(a.length, b.length);
  for (let index = 0; index < length; index++) {
    dot += a[index] * b[index];
    normA += a[index] * a[index];
    normB += b[index] * b[index];
  }
  return dot / (Math.sqrt(normA) * Math.sqrt(normB) || 1);
}

export interface MergeCandidates {
  /** The entries that resemble another entry of their kind. */
  ids: Set<number>;
  /** Per such entry, its closest resemblance, 0 to 1. */
  scores: Map<number, number>;
  /** How many of the entries had a vector to compare. */
  prepared: number;
}

/** The entries whose vector is at least `threshold` close to that of another entry of the same kind. */
export function findMergeCandidates(
  entries: Array<LoreEntry>,
  vectors: Map<number, Array<number>>,
  threshold: number,
): MergeCandidates {
  const prepared = entries.filter((entry) => vectors.has(entry.id));
  const ids = new Set<number>();
  const scores = new Map<number, number>();
  const note = (id: number, score: number) => {
    ids.add(id);
    scores.set(id, Math.max(scores.get(id) || 0, score));
  };
  for (let left = 0; left < prepared.length; left++) {
    for (let right = left + 1; right < prepared.length; right++) {
      if (canonicalMergeType(prepared[left].type) !== canonicalMergeType(prepared[right].type)) {
        continue;
      }
      const score = cosine(
        vectors.get(prepared[left].id) || [],
        vectors.get(prepared[right].id) || [],
      );
      if (score < threshold) {
        continue;
      }
      note(prepared[left].id, score);
      note(prepared[right].id, score);
    }
  }
  return { ids, scores, prepared: prepared.length };
}

/** An entry's summary as one text: its longest form. */
export function summaryText(entry: EntryDraft): string {
  const summary = entry.summary;
  if (typeof summary === 'object') {
    return summary.full || summary.compact || summary.micro || '';
  }
  return summary || entry.inject?.full || entry.inject?.compact || entry.inject?.micro || '';
}

const listOf = (value: unknown): Array<unknown> => (Array.isArray(value) ? value : []);
const unique = (...lists: Array<unknown>): Array<unknown> =>
  Array.from(new Set(lists.flatMap(listOf).filter(Boolean)));

/** `a` with `b` laid over it: lists joined, objects merged field by field, and other values replaced unless empty. */
function mergeFields(a: unknown, b: unknown): Fields {
  const output: Fields = isRecord(a) ? cloneJson(a) : {};
  if (!isRecord(b)) {
    return output;
  }
  for (const [key, value] of Object.entries(b)) {
    if (Array.isArray(value)) {
      output[key] = unique(output[key], value);
    } else if (isRecord(value)) {
      output[key] = mergeFields(output[key], value);
    } else if (value != null && value !== '') {
      output[key] = value;
    }
  }
  return output;
}

const textOf = (value: unknown): string =>
  typeof value === 'string' ? value : typeof value === 'number' ? String(value) : '';

/** A summary in three lengths, whatever form it has. One that is plain text is its longest. */
function levels(summary: unknown): { full: string; compact: string; micro: string } {
  if (isRecord(summary)) {
    return {
      full: textOf(summary.full),
      compact: textOf(summary.compact),
      micro: textOf(summary.micro),
    };
  }
  return { full: textOf(summary), compact: '', micro: '' };
}

/** Two texts as one: the one that holds the other, or both. */
function join(first: string, second: string): string {
  const x = first.trim();
  const y = second.trim();
  if (!x) {
    return y;
  }
  if (!y || x.includes(y)) {
    return x;
  }
  return y.includes(x) ? y : `${x} / ${y}`;
}

function mergeSummaries(a: unknown, b: unknown): { full: string; compact: string; micro: string } {
  const left = levels(a);
  const right = levels(b);
  return {
    full: join(left.full || left.compact || left.micro, right.full || right.compact || right.micro),
    compact: join(left.compact || left.micro, right.compact || right.micro),
    micro: right.micro || left.micro || '',
  };
}

const JOINED_LISTS = [
  'entities',
  'parties',
  'participants',
  'recallTriggers',
  'linkedLore',
  'eventHistory',
  'callHistory',
];
const MERGED_OBJECTS = ['detail', 'call', 'callState', 'timeline'];
const MAX_TRIGGERS = 12;

/**
 * The entry that stands for all of `entries`, given the one a model merged them into. It starts
 * from the anchored entry, or else the oldest, joins what every entry lists, and lays the model's
 * entry over that: its summaries replace the joined ones, and its lists only add.
 */
export function combineMerged(draft: EntryDraft, entries: Array<LoreEntry>): EntryDraft {
  const sorted: Array<Fields> = entries
    .slice()
    .sort((a, b) => (a.lastUpdated || a.ts || 0) - (b.lastUpdated || b.ts || 0));
  const base: Fields = cloneJson(
    sorted.find((entry) => entry.anchor) || (sorted.length ? sorted[0] : {}),
  );
  for (const entry of sorted) {
    base.triggers = unique(base.triggers, entry.triggers).slice(0, MAX_TRIGGERS);
    JOINED_LISTS.forEach((key) => (base[key] = unique(base[key], entry[key])));
    MERGED_OBJECTS.forEach((key) => (base[key] = mergeFields(base[key], entry[key])));
    base.summary = mergeSummaries(base.summary, entry.summary);
    base.inject = mergeSummaries(base.inject, entry.inject || entry.summary);
  }
  const given: Fields = draft;
  const merged = mergeFields(base, given);
  merged.triggers = unique(base.triggers, given.triggers).slice(0, MAX_TRIGGERS);
  ['entities', 'eventHistory', 'callHistory'].forEach(
    (key) => (merged[key] = unique(base[key], given[key])),
  );
  merged.summary = given.summary ? mergeSummaries(null, given.summary) : base.summary;
  const inject = given.inject || given.summary;
  merged.inject = inject ? mergeSummaries(null, inject) : base.inject;
  // Laying one entry over another can leave a field with a value of another type than its own.
  return read(entryDraft, merged) ?? draft;
}
