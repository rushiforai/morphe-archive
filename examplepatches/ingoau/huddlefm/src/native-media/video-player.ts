import {
  ffmpegEnv,
  FfmpegLog,
  ffmpegLogArgs,
  inputArgs,
  stopFfmpeg,
  type StreamInput,
} from "./decoder.ts";
import { frameBytes, type FeedInput } from "./video-feed.ts";

/** A video for the screen share: the playing entry's file, and its captions. */
export type VideoSource = {
  /** Which entry the playback clock must be on for this to show. */
  key: number;
  url: string;
  /** An SRT file to burn in while captions are on. */
  subtitles?: string;
  /** How to read a stream, as the audio does. */
  input?: StreamInput;
};

export type PlayerFormat = { width: number; height: number; fps: number };

/** Decoded frames the player keeps ahead of what it shows. */
const aheadFrames = 12;
/** A jump this far ahead of what is decoded seeks instead of catching up. */
const seekAheadSeconds = 5;
/** A jump back further than this seeks. */
const seekBackSeconds = 1;

// Captions in a plain subtitle style, unlike the lyrics: white on a
// semi-transparent black box at the bottom, in the Noto Sans the image has.
// Sizes are in the subtitles filter's 384x288 script space.
const captionStyle = [
  "FontName=Noto Sans",
  "Fontsize=18",
  "PrimaryColour=&H00FFFFFF",
  "OutlineColour=&H59000000",
  "BackColour=&H59000000",
  "BorderStyle=3",
  "Outline=2",
  "Shadow=0",
  "Alignment=2",
  "MarginV=14",
].join(",");

// Paths go into an ffmpeg filter graph, where quotes, colons, commas and
// backslashes mean something. Prepared files never have them.
const safeFilterPath = /^[\w./-]+$/;

/** The filter graph that turns a video into the share's frames. */
export function playerFilter(
  format: PlayerFormat,
  startSeconds: number,
  subtitles?: string,
) {
  const { width, height, fps } = format;
  return [
    // -ss before -i restarts the clock at zero; the subtitles need it on the
    // video's own timeline.
    ...(startSeconds > 0 ? [`setpts=PTS+${startSeconds.toFixed(3)}/TB`] : []),
    `fps=${fps}`,
    `scale=${width}:${height}:force_original_aspect_ratio=decrease`,
    `pad=${width}:${height}:(ow-iw)/2:(oh-ih)/2:color=black`,
    "setsar=1",
    ...(subtitles && safeFilterPath.test(subtitles)
      ? [`subtitles=filename='${subtitles}':force_style='${captionStyle}'`]
      : []),
    // Back to zero, or ffmpeg pads the gap before the first frame with copies
    // of it.
    ...(startSeconds > 0 ? ["setpts=PTS-STARTPTS"] : []),
    "format=yuv420p",
  ].join(",");
}

export function decoderArgs(
  url: string,
  format: PlayerFormat,
  startSeconds: number,
  subtitles?: string,
  input?: StreamInput,
) {
  return [
    "ffmpeg",
    ...ffmpegLogArgs,
    // A couple of threads keep a 1080p source well ahead of the clock, and
    // leave the rest of the machine to the encoders and the other sessions.
    "-threads",
    "2",
    "-filter_threads",
    "1",
    ...inputArgs(url, startSeconds, input),
    "-map",
    "0:v:0",
    "-an",
    "-sn",
    "-dn",
    "-vf",
    playerFilter(format, startSeconds, subtitles),
    // The fps filter already made the frames even; nothing to add or drop.
    "-fps_mode",
    "passthrough",
    "-f",
    "rawvideo",
    "pipe:1",
  ];
}

/** Raw frames of one video, from `start` seconds at a fixed frame rate. */
export interface FrameDecoder {
  /** Where the first frame is, in seconds. */
  readonly start: number;
  /** Decoded frames not yet taken, oldest first, numbered from the start. */
  readonly frames: { index: number; data: Buffer }[];
  /** The number of the last frame decoded so far, or -1. */
  readonly decoded: number;
  /** Every frame has been decoded. */
  readonly finished: boolean;
  /** Why decoding failed, once it has. */
  readonly error: string | undefined;
  /** Where the input's timestamps start, once known; see FfmpegLog. */
  readonly streamStart?: number;
  /** Takes back a frame that is no longer shown, to decode into again. */
  recycle?(data: Buffer): void;
  close(): void;
}

