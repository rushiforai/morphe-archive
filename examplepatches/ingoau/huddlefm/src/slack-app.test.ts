import { expect, test } from "bun:test";
import {
  ackEnvelope,
  normalizeInteraction,
  SlackAppAdapter,
  slackErrorCode,
  slackRetryDelay,
  startHeartbeat,
  type HeartbeatSocket,
} from "./slack-app.ts";

const sleep = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms));

function fakeSocket() {
  const listeners = new Map<string, (() => void)[]>();
  return {
    pings: 0,
    terminated: false,
    ping() {
      this.pings++;
    },
    terminate() {
      this.terminated = true;
    },
    addEventListener(type: "pong", listener: () => void) {
      listeners.set(type, [...(listeners.get(type) ?? []), listener]);
    },
    pong() {
      for (const listener of listeners.get("pong") ?? []) listener();
    },
  };
}

function apiError(code: string) {
  return Object.assign(new Error(`An API error occurred: ${code}`), {
    data: { error: code },
  });
}

function adapterWithViews(
  update: (options: Record<string, unknown>) => unknown,
) {
  const adapter = new SlackAppAdapter({ xapp: "xapp-1", xoxp: "xoxp-1" });
  Reflect.set(adapter, "interactive", { views: { update } });
  return adapter;
}

test("reads the reason out of a Slack API error", () => {
  expect(slackErrorCode(apiError("hash_conflict"))).toBe("hash_conflict");
  expect(slackErrorCode(new Error("hash_conflict"))).toBeUndefined();
  expect(slackErrorCode(undefined)).toBeUndefined();
});

test("waits out a rate limit and backs off from passing failures", () => {
  expect(slackRetryDelay({ retryAfter: 7 }, 1)).toBe(7_000);
  expect(slackRetryDelay(new Error("socket hang up"), 1)).toBe(1_000);
  expect(slackRetryDelay(new Error("socket hang up"), 3)).toBe(4_000);
  expect(slackRetryDelay(apiError("internal_error"), 2)).toBe(2_000);
  // Trying again would not help.
  expect(slackRetryDelay(apiError("message_not_found"), 1)).toBeUndefined();
  expect(slackRetryDelay(new Error("socket hang up"), 6)).toBeUndefined();
});

test("updates the current view when a modal hash is stale", async () => {
  const calls: Record<string, unknown>[] = [];
  const adapter = adapterWithViews(async (options) => {
    calls.push(options);
    if (calls.length === 1) throw apiError("hash_conflict");
    return { view: { id: "V123", hash: "fresh" } };
  });

  expect(await adapter.updateModal("V123", "stale", { type: "modal" })).toEqual(
    {
      id: "V123",
      hash: "fresh",
    },
  );
  expect(calls).toEqual([
    { view_id: "V123", hash: "stale", view: { type: "modal" } },
    { view_id: "V123", view: { type: "modal" } },
  ]);
});

test("reports modal update failures other than a stale hash", async () => {
  const calls: Record<string, unknown>[] = [];
  const adapter = adapterWithViews(async (options) => {
    calls.push(options);
    throw apiError("not_found");
  });

  await expect(
    adapter.updateModal("V123", "stale", { type: "modal" }),
  ).rejects.toThrow("not_found");
  expect(calls).toHaveLength(1);
});

test("acknowledges on the socket that received the envelope", () => {
  const sent: string[] = [];
  expect(
    ackEnvelope({ send: (value) => sent.push(String(value)) }, "envelope", {
      options: [],
    }),
  ).toBeTrue();
  expect(sent).toEqual([
    JSON.stringify({ envelope_id: "envelope", payload: { options: [] } }),
  ]);
});

test("normalizes block actions using immutable values", () => {
  expect(
    normalizeInteraction({
      type: "block_actions",
      user: { id: "U123" },
      response_url: "https://hooks.slack.com/actions/test",
      actions: [{ action_id: "next_track", value: "queue_123" }],
      view: { id: "V123", hash: "hash", previous_view_id: "V122" },
    }),
  ).toEqual({
    type: "block_actions",
    userId: "U123",
    actionId: "next_track",
    value: "queue_123",
    channelId: "",
    messageTs: "",
    triggerId: "",
    responseUrl: "https://hooks.slack.com/actions/test",
    viewId: "V123",
    viewHash: "hash",
    previousViewId: "V122",
    metadata: "",
    state: {},
  });
});

