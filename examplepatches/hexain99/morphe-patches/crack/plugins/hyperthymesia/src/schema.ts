// The plugin's tables, from which migrations.mjs writes its migrations.
//
// `opt_in` is the per-room choice of whether to use the plugin, `setting` what every room shares,
// and `chat_override` names the rooms that use it without memories in their messages. `delivery` records
// the reminders the newest reply to a message was written with, and `chat_name` what the rooms'
// chats are called. The rest is the memory graph: checkpoints form chains, one per room and one per
// collection, and every change is a revision that belongs to one checkpoint and is never updated. A
// room reads the changes along its own chain plus those of the collections its chain pins
// (store/view.ts).
import { sql } from 'drizzle-orm/sql';
import {
  check,
  foreignKey,
  index,
  integer,
  primaryKey,
  sqliteTable,
  text,
  unique,
} from 'drizzle-orm/sqlite-core';
import type { AnySQLiteColumn } from 'drizzle-orm/sqlite-core';

/** The rooms whose player chose whether they use this plugin, which they do when `on`. A room without a row follows the `opt_in.default` setting. */
export const optIn = sqliteTable('opt_in', {
  chatId: text('chat_id').primaryKey(),
  on: integer('on', { mode: 'boolean' }).notNull().default(true),
});

/** The rooms that use the plugin without memories in their messages, as `inline` off, from when that was a switch of its own (room/choice.ts). */
export const chatOverride = sqliteTable(
  'chat_override',
  {
    chatId: text('chat_id').notNull(),
    name: text('name').notNull(),
    on: integer('on', { mode: 'boolean' }).notNull(),
  },
  (table) => [primaryKey({ columns: [table.chatId, table.name] })],
);

/**
 * The reminders the newest reply to a stored message was written with, by the room that is open and
 * the message's ID: what it was sent with, or what a reroll gave it since. What the message itself
 * holds is the chat plugin's record.
 */
export const delivery = sqliteTable(
  'delivery',
  {
    chatId: text('chat_id').notNull(),
    messageId: text('message_id').notNull(),
    /**
     * The exact text versions before the chat plugin's record added to the message, which a failed
     * edit may have left in it. Empty in rows written since.
     */
    addition: text('addition').notNull().default(''),
    /** The reminders the addition was made of, in its order: a JSON list of their entries' node IDs and titles and how each was recalled. */
    reminders: text('reminders').notNull().default('[]'),
    /** The node IDs of the entries the player took out while editing the message, which a reroll of its reply leaves out: a JSON list. */
    excluded: text('excluded').notNull().default('[]'),
  },
  (table) => [primaryKey({ columns: [table.chatId, table.messageId] })],
);

/**
 * What wrote a room's checkpoint: a batch learned on a wake or by 지금 배우기, the player's
 * review of the stored memories, which covers no message of its own, the player's edit, delete,
 * or 되돌리기 of an entry, a collection turned on, off, or to another release, a rewind after the
 * chat was rewritten, taking out what messages the player deleted supported, or the player's reset
 * of everything the room remembered.
 */
export const CHECKPOINT_CAUSES = [
  'learn',
  'learn_now',
  'review',
  'edit',
  'delete',
  'restore',
  'pin',
  'rewind',
  'forget',
  'reset',
] as const;
export type CheckpointCause = (typeof CHECKPOINT_CAUSES)[number];

/**
 * A checkpoint has one predecessor, except a root. A room's chain has no collection; a collection's
 * release is a checkpoint of that collection's own chain.
 */
export const checkpoint = sqliteTable(
  'checkpoint',
  {
    id: integer('id').primaryKey(),
    parentId: integer('parent_id').references((): AnySQLiteColumn => checkpoint.id),
    collectionId: text('collection_id'),
    /** The last message position the checkpoint covers. */
    throughPos: integer('through_pos').notNull(),
    inputHash: text('input_hash').notNull(),
    /** When it was written, in milliseconds since 1970. */
    createdAt: integer('created_at'),
    /** What wrote it, for the room's change history. Null for a room's empty root and for a collection's release. */
    cause: text('cause').$type<CheckpointCause>(),
    /** For a rewind: the head the room left, whose checkpoints after this one's parent it no longer reads. Null once that head was deleted (store/sweep.ts). */
    rewoundFrom: integer('rewound_from').references((): AnySQLiteColumn => checkpoint.id),
    /** For a learned batch or a review: the model's summary, in Korean, of what it stored. Null when it stored nothing or was written before this was kept. */
    summary: text('summary'),
    /** For a checkpoint with an input hash: how many messages at the chat's start no request read for how the characters speak. Null when it was written before this was kept, which means all it covers. */
    speechUnread: integer('speech_unread'),
    /** For what took out deleted messages: their positions, as the chat was numbered before. Null when it was written before this was kept. */
    deletedPos: text('deleted_pos', { mode: 'json' }).$type<Array<number>>(),
  },
  (table) => [
    check('checkpoint_through_pos', sql`${table.throughPos} >= 0`),
    check(
      'checkpoint_parent_older',
      sql`${table.parentId} IS NULL OR ${table.parentId} < ${table.id}`,
    ),
    // What a pin and a collection's head refer to: a release of that collection.
    unique('checkpoint_release').on(table.collectionId, table.id),
    index('checkpoint_parent').on(table.parentId),
  ],
);

