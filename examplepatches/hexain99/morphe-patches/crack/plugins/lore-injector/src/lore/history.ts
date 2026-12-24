// The chat logs the injector reads, kept ready so a send does not wait for them. A chat's log is
// read in the background when the chat opens, when a reply finishes, and when a story event is
// entered, and a send uses that read once: only when its newest message is the one Crack says the
// send follows, since an edit, a reroll, or a deletion in Crack's own UI is not seen here. Otherwise
// the send reads the log itself.
import type { CrackChat, RawChatMessage } from '../../../lib/crack-chat.ts';

export interface ChatHistory {
  /**
   * The chat's newest messages, oldest first, and whether they came from the background read.
   * `lastId` is the ID of the newest message Crack knows, when it says. Rejects when the log cannot be read.
   */
  read(
    chatId: string,
    lastId?: string,
  ): Promise<{ messages: Array<RawChatMessage>; cached: boolean }>;
  /** Reads the chat's log in the background for the next send. */
  refresh(chatId: string): void;
  /** The messages the next send gets from the background read, once it ends; null when the send will read the log itself. */
  peek(chatId: string): Promise<Array<RawChatMessage> | null>;
  /** The chat API, with edits made through it applied to the logs kept here. */
  chat: CrackChat;
}

interface Kept {
  messages: Array<RawChatMessage>;
  /** How many messages were asked for: fewer came back only when the chat has no more. */
  count: number;
  /** A send used it already. */
  used: boolean;
}

/** Chats whose logs are kept, the most recently read last. */
const MAX_CHATS = 3;

/** `count` says how many of the newest messages a send needs. */
export function createChatHistory(chat: CrackChat, count: () => number): ChatHistory {
  const kept = new Map<string, Promise<Kept | null>>();

  function refresh(chatId: string): void {
    const wanted = count();
    kept.delete(chatId);
    kept.set(
      chatId,
      chat.fetchLogs(chatId, wanted).then(
        (messages): Kept => ({ messages, count: wanted, used: false }),
        // The send reads the log itself, and reports the failure then.
        () => null,
      ),
    );
    for (const oldest of kept.keys()) {
      if (kept.size <= MAX_CHATS) {
        break;
      }
      kept.delete(oldest);
    }
  }

  /** The kept log, once its read ends, when a send may still use it. */
  async function usable(chatId: string): Promise<Kept | null> {
    // A read still on its way is awaited: it started earlier than one started now would.
    const log = await kept.get(chatId);
    const enough = log && (log.count >= count() || log.messages.length < log.count);
    return log && enough && !log.used ? log : null;
  }

  async function read(
    chatId: string,
    lastId?: string,
  ): Promise<{ messages: Array<RawChatMessage>; cached: boolean }> {
    const wanted = count();
    const log = await usable(chatId);
    // Without lastId, the log is trusted only as far as the last reply: it is read again after each.
    if (log && (lastId === undefined || log.messages[log.messages.length - 1]?.id === lastId)) {
      log.used = true;
      return { messages: log.messages.slice(-wanted), cached: true };
    }
    return { messages: await chat.fetchLogs(chatId, wanted), cached: false };
  }

  return {
    read,
    refresh,
    async peek(chatId) {
      const log = await usable(chatId);
      return log && log.messages.slice(-count());
    },
    chat: {
      ...chat,
      async patchMessage(chatId, messageId, text) {
        const result = await chat.patchMessage(chatId, messageId, text);
        if (result.ok) {
          void kept.get(chatId)?.then((log) => {
            const message = log?.messages.find((item) => item.id === messageId);
            if (message) {
              message.content = text;
            }
          });
        }
        return result;
      },
    },
  };
}
