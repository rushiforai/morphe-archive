// Every room's memory as one file that only this plugin writes and reads: the memory graph's rows as
// stored, so a room comes back with its history, what it learned from which messages, and the
// collections it pins. The file is a line naming the format, then the rows' JSON gzipped as base64,
// since the device saves and opens files as text. With a password the gzipped JSON is an armored age
// file instead (age.ts). Importing gives each room and collection in the file the file's chain, and
// leaves the rest of the device's alone.
import { getTableColumns } from 'drizzle-orm';
import { inArray, sql } from 'drizzle-orm/sql';
import type { SQLiteTable } from 'drizzle-orm/sqlite-core';
import * as v from 'valibot';
import {
  CHECKPOINT_CAUSES,
  checkpoint,
  collection,
  cue,
  CUE_KINDS,
  evidence,
  extractionWork,
  node,
  NODE_KINDS,
  ORIGINS,
  pin,
  revision,
  REVISION_OPS,
  role,
  room,
  span,
} from '../schema.ts';
import { type AgeBinary, decrypt, encrypt, isAgeArmor } from '../../../lib/age.ts';
import { newId } from './graph.ts';
import type { Orm } from '../../../lib/database.ts';
import { isRecord } from '../../../lib/util.ts';
import { fromBytes, toBytes, type Binary } from '../../../lib/binary.ts';

export const MEMORY_FORMAT = 'hyperthymesia-memories';
const MEMORY_VERSION = 1;

/** In the order they are inserted, each after those its rows refer to. */
const TABLES = { checkpoint, node, collection, revision, role, span, evidence, cue, pin, room };
type Tables = typeof TABLES;
/** The rows as the database gives them, which a file of this version must be able to hold. */
type StoredTables = { [K in keyof Tables]: Tables[K]['$inferSelect'][] };

/** A row ID. Above zero, so that an imported row's ID is past every one the device has used. */
const id = v.pipe(v.number(), v.safeInteger(), v.minValue(1));
const count = v.pipe(v.number(), v.safeInteger(), v.minValue(0));
const text = v.string();
/** A column that may be null, which a row may also leave out. */
const orNull = <T extends v.GenericSchema>(schema: T) => v.nullish(schema, null);

/**
 * The tables of a version 1 file. The format is this schema, not the database's: a column the
 * database gains later reaches files only when it is added here or in a next version.
 */
const tablesSchema = v.object({
  checkpoint: v.array(
    v.object({
      id,
      parentId: orNull(id),
      collectionId: orNull(text),
      throughPos: count,
      inputHash: text,
      createdAt: orNull(v.pipe(v.number(), v.safeInteger())),
      cause: orNull(v.picklist(CHECKPOINT_CAUSES)),
      rewoundFrom: orNull(id),
      summary: orNull(text),
    }),
  ),
  node: v.array(
    v.object({ id: text, kind: v.picklist([...NODE_KINDS, 'knowledge']), predicate: text }),
  ),
  collection: v.array(v.object({ id: text, title: text, head: id })),
  revision: v.array(
    v.pipe(
      v.object({
        id,
        checkpointId: id,
        seq: count,
        pos: count,
        nodeId: text,
        op: v.picklist(REVISION_OPS),
        origin: v.picklist(ORIGINS),
        audience: v.picklist(['public', 'restricted']),
        title: orNull(text),
        body: orNull(text),
        value: orNull(text),
      }),
      v.check((row) =>
        row.op === 'put'
          ? row.title !== null && row.body !== null
          : row.title === null && row.body === null && row.value === null,
      ),
    ),
  ),
  role: v.array(v.object({ rev: id, name: text, target: text, exactRev: orNull(id) })),
  span: v.array(
    v.pipe(
      v.object({
        id,
        checkpointId: id,
        pos: count,
        messageHash: text,
        lo: count,
        hi: count,
        quote: text,
      }),
      v.check((row) => row.hi > row.lo),
    ),
  ),
  evidence: v.array(v.object({ rev: id, spanId: id })),
  cue: v.array(v.object({ rev: id, kind: v.picklist(CUE_KINDS), term: text })),
  pin: v.array(v.object({ checkpointId: id, collectionId: text, release: orNull(id) })),
  room: v.array(v.object({ chatId: text, head: id, historyRev: text })),
});
type MemoryTables = v.InferOutput<typeof tablesSchema>;

