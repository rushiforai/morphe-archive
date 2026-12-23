// What each chat chose: which contributors are switched on in it, and which of them gets space
// first when a message runs short. Kept in memory, so asking who contributes to a message waits on
// nothing, and stored a chat at a time. Until the player sets a contributor's switch in a
// chat, it is on there only when its plugin says so, and a switched-off one keeps its place in the
// order.
//
// Choices that cannot be read are not taken for choices never made: nothing is on and nothing can
// be changed until a read succeeds, so a chat's switched-off plugin does not come back on and a
// later change does not overwrite what the chat stored. A change that cannot be saved is taken
// back.
//
// The order is priority alone. Where a block goes in the message is its plugin's to say.
import type { Room } from './api.ts';
import { errorMessage } from '../../lib/util.ts';

export interface Choice {
  /** The plugins the player put in order, from the one that gets space first. */
  order: ReadonlyArray<string>;
  /** The plugins the player switched on. */
  on: ReadonlyArray<string>;
  /** The plugins the player switched off. One in neither list is as its plugin says. */
  off: ReadonlyArray<string>;
}

const NONE: Choice = { order: [], on: [], off: [] };

/** Whether a plugin is on in a room whose player never set its switch. */
export type DefaultOn = (pluginId: string) => boolean;
const offByDefault: DefaultOn = () => false;

export interface Row {
  pluginId: string;
  on: boolean;
}

export interface Rooms {
  /** Resolves once the first read of the stored choices is over, whether or not it succeeded. Never rejects. */
  loaded: Promise<void>;
  /** 'ready' once the stored choices are in memory, and 'unreadable' after a read that failed. */
  state(): 'loading' | 'ready' | 'unreadable';
  /** Reads the stored choices again after a read that failed. Resolves when the read is over. */
  retry(): Promise<void>;
  /** Those of `plugins` that are on in the room, from the one that gets space first. None until the stored choices are in memory. */
  priority(
    room: Room,
    plugins: ReadonlyArray<string>,
    defaultOn?: DefaultOn,
  ): ReadonlyArray<string>;
  /**
   * One row for each of `plugins`, in the room's order. A plugin the player never placed comes
   * after those they did, by ID. Every row is off until the stored choices are in memory.
   */
  rows(room: Room, plugins: ReadonlyArray<string>, defaultOn?: DefaultOn): ReadonlyArray<Row>;
  /** Changes nothing until the stored choices are in memory, as `move`. */
  setOn(room: Room, pluginId: string, on: boolean): void;
  /** Moves the plugin to position `to` among the rows of `plugins`. */
  move(room: Room, pluginId: string, to: number, plugins: ReadonlyArray<string>): void;
  /**
   * Calls back with the room whose choice changed, and with null when a read of the stored choices
   * is over or a change that could not be saved was taken back. Returns the undo.
   */
  onChange(listener: (room: Room | null) => void): () => void;
}

/** The chats' choices as the plugin's database holds them. */
export interface RoomStore {
  /** Every chat that stores a choice, with it. */
  read(): Promise<ReadonlyArray<[Room, Choice]>>;
  /** Stores the chat's choice in place of the one it stored. */
  write(room: Room, choice: Choice): Promise<void>;
}

export interface RoomsDeps {
  store: RoomStore;
  warn(message: string): void;
  /** A change could not be saved and was taken back. */
  unsaved?(): void;
}

const keyOf = (room: Room) => `${room.kind}:${room.chatId}`;

/** `plugins` in the order given, then those it leaves out, by ID. */
function arranged(order: ReadonlyArray<string>, plugins: ReadonlyArray<string>): Array<string> {
  const among = new Set(plugins);
  const placed = new Set(order);
  return [
    ...order.filter((id) => among.has(id)),
    ...[...among].filter((id) => !placed.has(id)).sort((a, b) => (a < b ? -1 : a > b ? 1 : 0)),
  ];
}

