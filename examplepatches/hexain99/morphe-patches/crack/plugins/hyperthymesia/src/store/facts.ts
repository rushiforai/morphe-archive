// What a room learned from its chat, in the memory graph (schema.ts): each batch of completed turns
// adds one checkpoint to the room's chain, with the revisions the batch supports, their roles, the
// excerpts they cite, and the words they are found by. Nothing of it is ever updated. A batch may
// also confirm a revision the room already holds: it adds an excerpt of its own to that revision's
// evidence, which only a room whose chain holds the batch reads, so a fork made before it, and the
// room itself after a rewind to before it, do not. The batch, the
// release of the work's ticket, and the move of the room's head commit together or not at all.
import { and, desc, eq, inArray, ne, sql } from 'drizzle-orm/sql';
import {
  checkpoint,
  cue,
  evidence,
  extractionWork,
  node,
  revision,
  role,
  span,
} from '../schema.ts';
import type { CheckpointCause, CueKind, NodeKind } from '../schema.ts';
import {
  changedMemory,
  CHECKPOINT,
  chunks,
  historyFrom,
  moveHead,
  placing,
  ROOM_HEAD,
  staleHead,
} from './graph.ts';
import type { RoomHead } from './graph.ts';
import { LISTED, markOf, PINNED } from './view.ts';
import type { LearnedBatch } from '../learn/history.ts';
import type { Orm } from '../../../lib/database.ts';
import { text } from '../../../lib/util.ts';

/** A link of a revision to another node. `exact` pins what the target said: a stored revision, or a change of the same batch by its index. */
export interface RoleDraft {
  name: string;
  target: string;
  exact?: number | { change: number };
}

/** An excerpt of a message's clean text, in half-open code points. */
export interface SpanDraft {
  pos: number;
  hash: string;
  lo: number;
  hi: number;
  quote: string;
}

/** One revision a batch adds. With `create` its node is new, or a mark of the standing list. */
export interface Change {
  nodeId: string;
  create?: { kind: NodeKind; predicate: string };
  title: string;
  body: string;
  value: string | null;
  roles: ReadonlyArray<RoleDraft>;
  cues: ReadonlyArray<{ kind: CueKind; term: string }>;
  /** The revision whose cues it is found by too, a stored one or a change of the same batch. */
  keeps?: RoleDraft['exact'];
  /**
   * The excerpt that supports it. A change that rests on stored revisions, by their IDs in `from`, has
   * their excerpts, and a mark of the standing list has none, only where it was made.
   */
  span: SpanDraft | { pos: number; from?: ReadonlyArray<number> };
}

/** One more excerpt that supports a stored revision as it stands. */
export interface Confirmation {
  rev: number;
  span: SpanDraft;
}

export interface Batch {
  /** The last message position the batch covers. */
  through: number;
  /** The hash of everything learned so far with this batch's messages. */
  inputHash: string;
  /** How many messages at the chat's start no request read for how the characters speak, with this batch. */
  unread: number;
  changes: ReadonlyArray<Change>;
  confirmations?: ReadonlyArray<Confirmation>;
  /** What asked for it: a wake, 지금 배우기, or the player's review of the stored memories. */
  cause: Extract<CheckpointCause, 'learn' | 'learn_now' | 'review'>;
  /** The model's summary of what it learned, or '' for none. */
  summary?: string;
}

export interface StoredRole {
  name: string;
  target: string;
  exactRev: number | null;
}

/** What goes with revisions, by revision ID. */
export interface Attached {
  roles: ReadonlyMap<number, ReadonlyArray<StoredRole>>;
  cues: ReadonlyMap<number, ReadonlyArray<string>>;
  /** The hashes of the messages each revision cites. */
  cites?: ReadonlyMap<number, ReadonlyArray<string>>;
}