/**
 * A memory file that was read (readMemoryFile) or exported: every row has its type, and every row
 * a row refers to is in the file.
 */
export interface MemoryFile {
  format: typeof MEMORY_FORMAT;
  version: typeof MEMORY_VERSION;
  exportedAt: number;
  tables: MemoryTables;
}

/** What packing a file takes of the device's binary methods. */
export type FileBinary = Pick<Binary, 'utf8Encode' | 'utf8Decode' | 'gzip' | 'gunzip'> & AgeBinary;

/** SQLite takes at most 999 parameters a statement on older Android. */
const PARAMETERS = 900;

export async function exportMemories(orm: Orm): Promise<MemoryFile> {
  const entries = await Promise.all(
    Object.entries(TABLES).map(
      async ([name, table]) => [name, await orm.select().from(table as SQLiteTable)] as const,
    ),
  );
  return {
    format: MEMORY_FORMAT,
    version: MEMORY_VERSION,
    exportedAt: Date.now(),
    tables: Object.fromEntries(entries) as StoredTables,
  };
}

const wrong = (field: string) => new Error(`기억 파일의 ${field} 값이 잘못됨`);

/**
 * Throws unless every row a row refers to is in the file, as the database's foreign keys say. The
 * database cannot check this at an import: an ID that is not in the file may be one of the device's.
 */
function checkReferences(t: MemoryTables): void {
  const need = (ok: boolean, field: string) => {
    if (!ok) throw wrong(field);
  };
  const keyed = <T, K, V>(field: string, rows: readonly T[], entry: (row: T) => [K, V]) => {
    const map = new Map<K, V>();
    for (const row of rows) {
      const [key, value] = entry(row);
      need(!map.has(key), field);
      map.set(key, value);
    }
    return map;
  };
  /** The collection each checkpoint is a release of, null on a room's chain. */
  const checkpoints = keyed('checkpoint.id', t.checkpoint, (row) => [row.id, row.collectionId]);
  const nodes = keyed('node.id', t.node, (row) => [row.id, true]);
  /** The node each revision changes. */
  const revisions = keyed('revision.id', t.revision, (row) => [row.id, row.nodeId]);
  const spans = keyed('span.id', t.span, (row) => [row.id, true]);
  keyed('collection.id', t.collection, (row) => [row.id, true]);
  keyed('room.chatId', t.room, (row) => [row.chatId, true]);
  const releaseOf = (release: number, collectionId: string) =>
    checkpoints.get(release) === collectionId;

  for (const row of t.checkpoint) {
    need(
      row.parentId === null || (checkpoints.has(row.parentId) && row.parentId < row.id),
      'checkpoint.parentId',
    );
    need(row.rewoundFrom === null || checkpoints.has(row.rewoundFrom), 'checkpoint.rewoundFrom');
  }
  for (const row of t.collection) need(releaseOf(row.head, row.id), 'collection.head');
  for (const row of t.revision) {
    need(checkpoints.has(row.checkpointId), 'revision.checkpointId');
    need(nodes.has(row.nodeId), 'revision.nodeId');
  }
  for (const row of t.role) {
    need(revisions.has(row.rev), 'role.rev');
    need(nodes.has(row.target), 'role.target');
    need(row.exactRev === null || revisions.get(row.exactRev) === row.target, 'role.exactRev');
  }
  for (const row of t.span) need(checkpoints.has(row.checkpointId), 'span.checkpointId');
  for (const row of t.evidence) {
    need(revisions.has(row.rev), 'evidence.rev');
    need(spans.has(row.spanId), 'evidence.spanId');
  }
  for (const row of t.cue) need(revisions.has(row.rev), 'cue.rev');
  for (const row of t.pin) {
    need(checkpoints.has(row.checkpointId), 'pin.checkpointId');
    need(row.release === null || releaseOf(row.release, row.collectionId), 'pin.release');
  }
  for (const row of t.room) need(checkpoints.has(row.head), 'room.head');
}

