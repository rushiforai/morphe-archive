// The stored messages that hold blocks: for each, what the player typed, the blocks it holds in the
// order of their texts, and the message as Crack last stored it. Everything that is done to a
// message after it went out is done here, from this record and never by searching the text:
//
// - A block leaves when its plugin said it would: at the first piece of the reply, or after a
//   number of the player's later messages. The message is written again from what the player typed
//   and the blocks that stay, so each block leaves in its own time and takes nothing else with it.
// - A reroll or an autoPlay names no message, and Crack writes the new reply from the stored
//   history. So before one goes out, the plugins that add to rerolls are asked again for the
//   message it answers, and their new blocks take the place of their old ones. The blocks of the
//   other plugins stay as they are, and a reroll counts as no turn.
// - A reply of the story has room for far more than a message, so a plugin can have the chat's last
//   replies hold its text for the message going out, or the reply before a message for a reroll.
//   That text is a block of the reply's record, whose `original` is the reply as the story wrote
//   it, and leaves with the first piece of the next reply.
// - Other plugins ask what the player typed for a stored message, and the chat's screen what to
//   show in place of a message whose block leaves with the reply (shown.tsx). The screen gets an
//   edited message's new text only after the record has changed, and a read of the chat that began
//   before the edit brings the old one back, so the old text is kept until the player's next message.
//
// Crack says that a message is stored, that its reply has started, and that its reply is written
// in any order, and names the message only in the first. So each message that goes out is followed
// as an exchange, from `sending` until it is over:
//
//   reply:  awaited --chunk--> started --replied--> finished      (or awaited --replied--> finished)
//   stored: no --stored--> yes
//
// A reply that fails counts as finished, and so does one the player stops before it starts, of which
// Crack says nothing more.
//
// The blocks that leave with the reply are taken out as soon as the exchange is both stored and
// has a reply started or finished, whichever comes last. A piece of a reply or a finished reply
// also takes them out of every message of its chat that is stored by then, whichever exchange it
// belongs to: so does a reroll's reply, or one after a restart. A reply so takes no block out of a
// message that is stored only after it, unless it is counted as that message's.
//
// Nothing says which message a reply answers, so that count is a guess: a reply is the chat's
// oldest open exchange's whose reply is not finished. An exchange is open until it is stored and
// its reply finished, or Crack refused its message. One also stops being open, and so is counted
// no more replies, when a message that went out after it is stored, so that a message Crack never
// stored or a reply that never finished does not take the replies of every message after it. It
// is still stored in its own time, in whatever order Crack stores the two, and then loses its
// blocks at once if a reply was counted as its own, and with the chat's next reply or turn if not.
//
// A branch of a chat copies its messages under the same IDs, and from then on the two are edited
// apart. So a record is of a message in one chat: what happens in a branch leaves the record of the
// chat it was made from alone, and the other way around. When Crack makes a branch, it gets copies
// of the records whose blocks are still to leave, and takes them out by its own replies and turns.
// Crack does not say which messages it copied, so a copied record can be of a message the branch
// lacks, and goes like that of a deleted one. A branch made outside this app has no records: a
// reroll in it of a message that still reads as another chat's record starts from a copy of that.
//
// A message is edited only while Crack still stores it as recorded. One the player changed or
// deleted is the player's from then on, and its record is dropped. Crack may have stored an edit
// that failed, when only its answer was lost, so the record keeps what the edit wrote too, until the
// message is read again and says which of the two it is. One whose blocks could not be
// taken out in a few turns of its chat is left as it is, and its record kept, so what it holds is still
// known. However often it fails within one turn, as while the connection is gone, counts once. Edits of one message run one after another. The records are stored, so a block is still taken out after the app restarts, and
// whether its plugin is switched on or even running does not matter for that.
import type { AbortSignalLike } from '@azure/abort-controller';
import { REPLY_LIMIT } from './api.ts';
import type { Addition, Block, Draft, Receipt, Room, Snapshot } from './api.ts';
import { assemble, SEPARATOR } from './compose.ts';
import type { Answering, Plan } from './coordinator.ts';
import { isEventMessage, lastOfPlayer } from '../../lib/crack-chat.ts';
import { errorMessage } from '../../lib/util.ts';