export function createRooms(deps: RoomsDeps): Rooms {
  /** Null until a read succeeds. */
  let choices: Record<string, Choice> | null = null;
  /** The choices as stored. */
  let saved: Record<string, Choice> | null = null;
  let state: ReturnType<Rooms['state']> = 'loading';
  const listeners = new Set<(room: Room | null) => void>();
  const notify = (room: Room | null) => listeners.forEach((listener) => listener(room));
  let writing: Promise<unknown> = Promise.resolve();
  /** Per chat, how many changes of its choice were made. */
  const writes = new Map<string, number>();

  function read(): Promise<void> {
    state = 'loading';
    return deps.store
      .read()
      .then(
        (read) => {
          choices = saved = Object.fromEntries(read.map(([room, choice]) => [keyOf(room), choice]));
          state = 'ready';
        },
        (error: unknown) => {
          deps.warn(`Cannot read the chats' choices: ${errorMessage(error)}`);
          state = 'unreadable';
        },
      )
      .then(() => notify(null));
  }
  const loaded = read();
  let reading = loaded;

  const choiceOf = (room: Room): Choice => choices?.[keyOf(room)] ?? NONE;

  function change(room: Room, next: Choice): void {
    if (!choices) {
      return;
    }
    const key = keyOf(room);
    choices = { ...choices, [key]: next };
    const write = (writes.get(key) ?? 0) + 1;
    writes.set(key, write);
    writing = writing
      .then(() => deps.store.write(room, next))
      .then(
        () => {
          saved = { ...saved, [key]: next };
        },
        (error: unknown) => {
          deps.warn(`Cannot save the chats' choices: ${errorMessage(error)}`);
          // A later change of the chat is still to be written, with this one in it.
          if (write !== writes.get(key) || !choices) {
            return;
          }
          choices = { ...choices, [key]: saved?.[key] ?? NONE };
          deps.unsaved?.();
          notify(null);
        },
      );
    notify(room);
  }

  function rows(room: Room, plugins: ReadonlyArray<string>, defaultOn: DefaultOn): Array<Row> {
    const { order, on, off } = choiceOf(room);
    return arranged(order, plugins).map((pluginId) => ({
      pluginId,
      on: !!choices && (on.includes(pluginId) || (!off.includes(pluginId) && defaultOn(pluginId))),
    }));
  }

  return {
    loaded,
    state: () => state,
    retry() {
      if (state === 'unreadable') {
        reading = read();
      }
      return reading;
    },
    priority(room, plugins, defaultOn = offByDefault) {
      return rows(room, plugins, defaultOn).flatMap((row) => (row.on ? [row.pluginId] : []));
    },
    rows: (room, plugins, defaultOn = offByDefault) => rows(room, plugins, defaultOn),
    setOn(room, pluginId, on) {
      if (!choices) {
        return;
      }
      const choice = choiceOf(room);
      if ((on ? choice.on : choice.off).includes(pluginId)) {
        return;
      }
      const without = (list: ReadonlyArray<string>) => list.filter((id) => id !== pluginId);
      change(room, {
        ...choice,
        on: on ? [...choice.on, pluginId] : without(choice.on),
        off: on ? without(choice.off) : [...choice.off, pluginId],
      });
    },
    move(room, pluginId, to, plugins) {
      if (!choices) {
        return;
      }
      const choice = choiceOf(room);
      const shown = arranged(choice.order, plugins);
      if (!shown.includes(pluginId)) {
        return;
      }
      const moved = shown.filter((id) => id !== pluginId);
      moved.splice(Math.max(0, Math.min(moved.length, to)), 0, pluginId);
      if (moved.every((id, at) => id === shown[at])) {
        return;
      }
      const absent = choice.order.filter((id) => !plugins.includes(id));
      change(room, { ...choice, order: [...moved, ...absent] });
    },
    onChange(listener) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
  };
}
