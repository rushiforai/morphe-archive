import { WebClient } from "@slack/web-api";
import { logger } from "./logger.ts";
import { timeoutSignal } from "./timeouts.ts";
import {
  retryTransient,
  type RetryOptions,
  TransientNetworkError,
} from "./network-retry.ts";

const log = logger.child({ component: "slack-app" });

// Messages in the session's thread link to what they show, such as a video's
// Open video link, and an unfurled YouTube embed would bury the controls under
// a player nobody needs. Direct messages keep theirs: a saved song's preview
// is the point of it.
const noUnfurls = { unfurl_links: false, unfurl_media: false } as const;

// Deletion outcomes after which the message can never be removed by retrying.
const deleteSettledErrors = new Set([
  "message_not_found",
  "channel_not_found",
  "is_archived",
]);

// Slack reports why a call failed in the response body rather than the message.
export function slackErrorCode(error: unknown) {
  const data = (error as { data?: { error?: unknown } } | undefined)?.data;
  if (!data || typeof data !== "object" || !("error" in data)) return undefined;
  return String(data.error);
}

// Slack's answers that a call may work if tried again later.
const transientErrors = new Set([
  "ratelimited",
  "internal_error",
  "fatal_error",
  "service_unavailable",
  "request_timeout",
]);

/**
 * How long to wait before trying a failed call again, or nothing when trying
 * again would not help: Slack refused it outright, or it has failed too
 * often. A rate limit waits as long as Slack asks.
 */
export function slackRetryDelay(error: unknown, attempt: number) {
  const retryAfter = (error as { retryAfter?: unknown } | undefined)
    ?.retryAfter;
  if (typeof retryAfter === "number" && Number.isFinite(retryAfter))
    return Math.max(1, retryAfter) * 1_000;
  const code = slackErrorCode(error);
  if (code && !transientErrors.has(code)) return undefined;
  if (attempt > 5) return undefined;
  return Math.min(30_000, 1_000 * 2 ** (attempt - 1));
}

// Calls made while someone waits on the answer, such as opening a dialog,
// give up quickly rather than waiting out a rate limit: by then a trigger ID
// has expired, and the next player update replaces a missed one. A rate limit
// on this client also leaves the main one, and its other calls, running.
const interactiveOptions = {
  retryConfig: { retries: 1, minTimeout: 250, maxTimeout: 500 },
  rejectRateLimitedCalls: true,
  timeout: 15_000,
};

type Body = {
  type?: string;
  value?: string;
  action_id?: string;
  trigger_id?: string;
  response_url?: string;
  user?: { id?: string };
  channel?: { id?: string };
  container?: { channel_id?: string; message_ts?: string; thread_ts?: string };
  message?: { ts?: string; thread_ts?: string };
  actions?: {
    action_id?: string;
    value?: string;
    selected_option?: { value?: string };
    selected_conversation?: string;
  }[];
  view?: {
    id?: string;
    hash?: string;
    previous_view_id?: string;
    callback_id?: string;
    private_metadata?: string;
    state?: {
      values?: Record<
        string,
        Record<
          string,
          {
            value?: string;
            selected_user?: string;
            selected_option?: { value?: string };
            selected_options?: { value?: string }[];
          }
        >
      >;
    };
  };
};

export type Interaction = ReturnType<typeof normalizeInteraction>;

// Slack answers WebSocket pings but never sends application frames on an idle
// Socket Mode connection, so a half-open TCP link looks identical to a quiet
// one. Pinging on an interval and terminating when pongs stop is the only way
// to notice the server is gone; terminate() fires "close", which reconnects.
export const heartbeatIntervalMs = 10_000;
export const heartbeatTimeoutMs = 30_000;

// Bun's client WebSocket extends the DOM interface with ping frames, pong
// events, and terminate(); the DOM lib types do not know about them.
export type HeartbeatSocket = {
  ping(): void;
  terminate(): void;
  addEventListener(type: "pong", listener: () => void): void;
};

