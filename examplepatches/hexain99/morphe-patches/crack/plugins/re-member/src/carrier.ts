// What goes with the player's messages, given to the chat plugin: the memories the player picked,
// which stay in the message as if typed there, or else those recalled for it, which the chat's last
// reply holds until the answer starts, next to the wiki when that plugin adds it. Recalling reads a copy of the chat's long-term memories and its
// newest messages, which is read as the chat is entered and after each reply, and looked over once
// more as a message leaves.
import type { Block, Chip, Contributor, Draft, Fit, Room } from '../../chat/src/api.ts';
import type { CrackChat, CrackRequest } from '../../lib/crack-chat.ts';
import { errorMessage } from '../../lib/util.ts';
import { PickIcon } from './icon.ts';
import { memoriesOf, memoryPage } from './memory.ts';
import { hasOwnNote, writeMemories, writeMemory } from './notes.ts';
import type { Memory } from './notes.ts';
import { indexOf, rank, recall } from './recall.ts';
import type { Hit, MemoryIndex } from './recall.ts';
import { ownOf, PLUGIN, problemOf, ruleOf } from './settings.ts';
import type { Settings } from './settings.ts';

/** How long a message waits for the look at the newest memories. The copy goes with it after that. */
const WAIT_MS = 5000;
/** How long a copy counts as whole while its newest page stays the same. */
const FRESH_MS = 300_000;

const STUCK =
  '장기 기억을 답변에서 지우지 못했습니다 — 직전 답변에 남아 있습니다. 답변을 수정해 지울 수 있습니다.';
const UNADDED = '장기 기억 없이 보냈습니다 — 직전 답변에 넣지 못했습니다.';

/** A chat's long-term memories as far as they are read. */
export interface Shelf {
  index: MemoryIndex | null;
  loading: boolean;
  problem: string | null;
  /** The IDs of the memories the player picked for the next message. */
  picked: ReadonlySet<string>;
}

interface Session extends Shelf {
  /** The newest page the index was read from, and when. */
  head: string;
  at: number;
  /** The chat's messages before the next, newest first. */
  history: ReadonlyArray<string>;
  read?: Promise<void>;
}

export interface CarrierDeps {
  request: CrackRequest;
  chat: Pick<CrackChat, 'fetchLogs'>;
  settings: () => Settings;
  onSettings: (listener: () => void) => () => void;
  openSettings: (room: Room) => void;
  notify: (message: string) => void;
  warn: (message: string) => void;
}

const EMPTY: Shelf = { index: null, loading: false, problem: null, picked: new Set() };

export type Carrier = ReturnType<typeof createCarrier>;

