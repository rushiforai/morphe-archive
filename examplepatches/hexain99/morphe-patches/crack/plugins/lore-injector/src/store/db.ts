// The injector's tables. Each is a table of the plugin's SQLite database (schema.ts), read whole at startup and
// kept in memory, so reads are synchronous; a change marks its rows, and the store writes the marked
// rows in its next save. The userscript keeps the same tables in IndexedDB (Dexie database
// "lore-injector"), and backup.ts converts between the two.
import type {
  CleanupItem,
  EmbeddingRow,
  EncounterRow,
  EntryVersionRow,
  LoreEntry,
  Pack,
  SnapshotRow,
  WorkingMemoryRow,
} from '../types.ts';
import { cloneJson } from '../util.ts';
import type { Write, Writer } from './sql.ts';

type Key = string | number;

/** A row to store. Without a key, a numbered table gives it the next one. */
export type Unsaved<Row, K extends keyof Row = keyof Row & 'id'> = Omit<Row, K> &
  Partial<Pick<Row, K>>;

export interface Table<Row, New = Row> {
  /** Every row. Rows are the stored objects: change one only through put or update. */
  all(): readonly Row[];
  get(key: Key): Row | undefined;
  filter(predicate: (row: Row) => boolean): Row[];
  /** Inserts a copy of the row, or replaces the row with the same key, and returns what is stored. */
  put(row: New): Row;
  update(key: Key, changes: Partial<Row>): boolean;
  delete(key: Key): boolean;
  deleteWhere(predicate: (row: Row) => boolean): number;
  /** Replaces the whole table, as a restore does. */
  replaceAll(rows: Row[]): void;
}

/** The key under which the state table holds a numbered table's next number. */
export const nextIdKey = (table: TableName) => `nextId.${table}`;

interface LoadableTable<Row, New> extends Table<Row, New> {
  /** Takes what the database holds, forgetting changes not yet saved. */
  load(rows: Row[], nextId: number): void;
  /** The writes that store the changes since the last call, as they are now. */
  takeChanges(writer: Writer): Write[];
  /** Makes the next takeChanges store the whole table, as after a save that failed. */
  changedAll(): void;
  /** Remembers the table as it is now. Calling the result puts that back. */
  checkpoint(): () => void;
}

/**
 * A table keyed by `keyField`, stored in the SQL table `name`. A numbered table numbers new rows
 * from 1 and never reuses a number, like an IndexedDB auto-increment key. Rows keep the order they
 * were added in, in memory and in the database.
 */
function createTable<
  K extends string,
  Row extends Record<K, Key>,
  New extends Partial<Record<K, Key>>,
>(name: TableName, keyField: K, numbered: boolean, changed: () => void): LoadableTable<Row, New> {
  let rows: Row[] = [];
  let byKey = new Map<Key, Row>();
  let nextId = 1;
  /** Keys whose rows changed or went away since the last save. */
  let dirty = new Set<Key>();
  /** Whether the next save writes the whole table. */
  let rewrite = false;
  let nextIdChanged = false;

  function reindex(): void {
    byKey = new Map(rows.map((row) => [row[keyField], row]));
  }

  function touch(key: Key): void {
    dirty.add(key);
    changed();
  }

  function touchAll(): void {
    rewrite = true;
    dirty.clear();
    changed();
  }

  return {
    load(loaded, loadedNextId) {
      rows = loaded;
      reindex();
      nextId = loadedNextId;
      dirty = new Set();
      rewrite = false;
      nextIdChanged = false;
    },
    takeChanges(writer) {
      const statements: Write[] = [];
      if (rewrite) {
        statements.push(
          writer.clear(name),
          ...rows.map((row) => writer.insert(name, row[keyField], row)),
        );
      } else {
        dirty.forEach((key) => {
          const row = byKey.get(key);
          if (row) statements.push(writer.upsert(name, key, row));
          else statements.push(writer.delete(name, key));
        });
      }
      if (numbered && (rewrite || nextIdChanged))
        statements.push(writer.upsert('state', nextIdKey(name), nextId));
      dirty = new Set();
      rewrite = false;
      nextIdChanged = false;
      return statements;
    },
    changedAll() {
      rewrite = true;
      dirty.clear();
    },
    checkpoint() {
      const saved = { nextId, rows: cloneJson(rows) };
      return () => {
        ({ rows, nextId } = saved);
        reindex();
        touchAll();
      };
    },

    all: () => rows,
    get: (key) => byKey.get(key),
    filter: (predicate) => rows.filter(predicate),

    put(row) {
      const key = row[keyField] ?? (numbered ? nextId : undefined);
      if (key === undefined) throw new Error(`A row needs a ${keyField}`);
      // With its key the row is complete.
      const stored = { ...row, [keyField]: key } as unknown as Row;
      if (numbered && typeof key === 'number' && key >= nextId) {
        nextId = key + 1;
        nextIdChanged = true;
      }
      const existing = byKey.get(key);
      if (existing) rows[rows.indexOf(existing)] = stored;
      else rows.push(stored);
      byKey.set(key, stored);
      touch(key);
      return stored;
    },

    update(key, changes) {
      const row = byKey.get(key);
      if (!row) return false;
      Object.assign(row, changes);
      touch(key);
      return true;
    },

    delete(key) {
      const row = byKey.get(key);
      if (!row) return false;
      rows.splice(rows.indexOf(row), 1);
      byKey.delete(key);
      touch(key);
      return true;
    },

    deleteWhere(predicate) {
      const removed = rows.filter(predicate);
      if (removed.length) {
        rows = rows.filter((row) => !predicate(row));
        reindex();
        removed.forEach((row) => dirty.add(row[keyField]));
        changed();
      }
      return removed.length;
    },

    replaceAll(newRows) {
      rows = newRows.slice();
      reindex();
      touchAll();
    },
  };
}

