// What the user does to the stored lore by hand: delete, rename, import, and export packs, edit and
// delete entries, and put back an entry's or a pack's earlier state.
// Each keeps the per-chat state in step, as the userscript does, so no chat points at a pack or
// entry that is gone.
import { embeddingSourceHash } from '../core/embedding-text.ts';
import { normalizeLoreEntry } from '../core/lore.ts';
import { list, read } from '../core/read.ts';
import { entryDraft } from '../core/read-entry.ts';
import { fromBase64Url } from '../../../lib/binary.ts';
import type { Binary } from '../../../lib/binary.ts';
import { invalidateEntryEmbeddings, saveEntryVersion } from '../store/history.ts';
import {
  countPackEntries,
  deleteEntryData,
  deletePackData,
  updatePackCount,
} from '../store/packs.ts';
import type { Store } from '../store/store.ts';
import type {
  EntryDraft,
  EntryVersionRow,
  LoreEntry,
  NewLoreEntry,
  Pack,
  SnapshotRow,
} from '../types.ts';
import { errorMessage, isRecord } from '../../../lib/util.ts';

const ACTIVE_PACKS = 'lore-active-packs-v1';

/** Applies `change` to every chat's list of pack names, in the settings and in the active-pack map. */
function changePackLists(store: Store, change: (names: Array<string>) => Array<string>): void {
  const { settings, values } = store;
  const apply = (map: unknown): Record<string, Array<string>> =>
    Object.fromEntries(
      Object.entries(isRecord(map) ? map : {}).map(([chatKey, names]) => [
        chatKey,
        change(
          Array.isArray(names)
            ? names.filter((name): name is string => typeof name === 'string')
            : [],
        ),
      ]),
    );
  settings.config.urlPacks = apply(settings.config.urlPacks);
  values.set(ACTIVE_PACKS, apply(values.get<unknown>(ACTIVE_PACKS, {})));
}

/** Takes entries that are gone out of every chat's list of entries switched off. */
function forgetEntries(store: Store, entryIds: Array<number>): void {
  const removed = new Set(entryIds.map(String));
  const disabled = store.settings.config.urlDisabledEntries;
  if (removed.size && isRecord(disabled)) {
    Object.keys(disabled).forEach((chatKey) => {
      if (Array.isArray(disabled[chatKey])) {
        disabled[chatKey] = disabled[chatKey].filter((id: number) => !removed.has(String(id)));
      }
    });
  }
}

function forgetPack(store: Store, packName: string, entryIds: Array<number>): void {
  changePackLists(store, (names) => names.filter((name) => name !== packName));
  forgetEntries(store, entryIds);
  store.settings.save();
}

/** Deletes a pack with its entries, vectors, and history, and turns it off in every chat. */
export function removePack(store: Store, packName: string): number {
  const entryIds = store.db.entries
    .filter((entry) => entry.packName === packName)
    .map((entry) => entry.id);
  deletePackData(store.db, packName);
  forgetPack(store, packName, entryIds);
  return entryIds.length;
}

/** Deletes one entry. A pack left without entries goes with it. */
export function removeEntry(
  store: Store,
  entry: LoreEntry,
): { packDeleted: boolean; remaining: number } {
  const { db } = store;
  deleteEntryData(db, entry.id);
  const remaining = countPackEntries(db, entry.packName);
  if (remaining > 0) {
    db.packs.update(entry.packName, { entryCount: remaining });
    return { packDeleted: false, remaining };
  }
  deletePackData(db, entry.packName);
  forgetPack(store, entry.packName, [entry.id]);
  return { packDeleted: true, remaining: 0 };
}

/** The packs that have entries, with current counts. A pack without entries is deleted. */
export function listPacks(store: Store): Array<Pack> {
  const { db } = store;
  const packs: Array<Pack> = [];
  db.packs
    .all()
    .slice()
    .forEach((pack) => {
      const entryCount = countPackEntries(db, pack.name);
      if (entryCount <= 0) {
        removePack(store, pack.name);
        return;
      }
      if ((pack.entryCount || 0) !== entryCount) {
        db.packs.update(pack.name, { entryCount });
      }
      packs.push({ ...pack, entryCount });
    });
  return packs;
}

