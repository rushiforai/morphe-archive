import { and, eq, gte } from 'drizzle-orm/sql';
import { statusOf } from '../../lib/crack-chat.ts';
import type { Orm } from '../../lib/database.ts';
import type { SpendingApi, StoryChat } from './api.ts';
import { CHARGE_WINDOW_MS } from './breakdown.ts';
import { chatRead, reply } from './schema.ts';

const UNREADABLE = new Set([400, 403, 404]);
const PARALLEL_CHATS = 4;

export async function readReplies(
  api: SpendingApi,
  orm: Orm,
  account: string,
  start: number,
  chats: ReadonlyArray<Pick<StoryChat, 'id' | 'story' | 'messagedAt'>>,
  current: () => boolean,
  progress: (read: number) => void,
) {
  const since = start - CHARGE_WINDOW_MS;

  async function syncChat(chat: Pick<StoryChat, 'id' | 'story' | 'messagedAt'>) {
    const stored = await orm.select().from(chatRead).where(eq(chatRead.chatId, chat.id)).get();
    if (!current()) {
      return;
    }
    async function page(cursor: string | null) {
      const messages = await api.messages(chat.id, cursor);
      if (current() && messages.replies.length) {
        const rows = messages.replies.map((each) => ({ ...each, account, story: chat.story }));
        await orm.insert(reply).values(rows).onConflictDoNothing();
      }
      return messages;
    }
    async function save(checkpoint: typeof chatRead.$inferSelect) {
      if (!current()) {
        return;
      }
      await orm
        .insert(chatRead)
        .values(checkpoint)
        .onConflictDoUpdate({ target: chatRead.chatId, set: checkpoint });
    }

    let checkpoint = stored;
    if (stored?.messagedAt !== chat.messagedAt) {
      let batch = await page(null);
      const newest = batch.newest ?? stored?.newest ?? 0;
      while (current() && stored && batch.cursor !== null && batch.oldest > stored.newest) {
        batch = await page(batch.cursor);
      }
      checkpoint =
        stored && batch.oldest <= stored.newest
          ? { ...stored, newest, messagedAt: chat.messagedAt }
          : {
              chatId: chat.id,
              messagedAt: chat.messagedAt,
              newest,
              oldest: batch.oldest,
              cursor: batch.cursor,
            };
      await save(checkpoint);
    }
    while (current() && checkpoint && checkpoint.cursor !== null && checkpoint.oldest >= since) {
      const batch = await page(checkpoint.cursor);
      checkpoint = { ...checkpoint, oldest: batch.oldest, cursor: batch.cursor };
      await save(checkpoint);
    }
  }

  let next = 0;
  let read = 0;
  async function worker() {
    while (current() && next < chats.length) {
      const chat = chats[next++];
      try {
        await syncChat(chat);
      } catch (error) {
        if (!UNREADABLE.has(statusOf(error))) {
          throw error;
        }
      }
      progress(++read);
    }
  }
  await Promise.all(Array.from({ length: PARALLEL_CHATS }, worker));
  if (!current()) {
    return [];
  }
  return orm
    .select({ story: reply.story, start: reply.start, modeId: reply.modeId })
    .from(reply)
    .where(and(eq(reply.account, account), gte(reply.start, since)));
}
