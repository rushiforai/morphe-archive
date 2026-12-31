// Crack's chat API, as much of it as the plugins need: reading a chat's messages, editing one
// message, and the chat's title, persona, and memory. Requests go through Crack's own API client,
// which adds the login token and refreshes it, so no plugin handles the token.
import type { QueryClient } from '@tanstack/react-query';
import type { ChatKind } from './chat-screen.ts';
import { crackExport, watchCrackCall } from './modules.ts';
import { cursorTrail, errorMessage, isRecord, sleep } from './util.ts';

/** A stored message as Crack's API gives it. */
export interface RawChatMessage {
  id: string;
  role: string;
  content: string;
  /** `eventDirection` or `eventEntry` for a story event's own messages, which are not the player's or a reply. */
  kind?: string;
  /** The turn a story chat's reply answers, shared with its regenerations. */
  parentTurnId?: string;
}

/** Whether a message is one a story event added to a story chat, not a line of the player's or a reply. */
export const isEventMessage = (message: { kind?: string }): boolean =>
  message.kind === 'eventDirection' || message.kind === 'eventEntry';

/** A stored message as Crack's API gives it, as far as the plugins read it. */
export interface StoryMessage {
  _id: string;
  role: string;
  /** A story event's direction message may have none, and its text in `event` instead. */
  content?: string;
  /** The chat the message was written in, which for a branch's copies is the one it was made from. */
  chatId?: string;
  /** The turn a story chat's reply answers, shared with its regenerations. The opening message has none. */
  parentTurnId?: string;
  /** The same for a character chat's reply. */
  parentMessageId?: string;
  status?: string;
  chatModelId?: string;
  isDeleted?: boolean;
  isSelected?: boolean;
  isContinuallyGeneratable?: boolean;
  isSummaryCreated?: boolean;
  /** "eventDirection" and "eventEntry" for a Plot event's messages. Replies have none of the two. */
  kind?: string;
  /** The event of a direction message. */
  event?: { direction?: { markdown?: string } | null } | null;
  /** The direction message of the event entered after this message. */
  directionMessage?: StoryMessage | null;
}

/** Whether a message of a story chat is one of the story's replies, which are what turns are counted by. */
export const isReply = <M extends { role: string; kind?: string; parentTurnId?: string }>(
  message: M | null | undefined,
): message is M & { parentTurnId: string } =>
  message?.role === 'assistant' && !!message.parentTurnId && !isEventMessage(message);

/**
 * The turn of each of a story chat's messages, all of them from the chat's start, oldest first. Turn N
 * is the Nth reply. Regenerated replies share their parentTurnId, and so their turn. A message that is
 * not a reply leads up to the next one.
 */
export function storyTurns(
  messages: ReadonlyArray<{ role: string; kind?: string; parentTurnId?: string }>,
): Array<number> {
  const turnOfReply = new Map<string, number>();
  return messages.map((message) => {
    if (!isReply(message)) {
      return turnOfReply.size + 1;
    }
    const turn = turnOfReply.get(message.parentTurnId) ?? turnOfReply.size + 1;
    turnOfReply.set(message.parentTurnId, turn);
    return turn;
  });
}

/** A page of a chat's messages, as both chat products answer it. */
export interface MessagePage<Message = StoryMessage> {
  messages: Array<Message>;
  /** Absent on the last page. */
  nextCursor?: string | null;
}

/** What react-query holds for a story chat's list on screen, `getChatMessageListV2`. */
export interface MessageListData {
  /** The first page says in `__cursorMeta` whether messages come before it (module 2954). */
  pages: Array<MessagePage & { __cursorMeta?: { previousCursor?: string | null } }>;
}

/** Crack's request for a page of a story chat's messages (module 4986). */
export type GetChatMessageList = (params: {
  chatId: string;
  cursor: string | undefined;
  limit: number;
  sortOrder: 'desc';
}) => Promise<MessagePage>;

