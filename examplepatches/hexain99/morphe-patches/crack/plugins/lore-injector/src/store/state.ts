// Settings and small state, kept in memory and stored in the plugin's database: the settings as one
// JSON row of the `state` table, each value as a row of the `kv` table.
//
// `config` is what the userscript keeps in localStorage under "lore-injector-v5". `values` holds
// what it keeps under its other localStorage keys ("lore-turn-counters" and so on), under the same
// names and parsed, so backup.ts can map both to and from a backup.
import { defaultSettings, readSettings } from '../defaults.ts';
import type { Config } from '../defaults.ts';
import type { ChatMap } from '../types.ts';
import { cloneJson } from '../util.ts';
import type { Write, Writer } from './sql.ts';

export interface Settings {
  /** The live settings. Change it in place, then call save. */
  config: Config;
  save(): void;
  /** Calls back after each `save`, so what shows a setting can follow it. Returns the undo. */
  onSave(listener: () => void): () => void;
  /** Replaces every setting, as a restore does. Missing keys get their defaults. */
  replace(config: unknown): void;
}

/** Settings as the store sees them. */
export interface StoredSettings extends Settings {
  /** Takes what the database holds, or undefined when it holds no settings. */
  load(stored: unknown): void;
  takeChanges(writer: Writer): Array<Write>;
  changedAll(): void;
}

export interface Values {
  /** The value stored under the key, which the caller knows the type of, or the fallback. */
  get<T>(key: string, fallback: T): T;
  set(key: string, value: unknown): void;
  delete(key: string): void;
  keys(): Array<string>;
}

/** Values as the store sees them. */
export interface StoredValues extends Values {
  load(stored: Record<string, unknown>): void;
  takeChanges(writer: Writer): Array<Write>;
  changedAll(): void;
}

/** Keeps the newest chats' newest log items, so logs cannot grow the settings file forever. */
function pruneLogs<T>(
  logs: ChatMap<Array<T>>,
  maxChats: number,
  maxItems: number,
): ChatMap<Array<T>> {
  // Logs are newest first.
  return Object.fromEntries(
    Object.entries(logs)
      .slice(-maxChats)
      .map(([chatKey, items]) => [chatKey, (items || []).slice(0, maxItems)]),
  );
}

/** The key of the settings in the state table. */
export const SETTINGS_KEY = 'settings';

/** `changed` is called on every change, for the store to schedule a save. */
export function createSettings(changed: () => void): StoredSettings {
  let dirty = false;
  const listeners = new Set<() => void>();

  const settings: StoredSettings = {
    config: defaultSettings(),
    save() {
      dirty = true;
      changed();
      listeners.forEach((listener) => listener());
    },
    onSave(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    replace(config) {
      settings.config = readSettings(cloneJson(config));
      settings.save();
    },
    load(stored) {
      settings.config = readSettings(stored ?? {});
      dirty = false;
    },
    takeChanges(writer) {
      if (!dirty) {
        return [];
      }
      dirty = false;
      const stored = cloneJson(settings.config);
      stored.urlExtLogs = pruneLogs(stored.urlExtLogs, 30, 20);
      stored.urlInjLogs = pruneLogs(stored.urlInjLogs, 30, 60);
      stored.urlRefinerLogs = pruneLogs(stored.urlRefinerLogs, 30, 20);
      return [writer.upsert('state', SETTINGS_KEY, stored)];
    },
    changedAll() {
      dirty = true;
    },
  };
  return settings;
}

/** Whether a value is stored under a key. The caller names its type, which nothing checks. */
const holds = <T>(values: object, key: string): values is Record<string, T> =>
  Object.prototype.hasOwnProperty.call(values, key);

/** `changed` is called on every change, for the store to schedule a save. */
export function createValues(changed: () => void): StoredValues {
  let values: Record<string, unknown> = {};
  /** Keys set or deleted since the last save. */
  let dirty = new Set<string>();
  /** Whether the next save writes every value. */
  let rewrite = false;

  function touch(key: string): void {
    dirty.add(key);
    changed();
  }

  /** The value as stored, or undefined for none: JSON leaves out an undefined value. */
  const text = (key: string): string | undefined =>
    Object.prototype.hasOwnProperty.call(values, key) ? JSON.stringify(values[key]) : undefined;

  return {
    get(key, fallback) {
      return holds<typeof fallback>(values, key) ? values[key] : fallback;
    },
    set(key, value) {
      values[key] = value;
      touch(key);
    },
    delete(key) {
      delete values[key];
      touch(key);
    },
    keys: () => Object.keys(values),
    load(stored) {
      values = stored;
      dirty = new Set();
      rewrite = false;
    },
    takeChanges(writer) {
      const statements: Array<Write> = [];
      if (rewrite) {
        statements.push(writer.clear('kv'));
        dirty = new Set(Object.keys(values));
      }
      rewrite = false;
      dirty.forEach((key) => {
        statements.push(
          text(key) === undefined
            ? writer.delete('kv', key)
            : writer.upsert('kv', key, values[key]),
        );
      });
      dirty = new Set();
      return statements;
    },
    changedAll() {
      rewrite = true;
    },
  };
}
