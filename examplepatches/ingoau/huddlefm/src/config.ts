import { parseCanvasSections } from "./canvas.ts";
import { parseDuckingMode } from "./ducking.ts";

const required = ["SLACK_WORKSPACE_URL", "SLACK_XOXD"] as const;

export function parseIds(value = "") {
  return new Set(value.split(/[\s,]+/).filter(Boolean));
}

export function optionalText(value?: string) {
  const text = value?.trim();
  return text || undefined;
}

/**
 * A whole number no smaller than `minimum`, or `fallback` when the value is
 * unset or not one. A typo must not leave, say, track preparation with no
 * slots at all.
 */
export function parseWholeNumber(
  value: string | undefined,
  fallback: number,
  minimum = 0,
  maximum = Number.MAX_SAFE_INTEGER,
) {
  const text = value?.trim();
  if (!text) return fallback;
  const parsed = Number(text);
  return Number.isInteger(parsed) && parsed >= minimum && parsed <= maximum
    ? parsed
    : fallback;
}

/**
 * What a Slack role may do in a session without joining its huddle: nothing,
 * end the session, or everything a host can.
 */
export type RolePermissions = "none" | "end" | "host";

const rolePermissionLevels: readonly string[] = ["none", "end", "host"];

/**
 * The permissions channel managers and workspace admins hold, with anything
 * worth telling whoever runs the bot. Both default to ending the session. A
 * value that is not a level falls back to that default rather than failing
 * startup, and the legacy WORKSPACE_ADMINS_AS_MANAGERS still means host when
 * WORKSPACE_ADMIN_PERMISSIONS is unset.
 */
export function parseRolePermissions(env: Record<string, string | undefined>) {
  const warnings: string[] = [];
  const level = (name: string, fallback: RolePermissions) => {
    const text = optionalText(env[name])?.toLowerCase();
    if (!text) return fallback;
    if (rolePermissionLevels.includes(text)) return text as RolePermissions;
    warnings.push(
      `${name} must be none, end, or host; using ${fallback} instead`,
    );
    return fallback;
  };
  const legacyAdmins = optionalText(env.WORKSPACE_ADMINS_AS_MANAGERS);
  const adminsSet = Boolean(optionalText(env.WORKSPACE_ADMIN_PERMISSIONS));
  if (legacyAdmins)
    warnings.push(
      adminsSet
        ? "WORKSPACE_ADMINS_AS_MANAGERS is ignored because WORKSPACE_ADMIN_PERMISSIONS is set"
        : "WORKSPACE_ADMINS_AS_MANAGERS is deprecated; use WORKSPACE_ADMIN_PERMISSIONS instead",
    );
  return {
    channelManagers: level("CHANNEL_MANAGER_PERMISSIONS", "end"),
    workspaceAdmins: level(
      "WORKSPACE_ADMIN_PERMISSIONS",
      !adminsSet && legacyAdmins === "true" ? "host" : "end",
    ),
    warnings,
  };
}

/**
 * What video mode allows, from the VIDEO_* settings. A value that is not a
 * whole number in range keeps its default.
 */
export function parseVideoLimits(env: Record<string, string | undefined>) {
  return {
    durationSeconds: parseWholeNumber(
      env.VIDEO_DURATION_LIMIT_SECONDS,
      3_600,
      1,
    ),
    downloadBytes: parseWholeNumber(
      env.VIDEO_DOWNLOAD_LIMIT_BYTES,
      1_500_000_000,
      1,
    ),
    maxHeight: parseWholeNumber(env.VIDEO_MAX_HEIGHT, 720, 240, 1_080),
    maxFps: parseWholeNumber(env.VIDEO_MAX_FPS, 30, 5, 30),
    // 0 turns video mode off.
    sessionLimit: parseWholeNumber(env.VIDEO_SESSION_LIMIT, 2),
    cacheBytes: parseWholeNumber(env.VIDEO_CACHE_LIMIT_BYTES, 5_000_000_000),
  };
}

// A longer timer overflows and fires at once.
const longestTimerMs = 2_147_483_647;

/**
 * The port, playback limits and leave timers, with anything worth telling
 * whoever runs the bot. A value out of range keeps its default rather than
 * becoming 0 or NaN, which would end every session as it starts.
 */