/** A collection of authored lore: its name, and its newest release. */
export const collection = sqliteTable(
  'collection',
  {
    id: text('id').primaryKey(),
    title: text('title').notNull(),
    head: integer('head').notNull(),
  },
  (table) => [
    foreignKey({
      columns: [table.id, table.head],
      foreignColumns: [checkpoint.collectionId, checkpoint.id],
    }),
  ],
);

/** One head per room, by the ID of the chat that is open. */
export const room = sqliteTable('room', {
  chatId: text('chat_id').primaryKey(),
  head: integer('head')
    .notNull()
    .references(() => checkpoint.id),
  /** Changes when the room's selected history is rewritten, so a writer that read the old one fails. */
  historyRev: text('history_rev').notNull(),
});

/** The name Crack last gave the chat of a room, which it no longer gives once the chat is deleted. */
export const chatName = sqliteTable('chat_name', {
  chatId: text('chat_id').primaryKey(),
  name: text('name').notNull(),
});

/**
 * That a room's chain uses a collection from this checkpoint on, with the release that was its newest
 * then. The room reads the collection's newest release. No release turns the collection off.
 */
export const pin = sqliteTable(
  'pin',
  {
    checkpointId: integer('checkpoint_id')
      .notNull()
      .references(() => checkpoint.id),
    collectionId: text('collection_id').notNull(),
    release: integer('release'),
  },
  (table) => [
    primaryKey({ columns: [table.checkpointId, table.collectionId] }),
    foreignKey({
      columns: [table.collectionId, table.release],
      foreignColumns: [checkpoint.collectionId, checkpoint.id],
    }),
  ],
);

export const NODE_KINDS = ['entity', 'scene', 'rule', 'state', 'promise', 'report'] as const;
export type NodeKind = (typeof NODE_KINDS)[number];

/** A stable identity. It holds no text that changes or that a search reads. */
export const node = sqliteTable(
  'node',
  {
    id: text('id').primaryKey(),
    kind: text('kind').$type<NodeKind>().notNull(),
    predicate: text('predicate').notNull(),
  },
  // 'knowledge' is a kind the learner no longer writes. SQLite changes a check only by rebuilding
  // the table, which foreign keys refuse inside a migration's transaction, so the check keeps it.
  (table) => [
    check(
      'node_kind',
      sql`${table.kind} IN ('entity','scene','rule','state','promise','report','knowledge')`,
    ),
  ],
);

export const REVISION_OPS = ['put', 'remove'] as const;
export type RevisionOp = (typeof REVISION_OPS)[number];

export const ORIGINS = ['authored', 'player', 'scene', 'inferred'] as const;
export type Origin = (typeof ORIGINS)[number];

/** One change to a node: what it says from this checkpoint on, or that it is gone. Never updated. */
export const revision = sqliteTable(
  'revision',
  {
    id: integer('id').primaryKey(),
    checkpointId: integer('checkpoint_id')
      .notNull()
      .references(() => checkpoint.id),
    /** Orders the changes of one checkpoint. */
    seq: integer('seq').notNull(),
    /** The message position that supports the change. */
    pos: integer('pos').notNull(),
    nodeId: text('node_id')
      .notNull()
      .references(() => node.id),
    op: text('op').$type<RevisionOp>().notNull(),
    origin: text('origin').$type<Origin>().notNull(),
    /** Always 'public'. SQLite drops a column only by rebuilding the table, which foreign keys refuse inside a migration's transaction. */
    audience: text('audience').$type<'public'>().notNull(),
    title: text('title'),
    body: text('body'),
    value: text('value'),
  },
  (table) => [
    check('revision_seq', sql`${table.seq} >= 0`),
    check('revision_pos', sql`${table.pos} >= 0`),
    check('revision_op', sql`${table.op} IN ('put','remove')`),
    check('revision_origin', sql`${table.origin} IN ('authored','player','scene','inferred')`),
    check('revision_audience', sql`${table.audience} IN ('public','restricted')`),
    check(
      'revision_content',
      sql`(${table.op} = 'put' AND ${table.title} IS NOT NULL AND ${table.body} IS NOT NULL) OR (${table.op} = 'remove' AND ${table.title} IS NULL AND ${table.body} IS NULL AND ${table.value} IS NULL)`,
    ),
    unique('revision_order').on(table.checkpointId, table.seq),
    unique('revision_of_node').on(table.nodeId, table.id),
  ],
);

