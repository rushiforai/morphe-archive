// What the chat plugin offers the plugins that add to an outgoing message, and the only file of the
// chat plugin they import. Everything here is a type, so importing this file adds no code to a
// plugin's script.
import type { AbortSignalLike } from '@azure/abort-controller';
import type { ScreenChat } from '../../lib/chat-screen.ts';

export type Room = Readonly<ScreenChat>;

/** The text a contribution is worked out for: a draft being sent, or a stored message whose reply is rerolled. */
export type Draft = Readonly<
  { room: Room; original: string } & (
    | { kind: 'send'; prevMessageId?: string }
    | { kind: 'reroll'; messageId: string }
  )
>;

/** One row of what a chip's dialog shows under its text. */
export type Detail = Readonly<{ label: string; value: string | readonly string[]; quote?: string }>;

/** One thing a block adds, as the composer shows it. The ID is unique within its plugin and names the revision shown. */
export type Chip = Readonly<{
  id: string;
  title: string;
  /** 'manual' for what the player picked, which a message never leaves without being told. */
  origin: 'manual' | 'auto';
  /** The exact text the chip adds. */
  text: string;
  /** Why it came, for the player to read. */
  reason: string;
  details?: () => Promise<readonly Detail[]>;
}>;

/** A complete addition with its own framing, sent whole or not at all. */
export type Block = Readonly<{
  text: string;
  /** The chips the text holds. */
  chips: readonly Chip[];
  /** Called at most once, after the message this block went out with is stored. */
  stored?: (receipt: Readonly<{ attemptId: string; messageId: string }>) => void;
}>;

/**
 * The best whole block within `maxCodePoints`, which counts the block's framing and not the
 * separator next to it, or null when none fits. Pure: the same answer for the same allowance.
 */
export type Fit = (maxCodePoints: number) => Block | null;

/** What a contributor can add to one draft, read from its local state without waiting. */
export type Snapshot = Readonly<{
  /** Every chip the plugin would add given the space. */
  chips: readonly Chip[];
  /** Whether the snapshot still holds: the room's permission was not interrupted and its input did not change. */
  current: () => boolean;
  cleanup: 'firstChunk' | 'keep' | Readonly<{ afterTurns: number }>;
  /** The block of the player's picks alone. Its space is reserved before any plugin's turn. */
  minimum?: Block;
  fit?: Fit;
  /** Work that takes time, started once when the message is sent. Its answer replaces `fit`. */
  prepare?: (signal: AbortSignalLike) => Promise<Fit>;
}>;

/** Picks that cannot go out as shown, for the player to resolve before the message is sent. */
export type Held = Readonly<{ problem: string; picks: readonly Chip[] }>;

export interface Contributor {
  /** The name the player knows the plugin by. */
  name: string;
  position: (room: Room) => 'before' | 'after';
  openSettings: (room: Room) => void;
  /** Subscribes to changes of what the plugin would add in a room, or in all its rooms for null. Returns the undo. */
  onChange: (invalidate: (room: Room | null) => void) => () => void;
  /** Takes one chip out of the draft. Without it, removing a chip leaves the plugin's whole block out of the message. */
  remove?: (room: Room, chipId: string) => void;
  /** What the composer shows while `prepare` runs with nothing to show yet. */
  preparing?: string;
  /** Null when the plugin adds nothing to the draft. */
  snapshot: (draft: Draft) => Snapshot | Held | null;
}

export interface Chat {
  /** Registers the plugin's contributor. Returns the undo, which a plugin calls in its cleanup. */
  contribute: (pluginId: string, contributor: Contributor) => () => void;
}
