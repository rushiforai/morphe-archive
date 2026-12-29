// A story chat's whole stored history, on Crack's own API client: every page of
// /v3/chats/<chatId>/messages, newest first, with the fields that tell turns and reroll variants
// apart. Reading stops early at a message the caller already holds.
import type { StoredMessage } from '../learn/history.ts';
import {
  isEventMessage,
  markdownOf,
  nativeCrackRequest,
  withDirections,
} from '../../../lib/crack-chat.ts';
import type { CrackRequest, MessagePage, StoryMessage } from '../../../lib/crack-chat.ts';
import { cursorTrail, sleep } from '../../../lib/util.ts';

export interface HistoryReader {
  /**
   * The chat's messages, oldest first, back to its start or to the first message `known` answers
   * true for, which is included. `whole` says the list reaches the chat's start. Rejects when
   * Crack's API fails: a missing page is never an empty chat.
   */
  read(
    chatId: string,
    known?: (id: string) => boolean,
  ): Promise<{ messages: Array<StoredMessage>; whole: boolean }>;
}

const PAGE_SIZE = 20;

const toStored = (raw: StoryMessage, chatId: string): StoredMessage => ({
  id: raw._id,
  role: raw.role,
  content: markdownOf(raw),
  origin: raw.chatId || chatId,
  parentTurnId: raw.parentTurnId ?? '',
  status: raw.status ?? '',
  ...(raw.kind && isEventMessage(raw) ? { kind: raw.kind } : null),
});

export function createHistoryReader(
  request: CrackRequest,
  wait: (ms: number) => Promise<void> = sleep,
): HistoryReader {
  return {
    async read(chatId, known) {
      const newestFirst: Array<StoredMessage> = [];
      const follow = cursorTrail();
      let cursor: string | undefined;
      for (;;) {
        const params: Record<string, unknown> = { limit: PAGE_SIZE, sortOrder: 'desc' };
        if (cursor !== undefined) {
          params.cursor = cursor;
        }
        const page = await request<MessagePage>(
          'CrackGen',
          'get',
          `/v3/chats/${chatId}/messages`,
          params,
        );
        for (const raw of withDirections(page.messages)) {
          const message = toStored(raw, chatId);
          newestFirst.push(message);
          if (known?.(message.id)) {
            return { messages: newestFirst.reverse(), whole: false };
          }
        }
        const next = page.nextCursor;
        if (!next) {
          return { messages: newestFirst.reverse(), whole: true };
        }
        follow(next);
        cursor = next;
        await wait(20);
      }
    },
  };
}

export const crackHistory = (): HistoryReader => createHistoryReader(nativeCrackRequest());
