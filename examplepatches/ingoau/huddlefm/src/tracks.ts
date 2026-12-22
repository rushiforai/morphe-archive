import YTMusic from "ytmusic-api";
import { setTimeout as delay } from "node:timers/promises";
import { mkdir, readdir, rename, rm, stat, writeFile } from "node:fs/promises";
import { logger } from "./logger.ts";
import { type CachedMedia, MediaCache } from "./media-cache.ts";
import { PoTokenServer } from "./pot-server.ts";
import { assertPublicUrl, PublicNetworkProxy } from "./public-proxy.ts";
import type { StreamRelay } from "./stream-relay.ts";
import { YouTubeCookies } from "./youtube-cookies.ts";
import {
  captionsPath,
  chaptersFrom,
  chaptersPath,
  clampName,
  cleanVideoTitle,
  coreTitle,
  formatClock,
  formatLimit,
  musicVideoMatch,
  parseYouTubeNext,
  parseYouTubeSearch,
  pickSubtitles,
  shorten,
  vttToSrt,
  type Chapter,
} from "./videos.ts";
import { creditedArtists, firstArtist } from "./artist.ts";
import {
  isJellyfinStreamLink,
  parseJellyfinLink,
  type JellyfinPlayback,
} from "./jellyfin.ts";
import { timeoutSignal } from "./timeouts.ts";
import { retryTransient } from "./network-retry.ts";

const log = logger.child({ component: "tracks" });
const maxEmbeddedArtworkBytes = 5 * 1024 * 1024;
// Extracted stream URLs outlive this by hours, so a download soon after its
// link was resolved can reuse the extraction instead of repeating it.
const extractionReuseMs = 60 * 60_000;
const maxReusableExtractions = 64;
// Video mode streams from an extraction's URLs, so it only reuses a recent one.
const videoExtractionReuseMs = 15 * 60_000;

// A track failure that is caused by the media itself, not by a fault in
// HuddleFM. The message is stable and safe to show in Slack; `detail` keeps the
// raw extractor line for the logs.
export class TrackError extends Error {
  readonly expected: boolean;
  readonly detail?: string;

  constructor(
    message: string,
    { expected = true, detail }: { expected?: boolean; detail?: string } = {},
  ) {
    super(message);
    this.name = "TrackError";
    this.expected = expected;
    this.detail = detail;
  }
}

/**
 * A track longer than the server allows, found before it downloads. Its
 * message says how long it is and what the limit is.
 */
export class TrackTooLongError extends TrackError {
  constructor(message: string) {
    super(message);
    this.name = "TrackTooLongError";
  }
}

/** Whether a track was turned down for running longer than the limit. */
export function isTooLong(error: unknown) {
  return (
    error instanceof TrackTooLongError ||
    (error instanceof TrackError &&
      error.message === "Track exceeds the duration limit")
  );
}

export function isExpectedTrackFailure(error: unknown) {
  return error instanceof TrackError && error.expected;
}

export function trackFailureDetail(error: unknown) {
  return error instanceof TrackError ? error.detail : undefined;
}

async function readLimited(response: Response, limit: number) {
  const reader = response.body?.getReader();
  if (!reader) return "";
  const chunks: Uint8Array[] = [];
  let total = 0;
  while (true) {
    const { done, value } = await reader.read();
    if (done) break;
    if (!value) continue;
    total += value.byteLength;
    if (total > limit) {
      try {
        await reader.cancel();
      } catch {
        // Keep the size-limit error even if cancellation fails.
      }
      throw new TrackError("That link is not supported", {
        detail: "Navidrome share page is too large",
      });
    }
    chunks.push(value);
  }
  return new TextDecoder().decode(Buffer.concat(chunks));
}

// Removed, private, blocked, and unreleased media are everyday conditions, so
// they get a stable message rather than the extractor's own wording. That
// wording embeds the source ID ("[youtube] H1FAwIMz-RQ: This video is not
// available."), which would otherwise fingerprint every bad link as a separate
// error tracking issue.
const expectedExtractorFailures = [
  {
    pattern: /live event will begin|premieres? in|is scheduled for/i,
    message: "Track has not been released yet",
  },
  {
    pattern:
      /sign in to confirm your age|age[- ]restricted|inappropriate for some users/i,
    message: "That video is age-restricted",
  },
  {
    pattern:
      /members[- ]only|join this channel|available to this channel's members/i,
    message: "That video is for channel members only",
  },
  {
    // YouTube's bot check also says to use cookies, but is not a login.
    pattern:
      /^(?!.*not a bot).*(?:requires? (?:a )?log ?in|log(?:ged)? ?in (?:is )?required|need to log ?in|sign in to (?:view|watch|continue)|only available (?:to|for) registered users|use --cookies|--cookies-from-browser|account (?:is )?required)/i,
    message: "That video needs a login",
  },
  {
    pattern: /unsupported url/i,
    message: "That link is not supported",
  },
  {
    pattern: new RegExp(
      [
        "video unavailable",
        "(?:video|content|media|item) is (?:not|no longer) available",
        "(?:not|no longer) available (?:on this app|in your country|from your location)",
        "not made this video available",
        "blocked it in your country",
        "private video",
        "sign in to confirm your age",
        "age[- ]restricted",
        "members[- ]only",
        "premium members",
        "has been removed",
        "has been terminated",
        "copyright",
        "does not exist",
        "http error (?:404|410)",
      ].join("|"),
      "i",
    ),
    message: "Track is not available",
  },
];

// Failures that will happen again however often a song is tried: it's gone,
// too long, or locked away. A blocked or broken download isn't one of them;
// it may work in an hour.
const lastingFailures = new Set([
  "Track is not available",
  "Track exceeds the duration limit",
  "Track exceeds the download limit",
  "That video is too big to download",
  "That video is age-restricted",
  "That video is for channel members only",
  "That link is not supported",
  "Live streams are not supported",
  "That live stream has ended",
]);

/** Whether a song that failed this way will fail every time it's tried. */
export function isLastingFailure(error: unknown) {
  return (
    isTooLong(error) ||
    (error instanceof TrackError && lastingFailures.has(error.message))
  );
}

export function extractorFailure(stderr: string) {
  const line = stderr.trim().split("\n").at(-1)?.trim();
  if (!line) return new TrackError("Extractor failed", { expected: false });
  const known = expectedExtractorFailures.find(({ pattern }) =>
    pattern.test(line),
  );
  return new TrackError(known?.message ?? anonymousFailure(line), {
    expected: Boolean(known),
    detail: line,
  });
}

// Unclassified failures still reach error tracking, so drop the source ID from
// the message to keep occurrences of the same fault grouped together.
function anonymousFailure(line: string) {
  return line
    .replace(/^ERROR:\s*/i, "")
    .replace(/^(\[[^\]]+\]\s+)[\w-]{6,}:\s+/, "$1")
    .trim();
}

// Normalizing is a nicety, so a track ffmpeg can't normalize still plays at
// its original level instead of failing to prepare. Most tracks are levelled
// by a gain as they play instead (see songGain); this re-encodes the few
// whose peaks only loudnorm's limiter can hold down. The file keeps its
// container. Says whether the track was normalized.
export async function normalizeLoudness(
  filePath: string,
  entryId: string,
  maxBytes: number,
  signal?: AbortSignal,
) {
  const normalizedPath = filePath.replace(/(\.[^.]+)$/, ".normalized$1");
  try {
    await run(
      [
        "ffmpeg",
        "-hide_banner",
        "-y",
        "-i",
        filePath,
        "-vn",
        "-af",
        "loudnorm=I=-14:LRA=11:TP=-1",
        "-c:a",
        "libopus",
        "-b:a",
        "160k",
        normalizedPath,
      ],
      120_000,
      signal,
    );
    // Re-encoding can grow a small file past the limit the download was held to.
    if ((await stat(normalizedPath)).size > maxBytes)
      throw new Error("Normalized track exceeds the download limit");
    await rename(normalizedPath, filePath);
    return true;
  } catch (error) {
    await rm(normalizedPath, { force: true });
    if (signal?.aborted) throw error;
    log.warn(
      {
        event: "loudness_normalization_failed",
        entryId,
        detail: trackFailureDetail(error),
        err: error,
      },
      "Playing track without loudness normalization",
    );
    return false;
  }
}

/**
 * A file's integrated loudness in LUFS, measured without re-encoding it, or
 * nothing when it has no sound to measure.
 */
export async function measureLoudness(filePath: string, signal?: AbortSignal) {
  const { stderr } = await run(
    [
      "ffmpeg",
      "-hide_banner",
      "-nostats",
      "-i",
      filePath,
      "-map",
      "0:a:0",
      "-af",
      "ebur128=framelog=quiet",
      "-f",
      "null",
      "-",
    ],
    120_000,
    signal,
  );
  return integratedLoudness(stderr);
}

/** The integrated loudness from ebur128's summary. */
export function integratedLoudness(output: string) {
  const summary = output.slice(output.lastIndexOf("Integrated loudness:"));
  const lufs = Number(summary.match(/I:\s+(-?[\d.]+) LUFS/)?.[1]);
  // Silence reads as the meter's floor, which no gain should chase.
  return Number.isFinite(lufs) && lufs > -70 ? lufs : undefined;
}

/** The gain that brings a loudness to the target, within its bounds. */
export function levelingGain(lufs: number) {
  const gain = loudnessTarget - lufs;
  return Math.round(Math.max(-maxCutDb, Math.min(maxBoostDb, gain)) * 10) / 10;
}

/** The true peak from ebur128's summary, in dBTP, when it measured one. */
export function truePeak(output: string) {
  const summary = output.slice(output.lastIndexOf("True peak:"));
  const peak = Number(summary.match(/Peak:\s+(-?[\d.]+) dBFS/)?.[1]);
  return Number.isFinite(peak) ? peak : undefined;
}

/** The loudness range from ebur128's summary, in LU, when it measured one. */
export function loudnessRange(output: string) {
  const summary = output.slice(output.lastIndexOf("Loudness range:"));
  const range = Number(summary.match(/LRA:\s+(-?[\d.]+) LU/)?.[1]);
  return Number.isFinite(range) ? range : undefined;
}

/**
 * The gain that levels a song to the target as loudnorm did, played rather
 * than encoded in. Nothing when lifting it that far would push its peaks
 * past loudnorm's ceiling, or when its range is wider than loudnorm's: only
 * loudnorm levels those as they sounded, so they are still normalized the
 * old way.
 */
export function songGain(
  lufs: number,
  peak: number | undefined,
  range?: number,
) {
  if (range !== undefined && range > loudnessRangeTarget) return undefined;
  const gain = Math.round(Math.max(-maxCutDb, loudnessTarget - lufs) * 10) / 10;
  if (gain > 0 && (peak === undefined || peak + gain > truePeakCeiling))
    return undefined;
  return gain;
}

/** What one pass over a downloaded track finds. */
export type AudioAnalysis = {
  duration: number;
  transition: TransitionData;
  /** Whether the sound was read: if not, the bounds are the whole track. */
  analyzed: boolean;
  /** Integrated loudness in LUFS, when asked for and there is sound. */
  lufs?: number;
  /** True peak in dBTP, measured with the loudness. */
  truePeak?: number;
  /** Loudness range in LU, measured with the loudness. */
  loudnessRange?: number;
};

// Silence, and the level every quarter second, for the transition bounds.
const transitionFilters =
  "silencedetect=noise=-60dB:d=0.25,aresample=1000,asetnsamples=n=250:p=1,astats=metadata=1:reset=1:measure_perchannel=none:measure_overall=RMS_level,ametadata=print:key=lavfi.astats.Overall.RMS_level";

/**
 * Copies a download's sound into `outputPath` as Matroska, which holds the
 * source's codec as it came, and reads it in the same decode: its length,
 * its transition bounds, and with `loudness` its loudness and true peak. A
 * codec Matroska can't hold as it is is turned into Opus, and a sound that
 * can't be read is still copied, to play with untrimmed bounds.
 */
export async function analyzeAudio(
  sourcePath: string,
  outputPath: string,
  loudness: boolean,
  signal?: AbortSignal,
): Promise<AudioAnalysis> {
  const pass = (codec: string[], analyzed: boolean) =>
    run(
      [
        "ffmpeg",
        "-hide_banner",
        "-nostats",
        "-y",
        "-progress",
        "pipe:1",
        "-i",
        sourcePath,
        "-map",
        "0:a:0",
        ...codec,
        "-f",
        "matroska",
        outputPath,
        ...(analyzed
          ? [
              "-map",
              "0:a:0",
              "-af",
              loudness
                ? `ebur128=framelog=quiet:peak=true,${transitionFilters}`
                : transitionFilters,
              "-f",
              "null",
              "-",
            ]
          : []),
      ],
      120_000,
      signal,
    ).then((result) => ({ ...result, analyzed }));
  const copy = ["-c:a", "copy"];
  const opus = ["-c:a", "libopus", "-b:a", "160k"];
  const attempts = [
    [copy, true],
    [opus, true],
    [copy, false],
    [opus, false],
  ] as const;
  let result: { stdout: string; stderr: string; analyzed: boolean } | undefined;
  for (const [index, [codec, analyzed]] of attempts.entries()) {
    try {
      result = await pass(codec, analyzed);
      break;
    } catch (error) {
      if (signal?.aborted || index === attempts.length - 1) throw error;
      log.warn(
        {
          event: "audio_pass_failed",
          codec: codec[1],
          detail: trackFailureDetail(error),
        },
        "Preparing the track's sound another way",
      );
    }
  }
  const microseconds = [...result!.stdout.matchAll(/^out_time_us=(\d+)$/gm)].at(
    -1,
  )?.[1];
  const duration = Number(microseconds) / 1_000_000;
  if (!Number.isFinite(duration) || duration <= 0)
    throw new Error("Could not verify the downloaded track duration");
  if (!result!.analyzed)
    return { duration, transition: wholeTrack(duration), analyzed: false };
  const lufs = loudness ? integratedLoudness(result!.stderr) : undefined;
  return {
    duration,
    transition: transitionData(result!.stderr, duration),
    analyzed: true,
    ...(lufs === undefined
      ? {}
      : {
          lufs,
          truePeak: truePeak(result!.stderr),
          loudnessRange: loudnessRange(result!.stderr),
        }),
  };
}

/**
 * A prepared file's transition bounds read again as it will play: after
 * loudnorm, or lifted or cut by its gain, its quiet intro and fade tail sit
 * where they did when the bounds were read from the normalized file.
 * Nothing when they can't be read, to keep the bounds already found.
 */
export async function levelledTransition(
  filePath: string,
  duration: number,
  gainDb: number,
  signal?: AbortSignal,
) {
  try {
    const { stderr } = await run(
      [
        "ffmpeg",
        "-hide_banner",
        "-nostats",
        "-i",
        filePath,
        "-map",
        "0:a:0",
        "-af",
        gainDb ? `volume=${gainDb}dB,${transitionFilters}` : transitionFilters,
        "-f",
        "null",
        "-",
      ],
      120_000,
      signal,
    );
    return transitionData(stderr, duration);
  } catch (error) {
    if (signal?.aborted) throw error;
    return undefined;
  }
}

/** Gives a video with no sound a silent track as long as its picture. */
async function addSilence(filePath: string, signal?: AbortSignal) {
  const silentPath = filePath.replace(/\.[^.]+$/, ".silent.mkv");
  try {
    await run(
      [
        "ffmpeg",
        "-hide_banner",
        "-y",
        "-i",
        filePath,
        "-f",
        "lavfi",
        "-i",
        "anullsrc=r=48000:cl=stereo",
        "-map",
        "0:v:0",
        "-map",
        "1:a",
        "-c:v",
        "copy",
        "-c:a",
        "libopus",
        "-b:a",
        "32k",
        "-shortest",
        "-f",
        "matroska",
        silentPath,
      ],
      600_000,
      signal,
    );
    await rename(silentPath, filePath);
  } catch (error) {
    await rm(silentPath, { force: true });
    throw error;
  }
}

export function isYoutubeVideoId(id: string) {
  return /^[a-zA-Z0-9_-]{11}$/.test(id);
}

const combiningMark = /\p{M}/u;
const latinBase = /[a-z0-9]/;

const latinScript = /\p{Script=Latin}/u;

// Whether two artist credits name the same act: one whole credit inside the
// other as whole words ("Kenshi Yonezu" in "Kenshi Yonezu, Hikaru Utada"),
// or one artist credited in both. Pieces must match exactly, so a band named
// with a separator ("Florence + the Machine") does not match whoever shares
// a word of it ("Rage Against the Machine").
function sameArtist(a: string, b: string) {
  const left = normalizeToken(a);
  const right = normalizeToken(b);
  if (!left || !right) return false;
  if (` ${left} `.includes(` ${right} `) || ` ${right} `.includes(` ${left} `))
    return true;
  const credits = new Set(creditedArtists(a).map(normalizeToken));
  return creditedArtists(b).some((credit) => {
    const name = normalizeToken(credit);
    return name !== "" && credits.has(name);
  });
}

