// A room's change history, read from its chain (graph.ts) and nothing else: each checkpoint is one
// item, and what it changed is the difference between the room's view before it and after it, so
// the history shows the same entries the memory page does and nothing the view filters out. A
// rewind's "before" is the head the room left, so it lists what the rewind took back.
import type { CheckpointCause } from '../schema.ts';
import { pairKey } from './facts.ts';
import type { Graph, HistoricalEntry, Step } from './graph.ts';
import { isOn, PINNED, visibleRows } from './view.ts';

type Entry = Pick<HistoricalEntry, 'revision' | 'nodeId' | 'title' | 'body'>;

export interface EntryChange {
  change: 'added' | 'changed' | 'removed';
  /** The entry as the step left it, or for a removal as it was before. */
  entry: Entry;
  /** What a changed entry said before the step. */
  before?: Entry;
}

export interface LogItem {
  checkpoint: number;
  /** When it happened. */
  at: number;
  cause: CheckpointCause;
  /** For a learned batch, the messages it read. */
  messages?: { from: number; through: number };
  /** For a learned batch or a review, the model's summary of what it stored, or ''. */
  summary?: string;
  /** For a rewind, the first message learned again, and how many learned batches and player edits it took back. */
  rewound?: { from: number; learned: number; edits: number };
  /** For a change of collections, which ones, from what release to what, null for off. */
  collections?: Array<{ title: string; was: number | null; release: number | null }>;
  changes: Array<EntryChange>;
  /** The entries it put on the standing list (added) or took off it (removed). An entry that is gone is only among `changes`. */
  list: Array<EntryChange>;
}

/** What a room showed at a step, by node: its entries, and those of them on its standing list. */
interface Shown {
  entries: Map<string, Entry>;
  listed: Map<string, Entry>;
}

export interface Changelog {
  /** Newest first. */
  items: Array<LogItem>;
  /** Whether older items are left out. */
  more: boolean;
  /** The room's head, whose step is how the room is now, or null for a room without one. */
  head: number | null;
  /** The nodes the room shows now, whose entries the memory page can open. */
  present: ReadonlySet<string>;
}

export interface ChangelogDeps {
  graph: Pick<Graph, 'room' | 'chain' | 'historyEntries' | 'collections'>;
  same(pairs: ReadonlyArray<readonly [number, number]>): Promise<Set<string>>;
}

const PLAYER: ReadonlySet<CheckpointCause | null> = new Set(['edit', 'delete', 'restore']);

function shownAt(rows: Array<HistoricalEntry>, checkpoint: number): Shown {
  const current = rows.filter(
    (row) => row.from <= checkpoint && (row.until === null || checkpoint < row.until),
  );
  const { visible, entries } = visibleRows(current, (row) => row.roles);
  const on = new Set(
    visible
      .filter((row) => row.predicate === PINNED && isOn(row.value))
      .flatMap((row) => row.roles.map((role) => role.target)),
  );
  const byNode = (shown: Array<HistoricalEntry>) =>
    new Map<string, Entry>(shown.map((entry) => [entry.nodeId, entry]));
  return {
    entries: byNode(entries),
    listed: byNode(entries.filter((entry) => on.has(entry.nodeId))),
  };
}

const NOTHING: Shown = { entries: new Map(), listed: new Map() };

/** Whether a model wrote the step: a learned batch or a review. */
const learns = ({ cause }: Step) =>
  cause === 'learn' || cause === 'learn_now' || cause === 'review';

/** How many steps' versions one read covers at most. */
const VIEWS_READ = 100;

