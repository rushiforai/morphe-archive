// Which images a room has shown: the addresses in its chat's stored messages, read with Crack's own
// API client from every page of the chat's messages, newest first, as the lore injector reads them:
// GET /v3/chats/<chatId>/messages for a story chat and /character-chats/<chatId>/messages for a
// character chat. The first read of a room goes back to the chat's start. A later one stops with the
// page that reaches the messages the read before it saw, whose newest it reads again, since that
// reply may have been still arriving then.
//
// A story chat's Plot direction message (kind "eventDirection") draws the images, webtoon pieces, and
// video of its content, or of its event.direction.markdown when it has no content
// (module 8113), so that is where its addresses are read from. The API gives it inside the reply it
// follows.
//
// Messages also change after they were read: the player edits or deletes one, or a plugin edits a
// reply. All of these go through Crack's API client on this device, as a PATCH or a DELETE of
// .../messages/<messageId> (modules 7021, 7022, 8086, and 8153), which `watchChanges`
// reports, and the next read goes back past the changed message. A change made on another device is
// noticed only on the pages a read gets anyway, until the app starts again.
//
// A story opened from its own page has shown what any of its chats has. GET /v3/chats lists the
// account's story chats, those in folders too, 40 to a page at most, and takes no story to filter
// by, so every page is read, once per visit from the page.
import type { ScreenChat } from '../../lib/chat-screen.ts';
import { cursorTrail, errorMessage, isRecord } from '../../lib/util.ts';
import { markdownOf, withDirections } from '../../lib/crack-chat.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { urlsIn } from './comments.ts';
import type { GalleryRoom, StoryRoom } from './store.ts';

/** Whether the room has shown the image at an address. */
export type Shown = (url: string) => boolean;

export interface Seen {
  /** Rejects when Crack's API fails or answers a page this cannot read: a missing page is never an image unseen. */
  read(room: GalleryRoom): Promise<Shown>;
  /** A stored message was edited or deleted, or may have been: the chat's next read reads it again. */
  changed(chatId: string, messageId: string): void;
}

/** A stored message, with the images it shows. */
interface Message {
  id: string;
  urls: Array<string>;
}

const MESSAGES = { name: 'messages', limit: 20 };
const CHATS = { name: 'chats', limit: 40 };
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

/** A page of a list Crack answers under `name`, however deep in {result, data}. */
function pageOf(body: unknown, name: string): { rows: Array<unknown>; nextCursor: unknown } | null {
  let value = body;
  for (let depth = 0; depth < 3 && isRecord(value); depth++) {
    const rows = value[name];
    if (Array.isArray(rows)) {
      return { rows, nextCursor: value.nextCursor };
    }
    value = value.data;
  }
  return null;
}

const idOf = (row: Record<string, unknown>) =>
  typeof row._id === 'string' || typeof row._id === 'number' ? String(row._id) : '';

const toMessage = (row: Record<string, unknown>): Message => ({
  id: idOf(row),
  urls: urlsIn(markdownOf(row)).map(keyOf),
});

const MESSAGE_PATH = /^\/(?:v3\/chats|character-chats)\/([^/]+)\/messages\/([^/]+)$/;

/** Crack's API client, as far as it changes messages. */
type MessageClient = Record<'patch' | 'delete', (path: string) => PromiseLike<unknown>>;

/**
 * Calls back with every message Crack's API client edited or deleted, once the request has settled:
 * one that failed, such as by timing out, may still have changed the message. Returns the undo.
 */
export function watchChanges(
  changed: Seen['changed'],
  warn: (message: string) => void,
): () => void {
  const undo: Array<() => void> = [];
  undo.push(
    palace.modules.getModules(
      palace.modules.withProps<{ ApiInstance: { CrackGen: MessageClient } }>('ApiInstance'),
      ({ ApiInstance: { CrackGen } }) => {
        for (const method of ['patch', 'delete'] as const) {
          try {
            undo.push(
              palace.patcher.after(CrackGen, method, (result, [path]) => {
                const [, chatId, messageId] = MESSAGE_PATH.exec(path) ?? [];
                if (chatId && messageId) {
                  const settled = () => changed(chatId, messageId);
                  result.then(settled, settled);
                }
              }),
            );
          } catch (error) {
            warn(`Cannot watch for changed messages: ${errorMessage(error)}`);
          }
        }
      },
      { max: 1 },
    ),
  );
  return () => undo.forEach((each) => each());
}

