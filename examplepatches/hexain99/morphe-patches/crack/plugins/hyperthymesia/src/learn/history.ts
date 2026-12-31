// A chat's selected history as the learner reads it: the stored messages in order, each with a
// position, its clean text, and a hash, grouped into turns. All of it is worked out from what
// Crack's API listed, and nothing here reads or stores.
//
// A turn is a reply and the messages that led up to it. The story's opening message answers no turn
// and has no parentTurnId, so it leads up to the first reply. Replies that answer the same turn share a
// parentTurnId: they are variants of one reply, and the list does not say which one is selected.
// Crack keeps variants only for the newest turn, so a turn counts as settled once a later message
// follows it, and of a settled turn's variants the newest listed is taken.
//
// A story event adds messages of its own, its direction among them. They tell the story but are neither
// the player's nor a reply, so they lead up to the reply after them, as the opening message does. Until
// a later message follows, a reroll of the reply before them can take them back, and they are left out.
//
// A fork's chat starts with the messages it copied, which keep their IDs and the chat they were
// first written in. Hashes leave that chat out, so a copied message hashes as it does where it is from.

import { isEventMessage, isReply } from '../../../lib/crack-chat.ts';

/** A stored message of Crack's, as far as the learner reads it. */
export interface StoredMessage {
  id: string;
  role: string;
  content: string;
  /** The chat the message was first written in, which differs from the open one for a message a fork copied. */
  origin: string;
  parentTurnId: string;
  /** Crack's status of the message, '' when it names none. */
  status: string;
  /** Names a story event's own message. */
  kind?: string;
}

/** A message of the selected history. */
export interface Line {
  /** Its place in the selected history, from 1. */
  pos: number;
  id: string;
  role: string;
  /** The chat the message was first written in. */
  origin: string;
  /** Whether it is a reply that completes a turn. */
  reply: boolean;
  /** The text without what this plugin added to it, with its Hangul composed (NFC). */
  text: string;
  hash: string;
}

/** The lines of one completed turn: what led up to the reply, then the reply. */
export interface CompletedTurn {
  lines: Array<Line>;
  /** Whether a later message follows, so the reply can no longer be replaced by a reroll. */
  settled: boolean;
}

/** A hash of a text, for telling whether it changed. Not for secrets. */
function hashText(text: string): string {
  let a = 0xde_ad_be_ef;
  let b = 0x41_c6_ce_57;
  for (let index = 0; index < text.length; index++) {
    const code = text.charCodeAt(index);
    a = Math.imul(a ^ code, 2_654_435_761);
    b = Math.imul(b ^ code, 1_597_334_677);
  }
  a = Math.imul(a ^ (a >>> 16), 2_246_822_507) ^ Math.imul(b ^ (b >>> 13), 3_266_489_909);
  b = Math.imul(b ^ (b >>> 16), 2_246_822_507) ^ Math.imul(a ^ (a >>> 13), 3_266_489_909);
  return (b >>> 0).toString(16).padStart(8, '0') + (a >>> 0).toString(16).padStart(8, '0');
}

/** Statuses under which a message is not finished. A message that names another, or none, is. */
const UNFINISHED = new Set(['generating', 'streaming', 'pending']);
/** Statuses of a reply that failed. Crack keeps one, without text, when the player goes on without a reroll. */
const FAILED = new Set(['failed', 'error']);

const hasFailed = (message: StoredMessage) => FAILED.has(message.status.toLowerCase());

const unfinishedAt = (messages: ReadonlyArray<StoredMessage>) =>
  messages.findIndex(
    (message) =>
      !hasFailed(message) &&
      ((!message.content.trim() && !isEventMessage(message)) ||
        UNFINISHED.has(message.status.toLowerCase())),
  );

/** Whether an unfinished message ends the selected history early, so what follows it is not known. */
export const cutShort = (messages: ReadonlyArray<StoredMessage>): boolean =>
  unfinishedAt(messages) >= 0;

/**
 * The selected history of messages listed oldest first. `typed` gives what the player typed for a
 * message that holds blocks the chat plugin added. Otherwise `additions` holds, by message ID, the
 * exact text earlier versions of this plugin recorded adding to a message, which is taken off its end. A message without text is a placeholder
 * of a reply being written and is left out, and so is everything after an unfinished one. Of a reply
 * that failed only the reply itself is left out. Of a story event's messages, those without text are
 * left out, and those no later message follows yet.
 */
