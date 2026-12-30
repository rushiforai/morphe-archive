// The switches every room shares, stored by name in `setting` and kept in memory so a send reads
// them without waiting. Whether messages carry reminders and whether a model reads the turns a room
// may also set for itself, in `chat_override`; a room without its own value follows every room's.
import { and, eq, inArray } from 'drizzle-orm/sql';
import { chatOverride, setting } from '../schema.ts';
import type { Orm } from '../../../lib/database.ts';
import { errorMessage } from '../../../lib/util.ts';

/** The switches a room may set for itself. */
export type OwnSwitchName = 'inline' | 'learn';
export type SwitchName =
  | OwnSwitchName
  | 'in_reply'
  | 'recall_order'
  | 'reply_recall'
  | 'reply_check';

export interface Switch {
  /** Resolves once the stored values are in memory. It never rejects: what cannot load counts as off. */
  loaded: Promise<void>;
  /** Whether the switch is on in the room: its own value, or else every room's. False while the values still load. */
  given(chatId: string): boolean;
  /** Every room's value. False while the values still load. */
  common(): boolean;
  /** Stores every room's value, then puts it in force. Rejects, with it as it was, when it cannot be stored. */
  setCommon(on: boolean): Promise<void>;
  /** Calls back with the room whose own value changed, and with null when every room's did or the values loaded. */
  onChange(listener: (chatId: string | null) => void): () => void;
}

export interface OwnSwitch extends Switch {
  /** The room's own value, or undefined when it follows every room's. */
  own(chatId: string): boolean | undefined;
  /** Stores the room's own value, or with null makes it follow every room's again. Rejects, with it as it was, when it cannot be stored. */
  setOwn(chatId: string, on: boolean | null): Promise<void>;
}

/** Stores settings by name, replacing what they held. */
export async function storeSettings(orm: Orm, values: Record<string, string>): Promise<void> {
  for (const [name, value] of Object.entries(values)) {
    await orm
      .insert(setting)
      .values({ name, value })
      .onConflictDoUpdate({ target: setting.name, set: { value } });
  }
}

/** Reads settings by name. */
export async function readSettings(
  orm: Orm,
  names: ReadonlyArray<string>,
): Promise<Map<string, string>> {
  const rows = await orm
    .select()
    .from(setting)
    .where(inArray(setting.name, [...names]));
  return new Map(rows.map((row) => [row.name, row.value]));
}

/** `ready` resolves once the database can be read. `atFirst` is every room's value until the player sets one. */
export function createSwitch(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
  name: OwnSwitchName,
): OwnSwitch;
export function createSwitch(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
  name: SwitchName,
  atFirst?: boolean,
): Switch;
export function createSwitch(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
  name: SwitchName,
  atFirst = false,
): OwnSwitch {
  let common: boolean | undefined;
  const own = new Map<string, boolean>();
  const listeners = new Set<(chatId: string | null) => void>();
  const notify = (chatId: string | null) => listeners.forEach((listener) => listener(chatId));

  const loaded = ready
    .then(() =>
      Promise.all([
        readSettings(orm, [name]),
        orm.select().from(chatOverride).where(eq(chatOverride.name, name)),
      ]),
    )
    .then(
      ([settings, rows]) => {
        const stored = settings.get(name);
        common = stored === undefined ? atFirst : stored === '1';
        for (const row of rows) {
          own.set(row.chatId, row.on);
        }
      },
      (error: unknown) => {
        warn(`Cannot read the switch ${name}, so it is off: ${errorMessage(error)}`);
        common = false;
      },
    )
    .then(() => notify(null));

  return {
    loaded,
    given: (chatId) => own.get(chatId) ?? common === true,
    common: () => common === true,
    own: (chatId) => own.get(chatId),
    async setCommon(on) {
      await loaded;
      if (common === on) {
        return;
      }
      await storeSettings(orm, { [name]: on ? '1' : '0' });
      common = on;
      notify(null);
    },
    async setOwn(chatId, on) {
      await loaded;
      if ((own.get(chatId) ?? null) === on) {
        return;
      }
      const where = and(eq(chatOverride.chatId, chatId), eq(chatOverride.name, name));
      if (on === null) {
        await orm.delete(chatOverride).where(where);
      } else {
        await orm
          .insert(chatOverride)
          .values({ chatId, name, on })
          .onConflictDoUpdate({ target: [chatOverride.chatId, chatOverride.name], set: { on } });
      }
      if (on === null) {
        own.delete(chatId);
      } else {
        own.set(chatId, on);
      }
      notify(chatId);
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
