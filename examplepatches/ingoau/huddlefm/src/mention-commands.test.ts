import { expect, test } from "bun:test";
import type { Coordinator } from "./coordinator.ts";
import {
  commandHelp,
  parseMentionCommand,
  runMentionCommand,
  seekStep,
  typoDistance,
  volumeStep,
  videoMention,
} from "./mention-commands.ts";

test("only a single video mention starts a temporary player, and only on join", () => {
  const command = parseMentionCommand(
    "<https://www.youtube.com/watch?v=abcdefghijk&amp;list=PL123|Watch>",
  );
  expect(videoMention(command, undefined, false)).toEqual({
    url: "https://www.youtube.com/watch?v=abcdefghijk&list=PL123",
  });
  expect(videoMention(command, undefined, true)).toBeUndefined();
  expect(videoMention(command, { singleVideo: false }, false)).toBeUndefined();
  for (const text of [
    "https://youtube.com/playlist?list=PL123",
    "https://music.youtube.com/watch?v=abcdefghijk",
    "https://youtu.be/abcdefghijk https://youtu.be/abcdefghijl",
    "play a song",
  ])
    expect(
      videoMention(parseMentionCommand(text), undefined, false),
    ).toBeUndefined();
  const session = { singleVideo: true };
  expect(videoMention(command, session, false)?.restricted).toBeTrue();
  expect(videoMention(undefined, session, false)?.restricted).toBeTrue();
  expect(
    videoMention(parseMentionCommand("skip"), session, false)?.restricted,
  ).toBeTrue();
  for (const text of ["pause", "resume", "rewind", "now playing"])
    expect(
      videoMention(parseMentionCommand(text), session, false),
    ).toBeUndefined();
});

test("fixed phrases are commands, whatever the case and punctuation", () => {
  expect(parseMentionCommand("end session")).toEqual({ type: "end" });
  expect(parseMentionCommand("End the session!")).toEqual({ type: "end" });
  expect(parseMentionCommand("please skip")).toEqual({ type: "skip" });
  expect(parseMentionCommand("Volume up")).toEqual({
    type: "volume",
    change: volumeStep,
  });
  expect(parseMentionCommand("turn it down please")).toEqual({
    type: "volume",
    change: -volumeStep,
  });
  expect(parseMentionCommand("what’s playing?")).toEqual({
    type: "now-playing",
  });
  expect(parseMentionCommand("back")).toEqual({ type: "previous" });
  expect(parseMentionCommand("skip:")).toEqual({ type: "skip" });
  expect(parseMentionCommand("(skip)")).toEqual({ type: "skip" });
  expect(parseMentionCommand("“volume 40%”")).toEqual({
    type: "volume",
    percent: 40,
  });
  expect(parseMentionCommand("loop off")).toEqual({
    type: "loop",
    mode: "off",
  });
});

test("anything else goes to the agent", () => {
  expect(
    parseMentionCommand("Can you please end the session?"),
  ).toBeUndefined();
  expect(parseMentionCommand("add 3 songs by Radiohead")).toBeUndefined();
  expect(parseMentionCommand("play something chill")).toBeUndefined();
  expect(parseMentionCommand("skip the next two songs")).toBeUndefined();
  expect(parseMentionCommand("volume 150")).toBeUndefined();
  expect(parseMentionCommand("")).toBeUndefined();
});

test("volume and seek take a number", () => {
  expect(parseMentionCommand("volume 40")).toEqual({
    type: "volume",
    percent: 40,
  });
  expect(parseMentionCommand("set volume to 25%")).toEqual({
    type: "volume",
    percent: 25,
  });
  expect(parseMentionCommand("forward")).toEqual({
    type: "seek",
    seconds: seekStep,
  });
  expect(parseMentionCommand("rewind 30s")).toEqual({
    type: "seek",
    seconds: -30,
  });
  expect(parseMentionCommand("back 15")).toEqual({
    type: "seek",
    seconds: -15,
  });
});

