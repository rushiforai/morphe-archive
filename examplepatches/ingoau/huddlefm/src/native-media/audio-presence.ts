import { contentSuffix } from "./content-shares.ts";
import { slackUserId } from "./data-channel.ts";
import type { SignalFrame } from "./signaling.ts";

export type PresenceChange = {
  change: "joined" | "left";
  attendeeId: string;
  /** The Slack user behind the attendee, when Chime names one. */
  userId?: string;
  /** How many of this user's attendees are still connected after it. */
  userAttendees: number;
  /** Chime marked the stream dropped rather than left. */
  dropped?: boolean;
  /** Not seen again after the bot's own connection was rebuilt. */
  afterReconnect?: boolean;
};

export type UserPresenceChange = {
  change: "joined" | "left";
  userId: string;
  /** Chime marked the stream dropped rather than left. */
  dropped?: boolean;
  /** Not seen again after the bot's own connection was rebuilt. */
  afterReconnect?: boolean;
};

export type AudioPresenceOptions = {
  resyncMs?: number;
  /** Fires once per Slack user when their first device joins or last leaves. */
  onUserChange?: (change: UserPresenceChange) => void;
};

/**
 * Follows who is connected to the meeting's audio, from the attendee presence
 * Chime sends, so the logs show when someone's audio joined or dropped. Slack's
 * participant list and its member events are a separate view of the huddle;
 * this is what the bot actually hears.
 *
 * Each device is its own attendee. Screen shares and the bot's own attendees
 * are left out.
 */
export class AudioPresence {
  private streams = new Map<number, string>();
  private attendees = new Map<string, string | undefined>();
  private users = new Set<string>();
  // After a rebuilt connection, Chime lists everyone again once it has
  // joined. Attendees from before it that aren't listed again by the deadline,
  // counted from that listing, have left.
  private unconfirmed?: Set<string>;
  private resyncTimer?: ReturnType<typeof setTimeout>;
  private resyncMs: number;
  private onUserChange?: (change: UserPresenceChange) => void;

  constructor(
    private selfId: string,
    private onChange: (change: PresenceChange) => void,
    options: number | AudioPresenceOptions = 10_000,
  ) {
    if (typeof options === "number") {
      this.resyncMs = options;
    } else {
      this.resyncMs = options.resyncMs ?? 10_000;
      this.onUserChange = options.onUserChange;
    }
  }

  handle(frame: SignalFrame) {
    const streams = frame.audio_stream_id_info?.streams;
    if (!streams?.length) return;
    // The first listing of a new session: only now has Chime started to say
    // who is here, however long the connection took to come back.
    if (this.unconfirmed && !this.resyncTimer)
      this.resyncTimer = setTimeout(() => this.settle(), this.resyncMs);
    for (const stream of streams) {
      const attendeeId = stream.attendee_id;
      if (attendeeId) {
        this.streams.set(stream.audio_stream_id, attendeeId);
        if (!this.tracked(attendeeId)) continue;
        this.unconfirmed?.delete(attendeeId);
        if (this.attendees.has(attendeeId)) {
          if (this.attendees.get(attendeeId) === undefined) {
            const userId = slackUserId(stream.external_user_id);
            if (userId) {
              this.attendees.set(attendeeId, userId);
              if (!this.users.has(userId)) {
                this.users.add(userId);
                this.onUserChange?.({ change: "joined", userId });
              }
            }
          }
          continue;
        }
        const userId = slackUserId(stream.external_user_id);
        this.attendees.set(attendeeId, userId);
        this.report("joined", attendeeId, userId);
        continue;
      }
      // An entry with neither an attendee nor a mute state means the stream
      // left.
      if (stream.muted !== undefined) continue;
      const left = this.streams.get(stream.audio_stream_id);
      this.streams.delete(stream.audio_stream_id);
      // Another stream may still carry the same attendee.
      if (
        !left ||
        !this.attendees.has(left) ||
        [...this.streams.values()].includes(left)
      )
        continue;
      this.unconfirmed?.delete(left);
      const userId = this.attendees.get(left);
      this.attendees.delete(left);
      this.report(
        "left",
        left,
        userId,
        stream.dropped ? { dropped: true } : {},
      );
    }
  }

  /**
   * A new signaling session is starting, which lists everyone again. Keeps
   * who was here, so the new listing logs only real changes.
   */
  reset() {
    this.streams.clear();
    this.unconfirmed = this.attendees.size
      ? new Set(this.attendees.keys())
      : undefined;
    this.stop();
  }

  stop() {
    clearTimeout(this.resyncTimer);
    this.resyncTimer = undefined;
  }

  private settle() {
    this.resyncTimer = undefined;
    const missing = this.unconfirmed ?? new Set<string>();
    this.unconfirmed = undefined;
    // Gone all at once, so each line counts the devices left after all of
    // them.
    const gone = [...missing].map(
      (attendeeId) => [attendeeId, this.attendees.get(attendeeId)] as const,
    );
    for (const [attendeeId] of gone) this.attendees.delete(attendeeId);
    for (const [attendeeId, userId] of gone)
      this.report("left", attendeeId, userId, { afterReconnect: true });
  }

  private tracked(attendeeId: string) {
    return (
      !attendeeId.endsWith(contentSuffix) &&
      attendeeId !== this.selfId &&
      attendeeId !== `${this.selfId}${contentSuffix}`
    );
  }

  private report(
    change: PresenceChange["change"],
    attendeeId: string,
    userId: string | undefined,
    extra: Pick<PresenceChange, "dropped" | "afterReconnect"> = {},
  ) {
    const userAttendees = userId
      ? [...this.attendees.values()].filter((id) => id === userId).length
      : 0;
    let userChange: UserPresenceChange | undefined;
    if (userId) {
      if (change === "joined" && !this.users.has(userId)) {
        this.users.add(userId);
        userChange = { change: "joined", userId };
      } else if (
        change === "left" &&
        userAttendees === 0 &&
        this.users.has(userId)
      ) {
        this.users.delete(userId);
        userChange = { change: "left", userId, ...extra };
      }
    }
    this.onChange({
      change,
      attendeeId,
      ...(userId ? { userId } : {}),
      userAttendees,
      ...extra,
    });
    if (userChange) this.onUserChange?.(userChange);
  }
}
