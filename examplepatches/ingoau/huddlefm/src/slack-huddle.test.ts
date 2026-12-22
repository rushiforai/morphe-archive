import { expect, test } from "bun:test";
import {
  SlackHuddleAdapter,
  afterHuddleStartup,
  activeHuddleRoom,
  activeRoomFromInfo,
  channelAccess,
  channelManagerIds,
  huddleHasParticipant,
  isPublicChannel,
  normalizeInvitedJoinResponse,
  normalizeJoinResponse,
  normalizeRealtimeEvent,
  roomOwnsThread,
  userHuddleCallId,
  verifySlackIdentity,
} from "./slack-huddle.ts";

const noWait = { sleep: async () => {} };
const offline = () => {
  throw Object.assign(new TypeError("getaddrinfo EAI_AGAIN slack.test"), {
    code: "EAI_AGAIN",
  });
};
const identity = {
  workspaceUrl: "https://slack.test",
  xoxp: "xoxp-1",
  xoxc: "xoxc-1",
  xoxd: "cookie",
};

test("waits for the network to verify Slack credentials", async () => {
  const originalFetch = globalThis.fetch;
  const outcomes: (() => Response)[] = [
    offline,
    offline,
    () => Response.json({ ok: false }, { status: 503 }),
    () => new Response("<html>captive portal</html>"),
  ];
  let requests = 0;
  globalThis.fetch = (async () => {
    requests++;
    const next = outcomes.shift();
    return next ? next() : Response.json({ ok: true, user_id: "UBOT" });
  }) as unknown as typeof fetch;
  try {
    await expect(verifySlackIdentity(identity, noWait)).resolves.toBe("UBOT");
    // Both tokens are checked together, until both answer.
    expect(outcomes).toEqual([]);
    expect(requests).toBeGreaterThanOrEqual(6);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("fails at once on Slack credentials Slack rejects", async () => {
  const originalFetch = globalThis.fetch;
  let requests = 0;
  globalThis.fetch = (async () => {
    requests++;
    return Response.json({ ok: false, error: "invalid_auth" });
  }) as unknown as typeof fetch;
  try {
    await expect(verifySlackIdentity(identity, noWait)).rejects.toThrow(
      "auth.test failed: invalid_auth",
    );
    expect(requests).toBe(2);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("fails on a rejected token while the other is still rate limited", async () => {
  const originalFetch = globalThis.fetch;
  let limited = 0;
  globalThis.fetch = (async (_input, init) => {
    const token = (init?.body as URLSearchParams).get("token");
    if (token !== "xoxp-1")
      return Response.json({ ok: false, error: "invalid_auth" });
    // Limited until well after the other token was rejected.
    return ++limited < 50
      ? Response.json({ ok: false }, { status: 429 })
      : Response.json({ ok: true, user_id: "UBOT" });
  }) as typeof fetch;
  try {
    await expect(verifySlackIdentity(identity, noWait)).rejects.toThrow(
      "auth.test failed: invalid_auth",
    );
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("retries the first huddle connection until Slack answers", async () => {
  const originalFetch = globalThis.fetch;
  const outcomes: (() => Response)[] = [offline, offline];
  let requests = 0;
  globalThis.fetch = (async () => {
    requests++;
    const next = outcomes.shift();
    return next
      ? next()
      : Response.json({ ok: false, error: "account_inactive" });
  }) as unknown as typeof fetch;
  const adapter = new SlackHuddleAdapter({
    workspaceUrl: "https://slack.test",
    xoxc: "token",
    xoxd: "cookie",
    mediaRegion: "us-east-1",
  });
  try {
    // A rejected session still ends startup, once Slack can say so.
    await expect(adapter.start(() => {}, noWait)).rejects.toThrow(
      "Selfbot auth failed: account_inactive",
    );
    expect(requests).toBe(3);
  } finally {
    adapter.stop();
    globalThis.fetch = originalFetch;
  }
});

test("reads participants from the room info response envelope", async () => {
  const originalFetch = globalThis.fetch;
  const responses = [
    Response.json({
      ok: true,
      participants: ["wrong-level"],
      room: { participants: ["U1", { user_id: "U2" }] },
    }),
    Response.json({ ok: false, error: "invalid_auth" }),
    Response.json({ ok: true }),
    Response.json({ ok: true, room: { id: "R123" } }),
  ];
  globalThis.fetch = (() =>
    Promise.resolve(responses.shift()!)) as unknown as typeof fetch;
  const adapter = new SlackHuddleAdapter({
    workspaceUrl: "https://slack.test",
    xoxc: "token",
    xoxd: "cookie",
    mediaRegion: "us-east-1",
  });
  try {
    await expect(adapter.participants("R123")).resolves.toEqual(["U1", "U2"]);
    await expect(adapter.participants("R123")).rejects.toThrow(
      "screenhero.rooms.info failed: invalid_auth",
    );
    await expect(adapter.participants("R123")).rejects.toThrow(
      "Slack response is missing room",
    );
    await expect(adapter.participants("R123")).rejects.toThrow(
      "Slack response is missing room.participants",
    );
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("returns a created companion channel when setting its topic fails", async () => {
  const originalFetch = globalThis.fetch;
  const adapter = new SlackHuddleAdapter({
    workspaceUrl: "https://slack.test",
    xoxc: "token",
    xoxd: "cookie",
    mediaRegion: "us-east-1",
  });
  const topicOutcomes = [
    () => Response.json({ ok: false, error: "not_allowed" }),
    () => Response.json({ ok: false }, { status: 503 }),
    () => {
      throw new Error("network failure");
    },
  ];

  try {
    for (const topicOutcome of topicOutcomes) {
      const requests: string[] = [];
      globalThis.fetch = (async (input) => {
        const path = new URL(String(input)).pathname;
        requests.push(path);
        if (path === "/api/conversations.create")
          return Response.json({ ok: true, channel: { id: "CCOMP" } });
        return topicOutcome();
      }) as typeof fetch;

      await expect(adapter.createCompanionChannel("CSOURCE")).resolves.toBe(
        "CCOMP",
      );
      expect(requests).toEqual([
        "/api/conversations.create",
        "/api/conversations.setTopic",
      ]);
    }
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("roomOwnsThread matches the UI thread and the original huddle thread", () => {
  const companionRoom = {
    uiChannelId: "CCOMP",
    uiThreadTs: "",
    sourceChannelId: "CSOURCE",
    huddleThreadTs: "111.222",
  };
  expect(roomOwnsThread(companionRoom, "CSOURCE", "111.222")).toBe(true);
  expect(roomOwnsThread(companionRoom, "CCOMP", "")).toBe(true);
  expect(roomOwnsThread(companionRoom, "CCOMP", "111.222")).toBe(false);
  expect(roomOwnsThread(companionRoom, "CSOURCE", "999.000")).toBe(false);

  const inlineRoom = {
    uiChannelId: "CSOURCE",
    uiThreadTs: "111.222",
    sourceChannelId: "CSOURCE",
    huddleThreadTs: "111.222",
  };
  expect(roomOwnsThread(inlineRoom, "CSOURCE", "111.222")).toBe(true);
  expect(roomOwnsThread(inlineRoom, "COTHER", "111.222")).toBe(false);
});

test("classifies channel access", () => {
  expect(channelAccess({ is_member: true, is_private: true })).toBe("ready");
  expect(channelAccess({ is_member: false, is_private: false })).toBe("join");
  expect(channelAccess({ is_member: false, is_private: true })).toBe("decline");
  expect(channelAccess()).toBe("decline");
  expect(channelAccess({ is_member: true, is_archived: true })).toBe("decline");
});

test("tells public channels from private ones", () => {
  expect(isPublicChannel({ is_private: false })).toBe(true);
  expect(isPublicChannel({})).toBe(false);
  expect(isPublicChannel({ is_private: true })).toBe(false);
  expect(isPublicChannel({ is_im: true })).toBe(false);
  expect(isPublicChannel({ is_mpim: true })).toBe(false);
  expect(isPublicChannel()).toBe(false);
});

test("asks the bot's session whether a channel is public", async () => {
  const originalFetch = globalThis.fetch;
  const asked: string[] = [];
  const channels: Record<string, unknown> = {
    CPUBLIC: {
      ok: true,
      channel: { id: "CPUBLIC", is_channel: true, is_private: false },
    },
    GPRIVATE: { ok: true, channel: { id: "GPRIVATE", is_private: true } },
    CGONE: { ok: false, error: "channel_not_found" },
  };
  globalThis.fetch = ((_url: URL, init: RequestInit) => {
    const body = init.body as URLSearchParams;
    expect(body.get("token")).toBe("token");
    const channel = body.get("channel")!;
    asked.push(channel);
    return Promise.resolve(Response.json(channels[channel]));
  }) as unknown as typeof fetch;
  const adapter = new SlackHuddleAdapter({
    workspaceUrl: "https://slack.test",
    xoxc: "token",
    xoxd: "cookie",
    mediaRegion: "us-east-1",
  });
  try {
    await expect(adapter.isPublicChannel("CPUBLIC")).resolves.toBe(true);
    await expect(adapter.isPublicChannel("CPUBLIC")).resolves.toBe(true);
    await expect(adapter.isPublicChannel("GPRIVATE")).resolves.toBe(false);
    await expect(adapter.isPublicChannel("CGONE")).resolves.toBe(false);
    expect(asked).toEqual(["CPUBLIC", "GPRIVATE", "CGONE"]);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("normalizes the private join response without nullable MeetingFeatures", () => {
  expect(
    normalizeJoinResponse({
      ok: true,
      call: {
        call_id: "call",
        free_willy: {
          meeting: { MeetingId: "meeting", MeetingFeatures: null },
          attendee: { AttendeeId: "attendee", JoinToken: "secret" },
        },
      },
      canvas: { thread_channel_id: "channel", root_thread_ts: "123.456" },
      huddle: { id: "huddle", created_by: "creator", participants: ["U1"] },
    }),
  ).toEqual({
    huddleCallId: "call",
    huddleId: "huddle",
    huddleCreatorId: "creator",
    participantIds: ["U1"],
    uiChannelId: "channel",
    uiThreadTs: "123.456",
    chimeMeeting: { MeetingId: "meeting" },
    chimeAttendee: { AttendeeId: "attendee", JoinToken: "secret" },
  });
});

test("does not leak a failed response", () => {
  expect(() =>
    normalizeJoinResponse({
      ok: false,
      error: "invalid_auth",
      token: "secret",
    }),
  ).toThrow("rooms.join failed: invalid_auth");
});

test("normalizes an invited huddle from room metadata", () => {
  expect(
    normalizeInvitedJoinResponse(
      {
        ok: true,
        room: {
          id: "R123",
          created_by: "U1",
          participants: ["U1"],
          thread_root_ts: "123.456",
        },
      },
      "C123",
      {
        meeting: { MeetingId: "meeting", MeetingFeatures: null },
        attendee: { AttendeeId: "attendee", JoinToken: "secret" },
      },
    ),
  ).toEqual({
    huddleCallId: "R123",
    huddleId: "R123",
    huddleCreatorId: "U1",
    participantIds: ["U1"],
    uiChannelId: "C123",
    uiThreadTs: "123.456",
    chimeMeeting: { MeetingId: "meeting" },
    chimeAttendee: { AttendeeId: "attendee", JoinToken: "secret" },
  });
});

test("early invitations wait for restores while membership events can reach the restored session", async () => {
  const ready = Promise.withResolvers<void>();
  const restored = Promise.withResolvers<void>();
  const seen: string[] = [];
  const dispatch = afterHuddleStartup(
    (event) => seen.push(event.type),
    ready.promise,
    restored.promise,
  );
  dispatch({
    type: "HuddleInvited",
    callId: "R1",
    channelId: "C1",
    inviterUserId: "U1",
  });
  dispatch({ type: "MemberJoined", callId: "R1", userId: "U1" });
  expect(seen).toEqual([]);
  ready.resolve();
  await ready.promise;
  dispatch({
    type: "HuddleStarted",
    callId: "R2",
    channelId: "C2",
    threadTs: "1.2",
    participantIds: [],
  });
  expect(seen).toEqual(["MemberJoined"]);
  restored.resolve();
  await restored.promise;
  dispatch({ type: "MemberLeft", callId: "R1", userId: "U1" });
  expect(seen).toEqual([
    "MemberJoined",
    "HuddleInvited",
    "HuddleStarted",
    "MemberLeft",
  ]);
});

test("ending a huddle during recovery cancels its pending joins only", async () => {
  const restored = Promise.withResolvers<void>();
  const seen: string[] = [];
  const dispatch = afterHuddleStartup(
    (event) => seen.push(event.type),
    Promise.resolve(),
    restored.promise,
  );
  const invite = {
    type: "HuddleInvited" as const,
    callId: "R1",
    channelId: "C1",
    inviterUserId: "U1",
  };
  dispatch(invite);
  dispatch({
    type: "HuddleStarted",
    callId: "R1",
    channelId: "C1",
    threadTs: "1.2",
    participantIds: [],
  });
  dispatch({ ...invite, callId: "R2" });
  dispatch({ type: "HuddleEnded", callId: "R1" });
  restored.resolve();
  await restored.promise;
  expect(seen).toEqual(["HuddleEnded", "HuddleInvited"]);
});

test("a successful prefetch without a thread retries once Slack has created it", async () => {
  const adapter = createTestAdapter();
  const room = { id: "R1", created_by: "U1", participants: ["U1"] };
  const deadlines: (number | undefined)[] = [];
  Reflect.set(adapter, "roomInfo", async (_id: string, deadline?: number) => {
    deadlines.push(deadline);
    return {
      ok: true,
      room: deadline ? room : { ...room, canvas_thread_ts: "1.2" },
    };
  });
  const joined = await adapter.joinInvited(
    "C1",
    "R1",
    { meeting: {}, attendee: {} },
    adapter.prefetchInvitedRoom("R1"),
  );
  expect(deadlines).toEqual([1500, undefined]);
  expect(joined.uiThreadTs).toBe("1.2");
});

test("a membership event during the access check invalidates only that invitation", async () => {
  const adapter = createTestAdapter();
  const lookups: string[] = [];
  let participants = ["U1", "U2"];
  Reflect.set(adapter, "roomInfo", async (id: string) => {
    lookups.push(id);
    return {
      ok: true,
      room: { id, created_by: "U1", thread_root_ts: "1.2", participants },
    };
  });
  const first = adapter.prefetchInvitedRoom("R1");
  const second = adapter.prefetchInvitedRoom("R2");
  await Promise.all([first, second]);
  participants = ["U1"];
  Reflect.get(adapter, "trackRealtimeRoom").call(
    adapter,
    {},
    {
      type: "MemberLeft",
      callId: "R1",
      userId: "U2",
    },
  );
  const credentials = { meeting: {}, attendee: {} };
  const refreshed = await adapter.joinInvited("C1", "R1", credentials, first);
  const unchanged = await adapter.joinInvited("C2", "R2", credentials, second);
  expect(refreshed.participantIds).toEqual(["U1"]);
  expect(unchanged.participantIds).toEqual(["U1", "U2"]);
  expect(lookups).toEqual(["R1", "R2", "R1"]);
});

test("a slow access check refreshes the invited room's membership", async () => {
  const adapter = createTestAdapter();
  const old = {
    id: "R1",
    created_by: "U1",
    thread_root_ts: "1.2",
    participants: ["U1"],
  };
  const current = { ...old, participants: ["U2"] };
  Reflect.set(adapter, "roomInfo", async () => ({ ok: true, room: old }));
  const stale = adapter.prefetchInvitedRoom("R1");
  (await stale)!.startedAt -= 5000;
  Reflect.set(adapter, "roomInfo", async () => ({ ok: true, room: current }));
  const joined = await adapter.joinInvited(
    "C1",
    "R1",
    { meeting: {}, attendee: {} },
    stale,
  );
  expect(joined.participantIds).toEqual(["U2"]);
});

test("prefetches an invitation without recording a join and retries after access changes", async () => {
  const adapter = createTestAdapter();
  const room = {
    id: "R123",
    created_by: "U1",
    participants: ["U1"],
    thread_root_ts: "123.456",
  };
  const credentials = { meeting: {}, attendee: {} };
  let lookups = 0;
  const original = globalThis.fetch;
  globalThis.fetch = (async () =>
    Response.json(
      ++lookups === 2
        ? { ok: false, error: "not_in_channel" }
        : { ok: true, room },
    )) as unknown as typeof fetch;
  try {
    const first = adapter.prefetchInvitedRoom("R123");
    await first;
    expect(Reflect.get(adapter, "activeCallsByThread").size).toBe(0);
    await adapter.joinInvited("C123", "R123", credentials, first);
    expect(lookups).toBe(1);
    const second = adapter.prefetchInvitedRoom("R123");
    await adapter.joinInvited("C123", "R123", credentials, second);
    expect(lookups).toBe(3);
    await expect(
      adapter.joinInvited("C123", "R_OTHER", credentials, first),
    ).rejects.toThrow("wrong huddle");
  } finally {
    globalThis.fetch = original;
  }
});

test("normalizes a huddle invitation with its actor", () => {
  expect(
    normalizeRealtimeEvent({
      type: "huddle_invite",
      channel_id: "C123",
      call_id: "R123",
      sender_user_id: "U123",
      free_willy: { meeting: "kept" },
    }),
  ).toEqual({
    type: "HuddleInvited",
    channelId: "C123",
    callId: "R123",
    inviterUserId: "U123",
    freeWilly: { meeting: "kept" },
  });
});

test("ignores edits when normalizing thread activity", () => {
  expect(
    normalizeRealtimeEvent({
      type: "message",
      subtype: "message_changed",
      channel: "C123",
      thread_ts: "1.0",
      ts: "2.0",
      user: "U123",
    }),
  ).toBeUndefined();
});

test("normalizes thread text for private websocket mentions", () => {
  expect(
    normalizeRealtimeEvent({
      type: "message",
      channel: "C123",
      thread_ts: "1.0",
      ts: "2.0",
      user: "U123",
      text: "<@U999> join",
    }),
  ).toEqual({
    type: "ThreadActivity",
    channelId: "C123",
    threadTs: "1.0",
    messageTs: "2.0",
    userId: "U123",
    text: "<@U999> join",
  });
});

test("normalizes top-level DMs including bot messages", () => {
  expect(
    normalizeRealtimeEvent({
      type: "message",
      channel: "D123",
      channel_type: "im",
      ts: "2.0",
      user: "U123",
      text: '{"v":1,"type":"skip"}',
    }),
  ).toEqual({
    type: "DirectMessage",
    channelId: "D123",
    messageTs: "2.0",
    userId: "U123",
    text: '{"v":1,"type":"skip"}',
  });
  expect(
    normalizeRealtimeEvent({
      type: "message",
      subtype: "bot_message",
      channel: "D456",
      ts: "3.0",
      bot_id: "B123",
      text: '{"v":1,"type":"status"}',
    }),
  ).toEqual({
    type: "DirectMessage",
    channelId: "D456",
    messageTs: "3.0",
    userId: "B123",
    botId: "B123",
    text: '{"v":1,"type":"status"}',
  });
  expect(
    normalizeRealtimeEvent({
      type: "message",
      channel: "D123",
      thread_ts: "1.0",
      ts: "2.0",
      user: "U123",
      text: "reply",
    }),
  ).toBeUndefined();
});

test("normalizes a huddle starting in a channel", () => {
  const started = {
    type: "message",
    subtype: "huddle_thread",
    channel: "C123",
    ts: "1.0",
    user: "U9",
    room: {
      id: "R123",
      created_by: "U1",
      has_ended: false,
      date_end: 0,
      participants: ["U1"],
    },
  };
  expect(normalizeRealtimeEvent(started)).toEqual({
    type: "HuddleStarted",
    channelId: "C123",
    threadTs: "1.0",
    callId: "R123",
    creatorUserId: "U1",
    participantIds: ["U1"],
  });
  expect(
    normalizeRealtimeEvent({
      ...started,
      room: { ...started.room, has_ended: true },
    }),
  ).toBeUndefined();
  // A non-root huddle_thread is ignored; huddles started inside an existing
  // thread arrive as thread_broadcast with a huddle room object.
  expect(
    normalizeRealtimeEvent({ ...started, thread_ts: "0.5" }),
  ).toBeUndefined();
  expect(
    normalizeRealtimeEvent({
      type: "message",
      subtype: "thread_broadcast",
      channel: "C123",
      ts: "2.0",
      thread_ts: "0.5",
      user: "U1",
      metadata: { event_type: "slack_system.huddle.started" },
      room: {
        id: "R456",
        call_family: "huddle",
        created_by: "U1",
        has_ended: false,
        date_end: 0,
        thread_root_ts: "0.5",
        participants: ["U1"],
      },
      root: {
        ts: "0.5",
        subtype: "huddle_thread",
        room: { id: "R000", has_ended: true },
      },
    }),
  ).toEqual({
    type: "HuddleStarted",
    channelId: "C123",
    threadTs: "0.5",
    callId: "R456",
    creatorUserId: "U1",
    participantIds: ["U1"],
  });
  // A regular broadcast reply inside a huddle thread has no top-level room.
  expect(
    normalizeRealtimeEvent({
      type: "message",
      subtype: "thread_broadcast",
      channel: "C123",
      ts: "2.5",
      thread_ts: "0.5",
      user: "U1",
      root: { ts: "0.5", subtype: "huddle_thread", room: { id: "R456" } },
    }),
  ).toBeUndefined();
  // A thread_broadcast with a room object still needs a positive huddle signal.
  expect(
    normalizeRealtimeEvent({
      ...started,
      subtype: "thread_broadcast",
    }),
  ).toBeUndefined();
  expect(
    normalizeRealtimeEvent({
      ...started,
      subtype: "thread_broadcast",
      metadata: { event_type: "slack_system.huddle.ended" },
    }),
  ).toBeUndefined();
  expect(
    normalizeRealtimeEvent({
      ...started,
      subtype: "thread_broadcast",
      room: { ...started.room, call_family: "call" },
    }),
  ).toBeUndefined();
  expect(
    normalizeRealtimeEvent({ ...started, room: undefined }),
  ).toBeUndefined();
  expect(
    normalizeRealtimeEvent({
      ...started,
      room: { ...started.room, date_end: 2 },
    }),
  ).toBeUndefined();
  // An edit to the thread root is not a huddle starting.
  expect(
    normalizeRealtimeEvent({
      type: "message",
      subtype: "message_changed",
      channel: "C123",
      ts: "3.0",
      message: started,
    }),
  ).toBeUndefined();
});

test("only accepts active huddle thread roots", () => {
  const active = {
    ok: true,
    messages: [
      {
        ts: "1.0",
        subtype: "huddle_thread",
        room: {
          id: "R123",
          has_ended: false,
          date_end: 0,
          participants: ["U1", { user_id: "U2" }, 7],
        },
      },
    ],
  };
  expect(activeHuddleRoom(active, "1.0")).toEqual({
    callId: "R123",
    participantIds: ["U1", "U2"],
  });
  expect(activeHuddleRoom(active, "2.0")).toBeUndefined();
  expect(
    activeHuddleRoom(
      { ok: true, messages: [{ ts: "1.0", room: { id: "R123" } }] },
      "1.0",
    ),
  ).toBeUndefined();
  expect(
    activeHuddleRoom(
      {
        ok: true,
        messages: [
          {
            ts: "1.0",
            subtype: "huddle_thread",
            room: { id: "R123", has_ended: true },
          },
        ],
      },
      "1.0",
    ),
  ).toBeUndefined();
});

test("only counts listed huddle participants as members", () => {
  const room = { callId: "R123", participantIds: ["U1", "U2"] };
  expect(huddleHasParticipant(room, "U1")).toBe(true);
  expect(huddleHasParticipant(room, "U3")).toBe(false);
  // Slack did not list anyone, so membership is unknown rather than empty.
  expect(
    huddleHasParticipant({ callId: "R123", participantIds: [] }, "U3"),
  ).toBe(true);
});

test("extracts an active huddle room from screenhero.rooms.info", () => {
  const active = {
    ok: true,
    room: {
      id: "R123",
      has_ended: false,
      date_end: 0,
      channels: ["C123"],
      thread_root_ts: "1.0",
      canvas_thread_ts: "1.5",
      participants: ["U1", { user_id: "U2" }],
    },
  };
  expect(activeRoomFromInfo(active, "C123", "1.0")).toEqual({
    callId: "R123",
    participantIds: ["U1", "U2"],
  });
  // Accepts either thread_root_ts or canvas_thread_ts when both are present.
  expect(activeRoomFromInfo(active, "C123", "1.5")).toEqual({
    callId: "R123",
    participantIds: ["U1", "U2"],
  });
  // Falls back to canvas_thread_ts when thread_root_ts is absent.
  expect(
    activeRoomFromInfo(
      {
        ok: true,
        room: {
          id: "R123",
          channels: ["C123"],
          canvas_thread_ts: "1.0",
          participants: ["U1"],
        },
      },
      "C123",
      "1.0",
    ),
  ).toEqual({ callId: "R123", participantIds: ["U1"] });
  // Without threadTs (authoritative callId check), still validates channel.
  expect(activeRoomFromInfo(active, "C123")).toEqual({
    callId: "R123",
    participantIds: ["U1", "U2"],
  });
  expect(activeRoomFromInfo(active, "C999")).toBeUndefined();
  expect(activeRoomFromInfo(active, "C999", "1.0")).toBeUndefined();
  expect(activeRoomFromInfo(active, "C123", "2.0")).toBeUndefined();
  expect(
    activeRoomFromInfo(
      { ok: true, room: { ...active.room, has_ended: true } },
      "C123",
      "1.0",
    ),
  ).toBeUndefined();
  expect(
    activeRoomFromInfo(
      { ok: true, room: { ...active.room, date_end: 5 } },
      "C123",
      "1.0",
    ),
  ).toBeUndefined();
  expect(
    activeRoomFromInfo(
      { ok: false, error: "rooms_unauthorized_room" },
      "C123",
      "1.0",
    ),
  ).toBeUndefined();
});

test("extracts an active huddle call ID from users.info", () => {
  expect(
    userHuddleCallId({
      ok: true,
      user: {
        profile: {
          huddle_state: "in_a_huddle",
          huddle_state_call_id: "R123",
        },
      },
    }),
  ).toBe("R123");
  expect(
    userHuddleCallId({
      ok: true,
      user: {
        profile: {
          huddle_state: "default_unset",
          huddle_state_call_id: "R123",
        },
      },
    }),
  ).toBeUndefined();
  expect(
    userHuddleCallId({ ok: false, error: "user_not_found" }),
  ).toBeUndefined();
});

function createTestAdapter() {
  return new SlackHuddleAdapter({
    workspaceUrl: "https://slack.test",
    xoxc: "token",
    xoxd: "cookie",
    mediaRegion: "us-east-1",
  });
}

function formParam(init: RequestInit | undefined, key: string) {
  const body = init?.body;
  return body instanceof FormData || body instanceof URLSearchParams
    ? String(body.get(key) ?? "")
    : "";
}

test("resolves a top-level huddle thread in one replies call on a cold cache", async () => {
  const originalFetch = globalThis.fetch;
  const calls: string[] = [];
  const adapter = createTestAdapter();
  globalThis.fetch = (async (input, init) => {
    const path = new URL(String(input)).pathname;
    calls.push(path);
    if (path === "/api/conversations.replies") {
      return Response.json({
        ok: true,
        messages: [
          {
            ts: formParam(init, "ts"),
            subtype: "huddle_thread",
            room: {
              id: "R_ROOT",
              has_ended: false,
              date_end: 0,
              participants: ["U1"],
            },
          },
        ],
      });
    }
    throw new Error(`unexpected ${path}`);
  }) as typeof fetch;

  try {
    await expect(
      adapter.activeHuddleRoom("C1", "100.0", { userId: "U_OUTSIDE" }),
    ).resolves.toEqual({ callId: "R_ROOT", participantIds: ["U1"] });
    expect(calls).toEqual(["/api/conversations.replies"]);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("resolves an in-thread huddle on a cold cache via user profile and warms the cache", async () => {
  const originalFetch = globalThis.fetch;
  const calls: string[] = [];
  const adapter = createTestAdapter();
  globalThis.fetch = (async (input, init) => {
    const path = new URL(String(input)).pathname;
    calls.push(path);
    if (path === "/api/conversations.replies") {
      return Response.json({
        ok: true,
        messages: [{ ts: formParam(init, "ts"), text: "normal root message" }],
      });
    }
    if (path === "/api/users.info") {
      return Response.json({
        ok: true,
        user: {
          profile:
            formParam(init, "user") === "U1"
              ? {
                  huddle_state: "in_a_huddle",
                  huddle_state_call_id: "R_THREAD",
                }
              : { huddle_state: "default_unset" },
        },
      });
    }
    if (path === "/api/screenhero.rooms.info") {
      return Response.json({
        ok: true,
        room: {
          id: "R_THREAD",
          has_ended: false,
          date_end: 0,
          channels: ["C1"],
          thread_root_ts: "100.0",
          participants: ["U1"],
        },
      });
    }
    throw new Error(`unexpected ${path}`);
  }) as typeof fetch;

  try {
    await expect(
      adapter.activeHuddleRoom("C1", "100.0", { userId: "U1" }),
    ).resolves.toEqual({ callId: "R_THREAD", participantIds: ["U1"] });
    expect(calls).toEqual([
      "/api/conversations.replies",
      "/api/users.info",
      "/api/screenhero.rooms.info",
    ]);

    // Subsequent lookup hits the warm cache in one call, even for an outsider.
    calls.length = 0;
    await expect(
      adapter.activeHuddleRoom("C1", "100.0", { userId: "U_OUTSIDE" }),
    ).resolves.toEqual({ callId: "R_THREAD", participantIds: ["U1"] });
    expect(calls).toEqual(["/api/screenhero.rooms.info"]);

    // A mention in a different thread of the same channel does not match.
    calls.length = 0;
    await expect(
      adapter.activeHuddleRoom("C1", "999.0", { userId: "U1" }),
    ).resolves.toBeUndefined();
    expect(calls).toEqual([
      "/api/conversations.replies",
      "/api/users.info",
      "/api/screenhero.rooms.info",
    ]);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("resolves authoritative callId directly and propagates transient errors", async () => {
  const originalFetch = globalThis.fetch;
  const calls: string[] = [];
  const adapter = createTestAdapter();
  globalThis.fetch = (async (input, init) => {
    const path = new URL(String(input)).pathname;
    calls.push(path);
    if (path === "/api/screenhero.rooms.info") {
      const room = formParam(init, "room");
      if (room === "R_500") return new Response("boom", { status: 500 });
      return Response.json({
        ok: true,
        room: {
          id: room,
          has_ended: false,
          date_end: 0,
          channels: ["C1"],
          thread_root_ts: "100.0",
          participants: ["U1"],
        },
      });
    }
    throw new Error(`unexpected ${path}`);
  }) as typeof fetch;

  try {
    // Succeeds in one call even when threadTs is empty (e.g. legacy companion
    // channel restore) or differs from thread_root_ts.
    await expect(
      adapter.activeHuddleRoom("C1", "", { callId: "R_THREAD" }),
    ).resolves.toEqual({ callId: "R_THREAD", participantIds: ["U1"] });
    expect(calls).toEqual(["/api/screenhero.rooms.info"]);

    await expect(
      adapter.activeHuddleRoom("C1", "100.0", { callId: "R_500" }),
    ).rejects.toThrow("screenhero.rooms.info HTTP 500");
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("treats rooms_unauthorized_room from a user's private huddle as not matching", async () => {
  const originalFetch = globalThis.fetch;
  const calls: string[] = [];
  const adapter = createTestAdapter();
  globalThis.fetch = (async (input, init) => {
    const path = new URL(String(input)).pathname;
    calls.push(path);
    if (path === "/api/conversations.replies") {
      return Response.json({
        ok: true,
        messages: [{ ts: formParam(init, "ts"), text: "normal root message" }],
      });
    }
    if (path === "/api/users.info") {
      return Response.json({
        ok: true,
        user: {
          profile: {
            huddle_state: "in_a_huddle",
            huddle_state_call_id: "R_PRIVATE",
          },
        },
      });
    }
    if (path === "/api/screenhero.rooms.info") {
      return Response.json({ ok: false, error: "rooms_unauthorized_room" });
    }
    throw new Error(`unexpected ${path}`);
  }) as typeof fetch;

  try {
    await expect(
      adapter.activeHuddleRoom("C1", "999.0", { userId: "U_PRIVATE" }),
    ).resolves.toBeUndefined();
    expect(calls).toEqual([
      "/api/conversations.replies",
      "/api/users.info",
      "/api/screenhero.rooms.info",
    ]);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("falls back to conversations.replies when a cached room lookup fails transiently", async () => {
  const originalFetch = globalThis.fetch;
  const calls: string[] = [];
  let failRoomInfo = false;
  const adapter = createTestAdapter();
  globalThis.fetch = (async (input, init) => {
    const path = new URL(String(input)).pathname;
    calls.push(path);
    if (path === "/api/conversations.replies") {
      return Response.json({
        ok: true,
        messages: [
          {
            ts: formParam(init, "ts"),
            subtype: "huddle_thread",
            room: {
              id: "R_ROOT",
              has_ended: false,
              date_end: 0,
              participants: ["U1"],
            },
          },
        ],
      });
    }
    if (path === "/api/screenhero.rooms.info") {
      if (failRoomInfo) return new Response("rate limited", { status: 429 });
      return Response.json({
        ok: true,
        room: {
          id: "R_ROOT",
          has_ended: false,
          date_end: 0,
          channels: ["C1"],
          thread_root_ts: "100.0",
          participants: ["U1"],
        },
      });
    }
    throw new Error(`unexpected ${path}`);
  }) as typeof fetch;

  try {
    // First call warms the cache via the root message.
    await expect(adapter.activeHuddleRoom("C1", "100.0")).resolves.toEqual({
      callId: "R_ROOT",
      participantIds: ["U1"],
    });
    // Now screenhero.rooms.info fails transiently: the cached hint falls back
    // cleanly to conversations.replies instead of aborting the lookup.
    failRoomInfo = true;
    calls.length = 0;
    await expect(adapter.activeHuddleRoom("C1", "100.0")).resolves.toEqual({
      callId: "R_ROOT",
      participantIds: ["U1"],
    });
    expect(calls).toEqual([
      "/api/screenhero.rooms.info",
      "/api/conversations.replies",
    ]);
  } finally {
    globalThis.fetch = originalFetch;
  }
});

test("populates and evicts the active huddle cache from realtime websocket events", async () => {
  const originalFetch = globalThis.fetch;
  const calls: string[] = [];
  const rooms: Record<string, Record<string, unknown>> = {
    R_THREAD: {
      id: "R_THREAD",
      has_ended: false,
      date_end: 0,
      channels: ["C1"],
      thread_root_ts: "100.0",
      participants: ["U1"],
    },
    R_MULTI: {
      id: "R_MULTI",
      has_ended: false,
      date_end: 0,
      channels: ["C2", "C3"],
      thread_root_ts: "200.0",
      participants: ["U2"],
    },
  };
  globalThis.fetch = (async (input, init) => {
    const path = new URL(String(input)).pathname;
    if (path === "/api/auth.test")
      return Response.json({ ok: true, team_id: "T123", user_id: "UBOT" });
    calls.push(path);
    if (path === "/api/screenhero.rooms.info") {
      const room = rooms[formParam(init, "room")];
      return room
        ? Response.json({ ok: true, room })
        : Response.json({ ok: false, error: "rooms_unauthorized_room" });
    }
    if (path === "/api/conversations.replies") {
      return Response.json({
        ok: true,
        messages: [{ ts: formParam(init, "ts"), text: "normal root message" }],
      });
    }
    throw new Error(`unexpected ${path}`);
  }) as typeof fetch;

  let socketRef: { send(data: string): void } | undefined;
  const server = Bun.serve({
    port: 0,
    fetch(request, server) {
      return server.upgrade(request) ? undefined : new Response("no");
    },
    websocket: {
      open(socket) {
        socketRef = socket;
        socket.send(JSON.stringify({ type: "hello" }));
      },
      message() {},
    },
  });

  const adapter = createTestAdapter();
  Reflect.set(
    adapter,
    "gatewayUrl",
    () => new URL(`ws://localhost:${server.port}/gateway`),
  );

  const received: unknown[] = [];
  let waitEvent: (() => void) | undefined;
  const nextEvent = () =>
    new Promise<void>((resolve) => {
      waitEvent = resolve;
    });

  try {
    await adapter.start((event) => {
      received.push(event);
      waitEvent?.();
      waitEvent = undefined;
    });

    // 1. thread_broadcast huddle start populates cache for C1:100.0.
    let arrived = nextEvent();
    socketRef!.send(
      JSON.stringify({
        type: "message",
        subtype: "thread_broadcast",
        channel: "C1",
        ts: "150.0",
        thread_ts: "100.0",
        user: "U1",
        metadata: { event_type: "slack_system.huddle.started" },
        room: {
          id: "R_THREAD",
          call_family: "huddle",
          created_by: "U1",
          has_ended: false,
          date_end: 0,
          thread_root_ts: "100.0",
          participants: ["U1"],
        },
      }),
    );
    await arrived;
    calls.length = 0;
    await expect(adapter.activeHuddleRoom("C1", "100.0")).resolves.toEqual({
      callId: "R_THREAD",
      participantIds: ["U1"],
    });
    expect(calls).toEqual(["/api/screenhero.rooms.info"]);

    // 2. sh_room_join carrying multiple channels populates cache for each.
    arrived = nextEvent();
    socketRef!.send(
      JSON.stringify({
        type: "sh_room_join",
        user: "U2",
        room: {
          id: "R_MULTI",
          channels: ["C2", "C3"],
          thread_root_ts: "200.0",
          has_ended: false,
          date_end: 0,
        },
      }),
    );
    await arrived;
    calls.length = 0;
    await expect(adapter.activeHuddleRoom("C2", "200.0")).resolves.toEqual({
      callId: "R_MULTI",
      participantIds: ["U2"],
    });
    await expect(adapter.activeHuddleRoom("C3", "200.0")).resolves.toEqual({
      callId: "R_MULTI",
      participantIds: ["U2"],
    });
    expect(calls).toEqual([
      "/api/screenhero.rooms.info",
      "/api/screenhero.rooms.info",
    ]);

    // 3. sh_room_update ending R_MULTI evicts both channels from the cache.
    arrived = nextEvent();
    socketRef!.send(
      JSON.stringify({
        type: "sh_room_update",
        huddle: { id: "R_MULTI", has_ended: true },
      }),
    );
    await arrived;
    calls.length = 0;
    await expect(
      adapter.activeHuddleRoom("C2", "200.0"),
    ).resolves.toBeUndefined();
    await expect(
      adapter.activeHuddleRoom("C3", "200.0"),
    ).resolves.toBeUndefined();
    expect(calls).toEqual([
      "/api/conversations.replies",
      "/api/conversations.replies",
    ]);
  } finally {
    adapter.stop();
    server.stop(true);
    globalThis.fetch = originalFetch;
  }
});

test("ignores partial lifecycle events", () => {
  expect(
    normalizeRealtimeEvent({
      type: "sh_room_leave",
      user: "U123",
      room: { name: "room" },
    }),
  ).toBeUndefined();
});

test("normalizes membership lifecycle events", () => {
  expect(
    normalizeRealtimeEvent({
      type: "sh_room_join",
      room: { call_id: "R123" },
      user: "U123",
    }),
  ).toEqual({ type: "MemberJoined", callId: "R123", userId: "U123" });
  expect(
    normalizeRealtimeEvent({
      type: "sh_room_leave",
      room: { id: "R123" },
      user: "U123",
    }),
  ).toEqual({ type: "MemberLeft", callId: "R123", userId: "U123" });
});

test("normalizes channel membership events", () => {
  expect(
    normalizeRealtimeEvent({ type: "channel_left", channel: "C123" }),
  ).toEqual({ type: "ChannelLeft", channelId: "C123" });
  expect(
    normalizeRealtimeEvent({
      type: "member_joined_channel",
      channel: "C123",
      user: "U123",
    }),
  ).toEqual({
    type: "ChannelMemberJoined",
    channelId: "C123",
    userId: "U123",
  });
});

test("reads channel managers from role assignments", () => {
  expect(
    channelManagerIds({
      ok: true,
      role_assignments: [
        { role_id: "Rl0A", users: ["U1", "U2", 3] },
        { role_id: "Rl01", users: ["U3"] },
        null,
      ],
    }),
  ).toEqual(["U1", "U2"]);
  expect(channelManagerIds({ ok: true })).toEqual([]);
});

test("spends a cached reconnect URL on one retry, then falls back to the gateway", async () => {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = (async (input) => {
    const path = new URL(String(input)).pathname;
    if (path === "/api/auth.test")
      return Response.json({ ok: true, team_id: "T123", user_id: "U1" });
    throw new Error(`unexpected request ${path}`);
  }) as typeof fetch;

  const paths: string[] = [];
  let gatewayConnections = 0;
  const server = Bun.serve<{ path: string }>({
    port: 0,
    fetch(request, server) {
      const { pathname } = new URL(request.url);
      return server.upgrade(request, { data: { path: pathname } })
        ? undefined
        : new Response("no");
    },
    websocket: {
      open(socket) {
        paths.push(socket.data.path);
        if (socket.data.path === "/reconnect") {
          // An expired reconnect URL closes without ever saying hello.
          socket.close(1011, "reconnect url expired");
          return;
        }
        gatewayConnections++;
        socket.send(JSON.stringify({ type: "hello" }));
        if (gatewayConnections === 1) {
          socket.send(
            JSON.stringify({
              type: "reconnect_url",
              url: `ws://localhost:${server.port}/reconnect`,
            }),
          );
          setTimeout(() => socket.close(1001, "going away"), 50);
        }
      },
      message() {},
    },
  });

  const adapter = new SlackHuddleAdapter({
    workspaceUrl: "https://slack.test",
    xoxc: "token",
    xoxd: "cookie",
    mediaRegion: "us-east-1",
  });
  // The real Slack gateway is unreachable from a test; serve it locally.
  Reflect.set(
    adapter,
    "gatewayUrl",
    () => new URL(`ws://localhost:${server.port}/gateway`),
  );

  try {
    const reconnected = new Promise<void>((resolve) => {
      let connections = 0;
      adapter.onConnected = () => {
        connections++;
        if (connections === 2) resolve();
      };
    });
    await adapter.start(() => {});
    await reconnected;
    expect(paths).toEqual(["/gateway", "/reconnect", "/gateway"]);
  } finally {
    adapter.stop();
    server.stop(true);
    globalThis.fetch = originalFetch;
  }
}, 20_000);

// An adapter whose gateway is a local server handling each connection in turn.
function localGateway(
  open: (
    socket: Bun.ServerWebSocket<undefined>,
    connection: number,
  ) => ((message: string) => void) | void,
) {
  const originalFetch = globalThis.fetch;
  globalThis.fetch = (async (input) => {
    const path = new URL(String(input)).pathname;
    if (path === "/api/auth.test")
      return Response.json({ ok: true, team_id: "T123", user_id: "U1" });
    throw new Error(`unexpected request ${path}`);
  }) as typeof fetch;
  const handlers = new Map<unknown, ((message: string) => void) | void>();
  const gateway = { connections: 0 };
  const server = Bun.serve({
    port: 0,
    fetch(request, server) {
      return server.upgrade(request) ? undefined : new Response("no");
    },
    websocket: {
      open(socket) {
        handlers.set(socket, open(socket, ++gateway.connections));
      },
      message(socket, message) {
        handlers.get(socket)?.(String(message));
      },
    },
  });
  const adapter = new SlackHuddleAdapter({
    workspaceUrl: "https://slack.test",
    xoxc: "token",
    xoxd: "cookie",
    mediaRegion: "us-east-1",
  });
  Reflect.set(
    adapter,
    "gatewayUrl",
    () => new URL(`ws://localhost:${server.port}/gateway`),
  );
  return {
    adapter,
    gateway,
    close() {
      adapter.stop();
      server.stop(true);
      globalThis.fetch = originalFetch;
    },
  };
}

function connectedTimes(adapter: SlackHuddleAdapter, times: number) {
  return new Promise<void>((resolve) => {
    let connections = 0;
    adapter.onConnected = () => {
      if (++connections === times) resolve();
    };
  });
}

test("ignores frames that are not JSON objects, and reconnects a socket that goes silent", async () => {
  const events: unknown[] = [];
  const left = { type: "member_left_channel", channel: "C1", user: "U2" };
  const { adapter, gateway, close } = localGateway((socket, connection) => {
    for (const frame of ["not json", "null", "[1]", "7"]) socket.send(frame);
    socket.send(JSON.stringify({ type: "hello" }));
    if (connection === 1) socket.send(JSON.stringify(left));
    let pings = 0;
    return (message) => {
      // The first link goes half-open after one answer: it stays up but
      // nothing more comes back.
      if (connection === 1 && ++pings > 1) return;
      socket.send(
        JSON.stringify({ type: "pong", reply_to: JSON.parse(message).id }),
      );
    };
  });
  Reflect.set(adapter, "pingIntervalMs", 20);
  try {
    const reconnected = connectedTimes(adapter, 2);
    await adapter.start((event) => events.push(event));
    await reconnected;
    // A link that answers its pings is left alone.
    await Bun.sleep(300);
    expect(gateway.connections).toBe(2);
    expect(events).toEqual([normalizeRealtimeEvent(left)]);
  } finally {
    close();
  }
}, 20_000);

test("starts through a first socket that closes before hello, connecting again once", async () => {
  const { adapter, gateway, close } = localGateway((socket, connection) => {
    if (connection === 1) socket.close(1000, "bye");
    else socket.send(JSON.stringify({ type: "hello" }));
  });
  try {
    const reconnected = connectedTimes(adapter, 1);
    await adapter.start(() => {}, { initialDelayMs: 10 });
    await reconnected;
    // The failed socket's close schedules no second reconnect beside it.
    await Bun.sleep(1_500);
    expect(gateway.connections).toBe(2);
  } finally {
    close();
  }
}, 20_000);

test("fails at once when the workspace URL answers with a page that is not Slack", async () => {
  const originalFetch = globalThis.fetch;
  let requests = 0;
  globalThis.fetch = (async () => {
    requests++;
    return new Response("<html>Not found</html>", { status: 404 });
  }) as unknown as typeof fetch;
  try {
    await expect(
      verifySlackIdentity(identity, { sleep: async () => {} }),
    ).rejects.toThrow("auth.test answered HTTP 404 without JSON");
    expect(requests).toBe(2);
  } finally {
    globalThis.fetch = originalFetch;
  }
});
