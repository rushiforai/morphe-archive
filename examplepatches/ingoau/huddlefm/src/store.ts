import { Database, type SQLQueryBindings } from "bun:sqlite";
import { mkdirSync } from "node:fs";
import { dirname } from "node:path";
import type { MediaForm, TrackKind, TrackMetadata } from "./tracks.ts";
import type { LinkedServer } from "./jellyfin.ts";

export const capabilities = [
  "add",
  "add-bulk",
  "remove-own",
  "manage-queue",
  "vote-skip",
  "skip",
  "pause",
  "volume",
  "configure-settings",
  "clear",
  "end-session",
] as const;
export type Capability = (typeof capabilities)[number];

export const permissionPresets = {
  default: ["add", "remove-own", "vote-skip", "skip", "pause", "volume"],
  // What the default was before everyone could skip, pause and set the
  // volume, with skipping by a vote of the huddle.
  restrictive: ["add", "remove-own", "vote-skip"],
  "host-only": [],
  collaborative: capabilities.filter(
    (capability) => capability !== "clear" && capability !== "end-session",
  ),
};

// A huddle lasts hours at most, so a block this old is of one long over.
export const huddleBlockMaxAgeMs = 2 * 24 * 60 * 60_000;

/** Music, or watching videos together on a screen share. */
export const mediaModes = ["music", "video"] as const;
export type MediaMode = (typeof mediaModes)[number];

const mediaForms = ["audio", "video", "music_video"] as const;
const trackKinds = ["song", "video"] as const;

export const displayModes = ["default", "lyrics", "off"] as const;
export type DisplayMode = (typeof displayModes)[number];
export const transitionModes = ["none", "gapless", "adaptive"] as const;
export type TransitionMode = (typeof transitionModes)[number];

export const duckingModes = ["off", "gentle", "strong"] as const;
export type DuckingMode = (typeof duckingModes)[number];

export const duckingModeLabels: Record<DuckingMode, string> = {
  off: "Off",
  gentle: "Gentle",
  strong: "Strong",
};

export const scrobblingModes = [
  "always",
  "ask",
  "ask_track",
  "disabled",
] as const;
export type ScrobblingMode = (typeof scrobblingModes)[number];

// What a listener lets the huddle mix draw on: the songs they have added or
// liked in HuddleFM, and their listening on each scrobbling service.
export const huddleMixSources = ["added", "lastfm", "listenbrainz"] as const;

// Told once to a host who turned controls channels off, so they know where
// the player went and how to reach it.
export const companionOptOutNotice = "companion_channels_off";
export type HuddleMixSource = (typeof huddleMixSources)[number];

// The sources a listener could give the huddle mix right now: their HuddleFM
// history, and each scrobbling service they have connected.
export function usableHuddleMixSources(
  settings: Pick<UserScrobbling, "lastFmSessionKey" | "listenBrainzToken">,
): HuddleMixSource[] {
  return huddleMixSources.filter(
    (source) =>
      source === "added" ||
      (source === "lastfm" && Boolean(settings.lastFmSessionKey)) ||
      (source === "listenbrainz" && Boolean(settings.listenBrainzToken)),
  );
}

/** Session settings saved for a channel; a missing field keeps the default. */
export type ChannelDefaults = {
  volume?: number;
  autoplay?: AutoplayMode;
  videoAutoplay?: boolean;
  loopMode?: LoopMode;
  displayMode?: DisplayMode;
  transitionMode?: TransitionMode;
  duckingMode?: DuckingMode;
  anchorEnabled?: boolean;
  progressBar?: boolean;
  communism?: boolean;
  permissions?: Capability[];
};

// Keeps only the fields that still hold a valid value, so a row saved by an
// older or newer version cannot put a session into an unknown state.
export function parseChannelDefaults(
  saved: Record<string, unknown>,
): ChannelDefaults {
  const defaults: ChannelDefaults = {};
  const { volume } = saved;
  if (typeof volume === "number" && volume >= 0 && volume <= 1)
    defaults.volume = volume;
  const autoplay = modeOf(autoplayModes, saved.autoplay);
  if (autoplay) defaults.autoplay = autoplay;
  if (typeof saved.videoAutoplay === "boolean")
    defaults.videoAutoplay = saved.videoAutoplay;
  const loopMode = modeOf(loopModes, saved.loopMode);
  if (loopMode) defaults.loopMode = loopMode;
  const displayMode = modeOf(displayModes, saved.displayMode);
  if (displayMode) defaults.displayMode = displayMode;
  const transitionMode = modeOf(transitionModes, saved.transitionMode);
  if (transitionMode) defaults.transitionMode = transitionMode;
  const duckingMode = modeOf(duckingModes, saved.duckingMode);
  if (duckingMode) defaults.duckingMode = duckingMode;
  if (typeof saved.anchorEnabled === "boolean")
    defaults.anchorEnabled = saved.anchorEnabled;
  if (typeof saved.progressBar === "boolean")
    defaults.progressBar = saved.progressBar;
  if (typeof saved.communism === "boolean")
    defaults.communism = saved.communism;
  if (Array.isArray(saved.permissions))
    defaults.permissions = capabilities.filter((capability) =>
      (saved.permissions as unknown[]).includes(capability),
    );
  return defaults;
}

export const autoplayModes = ["off", "related", "huddle"] as const;
export type AutoplayMode = (typeof autoplayModes)[number];

export function modeOf<M extends string>(modes: readonly M[], value: unknown) {
  return modes.includes(value as M) ? (value as M) : undefined;
}

// Autoplay and loop were on/off toggles before they became modes, so a stored
// boolean still reads as the first non-off mode.
function parseMode<M extends string>(modes: readonly M[], value: unknown): M {
  if (value === true || value === 1 || value === "1") return modes[1]!;
  return modeOf(modes, value) ?? modes[0]!;
}

export function parseAutoplayMode(value: unknown) {
  return parseMode(autoplayModes, value);
}

export const autoplayModeLabels: Record<AutoplayMode, string> = {
  off: "Off",
  related: "Related",
  huddle: "Huddle mix",
};

export const loopModes = ["off", "track", "queue"] as const;
export type LoopMode = (typeof loopModes)[number];

export function parseLoopMode(value: unknown) {
  return parseMode(loopModes, value);
}

export const loopModeLabels: Record<LoopMode, string> = {
  off: "Off",
  track: "Track",
  queue: "Queue",
};

export const recentTrackLimit = 100;
// How many distinct autoplayed songs count as "recent" when keeping the
// mix's own output out of listeners' taste profiles.
const recentAutomaticLimit = 500;
// Likes are read newest first, so this is how far back an enthusiastic
// listener's profile reaches. Every other taste source is capped too; without
// one, somebody's own likes can crowd out everything else they have listened
// to. Generous next to the 25 recent adds, since a like is rarer and the tail
// past it has decayed to little in any case.
const recentLikeLimit = 50;

export const usageLabels = {
  added: "Songs added",
  removed: "Songs removed",
  next: "Next",
  previous: "Previous",
  forward: "Fast-forward",
  back: "Rewind",
  paused: "Pause",
  resumed: "Resume",
  volume: "Volume changes",
  reordered: "Queue moves",
  shuffled: "Queue shuffles",
  cleared: "Queue clears",
  settings: "Settings changes",
} as const;
export type UsageKey = keyof typeof usageLabels;
export type UsageCounts = { [key in UsageKey]: number };

export type PlayRecord = {
  userId: string;
  title: string;
  artist: string;
  playedAt: number;
};

export type RoomPlayRecord = {
  title: string;
  artist: string;
  playedAt: number;
};

// How one upload of a song has gone down, in every room: see songReception.
export type SongReception = {
  sourceId: string;
  title: string;
  artist: string;
  plays: number;
  skips: number;
  removals: number;
};

export type SkipRecord = {
  userId: string;
  title: string;
  artist: string;
  weight: number;
  skippedAt: number;
};

/** What Your data shows of one kind of song a user is kept with. */
export type UserSongs = {
  count: number;
  recent: { title: string; artist: string }[];
};

export type UserData = {
  added: UserSongs;
  plays: UserSongs;
  likes: UserSongs;
  skips: UserSongs;
  scrobbles: number;
  saves: SessionSave[];
  channelSaves: SessionSave[];
};

const userDataRecentLimit = 5;

export type LikeRecord = {
  userId: string;
  title: string;
  artist: string;
  likedAt: number;
};

type SavedTrack = {
  id: string;
  requesterId: string;
  sourceInput: string;
  canonicalUrl: string;
  sourceId: string;
  title: string;
  artist: string;
  album?: string;
  duration?: number;
  artwork?: string;
  kind?: TrackKind;
  live?: boolean;
  automatic?: boolean;
  // Video mode's autoplay picked it from YouTube's related videos.
  relatedVideo?: boolean;
  status: string;
  filePath?: string;
  /** What the prepared file holds. */
  form?: MediaForm;
  introSeconds?: number;
  outroSeconds?: number;
  fadeInSeconds?: number;
  fadeOutSeconds?: number;
  gainDb?: number;
  plays?: number;
  queuePosition?: number;
};

type RecentTrack = Pick<
  SavedTrack,
  | "id"
  | "sourceInput"
  | "canonicalUrl"
  | "sourceId"
  | "title"
  | "artist"
  | "album"
  | "duration"
  | "artwork"
  | "kind"
  | "live"
>;

export type RoomSkip = {
  // Absent for skips recorded before who skipped was kept, or forgotten.
  userId?: string;
  sourceId?: string;
  title: string;
  artist: string;
  skippedAt: number;
};

export type RoomAdd = {
  // Empty once the adder asked to be forgotten.
  requesterId: string;
  sourceId: string;
  title: string;
  artist: string;
};

/**
 * When a saved session stops being restorable, once the app that loaded it at
 * `loadedAt` could reach Slack at `readyAt`. The wait for Slack, as for the
 * network after a power cut, never counts against it: a suspended session's
 * deadline moves on by that wait, and an interrupted one, which has none of
 * its own, gets `ttlMs` from then.
 */
export function resumeDeadline(
  session: Pick<SavedSession, "resumeUntil" | "interrupted">,
  {
    loadedAt,
    readyAt,
    ttlMs,
  }: { loadedAt: number; readyAt: number; ttlMs: number },
) {
  if (session.interrupted) return readyAt + ttlMs;
  return session.resumeUntil + Math.max(0, readyAt - loadedAt);
}

export type SavedSession = {
  id: string;
  huddleId: string;
  callId: string;
  channelId: string;
  threadTs: string;
  sourceChannelId?: string;
  huddleThreadTs?: string;
  companionChannelId?: string;
  uiTs: string;
  revision: number;
  // When the session started, for its length.
  createdAt?: number;
  creatorId: string;
  hostId?: string;
  state: string;
  volume: number;
  autoplay: AutoplayMode;
  // Video mode's own autoplay: related videos, or nothing. Absent on
  // sessions saved before it existed.
  videoAutoplay?: boolean;
  loopMode: LoopMode;
  transitionMode: TransitionMode;
  // Absent on sessions saved before ducking existed, and on any session that
  // never overrode the configured default.
  duckingMode?: DuckingMode;
  displayMode: DisplayMode;
  anchorEnabled: boolean;
  mediaMode: MediaMode;
  captions: boolean;
  progressBar?: boolean;
  // Everyone in the huddle may do everything, and nobody takes over as host.
  // Kept through a restart, but never in a saved session.
  communism?: boolean;
  playbackSeconds: number;
  listenedSeconds: number;
  watchedSeconds: number;
  resumeUntil: number;
  // Saved by no shutdown, as a crash or power cut left it: it has no deadline
  // of its own, so `resumeUntil` counts from when it was last known alive.
  interrupted?: boolean;
  endText?: string;
  endBlocks?: unknown[];
  permissions: string[];
  tracks: SavedTrack[];
};

export type UserScrobbling = {
  lastFmUsername?: string;
  lastFmSessionKey?: string;
  lastFmEnabled: boolean;
  lastFmPendingToken?: string;
  lastFmPendingAt?: number;
  listenBrainzUsername?: string;
  listenBrainzToken?: string;
  listenBrainzEnabled: boolean;
  // Whether the listener takes part in the huddle mix at all: true while any
  // of their sources is.
  huddleMixOptIn: boolean;
  // The usable sources the listener gives the mix. A service they have not
  // connected is never listed, whatever its saved choice.
  huddleMixSources: HuddleMixSource[];
  mode: ScrobblingMode;
  // Songs the listener adds themselves scrobble without asking, when their
  // mode asks first.
  scrobbleOwnTracks: boolean;
  // HuddleFM adds the user to a huddle's controls channel when they join it.
  // Off, they stay out unless they ask to be added.
  companionChannels: boolean;
};

export type CanvasStats = ReturnType<Store["canvasStats"]>;

type PendingScrobble = {
  id: string;
  sessionId: string;
  userId: string;
  service: string;
  listenedAt: number;
  attempts: number;
  // The listener said yes to this one track, so it is sent even though
  // scrobbling is off for them in its session.
  confirmed: boolean;
  track: {
    id: string;
    requesterId: string;
    title: string;
    artist: string;
    album?: string;
    duration?: number;
    automatic?: boolean;
  };
};

type Row = Record<string, unknown>;

type SessionSnapshot = {
  state: string;
  playbackSeconds: number;
  displayMode: DisplayMode;
  anchorEnabled: boolean;
  queue: string[];
};

const sessionColumns = {
  status: "status",
  hostId: "host_id",
  volume: "volume",
  autoplay: "autoplay",
  videoAutoplay: "video_autoplay",
  loopMode: "loop_mode",
  transitionMode: "transition_mode",
  duckingMode: "ducking_mode",
  playbackSeconds: "playback_seconds",
  listenedSeconds: "listened_seconds",
  displayMode: "display_mode",
  anchorEnabled: "anchor_enabled",
  mediaMode: "media_mode",
  singleVideo: "single_video",
  captions: "captions",
  progressBar: "progress_bar",
  communism: "communism",
  watchedSeconds: "watched_seconds",
};

const trackColumns = {
  status: "status",
  filePath: "file_path",
  title: "title",
  artist: "artist",
  album: "album",
  duration: "duration",
  artwork: "artwork",
  introSeconds: "intro_seconds",
  outroSeconds: "outro_seconds",
  fadeInSeconds: "fade_in_seconds",
  fadeOutSeconds: "fade_out_seconds",
  requesterId: "requester_id",
  automatic: "automatic",
  form: "media_form",
  isVideo: "is_video",
  gainDb: "gain_db",
  plays: "plays",
  lastingFailure: "lasting_failure",
};