export function normalizeToken(value: string) {
  let folded = "";
  let afterLatin = false;
  for (const character of value.normalize("NFKD").toLowerCase()) {
    // NFKD splits an accent off into a combining mark. Dropping the ones that
    // came off a Latin letter folds "Sigur R\u00f3s" onto "Sigur Ros" rather than
    // breaking the word in two. Everywhere else a mark carries meaning of its
    // own -- Devanagari "\u0915\u093e\u0932" is not "\u0915\u0932", Cyrillic "\u0439" is not "\u0438", and "\u30c9" is not
    // "\u30c8" -- so it stays.
    if (combiningMark.test(character)) {
      if (!afterLatin) folded += character;
      continue;
    }
    afterLatin = latinBase.test(character);
    folded += character;
  }
  return (
    folded
      // Letters, digits and the marks kept above, in any script, so two songs
      // whose titles are both Japanese are still two different songs.
      // Restricting this to ASCII collapsed every non-Latin title onto the
      // same empty token.
      .replace(/[^\p{L}\p{N}\p{M}]+/gu, " ")
      .trim()
  );
}

export type TrackMetadata = {
  sourceInput: string;
  canonicalUrl: string;
  sourceId: string;
  title: string;
  artist: string;
  album?: string;
  duration?: number;
  artwork?: string;
  /**
   * A song, or a video worth watching for its own sake. Video mode shows a
   * video as it is and looks for a song's official video. Absent on tracks
   * saved before video mode; see trackKind.
   */
  kind?: TrackKind;
  /** A live stream: played as it arrives, with no end and no seeking. */
  live?: boolean;
};

export type TrackKind = "song" | "video";

/** A track's kind, guessing for one saved before kinds were kept. */
export function trackKind(track: Pick<TrackMetadata, "kind" | "canonicalUrl">) {
  if (track.kind) return track.kind;
  const host = parseHttpUrl(track.canonicalUrl)?.hostname.toLowerCase();
  return youtubeUrl(track.canonicalUrl) && host !== "music.youtube.com"
    ? "video"
    : "song";
}

/**
 * What a prepared file holds: audio, the track's own video, or a song's
 * official video in place of the song.
 */
export type MediaForm = "audio" | "video" | "music_video";

export type PreparedMedia = {
  /** The prepared file, or none for a stream. */
  filePath?: string;
  /** Played as it arrives instead of from a file: see MediaStream. */
  stream?: MediaStream;
  form: MediaForm;
  /** A video that would not download, prepared as audio in its place. */
  fellBack?: boolean;
  /** Chapters known without a file to read them from. */
  chapters?: Chapter[];
  /** What a video's sound is turned by to reach the loudness target. */
  gainDb?: number;
  /** The gain, when it was still being measured as the media came back. */
  leveling?: Promise<number | undefined>;
};

/**
 * Where measured loudness is kept, by source, so it outlives the cached
 * file and levels a video from its first second every time after the first.
 */
export type LoudnessStore = {
  loudness(source: string): number | undefined;
  setLoudness(source: string, lufs: number): void;
};

/** The loudness tracks are levelled to, as loudnorm's target was. */
const loudnessTarget = -14;
/** A quiet video is lifted by at most this much, so its noise is not. */
const maxBoostDb = 6;
const maxCutDb = 24;
/**
 * The highest a song's true peak is lifted to, as loudnorm's TP=-1 held it,
 * so a boost never sends the media process's compressor more than it did.
 */
const truePeakCeiling = -1;
/** loudnorm's LRA=11: a song wider than this was compressed, not just levelled. */
const loudnessRangeTarget = 11;
/** How long a video waits for its loudness before playing unlevelled. */
const levelingWaitMs = 3_000;
/** The longest a streamed video's download into the cache may take. */
const cachingDeadlineMs = 15 * 60_000;
// Below any song a session has queued, which all come first.
export const warmingPriority = -1_000_000;
const stillMeasuring = Symbol("still measuring");

/**
 * A source played as it arrives rather than downloaded first: a live stream,
 * a YouTube video, or an item on a Jellyfin server. Its URL can carry a credential, so it only
 * ever goes to the media process, never to Slack or the logs.
 */
export type MediaStream = {
  url: string;
  /** Where the picture is read from, when not `url`. */
  videoUrl?: string;
  live?: boolean;
  /** Headers the source asks for. */
  headers?: Record<string, string>;
  /** The container's stream to take the audio from, when not its default. */
  audioStream?: number;
  /** A captions file on disk, as SRT, for when captions are on. */
  subtitles?: string;
  /** A poster on disk for the video card, never shown in Slack. */
  cover?: string;
  /** How a Jellyfin item is playing, for progress and track choices. */
  jellyfin?: JellyfinPlayback;
  /**
   * A streamed video being downloaded into the video cache under this key,
   * to play from there once it is in.
   */
  cacheKey?: string;
  /**
   * Served by the bot itself over loopback (see StreamRelay), which the
   * public network proxy refuses, so it is read without it.
   */
  local?: boolean;
};

/** What video mode allows; see the VIDEO_* settings. */
export type VideoLimits = {
  durationSeconds: number;
  downloadBytes: number;
  maxHeight: number;
  maxFps: number;
  cacheBytes: number;
};

export const defaultVideoLimits: VideoLimits = {
  durationSeconds: 3_600,
  downloadBytes: 1_500_000_000,
  maxHeight: 720,
  maxFps: 30,
  cacheBytes: 5_000_000_000,
};

/** A source that turned out to have no picture, so plays as audio. */
class NoVideoError extends Error {}

export type EmbeddedMetadata = {
  /** Whether ffmpeg can map a video stream for the cover, when known. */
  hasVideo?: boolean;
  title?: string;
  artist?: string;
  album?: string;
  duration?: number;
};

/** Sidecar cover extracted from embedded tags, next to the prepared audio. */
export function embeddedArtworkPath(audioPath: string) {
  return audioPath.replace(/\.[^.]+$/, ".cover.jpg");
}

/** What preparing a file found out about it, by its path, until it goes. */
type PreparedFile = { transition: TransitionData; gainDb?: number };
const preparedFiles = new Map<string, PreparedFile>();

/** Forgets the prepared files in a session's directory, which has gone. */
export function forgetPreparedMedia(directory: string) {
  const prefix = `${directory.replace(/\/+$/, "")}/`;
  for (const filePath of preparedFiles.keys())
    if (filePath.startsWith(prefix)) preparedFiles.delete(filePath);
}

export async function removePreparedMedia(filePath: string) {
  preparedFiles.delete(filePath);
  await Promise.all([
    rm(filePath, { force: true }),
    rm(embeddedArtworkPath(filePath), { force: true }),
    rm(captionsPath(filePath), { force: true }),
    rm(chaptersPath(filePath), { force: true }),
  ]);
}

export type TransitionData = {
  introSeconds: number;
  outroSeconds: number;
  fadeInSeconds: number;
  fadeOutSeconds: number;
};

/**
 * How soon a preparation is wanted, higher first: a number, or a function
 * read each time a slot comes free, so a track moved up the queue is
 * prepared sooner.
 */
export type PreparationPriority = number | (() => number);

type Preparation = {
  priority: PreparationPriority;
  cacheKey?: string;
  /** Starts only when another request is waiting for this download. */
  duplicateTimer?: ReturnType<typeof setTimeout>;
  /** The session's media directory, which takes turns with the others. */
  group: string;
  order: number;
  run: () => Promise<unknown>;
  resolve: (value: unknown) => void;
  reject: (error: unknown) => void;
  /** Takes back the cancellation listener once it starts. */
  started?: () => void;
};

type CollectionReference =
  | { type: "album"; id: string }
  | { type: "playlist"; id: string; url: string }
  | { type: "navidrome-share"; url: string };

/** A search result as the AI agent sees it. */
export type SearchResult = {
  kind: "song" | "video" | "album" | "playlist" | "share" | "link";
  /** The whole title, or a link's address. */
  title: string;
  artist?: string;
  album?: string;
  /** How long it runs, as on a clock, when that's known before adding it. */
  duration?: string;
  reference: string;
};

/** A search result before it's remembered. */
type Found = {
  /** As the add dialog's dropdown shows it. */
  label: string;
  value: TrackMetadata | CollectionReference | string;
  seconds?: number;
  result: Omit<SearchResult, "duration" | "reference">;
};

export class TrackCatalog {
  private music = new YTMusic();
  // Share the public search, never a listener's single-use selection.
  private searches = new Map<
    string,
    { expiresAt: number; results: Promise<Found[]> }
  >();
  private references = new Map<
    string,
    TrackMetadata | CollectionReference | string
  >();
  private proxy?: PublicNetworkProxy;
  private tokens?: PoTokenServer;
  private cookies?: YouTubeCookies;
  private activePreparations = 0;
  // A selection may be abandoned without ever reaching preparation.
  private directFiles = new Map<
    string,
    {
      path: string;
      tags: EmbeddedMetadata;
      timer: ReturnType<typeof setTimeout>;
    }
  >();
  private probingFiles = 0;
  private preparingAudio = new Map<string, Preparation>();
  private extractions = new Map<
    string,
    { info?: string; expiresAt: number; video: boolean; track?: TrackMetadata }
  >();
  private cache: MediaCache;
  private videoCache: MediaCache;
  /** Where streamed videos' sound and cache downloads are fetched to. */
  private videoStaging: string;
  // Where songs are downloaded to warm the media cache, and then dropped.
  private warmingDirectory = "data/media/warming";
  /** Loudness being measured, by source, so each is measured once. */
  private measuring = new Map<string, Promise<number | undefined>>();
  /** Streamed videos downloading into the video cache, by cache key. */
  private caching = new Map<string, Promise<void>>();
  private cachingQueue: Promise<unknown> = Promise.resolve();
  private levelingWait = levelingWaitMs;
  /** Stops background work, which no session waits on, at shutdown. */
  private closing = new AbortController();
  private preparationQueue: Preparation[] = [];
  /** How many preparations have been queued, for first come first served. */
  private preparationsQueued = 0;
  /**
   * When each session's directory was last given a slot, so sessions whose
   * tracks are as urgent take turns.
   */
  private served = new Map<string, number>();
  private slotsGiven = 0;

  constructor(
    private limits: {
      durationSeconds: number;
      downloadBytes: number;
      loudnessNormalization?: boolean;
      preparationConcurrency?: number;
      mediaCacheBytes?: number;
      mediaCacheMaxAgeDays?: number;
      mediaCacheDirectory?: string;
      video?: VideoLimits;
      videoCacheDirectory?: string;
      /** Where yt-dlp keeps what it caches between runs. */
      extractorCacheDirectory?: string;
      /** BgUtils' `server` directory, to run its token server from. */
      potServerHome?: string;
      /** A YouTube account's cookies, to sign yt-dlp in with. */
      youtubeCookiesFile?: string;
    },
    private loudness?: LoudnessStore,
    private relay?: StreamRelay,
  ) {
    this.cache = new MediaCache(
      limits.mediaCacheDirectory ?? "data/cache/media",
      {
        maxBytes: limits.mediaCacheBytes ?? 0,
        maxAgeMs: (limits.mediaCacheMaxAgeDays ?? 0) * 86_400_000,
      },
    );
    const videoCacheDirectory =
      limits.videoCacheDirectory ?? "data/cache/video";
    this.videoStaging = `${videoCacheDirectory}-staging`;
    this.videoCache = new MediaCache(
      videoCacheDirectory,
      {
        maxBytes: this.video.cacheBytes,
        maxAgeMs: (limits.mediaCacheMaxAgeDays ?? 0) * 86_400_000,
      },
      "mkv",
    );
    if (limits.potServerHome)
      this.tokens = new PoTokenServer(limits.potServerHome);
    if (limits.youtubeCookiesFile)
      this.cookies = new YouTubeCookies(limits.youtubeCookiesFile);
  }

  /** What video mode allows. */
  get video() {
    return this.limits.video ?? defaultVideoLimits;
  }

  async initialize() {
    const startedAt = Date.now();
    log.info({ event: "initialization_started" }, "Initializing track catalog");
    // A step that fails ends YouTube Music's wait for the network with it.
    const failing = new AbortController();
    const fail = (error: unknown) => {
      failing.abort(error);
      throw error;
    };
    // None of these wait on another, so they run at once.
    const steps = await Promise.allSettled([
      this.cache
        .initialize()
        .catch((error) =>
          log.warn(
            { event: "media_cache_initialization_failed", err: error },
            "Preparing tracks without reading the media cache",
          ),
        ),
      this.videoCache
        .initialize()
        .catch((error) =>
          log.warn(
            { event: "video_cache_initialization_failed", err: error },
            "Preparing videos without reading the video cache",
          ),
        ),
      // What a restart interrupted is never finished.
      rm(this.videoStaging, { recursive: true, force: true }).catch(fail),
      rm(this.warmingDirectory, { recursive: true, force: true }).catch(fail),
      PublicNetworkProxy.start()
        .then((proxy) => {
          this.proxy = proxy;
          // Extractions run without tokens until the server is up.
          this.tokens?.start();
        })
        .catch(fail),
      this.cookies?.initialize().catch(fail),
      // YouTube Music's configuration is fetched once, so a start before the
      // network is up waits for it rather than failing.
      retryTransient(
        "youtube_music_initialize",
        () => this.music.initialize(),
        {
          signal: AbortSignal.any([failing.signal, this.closing.signal]),
        },
      ),
    ]);
    try {
      const failed = steps.find((step) => step.status === "rejected");
      if (failed) throw failed.reason;
      log.info(
        { event: "initialized", durationMs: Date.now() - startedAt },
        "Track catalog initialized",
      );
    } catch (error) {
      await this.close();
      throw error;
    }
  }

  async close() {
    this.closing.abort();
    await Promise.all(
      [...this.directFiles.keys()].map((url) => this.discardDirect(url)),
    );
    await this.tokens?.close();
    await this.proxy?.close();
    this.proxy = undefined;
    log.info({ event: "closed" }, "Track catalog closed");
  }

  /** Search results or a link's options, as the add dialog's dropdown. */
  async suggestions(
    query: string,
    allowed = { songs: true, bulk: false },
    video = false,
  ) {
    const found = await this.find(query, allowed, video);
    return found.map((item) => option(item.label, this.remember(item.value)));
  }

  /**
   * The same results for the AI agent: whole names and how long each runs
   * rather than a dropdown's labels, leaving out anything too long to add.
   */
  async searchResults(
    query: string,
    allowed = { songs: true, bulk: false },
    video = false,
  ): Promise<SearchResult[]> {
    const limit = video
      ? this.video.durationSeconds
      : this.limits.durationSeconds;
    const found = await this.find(query, allowed, video, limit);
    return found.map(({ value, seconds, result }) => ({
      ...result,
      ...(seconds ? { duration: formatClock(seconds) } : {}),
      reference: this.remember(value),
    }));
  }

  private async find(
    query: string,
    allowed: { songs: boolean; bulk: boolean },
    video: boolean,
    limit?: number,
  ) {
    // Links may be private and must pass the public network check every time.
    if (parseHttpUrl(query)) return this.lookup(query, allowed, video, limit);
    const key = JSON.stringify([
      query.trim().toLowerCase(),
      allowed.songs,
      allowed.bulk,
      video,
      limit,
    ]);
    const hit = this.searches.get(key);
    if (hit && hit.expiresAt > Date.now()) return hit.results;
    const results = this.lookup(query, allowed, video, limit);
    this.searches.delete(key);
    this.searches.set(key, { results, expiresAt: Date.now() + 60_000 });
    for (const [name, item] of this.searches)
      if (this.searches.size > 100 || item.expiresAt <= Date.now())
        this.searches.delete(name);
    try {
      return await results;
    } catch (error) {
      if (this.searches.get(key)?.results === results)
        this.searches.delete(key);
      throw error;
    }
  }

