// The record of what the newest reply to each message was written with (schema.ts, `delivery`): the
// exact addition the message was sent or rerolled with, under the room that was open and the stored
// message's ID, and whether the message was edited back since.
// Later steps read it to tell a reminder this plugin added from text the player wrote.
import { and, eq, ne } from 'drizzle-orm/sql';
import { delivery, type DeliveryState } from '../schema.ts';
import type { Orm } from '../../../lib/database.ts';

import { errorMessage, isRecord } from '../../../lib/util.ts';

/** Why an automatic reminder was recalled, as a record keeps it: a linking entry by its title. */
export type Reason =
  | { by: 'words' | 'reply'; words: readonly string[] }
  | { by: 'link'; from: { title: string } }
  | { by: 'meaning' }
  | { by: 'repair' };

/**
 * A reminder a message went out with: its entry, and whether the player picked it. Records older
 * than rerolls hold no node ID; older than the pill's dialog, no revision, sentence, or reason.
 */
export interface Reminder {
  nodeId?: string;
  revision?: number;
  title: string;
  origin: 'manual' | 'auto';
  /** The sentence it added to the message. */
  statement?: string;
  why?: Reason;
}

function parseReason(value: unknown): Reason | undefined {
  if (!isRecord(value)) return undefined;
  if (value.by === 'meaning' || value.by === 'repair') return { by: value.by };
  if ((value.by === 'words' || value.by === 'reply') && Array.isArray(value.words))
    return {
      by: value.by,
      words: value.words.filter((word): word is string => typeof word === 'string'),
    };
  if (value.by === 'link' && isRecord(value.from) && typeof value.from.title === 'string')
    return { by: 'link', from: { title: value.from.title } };
  return undefined;
}

export interface DeliveryRecord {
  chatId: string;
  messageId: string;
  addition: string;
  state: DeliveryState;
  reminders: readonly Reminder[];
  /** The node IDs of the entries the player took out while editing the message. */
  excluded: readonly string[];
}

export interface DeliveryLog {
  /** The newest reply to the stored message is written with the addition, made of the reminders. Replaces what was recorded. */
  sent(
    chatId: string,
    messageId: string,
    addition: string,
    reminders: readonly Reminder[],
  ): Promise<void>;
  /** The stored message was edited back to what the player typed. */
  cleaned(chatId: string, messageId: string): Promise<void>;
  /**
   * Crack stored the player's edit of the message, confirmed with these reminders and without the
   * entries of `excluded`: they replace what the record held. A message without a record gets one
   * that holds no addition.
   */
  edited(
    chatId: string,
    messageId: string,
    reminders: readonly Reminder[],
    excluded: readonly string[],
  ): Promise<void>;
  /** The newest reply to the stored message is written without reminders. What the player took out of it stays. */
  forget(chatId: string, messageId: string): Promise<void>;
  /** What is recorded for the message, or undefined. */
  record(chatId: string, messageId: string): Promise<DeliveryRecord | undefined>;
  /** The room's records, in no order. */
  of(chatId: string): Promise<DeliveryRecord[]>;
  /** The room's messages show: reads into memory what they went out with, once. */
  open(chatId: string): void;
  /** What the message went out with, from memory: the same list until it changes, or undefined when nothing is known. */
  reminders(chatId: string, messageId: string): readonly Reminder[] | undefined;
  onChange(listener: () => void): () => void;
}

function parseExcluded(json: string): string[] {
  try {
    const list: unknown = JSON.parse(json);
    return Array.isArray(list)
      ? list.filter((item): item is string => typeof item === 'string')
      : [];
  } catch {
    return [];
  }
}

function parseReminders(json: string): Reminder[] {
  try {
    const list: unknown = JSON.parse(json);
    if (!Array.isArray(list)) return [];
    return list.flatMap((item: unknown): Reminder[] => {
      if (!isRecord(item) || typeof item.title !== 'string') return [];
      const why = parseReason(item.why);
      return [
        {
          ...(typeof item.nodeId === 'string' ? { nodeId: item.nodeId } : {}),
          ...(typeof item.revision === 'number' ? { revision: item.revision } : {}),
          title: item.title,
          origin: item.origin === 'manual' ? 'manual' : 'auto',
          ...(typeof item.statement === 'string' ? { statement: item.statement } : {}),
          ...(why ? { why } : {}),
        },
      ];
    });
  } catch {
    return [];
  }
}

