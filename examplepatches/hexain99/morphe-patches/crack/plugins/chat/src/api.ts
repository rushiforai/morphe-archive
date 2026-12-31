// What the chat plugin offers the plugins that add to an outgoing message, and the only file of the
// chat plugin they import. A plugin gets the API with getChat() in its init stage, which runs the
// chat plugin's own init first when that has not run yet. Everything else here is a type, so
// importing this file adds none of the chat plugin's code to a plugin's script.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { ScreenChat } from '../../lib/chat-screen.ts';
import type { IconProps } from '../../lib/crack.ts';
import type { StoryMessage } from '../../lib/crack-chat.ts';
import type { Detail } from '../../lib/kit.tsx';
import type { Component } from '../../lib/react.ts';

export type Room = Readonly<ScreenChat>;

/** What a player can ask Crack's server to write on in a chat with, by the name of Crack's event. */
export type WritesOn =
  | 'send'
  | 'reroll'
  | 'autoPlay'
  | 'continue'
  | 'generateEpilogue'
  | 'enterStoryEvent';

/**
 * The text a contribution is worked out for: a message going out ('send'), a stored message whose
 * reply is rerolled ('reroll'), what the chat's input holds before it is sent ('draft'), or what it
 * holds while the player edits a stored message of theirs ('edit'). The last two are only shown:
 * their snapshots go into the chips above the input and decide whether Send is held, and no block
 * of theirs goes out or is told it is stored.
 */
export type Draft = Readonly<
  { room: Room; original: string } & (
    | { kind: 'send'; prevMessageId?: string }
    | { kind: 'reroll'; messageId: string }
    | { kind: 'draft' }
    | { kind: 'edit'; messageId: string }
  )
>;

/**
 * What happened in a chat on Crack's socket. The chat plugin tells it once its own records are up
 * to date: a block's `stored` is called before the 'stored' or 'rerolled' it belongs to is told.
 */
export type ChatEvent = Readonly<
  { room: Room } &
    /** Crack entered the chat, before any message is sent in it. */
    (
      | { kind: 'entered' }
      /**
       * The player asks for something that writes on in the chat: a message, a reroll, an autoPlay,
       * a continuation, an epilogue, or a story event. Told in the call that asks, before it waits
       * for a `hold` or for any contributor. `prevMessageId` is the message it follows when Crack
       * names one: a story chat's 'continue' does only for a reply that was rerolled, and otherwise
       * means the newest reply.
       */
      | { kind: 'leaving'; by: WritesOn; prevMessageId?: string }
      /** Crack's server refused the message the player sent. */
      | { kind: 'refused' }
      /** Crack stored a message the player sent, as `content`. */
      | { kind: 'stored'; messageId: string; content: string }
      /** A reroll or an autoPlay is going out, before the message it answers is written for it. */
      | { kind: 'reroll'; by: 'reroll' | 'autoPlay' }
      /** Crack's server took the reroll or autoPlay, or refused it. */
      | { kind: 'rerolled'; by: 'reroll' | 'autoPlay'; accepted: boolean }
      /** A reply is written, or failed when not `ok`. `data` is the stored message as Crack sent it. */
      | { kind: 'replied'; ok: boolean; data: Readonly<StoryMessage> }
      /** A story event was entered, and its scene follows the newest reply. No reply need come with it. */
      | { kind: 'staged' }
    )
>;

export type { Detail };

/** One thing a block adds, as the composer shows it. The ID is unique within its plugin and names the revision shown. */
export type Chip = Readonly<{
  id: string;
  /** What it is called in its dialog and to a screen reader. */
  title: string;
  /** The chip's words, in the plugin's own notation. Only why it is left out is added to them. */
  label: string;
  /** Drawn in front of the label, in its color. */
  Icon?: Component<IconProps>;
  /** 'manual' for what the player picked, which a message never leaves without being told. */
  origin: 'manual' | 'auto';
  /** The exact text the chip adds. */
  text: string;
  /** Why it came, for the player to read. */
  reason: string;
  /**
   * Why the chip's text goes out with no message however much space there is, such as a pick that
   * changed since: a word or two for the chip, and a sentence for its dialog.
   */
  unsent?: Readonly<{ label: string; note: string }>;
  details?: () => Promise<ReadonlyArray<Detail>>;
}>;

/** A complete addition with its own framing, sent whole or not at all. */
export type Block = Readonly<{
  text: string;
  /** The chips the text holds. */
  chips: ReadonlyArray<Chip>;
  /**
   * The chips the text does not hold, each with why in `unsent`. With it, the composer shows these
   * and `chips` in place of the snapshot's, so a chip that stands for several things may shrink.
   */
  left?: ReadonlyArray<Chip>;
  /**
   * Called at most once: after the message this block went out with is stored, or after Crack took
   * the reroll this block was written for, also when the reply before the message holds the block.
   */
  stored?: (receipt: Receipt) => void;
}>;

