// The memory graph in the plugin's database (schema.ts): collections of authored rules, each a chain
// of releases, and rooms, each a chain of checkpoints that pin the releases the room uses. Nothing
// stored is updated but the two kinds of head, a collection's and a room's, and a head moves only
// when it is still the one the writer read. Deleting a collection takes it out of every chain that
// pinned it. What no room reads any more is deleted (sweep.ts).
import { getTableColumns } from 'drizzle-orm';
import { and, eq } from 'drizzle-orm/sql';
import {
  CHECKPOINT_CAUSES,
  checkpoint,
  collection,
  extractionWork,
  node,
  pin,
  revision,
  room,
} from '../schema.ts';
import type { CheckpointCause } from '../schema.ts';
import { chainHash } from '../learn/history.ts';
import type { Orm } from '../../../lib/database.ts';
import { isRecord } from '../../../lib/util.ts';

export interface Collection {
  id: string;
  title: string;
  /** Its newest release. */
  head: number;
}

/** A rule as a release holds it. */
export interface Rule {
  nodeId: string;
  revision: number;
  title: string;
  body: string;
}

/** What the player writes: a new rule, or with `nodeId` the next version of one. */
export interface RuleDraft {
  nodeId?: string;
  title: string;
  body: string;
}

/** What a release does to one rule. `first` says the rule is new. */
type RuleChange = { nodeId: string } & (
  | { op: 'put'; title: string; body: string; first: boolean }
  | { op: 'remove' }
);

/** A room's head as a writer read it. */
export interface RoomHead {
  chatId: string;
  head: number;
  historyRev: string;
}

/** A row the room's chain and its pinned releases select, before the view decides what is an entry. */
export interface Candidate {
  revision: number;
  nodeId: string;
  kind: string;
  predicate: string;
  origin: string;
  title: string;
  body: string;
  /** What a state holds, or null. */
  value: string | null;
  /** The message position that supports the row, 0 for an authored one. */
  pos: number;
  /** The title of the collection the row is a rule of, or '' for a row of the room's own chain. */
  source: string;
  /** How many earlier revisions of the node the room's chain and pinned releases hold. */
  earlier: number;
  /** The collection the row is a rule of, or null. */
  collectionId: string | null;
  /** Whether the player changed the row by hand. */
  edited: boolean;
}

const STALE_HEAD = 'StaleHead';

/** The error of a head that was not the one the writer read: something else moved it first. */
export function staleHead(message: string): Error {
  return Object.assign(new Error(message), { name: STALE_HEAD });
}

/** Whether a write failed only because the head had moved. Read again and retry. */
export const isStaleHead = (error: unknown): boolean =>
  error instanceof Error && error.name === STALE_HEAD;

const CHANGED_MEMORY = 'ChangedMemory';

/** The error of a player's change made from a revision that is no longer what the room holds of its node. */
export function changedMemory(message: string): Error {
  return Object.assign(new Error(message), { name: CHANGED_MEMORY });
}

/** Whether a player's change was refused because the memory itself had changed. Retrying cannot help. */
export const isChangedMemory = (error: unknown): boolean =>
  error instanceof Error && error.name === CHANGED_MEMORY;

/** A version of a node, shown from checkpoint `from` of a chain up to, not including, `until`. */
export interface HistoricalEntry extends Rule {
  predicate: string;
  value: string | null;
  roles: Array<{ name: string; target: string }>;
  from: number;
  until: number | null;
}

/** A checkpoint of a chain, with what it holds, for the room's change history. */
export interface Step {
  id: number;
  parentId: number | null;
  /** When it was written. */
  at: number;
  /** What wrote it, or null for a room's empty root and a collection's release. */
  cause: CheckpointCause | null;
  throughPos: number;
  /** Whether it is a batch learned from the chat. */
  learned: boolean;
  /** For a rewind, the head the room left. */
  rewoundFrom: number | null;
  /** For a learned batch, the model's summary of what it learned, or ''. */
  summary: string;
  /** The collections it turns on, to another release, or with null off. */
  pins: Array<{ collectionId: string; release: number | null }>;
}

