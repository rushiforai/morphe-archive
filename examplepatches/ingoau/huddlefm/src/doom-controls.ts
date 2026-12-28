import {
  actions,
  button,
  confirm,
  context,
  icon,
  section,
} from "./coordinator-ui.ts";
import { doomButtons, isDoomButton, type DoomButtonId } from "./doom.ts";

// The Slack side of Doom on HuddleFM's tile: starting and ending the game,
// and the message with its buttons. Anyone in the huddle plays the same game.
// The coordinator decides who may do what, and the media process runs it.

const actionPrefix = "doom_";
const quitAction = `${actionPrefix}quit`;

/** The game ends once nobody has pressed anything for this long. */
const idleMs = 120_000;
const notStarted = "Doom didn’t start. Try again in a moment.";
export const doomIsOver = "That game of Doom is over.";
/** How long the media process gets to load the game and start the level. */
const startMs = 20_000;

/** A message with the game's buttons, which may move to another channel. */
export type DoomMessage = { channelId: string; ts: string };

export type DoomHost = {
  sessionId: string;
  sendMedia(message: unknown): void;
  /** Posts beside the player, and says which message it was. */
  post(text: string, blocks: unknown[]): Promise<DoomMessage>;
  /** Deletes a message, or says it could not. */
  remove(message: DoomMessage): Promise<boolean>;
  /** The user's name, or their ID if Slack doesn't give one. */
  name(userId: string): Promise<string>;
  /** A game started or ended, which the session's leave timers go by. */
  changed(): void;
  audit(
    event: string,
    userId: string | undefined,
    fields: Record<string, unknown>,
  ): void;
};

export type DoomSession = {
  readonly startedBy: string;
  startedAt: number;
  /** Why it didn't start, or nothing once it has. */
  start: PromiseWithResolvers<string | undefined>;
  playing: boolean;
  presses: number;
  controls?: DoomMessage;
  /** Every message its buttons have been in. */
  messages: Set<string>;
  /** Messages with its buttons on their way to Slack. */
  posting: number;
  /** Settles once the last of them is there. */
  posted: Promise<void>;
  timer?: ReturnType<typeof setTimeout>;
};

export type DoomAction = { type: "press"; button: DoomButtonId } | "quit";

/** What a click on one of the game's buttons does, if it is one. */
export function doomAction(actionId: string): DoomAction | undefined {
  if (actionId === quitAction) return "quit";
  if (!actionId.startsWith(actionPrefix)) return;
  const id = actionId.slice(actionPrefix.length);
  return isDoomButton(id) ? { type: "press", button: id } : undefined;
}

export function doomControlBlocks(sessionId: string) {
  const press = (id: DoomButtonId, extra: Record<string, unknown> = {}) =>
    button(`${actionPrefix}${id}`, icon(doomButtons[id].icon), {
      value: sessionId,
      accessibility_label: doomButtons[id].label,
      ...extra,
    });
  return [
    section("*DOOM*"),
    actions(`doom_move_${sessionId}`, [
      press("turn_left"),
      press("forward"),
      press("turn_right"),
    ]),
    actions(`doom_step_${sessionId}`, [
      press("strafe_left"),
      press("back"),
      press("strafe_right"),
    ]),
    actions(`doom_use_${sessionId}`, [
      press("fire", { style: "danger" }),
      press("open"),
      button(quitAction, icon("❌"), {
        value: sessionId,
        accessibility_label: "Quit Doom",
        // It sits beside the buttons people mash.
        confirm: confirm("Quit Doom?", "The game ends for everyone.", "Quit"),
      }),
    ]),
    context(
      `doom_hint_${sessionId}`,
      "Everyone in the huddle controls the same marine.",
    ),
  ];
}

export class DoomControls {
  private game: DoomSession | undefined;
  /** Messages deleted already, which more clicks may still come from. */
  private removed = new Set<string>();

  constructor(
    private host: DoomHost,
    private timeouts = { idleMs, startMs },
  ) {}

  /** Whether a game is on, or starting. */
  get active() {
    return Boolean(this.game);
  }

  /** The game a click on this message is for, if that one is still on. */
  gameOf(messageTs: string | undefined) {
    const game = this.game;
    // A click can be faster than Slack's answer to the post.
    if (!messageTs || !game || game.posting || game.messages.has(messageTs))
      return game;
  }

