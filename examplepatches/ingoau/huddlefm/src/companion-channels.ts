import { logger } from "./logger.ts";
import type { SlackAppAdapter } from "./slack-app.ts";
import type { SlackHuddleAdapter } from "./slack-huddle.ts";
import { companionOptOutNotice, type Store } from "./store.ts";

const cleanupDelayMs = 10 * 60_000;
// A kick or delete Slack keeps refusing, such as one only admins may do, will
// never work, and retrying it forever spends the rate limit sessions share.
// This many tries span about half an hour, which outlasts a passing failure.
const maxCleanupAttempts = 12;
const log = logger.child({ component: "companion-channels" });

// Why a user is added: they started the session, they joined its huddle, or
// they asked to be, which adds even someone who turned controls channels off.
type InviteReason = "host" | "joined" | "asked";

export class CompanionChannels {
  private timer?: ReturnType<typeof setInterval>;
  private cleaning = false;
  private membership = new Map<string, Promise<void>>();
  // People who turned controls channels off but asked to be in a huddle's,
  // by its source channel, so a channel that replaces it adds them too.
  private requested = new Set<string>();
  // Each channel's source as first seen, for a channel since replaced.
  private sources = new Map<string, string>();

  constructor(
    private store: Store,
    private slack: Pick<
      SlackHuddleAdapter,
      | "ensureChannelAccess"
      | "createCompanionChannel"
      | "restrictCompanionPosting"
      | "inviteToChannel"
      | "removeFromChannel"
    >,
    private app: Pick<SlackAppAdapter, "dm" | "delete" | "channelMembers">,
    private userId: string,
  ) {}

  start() {
    this.timer = setInterval(() => void this.cleanup(), 5_000);
    void this.cleanup();
  }

  stop() {
    clearInterval(this.timer);
  }

  async prepare(sourceChannelId: string, hostId: string, force = false) {
    if (!force && (await this.slack.ensureChannelAccess(sourceChannelId)))
      return;
    let channelId = this.store.companionChannel(sourceChannelId);
    if (channelId && !(await this.slack.ensureChannelAccess(channelId))) {
      this.store.clearCompanionChannel(sourceChannelId);
      channelId = undefined;
    }
    return this.setup(
      channelId ?? (await this.create(sourceChannelId)),
      hostId,
    );
  }

  async replace(sourceChannelId: string, hostId: string) {
    this.store.clearCompanionChannel(sourceChannelId);
    return this.setup(await this.create(sourceChannelId), hostId);
  }

  private async setup(channelId: string, hostId: string) {
    await this.restrict(channelId, hostId);
    await this.add(channelId, hostId, "host").catch((error) => {
      this.abortSetup(channelId, [hostId]);
      throw error;
    });
    return channelId;
  }

  async activate(channelId: string, participantIds: string[]) {
    const allowed = new Set([this.userId, ...participantIds]);
    await Promise.all(
      [...new Set(participantIds)]
        .filter((userId) => userId !== this.userId)
        .map((userId) =>
          this.add(channelId, userId).catch(async (error) => {
            log.warn(
              {
                event: "participant_invite_failed",
                channelId,
                userId,
                err: error,
              },
              "Could not add huddle participant to companion channel",
            );
            await this.notify(
              userId,
              "I couldn’t add you to the HuddleFM controls channel. Ask the host to restart the session.",
            );
          }),
        ),
    );
    await this.app
      .channelMembers(channelId)
      .then((members) =>
        Promise.all(
          members
            .filter((userId) => !allowed.has(userId))
            .map((userId) => this.removeNow(channelId, userId)),
        ),
      )
      .catch((error) =>
        log.warn(
          { event: "membership_reconciliation_failed", channelId, err: error },
          "Could not reconcile companion channel membership",
        ),
      );
  }

  async add(
    channelId: string,
    userId: string,
    reason: InviteReason = "joined",
  ) {
    this.store.cancelCompanionRemoval(channelId, userId);
    await this.serialize(channelId, userId, () =>
      this.invite(channelId, userId, reason),
    );
  }

