// What is kept in memory of each chat that uses this plugin, for its composer to read without
// waiting: the room's prepared view, the chat's newest messages, and Crack's own memory of the chat.
// All of it is read in the background, when the chat's composer shows, when a reply has finished,
// and when a rule or a pin changed, and never while a message is typed or sent. What was read for a
// room that has switched plugins since is thrown away.
import type { ChatContext, Turn } from '../compose/recall.ts';
import type { RoomView } from '../store/view.ts';
import type { ChatMemories } from '../../../lib/crack-chat.ts';
import { errorMessage } from '../../../lib/util.ts';

/** Crack's chat, as far as this plugin reads it. `recent` and `memory` reject when Crack's API fails. */
export interface ChatReader {
  /** The chat's newest messages, oldest first. */
  recent(chatId: string, count: number): Promise<Array<Turn>>;
  memory(chatId: string): Promise<ChatMemories>;
  /** The name of the character the player plays in the chat, or null when there is none or it cannot be read. */
  personaName(chatId: string): Promise<string | null>;
}

export interface Sessions {
  view: (chatId: string) => RoomView | undefined;
  context: (chatId: string) => ChatContext;
  /** The chat's composer shows: reads what is not in memory yet. */
  open(chatId: string): void;
  /** A message went out, so the messages read are no longer the newest. */
  sent(chatId: string): void;
  /** A reply has finished. `summarized` says that Crack rewrote its memory of the chat with it. */
  replied(chatId: string, summarized: boolean): void;
  /** The player edited or deleted a stored message, or entered a story event: the messages read are no longer the chat's, and are read again. */
  rewritten(chatId: string): void;
  /** A rule or a pin changed: every view is prepared again. */
  changed(): void;
  /** Forgets the chat. */
  close(chatId: string): void;
  /** Calls back with the chat of which something new is in memory. Returns the undo. */
  onChange(listener: (chatId: string) => void): () => void;
}

export interface SessionDeps {
  /** Whether the chat uses this plugin. */
  uses(chatId: string): boolean;
  prepare(chatId: string): Promise<RoomView>;
  /** Without a reader nothing of the chat is read, and nothing counts as already said. */
  reader?: ChatReader;
  warn(message: string): void;
}

/** How many of the newest messages are kept: enough to hold the last exchange. */
const RECENT = 6;

type Part = 'view' | 'recent' | 'memory';

interface Session {
  view?: RoomView;
  recent: ReadonlyArray<Turn> | null;
  memory: ChatMemories | null;
  /** Read along with `memory`. */
  persona: string | null;
  /**
   * What is being read now, so it is not read twice at once: `outdated` when the part changed since
   * the read started, so what it reads is dropped, and `again` when it should also be read again then.
   */
  reading: Map<Part, 'current' | 'outdated' | 'again'>;
}

export function createSessions(deps: SessionDeps): Sessions {
  const sessions = new Map<string, Session>();
  const listeners = new Set<(chatId: string) => void>();

  /**
   * Reads one part for the chat and keeps it when the chat still uses this plugin and is still open.
   * What is held of a part that is not read again, because its read failed or its chat switched
   * plugins, is out of date and is dropped.
   */
  function read<T>(
    chatId: string,
    part: Part,
    load: () => Promise<T>,
    keep: (session: Session, value: T | null) => void,
  ): void {
    const session = sessions.get(chatId);
    if (!session) {
      return;
    }
    if (session.reading.has(part)) {
      session.reading.set(part, 'again');
      return;
    }
    const ours = () => deps.uses(chatId);
    session.reading.set(part, 'current');
    const landed = (result: { value: T } | null) => {
      const state = session.reading.get(part);
      session.reading.delete(part);
      if (sessions.get(chatId) !== session) {
        return;
      }
      if (!ours()) {
        return keep(session, null);
      }
      if (state === 'again') {
        return read(chatId, part, load, keep);
      }
      if (state === 'current' && result) {
        keep(session, result.value);
      } else if (session[part]) {
        keep(session, null);
      } else {
        return;
      }
      listeners.forEach((listener) => listener(chatId));
    };
    load().then(
      (value) => landed({ value }),
      (error: unknown) => {
        landed(null);
        deps.warn(`Cannot read the ${part} of a chat: ${errorMessage(error)}`);
      },
    );
  }

  const readView = (chatId: string) =>
    read(
      chatId,
      'view',
      () => deps.prepare(chatId),
      (session, view) => void (session.view = view ?? undefined),
    );
  function readRecent(chatId: string): void {
    const { reader } = deps;
    if (reader) {
      read(
        chatId,
        'recent',
        () => reader.recent(chatId, RECENT),
        (session, recent) => void (session.recent = recent),
      );
    }
  }
  function readMemory(chatId: string): void {
    const { reader } = deps;
    if (reader) {
      read(
        chatId,
        'memory',
        () => Promise.all([reader.memory(chatId), reader.personaName(chatId)]),
        (session, read) => {
          session.memory = read?.[0] ?? null;
          session.persona = read?.[1] ?? null;
        },
      );
    }
  }

  return {
    view: (chatId) => sessions.get(chatId)?.view,
    context(chatId) {
      const session = sessions.get(chatId);
      return {
        recent: session?.recent ?? null,
        memory: session?.memory ?? null,
        persona: session?.persona ?? null,
      };
    },
    open(chatId) {
      const session: Session = sessions.get(chatId) ?? {
        recent: null,
        memory: null,
        persona: null,
        reading: new Map(),
      };
      sessions.set(chatId, session);
      const missing = (part: Part) => !session[part] && session.reading.get(part) !== 'current';
      if (missing('view')) {
        readView(chatId);
      }
      if (missing('recent')) {
        readRecent(chatId);
      }
      if (missing('memory')) {
        readMemory(chatId);
      }
    },
    sent(chatId) {
      const session = sessions.get(chatId);
      if (!session) {
        return;
      }
      session.recent = null;
      if (session.reading.get('recent') === 'current') {
        session.reading.set('recent', 'outdated');
      }
    },
    replied(chatId, summarized) {
      const session = sessions.get(chatId);
      if (!session) {
        return;
      }
      session.recent = null;
      readRecent(chatId);
      if (summarized) {
        session.memory = null;
        readMemory(chatId);
      }
    },
    rewritten(chatId) {
      const session = sessions.get(chatId);
      if (!session) {
        return;
      }
      session.recent = null;
      readRecent(chatId);
    },
    changed() {
      sessions.forEach((_, chatId) => readView(chatId));
    },
    close(chatId) {
      sessions.delete(chatId);
    },
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