/** A room that holds memories of its own, or a history of them. */
export interface StoredRoom {
  chatId: string;
  /** When its memories last changed, or 0 when that was not kept. */
  at: number;
}

export interface Graph {
  /** The rooms whose chain, or a chain a rewind left, holds a change to a memory, last changed first. */
  stored(): Promise<Array<StoredRoom>>;
  /** Deletes the room's head and its learning under way. Its chain stays until the next sweep, unless another room reads it. */
  deleteRoom(chatId: string): Promise<void>;
  collections(): Promise<Array<Collection>>;
  /** Adds an empty collection, with an ID of its own unless one is given. */
  createCollection(title: string, id?: string): Promise<Collection>;
  renameCollection(id: string, title: string): Promise<void>;
  /**
   * Deletes the collection and every pin of it, on every checkpoint: a fork or a rewind that starts
   * from an old checkpoint does not bring it back, and neither does a new collection with its ID.
   * Its releases stay until the next sweep.
   */
  deleteCollection(id: string): Promise<void>;
  /** The rules a release holds, whoever may see them, in the order they were first written. */
  rules(release: number): Promise<Array<Rule>>;
  /** Adds a release with the rule in it. Resolves to the collection with its new head. */
  putRule(from: Collection, draft: RuleDraft): Promise<Collection>;
  /** Adds one release with all the rules in it, each a new one, in their order. */
  addRules(from: Collection, drafts: ReadonlyArray<Omit<RuleDraft, 'nodeId'>>): Promise<Collection>;
  /** Adds a release without the rule. */
  removeRule(from: Collection, nodeId: string): Promise<Collection>;
  /** The room's head, or null for a room nothing was stored for. */
  room(chatId: string): Promise<RoomHead | null>;
  /** The release of each collection the room uses, by collection ID. */
  pins(chatId: string): Promise<Map<string, number>>;
  /**
   * Makes the room use `release` of the collection, or with null stop using the collection, by
   * adding a checkpoint to the room's chain. `from` is the head the caller read, null for a room
   * without one. Rejects with a stale head (`isStaleHead`) when the room has moved on or the
   * collection was deleted.
   */
  pin(
    chatId: string,
    from: RoomHead | null,
    collectionId: string,
    release: number | null,
  ): Promise<RoomHead>;
  /**
   * Starts the room's chain again from the checkpoint `onto`, which another chain may share, or
   * with null from nothing: after a rewrite of the chat, from the last checkpoint the chat still
   * matches, for a fork, from the checkpoint it verified, and when the player takes the room back to
   * a step of its history, from that step. `from` is the head the caller read,
   * null for a room without one. A room that had a head keeps the releases it used, as one more
   * checkpoint; a room without one uses those of `onto`. The room gets a new history revision and
   * loses its attempt's ticket, so nothing started on the old chain can commit. Nothing is copied
   * or deleted, and no other room's head moves. A `rewind` adds a checkpoint after `onto` that
   * records the head the room left, holding the kept releases if they differ. Rejects with a stale
   * head (`isStaleHead`).
   */
  rebase(
    chatId: string,
    from: RoomHead | null,
    onto: number | null,
    rewind?: boolean,
  ): Promise<RoomHead>;
  /**
   * Starts the room's chain again from nothing, as a root that holds the releases the room used and
   * counts as learned through no message, so the room learns its chat from the start and never
   * takes up a checkpoint another chat learned. `from` is the head the caller read, null for a room
   * without one. Like `rebase`, it copies and deletes nothing and moves no other room's head.
   * Rejects with a stale head (`isStaleHead`).
   */
  reset(chatId: string, from: RoomHead | null): Promise<RoomHead>;
  /** The rows the room's chain and its pinned releases select. Only store/view.ts reads them. */
  candidates(chatId: string): Promise<Array<Candidate>>;
  /**
   * The versions the chain that ends at `head` shows at any checkpoint from `oldest` on. Every
   * checkpoint after `oldest` must pin the same releases as `head`.
   */
  historyEntries(head: number, oldest: number): Promise<Array<HistoricalEntry>>;
  /** The chain that ends at the checkpoint, newest first. */
  chain(checkpointId: number): Promise<Array<Step>>;
}

