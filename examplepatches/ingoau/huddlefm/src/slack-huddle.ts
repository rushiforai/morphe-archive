import { logger } from "./logger.ts";
import type { DuckingMode } from "./store.ts";
import { timeoutSignal } from "./timeouts.ts";
import {
  retryTransient,
  type RetryOptions,
  TransientNetworkError,
} from "./network-retry.ts";

const log = logger.child({ component: "slack-huddle" });

export type ChimeBootstrap = {
  sessionId: string;
  meeting: Record<string, unknown>;
  attendee: Record<string, unknown>;
  initialVolume: number;
  duckingMode: DuckingMode;
  /** How much later than the audio position the lyrics follow. */
  lyricsOffsetMs: number;
  bridgeToken: string;
  /** The largest screen share video mode sends. */
  video?: { maxHeight: number; maxFps: number };
};

export type JoinedHuddle = {
  huddleCallId: string;
  huddleId: string;
  huddleCreatorId: string;
  participantIds: string[];
  uiChannelId: string;
  uiThreadTs: string;
  sourceChannelId?: string;
  huddleThreadTs?: string;
  companionChannelId?: string;
  chimeMeeting: Record<string, unknown>;
  chimeAttendee: Record<string, unknown>;
};

export type ActiveHuddleRoom = {
  callId: string;
  participantIds: string[];
};

/** Slack reports huddle participants as user IDs or as membership objects. */
function participantIds(value: unknown) {
  if (!Array.isArray(value)) return [];
  return value.flatMap((entry) => {
    if (typeof entry === "string") return [entry];
    const userId = (entry as { user_id?: unknown } | null)?.user_id;
    return typeof userId === "string" ? [userId] : [];
  });
}

/** True when activity belongs to the session UI thread or the original huddle thread. */
export function roomOwnsThread(
  room: Pick<
    JoinedHuddle,
    "uiChannelId" | "uiThreadTs" | "sourceChannelId" | "huddleThreadTs"
  >,
  channelId: string,
  threadTs: string,
) {
  if (channelId === room.uiChannelId && threadTs === room.uiThreadTs)
    return true;
  return Boolean(
    room.sourceChannelId &&
    room.huddleThreadTs &&
    channelId === room.sourceChannelId &&
    threadTs === room.huddleThreadTs,
  );
}

export type HuddleEvent =
  | {
      type: "HuddleInvited";
      channelId: string;
      callId: string;
      inviterUserId: string;
      freeWilly?: Record<string, unknown>;
    }
  | {
      type: "ThreadActivity";
      channelId: string;
      threadTs: string;
      messageTs: string;
      userId: string;
      text: string;
    }
  | {
      type: "HuddleStarted";
      channelId: string;
      threadTs: string;
      callId: string;
      creatorUserId?: string;
      participantIds: string[];
    }
  | { type: "MemberLeft"; callId: string; userId: string }
  | { type: "MemberJoined"; callId: string; userId: string }
  | { type: "ChannelLeft"; channelId: string }
  | { type: "ChannelMemberJoined"; channelId: string; userId: string }
  | { type: "ChannelMemberLeft"; channelId: string; userId: string }
  | { type: "HuddleEnded"; callId: string }
  | {
      type: "DirectMessage";
      channelId: string;
      messageTs: string;
      userId: string;
      text: string;
      botId?: string;
    };

function object(value: unknown, name: string) {
  if (!value || typeof value !== "object" || Array.isArray(value)) {
    throw new Error(`Slack response is missing ${name}`);
  }
  return value as Record<string, unknown>;
}

function text(value: unknown, name: string) {
  if (typeof value !== "string" || !value)
    throw new Error(`Slack response is missing ${name}`);
  return value;
}

// Throws unless Slack answered ok, or with an error after which retrying
// could never change the outcome.
function checked(
  method: string,
  result: Record<string, unknown>,
  settled: readonly string[] = [],
) {
  if (result.ok !== true && !settled.includes(String(result.error)))
    throw new Error(
      `${method} failed: ${String(result.error ?? "unknown_error")}`,
    );
  return result;
}

function formData(fields: Record<string, string>) {
  const form = new FormData();
  for (const [key, value] of Object.entries(fields)) form.set(key, value);
  return form;
}

// Fields the Slack desktop client sends alongside its own API calls.
function clientFields(reason: string) {
  return {
    _x_reason: reason,
    _x_mode: "online",
    _x_sonic: "true",
    _x_app_name: "client",
  };
}

function chimeMeeting(value: unknown, name: string) {
  const meeting = { ...object(value, name) };
  if (meeting.MeetingFeatures === null) delete meeting.MeetingFeatures;
  return meeting;
}

export async function authTest(
  workspaceUrl: string,
  token: string,
  cookie?: string,
) {
  const response = await fetch(new URL("/api/auth.test", workspaceUrl), {
    method: "POST",
    headers: cookie ? { cookie: `d=${cookie}` } : undefined,
    body: new URLSearchParams({ token }),
    signal: timeoutSignal("auth.test", 15_000),
  });
  // Slack answers a bad token with `ok: false`; an outage, or something on
  // the way that is not Slack yet, answers with an error status or a page.
  if (response.status === 429 || response.status >= 500)
    throw new TransientNetworkError(
      `auth.test answered HTTP ${response.status}`,
    );
  let result: {
    ok?: boolean;
    error?: string;
    user_id?: string;
    team_id?: string;
  };
  try {
    result = (await response.json()) as typeof result;
  } catch (error) {
    // A page in place of Slack's answer is something on the way, such as a
    // captive portal, unless the request itself was wrong.
    const message = `auth.test answered HTTP ${response.status} without JSON`;
    if (response.status >= 400) throw new Error(message, { cause: error });
    throw new TransientNetworkError(message, { cause: error });
  }
  return { ...result, status: response.status };
}