export function startHeartbeat(
  socket: HeartbeatSocket,
  options: {
    intervalMs?: number;
    timeoutMs?: number;
    onStale?: (silentMs: number) => void;
  } = {},
) {
  const intervalMs = options.intervalMs ?? heartbeatIntervalMs;
  const timeoutMs = options.timeoutMs ?? heartbeatTimeoutMs;
  let lastPongAt = Date.now();
  socket.addEventListener("pong", () => {
    lastPongAt = Date.now();
  });
  const timer = setInterval(() => {
    const silentMs = Date.now() - lastPongAt;
    if (silentMs >= timeoutMs) {
      clearInterval(timer);
      options.onStale?.(silentMs);
      socket.terminate();
      return;
    }
    try {
      socket.ping();
    } catch {
      // A socket that can no longer send will surface a close event itself.
    }
  }, intervalMs);
  return () => clearInterval(timer);
}

export function ackEnvelope(
  socket: Pick<WebSocket, "send"> & Partial<Pick<WebSocket, "readyState">>,
  envelopeId: string,
  payload?: unknown,
) {
  if (socket.readyState !== undefined && socket.readyState !== WebSocket.OPEN)
    return false;
  try {
    socket.send(
      JSON.stringify({
        envelope_id: envelopeId,
        ...(payload === undefined ? {} : { payload }),
      }),
    );
    return true;
  } catch {
    return false;
  }
}

export function normalizeInteraction(body: Body) {
  const action = body.actions?.[0];
  return {
    type: body.type ?? "unknown",
    userId: body.user?.id ?? "unknown",
    actionId:
      action?.action_id ??
      body.action_id ??
      body.view?.callback_id ??
      "unknown",
    value:
      action?.selected_option?.value ??
      action?.selected_conversation ??
      action?.value ??
      body.value ??
      "",
    channelId: body.container?.channel_id ?? body.channel?.id ?? "",
    messageTs: body.container?.message_ts ?? body.message?.ts ?? "",
    ...(body.message?.thread_ts || body.container?.thread_ts
      ? { threadTs: body.message?.thread_ts ?? body.container?.thread_ts }
      : {}),
    triggerId: body.trigger_id ?? "",
    ...(body.response_url ? { responseUrl: body.response_url } : {}),
    ...(body.view?.id
      ? { viewId: body.view.id, viewHash: body.view.hash ?? "" }
      : {}),
    ...(body.view?.previous_view_id
      ? { previousViewId: body.view.previous_view_id }
      : {}),
    metadata: body.view?.private_metadata ?? "",
    state: body.view?.state?.values ?? {},
  };
}

export class SlackAppAdapter {
  private socket?: WebSocket;
  private web: WebClient;
  private interactive: WebClient;
  private names = new Map<string, Promise<{ full: string; display: string }>>();
  private profiles = new Map<
    string,
    {
      expiresAt: number;
      promise: Promise<
        | {
            id: string;
            name?: string;
            realName?: string;
            avatar?: string;
            tz?: string;
            isBot?: boolean;
          }
        | undefined
      >;
    }
  >();
  private reconnectTimer?: ReturnType<typeof setTimeout>;
  private reconnectAttempts = 0;
  private stopHeartbeat?: () => void;
  private stopping = false;
  // While start() retries the first connection itself, a failed socket's
  // close must not also schedule one.
  private starting = false;
  onAction?: (interaction: Interaction) => void | Promise<void>;
  onSuggestion?: (interaction: Interaction) => Promise<unknown[]>;

  constructor(private config: { xapp: string; xoxp: string }) {
    this.web = new WebClient(config.xoxp);
    this.interactive = new WebClient(config.xoxp, interactiveOptions);
  }

  async start(retry?: RetryOptions) {
    this.stopping = false;
    this.starting = true;
    try {
      await retryTransient(
        "slack_app_connect",
        () => this.connectUnlessStopped(),
        retry,
      );
    } finally {
      this.starting = false;
    }
    log.info({ event: "started" }, "Slack app started");
  }

  async stop() {
    this.stopping = true;
    clearTimeout(this.reconnectTimer);
    this.stopHeartbeat?.();
    this.socket?.close();
    log.info({ event: "stopped" }, "Slack app stopped");
  }

  async post(
    channel: string,
    threadTs: string | undefined,
    text: string,
    blocks?: unknown[],
  ) {
    const result = await this.web.chat.postMessage({
      channel,
      thread_ts: threadTs || undefined,
      text,
      blocks: blocks as never,
      ...noUnfurls,
    });
    if (!result.ts) throw new Error("chat.postMessage returned no timestamp");
    log.debug(
      {
        event: "message_posted",
        channelId: channel,
        threadTs,
        messageTs: result.ts,
      },
      "Slack message posted",
    );
    return result.ts;
  }

