import { describe, expect, test } from "bun:test";
import { AudioEngine } from "./audio-engine.ts";
import { Compressor } from "./compressor.ts";
import { sampleRate, type Decoder, type DurationProbe } from "./decoder.ts";

class FakeDecoder implements Decoder {
  closed = false;
  error: string | undefined;
  /** Frames that may be read right now; Infinity means decoding keeps up. */
  available = Infinity;

  constructor(
    readonly url: string,
    readonly start: number,
    private remaining: number,
    private value = 0.1,
  ) {}

  get bufferedFrames() {
    return Math.min(this.remaining, this.available, sampleRate * 10);
  }

  get drained() {
    return this.remaining === 0 && !this.error;
  }

  read(out: Float32Array, frames: number) {
    const count = Math.max(0, Math.min(frames, this.remaining, this.available));
    out.fill(this.value, 0, count * 2);
    this.remaining -= count;
    if (Number.isFinite(this.available)) this.available -= count;
    return count;
  }

  close() {
    this.closed = true;
  }
}

function setup(trackSeconds = 30, probe?: DurationProbe, value?: number) {
  const events: { type: string; details?: any }[] = [];
  const decoders: FakeDecoder[] = [];
  const engine = new AudioEngine(
    (url, start) => {
      const decoder = new FakeDecoder(
        url,
        start,
        Math.max(0, Math.round((trackSeconds - start) * sampleRate)),
        value,
      );
      decoders.push(decoder);
      return decoder;
    },
    (type, details) => events.push({ type, details }),
    probe,
  );
  const run = (seconds: number) => {
    for (let frame = 0; frame < seconds * 50; frame++) engine.render(960);
  };
  const of = (type: string) => events.filter((event) => event.type === type);
  return { engine, events, decoders, run, of };
}

const play = (entryId: string, extra: Record<string, unknown> = {}) => ({
  type: "play",
  entryId,
  url: `http://127.0.0.1/audio/${entryId}`,
  title: "Title",
  artist: "Artist",
  duration: 30,
  ...extra,
});