/**
 * A player's change to one node, made from one of its revisions. Its origin, message position, and
 * excerpts carry over, and so does whatever `put` leaves out. With `put` null the node is gone, and
 * with 'pin' or 'unpin' it stays as it is and goes on the standing list or off it.
 */
export interface Amendment {
  from: number;
  put:
    | {
        title?: string;
        body?: string;
        value?: string | null;
        roles?: ReadonlyArray<StoredRole>;
        cues?: ReadonlyArray<{ kind: CueKind; term: string }>;
      }
    | null
    | 'pin'
    | 'unpin';
}

/** What a revision cites and is found by, to show the player. */
export interface Cited {
  quotes: Array<{ pos: number; quote: string }>;
  cues: Array<{ kind: CueKind; term: string }>;
}

/** One version of a node along a room's chain. */
export interface Version {
  revision: number;
  nodeId: string;
  /** Whether the version takes the node out. */
  removed: boolean;
  title: string;
  body: string;
  value: string | null;
  /** The message position that supports it. */
  pos: number;
  /** When it was stored, and by what. */
  at: number;
  cause: string;
}

/** What the player did: changed entries, deleted one, or took a delete back with 되돌리기. */
export type PlayerCause = Extract<CheckpointCause, 'edit' | 'delete' | 'restore'>;

export interface Facts {
  /** The batches learned along the room's chain, oldest first, also those of a chain the room shares. None for a room without a head. */
  learned(chatId: string): Promise<Array<LearnedBatch>>;
  /** Records the attempt on a batch: only the newest ticket of a room can commit. */
  begin(chatId: string, target: number, ticket: string): Promise<void>;
  /**
   * Adds the batch after `from` and moves the room's head to it. Rejects with a stale head
   * (`isStaleHead`), storing nothing, when the head, the room's history, or the ticket is no longer
   * what the attempt started with.
   */
  commit(chatId: string, from: RoomHead, ticket: string, batch: Batch): Promise<RoomHead>;
  /**
   * Adds the player's changes after `from` as one checkpoint of the room's chain and moves the
   * room's head to it, so a rewind to an earlier checkpoint takes them back. Each change must be
   * made from its node's newest revision along the chain of `from`, or for a `restore` from the one
   * its removal took away. Otherwise it rejects with a changed memory (`isChangedMemory`), storing
   * nothing. Rejects with a stale head, storing nothing, when the room moved on.
   */
  amend(
    chatId: string,
    from: RoomHead,
    changes: ReadonlyArray<Amendment>,
    cause: PlayerCause,
  ): Promise<RoomHead>;
  /**
   * Takes out of the room what only messages the chat no longer holds supported, as one checkpoint
   * after `from` that covers the chat as it reads now. `present` holds the hashes of the messages
   * it covers. A node whose newest revision cites none of them goes back to its newest revision that
   * cites one, or goes, unless something that stays links to it, other than a mark of the standing list. One that cites some of them stays
   * and cites only those. Rejects with a stale head when the room moved on.
   */
  forget(
    chatId: string,
    from: RoomHead,
    present: ReadonlyArray<string>,
    covers: { through: number; inputHash: string; unread: number; deleted: Array<number> },
  ): Promise<RoomHead>;
  /**
   * The roles and cues of the revisions, and the messages they cite for a room at checkpoint `head`.
   * A role that pins what its target said names the target's revision among `revisions` when
   * nothing but `forget` wrote the target between the two along the chain of `head`, each time
   * saying the same: a pin holds through revisions that only cite fewer messages, and through no
   * other, whatever they say.
   */
  attached(revisions: ReadonlyArray<number>, head: number | null): Promise<Attached>;
  /**
   * Of the pairs of revisions, those whose second has the title, body, value, and roles of the
   * first, as `pairKey` names them: what it cites or is found by may differ.
   */
  same(pairs: ReadonlyArray<readonly [number, number]>): Promise<Set<string>>;
  /** The excerpts, in the order of their messages, and cues of the revisions for a room at checkpoint `head`, by revision ID. */
  cited(revisions: ReadonlyArray<number>, head: number | null): Promise<Map<number, Cited>>;
  /** Every version of the nodes along the room's chain, oldest first. A rule has none: its versions are its collection's. */
  versions(chatId: string, nodeIds: ReadonlyArray<string>): Promise<Array<Version>>;
}