export type FrameDecoderFactory = (
  url: string,
  startSeconds: number,
  subtitles: string | undefined,
  input?: StreamInput,
) => FrameDecoder;

/** Decodes a video's frames with ffmpeg, a few ahead of where they show. */
export class FfmpegFrameDecoder implements FrameDecoder {
  readonly frames: { index: number; data: Buffer }[] = [];
  decoded = -1;
  finished = false;
  error: string | undefined;
  private closed = false;
  private process: Bun.Subprocess<"ignore", "pipe", "pipe">;
  private reader: ReadableStreamDefaultReader<Uint8Array>;
  private log: FfmpegLog;
  private frameSize: number;
  /** Memory of frames that were shown and given back, for the next ones. */
  private spare: ArrayBuffer[] = [];

  constructor(
    url: string,
    readonly start: number,
    subtitles: string | undefined,
    format: PlayerFormat,
    /** The running ffmpeg's pid, or undefined once it is gone. */
    private onProcess: (pid: number | undefined) => void = () => {},
    input?: StreamInput,
  ) {
    const frames: FeedInput = { ...format, pixelFormat: "yuv420p" };
    this.frameSize = frameBytes(frames);
    this.process = Bun.spawn(
      decoderArgs(url, format, start, subtitles, input),
      {
        stdin: "ignore",
        stdout: "pipe",
        stderr: "pipe",
        env: ffmpegEnv(input),
      },
    );
    this.log = new FfmpegLog(this.process.stderr);
    this.reader = this.process.stdout.getReader();
    onProcess(this.process.pid);
    void this.process.exited.then(() => {
      if (!this.closed) this.onProcess(undefined);
    });
    void this.pump();
  }

  get streamStart() {
    return this.log.start;
  }

  close() {
    if (this.closed) return;
    this.closed = true;
    this.frames.length = 0;
    this.spare.length = 0;
    stopFfmpeg(this.process, this.reader);
    this.onProcess(undefined);
  }

  recycle(data: Buffer) {
    if (
      this.closed ||
      data.byteOffset !== 0 ||
      data.buffer.byteLength !== this.frameSize ||
      this.spare.length > aheadFrames
    )
      return;
    this.spare.push(data.buffer as ArrayBuffer);
  }

  /**
   * Somewhere to decode the next frame: given-back memory when there is
   * some, as a new Buffer all the same, so a frame is never the same object
   * as one before it, which is how the feed and the progress bar tell them
   * apart.
   */
  private nextFrame() {
    const memory = this.spare.pop() ?? new ArrayBuffer(this.frameSize);
    return Buffer.from(memory, 0, this.frameSize);
  }

  private async pump() {
    const reader = this.reader;
    let frame = this.nextFrame();
    let filled = 0;
    try {
      while (!this.closed) {
        while (!this.closed && this.frames.length >= aheadFrames)
          await Bun.sleep(5);
        if (this.closed) break;
        const { value, done } = await reader.read();
        if (done) break;
        let offset = 0;
        while (offset < value.length) {
          const take = Math.min(this.frameSize - filled, value.length - offset);
          frame.set(value.subarray(offset, offset + take), filled);
          filled += take;
          offset += take;
          if (filled === this.frameSize) {
            this.frames.push({ index: ++this.decoded, data: frame });
            frame = this.nextFrame();
            filled = 0;
          }
        }
      }
    } catch (error) {
      if (!this.closed) this.error = String(error);
    }
    if (this.closed) return;
    const exitCode = await this.process.exited;
    if (exitCode !== 0 && !this.closed) {
      await this.log.done;
      this.error = this.log.lastError || `ffmpeg exited with ${exitCode}`;
    }
    this.finished = true;
  }
}

/**
 * The picture for the screen share while a video plays. Follows the audio's
 * playback clock rather than its own: each call names where the audio is, and
 * gets the frame for that moment, so pausing, seeking and a slow start all
 * stay in step with what is heard. Seeks restart the decoder there; a frame
 * that is not decoded yet leaves the last one up.
 */
export class VideoPlayer {
  private source: VideoSource | undefined;
  private captions = false;
  private decoder: FrameDecoder | undefined;
  private current: Buffer | undefined;
  private shownIndex = -1;
  private lastPosition = 0;
  private failedKey: number | undefined;

  constructor(
    private format: PlayerFormat,
    private onError: (message: string) => void,
    private factory: FrameDecoderFactory = (url, start, subtitles, input) =>
      new FfmpegFrameDecoder(url, start, subtitles, format, undefined, input),
  ) {}

