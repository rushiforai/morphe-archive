// Which images a room's chat has shown: the addresses in its stored messages, read with Crack's own
// API client from every page of the chat's messages, newest first, as the lore injector reads them:
// GET /v3/chats/<chatId>/messages for a story chat and /character-chats/<chatId>/messages for a
// character chat. The first read of a room goes back to the chat's start; a later one stops at the
// newest message the read before it saw, which it reads again, since that reply may have been
// still arriving then.
import type { ScreenChat } from '../../lib/chat-screen.ts';
import { cursorTrail, isRecord } from '../../lib/util.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { urlsIn } from './comments.ts';

/** Whether the chat has shown the image at an address. */
export type Shown = (url: string) => boolean;

export interface Seen {
  /** Rejects when Crack's API fails or answers a page this cannot read: a missing page is never an image unseen. */
  read(chat: ScreenChat): Promise<Shown>;
}

const PAGE_SIZE = 20;
const BASES: Record<ScreenChat['kind'], (chatId: string) => string> = {
  episode: (chatId) => `/v3/chats/${chatId}`,
  character: (chatId) => `/character-chats/${chatId}`,
};

/** An address the same whether a message wrote it percent-encoded or not. */
function keyOf(url: string): string {
  try {
    return decodeURI(url);
  } catch {
    return url;
  }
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

export function createSeen(request: CrackRequest): Seen {
  const rooms = new Map<string, { urls: Set<string>; newest: string }>();
  const reading = new Map<string, Promise<Set<string>>>();

  async function readRoom(chat: ScreenChat): Promise<Set<string>> {
    const before = rooms.get(chat.chatId);
    const urls = new Set(before?.urls);
    let newest = '';
    const follow = cursorTrail();
    let cursor: unknown;
    pages: for (;;) {
      const params: Record<string, unknown> = { limit: PAGE_SIZE, sortOrder: 'desc' };
      if (cursor !== undefined) {
        params.cursor = cursor;
      }
      const page = pageOf(
        await request('CrackGen', 'get', `${BASES[chat.kind](chat.chatId)}/messages`, params),
      );
      if (!page) {
        throw new Error('크랙이 메시지 목록을 알 수 없는 형식으로 보냈습니다.');
      }
      for (const raw of page.messages) {
        if (!isRecord(raw)) {
          continue;
        }
        const id =
          typeof raw._id === 'string' || typeof raw._id === 'number' ? String(raw._id) : '';
        newest ||= id;
        if (typeof raw.content === 'string') {
          for (const url of urlsIn(raw.content)) {
            urls.add(keyOf(url));
          }
        }
        if (before && id === before.newest) {
          break pages;
        }
      }
      if (!page.nextCursor) {
        break;
      }
      follow(page.nextCursor);
      cursor = page.nextCursor;
    }
    rooms.set(chat.chatId, { urls, newest: newest || before?.newest || '' });
    return urls;
  }

  return {
    async read(chat) {
      let room = reading.get(chat.chatId);
      if (!room) {
        room = readRoom(chat).finally(() => reading.delete(chat.chatId));
        reading.set(chat.chatId, room);
      }
      const urls = await room;
      return (url) => urls.has(keyOf(url));
    },
  };
}