describe("AudioEngine", () => {
  test("plays a track, reports positions like timeupdate, and ends", () => {
    const { engine, run, of } = setup(12);
    engine.handle(play("a", { duration: 12 }));
    expect(of("playing")).toEqual([
      { type: "playing", details: { entryId: "a" } },
    ]);
    run(13);
    const seconds = of("playback_position").map((event) =>
      Math.floor(event.details.seconds),
    );
    // Every two seconds from a last reported second of -1, like the page.
    expect(seconds).toEqual([1, 3, 5, 7, 9, 11]);
    expect(of("track_ended")).toEqual([
      { type: "track_ended", details: { entryId: "a" } },
    ]);
  });

  test("the same entry from another file starts that file over", () => {
    const { engine, run, decoders, of } = setup(30);
    engine.handle(play("a"));
    run(5);
    // Prepared again, as when video mode swaps a song for its video.
    engine.handle(play("a", { url: "file:///media/a.video.mkv" }));
    expect(decoders.at(-2)!.closed).toBeTrue();
    expect(decoders.at(-1)!.url).toBe("file:///media/a.video.mkv");
    expect(decoders.at(-1)!.start).toBe(0);
    run(3);
    expect(of("playback_position").at(-1)!.details.seconds).toBeLessThan(4);
    // The same file again is the same playback, carried on.
    const count = decoders.length;
    engine.handle(play("a", { url: "file:///media/a.video.mkv" }));
    expect(decoders).toHaveLength(count);
  });

  test("pause holds the position and resume continues", () => {
    const { engine, run, of } = setup();
    engine.handle(play("a"));
    run(3);
    engine.handle({ type: "pause" });
    expect(of("paused")).toHaveLength(1);
    const before = engine.progress()!.position;
    run(2);
    expect(engine.progress()!.position).toBe(before);
    engine.handle({ type: "resume" });
    run(1);
    expect(engine.progress()!.position).toBeCloseTo(before + 1, 1);
  });

  test("seek clamps to the track and reports the position at once", () => {
    const { engine, of, decoders } = setup();
    engine.handle(play("a", { duration: 30 }));
    engine.handle({ type: "seek", seconds: 42 });
    expect(of("playback_position").at(-1)!.details).toEqual({
      entryId: "a",
      seconds: 30,
    });
    engine.handle({ type: "seek", offset: -10 });
    expect(of("playback_position").at(-1)!.details.seconds).toBe(20);
    expect(decoders.at(-1)!.start).toBe(20);
  });

  test("reports positions on after seeking back", () => {
    const { engine, run, of } = setup();
    engine.handle(play("a", { duration: 30 }));
    run(25);
    // both past the five seconds, so nothing else starts the reports over
    engine.handle({ type: "seek", seconds: 10 });
    run(5);
    expect(
      Math.floor(of("playback_position").at(-1)!.details.seconds),
    ).toBeGreaterThan(10);
  });

  test("the file's own duration replaces the listed one once probed", async () => {
    const probed: string[] = [];
    const { engine, of } = setup(31.5, async (url) => {
      probed.push(url);
      return 31.5;
    });
    engine.handle(play("a", { duration: 30 }));
    expect(engine.progress()!.duration).toBe(30);
    await Bun.sleep(0);
    expect(probed).toEqual(["http://127.0.0.1/audio/a"]);
    expect(engine.progress()!.duration).toBe(31.5);
    engine.handle({ type: "seek", seconds: 42 });
    expect(of("playback_position").at(-1)!.details.seconds).toBe(31.5);
    // Seeking reopens the decoder, not the probe.
    expect(probed).toHaveLength(1);
  });

  test("a deck that goes stops its duration probe", () => {
    const signals: AbortSignal[] = [];
    const { engine } = setup(30, (_url, signal) => {
      signals.push(signal);
      return new Promise(() => {});
    });
    engine.handle(play("a"));
    expect(signals[0]!.aborted).toBe(false);
    engine.handle({ type: "stop" });
    expect(signals[0]!.aborted).toBe(true);
  });

  test("a failed probe keeps the listed duration", async () => {
    const { engine } = setup(30, async () => {
      throw new Error("no ffprobe");
    });
    engine.handle(play("a", { duration: 30 }));
    await Bun.sleep(0);
    expect(engine.progress()!.duration).toBe(30);
  });

  test("a play for the entry already playing does not restart it", () => {
    const { engine, run, decoders } = setup();
    engine.handle(play("a"));
    run(3);
    engine.handle(play("a"));
    expect(decoders).toHaveLength(1);
    expect(engine.progress()!.position).toBeCloseTo(3, 1);
  });

  test("gapless hands over at the outro", () => {
    const { engine, run, of } = setup();
    engine.handle({ type: "transition_mode", mode: "gapless" });
    engine.handle(play("a", { outroSeconds: 10 }));
    engine.handle({
      type: "preload",
      nextEntryId: "b",
      entries: [
        { entryId: "b", url: "http://b", introSeconds: 1, fadeInSeconds: 0 },
      ],
    });
    run(9.9);
    expect(of("transition")).toHaveLength(0);
    run(0.2);
    expect(of("transition")).toEqual([
      { type: "transition", details: { entryId: "a" } },
    ]);
    expect(engine.current).toBe("b");
    // The next track started at its intro.
    expect(engine.progress()!.position).toBeGreaterThanOrEqual(1);
    expect(engine.progress()!.position).toBeLessThan(1.2);
  });

  test("passing five seconds is reported straight away", () => {
    const { engine, run, of } = setup();
    engine.handle(play("a"));
    engine.handle({ type: "seek", seconds: 4.5 });
    run(0.6);
    expect(of("playback_position").at(-1)!.details.seconds).toBeGreaterThan(5);
    expect(of("playback_position").at(-1)!.details.seconds).toBeLessThan(5.2);
  });

  test("adaptive crossfades and hands over halfway through the fade", () => {
    const { engine, run, of } = setup();
    engine.handle({ type: "transition_mode", mode: "adaptive" });
    engine.handle(play("a", { outroSeconds: 20, fadeOutSeconds: 4 }));
    engine.handle({
      type: "preload",
      nextEntryId: "b",
      entries: [
        { entryId: "b", url: "http://b", introSeconds: 0, fadeInSeconds: 6 },
      ],
    });
    run(16.1); // the four second fade starts at 16 s
    expect(of("transition")).toHaveLength(0);
    run(1.8);
    expect(of("transition")).toHaveLength(0);
    run(0.3);
    expect(of("transition")).toHaveLength(1);
    expect(engine.current).toBe("b");
  });

  test("a crossfade begun in a track's last seconds hands over as it ends, without starting the next again", () => {
    const { engine, run, of, decoders } = setup();
    engine.handle({ type: "transition_mode", mode: "adaptive" });
    engine.handle(play("a", { outroSeconds: 30, fadeOutSeconds: 8 }));
    run(29);
    // The next track is only ready now, a second before this one ends.
    engine.handle({
      type: "preload",
      nextEntryId: "b",
      entries: [
        { entryId: "b", url: "http://b", introSeconds: 0, fadeInSeconds: 8 },
      ],
    });
    run(1.5);
    // The eight second fade's handoff would have come at 33 s.
    expect(of("transition")).toEqual([
      { type: "transition", details: { entryId: "a" } },
    ]);
    expect(engine.current).toBe("b");
    // The coordinator's answer, as for any transition.
    engine.handle(play("b", { url: "http://b" }));
    expect(decoders).toHaveLength(2);
    expect(engine.progress()!.position).toBeCloseTo(1.5, 1);
    run(8);
    expect(of("transition")).toHaveLength(1);
    expect(of("track_ended")).toHaveLength(0);
    expect(engine.progress()!.position).toBeCloseTo(9.5, 1);
  });

  test("none never transitions early", () => {
    const { engine, run, of } = setup(12);
    engine.handle(play("a", { outroSeconds: 5, duration: 12 }));
    engine.handle({
      type: "preload",
      nextEntryId: "b",
      entries: [
        { entryId: "b", url: "http://b", introSeconds: 0, fadeInSeconds: 0 },
      ],
    });
    run(13);
    expect(of("transition")).toHaveLength(0);
    expect(of("track_ended")).toHaveLength(1);
  });

  test("a decoder that stops delivering stalls once", () => {
    const { engine, run, of, decoders } = setup();
    engine.handle(play("a"));
    decoders[0]!.available = 0;
    run(9.9);
    expect(of("stalled")).toHaveLength(0);
    run(1);
    expect(of("stalled")).toEqual([
      { type: "stalled", details: { entryId: "a" } },
    ]);
  });

  test("a decoder error is a track error", () => {
    const { engine, run, of, decoders } = setup();
    engine.handle(play("a"));
    decoders[0]!.error = "Invalid data found when processing input";
    run(0.1);
    expect(of("track_error")).toEqual([
      {
        type: "track_error",
        details: {
          entryId: "a",
          message: "Invalid data found when processing input",
        },
      },
    ]);
  });

  test("preload keeps only the current and listed decks, stop drops all", () => {
    const { engine, decoders } = setup();
    engine.handle(play("a"));
    engine.handle({
      type: "preload",
      entries: [{ entryId: "b", url: "http://b" }],
    });
    engine.handle({
      type: "preload",
      entries: [{ entryId: "c", url: "http://c" }],
    });
    expect(decoders.map((decoder) => decoder.closed)).toEqual([
      false,
      true,
      false,
    ]);
    engine.handle({ type: "stop" });
    expect(decoders.every((decoder) => decoder.closed)).toBe(true);
    expect(engine.current).toBeUndefined();
  });

  test("replay rewinds to the intro", () => {
    const { engine, run, of } = setup();
    engine.handle(play("a"));
    run(6);
    engine.handle({ type: "replay", entryId: "a", introSeconds: 2 });
    expect(engine.progress()!.position).toBe(2);
    expect(of("playing")).toHaveLength(2);
  });

  test("the track before is rewound once done, so going back starts at once", () => {
    const { engine, run, decoders } = setup();
    engine.handle(play("a"));
    run(3);
    engine.handle(play("b"));
    expect(decoders).toHaveLength(2);
    engine.handle({
      type: "preload",
      entries: [{ entryId: "a", url: "http://127.0.0.1/audio/a" }],
    });
    expect(decoders[0]!.closed).toBeTrue();
    expect(decoders).toHaveLength(3);
    expect(decoders[2]!.start).toBe(0);
    run(1);
    engine.handle(play("a"));
    expect(decoders).toHaveLength(3);
    run(1);
    expect(engine.progress()!.position).toBeCloseTo(1, 1);
  });

  test("a track before that can't be reopened is dropped, and opens again later", () => {
    let failing = false;
    const decoders: FakeDecoder[] = [];
    const engine = new AudioEngine(
      (url, start) => {
        if (failing) throw new Error("spawn failed");
        const decoder = new FakeDecoder(
          url,
          start,
          Math.round((30 - start) * sampleRate),
        );
        decoders.push(decoder);
        return decoder;
      },
      () => {},
    );
    const run = (seconds: number) => {
      for (let frame = 0; frame < seconds * 50; frame++) engine.render(960);
    };
    engine.handle(play("a"));
    run(3);
    engine.handle(play("b"));
    failing = true;
    expect(() =>
      engine.handle({
        type: "preload",
        entries: [{ entryId: "a", url: "http://127.0.0.1/audio/a" }],
      }),
    ).not.toThrow();
    // The track playing carries on.
    expect(() => run(1)).not.toThrow();
    expect(engine.progress()!.position).toBeCloseTo(1, 1);
    failing = false;
    const opened = decoders.length;
    engine.handle(play("a"));
    run(1);
    expect(decoders).toHaveLength(opened + 1);
    expect(decoders.at(-1)!.start).toBe(0);
    expect(engine.progress()!.position).toBeCloseTo(1, 1);
  });

  test("rests on silence once a pause is through the limiter, and wakes at once", () => {
    const { engine, run } = setup(30, undefined, 0.5);
    engine.setVolume(1);
    engine.handle(play("a"));
    run(2);
    expect(engine.resting).toBeFalse();
    engine.handle({ type: "pause" });
    engine.render(960);
    // The look-ahead still had the music in it.
    expect(engine.resting).toBeFalse();
    run(2);
    expect(engine.resting).toBeTrue();
    expect(Math.max(...engine.render(960).map(Math.abs))).toBe(0);
    engine.handle({ type: "resume" });
    const resumed = engine.render(960);
    expect(engine.resting).toBeFalse();
    expect(Math.max(...resumed.map(Math.abs))).toBeGreaterThan(0.1);
  });

  test("silence skipped at rest comes back as it would have", () => {
    const loud = new Float32Array(960 * 2).fill(0.8);
    const quiet = () => new Float32Array(960 * 2);
    const run = (restingFrames: number) => {
      const compressor = new Compressor();
      for (let frame = 0; frame < 25; frame++) compressor.process(loud.slice());
      let frames = 0;
      while (!compressor.resting && frames++ < 500) compressor.process(quiet());
      expect(compressor.resting).toBeTrue();
      for (let frame = 0; frame < restingFrames; frame++)
        expect(
          compressor.process(quiet()).every((value) => value === 0),
        ).toBeTrue();
      return compressor.process(loud.slice());
    };
    const skipped = run(0);
    const processed = run(100);
    for (let index = 0; index < skipped.length; index++)
      expect(Math.abs(skipped[index]! - processed[index]!)).toBeLessThan(1e-5);
  });

  test("volume and ducking scale the output", () => {
    const { engine } = setup();
    engine.handle(play("a"));
    engine.setVolume(0);
    expect(Math.max(...engine.render(960).map(Math.abs))).toBe(0);
    engine.setVolume(1);
    engine.render(960 * 25); // let the compressor settle
    const loud = Math.max(...engine.render(960).map(Math.abs));
    engine.applyDuck({ gain: 0.15, rampSeconds: 0 });
    engine.render(960 * 25); // let the compressor settle
    const ducked = Math.max(...engine.render(960).map(Math.abs));
    expect(ducked).toBeLessThan(loud);
    expect(engine.duckGain).toBe(0.15);
  });

  test("a failing play is a track error, anything else is fatal", () => {
    const events: { type: string; details?: any }[] = [];
    const engine = new AudioEngine(
      () => {
        throw new Error("spawn failed");
      },
      (type, details) => events.push({ type, details }),
    );
    engine.handle(play("a"));
    expect(events[0]!.type).toBe("track_error");
    engine.handle({
      type: "preload",
      entries: [{ entryId: "b", url: "http://b" }],
    });
    expect(events[1]!.type).toBe("fatal");
  });

  test("the test tone plays until a track starts", () => {
    const { engine, of } = setup();
    engine.setVolume(1);
    engine.handle({ type: "tone", frequency: 440 });
    expect(of("playing")[0]!.details).toEqual({ frequency: 440 });
    expect(Math.max(...engine.render(960).map(Math.abs))).toBeGreaterThan(0.1);
    engine.handle(play("a"));
    engine.setVolume(0);
    engine.render(960); // flush the compressor's 6 ms look-ahead
    expect(Math.max(...engine.render(960).map(Math.abs))).toBe(0);
  });
});