/** How many records are kept at most. The oldest go first: their blocks stay in their messages. */
const KEPT = 300;
/** In how many of its chat's turns taking a block out may fail before its message is left as it is. */
const ATTEMPTS = 5;
/** The turns of a block that a reply holds for a message not stored yet, which counts as a turn once it is. */
const AHEAD = -1;
const UNHELD = '직전 답변에 넣지 못했습니다.';
const TOO_LATE = '제때 넣지 못했습니다.';
const NO_ROOM = '직전 답변에 넣을 공간이 부족합니다.';
const NO_RECORDS = '메시지 기록을 읽지 못했습니다.';

type Cleanup = Snapshot['cleanup'];

/** A block a stored message holds. */
export interface Held {
  pluginId: string;
  position: 'before' | 'after';
  text: string;
  cleanup: Cleanup;
  /** How many messages the player sent in the chat since. Below 0 while a reply holds the block for a message not stored yet. */
  turns: number;
}

/** One message of one chat. Its ID alone does not name it: a branch copies messages with their IDs. */
export interface MessageRef {
  room: Room;
  messageId: string;
}

/** A message as Crack stores it. */
interface Written {
  /** In the order their texts appear in the message. */
  blocks: ReadonlyArray<Held>;
  text: string;
}

/** `blocks` and `text` are the message as Crack is last known to have stored it. */
export interface Tracked extends MessageRef, Written {
  /** What the player typed, or the story wrote. */
  original: string;
  /** What the last edit wrote when it failed, which Crack may have stored all the same. */
  tried: Written | null;
  /** In how many of the chat's turns taking a block out has failed since the last edit Crack took. */
  attempts: number;
}

/** The records as the plugin's database holds them. */
export interface RecordStore {
  /** The records, from the oldest. */
  read(): Promise<ReadonlyArray<Tracked>>;
  /**
   * Takes away the records of the messages `removed` names, then stores `put`: a message's first
   * record as the newest, and a later one in the place of the one before it.
   */
  write(put: ReadonlyArray<Tracked>, removed: ReadonlyArray<MessageRef>): Promise<void>;
}

/** What went wrong with a plugin's block in a stored message. */
export type Outcome = 'stuck' | 'unadded';

export interface MessagesDeps {
  store: RecordStore;
  /** The stored message as it is now, or null when the chat does not hold it. Rejects when it cannot be read. */
  read(room: Room, messageId: string): Promise<{ content: string } | null>;
  /** Replaces a stored message's text, which starts no reply. */
  edit(
    room: Room,
    messageId: string,
    text: string,
  ): Promise<{ ok: boolean; status: number; error?: string }>;
  /** Shows a message's new text in the chat's screen. */
  show(room: Room, messageId: string, content: string): void;
  /** The chat's newest messages, oldest first. */
  recent(
    room: Room,
  ): Promise<ReadonlyArray<{ id: string; role: string; content: string; kind?: string }>>;
  /** The plugins switched on in the room that add to the message a reroll or an autoPlay answers. */
  rerolling(room: Room, by: 'reroll' | 'autoPlay'): ReadonlyArray<string>;
  /** The plan `asked` make for a reroll's draft, for a message that already reads `base`, as it may be written now. */
  plan(draft: Answering, base: string, asked: ReadonlyArray<string>): Promise<Plan>;
  /** Tells a plugin what went wrong with its block. */
  tell(pluginId: string, event: { room: Room; messageId: string; what: Outcome }): void;
  warn(message: string): void;
}

/** A message of the player's that went out: whether Crack has stored it, and how far the reply counted as its own has come. */
export interface Exchange {
  readonly room: Room;
  /** Whether Crack has stored the message. */
  stored: boolean;
  reply: 'awaited' | 'started' | 'finished';
}

/** What a message that went out holds. */
export interface Sent {
  /** What the player typed. */
  original: string;
  composition: NonNullable<Plan['composition']>;
  cleanup: Plan['cleanup'];
}

/** What a plugin has a reply hold in at most `maxLength`, or null when nothing fits. */
export type Write = (maxLength: number) => string | null;

