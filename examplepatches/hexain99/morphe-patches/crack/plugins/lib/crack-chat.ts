// Crack's chat API, as much of it as the plugins need: reading a chat's messages, editing one
// message, and the chat's title, persona, and memory. Requests go through Crack's own API client,
// which adds the login token and refreshes it, so no plugin handles the token.
import type { QueryClient } from '@tanstack/react-query';
import type { ChatKind } from './chat-screen.ts';
import { crackExport } from './modules.ts';
import { cursorTrail, errorMessage, isRecord, sleep } from './util.ts';

/** A stored message as Crack's API gives it. */
export interface RawChatMessage {
  id: string;
  role: string;
  content: string;
  /** `eventDirection` or `eventEntry` for a story event's own messages, which are not the player's or a reply. */
  kind?: string;
}

/** Whether a message is one a story event added to a story chat, not a line of the player's or a reply. */
export const isEventMessage = (message: { kind?: string }): boolean =>
  message.kind === 'eventDirection' || message.kind === 'eventEntry';

/** A message of a story chat as Crack's API gives it, as far as the plugins read it. */
export interface StoryMessage {
  _id: string;
  role: string;
  content?: string;
  /** The turn a reply answers, shared with its regenerations. The opening message has none. */
  parentTurnId?: string;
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

/** Crack's request for a page of a story chat's messages (module 4986). */
export type GetChatMessageList = (params: {
  chatId: string;
  cursor: string | undefined;
  limit: number;
  sortOrder: 'desc';
}) => Promise<
  { messages?: Array<StoryMessage | null>; nextCursor?: string | null } | null | undefined
>;

/** How long after its start a reply can be charged for. */
export const CHARGE_WINDOW_MS = 3 * 60 * 1000;
/** A reply's start is rounded down to the second: the reply started less than this after it. */
export const START_PRECISION_MS = 1000;

/** Where the player's newest message is among messages oldest first, or -1. */
export const lastOfPlayer = (messages: ReadonlyArray<{ role: string; kind?: string }>): number =>
  messages.map((message) => (isEventMessage(message) ? '' : message.role)).lastIndexOf('user');

/**
 * The markdown a stored message shows: its content, or for a story event's direction message without
 * any, its event's direction, as Crack's getEventDirectionBlocks takes it (module 8113).
 */
export function markdownOf(message: { content?: unknown; event?: unknown }): string {
  if (typeof message.content === 'string' && message.content) {
    return message.content;
  }
  const direction = isRecord(message.event) ? message.event.direction : null;
  return isRecord(direction) && typeof direction.markdown === 'string' ? direction.markdown : '';
}

/**
 * A page of a chat's messages, newest first, with each story event's direction message as a message
 * of its own. Crack's API lists none: the reply the event was entered from holds it, as
 * `directionMessage`, and it comes after that reply.
 */
export const withDirections = (messages: ReadonlyArray<unknown>): Array<unknown> =>
  messages.flatMap((message) =>
    isRecord(message) && isRecord(message.directionMessage)
      ? [message.directionMessage, message]
      : [message],
  );

/** What Crack itself remembers of a chat, by kind of memory. */
export interface ChatMemories {
  goal: Array<string>;
  shortTerm: Array<string>;
  longTerm: Array<string>;
  relationship: Array<string>;
}

/**
 * One call on Crack's API client. Resolves to the response body; rejects with an error whose
 * `status` is the HTTP status when the server answered with an error.
 */
export type CrackRequest = (
  client: 'CrackGen' | 'Crack' | 'CrackCash',
  method: 'get' | 'patch' | 'delete',
  path: string,
  data?: Record<string, unknown>,
) => Promise<unknown>;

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
 * NetworkError, which holds the status as `metadata.statusCode`.
 */
export function statusOf(error: unknown): number {
  if (!isRecord(error)) {
    return 0;
  }
  return (
    Number(
      error.status ||
        (isRecord(error.response) && error.response.status) ||
        (isRecord(error.metadata) && error.metadata.statusCode),
    ) || 0
  );
}

// What Crack's API answers with, as far as the plugins read it.

type Json = Record<string, unknown>;

interface MessagePage extends Json {
  messages: Array<unknown>;
  nextCursor?: unknown;
}

interface Identified extends Json {
  _id: string | number;
}

interface ChatProfiles extends Json {
  chatProfiles: Array<unknown>;
}

/** Whether it is a chat. Which of these it has depends on the chat product. */
const isRoom = (value: Json): value is Json =>
  value._id != null || value.title != null || value.story != null || value.character != null;
export const isMessagePage = (value: unknown): value is MessagePage =>
  isRecord(value) && Array.isArray(value.messages);
const isIdentified = (value: Json): value is Identified =>
  typeof value._id === 'string' || typeof value._id === 'number';
const isChatProfiles = (value: Json): value is ChatProfiles => Array.isArray(value.chatProfiles);

/** The memory items of a response: its `data`, or the `summaries` in it. Empty unless the request succeeded. */
function summariesOf(body: unknown): Array<unknown> {
  if (!isRecord(body) || body.result !== 'SUCCESS') {
    return [];
  }
  if (Array.isArray(body.data)) {
    return body.data;
  }
  return isRecord(body.data) && Array.isArray(body.data.summaries) ? body.data.summaries : [];
}

/**
 * Crack wraps a response as {result, data}, which its client on the device has already taken off.
 * Returns the first level that is what the caller asks for.
 */
export function payload<T extends Json>(body: unknown, is: (value: Json) => value is T): T | null {
  let value = body;
  for (let depth = 0; depth < 3 && isRecord(value); depth++) {
    if (is(value)) {
      return value;
    }
    value = value.data;
  }
  return null;
}

/** Like payload, for a message: the first level that reads as one. */
function messagePayload(body: unknown): RawChatMessage | null {
  const raw = payload(body, (value): value is Json => toMessage(value) !== null);
  return raw && toMessage(raw);
}

/** The message in one object of Crack's, or null when the object is not a message. */
export function toMessage(raw: Json): RawChatMessage | null {
  const id = raw._id || raw.id || raw.messageId;
  const content =
    typeof raw.content === 'string'
      ? raw.content
      : typeof raw.message === 'string'
        ? raw.message
        : null;
  if ((typeof id !== 'string' && typeof id !== 'number') || content === null) {
    return null;
  }
  return {
    id: String(id),
    role: typeof raw.role === 'string' ? raw.role : '',
    content,
    ...(typeof raw.kind === 'string' ? { kind: raw.kind } : null),
  };
}

/** The `_id` of an object of Crack's, or the ID it is itself, or ''. */
export function idOf(value: unknown): string {
  const id = isRecord(value) ? value._id : value;
  return typeof id === 'string' || typeof id === 'number' ? String(id) : '';
}

/** The `name` of an object of Crack's, or ''. */
function nameOf(value: unknown): string {
  return isRecord(value) && (typeof value.name === 'string' || typeof value.name === 'number')
    ? String(value.name)
    : '';
}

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

