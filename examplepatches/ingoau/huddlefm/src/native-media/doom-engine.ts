import { doomButtons, doomTicRate, type DoomButtonId } from "../doom.ts";

/** Doom draws at this size, for a 4:3 screen whose pixels are not square. */
export const doomWidth = 320;
export const doomHeight = 200;

type DoomExports = {
  memory: WebAssembly.Memory;
  initGame(): void;
  tickGame(): void;
  reportKeyDown(key: number): void;
  reportKeyUp(key: number): void;
  [key: `KEY_${string}`]: WebAssembly.Global;
};

/** Holds keys down for as many tics as the buttons pressed ask for. */
export class DoomKeys {
  private held = new Map<string, number>();
  private down = new Set<string>();

  constructor(private report: (key: string, down: boolean) => void) {}

  /** Holds a button's key for a while, or for longer if it is held already. */
  press(id: DoomButtonId) {
    const { key, tics, longest } = doomButtons[id];
    this.hold(
      key,
      Math.min(longest, Math.max(0, this.held.get(key) ?? 0) + tics),
    );
  }

  hold(key: string, tics: number) {
    this.held.set(key, tics);
    this.set(key, true);
  }

  /**
   * Called before Doom runs some tics, which is one unless it fell behind:
   * lets go of the keys whose time is up. However many it is, a key just
   * pressed is held through them, or Doom would never see it.
   */
  tick(running = 1) {
    for (const [key, tics] of this.held)
      if (tics > 0) this.held.set(key, tics - running);
      else {
        this.held.delete(key);
        this.set(key, false);
      }
    // Always running, but not while turning, which running speeds up too.
    this.set(
      "KEY_SHIFT",
      this.held.has("KEY_UPARROW") &&
        !this.held.has("KEY_LEFTARROW") &&
        !this.held.has("KEY_RIGHTARROW"),
    );
  }

  private set(key: string, down: boolean) {
    if (down === this.down.has(key)) return;
    if (down) this.down.add(key);
    else this.down.delete(key);
    this.report(key, down);
  }
}

/** Reads of the clock in one tick after which Doom is waiting, not working. */
const busyReads = 64;

/**
 * The Doom engine, https://github.com/jacobenget/doom.wasm, which has the
 * shareware episode built in: a WebAssembly module with no access to
 * anything but the functions here. It has no sound.
 */
export class DoomEngine {
  private exports!: DoomExports;
  readonly keys = new DoomKeys((key, down) => {
    const code = Number(this.exports[key as `KEY_${string}`]!.value);
    if (down) this.exports.reportKeyDown(code);
    else this.exports.reportKeyUp(code);
  });
  /** The tic Doom has run to, by the clock. */
  private tic = 0;
  private reads = 0;
  private error: string | undefined;

  private constructor(private now: () => number) {}

  static async load(
    bytes: BufferSource,
    options: {
      /** Each frame, as RGBA, to be copied before this returns. */
      onFrame: (pixels: Uint32Array) => void;
      now?: () => number;
      /** Passes a millisecond while Doom waits for its clock to move. */
      wait?: () => void;
    },
  ) {
    const now = options.now ?? (() => performance.now());
    const engine = new DoomEngine(now);
    const pixels = new Uint32Array(doomWidth * doomHeight);
    let width = 0;
    let height = 0;
    const module = await WebAssembly.compile(bytes);
    const instance = await WebAssembly.instantiate(module, {
      loading: {
        onGameInit(screenWidth: number, screenHeight: number) {
          width = screenWidth;
          height = screenHeight;
        },
        // Leaving these be loads the shareware episode.
        wadSizes() {},
        readWads() {},
      },
      ui: {
        drawFrame(at: number) {
          const screen = new Uint32Array(
            engine.exports.memory.buffer,
            at,
            width * height,
          );
          // The engine doubles Doom's pixels, and has blue where we want red.
          const across = width / doomWidth;
          const down = height / doomHeight;
          for (let y = 0, to = 0; y < doomHeight; y++) {
            const row = y * down * width;
            for (let x = 0; x < doomWidth; x++) {
              const bgra = screen[row + x * across]!;
              pixels[to++] =
                0xff000000 |
                ((bgra & 0xff) << 16) |
                (bgra & 0xff00) |
                ((bgra >>> 16) & 0xff);
            }
          }
          options.onFrame(pixels);
        },
      },
      runtimeControl: {
        // Doom waits for its next tic, and through the melt between screens,
        // by reading the clock over and over, which would take a whole core.
        timeInMilliseconds() {
          if (++engine.reads > busyReads) options.wait?.();
          return BigInt(Math.floor(now()));
        },
      },
      console: {
        onInfoMessage() {},
        onErrorMessage(at: number, length: number) {
          const text = new TextDecoder()
            .decode(new Uint8Array(engine.exports.memory.buffer, at, length))
            .trim();
          // An error is followed by an empty one.
          if (text) engine.error = text;
        },
      },
      // Games aren't saved.
      gameSaving: {
        sizeOfSaveGame: () => 0,
        readSaveGame: () => 0,
        writeSaveGame: () => 0,
      },
    });
    engine.exports = instance.exports as unknown as DoomExports;
    engine.run(() => engine.exports.initGame());
    engine.tic = engine.clockTic();
    return engine;
  }

  /** Runs the game to now, with the keys held that should be. */
  tick() {
    // Doom waits for the next tic if it is up to date, so it always runs one.
    const clock = this.clockTic();
    const running = Math.max(1, clock - this.tic);
    this.tic = Math.min(this.tic + running, clock + 1);
    this.keys.tick(running);
    this.run(() => this.exports.tickGame());
  }

  private clockTic() {
    return Math.floor((this.now() * doomTicRate) / 1_000);
  }

  private run(step: () => void) {
    this.reads = 0;
    this.error = undefined;
    try {
      step();
    } catch (error) {
      // What Doom said on its way out tells more than the trap does.
      throw this.error ? new Error(this.error, { cause: error }) : error;
    }
  }
}

/** The key presses that go from the title to the start of the first level. */
const openingKeys = [
  "KEY_ENTER", // opens the menu
  "KEY_ENTER", // New Game
  "KEY_ENTER", // Knee-Deep in the Dead
  "KEY_UPARROW",
  "KEY_UPARROW", // from Hurt Me Plenty to I'm Too Young to Die
  "KEY_ENTER",
];
const openingHold = 2;
const openingGap = 4;
/** Tics the title is up for before the menu, and the level before play. */
const titleTics = 25;
const settleTics = 5;

/**
 * Ticks through the title and the menus into the first level. Presses from
 * Slack wait until it is done, or they would go to the menus.
 */
export class DoomOpening {
  private tics = 0;

  constructor(private engine: DoomEngine) {}

  /** Runs one tic; true once the level is being played. */
  tick() {
    const step = this.tics++ - titleTics;
    const each = openingHold + openingGap;
    if (step >= 0 && step % each === 0) {
      const key = openingKeys[step / each];
      if (key) this.engine.keys.hold(key, openingHold);
    }
    this.engine.tick();
    return step >= openingKeys.length * each + settleTics;
  }
}
