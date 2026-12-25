// Wiping what Crack wrote into a story chat's summary memory (요약 메모리), through Crack's own API.
//
// In Crack:
//   - GET /v3/chats/<chatId>/summaries (module 4987) lists one type of memory a page at a time, each
//     item with `createdBy`: "assistant" for what Crack wrote, "user" for what the player added.
//   - DELETE on the same path with { summaryIds } (module 8801) takes several items away.
//   - Memory is free to change only from the update that wrote it until the player's next message,
//     which the list says as `isFreeEditable`. After that a change can cost crackers or is refused, so
//     nothing is changed then, of any type.
//   - A goal cannot be deleted, only rewritten (VARIABLE_SUMMARY_SPEC, module 7860), and not to an
//     empty text, so it becomes BLANK_GOAL.
//   - An older chat has one summary instead ("v1" at .../summaries/version), and each edit of that
//     costs crackers.
import { payload, statusOf } from '../../lib/crack-chat.ts';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { cursorTrail, isRecord } from '../../lib/util.ts';

const TYPES = ['shortTerm', 'relationship', 'goal', 'longTerm'] as const;
type MemoryType = (typeof TYPES)[number];

const PAGE_SIZE = 20;
const BLANK_GOAL = '-';

const pathOf = (chatId: string) => `/v3/chats/${chatId}/summaries`;

type Json = Record<string, unknown>;

interface MemoryPage extends Json {
  summaries: Array<unknown>;
  isFreeEditable?: unknown;
  nextCursor?: unknown;
}

const isMemoryPage = (value: Json): value is MemoryPage => Array.isArray(value.summaries);
const isVersion = (value: Json): value is Json & { version: string } =>
  typeof value.version === 'string';

/** What a response holds. Throws when it is not what was asked for. */
function read<T extends Json>(body: unknown, is: (value: Json) => value is T): T {
  const found = payload(body, is);
  if (!found) {
    throw new Error('크랙 API 응답 형식 오류');
  }
  return found;
}

/** Whether the chat's memory can be wiped: it is kept as items, not as the one summary of an older chat. */
export async function isWipeable(request: CrackRequest, chatId: string): Promise<boolean> {
  const body = await request('CrackGen', 'get', `${pathOf(chatId)}/version`);
  return read(body, isVersion).version === 'v2';
}

/** One page of the chat's memory of one type. */
async function pageOf(
  request: CrackRequest,
  chatId: string,
  type: MemoryType,
  cursor?: unknown,
): Promise<MemoryPage> {
  const body = await request('CrackGen', 'get', pathOf(chatId), {
    type,
    filter: 'all',
    ...(type === 'longTerm' || type === 'shortTerm' ? { orderBy: 'newest' } : null),
    limit: PAGE_SIZE,
    ...(cursor ? { cursor } : null),
  });
  return read(body, isMemoryPage);
}

/** Whether Crack's server says that the chat's memory is free to change now. */
async function isFree(request: CrackRequest, chatId: string): Promise<boolean> {
  return (await pageOf(request, chatId, 'goal')).isFreeEditable === true;
}

/** The IDs of what Crack wrote of one type and is not wiped yet. */
async function written(
  request: CrackRequest,
  chatId: string,
  type: MemoryType,
): Promise<Array<string>> {
  const ids: Array<string> = [];
  const follow = cursorTrail();
  let cursor: unknown;
  do {
    const page = await pageOf(request, chatId, type, cursor);
    for (const item of page.summaries) {
      if (
        isRecord(item) &&
        typeof item._id === 'string' &&
        item.createdBy === 'assistant' &&
        !(type === 'goal' && item.summary === BLANK_GOAL)
      ) {
        ids.push(item._id);
      }
    }
    cursor = page.nextCursor;
    if (cursor) {
      follow(cursor);
    }
  } while (cursor);
  return ids;
}

/** The requests that wipe items of one type. */
function changesOf(type: MemoryType, ids: ReadonlyArray<string>) {
  if (type === 'goal') {
    return ids.map(
      (id) => ({ method: 'patch', path: `/${id}`, data: { summary: BLANK_GOAL } }) as const,
    );
  }
  return Array.from({ length: Math.ceil(ids.length / PAGE_SIZE) }, (_, page) => {
    const summaryIds = ids.slice(page * PAGE_SIZE, (page + 1) * PAGE_SIZE);
    return { method: 'delete', path: '', data: { summaryIds } } as const;
  });
}

/** What the app knows of a chat's free window, which Crack's server may not know yet. */
export interface FreeWindow {
  /** False once the player has asked for anything that ends it. */
  isOpen(): boolean;
  /** Keeps the player's next message from ending it before the change is done. */
  keepOpen(change: Promise<unknown>): void;
}

/**
 * Wipes what Crack wrote into the chat's memory and leaves what the player added. Does nothing
 * outside the free window, and asks both the app and Crack's server for it again right before each
 * change. Resolves to whether everything was wiped: what is left waits for Crack's next update.
 */
export async function wipeMemory(
  request: CrackRequest,
  chatId: string,
  window: FreeWindow,
): Promise<boolean> {
  const mayChange = async () =>
    window.isOpen() && (await isFree(request, chatId)) && window.isOpen();
  if (!(await mayChange())) {
    return false;
  }
  for (const type of TYPES) {
    for (const { method, path, data } of changesOf(type, await written(request, chatId, type))) {
      if (!(await mayChange())) {
        return false;
      }
      const change = request('CrackGen', method, pathOf(chatId) + path, data);
      window.keepOpen(change);
      try {
        await change;
      } catch (error) {
        if (statusOf(error) === 403) {
          return false;
        }
        throw error;
      }
    }
  }
  return true;
}