export function parseLimits(env: Record<string, string | undefined>) {
  const warnings: string[] = [];
  const whole = (
    name: string,
    fallback: number,
    minimum: number,
    maximum?: number,
  ) => {
    const parsed = parseWholeNumber(env[name], fallback, minimum, maximum);
    const text = optionalText(env[name]);
    if (text && Number(text) !== parsed)
      warnings.push(
        `${name} must be a whole number ${maximum === undefined ? `of at least ${minimum}` : `from ${minimum} to ${maximum}`}; using ${fallback} instead`,
      );
    return parsed;
  };
  const volume = () => {
    const text = optionalText(env.INITIAL_VOLUME);
    if (!text) return 0.35;
    const parsed = Number(text);
    if (parsed >= 0 && parsed <= 1) return parsed;
    warnings.push(
      "INITIAL_VOLUME must be a fraction from 0 to 1; using 0.35 instead",
    );
    return 0.35;
  };
  return {
    port: whole("PORT", 3_210, 1, 65_535),
    queueLimit: whole("QUEUE_LIMIT", 50, 1),
    durationSeconds: whole("TRACK_DURATION_LIMIT_SECONDS", 1_200, 1),
    downloadBytes: whole("TRACK_DOWNLOAD_LIMIT_BYTES", 100_000_000, 1),
    initialVolume: volume(),
    aloneMs: whole("ALONE_TIMEOUT_MS", 120_000, 1_000, longestTimerMs),
    idleMs: whole("IDLE_TIMEOUT_MS", 600_000, 1_000, longestTimerMs),
    pausedMs: whole("PAUSED_TIMEOUT_MS", 600_000, 1_000, longestTimerMs),
    warnings,
  };
}

export type WrappedR2Config = {
  endpoint: string;
  bucket: string;
  accessKeyId: string;
  secretAccessKey: string;
};

export type WrappedConfig = WrappedR2Config & {
  year: number;
  publicUrl: string;
};

function requireHttpUrl(env: Record<string, string | undefined>, name: string) {
  const value = optionalText(env[name]);
  if (!value) throw new Error(`Missing ${name}`);
  const parsed = URL.parse(value);
  if (
    !parsed ||
    (parsed.protocol !== "http:" && parsed.protocol !== "https:")
  ) {
    throw new Error(`${name} must be an http or https URL`);
  }
  if (parsed.search || parsed.hash) {
    throw new Error(`${name} must not include a query or fragment`);
  }
  return value.replace(/\/+$/, "");
}

/**
 * R2 credentials alone, when configured, so previously hosted Wrapped pages can
 * still be deleted when a user deletes their data after WRAPPED is turned off.
 */
export function parseWrappedR2Config(
  env: Record<string, string | undefined>,
): WrappedR2Config | undefined {
  const endpointRaw = optionalText(env.WRAPPED_R2_ENDPOINT);
  const bucket = optionalText(env.WRAPPED_R2_BUCKET);
  const accessKeyId = optionalText(env.WRAPPED_R2_ACCESS_KEY_ID);
  const secretAccessKey = optionalText(env.WRAPPED_R2_SECRET_ACCESS_KEY);
  if (!endpointRaw || !bucket || !accessKeyId || !secretAccessKey)
    return undefined;
  const parsed = URL.parse(endpointRaw);
  if (
    !parsed ||
    (parsed.protocol !== "http:" && parsed.protocol !== "https:") ||
    parsed.search ||
    parsed.hash
  )
    return undefined;
  return {
    endpoint: endpointRaw.replace(/\/+$/, ""),
    bucket,
    accessKeyId,
    secretAccessKey,
  };
}

/**
 * HuddleFM Wrapped settings. Off unless WRAPPED=true; when on, the public base
 * URL and R2 credentials must be provided so generated pages can be hosted.
 */
export function parseWrappedConfig(
  env: Record<string, string | undefined>,
  now = new Date(),
): WrappedConfig | undefined {
  if (env.WRAPPED !== "true") return undefined;
  const publicUrl = requireHttpUrl(env, "WRAPPED_PUBLIC_URL");
  const endpoint = requireHttpUrl(env, "WRAPPED_R2_ENDPOINT");
  const bucket = optionalText(env.WRAPPED_R2_BUCKET);
  if (!bucket) throw new Error("Missing WRAPPED_R2_BUCKET");
  const accessKeyId = optionalText(env.WRAPPED_R2_ACCESS_KEY_ID);
  if (!accessKeyId) throw new Error("Missing WRAPPED_R2_ACCESS_KEY_ID");
  const secretAccessKey = optionalText(env.WRAPPED_R2_SECRET_ACCESS_KEY);
  if (!secretAccessKey) throw new Error("Missing WRAPPED_R2_SECRET_ACCESS_KEY");
  const year = parseWholeNumber(
    env.WRAPPED_YEAR,
    now.getFullYear(),
    2020,
    2100,
  );
  return {
    year,
    publicUrl,
    endpoint,
    bucket,
    accessKeyId,
    secretAccessKey,
  };
}

