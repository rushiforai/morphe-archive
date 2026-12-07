import { expect, test } from "bun:test";
import { mkdtempSync, readFileSync, rmSync } from "node:fs";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { AuditLog } from "./audit-log.ts";

test("appends JSONL records with resolved actors", async () => {
  const directory = mkdtempSync(join(tmpdir(), "huddlefm-audit-"));
  const path = join(directory, "audit.jsonl");
  const captured: unknown[] = [];
  const audit = new AuditLog(
    path,
    async (id) => (id === "U123" ? "Sam Smith" : id),
    (...args) => captured.push(args),
  );
  audit.record("track.skipped", "U123", {
    sessionId: "session",
    trackId: "track",
  });
  audit.record("session.ended", undefined, { sessionId: "session" });
  await audit.flush();
  expect(
    readFileSync(path, "utf8")
      .trim()
      .split("\n")
      .map((line) => JSON.parse(line)),
  ).toEqual([
    expect.objectContaining({
      event: "track.skipped",
      actor: { id: "U123", name: "Sam Smith" },
      sessionId: "session",
      trackId: "track",
    }),
    expect.objectContaining({
      event: "session.ended",
      actor: { id: "system", name: "HuddleFM" },
      sessionId: "session",
    }),
  ]);
  expect(captured).toEqual([
    ["track.skipped", "U123", { sessionId: "session", trackId: "track" }],
    ["session.ended", undefined, { sessionId: "session" }],
  ]);
  rmSync(directory, { recursive: true });
});

test("counts successful control usage", async () => {
  const directory = mkdtempSync(join(tmpdir(), "huddlefm-audit-"));
  const audit = new AuditLog(join(directory, "audit.jsonl"));
  audit.record("track.added", "U1");
  audit.record("track.skipped", "U1");
  audit.record("track.previous", "U1");
  audit.record("queue.shuffled", "U1", { count: 4 });
  audit.record("playback.seeked", "U1", { previous: 10, seconds: 20 });
  audit.record("playback.seeked", "U1", { previous: 20, seconds: 10 });
  audit.record("action.denied", "U1");

  expect(await audit.historicalUsage()).toEqual(
    expect.objectContaining({
      added: 1,
      next: 1,
      shuffled: 1,
      previous: 1,
      forward: 1,
      back: 1,
    }),
  );
  rmSync(directory, { recursive: true });
});

test("preserves valid event timestamps and strips invalid ones", async () => {
  const directory = mkdtempSync(join(tmpdir(), "huddlefm-audit-"));
  const path = join(directory, "audit.jsonl");
  const captured: unknown[] = [];
  const audit = new AuditLog(
    path,
    async (id) => (id === "U123" ? "Sam Smith" : id),
    (...args) => captured.push(args),
  );
  const at = "2026-12-05T01:02:03.456Z";
  audit.record("member.joined", "U123", {
    sessionId: "s1",
    source: "audio",
    time: at,
  });
  audit.record("member.left", "U123", {
    sessionId: "s1",
    source: "audio",
    time: "not-a-timestamp",
  });
  await audit.flush();
  const entries = readFileSync(path, "utf8")
    .trim()
    .split("\n")
    .map((line) => JSON.parse(line));
  expect(entries[0]).toEqual({
    time: at,
    event: "member.joined",
    actor: { id: "U123", name: "Sam Smith" },
    sessionId: "s1",
    source: "audio",
  });
  expect(entries[1]).toMatchObject({
    event: "member.left",
    actor: { id: "U123", name: "Sam Smith" },
    sessionId: "s1",
    source: "audio",
  });
  expect(Number.isNaN(Date.parse(entries[1].time))).toBe(false);
  expect(captured).toEqual([
    ["member.joined", "U123", { sessionId: "s1", source: "audio", time: at }],
    ["member.left", "U123", { sessionId: "s1", source: "audio" }],
  ]);
  rmSync(directory, { recursive: true });
});