export function selectHistory(
  messages: ReadonlyArray<StoredMessage>,
  additions: ReadonlyMap<string, string>,
  typed: (id: string, content: string) => string | undefined = () => undefined,
): Array<Line> {
  const unfinished = unfinishedAt(messages);
  const finished = (unfinished < 0 ? messages : messages.slice(0, unfinished)).filter(
    (message) => !hasFailed(message),
  );
  const selected = finished.filter((message, index) => {
    const later = finished.slice(index + 1);
    return isEventMessage(message)
      ? !!message.content.trim() && later.some((each) => !isEventMessage(each))
      : !isReply(message) ||
          !later.some((each) => isReply(each) && each.parentTurnId === message.parentTurnId);
  });
  return selected.map((message, index) => {
    const addition = additions.get(message.id);
    const text = (
      typed(message.id, message.content) ??
      (addition && message.content.endsWith(addition)
        ? message.content.slice(0, -addition.length)
        : message.content)
    ).normalize('NFC');
    return {
      pos: index + 1,
      id: message.id,
      role: message.role,
      origin: message.origin,
      reply: isReply(message),
      text,
      hash: hashText(`${message.id}\n${message.role}\n${text}`),
    };
  });
}

/** The completed turns of a selected history, oldest first. Messages after the last reply belong to no turn yet. */
export function completedTurns(lines: ReadonlyArray<Line>): Array<CompletedTurn> {
  const turns: Array<CompletedTurn> = [];
  let open: Array<Line> = [];
  lines.forEach((line, index) => {
    open.push(line);
    if (!line.reply) {
      return;
    }
    turns.push({ lines: open, settled: index < lines.length - 1 });
    open = [];
  });
  return turns;
}

/** The hash of everything learned through a batch: the hash before it, and the batch's lines. */
export const chainHash = (before: string, lines: ReadonlyArray<Line>): string =>
  hashText([before, ...lines.map((line) => line.hash)].join('\n'));

/**
 * A learned batch of a room's chain: its checkpoint, how far it reached, and the hash of everything
 * learned through it. A restart is the checkpoint that took out what deleted messages supported: its
 * hash is of the history as it reads without them, and batches before it no longer count.
 */
export interface LearnedBatch {
  checkpoint: number;
  through: number;
  hash: string;
  /** How many messages at the chat's start no request read for how the characters speak. */
  unread: number;
  restart?: boolean;
}

/** How far learned batches match a selected history. */
export interface Coverage {
  /** The last position covered, and the hash to continue from. */
  through: number;
  hash: string;
  /** How many messages at the start no request read for how the characters speak: they were learned before that was kept, and no review has read them since. */
  unread: number;
  /** The last batch that matches, or null when none does. */
  checkpoint: number | null;
  /** Whether every batch matches. */
  whole: boolean;
}

/**
 * How far batches learned from some chat, oldest first, match this selected history up to `limit`:
 * the batches before the first one that reaches past the limit or read a message that is not
 * here with the same ID, role, and clean text, counted from the newest restart that matches. For
 * the chat's own batches, one that does not match means a message it read was edited, deleted, or
 * replaced since.
 */
export function coverage(
  lines: ReadonlyArray<Line>,
  learned: ReadonlyArray<LearnedBatch>,
  limit = lines.length,
): Coverage {
  let through = 0;
  let hash = '';
  let unread = 0;
  let checkpoint: number | null = null;
  const restarted = (batch: LearnedBatch) =>
    batch.restart &&
    batch.through <= limit &&
    chainHash('', lines.slice(0, batch.through)) === batch.hash;
  let start = learned.length;
  while (start > 0 && !restarted(learned[start - 1])) {
    start--;
  }
  for (const batch of learned.slice(Math.max(0, start - 1))) {
    if (batch.through > limit) {
      return { through, hash, unread, checkpoint, whole: false };
    }
    const next = batch.restart
      ? chainHash('', lines.slice(0, batch.through))
      : chainHash(hash, lines.slice(through, batch.through));
    if (next !== batch.hash) {
      return { through, hash, unread, checkpoint, whole: false };
    }
    ({ through, unread, checkpoint } = batch);
    hash = next;
  }
  return { through, hash, unread, checkpoint, whole: true };
}

/**
 * How many messages at the start of a selected history a fork copied: those first written in
 * another chat. The last of them is the fork's cutoff. Null when a copied message follows one
 * written here, which no fork does, so nothing about the chat's start is taken as known.
 */
export function copiedPrefix(lines: ReadonlyArray<Line>, chatId: string): number | null {
  const own = lines.findIndex((line) => line.origin === chatId);
  const copied = own < 0 ? lines.length : own;
  return lines.slice(copied).some((line) => line.origin !== chatId) ? null : copied;
}