test("only a link on its own is added; anything around it is the agent's", () => {
  const url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";
  expect(parseMentionCommand(`<${url}>`)).toEqual({ type: "add", url });
  expect(parseMentionCommand(`<${url}|youtube.com/watch>`)).toEqual({
    type: "add",
    url,
  });
  expect(parseMentionCommand(url)).toEqual({ type: "add", url });
  // as Slack sends a link with more than one parameter
  expect(
    parseMentionCommand(
      "<https://www.youtube.com/watch?feature=share&amp;v=abc&amp;list=PL1>",
    ),
  ).toEqual({
    type: "add",
    url: "https://www.youtube.com/watch?feature=share&v=abc&list=PL1",
  });
  expect(parseMentionCommand(`add <${url}>`)).toBeUndefined();
  expect(parseMentionCommand(`play ${url}`)).toBeUndefined();
  expect(parseMentionCommand(`add <${url}> and Creep`)).toBeUndefined();
});

test("typoDistance counts edits, with a swap as one", () => {
  expect(typoDistance("skip", "skip", 2)).toBe(0);
  expect(typoDistance("skpi", "skip", 2)).toBe(1);
  expect(typoDistance("volme up", "volume up", 2)).toBe(1);
  expect(typoDistance("shufle", "shuffle", 2)).toBe(1);
  expect(typoDistance("abc", "xyz", 1)).toBe(2);
  expect(typoDistance("a", "abcdef", 2)).toBe(3);
});

test("small typos in safe commands are read as the command", () => {
  expect(parseMentionCommand("shufle")).toEqual({
    type: "shuffle",
    readAs: "shuffle",
  });
  expect(parseMentionCommand("volme up")).toEqual({
    type: "volume",
    change: volumeStep,
    readAs: "volume up",
  });
  expect(parseMentionCommand("puase")).toEqual({
    type: "pause",
    readAs: "pause",
  });
  expect(parseMentionCommand("now plaing")).toEqual({
    type: "now-playing",
    readAs: "now playing",
  });
  // two typos only in longer phrases
  expect(parseMentionCommand("turn the volme up")).toMatchObject({
    type: "volume",
    change: volumeStep,
  });
  expect(parseMentionCommand("shfle")).toBeUndefined();
});

test("typos the agent should handle instead", () => {
  // short phrases are too close to words and each other
  expect(parseMentionCommand("nest")).toBeUndefined();
  expect(parseMentionCommand("skpi")).toBeUndefined();
  // what can't be undone has to be typed exactly
  expect(parseMentionCommand("edn session")).toBeUndefined();
  expect(parseMentionCommand("clear queu")).toBeUndefined();
  expect(parseMentionCommand("take hots")).toBeUndefined();
  expect(parseMentionCommand("leaev")).toBeUndefined();
  // as close to two different commands
  expect(parseMentionCommand("autoplay of")).toBeUndefined();
  // a typo never flips a short word into its opposite
  for (const text of [
    "subtitles on",
    "captions down",
    "captions no",
    "autoplay down",
    "on autoplay",
    "volume on",
    "now loop",
    "skip music",
    "loop music",
    "no back",
    "turn teh volum up",
  ])
    expect(parseMentionCommand(text)).toBeUndefined();
  expect(parseMentionCommand("captions of")).toBeUndefined();
});