  /** A frame is up for the current source. */
  get ready() {
    return Boolean(this.current) && this.failedKey !== this.source?.key;
  }

  get key() {
    return this.source?.key;
  }

  /** The source is a live stream, which has no end to measure against. */
  get live() {
    return Boolean(this.source?.input?.live);
  }

  setSource(source: VideoSource | undefined) {
    if (
      source?.key === this.source?.key &&
      source?.url === this.source?.url &&
      source?.subtitles === this.source?.subtitles &&
      JSON.stringify(source?.input) === JSON.stringify(this.source?.input)
    )
      return;
    this.closeDecoder();
    this.source = source;
    this.current = undefined;
    this.shownIndex = -1;
    this.lastPosition = 0;
  }

  setCaptions(on: boolean) {
    if (on === this.captions) return;
    this.captions = on;
    // Captions are burned in, so the decoder starts again with or without
    // them where the picture is.
    if (this.decoder) this.restart(this.lastPosition);
  }

  /**
   * The frame for `position` seconds into the entry `key` is playing, or the
   * last one shown while that frame is still being decoded. For a live
   * stream, `audioStart` is where the audio's timestamps started, which
   * lines the picture up with it.
   */
  frame(
    position: number | undefined,
    key: number | undefined,
    audioStart?: number,
  ) {
    const source = this.source;
    if (!source || key !== source.key || position === undefined)
      return this.current;
    if (this.failedKey === source.key) return undefined;
    const rejoined = position < this.lastPosition - seekBackSeconds;
    this.lastPosition = position;
    let decoder = this.decoder;
    if (decoder?.error) {
      this.failedKey = source.key;
      this.onError(decoder.error);
      this.closeDecoder();
      return undefined;
    }
    if (source.input?.live)
      return this.liveFrame(position, audioStart, rejoined);
    const target = decoder
      ? Math.floor((position - decoder.start) * this.format.fps + 1e-6)
      : -1;
    // Half a second of slack: the clock can read a little before where the
    // decoder was started.
    if (
      !decoder ||
      target < -this.format.fps / 2 ||
      target < this.shownIndex - seekBackSeconds * this.format.fps ||
      (!decoder.finished &&
        target > decoder.decoded + seekAheadSeconds * this.format.fps)
    ) {
      decoder = this.restart(position);
      return this.current;
    }
    this.advance(decoder, target);
    return this.current;
  }

  /**
   * A live stream cannot seek: the decoder joins wherever the stream is, and
   * so did the audio, so the two are lined up by where each one's
   * timestamps started. A picture ahead of the sound waits; one behind
   * catches up by dropping frames. The audio going back means it joined the
   * stream again, after a pause, and the picture does too.
   */
  private liveFrame(
    position: number,
    audioStart: number | undefined,
    rejoined: boolean,
  ) {
    let decoder = this.decoder;
    if (!decoder || rejoined) decoder = this.restart(0);
    const videoStart = decoder.streamStart;
    if (audioStart === undefined || videoStart === undefined)
      // Not lined up yet: show nothing new rather than the wrong moment.
      return this.current;
    const target = Math.floor(
      (position + audioStart - videoStart) * this.format.fps + 1e-6,
    );
    this.advance(decoder, target);
    return this.current;
  }

  /**
   * Shows the last frame up to `target`, handing the ones it passes back to
   * the decoder. A frame on its way to the encoder is safe: the feed asks
   * for no frame while one is still going in.
   */
  private advance(decoder: FrameDecoder, target: number) {
    const frames = decoder.frames;
    while (frames.length && frames[0]!.index <= target) {
      const next = frames.shift()!;
      if (this.current) decoder.recycle?.(this.current);
      this.current = next.data;
      this.shownIndex = next.index;
    }
  }

  /** Lets the decoder go while nothing shows the video; it starts again. */
  release() {
    this.closeDecoder();
    this.current = undefined;
    this.shownIndex = -1;
  }

  stop() {
    this.release();
    this.source = undefined;
  }

  private restart(position: number) {
    this.closeDecoder();
    const source = this.source!;
    const start = Math.max(0, position);
    this.decoder = this.factory(
      source.url,
      start,
      this.captions ? source.subtitles : undefined,
      source.input,
    );
    this.shownIndex = -1;
    return this.decoder;
  }

  private closeDecoder() {
    this.decoder?.close();
    this.decoder = undefined;
  }
}
