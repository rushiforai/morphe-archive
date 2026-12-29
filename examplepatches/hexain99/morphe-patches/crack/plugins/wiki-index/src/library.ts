// The stories' wikis on the device. A stored wiki is used only once Crack has said, since the player
// last entered a chat of the story, that they may still read it and that the story has not changed;
// one of an earlier version is kept but not used until the player reads the wiki again.
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { errorMessage } from '../../lib/util.ts';
import { readEdition, readWork, sameEdition } from './wiki.ts';
import type { Work } from './wiki.ts';

export interface WorkStore {
  read(story: string): Promise<Work | null>;
  write(work: Work): Promise<void>;
  remove(story: string): Promise<void>;
}

/** What a screen shows of a story's wiki. */
export interface Shelf {
  /** The wiki in use, which may lack pages. */
  work: Work | null;
  /** Whether a whole one is stored. */
  stored: boolean;
  /** The pages read so far, while the wiki is being read. */
  reading: { done: number; total: number } | null;
  /** What came of the last read or check. */
  note: string;
  bad: boolean;
}

export interface Library {
  shelf(story: string): Shelf;
  /** The story's wiki to use now, or null. Never rejects: the shelf says why there is none. */
  open(story: string): Promise<Work | null>;
  /** Has the next `open` ask Crack again whether the stored wiki still holds. */
  recheck(story: string): void;
  /** The player left the chat: stops the reads started there, and lets go of the wikis read there that are not stored. */
  leave(chatId: string): void;
  /** Reads the wiki from Crack in a chat and stores it, or, with `missing`, only the pages that could not be read. Never rejects. */
  load(story: string, chatId: string, missing?: boolean): Promise<void>;
  cancel(story: string): void;
  /** Takes the wiki off the device. Rejects when it could not be. */
  remove(story: string): Promise<void>;
  onChange(listener: () => void): () => void;
  stop: () => void;
}

/** All that is known of a story's wiki. */
interface Entry {
  shelf: Shelf;
  /** What `open` found, until the next `recheck`. */
  opened: Promise<Work | null> | null;
  /** Stops the read under way. */
  reader: InstanceType<typeof AbortController> | null;
  /** The chat the wiki was last read in. */
  chatId: string;
  /** Whether the wiki in use is in memory alone, which it is until the player leaves the chat. */
  unstored: boolean;
}

const EMPTY: Shelf = { work: null, stored: false, reading: null, note: '', bad: false };

export function createLibrary(deps: { request: CrackRequest; store: WorkStore }): Library {
  const { request, store } = deps;
  const entries = new Map<string, Entry>();
  const listeners = new Set<() => void>();
  function entryOf(story: string): Entry {
    let entry = entries.get(story);
    if (!entry) {
      entry = { shelf: EMPTY, opened: null, reader: null, chatId: '', unstored: false };
      entries.set(story, entry);
    }
    return entry;
  }
  function change(entry: Entry, next: Partial<Shelf>): void {
    entry.shelf = { ...entry.shelf, ...next };
    listeners.forEach((listener) => listener());
  }

  async function check(story: string): Promise<Work | null> {
    const stored = await store.read(story);
    if (!stored) {
      return null;
    }
    change(entryOf(story), { stored: true });
    if (!sameEdition(stored, await readEdition(request, story))) {
      throw new Error('저장한 뒤 작품이 바뀌었습니다. 위키를 다시 불러와 주세요.');
    }
    return stored;
  }

  function open(story: string): Promise<Work | null> {
    const entry = entryOf(story);
    if (entry.opened) {
      return entry.opened;
    }
    const opening: Promise<Work | null> = check(story).then(
      (work) => {
        if (entry.opened === opening) {
          change(entry, { work, note: work ? '저장본 열림' : '', bad: false });
        }
        return work;
      },
      (error: unknown) => {
        if (entry.opened === opening) {
          entry.opened = null;
          change(entry, { work: null, note: errorMessage(error), bad: true });
        }
        return null;
      },
    );
    entry.opened = opening;
    return opening;
  }

  function cancel(story: string): void {
    const entry = entryOf(story);
    if (entry.reader) {
      entry.reader.abort();
      entry.reader = null;
      change(entry, { reading: null, note: '중단했습니다. 저장본은 그대로입니다.', bad: false });
    }
  }

  return {
    shelf: (story) => entries.get(story)?.shelf ?? EMPTY,
    open,
    cancel,
    recheck(story) {
      const entry = entryOf(story);
      if (!entry.reader && !entry.unstored) {
        entry.opened = null;
      }
    },
    leave(chatId) {
      for (const entry of entries.values()) {
        if (entry.chatId !== chatId) {
          continue;
        }
        if (entry.reader) {
          entry.reader.abort();
          entry.reader = null;
          change(entry, { reading: null });
        }
        if (entry.unstored) {
          entry.opened = null;
          entry.unstored = false;
          change(entry, { work: null, note: '', bad: false });
        }
      }
    },
    async load(story, chatId, missing = false) {
      const entry = entryOf(story);
      if (entry.reader) {
        return;
      }
      const reader = new AbortController();
      const current = () => entry.reader === reader;
      entry.reader = reader;
      entry.chatId = chatId;
      change(entry, { reading: { done: 0, total: 1 }, note: '', bad: false });
      try {
        const work = await readWork(request, story, {
          before: missing ? entry.shelf.work : null,
          signal: reader.signal,
          progress: (done, total) => {
            if (current()) {
              change(entry, { reading: { done, total } });
            }
          },
        });
        if (!current()) {
          return;
        }
        let note = '이 기기에 저장했습니다.';
        let { stored } = entry.shelf;
        let bad = false;
        if (work.errors.length) {
          note = `문서 ${work.errors.length}개를 읽지 못해 저장하지 않았습니다. 채팅을 나갈 때까지는 읽은 문서만 사용합니다.`;
          bad = true;
        } else {
          try {
            await store.write(work);
            stored = true;
          } catch {
            note = '저장하지 못했습니다. 채팅을 나갈 때까지만 사용합니다.';
            bad = true;
          }
        }
        if (current()) {
          entry.opened = Promise.resolve(work);
          entry.unstored = bad;
          change(entry, { work, stored, note, bad });
        }
      } catch (error) {
        if (current()) {
          change(entry, { note: errorMessage(error), bad: true });
        }
      } finally {
        if (current()) {
          entry.reader = null;
          change(entry, { reading: null });
        }
      }
    },
    async remove(story) {
      cancel(story);
      await store.remove(story);
      const entry = entryOf(story);
      entry.opened = null;
      entry.unstored = false;
      change(entry, { ...EMPTY, note: '저장본을 지웠습니다.' });
    },
    onChange(listener) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
    stop: () => entries.forEach(({ reader }) => reader?.abort()),
  };
}
