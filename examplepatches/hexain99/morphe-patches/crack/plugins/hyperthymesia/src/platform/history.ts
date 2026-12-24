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
import type { CrackRequest } from '../../../lib/crack-chat.ts';
import { cursorTrail, isRecord, sleep } from '../../../lib/util.ts';

export interface HistoryReader {
  /**
   * The chat's messages, oldest first, back to its start or to the first message `known` answers
   * true for, which is included. `whole` says the list reaches the chat's start. Rejects when
   * Crack's API fails or a page is not what it should be: a missing page is never an empty chat.
   */
  read(
    chatId: string,
    known?: (id: string) => boolean,
  ): Promise<{ messages: Array<StoredMessage>; whole: boolean }>;
}

const PAGE_SIZE = 20;
const text = (value: unknown): string =>
  typeof value === 'string' ? value : typeof value === 'number' ? String(value) : '';

function toStored(raw: unknown, chatId: string): StoredMessage | null {
  if (!isRecord(raw)) {
    return null;
  }
  const id = text(raw._id);
  const kind = text(raw.kind);
  const event = isEventMessage({ kind });
  if (!id || (typeof raw.content !== 'string' && !event)) {
    return null;
  }
  return {
    id,
    role: text(raw.role),
    content: markdownOf(raw),
    origin: text(raw.chatId) || chatId,
    turnId: text(raw.turnId),
    parentTurnId: text(raw.parentTurnId),
    reroll: raw.reroll === true,
    status: text(raw.status),
    ...(event ? { kind } : null),
  };
}

function pageOf(body: unknown): { messages: Array<unknown>; nextCursor: unknown } | null {
  let value = body;
  for (let depth = 0; depth < 3 && isRecord(value); depth++) {
    if (Array.isArray(value.messages)) {
      return { messages: value.messages, nextCursor: value.nextCursor };
    }
    value = value.data;
  }
  return null;
}

export function createHistoryReader(
  request: CrackRequest,
  wait: (ms: number) => Promise<void> = sleep,
): HistoryReader {
  return {
    async read(chatId, known) {
      const newestFirst: Array<StoredMessage> = [];
      const follow = cursorTrail();
      let cursor: unknown;
      for (;;) {
        const params: Record<string, unknown> = { limit: PAGE_SIZE, sortOrder: 'desc' };
        if (cursor !== undefined) {
          params.cursor = cursor;
        }
        const page = pageOf(
          await request('CrackGen', 'get', `/v3/chats/${chatId}/messages`, params),
        );
        if (!page) {
          throw new Error('Crack answered a page of messages in a shape this plugin does not read');
        }
        for (const raw of withDirections(page.messages)) {
          const message = toStored(raw, chatId);
          if (!message) {
            throw new Error('Crack listed a message this plugin cannot read');
          }
          newestFirst.push(message);
          if (known?.(message.id)) {
            return { messages: newestFirst.reverse(), whole: false };
          }
        }
        const next = text(page.nextCursor);
        if (!next) {
          return { messages: newestFirst.reverse(), whole: true };
        }
        follow(next);
        cursor = page.nextCursor;
        await wait(20);
      }
    },
  };
}

export const crackHistory = (): HistoryReader => createHistoryReader(nativeCrackRequest());