export function createCarrier(deps: CarrierDeps) {
  const sessions = new Map<string, Session>();
  const listeners = new Set<(room: Room | null) => void>();
  const roomOf = (chatId: string): Room => ({ chatId, kind: 'episode' });

  function sessionOf(chatId: string): Session {
    const session = sessions.get(chatId) ?? { ...EMPTY, head: '', at: 0, history: [] };
    sessions.set(chatId, session);
    return session;
  }
  function update(chatId: string, change: Partial<Session>) {
    sessions.set(chatId, { ...sessionOf(chatId), ...change });
    listeners.forEach((listener) => listener(roomOf(chatId)));
  }

  /** Reads the memories again unless the newest page says that nothing changed. */
  async function readMemories(chatId: string): Promise<void> {
    const first = await memoryPage(deps.request, chatId, 'longTerm');
    const head = JSON.stringify(first);
    const { index, head: known, at } = sessionOf(chatId);
    if (index && known === head && Date.now() - at < FRESH_MS) {
      return;
    }
    const { items } = await memoriesOf(deps.request, chatId, 'longTerm', first);
    const memories = items.filter(({ title, summary }) => title || summary);
    const ids = new Set(memories.map(({ id }) => id));
    update(chatId, {
      index: indexOf(memories),
      head,
      at: Date.now(),
      picked: new Set([...sessionOf(chatId).picked].filter((id) => ids.has(id))),
    });
  }

  /** Brings the chat's copy up to date, one read at a time. Never rejects. */
  function refresh(chatId: string): Promise<void> {
    const session = sessionOf(chatId);
    if (session.read) {
      return session.read;
    }
    const read = readMemories(chatId)
      .then(
        () => null,
        (error: unknown) => {
          deps.warn(`Cannot read the memories of chat ${chatId}: ${errorMessage(error)}`);
          return errorMessage(error);
        },
      )
      .then((problem) => update(chatId, { loading: false, problem, read: undefined }));
    update(chatId, { loading: true, read });
    return read;
  }

  async function readHistory(chatId: string): Promise<void> {
    const { recent } = ownOf(deps.settings(), chatId);
    try {
      const logs = recent ? await deps.chat.fetchLogs(chatId, recent) : [];
      update(chatId, { history: logs.reverse().map(({ content }) => content) });
    } catch (error) {
      deps.warn(`Cannot read the messages of chat ${chatId}: ${errorMessage(error)}`);
    }
  }

  const pickedOf = (chatId: string): Array<Memory> => {
    const { index, picked } = sessionOf(chatId);
    return (index?.memories ?? []).filter(({ id }) => picked.has(id)).reverse();
  };

  const chipOf = (memory: Memory, own: Pick<Chip, 'origin' | 'reason'>): Chip => {
    const title = memory.title || '제목 없음';
    return {
      id: memory.id,
      title,
      ...(own.origin === 'manual'
        ? { label: title, Icon: PickIcon }
        : { label: `자동 · ${title}` }),
      text: writeMemory(memory, deps.settings()),
      ...own,
    };
  };
  const recalledChip = ({ memory, direct, words }: Hit): Chip =>
    chipOf(memory, {
      origin: 'auto',
      reason: `${direct ? '현재 입력' : '최근 대화'}에 나온 말: ${words.slice(0, 4).join(' · ')}`,
    });

  /** What is recalled for a draft from the copy at hand, in the most space it may take. */
  function recalled({ room, original }: Draft): Fit {
    const settings = deps.settings();
    const chosen = ownOf(settings, room.chatId);
    const { index, history } = sessionOf(room.chatId);
    const hits = index
      ? rank(index, original, history.slice(0, chosen.recent), settings.prefix)
      : [];
    return (maxLength): Block | null => {
      const found = recall(
        hits,
        { ...settings, rule: ruleOf(chosen), limit: chosen.limit },
        Math.min(maxLength, chosen.budget),
      );
      return found && { text: found.text, chips: found.hits.map(recalledChip) };
    };
  }

  const contributor: Contributor = {
    name: PLUGIN.name,
    position: ({ chatId }) => (pickedOf(chatId).length ? 'after' : 'reply'),
    supports: (room) => room.kind === 'episode',
    // Nothing is added before the player picks memories or turns recalling on.
    defaultOn: () => true,
    openSettings: deps.openSettings,
    onChange(invalidate) {
      listeners.add(invalidate);
      const stop = deps.onSettings(() => invalidate(null));
      return () => {
        listeners.delete(invalidate);
        stop();
      };
    },
    remove(room, id) {
      const picked = new Set(sessionOf(room.chatId).picked);
      picked.delete(id);
      update(room.chatId, { picked });
    },
    edited: ({ what }) => deps.notify(what === 'stuck' ? STUCK : UNADDED),
    snapshot(draft) {
      const { room, original, kind } = draft;
      if (kind === 'edit' || kind === 'reroll') {
        return null;
      }
      const { chatId } = room;
      const picked = pickedOf(chatId);
      if (picked.length) {
        const chips = picked.map((memory) =>
          chipOf(memory, { origin: 'manual', reason: '직접 고른 장기 기억' }),
        );
        return {
          chips,
          current: () =>
            pickedOf(chatId)
              .map(({ id }) => id)
              .join() === picked.map(({ id }) => id).join(),
          cleanup: 'keep',
          minimum: {
            text: writeMemories(picked, deps.settings()),
            chips,
            stored: () => update(chatId, { picked: new Set() }),
          },
        };
      }
      const settings = deps.settings();
      const chosen = ownOf(settings, chatId);
      if (
        !chosen.armed ||
        !original.trim() ||
        hasOwnNote(original, settings.prefix) ||
        problemOf(chosen, settings)
      ) {
        return null;
      }
      const fit = recalled(draft);
      return {
        chips: fit(chosen.budget)?.chips ?? [],
        current: () => ownOf(deps.settings(), chatId).armed,
        cleanup: 'firstChunk',
        fit,
        ...(kind === 'send'
          ? { prepare: () => refresh(chatId).then(() => recalled(draft)), wait: WAIT_MS }
          : null),
      };
    },
  };

  /** Reads what recalling needs, when the chat recalls. */
  function follow(chatId: string) {
    if (ownOf(deps.settings(), chatId).armed) {
      void refresh(chatId);
      void readHistory(chatId);
    }
  }

  return {
    contributor,
    follow,
    refresh,
    shelf: (chatId: string): Shelf => sessions.get(chatId) ?? EMPTY,
    pickedOf,
    pick: (chatId: string, picked: ReadonlySet<string>) => update(chatId, { picked }),
    onChange(listener: () => void) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
  };
}