/** Where the player's newest message is among messages oldest first, or -1. */
export const lastOfPlayer = (messages: ReadonlyArray<{ role: string; kind?: string }>): number =>
  messages.map((message) => (isEventMessage(message) ? '' : message.role)).lastIndexOf('user');

/**
 * The markdown a stored message shows: its content, or for a story event's direction message without
 * any, its event's direction, as Crack's getEventDirectionBlocks takes it (module 8080).
 */
export const markdownOf = (message: Pick<StoryMessage, 'content' | 'event'>): string =>
  message.content || message.event?.direction?.markdown || '';

/**
 * A page of a chat's messages, newest first, with each story event's direction message as a message
 * of its own. Crack's API lists none: the reply the event was entered from holds it, as
 * `directionMessage`, and it comes after that reply.
 */
export const withDirections = (messages: ReadonlyArray<StoryMessage>): Array<StoryMessage> =>
  messages.flatMap((message) =>
    message.directionMessage ? [message.directionMessage, message] : [message],
  );

/** What Crack itself remembers of a chat, by kind of memory. */
export interface ChatMemories {
  goal: Array<string>;
  shortTerm: Array<string>;
  longTerm: Array<string>;
  relationship: Array<string>;
}

/** The backends of Crack's API client that the plugins call. */
type Backend = 'CrackGen' | 'Crack' | 'CrackCash';

/**
 * One call on Crack's API client. Resolves to what the server answers, `Answer`, which Crack's client
 * has taken out of its {result, data} (module 1841); rejects with an error that `statusOf` reads when
 * the server answered with one.
 */
export type CrackRequest = <Answer>(
  client: Backend,
  method: 'get' | 'patch' | 'delete',
  path: string,
  data?: Record<string, unknown>,
) => Promise<Answer>;

export interface CrackChat {
  /** Tells the reader which API a chat belongs to, so it need not find out by trial. */
  noteKind(chatId: string, kind: ChatKind): void;
  /** The chat's newest messages, oldest first. Rejects with a message for the user when Crack's API fails. */
  fetchLogs(chatId: string, maxCount: number): Promise<Array<RawChatMessage>>;
  /** A stored message, or null when the chat does not hold it. Rejects when it cannot be read. */
  readMessage(chatId: string, messageId: string): Promise<RawChatMessage | null>;
  patchMessage(
    chatId: string,
    messageId: string,
    text: string,
  ): Promise<{ ok: boolean; status: number; error?: string }>;
  /** The chat's title, or '' when it cannot be read. */
  title(chatId: string): Promise<string>;
  /**
   * The chat's name as Crack's chat list shows it, '' when it has none, or null when Crack answers
   * that it has no such chat, asked only of the API of the chat's kind. Rejects when Crack did not say.
   */
  listedName(chatId: string): Promise<string | null>;
  /** The name of the persona the user plays in the chat, or null. */
  personaName(chatId: string): Promise<string | null>;
  /** The link that opens the chat in Crack, as its share links do, or null when it cannot be read. */
  link(chatId: string): Promise<string | null>;
  /** What Crack itself remembers of the chat. A kind that cannot be read is empty. */
  memories(chatId: string): Promise<ChatMemories>;
}

export const BASES: Record<ChatKind, (chatId: string) => string> = {
  episode: (chatId) => `/v3/chats/${chatId}`,
  character: (chatId) => `/character-chats/${chatId}`,
};
const PAGE_SIZE = 20;

/**
 * The requests that read a chat's memory, per kind of memory, and whether its items have titles.
 * A character chat has one list; an episode chat has one per kind.
 */
const MEMORY_REQUESTS: Record<
  ChatKind,
  Array<{ kind: keyof ChatMemories; params?: Record<string, unknown>; titled: boolean }>
