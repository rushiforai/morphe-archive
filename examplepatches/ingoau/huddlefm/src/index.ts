import { rmSync } from "node:fs";
import { mkdir, rm } from "node:fs/promises";
import { createConnection, createServer as createNetServer } from "node:net";
import { join as joinPath } from "node:path";
import {
  capture as captureAnalytics,
  captureAudit,
  shutdownAnalytics,
  startAnalytics,
} from "./analytics.ts";
import { AuditLog } from "./audit-log.ts";
import {
  RejoinBudget,
  RejoinCancelled,
  RejoinGiveUp,
  type HuddleRejoiner,
} from "./auto-rejoin.ts";
import {
  canvasBody,
  canvasStamped,
  canvasTopChannels,
  publicTopChannels,
  type ActiveCanvasSession,
} from "./canvas.ts";
import { CompanionChannels } from "./companion-channels.ts";
import {
  agentConfigured,
  isBareMention,
  runAgentCommand,
  stripMentions,
} from "./agent.ts";
import {
  parseMentionCommand,
  runMentionCommand,
  videoMention,
} from "./mention-commands.ts";
import { loadConfig } from "./config.ts";
import { doomAction, doomIsOver } from "./doom-controls.ts";
import {
  Coordinator,
  type OpeningPick,
  PendingPlayerRemovals,
  pickOpening,
} from "./coordinator.ts";
import { parseLikeValue, settingsMessageView } from "./coordinator-ui.ts";
import { safeError } from "./error-message.ts";
import { fileResponse } from "./file-response.ts";
import { controlDenied } from "./local-control.ts";
import { flushLogs, logger } from "./logger.ts";
import { LyricsCatalog } from "./lyrics.ts";
import {
  MediaHostClient,
  MediaHostUnavailableError,
  pipeSockets,
} from "./media-host/client.ts";
import {
  appSocketName,
  proxySocketName,
  mediaCodeHash,
  type HostedSession,
} from "./media-host/protocol.ts";
import {
  NativeMediaSession,
  type MediaMessage,
} from "./native-media/session.ts";
import { ScrobbleDispatcher } from "./scrobbling.ts";
import {
  CHANNEL_BLOCKED_REASON,
  HUDDLE_BLOCKED_REASON,
  RecentHuddleLeaves,
  USER_IN_ANOTHER_HUDDLE_REASON,
  channelBlockedNotice,
  huddleBlockedNotice,
  findUserHuddleConflict,
  joinRefusedMessage,
  recordJoinRefused,
  reserveUserHuddleJoin,
  type ActiveSessionSnapshot,
  type InFlightJoin,
  type JoinSource,
} from "./session-limits.ts";
import { SlackAppAdapter, type Interaction } from "./slack-app.ts";
import { slackAppTokens } from "./slack-setup.ts";
import {
  SlackHuddleAdapter,
  afterHuddleStartup,
  huddleHasParticipant,
  roomOwnsThread,
  verifySlackIdentity,
  type ChimeBootstrap,
  type HuddleEvent,
  type JoinedHuddle,
} from "./slack-huddle.ts";
import {
  integrationReply,
  isAllowlisted,
  parseIntegrationMessage,
} from "./integration.ts";
import { playWindowMs, skipWindowMs } from "./fatigue.ts";
import { resumeDeadline, Store, type SavedSession } from "./store.ts";
import { StreamRelay } from "./stream-relay.ts";
import { forgetPreparedMedia, TrackCatalog } from "./tracks.ts";
import { Jellyfin } from "./jellyfin.ts";
import { likeWindowMs, RecommendationCatalog } from "./recommendations.ts";
import { ChannelAccess } from "./channel-access.ts";
import { ChannelManagers } from "./channel-managers.ts";
import { WorkspaceAdmins } from "./workspace-admins.ts";
import { openPersonalSettingsAction, UserSettings } from "./user-settings.ts";
import {
  isWrappedDm,
  WRAPPED_ACTION_ID,
  WRAPPED_OPEN_URL_ACTION_ID,
  WrappedCleanup,
  WrappedService,
} from "./wrapped/service.ts";

const resumeTtlMs = 3 * 60_000;
// Media on a media host plays on through a restart for as long as the host
// waits for the app (MEDIA_HOST_ORPHAN_MINUTES, 10 by default).
const hostedResumeTtlMs = 10 * 60_000;
// A session a crash or power cut interrupted saved no deadline. It is kept if
// the app is back within this long of when it was last known alive, which a
// heartbeat keeps current while it plays; its resume window then starts once
// Slack can be reached again.
const interruptedResumeLimitMs = 30 * 60_000;
const sessionHeartbeatMs = 60_000;
const log = logger.child({ component: "app" });
process.on("uncaughtExceptionMonitor", (err) => {
  log.fatal({ event: "uncaught_exception", err }, "Uncaught exception");
  flushLogs();
});
/**
 * Awaits startup work the app cannot run without. Its failure ends the app,
 * said as such, rather than reaching the top-level await unhandled, which Bun
 * reports as an uncaught exception. Network outages never get here: startup
 * waits them out.
 */
async function startupStep<T>(step: string, work: Promise<T>): Promise<T> {
  try {
    return await work;
  } catch (err) {
    log.fatal({ event: "startup_failed", step, err }, "Startup failed");
    flushLogs();
    process.exit(1);
  }
}
// Bun exits on a rejection nothing handles, which would take every huddle
// down for one session's stray failure. A listener keeps the process up.
process.on("unhandledRejection", (reason) => {
  log.error(
    { event: "unhandled_rejection", err: reason },
    "Unhandled promise rejection",
  );
});

/** Runs work nothing waits for; its failure is logged, not left unhandled. */
function background(
  task: string,
  work: Promise<unknown>,
  context: Record<string, unknown> = {},
) {
  void work.catch((err) =>
    log.error(
      { event: "background_task_failed", task, ...context, err },
      "Background task failed",
    ),
  );
}
const startupAt = Date.now();
log.info(
  { event: "startup_started", bunVersion: Bun.version },
  "HuddleFM startup started",
);
const settings = loadConfig();
for (const warning of [
  ...settings.warnings,
  ...settings.rolePermissions.warnings,
])
  log.warn({ event: "config_warning" }, warning);
const store = new Store();
log.info({ event: "store_opened" }, "Store opened");
const config = { ...settings, ...(await slackAppTokens(settings, store)) };
await startAnalytics(
  config.posthogApiKey,
  config.posthogHost,
  (error) =>
    log.warn(
      { event: "posthog_delivery_failed", error: safeError(error) },
      "PostHog delivery failed",
    ),
  { llmContent: config.posthogLlmContent },
);
captureAnalytics("app.started", {
  properties: {
    bunVersion: Bun.version,
    queueLimit: config.queueLimit,
    trackDurationLimitSeconds: config.durationSeconds,
    trackDownloadLimitBytes: config.downloadBytes,
    initialVolume: config.initialVolume,
    duckingMode: config.duckingMode,
    lyricsOffsetMs: config.lyricsOffsetMs,
    loudnessNormalization: config.loudnessNormalization,
    trackPreparationConcurrency: config.preparationConcurrency,
    mediaCacheLimitBytes: config.mediaCacheBytes,
    mediaCacheMaxAgeDays: config.mediaCacheMaxAgeDays,
    aloneTimeoutMs: config.aloneMs,
    idleTimeoutMs: config.idleMs,
    pausedTimeoutMs: config.pausedMs,
    mediaRegion: config.mediaRegion,
    canvasConfigured: Boolean(config.canvasId),
    localControlConfigured: Boolean(config.localControlToken),
    lastFmConfigured: Boolean(config.lastFmApiKey && config.lastFmSharedSecret),
  },
});
// Listening memory past the window the mix looks at has decayed to nothing.
store.pruneListeningMemory(
  Date.now() - playWindowMs,
  Date.now() - skipWindowMs,
  Date.now() - likeWindowMs,
);
const scrobbling = new ScrobbleDispatcher(store, config);
scrobbling.start();
// With a media host, the media of the sessions that were playing when the
// app went down may still be playing there, to be attached to again.
const mediaHost = config.mediaHostDir
  ? new MediaHostClient(config.mediaHostDir, config.port, () => {
      // Streams go through the app's public network proxy, which the media
      // host reaches through proxySocket.
      try {
        const port = Number(new URL(catalog.streamProxy).port) || undefined;
        if (port) serveProxySocket(port);
        return port;
      } catch {
        return undefined;
      }
    })
  : undefined;
const hosted = new Map<string, HostedSession>();
// Until the host has said what it runs, no session is restored: rejoining
// would put the bot in beside its own music.
let hostedListed = !mediaHost;
let hostedListing: Promise<HostedSession[]> | undefined;

/** Reads what the media host runs into `hosted`; returns the untagged. */
function listHosted(waitMs: number) {
  hostedListing ??= (async () => {
    const listed = await mediaHost!.waitForList(waitMs);
    const appCode = await mediaCodeHash();
    const stray: HostedSession[] = [];
    for (const session of listed.sessions)
      if (session.tag && !hosted.has(session.tag.owner))
        hosted.set(session.tag.owner, session);
      else stray.push(session);
    hostedListed = true;
    log.info(
      {
        event: "media_host_connected",
        sessions: listed.sessions.length,
        hostCode: listed.code,
        appCode,
      },
      "Media host connected",
    );
    if (listed.code !== appCode)
      log.warn(
        { event: "media_host_outdated", hostCode: listed.code, appCode },
        "The media host runs other media code than this image; update it when no sessions are active",
      );
    return stray;
  })().finally(() => {
    hostedListing = undefined;
  });
  return hostedListing;
}

const strayHosted: HostedSession[] = [];
if (mediaHost)
  try {
    strayHosted.push(...(await listHosted(15_000)));
  } catch (error) {
    log.error(
      { event: "media_host_unavailable", err: error },
      "Could not reach the media host; sessions are restored once it answers",
    );
  }
const sessionsLoadedAt = Date.now();
const saved = store.resumableSessions(
  sessionsLoadedAt,
  interruptedResumeLimitMs,
  new Set(hosted.keys()),
);
// Media no saved session is waiting for leaves its huddle.
for (const [owner, session] of hosted)
  if (!saved.sessions.some((resumable) => resumable.id === owner)) {
    hosted.delete(owner);
    strayHosted.push(session);
  }
for (const session of strayHosted) void closeHosted(session.sessionId);
log.info(
  {
    event: "resumable_sessions_loaded",
    resumable: saved.sessions.length,
    expired: saved.expiredIds.length,
  },
  "Loaded resumable sessions",
);
await Promise.all(saved.expiredIds.map(removeMediaFiles));
// YouTube videos stream through the bot, which fetches them in pieces.
const relay = new StreamRelay({
  origin: () => `http://127.0.0.1:${config.port}`,
  proxy: (): string | undefined => {
    try {
      return catalog.streamProxy;
    } catch {
      return undefined;
    }
  },
});
const catalog = new TrackCatalog(config, store, relay);
const jellyfin = config.jellyfin
  ? new Jellyfin({
      // Jellyfin is only reached through the catalog's public network proxy,
      // which is up once the catalog is.
      proxy: () => {
        try {
          return catalog.streamProxy;
        } catch {
          return undefined;
        }
      },
      limits: () => catalog.video,
    })
  : undefined;
const lyrics = new LyricsCatalog();
const recommendations = new RecommendationCatalog(store, catalog, config);
const slackApp = new SlackAppAdapter(config);
const workspaceAdmins = new WorkspaceAdmins(
  (userId) => slackApp.workspaceAdmin(userId),
  { permissions: config.rolePermissions.workspaceAdmins },
);
const audit = new AuditLog(
  "data/audit.jsonl",
  (id) => slackApp.userName(id),
  captureAudit,
);
if (store.needsUsageBackfill())
  store.importUsage(await audit.historicalUsage());
const wrapped = config.wrapped
  ? new WrappedService({
      config: config.wrapped,
      store,
      audit,
      slack: slackApp,
      botUserId: () => botUserId,
      excludedUserIds: config.excludedUserIds,
      // Artwork and avatars are only fetched through the catalog's public
      // network proxy, which is up once the catalog is.
      proxy: () => {
        try {
          return catalog.streamProxy;
        } catch {
          return undefined;
        }
      },
    })
  : undefined;
const wrappedCleanup =
  wrapped ??
  (config.wrappedR2 ? new WrappedCleanup(store, config.wrappedR2) : undefined);
if (wrappedCleanup) void wrappedCleanup.drainPending();
const slackHuddle = new SlackHuddleAdapter(config);
const channelManagers = new ChannelManagers(
  (channelId) => slackHuddle.channelManagers(channelId),
  { permissions: config.rolePermissions.channelManagers },
);
// Who may change a channel from outside any of its sessions.
const channelAccess = new ChannelAccess({
  managerUserId: config.managerUserId,
  excludedUserIds: config.excludedUserIds,
  workspaceAdmins,
  channelManagers,
});
// The user's own settings, opened from a DM with the bot outside any session.
const userSettings = new UserSettings({
  slack: slackApp,
  store,
  scrobbling,
  ...(jellyfin ? { jellyfin } : {}),
  ...(wrappedCleanup ? { wrapped: wrappedCleanup } : {}),
  recommendations,
  audit,
  log: logger.child({ component: "user-settings" }),
  // A session the user is in hears of it at once, as its own Settings would.
  sessions: {
    changed: (userId, change) => {
      for (const coordinator of activeCoordinators())
        coordinator.userSettingsChanged(userId, change);
    },
    keepScrobbling: (userId) => {
      for (const coordinator of activeCoordinators())
        coordinator.keepSessionScrobbling(userId);
    },
    addedForgotten: (userId) => {
      for (const coordinator of activeCoordinators())
        coordinator.forgetAdded(userId);
    },
    channelBlocked: async (channelId, userId) => {
      await Promise.all(
        [...runtimes.values()]
          // One still starting ends once it has, as joinHuddle checks again.
          .filter(
            (runtime) =>
              runtime.sourceChannelId === channelId && !runtime.starting,
          )
          .flatMap((runtime) =>
            runtime.coordinator
              ? [runtime.coordinator.channelBlocked(userId)]
              : [],
          ),
      );
    },
    active: (channelId) =>
      [...runtimes.values()]
        .find(
          (runtime) =>
            runtime.sourceChannelId === channelId &&
            !runtime.starting &&
            runtime.coordinator?.isActive(),
        )
        ?.coordinator?.activeView(),
    end: async (sessionId, userId, reason) =>
      (await activeCoordinators()
        .find((coordinator) => coordinator.id === sessionId)
        ?.endFromChannel(userId, reason)) ?? false,
  },
  channelAccess,
});
const runtimes = new Map<string, Runtime>();
const joiningChannels = new Set<string>();
const joiningCalls = new Set<string>();
const inFlightJoins = new Set<InFlightJoin>();
const recentLeaves = new RecentHuddleLeaves();
const pendingRestores = new Map<string, SavedSession>();
const restoreFailures = new Map<string, number>();
const maxRestoreAttempts = 4;
const restoring = new Set<string>();
const restoreWork = new Set<Promise<void>>();
// Opening picks still being made, which shutdown stops and waits for so
// their downloads clean up before the catalog closes.
const openings = new Set<OpeningPick>();
const endCleanupTimers = new Map<string, ReturnType<typeof setTimeout>>();
const migratingControls = new Set<string>();
let botUserId = "";
let companions: CompanionChannels;
let restoreTimer: ReturnType<typeof setInterval> | undefined;
let canvasTimer: ReturnType<typeof setInterval> | undefined;
let reconcileTimer: ReturnType<typeof setInterval> | undefined;
let heartbeatTimer: ReturnType<typeof setInterval> | undefined;
// Follow-up participant checks, one per session, pushed back by each request.
const participantRecheckTimers = new Map<
  string,
  ReturnType<typeof setTimeout>
