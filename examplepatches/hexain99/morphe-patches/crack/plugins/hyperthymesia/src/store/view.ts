// The prepared view of one room: what its chain and pinned releases select, less what links to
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
  /** Whether later turns can change what the entry says: a state, or a promise still open. */
  mutable?: boolean;
  /** The collection a rule is from. */
  collectionId?: string;
}

/** A row the room may show, with what it links to, for the learner to tell a model what is known. */
export interface Known extends Candidate {
  roles: ReadonlyArray<StoredRole>;
}

/** A stored role from one entry to another. */
export interface Link {
  from: Entry;
  to: Entry;
  name: string;
}

export interface RoomView extends SearchIndex {
  chatId: string;
  /** In the order the entries were first written. */
  entries: ReadonlyArray<Entry>;
  /** Every row the room may show, whether or not it is an entry: the rules of its collections, and `known`. */
  rows: ReadonlyArray<Known>;
  /** What the room learned from its chat and may show, whether or not it is an entry. */
  known: ReadonlyArray<Known>;
  /**
   * The roles between entries, in the order of the entries they leave. A role that pins what its
   * target said links the two only while the target still says it.
   */
  links: ReadonlyArray<Link>;
  /** The entries one link away from the entry, in either direction, in the order they were first written. */
  linked(entry: Entry): ReadonlyArray<Entry>;
}

export const LEARNED_SOURCE = '대화에서 배움';
/** The phases in which a promise no longer binds. */
export const CLOSED_PHASES: ReadonlyArray<string> = ['fulfilled', 'abandoned'];

const NOTHING: Attached = { roles: new Map(), cues: new Map() };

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
      candidate.predicate === 'phase' && CLOSED_PHASES.includes(candidate.value || '')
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
      !closed.has(candidate.nodeId),
  );
  return { visible, entries };
}

/**
 * The view of the room. A row that links to a node the room no longer holds does not pass. A promise
 * that was kept or dropped is no entry, so its terms never read as still owed, and neither is a row
 * that only says something about another: a promise's phase, or who is who. The index and the links
 * between entries are built from what passed.
 */
export function prepareView(
  chatId: string,
  candidates: ReadonlyArray<Candidate>,
  attached: Attached = NOTHING,
): RoomView {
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
    if (!authored && (candidate.kind === 'state' || candidate.kind === 'promise')) {
      entry.mutable = true;
    }
    return entry;
  });
  const everyRow = visible.map((candidate): Known => ({ ...candidate, roles: rolesOf(candidate) }));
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
  return { chatId, entries, rows: everyRow, known, links, linked, ...indexEntries(entries) };
}