test("normalizes suggestion queries", () => {
  expect(
    normalizeInteraction({
      type: "block_suggestion",
      user: { id: "U123" },
      action_id: "selection",
      value: "midnight city",
    }),
  ).toEqual({
    type: "block_suggestion",
    userId: "U123",
    actionId: "selection",
    value: "midnight city",
    channelId: "",
    messageTs: "",
    triggerId: "",
    metadata: "",
    state: {},
  });
});

test("heartbeat keeps pinging while pongs arrive", async () => {
  const socket = fakeSocket();
  const stop = startHeartbeat(socket, { intervalMs: 5, timeoutMs: 40 });
  const pongTimer = setInterval(() => socket.pong(), 5);
  await sleep(100);
  clearInterval(pongTimer);
  stop();
  expect(socket.pings).toBeGreaterThan(5);
  expect(socket.terminated).toBeFalse();
});

test("heartbeat terminates a socket that stops answering pings", async () => {
  const socket = fakeSocket();
  const stale: number[] = [];
  const stop = startHeartbeat(socket, {
    intervalMs: 5,
    timeoutMs: 30,
    onStale: (silentMs) => stale.push(silentMs),
  });
  await sleep(100);
  stop();
  expect(socket.terminated).toBeTrue();
  expect(stale).toHaveLength(1);
  expect(stale[0]).toBeGreaterThanOrEqual(30);
  // Pinging stops once the socket is terminated.
  const pings = socket.pings;
  await sleep(20);
  expect(socket.pings).toBe(pings);
});

test("heartbeat stops pinging after it is cancelled", async () => {
  const socket = fakeSocket();
  const stop = startHeartbeat(socket, { intervalMs: 5, timeoutMs: 1000 });
  await sleep(20);
  stop();
  const pings = socket.pings;
  await sleep(20);
  expect(socket.pings).toBe(pings);
  expect(socket.terminated).toBeFalse();
});

test("heartbeat closes a real connection whose peer stops responding", async () => {
  // Bun's server answers pings automatically, so stall the client instead:
  // a socket that never receives pongs is indistinguishable from a dead peer.
  const server = Bun.serve({
    port: 0,
    fetch(request, server) {
      return server.upgrade(request) ? undefined : new Response("no");
    },
    websocket: { message() {} },
  });
  try {
    const socket = new WebSocket(`ws://localhost:${server.port}`);
    await new Promise((resolve) => socket.addEventListener("open", resolve));
    const closed = new Promise<CloseEvent>((resolve) =>
      socket.addEventListener("close", resolve),
    );
    const real = socket as unknown as HeartbeatSocket;
    const stop = startHeartbeat(
      {
        ping: () => {},
        terminate: () => real.terminate(),
        addEventListener: (type, listener) =>
          real.addEventListener(type, listener),
      },
      { intervalMs: 5, timeoutMs: 30 },
    );
    try {
      expect((await closed).code).toBe(1006);
    } finally {
      stop();
    }
  } finally {
    server.stop(true);
  }
});

test("names a listener by display name, and keeps full names for records", async () => {
  const adapter = new SlackAppAdapter({ xapp: "xapp-1", xoxp: "xoxp-1" });
  const profiles: Record<string, unknown> = {
    U1: {
      name: "ada",
      profile: { real_name: "Ada Lovelace", display_name: "Ada" },
    },
    U2: { name: "bob", profile: { real_name: "Bob Smith", display_name: " " } },
    U3: { name: "cy", profile: {} },
  };
  let calls = 0;
  let failing = true;
  Reflect.set(adapter, "web", {
    users: {
      info: async ({ user }: { user: string }) => {
        calls++;
        if (user === "U4" && failing) throw new Error("socket hang up");
        return { user: profiles[user] ?? { name: "dee" } };
      },
    },
  });
  expect(await adapter.displayName("U1")).toBe("Ada");
  expect(await adapter.userName("U1")).toBe("Ada Lovelace");
  expect(calls).toBe(1);
  expect(await adapter.displayName("U2")).toBe("Bob Smith");
  expect(await adapter.displayName("U3")).toBe("cy");
  expect(await adapter.userName("U3")).toBe("cy");
  // A failed lookup is tried again rather than kept.
  expect(await adapter.displayName("U4")).toBe("U4");
  failing = false;
  expect(await adapter.displayName("U4")).toBe("dee");
});

