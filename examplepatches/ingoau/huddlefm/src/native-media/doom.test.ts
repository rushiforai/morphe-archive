import { afterAll, beforeAll, describe, expect, test } from "bun:test";
import { existsSync, mkdtempSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import type { DoomButtonId } from "../doom.ts";
import { DoomCard } from "./doom-card.ts";
import {
  DoomEngine,
  doomHeight,
  DoomKeys,
  DoomOpening,
  doomWidth,
} from "./doom-engine.ts";
import { DoomFrames } from "./doom-frames.ts";
import { DoomGame, doomPath } from "./doom-game.ts";
import { readLines } from "./session.ts";
import { cardSize } from "./video-format.ts";

describe("Doom's keys", () => {
  function setup() {
    const down = new Set<string>();
    const keys = new DoomKeys((key, pressed) => {
      // Each change is reported once.
      expect(down.has(key)).toBe(!pressed);
      if (pressed) down.add(key);
      else down.delete(key);
    });
    return {
      keys,
      down,
      /** How many tics the key is still held for. */
      ticsUntilUp(key: string) {
        let tics = 0;
        for (;;) {
          keys.tick();
          if (!down.has(key)) return tics;
          tics++;
        }
      },
    };
  }

  test("a press holds its key for a while, and then lets go", () => {
    const { keys, down, ticsUntilUp } = setup();
    keys.press("fire");
    expect([...down]).toEqual(["KEY_FIRE"]);
    expect(ticsUntilUp("KEY_FIRE")).toBe(10);
    expect([...down]).toEqual([]);
  });

  test("mashing holds it for longer, up to two seconds", () => {
    const { keys, ticsUntilUp } = setup();
    keys.press("strafe_left");
    keys.press("strafe_left");
    expect(ticsUntilUp("KEY_STRAFE_L")).toBe(28);
    for (let press = 0; press < 50; press++) keys.press("strafe_left");
    expect(ticsUntilUp("KEY_STRAFE_L")).toBe(70);
  });

  test("open is a tap, however often it is pressed", () => {
    const { keys, ticsUntilUp } = setup();
    for (let press = 0; press < 5; press++) keys.press("open");
    expect(ticsUntilUp("KEY_USE")).toBe(3);
  });

  test("tics Doom catches up on count, but it always sees the press", () => {
    const { keys, down } = setup();
    keys.press("turn_left");
    for (const held of [true, true, true, false]) {
      keys.tick(5);
      expect(down.has("KEY_LEFTARROW")).toBe(held);
    }
    keys.press("open");
    keys.tick(100);
    expect(down.has("KEY_USE")).toBeTrue();
    // What it was held for beyond its time doesn't shorten the next press.
    keys.press("open");
    keys.tick();
    keys.tick();
    expect(down.has("KEY_USE")).toBeTrue();
    keys.tick();
    keys.tick();
    expect(down.has("KEY_USE")).toBeFalse();
  });

  test("different buttons combine", () => {
    const { keys, down } = setup();
    keys.press("fire");
    keys.press("strafe_right");
    keys.tick();
    expect([...down].sort()).toEqual(["KEY_FIRE", "KEY_STRAFE_R"]);
  });

  test("forward runs, but not while turning", () => {
    const { keys, down } = setup();
    keys.press("forward");
    keys.tick();
    expect(down.has("KEY_SHIFT")).toBeTrue();
    keys.press("turn_left");
    keys.tick();
    expect(down.has("KEY_SHIFT")).toBeFalse();
    expect(down.has("KEY_UPARROW")).toBeTrue();
    // The turn is over before the run is.
    for (let tic = 0; tic < 16; tic++) keys.tick();
    expect(down.has("KEY_LEFTARROW")).toBeFalse();
    expect(down.has("KEY_SHIFT")).toBeTrue();
  });
});

const red = 0xff0000ff;
const blue = 0xffff0000;
const frame = (colour: number) =>
  new Uint32Array(doomWidth * doomHeight).fill(colour);

test("the newest frame is read from the same memory it was written to", () => {
  const written = new DoomFrames();
  const read = new DoomFrames(written.buffer);
  const pixels = new Uint32Array(doomWidth * doomHeight);
  expect(read.latest).toBe(0);
  for (const colour of [red, blue, red, red, blue])
    written.write(frame(colour));
  expect(read.read(pixels)).toBe(5);
  expect(pixels[0]).toBe(blue);
  expect(pixels.at(-1)).toBe(blue);
});

describe("the tile", () => {
  const pixel = (tile: Buffer, x: number, y: number) =>
    tile.readUInt32LE((y * cardSize + x) * 4);
  const middle = cardSize / 2;

  test("shows the game across the middle, and black above it", () => {
    const frames = new DoomFrames();
    const card = new DoomCard(frames);
    frames.write(frame(red));
    const tile = card.rgba();
    expect(tile.length).toBe(cardSize * cardSize * 4);
    expect(pixel(tile, middle, middle)).toBe(red);
    expect(pixel(tile, 2, middle)).toBe(red);
    expect(pixel(tile, cardSize - 3, middle)).toBe(red);
    expect(pixel(tile, middle, 10)).toBe(0xff000000);
  });

  test("is drawn again only for a new frame or press", () => {
    const frames = new DoomFrames();
    const card = new DoomCard(frames);
    frames.write(frame(red));
    const first = card.rgba();
    // The encoder skips a tile that is the same buffer as the last.
    expect(card.rgba()).toBe(first);
    card.press("Ada", "fire");
    const pressed = card.rgba();
    expect(pressed).not.toBe(first);
    expect(pressed.equals(first)).toBeFalse();
    expect(card.rgba()).toBe(pressed);
    frames.write(frame(blue));
    expect(pixel(card.rgba(), middle, middle)).toBe(blue);
  });

  test("keeps any name out of the game and off the edges", () => {
    const frames = new DoomFrames();
    const card = new DoomCard(frames);
    frames.write(frame(red));
    const long = "W".repeat(200);
    for (const button of ["fire", "open", "back"] satisfies DoomButtonId[])
      card.press(long, button);
    const tile = card.rgba();
    const bar = cardSize - 10;
    for (let y = 0; y < cardSize; y++)
      for (const x of [0, cardSize - 1])
        expect(pixel(tile, x, y)).toBeOneOf([red, 0xff000000]);
    expect(pixel(tile, middle, middle + cardSize * 0.37)).toBe(red);
    expect(pixel(tile, middle, bar)).toBe(0xff000000);
  });

  test("keeps accents stacked on a name out of the game", () => {
    const frames = new DoomFrames();
    const card = new DoomCard(frames);
    frames.write(frame(red));
    const above = card.rgba().subarray(0, 460 * cardSize * 4);
    card.press(`A${"\u0301".repeat(120)}`, "fire");
    expect(card.rgba().subarray(0, above.length).equals(above)).toBeTrue();
  });
});

test("an engine that isn't there fails cleanly", async () => {
  const failed = Promise.withResolvers<string>();
  const game = new DoomGame(
    { onLoaded() {}, onStarted() {}, onFailed: failed.resolve },
    "/nonexistent/doom.wasm",
  );
  expect(await failed.promise).toContain("/nonexistent/doom.wasm");
  game.press("fire");
  game.stop();
});

describe("a stand-in for the engine", () => {
  const directory = mkdtempSync(join(tmpdir(), "huddlefm-doom-"));
  const path = join(directory, "idle.wasm");
  afterAll(() => rmSync(directory, { recursive: true }));
  beforeAll(async () => {
    // A module whose initGame and tickGame do nothing.
    const idle = [
      [0x00, 0x61, 0x73, 0x6d, 0x01, 0x00, 0x00, 0x00],
      [0x01, 0x04, 0x01, 0x60, 0x00, 0x00],
      [0x03, 0x02, 0x01, 0x00],
      [0x07, 0x17, 0x02],
      [0x08, ...Buffer.from("initGame"), 0x00, 0x00],
      [0x08, ...Buffer.from("tickGame"), 0x00, 0x00],
      [0x0a, 0x04, 0x01, 0x02, 0x00, 0x0b],
    ].flat();
    await Bun.write(path, new Uint8Array(idle));
  });

  test("a game that draws nothing is given up on", async () => {
    let loaded = false;
    const failed = Promise.withResolvers<string>();
    const game = new DoomGame(
      {
        onLoaded: () => void (loaded = true),
        onStarted() {},
        onFailed: failed.resolve,
      },
      path,
      400,
    );
    expect(await failed.promise).toBe("Doom stopped responding");
    expect(loaded).toBeTrue();
    expect(DoomGame.hung).toBeTrue();
    game.stop();
  });

  test("the media process outlives a game that fails, and one that never loads", async () => {
    for (const engine of ["/nonexistent/doom.wasm", path]) {
      const media = mediaProcess(engine);
      try {
        media.send({ type: "doom", on: true });
        await media.next("doom_failed");
        media.send({ type: "doom", on: true });
        await media.next("doom_failed");
        media.send({ type: "leave" });
        expect(await media.exited).toBe(0);
      } finally {
        media.stop();
      }
    }
  }, 20_000);
});

/** The real media process, joining a Chime that never answers. */
function mediaProcess(engine: string) {
  const chime = Bun.serve({
    port: 0,
    hostname: "127.0.0.1",
    fetch: (request, server) =>
      server.upgrade(request, {
        headers: { "Sec-WebSocket-Protocol": "_aws_wt_session" },
      })
        ? undefined
        : new Response("upgrade failed", { status: 400 }),
    websocket: { message() {} },
  });
  const child = Bun.spawn([process.execPath, `${import.meta.dir}/main.ts`], {
    stdin: "pipe",
    stdout: "pipe",
    stderr: "ignore",
    env: { ...process.env, DOOM_WASM: engine },
  });
  const events: string[] = [];
  let arrived = Promise.withResolvers<void>();
  void readLines(child.stdout, (line) => {
    const { type } = JSON.parse(line) as { type?: string };
    if (!type) return;
    events.push(type);
    arrived.resolve();
  });
  const send = (message: unknown) => {
    child.stdin.write(`${JSON.stringify(message)}\n`);
    void child.stdin.flush();
  };
  send({
    type: "bootstrap",
    payload: {
      sessionId: "media",
      meeting: {
        MediaPlacement: {
          SignalingUrl: `ws://127.0.0.1:${chime.port}/`,
          AudioHostUrl: "",
        },
      },
      attendee: { AttendeeId: "bot", JoinToken: "token" },
      initialVolume: 0.5,
      duckingMode: "gentle",
      video: { width: 1280, height: 720, fps: 30 },
    },
  });
  return {
    send,
    exited: child.exited,
    /** Waits for the next event of this type, passing over the others. */
    async next(type: string) {
      for (;;) {
        const event = events.shift();
        if (event === type) return;
        if (event) continue;
        arrived = Promise.withResolvers();
        await arrived.promise;
      }
    },
    stop() {
      child.kill("SIGKILL");
      void chime.stop(true);
    },
  };
}

// These need the engine, which only the Docker image has. DOOM_WASM is where
// a copy is; the Dockerfile says which it should be.
describe.skipIf(!existsSync(doomPath()))("the engine", () => {
  /** With the game run `step` tics at a time. */
  async function load(step = 1) {
    let now = 0;
    const frames = new DoomFrames();
    const engine = await DoomEngine.load(
      await Bun.file(doomPath()).arrayBuffer(),
      {
        onFrame: (pixels) => frames.write(pixels),
        now: () => now,
        wait: () => now++,
      },
    );
    const opening = new DoomOpening(engine);
    let tics = 0;
    do now += 1_000 / 35;
    while (!opening.tick() && ++tics < 500);
    const picture = () => {
      const pixels = new Uint32Array(doomWidth * doomHeight);
      frames.read(pixels);
      return pixels;
    };
    const run = (count: number) => {
      for (let tic = 0; tic < count; tic += step) {
        now += (step * 1_000) / 35;
        engine.tick();
      }
    };
    return { engine, tics, picture, run };
  }

  /** The share of the view, above the status bar, that differs. */
  function changed(before: Uint32Array, after: Uint32Array) {
    const view = doomWidth * 160;
    let count = 0;
    for (let at = 0; at < view; at++) if (before[at] !== after[at]) count++;
    return count / view;
  }

  test("goes through the menus to a level that stands still", async () => {
    const { tics, picture, run } = await load();
    expect(tics).toBeLessThan(200);
    run(35);
    const before = picture();
    run(35);
    // The demo Doom plays by itself behind the title would be moving.
    expect(changed(before, picture())).toBeLessThan(0.05);
  });

  test.each(["turn_left", "turn_right", "forward", "strafe_left"] as const)(
    "%s moves the marine",
    async (button) => {
      const { engine, picture, run } = await load();
      run(35);
      const before = picture();
      engine.keys.press(button);
      run(40);
      expect(changed(before, picture())).toBeGreaterThan(0.3);
    },
  );

  test("a press turns as far when the game runs in bigger steps", async () => {
    const views = [];
    for (const step of [1, 3]) {
      const { engine, picture, run } = await load(step);
      run(36);
      engine.keys.press("turn_left");
      run(60);
      views.push(picture());
    }
    expect(changed(views[0]!, views[1]!)).toBeLessThan(0.35);
  });

  test("runs in its worker until it is stopped", async () => {
    const started = Promise.withResolvers<void>();
    const game = new DoomGame({
      onLoaded() {},
      onStarted: started.resolve,
      onFailed: (error) => started.reject(new Error(error)),
    });
    await started.promise;
    const { latest } = game.frames;
    await Bun.sleep(500);
    expect(game.frames.latest - latest).toBeGreaterThan(8);
    game.stop();
    await Bun.sleep(100);
    const stopped = game.frames.latest;
    await Bun.sleep(300);
    expect(game.frames.latest).toBe(stopped);
  }, 20_000);

  test("the media process starts a game, stops it and starts another", async () => {
    const media = mediaProcess(doomPath());
    try {
      media.send({ type: "doom", on: true });
      await media.next("doom_started");
      media.send({ type: "doom_press", button: "nonsense", name: "Ada" });
      media.send({ type: "doom_press", button: "fire", name: "Ada" });
      media.send({ type: "doom", on: false });
      media.send({ type: "doom", on: true });
      await media.next("doom_started");
      // One the app lost track of makes way for a new one.
      media.send({ type: "doom", on: true });
      await media.next("doom_started");
      media.send({ type: "leave" });
      expect(await media.exited).toBe(0);
    } finally {
      media.stop();
    }
  }, 40_000);

  test("what Doom says as it stops is the error", async () => {
    const { engine, run } = await load();
    // Doom marks each block of memory it hands out, and checks when it is
    // given back, as a bullet hole's is.
    const { memory } = Reflect.get(engine, "exports");
    const play = () => {
      for (let tic = 0; tic < 300; tic++) {
        const words = new Int32Array(memory.buffer);
        for (let at = 0; at < words.length; at++)
          if (words[at] === 0x1d4a11) words[at] = 0;
        if (tic % 5 === 0) engine.keys.press("fire");
        run(1);
      }
    };
    expect(play).toThrow(/^[A-Z]_\w+: /);
  });
});
