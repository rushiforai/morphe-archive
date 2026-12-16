import { redactSecrets } from "./error-message.ts";
import { statusCodes } from "./native-media/status-codes.ts";

/** Tries to rejoin a huddle after the media dropped out of it, per drop. */
export const rejoinAttempts = 2;
/** The wait before each attempt, so a meeting being replaced can settle. */
export const rejoinBackoffMs = [2_000, 5_000];
/** At most this many drops a session rejoins after, in `rejoinWindowMs`. */
export const rejoinLimit = 3;
export const rejoinWindowMs = 60 * 60_000;
/** How long a session waiting on a rejoin stays restorable after a restart. */
export const rejoinResumeMs = 3 * 60_000;

/** Why the media connection ended, as `session.ended` and the log say it. */
export type MediaClose = {
  mediaEvent: string;
  mediaCode?: number;
  mediaCodeName?: string;
  mediaMessage?: string;
};

const codeNames = new Map<number, string>(
  Object.entries(statusCodes).map(([name, code]) => [code, name]),
);

// The bot left, was removed, or joined from somewhere else: nothing to rejoin.
const deliberateCodes = new Set<number>([
  statusCodes.left,
  statusCodes.attendeeRemoved,
  statusCodes.joinedFromAnotherDevice,
]);

/** The close details of a media `ended` or `fatal` event, made safe to send. */
export function mediaClose(
  type: string,
  details?: { code?: unknown; reason?: unknown; message?: unknown },
): MediaClose {
  const code =
    typeof details?.code === "number" && Number.isFinite(details.code)
      ? details.code
      : undefined;
  const text = [details?.reason, details?.message].find(
    (value): value is string => typeof value === "string" && Boolean(value),
  );
  return {
    mediaEvent: type,
    ...(code === undefined
      ? {}
      : { mediaCode: code, mediaCodeName: codeNames.get(code) ?? "unknown" }),
    ...(text ? { mediaMessage: redactSecrets(text).slice(0, 200) } : {}),
  };
}

/** True when the media ended because the bot was meant to be gone. */
export function deliberateMediaEnd(close: MediaClose) {
  return close.mediaCode !== undefined && deliberateCodes.has(close.mediaCode);
}

/**
 * Why a rejoin gave up, as `session.ended` says it: the huddle ended, nobody
 * is left in it, another session took it over meanwhile, or HuddleFM was
 * turned off in the channel or kept out of the huddle.
 */
export type RejoinGiveUpReason =
  | "huddle_ended"
  | "nobody_left"
  | "superseded"
  | "channel_blocked"
  | "huddle_blocked";

/** Thrown by a rejoin that has no point trying again: the huddle is over. */
export class RejoinGiveUp extends Error {
  override name = "RejoinGiveUp";

  constructor(
    message: string,
    readonly reason?: RejoinGiveUpReason,
    options?: ErrorOptions,
  ) {
    super(message, options);
  }
}

/** Thrown by a rejoin cut short by the app stopping: the session stays saved. */
export class RejoinCancelled extends Error {
  override name = "RejoinCancelled";
}

/**
 * What a session needs to rejoin its huddle by itself: index.ts gives each
 * coordinator one.
 */
export type HuddleRejoiner = {
  /** Spends one of the session's rejoins; false when it has none left. */
  take(): boolean;
  /**
   * Looks the huddle up again and joins its current meeting, restoring the
   * saved session into it. Throws RejoinGiveUp when the huddle is over or
   * empty, and RejoinCancelled when the app is stopping.
   */
  join(attempt: number): Promise<void>;
  /** Gives back the rejoin `take` spent, when there was nothing to rejoin. */
  refund?(): void;
  /**
   * The session gave its huddle up to another session: what the app keeps
   * for it can go, without the end a session comes to by itself.
   */
  retired?(): void;
  /** The wait before each attempt; rejoinBackoffMs unless a test says. */
  backoffMs?: number[];
};

/** Each session's rejoins, within the hour, so a crash loop can't spin. */
export class RejoinBudget {
  private used = new Map<string, number[]>();

  constructor(
    private limit = rejoinLimit,
    private windowMs = rejoinWindowMs,
  ) {}

  take(sessionId: string, now = Date.now()) {
    const recent = (this.used.get(sessionId) ?? []).filter(
      (at) => now - at < this.windowMs,
    );
    if (recent.length >= this.limit) {
      this.used.set(sessionId, recent);
      return false;
    }
    recent.push(now);
    this.used.set(sessionId, recent);
    return true;
  }

  /** Gives back the last rejoin spent, as it never got to rejoin. */
  refund(sessionId: string) {
    const used = this.used.get(sessionId);
    used?.pop();
    if (used && !used.length) this.used.delete(sessionId);
  }

  forget(sessionId: string) {
    this.used.delete(sessionId);
  }
}