export function normalizeJoinResponse(raw: unknown): JoinedHuddle {
  const root = checked("rooms.join", object(raw, "response"));
  const call = object(root.call, "call");
  const freeWilly = object(call.free_willy, "call.free_willy");
  const canvas = object(root.canvas, "canvas");
  const huddle = object(root.huddle, "huddle");

  return {
    huddleCallId: text(call.call_id, "call.call_id"),
    huddleId: text(huddle.id, "huddle.id"),
    huddleCreatorId: text(huddle.created_by, "huddle.created_by"),
    participantIds: participantIds(huddle.participants),
    uiChannelId: text(canvas.thread_channel_id, "canvas.thread_channel_id"),
    uiThreadTs: text(canvas.root_thread_ts, "canvas.root_thread_ts"),
    chimeMeeting: chimeMeeting(freeWilly.meeting, "call.free_willy.meeting"),
    chimeAttendee: object(freeWilly.attendee, "call.free_willy.attendee"),
  };
}

export function normalizeInvitedJoinResponse(
  raw: unknown,
  channelId: string,
  freeWilly: Record<string, unknown>,
): JoinedHuddle {
  const root = checked(
    "screenhero.rooms.info",
    object(raw, "screenhero.rooms.info response"),
  );
  const room = object(root.room, "room");
  const callId = text(room.id, "room.id");

  return {
    huddleCallId: callId,
    huddleId: callId,
    huddleCreatorId: text(room.created_by, "room.created_by"),
    participantIds: participantIds(room.participants),
    uiChannelId: channelId,
    uiThreadTs: text(
      room.thread_root_ts ?? room.canvas_thread_ts,
      "room.thread_root_ts",
    ),
    chimeMeeting: chimeMeeting(freeWilly.meeting, "free_willy.meeting"),
    chimeAttendee: object(freeWilly.attendee, "free_willy.attendee"),
  };
}

export function channelAccess(channel?: {
  is_member?: boolean;
  is_private?: boolean;
  is_archived?: boolean;
}) {
  if (channel?.is_archived) return "decline";
  if (channel?.is_member) return "ready";
  return !channel || channel.is_private ? "decline" : "join";
}

/**
 * Whether anyone in the workspace could see the channel: not a DM, group DM
 * or private channel. Only Slack saying so outright counts, so a channel
 * described without its privacy counts as private.
 */
export function isPublicChannel(channel?: {
  is_private?: boolean;
  is_im?: boolean;
  is_mpim?: boolean;
}) {
  return channel?.is_private === false && !channel.is_im && !channel.is_mpim;
}

// Slack's role ID for a channel manager.
const channelManagerRoleId = "Rl0A";

/** The channel managers in an admin.roles.entity.listAssignments response. */
export function channelManagerIds(response: Record<string, unknown>) {
  const assignments = response.role_assignments;
  if (!Array.isArray(assignments)) return [];
  return assignments.flatMap((assignment) => {
    const { role_id: roleId, users } = (assignment ?? {}) as {
      role_id?: unknown;
      users?: unknown;
    };
    if (roleId !== channelManagerRoleId || !Array.isArray(users)) return [];
    return users.filter((user): user is string => typeof user === "string");
  });
}

// Kick outcomes after which the member can never be removed by retrying.
const kickSettledErrors = [
  "not_in_channel",
  "user_not_in_channel",
  "channel_not_found",
  "is_archived",
];

// Reaction removal outcomes that already leave the reaction off the message.
const unreactSettledErrors = [
  "no_reaction",
  "message_not_found",
  "channel_not_found",
];

// Room lookup outcomes that mean the room is gone or inaccessible, rather than
// a transient failure worth retrying. Slack returns `rooms_unauthorized_room`
// for unknown or inaccessible rooms; the others are defensive.
const roomInfoSettledErrors = [
  "rooms_unauthorized_room",
  "room_not_found",
  "invalid_room",
  "missing_room",
];

const maxCachedActiveCalls = 500;

function record(value: unknown): Record<string, unknown> | undefined {
  return value && typeof value === "object" && !Array.isArray(value)
    ? (value as Record<string, unknown>)
    : undefined;
}

function nonEmptyString(value: unknown) {
  return typeof value === "string" && value ? value : undefined;
}

export function companionChannelName(channelId: string, suffix?: string) {
  return `huddlefm-${channelId.toLowerCase()}${suffix ? `-${suffix}` : ""}`;
}

export function companionChannelRequest(name: string, teamId?: string) {
  return { name, is_private: "true", ...(teamId ? { team_id: teamId } : {}) };
}

export function companionPostingPrefs(userId: string) {
  return {
    who_can_post: `type:admin,user:${userId}`,
    can_thread: `type:admin,user:${userId}`,
    enable_at_here: "true",
    enable_at_channel: "true",
  };
}

/** Membership and control events can run during recovery, but starting
 * another session must wait for the saved sessions to claim their calls. */
export function afterHuddleStartup(
  handle: (event: HuddleEvent) => void,
  ready: Promise<void>,
  restored: Promise<void>,
) {
  let started = false;
  let recovered = false;
  const pending = new Set<
    Extract<HuddleEvent, { type: "HuddleInvited" | "HuddleStarted" }>
  >();
  void ready.then(() => {
    started = true;
  });
  void restored.then(() => {
    recovered = true;
  });
  return (event: HuddleEvent) => {
    const join =
      event.type === "HuddleInvited" || event.type === "HuddleStarted";
    // An end can arrive while the first restore pass is still joining
    // other calls. Keep forwarding it to any already restored session.
    if (event.type === "HuddleEnded") {
      for (const queued of pending)
        if (queued.callId === event.callId) pending.delete(queued);
    }
    if (join ? recovered : started) return handle(event);
    if (join) pending.add(event);
    void (join ? restored : ready)
      .then(() => {
        if (!join || pending.delete(event)) return handle(event);
      })
      .catch((err) =>
        log.warn(
          { event: "pending_huddle_event_failed", err },
          "Failed to process an early huddle event",
        ),
      );
  };
}