  /** Filter before cutting each group to length, so other matches can fill it. */
  private async lookup(
    query: string,
    allowed: { songs: boolean; bulk: boolean },
    video: boolean,
    limit?: number,
  ): Promise<Found[]> {
    const keep = ({ seconds }: Found) =>
      limit === undefined || !seconds || seconds <= limit;
    const startedAt = Date.now();
    const completed = (
      inputType: string,
      groups: [items: Found[], length: number][],
      extra = {},
    ) => {
      const found = groups.flatMap(([items, length]) =>
        items.filter(keep).slice(0, length),
      );
      log.debug(
        {
          event: "suggestions_completed",
          inputType,
          count: found.length,
          ...extra,
          durationMs: Date.now() - startedAt,
        },
        "Track suggestions completed",
      );
      return found;
    };
    const url = parseHttpUrl(query);
    if (!url && video) {
      const videos = allowed.songs ? await this.searchVideos(query) : [];
      return completed(
        "video_search",
        [
          [
            videos.map((track) => {
              // The length and channel stay; a long title gives way, at a word.
              const suffix = ` — ${track.artist}${track.duration ? ` · ${formatClock(track.duration)}` : ""}`;
              return {
                label: `${shorten(track.title, Math.max(20, 75 - [...suffix].length))}${suffix}`,
                value: track,
                seconds: track.duration,
                result: {
                  kind: "video",
                  title: track.title,
                  artist: track.artist,
                },
              };
            }),
            8,
          ],
        ],
        { songsAllowed: allowed.songs },
      );
    }
    if (!url) {
      const [songs, albums] = await Promise.all([
        allowed.songs ? this.music.searchSongs(query) : [],
        allowed.bulk ? this.music.searchAlbums(query) : [],
      ]);
      return completed(
        "search",
        [
          [
            songs.map((song) => {
              const track = songMetadata(song);
              return {
                label: `${song.name} — ${song.artist.name}${song.album ? ` · ${song.album.name}` : ""}`,
                value: track,
                seconds: track.duration,
                result: {
                  kind: "song",
                  title: song.name,
                  artist: song.artist.name,
                  ...(song.album ? { album: song.album.name } : {}),
                },
              };
            }),
            5,
          ],
          [
            albums.map((album) => ({
              label: `Add album: ${album.name} — ${album.artist.name}`,
              value: { type: "album", id: album.albumId },
              result: {
                kind: "album",
                title: album.name,
                artist: album.artist.name,
              },
            })),
            5,
          ],
        ],
        { songsAllowed: allowed.songs, bulkAllowed: allowed.bulk },
      );
    }
    await assertPublicUrl(url);
    const link = (href: string): Found => ({
      label: `Link: ${href}`,
      value: href,
      result: { kind: "link", title: href },
    });
    const share = navidromeShare(url);
    if (share) {
      const href = share.pageUrl.href;
      return completed("navidrome_share_url", [
        [
          [
            ...(allowed.songs ? [link(href)] : []),
            ...(allowed.bulk
              ? [
                  {
                    label: `Add share: ${href}`,
                    value: { type: "navidrome-share", url: href } as const,
                    result: { kind: "share", title: href } as const,
                  },
                ]
              : []),
          ],
          Infinity,
        ],
      ]);
    }
    const id = youtubePlaylistId(url);
    const playlist: Found[] =
      id && allowed.bulk
        ? [
            {
              label: `Add playlist: ${url.href}`,
              value: { type: "playlist", id, url: url.href },
              result: { kind: "playlist", title: url.href },
            },
          ]
        : [];
    if (!allowed.songs || url.pathname.replace(/\/$/, "") === "/playlist")
      return completed("playlist_url", [[playlist, Infinity]]);
    return completed("url", [[[link(url.href), ...playlist], Infinity]]);
  }

  /**
   * The track or tracks a search result or link stands for. In video mode,
   * links are checked against the video limits instead of the song ones.
   */
  async resolve(
    reference: string,
    video = false,
  ): Promise<TrackMetadata | TrackMetadata[]> {
    const stored = this.references.get(reference);
    if (!stored) throw new TrackError("Track selection expired; search again");
    const resolved = await this.resolveStored(stored, video);
    this.references.delete(reference);
    return resolved;
  }

  private async resolveStored(
    stored: TrackMetadata | CollectionReference | string,
    video = false,
  ) {
    if (typeof stored === "object" && "type" in stored)
      return this.resolveCollection(stored.type, async () =>
        stored.type === "album"
          ? (await this.music.getAlbum(stored.id)).songs.map((song) =>
              songMetadata(song),
            )
          : stored.type === "navidrome-share"
            ? this.resolveNavidromeShare(stored.url)
            : (await this.music.getPlaylistVideos(stored.id)).map((song) =>
                songMetadata(song, stored.url),
              ),
      );
    if (typeof stored !== "string") {
      this.validate(stored, video);
      return stored;
    }
    if (!navidromeShare(parseHttpUrl(stored)))
      return this.resolveUrl(stored, video);
    const tracks = await this.resolveCollection("navidrome-share", () =>
      this.resolveNavidromeShare(stored),
    );
    return tracks.length === 1 ? tracks[0]! : tracks;
  }

  private async resolveCollection(
    collectionType: CollectionReference["type"],
    load: () => Promise<TrackMetadata[]>,
  ) {
    const startedAt = Date.now();
    const tracks = await load();
    if (!tracks.length)
      throw new TrackError("That album or playlist has no playable songs");
    for (const track of tracks) this.validate(track);
    log.info(
      {
        event: "collection_resolved",
        collectionType,
        count: tracks.length,
        durationMs: Date.now() - startedAt,
      },
      "Track collection resolved",
    );
    return tracks;
  }

  async resolveUrl(
    input: string,
    video = false,
    signal?: AbortSignal,
  ): Promise<TrackMetadata> {
    const startedAt = Date.now();
    const url = parseHttpUrl(input);
    if (!url)
      throw new TrackError("Only absolute HTTP or HTTPS URLs are supported");
    // Jellyfin plays from a linked server, which the add dialog sets up.
    if (isJellyfinStreamLink(url.href))
      throw new TrackError(
        "That link has a Jellyfin sign-in in it, so HuddleFM won’t play it",
      );
    if (parseJellyfinLink(url.href))
      throw new TrackError(
        "Paste Jellyfin links into Add to queue, which links your server",
      );
    // An exact replay of an already checked local file needs no network
    // lookup. A miss at preparation time still goes through the public proxy.
    const previous = this.extractions.get(url.href);
    if (
      !video &&
      previous?.track &&
      !previous.video &&
      previous.track.canonicalUrl === url.href &&
      !navidromeShare(url) &&
      previous.expiresAt > Date.now() &&
      (this.cache.has(this.cacheKey(previous.track)) ||
        this.directFiles.has(url.href))
    ) {
      return urlResolved(
        { ...previous.track, sourceInput: url.href },
        startedAt,
      );
    }
    const extension =
      !video && !youtubeUrl(url.href) && directAudioExtension(url);
    if (extension && this.proxy) await this.proxy.checkAudioLink(url);
    else await assertPublicUrl(url);
    if (navidromeShare(url)) {
      const tracks = await this.resolveNavidromeShare(url.href);
      if (!tracks.length)
        throw new TrackError("That album or playlist has no playable songs");
      if (tracks.length > 1)
        throw new TrackError("Playlists are not supported");
      this.validate(tracks[0]!, video);
      return urlResolved(tracks[0]!, startedAt);
    }
    // Plain audio files can identify themselves. Keep the bytes we probed
    // so the player doesn't have to fetch the same file a second time.
    if (extension && this.proxy) {
      const file = await this.probeDirect(url, extension, signal);
      if (file) {
        this.rememberExtraction(url.href, undefined, false, file);
        return urlResolved(file, startedAt);
      }
    }
    const metadata = await this.extractJson(
      [
        "--dump-single-json",
        "--skip-download",
        "--no-playlist",
        // Match the format the download takes, so the size check measures
        // what will actually be fetched: the audio stream for a song, and the
        // capped video and its audio in video mode.
        "--format",
        video ? this.videoFormat() : "bestaudio/best",
        "--socket-timeout",
        "10",
        "--",
        url.href,
      ],
      signal,
    );
    if (metadata._type === "playlist" || metadata.entries)
      throw new TrackError("Playlists are not supported");
    if (metadata.live_status === "is_upcoming")
      throw new TrackError("Track has not been released yet");
    const live = Boolean(
      metadata.is_live || metadata.live_status === "is_live",
    );
    restrictedVideo(metadata);
    if (
      !live &&
      (metadata.filesize ?? metadata.filesize_approx ?? 0) >
        (video ? this.video.downloadBytes : this.limits.downloadBytes)
    )
      throw new TrackError(
        video
          ? "That video is too big to download"
          : "Track exceeds the download limit",
      );
    const canonicalUrl = metadata.webpage_url ?? url.href;
    await assertPublicUrl(new URL(canonicalUrl));
    const kind = metadataKind(metadata);
    // A page names itself as it likes, at any length.
    const channel = clampName(
      String(metadata.channel ?? metadata.uploader ?? "Unknown artist"),
    );
    // yt-dlp dates a live stream's title; the full title has no date.
    const title = clampName(
      String(
        (live ? metadata.fulltitle : undefined) ?? metadata.title ?? "Untitled",
      ),
    );
    let track: TrackMetadata = {
      sourceInput: url.href,
      canonicalUrl,
      sourceId: String(metadata.id),
      title: kind === "video" ? cleanVideoTitle(title, channel) : title,
      artist: clampName(
        String(metadata.artist ?? metadata.uploader ?? "Unknown artist"),
      ),
      album: metadata.album ? clampName(String(metadata.album)) : undefined,
      duration:
        metadata.duration && !live ? Number(metadata.duration) : undefined,
      artwork: await publicArtworkUrl(metadata.thumbnail),
      kind,
      ...(live ? { live: true } : {}),
    };
    // Direct files and other generic sources often only expose the filename
    // through yt-dlp; prefer embedded tags when the extractor metadata is thin.
    if (shouldProbeEmbeddedMetadata(track, metadata.extractor))
      track = applyEmbeddedMetadata(
        track,
        await probeEmbeddedMetadata(canonicalUrl, signal, this.proxyUrl),
      );
    this.validate(track, video);
    // The extraction is only reused for the download or stream whose format
    // it was made in, and a live stream is extracted as it starts.
    if (!live) this.rememberExtraction(canonicalUrl, metadata, video, track);
    return urlResolved(track, startedAt);
  }

  async upNextIds(videoId: string) {
    return (await this.upNextTracks(videoId)).map((track) => track.sourceId);
  }

  // ytmusic-api's up-next rows have changed shape between versions: before
  // 6.0 `artists` was a plain string, `duration` "m:ss", and there was a
  // single `thumbnail`; since 6.0 they are song results, with a `name` in
  // place of `title`. Accept every shape seen so far.
  async upNextTracks(videoId: string): Promise<TrackMetadata[]> {
    const results: unknown = await this.music.getUpNexts(videoId);
    return asArray(results).flatMap((row) => {
      const {
        videoId: id,
        title,
        name,
        artists,
        artist,
        duration,
        thumbnail,
        thumbnails,
      } = record(row);
      if (typeof id !== "string" || !isYoutubeVideoId(id)) return [];
      return [
        youtubeMusicTrack(id, {
          title: asString(title) ?? asString(name) ?? "Untitled",
          artist: artistName(artists) ?? artistName(artist) ?? "Unknown artist",
          duration: parseDuration(duration),
          artwork: artworkUrl(thumbnailUrl(thumbnails) ?? asString(thumbnail)),
        }),
      ];
    });
  }

  async searchSong(title: string, artist: string) {
    const query = `${title} ${artist}`.trim();
    if (!query) return;
    const songs = await this.music.searchSongs(query);
    if (!Array.isArray(songs) || !songs.length) return;
    // A song YouTube Music does not have still returns results, just other
    // songs, so one is only taken when it is recognisably the one asked for:
    // by its artist, or, when the two credit the artist in different scripts
    // ("照井順政", "Yoshimasa Terui"), by its title.
    const wantedTitle = normalizeToken(coreTitle(title));
    const match =
      songs.find((song) => sameArtist(song.artist?.name ?? "", artist)) ??
      songs.find(
        (song) =>
          wantedTitle &&
          latinScript.test(song.artist?.name ?? "") !==
            latinScript.test(artist) &&
          normalizeToken(coreTitle(song.name ?? "")) === wantedTitle,
      );
    if (!match?.videoId || !isYoutubeVideoId(match.videoId)) return;
    return songMetadata(match);
  }

  // What YouTube Music is promoting on its signed-out home page right now:
  // the quick picks plus one of the featured hits playlists, chosen at
  // random. For a session with no history to seed from.
  async popularTracks(): Promise<TrackMetadata[]> {
    const startedAt = Date.now();
    const sections: unknown = await this.music.getHomeSections();
    const rows = asArray(sections).flatMap((section) =>
      asArray(record(section).contents),
    );
    const songs = rows.flatMap(homeSongMetadata);
    const playlists = rows.flatMap((row) => {
      const { type, name, playlistId } = record(row);
      // Only YouTube Music's own editorial playlists browse without an
      // account; user and chart playlists (PL…, OLAK…) return 400.
      return type === "PLAYLIST" &&
        typeof playlistId === "string" &&
        playlistId.startsWith("RDCLAK")
        ? [{ name: asString(name) ?? "", playlistId }]
        : [];
    });
    const hits = playlists.filter((playlist) =>
      /hits|top|trending|popular|bangers/i.test(playlist.name),
    );
    const pick = (list: typeof playlists) =>
      list[Math.floor(Math.random() * list.length)];
    const playlist = pick(hits.length ? hits : playlists);
    const videos: unknown = playlist
      ? await this.music
          .getPlaylistVideos(`VL${playlist.playlistId}`)
          .catch((error) => {
            log.warn(
              { event: "popular_playlist_failed", playlist, err: error },
              "Could not read featured playlist",
            );
            return [];
          })
      : [];
    const tracks = [
      ...songs,
      ...(Array.isArray(videos) ? videos : []).flatMap((row) =>
        homeSongMetadata(row),
      ),
    ].filter(
      (track, index, all) =>
        all.findIndex((other) => other.sourceId === track.sourceId) === index,
    );
    log.info(
      {
        event: "popular_tracks_loaded",
        quickPicks: songs.length,
        playlist: playlist?.name,
        count: tracks.length,
        durationMs: Date.now() - startedAt,
      },
      "Popular tracks loaded",
    );
    return tracks;
  }

  resolveVideoId(videoId: string, signal?: AbortSignal) {
    if (!isYoutubeVideoId(videoId))
      throw new Error("Invalid YouTube Music video ID");
    return this.resolveUrl(
      `https://music.youtube.com/watch?v=${videoId}`,
      false,
      signal,
    );
  }

  /**
   * Turns down a song autoplay found by searching before it is queued, so
   * nobody sees it come and go: one longer than the limit by what the search
   * said, and a YouTube song not cached yet that yt-dlp refuses, such as an
   * unavailable, age-restricted or members-only one. The extraction is kept
   * for the download that follows, so it isn't made twice.
   */
  async checkPlayable(track: TrackMetadata, signal?: AbortSignal) {
    this.validate(track);
    if (
      track.live ||
      !isYoutubeVideoId(track.sourceId) ||
      !youtubeUrl(track.canonicalUrl) ||
      this.cache.has(this.cacheKey(track)) ||
      this.reusableExtraction(track.canonicalUrl)
    )
      return;
    let resolved: TrackMetadata;
    try {
      resolved = await this.resolveUrl(track.canonicalUrl, false, signal);
    } catch (error) {
      // The download tries a 403 again with the embedded player, which often
      // gets through, so the pick is left to it.
      if (
        (trackFailureDetail(error) ?? String(error)).includes("HTTP Error 403")
      )
        return;
      throw error;
    }
    // A search result does not say it is live, and the download that follows
    // would fetch a stream with no end as if it were a file. Not a lasting
    // failure: once the stream ends, its recording plays.
    if (resolved.live) throw new TrackError("That video is live right now");
    // yt-dlp gives the video its own URL, and the download looks the
    // extraction up by the song's. It stays under both, for anyone adding
    // the video by yt-dlp's URL meanwhile.
    const extraction = this.extractions.get(resolved.canonicalUrl);
    if (extraction && resolved.canonicalUrl !== track.canonicalUrl)
      this.extractions.set(track.canonicalUrl, extraction);
  }

  /**
   * Videos on YouTube itself rather than YouTube Music, for video mode,
   * through the web player's search. YouTube Music's video search stands in
   * if that fails.
   */
  async searchVideos(query: string): Promise<TrackMetadata[]> {
    try {
      const response = await fetch(
        "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
        {
          method: "POST",
          proxy: this.proxyUrl,
          headers: { "content-type": "application/json" },
          body: JSON.stringify({
            context: {
              client: {
                clientName: "WEB",
                clientVersion: "2.20250101.00.00",
                hl: "en",
                gl: "US",
              },
            },
            query,
            // Videos only: no channels, playlists or shorts shelves.
            params: "EgIQAQ==",
          }),
          signal: timeoutSignal("youtube.search", 2_500),
        },
      );
      if (!response.ok)
        throw new Error(`YouTube search HTTP ${response.status}`);
      const videos = parseYouTubeSearch(await response.json());
      return videos.map((video) => ({
        sourceInput: `https://www.youtube.com/watch?v=${video.videoId}`,
        canonicalUrl: `https://www.youtube.com/watch?v=${video.videoId}`,
        sourceId: video.videoId,
        title: video.title,
        artist: video.channel,
        duration: video.duration,
        artwork: video.thumbnail,
        kind: "video" as const,
      }));
    } catch (error) {
      log.warn(
        { event: "video_search_failed", err: error },
        "YouTube search failed; searching YouTube Music videos instead",
      );
      const videos = await this.music.searchVideos(query);
      return videos.map((video) => ({
        sourceInput: `https://www.youtube.com/watch?v=${video.videoId}`,
        canonicalUrl: `https://www.youtube.com/watch?v=${video.videoId}`,
        sourceId: video.videoId,
        title: cleanVideoTitle(video.name, video.artist.name),
        artist: clampName(video.artist.name),
        duration: video.duration ?? undefined,
        artwork: artworkUrl(video.thumbnails.at(-1)?.url),
        kind: "video" as const,
      }));
    }
  }