test("commands run through the coordinator and say what happened", async () => {
  const calls: unknown[][] = [];
  const coordinator = {
    primeManager: async () => {},
    agentShuffle: async () => {
      throw new Error("render failed");
    },
    agentEnd: async (...args: unknown[]) => {
      calls.push(["end", ...args]);
      return { ok: true, ended: true };
    },
    agentChangeVolume: async (...args: unknown[]) => {
      calls.push(["volume", ...args]);
      return { ok: true, volumePercent: 45 };
    },
    agentSkip: async () => ({
      ok: false,
      error: "You do not have permission for that.",
    }),
    agentStatus: () => ({
      ok: true,
      state: "paused",
      playbackSeconds: 65,
      nowPlaying: {
        title: "Song",
        artist: "Artist",
        durationSeconds: 200,
      },
      queue: [],
    }),
  } as unknown as Coordinator;

  expect(await runMentionCommand(coordinator, "U1", { type: "end" })).toEqual({
    ok: true,
    text: "Ended the session.",
  });
  expect(
    await runMentionCommand(coordinator, "U1", { type: "volume", change: 10 }),
  ).toEqual({ ok: true, text: "Volume 45%." });
  expect(await runMentionCommand(coordinator, "U1", { type: "skip" })).toEqual({
    ok: false,
    text: "You do not have permission for that.",
  });
  expect(
    await runMentionCommand(coordinator, "U1", { type: "now-playing" }),
  ).toEqual({
    ok: true,
    text: "Now playing *Song* by Artist (1:05 / 3:20). Paused.",
  });
  expect(await runMentionCommand(coordinator, "U1", { type: "queue" })).toEqual(
    { ok: true, text: "The queue is empty." },
  );
  expect(
    await runMentionCommand(coordinator, "U1", {
      type: "volume",
      change: 10,
      readAs: "volume up",
    }),
  ).toEqual({ ok: true, text: "Volume 45%. (Read as `volume up`.)" });
  expect(
    await runMentionCommand(coordinator, "U1", { type: "shuffle" }),
  ).toEqual({ ok: false, text: "I couldn't do that. Try again in a moment." });
  expect(calls).toEqual([
    ["end", "U1"],
    ["volume", "U1", 10],
    ["volume", "U1", 10],
  ]);
});

test("a link is added as the Add dialog reads it, and titles are escaped", async () => {
  const added: string[] = [];
  const coordinator = {
    primeManager: async () => {},
    agentSearch: async () => ({
      ok: true,
      results: [{ label: "Add playlist", reference: "bulkref_1" }],
    }),
    agentAdd: async (_userId: string, reference: string) => {
      added.push(reference);
      return { ok: true, added: [{ title: "<Tom & Jerry>", artist: "A&B" }] };
    },
  } as unknown as Coordinator;
  expect(
    await runMentionCommand(coordinator, "U1", {
      type: "add",
      url: "https://www.youtube.com/playlist?list=PL1",
    }),
  ).toEqual({
    ok: true,
    text: "Added *&lt;Tom &amp; Jerry&gt;* by A&amp;B.",
  });
  expect(added).toEqual(["bulkref_1"]);
});

test("a mention to skip from someone who may only vote says how the vote stands", async () => {
  const coordinator = {
    primeManager: async () => {},
    agentSkip: async () => ({
      ok: true,
      voted: { votes: 1, needed: 3 },
      message: "Voted to skip. 1 of 3 votes.",
    }),
  } as unknown as Coordinator;
  expect(await runMentionCommand(coordinator, "U1", { type: "skip" })).toEqual({
    ok: true,
    text: "Voted to skip. 1 of 3 votes.",
  });
});

test("iddqd starts Doom, typed exactly, and is not in the help", async () => {
  expect(parseMentionCommand("iddqd")).toEqual({ type: "doom" });
  expect(parseMentionCommand("IDDQD!")).toEqual({ type: "doom" });
  for (const text of ["iddq", "idkfa", "idqdd", "play doom", "doom"])
    expect(parseMentionCommand(text)).toBeUndefined();
  expect(commandHelp).not.toMatch(/iddqd|doom/i);

  const players: string[] = [];
  const coordinator = {
    primeManager: async () => {},
    startDoom: async (userId: string) => {
      players.push(userId);
      return [
        { ok: false, error: "Doom didn’t start." },
        { ok: true },
        { ok: true, channelId: "C1" },
      ][players.length - 1];
    },
  } as unknown as Coordinator;
  const run = () => runMentionCommand(coordinator, "U1", { type: "doom" });
  expect(await run()).toEqual({ ok: false, text: "Doom didn’t start." });
  expect(await run()).toEqual({
    ok: true,
    text: "Doom is on my tile. Play it with the buttons.",
  });
  // The controls can be in a channel of their own.
  expect(await run()).toEqual({
    ok: true,
    text: "Doom is on my tile. Play it with the buttons in <#C1>.",
  });
  expect(players).toEqual(["U1", "U1", "U1"]);
});