export function loadConfig() {
  for (const name of required)
    if (!process.env[name]) throw new Error(`Missing ${name}`);

  const xoxc =
    optionalText(process.env.SLACK_ENTERPRISE_XOXC) ??
    optionalText(process.env.SLACK_XOXC);
  if (!xoxc) throw new Error("Missing SLACK_XOXC or SLACK_ENTERPRISE_XOXC");
  // Without these, HuddleFM sets up its own Slack app.
  const xoxp = optionalText(process.env.SLACK_XOXP);
  const xapp = optionalText(process.env.SLACK_XAPP);
  if (Boolean(xoxp) !== Boolean(xapp))
    throw new Error(
      "Set both SLACK_XOXP and SLACK_XAPP, or neither to let HuddleFM set up its own Slack app",
    );
  const { warnings, ...limits } = parseLimits(process.env);

  return {
    ...limits,
    warnings,
    workspaceUrl: process.env.SLACK_WORKSPACE_URL!,
    xoxp,
    xapp,
    xoxc,
    // The workspace's own session token, which sets up the Slack app.
    workspaceXoxc: optionalText(process.env.SLACK_XOXC),
    xoxd: process.env.SLACK_XOXD!,
    teamId: process.env.SLACK_TEAM_ID,
    bindAddress: process.env.BIND_ADDRESS ?? "127.0.0.1",
    // Where a media host's sockets are, when the media runs in its own
    // container: see src/media-host/.
    mediaHostDir: optionalText(process.env.MEDIA_HOST_DIR),
    mediaRegion: process.env.CHIME_MEDIA_REGION ?? "ap-southeast-2",
    duckingMode: parseDuckingMode(process.env.DUCKING_MODE),
    lyricsOffsetMs: parseWholeNumber(
      process.env.LYRICS_OFFSET_MS,
      0,
      -10_000,
      10_000,
    ),
    loudnessNormalization: process.env.LOUDNESS_NORMALIZATION === "true",
    // Users linking their own Jellyfin servers; on unless turned off.
    jellyfin: process.env.JELLYFIN_ENABLED !== "false",
    preparationConcurrency: parseWholeNumber(
      process.env.TRACK_PREPARATION_CONCURRENCY,
      2,
      1,
    ),
    mediaCacheBytes: parseWholeNumber(
      process.env.MEDIA_CACHE_LIMIT_BYTES,
      1_000_000_000,
    ),
    mediaCacheMaxAgeDays: parseWholeNumber(
      process.env.MEDIA_CACHE_MAX_AGE_DAYS,
      30,
    ),
    video: parseVideoLimits(process.env),
    // The image sets this; empty turns proof-of-origin tokens off.
    potServerHome: optionalText(process.env.BGUTIL_SERVER_HOME),
    youtubeCookiesFile: optionalText(process.env.YOUTUBE_COOKIES_FILE),
    warningMs: 120_000,
    managerUserId: process.env.MANAGER_USER_ID,
    rolePermissions: parseRolePermissions(process.env),
    excludedUserIds: parseIds(process.env.EXCLUDED_USER_IDS),
    integrationUserIds: parseIds(process.env.INTEGRATION_USER_IDS),
    forcedCompanionChannelIds: parseIds(
      process.env.FORCE_COMPANION_CHANNEL_IDS,
    ),
    canvasId: process.env.SLACK_CANVAS_ID,
    canvasSections: parseCanvasSections(process.env.CANVAS_SECTIONS),
    footer: optionalText(process.env.FOOTER),
    localControlToken: process.env.LOCAL_CONTROL_TOKEN,
    lastFmApiKey: process.env.LASTFM_API_KEY,
    lastFmSharedSecret: process.env.LASTFM_SHARED_SECRET,
    posthogApiKey: process.env.POSTHOG_API_KEY,
    posthogHost: process.env.POSTHOG_HOST ?? "https://us.i.posthog.com",
    // Off unless asked for: what people ask the agent stays out of PostHog.
    posthogLlmContent: process.env.POSTHOG_LLM_CONTENT === "true",
    openRouterApiKey: optionalText(process.env.OPENROUTER_API_KEY),
    aprilFools: process.env.APRIL_FOOLS === "true",
    wrapped: parseWrappedConfig(process.env),
    wrappedR2: parseWrappedR2Config(process.env),
  };
}