/** Renames a pack everywhere it is named. Throws the reason to show the user when it cannot. */
export function renamePack(store: Store, oldName: string, requestedName: string): void {
  const { db, settings } = store;
  const newName = requestedName.trim();
  if (!oldName || !newName) {
    throw new Error('새 로어팩 이름을 입력해야 함');
  }
  if (oldName === newName) {
    return;
  }
  if (db.packs.get(newName)) {
    throw new Error('같은 이름의 로어팩이 이미 있음');
  }
  const oldPack = db.packs.get(oldName);
  if (!oldPack) {
    throw new Error('이름을 바꿀 로어팩을 찾을 수 없음');
  }

  db.packs.put({ ...oldPack, name: newName });
  db.entries
    .filter((entry) => entry.packName === oldName)
    .forEach((entry) => db.entries.update(entry.id, { packName: newName }));
  db.embeddings
    .filter((row) => row.packName === oldName)
    .forEach((row) => db.embeddings.update(row.id, { packName: newName }));
  db.snapshots
    .filter((row) => row.packName === oldName)
    .forEach((row) => {
      const data = (row.data || []).map((entry) => ({ ...entry, packName: newName }));
      db.snapshots.update(row.id, { packName: newName, data });
    });
  db.packs.delete(oldName);

  const rename = (names: Array<string>) =>
    Array.from(new Set(names.map((name) => (name === oldName ? newName : name))));
  const config = settings.config;
  config.autoPacks = rename(config.autoPacks);
  if (config.autoExtPack === oldName) {
    config.autoExtPack = newName;
  }
  const chatPacks = config.urlAutoExtPacks;
  for (const chatKey of Object.keys(chatPacks)) {
    if (chatPacks[chatKey] === oldName) {
      chatPacks[chatKey] = newName;
    }
  }
  changePackLists(store, rename);
  settings.save();
}

/** The entry as the user edits it: everything but what the store manages. */
export function entryEditText(entry: LoreEntry): string {
  const { id: _id, packName: _packName, ...rest } = entry;
  return JSON.stringify(rest, null, 2);
}

/**
 * Saves an entry the user edited as JSON. Its vectors are dropped, so the next embedding pass makes
 * them again. Throws the reason to show the user when the text is not a usable entry.
 */
export function saveEditedEntry(store: Store, entry: LoreEntry, text: string): LoreEntry {
  let parsed: unknown;
  try {
    parsed = JSON.parse(text);
  } catch (error) {
    throw new Error(`JSON 오류: ${errorMessage(error)}`);
  }
  const edited = read(entryDraft, parsed);
  if (!edited) {
    throw new Error('JSON 객체 하나를 입력해 주세요.');
  }
  // The ID and the pack stay the store's: moving an entry is not an edit.
  const updated: LoreEntry = {
    ...entry,
    ...edited,
    id: entry.id,
    packName: entry.packName,
    name: edited.name ?? entry.name,
    type: edited.type ?? entry.type,
  };
  if (!updated.name.trim()) {
    throw new Error('로어 이름은 비워둘 수 없습니다.');
  }
  store.db.entries.put(updated);
  invalidateEntryEmbeddings(store.db, updated.id);
  return updated;
}

export interface PackImport {
  packName: string;
  /** Entries the JSON held. */
  total: number;
  added: number;
  updated: number;
}

/**
 * Adds the entries in a lore pack file or pasted JSON to the pack `requestedName`, creating the
 * pack when there is none, as the userscript's 로어팩 가져오기 does, without a model. The JSON is a
 * list of entries, an object with an `entries` list, or one entry; entries without a name are
 * skipped. An entry named like one in the pack replaces it under its ID and loses its vectors.
 * Throws the reason to show the user when the JSON holds no entry.
 */