  // An interactive update fails fast, for a message a later update replaces,
  // such as the player.
  async update(
    channel: string,
    ts: string,
    text: string,
    blocks: unknown[],
    options: { interactive?: boolean } = {},
  ) {
    await (options.interactive ? this.interactive : this.web).chat.update({
      channel,
      ts,
      text,
      blocks: blocks as never,
      // Not in chat.update's documented arguments, but an edit is unfurled
      // like a new message, so it carries them too.
      ...(noUnfurls as object),
    });
    log.debug(
      { event: "message_updated", channelId: channel, messageTs: ts },
      "Slack message updated",
    );
  }

  async updateCanvas(canvasId: string, markdown: string) {
    await this.web.apiCall("canvases.edit", {
      canvas_id: canvasId,
      changes: [
        {
          operation: "replace",
          document_content: { type: "markdown", markdown },
        },
      ],
    });
    log.debug({ event: "canvas_updated", canvasId }, "Slack Canvas updated");
  }

  async delete(channel: string, ts: string) {
    try {
      await this.web.chat.delete({ channel, ts });
    } catch (error) {
      const code = slackErrorCode(error);
      if (!code || !deleteSettledErrors.has(code)) throw error;
    }
    log.debug(
      { event: "message_deleted", channelId: channel, messageTs: ts },
      "Slack message deleted",
    );
  }

  async deleteOriginal(responseUrl: string) {
    await this.respond(responseUrl, { delete_original: true }, "deletion");
    log.debug(
      { event: "original_response_deleted" },
      "Slack original response deleted",
    );
  }

  private async respond(
    responseUrl: string,
    body: Record<string, unknown>,
    action: string,
  ) {
    const response = await fetch(responseUrl, {
      method: "POST",
      headers: { "content-type": "application/json" },
      body: JSON.stringify(body),
    });
    if (!response.ok)
      throw new Error(`response_url ${action} failed: ${response.status}`);
  }

  async ephemeral(
    channel: string,
    user: string,
    text: string,
    threadTs?: string,
    blocks?: unknown[],
  ) {
    await this.interactive.chat.postEphemeral({
      channel,
      user,
      text,
      thread_ts: threadTs || undefined,
      blocks: blocks as never,
    });
    log.debug(
      { event: "ephemeral_posted", channelId: channel, userId: user, threadTs },
      "Slack ephemeral message posted",
    );
  }

  async modal(triggerId: string, view: unknown) {
    const result = await this.interactive.views.open({
      trigger_id: triggerId,
      view: view as never,
    });
    log.debug(
      { event: "modal_opened", viewId: result.view?.id },
      "Slack modal opened",
    );
    return result.view;
  }

  async pushModal(triggerId: string, view: unknown) {
    const result = await this.interactive.views.push({
      trigger_id: triggerId,
      view: view as never,
    });
    log.debug({ event: "modal_pushed" }, "Slack modal pushed");
    return result.view;
  }

  async updateModal(viewId: string, hash: string | undefined, view: unknown) {
    const result = await this.viewsUpdate(viewId, hash, view).catch((error) => {
      // A hash names one version of a view, so anything else that updates the
      // view leaves ours behind and Slack answers `hash_conflict`. Sending no
      // hash means "update the version you hold", which recovers the update.
      if (!hash || slackErrorCode(error) !== "hash_conflict") throw error;
      log.warn(
        { event: "modal_hash_stale", viewId, err: error },
        "Slack modal hash was stale, updating the current version",
      );
      return this.viewsUpdate(viewId, undefined, view);
    });
    log.debug({ event: "modal_updated", viewId }, "Slack modal updated");
    return result.view;
  }

  private viewsUpdate(viewId: string, hash: string | undefined, view: unknown) {
    return this.interactive.views.update({
      view_id: viewId,
      ...(hash ? { hash } : {}),
      view: view as never,
    });
  }

  // One lookup serves both names.
  private profile(userId: string) {
    const cached = this.names.get(userId);
    if (cached) return cached;
    const names = this.web.users
      .info({ user: userId })
      .then((result) => {
        const display = result.user?.profile?.display_name?.trim();
        const full =
          result.user?.profile?.real_name?.trim() ||
          result.user?.real_name?.trim();
        const handle = result.user?.name || userId;
        return {
          full: full || display || handle,
          display: display || full || handle,
        };
      })
      .catch((error) => {
        log.warn(
          { event: "user_lookup_failed", userId, err: error },
          "Slack user lookup failed",
        );
        // Not kept, so the next song asks Slack again.
        this.names.delete(userId);
        return { full: userId, display: userId };
      });
    this.names.set(userId, names);
    return names;
  }