export class SlackHuddleAdapter {
  private socket?: WebSocket;
  private pingTimer?: ReturnType<typeof setInterval>;
  private reconnectTimer?: ReturnType<typeof setTimeout>;
  private reconnectAttempts = 0;
  private stopping = false;
  // While start() retries the first connection itself, a failed socket's
  // close must not also schedule one.
  private starting = false;
  // Slack answers every ping with a pong, so a link that has answered one is
  // never silent for several ping periods; one that is has been dropped
  // without a close.
  private pingIntervalMs = 5_000;
  private reconnectUrl?: string;
  private onEvent?: (event: HuddleEvent) => void;
  private publicChannels = new Map<string, Promise<boolean>>();
  // Active call IDs observed over the realtime socket, keyed by
  // `${channelId}:${threadTs}`, used as hints to verify with
  // screenhero.rooms.info without scanning thread history.
  private activeCallsByThread = new Map<string, string>();
  // A membership event can overtake a speculative room lookup before a
  // coordinator exists to receive the event.
  private readonly inviteLookups = new Map<string, symbol>();
  // Fired after every successful (re)connect, so consumers can resync state
  // for events the previous socket may have dropped.
  onConnected?: () => void;

  constructor(
    private config: {
      workspaceUrl: string;
      xoxc: string;
      xoxd: string;
      teamId?: string;
      mediaRegion: string;
    },
  ) {}

  async start(onEvent: (event: HuddleEvent) => void, retry?: RetryOptions) {
    this.stopping = false;
    this.onEvent = onEvent;
    this.starting = true;
    try {
      await retryTransient(
        "slack_huddle_connect",
        () => this.connectUnlessStopped(),
        retry,
      );
    } finally {
      this.starting = false;
    }
    log.info({ event: "started" }, "Slack huddle connection started");
  }

  stop() {
    this.stopping = true;
    clearInterval(this.pingTimer);
    clearTimeout(this.reconnectTimer);
    this.socket?.close();
    log.info({ event: "stopped" }, "Slack huddle connection stopped");
  }

  private async connectUnlessStopped() {
    if (this.stopping) throw new Error("Stopped before connecting");
    await this.connect();
  }

  private async connect() {
    const startedAt = Date.now();
    log.info(
      { event: "connection_started", attempt: this.reconnectAttempts + 1 },
      "Connecting Slack huddle realtime API",
    );
    const auth = await authTest(
      this.config.workspaceUrl,
      this.config.xoxc,
      this.config.xoxd,
    );
    if (!auth.ok || !auth.team_id)
      throw new Error(`Selfbot auth failed: ${auth.error ?? auth.status}`);

    // A reconnect_url dies with the connection that vended it, so spend it on
    // a single attempt: once it has expired, the next retry must fall back to
    // the gateway URL instead of looping on the dead one forever.
    const reconnectUrl = this.reconnectUrl;
    this.reconnectUrl = undefined;
    const url = reconnectUrl
      ? new URL(reconnectUrl)
      : this.gatewayUrl(auth.team_id);
    await new Promise<void>((resolve, reject) => {
      const socket = new WebSocket(url, {
        headers: { cookie: `d=${this.config.xoxd}` },
      } as never);
      this.socket = socket;
      let ready = false;
      let lastFrameAt = Date.now();
      // Silence only means a dead link once pongs are known to come back.
      let ponged = false;
      socket.addEventListener("message", (event) => {
        lastFrameAt = Date.now();
        let message;
        try {
          message = record(JSON.parse(String(event.data)));
        } catch (err) {
          log.warn(
            { event: "malformed_frame", err },
            "Ignoring malformed Slack huddle frame",
          );
          return;
        }
        if (!message) return;
        if (message.type === "pong") ponged = true;
        if (message.type === "hello") {
          ready = true;
          this.reconnectAttempts = 0;
          clearInterval(this.pingTimer);
          const staleAfterMs = this.pingIntervalMs * 3;
          this.pingTimer = setInterval(() => {
            const silentMs = Date.now() - lastFrameAt;
            if (ponged && silentMs >= staleAfterMs) {
              clearInterval(this.pingTimer);
              log.warn(
                { event: "connection_stale", silentMs },
                "Slack huddle connection went silent, terminating",
              );
              // A dead link never finishes a close handshake; terminating
              // fires "close" at once, which reconnects.
              (socket as unknown as { terminate(): void }).terminate();
              return;
            }
            socket.send(JSON.stringify({ type: "ping", id: Date.now() }));
          }, this.pingIntervalMs);
          log.info(
            { event: "connected", durationMs: Date.now() - startedAt },
            "Slack huddle realtime API connected",
          );
          resolve();
          return;
        }
        if (message.type === "reconnect_url" && typeof message.url === "string")
          this.reconnectUrl = message.url;
        try {
          const normalized = normalizeRealtimeEvent(message);
          this.trackRealtimeRoom(message, normalized);
          if (normalized) this.onEvent?.(normalized);
        } catch (err) {
          log.warn(
            {
              event: "invalid_event_ignored",
              realtimeType: String(message.type),
              err,
            },
            "Ignored invalid Slack huddle event",
          );
        }
      });
      socket.addEventListener("error", () => {
        log.warn(
          { event: "connection_error", ready },
          "Slack huddle connection error",
        );
        if (!ready)
          reject(
            new TransientNetworkError(
              "Private Slack realtime connection failed",
            ),
          );
      });
      socket.addEventListener("close", (event) => {
        if (this.socket === socket) this.inviteLookups.clear();
        if (!this.stopping)
          log.warn(
            {
              event: "connection_closed",
              code: event.code,
              reason: event.reason || undefined,
              ready,
            },
            "Slack huddle connection closed",
          );
        // A socket another has since replaced has nothing left to reconnect.
        if (this.socket === socket) this.scheduleReconnect();
        // A close before hello raises no error event; without this the caller
        // would wait forever. The reconnect is already scheduled above.
        if (!ready)
          reject(
            new TransientNetworkError(
              "Private Slack realtime connection closed early",
            ),
          );
      });
    });
    this.onConnected?.();
  }