  /**
   * What YouTube would play after a video, for video mode's autoplay: its
   * related videos from the web player's watch-next, in its order, leaving
   * out any too long for video mode.
   */
  async relatedVideos(videoId: string): Promise<TrackMetadata[]> {
    if (!isYoutubeVideoId(videoId)) return [];
    const response = await fetch(
      "https://www.youtube.com/youtubei/v1/next?prettyPrint=false",
      {
        method: "POST",
        proxy: this.proxyUrl,
        headers: { "content-type": "application/json" },
        body: JSON.stringify({
          context: {
            client: {
              clientName: "WEB",
              clientVersion: "2.20250101.00.00",
              hl: "en",
              gl: "US",
            },
          },
          videoId,
        }),
        signal: timeoutSignal("youtube.next", 5_000),
      },
    );
    if (!response.ok)
      throw new Error(`YouTube watch-next HTTP ${response.status}`);
    return parseYouTubeNext(await response.json())
      .filter(
        (video) =>
          video.videoId !== videoId &&
          (!video.duration || video.duration <= this.video.durationSeconds),
      )
      .map((video) => ({
        sourceInput: `https://www.youtube.com/watch?v=${video.videoId}`,
        canonicalUrl: `https://www.youtube.com/watch?v=${video.videoId}`,
        sourceId: video.videoId,
        title: video.title,
        artist: video.channel,
        duration: video.duration,
        artwork: video.thumbnail,
        kind: "video" as const,
      }));
  }

  /**
   * The official video for a song from YouTube Music, if one surely is: see
   * musicVideoMatch. Anything less leaves the song as audio.
   */
  async findMusicVideo(track: TrackMetadata) {
    try {
      const videos = await this.music.searchVideos(
        `${coreTitle(track.title)} ${firstArtist(track.artist)}`,
      );
      const match = musicVideoMatch(
        track,
        videos.map((video) => ({
          videoId: video.videoId,
          title: video.name,
          artist: video.artist.name,
          duration: video.duration ?? undefined,
        })),
      );
      log.info(
        {
          event: "music_video_lookup",
          sourceId: track.sourceId,
          match: match?.videoId,
          candidates: videos.length,
        },
        match ? "Found the song's music video" : "No music video for the song",
      );
      return match;
    } catch (error) {
      log.warn(
        {
          event: "music_video_lookup_failed",
          sourceId: track.sourceId,
          err: error,
        },
        "Could not look for the song's music video",
      );
      return undefined;
    }
  }

  private async resolveNavidromeShare(input: string) {
    const startedAt = Date.now();
    const url = parseHttpUrl(input);
    const share = navidromeShare(url);
    if (!url || !share)
      throw new TrackError("Only absolute HTTP or HTTPS URLs are supported");
    await assertPublicUrl(share.pageUrl);
    const response = await fetch(share.pageUrl.href, {
      proxy: this.proxyUrl,
      headers: {
        accept: "text/html,application/xhtml+xml",
        "user-agent": "HuddleFM",
      },
      signal: timeoutSignal("navidrome.share", 15_000),
    });
    if (response.status === 404 || response.status === 410)
      throw new TrackError("Track is not available");
    if (!response.ok)
      throw new TrackError("That link is not supported", {
        detail: `Navidrome share HTTP ${response.status}`,
      });
    const declared = Number(response.headers.get("content-length") ?? 0);
    if (declared > 2_000_000)
      throw new TrackError("That link is not supported", {
        detail: "Navidrome share page is too large",
      });
    const html = await readLimited(response, 2_000_000);
    const info = parseNavidromeShareInfo(html);
    if (!info?.tracks.length)
      throw new TrackError("That album or playlist has no playable songs");
    const tracks: TrackMetadata[] = [];
    for (const track of info.tracks) {
      const stream = share.streamUrl(track.id);
      await assertPublicUrl(stream);
      const tokenHash = new Bun.CryptoHasher("sha256")
        .update(track.id)
        .digest("hex")
        .slice(0, 16);
      tracks.push({
        sourceInput: share.pageUrl.href,
        canonicalUrl: stream.href,
        sourceId: `navidrome:${share.id}:${tokenHash}`,
        title: track.title?.trim() || "Untitled",
        artist: track.artist?.trim() || "Unknown artist",
        album: track.album?.trim() || undefined,
        duration:
          track.duration && Number.isFinite(track.duration)
            ? track.duration
            : undefined,
        // No artwork: the cover's URL holds the token that streams the
        // track, and artwork is shown in Slack. It is saved for the card
        // when the track is prepared; see navidromeCover.
        kind: "song",
      });
    }
    if (!tracks.length)
      throw new TrackError("That album or playlist has no playable songs");
    log.info(
      {
        event: "navidrome_share_resolved",
        shareId: share.id,
        count: tracks.length,
        durationMs: Date.now() - startedAt,
      },
      "Navidrome share resolved",
    );
    return tracks;
  }

  private validate(track: TrackMetadata, video = false) {
    if (!track.duration) return;
    if (video && track.duration > this.video.durationSeconds)
      throw new TrackError(
        `That video is longer than ${formatLimit(this.video.durationSeconds)}, the limit on this server`,
      );
    if (!video && track.duration > this.limits.durationSeconds)
      throw new TrackTooLongError(
        `That track is ${formatClock(track.duration)} long, more than ${formatLimit(this.limits.durationSeconds)}, the limit on this server`,
      );
  }

  /** The longest a track may run, given the mode it is prepared in. */
  private durationLimit(video: boolean) {
    return video
      ? Math.max(this.limits.durationSeconds, this.video.durationSeconds)
      : this.limits.durationSeconds;
  }

  /**
   * yt-dlp's format for video mode: H.264 when there is one, being the
   * cheapest to decode, within the size and rate limits, with the best audio.
   */
  private videoFormat() {
    const { maxHeight, maxFps } = this.video;
    // A direct file does not say how big it is, so unknown sizes pass.
    const within = `[height<=?${maxHeight}][fps<=?${maxFps}]`;
    return [
      `bv*${within}[vcodec^=avc1]+ba`,
      `bv*${within}+ba`,
      `b${within}`,
      `bv*[height<=?${maxHeight}]+ba`,
      `b[height<=?${maxHeight}]`,
      // Nothing small enough: the smallest there is.
      "wv*+ba",
      "w",
    ].join("/");
  }

  /**
   * Downloads a song into the media cache before anyone asks for it, so it is
   * only linked into place when they do. No copy is kept anywhere else, and
   * without a cache it does nothing. Says whether the song is cached now: a
   * download the cache turned down still checked that it plays.
   */
  async warm(
    track: TrackMetadata,
    signal?: AbortSignal,
    priority: PreparationPriority = warmingPriority,
  ) {
    const key = this.cacheKey(track);
    if (!this.cache.enabled) return false;
    if (this.cache.has(key)) return true;
    const directory = `${this.warmingDirectory}/${crypto.randomUUID()}`;
    try {
      await this.prepare(track, directory, "warm", signal, priority);
    } finally {
      forgetPreparedMedia(directory);
      await rm(directory, { recursive: true, force: true });
    }
    return this.cache.has(key);
  }

  /**
   * Prepares a track's audio. `video` says it is for video mode, where songs
   * may run as long as videos.
   */
  async prepare(
    track: TrackMetadata,
    directory: string,
    entryId: string,
    signal?: AbortSignal,
    priority: PreparationPriority = 0,
    video = false,
  ) {
    // A cached track is only linked into place, so it skips the queue that
    // holds back downloads.
    const cacheKey = this.cache.enabled ? this.cacheKey(track) : undefined;
    const restore = () =>
      this.restoreCached(track, directory, entryId, signal, video);
    if (cacheKey && this.cache.has(cacheKey)) {
      const cached = await restore();
      if (cached) return cached;
    }
    return this.queuePreparation(
      priority,
      entryId,
      track,
      async () => {
        // Another session may have filled the cache while this one waited.
        // Restore into our own directory, with our own limits and cancellation.
        if (cacheKey && this.cache.has(cacheKey)) {
          const cached = await restore();
          if (cached) return cached;
        }
        return this.download(track, directory, entryId, signal, video);
      },
      { group: directory, signal, cacheKey },
    );
  }

  /**
   * Prepares a track for video mode: a video as it is, a song as its
   * official video when one surely exists, and anything else, or anything
   * whose video turns out not to be there, as audio.
   */
  async prepareVideo(
    track: TrackMetadata,
    directory: string,
    entryId: string,
    signal?: AbortSignal,
    priority: PreparationPriority = 0,
    /** The track's audio, already prepared, to fall back on as it is. */
    preparedAudio?: { filePath: string; gainDb?: number },
    /** Whether YouTube may stream it, rather than download it first. */
    stream = true,
  ): Promise<PreparedMedia> {
    const audio = async (): Promise<PreparedMedia> => {
      const kept =
        preparedAudio && (await Bun.file(preparedAudio.filePath).exists());
      const filePath = kept
        ? preparedAudio.filePath
        : await this.prepare(track, directory, entryId, signal, priority, true);
      // The gain the kept file played at before, or the one a new file was
      // prepared with, which can differ even at the same path.
      const gainDb = kept ? preparedAudio.gainDb : this.gain(filePath);
      return {
        filePath,
        form: "audio",
        ...(gainDb === undefined ? {} : { gainDb }),
      };
    };
    let source: { url: string; sourceId: string; form: MediaForm } | undefined;
    if (trackKind(track) === "video")
      source = {
        url: track.canonicalUrl,
        sourceId: track.sourceId,
        form: "video",
      };
    else if (
      isYoutubeVideoId(track.sourceId) &&
      youtubeUrl(track.canonicalUrl)
    ) {
      const match = await this.findMusicVideo(track);
      if (signal?.aborted) throw new TrackError("Track preparation cancelled");
      if (match)
        source = {
          url: `https://www.youtube.com/watch?v=${match.videoId}`,
          sourceId: match.videoId,
          form: "music_video",
        };
    }
    if (!source) return audio();
    const key = this.videoCacheKey(source);
    // Extracting and measuring wait their turn with other preparations. A
    // measurement others may share is not cancelled with this track.
    const queued =
      <T>(work: () => Promise<T>, cancel?: AbortSignal) =>
      () =>
        this.queuePreparation(priority, entryId, track, work, {
          group: directory,
          signal: cancel,
        });
    if (this.videoCache.enabled) {
      const cached = await this.restoreVideo(key, directory, entryId, signal);
      if (cached)
        return {
          filePath: cached,
          form: source.form,
          ...(await this.level(
            source,
            queued(() => measureLoudness(cached)),
          )),
        };
    }
    try {
      // YouTube plays as it arrives, which a long video would otherwise
      // keep everyone waiting for.
      if (stream && streamable(source))
        return await this.streamVideo(
          source,
          key,
          directory,
          entryId,
          queued,
          signal,
        );
      const filePath = await this.queuePreparation(
        priority,
        entryId,
        track,
        () => this.downloadVideo(source, key, directory, entryId, signal),
        { group: directory, signal },
      );
      return {
        filePath,
        form: source.form,
        ...(await this.level(
          source,
          queued(() => measureLoudness(filePath)),
        )),
      };
    } catch (error) {
      if (signal?.aborted) throw error;
      // What video mode refuses stays refused; anything else that stops the
      // picture leaves the sound, which a song's own video always does.
      const refused =
        error instanceof TrackError &&
        error.expected &&
        !(error instanceof NoVideoError);
      if (refused && source.form === "video") throw error;
      log.warn(
        {
          event: "video_fallback_to_audio",
          entryId,
          sourceId: source.sourceId,
          reason: error instanceof Error ? error.message : String(error),
        },
        "Preparing the track as audio instead of video",
      );
      const prepared = await audio();
      return error instanceof NoVideoError || source.form === "music_video"
        ? prepared
        : { ...prepared, fellBack: true };
    }
  }

  /**
   * The address a live stream plays from, picked for the mode: audio for
   * music, a single file with picture and sound for video mode. Streams are
   * played as they arrive, through the public network proxy, and never
   * downloaded or cached.
   */
  async prepareLive(
    track: TrackMetadata,
    video: boolean,
    signal?: AbortSignal,
  ): Promise<PreparedMedia> {
    const startedAt = Date.now();
    if (signal?.aborted) throw new TrackError("Track preparation cancelled");
    const { maxHeight, maxFps } = this.video;
    const within = `[height<=?${maxHeight}][fps<=?${maxFps}]`;
    const format = video
      ? // YouTube serves a stream's picture and sound apart, where other
        // sites mostly send them together. The sound alone, with the card,
        // is the last resort.
        [
          `b${within}`,
          `bv*${within}+ba`,
          `b[height<=?${maxHeight}]`,
          `bv*[height<=?${maxHeight}]+ba`,
          "w",
          "ba",
        ].join("/")
      : // Live sites rarely have audio on its own; a small picture with the
        // sound costs least.
        "ba/b[height<=?360]/w";
    const metadata = record(
      JSON.parse(
        (
          await this.extract(
            [
              "--dump-single-json",
              "--skip-download",
              "--no-playlist",
              "--format",
              format,
              "--socket-timeout",
              "10",
              "--",
              track.canonicalUrl,
            ],
            30_000,
            signal,
          )
        ).stdout,
      ),
    );
    if (!(metadata.is_live || metadata.live_status === "is_live"))
      throw new TrackError("That live stream has ended");
    restrictedVideo(metadata);
    const { url, videoUrl, headers, picture } = await streamAddresses(
      metadata,
      "That live stream can't be played",
    );
    log.info(
      {
        event: "live_stream_resolved",
        sourceId: track.sourceId,
        video,
        picture,
        durationMs: Date.now() - startedAt,
      },
      "Live stream resolved",
    );
    return {
      stream: { url, ...(videoUrl ? { videoUrl } : {}), live: true, headers },
      form: video && picture ? "video" : "audio",
    };
  }

  /**
   * Plays a YouTube video as it arrives, its picture and sound apart as
   * YouTube serves them, and downloads it into the video cache behind it
   * for the next time.
   */
  private async streamVideo(
    source: { url: string; sourceId: string; form: MediaForm },
    key: string,
    directory: string,
    entryId: string,
    queued: <T>(
      work: () => Promise<T>,
      cancel?: AbortSignal,
    ) => () => Promise<T>,
    signal?: AbortSignal,
  ): Promise<PreparedMedia> {
    const startedAt = Date.now();
    const metadata = await queued(
      () => this.extractVideo(source, signal),
      signal,
    )();
    const { url, videoUrl, headers } = await streamAddresses(
      metadata,
      "That video can't be played",
    );
    // Measured from the sound alone, which downloads in seconds.
    const leveled = this.level(
      source,
      queued(() => this.measureStreamed(metadata, source.sourceId)),
    );
    const captions = await this.fetchCaptions(metadata, entryId, signal);
    let subtitles: string | undefined;
    if (captions) {
      await mkdir(directory, { recursive: true });
      subtitles = `${directory}/${entryId}.stream.srt`;
      await writeFile(subtitles, captions);
    }
    const leveling = await leveled;
    if (signal?.aborted) throw new TrackError("Track preparation cancelled");
    // After the measurement, which would otherwise share the bandwidth.
    if (this.videoCache.enabled)
      this.cacheStreamed(source, key, leveling.leveling);
    // Through the relay, which fetches it in pieces, wherever it can be.
    const sound = this.relay?.register(url, headers);
    const picture = videoUrl && this.relay?.register(videoUrl, headers);
    const relayed = Boolean(sound && (!videoUrl || picture));
    log.info(
      {
        event: "video_stream_resolved",
        entryId,
        sourceId: source.sourceId,
        separate: Boolean(videoUrl),
        relayed,
        gainDb: leveling.gainDb,
        leveling: Boolean(leveling.leveling),
        durationMs: Date.now() - startedAt,
      },
      "Video stream resolved",
    );
    return {
      stream: {
        ...(relayed
          ? {
              url: sound!,
              ...(picture ? { videoUrl: picture } : {}),
              local: true,
            }
          : { url, ...(videoUrl ? { videoUrl } : {}), headers }),
        ...(subtitles ? { subtitles } : {}),
        ...(this.videoCache.enabled ? { cacheKey: key } : {}),
      },
      form: source.form,
      chapters: chaptersFrom(metadata),
      ...leveling,
    };
  }

  /**
   * Links a streamed video into place from the video cache, once its
   * download behind the stream has finished. Nothing when it is not in.
   */
  async cachedStream(stream: MediaStream, directory: string, entryId: string) {
    if (!stream.cacheKey || !this.videoCache.enabled) return;
    return this.restoreVideo(stream.cacheKey, directory, entryId);
  }

  /**
   * A video's gain: the one stored for it, or one measured now and waited
   * on briefly. One still being measured comes as `leveling` instead, for
   * the player to glide to when it arrives.
   */
  private async level(
    source: { url: string; sourceId: string },
    measure: () => Promise<number | undefined>,
  ): Promise<Pick<PreparedMedia, "gainDb" | "leveling">> {
    if (!this.limits.loudnessNormalization) return {};
    const leveling = this.measured(source, measure).then((lufs) =>
      lufs === undefined ? undefined : levelingGain(lufs),
    );
    const waited = await Promise.race([
      leveling,
      Bun.sleep(this.levelingWait).then(
        (): typeof stillMeasuring => stillMeasuring,
      ),
    ]);
    if (waited === stillMeasuring) return { leveling };
    return waited === undefined ? {} : { gainDb: waited };
  }