  async userName(userId: string) {
    return (await this.profile(userId)).full;
  }

  // The name people go by, for what other listeners see, such as who added
  // the playing song.
  async displayName(userId: string) {
    return (await this.profile(userId)).display;
  }

  /**
   * Fresh user details (names, avatar, time zone, bot flag) cached for an hour,
   * for features like Wrapped that render profiles outside a live track row.
   */
  userProfile(userId: string) {
    const now = Date.now();
    const cached = this.profiles.get(userId);
    if (cached && cached.expiresAt > now) return cached.promise;
    const promise = this.web.users
      .info({ user: userId })
      .then((result) => {
        const user = result.user;
        if (!user) return undefined;
        const display = user.profile?.display_name?.trim();
        const realName =
          user.profile?.real_name?.trim() || user.real_name?.trim();
        const handle = user.name?.trim();
        const avatar =
          user.profile?.image_512 ||
          user.profile?.image_192 ||
          user.profile?.image_72 ||
          undefined;
        return {
          id: userId,
          name: display || handle || realName || undefined,
          realName: realName || display || handle || undefined,
          avatar,
          tz: user.tz || undefined,
          isBot: Boolean(user.is_bot || userId === "USLACKBOT"),
        };
      })
      .catch((error) => {
        log.warn(
          { event: "user_profile_lookup_failed", userId, err: error },
          "Slack user profile lookup failed",
        );
        this.profiles.delete(userId);
        return undefined;
      });
    this.profiles.set(userId, { expiresAt: now + 60 * 60_000, promise });
    return promise;
  }

  // Owners can do everything an admin can, so every flag counts as admin.
  async workspaceAdmin(userId: string) {
    const result = await this.web.users.info({ user: userId });
    return Boolean(
      result.user?.is_admin ||
      result.user?.is_owner ||
      result.user?.is_primary_owner,
    );
  }

  async dm(
    userId: string,
    text: string,
    options?: {
      threadTs?: string;
      channelId?: string;
      blocks?: unknown[];
    },
  ) {
    const channelId =
      options?.channelId ??
      (await this.web.conversations.open({ users: userId })).channel?.id;
    if (!channelId) throw new Error("conversations.open returned no channel");
    const result = await this.web.chat.postMessage({
      channel: channelId,
      text,
      thread_ts: options?.threadTs,
      blocks: options?.blocks as never,
    });
    log.debug(
      {
        event: "dm_posted",
        userId,
        channelId,
        threadTs: options?.threadTs,
      },
      "Slack direct message posted",
    );
    return result.ts ? { channelId, ts: result.ts } : undefined;
  }

  async replaceOriginal(responseUrl: string, text: string, blocks?: unknown[]) {
    await this.respond(
      responseUrl,
      { replace_original: true, text, ...(blocks ? { blocks } : {}) },
      "replace",
    );
    log.debug(
      { event: "original_response_replaced" },
      "Slack original response replaced",
    );
  }

  async channelMembers(channel: string) {
    const members: string[] = [];
    let cursor: string | undefined;
    do {
      const result = await this.web.conversations.members({
        channel,
        limit: 200,
        cursor,
      });
      members.push(...(result.members ?? []));
      cursor = result.response_metadata?.next_cursor || undefined;
    } while (cursor);
    return members;
  }

  private async connectUnlessStopped() {
    if (this.stopping) throw new Error("Stopped before connecting");
    await this.connect();
  }

