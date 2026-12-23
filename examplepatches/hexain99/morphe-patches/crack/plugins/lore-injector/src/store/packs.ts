// Operations on whole packs that touch only the tables. Per-chat pack state is in lore/chat-state.ts.
import type { Database } from './db.ts';

/** Removes a pack with its entries and everything stored for them. */
export function deletePackData(db: Database, packName: string): void {
  if (!packName) {
    return;
  }
  const ids = new Set(
    db.entries.filter((entry) => entry.packName === packName).map((entry) => entry.id),
  );
  db.embeddings.deleteWhere((row) => ids.has(row.entryId));
  db.entryVersions.deleteWhere((row) => ids.has(row.entryId));
  db.snapshots.deleteWhere((row) => row.packName === packName);
  db.entries.deleteWhere((entry) => entry.packName === packName);
  db.packs.delete(packName);
}

/** Removes everything stored for one entry, then the entry. */
export function deleteEntryData(db: Database, entryId: number): void {
  db.embeddings.deleteWhere((row) => row.entryId === entryId);
  db.entryVersions.deleteWhere((row) => row.entryId === entryId);
  db.entries.delete(entryId);
}

export function countPackEntries(db: Database, packName: string): number {
  return db.entries.filter((entry) => entry.packName === packName).length;
}

/** Sets a pack's stored entry count from its entries, creating the pack row when it is missing. */
export function updatePackCount(db: Database, packName: string, project = ''): number {
  const entryCount = countPackEntries(db, packName);
  const pack = db.packs.get(packName);
  if (pack) {
    db.packs.update(packName, { entryCount });
  } else {
    db.packs.put({ name: packName, entryCount, project });
  }
  return entryCount;
}

/** Recounts every pack and removes the ones left without entries. */
export function recountPacks(db: Database): void {
  db.packs
    .all()
    .slice()
    .forEach((pack) => {
      const entryCount = countPackEntries(db, pack.name);
      if (entryCount <= 0) {
        deletePackData(db, pack.name);
      } else {
        db.packs.update(pack.name, { entryCount });
      }
    });
}

/** A name not in `used`, made the way the userscript names a conflicting import. */
export function uniqueName(base: string | undefined, used: Set<string>): string {
  const root = (base || '').trim() || '가져온 백업';
  if (!used.has(root)) {
    return root;
  }
  const first = `${root} (가져옴)`;
  if (!used.has(first)) {
    return first;
  }
  let n = 2;
  while (used.has(`${root} (가져옴 ${n})`)) {
    n++;
  }
  return `${root} (가져옴 ${n})`;
}