export function createSeen(request: CrackRequest): Seen {
  /** The messages of each chat read, newest first. */
  const chats = new Map<string, Array<Message>>();
  /** The messages of those chats that changed since. */
  const changes = new Map<string, Set<string>>();
  const reading = new Map<string, Promise<Set<string>>>();
  const storyChats = new WeakMap<StoryRoom, Promise<Array<ScreenChat>>>();

  /** Visits a list page by page, saying whether more pages follow, until `visit` returns true. */
  async function eachPage(
    path: string,
    list: { name: string; limit: number },
    params: Record<string, unknown>,
    visit: (rows: Array<Record<string, unknown>>, more: boolean) => boolean,
  ): Promise<void> {
    const follow = cursorTrail();
    let cursor: unknown;
    for (;;) {
      const page = pageOf(
        await request('CrackGen', 'get', path, {
          ...params,
          limit: list.limit,
          ...(cursor === undefined ? null : { cursor }),
        }),
        list.name,
      );
      if (!page) {
        throw new Error('크랙이 채팅 기록을 알 수 없는 형식으로 보냈습니다.');
      }
      if (visit(page.rows.filter(isRecord), Boolean(page.nextCursor)) || !page.nextCursor) {
        return;
      }
      follow(page.nextCursor);
      cursor = page.nextCursor;
    }
  }

  /** The chat's messages now, newest first: the pages read, then those of `known` older than them. */
  async function readMessages(
    chat: ScreenChat,
    known: Array<Message>,
    changed: Set<string>,
  ): Promise<Array<Message>> {
    const read: Array<Message> = [];
    let older: Array<Message> = [];
    await eachPage(
      `${BASES[chat.kind](chat.chatId)}/messages`,
      MESSAGES,
      { sortOrder: 'desc' },
      (rows, more) => {
        read.push(...withDirections(rows).filter(isRecord).map(toMessage));
        const last = read[read.length - 1]?.id;
        const at = last ? known.findIndex(({ id }) => id === last) : -1;
        older = more && at >= 0 ? known.slice(at + 1) : [];
        return at >= 0 && !older.some(({ id }) => changed.has(id));
      },
    );
    return [...read, ...older];
  }

  async function readChat(chat: ScreenChat): Promise<Set<string>> {
    const { chatId } = chat;
    let messages = chats.get(chatId) ?? [];
    // A message can change while its chat is read, after its page was.
    do {
      const changed = changes.get(chatId) ?? new Set();
      changes.delete(chatId);
      try {
        messages = await readMessages(chat, messages, changed);
      } catch (error) {
        changed.forEach((id) => noteChange(chatId, id));
        throw error;
      }
      chats.set(chatId, messages);
    } while (changes.has(chatId));
    return new Set(messages.flatMap(({ urls }) => urls));
  }

  function noteChange(chatId: string, messageId: string): void {
    const changed = changes.get(chatId) ?? new Set();
    changes.set(chatId, changed.add(messageId));
  }

  function urlsOf(chat: ScreenChat): Promise<Set<string>> {
    let urls = reading.get(chat.chatId);
    if (!urls) {
      urls = readChat(chat).finally(() => reading.delete(chat.chatId));
      reading.set(chat.chatId, urls);
    }
    return urls;
  }

  async function listChats(storyId: string): Promise<Array<ScreenChat>> {
    const found: Array<ScreenChat> = [];
    await eachPage('/v3/chats', CHATS, {}, (rows) => {
      for (const chat of rows) {
        if (isRecord(chat.story) && chat.story._id === storyId) {
          found.push({ kind: 'episode', chatId: idOf(chat), storyId });
        }
      }
      return false;
    });
    return found;
  }

  function chatsOf(story: StoryRoom): Promise<Array<ScreenChat>> {
    let list = storyChats.get(story);
    if (!list) {
      list = listChats(story.storyId);
      storyChats.set(story, list);
      list.catch(() => storyChats.delete(story));
    }
    return list;
  }

  return {
    async read(room) {
      const from = 'played' in room ? await chatsOf(room) : [room];
      const shown = await Promise.all(from.map(urlsOf));
      return (url) => shown.some((urls) => urls.has(keyOf(url)));
    },

    changed(chatId, messageId) {
      if (chats.has(chatId) || reading.has(chatId)) {
        noteChange(chatId, messageId);
      }
    },
  };
}
