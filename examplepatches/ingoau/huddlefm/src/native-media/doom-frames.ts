import { doomHeight, doomWidth } from "./doom-engine.ts";

/** Enough that the one being read isn't written to again until much later. */
const slots = 3;
const pixelsPerFrame = doomWidth * doomHeight;

/**
 * Doom's newest frame in shared memory, written by the game's worker and
 * read by the video worker, whose frame rates differ: a frame that is not
 * read in time is left out.
 */
export class DoomFrames {
  /** How many frames have been written. */
  private count: Int32Array;
  private pixels: Uint32Array;

  constructor(
    readonly buffer = new SharedArrayBuffer(4 + slots * pixelsPerFrame * 4),
  ) {
    this.count = new Int32Array(buffer, 0, 1);
    this.pixels = new Uint32Array(buffer, 4);
  }

  /** The number of the newest frame, or 0 before there is one. */
  get latest() {
    return Atomics.load(this.count, 0);
  }

  write(frame: Uint32Array) {
    const next = this.latest + 1;
    this.pixels.set(frame, (next % slots) * pixelsPerFrame);
    Atomics.store(this.count, 0, next);
  }

  /** Copies the newest frame into `target`, and says which it was. */
  read(target: Uint32Array) {
    for (;;) {
      const latest = this.latest;
      const start = (latest % slots) * pixelsPerFrame;
      target.set(this.pixels.subarray(start, start + pixelsPerFrame));
      // Two frames on, the next may have been written over this one.
      if (this.latest < latest + 2) return latest;
    }
  }
}
