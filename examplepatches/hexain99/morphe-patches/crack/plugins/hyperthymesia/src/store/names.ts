// What the rooms' chats are called (schema.ts, `chat_name`), kept because Crack cannot name a chat
// that was deleted. Crack is asked when a room's memories change and when the player lists the rooms.
import { eq } from 'drizzle-orm/sql';
import { chatName } from '../schema.ts';
import type { Orm } from '../../../lib/database.ts';

export interface ChatNames {
  /** The names kept, by chat ID. */
  all(): Promise<Map<string, string>>;
  /**
   * Asks Crack for the chat's name and keeps it. Resolves to it, '' for a chat without one, or to
   * null when Crack has no such chat, whose name stays as it was kept. Rejects when Crack did not say.
   */
  ask(chatId: string): Promise<string | null>;
  forget(chatId: string): Promise<void>;
}

export function createChatNames(
  orm: Orm,
  ready: Promise<void>,
  listedName: (chatId: string) => Promise<string | null>,
): ChatNames {
  return {
    async all() {
      await ready;
      const rows = await orm.select().from(chatName);
      return new Map(rows.map((row) => [row.chatId, row.name]));
    },
    async ask(chatId) {
      const name = await listedName(chatId);
      if (name) {
        await ready;
        await orm
          .insert(chatName)
          .values({ chatId, name })
          .onConflictDoUpdate({ target: chatName.chatId, set: { name } });
      }
      return name;
    },
    async forget(chatId) {
      await ready;
      await orm.delete(chatName).where(eq(chatName.chatId, chatId));
    },
  };
}