/** That Crack stored a message a block went out with. */
export type Receipt = Readonly<{
  /** 'reroll' when the block was written onto a stored message for a reroll or an autoPlay Crack took. */
  kind: 'send' | 'reroll';
  messageId: string;
}>;

/**
 * The best whole block whose text is at most `maxLength` long, in UTF-16 units as a string's length
 * counts, or null when none fits. The length is with the block's framing and without the separator
 * next to it. Pure: the same answer for the same allowance.
 */
export type Fit = (maxLength: number) => Block | null;

/** What a contributor can add to one draft, read from its local state without waiting. */
export type Snapshot = Readonly<{
  /** Every chip the plugin would add given the space. */
  chips: ReadonlyArray<Chip>;
  /** Whether the snapshot still holds: the room's permission was not interrupted and its input did not change. */
  current: () => boolean;
  /** Read as the message leaves, after `prepare`. The chat's screen never shows a block that leaves at the 'firstChunk'. */
  cleanup: 'firstChunk' | 'keep' | Readonly<{ afterTurns: number }>;
  /** The block of the player's picks alone. Its space is reserved before any plugin's turn. */
  minimum?: Block;
  fit?: Fit;
  /** Work that takes time, started once when the message is sent. Its answer replaces `fit`. */
  prepare?: (signal: AbortSignalLike) => Promise<Fit>;
  /** How many milliseconds the message may wait for `prepare`. Without it, two seconds. */
  wait?: number;
  /**
   * For a block that goes after the reply: what goes after the player's text instead when there is no
   * reply to hold the block, or no space in it. Asked after `prepare`, and only once the reply surely
   * holds nothing of the plugin. Send is held while picks fit in neither place. Without it, or when
   * writing onto the reply failed, the message goes out without the block.
   */
  inMessage?: () => Snapshot | Held | null;
}>;

/** Picks that cannot go out as shown, for the player to resolve before the message is sent. */
export type Held = Readonly<{ problem: string; picks: ReadonlyArray<Chip> }>;

export interface Contributor {
  /** The name the player knows the plugin by. */
  name: string;
  /** Draws two or more automatic chips as one. `over` says there is no space for the chip's text. */
  AutoChips?: Component<{
    items: ReadonlyArray<{
      chip: Chip;
      over: boolean;
      onPress: () => void;
      onRemove?: () => void;
    }>;
  }>;
  /**
   * Where the block goes: before or after what the player typed, or after the reply the message
   * answers, which has room for far more and holds the block until the answer starts, whatever
   * `cleanup` says. The space there is what the reply and `addToReplies` leave, and `minimum` does
   * not count for it. Asked with `snapshot`, and again once the snapshot's `prepare` is done.
   */
  position: (room: Room) => 'before' | 'after' | 'reply';
  /**
   * Whether the plugin can add to the room's messages at all. A room it does not support shows no
   * card for it, sends no block of it, and answers false to `enabled`. Without it, every room.
   */
  supports?: (room: Room) => boolean;
  /** Whether the plugin is switched on in a room whose player never set its switch. Without it, off. */
  defaultOn?: (room: Room) => boolean;
  openSettings: (room: Room) => void;
  /** Subscribes to changes of what the plugin would add in a room, or in all its rooms for null. Returns the undo. */
  onChange: (invalidate: (room: Room | null) => void) => () => void;
  /**
   * Whether the plugin adds to the message a reroll or an autoPlay answers. When it does, the
   * reroll waits while `snapshot` is asked with a draft of kind 'reroll', and the plugin's block in
   * that message is replaced with the new one, or taken out when there is none. Without it, never.
   */
  rerolls?: (room: Room, by: 'reroll' | 'autoPlay') => boolean;
  /**
   * That the plugin's block went wrong in a stored message: 'stuck' when it could not be taken out
   * as its `cleanup` said and is still there, and 'unadded' when it could not be written onto the
   * message for a reroll, or onto the reply before a message, which then goes out without it. A
   * block that went into the message instead, as `inMessage` says, is not told.
   */
  edited?: (event: Readonly<{ room: Room; messageId: string; what: 'stuck' | 'unadded' }>) => void;
  /** Takes one chip out of the draft the input holds. Without it, the plugin's chips cannot be taken out. */
  remove?: (room: Room, chipId: string) => void;
  /**
   * What is still being worked out for the draft the input holds, which Send waits for, for a few
   * seconds at most, before it asks whether the message may go out. Null when nothing is.
   */
  settle?: (room: Room) => Promise<void> | null;
  /** The work the plugin does for the room in the background now, each named in a few words, which show next to the chips. */
  busy?: (room: Room) => ReadonlyArray<string>;
  /** Null when the plugin adds nothing to the draft. Must start no work and tell the player nothing for a 'draft' or an 'edit'. */
  snapshot: (draft: Draft) => Snapshot | Held | null;
}