  private gatewayUrl(enterpriseId: string) {
    const url = new URL("wss://wss-primary.slack.com/");
    const params = {
      token: this.config.xoxc,
      sync_desync: "1",
      slack_client: "desktop",
      start_args:
        "?agent=client&org_wide_aware=true&eac_cache_ts=true&cache_ts=0&name_tagging=true&only_self_subteams=true&connect_only=true&ms_latest=true",
      no_query_on_subscribe: "1",
      flannel: "3",
      lazy_channels: "1",
      gateway_server: `T${enterpriseId.slice(1)}-1`,
      enterprise_id: enterpriseId,
      batch_presence_aware: "1",
    };
    for (const [key, value] of Object.entries(params))
      url.searchParams.set(key, value);
    return url;
  }

  private scheduleReconnect() {
    clearInterval(this.pingTimer);
    if (this.stopping || this.starting || this.reconnectTimer) return;
    const delay = Math.min(30_000, 1_000 * 2 ** this.reconnectAttempts++);
    log.warn(
      { event: "reconnect_scheduled", delayMs: delay },
      "Slack huddle reconnect scheduled",
    );
    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = undefined;
      void this.connect().catch((error) => {
        log.error(
          { event: "reconnect_failed", err: error },
          "Slack huddle reconnect failed",
        );
        this.scheduleReconnect();
      });
    }, delay);
  }

  /**
   * Whether anyone in the workspace could see the channel. Asked as the bot's
   * session, which can read any channel the bot can, unlike the app token.
   * Channels Slack will not describe count as private. Answers are rechecked
   * after an hour, in case the channel has since changed.
   */
  isPublicChannel(channelId: string) {
    const cached = this.publicChannels.get(channelId);
    if (cached) return cached;
    const known = this.api("conversations.info", { channel: channelId }, [
      "channel_not_found",
    ])
      .then((info) => {
        setTimeout(() => {
          if (this.publicChannels.get(channelId) === known)
            this.publicChannels.delete(channelId);
        }, 60 * 60_000).unref();
        return (
          info.ok === true && isPublicChannel(object(info.channel, "channel"))
        );
      })
      .catch((error) => {
        log.warn(
          { event: "channel_lookup_failed", channelId, err: error },
          "Slack channel lookup failed",
        );
        this.publicChannels.delete(channelId);
        return false;
      });
    this.publicChannels.set(channelId, known);
    return known;
  }

  async ensureChannelAccess(channelId: string) {
    const info = await this.api("conversations.info", { channel: channelId }, [
      "channel_not_found",
    ]);
    if (info.ok !== true) return false;
    const access = channelAccess(object(info.channel, "channel"));
    if (access === "ready") {
      log.debug(
        { event: "channel_access_ready", channelId },
        "Channel accessible",
      );
      return true;
    }
    if (access === "decline") {
      log.info(
        { event: "channel_access_declined", channelId },
        "Private channel is inaccessible",
      );
      return false;
    }
    await this.api("conversations.join", { channel: channelId });
    log.info({ event: "channel_joined", channelId }, "Joined Slack channel");
    return true;
  }

  async createCompanionChannel(sourceChannelId: string) {
    let suffix: string | undefined;
    for (;;) {
      const name = companionChannelName(sourceChannelId, suffix);
      const result = await this.api(
        "conversations.create",
        companionChannelRequest(name, this.config.teamId),
        ["name_taken"],
      );
      if (result.ok === true) {
        const channelId = text(
          object(result.channel, "conversations.create.channel").id,
          "conversations.create.channel.id",
        );
        // The channel is usable without its topic, so a failed update is
        // logged rather than thrown, which would orphan the new channel.
        try {
          const topic = await this.call("conversations.setTopic", {
            channel: channelId,
            topic: `HuddleFM controls for <#${sourceChannelId}>. Membership and messages are managed automatically.`,
          });
          if (topic.ok !== true)
            log.warn(
              {
                event: "topic_failed",
                channelId,
                sourceChannelId,
                error: topic.error,
              },
              "Could not set companion channel topic",
            );
        } catch (err) {
          log.warn(
            { event: "topic_failed", channelId, sourceChannelId, err },
            "Could not set companion channel topic",
          );
        }
        return channelId;
      }
      suffix = crypto.randomUUID().replaceAll("-", "").slice(0, 6);
    }
  }

  async restrictCompanionPosting(channelId: string, userId: string) {
    const form = formData({
      token: this.config.xoxc,
      channel_id: channelId,
      prefs: JSON.stringify(companionPostingPrefs(userId)),
      ...clientFields("channel-options-ia-posting-permission-modal-contents"),
    });
    let error = "unknown_error";
    for (let attempt = 0; attempt < 5; attempt++) {
      const response = await this.post("/api/channels.prefs.set", form);
      let result: Record<string, unknown> | undefined;
      try {
        if (response.ok)
          result = object(await response.json(), "channels.prefs.set");
      } catch {
        result = { error: "invalid_response" };
      }
      if (result?.ok === true) return;
      error = String(result?.error ?? response.status);
      if (attempt < 4) await Bun.sleep(250 * 2 ** attempt);
    }
    throw new Error(`channels.prefs.set failed: ${error}`);
  }

  async inviteToChannel(channelId: string, userId: string) {
    const result = await this.api(
      "conversations.invite",
      { channel: channelId, users: userId },
      ["already_in_channel"],
    );
    return result.ok === true;
  }

  async removeFromChannel(channelId: string, userId: string) {
    await this.api(
      "conversations.kick",
      { channel: channelId, user: userId },
      kickSettledErrors,
    );
  }

  // The bot account reads channel managers the way Slack's own channel
  // details do; the official equivalent needs an Enterprise admin token.
  async channelManagers(channelId: string) {
    const result = await this.api("admin.roles.entity.listAssignments", {
      entity_id: channelId,
      ...clientFields("fetch-channel-managers"),
    });
    return channelManagerIds(result);
  }

  async activeHuddleRoom(
    channelId: string,
    threadTs: string,
    options?: { callId?: string; userId?: string },
  ) {
    const checkedCallIds = new Set<string>();
    const checkCall = async (
      callId: string,
      expectedThreadTs?: string,
    ): Promise<ActiveHuddleRoom | undefined> => {
      if (checkedCallIds.has(callId)) return;
      checkedCallIds.add(callId);
      const info = checked(
        "screenhero.rooms.info",
        await this.roomInfo(callId),
        roomInfoSettledErrors,
      );
      const room = activeRoomFromInfo(info, channelId, expectedThreadTs);
      if (room) {
        const infoRoom = record(info.room);
        const cacheThreadTs =
          expectedThreadTs ??
          nonEmptyString(infoRoom?.thread_root_ts) ??
          nonEmptyString(infoRoom?.canvas_thread_ts) ??
          threadTs;
        if (cacheThreadTs)
          this.rememberActiveCall(channelId, cacheThreadTs, room.callId);
        return room;
      }
      if (threadTs) {
        const key = `${channelId}:${threadTs}`;
        if (this.activeCallsByThread.get(key) === callId)
          this.activeCallsByThread.delete(key);
      }
      return;
    };

    // When the caller already knows the call ID (auto-join or restore), check
    // it authoritatively against the channel without requiring threadTs to
    // match, and let transient errors propagate so auto-rejoin can retry.
    if (options?.callId) {
      const room = await checkCall(options.callId);
      if (room) return room;
    }

    const cachedCallId = threadTs
      ? this.activeCallsByThread.get(`${channelId}:${threadTs}`)
      : undefined;
    if (cachedCallId) {
      try {
        const room = await checkCall(cachedCallId, threadTs);
        if (room) return room;
      } catch (err) {
        log.warn(
          {
            event: "cached_huddle_lookup_failed",
            channelId,
            threadTs,
            callId: cachedCallId,
            err,
          },
          "Cached huddle lookup failed; falling back",
        );
      }
    }

    // Fast path for ordinary top-level huddle threads (1 call, works even when
    // the cache is cold and the mentioning user is not in the huddle).
    if (threadTs) {
      const replies = await this.api("conversations.replies", {
        channel: channelId,
        ts: threadTs,
        limit: "1",
        inclusive: "true",
      });
      const rootRoom = activeHuddleRoom(replies, threadTs);
      if (rootRoom) {
        this.rememberActiveCall(channelId, threadTs, rootRoom.callId);
        return rootRoom;
      }
    }

    // Cold-cache fallback for huddles started inside an existing thread (whose
    // top message is not an active huddle_thread), resolved in O(1) via the
    // actor's active huddle call ID instead of paging through replies. On a
    // cold cache, a non-participant has no huddle_state_call_id and won't match
    // until a realtime event warms the cache.
    if (options?.userId && threadTs) {
      try {
        const userInfo = await this.api(
          "users.info",
          { user: options.userId },
          ["user_not_found"],
        );
        const userCallId = userHuddleCallId(userInfo);
        if (userCallId) {
          const room = await checkCall(userCallId, threadTs);
          if (room) return room;
        }
      } catch (err) {
        log.warn(
          {
            event: "user_huddle_lookup_failed",
            channelId,
            threadTs,
            userId: options.userId,
            err,
          },
          "User profile huddle lookup failed",
        );
      }
    }

    return;
  }

  private rememberActiveCall(
    channelId: string,
    threadTs: string,
    callId: string,
  ) {
    if (!channelId || !threadTs || !callId) return;
    const key = `${channelId}:${threadTs}`;
    this.activeCallsByThread.delete(key);
    this.activeCallsByThread.set(key, callId);
    if (this.activeCallsByThread.size > maxCachedActiveCalls) {
      const oldest = this.activeCallsByThread.keys().next().value;
      if (oldest) this.activeCallsByThread.delete(oldest);
    }
  }

  private forgetActiveCall(callId: string) {
    for (const [key, value] of this.activeCallsByThread) {
      if (value === callId) this.activeCallsByThread.delete(key);
    }
  }

  private trackRealtimeRoom(raw: unknown, normalized?: HuddleEvent) {
    if (
      normalized?.type === "MemberJoined" ||
      normalized?.type === "MemberLeft" ||
      normalized?.type === "HuddleEnded"
    )
      this.inviteLookups.delete(normalized.callId);
    if (normalized?.type === "HuddleStarted") {
      this.rememberActiveCall(
        normalized.channelId,
        normalized.threadTs,
        normalized.callId,
      );
      return;
    }
    if (normalized?.type === "HuddleEnded") {
      this.forgetActiveCall(normalized.callId);
      return;
    }
    const event = record(raw);
    if (!event) return;
    if (event.type !== "sh_room_join" && event.type !== "sh_room_update")
      return;
    const room = record(event.room);
    const huddle = record(event.huddle);
    if (!room && !huddle) return;
    const callId =
      nonEmptyString(event.call_id) ??
      nonEmptyString(room?.call_id) ??
      nonEmptyString(room?.id) ??
      nonEmptyString(huddle?.id);
    if (!callId) return;
    const endedAt = Number(room?.date_end ?? huddle?.date_end ?? 0);
    if (
      room?.has_ended === true ||
      huddle?.has_ended === true ||
      (Number.isFinite(endedAt) && endedAt > 0)
    ) {
      this.forgetActiveCall(callId);
      return;
    }
    const threadTs =
      nonEmptyString(room?.thread_root_ts) ??
      nonEmptyString(room?.canvas_thread_ts) ??
      nonEmptyString(huddle?.thread_root_ts) ??
      nonEmptyString(huddle?.canvas_thread_ts);
    const channels = Array.isArray(room?.channels)
      ? room.channels
      : Array.isArray(huddle?.channels)
        ? huddle.channels
        : undefined;
    if (!threadTs || !channels) return;
    for (const channelId of channels) {
      if (typeof channelId === "string" && channelId)
        this.rememberActiveCall(channelId, threadTs, callId);
    }
  }

  async react(channelId: string, messageTs: string, name: string) {
    await this.api(
      "reactions.add",
      { channel: channelId, timestamp: messageTs, name },
      ["already_reacted"],
    );
  }

  async unreact(channelId: string, messageTs: string, name: string) {
    await this.api(
      "reactions.remove",
      { channel: channelId, timestamp: messageTs, name },
      unreactSettledErrors,
    );
  }

  private async api(
    method: string,
    fields: Record<string, string>,
    settled?: readonly string[],
  ) {
    return checked(method, await this.call(method, fields), settled);
  }

  private async call(method: string, fields: Record<string, string>) {
    const startedAt = Date.now();
    const response = await this.post(
      `/api/${method}`,
      new URLSearchParams({ token: this.config.xoxc, ...fields }),
    );
    if (!response.ok) throw new Error(`${method} HTTP ${response.status}`);
    log.debug(
      { event: "api_completed", method, durationMs: Date.now() - startedAt },
      "Slack private API call completed",
    );
    return object(await response.json(), method);
  }

  private post(
    path: string,
    body: FormData | URLSearchParams,
    signal?: AbortSignal,
  ) {
    return fetch(new URL(path, this.config.workspaceUrl), {
      method: "POST",
      headers: { cookie: `d=${this.config.xoxd}` },
      body,
      signal,
    });
  }

  async join(channelId: string) {
    const startedAt = Date.now();
    log.info({ event: "join_started", channelId }, "Joining Slack huddle");
    const response = await this.post(
      "/api/rooms.join",
      formData({
        channel_id: channelId,
        regions: this.config.mediaRegion,
        token: this.config.xoxc,
        multidevice: "true",
      }),
    );
    if (!response.ok) throw new Error(`rooms.join HTTP ${response.status}`);
    const joined = normalizeJoinResponse(await response.json());
    this.rememberActiveCall(channelId, joined.uiThreadTs, joined.huddleCallId);
    log.info(
      {
        event: "join_completed",
        channelId,
        callId: joined.huddleCallId,
        huddleId: joined.huddleId,
        participants: joined.participantIds.length,
        durationMs: Date.now() - startedAt,
      },
      "Joined Slack huddle",
    );
    return joined;
  }

  // The channel check may grant access, or decline the invitation altogether.
  // Retry a speculative miss after it succeeds, and never record a call here.
  async prefetchInvitedRoom(callId: string) {
    const startedAt = Date.now();
    // Declined invitations never reach joinInvited. Bound their markers,
    // and use a fresh lookup if an invitation was superseded or evicted.
    if (this.inviteLookups.size >= maxCachedActiveCalls)
      this.inviteLookups.clear();
    const lookup = Symbol();
    this.inviteLookups.set(callId, lookup);
    try {
      const info = await this.roomInfo(callId, 1_500);
      // Slack can report success before the thread has been created.
      // Retry after the access check if any required room field is missing.
      const room = record(info.room);
      if (
        info.ok === true &&
        room?.id === callId &&
        nonEmptyString(room.created_by) &&
        nonEmptyString(room.thread_root_ts ?? room.canvas_thread_ts)
      )
        return { info, startedAt, lookup };
      log.debug(
        { event: "room_prefetch_missed", callId, error: info.error },
        "Room unavailable before access check",
      );
    } catch (err) {
      log.debug(
        { event: "room_prefetch_failed", callId, err },
        "Could not prefetch invited room",
      );
    }
  }

  async joinInvited(
    channelId: string,
    callId: string,
    freeWilly: Record<string, unknown>,
    prefetched?: ReturnType<SlackHuddleAdapter["prefetchInvitedRoom"]>,
  ) {
    const startedAt = Date.now();
    log.info(
      { event: "invite_join_started", channelId, callId },
      "Joining invited Slack huddle",
    );
    const snapshot = await prefetched;
    const current =
      snapshot && this.inviteLookups.get(callId) === snapshot.lookup;
    if (current) this.inviteLookups.delete(callId);
    const joined = normalizeInvitedJoinResponse(
      current && Date.now() - snapshot.startedAt < 2_000
        ? snapshot.info
        : await this.roomInfo(callId),
      channelId,
      freeWilly,
    );
    if (joined.huddleCallId !== callId)
      throw new Error("screenhero.rooms.info returned the wrong huddle");
    this.rememberActiveCall(channelId, joined.uiThreadTs, joined.huddleCallId);
    log.info(
      {
        event: "invite_join_completed",
        channelId,
        callId,
        participants: joined.participantIds.length,
        durationMs: Date.now() - startedAt,
      },
      "Joined invited Slack huddle",
    );
    return joined;
  }

  // The actual participants of a huddle, straight from Slack. Realtime member
  // events can miss joins and leaves, so this is the source of truth for
  // reconciling tracked participants.
  async participants(callId: string) {
    const response = checked(
      "screenhero.rooms.info",
      await this.roomInfo(callId),
    );
    const room = object(response.room, "room");
    // Reconciliation acts on this list, so a shape it cannot read has to
    // fail rather than pass for an empty huddle and evict everyone. A real
    // huddle is never empty while the bot is in it.
    if (!Array.isArray(room.participants))
      throw new Error("Slack response is missing room.participants");
    return participantIds(room.participants);
  }

  private async roomInfo(callId: string, timeoutMs = 10_000) {
    const response = await this.post(
      "/api/screenhero.rooms.info",
      formData({
        token: this.config.xoxc,
        room: callId,
        ...clientFields("all-calls-store/conditional-fetch"),
      }),
      // Reconciliation calls this on a timer, so a socket that dies without
      // closing has to surface as a failed pass rather than a hung one.
      timeoutSignal("slack.screenhero.rooms.info", timeoutMs),
    );
    if (!response.ok)
      throw new Error(`screenhero.rooms.info HTTP ${response.status}`);
    return object(await response.json(), "screenhero.rooms.info response");
  }

  async decline(channelId: string, callId: string) {
    const response = await this.post(
      "/api/rooms.inviteResponse",
      formData({
        token: this.config.xoxc,
        response: "decline",
        channel_id: channelId,
        room_id: callId,
        _x_reason: "respond-to-huddle-invite",
      }),
    );
    const result = object(await response.json(), "invite response");
    if (!response.ok || result.ok !== true)
      throw new Error(
        `rooms.inviteResponse failed: ${String(result.error ?? response.status)}`,
      );
    log.info(
      { event: "invite_declined", channelId, callId },
      "Declined huddle invitation",
    );
  }
}

