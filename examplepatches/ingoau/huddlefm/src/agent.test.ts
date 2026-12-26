import { expect, test } from "bun:test";
import { z } from "zod";
import type { Coordinator } from "./coordinator.ts";
import {
  agentCommandResult,
  agentConfigured,
  agentTools,
  isAgentBusy,
  isBareMention,
  RateLimiter,
  resetAgentRateLimits,
  runAgentCommand,
  stripMentions,
} from "./agent.ts";

test("isBareMention accepts only the bot mention", () => {
  expect(isBareMention("<@UBOT>", "UBOT")).toBe(true);
  expect(isBareMention("  <@UBOT|huddlefm>  ", "UBOT")).toBe(true);
  expect(isBareMention("<@UBOT> add lo-fi", "UBOT")).toBe(false);
  expect(isBareMention("hey <@UBOT>", "UBOT")).toBe(false);
  expect(isBareMention("<@UOTHER>", "UBOT")).toBe(false);
});

test("stripMentions removes bot tags", () => {
  expect(stripMentions("<@UBOT> queue up radiohead", "UBOT")).toBe(
    "queue up radiohead",
  );
  expect(stripMentions("<@UBOT|HuddleFM> skip", "UBOT")).toBe("skip");
});

test("agentConfigured reflects OpenRouter credentials", () => {
  const previous = process.env.OPENROUTER_API_KEY;
  try {
    delete process.env.OPENROUTER_API_KEY;
    expect(agentConfigured()).toBe(false);
    process.env.OPENROUTER_API_KEY = "test-key";
    expect(agentConfigured()).toBe(true);
  } finally {
    if (previous === undefined) delete process.env.OPENROUTER_API_KEY;
    else process.env.OPENROUTER_API_KEY = previous;
  }
});

test("isAgentBusy starts false", () => {
  expect(isAgentBusy("UTEST")).toBe(false);
});

test("agentCommandResult fails when a coordinator tool reports an error", () => {
  expect(
    agentCommandResult({
      text: "Skipped the current track.",
      steps: [
        {
          toolResults: [
            {
              output: { ok: false, error: "Nothing is playing." },
            },
          ],
        },
      ],
    }),
  ).toEqual({ ok: false, text: "Nothing is playing." });
});

test("agentCommandResult shows the agent's reply once something worked", () => {
  // It tried a song that was too long, then added another.
  expect(
    agentCommandResult({
      text: "That mix was too long, so I added Song instead.",
      steps: [
        {
          toolResults: [
            { toolName: "search_tracks", output: { ok: true, results: [] } },
          ],
        },
        {
          toolResults: [
            {
              toolName: "add_tracks",
              output: { ok: false, error: "That track is too long" },
            },
          ],
        },
        {
          toolResults: [
            {
              toolName: "add_tracks",
              output: { ok: true, added: [{ title: "Song" }] },
            },
          ],
        },
      ],
    }),
  ).toEqual({
    ok: true,
    text: "That mix was too long, so I added Song instead.",
  });
});

test("agentCommandResult shows the last error when only looking worked", () => {
  expect(
    agentCommandResult({
      text: "Added it.",
      steps: [
        {
          toolResults: [
            { toolName: "search_tracks", output: { ok: true, results: [] } },
            {
              toolName: "add_tracks",
              output: { ok: false, error: "Track selection expired" },
            },
            {
              toolName: "add_tracks",
              output: { ok: false, error: "That track is too long" },
            },
          ],
        },
      ],
    }),
  ).toEqual({ ok: false, text: "That track is too long" });
});

test("the tools follow the mode, like the player does", () => {
  const tools = (videoMode: boolean) =>
    agentTools(
      { videoMode } as unknown as Coordinator,
      "U1",
    ) as unknown as Record<string, { inputSchema: z.ZodObject }>;
  const fields = (tool: { inputSchema: z.ZodObject }) =>
    Object.keys(tool.inputSchema.shape);
  const music = tools(false);
  expect(music.jump_to).toBeUndefined();
  expect(music.set_captions).toBeUndefined();
  expect(fields(music.add_tracks!)).toEqual(["references", "withVideoMode"]);
  expect(fields(music.update_settings!)).toContain("autoplayMode");
  expect(fields(music.update_settings!)).toContain("mode");
  const video = tools(true);
  expect(video.jump_to).toBeDefined();
  expect(video.set_captions).toBeDefined();
  expect(fields(video.add_tracks!)).toEqual(["references"]);
  for (const field of ["displayMode", "autoplayMode", "transitionMode"])
    expect(fields(video.update_settings!)).not.toContain(field);
  // Autoplay in video mode is related videos, on or off.
  expect(fields(video.update_settings!)).toEqual(
    expect.arrayContaining(["mode", "autoplay", "loopMode", "hostUserId"]),
  );
});