  /**
   * Starts a game and posts its buttons once it can be played, or posts them
   * again below what came since if one is on already. Returns why it could
   * not, if it could not.
   */
  async start(userId: string, players: string[]) {
    let game = this.game;
    if (!game) {
      game = this.game = {
        startedBy: userId,
        startedAt: Date.now(),
        start: Promise.withResolvers(),
        playing: false,
        presses: 0,
        messages: new Set(),
        posting: 0,
        posted: Promise.resolve(),
      };
      this.expire(game, this.timeouts.startMs, "start timeout");
      this.host.changed();
      this.host.sendMedia({ type: "doom", on: true });
      // Looked up now, so the first presses don't wait on them.
      for (const player of players) void this.name(player);
    }
    const failed = await game.start.promise;
    if (failed) return failed;
    try {
      await this.postControls(game);
    } catch (error) {
      if (!game.controls) this.end("controls failed", undefined, game);
      throw error;
    }
    if (this.game !== game) return doomIsOver;
  }

  /** The player moved to another channel, so the buttons go there too. */
  async moved() {
    const game = this.game;
    if (!game?.playing) return;
    try {
      await this.postControls(game);
    } catch {
      this.end("controls failed", undefined, game);
    }
  }

  /** Presses a button in the game. False if there is no game to play. */
  async press(userId: string, id: DoomButtonId) {
    const game = this.game;
    if (!game?.playing) return false;
    game.presses++;
    this.expire(game, this.timeouts.idleMs, "idle");
    const name = await this.name(userId);
    if (this.game === game)
      this.host.sendMedia({ type: "doom_press", button: id, name });
    return true;
  }

  mediaEvent(type: string) {
    const game = this.game;
    if (!game) return;
    if (type === "doom_failed") this.end("failed");
    if (type !== "doom_started" || game.playing) return;
    game.playing = true;
    this.expire(game, this.timeouts.idleMs, "idle");
    this.host.audit("doom.started", game.startedBy, {});
    game.start.resolve(undefined);
  }

  /** Ends the game, if one is on, and takes its buttons away. */
  end(reason: string, userId?: string, only = this.game) {
    const game = this.game;
    if (!game || game !== only) return;
    this.game = undefined;
    clearTimeout(game.timer);
    this.host.sendMedia({ type: "doom", on: false });
    game.start.resolve(notStarted);
    if (game.controls) void this.remove(game.controls);
    if (game.playing)
      this.host.audit("doom.ended", userId, {
        reason,
        presses: game.presses,
        seconds: Math.round((Date.now() - game.startedAt) / 1_000),
      });
    this.host.changed();
  }

  /**
   * Deletes buttons with no game behind them. False if they are going
   * already, as people mash them when a game ends.
   */
  async remove(message: DoomMessage) {
    if (this.removed.has(message.ts)) return false;
    this.removed.add(message.ts);
    if (!(await this.host.remove(message))) this.removed.delete(message.ts);
    return true;
  }

  private expire(game: DoomSession, ms: number, reason: string) {
    clearTimeout(game.timer);
    game.timer = setTimeout(() => this.end(reason, undefined, game), ms);
  }

  // One message at a time, so the one kept is the lowest in the thread.
  private postControls(game: DoomSession) {
    const posted = game.posted.then(() => this.postNext(game));
    game.posted = posted.catch(() => {});
    return posted;
  }

  private async postNext(game: DoomSession) {
    if (this.game !== game) return;
    game.posting++;
    let message: DoomMessage;
    try {
      message = await this.host.post(
        "Doom controls",
        doomControlBlocks(this.host.sessionId),
      );
    } finally {
      game.posting--;
    }
    game.messages.add(message.ts);
    // Whatever it stands in for goes: the last ones, or all of them if the
    // game ended while they were on their way.
    const old = this.game === game ? game.controls : message;
    if (this.game === game) game.controls = message;
    if (old) await this.remove(old);
  }

  /** A press doesn't wait long for a name Slack is slow to give. */
  private name(userId: string) {
    return Promise.race([
      this.host
        .name(userId)
        .then((name) => (name === userId ? "Someone" : name))
        .catch(() => "Someone"),
      Bun.sleep(1_000).then(() => "Someone"),
    ]);
  }
}
