// Which rooms use this plugin: the stored choices, kept in memory so nothing waits on the database
// to decide what to do with a message being sent. A room the player switched keeps its choice by
// its chat ID; every other room, a new one or a fork too, follows the choice for new rooms. An app
// without the lore injector uses everyRoomChoices instead, which leaves the stored choices alone.
import { readSettings, storeSettings } from './consent.ts';
import { optIn } from '../schema.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

const DEFAULT = 'opt_in.default';

export interface RoomChoices {
  /** True in an app without the lore injector, where every room uses this plugin and none can switch. */
  everyRoom: boolean;
  /** Resolves once the stored choices are in memory. It never rejects: choices that cannot load count as never made. */
  loaded: Promise<void>;
  /** Whether the room uses this plugin, or undefined while the stored choices still load. */
  uses(chatId: string): boolean | undefined;
  /** Calls back with the room whose choice changed, and with null when the choices have loaded or the choice for new rooms changed. Returns the undo. */
  onChange(listener: (chatId: string | null) => void): () => void;
  /** Stores the room's choice, then puts it in force. Rejects, with the choice as it was, when it cannot be stored. */
  set(chatId: string, uses: boolean): Promise<void>;
  /** Whether the rooms nobody switched use this plugin. */
  byDefault(): boolean;
  /** Stores whether the rooms nobody switched use this plugin, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  setDefault(on: boolean): Promise<void>;
}

/** `ready` resolves once the database can be read. */
export function createRoomChoices(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
): RoomChoices {
  /** Whether each room the player switched uses this plugin, or null until they are read. */
  let switched: Map<string, boolean> | null = null;
  /** Whether the rooms nobody switched use this plugin. */
  let byDefault = false;
  /** The rooms asked about since the app started, which a change of the default concerns. */
  const asked = new Set<string>();
  const listeners = new Set<(chatId: string | null) => void>();

  function notify(chatId: string | null): void {
    listeners.forEach((listener) => {
      try {
        listener(chatId);
      } catch (error) {
        warn(`A room choice listener failed: ${errorMessage(error)}`);
      }
    });
  }

  const loaded = ready
    .then(() => Promise.all([orm.select().from(optIn), readSettings(orm, [DEFAULT])]))
    .then(
      ([rows, settings]) => {
        byDefault = settings.get(DEFAULT) === '1';
        return rows.map((row): [string, boolean] => [row.chatId, row.on]);
      },
      (error: unknown) => {
        warn(`Cannot read which chats use this plugin, so none does: ${errorMessage(error)}`);
        byDefault = false;
        return [];
      },
    )
    .then((rows) => {
      switched = new Map(rows);
      notify(null);
    });

  function uses(chatId: string): boolean | undefined {
    asked.add(chatId);
    return switched ? (switched.get(chatId) ?? byDefault) : undefined;
  }

  return {
    everyRoom: false,
    loaded,
    uses,
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    async set(chatId, on) {
      await loaded;
      if (!switched || uses(chatId) === on) {
        return;
      }
      await orm
        .insert(optIn)
        .values({ chatId, on })
        .onConflictDoUpdate({ target: optIn.chatId, set: { on } });
      switched.set(chatId, on);
      notify(chatId);
    },
    byDefault: () => byDefault,
    async setDefault(on) {
      await loaded;
      if (!switched || byDefault === on) {
        return;
      }
      await storeSettings(orm, { [DEFAULT]: on ? '1' : '0' });
      byDefault = on;
      [...asked].filter((chatId) => !switched?.has(chatId)).forEach(notify);
      notify(null);
    },
  };
}

/** The choice in an app without the lore injector: every room uses this plugin, and no stored opt-in is read or written. */
export function everyRoomChoices(): RoomChoices {
  return {
    everyRoom: true,
    loaded: Promise.resolve(),
    uses: () => true,
    onChange: () => () => {},
    set: () => Promise.reject(new Error('An app without the lore injector has no choice to make')),
    byDefault: () => true,
    setDefault: () =>
      Promise.reject(new Error('An app without the lore injector has no choice to make')),
  };
}