test("the agent offers each permission preset", () => {
  const tools = agentTools(
    { videoMode: false } as unknown as Coordinator,
    "U1",
  ) as unknown as Record<string, { inputSchema: z.ZodObject }>;
  const preset = tools.update_settings!.inputSchema.shape
    .permissionPreset as z.ZodOptional<z.ZodEnum>;
  expect(preset.unwrap().options).toEqual([
    "default",
    "restrictive",
    "host-only",
    "collaborative",
  ]);
});

test("RateLimiter allows each window's limit, then says how long to wait", () => {
  let now = 0;
  const limiter = new RateLimiter(
    [
      { limit: 2, windowMs: 1_000 },
      { limit: 3, windowMs: 10_000 },
    ],
    () => now,
  );
  for (const at of [0, 100]) {
    now = at;
    expect(limiter.retryAfter("U1")).toBe(0);
    limiter.record("U1");
  }
  now = 200;
  expect(limiter.retryAfter("U1")).toBe(800);
  expect(limiter.retryAfter("U2")).toBe(0);
  now = 1_000;
  expect(limiter.retryAfter("U1")).toBe(0);
  limiter.record("U1");
  // the longer window is full until the first use is 10 seconds old
  now = 5_000;
  expect(limiter.retryAfter("U1")).toBe(5_000);
  now = 10_000;
  expect(limiter.retryAfter("U1")).toBe(0);
});

test("runAgentCommand turns away who can't use the player, and stops a user after a few requests a minute", async () => {
  const previous = process.env.OPENROUTER_API_KEY;
  delete process.env.OPENROUTER_API_KEY;
  resetAgentRateLimits();
  const allowed = new Set<string>();
  const coordinator = {
    id: "S1",
    videoMode: false,
    communismMode: false,
    primeManager: async () => {},
    mayUseAgent: async (userId: string) => allowed.has(userId),
  } as unknown as Coordinator;
  const ask = (userId: string) =>
    runAgentCommand({
      coordinator,
      userId,
      text: "<@UBOT> add some jazz",
      botUserId: "UBOT",
    });
  try {
    // Turning someone away costs them none of their requests.
    for (let index = 0; index < 5; index++)
      expect((await ask("U1")).text).toBe(
        "Join the huddle before using the player.",
      );
    allowed.add("U1").add("U2");
    // Without a key each request fails, but still counts.
    const missingKeyReply = "I couldn’t do that. Try the player instead.";
    for (let index = 0; index < 3; index++)
      expect((await ask("U1")).text).toBe(missingKeyReply);
    const limited = await ask("U1");
    expect(limited.ok).toBe(false);
    expect(limited.text).toContain("You’ve hit your request limit.");
    expect((await ask("U2")).text).toBe(missingKeyReply);
  } finally {
    resetAgentRateLimits();
    if (previous === undefined) delete process.env.OPENROUTER_API_KEY;
    else process.env.OPENROUTER_API_KEY = previous;
  }
});

test("an empty rate limit setting is the default, not zero", async () => {
  const name = "AGENT_LIMIT_PER_HOUR";
  const previous = process.env[name];
  process.env[name] = " ";
  try {
    const { limitFromEnv } = await import("./agent.ts");
    expect(limitFromEnv(name, 100)).toBe(100);
    process.env[name] = "0";
    expect(limitFromEnv(name, 100)).toBe(0);
    process.env[name] = "lots";
    expect(limitFromEnv(name, 100)).toBe(100);
  } finally {
    if (previous === undefined) delete process.env[name];
    else process.env[name] = previous;
  }
});

test("add_tracks takes a bounded list of references", () => {
  const tools = agentTools(
    { videoMode: false } as unknown as Coordinator,
    "U1",
  ) as unknown as Record<string, { inputSchema: z.ZodObject }>;
  const parse = (count: number) =>
    tools.add_tracks!.inputSchema.safeParse({
      references: Array.from({ length: count }, (_, index) => `ref-${index}`),
    }).success;
  expect(parse(25)).toBe(true);
  expect(parse(26)).toBe(false);
});