export function importPack(
  store: Store,
  raw: unknown,
  requestedName: string,
  now: number = Date.now(),
): PackImport {
  const { db, settings } = store;
  const items: Array<unknown> = Array.isArray(raw)
    ? raw
    : isRecord(raw) && Array.isArray(raw.entries)
      ? raw.entries
      : [raw];
  const drafts = items.flatMap((item) => {
    const draft = isRecord(item) ? read(entryDraft, item) : undefined;
    return draft?.name ? [{ ...draft, name: draft.name }] : [];
  });
  if (!drafts.length) {
    throw new Error('가져올 로어 항목이 없음');
  }
  const packName = requestedName.trim() || '가져온 로어';
  const project = settings.config.activeProject || '';
  let added = 0;
  let updated = 0;
  drafts.forEach(({ id: _id, ...draft }) => {
    // The pack and the default trigger come after normalizing, as in the userscript: a timeline
    // event's ID is made without the pack, and the search text does not hold the name twice.
    const normalized = normalizeLoreEntry({ ...draft, type: draft.type ?? '' }, { now });
    const entry: NewLoreEntry = {
      ...normalized,
      triggers: normalized.triggers?.length ? normalized.triggers : [draft.name],
      packName,
      project,
      enabled: true,
      src: normalized.src || 'im',
      source: normalized.source || 'imported',
      ts: normalized.ts || now,
      lastUpdated: now,
    };
    const existing = db.entries
      .all()
      .find((stored) => stored.packName === packName && stored.name === entry.name);
    if (existing) {
      db.entries.put({ ...entry, id: existing.id });
      invalidateEntryEmbeddings(db, existing.id);
      updated++;
    } else {
      db.entries.put(entry);
      added++;
    }
  });
  const pack = db.packs.get(packName);
  db.packs.put({
    ...pack,
    name: packName,
    entryCount: countPackEntries(db, packName),
    project: pack?.project || project,
  });
  return { packName, total: drafts.length, added, updated };
}

/**
 * A pack as the userscript's 내보내기 writes it, which importPack reads back: its entries without
 * what the store manages, as indented JSON. Null when the pack has no entries.
 */
export function exportPack(store: Store, packName: string): string | null {
  const entries = store.db.entries
    .filter((entry) => entry.packName === packName)
    .map(({ id: _id, packName: _pack, project: _project, enabled: _enabled, ...rest }) => rest);
  return entries.length ? JSON.stringify(entries, null, 2) : null;
}

/** The file a pack is exported to, with the characters file names cannot hold replaced as the userscript does. */
export function packFileName(packName: string): string {
  return `${packName.replace(/[\\/:*?"<>|]+/g, '_').slice(0, 80)}.json`;
}

export type EmbeddingState = 'ready' | 'stale' | 'none';

/** Whether the entry has a vector that still matches its text and the embedding model in use. */
export function embeddingState(store: Store, entry: LoreEntry, model: string): EmbeddingState {
  const rows = store.db.embeddings.filter((candidate) => candidate.entryId === entry.id);
  if (!rows.length) {
    return 'none';
  }
  const row = rows.find((candidate) => candidate.field === 'summary') || rows[0];
  if (
    (row.sourceHash || row.hash) !== embeddingSourceHash(entry, row.field) ||
    (row.packName && row.packName !== entry.packName)
  ) {
    return 'stale';
  }
  const outdated =
    (row.model && row.model !== model) ||
    (row.schemaVersion && row.schemaVersion < 2) ||
    (row.taskType !== 'RETRIEVAL_DOCUMENT' && model.includes('embedding-001'));
  return outdated ? 'stale' : 'ready';
}

/** The stored snapshots of every pack, newest first. */
export function listSnapshots(store: Store): Array<SnapshotRow> {
  return store.db.snapshots
    .all()
    .slice()
    .sort((a, b) => b.timestamp - a.timestamp || b.id - a.id);
}

/**
 * A snapshot's or an entry version's data. The store gzips it when it saves it
 * (packHistory), and so does the userscript, whose backup brings it as stored.
 */
async function storedData(
  binary: Binary,
  value: unknown,
  gzip?: string,
  encoding?: string,
): Promise<unknown> {
  if (!gzip) {
    return value;
  }
  if (encoding && encoding !== 'gzip') {
    throw new Error('지원하지 않는 로컬 압축 형식');
  }
  try {
    return JSON.parse(await binary.utf8Decode(await binary.gunzip(fromBase64Url(gzip))));
  } catch (error) {
    throw new Error(`압축된 로컬 기록을 열 수 없음: ${errorMessage(error)}`);
  }
}

