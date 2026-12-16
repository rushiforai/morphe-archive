import type { AuditLog } from "./audit-log.ts";

export type JoinSource =
  "invite" | "mention" | "auto_join" | "manual_restore" | "local_api";

export const USER_IN_ANOTHER_HUDDLE_REASON = "user_in_another_huddle" as const;

export const defaultLeaveRecheckDelayMs = 1_500;
export const defaultRecentLeaveWindowMs = 10_000;

export const CHANNEL_BLOCKED_REASON = "channel_blocked" as const;

/** Whoever ended the huddle's session kept HuddleFM out of it until it ends. */
export const HUDDLE_BLOCKED_REASON = "huddle_blocked" as const;

export type JoinRefusedReason =
  | typeof USER_IN_ANOTHER_HUDDLE_REASON
  | typeof CHANNEL_BLOCKED_REASON
  | typeof HUDDLE_BLOCKED_REASON;

/** The button that turns HuddleFM back on in a channel it was refused in. */
export const allowChannelAction = "allow_channel";

/** The button that lets HuddleFM back into a huddle it was kept out of. */
export const allowHuddleAction = "allow_huddle";

export function joinRefusedMessage(
  source: JoinSource,
  reason: JoinRefusedReason = USER_IN_ANOTHER_HUDDLE_REASON,
  channelId?: string,
) {
  if (reason === CHANNEL_BLOCKED_REASON) {
    const where = channelId ? `<#${channelId}>` : "this channel";
    return `HuddleFM is turned off in ${where}, so I can’t start a session there.`;
  }
  if (reason === HUDDLE_BLOCKED_REASON)
    return "HuddleFM was kept out of the rest of this huddle when its session ended, so I can’t join it again. I can join the next huddle here.";
  if (source === "auto_join")
    return "I didn’t auto-join this huddle because you’re already in another huddle with HuddleFM.";
  if (source === "manual_restore")
    return "You’re already in a huddle with HuddleFM. Leave that huddle first before restoring another session.";
  return "You’re already in a huddle with HuddleFM. Leave that huddle first before starting another session.";
}

/**
 * What to tell someone HuddleFM was refused to in a blocked channel: with a
 * button to turn it back on for whoever may.
 */
export function channelBlockedNotice(
  source: JoinSource,
  channelId: string,
  canAllow: boolean,
) {
  const text = joinRefusedMessage(source, CHANNEL_BLOCKED_REASON, channelId);
  if (!canAllow) return { text };
  return {
    text,
    blocks: [
      {
        type: "section",
        text: {
          type: "mrkdwn",
          text: `${text} You can turn it back on.`,
        },
        accessory: {
          type: "button",
          action_id: allowChannelAction,
          text: { type: "plain_text", text: "Allow HuddleFM here" },
          style: "primary",
          value: channelId,
        },
      },
    ],
  };
}

/**
 * What to tell someone HuddleFM was refused to in a huddle it was kept out
 * of: with a button to let it back in for whoever may.
 */
export function huddleBlockedNotice(
  source: JoinSource,
  callId: string,
  canAllow: boolean,
) {
  const text = joinRefusedMessage(source, HUDDLE_BLOCKED_REASON);
  if (!canAllow)
    return {
      text: `${text} Channel managers and workspace admins can remove the block.`,
    };
  return {
    text,
    blocks: [
      {
        type: "section",
        text: {
          type: "mrkdwn",
          text: `${text} You can remove the block.`,
        },
        accessory: {
          type: "button",
          action_id: allowHuddleAction,
          text: { type: "plain_text", text: "Remove block" },
          style: "primary",
          value: callId,
        },
      },
    ],
  };
}

export type HuddleTarget = {
  channelId: string;
  callId?: string;
};

export type ActiveSessionSnapshot = {
  sessionId: string;
  channelId: string;
  callId: string;
  active: boolean;
  hasParticipant(userId: string): boolean;
};

export type InFlightJoin = {
  channelId: string;
  callId?: string;
  userIds: Set<string>;
};

export type HuddleConflict = {
  state: "active" | "joining";
  channelId: string;
  callId?: string;
  sessionId?: string;
};

/**
 * Remembers recent `MemberLeft` events per `(callId, userId)` for a short
 * window so a conflict check can tell when Slack's participant list may simply
 * be lagging behind a leave that just happened.
 */
export class RecentHuddleLeaves {
  private readonly entries = new Map<string, number>();

  constructor(private readonly windowMs = defaultRecentLeaveWindowMs) {}

  private key(callId: string, userId: string) {
    return `${callId}\0${userId}`;
  }

  private prune(now: number) {
    for (const [key, recordedAt] of this.entries) {
      if (now - recordedAt >= this.windowMs) this.entries.delete(key);
    }
  }

  record(callId: string, userId: string, now = Date.now()) {
    this.prune(now);
    this.entries.set(this.key(callId, userId), now);
  }

  has(callId: string | undefined, userId: string, now = Date.now()) {
    if (!callId) return false;
    const key = this.key(callId, userId);
    const recordedAt = this.entries.get(key);
    if (recordedAt === undefined) return false;
    if (now - recordedAt >= this.windowMs) {
      this.entries.delete(key);
      return false;
    }
    return true;
  }

  clearUser(callId: string, userId: string) {
    this.entries.delete(this.key(callId, userId));
  }

  clearCall(callId: string) {
    const prefix = `${callId}\0`;
    for (const key of this.entries.keys()) {
      if (key.startsWith(prefix)) this.entries.delete(key);
    }
  }
}