const addedColumns = [
  ["sessions", "autoplay", "TEXT NOT NULL DEFAULT 'off'"],
  ["sessions", "loop_mode", "TEXT NOT NULL DEFAULT 'off'"],
  ["sessions", "transition_mode", "TEXT NOT NULL DEFAULT 'none'"],
  ["sessions", "ducking_mode", "TEXT"],
  ["sessions", "resume_state", "TEXT"],
  ["sessions", "resume_until", "INTEGER"],
  ["sessions", "playback_seconds", "REAL NOT NULL DEFAULT 0"],
  ["sessions", "listened_seconds", "REAL NOT NULL DEFAULT 0"],
  ["sessions", "lyrics_enabled", "INTEGER NOT NULL DEFAULT 1"],
  ["sessions", "display_mode", "TEXT NOT NULL DEFAULT 'default'"],
  ["sessions", "anchor_enabled", "INTEGER NOT NULL DEFAULT 0"],
  ["sessions", "end_text", "TEXT"],
  ["sessions", "end_blocks", "TEXT"],
  ["sessions", "source_channel_id", "TEXT"],
  ["sessions", "huddle_thread_ts", "TEXT"],
  ["sessions", "companion_channel_id", "TEXT"],
  ["sessions", "message_cleanup_at", "INTEGER"],
  ["tracks", "automatic", "INTEGER NOT NULL DEFAULT 0"],
  ["tracks", "queue_position", "INTEGER"],
  ["tracks", "intro_seconds", "REAL"],
  ["tracks", "outro_seconds", "REAL"],
  ["tracks", "fade_in_seconds", "REAL"],
  ["tracks", "fade_out_seconds", "REAL"],
  ["user_scrobbling", "mode", "TEXT NOT NULL DEFAULT 'always'"],
  ["user_scrobbling", "huddle_mix_opt_in", "INTEGER NOT NULL DEFAULT 1"],
  ["user_scrobbling", "huddle_mix_added", "INTEGER NOT NULL DEFAULT 1"],
  ["user_scrobbling", "huddle_mix_lastfm", "INTEGER NOT NULL DEFAULT 1"],
  ["user_scrobbling", "huddle_mix_listenbrainz", "INTEGER NOT NULL DEFAULT 1"],
  ["user_scrobbling", "scrobble_own_tracks", "INTEGER NOT NULL DEFAULT 0"],
  ["user_scrobbling", "companion_channels", "INTEGER NOT NULL DEFAULT 1"],
  ["scrobbles", "confirmed", "INTEGER NOT NULL DEFAULT 0"],
  ["sessions", "media_mode", "TEXT NOT NULL DEFAULT 'music'"],
  ["sessions", "single_video", "INTEGER NOT NULL DEFAULT 0"],
  ["sessions", "captions", "INTEGER NOT NULL DEFAULT 0"],
  ["sessions", "watched_seconds", "REAL NOT NULL DEFAULT 0"],
  ["tracks", "kind", "TEXT"],
  ["tracks", "media_form", "TEXT"],
  // Watched as a video in video mode: kept out of the music stats and taste.
  ["tracks", "is_video", "INTEGER NOT NULL DEFAULT 0"],
  ["tracks", "live", "INTEGER NOT NULL DEFAULT 0"],
  // What a video's sound is turned by to reach the loudness target.
  ["tracks", "gain_db", "REAL"],
  ["sessions", "progress_bar", "INTEGER NOT NULL DEFAULT 1"],
  ["sessions", "video_autoplay", "INTEGER NOT NULL DEFAULT 0"],
  ["tracks", "related_video", "INTEGER NOT NULL DEFAULT 0"],
  ["sessions", "communism", "INTEGER NOT NULL DEFAULT 0"],
  // How many times the track has started playing, counting its loops: each
  // play is its own scrobble.
  ["tracks", "plays", "INTEGER NOT NULL DEFAULT 0"],
  // A failed track that will fail every time, as a song that's gone does,
  // rather than once, as during a YouTube outage.
  ["tracks", "lasting_failure", "INTEGER NOT NULL DEFAULT 0"],
  ["scrobbles", "play", "INTEGER NOT NULL DEFAULT 0"],
  // An autoplay pick taken out of the queue before it played, rather than
  // skipped while playing. Older rows don't say, and read as skips.
  ["room_skips", "removed", "INTEGER NOT NULL DEFAULT 0"],
] as const;

// Every song one user (?1) skipped, once each, newest skip first: autoplay
// skips the mix remembers, and the skips each room remembers.
const skippedSongs = `
  SELECT title, artist, MAX(at) AS at FROM (
    SELECT title, artist, skipped_at AS at FROM autoplay_skips WHERE user_id = ?1
    UNION ALL
    SELECT title, artist, skipped_at AS at FROM room_skips WHERE user_id = ?1
  ) GROUP BY title, artist`;

// The SET clause and bindings for whichever of `fields` are present.
function assignments(
  columns: Record<string, string>,
  fields: Record<string, unknown>,
) {
  const set = Object.entries(fields).filter(
    ([field, value]) => field in columns && value !== undefined,
  );
  return {
    sql: set.map(([field]) => `${columns[field]} = ?`).join(", "),
    values: set.map(([, value]) =>
      typeof value === "boolean" ? Number(value) : value,
    ) as SQLQueryBindings[],
  };
}

// Optional columns become absent keys rather than undefined ones, so a saved
// record round-trips through JSON and `toHaveProperty` the same way.
function compact<T extends object>(value: T): T {
  return Object.fromEntries(
    Object.entries(value).filter(([, item]) => item !== undefined),
  ) as T;
}

// The listener's saved choice for each huddle mix source, connected or not.
// The opt-in column predates the per-source ones, so an older opt-out still
// turns every source off.
function savedHuddleMixSources(row: Row) {
  return Object.fromEntries(
    huddleMixSources.map((source) => [
      source,
      row.huddle_mix_opt_in !== 0 && row[`huddle_mix_${source}`] !== 0,
    ]),
  ) as Record<HuddleMixSource, boolean>;
}

function slots(values: readonly unknown[]) {
  return values.map(() => "?").join(", ");
}

function text(value: unknown) {
  return value ? String(value) : undefined;
}

function numeric(value: unknown) {
  return value === null ? undefined : Number(value);
}

function linkedServer(row: Row): LinkedServer {
  return compact({
    userId: String(row.user_id),
    serverId: String(row.server_id),
    baseUrl: String(row.base_url),
    name: String(row.name),
    accessToken: String(row.access_token),
    jellyfinUserId: String(row.jellyfin_user_id),
    jellyfinUserName: text(row.jellyfin_user_name),
    deviceId: String(row.device_id),
    linkedAt: Number(row.linked_at),
    revoked: row.revoked ? true : undefined,
  });
}

// A Navidrome share's cover address carries the token that streams it, and
// was once kept as artwork, which the player shows to everyone. Tracks lost
// theirs in a migration; a saved session's are dropped as it is read.
function publicArtwork(sourceId: string, artwork: string | undefined) {
  return sourceId.startsWith("navidrome:") ? undefined : artwork;
}

function savedTrack(track: Row) {
  return compact({
    id: String(track.id),
    requesterId: String(track.requester_id),
    sourceInput: String(track.source_input),
    canonicalUrl: String(track.canonical_url),
    sourceId: String(track.source_id),
    title: String(track.title),
    artist: String(track.artist),
    album: text(track.album),
    duration: numeric(track.duration),
    artwork: text(track.artwork),
    kind: modeOf(trackKinds, track.kind),
    live: track.live ? true : undefined,
    automatic: track.automatic ? true : undefined,
    relatedVideo: track.related_video ? true : undefined,
    status: String(track.status),
    filePath: text(track.file_path),
    form: modeOf(mediaForms, track.media_form),
    introSeconds: numeric(track.intro_seconds),
    outroSeconds: numeric(track.outro_seconds),
    fadeInSeconds: numeric(track.fade_in_seconds),
    fadeOutSeconds: numeric(track.fade_out_seconds),
    gainDb: numeric(track.gain_db),
    plays: numeric(track.plays) || undefined,
    queuePosition: numeric(track.queue_position),
  } satisfies SavedTrack);
}

// A saved song. Who asked for it is left out: loading credits whoever loads.
export type SessionSaveTrack = TrackMetadata;

// Whoever a saved queue belongs to: a channel, for anyone in its huddles, or
// one user's account.
export type SessionSaveOwner = { type: "channel" | "user"; id: string };

// The settings a saved session brings back. Permissions are left out: they
// belong to whoever runs the session that loads it.
export type SessionSaveSettings = {
  volume?: number;
  autoplayMode?: AutoplayMode;
  loopMode?: LoopMode;
  transitionMode?: TransitionMode;
  duckingMode?: DuckingMode;
  displayMode?: DisplayMode;
  anchorEnabled?: boolean;
};

export type SessionSave = {
  id: string;
  owner: SessionSaveOwner;
  name: string;
  savedBy: string;
  savedAt: number;
  tracks: SessionSaveTrack[];
  settings: SessionSaveSettings;
};

function parseJson(text: string): unknown {
  try {
    return JSON.parse(text);
  } catch {
    return undefined;
  }
}

// Keeps only the settings that still name a valid value, so a save from an
// older version loads what it can.
function parseSessionSaveSettings(value: unknown): SessionSaveSettings {
  const raw = (value && typeof value === "object" ? value : {}) as Record<
    string,
    unknown
  >;
  const volume =
    typeof raw.volume === "number" &&
    Number.isFinite(raw.volume) &&
    raw.volume >= 0 &&
    raw.volume <= 1
      ? raw.volume
      : undefined;
  const settings: SessionSaveSettings = {
    volume,
    autoplayMode: modeOf(autoplayModes, raw.autoplayMode),
    loopMode: modeOf(loopModes, raw.loopMode),
    transitionMode: modeOf(transitionModes, raw.transitionMode),
    duckingMode: modeOf(duckingModes, raw.duckingMode),
    displayMode: modeOf(displayModes, raw.displayMode),
    anchorEnabled:
      typeof raw.anchorEnabled === "boolean" ? raw.anchorEnabled : undefined,
  };
  return Object.fromEntries(
    Object.entries(settings).filter(([, entry]) => entry !== undefined),
  ) as SessionSaveSettings;
}

// How many sessions one channel or account keeps; saving past it drops the
// oldest.
export const sessionSaveLimit = 25;
export const sessionSaveNameLength = 50;

// A saved song as stored, or nothing when it lacks what playing it needs.
// Optional details of the wrong type are dropped rather than the song.
function sessionSaveTrack(value: unknown): SessionSaveTrack | undefined {
  if (!value || typeof value !== "object") return;
  const track = value as Record<string, unknown>;
  const text = (key: string) =>
    typeof track[key] === "string" ? track[key] : undefined;
  const [sourceInput, canonicalUrl, sourceId, title, artist] = [
    "sourceInput",
    "canonicalUrl",
    "sourceId",
    "title",
    "artist",
  ].map(text);
  if (
    sourceInput === undefined ||
    canonicalUrl === undefined ||
    sourceId === undefined ||
    title === undefined ||
    artist === undefined
  )
    return;
  const album = text("album");
  const artwork = publicArtwork(sourceId, text("artwork"));
  const duration =
    typeof track.duration === "number" &&
    Number.isFinite(track.duration) &&
    track.duration >= 0
      ? track.duration
      : undefined;
  return {
    sourceInput,
    canonicalUrl,
    sourceId,
    title,
    artist,
    ...(album === undefined ? {} : { album }),
    ...(duration === undefined ? {} : { duration }),
    ...(artwork === undefined ? {} : { artwork }),
    ...(track.kind === "song" || track.kind === "video"
      ? { kind: track.kind }
      : {}),
    // A saved live stream plays live again, rather than being downloaded.
    ...(track.live === true ? { live: true } : {}),
  };
}

export class Store {
  db: Database;