  /**
   * The user left the channel themselves, so the one they asked for no longer
   * holds.
   */
  left(channelId: string, userId: string) {
    this.requested.delete(this.requestKey(channelId, userId));
  }

  removeLater(channelId: string, userId: string, now = Date.now()) {
    // Leaving the huddle ends what they asked for in it.
    this.left(channelId, userId);
    if (userId !== this.userId)
      this.store.scheduleCompanionRemoval(
        channelId,
        userId,
        now + cleanupDelayMs,
      );
  }

  removeNow(channelId: string, userId: string) {
    const dueAt = Date.now();
    this.store.scheduleCompanionRemoval(channelId, userId, dueAt);
    return this.remove({ channelId, userId, dueAt, attempts: 0 });
  }

  endSession(sessionId: string, channelId: string, userIds: string[]) {
    const deadline = this.scheduleRemovals(channelId, userIds);
    this.store.scheduleSessionMessageCleanup(sessionId, deadline);
  }

  /**
   * Clears up a session's messages later, as at its end, but leaves its
   * members be: a session that took its huddle over shares their channel.
   */
  retireSession(sessionId: string) {
    this.store.scheduleSessionMessageCleanup(
      sessionId,
      Date.now() + cleanupDelayMs,
    );
  }

  abortSetup(channelId: string, userIds: string[]) {
    this.scheduleRemovals(channelId, new Set(userIds));
  }

  private scheduleRemovals(channelId: string, userIds: Iterable<string>) {
    const deadline = Date.now() + cleanupDelayMs;
    for (const userId of userIds) {
      this.left(channelId, userId);
      if (userId !== this.userId)
        this.store.scheduleCompanionRemoval(channelId, userId, deadline);
    }
    return deadline;
  }

  // A DM that is nice to have: nothing depends on it reaching the user.
  private notify(userId: string, text: string) {
    return this.app.dm(userId, text).catch(() => {});
  }

  abandonSession(sessionId: string) {
    const channelId = this.store.sessionCompanionChannel(sessionId);
    if (channelId)
      this.endSession(
        sessionId,
        channelId,
        this.store.sessionParticipants(sessionId),
      );
  }

  recordMessage(sessionId: string, channelId: string, messageTs: string) {
    this.store.recordSessionMessage(sessionId, channelId, messageTs);
  }

  private remove(job: {
    channelId: string;
    userId: string;
    dueAt: number;
    attempts: number;
  }) {
    return this.serialize(job.channelId, job.userId, async () => {
      if (
        this.store.companionRemovalDeadline(job.channelId, job.userId) !==
        job.dueAt
      )
        return;
      await this.slack.removeFromChannel(job.channelId, job.userId);
      const current = this.store.companionRemovalDeadline(
        job.channelId,
        job.userId,
      );
      if (current === undefined)
        await this.invite(job.channelId, job.userId, "joined");
      else if (current === job.dueAt) {
        this.store.completeCompanionRemoval(
          job.channelId,
          job.userId,
          job.dueAt,
        );
        this.left(job.channelId, job.userId);
      }
    });
  }

  private serialize(
    channelId: string,
    userId: string,
    operation: () => Promise<void>,
  ) {
    const key = `${channelId}:${userId}`;
    const pending = (this.membership.get(key) ?? Promise.resolve())
      .catch(() => {})
      .then(operation)
      .finally(() => {
        if (this.membership.get(key) === pending) this.membership.delete(key);
      });
    this.membership.set(key, pending);
    return pending;
  }

  private async invite(
    channelId: string,
    userId: string,
    reason: InviteReason,
  ) {
    const key = this.requestKey(channelId, userId);
    if (reason === "asked") this.requested.add(key);
    else if (
      userId !== this.userId &&
      !this.requested.has(key) &&
      !this.store.companionChannelsEnabled(userId)
    ) {
      if (
        reason === "host" &&
        this.store.markNoticeShown(userId, companionOptOutNotice)
      )
        await this.notify(
          userId,
          `You’ve turned off being added to controls channels, so I haven’t added you to <#${channelId}>, where the player for your huddle is. Mention me in the huddle’s thread to control the music, or with nothing else to be added for that huddle.`,
        );
      return;
    }
    const invited = await this.slack.inviteToChannel(channelId, userId);
    // Someone who asked hears back where they asked.
    if (!invited || userId === this.userId || reason === "asked") return;
    const sourceChannelId = this.store.sourceChannelForCompanion(channelId);
    await this.app
      .dm(userId, inviteNotice(channelId, sourceChannelId, reason))
      .catch((error) => {
        log.warn(
          { event: "invite_notice_failed", channelId, userId, err: error },
          "Could not tell user they were added to the companion channel",
        );
      });
  }