test("starts through a first socket that closes before hello, connecting again once", async () => {
  let connections = 0;
  const reconnected = Promise.withResolvers<void>();
  const server = Bun.serve({
    port: 0,
    fetch(request, server) {
      return server.upgrade(request) ? undefined : new Response("no");
    },
    websocket: {
      open(socket) {
        if (++connections === 1) return socket.close(1000, "bye");
        socket.send(JSON.stringify({ type: "hello" }));
        reconnected.resolve();
      },
      message() {},
    },
  });
  const originalFetch = globalThis.fetch;
  globalThis.fetch = (async () =>
    Response.json({
      ok: true,
      url: `ws://localhost:${server.port}`,
    })) as unknown as typeof fetch;
  const adapter = new SlackAppAdapter({ xapp: "xapp-1", xoxp: "xoxp-1" });
  try {
    await adapter.start({ initialDelayMs: 10 });
    await reconnected.promise;
    await sleep(1_500);
    expect(connections).toBe(2);
  } finally {
    await adapter.stop();
    server.stop(true);
    globalThis.fetch = originalFetch;
  }
}, 20_000);

test("waits for the network to open Socket Mode, connecting once more per failure", async () => {
  const originalFetch = globalThis.fetch;
  const sockets = { opened: 0 };
  const server = Bun.serve({
    port: 0,
    fetch(request, server) {
      return server.upgrade(request) ? undefined : new Response("no");
    },
    websocket: {
      open(socket) {
        // The first socket is dropped before Slack says hello.
        if (++sockets.opened === 1) socket.close(1000, "bye");
        else socket.send(JSON.stringify({ type: "hello" }));
      },
      message() {},
    },
  });
  const outcomes: (() => Response)[] = [
    () => {
      throw Object.assign(new TypeError("ECONNREFUSED: Unable to connect"), {
        code: "ECONNREFUSED",
      });
    },
    () => new Response("Bad gateway", { status: 502 }),
  ];
  let requests = 0;
  globalThis.fetch = (async () => {
    requests++;
    const next = outcomes.shift();
    return next
      ? next()
      : Response.json({ ok: true, url: `ws://localhost:${server.port}/` });
  }) as unknown as typeof fetch;
  const adapter = new SlackAppAdapter({ xapp: "xapp-1", xoxp: "xoxp-1" });
  try {
    await adapter.start({ initialDelayMs: 10 });
    expect(requests).toBe(4);
    // The dropped socket's close schedules no reconnect beside the retry.
    await sleep(1_500);
    expect(sockets.opened).toBe(2);
    expect(requests).toBe(4);
  } finally {
    await adapter.stop();
    server.stop(true);
    globalThis.fetch = originalFetch;
  }
}, 20_000);

test("fails at once to start Socket Mode with a token Slack rejects", async () => {
  const originalFetch = globalThis.fetch;
  let requests = 0;
  globalThis.fetch = (async () => {
    requests++;
    return Response.json({ ok: false, error: "invalid_auth" });
  }) as unknown as typeof fetch;
  const adapter = new SlackAppAdapter({ xapp: "xapp-1", xoxp: "xoxp-1" });
  try {
    await expect(adapter.start({ sleep: async () => {} })).rejects.toThrow(
      "apps.connections.open failed: invalid_auth",
    );
    expect(requests).toBe(1);
  } finally {
    await adapter.stop();
    globalThis.fetch = originalFetch;
  }
});