/** A chain, newest first from the checkpoint `start` selects, and the newest pin of each collection along it. */
const chainPins = (start: string) => `WITH RECURSIVE
history(cp, distance) AS (
  ${start}
  UNION ALL
  SELECT c.parent_id, h.distance + 1 FROM history h JOIN checkpoint c ON c.id = h.cp WHERE c.parent_id IS NOT NULL
),
pins AS (
  SELECT p.collection_id, p.release, row_number() OVER (PARTITION BY p.collection_id ORDER BY h.distance) AS n
  FROM history h JOIN pin p ON p.checkpoint_id = h.cp
)`;

const ROOM_HEAD = 'SELECT head, 0 FROM room WHERE chat_id = ?';
const CHECKPOINT = 'SELECT ?, 0';

/** The newest pin of each collection along the chain that ends at a checkpoint. */
const PINS_AT = `${chainPins(CHECKPOINT)} SELECT collection_id, release FROM pins WHERE n = 1 AND release IS NOT NULL`;

const PINS = `${chainPins(ROOM_HEAD)} SELECT collection_id, release FROM pins WHERE n = 1 AND release IS NOT NULL`;

/** The order rules read back in: the order their nodes were first written. */
const FIRST_WRITTEN = '(SELECT min(f.id) FROM revision f WHERE f.node_id = r.node_id)';

/** The checkpoints of the room's chain (layer 0) and of its pinned releases (layer 1). */
const selectedFrom = (start: string) => `${chainPins(start)},
releases(cp, distance) AS (
  SELECT release, 0 FROM pins WHERE n = 1 AND release IS NOT NULL
  UNION ALL
  SELECT c.parent_id, a.distance + 1 FROM releases a JOIN checkpoint c ON c.id = a.cp WHERE c.parent_id IS NOT NULL
),
selected(cp, distance, layer) AS (
  SELECT cp, distance, 0 FROM history UNION ALL SELECT cp, distance, 1 FROM releases
)`;

/**
 * The versions of each node that the chain shows at the oldest checkpoint asked for or later, with
 * their links. A pinned release's rows count as there from the start.
 */
const HISTORY_ENTRIES = `${selectedFrom(CHECKPOINT)},
versions AS (
  SELECT r.id, r.node_id, r.op, CASE WHEN s.layer = 0 THEN s.cp ELSE 0 END AS since,
    lag(CASE WHEN s.layer = 0 THEN s.cp ELSE 0 END) OVER (PARTITION BY r.node_id ORDER BY s.layer, s.distance, r.seq DESC) AS until
  FROM selected s JOIN revision r ON r.checkpoint_id = s.cp
)
SELECT r.id, r.node_id, r.title, r.body, r.value, k.predicate, v.since, v.until, a.name, a.target
FROM versions v JOIN revision r ON r.id = v.id JOIN node k ON k.id = r.node_id
LEFT JOIN role a ON a.rev = r.id
WHERE v.op = 'put' AND (v.until IS NULL OR v.until > ?) AND (v.until IS NULL OR v.until > v.since)
ORDER BY ${FIRST_WRITTEN}, r.id`;

/**
 * The newest change of each node along the room's chain and its pinned releases, the room's own
 * first, where a removal hides what is older.
 */