  /** A video's loudness, stored or measured once however many ask. */
  private measured(
    source: { url: string; sourceId: string },
    measure: () => Promise<number | undefined>,
  ) {
    const id = videoSourceId(source);
    const known = this.loudness?.loudness(id);
    if (known !== undefined) return Promise.resolve(known);
    let measuring = this.measuring.get(id);
    if (!measuring) {
      const startedAt = Date.now();
      measuring = measure()
        .then(
          (lufs) => {
            try {
              if (lufs !== undefined) this.loudness?.setLoudness(id, lufs);
            } catch (error) {
              // Only the next play is unlevelled for it.
              log.warn(
                {
                  event: "loudness_store_failed",
                  sourceId: source.sourceId,
                  err: error,
                },
                "Could not keep the video's loudness",
              );
            }
            log.info(
              {
                event: "loudness_measured",
                sourceId: source.sourceId,
                lufs,
                durationMs: Date.now() - startedAt,
              },
              "Video loudness measured",
            );
            return lufs;
          },
          (error) => {
            log.warn(
              {
                event: "loudness_measurement_failed",
                sourceId: source.sourceId,
                detail: trackFailureDetail(error),
                err: error,
              },
              "Playing the video without levelling it",
            );
            return undefined;
          },
        )
        .finally(() => this.measuring.delete(id));
      this.measuring.set(id, measuring);
    }
    return measuring;
  }

  /** Downloads a video's sound alone, from its extraction, to measure it. */
  private async measureStreamed(
    metadata: Record<string, unknown>,
    sourceId: string,
  ) {
    const directory = `${this.videoStaging}/${crypto.randomUUID()}`;
    try {
      await mkdir(directory, { recursive: true });
      const infoPath = `${directory}/extraction.json`;
      await writeFile(infoPath, JSON.stringify(metadata));
      const { stdout } = await this.extract(
        [
          "--load-info-json",
          infoPath,
          "--format",
          "ba/w",
          "--max-filesize",
          String(this.video.downloadBytes),
          "--print",
          "after_move:filepath",
          "--output",
          `${directory}/sound.%(ext)s`,
        ],
        300_000,
        this.closing.signal,
      );
      const filePath = stdout.trim().split("\n").at(-1);
      if (!filePath) throw new Error(`No sound downloaded for ${sourceId}`);
      return await measureLoudness(filePath, this.closing.signal);
    } finally {
      await rm(directory, { recursive: true, force: true });
    }
  }

  /**
   * Downloads a streamed video into the video cache, one at a time and
   * after `after`, so the next time it plays it plays from a file.
   */
  private cacheStreamed(
    source: { url: string; sourceId: string },
    key: string,
    after?: Promise<unknown>,
  ) {
    if (this.caching.has(key)) return;
    const id = crypto.randomUUID();
    const directory = `${this.videoStaging}/${id}`;
    const job = Promise.all([this.cachingQueue, after])
      .then(async () => {
        // One that hangs would hold up every one behind it.
        const signal = timeoutSignal(
          "video.cache",
          cachingDeadlineMs,
          this.closing.signal,
        );
        const filePath = await this.downloadVideo(
          source,
          key,
          directory,
          id,
          signal,
        );
        // Kept in the cache, not played from here.
        preparedFiles.delete(filePath);
        // A video the stream could not measure is measured from the file.
        if (this.limits.loudnessNormalization)
          await this.measured(source, () => measureLoudness(filePath, signal));
      })
      .catch((error) => {
        if (this.closing.signal.aborted) return;
        log.warn(
          {
            event: "video_caching_failed",
            sourceId: source.sourceId,
            detail: trackFailureDetail(error),
            err: error,
          },
          "Could not cache the streamed video",
        );
      })
      .finally(async () => {
        await rm(directory, { recursive: true, force: true });
        this.caching.delete(key);
      });
    this.caching.set(key, job);
    this.cachingQueue = job;
  }

  /** The public network proxy, for media that streams through it. */
  get streamProxy() {
    return this.proxyUrl;
  }

  /**
   * Runs `run` once a slot is free. A slot goes to the most urgent
   * preparation by its priority when the slot comes free; among equally
   * urgent ones, to the session served longest ago, so one session's long
   * playlist does not hold up another's next track. One cancelled while it
   * waits leaves the queue at once.
   */
  private queuePreparation<T>(
    priority: PreparationPriority,
    entryId: string,
    track: TrackMetadata,
    run: () => Promise<T>,
    {
      group = "",
      signal,
      cacheKey,
    }: { group?: string; signal?: AbortSignal; cacheKey?: string } = {},
  ) {
    return new Promise<T>((resolve, reject) => {
      if (signal?.aborted) {
        reject(new TrackError("Track preparation cancelled"));
        return;
      }
      const preparation: Preparation = {
        priority,
        cacheKey,
        group,
        order: this.preparationsQueued++,
        run,
        resolve: (value) => resolve(value as T),
        reject,
      };
      if (signal) {
        const cancel = () => {
          const index = this.preparationQueue.indexOf(preparation);
          if (index < 0) return;
          this.preparationQueue.splice(index, 1);
          const owner = cacheKey && this.preparingAudio.get(cacheKey);
          if (
            owner &&
            owner.duplicateTimer &&
            !this.preparationQueue.some((p) => p.cacheKey === cacheKey)
          ) {
            clearTimeout(owner.duplicateTimer);
            owner.duplicateTimer = undefined;
          }
          log.debug(
            { event: "preparation_cancelled", entryId },
            "Queued track preparation cancelled",
          );
          reject(new TrackError("Track preparation cancelled"));
        };
        signal.addEventListener("abort", cancel, { once: true });
        preparation.started = () => signal.removeEventListener("abort", cancel);
      }
      this.preparationQueue.push(preparation);
      log.debug(
        {
          event: "preparation_queued",
          entryId,
          sourceId: track.sourceId,
          priority: urgency(priority),
          queued: this.preparationQueue.length,
          active: this.activePreparations,
        },
        "Track preparation queued",
      );
      this.startPreparations();
    });
  }

  /**
   * A queued preparation's priority rose, such as a warm someone now waits
   * for, which may let it start in a slot warming was kept out of.
   */
  prioritiesChanged() {
    this.startPreparations();
  }

  /** The queued preparation the next free slot goes to, taken off the queue. */
  private nextPreparation() {
    // Warming the cache never takes the last free slot, so a song someone
    // queued can always start. One someone is waiting for is not warming.
    const warming =
      this.activePreparations + 1 < (this.limits.preparationConcurrency ?? 2);
    let next:
      { preparation: Preparation; urgency: number; served: number } | undefined;
    for (const preparation of this.preparationQueue) {
      const candidate = {
        preparation,
        urgency: urgency(preparation.priority),
        served: this.served.get(preparation.group) ?? -1,
      };
      if (!warming && candidate.urgency <= warmingPriority) continue;
      // A warm download may already have run for a while. Only count
      // time a duplicate could otherwise have used a free slot.
      const key = preparation.cacheKey;
      const owner = key && this.preparingAudio.get(key);
      if (key && owner) {
        owner.duplicateTimer ??= setTimeout(() => {
          this.preparingAudio.delete(key);
          this.startPreparations();
        }, 5_000);
        continue;
      }
      if (
        !next ||
        candidate.urgency > next.urgency ||
        (candidate.urgency === next.urgency &&
          (candidate.served < next.served ||
            (candidate.served === next.served &&
              preparation.order < next.preparation.order)))
      )
        next = candidate;
    }
    if (!next) return;
    const { preparation } = next;
    this.preparationQueue.splice(this.preparationQueue.indexOf(preparation), 1);
    this.served.set(preparation.group, this.slotsGiven++);
    // Sessions come and go; only those still waiting need their turn kept.
    if (this.served.size > 256) {
      const waiting = new Set(this.preparationQueue.map(({ group }) => group));
      for (const group of this.served.keys())
        if (!waiting.has(group)) this.served.delete(group);
    }
    return preparation;
  }

  /** How a prepared file starts and ends, for transitions into and out of it. */
  transition(filePath: string) {
    return preparedFiles.get(filePath)?.transition;
  }

  /**
   * What a prepared song is turned by as it plays to reach the loudness
   * target. Nothing when it plays as it is: normalized when it was
   * prepared, as files cached before levelling were, or with nothing to
   * level.
   */
  gain(filePath: string) {
    return preparedFiles.get(filePath)?.gainDb;
  }

  private async restoreCached(
    track: TrackMetadata,
    directory: string,
    entryId: string,
    signal?: AbortSignal,
    video = false,
  ) {
    const startedAt = Date.now();
    if (signal?.aborted) throw new TrackError("Track preparation cancelled");
    await mkdir(directory, { recursive: true });
    // Named for what it holds: Matroska, or Opus for what was cached before.
    let filePath = "";
    const coverPath = embeddedArtworkPath(`${directory}/${entryId}.audio`);
    const media = await this.cache.restore(
      this.cacheKey(track),
      (extension) => (filePath = `${directory}/${entryId}.${extension}`),
      coverPath,
    );
    if (!media) return;
    try {
      if (signal?.aborted) throw new TrackError("Track preparation cancelled");
      // Only a download that kept its source read the source's tags, and
      // this request needs them.
      if (shouldRetainSourceForMetadata(track) && !media.embedded) {
        await removePreparedMedia(filePath);
        return;
      }
      const bytes = (await stat(filePath)).size;
      if (bytes > this.limits.downloadBytes)
        throw new TrackError("Track exceeds the download limit");
      if (media.duration > this.durationLimit(video))
        throw new TrackError("Track exceeds the duration limit");
      if (media.embedded) applyEmbeddedMetadata(track, media.embedded);
      // A share's cover the cache lacks: it failed, or predates the track
      // losing its address.
      if (!track.artwork && !media.cover)
        await this.saveShareCover(track, coverPath, signal);
      if (!track.duration) track.duration = media.duration;
      if (track.artwork) await rm(coverPath, { force: true });
      preparedFiles.set(filePath, {
        transition: media.transition,
        ...(media.gainDb === undefined ? {} : { gainDb: media.gainDb }),
      });
      log.info(
        {
          event: "download_cached",
          entryId,
          sourceId: track.sourceId,
          title: track.title,
          artist: track.artist,
          bytes,
          gainDb: media.gainDb,
          durationSeconds: media.duration,
          durationMs: Date.now() - startedAt,
        },
        "Track restored from media cache",
      );
      return filePath;
    } catch (error) {
      await removePreparedMedia(filePath);
      throw error;
    }
  }

  private async download(
    track: TrackMetadata,
    directory: string,
    entryId: string,
    signal?: AbortSignal,
    video = false,
  ) {
    const startedAt = Date.now();
    // How long each step took, so slow preparations can be traced to one.
    const stages: Record<string, number> = {};
    const timed = async <T>(stage: string, step: () => Promise<T>) => {
      const stageStartedAt = Date.now();
      try {
        return await step();
      } finally {
        stages[stage] = (stages[stage] ?? 0) + Date.now() - stageStartedAt;
      }
    };
    log.info(
      { event: "download_started", entryId, sourceId: track.sourceId },
      "Track download started",
    );
    if (signal?.aborted) throw new TrackError("Track preparation cancelled");
    await mkdir(directory, { recursive: true });
    if (signal?.aborted) throw new TrackError("Track preparation cancelled");
    // The source comes down as it is, and its sound is copied out of it
    // below, so it is converted only when its codec has to be.
    const path = `${directory}/${entryId}.source.%(ext)s`;
    // Read the source's tags and cover when display metadata or artwork is
    // still thin, before only its sound is kept.
    const keepSource = shouldRetainSourceForMetadata(track);
    const download = [
      // What --extract-audio picked.
      "--format",
      "bestaudio/best",
      "--no-playlist",
      "--max-filesize",
      String(this.limits.downloadBytes),
      "--print",
      "after_move:filepath",
      "--output",
      path,
    ];
    // --max-filesize only stops a download that says how big it is, so its
    // files are measured as they arrive too.
    const limit: DownloadLimit = {
      directory,
      prefix: `${entryId}.source.`,
      bytes: this.limits.downloadBytes,
      message: "Track exceeds the download limit",
    };
    const extraction = this.reusableExtraction(track.canonicalUrl);
    const staged = this.takeDirect(track.canonicalUrl);
    let result = staged
      ? { stdout: staged.path, stderr: "" }
      : extraction
        ? await timed("download", () =>
            this.downloadExtracted(
              extraction,
              download,
              track,
              directory,
              entryId,
              signal,
              limit,
            ),
          )
        : undefined;
    const extractionReused = Boolean(result);
    if (!result) {
      try {
        result = await timed("download", () =>
          this.extract(
            [...download, "--", track.canonicalUrl],
            180_000,
            signal,
            limit,
          ),
        );
      } catch (error) {
        // The thrown message is classified, so match the raw extractor line.
        const detail = trackFailureDetail(error) ?? String(error);
        if (signal?.aborted || !detail.includes("HTTP Error 403")) throw error;
        log.warn(
          { event: "download_retry", entryId, sourceId: track.sourceId },
          "Retrying track download with embedded player",
        );
        result = await timed("download_retry", () =>
          this.extract(
            [
              "--extractor-args",
              "youtube:player_client=web_embedded",
              ...download,
              "--",
              track.canonicalUrl,
            ],
            180_000,
            signal,
            limit,
          ),
        );
      }
    }
    const sourcePath = result.stdout.trim().split("\n").at(-1);
    if (!sourcePath || !(await Bun.file(sourcePath).exists()))
      throw new Error("Extractor produced no playable file");
    const filePath = `${directory}/${entryId}.mka`;
    try {
      // A download of unknown length can finish between measurements.
      if ((await stat(sourcePath)).size > limit.bytes)
        throw new TrackError(limit.message);
      let embedded: EmbeddedMetadata | undefined;
      const metadata = keepSource
        ? timed("embedded_metadata", async () => {
            embedded =
              staged?.tags ?? (await probeEmbeddedMetadata(sourcePath, signal));
            applyEmbeddedMetadata(track, embedded);
            if (!track.artwork) {
              const coverPath = embeddedArtworkPath(filePath);
              if (
                embedded.hasVideo === false ||
                !(await extractEmbeddedArtwork(sourcePath, coverPath, signal))
              )
                await this.saveShareCover(track, coverPath, signal);
            }
          })
        : undefined;
      const leveling = Boolean(this.limits.loudnessNormalization);
      // The copy, its length, its bounds and its loudness, in one decode.
      // Both readers must finish before either file can be removed on error.
      const [analyzed, tagged] = await Promise.allSettled([
        timed("analyze", () =>
          analyzeAudio(sourcePath, filePath, leveling, signal),
        ),
        metadata,
      ]);
      if (analyzed.status === "rejected") throw analyzed.reason;
      if (tagged.status === "rejected") throw tagged.reason;
      const analysis = analyzed.value;
      await rm(sourcePath, { force: true });
      const { duration } = analysis;
      let bytes = (await stat(filePath)).size;
      if (bytes > this.limits.downloadBytes)
        throw new TrackError("Track exceeds the download limit");
      if (duration > this.durationLimit(video))
        throw new TrackError("Track exceeds the duration limit");
      if (!track.duration) track.duration = duration;
      // A fallback taken below is kept out of the cache, so a later download
      // of the track can do better.
      let complete = analysis.analyzed;
      if (!analysis.analyzed)
        log.warn(
          { event: "transition_analysis_failed", entryId },
          "Using untrimmed track boundaries",
        );
      let gainDb: number | undefined;
      let { transition } = analysis;
      // Unread loudness is still levelled by loudnorm, as before.
      if (leveling && (analysis.lufs !== undefined || !analysis.analyzed)) {
        gainDb =
          analysis.lufs === undefined
            ? undefined
            : songGain(
                analysis.lufs,
                analysis.truePeak,
                analysis.loudnessRange,
              );
        if (gainDb === undefined) {
          const normalized = await timed("normalize", () =>
            normalizeLoudness(
              filePath,
              entryId,
              this.limits.downloadBytes,
              signal,
            ),
          );
          if (!normalized) complete = false;
          bytes = (await stat(filePath)).size;
        }
        const levelled =
          analysis.analyzed && (gainDb === undefined || gainDb !== 0)
            ? await timed("levelled_bounds", () =>
                levelledTransition(filePath, duration, gainDb ?? 0, signal),
              )
            : undefined;
        if (levelled) transition = levelled;
      }
      preparedFiles.set(filePath, {
        transition,
        ...(gainDb === undefined ? {} : { gainDb }),
      });
      if (this.cache.enabled && complete) {
        const coverPath = embeddedArtworkPath(filePath);
        const media: CachedMedia = {
          duration,
          transition,
          embedded,
          cover: await Bun.file(coverPath).exists(),
          format: "mka",
          ...(gainDb === undefined ? {} : { gainDb }),
        };
        await timed("cache", () =>
          this.cache.store(this.cacheKey(track), filePath, coverPath, media),
        );
      }
      log.info(
        {
          event: "download_completed",
          entryId,
          sourceId: track.sourceId,
          title: track.title,
          artist: track.artist,
          bytes,
          durationSeconds: duration,
          ...transition,
          lufs: analysis.lufs,
          truePeak: analysis.truePeak,
          loudnessRange: analysis.loudnessRange,
          gainDb,
          extractionReused,
          stages,
          durationMs: Date.now() - startedAt,
        },
        "Track download completed",
      );
      return filePath;
    } catch (error) {
      await removePreparedMedia(filePath);
      await rm(sourcePath, { force: true });
      throw error;
    }
  }

  /** Saves a Navidrome share's cover, which its track does not carry. */
  private async saveShareCover(
    track: TrackMetadata,
    coverPath: string,
    signal?: AbortSignal,
  ) {
    const cover = navidromeCover(track);
    if (cover)
      await extractEmbeddedArtwork(
        cover.href,
        coverPath,
        signal,
        this.proxyUrl,
      );
  }