/**
 * A named link from one revision to another node, such as a promise's actor. It belongs to the
 * revision it leaves. `exactRev` pins what the target said, as what a report is about must.
 */
export const role = sqliteTable(
  'role',
  {
    rev: integer('rev')
      .notNull()
      .references(() => revision.id),
    name: text('name').notNull(),
    target: text('target')
      .notNull()
      .references(() => node.id),
    exactRev: integer('exact_rev'),
  },
  (table) => [
    primaryKey({ columns: [table.rev, table.name, table.target] }),
    foreignKey({
      columns: [table.target, table.exactRev],
      foreignColumns: [revision.nodeId, revision.id],
    }),
    index('incoming').on(table.target, table.name, table.rev),
  ],
);

/** An excerpt of one message, as half-open Unicode code points of its clean text. Several changes may cite it. */
export const span = sqliteTable(
  'span',
  {
    id: integer('id').primaryKey(),
    checkpointId: integer('checkpoint_id')
      .notNull()
      .references(() => checkpoint.id),
    pos: integer('pos').notNull(),
    messageHash: text('message_hash').notNull(),
    lo: integer('lo').notNull(),
    hi: integer('hi').notNull(),
    quote: text('quote').notNull(),
  },
  (table) => [
    check('span_pos', sql`${table.pos} >= 0`),
    check('span_lo', sql`${table.lo} >= 0`),
    check('span_hi', sql`${table.hi} > ${table.lo}`),
    unique('span_place').on(table.checkpointId, table.pos, table.lo, table.hi),
  ],
);

export const evidence = sqliteTable(
  'evidence',
  {
    rev: integer('rev')
      .notNull()
      .references(() => revision.id),
    spanId: integer('span_id')
      .notNull()
      .references(() => span.id),
  },
  (table) => [primaryKey({ columns: [table.rev, table.spanId] })],
);

export const CUE_KINDS = ['alias', 'phrase', 'question', 'action', 'condition'] as const;
export type CueKind = (typeof CUE_KINDS)[number];

/** Words a revision is found by. They are never shown or sent, and prove nothing. */
export const cue = sqliteTable(
  'cue',
  {
    rev: integer('rev')
      .notNull()
      .references(() => revision.id),
    kind: text('kind').$type<CueKind>().notNull(),
    term: text('term').notNull(),
  },
  (table) => [
    primaryKey({ columns: [table.rev, table.kind, table.term] }),
    check('cue_kind', sql`${table.kind} IN ('alias','phrase','question','action','condition')`),
  ],
);

/**
 * The one piece of learning under way in a room: how far the chat's completed turns reach, and the
 * ticket of the attempt a model was asked in. A fork starts with its own.
 */
export const extractionWork = sqliteTable('extraction_work', {
  chatId: text('chat_id')
    .primaryKey()
    .references(() => room.chatId, { onDelete: 'cascade' }),
  target: integer('target').notNull(),
  ticket: text('ticket'),
  /** No longer written: the ticket alone names the attempt. */
  batchKey: text('batch_key'),
});

/**
 * What the plugin keeps for every room, by name: the switches and learning choices, the encoder pack rooms find by semantic search with
 * (`encoder`, '' for none), and the AI connections and models they ask.
 */
export const setting = sqliteTable('setting', {
  name: text('name').primaryKey(),
  value: text('value').notNull(),
});

/**
 * The vector an encoder gave a text, for finding by semantic search the revisions that say it. `space` names
 * the encoder pack and how the text was made, so vectors of different models never meet. `digest` is
 * the SHA-256 of the exact text that was encoded, in base64, so revisions with the same text share
 * one vector. `data` is the vector as signed bytes in base64. Dropping a row loses nothing: it is
 * worked out again.
 */
export const sharedVector = sqliteTable(
  'shared_vector',
  {
    space: text('space').notNull(),
    digest: text('digest').notNull(),
    data: text('data').notNull(),
  },
  (table) => [primaryKey({ columns: [table.space, table.digest] })],
);

/** The shared vector of a revision's text in a space, so a room that opens again hashes nothing. */
export const vectorRef = sqliteTable(
  'vector_ref',
  {
    space: text('space').notNull(),
    rev: integer('rev')
      .notNull()
      .references(() => revision.id, { onDelete: 'cascade' }),
    digest: text('digest').notNull(),
  },
  (table) => [
    primaryKey({ columns: [table.space, table.rev] }),
    foreignKey({
      columns: [table.space, table.digest],
      foreignColumns: [sharedVector.space, sharedVector.digest],
    }).onDelete('cascade'),
    index('vector_ref_vector').on(table.space, table.digest),
  ],
);