const LEARNED = `${historyFrom(ROOM_HEAD)}
SELECT c.id, c.through_pos, c.input_hash, c.cause, coalesce(c.speech_unread, c.through_pos) AS unread FROM history h JOIN checkpoint c ON c.id = h.cp WHERE c.input_hash != '' ORDER BY h.distance DESC`;

/** Every revision along the room's chain, oldest first, with the hashes of the messages it cites. */
const CHAIN_REVISIONS = `${historyFrom(ROOM_HEAD)}
SELECT r.id, r.node_id, r.op, (SELECT group_concat(s.message_hash, ' ') FROM evidence e JOIN span s ON s.id = e.span_id WHERE e.rev = r.id AND s.checkpoint_id IN (SELECT cp FROM history)) AS cites
FROM history h JOIN revision r ON r.checkpoint_id = h.cp ORDER BY h.distance DESC, r.seq`;

const VERSIONS = `${historyFrom(ROOM_HEAD)}
SELECT r.id, r.node_id, r.checkpoint_id, r.op, r.title, r.body, r.value, r.pos, c.created_at, c.cause
FROM history h JOIN checkpoint c ON c.id = h.cp JOIN revision r ON r.checkpoint_id = c.id
WHERE r.node_id IN (SELECT value FROM json_each(?)) ORDER BY h.distance DESC, r.seq`;

/**
 * Whether an excerpt supports a revision for a room at checkpoint `head`, where the query joins
 * both: the revision's own checkpoint wrote it, or a checkpoint of the room's chain did.
 */
const supports = (head: number | null) =>
  sql`(${span.checkpointId} = ${revision.checkpointId} OR ${span.checkpointId} IN ${chainOf(head)})`;

/** The checkpoints of the chain that ends at `head`. */
const chainOf = (head: number | null) =>
  sql`(WITH RECURSIVE chain(cp) AS (SELECT ${head} UNION ALL SELECT c.parent_id FROM chain h JOIN checkpoint c ON c.id = h.cp WHERE c.parent_id IS NOT NULL) SELECT cp FROM chain)`;

/** The excerpts that support the revisions for a room at checkpoint `head`, one row for each revision an excerpt supports. */
const citesOf = (tx: Orm, revisions: ReadonlyArray<number>, head: number | null) =>
  tx
    .select({ spanId: evidence.spanId, hash: span.messageHash })
    .from(evidence)
    .innerJoin(span, eq(span.id, evidence.spanId))
    .innerJoin(revision, eq(revision.id, evidence.rev))
    .where(and(inArray(evidence.rev, [...revisions]), supports(head)));

/** A pair of revisions, as `same` names it. */
export const pairKey = (was: number, now: number): string => `${was}>${now}`;