  // Downloads from the extraction that resolving the link already did. Stream
  // URLs can still have gone stale, so any failure hands back to a fresh
  // extraction.
  private async downloadExtracted(
    info: string,
    download: string[],
    track: TrackMetadata,
    directory: string,
    entryId: string,
    signal?: AbortSignal,
    limit?: DownloadLimit,
  ) {
    // A generic, single audio file whose URL survived extraction unchanged
    // needs no second yt-dlp process. Anything less simple keeps the usual path.
    const url = new URL(track.canonicalUrl);
    const extension = directAudioExtension(url);
    if (limit && extension) {
      const source = record(JSON.parse(info));
      if (
        source.extractor === "generic" &&
        source.url === track.canonicalUrl &&
        !source.fragments &&
        !source.requested_formats
      ) {
        const direct = await this.downloadDirect(url, extension, limit, signal);
        if (direct) return { stdout: direct, stderr: "" };
      }
    }
    // Not named after the entry, which would read as a retained source.
    const infoPath = `${directory}/extraction-${entryId}.json`;
    try {
      await writeFile(infoPath, info);
      return await this.extract(
        ["--load-info-json", infoPath, ...download],
        180_000,
        signal,
        limit,
      );
    } catch (error) {
      // Extracting it again would only fetch the same oversized file.
      if (signal?.aborted || error instanceof DownloadLimitError) throw error;
      log.warn(
        {
          event: "extraction_reuse_failed",
          entryId,
          sourceId: track.sourceId,
          reason: trackFailureDetail(error),
          err: error,
        },
        "Extracting track again",
      );
      return;
    } finally {
      await rm(infoPath, { force: true });
    }
  }

  private takeDirect(url: string) {
    const file = this.directFiles.get(url);
    if (file) {
      clearTimeout(file.timer);
      this.directFiles.delete(url);
    }
    return file;
  }

  private async discardDirect(url: string) {
    const file = this.takeDirect(url);
    if (file) await rm(file.path, { force: true });
  }

  private async probeDirect(url: URL, extension: string, signal?: AbortSignal) {
    // Leave a slot for playback. Four 8 MiB sources can be staged at once.
    // Each active ffprobe can also spool one copy to temporary storage.
    if (
      this.probingFiles + this.directFiles.size >= 4 ||
      this.activePreparations + 1 >= (this.limits.preparationConcurrency ?? 2)
    )
      return;
    const cancelled = signal
      ? AbortSignal.any([signal, this.closing.signal])
      : this.closing.signal;
    // This is an optional shortcut during resolution. A slow server
    // should fall back to the extractor well before the download limit.
    const abort = timeoutSignal("audio.probe", 10_000, cancelled);
    this.probingFiles++;
    this.activePreparations++;
    let path: string | undefined;
    try {
      abort.throwIfAborted();
      await mkdir(this.warmingDirectory, { recursive: true });
      let probe: Awaited<ReturnType<typeof probeAudioFile>>;
      path = await this.downloadDirect(
        url,
        extension,
        {
          directory: this.warmingDirectory,
          prefix: `link-${crypto.randomUUID()}.`,
          bytes: this.limits.downloadBytes,
          message: "Track exceeds the download limit",
        },
        abort,
        8 * 1024 * 1024,
        async (copy) => {
          // Start ffprobe while the bytes arrive. Keep the original file
          // seekable for analysis and playback, including MP3 gapless trim.
          probe = await probeAudioFile(copy, abort, undefined, true);
        },
      );
      abort.throwIfAborted();
      if (!path) return;
      // A successful pipe probe can still miss the length or stream
      // details. Retry from the completed file before using the extractor.
      if (!probe?.tags.duration || !probe.audioOnly)
        probe = await probeAudioFile(path, abort, undefined, true);
      abort.throwIfAborted();
      if (
        !probe?.tags.duration ||
        !probe.audioOnly ||
        probe.format !== audioContainers[extension]
      )
        return;
      const name = url.pathname
        .split("/")
        .pop()!
        .slice(0, -extension.length - 1);
      let title = name;
      try {
        title = decodeURIComponent(name);
      } catch {
        // A literal percent sign in a filename is legal on some servers.
      }
      // Concurrent probes can get different responses for the same URL.
      // Describe the file that won the slot and will supply the audio.
      const staged = this.directFiles.get(url.href);
      const tags = staged?.tags ?? probe.tags;
      const track: TrackMetadata = {
        canonicalUrl: url.href,
        sourceInput: url.href,
        sourceId: title || url.href,
        title: tags.title || clampName(title || "Untitled"),
        artist: tags.artist || "Unknown artist",
        album: tags.album,
        duration: tags.duration,
        kind: "song",
      };
      this.validate(track);

      if (!staged) {
        const timer = setTimeout(
          () => void this.discardDirect(url.href).catch(() => {}),
          60_000,
        );
        timer.unref();
        this.directFiles.set(url.href, { path, tags, timer });
        path = undefined;
      }
      return track;
    } catch (error) {
      if (cancelled.aborted)
        throw new TrackError("Track preparation cancelled");
      if (!abort.aborted) throw error;
    } finally {
      this.probingFiles--;
      this.activePreparations--;
      this.startPreparations();
      if (path) await rm(path, { force: true });
    }
  }

  private async downloadDirect(
    url: URL,
    extension: string,
    limit: DownloadLimit,
    signal?: AbortSignal,
    probeLimit?: number,
    inspect?: (copy: Response) => Promise<void>,
  ) {
    // resolveUrl already checked a probe's address. A reused extraction
    // needs a fresh check. In both cases the proxy validates the actual peer.
    if (!probeLimit) await assertPublicUrl(url);
    const path = `${limit.directory}/${limit.prefix}${extension}`;
    let response: Response | undefined;
    let complete = false;
    const headers = new AbortController();
    const deadline = setTimeout(() => headers.abort(), 10_000);
    try {
      response = await fetch(url, {
        proxy: this.proxyUrl,
        // A pooled CONNECT tunnel keeps the local proxy open at shutdown.
        keepalive: false,
        redirect: "manual",
        headers: { "Accept-Encoding": "identity" },
        signal: AbortSignal.any([
          headers.signal,
          timeoutSignal("audio.download", 180_000, signal),
        ]),
      });
      clearTimeout(deadline);
      const bytes = Number(response.headers.get("content-length"));
      if (
        response.status !== 200 ||
        !response.body ||
        !/^audio\/(?:mpeg|mp3|flac|x-flac|wav|x-wav|ogg|opus|mp4|aac|x-m4a)(?:;|$)/i.test(
          response.headers.get("content-type") ?? "",
        ) ||
        response.headers.has("content-encoding") ||
        response.headers.has("transfer-encoding") ||
        !Number.isSafeInteger(bytes) ||
        bytes <= 0
      )
        return;
      if (bytes > limit.bytes) throw new DownloadLimitError(limit.message);
      if (probeLimit && bytes > probeLimit) return;
      // Wait for both readers even on failure, before releasing the slot
      // and deleting a partial download.
      const [inspection, write] = await Promise.allSettled([
        inspect?.(response.clone()),
        Bun.write(path, response),
      ]);
      if (inspection.status === "rejected") throw inspection.reason;
      if (write.status === "rejected") throw write.reason;
      const written = write.value;
      if (written === bytes) {
        complete = true;
        return path;
      }
    } catch (error) {
      if (signal?.aborted) throw new TrackError("Track preparation cancelled");
      if (error instanceof DownloadLimitError) throw error;
      // Some servers require the extractor's headers or download handling.
    } finally {
      clearTimeout(deadline);
      if (!complete) {
        if (!response?.bodyUsed) await response?.body?.cancel().catch(() => {});
        await rm(path, { force: true });
      }
    }
  }

  /**
   * Keeps an extraction for the download or stream it was made for: the
   * audio, or with `video` video mode's, whose format it was made in.
   */
  private rememberExtraction(
    canonicalUrl: string,
    metadata: unknown,
    video = false,
    track?: TrackMetadata,
  ) {
    // Captions and thumbnail lists are most of an extraction's size and play
    // no part in downloading the audio. Video mode keeps the captions.
    const {
      automatic_captions: captions,
      subtitles,
      heatmap: _heatmap,
      thumbnails: _thumbnails,
      ...info
    } = record(metadata);
    this.extractions.delete(canonicalUrl);
    this.extractions.set(canonicalUrl, {
      info:
        metadata === undefined
          ? undefined
          : JSON.stringify(
              video
                ? { ...info, automatic_captions: captions, subtitles }
                : info,
            ),
      // A stream plays from the extraction's URLs, so it takes a fresh one.
      expiresAt:
        Date.now() + (video ? videoExtractionReuseMs : extractionReuseMs),
      video,
      track: track && { ...track },
    });
    for (const [url, { expiresAt }] of this.extractions)
      if (
        this.extractions.size > maxReusableExtractions ||
        expiresAt <= Date.now()
      )
        this.extractions.delete(url);
  }

  private reusableExtraction(canonicalUrl: string, video = false) {
    const extraction = this.extractions.get(canonicalUrl);
    if (!extraction || extraction.video !== video) return;
    if (extraction.expiresAt > Date.now()) return extraction.info;
    this.extractions.delete(canonicalUrl);
  }

  private async restoreVideo(
    key: string,
    directory: string,
    entryId: string,
    signal?: AbortSignal,
  ) {
    if (signal?.aborted) throw new TrackError("Track preparation cancelled");
    await mkdir(directory, { recursive: true });
    const filePath = `${directory}/${entryId}.video.mkv`;
    const media = await this.videoCache.restore(
      key,
      filePath,
      embeddedArtworkPath(filePath),
    );
    if (!media) return;
    try {
      if (signal?.aborted) throw new TrackError("Track preparation cancelled");
      if ((await stat(filePath)).size > this.video.downloadBytes)
        throw new TrackError("That video is too big to download");
      if (media.duration > this.video.durationSeconds)
        throw new TrackError(
          `That video is longer than ${formatLimit(this.video.durationSeconds)}, the limit on this server`,
        );
      await writeVideoExtras(filePath, media.chapters, media.captions);
      preparedFiles.set(filePath, { transition: wholeTrack(media.duration) });
      log.info(
        { event: "video_cached", entryId, key },
        "Video restored from video cache",
      );
      return filePath;
    } catch (error) {
      await removePreparedMedia(filePath);
      throw error;
    }
  }

  /**
   * Extracts a video in video mode's format, refusing what video mode does
   * not play before any of it is downloaded or streamed.
   */
  private async extractVideo(
    source: { url: string; sourceId: string },
    signal?: AbortSignal,
  ) {
    // Resolving a link in video mode extracted it in this format already.
    const reused = this.reusableExtraction(source.url, true);
    if (reused) this.extractions.delete(source.url);
    const metadata = record(
      JSON.parse(
        reused ??
          (
            await this.extract(
              [
                "--dump-single-json",
                "--skip-download",
                "--no-playlist",
                "--format",
                this.videoFormat(),
                "--socket-timeout",
                "10",
                "--",
                source.url,
              ],
              30_000,
              signal,
            )
          ).stdout,
      ),
    );
    if (metadata.is_live || metadata.live_status === "is_live")
      throw new TrackError("Live streams are not supported");
    restrictedVideo(metadata);
    if (!hasVideoFormats(metadata))
      throw new NoVideoError("The source has no video");
    const listed = Number(metadata.duration);
    if (Number.isFinite(listed) && listed > this.video.durationSeconds)
      throw new TrackError(
        `That video is longer than ${formatLimit(this.video.durationSeconds)}, the limit on this server`,
      );
    return metadata;
  }

  /**
   * Downloads a video, capped to the video limits, with its captions and
   * chapters next to it. Extracts first, to refuse what video mode does not
   * play before downloading any of it. Its sound is left as it is: the
   * player levels it by its measured loudness.
   */
  private async downloadVideo(
    source: { url: string; sourceId: string },
    key: string,
    directory: string,
    entryId: string,
    signal?: AbortSignal,
  ) {
    const startedAt = Date.now();
    log.info(
      { event: "video_download_started", entryId, sourceId: source.sourceId },
      "Video download started",
    );
    if (signal?.aborted) throw new TrackError("Track preparation cancelled");
    await mkdir(directory, { recursive: true });
    const format = this.videoFormat();
    const metadata = await this.extractVideo(source, signal);
    if (
      Number(metadata.filesize ?? metadata.filesize_approx ?? 0) >
      this.video.downloadBytes
    )
      throw new TrackError("That video is too big to download");
    const output = `${directory}/${entryId}.video.%(ext)s`;
    const download = [
      "--format",
      format,
      "--merge-output-format",
      "mkv",
      "--remux-video",
      "mkv",
      "--no-playlist",
      "--max-filesize",
      String(this.video.downloadBytes),
      "--print",
      "after_move:filepath",
      "--output",
      output,
    ];
    const infoPath = `${directory}/extraction-${entryId}.json`;
    // As for a song: measured as it arrives, whatever its source says.
    const limit: DownloadLimit = {
      directory,
      prefix: `${entryId}.video.`,
      bytes: this.video.downloadBytes,
      message: "That video is too big to download",
    };
    let result: { stdout: string } | undefined;
    try {
      await writeFile(infoPath, JSON.stringify(metadata));
      result = await this.extract(
        ["--load-info-json", infoPath, ...download],
        600_000,
        signal,
        limit,
      );
    } catch (error) {
      if (signal?.aborted || error instanceof DownloadLimitError) throw error;
      log.warn(
        {
          event: "video_extraction_reuse_failed",
          entryId,
          reason: trackFailureDetail(error),
          err: error,
        },
        "Extracting the video again",
      );
    } finally {
      await rm(infoPath, { force: true });
    }
    if (!result)
      try {
        result = await this.extract(
          [...download, "--", source.url],
          600_000,
          signal,
          limit,
        );
      } catch (error) {
        // Like the audio download: the embedded player gets past some 403s.
        const detail = trackFailureDetail(error) ?? String(error);
        if (signal?.aborted || !detail.includes("HTTP Error 403")) throw error;
        log.warn(
          { event: "video_download_retry", entryId },
          "Retrying video download with embedded player",
        );
        result = await this.extract(
          [
            "--extractor-args",
            "youtube:player_client=web_embedded",
            ...download,
            "--",
            source.url,
          ],
          600_000,
          signal,
          limit,
        );
      }
    const filePath = result.stdout.trim().split("\n").at(-1);
    if (!filePath || !(await Bun.file(filePath).exists()))
      throw new Error("Extractor produced no playable file");
    try {
      if ((await stat(filePath)).size > this.video.downloadBytes)
        throw new TrackError("That video is too big to download");
      const probe = await run(
        [
          "ffprobe",
          "-v",
          "error",
          "-show_entries",
          "format=duration:stream=codec_type",
          "-of",
          "json",
          filePath,
        ],
        15_000,
        signal,
      );
      const probed = record(JSON.parse(probe.stdout));
      const duration = Number(record(probed.format).duration);
      if (!Number.isFinite(duration) || duration <= 0)
        throw new Error("Could not verify the downloaded video duration");
      if (duration > this.video.durationSeconds)
        throw new TrackError(
          `That video is longer than ${formatLimit(this.video.durationSeconds)}, the limit on this server`,
        );
      const streams = asArray(probed.streams).map(
        (stream) => record(stream).codec_type,
      );
      if (!streams.includes("video"))
        throw new NoVideoError("The download has no video");
      // Playback runs on the sound, so a silent video gets silence to run on.
      if (!streams.includes("audio")) await addSilence(filePath, signal);
      const chapters = chaptersFrom(metadata);
      const captions = await this.fetchCaptions(metadata, entryId, signal);
      await writeVideoExtras(filePath, chapters, captions);
      preparedFiles.set(filePath, { transition: wholeTrack(duration) });
      if (this.videoCache.enabled)
        await this.videoCache.store(
          key,
          filePath,
          embeddedArtworkPath(filePath),
          {
            duration,
            transition: wholeTrack(duration),
            cover: false,
            ...(chapters.length ? { chapters } : {}),
            ...(captions ? { captions } : {}),
          },
        );
      log.info(
        {
          event: "video_download_completed",
          entryId,
          sourceId: source.sourceId,
          bytes: (await stat(filePath)).size,
          durationSeconds: duration,
          chapters: chapters.length,
          captions: Boolean(captions),
          durationMs: Date.now() - startedAt,
        },
        "Video download completed",
      );
      return filePath;
    } catch (error) {
      await removePreparedMedia(filePath);
      throw error;
    }
  }

  /** The video's captions as SRT, or nothing when it has none or they fail. */
  private async fetchCaptions(
    metadata: Record<string, unknown>,
    entryId: string,
    signal?: AbortSignal,
  ) {
    const picked = pickSubtitles(metadata);
    if (!picked) return undefined;
    try {
      const url = new URL(picked.url);
      await assertPublicUrl(url);
      const response = await fetch(url.href, {
        proxy: this.proxyUrl,
        signal: timeoutSignal("youtube.captions", 15_000, signal),
      });
      if (!response.ok) throw new Error(`Captions HTTP ${response.status}`);
      const srt = vttToSrt(await readText(response, 5_000_000));
      return srt.trim() ? srt : undefined;
    } catch (error) {
      if (signal?.aborted) throw new TrackError("Track preparation cancelled");
      log.warn(
        {
          event: "captions_failed",
          entryId,
          language: picked.language,
          err: error,
        },
        "Preparing the video without captions",
      );
      return undefined;
    }
  }