export function normalizeRealtimeEvent(raw: unknown): HuddleEvent | undefined {
  const event = object(raw, "realtime event");
  if (event.type === "channel_left" && typeof event.channel === "string")
    return { type: "ChannelLeft", channelId: event.channel };
  if (
    (event.type === "member_joined_channel" ||
      event.type === "member_left_channel") &&
    typeof event.channel === "string" &&
    typeof event.user === "string"
  )
    return {
      type:
        event.type === "member_joined_channel"
          ? "ChannelMemberJoined"
          : "ChannelMemberLeft",
      channelId: event.channel,
      userId: event.user,
    };
  if (event.type === "huddle_invite") {
    const freeWilly =
      event.free_willy &&
      typeof event.free_willy === "object" &&
      !Array.isArray(event.free_willy)
        ? (event.free_willy as Record<string, unknown>)
        : undefined;
    return {
      type: "HuddleInvited",
      channelId: text(event.channel_id, "huddle_invite.channel_id"),
      callId: text(event.call_id, "huddle_invite.call_id"),
      inviterUserId: text(event.sender_user_id, "huddle_invite.sender_user_id"),
      ...(freeWilly ? { freeWilly } : {}),
    };
  }
  if (event.type === "message") {
    const subtype =
      typeof event.subtype === "string" ? event.subtype : undefined;
    const channelId =
      typeof event.channel === "string" ? event.channel : undefined;
    const im =
      event.channel_type === "im" ||
      (typeof channelId === "string" && channelId.startsWith("D"));
    if (im) {
      if (event.thread_ts) return;
      if (subtype && subtype !== "bot_message") return;
      const userId =
        typeof event.user === "string"
          ? event.user
          : typeof event.bot_id === "string"
            ? event.bot_id
            : undefined;
      if (userId && channelId && typeof event.ts === "string")
        return {
          type: "DirectMessage",
          channelId,
          messageTs: event.ts,
          userId,
          text: typeof event.text === "string" ? event.text : "",
          ...(typeof event.bot_id === "string" ? { botId: event.bot_id } : {}),
        };
      return;
    }
    // Slack posts a huddle message as it starts: a top-level "huddle_thread"
    // when it opens a new thread, or a "thread_broadcast" with a huddle room
    // object when it starts inside an existing thread (including one from an
    // earlier huddle).
    const room = record(event.room);
    const metadata = record(event.metadata);
    const isTopLevelHuddle =
      subtype === "huddle_thread" &&
      (!event.thread_ts || event.thread_ts === event.ts);
    const isThreadBroadcastHuddle =
      subtype === "thread_broadcast" &&
      Boolean(room) &&
      (!room?.call_family || room.call_family === "huddle") &&
      (!metadata?.event_type ||
        metadata.event_type === "slack_system.huddle.started") &&
      (room?.call_family === "huddle" ||
        metadata?.event_type === "slack_system.huddle.started");
    if (
      (isTopLevelHuddle || isThreadBroadcastHuddle) &&
      channelId &&
      typeof event.ts === "string"
    ) {
      const endedAt = Number(room?.date_end ?? 0);
      if (
        !room ||
        typeof room.id !== "string" ||
        !room.id ||
        room.has_ended === true ||
        (Number.isFinite(endedAt) && endedAt > 0)
      )
        return;
      const threadTs = isTopLevelHuddle
        ? event.ts
        : (nonEmptyString(event.thread_ts) ??
          nonEmptyString(room.thread_root_ts) ??
          nonEmptyString(room.canvas_thread_ts) ??
          event.ts);
      const creator =
        typeof room.created_by === "string"
          ? room.created_by
          : typeof event.user === "string"
            ? event.user
            : undefined;
      return {
        type: "HuddleStarted",
        channelId,
        threadTs,
        callId: room.id,
        ...(creator ? { creatorUserId: creator } : {}),
        participantIds: participantIds(room.participants),
      };
    }
    if (!subtype && event.thread_ts && event.user) {
      return {
        type: "ThreadActivity",
        channelId: text(event.channel, "message.channel"),
        threadTs: text(event.thread_ts, "message.thread_ts"),
        messageTs: text(event.ts, "message.ts"),
        userId: text(event.user, "message.user"),
        text: typeof event.text === "string" ? event.text : "",
      };
    }
  }
  if (event.type === "sh_room_leave" || event.type === "sh_room_join") {
    const room = event.room as Record<string, unknown> | undefined;
    const huddle = event.huddle as Record<string, unknown> | undefined;
    const callId = event.call_id ?? room?.call_id ?? room?.id ?? huddle?.id;
    if (typeof callId !== "string" || typeof event.user !== "string") return;
    return {
      type: event.type === "sh_room_join" ? "MemberJoined" : "MemberLeft",
      callId,
      userId: event.user,
    };
  }
  if (event.type === "sh_room_update") {
    const huddle = event.huddle as Record<string, unknown> | undefined;
    const room = event.room as Record<string, unknown> | undefined;
    const callId = room?.call_id ?? huddle?.id;
    if ((huddle?.has_ended || huddle?.date_end) && typeof callId === "string")
      return { type: "HuddleEnded", callId };
  }
}

