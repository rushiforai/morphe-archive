// A story chat's summary memory (요약 메모리), read and rewritten through Crack's own API.
//
// GET /v3/chats/<chatId>/summaries lists one type of memory a page at a time (module 4987), and PATCH
// on an item's path rewrites its title and text (module 8819). Rewriting is free only from the update
// that wrote the memory until the player's next message, which each page says as `isFreeEditable`, and
// can cost crackers after that.
import type { QueryClient } from '@tanstack/react-query';
import type { CrackRequest } from '../../lib/crack-chat.ts';
import { crackExport } from '../../lib/modules.ts';
import { cursorTrail, isRecord } from '../../lib/util.ts';
import type { Memory } from './notes.ts';

export type MemoryType = 'shortTerm' | 'relationship' | 'goal' | 'longTerm';

export interface MemoryItem extends Memory {
  /** Whether Crack wrote it, and not the player. */
  generated: boolean;
  /** Whether Crack marks it as written by its last update. */
  fresh: boolean;
}

interface Page {
  items: Array<MemoryItem>;
  cursor: string | null | undefined;
  free: boolean;
}

const PAGE_SIZE = 20;
const pathOf = (chatId: string) => `/v3/chats/${chatId}/summaries`;

/** A page of one type of memory as Crack's API answers it. */
interface SummaryPage {
  summaries: Array<{
    _id: string;
    title?: string;
    summary: string;
    createdBy: string;
    isNew?: boolean;
    badge?: string;
  }>;
  isFreeEditable?: boolean;
  nextCursor?: string | null;
}

const itemOf = (item: SummaryPage['summaries'][number]): MemoryItem => ({
  id: item._id,
  title: item.title ?? '',
  summary: item.summary,
  generated: item.createdBy === 'assistant',
  fresh: !!item.isNew || item.badge === 'N',
});

export async function memoryPage(
  request: CrackRequest,
  chatId: string,
  type: MemoryType,
  cursor?: string,
): Promise<Page> {
  const page = await request<SummaryPage>('CrackGen', 'get', pathOf(chatId), {
    type,
    filter: 'all',
    ...(type === 'longTerm' || type === 'shortTerm' ? { orderBy: 'newest' } : null),
    limit: PAGE_SIZE,
    ...(cursor ? { cursor } : null),
  });
  return {
    items: page.summaries.map(itemOf),
    cursor: page.nextCursor,
    free: !!page.isFreeEditable,
  };
}

/** Every memory of one type, in Crack's order, from its `first` page on when that is at hand. */
export async function memoriesOf(
  request: CrackRequest,
  chatId: string,
  type: MemoryType,
  first?: Page,
): Promise<{ items: Array<MemoryItem>; free: boolean }> {
  const follow = cursorTrail();
  let page = first ?? (await memoryPage(request, chatId, type));
  const items = new Map(page.items.map((item) => [item.id, item]));
  while (page.cursor) {
    follow(page.cursor);
    page = await memoryPage(request, chatId, type, page.cursor);
    page.items.forEach((item) => items.set(item.id, items.get(item.id) ?? item));
  }
  return { items: [...items.values()], free: page.free };
}

/** Whether the chat keeps its memory as items, and not as the one summary of an older chat, whose every edit costs crackers. */
export async function hasItems(request: CrackRequest, chatId: string): Promise<boolean> {
  const { version } = await request<{ version: string }>(
    'CrackGen',
    'get',
    `${pathOf(chatId)}/version`,
  );
  return version === 'v2';
}

/** Rewrites one memory. Only for a caller that has just seen that this is free. */
export async function rewrite(
  request: CrackRequest,
  chatId: string,
  id: string,
  change: { title?: string; summary: string },
): Promise<void> {
  await request('CrackGen', 'patch', `${pathOf(chatId)}/${id}`, change);
}

/** Has Crack's memory screen read the chat's memory again. */
export function refreshMemoryScreen(chatId: string): void {
  void crackExport<QueryClient>('queryClient')?.invalidateQueries({
    predicate: ({ queryKey: [name, params] }) =>
      name === 'getChatSummariesV2' && isRecord(params) && params.chatId === chatId,
  });
}