/** The room's chain, newest first, with what each of its steps changed read on demand, or null for a room without one. */
async function openHistory(deps: ChangelogDeps, chatId: string, limit: number) {
  const { graph } = deps;
  const head = await graph.room(chatId);
  if (!head) {
    return null;
  }
  const steps = await graph.chain(head.head);
  let rows: Array<HistoricalEntry> = [];
  let oldest = -1;
  let last: { index: number; shown: Shown } | undefined;
  /** What the room showed at a step. Ask for steps from the newest to the oldest. */
  const viewAt = async (index: number): Promise<Shown> => {
    if (index >= steps.length) {
      return NOTHING;
    }
    if (last?.index === index) {
      return last.shown;
    }
    if (index > oldest) {
      oldest = index;
      // One step more than the page, which tells whether older ones are left.
      const batch = Math.min(limit + 1, VIEWS_READ);
      while (oldest < steps.length - 1 && oldest - index < batch && !steps[oldest].pins.length) {
        oldest++;
      }
      rows = await graph.historyEntries(steps[index].id, steps[oldest].id);
    }
    const shown = shownAt(rows, steps[index].id);
    last = { index, shown };
    return shown;
  };
  const collections = await graph.collections();
  const titles = new Map(collections.map((collection) => [collection.id, collection.title]));

  // Message ranges and collection changes depend on what came before, so walk from the oldest.
  const learnedThrough = new Map<number, number>();
  const pinsBefore = new Map<number, Map<string, number | null>>();
  let through = 0;
  let pins = new Map<string, number | null>();
  for (const step of [...steps].reverse()) {
    learnedThrough.set(step.id, through);
    pinsBefore.set(step.id, pins);
    if (step.learned) {
      through = step.throughPos;
    }
    if (step.pins.length) {
      pins = new Map([
        ...pins,
        ...step.pins.map(({ collectionId, release }): [string, number | null] => [
          collectionId,
          release,
        ]),
      ]);
    }
  }

  /**
   * What a step did, or null for one the history leaves out: a root, a player's step or a review that
   * changed neither an entry nor the standing list, and one that only turned on or off a collection deleted since.
   */
  async function itemAt(index: number): Promise<LogItem | null> {
    const step = steps[index];
    const cause = step.cause;
    if (cause === null) {
      return null;
    }
    const current = await viewAt(index);
    let before: Shown;
    if (cause === 'rewind') {
      const left = step.rewoundFrom;
      before = left === null ? NOTHING : shownAt(await graph.historyEntries(left, left), left);
    } else {
      before = await viewAt(index + 1);
    }
    const changes: Array<EntryChange> = [];
    for (const [nodeId, entry] of current.entries) {
      const was = before.entries.get(nodeId);
      if (!was) {
        changes.push({ change: 'added', entry });
      } else if (was.revision !== entry.revision) {
        changes.push({ change: 'changed', entry, before: was });
      }
    }
    for (const [nodeId, entry] of before.entries) {
      if (!current.entries.has(nodeId)) {
        changes.push({ change: 'removed', entry });
      }
    }
    const list: Array<EntryChange> = [];
    for (const [nodeId, entry] of current.entries) {
      if (current.listed.has(nodeId) !== before.listed.has(nodeId)) {
        list.push({ change: current.listed.has(nodeId) ? 'added' : 'removed', entry });
      }
    }
    // Taking out deleted messages leaves an entry that others still support saying what it said.
    if (cause === 'forget') {
      const unchanged = await deps.same(
        changes.flatMap((each) =>
          each.before ? [[each.before.revision, each.entry.revision]] : [],
        ),
      );
      for (let at = changes.length - 1; at >= 0; at--) {
        const was = changes[at].before;
        if (was && unchanged.has(pairKey(was.revision, changes[at].entry.revision))) {
          changes.splice(at, 1);
        }
      }
    }
    const unpinned = cause === 'pin' && !step.pins.length;
    const quiet = PLAYER.has(cause) || cause === 'forget' || cause === 'review' || unpinned;
    if (!changes.length && !list.length && quiet) {
      return null;
    }
    const item: LogItem = { checkpoint: step.id, at: step.at, cause, changes, list };
    if (learns(step) && cause !== 'review') {
      item.messages = { from: (learnedThrough.get(step.id) || 0) + 1, through: step.throughPos };
    }
    if (step.summary) {
      item.summary = step.summary;
    }
    if (cause === 'rewind') {
      const onto = steps.find((each) => each.id === step.parentId);
      const left = step.rewoundFrom === null ? [] : await graph.chain(step.rewoundFrom);
      const end = left.findIndex((each) => each.id === step.parentId);
      const taken = end < 0 ? left : left.slice(0, end);
      item.rewound = {
        from: (onto?.throughPos || 0) + 1,
        learned: taken.filter(learns).length,
        edits: taken.filter((each) => PLAYER.has(each.cause)).length,
      };
    } else if (step.pins.length && cause !== 'reset') {
      const had = pinsBefore.get(step.id);
      item.collections = step.pins
        .filter(({ collectionId, release }) => had?.get(collectionId) !== release)
        .map(({ collectionId, release }) => ({
          title: titles.get(collectionId) || '',
          was: had?.get(collectionId) ?? null,
          release,
        }));
    }
    return item;
  }

  return { steps, collections, viewAt, itemAt };
}

/** The newest `limit` steps of the room's change history, or with `only` just the step of that checkpoint. */
export async function readChangelog(
  deps: ChangelogDeps,
  chatId: string,
  limit: number,
  only?: number,
): Promise<Changelog> {
  const history = await openHistory(deps, chatId, limit);
  if (!history) {
    return { items: [], more: false, head: null, present: new Set() };
  }
  const { steps, viewAt, itemAt } = history;
  const present = new Set((await viewAt(0)).entries.keys());
  const head = steps[0].id;
  if (only !== undefined) {
    const index = steps.findIndex((step) => step.id === only);
    const item = index < 0 ? null : await itemAt(index);
    return { items: item ? [item] : [], more: false, head, present };
  }
  const items: Array<LogItem> = [];
  for (let index = 0; index < steps.length && items.length <= limit; index++) {
    const item = await itemAt(index);
    if (item) {
      items.push(item);
    }
  }
  return { items: items.slice(0, limit), more: items.length > limit, head, present };
}

/** The steps a room's chat was already read for, by checkpoint, null for one the history leaves out. */
export interface ReadSteps {
  /** The collections there were, whose deletion, new name, or new rules change what a step says. */
  collections: string;
  items: Map<number, LogItem | null>;
}

/**
 * Every step of the room's change history since `since` but the learning runs and reviews, newest first. A step
 * changes only with the collections, so those in `known` are not read again, and `known` takes the ones read now.
 */
export async function readUnlearned(
  deps: ChangelogDeps,
  chatId: string,
  since: number,
  known: ReadSteps,
): Promise<Array<LogItem>> {
  const history = await openHistory(deps, chatId, VIEWS_READ);
  if (!history) {
    return [];
  }
  const { steps, itemAt } = history;
  const collections = JSON.stringify(history.collections);
  if (known.collections !== collections) {
    known.collections = collections;
    known.items.clear();
  }
  const items: Array<LogItem> = [];
  for (let index = 0; index < steps.length; index++) {
    const step = steps[index];
    if (step.cause === null || learns(step) || step.at < since) {
      continue;
    }
    let item = known.items.get(step.id);
    if (item === undefined) {
      item = await itemAt(index);
      known.items.set(step.id, item);
    }
    if (item) {
      items.push(item);
    }
  }
  return items;
}
