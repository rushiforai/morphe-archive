// The userscript's backup object, the format a backup file and the cloud save both hold. Export
// and import here are what let a backup move between the userscript and the app, so the object's
// shape and the import rules follow the userscript (injecter-6-sub-file.js) exactly.
import { normalizeLoreEntry } from '../core/lore.ts';
import { list, read, refine } from '../core/read.ts';
import { entryDraft } from '../core/read-entry.ts';
import type {
  EmbeddingRow,
  EncounterRow,
  EntryDraft,
  EntryVersionRow,
  Pack,
  SnapshotRow,
  WorkingMemoryRow,
} from '../types.ts';
import { cloneJson } from '../util.ts';
import { isRecord } from '../../../lib/util.ts';
import type { TableName, Unsaved } from './db.ts';
import { deletePackData, recountPacks, uniqueName } from './packs.ts';
import type { Store } from './store.ts';

const BACKUP_SCHEMA = 'crack-lore-full-backup';
const BACKUP_VERSION = 1;
/** Written as the backup's appVersion. The userscript does not read it. */
const APP_VERSION = '1.4.0.260706-universal.40+crack-android';

const DB_TABLES = [
  'packs',
  'entries',
  'embeddings',
  'workingMemory',
  'encounters',
  'entryVersions',
  'snapshots',
] as const;

/** The userscript's localStorage keys that a backup carries. The store keeps them in `values`. */
const LS_KEYS = [
  'lore-active-packs-v1',
  'lore-turn-counters',
  'lore-last-mention',
  'lore-api-cost-log',
  'lore-api-cost-cumulative',
  'lore-local-migration-version',
  'lore-local-migration-status',
] as const;
/** Every key holds JSON except this one, a plain string. */
const RAW_LS_KEYS: ReadonlySet<string> = new Set(['lore-local-migration-version']);
const PAGE_LS_KEYS: ReadonlySet<string> = new Set([
  'lore-active-packs-v1',
  'lore-turn-counters',
  'lore-last-mention',
]);

const SECRET_SETTING_KEYS = [
  'autoExtKey',
  'autoExtVertexJson',
  'autoExtFirebaseScript',
  'autoExtFirebaseEmbedKey',
  'autoExtGeminiEmbedKey',
  'autoExtDeepSeekKey',
  'autoExtOpenAIKey',
  'backupServerPassword',
  'backupServerToken',
] as const;
const PAGE_SETTING_KEYS = [
  'urlPacks',
  'urlDisabledEntries',
  'urlAutoExtPacks',
  'urlCooldownMaps',
  'urlExtLogs',
  'urlInjLogs',
  'urlRefinerLogs',
];
const LOG_SETTING_KEYS = ['urlExtLogs', 'urlInjLogs', 'urlRefinerLogs'];

const DEFAULT_PACK = '가져온 백업';

/** The rows of a backup. A row may lack its ID, and then gets a new one when it is imported. */
export interface BackupTables {
  packs: ReadonlyArray<Pack>;
  /** An entry of a backup has a name; one without is not read. */
  entries: ReadonlyArray<EntryDraft & { name: string }>;
  embeddings: ReadonlyArray<Unsaved<EmbeddingRow>>;
  workingMemory: ReadonlyArray<WorkingMemoryRow>;
  encounters: ReadonlyArray<Unsaved<EncounterRow>>;
  entryVersions: ReadonlyArray<Unsaved<EntryVersionRow>>;
  snapshots: ReadonlyArray<Unsaved<SnapshotRow>>;
}

export interface Backup {
  schema: string;
  version: number;
  exportedAt?: number;
  appVersion?: string;
  includeSecrets?: boolean;
  serverSlim?: boolean;
  embeddingExcluded?: boolean;
  historyExcluded?: boolean;
  logsExcluded?: boolean;
  /** The settings as they were stored. They become typed when the store takes them. */
  settings: Record<string, unknown> | null;
  /** Each value is the string the userscript keeps in localStorage. */
  localStorage: Record<string, string>;
  db: BackupTables;
}

export type PackAction = 'merge' | 'rename' | 'replace' | 'skip';
export type EntryConflictMode = 'add_new' | 'keep' | 'update';
export type PageMode = 'add_missing' | 'backup' | 'keep';

