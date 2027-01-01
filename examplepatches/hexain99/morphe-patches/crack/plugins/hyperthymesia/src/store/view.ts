// The prepared view of one room: what its chain and the collections it uses select, less what links to
// something no longer there, and an index over what is left. Readers get the view and never the rows
// it was made from, so nothing that was filtered out can show up in a search, a count, or a label.
import type { Attached, StoredRole } from './facts.ts';
import type { Candidate } from './graph.ts';
import { indexEntries } from './search.ts';
import type { SearchIndex } from './search.ts';

export interface Entry {
  revision: number;
  nodeId: string;
  kind: string;
  title: string;
  body: string;
  /** Where the entry is from, for the player to read: the title of its collection, or the chat. */
  source: string;
  /** Words the entry is also found by. Never shown or sent. */
  cues?: ReadonlyArray<string>;
  /** The hashes of the messages a learned entry cites. */
  cites?: ReadonlyArray<string>;
  /** Whether later turns can change what the entry says: a state, a promise still open, or who someone is. */
  mutable?: boolean;
  /** Whether it says how one character speaks to another. */
  address?: boolean;
  /** The collection a rule is from. */
  collectionId?: string | null;
}

/** A row the room may show, with what it links to, for the learner to tell a model what is known. */
export interface Known extends Candidate {
  roles: ReadonlyArray<StoredRole>;
  /** Whether it is on the standing list and who decided that, one of `LISTED`, or absent when nobody did. */
  list?: string;
}

/** A stored role from one entry to another. */
export interface Link {
  from: Entry;
  to: Entry;
  name: string;
}

export interface RoomView extends SearchIndex {
  /** In the order the entries were first written. */
  entries: ReadonlyArray<Entry>;
  /** Every row the room may show, whether or not it is an entry: the rules of its collections, and `known`. */
  rows: ReadonlyArray<Known>;
  /** What the room learned from its chat and may show, whether or not it is an entry. */
  known: ReadonlyArray<Known>;
  /**
   * The entries on the standing list, which goes with every message, in the order they get space:
   * the ones the player put there, the one put last first, then the model's, the one the story
   * changed last first.
   */
  standing: ReadonlyArray<Entry>;
  /**
   * How the characters speak to each other, the one the story changed last first, without what the
   * player put on the standing list. It has a space of its own (compose/preview.ts).
   */
  speech: ReadonlyArray<Entry>;
  /**
   * The roles between entries, in the order of the entries they leave. A role that pins what its
   * target said links the two only while the target still says it.
   */
  links: ReadonlyArray<Link>;
  /** The entries one link away from the entry, in either direction, in the order they were first written. */
  linked(entry: Entry): ReadonlyArray<Entry>;
}

export const LEARNED_SOURCE = '대화에서 배움';
/** The predicate of how one character, its `subject`, speaks to another, its `qualifier`. */
export const ADDRESSES = 'address';
/**
 * The predicate of the mark that puts a memory, its `subject`, on the standing list or takes it off.
 * Each memory has at most one, whose node ID `markOf` gives. It holds through every change of the
 * memory and goes with it, and is no row of the room by itself.
 */
export const PINNED = 'pinned';
export const markOf = (nodeId: string): string => `${PINNED}:${nodeId}`;
/** The values of a mark: the memory is on the list or off it, by the player or by the model. The model never changes the player's. */
export const LISTED = { player: 'player', removed: 'removed', on: 'on', off: 'off' } as const;
/** Whether a mark puts its memory on the list. */
export const isOn = (value: string | null | undefined): boolean =>
  value === LISTED.player || value === LISTED.on;

/** The row the story changed later first. */
export const byRecency = (
  a: Pick<Candidate, 'pos' | 'revision'>,
  b: Pick<Candidate, 'pos' | 'revision'>,
): number => b.pos - a.pos || b.revision - a.revision;

/** The phases in which a promise no longer binds. */
const CLOSED_PHASES = new Set(['fulfilled', 'abandoned']);