export interface Messages {
  /** A message of the player's is going out in the chat. Returns the exchange it starts. */
  sending(room: Room): Exchange;
  /**
   * Has replies of the chat hold a plugin's text for the message about to go out. When one cannot be
   * edited or `signal` aborts, takes the text out of the others and rejects with a reason for the player.
   */
  addToReplies(
    pluginId: string,
    room: Room,
    additions: ReadonlyArray<Addition>,
    signal: AbortSignalLike,
  ): Promise<void>;
  /**
   * `addToReplies` for the one reply the draft's message answers: for a message going out
   * `prevMessageId` or the chat's newest message, and for a reroll the one before its message.
   * Resolves to whether the reply holds the text: false only when there is no such reply or no space
   * in it, and it holds nothing of the plugin. Rejects when it may hold something, or that is not known.
   */
  addToReplyBefore(
    pluginId: string,
    draft: Answering,
    write: Write,
    signal: AbortSignalLike,
  ): Promise<boolean>;
  /** How long a text the reply before the draft's message may be given, when the blocks of `replaced` leave it. 0 without such a reply. */
  spaceInReplyBefore(draft: Draft, replaced: ReadonlyArray<string>): Promise<number>;
  /** Crack refused the exchange's message, or never stored it. */
  refused(exchange: Exchange): void;
  /** Crack stored a message of the player's. Every stored message counts as a turn of its chat. */
  turn(room: Room, messageId: string): void;
  /** Crack stored the exchange's message as `content`. `sent` is what it holds, when it went out with blocks. */
  stored(exchange: Exchange, messageId: string, content: string, sent: Sent | undefined): void;
  /** A piece of a reply that has text arrived. */
  chunk(room: Room): void;
  /** A reply has finished, or failed. */
  replied(room: Room): void;
  /** The player stopped a reply. One that had started still finishes, and one that had not never will. */
  stopped(room: Room): void;
  /** Crack let the player into the chat, and tells from here on what happens in it. */
  entered(room: Room): void;
  /** Crack made the chat `branch` with the messages of the room up to one of them. */
  branched(room: Room, branch: string): void;
  /**
   * A reroll or an autoPlay is going out. Resolves when it may go out, once the message it answers
   * holds what the new reply should be given. Null when it may go out at once. Neither throws nor
   * rejects.
   */
  reroll(room: Room, by: 'reroll' | 'autoPlay'): Promise<void> | null;
  /** Crack took the reroll or autoPlay that `reroll` was asked about, or refused it. */
  rerolled(room: Room, accepted: boolean): void;
  /** What the player typed for the chat's stored message and whose blocks it holds, when `content` is the message as recorded. */
  holds(
    room: Room,
    messageId: string,
    content: string,
  ): { typed: string; plugins: ReadonlyArray<string> } | undefined;
  /**
   * What the player typed for the chat's message, also for one a branch copied that still reads as
   * the record of another chat, and for the text a read brings that began before blocks were taken out.
   */
  typed(room: Room, messageId: string, content: string): string | undefined;
  /**
   * What the chat shows in place of `content` for a message whose block leaves with the reply: the
   * message without such blocks, also while the chat still has the text from before they were taken
   * out. Undefined for any other text, and once taking them out has failed, so what stays in the
   * message shows.
   */
  shown(room: Room, messageId: string, content: string): string | undefined;
  /** Calls back with the room of a record that changed. Returns the undo. */
  onChange(listener: (room: Room) => void): () => void;
}

const keyOf = (room: Room) => `${room.kind}:${room.chatId}`;
const refKey = ({ room, messageId }: MessageRef) => `${keyOf(room)}:${messageId}`;
const same = (a: string, b: string) => a.trim() === b.trim();
/** The message the text makes with the blocks, trimmed as Crack's server stores it, or the text as typed without any. */
const render = (original: string, blocks: ReadonlyArray<Held>) =>
  blocks.length ? assembled(original, blocks).trim() : original;
const assembled = (original: string, blocks: ReadonlyArray<Held>) =>
  assemble(
    original,
    blocks.map(({ pluginId, position, text }) => ({
      id: pluginId,
      position,
      block: { text, chips: [] },
    })),
  );
const withReply = (block: Held) => block.cleanup === 'firstChunk';
/** The message without the blocks that leave with the reply, which the chat never shows. */
const visible = (original: string, blocks: ReadonlyArray<Held>) =>
  render(
    original,
    blocks.filter((block) => !withReply(block)),
  );
/** How long a text the reply takes next to the blocks. */
const spaceIn = (original: string, blocks: ReadonlyArray<Held>) =>
  REPLY_LIMIT - render(original, blocks).length - SEPARATOR.length;
const expired = ({ cleanup, turns }: Held) =>
  typeof cleanup === 'object' && turns >= cleanup.afterTurns;