> = {
  character: [{ kind: 'goal', titled: false }],
  episode: [
    { kind: 'goal', params: { limit: 10 }, titled: false },
    {
      kind: 'shortTerm',
      params: { limit: 20, type: 'shortTerm', orderBy: 'newest' },
      titled: true,
    },
    {
      kind: 'relationship',
      params: { limit: 20, type: 'relationship', orderBy: 'newest' },
      titled: true,
    },
    {
      kind: 'longTerm',
      params: { limit: 20, type: 'longTerm', orderBy: 'newest', filter: 'all' },
      titled: true,
    },
  ],
};

/**
 * The HTTP status an error of Crack's API client carries, or 0. The client rejects with its own
 * NetworkError, which holds the status as `metadata.statusCode`. A plugin's own errors have it as
 * `status`.
 */
export function statusOf(error: unknown): number {
  if (!isRecord(error)) {
    return 0;
  }
  const { status, metadata } = error;
  return Number(status || (isRecord(metadata) && metadata.statusCode)) || 0;
}

/** A chat as Crack's API gives it, as far as the plugins read it. */
export interface CrackRoom {
  _id: string;
  title?: string | null;
  /** The story of a story chat, with the player's note for it. */
  story?: { _id: string; name: string; userNote?: { content: string } | null } | null;
  /** The character of a character chat. */
  character?: { _id: string; name: string } | null;
  chatProfile?: { _id: string; name?: string } | null;
}

/** The message as the plugins hand it on. */
export const toMessage = ({
  _id,
  role,
  content = '',
  kind,
  parentTurnId,
}: StoryMessage): RawChatMessage => ({
  id: _id,
  role,
  content,
  ...(kind ? { kind } : null),
  ...(parentTurnId ? { parentTurnId } : null),
});

function describeLogError(error: unknown): string {
  const status = statusOf(error);
  if (status === 401 || status === 403) {
    return `크랙 로그인 토큰 만료 (HTTP ${status}). 앱을 다시 시작한 뒤 다시 시도`;
  }
  if (status) {
    return `크랙 대화 API 오류 (HTTP ${status})`;
  }
  return `크랙 대화 API 호출 실패 (${errorMessage(error).slice(0, 120)})`;
}

