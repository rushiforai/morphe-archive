// Where the steps of a room's change history (store/changelog.ts) belong in its chat: each after the
// newest message that was there when it happened. Most steps, such as an edit or a rewind, are about
// no message, so their time places all of them alike. A step after a message deleted since belongs
// to the one before it.
//
// Rows look their message up here, so nothing is read or worked out while the chat scrolls. The history
// is read back to the oldest message loaded, again when an older page loads or the history changes.
import { loadedMessages } from '../platform/messages.ts';
import type { LoadedMessages, MessageLists } from '../platform/messages.ts';
import type { LogItem, ReadSteps } from '../store/changelog.ts';
import { errorMessage } from '../../../lib/util.ts';

export interface Timeline {
  /** A message of the chat shows in a list of that order: follows the list, once. */
  open(chatId: string, sortOrder: string): void;
  /** The steps after the message, oldest first: the same list until it changes, or undefined without one. */
  after(chatId: string, sortOrder: string, messageId: string): ReadonlyArray<LogItem> | undefined;
  /** The history of the chat, or with null of any chat, may have changed. */
  changed(chatId: string | null): void;
  onChange(listener: () => void): () => void;
  stop(): void;
}

export interface TimelineDeps {
  lists: MessageLists;
  /** The steps to show since a time, newest first. */
  read(chatId: string, since: number, known: ReadSteps): Promise<Array<LogItem>>;
  warn(message: string): void;
}

type Placed = ReadonlyMap<string, ReadonlyArray<LogItem>>;

/** The steps, newest first, by the ID of the message each belongs after. */
export function placeSteps(steps: ReadonlyArray<LogItem>, loaded: LoadedMessages): Placed {
  const { messages, newest, oldest } = loaded;
  const placed = new Map<string, Array<LogItem>>();
  let index = 0;
  for (const step of steps) {
    while (index < messages.length && messages[index].at > step.at) {
      index++;
    }
    // Messages not loaded yet may lie between the step and the nearest one that is.
    if (index === 0 ? !newest : index === messages.length && !oldest) {
      continue;
    }
    const { id } = messages[Math.min(index, messages.length - 1)];
    placed.set(id, [step, ...(placed.get(id) || [])]);
  }
  return placed;
}

const sameList = <T>(a: ReadonlyArray<T>, b: ReadonlyArray<T>, same: (a: T, b: T) => boolean) =>
  a.length === b.length && a.every((each, index) => same(each, b[index]));

interface Followed {
  chatId: string;
  sortOrder: string;
  data: unknown;
  loaded: LoadedMessages | null;
  steps: ReadonlyArray<LogItem>;
  known: ReadSteps;
  /** How far back the history was asked for. */
  since: number;
  reading: 'no' | 'yes' | 'again';
  placed: Placed;
}

export function createTimeline(deps: TimelineDeps): Timeline {
  const { lists } = deps;
  const followed = new Map<string, Followed>();
  const listeners = new Set<() => void>();
  let unwatch: (() => void) | undefined;
  const keyOf = (chatId: string, sortOrder: string) => `${sortOrder} ${chatId}`;

  function place(list: Followed): void {
    const next = new Map(list.loaded ? placeSteps(list.steps, list.loaded) : []);
    let changed = next.size !== list.placed.size;
    for (const [id, steps] of next) {
      const held = list.placed.get(id);
      if (held && sameList(held, steps, (a, b) => a === b)) {
        next.set(id, held);
      } else {
        changed = true;
      }
    }
    if (changed) {
      list.placed = next;
      listeners.forEach((listener) => listener());
    }
  }

  function read(list: Followed): void {
    if (list.reading !== 'no') {
      list.reading = 'again';
      return;
    }
    list.reading = 'yes';
    const landed = (steps: ReadonlyArray<LogItem> | null) => {
      const again = list.reading === 'again';
      list.reading = 'no';
      if (steps) {
        list.steps = steps;
        place(list);
      }
      if (again) {
        read(list);
      }
    };
    deps.read(list.chatId, list.since, list.known).then(landed, (error: unknown) => {
      landed(null);
      deps.warn(`Cannot read the changes to show in a chat: ${errorMessage(error)}`);
    });
  }

  function refresh(list: Followed): void {
    const data = lists.data(list.chatId, list.sortOrder);
    if (data === list.data) {
      return;
    }
    list.data = data;
    if (data === undefined) {
      followed.delete(keyOf(list.chatId, list.sortOrder));
      return;
    }
    // A reply being written changes the data with every piece, but not which messages there are.
    const loaded = loadedMessages(data, list.sortOrder);
    const held = list.loaded;
    if (
      loaded &&
      held &&
      loaded.newest === held.newest &&
      loaded.oldest === held.oldest &&
      sameList(loaded.messages, held.messages, (a, b) => a.id === b.id)
    ) {
      return;
    }
    list.loaded = loaded;
    place(list);
    if (loaded) {
      const since = loaded.oldest ? 0 : loaded.messages[loaded.messages.length - 1].at;
      if (since < list.since) {
        list.since = since;
        read(list);
      }
    }
  }

  return {
    open(chatId, sortOrder) {
      const key = keyOf(chatId, sortOrder);
      if (followed.has(key)) {
        return;
      }
      unwatch ??= lists.onChange(() => followed.forEach(refresh));
      const list: Followed = {
        chatId,
        sortOrder,
        data: undefined,
        loaded: null,
        steps: [],
        known: { collections: '', items: new Map() },
        since: Infinity,
        reading: 'no',
        placed: new Map(),
      };
      followed.set(key, list);
      refresh(list);
    },
    after: (chatId, sortOrder, messageId) =>
      followed.get(keyOf(chatId, sortOrder))?.placed.get(messageId),
    changed(chatId) {
      followed.forEach((list) => {
        if (chatId === null || list.chatId === chatId) {
          read(list);
        }
      });
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
    stop() {
      unwatch?.();
      followed.clear();
    },
  };
}
