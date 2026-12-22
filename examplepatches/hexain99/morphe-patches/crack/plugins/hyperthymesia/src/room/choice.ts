// Which rooms use this plugin: the stored choices, kept in memory, where both memory plugins read
// them (api.ts). A room the player switched keeps its choice by its chat ID; every other room, a new
// one or a fork too, follows the choice for new rooms. An app without the lore injector uses
// everyRoomChoices instead, which leaves the stored choices alone.
import type { MemoryPlugin, RoomChoice } from '../api.ts';
import { readSettings, storeSettings } from './consent.ts';
import { optIn } from '../schema.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

const DEFAULT = 'opt_in.default';

export interface RoomChoices extends RoomChoice {
  /** True in an app without the lore injector, where every room uses this plugin and none can switch. */
  everyRoom: boolean;
  /** Stores the room's choice, then puts it in force. Rejects, with the choice as it was, when it cannot be stored. */
  set(chatId: string, plugin: MemoryPlugin): Promise<void>;
  /** Whether the rooms nobody switched use this plugin. */
  byDefault(): boolean;
  /** Stores whether the rooms nobody switched use this plugin, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  setDefault(on: boolean): Promise<void>;
  /** Ends this plugin's part: every room is the lore injector's again, as in an app without this plugin. */
  stop(): void;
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
  let stopped = false;
  /** How often each room's choice changed since the app started. */
  const generations = new Map<string, number>();
  /** The rooms asked about since the app started, which a change of the default or a stop concerns. */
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
      (error) => {
        // Without its database this plugin runs in no room, so none is taken from the lore injector.
        warn(`Cannot read which chats use this plugin, so none does: ${errorMessage(error)}`);
        byDefault = false;
        return [];
      },
    )
    .then((rows) => {
      switched = new Map(rows);
      notify(null);
    });

  function owner(chatId: string): MemoryPlugin | undefined {
    asked.add(chatId);
    if (stopped) return 'lore-injector';
    if (!switched) return undefined;
    return (switched.get(chatId) ?? byDefault) ? 'hyperthymesia' : 'lore-injector';
  }

  const generation = (chatId: string) => generations.get(chatId) || 0;
  /** Tells each room that its choice changed. */
  function changed(chatIds: readonly string[]): void {
    chatIds.forEach((chatId) => {
      generations.set(chatId, generation(chatId) + 1);
      notify(chatId);
    });
  }

  return {
    everyRoom: false,
    loaded,
    owner,
    claim(chatId, plugin) {
      if (owner(chatId) !== plugin) return () => false;
      const claimed = generation(chatId);
      return () => owner(chatId) === plugin && generation(chatId) === claimed;
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    async set(chatId, plugin) {
      await loaded;
      if (!switched || stopped || owner(chatId) === plugin) return;
      const on = plugin === 'hyperthymesia';
      await orm
        .insert(optIn)
        .values({ chatId, on })
        .onConflictDoUpdate({ target: optIn.chatId, set: { on } });
      switched.set(chatId, on);
      changed([chatId]);
    },
    byDefault: () => byDefault,
    async setDefault(on) {
      await loaded;
      if (!switched || stopped || byDefault === on) return;
      await storeSettings(orm, { [DEFAULT]: on ? '1' : '0' });
      byDefault = on;
      changed([...asked].filter((chatId) => !switched?.has(chatId)));
      notify(null);
    },
    stop() {
      if (stopped) return;
      stopped = true;
      changed([...asked]);
    },
  };
}

/** The choice in an app without the lore injector: every room uses this plugin, and no stored opt-in is read or written. */
export function everyRoomChoices(): RoomChoices {
  let stopped = false;
  const owner = (): MemoryPlugin => (stopped ? 'lore-injector' : 'hyperthymesia');
  return {
    everyRoom: true,
    loaded: Promise.resolve(),
    owner,
    claim: (_chatId, plugin) => (owner() === plugin ? () => owner() === plugin : () => false),
    onChange: () => () => {},
    set: () => Promise.reject(new Error('An app without the lore injector has no choice to make')),
    byDefault: () => true,
    setDefault: () =>
      Promise.reject(new Error('An app without the lore injector has no choice to make')),
    stop() {
      stopped = true;
    },
  };
}