  /** Calls the chat's API, trying the other chat product when the first does not know the chat. */
  async function chatRequest(
    method: 'get' | 'patch',
    chatId: string,
    suffix: string,
    data?: Record<string, unknown>,
  ): Promise<unknown> {
    const first = kinds.get(chatId) || 'episode';
    const order: Array<ChatKind> = [first, first === 'episode' ? 'character' : 'episode'];
    let lastError: unknown = new Error('채팅방 API 후보가 없습니다.');
    for (const kind of order) {
      try {
        const body = await request('CrackGen', method, BASES[kind](chatId) + suffix, data);
        kinds.set(chatId, kind);
        return body;
      } catch (error) {
        lastError = error;
        if (![400, 404, 405].includes(statusOf(error))) {
          throw error;
        }
      }
    }
    throw lastError;
  }

  async function room(chatId: string): Promise<Json | null> {
    return payload(await chatRequest('get', chatId, ''), isRoom);
  }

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
      let cursor: unknown;
      try {
        while (newestFirst.length < maxCount) {
          const params: Record<string, unknown> = { limit: PAGE_SIZE, sortOrder: 'desc' };
          if (cursor !== undefined) {
            params.cursor = cursor;
          }
          const page = payload(
            await chatRequest('get', chatId, '/messages', params),
            isMessagePage,
          );
          if (!page) {
            throw new Error('크랙 API 응답 형식 오류');
          }
          for (const raw of withDirections(page.messages)) {
            const message = isRecord(raw) ? toMessage(raw) : null;
            // Empty messages are placeholders for a reply that is still being written, or a story
            // event's direction message whose text Crack keeps in its `event` instead.
            if (message && message.content.length && newestFirst.push(message) >= maxCount) {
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
        return messagePayload(await chatRequest('get', chatId, `/messages/${messageId}`));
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
        const body = await chatRequest('patch', chatId, `/messages/${messageId}`, {
          message: text,
        });
        if (!isRecord(body)) {
          return { ok: true, status: 200 };
        }
        const failed = (body.result != null && body.result !== 'SUCCESS') || body.ok === false;
        return failed
          ? {
              ok: false,
              status: 200,
              error: typeof body.result === 'string' && body.result ? body.result : 'rejected',
            }
          : { ok: true, status: 200 };
      } catch (error) {
        return { ok: false, status: statusOf(error), error: errorMessage(error) };
      }
    },

    async title(chatId) {
      try {
        const data = await room(chatId);
        if (!data) {
          return '';
        }
        return (
          nameOf(data.story) ||
          nameOf(data.character) ||
          (typeof data.title === 'string' ? data.title : '')
        );
      } catch {
        return '';
      }
    },

    async listedName(chatId) {
      let body: unknown;
      try {
        body = await request('CrackGen', 'get', BASES[kinds.get(chatId) || 'episode'](chatId));
      } catch (error) {
        if (statusOf(error) === 404) {
          return null;
        }
        throw error;
      }
      const data = payload(body, isRoom);
      if (!data) {
        throw new Error('크랙 API 응답 형식 오류');
      }
      return (
        (typeof data.title === 'string' && data.title.trim()) ||
        nameOf(data.story) ||
        nameOf(data.character)
      );
    },

    async personaName(chatId) {
      try {
        const profile = (await room(chatId))?.chatProfile;
        if (!isRecord(profile)) {
          return null;
        }
        if (nameOf(profile)) {
          return nameOf(profile);
        }
        const user = payload(await request('Crack', 'get', '/profiles'), isIdentified);
        if (!user) {
          return null;
        }
        const list = payload(
          await request('Crack', 'get', `/profiles/${user._id}/chat-profiles`),
          isChatProfiles,
        );
        const persona = list?.chatProfiles.find(
          (item) => isRecord(item) && item._id === profile._id,
        );
        return nameOf(persona) || null;
      } catch {
        return null;
      }
    },

    async link(chatId) {
      try {
        const data = await room(chatId);
        // The paths of Crack's links to its chat screens (EpisodeChatScreen, CharacterChatScreen), which its manifest takes.
        const story = idOf(data?.story);
        const character = idOf(data?.character);
        const path =
          kinds.get(chatId) === 'character'
            ? character && `single-character-chat/${character}`
            : story && `episode-chat/${story}`;
        return path ? `https://crack.wrtn.ai/${path}/${encodeURIComponent(chatId)}` : null;
      } catch {
        return null;
      }
    },

    async memories(chatId) {
      const memories: ChatMemories = { goal: [], shortTerm: [], longTerm: [], relationship: [] };
      for (const { kind, params, titled } of MEMORY_REQUESTS[kinds.get(chatId) || 'episode']) {
        try {
          const body = await request(
            'CrackGen',
            'get',
            `${BASES[kinds.get(chatId) || 'episode'](chatId)}/summaries`,
            params,
          );
          memories[kind] = summariesOf(body).flatMap((item) => {
            if (!isRecord(item) || typeof item.summary !== 'string' || !item.summary) {
              return [];
            }
            return [
              titled && typeof item.title === 'string' && item.title
                ? `${item.title}: ${item.summary}`
                : item.summary,
            ];
          });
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
  get(path: string, config?: { params: Record<string, unknown> }): Promise<unknown>;
  patch(path: string, data?: Record<string, unknown>): Promise<unknown>;
  delete(path: string, config?: { data: Record<string, unknown> }): Promise<unknown>;
}

function isApiClient(value: unknown): value is ApiClient {
  return (
    isRecord(value) &&
    typeof value.get === 'function' &&
    typeof value.patch === 'function' &&
    typeof value.delete === 'function'
  );
}

/** Shows new text for a message in the chat's screen, and in no other chat's. False when the chat does not hold the message. */
export type ShowMessage = (chatId: string, messageId: string, content: string) => boolean;

function isQueryClient(value: unknown): value is QueryClient {
  return (
    isRecord(value) &&
    typeof value.getQueryCache === 'function' &&
    typeof value.setQueryData === 'function'
  );
}

/** Query data with the message's content replaced, or the same data when it does not hold the message. */
export function withMessageContent(data: unknown, messageId: string, content: string): unknown {
  if (!isRecord(data) || !Array.isArray(data.pages)) {
    return data;
  }
  const pages: Array<unknown> = data.pages;
  const holds = (message: unknown) => isRecord(message) && message._id === messageId;
  if (!pages.some((page) => isMessagePage(page) && page.messages.some(holds))) {
    return data;
  }
  return {
    ...data,
    pages: pages.map((page) =>
      isMessagePage(page)
        ? {
            ...page,
            messages: page.messages.map((message) =>
              isRecord(message) && holds(message) ? { ...message, content } : message,
            ),
          }
        : page,
    ),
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
    const client = crackExport<unknown>('queryClient');
    if (!isQueryClient(client)) {
      return false;
    }
    let shown = false;
    for (const query of client.getQueryCache().getAll()) {
      const params: unknown = query.queryKey[1];
      if (!isRecord(params) || params.chatId !== chatId) {
        continue;
      }
      if (withMessageContent(query.state.data, messageId, content) === query.state.data) {
        continue;
      }
      client.setQueryData(query.queryKey, (data) => withMessageContent(data, messageId, content));
      shown = true;
    }
    return shown;
  };
}

/** Crack's API client on the device: the `ApiInstance` export of its API module, one client per backend. */
export function nativeCrackRequest(): CrackRequest {
  return async (client, method, path, data) => {
    const clients = crackExport<unknown>('ApiInstance');
    const api = isRecord(clients) ? clients[client] : undefined;
    if (!isApiClient(api)) {
      throw new Error('크랙 API 모듈을 찾지 못함');
    }
    const response =
      method === 'get'
        ? await api.get(path, data ? { params: data } : undefined)
        : method === 'patch'
          ? await api.patch(path, data)
          : await api.delete(path, data ? { data } : undefined);
    // axios resolves to {data, status, ...}; an interceptor may already have unwrapped it.
    return isRecord(response) && 'data' in response && 'status' in response
      ? response.data
      : response;
  };
}
