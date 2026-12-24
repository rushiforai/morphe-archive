// What the injector keeps so a change to the lore can be undone: earlier versions of an entry, and
// snapshots of a whole pack. Limits are the userscript's. Each is put as it is, so a commit of several
// steps stays synchronous, and the store gzips it before it saves it (packHistory).
import { toBase64Url } from '../../../lib/binary.ts';
import type { Base64, Binary } from '../../../lib/binary.ts';
import type { LoreEntry, NewLoreEntry } from '../types.ts';
import { cloneJson } from '../util.ts';
import type { Database } from './db.ts';

const MAX_ENTRY_VERSIONS = 20;
const MAX_PACK_SNAPSHOTS = 3;

export type HistoryBinary = Pick<Binary, 'utf8Encode' | 'gzip'>;

function withoutId(entry: LoreEntry): NewLoreEntry {
  const copy: NewLoreEntry = cloneJson(entry);
  delete copy.id;
  return copy;
}

/** Stores the entry as it is now as a version of it, keeping the newest 20. */
export function saveEntryVersion(
  db: Database,
  entry: LoreEntry,
  reason: string,
  now: number = Date.now(),
): void {
  const snapshot = withoutId(entry);
  db.entryVersions.put({
    entryId: entry.id,
    ts: now,
    turn: 0,
    reason: reason || 'auto',
    snapshot,
    snapshotGzip: '',
    snapshotEncoding: '',
  });
  const versions = db.entryVersions
    .filter((row) => row.entryId === entry.id)
    .sort((a, b) => a.ts - b.ts || a.id - b.id);
  const dropped = new Set(
    versions.slice(0, Math.max(0, versions.length - MAX_ENTRY_VERSIONS)).map((row) => row.id),
  );
  if (dropped.size) {
    db.entryVersions.deleteWhere((row) => dropped.has(row.id));
  }
}

/** Stores a pack's entries as a snapshot of it, keeping the newest 3. */
export function createSnapshot(
  db: Database,
  packName: string,
  label: string,
  type = 'auto',
  now: number = Date.now(),
): void {
  const data = db.entries.filter((entry) => entry.packName === packName).map(withoutId);
  db.snapshots.put({
    packName,
    timestamp: now,
    label: label || '자동 저장',
    type,
    data,
    dataGzip: '',
    dataEncoding: '',
    itemCount: data.length,
  });
  const snapshots = db.snapshots
    .filter((row) => row.packName === packName)
    .sort((a, b) => a.timestamp - b.timestamp || a.id - b.id);
  const dropped = new Set(
    snapshots.slice(0, Math.max(0, snapshots.length - MAX_PACK_SNAPSHOTS)).map((row) => row.id),
  );
  if (dropped.size) {
    db.snapshots.deleteWhere((row) => dropped.has(row.id));
  }
}

/** The value's JSON gzipped as the userscript stores it, or undefined when that is no smaller. */
async function gzipJson(binary: HistoryBinary, value: unknown): Promise<Base64 | undefined> {
  const json = await binary.utf8Encode(JSON.stringify(value));
  const gzip = toBase64Url(await binary.gzip(json));
  const jsonBytes = (json.length * 3) / 4;
  return gzip.length < jsonBytes ? gzip : undefined;
}

/**
 * Gzips the versions and snapshots not saved yet, also those put while it runs. A row changed or
 * dropped in the meantime is left alone.
 */
export async function packHistory(db: Database, binary: HistoryBinary): Promise<void> {
  const { entryVersions, snapshots } = db;
  const tried = new Set<unknown>();
  const pending = () =>
    [
      ...entryVersions.unsaved().map((row) => ({
        data: row.snapshotGzip ? null : row.snapshot,
        isCurrent: (data: unknown) => entryVersions.get(row.id)?.snapshot === data,
        store: (snapshotGzip: string) =>
          entryVersions.update(row.id, { snapshot: null, snapshotGzip, snapshotEncoding: 'gzip' }),
      })),
      ...snapshots.unsaved().map((row) => ({
        data: row.dataGzip ? null : row.data,
        isCurrent: (data: unknown) => snapshots.get(row.id)?.data === data,
        store: (dataGzip: string) =>
          snapshots.update(row.id, { data: null, dataGzip, dataEncoding: 'gzip' }),
      })),
    ].filter(({ data }) => data && !tried.has(data));

  for (let rows = pending(); rows.length; rows = pending()) {
    for (const { data, isCurrent, store } of rows) {
      tried.add(data);
      const gzip = await gzipJson(binary, data);
      if (gzip && isCurrent(data)) {
        store(gzip);
      }
    }
  }
}

/** Removes an entry's vectors, so the next embedding pass makes them again from its new text. */
export function invalidateEntryEmbeddings(db: Database, entryId: number): number {
  return db.embeddings.deleteWhere((row) => row.entryId === entryId);
}