export function createFacts(db: PalaceDatabase, orm: Orm): Facts {
  /**
   * Adds the changes after `from` as one checkpoint of the room's chain and moves the room's head to
   * it. Each change is made from one of the node's revisions, whose origin, message position, and
   * excerpts carry over: the excerpts the room read at `from`, and with `present` only those of
   * the messages it holds.
   */
  async function amendAt(
    chatId: string,
    from: RoomHead,
    changes: ReadonlyArray<Amendment>,
    written: {
      cause: CheckpointCause;
      throughPos: number;
      inputHash: string;
      speechUnread?: number;
      deletedPos?: Array<number>;
    },
    present?: ReadonlySet<string>,
  ): Promise<RoomHead> {
    const place = await placing(db, CHECKPOINT, from.head);
    const { deletedPos = [] } = written;
    return orm.transaction(async (tx) => {
      const [added] = await tx
        .insert(checkpoint)
        .values({ parentId: from.head, collectionId: null, createdAt: Date.now(), ...written })
        .returning({ id: checkpoint.id });
      for (const [seq, change] of changes.entries()) {
        const [base] = await tx.select().from(revision).where(eq(revision.id, change.from));
        const pos = place(base.checkpointId, base.pos);
        const kept = {
          checkpointId: added.id,
          seq,
          pos: pos - deletedPos.filter((each) => each <= pos).length,
          nodeId: base.nodeId,
          origin: base.origin,
          audience: 'public' as const,
        };
        const { put } = change;
        if (put === 'pin' || put === 'unpin') {
          const nodeId = markOf(base.nodeId);
          await tx
            .insert(node)
            .values({ id: nodeId, kind: 'state', predicate: PINNED })
            .onConflictDoNothing();
          const { title, body } = base;
          const [pin] = await tx
            .insert(revision)
            .values({
              ...kept,
              nodeId,
              op: 'put',
              title,
              body,
              value: put === 'pin' ? LISTED.player : LISTED.removed,
            })
            .returning({ id: revision.id });
          await tx.insert(role).values({ rev: pin.id, name: 'subject', target: base.nodeId });
          continue;
        }
        if (!put) {
          await tx.insert(revision).values({ ...kept, op: 'remove' });
          continue;
        }
        const [stored] = await tx
          .insert(revision)
          .values({
            ...kept,
            op: 'put',
            title: put.title ?? base.title,
            body: put.body ?? base.body,
            value: put.value === undefined ? base.value : put.value,
          })
          .returning({ id: revision.id });
        const roles = put.roles ?? (await tx.select().from(role).where(eq(role.rev, base.id)));
        if (roles.length) {
          await tx.insert(role).values(
            roles.map(({ name, target, exactRev }) => ({
              rev: stored.id,
              name,
              target,
              exactRev,
            })),
          );
        }
        const cites = (await citesOf(tx, [base.id], from.head)).filter(
          (cite) => !present || present.has(cite.hash),
        );
        if (cites.length) {
          await tx.insert(evidence).values(cites.map(({ spanId }) => ({ rev: stored.id, spanId })));
        }
        const cues = put.cues ?? (await tx.select().from(cue).where(eq(cue.rev, base.id)));
        if (cues.length) {
          await tx
            .insert(cue)
            .values(cues.map(({ kind, term }) => ({ rev: stored.id, kind, term })))
            .onConflictDoNothing();
        }
      }
      return moveHead(tx, from, { ...from, head: added.id });
    });
  }

  async function same(pairs: ReadonlyArray<readonly [number, number]>): Promise<Set<string>> {
    if (!pairs.length) {
      return new Set();
    }
    const ids = [...new Set(pairs.flat())];
    const says = new Map<number, string>();
    for (const row of await orm.select().from(revision).where(inArray(revision.id, ids))) {
      says.set(row.id, JSON.stringify([row.nodeId, row.op, row.title, row.body, row.value]));
    }
    const links = new Map<number, Array<string>>();
    for (const row of await orm.select().from(role).where(inArray(role.rev, ids))) {
      links.set(
        row.rev,
        (links.get(row.rev) || []).concat(JSON.stringify([row.name, row.target, row.exactRev])),
      );
    }
    const all = (rev: number) => `${says.get(rev)}${(links.get(rev) || []).sort().join()}`;
    return new Set(
      pairs
        .filter(([was, now]) => says.has(was) && all(was) === all(now))
        .map(([was, now]) => pairKey(was, now)),
    );
  }

  return {
    same,
    async learned(chatId) {
      const rows = await db.query(LEARNED, [chatId]);
      return rows.map((row) => ({
        checkpoint: Number(row.id),
        through: Number(row.through_pos),
        hash: text(row.input_hash),
        unread: Number(row.unread),
        ...(row.cause === 'forget' ? { restart: true } : null),
      }));
    },

    async begin(chatId, target, ticket) {
      await orm
        .insert(extractionWork)
        .values({ chatId, target, ticket })
        .onConflictDoUpdate({ target: extractionWork.chatId, set: { target, ticket } });
    },

    commit(chatId, from, ticket, batch) {
      return orm.transaction(async (tx) => {
        const [added] = await tx
          .insert(checkpoint)
          .values({
            parentId: from.head,
            collectionId: null,
            throughPos: batch.through,
            inputHash: batch.inputHash,
            speechUnread: batch.unread,
            createdAt: Date.now(),
            cause: batch.cause,
            summary: batch.summary || null,
          })
          .returning({ id: checkpoint.id });
        const revisions: Array<number> = [];
        const storedAs = (said: number | { change: number }) =>
          typeof said === 'number' ? said : revisions[said.change];
        const spans = new Map<string, number>();
        const cite = async ({ pos, hash, lo, hi, quote }: SpanDraft) => {
          const place = `${pos}:${lo}:${hi}`;
          let spanId = spans.get(place);
          if (spanId === undefined) {
            const [cited] = await tx
              .insert(span)
              .values({ checkpointId: added.id, pos, messageHash: hash, lo, hi, quote })
              .returning({ id: span.id });
            spanId = cited.id;
            spans.set(place, spanId);
          }
          return spanId;
        };
        for (const [seq, change] of batch.changes.entries()) {
          if (change.create) {
            // A mark's node may be there from another chain, since its memory gives its ID.
            await tx
              .insert(node)
              .values({ id: change.nodeId, ...change.create })
              .onConflictDoNothing();
          }
          const [stored] = await tx
            .insert(revision)
            .values({
              checkpointId: added.id,
              seq,
              pos: change.span.pos,
              nodeId: change.nodeId,
              op: 'put',
              origin: 'scene',
              audience: 'public',
              title: change.title,
              body: change.body,
              value: change.value,
            })
            .returning({ id: revision.id });
          revisions.push(stored.id);
          if (change.roles.length) {
            await tx.insert(role).values(
              change.roles.map(({ name, target, exact }) => ({
                rev: stored.id,
                name,
                target,
                exactRev: exact === undefined ? null : storedAs(exact),
              })),
            );
          }
          if ('quote' in change.span) {
            await tx.insert(evidence).values({ rev: stored.id, spanId: await cite(change.span) });
          } else if (change.span.from?.length) {
            const cites = new Set(
              (await citesOf(tx, change.span.from, from.head)).map((each) => each.spanId),
            );
            for (const run of chunks([...cites], 2)) {
              await tx.insert(evidence).values(run.map((spanId) => ({ rev: stored.id, spanId })));
            }
          }
          const kept =
            change.keeps === undefined
              ? []
              : await tx
                  .select()
                  .from(cue)
                  .where(eq(cue.rev, storedAs(change.keeps)));
          const cues = [...change.cues, ...kept];
          if (cues.length) {
            await tx
              .insert(cue)
              .values(cues.map(({ kind, term }) => ({ rev: stored.id, kind, term })))
              .onConflictDoNothing();
          }
        }
        for (const confirmation of batch.confirmations || []) {
          await tx
            .insert(evidence)
            .values({ rev: confirmation.rev, spanId: await cite(confirmation.span) })
            .onConflictDoNothing();
        }
        const released = await tx
          .update(extractionWork)
          .set({ ticket: null })
          .where(and(eq(extractionWork.chatId, chatId), eq(extractionWork.ticket, ticket)))
          .returning({ chatId: extractionWork.chatId });
        if (!released.length) {
          throw staleHead(`Room ${chatId} has a newer attempt than ${ticket}`);
        }
        return moveHead(tx, from, { ...from, head: added.id });
      });
    },

    async amend(chatId, from, changes, cause) {
      for (const change of changes) {
        const newest = await orm
          .select({ id: revision.id, op: revision.op })
          .from(revision)
          .where(
            and(
              sql`${revision.nodeId} = (SELECT node_id FROM revision WHERE id = ${change.from})`,
              sql`${revision.checkpointId} IN ${chainOf(from.head)}`,
            ),
          )
          .orderBy(desc(revision.checkpointId), desc(revision.seq))
          .limit(2);
        const current = newest.find(
          ({ op }, index) => index > 0 || op === 'put' || cause !== 'restore',
        );
        if (current?.op !== 'put' || current.id !== change.from) {
          throw changedMemory(`Revision ${change.from} is no longer what room ${chatId} holds`);
        }
      }
      return amendAt(chatId, from, changes, { cause, throughPos: 0, inputHash: '' });
    },

    async forget(chatId, from, present, covers) {
      const hashes = new Set(present);
      const revisions = new Map<
        string,
        Array<{ id: number; op: string; gone: boolean; partly: boolean }>
      >();
      for (const row of await db.query(CHAIN_REVISIONS, [chatId])) {
        const cites = typeof row.cites === 'string' ? row.cites.split(' ') : [];
        const nodeId = text(row.node_id);
        revisions.set(
          nodeId,
          (revisions.get(nodeId) || []).concat({
            id: Number(row.id),
            op: text(row.op),
            gone: cites.length > 0 && !cites.some((hash) => hashes.has(hash)),
            partly: cites.some((hash) => !hashes.has(hash)),
          }),
        );
      }
      const changes = new Map<string, Amendment>();
      const current = new Map<string, number>();
      for (const [nodeId, list] of revisions) {
        const newest = list[list.length - 1];
        if (newest.op !== 'put') {
          continue;
        }
        current.set(nodeId, newest.id);
        if (!newest.gone) {
          if (newest.partly) {
            changes.set(nodeId, { from: newest.id, put: {} });
          }
          continue;
        }
        const kept = list.filter((each) => !each.gone).pop();
        if (kept?.op === 'put') {
          current.set(nodeId, kept.id);
        } else {
          current.delete(nodeId);
        }
        changes.set(
          nodeId,
          kept?.op === 'put' ? { from: kept.id, put: {} } : { from: newest.id, put: null },
        );
      }
      for (let linked = true; linked;) {
        const roles = current.size
          ? await orm
              .select({ target: role.target })
              .from(role)
              .innerJoin(revision, eq(revision.id, role.rev))
              .innerJoin(node, eq(node.id, revision.nodeId))
              .where(and(inArray(role.rev, [...current.values()]), ne(node.predicate, PINNED)))
          : [];
        const targets = new Set(roles.map((each) => each.target));
        const keep = [...changes].filter(
          ([nodeId, change]) => change.put === null && targets.has(nodeId),
        );
        keep.forEach(
          ([nodeId, change]) => (changes.delete(nodeId), current.set(nodeId, change.from)),
        );
        linked = keep.length > 0;
      }
      return amendAt(
        chatId,
        from,
        [...changes.values()],
        {
          cause: 'forget',
          throughPos: covers.through,
          inputHash: covers.inputHash,
          speechUnread: covers.unread,
          deletedPos: covers.deleted,
        },
        hashes,
      );
    },

    async attached(revisions, head) {
      const roles = new Map<number, Array<StoredRole>>();
      const cues = new Map<number, Array<string>>();
      const cites = new Map<number, Array<string>>();
      if (!revisions.length) {
        return { roles, cues, cites };
      }
      const ids = [...revisions];
      for (const row of await orm.select().from(role).where(inArray(role.rev, ids))) {
        roles.set(
          row.rev,
          (roles.get(row.rev) || []).concat({
            name: row.name,
            target: row.target,
            exactRev: row.exactRev,
          }),
        );
      }
      const pinned = [...roles.values()].flat().filter((each) => each.exactRev !== null);
      const written = pinned.length
        ? await orm
            .select({ id: revision.id, nodeId: revision.nodeId, cause: checkpoint.cause })
            .from(revision)
            .innerJoin(checkpoint, eq(checkpoint.id, revision.checkpointId))
            .where(
              and(
                inArray(revision.nodeId, [...new Set(pinned.map((each) => each.target))]),
                sql`${revision.checkpointId} IN ${chainOf(head)}`,
              ),
            )
        : [];
      /** For each pin, the target's revisions after the pinned one up to the one asked for, when only `forget` wrote them. */
      const trims = pinned.flatMap((each) => {
        const was = each.exactRev;
        if (was === null) {
          return [];
        }
        const now = written.find((row) => row.nodeId === each.target && ids.includes(row.id))?.id;
        if (now === undefined || now <= was) {
          return [];
        }
        const between = written.filter(
          (row) => row.nodeId === each.target && row.id > was && row.id <= now,
        );
        return between.every((row) => row.cause === 'forget')
          ? [{ pin: each, now, pairs: between.map((row): [number, number] => [was, row.id]) }]
          : [];
      });
      const unchanged = await same(trims.flatMap((trim) => trim.pairs));
      for (const trim of trims) {
        if (trim.pairs.every(([was, id]) => unchanged.has(pairKey(was, id)))) {
          trim.pin.exactRev = trim.now;
        }
      }
      for (const row of await orm.select().from(cue).where(inArray(cue.rev, ids))) {
        cues.set(row.rev, (cues.get(row.rev) || []).concat(row.term));
      }
      const cited = await orm
        .select({ rev: evidence.rev, hash: span.messageHash })
        .from(evidence)
        .innerJoin(span, eq(span.id, evidence.spanId))
        .innerJoin(revision, eq(revision.id, evidence.rev))
        .where(and(inArray(evidence.rev, ids), supports(head)));
      for (const row of cited) {
        cites.set(row.rev, (cites.get(row.rev) || []).concat(row.hash));
      }
      return { roles, cues, cites };
    },
    async cited(revisions, head) {
      const cited = new Map<number, Cited>();
      if (!revisions.length) {
        return cited;
      }
      const ids = [...revisions];
      const of = (rev: number): Cited => {
        const held = cited.get(rev) || { quotes: [], cues: [] };
        cited.set(rev, held);
        return held;
      };
      const quotes = await orm
        .select({
          rev: evidence.rev,
          checkpointId: span.checkpointId,
          pos: span.pos,
          quote: span.quote,
        })
        .from(evidence)
        .innerJoin(span, eq(span.id, evidence.spanId))
        .innerJoin(revision, eq(revision.id, evidence.rev))
        .where(and(inArray(evidence.rev, ids), supports(head)))
        .orderBy(span.pos, span.lo);
      const place = head === null ? null : await placing(db, CHECKPOINT, head);
      for (const row of quotes) {
        const pos = place ? place(row.checkpointId, row.pos) : row.pos;
        of(row.rev).quotes.push({ pos, quote: row.quote });
      }
      for (const row of await orm.select().from(cue).where(inArray(cue.rev, ids))) {
        of(row.rev).cues.push({ kind: row.kind, term: row.term });
      }
      return cited;
    },
    async versions(chatId, nodeIds) {
      const rows = await db.query(VERSIONS, [chatId, JSON.stringify(nodeIds)]);
      const place = await placing(db, ROOM_HEAD, chatId);
      return rows.map((row) => ({
        revision: Number(row.id),
        nodeId: text(row.node_id),
        removed: row.op !== 'put',
        title: text(row.title),
        body: text(row.body),
        value: typeof row.value === 'string' ? row.value : null,
        pos: place(Number(row.checkpoint_id), Number(row.pos)),
        at: Number(row.created_at),
        cause: text(row.cause),
      }));
    },
  };
}