export function activeHuddleRoom(
  raw: unknown,
  threadTs: string,
): ActiveHuddleRoom | undefined {
  const messages = object(raw, "replies").messages;
  if (!Array.isArray(messages)) return;
  const root = messages.find(
    (message) => (message as { ts?: unknown } | null)?.ts === threadTs,
  ) as Record<string, unknown> | undefined;
  if (
    root?.subtype !== "huddle_thread" ||
    !root.room ||
    typeof root.room !== "object"
  )
    return;
  const room = root.room as Record<string, unknown>;
  const endedAt = Number(room.date_end ?? 0);
  if (room.has_ended === true || (Number.isFinite(endedAt) && endedAt > 0))
    return;
  if (typeof room.id !== "string" || !room.id) return;
  return { callId: room.id, participantIds: participantIds(room.participants) };
}

/**
 * Extracts the active huddle room from a screenhero.rooms.info response when it
 * is still live and belongs to the given channel (and thread root, when
 * provided).
 */
export function activeRoomFromInfo(
  raw: unknown,
  channelId: string,
  threadTs?: string,
): ActiveHuddleRoom | undefined {
  const root = object(raw, "screenhero.rooms.info response");
  if (root.ok !== true) return;
  const room = record(root.room);
  if (!room) return;
  const endedAt = Number(room.date_end ?? 0);
  if (room.has_ended === true || (Number.isFinite(endedAt) && endedAt > 0))
    return;
  if (typeof room.id !== "string" || !room.id) return;
  if (!Array.isArray(room.channels) || !room.channels.includes(channelId))
    return;
  if (threadTs) {
    const threadRootTs = nonEmptyString(room.thread_root_ts);
    const canvasThreadTs = nonEmptyString(room.canvas_thread_ts);
    if (threadRootTs !== threadTs && canvasThreadTs !== threadTs) return;
  }
  return { callId: room.id, participantIds: participantIds(room.participants) };
}