const candidatesFrom = (start: string) => `${selectedFrom(start)},
ranked AS (
  SELECT r.*, row_number() OVER (PARTITION BY r.node_id ORDER BY s.layer, s.distance, r.seq DESC) AS n
  FROM selected s JOIN revision r ON r.checkpoint_id = s.cp
)
SELECT r.id, r.node_id, k.kind, k.predicate, r.origin, r.title, r.body, r.value, r.pos, coalesce(l.title, '') AS source,
  (SELECT count(*) FROM ranked e WHERE e.node_id = r.node_id) - 1 AS earlier,
  c.collection_id, c.input_hash = '' AND c.collection_id IS NULL AS edited
FROM ranked r JOIN node k ON k.id = r.node_id
JOIN checkpoint c ON c.id = r.checkpoint_id LEFT JOIN collection l ON l.id = c.collection_id
WHERE r.n = 1 AND r.op = 'put'
ORDER BY ${FIRST_WRITTEN}`;

const CHAIN = `WITH RECURSIVE
history(cp, distance) AS (
  SELECT ?, 0
  UNION ALL
  SELECT c.parent_id, h.distance + 1 FROM history h JOIN checkpoint c ON c.id = h.cp WHERE c.parent_id IS NOT NULL
)
SELECT c.id, c.parent_id, c.created_at, c.cause, c.through_pos, c.input_hash, c.rewound_from, c.summary,
  (SELECT json_group_array(json_object('collectionId', p.collection_id, 'release', p.release)) FROM pin p WHERE p.checkpoint_id = c.id) AS pins
FROM history h JOIN checkpoint c ON c.id = h.cp ORDER BY h.distance`;

const STORED = `WITH RECURSIVE
history(chat_id, cp) AS (
  SELECT chat_id, head FROM room
  UNION
  SELECT h.chat_id, p.id FROM history h JOIN checkpoint c ON c.id = h.cp
  JOIN checkpoint p ON p.id IN (c.parent_id, c.rewound_from)
)
SELECT h.chat_id, max(coalesce(c.created_at, 0)) AS at
FROM history h JOIN checkpoint c ON c.id = h.cp
WHERE EXISTS (SELECT 1 FROM revision r WHERE r.checkpoint_id = c.id)
GROUP BY h.chat_id ORDER BY at DESC, h.chat_id`;

const RELEASE_RULES = `WITH RECURSIVE
chain(cp, distance) AS (
  SELECT ?, 0
  UNION ALL
  SELECT c.parent_id, a.distance + 1 FROM chain a JOIN checkpoint c ON c.id = a.cp WHERE c.parent_id IS NOT NULL
),
ranked AS (
  SELECT r.*, row_number() OVER (PARTITION BY r.node_id ORDER BY a.distance, r.seq DESC) AS n
  FROM chain a JOIN revision r ON r.checkpoint_id = a.cp
)
SELECT r.id, r.node_id, r.title, r.body FROM ranked r WHERE r.n = 1 AND r.op = 'put'
ORDER BY ${FIRST_WRITTEN}`;

/** An ID that says nothing about what it names. */
export const newId = () => `${Date.now().toString(36)}${Math.random().toString(36).slice(2, 12)}`;

/** SQLite takes at most 999 parameters a statement on older Android. */
const PARAMETERS = 900;

/** The rows in runs that one insert of so many columns takes. */
export function chunks<T>(rows: ReadonlyArray<T>, columns: number): Array<Array<T>> {
  const size = Math.max(1, Math.floor(PARAMETERS / columns));
  const out: Array<Array<T>> = [];
  for (let at = 0; at < rows.length; at += size) {
    out.push(rows.slice(at, at + size));
  }
  return out;
}

/** The pins of a row of the chain, which its query puts together as JSON. */
function pinsOf(json: string): Array<{ collectionId: string; release: number | null }> {
  const pins: unknown = JSON.parse(json || '[]');
  return (Array.isArray(pins) ? pins : []).flatMap((each: unknown) =>
    isRecord(each) && typeof each.collectionId === 'string'
      ? [
          {
            collectionId: each.collectionId,
            release: typeof each.release === 'number' ? each.release : null,
          },
        ]
      : [],
  );
}

