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
// - Other plugins ask what the player typed for a stored message, and the chat's screen what to
//   show in place of a message whose block leaves with the reply.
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
// deleted is the player's from then on, and its record is dropped. One whose blocks could not be
// taken out in a few turns of its chat is left as it is, and its record kept, so what it holds is still
// known. However often it fails within one turn, as while the connection is gone, counts once. Edits of one message run one after another. The records are stored, so a block is still taken out after the app restarts, and
// whether its plugin is switched on or even running does not matter for that.
import type { Block, Draft, Receipt, Room, Snapshot } from './api.ts';
import { assemble } from './compose.ts';
import type { Plan } from './coordinator.ts';
import { lastOfPlayer } from '../../lib/crack-chat.ts';
import { errorMessage } from '../../lib/util.ts';

/** How many records are kept at most. The oldest go first: their blocks stay in their messages. */
const KEPT = 300;
/** In how many of its chat's turns taking a block out may fail before its message is left as it is. */
const ATTEMPTS = 5;

type Cleanup = Snapshot['cleanup'];

/** A block a stored message holds. */
export interface Held {
  pluginId: string;
  position: 'before' | 'after';
  text: string;
  cleanup: Cleanup;
  /** How many messages the player sent in the chat since. */
  turns: number;
}

/** One message of one chat. Its ID alone does not name it: a branch copies messages with their IDs. */
export interface MessageRef {
  room: Room;
  messageId: string;
}

export interface Tracked extends MessageRef {
  /** What the player typed. */
  original: string;
  /** In the order their texts appear in the message. */
  blocks: ReadonlyArray<Held>;
  /** The message as Crack last stored it. */
  text: string;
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
  plan(draft: Draft, base: string, asked: ReadonlyArray<string>): Promise<Plan>;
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

export interface Messages {
  /** A message of the player's is going out in the chat. Returns the exchange it starts. */
  sending(room: Room): Exchange;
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
  /** What the player typed for the chat's message, also for one a branch copied that still reads as the record of another chat. */
  typed(room: Room, messageId: string, content: string): string | undefined;
  /**
   * What the chat shows in place of `content` for a message whose block leaves with the reply: the
   * message without such blocks, until they are out. Undefined for any other text, and once taking
   * them out has failed, so what stays in the message shows.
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
const expired = ({ cleanup, turns }: Held) =>
  typeof cleanup === 'object' && turns >= cleanup.afterTurns;

export function createMessages(deps: MessagesDeps): Messages {
  /** By `refKey`, from the oldest. */
  const records = new Map<string, Tracked>();
  const listeners = new Set<(room: Room) => void>();
  /** Per chat, the open exchanges, which replies are counted for, in the order their messages went out. */
  const exchanges = new Map<string, Array<Exchange>>();
  /** By `refKey`, what resolves when the work on it so far is done. */
  const working = new Map<string, Promise<void>>();
  /** Per chat with a reroll out: the message it answers and the blocks it was given, until Crack answers. */
  const rerolls = new Map<string, { messageId: string; added: ReadonlyArray<[Held, Block]> }>();
  /** By `refKey`, the messages that an edit has failed for since the player's last message in their chat. */
  const failing = new Set<string>();
  /** False until the stored records are read, and for good when they cannot be: nothing is written over them. */
  let writable = false;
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
    save([record]);
    listeners.forEach((listener) => listener(record.room));
  }
  function forget(record: Tracked): void {
    if (!records.delete(refKey(record))) {
      return;
    }
    save([], [record]);
    listeners.forEach((listener) => listener(record.room));
  }
  const of = (room: Room) =>
    [...records.values()].filter((record) => keyOf(record.room) === keyOf(room));