/** Text a plugin has a stored reply hold for the message going out. */
export type Addition = Readonly<{
  messageId: string;
  /** Goes after the reply's text and an empty line. With both, at most `REPLY_LIMIT` long. */
  text: string;
}>;

export interface Chat {
  /** Registers the plugin's contributor. Returns the undo, which a plugin calls in its cleanup. */
  contribute: (pluginId: string, contributor: Contributor) => () => void;
  /**
   * Calls back with each message a chat sends, as typed, before any contributor is asked about it.
   * The contributors' `snapshot` then gets the same draft object. The message waits for a promise a
   * listener returns, which must settle soon: the player waits. Returns the undo.
   */
  onSend: (listener: (draft: Draft) => void | Promise<unknown>) => () => void;
  /** Calls back with what happens in the chats on Crack's socket, so no other plugin hooks it. Returns the undo. */
  onEvent: (listener: (event: ChatEvent) => void) => () => void;
  /**
   * Keeps what 'leaving' tells of in the room from reaching Crack's server until the promise
   * settles, for work the server must be done with first. It must settle soon: the player waits.
   */
  hold: (room: Room, until: Promise<unknown>) => void;
  /**
   * Adds the plugin's text to stored replies of the room for the message going out, since a reply
   * has room for far more than the message. For a listener of `onSend`, whose promise keeps the
   * message until this resolves. The text is a block with the cleanup 'firstChunk': it leaves when the
   * story starts its reply, also after the app was closed or the plugin stopped, and `typed` and
   * the chat's screen give the reply without it. Rejects with a reason for the player when a reply cannot be
   * edited or `signal` aborts, and then no reply keeps the text.
   */
  addToReplies: (
    pluginId: string,
    room: Room,
    additions: ReadonlyArray<Addition>,
    signal: AbortSignalLike,
  ) => Promise<void>;
  /**
   * Whether the plugin's contributor is switched on in the room: as its player set the switch, or
   * else as the contributor's `defaultOn` says. A plugin asks before it adds to a message by any
   * way other than its snapshot, such as an edit of a stored message. False for a plugin that does
   * not contribute and while the switches still load. A contributor's `defaultOn` must not ask this.
   */
  enabled: (pluginId: string, room: Room) => boolean;
  /**
   * Calls back with the room whose switches, priority, or contributions changed, or null for every
   * room, and with a room when what its stored messages hold changed. Returns the undo.
   */
  onChange: (listener: (room: Room | null) => void) => () => void;
  /**
   * What a stored message of the room holds, when `content` is the message as it went out with
   * blocks or as it was last written without some of them: what the player typed, and the plugins
   * whose blocks are still in it. Undefined for a message that never held a block, that holds none
   * any more, that the player changed since, or that a branch copied which was not made in this app.
   */
  holds: (
    room: Room,
    messageId: string,
    content: string,
  ) => Readonly<{ typed: string; plugins: ReadonlyArray<string> }> | undefined;
  /**
   * What the player typed for a stored message of the room that holds blocks, as `holds` says it.
   * Also answers for a message a branch copied, while it reads exactly as the chat it came from has it.
   */
  typed: (room: Room, messageId: string, content: string) => string | undefined;
}

/** The longest a reply is made, in UTF-16 units, with what a plugin adds. Crack's server takes longer edits, up to a length that is not known. */
export const REPLY_LIMIT = 8000;

const CHAT_PLUGIN = 'chat';

/**
 * The chat plugin's API as it runs now. Throws an error that says why when the plugin is not in the
 * app, has stopped, or has not started yet.
 */
export function getChat(): Chat {
  const chat = palace.plugins.use<Chat>(CHAT_PLUGIN);
  if (chat === undefined) {
    const plugin = palace.plugins.list().find((each) => each.id === CHAT_PLUGIN);
    if (!plugin) {
      throw new Error(`The ${CHAT_PLUGIN} plugin is not in the app`);
    }
    if (plugin.stopped) {
      throw new Error(`The ${CHAT_PLUGIN} plugin has stopped`);
    }
    throw new Error(`The ${CHAT_PLUGIN} plugin has not started: call getChat() in init or later`);
  }
  return chat;
}
