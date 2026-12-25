// The messages a story chat's screen has loaded, from the react-query cache Crack draws its list from.
// The list's query is `[getChatMessageListV2, { chatId, sortOrder }]`, a page of messages at a time.
// Its last page names more messages in `nextCursor`, older ones or, sorted oldest first, newer ones. A
// list opened at a search result starts in the middle of the chat, and its first page then names the
// messages before it in `__cursorMeta.previousCursor` (module 2954).
//
// A message has no time of its own, but its ID is a MongoDB ObjectId, which starts with the second it
// was made, for a reply the second its writing began. A fork's copies keep their IDs, so also their
// times. A message still without an ID of the server's is left out.
import type { QueryClient } from '@tanstack/react-query';
import { crackExport } from '../../../lib/modules.ts';
import { isRecord } from '../../../lib/util.ts';

export interface LoadedMessages {
  /** Newest first, each with when it was made, in milliseconds since 1970. */
  messages: ReadonlyArray<{ id: string; at: number }>;
  /** Whether the chat's newest message is among them. */
  newest: boolean;
  /** Whether the chat's first message is among them. */
  oldest: boolean;
}

export interface MessageLists {
  /** What the chat's list in that order has loaded: the same value until Crack changes it. */
  data(chatId: string, sortOrder: string): unknown;
  /** Calls back whenever something Crack has loaded changed. Returns the undo. */
  onChange(listener: () => void): () => void;
}

const SERVER_ID = /^[0-9a-f]{24}$/i;

/** The messages in the data of a list's query, or null when it holds none. */
export function loadedMessages(data: unknown, sortOrder: string): LoadedMessages | null {
  const pages: Array<unknown> = isRecord(data) && Array.isArray(data.pages) ? data.pages : [];
  const listed = pages.flatMap((page): Array<unknown> =>
    isRecord(page) && Array.isArray(page.messages) ? page.messages : [],
  );
  const ascending = sortOrder === 'asc';
  if (ascending) {
    listed.reverse();
  }
  const messages: Array<{ id: string; at: number }> = [];
  const add = (message: unknown) => {
    if (isRecord(message) && typeof message._id === 'string' && SERVER_ID.test(message._id)) {
      messages.push({ id: message._id, at: Number.parseInt(message._id.slice(0, 8), 16) * 1000 });
    }
  };
  for (const message of listed) {
    // A story event's direction, which Crack draws in a row of its own after the reply that holds it.
    if (isRecord(message)) {
      add(message.directionMessage);
    }
    add(message);
  }
  if (!messages.length) {
    return null;
  }
  const first = pages[0];
  const last = pages[pages.length - 1];
  const whole = {
    start: !(isRecord(first) && isRecord(first.__cursorMeta) && first.__cursorMeta.previousCursor),
    end: !(isRecord(last) && last.nextCursor),
  };
  return {
    messages,
    newest: ascending ? whole.end : whole.start,
    oldest: ascending ? whole.start : whole.end,
  };
}

export function crackMessageLists(): MessageLists {
  let client: QueryClient | undefined;
  const queries = () => (client ??= crackExport<QueryClient>('queryClient'));
  return {
    data: (chatId, sortOrder) =>
      queries()?.getQueryData(['getChatMessageListV2', { chatId, sortOrder }]),
    onChange: (listener) => queries()?.getQueryCache().subscribe(listener) ?? (() => {}),
  };
}
