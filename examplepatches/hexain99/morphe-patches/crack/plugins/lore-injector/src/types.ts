// The injector's data, in the shapes the userscript stores them, so a backup moves between the two
// unchanged.

import type { ChatKind } from '../../lib/chat-screen.ts';
import type { EntryDraft } from './core/read-entry.ts';

// A lore entry and its parts are described by their readers.
export type {
  ArcPhase,
  CallChange,
  CallTerm,
  EntryDraft,
  EventTime,
  HistoryEvent,
  LoreEntry,
  NewLoreEntry,
  RankComponents,
  SummaryLevels,
  TemporalDecision,
} from './core/read-entry.ts';

export interface Pack {
  name: string;
  entryCount: number;
  project?: string;
}

export interface EmbeddingRow {
  id: number;
  entryId: number;
  /** Which text of the entry the vector is of. Rows from before conditions were embedded have none. */
  field?: 'summary' | 'condition';
  packName?: string;
  entryUpdatedAt?: number;
  updatedAt?: number;
  model?: string;
  sourceHash?: string;
  hash?: string;
  schemaVersion?: number;
  taskType?: string;
  vector: Array<number>;
}

export interface WorkingMemoryRow {
  /** The chat key. The userscript keyed this table by page URL, hence the name. */
  url: string;
  scene?: string;
  emotion?: string;
  activeChars?: Array<string>;
  lastAction?: string;
  turn?: number;
  updatedAt?: number;
}

export interface EncounterRow {
  id: number;
  /** Rows from before encounters were per chat have none. */
  chatKey?: string;
  char1: string;
  char2: string;
  firstMetTurn?: number;
  lastSeenTurn?: number;
  turnApprox?: number;
  totalEncounters?: number;
  timestamp?: number;
  lastSeenAt?: number;
  // Kept for the userscript, which has these columns and leaves them empty too.
  location?: string;
  introducer?: string;
  impressions?: Record<string, string>;
}

export interface EntryVersionRow {
  id: number;
  entryId: number;
  ts: number;
  turn: number;
  reason: string;
  /** The entry without its ID, or null once it is gzipped. One from a backup may lack fields. */
  snapshot: EntryDraft | null;
  snapshotGzip?: string;
  snapshotEncoding?: string;
}

export interface SnapshotRow {
  id: number;
  packName: string;
  timestamp: number;
  label: string;
  type: string;
  /** The pack's entries without their IDs, or null once they are gzipped. Ones from a backup may lack fields. */
  data: Array<EntryDraft> | null;
  itemCount?: number;
  dataGzip?: string;
  dataEncoding?: string;
}

/** A map with one value per chat, by chat key. */
export type ChatMap<T> = Partial<Record<string, T>>;

/** What a model call cost, as the log shows it. */
export interface CallCost {
  inTok?: number;
  outTok?: number;
  /** Null when the model's price is not known. */
  usd?: number | null;
  unknown?: boolean;
  estimated?: boolean;
  /** The call was asked twice, and this is both together. */
  repairRetry?: boolean;
  /** Some of the calls counted here have no known price. */
  hasUnknown?: boolean;
  /** The cost of a whole-chat extraction: every call of the run together. */
  isBatchAggregate?: boolean;
}

/** One line of a chat's extraction log. */
export interface ExtLogItem {
  time: string;
  count: number;
  msgs: number;
  isManual: boolean;
  status?: string;
  error?: string;
  api?: { status: number; error: string | null; retries: number } | null;
  model?: string;
  elapsedMs?: number;
  cost?: CallCost | null;
}

/** One line of a chat's refiner log: a reply that passed, was corrected, or could not be checked. */
export interface RefLogItem {
  /** Tells the lines of a log apart, as the userscript's has it. */
  _id?: string;
  time: string;
  /** The reply as the story wrote it. */
  original: string;
  /** "PASS", "Refined", or what went wrong. */
  result: string;
  isPass?: boolean;
  isError?: boolean;
  /** The corrected reply, applied or not. */
  refined?: string;
  reason?: string;
  api?: { status: number; error: string | null; retries: number } | null;
  model?: string;
  elapsedMs?: number;
  cost?: CallCost | null;
}

/**
 * One line of a chat's injection log: an injection, or a note on why there was none. Beyond the
 * fields the log screen shows, a line carries diagnostics that differ by kind.
 */
export interface InjLogItem {
  time: string;
  turn: number;
  matched: Array<string>;
  count: number;
  note?: string;
  reason?: string;
  totalChars?: number;
  maxChars?: number;
  userInputChars?: number;
  injectedChars?: number;
  [detail: string]: unknown;
}

/** One message of a chat log, oldest first in a list. */
export interface ChatMessage {
  role: string;
  message: string;
}

export interface ChatRef {
  chatId: string;
  kind: ChatKind;
}

/** The key that per-chat state is stored under, the same one the userscript uses. */
export function chatKeyOf(chatId: string): string {
  return `chat:${chatId}`;
}
