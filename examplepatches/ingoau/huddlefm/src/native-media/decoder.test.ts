import { expect, test } from "bun:test";
import { createServer } from "node:http";
import {
  ffmpegEnv,
  FfmpegDecoder,
  FfmpegLog,
  inputArgs,
  sampleRate,
} from "./decoder.ts";
import { FfmpegFrameDecoder } from "./video-player.ts";

test("opens a prepared file at where it is to start", () => {
  expect(inputArgs("file.opus", 12.5)).toEqual([
    "-ss",
    "12.500",
    "-i",
    "file.opus",
  ]);
  expect(inputArgs("file.opus", 0)).toEqual(["-i", "file.opus"]);
});

test("reads a stream through the proxy, riding out drops, with its headers", () => {
  expect(
    inputArgs("https://example.com/a.m3u8", 30, {
      proxy: "http://127.0.0.1:4000",
      headers: {
        "User-Agent": "Mozilla/5.0",
        Referer: "https://example.com/",
        "Bad Header": "x",
        Smuggled: "a\r\nX-Other: b",
      },
    }),
  ).toEqual([
    "-ss",
    "30.000",
    "-http_proxy",
    "http://127.0.0.1:4000",
    "-reconnect",
    "1",
    "-reconnect_streamed",
    "1",
    "-reconnect_on_network_error",
    "1",
    "-reconnect_delay_max",
    "10",
    "-rw_timeout",
    "30000000",
    "-user_agent",
    "Mozilla/5.0",
    "-headers",
    "Referer: https://example.com/\r\n",
    "-i",
    "https://example.com/a.m3u8",
  ]);
});

test("a live stream joins where it is, never at a position", () => {
  const args = inputArgs("https://example.com/live.m3u8", 300, { live: true });
  expect(args).not.toContain("-ss");
  expect(args.slice(-2)).toEqual(["-i", "https://example.com/live.m3u8"]);
});

test("reads where the input starts and the last error from ffmpeg's log", async () => {
  const log = new FfmpegLog(
    new Response(
      [
        "[info] Input #0, hls, from 'https://example.com/live.m3u8?token=secret':",
        "[info]   Duration: N/A, start: 1001.376778, bitrate: N/A",
        "[hls @ 0x1] [info] Opening 'https://example.com/seg1.ts' for reading",
        "[warning] Something odd",
        "[in#0 @ 0x2] [error] Error opening input: Server returned 403 Forbidden",
        "[info]   Duration: 00:00:10.00, start: 5.000000, bitrate: 1 kb/s",
        "",
      ].join("\n"),
    ).body!,
  );
  await log.done;
  expect(log.start).toBe(1001.376778);
  expect(log.duration).toBeUndefined();
  expect(log.lastError).toBe(
    "Error opening input: Server returned 403 Forbidden",
  );
});

test("reads the input's duration from the decoder without probing it again", async () => {
  const log = new FfmpegLog(
    new Response(
      "[info]   Duration: 01:02:03.45, start: -0.007000, bitrate: 129 kb/s\n",
    ).body!,
  );
  await log.done;
  expect(log.duration).toBeCloseTo(3723.45);
  expect(log.start).toBe(-0.007);
});

test("a duration without a starting timestamp is still usable", async () => {
  const log = new FfmpegLog(
    new Response("[info] Duration: 00:01:02.50, bitrate: 128 kb/s\n").body!,
  );
  await log.done;
  expect(log.duration).toBe(62.5);
  expect(log.start).toBeUndefined();
});

test.skipIf(!Bun.which("ffmpeg"))(
  "closing a decoder ends its ffmpeg even when the pipe is full",
  async () => {
    const directory = `${process.env.TMPDIR ?? "/tmp"}/huddlefm-decoder-${crypto.randomUUID()}`;
    await Bun.$`mkdir -p ${directory}`.quiet();
    const track = `${directory}/track.flac`;
    let ffmpeg: Bun.Subprocess | undefined;
    try {
      await Bun.$`ffmpeg -hide_banner -loglevel error -f lavfi -i sine=frequency=440:duration=600 -ac 2 ${track}`.quiet();
      const decoder = new FfmpegDecoder(track, 0);
      ffmpeg = (decoder as unknown as { process: Bun.Subprocess }).process;
      // It decodes ten seconds ahead, then stops reading, and ffmpeg blocks
      // writing to the pipe.
      for (let attempt = 0; attempt < 200; attempt++) {
        if (decoder.bufferedFrames >= sampleRate * 10) break;
        await Bun.sleep(10);
      }
      expect(decoder.bufferedFrames).toBeGreaterThanOrEqual(sampleRate * 10);
      expect(decoder.duration).toBeCloseTo(600, 1);
      await Bun.sleep(200);
      decoder.close();
      const exited = await Promise.race([
        ffmpeg.exited.then(() => true),
        Bun.sleep(3000).then(() => false),
      ]);
      expect(exited).toBe(true);
    } finally {
      // Whatever failed, no ffmpeg is left behind.
      if (ffmpeg && ffmpeg.exitCode === null && !ffmpeg.signalCode) {
        ffmpeg.kill("SIGKILL");
        await ffmpeg.exited;
      }
      await Bun.$`rm -rf ${directory}`.quiet();
    }
  },
);

test("an ffmpeg behind the proxy has it in its environment, and no exceptions", () => {
  expect(ffmpegEnv({ live: true })).toBeUndefined();
  expect(ffmpegEnv({ proxy: "http://127.0.0.1:4000" })).toMatchObject({
    PATH: process.env.PATH,
    http_proxy: "http://127.0.0.1:4000",
    no_proxy: "",
  });
});

test.skipIf(!Bun.which("ffmpeg"))(
  "what a stream has ffmpeg open next goes through the proxy too",
  async () => {
    // A far server, which nothing may reach without the proxy.
    let direct = 0;
    const far = Bun.serve({
      port: 0,
      hostname: "127.0.0.1",
      fetch: () => (direct++, new Response(null, { status: 404 })),
    });
    // The proxy serves the stream as an ffconcat script, whose entry ffmpeg
    // opens itself, with none of the options the script was opened with.
    const asked: string[] = [];
    const server = createServer((request, response) => {
      const { pathname } = new URL(request.url!);
      asked.push(pathname);
      const script = "ffconcat version 1.0\nfile 'entry.mp3'\n";
      // With its length, so ffmpeg takes the end as the end and not a drop.
      if (pathname === "/stream.ffconcat")
        response
          .writeHead(200, { "content-length": script.length })
          .end(script);
      else response.writeHead(403).end();
    });
    await new Promise<void>((resolve) =>
      server.listen(0, "127.0.0.1", resolve),
    );
    const url = `http://localhost:${far.port}/stream.ffconcat`;
    const proxy = `http://127.0.0.1:${(server.address() as { port: number }).port}`;
    const format = { width: 320, height: 180, fps: 10 };
    try {
      for (const open of [
        () => new FfmpegDecoder(url, 0, { proxy }),
        () =>
          new FfmpegFrameDecoder(url, 0, undefined, format, undefined, {
            proxy,
          }),
      ]) {
        asked.length = 0;
        const decoder = open();
        for (let attempt = 0; attempt < 500 && !decoder.error; attempt++)
          await Bun.sleep(10);
        decoder.close();
        expect(decoder.error).toContain("403");
        expect(asked).toEqual(["/stream.ffconcat", "/entry.mp3"]);
      }
      expect(direct).toBe(0);
    } finally {
      far.stop(true);
      server.close();
    }
  },
  15_000,
);
