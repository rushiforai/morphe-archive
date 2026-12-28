// Runs Doom, off the threads that pace the audio and draw the video: the melt
// between two screens is one call to the engine that lasts over a second.
// DoomGame in doom-game.ts starts this worker and describes the messages.
import { doomTicRate } from "../doom.ts";
import { errorMessage } from "../error-message.ts";
import { DoomEngine, DoomOpening } from "./doom-engine.ts";
import { DoomFrames } from "./doom-frames.ts";
import type { FromDoomWorker, ToDoomWorker } from "./doom-game.ts";

declare const self: Worker;

let engine: DoomEngine | undefined;
let playing = false;

const send = (message: FromDoomWorker) => self.postMessage(message);

async function start(path: string, buffer: SharedArrayBuffer) {
  const frames = new DoomFrames(buffer);
  const never = new Int32Array(new SharedArrayBuffer(4));
  const doom = await DoomEngine.load(await Bun.file(path).arrayBuffer(), {
    onFrame: (pixels) => frames.write(pixels),
    wait: () => Atomics.wait(never, 0, 0, 1),
  });
  engine = doom;
  send({ type: "loaded" });
  const opening = new DoomOpening(doom);
  const timer = setInterval(() => {
    try {
      if (playing) return doom.tick();
      if (!opening.tick()) return;
      playing = true;
      send({ type: "started" });
    } catch (error) {
      clearInterval(timer);
      send({ type: "failed", error: errorMessage(error) });
    }
  }, 1_000 / doomTicRate);
}

self.addEventListener("message", (event) => {
  const message = (event as MessageEvent<ToDoomWorker>).data;
  if (message.type === "start")
    start(message.path, message.frames).catch((error) =>
      send({ type: "failed", error: errorMessage(error) }),
    );
  else if (playing) engine?.keys.press(message.button);
});