export interface Tables {
  entries: Table<LoreEntry, Unsaved<LoreEntry>>;
  packs: Table<Pack>;
  embeddings: Table<EmbeddingRow, Unsaved<EmbeddingRow>>;
  workingMemory: Table<WorkingMemoryRow>;
  encounters: Table<EncounterRow, Unsaved<EncounterRow>>;
  entryVersions: Table<EntryVersionRow, Unsaved<EntryVersionRow>>;
  snapshots: Table<SnapshotRow, Unsaved<SnapshotRow>>;
  cleanupQueue: Table<CleanupItem>;
}

export type TableName = keyof Tables;

export const TABLE_NAMES: TableName[] = [
  'entries',
  'packs',
  'embeddings',
  'workingMemory',
  'encounters',
  'entryVersions',
  'snapshots',
  'cleanupQueue',
];

/** The field each table is keyed by. The numbered tables number their rows. */
export const KEY_FIELDS: Record<TableName, string> = {
  entries: 'id',
  packs: 'name',
  embeddings: 'id',
  workingMemory: 'url',
  encounters: 'id',
  entryVersions: 'id',
  snapshots: 'id',
  cleanupQueue: 'id',
};
export const NUMBERED: TableName[] = [
  'entries',
  'embeddings',
  'encounters',
  'entryVersions',
  'snapshots',
];

export interface Database extends Tables {
  /**
   * Remembers the given tables as they are now. Calling the result puts them back, undoing every
   * change since: the rollback for a commit of several steps.
   */
  checkpoint(names: TableName[]): () => void;
}

/** The tables as the store sees them: loaded from the database, and saved to it. */
export interface StoredDatabase extends Database {
  /** Takes each table's rows and next number as the database holds them. */
  load(read: (name: TableName) => { rows: unknown[]; nextId: number }): void;
  takeChanges(writer: Writer): Write[];
  changedAll(): void;
}

/** `changed` is called on every change, for the store to schedule a save. */
export function createDatabase(changed: () => void): StoredDatabase {
  function table<
    K extends string,
    Row extends Record<K, Key>,
    New extends Partial<Record<K, Key>> = Row,
  >(name: TableName) {
    return createTable<K, Row, New>(name, KEY_FIELDS[name] as K, NUMBERED.includes(name), changed);
  }
  const tables = {
    entries: table<'id', LoreEntry, Unsaved<LoreEntry>>('entries'),
    packs: table<'name', Pack>('packs'),
    embeddings: table<'id', EmbeddingRow, Unsaved<EmbeddingRow>>('embeddings'),
    workingMemory: table<'url', WorkingMemoryRow>('workingMemory'),
    encounters: table<'id', EncounterRow, Unsaved<EncounterRow>>('encounters'),
    entryVersions: table<'id', EntryVersionRow, Unsaved<EntryVersionRow>>('entryVersions'),
    snapshots: table<'id', SnapshotRow, Unsaved<SnapshotRow>>('snapshots'),
    cleanupQueue: table<'id', CleanupItem>('cleanupQueue'),
  };
  const all = Object.values(tables);

  return {
    ...tables,
    load(read) {
      TABLE_NAMES.forEach((name) => {
        const { rows, nextId } = read(name);
        // The rows are what this table stored.
        (tables[name] as LoadableTable<unknown, unknown>).load(rows, nextId);
      });
    },
    takeChanges: (writer) => all.flatMap((each) => each.takeChanges(writer)),
    changedAll: () => all.forEach((each) => each.changedAll()),
    checkpoint(names) {
      const restores = names.map((name) => tables[name].checkpoint());
      return () => restores.forEach((restore) => restore());
    },
  };
}
