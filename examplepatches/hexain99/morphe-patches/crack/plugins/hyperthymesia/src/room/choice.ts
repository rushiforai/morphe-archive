// Which rooms use this plugin: the stored choices, kept in memory so nothing waits on the database
// to decide what to do with a message being sent. A room the player switched keeps its choice by
// its chat ID; every other room, a new one or a fork too, follows the choice for every room, which
// is off until the player turns it on.
//
// Using the plugin includes adding memories to messages. A room that used it without them before the
// two were one choice stays without them until the player switches the plugin on for it again.
import { and, eq, inArray } from 'drizzle-orm/sql';
import { readSettings, storeSettings } from './consent.ts';
import { chatOverride, optIn } from '../schema.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

const DEFAULT = 'opt_in.default';
const ATTACHES = 'inline';

export interface RoomChoices {
  /** Resolves once the stored choices are in memory. It never rejects: choices that cannot load count as never made, and then no room uses the plugin. */
  loaded: Promise<void>;
  /** Whether the room uses this plugin, or undefined while the stored choices still load. */
  uses(chatId: string): boolean | undefined;
  /** Whether the room uses this plugin and was not left without memories in its messages. */
  attaches(chatId: string): boolean;
  /** Calls back with the room whose choice changed, and with null when the choices have loaded or the choice for every room changed. Returns the undo. */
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
  /** The rooms that use the plugin without memories in their messages. */
  const bare = new Set<string>();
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
    .then(() =>
      Promise.all([
        orm.select().from(optIn),
        readSettings(orm, [DEFAULT]),
        orm
          .select()
          .from(chatOverride)
          .where(and(eq(chatOverride.name, ATTACHES), eq(chatOverride.on, false))),
      ]),
    )
    .then(
      ([rows, settings, without]) => {
        byDefault = settings.get(DEFAULT) === '1';
        without.forEach((row) => bare.add(row.chatId));
        return rows.map((row): [string, boolean] => [row.chatId, row.on]);
      },
      (error: unknown) => {
        warn(`Cannot read which chats use this plugin, so none does: ${errorMessage(error)}`);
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

  /** Lets the rooms' messages have memories again. */
  async function attach(rooms: ReadonlyArray<string>): Promise<void> {
    if (rooms.length) {
      await orm
        .delete(chatOverride)
        .where(and(eq(chatOverride.name, ATTACHES), inArray(chatOverride.chatId, [...rooms])));
      rooms.forEach((chatId) => bare.delete(chatId));
    }
  }

  return {
    loaded,
    uses,
    attaches: (chatId) => uses(chatId) === true && !bare.has(chatId),
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    async set(chatId, on) {
      await loaded;
      if (!switched || uses(chatId) === on) {
        return;
      }
      if (on) {
        await attach([chatId].filter((each) => bare.has(each)));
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
      if (on) {
        await attach([...bare].filter((chatId) => !switched?.has(chatId)));
      }
      await storeSettings(orm, { [DEFAULT]: on ? '1' : '0' });
      byDefault = on;
      [...asked].filter((chatId) => !switched?.has(chatId)).forEach(notify);
      notify(null);
    },
  };
}