  /** Runs the work on a message after the work on it so far. */
  function next(ref: MessageRef, work: () => Promise<void>): Promise<void> {
    const key = refKey(ref);
    const done = (working.get(key) ?? Promise.resolve())
      .then(work)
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
    return next(ref, async () => {
      const { room, messageId } = ref;
      const key = refKey(ref);
      if (once && failing.has(key)) {
        return;
      }
      const record = records.get(key);
      const leaving = record?.blocks.filter(leaves) ?? [];
      if (!record || !leaving.length || record.attempts >= ATTEMPTS) {
        return;
      }
      const failed = (why: string) => {
        deps.warn(`Cannot take a block out of message ${messageId}: ${why}`);
        put({ ...record, attempts: record.attempts + (failing.has(key) ? 0 : 1) });
        failing.add(key);
        if (!record.attempts) {
          leaving.forEach(({ pluginId }) =>
            deps.tell(pluginId, { room, messageId, what: 'stuck' }),
          );
        }
      };
      let current: { content: string } | null;
      try {
        current = await deps.read(room, messageId);
      } catch (error) {
        return failed(errorMessage(error));
      }
      if (!current || !same(current.content, record.text)) {
        return forget(record);
      }
      const blocks = record.blocks.filter((block) => !leaving.includes(block));
      const text = render(record.original, blocks);
      const result = await edit(record, text);
      if (!result.ok) {
        return failed(result.error || `HTTP ${result.status}`);
      }
      deps.show(room, messageId, text);
      if (blocks.length) {
        put({ ...record, blocks, text, attempts: 0 });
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
      if (record.blocks.some(withReply)) {
        void takeOut(record, withReply, options);
      }
    }
  }

  /**
   * Takes out what should have left while the player was away. Crack sends the pieces of a reply
   * still being written to a player who comes back, but nothing of one written meanwhile. So a
   * block that leaves with the reply goes now when anything follows its message.
   */
  async function catchUp(room: Room): Promise<void> {
    await loaded;
    const late = new Map<Tracked, Set<Held>>();
    for (const record of of(room)) {
      if (record.blocks.some(expired)) {
        void takeOut(record, expired);
      }
      if (record.blocks.some(withReply)) {
        late.set(record, new Set(record.blocks.filter(withReply)));
      }
    }
    if (!late.size) {
      return;
    }
    const recent = await deps.recent(room);
    const newest = recent[recent.length - 1]?.id;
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
    return (own ? [own] : [...records.values()]).find(
      (record) =>
        record.messageId === ref.messageId &&
        record.room.kind === ref.room.kind &&
        same(record.text, content),
    );
  }

  async function attach(
    room: Room,
    by: 'reroll' | 'autoPlay',
    asked: ReadonlyArray<string>,
  ): Promise<void> {
    const recent = await deps.recent(room);
    const index = lastOfPlayer(recent);
    // An autoPlay answers the player's message only when it is the chat's last.
    if (index < 0 || (by === 'autoPlay' && index !== recent.length - 1)) {
      return;
    }
    const { id: messageId, content } = recent[index];
    if (!messageId) {
      return;
    }
    const ref: MessageRef = { room, messageId };
    await next(ref, async () => {
      const record = sourceOf(ref, content);
      const own = records.get(refKey(ref));
      if (own && own !== record) {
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
          return;
        }
        deps.show(
          room,
          messageId,
          render(
            original,
            blocks.filter((block) => !withReply(block)),
          ),
        );
      }
      if (blocks.length) {
        put({ room, messageId, original, blocks, text, attempts: 0 });
      } else if (own) {
        forget(own);
      }
      rerolls.set(keyOf(room), { messageId, added });
    });
  }

  return {
    sending(room) {
      const exchange: Exchange = { room, stored: false, reply: 'awaited' };
      exchanges.set(keyOf(room), [...(exchanges.get(keyOf(room)) ?? []), exchange]);
      return exchange;
    },

    refused(exchange) {
      over(exchange);
    },

    turn(room, messageId) {
      const changed: Array<Tracked> = [];
      for (const record of of(room)) {
        if (record.messageId === messageId) {
          continue;
        }
        const counted = {
          ...record,
          blocks: record.blocks.map((block) => ({ ...block, turns: block.turns + 1 })),
        };
        records.set(refKey(record), counted);
        failing.delete(refKey(record));
        changed.push(counted);
        // A reply that never started leaves its blocks to the next message.
        if (counted.blocks.some((block) => withReply(block) || expired(block))) {
          void takeOut(record, (block) => withReply(block) || expired(block));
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
          .filter((record) => record.blocks.some((block) => block.cleanup !== 'keep'))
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
      let asked: ReadonlyArray<string>;
      try {
        asked = deps.rerolling(room, by);
      } catch (error) {
        deps.warn(`Cannot say who adds to a reroll: ${errorMessage(error)}`);
        return null;
      }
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
      const { messageId, added } = decided;
      const given = new Set(added.map(([held]) => held.pluginId));
      if (!accepted) {
        void takeOut({ room, messageId }, (block) => given.has(block.pluginId));
        return;
      }
      if (!records.has(refKey({ room, messageId }))) {
        return;
      }
      const receipt: Receipt = { kind: 'reroll', messageId };
      for (const [held, block] of added) {
        try {
          block.stored?.(receipt);
        } catch (error) {
          deps.warn(
            `${held.pluginId} could not take note of its block for a reroll: ${errorMessage(error)}`,
          );
        }
      }
    },

    holds(room, messageId, content) {
      const record = records.get(refKey({ room, messageId }));
      return record && same(content, record.text)
        ? { typed: record.original, plugins: record.blocks.map((block) => block.pluginId) }
        : undefined;
    },

    typed: (room, messageId, content) => sourceOf({ room, messageId }, content)?.original,

    shown(room, messageId, content) {
      const record = records.get(refKey({ room, messageId }));
      if (!record || record.attempts || !same(content, record.text)) {
        return undefined;
      }
      if (!record.blocks.some(withReply)) {
        return undefined;
      }
      return render(
        record.original,
        record.blocks.filter((block) => !withReply(block)),
      );
    },

    onChange(listener) {
      listeners.add(listener);
      return () => void listeners.delete(listener);
    },
  };
}
