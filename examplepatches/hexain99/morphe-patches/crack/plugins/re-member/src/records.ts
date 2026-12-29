// What the plugin keeps of a chat between starts of the app: where its summaries have come to, the
// updates of Crack's that the app saw, and what the cards last replaced read before.
import * as v from 'valibot';
import type { StoredDocuments } from '../../lib/documents.ts';
import { CARD_TYPES } from './summary.ts';

const writtenSchema = v.object({ title: v.string(), summary: v.string() });
const checkpointSchema = v.union([
  v.object({ after: v.string() }),
  v.object({ start: v.literal(true) }),
]);
const backupSchema = v.object({
  at: v.number(),
  cards: v.array(
    v.object({
      type: v.picklist(CARD_TYPES),
      id: v.string(),
      before: writtenSchema,
      after: writtenSchema,
    }),
  ),
  previous: v.nullable(checkpointSchema),
  next: checkpointSchema,
  /** 'pending' from before the first card is written until all are read back. */
  phase: v.picklist(['pending', 'complete', 'restored']),
});
export type Backup = v.InferOutput<typeof backupSchema>;

const recordSchema = v.object({
  checkpoint: v.nullable(checkpointSchema),
  /** The turns whose replies came with an update of Crack's, newest first. */
  updates: v.array(v.string()),
  backup: v.optional(backupSchema),
});
export type ChatRecord = Readonly<v.InferOutput<typeof recordSchema>>;

export type Records = ReturnType<typeof createRecords>;

interface Entry {
  /** The record as it is stored, once it is read. */
  stored?: ChatRecord;
  /** Settles once the reads and changes asked for so far are done. */
  last: Promise<unknown>;
}

/**
 * The records of every chat. A chat's reads and changes run one after another, and a change is seen
 * only once it is stored. `onRecord` is told a chat's record when it is read and each time a change
 * of it is stored.
 */
export function createRecords(
  documents: Pick<StoredDocuments, 'read' | 'write'>,
  onRecord: (chatId: string, record: ChatRecord) => void,
) {
  const entries = new Map<string, Entry>();

  /** Runs work on the chat's record after the work before it, whether or not that failed. */
  function inTurn<T>(chatId: string, work: (entry: Entry) => Promise<T>): Promise<T> {
    const entry = entries.get(chatId) ?? { last: Promise.resolve() };
    entries.set(chatId, entry);
    const done = entry.last.then(() => work(entry));
    entry.last = done.catch(() => {});
    return done;
  }
  async function load(chatId: string, entry: Entry): Promise<ChatRecord> {
    if (!entry.stored) {
      const text = await documents.read(`chat:${chatId}`);
      entry.stored = text
        ? v.parse(recordSchema, JSON.parse(text))
        : { checkpoint: null, updates: [] };
      onRecord(chatId, entry.stored);
    }
    return entry.stored;
  }

  return {
    read: (chatId: string): Promise<ChatRecord> => inTurn(chatId, (entry) => load(chatId, entry)),
    /** Stores what `change` makes of the chat's latest record. Rejects, with nothing changed, when that fails. */
    change: (chatId: string, change: (record: ChatRecord) => Partial<ChatRecord>): Promise<void> =>
      inTurn(chatId, async (entry) => {
        const record = await load(chatId, entry);
        const changed = { ...record, ...change(record) };
        await documents.write(`chat:${chatId}`, JSON.stringify(changed));
        entry.stored = changed;
        onRecord(chatId, changed);
      }),
  };
}