/** The tables of a file's JSON. Throws, naming the table and column, when a value does not fit. */
function readTables(raw: unknown): MemoryTables {
  // safeParse, because parse would bring Valibot's error class, which Hermes cannot run, into the bundle.
  const result = v.safeParse(tablesSchema, raw, { abortEarly: true });
  if (!result.success) {
    const path = result.issues[0].path ?? [];
    throw wrong(
      path
        .map((item) => item.key)
        .filter((key) => typeof key === 'string')
        .join('.'),
    );
  }
  checkReferences(result.output);
  return result.output;
}

/** Whether the file's text is encrypted, and needs its password to be read. */
export const isEncrypted = isAgeArmor;

const passwordBytes = async (binary: FileBinary, password: string) =>
  toBytes(await binary.utf8Encode(password));

/** The file's text, encrypted to the password unless it is ''. */
export async function writeMemoryFile(
  binary: FileBinary,
  file: MemoryFile,
  password = '',
): Promise<string> {
  const packed = await binary.gzip(await binary.utf8Encode(JSON.stringify(file)));
  if (!password) return `${MEMORY_FORMAT}\n${packed}`;
  return encrypt(binary, await passwordBytes(binary, password), toBytes(packed));
}

/** The memory file in a file's text, with the password it was encrypted to. Throws, with why for the player, for anything else. */
export async function readMemoryFile(
  binary: FileBinary,
  text: string,
  password = '',
): Promise<MemoryFile> {
  let packed: string;
  if (isAgeArmor(text)) {
    if (!password) throw new Error('암호화된 파일임. 비밀번호를 입력하고 다시 가져와 주세요');
    packed = fromBytes(await decrypt(binary, await passwordBytes(binary, password), text));
  } else {
    const [format, rest] = text.trim().split(/\r?\n/);
    if (format !== MEMORY_FORMAT || !rest) throw new Error('Hyperthymesia 기억 파일이 아님');
    packed = rest.trim();
  }
  let raw: unknown;
  try {
    raw = JSON.parse(await binary.utf8Decode(await binary.gunzip(packed)));
  } catch {
    throw new Error('기억 파일이 손상됨');
  }
  if (!isRecord(raw) || raw.format !== MEMORY_FORMAT || !isRecord(raw.tables))
    throw new Error('Hyperthymesia 기억 파일이 아님');
  if (raw.version !== MEMORY_VERSION)
    throw new Error(`이 버전에서 읽을 수 없는 기억 파일 (버전 ${String(raw.version)})`);
  return {
    format: MEMORY_FORMAT,
    version: MEMORY_VERSION,
    exportedAt: typeof raw.exportedAt === 'number' ? raw.exportedAt : 0,
    tables: readTables(raw.tables),
  };
}

function chunks<T>(rows: readonly T[], columns: number): T[][] {
  const size = Math.max(1, Math.floor(PARAMETERS / columns));
  const out: T[][] = [];
  for (let at = 0; at < rows.length; at += size) out.push(rows.slice(at, at + size));
  return out;
}

const byId = <T extends { id: number }>(rows: readonly T[]) =>
  rows.slice().sort((a, b) => a.id - b.id);

/**
 * Adds the file's rows in one transaction, with checkpoint, revision, and excerpt IDs past every one
 * the device has used, so nothing that remembers an old ID meets a new row under it. A revision
 * with the text of one on the device gets that one's vectors. Each room and
 * collection in the file moves its head to the file's; a room's writers that read the old head fail.
 * Resolves to the rooms that changed.
 */
