// What the injector keeps so a change to the lore can be undone: earlier versions of an entry, and
// snapshots of a whole pack. Limits are the userscript's.
import type { LoreEntry, NewLoreEntry } from '../types.ts';
import { cloneJson } from '../util.ts';
import type { Database } from './db.ts';

const MAX_ENTRY_VERSIONS = 20;
const MAX_PACK_SNAPSHOTS = 3;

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

/** Removes an entry's vectors, so the next embedding pass makes them again from its new text. */
export function invalidateEntryEmbeddings(db: Database, entryId: number): number {
  return db.embeddings.deleteWhere((row) => row.entryId === entryId);
}