const ahead = (block: Held) => block.turns < 0;
/** Whether the block should be gone by the player's latest message: a reply that never started leaves its blocks to it. */
const overdue = (block: Held) => expired(block) || (withReply(block) && block.turns > 0);
/** Every block the message may hold. */
const blocksOf = ({ blocks, tried }: Tracked) => [...blocks, ...(tried?.blocks ?? [])];
/** The record of the message when it reads `content`, or undefined when that is not as recorded. */
function reading(record: Tracked, content: string): Tracked | undefined {
  const written = [record, record.tried].find((each) => each && same(each.text, content));
  return written
    ? { ...record, blocks: written.blocks, text: written.text, tried: null }
    : undefined;
}
/** The record once the player has sent `turns` more messages in the chat. */
function later(record: Tracked, turns: number): Tracked {
  const count = (blocks: ReadonlyArray<Held>) =>
    blocks.map((block) => ({ ...block, turns: block.turns + turns }));
  const { blocks, tried } = record;
  return {
    ...record,
    blocks: count(blocks),
    tried: tried && { ...tried, blocks: count(tried.blocks) },
  };
}

export function createMessages(deps: MessagesDeps): Messages {
  /** By `refKey`, from the oldest. */
  const records = new Map<string, Tracked>();
  const listeners = new Set<(room: Room) => void>();
  /** Per chat, the open exchanges, which replies are counted for, in the order their messages went out. */
  const exchanges = new Map<string, Array<Exchange>>();
  /** Per chat, how many messages the player has sent since the app started. */
  const turns = new Map<string, number>();
  /** By `refKey`, what resolves when the work on it so far is done. */
  const working = new Map<string, Promise<void>>();
  /** Per chat with a reroll out: the message it answers, the blocks that was given, and those the reply before it holds, until Crack answers. */
  const rerolls = new Map<
    string,
    { messageId: string; added: ReadonlyArray<[Held, Block]>; onReply: Plan['onReply'] }
  >();
  /** By `refKey`, the messages that an edit has failed for since the last one Crack took and the player's last message in their chat. */
  const failing = new Set<string>();
  /** False until the stored records are read, and for good when they cannot be: nothing is written over them. */
  let writable = false;
  /** By `refKey`, the text a message had before blocks were taken out of it since the player's last message, what shows in its place, and what it was made from. */
  const replaced = new Map<string, { text: string; by: string; original: string }>();
  let writing: Promise<unknown> = Promise.resolve();

  const loaded = deps.store.read().then(
    (read) => {
      const made = [...records.values()];
      records.clear();
      [...read, ...made].forEach((record) => records.set(refKey(record), record));
      writable = true;
      if (made.length) {
        save(made);
      }
    },
    (error: unknown) =>
      deps.warn(`Cannot read the messages that hold blocks: ${errorMessage(error)}`),
  );

  /** Stores the records that changed and takes away those that went, with the oldest over what is kept. */
  function save(changed: ReadonlyArray<Tracked>, gone: ReadonlyArray<MessageRef> = []): void {
    if (!writable) {
      return;
    }
    const removed = [...gone];
    for (const [key, oldest] of records) {
      if (records.size <= KEPT) {
        break;
      }
      records.delete(key);
      removed.push(oldest);
    }
    const put = changed.filter((record) => records.get(refKey(record)) === record);
    writing = writing
      .then(() => deps.store.write(put, removed))
      .catch((error: unknown) =>
        deps.warn(`Cannot save the messages that hold blocks: ${errorMessage(error)}`),
      );
  }
  function put(record: Tracked): void {
    records.set(refKey(record), record);
    if (!record.attempts) {
      failing.delete(refKey(record));
    }
    save([record]);
    listeners.forEach((listener) => listener(record.room));
  }
  function forget(record: Tracked): void {
    if (!records.delete(refKey(record))) {
      return;
    }
    failing.delete(refKey(record));
    save([], [record]);
    listeners.forEach((listener) => listener(record.room));
  }
  const of = (room: Room) =>
    [...records.values()].filter((record) => keyOf(record.room) === keyOf(room));

  /**
   * Runs the work on a message after the work on it so far. The work stores the message's record
   * with `store`, which counts the turns the chat has had since the work started.
   */
  function next(
    ref: MessageRef,
    work: (store: (record: Tracked) => void) => Promise<void>,
  ): Promise<void> {
    const key = refKey(ref);
    const had = () => turns.get(keyOf(ref.room)) ?? 0;
    const done = (working.get(key) ?? Promise.resolve())
      .then(() => {
        const before = had();
        return work((record) => put(later(record, had() - before)));
      })
      .catch((error: unknown) =>
        deps.warn(`Work on message ${ref.messageId} failed: ${errorMessage(error)}`),
      )
      .then(() => {
        if (working.get(key) === done) {
          working.delete(key);
        }
      });
    working.set(key, done);
    return done;
  }

  const edit = ({ room, messageId }: MessageRef, text: string) =>
    deps
      .edit(room, messageId, text)
      .catch((error: unknown) => ({ ok: false, status: 0, error: errorMessage(error) }));

  /** Takes out of the message those of its blocks that `leaves` names. With `once`, not when that has failed this turn. */
  function takeOut(
    ref: MessageRef,
    leaves: (block: Held) => boolean,
    { once = false } = {},
  ): Promise<void> {
    return next(ref, async (store) => {
      const { room, messageId } = ref;
      const key = refKey(ref);
      if (once && failing.has(key)) {
        return;
      }
      const record = records.get(key);
      const leaving = record ? blocksOf(record).filter(leaves) : [];
      if (!record || !leaving.length || record.attempts >= ATTEMPTS) {
        return;
      }
      const failed = (why: string, left: Tracked) => {
        deps.warn(`Cannot take a block out of message ${messageId}: ${why}`);
        store({ ...left, attempts: record.attempts + (failing.has(key) ? 0 : 1) });
        failing.add(key);
        if (!record.attempts) {
          new Set(leaving.map(({ pluginId }) => pluginId)).forEach((pluginId) =>
            deps.tell(pluginId, { room, messageId, what: 'stuck' }),
          );
        }
      };
      let current: { content: string } | null;
      try {
        current = await deps.read(room, messageId);
      } catch (error) {
        return failed(errorMessage(error), record);
      }
      const found = current && reading(record, current.content);
      if (!found) {
        return forget(record);
      }
      const blocks = found.blocks.filter((block) => !leaving.includes(block));
      const text = render(found.original, blocks);
      if (!same(text, found.text)) {
        const result = await edit(ref, text);
        if (!result.ok) {
          return failed(result.error || `HTTP ${result.status}`, {
            ...found,
            tried: { blocks, text },
          });
        }
      }
      replaced.set(key, {
        text: found.text,
        by: visible(found.original, blocks),
        original: found.original,
      });
      deps.show(room, messageId, text);
      if (blocks.length) {
        store({ ...found, blocks, text, attempts: 0 });
      } else {
        forget(record);
      }
    });
  }

  /** The exchanges of the exchange's chat that `stays` names stay open; the others are counted no more replies. */
  function close(exchange: Exchange, stays: (each: Exchange, index: number) => boolean): void {
    const key = keyOf(exchange.room);
    const left = (exchanges.get(key) ?? []).filter(stays);
    if (left.length) {
      exchanges.set(key, left);
    } else {
      exchanges.delete(key);
    }
  }
  const over = (exchange: Exchange) => close(exchange, (each) => each !== exchange);
  /** The exchange a reply in the chat belongs to. */
  const answered = (room: Room) =>
    exchanges.get(keyOf(room))?.find((exchange) => exchange.reply !== 'finished');

  /** Takes out the blocks of the chat's messages that leave with a reply. */
  function takeOutReplied(room: Room, options?: { once: boolean }): void {
    for (const record of of(room)) {
      if (blocksOf(record).some(withReply)) {
        void takeOut(record, withReply, options);
      }
    }
  }

  /**
   * Takes out what should have left while the player was away. Crack sends the pieces of a reply
   * still being written to a player who comes back, but nothing of one written meanwhile. So a
   * block that leaves with the reply goes now, unless its message is the player's and still the last.
   */
  async function catchUp(room: Room): Promise<void> {
    await loaded;
    const late = new Map<Tracked, Set<Held>>();
    for (const record of of(room)) {
      const blocks = blocksOf(record);
      if (blocks.some(expired)) {
        void takeOut(record, expired);
      }
      if (blocks.some(withReply)) {
        late.set(record, new Set(blocks.filter(withReply)));
      }
    }
    if (!late.size) {
      return;
    }
    const recent = await deps.recent(room);
    const newest =
      lastOfPlayer(recent) === recent.length - 1 ? recent[recent.length - 1]?.id : undefined;
    for (const [record, blocks] of late) {
      if (record.messageId !== newest) {
        // A reroll may have given the message new blocks since, which its own reply takes out.
        void takeOut(record, (block) => blocks.has(block));
      }
    }
  }

  /**
   * The record that says what the message, reading `content`, was made from: the chat's own or, for
   * a message without one, that of any chat whose message of that ID reads the same. A branch of a
   * branch may have copied it from either, and Crack does not say from which.
   */
  function sourceOf(ref: MessageRef, content: string): Tracked | undefined {
    const own = records.get(refKey(ref));
    return (own ? [own] : [...records.values()])
      .filter((record) => record.messageId === ref.messageId && record.room.kind === ref.room.kind)
      .map((record) => reading(record, content))
      .find((record) => record !== undefined);
  }

  /** Has one reply hold a plugin's text. Resolves to why it does not, or to '' when it does. */
  async function hold(
    ref: MessageRef,
    pluginId: string,
    write: Write,
    signal: AbortSignalLike,
    turns: number,
  ): Promise<string> {
    let problem = UNHELD;
    await next(ref, async (store) => {
      const current = signal.aborted ? null : await deps.read(ref.room, ref.messageId);
      if (!current || signal.aborted) {
        return;
      }
      const record = sourceOf(ref, current.content);
      const original = record?.original ?? current.content;
      const had = record?.blocks ?? [];
      const others = had.filter((block) => block.pluginId !== pluginId);
      const room = spaceIn(original, others);
      const text = write(room);
      if (!text || text.length > room) {
        if (others.length < had.length) {
          store({ ...ref, original, blocks: had, text: current.content, tried: null, attempts: 0 });
        }
        problem = NO_ROOM;
        return;
      }
      const blocks: ReadonlyArray<Held> = [
        ...others,
        { pluginId, position: 'after', text, cleanup: 'firstChunk', turns },
      ];
      const tried = { blocks, text: render(original, blocks) };
      // Stored before the edit, so that an app that closes in between still knows what to take out.
      store({ ...ref, original, blocks: had, text: current.content, tried, attempts: 0 });
      await writing;
      const result = await edit(ref, tried.text);
      if (!result.ok) {
        // The record stays: an edit whose answer was lost is found when the reply comes.
        deps.warn(
          `Cannot add to reply ${ref.messageId}: ${result.error || `HTTP ${result.status}`}`,
        );
        return;
      }
      store({ ...ref, original, ...tried, tried: null, attempts: 0 });
      problem = '';
    });
    return problem;
  }

  /** Has the replies hold what the plugin writes for each, or none of them. Resolves to why they do not, or to '' when they do. */
  async function holdAll(
    pluginId: string,
    room: Room,
    writes: ReadonlyArray<[messageId: string, write: Write]>,
    signal: AbortSignalLike,
    turns = AHEAD,
  ): Promise<string> {
    await loaded;
    if (!writable) {
      return NO_RECORDS;
    }
    const holding: Array<MessageRef> = [];
    for (const [messageId, write] of writes) {
      const ref: MessageRef = { room, messageId };
      const problem = await hold(ref, pluginId, write, signal, turns);
      if (!problem) {
        holding.push(ref);
      }
      if (problem || signal.aborted) {
        const added = (block: Held) => block.pluginId === pluginId && withReply(block);
        await Promise.all(holding.map((each) => takeOut(each, added)));
        return signal.aborted ? TOO_LATE : problem;
      }
    }
    return '';
  }

  /** The reply the draft's message answers, or undefined when no reply of the story comes before it. */
  async function replyBefore(draft: Draft) {
    // An event's direction is listed as a message of its own after the reply that holds it.
    const recent = (await deps.recent(draft.room)).filter(({ kind }) => kind !== 'eventDirection');
    const at =
      draft.kind === 'reroll'
        ? recent.findIndex(({ id }) => id === draft.messageId) - 1
        : draft.kind === 'send' && draft.prevMessageId
          ? recent.findIndex(({ id }) => id === draft.prevMessageId)
          : recent.length - 1;
    const reply = at < 0 ? undefined : recent[at];
    return reply?.role === 'assistant' && !isEventMessage(reply) ? reply : undefined;
  }

  async function attach(
    room: Room,
    by: 'reroll' | 'autoPlay',
    asked: ReadonlyArray<string>,
  ): Promise<void> {
    let ref: MessageRef;
    let content: string;
    let under: Promise<void> | undefined;
    // Work on the message while the chat was read, such as taking out the blocks of a stopped reply,
    // leaves what was read out of date: it is read again after that.
    do {
      await under;
      const started = new Map(working);
      const recent = await deps.recent(room);
      const index = lastOfPlayer(recent);
      // An autoPlay answers the player's message only when it is the chat's last.
      if (index < 0 || (by === 'autoPlay' && index !== recent.length - 1) || !recent[index].id) {
        return;
      }
      ref = { room, messageId: recent[index].id };
      ({ content } = recent[index]);
      under = started.get(refKey(ref)) ?? working.get(refKey(ref));
    } while (under);
    const { messageId } = ref;
    await next(ref, async (store) => {
      const record = sourceOf(ref, content);
      const own = records.get(refKey(ref));
      if (own && !record) {
        forget(own);
      }
      const original = record?.original ?? content;
      const staying = (record?.blocks ?? []).filter(
        (block) => !withReply(block) && !asked.includes(block.pluginId),
      );
      const plan = await deps.plan(
        { kind: 'reroll', room, original, messageId },
        render(original, staying),
        asked,
      );
      const { onReply } = plan;
      rerolls.set(keyOf(room), { messageId, added: [], onReply });
      const added = (plan.composition?.blocks ?? []).map((placed): [Held, Block] => [
        {
          pluginId: placed.id,
          position: placed.position,
          text: placed.block.text,
          cleanup: plan.cleanup.get(placed.id) ?? 'firstChunk',
          turns: 0,
        },
        placed.block,
      ]);
      const on = (position: Held['position']) =>
        added.flatMap(([held]) => (held.position === position ? [held] : []));
      const blocks = [...on('before'), ...staying, ...on('after')];
      const text = render(original, blocks);
      if (!same(text, content)) {
        const result = await edit(ref, text);
        if (!result.ok) {
          deps.warn(
            `Cannot write message ${messageId} for a reroll: ${result.error || `HTTP ${result.status}`}`,
          );
          added.forEach(([{ pluginId }]) =>
            deps.tell(pluginId, { room, messageId, what: 'unadded' }),
          );
          store({
            room,
            messageId,
            original,
            blocks: record?.blocks ?? [],
            text: content,
            tried: { blocks, text },
            attempts: (own && record?.attempts) ?? 0,
          });
          return;
        }
        deps.show(room, messageId, visible(original, blocks));
      }
      if (blocks.length) {
        store({ room, messageId, original, blocks, text, tried: null, attempts: 0 });
      } else if (own) {
        forget(own);
      }
      rerolls.set(keyOf(room), { messageId, added, onReply });
    });
  }

  return {
    sending(room) {
      const exchange: Exchange = { room, stored: false, reply: 'awaited' };
      exchanges.set(keyOf(room), [...(exchanges.get(keyOf(room)) ?? []), exchange]);
      return exchange;
    },

    async addToReplyBefore(pluginId, draft, write, signal) {
      const { room } = draft;
      const reply = await replyBefore(draft);
      if (!reply) {
        return false;
      }
      const turns = draft.kind === 'reroll' ? 0 : AHEAD;
      const problem = await holdAll(pluginId, room, [[reply.id, write]], signal, turns);
      if (problem === NO_ROOM) {
        // What an earlier message left there would go to the story next to what goes elsewhere now.
        const ref: MessageRef = { room, messageId: reply.id };
        const own = (block: Held) => block.pluginId === pluginId && withReply(block);
        await takeOut(ref, own);
        const record = records.get(refKey(ref));
        if (!record || !blocksOf(record).some(own)) {
          return false;
        }
      }
      if (problem) {
        throw new Error(problem);
      }
      return true;
    },

    async spaceInReplyBefore(draft, replaced) {
      await loaded;
      const reply = await replyBefore(draft);
      if (!reply) {
        return 0;
      }
      const record = sourceOf({ room: draft.room, messageId: reply.id }, reply.content);
      const staying = (record?.blocks ?? []).filter(({ pluginId }) => !replaced.includes(pluginId));
      return Math.max(0, spaceIn(record?.original ?? reply.content, staying));
    },

    async addToReplies(pluginId, room, additions, signal) {
      const problem = await holdAll(
        pluginId,
        room,
        additions.map(({ messageId, text }) => [messageId, () => text]),
        signal,
      );
      if (problem) {
        throw new Error(problem);
      }
    },

    refused(exchange) {
      over(exchange);
      for (const record of of(exchange.room)) {
        if (blocksOf(record).some(ahead)) {
          void takeOut(record, ahead);
        }
      }
    },

    turn(room, messageId) {
      replaced.clear();
      turns.set(keyOf(room), (turns.get(keyOf(room)) ?? 0) + 1);
      const changed: Array<Tracked> = [];
      for (const record of of(room)) {
        if (record.messageId === messageId) {
          continue;
        }
        const counted = later(record, 1);
        records.set(refKey(record), counted);
        failing.delete(refKey(record));
        changed.push(counted);
        if (blocksOf(counted).some(overdue)) {
          void takeOut(record, overdue);
        }
      }
      save(changed);
    },

    stored(exchange, messageId, content, sent) {
      const at = exchanges.get(keyOf(exchange.room))?.indexOf(exchange) ?? -1;
      close(exchange, (_, index) => index >= at);
      exchange.stored = true;
      if (sent) {
        put({
          room: exchange.room,
          messageId,
          original: sent.original,
          blocks: sent.composition.blocks.map((placed) => ({
            pluginId: placed.id,
            position: placed.position,
            text: placed.block.text,
            cleanup: sent.cleanup.get(placed.id) ?? 'keep',
            turns: 0,
          })),
          text: content,
          tried: null,
          attempts: 0,
        });
      }
      if (exchange.reply !== 'awaited') {
        void takeOut({ room: exchange.room, messageId }, withReply);
      }
      if (exchange.reply === 'finished') {
        over(exchange);
      }
    },

    chunk(room) {
      const exchange = answered(room);
      if (exchange?.reply === 'awaited') {
        exchange.reply = 'started';
      }
      takeOutReplied(room, { once: true });
    },

    replied(room) {
      const exchange = answered(room);
      if (exchange) {
        exchange.reply = 'finished';
        if (exchange.stored) {
          over(exchange);
        }
      }
      takeOutReplied(room);
    },

    stopped(room) {
      const exchange = answered(room);
      if (exchange?.stored && exchange.reply === 'awaited') {
        over(exchange);
      }
      takeOutReplied(room);
    },

    entered(room) {
      catchUp(room).catch((error: unknown) =>
        deps.warn(`Cannot take out what is left in a chat: ${errorMessage(error)}`),
      );
    },

    branched(room, branch) {
      const into: Room = { chatId: branch, kind: room.kind };
      void loaded.then(() => {
        const copies = of(room)
          .filter((record) => blocksOf(record).some((block) => block.cleanup !== 'keep'))
          .map((record) => ({ ...record, room: into, attempts: 0 }));
        if (copies.length) {
          copies.forEach((copy) => records.set(refKey(copy), copy));
          save(copies);
          listeners.forEach((listener) => listener(into));
        }
      });
    },

    reroll(room, by) {
      rerolls.delete(keyOf(room));
      const asked = deps.rerolling(room, by);
      if (!asked.length) {
        return null;
      }
      return attach(room, by, asked).catch((error: unknown) =>
        deps.warn(`Cannot give a reroll its blocks: ${errorMessage(error)}`),
      );
    },

    rerolled(room, accepted) {
      const decided = rerolls.get(keyOf(room));
      rerolls.delete(keyOf(room));
      if (!decided) {
        return;
      }
      const { messageId, added, onReply } = decided;
      const given = new Set(added.map(([held]) => held.pluginId));
      if (!accepted) {
        void takeOut({ room, messageId }, (block) => given.has(block.pluginId));
        const held = (block: Held) =>
          withReply(block) && onReply.some(({ id }) => id === block.pluginId);
        of(room)
          .filter((record) => blocksOf(record).some(held))
          .forEach((record) => void takeOut(record, held));
        return;
      }
      const receipt: Receipt = { kind: 'reroll', messageId };
      const written = records.has(refKey({ room, messageId }))
        ? added.map(([held, block]) => ({ id: held.pluginId, block }))
        : [];
      for (const { id, block } of [...written, ...onReply]) {
        try {
          block.stored?.(receipt);
        } catch (error) {
          deps.warn(`${id} could not take note of its block for a reroll: ${errorMessage(error)}`);
        }
      }
    },

    holds(room, messageId, content) {
      const own = records.get(refKey({ room, messageId }));
      const record = own && reading(own, content);
      return record?.blocks.length
        ? { typed: record.original, plugins: record.blocks.map((block) => block.pluginId) }
        : undefined;
    },

    typed(room, messageId, content) {
      const ref = { room, messageId };
      const before = replaced.get(refKey(ref));
      return (
        sourceOf(ref, content)?.original ??
        (before && same(before.text, content) ? before.original : undefined)
      );
    },

    shown(room, messageId, content) {
      const key = refKey({ room, messageId });
      const own = records.get(key);
      const record = own && reading(own, content);
      if (!record) {
        const before = replaced.get(key);
        return before && same(before.text, content) ? before.by : undefined;
      }
      return record.attempts || !record.blocks.some(withReply)
        ? undefined
        : visible(record.original, record.blocks);
    },

    onChange(listener) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
  };
}