>();
const participantRecheckMs = 5_000;
let canvasUpdate: Promise<void> | undefined;
let canvasPending = false;
let canvasDelay: ReturnType<typeof setTimeout> | undefined;
// Slack refuses edits to a canvas that has been rewritten too much
// (canvas_too_large), whatever their size, so edits are kept to at most one a
// minute, and one that changes nothing isn't sent.
const canvasDelayMs = 60_000;
let canvasSent: string | undefined;
const reconcilingSessions = new Map<string, Promise<boolean>>();
const reconcilePendingSessions = new Set<string>();
let shuttingDown = false;

// Sessions report every track, pause, and membership change. Waiting a minute
// turns a burst of them into one Canvas edit.
function scheduleCanvasUpdate() {
  if (!config.canvasId || shuttingDown || canvasDelay) return;
  canvasDelay = setTimeout(() => {
    canvasDelay = undefined;
    void updateCanvas();
  }, canvasDelayMs);
}

/** `final` publishes once more during shutdown, after sessions suspend. */
function updateCanvas(final = false) {
  const canvasId = config.canvasId;
  if (!canvasId || (shuttingDown && !final)) return;
  if (canvasUpdate) {
    canvasPending = true;
    return canvasUpdate;
  }
  const startedAt = Date.now();
  log.debug({ event: "canvas_update_started" }, "Updating Slack Canvas");
  canvasUpdate = Promise.all([canvasIntegrations(), canvasActiveSessions()])
    .then(async ([integrations, active]) => {
      // More channels than are listed, to fill the list after the private
      // ones are dropped.
      const stats = store.canvasStats(canvasTopChannels * 5);
      stats.topChannels = config.canvasSections.includes("top-channels")
        ? await publicTopChannels(stats.topChannels, (channelId) =>
            slackHuddle.isPublicChannel(channelId),
          )
        : [];
      const body = canvasBody(stats, store.usageStats(), {
        active,
        integrations,
        sections: config.canvasSections,
      });
      if (body === canvasSent) {
        log.debug({ event: "canvas_unchanged" }, "Slack Canvas unchanged");
        return;
      }
      await slackApp.updateCanvas(canvasId, canvasStamped(body, Date.now()));
      canvasSent = body;
      log.info(
        { event: "canvas_updated", durationMs: Date.now() - startedAt },
        "Slack Canvas updated",
      );
    })
    .catch((error) =>
      log.error(
        { event: "canvas_update_failed", err: error },
        "Slack Canvas update failed",
      ),
    )
    .finally(() => {
      canvasUpdate = undefined;
      if (canvasPending && !shuttingDown) {
        canvasPending = false;
        void updateCanvas();
      }
    });
  return canvasUpdate;
}

// A huddle outside a public channel is listed without its channel or track:
// the canvas is for the whole workspace.
function canvasActiveSessions(): Promise<ActiveCanvasSession[]> {
  if (!config.canvasSections.includes("active-sessions"))
    return Promise.resolve([]);
  return Promise.all(
    activeCoordinators()
      .flatMap((coordinator) => coordinator.canvasSession() ?? [])
      .map(async (session) =>
        (await slackHuddle.isPublicChannel(session.channelId))
          ? session
          : { private: true as const, listeners: session.listeners },
      ),
  );
}

function canvasIntegrations() {
  if (!config.canvasSections.includes("integrations"))
    return Promise.resolve([]);
  return Promise.all(
    [...config.integrationUserIds]
      .filter((id) => id !== "*")
      .map(async (id) => ({
        id,
        name: await slackApp.userName(id),
      })),
  );
}

type Gate = ReturnType<typeof Promise.withResolvers<void>>;
type Runtime = {
  sourceChannelId: string;
  callId: string;
  bootstrap: ChimeBootstrap;
  media: NativeMediaSession;
  coordinator?: Coordinator;
  mediaState?: { type: string; details?: unknown };
  /** What media attached again after a restart said before its session resumed. */
  held?: MediaMessage[];
  /** Audio presence reported while the session is still starting. */
  heldPresence?: MediaMessage[];
  initialShares?: number;
  /** Its media host stopped; see mediaHostLost. */
  hostLost?: boolean;
  /** Its coordinator is still starting or resuming. */
  starting?: boolean;
  joiningPlayer?: Coordinator;
  joinGate?: Gate;
  leaveGate?: Gate;
};

// The idle player's buttons all carry the session ID. Slack can deliver
// a click as soon as the post lands, before the audio connection is ready.
const startingPlayers = new Map<string, Promise<boolean>>();
const playerRemovals = new PendingPlayerRemovals();

function coordinatorFor(interaction: Interaction) {
  return [...runtimes.values()].find((runtime) =>
    runtime.coordinator?.handles(interaction),
  )?.coordinator;
}

function activeCoordinators() {
  return [...runtimes.values()].flatMap((runtime) =>
    runtime.coordinator ? [runtime.coordinator] : [],
  );
}

function activeSessionSnapshots(): ActiveSessionSnapshot[] {
  return [...runtimes.values()].flatMap((runtime) => {
    const coordinator = runtime.coordinator;
    if (!coordinator) return [];
    return [
      {
        sessionId: coordinator.id,
        channelId: runtime.sourceChannelId,
        callId: runtime.callId,
        active: coordinator.isActive(),
        hasParticipant: (userId) => coordinator.hasParticipant(userId),
      },
    ];
  });
}

// A person writing to the bot is answered, at most this often, with what the
// bot is and how to use it, as nobody reads its DMs.
const welcomeIntervalMs = 10 * 60_000;
const welcomedAt = new Map<string, number>();

async function welcomeDm(event: {
  userId: string;
  botId?: string;
  channelId: string;
}) {
  // Other bots and integrations get no introduction.
  if (event.botId) return;
  const now = Date.now();
  for (const [userId, at] of welcomedAt)
    if (now - at >= welcomeIntervalMs) welcomedAt.delete(userId);
  if (welcomedAt.has(event.userId)) return;
  welcomedAt.set(event.userId, now);
  const text = "I’m HuddleFM, a music bot. Nobody reads these DMs.";
  await slackApp
    .dm(event.userId, text, {
      channelId: event.channelId,
      blocks: [
        { type: "section", text: { type: "mrkdwn", text } },
        {
          type: "section",
          text: {
            type: "mrkdwn",
            text: "Invite me to your huddle or mention me in the thread. I’ll join and post the player there. If it gets buried, mention me again.",
          },
        },
        {
          type: "section",
          text: {
            type: "mrkdwn",
            text: "Manage scrobbling, what goes into the huddle mix and your data.",
          },
          accessory: {
            type: "button",
            action_id: openPersonalSettingsAction,
            text: { type: "plain_text", text: "Open my settings" },
          },
        },
      ],
    })
    .catch((error) => {
      welcomedAt.delete(event.userId);
      throw error;
    });
  captureAnalytics("dm.welcomed", { distinctId: event.userId });
}