  constructor(path = "data/huddlefm.sqlite") {
    if (path !== ":memory:") mkdirSync(dirname(path), { recursive: true });
    this.db = new Database(path, { create: true });
    this.db.run("PRAGMA journal_mode = WAL");
    // WAL stays consistent through a crash without a sync on every commit;
    // only the last moments of writes can be lost, as on a power cut.
    this.db.run("PRAGMA synchronous = NORMAL");
    this.db.run("PRAGMA foreign_keys = ON");
    this.db.run(`
      CREATE TABLE IF NOT EXISTS sessions (
        id TEXT PRIMARY KEY,
        huddle_id TEXT NOT NULL,
        call_id TEXT NOT NULL,
        channel_id TEXT NOT NULL,
        thread_ts TEXT NOT NULL,
        ui_ts TEXT,
        revision INTEGER NOT NULL DEFAULT 0,
        creator_id TEXT NOT NULL,
        host_id TEXT,
        status TEXT NOT NULL,
        volume REAL NOT NULL DEFAULT 0.6,
        autoplay TEXT NOT NULL DEFAULT 'off',
        loop_mode TEXT NOT NULL DEFAULT 'off',
        transition_mode TEXT NOT NULL DEFAULT 'none',
        ducking_mode TEXT,
        resume_state TEXT,
        resume_until INTEGER,
        playback_seconds REAL NOT NULL DEFAULT 0,
        listened_seconds REAL NOT NULL DEFAULT 0,
        lyrics_enabled INTEGER NOT NULL DEFAULT 1,
        display_mode TEXT NOT NULL DEFAULT 'default',
        anchor_enabled INTEGER NOT NULL DEFAULT 0,
        idle_deadline INTEGER,
        created_at INTEGER NOT NULL,
        updated_at INTEGER NOT NULL
      );
      CREATE TABLE IF NOT EXISTS tracks (
        id TEXT PRIMARY KEY,
        session_id TEXT NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
        requester_id TEXT NOT NULL,
        source_input TEXT NOT NULL,
        canonical_url TEXT NOT NULL,
        source_id TEXT NOT NULL,
        title TEXT NOT NULL,
        artist TEXT NOT NULL,
        album TEXT,
        duration INTEGER,
        artwork TEXT,
        automatic INTEGER NOT NULL DEFAULT 0,
        status TEXT NOT NULL,
        file_path TEXT,
        intro_seconds REAL,
        outro_seconds REAL,
        fade_in_seconds REAL,
        fade_out_seconds REAL,
        queue_position INTEGER,
        created_at INTEGER NOT NULL
      );
      CREATE TABLE IF NOT EXISTS permissions (
        session_id TEXT NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
        capability TEXT NOT NULL,
        allowed INTEGER NOT NULL,
        PRIMARY KEY (session_id, capability)
      );
      CREATE TABLE IF NOT EXISTS user_scrobbling (
        user_id TEXT PRIMARY KEY,
        lastfm_username TEXT,
        lastfm_session_key TEXT,
        lastfm_enabled INTEGER NOT NULL DEFAULT 0,
        lastfm_pending_token TEXT,
        lastfm_pending_at INTEGER,
        listenbrainz_username TEXT,
        listenbrainz_token TEXT,
        listenbrainz_enabled INTEGER NOT NULL DEFAULT 0,
        huddle_mix_opt_in INTEGER NOT NULL DEFAULT 1,
        huddle_mix_added INTEGER NOT NULL DEFAULT 1,
        huddle_mix_lastfm INTEGER NOT NULL DEFAULT 1,
        huddle_mix_listenbrainz INTEGER NOT NULL DEFAULT 1,
        mode TEXT NOT NULL DEFAULT 'always',
        scrobble_own_tracks INTEGER NOT NULL DEFAULT 0,
        companion_channels INTEGER NOT NULL DEFAULT 1,
        updated_at INTEGER NOT NULL
      );
      CREATE TABLE IF NOT EXISTS session_scrobbling (
        session_id TEXT NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
        user_id TEXT NOT NULL,
        enabled INTEGER NOT NULL,
        PRIMARY KEY (session_id, user_id)
      );
      CREATE TABLE IF NOT EXISTS scrobbles (
        id TEXT PRIMARY KEY,
        session_id TEXT NOT NULL,
        track_id TEXT NOT NULL,
        user_id TEXT NOT NULL,
        service TEXT NOT NULL,
        listened_at INTEGER NOT NULL,
        track TEXT NOT NULL,
        status TEXT NOT NULL DEFAULT 'pending',
        attempts INTEGER NOT NULL DEFAULT 0,
        next_attempt_at INTEGER NOT NULL,
        created_at INTEGER NOT NULL,
        confirmed INTEGER NOT NULL DEFAULT 0,
        play INTEGER NOT NULL DEFAULT 0,
        UNIQUE (session_id, track_id, user_id, service, play)
      );
      CREATE TABLE IF NOT EXISTS usage_counters (
        event TEXT PRIMARY KEY,
        count INTEGER NOT NULL DEFAULT 0
      );
      CREATE TABLE IF NOT EXISTS data_migrations (
        name TEXT PRIMARY KEY,
        completed_at INTEGER NOT NULL
      );
      CREATE TABLE IF NOT EXISTS companion_channels (
        source_channel_id TEXT PRIMARY KEY,
        channel_id TEXT NOT NULL UNIQUE,
        created_at INTEGER NOT NULL,
        updated_at INTEGER NOT NULL
      );
      CREATE TABLE IF NOT EXISTS companion_removals (
        channel_id TEXT NOT NULL,
        user_id TEXT NOT NULL,
        due_at INTEGER NOT NULL,
        next_attempt_at INTEGER NOT NULL,
        attempts INTEGER NOT NULL DEFAULT 0,
        PRIMARY KEY (channel_id, user_id)
      );
      CREATE TABLE IF NOT EXISTS session_messages (
        session_id TEXT NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
        channel_id TEXT NOT NULL,
        message_ts TEXT NOT NULL,
        delete_at INTEGER,
        next_attempt_at INTEGER,
        attempts INTEGER NOT NULL DEFAULT 0,
        PRIMARY KEY (channel_id, message_ts)
      );
      CREATE TABLE IF NOT EXISTS session_participants (
        session_id TEXT NOT NULL REFERENCES sessions(id) ON DELETE CASCADE,
        user_id TEXT NOT NULL,
        PRIMARY KEY (session_id, user_id)
      );
      -- One row per listener who actually heard a song, so the huddle mix
      -- remembers across huddles rather than only within one. Deliberately
      -- not tied to sessions(id) by a foreign key: the memory has to outlive
      -- any future session cleanup.
      CREATE TABLE IF NOT EXISTS track_plays (
        id TEXT PRIMARY KEY,
        session_id TEXT NOT NULL,
        user_id TEXT NOT NULL,
        title TEXT NOT NULL,
        artist TEXT NOT NULL,
        played_at INTEGER NOT NULL
      );
      -- Skips of autoplay picks, attributed to the listener who skipped and,
      -- at a fraction of the weight, to everyone else who was in the room.
      CREATE TABLE IF NOT EXISTS autoplay_skips (
        id TEXT PRIMARY KEY,
        session_id TEXT NOT NULL,
        user_id TEXT NOT NULL,
        title TEXT NOT NULL,
        artist TEXT NOT NULL,
        weight REAL NOT NULL,
        skipped_at INTEGER NOT NULL
      );
      -- What each room skipped, whoever was listening: one row per skip,
      -- or per autoplay pick removed from the queue. Autoplay weighs these
      -- against how many people added the song (see autoplay-blocks.ts), so
      -- rows are events, never verdicts, and are never pruned.
      CREATE TABLE IF NOT EXISTS room_skips (
        id TEXT PRIMARY KEY,
        room_id TEXT NOT NULL,
        session_id TEXT,
        user_id TEXT,
        source_id TEXT,
        title TEXT NOT NULL,
        artist TEXT NOT NULL,
        skipped_at INTEGER NOT NULL
      );
      -- An explicit "more of this" from one listener. The button is one way
      -- and shows nothing back, so it gets pressed again without meaning any
      -- more than the first time: one row per listener per song, and a repeat
      -- press only moves the date forward.
      CREATE TABLE IF NOT EXISTS track_likes (
        user_id TEXT NOT NULL,
        title TEXT NOT NULL,
        artist TEXT NOT NULL,
        liked_at INTEGER NOT NULL,
        PRIMARY KEY (user_id, title COLLATE NOCASE, artist COLLATE NOCASE)
      );
      -- The session settings a channel manager saved for a channel, which
      -- every new session there starts with. Stored as JSON, so a setting
      -- added later is simply absent from older rows.
      CREATE TABLE IF NOT EXISTS channel_defaults (
        channel_id TEXT PRIMARY KEY,
        settings TEXT NOT NULL,
        updated_by TEXT NOT NULL,
        updated_at INTEGER NOT NULL
      );
      -- Channels whose new huddles the bot joins by itself, as a channel
      -- manager chose in Settings.
      CREATE TABLE IF NOT EXISTS channel_auto_join (
        channel_id TEXT PRIMARY KEY,
        enabled_by TEXT NOT NULL,
        enabled_at INTEGER NOT NULL
      );
      -- Channels where HuddleFM is turned off: it starts no session in them,
      -- as a channel manager or workspace admin chose.
      CREATE TABLE IF NOT EXISTS channel_blocks (
        channel_id TEXT PRIMARY KEY,
        blocked_by TEXT NOT NULL,
        blocked_at INTEGER NOT NULL
      );
      -- Huddles HuddleFM is kept out of until they end, as whoever ended
      -- their session chose: keyed by the huddle's call, which a new huddle
      -- in the same channel does not share.
      CREATE TABLE IF NOT EXISTS huddle_blocks (
        call_id TEXT PRIMARY KEY,
        channel_id TEXT NOT NULL,
        blocked_by TEXT NOT NULL,
        blocked_at INTEGER NOT NULL
      );
      -- Sessions kept when they ended, their queue and settings but never
      -- their permissions, for a later session to pick back up: saved to the
      -- huddle's channel, where anyone there can load them, or to the account
      -- of whoever saved them. Saving under a name the owner already uses
      -- replaces that save.
      CREATE TABLE IF NOT EXISTS session_saves (
        id TEXT PRIMARY KEY,
        owner_type TEXT NOT NULL,
        owner_id TEXT NOT NULL,
        name TEXT NOT NULL,
        saved_by TEXT NOT NULL,
        tracks TEXT NOT NULL,
        settings TEXT NOT NULL,
        saved_at INTEGER NOT NULL
      );
      CREATE UNIQUE INDEX IF NOT EXISTS session_saves_owner_name
        ON session_saves(owner_type, owner_id, name COLLATE NOCASE);
      -- Jellyfin servers each user linked with Quick Connect, matched by the
      -- server's own ID so one reached at two addresses is linked once. The
      -- token is HuddleFM's own sign-in, which the user can revoke.
      CREATE TABLE IF NOT EXISTS jellyfin_servers (
        user_id TEXT NOT NULL,
        server_id TEXT NOT NULL,
        base_url TEXT NOT NULL,
        name TEXT NOT NULL,
        access_token TEXT NOT NULL,
        jellyfin_user_id TEXT NOT NULL,
        jellyfin_user_name TEXT,
        device_id TEXT NOT NULL,
        linked_at INTEGER NOT NULL,
        revoked INTEGER NOT NULL DEFAULT 0,
        PRIMARY KEY (user_id, server_id)
      );
      -- Videos' measured loudness, by source, kept after their files are
      -- evicted so each is levelled from its first second when it is back.
      CREATE TABLE IF NOT EXISTS media_loudness (
        source TEXT PRIMARY KEY,
        lufs REAL NOT NULL,
        measured_at INTEGER NOT NULL
      );
      -- The one-off notices each user has been shown, such as what changed
      -- since they last hosted.
      CREATE TABLE IF NOT EXISTS user_notices (
        user_id TEXT NOT NULL,
        notice TEXT NOT NULL,
        shown_at INTEGER NOT NULL,
        PRIMARY KEY (user_id, notice)
      );
      -- Random public slugs for hosted HuddleFM Wrapped pages, one per user per year.
      CREATE TABLE IF NOT EXISTS wrapped_pages (
        user_id TEXT NOT NULL,
        year INTEGER NOT NULL,
        slug TEXT NOT NULL UNIQUE,
        generated_at INTEGER NOT NULL,
        PRIMARY KEY (user_id, year)
      );
      -- Opaque R2 object keys queued for deletion after a user deletes their
      -- data or an upload is aborted, kept until R2 deletion succeeds.
      CREATE TABLE IF NOT EXISTS wrapped_deletions (
        object_key TEXT PRIMARY KEY,
        created_at INTEGER NOT NULL
      );
      -- The Slack app HuddleFM made for itself, with its tokens: one row.
      CREATE TABLE IF NOT EXISTS slack_app (
        id INTEGER PRIMARY KEY CHECK (id = 1),
        data TEXT NOT NULL
      );
      CREATE INDEX IF NOT EXISTS sessions_status_resume
        ON sessions(status, resume_until);
      CREATE INDEX IF NOT EXISTS tracks_session_status
        ON tracks(session_id, status);
      CREATE INDEX IF NOT EXISTS tracks_status_source
        ON tracks(status, source_id);
      CREATE INDEX IF NOT EXISTS scrobbles_pending
        ON scrobbles(status, next_attempt_at, listened_at, created_at);
      CREATE INDEX IF NOT EXISTS companion_removals_due
        ON companion_removals(next_attempt_at);
      CREATE INDEX IF NOT EXISTS session_messages_due
        ON session_messages(next_attempt_at);
      CREATE INDEX IF NOT EXISTS track_plays_user_recent
        ON track_plays(user_id, played_at DESC);
      CREATE INDEX IF NOT EXISTS track_plays_session
        ON track_plays(session_id, played_at DESC);
      CREATE INDEX IF NOT EXISTS autoplay_skips_user_recent
        ON autoplay_skips(user_id, skipped_at DESC);
      CREATE INDEX IF NOT EXISTS room_skips_room
        ON room_skips(room_id);
      CREATE INDEX IF NOT EXISTS room_skips_user
        ON room_skips(user_id);
      CREATE INDEX IF NOT EXISTS track_likes_user_recent
        ON track_likes(user_id, liked_at DESC);
    `);
    // Columns added since the tables were first created, in the order they
    // were added so older databases end up with the same layout.
    const hadDisplayMode = this.hasColumn("sessions", "display_mode");
    for (const [table, column, definition] of addedColumns)
      this.ensureColumn(table, column, definition);
    this.migrateAutoplayModes();
    this.migrateScrobblesPerPlay();
    this.migrateScrobbleTracks();
    this.migrateNavidromeArtwork();
    this.migrateRoomSkips();
    // Bans from an unreleased build of room skips, which followed the user.
    this.db.run("DROP TABLE IF EXISTS autoplay_bans");
    // A room's sessions, for what the room added and heard.
    this.db.run(`CREATE INDEX IF NOT EXISTS sessions_room
      ON sessions(COALESCE(source_channel_id, channel_id))`);
    if (!hadDisplayMode)
      this.db.run(
        "UPDATE sessions SET display_mode = CASE lyrics_enabled WHEN 1 THEN 'lyrics' ELSE 'off' END",
      );
    this.db.run(`CREATE INDEX IF NOT EXISTS tracks_requester_recent
      ON tracks(requester_id, automatic, created_at DESC)`);
    this.db.run(`CREATE INDEX IF NOT EXISTS tracks_played_title_artist
      ON tracks(title COLLATE NOCASE, artist COLLATE NOCASE, created_at DESC)
      WHERE status = 'played'`);
  }

  createSession(session: {
    singleVideo?: boolean;
    id: string;
    huddleId: string;
    callId: string;
    channelId: string;
    threadTs: string;
    sourceChannelId?: string;
    huddleThreadTs?: string;
    companionChannelId?: string;
    creatorId: string;
    hostId?: string;
    volume: number;
    duckingMode?: DuckingMode;
  }) {
    const now = Date.now();
    const transaction = this.db.transaction(() => {
      this.db
        .query(
          `INSERT INTO sessions
          (id, huddle_id, call_id, channel_id, thread_ts, source_channel_id,
          huddle_thread_ts, companion_channel_id, creator_id, host_id, status,
          volume, ducking_mode, anchor_enabled, single_video, created_at, updated_at)
          VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'ready', ?, ?, 0, ?, ?, ?)`,
        )
        .run(
          session.id,
          session.huddleId,
          session.callId,
          session.channelId,
          session.threadTs,
          session.sourceChannelId ?? session.channelId,
          session.huddleThreadTs ?? session.threadTs,
          session.companionChannelId ?? null,
          session.creatorId,
          session.hostId ?? null,
          session.volume,
          session.duckingMode ?? null,
          Number(!!session.singleVideo),
          now,
          now,
        );
      const insert = this.db.query(
        "INSERT INTO permissions (session_id, capability, allowed) VALUES (?, ?, ?)",
      );
      for (const capability of capabilities)
        insert.run(
          session.id,
          capability,
          permissionPresets.default.includes(capability) ? 1 : 0,
        );
    });
    transaction();
  }