export function createCrackChat(
  request: CrackRequest,
  wait: (ms: number) => Promise<void> = sleep,
): CrackChat {
  const kinds = new Map<string, ChatKind>();

  /** Calls the chat's API. While its kind is not known, tries the other chat product when the first does not know the chat. */
  async function chatRequest<Answer>(
    method: 'get' | 'patch',
    chatId: string,
    suffix: string,
    data?: Record<string, unknown>,
  ): Promise<Answer> {
    const known = kinds.get(chatId);
    const order: Array<ChatKind> = known ? [known] : ['episode', 'character'];
    let lastError: unknown = new Error('채팅방 API 후보가 없습니다.');
    for (const kind of order) {
      try {
        const answer = await request<Answer>(
          'CrackGen',
          method,
          BASES[kind](chatId) + suffix,
          data,
        );
        kinds.set(chatId, kind);
        return answer;
      } catch (error) {
        lastError = error;
        if (![400, 404, 405].includes(statusOf(error))) {
          throw error;
        }
      }
    }
    throw lastError;
  }

  const room = (chatId: string) => chatRequest<CrackRoom>('get', chatId, '');

  return {
    noteKind(chatId, kind) {
      kinds.set(chatId, kind);
    },

    async fetchLogs(chatId, maxCount) {
      if (!chatId) {
        throw new Error('채팅방 ID를 찾지 못함');
      }
      const newestFirst: Array<RawChatMessage> = [];
      const follow = cursorTrail();
      let cursor: string | undefined;
      try {
        while (newestFirst.length < maxCount) {
          const params: Record<string, unknown> = { limit: PAGE_SIZE, sortOrder: 'desc' };
          if (cursor !== undefined) {
            params.cursor = cursor;
          }
          const page = await chatRequest<MessagePage>('get', chatId, '/messages', params);
          for (const message of withDirections(page.messages).map(toMessage)) {
            // Empty messages are placeholders for a reply that is still being written, or a story
            // event's direction message whose text Crack keeps in its `event` instead.
            if (message.content && newestFirst.push(message) >= maxCount) {
              break;
            }
          }
          if (!page.nextCursor || newestFirst.length >= maxCount) {
            break;
          }
          follow(page.nextCursor);
          cursor = page.nextCursor;
          await wait(20);
        }
      } catch (error) {
        throw new Error(
          statusOf(error) || !errorMessage(error).startsWith('크랙')
            ? describeLogError(error)
            : errorMessage(error),
        );
      }
      return newestFirst.reverse();
    },

    async readMessage(chatId, messageId) {
      if (!chatId || !messageId) {
        return null;
      }
      try {
        return toMessage(await chatRequest<StoryMessage>('get', chatId, `/messages/${messageId}`));
      } catch (error) {
        if (statusOf(error) === 404) {
          return null;
        }
        throw error;
      }
    },

    async patchMessage(chatId, messageId, text) {
      if (!chatId || !messageId) {
        return { ok: false, status: 0, error: 'auth_or_id_missing' };
      }
      try {
        await chatRequest('patch', chatId, `/messages/${messageId}`, { message: text });
        return { ok: true, status: 200 };
      } catch (error) {
        return { ok: false, status: statusOf(error), error: errorMessage(error) };
      }
    },

    async title(chatId) {
      try {
        const { story, character, title } = await room(chatId);
        return story?.name || character?.name || title || '';
      } catch {
        return '';
      }
    },

    async listedName(chatId) {
      try {
        const { title, story, character } = await request<CrackRoom>(
          'CrackGen',
          'get',
          BASES[kinds.get(chatId) || 'episode'](chatId),
        );
        return title?.trim() || story?.name || character?.name || '';
      } catch (error) {
        if (statusOf(error) === 404) {
          return null;
        }
        throw error;
      }
    },

    async personaName(chatId) {
      try {
        const { chatProfile: profile } = await room(chatId);
        if (!profile || profile.name) {
          return profile?.name ?? null;
        }
        const user = await request<{ _id: string }>('Crack', 'get', '/profiles');
        const { chatProfiles } = await request<{
          chatProfiles: Array<{ _id: string; name: string }>;
        }>('Crack', 'get', `/profiles/${user._id}/chat-profiles`);
        return chatProfiles.find(({ _id }) => _id === profile._id)?.name || null;
      } catch {
        return null;
      }
    },

    async link(chatId) {
      try {
        const { story, character } = await room(chatId);
        // The paths of Crack's links to its chat screens (EpisodeChatScreen, CharacterChatScreen), which its manifest takes.
        const path =
          kinds.get(chatId) === 'character'
            ? character && `single-character-chat/${character._id}`
            : story && `episode-chat/${story._id}`;
        return path ? `https://crack.wrtn.ai/${path}/${encodeURIComponent(chatId)}` : null;
      } catch {
        return null;
      }
    },

    async memories(chatId) {
      const memories: ChatMemories = { goal: [], shortTerm: [], longTerm: [], relationship: [] };
      for (const { kind, params, titled } of MEMORY_REQUESTS[kinds.get(chatId) || 'episode']) {
        try {
          const { summaries } = await request<{
            summaries: Array<{ title?: string; summary: string }>;
          }>(
            'CrackGen',
            'get',
            `${BASES[kinds.get(chatId) || 'episode'](chatId)}/summaries`,
            params,
          );
          memories[kind] = summaries
            .filter(({ summary }) => summary)
            .map(({ title, summary }) => (titled && title ? `${title}: ${summary}` : summary));
        } catch {
          // Without this kind of memory the others still help.
        }
      }
      return memories;
    },
  };
}