/** Extracts the active huddle call ID from a users.info response, if any. */
export function userHuddleCallId(raw: unknown): string | undefined {
  const root = object(raw, "users.info response");
  if (root.ok !== true) return;
  const user = record(root.user);
  const profile = record(user?.profile);
  if (!profile || profile.huddle_state !== "in_a_huddle") return;
  return nonEmptyString(profile.huddle_state_call_id);
}

/**
 * True when the user is one of the huddle's current participants. Slack only
 * lists participants it knows about, so an empty list means we cannot tell and
 * the user gets the benefit of the doubt rather than a false rejection.
 */
export function huddleHasParticipant(room: ActiveHuddleRoom, userId: string) {
  return !room.participantIds.length || room.participantIds.includes(userId);
}

export async function verifySlackIdentity(
  config: {
    workspaceUrl: string;
    xoxp: string;
    xoxc: string;
    xoxd: string;
  },
  retry?: RetryOptions,
) {
  log.info(
    { event: "identity_verification_started" },
    "Verifying Slack credentials",
  );
  const auth = async (token: string, cookie?: string) => {
    const result = await authTest(config.workspaceUrl, token, cookie);
    if (!result.ok || !result.user_id)
      throw new Error(`auth.test failed: ${result.error ?? result.status}`);
    return result.user_id;
  };

  // Started before the network is up, as after a power cut, this waits for
  // it; a token Slack rejects still fails at once.
  // Each token is retried on its own, so either one Slack rejects ends this.
  const [appUserId, huddleUserId] = await Promise.all([
    retryTransient("verify_slack_app_token", () => auth(config.xoxp), retry),
    retryTransient(
      "verify_slack_huddle_token",
      () => auth(config.xoxc, config.xoxd),
      retry,
    ),
  ]);
  if (appUserId !== huddleUserId)
    throw new Error(
      "Slack app and huddle credentials belong to different users",
    );
  log.info(
    { event: "identity_verified", botUserId: appUserId },
    "Slack credentials verified",
  );
  return appUserId;
}