  setUi(sessionId: string, timestamp: string, revision: number) {
    this.db
      .query(
        "UPDATE sessions SET ui_ts = ?, revision = ?, updated_at = ? WHERE id = ?",
      )
      .run(timestamp, revision, Date.now(), sessionId);
  }

  setUiLocation(
    sessionId: string,
    channelId: string,
    threadTs: string,
    companionChannelId?: string,
  ) {
    this.db
      .query(
        `UPDATE sessions SET channel_id = ?, thread_ts = ?, companion_channel_id = ?,
        updated_at = ? WHERE id = ?`,
      )
      .run(
        channelId,
        threadTs,
        companionChannelId ?? null,
        Date.now(),
        sessionId,
      );
  }

  setSessionParticipants(sessionId: string, userIds: string[]) {
    this.db.transaction(() => {
      this.db
        .query("DELETE FROM session_participants WHERE session_id = ?")
        .run(sessionId);
      const insert = this.db.query(
        "INSERT INTO session_participants (session_id, user_id) VALUES (?, ?)",
      );
      for (const userId of new Set(userIds)) insert.run(sessionId, userId);
    })();
  }

  addSessionParticipant(sessionId: string, userId: string) {
    this.db
      .query(
        "INSERT OR IGNORE INTO session_participants (session_id, user_id) VALUES (?, ?)",
      )
      .run(sessionId, userId);
  }

  removeSessionParticipant(sessionId: string, userId: string) {
    this.db
      .query(
        "DELETE FROM session_participants WHERE session_id = ? AND user_id = ?",
      )
      .run(sessionId, userId);
  }

  sessionParticipants(sessionId: string) {
    return (
      this.db
        .query(
          "SELECT user_id AS userId FROM session_participants WHERE session_id = ?",
        )
        .all(sessionId) as { userId: string }[]
    ).map(({ userId }) => userId);
  }

  sessionCompanionChannel(sessionId: string) {
    return this.scalar<string | null>(
      "SELECT companion_channel_id FROM sessions WHERE id = ?",
      sessionId,
    );
  }

  setSession(
    sessionId: string,
    fields: {
      status?: string;
      hostId?: string | null;
      volume?: number;
      autoplay?: AutoplayMode;
      videoAutoplay?: boolean;
      loopMode?: LoopMode;
      transitionMode?: TransitionMode;
      duckingMode?: DuckingMode;
      playbackSeconds?: number;
      listenedSeconds?: number;
      displayMode?: DisplayMode;
      anchorEnabled?: boolean;
      mediaMode?: MediaMode;
      singleVideo?: boolean;
      captions?: boolean;
      progressBar?: boolean;
      communism?: boolean;
      watchedSeconds?: number;
    },
  ) {
    const { sql, values } = assignments(sessionColumns, fields);
    if (!sql) return;
    this.db
      .query(`UPDATE sessions SET ${sql}, updated_at = ? WHERE id = ?`)
      .run(...values, Date.now(), sessionId);
  }

  suspendSession(
    sessionId: string,
    state: SessionSnapshot,
    resumeUntil: number,
  ) {
    this.saveSnapshot(sessionId, "suspended", state, resumeUntil);
  }

  endSession(
    sessionId: string,
    state: SessionSnapshot & { listenedSeconds: number },
    resumeUntil: number | null,
  ) {
    this.saveSnapshot(sessionId, "ended", state, resumeUntil);
  }

  private saveSnapshot(
    sessionId: string,
    status: string,
    state: SessionSnapshot & { listenedSeconds?: number },
    resumeUntil: number | null,
  ) {
    this.db.transaction(() => {
      this.db
        .query(
          `UPDATE sessions SET
        status = ?, resume_state = ?, resume_until = ?, playback_seconds = ?,
        listened_seconds = COALESCE(?, listened_seconds), display_mode = ?,
        anchor_enabled = ?, updated_at = ? WHERE id = ?`,
        )
        .run(
          status,
          state.state,
          resumeUntil,
          state.playbackSeconds,
          state.listenedSeconds ?? null,
          state.displayMode,
          state.anchorEnabled ? 1 : 0,
          Date.now(),
          sessionId,
        );
      this.writeQueueOrder(sessionId, state.queue);
    })();
  }

  /**
   * Rewrites the queue order of a live session, so a reorder survives a crash
   * that never reached suspendSession.
   */
  setQueueOrder(sessionId: string, queue: string[]) {
    this.db.transaction(() => this.writeQueueOrder(sessionId, queue))();
  }

  private writeQueueOrder(sessionId: string, queue: string[]) {
    this.db
      .query("UPDATE tracks SET queue_position = NULL WHERE session_id = ?")
      .run(sessionId);
    const position = this.db.query(
      "UPDATE tracks SET queue_position = ? WHERE id = ? AND session_id = ?",
    );
    queue.forEach((id, index) => position.run(index, id, sessionId));
  }

  setEndMessage(
    sessionId: string,
    timestamp: string,
    text: string,
    blocks: unknown[],
  ) {
    this.db
      .query(
        `UPDATE sessions SET ui_ts = ?, end_text = ?, end_blocks = ?, updated_at = ?
        WHERE id = ?`,
      )
      .run(timestamp, text, JSON.stringify(blocks), Date.now(), sessionId);
  }

