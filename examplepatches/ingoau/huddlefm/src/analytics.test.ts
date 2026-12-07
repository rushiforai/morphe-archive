import { expect, test } from "bun:test";
import { mkdtempSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { Analytics } from "./analytics.ts";
import { AuditLog } from "./audit-log.ts";
import { timeoutSignal } from "./timeouts.ts";

function fakeClient() {
  const events: unknown[] = [];
  const exceptions: {
    error: unknown;
    distinctId?: string;
    properties?: Record<string | number, unknown>;
  }[] = [];
  const people: unknown[] = [];
  const client: NonNullable<ConstructorParameters<typeof Analytics>[0]> = {
    capture(event) {
      events.push(event);
    },
    captureException(error, options) {
      exceptions.push({
        error,
        distinctId: options?.distinctId,
        properties: options?.properties,
      });
    },
    setPersonProperties(message) {
      people.push(message);
    },
    async shutdown() {},
    withContext(_context, fn) {
      return fn();
    },
  };
  return {
    events,
    exceptions,
    people,
    client,
  };
}

test("maps audit actors and sessions without names or secrets", () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  analytics.audit("track.started", undefined, {
    sessionId: "session",
    requesterId: "U123",
    origin: "manual",
    title: "Track",
    actorName: "Sam",
    token: "secret",
  });

  expect(fake.events).toEqual([
    {
      distinctId: "U123",
      event: "track.started",
      properties: {
        origin: "manual",
        title: "Track",
        token: "[redacted]",
        $session_id: "session",
      },
    },
  ]);
});

test("attributes autoplay to the installation", () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  analytics.audit("track.autoplay_added", undefined, {
    requesterId: "BOT",
    origin: "autoplay",
  });

  expect(fake.events).toEqual([
    {
      distinctId: "installation",
      event: "track.autoplay_added",
      properties: { origin: "autoplay" },
    },
  ]);
});

test("sets current person state without user names", () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  analytics.setPersonProperties("U123", {
    lastfm_connected: true,
    lastfm_username: "sam",
    listenbrainz_connected: false,
  });

  expect(fake.people).toEqual([
    {
      distinctId: "U123",
      properties: {
        lastfm_connected: true,
        listenbrainz_connected: false,
      },
    },
  ]);
});

test("sanitizes and deduplicates exceptions", () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  const error = new Error("request failed token=secret");
  analytics.exception(error, {
    distinctId: "U123",
    sessionId: "session",
    properties: { component: "test" },
  });
  analytics.exception(error);

  expect(fake.exceptions).toHaveLength(1);
  expect(fake.exceptions[0]).toMatchObject({
    distinctId: "U123",
    properties: { component: "test", $session_id: "session" },
    error: { message: "request failed token=[redacted]" },
  });
});

test("copies a value that appears twice, and marks only real cycles", () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  const permissions = ["add", "remove-own"];
  const loop: Record<string, unknown> = { name: "loop" };
  loop.self = loop;
  analytics.capture("settings.changed", {
    properties: { permissions, previous: permissions, loop },
  });

  expect(fake.events[0]).toMatchObject({
    properties: {
      permissions: ["add", "remove-own"],
      previous: ["add", "remove-own"],
      loop: { self: "[circular]" },
    },
  });
});

test("attributes a song whose adder took their name off it to the installation", () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  analytics.audit("track.started", undefined, {
    requesterId: "",
    origin: "manual",
  });
  expect(fake.events).toEqual([
    {
      distinctId: "installation",
      event: "track.started",
      properties: { origin: "manual" },
    },
  ]);
});

test("says which operation timed out, and after how long", async () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  const signal = timeoutSignal("lyrics.lrclib.net", 1);
  const error = await new Promise<unknown>((resolve) =>
    signal.addEventListener("abort", () => resolve(signal.reason)),
  );
  analytics.exception(new Error("Lyrics failed", { cause: error }), {
    properties: { event: "lyrics_failed" },
  });
  analytics.exception(error);
  // A timeout from a deadline nobody named is known by its log event.
  analytics.exception(
    new DOMException("The operation timed out.", "TimeoutError"),
    {
      properties: { event: "agent_failed" },
    },
  );

  expect(fake.exceptions.map((exception) => exception.properties)).toEqual([
    {
      event: "lyrics_failed",
      operation: "lyrics.lrclib.net",
      timeoutMs: 1,
    },
    { operation: "lyrics.lrclib.net", timeoutMs: 1 },
    { event: "agent_failed", operation: "agent_failed" },
  ]);
});

test("a timeout keeps the operation its caller named", async () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  const signal = timeoutSignal("lyrics.lrclib.net", 1);
  const error = await new Promise<unknown>((resolve) =>
    signal.addEventListener("abort", () => resolve(signal.reason)),
  );
  analytics.exception(error, {
    properties: { event: "lyrics_failed", operation: "lyrics" },
  });
  analytics.exception(
    new DOMException("The operation timed out.", "TimeoutError"),
    { properties: { event: "agent_failed", operation: "agent.reply" } },
  );
  expect(fake.exceptions.map((exception) => exception.properties)).toEqual([
    { event: "lyrics_failed", operation: "lyrics", timeoutMs: 1 },
    { event: "agent_failed", operation: "agent.reply" },
  ]);
});

test("keeps the session's end diagnostics", () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  analytics.audit("session.ended", undefined, {
    sessionId: "session",
    reason: "media connection ended",
    mediaEvent: "ended",
    mediaCode: 5,
    mediaCodeName: "meetingEnded",
    mediaMessage: "Chime audio status 410",
    participants: 2,
    sessionSeconds: 28_140,
  });
  expect(fake.events[0]).toMatchObject({
    event: "session.ended",
    properties: {
      mediaCode: 5,
      mediaCodeName: "meetingEnded",
      mediaMessage: "Chime audio status 410",
      participants: 2,
      sessionSeconds: 28_140,
    },
  });
});

test("forwards member.joined and member.left from AuditLog to PostHog", async () => {
  const fake = fakeClient();
  const analytics = new Analytics(fake.client, "installation");
  const directory = mkdtempSync(join(tmpdir(), "huddlefm-analytics-audit-"));
  const audit = new AuditLog(
    join(directory, "audit.jsonl"),
    async (id) => id,
    (event, actorId, details) => analytics.audit(event, actorId, details),
  );
  const joinedAt = "2026-12-05T01:00:00.000Z";
  const leftAt = "2026-12-05T01:15:00.000Z";
  audit.record("member.joined", "UALICE", {
    sessionId: "sess-1",
    source: "audio",
    time: joinedAt,
  });
  audit.record("member.left", "UALICE", {
    sessionId: "sess-1",
    source: "audio",
    dropped: true,
    time: leftAt,
  });
  await audit.flush();
  expect(fake.events).toEqual([
    {
      distinctId: "UALICE",
      event: "member.joined",
      timestamp: new Date(joinedAt),
      properties: {
        source: "audio",
        $session_id: "sess-1",
      },
    },
    {
      distinctId: "UALICE",
      event: "member.left",
      timestamp: new Date(leftAt),
      properties: {
        source: "audio",
        dropped: true,
        $session_id: "sess-1",
      },
    },
  ]);
  rmSync(directory, { recursive: true });
});