  private async connect() {
    const startedAt = Date.now();
    log.info(
      { event: "connection_started", attempt: this.reconnectAttempts + 1 },
      "Connecting Slack Socket Mode",
    );
    const response = await fetch(
      "https://slack.com/api/apps.connections.open",
      {
        method: "POST",
        headers: { authorization: `Bearer ${this.config.xapp}` },
        signal: timeoutSignal("apps.connections.open", 15_000),
      },
    );
    if (response.status === 429 || response.status >= 500)
      throw new TransientNetworkError(
        `apps.connections.open answered HTTP ${response.status}`,
      );
    let result: { ok?: boolean; error?: string; url?: string };
    try {
      result = (await response.json()) as typeof result;
    } catch (error) {
      // A page in place of Slack's answer is something on the way, such as a
      // captive portal, unless the request itself was wrong.
      const message = `apps.connections.open answered HTTP ${response.status} without JSON`;
      if (response.status >= 400) throw new Error(message, { cause: error });
      throw new TransientNetworkError(message, { cause: error });
    }
    if (!result.ok || !result.url)
      throw new Error(
        `apps.connections.open failed: ${result.error ?? response.status}`,
      );

    await new Promise<void>((resolve, reject) => {
      const socket = new WebSocket(result.url!);
      this.socket = socket;
      socket.addEventListener("message", (event) => {
        let envelope;
        try {
          envelope = JSON.parse(String(event.data));
        } catch (error) {
          log.warn(
            { event: "malformed_frame", err: error },
            "Ignoring malformed Socket Mode frame",
          );
          return;
        }
        if (envelope.type === "hello") {
          this.reconnectAttempts = 0;
          this.stopHeartbeat?.();
          this.stopHeartbeat = startHeartbeat(
            socket as unknown as HeartbeatSocket,
            {
              onStale: (silentMs) =>
                log.warn(
                  { event: "connection_stale", silentMs },
                  "Slack socket stopped answering pings, terminating",
                ),
            },
          );
          log.info(
            {
              event: "connected",
              durationMs: Date.now() - startedAt,
            },
            "Slack Socket Mode connected",
          );
          resolve();
        } else if (envelope.type === "disconnect") {
          // Slack closes the connection shortly after this; closing it
          // ourselves reconnects without waiting on the server's FIN.
          log.info(
            { event: "disconnect_requested", reason: envelope.reason },
            "Slack requested Socket Mode disconnect",
          );
          socket.close();
        } else void this.handleEnvelope(socket, envelope);
      });
      socket.addEventListener("error", () =>
        reject(new TransientNetworkError("Socket Mode connection failed")),
      );
      socket.addEventListener("close", () => {
        // A close before hello raises no error event; without this the caller
        // would wait forever. A no-op once hello has resolved the promise.
        reject(
          new TransientNetworkError(
            "Socket Mode connection closed before hello",
          ),
        );
        if (this.socket !== socket) return;
        this.socket = undefined;
        this.stopHeartbeat?.();
        this.stopHeartbeat = undefined;
        if (!this.stopping)
          log.warn({ event: "connection_closed" }, "Slack socket closed");
        this.scheduleReconnect();
      });
    });
  }

  private scheduleReconnect() {
    if (this.stopping || this.starting || this.reconnectTimer) return;
    const delay = Math.min(30_000, 1_000 * 2 ** this.reconnectAttempts++);
    log.warn(
      { event: "reconnect_scheduled", delayMs: delay },
      "Slack reconnect scheduled",
    );
    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = undefined;
      void this.connect().catch((error) => {
        log.error(
          { event: "reconnect_failed", err: error },
          "Slack reconnect failed",
        );
        this.scheduleReconnect();
      });
    }, delay);
  }

  private async handleEnvelope(
    socket: WebSocket,
    envelope: { envelope_id?: string; type?: string; payload?: Body },
  ) {
    if (!envelope.envelope_id) return;
    const ack = (payload?: unknown) =>
      ackEnvelope(socket, envelope.envelope_id!, payload);
    if (envelope.type !== "interactive" || !envelope.payload) return ack();

    const interaction = normalizeInteraction(envelope.payload);
    if (envelope.payload.type === "block_suggestion") {
      try {
        ack({ options: (await this.onSuggestion?.(interaction)) ?? [] });
      } catch (error) {
        log.warn(
          {
            event: "suggestion_failed",
            userId: interaction.userId,
            channelId: interaction.channelId,
            err: error,
          },
          "Slack suggestion failed",
        );
        ack({ options: [] });
      }
      return;
    }
    ack();
    log.info(
      {
        event: "interaction_received",
        interactionType: interaction.type,
        actionId: interaction.actionId,
        userId: interaction.userId,
        channelId: interaction.channelId,
      },
      "Slack interaction received",
    );
    void Promise.resolve(this.onAction?.(interaction)).catch((error) =>
      log.error(
        {
          event: "action_failed",
          actionId: interaction.actionId,
          userId: interaction.userId,
          channelId: interaction.channelId,
          err: error,
        },
        "Slack action failed",
      ),
    );
  }
}