describe("streams", () => {
  test("a stream is read as it arrives and never probed", () => {
    const inputs: unknown[] = [];
    const probed: string[] = [];
    const engine = new AudioEngine(
      (url, start, input) => {
        inputs.push(input);
        return new FakeDecoder(url, start, sampleRate * 30);
      },
      () => {},
      async (url) => {
        probed.push(url);
        return 30;
      },
    );
    const stream = { proxy: "http://127.0.0.1:1", live: true };
    engine.handle(play("a", { url: "https://example.com/live.m3u8", stream }));
    expect(inputs).toEqual([stream]);
    expect(probed).toEqual([]);
    engine.handle(play("b"));
    expect(probed).toEqual(["http://127.0.0.1/audio/b"]);
  });

  test("playing a failed or stalled stream again starts it afresh", () => {
    const { engine, decoders, run, of } = setup(600);
    engine.handle(play("a"));
    run(1);
    decoders[0]!.error = "connection reset";
    run(0.1);
    expect(of("track_error")).toHaveLength(1);
    engine.handle(play("a"));
    expect(decoders).toHaveLength(2);
    expect(decoders[0]!.closed).toBeTrue();
    run(1);
    expect(of("track_error")).toHaveLength(1);
    // Stalled: nothing arrives for ten seconds.
    decoders[1]!.available = 0;
    run(11);
    expect(of("stalled")).toHaveLength(1);
    engine.handle(play("a"));
    expect(decoders).toHaveLength(3);
    // Playing on undisturbed does not restart it.
    engine.handle(play("a"));
    expect(decoders).toHaveLength(3);
  });

  test("tells the video where a live stream's sound started", () => {
    const engine = new AudioEngine(
      (url, start) =>
        Object.assign(new FakeDecoder(url, start, sampleRate * 30), {
          streamStart: 42.5,
        }),
      () => {},
    );
    engine.handle(play("a", { stream: { live: true } }));
    expect(engine.progress()).toEqual({
      position: 0,
      duration: 30,
      streamStart: 42.5,
    });
    engine.handle(play("b"));
    expect(engine.progress()).toEqual({ position: 0, duration: 30 });
  });

  /** The output, settled past the compressor, of a track at `value`. */
  const settled = (engine: AudioEngine) => {
    engine.render(960 * 25);
    return engine.render(960)[0]!;
  };
  const reference = (value: number) => {
    const { engine } = setup(30, undefined, value);
    engine.handle(play("a"));
    return settled(engine);
  };
  const decibels = (db: number) => 0.1 * 10 ** (db / 20);

  test("a video plays at its loudness gain, and a late one glides in", () => {
    const { engine, run } = setup(30);
    engine.handle(play("a", { gainDb: -6 }));
    expect(settled(engine)).toBeCloseTo(reference(decibels(-6)), 5);
    // Measured after it started: no jump, but the full gain in three seconds.
    engine.handle({ type: "gain", entryId: "a", gainDb: 0 });
    run(1.5);
    const midway = engine.render(960)[0]!;
    expect(midway).toBeGreaterThan(reference(decibels(-6)));
    expect(midway).toBeLessThan(reference(0.1));
    run(1.6);
    expect(settled(engine)).toBeCloseTo(reference(0.1), 5);
    // A track with no gain plays as it is.
    engine.handle(play("b"));
    expect(settled(engine)).toBeCloseTo(reference(0.1), 5);
  });

  test("a preloaded video carries its gain into the transition", () => {
    const { engine, run } = setup(4);
    engine.handle({ type: "transition_mode", mode: "gapless" });
    engine.handle(play("a", { duration: 4, outroSeconds: 4 }));
    engine.handle({
      type: "preload",
      nextEntryId: "b",
      entries: [
        {
          entryId: "b",
          url: "http://127.0.0.1/audio/b",
          introSeconds: 0,
          fadeInSeconds: 0,
          gainDb: -12,
        },
      ],
    });
    run(4.1);
    expect(engine.current).toBe("b");
    expect(settled(engine)).toBeCloseTo(reference(decibels(-12)), 5);
  });
});