/** Whether two huddle targets refer to the same channel or call. */
export function sameHuddle(a: HuddleTarget, b: HuddleTarget) {
  return (
    a.channelId === b.channelId ||
    Boolean(a.callId && b.callId && a.callId === b.callId)
  );
}

/**
 * Finds another active or joining HuddleFM session that `userId` is already
 * part of, ignoring the target huddle itself and inactive sessions.
 */
export function findUserHuddleConflict(options: {
  userId: string;
  botUserId: string;
  target: HuddleTarget;
  activeSessions: Iterable<ActiveSessionSnapshot>;
  inFlightJoins: Iterable<InFlightJoin>;
}): HuddleConflict | undefined {
  if (!options.userId || options.userId === options.botUserId) return undefined;
  for (const session of options.activeSessions) {
    if (
      session.active &&
      !sameHuddle(session, options.target) &&
      session.hasParticipant(options.userId)
    ) {
      return {
        state: "active",
        channelId: session.channelId,
        callId: session.callId,
        sessionId: session.sessionId,
      };
    }
  }
  for (const join of options.inFlightJoins) {
    if (!sameHuddle(join, options.target) && join.userIds.has(options.userId)) {
      return {
        state: "joining",
        channelId: join.channelId,
        ...(join.callId ? { callId: join.callId } : {}),
      };
    }
  }
  return undefined;
}

/**
 * Checks whether `userId` is already in another huddle with HuddleFM and, if
 * not, runs `reserve()` synchronously in the same microtask turn as the final
 * check so two concurrent starts from the same user cannot both slip through.
 *
 * When local state shows a conflict with an active session, that session's
 * participants are reconciled against Slack before refusing so someone who
 * just left the other huddle (or whose leave event was dropped) isn't falsely
 * blocked. If `shouldRetryReconcile` returns true (e.g. a recent leave event
 * was seen or the reconcile snapshot was overtaken by a concurrent join), it
 * retries once after `retryDelayMs` while still keeping the check bounded.
 */
export async function reserveUserHuddleJoin<T>(options: {
  userId: string;
  botUserId: string;
  target: HuddleTarget;
  activeSessions: () => Iterable<ActiveSessionSnapshot>;
  inFlightJoins: () => Iterable<InFlightJoin>;
  reconcileSession: (
    sessionId: string,
  ) => Promise<{ overtaken?: boolean } | void>;
  shouldRetryReconcile?: (
    conflict: HuddleConflict,
    result: { overtaken?: boolean } | void,
  ) => boolean;
  retryDelayMs?: number;
  sleep?: (ms: number) => Promise<void>;
  reserve: () => T;
}): Promise<{ ok: true; value: T } | { ok: false; conflict: HuddleConflict }> {
  const reconciled = new Set<string>();
  while (true) {
    const conflict = findUserHuddleConflict({
      userId: options.userId,
      botUserId: options.botUserId,
      target: options.target,
      activeSessions: options.activeSessions(),
      inFlightJoins: options.inFlightJoins(),
    });
    if (!conflict) return { ok: true, value: options.reserve() };
    if (
      conflict.state !== "active" ||
      !conflict.sessionId ||
      reconciled.has(conflict.sessionId)
    )
      return { ok: false, conflict };
    reconciled.add(conflict.sessionId);
    const result = await options.reconcileSession(conflict.sessionId);
    if (options.shouldRetryReconcile?.(conflict, result)) {
      const stillConflicting = findUserHuddleConflict({
        userId: options.userId,
        botUserId: options.botUserId,
        target: options.target,
        activeSessions: options.activeSessions(),
        inFlightJoins: options.inFlightJoins(),
      });
      if (
        stillConflicting?.state === "active" &&
        stillConflicting.sessionId === conflict.sessionId
      ) {
        await (options.sleep ?? Bun.sleep)(
          options.retryDelayMs ?? defaultLeaveRecheckDelayMs,
        );
        await options.reconcileSession(conflict.sessionId);
      }
    }
  }
}

export function joinRefusedDetails(options: {
  source: JoinSource;
  target: HuddleTarget;
  conflict: HuddleConflict;
  restoredSessionId?: string;
}): Record<string, unknown> {
  return {
    reason: USER_IN_ANOTHER_HUDDLE_REASON,
    source: options.source,
    channelId: options.target.channelId,
    ...(options.target.callId ? { callId: options.target.callId } : {}),
    ...(options.restoredSessionId
      ? { restoredSessionId: options.restoredSessionId }
      : {}),
    activeChannelId: options.conflict.channelId,
    ...(options.conflict.callId
      ? { activeCallId: options.conflict.callId }
      : {}),
    ...(options.conflict.sessionId
      ? { activeSessionId: options.conflict.sessionId }
      : {}),
    activeState: options.conflict.state,
  };
}

/**
 * Records a refused huddle start in the audit log (which also sends it to
 * PostHog via captureAudit) and the structured application log.
 */
export function recordJoinRefused(options: {
  audit: Pick<AuditLog, "record">;
  log: { info(fields: Record<string, unknown>, message: string): void };
  userId: string;
  source: JoinSource;
  target: HuddleTarget;
  conflict: HuddleConflict;
  restoredSessionId?: string;
}) {
  const details = joinRefusedDetails({
    source: options.source,
    target: options.target,
    conflict: options.conflict,
    restoredSessionId: options.restoredSessionId,
  });
  options.audit.record("huddle.join_refused", options.userId, details);
  options.log.info(
    {
      event: "huddle_join_refused",
      userId: options.userId,
      ...details,
    },
    "Refused huddle join because the user is already in another huddle with HuddleFM",
  );
}