export function importMemories(orm: Orm, file: MemoryFile): Promise<string[]> {
  // An older file may hold rows of who knew what, a kind the room no longer reads.
  const nodes = file.tables.node.flatMap((row) =>
    row.kind === 'knowledge' ? [] : [{ ...row, kind: row.kind }],
  );
  const knowledge = new Set(
    file.tables.node.filter((row) => row.kind === 'knowledge').map((row) => row.id),
  );
  const dropped = new Set(
    file.tables.revision.filter((row) => knowledge.has(row.nodeId)).map((row) => row.id),
  );
  const t = {
    ...file.tables,
    node: nodes,
    revision: file.tables.revision
      .filter((row) => !dropped.has(row.id))
      .map((row) => ({ ...row, audience: 'public' as const })),
    role: file.tables.role.filter((row) => !dropped.has(row.rev)),
    evidence: file.tables.evidence.filter((row) => !dropped.has(row.rev)),
    cue: file.tables.cue.filter((row) => !dropped.has(row.rev)),
  };
  return orm.transaction(async (tx) => {
    const top = async (table: typeof checkpoint | typeof revision | typeof span) =>
      (await tx.select({ id: sql<number>`coalesce(max(${table.id}), 0)` }).from(table))[0].id;
    const [c, r, s] = [await top(checkpoint), await top(revision), await top(span)];
    const C = (id: number | null) => (id === null ? null : id + c);
    const R = (id: number | null) => (id === null ? null : id + r);
    const fits = (rows: readonly { id: number }[], offset: number) =>
      rows.every((row) => Number.isSafeInteger(row.id + offset));
    if (!fits(t.checkpoint, c) || !fits(t.revision, r) || !fits(t.span, s))
      throw new Error('기억 파일의 ID가 너무 커서 가져올 수 없음');
    const insert = async <T extends Record<string, unknown>>(
      table: SQLiteTable,
      rows: readonly T[],
      write: (chunk: T[]) => Promise<unknown>,
    ) => {
      for (const chunk of chunks(rows, Object.keys(getTableColumns(table)).length))
        await write(chunk);
    };

    await insert(
      checkpoint,
      byId(t.checkpoint).map((row) => ({
        ...row,
        id: row.id + c,
        parentId: C(row.parentId),
        rewoundFrom: C(row.rewoundFrom),
      })),
      (rows) => tx.insert(checkpoint).values(rows),
    );
    await insert(node, t.node, (rows) => tx.insert(node).values(rows).onConflictDoNothing());
    await insert(
      collection,
      t.collection.map((row) => ({ ...row, head: row.head + c })),
      (rows) =>
        tx
          .insert(collection)
          .values(rows)
          .onConflictDoUpdate({
            target: collection.id,
            set: { title: sql`excluded.title`, head: sql`excluded.head` },
          }),
    );
    await insert(
      revision,
      byId(t.revision).map((row) => ({
        ...row,
        id: row.id + r,
        checkpointId: row.checkpointId + c,
      })),
      (rows) => tx.insert(revision).values(rows),
    );
    await insert(
      role,
      t.role.map((row) => ({ ...row, rev: row.rev + r, exactRev: R(row.exactRev) })),
      (rows) => tx.insert(role).values(rows),
    );
    await insert(
      span,
      t.span.map((row) => ({ ...row, id: row.id + s, checkpointId: row.checkpointId + c })),
      (rows) => tx.insert(span).values(rows),
    );
    await insert(
      evidence,
      t.evidence.map((row) => ({ rev: row.rev + r, spanId: row.spanId + s })),
      (rows) => tx.insert(evidence).values(rows),
    );
    await insert(
      cue,
      t.cue.map((row) => ({ ...row, rev: row.rev + r })),
      (rows) => tx.insert(cue).values(rows),
    );
    await insert(
      pin,
      t.pin.map((row) => ({ ...row, checkpointId: row.checkpointId + c, release: C(row.release) })),
      (rows) => tx.insert(pin).values(rows),
    );
    await insert(
      room,
      t.room.map((row) => ({ chatId: row.chatId, head: row.head + c, historyRev: newId() })),
      (rows) =>
        tx
          .insert(room)
          .values(rows)
          .onConflictDoUpdate({
            target: room.chatId,
            set: { head: sql`excluded.head`, historyRev: sql`excluded.history_rev` },
          }),
    );
    // An imported revision that says what one on the device says shares its vectors, so nothing is
    // encoded again once the chain the file replaced is deleted (sweep.ts). The text that is encoded
    // is made of the title and body alone (embed/packs.ts).
    await tx.run(
      sql`INSERT INTO vector_ref (space, rev, digest) SELECT DISTINCT f.space, n.id, f.digest FROM revision n JOIN revision o ON o.title = n.title AND o.body = n.body AND o.id <= ${r} JOIN vector_ref f ON f.rev = o.id WHERE n.id > ${r} ON CONFLICT DO NOTHING`,
    );
    const rooms = t.room.map((row) => row.chatId);
    for (const chunk of chunks(rooms, 1))
      await tx
        .update(extractionWork)
        .set({ ticket: null, batchKey: null })
        .where(inArray(extractionWork.chatId, chunk));
    return rooms;
  });
}