  private videoCacheKey(source: { url: string; sourceId: string }) {
    // Videos are kept as they came, levelled as they play: those kept
    // normalized once are left to age out.
    return new Bun.CryptoHasher("sha256")
      .update(
        `video\nsource\n${this.video.maxHeight}p${this.video.maxFps}\n${videoSourceId(source)}`,
      )
      .digest("hex")
      .slice(0, 32);
  }

  private cacheKey(track: TrackMetadata) {
    // The same video is reached through several URLs, so key it by its ID.
    const source =
      isYoutubeVideoId(track.sourceId) && youtubeUrl(track.canonicalUrl)
        ? `youtube:${track.sourceId}`
        : track.canonicalUrl;
    const variant = this.limits.loudnessNormalization ? "normalized" : "source";
    return new Bun.CryptoHasher("sha256")
      .update(`${variant}\n${source}`)
      .digest("hex")
      .slice(0, 32);
  }

  private startPreparations() {
    while (
      this.activePreparations < (this.limits.preparationConcurrency ?? 2)
    ) {
      const preparation = this.nextPreparation();
      if (!preparation) return;
      preparation.started?.();
      const key = preparation.cacheKey;
      if (key) this.preparingAudio.set(key, preparation);
      this.activePreparations++;
      log.debug(
        {
          event: "preparation_started",
          active: this.activePreparations,
          queued: this.preparationQueue.length,
        },
        "Track preparation started",
      );
      void preparation
        .run()
        .then(preparation.resolve, preparation.reject)
        .finally(() => {
          if (key && this.preparingAudio.get(key) === preparation) {
            clearTimeout(preparation.duplicateTimer);
            this.preparingAudio.delete(key);
          }
          this.activePreparations--;
          log.debug(
            {
              event: "preparation_finished",
              active: this.activePreparations,
              queued: this.preparationQueue.length,
            },
            "Track preparation finished",
          );
          this.startPreparations();
        });
    }
  }

  private get proxyUrl() {
    if (!this.proxy) throw new Error("Track catalog is not initialized");
    return this.proxy.url;
  }

  private extractor() {
    return [
      "yt-dlp",
      "--force-ipv4",
      // On the data volume, so YouTube's player code yt-dlp has worked out
      // is not worked out again after every restart.
      "--cache-dir",
      this.limits.extractorCacheDirectory ?? "data/cache/yt-dlp",
      "--proxy",
      this.proxyUrl,
      ...this.tokenArguments(),
    ];
  }

  /** Runs yt-dlp, signed in to YouTube when there are cookies. */
  private extract(
    args: string[],
    timeout: number,
    signal?: AbortSignal,
    limit?: DownloadLimit,
  ) {
    const command = (account: string[]) => [
      ...this.extractor(),
      ...account,
      ...args,
    ];
    return this.cookies
      ? this.cookies.use((account) =>
          run(command(account), timeout, signal, { limit }),
        )
      : run(command([]), timeout, signal, { limit });
  }

  private async extractJson(args: string[], signal?: AbortSignal) {
    return JSON.parse((await this.extract(args, 30_000, signal)).stdout);
  }

  /** Where yt-dlp's BgUtils plugin gets YouTube's proof-of-origin tokens. */
  private tokenArguments() {
    const url = this.tokens?.url;
    return url
      ? ["--extractor-args", `youtubepot-bgutilhttp:base_url=${url}`]
      : [];
  }

  /** The link a search result stands for, when it is one. */
  referencedUrl(reference: string) {
    const stored = this.references.get(reference);
    return typeof stored === "string" ? stored : undefined;
  }

  /** What a search result is called, when it is known before resolving. */
  referencedTitle(reference: string) {
    const stored = this.references.get(reference);
    return typeof stored === "object" && "title" in stored
      ? stored.title
      : undefined;
  }

  private remember(value: TrackMetadata | CollectionReference | string) {
    const reference = `${typeof value === "object" && "type" in value ? "bulk" : "track"}ref_${crypto.randomUUID()}`;
    // Preparation can enrich a track's metadata. Keep it local to this pick.
    this.references.set(
      reference,
      typeof value === "string" ? value : { ...value },
    );
    setTimeout(() => this.references.delete(reference), 10 * 60_000);
    return reference;
  }
}

/** A preparation's priority as it stands now. */
function urgency(priority: PreparationPriority) {
  const value = typeof priority === "function" ? priority() : priority;
  return Number.isNaN(value) ? 0 : value;
}

/** Boundaries for a file played whole: video mode cuts straight across. */
function wholeTrack(duration: number): TransitionData {
  return {
    introSeconds: 0,
    outroSeconds: duration,
    fadeInSeconds: 0,
    fadeOutSeconds: 0,
  };
}

/** Saves a prepared video's chapters and captions next to it. */
async function writeVideoExtras(
  filePath: string,
  chapters?: Chapter[],
  captions?: string,
) {
  if (chapters?.length)
    await writeFile(chaptersPath(filePath), JSON.stringify(chapters));
  if (captions) await writeFile(captionsPath(filePath), captions);
}

async function readText(response: Response, limit: number) {
  const declared = Number(response.headers.get("content-length") ?? 0);
  if (declared > limit) throw new Error("Response is too large");
  const reader = response.body?.getReader();
  if (!reader) return "";
  const chunks: Uint8Array[] = [];
  let total = 0;
  for (;;) {
    const { done, value } = await reader.read();
    if (done) break;
    total += value.byteLength;
    if (total > limit) {
      await reader.cancel().catch(() => undefined);
      throw new Error("Response is too large");
    }
    chunks.push(value);
  }
  return new TextDecoder().decode(Buffer.concat(chunks));
}

/**
 * Refuses what video mode will not play, with its own message: videos only
 * signed-in adults or channel members may watch.
 */
export function restrictedVideo(metadata: Record<string, unknown>) {
  if (Number(metadata.age_limit) >= 18)
    throw new TrackError("That video is age-restricted");
  const availability = String(metadata.availability ?? "");
  if (availability === "subscriber_only" || availability === "premium_only")
    throw new TrackError("That video is for channel members only");
  if (availability === "needs_auth")
    throw new TrackError("Track is not available");
}

/** A video that plays as it arrives: YouTube's, which can be resumed anywhere. */
function streamable(source: { url: string; sourceId: string }) {
  return isYoutubeVideoId(source.sourceId) && Boolean(youtubeUrl(source.url));
}

/** Who a video is, by its ID where several URLs reach the same one. */
function videoSourceId(source: { url: string; sourceId: string }) {
  return streamable(source) ? `youtube:${source.sourceId}` : source.url;
}

/**
 * Where an extraction plays from: one address with picture and sound, or,
 * as YouTube serves them, the sound and the picture apart.
 */
export async function streamAddresses(
  metadata: Record<string, unknown>,
  failure: string,
) {
  const formats = asArray(metadata.requested_formats).map(record);
  const sound = formats.find(
    (format) => format.vcodec === "none" && format.acodec !== "none",
  );
  const picture = formats.find(
    (format) => typeof format.vcodec === "string" && format.vcodec !== "none",
  );
  const single = formats.length ? undefined : metadata;
  const address = async (value: unknown) => {
    const url = parseHttpUrl(typeof value === "string" ? value : "");
    if (!url)
      throw new TrackError(failure, {
        expected: false,
        detail: "The extractor gave no stream URL",
      });
    await assertPublicUrl(url);
    return url.href;
  };
  const headers = Object.fromEntries(
    Object.entries(
      record((single ?? sound)?.http_headers ?? metadata.http_headers),
    ).filter((pair): pair is [string, string] => typeof pair[1] === "string"),
  );
  if (single)
    return {
      url: await address(single.url),
      headers,
      picture:
        typeof single.vcodec === "string"
          ? single.vcodec !== "none"
          : Boolean(single.width || single.height),
    };
  if (!sound || !picture)
    throw new TrackError(failure, {
      expected: false,
      detail: "The extractor gave no separate sound and picture",
    });
  const [url, videoUrl] = await Promise.all([
    address(sound.url),
    address(picture.url),
  ]);
  return {
    url,
    videoUrl,
    headers,
    picture: true,
  };
}

function hasVideoFormats(metadata: Record<string, unknown>) {
  const formats = [
    ...asArray(metadata.requested_formats),
    ...asArray(metadata.formats),
    metadata,
  ];
  return formats.some((format) => {
    const { vcodec, video_ext: videoExt } = record(format);
    // A direct file's codec is unknown; its extension says if it is video.
    return typeof vcodec === "string"
      ? vcodec !== "none"
      : typeof videoExt === "string" && videoExt !== "none";
  });
}

/**
 * Whether a link is a song or a video. YouTube's art tracks, which come from
 * an artist's "Topic" channel, and anything without a picture are songs.
 */
export function metadataKind(metadata: Record<string, unknown>): TrackKind {
  const channel = String(metadata.channel ?? metadata.uploader ?? "");
  if (/ - Topic$/.test(channel)) return "song";
  return hasVideoFormats(metadata) ? "video" : "song";
}

export function transitionData(output: string, duration: number) {
  const events = [...output.matchAll(/silence_(start|end): ([\d.]+)/g)].map(
    ([, type, seconds]) => ({ type, seconds: Number(seconds) }),
  );
  const leading = events[0]?.type === "start" && events[0].seconds < 0.1;
  const introSeconds =
    leading && events[1]?.type === "end" ? events[1].seconds : 0;
  const lastStart = events.findLast((event) => event.type === "start");
  const lastEnd = events.findLast((event) => event.type === "end");
  const outroSeconds =
    lastStart && (!lastEnd || lastEnd.seconds >= duration - 0.1)
      ? lastStart.seconds
      : duration;
  const levels: { seconds: number; db: number }[] = [];
  let seconds: number | undefined;
  for (const line of output.split("\n")) {
    const timestamp = line.match(/pts_time:([\d.]+)/);
    if (timestamp) seconds = Number(timestamp[1]);
    const level = line.match(/RMS_level=([-\w.]+)/);
    if (level && seconds !== undefined) {
      const db = Number(level[1]);
      if (Number.isFinite(db)) levels.push({ seconds, db });
      seconds = undefined;
    }
  }
  const audible = levels.filter(
    (sample) => sample.seconds >= introSeconds && sample.seconds < outroSeconds,
  );
  if (audible.length < 4)
    return {
      introSeconds,
      outroSeconds,
      fadeInSeconds: 0,
      fadeOutSeconds: 0,
    };
  const sorted = audible.map(({ db }) => db).sort((a, b) => a - b);
  const threshold = sorted[Math.floor((sorted.length - 1) * 0.75)]! - 8;
  const maximum = Math.min(8, (outroSeconds - introSeconds) / 4);
  const firstStrong = audible.find(({ db }) => db >= threshold);
  const lastStrong = audible.findLast(({ db }) => db >= threshold);
  const fadeInSeconds = Math.min(
    maximum,
    Math.max(0.75, (firstStrong?.seconds ?? introSeconds + 8) - introSeconds),
  );
  const fadeOutSeconds = Math.min(
    maximum,
    Math.max(
      0.75,
      outroSeconds - ((lastStrong?.seconds ?? outroSeconds - 8) + 0.25),
    ),
  );
  return { introSeconds, outroSeconds, fadeInSeconds, fadeOutSeconds };
}

const audioContainers: Record<string, string> = {
  mp3: "mp3",
  flac: "flac",
  wav: "wav",
  oga: "ogg",
  ogg: "ogg",
  opus: "ogg",
  m4a: "mov,mp4,m4a,3gp,3g2,mj2",
  aac: "aac",
};

function directAudioExtension(url: URL) {
  return /\.(mp3|flac|wav|oga|ogg|opus|m4a|aac)$/i
    .exec(url.pathname)?.[1]
    ?.toLowerCase();
}

function urlResolved(track: TrackMetadata, startedAt: number) {
  log.info(
    {
      event: "url_resolved",
      sourceId: track.sourceId,
      title: track.title,
      artist: track.artist,
      durationSeconds: track.duration,
      durationMs: Date.now() - startedAt,
    },
    "Media URL resolved",
  );
  return track;
}

const record = (value: unknown): Record<string, unknown> =>
  value && typeof value === "object" ? (value as Record<string, unknown>) : {};
const asArray = (value: unknown): unknown[] =>
  Array.isArray(value) ? value : [];
const asString = (value: unknown) =>
  typeof value === "string" ? value : undefined;
const thumbnailUrl = (thumbnails: unknown) =>
  record(asArray(thumbnails).at(-1)).url;

function youtubeMusicTrack(
  videoId: string,
  fields: Omit<TrackMetadata, "sourceInput" | "canonicalUrl" | "sourceId">,
  sourceInput = `https://music.youtube.com/watch?v=${videoId}`,
): TrackMetadata {
  return {
    sourceInput,
    canonicalUrl: `https://music.youtube.com/watch?v=${videoId}`,
    sourceId: videoId,
    kind: "song",
    ...fields,
    title: clampName(fields.title),
    artist: clampName(fields.artist),
    ...(fields.album ? { album: clampName(fields.album) } : {}),
  };
}

function songMetadata(
  song: {
    videoId: string;
    name: string;
    artist: { name: string };
    album?: { name: string } | null;
    duration?: number | null;
    thumbnails: { url: string }[];
  },
  sourceInput?: string,
) {
  return youtubeMusicTrack(
    song.videoId,
    {
      title: song.name,
      artist: song.artist.name,
      album: song.album?.name,
      duration: song.duration ?? undefined,
      artwork: artworkUrl(song.thumbnails.at(-1)?.url),
    },
    sourceInput,
  );
}

// A song or video row from the home page or a playlist, accepting the
// runtime shapes ytmusic-api returns for either.
function homeSongMetadata(row: unknown): TrackMetadata[] {
  const { type, videoId, name, artist, album, duration, thumbnails } =
    record(row);
  if (type !== "SONG" && type !== "VIDEO") return [];
  if (typeof videoId !== "string" || !isYoutubeVideoId(videoId)) return [];
  if (typeof name !== "string" || !name.trim()) return [];
  return [
    youtubeMusicTrack(videoId, {
      title: name,
      artist: artistName(artist) ?? "Unknown artist",
      album: asString(record(album).name),
      duration: parseDuration(duration),
      artwork: artworkUrl(thumbnailUrl(thumbnails)),
    }),
  ];
}

function artistName(value: unknown): string | undefined {
  if (Array.isArray(value))
    return value.map(artistName).filter(Boolean).join(", ") || undefined;
  return (asString(value) ?? asString(record(value).name))?.trim() || undefined;
}

// Seconds from a number, or a "h:mm:ss" / "m:ss" clock string.
function parseDuration(value: unknown): number | undefined {
  if (typeof value === "number")
    return Number.isFinite(value) ? value : undefined;
  if (typeof value !== "string" || !/^\d+(?::\d{1,2}){0,2}$/.test(value.trim()))
    return undefined;
  return value
    .trim()
    .split(":")
    .reduce((total, part) => total * 60 + Number(part), 0);
}

function artworkUrl(value: unknown) {
  if (!value) return;
  const artwork = String(value);
  try {
    const url = new URL(artwork);
    if (
      url.hostname === "googleusercontent.com" ||
      url.hostname.endsWith(".googleusercontent.com")
    )
      url.pathname = url.pathname.replace(/=w\d+-h\d+(?=-|$)/, "=w1200-h1200");
    return url.href;
  } catch {
    return artwork;
  }
}

// Artwork from arbitrary media pages is fetched by the media backend, so
// it must pass the same public-network check as the media URL itself.
export async function publicArtworkUrl(value: unknown) {
  const artwork = artworkUrl(value);
  if (!artwork) return;
  try {
    await assertPublicUrl(new URL(artwork));
    return artwork;
  } catch {
    return;
  }
}

const audioFilenamePattern =
  /\.(mp3|m4a|flac|wav|ogg|opus|aac|wma|aiff?|webm)$/i;

export function looksLikeFilenameTitle(
  title: string,
  url: string,
  sourceId?: string,
) {
  const trimmed = title.trim();
  if (!trimmed || trimmed === "Untitled") return true;
  if (audioFilenamePattern.test(trimmed)) return true;
  if (sourceId && trimmed === sourceId) return true;
  try {
    const base = decodeURIComponent(
      new URL(url).pathname.split("/").filter(Boolean).at(-1) ?? "",
    );
    if (!base) return false;
    const stem = base.replace(/\.[^.]+$/, "");
    // Titles are cut to a length, so a long filename is matched cut too.
    return [base, stem].some(
      (name) => trimmed === name || trimmed === clampName(name),
    );
  } catch {
    return false;
  }
}

export function metadataLooksWeak(
  track: Pick<TrackMetadata, "title" | "artist" | "canonicalUrl" | "sourceId">,
) {
  return (
    track.artist === "Unknown artist" ||
    looksLikeFilenameTitle(track.title, track.canonicalUrl, track.sourceId)
  );
}

export function shouldRetainSourceForMetadata(
  track: Pick<
    TrackMetadata,
    "title" | "artist" | "canonicalUrl" | "sourceId" | "artwork"
  >,
) {
  return metadataLooksWeak(track) || !track.artwork;
}