/** The rows that pass, and those of them that are entries, by the rules `prepareView` describes. */
export function visibleRows<T extends Pick<Candidate, 'nodeId' | 'predicate' | 'value'>>(
  candidates: ReadonlyArray<T>,
  rolesOf: (candidate: T) => ReadonlyArray<Pick<StoredRole, 'name' | 'target'>>,
) {
  const shown = new Set(candidates.map((candidate) => candidate.nodeId));
  const visible = candidates.filter((candidate) =>
    rolesOf(candidate).every((role) => shown.has(role.target)),
  );
  const closed = new Set(
    visible.flatMap((candidate) =>
      candidate.predicate === 'phase' && CLOSED_PHASES.has(candidate.value || '')
        ? rolesOf(candidate)
            .filter((role) => role.name === 'subject')
            .map((role) => role.target)
        : [],
    ),
  );
  const entries = visible.filter(
    (candidate) =>
      candidate.predicate !== 'phase' &&
      candidate.predicate !== 'identity' &&
      candidate.predicate !== PINNED &&
      !closed.has(candidate.nodeId),
  );
  return { visible, entries };
}

/**
 * The view of the room. A row that links to a node the room no longer holds does not pass. A promise
 * that was kept or dropped is no entry, so its terms never read as still owed, and neither is a row
 * that only says something about another: a promise's phase, who is who, or a mark of the
 * standing list. The index and the links between entries are built from what passed.
 */
export function prepareView(candidates: ReadonlyArray<Candidate>, attached: Attached): RoomView {
  const rolesOf = (candidate: Candidate) => attached.roles.get(candidate.revision) || [];
  const { visible, entries: rows } = visibleRows(candidates, rolesOf);
  const entries = rows.map((candidate): Entry => {
    const authored = candidate.origin === 'authored';
    const entry: Entry = {
      revision: candidate.revision,
      nodeId: candidate.nodeId,
      kind: candidate.kind,
      title: candidate.title,
      body: candidate.body,
      source: authored ? candidate.source : LEARNED_SOURCE,
    };
    const cues = attached.cues.get(candidate.revision);
    if (cues?.length) {
      entry.cues = cues;
    }
    const cites = attached.cites?.get(candidate.revision);
    if (cites?.length) {
      entry.cites = cites;
    }
    if (candidate.collectionId) {
      entry.collectionId = candidate.collectionId;
    }
    if (!authored && ['state', 'promise', 'entity'].includes(candidate.kind)) {
      entry.mutable = true;
    }
    if (candidate.predicate === ADDRESSES) {
      entry.address = true;
    }
    return entry;
  });
  const nodes = new Map(visible.map((candidate) => [candidate.nodeId, candidate]));
  const markOn = (nodeId: string) => nodes.get(markOf(nodeId));
  const everyRow = visible
    .filter((candidate) => candidate.predicate !== PINNED)
    .map((candidate): Known => {
      const list = markOn(candidate.nodeId)?.value;
      return { ...candidate, roles: rolesOf(candidate), ...(list && { list }) };
    });
  const known = everyRow.filter((row) => row.origin !== 'authored');
  const byNode = new Map(entries.map((entry) => [entry.nodeId, entry]));
  const links: Array<Link> = [];
  const near = new Map<Entry, Set<Entry>>(entries.map((entry) => [entry, new Set()]));
  for (const entry of entries) {
    for (const role of attached.roles.get(entry.revision) || []) {
      const target = byNode.get(role.target);
      if (
        !target ||
        target === entry ||
        (role.exactRev !== null && role.exactRev !== target.revision)
      ) {
        continue;
      }
      links.push({ from: entry, to: target, name: role.name });
      near.get(entry)?.add(target);
      near.get(target)?.add(entry);
    }
  }
  const linked = (entry: Entry) => entries.filter((other) => near.get(entry)?.has(other));
  const listed = (by: string, order: (nodeId: string) => Candidate | undefined) =>
    entries
      .flatMap((entry) => {
        const row = markOn(entry.nodeId)?.value === by && order(entry.nodeId);
        return row ? [{ entry, row }] : [];
      })
      .sort((a, b) => byRecency(a.row, b.row))
      .map(({ entry }) => entry);
  const standing = [
    ...listed(LISTED.player, markOn),
    ...listed(LISTED.on, (nodeId) => nodes.get(nodeId)),
  ];
  const speech = entries
    .flatMap((entry) => {
      const row = entry.address && !standing.includes(entry) && nodes.get(entry.nodeId);
      return row ? [{ entry, row }] : [];
    })
    .sort((a, b) => byRecency(a.row, b.row))
    .map(({ entry }) => entry);
  return {
    entries,
    rows: everyRow,
    known,
    standing,
    speech,
    links,
    linked,
    ...indexEntries(entries),
  };
}
