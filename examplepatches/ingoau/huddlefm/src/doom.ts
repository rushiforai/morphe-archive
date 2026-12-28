// Doom on HuddleFM's tile, an easter egg: the buttons in Slack, and what each
// does in the game. Shared by the Slack side (doom-controls.ts) and the media
// process, whose worker runs the game (native-media/doom-worker.ts).

/** Doom runs this many tics a second, and holds are counted in them. */
export const doomTicRate = 35;

/** Pressing a button that is still held keeps it held for up to this long. */
const longestHold = 2 * doomTicRate;

type DoomButton = {
  icon: string;
  label: string;
  /** The engine's name for the key. */
  key: string;
  /** How long one press holds it, in tics. */
  tics: number;
  /** The longest more presses can hold it for. */
  longest: number;
};

export const doomButtons = {
  turn_left: {
    icon: "↩️",
    label: "Turn left",
    key: "KEY_LEFTARROW",
    // An eighth of a turn: Doom turns at half speed for the first five.
    tics: 15,
    longest: longestHold,
  },
  forward: {
    icon: "⬆️",
    label: "Run forward",
    key: "KEY_UPARROW",
    tics: 28,
    longest: longestHold,
  },
  turn_right: {
    icon: "↪️",
    label: "Turn right",
    key: "KEY_RIGHTARROW",
    tics: 15,
    longest: longestHold,
  },
  strafe_left: {
    icon: "⬅️",
    label: "Sidestep left",
    key: "KEY_STRAFE_L",
    tics: 14,
    longest: longestHold,
  },
  back: {
    icon: "⬇️",
    label: "Back up",
    key: "KEY_DOWNARROW",
    tics: 14,
    longest: longestHold,
  },
  strafe_right: {
    icon: "➡️",
    label: "Sidestep right",
    key: "KEY_STRAFE_R",
    tics: 14,
    longest: longestHold,
  },
  fire: {
    icon: "🔫",
    label: "Fire",
    key: "KEY_FIRE",
    tics: 10,
    longest: longestHold,
  },
  // Doom opens a door as the key goes down, so holding it longer does nothing.
  open: {
    icon: "🚪",
    label: "Open",
    key: "KEY_USE",
    tics: 3,
    longest: 3,
  },
} as const satisfies Record<string, DoomButton>;

export type DoomButtonId = keyof typeof doomButtons;

export function isDoomButton(id: unknown): id is DoomButtonId {
  return typeof id === "string" && Object.hasOwn(doomButtons, id);
}
