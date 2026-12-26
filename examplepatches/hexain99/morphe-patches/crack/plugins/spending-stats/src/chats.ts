// The account's story chats, kept in the plugin's database. Crack lists the pinned ones, then the
// others, last used first. A visit reads the top of the list down to where the last one began, and
// a longer period goes on from where the list was left.
import { eq, sql } from 'drizzle-orm/sql';
import type { Orm } from '../../lib/database.ts';
import type { SpendingApi, StoryChat } from './api.ts';
import { chat, chatList } from './schema.ts';

type Listed = Omit<typeof chatList.$inferSelect, 'account'>;

/** Reads the chats used since a time, asking Crack only for what this visit has not covered. */
export function openChats(api: SpendingApi, orm: Orm, account: string) {
  /** What is stored, once this visit has read the top of the list. */
  let listed: Listed | undefined;

  async function save(chats: ReadonlyArray<StoryChat>, next: Listed) {
    const mark = orm
      .insert(chatList)
      .values({ account, ...next })
      .onConflictDoUpdate({ target: chatList.account, set: next });
    const rows = chats.map(({ pinned: _, ...row }) => ({ ...row, account }));
    if (!rows.length) {
      await mark;
      return;
    }
    const keep = orm
      .insert(chat)
      .values(rows)
      .onConflictDoUpdate({
        target: chat.id,
        set: {
          storyId: sql`excluded.story_id`,
          story: sql`excluded.story`,
          messagedAt: sql`excluded.messaged_at`,
        },
      });
    await orm.batch([keep, mark]);
  }

  /** Reads the top: down to the newest chat stored, or the first page with one that is not pinned. */
  async function readTop(isCurrent: () => boolean): Promise<Listed | undefined> {
    const stored = await orm.select().from(chatList).where(eq(chatList.account, account)).get();
    const read: Array<StoryChat> = [];
    let times: Array<number>;
    let cursor: string | null = null;
    do {
      const page = await api.chats(cursor);
      if (!isCurrent()) {
        return undefined;
      }
      read.push(...page.chats);
      times = read.filter(({ pinned }) => !pinned).map(({ messagedAt }) => Date.parse(messagedAt));
      ({ cursor } = page);
    } while (cursor !== null && !times.some((at) => !stored || at < stored.newest));

    // Kept only together: chats missing between these and the stored ones would never be read.
    const newest = times.length ? times[0] : 0;
    const next = stored
      ? { newest: Math.max(newest, stored.newest), oldest: stored.oldest, cursor: stored.cursor }
      : { newest, oldest: times.length ? times[times.length - 1] : 0, cursor };
    await save(read, next);
    return next;
  }

  return async (start: number, isCurrent: () => boolean) => {
    if (!listed) {
      const top = await readTop(isCurrent);
      listed ??= top;
    }
    while (isCurrent() && listed && listed.cursor !== null && listed.oldest >= start) {
      const { chats, cursor } = await api.chats(listed.cursor);
      if (!isCurrent()) {
        break;
      }
      const oldest = chats.length ? Date.parse(chats[chats.length - 1].messagedAt) : listed.oldest;
      const next: Listed = { ...listed, oldest, cursor };
      await save(chats, next);
      listed = next;
    }
    const rows = await orm.select().from(chat).where(eq(chat.account, account));
    return rows.filter(({ messagedAt }) => Date.parse(messagedAt) >= start);
  };
}
