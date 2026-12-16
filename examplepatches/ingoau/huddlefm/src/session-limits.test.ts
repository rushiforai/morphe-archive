import { expect, test } from "bun:test";
import { mkdtempSync, readFileSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { Analytics } from "./analytics.ts";
import { AuditLog } from "./audit-log.ts";
import {
  CHANNEL_BLOCKED_REASON,
  RecentHuddleLeaves,
  USER_IN_ANOTHER_HUDDLE_REASON,
  allowChannelAction,
  allowHuddleAction,
  channelBlockedNotice,
  huddleBlockedNotice,
  findUserHuddleConflict,
  HUDDLE_BLOCKED_REASON,
  joinRefusedMessage,
  recordJoinRefused,
  reserveUserHuddleJoin,
  sameHuddle,
  type ActiveSessionSnapshot,
  type InFlightJoin,
} from "./session-limits.ts";

function session(
  sessionId: string,
  channelId: string,
  callId: string,
  participants: string[],
  active = true,
): ActiveSessionSnapshot & { participants: Set<string>; active: boolean } {
  const members = new Set(participants);
  return {
    sessionId,
    channelId,
    callId,
    active,
    participants: members,
    hasParticipant: (userId) => members.has(userId),
  };
}

test("sameHuddle matches by channelId or callId", () => {
  expect(
    sameHuddle(
      { channelId: "C1", callId: "R1" },
      { channelId: "C1", callId: "R2" },
    ),
  ).toBe(true);
  expect(
    sameHuddle(
      { channelId: "C1", callId: "R1" },
      { channelId: "C2", callId: "R1" },
    ),
  ).toBe(true);
  expect(
    sameHuddle(
      { channelId: "C1", callId: "R1" },
      { channelId: "C2", callId: "R2" },
    ),
  ).toBe(false);
  expect(
    sameHuddle({ channelId: "C1", callId: "R1" }, { channelId: "C2" }),
  ).toBe(false);
  expect(sameHuddle({ channelId: "C1" }, { channelId: "C2" })).toBe(false);
});

test("findUserHuddleConflict detects active and in-flight sessions in other huddles", () => {
  const active = [
    session("S1", "C1", "R1", ["UBOT", "U1"]),
    session("S_ENDED", "C3", "R3", ["UBOT", "U2"], false),
  ];
  const inFlight: InFlightJoin[] = [
    { channelId: "C4", callId: "R4", userIds: new Set(["U3"]) },
  ];

  // User in another active huddle is refused.
  expect(
    findUserHuddleConflict({
      userId: "U1",
      botUserId: "UBOT",
      target: { channelId: "C2", callId: "R2" },
      activeSessions: active,
      inFlightJoins: inFlight,
    }),
  ).toEqual({
    state: "active",
    channelId: "C1",
    callId: "R1",
    sessionId: "S1",
  });

  // Same channel or same call is not a conflict with another huddle.
  expect(
    findUserHuddleConflict({
      userId: "U1",
      botUserId: "UBOT",
      target: { channelId: "C1", callId: "R1" },
      activeSessions: active,
      inFlightJoins: inFlight,
    }),
  ).toBeUndefined();
  expect(
    findUserHuddleConflict({
      userId: "U1",
      botUserId: "UBOT",
      target: { channelId: "C_OTHER", callId: "R1" },
      activeSessions: active,
      inFlightJoins: inFlight,
    }),
  ).toBeUndefined();

  // Ended/suspended sessions do not block.
  expect(
    findUserHuddleConflict({
      userId: "U2",
      botUserId: "UBOT",
      target: { channelId: "C2", callId: "R2" },
      activeSessions: active,
      inFlightJoins: inFlight,
    }),
  ).toBeUndefined();

  // In-flight join in another huddle blocks concurrent starts.
  expect(
    findUserHuddleConflict({
      userId: "U3",
      botUserId: "UBOT",
      target: { channelId: "C2", callId: "R2" },
      activeSessions: active,
      inFlightJoins: inFlight,
    }),
  ).toEqual({
    state: "joining",
    channelId: "C4",
    callId: "R4",
  });

  // Bot user ID and other users are never blocked.
  expect(
    findUserHuddleConflict({
      userId: "UBOT",
      botUserId: "UBOT",
      target: { channelId: "C2", callId: "R2" },
      activeSessions: active,
      inFlightJoins: inFlight,
    }),
  ).toBeUndefined();
  expect(
    findUserHuddleConflict({
      userId: "U99",
      botUserId: "UBOT",
      target: { channelId: "C2", callId: "R2" },
      activeSessions: active,
      inFlightJoins: inFlight,
    }),
  ).toBeUndefined();
});

test("reserveUserHuddleJoin reconciles stale active membership before refusing", async () => {
  const s1 = session("S1", "C1", "R1", ["UBOT", "U1"]);
  const reconciled: string[] = [];

  const result = await reserveUserHuddleJoin({
    userId: "U1",
    botUserId: "UBOT",
    target: { channelId: "C2", callId: "R2" },
    activeSessions: () => [s1],
    inFlightJoins: () => [],
    reconcileSession: async (id) => {
      reconciled.push(id);
      // Slack confirms U1 actually left S1.
      s1.participants.delete("U1");
    },
    reserve: () => "reserved",
  });

  expect(reconciled).toEqual(["S1"]);
  expect(result).toEqual({ ok: true, value: "reserved" });
});

test("reserveUserHuddleJoin refuses when reconcile confirms user is still in the huddle", async () => {
  const s1 = session("S1", "C1", "R1", ["UBOT", "U1"]);
  const reconciled: string[] = [];
  let reserved = false;

  const result = await reserveUserHuddleJoin({
    userId: "U1",
    botUserId: "UBOT",
    target: { channelId: "C2", callId: "R2" },
    activeSessions: () => [s1],
    inFlightJoins: () => [],
    reconcileSession: async (id) => {
      reconciled.push(id);
    },
    reserve: () => {
      reserved = true;
    },
  });

  expect(reconciled).toEqual(["S1"]);
  expect(reserved).toBe(false);
  expect(result).toEqual({
    ok: false,
    conflict: {
      state: "active",
      channelId: "C1",
      callId: "R1",
      sessionId: "S1",
    },
  });
});

test("reserveUserHuddleJoin checks subsequent active sessions if the first cleared", async () => {
  const s1 = session("S1", "C1", "R1", ["UBOT", "U1"]);
  const s2 = session("S2", "C3", "R3", ["UBOT", "U1"]);
  const reconciled: string[] = [];

  const result = await reserveUserHuddleJoin({
    userId: "U1",
    botUserId: "UBOT",
    target: { channelId: "C2", callId: "R2" },
    activeSessions: () => [s1, s2],
    inFlightJoins: () => [],
    reconcileSession: async (id) => {
      reconciled.push(id);
      if (id === "S1") s1.participants.delete("U1");
    },
    reserve: () => "reserved",
  });

  expect(reconciled).toEqual(["S1", "S2"]);
  expect(result).toEqual({
    ok: false,
    conflict: {
      state: "active",
      channelId: "C3",
      callId: "R3",
      sessionId: "S2",
    },
  });
});

test("reserveUserHuddleJoin serializes concurrent starts after a stale session clears", async () => {
  const s1 = session("S1", "C1", "R1", ["UBOT", "U1"]);
  const inFlight = new Set<InFlightJoin>();
  const gate = Promise.withResolvers<void>();

  const attempt = (channelId: string, callId: string) =>
    reserveUserHuddleJoin({
      userId: "U1",
      botUserId: "UBOT",
      target: { channelId, callId },
      activeSessions: () => [s1],
      inFlightJoins: () => inFlight,
      reconcileSession: async () => {
        await gate.promise;
        s1.participants.delete("U1");
      },
      reserve: () => {
        const entry: InFlightJoin = {
          channelId,
          callId,
          userIds: new Set(["U1"]),
        };
        inFlight.add(entry);
        return entry;
      },
    });

  const first = attempt("C2", "R2");
  const second = attempt("C3", "R3");
  gate.resolve();
  const [r1, r2] = await Promise.all([first, second]);

  expect(r1.ok).toBe(true);
  expect(r2).toEqual({
    ok: false,
    conflict: { state: "joining", channelId: "C2", callId: "R2" },
  });
});

test("reserveUserHuddleJoin retries once after a short delay when a recent leave or overtaken reconcile may be lagging", async () => {
  const s1 = session("S1", "C1", "R1", ["UBOT", "U1"]);
  const leaves = new RecentHuddleLeaves(10_000);
  leaves.record("R1", "U1", 1_000);
  let reconcileCalls = 0;
  const slept: number[] = [];

  const result = await reserveUserHuddleJoin({
    userId: "U1",
    botUserId: "UBOT",
    target: { channelId: "C2", callId: "R2" },
    activeSessions: () => [s1],
    inFlightJoins: () => [],
    reconcileSession: async () => {
      reconcileCalls++;
      // Slack's participant list lags on the first fetch and drops U1 on the second.
      if (reconcileCalls === 2) s1.participants.delete("U1");
    },
    shouldRetryReconcile: (conflict, res) =>
      Boolean(res?.overtaken) || leaves.has(conflict.callId, "U1", 2_000),
    retryDelayMs: 250,
    sleep: async (ms) => {
      slept.push(ms);
    },
    reserve: () => "reserved",
  });

  expect(reconcileCalls).toBe(2);
  expect(slept).toEqual([250]);
  expect(result).toEqual({ ok: true, value: "reserved" });
});

test("reserveUserHuddleJoin retries on an overtaken reconcile and still refuses if the user remains", async () => {
  const s1 = session("S1", "C1", "R1", ["UBOT", "U1"]);
  let reconcileCalls = 0;
  const slept: number[] = [];

  const result = await reserveUserHuddleJoin({
    userId: "U1",
    botUserId: "UBOT",
    target: { channelId: "C2", callId: "R2" },
    activeSessions: () => [s1],
    inFlightJoins: () => [],
    reconcileSession: async () => {
      reconcileCalls++;
      return { overtaken: reconcileCalls === 1 };
    },
    shouldRetryReconcile: (_conflict, res) => Boolean(res?.overtaken),
    retryDelayMs: 100,
    sleep: async (ms) => {
      slept.push(ms);
    },
    reserve: () => "reserved",
  });

  expect(reconcileCalls).toBe(2);
  expect(slept).toEqual([100]);
  expect(result).toEqual({
    ok: false,
    conflict: {
      state: "active",
      channelId: "C1",
      callId: "R1",
      sessionId: "S1",
    },
  });
});

test("reserveUserHuddleJoin skips retry sleep when the first reconcile already cleared the user", async () => {
  const s1 = session("S1", "C1", "R1", ["UBOT", "U1"]);
  let reconcileCalls = 0;
  const slept: number[] = [];

  const result = await reserveUserHuddleJoin({
    userId: "U1",
    botUserId: "UBOT",
    target: { channelId: "C2", callId: "R2" },
    activeSessions: () => [s1],
    inFlightJoins: () => [],
    reconcileSession: async () => {
      reconcileCalls++;
      s1.participants.delete("U1");
    },
    shouldRetryReconcile: () => true,
    sleep: async (ms) => {
      slept.push(ms);
    },
    reserve: () => "reserved",
  });

  expect(reconcileCalls).toBe(1);
  expect(slept).toEqual([]);
  expect(result).toEqual({ ok: true, value: "reserved" });
});

test("RecentHuddleLeaves expires old entries and clears on rejoin or call end", () => {
  const leaves = new RecentHuddleLeaves(5_000);
  leaves.record("R1", "U1", 1_000);
  leaves.record("R1", "U2", 1_000);
  leaves.record("R2", "U1", 1_000);

  expect(leaves.has("R1", "U1", 5_999)).toBe(true);
  expect(leaves.has("R1", "U1", 6_000)).toBe(false);

  leaves.clearUser("R1", "U2");
  expect(leaves.has("R1", "U2", 2_000)).toBe(false);

  leaves.clearCall("R2");
  expect(leaves.has("R2", "U1", 2_000)).toBe(false);
  expect(leaves.has(undefined, "U1", 2_000)).toBe(false);
});

test("joinRefusedMessage tailors copy for auto-join and manual restore", () => {
  expect(joinRefusedMessage("auto_join")).toContain("auto-join");
  expect(joinRefusedMessage("manual_restore")).toContain("restoring");
  expect(joinRefusedMessage("invite")).toContain("starting another session");
  expect(joinRefusedMessage("mention")).toBe(joinRefusedMessage("invite"));
  expect(joinRefusedMessage("local_api")).toBe(joinRefusedMessage("invite"));
});

test("joinRefusedMessage explains a huddle HuddleFM was kept out of", () => {
  for (const source of ["invite", "mention", "manual_restore"] as const)
    expect(joinRefusedMessage(source, HUDDLE_BLOCKED_REASON)).toContain(
      "kept out of the rest of this huddle",
    );
});

test("recordJoinRefused writes to the audit log, PostHog analytics, and logger", async () => {
  const directory = mkdtempSync(join(tmpdir(), "huddlefm-limits-"));
  const auditPath = join(directory, "audit.jsonl");
  const posthogEvents: unknown[] = [];
  const analytics = new Analytics(
    {
      capture(event) {
        posthogEvents.push(event);
      },
      captureException() {},
      setPersonProperties() {},
      async shutdown() {},
      withContext(_context, fn) {
        return fn();
      },
    },
    "installation",
  );
  const audit = new AuditLog(
    auditPath,
    async (id) => (id === "U1" ? "Alex Rivera" : id),
    (event, actorId, details) => analytics.audit(event, actorId, details),
  );
  const logged: { fields: Record<string, unknown>; message: string }[] = [];

  recordJoinRefused({
    audit,
    log: {
      info(fields, message) {
        logged.push({ fields, message });
      },
    },
    userId: "U1",
    source: "invite",
    target: { channelId: "C2", callId: "R2" },
    conflict: {
      state: "active",
      channelId: "C1",
      callId: "R1",
      sessionId: "S1",
    },
  });
  recordJoinRefused({
    audit,
    log: {
      info(fields, message) {
        logged.push({ fields, message });
      },
    },
    userId: "U1",
    source: "manual_restore",
    target: { channelId: "C3", callId: "R3" },
    conflict: {
      state: "joining",
      channelId: "C1",
    },
    restoredSessionId: "S_OLD",
  });
  await audit.flush();

  const auditRecords = readFileSync(auditPath, "utf8")
    .trim()
    .split("\n")
    .map((line) => JSON.parse(line));

  expect(auditRecords).toEqual([
    expect.objectContaining({
      event: "huddle.join_refused",
      actor: { id: "U1", name: "Alex Rivera" },
      reason: USER_IN_ANOTHER_HUDDLE_REASON,
      source: "invite",
      channelId: "C2",
      callId: "R2",
      activeChannelId: "C1",
      activeCallId: "R1",
      activeSessionId: "S1",
      activeState: "active",
    }),
    expect.objectContaining({
      event: "huddle.join_refused",
      actor: { id: "U1", name: "Alex Rivera" },
      reason: USER_IN_ANOTHER_HUDDLE_REASON,
      source: "manual_restore",
      channelId: "C3",
      callId: "R3",
      restoredSessionId: "S_OLD",
      activeChannelId: "C1",
      activeState: "joining",
    }),
  ]);
  expect(posthogEvents).toEqual([
    {
      distinctId: "U1",
      event: "huddle.join_refused",
      properties: {
        reason: USER_IN_ANOTHER_HUDDLE_REASON,
        source: "invite",
        channelId: "C2",
        callId: "R2",
        activeChannelId: "C1",
        activeCallId: "R1",
        activeSessionId: "S1",
        activeState: "active",
      },
    },
    {
      distinctId: "U1",
      event: "huddle.join_refused",
      properties: {
        reason: USER_IN_ANOTHER_HUDDLE_REASON,
        source: "manual_restore",
        channelId: "C3",
        callId: "R3",
        restoredSessionId: "S_OLD",
        activeChannelId: "C1",
        activeState: "joining",
      },
    },
  ]);
  expect(logged).toHaveLength(2);
  expect(logged[0]?.fields).toMatchObject({
    event: "huddle_join_refused",
    userId: "U1",
    reason: USER_IN_ANOTHER_HUDDLE_REASON,
    source: "invite",
    channelId: "C2",
    activeChannelId: "C1",
    activeSessionId: "S1",
  });

  rmSync(directory, { recursive: true });
});

test("a refusal in a blocked huddle offers to remove the block only to whoever may", () => {
  expect(huddleBlockedNotice("invite", "R1", false)).toEqual({
    text: `${joinRefusedMessage("invite", HUDDLE_BLOCKED_REASON)} Channel managers and workspace admins can remove the block.`,
  });
  const allowed = JSON.stringify(
    huddleBlockedNotice("mention", "R1", true).blocks,
  );
  expect(allowed).toContain(`"action_id":"${allowHuddleAction}"`);
  expect(allowed).toContain('"value":"R1"');
  expect(allowed).toContain("Remove block");
});

test("a refusal in a blocked channel offers to allow it only to whoever may", () => {
  expect(joinRefusedMessage("mention", CHANNEL_BLOCKED_REASON, "C1")).toBe(
    "HuddleFM is turned off in <#C1>, so I can’t start a session there.",
  );
  expect(channelBlockedNotice("invite", "C1", false)).toEqual({
    text: joinRefusedMessage("invite", CHANNEL_BLOCKED_REASON, "C1"),
  });
  const allowed = channelBlockedNotice("invite", "C1", true);
  expect(JSON.stringify(allowed.blocks)).toContain(
    `"action_id":"${allowChannelAction}"`,
  );
  expect(JSON.stringify(allowed.blocks)).toContain('"value":"C1"');
});