async function handleIntegrationDm(event: {
  userId: string;
  botId?: string;
  channelId: string;
  messageTs: string;
  text: string;
}) {
  if (event.userId === botUserId) return;
  if (config.excludedUserIds.has(event.userId)) return;
  if (!event.botId && wrapped && isWrappedDm(event.text)) {
    return wrapped.requestFromDm(event.userId, event.channelId);
  }
  if (!isAllowlisted(config.integrationUserIds, event.userId, event.botId))
    return welcomeDm(event);
  const reply = (body: Record<string, unknown>) =>
    slackApp.dm(event.userId, integrationReply(event.messageTs, body), {
      channelId: event.channelId,
      threadTs: event.messageTs,
    });
  const parsed = parseIntegrationMessage(event.text);
  if (!parsed.ok) {
    if (parsed.error === "ignored") {
      // Chat is ignored, but JSON that doesn't parse was meant for us.
      if (/^\s*[{[]/.test(event.text))
        captureAnalytics("integration.message_invalid", {
          distinctId: event.userId,
          properties: { error: "invalid_json" },
        });
      else await welcomeDm(event);
      return;
    }
    const { ok: _ok, error, ...rest } = parsed;
    captureAnalytics("integration.message_invalid", {
      distinctId: event.userId,
      properties: { error },
    });
    await reply({ ok: false, error, ...rest });
    return;
  }
  const coordinators = activeCoordinators();
  const command = parsed.command;
  const granted = coordinators.filter((session) =>
    session.hasGrant(event.userId),
  );
  const coordinator =
    command.type === "request_control"
      ? coordinators.find((session) => session.ownsChannel(command.channel!))
      : command.channel
        ? coordinators.find(
            (session) =>
              session.ownsChannel(command.channel!) &&
              session.hasGrant(event.userId),
          )
        : granted.length === 1
          ? granted[0]
          : undefined;
  if (coordinator) {
    await coordinator.handleIntegrationCommand(
      event.userId,
      command,
      event.messageTs,
      event.channelId,
    );
    return;
  }
  if (command.type === "request_control") {
    captureAnalytics("integration.command_unrouted", {
      distinctId: event.userId,
      properties: { type: command.type, error: "session_not_found" },
    });
    await reply({ ok: false, error: "session_not_found" });
    return;
  }
  const error =
    command.channel &&
    coordinators.some((session) => session.ownsChannel(command.channel!))
      ? "not_granted"
      : command.channel
        ? "session_not_found"
        : granted.length > 1
          ? "channel_required"
          : "not_granted";
  captureAnalytics("integration.command_unrouted", {
    distinctId: event.userId,
    properties: { type: command.type, error },
  });
  await reply({ ok: false, type: command.type, error });
}

function runtimeForCall(callId: string) {
  return [...runtimes.values()].find(
    (runtime) =>
      runtime.callId === callId ||
      runtime.coordinator?.room.huddleId === callId,
  );
}

function runtimeForToken(token: string) {
  return [...runtimes.values()].find(
    (runtime) => runtime.bootstrap.bridgeToken === token,
  );
}

function notFound() {
  return new Response("Not found", { status: 404 });
}

let proxySocketServer: ReturnType<typeof createNetServer> | undefined;

/** Passes the media host's connections on to the public network proxy. */
function serveProxySocket(port: number) {
  if (proxySocketServer || !config.mediaHostDir) return;
  const path = joinPath(config.mediaHostDir, proxySocketName);
  rmSync(path, { force: true });
  proxySocketServer = createNetServer((connection) =>
    pipeSockets(connection, createConnection({ host: "127.0.0.1", port })),
  );
  proxySocketServer.on("error", (error) =>
    log.error(
      { event: "proxy_socket_failed", err: error },
      "Could not serve the network proxy to the media host",
    ),
  );
  proxySocketServer.listen(path);
}

function closeHosted(sessionId: string) {
  return mediaHost?.closeSession(sessionId).catch((error) =>
    log.warn(
      {
        event: "media_host_close_failed",
        mediaSessionId: sessionId,
        err: error,
      },
      "Could not end a media process on the media host",
    ),
  );
}

/** A saved session's huddle, for media attached to again after a restart. */
function savedRoom(
  saved: SavedSession,
  bootstrap: ChimeBootstrap,
  participantIds: string[],
): JoinedHuddle {
  return {
    huddleCallId: saved.callId,
    huddleId: saved.huddleId,
    huddleCreatorId: saved.creatorId,
    participantIds,
    uiChannelId: saved.channelId,
    uiThreadTs: saved.threadTs,
    ...(saved.sourceChannelId
      ? { sourceChannelId: saved.sourceChannelId }
      : {}),
    ...(saved.huddleThreadTs ? { huddleThreadTs: saved.huddleThreadTs } : {}),
    ...(saved.companionChannelId
      ? { companionChannelId: saved.companionChannelId }
      : {}),
    chimeMeeting: bootstrap.meeting,
    chimeAttendee: bootstrap.attendee,
  };
}

/** Attaches to media still playing on the media host; undefined when gone. */
async function attachHosted(channelId: string, hostedSession: HostedSession) {
  const runtime: Runtime = {
    sourceChannelId: channelId,
    callId: "",
    bootstrap: hostedSession.bootstrap,
    media: createMediaSession(() => runtime),
    held: [],
  };
  const attached = await runtime.media
    .attach(runtime.bootstrap.sessionId)
    .catch((error) => {
      log.warn(
        {
          event: "media_attach_failed",
          mediaSessionId: runtime.bootstrap.sessionId,
          err: error,
        },
        "Could not attach to media on the media host",
      );
      return false;
    });
  if (attached) return runtime;
}

async function discardRuntime(runtime: Runtime) {
  recentLeaves.clearCall(runtime.callId);
  await runtime.media.close();
  runtimes.delete(runtime.bootstrap.sessionId);
}

/** Starts a runtime's media backend and waits for it to join Chime. */
async function joinMedia(runtime: Runtime) {
  const gate = (runtime.joinGate = Promise.withResolvers<void>());
  // The gate can be rejected while start() is still loading the page, before
  // anything awaits it, and Bun exits on an unhandled rejection.
  gate.promise.catch(() => {});
  const timer = setTimeout(
    () => gate.reject(new Error("Timed out joining Chime")),
    30_000,
  );
  try {
    await runtime.media.start(runtime.bootstrap);
    await gate.promise;
  } finally {
    clearTimeout(timer);
    runtime.joinGate = undefined;
  }
}

function removeMediaFiles(sessionId: string) {
  forgetPreparedMedia(`data/media/${sessionId}`);
  return rm(`data/media/${sessionId}`, { recursive: true, force: true });
}

function savedHuddleRoom(saved: SavedSession, userId?: string) {
  return slackHuddle.activeHuddleRoom(
    saved.sourceChannelId ?? saved.channelId,
    saved.huddleThreadTs ?? saved.threadTs,
    {
      ...(saved.callId ? { callId: saved.callId } : {}),
      ...(userId ? { userId } : {}),
    },
  );
}

function addCompanionMember(channelId: string, userId: string) {
  void companions
    .add(channelId, userId)
    .catch((error) =>
      slackApp
        .dm(
          userId,
          `I couldn’t add you to the HuddleFM controls channel: ${safeError(error)}`,
        )
        .catch(() => {}),
    );
}

async function migrateControls(runtime: Runtime) {
  const coordinator = runtime.coordinator;
  if (!coordinator || migratingControls.has(runtime.sourceChannelId)) return;
  migratingControls.add(runtime.sourceChannelId);
  const oldChannelId = coordinator.room.uiChannelId;
  try {
    const channelId =
      oldChannelId === runtime.sourceChannelId
        ? await companions.replace(
            runtime.sourceChannelId,
            coordinator.hostUserId(),
          )
        : await companions.prepare(
            runtime.sourceChannelId,
            coordinator.hostUserId(),
            config.forcedCompanionChannelIds.has(runtime.sourceChannelId),
          );
    if (!channelId) throw new Error("No replacement channel was created");
    await companions.activate(channelId, coordinator.participantIds());
    await coordinator.moveControls(channelId);
    log.info(
      { event: "controls_channel_migrated", oldChannelId, channelId },
      "Migrated huddle controls channel",
    );
    captureAnalytics("controls_channel.migrated", {
      sessionId: coordinator.id,
      properties: { oldChannelId, channelId },
    });
  } catch (error) {
    await slackApp
      .dm(
        coordinator.hostUserId(),
        `I lost access to the HuddleFM controls channel and couldn’t replace it: ${safeError(error)}`,
      )
      .catch(() => {});
    log.error(
      {
        event: "controls_channel_migration_failed",
        oldChannelId,
        userId: coordinator.hostUserId(),
        err: error,
      },
      "Could not migrate huddle controls channel",
    );
    await coordinator
      .endFromSlack()
      .catch((err) =>
        log.error(
          { event: "controls_channel_session_end_failed", oldChannelId, err },
          "Could not end the session after losing its controls channel",
        ),
      );
  } finally {
    migratingControls.delete(runtime.sourceChannelId);
  }
}

async function abandonSession(sessionId: string) {
  companions.abandonSession(sessionId);
  store.expireSession(sessionId);
  await removeMediaFiles(sessionId);
  pendingRestores.delete(sessionId);
}

async function reconcileSessionParticipants(
  coordinator: Coordinator,
  callId: string,
) {
  // Read the revision before the round trip: a member event that lands while
  // Slack is answering makes this snapshot stale, and the coordinator drops
  // it rather than undoing the newer event.
  const version = coordinator.participantsVersion;
  const diff = await coordinator.reconcileParticipants(
    await slackHuddle.participants(callId),
    version,
  );
  // A member event overtook the snapshot, so it was dropped unapplied.
  if (!diff) return coordinator.participantsVersion !== version;
  const companionChannelId = coordinator.room.companionChannelId;
  for (const userId of diff.added) {
    store.addSessionParticipant(coordinator.id, userId);
    if (companionChannelId) addCompanionMember(companionChannelId, userId);
  }
  for (const userId of diff.removed) {
    if (companionChannelId) companions.removeLater(companionChannelId, userId);
    store.removeSessionParticipant(coordinator.id, userId);
  }
  return false;
}

// Sessions reconcile independently: one huddle whose Slack call is slow, or
// whose queue is busy, must never hold up or silence the others. Returns true
// when the latest pass's snapshot was overtaken by a member event and dropped.
function reconcileParticipants(runtime: Runtime): Promise<boolean> {
  const coordinator = runtime.coordinator;
  if (!coordinator || shuttingDown) return Promise.resolve(false);
  const existing = reconcilingSessions.get(coordinator.id);
  if (existing) {
    // The pass already running picks this request up when it finishes.
    reconcilePendingSessions.add(coordinator.id);
    return existing;
  }
  const run = (async () => {
    let overtaken = false;
    try {
      do {
        reconcilePendingSessions.delete(coordinator.id);
        overtaken = false;
        try {
          // Check again shortly rather than leave a missed leave to the next
          // timer. Not at once: Slack's list may not show a join that just
          // overtook the snapshot, and would evict them.
          if (await reconcileSessionParticipants(coordinator, runtime.callId)) {
            overtaken = true;
            recheckParticipants(runtime);
          }
        } catch (error) {
          log.warn(
            {
              event: "participants_reconcile_failed",
              sessionId: coordinator.id,
              callId: runtime.callId,
              err: error,
            },
            "Could not reconcile huddle participants",
          );
        }
      } while (reconcilePendingSessions.has(coordinator.id) && !shuttingDown);
      return overtaken;
    } finally {
      reconcilingSessions.delete(coordinator.id);
      reconcilePendingSessions.delete(coordinator.id);
    }
  })();
  reconcilingSessions.set(coordinator.id, run);
  return run;
}

// Slack sends a leave for each connection, so someone in the huddle on two
// devices "leaves" when they close one while still in it. A leave event only
// prompts a check of Slack's participant list, which removes them once they
// are really gone. A second check a little later catches a leave the list
// had not caught up with yet.
function verifyLeave(runtime: Runtime) {
  void reconcileParticipants(runtime);
  recheckParticipants(runtime);
}

// Checks the session's participants again in a few seconds, timed from the
// latest request so the list has had time to catch up with every leave.
function recheckParticipants(runtime: Runtime) {
  const sessionId = runtime.coordinator?.id;
  if (!sessionId) return;
  clearTimeout(participantRecheckTimers.get(sessionId));
  const callId = runtime.callId;
  participantRecheckTimers.set(
    sessionId,
    setTimeout(() => {
      participantRecheckTimers.delete(sessionId);
      const current = runtimeForCall(callId);
      if (current?.coordinator?.id === sessionId)
        void reconcileParticipants(current);
    }, participantRecheckMs),
  );
}

function reconcileAllParticipants() {
  if (shuttingDown) return;
  for (const runtime of [...runtimes.values()])
    void reconcileParticipants(runtime);
}

/** A restore given up on because HuddleFM was turned off in its channel. */
class ChannelBlockedError extends Error {
  override name = "ChannelBlockedError";
  constructor() {
    super("HuddleFM is turned off in this channel");
  }
}

/**
 * What to tell someone refused in a channel HuddleFM is turned off in, with
 * the button to turn it back on when they may.
 */
async function blockedNotice(
  source: JoinSource,
  channelId: string,
  userId: string,
) {
  const roles = await channelAccess.roles(channelId, userId);
  return channelBlockedNotice(source, channelId, roles.block);
}

/**
 * What to tell someone refused in a huddle HuddleFM was kept out of, with
 * the button to let it back in when they may: whoever may turn it off and
 * on in the channel.
 */
async function huddleBlockNotice(
  source: JoinSource,
  channelId: string,
  callId: string,
  userId: string,
) {
  const roles = await channelAccess.roles(channelId, userId);
  return huddleBlockedNotice(source, callId, roles.block);
}

/**
 * What to tell someone refused a session: the text, and blocks with it for a
 * channel HuddleFM is turned off in or a huddle it was kept out of.
 */
async function refusalNotice(
  source: JoinSource,
  result: { reason?: string; callId?: string },
  channelId: string,
  userId: string,
): Promise<{ text: string; blocks?: unknown[] }> {
  if (result.reason === CHANNEL_BLOCKED_REASON)
    return blockedNotice(source, channelId, userId);
  if (result.reason === HUDDLE_BLOCKED_REASON)
    return result.callId
      ? huddleBlockNotice(source, channelId, result.callId, userId)
      : { text: joinRefusedMessage(source, HUDDLE_BLOCKED_REASON) };
  return { text: joinRefusedMessage(source) };
}

/** A restore given up on because HuddleFM was kept out of its huddle. */
class HuddleBlockedError extends Error {
  override name = "HuddleBlockedError";
  constructor(readonly block?: { blockedBy: string }) {
    super("HuddleFM was kept out of this huddle");
  }
}

/** A join refused because another session has, or is joining, the huddle. */
class HuddleTakenError extends Error {
  override name = "HuddleTakenError";
}

// Whether a session has the huddle in this channel or call.
function huddleHeld(channelId: string, callId?: string) {
  return [...runtimes.values()].some(
    (runtime) =>
      runtime.sourceChannelId === channelId ||
      Boolean(callId && runtime.callId === callId),
  );
}

// Whether a session is joining the huddle in this channel or call.
function huddleJoining(channelId: string, callId?: string) {
  return (
    joiningChannels.has(channelId) ||
    Boolean(callId && joiningCalls.has(callId))
  );
}

// Whether a session has, or is joining, the huddle in this channel or call.
function huddleTaken(channelId: string, callId?: string) {
  return huddleJoining(channelId, callId) || huddleHeld(channelId, callId);
}

// Waits out another join of the huddle, which may yet fail, for as long as a
// join can take.
async function joinsSettled(channelId: string, callId?: string) {
  const until = Date.now() + 45_000;
  while (
    huddleJoining(channelId, callId) &&
    !shuttingDown &&
    Date.now() < until
  )
    await Bun.sleep(500);
}

type JoinHuddleOptions = {
  videoUrl?: string;
  callId?: string;
  inviteFreeWilly?: Record<string, unknown>;
  restored?: SavedSession;
  resumeActorId?: string;
  autoJoined?: boolean;
  // Media for the restored session that played on, attached to again.
  reattach?: { runtime: Runtime; participantIds: string[] };
  source?: JoinSource;
};

async function joinHuddle(
  channelId: string,
  inviterUserId: string,
  options: JoinHuddleOptions = {},
) {
  const {
    callId,
    inviteFreeWilly,
    restored,
    resumeActorId,
    autoJoined = false,
    reattach,
    source,
  } = options;
  if (shuttingDown) throw new Error("HuddleFM is shutting down");
  const isSystemRestore = Boolean(restored && !resumeActorId);
  const actorUserId = resumeActorId ?? inviterUserId;
  // Turned off in the channel: nothing starts there, restores included,
  // which check this themselves to give up rather than try again. Checked
  // before anything else, so an invitation there is never accepted.
  if (store.channelBlock(channelId)) {
    if (isSystemRestore) throw new ChannelBlockedError();
    const joinSource = source ?? (autoJoined ? "auto_join" : "invite");
    const details = {
      reason: CHANNEL_BLOCKED_REASON,
      source: joinSource,
      channelId,
      ...(callId ? { callId } : {}),
      ...(restored ? { restoredSessionId: restored.id } : {}),
    };
    audit.record("huddle.join_refused", actorUserId, details);
    log.info(
      { event: "huddle_join_refused", userId: actorUserId, ...details },
      "Refused huddle join because HuddleFM is turned off in the channel",
    );
    // Declined whether or not Slack sent the meeting with it, unless the bot
    // is in that huddle already, in a session this block is ending.
    if (callId && joinSource === "invite" && !huddleTaken(channelId, callId))
      await slackHuddle
        .decline(channelId, callId)
        .catch((error) =>
          log.warn(
            { event: "invite_decline_failed", channelId, err: error },
            "Could not decline a huddle invitation",
          ),
        );
    if (joinSource === "invite") {
      const notice = await blockedNotice("invite", channelId, actorUserId);
      await slackApp
        .dm(
          actorUserId,
          notice.text,
          notice.blocks ? { blocks: notice.blocks } : {},
        )
        .catch((error) =>
          log.warn(
            {
              event: "join_refused_dm_failed",
              channelId,
              userId: actorUserId,
              err: error,
            },
            "Could not DM user about refused huddle invitation",
          ),
        );
    }
    return { refused: true as const, reason: CHANNEL_BLOCKED_REASON };
  }
  // Kept out of this huddle by whoever ended its session, until it ends.
  // Restores and rejoins check this themselves to give up, but one under
  // way as the session was ended meets it here. Checked again as the join
  // is reserved, since a user's join can wait on another huddle first.
  const refuseBlocked = async (huddleBlock: { blockedBy: string }) => {
    const joinSource = source ?? (autoJoined ? "auto_join" : "invite");
    const details = {
      reason: HUDDLE_BLOCKED_REASON,
      source: joinSource,
      channelId,
      callId,
      blockedBy: huddleBlock.blockedBy,
      ...(restored ? { restoredSessionId: restored.id } : {}),
    };
    audit.record("huddle.join_refused", actorUserId, details);
    log.info(
      { event: "huddle_join_refused", userId: actorUserId, ...details },
      "Refused huddle join because HuddleFM was kept out of the huddle",
    );
    if (joinSource === "invite") {
      if (!huddleTaken(channelId, callId))
        await slackHuddle
          .decline(channelId, callId!)
          .catch((error) =>
            log.warn(
              { event: "invite_decline_failed", channelId, err: error },
              "Could not decline a huddle invitation",
            ),
          );
      const notice = await huddleBlockNotice(
        "invite",
        channelId,
        callId!,
        actorUserId,
      );
      await slackApp
        .dm(
          actorUserId,
          notice.text,
          notice.blocks ? { blocks: notice.blocks } : {},
        )
        .catch((error) =>
          log.warn(
            {
              event: "join_refused_dm_failed",
              channelId,
              userId: actorUserId,
              err: error,
            },
            "Could not DM user about refused huddle invitation",
          ),
        );
    }
    return { refused: true as const, reason: HUDDLE_BLOCKED_REASON, callId };
  };
  const huddleBlock = callId ? store.huddleBlock(callId) : undefined;
  if (huddleBlock) {
    if (isSystemRestore) throw new HuddleBlockedError();
    return refuseBlocked(huddleBlock);
  }
  if (huddleTaken(channelId, callId))
    throw new HuddleTakenError(
      "HuddleFM is already joining or active in this huddle",
    );
  const reserveJoin = () => {
    if (shuttingDown) throw new Error("HuddleFM is shutting down");
    if (huddleTaken(channelId, callId))
      throw new HuddleTakenError(
        "HuddleFM is already joining or active in this huddle",
      );
    const block = callId ? store.huddleBlock(callId) : undefined;
    if (block) throw new HuddleBlockedError(block);
    joiningChannels.add(channelId);
    if (callId) joiningCalls.add(callId);
    const entry: InFlightJoin = {
      channelId,
      callId,
      userIds: new Set(
        isSystemRestore || actorUserId === botUserId ? [] : [actorUserId],
      ),
    };
    inFlightJoins.add(entry);
    return entry;
  };
  let inFlight: InFlightJoin;
  if (!isSystemRestore) {
    const reservation = await reserveUserHuddleJoin({
      userId: actorUserId,
      botUserId,
      target: { channelId, callId },
      activeSessions: activeSessionSnapshots,
      inFlightJoins: () => inFlightJoins,
      reconcileSession: async (sessionId) => {
        const runtime = [...runtimes.values()].find(
          (entry) => entry.coordinator?.id === sessionId,
        );
        if (!runtime) return;
        return { overtaken: await reconcileParticipants(runtime) };
      },
      shouldRetryReconcile: (conflict, result) =>
        !shuttingDown &&
        (Boolean(result?.overtaken) ||
          recentLeaves.has(conflict.callId, actorUserId)),
      reserve: reserveJoin,
    }).catch((error) => {
      if (!(error instanceof HuddleBlockedError && error.block)) throw error;
      return { ok: "blocked" as const, block: error.block };
    });
    if (reservation.ok === "blocked") return refuseBlocked(reservation.block);
    if (!reservation.ok) {
      if (shuttingDown) throw new Error("HuddleFM is shutting down");
      if (huddleTaken(channelId, callId))
        throw new HuddleTakenError(
          "HuddleFM is already joining or active in this huddle",
        );
      const joinSource = source ?? (autoJoined ? "auto_join" : "invite");
      recordJoinRefused({
        audit,
        log,
        userId: actorUserId,
        source: joinSource,
        target: { channelId, callId },
        conflict: reservation.conflict,
        restoredSessionId: restored?.id,
      });
      if (callId && inviteFreeWilly && !huddleTaken(channelId, callId))
        await slackHuddle.decline(channelId, callId).catch((error) =>
          log.warn(
            {
              event: "invite_decline_failed",
              channelId,
              err: error,
            },
            "Could not decline a huddle invitation",
          ),
        );
      if (joinSource === "invite")
        await slackApp
          .dm(actorUserId, joinRefusedMessage("invite"))
          .catch((error) =>
            log.warn(
              {
                event: "join_refused_dm_failed",
                channelId,
                userId: actorUserId,
                err: error,
              },
              "Could not DM user about refused huddle invitation",
            ),
          );
      return {
        refused: true as const,
        reason: USER_IN_ANOTHER_HUDDLE_REASON,
        conflict: reservation.conflict,
      };
    }
    inFlight = reservation.value;
  } else {
    inFlight = reserveJoin();
  }
  const startedAt = Date.now();
  let runtime: Runtime | undefined;
  let waitingMedia: NativeMediaSession | undefined;
  let earlyPlayer: Coordinator | undefined;
  const playerReady = Promise.withResolvers<boolean>();
  let companionChannelId: string | undefined;
  let preparedParticipantIds = [inviterUserId];
  // What Play something will start with is picked and downloaded while the
  // huddle is joined, for whoever invited HuddleFM.
  let opening: OpeningPick | undefined;
  try {
    if (autoJoined) {
      log.info(
        {
          event: "huddle_auto_join",
          channelId,
          callId,
          inviterUserId,
        },
        "Joining a new huddle in an auto join channel",
      );
      captureAnalytics("huddle.auto_joined", {
        distinctId: inviterUserId,
        properties: { channelId, callId },
      });
    }
    if (!restored) scrobbling.syncAnalyticsUser(inviterUserId);
    else if (resumeActorId) scrobbling.syncAnalyticsUser(resumeActorId);
    log.info(
      {
        event: "huddle_join_started",
        channelId,
        callId,
        inviterUserId,
        restoredSessionId: restored?.id,
      },
      restored ? "Restoring huddle session" : "Joining huddle",
    );
    if (
      !restored &&
      !options.videoUrl &&
      !config.excludedUserIds.has(inviterUserId)
    ) {
      const pick = pickOpening(
        { tracks: catalog, recommendations, store, botUserId },
        channelId,
        [inviterUserId],
      );
      openings.add((opening = pick));
      void pick.pick.finally(() => openings.delete(pick));
    }
    captureAnalytics("huddle.join_started", {
      distinctId: inviterUserId,
      sessionId: restored?.id,
      properties: {
        channelId,
        callId,
        restored: Boolean(restored),
      },
    });
    // An invitation already identifies the meeting. Fetch its thread and
    // participant list while checking access, without joining either room.
    const forcedCompanion = config.forcedCompanionChannelIds.has(channelId);
    if (!reattach && !mediaHost) {
      waitingMedia = createMediaSession(() => runtime);
      waitingMedia.warm();
    }
    const invitedRoom =
      callId && inviteFreeWilly && !reattach && !forcedCompanion
        ? slackHuddle.prefetchInvitedRoom(callId)
        : undefined;
    // The channel access check and the huddle join fetch independent data
    // from Slack.  Run them concurrently for invited joins: companion
    // setup does not affect the meeting details, and when the companion
    // channel is used, joinInvited fetches a fresh participant list either
    // way.  For non-invited joins (rooms.join by channel), the join itself
    // may create the huddle and must wait for the access check.
    const joiningInvited = callId && inviteFreeWilly;
    const joinPromise =
      joiningInvited && !reattach
        ? slackHuddle.joinInvited(channelId, callId, inviteFreeWilly)
        : undefined;
    if (joinPromise) void joinPromise.catch(() => {});
    try {
      companionChannelId = await companions.prepare(
        channelId,
        inviterUserId,
        forcedCompanion,
      );
    } catch (error) {
      // Only an invitation has anything to decline.
      if (joiningInvited)
        await slackHuddle.decline(channelId, callId).catch(() => {});
      // A restore is tried again, and says so itself if it gives up.
      if (!restored)
        await slackApp
          .dm(
            inviterUserId,
            `I couldn’t open the controls channel, so I didn’t join. ${safeError(error)}`,
          )
          .catch(() => {});
      log.warn(
        {
          event: "controls_channel_prepare_failed",
          channelId,
          callId,
          err: error,
        },
        "Could not prepare huddle controls channel",
      );
      captureAnalytics("controls_channel.prepare_failed", {
        distinctId: inviterUserId,
        sessionId: restored?.id,
        properties: { channelId, callId },
      });
      opening?.abort();
      return { declined: true };
    }
    const reattached = restored ? reattach?.runtime : undefined;
    let joined: JoinedHuddle;
    let activating: Promise<void> | undefined;
    if (reattached && restored && reattach) {
      runtime = reattached;
      runtimes.set(runtime.bootstrap.sessionId, runtime);
      joined = savedRoom(restored, runtime.bootstrap, reattach.participantIds);
      runtime.callId = joined.huddleCallId;
      joined.sourceChannelId ??= channelId;
      preparedParticipantIds = [inviterUserId, ...joined.participantIds].filter(
        (userId) => !config.excludedUserIds.has(userId),
      );
      inFlight.callId = joined.huddleCallId;
      for (const userId of joined.participantIds)
        if (userId !== botUserId && !config.excludedUserIds.has(userId))
          inFlight.userIds.add(userId);
      if (companionChannelId) {
        activating = companions.activate(
          companionChannelId,
          preparedParticipantIds,
        );
        void activating.catch(() => {});
        joined.uiChannelId = companionChannelId;
        joined.uiThreadTs = "";
        joined.companionChannelId = companionChannelId;
      }
      log.info(
        {
          event: "media_reattached",
          mediaSessionId: runtime.bootstrap.sessionId,
          sessionId: restored.id,
        },
        "Attached to media that played on through the restart",
      );
    } else {
      joined = joinPromise
        ? await joinPromise
        : joiningInvited
          ? await slackHuddle.joinInvited(
              channelId,
              callId!,
              inviteFreeWilly!,
              invitedRoom,
            )
          : await slackHuddle.join(channelId);
      // Joining by channel takes whatever huddle is there now, which may not
      // be the one asked for if it ended in the meantime.
      if (callId && joined.huddleCallId !== callId)
        throw new Error("The huddle ended before HuddleFM could join it");
      const huddleThreadTs = joined.uiThreadTs;
      preparedParticipantIds = [inviterUserId, ...joined.participantIds].filter(
        (userId) => !config.excludedUserIds.has(userId),
      );
      inFlight.callId = joined.huddleCallId;
      for (const userId of joined.participantIds)
        if (userId !== botUserId && !config.excludedUserIds.has(userId))
          inFlight.userIds.add(userId);
      // Invite participants to the companion channel while Chime connects.
      if (companionChannelId) {
        activating = companions.activate(
          companionChannelId,
          preparedParticipantIds,
        );
        void activating.catch(() => {});
        joined.uiChannelId = companionChannelId;
        joined.uiThreadTs = "";
        joined.companionChannelId = companionChannelId;
      }
      joined.sourceChannelId = channelId;
      joined.huddleThreadTs = huddleThreadTs;
      if (runtimeForCall(joined.huddleCallId))
        throw new HuddleTakenError("HuddleFM is already active in this huddle");
      const bootstrap = {
        sessionId: crypto.randomUUID(),
        meeting: joined.chimeMeeting,
        attendee: joined.chimeAttendee,
        initialVolume: restored?.volume ?? config.initialVolume,
        duckingMode: restored?.duckingMode ?? config.duckingMode,
        lyricsOffsetMs: config.lyricsOffsetMs,
        bridgeToken: crypto.randomUUID(),
        video: {
          maxHeight: config.video.maxHeight,
          maxFps: config.video.maxFps,
        },
      };
      runtime = {
        sourceChannelId: channelId,
        callId: joined.huddleCallId,
        bootstrap,
        media: waitingMedia ?? createMediaSession(() => runtime),
        heldPresence: [],
      };
      waitingMedia = undefined;
      runtimes.set(bootstrap.sessionId, runtime);
      log.debug(
        {
          event: "runtime_created",
          mediaSessionId: bootstrap.sessionId,
          channelId,
          callId: joined.huddleCallId,
        },
        "Media runtime created",
      );
    }
    const bootstrap = runtime.bootstrap;
    const createCoordinator = () =>
      new Coordinator(
        joined,
        inviterUserId,
        botUserId,
        slackApp,
        store,
        catalog,
        lyrics,
        audit,
        config,
        bootstrap.bridgeToken,
        (message) => void runtime?.media.send(message),
        async () => {
          // Media that is gone has nothing to say on its way out.
          if (!runtime!.media.connected) return discardRuntime(runtime!);
          const gate = (runtime!.leaveGate = Promise.withResolvers<void>());
          const timer = setTimeout(gate.resolve, 5_000);
          try {
            await gate.promise;
          } finally {
            clearTimeout(timer);
            runtime!.leaveGate = undefined;
          }
          await discardRuntime(runtime!);
        },
        restored,
        scrobbling,
        scheduleCanvasUpdate,
        (sessionId, participantIds, singleVideo) => {
          if (singleVideo) {
            store.expireSession(sessionId);
            background("remove_media_files", removeMediaFiles(sessionId), {
              sessionId,
            });
          } else scheduleEndCleanup(sessionId);
          if (joined.companionChannelId)
            companions.endSession(
              sessionId,
              joined.companionChannelId,
              participantIds,
            );
        },
        (sessionId, postedChannelId, messageTs) => {
          if (joined.companionChannelId === postedChannelId)
            companions.recordMessage(sessionId, postedChannelId, messageTs);
        },
        recommendations,
        workspaceAdmins,
        channelManagers,
        () =>
          [...runtimes.values()].filter((other) => other.coordinator?.videoMode)
            .length,
        jellyfin,
        wrappedCleanup,
        options.videoUrl,
      );
    if (!reattached) {
      try {
        // Post the player in Slack while the media transport connects, so
        // the controls are visible before Chime is ready.  Keep the
        // coordinator out of the active session list until media is ready.
        if (!restored && !mediaHost) {
          earlyPlayer = createCoordinator();
          earlyPlayer.autoJoined = autoJoined;
          earlyPlayer.postInitialPlayer();
          runtime.joiningPlayer = earlyPlayer;
          startingPlayers.set(earlyPlayer.id, playerReady.promise);
        }
        await joinMedia(runtime);
        if (earlyPlayer && shuttingDown)
          throw new Error("HuddleFM is shutting down");
        log.info(
          {
            event: "media_joined",
            mediaSessionId: bootstrap.sessionId,
            durationMs: Date.now() - startedAt,
          },
          "Media joined Chime",
        );
      } catch (error) {
        await discardRuntime(runtime);
        throw error;
      } finally {
        runtime.joiningPlayer = undefined;
      }
    }
    // Companion member invites started before joinMedia; finish them now.
    if (activating) await activating;
    // Media that died while companion activation was pending has nothing
    // for the coordinator to work with.
    if (!runtime.media.connected)
      throw new Error("Media ended while companion activation was pending");
    const coordinator = (runtime.coordinator =
      earlyPlayer ?? createCoordinator());
    inFlightJoins.delete(inFlight);
    if (runtime.initialShares !== undefined)
      coordinator.mediaEvent("content_shares", {
        count: runtime.initialShares,
      });
    if (opening) coordinator.holdOpening(opening);
    coordinator.autoJoined = autoJoined;
    coordinator.rejoinHuddle = huddleRejoiner(coordinator.id);
    runtime.media.tag({ owner: coordinator.id });
    // A media host lost meanwhile is dealt with once this is done.
    runtime.starting = true;
    try {
      if (reattached) {
        await coordinator.resume(resumeActorId, true);
        // What the media did while the app was down, then where it is now.
        const held = runtime.held ?? [];
        runtime.held = undefined;
        for (const message of held) handleMediaMessage(runtime, message);
        void coordinator.requestMediaStatus();
      } else if (restored) await coordinator.resume(resumeActorId);
      else await coordinator.start();
      if (runtime.heldPresence) {
        const heldPresence = runtime.heldPresence;
        runtime.heldPresence = undefined;
        for (const message of heldPresence)
          handleMediaMessage(runtime, message);
      }
      runtime.starting = false;
      // The media host stopped while the session was starting.
      if (runtime.hostLost) {
        runtime.hostLost = false;
        background("media_host_lost", mediaHostLost(runtime), {
          sessionId: coordinator.id,
        });
      }
      store.setSessionParticipants(
        coordinator.id,
        coordinator.participantIds(),
      );
      // Events during the handshake have no coordinator to receive them.
      // Reconcile in the background as soon as the player is available.
      if (!reattached) void reconcileParticipants(runtime);
      // A restored player that moved out of its companion channel leaves it,
      // and its members and messages are cleared up as at an end.
      if (
        restored?.companionChannelId &&
        store.sessionCompanionChannel(coordinator.id) !==
          restored.companionChannelId
      )
        companions.endSession(
          coordinator.id,
          restored.companionChannelId,
          coordinator.participantIds(),
        );
      captureAnalytics("media.joined", {
        sessionId: coordinator.id,
        properties: { mediaSessionId: bootstrap.sessionId },
      });
    } catch (error) {
      runtime.starting = false;
      // Media attached to again stays on the media host for the next attempt.
      if (reattached) {
        runtimes.delete(runtime.bootstrap.sessionId);
        await runtime.media.detach();
      } else await discardRuntime(runtime);
      throw error;
    }
    log.info(
      {
        event: "huddle_join_completed",
        sessionId: coordinator.id,
        mediaSessionId: bootstrap.sessionId,
        huddleId: joined.huddleId,
        restored: Boolean(restored),
        durationMs: Date.now() - startedAt,
      },
      restored ? "Huddle session restored" : "Huddle joined",
    );
    captureAnalytics("huddle.join_completed", {
      distinctId: inviterUserId,
      sessionId: coordinator.id,
      properties: {
        huddleId: joined.huddleId,
        channelId,
        mediaSessionId: bootstrap.sessionId,
        restored: Boolean(restored),
        companionChannel: Boolean(joined.companionChannelId),
        durationMs: Date.now() - startedAt,
      },
    });
    // Turned off in the channel while this was joining, too late to stop
    // it: it ends now it has started. Sessions still starting are left to
    // this by the block itself.
    const blocked = store.channelBlock(channelId);
    if (blocked) await coordinator.channelBlocked(blocked.blockedBy);
    playerReady.resolve(!blocked);
    return {
      sessionId: coordinator.id,
      huddleId: joined.huddleId,
      videoStarted: coordinator.videoStarted,
    };
  } catch (err) {
    if (earlyPlayer)
      background(
        "remove_failed_player",
        playerRemovals.discard(
          earlyPlayer,
          source === "invite" && !shuttingDown ? inviterUserId : undefined,
        ),
      );
    opening?.abort();
    if (companionChannelId)
      companions.abortSetup(companionChannelId, preparedParticipantIds);
    // A restore keeps its saved session, and its controls, for the next
    // attempt; giving up on it ends them. A new session that failed to start
    // must not stay active in the store, to be counted or restored later.
    if (runtime?.coordinator && !restored) {
      if (companionChannelId)
        companions.endSession(
          runtime.coordinator.id,
          companionChannelId,
          runtime.coordinator.participantIds(),
        );
      store.expireSession(runtime.coordinator.id);
    }
    log.error(
      {
        event: "huddle_join_failed",
        channelId,
        callId,
        inviterUserId,
        restoredSessionId: restored?.id,
        durationMs: Date.now() - startedAt,
        err,
      },
      restored ? "Huddle session restore failed" : "Huddle join failed",
    );
    captureAnalytics("huddle.join_failed", {
      distinctId: inviterUserId,
      sessionId: restored?.id,
      properties: {
        channelId,
        callId,
        restored: Boolean(restored),
        durationMs: Date.now() - startedAt,
      },
    });
    throw err;
  } finally {
    playerReady.resolve(false);
    if (earlyPlayer) startingPlayers.delete(earlyPlayer.id);
    joiningChannels.delete(channelId);
    if (callId) joiningCalls.delete(callId);
    inFlightJoins.delete(inFlight);
    if (waitingMedia) background("discard_unused_media", waitingMedia.close());
  }
}

const rejoinBudget = new RejoinBudget();

/**
 * Rejoins a session's huddle after its media dropped out of it unasked. The
 * huddle is looked up again, and joining it fetches the meeting it has now,
 * which may have replaced the one the media was in; the saved session is then
 * restored into it, as after a restart.
 */
function huddleRejoiner(sessionId: string): HuddleRejoiner {
  return {
    take: () => rejoinBudget.take(sessionId),
    refund: () => rejoinBudget.refund(sessionId),
    retired: () => {
      rejoinBudget.forget(sessionId);
      companions.retireSession(sessionId);
      background("remove_media_files", removeMediaFiles(sessionId), {
        sessionId,
      });
    },
    join: async (attempt) => {
      if (shuttingDown) throw new RejoinCancelled("HuddleFM is shutting down");
      // Restored another way meanwhile, which has it from here.
      if (restoring.has(sessionId))
        throw new RejoinCancelled("The session is being restored");
      const saved = store.savedSession(sessionId);
      if (!saved) throw new RejoinGiveUp("The session is no longer saved");
      const channelId = saved.sourceChannelId ?? saved.channelId;
      if (store.channelBlock(channelId))
        throw new RejoinGiveUp(
          "HuddleFM is turned off in this channel",
          "channel_blocked",
        );
      // Someone invited the bot again, or it joined a new huddle by itself:
      // once that session has the huddle, this one makes way for it. One
      // still joining may yet fail, so it is waited out first.
      const taken = (cause?: unknown) =>
        new RejoinGiveUp("Another session has the huddle", "superseded", {
          cause,
        });
      await joinsSettled(channelId, saved.callId);
      if (huddleHeld(channelId, saved.callId)) throw taken();
      const room = await savedHuddleRoom(saved).catch((error) => {
        if (shuttingDown)
          throw new RejoinCancelled("HuddleFM is shutting down", {
            cause: error,
          });
        throw error;
      });
      if (!room) throw new RejoinGiveUp("The huddle ended", "huddle_ended");
      const listeners = room.participantIds.filter(
        (userId) => userId !== botUserId && !config.excludedUserIds.has(userId),
      );
      // Slack lists only the participants it knows of, so an empty list
      // can't tell.
      if (room.participantIds.length && !listeners.length)
        throw new RejoinGiveUp("Nobody is left in the huddle", "nobody_left");
      await joinsSettled(channelId, room.callId);
      if (shuttingDown) throw new RejoinCancelled("HuddleFM is shutting down");
      if (huddleHeld(channelId, room.callId)) throw taken();
      // Still joining after all that: the next attempt looks again.
      if (huddleJoining(channelId, room.callId))
        throw new Error("Another session is still joining the huddle");
      log.info(
        {
          event: "auto_rejoin_started",
          sessionId,
          attempt,
          callId: room.callId,
          sameCall: room.callId === saved.callId,
        },
        "Rejoining a huddle the media dropped out of",
      );
      // Turned off while this waited: joinHuddle would refuse it anyway.
      if (store.channelBlock(channelId))
        throw new RejoinGiveUp(
          "HuddleFM is turned off in this channel",
          "channel_blocked",
        );
      if (store.huddleBlock(room.callId))
        throw new RejoinGiveUp(
          "HuddleFM was kept out of this huddle",
          "huddle_blocked",
        );
      // Tracked as a restore, so shutdown waits for it before it suspends
      // the sessions, this one among them once it has resumed.
      restoring.add(sessionId);
      const task = joinHuddle(channelId, saved.hostId ?? saved.creatorId, {
        callId: room.callId,
        restored: saved,
      }).then((result) => {
        if ("declined" in result)
          throw new Error("Could not prepare the session's controls channel");
      });
      restoreWork.add(task);
      try {
        await task;
      } catch (error) {
        if (
          error instanceof HuddleTakenError &&
          huddleHeld(channelId, room.callId)
        )
          throw taken(error);
        if (shuttingDown)
          throw new RejoinCancelled("HuddleFM is shutting down", {
            cause: error,
          });
        throw error;
      } finally {
        restoring.delete(sessionId);
        restoreWork.delete(task);
      }
    },
  };
}

async function restoreSession(boot: SavedSession) {
  // A try before this one may have moved the player, which the store has.
  const latest = store.savedSession(boot.id);
  const saved: SavedSession = latest
    ? {
        ...boot,
        channelId: latest.channelId,
        threadTs: latest.threadTs,
        companionChannelId: latest.companionChannelId,
        uiTs: latest.uiTs,
      }
    : boot;
  // Throws MediaHostUnavailableError while the host is restarting.
  if (mediaHost && hostedListed) await mediaHost.list();
  if (!hostedListed) {
    // Throws while the host is still unreachable, so this is tried again.
    const stray = await listHosted(2_000);
    for (const [owner, session] of hosted)
      if (!pendingRestores.has(owner)) {
        hosted.delete(owner);
        stray.push(session);
      }
    for (const session of stray) void closeHosted(session.sessionId);
  }
  // Media that played on through the restart, on the media host.
  let hostedSession = hosted.get(saved.id);
  const abandon = async (event: string, analytics: string, message: string) => {
    if (hostedSession) {
      hosted.delete(saved.id);
      await closeHosted(hostedSession.sessionId);
    }
    await abandonSession(saved.id);
    await endSavedPlayer(saved);
    log.info({ event, sessionId: saved.id }, message);
    captureAnalytics(analytics, { sessionId: saved.id });
  };
  if (!hostedSession && Date.now() >= saved.resumeUntil)
    return abandon(
      "restore_expired",
      "session.restore_expired",
      "Expired interrupted session",
    );
  if (store.channelBlock(saved.sourceChannelId ?? saved.channelId))
    return abandon(
      "restore_channel_blocked",
      "session.restore_channel_blocked",
      "Dropped interrupted session because HuddleFM is turned off in its channel",
    );
  const room = await savedHuddleRoom(saved);
  if (!room)
    return abandon(
      "restore_huddle_ended",
      "session.restore_huddle_ended",
      "Expired session because its huddle ended",
    );
  // Its End dialog was confirmed while it waited, keeping HuddleFM out.
  if (store.huddleBlock(room.callId))
    return abandon(
      "restore_huddle_blocked",
      "session.restore_huddle_blocked",
      "Dropped interrupted session because HuddleFM was kept out of its huddle",
    );
  // Another huddle in the same place: the media is in one that ended.
  if (hostedSession && room.callId !== saved.callId) {
    hosted.delete(saved.id);
    await closeHosted(hostedSession.sessionId);
    hostedSession = undefined;
  }
  const reattached = hostedSession
    ? await attachHosted(
        saved.sourceChannelId ?? saved.channelId,
        hostedSession,
      )
    : undefined;
  if (hostedSession && !reattached) {
    // Media that could not be attached to must not play on beside the new.
    hosted.delete(saved.id);
    await closeHosted(hostedSession.sessionId);
    // Only media still playing kept the session past its deadline.
    if (Date.now() >= saved.resumeUntil)
      return abandon(
        "restore_expired",
        "session.restore_expired",
        "Expired interrupted session",
      );
  }
  try {
    const result = await joinHuddle(
      saved.sourceChannelId ?? saved.channelId,
      saved.hostId ?? saved.creatorId,
      {
        callId: room.callId,
        restored: saved,
        reattach: reattached
          ? { runtime: reattached, participantIds: room.participantIds }
          : undefined,
      },
    );
    // Counted as a failed attempt, so retrying or giving up ends it properly.
    if ("declined" in result)
      throw new Error("Could not prepare the session's controls channel");
  } catch (error) {
    // Media attached to again stays on the media host for the next attempt.
    if (reattached?.held) {
      const id = reattached.bootstrap.sessionId;
      if (runtimes.get(id) === reattached) runtimes.delete(id);
      await reattached.media.detach();
    }
    throw error;
  }
  hosted.delete(saved.id);
  // A media host lost as it finished queued the session again, as a new
  // entry. The one this restore came from is `boot`; `saved` is a copy.
  if (pendingRestores.get(boot.id) === boot) pendingRestores.delete(boot.id);
  log.info(
    { event: "restore_completed", sessionId: saved.id },
    "Interrupted session restored",
  );
  captureAnalytics("session.restore_completed", { sessionId: saved.id });
}

// The player of a session that could not be restored, which would otherwise
// keep its controls, or say HuddleFM is updating, with nothing behind them.
async function endSavedPlayer(saved: {
  id: string;
  channelId: string;
  uiTs: string;
}) {
  if (!saved.uiTs) return;
  await slackApp
    .update(saved.channelId, saved.uiTs, "HuddleFM session ended", [
      {
        type: "section",
        text: {
          type: "mrkdwn",
          text: "This session ended while HuddleFM was restarting.",
        },
      },
    ])
    .catch((error) =>
      log.warn(
        {
          event: "ended_player_update_failed",
          sessionId: saved.id,
          err: error,
        },
        "Could not update the player of a session that ended",
      ),
    );
}

/**
 * The media host stopped, or crashed, with a session's media: the session is
 * saved with the usual restart notice and rejoined once a host is back.
 */
async function mediaHostLost(runtime: Runtime) {
  if (runtime.hostLost) return;
  runtime.hostLost = true;
  runtime.leaveGate?.resolve();
  runtime.joinGate?.reject(
    new MediaHostUnavailableError("The media host stopped"),
  );
  const coordinator = runtime.coordinator;
  // Shutting down saves it anyway, a join under way fails and is retried,
  // and a session still starting is dealt with once it has.
  if (shuttingDown || !coordinator || runtime.starting) return;
  log.warn(
    {
      event: "media_host_lost",
      sessionId: coordinator.id,
      mediaSessionId: runtime.bootstrap.sessionId,
    },
    coordinator.singleVideo
      ? "The media host stopped during one-off playback"
      : "The media host stopped; restoring the session once it is back",
  );
  const suspended = await coordinator.suspendForRestart(
    Date.now() + hostedResumeTtlMs,
    { hostLost: true },
  );
  if (runtimes.get(runtime.bootstrap.sessionId) === runtime)
    runtimes.delete(runtime.bootstrap.sessionId);
  if (!suspended || shuttingDown) return;
  const saved = store.savedSession(coordinator.id);
  if (!saved) return;
  restoreFailures.delete(saved.id);
  pendingRestores.set(saved.id, saved);
  restoreTimer ??= setInterval(
    () => background("retry_restores", retryRestores()),
    5_000,
  );
}

async function retryRestores() {
  if (shuttingDown) return;
  const work = [...pendingRestores.values()]
    .filter((saved) => !restoring.has(saved.id))
    .map((saved) => {
      restoring.add(saved.id);
      const task = restoreSession(saved)
        .catch(async (error) => {
          // Waiting on the media host, as it restarts, is no failed attempt
          // until the session's time is up.
          if (
            error instanceof MediaHostUnavailableError &&
            Date.now() < saved.resumeUntil
          ) {
            log.info(
              { event: "restore_waiting_for_media_host", sessionId: saved.id },
              "Waiting for the media host to restore a session",
            );
            return;
          }
          const failures = (restoreFailures.get(saved.id) ?? 0) + 1;
          restoreFailures.set(saved.id, failures);
          log.warn(
            {
              event: "restore_attempt_failed",
              sessionId: saved.id,
              attempt: failures,
              err: error,
            },
            "Interrupted session restore attempt failed",
          );
          if (failures < maxRestoreAttempts) return;
          pendingRestores.delete(saved.id);
          const hostedSession = hosted.get(saved.id);
          if (hostedSession) {
            hosted.delete(saved.id);
            await closeHosted(hostedSession.sessionId);
          }
          await abandonSession(saved.id);
          await endSavedPlayer(saved);
          log.error(
            { event: "restore_abandoned", sessionId: saved.id, err: error },
            "Gave up restoring interrupted session",
          );
          captureAnalytics("session.restore_abandoned", {
            sessionId: saved.id,
            properties: { attempts: failures },
          });
        })
        .finally(() => {
          restoring.delete(saved.id);
          restoreWork.delete(task);
        });
      restoreWork.add(task);
      return task;
    });
  await Promise.all(work);
  if (!pendingRestores.size && restoreTimer) {
    clearInterval(restoreTimer);
    restoreTimer = undefined;
    log.info({ event: "restore_retries_stopped" }, "Restore retries stopped");
  }
}

function restorableSession(sessionId: string) {
  return store.restorableSessions().find((session) => session.id === sessionId);
}

function hasRestoreButton(block: unknown) {
  return (
    block &&
    typeof block === "object" &&
    "elements" in block &&
    Array.isArray(block.elements) &&
    block.elements.some(
      (element) =>
        element &&
        typeof element === "object" &&
        "action_id" in element &&
        element.action_id === "restore_session",
    )
  );
}

function scheduleEndCleanup(sessionId: string) {
  clearTimeout(endCleanupTimers.get(sessionId));
  const session = restorableSession(sessionId);
  if (!session) return;
  endCleanupTimers.set(
    sessionId,
    setTimeout(
      () =>
        background("cleanup_ended_session", cleanupEndedSession(sessionId), {
          sessionId,
        }),
      Math.max(0, session.resumeUntil - Date.now()),
    ),
  );
  log.debug(
    { event: "ended_session_cleanup_scheduled", sessionId },
    "Ended-session cleanup scheduled",
  );
}

async function cleanupEndedSession(sessionId: string) {
  endCleanupTimers.delete(sessionId);
  const session = restorableSession(sessionId);
  if (!session) return;
  if (restoring.has(sessionId)) {
    endCleanupTimers.set(
      sessionId,
      setTimeout(
        () =>
          background("cleanup_ended_session", cleanupEndedSession(sessionId), {
            sessionId,
          }),
        1_000,
      ),
    );
    return;
  }
  if (Date.now() < session.resumeUntil) return scheduleEndCleanup(sessionId);
  log.info(
    { event: "ended_session_cleanup_started", sessionId },
    "Cleaning up ended session",
  );
  try {
    if (session.endText && session.endBlocks && session.uiTs)
      await slackApp.update(
        session.channelId,
        session.uiTs,
        session.endText,
        session.endBlocks.filter((block) => !hasRestoreButton(block)),
      );
  } catch (error) {
    log.error(
      { event: "restore_button_remove_failed", sessionId, err: error },
      "Could not remove session restore button",
    );
  } finally {
    store.expireSession(sessionId);
    // It can't be restored any more, so its rejoins are done with.
    rejoinBudget.forget(sessionId);
    await removeMediaFiles(sessionId);
    log.info(
      { event: "ended_session_cleaned", sessionId },
      "Ended session cleaned up",
    );
  }
}

// Taking back a like, from the ephemeral the like posted. Handled here rather
// than on the Coordinator because neither end of it belongs to a session: a
// like is stored against the listener and the song, and the Undo sits in a
// message Slack keeps showing long after the huddle it was made in has ended.
// Only the person who pressed the button is ever shown it, and it only ever
// touches their own likes, so there is nobody else to check it against.
// The end dialog can be submitted after its session has already ended and
// gone, as when everyone left meanwhile. Settings under it is told so, and
// that nothing was saved if the user asked to save.
async function endedBeforeConfirming(interaction: Interaction) {
  if (
    interaction.actionId === "scrobble_track" ||
    interaction.actionId === "enable_session_scrobbling"
  )
    return endedScrobblingPrompt(interaction);
  if (doomAction(interaction.actionId)) return endedDoom(interaction);
  if (
    interaction.type !== "view_submission" ||
    interaction.actionId !== "end_session_confirm" ||
    !interaction.previousViewId
  )
    return;
  const choice = interaction.state.save_to?.choice?.selected_option?.value;
  const ended =
    choice && choice !== "none"
      ? "Session already ended. Nothing saved."
      : "The session has already ended.";
  // Nor kept out of its huddle, which another session may have by now.
  const block = Boolean(
    interaction.state.block_huddle?.enabled?.selected_options?.length,
  );
  await slackApp
    .updateModal(
      interaction.previousViewId,
      undefined,
      settingsMessageView(block ? `${ended} HuddleFM wasn’t blocked.` : ended),
    )
    .catch((error) =>
      log.warn(
        {
          event: "ended_settings_update_failed",
          userId: interaction.userId,
          err: error,
        },
        "Could not update Settings for a session that already ended",
      ),
    );
}

// Doom's buttons go when its game does, unless HuddleFM crashed first.
async function endedDoom(interaction: Interaction) {
  const { channelId, messageTs, threadTs, userId } = interaction;
  if (!channelId || !messageTs) return;
  try {
    await slackApp.delete(channelId, messageTs);
    await slackApp.ephemeral(channelId, userId, doomIsOver, threadTs);
  } catch (error) {
    log.warn(
      { event: "ended_doom_controls_failed", userId, err: error },
      "Could not remove Doom's buttons from an ended session",
    );
  }
}

// A scrobbling prompt stays up after its session ends, with nothing left to
// scrobble into.
async function endedScrobblingPrompt(interaction: Interaction) {
  if (!interaction.responseUrl) return;
  await slackApp
    .replaceOriginal(
      interaction.responseUrl,
      "That session ended. There’s nothing left to scrobble.",
    )
    .catch((error) =>
      log.warn(
        {
          event: "ended_scrobbling_prompt_failed",
          userId: interaction.userId,
          err: error,
        },
        "Could not answer a scrobbling prompt from an ended session",
      ),
    );
}

async function undoLike(interaction: Interaction) {
  const like = parseLikeValue(interaction.value);
  const removed =
    like && store.unlikeTrack(interaction.userId, like.title, like.artist);
  if (like && removed) {
    void recommendations.refreshUser(interaction.userId);
    audit.record("track.unliked", interaction.userId, {
      sessionId: like.sessionId,
      title: like.title,
      artist: like.artist,
      ...(like.discovery === undefined ? {} : { discovery: like.discovery }),
    });
  }
  if (!interaction.responseUrl) return;
  await slackApp
    .replaceOriginal(
      interaction.responseUrl,
      !like
        ? "That undo is no longer valid."
        : removed
          ? "Undone. This song is back where it was in your recommendations."
          : "That like is already undone.",
    )
    .catch((error) =>
      log.warn(
        {
          event: "unlike_reply_failed",
          userId: interaction.userId,
          err: error,
        },
        "Could not answer a like undo",
      ),
    );
}

async function restoreEndedSession(interaction: Interaction) {
  const session = restorableSession(interaction.value);
  if (
    !session ||
    interaction.channelId !== session.channelId ||
    interaction.messageTs !== session.uiTs
  )
    return;
  const notify = (text: string, blocks?: unknown[]) =>
    slackApp.ephemeral(
      session.channelId,
      interaction.userId,
      text,
      session.threadTs,
      blocks,
    );
  if (Date.now() >= session.resumeUntil) {
    await cleanupEndedSession(session.id);
    await notify("That session can no longer be restored.");
    return;
  }
  if (restoring.has(session.id)) return;
  restoring.add(session.id);
  const startedAt = Date.now();
  log.info(
    {
      event: "manual_restore_started",
      sessionId: session.id,
      userId: interaction.userId,
    },
    "Manual session restore started",
  );
  captureAnalytics("session.manual_restore_started", {
    distinctId: interaction.userId,
    sessionId: session.id,
  });
  try {
    const room = await savedHuddleRoom(session, interaction.userId);
    if (!room) {
      await notify("That huddle is no longer active.");
      return;
    }
    if (!huddleHasParticipant(room, interaction.userId)) {
      log.info(
        {
          event: "manual_restore_not_in_huddle",
          sessionId: session.id,
          userId: interaction.userId,
        },
        "Manual restore refused because the user is not in the huddle",
      );
      await notify("Join the huddle to restore this session.");
      return;
    }
    const result = await joinHuddle(
      session.sourceChannelId ?? session.channelId,
      interaction.userId,
      {
        callId: room.callId,
        restored: session,
        resumeActorId: interaction.userId,
        source: "manual_restore",
      },
    );
    if ("refused" in result) {
      const notice = await refusalNotice(
        "manual_restore",
        result,
        session.sourceChannelId ?? session.channelId,
        interaction.userId,
      );
      await notify(notice.text, notice.blocks);
      return;
    }
    clearTimeout(endCleanupTimers.get(session.id));
    endCleanupTimers.delete(session.id);
    log.info(
      {
        event: "manual_restore_completed",
        sessionId: session.id,
        durationMs: Date.now() - startedAt,
      },
      "Manual session restore completed",
    );
    captureAnalytics("session.manual_restore_completed", {
      distinctId: interaction.userId,
      sessionId: session.id,
      properties: { durationMs: Date.now() - startedAt },
    });
  } catch (error) {
    log.error(
      {
        event: "manual_restore_failed",
        sessionId: session.id,
        userId: interaction.userId,
        durationMs: Date.now() - startedAt,
        err: error,
      },
      "Manual session restore failed",
    );
    await notify(`I couldn’t restore that session: ${safeError(error)}`);
  } finally {
    restoring.delete(session.id);
  }
}

async function mentionEphemeral(
  channelId: string,
  userId: string,
  text: string,
  threadTs?: string,
  fallbackChannelId?: string,
) {
  try {
    await slackApp.ephemeral(channelId, userId, text, threadTs);
  } catch (error) {
    if (!fallbackChannelId || fallbackChannelId === channelId) throw error;
    log.warn(
      {
        event: "mention_ephemeral_fallback",
        channelId,
        fallbackChannelId,
        err: error,
      },
      "Mention ephemeral failed in source channel; retrying in companion channel",
    );
    await slackApp
      .ephemeral(fallbackChannelId, userId, text)
      .catch(async (fallbackError) => {
        // Someone who turned controls channels off isn't in this one.
        if (store.companionChannelsEnabled(userId)) throw fallbackError;
        await slackApp.dm(userId, text);
      });
  }
}

// Acknowledge a mention with 👀 right away, then swap that for ✅ or ❌ once the
// requested action settles. Only the first outcome reported is recorded.
function mentionReaction(channelId: string, messageTs: string) {
  const acknowledged = slackHuddle
    .react(channelId, messageTs, "eyes")
    .catch((error) =>
      log.warn(
        { event: "mention_reaction_failed", channelId, err: error },
        "Could not react to huddle mention",
      ),
    );
  let settled = false;
  return (succeeded: boolean) => {
    if (settled) return;
    settled = true;
    void acknowledged
      .then(async () => {
        try {
          await slackHuddle.unreact(channelId, messageTs, "eyes");
        } catch (error) {
          log.warn(
            {
              event: "mention_acknowledgement_cleanup_failed",
              channelId,
              err: error,
            },
            "Could not remove the huddle mention acknowledgement",
          );
        }
        await slackHuddle.react(
          channelId,
          messageTs,
          succeeded ? "white_check_mark" : "x",
        );
      })
      .catch((error) =>
        log.warn(
          {
            event: "mention_outcome_reaction_failed",
            channelId,
            succeeded,
            err: error,
          },
          "Could not mark the huddle mention outcome",
        ),
      );
  };
}

async function joinMentionedHuddle(
  event: Extract<
    import("./slack-huddle.ts").HuddleEvent,
    { type: "ThreadActivity" }
  >,
  videoUrl?: string,
) {
  const notify = (text: string, blocks?: unknown[]) =>
    slackApp.ephemeral(
      event.channelId,
      event.userId,
      text,
      event.threadTs,
      blocks,
    );
  const room = await slackHuddle.activeHuddleRoom(
    event.channelId,
    event.threadTs,
    { userId: event.userId },
  );
  if (!room) {
    await notify("This isn’t an active huddle thread.");
    return false;
  }
  if (
    joiningChannels.has(event.channelId) ||
    joiningCalls.has(room.callId) ||
    runtimeForCall(room.callId)
  ) {
    if (!videoUrl) return true;
    await notify(
      "I’m already joining. Send the link again once the player is ready.",
    );
    return false;
  }
  if (!huddleHasParticipant(room, event.userId)) {
    log.info(
      {
        event: "mention_join_not_in_huddle",
        channelId: event.channelId,
        callId: room.callId,
        userId: event.userId,
      },
      "Huddle join refused because the user is not in the huddle",
    );
    await notify("Join the huddle first, then mention me.");
    return false;
  }
  const result = await joinHuddle(event.channelId, event.userId, {
    callId: room.callId,
    source: "mention",
    videoUrl,
  });
  if ("refused" in result) {
    const notice = await refusalNotice(
      "mention",
      result,
      event.channelId,
      event.userId,
    );
    await notify(notice.text, notice.blocks);
    return false;
  }
  return result.videoStarted ?? true;
}

// Joins a huddle as it starts in a channel whose managers turned on auto
// join, with whoever started it as the inviter.
async function autoJoinHuddle(
  event: Extract<
    import("./slack-huddle.ts").HuddleEvent,
    { type: "HuddleStarted" }
  >,
) {
  if (
    shuttingDown ||
    !store.channelAutoJoin(event.channelId) ||
    store.channelBlock(event.channelId)
  )
    return;
  if (
    joiningChannels.has(event.channelId) ||
    joiningCalls.has(event.callId) ||
    runtimeForCall(event.callId) ||
    [...runtimes.values()].some(
      (runtime) => runtime.sourceChannelId === event.channelId,
    )
  )
    return;
  const candidates = [
    ...new Set(
      [event.creatorUserId, ...event.participantIds].filter(
        (userId): userId is string =>
          Boolean(userId) &&
          userId !== botUserId &&
          !config.excludedUserIds.has(userId!),
      ),
    ),
  ];
  if (!candidates.length) return;
  // Joining a channel with no huddle in it would start one, so a huddle that
  // ended as soon as it began is left alone.
  const room = await slackHuddle.activeHuddleRoom(
    event.channelId,
    event.threadTs,
    { callId: event.callId },
  );
  if (room?.callId !== event.callId) return;
  for (const userId of room.participantIds) {
    if (
      userId &&
      userId !== botUserId &&
      !config.excludedUserIds.has(userId) &&
      !candidates.includes(userId)
    )
      candidates.push(userId);
  }
  // If another participant in this huddle isn't already in a different
  // HuddleFM huddle, let auto-join start with them instead of blocking the
  // whole huddle on one conflicted starter.
  const inviterUserId =
    candidates.find(
      (userId) =>
        !findUserHuddleConflict({
          userId,
          botUserId,
          target: { channelId: event.channelId, callId: event.callId },
          activeSessions: activeSessionSnapshots(),
          inFlightJoins,
        }),
    ) ?? candidates[0]!;
  const result = await joinHuddle(event.channelId, inviterUserId, {
    callId: event.callId,
    autoJoined: true,
    source: "auto_join",
  });
  // Turned off while this looked at the huddle: nobody asked for the bot,
  // so nobody is told.
  if (
    "refused" in result &&
    result.reason !== CHANNEL_BLOCKED_REASON &&
    result.reason !== HUDDLE_BLOCKED_REASON
  ) {
    const notice = await refusalNotice(
      "auto_join",
      result,
      event.channelId,
      inviterUserId,
    );
    await slackApp
      .ephemeral(
        event.channelId,
        inviterUserId,
        notice.text,
        event.threadTs,
        notice.blocks,
      )
      .catch(() =>
        slackApp.dm(
          inviterUserId,
          notice.text,
          notice.blocks ? { blocks: notice.blocks } : {},
        ),
      )
      .catch(() => {});
  }
}

/** The audio, stream and artwork routes the media processes fetch. */
async function mediaRoutes(
  request: Request,
  server: { timeout(request: Request, seconds: number): void },
) {
  const url = new URL(request.url);
  const token = url.searchParams.get("token") ?? "";
  const runtime = runtimeForToken(token);
  if (url.pathname.startsWith("/audio/")) {
    const path = runtime?.coordinator?.audioPath(url.pathname.slice(7), token);
    return path && (await Bun.file(path).exists())
      ? fileResponse(Bun.file(path), request, { "cache-control": "no-store" })
      : notFound();
  }
  if (url.pathname.startsWith("/stream/")) {
    const stream = url.pathname.slice(8);
    // ffmpeg stops reading for a while once it is far enough ahead, which
    // is not a dead connection; nothing else is let off the timeout.
    if (relay.has(stream)) server.timeout(request, 0);
    return relay.handle(request, stream);
  }
  if (url.pathname.startsWith("/artwork/")) {
    const path = runtime?.coordinator?.artworkPath(
      url.pathname.slice(9),
      token,
    );
    return path && (await Bun.file(path).exists())
      ? new Response(Bun.file(path), {
          headers: {
            "cache-control": "no-store",
            "content-type": "image/jpeg",
          },
        })
      : notFound();
  }
  return notFound();
}

const server = Bun.serve({
  hostname: config.bindAddress,
  port: config.port,
  routes: {
    "/health": () => {
      const sessions = [...runtimes.values()].flatMap((runtime) =>
        runtime.coordinator
          ? [
              {
                sessionId: runtime.coordinator.id,
                huddleId: runtime.coordinator.room.huddleId,
                media: runtime.mediaState ?? null,
              },
            ]
          : [],
      );
      return Response.json({
        ok: true,
        sessionId: sessions.length === 1 ? sessions[0]?.sessionId : null,
        media: sessions.length === 1 ? sessions[0]?.media : null,
        sessions,
      });
    },
    "/favicon.ico": () => new Response(null, { status: 204 }),
    "/join": {
      POST: async (request: Request) => {
        const denied = controlDenied(request, config.localControlToken);
        if (denied) return denied;
        const { channelId, inviterUserId } = (await request.json()) as {
          channelId?: string;
          inviterUserId?: string;
        };
        if (
          !channelId?.match(/^[A-Z0-9]+$/) ||
          !inviterUserId?.match(/^[A-Z0-9]+$/)
        )
          return Response.json(
            { error: "Invalid channelId or inviterUserId" },
            { status: 400 },
          );
        try {
          log.info(
            { event: "local_join_requested", channelId, inviterUserId },
            "Local control requested huddle join",
          );
          const result = await joinHuddle(channelId, inviterUserId, {
            source: "local_api",
          });
          if ("refused" in result)
            return Response.json(
              {
                ok: false,
                refused: true,
                reason: result.reason,
                error: joinRefusedMessage(
                  "local_api",
                  result.reason,
                  channelId,
                ),
              },
              { status: 409 },
            );
          return Response.json({
            ok: true,
            ...result,
          });
        } catch (error) {
          log.error(
            { event: "local_join_failed", channelId, err: error },
            "Local control huddle join failed",
          );
          return Response.json({ error: safeError(error) }, { status: 502 });
        }
      },
    },
    "/tone": {
      POST: (request: Request) => {
        const denied = controlDenied(request, config.localControlToken);
        if (denied) return denied;
        const runtime = selectedRuntime(request);
        if (runtime instanceof Response) return runtime;
        const sent =
          runtime?.media.send({ type: "tone", frequency: 440 }) ?? false;
        log.debug(
          { event: "local_tone_requested", active: sent },
          "Local control requested test tone",
        );
        return Response.json({ ok: sent });
      },
    },
    "/data-message": {
      POST: async (request: Request) => {
        const denied = controlDenied(request, config.localControlToken);
        if (denied) return denied;
        const runtime = selectedRuntime(request);
        if (runtime instanceof Response) return runtime;
        const payload = await request.json().catch(() => undefined);
        if (
          !payload ||
          typeof payload !== "object" ||
          Array.isArray(payload) ||
          typeof payload.type !== "string"
        )
          return Response.json(
            { error: "Send a JSON object with a string type" },
            { status: 400 },
          );
        const sent =
          runtime?.media.send({ type: "data_broadcast", payload }) ?? false;
        log.debug(
          { event: "local_data_message_requested", active: sent },
          "Local control requested a data message",
        );
        return Response.json({ ok: sent });
      },
    },
    "/play": {
      POST: async (request: Request) => {
        const denied = controlDenied(request, config.localControlToken);
        if (denied) return denied;
        const runtime = selectedRuntime(request);
        if (runtime instanceof Response) return runtime;
        const coordinator = runtime?.coordinator;
        if (!coordinator)
          return Response.json({ error: "No active session" }, { status: 400 });
        const { url, userId } = (await request.json()) as {
          url?: string;
          userId?: string;
        };
        if (!url)
          return Response.json({ error: "Missing url" }, { status: 400 });
        const actor = userId ?? botUserId;
        const startedAt = Date.now();
        const result = await coordinator.agentAdd(actor, url);
        const durationMs = Date.now() - startedAt;
        log.info(
          {
            event: "local_play_requested",
            ok: result.ok,
            durationMs,
          },
          "Local control requested track play",
        );
        return Response.json({ ...result, durationMs });
      },
    },
    "/leave": {
      POST: async (request: Request) => {
        const denied = controlDenied(request, config.localControlToken);
        if (denied) return denied;
        const runtime = selectedRuntime(request);
        if (runtime instanceof Response) return runtime;
        await runtime?.coordinator?.endFromSlack();
        log.info(
          { event: "local_leave_requested", active: Boolean(runtime) },
          "Local control requested session end",
        );
        return Response.json({ ok: true });
      },
    },
  },
  fetch: mediaRoutes,
});
// A media host's processes reach the media routes through this socket, which
// the host serves on its own loopback.
const appSocket = config.mediaHostDir
  ? joinPath(config.mediaHostDir, appSocketName)
  : undefined;
if (appSocket) {
  await mkdir(config.mediaHostDir!, { recursive: true });
  await rm(appSocket, { force: true });
}
// A stream's reader stops for a while once it is far enough ahead, and the
// per-request timeout does not reach a Unix socket's requests, so it has no
// idle timeout. Bun's types leave idleTimeout out for Unix sockets, but it
// applies.
const mediaServer = appSocket
  ? Bun.serve({
      unix: appSocket,
      fetch: mediaRoutes,
      ...({ idleTimeout: 0 } as object),
    })
  : undefined;

/** The media process for a new runtime, which reports through handleMediaMessage. */
function createMediaSession(current: () => Runtime | undefined) {
  return new NativeMediaSession(
    (message) => {
      const runtime = current();
      if (runtime) handleMediaMessage(runtime, message);
    },
    (entryId) => {
      const runtime = current();
      return runtime?.coordinator?.audioPath(
        entryId,
        runtime.bootstrap.bridgeToken,
      );
    },
    mediaHost,
  );
}

/** Handles an event from a runtime's media backend, whichever it is. */
function handleMediaMessage(runtime: Runtime, message: MediaMessage) {
  if (message.type === "media_host_lost") {
    background("media_host_lost", mediaHostLost(runtime), {
      sessionId: runtime.coordinator?.id,
    });
    return;
  }
  if (runtime.held) {
    runtime.held.push(message);
    return;
  }
  const ownSession = message.sessionId === runtime.bootstrap.sessionId;
  if (message.type === "join_accepted") {
    if (ownSession && runtime.joinGate && !shuttingDown)
      runtime.joiningPlayer?.postInitialPlayer();
    return;
  }
  // Chime can announce existing shares before the coordinator is attached.
  if (ownSession && message.type === "content_shares" && !runtime.coordinator) {
    runtime.initialShares =
      Number((message.details as { count?: number })?.count) || 0;
    return;
  }
  // Client mods' messages say nothing about the media connection.
  if (message.type === "data_message") {
    if (ownSession) runtime.coordinator?.dataMessage(message.details);
    return;
  }
  // Audio presence is already logged by the media process and says nothing
  // about the bot's own media connection state.
  if (message.type === "audio_presence") {
    if (!ownSession) return;
    if (runtime.heldPresence) {
      runtime.heldPresence.push(message);
      return;
    }
    runtime.coordinator?.mediaEvent(
      message.type,
      message.details as Parameters<Coordinator["mediaEvent"]>[1],
    );
    return;
  }
  runtime.mediaState = { type: message.type, details: message.details };
  const detail = detailMessage(message.details);
  if (ownSession && message.type === "joined") runtime.joinGate?.resolve();
  if (ownSession && (message.type === "fatal" || message.type === "ended"))
    runtime.joinGate?.reject(
      new Error(`Chime join failed: ${detail}`, { cause: message }),
    );
  if (ownSession && message.type === "ended") runtime.leaveGate?.resolve();
  if (ownSession)
    runtime.coordinator?.mediaEvent(
      message.type,
      message.details as Parameters<Coordinator["mediaEvent"]>[1],
    );
  const fields = {
    event: "media_message",
    mediaSessionId: runtime.bootstrap.sessionId,
    mediaEvent: String(message.type),
    ...(message.type === "fatal" ? { error: detail } : {}),
  };
  if (message.type === "fatal")
    log.error(
      { ...fields, err: new Error(detail) },
      "Media reported fatal error",
    );
  else if (message.type === "playback_position")
    log.trace(fields, "Media playback position received");
  else log.info(fields, "Media message received");
}

function selectedRuntime(request: Request) {
  const sessionId = new URL(request.url).searchParams.get("sessionId");
  const active = [...runtimes.values()].filter(
    (runtime) => runtime.coordinator,
  );
  const runtime = sessionId
    ? active.find((runtime) => runtime.coordinator?.id === sessionId)
    : active.length <= 1
      ? active[0]
      : undefined;
  if (runtime) return runtime;
  if (!sessionId && !active.length) return;
  return Response.json(
    {
      error: sessionId
        ? "Session not found"
        : "sessionId is required when multiple huddles are active",
    },
    { status: 400 },
  );
}

// Both Slack sockets can connect while we verify the identity and start the
// catalog. Early interactions and invitations must wait for those checks.
const started = Promise.withResolvers<void>();
slackApp.onSuggestion = (interaction) =>
  coordinatorFor(interaction)?.suggestions(interaction) ?? Promise.resolve([]);
slackApp.onAction = async (interaction) => {
  await started.promise;
  const ready = startingPlayers.get(interaction.value);
  if (ready) {
    // Modal trigger IDs expire in three seconds. Don't replay a click
    // after a stalled connection, or dispatch it against a failed join.
    const joined = await Promise.race([ready, Bun.sleep(1_500)]);
    if (joined === undefined)
      return slackApp.ephemeral(
        interaction.channelId,
        interaction.userId,
        "Still joining. Try again in a moment.",
        interaction.threadTs,
      );
    if (!joined) return;
  }
  if (
    interaction.actionId === WRAPPED_ACTION_ID ||
    interaction.actionId === WRAPPED_OPEN_URL_ACTION_ID
  ) {
    if (wrapped) {
      return wrapped.action(
        interaction,
        coordinatorFor(interaction)?.room.uiThreadTs,
      );
    }
    if (
      interaction.actionId === WRAPPED_ACTION_ID &&
      interaction.channelId &&
      interaction.userId !== "unknown" &&
      !config.excludedUserIds.has(interaction.userId)
    ) {
      await slackApp
        .ephemeral(
          interaction.channelId,
          interaction.userId,
          "HuddleFM Wrapped is off.",
          coordinatorFor(interaction)?.room.uiThreadTs ?? interaction.threadTs,
        )
        .catch(() => {});
    }
    return;
  }
  return interaction.actionId === "restore_session"
    ? restoreEndedSession(interaction)
    : interaction.actionId === "unlike_track"
      ? undoLike(interaction)
      : userSettings.handles(interaction)
        ? userSettings.action(interaction)
        : (coordinatorFor(interaction)?.action(interaction) ??
          endedBeforeConfirming(interaction));
};
const initialRestore = Promise.withResolvers<void>();
const huddleConnected = slackHuddle.start(
  afterHuddleStartup(
    handleHuddleEvent,
    started.promise,
    initialRestore.promise,
  ),
);
const huddleReady = startupStep("slack_huddle_connect", huddleConnected);
[botUserId] = await startupStep(
  "connect",
  Promise.all([
    verifySlackIdentity(config),
    catalog.initialize(),
    slackApp.start(),
  ]),
);
companions = new CompanionChannels(store, slackHuddle, slackApp, botUserId);
companions.start();
for (const sessionId of saved.expiredIds) {
  companions.abandonSession(sessionId);
}
for (const player of saved.expiredPlayers) void endSavedPlayer(player);
started.resolve();
// Huddle member events ride the private realtime gateway, which drops them
// whenever its socket cycles, so periodically and after every reconnect the
// tracked participants are reconciled with Slack's actual huddle membership.
slackHuddle.onConnected = reconcileAllParticipants;
reconcileTimer = setInterval(reconcileAllParticipants, 60_000);
heartbeatTimer = setInterval(
  () =>
    store.touchSessions(
      [...runtimes.values()].flatMap((runtime) =>
        runtime.coordinator ? [runtime.coordinator.id] : [],
      ),
    ),
  sessionHeartbeatMs,
);
function handleHuddleEvent(event: HuddleEvent) {
  if (event.type === "DirectMessage") {
    void handleIntegrationDm(event).catch((error) =>
      log.warn(
        {
          event: "integration_dm_failed",
          userId: event.userId,
          err: error,
        },
        "Could not handle integration DM",
      ),
    );
    return;
  }
  if (event.type === "HuddleInvited") {
    // An excluded user is ignored everywhere else, so their invitation is
    // too, rather than joined only to sit alone until the alone timeout ends
    // it. It is declined, as an inaccessible channel's is, unless HuddleFM is
    // already in that huddle.
    if (config.excludedUserIds.has(event.inviterUserId)) {
      log.info(
        {
          event: "huddle_invite_ignored",
          channelId: event.channelId,
          callId: event.callId,
          inviterUserId: event.inviterUserId,
        },
        "Ignored a huddle invitation from an excluded user",
      );
      if (event.freeWilly && !huddleTaken(event.channelId, event.callId))
        void slackHuddle.decline(event.channelId, event.callId).catch((error) =>
          log.warn(
            {
              event: "invite_decline_failed",
              channelId: event.channelId,
              err: error,
            },
            "Could not decline a huddle invitation",
          ),
        );
      return;
    }
    log.info(
      {
        event: "huddle_invited",
        channelId: event.channelId,
        callId: event.callId,
        inviterUserId: event.inviterUserId,
      },
      "Huddle invitation received",
    );
    captureAnalytics("huddle.invited", {
      distinctId: event.inviterUserId,
      properties: { channelId: event.channelId, callId: event.callId },
    });
    void joinHuddle(event.channelId, event.inviterUserId, {
      callId: event.callId,
      inviteFreeWilly: event.freeWilly,
      source: "invite",
    }).catch(() => {});
    return;
  }
  if (event.type === "HuddleStarted") {
    void autoJoinHuddle(event).catch((error) =>
      log.warn(
        {
          event: "huddle_auto_join_failed",
          channelId: event.channelId,
          callId: event.callId,
          err: error,
        },
        "Could not auto join a new huddle",
      ),
    );
    return;
  }
  if (event.type === "ThreadActivity") {
    const runtime = [...runtimes.values()].find((runtime) => {
      const room = runtime.coordinator?.room;
      return room
        ? roomOwnsThread(room, event.channelId, event.threadTs)
        : false;
    });
    const mentioned =
      event.userId !== botUserId && event.text.includes(`<@${botUserId}>`);
    if (mentioned) {
      const settleMention = mentionReaction(event.channelId, event.messageTs);
      const bare = isBareMention(event.text, botUserId);
      const command = bare
        ? undefined
        : parseMentionCommand(stripMentions(event.text, botUserId));
      const coordinator = runtime?.coordinator;
      const failed = (name: string, message: string) => (error: unknown) => {
        settleMention(false);
        log.error(
          {
            event: name,
            channelId: event.channelId,
            userId: event.userId,
            err: error,
          },
          message,
        );
      };
      const hintFailed = (name: string, message: string) => (error: unknown) =>
        log.warn(
          { event: name, channelId: event.channelId, err: error },
          message,
        );
      const actionFailed = failed(
        "mention_action_failed",
        "Could not handle huddle mention",
      );
      const video = videoMention(
        command,
        coordinator,
        config.excludedUserIds.has(event.userId),
      );
      if (!coordinator) {
        void joinMentionedHuddle(event, video?.url)
          .then((joined) => settleMention(joined))
          .catch(actionFailed);
      } else if (bare) {
        const companionId = coordinator.room.companionChannelId;
        const mentionedInHuddleThread =
          Boolean(companionId) &&
          event.channelId === coordinator.room.sourceChannelId &&
          event.threadTs === coordinator.room.huddleThreadTs;
        // Someone in the huddle is added when they ask for the player, which
        // reaches anyone who turned controls channels off, or turned them
        // back on after joining.
        const optedOut = !store.companionChannelsEnabled(event.userId);
        const asked =
          mentionedInHuddleThread && coordinator.hasParticipant(event.userId);
        // Someone who turned controls channels off may only hear this in a
        // DM, where "here" isn't the thread.
        const hint = `The player is in <#${companionId}>. You can also mention me ${optedOut ? "in the huddle thread" : "here"} with a command.`;
        if (mentionedInHuddleThread && companionId) {
          void (
            asked
              ? companions.add(companionId, event.userId, "asked").then(
                  () => hint,
                  (error) => {
                    log.warn(
                      {
                        event: "requested_companion_invite_failed",
                        channelId: companionId,
                        userId: event.userId,
                        err: error,
                      },
                      "Could not add user who asked for the companion channel",
                    );
                    return `I couldn’t add you to the HuddleFM controls channel: ${safeError(error)}`;
                  },
                )
              : Promise.resolve(hint)
          )
            .then((text) =>
              mentionEphemeral(
                event.channelId,
                event.userId,
                text,
                event.threadTs,
                companionId,
              ),
            )
            .catch(
              hintFailed(
                "companion_mention_hint_failed",
                "Could not send companion channel mention hint",
              ),
            );
        }
        void coordinator
          .repost()
          .then(() => settleMention(true))
          .catch(actionFailed);
      } else if (video?.restricted) {
        settleMention(false);
        void mentionEphemeral(
          event.channelId,
          event.userId,
          "Choose Continue as session on the player to use the queue and other controls.",
          event.threadTs,
          coordinator.room.companionChannelId,
        ).catch(actionFailed);
      } else if (command) {
        // A command runs straight away, with no AI call.
        void runMentionCommand(coordinator, event.userId, command, {
          agentAvailable: agentConfigured(),
        })
          .then((reply) => {
            settleMention(reply.ok);
            return mentionEphemeral(
              event.channelId,
              event.userId,
              reply.text,
              event.threadTs,
              coordinator.room.companionChannelId,
            );
          })
          .catch(
            failed("mention_command_failed", "Could not run mention command"),
          );
      } else if (!agentConfigured()) {
        settleMention(false);
        void mentionEphemeral(
          event.channelId,
          event.userId,
          "Unknown command. Mention me with `help` for commands or without a command to repost the player.",
          event.threadTs,
          coordinator.room.companionChannelId,
        ).catch(
          hintFailed(
            "agent_unconfigured_notice_failed",
            "Could not send agent configuration notice",
          ),
        );
      } else {
        void runAgentCommand({
          coordinator,
          userId: event.userId,
          text: event.text,
          botUserId,
        })
          .then((reply) => {
            settleMention(reply.ok);
            return mentionEphemeral(
              event.channelId,
              event.userId,
              reply.text,
              event.threadTs,
              coordinator.room.companionChannelId,
            );
          })
          .catch(
            failed("mention_agent_failed", "Could not handle agent mention"),
          );
      }
    }
    if (!mentioned) runtime?.coordinator?.threadActivity(event.userId);
    return;
  }
  if (
    event.type === "ChannelLeft" ||
    event.type === "ChannelMemberJoined" ||
    event.type === "ChannelMemberLeft"
  ) {
    const runtime = [...runtimes.values()].find(
      ({ coordinator }) => coordinator?.room.uiChannelId === event.channelId,
    );
    const coordinator = runtime?.coordinator;
    if (!runtime || !coordinator) return;
    if (
      event.type === "ChannelLeft" ||
      (event.type === "ChannelMemberLeft" && event.userId === botUserId)
    ) {
      void migrateControls(runtime);
      return;
    }
    if (!coordinator.room.companionChannelId) return;
    if (event.type === "ChannelMemberJoined") {
      if (!coordinator.hasParticipant(event.userId))
        void companions
          .removeNow(event.channelId, event.userId)
          .catch((error) =>
            log.warn(
              {
                event: "unexpected_member_remove_failed",
                ...event,
                err: error,
              },
              "Could not remove unexpected companion channel member",
            ),
          );
      return;
    }
    // Leaving takes back asking to be added, for someone who turned
    // controls channels off.
    companions.left(event.channelId, event.userId);
    if (coordinator.hasParticipant(event.userId))
      void companions
        .add(event.channelId, event.userId)
        .catch((error) =>
          log.warn(
            { event: "active_member_reinvite_failed", ...event, err: error },
            "Could not restore active companion channel member",
          ),
        );
    return;
  }
  // The huddle is over, and with it any block on it.
  if (event.type === "HuddleEnded")
    store.setHuddleBlock(event.callId, undefined);
  const runtime = runtimeForCall(event.callId);
  if (!runtime?.coordinator) return;
  if (
    event.type === "MemberJoined" &&
    config.excludedUserIds.has(event.userId)
  ) {
    if (runtime.coordinator.room.companionChannelId)
      void companions
        .removeNow(runtime.coordinator.room.companionChannelId, event.userId)
        .catch(() => {});
    return;
  }
  if (event.type === "MemberJoined") {
    recentLeaves.clearUser(runtime.callId, event.userId);
    runtime.coordinator.memberJoined(event.userId);
    store.addSessionParticipant(runtime.coordinator.id, event.userId);
    if (runtime.coordinator.room.companionChannelId)
      addCompanionMember(
        runtime.coordinator.room.companionChannelId,
        event.userId,
      );
  }
  if (event.type === "MemberLeft") {
    recentLeaves.record(runtime.callId, event.userId);
    verifyLeave(runtime);
  }
  if (event.type === "HuddleEnded") void runtime.coordinator.endFromSlack();
}
await huddleReady;
if (config.canvasId) {
  void updateCanvas();
  canvasTimer = setInterval(() => void updateCanvas(), 15 * 60_000);
}
for (const session of store.restorableSessions())
  scheduleEndCleanup(session.id);
// Slack is reachable now. However long that took, as after a power cut, each
// saved session's window to be restored starts from here.
const restoresReadyAt = Date.now();
for (const session of saved.sessions) {
  session.resumeUntil = resumeDeadline(session, {
    loadedAt: sessionsLoadedAt,
    readyAt: restoresReadyAt,
    ttlMs: mediaHost ? hostedResumeTtlMs : resumeTtlMs,
  });
  // Kept, so a restart while it waits to be restored leaves it its window.
  store.extendResumeDeadline(session.id, session.resumeUntil);
  pendingRestores.set(session.id, session);
}
await retryRestores();
// An early invite must not reserve a huddle ahead of its saved session.
initialRestore.resolve();
if (pendingRestores.size)
  restoreTimer ??= setInterval(
    () => background("retry_restores", retryRestores()),
    5_000,
  );
log.info(
  {
    event: "ready",
    botUserId,
    serverUrl: server.url.href,
    pendingRestores: pendingRestores.size,
    durationMs: Date.now() - startupAt,
  },
  "HuddleFM ready",
);
captureAnalytics("app.ready", {
  properties: {
    restoredSessions: saved.sessions.length - pendingRestores.size,
    pendingRestores: pendingRestores.size,
    durationMs: Date.now() - startupAt,
  },
});

const shutdownTimeoutMs = 30_000;
let shutdownSignalAt = 0;
const shutdown = async () => {
  if (shuttingDown) {
    // A signal sent to the process group arrives twice at once, directly and
    // forwarded by `bun run`; only a later one is someone asking again.
    if (Date.now() - shutdownSignalAt < 2_000) return;
    log.warn({ event: "shutdown_forced" }, "Forcing exit on repeated signal");
    flushLogs();
    process.exit(1);
  }
  shuttingDown = true;
  const startedAt = (shutdownSignalAt = Date.now());
  log.info(
    { event: "shutdown_started", activeSessions: runtimes.size },
    "Shutdown started",
  );
  captureAnalytics("app.shutdown_started", {
    properties: { activeSessions: runtimes.size },
  });
  const failsafe = setTimeout(() => {
    log.error(
      { event: "shutdown_timeout", durationMs: Date.now() - startedAt },
      "Shutdown did not complete in time; exiting",
    );
    flushLogs();
    process.exit(1);
  }, shutdownTimeoutMs);
  failsafe.unref();
  try {
    await shutdownSteps();
    captureAnalytics("app.shutdown_completed", {
      properties: { durationMs: Date.now() - startedAt },
    });
    log.info(
      { event: "shutdown_completed", durationMs: Date.now() - startedAt },
      "Shutdown complete",
    );
  } catch (error) {
    log.error({ event: "shutdown_failed", err: error }, "Shutdown failed");
    captureAnalytics("app.shutdown_failed", {
      properties: { durationMs: Date.now() - startedAt },
    });
  }
  await shutdownAnalytics();
  flushLogs();
  process.exit(0);
};

async function shutdownSteps() {
  canvasPending = false;
  clearInterval(restoreTimer);
  clearInterval(canvasTimer);
  clearTimeout(canvasDelay);
  clearInterval(reconcileTimer);
  clearInterval(heartbeatTimer);
  for (const timer of participantRecheckTimers.values()) clearTimeout(timer);
  participantRecheckTimers.clear();
  companions.stop();
  for (const timer of endCleanupTimers.values()) clearTimeout(timer);
  log.debug({ event: "shutdown_canvas_wait" }, "Waiting for Canvas update");
  await canvasUpdate;
  log.debug({ event: "shutdown_restore_wait" }, "Waiting for session restores");
  // Not past the failsafe: a join waits up to 30 s for media, and the rest
  // of shutdown needs time too. A session still joining is restored after.
  await Promise.race([Promise.allSettled([...restoreWork]), Bun.sleep(15_000)]);
  const resumeUntil =
    Date.now() + (mediaHost ? hostedResumeTtlMs : resumeTtlMs);
  log.info(
    {
      event: "shutdown_suspending_sessions",
      activeSessions: runtimes.size,
      detaching: Boolean(mediaHost),
    },
    "Suspending active sessions",
  );
  await Promise.allSettled(
    [...runtimes.values()].map(async (runtime) => {
      const coordinator = runtime.coordinator;
      if (!coordinator) {
        await Promise.allSettled([
          runtime.joiningPlayer?.discardInitialPlayer(),
          runtime.media.close(),
        ]);
        return;
      }
      // On a media host the music plays on, and this app attaches to it
      // again once it is back.
      // Media whose host went is restored by rejoining instead.
      const detach = runtime.media.hosted && runtime.media.connected;
      const suspended = await coordinator.suspendForRestart(resumeUntil, {
        hold: detach ? () => runtime.media.hold() : undefined,
      });
      if (!detach || coordinator.singleVideo) return;
      if (suspended) await runtime.media.detach();
      else await runtime.media.close();
    }),
  );
  // Suspended sessions are no longer active, so this clears them from the
  // canvas rather than leaving them listed as playing while the bot is down.
  if (config.canvasSections.includes("active-sessions")) {
    log.debug({ event: "shutdown_canvas_final" }, "Clearing Canvas sessions");
    // Bounded, so a slow Slack cannot use up the shutdown failsafe.
    await Promise.race([updateCanvas(true), Bun.sleep(5_000)]);
  }
  log.debug({ event: "shutdown_server" }, "Stopping server");
  server.stop();
  mediaServer?.stop();
  // Include failed joins already removed from runtimes. Leave time for the
  // rest of shutdown if Slack is unresponsive.
  await Promise.race([playerRemovals.drain(), Bun.sleep(5_000)]);
  log.debug({ event: "shutdown_slack_app" }, "Stopping Slack app");
  await slackApp.stop();
  log.debug(
    { event: "shutdown_huddle_connection" },
    "Stopping huddle connection",
  );
  slackHuddle.stop();
  userSettings.close();
  for (const opening of openings) opening.abort();
  await Promise.race([
    Promise.all([...openings].map((opening) => opening.pick)),
    Bun.sleep(5_000),
  ]);
  log.debug({ event: "shutdown_catalog" }, "Closing media catalog");
  await catalog.close();
  log.debug({ event: "shutdown_scrobbling" }, "Stopping scrobbling");
  await scrobbling.stop();
  log.debug({ event: "shutdown_store" }, "Closing store");
  store.close();
  log.debug({ event: "shutdown_audit" }, "Flushing audit log");
  await audit.flush();
}
process.on("SIGINT", shutdown);
process.on("SIGTERM", shutdown);

function detailMessage(details: unknown) {
  return safeError(
    details && typeof details === "object" && "message" in details
      ? (details as { message?: unknown }).message
      : details,
  );
}