export function shouldProbeEmbeddedMetadata(
  track: Pick<TrackMetadata, "title" | "artist" | "canonicalUrl" | "sourceId">,
  extractor: unknown,
) {
  return (
    String(extractor ?? "").toLowerCase() === "generic" ||
    metadataLooksWeak(track)
  );
}

function tagValue(tags: Record<string, string>, ...keys: string[]) {
  for (const key of keys) {
    const exact = tags[key]?.trim();
    if (exact) return clampName(exact);
  }
  const lower = new Map(
    Object.entries(tags).map(([key, value]) => [key.toLowerCase(), value]),
  );
  for (const key of keys) {
    const value = lower.get(key.toLowerCase())?.trim();
    if (value) return clampName(value);
  }
}

export function applyEmbeddedMetadata<T extends TrackMetadata>(
  track: T,
  embedded: EmbeddedMetadata,
): T {
  const titleWeak = looksLikeFilenameTitle(
    track.title,
    track.canonicalUrl,
    track.sourceId,
  );
  const artistWeak = track.artist === "Unknown artist";
  // Clamped here too, for tags the media cache kept before they were.
  if (titleWeak && embedded.title) track.title = clampName(embedded.title);
  if (artistWeak && embedded.artist) track.artist = clampName(embedded.artist);
  if (!track.album && embedded.album) track.album = clampName(embedded.album);
  if (
    !track.duration &&
    embedded.duration &&
    Number.isFinite(embedded.duration)
  )
    track.duration = embedded.duration;
  return track;
}

// FFmpeg tools reach remote inputs only through the public-network proxy, so
// the input must pass the same check as the media URL itself.
async function proxyArguments(
  input: string,
  proxyUrl: string | undefined,
  purpose: string,
) {
  const remoteUrl = parseHttpUrl(input);
  if (!remoteUrl) return [];
  await assertPublicUrl(remoteUrl);
  if (!proxyUrl) throw new Error(`Remote ${purpose} require a proxy`);
  return ["-http_proxy", proxyUrl];
}

// -http_proxy covers the input alone. What the input goes on to open, such
// as a playlist's entries, takes its proxy from the environment, which is
// all FFmpeg reads besides: `http_proxy`, for HTTPS too, unless `no_proxy`
// names the host.
function proxyEnvironment(input: string, proxyUrl: string | undefined) {
  if (!proxyUrl || !parseHttpUrl(input)) return {};
  return {
    env: {
      ...process.env,
      http_proxy: proxyUrl,
      HTTP_PROXY: proxyUrl,
      no_proxy: "",
      NO_PROXY: "",
    },
  };
}

export async function probeEmbeddedMetadata(
  input: string,
  signal?: AbortSignal,
  proxyUrl?: string,
): Promise<EmbeddedMetadata> {
  return (await probeAudioFile(input, signal, proxyUrl))?.tags ?? {};
}

async function probeAudioFile(
  input: string | Response,
  signal?: AbortSignal,
  proxyUrl?: string,
  plainAudio = false,
) {
  try {
    const streaming = typeof input !== "string";
    const result = await run(
      [
        "ffprobe",
        "-v",
        "error",
        "-print_format",
        "json",
        "-show_entries",
        "format=duration,format_name:format_tags:stream=codec_type:stream_disposition=attached_pic",
        // A file from a link must not be able to open nested inputs.
        ...(plainAudio
          ? [
              "-format_whitelist",
              "mp3,flac,wav,ogg,aac,mov",
              "-protocol_whitelist",
              streaming ? "cache,pipe" : "file",
            ]
          : []),
        "-analyzeduration",
        "10000000",
        "-probesize",
        "10000000",
        ...(streaming
          ? ["-read_ahead_limit", "-1", "cache:pipe:0"]
          : [
              ...(await proxyArguments(input, proxyUrl, "metadata probes")),
              input,
            ]),
      ],
      30_000,
      signal,
      streaming ? { stdin: input } : proxyEnvironment(input, proxyUrl),
    );
    const data = JSON.parse(result.stdout) as {
      format?: {
        duration?: string;
        format_name?: string;
        tags?: Record<string, string>;
      };
      streams?: {
        codec_type?: string;
        disposition?: { attached_pic?: number };
      }[];
    };
    const tags = data.format?.tags ?? {};
    const duration = Number(data.format?.duration);
    return {
      format: data.format?.format_name,
      audioOnly:
        data.streams?.filter((stream) => stream.codec_type === "audio")
          .length === 1 &&
        data.streams.every(
          (stream) =>
            stream.codec_type === "audio" ||
            (stream.codec_type === "video" &&
              stream.disposition?.attached_pic === 1),
        ),
      tags: {
        hasVideo: data.streams?.some((stream) => stream.codec_type === "video"),
        title: tagValue(tags, "title", "TITLE", "track"),
        artist: tagValue(
          tags,
          "artist",
          "ARTIST",
          "album_artist",
          "ALBUMARTIST",
          "albumartist",
        ),
        album: tagValue(tags, "album", "ALBUM"),
        ...(Number.isFinite(duration) && duration > 0 ? { duration } : {}),
      },
    };
  } catch (error) {
    if (signal?.aborted) throw error;
    log.debug(
      {
        event: "embedded_metadata_probe_failed",
        input: typeof input === "string" ? input : "direct audio",
        err: error,
      },
      "Could not read embedded media metadata",
    );
    return undefined;
  }
}

export async function extractEmbeddedArtwork(
  input: string,
  outputPath: string,
  signal?: AbortSignal,
  proxyUrl?: string,
) {
  try {
    await run(
      [
        "ffmpeg",
        "-hide_banner",
        "-y",
        ...(await proxyArguments(input, proxyUrl, "artwork extracts")),
        "-i",
        input,
        "-an",
        "-map",
        "0:v:0",
        "-frames:v",
        "1",
        "-c:v",
        "mjpeg",
        "-fs",
        String(maxEmbeddedArtworkBytes),
        outputPath,
      ],
      30_000,
      signal,
      proxyEnvironment(input, proxyUrl),
    );
    if (!(await Bun.file(outputPath).exists())) return;
    // FFmpeg's -fs limit may be exceeded by a small amount while writing.
    const size = await Bun.file(outputPath).size;
    if (size <= 0 || size > maxEmbeddedArtworkBytes) {
      await rm(outputPath, { force: true });
      return;
    }
    return outputPath;
  } catch (error) {
    if (signal?.aborted) throw error;
    await rm(outputPath, { force: true }).catch(() => undefined);
    // A remote cover's address can be a credential, and FFmpeg's error
    // repeats it, so only its host is logged.
    const remote = parseHttpUrl(input);
    log.debug(
      remote
        ? { event: "embedded_artwork_extract_failed", host: remote.host }
        : { event: "embedded_artwork_extract_failed", input, err: error },
      "Could not extract embedded album artwork",
    );
  }
}

function option(label: string, value: string) {
  return {
    text: { type: "plain_text", text: label.slice(0, 75) },
    value,
  };
}

export function parseHttpUrl(input: string) {
  try {
    const url = new URL(input.trim());
    return url.protocol === "http:" || url.protocol === "https:"
      ? url
      : undefined;
  } catch {
    return;
  }
}

/** One absolute HTTP(S) URL per line; blank lines and `#` comments are ignored. */
export function parseBulkLinkList(text: string) {
  const links: string[] = [];
  const invalid: string[] = [];
  for (const raw of text.split(/\r?\n/)) {
    const line = raw.trim();
    if (!line || line.startsWith("#")) continue;
    if (parseHttpUrl(line)) links.push(line);
    else invalid.push(line);
  }
  return { links, invalid };
}

function youtubeUrl(input: string) {
  const host = parseHttpUrl(input)?.hostname.toLowerCase();
  return Boolean(
    host &&
    (host === "youtu.be" ||
      host === "youtube.com" ||
      host.endsWith(".youtube.com")),
  );
}

function youtubePlaylistId(url: URL) {
  const host = url.hostname.toLowerCase();
  if (
    host !== "youtu.be" &&
    host !== "youtube.com" &&
    !host.endsWith(".youtube.com")
  )
    return;
  const id = url.searchParams.get("list");
  return id?.match(/^[a-zA-Z0-9_-]+$/)?.[0];
}

// Navidrome public shares use a 10-character nanoid under `/share/{id}`.
// Stream and cover URLs reuse the encoded track tokens embedded in the share
// page as `/share/s/{token}` and `/share/img/{token}`.
export function navidromeShare(url?: URL) {
  if (!url) return;
  const match = url.pathname.match(
    /^(?<prefix>.*\/share)\/(?<id>[0-9A-Za-z]{10})(?:\/m3u)?\/?$/,
  );
  if (!match?.groups?.prefix || !match.groups.id) return;
  const { prefix, id } = match.groups;
  const pageUrl = new URL(url.href);
  pageUrl.pathname = `${prefix}/${id}`;
  pageUrl.search = "";
  pageUrl.hash = "";
  return {
    id,
    pageUrl,
    streamUrl(token: string) {
      const stream = new URL(pageUrl.href);
      stream.pathname = `${prefix}/s/${token}`;
      stream.search = "";
      stream.hash = "";
      return stream;
    },
    coverUrl(token: string) {
      const cover = new URL(pageUrl.href);
      cover.pathname = `${prefix}/img/${token}`;
      cover.search = "size=300&square=true";
      cover.hash = "";
      return cover;
    },
  };
}

/**
 * Where a Navidrome share's track keeps its cover. The address holds the
 * token that streams the track, so it is only ever fetched here, through the
 * public network proxy, and saved next to the prepared file.
 */
export function navidromeCover(
  track: Pick<TrackMetadata, "sourceId" | "sourceInput" | "canonicalUrl">,
) {
  if (!track.sourceId.startsWith("navidrome:")) return;
  const share = navidromeShare(parseHttpUrl(track.sourceInput));
  const token = parseHttpUrl(track.canonicalUrl)?.pathname.split("/").at(-1);
  if (!share || !token) return;
  return share.streamUrl(token).href === track.canonicalUrl
    ? share.coverUrl(token)
    : undefined;
}

export function parseNavidromeShareInfo(html: string) {
  const marker = "window.__SHARE_INFO__";
  const start = html.indexOf(marker);
  if (start < 0) return;
  const assignment = html.indexOf("=", start + marker.length);
  if (assignment < 0) return;
  const scriptEnd = html.indexOf("</script>", assignment);
  const raw = html
    .slice(assignment + 1, scriptEnd < 0 ? undefined : scriptEnd)
    .trim()
    .replace(/;+\s*$/, "");
  if (!raw || raw === "null" || raw === "undefined") return;
  try {
    let parsed: unknown = JSON.parse(raw);
    if (typeof parsed === "string") parsed = JSON.parse(parsed);
    if (!parsed || typeof parsed !== "object") return;
    const { id, description, tracks } = record(parsed);
    if (!Array.isArray(tracks)) return;
    const name = (value: unknown) =>
      typeof value === "string" ? clampName(value) : undefined;
    return {
      id: asString(id),
      description: asString(description),
      tracks: tracks.flatMap((track) => {
        const { id, title, artist, album, duration } = record(track);
        if (typeof id !== "string" || !id) return [];
        return [
          {
            id,
            title: name(title),
            artist: name(artist),
            album: name(album),
            duration:
              typeof duration === "number"
                ? duration
                : typeof duration === "string" && duration.trim()
                  ? Number(duration)
                  : undefined,
          },
        ];
      }),
    };
  } catch {
    return;
  }
}

// YouTube's bot check is passing: the same request a moment later mostly gets
// through, so an extraction it stops is tried again before it fails.
const botCheckRetries = 2;
const botCheckPause = 1_500;

/** What a command is run with, beyond its arguments. */
type RunOptions = {
  /** A size-limited copy of a direct audio response for ffprobe. */
  stdin?: Response;
  /** The whole environment, in place of this process's. */
  env?: Record<string, string | undefined>;
  /** The size the files it downloads may reach before it is stopped. */
  limit?: DownloadLimit;
};

/**
 * The files a download writes, the size they may reach together, and what
 * to say when they pass it.
 */
type DownloadLimit = {
  directory: string;
  prefix: string;
  bytes: number;
  message: string;
};

/** A download stopped for passing its size limit as it came down. */
class DownloadLimitError extends TrackError {}

export async function run(
  command: string[],
  timeout: number,
  signal?: AbortSignal,
  options: RunOptions = {},
) {
  for (let attempt = 0; ; attempt++) {
    try {
      return await runOnce(command, timeout, signal, options);
    } catch (error) {
      // yt-dlp leaves what it had fetched when it fails or is stopped, and
      // the attempt after this one is measured on its own.
      if (options.limit) await removeDownload(options.limit);
      if (
        signal?.aborted ||
        command[0] !== "yt-dlp" ||
        attempt >= botCheckRetries ||
        !isBotCheck(error)
      )
        throw error;
      log.warn(
        { event: "bot_check_retry", attempt: attempt + 1 },
        "Retrying extraction after YouTube's bot check",
      );
      await delay(botCheckPause * (attempt + 1), undefined, { signal }).catch(
        () => {
          throw new TrackError("Track preparation cancelled");
        },
      );
    }
  }
}

export function isBotCheck(error: unknown) {
  return /not a bot/i.test(trackFailureDetail(error) ?? "");
}

/** How often a download's files are measured against its limit. */
const downloadLimitPollMs = 500;
/** How long a stopped command's output is waited on once it has exited. */
const stoppedOutputWaitMs = 1_000;

/**
 * What a download has fetched so far: its files' sizes together, while one
 * of them is still coming down. Once none is, yt-dlp is merging or remuxing
 * them, which doubles what is on disk without fetching anything.
 */
async function downloadedBytes({ directory, prefix }: DownloadLimit) {
  try {
    const names = (await readdir(directory)).filter((name) =>
      name.startsWith(prefix),
    );
    if (!names.some((name) => name.includes(".part"))) return 0;
    const sizes = await Promise.all(
      names.map((name) =>
        stat(`${directory}/${name}`).then(
          (file) => file.size,
          () => 0,
        ),
      ),
    );
    return sizes.reduce((total, size) => total + size, 0);
  } catch {
    return 0;
  }
}

/** Removes what a failed or stopped download left in its directory. */
async function removeDownload({ directory, prefix }: DownloadLimit) {
  const names = await readdir(directory).catch(() => []);
  await Promise.all(
    names
      .filter((name) => name.startsWith(prefix))
      .map((name) => rm(`${directory}/${name}`, { force: true })),
  );
}

/** Reads a pipe to its end, or until it is told to stop. */
function collect(stream: ReadableStream<Uint8Array>) {
  const reader = stream.getReader();
  const chunks: Uint8Array[] = [];
  const ended = (async () => {
    for (;;) {
      const { done, value } = await reader.read();
      if (done) return true;
      chunks.push(value);
    }
  })().catch(() => false);
  return {
    ended,
    stop: () => reader.cancel().catch(() => undefined),
    text: () => new TextDecoder().decode(Buffer.concat(chunks)),
  };
}

async function runOnce(
  command: string[],
  timeout: number,
  signal?: AbortSignal,
  { env, limit, stdin }: RunOptions = {},
) {
  if (signal?.aborted) throw new TrackError("Track preparation cancelled");
  // In a process group of its own, so that stopping it stops what it started
  // as well: yt-dlp hands some downloads to an ffmpeg that would otherwise
  // outlive it, writing to disk and holding these pipes open.
  const child = Bun.spawn(command, {
    stdin: stdin ?? "ignore",
    stdout: "pipe",
    stderr: "pipe",
    detached: true,
    ...(env ? { env } : {}),
  });
  const stdout = collect(child.stdout);
  const stderr = collect(child.stderr);
  const stopped = Promise.withResolvers<void>();
  let stopping = false;
  let settled = false;
  let tooLarge = false;
  const stop = () => {
    if (stopping || settled) return;
    stopping = true;
    try {
      process.kill(-child.pid, "SIGKILL");
    } catch {
      child.kill("SIGKILL");
    }
    stopped.resolve();
  };
  const timer = setTimeout(stop, timeout);
  signal?.addEventListener("abort", stop, { once: true });
  const watch =
    limit &&
    setInterval(async () => {
      if ((await downloadedBytes(limit)) <= limit.bytes) return;
      if (stopping || settled) return;
      tooLarge = true;
      stop();
    }, downloadLimitPollMs);
  const output = Promise.all([stdout.ended, stderr.ended]);
  let code: number;
  try {
    await Promise.race([Promise.all([output, child.exited]), stopped.promise]);
    code = await child.exited;
    // Once stopped, a process that left the group may still hold the pipes,
    // so what is left in them is read, and they are not waited on to close.
    if (stopping) {
      await Promise.race([output, Bun.sleep(stoppedOutputWaitMs)]);
      await Promise.all([stdout.stop(), stderr.stop()]);
    }
  } finally {
    settled = true;
    clearTimeout(timer);
    clearInterval(watch);
    signal?.removeEventListener("abort", stop);
  }
  if (signal?.aborted) throw new TrackError("Track preparation cancelled");
  if (tooLarge) throw new DownloadLimitError(limit!.message);
  // Timed out, even when it exited cleanly and what it started held the
  // pipes until then.
  if (code || stopping || !(await output).every(Boolean))
    throw extractorFailure(stderr.text());
  return { stdout: stdout.text(), stderr: stderr.text() };
}