/** The entries a snapshot holds. Throws the reason to show the user when the snapshot cannot be read. */
export async function snapshotEntries(
  binary: Binary,
  row: SnapshotRow,
): Promise<Array<EntryDraft>> {
  const entries = read(
    list(entryDraft),
    await storedData(binary, row.data, row.dataGzip, row.dataEncoding),
  );
  if (!entries) {
    throw new Error('스냅샷 데이터가 손상됨');
  }
  return entries;
}

/** The stored earlier versions of an entry, newest first. */
export function listEntryVersions(store: Store, entryId: number): Array<EntryVersionRow> {
  return store.db.entryVersions
    .filter((row) => row.entryId === entryId)
    .sort((a, b) => b.ts - a.ts || b.id - a.id);
}

/** The entry as a version has it. Throws the reason to show the user when the version cannot be read. */
export async function entryVersionData(binary: Binary, row: EntryVersionRow): Promise<EntryDraft> {
  const entry = read(
    entryDraft,
    await storedData(binary, row.snapshot, row.snapshotGzip, row.snapshotEncoding),
  );
  if (!entry) {
    throw new Error('버전 데이터가 손상됨');
  }
  return entry;
}

/**
 * Puts an entry back as one of its versions has it. The entry as it is now is stored as a version
 * first, so the restore can be undone the same way. The entry keeps its ID and its pack, which may
 * have been renamed since, and its vectors are dropped. Resolves to the entry, or null when the
 * version or the entry is gone.
 */
export async function restoreEntryVersion(
  store: Store,
  binary: Binary,
  versionId: number,
): Promise<LoreEntry | null> {
  const { db } = store;
  const row = db.entryVersions.get(versionId);
  const current = row && db.entries.get(row.entryId);
  if (!row || !current) {
    return null;
  }
  const { id: _id, ...draft } = await entryVersionData(binary, row);
  saveEntryVersion(db, current, 'pre_restore');
  const name = draft.name ?? current.name;
  const restored = normalizeLoreEntry({
    ...draft,
    id: current.id,
    packName: current.packName,
    name,
    type: draft.type ?? current.type,
    triggers: draft.triggers || [name],
  });
  db.entries.put(restored);
  invalidateEntryEmbeddings(db, current.id);
  return restored;
}

/**
 * Puts a pack back as a snapshot has it. The pack's entries go, with their vectors and versions,
 * and the snapshot's come in under new IDs, so the pack needs embedding again. Resolves to how
 * many entries the pack has now, or null when the snapshot is gone.
 */
export async function restoreSnapshot(
  store: Store,
  binary: Binary,
  snapshotId: number,
): Promise<number | null> {
  const { db } = store;
  const row = db.snapshots.get(snapshotId);
  if (!row) {
    return null;
  }
  const entries = await snapshotEntries(binary, row);
  const packName = row.packName;
  const previous = db.entries
    .filter((entry) => entry.packName === packName)
    .map((entry) => entry.id);
  const gone = new Set(previous);
  db.embeddings.deleteWhere((embedding) => gone.has(embedding.entryId));
  db.entryVersions.deleteWhere((version) => gone.has(version.entryId));
  db.entries.deleteWhere((entry) => entry.packName === packName);
  entries.forEach(({ id: _id, ...draft }) => {
    // An entry from an old userscript version lacks what the current code reads, as one in a backup does.
    const name = draft.name ?? '';
    db.entries.put(
      normalizeLoreEntry({
        ...draft,
        name,
        type: draft.type ?? '',
        packName,
        triggers: draft.triggers || [name],
      }),
    );
  });
  forgetEntries(store, previous);
  store.settings.save();
  return updatePackCount(db, packName);
}

/** Deletes one snapshot. */
export function removeSnapshot(store: Store, snapshotId: number): void {
  store.db.snapshots.delete(snapshotId);
}