  /** Saves a session for its owner, replacing one they saved under that name. */
  addSessionSave(
    owner: SessionSaveOwner,
    name: string,
    userId: string,
    tracks: SessionSaveTrack[],
    settings: SessionSaveSettings,
  ) {
    const id = crypto.randomUUID();
    this.db.transaction(() => {
      this.db
        .query(
          `DELETE FROM session_saves
          WHERE owner_type = ? AND owner_id = ? AND name = ? COLLATE NOCASE`,
        )
        .run(owner.type, owner.id, name);
      this.db
        .query(
          `INSERT INTO session_saves
          (id, owner_type, owner_id, name, saved_by, tracks, settings, saved_at)
          VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
        )
        .run(
          id,
          owner.type,
          owner.id,
          name,
          userId,
          JSON.stringify(tracks),
          JSON.stringify(settings),
          Date.now(),
        );
      // Keeps each owner's list short enough to pick from.
      this.db
        .query(
          `DELETE FROM session_saves WHERE owner_type = ? AND owner_id = ?
          AND id NOT IN (SELECT id FROM session_saves
            WHERE owner_type = ? AND owner_id = ?
            ORDER BY saved_at DESC LIMIT ?)`,
        )
        .run(owner.type, owner.id, owner.type, owner.id, sessionSaveLimit);
    })();
    return id;
  }

  /** The sessions saved to any of `owners`, newest first. */
  sessionSaves(owners: SessionSaveOwner[]): SessionSave[] {
    if (!owners.length) return [];
    const rows = this.db
      .query(
        `SELECT id, owner_type, owner_id, name, saved_by, tracks, settings,
        saved_at FROM session_saves WHERE ${owners
          .map(() => "(owner_type = ? AND owner_id = ?)")
          .join(" OR ")}
        ORDER BY saved_at DESC`,
      )
      .all(...owners.flatMap((owner) => [owner.type, owner.id])) as {
      id: string;
      owner_type: string;
      owner_id: string;
      name: string;
      saved_by: string;
      tracks: string;
      settings: string;
      saved_at: number;
    }[];
    return rows.flatMap((row) => {
      if (row.owner_type !== "channel" && row.owner_type !== "user") return [];
      const parsed = parseJson(row.tracks);
      const tracks = Array.isArray(parsed)
        ? parsed.flatMap((value) => sessionSaveTrack(value) ?? [])
        : [];
      return [
        {
          id: row.id,
          owner: { type: row.owner_type, id: row.owner_id },
          name: row.name,
          savedBy: row.saved_by,
          savedAt: row.saved_at,
          tracks,
          settings: parseSessionSaveSettings(parseJson(row.settings)),
        },
      ];
    });
  }

  deleteSessionSave(id: string) {
    this.db.query("DELETE FROM session_saves WHERE id = ?").run(id);
  }

  activateSession(sessionId: string, status: string) {
    this.db.transaction(() => {
      this.db
        .query(
          `UPDATE sessions SET
        status = ?, resume_state = NULL, resume_until = NULL, end_text = NULL,
        end_blocks = NULL, message_cleanup_at = NULL, updated_at = ? WHERE id = ?`,
        )
        .run(status, Date.now(), sessionId);
      // Restored sessions reuse the end-recap message as the live player.
      // Cancel any companion-channel deletions scheduled while the session was ended.
      this.db
        .query(
          `UPDATE session_messages
          SET delete_at = NULL, next_attempt_at = NULL, attempts = 0
          WHERE session_id = ?`,
        )
        .run(sessionId);
    })();
  }

  /**
   * `topChannelLimit` asks for more channels than the canvas lists, as it
   * drops those that are not public.
   */
  canvasStats(topChannelLimit = 5) {
    const sessions = this.db
      .query(
        `SELECT COUNT(*) AS count, COALESCE(SUM(listened_seconds), 0) AS listened,
        COALESCE(SUM(watched_seconds), 0) AS watched,
        COALESCE(MAX(listened_seconds + watched_seconds), 0) AS longest,
        COALESCE(SUM(CASE WHEN status != 'ended' THEN 1 ELSE 0 END), 0) AS active
        FROM sessions`,
      )
      .get() as {
      count: number;
      listened: number;
      watched: number;
      longest: number;
      active: number;
    };
    // Songs, including those played as their music videos; videos watched
    // for their own sake are counted apart.
    const tracks = this.db
      .query(
        `SELECT COUNT(*) AS count, COUNT(DISTINCT source_id) AS uniqueTracks,
        COUNT(DISTINCT artist) AS artists,
        COALESCE(SUM(CASE WHEN automatic = 1 THEN 1 ELSE 0 END), 0) AS autoplay
        FROM tracks WHERE status = 'played' AND is_video = 0`,
      )
      .get() as {
      count: number;
      uniqueTracks: number;
      artists: number;
      autoplay: number;
    };
    const videos = this.db
      .query(
        `SELECT COUNT(*) AS count FROM tracks
        WHERE status = 'played' AND is_video = 1`,
      )
      .get() as { count: number };
    const topArtists = this.db
      .query(
        `SELECT artist, COUNT(*) AS count FROM tracks
        WHERE status = 'played' AND is_video = 0
        GROUP BY artist COLLATE NOCASE ORDER BY count DESC, artist COLLATE NOCASE LIMIT 5`,
      )
      .all() as { artist: string; count: number }[];
    const topTracks = this.db
      .query(
        `SELECT title, artist, COUNT(*) AS count FROM tracks
        WHERE status = 'played' AND is_video = 0
        GROUP BY source_id, title, artist ORDER BY count DESC, title COLLATE NOCASE LIMIT 5`,
      )
      .all() as { title: string; artist: string; count: number }[];
    const topVideos = this.db
      .query(
        `SELECT title, artist AS channel, COUNT(*) AS count FROM tracks
        WHERE status = 'played' AND is_video = 1
        GROUP BY source_id, title, artist ORDER BY count DESC, title COLLATE NOCASE LIMIT 5`,
      )
      .all() as { title: string; channel: string; count: number }[];
    const topVideoChannels = this.db
      .query(
        `SELECT artist AS channel, COUNT(*) AS count FROM tracks
        WHERE status = 'played' AND is_video = 1
        GROUP BY artist COLLATE NOCASE ORDER BY count DESC, artist COLLATE NOCASE LIMIT 5`,
      )
      .all() as { channel: string; count: number }[];
    const topChannels = this.db
      .query(
        `SELECT COALESCE(sessions.source_channel_id, sessions.channel_id) AS channelId, COUNT(*) AS count
        FROM tracks JOIN sessions ON sessions.id = tracks.session_id
        WHERE tracks.status = 'played'
        GROUP BY COALESCE(sessions.source_channel_id, sessions.channel_id)
        ORDER BY count DESC, channelId LIMIT ?`,
      )
      .all(topChannelLimit) as { channelId: string; count: number }[];
    return {
      sessions,
      tracks,
      videos,
      topArtists,
      topTracks,
      topVideos,
      topVideoChannels,
      topChannels,
    };
  }

  incrementUsage(event: UsageKey) {
    this.db
      .query(
        `INSERT INTO usage_counters (event, count) VALUES (?, 1)
        ON CONFLICT (event) DO UPDATE SET count = count + 1`,
      )
      .run(event);
  }

  usageStats() {
    const counts = new Map(
      (
        this.db.query("SELECT event, count FROM usage_counters").all() as {
          event: UsageKey;
          count: number;
        }[]
      ).map(({ event, count }) => [event, count]),
    );
    return Object.entries(usageLabels).map(([event, label]) => ({
      label,
      count: counts.get(event as UsageKey) ?? 0,
    }));
  }

  needsUsageBackfill() {
    return !this.migrated("audit-usage-v1");
  }

  importUsage(counts: UsageCounts) {
    this.db.transaction(() => {
      if (!this.needsUsageBackfill()) return;
      const insert = this.db.query(
        `INSERT INTO usage_counters (event, count) VALUES (?, ?)
        ON CONFLICT (event) DO UPDATE SET count = count + excluded.count`,
      );
      for (const [event, count] of Object.entries(counts))
        insert.run(event, count);
      this.completeMigration("audit-usage-v1");
    })();
  }

  /**
   * Sessions waiting to be restored. A suspended one expires at its deadline;
   * an interrupted one `ttlMs` after it was last known alive. `keep` lists
   * sessions that never expire, whose media plays on.
   */
  resumableSessions(now: number, ttlMs: number, keep = new Set<string>()) {
    const rows = this.db
      .query(`SELECT * FROM sessions WHERE status != 'ended'`)
      .all() as Row[];
    return this.savedSessions(rows, now, ttlMs, true, keep);
  }

  /** One saved session, whatever its deadline. */
  savedSession(id: string) {
    const rows = this.db
      .query(`SELECT * FROM sessions WHERE id = ? AND status != 'ended'`)
      .all(id) as Row[];
    return this.savedSessions(rows, Number.NEGATIVE_INFINITY, 0, false)
      .sessions[0];
  }

  restorableSessions() {
    const rows = this.db
      .query(
        `SELECT * FROM sessions WHERE status = 'ended' AND resume_until IS NOT NULL`,
      )
      .all() as Row[];
    return this.savedSessions(rows, Number.NEGATIVE_INFINITY, 0, false)
      .sessions;
  }

  private savedSessions(
    rows: Row[],
    now: number,
    ttlMs: number,
    expire: boolean,
    keep = new Set<string>(),
  ) {
    const expiredIds: string[] = [];
    // The players those sessions left, to say they ended.
    const expiredPlayers: { id: string; channelId: string; uiTs: string }[] =
      [];
    const sessions = rows.flatMap((row) => {
      const deadline = Number(
        row.resume_until ?? Number(row.updated_at) + ttlMs,
      );
      if (
        expire &&
        (row.single_video || (deadline <= now && !keep.has(String(row.id))))
      ) {
        expiredIds.push(String(row.id));
        if (row.ui_ts)
          expiredPlayers.push({
            id: String(row.id),
            channelId: String(row.channel_id),
            uiTs: String(row.ui_ts),
          });
        return [];
      }
      const id = String(row.id);
      const tracks = (
        this.db
          .query(
            `SELECT * FROM tracks
        WHERE session_id = ? AND status IN ('playing', 'ready', 'preparing', 'played')
        ORDER BY CASE WHEN status = 'playing' THEN -1 ELSE COALESCE(queue_position, created_at) END`,
          )
          .all(id) as Row[]
      ).map(savedTrack);
      return [
        compact({
          id,
          huddleId: String(row.huddle_id),
          callId: String(row.call_id),
          channelId: String(row.channel_id),
          threadTs: String(row.thread_ts),
          sourceChannelId: String(row.source_channel_id ?? row.channel_id),
          huddleThreadTs: String(row.huddle_thread_ts ?? row.thread_ts),
          companionChannelId: text(row.companion_channel_id),
          uiTs: String(row.ui_ts ?? ""),
          revision: Number(row.revision),
          createdAt: Number(row.created_at) || undefined,
          creatorId: String(row.creator_id),
          hostId: text(row.host_id),
          state: String(row.resume_state ?? row.status),
          volume: Number(row.volume),
          autoplay: parseAutoplayMode(row.autoplay),
          videoAutoplay: Boolean(row.video_autoplay),
          loopMode: parseLoopMode(row.loop_mode),
          transitionMode:
            modeOf(transitionModes, row.transition_mode) ?? "none",
          duckingMode: modeOf(duckingModes, row.ducking_mode),
          displayMode: modeOf(displayModes, row.display_mode) ?? "default",
          anchorEnabled: Boolean(row.anchor_enabled),
          mediaMode: modeOf(mediaModes, row.media_mode) ?? "music",
          captions: Boolean(row.captions),
          progressBar: Boolean(row.progress_bar ?? 1),
          communism: Boolean(row.communism),
          playbackSeconds: Number(row.playback_seconds),
          listenedSeconds: Number(row.listened_seconds),
          watchedSeconds: Number(row.watched_seconds ?? 0),
          resumeUntil: deadline,
          interrupted: row.resume_until == null ? true : undefined,
          endText: text(row.end_text),
          endBlocks: row.end_blocks
            ? (JSON.parse(String(row.end_blocks)) as unknown[])
            : undefined,
          permissions: (
            this.db
              .query(
                "SELECT capability FROM permissions WHERE session_id = ? AND allowed = 1",
              )
              .all(id) as { capability: string }[]
          ).map((value) => value.capability),
          tracks,
        } satisfies SavedSession),
      ];
    });
    if (expiredIds.length)
      this.db.transaction(() => {
        const end = this.db.query(
          "UPDATE sessions SET status = 'ended', resume_state = NULL, resume_until = NULL, updated_at = ? WHERE id = ?",
        );
        const clear = this.db.query(
          "UPDATE tracks SET file_path = NULL, queue_position = NULL WHERE session_id = ?",
        );
        for (const id of expiredIds) {
          clear.run(id);
          end.run(now, id);
        }
      })();
    return { sessions, expiredIds, expiredPlayers };
  }

  /**
   * Marks live sessions as still running, so one a crash or power cut
   * interrupts is known to have been alive until then.
   */
  touchSessions(sessionIds: string[], now = Date.now()) {
    if (!sessionIds.length) return;
    const touch = this.db.query(
      `UPDATE sessions SET updated_at = ?
      WHERE id = ? AND status != 'ended' AND resume_until IS NULL`,
    );
    this.db.transaction(() => {
      for (const id of sessionIds) touch.run(now, id);
    })();
  }

  /**
   * Sets a saved session's deadline, or moves it later but never earlier, so
   * the window the app gave it once Slack answered survives another restart.
   */
  extendResumeDeadline(sessionId: string, resumeUntil: number) {
    this.db
      .query(
        `UPDATE sessions SET resume_until = ?
        WHERE id = ? AND status != 'ended'
        AND (resume_until IS NULL OR resume_until < ?)`,
      )
      .run(resumeUntil, sessionId, resumeUntil);
  }

  expireSession(sessionId: string) {
    this.db.transaction(() => {
      this.db
        .query(
          "UPDATE tracks SET file_path = NULL, queue_position = NULL WHERE session_id = ?",
        )
        .run(sessionId);
      this.db
        .query(
          `UPDATE sessions SET status = 'ended', resume_state = NULL, resume_until = NULL,
          end_text = NULL, end_blocks = NULL, updated_at = ? WHERE id = ?`,
        )
        .run(Date.now(), sessionId);
    })();
  }

  companionChannel(sourceChannelId: string) {
    return this.scalar<string>(
      "SELECT channel_id FROM companion_channels WHERE source_channel_id = ?",
      sourceChannelId,
    );
  }

  sourceChannelForCompanion(channelId: string) {
    return this.scalar<string>(
      "SELECT source_channel_id FROM companion_channels WHERE channel_id = ?",
      channelId,
    );
  }

  setCompanionChannel(sourceChannelId: string, channelId: string) {
    const now = Date.now();
    this.db
      .query(
        `INSERT INTO companion_channels
        (source_channel_id, channel_id, created_at, updated_at) VALUES (?, ?, ?, ?)
        ON CONFLICT (source_channel_id) DO UPDATE SET
        channel_id = excluded.channel_id, updated_at = excluded.updated_at`,
      )
      .run(sourceChannelId, channelId, now, now);
  }

  clearCompanionChannel(sourceChannelId: string) {
    this.db
      .query("DELETE FROM companion_channels WHERE source_channel_id = ?")
      .run(sourceChannelId);
  }

  scheduleCompanionRemoval(channelId: string, userId: string, dueAt: number) {
    this.db
      .query(
        `INSERT INTO companion_removals
        (channel_id, user_id, due_at, next_attempt_at) VALUES (?, ?, ?, ?)
        ON CONFLICT (channel_id, user_id) DO UPDATE SET
        due_at = excluded.due_at, next_attempt_at = excluded.next_attempt_at,
        attempts = 0`,
      )
      .run(channelId, userId, dueAt, dueAt);
  }

  cancelCompanionRemoval(channelId: string, userId: string) {
    this.db
      .query(
        "DELETE FROM companion_removals WHERE channel_id = ? AND user_id = ?",
      )
      .run(channelId, userId);
  }

  dueCompanionRemovals(now: number) {
    return this.db
      .query(
        `SELECT channel_id AS channelId, user_id AS userId, due_at AS dueAt, attempts
        FROM companion_removals WHERE next_attempt_at <= ?`,
      )
      .all(now) as {
      channelId: string;
      userId: string;
      dueAt: number;
      attempts: number;
    }[];
  }

  companionRemovalDeadline(channelId: string, userId: string) {
    return this.scalar<number>(
      "SELECT due_at FROM companion_removals WHERE channel_id = ? AND user_id = ?",
      channelId,
      userId,
    );
  }

  completeCompanionRemoval(channelId: string, userId: string, dueAt: number) {
    this.db
      .query(
        "DELETE FROM companion_removals WHERE channel_id = ? AND user_id = ? AND due_at = ?",
      )
      .run(channelId, userId, dueAt);
  }

  retryCompanionRemoval(
    channelId: string,
    userId: string,
    dueAt: number,
    attempts: number,
    nextAttemptAt: number,
  ) {
    this.db
      .query(
        `UPDATE companion_removals SET attempts = ?, next_attempt_at = ?
        WHERE channel_id = ? AND user_id = ? AND due_at = ?`,
      )
      .run(attempts, nextAttemptAt, channelId, userId, dueAt);
  }

  recordSessionMessage(
    sessionId: string,
    channelId: string,
    messageTs: string,
  ) {
    this.db
      .query(
        `INSERT OR IGNORE INTO session_messages
        (session_id, channel_id, message_ts, delete_at, next_attempt_at)
        SELECT id, ?, ?, message_cleanup_at, message_cleanup_at
        FROM sessions WHERE id = ?`,
      )
      .run(channelId, messageTs, sessionId);
  }

  scheduleSessionMessageCleanup(sessionId: string, deleteAt: number) {
    this.db.transaction(() => {
      this.db
        .query(
          "UPDATE sessions SET message_cleanup_at = ?, updated_at = ? WHERE id = ?",
        )
        .run(deleteAt, Date.now(), sessionId);
      this.db
        .query(
          `UPDATE session_messages SET delete_at = ?, next_attempt_at = ?, attempts = 0
          WHERE session_id = ?`,
        )
        .run(deleteAt, deleteAt, sessionId);
    })();
  }

  dueSessionMessages(now: number) {
    return this.db
      .query(
        `SELECT session_id AS sessionId, channel_id AS channelId,
        message_ts AS messageTs, attempts FROM session_messages
        WHERE next_attempt_at IS NOT NULL AND next_attempt_at <= ?`,
      )
      .all(now) as {
      sessionId: string;
      channelId: string;
      messageTs: string;
      attempts: number;
    }[];
  }

  /**
   * Revalidate a due session message before deleting it.
   * Returns false when activateSession() cleared delete_at / next_attempt_at
   * after dueSessionMessages() already returned the job.
   */
  claimDueSessionMessage(
    channelId: string,
    messageTs: string,
    now: number,
  ): boolean {
    return Boolean(
      this.db
        .query(
          `SELECT 1 AS ok FROM session_messages
          WHERE channel_id = ? AND message_ts = ?
            AND delete_at IS NOT NULL
            AND next_attempt_at IS NOT NULL
            AND next_attempt_at <= ?`,
        )
        .get(channelId, messageTs, now),
    );
  }

  completeSessionMessage(channelId: string, messageTs: string) {
    this.db
      .query(
        "DELETE FROM session_messages WHERE channel_id = ? AND message_ts = ?",
      )
      .run(channelId, messageTs);
  }

  retrySessionMessage(
    channelId: string,
    messageTs: string,
    attempts: number,
    nextAttemptAt: number,
  ): boolean {
    // Only restore next_attempt_at when cleanup is still active. activateSession
    // clears delete_at; do not resurrect cancelled companion message deletions.
    const result = this.db
      .query(
        `UPDATE session_messages SET attempts = ?, next_attempt_at = ?
        WHERE channel_id = ? AND message_ts = ? AND delete_at IS NOT NULL`,
      )
      .run(attempts, nextAttemptAt, channelId, messageTs);
    return result.changes > 0;
  }

  // Runs several writes as one commit, such as an album's songs arriving.
  transaction<T>(work: () => T): T {
    return this.db.transaction(work)();
  }

  addTrack(track: {
    id: string;
    sessionId: string;
    requesterId: string;
    sourceInput: string;
    canonicalUrl: string;
    sourceId: string;
    title: string;
    artist: string;
    album?: string;
    duration?: number;
    artwork?: string;
    kind?: TrackKind;
    live?: boolean;
    automatic?: boolean;
    relatedVideo?: boolean;
    status: string;
    isVideo?: boolean;
  }) {
    this.db
      .query(
        `INSERT INTO tracks
        (id, session_id, requester_id, source_input, canonical_url, source_id, title, artist, album, duration, artwork, kind, live, automatic, related_video, status, is_video, created_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      )
      .run(
        track.id,
        track.sessionId,
        track.requesterId,
        track.sourceInput,
        track.canonicalUrl,
        track.sourceId,
        track.title,
        track.artist,
        track.album ?? null,
        track.duration ?? null,
        track.artwork ?? null,
        track.kind ?? null,
        track.live ? 1 : 0,
        track.automatic ? 1 : 0,
        track.relatedVideo ? 1 : 0,
        track.status,
        track.isVideo ? 1 : 0,
        Date.now(),
      );
  }

  recentTracks(userId: string, limit = recentTrackLimit) {
    return this.db
      .query(
        `SELECT id, sourceInput, canonicalUrl, sourceId, title, artist, album, duration, artwork, kind, live
        FROM (
          SELECT id, source_input AS sourceInput, canonical_url AS canonicalUrl,
          source_id AS sourceId, title, artist, album, duration, artwork, kind, live, created_at,
          rowid AS insertionOrder,
          ROW_NUMBER() OVER (
            PARTITION BY source_id ORDER BY created_at DESC, rowid DESC
          ) AS recency
          FROM tracks WHERE requester_id = ? AND automatic = 0 AND is_video = 0
        )
        WHERE recency = 1
        ORDER BY created_at DESC, insertionOrder DESC LIMIT ?`,
      )
      .all(userId, limit)
      .map((row) => {
        const { kind, live, ...track } = row as Row;
        // A live stream picked again plays live again.
        return compact({
          ...track,
          kind: modeOf(trackKinds, kind),
          live: live ? true : undefined,
        }) as RecentTrack;
      });
  }

  // Tracks autoplay has queued recently, across every session. Listeners
  // scrobble these, so a taste profile built from recent scrobbles would
  // otherwise feed the mix's own output straight back into it.
  recentAutomaticTracks(limit = recentAutomaticLimit) {
    return this.db
      .query(
        `SELECT title, artist FROM (
          SELECT title, artist, MAX(created_at) AS created_at,
          MAX(rowid) AS insertionOrder
          FROM tracks WHERE automatic = 1
          GROUP BY title COLLATE NOCASE, artist COLLATE NOCASE
        )
        ORDER BY created_at DESC, insertionOrder DESC LIMIT ?`,
      )
      .all(limit) as { title: string; artist: string }[];
  }

  // The most recent track anyone here has played with this title and artist,
  // so recommendations can reuse a known-good video instead of searching.
  findPlayedTrack(title: string, artist: string) {
    return this.db
      .query(
        `SELECT id, source_input AS sourceInput, canonical_url AS canonicalUrl,
        source_id AS sourceId, title, artist, album, duration, artwork
        FROM tracks
        WHERE title = ? COLLATE NOCASE AND artist = ? COLLATE NOCASE
        AND status = 'played' AND is_video = 0
        ORDER BY created_at DESC, rowid DESC LIMIT 1`,
      )
      .get(title, artist) as RecentTrack | null;
  }

  // Records that one listener actually heard a song. Called once per listener
  // per play, when they have listened far enough for it to count.
  recordTrackPlay(play: {
    sessionId: string;
    userId: string;
    title: string;
    artist: string;
    playedAt?: number;
  }) {
    this.db
      .query(
        `INSERT INTO track_plays (id, session_id, user_id, title, artist, played_at)
        VALUES (?, ?, ?, ?, ?, ?)`,
      )
      .run(
        crypto.randomUUID(),
        play.sessionId,
        play.userId,
        play.title,
        play.artist,
        play.playedAt ?? Date.now(),
      );
  }

  // Records a skipped autoplay pick against one listener. The skipper is
  // recorded at full weight and the rest of the room at a fraction, since
  // whoever pressed the button was acting for everyone present.
  recordAutoplaySkip(skip: {
    sessionId: string;
    userId: string;
    title: string;
    artist: string;
    weight: number;
    skippedAt?: number;
  }) {
    this.db
      .query(
        `INSERT INTO autoplay_skips (id, session_id, user_id, title, artist, weight, skipped_at)
        VALUES (?, ?, ?, ?, ?, ?, ?)`,
      )
      .run(
        crypto.randomUUID(),
        skip.sessionId,
        skip.userId,
        skip.title,
        skip.artist,
        skip.weight,
        skip.skippedAt ?? Date.now(),
      );
  }

  // Records that one listener wants more of a song. Pressing the button again
  // is not a stronger opinion, only a fresher one, so the row is replaced
  // rather than added to.
  likeTrack(like: {
    userId: string;
    title: string;
    artist: string;
    likedAt?: number;
  }) {
    this.db
      .query(
        `INSERT INTO track_likes (user_id, title, artist, liked_at)
        VALUES (?, ?, ?, ?)
        ON CONFLICT DO UPDATE SET liked_at = excluded.liked_at`,
      )
      .run(like.userId, like.title, like.artist, like.likedAt ?? Date.now());
  }

  // Takes a like back. Returns whether there was one to take back, so an undo
  // that arrives twice can say so instead of claiming to have done something.
  unlikeTrack(userId: string, title: string, artist: string) {
    const { changes } = this.db
      .query(
        `DELETE FROM track_likes
        WHERE user_id = ? AND title = ? COLLATE NOCASE
        AND artist = ? COLLATE NOCASE`,
      )
      .run(userId, title, artist);
    return changes > 0;
  }

  // What these listeners have liked since `since`, newest first and capped like
  // every other taste source. The like button is one way, so age is the only
  // thing that softens one: the mix weighs each row by how long ago it was
  // pressed, and past the cap what is left has decayed to little anyway.
  recentLikes(
    userIds: readonly string[],
    since: number,
    limit = recentLikeLimit,
  ): LikeRecord[] {
    if (!userIds.length) return [];
    return this.db
      .query(
        `SELECT user_id AS userId, title, artist, liked_at AS likedAt
        FROM track_likes
        WHERE user_id IN (${slots(userIds)}) AND liked_at >= ?
        ORDER BY liked_at DESC LIMIT ?`,
      )
      .all(...userIds, since, limit) as LikeRecord[];
  }

  // What these listeners have heard since `since`, across every huddle. Titles
  // and artists come back raw: the mix normalizes them itself, so changing how
  // songs are matched never needs the stored rows rewritten.
  recentPlays(userIds: readonly string[], since: number): PlayRecord[] {
    if (!userIds.length) return [];
    return this.db
      .query(
        `SELECT user_id AS userId, title, artist, played_at AS playedAt
        FROM track_plays
        WHERE user_id IN (${slots(userIds)}) AND played_at >= ?
        ORDER BY played_at DESC`,
      )
      .all(...userIds, since) as PlayRecord[];
  }

  recordRoomSkip(skip: {
    roomId: string;
    sessionId?: string;
    userId?: string;
    sourceId?: string;
    title: string;
    artist: string;
    skippedAt?: number;
    removed?: boolean;
  }) {
    this.db
      .query(
        `INSERT INTO room_skips
          (id, room_id, session_id, user_id, source_id, title, artist, skipped_at, removed)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      )
      .run(
        crypto.randomUUID(),
        skip.roomId,
        skip.sessionId ?? null,
        skip.userId ?? null,
        skip.sourceId ?? null,
        skip.title,
        skip.artist,
        skip.skippedAt ?? Date.now(),
        skip.removed ? 1 : 0,
      );
  }

  roomSkips(roomId: string): RoomSkip[] {
    return (
      this.db
        .query(
          `SELECT user_id, source_id, title, artist, skipped_at
          FROM room_skips WHERE room_id = ?`,
        )
        .all(roomId) as Row[]
    ).map((row) => ({
      title: String(row.title),
      artist: String(row.artist),
      skippedAt: Number(row.skipped_at),
      ...(row.user_id ? { userId: String(row.user_id) } : {}),
      ...(row.source_id ? { sourceId: String(row.source_id) } : {}),
    }));
  }

  // How each song has gone down since `since`, in any room: how often it
  // played, a skip included, and how often someone turned it away, by a room
  // skip (an early skip by someone other than whoever chose it) or by taking
  // it out of the queue as autoplay's pick. Video mode's plays count too, as
  // its skips are in the room's, and each loop of a track is a play of its
  // own; a row from before plays were counted played once. One row per upload.
  songReception(since: number): SongReception[] {
    return this.db
      .query(
        `SELECT source_id AS sourceId, MAX(title) AS title,
          MAX(artist) AS artist, SUM(plays) AS plays, SUM(skips) AS skips,
          SUM(removals) AS removals
        FROM (
          SELECT source_id, title, artist, MAX(plays, 1) AS plays, 0 AS skips,
            0 AS removals
          FROM tracks
          WHERE status = 'played' AND created_at >= ?
          UNION ALL
          SELECT source_id, title, artist, 0, 1 - removed, removed
          FROM room_skips
          WHERE source_id IS NOT NULL AND skipped_at >= ?
        )
        GROUP BY source_id`,
      )
      .all(since, since) as SongReception[];
  }

  // Songs that failed since `since` in a way that will happen again (gone,
  // too long, locked away), in any session, and haven't prepared since, so
  // autoplay doesn't pick a song that will probably fail again. A failure an
  // outage caused doesn't count: the song may well work now.
  failedSources(since: number): Set<string> {
    const rows = this.db
      .query(
        `SELECT f.source_id AS sourceId FROM (
          SELECT source_id, MAX(created_at) AS failed_at FROM tracks
          WHERE status = 'failed' AND lasting_failure = 1 AND created_at >= ?
          GROUP BY source_id
        ) f
        WHERE NOT EXISTS (
          SELECT 1 FROM tracks t
          WHERE t.status IN ('ready', 'playing', 'played')
          AND t.source_id = f.source_id AND t.created_at > f.failed_at
        )`,
      )
      .all(since) as { sourceId: string }[];
    return new Set(rows.map((row) => row.sourceId));
  }

  // Every song someone chose in this room, by hand or by keeping an autoplay
  // pick, one row per add. Tracks outlive their sessions, so this is the
  // room's whole history.
  roomAdds(roomId: string): RoomAdd[] {
    return this.db
      .query(
        `SELECT t.requester_id AS requesterId, t.source_id AS sourceId,
          t.title, t.artist
        FROM tracks t
        JOIN sessions s ON s.id = t.session_id
        WHERE COALESCE(s.source_channel_id, s.channel_id) = ?
        AND t.automatic = 0 AND t.status != 'failed'`,
      )
      .all(roomId) as RoomAdd[];
  }

  // What has been heard in this room since `since`, whoever was listening, so
  // a huddle full of listeners the mix knows nothing about still drifts.
  recentRoomPlays(roomId: string, since: number): RoomPlayRecord[] {
    return this.db
      .query(
        `SELECT DISTINCT p.title, p.artist, p.played_at AS playedAt
        FROM track_plays p
        JOIN sessions s ON s.id = p.session_id
        WHERE COALESCE(s.source_channel_id, s.channel_id) = ?
        AND p.played_at >= ?
        ORDER BY p.played_at DESC`,
      )
      .all(roomId, since) as RoomPlayRecord[];
  }

  recentSkips(userIds: readonly string[], since: number): SkipRecord[] {
    if (!userIds.length) return [];
    return this.db
      .query(
        `SELECT user_id AS userId, title, artist, weight, skipped_at AS skippedAt
        FROM autoplay_skips
        WHERE user_id IN (${slots(userIds)}) AND skipped_at >= ?
        ORDER BY skipped_at DESC`,
      )
      .all(...userIds, since) as SkipRecord[];
  }

  // Rows older than the window the mix looks at have decayed to nothing, so
  // they are only taking up space.
  pruneListeningMemory(
    playsBefore: number,
    skipsBefore: number,
    likesBefore: number,
  ) {
    this.db
      .query("DELETE FROM track_plays WHERE played_at < ?")
      .run(playsBefore);
    this.db
      .query("DELETE FROM autoplay_skips WHERE skipped_at < ?")
      .run(skipsBefore);
    this.db
      .query("DELETE FROM track_likes WHERE liked_at < ?")
      .run(likesBefore);
  }

  /** What is kept about one user, for them to see in Your data. */
  userData(userId: string, recent = userDataRecentLimit): UserData {
    const count = (sql: string) =>
      (this.db.query(sql).get(userId) as { count: number }).count;
    const songs = (sql: string) =>
      this.db.query(sql).all(userId, recent) as {
        title: string;
        artist: string;
      }[];
    const saves = this.sessionSaves([{ type: "user", id: userId }]);
    const channelSaves = (
      this.db
        .query(
          `SELECT owner_id FROM session_saves
          WHERE owner_type = 'channel' AND saved_by = ?`,
        )
        .all(userId) as { owner_id: string }[]
    ).map((row) => row.owner_id);
    const channelIds = [...new Set(channelSaves)];
    return {
      added: {
        count: count(
          "SELECT COUNT(*) AS count FROM tracks WHERE requester_id = ? AND automatic = 0",
        ),
        recent: this.recentTracks(userId, recent).map(({ title, artist }) => ({
          title,
          artist,
        })),
      },
      plays: {
        count: count(
          "SELECT COUNT(*) AS count FROM track_plays WHERE user_id = ?",
        ),
        recent: songs(
          `SELECT title, artist FROM track_plays WHERE user_id = ?
          ORDER BY played_at DESC, rowid DESC LIMIT ?`,
        ),
      },
      likes: {
        count: count(
          "SELECT COUNT(*) AS count FROM track_likes WHERE user_id = ?",
        ),
        recent: songs(
          `SELECT title, artist FROM track_likes WHERE user_id = ?
          ORDER BY liked_at DESC, rowid DESC LIMIT ?`,
        ),
      },
      // Each song once, whether the mix remembers the skip, a room does, or
      // both.
      skips: {
        count: count(`SELECT COUNT(*) AS count FROM (${skippedSongs})`),
        recent: songs(
          `SELECT title, artist FROM (${skippedSongs})
          ORDER BY at DESC LIMIT ?2`,
        ),
      },
      scrobbles: count(
        "SELECT COUNT(*) AS count FROM scrobbles WHERE user_id = ?",
      ),
      saves,
      channelSaves: channelIds.flatMap((id) =>
        this.sessionSaves([{ type: "channel", id }]).filter(
          (save) => save.savedBy === userId,
        ),
      ),
    };
  }

  /**
   * Takes the user's name off the songs they added that have finished,
   * leaving the songs for the play counts. Songs still queued or playing in
   * a live session, or one that can still be restored, keep it, as that
   * session still shows who added them. Ending a session leaves its songs'
   * status as it was, so a song left queued in one that ended lets go too.
   */
  forgetAddedTracks(userId: string) {
    return this.db
      .query(
        `UPDATE tracks SET requester_id = '' WHERE requester_id = ?
        AND (status IN ('played', 'failed') OR session_id NOT IN (
          SELECT id FROM sessions
          WHERE status != 'ended' OR resume_until IS NOT NULL
        ))`,
      )
      .run(userId).changes;
  }

  deleteUserPlays(userId: string) {
    return this.db
      .query("DELETE FROM track_plays WHERE user_id = ?")
      .run(userId).changes;
  }

  deleteUserLikes(userId: string) {
    return this.db
      .query("DELETE FROM track_likes WHERE user_id = ?")
      .run(userId).changes;
  }

  // A room still remembers that someone skipped a song there, but no longer
  // who. Returns how many songs
  // that was, counted as Your data lists them.
  deleteUserSkips(userId: string) {
    return this.db.transaction(() => {
      const { count } = this.db
        .query(`SELECT COUNT(*) AS count FROM (${skippedSongs})`)
        .get(userId) as { count: number };
      this.db
        .query("UPDATE room_skips SET user_id = NULL WHERE user_id = ?")
        .run(userId);
      this.db.query("DELETE FROM autoplay_skips WHERE user_id = ?").run(userId);
      return count;
    })();
  }

  deleteUserScrobbles(userId: string) {
    return this.db.query("DELETE FROM scrobbles WHERE user_id = ?").run(userId)
      .changes;
  }

  /**
   * Everything kept about the user that is theirs alone: what they added,
   * heard, liked and skipped, their scrobbles, the sessions saved to their
   * account, and their accounts and choices. Sessions they saved to a
   * channel belong to the channel, and stay, as do an opt-out of the
   * huddle mix and of controls channels.
   */
  forgetUser(userId: string) {
    // Forgetting a user must not opt them back into the huddle mix, or into
    // being added to controls channels.
    const before = this.getUserScrobbling(userId);
    const mixesAdded =
      before.huddleMixOptIn && before.huddleMixSources.includes("added");
    this.db.transaction(() => {
      this.forgetAddedTracks(userId);
      this.deleteUserPlays(userId);
      this.deleteUserLikes(userId);
      this.deleteUserSkips(userId);
      this.deleteUserScrobbles(userId);
      this.db
        .query(
          "DELETE FROM session_saves WHERE owner_type = 'user' AND owner_id = ?",
        )
        .run(userId);
      this.db
        .query("DELETE FROM session_scrobbling WHERE user_id = ?")
        .run(userId);
      this.db
        .query("DELETE FROM user_scrobbling WHERE user_id = ?")
        .run(userId);
      this.db
        .query("DELETE FROM jellyfin_servers WHERE user_id = ?")
        .run(userId);
      this.db.query("DELETE FROM user_notices WHERE user_id = ?").run(userId);
      this.queueWrappedDeletionsForUser(userId);
      if (!mixesAdded) this.setHuddleMixSources(userId, { added: false });
      if (!before.companionChannels) this.setCompanionChannels(userId, false);
    })();
  }

  /**
   * Moves any hosted Wrapped page keys for a user into the retryable deletion
   * queue and removes their user-linked rows immediately.
   */
  queueWrappedDeletionsForUser(userId: string, now = Date.now()) {
    return this.db.transaction(() => {
      const pages = this.wrappedPagesForUser(userId);
      const keys = pages.map(({ year, slug }) => `${year}/${slug}`);
      for (const key of keys) this.queueWrappedDeletion(key, now);
      this.deleteWrappedPages(userId);
      return keys;
    })();
  }

  queueWrappedDeletion(objectKey: string, now = Date.now()) {
    this.db
      .query(
        "INSERT OR IGNORE INTO wrapped_deletions (object_key, created_at) VALUES (?, ?)",
      )
      .run(objectKey, now);
  }

  pendingWrappedDeletions() {
    return this.db
      .query<{ object_key: string }, []>(
        "SELECT object_key FROM wrapped_deletions ORDER BY created_at ASC",
      )
      .all()
      .map((row) => row.object_key);
  }

  completeWrappedDeletion(objectKey: string) {
    this.db
      .query("DELETE FROM wrapped_deletions WHERE object_key = ?")
      .run(objectKey);
  }

  wrappedPage(userId: string, year: number) {
    const row = this.db
      .query<{ slug: string; generated_at: number }, [string, number]>(
        "SELECT slug, generated_at FROM wrapped_pages WHERE user_id = ? AND year = ?",
      )
      .get(userId, year);
    return row ? { slug: row.slug, generatedAt: row.generated_at } : undefined;
  }

  wrappedPagesForUser(userId: string) {
    return this.db
      .query<{ year: number; slug: string }, [string]>(
        "SELECT year, slug FROM wrapped_pages WHERE user_id = ?",
      )
      .all(userId);
  }

  saveWrappedPage(
    userId: string,
    year: number,
    slug: string,
    generatedAt = Date.now(),
  ) {
    this.db
      .query(
        `INSERT INTO wrapped_pages (user_id, year, slug, generated_at)
        VALUES (?, ?, ?, ?)
        ON CONFLICT(user_id, year) DO UPDATE SET
          slug = excluded.slug,
          generated_at = excluded.generated_at`,
      )
      .run(userId, year, slug, generatedAt);
  }

  deleteWrappedPages(userId: string) {
    return this.db
      .query("DELETE FROM wrapped_pages WHERE user_id = ?")
      .run(userId).changes;
  }

  /** Whether a user has been shown a one-off notice. */
  noticeShown(userId: string, notice: string) {
    return Boolean(
      this.db
        .query("SELECT 1 FROM user_notices WHERE user_id = ? AND notice = ?")
        .get(userId, notice),
    );
  }

  /**
   * Marks a notice shown, saying whether this call did: only one of two
   * sessions starting at once gets to show it.
   */
  markNoticeShown(userId: string, notice: string) {
    return (
      this.db
        .query(
          "INSERT OR IGNORE INTO user_notices (user_id, notice, shown_at) VALUES (?, ?, ?)",
        )
        .run(userId, notice, Date.now()).changes > 0
    );
  }

  /** Lets a notice that couldn't be shown be shown next time. */
  unmarkNoticeShown(userId: string, notice: string) {
    this.db
      .query("DELETE FROM user_notices WHERE user_id = ? AND notice = ?")
      .run(userId, notice);
  }

  /** The Jellyfin servers a user linked, oldest first. */
  jellyfinServers(userId: string): LinkedServer[] {
    return (
      this.db
        .query(
          "SELECT * FROM jellyfin_servers WHERE user_id = ? ORDER BY linked_at, server_id",
        )
        .all(userId) as Row[]
    ).map(linkedServer);
  }

  /** A video's measured loudness in LUFS, if it has been measured. */
  loudness(source: string) {
    return this.scalar<number>(
      "SELECT lufs FROM media_loudness WHERE source = ?",
      source,
    );
  }

  setLoudness(source: string, lufs: number) {
    this.db
      .query(
        `INSERT INTO media_loudness (source, lufs, measured_at) VALUES (?, ?, ?)
         ON CONFLICT (source) DO UPDATE SET lufs = excluded.lufs, measured_at = excluded.measured_at`,
      )
      .run(source, lufs, Date.now());
  }

  jellyfinServer(userId: string, serverId: string) {
    const row = this.db
      .query(
        "SELECT * FROM jellyfin_servers WHERE user_id = ? AND server_id = ?",
      )
      .get(userId, serverId) as Row | null;
    return row ? linkedServer(row) : undefined;
  }

  /** Links a server, or links it again with a new token. */
  saveJellyfinServer(server: LinkedServer) {
    this.db
      .query(
        `INSERT INTO jellyfin_servers
        (user_id, server_id, base_url, name, access_token, jellyfin_user_id, jellyfin_user_name, device_id, linked_at, revoked)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 0)
        ON CONFLICT (user_id, server_id) DO UPDATE SET
          base_url = excluded.base_url, name = excluded.name,
          access_token = excluded.access_token,
          jellyfin_user_id = excluded.jellyfin_user_id,
          jellyfin_user_name = excluded.jellyfin_user_name,
          device_id = excluded.device_id, linked_at = excluded.linked_at,
          revoked = 0`,
      )
      .run(
        server.userId,
        server.serverId,
        server.baseUrl,
        server.name,
        server.accessToken,
        server.jellyfinUserId,
        server.jellyfinUserName ?? null,
        server.deviceId,
        server.linkedAt,
      );
  }

  /** Notes that a server stopped taking its token, which then needs linking again. */
  revokeJellyfinServer(userId: string, serverId: string) {
    this.db
      .query(
        "UPDATE jellyfin_servers SET revoked = 1 WHERE user_id = ? AND server_id = ?",
      )
      .run(userId, serverId);
  }

  removeJellyfinServer(userId: string, serverId: string) {
    return (
      this.db
        .query(
          "DELETE FROM jellyfin_servers WHERE user_id = ? AND server_id = ?",
        )
        .run(userId, serverId).changes > 0
    );
  }

  setTrack(
    id: string,
    fields: {
      status?: string;
      filePath?: string | null;
      title?: string;
      artist?: string;
      album?: string | null;
      duration?: number | null;
      artwork?: string | null;
      introSeconds?: number;
      outroSeconds?: number;
      fadeInSeconds?: number;
      fadeOutSeconds?: number;
      requesterId?: string;
      automatic?: boolean;
      form?: MediaForm | null;
      isVideo?: boolean;
      gainDb?: number | null;
      plays?: number;
      lastingFailure?: boolean;
    },
  ) {
    const { sql, values } = assignments(trackColumns, fields);
    if (!sql) return;
    this.db.query(`UPDATE tracks SET ${sql} WHERE id = ?`).run(...values, id);
  }

  removeTrack(id: string) {
    this.db.query("DELETE FROM tracks WHERE id = ?").run(id);
  }

  /** The settings new sessions in the channel start with, if any were saved. */
  channelDefaults(channelId: string): ChannelDefaults | undefined {
    const row = this.db
      .query("SELECT settings FROM channel_defaults WHERE channel_id = ?")
      .get(channelId) as { settings: string } | null;
    if (!row) return undefined;
    let saved: Record<string, unknown>;
    try {
      saved = JSON.parse(row.settings) as Record<string, unknown>;
    } catch {
      return undefined;
    }
    return parseChannelDefaults(saved);
  }

  // Who last saved the channel's defaults, and when.
  channelDefaultsSaved(
    channelId: string,
  ): { savedBy: string; savedAt: number } | undefined {
    const row = this.db
      .query(
        "SELECT updated_by, updated_at FROM channel_defaults WHERE channel_id = ?",
      )
      .get(channelId) as { updated_by: string; updated_at: number } | null;
    return row
      ? { savedBy: row.updated_by, savedAt: row.updated_at }
      : undefined;
  }

  setChannelDefaults(
    channelId: string,
    defaults: ChannelDefaults,
    userId: string,
  ) {
    this.db
      .query(
        `INSERT INTO channel_defaults (channel_id, settings, updated_by, updated_at)
        VALUES (?, ?, ?, ?)
        ON CONFLICT (channel_id) DO UPDATE SET settings = excluded.settings,
          updated_by = excluded.updated_by, updated_at = excluded.updated_at`,
      )
      .run(channelId, JSON.stringify(defaults), userId, Date.now());
  }

  clearChannelDefaults(channelId: string) {
    this.db
      .query("DELETE FROM channel_defaults WHERE channel_id = ?")
      .run(channelId);
  }

  /** Who turned on auto join for the channel, and when, if it is on. */
  channelAutoJoin(
    channelId: string,
  ): { enabledBy: string; enabledAt: number } | undefined {
    const row = this.db
      .query(
        "SELECT enabled_by, enabled_at FROM channel_auto_join WHERE channel_id = ?",
      )
      .get(channelId) as { enabled_by: string; enabled_at: number } | null;
    return row
      ? { enabledBy: row.enabled_by, enabledAt: row.enabled_at }
      : undefined;
  }

  setChannelAutoJoin(channelId: string, userId: string | undefined) {
    if (!userId) {
      this.db
        .query("DELETE FROM channel_auto_join WHERE channel_id = ?")
        .run(channelId);
      return;
    }
    this.db
      .query(
        `INSERT INTO channel_auto_join (channel_id, enabled_by, enabled_at)
        VALUES (?, ?, ?)
        ON CONFLICT (channel_id) DO UPDATE SET enabled_by = excluded.enabled_by,
          enabled_at = excluded.enabled_at`,
      )
      .run(channelId, userId, Date.now());
  }

  /** Who turned HuddleFM off in the channel, and when, if it is off. */
  channelBlock(
    channelId: string,
  ): { blockedBy: string; blockedAt: number } | undefined {
    const row = this.db
      .query(
        "SELECT blocked_by, blocked_at FROM channel_blocks WHERE channel_id = ?",
      )
      .get(channelId) as { blocked_by: string; blocked_at: number } | null;
    return row
      ? { blockedBy: row.blocked_by, blockedAt: row.blocked_at }
      : undefined;
  }

  /** Turns HuddleFM off in the channel, or back on without a user. */
  setChannelBlock(channelId: string, userId: string | undefined) {
    if (!userId) {
      this.db
        .query("DELETE FROM channel_blocks WHERE channel_id = ?")
        .run(channelId);
      return;
    }
    this.db
      .query(
        `INSERT INTO channel_blocks (channel_id, blocked_by, blocked_at)
        VALUES (?, ?, ?)
        ON CONFLICT (channel_id) DO UPDATE SET blocked_by = excluded.blocked_by,
          blocked_at = excluded.blocked_at`,
      )
      .run(channelId, userId, Date.now());
  }

  /** Who kept HuddleFM out of the huddle on this call, and when, if anyone. */
  huddleBlock(
    callId: string,
  ): { channelId: string; blockedBy: string; blockedAt: number } | undefined {
    const row = this.db
      .query(
        "SELECT channel_id, blocked_by, blocked_at FROM huddle_blocks WHERE call_id = ?",
      )
      .get(callId) as {
      channel_id: string;
      blocked_by: string;
      blocked_at: number;
    } | null;
    return row
      ? {
          channelId: row.channel_id,
          blockedBy: row.blocked_by,
          blockedAt: row.blocked_at,
        }
      : undefined;
  }

  /**
   * Keeps HuddleFM out of the huddle on this call until it ends, or lets it
   * back in without a block. Blocks of huddles long over, whose end was
   * never heard of, go as another is made.
   */
  setHuddleBlock(
    callId: string,
    block: { channelId: string; userId: string } | undefined,
    now = Date.now(),
  ) {
    if (!block) {
      this.db.query("DELETE FROM huddle_blocks WHERE call_id = ?").run(callId);
      return;
    }
    this.db.transaction(() => {
      this.db
        .query("DELETE FROM huddle_blocks WHERE blocked_at < ?")
        .run(now - huddleBlockMaxAgeMs);
      this.db
        .query(
          `INSERT INTO huddle_blocks (call_id, channel_id, blocked_by, blocked_at)
          VALUES (?, ?, ?, ?)
          ON CONFLICT (call_id) DO UPDATE SET channel_id = excluded.channel_id,
            blocked_by = excluded.blocked_by, blocked_at = excluded.blocked_at`,
        )
        .run(callId, block.channelId, block.userId, now);
    })();
  }

  setPermission(sessionId: string, capability: string, allowed: boolean) {
    this.db
      .query(
        `INSERT INTO permissions (session_id, capability, allowed) VALUES (?, ?, ?)
        ON CONFLICT (session_id, capability) DO UPDATE SET allowed = excluded.allowed`,
      )
      .run(sessionId, capability, allowed ? 1 : 0);
  }

  getUserScrobbling(userId: string): UserScrobbling {
    const row = this.db
      .query("SELECT * FROM user_scrobbling WHERE user_id = ?")
      .get(userId) as Row | null;
    if (!row)
      return {
        lastFmEnabled: false,
        listenBrainzEnabled: false,
        huddleMixOptIn: true,
        huddleMixSources: ["added"],
        mode: "always",
        scrobbleOwnTracks: false,
        companionChannels: true,
      };
    const saved = savedHuddleMixSources(row);
    const sources = usableHuddleMixSources({
      lastFmSessionKey: text(row.lastfm_session_key),
      listenBrainzToken: text(row.listenbrainz_token),
    }).filter((source) => saved[source]);
    return compact({
      lastFmUsername: text(row.lastfm_username),
      lastFmSessionKey: text(row.lastfm_session_key),
      lastFmEnabled: Boolean(row.lastfm_enabled),
      lastFmPendingToken: text(row.lastfm_pending_token),
      lastFmPendingAt: row.lastfm_pending_at
        ? Number(row.lastfm_pending_at)
        : undefined,
      listenBrainzUsername: text(row.listenbrainz_username),
      listenBrainzToken: text(row.listenbrainz_token),
      listenBrainzEnabled: Boolean(row.listenbrainz_enabled),
      huddleMixOptIn: sources.length > 0,
      huddleMixSources: sources,
      mode: modeOf(scrobblingModes, row.mode) ?? "always",
      scrobbleOwnTracks: Boolean(row.scrobble_own_tracks),
      companionChannels: row.companion_channels !== 0,
    });
  }

  /** Whether HuddleFM adds the user to controls channels by itself. */
  companionChannelsEnabled(userId: string) {
    const row = this.db
      .query("SELECT companion_channels FROM user_scrobbling WHERE user_id = ?")
      .get(userId) as { companion_channels: number } | null;
    return row?.companion_channels !== 0;
  }

  setCompanionChannels(userId: string, enabled: boolean) {
    this.updateUserScrobbling(
      userId,
      "companion_channels = ?",
      enabled ? 1 : 0,
    );
    // Turning it off again later tells them again where the player is.
    if (enabled) this.unmarkNoticeShown(userId, companionOptOutNotice);
  }

  setScrobblingMode(userId: string, mode: ScrobblingMode) {
    this.updateUserScrobbling(userId, "mode = ?", mode);
  }

  setScrobbleOwnTracks(userId: string, enabled: boolean) {
    this.updateUserScrobbling(
      userId,
      "scrobble_own_tracks = ?",
      enabled ? 1 : 0,
    );
  }

  getSessionScrobbling(sessionId: string, userId: string) {
    const row = this.db
      .query(
        "SELECT enabled FROM session_scrobbling WHERE session_id = ? AND user_id = ?",
      )
      .get(sessionId, userId) as { enabled: number } | null;
    return row ? Boolean(row.enabled) : undefined;
  }

  setSessionScrobbling(sessionId: string, userId: string, enabled: boolean) {
    this.db
      .query(
        `INSERT INTO session_scrobbling (session_id, user_id, enabled) VALUES (?, ?, ?)
        ON CONFLICT (session_id, user_id) DO UPDATE SET enabled = excluded.enabled`,
      )
      .run(sessionId, userId, enabled ? 1 : 0);
  }

  setHuddleMixOptIn(userId: string, enabled: boolean) {
    this.setHuddleMixSources(
      userId,
      Object.fromEntries(huddleMixSources.map((source) => [source, enabled])),
    );
  }

  // Saves the listener's choice for each source given; the others keep
  // theirs, so a service they have not connected yet keeps its choice for
  // when they do. Turning off every usable source opts them out entirely,
  // and a service connected later then starts off too.
  setHuddleMixSources(
    userId: string,
    choices: Partial<Record<HuddleMixSource, boolean>>,
  ) {
    const row = this.db
      .query("SELECT * FROM user_scrobbling WHERE user_id = ?")
      .get(userId) as Row | null;
    const previous = savedHuddleMixSources(row ?? {});
    // A save that changes nothing must not opt out, which would also clear
    // the choices kept for services that are not connected.
    if (
      huddleMixSources.every(
        (source) => (choices[source] ?? previous[source]) === previous[source],
      )
    )
      return;
    const saved = { ...previous, ...choices };
    const usable = usableHuddleMixSources({
      lastFmSessionKey: text(row?.lastfm_session_key),
      listenBrainzToken: text(row?.listenbrainz_token),
    });
    const optedIn = usable.some((source) => saved[source]);
    const on = (source: HuddleMixSource) => (optedIn && saved[source] ? 1 : 0);
    this.updateUserScrobbling(
      userId,
      `huddle_mix_opt_in = ?, huddle_mix_added = ?, huddle_mix_lastfm = ?,
      huddle_mix_listenbrainz = ?`,
      optedIn ? 1 : 0,
      on("added"),
      on("lastfm"),
      on("listenbrainz"),
    );
  }

  setLastFmPending(userId: string, token: string, startedAt: number) {
    this.updateUserScrobbling(
      userId,
      "lastfm_pending_token = ?, lastfm_pending_at = ?",
      token,
      startedAt,
    );
  }

  connectLastFm(userId: string, username: string, sessionKey: string) {
    this.updateUserScrobbling(
      userId,
      `lastfm_username = ?, lastfm_session_key = ?, lastfm_enabled = 1,
      lastfm_pending_token = NULL, lastfm_pending_at = NULL`,
      username,
      sessionKey,
    );
  }

  disconnectLastFm(userId: string) {
    this.updateUserScrobbling(
      userId,
      `lastfm_username = NULL, lastfm_session_key = NULL, lastfm_enabled = 0,
      lastfm_pending_token = NULL, lastfm_pending_at = NULL`,
    );
  }

  setLastFmEnabled(userId: string, enabled: boolean) {
    this.updateUserScrobbling(userId, "lastfm_enabled = ?", enabled ? 1 : 0);
  }

  setListenBrainzToken(userId: string, token: string, username: string) {
    this.updateUserScrobbling(
      userId,
      "listenbrainz_token = ?, listenbrainz_username = ?",
      token,
      username,
    );
  }

  disconnectListenBrainz(userId: string) {
    this.updateUserScrobbling(
      userId,
      `listenbrainz_username = NULL, listenbrainz_token = NULL,
      listenbrainz_enabled = 0`,
    );
  }

  setListenBrainzEnabled(userId: string, enabled: boolean) {
    this.updateUserScrobbling(
      userId,
      "listenbrainz_enabled = ?",
      enabled ? 1 : 0,
    );
  }

  queueScrobble(
    sessionId: string,
    trackId: string,
    userId: string,
    service: string,
    listenedAt: number,
    track: unknown,
    confirmed = false,
    play = 0,
  ) {
    const now = Date.now();
    this.db
      .query(
        `INSERT OR IGNORE INTO scrobbles
      (id, session_id, track_id, user_id, service, listened_at, track, next_attempt_at, created_at, confirmed, play)
      VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      )
      .run(
        crypto.randomUUID(),
        sessionId,
        trackId,
        userId,
        service,
        listenedAt,
        JSON.stringify(track),
        now,
        now,
        confirmed ? 1 : 0,
        play,
      );
  }

  pendingScrobbles(now: number) {
    return (
      this.db
        .query(
          `SELECT id, session_id, user_id, service, listened_at, attempts, confirmed, track FROM scrobbles
      WHERE status = 'pending' AND next_attempt_at <= ? ORDER BY listened_at, created_at`,
        )
        .all(now) as Row[]
    ).map(
      (row) =>
        ({
          id: String(row.id),
          sessionId: String(row.session_id),
          userId: String(row.user_id),
          service: String(row.service),
          listenedAt: Number(row.listened_at),
          attempts: Number(row.attempts),
          confirmed: Boolean(row.confirmed),
          track: JSON.parse(String(row.track)),
        }) satisfies PendingScrobble,
    );
  }

  retryScrobble(id: string, attempts: number, nextAttemptAt: number) {
    this.db
      .query(
        "UPDATE scrobbles SET attempts = ?, next_attempt_at = ? WHERE id = ?",
      )
      .run(attempts, nextAttemptAt, id);
  }

  finishScrobble(id: string, status: "sent" | "failed") {
    this.db
      .query("UPDATE scrobbles SET status = ? WHERE id = ?")
      .run(status, id);
  }

  clearPendingScrobbles(userId: string, service: string) {
    this.db
      .query(
        "DELETE FROM scrobbles WHERE user_id = ? AND service = ? AND status = 'pending'",
      )
      .run(userId, service);
  }

  // Tracks a listener said yes to one at a time are kept by this and the
  // next, as they asked for those whatever their defaults say.
  clearPendingSessionScrobbles(sessionId: string, userId: string) {
    this.db
      .query(
        "DELETE FROM scrobbles WHERE session_id = ? AND user_id = ? AND status = 'pending' AND confirmed = 0",
      )
      .run(sessionId, userId);
  }

  clearPendingUserScrobbles(userId: string) {
    this.db
      .query(
        "DELETE FROM scrobbles WHERE user_id = ? AND status = 'pending' AND confirmed = 0",
      )
      .run(userId);
  }

  /** HuddleFM's own Slack app, as src/slack-setup.ts saved it. */
  slackApp(): unknown {
    const data = this.scalar<string>("SELECT data FROM slack_app WHERE id = 1");
    if (!data) return undefined;
    try {
      return JSON.parse(data);
    } catch {
      return undefined;
    }
  }

  setSlackApp(app: object | undefined) {
    if (!app) this.db.run("DELETE FROM slack_app");
    else
      this.db
        .query(
          `INSERT INTO slack_app (id, data) VALUES (1, ?)
          ON CONFLICT (id) DO UPDATE SET data = excluded.data`,
        )
        .run(JSON.stringify(app));
  }

  close() {
    this.db.close();
  }

  private migrateAutoplayModes() {
    if (this.migrated("autoplay-modes-v1")) return;
    this.db
      .query(
        `UPDATE sessions SET autoplay = CASE
          WHEN autoplay IN (1, '1', 'related') THEN 'related'
          WHEN autoplay = 'huddle' THEN 'huddle'
          ELSE 'off'
        END`,
      )
      .run();
    this.completeMigration("autoplay-modes-v1");
  }

  // Scrobbles were once unique per track in a session, so a looped track
  // only ever scrobbled once. Each play of it is its own scrobble now.
  private migrateScrobblesPerPlay() {
    if (this.migrated("scrobbles-per-play-v1")) return;
    const table = this.db
      .query(
        "SELECT sql FROM sqlite_master WHERE type = 'table' AND name = 'scrobbles'",
      )
      .get() as { sql: string } | null;
    if (table && !table.sql.includes("service, play)"))
      this.db.transaction(() => {
        this.db.run(`
          CREATE TABLE scrobbles_new (
            id TEXT PRIMARY KEY,
            session_id TEXT NOT NULL,
            track_id TEXT NOT NULL,
            user_id TEXT NOT NULL,
            service TEXT NOT NULL,
            listened_at INTEGER NOT NULL,
            track TEXT NOT NULL,
            status TEXT NOT NULL DEFAULT 'pending',
            attempts INTEGER NOT NULL DEFAULT 0,
            next_attempt_at INTEGER NOT NULL,
            created_at INTEGER NOT NULL,
            confirmed INTEGER NOT NULL DEFAULT 0,
            play INTEGER NOT NULL DEFAULT 0,
            UNIQUE (session_id, track_id, user_id, service, play)
          );
          INSERT INTO scrobbles_new
            (id, session_id, track_id, user_id, service, listened_at, track,
             status, attempts, next_attempt_at, created_at, confirmed, play)
          SELECT id, session_id, track_id, user_id, service, listened_at, track,
             status, attempts, next_attempt_at, created_at, confirmed, play
          FROM scrobbles;
          DROP TABLE scrobbles;
          ALTER TABLE scrobbles_new RENAME TO scrobbles;
          CREATE INDEX IF NOT EXISTS scrobbles_pending
            ON scrobbles(status, next_attempt_at, listened_at, created_at);
        `);
      })();
    this.completeMigration("scrobbles-per-play-v1");
  }

  // A scrobble once kept the whole of the track it was for, down to a stream
  // URL carrying its requester's Jellyfin token. Sending one only ever needed
  // these fields.
  private migrateScrobbleTracks() {
    if (this.migrated("scrobble-track-fields-v1")) return;
    this.db.transaction(() => {
      // json_patch drops the fields a track doesn't have.
      this.db.run(`
        UPDATE scrobbles SET track = json_patch('{}', json_object(
          'id', json_extract(track, '$.id'),
          'requesterId', json_extract(track, '$.requesterId'),
          'title', json_extract(track, '$.title'),
          'artist', json_extract(track, '$.artist'),
          'album', json_extract(track, '$.album'),
          'duration', json_extract(track, '$.duration'),
          'automatic',
            json(CASE WHEN json_extract(track, '$.automatic') THEN 'true' END)
        ))
        WHERE json_valid(track)
      `);
      this.completeMigration("scrobble-track-fields-v1");
    })();
  }

  private migrateNavidromeArtwork() {
    if (this.migrated("navidrome-artwork-v1")) return;
    this.db.transaction(() => {
      if (this.hasColumn("tracks", "artwork"))
        this.db.run(
          "UPDATE tracks SET artwork = NULL WHERE source_id LIKE 'navidrome:%'",
        );
      this.completeMigration("navidrome-artwork-v1");
    })();
  }

  // Autoplay skips from before rooms kept their own become room skips, one
  // per skip, credited to whoever pressed the button when that was kept.
  private migrateRoomSkips() {
    if (this.migrated("room-skips-v1")) return;
    this.db.transaction(() => {
      this.db.run(`
        INSERT INTO room_skips
          (id, room_id, session_id, user_id, source_id, title, artist, skipped_at)
        SELECT lower(hex(randomblob(16))),
          COALESCE(s.source_channel_id, s.channel_id), k.session_id,
          MAX(CASE WHEN k.weight >= 1 THEN k.user_id END),
          NULL, k.title, k.artist, MIN(k.skipped_at)
        FROM autoplay_skips k
        JOIN sessions s ON s.id = k.session_id
        GROUP BY k.session_id, k.title, k.artist
      `);
      this.completeMigration("room-skips-v1");
    })();
  }

  private migrated(name: string) {
    return Boolean(
      this.db.query("SELECT 1 FROM data_migrations WHERE name = ?").get(name),
    );
  }

  private completeMigration(name: string) {
    this.db
      .query("INSERT INTO data_migrations (name, completed_at) VALUES (?, ?)")
      .run(name, Date.now());
  }

  private ensureColumn(table: string, column: string, definition: string) {
    if (!this.hasColumn(table, column))
      this.db.run(`ALTER TABLE ${table} ADD COLUMN ${column} ${definition}`);
  }

  private hasColumn(table: string, column: string) {
    return (
      this.db.query(`PRAGMA table_info(${table})`).all() as { name: string }[]
    ).some((value) => value.name === column);
  }

  // The first column of the first matching row, or undefined without one.
  private scalar<T>(sql: string, ...params: SQLQueryBindings[]) {
    return this.db.query(sql).values(...params)[0]?.[0] as T | undefined;
  }

  private updateUserScrobbling(
    userId: string,
    assignments: string,
    ...values: SQLQueryBindings[]
  ) {
    this.db
      .query(
        "INSERT OR IGNORE INTO user_scrobbling (user_id, updated_at) VALUES (?, ?)",
      )
      .run(userId, Date.now());
    this.db
      .query(
        `UPDATE user_scrobbling SET ${assignments}, updated_at = ? WHERE user_id = ?`,
      )
      .run(...values, Date.now(), userId);
  }
}
