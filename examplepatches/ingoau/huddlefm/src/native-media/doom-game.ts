import type { DoomButtonId } from "../doom.ts";
import { DoomFrames } from "./doom-frames.ts";

export type ToDoomWorker =
  | { type: "start"; path: string; frames: SharedArrayBuffer }
  | { type: "press"; button: DoomButtonId };

export type FromDoomWorker =
  // The engine is there and works; the title follows at once.
  | { type: "loaded" }
  | { type: "started" }
  // The engine could not be loaded, or stopped with an error.
  | { type: "failed"; error: string };

/** Where the Docker image has the engine. */
export const doomPath = () => process.env.DOOM_WASM || "/opt/doom/doom.wasm";

/** A game that draws nothing for this long has hung. */
const stallMs = 10_000;

/** One game of Doom, in a worker of its own. */
export class DoomGame {
  /**
   * Whether a game has hung in this process. Its thread may still be spinning,
   * as a worker can't be stopped in the middle of a WebAssembly call, so there
   * should not be more of them.
   */
  static hung = false;
  readonly frames = new DoomFrames();
  private loaded = false;
  private worker: Worker;
  private watchdog: ReturnType<typeof setInterval>;
  private over = false;

  constructor(
    private events: {
      /** The game is about to draw its title. */
      onLoaded(): void;
      /** The first level is up, and presses now count. */
      onStarted(): void;
      /** The game stopped by itself, and is gone. */
      onFailed(error: string): void;
    },
    path = doomPath(),
    stall = stallMs,
  ) {
    const worker = new Worker(new URL("./doom-worker.ts", import.meta.url));
    this.worker = worker;
    worker.addEventListener("message", (event) => {
      const message = (event as MessageEvent<FromDoomWorker>).data;
      if (this.over) return;
      if (message.type === "loaded") {
        this.loaded = true;
        this.events.onLoaded();
      } else if (message.type === "started") this.events.onStarted();
      else this.fail(message.error);
    });
    worker.addEventListener("error", (event) => {
      event.preventDefault();
      this.fail((event as ErrorEvent).message);
    });
    worker.addEventListener("close", () => this.fail("worker exited"));
    let seen = 0;
    this.watchdog = setInterval(() => {
      const { latest } = this.frames;
      if (latest === seen) {
        DoomGame.hung ||= this.loaded;
        this.fail("Doom stopped responding");
      }
      seen = latest;
    }, stall);
    this.send({ type: "start", path, frames: this.frames.buffer });
  }

  press(button: DoomButtonId) {
    if (!this.over) this.send({ type: "press", button });
  }

  stop() {
    if (this.over) return;
    this.over = true;
    clearInterval(this.watchdog);
    this.worker.terminate();
  }

  private fail(error: string) {
    if (this.over) return;
    this.stop();
    this.events.onFailed(error);
  }

  private send(message: ToDoomWorker) {
    this.worker.postMessage(message);
  }
}