  private requestKey(channelId: string, userId: string) {
    const known = this.store.sourceChannelForCompanion(channelId);
    if (known) this.sources.set(channelId, known);
    const sourceChannelId = known ?? this.sources.get(channelId) ?? channelId;
    return `${sourceChannelId}:${userId}`;
  }

  private async create(sourceChannelId: string) {
    const channelId = await this.slack.createCompanionChannel(sourceChannelId);
    this.store.setCompanionChannel(sourceChannelId, channelId);
    return channelId;
  }

  private async restrict(channelId: string, hostId: string) {
    await this.slack
      .restrictCompanionPosting(channelId, this.userId)
      .catch(async (error) => {
        log.warn(
          { event: "posting_restriction_failed", channelId, err: error },
          "Could not restrict companion channel posting",
        );
        await this.notify(
          hostId,
          `I couldn’t restrict posting in <#${channelId}>, so anyone in it can post there. You can change this in the channel’s settings.`,
        );
      });
  }

  private async cleanup(now = Date.now()) {
    if (this.cleaning) return;
    this.cleaning = true;
    await Promise.all([
      ...this.store.dueCompanionRemovals(now).map(async (job) => {
        try {
          await this.remove(job);
        } catch (error) {
          const attempts = job.attempts + 1;
          const abandoned = attempts >= maxCleanupAttempts;
          if (abandoned)
            this.store.completeCompanionRemoval(
              job.channelId,
              job.userId,
              job.dueAt,
            );
          else
            this.store.retryCompanionRemoval(
              job.channelId,
              job.userId,
              job.dueAt,
              attempts,
              now + retryDelay(attempts),
            );
          log.warn(
            { event: "member_cleanup_failed", ...job, abandoned, err: error },
            "Could not remove companion channel member",
          );
        }
      }),
      ...this.store.dueSessionMessages(now).map(async (job) => {
        try {
          // Reclaim after the due read so activateSession() clearing
          // delete_at/next_attempt_at can cancel deletion of a restored player.
          if (
            !this.store.claimDueSessionMessage(
              job.channelId,
              job.messageTs,
              now,
            )
          )
            return;
          await this.app.delete(job.channelId, job.messageTs);
          this.store.completeSessionMessage(job.channelId, job.messageTs);
        } catch (error) {
          const attempts = job.attempts + 1;
          const abandoned = attempts >= maxCleanupAttempts;
          // activateSession may have cleared cleanup while delete was in flight.
          if (
            this.store.claimDueSessionMessage(job.channelId, job.messageTs, now)
          ) {
            if (abandoned)
              this.store.completeSessionMessage(job.channelId, job.messageTs);
            else
              this.store.retrySessionMessage(
                job.channelId,
                job.messageTs,
                attempts,
                now + retryDelay(attempts),
              );
          }
          log.warn(
            { event: "message_cleanup_failed", ...job, abandoned, err: error },
            "Could not delete companion channel message",
          );
        }
      }),
    ]).finally(() => {
      this.cleaning = false;
    });
  }
}

function inviteNotice(
  channelId: string,
  sourceChannelId: string | undefined,
  reason: InviteReason,
) {
  const cause = reason === "host" ? "You invited me to" : "You joined";
  const where = sourceChannelId ? ` in <#${sourceChannelId}>` : "";
  return `${cause} a huddle${where}, so I've added you to <#${channelId}> to control the music.`;
}

function retryDelay(attempts: number) {
  return Math.min(5 * 60_000, 5_000 * 2 ** Math.min(attempts - 1, 6));
}