/** `ready` resolves once the database can be used. */
export function createDeliveryLog(
  orm: Orm,
  ready: Promise<void>,
  warn: (message: string) => void,
): DeliveryLog {
  /** Per room, what its messages went out with. A room is in it once it was opened. */
  const rooms = new Map<string, Map<string, readonly Reminder[]>>();
  const listeners = new Set<() => void>();

  async function of(chatId: string): Promise<DeliveryRecord[]> {
    await ready;
    const rows = await orm.select().from(delivery).where(eq(delivery.chatId, chatId));
    return rows.map((row) => ({
      ...row,
      reminders: parseReminders(row.reminders),
      excluded: parseExcluded(row.excluded),
    }));
  }

  async function record(chatId: string, messageId: string): Promise<DeliveryRecord | undefined> {
    await ready;
    const rows = await orm
      .select()
      .from(delivery)
      .where(and(eq(delivery.chatId, chatId), eq(delivery.messageId, messageId)));
    if (!rows.length) return undefined;
    const [row] = rows;
    return {
      ...row,
      reminders: parseReminders(row.reminders),
      excluded: parseExcluded(row.excluded),
    };
  }

  return {
    async sent(chatId, messageId, addition, reminders) {
      rooms.get(chatId)?.set(messageId, reminders);
      listeners.forEach((listener) => listener());
      await ready;
      await orm
        .insert(delivery)
        .values({
          chatId,
          messageId,
          addition,
          state: 'sent',
          reminders: JSON.stringify(reminders),
        })
        .onConflictDoUpdate({
          target: [delivery.chatId, delivery.messageId],
          set: { addition, state: 'sent', reminders: JSON.stringify(reminders) },
        });
    },
    async forget(chatId, messageId) {
      if (rooms.get(chatId)?.delete(messageId)) listeners.forEach((listener) => listener());
      await ready;
      const row = and(eq(delivery.chatId, chatId), eq(delivery.messageId, messageId));
      await orm
        .update(delivery)
        .set({ addition: '', state: 'cleaned', reminders: '[]' })
        .where(and(row, ne(delivery.excluded, '[]')));
      await orm.delete(delivery).where(and(row, eq(delivery.excluded, '[]')));
    },
    async edited(chatId, messageId, reminders, excluded) {
      const held = await record(chatId, messageId);
      if (!held && !reminders.length && !excluded.length) return;
      const changed = { reminders: JSON.stringify(reminders), excluded: JSON.stringify(excluded) };
      if (held)
        await orm
          .update(delivery)
          .set(changed)
          .where(and(eq(delivery.chatId, chatId), eq(delivery.messageId, messageId)));
      else
        await orm
          .insert(delivery)
          .values({ chatId, messageId, addition: '', state: 'cleaned', ...changed });
      rooms.get(chatId)?.set(messageId, reminders);
      listeners.forEach((listener) => listener());
    },
    record,
    async cleaned(chatId, messageId) {
      await ready;
      await orm
        .update(delivery)
        .set({ state: 'cleaned' })
        .where(and(eq(delivery.chatId, chatId), eq(delivery.messageId, messageId)));
    },
    of,
    open(chatId) {
      if (rooms.has(chatId)) return;
      const held = new Map<string, readonly Reminder[]>();
      rooms.set(chatId, held);
      of(chatId).then(
        (records) => {
          records.forEach(
            (record) => held.has(record.messageId) || held.set(record.messageId, record.reminders),
          );
          listeners.forEach((listener) => listener());
        },
        (error: unknown) => {
          rooms.delete(chatId);
          warn(`Cannot read what the messages of a chat were sent with: ${errorMessage(error)}`);
        },
      );
    },
    reminders: (chatId, messageId) => rooms.get(chatId)?.get(messageId),
    onChange(listener) {
      listeners.add(listener);
      return () => listeners.delete(listener);
    },
  };
}
