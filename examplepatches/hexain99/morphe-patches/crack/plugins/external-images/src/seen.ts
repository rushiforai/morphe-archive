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
import { cursorTrail } from '../../lib/util.ts';
import { BASES, markdownOf, withDirections } from '../../lib/crack-chat.ts';
import type { CrackRequest, CrackRoom, MessagePage, StoryMessage } from '../../lib/crack-chat.ts';
import { urlsIn } from './comments.ts';
import type { GalleryRoom, StoryRoom } from './store.ts';

/** Whether the room has shown the image at an address. */
export type Shown = (url: string) => boolean;

export interface Seen {
  /** Rejects when Crack's API fails: a missing page is never an image unseen. */
  read(room: GalleryRoom): Promise<Shown>;
  /** A stored message was edited or deleted, or may have been: the chat's next read reads it again. */
  changed(chatId: string, messageId: string): void;
}

/** A stored message, with the images it shows. */
interface Message {
  id: string;
  urls: Array<string>;
}

const MESSAGES_LIMIT = 20;
const CHATS_LIMIT = 40;

/** An address the same whether a message wrote it percent-encoded or not. */
export function keyOf(url: string): string {
  try {
    return decodeURI(url);
  } catch {
    return url;
  }
}

const toMessage = (row: StoryMessage): Message => ({
  id: row._id,
  urls: urlsIn(markdownOf(row)).map(keyOf),
});

const MESSAGE_PATH = /^\/(?:v3\/chats|character-chats)\/([^/]+)\/messages\/([^/]+)$/;

/** Crack's API client, as far as it changes messages. */
type MessageClient = Record<'patch' | 'delete', (path: string) => PromiseLike<unknown>>;

/**
 * Calls back with every message Crack's API client edited or deleted, once the request has settled:
 * one that failed, such as by timing out, may still have changed the message. Returns the undo.
 */
export function watchChanges(changed: Seen['changed']): () => void {
  const undo: Array<() => void> = [];
  undo.push(
    palace.modules.getModules(
      palace.modules.withProps<{ ApiInstance: { CrackGen: MessageClient } }>('ApiInstance'),
      ({ ApiInstance: { CrackGen } }) => {
        for (const method of ['patch', 'delete'] as const) {
          undo.push(
            palace.patcher.after(CrackGen, method, (result, [path]) => {
              const [, chatId, messageId] = MESSAGE_PATH.exec(path) ?? [];
              if (chatId && messageId) {
                const settled = () => changed(chatId, messageId);
                result.then(settled, settled);
              }
            }),
          );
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
  async function eachPage<Page extends { nextCursor?: string | null }>(
    path: string,
    params: Record<string, unknown>,
    visit: (page: Page) => boolean,
  ): Promise<void> {
    const follow = cursorTrail();
    let cursor: string | undefined;
    for (;;) {
      const page = await request<Page>('CrackGen', 'get', path, {
        ...params,
        ...(cursor === undefined ? null : { cursor }),
      });
      if (visit(page) || !page.nextCursor) {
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
    await eachPage<MessagePage>(
      `${BASES[chat.kind](chat.chatId)}/messages`,
      { limit: MESSAGES_LIMIT, sortOrder: 'desc' },
      ({ messages, nextCursor }) => {
        read.push(...withDirections(messages).map(toMessage));
        const last = read[read.length - 1]?.id;
        const at = last ? known.findIndex(({ id }) => id === last) : -1;
        older = nextCursor && at >= 0 ? known.slice(at + 1) : [];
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
    await eachPage<{ chats: Array<CrackRoom>; nextCursor?: string | null }>(
      '/v3/chats',
      { limit: CHATS_LIMIT },
      ({ chats: listed }) => {
        for (const { _id: chatId, story } of listed) {
          if (story?._id === storyId) {
            found.push({ kind: 'episode', chatId, storyId });
          }
        }
        return false;
      },
    );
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