/** One backend of Crack's API client, an axios wrapper. */
interface ApiClient {
  get<Answer>(path: string, config?: { params: Record<string, unknown> }): Promise<Answer>;
  patch<Answer>(path: string, data?: Record<string, unknown>): Promise<Answer>;
  delete<Answer>(path: string, config?: { data: Record<string, unknown> }): Promise<Answer>;
}

/** Shows new text for a message in the chat's screen, and in no other chat's. False when the chat does not hold the message. */
export type ShowMessage = (chatId: string, messageId: string, content: string) => boolean;

/** The data of a query about a chat. Only its message lists have pages with messages. */
interface ChatQueryData {
  pages?: Array<{ messages?: Array<StoryMessage> }>;
}

/** Query data with the message's content replaced, or the same data when it does not hold the message. */
export function withMessageContent<Data extends ChatQueryData>(
  data: Data,
  messageId: string,
  content: string,
): Data {
  const holds = (message: StoryMessage) => message._id === messageId;
  if (!data.pages?.some((page) => page.messages?.some(holds))) {
    return data;
  }
  return {
    ...data,
    pages: data.pages.map((page) => ({
      ...page,
      messages: page.messages?.map((message) =>
        holds(message) ? { ...message, content } : message,
      ),
    })),
  };
}

/**
 * Shows an edited message on the device. Both chat products keep the messages on screen in
 * react-query, as pages of `{ messages }`, under the client Crack's root provider module exports
 * as `queryClient`. Crack updates a message there the same way, so its screens
 * render the new text at once. The key of a chat's messages is `[name, { chatId, sortOrder }]`, and
 * one chat can have a query per sort order. A branch keeps the IDs of the messages it copies, so
 * only the queries of the chat itself are changed.
 */
export function nativeShowMessage(): ShowMessage {
  return (chatId, messageId, content) => {
    const client = crackExport<QueryClient>('queryClient');
    if (!client) {
      return false;
    }
    let shown = false;
    for (const query of client.getQueryCache().getAll()) {
      const params: unknown = query.queryKey[1];
      if (!isRecord(params) || params.chatId !== chatId) {
        continue;
      }
      const data = client.getQueryData<ChatQueryData>(query.queryKey);
      const changed = data && withMessageContent(data, messageId, content);
      if (changed === data) {
        continue;
      }
      client.setQueryData<ChatQueryData>(query.queryKey, changed);
      shown = true;
    }
    return shown;
  };
}

/**
 * Watches the player's deletions of a story chat's stored messages. Crack sends one with
 * deleteChatMessage({ chatId, messageId }), a DELETE of /v3/chats/<chatId>/messages/<messageId>
 * (modules 8119 and 8120). It can take other messages with it, such as those of a story event, and
 * then resolves to their IDs as `cascadeDeletedMessageIds`. `deleted` is called once for each message
 * the server deleted. Returns the undo.
 */
export function watchDeletions(
  warn: (message: string) => void,
  deleted: (chatId: string, messageId: string) => void,
): () => void {
  return watchCrackCall<
    { chatId: string; messageId: string },
    { cascadeDeletedMessageIds?: Array<string> } | undefined
  >('deleteChatMessage', warn, ({ chatId, messageId }, answer) => {
    for (const id of new Set([messageId, ...(answer?.cascadeDeletedMessageIds ?? [])])) {
      deleted(chatId, id);
    }
  });
}

/** Crack's API client on the device: the `ApiInstance` export of its API module, one client per backend. */
export function nativeCrackRequest(): CrackRequest {
  return async <Answer>(...[client, method, path, data]: Parameters<CrackRequest>) => {
    const api = crackExport<Record<Backend, ApiClient>>('ApiInstance')?.[client];
    if (!api) {
      throw new Error('크랙 API 모듈을 찾지 못함');
    }
    switch (method) {
      case 'get':
        return api.get<Answer>(path, data && { params: data });
      case 'patch':
        return api.patch<Answer>(path, data);
      case 'delete':
        return api.delete<Answer>(path, data && { data });
    }
  };
}