const text = (value: PalaceSqlValue | undefined): string =>
  typeof value === 'string' ? value : '';
const number = (value: PalaceSqlValue | undefined): number =>
  typeof value === 'number' ? value : 0;

/** The graph on the plugin's database. Call it once the database is ready (store/open.ts). */
export function createGraph(db: PalaceDatabase, orm: Orm): Graph {
  /** Adds a checkpoint after `parentId` to a collection's chain, or to a room's. Resolves to its ID. */
  async function addCheckpoint(
    tx: Orm,
    parentId: number | null,
    collectionId: string | null,
    cause: CheckpointCause | null = null,
    rewoundFrom: number | null = null,
  ): Promise<number> {
    const [added] = await tx
      .insert(checkpoint)
      .values({
        parentId,
        collectionId,
        throughPos: 0,
        inputHash: '',
        createdAt: Date.now(),
        cause,
        rewoundFrom,
      })
      .returning({ id: checkpoint.id });
    return added.id;
  }

  /**
   * The IDs of the collections there are. What a writer read before its transaction may name one
   * deleted since, which it must not pin again.
   */
  const collectionIds = async (tx: Orm) =>
    new Set((await tx.select({ id: collection.id }).from(collection)).map((row) => row.id));

  async function candidatesOf(sql: string, key: string | number): Promise<Array<Candidate>> {
    const rows = await db.query(sql, [key]);
    return rows.map((row) => ({
      revision: number(row.id),
      nodeId: text(row.node_id),
      kind: text(row.kind),
      predicate: text(row.predicate),
      origin: text(row.origin),
      title: text(row.title),
      body: text(row.body),
      value: typeof row.value === 'string' ? row.value : null,
      pos: number(row.pos),
      source: text(row.source),
      earlier: number(row.earlier),
      collectionId: typeof row.collection_id === 'string' ? row.collection_id : null,
      edited: number(row.edited) === 1,
    }));
  }

  /** Adds a release that holds the changes, and moves the collection's head to it. */
  function release(from: Collection, changes: ReadonlyArray<RuleChange>): Promise<Collection> {
    return orm.transaction(async (tx) => {
      const head = await addCheckpoint(tx, from.head, from.id);
      const nodes = changes.flatMap((change) =>
        change.op === 'put' && change.first
          ? [{ id: change.nodeId, kind: 'rule' as const, predicate: 'rule' }]
          : [],
      );
      for (const rows of chunks(nodes, Object.keys(getTableColumns(node)).length)) {
        await tx.insert(node).values(rows);
      }
      const revisions = changes.map((change, seq) => ({
        checkpointId: head,
        seq,
        pos: 0,
        nodeId: change.nodeId,
        op: change.op,
        origin: 'authored' as const,
        audience: 'public' as const,
        ...(change.op === 'put' ? { title: change.title, body: change.body } : null),
      }));
      for (const rows of chunks(revisions, Object.keys(getTableColumns(revision)).length)) {
        await tx.insert(revision).values(rows);
      }
      const moved = await tx
        .update(collection)
        .set({ head })
        .where(and(eq(collection.id, from.id), eq(collection.head, from.head)))
        .returning({ head: collection.head });
      if (!moved.length) {
        throw staleHead(`Collection ${from.id} has a newer release than ${from.head}`);
      }
      return { ...from, head };
    });
  }

  return {
    async stored() {
      const rows = await db.query(STORED);
      return rows.map((row) => ({ chatId: text(row.chat_id), at: number(row.at) }));
    },

    async deleteRoom(chatId) {
      await orm.delete(room).where(eq(room.chatId, chatId));
    },

    collections: () => orm.select().from(collection).orderBy(collection.title, collection.id),

    createCollection(title, id = newId()) {
      return orm.transaction(async (tx) => {
        const head = await addCheckpoint(tx, null, id);
        await tx.insert(collection).values({ id, title, head });
        return { id, title, head };
      });
    },

    async renameCollection(id, title) {
      await orm.update(collection).set({ title }).where(eq(collection.id, id));
    },

    async deleteCollection(id) {
      await orm.batch([
        orm.delete(pin).where(eq(pin.collectionId, id)),
        orm.delete(collection).where(eq(collection.id, id)),
      ]);
    },

    async rules(from) {
      const rows = await db.query(RELEASE_RULES, [from]);
      return rows.map((row) => ({
        nodeId: text(row.node_id),
        revision: number(row.id),
        title: text(row.title),
        body: text(row.body),
      }));
    },

    putRule: (from, draft) =>
      release(from, [
        {
          nodeId: draft.nodeId ?? newId(),
          op: 'put',
          title: draft.title,
          body: draft.body,
          first: !draft.nodeId,
        },
      ]),

    addRules: (from, drafts) =>
      release(
        from,
        drafts.map(({ title, body }) => ({ nodeId: newId(), op: 'put', title, body, first: true })),
      ),

    removeRule: (from, nodeId) => release(from, [{ nodeId, op: 'remove' }]),

    async room(chatId) {
      const rows = await orm.select().from(room).where(eq(room.chatId, chatId));
      return rows.length ? rows[0] : null;
    },

    async pins(chatId) {
      const rows = await db.query(PINS, [chatId]);
      return new Map(rows.map((row) => [text(row.collection_id), number(row.release)]));
    },

    pin(chatId, from, collectionId, to) {
      return orm.transaction(async (tx) => {
        if (!(await collectionIds(tx)).has(collectionId)) {
          throw staleHead(`Collection ${collectionId} was deleted`);
        }
        let current = from;
        if (!current) {
          const created = {
            chatId,
            head: await addCheckpoint(tx, null, null),
            historyRev: newId(),
          };
          const added = await tx
            .insert(room)
            .values(created)
            .onConflictDoNothing()
            .returning({ head: room.head });
          if (!added.length) {
            throw staleHead(`Room ${chatId} already has a head`);
          }
          current = created;
        }
        const head = await addCheckpoint(tx, current.head, null, 'pin');
        await tx.insert(pin).values({ checkpointId: head, collectionId, release: to });
        const moved = await tx
          .update(room)
          .set({ head })
          .where(
            and(
              eq(room.chatId, chatId),
              eq(room.head, current.head),
              eq(room.historyRev, current.historyRev),
            ),
          )
          .returning({ head: room.head });
        if (!moved.length) {
          throw staleHead(`Room ${chatId} has moved on from checkpoint ${current.head}`);
        }
        return { ...current, head };
      });
    },

    async rebase(chatId, from, onto, rewind = false) {
      const pinsAt = async (head: number | null) =>
        new Map(
          (head === null ? [] : await db.query(PINS_AT, [head])).map((row) => [
            text(row.collection_id),
            number(row.release),
          ]),
        );
      const kept = from ? await pinsAt(from.head) : null;
      const base = await pinsAt(onto);
      const differing = kept
        ? [...new Set([...kept.keys(), ...base.keys()])]
            .filter((id) => kept.get(id) !== base.get(id))
            .map((id) => ({ collectionId: id, release: kept.get(id) ?? null }))
        : [];
      return orm.transaction(async (tx) => {
        const existing = await collectionIds(tx);
        const changed = differing.filter((each) => existing.has(each.collectionId));
        let head =
          rewind && from
            ? await addCheckpoint(tx, onto, null, 'rewind', from.head)
            : (onto ?? (await addCheckpoint(tx, null, null)));
        if (changed.length) {
          if (!rewind) {
            head = await addCheckpoint(tx, head, null, 'pin');
          }
          await tx.insert(pin).values(changed.map((each) => ({ checkpointId: head, ...each })));
        }
        const next = { chatId, head, historyRev: newId() };
        const moved = from
          ? await tx
              .update(room)
              .set({ head, historyRev: next.historyRev })
              .where(
                and(
                  eq(room.chatId, chatId),
                  eq(room.head, from.head),
                  eq(room.historyRev, from.historyRev),
                ),
              )
              .returning({ head: room.head })
          : await tx.insert(room).values(next).onConflictDoNothing().returning({ head: room.head });
        if (!moved.length) {
          throw staleHead(
            `Room ${chatId} has moved on from checkpoint ${from ? from.head : 'none'}`,
          );
        }
        await tx
          .update(extractionWork)
          .set({ ticket: null, batchKey: null })
          .where(eq(extractionWork.chatId, chatId));
        return next;
      });
    },

    async reset(chatId, from) {
      const pinned = from ? await db.query(PINS_AT, [from.head]) : [];
      return orm.transaction(async (tx) => {
        const existing = await collectionIds(tx);
        const kept = pinned.filter((row) => existing.has(text(row.collection_id)));
        const [added] = await tx
          .insert(checkpoint)
          .values({
            parentId: null,
            collectionId: null,
            throughPos: 0,
            inputHash: chainHash('', []),
            createdAt: Date.now(),
            cause: 'reset',
          })
          .returning({ id: checkpoint.id });
        if (kept.length) {
          await tx.insert(pin).values(
            kept.map((row) => ({
              checkpointId: added.id,
              collectionId: text(row.collection_id),
              release: number(row.release),
            })),
          );
        }
        const next = { chatId, head: added.id, historyRev: newId() };
        const moved = from
          ? await tx
              .update(room)
              .set({ head: next.head, historyRev: next.historyRev })
              .where(
                and(
                  eq(room.chatId, chatId),
                  eq(room.head, from.head),
                  eq(room.historyRev, from.historyRev),
                ),
              )
              .returning({ head: room.head })
          : await tx.insert(room).values(next).onConflictDoNothing().returning({ head: room.head });
        if (!moved.length) {
          throw staleHead(
            `Room ${chatId} has moved on from checkpoint ${from ? from.head : 'none'}`,
          );
        }
        await tx
          .update(extractionWork)
          .set({ ticket: null, batchKey: null })
          .where(eq(extractionWork.chatId, chatId));
        return next;
      });
    },

    candidates: (chatId) => candidatesOf(candidatesFrom(ROOM_HEAD), chatId),

    async historyEntries(head, oldest) {
      const rows = await db.query(HISTORY_ENTRIES, [head, oldest]);
      const entries = new Map<number, HistoricalEntry>();
      for (const row of rows) {
        const revision = number(row.id);
        let entry = entries.get(revision);
        if (!entry) {
          entry = {
            revision,
            nodeId: text(row.node_id),
            title: text(row.title),
            body: text(row.body),
            predicate: text(row.predicate),
            value: typeof row.value === 'string' ? row.value : null,
            from: number(row.since),
            until: typeof row.until === 'number' ? row.until : null,
            roles: [],
          };
          entries.set(revision, entry);
        }
        if (typeof row.target === 'string') {
          entry.roles.push({ name: text(row.name), target: row.target });
        }
      }
      return [...entries.values()];
    },

    async chain(checkpointId) {
      const rows = await db.query(CHAIN, [checkpointId]);
      return rows.map((row) => ({
        id: number(row.id),
        parentId: typeof row.parent_id === 'number' ? row.parent_id : null,
        at: number(row.created_at),
        cause: CHECKPOINT_CAUSES.find((cause) => cause === row.cause) ?? null,
        throughPos: number(row.through_pos),
        learned: text(row.input_hash) !== '',
        rewoundFrom: typeof row.rewound_from === 'number' ? row.rewound_from : null,
        summary: text(row.summary),
        pins: pinsOf(text(row.pins)),
      }));
    },
  };
}