export interface ConflictPlan {
  /** By the pack's name in the backup. A pack without a plan merges under its own name. */
  packPlan?: Record<string, { action: PackAction; targetName: string }>;
  /** What to do with a backup entry whose pack already has an entry of that name. */
  entryConflictMode?: EntryConflictMode;
  settingsMode?: 'keep' | 'backup';
  /** How per-chat state merges: add chats that are missing, take the backup's, or keep the current. */
  pageMode?: PageMode;
}

export interface ImportReport {
  packs: number;
  entries: number;
  embeddings: number;
  touchedPacks: Array<string>;
  mode: 'replace' | 'merge';
}

function toStorageString(key: string, value: unknown): string {
  return RAW_LS_KEYS.has(key) ? String(value) : JSON.stringify(value);
}

function fromStorageString(key: string, text: string): unknown {
  if (RAW_LS_KEYS.has(key)) {
    return text;
  }
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

/**
 * What a cloud save holds, as the userscript's server-slim export: lore, per-chat state, and the
 * settings without secrets and logs. Vectors, history, and costs stay on the device.
 */
export function exportFullBackup(store: Store): Backup {
  const { db } = store;
  const settings: Record<string, unknown> = cloneJson(store.settings.config);
  SECRET_SETTING_KEYS.forEach((key) => {
    if (settings[key] !== undefined) {
      settings[key] = '';
    }
  });
  LOG_SETTING_KEYS.forEach((key) => {
    if (settings[key] !== undefined) {
      settings[key] = {};
    }
  });

  const localStorage: Record<string, string> = {};
  LS_KEYS.forEach((key) => {
    if (key.includes('cost')) {
      return;
    }
    const value = store.values.get<unknown>(key, null);
    if (value != null) {
      localStorage[key] = toStorageString(key, value);
    }
  });

  return {
    schema: BACKUP_SCHEMA,
    version: BACKUP_VERSION,
    exportedAt: Date.now(),
    appVersion: APP_VERSION,
    includeSecrets: false,
    serverSlim: true,
    embeddingExcluded: true,
    historyExcluded: true,
    logsExcluded: true,
    settings,
    localStorage,
    db: cloneJson({
      ...NO_ROWS,
      packs: db.packs.all(),
      entries: db.entries.all(),
      workingMemory: db.workingMemory.all(),
      encounters: db.encounters.all(),
    }),
  };
}

// region Reading a backup

/** An entry of a backup has a name; one without is not read. */
const entry = refine(entryDraft, (row): (EntryDraft & { name: string }) | undefined =>
  row.name ? { ...row, name: row.name } : undefined,
);
const entries = list(entry);

const NO_ROWS: BackupTables = {
  packs: [],
  entries: [],
  embeddings: [],
  workingMemory: [],
  encounters: [],
  entryVersions: [],
  snapshots: [],
};

/** Whether a value has a backup's envelope. */
const isBackup = (raw: unknown): raw is Backup =>
  isRecord(raw) && raw.schema === BACKUP_SCHEMA && isRecord(raw.db) && isRecord(raw.settings);

/**
 * The backup in a parsed file or a decrypted cloud save. The userscript and this plugin write its
 * envelope and tables in the format above, so they are taken as written, as the userscript's own
 * import does; a table an older version did not have is empty. Entries hold what models wrote,
 * which neither checks, so they are read. Also accepts a bare lore pack (a list of entries,
 * or `{entries}`). Throws for anything else.
 */
export function readBackup(raw: unknown): Backup {
  if (isBackup(raw)) {
    return {
      ...raw,
      db: { ...NO_ROWS, ...raw.db, entries: read(entries, raw.db.entries) ?? [] },
    };
  }
  if (!Array.isArray(raw) && !isRecord(raw)) {
    throw new Error('백업 파일 형식 아님');
  }
  const legacy = read(entries, isRecord(raw) ? raw.entries : raw);
  if (!legacy) {
    throw new Error('지원하지 않는 백업 형식');
  }
  return {
    schema: 'legacy-lore-pack',
    version: 0,
    settings: null,
    localStorage: {},
    db: { ...NO_ROWS, entries: legacy },
  };
}

// region Importing

function mergeObjectMap(
  current: unknown,
  incoming: unknown,
  mode: PageMode,
): Record<string, unknown> {
  const cur = isRecord(current) ? cloneJson(current) : {};
  const inc = isRecord(incoming) ? cloneJson(incoming) : {};
  if (mode === 'backup') {
    return inc;
  }
  if (mode === 'add_missing') {
    Object.keys(inc).forEach((key) => {
      if (cur[key] === undefined) {
        cur[key] = inc[key];
      }
    });
  }
  return cur;
}

function applySettings(
  store: Store,
  importedSettings: Record<string, unknown>,
  replace: boolean,
  plan: ConflictPlan,
): void {
  const pageMode = plan.pageMode || (replace ? 'backup' : 'add_missing');
  const current: Record<string, unknown> = store.settings.config;
  const imported = cloneJson(importedSettings);
  // A backup never brings secrets, and must not blank the ones in use.
  SECRET_SETTING_KEYS.forEach((key) => (imported[key] = current[key] || ''));

  if (replace) {
    store.settings.replace(imported);
    return;
  }
  const merged = { ...current };
  if (plan.settingsMode === 'backup') {
    Object.keys(imported).forEach((key) => {
      if (!PAGE_SETTING_KEYS.includes(key)) {
        merged[key] = imported[key];
      }
    });
  }
  PAGE_SETTING_KEYS.forEach((key) => {
    if (imported[key] !== undefined) {
      merged[key] = mergeObjectMap(current[key], imported[key], pageMode);
    }
  });
  store.settings.replace(merged);
}

function applyLocalStorage(
  store: Store,
  data: Record<string, string>,
  replace: boolean,
  pageMode: PageMode,
): void {
  Object.keys(data).forEach((key) => {
    // The settings come from the backup's `settings`, never from a stray copy of their storage key.
    if (key === 'lore-injector-v5') {
      return;
    }
    const incoming = fromStorageString(key, data[key]);
    const isPageKey = PAGE_LS_KEYS.has(key);
    if (!replace && isPageKey && pageMode !== 'backup') {
      store.values.set(key, mergeObjectMap(store.values.get<unknown>(key, {}), incoming, pageMode));
    } else if (replace || pageMode === 'backup' || !isPageKey) {
      store.values.set(key, incoming);
    }
  });
}

export interface BackupAnalysis {
  summary: {
    packs: number;
    entries: number;
    embeddings: number;
    packConflicts: number;
    entryConflicts: number;
    settingKeys: number;
    pageSettingConflicts: number;
    localStorageKeys: number;
  };
  packConflicts: Array<{
    name: string;
    targetName: string;
    incomingCount: number;
    existingCount: number;
  }>;
  /** A plan that overwrites nothing: conflicting packs come in under new names. */
  defaultPlan: Required<ConflictPlan>;
}

/** What a merge of this backup would collide with, and the plan a merge uses by default. */
export function analyzeBackupConflicts(store: Store, backup: Backup): BackupAnalysis {
  const { db } = store;
  const { packs, entries, embeddings } = backup.db;
  const existingPackNames = new Set(db.packs.all().map((pack) => pack.name));
  const backupPackNames = new Set(packs.map((pack) => pack.name));
  entries.forEach((entry) => {
    if (entry.packName) {
      backupPackNames.add(entry.packName);
    }
  });

  const usedNames = new Set(existingPackNames);
  const packConflicts: BackupAnalysis['packConflicts'] = [];
  const packPlan: Required<ConflictPlan>['packPlan'] = {};
  Array.from(backupPackNames)
    .sort()
    .forEach((name) => {
      const hasConflict = existingPackNames.has(name);
      const targetName = hasConflict ? uniqueName(name, usedNames) : name;
      usedNames.add(targetName);
      packPlan[name] = { action: hasConflict ? 'rename' : 'merge', targetName };
      if (hasConflict) {
        packConflicts.push({
          name,
          targetName,
          incomingCount: entries.filter((entry) => (entry.packName || DEFAULT_PACK) === name)
            .length,
          existingCount: db.entries.filter((entry) => entry.packName === name).length,
        });
      }
    });

  const existingNames = new Set(
    db.entries.all().map((entry) => `${entry.packName}\n${entry.name}`),
  );
  const entryConflicts = entries.filter((entry) =>
    existingNames.has(`${entry.packName || DEFAULT_PACK}\n${entry.name}`),
  ).length;
  const backupSettings = backup.settings || {};
  const currentSettings: Record<string, unknown> = store.settings.config;

  return {
    summary: {
      packs: backupPackNames.size,
      entries: entries.length,
      embeddings: embeddings.length,
      packConflicts: packConflicts.length,
      entryConflicts,
      settingKeys: Object.keys(backupSettings).length,
      pageSettingConflicts: PAGE_SETTING_KEYS.filter(
        (key) => backupSettings[key] && currentSettings[key],
      ).length,
      localStorageKeys: Object.keys(backup.localStorage).length,
    },
    packConflicts,
    defaultPlan: {
      packPlan,
      entryConflictMode: 'add_new',
      settingsMode: 'keep',
      pageMode: 'add_missing',
    },
  };
}

/**
 * Loads a backup. "replace" makes the store equal to the backup; "merge" adds the backup's packs
 * to what is stored, following the conflict plan. A failure leaves the store as it was.
 */
export function importFullBackup(
  store: Store,
  backup: Backup,
  mode: 'replace' | 'merge',
  conflictPlan: ConflictPlan = {},
): ImportReport {
  const { db } = store;
  const tableNames: Array<TableName> = [...DB_TABLES];
  const undoTables = db.checkpoint(tableNames);
  const previousConfig = cloneJson(store.settings.config);
  const previousValues: Record<string, unknown> = {};
  store.values
    .keys()
    .forEach((key) => (previousValues[key] = cloneJson(store.values.get<unknown>(key, null))));

  try {
    return runImport(store, backup, mode, conflictPlan);
  } catch (error) {
    undoTables();
    store.settings.replace(previousConfig);
    store.values.keys().forEach((key) => {
      if (!(key in previousValues)) {
        store.values.delete(key);
      }
    });
    Object.keys(previousValues).forEach((key) => store.values.set(key, previousValues[key]));
    throw error;
  }
}

function runImport(
  store: Store,
  backup: Backup,
  mode: 'replace' | 'merge',
  conflictPlan: ConflictPlan,
): ImportReport {
  const { db, settings } = store;
  const replace = mode === 'replace';
  // The store keeps the rows it is given, and the caller may read the backup again.
  const { packs, entries, embeddings, workingMemory, encounters, entryVersions, snapshots } =
    cloneJson(backup.db);
  const packPlan = conflictPlan.packPlan || {};
  const entryConflictMode = conflictPlan.entryConflictMode || 'add_new';
  const planFor = (packName: string): { action: PackAction; targetName: string } =>
    (!replace && packPlan[packName]) || { action: 'merge', targetName: packName };
  /** Backup entry ID to stored entry ID; null for an entry that was not imported. */
  const idMap = new Map<number, number | null>();

  if (replace) {
    DB_TABLES.forEach((name) => db[name].replaceAll([]));
  }

  if (backup.settings && (replace || conflictPlan.settingsMode)) {
    applySettings(store, backup.settings, replace, conflictPlan);
  }

  if (!replace) {
    Object.values(packPlan).forEach((plan) => {
      if (plan.action === 'replace' && plan.targetName) {
        deletePackData(db, plan.targetName);
      }
    });
  }

  packs.forEach((pack) => {
    const plan = planFor(pack.name);
    if (plan.action === 'skip') {
      return;
    }
    const targetName = plan.targetName || pack.name;
    if (replace || plan.action !== 'merge' || !db.packs.get(targetName)) {
      db.packs.put({ ...pack, name: targetName });
    }
  });

  const touchedPacks = new Set<string>();
  entries.forEach(({ id: oldId, ...draft }) => {
    const remember = (id: number | null) => {
      if (oldId !== undefined) {
        idMap.set(oldId, id);
      }
    };
    const sourcePack = draft.packName || DEFAULT_PACK;
    const plan = planFor(sourcePack);
    if (plan.action === 'skip') {
      return remember(null);
    }
    const packName = plan.targetName || sourcePack;
    touchedPacks.add(packName);
    const entry = normalizeLoreEntry({
      ...draft,
      type: draft.type ?? '',
      packName,
      triggers: draft.triggers || [draft.name],
    });

    if (replace) {
      return remember(db.entries.put(oldId === undefined ? entry : { ...entry, id: oldId }).id);
    }
    const existing = db.entries
      .all()
      .find((stored) => stored.packName === packName && stored.name === entry.name);
    if (!existing) {
      return remember(db.entries.put(entry).id);
    }
    if (entryConflictMode === 'update') {
      db.entries.update(existing.id, entry);
      // The stored vectors describe the entry's old text.
      db.embeddings.deleteWhere((row) => row.entryId === existing.id);
      return remember(existing.id);
    }
    if (entryConflictMode === 'keep') {
      return remember(null);
    }
    const names = new Set(
      db.entries.filter((stored) => stored.packName === packName).map((stored) => stored.name),
    );
    remember(db.entries.put({ ...entry, name: uniqueName(entry.name, names) }).id);
  });

  const mappedEntryId = (id: number): number | null | undefined => (replace ? id : idMap.get(id));
  /** The row as a merge stores it: under a new ID. */
  const renumbered = <Row extends { id?: number }>(row: Row): Row => {
    const copy = { ...row };
    delete copy.id;
    return copy;
  };

  embeddings.forEach((row) => {
    const entryId = mappedEntryId(row.entryId);
    if (entryId == null) {
      return;
    }
    // One vector per entry and field, as the userscript's unique index enforces.
    if (
      !replace &&
      db.embeddings.filter((stored) => stored.entryId === entryId && stored.field === row.field)
        .length
    ) {
      return;
    }
    const stored = { ...(replace ? row : renumbered(row)), entryId };
    const entry = db.entries.get(entryId);
    if (entry && stored.packName !== undefined) {
      stored.packName = entry.packName;
    }
    db.embeddings.put(stored);
  });

  workingMemory.forEach((row) => db.workingMemory.put(row));

  encounters.forEach((row) => {
    if (replace) {
      return db.encounters.put(row);
    }
    // One row per chat and pair, as the userscript's unique index enforces.
    const same = (stored: EncounterRow) =>
      (stored.chatKey || '') === (row.chatKey || '') &&
      stored.char1 === row.char1 &&
      stored.char2 === row.char2;
    if (!db.encounters.filter(same).length) {
      db.encounters.put(renumbered(row));
    }
  });

  entryVersions.forEach((row) => {
    if (replace) {
      return db.entryVersions.put(row);
    }
    const entryId = mappedEntryId(row.entryId);
    // History of an entry that was not imported would attach to whichever entry has its number.
    if (entryId != null) {
      db.entryVersions.put({ ...renumbered(row), entryId });
    }
  });

  snapshots.forEach((row) => {
    if (replace) {
      return db.snapshots.put(row);
    }
    // Unlike the userscript, follow the pack's plan, so a renamed pack's snapshots cannot be
    // restored over the pack that kept the name.
    const plan = planFor(row.packName);
    if (plan.action !== 'skip') {
      db.snapshots.put({ ...renumbered(row), packName: plan.targetName || row.packName });
    }
  });

  touchedPacks.forEach((packName) => {
    if (!db.packs.get(packName)) {
      db.packs.put({ name: packName, entryCount: 0, project: settings.config.activeProject || '' });
    }
  });
  recountPacks(db);

  applyLocalStorage(
    store,
    backup.localStorage,
    replace,
    conflictPlan.pageMode || (replace ? 'backup' : 'add_missing'),
  );

  return {
    packs: db.packs.all().length,
    entries: entries.length,
    embeddings: embeddings.length,
    touchedPacks: Array.from(touchedPacks),
    mode,
  };
}

/** What a backup holds, shown in the cloud save list and stored encrypted with each cloud save. */
export interface BackupSummary {
  schema: string;
  version: number;
  exportedAt?: number;
  appVersion: string;
  includeSecrets: boolean;
  serverSlim: boolean;
  /** The names of the backup's packs. */
  packs: Array<string>;
  entryCount: number;
  embeddingCount: number;
  embeddingExcluded: boolean;
  historyExcluded: boolean;
  logsExcluded: boolean;
  settingCount: number;
  localStorageCount: number;
}

export function backupSummary(backup: Backup): BackupSummary {
  const { packs, entries, embeddings } = backup.db;
  const packNames = new Set(packs.map((pack) => pack.name));
  entries.forEach((entry) => {
    if (entry.packName) {
      packNames.add(entry.packName);
    }
  });
  return {
    schema: backup.schema,
    version: backup.version,
    exportedAt: backup.exportedAt,
    appVersion: backup.appVersion || '',
    includeSecrets: !!backup.includeSecrets,
    serverSlim: !!backup.serverSlim,
    packs: Array.from(packNames).sort(),
    entryCount: entries.length,
    embeddingCount: embeddings.length,
    embeddingExcluded: !!backup.embeddingExcluded,
    historyExcluded: !!backup.historyExcluded,
    logsExcluded: !!backup.logsExcluded,
    settingCount: backup.settings ? Object.keys(backup.settings).length : 0,
    localStorageCount: Object.keys(backup.localStorage).length,
  };
}
